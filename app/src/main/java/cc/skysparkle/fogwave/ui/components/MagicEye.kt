package cc.skysparkle.fogwave.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import cc.skysparkle.fogwave.R
import cc.skysparkle.fogwave.player.PlayerState
import cc.skysparkle.fogwave.ui.theme.LocalGeoColors

/** Dark wedge of the eye in degrees: wide open without a signal, almost closed on a station. */
private const val OPEN = 150f
private const val SEARCHING = 96f
private const val TUNED = 26f

/**
 * The tuning eye of a tube radio. Its green fan closes when the station is caught, sweeps while
 * the stream is connecting, trembles a little with the sound and turns red on an error.
 */
@Composable
fun MagicEye(state: PlayerState, size: Dp, modifier: Modifier = Modifier) {
    val colors = LocalGeoColors.current
    val playing = state is PlayerState.Playing
    val connecting = state is PlayerState.Connecting
    val error = state is PlayerState.Error

    val glow by animateFloatAsState(
        if (playing) 1f else if (connecting || error) 0.8f else 0.14f, tween(500), label = "eye_glow"
    )
    val phosphor by animateColorAsState(if (error) colors.needle else colors.eye, label = "eye_color")
    val wedge by animateFloatAsState(
        if (playing) TUNED else if (connecting) SEARCHING else OPEN,
        tween(700, easing = FastOutSlowInEasing), label = "eye_wedge"
    )
    val flutter = if (playing || connecting) rememberFlutter(connecting) else remember { mutableFloatStateOf(0f) }

    Box(modifier.size(size)) {
        Image(painterResource(R.drawable.eye), contentDescription = null, modifier = Modifier.fillMaxSize())
        Canvas(Modifier.fillMaxSize()) {
            val outer = this.size.minDimension * 0.385f
            val inner = this.size.minDimension * 0.150f
            val gap = (wedge + flutter.value).coerceIn(8f, 200f)
            val fan = Path().apply {
                fillType = PathFillType.EvenOdd
                val c = center
                // The dark wedge hangs down, the fan closes from both sides
                arcTo(Rect(c, outer), 90f + gap / 2f, 360f - gap, true)
                arcTo(Rect(c, inner), 90f - gap / 2f, -(360f - gap), false)
                close()
            }
            drawCircle(
                Brush.radialGradient(
                    listOf(phosphor.copy(alpha = 0.30f * glow), Color.Transparent), center, outer * 1.9f
                ), outer * 1.9f, blendMode = BlendMode.Plus
            )
            drawPath(
                fan,
                Brush.radialGradient(
                    0.35f to phosphor.copy(alpha = 0.55f * glow), 0.72f to phosphor.copy(alpha = glow),
                    1f to phosphor.copy(alpha = 0.72f * glow), center = center, radius = outer
                ),
                blendMode = BlendMode.Plus
            )
        }
    }
}

@Composable
private fun rememberFlutter(searching: Boolean): State<Float> {
    val transition = rememberInfiniteTransition(label = "eye")
    return if (searching) {
        transition.animateFloat(
            -46f, 46f, infiniteRepeatable(tween(620, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "eye_search"
        )
    } else {
        // Three uneven beats sound like speech and music rather than a metronome
        val a = transition.animateFloat(-5f, 7f, infiniteRepeatable(tween(430, easing = LinearEasing), RepeatMode.Reverse), label = "eye_a")
        val b = transition.animateFloat(-4f, 6f, infiniteRepeatable(tween(710, easing = LinearEasing), RepeatMode.Reverse), label = "eye_b")
        remember(a, b) { SumState(a, b) }
    }
}

private class SumState(private val a: State<Float>, private val b: State<Float>) : State<Float> {
    override val value: Float get() = a.value + b.value
}
