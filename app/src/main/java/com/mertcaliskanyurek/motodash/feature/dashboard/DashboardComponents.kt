package com.mertcaliskanyurek.motodash.feature.dashboard

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mertcaliskanyurek.motodash.core.designsystem.ControlCornerRadius
import com.mertcaliskanyurek.motodash.core.designsystem.MinGloveTouchTarget
import com.mertcaliskanyurek.motodash.core.designsystem.MotoGloveButton
import com.mertcaliskanyurek.motodash.core.designsystem.MotoIconButton
import com.mertcaliskanyurek.motodash.core.designsystem.MotoPanelCard
import com.mertcaliskanyurek.motodash.core.designsystem.MotoTheme
import com.mertcaliskanyurek.motodash.domain.model.QuickActionSlot
import com.mertcaliskanyurek.motodash.domain.model.QuickActionType
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SpeedometerCard(
    state: DashboardUiState,
    onRequestLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MotoTheme.colors
    val isWarning = state.isSpeedWarning
    val bgColor = if (isWarning) colors.dangerContainer else colors.surface
    val borderColor = if (isWarning) colors.danger else colors.accent
    val speedColor = if (isWarning) colors.danger else colors.onBackground

    MotoPanelCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("speedometer_card"),
        backgroundColor = bgColor,
        borderColor = borderColor,
        borderWidth = if (isWarning) 3.dp else 2.dp
    ) {
        if (!state.permissions.hasLocationPermission) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = onRequestLocation)
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.GpsOff,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "TAP TO ENABLE GPS SPEED",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onBackground
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.align(Alignment.TopStart),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (state.hasGpsFix) "GPS LIVE" else "ACQUIRING GPS…",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (state.hasGpsFix) colors.safe else colors.warning
                    )
                    if (isWarning) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = colors.danger
                        ) {
                            Text(
                                text = "LIMIT ${state.settings.speedWarningLimit}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = state.speedDisplay?.toString() ?: "--",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 112.sp,
                        lineHeight = 112.sp
                    ),
                    color = speedColor,
                    modifier = Modifier.align(Alignment.Center)
                )

                Text(
                    text = state.settings.speedUnit.label,
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (isWarning) colors.danger else colors.accent,
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            }
        }
    }
}

@Composable
fun LeanAngleCard(
    leanAngleDegrees: Float,
    onCalibrate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MotoTheme.colors
    val rounded = leanAngleDegrees.roundToInt()
    val direction = when {
        rounded < -1 -> "L"
        rounded > 1 -> "R"
        else -> ""
    }
    val displayText = "${abs(rounded)}°$direction"
    val isExtreme = abs(leanAngleDegrees) >= EXTREME_LEAN_DEG

    MotoPanelCard(
        modifier = modifier
            .fillMaxSize()
            .testTag("lean_angle_card"),
        borderColor = if (isExtreme) colors.danger else colors.border
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                ) {
                    val center = Offset(size.width / 2f, size.height * 0.78f)
                    val radius = (size.height * 0.65f).coerceAtMost(size.width * 0.4f)
                    drawArc(
                        color = colors.border,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(center.x - radius, center.y - radius),
                        size = Size(radius * 2f, radius * 2f),
                        style = Stroke(width = 8f, cap = StrokeCap.Round)
                    )
                    val angleRad = Math.toRadians((leanAngleDegrees - 90f).toDouble())
                    val tip = Offset(
                        x = center.x + (radius * cos(angleRad)).toFloat(),
                        y = center.y + (radius * sin(angleRad)).toFloat()
                    )
                    drawLine(
                        color = if (isExtreme) colors.danger else colors.accent,
                        start = center,
                        end = tip,
                        strokeWidth = 10f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = colors.onBackground,
                        radius = 7f,
                        center = center
                    )
                }
                Text(
                    text = displayText,
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (isExtreme) colors.danger else colors.onBackground
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            MotoIconButton(
                icon = Icons.Rounded.CenterFocusStrong,
                contentDescription = "Zero Lean Angle",
                onClick = onCalibrate,
                containerColor = colors.surfaceElevated,
                borderColor = colors.accent,
                size = MinGloveTouchTarget
            )
        }
    }
}

