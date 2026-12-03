package com.innofy.flightecho.flight.core

enum class FlightMode(
    val isRecording: Boolean = false,
    val isPauseRecording: Boolean = false,
    val isPlaying: Boolean = false,
    val isPausePlaying: Boolean = false,
    val isIdle: Boolean = false
) {
    IDLE(isIdle = true),
    RECORDING(isRecording = true),
    PAUSE_RECORDING(isRecording = true, isPauseRecording = true),
    PLAYING(isPlaying = true),
    PAUSE_PLAYING(isPlaying = true, isPausePlaying = true)
}