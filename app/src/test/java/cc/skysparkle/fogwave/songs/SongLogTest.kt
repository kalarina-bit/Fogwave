package cc.skysparkle.fogwave.songs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SongLogTest {
  private fun song(title: String, station: String = "zip", at: Long = 1L) = HeardSong(title, station, at)

  @Test
  fun newestSongComesFirst() {
    val songs = SongLog.withHeard(SongLog.withHeard(Songs(), song("One")), song("Two"))
    assertEquals(listOf("Two", "One"), songs.history.map { it.title })
  }

  @Test
  fun repeatedAnnouncementIsNotAnotherSong() {
    val songs = SongLog.withHeard(Songs(), song("One"))
    assertSame(songs, SongLog.withHeard(songs, song("ONE", at = 9L)))
    // Another station was on in between, this one still plays the same song
    val switched = SongLog.withHeard(songs, song("Two", "rock"))
    assertSame(switched, SongLog.withHeard(switched, song("One")))
  }

  @Test
  fun historyHasALimit() {
    var songs = Songs()
    repeat(SongLog.HISTORY_LIMIT + 20) { songs = SongLog.withHeard(songs, song("Song $it")) }
    assertEquals(SongLog.HISTORY_LIMIT, songs.history.size)
    assertEquals("Song ${SongLog.HISTORY_LIMIT + 19}", songs.history.first().title)
  }

  @Test
  fun savingTwiceRemovesTheSong() {
    val saved = SongLog.withToggled(Songs(), song("One"))
    assertTrue(saved.isSaved("one"))
    assertFalse(SongLog.withToggled(saved, song("ONE")).isSaved("One"))
  }

  @Test
  fun songsSurviveARestart() {
    val songs = listOf(song("Žemė – „Dainos“", at = 1_700_000_000_000), song("Two", "rock"))
    assertEquals(songs, SongLog.read(SongLog.write(songs)))
    assertEquals(emptyList<HeardSong>(), SongLog.read("not json"))
    assertEquals(emptyList<HeardSong>(), SongLog.read(null))
  }
}
