package com.innofy.simcall

import flightsim.simconnect.recv.RecvEvent

sealed class SimSystemEvent(
    val id: SimId,
    val name: String
) {
    object Frame : SimSystemEvent(SimId.get("FrameEvent"), "Frame")
    object AircraftLoaded : SimSystemEvent(SimId.get("AircraftLoadedEvent"), "AircraftLoaded")
    object Pause : SimSystemEvent(SimId.get("PauseEvent"), "Pause")

    fun match(event: RecvEvent): Boolean {
        return id.match(event)
    }
}