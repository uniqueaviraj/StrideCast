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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Dehaze
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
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
    var showCustomTimerDialog by remember { mutableStateOf(false) }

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
                            ambientTint.copy(alpha = 0.14f),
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
                .displayCutoutPadding()
                .offset(x = shiftX, y = shiftY)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.30f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    onOpenCustomTimer = { showCustomTimerDialog = true },
                    modifier = Modifier
                        .weight(0.35f)
                        .fillMaxHeight()
                )

                NowPlayingCard(
                    media = state.media,
                    accentColor = ambientTint,
                    onPlayPause = onPlayPause,
                    onSkipNext = onSkipNext,
                    onSkipPrevious = onSkipPrevious,
                    modifier = Modifier
                        .weight(0.35f)
                        .fillMaxHeight()
                )
            }
        }
    }

    if (showCustomTimerDialog) {
        CustomTimerDialog(
            initialMinutes = state.timer.targetMinutes,
            onDismiss = { showCustomTimerDialog = false },
            onConfirm = { minutes ->
                onSelectPresetMinutes(minutes)
                showCustomTimerDialog = false
            }
        )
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
            .height(32.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(AccentCyan)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "STRIDECAST",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    maxLines = 1,
                    softWrap = false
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
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (isActivelyCasting) Icons.Rounded.CastConnected else Icons.Rounded.Cast,
                        contentDescription = null,
                        tint = if (isActivelyCasting) AccentCyan else TextSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = castBadgeText,
                        color = if (isActivelyCasting) AccentCyan else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = dateText,
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
                maxLines = 1,
                softWrap = false
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = if (state.device.isCharging) {
                        Icons.Rounded.BatteryChargingFull
                    } else {
                        Icons.Rounded.BatteryStd
                    },
                    contentDescription = null,
                    tint = if (state.device.batteryPercent <= 20) Color(0xFFF87171) else AccentCyan,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${state.device.batteryPercent}%",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Icon(
                imageVector = if (state.device.isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                contentDescription = null,
                tint = if (state.device.isWifiConnected) AccentSky else TextSecondary,
                modifier = Modifier.size(17.dp)
            )

            if (isMirrorModeOnPhone) {
                IconButton(
                    onClick = onExitMirrorMode,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FullscreenExit,
                        contentDescription = "Exit Mirror Mode",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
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
        shape = RoundedCornerShape(20.dp),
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
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            val h = maxHeight.value
            val w = maxWidth.value
            val timeFont = minOf(h * 0.42f, w * 0.25f).coerceIn(34f, 84f).sp
            val colonFont = minOf(h * 0.38f, w * 0.22f).coerceIn(30f, 76f).sp
            val secFont = (h * 0.16f).coerceIn(15f, 30f).sp
            val badgeFont = (h * 0.095f).coerceIn(10f, 15f).sp

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    RollingNumberText(
                        text = hourStr,
                        animate = true,
                        fontSize = timeFont,
                        color = TextPrimary
                    )
                    Text(
                        text = ":",
                        color = AccentCyan,
                        fontSize = colonFont,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 1.dp)
                    )
                    RollingNumberText(
                        text = minStr,
                        animate = true,
                        fontSize = timeFont,
                        color = TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RollingNumberText(
                        text = secStr,
                        animate = state.settings.rollingSecondsEnabled,
                        fontSize = secFont,
                        color = AccentCyan
                    )
                    if (!use24h) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AccentSky.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, AccentSky.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = amPm,
                                color = AccentSky,
                                fontSize = badgeFont,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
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
    fontSize: TextUnit,
    color: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        text.forEach { digit ->
            if (animate) {
                AnimatedContent(
                    targetState = digit,
                    transitionSpec = {
                        (slideInVertically(animationSpec = tween(260)) { height -> height } +
                            fadeIn(animationSpec = tween(200))) togetherWith
                            (slideOutVertically(animationSpec = tween(260)) { height -> -height } +
                                fadeOut(animationSpec = tween(160)))
                    },
                    label = "odometerDigit"
                ) { targetDigit ->
                    Text(
                        text = targetDigit.toString(),
                        color = color,
                        fontSize = fontSize,
                        lineHeight = fontSize,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            } else {
                Text(
                    text = digit.toString(),
                    color = color,
                    fontSize = fontSize,
                    lineHeight = fontSize,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    softWrap = false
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
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            val h = maxHeight.value
            val cityFont = (h * 0.135f).coerceIn(11f, 16f).sp
            val tempFont = (h * 0.34f).coerceIn(24f, 46f).sp
            val labelFont = (h * 0.135f).coerceIn(11f, 16f).sp
            val iconSize = (h * 0.44f).coerceIn(32f, 56f).dp

            Row(
                modifier = Modifier.fillMaxWidth(),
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
                        fontSize = cityFont,
                        lineHeight = cityFont,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = weather.temperatureC?.let { "$it°C" } ?: "--°C",
                        color = TextPrimary,
                        fontSize = tempFont,
                        lineHeight = tempFont,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = weather.conditionLabel,
                        color = AccentSky,
                        fontSize = labelFont,
                        lineHeight = labelFont,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = weatherIcon,
                    contentDescription = weather.conditionLabel,
                    tint = AccentCyan,
                    modifier = Modifier.size(iconSize)
                )
            }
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
    onOpenCustomTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = timer.progress,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "timerRingProgress"
    )
    val isCustomPreset = !timer.isStopwatch && timer.targetMinutes !in listOf(15, 30, 45, 60)

    GlassCard(
        modifier = modifier,
        borderColor = if (timer.isRunning) AccentCyan.copy(alpha = 0.45f) else GlassBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Single-row presets: 15, 30, 45, 60, OPEN (∞), Custom (+)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(15, 30, 45, 60).forEach { min ->
                    val selected = !timer.isStopwatch && timer.targetMinutes == min
                    PresetChip(
                        label = "$min",
                        selected = selected,
                        onClick = { onSelectPresetMinutes(min) },
                        modifier = Modifier.weight(1f)
                    )
                }
                PresetChip(
                    label = "∞",
                    selected = timer.isStopwatch,
                    onClick = onSelectStopwatch,
                    modifier = Modifier.weight(1f)
                )
                PresetChip(
                    label = if (isCustomPreset) "${timer.targetMinutes}*" else "+",
                    selected = isCustomPreset,
                    onClick = onOpenCustomTimer,
                    modifier = Modifier.weight(1f)
                )
            }

            // Responsive Circular Ring (scales to fit any landscape height without clipping)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val ringSize = minOf(maxWidth, maxHeight) * 0.94f
                val strokeDp = (ringSize.value * 0.068f).coerceIn(7f, 14f).dp
                val targetFont = (ringSize.value * 0.165f).coerceIn(16f, 32f).sp
                val subFont = (ringSize.value * 0.072f).coerceIn(8.5f, 13f).sp
                val elapsedFont = (ringSize.value * 0.132f).coerceIn(13f, 26f).sp

                Box(
                    modifier = Modifier
                        .size(ringSize)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenCustomTimer),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = strokeDp.toPx()
                        val diameter = size.minDimension - strokePx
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
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )

                        val sweep = (animatedProgress * 360f)
                            .coerceAtLeast(if (timer.elapsedSeconds > 0L) 4f else 0f)
                        if (sweep > 0f) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(AccentCyan, AccentSky, AccentCyan)
                                ),
                                startAngle = -90f,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = if (timer.isStopwatch) "OPEN" else "${timer.targetMinutes} MIN",
                                color = TextPrimary,
                                fontSize = targetFont,
                                lineHeight = targetFont,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Custom Timer",
                                tint = TextSecondary.copy(alpha = 0.7f),
                                modifier = Modifier.size((ringSize.value * 0.085f).coerceIn(10f, 16f).dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = when {
                                timer.isStopwatch -> "STOPWATCH"
                                timer.isCompleted -> "COMPLETE"
                                else -> "${timer.percentComplete}% DONE"
                            },
                            color = AccentCyan,
                            fontSize = subFont,
                            lineHeight = subFont,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = formatHms(timer.elapsedSeconds),
                            color = TextPrimary,
                            fontSize = elapsedFont,
                            lineHeight = elapsedFont,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Start/Pause & Reset row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onToggleTimer,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentCyan,
                        contentColor = Color(0xFF041316)
                    )
                ) {
                    Icon(
                        imageVector = if (timer.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (timer.isRunning) "PAUSE" else "START",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                OutlinedButton(
                    onClick = onResetTimer,
                    modifier = Modifier.height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GlassBorder),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reset",
                        tint = TextPrimary,
                        modifier = Modifier.size(18.dp)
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) AccentCyan.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, if (selected) AccentCyan else GlassBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = if (selected) AccentCyan else TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun CustomTimerDialog(
    initialMinutes: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var inputText by remember { mutableStateOf(initialMinutes.coerceIn(1, 240).toString()) }
    val currentVal = inputText.toIntOrNull()?.coerceIn(1, 240) ?: initialMinutes.coerceIn(1, 240)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0E141F),
        titleContentColor = AccentCyan,
        title = {
            Text(
                text = "CUSTOM TIMER",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { inputText = (currentVal - 5).coerceAtLeast(1).toString() },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GlassBorder),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "-5 min", tint = TextPrimary)
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Minutes (1-240)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedButton(
                        onClick = { inputText = (currentVal + 5).coerceAtMost(240).toString() },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GlassBorder),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "+5 min", tint = TextPrimary)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(10, 20, 25, 40, 50, 90).forEach { quick ->
                        PresetChip(
                            label = "${quick}m",
                            selected = currentVal == quick,
                            onClick = { inputText = quick.toString() },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(currentVal) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCyan,
                    contentColor = Color(0xFF041316)
                )
            ) {
                Text("Set Timer", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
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
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                val h = maxHeight.value
                val boxSize = (h * 0.28f).coerceIn(52f, 84f).dp
                val titleSize = (h * 0.08f).coerceIn(15f, 22f).sp
                val subSize = (h * 0.052f).coerceIn(11f, 14f).sp

                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.06f),
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier.size(boxSize)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = AccentCyan,
                                modifier = Modifier.size(boxSize * 0.48f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "NO ACTIVE AUDIO",
                        color = TextPrimary,
                        fontSize = titleSize,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Play Spotify, YouTube Music, or any player on your phone.",
                        color = TextSecondary,
                        fontSize = subSize,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {
                val h = maxHeight.value
                val artSize = (h * 0.42f).coerceIn(68f, 118f).dp
                val titleSize = (h * 0.095f).coerceIn(16f, 26f).sp
                val artistSize = (h * 0.065f).coerceIn(12f, 17f).sp
                val playBtnSize = (h * 0.24f).coerceIn(44f, 66f).dp
                val sideBtnSize = (h * 0.20f).coerceIn(38f, 54f).dp

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AlbumArtBox(
                            media = media,
                            size = artSize
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = media.title,
                                color = TextPrimary,
                                fontSize = titleSize,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                modifier = Modifier.basicMarquee()
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = media.artist,
                                color = TextSecondary,
                                fontSize = artistSize,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            AnimatedWaveformEqualizer(
                                isPlaying = media.isPlaying,
                                barColor = accentColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height((h * 0.11f).coerceIn(16f, 28f).dp)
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
                                .height(5.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = AccentCyan,
                            trackColor = Color.White.copy(alpha = 0.14f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = formatMs(media.positionMs),
                                color = TextSecondary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = formatMs(media.durationMs),
                                color = TextSecondary,
                                fontSize = 11.sp,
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
                            modifier = Modifier.size(sideBtnSize)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "Previous",
                                tint = TextPrimary,
                                modifier = Modifier.size(sideBtnSize * 0.68f)
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .size(playBtnSize)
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
                                    modifier = Modifier.size(playBtnSize * 0.58f)
                                )
                            }
                        }

                        IconButton(
                            onClick = onSkipNext,
                            modifier = Modifier.size(sideBtnSize)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Next",
                                tint = TextPrimary,
                                modifier = Modifier.size(sideBtnSize * 0.68f)
                            )
                        }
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
        shape = RoundedCornerShape(14.dp),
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
                        modifier = Modifier.size(size * 0.4f)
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
        horizontalArrangement = Arrangement.spacedBy(4.dp),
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
