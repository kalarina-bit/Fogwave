package cc.skysparkle.fogwave.tuner

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import cc.skysparkle.fogwave.data.model.City
import cc.skysparkle.fogwave.data.repository.RadioRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DialScaleTest {
  private val stations = RadioRepository(ApplicationProvider.getApplicationContext<Context>()).stations

  private fun station(id: String) = stations.first { it.id == id }

  @Test
  fun positionAndFrequencyAreInverse() {
    listOf(87.0, 89.6, 100.1, 107.3, 108.5).forEach {
      assertEquals(it, DialScale.mhz(DialScale.position(it)), 0.001)
    }
    assertEquals(0f, DialScale.position(60.0))
    assertEquals(1f, DialScale.position(120.0))
  }

  @Test
  fun everyFrequencyIsOnTheScale() {
    stations.flatMap { it.frequencies }.forEach {
      assertTrue("${it.city} ${it.mhz}", it.mhz in DialScale.MIN_MHZ..DialScale.MAX_MHZ)
    }
  }

  @Test
  fun needleFindsTheClosestStationOfTheCity() {
    assertEquals("zip", DialScale.nearest(stations, City.VILNIUS, 100.3)?.id)
    assertEquals("rock", DialScale.nearest(stations, City.VILNIUS, 87.0)?.id)
    assertNull(DialScale.nearest(emptyList(), City.VILNIUS, 100.0))
  }

  @Test
  fun orderFollowsTheBandAndPutsOnlineStationsLast() {
    val order = DialScale.order(stations, City.VILNIUS)
    val onAir = order.mapNotNull { it.mhzIn(City.VILNIUS) }
    assertEquals(stations.size, order.size)
    assertEquals(onAir.sorted(), onAir)
    assertTrue(order.take(onAir.size).all { it.mhzIn(City.VILNIUS) != null })
  }

  @Test
  fun stationWithoutFrequencyHasNoPlaceOnTheDial() {
    assertNull(station("lr1").mhzIn(City.VILNIUS))
  }

  /** Every city, with each of its stations tuned in turn: (city, stations, widths, tuned, slots). */
  private fun prints(check: (String, List<Float>, Int?, List<DialScale.Slot?>) -> Unit) = City.entries.forEach { city ->
    val onAir = DialScale.order(stations, city).filter { it.mhzIn(city) != null }
    val widths = onAir.map { it.name.length * 6.2f }
    val order = onAir.indices.sortedBy { stations.indexOf(onAir[it]) }
    (listOf(null) + onAir.indices).forEach { tuned ->
      val centers = onAir.map { DialScale.position(it.mhzIn(city)!!) * 320f }
      check("$city, tuned to ${tuned?.let { onAir[it].name }}", widths, tuned, DialScale.layout(centers, widths, order, tuned, 320f, 3, 8f, 18f))
    }
  }

  @Test
  fun printedNamesDoNotOverlap() = prints { case, widths, _, slots ->
    (0 until 3).forEach { row ->
      val line = slots.indices.filter { slots[it]?.row == row }.sortedBy { slots[it]!!.left }
      line.zipWithNext { a, b -> assertTrue(case, slots[a]!!.left + widths[a] <= slots[b]!!.left + 0.01f) }
      line.forEach { assertTrue(case, slots[it]!!.left >= 0f && slots[it]!!.left + widths[it] <= 320.01f) }
    }
  }

  @Test
  fun theTunedStationIsAlwaysPrintedAndMovesNobody() {
    var quiet = emptyList<DialScale.Slot?>()
    prints { case, _, tuned, slots ->
      if (tuned == null) quiet = slots else {
        assertTrue(case, slots[tuned] != null)
        slots.indices.filter { it != tuned && slots[it] != null }.forEach { assertEquals(case, quiet[it], slots[it]) }
        assertTrue(case, slots.count { it != null } >= quiet.count { it != null } - 2)
      }
    }
  }

  @Test
  fun bigStationsKeepTheirNamesOnACrowdedDial() {
    val onAir = DialScale.order(stations, City.VILNIUS).filter { it.mhzIn(City.VILNIUS) != null }
    val order = onAir.indices.sortedBy { stations.indexOf(onAir[it]) }
    val slots = DialScale.layout(
      onAir.map { DialScale.position(it.mhzIn(City.VILNIUS)!!) * 320f }, onAir.map { it.name.length * 6.2f }, order, null, 320f, 3, 8f, 18f
    )
    listOf("zip", "powerhit", "rock", "relax", "lietus", "m1").forEach { id ->
      assertTrue(id, slots[onAir.indexOfFirst { it.id == id }] != null)
    }
  }
}
