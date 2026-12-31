package com.mertcaliskanyurek.motodash.feature.dashboard

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.mertcaliskanyurek.motodash.core.designsystem.ControlCornerRadius
import com.mertcaliskanyurek.motodash.core.designsystem.MinGloveTouchTarget
import com.mertcaliskanyurek.motodash.core.designsystem.MotoGloveButton
import com.mertcaliskanyurek.motodash.core.designsystem.MotoIconButton
import com.mertcaliskanyurek.motodash.core.designsystem.MotoPanelCard
import com.mertcaliskanyurek.motodash.core.designsystem.MotoTheme

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    artwork: Bitmap?,
    onIntent: (DashboardIntent) -> Unit,
    modifier: Modifier = Modifier,
    hasAlternativeHome: Boolean = true
) {
    val colors = MotoTheme.colors
    val settings = state.settings
    val hasSecondaryRow = settings.showLeanAngle || settings.showCompass || settings.showAltitude

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DashboardTopBar(
            state = state,
            onToggleTheme = { onIntent(DashboardIntent.ToggleDayNightMode) },
            onOpenSettings = { onIntent(DashboardIntent.OpenSettings) },
            onOpenPermissions = { onIntent(DashboardIntent.OpenOnboarding) },
            onExit = { onIntent(DashboardIntent.ExitLauncher) }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Left Panel (~55%): Dynamic Telemetry & Ride Computer
            if (settings.showSpeedometer || hasSecondaryRow) {
                Column(
                    modifier = Modifier
                        .weight(LEFT_PANEL_WEIGHT)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (settings.showSpeedometer) {
                        SpeedometerCard(
                            state = state,
                            onRequestLocation = { onIntent(DashboardIntent.RequestLocationPermission) },
                            modifier = Modifier.weight(if (hasSecondaryRow) SPEED_PANEL_WEIGHT else 1f)
                        )
                    }
                    if (hasSecondaryRow) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(if (settings.showSpeedometer) SECONDARY_ROW_WEIGHT else 1f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (settings.showLeanAngle) {
                                LeanAngleCard(
                                    leanAngleDegrees = state.leanAngleDegrees,
                                    onCalibrate = { onIntent(DashboardIntent.CalibrateLeanAngle) },
                                    modifier = Modifier.weight(LEAN_CARD_WEIGHT)
                                )
                            }
                            if (settings.showCompass) {
                                CompassCard(
                                    degrees = state.compassDegrees,
                                    cardinal = state.compassCardinal,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (settings.showAltitude) {
                                AltitudeCard(
                                    altitudeValue = state.altitudeValue,
                                    unitLabel = state.altitudeUnitLabel,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Right Panel (~45%): Universal Media Controller & 2x2 Quick Actions
            Column(
                modifier = Modifier
                    .weight(if (settings.showSpeedometer || hasSecondaryRow) RIGHT_PANEL_WEIGHT else 1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MediaControllerCard(
                    state = state,
                    artwork = artwork,
                    onPlayPause = { onIntent(DashboardIntent.MediaPlayPause) },
                    onNext = { onIntent(DashboardIntent.MediaNext) },
                    onPrevious = { onIntent(DashboardIntent.MediaPrevious) },
                    onOpenNotificationAccess = { onIntent(DashboardIntent.OpenNotificationAccessSettings) },
                    modifier = Modifier.weight(MEDIA_PANEL_WEIGHT)
                )
                QuickActionGrid(
                    slots = settings.quickActionSlots,
                    onSlotClick = { onIntent(DashboardIntent.QuickActionClicked(it)) },
                    modifier = Modifier.weight(QUICK_ACTIONS_WEIGHT)
                )
            }
        }
    }

    if (state.showExitDialog) {
        ExitLauncherDialog(
            hasAlternativeHome = hasAlternativeHome,
            onSwitchDefaultLauncher = { onIntent(DashboardIntent.SwitchDefaultLauncher) },
            onOpenFallbackHome = { onIntent(DashboardIntent.OpenFallbackHome) },
            onDismiss = { onIntent(DashboardIntent.DismissExitDialog) }
        )
    }
}

@Composable
private fun DashboardTopBar(
    state: DashboardUiState,
    onToggleTheme: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPermissions: () -> Unit,
    onExit: () -> Unit
) {
    val colors = MotoTheme.colors
    val settings = state.settings

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(MinGloveTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (settings.showClock) {
                Text(
                    text = state.currentTime,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onBackground
                )
            }
            if (settings.showBattery) {
                BatteryTempPill(
                    percent = state.batteryPercent,
                    tempCelsius = state.batteryTempCelsius,
                    isCharging = state.isCharging,
                    isOverheating = state.isBatteryOverheating
                )
            }
            if (!state.permissions.allCoreGranted) {
                Surface(
                    onClick = onOpenPermissions,
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(ControlCornerRadius),
                    color = colors.surfaceElevated,
                    contentColor = colors.warning
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Setup Permissions"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PERMISSIONS",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MotoIconButton(
                icon = if (state.isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = "Toggle Day or Night Mode",
                onClick = onToggleTheme,
                size = MinGloveTouchTarget,
                modifier = Modifier.testTag("theme_toggle_button")
            )
            MotoIconButton(
                icon = Icons.Rounded.Settings,
                contentDescription = "Open Settings",
                onClick = onOpenSettings,
                borderColor = colors.accent,
                size = MinGloveTouchTarget,
                modifier = Modifier.testTag("settings_button")
            )
            MotoIconButton(
                icon = Icons.AutoMirrored.Rounded.ExitToApp,
                contentDescription = "Exit to Phone Home",
                onClick = onExit,
                size = MinGloveTouchTarget,
                modifier = Modifier.testTag("exit_button")
            )
        }
    }
}

@Composable
private fun ExitLauncherDialog(
    hasAlternativeHome: Boolean,
    onSwitchDefaultLauncher: () -> Unit,
    onOpenFallbackHome: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MotoTheme.colors
    Dialog(onDismissRequest = onDismiss) {
        MotoPanelCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("exit_launcher_dialog"),
            borderColor = colors.accent
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "EXIT MOTODASH",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onBackground
                )
                Text(
                    text = "MotoDash is currently your default Home app.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceSecondary
                )
                MotoGloveButton(
                    label = "SWITCH DEFAULT LAUNCHER",
                    icon = Icons.Rounded.Settings,
                    onClick = onSwitchDefaultLauncher,
                    modifier = Modifier.fillMaxWidth()
                )
                if (hasAlternativeHome) {
                    MotoGloveButton(
                        label = "OPEN PHONE HOME ONCE",
                        icon = Icons.Rounded.Home,
                        onClick = onOpenFallbackHome,
                        containerColor = colors.surfaceElevated,
                        contentColor = colors.onBackground,
                        borderColor = colors.accent,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                MotoGloveButton(
                    label = "CANCEL",
                    onClick = onDismiss,
                    containerColor = colors.surfaceElevated,
                    contentColor = colors.onBackground,
                    borderColor = colors.border,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private const val LEFT_PANEL_WEIGHT = 0.55f
private const val RIGHT_PANEL_WEIGHT = 0.45f
private const val SPEED_PANEL_WEIGHT = 0.60f
private const val SECONDARY_ROW_WEIGHT = 0.40f
private const val LEAN_CARD_WEIGHT = 1.25f
private const val MEDIA_PANEL_WEIGHT = 0.48f
private const val QUICK_ACTIONS_WEIGHT = 0.52f
