package com.dardan.sleepguard.core.domain.config

import kotlin.test.assertEquals
import org.junit.Test

class ConfigOverridesTest {
    private val remote = AppConfig(
        flags = mapOf(FeatureFlag.TRENDS to false, FeatureFlag.CALENDAR to false),
        tabs = TabSetting.defaults,
        learn = LearnTab(isVisible = true, url = "https://example.com/learn"),
        updateGate = UpdateGate("1.0.0", "1.2.0")
    )

    @Test
    fun `no overrides leave the remote values as they are`() {
        assertEquals(remote, ConfigOverrides.NONE.applyTo(remote))
    }

    @Test
    fun `an overridden flag wins, and the other remote flags stay`() {
        val config = ConfigOverrides(flags = mapOf(FeatureFlag.TRENDS to true)).applyTo(remote)

        assertEquals(true, config.isEnabled(FeatureFlag.TRENDS))
        assertEquals(false, config.isEnabled(FeatureFlag.CALENDAR))
        assertEquals(true, config.isEnabled(FeatureFlag.SLEEP_SCORE))
    }

    @Test
    fun `overridden tabs, Learn and update gate replace the remote ones`() {
        val tabs = listOf(TabSetting(AppTab.SETTINGS, true, 0), TabSetting(AppTab.STATISTICS, false, 1))
        val learn = LearnTab(isVisible = false, url = null, order = 0)
        val gate = UpdateGate("99.0.0", "99.0.0")

        val config = ConfigOverrides(tabs = tabs, learn = learn, updateGate = gate).applyTo(remote)

        assertEquals(tabs, config.tabs)
        assertEquals(learn, config.learn)
        assertEquals(gate, config.updateGate)
        assertEquals(remote.flags, config.flags)
    }
}
