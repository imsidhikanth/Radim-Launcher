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
    val showDrawerLabels: Boolean = true,
    val monochromeIcons: Boolean = false,
    val iconSizeDp: Int = 56,
    val iconCornerRadiusDp: Int = 16,
    val gridColumns: Int = 4,
    val gridRows: Int = 5
)

class LauncherPreferences(private val context: Context) {
    val settingsFlow: Flow<LauncherSettings> = context.dataStore.data.map { preferences ->
        LauncherSettings(
            showHomeLabels = preferences[SHOW_LABELS] ?: true,
            showDrawerLabels = preferences[SHOW_DRAWER_LABELS] ?: true,
            monochromeIcons = preferences[MONOCHROME_ICONS] ?: false,
            iconSizeDp = (preferences[ICON_SIZE] ?: 56).coerceIn(40, 76),
            iconCornerRadiusDp = normalizeCornerRadius(preferences[ICON_CORNER_RADIUS] ?: 16),
            gridColumns = (preferences[GRID_COLUMNS] ?: 4).coerceIn(4, 5),
            gridRows = (preferences[GRID_ROWS] ?: 5).coerceIn(5, 6)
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

    suspend fun toggleDrawerLabels(enabled: Boolean) {
        context.dataStore.edit { it[SHOW_DRAWER_LABELS] = enabled }
    }

    suspend fun setIconSize(sizeDp: Int) {
        context.dataStore.edit { it[ICON_SIZE] = sizeDp.coerceIn(40, 76) }
    }

    suspend fun updateIconSize(sizeDp: Int) = setIconSize(sizeDp)

    suspend fun setIconCornerRadius(radiusDp: Int) {
        context.dataStore.edit { it[ICON_CORNER_RADIUS] = normalizeCornerRadius(radiusDp) }
    }

    suspend fun setGridColumns(columns: Int) {
        context.dataStore.edit { it[GRID_COLUMNS] = columns.coerceIn(4, 5) }
    }

    suspend fun setGridRows(rows: Int) {
        context.dataStore.edit { it[GRID_ROWS] = rows.coerceIn(5, 6) }
    }

    private fun normalizeCornerRadius(radiusDp: Int): Int =
        when (radiusDp) {
            0 -> 0
            999 -> 999
            else -> 16
        }

    private companion object {
        val SHOW_LABELS = booleanPreferencesKey("show_home_labels")
        val SHOW_DRAWER_LABELS = booleanPreferencesKey("show_drawer_labels")
        val MONOCHROME_ICONS = booleanPreferencesKey("monochrome_icons")
        val ICON_SIZE = intPreferencesKey("icon_size_dp")
        val ICON_CORNER_RADIUS = intPreferencesKey("icon_corner_radius_dp")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val GRID_ROWS = intPreferencesKey("grid_rows")
    }
}
