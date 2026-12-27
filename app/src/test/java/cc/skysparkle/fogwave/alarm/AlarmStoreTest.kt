package cc.skysparkle.fogwave.alarm

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import cc.skysparkle.fogwave.player.FogwavePlaybackService
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlarmManager

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AlarmStoreTest {
  private val context: Context = ApplicationProvider.getApplicationContext()
  private val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
  private val weekdays = setOf(Calendar.MONDAY, Calendar.TUESDAY)

  @Before
  fun allowAlarms() {
    ShadowAlarmManager.setCanScheduleExactAlarms(true)
    AlarmStore.set(context, RadioAlarm())
    AlarmStore.takeRing()
  }

  @Test
  fun switchingOnAndOffReachesTheSystem() {
    AlarmStore.set(context, RadioAlarm(true, 7, 30, weekdays, "lrt"))
    assertEquals(AlarmStore.alarm.value.nextRing(System.currentTimeMillis()), manager.nextAlarmClock.triggerTime)
    AlarmStore.set(context, AlarmStore.alarm.value.copy(enabled = false))
    assertNull(manager.nextAlarmClock)
  }

  @Test
  fun nothingIsSetWithoutThePermission() {
    ShadowAlarmManager.setCanScheduleExactAlarms(false)
    AlarmStore.set(context, RadioAlarm(true, 7, 30))
    assertFalse(AlarmStore.canRing(context))
    assertNull(manager.nextAlarmClock)
  }

  @Test
  fun ringStartsTheRadioAndEndsAOneTimeAlarm() {
    AlarmStore.set(context, RadioAlarm(true, 7, 30, stationId = "lrt"))
    AlarmReceiver().onReceive(context, Intent(AlarmReceiver.ACTION_RING))

    val started = shadowOf(context as android.app.Application).nextStartedService
    assertEquals(FogwavePlaybackService.ACTION_ALARM, started.action)
    assertEquals("lrt", started.getStringExtra(FogwavePlaybackService.EXTRA_STATION))
    assertFalse(AlarmStore.alarm.value.enabled)
    assertNull(manager.nextAlarmClock)
    // The service may ring once for it, not again
    assertTrue(AlarmStore.takeRing())
    assertFalse(AlarmStore.takeRing())
  }

  @Test
  fun repeatingAlarmIsSetForItsNextDay() {
    AlarmStore.set(context, RadioAlarm(true, 7, 30, weekdays, "lrt"))
    AlarmReceiver().onReceive(context, Intent(AlarmReceiver.ACTION_RING))
    assertTrue(AlarmStore.alarm.value.enabled)
    assertTrue(manager.nextAlarmClock.triggerTime > System.currentTimeMillis())
  }

  @Test
  fun snoozeRingsAgainSoonAndLeavesTheAlarmAlone() {
    val tomorrow = RadioAlarm(true, 7, 30, weekdays, "lrt")
    AlarmStore.set(context, tomorrow)
    AlarmStore.snooze(context)
    val left = manager.nextAlarmClock.triggerTime - System.currentTimeMillis()
    assertTrue("$left", left in 1..AlarmStore.SNOOZE_MINUTES * 60_000L)

    AlarmReceiver().onReceive(context, Intent(AlarmReceiver.ACTION_RING))
    assertEquals(tomorrow, AlarmStore.alarm.value)
    assertEquals(tomorrow.nextRing(System.currentTimeMillis()), manager.nextAlarmClock.triggerTime)
  }

  @Test
  fun restartOfThePhoneSetsTheAlarmAgain() {
    AlarmStore.set(context, RadioAlarm(true, 7, 30, weekdays, "lrt"))
    shadowOf(manager).scheduledAlarms.toList().forEach { manager.cancel(it.operation!!) }
    assertNull(manager.nextAlarmClock)
    AlarmReceiver().onReceive(context, Intent(Intent.ACTION_BOOT_COMPLETED))
    assertEquals(AlarmStore.alarm.value.nextRing(System.currentTimeMillis()), manager.nextAlarmClock.triggerTime)
  }
}
