package com.innofy.flightecho.feature.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.innofy.flightecho.flight.logbook.ActiveFlight
import com.innofy.flightecho.flight.utils.toFixed
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TimelineCard(modifier: Modifier = Modifier) {
    val viewModel: TimelineCardViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = uiState.timeText,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = uiState.fps.toFixed(2),
                    fontSize = 20.sp
                )

                Text(
                    text = "fps",
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
        }

        Column {
            Slider(
                value = uiState.currentPosition.toFloat().coerceIn(0f, 1f),
                enabled = uiState.isSliderEnabled,
                onValueChange = { viewModel.seekTo(it.toDouble()) },
                modifier = Modifier.fillMaxWidth()
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()

                                when (event.type) {
                                    PointerEventType.Press -> viewModel.updateDragging(true)
                                    PointerEventType.Release -> viewModel.updateDragging(false)
                                }
                            }
                        }
                    }
                    .onPointerEvent(PointerEventType.Scroll) { event ->
                        val duration = if (uiState.activeFlight is ActiveFlight.Active)
                            (uiState.activeFlight as ActiveFlight.Active).duration
                        else
                            Duration.ZERO
                        val scroll = event.changes.first().scrollDelta

                        val delta = when {
                            event.keyboardModifiers.isShiftPressed -> {
                                if (scroll.x != 0f) scroll.x else scroll.y
                            }

                            else -> scroll.y
                        }

                        val step = when {
                            event.keyboardModifiers.isCtrlPressed -> 5f
                            event.keyboardModifiers.isShiftPressed -> 10f
                            else -> 1f
                        }

                        val scrollOffset = (delta * step).toDouble().seconds

                        val time =
                            (uiState.currentTime - scrollOffset).coerceIn(
                                Duration.ZERO,
                                duration
                            )

                        viewModel.seekTo(time)
                    }
            )
        }
    }
}