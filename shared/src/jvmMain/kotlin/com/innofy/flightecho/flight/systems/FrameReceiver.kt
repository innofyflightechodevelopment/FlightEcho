package com.innofy.flightecho.flight.systems

import com.innofy.flightecho.flight.airport.AirportCache
import com.innofy.flightecho.flight.core.FlightInfo
import com.innofy.flightecho.flight.core.FlightManager
import com.innofy.flightecho.flight.core.ObjectHeader
import com.innofy.flightecho.flight.core.PositionHeader
import com.innofy.flightecho.flight.core.SimTimer
import com.innofy.flightecho.flight.frame.FrameHeader
import com.innofy.flightecho.flight.frame.FrameRuntime
import com.innofy.flightecho.flight.frame.FrameStore
import com.innofy.flightecho.flight.logbook.ActiveFlight
import com.innofy.flightecho.flight.profile.ActiveProfile
import com.innofy.flightecho.flight.profile.Profile
import com.innofy.flightecho.flight.profile.ProfileManager
import com.innofy.flightecho.flight.session.SessionState
import com.innofy.flightecho.flight.session.session
import com.innofy.flightecho.settings.SettingsManager
import com.innofy.simcall.CallEvent
import com.innofy.simcall.SimCallManager
import flightsim.simconnect.SimConnectConstants
import flightsim.simconnect.SimConnectPeriod
import flightsim.simconnect.SimObjectType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

data class RecordState(
    val activeAiCount: Int = 0,
    val totalRecordedAiCount: Int = 0,
    val staleAiCount: Int = 0
)

class FrameReceiver(
    val simCallManager: SimCallManager,
    val flightEngine: FlightEngine,
    val frameStore: FrameStore,
    val settingsManager: SettingsManager
) : IFlightSystem {
    private val registeredProfiles = mutableMapOf<String, Profile>()
    private val recordedPingMap = mutableMapOf<Int, Duration>()
    private val recordedTrackingIds = mutableSetOf<Int>()
    private val aiTimer = SimTimer(500.milliseconds)
    private val airportTimer = SimTimer(5.seconds)

    private var closestAirport: String? = null

    private val session by session<SessionState.Record>(
        scope = systemScope,
        onStart = {
            val activeProfile = ProfileManager.activeProfile

            if (activeProfile is ActiveProfile.Active) {
                registerProfile(activeProfile.profile)
            }

            if (settingsManager.settings.value.recordAiTraffic) {
                ProfileManager.ai.forEach(::registerProfile)
            }
        },
        onStop = {
            unregisterProfiles()

            recordedPingMap.clear()
            recordedTrackingIds.clear()

            updateState()
        }
    )

    private val _state = MutableStateFlow(RecordState())
    val state = _state.asStateFlow()

    companion object {
        val IDLE_TIMEOUT = 5.seconds
    }

    init {
        systemScope.launch {
            flightEngine.telemetry.collect { telemetry ->
                update(telemetry)
            }
        }

        systemScope.launch {
            simCallManager.events.collect { event ->
                val data = when (event) {
                    is CallEvent.SimObjectData -> event.data
                    is CallEvent.SimObjectDataType -> event.data
                    else -> null
                } ?: return@collect

                val profile = registeredProfiles.values.firstOrNull {
                    it.simId.match(data)
                } ?: return@collect

                onProfileData(profile, data.objectID, data.data)
            }
        }
    }

    private fun update(telemetry: Telemetry) {
        if (session.isActive && aiTimer.shouldRun(telemetry.simTime)) {
            recordedPingMap.entries.removeIf { telemetry.simTime - it.value >= IDLE_TIMEOUT }

            updateState()

            registeredProfiles.values.filter { !it.match.user }.forEach { profile ->
                profile.match.categories.forEach { category ->
                    profile.requestDataOnSimObjectType(profile.match.radiusMeter, category)
                }
            }
        }
    }

    private fun registerProfile(profile: Profile) {
        if (registeredProfiles.containsKey(profile.id)) return

        FrameHeader.register(profile.simId.readDefinitionId)
        ObjectHeader.register(profile.simId.readDefinitionId)
        PositionHeader.register(profile.simId.readDefinitionId)

        profile.registerDataDefinitions()

        if (profile.match.user) {
            profile.requestDataOnSimObject()
        }

        registeredProfiles[profile.id] = profile
    }

    private fun unregisterProfiles() {
        registeredProfiles.values.forEach { profile ->
            if (profile.match.user) {
                profile.requestDataOnSimObject(
                    objectId = SimConnectConstants.OBJECT_ID_USER,
                    period = SimConnectPeriod.NEVER
                )
            }
            profile.clearDataDefinitions()
        }

        registeredProfiles.clear()
    }

    private fun updateState() {
        val activeCount = recordedPingMap.size
        val totalCount = recordedTrackingIds.size
        val staleCount = (totalCount - activeCount).coerceAtLeast(0)

        _state.update {
            RecordState(
                activeAiCount = activeCount,
                totalRecordedAiCount = totalCount,
                staleAiCount = staleCount
            )
        }
    }

    private fun onProfileData(profile: Profile, objectId: Int, bytes: ByteArray) {
        if (bytes.size <= FrameHeader.SIZE + ObjectHeader.SIZE + PositionHeader.SIZE) return

        val frameInfo = FrameHeader.decode(bytes)
        val objectInfo = ObjectHeader.decode(bytes.copyOfRange(FrameHeader.SIZE, bytes.size))
        val positionInfo = PositionHeader.decode(
            bytes.copyOfRange(
                FrameHeader.SIZE + ObjectHeader.SIZE,
                bytes.size
            )
        )

        if (!profile.match.user && objectInfo.isUser) return
        if (profile.match.user && !objectInfo.isUser) return

        if (!profile.match.user) {
            val matched = profile.match.matches(
                isUser = false,
                category = SimObjectType.type(objectInfo.category),
                title = objectInfo.modelName
            )

            if (!matched) return
        }

        if (profile.match.user) {
            val activeFlight = FlightManager.activeFlight as ActiveFlight.Active

            if (airportTimer.shouldRun(flightEngine.telemetry.value.simTime) || activeFlight.frameCount == 0L) {
                closestAirport =
                    AirportCache.findClosest(positionInfo.latitude, positionInfo.longitude)
            }
        }

        val flightInfo = FlightInfo(closestAirport)

        val trackingId = session.trackingRegistry.getOrCreateTrackingId(objectId)

        if (!profile.match.user) {
            recordedPingMap[trackingId] = flightEngine.telemetry.value.simTime
            recordedTrackingIds.add(trackingId)

            updateState()
        }

        val payload = bytes.copyOfRange(
            FrameHeader.SIZE + ObjectHeader.SIZE + PositionHeader.SIZE,
            bytes.size
        )

        val frame = FrameRuntime(
            trackingId = trackingId,
            profileId = profile.id,
            frameInfo = frameInfo,
            objectInfo = objectInfo,
            positionInfo = positionInfo,
            flightInfo = flightInfo,
            payload = payload
        )

        if (frameStore.add(frame))
            FlightManager.informFrame(frame)
    }
}
