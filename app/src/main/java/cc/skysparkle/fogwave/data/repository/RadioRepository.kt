package cc.skysparkle.fogwave.data.repository

import android.content.Context
import androidx.core.content.edit
import cc.skysparkle.fogwave.R
import cc.skysparkle.fogwave.data.model.City
import cc.skysparkle.fogwave.data.model.FmFrequency
import cc.skysparkle.fogwave.data.model.Genre
import cc.skysparkle.fogwave.data.model.RadioStation
import cc.skysparkle.fogwave.tuner.DialScale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray

class RadioRepository(context: Context) {
    private val prefs = context.getSharedPreferences("fogwave_prefs", Context.MODE_PRIVATE)

    // FM frequencies: Lithuanian stations from the RRT broadcasting licence list (Vilnius, Kaunas,
    // Klaipėda), Latvian ones for Riga. Other towns are listed on each station's website.
    val stations: List<RadioStation> = listOf(
        RadioStation(
            id = "zip",
            name = "ZIP FM",
            descriptionRes = R.string.station_desc_zip,
            streamUrl = "https://stream4.radijas.lt/zipfm",
            iconResId = R.drawable.ic_station_zipfm,
            genres = listOf(Genre.HITS, Genre.POP, Genre.LITHUANIAN),
            bitrate = "MP3",
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 100.1),
                FmFrequency(City.KAUNAS, 104.1),
                FmFrequency(City.KLAIPEDA, 92.5)
            ),
            website = "https://www.zipfm.lt"
        ),
        RadioStation(
            id = "powerhit",
            name = "Power Hit Radio",
            descriptionRes = R.string.station_desc_powerhit,
            // Stable revma entry point: it redirects to a fresh node URL with a short-lived token.
            streamUrl = "https://stream.rcs.revma.com/f31w7e0fveuvv",
            iconResId = R.drawable.ic_station_powerhit,
            genres = listOf(Genre.DANCE, Genre.POP, Genre.HITS),
            bitrate = "AAC",
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 95.9),
                FmFrequency(City.KAUNAS, 91.0),
                FmFrequency(City.KLAIPEDA, 96.7)
            ),
            website = "https://powerhitradio.tv3.lt"
        ),
        RadioStation(
            id = "powerhitgold",
            name = "Power Hit Radio Gold",
            descriptionRes = R.string.station_desc_powerhitgold,
            streamUrl = "https://stream.rcs.revma.com/asdpz3qfbhuvv",
            iconResId = R.drawable.ic_station_powerhitgold,
            genres = listOf(Genre.DANCE, Genre.OLDIES, Genre.HITS),
            bitrate = "AAC",
            website = "https://powerhitradio.tv3.lt"
        ),
        RadioStation(
            id = "rock",
            name = "Rock FM",
            descriptionRes = R.string.station_desc_rock,
            streamUrl = "https://stream4.radijas.lt/rockfm",
            iconResId = R.drawable.ic_station_rockfm,
            genres = listOf(Genre.ROCK, Genre.LITHUANIAN),
            bitrate = "MP3",
            lightBackdrop = true,
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 87.8),
                FmFrequency(City.KAUNAS, 90.3),
                FmFrequency(City.KLAIPEDA, 100.2)
            ),
            website = "https://rockfm.lt"
        ),
        RadioStation(
            id = "relax",
            name = "Relax FM",
            descriptionRes = R.string.station_desc_relax,
            streamUrl = "https://stream4.radijas.lt/relaxfm",
            iconResId = R.drawable.ic_station_relaxfm,
            genres = listOf(Genre.EASY_LISTENING),
            bitrate = "MP3",
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 96.4),
                FmFrequency(City.KAUNAS, 98.5),
                FmFrequency(City.KLAIPEDA, 87.5)
            ),
            website = "https://www.relaxfm.lt"
        ),
        RadioStation(
            id = "lietus",
            name = "Lietus",
            descriptionRes = R.string.station_desc_lietus,
            streamUrl = "https://stream.m-1.fm/lietus/aacp64",
            iconResId = R.drawable.ic_station_lietus,
            genres = listOf(Genre.LITHUANIAN, Genre.POP),
            bitrate = "AAC 64 kbps",
            lightBackdrop = true,
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 103.1),
                FmFrequency(City.KAUNAS, 103.5),
                FmFrequency(City.KLAIPEDA, 103.7)
            ),
            website = "https://www.lietus.fm"
        ),
        RadioStation(
            id = "m1",
            name = "M-1",
            descriptionRes = R.string.station_desc_m1,
            streamUrl = "https://stream.m-1.fm/m1/aacp64",
            iconResId = R.drawable.ic_station_m1,
            genres = listOf(Genre.POP, Genre.HITS),
            bitrate = "AAC 64 kbps",
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 106.8),
                FmFrequency(City.KAUNAS, 106.6),
                FmFrequency(City.KLAIPEDA, 106.5)
            ),
            website = "https://www.m-1.fm"
        ),
        RadioStation(
            id = "plus",
            name = "M-1 Plius",
            descriptionRes = R.string.station_desc_plus,
            streamUrl = "https://radio.m-1.fm/m1plius/aacp64",
            iconResId = R.drawable.ic_station_m1plus,
            genres = listOf(Genre.POP, Genre.OLDIES),
            bitrate = "AAC 64 kbps",
            lightBackdrop = true,
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 106.2),
                FmFrequency(City.KAUNAS, 97.6),
                FmFrequency(City.KLAIPEDA, 98.3)
            ),
            website = "https://www.pliusas.fm"
        ),
        RadioStation(
            id = "goldfm",
            name = "Gold FM",
            descriptionRes = R.string.station_desc_goldfm,
            streamUrl = "https://stream.goldfm.lt/goldfm.aac",
            iconResId = R.drawable.ic_station_goldfm,
            genres = listOf(Genre.OLDIES, Genre.HITS, Genre.LITHUANIAN),
            bitrate = "AAC",
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 102.6),
                FmFrequency(City.KAUNAS, 104.5),
                FmFrequency(City.KLAIPEDA, 104.1)
            ),
            website = "https://goldfm.lt"
        ),
        RadioStation(
            id = "rc",
            name = "RC",
            descriptionRes = R.string.station_desc_rc,
            streamUrl = "https://stream1.rc.lt/rc128.mp3",
            iconResId = R.drawable.ic_station_rc,
            genres = listOf(Genre.HITS, Genre.LITHUANIAN),
            bitrate = "MP3 128 kbps",
            lightBackdrop = true,
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 89.6),
                FmFrequency(City.KAUNAS, 107.1),
                FmFrequency(City.KLAIPEDA, 101.5)
            ),
            website = "https://rc.lt"
        ),
        RadioStation(
            id = "lrt",
            name = "LRT Radijas",
            descriptionRes = R.string.station_desc_lrt,
            streamUrl = "https://lrt-cast.lrt.lt/lrt_radijas",
            iconResId = R.drawable.ic_station_lrt,
            genres = listOf(Genre.NEWS_TALK, Genre.LITHUANIAN),
            bitrate = "MP3",
            lightBackdrop = true,
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 89.0),
                FmFrequency(City.KAUNAS, 102.1),
                FmFrequency(City.KLAIPEDA, 102.8)
            ),
            website = "https://www.lrt.lt"
        ),
        RadioStation(
            id = "ziniu",
            name = "Žinių radijas",
            descriptionRes = R.string.station_desc_ziniu,
            streamUrl = "https://netradio.ziniur.lt/ziniur.mp3?n=975355",
            iconResId = R.drawable.ic_station_ziniu,
            genres = listOf(Genre.NEWS_TALK),
            bitrate = "MP3",
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 97.3),
                FmFrequency(City.KAUNAS, 104.9),
                FmFrequency(City.KLAIPEDA, 102.2)
            ),
            website = "https://www.ziniuradijas.lt"
        ),
        RadioStation(
            id = "lr1",
            name = "Latvijas Radio 1",
            descriptionRes = R.string.station_desc_lr1,
            streamUrl = "https://muste.latvijasradio.lv/shoutcast/mp4:lr1a.stream/playlist.m3u8",
            iconResId = R.drawable.ic_station_lr1,
            genres = listOf(Genre.NEWS_TALK),
            bitrate = "HLS",
            frequencies = listOf(FmFrequency(City.RIGA, 90.7)),
            website = "https://lr1.lsm.lv"
        ),
        RadioStation(
            id = "lr2",
            name = "Latvijas Radio 2",
            descriptionRes = R.string.station_desc_lr2,
            streamUrl = "https://muste.latvijasradio.lv/shoutcast/mp4:lr2a.stream/playlist.m3u8",
            iconResId = R.drawable.ic_station_lr2,
            genres = listOf(Genre.LATVIAN, Genre.POP),
            bitrate = "HLS",
            frequencies = listOf(FmFrequency(City.RIGA, 91.5)),
            website = "https://lr2.lsm.lv"
        )
    )

    private val stationIds: Set<String> = stations.mapTo(HashSet()) { it.id }

    private val _favoritesFlow = MutableStateFlow<Set<String>>(loadFavorites())
    val favoritesFlow: StateFlow<Set<String>> = _favoritesFlow.asStateFlow()

    private val _recentsFlow = MutableStateFlow<List<String>>(loadRecents())
    val recentsFlow: StateFlow<List<String>> = _recentsFlow.asStateFlow()

    /** Whose FM frequencies the dial shows. */
    private val _cityFlow = MutableStateFlow(loadCity())
    val cityFlow: StateFlow<City> = _cityFlow.asStateFlow()

    private fun loadCity(): City {
        val saved = prefs.getString("city", null)
        return City.entries.firstOrNull { it.name == saved } ?: City.VILNIUS
    }

    fun setCity(city: City) {
        _cityFlow.value = city
        prefs.edit { putString("city", city.name) }
    }

    /** Stations in the order of the dial. Read afresh: the service and the screens keep their own repository. */
    fun stationsAlongDial(): List<RadioStation> = DialScale.order(stations, loadCity())

    fun favoriteStations(): List<RadioStation> = loadFavorites().let { ids -> stations.filter { it.id in ids } }

    private val _seenFavoritesFlow = MutableStateFlow(loadSeenFavorites())
    val seenFavoritesFlow: StateFlow<Set<String>> = _seenFavoritesFlow.asStateFlow()

    private fun loadSeenFavorites(): Set<String> {
        prefs.getStringSet("seen_favorites", null)?.let { return it.toSet() }
        return loadFavorites()
    }

    fun markFavoritesSeen(ids: Set<String>) {
        val copy = ids.toSet()
        _seenFavoritesFlow.value = copy
        prefs.edit { putStringSet("seen_favorites", copy) }
    }

    fun getLastStationId(): String? {
        return prefs.getString("last_station_id", null)
    }

    fun setLastStationId(stationId: String) {
        prefs.edit { putString("last_station_id", stationId) }
    }

    private fun loadPlayCounts(): MutableMap<String, Int> {
        val raw = prefs.getString("play_counts", null) ?: return mutableMapOf()
        val map = mutableMapOf<String, Int>()
        raw.split(",").forEach { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val count = parts[1].toIntOrNull()
                if (count != null) map[parts[0]] = count
            }
        }
        return map
    }

    private fun savePlayCounts(counts: Map<String, Int>) {
        val raw = counts.entries.joinToString(",") { (id, count) -> "$id:$count" }
        prefs.edit { putString("play_counts", raw) }
    }

    fun recordStationPlayed(stationId: String) {
        val counts = loadPlayCounts()
        counts[stationId] = (counts[stationId] ?: 0) + 1
        savePlayCounts(counts)
    }

    fun stationsSortedByPopularity(): List<RadioStation> {
        val counts = loadPlayCounts()
        if (counts.isEmpty()) return stations
        return stations.sortedByDescending { counts[it.id] ?: 0 }
    }

    private fun loadFavorites(): Set<String> {
        // SharedPreferences hands out its internal set, so always work on a copy.
        return prefs.getStringSet("favorites", null)?.filterTo(HashSet()) { it in stationIds } ?: emptySet()
    }

    fun toggleFavorite(stationId: String): Boolean {
        val current = _favoritesFlow.value.toMutableSet()
        val isNowFav = if (current.contains(stationId)) {
            current.remove(stationId)
            false
        } else {
            current.add(stationId)
            true
        }
        prefs.edit { putStringSet("favorites", current) }
        _favoritesFlow.value = current
        return isNowFav
    }

    private fun loadRecents(): List<String> {
        val raw = prefs.getString("recents", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                val id = arr.getString(i)
                if (id in stationIds && id !in list) list.add(id)
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun pushRecent(stationId: String) {
        val current = _recentsFlow.value.toMutableList()
        current.remove(stationId)
        current.add(0, stationId)
        val trimmed = current.take(10)
        _recentsFlow.value = trimmed

        val arr = JSONArray()
        trimmed.forEach { arr.put(it) }
        prefs.edit { putString("recents", arr.toString()) }
    }

    fun hasSeenBatteryOptimizationPrompt(): Boolean {
        return prefs.getBoolean("seen_battery_optimization_prompt", false)
    }

    fun markBatteryOptimizationPromptSeen() {
        prefs.edit { putBoolean("seen_battery_optimization_prompt", true) }
    }
}
