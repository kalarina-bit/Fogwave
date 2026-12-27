package cc.skysparkle.fogwave.tuner

import cc.skysparkle.fogwave.data.model.City
import cc.skysparkle.fogwave.data.model.RadioStation
import kotlin.math.abs

/** Frequency of the station in [city] in MHz, null when it is not on FM there. */
fun RadioStation.mhzIn(city: City): Double? = frequencies.firstOrNull { it.city == city }?.mhz

/** The FM band as printed on the glass: positions run from 0 (left end) to 1 (right end). */
object DialScale {
    const val MIN_MHZ = 87.0
    const val MAX_MHZ = 108.5

    fun position(mhz: Double): Float = ((mhz - MIN_MHZ) / (MAX_MHZ - MIN_MHZ)).toFloat().coerceIn(0f, 1f)

    fun mhz(position: Float): Double = MIN_MHZ + position.coerceIn(0f, 1f) * (MAX_MHZ - MIN_MHZ)

    /** The station whose frequency in [city] is closest to [mhz]. */
    fun nearest(stations: List<RadioStation>, city: City, mhz: Double): RadioStation? =
        stations.filter { it.mhzIn(city) != null }.minByOrNull { abs(it.mhzIn(city)!! - mhz) }

    /** Left to right along the band, as the needle passes them; stations without FM in [city] come after. */
    fun order(stations: List<RadioStation>, city: City): List<RadioStation> =
        stations.sortedBy { it.mhzIn(city) ?: Double.MAX_VALUE }

    /** Cities that have at least one of [stations] on FM, in the order of the enum. */
    fun cities(stations: List<RadioStation>): List<City> =
        City.entries.filter { city -> stations.any { it.mhzIn(city) != null } }

    /**
     * Prints names under the scale without overlaps: neighbours on the band go to different lines.
     * Takes the wished centres (sorted) and the widths, returns the left edge and the line of each.
     */
    fun layout(centers: List<Float>, widths: List<Float>, total: Float, rows: Int, gap: Float): List<Slot> {
        val lefts = FloatArray(centers.size) { (centers[it] - widths[it] / 2f).coerceIn(0f, (total - widths[it]).coerceAtLeast(0f)) }
        val lines = List(rows) { mutableListOf<Int>() }
        val ends = FloatArray(rows) { Float.NEGATIVE_INFINITY }
        var last = -1
        centers.indices.forEach { i ->
            // The line after the previous one first, so close stations step down like stairs
            val order = (1..rows).map { (last + it).mod(rows) }
            val row = order.firstOrNull { ends[it] + gap <= lefts[i] } ?: order.minBy { ends[it] }
            lefts[i] = maxOf(lefts[i], ends[row] + gap)
            ends[row] = lefts[i] + widths[i]
            lines[row] += i
            last = row
        }
        // Names pushed over the right edge move back and push their neighbours to the left
        lines.forEach { line ->
            var limit = total
            line.asReversed().forEach { i ->
                lefts[i] = minOf(lefts[i], limit - widths[i]).coerceAtLeast(0f)
                limit = lefts[i] - gap
            }
        }
        return centers.indices.map { i -> Slot(lefts[i], lines.indexOfFirst { i in it }) }
    }

    data class Slot(val left: Float, val row: Int)
}
