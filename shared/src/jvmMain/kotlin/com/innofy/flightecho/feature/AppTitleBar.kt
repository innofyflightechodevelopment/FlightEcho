package com.innofy.flightecho.feature

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.ComposeDialog
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowScope
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.rememberWindowState

@Composable
fun WindowScope.AppTitleBar(
    title: String,
    state: WindowState = rememberWindowState(),
    onCloseRequest: () -> Unit
) {
    WindowDraggableArea {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                modifier = Modifier.padding(start = 16.dp)
            )

            Spacer(Modifier.weight(1f))

            if (window !is ComposeDialog) {
                IconButton(
                    onClick = {
                        state.isMinimized = true
                    }
                ) {
                    Icon(Icons.Default.Minimize, null)
                }

                IconButton(
                    enabled = false,
                    onClick = {
                    }
                ) {
                    Icon(Icons.Default.CropSquare, null)
                }
            }

            IconButton(
                onClick = onCloseRequest
            ) {
                Icon(Icons.Default.Close, null)
            }
        }
    }
}