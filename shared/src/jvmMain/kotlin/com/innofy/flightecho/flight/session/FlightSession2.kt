package com.innofy.flightecho.flight.session

import com.innofy.flightecho.flight.logbook.ActiveFlight
import com.innofy.flightecho.flight.profile.ActiveProfile
import com.innofy.flightecho.flight.profile.Profile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger
import kotlin.properties.ReadOnlyProperty

/*sealed interface FlightSession2 {
    val id: Int

    val isRecord get() = this is RecordSession
    val isPlay get() = this is PlaySession

    val isActive: Boolean get() = current?.id == id

    companion object {
        private val _session = MutableStateFlow<SessionType?>(null)
        val session = _session.asStateFlow()

        val current: SessionType? get() = _session.value

        private val sessionCounter = AtomicInteger(1)

        fun record(
            activeProfile: ActiveProfile.Active,
            activeFlight: ActiveFlight.Active,
            profiles: List<Profile>
        ) {
            _session.value = RecordSession(
                id = sessionCounter.getAndIncrement(),
                activeProfile = activeProfile,
                activeFlight = activeFlight,
                profiles = profiles
            )
        }

        fun play(activeFlight: ActiveFlight.Active) {
            _session.value = PlaySession(
                id = sessionCounter.getAndIncrement(),
                activeFlight = activeFlight
            )
        }

        fun stop() {
            _session.value = null
        }
    }

    data class RecordSession(
        override val id: Int,
        val activeProfile: ActiveProfile.Active,
        val activeFlight: ActiveFlight.Active,
        val profiles: List<Profile>
    ) : SessionType

    data class PlaySession(
        override val id: Int,
        val activeFlight: ActiveFlight.Active
    ) : SessionType
}

inline fun <reified T : SessionType> session(
    scope: CoroutineScope
): ReadOnlyProperty<Any?, SessionState<T>> {
    return session(scope, null, null)
}

inline fun <reified T : SessionType> session(
    scope: CoroutineScope,
    noinline onStart: suspend (session: SessionState<T>) -> Unit
): ReadOnlyProperty<Any?, SessionState<T>> {
    return session(scope, onStart, null)
}

inline fun <reified T : SessionType> session(
    scope: CoroutineScope? = null,
    noinline onStart: (suspend (session: SessionState<T>) -> Unit)? = null,
    noinline onStop: (suspend () -> Unit)? = null
): ReadOnlyProperty<Any?, SessionState<T>> {
    val state = SessionState.get(T::class.java)

    scope?.launch {
        var activeSessionId: Int? = null

        session.collect { currentSession ->
            if (currentSession is T) {
                if (activeSessionId != currentSession.id) {
                    activeSessionId = currentSession.id
                    onStart?.invoke(state)
                }
            } else {
                if (activeSessionId != null) {
                    activeSessionId = null
                    state.clear()
                    onStop?.invoke()
                }
            }
        }
    }

    return ReadOnlyProperty { _, _ -> state }
}*/