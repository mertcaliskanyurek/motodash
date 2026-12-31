package com.mertcaliskanyurek.motodash.feature.dashboard

import app.cash.turbine.test
import com.mertcaliskanyurek.motodash.FakeClockProvider
import com.mertcaliskanyurek.motodash.FakeMediaRepository
import com.mertcaliskanyurek.motodash.FakePermissionChecker
import com.mertcaliskanyurek.motodash.FakeSettingsRepository
import com.mertcaliskanyurek.motodash.FakeTelemetryRepository
import com.mertcaliskanyurek.motodash.MainDispatcherRule
import com.mertcaliskanyurek.motodash.domain.model.MediaPlaybackState
import com.mertcaliskanyurek.motodash.domain.model.OverlayConfig
import com.mertcaliskanyurek.motodash.domain.model.PermissionSnapshot
import com.mertcaliskanyurek.motodash.domain.model.QuickActionSlot
import com.mertcaliskanyurek.motodash.domain.model.QuickActionType
import com.mertcaliskanyurek.motodash.domain.model.TelemetrySnapshot
import com.mertcaliskanyurek.motodash.domain.model.ThemeMode
import com.mertcaliskanyurek.motodash.domain.model.UserSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun emitsSpeedAndBatteryWarningsWhenThresholdsExceeded() = runTest {
        val settings = FakeSettingsRepository(
            UserSettings(speedWarningLimit = 100, batteryTempWarningCelsius = 42, themeMode = ThemeMode.NIGHT)
        )
        val telemetry = FakeTelemetryRepository(
            TelemetrySnapshot(
                speedMetersPerSec = 30f, // 108 km/h
                altitudeMeters = 500.0,
                hasGpsFix = true,
                rawLeanDegrees = 12f,
                calibratedLeanDegrees = 12f,
                headingDegrees = 90f,
                batteryPercent = 85,
                batteryTempCelsius = 44f
            )
        )
        val vm = DashboardViewModel(
            settingsRepository = settings,
            telemetryRepository = telemetry,
            mediaRepository = FakeMediaRepository(MediaPlaybackState(hasPermission = true)),
            clockProvider = FakeClockProvider("18:45"),
            permissionStatusProvider = FakePermissionChecker()
        )

        val state = vm.uiState.value
        assertEquals(108, state.speedDisplay)
        assertTrue(state.isSpeedWarning)
        assertTrue(state.isBatteryOverheating)
        assertEquals("E", state.compassCardinal)
        assertEquals("18:45", state.currentTime)
    }

    @Test
    fun hidesSpeedValueWhenLocationPermissionMissing() = runTest {
        val vm = DashboardViewModel(
            settingsRepository = FakeSettingsRepository(),
            telemetryRepository = FakeTelemetryRepository(TelemetrySnapshot(speedMetersPerSec = 25f)),
            mediaRepository = FakeMediaRepository(),
            clockProvider = FakeClockProvider(),
            permissionStatusProvider = FakePermissionChecker(
                PermissionSnapshot(hasLocationPermission = false)
            )
        )

        assertNull(vm.uiState.value.speedDisplay)
        assertFalse(vm.uiState.value.isSpeedWarning)
    }

    @Test
    fun toggleDayNightPersistsOppositeMode() = runTest {
        val settings = FakeSettingsRepository(UserSettings(themeMode = ThemeMode.NIGHT))
        val vm = DashboardViewModel(
            settingsRepository = settings,
            telemetryRepository = FakeTelemetryRepository(),
            mediaRepository = FakeMediaRepository(),
            clockProvider = FakeClockProvider(),
            permissionStatusProvider = FakePermissionChecker()
        )

        vm.onIntent(DashboardIntent.ToggleDayNightMode)
        assertEquals(ThemeMode.DAY, settings.state.value.themeMode)
    }

    @Test
    fun calibrateLeanSavesCurrentRawAngle() = runTest {
        val settings = FakeSettingsRepository()
        val telemetry = FakeTelemetryRepository(TelemetrySnapshot(rawLeanDegrees = 9.5f))
        val vm = DashboardViewModel(
            settingsRepository = settings,
            telemetryRepository = telemetry,
            mediaRepository = FakeMediaRepository(),
            clockProvider = FakeClockProvider(),
            permissionStatusProvider = FakePermissionChecker()
        )

        vm.onIntent(DashboardIntent.CalibrateLeanAngle)
        assertEquals(9.5f, settings.state.value.leanCalibrationOffsetDeg, 0.01f)
    }

    @Test
    fun quickActionRoutesExternalWithOverlayFlagAndDelegatesMedia() = runTest {
        val media = FakeMediaRepository()
        val vm = DashboardViewModel(
            settingsRepository = FakeSettingsRepository(
                UserSettings(overlayConfig = OverlayConfig(enabled = true))
            ),
            telemetryRepository = FakeTelemetryRepository(),
            mediaRepository = media,
            clockProvider = FakeClockProvider(),
            permissionStatusProvider = FakePermissionChecker(
                PermissionSnapshot(hasOverlayPermission = true)
            )
        )

        vm.uiEffect.test {
            vm.onIntent(
                DashboardIntent.QuickActionClicked(
                    QuickActionSlot(0, QuickActionType.NAVIGATION, packageName = "com.waze")
                )
            )
            val haptic = awaitItem()
            assertEquals(DashboardEffect.TriggerHaptic, haptic)
            val launch = awaitItem()
            assertEquals(
                DashboardEffect.LaunchExternalApp("com.waze", QuickActionType.NAVIGATION, startOverlay = true),
                launch
            )
            cancelAndIgnoreRemainingEvents()
        }

        vm.onIntent(DashboardIntent.MediaPlayPause)
        vm.onIntent(DashboardIntent.MediaNext)
        vm.onIntent(DashboardIntent.MediaPrevious)
        assertEquals(1, media.playPauseCalls)
        assertEquals(1, media.nextCalls)
        assertEquals(1, media.prevCalls)
    }

    @Test
    fun exitLauncherEmitsExitAppWhenNotDefaultHome() = runTest {
        val vm = DashboardViewModel(
            settingsRepository = FakeSettingsRepository(),
            telemetryRepository = FakeTelemetryRepository(),
            mediaRepository = FakeMediaRepository(),
            clockProvider = FakeClockProvider(),
            permissionStatusProvider = FakePermissionChecker(
                PermissionSnapshot(isDefaultHomeApp = false)
            )
        )

        vm.uiEffect.test {
            vm.onIntent(DashboardIntent.ExitLauncher)
            assertEquals(DashboardEffect.TriggerHaptic, awaitItem())
            assertEquals(DashboardEffect.ExitApp, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
        assertFalse(vm.uiState.value.showExitDialog)
    }

    @Test
    fun exitLauncherOpensDialogAndHandlesActionsWhenDefaultHome() = runTest {
        val vm = DashboardViewModel(
            settingsRepository = FakeSettingsRepository(),
            telemetryRepository = FakeTelemetryRepository(),
            mediaRepository = FakeMediaRepository(),
            clockProvider = FakeClockProvider(),
            permissionStatusProvider = FakePermissionChecker(
                PermissionSnapshot(isDefaultHomeApp = true)
            )
        )

        vm.onIntent(DashboardIntent.ExitLauncher)
        assertTrue(vm.uiState.value.showExitDialog)

        vm.onIntent(DashboardIntent.DismissExitDialog)
        assertFalse(vm.uiState.value.showExitDialog)

        vm.onIntent(DashboardIntent.ExitLauncher)
        vm.uiEffect.test {
            vm.onIntent(DashboardIntent.SwitchDefaultLauncher)
            assertEquals(DashboardEffect.TriggerHaptic, awaitItem())
            assertEquals(DashboardEffect.OpenHomeSettings, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
        assertFalse(vm.uiState.value.showExitDialog)

        vm.onIntent(DashboardIntent.ExitLauncher)
        vm.uiEffect.test {
            vm.onIntent(DashboardIntent.OpenFallbackHome)
            assertEquals(DashboardEffect.TriggerHaptic, awaitItem())
            assertEquals(DashboardEffect.LaunchAlternativeHome, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
        assertFalse(vm.uiState.value.showExitDialog)
    }
}
