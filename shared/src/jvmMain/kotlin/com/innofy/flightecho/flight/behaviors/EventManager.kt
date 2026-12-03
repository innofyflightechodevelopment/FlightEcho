package com.innofy.flightecho.flight.behaviors

import com.innofy.flightecho.flight.session.SessionState
import com.innofy.simcall.SimCallManager
import com.innofy.simcall.SimId
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class EventManager(private val session: SessionState) : KoinComponent {
    private val simCallManager: SimCallManager by inject()

    fun transmitClientEvent(trackingId: Int, name: String, value: Int) {
        val id = SimId.get(name)

        simCallManager.mapClientEventToSimEvent(id, name)

        session.trackingRegistry.resolveObjectId(trackingId) { objectId ->
            println("[Event] Transmitting event '$name' (value: $value) to objectId: $objectId (trackingId: $trackingId)")
            simCallManager.transmitClientEvent(id, value, objectId)
        }
    }
}