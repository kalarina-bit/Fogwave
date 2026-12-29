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
            id = "lrtklasika",
            name = "LRT Klasika",
            descriptionRes = R.string.station_desc_lrtklasika,
            streamUrl = "https://stream-live.lrt.lt/radio_klasika/lrt_klasika.m3u8",
            iconResId = R.drawable.ic_station_lrtklasika,
            genres = listOf(Genre.CLASSICAL, Genre.NEWS_TALK),
            bitrate = "HLS",
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 105.1),
                FmFrequency(City.KAUNAS, 96.2),
                FmFrequency(City.KLAIPEDA, 105.3)
            ),
            website = "https://www.lrt.lt/mediateka/tiesiogiai/lrt-klasika"
        ),
        RadioStation(
            id = "lrtopus",
            name = "LRT Opus",
            descriptionRes = R.string.station_desc_lrtopus,
            streamUrl = "https://stream-live.lrt.lt/radio_opus/lrt_opus.m3u8",
            iconResId = R.drawable.ic_station_lrtopus,
            genres = listOf(Genre.ALTERNATIVE, Genre.LITHUANIAN),
            bitrate = "HLS",
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 98.3),
                FmFrequency(City.KAUNAS, 98.0),
                FmFrequency(City.KLAIPEDA, 91.9)
            ),
            website = "https://www.lrt.lt/mediateka/tiesiogiai/lrt-opus"
        ),
        RadioStation(
            id = "radio3",
            name = "Radio 3",
            descriptionRes = R.string.station_desc_radio3,
            streamUrl = "https://stream.rcs.revma.com/8cwskd80zxcwv",
            iconResId = R.drawable.ic_station_radio3,
            genres = listOf(Genre.HITS, Genre.POP, Genre.LITHUANIAN),
            bitrate = "MP3",
            lightBackdrop = true,
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 88.5),
                FmFrequency(City.KAUNAS, 105.4),
                FmFrequency(City.KLAIPEDA, 89.1)
            ),
            website = "https://radio3.tv3.lt"
        ),
        RadioStation(
            id = "ehr",
            name = "European Hit Radio",
            descriptionRes = R.string.station_desc_ehr,
            streamUrl = "https://stream.ehr.lt:8443/ehr",
            iconResId = R.drawable.ic_station_ehr,
            genres = listOf(Genre.HITS, Genre.POP, Genre.DANCE),
            bitrate = "MP3 192 kbps",
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 99.7),
                FmFrequency(City.KAUNAS, 102.5),
                FmFrequency(City.KLAIPEDA, 96.2)
            ),
            website = "https://europeanhitradio.lt"
        ),
        RadioStation(
            id = "superfm",
            name = "Super FM",
            descriptionRes = R.string.station_desc_superfm,
            streamUrl = "https://stream.ehr.lt:8443/superfm",
            iconResId = R.drawable.ic_station_superfm,
            genres = listOf(Genre.HITS, Genre.OLDIES),
            bitrate = "MP3",
            frequencies = listOf(FmFrequency(City.VILNIUS, 100.5)),
            website = "https://europeanhitradio.lt/super-fm"
        ),
        RadioStation(
            id = "radior",
            name = "Radio R",
            descriptionRes = R.string.station_desc_radior,
            streamUrl = "https://stream4.radijas.lt/radior",
            iconResId = R.drawable.ic_station_radior,
            genres = listOf(Genre.RUSSIAN, Genre.HITS),
            bitrate = "MP3 160 kbps",
            lightBackdrop = true,
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 105.6),
                FmFrequency(City.KAUNAS, 100.4),
                FmFrequency(City.KLAIPEDA, 90.6)
            ),
            website = "https://radior.lt"
        ),
        RadioStation(
            id = "radiorenergy",
            name = "Radio R Energy",
            descriptionRes = R.string.station_desc_radiorenergy,
            streamUrl = "https://klausyk.radijas.lt/listen/energy/live",
            iconResId = R.drawable.ic_station_radiorenergy,
            genres = listOf(Genre.RUSSIAN, Genre.DANCE),
            bitrate = "MP3 192 kbps",
            lightBackdrop = true,
            website = "https://radior.lt"
        ),
        RadioStation(
            id = "fiesta",
            name = "Radio Fiesta",
            descriptionRes = R.string.station_desc_fiesta,
            streamUrl = "https://stream4.radijas.lt/fiesta",
            iconResId = R.drawable.ic_station_fiesta,
            genres = listOf(Genre.DANCE, Genre.HITS, Genre.POP),
            bitrate = "MP3 160 kbps",
            lightBackdrop = true,
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 90.7),
                FmFrequency(City.KAUNAS, 93.6)
            ),
            website = "https://www.radijas.lt/radiofiesta"
        ),
        RadioStation(
            id = "gerasfm",
            name = "Geras FM",
            descriptionRes = R.string.station_desc_gerasfm,
            streamUrl = "https://stream.goldfm.lt/gerasfm.aac",
            iconResId = R.drawable.ic_station_gerasfm,
            genres = listOf(Genre.OLDIES, Genre.DANCE, Genre.HITS),
            bitrate = "AAC 192 kbps",
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 101.9),
                FmFrequency(City.KAUNAS, 91.9)
            ),
            website = "https://www.gerasfm.lt"
        ),
        RadioStation(
            id = "easyfm",
            name = "Easy FM",
            descriptionRes = R.string.station_desc_easyfm,
            streamUrl = "https://netradio.ziniur.lt/easyfm.mp3",
            iconResId = R.drawable.ic_station_easyfm,
            genres = listOf(Genre.EASY_LISTENING, Genre.ROCK, Genre.JAZZ),
            bitrate = "MP3 256 kbps",
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 101.5),
                FmFrequency(City.KAUNAS, 97.1),
                FmFrequency(City.KLAIPEDA, 93.7)
            ),
            website = "https://easyfm.lt"
        ),
        RadioStation(
            id = "jazzfm",
            name = "Jazz FM",
            descriptionRes = R.string.station_desc_jazzfm,
            streamUrl = "https://wowzaott1.penki.lt/jazzfm/jazzfm.stream/playlist.m3u8",
            iconResId = R.drawable.ic_station_jazzfm,
            genres = listOf(Genre.JAZZ),
            bitrate = "HLS",
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 99.3),
                FmFrequency(City.KLAIPEDA, 99.0)
            ),
            website = "https://jazzfm.lt"
        ),
        RadioStation(
            id = "m1dance",
            name = "M-1 Dance",
            descriptionRes = R.string.station_desc_m1dance,
            streamUrl = "https://radio.m-1.fm/m-1dance/aacp64",
            iconResId = R.drawable.ic_station_m1dance,
            genres = listOf(Genre.DANCE),
            bitrate = "AAC 64 kbps",
            frequencies = listOf(FmFrequency(City.KLAIPEDA, 100.8)),
            website = "https://m1play.15min.lt"
        ),
        RadioStation(
            id = "laluna",
            name = "Laluna",
            descriptionRes = R.string.station_desc_laluna,
            streamUrl = "https://radio.m-1.fm/laluna/mp3",
            iconResId = R.drawable.ic_station_laluna,
            genres = listOf(Genre.HITS, Genre.POP, Genre.LITHUANIAN),
            bitrate = "MP3 160 kbps",
            frequencies = listOf(FmFrequency(City.KLAIPEDA, 94.9)),
            website = "https://www.laluna.lt"
        ),
        RadioStation(
            id = "kelyjekaunas",
            name = "Kelyje Kaunas",
            descriptionRes = R.string.station_desc_kelyjekaunas,
            streamUrl = "https://solid55.streamupsolutions.com/proxy/opcubjpd/stream",
            iconResId = R.drawable.ic_station_kelyje,
            genres = listOf(Genre.POP, Genre.HITS),
            bitrate = "MP3 192 kbps",
            lightBackdrop = true,
            frequencies = listOf(FmFrequency(City.KAUNAS, 105.9)),
            website = "https://radijaskelyje.lt"
        ),
        RadioStation(
            id = "kelyjeklaipeda",
            name = "Kelyje Klaipėda",
            descriptionRes = R.string.station_desc_kelyjeklaipeda,
            streamUrl = "https://solid55.streamupsolutions.com/proxy/ugeiluxh/stream",
            iconResId = R.drawable.ic_station_kelyje,
            genres = listOf(Genre.POP, Genre.HITS),
            bitrate = "MP3 192 kbps",
            lightBackdrop = true,
            frequencies = listOf(FmFrequency(City.KLAIPEDA, 99.8)),
            website = "https://radijaskelyje.lt"
        ),
        RadioStation(
            id = "tau",
            name = "Tau",
            descriptionRes = R.string.station_desc_tau,
            streamUrl = "https://www.tau.lt/radijas.mp3",
            iconResId = R.drawable.ic_station_tau,
            genres = listOf(Genre.LITHUANIAN, Genre.POP),
            bitrate = "MP3 256 kbps",
            frequencies = listOf(FmFrequency(City.KAUNAS, 102.9)),
            website = "https://www.tau.lt"
        ),
        RadioStation(
            id = "vilniusfm",
            name = "Vilnius FM",
            descriptionRes = R.string.station_desc_vilniusfm,
            streamUrl = "https://stream.vilniusfm.lt/stream",
            iconResId = R.drawable.ic_station_vilniusfm,
            genres = listOf(Genre.POP, Genre.NEWS_TALK),
            bitrate = "AAC 256 kbps",
            frequencies = listOf(FmFrequency(City.VILNIUS, 104.3)),
            website = "https://vilniusfm.lt"
        ),
        RadioStation(
            id = "startfm",
            name = "Start FM",
            descriptionRes = R.string.station_desc_startfm,
            streamUrl = "https://eteris.startfm.lt/startfm.mp3",
            iconResId = R.drawable.ic_station_startfm,
            genres = listOf(Genre.ALTERNATIVE),
            bitrate = "MP3 320 kbps",
            frequencies = listOf(FmFrequency(City.VILNIUS, 94.2)),
            website = "https://www.startfm.lt"
        ),
        RadioStation(
            id = "znadwilii",
            name = "Znad Wilii",
            descriptionRes = R.string.station_desc_znadwilii,
            streamUrl = "https://plays.zw.lt/zw128",
            iconResId = R.drawable.ic_station_znadwilii,
            genres = listOf(Genre.POLISH, Genre.POP),
            bitrate = "MP3 256 kbps",
            lightBackdrop = true,
            frequencies = listOf(FmFrequency(City.VILNIUS, 103.8)),
            website = "https://zw.lt"
        ),
        RadioStation(
            id = "marijos",
            name = "Marijos radijas",
            descriptionRes = R.string.station_desc_marijos,
            streamUrl = "https://www.marijosradijas.lt/marijosradijas.mp3",
            iconResId = R.drawable.ic_station_marijos,
            genres = listOf(Genre.RELIGIOUS),
            bitrate = "MP3",
            frequencies = listOf(
                FmFrequency(City.VILNIUS, 93.1),
                FmFrequency(City.KAUNAS, 95.7),
                FmFrequency(City.KLAIPEDA, 106.0)
            ),
            website = "https://www.marijosradijas.lt"
        ),
        RadioStation(
            id = "fm99",
            name = "FM99",
            descriptionRes = R.string.station_desc_fm99,
            streamUrl = "https://securestream.casthost.net:8617/fm99",
            iconResId = R.drawable.ic_station_fm99,
            genres = listOf(Genre.POP, Genre.LITHUANIAN),
            bitrate = "MP3",
            lightBackdrop = true,
            website = "https://fm99.lt"
        ),
        RadioStation(
            id = "utena",
            name = "Utenos radijas",
            descriptionRes = R.string.station_desc_utena,
            streamUrl = "https://gyvai.ursrv.eu/stream",
            iconResId = R.drawable.ic_station_utena,
            genres = listOf(Genre.POP, Genre.LITHUANIAN),
            bitrate = "MP3 192 kbps",
            website = "https://utenosradijas.lt"
        ),
        RadioStation(
            id = "neringa",
            name = "Neringa FM",
            descriptionRes = R.string.station_desc_neringa,
            streamUrl = "https://cast5.my-control-panel.com/proxy/mbadvent/neringafmnew_live",
            iconResId = R.drawable.ic_station_neringa,
            genres = listOf(Genre.EASY_LISTENING, Genre.ALTERNATIVE),
            bitrate = "AAC 128 kbps",
            lightBackdrop = true,
            website = "https://neringafm.lt"
        ),
        RadioStation(
            id = "kasete",
            name = "ZIP FM iš kasetės",
            descriptionRes = R.string.station_desc_kasete,
            streamUrl = "https://klausyk.radijas.lt/listen/is-kasetes/live",
            iconResId = R.drawable.ic_station_kasete,
            genres = listOf(Genre.OLDIES, Genre.HITS),
            bitrate = "MP3 192 kbps",
            lightBackdrop = true,
            website = "https://www.zipfm.lt"
        ),
        RadioStation(
            id = "relax100",
            name = "Relax FM 100 hitų",
            descriptionRes = R.string.station_desc_relax100,
            streamUrl = "https://klausyk.radijas.lt/listen/100hitu/live",
            iconResId = R.drawable.ic_station_relax100,
            genres = listOf(Genre.LITHUANIAN, Genre.HITS),
            bitrate = "MP3 192 kbps",
            website = "https://relaxfm.lt/100-hitu/"
        ),
        RadioStation(
            id = "relaxsenti",
            name = "Relax FM Sentimentai",
            descriptionRes = R.string.station_desc_relaxsenti,
            streamUrl = "https://klausyk.radijas.lt/listen/sentimentai/live",
            iconResId = R.drawable.ic_station_relaxsenti,
            genres = listOf(Genre.LITHUANIAN, Genre.EASY_LISTENING),
            bitrate = "MP3 192 kbps",
            website = "https://relaxfm.lt"
        ),
        RadioStation(
            id = "topfm",
            name = "TOP FM",
            descriptionRes = R.string.station_desc_topfm,
            streamUrl = "https://radio.topfm.lt/listen/topfm/topfm-320",
            iconResId = R.drawable.ic_station_topfm,
            genres = listOf(Genre.HITS, Genre.DANCE),
            bitrate = "MP3 320 kbps",
            website = "https://topfm.lt"
        ),
        RadioStation(
            id = "radiovilnius",
            name = "Radio Vilnius",
            descriptionRes = R.string.station_desc_radiovilnius,
            streamUrl = "https://transliacija.audiomastering.lt/radiovilnius-mp3",
            iconResId = R.drawable.ic_station_radiovilnius,
            genres = listOf(Genre.ALTERNATIVE),
            bitrate = "MP3 192 kbps",
            lightBackdrop = true,
            website = "https://radiovilnius.live"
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
