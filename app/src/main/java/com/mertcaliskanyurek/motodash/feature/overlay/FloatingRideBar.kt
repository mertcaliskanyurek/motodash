package com.mertcaliskanyurek.motodash.feature.overlay

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mertcaliskanyurek.motodash.core.designsystem.MotoColors
import com.mertcaliskanyurek.motodash.domain.model.BrandAccent
import com.mertcaliskanyurek.motodash.domain.model.OverlayConfig

@Composable
fun FloatingRideBar(
    config: OverlayConfig,
    brandAccent: BrandAccent,
    speedText: String,
    unitLabel: String,
    isSpeedWarning: Boolean,
    isPlaying: Boolean,
    onReturnToDashboard: () -> Unit,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(brandAccent.argb)
    val onAccent = if (brandAccent.onAccentDarkText) Color.Black else Color.White
    val btnSize = config.size.buttonSizeDp.dp
    val speedColor = if (isSpeedWarning) MotoColors.DangerRed else Color.White
    val barBg = Color.Black.copy(alpha = config.opacity)

    Surface(
        modifier = modifier.pointerInput(Unit) {
            detectDragGestures { change, dragAmount ->
                change.consume()
                onDrag(dragAmount.x, dragAmount.y)
            }
        },
        shape = RoundedCornerShape(18.dp),
        color = barBg,
        border = BorderStroke(2.dp, if (isSpeedWarning) MotoColors.DangerRed else accent)
    ) {
        if (config.position.isVertical) {
            Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OverlayButton(Icons.Rounded.Home, "Back to MotoDash", accent, onAccent, btnSize, onReturnToDashboard)
                SpeedChip(speedText, unitLabel, speedColor)
                OverlayButton(
                    Icons.Rounded.SkipPrevious,
                    "Previous",
                    OverlayButtonSurface,
                    Color.White,
                    btnSize,
                    onPrevious
                )
                OverlayButton(
                    icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    description = if (isPlaying) "Pause" else "Play",
                    containerColor = accent,
                    contentColor = onAccent,
                    size = btnSize,
                    onClick = onPlayPause
                )
                OverlayButton(Icons.Rounded.SkipNext, "Next", OverlayButtonSurface, Color.White, btnSize, onNext)
            }
        } else {
            Row(
                modifier = Modifier.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OverlayButton(Icons.Rounded.Home, "Back to MotoDash", accent, onAccent, btnSize, onReturnToDashboard)
                SpeedChip(speedText, unitLabel, speedColor)
                OverlayButton(
                    Icons.Rounded.SkipPrevious,
                    "Previous",
                    OverlayButtonSurface,
                    Color.White,
                    btnSize,
                    onPrevious
                )
                OverlayButton(
                    icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    description = if (isPlaying) "Pause" else "Play",
                    containerColor = accent,
                    contentColor = onAccent,
                    size = btnSize,
                    onClick = onPlayPause
                )
                OverlayButton(Icons.Rounded.SkipNext, "Next", OverlayButtonSurface, Color.White, btnSize, onNext)
            }
        }
    }
}

@Composable
private fun OverlayButton(
    icon: ImageVector,
    description: String,
    containerColor: Color,
    contentColor: Color,
    size: Dp,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(size),
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        contentColor = contentColor
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            modifier = Modifier.padding(10.dp)
        )
    }
}

@Composable
private fun SpeedChip(speedText: String, unitLabel: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 6.dp)
    ) {
        Text(
            text = speedText,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            color = color
        )
        Text(
            text = unitLabel,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = OverlayUnitColor
        )
    }
}

private val OverlayButtonSurface = Color(0xFF1F1F26)
private val OverlayUnitColor = Color(0xFFB0B5BF)
