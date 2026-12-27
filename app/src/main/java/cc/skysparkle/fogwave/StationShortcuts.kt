package cc.skysparkle.fogwave

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.IconCompat
import cc.skysparkle.fogwave.data.model.RadioStation

/** Favorite stations in the menu of the app icon: a long press and a tap start the radio. */
object StationShortcuts {
    const val ACTION_PLAY = "cc.skysparkle.fogwave.PLAY"
    const val EXTRA_STATION = "station"
    private const val MAX = 4
    private const val SIDE = 216

    /** Reads pictures, so call it off the main thread. */
    fun update(context: Context, favorites: List<RadioStation>) {
        val shortcuts = favorites.take(MAX).mapIndexed { i, station ->
            ShortcutInfoCompat.Builder(context, station.id)
                .setShortLabel(station.name)
                .setIcon(IconCompat.createWithAdaptiveBitmap(icon(context, station)))
                .setRank(i)
                .setIntent(
                    Intent(context, MainActivity::class.java)
                        .setAction(ACTION_PLAY)
                        .putExtra(EXTRA_STATION, station.id)
                )
                .build()
        }
        // The system may refuse too frequent updates; the old menu stays then
        runCatching { ShortcutManagerCompat.setDynamicShortcuts(context, shortcuts) }
    }

    private fun icon(context: Context, station: RadioStation): Bitmap {
        val out = createBitmap(SIDE, SIDE)
        val canvas = Canvas(out)
        canvas.drawColor(if (station.lightBackdrop) Color.rgb(0xEC, 0xEA, 0xE2) else Color.rgb(0x1B, 0x1E, 0x1E))
        val logo = BitmapFactory.decodeResource(context.resources, station.iconResId) ?: return out
        // Launchers cut a third off an adaptive icon
        val inset = SIDE * 0.2f
        canvas.drawBitmap(logo, null, RectF(inset, inset, SIDE - inset, SIDE - inset), Paint(Paint.FILTER_BITMAP_FLAG))
        return out
    }
}
