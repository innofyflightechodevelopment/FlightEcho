package com.innofy.flightecho.flight.events

import com.innofy.flightecho.flight.core.FlightMode
import com.innofy.flightecho.flight.core.SimStatus
import com.innofy.flightecho.flight.logbook.ActiveFlight
import com.innofy.flightecho.flight.profile.ActiveProfile

sealed interface FlightEvent {
    data class SimStatusChanged(val simStatus: SimStatus) : FlightEvent
    data class ModeChanged(val mode: FlightMode) : FlightEvent
    data class ProfiledChanged(val profile: ActiveProfile) : FlightEvent
    data class FlightChanged(val activeFlight: ActiveFlight) : FlightEvent
    data class FrameTick(
        val simTime: Double,
        val simRate: Double,
        val flightTime: Double,
        val duration: Double,
        val simSpeed: Float,
        val frameRate: Float,
    ) : FlightEvent
}