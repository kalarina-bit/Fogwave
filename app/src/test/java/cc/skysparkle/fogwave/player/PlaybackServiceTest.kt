package cc.skysparkle.fogwave.player

import android.content.Context
import android.content.Intent
import android.os.Looper
import androidx.media3.common.C
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.test.core.app.ApplicationProvider
import cc.skysparkle.fogwave.alarm.AlarmReceiver
import cc.skysparkle.fogwave.alarm.AlarmStore
import cc.skysparkle.fogwave.alarm.RadioAlarm
import cc.skysparkle.fogwave.data.model.City
import cc.skysparkle.fogwave.data.repository.RadioRepository
import cc.skysparkle.fogwave.songs.SongLog
import cc.skysparkle.fogwave.tuner.DialScale
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** The service itself: alarm, sleep timer, songs and the order of the stations. The network is never used. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PlaybackServiceTest {
  private val context: Context = ApplicationProvider.getApplicationContext()
  private val controller = Robolectric.buildService(FogwavePlaybackService::class.java)
  private lateinit var service: FogwavePlaybackService

  private fun <T> field(name: String): T {
    val f = FogwavePlaybackService::class.java.getDeclaredField(name).apply { isAccessible = true }
    @Suppress("UNCHECKED_CAST")
    return f.get(service) as T
  }

  private val player: ExoPlayer get() = field("player")
  private fun idle(ms: Long = 0) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
  private fun call(name: String, vararg args: Any) {
    FogwavePlaybackService::class.java.declaredMethods.first { it.name == name }.apply { isAccessible = true }.invoke(service, *args)
  }

  @Before
  fun start() {
    service = controller.create().get()
    idle()
  }

  @After
  fun stop() {
    SleepTimer.cancel()
    controller.destroy()
    AlarmStore.setRinging(false)
  }

  @Test
  fun alarmPlaysItsStationAtTheAlarmVolume() {
    AlarmStore.set(context, RadioAlarm(true, 7, 0, stationId = "lrt"))
    AlarmReceiver().onReceive(context, Intent(AlarmReceiver.ACTION_RING))
    service.onStartCommand(alarmIntent("lrt"), 0, 1)
    idle()

    assertTrue(AlarmStore.ringing.value)
    assertEquals("lrt", player.currentMediaItem?.mediaId)
    assertTrue(player.playWhenReady)
    assertEquals(C.USAGE_ALARM, player.audioAttributes.usage)
    assertTrue("starts quietly", player.volume < 0.3f)

    player.pause()
    idle()
    assertFalse(AlarmStore.ringing.value)
    assertEquals(C.USAGE_MEDIA, player.audioAttributes.usage)
    assertEquals(1f, player.volume)
  }

  @Test
  fun anotherAppCannotRing() {
    AlarmStore.takeRing()
    service.onStartCommand(alarmIntent("lrt"), 0, 1)
    idle()
    assertFalse(AlarmStore.ringing.value)
    assertNull(player.currentMediaItem)
  }

  @Test
  fun sleepTimerPausesTheRadio() {
    player.playWhenReady = true
    SleepTimer.start(15)
    idle(14 * 60_000L)
    assertTrue(player.playWhenReady)
    assertEquals(1f, player.volume)
    idle(45_000)
    assertTrue("fading", player.volume in 0.3f..0.7f)
    idle(16_000)
    assertFalse(player.playWhenReady)
    assertNull(SleepTimer.endsAt.value)
    assertEquals("loud again for the next time", 1f, player.volume)
  }

  @Test
  fun nextStationIsTheNextOneOnTheDial() {
    val order = DialScale.order(RadioRepository(context).stations, City.VILNIUS).map { it.id }
    call("switchStation", 1)
    idle()
    assertEquals(order.first(), player.currentMediaItem?.mediaId)
    call("switchStation", 1)
    idle()
    assertEquals(order[1], player.currentMediaItem?.mediaId)
    call("switchStation", -1)
    call("switchStation", -1)
    idle()
    assertEquals(order.last(), player.currentMediaItem?.mediaId)
  }

  @Test
  fun announcedSongsAreRemembered() {
    call("switchStation", 1)
    player.playWhenReady = true
    idle()
    val listener = field<Player.Listener>("resiliencePlayerListener")
    val name = player.currentMediaItem!!.mediaMetadata.title
    listener.onMediaMetadataChanged(MediaMetadata.Builder().setTitle(name).build())
    val before = SongLog.songs.value.history.size
    listener.onMediaMetadataChanged(MediaMetadata.Builder().setTitle("Antis - Zombiai").build())
    assertEquals(before + 1, SongLog.songs.value.history.size)
    assertEquals("Antis - Zombiai", SongLog.songs.value.history.first().title)
    assertEquals(player.currentMediaItem?.mediaId, SongLog.songs.value.history.first().stationId)
  }

  private fun alarmIntent(station: String) = Intent(context, FogwavePlaybackService::class.java)
    .setAction(FogwavePlaybackService.ACTION_ALARM)
    .putExtra(FogwavePlaybackService.EXTRA_STATION, station)
}
