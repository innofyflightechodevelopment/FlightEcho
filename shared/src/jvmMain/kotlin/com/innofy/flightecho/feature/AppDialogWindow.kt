package com.innofy.flightecho.feature

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogState
import androidx.compose.ui.window.DialogWindow
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberDialogState
import com.innofy.flightecho.AppEnvironment
import com.innofy.flightecho.settings.SettingsManager
import com.innofy.flightecho.theme.AppTheme
import com.innofy.flightecho.utils.LocalFrameWindowScope
import org.koin.compose.koinInject

sealed interface StartupPosition {
    fun toPosition(owner: ComposeWindow, state: DialogState, density: Density): WindowPosition

    data object CenterOwner : StartupPosition {
        override fun toPosition(
            owner: ComposeWindow,
            state: DialogState,
            density: Density
        ): WindowPosition {
            val locationOnScreen = owner.locationOnScreen

            return with(density) {
                owner.size.let { ownerSize ->
                    val [ownerWidth, ownerHeight] = Pair(
                        ownerSize.width.toDp(),
                        ownerSize.height.toDp()
                    )
                    val [offsetX, offsetY] = Pair(
                        (ownerWidth - state.size.width) / 2,
                        (ownerHeight - state.size.height) / 2
                    )

                    WindowPosition.Absolute(
                        x = (locationOnScreen.x.toDp() + offsetX),
                        y = (locationOnScreen.y.toDp() + offsetY)
                    )
                }
            }
        }
    }
}

@Composable
fun AppDialogWindow(
    title: String,
    state: DialogState = rememberDialogState(),
    startupPosition: StartupPosition = StartupPosition.CenterOwner,
    onCloseRequest: () -> Unit,
    content: @Composable () -> Unit
) {
    val owner = LocalFrameWindowScope.current ?: return
    val settingsManager: SettingsManager = koinInject()
    val settings by settingsManager.settings.collectAsState()

    DialogWindow(
        title = title,
        onCloseRequest = onCloseRequest,
        undecorated = true,
        resizable = false,
        transparent = true,
        state = state,
    ) {
        val density = LocalDensity.current

        LaunchedEffect(Unit) {
            state.position = startupPosition.toPosition(owner.window, state, density)
        }

        AppEnvironment {
            AppTheme(settings.themeMode) {
                Surface(
                    modifier = Modifier.fillMaxWidth()
                        .border(
                            width = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(16.dp)
                        ),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column {
                        AppTitleBar(
                            title = title,
                            onCloseRequest = onCloseRequest
                        )
                        content()
                    }
                }
            }
        }
    }
}