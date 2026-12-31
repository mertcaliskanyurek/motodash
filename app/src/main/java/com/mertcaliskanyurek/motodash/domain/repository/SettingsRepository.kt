package com.mertcaliskanyurek.motodash.domain.repository

import com.mertcaliskanyurek.motodash.domain.model.BrandAccent
import com.mertcaliskanyurek.motodash.domain.model.OverlayConfig
import com.mertcaliskanyurek.motodash.domain.model.QuickActionSlot
import com.mertcaliskanyurek.motodash.domain.model.SpeedUnit
import com.mertcaliskanyurek.motodash.domain.model.ThemeMode
import com.mertcaliskanyurek.motodash.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<UserSettings>

    suspend fun setBrandAccent(accent: BrandAccent)
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setKeepScreenOn(enabled: Boolean)
    suspend fun setAutoMaxBrightnessOnCharge(enabled: Boolean)
    suspend fun setHapticFeedbackEnabled(enabled: Boolean)
    suspend fun setShowSpeedometer(enabled: Boolean)
    suspend fun setShowLeanAngle(enabled: Boolean)
    suspend fun setShowCompass(enabled: Boolean)
    suspend fun setShowAltitude(enabled: Boolean)
    suspend fun setShowBattery(enabled: Boolean)
    suspend fun setShowClock(enabled: Boolean)
    suspend fun setSpeedUnit(unit: SpeedUnit)
    suspend fun setSpeedWarningLimit(limit: Int)
    suspend fun setBatteryTempWarningCelsius(thresholdCelsius: Int)
    suspend fun setLeanCalibrationOffsetDeg(offsetDeg: Float)
    suspend fun setQuickActionSlot(slot: QuickActionSlot)
    suspend fun setOverlayConfig(config: OverlayConfig)
    suspend fun setOnboardingCompleted(completed: Boolean)
}
