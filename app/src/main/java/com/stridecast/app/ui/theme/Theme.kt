package com.stridecast.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDeep = Color(0xFF080B12)
val BgElevated = Color(0xFF0E141F)
val GlassSurface = Color(0xB3111827)
val GlassBorder = Color(0x26FFFFFF)
val AccentCyan = Color(0xFF22E3D2)
val AccentSky = Color(0xFF38BDF8)
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)

private val StrideCastDarkColors = darkColorScheme(
    primary = AccentCyan,
    secondary = AccentSky,
    background = BgDeep,
    surface = BgElevated,
    onPrimary = Color(0xFF041316),
    onSecondary = Color(0xFF041316),
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun StrideCastTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StrideCastDarkColors,
        content = content
    )
}
