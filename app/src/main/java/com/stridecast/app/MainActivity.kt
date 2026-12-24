package com.stridecast.app

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.Display
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.stridecast.app.display.TreadmillPresentation
import com.stridecast.app.media.MediaListenerService
import com.stridecast.app.model.DisplayMode
import com.stridecast.app.ui.controller.PhoneControllerScreen
import com.stridecast.app.ui.hud.HudScreen
import com.stridecast.app.ui.theme.StrideCastTheme
import com.stridecast.app.viewmodel.HudViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: HudViewModel by viewModels()

    private lateinit var displayManager: DisplayManager
    private lateinit var connectivityManager: ConnectivityManager

    private var presentation: TreadmillPresentation? = null
    private var isMirrorFullscreen by mutableStateOf(false)
    private var hasNotificationAccess by mutableStateOf(false)
    private var hasCoarseLocation by mutableStateOf(false)
    private var isIgnoringBatteryOpt by mutableStateOf(false)

    private var lastBatteryPercent = 100
    private var lastIsCharging = false
    private var lastWifiConnected = true

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCoarseLocation = granted
        if (granted) {
            viewModel.refreshWeatherNow()
        }
    }

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = syncExternalDisplays(autoPresent = true)
        override fun onDisplayRemoved(displayId: Int) = syncExternalDisplays(autoPresent = false)
        override fun onDisplayChanged(displayId: Int) = syncExternalDisplays(autoPresent = false)
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent == null) return
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            if (level >= 0 && scale > 0) {
                lastBatteryPercent = ((level * 100f) / scale).toInt().coerceIn(0, 100)
            }
            lastIsCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            pushDeviceStatus()
        }
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) = refreshWifiState()
        override fun onLost(network: Network) = refreshWifiState()
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) = refreshWifiState()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        displayManager = getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        setContent {
            StrideCastTheme {
                val uiState by viewModel.uiState.collectAsState()

                if (isMirrorFullscreen) {
                    HudScreen(
                        state = uiState,
                        isMirrorModeOnPhone = true,
                        onExitMirrorMode = { updateMirrorFullscreen(false) },
                        onToggleTimer = viewModel::toggleTimer,
                        onResetTimer = viewModel::resetTimer,
                        onSelectPresetMinutes = viewModel::selectPresetMinutes,
                        onSelectStopwatch = viewModel::selectStopwatchMode,
                        onPlayPause = viewModel::playPauseMedia,
                        onSkipNext = viewModel::skipNextMedia,
                        onSkipPrevious = viewModel::skipPreviousMedia,
                        onSeekTo = viewModel::seekMediaTo,
                        onRefreshWeather = viewModel::refreshWeatherNow,
                        onToggleFocusMode = {
                            viewModel.setFocusModeEnabled(!uiState.settings.focusModeEnabled)
                        },
                        onLaunchMediaApp = ::launchMediaApp
                    )
                } else {
                    PhoneControllerScreen(
                        state = uiState,
                        hasNotificationAccess = hasNotificationAccess,
                        hasCoarseLocation = hasCoarseLocation,
                        isIgnoringBatteryOptimizations = isIgnoringBatteryOpt,
                        onOpenNotificationSettings = ::openNotificationListenerSettings,
                        onRequestLocationPermission = {
                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        },
                        onOpenBatterySettings = ::openBatteryOptimizationSettings,
                        onToggleExternalCast = ::toggleExternalPresentation,
                        onEnterMirrorMode = {
                            dismissPresentation()
                            viewModel.setDisplayMode(DisplayMode.MIRROR)
                            updateMirrorFullscreen(true)
                        },
                        onToggleTimer = viewModel::toggleTimer,
                        onResetTimer = viewModel::resetTimer,
                        onSelectPresetMinutes = viewModel::selectPresetMinutes,
                        onSelectStopwatch = viewModel::selectStopwatchMode,
                        onPlayPause = viewModel::playPauseMedia,
                        onSkipNext = viewModel::skipNextMedia,
                        onSkipPrevious = viewModel::skipPreviousMedia,
                        onSetUse24HourClock = viewModel::setUse24HourClock,
                        onSetRollingSeconds = viewModel::setRollingSecondsEnabled,
                        onSetDefaultTimer = viewModel::setDefaultTimerTarget,
                        onSetWeatherConfig = viewModel::setWeatherConfig,
                        onSetDisplayMode = { mode ->
                            viewModel.setDisplayMode(mode)
                            if (mode == DisplayMode.MIRROR) {
                                dismissPresentation()
                            } else {
                                syncExternalDisplays(autoPresent = true)
                            }
                        },
                        onSetPixelShift = viewModel::setPixelShiftEnabled,
                        onSetFocusMode = viewModel::setFocusModeEnabled,
                        onSetOverscanMargin = viewModel::setOverscanMarginDp,
                        onSetDimmerPercent = viewModel::setDimmerPercent
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        displayManager.registerDisplayListener(displayListener, null)
        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        runCatching { connectivityManager.registerDefaultNetworkCallback(networkCallback) }
        refreshWifiState()
        syncExternalDisplays(autoPresent = true)
    }

    override fun onResume() {
        super.onResume()
        refreshPermissionFlags()
        viewModel.refreshMediaSession()
        applyImmersiveMode(isMirrorFullscreen)
    }

    override fun onStop() {
        displayManager.unregisterDisplayListener(displayListener)
        runCatching { unregisterReceiver(batteryReceiver) }
        runCatching { connectivityManager.unregisterNetworkCallback(networkCallback) }
        dismissPresentation()
        super.onStop()
    }

    private fun refreshPermissionFlags() {
        hasNotificationAccess = MediaListenerService.isNotificationAccessEnabled(this)
        hasCoarseLocation = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
        isIgnoringBatteryOpt = pm?.isIgnoringBatteryOptimizations(packageName) == true
    }

    private fun refreshWifiState() {
        val activeNetwork = connectivityManager.activeNetwork
        val caps = connectivityManager.getNetworkCapabilities(activeNetwork)
        lastWifiConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        pushDeviceStatus()
    }

    private fun pushDeviceStatus() {
        viewModel.updateDeviceStatus(
            batteryPercent = lastBatteryPercent,
            isCharging = lastIsCharging,
            isWifiConnected = lastWifiConnected
        )
    }

    private fun findPresentationDisplay(): Display? {
        return displayManager
            .getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION)
            .firstOrNull { it.displayId != Display.DEFAULT_DISPLAY }
    }

    private fun syncExternalDisplays(autoPresent: Boolean) {
        val external = findPresentationDisplay()
        if (external == null) {
            dismissPresentation()
            viewModel.updateCastState(displayName = null, isPresenting = false)
            return
        }

        val currentDisplayId = presentation?.display?.displayId
        if (currentDisplayId != null && currentDisplayId != external.displayId) {
            dismissPresentation()
        }

        val preferPresentation = viewModel.uiState.value.settings.displayMode == DisplayMode.PRESENTATION
        if (autoPresent && preferPresentation && presentation == null && !isMirrorFullscreen) {
            showPresentationOn(external)
        } else {
            viewModel.updateCastState(
                displayName = external.name,
                isPresenting = presentation?.isShowing == true
            )
        }
    }

    private fun toggleExternalPresentation() {
        if (presentation?.isShowing == true) {
            dismissPresentation()
            val external = findPresentationDisplay()
            viewModel.updateCastState(displayName = external?.name, isPresenting = false)
        } else {
            val external = findPresentationDisplay() ?: return
            updateMirrorFullscreen(false)
            showPresentationOn(external)
        }
    }

    private fun showPresentationOn(display: Display) {
        dismissPresentation()
        runCatching {
            val newPresentation = TreadmillPresentation(this, display, viewModel)
            newPresentation.show()
            presentation = newPresentation
            viewModel.updateCastState(displayName = display.name, isPresenting = true)
        }.onFailure {
            viewModel.updateCastState(displayName = display.name, isPresenting = false)
        }
    }

    private fun dismissPresentation() {
        runCatching { presentation?.dismiss() }
        presentation = null
    }

    private fun updateMirrorFullscreen(enabled: Boolean) {
        isMirrorFullscreen = enabled
        applyImmersiveMode(enabled)
    }

    private fun applyImmersiveMode(immersive: Boolean) {
        WindowCompat.setDecorFitsSystemWindows(window, !immersive)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        if (immersive) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    private fun launchMediaApp(packageName: String) {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { startActivity(launchIntent) }
        }
    }

    private fun openNotificationListenerSettings() {
        startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
    }

    private fun openBatteryOptimizationSettings() {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        runCatching { startActivity(intent) }.onFailure {
            val fallback = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", packageName, null)
            )
            startActivity(fallback)
        }
    }
}
