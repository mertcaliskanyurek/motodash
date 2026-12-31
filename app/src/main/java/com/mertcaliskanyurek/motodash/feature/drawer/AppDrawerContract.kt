package com.mertcaliskanyurek.motodash.feature.drawer

import com.mertcaliskanyurek.motodash.domain.model.InstalledApp

data class AppDrawerUiState(
    val apps: List<InstalledApp> = emptyList(),
    val isLoading: Boolean = true
)

sealed interface AppDrawerIntent {
    data object RefreshApps : AppDrawerIntent
    data class LaunchApp(val app: InstalledApp) : AppDrawerIntent
    data object NavigateBack : AppDrawerIntent
}

sealed interface AppDrawerEffect {
    data object NavigateBack : AppDrawerEffect
    data class LaunchExternalApp(val packageName: String, val startOverlay: Boolean) : AppDrawerEffect
    data object TriggerHaptic : AppDrawerEffect
}
