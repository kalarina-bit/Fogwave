package cc.skysparkle.fogwave.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cc.skysparkle.fogwave.R
import cc.skysparkle.fogwave.data.model.City
import cc.skysparkle.fogwave.data.model.ExtraPlayerTab
import cc.skysparkle.fogwave.data.model.RadioStation
import cc.skysparkle.fogwave.player.AudioEffectsState
import cc.skysparkle.fogwave.player.PlayerState
import cc.skysparkle.fogwave.songs.HeardSong
import cc.skysparkle.fogwave.songs.SongLog
import cc.skysparkle.fogwave.songs.Songs
import cc.skysparkle.fogwave.tuner.mhzIn
import cc.skysparkle.fogwave.ui.theme.AppThemeState
import cc.skysparkle.fogwave.ui.theme.LocalGeoColors
import kotlin.math.roundToInt

@Composable
fun NowPlayingSheet(
    station: RadioStation?,
    playerState: PlayerState,
    trackTitle: String?,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onTogglePlay: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenTimer: () -> Unit,
    timerOn: Boolean,
    city: City,
    songs: Songs,
    onToggleSong: (HeardSong) -> Unit,
    audioEffects: AudioEffectsState,
    activeExtraTab: ExtraPlayerTab,
    onSelectExtraTab: (ExtraPlayerTab) -> Unit,
    recents: List<RadioStation>,
    similarStations: List<RadioStation>,
    onSelectStation: (RadioStation) -> Unit,
    modifier: Modifier = Modifier,
    sheetModifier: Modifier = Modifier
) {
    if (station == null) return

    val colors = LocalGeoColors.current
    val context = LocalContext.current
    val isPlaying = playerState is PlayerState.Playing
    val isConnecting = playerState is PlayerState.Connecting
    val isError = playerState is PlayerState.Error

    val density = LocalDensity.current
    val currentOnClose by rememberUpdatedState(onClose)
    val drag = remember(density) {
        SheetDragState(
            dismissThresholdPx = with(density) { 110.dp.toPx() },
            flingThresholdPx = with(density) { 1400.dp.toPx() },
            offscreenPx = with(density) { 1200.dp.toPx() },
            onDismiss = { currentOnClose() }
        )
    }
    val accent by animateColorAsState(
        targetValue = rememberStationArt(station).takeIf { AppThemeState.stationFog }.accentOr(colors.accentLavender),
        animationSpec = tween(700),
        label = "page_accent"
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            // Read in the draw phase so pulling the page does not recompose the whole player.
            .drawBehind {
                val progress = (drag.offsetPx / drag.dismissThresholdPx).coerceIn(0f, 1f)
                drawRect(Color.Black.copy(alpha = 0.55f * (1f - progress)))
            }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isTablet = maxWidth > 600.dp
            val isFlat = maxHeight < 480.dp && maxWidth > maxHeight
            val knobSide = maxHeight * 0.7f
            val isWide = isWideScreen() && isLandscape()
            val pageWidth = if (isWide) Modifier.widthIn(max = 1160.dp) else if (isFlat) Modifier.widthIn(max = 860.dp) else if (isTablet) Modifier.widthIn(max = 560.dp) else Modifier.fillMaxWidth()

            // Name, status and keys: under the knob, or beside it on a phone turned on its side
            val controls: @Composable () -> Unit = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = station.name,
                            style = MaterialTheme.typography.headlineMedium.copy(color = colors.deepPurple),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val mhz = station.mhzIn(city)
                        Text(
                            text = if (mhz != null) {
                                stringResource(R.string.info_fm_line, stringResource(city.labelRes), formatMhz(mhz))
                            } else {
                                stationGenres(station)
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurfaceVariant),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = { context.shareStation(station, trackTitle) },
                        modifier = Modifier.testTag("np_share_btn")
                    ) {
                        AppIcon(
                            resId = R.drawable.ic_share,
                            contentDescription = stringResource(R.string.share_content_desc),
                            tint = colors.onSurface,
                            size = 23.dp
                        )
                    }

                    val favScale by animateFloatAsState(
                        targetValue = if (isFavorite) 1.12f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "fav_scale"
                    )
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .scale(favScale)
                            .testTag("np_favorite_toggle")
                    ) {
                        AppIcon(
                            resId = if (isFavorite) R.drawable.ic_heart_fill else R.drawable.ic_heart_outline,
                            contentDescription = stringResource(
                                if (isFavorite) R.string.remove_from_favorites else R.string.add_to_favorites
                            ),
                            tint = if (isFavorite) colors.redFavorite else colors.onSurface,
                            size = 23.dp
                        )
                    }
                }

                // What the radio is doing and the song, on one plate with the key that keeps it
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 12.dp, top = 12.dp)
                        .heightIn(min = 60.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MagicEye(state = playerState, size = 44.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        val song = trackTitle.takeIf { isPlaying }
                        Text(
                            text = when {
                                isError -> playerState.message
                                isConnecting -> stringResource(R.string.player_connecting)
                                !isPlaying -> stringResource(R.string.player_stopped)
                                else -> song ?: stationDescription(station)
                            },
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 16.sp,
                                lineHeight = 21.sp,
                                color = if (isError) colors.redFavorite else colors.onSurface
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("np_track_title")
                        )
                        if (isPlaying) {
                            Text(
                                text = stringResource(R.string.status_on_air),
                                style = MaterialTheme.typography.labelMedium.copy(color = colors.eye)
                            )
                        }
                    }
                    if (isPlaying && trackTitle != null) {
                        val saved = songs.isSaved(trackTitle)
                        IconButton(
                            onClick = { onToggleSong(HeardSong(trackTitle, station.id, System.currentTimeMillis())) },
                            modifier = Modifier.testTag("np_save_song")
                        ) {
                            AppIcon(
                                resId = if (saved) R.drawable.ic_check else R.drawable.ic_add,
                                contentDescription = stringResource(if (saved) R.string.song_remove else R.string.song_save),
                                tint = if (saved) colors.primary else colors.onSurface,
                                size = 23.dp
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    RadioKey(
                        onClick = onPrevious, minHeight = 66.dp,
                        modifier = Modifier
                            .width(82.dp)
                            .testTag("np_prev_btn")
                    ) {
                        AppIcon(
                            resId = R.drawable.ic_skip_previous,
                            contentDescription = stringResource(R.string.previous_station_content_desc),
                            tint = colors.onSurface,
                            size = 26.dp
                        )
                    }
                    RadioKey(
                        onClick = onTogglePlay, lit = true, minHeight = 66.dp,
                        modifier = Modifier
                            .width(112.dp)
                            .testTag("np_play_btn")
                    ) {
                        if (isConnecting) {
                            val connecting = stringResource(R.string.player_connecting)
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .size(28.dp)
                                    .semantics { contentDescription = connecting },
                                color = colors.onAccentLavender,
                                strokeWidth = 3.dp
                            )
                        } else {
                            AppIcon(
                                resId = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play,
                                contentDescription = stringResource(
                                    if (isPlaying) R.string.pause_content_desc else R.string.play_content_desc
                                ),
                                tint = colors.onAccentLavender,
                                size = 32.dp
                            )
                        }
                    }
                    RadioKey(
                        onClick = onNext, minHeight = 66.dp,
                        modifier = Modifier
                            .width(82.dp)
                            .testTag("np_next_btn")
                    ) {
                        AppIcon(
                            resId = R.drawable.ic_skip_next,
                            contentDescription = stringResource(R.string.next_station_content_desc),
                            tint = colors.onSurface,
                            size = 26.dp
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .then(sheetModifier)
                    .offset { IntOffset(0, drag.offsetPx.roundToInt()) }
                    .fillMaxSize()
                    .background(colors.background)
                    // Swallow taps so nothing underneath reacts to them.
                    .pointerInput(Unit) { detectTapGestures { } }
                    .testTag("now_playing_sheet")
            ) {
                HomeBackdrop(tint = accent, onAir = isPlaying, height = 440.dp)

                val header: @Composable () -> Unit = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Closed by swiping down or the system Back gesture as well
                        IconButton(onClick = onClose, modifier = Modifier.testTag("np_close")) {
                            AppIcon(
                                resId = R.drawable.ic_chevron_left,
                                contentDescription = stringResource(R.string.close_content_desc),
                                tint = colors.onSurface,
                                size = 24.dp,
                                modifier = Modifier.rotate(-90f)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = onOpenTimer, modifier = Modifier.testTag("np_timer")) {
                            AppIcon(
                                resId = R.drawable.ic_alarm,
                                contentDescription = stringResource(R.string.timer_title),
                                tint = if (timerOn) colors.primary else colors.onSurface,
                                size = 23.dp
                            )
                        }
                        IconButton(onClick = onOpenEqualizer, modifier = Modifier.testTag("np_equalizer_toggle")) {
                            AppIcon(
                                resId = R.drawable.ic_equalizer,
                                contentDescription = stringResource(R.string.equalizer_content_desc),
                                tint = if (audioEffects.equalizerEnabled) colors.primary else colors.onSurface,
                                size = 23.dp
                            )
                        }
                    }
                }
                val extras: @Composable () -> Unit = {
                    ExtraPanel(
                        station = station,
                        playerState = playerState,
                        city = city,
                        songs = songs,
                        onToggleSong = onToggleSong,
                        activeExtraTab = activeExtraTab,
                        onSelectExtraTab = onSelectExtraTab,
                        recents = recents,
                        similarStations = similarStations,
                        onSelectStation = onSelectStation
                    )
                }
                if (isWide) {
                    // The knob on the left, everything about the station on the right
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .then(pageWidth)
                            .fillMaxHeight()
                            .nestedScroll(drag.nestedScrollConnection)
                            .statusBarsPadding()
                    ) {
                        header()
                        Row(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState())
                                    .navigationBarsPadding().padding(horizontal = 24.dp),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                TunerKnob(station, onNext, onPrevious, Modifier.padding(top = 8.dp, bottom = 16.dp).widthIn(max = minOf(this@BoxWithConstraints.maxHeight * 0.76f, 560.dp)).fillMaxWidth())
                            }
                            Column(
                                modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState())
                                    .navigationBarsPadding().padding(top = 8.dp, bottom = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                controls()
                                Spacer(modifier = Modifier.height(24.dp))
                                extras()
                            }
                        }
                    }
                } else Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .then(pageWidth)
                        .fillMaxHeight()
                        // The page scrolls; drags the content cannot use pull it down to close.
                        .nestedScroll(drag.nestedScrollConnection)
                        .verticalScroll(rememberScrollState())
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    header()

                    if (isFlat) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TunerKnob(station, onNext, onPrevious, Modifier.padding(start = 16.dp).size(knobSide))
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) { controls() }
                        }
                    } else {
                        TunerKnob(
                            station = station,
                            onNext = onNext,
                            onPrevious = onPrevious,
                            modifier = Modifier
                                .padding(top = 4.dp, bottom = 14.dp)
                                .fillMaxWidth(if (isTablet) 0.6f else 0.76f)
                        )
                        controls()
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    extras()
                }
            }
        }
    }
}

