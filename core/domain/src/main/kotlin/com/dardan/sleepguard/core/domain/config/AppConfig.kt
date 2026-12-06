package com.dardan.sleepguard.core.domain.config

/**
 * The remote configuration in effect (iOS's `AppConfig`, ADR 0017): feature flags, the tabs, the
 * Learn tab and the update gate. Every value has a built-in default, so the app works offline.
 */
public data class AppConfig(
    /** Remote values by flag; a flag absent here takes its [FeatureFlag.defaultValue]. */
    val flags: Map<FeatureFlag, Boolean>,
    val tabs: List<TabSetting>,
    /** `null`: no Learn tab. */
    val learn: LearnTab?,
    val updateGate: UpdateGate
) {
    public fun isEnabled(flag: FeatureFlag): Boolean = flags[flag] ?: flag.defaultValue

    /**
     * The tabs to show, in order. Learn is placed only by [learn], never by [tabs], so it shows
     * once and only when [learn] says so. A list that shows nothing falls back to every other tab
     * in declaration order.
     */
    public val visibleTabs: List<AppTab>
        get() {
            val listed = tabs.filter { it.isVisible && it.tab != AppTab.LEARN }.sortedBy { it.order }.map { it.tab }
            val visible = listed.ifEmpty { AppTab.entries.filter { it != AppTab.LEARN } }.toMutableList()
            if (learn?.isVisible == true) visible.add(learn.order.coerceIn(0, visible.size), AppTab.LEARN)
            return visible
        }

    public companion object {
        /** Before any remote value: every flag on, every tab, no gate, and a brand's [learn]. */
        public fun defaults(learn: LearnTab?): AppConfig =
            AppConfig(emptyMap(), TabSetting.defaults, learn, UpdateGate.NONE)
    }
}
