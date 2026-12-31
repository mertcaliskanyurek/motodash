package com.mertcaliskanyurek.motodash.feature.dashboard

import androidx.lifecycle.viewModelScope
import com.mertcaliskanyurek.motodash.core.mvi.MviViewModel
import com.mertcaliskanyurek.motodash.core.time.ClockProvider
import com.mertcaliskanyurek.motodash.domain.model.MediaPlaybackState
import com.mertcaliskanyurek.motodash.domain.model.PermissionSnapshot
import com.mertcaliskanyurek.motodash.domain.model.QuickActionSlot
import com.mertcaliskanyurek.motodash.domain.model.QuickActionType
import com.mertcaliskanyurek.motodash.domain.model.TelemetrySnapshot
import com.mertcaliskanyurek.motodash.domain.model.ThemeMode
import com.mertcaliskanyurek.motodash.domain.model.UserSettings
import com.mertcaliskanyurek.motodash.domain.repository.MediaRepository
import com.mertcaliskanyurek.motodash.domain.repository.PermissionChecker
import com.mertcaliskanyurek.motodash.domain.repository.SettingsRepository
import com.mertcaliskanyurek.motodash.domain.repository.TelemetryRepository
import com.mertcaliskanyurek.motodash.domain.telemetry.TelemetryMath
import com.mertcaliskanyurek.motodash.domain.theme.AmbientLightThemeResolver
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val telemetryRepository: TelemetryRepository,
    private val mediaRepository: MediaRepository,
    private val clockProvider: ClockProvider,
    private val permissionStatusProvider: PermissionChecker
) : MviViewModel<DashboardUiState, DashboardIntent, DashboardEffect>(DashboardUiState()) {

    private val permissionsFlow = MutableStateFlow(permissionStatusProvider.snapshot())
    private val systemDarkFlow = MutableStateFlow(true)
    private var lastResolvedDark = true

    init {
        observeDashboardData()
    }

    fun updateSystemDarkTheme(isSystemDark: Boolean) {
        systemDarkFlow.value = isSystemDark
    }

    override fun onIntent(intent: DashboardIntent) {
        when (intent) {
            DashboardIntent.ToggleDayNightMode -> handleToggleDayNight()
            DashboardIntent.CalibrateLeanAngle -> handleCalibrateLean()
            DashboardIntent.OpenSettings -> {
                maybeHaptic()
                emitEffect(DashboardEffect.NavigateToSettings)
            }
            DashboardIntent.OpenAppDrawer -> {
                maybeHaptic()
                emitEffect(DashboardEffect.NavigateToAppDrawer)
            }
            DashboardIntent.OpenOnboarding -> {
                maybeHaptic()
                emitEffect(DashboardEffect.NavigateToOnboarding)
            }
            is DashboardIntent.QuickActionClicked -> handleQuickAction(intent.slot)
            DashboardIntent.MediaPlayPause -> {
                maybeHaptic()
                mediaRepository.togglePlayPause()
            }
            DashboardIntent.MediaNext -> {
                maybeHaptic()
                mediaRepository.skipNext()
            }
            DashboardIntent.MediaPrevious -> {
                maybeHaptic()
                mediaRepository.skipPrevious()
            }
            DashboardIntent.RequestLocationPermission -> {
                maybeHaptic()
                emitEffect(DashboardEffect.RequestLocationPermission)
            }
            DashboardIntent.OpenNotificationAccessSettings -> {
                maybeHaptic()
                emitEffect(DashboardEffect.OpenNotificationAccessSettings)
            }
            DashboardIntent.RefreshPermissions -> refreshPermissionsInternal()
            DashboardIntent.ExitLauncher -> handleExitLauncher()
            DashboardIntent.DismissExitDialog -> updateState { copy(showExitDialog = false) }
            DashboardIntent.SwitchDefaultLauncher -> {
                maybeHaptic()
                updateState { copy(showExitDialog = false) }
                emitEffect(DashboardEffect.OpenHomeSettings)
            }
            DashboardIntent.OpenFallbackHome -> {
                maybeHaptic()
                updateState { copy(showExitDialog = false) }
                emitEffect(DashboardEffect.LaunchAlternativeHome)
            }
        }
    }

    private fun handleExitLauncher() {
        maybeHaptic()
        if (uiState.value.permissions.isDefaultHomeApp) {
            updateState { copy(showExitDialog = true) }
        } else {
            emitEffect(DashboardEffect.ExitApp)
        }
    }

    private fun observeDashboardData() {
        viewModelScope.launch {
            val baseFlow = combine(
                settingsRepository.settings,
                telemetryRepository.telemetry,
                mediaRepository.playbackState
            ) { settings, telemetry, media ->
                Triple(settings, telemetry, media)
            }

            combine(
                baseFlow,
                clockProvider.currentTime,
                permissionsFlow,
                systemDarkFlow
            ) { (settings, telemetry, media), timeText, permissions, systemDark ->
                mapToUiState(
                    settings = settings,
                    telemetry = telemetry,
                    media = media,
                    timeText = timeText,
                    permissions = permissions,
                    systemDark = systemDark
                )
            }.collect { nextState ->
                updateState { nextState }
            }
        }
    }

    private fun mapToUiState(
        settings: UserSettings,
        telemetry: TelemetrySnapshot,
        media: MediaPlaybackState,
        timeText: String,
        permissions: PermissionSnapshot,
        systemDark: Boolean
    ): DashboardUiState {
        val isDark = AmbientLightThemeResolver.shouldUseDarkTheme(
            themeMode = settings.themeMode,
            ambientLux = telemetry.ambientLux,
            systemDarkTheme = systemDark,
            previousDark = lastResolvedDark
        )
        lastResolvedDark = isDark

        val speedDisplay = if (permissions.hasLocationPermission && telemetry.speedMetersPerSec != null) {
            TelemetryMath.convertSpeed(telemetry.speedMetersPerSec, settings.speedUnit)
        } else {
            null
        }
        val speedWarning = speedDisplay != null &&
            TelemetryMath.isSpeedWarning(speedDisplay, settings.speedWarningLimit)

        val compassDegrees = telemetry.headingDegrees?.let(TelemetryMath::normalizeAzimuth)
        val compassCardinal = compassDegrees?.let(TelemetryMath::azimuthToCardinal) ?: "--"

        val altitudePair = telemetry.altitudeMeters?.let {
            TelemetryMath.formatAltitude(it, settings.speedUnit)
        }

        val batteryOverheating = TelemetryMath.isBatteryOverheating(
            tempCelsius = telemetry.batteryTempCelsius,
            thresholdCelsius = settings.batteryTempWarningCelsius
        )

        return DashboardUiState(
            settings = settings,
            isDarkTheme = isDark,
            speedDisplay = speedDisplay,
            isSpeedWarning = speedWarning,
            leanAngleDegrees = telemetry.calibratedLeanDegrees,
            rawLeanDegrees = telemetry.rawLeanDegrees,
            compassDegrees = compassDegrees,
            compassCardinal = compassCardinal,
            altitudeValue = altitudePair?.first,
            altitudeUnitLabel = altitudePair?.second ?: settings.speedUnit.altitudeLabel,
            batteryPercent = telemetry.batteryPercent,
            batteryTempCelsius = telemetry.batteryTempCelsius,
            isBatteryOverheating = batteryOverheating,
            isCharging = telemetry.isCharging,
            currentTime = timeText,
            mediaState = media,
            permissions = permissions,
            hasGpsFix = telemetry.hasGpsFix
        )
    }

    private fun handleToggleDayNight() {
        maybeHaptic()
        val nextMode = if (uiState.value.isDarkTheme) ThemeMode.DAY else ThemeMode.NIGHT
        viewModelScope.launch {
            settingsRepository.setThemeMode(nextMode)
        }
    }

    private fun handleCalibrateLean() {
        maybeHaptic()
        val rawLean = uiState.value.rawLeanDegrees
        viewModelScope.launch {
            settingsRepository.setLeanCalibrationOffsetDeg(rawLean)
            emitEffect(DashboardEffect.ShowToast("Lean angle zeroed"))
        }
    }

    private fun handleQuickAction(slot: QuickActionSlot) {
        maybeHaptic()
        when (slot.type) {
            QuickActionType.APP_DRAWER -> emitEffect(DashboardEffect.NavigateToAppDrawer)
            QuickActionType.SETTINGS -> emitEffect(DashboardEffect.NavigateToSettings)
            QuickActionType.NAVIGATION,
            QuickActionType.PHONE,
            QuickActionType.CUSTOM_APP -> {
                val state = uiState.value
                val shouldStartOverlay = state.settings.overlayConfig.enabled &&
                    state.permissions.hasOverlayPermission
                emitEffect(
                    DashboardEffect.LaunchExternalApp(
                        packageName = slot.packageName,
                        fallbackAction = slot.type,
                        startOverlay = shouldStartOverlay
                    )
                )
            }
        }
    }

    private fun refreshPermissionsInternal() {
        permissionsFlow.value = permissionStatusProvider.snapshot()
        telemetryRepository.refreshPermissions()
        mediaRepository.refreshSessions()
    }

    private fun maybeHaptic() {
        if (uiState.value.settings.hapticFeedbackEnabled) {
            emitEffect(DashboardEffect.TriggerHaptic)
        }
    }
}
