package cc.skysparkle.fogwave.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cc.skysparkle.fogwave.R
import cc.skysparkle.fogwave.data.model.City
import cc.skysparkle.fogwave.data.model.RadioStation
import cc.skysparkle.fogwave.player.PlayerState
import cc.skysparkle.fogwave.tuner.mhzIn
import cc.skysparkle.fogwave.ui.theme.DialFont
import cc.skysparkle.fogwave.ui.theme.LocalGeoColors

/** The tuning eye with a word next to it: on air, connecting or stopped. */
@Composable
fun StatusLine(state: PlayerState, modifier: Modifier = Modifier) {
    val colors = LocalGeoColors.current
    val (text, color) = when (state) {
        is PlayerState.Playing -> stringResource(R.string.status_on_air) to colors.eye
        is PlayerState.Connecting -> stringResource(R.string.player_connecting) to colors.onSurface
        is PlayerState.Error -> state.message to colors.redFavorite
        else -> stringResource(R.string.player_stopped) to colors.onSurfaceVariant
    }
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MagicEye(state = state, size = 30.dp)
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(color = color),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Station logo on its tile color with rounded corners. */
@Composable
fun StationThumb(
    station: RadioStation,
    size: Dp,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 10.dp
) {
    val art = rememberStationArt(station)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(stationTileColor(station))
    ) {
        Image(
            painter = painterResource(id = station.iconResId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    if (art != null) {
                        val scale = art.squareScale()
                        scaleX = scale
                        scaleY = scale
                        translationX = (0.5f - art.centerX) * this.size.width * scale
                        translationY = (0.5f - art.centerY) * this.size.height * scale
                    }
                }
        )
    }
}

/** A row of the station list: logo, name, description and the frequency in [city]. */
@Composable
fun StationRow(
    station: RadioStation,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    city: City = City.VILNIUS
) {
    val colors = LocalGeoColors.current
    val bg by animateColorAsState(
        targetValue = if (isCurrent) colors.surfaceContainerHigh else Color.Transparent,
        label = "station_row_bg"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable(role = Role.Button, onClickLabel = stringResource(R.string.play_content_desc), onClick = onClick)
            .padding(start = 10.dp, end = 12.dp, top = 8.dp, bottom = 8.dp)
            .testTag("station_${station.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        StationThumb(station = station, size = 48.dp)

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = station.name,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = if (isCurrent) colors.deepPurple else colors.onSurface
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle ?: stationDescription(station),
                style = MaterialTheme.typography.bodySmall.copy(color = colors.onSurfaceVariant),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (isCurrent && isPlaying) {
            LiveBars(active = true, color = colors.eye, modifier = Modifier.size(width = 20.dp, height = 15.dp))
        }
        val mhz = station.mhzIn(city)
        Text(
            text = mhz?.let { formatMhz(it) } ?: stringResource(R.string.tuner_online),
            style = if (mhz != null) {
                MaterialTheme.typography.titleMedium.copy(
                    fontFamily = DialFont, fontWeight = FontWeight(500), fontFeatureSettings = "tnum, lnum",
                    color = if (isCurrent) colors.primary else colors.onSurface.copy(alpha = 0.86f)
                )
            } else {
                MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp, color = colors.onSurfaceVariant)
            },
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.widthIn(min = 46.dp)
        )
    }
}

/** Section title such as "Stations", with an optional trailing count. */
@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, trailing: String? = null) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(color = LocalGeoColors.current.onSurface),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
        )
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelMedium.copy(color = LocalGeoColors.current.onSurfaceVariant)
            )
        }
    }
}
