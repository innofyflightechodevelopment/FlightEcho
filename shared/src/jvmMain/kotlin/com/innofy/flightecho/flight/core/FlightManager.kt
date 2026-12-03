package com.innofy.flightecho.flight.core

import com.innofy.flightecho.flight.frame.FrameRuntime
import com.innofy.flightecho.flight.logbook.ActiveFlight
import com.innofy.flightecho.persistence.dto.FlightWithObjects
import com.innofy.flightecho.persistence.entities.FlightEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet

object FlightManager {
    private val _activeFlight = MutableStateFlow<ActiveFlight>(ActiveFlight.Empty)
    val activeFlightFlow = _activeFlight.asStateFlow()
    val activeFlight get() = activeFlightFlow.value

    fun createNewFlight(flight: FlightEntity): ActiveFlight {
        return _activeFlight.updateAndGet {
            ActiveFlight.create(flight)
        }
    }

    fun openFlight(flight: FlightWithObjects) {
        _activeFlight.update {
            ActiveFlight.create(flight)
        }
    }

    fun informFrame(frame: FrameRuntime) {
        _activeFlight.update { flight ->
            if (flight is ActiveFlight.Active) {
                flight.inform(frame)
            } else {
                flight
            }
        }
    }
}