package com.innofy.simcall

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

val simConnectScope get() = CoroutineScope(SupervisorJob() + SimDispatchers.createDispatcher("SimConnect-Thread"))
val simCallScope get() = CoroutineScope(SupervisorJob() + SimDispatchers.createDispatcher("SimCall-Thread"))

val simCallMainScope get() = CoroutineScope(SupervisorJob() + SimDispatchers.createDispatcher("SimCallMain-Thread"))
val simCallDispatchScope get() = CoroutineScope(SupervisorJob() + SimDispatchers.createDispatcher("SimCallDispatch-Thread"))