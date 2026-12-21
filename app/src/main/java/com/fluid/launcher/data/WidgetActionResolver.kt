package com.fluid.launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.AlarmClock
import android.provider.MediaStore
import android.util.Log

data class ResolvedAppTarget(
    val packageName: String,
    val activityName: String,
    val label: String
)

enum class NothingWidgetAction(
    val id: String,
    val title: String,
    val missingMessage: String,
    val candidateIntents: List<Intent>
) {
    RECORDER(
        "recorder",
        "Recorder",
        "No voice recorder app is installed on this device.",
        listOf(
            Intent("android.intent.action.INSERT").setType("vnd.android.cursor.dir/audio"),
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC)
        )
    ),
    WEATHER(
        "weather",
        "Weather",
        "No weather app was found.",
        listOf(Intent("android.intent.action.WEATHER"))
    ),
    CLOCK(
        "clock",
        "Clock / Alarms",
        "No clock app is installed.",
        listOf(Intent(AlarmClock.ACTION_SHOW_ALARMS))
    ),
    STEPS(
        "steps",
        "Fitness / Steps",
        "No step counter or health app is installed.",
        listOf(Intent(Intent.ACTION_MAIN).addCategory("android.intent.category.APP_FITNESS"))
    ),
    CAMERA(
        "camera",
        "Camera",
        "No camera app is available.",
        listOf(Intent(MediaStore.ACTION_IMAGE_CAPTURE))
    )
}

class WidgetActionResolver(private val context: Context) {
    private val packageManager = context.packageManager

    fun findMatchingApps(action: NothingWidgetAction): List<ResolvedAppTarget> {
        val results = linkedMapOf<String, ResolvedAppTarget>()

        action.candidateIntents.forEach { template ->
            val intent = Intent(template)
            val activities = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                packageManager.queryIntentActivities(intent, 0)
            }
            activities.forEach { info ->
                val activity = info.activityInfo ?: return@forEach
                if (activity.packageName == context.packageName) return@forEach
                val target = ResolvedAppTarget(
                    packageName = activity.packageName,
                    activityName = activity.name,
                    label = info.loadLabel(packageManager).toString()
                )
                results["${target.packageName}/${target.activityName}"] = target
            }
        }

        if (results.isEmpty()) {
            val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val activities = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.queryIntentActivities(
                    launcherIntent,
                    PackageManager.ResolveInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                packageManager.queryIntentActivities(launcherIntent, 0)
            }
            val keywords = when (action) {
                NothingWidgetAction.RECORDER -> listOf("record", "voice", "audio", "dictaphone")
                NothingWidgetAction.WEATHER -> listOf("weather", "forecast", "accuweather")
                NothingWidgetAction.CLOCK -> listOf("clock", "alarm", "timer")
                NothingWidgetAction.STEPS -> listOf("fit", "health", "step", "pedometer", "fitness")
                NothingWidgetAction.CAMERA -> listOf("camera")
            }
            activities.forEach { info ->
                val activity = info.activityInfo ?: return@forEach
                if (activity.packageName == context.packageName) return@forEach
                val label = info.loadLabel(packageManager).toString()
                val searchable = "${label.lowercase()} ${activity.packageName.lowercase()}"
                if (keywords.any(searchable::contains)) {
                    val target = ResolvedAppTarget(activity.packageName, activity.name, label)
                    results["${target.packageName}/${target.activityName}"] = target
                }
            }
        }

        return results.values.sortedBy { it.label.lowercase() }
    }

    fun launchTarget(target: ResolvedAppTarget): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            setClassName(target.packageName, target.activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (exception: android.content.ActivityNotFoundException) {
            Log.w(TAG, "Activity ${target.activityName} is unavailable", exception)
            false
        } catch (exception: SecurityException) {
            Log.w(TAG, "Permission denied launching ${target.activityName}", exception)
            false
        }
    }

    private companion object {
        const val TAG = "WidgetActionResolver"
    }
}
