package com.dardan.sleepguard.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import com.dardan.sleepguard.R

/**
 * The bottom bar's tabs, in order; each keeps its own back stack, starting at
 * [root]. Both brands have the same tabs; Learn sits third, as iOS places it by default.
 */
enum class Tab(val root: NavKey, @StringRes val label: Int, @DrawableRes val icon: Int) {
    STATISTICS(StatisticsKey, R.string.tab_statistics, R.drawable.ic_tab_statistics),
    HISTORY(HistoryKey, R.string.tab_history, R.drawable.ic_tab_history),
    LEARN(LearnKey, R.string.tab_learn, R.drawable.ic_tab_learn),
    SETTINGS(SettingsKey, R.string.tab_settings, R.drawable.ic_tab_settings);

    companion object {
        /** Where the app opens, and where Back from another tab's root goes. */
        val START = STATISTICS
    }
}
