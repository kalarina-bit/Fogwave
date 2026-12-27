package cc.skysparkle.fogwave.player

import android.os.SystemClock
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SleepTimerTest {
  @After fun off() = SleepTimer.cancel()

  @Test
  fun countsFromNowAndCanBeExtended() {
    val now = SystemClock.elapsedRealtime()
    SleepTimer.extend()
    assertNull(SleepTimer.endsAt.value)
    SleepTimer.start(30)
    assertEquals(now + 30 * 60_000L, SleepTimer.endsAt.value)
    SleepTimer.extend()
    assertEquals(now + 40 * 60_000L, SleepTimer.endsAt.value)
    SleepTimer.cancel()
    assertNull(SleepTimer.endsAt.value)
  }

  @Test
  fun soundFadesOnlyAtTheEnd() {
    assertEquals(1f, SleepTimer.volumeFor(10 * 60_000L))
    assertEquals(1f, SleepTimer.volumeFor(SleepTimer.FADE_MS))
    assertEquals(0.5f, SleepTimer.volumeFor(SleepTimer.FADE_MS / 2))
    assertEquals(0f, SleepTimer.volumeFor(0))
    assertEquals(0f, SleepTimer.volumeFor(-5))
  }

  @Test
  fun timeLeftIsReadable() {
    assertEquals("30:00", formatLeft(30 * 60_000L))
    assertEquals("0:01", formatLeft(1))
    assertEquals("0:00", formatLeft(-1))
    assertEquals("1:05:09", formatLeft((3600 + 5 * 60 + 9) * 1000L))
  }
}
