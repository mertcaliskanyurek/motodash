package com.mertcaliskanyurek.motodash.domain.theme

import com.mertcaliskanyurek.motodash.domain.model.ThemeMode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AmbientLightThemeResolverTest {

    @Test
    fun explicitDayAndNightOverrideEverything() {
        assertFalse(
            AmbientLightThemeResolver.shouldUseDarkTheme(
                themeMode = ThemeMode.DAY,
                ambientLux = 0f,
                systemDarkTheme = true,
                previousDark = true
            )
        )
        assertTrue(
            AmbientLightThemeResolver.shouldUseDarkTheme(
                themeMode = ThemeMode.NIGHT,
                ambientLux = 10_000f,
                systemDarkTheme = false,
                previousDark = false
            )
        )
    }

    @Test
    fun autoFallsBackToSystemThemeWhenLuxUnavailable() {
        assertTrue(AmbientLightThemeResolver.shouldUseDarkTheme(ThemeMode.AUTO, null, true, false))
        assertFalse(AmbientLightThemeResolver.shouldUseDarkTheme(ThemeMode.AUTO, null, false, true))
    }

    @Test
    fun autoAppliesHysteresisBandBetween80And200Lux() {
        assertFalse(AmbientLightThemeResolver.shouldUseDarkTheme(ThemeMode.AUTO, 200f, true, true))
        assertTrue(AmbientLightThemeResolver.shouldUseDarkTheme(ThemeMode.AUTO, 80f, false, false))
        assertTrue(AmbientLightThemeResolver.shouldUseDarkTheme(ThemeMode.AUTO, 120f, false, true))
        assertFalse(AmbientLightThemeResolver.shouldUseDarkTheme(ThemeMode.AUTO, 120f, true, false))
    }
}
