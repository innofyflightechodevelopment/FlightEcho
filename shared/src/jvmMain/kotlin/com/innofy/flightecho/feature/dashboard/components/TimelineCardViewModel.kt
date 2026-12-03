package com.innofy.flightecho.feature.dashboard.components

import androidx.lifecycle.viewModelScope
import com.innofy.flightecho.core.ViewModel
import com.innofy.flightecho.flight.core.FlightManager
import com.innofy.flightecho.flight.core.FlightMode
import com.innofy.flightecho.flight.core.formatSimTime
import com.innofy.flightecho.flight.logbook.ActiveFlight
import com.innofy.flightecho.flight.systems.FlightEngine
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

data class TimelineUiState(
    val mode: FlightMode = FlightMode.IDLE,
    val activeFlight: ActiveFlight = ActiveFlight.Empty,
    val currentTime: Duration = Duration.ZERO,
    val duration: Duration = Duration.ZERO,
    val currentPosition: Double = 0.0,
    val fps: Float = 0f,
    val isDragging: Boolean = false
) {
    val isSliderEnabled get() = mode.isPlaying || (mode.isIdle && activeFlight.isActive)

    val timeText: String get() = "${currentTime.formatSimTime()} / ${duration.formatSimTime()}"
}

private data class DragState(
    val isDragging: Boolean = false,
    val scrubTime: Duration = Duration.ZERO
)

class TimelineCardViewModel(
    val flightEngine: FlightEngine
) : ViewModel<TimelineUiState>(TimelineUiState()) {
    private val dragState = MutableStateFlow(DragState())

    @OptIn(FlowPreview::class)
    private val fps = flightEngine.telemetry
        .map { it.frameRate }
        .sample(250.milliseconds)
        .onStart { emit(flightEngine.telemetry.value.frameRate) }

    override val uiState = combine(
        flightEngine.mode,
        FlightManager.activeFlightFlow,
        flightEngine.telemetry,
        fps,
        dragState
    ) { mode, flight, telemetry, fps, drag ->
        val duration = if (flight is ActiveFlight.Active) flight.duration else telemetry.duration
        val isSliderEnabled = mode.isPlaying || (mode.isIdle && flight.isActive)

        val currentTime = when {
            !isSliderEnabled -> Duration.ZERO
            drag.isDragging -> drag.scrubTime.coerceIn(
                Duration.ZERO,
                duration
            ) // Sürüklerken doğrudan scrubTime
            else -> telemetry.flightTime.coerceIn(Duration.ZERO, duration)
        }

        val currentPosition = if (isSliderEnabled && duration > Duration.ZERO) {
            (currentTime / duration).coerceIn(0.0, 1.0) // Oran Duration / Duration ile hesaplanır
        } else {
            0.0
        }

        TimelineUiState(
            mode = mode,
            activeFlight = flight,
            currentTime = currentTime,
            duration = duration,
            currentPosition = currentPosition,
            fps = if (mode.isIdle) 0f else fps,
            isDragging = drag.isDragging
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = TimelineUiState()
    )

    fun updateDragging(isDragging: Boolean) {
        if (!isDragging)
            seekTo(dragState.value.scrubTime)

        dragState.update {
            it.copy(
                isDragging = isDragging,
                scrubTime = uiState.value.currentTime
            )
        }
    }

    fun seekTo(position: Double) {
        val duration = uiState.value.duration
        val normalized = position.coerceIn(0.0, 1.0)
        val scrubTime = (duration * normalized).coerceIn(Duration.ZERO, duration)

        dragState.update { it.copy(scrubTime = scrubTime) }
        flightEngine.seekTo(scrubTime)
    }

    fun seekTo(time: Duration) {
        val duration = uiState.value.duration
        val scrubTime = time.coerceIn(Duration.ZERO, duration)

        dragState.update { it.copy(scrubTime = scrubTime) }
        flightEngine.seekTo(time)
    }
}