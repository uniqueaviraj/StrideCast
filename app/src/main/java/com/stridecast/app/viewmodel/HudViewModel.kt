package com.stridecast.app.viewmodel

import android.app.Application
import android.graphics.drawable.BitmapDrawable
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.stridecast.app.data.SettingsStore
import com.stridecast.app.data.WeatherRepository
import com.stridecast.app.media.MediaListenerService
import com.stridecast.app.model.CastState
import com.stridecast.app.model.DeviceStatus
import com.stridecast.app.model.DisplayMode
import com.stridecast.app.model.HudUiState
import com.stridecast.app.model.TimerState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class HudViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsStore = SettingsStore(application)
    private val weatherRepository = WeatherRepository(application)
    private val imageLoader = ImageLoader(application)

    private val initialSettings = settingsStore.settings.value
    private val _uiState = MutableStateFlow(
        HudUiState(
            settings = initialSettings,
            timer = TimerState(
                targetMinutes = initialSettings.defaultTargetMinutes,
                isStopwatch = initialSettings.defaultStopwatchMode
            )
        )
    )
    val uiState: StateFlow<HudUiState> = _uiState.asStateFlow()

    private var timerStartedAtElapsedMs: Long = 0L
    private var accumulatedElapsedSeconds: Long = 0L
    private var lastPaletteUri: String? = null

    init {
        startClockTicker()
        startWorkoutTimerTicker()
        startPixelShiftLoop()
        observeSettings()
        observeMediaSession()
        startWeatherRefreshLoop()
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (isActive) {
                val now = LocalDateTime.now()
                if (now.second != _uiState.value.now.second ||
                    now.minute != _uiState.value.now.minute
                ) {
                    _uiState.update { it.copy(now = now) }
                }
                delay(250L)
            }
        }
    }

    private fun startWorkoutTimerTicker() {
        viewModelScope.launch {
            while (isActive) {
                val currentTimer = _uiState.value.timer
                if (currentTimer.isRunning) {
                    val deltaSec = ((SystemClock.elapsedRealtime() - timerStartedAtElapsedMs) / 1000L)
                        .coerceAtLeast(0L)
                    val totalSec = accumulatedElapsedSeconds + deltaSec
                    val reachedGoal = !currentTimer.isStopwatch &&
                        currentTimer.targetSeconds > 0L &&
                        totalSec >= currentTimer.targetSeconds

                    if (reachedGoal) {
                        accumulatedElapsedSeconds = currentTimer.targetSeconds
                        _uiState.update {
                            it.copy(
                                timer = it.timer.copy(
                                    elapsedSeconds = currentTimer.targetSeconds,
                                    isRunning = false
                                )
                            )
                        }
                    } else if (totalSec != currentTimer.elapsedSeconds) {
                        _uiState.update {
                            it.copy(timer = it.timer.copy(elapsedSeconds = totalSec))
                        }
                    }
                }
                delay(200L)
            }
        }
    }

    private fun startPixelShiftLoop() {
        val offsets = listOf(0 to 0, 4 to -3, 4 to 3, -4 to 3, -4 to -3)
        viewModelScope.launch {
            var index = 0
            while (isActive) {
                delay(60_000L)
                if (_uiState.value.settings.pixelShiftEnabled) {
                    index = (index + 1) % offsets.size
                    val (dx, dy) = offsets[index]
                    _uiState.update { it.copy(pixelShiftX = dx, pixelShiftY = dy) }
                } else if (_uiState.value.pixelShiftX != 0 || _uiState.value.pixelShiftY != 0) {
                    _uiState.update { it.copy(pixelShiftX = 0, pixelShiftY = 0) }
                }
            }
        }
    }

    private fun observeSettings() {
        viewModelScope.launch {
            settingsStore.settings.collectLatest { settings ->
                _uiState.update { state ->
                    state.copy(
                        settings = settings,
                        pixelShiftX = if (settings.pixelShiftEnabled) state.pixelShiftX else 0,
                        pixelShiftY = if (settings.pixelShiftEnabled) state.pixelShiftY else 0
                    )
                }
            }
        }
    }

    private fun observeMediaSession() {
        viewModelScope.launch {
            MediaListenerService.mediaState.collectLatest { media ->
                _uiState.update { it.copy(media = media) }
                if (media.artBitmap == null && !media.artUri.isNullOrBlank() && media.artUri != lastPaletteUri) {
                    lastPaletteUri = media.artUri
                    extractPaletteFromUri(media.artUri)
                }
            }
        }

        viewModelScope.launch {
            while (isActive) {
                val media = _uiState.value.media
                if (media.hasActiveSession && media.isPlaying && media.durationMs > 0L) {
                    val delta = (SystemClock.elapsedRealtime() - media.lastPositionUpdateElapsedMs)
                        .coerceAtLeast(0L)
                    val interpolated = (media.lastPositionMs + (delta * media.playbackSpeed).toLong())
                        .coerceIn(0L, media.durationMs)
                    if (interpolated != media.positionMs) {
                        _uiState.update { it.copy(media = it.media.copy(positionMs = interpolated)) }
                    }
                }
                delay(500L)
            }
        }
    }

    private fun extractPaletteFromUri(uri: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val request = ImageRequest.Builder(getApplication())
                .data(uri)
                .allowHardware(false)
                .size(128)
                .build()
            val result = runCatching { imageLoader.execute(request) }.getOrNull()
            val bitmap = (result as? SuccessResult)?.drawable
                ?.let { it as? BitmapDrawable }
                ?.bitmap
            if (bitmap != null) {
                val color = MediaListenerService.extractAccentColor(bitmap)
                MediaListenerService.updateAmbientColor(color)
            }
        }
    }

    private fun startWeatherRefreshLoop() {
        viewModelScope.launch {
            while (isActive) {
                refreshWeatherNow()
                delay(WEATHER_REFRESH_INTERVAL_MS)
            }
        }
    }

    fun refreshWeatherNow() {
        viewModelScope.launch {
            val settings = _uiState.value.settings
            val result = weatherRepository.fetchWeather(
                useAutoLocation = settings.useAutoLocation,
                manualCity = settings.weatherCityOverride
            )
            _uiState.update { it.copy(weather = result) }
        }
    }

    fun toggleTimer() {
        val current = _uiState.value.timer
        if (current.isRunning) {
            val delta = ((SystemClock.elapsedRealtime() - timerStartedAtElapsedMs) / 1000L)
                .coerceAtLeast(0L)
            accumulatedElapsedSeconds += delta
            _uiState.update {
                it.copy(
                    timer = it.timer.copy(
                        elapsedSeconds = accumulatedElapsedSeconds,
                        isRunning = false
                    )
                )
            }
        } else {
            if (current.isCompleted) {
                accumulatedElapsedSeconds = 0L
            }
            timerStartedAtElapsedMs = SystemClock.elapsedRealtime()
            _uiState.update {
                it.copy(
                    timer = it.timer.copy(
                        elapsedSeconds = accumulatedElapsedSeconds,
                        isRunning = true
                    )
                )
            }
        }
    }

    fun resetTimer() {
        accumulatedElapsedSeconds = 0L
        timerStartedAtElapsedMs = SystemClock.elapsedRealtime()
        _uiState.update {
            it.copy(timer = it.timer.copy(elapsedSeconds = 0L, isRunning = false))
        }
    }

    fun selectPresetMinutes(minutes: Int) {
        val safeMinutes = minutes.coerceIn(1, 240)
        accumulatedElapsedSeconds = 0L
        timerStartedAtElapsedMs = SystemClock.elapsedRealtime()
        _uiState.update {
            it.copy(
                timer = TimerState(
                    targetMinutes = safeMinutes,
                    isStopwatch = false,
                    elapsedSeconds = 0L,
                    isRunning = false
                )
            )
        }
    }

    fun selectStopwatchMode() {
        accumulatedElapsedSeconds = 0L
        timerStartedAtElapsedMs = SystemClock.elapsedRealtime()
        _uiState.update {
            it.copy(
                timer = TimerState(
                    targetMinutes = it.timer.targetMinutes,
                    isStopwatch = true,
                    elapsedSeconds = 0L,
                    isRunning = false
                )
            )
        }
    }

    fun updateDeviceStatus(batteryPercent: Int, isCharging: Boolean, isWifiConnected: Boolean) {
        _uiState.update {
            it.copy(
                device = DeviceStatus(
                    batteryPercent = batteryPercent.coerceIn(0, 100),
                    isCharging = isCharging,
                    isWifiConnected = isWifiConnected
                )
            )
        }
    }

    fun updateCastState(displayName: String?, isPresenting: Boolean) {
        _uiState.update {
            it.copy(
                cast = CastState(
                    externalDisplayName = displayName,
                    isPresentingOnExternal = isPresenting
                )
            )
        }
    }

    fun setUse24HourClock(enabled: Boolean) {
        settingsStore.update { it.copy(use24HourClock = enabled) }
    }

    fun setRollingSecondsEnabled(enabled: Boolean) {
        settingsStore.update { it.copy(rollingSecondsEnabled = enabled) }
    }

    fun setDefaultTimerTarget(minutes: Int, stopwatch: Boolean) {
        val safeMinutes = minutes.coerceIn(1, 240)
        settingsStore.update {
            it.copy(defaultTargetMinutes = safeMinutes, defaultStopwatchMode = stopwatch)
        }
        if (stopwatch) {
            selectStopwatchMode()
        } else {
            selectPresetMinutes(safeMinutes)
        }
    }

    fun setWeatherConfig(city: String, useAutoLocation: Boolean) {
        val cleaned = city.trim().ifBlank { "Bhopal, India" }
        settingsStore.update {
            it.copy(weatherCityOverride = cleaned, useAutoLocation = useAutoLocation)
        }
        refreshWeatherNow()
    }

    fun setDisplayMode(mode: DisplayMode) {
        settingsStore.update { it.copy(displayMode = mode) }
    }

    fun setPixelShiftEnabled(enabled: Boolean) {
        settingsStore.update { it.copy(pixelShiftEnabled = enabled) }
    }

    fun setFocusModeEnabled(enabled: Boolean) {
        settingsStore.update { it.copy(focusModeEnabled = enabled) }
    }

    fun setOverscanMarginDp(marginDp: Int) {
        settingsStore.update { it.copy(overscanMarginDp = marginDp.coerceIn(0, 48)) }
    }

    fun setDimmerPercent(percent: Int) {
        settingsStore.update { it.copy(dimmerPercent = percent.coerceIn(0, 70)) }
    }

    fun playPauseMedia() = MediaListenerService.playPause()
    fun seekMediaTo(positionMs: Long) = MediaListenerService.seekTo(positionMs)
    fun skipNextMedia() = MediaListenerService.skipNext()
    fun skipPreviousMedia() = MediaListenerService.skipPrevious()
    fun refreshMediaSession() = MediaListenerService.requestRefresh()

    private companion object {
        const val WEATHER_REFRESH_INTERVAL_MS = 20L * 60L * 1000L
    }
}
