package com.fluid.launcher.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class GestureAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onServiceConnected() {
        super.onServiceConnected()
        service = this
    }

    override fun onDestroy() {
        if (service === this) service = null
        super.onDestroy()
    }

    companion object {
        @Volatile
        private var service: GestureAccessibilityService? = null

        fun performLockScreen(): Boolean =
            service?.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN) == true

        fun performExpandNotifications(): Boolean =
            service?.performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS) == true
    }
}
