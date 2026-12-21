package com.fluid.launcher.data

enum class WidgetSlot(val title: String, val keywords: List<String>) {
    WEATHER("Weather", listOf("weather", "forecast", "temperature")),
    MUSIC("Music", listOf("music", "media", "player", "audio", "spotify"))
}
