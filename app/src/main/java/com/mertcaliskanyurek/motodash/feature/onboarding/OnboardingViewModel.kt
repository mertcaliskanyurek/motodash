package com.mertcaliskanyurek.motodash.feature.onboarding

import androidx.lifecycle.viewModelScope
import com.mertcaliskanyurek.motodash.core.mvi.MviViewModel
import com.mertcaliskanyurek.motodash.domain.repository.PermissionChecker
import com.mertcaliskanyurek.motodash.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val permissionStatusProvider: PermissionChecker
) : MviViewModel<OnboardingUiState, OnboardingIntent, OnboardingEffect>(
        OnboardingUiState(permissions = permissionStatusProvider.snapshot())
    ) {

    override fun onIntent(intent: OnboardingIntent) {
        when (intent) {
            OnboardingIntent.RefreshPermissions -> {
                updateState { copy(permissions = permissionStatusProvider.snapshot()) }
            }
            OnboardingIntent.RequestLocation -> {
                emitEffect(OnboardingEffect.TriggerHaptic)
                emitEffect(OnboardingEffect.RequestLocationPermission)
            }
            OnboardingIntent.RequestNotificationAccess -> {
                emitEffect(OnboardingEffect.TriggerHaptic)
                emitEffect(OnboardingEffect.OpenNotificationAccessSettings)
            }
            OnboardingIntent.RequestOverlay -> {
                emitEffect(OnboardingEffect.TriggerHaptic)
                emitEffect(OnboardingEffect.OpenOverlayPermissionSettings)
            }
            OnboardingIntent.RequestDefaultHome -> {
                emitEffect(OnboardingEffect.TriggerHaptic)
                emitEffect(OnboardingEffect.OpenDefaultHomePicker)
            }
            OnboardingIntent.CompleteOnboarding -> {
                emitEffect(OnboardingEffect.TriggerHaptic)
                viewModelScope.launch {
                    settingsRepository.setOnboardingCompleted(true)
                    emitEffect(OnboardingEffect.NavigateToDashboard)
                }
            }
        }
    }
}
