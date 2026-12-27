package cc.skysparkle.fogwave.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.net.toUri
import cc.skysparkle.fogwave.MainActivity
import cc.skysparkle.fogwave.player.FogwavePlaybackService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Keeps the alarm and hands it to the system. */
object AlarmStore {
    private const val PREFS = "alarm"
    private const val KEY = "alarm"
    private const val KEY_SNOOZE = "snoozed_until"
    const val SNOOZE_MINUTES = 10
    private const val TAG = "AlarmStore"

    private val _alarm = MutableStateFlow(RadioAlarm())
    val alarm: StateFlow<RadioAlarm> = _alarm.asStateFlow()

    /** The alarm is sounding right now. */
    private val _ringing = MutableStateFlow(false)
    val ringing: StateFlow<Boolean> = _ringing.asStateFlow()

    private var loaded = false
    private var ringPending = false

    fun load(context: Context) {
        if (loaded) return
        loaded = true
        _alarm.value = RadioAlarm.fromJson(prefs(context).getString(KEY, null))
    }

    fun set(context: Context, alarm: RadioAlarm) {
        loaded = true
        _alarm.value = alarm
        prefs(context).edit { putString(KEY, alarm.toJson()) }
        schedule(context)
    }

    /** Android 12+ lets the user decide whether an app may wake the phone at an exact minute. */
    fun canRing(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || manager(context).canScheduleExactAlarms()

    fun askForPermission(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, "package:${context.packageName}".toUri())
        runCatching { context.startActivity(intent) }
    }

    fun setRinging(value: Boolean) {
        _ringing.value = value
    }

    /** True once after the receiver has asked the service to ring. */
    internal fun takeRing(): Boolean = ringPending.also { ringPending = false }

    /** Rings again in [SNOOZE_MINUTES], also when the alarm itself was for one time only. */
    fun snooze(context: Context) {
        prefs(context).edit { putLong(KEY_SNOOZE, System.currentTimeMillis() + SNOOZE_MINUTES * 60_000L) }
        schedule(context)
    }

    /** Next moment the phone will ring, null when it will not. */
    internal fun nextRing(context: Context, now: Long): Long? {
        load(context)
        val snoozed = prefs(context).getLong(KEY_SNOOZE, 0L).takeIf { it > now }
        val regular = _alarm.value.takeIf { it.enabled }?.nextRing(now)
        return listOfNotNull(snoozed, regular).minOrNull()
    }

    /** Sets the next ring, or removes it. Called after every change, a restart and a change of the clock. */
    fun schedule(context: Context) {
        val at = nextRing(context, System.currentTimeMillis())
        val ring = ringIntent(context)
        manager(context).cancel(ring)
        if (at == null || !canRing(context)) return
        val show = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        try {
            // An alarm-clock alarm rings on time in Doze and shows its icon in the status bar
            manager(context).setAlarmClock(AlarmManager.AlarmClockInfo(at, show), ring)
        } catch (e: SecurityException) {
            Log.w(TAG, "The permission for exact alarms was taken back", e)
        }
    }

    /** The alarm went off: a one-time alarm is over, a repeating one gets its next day. */
    internal fun onRing(context: Context) {
        load(context)
        ringPending = true
        val snoozed = prefs(context).getLong(KEY_SNOOZE, 0L) != 0L
        prefs(context).edit { remove(KEY_SNOOZE) }
        val alarm = _alarm.value
        // A snoozed ring of a one-time alarm must not switch off a new one set in the meantime
        set(context, if (alarm.days.isEmpty() && !snoozed) alarm.copy(enabled = false) else alarm)
    }

    private fun ringIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context, 1, Intent(context, AlarmReceiver::class.java).setAction(AlarmReceiver.ACTION_RING),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    private fun manager(context: Context) = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}

/** Starts the radio at the set time and sets the alarm again when the phone restarts or its clock changes. */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_RING) {
            AlarmStore.schedule(context)
            return
        }
        AlarmStore.load(context)
        val alarm = AlarmStore.alarm.value
        AlarmStore.onRing(context)
        val start = Intent(context, FogwavePlaybackService::class.java)
            .setAction(FogwavePlaybackService.ACTION_ALARM)
            .putExtra(FogwavePlaybackService.EXTRA_STATION, alarm.stationId)
        // An exact alarm is one of the few moments a service may start from the background
        runCatching { ContextCompat.startForegroundService(context, start) }
    }

    companion object {
        const val ACTION_RING = "cc.skysparkle.fogwave.RING"
    }
}
