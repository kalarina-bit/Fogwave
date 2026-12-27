package cc.skysparkle.fogwave.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import cc.skysparkle.fogwave.R
import cc.skysparkle.fogwave.data.model.RadioStation
import cc.skysparkle.fogwave.ui.theme.LocalGeoColors
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlinx.coroutines.launch

/** Turn of the knob from one station to the next. */
const val DETENT_DEGREES = 30f

/** Radii of the parts of the picture, in halves of its side. */
private const val CAP = 0.655f
private const val DOT = 0.775f

/**
 * The aluminium tuning knob with the logo of the station in its cap. Turning it by
 * [DETENT_DEGREES] clicks over to the next station, exactly like the arrows below.
 */
@Composable
fun TunerKnob(
    station: RadioStation,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalGeoColors.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val next by rememberUpdatedState(onNext)
    val previous by rememberUpdatedState(onPrevious)
    // Angle of the red dot; it springs into the detent when the finger lets go
    val angle = remember { Animatable(-58f) }
    var detent by remember { mutableFloatStateOf(-58f) }

    val label = stringResource(R.string.knob_content_desc)
    val nextLabel = stringResource(R.string.next_station_content_desc)
    val previousLabel = stringResource(R.string.previous_station_content_desc)

    LaunchedEffect(detent) { angle.animateTo(detent, spring(dampingRatio = 0.55f, stiffness = 420f)) }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .testTag("tuner_knob")
            .semantics {
                contentDescription = "$label: ${station.name}"
                customActions = listOf(
                    CustomAccessibilityAction(nextLabel) { next(); true },
                    CustomAccessibilityAction(previousLabel) { previous(); true }
                )
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val r = hypot(down.position.x - c.x, down.position.y - c.y) / (size.width / 2f)
                    // The cap in the middle is left to the page, so it can still be pulled down there
                    if (r < 0.5f || r > 1.05f) return@awaitEachGesture
                    val start = awaitTouchSlopOrCancellation(down.id) { change, _ -> change.consume() } ?: return@awaitEachGesture
                    var last = degrees(start.position - c)
                    var turned = 0f
                    drag(start.id) { change ->
                        if (change.positionChange() != Offset.Zero) change.consume()
                        val now = degrees(change.position - c)
                        // Across the seam of the circle the short way round
                        turned += (now - last + 540f) % 360f - 180f
                        last = now
                        while (turned >= DETENT_DEGREES) { turned -= DETENT_DEGREES; detent += DETENT_DEGREES; haptic.performHapticFeedback(HapticFeedbackType.LongPress); next() }
                        while (turned <= -DETENT_DEGREES) { turned += DETENT_DEGREES; detent -= DETENT_DEGREES; haptic.performHapticFeedback(HapticFeedbackType.LongPress); previous() }
                        val at = detent + turned
                        scope.launch { angle.snapTo(at) }
                    }
                    val rest = detent
                    scope.launch { angle.animateTo(rest, spring(dampingRatio = 0.55f, stiffness = 420f)) }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Soft shadow on the fog behind; the picture itself ends at the edge of the knob
        Canvas(Modifier.fillMaxSize()) {
            val at = center + Offset(size.width * 0.012f, size.width * 0.045f)
            val r = size.width * 0.58f
            drawCircle(Brush.radialGradient(0.70f to Color.Black.copy(alpha = 0.6f), 1f to Color.Transparent, center = at, radius = r), r, at)
        }
        Image(painterResource(R.drawable.knob), contentDescription = null, modifier = Modifier.fillMaxSize())
        StationCap(station, Modifier.fillMaxSize(CAP))
        Canvas(Modifier.fillMaxSize()) {
            val a = angle.value / 180f * PI.toFloat()
            val at = Offset(center.x + cos(a) * size.width / 2f * DOT, center.y + sin(a) * size.width / 2f * DOT)
            val r = size.width * 0.0135f
            drawCircle(Color.Black.copy(alpha = 0.55f), r * 1.25f, at + Offset(0f, r * 0.12f))
            drawCircle(Brush.radialGradient(listOf(colors.needle, Color(0xFF9E1F10)), at - Offset(r * 0.3f, r * 0.4f), r * 1.6f), r, at)
            drawCircle(Color.White.copy(alpha = 0.55f), r * 0.24f, at - Offset(r * 0.34f, r * 0.4f))
        }
    }
}

private fun degrees(v: Offset): Float = atan2(v.y, v.x) / PI.toFloat() * 180f

/** Round plate with the logo, recessed into the knob. */
@Composable
fun StationCap(station: RadioStation, modifier: Modifier = Modifier) {
    val art = rememberStationArt(station)
    Box(
        modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(stationTileColor(station))
            .drawWithContent {
                drawContent()
                // Shade of the rim, darker from above, and a faint gloss
                drawCircle(
                    Brush.radialGradient(
                        0.86f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.55f),
                        center = center + Offset(0f, size.height * 0.018f), radius = size.width / 2f
                    )
                )
                drawCircle(
                    Brush.verticalGradient(0f to Color.White.copy(alpha = 0.10f), 0.42f to Color.Transparent)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Wide wordmarks are enlarged and centered so they span the circle instead of
        // floating small in the middle; square logos fill it edge to edge.
        Image(
            painter = painterResource(id = station.iconResId),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val scale = art?.circleScale() ?: 0.78f
                    scaleX = scale
                    scaleY = scale
                    if (art != null) {
                        translationX = (0.5f - art.centerX) * size.width * scale
                        translationY = (0.5f - art.centerY) * size.height * scale
                    }
                }
        )
    }
}
