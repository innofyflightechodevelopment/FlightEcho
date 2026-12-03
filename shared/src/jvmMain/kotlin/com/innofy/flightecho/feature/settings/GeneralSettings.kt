package com.innofy.flightecho.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.innofy.flightecho.AppLanguage
import com.innofy.flightecho.flight.sim.SimulatorManager
import com.innofy.flightecho.settings.SettingsManager
import com.innofy.flightecho.theme.ThemeMode
import io.github.vinceglb.filekit.dialogs.FileKitDialogSettings
import io.github.vinceglb.filekit.dialogs.compose.rememberDirectoryPickerLauncher
import io.github.vinceglb.filekit.path
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun GeneralSettings() {
    val scope = rememberCoroutineScope()
    val settingsManager: SettingsManager = koinInject()
    val settings by settingsManager.settings.collectAsState()
    val directoryLauncher = rememberDirectoryPickerLauncher(
        dialogSettings = FileKitDialogSettings("Klasör Seçin")
    ) { directory ->
        scope.launch {
            settingsManager.update("packageFolder", directory?.path)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            var expanded by remember { mutableStateOf(false) }

            val selectedLanguage = AppLanguage.languages.firstOrNull {
                it.second == AppLanguage.current
            } ?: AppLanguage.languages.first()

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Language",
                    style = MaterialTheme.typography.titleMedium
                )

                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val menuWidth = maxWidth

                    OutlinedButton(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(selectedLanguage.first),
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null
                        )
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = {
                            expanded = false
                        },
                        modifier = Modifier
                            .width(menuWidth)
                    ) {
                        AppLanguage.languages.forEach { language ->
                            DropdownMenuItem(
                                text = {
                                    Text(stringResource(language.first))
                                },
                                onClick = {
                                    expanded = false
                                    AppLanguage.current = language.second
                                    scope.launch {
                                        settingsManager.update("language", AppLanguage.current)
                                    }
                                },
                                trailingIcon = {
                                    if (AppLanguage.current == language.second) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .width(menuWidth)
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Theme",
                style = MaterialTheme.typography.titleMedium
            )

            var themeExpanded by remember { mutableStateOf(false) }
            val themeModes = listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK)
            val currentThemeMode = settings.themeMode

            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth()
            ) {
                val menuWidth = maxWidth

                OutlinedButton(
                    onClick = { themeExpanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = currentThemeMode.name.lowercase()
                            .replaceFirstChar { it.uppercase() },
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null
                    )
                }

                DropdownMenu(
                    expanded = themeExpanded,
                    onDismissRequest = { themeExpanded = false },
                    modifier = Modifier.width(menuWidth)
                ) {
                    themeModes.forEach { mode ->
                        DropdownMenuItem(
                            text = {
                                Text(mode.name.lowercase().replaceFirstChar { it.uppercase() })
                            },
                            onClick = {
                                themeExpanded = false
                                scope.launch {
                                    settingsManager.update("themeMode", mode)
                                }
                            },
                            trailingIcon = {
                                if (currentThemeMode == mode) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null
                                    )
                                }
                            },
                            modifier = Modifier.width(menuWidth)
                        )
                    }
                }
            }
        }

        // Package Folder Selection Section
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Package Folder",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = settings.packageFolder ?: "",
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                maxLines = 1,
                placeholder = { Text("Select packages folder...") },
                modifier = Modifier.fillMaxWidth()
            )

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                OutlinedButton(
                    onClick = {
                        directoryLauncher.launch()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Browse")
                }
            }
        }

        // Detected Simulators Section
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Detected Simulators",
                style = MaterialTheme.typography.titleMedium
            )

            val installedSimulators = remember { SimulatorManager.detectInstalledSimulators() }
            var simExpanded by remember { mutableStateOf(false) }

            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth()
            ) {
                val menuWidth = maxWidth

                OutlinedButton(
                    onClick = { simExpanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (installedSimulators.isEmpty()) "No simulators detected" else "Select from detected simulators...",
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null
                    )
                }

                DropdownMenu(
                    expanded = simExpanded,
                    onDismissRequest = { simExpanded = false },
                    modifier = Modifier.width(menuWidth)
                ) {
                    if (installedSimulators.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No simulators found") },
                            onClick = { simExpanded = false }
                        )
                    } else {
                        installedSimulators.forEach { sim ->
                            val simName = "${
                                sim.version.name.replace(
                                    '_',
                                    ' '
                                )
                            } (${sim.installType.name.replace('_', ' ')})"
                            val pathText = sim.packagesPath?.absolutePath ?: "Path not found"
                            DropdownMenuItem(
                                text = {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(simName, style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            pathText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                onClick = {
                                    simExpanded = false
                                    sim.packagesPath?.absolutePath?.let { path ->
                                        scope.launch {
                                            settingsManager.update("packageFolder", path)
                                        }
                                    }
                                },
                                modifier = Modifier.width(menuWidth)
                            )
                        }
                    }
                }
            }
        }
    }
}