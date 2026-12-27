package cc.skysparkle.fogwave.alarm

import androidx.compose.runtime.Immutable
import java.util.Calendar
import java.util.TimeZone
import org.json.JSONArray
import org.json.JSONObject

/** The clock radio: rings at [hour]:[minute] with [stationId]. [days] are Calendar.MONDAY and so on, empty for once. */
@Immutable
data class RadioAlarm(
    val enabled: Boolean = false,
    val hour: Int = 7,
    val minute: Int = 0,
    val days: Set<Int> = emptySet(),
    val stationId: String? = null
) {
    /** The next moment to ring strictly after [now], in the clock of [zone]. */
    fun nextRing(now: Long, zone: TimeZone = TimeZone.getDefault()): Long {
        val c = Calendar.getInstance(zone)
        c.timeInMillis = now
        c.set(Calendar.HOUR_OF_DAY, hour)
        c.set(Calendar.MINUTE, minute)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        // Eight steps: today may already be over and be the only chosen day of the week
        repeat(8) {
            if (c.timeInMillis > now && (days.isEmpty() || c.get(Calendar.DAY_OF_WEEK) in days)) return c.timeInMillis
            c.add(Calendar.DAY_OF_MONTH, 1)
            // A spring night can skip the hour; the next day gets the asked one again
            c.set(Calendar.HOUR_OF_DAY, hour)
            c.set(Calendar.MINUTE, minute)
        }
        return c.timeInMillis
    }

    fun toJson(): String = JSONObject()
        .put("enabled", enabled).put("hour", hour).put("minute", minute)
        .put("days", JSONArray(days.sorted())).put("station", stationId ?: JSONObject.NULL)
        .toString()

    companion object {
        fun fromJson(raw: String?): RadioAlarm {
            val o = raw?.let { runCatching { JSONObject(it) }.getOrNull() } ?: return RadioAlarm()
            val days = o.optJSONArray("days")
            return RadioAlarm(
                enabled = o.optBoolean("enabled"),
                hour = o.optInt("hour", 7).coerceIn(0, 23),
                minute = o.optInt("minute").coerceIn(0, 59),
                days = (0 until (days?.length() ?: 0)).map { days!!.optInt(it) }.filterTo(HashSet()) { it in 1..7 },
                stationId = if (o.isNull("station")) null else o.optString("station")
            )
        }
    }
}
