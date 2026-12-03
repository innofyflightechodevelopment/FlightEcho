package com.innofy.flightecho

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ApplicationScope
import com.innofy.flightecho.feature.AppWindow
import com.innofy.flightecho.feature.navigator.AppNavigatorContent
import com.innofy.flightecho.utils.AutoSizeWindow
import com.innofy.flightecho.utils.SnackbarManager
import com.innofy.flightecho.utils.WindowSizeMode
import com.innofy.flightecho.utils.rememberSavedWindowState
import flightecho.shared.generated.resources.Res
import flightecho.shared.generated.resources.app_name
import org.jetbrains.compose.resources.stringResource

@Composable
fun ApplicationScope.App() {
    //val viewModel: AppViewModel = koinViewModel()

    val state = rememberSavedWindowState(
        defaultPosition = DpOffset(100.dp, 100.dp),
        size = DpSize(450.dp, Dp.Unspecified)
    )

    AppWindow(
        title = stringResource(Res.string.app_name),
        state = state,
        onCloseRequest = ::exitApplication
    ) {
        AutoSizeWindow(
            mode = WindowSizeMode.PreferredHeight(
                width = 450.dp,
                minHeight = 140.dp,
                maxHeight = 950.dp
            ),
            state = state,
            extraHeight = 48.dp
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.TopCenter)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AppNavigatorContent()
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp)
                ) {
                    SnackbarHost(
                        hostState = SnackbarManager.snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 16.dp),
                        snackbar = { data ->
                            Snackbar(
                                action = if (data.visuals.actionLabel != null) {
                                    {
                                        TextButton(onClick = { data.performAction() }) {
                                            Text(
                                                data.visuals.actionLabel ?: "",
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                } else null,
                                dismissAction = if (data.visuals.withDismissAction) {
                                    {
                                        IconButton(onClick = { data.dismiss() }) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Dismiss"
                                            )
                                        }
                                    }
                                } else null,
                                actionOnNewLine = false
                            ) {
                                Text(data.visuals.message)
                            }
                        }
                    )
                }
            }
        }
    }
}