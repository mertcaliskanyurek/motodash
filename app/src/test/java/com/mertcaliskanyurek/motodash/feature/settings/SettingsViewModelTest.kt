package com.mertcaliskanyurek.motodash.feature.settings

import com.mertcaliskanyurek.motodash.FakeInstalledAppsRepository
import com.mertcaliskanyurek.motodash.FakePermissionChecker
import com.mertcaliskanyurek.motodash.FakeSettingsRepository
import com.mertcaliskanyurek.motodash.FakeTelemetryRepository
import com.mertcaliskanyurek.motodash.MainDispatcherRule
import com.mertcaliskanyurek.motodash.domain.model.BrandAccent
import com.mertcaliskanyurek.motodash.domain.model.OverlayPosition
import com.mertcaliskanyurek.motodash.domain.model.OverlaySize
import com.mertcaliskanyurek.motodash.domain.model.QuickActionType
import com.mertcaliskanyurek.motodash.domain.model.SpeedUnit
import com.mertcaliskanyurek.motodash.domain.model.TelemetrySnapshot
import com.mertcaliskanyurek.motodash.domain.model.ThemeMode
import com.mertcaliskanyurek.motodash.domain.model.UserSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun updatesAppearanceTelemetryOverlayAndSlots() = runTest {
        val settings = FakeSettingsRepository(
            UserSettings(
                speedWarningLimit = UserSettings.MAX_SPEED_WARNING_LIMIT - 2,
                batteryTempWarningCelsius = UserSettings.MIN_BATTERY_TEMP_WARNING_C
            )
        )
        val telemetry = FakeTelemetryRepository(TelemetrySnapshot(rawLeanDegrees = -6.2f))
        val vm = SettingsViewModel(
            settingsRepository = settings,
            installedAppsRepository = FakeInstalledAppsRepository(),
            telemetryRepository = telemetry,
            permissionStatusProvider = FakePermissionChecker()
        )

        vm.onIntent(SettingsIntent.SelectBrandAccent(BrandAccent.KAWASAKI_GREEN))
        vm.onIntent(SettingsIntent.SelectThemeMode(ThemeMode.DAY))
        vm.onIntent(SettingsIntent.SetShowCompass(false))
        vm.onIntent(SettingsIntent.SelectSpeedUnit(SpeedUnit.MPH))
        vm.onIntent(SettingsIntent.AdjustSpeedWarningLimit(10))
        vm.onIntent(SettingsIntent.AdjustBatteryTempWarning(-5))
        vm.onIntent(SettingsIntent.CalibrateLeanAngle)
        vm.onIntent(SettingsIntent.SelectOverlayPosition(OverlayPosition.RIGHT_EDGE))
        vm.onIntent(SettingsIntent.SelectOverlaySize(OverlaySize.LARGE))
        vm.onIntent(SettingsIntent.OpenSlotPicker(1))
        vm.onIntent(
            SettingsIntent.AssignQuickActionSlot(
                slotIndex = 1,
                type = QuickActionType.CUSTOM_APP,
                packageName = "com.spotify.music",
                label = "Spotify"
            )
        )

        val current = settings.state.value
        assertEquals(BrandAccent.KAWASAKI_GREEN, current.brandAccent)
        assertEquals(ThemeMode.DAY, current.themeMode)
        assertFalse(current.showCompass)
        assertEquals(SpeedUnit.MPH, current.speedUnit)
        assertEquals(UserSettings.MAX_SPEED_WARNING_LIMIT, current.speedWarningLimit)
        assertEquals(UserSettings.MIN_BATTERY_TEMP_WARNING_C, current.batteryTempWarningCelsius)
        assertEquals(-6.2f, current.leanCalibrationOffsetDeg, 0.01f)
        assertEquals(OverlayPosition.RIGHT_EDGE, current.overlayConfig.position)
        assertEquals(OverlaySize.LARGE, current.overlayConfig.size)
        assertEquals("com.spotify.music", current.quickActionSlots[1].packageName)
        assertNull(vm.uiState.value.editingSlotIndex)

        vm.onIntent(SettingsIntent.ResetLeanCalibration)
        assertEquals(0f, settings.state.value.leanCalibrationOffsetDeg, 0.01f)
    }
}
