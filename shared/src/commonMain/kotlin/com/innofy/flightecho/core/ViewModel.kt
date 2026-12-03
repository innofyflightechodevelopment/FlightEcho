package com.innofy.flightecho.core

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

abstract class ViewModel<S>(initialValue: S) : ViewModel() {
    protected val _uiState = MutableStateFlow(initialValue)

    open val uiState = _uiState.asStateFlow()

    fun update(transform: (S) -> S) {
        _uiState.update(transform)
    }
}