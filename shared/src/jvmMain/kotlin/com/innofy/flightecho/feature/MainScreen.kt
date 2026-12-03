package com.innofy.flightecho.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.innofy.flightecho.feature.dashboard.DashboardScreen
import com.innofy.flightecho.feature.navigator.AppDestination
import com.innofy.flightecho.feature.navigator.AppNavigator
import com.innofy.flightecho.feature.settings.SettingsDialog
import com.innofy.flightecho.getPlatform
import com.innofy.flightecho.utils.UpdaterManager
import flightecho.shared.generated.resources.Res
import flightecho.shared.generated.resources.copyright
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
fun MainScreen() {
    val scope = rememberCoroutineScope()
    var showSettingsDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        AppMenu(
            onClick = {
                when (it.id) {
                    "Settings" -> {
                        AppNavigator.navigate(AppDestination.Settings())
                    }

                    "CheckUpdates" -> {
                        scope.launch {
                            UpdaterManager.checkForUpdates()
                        }
                    }

                    else -> {}
                }
            },
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            DashboardScreen()
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            Text(
                text = stringResource(Res.string.copyright),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "v${getPlatform().version}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }

    if (showSettingsDialog) {
        SettingsDialog(
            onDismissRequest = { showSettingsDialog = false }
        )
    }
}