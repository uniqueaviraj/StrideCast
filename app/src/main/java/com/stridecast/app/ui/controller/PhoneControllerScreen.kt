package com.stridecast.app.ui.controller

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stridecast.app.model.DisplayMode
import com.stridecast.app.model.HudUiState
import com.stridecast.app.ui.theme.AccentCyan
import com.stridecast.app.ui.theme.AccentSky
import com.stridecast.app.ui.theme.GlassBorder
import com.stridecast.app.ui.theme.TextPrimary
import com.stridecast.app.ui.theme.TextSecondary
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneControllerScreen(
    state: HudUiState,
    hasNotificationAccess: Boolean,
    hasCoarseLocation: Boolean,
    isIgnoringBatteryOptimizations: Boolean,
    onOpenNotificationSettings: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onToggleExternalCast: () -> Unit,
    onEnterMirrorMode: () -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSelectPresetMinutes: (Int) -> Unit,
    onSelectStopwatch: () -> Unit,
    onPlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSetUse24HourClock: (Boolean) -> Unit,
    onSetRollingSeconds: (Boolean) -> Unit,
    onSetDefaultTimer: (Int, Boolean) -> Unit,
    onSetWeatherConfig: (String, Boolean) -> Unit,
    onSetDisplayMode: (DisplayMode) -> Unit,
    onSetPixelShift: (Boolean) -> Unit,
    onSetFocusMode: (Boolean) -> Unit = {},
    onSetOverscanMargin: (Int) -> Unit = {},
    onSetDimmerPercent: (Int) -> Unit = {}
) {
    var showSettingsSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF05070C))
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "STRIDECAST CONTROLLER",
                    color = AccentCyan,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
                Text(
                    text = when {
                        state.cast.isPresentingOnExternal ->
                            "Casting HUD to ${state.cast.externalDisplayName ?: "External Display"}"
                        state.cast.externalDisplayName != null ->
                            "Display detected: ${state.cast.externalDisplayName}"
                        else -> "Connect Miracast in Quick Settings or use Mirror Mode"
                    },
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (state.cast.externalDisplayName != null) {
                    Button(
                        onClick = onToggleExternalCast,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.cast.isPresentingOnExternal) AccentSky else AccentCyan,
                            contentColor = Color(0xFF041316)
                        )
                    ) {
                        Icon(
                            imageVector = if (state.cast.isPresentingOnExternal) {
                                Icons.Rounded.CastConnected
                            } else {
                                Icons.Rounded.Cast
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (state.cast.isPresentingOnExternal) "Stop Cast" else "Cast HUD",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                OutlinedButton(
                    onClick = onEnterMirrorMode,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Fullscreen,
                        contentDescription = null,
                        tint = AccentCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Fullscreen Mirror Mode", color = AccentCyan, fontWeight = FontWeight.Bold)
                }

                IconButton(onClick = { showSettingsSheet = true }) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = TextPrimary
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(0.55f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.55f),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF0D121D),
                    border = BorderStroke(1.dp, GlassBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (state.timer.isStopwatch) "STOPWATCH" else "WORKOUT TIMER (${state.timer.targetMinutes}M)",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = formatHms(state.timer.elapsedSeconds),
                                color = TextPrimary,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(15, 30, 45, 60).forEach { min ->
                                OutlinedButton(
                                    onClick = { onSelectPresetMinutes(min) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (!state.timer.isStopwatch && state.timer.targetMinutes == min) {
                                            AccentCyan
                                        } else {
                                            GlassBorder
                                        }
                                    )
                                ) {
                                    Text("${min}m", color = TextPrimary, fontSize = 12.sp)
                                }
                            }
                            OutlinedButton(
                                onClick = onSelectStopwatch,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (state.timer.isStopwatch) AccentCyan else GlassBorder
                                )
                            ) {
                                Text("OPEN", color = TextPrimary, fontSize = 12.sp)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onToggleTimer,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentCyan,
                                    contentColor = Color(0xFF041316)
                                )
                            ) {
                                Icon(
                                    imageVector = if (state.timer.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (state.timer.isRunning) "Pause" else "Start",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(
                                onClick = onResetTimer,
                                modifier = Modifier.height(44.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, GlassBorder)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Reset", tint = TextPrimary)
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.45f),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF0D121D),
                    border = BorderStroke(1.dp, GlassBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "NOW PLAYING",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (state.media.hasActiveSession) state.media.title else "Nothing Playing",
                                color = TextPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (state.media.hasActiveSession) state.media.artist else "Start Spotify or YT Music",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onSkipPrevious) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = TextPrimary)
                            }
                            IconButton(onClick = onPlayPause) {
                                Icon(
                                    imageVector = if (state.media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play or Pause",
                                    tint = AccentCyan,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            IconButton(onClick = onSkipNext) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = TextPrimary)
                            }
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .weight(0.45f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF0D121D),
                border = BorderStroke(1.dp, GlassBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "SETUP CHECKLIST",
                        color = AccentSky,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    PermissionRow(
                        icon = Icons.Rounded.NotificationsActive,
                        title = "Notification Listener Access",
                        subtitle = "Required for live Spotify / YT Music metadata and controls.",
                        granted = hasNotificationAccess,
                        actionLabel = "Grant",
                        onAction = onOpenNotificationSettings
                    )

                    PermissionRow(
                        icon = Icons.Rounded.LocationOn,
                        title = "Coarse Location (Optional)",
                        subtitle = "Auto-detects weather city. Otherwise uses ${state.settings.weatherCityOverride}.",
                        granted = hasCoarseLocation,
                        actionLabel = "Allow",
                        onAction = onRequestLocationPermission
                    )

                    PermissionRow(
                        icon = Icons.Rounded.BatteryAlert,
                        title = "Battery / Keep-Awake",
                        subtitle = "Set Unrestricted on HyperOS / OneUI so casting stays alive.",
                        granted = isIgnoringBatteryOptimizations,
                        actionLabel = "Open",
                        onAction = onOpenBatterySettings
                    )
                }
            }
        }
    }

    if (showSettingsSheet) {
        SettingsBottomSheet(
            state = state,
            onDismiss = { showSettingsSheet = false },
            onSetUse24HourClock = onSetUse24HourClock,
            onSetRollingSeconds = onSetRollingSeconds,
            onSetDefaultTimer = onSetDefaultTimer,
            onSetWeatherConfig = onSetWeatherConfig,
            onSetDisplayMode = onSetDisplayMode,
            onSetPixelShift = onSetPixelShift,
            onSetFocusMode = onSetFocusMode,
            onSetOverscanMargin = onSetOverscanMargin,
            onSetDimmerPercent = onSetDimmerPercent
        )
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    actionLabel: String,
    onAction: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.04f),
        border = BorderStroke(1.dp, if (granted) AccentCyan.copy(alpha = 0.35f) else GlassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (granted) Icons.Rounded.CheckCircle else icon,
                contentDescription = null,
                tint = if (granted) AccentCyan else AccentSky,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = TextSecondary, fontSize = 12.sp)
            }
            if (!granted) {
                OutlinedButton(
                    onClick = onAction,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.6f))
                ) {
                    Text(actionLabel, color = AccentCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Text("OK", color = AccentCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsBottomSheet(
    state: HudUiState,
    onDismiss: () -> Unit,
    onSetUse24HourClock: (Boolean) -> Unit,
    onSetRollingSeconds: (Boolean) -> Unit,
    onSetDefaultTimer: (Int, Boolean) -> Unit,
    onSetWeatherConfig: (String, Boolean) -> Unit,
    onSetDisplayMode: (DisplayMode) -> Unit,
    onSetPixelShift: (Boolean) -> Unit,
    onSetFocusMode: (Boolean) -> Unit,
    onSetOverscanMargin: (Int) -> Unit,
    onSetDimmerPercent: (Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var cityInput by remember(state.settings.weatherCityOverride) {
        mutableStateOf(state.settings.weatherCityOverride)
    }
    var customMinutesInput by remember(state.settings.defaultTargetMinutes) {
        mutableStateOf(state.settings.defaultTargetMinutes.toString())
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0E141F)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "HUD SETTINGS",
                color = AccentCyan,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp
            )

            SettingSwitchRow(
                label = "24-Hour Clock",
                checked = state.settings.use24HourClock,
                onCheckedChange = onSetUse24HourClock
            )

            SettingSwitchRow(
                label = "Rolling Seconds Animation",
                checked = state.settings.rollingSecondsEnabled,
                onCheckedChange = onSetRollingSeconds
            )

            SettingSwitchRow(
                label = "Minimalist Focus Mode (Hide Buttons on HUD)",
                checked = state.settings.focusModeEnabled,
                onCheckedChange = onSetFocusMode
            )

            SettingSwitchRow(
                label = "Subtle Slow Pixel-Shift (Burn-In Protection)",
                checked = state.settings.pixelShiftEnabled,
                onCheckedChange = onSetPixelShift
            )

            SettingSwitchRow(
                label = "Prefer External Presentation Mode (Off = Mirror Mode)",
                checked = state.settings.displayMode == DisplayMode.PRESENTATION,
                onCheckedChange = { usePresentation ->
                    onSetDisplayMode(if (usePresentation) DisplayMode.PRESENTATION else DisplayMode.MIRROR)
                }
            )

            // TV Overscan / Margin Slider
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("TV Overscan Margin", color = TextPrimary, fontSize = 14.sp)
                    Text("${state.settings.overscanMarginDp} dp", color = AccentCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = state.settings.overscanMarginDp.toFloat(),
                    onValueChange = { onSetOverscanMargin(it.roundToInt()) },
                    valueRange = 0f..48f,
                    colors = SliderDefaults.colors(thumbColor = AccentCyan, activeTrackColor = AccentCyan)
                )
            }

            // Night Workout Brightness Dimmer Slider
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("In-HUD Brightness Dimmer", color = TextPrimary, fontSize = 14.sp)
                    Text("${state.settings.dimmerPercent}%", color = AccentCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = state.settings.dimmerPercent.toFloat(),
                    onValueChange = { onSetDimmerPercent(it.roundToInt()) },
                    valueRange = 0f..70f,
                    colors = SliderDefaults.colors(thumbColor = AccentSky, activeTrackColor = AccentSky)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = customMinutesInput,
                    onValueChange = { customMinutesInput = it.filter(Char::isDigit).take(3) },
                    label = { Text("Default Timer (min)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val mins = customMinutesInput.toIntOrNull()?.coerceIn(1, 240) ?: 45
                        onSetDefaultTimer(mins, false)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = Color(0xFF041316))
                ) {
                    Text("Set Target", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onSetDefaultTimer(state.settings.defaultTargetMinutes, true) }
                ) {
                    Text("Stopwatch", color = TextPrimary)
                }
            }

            SettingSwitchRow(
                label = "Auto-Detect Weather via Coarse Location",
                checked = state.settings.useAutoLocation,
                onCheckedChange = { auto -> onSetWeatherConfig(cityInput, auto) }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = cityInput,
                    onValueChange = { cityInput = it },
                    label = { Text("Manual Weather City") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { onSetWeatherConfig(cityInput, false) },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = Color(0xFF041316))
                ) {
                    Text("Apply", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = TextPrimary,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun formatHms(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val h = safe / 3600L
    val m = (safe % 3600L) / 60L
    val s = safe % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}