/** Lower card of the player: songs, recent and similar stations, station info. */
@Composable
private fun ExtraPanel(
    station: RadioStation,
    playerState: PlayerState,
    city: City,
    songs: Songs,
    onToggleSong: (HeardSong) -> Unit,
    activeExtraTab: ExtraPlayerTab,
    onSelectExtraTab: (ExtraPlayerTab) -> Unit,
    recents: List<RadioStation>,
    similarStations: List<RadioStation>,
    onSelectStation: (RadioStation) -> Unit
) {
    val colors = LocalGeoColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .clip(PanelShape)
            .background(colors.surfaceContainer)
            .border(1.dp, colors.outlineVariant, PanelShape)
            .padding(top = 4.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExtraPlayerTab.entries.forEach { tab ->
                val isSelected = tab == activeExtraTab
                RadioKey(
                    onClick = { onSelectExtraTab(tab) },
                    held = isSelected,
                    role = Role.Tab,
                    minHeight = 44.dp,
                    horizontalPadding = 13.dp,
                    modifier = Modifier
                        .testTag("extra_tab_${tab.name.lowercase()}")
                        .semantics { selected = isSelected }
                ) {
                    Text(
                        text = stringResource(tab.titleRes),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            color = if (isSelected) colors.primary else colors.onSurfaceVariant
                        ),
                        maxLines = 1
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            when (activeExtraTab) {
                ExtraPlayerTab.SONGS -> {
                    val heard = remember(songs, station) { songs.history.filter { it.stationId == station.id }.take(20) }
                    if (heard.isEmpty()) {
                        EmptyHint(stringResource(R.string.songs_empty))
                    } else {
                        heard.forEach { song ->
                            SongRow(
                                song = song,
                                detail = formatTime(song.heardAt),
                                saved = songs.isSaved(song.title),
                                onToggle = { onToggleSong(song) }
                            )
                        }
                        val context = LocalContext.current
                        RadioKey(
                            onClick = { SongLog.clearHistory(context) },
                            modifier = Modifier
                                .padding(top = 10.dp)
                                .testTag("songs_clear")
                        ) {
                            AppIcon(R.drawable.ic_delete, tint = LocalGeoColors.current.onSurfaceVariant, size = 18.dp)
                            Text(
                                stringResource(R.string.songs_clear),
                                style = MaterialTheme.typography.labelLarge.copy(color = LocalGeoColors.current.onSurfaceVariant)
                            )
                        }
                    }
                }

                ExtraPlayerTab.RECENT -> {
                    if (recents.isEmpty()) {
                        EmptyHint(stringResource(R.string.recent_empty))
                    } else {
                        recents.forEach { s ->
                            StationRow(
                                station = s,
                                isCurrent = false,
                                isPlaying = false,
                                city = city,
                                onClick = { onSelectStation(s) }
                            )
                        }
                    }
                }

                ExtraPlayerTab.SIMILAR -> {
                    if (similarStations.isEmpty()) {
                        EmptyHint(stringResource(R.string.similar_empty))
                    } else {
                        similarStations.forEach { s ->
                            StationRow(
                                station = s,
                                isCurrent = false,
                                isPlaying = false,
                                city = city,
                                onClick = { onSelectStation(s) }
                            )
                        }
                    }
                }

                ExtraPlayerTab.INFO -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        InfoRow(key = stringResource(R.string.info_station), value = station.name)
                        InfoRow(key = stringResource(R.string.info_description), value = stationDescription(station))
                        InfoRow(key = stringResource(R.string.info_genre), value = stationGenres(station))
                        InfoRow(key = stringResource(R.string.info_quality), value = station.bitrate)
                        InfoRow(key = stringResource(R.string.info_fm), value = stationFrequencies(station))
                        station.website?.let { url ->
                            val context = LocalContext.current
                            InfoLinkRow(
                                key = stringResource(R.string.info_schedule),
                                label = displayHost(url),
                                description = stringResource(R.string.info_open_website),
                                onClick = { context.openUrl(url) }
                            )
                        }
                        InfoRow(
                            key = stringResource(R.string.info_status),
                            value = when (playerState) {
                                is PlayerState.Playing -> stringResource(R.string.status_live)
                                is PlayerState.Connecting -> stringResource(R.string.player_connecting)
                                is PlayerState.Error -> playerState.message
                                else -> stringResource(R.string.player_stopped)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(
            color = LocalGeoColors.current.onSurfaceVariant,
            textAlign = TextAlign.Center
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 20.dp)
    )
}

@Composable
private fun InfoRow(key: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = key,
            style = MaterialTheme.typography.bodySmall.copy(
                color = LocalGeoColors.current.onSurfaceVariant
            )
        )
        // Long values (descriptions, genre lists) wrap on the right instead of pushing the key out.
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight(600),
                color = LocalGeoColors.current.deepPurple,
                textAlign = TextAlign.End
            ),
            modifier = Modifier.weight(1f)
        )
    }
}

/** Like [InfoRow], but the value is a link that opens in the browser. */
@Composable
private fun InfoLinkRow(key: String, label: String, description: String, onClick: () -> Unit) {
    val colors = LocalGeoColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClickLabel = description, onClick = onClick)
            .testTag("info_website"),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = key,
            style = MaterialTheme.typography.bodySmall.copy(
                color = colors.onSurfaceVariant
            )
        )
        Text(
            text = "$label \u2197",
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight(600),
                color = colors.accentLavender,
                textAlign = TextAlign.End,
                textDecoration = TextDecoration.Underline
            ),
            modifier = Modifier.weight(1f)
        )
    }
}

