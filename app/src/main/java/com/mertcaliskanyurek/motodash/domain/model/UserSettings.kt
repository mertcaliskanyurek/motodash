package com.mertcaliskanyurek.motodash.domain.model

data class UserSettings(
    val brandAccent: BrandAccent = BrandAccent.KTM_ORANGE,
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val keepScreenOn: Boolean = true,
    val autoMaxBrightnessOnCharge: Boolean = false,
    val hapticFeedbackEnabled: Boolean = true,
    val showSpeedometer: Boolean = true,
    val showLeanAngle: Boolean = true,
    val showCompass: Boolean = true,
    val showAltitude: Boolean = true,
    val showBattery: Boolean = true,
    val showClock: Boolean = true,
    val speedUnit: SpeedUnit = SpeedUnit.KMH,
    val speedWarningLimit: Int = DEFAULT_SPEED_WARNING_LIMIT,
    val batteryTempWarningCelsius: Int = DEFAULT_BATTERY_TEMP_WARNING_C,
    val leanCalibrationOffsetDeg: Float = 0f,
    val quickActionSlots: List<QuickActionSlot> = QuickActionSlot.defaultSlots(),
    val overlayConfig: OverlayConfig = OverlayConfig(),
    val onboardingCompleted: Boolean = false
) {
    companion object {
        const val DEFAULT_SPEED_WARNING_LIMIT = 110
        const val MIN_SPEED_WARNING_LIMIT = 30
        const val MAX_SPEED_WARNING_LIMIT = 300
        const val DEFAULT_BATTERY_TEMP_WARNING_C = 42
        const val MIN_BATTERY_TEMP_WARNING_C = 30
        const val MAX_BATTERY_TEMP_WARNING_C = 65
    }
}
