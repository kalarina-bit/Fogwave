package cc.skysparkle.fogwave.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration

/** Room for two columns side by side: a tablet held wide or a big one held upright. */
@Composable
@ReadOnlyComposable
fun isWideScreen(): Boolean = LocalConfiguration.current.let { it.screenWidthDp >= 840 && it.screenHeightDp >= 480 }

/** Wider than tall, with room for a picture beside the text; phones turned on their side included. */
@Composable
@ReadOnlyComposable
fun isLandscape(): Boolean = LocalConfiguration.current.let { it.screenWidthDp >= 640 && it.screenWidthDp > it.screenHeightDp }
