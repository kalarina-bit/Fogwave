package cc.skysparkle.fogwave.ui.screens

import android.icu.util.ULocale
import android.os.SystemClock
import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cc.skysparkle.fogwave.R
import cc.skysparkle.fogwave.alarm.AlarmStore
import cc.skysparkle.fogwave.alarm.RadioAlarm
import cc.skysparkle.fogwave.data.model.RadioStation
import cc.skysparkle.fogwave.player.SleepTimer
import cc.skysparkle.fogwave.player.formatLeft
import cc.skysparkle.fogwave.ui.components.AppIcon
import cc.skysparkle.fogwave.ui.components.PanelShape
import cc.skysparkle.fogwave.ui.components.RadioKey
import cc.skysparkle.fogwave.ui.components.StationThumb
import cc.skysparkle.fogwave.ui.components.isWideScreen
import cc.skysparkle.fogwave.ui.theme.LocalGeoColors
import java.text.DateFormatSymbols
import java.util.Calendar
import java.util.Date
import kotlinx.coroutines.delay

/** Falling asleep to the radio and waking up with it. */
@Composable
fun TimerScreen(stations: List<RadioStation>, currentStation: RadioStation?, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalGeoColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            // Full-screen overlay: keep taps on empty areas from reaching the player underneath.
            .pointerInput(Unit) {}
            .testTag("timer_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("timer_back")) {
                    AppIcon(
                        resId = R.drawable.ic_chevron_left,
                        contentDescription = stringResource(R.string.back_content_desc),
                        tint = colors.onSurface
                    )
                }
                Text(
                    text = stringResource(R.string.timer_title),
                    style = MaterialTheme.typography.titleLarge.copy(color = colors.deepPurple),
                    modifier = Modifier.semantics { heading() }
                )
            }
            val wide = isWideScreen()
            val page = Modifier
                .widthIn(max = if (wide) 1100.dp else 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp)
            if (wide) {
                Row(modifier = page, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(Modifier.weight(1f)) { SleepCard() }
                    Box(Modifier.weight(1f)) { AlarmCard(stations, currentStation) }
                }
            } else {
                Column(modifier = page, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SleepCard()
                    AlarmCard(stations, currentStation)
                }
            }
        }
    }
}

@Composable
private fun Card(title: String, text: String, trailing: @Composable () -> Unit = {}, content: @Composable ColumnScope.() -> Unit) {
    val colors = LocalGeoColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(PanelShape)
            .background(colors.surfaceContainer)
            .border(1.dp, colors.outlineVariant, PanelShape)
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(color = colors.deepPurple),
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() }
            )
            trailing()
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurfaceVariant),
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )
        content()
    }
}

@Composable
private fun SleepCard() {
    val colors = LocalGeoColors.current
    val endsAt by SleepTimer.endsAt.collectAsStateWithLifecycle()
    Card(stringResource(R.string.sleep_title), stringResource(R.string.sleep_text)) {
        val end = endsAt
        if (end == null) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SleepTimer.CHOICES.forEach { minutes ->
                    RadioKey(
                        onClick = { SleepTimer.start(minutes) },
                        modifier = Modifier.testTag("sleep_$minutes")
                    ) {
                        Text(
                            text = stringResource(R.string.sleep_minutes, minutes),
                            style = MaterialTheme.typography.labelLarge.copy(color = colors.onSurface)
                        )
                    }
                }
            }
        } else {
            val left by produceState(end - SystemClock.elapsedRealtime(), end) {
                while (true) {
                    value = end - SystemClock.elapsedRealtime()
                    delay(500)
                }
            }
            Text(
                text = formatLeft(left),
                style = MaterialTheme.typography.displayLarge.copy(color = colors.primary),
                modifier = Modifier.testTag("sleep_left")
            )
            Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RadioKey(onClick = { SleepTimer.extend() }, modifier = Modifier.testTag("sleep_extend")) {
                    Text(
                        stringResource(R.string.sleep_extend, SleepTimer.STEP_MINUTES),
                        style = MaterialTheme.typography.labelLarge.copy(color = colors.onSurface)
                    )
                }
                RadioKey(onClick = { SleepTimer.cancel() }, modifier = Modifier.testTag("sleep_cancel")) {
                    Text(
                        stringResource(R.string.sleep_cancel),
                        style = MaterialTheme.typography.labelLarge.copy(color = colors.onSurface)
                    )
                }
            }
        }
    }
}

