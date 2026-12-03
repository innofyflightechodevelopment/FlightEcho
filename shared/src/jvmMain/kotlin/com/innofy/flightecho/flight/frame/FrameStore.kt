package com.innofy.flightecho.flight.frame

import com.innofy.flightecho.flight.core.FlightInfo
import com.innofy.flightecho.flight.core.ObjectInfo
import com.innofy.flightecho.flight.core.PositionInfo
import com.innofy.flightecho.flight.profile.Profile
import com.innofy.flightecho.persistence.LogbookDatabase
import com.innofy.flightecho.persistence.dto.FlightWithObjects
import com.innofy.flightecho.persistence.entities.FlightEntity
import com.innofy.flightecho.persistence.entities.FrameEntity
import com.innofy.flightecho.persistence.entities.ObjectEntity
import com.innofy.flightecho.utils.Compression
import com.innofy.flightecho.utils.retryForeverWithBackoff
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.concurrent.atomic.AtomicReference
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.times

class FrameStore : KoinComponent {
    companion object {
        const val CHANNEL_CAPACITY = 8192
        const val BATCH_SIZE = 500
        val FLUSH_INTERVAL = 5.seconds

        val BUFFER_DURATION = 10.seconds
        val PREFETCH_THRESHOLD = 3.seconds
        const val PREFETCH_DEPTH = 3
    }

    private data class WriterSession(
        val flight: FlightEntity,
        val channel: Channel<FrameRuntime>,
        val batch: ArrayList<FrameEntity> = ArrayList(BATCH_SIZE),
        val registeredObjects: MutableMap<Pair<Long, Int>, ObjectEntity> = mutableMapOf()
    )

