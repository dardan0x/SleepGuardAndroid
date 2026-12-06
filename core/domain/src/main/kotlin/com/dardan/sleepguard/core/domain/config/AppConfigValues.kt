package com.dardan.sleepguard.core.domain.config

/** The app's top-level tabs, as remote config names them (iOS's `AppTab`). */
public enum class AppTab {
    STATISTICS,
    SESSIONS,
    SETTINGS,
    LEARN
}

/** One tab's visibility and place in the `tabs` list (iOS's `TabConfig`). */
public data class TabSetting(val tab: AppTab, val isVisible: Boolean, val order: Int) {
    public companion object {
        /** Every tab, visible, in declaration order. */
        public val defaults: List<TabSetting> = AppTab.entries.mapIndexed { index, tab -> TabSetting(tab, true, index) }
    }
}

/**
 * The Learn tab (iOS's `LearnTabConfig`, the `feature_learn` value): whether it shows, the page it
 * opens (none: "No content available."), and where it sits among the tabs.
 */
public data class LearnTab(val isVisible: Boolean, val url: String?, val order: Int = DEFAULT_ORDER) {
    public companion object {
        /** After Sessions, before Settings. */
        public const val DEFAULT_ORDER: Int = 2
    }
}

/**
 * Update thresholds (iOS's `UpdateGate`): below [minimumVersion] the app asks for an update and
 * goes no further; below [recommendedVersion] it suggests one. Dot-separated numbers.
 */
public data class UpdateGate(val minimumVersion: String, val recommendedVersion: String) {
    public companion object {
        /** No gate: 0.0.0 is below every shipped version. */
        public val NONE: UpdateGate = UpdateGate("0.0.0", "0.0.0")
    }
}
