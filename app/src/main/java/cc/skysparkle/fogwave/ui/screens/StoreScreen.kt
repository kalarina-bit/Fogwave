package cc.skysparkle.fogwave.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cc.skysparkle.alata.sdk.AlataLicense.Result
import cc.skysparkle.fogwave.R
import cc.skysparkle.fogwave.Store
import cc.skysparkle.fogwave.player.PlayerState
import cc.skysparkle.fogwave.ui.components.MagicEye
import cc.skysparkle.fogwave.ui.components.RadioKey
import cc.skysparkle.fogwave.ui.components.fadeOutBottom
import cc.skysparkle.fogwave.ui.theme.LocalGeoColors

/** Shows [content] to a copy that Alata has installed, otherwise explains where to get one. */
@Composable
fun StoreGate(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val result by Store.result.collectAsStateWithLifecycle()
    // Checked again on every return to the app: the listener may just have installed Alata
    LifecycleResumeEffect(Unit) {
        Store.check(context)
        onPauseOrDispose { }
    }
    // A confirmed copy opens at once and is checked meanwhile
    val confirmed = remember { Store.allows(context) }
    when (val current = result) {
        null -> if (confirmed) content() else StoreChecking()
        Result.LICENSED -> content()
        else -> StoreScreen(current)
    }
}

@Composable
private fun StoreChecking() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        MagicEye(state = PlayerState.Connecting, size = 72.dp)
    }
}

@StringRes
private fun reasonText(result: Result): Int = when (result) {
    Result.STORE_MISSING -> R.string.store_missing
    Result.STORE_NOT_GENUINE -> R.string.store_not_genuine
    Result.NOT_FROM_STORE -> R.string.store_not_from
    Result.NOT_IN_STORE -> R.string.store_not_listed
    Result.OFFLINE, Result.LICENSED -> R.string.store_offline
}

@Composable
internal fun StoreScreen(result: Result) {
    val context = LocalContext.current
    val colors = LocalGeoColors.current
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(colors.background)
            .testTag("store_screen")
    ) {
        val picture = minOf(maxWidth, maxHeight * 0.5f)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painterResource(R.drawable.radio_tall),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = BiasAlignment(0f, 0.3f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(picture)
                    .fadeOutBottom(from = 0.7f)
            )
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    stringResource(R.string.store_title),
                    style = MaterialTheme.typography.headlineMedium.copy(color = colors.onBackground, textAlign = TextAlign.Center)
                )
                Text(
                    stringResource(reasonText(result)),
                    style = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurfaceVariant, textAlign = TextAlign.Center),
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                when (result) {
                    Result.STORE_MISSING, Result.STORE_NOT_GENUINE -> {
                        StoreKey(R.string.store_get, lit = true) { Store.openSite(context) }
                        StoreKey(R.string.store_page) { Store.openPageOnSite(context) }
                    }
                    Result.NOT_FROM_STORE -> StoreKey(R.string.store_open_page, lit = true) { Store.openPage(context) }
                    Result.NOT_IN_STORE -> StoreKey(R.string.store_open, lit = true) { Store.open(context) }
                    Result.OFFLINE, Result.LICENSED -> Unit
                }
                StoreKey(R.string.store_retry, lit = result == Result.OFFLINE) { Store.check(context) }
            }
        }
    }
}

@Composable
private fun StoreKey(@StringRes text: Int, lit: Boolean = false, onClick: () -> Unit) {
    val colors = LocalGeoColors.current
    RadioKey(onClick = onClick, lit = lit, minHeight = 56.dp, modifier = Modifier.fillMaxWidth()) {
        Text(
            stringResource(text),
            style = MaterialTheme.typography.titleSmall.copy(color = if (lit) colors.onPrimary else colors.onSurface),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
