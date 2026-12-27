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
    val redFavorite: Color,
    /** The tuning needle and the lamps on the mast. */
    val needle: Color,
    /** Phosphor of the tuning eye: green while a station is on air. */
    val eye: Color
)

// Graphite lacquer of the receiver, lit by the milk glass of its dial.
val DarkGeoColors = GeoColors(
    background = Color(0xFF111313),
    onBackground = Color(0xFFEDEEE9),
    surface = Color(0xFF111313),
    onSurface = Color(0xFFEDEEE9),
    surfaceContainer = Color(0xFF1B1E1E),
    surfaceContainerHigh = Color(0xFF262A2A),
    onSurfaceVariant = Color(0xFFA7ACA8),
    outline = Color(0xFF6A716E),
    outlineVariant = Color(0xFF303535),
    primary = Color(0xFFF4EAD4),
    onPrimary = Color(0xFF1C1A15),
    primaryContainer = Color(0xFF303433),
    onPrimaryContainer = Color(0xFFF4EFE3),
    secondary = Color(0xFFCFCDC2),
    onSecondary = Color(0xFF1C1A15),
    secondaryContainer = Color(0xFF303433),
    onSecondaryContainer = Color(0xFFF4EFE3),
    accentLavender = Color(0xFFF4EAD4),
    onAccentLavender = Color(0xFF1C1A15),
    deepPurple = Color(0xFFF8F6EF),
    liveRed = Color(0xFFFF5038),
    redFavorite = Color(0xFFFF6A54),
    needle = Color(0xFFF0412A),
    eye = Color(0xFF7DF2AC)
)

val LocalGeoColors = staticCompositionLocalOf { DarkGeoColors }
