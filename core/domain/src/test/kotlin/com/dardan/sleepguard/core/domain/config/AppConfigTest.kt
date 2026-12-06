package com.dardan.sleepguard.core.domain.config

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test

/**
 * iOS's `LearnTabOrderTests` (Learn shows only when `feature_learn` says so, once, at its order;
 * the tab list never adds it), with the tab list's order and fallback, and the flags.
 */
class AppConfigTest {
    private fun config(tabs: List<TabSetting> = emptyList(), learn: LearnTab?) =
        AppConfig(emptyMap(), tabs, learn, UpdateGate.NONE)

    @Test
    fun `default tabs leave Learn out when it is off`() {
        val tabs = config(TabSetting.defaults, LearnTab(isVisible = false, url = null)).visibleTabs
        assertFalse(AppTab.LEARN in tabs)
        assertTrue(tabs.isNotEmpty())
    }

    @Test
    fun `Learn on shows it once at its order`() {
        val tabs = config(learn = LearnTab(isVisible = true, url = "https://example.com", order = 1)).visibleTabs
        assertEquals(1, tabs.count { it == AppTab.LEARN })
        assertEquals(1, tabs.indexOf(AppTab.LEARN))
    }

    @Test
    fun `a list that hides everything falls back without Learn`() {
        val hidden = AppTab.entries.map { TabSetting(it, isVisible = false, order = 0) }
        assertEquals(AppTab.entries.filter { it != AppTab.LEARN }, config(hidden, learn = null).visibleTabs)
    }

    @Test
    fun `a list that shows Learn still defers to its config`() {
        val list = AppTab.entries.mapIndexed { index, tab -> TabSetting(tab, isVisible = true, order = index) }
        assertFalse(AppTab.LEARN in config(list, learn = null).visibleTabs)
        val on = config(list, LearnTab(isVisible = true, url = null, order = 9)).visibleTabs
        assertEquals(1, on.count { it == AppTab.LEARN })
        assertEquals(AppTab.LEARN, on.last())
    }

    @Test
    fun `the list hides and orders tabs, and Learn's default order puts it before Settings`() {
        val list = listOf(
            TabSetting(AppTab.SETTINGS, isVisible = true, order = 0),
            TabSetting(AppTab.STATISTICS, isVisible = true, order = 1),
            TabSetting(AppTab.SESSIONS, isVisible = false, order = 2)
        )
        assertEquals(listOf(AppTab.SETTINGS, AppTab.STATISTICS), config(list, learn = null).visibleTabs)
        assertEquals(
            listOf(AppTab.STATISTICS, AppTab.SESSIONS, AppTab.LEARN, AppTab.SETTINGS),
            AppConfig.defaults(LearnTab(isVisible = true, url = null)).visibleTabs
        )
    }

    @Test
    fun `a negative order puts Learn first`() {
        assertEquals(
            AppTab.LEARN,
            config(learn = LearnTab(isVisible = true, url = null, order = -3)).visibleTabs.first()
        )
    }

    @Test
    fun `a flag is on until a value says otherwise`() {
        val config = AppConfig.defaults(learn = null).copy(flags = mapOf(FeatureFlag.SLEEP_BRIEFING to false))
        assertFalse(config.isEnabled(FeatureFlag.SLEEP_BRIEFING))
        assertTrue(config.isEnabled(FeatureFlag.NOTIFICATIONS))
    }

    @Test
    fun `the defaults gate nothing and keep the brand's Learn tab`() {
        val learn = LearnTab(isVisible = true, url = "https://example.com/learn")
        val defaults = AppConfig.defaults(learn)
        assertEquals(UpdateGate("0.0.0", "0.0.0"), defaults.updateGate)
        assertEquals(learn, defaults.learn)
        assertTrue(FeatureFlag.entries.all(defaults::isEnabled))
    }
}
