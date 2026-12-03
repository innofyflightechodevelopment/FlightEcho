package com.innofy.flightecho.flight.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicInteger

object FlightSession {
    private val _currentState = MutableStateFlow<SessionState>(SessionState.Empty)
    val currentState = _currentState.asStateFlow()

    val current: SessionState get() = _currentState.value

    private val sessionCounter = AtomicInteger(1)

    fun startRecord() {
        _currentState.value.clear()
        _currentState.update { SessionState.Record(sessionCounter.getAndIncrement()) }
    }

    fun startPlay() {
        _currentState.value.clear()
        _currentState.update { SessionState.Play(sessionCounter.getAndIncrement()) }
    }

    fun stop() {
        _currentState.value.clear()
        _currentState.value = SessionState.Empty
    }
}