package com.innofy.flightecho.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import io.github.mlmgames.settings.core.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SettingsManager(dataStore: DataStore<Preferences>) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mutex = Mutex()

    private val repository = SettingsRepository<AppSettings>(
        dataStore = dataStore,
        schema = AppSettingsSchema
    )

    val flow = repository.flow

    val settings = flow
        .stateIn(
            scope = scope,
            started = SharingStarted.WhileSubscribed(),
            initialValue = AppSettingsSchema.default
        )

    suspend fun update(name: String, value: Any?) {
        repository.set(name, value)
    }

    suspend fun update(
        transform: AppSettings.() -> AppSettings
    ) = mutex.withLock {
        val current = settings.first()
        val updated = current.transform()

        if (current.language != updated.language)
            update("language", updated.language)

        if (current.windowX != updated.windowX)
            update("windowX", updated.windowX)

        if (current.windowY != updated.windowY)
            update("windowY", updated.windowY)

        if (current.recordAiTraffic != updated.recordAiTraffic)
            update("recordingAiTraffic", updated.recordAiTraffic)

        if (current.playAiTraffic != updated.playAiTraffic)
            update("playAiTraffic", updated.playAiTraffic)
    }
}