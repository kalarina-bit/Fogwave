package cc.skysparkle.fogwave.songs

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/** One song a station announced while it was playing. */
@Immutable
data class HeardSong(val title: String, val stationId: String, val heardAt: Long)

@Immutable
data class Songs(val history: List<HeardSong> = emptyList(), val saved: List<HeardSong> = emptyList()) {
    fun isSaved(title: String): Boolean = saved.any { it.title.equals(title, ignoreCase = true) }
}

/** What has been on air and what the listener kept. Stays on the phone, newest first. */
object SongLog {
    internal const val HISTORY_LIMIT = 100
    internal const val SAVED_LIMIT = 500
    private const val PREFS = "songs"
    private const val KEY_HISTORY = "history"
    private const val KEY_SAVED = "saved"

    private val _songs = MutableStateFlow(Songs())
    val songs: StateFlow<Songs> = _songs.asStateFlow()

    private var loaded = false

    fun load(context: Context) {
        if (loaded) return
        loaded = true
        val prefs = prefs(context)
        _songs.value = Songs(read(prefs.getString(KEY_HISTORY, null)), read(prefs.getString(KEY_SAVED, null)))
    }

    fun heard(context: Context, song: HeardSong) {
        load(context)
        val next = withHeard(_songs.value, song)
        if (next !== _songs.value) store(context, next)
    }

    fun toggleSaved(context: Context, song: HeardSong) {
        load(context)
        store(context, withToggled(_songs.value, song))
    }

    fun clearHistory(context: Context) {
        load(context)
        store(context, _songs.value.copy(history = emptyList()))
    }

    internal fun withHeard(songs: Songs, song: HeardSong): Songs {
        // Stations repeat the name of a song while it plays, and after every reconnect
        val last = songs.history.firstOrNull { it.stationId == song.stationId }
        if (last != null && last.title.equals(song.title, ignoreCase = true)) return songs
        return songs.copy(history = (listOf(song) + songs.history).take(HISTORY_LIMIT))
    }

    internal fun withToggled(songs: Songs, song: HeardSong): Songs =
        if (songs.isSaved(song.title)) {
            songs.copy(saved = songs.saved.filterNot { it.title.equals(song.title, ignoreCase = true) })
        } else {
            songs.copy(saved = (listOf(song) + songs.saved).take(SAVED_LIMIT))
        }

    internal fun write(list: List<HeardSong>): String = JSONArray().apply {
        list.forEach { put(JSONObject().put("title", it.title).put("station", it.stationId).put("at", it.heardAt)) }
    }.toString()

    internal fun read(raw: String?): List<HeardSong> {
        if (raw.isNullOrEmpty()) return emptyList()
        val array = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        return (0 until array.length()).mapNotNull { i ->
            val o = array.optJSONObject(i) ?: return@mapNotNull null
            val title = o.optString("title").takeIf { it.isNotBlank() } ?: return@mapNotNull null
            HeardSong(title, o.optString("station"), o.optLong("at"))
        }
    }

    private fun store(context: Context, songs: Songs) {
        _songs.value = songs
        prefs(context).edit {
            putString(KEY_HISTORY, write(songs.history))
            putString(KEY_SAVED, write(songs.saved))
        }
    }

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
