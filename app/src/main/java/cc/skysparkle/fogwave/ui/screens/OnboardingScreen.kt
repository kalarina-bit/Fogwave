package cc.skysparkle.fogwave.ui.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cc.skysparkle.fogwave.R
import cc.skysparkle.fogwave.data.model.City
import cc.skysparkle.fogwave.data.repository.RadioRepository
import cc.skysparkle.fogwave.player.PlayerState
import cc.skysparkle.fogwave.player.formatLeft
import cc.skysparkle.fogwave.ui.components.HomeBackdrop
import cc.skysparkle.fogwave.ui.components.MagicEye
import cc.skysparkle.fogwave.ui.components.isLandscape
import cc.skysparkle.fogwave.ui.components.RadioKey
import cc.skysparkle.fogwave.ui.components.TuningDial
import cc.skysparkle.fogwave.ui.components.fadeOutBottom
import cc.skysparkle.fogwave.ui.components.fadeOutEnd
import cc.skysparkle.fogwave.ui.theme.LocalGeoColors
import kotlinx.coroutines.launch

/**
 * First-launch guide: shown once to new users, and again from About → «Show the guide».
 * People who already used the app before this version (they have favourites, recents or a
 * last station) are treated as having seen it.
 */
object Onboarding {
    private const val PREFS = "fogwave_prefs"
    private const val KEY_DONE = "onboarding_done"

    /** Whether the guide is on screen. */
    var visible by mutableStateOf(false)
        private set

    /** Opened by the user from About: the back button closes it from the first page too. */
    var replay by mutableStateOf(false)
        private set

    /** Call before the first frame. */
    fun load(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_DONE, false)) return
        val usedBefore = prefs.contains("last_station_id") || prefs.contains("play_counts") ||
            prefs.contains("favorites") || prefs.contains("recents")
        if (usedBefore) {
            prefs.edit().putBoolean(KEY_DONE, true).apply()
        } else {
            replay = false
            visible = true
        }
    }

    fun show() {
        replay = true
        visible = true
    }

    fun finish(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_DONE, true).apply()
        visible = false
    }
}

private enum class GuidePage(@param:StringRes val titleRes: Int, @param:StringRes val textRes: Int) {
    WELCOME(R.string.guide_welcome_title, R.string.guide_welcome_text),
    DIAL(R.string.guide_listen_title, R.string.guide_listen_text),
    TIMER(R.string.guide_timer_title, R.string.guide_timer_text),
    BACKGROUND(R.string.guide_background_title, R.string.guide_background_text)
}

private val PAGES = GuidePage.entries

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    val colors = LocalGeoColors.current
    val scope = rememberCoroutineScope()
    val pager = rememberPagerState(pageCount = { PAGES.size })
    val last = pager.currentPage == PAGES.lastIndex
    val wide = isLandscape()
    // Little height on a phone turned on its side: everything around the text gets smaller
    val flat = wide && LocalConfiguration.current.screenHeightDp < 480

    // Back goes to the previous page; on the first page it closes a guide opened from About.
    BackHandler(enabled = pager.currentPage > 0 || Onboarding.replay) {
        if (pager.currentPage > 0) scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } else onDone()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .testTag("onboarding")
    ) {
        // The receiver stands on the first page, the mast in the fog behind the others
        Crossfade(targetState = pager.currentPage == 0, animationSpec = tween(500), label = "guide_picture") { first ->
            if (first && wide) {
                // Beside the text the whole receiver fits
                Image(
                    painterResource(R.drawable.radio_tall),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = BiasAlignment(0f, 0.3f),
                    modifier = Modifier
                        .fillMaxSize()
                        .wrapContentWidth(Alignment.Start)
                        .fillMaxWidth(0.54f)
                        .fadeOutEnd(from = 0.8f)
                )
            } else if (first) {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    Image(
                        painterResource(R.drawable.radio_tall),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alignment = BiasAlignment(0f, 0.3f),
                        modifier = Modifier
                            .fillMaxWidth()
                            // The whole receiver on a phone, a wide strip of the picture on a tablet
                            .height(minOf(maxWidth / 0.74f, maxHeight * 0.62f))
                            .fadeOutBottom(from = 0.72f)
                    )
                }
            } else {
                HomeBackdrop(tint = colors.accentLavender, onAir = true)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // «Skip» on every page but the last
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (flat) 40.dp else 56.dp)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (!last) {
                    Text(
                        text = stringResource(R.string.guide_skip),
                        style = MaterialTheme.typography.labelLarge.copy(color = colors.onSurface),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClick = onDone)
                            .padding(horizontal = 14.dp, vertical = if (flat) 6.dp else 10.dp)
                            .testTag("onboarding_skip")
                    )
                }
            }

            HorizontalPager(
                state = pager,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { index ->
                GuidePageContent(page = PAGES[index], showBattery = index == PAGES.lastIndex, wide = wide)
            }

            // On a wide screen under the text, in the right half
            Column(
                modifier = Modifier.align(Alignment.End).fillMaxWidth(if (wide) 0.5f else 1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Dots(count = PAGES.size, current = pager.currentPage)

                RadioKey(
                    onClick = {
                        if (last) onDone() else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                    },
                    lit = true,
                    minHeight = if (flat) 50.dp else 60.dp,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(start = 20.dp, end = 20.dp, top = if (flat) 12.dp else 20.dp, bottom = if (flat) 12.dp else 16.dp)
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                        .testTag("onboarding_next")
                ) {
                    Text(
                        text = stringResource(if (last) R.string.guide_start else R.string.guide_next),
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp, color = colors.onAccentLavender)
                    )
                }
            }
        }
    }
}

