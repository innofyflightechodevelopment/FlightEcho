package com.innofy.flightecho.feature.dashboard.components

import androidx.lifecycle.viewModelScope
import com.innofy.flightecho.core.ViewModel
import com.innofy.flightecho.feature.components.TextToggleState
import com.innofy.flightecho.flight.core.FlightMode
import com.innofy.flightecho.flight.core.SimStatus
import com.innofy.flightecho.flight.profile.ActiveProfile
import com.innofy.flightecho.flight.profile.ProfileManager
import com.innofy.flightecho.flight.systems.FlightEngine
import com.innofy.flightecho.settings.SettingsManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RecordingUiState(
    val mode: FlightMode = FlightMode.IDLE,
    val simStatus: SimStatus = SimStatus(),
    val activeProfile: ActiveProfile = ActiveProfile.Identifying,
    val state: TextToggleState = TextToggleState.Start,
    val aiChecked: Boolean = false
) {
    val canRecord: Boolean
        get() {
            if (!simStatus.isReady)
                return false

            if (!activeProfile.isActive)
                return false

            if (!mode.isRecording && !mode.isIdle)
                return false

            return true
        }

    val canStop: Boolean
        get() {
            if (!mode.isRecording)
                return false

            return true
        }
}

class RecordingCardViewModel(
    val flightEngine: FlightEngine,
    val settingsManager: SettingsManager
) : ViewModel<RecordingUiState>(RecordingUiState()) {
    override val uiState = combine(
        flightEngine.mode,
        flightEngine.simStatus,
        ProfileManager.activeProfileFlow,
        settingsManager.settings,
    ) { mode, simStatus, profile, settings ->
        RecordingUiState(
            mode = mode,
            simStatus = simStatus,
            activeProfile = profile,
            state = modeToState(mode),
            aiChecked = settings.recordAiTraffic
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = RecordingUiState()
    )

    fun record(state: TextToggleState) {
        when (state) {
            TextToggleState.Resume -> flightEngine.setMode(FlightMode.PAUSE_RECORDING)
            else -> flightEngine.setMode(FlightMode.RECORDING)
        }
    }

    fun stop() {
        if (uiState.value.mode.isRecording)
            flightEngine.setMode(FlightMode.IDLE)
    }

    fun setAiEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.update("recordAiTraffic", enabled)
        }
    }

    private fun modeToState(mode: FlightMode): TextToggleState {
        return when (mode) {
            FlightMode.RECORDING -> TextToggleState.Pause
            FlightMode.PAUSE_RECORDING -> TextToggleState.Resume
            else -> TextToggleState.Start
        }
    }
}