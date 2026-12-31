package com.mertcaliskanyurek.motodash.feature.drawer

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mertcaliskanyurek.motodash.core.designsystem.MinGloveTouchTarget
import com.mertcaliskanyurek.motodash.core.designsystem.MotoIconButton
import com.mertcaliskanyurek.motodash.core.designsystem.MotoPanelCard
import com.mertcaliskanyurek.motodash.core.designsystem.MotoTheme
import com.mertcaliskanyurek.motodash.domain.model.InstalledApp

@Composable
fun AppDrawerScreen(
    state: AppDrawerUiState,
    iconLoader: (String) -> ImageBitmap?,
    onIntent: (AppDrawerIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MotoTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(MinGloveTouchTarget),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MotoIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back to Dashboard",
                onClick = { onIntent(AppDrawerIntent.NavigateBack) }
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "ALL APPS",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onBackground
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "${state.apps.size}",
                style = MaterialTheme.typography.titleLarge,
                color = colors.accent
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        when {
            state.isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = colors.accent)
            }
            state.apps.isEmpty() -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No launchable apps found",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurfaceSecondary
                )
            }
            else -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 152.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.apps, key = { it.packageName }) { app ->
                    AppDrawerItem(
                        app = app,
                        iconLoader = iconLoader,
                        onClick = { onIntent(AppDrawerIntent.LaunchApp(app)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppDrawerItem(
    app: InstalledApp,
    iconLoader: (String) -> ImageBitmap?,
    onClick: () -> Unit
) {
    val colors = MotoTheme.colors
    val icon = remember(app.packageName) { iconLoader(app.packageName) }

    MotoPanelCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(128.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (icon != null) {
                Image(
                    bitmap = icon,
                    contentDescription = app.label,
                    modifier = Modifier.size(56.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = app.label,
                    tint = colors.accent,
                    modifier = Modifier.size(52.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
