package com.stridecast.app.model

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import java.time.LocalDateTime

enum class DisplayMode {
    PRESENTATION,
    MIRROR
}

enum class WeatherCondition {
    CLEAR_DAY,
    CLEAR_NIGHT,
    PARTLY_CLOUDY,
    CLOUDY,
    FOG,
    RAIN,
    SNOW,
    STORM
}

data class HourlyForecastItem(
    val timeLabel: String,
    val temperatureC: Int,
    val condition: WeatherCondition
)

data class WeatherState(
    val cityName: String = "Bhopal, India",
    val temperatureC: Int? = null,
    val feelsLikeC: Int? = null,
    val conditionLabel: String = "Updating...",
    val condition: WeatherCondition = WeatherCondition.CLEAR_NIGHT,
    val hourly: List<HourlyForecastItem> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

data class TimerState(
    val targetMinutes: Int = 45,
    val isStopwatch: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val isRunning: Boolean = false
) {
    val targetSeconds: Long
        get() = targetMinutes * 60L

    val progress: Float
        get() = when {
            isStopwatch -> ((elapsedSeconds % 60L) / 60f)
            targetSeconds <= 0L -> 0f
            else -> (elapsedSeconds.toFloat() / targetSeconds.toFloat()).coerceIn(0f, 1f)
        }

    val percentComplete: Int
        get() = if (isStopwatch) 0 else (progress * 100f).toInt().coerceIn(0, 100)

    val isCompleted: Boolean
        get() = !isStopwatch && targetSeconds > 0L && elapsedSeconds >= targetSeconds
}

data class MediaUiState(
    val hasActiveSession: Boolean = false,
    val title: String = "",
    val artist: String = "",
    val sourceApp: String = "",
    val durationMs: Long = 0L,
    val positionMs: Long = 0L,
    val lastPositionMs: Long = 0L,
    val lastPositionUpdateElapsedMs: Long = 0L,
    val playbackSpeed: Float = 1f,
    val isPlaying: Boolean = false,
    val artBitmap: Bitmap? = null,
    val artUri: String? = null,
    val ambientColor: Color = Color(0xFF22E3D2)
)

data class DeviceStatus(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val isWifiConnected: Boolean = true
)

data class CastState(
    val externalDisplayName: String? = null,
    val isPresentingOnExternal: Boolean = false
)

data class HudSettings(
    val use24HourClock: Boolean = false,
    val rollingSecondsEnabled: Boolean = true,
    val defaultTargetMinutes: Int = 45,
    val defaultStopwatchMode: Boolean = false,
    val weatherCityOverride: String = "Bhopal, India",
    val useAutoLocation: Boolean = true,
    val displayMode: DisplayMode = DisplayMode.PRESENTATION,
    val pixelShiftEnabled: Boolean = true,
    val focusModeEnabled: Boolean = false,
    val overscanMarginDp: Int = 0,
    val dimmerPercent: Int = 0
)

data class HudUiState(
    val now: LocalDateTime = LocalDateTime.now(),
    val weather: WeatherState = WeatherState(),
    val timer: TimerState = TimerState(),
    val media: MediaUiState = MediaUiState(),
    val device: DeviceStatus = DeviceStatus(),
    val cast: CastState = CastState(),
    val settings: HudSettings = HudSettings(),
    val pixelShiftX: Int = 0,
    val pixelShiftY: Int = 0
)
