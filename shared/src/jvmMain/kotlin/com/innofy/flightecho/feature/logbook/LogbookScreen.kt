package com.innofy.flightecho.feature.logbook

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.innofy.flightecho.flight.core.formatSimTime
import com.innofy.flightecho.persistence.dto.FlightWithObjects
import com.innofy.flightecho.utils.instantCombinedClickable
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LogbookScreen(
    onConfirm: (FlightWithObjects) -> Unit,
    onClose: () -> Unit
) {
    val viewModel: LogbookViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsState()
    var selectedFlight by remember { mutableStateOf<FlightWithObjects?>(null) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .widthIn(min = 700.dp)
            .heightIn(max = 500.dp)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Text("ID", textAlign = TextAlign.Center, modifier = Modifier.weight(0.5f))
            Text("Name", textAlign = TextAlign.Center, modifier = Modifier.weight(2f))
            Text("Route", textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            Text("Duration", textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        }

        HorizontalDivider()

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (uiState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (uiState.flights.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No flights found",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(
                    items = uiState.flights,
                    key = { it.flight.id }
                ) { flight ->
                    val interactionSource =
                        remember(flight.flight.id) { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .padding(vertical = 0.dp)
                            .background(
                                if (selectedFlight == flight)
                                    MaterialTheme.colorScheme.primaryContainer
                                else
                                    Color.Transparent
                            ).instantCombinedClickable(
                                interactionSource = interactionSource,
                                indication = ripple(),
                                onClick = {
                                    selectedFlight = flight
                                },
                                onDoubleClick = {
                                    selectedFlight = flight
                                    onConfirm(flight)
                                }
                            ),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 16.dp)
                        ) {
                            Text(
                                text = "#${flight.flight.id}",
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(0.5f)
                            )

                            Text(
                                text = flight.flight.name ?: "Unnamed",
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(2f)
                            )

                            Text(
                                text = "${flight.departureAirport ?: "ZZZZ"} ➔ ${flight.arrivalAirport ?: "ZZZZ"}",
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )

                            Text(
                                text = flight.duration.formatSimTime(),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    HorizontalDivider()
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                enabled = selectedFlight != null,
                onClick = {
                    showDeleteConfirmation = true
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text("Delete")
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = onClose) {
                    Text("Cancel")
                }
                Button(
                    enabled = selectedFlight != null,
                    onClick = {
                        selectedFlight?.let { onConfirm(it) }
                    }
                ) {
                    Text("Ok")
                }
            }
        }

        /*Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
        ) {
            Button(onClick = onClose) {
                Text("Cancel")
            }
            Button(
                enabled = selectedFlight != null,
                onClick = {
                    selectedFlight?.let { onConfirm(it.flight.id) }
                }
            ) {
                Text("Ok")
            }
        }*/
    }

    if (showDeleteConfirmation && selectedFlight != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Delete Flight") },
            text = { Text("Are you sure you want to delete flight \"${selectedFlight?.flight?.name ?: selectedFlight?.flight?.id}\"? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        selectedFlight?.let { flight ->
                            viewModel.deleteFlight(flight.flight)
                            selectedFlight = null
                        }
                        showDeleteConfirmation = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                Button(onClick = { showDeleteConfirmation = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}