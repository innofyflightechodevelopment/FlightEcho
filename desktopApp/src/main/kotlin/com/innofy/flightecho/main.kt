package com.innofy.flightecho

import androidx.compose.ui.window.application
import com.innofy.flightecho.di.initKoin
import com.innofy.flightecho.di.platformModule
import com.innofy.flightecho.flight.systems.IFlightSystem
import com.innofy.simcall.ensureSimConnectConfig
import org.koin.core.context.GlobalContext

fun main() {
    ensureSimConnectConfig()

    initKoin(modules = listOf(platformModule))

    GlobalContext.get().getAll<IFlightSystem>()

    application {
        App()
    }
}