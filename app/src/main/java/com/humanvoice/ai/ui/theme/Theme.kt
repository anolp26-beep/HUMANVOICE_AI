package com.humanvoice.ai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgObsidian = Color(0xFF0B0D14)
val SurfaceCard = Color(0xFF131724)
val SurfaceElevated = Color(0xFF1B2032)
val AccentViolet = Color(0xFF7C5CFF)
val AccentCyan = Color(0xFF22D3EE)
val AccentRose = Color(0xFFF472B6)
val AccentEmerald = Color(0xFF34D399)
val TextPrimary = Color(0xFFF1F5F9)
val TextMuted = Color(0xFF94A3B8)
val BorderSubtle = Color(0xFF262D42)

private val HumanVoiceDarkScheme = darkColorScheme(
    primary = AccentViolet,
    secondary = AccentCyan,
    tertiary = AccentRose,
    background = BgObsidian,
    surface = SurfaceCard,
    surfaceVariant = SurfaceElevated,
    onPrimary = Color.White,
    onSecondary = Color(0xFF06131A),
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextMuted,
    outline = BorderSubtle
)

@Composable
fun HumanVoiceTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HumanVoiceDarkScheme,
        content = content
    )
}
