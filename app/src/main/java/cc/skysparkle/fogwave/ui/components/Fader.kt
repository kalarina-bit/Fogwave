package cc.skysparkle.fogwave.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.dp
import cc.skysparkle.fogwave.ui.theme.LocalGeoColors
import kotlin.math.abs
import kotlin.math.roundToInt

/** A fader of a mixing desk: a slot with marks and a cap that slides along it. Catches at zero. */
@Composable
fun Fader(
    value: Int,
    range: IntRange,
    enabled: Boolean,
    label: String,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalGeoColors.current
    val change by rememberUpdatedState(onChange)
    val span = (range.last - range.first).coerceAtLeast(1)

    fun valueAt(y: Float, height: Float, half: Float): Int {
        val k = 1f - ((y - half) / (height - 2 * half)).coerceIn(0f, 1f)
        val v = range.first + (k * span).roundToInt()
        return if (0 in range && abs(v) < span * 0.025f) 0 else v
    }

    Canvas(
        modifier
            .semantics {
                contentDescription = label
                progressBarRangeInfo = ProgressBarRangeInfo(value.toFloat(), range.first.toFloat()..range.last.toFloat())
                if (enabled) setProgress { change(it.roundToInt().coerceIn(range)); true } else disabled()
            }
            .pointerInput(enabled, range) {
                if (!enabled) return@pointerInput
                val half = CAP_HEIGHT.toPx() / 2
                detectVerticalDragGestures { event, _ ->
                    event.consume()
                    change(valueAt(event.position.y, size.height.toFloat(), half))
                }
            }
            .pointerInput(enabled, range) {
                if (!enabled) return@pointerInput
                val half = CAP_HEIGHT.toPx() / 2
                detectTapGestures { change(valueAt(it.y, size.height.toFloat(), half)) }
            }
    ) {
        val capW = 34.dp.toPx().coerceAtMost(size.width * 0.8f)
        val capH = CAP_HEIGHT.toPx()
        val top = capH / 2
        val run = size.height - capH
        val slot = 5.dp.toPx()
        val cx = size.width / 2
        fun y(v: Float) = top + run * (1f - (v - range.first) / span)

        for (i in 0..10) {
            val at = top + run * i / 10f
            val w = (if (i % 5 == 0) 26 else 16).dp.toPx().coerceAtMost(size.width * 0.7f)
            drawRect(colors.onSurfaceVariant.copy(alpha = if (i % 5 == 0) 0.55f else 0.26f), Offset(cx - w / 2, at), Size(w, 1.dp.toPx()))
        }
        drawRoundRect(Color.Black, Offset(cx - slot / 2, 0f), Size(slot, size.height), CornerRadius(slot / 2))
        drawRoundRect(Color.White.copy(alpha = 0.10f), Offset(cx + slot / 2 - 1f, 2f), Size(1.dp.toPx(), size.height - 4f))
        // Lit part of the slot between zero and the cap
        val zero = y(0f.coerceIn(range.first.toFloat(), range.last.toFloat()))
        val at = y(value.toFloat())
        drawRect(colors.primary.copy(alpha = 0.85f), Offset(cx - slot / 4, minOf(zero, at)), Size(slot / 2, abs(zero - at)))

        val left = cx - capW / 2
        val capTop = at - capH / 2
        val r = CornerRadius(5.dp.toPx())
        drawRoundRect(Color.Black.copy(alpha = 0.5f), Offset(left - 1f, capTop + 4.dp.toPx()), Size(capW + 2f, capH), r)
        val face = lerp(colors.surfaceContainerHigh, Color.White, 0.16f)
        drawRoundRect(
            Brush.verticalGradient(
                0f to lerp(face, Color.White, 0.18f), 0.46f to lerp(face, Color.Black, 0.30f),
                0.54f to lerp(face, Color.White, 0.10f), 1f to lerp(face, Color.Black, 0.45f),
                startY = capTop, endY = capTop + capH
            ),
            Offset(left, capTop), Size(capW, capH), r
        )
        drawRect(colors.primary, Offset(left + 3.dp.toPx(), at - 1.dp.toPx()), Size(capW - 6.dp.toPx(), 2.dp.toPx()))
    }
}

private val CAP_HEIGHT = 24.dp
