package com.innofy.flightecho.flight.systems

import com.innofy.flightecho.flight.core.ObjectInfo
import com.innofy.flightecho.flight.core.PositionInfo
import com.innofy.flightecho.flight.core.SimTimer
import com.innofy.flightecho.flight.profile.Profile
import com.innofy.flightecho.flight.session.SessionState
import com.innofy.flightecho.flight.session.session
import com.innofy.simcall.CallEvent
import com.innofy.simcall.SimCallManager
import com.innofy.simcall.SimId
import flightsim.simconnect.data.InitPosition
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private enum class AiObjectState {
    PENDING,
    SPAWNING,
    SPAWNED,
    IDLE
}

private data class AiObject(
    val simId: SimId = SimId.createAnonymous(),
    val profile: Profile,
    val trackingId: Int,
    val state: AiObjectState = AiObjectState.PENDING,
    val objectInfo: ObjectInfo,
    val positionInfo: PositionInfo,
    val objectId: Int = -1,
    val lastPing: Duration = Duration.ZERO
)

data class AiSpawnState(
    val pendingCount: Int = 0,
    val spawningCount: Int = 0,
    val spawnedCount: Int = 0,
    val idleCount: Int = 0,
)

class AiSpawner(
    private val simCallManager: SimCallManager,
    private val flightEngine: FlightEngine
) : IFlightSystem {
    private val registeredObjects = mutableMapOf<Int, AiObject>()

    private val timer = SimTimer(200.milliseconds)
    private var lastSpawnTime = Duration.ZERO

    private val _state = MutableStateFlow(AiSpawnState())
    val state = _state.asStateFlow()

    private val session by session<SessionState.Play>(
        scope = systemScope,
        onStart = {
        },
        onStop = {
        }
    )

    companion object {
        val SPAWN_INTERVAL = 300.milliseconds
        val IDLE_TIMEOUT = 5.seconds
    }

    init {
        systemScope.launch {
            simCallManager.events.collect { event ->
                when (event) {
                    is CallEvent.Open -> {
                        clear()
                    }

                    is CallEvent.AssignedObjectId -> {
                        val trackingId = SimId.extractKey(event.data.requestID)
                        val assignedObjectId = event.data.objectID

                        session.trackingRegistry.bindObject(trackingId, assignedObjectId)

                        registeredObjects[trackingId]?.let { aiObject ->
                            registeredObjects[trackingId] = aiObject.copy(
                                state = AiObjectState.SPAWNED,
                                objectId = assignedObjectId
                            )
                        }

                        updateState()
                    }

                    else -> {}
                }
            }
        }

        systemScope.launch {
            flightEngine.telemetry.collect { telemetry ->
                update(telemetry)
            }
        }
    }

    fun spawn(
        profile: Profile,
        trackingId: Int,
        objectInfo: ObjectInfo,
        positionInfo: PositionInfo
    ): Boolean {
        val currentSimTime = flightEngine.telemetry.value.simTime
        val existing = registeredObjects[trackingId]

        if (existing != null) {
            val newState = if (existing.state == AiObjectState.IDLE) {
                AiObjectState.PENDING
            } else {
                existing.state
            }

            registeredObjects[trackingId] = existing.copy(
                state = newState,
                positionInfo = positionInfo,
                objectInfo = objectInfo,
                lastPing = currentSimTime
            )
        } else {
            registeredObjects[trackingId] = AiObject(
                profile = profile,
                trackingId = trackingId,
                state = AiObjectState.PENDING,
                objectInfo = objectInfo,
                positionInfo = positionInfo,
                lastPing = currentSimTime
            )
        }

        updateState()

        return existing == null
    }

    fun clear() {
        registeredObjects.values.forEach { aiObject ->
            destroyObject(aiObject)
        }

        registeredObjects.clear()
        lastSpawnTime = Duration.ZERO
        updateState()
    }

    private fun update(telemetry: Telemetry) {
        if (!timer.shouldRun(telemetry.simTime)) return

        if (session.isActive && !telemetry.isPaused) {
            val currentSimTime = telemetry.simTime

            registeredObjects.forEach { (trackingId, aiObject) ->
                if (aiObject.state == AiObjectState.SPAWNING || aiObject.state == AiObjectState.SPAWNED) {
                    if (currentSimTime - aiObject.lastPing >= IDLE_TIMEOUT) {
                        destroyObject(aiObject)

                        registeredObjects[trackingId] = aiObject.copy(
                            state = AiObjectState.IDLE,
                            objectId = -1
                        )
                    }
                }
            }

            if (currentSimTime - lastSpawnTime >= SPAWN_INTERVAL) {
                val nextPending =
                    registeredObjects.values.firstOrNull { it.state == AiObjectState.PENDING }

                if (nextPending != null) {
                    createObject(nextPending)

                    registeredObjects[nextPending.trackingId] = nextPending.copy(
                        state = AiObjectState.SPAWNING
                    )

                    lastSpawnTime = currentSimTime
                }
            }

            updateState()
        }
    }

    private fun createObject(aiObject: AiObject) {
        val initPos = createInitPos(aiObject)

        simCallManager.aICreateNonATCAircraft(
            aiObject.simId,
            aiObject.trackingId,
            aiObject.objectInfo.modelName ?: "",
            aiObject.objectInfo.tailNumber ?: "",
            initPos
        )
    }

    private fun destroyObject(aiObject: AiObject) {
        if (aiObject.objectId == -1) return

        session.trackingRegistry.unbind(aiObject.trackingId)
        simCallManager.aIRemoveObject(aiObject.simId, aiObject.trackingId, aiObject.objectId)
    }

    private fun createInitPos(aiObject: AiObject): InitPosition {
        return InitPosition(
            aiObject.positionInfo.latitude,
            aiObject.positionInfo.longitude,
            aiObject.positionInfo.altitude,
            aiObject.positionInfo.pitch,
            aiObject.positionInfo.bank,
            aiObject.positionInfo.heading,
            aiObject.positionInfo.onGround,
            aiObject.positionInfo.airspeed
        )
    }

    private fun updateState() {
        val pending = registeredObjects.values.count { it.state == AiObjectState.PENDING }
        val spawning = registeredObjects.values.count { it.state == AiObjectState.SPAWNING }
        val spawned = registeredObjects.values.count { it.state == AiObjectState.SPAWNED }
        val idle = registeredObjects.values.count { it.state == AiObjectState.IDLE }

        _state.update {
            it.copy(
                pendingCount = pending,
                spawningCount = spawning,
                spawnedCount = spawned,
                idleCount = idle
            )
        }
    }
}