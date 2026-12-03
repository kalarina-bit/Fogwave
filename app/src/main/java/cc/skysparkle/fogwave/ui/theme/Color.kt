package cc.skysparkle.fogwave.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class GeoColors(
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val accentLavender: Color,
    val onAccentLavender: Color,
    val deepPurple: Color,
    val liveRed: Color,
    val redFavorite: Color
)

// Graphite surfaces with a white accent, like the black and white logo.
val DarkGeoColors = GeoColors(
    background = Color(0xFF0A0A0B),
    onBackground = Color(0xFFEDEDF0),
    surface = Color(0xFF0A0A0B),
    onSurface = Color(0xFFEDEDF0),
    surfaceContainer = Color(0xFF161618),
    surfaceContainerHigh = Color(0xFF1E1E21),
    onSurfaceVariant = Color(0xFFA0A0A8),
    outline = Color(0xFF5E5E66),
    outlineVariant = Color(0xFF28282C),
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF0A0A0B),
    primaryContainer = Color(0xFF2A2A2E),
    onPrimaryContainer = Color(0xFFF2F2F4),
    secondary = Color(0xFFC8C8CE),
    onSecondary = Color(0xFF141416),
    secondaryContainer = Color(0xFF2A2A2E),
    onSecondaryContainer = Color(0xFFF2F2F4),
    accentLavender = Color(0xFFFFFFFF),
    onAccentLavender = Color(0xFF0A0A0B),
    deepPurple = Color(0xFFF7F7F8),
    liveRed = Color(0xFFFF4D5E),
    redFavorite = Color(0xFFFF6B81)
)

val LocalGeoColors = staticCompositionLocalOf { DarkGeoColors }
