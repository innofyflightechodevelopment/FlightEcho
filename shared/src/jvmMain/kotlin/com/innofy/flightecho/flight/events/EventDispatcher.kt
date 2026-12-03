package com.innofy.flightecho.flight.events

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

fun <E> eventSource() = EventDispatcher<E>()

interface EventSource<E> {
    val events: SharedFlow<E>

    fun dispatch(event: E)
}

class EventDispatcher<E> : EventSource<E> {
    private val _events = MutableSharedFlow<E>(extraBufferCapacity = 256)

    override val events = _events.asSharedFlow()

    override fun dispatch(event: E) {
        _events.tryEmit(event)
    }
}