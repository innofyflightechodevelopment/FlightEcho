package com.innofy.flightecho.feature.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.innofy.flightecho.flight.logbook.ActiveFlight
import com.innofy.flightecho.flight.profile.ProfileManager
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LogbookCard(onLogbookClick: () -> Unit) {
    val viewModel: LogbookCardViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val activeFlight = uiState.activeFlight

    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (activeFlight is ActiveFlight.Active) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "#${activeFlight.id}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        val profile = remember(activeFlight.profileId) {
                            ProfileManager.findProfileById(activeFlight.profileId)
                        }

                        val profileText = profile?.let { "${it.name} v${it.version}" }
                            ?: activeFlight.profileId?.replace('_', ' ')
                            ?: "No Profile"

                        Badge(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ) {
                            Text(
                                text = profileText,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    val departureAirport = activeFlight.departureAirport ?: "???"
                    val arrivalAirport = activeFlight.arrivalAirport

                    val routeText = if (uiState.mode.isRecording) {
                        "$departureAirport ➔ En Route"
                    } else {
                        "$departureAirport ➔ $arrivalAirport"
                    }

                    Text(
                        text = routeText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                Text(
                    text = "Open a flight from Logbook or start a new recording.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Button(onClick = onLogbookClick) {
            Text("Logbook")
        }
    }
}