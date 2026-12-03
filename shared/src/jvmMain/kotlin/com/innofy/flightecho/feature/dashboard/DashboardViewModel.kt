package com.innofy.flightecho.feature.dashboard

import com.innofy.flightecho.core.ViewModel
import com.innofy.flightecho.flight.core.FlightManager
import com.innofy.flightecho.persistence.dto.FlightWithObjects

data class DashboardUiState(
    val showLogbookDialog: Boolean = false
)

class DashboardViewModel : ViewModel<DashboardUiState>(DashboardUiState()) {
    fun openFlight(flight: FlightWithObjects) {
        FlightManager.openFlight(flight)

        hideLogbookDialog()
    }

    fun showLogbookDialog() {
        update {
            it.copy(
                showLogbookDialog = true
            )
        }
    }

    fun hideLogbookDialog() {
        update {
            it.copy(
                showLogbookDialog = false
            )
        }
    }
}