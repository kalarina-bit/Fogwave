package cc.skysparkle.fogwave.player

import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Stops the radio after a while. The service counts and fades, the screens only read and set it. */
object SleepTimer {
    val CHOICES = listOf(15, 30, 45, 60, 90)
    const val STEP_MINUTES = 10

    /** The sound goes down during the last half a minute instead of being cut off. */
    const val FADE_MS = 30_000L

    /** Moment to stop at, in elapsed realtime; null when the timer is off. */
    private val _endsAt = MutableStateFlow<Long?>(null)
    val endsAt: StateFlow<Long?> = _endsAt.asStateFlow()

    fun start(minutes: Int) {
        _endsAt.value = SystemClock.elapsedRealtime() + minutes * 60_000L
    }

    fun extend() {
        _endsAt.value = _endsAt.value?.let { it + STEP_MINUTES * 60_000L }
    }

    fun cancel() {
        _endsAt.value = null
    }

    /** Loudness for the time that is left: full until the fade begins, then evenly down to zero. */
    internal fun volumeFor(leftMs: Long): Float = (leftMs / FADE_MS.toFloat()).coerceIn(0f, 1f)
}

/** «1:05:09» or «14:59». */
fun formatLeft(ms: Long): String {
    val s = (ms.coerceAtLeast(0) + 999) / 1000
    val h = s / 3600
    val m = s % 3600 / 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s % 60) else "%d:%02d".format(m, s % 60)
}
