package com.fluid.launcher.data

import android.graphics.drawable.Drawable

data class AppInfo(
    val label: String,
    val packageName: String,
    val sortKey: String,
    val icon: Drawable
)
