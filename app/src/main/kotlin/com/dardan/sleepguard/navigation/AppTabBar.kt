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

/** The bottom bar: one item per tab; its label names it, so the icon is decorative. */
@Composable
fun AppTabBar(selected: Tab, onSelect: (Tab) -> Unit) {
    val palette = SleepGuardTheme.palette
    NavigationBar(containerColor = palette.bgCard) {
        Tab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                label = { Text(stringResource(tab.label)) },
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