@Composable
fun MiniTelemetryCard(
    label: String,
    value: String,
    unit: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val colors = MotoTheme.colors
    MotoPanelCard(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceSecondary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 36.sp),
                    color = colors.onBackground,
                    maxLines = 1
                )
                if (unit.isNotBlank()) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.accent,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CompassCard(
    degrees: Int?,
    cardinal: String,
    modifier: Modifier = Modifier
) {
    MiniTelemetryCard(
        label = "HEADING",
        value = cardinal,
        unit = degrees?.let { "$it°" } ?: "",
        icon = Icons.Rounded.Explore,
        modifier = modifier
    )
}

@Composable
fun AltitudeCard(
    altitudeValue: Int?,
    unitLabel: String,
    modifier: Modifier = Modifier
) {
    MiniTelemetryCard(
        label = "ALTITUDE",
        value = altitudeValue?.toString() ?: "--",
        unit = if (altitudeValue != null) unitLabel else "",
        icon = Icons.Rounded.Landscape,
        modifier = modifier
    )
}

@Composable
fun MediaControllerCard(
    state: DashboardUiState,
    artwork: Bitmap?,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MotoTheme.colors
    val media = state.mediaState
    val artworkImage = remember(artwork) { artwork?.asImageBitmap() }

    MotoPanelCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("media_card")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (artworkImage != null) {
                Image(
                    bitmap = artworkImage,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(18.dp)
                        .alpha(ARTWORK_ALPHA)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    colors.surface.copy(alpha = 0.55f),
                                    colors.surface.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
            }

            if (!media.hasPermission) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(onClick = onOpenNotificationAccess)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsOff,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "ENABLE MEDIA CONTROL",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onBackground
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = media.title.ifBlank { "No Active Media" },
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = media.artist.ifBlank { "Play music in any app" },
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onSurfaceSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MotoIconButton(
                            icon = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous Track",
                            onClick = onPrevious,
                            size = 72.dp,
                            iconSize = 36.dp,
                            modifier = Modifier.weight(1f)
                        )
                        MotoIconButton(
                            icon = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (media.isPlaying) "Pause" else "Play",
                            onClick = onPlayPause,
                            containerColor = colors.accent,
                            contentColor = colors.onAccent,
                            borderColor = colors.accent,
                            size = 72.dp,
                            iconSize = 42.dp,
                            modifier = Modifier.weight(PLAY_BUTTON_WEIGHT)
                        )
                        MotoIconButton(
                            icon = Icons.Rounded.SkipNext,
                            contentDescription = "Next Track",
                            onClick = onNext,
                            size = 72.dp,
                            iconSize = 36.dp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionGrid(
    slots: List<QuickActionSlot>,
    onSlotClick: (QuickActionSlot) -> Unit,
    modifier: Modifier = Modifier
) {
    val firstRow = slots.take(2)
    val secondRow = slots.drop(2).take(2)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            firstRow.forEach { slot ->
                QuickActionTile(
                    slot = slot,
                    onClick = { onSlotClick(slot) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            secondRow.forEach { slot ->
                QuickActionTile(
                    slot = slot,
                    onClick = { onSlotClick(slot) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    slot: QuickActionSlot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MotoTheme.colors
    val icon = when (slot.type) {
        QuickActionType.NAVIGATION -> Icons.Rounded.Navigation
        QuickActionType.PHONE -> Icons.Rounded.Phone
        QuickActionType.APP_DRAWER -> Icons.Rounded.Apps
        QuickActionType.SETTINGS -> Icons.Rounded.Settings
        QuickActionType.CUSTOM_APP -> Icons.Rounded.Apps
    }

    MotoGloveButton(
        label = slot.label,
        icon = icon,
        onClick = onClick,
        containerColor = colors.surfaceElevated,
        contentColor = colors.onBackground,
        borderColor = colors.border,
        modifier = modifier
    )
}

@Composable
fun BatteryTempPill(
    percent: Int,
    tempCelsius: Float,
    isCharging: Boolean,
    isOverheating: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = MotoTheme.colors
    val bgColor = if (isOverheating) colors.danger else colors.surfaceElevated
    val contentColor = if (isOverheating) Color.White else colors.onBackground
    val tempRounded = tempCelsius.roundToInt()

    Surface(
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(ControlCornerRadius),
        color = bgColor,
        contentColor = contentColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (isCharging) "⚡ $percent%" else "$percent%",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
            )
            Text(
                text = "$tempRounded°C",
                style = MaterialTheme.typography.titleMedium,
                color = if (isOverheating) Color.White else colors.accent
            )
        }
    }
}

private const val EXTREME_LEAN_DEG = 40f
private const val ARTWORK_ALPHA = 0.38f
private const val PLAY_BUTTON_WEIGHT = 1.3f
