package com.stridecast.app.ui.hud

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Dehaze
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.stridecast.app.model.HudUiState
import com.stridecast.app.model.MediaUiState
import com.stridecast.app.model.TimerState
import com.stridecast.app.model.WeatherCondition
import com.stridecast.app.model.WeatherState
import com.stridecast.app.ui.theme.AccentCyan
import com.stridecast.app.ui.theme.AccentSky
import com.stridecast.app.ui.theme.BgDeep
import com.stridecast.app.ui.theme.BgElevated
import com.stridecast.app.ui.theme.GlassBorder
import com.stridecast.app.ui.theme.GlassSurface
import com.stridecast.app.ui.theme.TextPrimary
import com.stridecast.app.ui.theme.TextSecondary
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HudScreen(
    state: HudUiState,
    isMirrorModeOnPhone: Boolean,
    onExitMirrorMode: () -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSelectPresetMinutes: (Int) -> Unit,
    onSelectStopwatch: () -> Unit,
    onPlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit
) {
    val ambientTint by animateColorAsState(
        targetValue = if (state.media.hasActiveSession) state.media.ambientColor else AccentCyan,
        animationSpec = tween(durationMillis = 1200),
        label = "ambientTint"
    )
    val shiftX by animateDpAsState(
        targetValue = state.pixelShiftX.dp,
        animationSpec = tween(durationMillis = 2500, easing = FastOutSlowInEasing),
        label = "pixelShiftX"
    )
    val shiftY by animateDpAsState(
        targetValue = state.pixelShiftY.dp,
        animationSpec = tween(durationMillis = 2500, easing = FastOutSlowInEasing),
        label = "pixelShiftY"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(BgDeep, BgElevated),
                    start = Offset.Zero,
                    end = Offset(1600f, 900f)
                )
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            ambientTint.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(1250f, 380f),
                        radius = 900f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = shiftX, y = shiftY)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HudTopBar(
                state = state,
                isMirrorModeOnPhone = isMirrorModeOnPhone,
                onExitMirrorMode = onExitMirrorMode
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.30f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ClockCard(
                        state = state,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.56f)
                    )
                    WeatherCard(
                        weather = state.weather,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.44f)
                    )
                }

                WorkoutTimerCard(
                    timer = state.timer,
                    onToggleTimer = onToggleTimer,
                    onResetTimer = onResetTimer,
                    onSelectPresetMinutes = onSelectPresetMinutes,
                    onSelectStopwatch = onSelectStopwatch,
                    modifier = Modifier
                        .weight(0.33f)
                        .fillMaxHeight()
                )

                NowPlayingCard(
                    media = state.media,
                    accentColor = ambientTint,
                    onPlayPause = onPlayPause,
                    onSkipNext = onSkipNext,
                    onSkipPrevious = onSkipPrevious,
                    modifier = Modifier
                        .weight(0.37f)
                        .fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun HudTopBar(
    state: HudUiState,
    isMirrorModeOnPhone: Boolean,
    onExitMirrorMode: () -> Unit
) {
    val dateFormatter = DateTimeFormatter.ofPattern("EEE, dd MMM", Locale.getDefault())
    val dateText = state.now.format(dateFormatter).uppercase(Locale.getDefault())
    val castBadgeText = when {
        state.cast.isPresentingOnExternal && !state.cast.externalDisplayName.isNullOrBlank() ->
            "CASTING: ${state.cast.externalDisplayName.uppercase(Locale.getDefault())}"
        isMirrorModeOnPhone -> "MIRROR MODE"
        else -> "MIRACAST READY"
    }
    val isActivelyCasting = state.cast.isPresentingOnExternal || isMirrorModeOnPhone

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(AccentCyan)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "STRIDECAST",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.5.sp
                )
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (isActivelyCasting) AccentCyan.copy(alpha = 0.16f) else GlassSurface,
                border = BorderStroke(
                    1.dp,
                    if (isActivelyCasting) AccentCyan.copy(alpha = 0.65f) else GlassBorder
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isActivelyCasting) Icons.Rounded.CastConnected else Icons.Rounded.Cast,
                        contentDescription = null,
                        tint = if (isActivelyCasting) AccentCyan else TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = castBadgeText,
                        color = if (isActivelyCasting) AccentCyan else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = dateText,
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (state.device.isCharging) {
                        Icons.Rounded.BatteryChargingFull
                    } else {
                        Icons.Rounded.BatteryStd
                    },
                    contentDescription = null,
                    tint = if (state.device.batteryPercent <= 20) Color(0xFFF87171) else AccentCyan,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "${state.device.batteryPercent}%",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Icon(
                imageVector = if (state.device.isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                contentDescription = null,
                tint = if (state.device.isWifiConnected) AccentSky else TextSecondary,
                modifier = Modifier.size(19.dp)
            )

            if (isMirrorModeOnPhone) {
                IconButton(
                    onClick = onExitMirrorMode,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FullscreenExit,
                        contentDescription = "Exit Mirror Mode",
                        tint = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = GlassBorder,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = GlassSurface,
        border = BorderStroke(1.dp, borderColor)
    ) {
        content()
    }
}

@Composable
private fun ClockCard(
    state: HudUiState,
    modifier: Modifier = Modifier
) {
    val use24h = state.settings.use24HourClock
    val rawHour = state.now.hour
    val displayHour = if (use24h) rawHour else {
        val h = rawHour % 12
        if (h == 0) 12 else h
    }
    val amPm = if (rawHour < 12) "AM" else "PM"
    val hourStr = String.format(Locale.US, "%02d", displayHour)
    val minStr = String.format(Locale.US, "%02d", state.now.minute)
    val secStr = String.format(Locale.US, "%02d", state.now.second)

    GlassCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                RollingNumberText(
                    text = hourStr,
                    animate = true,
                    fontSize = 72.sp,
                    color = TextPrimary
                )
                Text(
                    text = ":",
                    color = AccentCyan,
                    fontSize = 68.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                )
                RollingNumberText(
                    text = minStr,
                    animate = true,
                    fontSize = 72.sp,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RollingNumberText(
                    text = secStr,
                    animate = state.settings.rollingSecondsEnabled,
                    fontSize = 28.sp,
                    color = AccentCyan
                )
                if (!use24h) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AccentSky.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, AccentSky.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = amPm,
                            color = AccentSky,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RollingNumberText(
    text: String,
    animate: Boolean,
    fontSize: androidx.compose.ui.unit.TextUnit,
    color: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        text.forEach { digit ->
            if (animate) {
                AnimatedContent(
                    targetState = digit,
                    transitionSpec = {
                        (slideInVertically(animationSpec = tween(280)) { height -> height } +
                            fadeIn(animationSpec = tween(220))) togetherWith
                            (slideOutVertically(animationSpec = tween(280)) { height -> -height } +
                                fadeOut(animationSpec = tween(180)))
                    },
                    label = "odometerDigit"
                ) { targetDigit ->
                    Text(
                        text = targetDigit.toString(),
                        color = color,
                        fontSize = fontSize,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            } else {
                Text(
                    text = digit.toString(),
                    color = color,
                    fontSize = fontSize,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
private fun WeatherCard(
    weather: WeatherState,
    modifier: Modifier = Modifier
) {
    val weatherIcon = when (weather.condition) {
        WeatherCondition.CLEAR_DAY -> Icons.Rounded.WbSunny
        WeatherCondition.CLEAR_NIGHT -> Icons.Rounded.NightsStay
        WeatherCondition.PARTLY_CLOUDY, WeatherCondition.CLOUDY -> Icons.Rounded.Cloud
        WeatherCondition.FOG -> Icons.Rounded.Dehaze
        WeatherCondition.RAIN -> Icons.Rounded.WaterDrop
        WeatherCondition.SNOW -> Icons.Rounded.AcUnit
        WeatherCondition.STORM -> Icons.Rounded.Thunderstorm
    }

    GlassCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = weather.cityName,
                    color = TextSecondary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = weather.temperatureC?.let { "$it°C" } ?: "--°C",
                    color = TextPrimary,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = weather.conditionLabel,
                    color = AccentSky,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = weatherIcon,
                contentDescription = weather.conditionLabel,
                tint = AccentCyan,
                modifier = Modifier.size(54.dp)
            )
        }
    }
}

@Composable
private fun WorkoutTimerCard(
    timer: TimerState,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSelectPresetMinutes: (Int) -> Unit,
    onSelectStopwatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = timer.progress,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "timerRingProgress"
    )

    GlassCard(
        modifier = modifier,
        borderColor = if (timer.isRunning) AccentCyan.copy(alpha = 0.45f) else GlassBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf(15, 30, 45, 60).forEach { min ->
                    val selected = !timer.isStopwatch && timer.targetMinutes == min
                    PresetChip(
                        label = "${min}m",
                        selected = selected,
                        onClick = { onSelectPresetMinutes(min) }
                    )
                }
                PresetChip(
                    label = "OPEN",
                    selected = timer.isStopwatch,
                    onClick = onSelectStopwatch
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 14.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset(
                        (size.width - diameter) / 2f,
                        (size.height - diameter) / 2f
                    )
                    val arcSize = Size(diameter, diameter)

                    drawArc(
                        color = Color.White.copy(alpha = 0.10f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(AccentCyan, AccentSky, AccentCyan)
                        ),
                        startAngle = -90f,
                        sweepAngle = (animatedProgress * 360f).coerceAtLeast(if (timer.elapsedSeconds > 0) 4f else 0f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (timer.isStopwatch) "OPEN" else "${timer.targetMinutes} MIN",
                        color = TextPrimary,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = when {
                            timer.isStopwatch -> "STOPWATCH"
                            timer.isCompleted -> "COMPLETE"
                            else -> "${timer.percentComplete}% COMPLETE"
                        },
                        color = AccentCyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = formatHms(timer.elapsedSeconds),
                        color = TextPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onToggleTimer,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentCyan,
                        contentColor = Color(0xFF041316)
                    )
                ) {
                    Icon(
                        imageVector = if (timer.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (timer.isRunning) "PAUSE" else "START",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                OutlinedButton(
                    onClick = onResetTimer,
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, GlassBorder),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reset",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) AccentCyan.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, if (selected) AccentCyan else GlassBorder)
    ) {
        Text(
            text = label,
            color = if (selected) AccentCyan else TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun NowPlayingCard(
    media: MediaUiState,
    accentColor: Color,
    onPlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        borderColor = if (media.hasActiveSession) accentColor.copy(alpha = 0.35f) else GlassBorder
    ) {
        if (!media.hasActiveSession) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.06f),
                    border = BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier.size(84.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "NO ACTIVE AUDIO",
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Play Spotify, YouTube Music, or any player on your phone.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AlbumArtBox(
                        media = media,
                        size = 112.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = media.title,
                            color = TextPrimary,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            modifier = Modifier.basicMarquee()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = media.artist,
                            color = TextSecondary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        AnimatedWaveformEqualizer(
                            isPlaying = media.isPlaying,
                            barColor = accentColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp)
                        )
                    }
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    val progress = if (media.durationMs > 0L) {
                        (media.positionMs.toFloat() / media.durationMs.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = AccentCyan,
                        trackColor = Color.White.copy(alpha = 0.14f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatMs(media.positionMs),
                            color = TextSecondary,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = formatMs(media.durationMs),
                            color = TextSecondary,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onSkipPrevious,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous",
                            tint = TextPrimary,
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onPlayPause),
                        shape = CircleShape,
                        color = AccentCyan
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (media.isPlaying) "Pause" else "Play",
                                tint = Color(0xFF041316),
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onSkipNext,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next",
                            tint = TextPrimary,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlbumArtBox(
    media: MediaUiState,
    size: Dp
) {
    Surface(
        modifier = Modifier.size(size),
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        when {
            media.artBitmap != null -> {
                Image(
                    bitmap = media.artBitmap.asImageBitmap(),
                    contentDescription = media.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            !media.artUri.isNullOrBlank() -> {
                AsyncImage(
                    model = media.artUri,
                    contentDescription = media.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = AccentCyan,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedWaveformEqualizer(
    isPlaying: Boolean,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val barCount = 12
    val transition = rememberInfiniteTransition(label = "eqWave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.2831855f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "eqPhase"
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until barCount) {
            val targetFraction = if (isPlaying) {
                val wave = kotlin.math.sin((phase + i * 0.65f).toDouble()).toFloat()
                val secondary = kotlin.math.cos((phase * 1.4f - i * 0.45f).toDouble()).toFloat()
                (0.22f + 0.78f * ((wave * 0.5f + 0.5f) * 0.65f + (secondary * 0.5f + 0.5f) * 0.35f))
                    .coerceIn(0.18f, 1f)
            } else {
                0.18f
            }
            val heightFraction by animateFloatAsState(
                targetValue = targetFraction,
                animationSpec = tween(durationMillis = 160),
                label = "eqBar$i"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(heightFraction)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (isPlaying) barColor else TextSecondary.copy(alpha = 0.4f))
            )
        }
    }
}

private fun formatHms(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val h = safe / 3600L
    val m = (safe % 3600L) / 60L
    val s = safe % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}

private fun formatMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val m = totalSec / 60L
    val s = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d", m, s)
}
