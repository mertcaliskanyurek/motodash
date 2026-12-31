package com.mertcaliskanyurek.motodash.feature.drawer

import androidx.lifecycle.viewModelScope
import com.mertcaliskanyurek.motodash.core.mvi.MviViewModel
import com.mertcaliskanyurek.motodash.domain.repository.InstalledAppsRepository
import com.mertcaliskanyurek.motodash.domain.repository.PermissionChecker
import com.mertcaliskanyurek.motodash.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppDrawerViewModel @Inject constructor(
    private val installedAppsRepository: InstalledAppsRepository,
    private val settingsRepository: SettingsRepository,
    private val permissionStatusProvider: PermissionChecker
) : MviViewModel<AppDrawerUiState, AppDrawerIntent, AppDrawerEffect>(AppDrawerUiState()) {

    init {
        viewModelScope.launch {
            installedAppsRepository.installedApps.collect { apps ->
                updateState { copy(apps = apps, isLoading = false) }
            }
        }
        refresh()
    }

    override fun onIntent(intent: AppDrawerIntent) {
        when (intent) {
            AppDrawerIntent.RefreshApps -> refresh()
            is AppDrawerIntent.LaunchApp -> launchApp(intent.app.packageName)
            AppDrawerIntent.NavigateBack -> emitEffect(AppDrawerEffect.NavigateBack)
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            installedAppsRepository.refreshApps()
        }
    }

    private fun launchApp(packageName: String) {
        viewModelScope.launch {
            val settings = settingsRepository.settings.first()
            if (settings.hapticFeedbackEnabled) {
                emitEffect(AppDrawerEffect.TriggerHaptic)
            }
            val startOverlay = settings.overlayConfig.enabled &&
                permissionStatusProvider.hasOverlayPermission()
            emitEffect(AppDrawerEffect.LaunchExternalApp(packageName = packageName, startOverlay = startOverlay))
        }
    }
}
