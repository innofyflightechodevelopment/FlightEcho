package com.innofy.flightecho.flight.systems

import com.innofy.flightecho.flight.airport.AirportCache
import com.innofy.flightecho.flight.core.SimTimer
import com.innofy.simcall.CallEvent
import com.innofy.simcall.SimCallManager
import com.innofy.simcall.SimId
import flightsim.simconnect.FacilityListType
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

class FacilitySystem(
    private val simCallManager: SimCallManager,
    private val flightEngine: FlightEngine
) : IFlightSystem {
    private val airportTimer = SimTimer(1.seconds)

    init {
        systemScope.launch {
            flightEngine.telemetry.collect { telemetry ->
                update(telemetry)
            }
        }

        systemScope.launch {
            simCallManager.events.collect { event ->
                if (event is CallEvent.AirportList) {
                    AirportCache.update(event.list)
                }
            }
        }
    }

    private fun update(telemetry: Telemetry) {
        if (airportTimer.shouldRun(telemetry.simTime)) {
            simCallManager.requestFacilitiesList(SimId.get("AIRPORT"), FacilityListType.AIRPORT)
        }
    }
}