@Composable
private fun AlarmCard(stations: List<RadioStation>, currentStation: RadioStation?) {
    val colors = LocalGeoColors.current
    val context = LocalContext.current
    val alarm by AlarmStore.alarm.collectAsStateWithLifecycle()
    var pickTime by rememberSaveable { mutableStateOf(false) }
    var pickStation by rememberSaveable { mutableStateOf(false) }
    // The permission is given in the system settings, so it is read again on every return
    var allowed by remember { mutableStateOf(AlarmStore.canRing(context)) }
    LifecycleResumeEffect(Unit) {
        allowed = AlarmStore.canRing(context)
        if (allowed) AlarmStore.schedule(context)
        onPauseOrDispose { }
    }
    val station = stations.find { it.id == alarm.stationId } ?: currentStation ?: stations.firstOrNull()
    fun change(next: RadioAlarm) = AlarmStore.set(context, next.copy(stationId = next.stationId ?: station?.id))

    Card(
        title = stringResource(R.string.alarm_title),
        text = stringResource(R.string.alarm_text),
        trailing = {
            Switch(
                checked = alarm.enabled,
                onCheckedChange = { change(alarm.copy(enabled = it)) },
                colors = switchColors(),
                modifier = Modifier.testTag("alarm_switch")
            )
        }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = clockText(alarm.hour, alarm.minute),
                style = MaterialTheme.typography.displayLarge.copy(color = if (alarm.enabled) colors.primary else colors.onSurfaceVariant),
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClickLabel = stringResource(R.string.alarm_change_time)) { pickTime = true }
                    .testTag("alarm_time")
            )
        }
        if (alarm.enabled && allowed) {
            Text(
                text = stringResource(R.string.alarm_next, ringText(alarm.nextRing(System.currentTimeMillis()))),
                style = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurfaceVariant)
            )
        }
        if (alarm.enabled && !allowed) {
            Text(
                text = stringResource(R.string.alarm_permission),
                style = MaterialTheme.typography.bodyMedium.copy(color = colors.redFavorite),
                modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
            )
            RadioKey(onClick = { AlarmStore.askForPermission(context) }, lit = true, modifier = Modifier.testTag("alarm_allow")) {
                Text(
                    stringResource(R.string.alarm_permission_button),
                    style = MaterialTheme.typography.labelLarge.copy(color = colors.onPrimary)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            weekDays().forEach { (day, name) ->
                val on = day in alarm.days
                RadioKey(
                    onClick = { change(alarm.copy(days = if (on) alarm.days - day else alarm.days + day)) },
                    held = on,
                    role = Role.Checkbox,
                    horizontalPadding = 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("alarm_day_$day")
                        .semantics { selected = on }
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp, color = if (on) colors.primary else colors.onSurfaceVariant
                        ),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
        Text(
            text = stringResource(if (alarm.days.isEmpty()) R.string.alarm_once else R.string.alarm_repeats),
            style = MaterialTheme.typography.bodySmall.copy(color = colors.onSurfaceVariant),
            modifier = Modifier.padding(top = 6.dp)
        )

        if (station != null) {
            Row(
                modifier = Modifier
                    .padding(top = 14.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceContainerHigh)
                    .clickable(role = Role.Button) { pickStation = true }
                    .padding(10.dp)
                    .testTag("alarm_station"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StationThumb(station, 42.dp)
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.info_station), style = MaterialTheme.typography.bodySmall.copy(color = colors.onSurfaceVariant))
                    Text(station.name, style = MaterialTheme.typography.titleSmall.copy(color = colors.onSurface), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                AppIcon(R.drawable.ic_mc_right, tint = colors.onSurfaceVariant, size = 20.dp)
            }
        }
    }

    if (pickTime) {
        TimeDialog(alarm, onDismiss = { pickTime = false }) { h, m ->
            pickTime = false
            change(alarm.copy(hour = h, minute = m, enabled = true))
        }
    }
    if (pickStation) {
        AlertDialog(
            onDismissRequest = { pickStation = false },
            containerColor = colors.surfaceContainerHigh,
            title = { Text(stringResource(R.string.info_station), style = MaterialTheme.typography.titleLarge) },
            text = {
                LazyColumn(Modifier.heightIn(max = 420.dp)) {
                    items(stations, key = { it.id }) { s ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(role = Role.Button) {
                                    pickStation = false
                                    change(alarm.copy(stationId = s.id))
                                }
                                .padding(vertical = 7.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StationThumb(s, 38.dp)
                            Text(s.name, style = MaterialTheme.typography.titleSmall.copy(color = colors.onSurface), modifier = Modifier.weight(1f))
                            if (s.id == station?.id) AppIcon(R.drawable.ic_check, tint = colors.primary, size = 20.dp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickStation = false }) { Text(stringResource(R.string.close_content_desc)) }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeDialog(alarm: RadioAlarm, onDismiss: () -> Unit, onPick: (Int, Int) -> Unit) {
    val state = rememberTimePickerState(alarm.hour, alarm.minute, DateFormat.is24HourFormat(LocalContext.current))
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LocalGeoColors.current.surfaceContainerHigh,
        text = { Column(Modifier.verticalScroll(rememberScrollState())) { TimePicker(state) } },
        confirmButton = {
            TextButton(onClick = { onPick(state.hour, state.minute) }) { Text(stringResource(R.string.alarm_set)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.battery_opt_dismiss)) } }
    )
}

/** Shown over everything while the alarm sounds. */
@Composable
fun AlarmDialog(station: RadioStation?, onStop: () -> Unit, onSnooze: () -> Unit) {
    val colors = LocalGeoColors.current
    val now = Calendar.getInstance()
    AlertDialog(
        // Only the two keys end the alarm; a stray touch of a sleepy hand must not
        onDismissRequest = {},
        containerColor = colors.surfaceContainerHigh,
        title = {
            Text(
                clockText(now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE)),
                style = MaterialTheme.typography.displayLarge.copy(color = colors.primary)
            )
        },
        text = {
            Text(
                station?.name ?: stringResource(R.string.alarm_title),
                style = MaterialTheme.typography.titleLarge.copy(color = colors.onSurface)
            )
        },
        confirmButton = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RadioKey(onStop, Modifier.fillMaxWidth().testTag("alarm_stop"), lit = true, minHeight = 58.dp) {
                    Text(stringResource(R.string.alarm_stop), style = MaterialTheme.typography.titleSmall.copy(color = colors.onPrimary))
                }
                RadioKey(onSnooze, Modifier.fillMaxWidth().testTag("alarm_snooze"), minHeight = 58.dp) {
                    Text(
                        stringResource(R.string.alarm_snooze, AlarmStore.SNOOZE_MINUTES),
                        style = MaterialTheme.typography.titleSmall.copy(color = colors.onSurface)
                    )
                }
            }
        }
    )
}

@Composable
fun switchColors() = LocalGeoColors.current.let { colors ->
    SwitchDefaults.colors(
        checkedThumbColor = colors.onPrimary,
        checkedTrackColor = colors.primary,
        checkedBorderColor = colors.primary,
        uncheckedThumbColor = colors.onSurfaceVariant,
        uncheckedTrackColor = colors.surfaceContainerHigh,
        uncheckedBorderColor = colors.outline
    )
}

/** Days from the first one of the week in this country, with their short names. */
@Composable
private fun weekDays(): List<Pair<Int, String>> {
    val locale = LocalConfiguration.current.locales[0]
    return remember(locale) {
        val names = DateFormatSymbols(locale).shortWeekdays
        // A language chosen for one app comes without a country, and then the week would start on Sunday
        val country = ULocale.addLikelySubtags(ULocale.forLocale(locale))
        val first = android.icu.util.Calendar.getInstance(country).firstDayOfWeek
        (0..6).map { (first - 1 + it) % 7 + 1 }.map { it to names[it].trimEnd('.').take(2).replaceFirstChar { c -> c.titlecase(locale) } }
    }
}

@Composable
private fun clockText(hour: Int, minute: Int): AnnotatedString {
    val time = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute) }.time
    val text = DateFormat.getTimeFormat(LocalContext.current).format(time)
    return buildAnnotatedString {
        append(text)
        // «AM» and «PM» stand small next to the figures
        val first = text.indexOfFirst { it.isDigit() }
        val last = text.indexOfLast { it.isDigit() } + 1
        val small = SpanStyle(fontSize = 0.38.em, letterSpacing = 0.sp)
        if (first > 0) addStyle(small, 0, first)
        if (last in 1..<text.length) addStyle(small, last, text.length)
    }
}

@Composable
private fun ringText(at: Long): String {
    val context = LocalContext.current
    val pattern = DateFormat.getBestDateTimePattern(LocalConfiguration.current.locales[0], "EEEEdMMM")
    return DateFormat.format(pattern, Date(at)).toString() + ", " + DateFormat.getTimeFormat(context).format(Date(at))
}