    private data class ReaderSession(
        val flight: FlightEntity,
        val buffer: FrameBuffer = FrameBuffer(),
        val source: FrameSource = FrameSource(),
        var currentWindow: Int = -1,
        val currentTime: AtomicReference<Duration> = AtomicReference(Duration.ZERO)
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val database: LogbookDatabase by inject()
    private val flightDao = database.flightDao()
    private val objectDao = database.objectDao()
    private val frameDao = database.frameDao()

    private val writerSession = AtomicReference<WriterSession?>(null)
    private val readerSession = AtomicReference<ReaderSession?>(null)

    private var writerJob: Job? = null
    private var readerJob: Job? = null

    @Volatile
    private var disposed = false

    suspend fun create(profile: Profile, name: String? = null): FlightEntity {
        if (disposed) throw IllegalStateException("FrameStore is disposed")

        stopWriter()
        stopReader()

        val entity = FlightEntity(name = name, profileId = profile.id)
        val id = flightDao.insert(entity)
        val newFlight = entity.copy(id = id)

        startWriter(newFlight)

        return newFlight
    }

    suspend fun open(id: Long): FlightWithObjects {
        if (disposed) throw IllegalStateException("FrameStore is disposed")

        stopWriter()
        stopReader()

        val flight = flightDao.getByIdWithObjects(id)
            ?: throw IllegalArgumentException("Flight not found with id: $id")

        startReader(flight.flight)

        return flight
    }

    fun update(flightTime: Duration) {
        readerSession.get()?.currentTime?.set(flightTime)
    }

    fun add(frame: FrameRuntime): Boolean {
        if (disposed) return false

        val session = writerSession.get() ?: return false
        val result = session.channel.trySend(frame)

        return result.isSuccess
    }

    fun processFrame(time: Duration, callback: (FrameGroupSnapshot) -> Unit) {
        readerSession.get()?.source?.processFrame(time, callback)
    }

    suspend fun close() {
        if (disposed) return

        stopWriter()
        stopReader()
    }

    suspend fun dispose() {
        if (disposed) return

        disposed = true

        stopWriter()
        stopReader()

        scope.cancel()
    }

    private suspend fun flush(session: WriterSession) {
        if (session.batch.isEmpty()) return

        retryForeverWithBackoff(
            500.milliseconds,
            30.seconds
        ) {
            frameDao.insertBatch(session.batch)

            session.batch.clear()
        }
    }

    private suspend fun loadWindow(session: ReaderSession, window: Int) {
        if (window < 0) return
        if (session.buffer.containsWindow(window)) return

        val start = window * BUFFER_DURATION
        val end = start + BUFFER_DURATION

        println("loadWindow: $window, start: $start, end: $end")

        val frames = frameDao.getByTimeRangeWithObject(session.flight.id, start, end)

        session.buffer.addFrames(window, frames.map { frame ->
            FrameRuntime(
                id = frame.frame.id,
                trackingId = frame.obj.trackingId,
                profileId = frame.obj.profileId,
                frameInfo = FrameInfo(
                    simTime = frame.frame.simTime,
                    simRate = frame.frame.simRate,
                    zuluTime = frame.frame.zuluTime,
                    zuluDayOfYear = frame.frame.zuluDayOfYear,
                    zuluYear = frame.frame.zuluYear
                ),
                objectInfo = ObjectInfo(
                    isUser = frame.obj.isUser,
                    category = frame.obj.category,
                    modelName = frame.obj.modelName,
                    tailNumber = frame.obj.tailNumber,
                    flightNumber = frame.obj.flightNumber
                ),
                positionInfo = PositionInfo(
                    latitude = frame.frame.latitude,
                    longitude = frame.frame.longitude,
                    altitude = frame.frame.altitude,
                    pitch = frame.frame.pitch,
                    bank = frame.frame.bank,
                    heading = frame.frame.heading,
                    onGround = frame.frame.onGround,
                    airspeed = frame.frame.airspeed
                ),
                flightInfo = FlightInfo(frame.frame.closestAirport),
                startTime = frame.obj.startTime,
                payload = Compression.decompress(frame.frame.payload)
            )
        })
    }

    private fun publishSnapshot(session: ReaderSession) {
        session.source.publish(session.buffer)

        println("publish snapshot currentTime: ${session.currentTime}, currentWindow: ${session.currentWindow}, windowSize: ${session.buffer.windowSize}, totalFrames: ${session.buffer.totalFrames}")
    }

    private suspend fun getObject(session: WriterSession, frame: FrameRuntime): ObjectEntity {
        val key = session.flight.id to frame.trackingId

        return session.registeredObjects.getOrPut(key) {
            val entity = ObjectEntity(
                flightId = session.flight.id,
                trackingId = frame.trackingId,
                startTime = frame.frameInfo.simTime,
                isUser = frame.objectInfo.isUser,
                profileId = frame.profileId,
                category = frame.objectInfo.category,
                modelName = frame.objectInfo.modelName,
                tailNumber = frame.objectInfo.tailNumber,
                flightNumber = frame.objectInfo.flightNumber
            )

            val id = objectDao.insert(entity)

            if (id != -1L) {
                entity.copy(id = id)
            } else {
                objectDao.getByFlightAndTrackingId(
                    session.flight.id,
                    frame.trackingId
                ) ?: error("Object not found after ignored insert: $key")
            }
        }
    }

    private fun startWriter(flight: FlightEntity) {
        if (disposed) return

        val session = WriterSession(
            flight = flight,
            channel = Channel(CHANNEL_CAPACITY)
        )

        writerSession.set(session)

        writerJob = scope.launch {
            writerLoop(session)
        }
    }

    private suspend fun stopWriter() {
        val session = writerSession.getAndSet(null)

        session?.channel?.close()

        writerJob?.join()
        writerJob = null
    }

    private fun startReader(flight: FlightEntity) {
        if (disposed) return

        val session = ReaderSession(
            flight = flight,
        )

        readerSession.set(session)

        readerJob = scope.launch {
            readerLoop(session)
        }
    }

    private suspend fun stopReader() {
        readerSession.set(null)

        readerJob?.cancelAndJoin()
        readerJob = null
    }

    private fun isCurrentReader(session: ReaderSession): Boolean {
        return readerSession.get() === session
    }

    private suspend fun writerLoop(session: WriterSession) {
        println("writerLoop started")

        var pendingFrame: FrameRuntime? = null

        try {
            while (true) {
                try {
                    if (pendingFrame == null) {
                        val result = withTimeoutOrNull(FLUSH_INTERVAL) {
                            session.channel.receiveCatching()
                        }

                        if (result == null) {
                            flush(session)

                            continue
                        }

                        if (result.isClosed) break

                        pendingFrame = result.getOrThrow()
                    }

                    val frame = pendingFrame
                    val obj = getObject(session, frame)

                    session.batch.add(
                        FrameEntity(
                            flightId = session.flight.id,
                            objectId = obj.id,
                            simTime = frame.frameInfo.simTime,
                            simRate = frame.frameInfo.simRate,
                            zuluTime = frame.frameInfo.zuluTime,
                            zuluDayOfYear = frame.frameInfo.zuluDayOfYear,
                            zuluYear = frame.frameInfo.zuluYear,
                            latitude = frame.positionInfo.latitude,
                            longitude = frame.positionInfo.longitude,
                            altitude = frame.positionInfo.altitude,
                            pitch = frame.positionInfo.pitch,
                            bank = frame.positionInfo.bank,
                            heading = frame.positionInfo.heading,
                            onGround = frame.positionInfo.onGround,
                            airspeed = frame.positionInfo.airspeed,
                            closestAirport = frame.flightInfo.closestAirport,
                            payload = Compression.compress(frame.payload)
                        )
                    )

                    pendingFrame = null

                    if (session.batch.size >= BATCH_SIZE)
                        flush(session)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    println("writerLoop error: ${e.message}")

                    delay(500.milliseconds)
                }
            }

            flush(session)
        } finally {
            println("writerLoop completed: flightId: ${session.flight.id}")
        }
    }

    private suspend fun readerLoop(session: ReaderSession) {
        println("readerLoop started")

        try {
            while (currentCoroutineContext().isActive) {
                try {
                    val currentTime = session.currentTime.get()
                    val currentWindow = session.currentWindow
                    val nextWindow = (currentTime / BUFFER_DURATION).toInt()

                    if (nextWindow >= 0 && nextWindow != currentWindow) {
                        println("currentWindow: $nextWindow")

                        loadWindow(session, nextWindow)

                        if (!isCurrentReader(session)) return

                        for (i in 1..PREFETCH_DEPTH) {
                            loadWindow(session, nextWindow - i)
                            loadWindow(session, nextWindow + i)

                            if (!isCurrentReader(session)) return
                        }

                        session.buffer.trimBefore(
                            nextWindow - PREFETCH_DEPTH,
                            nextWindow + PREFETCH_DEPTH
                        )

                        session.currentWindow = nextWindow

                        if (!isCurrentReader(session)) return

                        publishSnapshot(session)

                        println("buffer: windowSize: ${session.buffer.windowSize}, totalFrames: ${session.buffer.totalFrames}")
                        println("snapshot: groupSize: ${session.source.groupSize}, totalFrames: ${session.source.totalFrames}")
                    }

                    delay(50.milliseconds)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    println("readerLoop error: ${e.message}")

                    delay(500.milliseconds)
                }
            }
        } finally {
            println("readerLoop completed")
        }
    }
}