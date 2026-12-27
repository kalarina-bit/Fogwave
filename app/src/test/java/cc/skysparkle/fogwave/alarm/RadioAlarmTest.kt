package cc.skysparkle.fogwave.alarm

import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RadioAlarmTest {
  private val zone = TimeZone.getTimeZone("Europe/Vilnius")

  private fun at(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
    Calendar.getInstance(zone).apply { clear(); set(year, month - 1, day, hour, minute) }.timeInMillis

  // 27 December 2026 is a Sunday
  private val sunday = at(2026, 12, 27, 12, 0)

  @Test
  fun oneTimeAlarmRingsTodayOrTomorrow() {
    assertEquals(at(2026, 12, 27, 18, 30), RadioAlarm(true, 18, 30).nextRing(sunday, zone))
    assertEquals(at(2026, 12, 28, 7, 0), RadioAlarm(true, 7, 0).nextRing(sunday, zone))
    assertEquals(at(2026, 12, 28, 12, 0), RadioAlarm(true, 12, 0).nextRing(sunday, zone))
  }

  @Test
  fun repeatingAlarmWaitsForItsDay() {
    val friday = RadioAlarm(true, 7, 0, setOf(Calendar.FRIDAY))
    assertEquals(at(2027, 1, 1, 7, 0), friday.nextRing(sunday, zone))
    val sundays = RadioAlarm(true, 7, 0, setOf(Calendar.SUNDAY))
    assertEquals(at(2027, 1, 3, 7, 0), sundays.nextRing(sunday, zone))
  }

  @Test
  fun hourStaysTheSameWhenTheClockChanges() {
    // Clocks go forward in the night of 28 March 2027 and back in the night of 31 October 2027
    assertEquals(at(2027, 3, 28, 7, 0), RadioAlarm(true, 7, 0).nextRing(at(2027, 3, 27, 12, 0), zone))
    assertEquals(at(2027, 10, 31, 7, 0), RadioAlarm(true, 7, 0).nextRing(at(2027, 10, 30, 12, 0), zone))
    // 03:30 does not exist in the spring night; the day after it is asked for exactly again
    val skipped = RadioAlarm(true, 3, 30, setOf(Calendar.MONDAY))
    assertEquals(at(2027, 3, 29, 3, 30), skipped.nextRing(at(2027, 3, 27, 12, 0), zone))
  }

  @Test
  fun alarmSurvivesARestart() {
    val alarm = RadioAlarm(true, 6, 45, setOf(Calendar.MONDAY, Calendar.FRIDAY), "lrt")
    assertEquals(alarm, RadioAlarm.fromJson(alarm.toJson()))
    assertEquals(RadioAlarm(), RadioAlarm.fromJson(null))
    assertEquals(RadioAlarm(), RadioAlarm.fromJson("broken"))
    assertEquals(23, RadioAlarm.fromJson("""{"hour": 99}""").hour)
  }
}