@Composable
private fun GuidePageContent(page: GuidePage, showBattery: Boolean, wide: Boolean) {
    val colors = LocalGeoColors.current
    val context = LocalContext.current
    val picture: @Composable () -> Unit = {
        when (page) {
            GuidePage.WELCOME -> Unit
            GuidePage.DIAL -> SampleDial()
            GuidePage.TIMER -> Text(
                text = formatLeft(30 * 60_000L),
                style = MaterialTheme.typography.displayLarge.copy(color = colors.primary)
            )
            GuidePage.BACKGROUND -> MagicEye(state = PlayerState.Playing, size = 148.dp)
        }
    }
    val text: @Composable () -> Unit = {
        Text(
            text = stringResource(page.titleRes),
            style = MaterialTheme.typography.headlineMedium.copy(color = colors.onBackground, textAlign = TextAlign.Center),
            modifier = Modifier.widthIn(max = 420.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(page.textRes),
            style = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurfaceVariant, textAlign = TextAlign.Center),
            modifier = Modifier.widthIn(max = 420.dp)
        )
        if (showBattery) {
            Spacer(Modifier.height(16.dp))
            BatteryButton(context)
        }
        if (!wide) Spacer(Modifier.height(28.dp))
    }
    if (wide) {
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.weight(1f).padding(horizontal = 32.dp), contentAlignment = Alignment.Center) { picture() }
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) { text() }
        }
        return
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        picture()
        Spacer(Modifier.height(36.dp))
        text()
    }
}

/** A working dial to try the gesture on; nothing plays yet. */
@Composable
private fun SampleDial() {
    val context = LocalContext.current
    val stations = remember { RadioRepository(context).stations }
    var tuned by remember { mutableStateOf(stations.first()) }
    TuningDial(
        stations = stations,
        city = City.VILNIUS,
        current = tuned,
        lit = true,
        onTune = { tuned = it },
        modifier = Modifier
            .widthIn(max = 480.dp)
            .fillMaxWidth()
    )
}

/** Opens the battery optimisation list; afterwards the reminder dialog isn't needed any more. */
@Composable
private fun BatteryButton(context: Context) {
    RadioKey(
        onClick = {
            RadioRepository(context).markBatteryOptimizationPromptSeen()
            try {
                context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            } catch (_: Exception) {
            }
        },
        modifier = Modifier.testTag("onboarding_battery")
    ) {
        Text(
            stringResource(R.string.guide_battery_button),
            style = MaterialTheme.typography.labelLarge.copy(color = LocalGeoColors.current.onSurface)
        )
    }
}

@Composable
private fun Dots(count: Int, current: Int) {
    val colors = LocalGeoColors.current
    val label = stringResource(R.string.guide_page_of, current + 1, count)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = label },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(count) { i ->
            val selected = i == current
            val width by animateDpAsState(if (selected) 22.dp else 8.dp, label = "guide_dot")
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(width = width, height = 8.dp)
                    .clip(CircleShape)
                    .background(if (selected) colors.accentLavender else colors.outlineVariant)
            )
        }
    }
}
