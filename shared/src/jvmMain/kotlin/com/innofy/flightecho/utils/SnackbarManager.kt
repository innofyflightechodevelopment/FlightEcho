package com.innofy.flightecho.utils

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult

object SnackbarManager {
    val snackbarHostState = SnackbarHostState()

    suspend fun showSnackbarShort(
        message: String,
        actionLabel: String? = null,
        withDismissAction: Boolean = false,
    ): SnackbarResult {
        return showSnackbar(
            message = message,
            actionLabel = actionLabel,
            withDismissAction = withDismissAction,
            duration = SnackbarDuration.Short
        )
    }

    suspend fun showSnackbarLong(
        message: String,
        actionLabel: String? = null,
        withDismissAction: Boolean = false,
    ): SnackbarResult {
        return showSnackbar(
            message = message,
            actionLabel = actionLabel,
            withDismissAction = withDismissAction,
            duration = SnackbarDuration.Long
        )
    }

    suspend fun showSnackbarIndefinite(
        message: String,
        actionLabel: String? = null,
        withDismissAction: Boolean = false,
    ): SnackbarResult {
        return showSnackbar(
            message = message,
            actionLabel = actionLabel,
            withDismissAction = withDismissAction,
            duration = SnackbarDuration.Indefinite
        )
    }

    suspend fun showSnackbar(
        message: String,
        actionLabel: String? = null,
        withDismissAction: Boolean = false,
        duration: SnackbarDuration =
            if (actionLabel == null) SnackbarDuration.Short else SnackbarDuration.Indefinite
    ): SnackbarResult {
        return snackbarHostState.showSnackbar(
            message = message,
            actionLabel = actionLabel,
            withDismissAction = withDismissAction,
            duration = duration
        )
    }
}