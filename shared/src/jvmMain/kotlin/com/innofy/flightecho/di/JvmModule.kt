package com.innofy.flightecho.di

import com.innofy.flightecho.AppViewModel
import com.innofy.flightecho.feature.dashboard.DashboardViewModel
import com.innofy.flightecho.feature.dashboard.components.FlightControlsCardViewModel
import com.innofy.flightecho.feature.dashboard.components.LogbookCardViewModel
import com.innofy.flightecho.feature.dashboard.components.PlayingCardViewModel
import com.innofy.flightecho.feature.dashboard.components.RecordingCardViewModel
import com.innofy.flightecho.feature.dashboard.components.StatusCardViewModel
import com.innofy.flightecho.feature.dashboard.components.TimelineCardViewModel
import com.innofy.flightecho.feature.logbook.LogbookViewModel
import com.innofy.flightecho.flight.frame.FrameStore
import com.innofy.flightecho.flight.systems.AiSpawner
import com.innofy.flightecho.flight.systems.FacilitySystem
import com.innofy.flightecho.flight.systems.BehaviorEngine
import com.innofy.flightecho.flight.systems.FlightEngine
import com.innofy.flightecho.flight.systems.FrameBroadcast
import com.innofy.flightecho.flight.systems.FrameReceiver
import com.innofy.flightecho.flight.systems.IFlightSystem
import com.innofy.flightecho.flight.systems.UserSystem
import com.innofy.flightecho.persistence.DatabaseFactory
import com.innofy.flightecho.settings.SettingsManager
import com.innofy.flightecho.sim.SimConnectTest
import com.innofy.simcall.SimCallManager
import com.innofy.simcall.SimCallManager2
import io.github.mlmgames.settings.core.datastore.createSettingsDataStore
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.onClose
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val platformModule = module {
    single {
        createSettingsDataStore("FlightEcho")
    }

    single {
        DatabaseFactory.createLogbookDatabase()
    }

    singleOf(::SettingsManager)
    singleOf(::FrameStore)

    singleOf(::FlightEngine) {
        bind<IFlightSystem>()
        onClose { it?.dispose() }
    }

    singleOf(::FrameReceiver) {
        bind<IFlightSystem>()
        onClose { it?.dispose() }
    }

    singleOf(::FrameBroadcast) {
        bind<IFlightSystem>()
        onClose { it?.dispose() }
    }

    singleOf(::AiSpawner) {
        bind<IFlightSystem>()
        onClose { it?.dispose() }
    }

    singleOf(::BehaviorEngine) {
        bind<IFlightSystem>()
        onClose { it?.dispose() }
    }

    singleOf(::UserSystem) {
        bind<IFlightSystem>()
        onClose { it?.dispose() }
    }

    singleOf(::FacilitySystem) {
        bind<IFlightSystem>()
        onClose { it?.dispose() }
    }

    single {
        SimCallManager("FlightEcho V5")
    }

    singleOf(::SimCallManager2)
    singleOf(::SimConnectTest)
    viewModelOf(::AppViewModel)
    viewModelOf(::DashboardViewModel)
    viewModelOf(::LogbookCardViewModel)
    viewModelOf(::StatusCardViewModel)
    viewModelOf(::RecordingCardViewModel)
    viewModelOf(::PlayingCardViewModel)
    viewModelOf(::FlightControlsCardViewModel)
    viewModelOf(::TimelineCardViewModel)
    viewModelOf(::LogbookViewModel)
}