package cc.skysparkle.fogwave.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cc.skysparkle.fogwave.R
import cc.skysparkle.fogwave.ui.theme.LocalGeoColors

private val MastAlignment = BiasAlignment(0f, -1f)

/** The picture is enlarged from its left edge: that puts the mast to the right of the frequency. */
private const val ZOOM = 1.38f
private val ZoomOrigin = TransformOrigin(0f, 0.09f)

/**
 * Radio mast above a foggy forest. Its red lamps breathe slowly while a station is [onAir] and only
 * glimmer otherwise. [animate] is turned off while the home screen is covered, so the hidden picture
 * does not keep drawing. [visibility] is read in the draw phase (0 = gone, 1 = fully shown) so
 * scrolling never recomposes it. [mastAside] moves the mast to the right, clear of the frequency.
 */
@Composable
fun HomeBackdrop(
    tint: Color,
    modifier: Modifier = Modifier,
    onAir: Boolean = false,
    animate: Boolean = true,
    height: Dp = 420.dp,
    mastAside: Boolean = false,
    visibility: () -> Float = { 1f }
) {
    val background = LocalGeoColors.current.background
    val lamps = if (onAir && animate) lampPulse() else remember(onAir) { mutableFloatStateOf(if (onAir) 0.85f else 0.3f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clipToBounds()
            .graphicsLayer { alpha = visibility().coerceIn(0f, 1f) }
            // Everything (photo and fog) melts into the page instead of ending at a hard edge.
            .fadeOutBottom(from = 0.5f)
    ) {
        Image(
            painter = painterResource(R.drawable.bg_mast),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = MastAlignment,
            colorFilter = ColorFilter.tint(lerp(Color.White, tint, 0.45f), BlendMode.Modulate),
            alpha = 0.82f,
            modifier = Modifier.fillMaxSize().zoomed(mastAside)
        )
        Image(
            painter = painterResource(R.drawable.mast_light),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = MastAlignment,
            modifier = Modifier
                .fillMaxSize()
                .zoomed(mastAside)
                .graphicsLayer { alpha = lamps.value; blendMode = BlendMode.Plus }
        )
        FogLayer(tint = tint, intensity = 0.22f, animate = animate, modifier = Modifier.fillMaxSize())
        // Darker top keeps the header readable over the sky.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to background.copy(alpha = 0.72f),
                        0.30f to background.copy(alpha = 0.10f),
                        0.62f to background.copy(alpha = 0.25f)
                    )
                )
        )
    }
}

private fun Modifier.zoomed(on: Boolean) =
    if (on) graphicsLayer { scaleX = ZOOM; scaleY = ZOOM; transformOrigin = ZoomOrigin } else this

@Composable
private fun lampPulse(): State<Float> = rememberInfiniteTransition(label = "mast").animateFloat(
    initialValue = 0.25f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(1_600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    label = "mast_lamps"
)
