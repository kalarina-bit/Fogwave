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
     * Prints names under the scale without overlaps. Names go in the given [order] and each takes the free place
     * nearest to its frequency; one that would have to move further than [reach] is left out (null), only its dot
     * stays on the scale. [tuned] is always printed, in place of the names under it, and moves nobody else.
     * Takes the wished centres and the widths.
     */
    fun layout(
        centers: List<Float>, widths: List<Float>, order: List<Int>, tuned: Int?,
        total: Float, rows: Int, gap: Float, reach: Float
    ): List<Slot?> {
        val slots = arrayOfNulls<Slot>(centers.size)
        fun last(i: Int) = (total - widths[i]).coerceAtLeast(0f)
        fun wished(i: Int) = (centers[i] - widths[i] / 2f).coerceIn(0f, last(i))
        fun row(row: Int) = slots.indices.filter { slots[it]?.row == row }
        fun clash(i: Int, left: Float, other: Int): Boolean {
            val taken = slots[other]!!.left
            return left < taken + widths[other] + gap - 0.01f && taken < left + widths[i] + gap - 0.01f
        }

        order.forEach { i ->
            val wish = wished(i)
            slots[i] = (0 until rows).mapNotNull { r ->
                val others = row(r)
                val places = listOf(wish) + others.flatMap {
                    val taken = slots[it]!!.left
                    listOf(taken - gap - widths[i], taken + widths[it] + gap)
                }
                places.filter { x -> x in 0f..last(i) && abs(x - wish) <= reach && others.none { clash(i, x, it) } }
                    .minByOrNull { abs(it - wish) }
                    ?.let { Slot(it, r) to others.size }
            }.minWithOrNull(compareBy({ abs(it.first.left - wish) }, { it.second }))?.first
        }
        if (tuned != null && slots[tuned] == null) {
            val left = wished(tuned)
            val r = (0 until rows).minBy { r -> row(r).count { clash(tuned, left, it) } }
            row(r).filter { clash(tuned, left, it) }.forEach { slots[it] = null }
            slots[tuned] = Slot(left, r)
        }
        return slots.toList()
    }

    data class Slot(val left: Float, val row: Int)
}
