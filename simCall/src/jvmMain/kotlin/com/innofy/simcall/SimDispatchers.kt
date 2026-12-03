package com.innofy.simcall

import kotlinx.coroutines.asCoroutineDispatcher
import java.util.concurrent.Executors

object SimDispatchers {
    fun createDispatcher(name: String) =
        Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, name)
        }.asCoroutineDispatcher()
}