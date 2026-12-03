package com.innofy.flightecho.feature.dashboard.components

import androidx.lifecycle.viewModelScope
import com.innofy.flightecho.core.ViewModel
import com.innofy.flightecho.feature.components.TextToggleState
import com.innofy.flightecho.flight.core.FlightManager
import com.innofy.flightecho.flight.core.FlightMode
import com.innofy.flightecho.flight.core.SimStatus
import com.innofy.flightecho.flight.logbook.ActiveFlight
import com.innofy.flightecho.flight.profile.ActiveProfile
import com.innofy.flightecho.flight.profile.ProfileManager
import com.innofy.flightecho.flight.systems.FlightEngine
import com.innofy.flightecho.settings.SettingsManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PlayingUiState(
    val mode: FlightMode = FlightMode.IDLE,
    val simStatus: SimStatus = SimStatus(),
    val activeProfile: ActiveProfile = ActiveProfile.Identifying,
    val activeFlight: ActiveFlight = ActiveFlight.Empty,
    val state: TextToggleState = TextToggleState.Start,
    val playbackSpeed: Double = 1.0,
    val aiChecked: Boolean = false
) {
    val canPlay: Boolean
        get() {
            if (!simStatus.isReady)
                return false

            if (!activeProfile.isActive || !activeFlight.isActive)
                return false

            if (!mode.isPlaying && !mode.isIdle)
                return false

            return true
        }

    val canStop: Boolean
        get() {
            if (!mode.isPlaying)
                return false

            return true
        }

    val canPlaybackSpeed: Boolean
        get() {
            return canPlay || canStop
        }
}

class PlayingCardViewModel(
    val flightEngine: FlightEngine,
    val settingsManager: SettingsManager,
) : ViewModel<PlayingUiState>(PlayingUiState()) {
    override val uiState = combine(
        flightEngine.mode,
        flightEngine.simStatus,
        ProfileManager.activeProfileFlow,
        FlightManager.activeFlightFlow,
        settingsManager.settings,
    ) { mode, simStatus, profile, flight, settings ->
        PlayingUiState(
            mode = mode,
            simStatus = simStatus,
            activeProfile = profile,
            activeFlight = flight,
            state = modeToState(mode),
            aiChecked = settings.playAiTraffic
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = PlayingUiState()
    )

    fun play(state: TextToggleState) {
        when (state) {
            TextToggleState.Resume -> flightEngine.setMode(FlightMode.PAUSE_PLAYING)
            else -> flightEngine.setMode(FlightMode.PLAYING)
        }
    }

    fun stop() {
        if (uiState.value.mode.isPlaying)
            flightEngine.setMode(FlightMode.IDLE)
    }

    fun setAiEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.update("playAiTraffic", enabled)
        }
    }

    fun changePlaybackSpeed(speed: Double) {
        update {
            it.copy(
                playbackSpeed = speed
            )
        }
    }

    private fun modeToState(mode: FlightMode): TextToggleState {
        return when (mode) {
            FlightMode.PLAYING -> TextToggleState.Pause
            FlightMode.PAUSE_PLAYING -> TextToggleState.Resume
            else -> TextToggleState.Start
        }
    }
}