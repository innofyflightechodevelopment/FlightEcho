package com.innofy.flightecho.settings

import com.innofy.flightecho.theme.ThemeMode
import io.github.mlmgames.settings.core.annotations.CategoryDefinition
import io.github.mlmgames.settings.core.annotations.Persisted
import io.github.mlmgames.settings.core.annotations.Setting
import io.github.mlmgames.settings.core.types.Dropdown
import kotlinx.serialization.Serializable

@CategoryDefinition(order = 0)
object General

@CategoryDefinition(order = 1)
object Traffic

@Serializable
data class AppSettings(
    @Setting(
        title = "Language",
        category = General::class,
        type = Dropdown::class,
        options = ["English", "Turkish"]
    )
    val language: String = "en",

    @Persisted
    val themeMode: ThemeMode = ThemeMode.SYSTEM,

    @Persisted
    val windowX: Float = 100f,

    @Persisted
    val windowY: Float = 100f,

    @Persisted
    val packageFolder: String? = null,

    @Persisted
    val recordAiTraffic: Boolean = false,

    @Persisted
    val playAiTraffic: Boolean = false,

    @Persisted
    val syncTime: Boolean = false
)