package com.innofy.flightecho.feature.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.innofy.flightecho.feature.components.TextToggleButton
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RecordingCard(modifier: Modifier = Modifier) {
    val viewModel: RecordingCardViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextToggleButton(
                state = uiState.state,
                enabled = uiState.canRecord,
                startText = "Record",
                onStateChange = viewModel::record
            )
            Button(
                enabled = uiState.canStop,
                onClick = viewModel::stop
            ) {
                Text("Stop")
            }
            ToggleButton(uiState.aiChecked, onCheckedChange = viewModel::setAiEnabled) {
                Text("AI")
            }
        }
    }
}