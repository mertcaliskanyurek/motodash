package com.mertcaliskanyurek.motodash

import android.Manifest
import android.content.ActivityNotFoundException
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.mertcaliskanyurek.motodash.core.designsystem.MotoDashTheme
import com.mertcaliskanyurek.motodash.core.haptics.HapticFeedbackManager
import com.mertcaliskanyurek.motodash.core.launcher.AppLaunchHelper
import com.mertcaliskanyurek.motodash.core.permissions.PermissionStatusProvider
import com.mertcaliskanyurek.motodash.data.apps.AppIconProvider
import com.mertcaliskanyurek.motodash.data.media.MediaArtworkProvider
import com.mertcaliskanyurek.motodash.domain.model.TelemetrySnapshot
import com.mertcaliskanyurek.motodash.domain.repository.SettingsRepository
import com.mertcaliskanyurek.motodash.domain.repository.TelemetryRepository
import com.mertcaliskanyurek.motodash.domain.theme.AmbientLightThemeResolver
import com.mertcaliskanyurek.motodash.feature.navigation.MotoDashNavHost
import com.mertcaliskanyurek.motodash.feature.navigation.MotoRoutes
import com.mertcaliskanyurek.motodash.feature.overlay.OverlayForegroundService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var telemetryRepository: TelemetryRepository

    @Inject
    lateinit var hapticFeedbackManager: HapticFeedbackManager

    @Inject
    lateinit var permissionStatusProvider: PermissionStatusProvider

    @Inject
    lateinit var appLaunchHelper: AppLaunchHelper

    @Inject
    lateinit var appIconProvider: AppIconProvider

    @Inject
    lateinit var artworkProvider: MediaArtworkProvider

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        telemetryRepository.refreshPermissions()
    }

    private val homeRoleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        // Onboarding/Settings refreshes status automatically in ON_RESUME.
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureImmersiveMode()

        val initialSettings = runBlocking { settingsRepository.settings.first() }
        val startDestination = if (initialSettings.onboardingCompleted) {
            MotoRoutes.DASHBOARD
        } else {
            MotoRoutes.ONBOARDING
        }

        setContent {
            val settings by settingsRepository.settings.collectAsState(initial = initialSettings)
            val telemetry by telemetryRepository.telemetry.collectAsState(initial = TelemetrySnapshot())
            val systemDark = isSystemInDarkTheme()
            var lastDark by remember { mutableStateOf(systemDark) }

            val isDarkTheme = AmbientLightThemeResolver.shouldUseDarkTheme(
                themeMode = settings.themeMode,
                ambientLux = telemetry.ambientLux,
                systemDarkTheme = systemDark,
                previousDark = lastDark
            )
            lastDark = isDarkTheme

            LaunchedEffect(settings.keepScreenOn) {
                if (settings.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            LaunchedEffect(settings.autoMaxBrightnessOnCharge, telemetry.isCharging) {
                val attrs = window.attributes
                attrs.screenBrightness = if (settings.autoMaxBrightnessOnCharge && telemetry.isCharging) {
                    WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
                } else {
                    WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                }
                window.attributes = attrs
            }

            MotoDashTheme(
                brandAccent = settings.brandAccent,
                isDarkTheme = isDarkTheme
            ) {
                MotoDashNavHost(
                    startDestination = startDestination,
                    hapticFeedbackManager = hapticFeedbackManager,
                    permissionStatusProvider = permissionStatusProvider,
                    appLaunchHelper = appLaunchHelper,
                    appIconProvider = appIconProvider,
                    artworkProvider = artworkProvider,
                    onRequestLocationPermission = ::requestLocationPermission,
                    onRequestDefaultHomeRole = ::requestDefaultHomeRole,
                    onExitMotoDash = ::exitMotoDash
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        configureImmersiveMode()
        OverlayForegroundService.stop(this)
    }

    private fun configureImmersiveMode() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    private fun requestLocationPermission() {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    private fun exitMotoDash() {
        OverlayForegroundService.stop(this)
        finishAndRemoveTask()
    }

    private fun requestDefaultHomeRole() {
        val intent = permissionStatusProvider.createDefaultHomeRoleIntent() ?: return
        try {
            homeRoleLauncher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "Home settings unavailable on this device", Toast.LENGTH_SHORT).show()
        }
    }
}
