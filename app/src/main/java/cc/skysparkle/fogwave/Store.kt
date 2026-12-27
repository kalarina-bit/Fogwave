package cc.skysparkle.fogwave

import android.content.Context
import android.content.Intent
import android.net.Uri
import cc.skysparkle.alata.sdk.AlataLicense
import cc.skysparkle.alata.sdk.AlataLicense.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * The app works only when the Alata store has installed it: https://alata.skysparkle.cc/developers/sdk
 * Debug builds always pass, the library sees to that.
 */
object Store {
    /** Fogwave in the catalogue; the Alata app opens this address on the same page. */
    const val PAGE = "https://alata.skysparkle.cc/g/fogwave-lithuanian-radio"

    private const val PREFS = "alata"
    private const val KEY_CONFIRMED = "confirmed"

    private val _result = MutableStateFlow<Result?>(null)

    /** Result of the last check in this process, null until the first one is done. */
    val result: StateFlow<Result?> = _result

    private var checking = false

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** For what runs without the screens: the car and the system talk to the player directly. */
    fun allows(context: Context): Boolean = BuildConfig.DEBUG || prefs(context).getBoolean(KEY_CONFIRMED, false)

    /** Main thread only; the library itself works in the background and answers here. */
    fun check(context: Context) {
        if (checking) return
        checking = true
        val app = context.applicationContext
        AlataLicense.check(app) { answer ->
            checking = false
            // A radio in a tunnel must not lock up: a copy Alata has confirmed before stays open
            // when the store cannot renew its answer without a network.
            val confirmed = prefs(app).getBoolean(KEY_CONFIRMED, false)
            val result = if (answer == Result.OFFLINE && confirmed) Result.LICENSED else answer
            val ok = result == Result.LICENSED
            if (confirmed != ok) prefs(app).edit().putBoolean(KEY_CONFIRMED, ok).apply()
            _result.value = result
        }
    }

    fun open(context: Context) {
        val launch = context.packageManager.getLaunchIntentForPackage(AlataLicense.STORE)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (launch == null || runCatching { context.startActivity(launch) }.isFailure) openSite(context)
    }

    /** The page of Fogwave, right inside Alata when it is installed. */
    fun openPage(context: Context) {
        val inStore = Intent(Intent.ACTION_VIEW, Uri.parse(PAGE))
            .setPackage(AlataLicense.STORE)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (runCatching { context.startActivity(inStore) }.isFailure) openPageOnSite(context)
    }

    fun openPageOnSite(context: Context) = openUrl(context, PAGE)

    fun openSite(context: Context) = openUrl(context, AlataLicense.STORE_URL)

    private fun openUrl(context: Context, url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}
