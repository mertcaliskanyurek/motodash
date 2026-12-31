package com.mertcaliskanyurek.motodash.domain.theme

import com.mertcaliskanyurek.motodash.domain.model.ThemeMode

object AmbientLightThemeResolver {
    const val DAY_LUX_THRESHOLD = 200f
    const val NIGHT_LUX_THRESHOLD = 80f

    fun shouldUseDarkTheme(
        themeMode: ThemeMode,
        ambientLux: Float?,
        systemDarkTheme: Boolean,
        previousDark: Boolean
    ): Boolean = when (themeMode) {
        ThemeMode.DAY -> false
        ThemeMode.NIGHT -> true
        ThemeMode.AUTO -> when {
            ambientLux == null -> systemDarkTheme
            ambientLux >= DAY_LUX_THRESHOLD -> false
            ambientLux <= NIGHT_LUX_THRESHOLD -> true
            else -> previousDark
        }
    }
}
