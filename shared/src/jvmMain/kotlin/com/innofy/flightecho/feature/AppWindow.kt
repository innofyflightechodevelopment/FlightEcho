package com.innofy.flightecho.feature

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import com.innofy.flightecho.AppEnvironment
import com.innofy.flightecho.settings.SettingsManager
import com.innofy.flightecho.theme.AppTheme
import com.innofy.flightecho.utils.LocalFrameWindowScope
import org.koin.compose.koinInject

@Composable
fun AppWindow(
    title: String,
    state: WindowState,
    onCloseRequest: () -> Unit,
    content: @Composable () -> Unit
) {
    val settingsManager: SettingsManager = koinInject()
    val settings by settingsManager.settings.collectAsState()

    Window(
        title = title,
        onCloseRequest = onCloseRequest,
        undecorated = true,
        resizable = true,
        transparent = true,
        state = state
    ) {
        CompositionLocalProvider(LocalFrameWindowScope provides this) {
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
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AppTitleBar(
                                title = title,
                                state = state,
                                onCloseRequest = onCloseRequest
                            )
                            content()
                        }
                    }
                }
            }
        }
    }
}