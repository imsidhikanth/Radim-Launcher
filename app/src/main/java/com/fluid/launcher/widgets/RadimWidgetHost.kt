package com.fluid.launcher.widgets

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.os.Bundle

class RadimWidgetHost(
    context: Context,
    hostId: Int = HOST_ID
) : AppWidgetHost(context.applicationContext, hostId) {

    override fun onCreateView(
        context: Context,
        appWidgetId: Int,
        appWidgetInfo: AppWidgetProviderInfo
    ): AppWidgetHostView = RadimWidgetHostView(context)

    fun allocateId(): Int = allocateAppWidgetId()

    fun safeDeleteId(id: Int) {
        deleteAppWidgetId(id)
    }

    fun updateSize(view: AppWidgetHostView, widthDp: Int, heightDp: Int) {
        require(widthDp > 0 && heightDp > 0) { "Widget dimensions must be positive" }
        val options = Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, widthDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, heightDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, widthDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, heightDp)
        }
        view.updateAppWidgetSize(options, widthDp, heightDp, widthDp, heightDp)
    }

    companion object {
        const val HOST_ID = 0x52414449
    }
}

class RadimWidgetHostView(context: Context) : AppWidgetHostView(context)
