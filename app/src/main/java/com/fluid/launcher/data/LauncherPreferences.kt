package com.fluid.launcher.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "launcher_settings")

data class LauncherSettings(
    val showHomeLabels: Boolean = true,
    val monochromeIcons: Boolean = false,
    val iconSizeDp: Int = 56,
    val iconCornerRadiusDp: Int = 16,
    val weatherWidgetId: Int = -1,
    val musicWidgetId: Int = -1
)

class LauncherPreferences(private val context: Context) {
    val settingsFlow: Flow<LauncherSettings> = context.dataStore.data.map { preferences ->
        LauncherSettings(
            showHomeLabels = preferences[SHOW_LABELS] ?: true,
            monochromeIcons = preferences[MONOCHROME_ICONS] ?: false,
            iconSizeDp = (preferences[ICON_SIZE] ?: 56).coerceIn(40, 76),
            iconCornerRadiusDp = normalizeCornerRadius(preferences[ICON_CORNER_RADIUS] ?: 16),
            weatherWidgetId = preferences[WEATHER_WIDGET_ID] ?: -1,
            musicWidgetId = preferences[MUSIC_WIDGET_ID] ?: -1
        )
    }

    suspend fun setShowHomeLabels(enabled: Boolean) {
        context.dataStore.edit { it[SHOW_LABELS] = enabled }
    }

    suspend fun toggleHomeLabels(enabled: Boolean) = setShowHomeLabels(enabled)

    suspend fun setMonochromeIcons(enabled: Boolean) {
        context.dataStore.edit { it[MONOCHROME_ICONS] = enabled }
    }

    suspend fun toggleMonochrome(enabled: Boolean) = setMonochromeIcons(enabled)

    suspend fun setIconSize(sizeDp: Int) {
        context.dataStore.edit { it[ICON_SIZE] = sizeDp.coerceIn(40, 76) }
    }

    suspend fun updateIconSize(sizeDp: Int) = setIconSize(sizeDp)

    suspend fun setIconCornerRadius(radiusDp: Int) {
        context.dataStore.edit { it[ICON_CORNER_RADIUS] = normalizeCornerRadius(radiusDp) }
    }

    suspend fun setWidgetId(slot: WidgetSlot, widgetId: Int) {
        context.dataStore.edit {
            it[if (slot == WidgetSlot.WEATHER) WEATHER_WIDGET_ID else MUSIC_WIDGET_ID] = widgetId
        }
    }

    private fun normalizeCornerRadius(radiusDp: Int): Int =
        when (radiusDp) {
            0 -> 0
            999 -> 999
            else -> 16
        }

    private companion object {
        val SHOW_LABELS = booleanPreferencesKey("show_home_labels")
        val MONOCHROME_ICONS = booleanPreferencesKey("monochrome_icons")
        val ICON_SIZE = intPreferencesKey("icon_size_dp")
        val ICON_CORNER_RADIUS = intPreferencesKey("icon_corner_radius_dp")
        val WEATHER_WIDGET_ID = intPreferencesKey("weather_widget_id")
        val MUSIC_WIDGET_ID = intPreferencesKey("music_widget_id")
    }
}
