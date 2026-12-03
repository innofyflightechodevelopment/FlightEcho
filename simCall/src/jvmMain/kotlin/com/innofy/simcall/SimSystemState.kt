package com.innofy.simcall

import flightsim.simconnect.recv.RecvSystemState

sealed class SimSystemState(
    val id: SimId,
    val name: String
) {
    object AircraftLoaded : SimSystemState(SimId.get("AircraftLoadedState"), "AircraftLoaded")

    fun match(state: RecvSystemState): Boolean {
        return id.match(state)
    }
}