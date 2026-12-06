package com.dardan.sleepguard.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.cappedTextSize

/**
 * The bottom bar: one item per tab shown, in order; its label names it, so the icon is decorative. The labels grow
 * with the text size up to [MAX_LABEL_SCALE], all alike, so each stays on one line in its quarter
 * of the bar (iOS's tab labels don't grow at all).
 */
@Composable
fun AppTabBar(tabs: List<Tab>, selected: Tab, onSelect: (Tab) -> Unit) {
    val palette = SleepGuardTheme.palette
    val labelSize = cappedTextSize(LABEL_SIZE, MAX_LABEL_SCALE)
    NavigationBar(containerColor = palette.bgCard) {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                label = {
                    Text(stringResource(tab.label), fontSize = labelSize, maxLines = 1, softWrap = false)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = palette.accent,
                    selectedTextColor = palette.accent,
                    indicatorColor = palette.bgElevated,
                    unselectedIconColor = palette.textTertiary,
                    unselectedTextColor = palette.textTertiary
                )
            )
        }
    }
}

/** Material's label size, in sp at the default text size. */
private const val LABEL_SIZE = 12f

/** The most the labels grow: "Statistics" still fits a quarter of a 360 dp bar. */
private const val MAX_LABEL_SCALE = 1.3f
