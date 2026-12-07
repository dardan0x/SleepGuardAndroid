package com.dardan.sleepguard.adapter.persistence.datastore

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.dardan.sleepguard.core.domain.config.AppTab
import com.dardan.sleepguard.core.domain.config.ConfigOverrides
import com.dardan.sleepguard.core.domain.config.FeatureFlag
import com.dardan.sleepguard.core.domain.config.LearnTab
import com.dardan.sleepguard.core.domain.config.TabSetting

/**
 * The kept part of [ConfigOverrides] in DataStore: flags, tabs and Learn (the update gate is never
 * written). A flag is `flag.<key>`; the tabs are one string, `TAB:visible:order` joined by commas;
 * Learn is three keys, present only when it is overridden. A tab that isn't one reads as absent.
 */
internal object ConfigOverridesCodec {
    val TABS = stringPreferencesKey("tabs")
    val LEARN_VISIBLE = booleanPreferencesKey("learn.visible")
    val LEARN_URL = stringPreferencesKey("learn.url")
    val LEARN_ORDER = intPreferencesKey("learn.order")

    fun flag(flag: FeatureFlag): Preferences.Key<Boolean> = booleanPreferencesKey("flag.${flag.key}")

    fun read(stored: Preferences): ConfigOverrides = ConfigOverrides(
        flags = FeatureFlag.entries.mapNotNull { flag -> stored[flag(flag)]?.let { flag to it } }.toMap(),
        tabs = stored[TABS]?.let(::readTabs),
        learn = stored[LEARN_VISIBLE]?.let {
            LearnTab(
                it,
                stored[LEARN_URL],
                stored[LEARN_ORDER] ?: LearnTab.DEFAULT_ORDER
            )
        }
    )

    fun write(overrides: ConfigOverrides, stored: MutablePreferences) {
        FeatureFlag.entries.forEach { flag ->
            val value = overrides.flags[flag]
            if (value == null) stored.remove(flag(flag)) else stored[flag(flag)] = value
        }
        val tabs = overrides.tabs
        if (tabs == null) stored.remove(TABS) else stored[TABS] = writeTabs(tabs)
        val learn = overrides.learn
        if (learn == null) {
            stored.remove(LEARN_VISIBLE)
            stored.remove(LEARN_ORDER)
        } else {
            stored[LEARN_VISIBLE] = learn.isVisible
            stored[LEARN_ORDER] = learn.order
        }
        val url = learn?.url
        if (url == null) stored.remove(LEARN_URL) else stored[LEARN_URL] = url
    }

    private fun writeTabs(tabs: List<TabSetting>): String =
        tabs.joinToString(",") { "${it.tab.name}:${it.isVisible}:${it.order}" }

    private fun readTabs(text: String): List<TabSetting> = text.split(',').mapNotNull { part ->
        val (name, visible, order) = part.split(':').takeIf { it.size == TAB_FIELDS } ?: return@mapNotNull null
        val tab = AppTab.entries.firstOrNull { it.name == name }
        val position = order.toIntOrNull()
        if (tab == null || position == null) null else TabSetting(tab, visible.toBoolean(), position)
    }

    private const val TAB_FIELDS = 3
}
