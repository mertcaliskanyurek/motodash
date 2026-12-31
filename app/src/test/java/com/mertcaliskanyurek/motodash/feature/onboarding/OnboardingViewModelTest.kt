package com.mertcaliskanyurek.motodash.feature.onboarding

import app.cash.turbine.test
import com.mertcaliskanyurek.motodash.FakePermissionChecker
import com.mertcaliskanyurek.motodash.FakeSettingsRepository
import com.mertcaliskanyurek.motodash.MainDispatcherRule
import com.mertcaliskanyurek.motodash.domain.model.PermissionSnapshot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun refreshesPermissionsAndCompletesOnboarding() = runTest {
        val checker = FakePermissionChecker(PermissionSnapshot(hasLocationPermission = false))
        val settings = FakeSettingsRepository()
        val vm = OnboardingViewModel(settings, checker)

        checker.current = PermissionSnapshot(hasLocationPermission = true, hasNotificationAccess = true)
        vm.onIntent(OnboardingIntent.RefreshPermissions)
        assertTrue(vm.uiState.value.permissions.hasLocationPermission)
        assertTrue(vm.uiState.value.permissions.hasNotificationAccess)

        vm.uiEffect.test {
            vm.onIntent(OnboardingIntent.CompleteOnboarding)
            assertEquals(OnboardingEffect.TriggerHaptic, awaitItem())
            assertEquals(OnboardingEffect.NavigateToDashboard, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
        assertTrue(settings.state.value.onboardingCompleted)
    }
}
