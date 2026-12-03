package com.innofy.flightecho

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import flightecho.shared.generated.resources.Res
import flightecho.shared.generated.resources.language_en
import flightecho.shared.generated.resources.language_th
import flightecho.shared.generated.resources.language_tr

object AppLanguage {
    val languages = listOf(
        Res.string.language_en to "en",
        Res.string.language_tr to "tr",
        Res.string.language_th to "th"
    )

    var current by mutableStateOf<String?>(null)
}

@Composable
fun AppEnvironment(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalAppLocale provides AppLanguage.current
    ) {
        content()
    }
}