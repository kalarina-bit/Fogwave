package cc.skysparkle.fogwave.ui.components

import android.app.SearchManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.text.format.DateFormat
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cc.skysparkle.fogwave.R
import cc.skysparkle.fogwave.songs.HeardSong
import cc.skysparkle.fogwave.ui.theme.LocalGeoColors
import java.util.Date

/** A song that was on air: its name, where and when, a web search and the key that keeps it. */
@Composable
fun SongRow(song: HeardSong, detail: String, saved: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalGeoColors.current
    val context = LocalContext.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 10.dp, top = 3.dp, bottom = 3.dp)
            .testTag("song_row"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleSmall.copy(color = colors.onSurface),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall.copy(color = colors.onSurfaceVariant),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = { context.searchSong(song.title) }) {
            AppIcon(
                resId = R.drawable.ic_search,
                contentDescription = stringResource(R.string.song_search),
                tint = colors.onSurfaceVariant,
                size = 21.dp
            )
        }
        IconButton(onClick = onToggle) {
            AppIcon(
                resId = if (saved) R.drawable.ic_heart_fill else R.drawable.ic_heart_outline,
                contentDescription = stringResource(if (saved) R.string.song_remove else R.string.song_save),
                tint = if (saved) colors.redFavorite else colors.onSurfaceVariant,
                size = 21.dp
            )
        }
    }
}

/** Time of the day in the format of the phone; older songs get their date too. */
@Composable
fun formatTime(at: Long): String {
    val context = LocalContext.current
    val time = DateFormat.getTimeFormat(context).format(Date(at))
    return if (System.currentTimeMillis() - at < 20 * 60 * 60_000L) time else "${DateFormat.getMediumDateFormat(context).format(Date(at))}, $time"
}

private fun Context.searchSong(title: String) {
    val search = Intent(Intent.ACTION_WEB_SEARCH).putExtra(SearchManager.QUERY, title)
    try {
        startActivity(search)
    } catch (_: ActivityNotFoundException) {
        openUrl("https://duckduckgo.com/?q=" + Uri.encode(title))
    }
}
