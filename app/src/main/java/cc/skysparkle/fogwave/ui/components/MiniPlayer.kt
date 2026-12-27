package cc.skysparkle.fogwave.ui.components

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import cc.skysparkle.fogwave.R
import cc.skysparkle.fogwave.data.model.RadioStation
import cc.skysparkle.fogwave.player.PlayerState
import cc.skysparkle.fogwave.ui.theme.LocalGeoColors
import kotlin.math.roundToInt

private val TABLET_BREAKPOINT_DP = 600.dp
private val TABLET_MINI_PLAYER_MAX_WIDTH_DP = 640.dp

@Composable
fun MiniPlayer(
    station: RadioStation?,
    playerState: PlayerState,
    trackTitle: String?,
    onTogglePlay: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    onHide: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (station == null) return

    val colors = LocalGeoColors.current
    val isPlaying = playerState is PlayerState.Playing
    val isConnecting = playerState is PlayerState.Connecting
    val isError = playerState is PlayerState.Error

    val subText = when {
        isError -> playerState.message
        isConnecting -> stringResource(R.string.player_connecting)
        isPlaying && trackTitle != null -> trackTitle
        else -> stationDescription(station)
    }

    val density = LocalDensity.current
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }
    val dismissThresholdPx = with(density) { 44.dp.toPx() }
    val flingVelocityThresholdPx = with(density) { 1200.dp.toPx() }
    val hideTargetPx = with(density) { 160.dp.toPx() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        val isTablet = maxWidth > TABLET_BREAKPOINT_DP

        Box(
            modifier = (if (isTablet) Modifier.widthIn(max = TABLET_MINI_PLAYER_MAX_WIDTH_DP) else Modifier.fillMaxWidth())
                .offset { IntOffset(0, dragOffsetPx.roundToInt()) }
                .graphicsLayer {
                    alpha = 1f - (dragOffsetPx / hideTargetPx).coerceIn(0f, 1f)
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, PanelShape)
                    .clip(PanelShape)
                    .background(Brush.verticalGradient(listOf(lerp(colors.surfaceContainerHigh, Color.White, 0.05f), colors.surfaceContainer)))
                    .border(1.dp, colors.outlineVariant, PanelShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true)
                    ) {
                        onOpenNowPlaying()
                    }
                    .draggable(
                        orientation = Orientation.Vertical,
                        state = rememberDraggableState { delta ->
                            dragOffsetPx = (dragOffsetPx + delta).coerceAtLeast(0f)
                        },
                        onDragStopped = { velocity ->
                            val shouldHide =
                                dragOffsetPx > dismissThresholdPx || velocity > flingVelocityThresholdPx
                            if (shouldHide) {
                                animate(
                                    initialValue = dragOffsetPx,
                                    targetValue = hideTargetPx,
                                    initialVelocity = velocity,
                                    animationSpec = tween(
                                        durationMillis = 180,
                                        easing = FastOutLinearInEasing
                                    )
                                ) { value, _ -> dragOffsetPx = value }
                                onHide()
                                dragOffsetPx = 0f
                            } else {
                                animate(
                                    initialValue = dragOffsetPx,
                                    targetValue = 0f,
                                    initialVelocity = velocity,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                ) { value, _ -> dragOffsetPx = value }
                            }
                        }
                    )
                    .padding(start = 9.dp, end = 9.dp, top = 9.dp, bottom = 9.dp)
                    .testTag("mini_player"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StationThumb(station = station, size = 50.dp)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = station.name,
                        style = MaterialTheme.typography.titleMedium.copy(color = colors.deepPurple),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (isError) colors.redFavorite else colors.onSurfaceVariant
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                MagicEye(state = playerState, size = 34.dp)

                RadioKey(
                    onClick = onTogglePlay,
                    lit = true,
                    minHeight = 50.dp,
                    horizontalPadding = 14.dp,
                    modifier = Modifier.testTag("mini_play_btn")
                ) {
                    if (isConnecting) {
                        val connecting = stringResource(R.string.player_connecting)
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(22.dp)
                                .semantics { contentDescription = connecting },
                            color = colors.onAccentLavender,
                            strokeWidth = 2.dp
                        )
                    } else {
                        AppIcon(
                            resId = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play,
                            contentDescription = stringResource(if (isPlaying) R.string.pause_content_desc else R.string.play_content_desc),
                            tint = colors.onAccentLavender,
                            size = 24.dp
                        )
                    }
                }
            }
        }
    }
}
