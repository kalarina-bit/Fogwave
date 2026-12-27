package cc.skysparkle.fogwave.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import cc.skysparkle.fogwave.ui.theme.GeoColors
import cc.skysparkle.fogwave.ui.theme.LocalGeoColors
import kotlin.math.roundToInt

/** Corners of keys, cards and list rows, so the whole panel looks pressed from one tool. */
val KeyCorner = 11.dp
val PanelShape = RoundedCornerShape(16.dp)

private val TRAVEL = 4.dp

/**
 * A push key of the receiver. It stands above the panel, sinks when pressed and stays down while
 * [held], like the band switch of an old radio. A [lit] key is milk glass with a lamp behind it.
 */
@Composable
fun RadioKey(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    lit: Boolean = false,
    held: Boolean = false,
    enabled: Boolean = true,
    role: Role = Role.Button,
    onClickLabel: String? = null,
    minHeight: Dp = 48.dp,
    horizontalPadding: Dp = 16.dp,
    content: @Composable RowScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val down = keyDepth(interaction, held)
    KeyBody(
        depth = down,
        lit = lit,
        held = held,
        modifier = modifier
            .clip(RoundedCornerShape(KeyCorner))
            .clickable(
                interactionSource = interaction, indication = null, enabled = enabled,
                role = role, onClickLabel = onClickLabel, onClick = onClick
            )
            .alpha(if (enabled) 1f else 0.45f),
        minHeight = minHeight,
        horizontalPadding = horizontalPadding,
        content = content
    )
}

/** 0 = standing up, 1 = fully pressed. */
@Composable
fun keyDepth(interaction: MutableInteractionSource, held: Boolean): Float {
    val pressed by interaction.collectIsPressedAsState()
    val down by animateFloatAsState(
        targetValue = if (pressed) 1f else if (held) 0.75f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = if (pressed) Spring.StiffnessHigh else Spring.StiffnessMedium),
        label = "key"
    )
    return down
}

@Composable
fun KeyBody(
    depth: Float,
    lit: Boolean,
    held: Boolean,
    modifier: Modifier = Modifier,
    minHeight: Dp = 48.dp,
    horizontalPadding: Dp = 16.dp,
    content: @Composable RowScope.() -> Unit
) {
    val colors = LocalGeoColors.current
    Row(
        modifier = modifier
            .drawBehind { drawKey(colors, depth, lit, held) }
            .defaultMinSize(minWidth = 48.dp, minHeight = minHeight)
            .padding(horizontal = horizontalPadding)
            // The label moves with the cap; the space for the travel stays at the bottom
            .padding(bottom = TRAVEL)
            .offset { IntOffset(0, (TRAVEL.toPx() * depth).roundToInt()) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        content = content
    )
}

private fun DrawScope.drawKey(colors: GeoColors, depth: Float, lit: Boolean, held: Boolean) {
    val r = CornerRadius(KeyCorner.toPx())
    val travel = TRAVEL.toPx()
    val y = travel * depth
    val cap = Size(size.width, size.height - travel)
    val top = if (lit) lerp(colors.primary, Color.White, 0.35f) else lerp(colors.surfaceContainerHigh, Color.White, 0.07f)
    val bottom = if (lit) lerp(colors.primary, Color.Black, 0.10f) else lerp(colors.surfaceContainerHigh, Color.Black, 0.12f)
    val side = if (lit) lerp(colors.primary, Color.Black, 0.48f) else lerp(colors.surfaceContainerHigh, Color.Black, 0.55f)

    // The well the key moves in, then its side, then the cap
    drawRoundRect(Color.Black.copy(alpha = 0.45f), Offset(0f, travel * 0.5f), Size(size.width, size.height - travel * 0.5f), r)
    drawRoundRect(side, Offset(0f, y), Size(size.width, size.height - y), r)
    val shade = 1f - 0.22f * depth
    drawRoundRect(
        Brush.verticalGradient(listOf(shaded(top, shade), shaded(bottom, shade)), startY = y, endY = y + cap.height),
        Offset(0f, y), cap, r
    )
    if (lit) {
        // The bulb sits low behind the glass
        drawRoundRect(
            Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.55f * shade), Color.Transparent),
                center = Offset(size.width / 2f, y + cap.height * 0.72f),
                radius = maxOf(cap.width * 0.42f, cap.height * 0.9f)
            ),
            Offset(0f, y), cap, r
        )
    }
    // Light catches the upper edge
    val line = 1.dp.toPx()
    drawLine(
        Color.White.copy(alpha = (if (lit) 0.75f else 0.13f) * (1f - depth * 0.6f)),
        Offset(r.x * 0.8f, y + line / 2), Offset(size.width - r.x * 0.8f, y + line / 2), line
    )
    if (held && !lit) {
        // Pilot lamp of a key that is on
        val w = 22.dp.toPx()
        val h = 2.5.dp.toPx()
        val x = (size.width - w) / 2f
        val ly = y + 5.dp.toPx()
        drawRoundRect(
            Brush.radialGradient(
                listOf(colors.primary.copy(alpha = 0.28f), Color.Transparent),
                center = Offset(size.width / 2f, ly), radius = 34.dp.toPx()
            ),
            Offset(0f, y), cap, r
        )
        drawRoundRect(colors.primary, Offset(x, ly), Size(w, h), CornerRadius(h / 2))
    }
}

private fun shaded(color: Color, k: Float) = Color(color.red * k, color.green * k, color.blue * k, color.alpha)
