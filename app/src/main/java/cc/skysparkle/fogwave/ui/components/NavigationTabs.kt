package cc.skysparkle.fogwave.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cc.skysparkle.fogwave.R
import cc.skysparkle.fogwave.data.model.AppTab
import cc.skysparkle.fogwave.ui.theme.LocalGeoColors

/** Three push keys under the dial, or [vertical] on the left edge of a wide screen; the one that is on stays down with its pilot lamp lit. */
@Composable
fun NavigationTabs(
    selectedTab: AppTab,
    favoritesCount: Int,
    onTabSelected: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
    vertical: Boolean = false
) {
    val colors = LocalGeoColors.current
    val panel = modifier
        .clip(RoundedCornerShape(15.dp))
        .background(Color.Black.copy(alpha = 0.55f))
        .padding(4.dp)
        .selectableGroup()
    val keys: @Composable (Modifier) -> Unit = { keyModifier ->
        AppTab.entries.forEach { tab ->
            val isSelected = tab == selectedTab
            val tint = if (isSelected) colors.primary else colors.onSurfaceVariant
            RadioKey(
                onClick = { onTabSelected(tab) },
                held = isSelected,
                role = Role.Tab,
                minHeight = if (vertical) 72.dp else 60.dp,
                horizontalPadding = 6.dp,
                modifier = keyModifier
                    .testTag("tab_${tab.name.lowercase()}")
                    .semantics { selected = isSelected }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Box {
                        AppIcon(
                            resId = when (tab) {
                                AppTab.RADIO -> R.drawable.ic_radio
                                AppTab.FAVORITES -> if (isSelected) R.drawable.ic_heart_fill else R.drawable.ic_heart_outline
                                AppTab.ABOUT -> R.drawable.ic_info
                            },
                            tint = tint,
                            size = 21.dp
                        )
                        if (tab == AppTab.FAVORITES && favoritesCount > 0 && !isSelected) {
                            Text(
                                text = favoritesCount.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(color = colors.onSurfaceVariant),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .offset(x = 16.dp)
                            )
                        }
                    }
                    Text(
                        text = stringResource(tab.titleRes),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp, lineHeight = 16.sp, color = tint, textAlign = TextAlign.Center),
                        maxLines = if (vertical) 2 else 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
    if (vertical) {
        Column(modifier = panel.width(100.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) { keys(Modifier.fillMaxWidth()) }
    } else {
        Row(modifier = panel.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) { keys(Modifier.weight(1f)) }
    }
}
