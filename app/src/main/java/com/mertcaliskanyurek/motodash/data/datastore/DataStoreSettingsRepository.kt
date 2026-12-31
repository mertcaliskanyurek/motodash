package com.mertcaliskanyurek.motodash.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.mertcaliskanyurek.motodash.domain.model.BrandAccent
import com.mertcaliskanyurek.motodash.domain.model.OverlayConfig
import com.mertcaliskanyurek.motodash.domain.model.OverlayPosition
import com.mertcaliskanyurek.motodash.domain.model.OverlaySize
import com.mertcaliskanyurek.motodash.domain.model.QuickActionSlot
import com.mertcaliskanyurek.motodash.domain.model.QuickActionType
import com.mertcaliskanyurek.motodash.domain.model.SpeedUnit
import com.mertcaliskanyurek.motodash.domain.model.ThemeMode
import com.mertcaliskanyurek.motodash.domain.model.UserSettings
import com.mertcaliskanyurek.motodash.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStoreSettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    override val settings: Flow<UserSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { prefs -> prefs.toUserSettings() }

    override suspend fun setBrandAccent(accent: BrandAccent) {
        dataStore.edit { it[SettingsPreferencesKeys.BRAND_ACCENT] = accent.name }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[SettingsPreferencesKeys.THEME_MODE] = mode.name }
    }

    override suspend fun setKeepScreenOn(enabled: Boolean) {
        dataStore.edit { it[SettingsPreferencesKeys.KEEP_SCREEN_ON] = enabled }
    }

    override suspend fun setAutoMaxBrightnessOnCharge(enabled: Boolean) {
        dataStore.edit { it[SettingsPreferencesKeys.AUTO_MAX_BRIGHTNESS_ON_CHARGE] = enabled }
    }

    override suspend fun setHapticFeedbackEnabled(enabled: Boolean) {
        dataStore.edit { it[SettingsPreferencesKeys.HAPTIC_FEEDBACK_ENABLED] = enabled }
    }

    override suspend fun setShowSpeedometer(enabled: Boolean) {
        dataStore.edit { it[SettingsPreferencesKeys.SHOW_SPEEDOMETER] = enabled }
    }

    override suspend fun setShowLeanAngle(enabled: Boolean) {
        dataStore.edit { it[SettingsPreferencesKeys.SHOW_LEAN_ANGLE] = enabled }
    }

    override suspend fun setShowCompass(enabled: Boolean) {
        dataStore.edit { it[SettingsPreferencesKeys.SHOW_COMPASS] = enabled }
    }

    override suspend fun setShowAltitude(enabled: Boolean) {
        dataStore.edit { it[SettingsPreferencesKeys.SHOW_ALTITUDE] = enabled }
    }

    override suspend fun setShowBattery(enabled: Boolean) {
        dataStore.edit { it[SettingsPreferencesKeys.SHOW_BATTERY] = enabled }
    }

    override suspend fun setShowClock(enabled: Boolean) {
        dataStore.edit { it[SettingsPreferencesKeys.SHOW_CLOCK] = enabled }
    }

    override suspend fun setSpeedUnit(unit: SpeedUnit) {
        dataStore.edit { it[SettingsPreferencesKeys.SPEED_UNIT] = unit.name }
    }

    override suspend fun setSpeedWarningLimit(limit: Int) {
        val clamped = limit.coerceIn(
            UserSettings.MIN_SPEED_WARNING_LIMIT,
            UserSettings.MAX_SPEED_WARNING_LIMIT
        )
        dataStore.edit { it[SettingsPreferencesKeys.SPEED_WARNING_LIMIT] = clamped }
    }

    override suspend fun setBatteryTempWarningCelsius(thresholdCelsius: Int) {
        val clamped = thresholdCelsius.coerceIn(
            UserSettings.MIN_BATTERY_TEMP_WARNING_C,
            UserSettings.MAX_BATTERY_TEMP_WARNING_C
        )
        dataStore.edit { it[SettingsPreferencesKeys.BATTERY_TEMP_WARNING_C] = clamped }
    }

    override suspend fun setLeanCalibrationOffsetDeg(offsetDeg: Float) {
        dataStore.edit { it[SettingsPreferencesKeys.LEAN_CALIBRATION_OFFSET_DEG] = offsetDeg }
    }

    override suspend fun setQuickActionSlot(slot: QuickActionSlot) {
        if (slot.index !in 0 until QuickActionSlot.SLOT_COUNT) return
        dataStore.edit { prefs ->
            prefs[SettingsPreferencesKeys.quickSlotTypeKey(slot.index)] = slot.type.name
            val pkgKey = SettingsPreferencesKeys.quickSlotPackageKey(slot.index)
            val labelKey = SettingsPreferencesKeys.quickSlotLabelKey(slot.index)
            if (slot.packageName != null) {
                prefs[pkgKey] = slot.packageName
            } else {
                prefs.remove(pkgKey)
            }
            if (slot.customLabel != null) {
                prefs[labelKey] = slot.customLabel
            } else {
                prefs.remove(labelKey)
            }
        }
    }

    override suspend fun setOverlayConfig(config: OverlayConfig) {
        val clampedOpacity = config.opacity.coerceIn(
            OverlayConfig.MIN_OPACITY,
            OverlayConfig.MAX_OPACITY
        )
        dataStore.edit { prefs ->
            prefs[SettingsPreferencesKeys.OVERLAY_ENABLED] = config.enabled
            prefs[SettingsPreferencesKeys.OVERLAY_POSITION] = config.position.name
            prefs[SettingsPreferencesKeys.OVERLAY_SIZE] = config.size.name
            prefs[SettingsPreferencesKeys.OVERLAY_OPACITY] = clampedOpacity
        }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[SettingsPreferencesKeys.ONBOARDING_COMPLETED] = completed }
    }

    private fun Preferences.toUserSettings(): UserSettings {
        val defaults = QuickActionSlot.defaultSlots()
        val slots = defaults.map { defaultSlot ->
            val type = QuickActionType.fromName(
                this[SettingsPreferencesKeys.quickSlotTypeKey(defaultSlot.index)],
                defaultSlot.type
            )
            QuickActionSlot(
                index = defaultSlot.index,
                type = type,
                packageName = this[SettingsPreferencesKeys.quickSlotPackageKey(defaultSlot.index)],
                customLabel = this[SettingsPreferencesKeys.quickSlotLabelKey(defaultSlot.index)]
            )
        }

        val speedLimit = (
            this[SettingsPreferencesKeys.SPEED_WARNING_LIMIT]
                ?: UserSettings.DEFAULT_SPEED_WARNING_LIMIT
        ).coerceIn(UserSettings.MIN_SPEED_WARNING_LIMIT, UserSettings.MAX_SPEED_WARNING_LIMIT)

        val batteryThreshold = (
            this[SettingsPreferencesKeys.BATTERY_TEMP_WARNING_C]
                ?: UserSettings.DEFAULT_BATTERY_TEMP_WARNING_C
        ).coerceIn(UserSettings.MIN_BATTERY_TEMP_WARNING_C, UserSettings.MAX_BATTERY_TEMP_WARNING_C)

        val overlayOpacity = (
            this[SettingsPreferencesKeys.OVERLAY_OPACITY]
                ?: OverlayConfig.DEFAULT_OPACITY
        ).coerceIn(OverlayConfig.MIN_OPACITY, OverlayConfig.MAX_OPACITY)

        return UserSettings(
            brandAccent = BrandAccent.fromName(this[SettingsPreferencesKeys.BRAND_ACCENT]),
            themeMode = ThemeMode.fromName(this[SettingsPreferencesKeys.THEME_MODE]),
            keepScreenOn = this[SettingsPreferencesKeys.KEEP_SCREEN_ON] ?: true,
            autoMaxBrightnessOnCharge = this[SettingsPreferencesKeys.AUTO_MAX_BRIGHTNESS_ON_CHARGE] ?: false,
            hapticFeedbackEnabled = this[SettingsPreferencesKeys.HAPTIC_FEEDBACK_ENABLED] ?: true,
            showSpeedometer = this[SettingsPreferencesKeys.SHOW_SPEEDOMETER] ?: true,
            showLeanAngle = this[SettingsPreferencesKeys.SHOW_LEAN_ANGLE] ?: true,
            showCompass = this[SettingsPreferencesKeys.SHOW_COMPASS] ?: true,
            showAltitude = this[SettingsPreferencesKeys.SHOW_ALTITUDE] ?: true,
            showBattery = this[SettingsPreferencesKeys.SHOW_BATTERY] ?: true,
            showClock = this[SettingsPreferencesKeys.SHOW_CLOCK] ?: true,
            speedUnit = SpeedUnit.fromName(this[SettingsPreferencesKeys.SPEED_UNIT]),
            speedWarningLimit = speedLimit,
            batteryTempWarningCelsius = batteryThreshold,
            leanCalibrationOffsetDeg = this[SettingsPreferencesKeys.LEAN_CALIBRATION_OFFSET_DEG] ?: 0f,
            quickActionSlots = slots,
            overlayConfig = OverlayConfig(
                enabled = this[SettingsPreferencesKeys.OVERLAY_ENABLED] ?: true,
                position = OverlayPosition.fromName(this[SettingsPreferencesKeys.OVERLAY_POSITION]),
                size = OverlaySize.fromName(this[SettingsPreferencesKeys.OVERLAY_SIZE]),
                opacity = overlayOpacity
            ),
            onboardingCompleted = this[SettingsPreferencesKeys.ONBOARDING_COMPLETED] ?: false
        )
    }
}
