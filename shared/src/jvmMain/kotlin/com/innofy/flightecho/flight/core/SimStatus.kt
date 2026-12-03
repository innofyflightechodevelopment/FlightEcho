package com.innofy.flightecho.flight.core

import flightecho.shared.generated.resources.Res
import flightecho.shared.generated.resources.sim_status_connecting
import flightecho.shared.generated.resources.sim_status_loading_flight
import flightecho.shared.generated.resources.sim_status_paused
import flightecho.shared.generated.resources.sim_status_ready
import flightecho.shared.generated.resources.sim_status_rtc
import flightecho.shared.generated.resources.sim_status_unknown
import flightecho.shared.generated.resources.sim_status_waiting_for_flight
import org.jetbrains.compose.resources.StringResource

sealed class SimConnectionState(val message: StringResource) {
    data object Unknown : SimConnectionState(Res.string.sim_status_unknown)
    data object Connecting : SimConnectionState(Res.string.sim_status_connecting)
    data object Ready : SimConnectionState(Res.string.sim_status_ready)
    data object Loading : SimConnectionState(Res.string.sim_status_loading_flight)
    data object Rtc : SimConnectionState(Res.string.sim_status_rtc)
    data object WaitingFlight : SimConnectionState(Res.string.sim_status_waiting_for_flight)
    data object Paused : SimConnectionState(Res.string.sim_status_paused)
}

data class SimStatus(
    val state: SimConnectionState = SimConnectionState.Connecting,
    val isMsfs2024: Boolean = false
) {
    val message get() = state.message
    val isConnectionReady get() = state !is SimConnectionState.Unknown && state !is SimConnectionState.Connecting
    val isReady get() = state is SimConnectionState.Ready
    val name: String
        get() {
            if (isConnectionReady)
                return "Microsoft Flight Simulator 202${if (isMsfs2024) 4 else 0}"

            return "Identifying..."
        }
}