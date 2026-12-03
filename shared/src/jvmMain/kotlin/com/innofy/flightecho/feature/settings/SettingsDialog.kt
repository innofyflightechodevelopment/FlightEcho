package com.innofy.flightecho.feature.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import flightecho.shared.generated.resources.Res
import flightecho.shared.generated.resources.menu_settings
import org.jetbrains.compose.resources.stringResource

/**
 * Settings dialog component built with Material 3 [AlertDialog].
 *
 * Categories are placed horizontally at the top for maximum content width.
 *
 * @param onDismissRequest Callback invoked when the user closes or dismisses the dialog.
 * @param modifier Optional [Modifier] to customize the dialog container layout.
 */
@Composable
fun SettingsDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedCategory by remember {
        mutableStateOf(SettingsCategory.GENERAL)
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        icon = {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = stringResource(Res.string.menu_settings)
            )
        },
        title = {
            Text(
                text = stringResource(Res.string.menu_settings),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp)
            ) {
                PrimaryScrollableTabRow(
                    selectedTabIndex = selectedCategory.ordinal,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tab(
                        selected = selectedCategory == SettingsCategory.GENERAL,
                        onClick = { selectedCategory = SettingsCategory.GENERAL },
                        text = { Text("General") }
                    )
                    Tab(
                        selected = selectedCategory == SettingsCategory.TRAFFIC,
                        onClick = { selectedCategory = SettingsCategory.TRAFFIC },
                        text = { Text("Traffic") }
                    )
                }

                HorizontalDivider()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(top = 16.dp)
                ) {
                    when (selectedCategory) {
                        SettingsCategory.GENERAL -> GeneralSettings()
                        SettingsCategory.TRAFFIC -> TrafficSettings()
                        SettingsCategory.PROFILES -> TrafficSettings()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismissRequest
            ) {
                Text("Close")
            }
        },
        modifier = modifier.widthIn(min = 550.dp, max = 700.dp)
    )
}
