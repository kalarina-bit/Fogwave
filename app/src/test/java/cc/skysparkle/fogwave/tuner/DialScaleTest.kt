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

  @Test
  fun printedNamesDoNotOverlap() {
    City.entries.forEach { city ->
      val onAir = DialScale.order(stations, city).filter { it.mhzIn(city) != null }
      val widths = onAir.map { it.name.length * 7f }
      val slots = DialScale.layout(onAir.map { DialScale.position(it.mhzIn(city)!!) * 320f }, widths, 320f, 3, 8f)
      (0 until 3).forEach { row ->
        val line = slots.indices.filter { slots[it].row == row }.sortedBy { slots[it].left }
        line.zipWithNext { a, b -> assertTrue("$city", slots[a].left + widths[a] <= slots[b].left + 0.01f) }
        line.forEach { assertTrue(slots[it].left >= 0f && slots[it].left + widths[it] <= 320.01f) }
      }
    }
  }
}
