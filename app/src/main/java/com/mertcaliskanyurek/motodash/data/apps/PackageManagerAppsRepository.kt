package com.mertcaliskanyurek.motodash.data.apps

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import com.mertcaliskanyurek.motodash.domain.model.InstalledApp
import com.mertcaliskanyurek.motodash.domain.repository.InstalledAppsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PackageManagerAppsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : InstalledAppsRepository {

    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    override val installedApps: Flow<List<InstalledApp>> = _installedApps.asStateFlow()

    override suspend fun refreshApps() {
        val apps = withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolved = pm.queryIntentActivities(launcherIntent, 0)
            resolved
                .mapNotNull { info ->
                    val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                    if (pkg == context.packageName) return@mapNotNull null
                    val label = info
                        .loadLabel(pm)
                        ?.toString()
                        .orEmpty()
                        .ifBlank { pkg }
                    InstalledApp(packageName = pkg, label = label)
                }.distinctBy { it.packageName }
                .sortedBy { it.label.lowercase() }
        }
        _installedApps.value = apps
    }

    override fun resolveDefaultNavigationPackage(): String? {
        val pm = context.packageManager
        PREFERRED_NAV_PACKAGES.forEach { pkg ->
            if (pm.getLaunchIntentForPackage(pkg) != null) return pkg
        }
        val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0"))
        return pm.resolveActivity(geoIntent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName
    }

    override fun resolveDefaultDialerPackage(): String? {
        val dialIntent = Intent(Intent.ACTION_DIAL)
        return context.packageManager
            .resolveActivity(dialIntent, PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo
            ?.packageName
    }

    private companion object {
        val PREFERRED_NAV_PACKAGES = listOf(
            "com.google.android.apps.maps",
            "com.waze",
            "net.osmand"
        )
    }
}
