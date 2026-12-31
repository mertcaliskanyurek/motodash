package com.mertcaliskanyurek.motodash.feature.navigation

import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mertcaliskanyurek.motodash.core.haptics.HapticFeedbackManager
import com.mertcaliskanyurek.motodash.core.launcher.AppLaunchHelper
import com.mertcaliskanyurek.motodash.core.permissions.PermissionStatusProvider
import com.mertcaliskanyurek.motodash.data.apps.AppIconProvider
import com.mertcaliskanyurek.motodash.data.media.MediaArtworkProvider
import com.mertcaliskanyurek.motodash.domain.model.QuickActionType
import com.mertcaliskanyurek.motodash.feature.dashboard.DashboardEffect
import com.mertcaliskanyurek.motodash.feature.dashboard.DashboardIntent
import com.mertcaliskanyurek.motodash.feature.dashboard.DashboardScreen
import com.mertcaliskanyurek.motodash.feature.dashboard.DashboardViewModel
import com.mertcaliskanyurek.motodash.feature.drawer.AppDrawerEffect
import com.mertcaliskanyurek.motodash.feature.drawer.AppDrawerIntent
import com.mertcaliskanyurek.motodash.feature.drawer.AppDrawerScreen
import com.mertcaliskanyurek.motodash.feature.drawer.AppDrawerViewModel
import com.mertcaliskanyurek.motodash.feature.onboarding.OnboardingEffect
import com.mertcaliskanyurek.motodash.feature.onboarding.OnboardingIntent
import com.mertcaliskanyurek.motodash.feature.onboarding.OnboardingScreen
import com.mertcaliskanyurek.motodash.feature.onboarding.OnboardingViewModel
import com.mertcaliskanyurek.motodash.feature.overlay.OverlayForegroundService
import com.mertcaliskanyurek.motodash.feature.settings.SettingsEffect
import com.mertcaliskanyurek.motodash.feature.settings.SettingsIntent
import com.mertcaliskanyurek.motodash.feature.settings.SettingsScreen
import com.mertcaliskanyurek.motodash.feature.settings.SettingsViewModel

