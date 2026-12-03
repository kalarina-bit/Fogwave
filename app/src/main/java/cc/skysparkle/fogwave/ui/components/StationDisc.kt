package cc.skysparkle.fogwave.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cc.skysparkle.fogwave.data.model.RadioStation
import cc.skysparkle.fogwave.ui.theme.AppThemeState
import cc.skysparkle.fogwave.ui.theme.LocalGeoColors
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private const val ARC_SWEEP = 280f
private const val TURN_MILLIS = 14_000

/**
 * Round station artwork wrapped in a ring in the station's own color. Live radio has no track
 * progress, so the arc slowly circles while the station plays and rests where it was when it stops.
 */
@Composable
fun StationDisc(
    station: RadioStation,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    ringWidth: Dp = 4.dp,
    ringGap: Dp = 10.dp,
    glow: Boolean = true
) {
    val colors = LocalGeoColors.current
    val art = rememberStationArt(station)
    val accent by animateColorAsState(
        targetValue = art.takeIf { AppThemeState.stationFog }.accentOr(colors.primary),
        animationSpec = tween(600),
        label = "disc_accent"
    )
    val rotation = remember { Animatable(0f) }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            rotation.snapTo(rotation.value % 360f)
            rotation.animateTo(
                targetValue = rotation.value + 360f,
                animationSpec = tween(TURN_MILLIS, easing = LinearEasing)
            )
        }
    }

    Box(modifier = modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = ringWidth.toPx()
            val radius = min(size.width, size.height) / 2f - stroke
            val topLeft = Offset(center.x - radius, center.y - radius)
            val arcSize = Size(radius * 2, radius * 2)

            if (glow) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.28f), Color.Transparent),
                        center = center,
                        radius = radius * 1.25f
                    ),
                    radius = radius * 1.25f,
                    center = center
                )
            }

            drawCircle(
                color = colors.outlineVariant,
                radius = radius,
                center = center,
                style = Stroke(width = stroke)
            )

            val start = -90f + rotation.value
            drawArc(
                color = accent,
                startAngle = start,
                sweepAngle = ARC_SWEEP,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            val end = Math.toRadians((start + ARC_SWEEP).toDouble())
            val knob = Offset(
                center.x + radius * cos(end).toFloat(),
                center.y + radius * sin(end).toFloat()
            )
            drawCircle(color = accent, radius = stroke * 1.9f, center = knob)
            // A white accent would hide a white dot, so the dot turns dark on light accents
            drawCircle(color = if (accent.luminance() > 0.6f) colors.background else Color.White, radius = stroke * 0.8f, center = knob)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(ringWidth * 2 + ringGap)
                .clip(CircleShape)
                .background(stationTileColor(station))
                .border(1.dp, colors.outlineVariant, CircleShape),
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
}
