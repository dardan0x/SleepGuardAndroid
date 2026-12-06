package com.dardan.sleepguard.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import com.dardan.sleepguard.R
import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.config.AppTab

/**
 * The app's tabs; each keeps its own back stack, starting at [root]. Which show, and in what order,
 * is remote config's ([AppConfig.visibleTabs]); [config] names the tab there.
 */
enum class Tab(val root: NavKey, val config: AppTab, @StringRes val label: Int, @DrawableRes val icon: Int) {
    STATISTICS(StatisticsKey, AppTab.STATISTICS, R.string.tab_statistics, R.drawable.ic_tab_statistics),
    HISTORY(HistoryKey, AppTab.SESSIONS, R.string.tab_history, R.drawable.ic_tab_history),
    LEARN(LearnKey, AppTab.LEARN, R.string.tab_learn, R.drawable.ic_tab_learn),
    SETTINGS(SettingsKey, AppTab.SETTINGS, R.string.tab_settings, R.drawable.ic_tab_settings);

    companion object {
        /** The tabs [config] shows, in its order; never empty. */
        fun shown(config: AppConfig): List<Tab> = config.visibleTabs.map { tab -> entries.first { it.config == tab } }
    }
}
