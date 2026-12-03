package com.innofy.flightecho.feature.logbook

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.rememberDialogState
import com.innofy.flightecho.feature.AppDialogWindow
import com.innofy.flightecho.persistence.dto.FlightWithObjects

@Composable
fun LogbookDialog(
    onConfirm: (FlightWithObjects) -> Unit,
    onCloseRequest: () -> Unit
) {
    AppDialogWindow(
        title = "Logbook",
        state = rememberDialogState(size = DpSize(700.dp, 500.dp)),
        onCloseRequest = onCloseRequest
    ) {
        LogbookScreen(
            onConfirm = onConfirm,
            onClose = onCloseRequest
        )
    }
}