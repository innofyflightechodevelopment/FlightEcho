package com.innofy.flightecho.flight.session

import com.innofy.flightecho.flight.core.TrackingRegistry

sealed class SessionState(val id: Int) {
    class Record(id: Int) : SessionState(id)
    class Play(id: Int) : SessionState(id)
    object Empty : SessionState(0)

    val registry = SessionRegistry()
    val trackingRegistry = TrackingRegistry()

    val isRecord get() = this is Record
    val isPlay get() = this is Play
    val isEmpty get() = this is Empty
    val isActive get() = !isEmpty && FlightSession.current.id == id

    fun clear() {
        registry.close()
        trackingRegistry.close()
    }
}