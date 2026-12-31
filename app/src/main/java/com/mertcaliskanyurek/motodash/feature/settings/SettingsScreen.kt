package com.mertcaliskanyurek.motodash.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.mertcaliskanyurek.motodash.core.designsystem.ControlCornerRadius
import com.mertcaliskanyurek.motodash.core.designsystem.MinGloveTouchTarget
import com.mertcaliskanyurek.motodash.core.designsystem.MotoGloveButton
import com.mertcaliskanyurek.motodash.core.designsystem.MotoIconButton
import com.mertcaliskanyurek.motodash.core.designsystem.MotoPanelCard
import com.mertcaliskanyurek.motodash.core.designsystem.MotoSegmentedSelector
import com.mertcaliskanyurek.motodash.core.designsystem.MotoStepperRow
import com.mertcaliskanyurek.motodash.core.designsystem.MotoTheme
import com.mertcaliskanyurek.motodash.core.designsystem.MotoToggleRow
import com.mertcaliskanyurek.motodash.domain.model.BrandAccent
import com.mertcaliskanyurek.motodash.domain.model.OverlayConfig
import com.mertcaliskanyurek.motodash.domain.model.OverlayPosition
import com.mertcaliskanyurek.motodash.domain.model.OverlaySize
import com.mertcaliskanyurek.motodash.domain.model.QuickActionType
import com.mertcaliskanyurek.motodash.domain.model.SpeedUnit
import com.mertcaliskanyurek.motodash.domain.model.ThemeMode
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onIntent: (SettingsIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MotoTheme.colors

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Left Category Rail
        Column(
            modifier = Modifier
                .width(236.dp)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                MotoIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to Dashboard",
                    onClick = { onIntent(SettingsIntent.NavigateBack) }
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "SETTINGS",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onBackground
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            SettingsSection.entries.forEach { section ->
                val isSelected = section == state.selectedSection
                val icon = when (section) {
                    SettingsSection.APPEARANCE -> Icons.Rounded.Palette
                    SettingsSection.TELEMETRY -> Icons.Rounded.Speed
                    SettingsSection.ACTIONS_OVERLAY -> Icons.Rounded.Layers
                    SettingsSection.PERMISSIONS -> Icons.Rounded.Shield
                }
                Surface(
                    onClick = { onIntent(SettingsIntent.SelectSection(section)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 68.dp)
                        .testTag("settings_tab_${section.name}"),
                    shape = RoundedCornerShape(ControlCornerRadius),
                    color = if (isSelected) colors.accent else colors.surface,
                    contentColor = if (isSelected) colors.onAccent else colors.onBackground,
                    border = BorderStroke(1.5.dp, if (isSelected) colors.accent else colors.border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(26.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = section.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }

        // Right Content Pane
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (state.selectedSection) {
                SettingsSection.APPEARANCE -> AppearanceSection(state, onIntent)
                SettingsSection.TELEMETRY -> TelemetrySection(state, onIntent)
                SettingsSection.ACTIONS_OVERLAY -> ActionsAndOverlaySection(state, onIntent)
                SettingsSection.PERMISSIONS -> PermissionsSection(state, onIntent)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    val editingSlot = state.editingSlotIndex
    if (editingSlot != null) {
        SlotPickerDialog(
            slotIndex = editingSlot,
            installedApps = state.installedApps,
            onDismiss = { onIntent(SettingsIntent.DismissSlotPicker) },
            onSelect = { type, pkg, label ->
                onIntent(
                    SettingsIntent.AssignQuickActionSlot(
                        slotIndex = editingSlot,
                        type = type,
                        packageName = pkg,
                        label = label
                    )
                )
            }
        )
    }
}

@Composable
private fun AppearanceSection(state: SettingsUiState, onIntent: (SettingsIntent) -> Unit) {
    val colors = MotoTheme.colors
    val settings = state.settings

    SectionHeader("Brand Accent Color")
    MotoPanelCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BrandAccent.entries.chunked(ACCENT_COLUMNS).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { accent ->
                        val selected = accent == settings.brandAccent
                        val swatchColor = Color(accent.argb)
                        Surface(
                            onClick = { onIntent(SettingsIntent.SelectBrandAccent(accent)) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = MinGloveTouchTarget),
                            shape = RoundedCornerShape(ControlCornerRadius),
                            color = colors.surfaceElevated,
                            border = BorderStroke(
                                width = if (selected) 3.dp else 1.5.dp,
                                color = if (selected) swatchColor else colors.border
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = if (accent.onAccentDarkText) Color.Black else Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = accent.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.onBackground
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    SectionHeader("Day / Night Mode")
    MotoSegmentedSelector(
        options = ThemeMode.entries,
        selected = settings.themeMode,
        labelProvider = { it.displayName.uppercase() },
        onSelect = { onIntent(SettingsIntent.SelectThemeMode(it)) }
    )

    MotoToggleRow(
        title = "Keep Screen On",
        subtitle = "Prevent display sleep while MotoDash is visible",
        checked = settings.keepScreenOn,
        onCheckedChange = { onIntent(SettingsIntent.SetKeepScreenOn(it)) }
    )
    MotoToggleRow(
        title = "Auto Max Brightness on Charge",
        subtitle = "Boost display brightness when plugged into bike power",
        checked = settings.autoMaxBrightnessOnCharge,
        onCheckedChange = { onIntent(SettingsIntent.SetAutoMaxBrightnessOnCharge(it)) }
    )
    MotoToggleRow(
        title = "Strong Haptic Feedback",
        subtitle = "Tactile vibration pulse for gloved taps",
        checked = settings.hapticFeedbackEnabled,
        onCheckedChange = { onIntent(SettingsIntent.SetHapticFeedback(it)) }
    )
}

@Composable
private fun TelemetrySection(state: SettingsUiState, onIntent: (SettingsIntent) -> Unit) {
    val settings = state.settings

    SectionHeader("Speed Unit & Warning Limits")
    MotoSegmentedSelector(
        options = SpeedUnit.entries,
        selected = settings.speedUnit,
        labelProvider = { it.label },
        onSelect = { onIntent(SettingsIntent.SelectSpeedUnit(it)) }
    )
    MotoStepperRow(
        title = "Speed Warning Limit",
        subtitle = "Speedometer turns red above this threshold",
        valueText = "${settings.speedWarningLimit} ${settings.speedUnit.label}",
        onDecrement = { onIntent(SettingsIntent.AdjustSpeedWarningLimit(-SPEED_LIMIT_STEP)) },
        onIncrement = { onIntent(SettingsIntent.AdjustSpeedWarningLimit(SPEED_LIMIT_STEP)) }
    )
    MotoStepperRow(
        title = "Battery Overheat Warning",
        subtitle = "Alerts red for handlebar mounts in direct sun",
        valueText = "${settings.batteryTempWarningCelsius}°C",
        onDecrement = { onIntent(SettingsIntent.AdjustBatteryTempWarning(-1)) },
        onIncrement = { onIntent(SettingsIntent.AdjustBatteryTempWarning(1)) }
    )

    SectionHeader("Lean Angle Calibration")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MotoGloveButton(
            label = "ZERO / CALIBRATE",
            icon = Icons.Rounded.CenterFocusStrong,
            onClick = { onIntent(SettingsIntent.CalibrateLeanAngle) },
            modifier = Modifier.weight(1f)
        )
        MotoGloveButton(
            label = "RESET OFFSET",
            icon = Icons.Rounded.Refresh,
            onClick = { onIntent(SettingsIntent.ResetLeanCalibration) },
            containerColor = MotoTheme.colors.surfaceElevated,
            contentColor = MotoTheme.colors.onBackground,
            borderColor = MotoTheme.colors.border,
            modifier = Modifier.weight(1f)
        )
    }

    SectionHeader("Visible Dashboard Sensors")
    MotoToggleRow(
        title = "GPS Speedometer",
        checked = settings.showSpeedometer,
        onCheckedChange = { onIntent(SettingsIntent.SetShowSpeedometer(it)) }
    )
    MotoToggleRow(
        title = "Lean Angle / Tilt Indicator",
        checked = settings.showLeanAngle,
        onCheckedChange = { onIntent(SettingsIntent.SetShowLeanAngle(it)) }
    )
    MotoToggleRow(
        title = "Compass Heading",
        checked = settings.showCompass,
        onCheckedChange = { onIntent(SettingsIntent.SetShowCompass(it)) }
    )
    MotoToggleRow(
        title = "Altitude",
        checked = settings.showAltitude,
        onCheckedChange = { onIntent(SettingsIntent.SetShowAltitude(it)) }
    )
    MotoToggleRow(
        title = "Battery % & Temperature",
        checked = settings.showBattery,
        onCheckedChange = { onIntent(SettingsIntent.SetShowBattery(it)) }
    )
    MotoToggleRow(
        title = "Clock",
        checked = settings.showClock,
        onCheckedChange = { onIntent(SettingsIntent.SetShowClock(it)) }
    )
}

@Composable
private fun ActionsAndOverlaySection(state: SettingsUiState, onIntent: (SettingsIntent) -> Unit) {
    val colors = MotoTheme.colors
    val settings = state.settings
    val overlay = settings.overlayConfig

    SectionHeader("Quick-Launch Dashboard Slots")
    settings.quickActionSlots.chunked(2).forEach { rowSlots ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            rowSlots.forEach { slot ->
                MotoGloveButton(
                    label = "Slot ${slot.index + 1}: ${slot.label}",
                    icon = Icons.Rounded.Apps,
                    onClick = { onIntent(SettingsIntent.OpenSlotPicker(slot.index)) },
                    containerColor = colors.surfaceElevated,
                    contentColor = colors.onBackground,
                    borderColor = colors.border,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    SectionHeader("Floating Ride Bar Overlay")
    MotoToggleRow(
        title = "Enable Floating Overlay",
        subtitle = "Show back button, live speed, and media controls over Maps/Waze",
        checked = overlay.enabled,
        onCheckedChange = { onIntent(SettingsIntent.SetOverlayEnabled(it)) }
    )

    SectionHeader("Overlay Position")
    MotoSegmentedSelector(
        options = OverlayPosition.entries,
        selected = overlay.position,
        labelProvider = { it.displayName.uppercase() },
        onSelect = { onIntent(SettingsIntent.SelectOverlayPosition(it)) }
    )

    SectionHeader("Overlay Size")
    MotoSegmentedSelector(
        options = OverlaySize.entries,
        selected = overlay.size,
        labelProvider = { it.displayName.uppercase() },
        onSelect = { onIntent(SettingsIntent.SelectOverlaySize(it)) }
    )

    MotoPanelCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Overlay Opacity",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onBackground
                )
                Text(
                    text = "${(overlay.opacity * 100).roundToInt()}%",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.accent
                )
            }
            Slider(
                value = overlay.opacity,
                onValueChange = { onIntent(SettingsIntent.SelectOverlayOpacity(it)) },
                valueRange = OverlayConfig.MIN_OPACITY..OverlayConfig.MAX_OPACITY,
                colors = SliderDefaults.colors(
                    thumbColor = colors.accent,
                    activeTrackColor = colors.accent
                )
            )
        }
    }
}

@Composable
private fun PermissionsSection(state: SettingsUiState, onIntent: (SettingsIntent) -> Unit) {
    val permissions = state.permissions
    val colors = MotoTheme.colors

    SectionHeader("System Status")
    PermissionStatusRow("Location (GPS)", permissions.hasLocationPermission)
    PermissionStatusRow("Notification Access (Media)", permissions.hasNotificationAccess)
    PermissionStatusRow("Display Over Other Apps", permissions.hasOverlayPermission)
    PermissionStatusRow("Default Home Launcher", permissions.isDefaultHomeApp)

    Spacer(modifier = Modifier.height(6.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MotoGloveButton(
            label = "OPEN PERMISSIONS CHECKLIST",
            icon = Icons.Rounded.Shield,
            onClick = { onIntent(SettingsIntent.OpenPermissionsChecklist) },
            modifier = Modifier.weight(1f)
        )
        MotoGloveButton(
            label = if (permissions.isDefaultHomeApp) "SWITCH DEFAULT HOME APP" else "SET AS DEFAULT HOME APP",
            icon = Icons.Rounded.Home,
            onClick = { onIntent(SettingsIntent.RequestDefaultHomeApp) },
            containerColor = colors.surfaceElevated,
            contentColor = colors.onBackground,
            borderColor = colors.accent,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PermissionStatusRow(label: String, granted: Boolean) {
    val colors = MotoTheme.colors
    MotoPanelCard(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = MinGloveTouchTarget),
        borderColor = if (granted) colors.safe else colors.border
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
            Text(
                text = if (granted) "GRANTED" else "NOT SET",
                style = MaterialTheme.typography.labelLarge,
                color = if (granted) colors.safe else colors.warning
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MotoTheme.colors.accent,
        modifier = Modifier.padding(top = 6.dp, start = 4.dp)
    )
}

@Composable
private fun SlotPickerDialog(
    slotIndex: Int,
    installedApps: List<com.mertcaliskanyurek.motodash.domain.model.InstalledApp>,
    onDismiss: () -> Unit,
    onSelect: (QuickActionType, String?, String?) -> Unit
) {
    val colors = MotoTheme.colors
    Dialog(onDismissRequest = onDismiss) {
        MotoPanelCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp),
            borderColor = colors.accent
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Text(
                    text = "Assign Slot ${slotIndex + 1}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onBackground
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val builtIns = listOf(
                        QuickActionType.NAVIGATION,
                        QuickActionType.PHONE,
                        QuickActionType.APP_DRAWER,
                        QuickActionType.SETTINGS
                    )
                    items(builtIns) { type ->
                        PickerRow(
                            label = "${type.defaultLabel} (Built-in)",
                            onClick = { onSelect(type, null, null) }
                        )
                    }
                    item {
                        HorizontalDivider(color = colors.border, modifier = Modifier.padding(vertical = 4.dp))
                    }
                    items(installedApps, key = { it.packageName }) { app ->
                        PickerRow(
                            label = app.label,
                            onClick = { onSelect(QuickActionType.CUSTOM_APP, app.packageName, app.label) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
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

@Composable
private fun PickerRow(label: String, onClick: () -> Unit) {
    val colors = MotoTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clip(RoundedCornerShape(ControlCornerRadius))
            .background(colors.surfaceElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onBackground
        )
    }
}

private const val ACCENT_COLUMNS = 3
private const val SPEED_LIMIT_STEP = 5
