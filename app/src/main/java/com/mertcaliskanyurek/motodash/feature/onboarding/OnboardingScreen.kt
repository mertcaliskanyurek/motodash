package com.mertcaliskanyurek.motodash.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mertcaliskanyurek.motodash.core.designsystem.MotoGloveButton
import com.mertcaliskanyurek.motodash.core.designsystem.MotoPanelCard
import com.mertcaliskanyurek.motodash.core.designsystem.MotoTheme

@Composable
fun OnboardingScreen(
    state: OnboardingUiState,
    onIntent: (OnboardingIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MotoTheme.colors
    val permissions = state.permissions

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "MOTODASH SETUP",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.accent
                )
                Text(
                    text = "Grant permissions for GPS speed, media control, and floating ride bar.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceSecondary
                )
            }
            MotoGloveButton(
                label = "CONTINUE TO DASHBOARD",
                onClick = { onIntent(OnboardingIntent.CompleteOnboarding) }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PermissionCard(
                    title = "1. Location (GPS)",
                    description = "Speedometer, compass heading, and altitude.",
                    icon = Icons.Rounded.LocationOn,
                    granted = permissions.hasLocationPermission,
                    actionLabel = "ALLOW LOCATION",
                    onAction = { onIntent(OnboardingIntent.RequestLocation) },
                    modifier = Modifier.weight(1f)
                )
                PermissionCard(
                    title = "2. Notification Access",
                    description = "Universal media control for Spotify, YT Music & more.",
                    icon = Icons.Rounded.MusicNote,
                    granted = permissions.hasNotificationAccess,
                    actionLabel = "ENABLE ACCESS",
                    onAction = { onIntent(OnboardingIntent.RequestNotificationAccess) },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PermissionCard(
                    title = "3. Display Over Apps",
                    description = "Optional floating bar over Google Maps / Waze.",
                    icon = Icons.Rounded.Layers,
                    granted = permissions.hasOverlayPermission,
                    actionLabel = "ALLOW OVERLAY",
                    onAction = { onIntent(OnboardingIntent.RequestOverlay) },
                    modifier = Modifier.weight(1f)
                )
                PermissionCard(
                    title = "4. Default Home App",
                    description = "Optional: make MotoDash your motorcycle launcher.",
                    icon = Icons.Rounded.Home,
                    granted = permissions.isDefaultHomeApp,
                    actionLabel = "SET AS HOME",
                    onAction = { onIntent(OnboardingIntent.RequestDefaultHome) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PermissionCard(
    title: String,
    description: String,
    icon: ImageVector,
    granted: Boolean,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MotoTheme.colors
    MotoPanelCard(
        modifier = modifier.fillMaxSize(),
        borderColor = if (granted) colors.safe else colors.border,
        borderWidth = if (granted) 2.dp else 1.5.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (granted) colors.safe else colors.accent,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onBackground
                    )
                }
                if (granted) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.safe
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "GRANTED",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.Black
                            )
                        }
                    }
                }
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            MotoGloveButton(
                label = if (granted) "GRANTED" else actionLabel,
                onClick = onAction,
                enabled = !granted,
                containerColor = colors.surfaceElevated,
                contentColor = colors.onBackground,
                borderColor = colors.accent,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
