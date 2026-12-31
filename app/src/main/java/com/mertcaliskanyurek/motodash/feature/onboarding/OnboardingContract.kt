package com.mertcaliskanyurek.motodash.feature.onboarding

import com.mertcaliskanyurek.motodash.domain.model.PermissionSnapshot

data class OnboardingUiState(
    val permissions: PermissionSnapshot = PermissionSnapshot()
)

sealed interface OnboardingIntent {
    data object RefreshPermissions : OnboardingIntent
    data object RequestLocation : OnboardingIntent
    data object RequestNotificationAccess : OnboardingIntent
    data object RequestOverlay : OnboardingIntent
    data object RequestDefaultHome : OnboardingIntent
    data object CompleteOnboarding : OnboardingIntent
}

sealed interface OnboardingEffect {
    data object RequestLocationPermission : OnboardingEffect
    data object OpenNotificationAccessSettings : OnboardingEffect
    data object OpenOverlayPermissionSettings : OnboardingEffect
    data object OpenDefaultHomePicker : OnboardingEffect
    data object NavigateToDashboard : OnboardingEffect
    data object TriggerHaptic : OnboardingEffect
}
