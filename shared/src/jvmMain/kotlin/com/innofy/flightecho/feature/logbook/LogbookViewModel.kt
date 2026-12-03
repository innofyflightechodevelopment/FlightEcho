package com.innofy.flightecho.feature.logbook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.innofy.flightecho.persistence.LogbookDatabase
import com.innofy.flightecho.persistence.dto.FlightWithObjects
import com.innofy.flightecho.persistence.entities.FlightEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LogbookUiState(
    val flights: List<FlightWithObjects> = emptyList(),
    val isLoading: Boolean = true
)

class LogbookViewModel(
    private val database: LogbookDatabase
) : ViewModel() {
    val uiState = database.flightDao()
        .getFlowWithObjects()
        .map { flights ->
            LogbookUiState(
                flights = flights,
                isLoading = false
            )
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            LogbookUiState()
        )

    fun deleteFlight(flight: FlightEntity) {
        viewModelScope.launch {
            database.flightDao().delete(flight)
        }
    }
}