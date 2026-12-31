package com.mertcaliskanyurek.motodash.core.launcher

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.net.Uri
import com.mertcaliskanyurek.motodash.domain.model.QuickActionType
import com.mertcaliskanyurek.motodash.domain.repository.InstalledAppsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppLaunchHelper @Inject constructor(
    @ApplicationContext private val context: Context,
    private val installedAppsRepository: InstalledAppsRepository
) {
    fun launchApp(packageName: String?, fallbackAction: QuickActionType): Boolean {
        val targetPackage = packageName ?: when (fallbackAction) {
            QuickActionType.NAVIGATION -> installedAppsRepository.resolveDefaultNavigationPackage()
            QuickActionType.PHONE -> installedAppsRepository.resolveDefaultDialerPackage()
            else -> null
        }

        if (targetPackage != null) {
            val launchIntent = context.packageManager
                .getLaunchIntentForPackage(targetPackage)
                ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (launchIntent != null && safeStart(launchIntent)) {
                return true
            }
        }

        val fallbackIntent = when (fallbackAction) {
            QuickActionType.NAVIGATION -> Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0"))
            QuickActionType.PHONE -> Intent(Intent.ACTION_DIAL)
            else -> null
        }?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        return fallbackIntent != null && safeStart(fallbackIntent)
    }

    fun hasAlternativeHomeApp(): Boolean = findAlternativeHomeActivity() != null

    fun launchAlternativeHomeApp(): Boolean {
        val target = findAlternativeHomeActivity() ?: return false
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            component = ComponentName(target.activityInfo.packageName, target.activityInfo.name)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return safeStart(intent)
    }

    private fun findAlternativeHomeActivity(): ResolveInfo? {
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val pm = context.packageManager
        val candidates = pm
            .queryIntentActivities(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            .ifEmpty { pm.queryIntentActivities(homeIntent, 0) }
        return candidates.firstOrNull { info ->
            val pkg = info.activityInfo?.packageName
            pkg != null && pkg != context.packageName && pkg != SYSTEM_RESOLVER_PACKAGE
        }
    }

    private fun safeStart(intent: Intent): Boolean = try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }

    private companion object {
        const val SYSTEM_RESOLVER_PACKAGE = "android"
    }
}
