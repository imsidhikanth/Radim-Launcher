package com.fluid.launcher.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring

object MotionTokens {
    fun <T> colorOsSpring() = spring<T>(dampingRatio = 0.78f, stiffness = 420f)
    fun <T> editModeSpring() = spring<T>(dampingRatio = 0.84f, stiffness = Spring.StiffnessMedium)
    fun <T> iconBounce() = spring<T>(dampingRatio = 0.72f, stiffness = Spring.StiffnessHigh)
}
