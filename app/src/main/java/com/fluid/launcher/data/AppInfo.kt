package com.fluid.launcher.data

import android.graphics.drawable.Drawable

data class AppInfo(
    val label: String,
    val packageName: String,
    val activityName: String,
    val sortKey: String,
    val icon: Drawable,
    val category: String = "Other",
    val isVirtualSettings: Boolean = false
) {
    companion object {
        const val RADIM_SETTINGS_PKG = "com.radim.launcher.internal.settings"
    }
}
