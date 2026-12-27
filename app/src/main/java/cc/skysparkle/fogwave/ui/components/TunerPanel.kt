package cc.skysparkle.fogwave.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cc.skysparkle.fogwave.R
import cc.skysparkle.fogwave.data.model.City
import cc.skysparkle.fogwave.data.model.RadioStation
import cc.skysparkle.fogwave.player.PlayerState
import cc.skysparkle.fogwave.tuner.DialScale
import cc.skysparkle.fogwave.tuner.mhzIn
import cc.skysparkle.fogwave.ui.theme.LocalGeoColors

/** Front of the receiver at the top of the station list: frequency, dial and the switch of cities. */
@Composable
fun TunerPanel(
    stations: List<RadioStation>,
    current: RadioStation?,
    playerState: PlayerState,
    city: City,
    onTune: (RadioStation) -> Unit,
    onCity: (City) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalGeoColors.current
    var preview by remember { mutableStateOf<Double?>(null) }
    val lit = playerState is PlayerState.Playing || playerState is PlayerState.Connecting

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
            val mhz = preview ?: current?.mhzIn(city)
            // Online stations have no place on the band; their name takes the place of the figures
            if (mhz != null) {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = formatMhz(mhz),
                        style = MaterialTheme.typography.displayLarge.copy(color = colors.deepPurple),
                        maxLines = 1,
                        modifier = Modifier.alignByBaseline().testTag("tuner_mhz")
                    )
                    Text(
                        text = stringResource(R.string.unit_mhz),
                        style = MaterialTheme.typography.titleLarge.copy(color = colors.onSurface.copy(alpha = 0.8f)),
                        modifier = Modifier.alignByBaseline()
                    )
                }
            } else {
                Box(Modifier.padding(top = 24.dp, bottom = 12.dp)) {
                    Text(
                        text = current?.name.orEmpty(),
                        style = MaterialTheme.typography.displaySmall.copy(color = colors.deepPurple),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        autoSize = TextAutoSize.StepBased(minFontSize = 24.sp, maxFontSize = 38.sp)
                    )
                }
            }
            StatusLine(state = playerState, modifier = Modifier.padding(bottom = 12.dp))
            TuningDial(
                stations = stations,
                city = city,
                current = current,
                lit = lit,
                onTune = onTune,
                onPreview = { preview = it },
                modifier = Modifier.fillMaxWidth()
            )
            CityKeys(
                cities = remember(stations) { DialScale.cities(stations) },
                selected = city,
                onSelect = onCity,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}

@Composable
private fun CityKeys(cities: List<City>, selected: City, onSelect: (City) -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalGeoColors.current
    val scroll = rememberScrollState()
    // The chosen city must not stay cut off at the edge of a narrow screen
    LaunchedEffect(selected, scroll.maxValue) {
        if (scroll.maxValue in 1..<Int.MAX_VALUE && cities.size > 1) {
            scroll.animateScrollTo(scroll.maxValue * cities.indexOf(selected).coerceAtLeast(0) / (cities.size - 1))
        }
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scroll),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        cities.forEach { city ->
            val on = city == selected
            RadioKey(
                onClick = { onSelect(city) },
                held = on,
                role = Role.Tab,
                minHeight = 44.dp,
                horizontalPadding = 14.dp,
                modifier = Modifier
                    .testTag("city_${city.name.lowercase()}")
                    .semantics { this.selected = on }
            ) {
                Text(
                    text = stringResource(city.labelRes),
                    style = MaterialTheme.typography.labelLarge.copy(color = if (on) colors.primary else colors.onSurfaceVariant),
                    maxLines = 1
                )
            }
        }
    }
}
