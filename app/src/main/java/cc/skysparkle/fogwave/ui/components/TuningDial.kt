package cc.skysparkle.fogwave.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import cc.skysparkle.fogwave.R
import cc.skysparkle.fogwave.data.model.City
import cc.skysparkle.fogwave.data.model.RadioStation
import cc.skysparkle.fogwave.tuner.DialScale
import cc.skysparkle.fogwave.tuner.mhzIn
import cc.skysparkle.fogwave.ui.theme.AppStyle
import cc.skysparkle.fogwave.ui.theme.AppThemeState
import cc.skysparkle.fogwave.ui.theme.DialFont
import cc.skysparkle.fogwave.ui.theme.LocalGeoColors

private val Ink = Color(0xFF1D1C18)

/** Colour of the lamp behind the glass: warm white, or the accent of the chosen style. */
@Composable
fun lampFilter(): ColorFilter? {
    val accent = LocalGeoColors.current.primary
    val style = AppThemeState.style
    return remember(accent, style) {
        if (style == AppStyle.FOGWAVE) return@remember null
        val tint = lerp(Color.White, accent, 0.75f)
        val m = ColorMatrix().apply { setToSaturation(0f) }
        m.timesAssign(ColorMatrix().apply { setToScale(1f, 1f, 1f, 1f) })
        // Grey first, then the tint of the lamp
        val out = ColorMatrix(m.values.copyOf())
        for (c in 0..3) {
            out[0, c] = out[0, c] * tint.red
            out[1, c] = out[1, c] * tint.green
            out[2, c] = out[2, c] * tint.blue
        }
        ColorFilter.colorMatrix(out)
    }
}

/**
 * The FM scale of the receiver: every station stands at its real frequency in [city]. Dragging
 * moves the needle and lets go on the nearest station, a tap tunes at once. The lamps behind the
 * glass burn while the radio plays.
 *
 * @param onPreview frequency under the needle while it is dragged, null when it is released
 */
