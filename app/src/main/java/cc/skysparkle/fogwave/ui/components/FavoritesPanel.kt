package cc.skysparkle.fogwave.ui.components

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cc.skysparkle.fogwave.R
import cc.skysparkle.fogwave.data.model.City
import cc.skysparkle.fogwave.data.model.RadioStation
import cc.skysparkle.fogwave.player.PlayerState
import cc.skysparkle.fogwave.songs.HeardSong
import cc.skysparkle.fogwave.ui.theme.LocalGeoColors

@Composable
fun FavoritesPanel(
    favorites: List<RadioStation>,
    currentStation: RadioStation?,
    isPlaying: Boolean,
    city: City,
    savedSongs: List<HeardSong>,
    stationName: (String) -> String?,
    onRemoveSong: (HeardSong) -> Unit,
    onSelectStation: (RadioStation) -> Unit,
    onBrowseStations: () -> Unit,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 140.dp
) {
    if (favorites.isEmpty() && savedSongs.isEmpty()) {
        EmptyFavorites(
            onBrowseStations = onBrowseStations,
            bottomContentPadding = bottomContentPadding,
            modifier = modifier
        )
        return
    }

    val wide = isWideScreen()
    val stationItems: LazyListScope.() -> Unit = {
        if (favorites.isNotEmpty()) item(key = "header") {
            SectionHeader(
                title = stringResource(R.string.tab_favorites),
                trailing = pluralStringResource(R.plurals.station_count, favorites.size, favorites.size),
                modifier = Modifier.padding(start = 10.dp, end = 10.dp, bottom = 8.dp)
            )
        }
        items(favorites, key = { it.id }) { station ->
            val isCur = station.id == currentStation?.id
            StationRow(
                station = station,
                isCurrent = isCur,
                isPlaying = isCur && isPlaying,
                city = city,
                onClick = { onSelectStation(station) },
                modifier = Modifier.animateItem()
            )
        }
    }
    val songItems: LazyListScope.() -> Unit = {
        if (savedSongs.isNotEmpty()) {
            item(key = "songs") {
                SectionHeader(
                    title = stringResource(R.string.songs_saved_title),
                    modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = if (wide || favorites.isEmpty()) 0.dp else 22.dp, bottom = 8.dp)
                )
            }
            items(savedSongs, key = { "song:" + it.title }) { song ->
                SongRow(
                    song = song,
                    detail = listOfNotNull(stationName(song.stationId), formatTime(song.heardAt)).joinToString(", "),
                    saved = true,
                    onToggle = { onRemoveSong(song) },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }

    if (wide && favorites.isNotEmpty() && savedSongs.isNotEmpty()) {
        // The player stands under the first column only
        Row(modifier = modifier) {
            PanelList(bottomContentPadding, Modifier.weight(1f).fillMaxHeight(), stationItems)
            PanelList(24.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(), Modifier.weight(1f).fillMaxHeight(), songItems)
        }
    } else {
        PanelList(bottomContentPadding, modifier) {
            stationItems()
            songItems()
        }
    }
}

@Composable
private fun PanelList(bottomPadding: Dp, modifier: Modifier, content: LazyListScope.() -> Unit) = LazyColumn(
    contentPadding = PaddingValues(start = 6.dp, end = 6.dp, top = 8.dp, bottom = bottomPadding),
    verticalArrangement = Arrangement.spacedBy(2.dp),
    modifier = modifier,
    content = content
)

@Composable
private fun EmptyFavorites(
    onBrowseStations: () -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    // Scrollable and at least as tall as the screen, so the card stays centered on phones and is
    // still fully reachable in landscape.
    BoxWithConstraints(modifier = modifier) {
        Box(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = bottomContentPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .testTag("empty_favorites_card"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                MagicEye(state = PlayerState.Idle, size = 96.dp)

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = stringResource(R.string.favorites_empty_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = LocalGeoColors.current.deepPurple,
                        textAlign = TextAlign.Center
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.favorites_empty_subtitle),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = LocalGeoColors.current.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                )

                Spacer(modifier = Modifier.height(18.dp))

                RadioKey(onClick = onBrowseStations, lit = true, horizontalPadding = 20.dp) {
                    AppIcon(resId = R.drawable.ic_radio, tint = LocalGeoColors.current.onPrimary, size = 20.dp)
                    Text(
                        stringResource(R.string.browse_stations),
                        style = MaterialTheme.typography.labelLarge.copy(color = LocalGeoColors.current.onPrimary)
                    )
                }
            }
        }
    }
}
