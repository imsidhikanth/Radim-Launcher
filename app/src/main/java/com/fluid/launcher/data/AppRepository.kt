package com.fluid.launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.Log
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.fluid.launcher.MainActivity
import java.util.Locale

class AppRepository(private val context: Context) {
    private val iconCache = mutableMapOf<String, Drawable>()
    private val bitmapIconCache = mutableMapOf<Pair<String, Int>, ImageBitmap>()

    fun loadInstalledApps(): List<AppInfo> {
        val packageManager = context.packageManager
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val activities = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(query, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(query, 0)
        }

        val installed = activities
            .mapNotNull { resolveInfo ->
                val activity = resolveInfo.activityInfo ?: return@mapNotNull null
                val label = resolveInfo.loadLabel(packageManager)?.toString()
                    ?.takeIf(String::isNotBlank) ?: return@mapNotNull null
                AppInfo(
                    label = label,
                    packageName = activity.packageName,
                    activityName = activity.name,
                    sortKey = "$label ${activity.packageName}".lowercase(Locale.getDefault()),
                    icon = iconCache.getOrPut(activity.packageName) {
                        resolveInfo.loadIcon(packageManager)
                    }
                )
            }
            .distinctBy(AppInfo::packageName)
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
        val settingsShortcut = AppInfo(
            label = "Radim Settings",
            packageName = AppInfo.RADIM_SETTINGS_PKG,
            activityName = "Settings",
            sortKey = "radim settings",
            icon = context.getDrawable(com.fluid.launcher.R.drawable.ic_launcher)
                ?: error("Radim launcher icon resource is unavailable"),
            isVirtualSettings = true
        )
        return listOf(settingsShortcut) + installed
    }

    fun fuzzySearch(apps: List<AppInfo>, query: String): List<AppInfo> {
        val normalizedQuery = query.trim().lowercase(Locale.getDefault())
        if (normalizedQuery.isEmpty()) return apps
        return apps.filter {
            it.label.lowercase(Locale.getDefault()).contains(normalizedQuery) ||
                it.packageName.lowercase(Locale.getDefault()).contains(normalizedQuery)
        }
    }

    fun getAppIcon(packageName: String, sizePx: Int): ImageBitmap? {
        require(sizePx > 0) { "Icon size must be positive" }
        val key = packageName to sizePx
        bitmapIconCache[key]?.let { return it }

        return try {
            val drawable = if (packageName == AppInfo.RADIM_SETTINGS_PKG) {
                context.getDrawable(com.fluid.launcher.R.drawable.ic_launcher)
                    ?: return null
            } else {
                context.packageManager.getApplicationIcon(packageName)
            }
            val bitmap = drawable
                .toBitmap(width = sizePx, height = sizePx)
                .asImageBitmap()
            bitmapIconCache[key] = bitmap
            bitmap
        } catch (exception: PackageManager.NameNotFoundException) {
            Log.w(TAG, "Cannot load icon for missing package $packageName", exception)
            null
        }
    }

    fun launchApp(app: AppInfo) {
        if (app.isVirtualSettings) {
            context.startActivity(
                Intent(context, MainActivity::class.java)
                    .putExtra(MainActivity.EXTRA_OPEN_SETTINGS, true)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            )
            return
        }
        val launchIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            setClassName(app.packageName, app.activityName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        }
        context.startActivity(launchIntent)
    }

    fun clearIconCache() {
        iconCache.clear()
        bitmapIconCache.clear()
    }

    private companion object {
        const val TAG = "AppRepository"
    }
}