private fun Context.shareStation(station: RadioStation, trackTitle: String?) {
    val text = if (trackTitle != null) {
        getString(R.string.share_text_track, trackTitle, station.name)
    } else {
        getString(R.string.share_text, station.name)
    }
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    try {
        startActivity(Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: android.content.ActivityNotFoundException) {
    }
}

/**
 * Offset of the now-playing sheet while it is being pulled down. Driven through nested scroll so
 * the gesture works anywhere on the (scrollable) sheet once its content is scrolled to the top.
 */
@Stable
private class SheetDragState(
    val dismissThresholdPx: Float,
    private val flingThresholdPx: Float,
    private val offscreenPx: Float,
    private val onDismiss: () -> Unit
) {
    var offsetPx by mutableFloatStateOf(0f)
        private set

    private fun dragBy(delta: Float): Float {
        val old = offsetPx
        offsetPx = (offsetPx + delta).coerceAtLeast(0f)
        return offsetPx - old
    }

    private suspend fun settle(velocity: Float) {
        if (offsetPx > dismissThresholdPx || velocity > flingThresholdPx) {
            animate(
                initialValue = offsetPx,
                targetValue = offscreenPx,
                initialVelocity = velocity,
                animationSpec = tween(durationMillis = 220, easing = FastOutLinearInEasing)
            ) { value, _ -> offsetPx = value }
            onDismiss()
        } else {
            animate(
                initialValue = offsetPx,
                targetValue = 0f,
                initialVelocity = velocity,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ) { value, _ -> offsetPx = value }
        }
    }

    val nestedScrollConnection = object : NestedScrollConnection {
        // Dragging back up first collapses the pull-down offset before the content scrolls.
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
            if (available.y < 0f && offsetPx > 0f) Offset(0f, dragBy(available.y)) else Offset.Zero

        // Whatever downward drag the content could not consume (it is at the top) moves the sheet.
        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
            if (available.y > 0f && source == NestedScrollSource.UserInput) {
                Offset(0f, dragBy(available.y))
            } else {
                Offset.Zero
            }

        override suspend fun onPreFling(available: Velocity): Velocity {
            if (offsetPx <= 0f) return Velocity.Zero
            settle(available.y)
            return available
        }
    }
}
