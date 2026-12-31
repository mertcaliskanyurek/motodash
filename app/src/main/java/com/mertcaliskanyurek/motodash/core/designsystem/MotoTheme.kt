package com.mertcaliskanyurek.motodash.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.mertcaliskanyurek.motodash.domain.model.BrandAccent

@Immutable
data class MotoColorTokens(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val onBackground: Color,
    val onSurfaceSecondary: Color,
    val accent: Color,
    val onAccent: Color,
    val danger: Color,
    val dangerContainer: Color,
    val safe: Color,
    val warning: Color
)

val LocalMotoColors = staticCompositionLocalOf {
    MotoColorTokens(
        isDark = true,
        background = MotoColors.NightBackground,
        surface = MotoColors.NightSurface,
        surfaceElevated = MotoColors.NightSurfaceElevated,
        border = MotoColors.NightBorder,
        onBackground = MotoColors.NightOnBackground,
        onSurfaceSecondary = MotoColors.NightOnSurfaceSecondary,
        accent = Color(BrandAccent.KTM_ORANGE.argb),
        onAccent = Color.Black,
        danger = MotoColors.DangerRed,
        dangerContainer = MotoColors.DangerRedContainerDark,
        safe = MotoColors.SafeGreen,
        warning = MotoColors.WarningAmber
    )
}

object MotoTheme {
    val colors: MotoColorTokens
        @Composable
        get() = LocalMotoColors.current
}

@Composable
fun MotoDashTheme(
    brandAccent: BrandAccent = BrandAccent.KTM_ORANGE,
    isDarkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val accent = Color(brandAccent.argb)
    val onAccent = if (brandAccent.onAccentDarkText) Color.Black else Color.White

    val tokens = if (isDarkTheme) {
        MotoColorTokens(
            isDark = true,
            background = MotoColors.NightBackground,
            surface = MotoColors.NightSurface,
            surfaceElevated = MotoColors.NightSurfaceElevated,
            border = MotoColors.NightBorder,
            onBackground = MotoColors.NightOnBackground,
            onSurfaceSecondary = MotoColors.NightOnSurfaceSecondary,
            accent = accent,
            onAccent = onAccent,
            danger = MotoColors.DangerRed,
            dangerContainer = MotoColors.DangerRedContainerDark,
            safe = MotoColors.SafeGreen,
            warning = MotoColors.WarningAmber
        )
    } else {
        MotoColorTokens(
            isDark = false,
            background = MotoColors.DayBackground,
            surface = MotoColors.DaySurface,
            surfaceElevated = MotoColors.DaySurfaceElevated,
            border = MotoColors.DayBorder,
            onBackground = MotoColors.DayOnBackground,
            onSurfaceSecondary = MotoColors.DayOnSurfaceSecondary,
            accent = accent,
            onAccent = onAccent,
            danger = MotoColors.DangerRed,
            dangerContainer = MotoColors.DangerRedContainerLight,
            safe = MotoColors.SafeGreen,
            warning = MotoColors.WarningAmber
        )
    }

    val colorScheme = if (isDarkTheme) {
        darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            background = tokens.background,
            onBackground = tokens.onBackground,
            surface = tokens.surface,
            onSurface = tokens.onBackground,
            surfaceVariant = tokens.surfaceElevated,
            onSurfaceVariant = tokens.onSurfaceSecondary,
            error = tokens.danger,
            outline = tokens.border
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            background = tokens.background,
            onBackground = tokens.onBackground,
            surface = tokens.surface,
            onSurface = tokens.onBackground,
            surfaceVariant = tokens.surfaceElevated,
            onSurfaceVariant = tokens.onSurfaceSecondary,
            error = tokens.danger,
            outline = tokens.border
        )
    }

    CompositionLocalProvider(LocalMotoColors provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MotoTypography,
            content = content
        )
    }
}
