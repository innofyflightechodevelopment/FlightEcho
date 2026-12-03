package com.innofy.flightecho.feature.dashboard.components

import androidx.lifecycle.viewModelScope
import com.innofy.flightecho.core.ViewModel
import com.innofy.flightecho.flight.systems.AiSpawner
import com.innofy.flightecho.flight.systems.FrameReceiver
import com.innofy.flightecho.settings.SettingsManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FlightControlsUiState(
    val activeAiCount: Int = 0,
    val totalRecordedAiCount: Int = 0,
    val staleAiCount: Int = 0,
    val pendingCount: Int = 0,
    val spawningCount: Int = 0,
    val spawnedCount: Int = 0,
    val idleCount: Int = 0,
    val syncTime: Boolean = false
)

class FlightControlsCardViewModel(
    val frameReceiver: FrameReceiver,
    val aiSpawner: AiSpawner,
    val settingsManager: SettingsManager
) : ViewModel<FlightControlsUiState>(FlightControlsUiState()) {
    override val uiState = combine(frameReceiver.state, aiSpawner.state, settingsManager.settings)
    { recordState, aiState, settings ->
        FlightControlsUiState(
            activeAiCount = recordState.activeAiCount,
            totalRecordedAiCount = recordState.totalRecordedAiCount,
            staleAiCount = recordState.staleAiCount,
            pendingCount = aiState.pendingCount,
            spawningCount = aiState.spawningCount,
            spawnedCount = aiState.spawnedCount,
            idleCount = aiState.idleCount,
            syncTime = settings.syncTime
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = FlightControlsUiState()
    )

    fun setSyncTimeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.update("syncTime", enabled)
        }
    }

    fun clearSpawnedAi() {
        aiSpawner.clear()
    }
}