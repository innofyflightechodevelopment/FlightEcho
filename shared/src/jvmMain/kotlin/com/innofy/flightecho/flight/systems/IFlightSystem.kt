package com.innofy.flightecho.flight.systems

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.koin.core.component.KoinComponent
import java.util.Collections
import java.util.IdentityHashMap

private val systemScopes =
    Collections.synchronizedMap(IdentityHashMap<IFlightSystem, CoroutineScope>())

val IFlightSystem.systemScope: CoroutineScope
    get() = synchronized(systemScopes) {
        systemScopes.getOrPut(this) {
            CoroutineScope(SupervisorJob() + Dispatchers.Main)
        }
    }

interface IFlightSystem {
    fun dispose() {
        synchronized(systemScopes) {
            systemScopes.remove(this)?.cancel()
        }
    }
}