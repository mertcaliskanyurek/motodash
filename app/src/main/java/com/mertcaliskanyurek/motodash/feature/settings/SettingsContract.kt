package com.mertcaliskanyurek.motodash.feature.settings

import com.mertcaliskanyurek.motodash.domain.model.BrandAccent
import com.mertcaliskanyurek.motodash.domain.model.InstalledApp
import com.mertcaliskanyurek.motodash.domain.model.OverlayPosition
import com.mertcaliskanyurek.motodash.domain.model.OverlaySize
import com.mertcaliskanyurek.motodash.domain.model.PermissionSnapshot
import com.mertcaliskanyurek.motodash.domain.model.QuickActionType
import com.mertcaliskanyurek.motodash.domain.model.SpeedUnit
import com.mertcaliskanyurek.motodash.domain.model.ThemeMode
import com.mertcaliskanyurek.motodash.domain.model.UserSettings

enum class SettingsSection(val title: String) {
    APPEARANCE("Appearance"),
    TELEMETRY("Telemetry"),
    ACTIONS_OVERLAY("Actions & Overlay"),
    PERMISSIONS("Permissions")
}

data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val selectedSection: SettingsSection = SettingsSection.APPEARANCE,
    val installedApps: List<InstalledApp> = emptyList(),
    val editingSlotIndex: Int? = null,
    val permissions: PermissionSnapshot = PermissionSnapshot(),
    val currentRawLeanDegrees: Float = 0f
)

sealed interface SettingsIntent {
    data class SelectSection(val section: SettingsSection) : SettingsIntent
    data class SelectBrandAccent(val accent: BrandAccent) : SettingsIntent
    data class SelectThemeMode(val mode: ThemeMode) : SettingsIntent
    data class SetKeepScreenOn(val enabled: Boolean) : SettingsIntent
    data class SetAutoMaxBrightnessOnCharge(val enabled: Boolean) : SettingsIntent
    data class SetHapticFeedback(val enabled: Boolean) : SettingsIntent
    data class SetShowSpeedometer(val enabled: Boolean) : SettingsIntent
    data class SetShowLeanAngle(val enabled: Boolean) : SettingsIntent
    data class SetShowCompass(val enabled: Boolean) : SettingsIntent
    data class SetShowAltitude(val enabled: Boolean) : SettingsIntent
    data class SetShowBattery(val enabled: Boolean) : SettingsIntent
    data class SetShowClock(val enabled: Boolean) : SettingsIntent
    data class SelectSpeedUnit(val unit: SpeedUnit) : SettingsIntent
    data class AdjustSpeedWarningLimit(val delta: Int) : SettingsIntent
    data class AdjustBatteryTempWarning(val delta: Int) : SettingsIntent
    data object CalibrateLeanAngle : SettingsIntent
    data object ResetLeanCalibration : SettingsIntent
    data class OpenSlotPicker(val slotIndex: Int) : SettingsIntent
    data object DismissSlotPicker : SettingsIntent
    data class AssignQuickActionSlot(
        val slotIndex: Int,
        val type: QuickActionType,
        val packageName: String? = null,
        val label: String? = null
    ) : SettingsIntent
    data class SetOverlayEnabled(val enabled: Boolean) : SettingsIntent
    data class SelectOverlayPosition(val position: OverlayPosition) : SettingsIntent
    data class SelectOverlaySize(val size: OverlaySize) : SettingsIntent
    data class SelectOverlayOpacity(val opacity: Float) : SettingsIntent
    data object OpenPermissionsChecklist : SettingsIntent
    data object RequestDefaultHomeApp : SettingsIntent
    data object RefreshPermissions : SettingsIntent
    data object NavigateBack : SettingsIntent
}

sealed interface SettingsEffect {
    data object NavigateBack : SettingsEffect
    data object NavigateToOnboarding : SettingsEffect
    data object LaunchDefaultHomePicker : SettingsEffect
    data object TriggerHaptic : SettingsEffect
    data class ShowToast(val message: String) : SettingsEffect
}
