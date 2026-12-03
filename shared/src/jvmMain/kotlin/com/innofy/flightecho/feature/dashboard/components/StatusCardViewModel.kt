package com.innofy.flightecho.feature.dashboard.components

import androidx.lifecycle.viewModelScope
import com.innofy.flightecho.core.ViewModel
import com.innofy.flightecho.flight.core.FlightManager
import com.innofy.flightecho.flight.core.FlightMode
import com.innofy.flightecho.flight.core.SimStatus
import com.innofy.flightecho.flight.logbook.ActiveFlight
import com.innofy.flightecho.flight.profile.ActiveProfile
import com.innofy.flightecho.flight.profile.ProfileManager
import com.innofy.flightecho.flight.systems.FlightEngine
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class StatusUiState(
    val mode: FlightMode = FlightMode.IDLE,
    val simStatus: SimStatus = SimStatus(),
    val activeProfile: ActiveProfile = ActiveProfile.Identifying,
    val activeFlight: ActiveFlight = ActiveFlight.Empty
)

class StatusCardViewModel(
    val flightEngine: FlightEngine,
) : ViewModel<StatusUiState>(StatusUiState()) {
    override val uiState = combine(
        flightEngine.mode,
        flightEngine.simStatus,
        ProfileManager.activeProfileFlow,
        FlightManager.activeFlightFlow,
    ) { mode, simStatus, profile, flight ->
        StatusUiState(
            mode = mode,
            simStatus = simStatus,
            activeProfile = profile,
            activeFlight = flight
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = StatusUiState()
    )
}