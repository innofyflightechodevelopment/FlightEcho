package com.innofy.flightecho.flight.systems

import com.innofy.flightecho.flight.core.SimTimer
import com.innofy.flightecho.flight.profile.ActiveProfile
import com.innofy.flightecho.flight.profile.ProfileManager
import com.innofy.simcall.CallEvent
import com.innofy.simcall.SimCallManager
import com.innofy.simcall.SimSystemState
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

class UserSystem(
    private val simCallManager: SimCallManager,
    private val flightEngine: FlightEngine
) : IFlightSystem {
    private val aircraftTimer = SimTimer(1.seconds)
    private var aircraftLoadedPath: String? = null

    init {
        systemScope.launch {
            flightEngine.telemetry.collect { telemetry ->
                update(telemetry)
            }
        }

        systemScope.launch {
            simCallManager.events.collect { event ->
                if (event is CallEvent.SystemState) {
                    if (SimSystemState.AircraftLoaded.match(event.state)) {
                        aircraftLoadedPath = event.state.dataString

                        updateActiveProfile()
                    }
                }
            }
        }
    }

    private fun update(telemetry: Telemetry) {
        if (aircraftTimer.shouldRun(telemetry.simTime)) {
            simCallManager.requestSystemState(SimSystemState.AircraftLoaded)
        }
    }

    private fun updateActiveProfile() {
        val currentAircraftLoadedPath = aircraftLoadedPath

        if (currentAircraftLoadedPath != null && !ProfileManager.activeProfile.match(
                currentAircraftLoadedPath
            )
        ) {
            val profiles = ProfileManager.detect(
                isUser = true,
                aircraftLoadedPath = currentAircraftLoadedPath
            )

            val first = profiles.firstOrNull()

            if (first != null) {
                ProfileManager.update(
                    ActiveProfile.Active(
                        aircraftLoadedPath = currentAircraftLoadedPath,
                        profile = first
                    )
                )
            }
        }
    }
}
