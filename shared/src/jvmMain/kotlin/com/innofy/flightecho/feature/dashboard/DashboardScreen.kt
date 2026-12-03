package com.innofy.flightecho.feature.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.innofy.flightecho.feature.dashboard.components.FlightControlsCard
import com.innofy.flightecho.feature.dashboard.components.LogbookCard
import com.innofy.flightecho.feature.dashboard.components.PlayingCard
import com.innofy.flightecho.feature.dashboard.components.RecordingCard
import com.innofy.flightecho.feature.dashboard.components.StatusCard
import com.innofy.flightecho.feature.dashboard.components.TimelineCard
import com.innofy.flightecho.feature.logbook.LogbookDialog
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DashboardScreen() {
    val viewModel: DashboardViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsState()

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatusCard()
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
        LogbookCard(
            onLogbookClick = viewModel::showLogbookDialog
        )
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
        RecordingCard()
        PlayingCard()
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
        FlightControlsCard()
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
        //Spacer(Modifier.weight(1f))
        TimelineCard()
        Spacer(Modifier.height(72.dp))
    }

    if (uiState.showLogbookDialog) {
        LogbookDialog(
            onConfirm = viewModel::openFlight,
            onCloseRequest = viewModel::hideLogbookDialog
        )
    }
}