@Composable
fun TuningDial(
    stations: List<RadioStation>,
    city: City,
    current: RadioStation?,
    lit: Boolean,
    onTune: (RadioStation) -> Unit,
    modifier: Modifier = Modifier,
    onPreview: (Double?) -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val colors = LocalGeoColors.current
    val measurer = rememberTextMeasurer()
    val onAir = remember(stations, city) {
        stations.filter { it.mhzIn(city) != null }.sortedBy { it.mhzIn(city) }
    }
    val lamp by animateFloatAsState(if (lit) 1f else 0f, tween(if (lit) 900 else 500), label = "lamp")

    var dragged by remember { mutableStateOf<Float?>(null) }
    val needle = remember { Animatable(0f) }
    // Without FM in this city the needle rests at the left stop
    val target = current?.mhzIn(city)?.let { DialScale.position(it) } ?: 0f
    LaunchedEffect(target, dragged == null) {
        if (dragged == null) needle.animateTo(target, spring(dampingRatio = 0.72f, stiffness = 120f))
    }

    val tune by rememberUpdatedState(onTune)
    val preview by rememberUpdatedState(onPreview)
    val label = stringResource(R.string.dial_content_desc)
    val next = stringResource(R.string.next_station_content_desc)
    val previous = stringResource(R.string.previous_station_content_desc)
    val tuned = current?.let { s -> s.mhzIn(city)?.let { "${s.name}, ${formatMhz(it)}" } ?: s.name }.orEmpty()
    // The print is a part of the picture: it grows with the dial, not with the font size of the system
    var side by remember { mutableIntStateOf(0) }
    val print = Density((side / 328f).coerceAtLeast(0.5f), 1f)
    val numberStyle = TextStyle(fontFamily = DialFont, fontWeight = FontWeight(600), fontSize = 13.sp, color = Ink)
    val nameStyle = TextStyle(fontFamily = DialFont, fontWeight = FontWeight(500), fontSize = 11.5.sp, color = Ink)
    val boldStyle = nameStyle.copy(fontWeight = FontWeight(700))
    val numbers = remember(measurer, side) { (88..108 step 2).map { it to measurer.measure(it.toString(), numberStyle, density = print) } }
    // Laid out with the bold widths, so nothing moves when another station lights up
    val names: List<Pair<TextLayoutResult, TextLayoutResult>> = remember(measurer, onAir, side) {
        onAir.map {
            measurer.measure(it.name, nameStyle, maxLines = 1, density = print) to
                measurer.measure(it.name, boldStyle, maxLines = 1, density = print)
        }
    }

    Box(
        modifier
            .aspectRatio(DIAL_RATIO)
            .onSizeChanged { side = it.width }
            .testTag("tuning_dial")
            .semantics {
                contentDescription = label
                stateDescription = tuned
                fun step(by: Int): Boolean {
                    if (onAir.isEmpty()) return false
                    val i = onAir.indexOfFirst { it.id == current?.id }
                    tune(if (i < 0) onAir.first() else onAir[(i + by).mod(onAir.size)])
                    return true
                }
                customActions = listOf(
                    CustomAccessibilityAction(next) { step(+1) },
                    CustomAccessibilityAction(previous) { step(-1) }
                )
            }
            .pointerInput(onAir, city) {
                detectTapGestures { at ->
                    DialScale.nearest(onAir, city, DialScale.mhz(glassPosition(at.x, size.width.toFloat())))?.let {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        tune(it)
                    }
                }
            }
            .pointerInput(onAir, city) {
                var passed: String? = null
                var x = 0f
                fun move() {
                    val position = glassPosition(x, size.width.toFloat())
                    val mhz = DialScale.mhz(position)
                    dragged = position
                    preview(mhz)
                    val near = DialScale.nearest(onAir, city, mhz)
                    if (near != null && near.id != passed) {
                        if (passed != null) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        passed = near.id
                    }
                }
                detectHorizontalDragGestures(
                    onDragStart = { x = it.x; passed = null; move() },
                    onHorizontalDrag = { change, by -> change.consume(); x += by; move() },
                    onDragCancel = { dragged = null; preview(null) },
                    onDragEnd = {
                        val near = dragged?.let { DialScale.nearest(onAir, city, DialScale.mhz(it)) }
                        dragged = null
                        preview(null)
                        near?.let(tune)
                    }
                )
            }
    ) {
        val filter = lampFilter()
        Image(
            painterResource(R.drawable.dial_dark), contentDescription = null,
            contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize()
        )
        Image(
            painterResource(R.drawable.dial_lit), contentDescription = null, colorFilter = filter,
            contentScale = ContentScale.FillBounds, alpha = lamp, modifier = Modifier.fillMaxSize()
        )
        LaunchedEffect(dragged) { dragged?.let { needle.snapTo(it) } }
        Canvas(Modifier.fillMaxSize()) {
            if (side == 0) return@Canvas
            fun Number.u() = toFloat() * size.width / 328f
            val left = size.width * GLASS_LEFT
            val width = size.width * (1f - 2 * GLASS_LEFT)
            fun x(mhz: Double) = left + width * DialScale.position(mhz)
            val top = size.height * 0.13f
            val base = top + numbers.first().second.size.height + 15.u()

            numbers.forEach { (n, t) -> drawText(t, topLeft = Offset(x(n.toDouble()) - t.size.width / 2f, top), alpha = 0.92f) }
            for (i in 0..40) {
                val at = x(88 + i * 0.5)
                val h = (if (i % 4 == 0) 11 else if (i % 2 == 0) 7 else 4).u()
                val w = (if (i % 4 == 0) 1.6f else 1f).u()
                drawRect(Ink.copy(alpha = 0.85f), Offset(at - w / 2, base - h), Size(w, h))
            }
            drawRect(Ink.copy(alpha = 0.85f), Offset(x(88.0), base), Size(x(108.0) - x(88.0), 1.u()))

            val line = names.maxOfOrNull { it.second.size.height } ?: 0
            val slots = DialScale.layout(
                centers = onAir.map { x(it.mhzIn(city)!!) - left * 0.75f },
                widths = names.map { it.second.size.width.toFloat() },
                // The big stations stand first in the list and get their places first
                order = onAir.indices.sortedBy { i -> stations.indexOf(onAir[i]) },
                tuned = onAir.indexOfFirst { it.id == current?.id }.takeIf { it >= 0 },
                total = size.width - left * 1.5f, rows = NAME_ROWS, gap = 8.u(), reach = 18.u()
            )
            val step = ((size.height * 0.90f - base - 5.u()) / NAME_ROWS).coerceAtMost(line * 1.12f)
            onAir.forEachIndexed { i, station ->
                val isCurrent = station.id == current?.id
                val at = x(station.mhzIn(city)!!)
                // A dot on the scale shows where the station really is
                drawCircle(if (isCurrent) colors.needle else Ink, 1.7.u(), Offset(at, base + 0.5.u()))
                val slot = slots[i] ?: return@forEachIndexed
                val text = if (isCurrent) names[i].second else names[i].first
                drawText(
                    text,
                    topLeft = Offset(
                        left * 0.75f + slot.left + (names[i].second.size.width - text.size.width) / 2f,
                        base + 5.u() + slot.row * step
                    ),
                    alpha = if (isCurrent) 1f else 0.74f
                )
            }

            // The needle runs between the print and the glass: a soft shadow, red plastic, a thin highlight
            val nx = left + width * needle.value
            val ny = size.height * 0.105f
            val nh = size.height * 0.79f
            val nw = 2.4.u()
            drawRect(
                Brush.horizontalGradient(
                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.28f), Color.Transparent),
                    startX = nx - 1.u(), endX = nx + 8.u()
                ),
                Offset(nx - 1.u(), ny), Size(9.u(), nh)
            )
            drawRoundRect(colors.needle, Offset(nx - nw / 2, ny), Size(nw, nh), CornerRadius(nw / 2))
            drawRect(Color.White.copy(alpha = 0.35f), Offset(nx - nw * 0.28f, ny + nw), Size(nw * 0.22f, nh - 2 * nw))
        }
    }
}

const val DIAL_RATIO = 1312f / 528f
private const val GLASS_LEFT = 0.062f
private const val NAME_ROWS = 3

private fun glassPosition(x: Float, width: Float): Float =
    ((x - width * GLASS_LEFT) / (width * (1f - 2 * GLASS_LEFT))).coerceIn(0f, 1f)
