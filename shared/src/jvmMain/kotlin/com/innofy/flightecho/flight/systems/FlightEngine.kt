package com.innofy.flightecho.flight.systems

import com.innofy.flightecho.flight.core.FlightManager
import com.innofy.flightecho.flight.core.FlightMode
import com.innofy.flightecho.flight.core.SimConnectionState
import com.innofy.flightecho.flight.core.SimStatus
import com.innofy.flightecho.flight.frame.FrameStore
import com.innofy.flightecho.flight.logbook.ActiveFlight
import com.innofy.flightecho.flight.models.FlightModel
import com.innofy.flightecho.flight.models.Model
import com.innofy.flightecho.flight.profile.ActiveProfile
import com.innofy.flightecho.flight.profile.ProfileManager
import com.innofy.flightecho.flight.session.FlightSession
import com.innofy.simcall.CallEvent
import com.innofy.simcall.SimCallManager
import com.innofy.simcall.SimSystemEvent
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

data class Telemetry(
    val simTime: Duration = Duration.ZERO,
    val simRate: Double = 0.0,
    val flightTime: Duration = Duration.ZERO,
    val duration: Duration = Duration.ZERO,
    val simSpeed: Float = 0f,
    val frameRate: Float = 0f,
    val isFrozen: Boolean = false,
    val deltaTime: Duration = Duration.ZERO,
    val playbackSpeed: Double = 1.0,
    val camera: Int = 0,
    val isPaused: Boolean = false
)

class FlightEngine(
    private val simCallManager: SimCallManager,
    private val frameStore: FrameStore
) : IFlightSystem {
    private val rtcCameraState = intArrayOf(15, 16)
    private val menuCameraStates = intArrayOf(12, 13, 14, 15, 21)
    private val flightCameraState = intArrayOf(2, 3, 4, 5, 6, 7, 8, 10, 17, 19, 24, 25)

    private val _mode = MutableStateFlow(FlightMode.IDLE)
    val mode = _mode.asStateFlow()

    private val _simStatus = MutableStateFlow(SimStatus())
    val simStatus = _simStatus.asStateFlow()

    private val _telemetry = MutableStateFlow(Telemetry())
    val telemetry = _telemetry.asStateFlow()

    init {
        systemScope.launch {
            Model.onData<FlightModel>(::onFlightModel)
        }

        systemScope.launch {
            simCallManager.events.collect { event ->
                if (event is CallEvent.Open) {
                    _simStatus.update {
                        it.copy(isMsfs2024 = event.open.applicationVersionMajor == 12)
                    }

                    Model.registerDataDefinitions<FlightModel>()
                    Model.requestDataOnSimObject<FlightModel>()

                    simCallManager.subscribeToSystemEvent(SimSystemEvent.Pause)
                    simCallManager.subscribeToSystemEvent(SimSystemEvent.Frame)
                }

                if (event is CallEvent.Event) {
                    if (SimSystemEvent.Pause.match(event.event)) {
                        _telemetry.update { it.copy(isPaused = event.event.data == 1) }

                        updateSimStatus()
                    }
                }

                if (event is CallEvent.EventFrame) {
                    _telemetry.update {
                        it.copy(
                            simSpeed = event.frame.simSpeed,
                            frameRate = event.frame.frameRate
                        )
                    }
                }
            }
        }

        systemScope.launch {
            mode.collect { mode ->
                if (!mode.isPlaying) {
                    _telemetry.update {
                        it.copy(flightTime = Duration.ZERO)
                    }
                }
            }
        }

        systemScope.launch {
            delay(2.seconds)

            simCallManager.run()
        }
    }

    fun setMode(mode: FlightMode) {
        when (mode) {
            FlightMode.IDLE -> {
                systemScope.launch {
                    FlightSession.stop()

                    frameStore.close()
                }
            }

            FlightMode.RECORDING -> {
                systemScope.launch {
                    if (ProfileManager.activeProfile.isActive) {
                        FlightManager.createNewFlight(frameStore.create((ProfileManager.activeProfile as ActiveProfile.Active).profile))
                        FlightSession.startRecord()
                    }
                }
            }

            FlightMode.PLAYING -> {
                systemScope.launch {
                    if (FlightManager.activeFlight.isActive) {
                        frameStore.open((FlightManager.activeFlight as ActiveFlight.Active).id)
                        FlightSession.startPlay()
                    }
                }
            }

            else -> {}
        }

        _mode.update { mode }
    }

    fun setPlaybackSpeed(speed: Double) {
        _telemetry.update { it.copy(playbackSpeed = speed) }
    }

    fun seekTo(time: Duration) {
        _telemetry.update { it.copy(flightTime = time) }
    }

    fun seekTo(ratio: Double) {
        _telemetry.update { it.copy(flightTime = it.duration * ratio) }
    }

    private fun update() {
        Model.setSimObjectData<FlightModel>(FlightModel(mode = _mode.value))

        _telemetry.update { current ->
            var newFlightTime = current.flightTime

            if (mode.value == FlightMode.RECORDING && current.simRate > 0.0)
                newFlightTime += current.deltaTime / current.simRate
            if (mode.value == FlightMode.PLAYING && !current.isFrozen)
                newFlightTime += current.deltaTime * current.playbackSpeed

            if (newFlightTime > current.duration && mode.value.isPlaying)
                setMode(FlightMode.IDLE)

            current.copy(
                flightTime = newFlightTime,
                duration = FlightManager.activeFlight.duration
            )
        }
    }

    private fun updateSimStatus() {
        val state = if (_telemetry.value.isPaused)
            SimConnectionState.Paused
        else if (_telemetry.value.camera == 1)
            SimConnectionState.Loading
        else if (_telemetry.value.camera in rtcCameraState)
            SimConnectionState.Rtc
        else if (_telemetry.value.camera in menuCameraStates)
            SimConnectionState.WaitingFlight
        else if (_telemetry.value.camera in flightCameraState)
            SimConnectionState.Ready
        else SimConnectionState.Unknown

        _simStatus.update {
            it.copy(
                state = state
            )
        }
    }

    private fun onFlightModel(objectId: Int, model: FlightModel) {
        _telemetry.update { current ->
            val newSimTime = model.simTime.seconds
            val newDeltaTime =
                if (current.simTime > Duration.ZERO && !current.isPaused) newSimTime - current.simTime else Duration.ZERO

            current.copy(
                simTime = newSimTime,
                deltaTime = newDeltaTime,
                simRate = model.simRate,
                camera = model.camera
            )
        }

        updateSimStatus()
        update()
    }
}