package com.innofy.flightecho

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

private val LocalDesktopLocale = staticCompositionLocalOf {
    Locale.getDefault().toLanguageTag()
}

actual object LocalAppLocale {
    actual val current: String
        @Composable
        get() = LocalDesktopLocale.current

    private var default: Locale? = null

    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        if (default == null)
            default = Locale.getDefault()

        val newLocale = when (value) {
            null -> default!!
            else -> Locale.forLanguageTag(value)
        }

        Locale.setDefault(newLocale)

        return LocalDesktopLocale.provides(newLocale.toLanguageTag())
    }
}