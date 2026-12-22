package com.stridecast.app.data

import android.content.Context
import com.stridecast.app.model.DisplayMode
import com.stridecast.app.model.HudSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences("stridecast_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<HudSettings> = _settings.asStateFlow()

    private fun load(): HudSettings {
        val modeName = prefs.getString(KEY_DISPLAY_MODE, DisplayMode.PRESENTATION.name)
        val displayMode = runCatching { DisplayMode.valueOf(modeName ?: "") }
            .getOrDefault(DisplayMode.PRESENTATION)
        return HudSettings(
            use24HourClock = prefs.getBoolean(KEY_USE_24H, false),
            rollingSecondsEnabled = prefs.getBoolean(KEY_ROLLING_SECONDS, true),
            defaultTargetMinutes = prefs.getInt(KEY_DEFAULT_TARGET_MIN, 45).coerceIn(1, 240),
            defaultStopwatchMode = prefs.getBoolean(KEY_DEFAULT_STOPWATCH, false),
            weatherCityOverride = prefs.getString(KEY_WEATHER_CITY, "Bhopal, India")
                ?.takeIf { it.isNotBlank() } ?: "Bhopal, India",
            useAutoLocation = prefs.getBoolean(KEY_USE_AUTO_LOCATION, true),
            displayMode = displayMode,
            pixelShiftEnabled = prefs.getBoolean(KEY_PIXEL_SHIFT, true)
        )
    }

    fun update(transform: (HudSettings) -> HudSettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        prefs.edit()
            .putBoolean(KEY_USE_24H, updated.use24HourClock)
            .putBoolean(KEY_ROLLING_SECONDS, updated.rollingSecondsEnabled)
            .putInt(KEY_DEFAULT_TARGET_MIN, updated.defaultTargetMinutes)
            .putBoolean(KEY_DEFAULT_STOPWATCH, updated.defaultStopwatchMode)
            .putString(KEY_WEATHER_CITY, updated.weatherCityOverride)
            .putBoolean(KEY_USE_AUTO_LOCATION, updated.useAutoLocation)
            .putString(KEY_DISPLAY_MODE, updated.displayMode.name)
            .putBoolean(KEY_PIXEL_SHIFT, updated.pixelShiftEnabled)
            .apply()
    }

    private companion object {
        const val KEY_USE_24H = "use_24h"
        const val KEY_ROLLING_SECONDS = "rolling_seconds"
        const val KEY_DEFAULT_TARGET_MIN = "default_target_min"
        const val KEY_DEFAULT_STOPWATCH = "default_stopwatch"
        const val KEY_WEATHER_CITY = "weather_city"
        const val KEY_USE_AUTO_LOCATION = "use_auto_location"
        const val KEY_DISPLAY_MODE = "display_mode"
        const val KEY_PIXEL_SHIFT = "pixel_shift"
    }
}
