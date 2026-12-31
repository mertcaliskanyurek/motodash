package com.mertcaliskanyurek.motodash.data.datastore

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object SettingsPreferencesKeys {
    val BRAND_ACCENT = stringPreferencesKey("brand_accent")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
    val AUTO_MAX_BRIGHTNESS_ON_CHARGE = booleanPreferencesKey("auto_max_brightness_on_charge")
    val HAPTIC_FEEDBACK_ENABLED = booleanPreferencesKey("haptic_feedback_enabled")

    val SHOW_SPEEDOMETER = booleanPreferencesKey("show_speedometer")
    val SHOW_LEAN_ANGLE = booleanPreferencesKey("show_lean_angle")
    val SHOW_COMPASS = booleanPreferencesKey("show_compass")
    val SHOW_ALTITUDE = booleanPreferencesKey("show_altitude")
    val SHOW_BATTERY = booleanPreferencesKey("show_battery")
    val SHOW_CLOCK = booleanPreferencesKey("show_clock")

    val SPEED_UNIT = stringPreferencesKey("speed_unit")
    val SPEED_WARNING_LIMIT = intPreferencesKey("speed_warning_limit")
    val BATTERY_TEMP_WARNING_C = intPreferencesKey("battery_temp_warning_c")
    val LEAN_CALIBRATION_OFFSET_DEG = floatPreferencesKey("lean_calibration_offset_deg")

    val OVERLAY_ENABLED = booleanPreferencesKey("overlay_enabled")
    val OVERLAY_POSITION = stringPreferencesKey("overlay_position")
    val OVERLAY_SIZE = stringPreferencesKey("overlay_size")
    val OVERLAY_OPACITY = floatPreferencesKey("overlay_opacity")

    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")

    fun quickSlotTypeKey(index: Int): Preferences.Key<String> =
        stringPreferencesKey("quick_slot_${index}_type")

    fun quickSlotPackageKey(index: Int): Preferences.Key<String> =
        stringPreferencesKey("quick_slot_${index}_pkg")

    fun quickSlotLabelKey(index: Int): Preferences.Key<String> =
        stringPreferencesKey("quick_slot_${index}_label")
}
