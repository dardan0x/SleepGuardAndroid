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
    /** What the gate says to the app at [version] (iOS's `UpdateGateView.state`). */
    public fun status(version: String): UpdateStatus = when {
        isLower(version, minimumVersion) -> UpdateStatus.REQUIRED
        isLower(version, recommendedVersion) -> UpdateStatus.RECOMMENDED
        else -> UpdateStatus.CURRENT
    }

    public companion object {
        /** No gate: 0.0.0 is below every shipped version. */
        public val NONE: UpdateGate = UpdateGate("0.0.0", "0.0.0")
    }
}

/** Where the running version stands against an [UpdateGate]. */
public enum class UpdateStatus {
    /** At or above both thresholds: nothing to show. */
    CURRENT,

    /** Below the recommended version: a prompt the user can put off. */
    RECOMMENDED,

    /** Below the minimum version: the app goes no further until updated. */
    REQUIRED
}

/**
 * iOS's `isVersionLower(than:)`: dot-separated numbers compared in order, a missing part as 0
 * ("1.4" equals "1.4.0") and a part that isn't a number as 0.
 */
internal fun isLower(version: String, than: String): Boolean {
    val left = version.split('.').map { it.toIntOrNull() ?: 0 }
    val right = than.split('.').map { it.toIntOrNull() ?: 0 }
    val difference = (0 until maxOf(left.size, right.size))
        .map { left.getOrElse(it) { 0 } compareTo right.getOrElse(it) { 0 } }
        .firstOrNull { it != 0 }
    return difference != null && difference < 0
}