@Composable
fun MotoDashNavHost(
    startDestination: String,
    hapticFeedbackManager: HapticFeedbackManager,
    permissionStatusProvider: PermissionStatusProvider,
    appLaunchHelper: AppLaunchHelper,
    appIconProvider: AppIconProvider,
    artworkProvider: MediaArtworkProvider,
    onRequestLocationPermission: () -> Unit,
    onRequestDefaultHomeRole: () -> Unit,
    onExitMotoDash: () -> Unit
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val systemDark = isSystemInDarkTheme()

    NavHost(navController = navController, startDestination = startDestination) {
        composable(MotoRoutes.ONBOARDING) {
            val viewModel: OnboardingViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsState()

            OnResumeEffect(lifecycleOwner) {
                viewModel.onIntent(OnboardingIntent.RefreshPermissions)
            }

            LaunchedEffect(viewModel) {
                viewModel.uiEffect.collect { effect ->
                    when (effect) {
                        OnboardingEffect.RequestLocationPermission -> onRequestLocationPermission()
                        OnboardingEffect.OpenNotificationAccessSettings ->
                            context.startActivity(permissionStatusProvider.createNotificationListenerSettingsIntent())
                        OnboardingEffect.OpenOverlayPermissionSettings ->
                            context.startActivity(permissionStatusProvider.createOverlayPermissionIntent())
                        OnboardingEffect.OpenDefaultHomePicker -> onRequestDefaultHomeRole()
                        OnboardingEffect.NavigateToDashboard -> {
                            navController.navigate(MotoRoutes.DASHBOARD) {
                                popUpTo(MotoRoutes.ONBOARDING) { inclusive = true }
                            }
                        }
                        OnboardingEffect.TriggerHaptic -> hapticFeedbackManager.triggerClick(true)
                    }
                }
            }

            OnboardingScreen(state = state, onIntent = viewModel::onIntent)
        }

        composable(MotoRoutes.DASHBOARD) {
            val viewModel: DashboardViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsState()
            val artwork by artworkProvider.artwork.collectAsState()

            LaunchedEffect(systemDark) {
                viewModel.updateSystemDarkTheme(systemDark)
            }

            OnResumeEffect(lifecycleOwner) {
                viewModel.onIntent(DashboardIntent.RefreshPermissions)
            }

            LaunchedEffect(viewModel) {
                viewModel.uiEffect.collect { effect ->
                    when (effect) {
                        DashboardEffect.NavigateToSettings -> navController.navigate(MotoRoutes.SETTINGS)
                        DashboardEffect.NavigateToAppDrawer -> navController.navigate(MotoRoutes.DRAWER)
                        DashboardEffect.NavigateToOnboarding -> navController.navigate(MotoRoutes.ONBOARDING)
                        is DashboardEffect.LaunchExternalApp -> {
                            val launched = appLaunchHelper.launchApp(effect.packageName, effect.fallbackAction)
                            if (launched && effect.startOverlay) {
                                OverlayForegroundService.start(context)
                            } else if (!launched) {
                                Toast.makeText(context, "App not installed", Toast.LENGTH_SHORT).show()
                            }
                        }
                        DashboardEffect.RequestLocationPermission -> onRequestLocationPermission()
                        DashboardEffect.OpenNotificationAccessSettings ->
                            context.startActivity(permissionStatusProvider.createNotificationListenerSettingsIntent())
                        DashboardEffect.ExitApp -> onExitMotoDash()
                        DashboardEffect.OpenHomeSettings -> {
                            try {
                                context.startActivity(permissionStatusProvider.createHomeSettingsIntent())
                            } catch (_: ActivityNotFoundException) {
                                Toast
                                    .makeText(
                                        context,
                                        "Home settings unavailable on this device",
                                        Toast.LENGTH_SHORT
                                    ).show()
                            }
                        }
                        DashboardEffect.LaunchAlternativeHome -> {
                            OverlayForegroundService.stop(context)
                            if (!appLaunchHelper.launchAlternativeHomeApp()) {
                                try {
                                    context.startActivity(permissionStatusProvider.createHomeSettingsIntent())
                                } catch (_: ActivityNotFoundException) {
                                    Toast
                                        .makeText(
                                            context,
                                            "No other launcher found",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                }
                            }
                        }
                        DashboardEffect.TriggerHaptic -> hapticFeedbackManager.triggerClick(true)
                        is DashboardEffect.ShowToast ->
                            Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }

            val hasAlternativeHome = remember { appLaunchHelper.hasAlternativeHomeApp() }
            DashboardScreen(
                state = state,
                artwork = artwork,
                onIntent = viewModel::onIntent,
                hasAlternativeHome = hasAlternativeHome
            )
        }

        composable(MotoRoutes.DRAWER) {
            val viewModel: AppDrawerViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsState()

            OnResumeEffect(lifecycleOwner) {
                viewModel.onIntent(AppDrawerIntent.RefreshApps)
            }

            LaunchedEffect(viewModel) {
                viewModel.uiEffect.collect { effect ->
                    when (effect) {
                        AppDrawerEffect.NavigateBack -> navController.popBackStack()
                        is AppDrawerEffect.LaunchExternalApp -> {
                            val launched = appLaunchHelper.launchApp(effect.packageName, QuickActionType.CUSTOM_APP)
                            if (launched && effect.startOverlay) {
                                OverlayForegroundService.start(context)
                            }
                        }
                        AppDrawerEffect.TriggerHaptic -> hapticFeedbackManager.triggerClick(true)
                    }
                }
            }

            AppDrawerScreen(
                state = state,
                iconLoader = appIconProvider::getIcon,
                onIntent = viewModel::onIntent
            )
        }

        composable(MotoRoutes.SETTINGS) {
            val viewModel: SettingsViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsState()

            OnResumeEffect(lifecycleOwner) {
                viewModel.onIntent(SettingsIntent.RefreshPermissions)
            }

            LaunchedEffect(viewModel) {
                viewModel.uiEffect.collect { effect ->
                    when (effect) {
                        SettingsEffect.NavigateBack -> navController.popBackStack()
                        SettingsEffect.NavigateToOnboarding -> navController.navigate(MotoRoutes.ONBOARDING)
                        SettingsEffect.LaunchDefaultHomePicker -> onRequestDefaultHomeRole()
                        SettingsEffect.TriggerHaptic -> hapticFeedbackManager.triggerClick(true)
                        is SettingsEffect.ShowToast ->
                            Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }

            SettingsScreen(state = state, onIntent = viewModel::onIntent)
        }
    }
}

@Composable
private fun OnResumeEffect(
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    onResume: () -> Unit
) {
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onResume()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}
