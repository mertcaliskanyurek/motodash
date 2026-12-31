package com.mertcaliskanyurek.motodash.feature.settings

import androidx.lifecycle.viewModelScope
import com.mertcaliskanyurek.motodash.core.mvi.MviViewModel
import com.mertcaliskanyurek.motodash.domain.model.QuickActionSlot
import com.mertcaliskanyurek.motodash.domain.model.UserSettings
import com.mertcaliskanyurek.motodash.domain.repository.InstalledAppsRepository
import com.mertcaliskanyurek.motodash.domain.repository.PermissionChecker
import com.mertcaliskanyurek.motodash.domain.repository.SettingsRepository
import com.mertcaliskanyurek.motodash.domain.repository.TelemetryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val installedAppsRepository: InstalledAppsRepository,
    private val telemetryRepository: TelemetryRepository,
    private val permissionStatusProvider: PermissionChecker
) : MviViewModel<SettingsUiState, SettingsIntent, SettingsEffect>(
        SettingsUiState(permissions = permissionStatusProvider.snapshot())
    ) {

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                updateState { copy(settings = settings) }
            }
        }
        viewModelScope.launch {
            installedAppsRepository.installedApps.collect { apps ->
                updateState { copy(installedApps = apps) }
            }
        }
        viewModelScope.launch {
            telemetryRepository.telemetry.collect { snapshot ->
                updateState { copy(currentRawLeanDegrees = snapshot.rawLeanDegrees) }
            }
        }
        viewModelScope.launch {
            installedAppsRepository.refreshApps()
        }
    }

    override fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.SelectSection -> {
                maybeHaptic()
                updateState { copy(selectedSection = intent.section) }
            }
            is SettingsIntent.SelectBrandAccent -> updateSetting { settingsRepository.setBrandAccent(intent.accent) }
            is SettingsIntent.SelectThemeMode -> updateSetting { settingsRepository.setThemeMode(intent.mode) }
            is SettingsIntent.SetKeepScreenOn -> updateSetting { settingsRepository.setKeepScreenOn(intent.enabled) }
            is SettingsIntent.SetAutoMaxBrightnessOnCharge -> updateSetting {
                settingsRepository.setAutoMaxBrightnessOnCharge(intent.enabled)
            }
            is SettingsIntent.SetHapticFeedback -> {
                viewModelScope.launch {
                    settingsRepository.setHapticFeedbackEnabled(intent.enabled)
                    if (intent.enabled) emitEffect(SettingsEffect.TriggerHaptic)
                }
            }
            is SettingsIntent.SetShowSpeedometer -> updateSetting {
                settingsRepository.setShowSpeedometer(intent.enabled)
            }
            is SettingsIntent.SetShowLeanAngle -> updateSetting { settingsRepository.setShowLeanAngle(intent.enabled) }
            is SettingsIntent.SetShowCompass -> updateSetting { settingsRepository.setShowCompass(intent.enabled) }
            is SettingsIntent.SetShowAltitude -> updateSetting { settingsRepository.setShowAltitude(intent.enabled) }
            is SettingsIntent.SetShowBattery -> updateSetting { settingsRepository.setShowBattery(intent.enabled) }
            is SettingsIntent.SetShowClock -> updateSetting { settingsRepository.setShowClock(intent.enabled) }
            is SettingsIntent.SelectSpeedUnit -> updateSetting { settingsRepository.setSpeedUnit(intent.unit) }
            is SettingsIntent.AdjustSpeedWarningLimit -> adjustSpeedLimit(intent.delta)
            is SettingsIntent.AdjustBatteryTempWarning -> adjustBatteryTemp(intent.delta)
            SettingsIntent.CalibrateLeanAngle -> calibrateLean()
            SettingsIntent.ResetLeanCalibration -> resetLean()
            is SettingsIntent.OpenSlotPicker -> {
                maybeHaptic()
                updateState { copy(editingSlotIndex = intent.slotIndex) }
            }
            SettingsIntent.DismissSlotPicker -> updateState { copy(editingSlotIndex = null) }
            is SettingsIntent.AssignQuickActionSlot -> assignSlot(intent)
            is SettingsIntent.SetOverlayEnabled -> updateOverlay { copy(enabled = intent.enabled) }
            is SettingsIntent.SelectOverlayPosition -> updateOverlay { copy(position = intent.position) }
            is SettingsIntent.SelectOverlaySize -> updateOverlay { copy(size = intent.size) }
            is SettingsIntent.SelectOverlayOpacity -> updateOverlay { copy(opacity = intent.opacity) }
            SettingsIntent.OpenPermissionsChecklist -> {
                maybeHaptic()
                emitEffect(SettingsEffect.NavigateToOnboarding)
            }
            SettingsIntent.RequestDefaultHomeApp -> {
                maybeHaptic()
                emitEffect(SettingsEffect.LaunchDefaultHomePicker)
            }
            SettingsIntent.RefreshPermissions -> {
                updateState { copy(permissions = permissionStatusProvider.snapshot()) }
                viewModelScope.launch { installedAppsRepository.refreshApps() }
            }
            SettingsIntent.NavigateBack -> {
                maybeHaptic()
                emitEffect(SettingsEffect.NavigateBack)
            }
        }
    }

    private fun adjustSpeedLimit(delta: Int) {
        val next = (uiState.value.settings.speedWarningLimit + delta)
            .coerceIn(UserSettings.MIN_SPEED_WARNING_LIMIT, UserSettings.MAX_SPEED_WARNING_LIMIT)
        updateSetting { settingsRepository.setSpeedWarningLimit(next) }
    }

    private fun adjustBatteryTemp(delta: Int) {
        val next = (uiState.value.settings.batteryTempWarningCelsius + delta)
            .coerceIn(UserSettings.MIN_BATTERY_TEMP_WARNING_C, UserSettings.MAX_BATTERY_TEMP_WARNING_C)
        updateSetting { settingsRepository.setBatteryTempWarningCelsius(next) }
    }

    private fun calibrateLean() {
        maybeHaptic()
        val raw = uiState.value.currentRawLeanDegrees
        viewModelScope.launch {
            settingsRepository.setLeanCalibrationOffsetDeg(raw)
            emitEffect(SettingsEffect.ShowToast("Lean angle calibrated"))
        }
    }

    private fun resetLean() {
        maybeHaptic()
        viewModelScope.launch {
            settingsRepository.setLeanCalibrationOffsetDeg(0f)
            emitEffect(SettingsEffect.ShowToast("Lean calibration reset"))
        }
    }

    private fun assignSlot(intent: SettingsIntent.AssignQuickActionSlot) {
        maybeHaptic()
        val slot = QuickActionSlot(
            index = intent.slotIndex,
            type = intent.type,
            packageName = intent.packageName,
            customLabel = intent.label
        )
        viewModelScope.launch {
            settingsRepository.setQuickActionSlot(slot)
            updateState { copy(editingSlotIndex = null) }
        }
    }

    private fun updateOverlay(
        transform: com.mertcaliskanyurek.motodash.domain.model.OverlayConfig.() ->
        com.mertcaliskanyurek.motodash.domain.model.OverlayConfig
    ) {
        val updated = uiState.value.settings.overlayConfig
            .transform()
        updateSetting { settingsRepository.setOverlayConfig(updated) }
    }

    private fun updateSetting(block: suspend () -> Unit) {
        maybeHaptic()
        viewModelScope.launch { block() }
    }

    private fun maybeHaptic() {
        if (uiState.value.settings.hapticFeedbackEnabled) {
            emitEffect(SettingsEffect.TriggerHaptic)
        }
    }
}
