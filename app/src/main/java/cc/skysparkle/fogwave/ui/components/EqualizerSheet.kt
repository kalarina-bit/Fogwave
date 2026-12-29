package cc.skysparkle.fogwave.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import cc.skysparkle.fogwave.R
import cc.skysparkle.fogwave.player.AudioEffectsState
import cc.skysparkle.fogwave.ui.screens.switchColors
import cc.skysparkle.fogwave.ui.theme.LocalGeoColors
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun EqualizerSheet(
    audioEffects: AudioEffectsState,
    onClose: () -> Unit,
    onSetEqualizerEnabled: (Boolean) -> Unit,
    onSetEqualizerBand: (Int, Int) -> Unit,
    onSetPreset: (Int) -> Unit,
    onResetBands: () -> Unit,
    onSetLoudnessEnabled: (Boolean) -> Unit,
    onSetDynamicsProcessingEnabled: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LocalGeoColors.current.background)
            // Full-screen overlay: keep taps on empty areas from reaching the player underneath.
            .pointerInput(Unit) {}
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("eq_back_btn")) {
                    AppIcon(
                        resId = R.drawable.ic_chevron_left,
                        contentDescription = stringResource(R.string.back_content_desc),
                        tint = LocalGeoColors.current.onSurface
                    )
                }
                Text(
                    text = stringResource(R.string.equalizer_title),
                    style = MaterialTheme.typography.titleLarge.copy(color = LocalGeoColors.current.deepPurple),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (audioEffects.equalizerEnabled) stringResource(R.string.equalizer_on) else stringResource(R.string.equalizer_off),
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = if (audioEffects.equalizerEnabled) LocalGeoColors.current.primary else LocalGeoColors.current.onSurfaceVariant
                    ),
                    modifier = Modifier.padding(end = 6.dp)
                )
                Switch(
                    checked = audioEffects.equalizerEnabled,
                    onCheckedChange = onSetEqualizerEnabled,
                    colors = switchColors(),
                    modifier = Modifier.testTag("eq_enable_switch")
                )
            }

            val wide = isWideScreen()
            // As tall as the screen allows, so the faders are easy to set
            val faderHeight = if (wide) (LocalConfiguration.current.screenHeightDp - 230).coerceIn(240, 460).dp else 210.dp
            val faders: @Composable () -> Unit = {
                if (audioEffects.bands.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .clip(PanelShape)
                            .background(LocalGeoColors.current.surfaceContainer)
                            .border(1.dp, LocalGeoColors.current.outlineVariant, PanelShape)
                            .padding(vertical = 14.dp)
                            .alpha(if (audioEffects.equalizerEnabled) 1f else 0.45f),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        audioEffects.bands.forEach { band ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                val db = (band.levelMillibel / 100f).roundToInt()
                                val gain = stringResource(R.string.eq_gain_db, if (db > 0) "+$db" else "$db")
                                val frequency = frequencyLabel(band.centerFreqHz)
                                Text(
                                    text = gain,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (db == 0) LocalGeoColors.current.onSurfaceVariant else LocalGeoColors.current.primary
                                    ),
                                    maxLines = 1
                                )
                                Fader(
                                    value = band.levelMillibel,
                                    range = band.minLevelMillibel..band.maxLevelMillibel,
                                    enabled = audioEffects.equalizerEnabled,
                                    label = "$frequency, $gain",
                                    onChange = { onSetEqualizerBand(band.index, it) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(faderHeight)
                                )
                                Text(
                                    text = frequency,
                                    style = MaterialTheme.typography.labelSmall.copy(color = LocalGeoColors.current.onSurfaceVariant),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.padding(vertical = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppIcon(
                            resId = R.drawable.ic_alert,
                            tint = LocalGeoColors.current.onSurfaceVariant,
                            size = 18.dp
                        )
                        Text(
                            text = stringResource(R.string.equalizer_unavailable),
                            style = MaterialTheme.typography.bodyMedium.copy(color = LocalGeoColors.current.onSurfaceVariant)
                        )
                    }
                }
            }
            val rest: @Composable () -> Unit = {
                if (audioEffects.presets.isNotEmpty()) {
                    val currentPresetName = audioEffects.presets.getOrNull(audioEffects.currentPreset)
                        ?.let { presetLabel(it) }
                        ?: stringResource(R.string.equalizer_custom_preset)
                    Text(
                        text = currentPresetName,
                        style = MaterialTheme.typography.titleLarge.copy(color = LocalGeoColors.current.onSurface),
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsIndexed(audioEffects.presets) { index, name ->
                            val selected = audioEffects.currentPreset == index
                            RadioKey(onClick = { onSetPreset(index) }, held = selected, role = Role.RadioButton) {
                                Text(
                                    text = presetLabel(name),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (selected) LocalGeoColors.current.primary else LocalGeoColors.current.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }
                }

                if (audioEffects.loudnessAvailable) {
                    ToggleRow(
                        label = stringResource(R.string.loudness_row_label),
                        checked = audioEffects.loudnessEnabled,
                        onCheckedChange = onSetLoudnessEnabled
                    )
                }
                if (audioEffects.dynamicsProcessingAvailable) {
                    ToggleRow(
                        label = stringResource(R.string.dynamics_row_label),
                        checked = audioEffects.dynamicsProcessingEnabled,
                        onCheckedChange = onSetDynamicsProcessingEnabled
                    )
                }

                if (audioEffects.bands.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))

                    RadioKey(onClick = onResetBands, modifier = Modifier.testTag("eq_reset_btn")) {
                        AppIcon(resId = R.drawable.ic_refresh, tint = LocalGeoColors.current.onSurface, size = 19.dp)
                        Text(
                            stringResource(R.string.equalizer_reset),
                            style = MaterialTheme.typography.labelLarge.copy(color = LocalGeoColors.current.onSurface)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
            if (wide) {
                Row(
                    modifier = Modifier.align(Alignment.CenterHorizontally).widthIn(max = 1100.dp).fillMaxSize().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Page(Modifier.weight(1.2f)) { faders() }
                    Page(Modifier.weight(1f).padding(top = 12.dp)) { rest() }
                }
            } else {
                Page(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                    faders()
                    rest()
                }
            }
        }
    }
}

@Composable
private fun Page(modifier: Modifier, content: @Composable () -> Unit) = Column(
    modifier = modifier.verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(20.dp)
) { content() }

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    // The whole row is the switch, so the label is a bigger touch target and is read with it.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LocalGeoColors.current.surfaceContainerHigh)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(color = LocalGeoColors.current.onSurface),
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = switchColors()
        )
    }
}

@Composable
private fun frequencyLabel(hz: Int): String = when {
    hz < 1000 -> stringResource(R.string.eq_freq_hz, hz.toString())
    hz % 1000 == 0 -> stringResource(R.string.eq_freq_khz, (hz / 1000).toString())
    else -> stringResource(R.string.eq_freq_khz, String.format(Locale.getDefault(), "%.1f", hz / 1000f))
}

// Preset names come from the device's audio framework in English; translate the standard ones.
@Composable
@ReadOnlyComposable
private fun presetLabel(name: String): String {
    val res = when (name.trim().lowercase(Locale.ROOT)) {
        "normal" -> R.string.eq_preset_normal
        "classical" -> R.string.eq_preset_classical
        "dance" -> R.string.eq_preset_dance
        "flat" -> R.string.eq_preset_flat
        "folk" -> R.string.eq_preset_folk
        "heavy metal" -> R.string.eq_preset_heavy_metal
        "hip hop" -> R.string.eq_preset_hip_hop
        "jazz" -> R.string.eq_preset_jazz
        "pop" -> R.string.eq_preset_pop
        "rock" -> R.string.eq_preset_rock
        else -> return name
    }
    return stringResource(res)
}
