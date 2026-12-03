package com.innofy.flightecho.flight.session

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.properties.ReadOnlyProperty

inline fun <reified T : SessionState> session(
    scope: CoroutineScope
): ReadOnlyProperty<Any?, SessionState> {
    return session<T>(scope, null, null)
}

inline fun <reified T : SessionState> session(
    scope: CoroutineScope,
    noinline onStart: suspend (session: SessionState) -> Unit
): ReadOnlyProperty<Any?, SessionState> {
    return session<T>(scope, onStart, null)
}

inline fun <reified T : SessionState> session(
    scope: CoroutineScope? = null,
    noinline onStart: (suspend (session: SessionState) -> Unit)? = null,
    noinline onStop: (suspend () -> Unit)? = null
): ReadOnlyProperty<Any?, SessionState> {
    scope?.launch {
        var activeSessionId: Int? = null

        FlightSession.currentState.collect { state ->
            if (state is T) {
                if (activeSessionId != state.id) {
                    activeSessionId = state.id
                    onStart?.invoke(state)
                }
            } else {
                if (activeSessionId != null) {
                    activeSessionId = null
                    onStop?.invoke()
                }
            }
        }
    }

    return ReadOnlyProperty { _, _ -> FlightSession.current }
}