package com.innofy.flightecho

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.window.WindowState
import com.innofy.flightecho.settings.SettingsManager
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import org.koin.compose.koinInject
import kotlin.time.Duration.Companion.milliseconds

data class WindowBounds(
    val x: Float,
    val y: Float
)

@OptIn(FlowPreview::class)
@Composable
fun WindowStateObserver(
    windowState: WindowState
) {
    val settingsManager: SettingsManager = koinInject()

    LaunchedEffect(windowState) {
        snapshotFlow {
            val position = windowState.position

            if (position.isSpecified && position.x.value.isFinite() && position.y.value.isFinite()) {
                WindowBounds(
                    x = position.x.value,
                    y = position.y.value
                )
            } else {
                null
            }
        }
            .filterNotNull()
            .distinctUntilChanged()
            .debounce(500.milliseconds)
            .collect { bounds ->
                settingsManager.update {
                    copy(
                        windowX = bounds.x,
                        windowY = bounds.y
                    )
                }
            }
    }
}