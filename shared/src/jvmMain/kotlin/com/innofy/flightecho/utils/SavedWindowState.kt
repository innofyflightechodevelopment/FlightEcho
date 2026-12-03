package com.innofy.flightecho.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.rememberWindowState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.withContext
import java.util.prefs.Preferences
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
@Composable
fun rememberSavedWindowState(
    key: String = "main-window",
    defaultPosition: DpOffset = DpOffset(100.dp, 100.dp),
    size: DpSize = DpSize(800.dp, 600.dp)
): WindowState {
    val preferences = remember(key) {
        Preferences.userRoot()
            .node("my-application/windows")
            .node(key)
    }

    val initialPosition = remember(preferences, defaultPosition) {
        val x = preferences.getFloat("x", Float.NaN)
        val y = preferences.getFloat("y", Float.NaN)

        if (x.isFinite() && y.isFinite()) {
            WindowPosition.Absolute(x.dp, y.dp)
        } else {
            WindowPosition.Absolute(defaultPosition.x, defaultPosition.y)
        }
    }

    val state = rememberWindowState(
        position = initialPosition,
        size = size
    )

    LaunchedEffect(state, preferences) {
        snapshotFlow { state.position }
            .filterIsInstance<WindowPosition.Absolute>()
            .distinctUntilChanged()
            .debounce(300.milliseconds)
            .collect { pos ->
                if (pos.x.isSpecified && pos.y.isSpecified &&
                    pos.x.value.isFinite() && pos.y.value.isFinite()
                ) {
                    withContext(Dispatchers.IO) {
                        preferences.putFloat("x", pos.x.value)
                        preferences.putFloat("y", pos.y.value)
                        preferences.flush()
                    }
                }
            }
    }

    return state
}