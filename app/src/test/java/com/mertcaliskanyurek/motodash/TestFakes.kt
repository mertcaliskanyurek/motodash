package com.mertcaliskanyurek.motodash

import com.mertcaliskanyurek.motodash.core.time.ClockProvider
import com.mertcaliskanyurek.motodash.domain.model.BrandAccent
import com.mertcaliskanyurek.motodash.domain.model.InstalledApp
import com.mertcaliskanyurek.motodash.domain.model.MediaPlaybackState
import com.mertcaliskanyurek.motodash.domain.model.OverlayConfig
import com.mertcaliskanyurek.motodash.domain.model.PermissionSnapshot
import com.mertcaliskanyurek.motodash.domain.model.QuickActionSlot
import com.mertcaliskanyurek.motodash.domain.model.SpeedUnit
import com.mertcaliskanyurek.motodash.domain.model.TelemetrySnapshot
import com.mertcaliskanyurek.motodash.domain.model.ThemeMode
import com.mertcaliskanyurek.motodash.domain.model.UserSettings
import com.mertcaliskanyurek.motodash.domain.repository.InstalledAppsRepository
import com.mertcaliskanyurek.motodash.domain.repository.MediaRepository
import com.mertcaliskanyurek.motodash.domain.repository.PermissionChecker
import com.mertcaliskanyurek.motodash.domain.repository.SettingsRepository
import com.mertcaliskanyurek.motodash.domain.repository.TelemetryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

class FakeSettingsRepository(initial: UserSettings = UserSettings()) : SettingsRepository {
    val state = MutableStateFlow(initial)
    override val settings: Flow<UserSettings> = state

    override suspend fun setBrandAccent(accent: BrandAccent) = state.update { it.copy(brandAccent = accent) }
    override suspend fun setThemeMode(mode: ThemeMode) = state.update { it.copy(themeMode = mode) }
    override suspend fun setKeepScreenOn(enabled: Boolean) = state.update { it.copy(keepScreenOn = enabled) }
    override suspend fun setAutoMaxBrightnessOnCharge(enabled: Boolean) =
        state.update { it.copy(autoMaxBrightnessOnCharge = enabled) }
    override suspend fun setHapticFeedbackEnabled(enabled: Boolean) =
        state.update { it.copy(hapticFeedbackEnabled = enabled) }
    override suspend fun setShowSpeedometer(enabled: Boolean) = state.update { it.copy(showSpeedometer = enabled) }
    override suspend fun setShowLeanAngle(enabled: Boolean) = state.update { it.copy(showLeanAngle = enabled) }
    override suspend fun setShowCompass(enabled: Boolean) = state.update { it.copy(showCompass = enabled) }
    override suspend fun setShowAltitude(enabled: Boolean) = state.update { it.copy(showAltitude = enabled) }
    override suspend fun setShowBattery(enabled: Boolean) = state.update { it.copy(showBattery = enabled) }
    override suspend fun setShowClock(enabled: Boolean) = state.update { it.copy(showClock = enabled) }
    override suspend fun setSpeedUnit(unit: SpeedUnit) = state.update { it.copy(speedUnit = unit) }
    override suspend fun setSpeedWarningLimit(limit: Int) = state.update { it.copy(speedWarningLimit = limit) }
    override suspend fun setBatteryTempWarningCelsius(thresholdCelsius: Int) =
        state.update { it.copy(batteryTempWarningCelsius = thresholdCelsius) }
    override suspend fun setLeanCalibrationOffsetDeg(offsetDeg: Float) =
        state.update { it.copy(leanCalibrationOffsetDeg = offsetDeg) }
    override suspend fun setQuickActionSlot(slot: QuickActionSlot) = state.update { current ->
        current.copy(quickActionSlots = current.quickActionSlots.map { if (it.index == slot.index) slot else it })
    }
    override suspend fun setOverlayConfig(config: OverlayConfig) = state.update { it.copy(overlayConfig = config) }
    override suspend fun setOnboardingCompleted(completed: Boolean) =
        state.update { it.copy(onboardingCompleted = completed) }
}

class FakeTelemetryRepository(initial: TelemetrySnapshot = TelemetrySnapshot()) : TelemetryRepository {
    val state = MutableStateFlow(initial)
    var refreshCount = 0
    override val telemetry: Flow<TelemetrySnapshot> = state
    override fun refreshPermissions() {
        refreshCount += 1
    }
}

class FakeMediaRepository(initial: MediaPlaybackState = MediaPlaybackState()) : MediaRepository {
    val state = MutableStateFlow(initial)
    var playPauseCalls = 0
    var nextCalls = 0
    var prevCalls = 0
    var refreshCalls = 0
    override val playbackState: Flow<MediaPlaybackState> = state
    override fun togglePlayPause() {
        playPauseCalls += 1
    }
    override fun skipNext() {
        nextCalls += 1
    }
    override fun skipPrevious() {
        prevCalls += 1
    }
    override fun refreshSessions() {
        refreshCalls += 1
    }
}

class FakeInstalledAppsRepository(initial: List<InstalledApp> = emptyList()) : InstalledAppsRepository {
    val state = MutableStateFlow(initial)
    var refreshCalls = 0
    override val installedApps: Flow<List<InstalledApp>> = state
    override suspend fun refreshApps() {
        refreshCalls += 1
    }
    override fun resolveDefaultNavigationPackage(): String? = "com.google.android.apps.maps"
    override fun resolveDefaultDialerPackage(): String? = "com.android.dialer"
}

class FakeClockProvider(initial: String = "14:30") : ClockProvider {
    override val currentTime: Flow<String> = MutableStateFlow(initial)
}

class FakePermissionChecker(
    var current: PermissionSnapshot = PermissionSnapshot(
        hasLocationPermission = true,
        hasNotificationAccess = true,
        hasOverlayPermission = true,
        isDefaultHomeApp = true
    )
) : PermissionChecker {
    override fun snapshot(): PermissionSnapshot = current
    override fun hasLocationPermission(): Boolean = current.hasLocationPermission
    override fun hasNotificationAccess(): Boolean = current.hasNotificationAccess
    override fun hasOverlayPermission(): Boolean = current.hasOverlayPermission
    override fun isDefaultHomeApp(): Boolean = current.isDefaultHomeApp
}
