package com.innofy.flightecho.feature.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import com.innofy.flightecho.feature.components.BlinkingText
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun StatusCard() {
    val viewModel: StatusCardViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsState()

    Column(
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        BlinkingText(
            stringResource(uiState.simStatus.message),
            enabled = !uiState.simStatus.isReady,
            color = MaterialTheme.colorScheme.primary
        )
        Text(uiState.simStatus.name)
        Text("Profile: ${uiState.activeProfile.name}")
    }
}