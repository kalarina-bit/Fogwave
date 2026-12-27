package cc.skysparkle.fogwave.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import cc.skysparkle.fogwave.R

@OptIn(ExperimentalTextApi::class)
private fun variable(res: Int, vararg weights: Int) = FontFamily(
    weights.map { Font(res, FontWeight(it), variationSettings = FontVariation.Settings(FontVariation.weight(it))) }
)

/** Geometric letters of old radio dials: numerals, station names on the glass and headings. */
val DialFont = variable(R.font.jost, 400, 500, 600, 700)

/** Everything that is read rather than looked at. */
val TextFont = variable(R.font.golos, 400, 500, 600, 700)

private fun text(size: Int, line: Int, weight: Int) =
    TextStyle(fontFamily = TextFont, fontWeight = FontWeight(weight), fontSize = size.sp, lineHeight = line.sp)

private fun dial(size: Int, line: Int, weight: Int) =
    TextStyle(fontFamily = DialFont, fontWeight = FontWeight(weight), fontSize = size.sp, lineHeight = line.sp)

val Typography = Typography(
    // Figures of equal width keep the frequency still while the needle moves
    displayLarge = dial(76, 80, 500).copy(fontFeatureSettings = "tnum, lnum", letterSpacing = (-1.5).sp),
    displaySmall = dial(38, 44, 500).copy(letterSpacing = (-0.4).sp),
    headlineMedium = dial(30, 36, 600),
    headlineSmall = dial(26, 31, 600),
    titleLarge = dial(23, 29, 600),
    titleMedium = dial(19, 25, 600),
    titleSmall = text(15, 20, 600),
    bodyLarge = text(16, 24, 400),
    bodyMedium = text(14, 20, 400),
    bodySmall = text(13, 18, 400),
    labelLarge = text(14, 18, 600),
    labelMedium = text(13, 17, 500),
    labelSmall = text(11, 15, 500)
)
