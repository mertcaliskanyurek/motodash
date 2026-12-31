package com.mertcaliskanyurek.motodash.feature.drawer

import app.cash.turbine.test
import com.mertcaliskanyurek.motodash.FakeInstalledAppsRepository
import com.mertcaliskanyurek.motodash.FakePermissionChecker
import com.mertcaliskanyurek.motodash.FakeSettingsRepository
import com.mertcaliskanyurek.motodash.MainDispatcherRule
import com.mertcaliskanyurek.motodash.domain.model.InstalledApp
import com.mertcaliskanyurek.motodash.domain.model.OverlayConfig
import com.mertcaliskanyurek.motodash.domain.model.PermissionSnapshot
import com.mertcaliskanyurek.motodash.domain.model.UserSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppDrawerViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun listsAppsAndLaunchesWithOverlayWhenEnabledAndPermitted() = runTest {
        val sampleApp = InstalledApp("com.waze", "Waze")
        val vm = AppDrawerViewModel(
            installedAppsRepository = FakeInstalledAppsRepository(listOf(sampleApp)),
            settingsRepository = FakeSettingsRepository(UserSettings(overlayConfig = OverlayConfig(enabled = true))),
            permissionStatusProvider = FakePermissionChecker(PermissionSnapshot(hasOverlayPermission = true))
        )

        assertEquals(listOf(sampleApp), vm.uiState.value.apps)

        vm.uiEffect.test {
            vm.onIntent(AppDrawerIntent.LaunchApp(sampleApp))
            assertEquals(AppDrawerEffect.TriggerHaptic, awaitItem())
            assertEquals(AppDrawerEffect.LaunchExternalApp("com.waze", startOverlay = true), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
