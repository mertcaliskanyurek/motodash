package com.mertcaliskanyurek.motodash.feature.dashboard

import com.mertcaliskanyurek.motodash.domain.model.MediaPlaybackState
import com.mertcaliskanyurek.motodash.domain.model.PermissionSnapshot
import com.mertcaliskanyurek.motodash.domain.model.QuickActionSlot
import com.mertcaliskanyurek.motodash.domain.model.QuickActionType
import com.mertcaliskanyurek.motodash.domain.model.UserSettings

data class DashboardUiState(
    val settings: UserSettings = UserSettings(),
    val isDarkTheme: Boolean = true,
    val speedDisplay: Int? = null,
    val isSpeedWarning: Boolean = false,
    val leanAngleDegrees: Float = 0f,
    val rawLeanDegrees: Float = 0f,
    val compassDegrees: Int? = null,
    val compassCardinal: String = "--",
    val altitudeValue: Int? = null,
    val altitudeUnitLabel: String = "m",
    val batteryPercent: Int = 0,
    val batteryTempCelsius: Float = 0f,
    val isBatteryOverheating: Boolean = false,
    val isCharging: Boolean = false,
    val currentTime: String = "--:--",
    val mediaState: MediaPlaybackState = MediaPlaybackState(),
    val permissions: PermissionSnapshot = PermissionSnapshot(),
    val hasGpsFix: Boolean = false,
    val showExitDialog: Boolean = false
)

sealed interface DashboardIntent {
    data object ToggleDayNightMode : DashboardIntent
    data object CalibrateLeanAngle : DashboardIntent
    data object OpenSettings : DashboardIntent
    data object OpenAppDrawer : DashboardIntent
    data object OpenOnboarding : DashboardIntent
    data class QuickActionClicked(val slot: QuickActionSlot) : DashboardIntent
    data object MediaPlayPause : DashboardIntent
    data object MediaNext : DashboardIntent
    data object MediaPrevious : DashboardIntent
    data object RequestLocationPermission : DashboardIntent
    data object OpenNotificationAccessSettings : DashboardIntent
    data object RefreshPermissions : DashboardIntent
    data object ExitLauncher : DashboardIntent
    data object DismissExitDialog : DashboardIntent
    data object SwitchDefaultLauncher : DashboardIntent
    data object OpenFallbackHome : DashboardIntent
}

sealed interface DashboardEffect {
    data object NavigateToSettings : DashboardEffect
    data object NavigateToAppDrawer : DashboardEffect
    data object NavigateToOnboarding : DashboardEffect
    data class LaunchExternalApp(
        val packageName: String?,
        val fallbackAction: QuickActionType,
        val startOverlay: Boolean
    ) : DashboardEffect
    data object RequestLocationPermission : DashboardEffect
    data object OpenNotificationAccessSettings : DashboardEffect
    data object ExitApp : DashboardEffect
    data object OpenHomeSettings : DashboardEffect
    data object LaunchAlternativeHome : DashboardEffect
    data object TriggerHaptic : DashboardEffect
    data class ShowToast(val message: String) : DashboardEffect
}
