package com.innofy.flightecho.flight.core

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

val simScope get() = CoroutineScope(SupervisorJob() + Dispatchers.Main)
val simConnectScope get() = CoroutineScope(SupervisorJob() + SimDispatchers.createDispatcher("SimConnect-Thread"))
val simCallScope get() = CoroutineScope(SupervisorJob() + SimDispatchers.createDispatcher("SimCall-Thread"))

val simConnectTestScope get() = CoroutineScope(SupervisorJob() + SimDispatchers.createDispatcher("SimConnectTest-Thread"))
val simCallTestScope get() = CoroutineScope(SupervisorJob() + SimDispatchers.createDispatcher("SimCallTest-Thread"))