package com.fluid.launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import android.graphics.drawable.Drawable
import java.util.Locale

class AppRepository(private val context: Context) {
    private val iconCache = mutableMapOf<String, Drawable>()

    fun loadInstalledApps(): List<AppInfo> {
        val packageManager = context.packageManager
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val activities = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(query, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(query, 0)
        }

        return activities
            .mapNotNull { resolveInfo ->
                val activity = resolveInfo.activityInfo ?: return@mapNotNull null
                val label = resolveInfo.loadLabel(packageManager)?.toString()
                    ?.takeIf(String::isNotBlank) ?: return@mapNotNull null
                AppInfo(
                    label = label,
                    packageName = activity.packageName,
                    sortKey = "$label ${activity.packageName}".lowercase(Locale.getDefault()),
                    icon = iconCache.getOrPut(activity.packageName) {
                        resolveInfo.loadIcon(packageManager)
                    }
                )
            }
            .distinctBy(AppInfo::packageName)
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
    }

    fun fuzzySearch(apps: List<AppInfo>, query: String): List<AppInfo> {
        val normalizedQuery = query.trim().lowercase(Locale.getDefault())
        if (normalizedQuery.isEmpty()) return apps
        return apps.filter {
            it.label.lowercase(Locale.getDefault()).contains(normalizedQuery) ||
                it.packageName.lowercase(Locale.getDefault()).contains(normalizedQuery)
        }
    }

    fun launchApp(app: AppInfo) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(app.packageName)
        if (launchIntent == null) {
            Log.w(TAG, "No launch intent found for ${app.packageName}")
            return
        }
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
    }

    fun clearIconCache() {
        iconCache.clear()
    }

    private companion object {
        const val TAG = "AppRepository"
    }
}
