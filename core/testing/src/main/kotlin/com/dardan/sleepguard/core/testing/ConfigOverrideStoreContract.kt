package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.config.AppTab
import com.dardan.sleepguard.core.domain.config.ConfigOverrides
import com.dardan.sleepguard.core.domain.config.FeatureFlag
import com.dardan.sleepguard.core.domain.config.LearnTab
import com.dardan.sleepguard.core.domain.config.TabSetting
import com.dardan.sleepguard.core.domain.config.UpdateGate
import com.dardan.sleepguard.core.domain.port.ConfigOverrideStore
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

/** What every [ConfigOverrideStore] promises. The fake and the DataStore adapter each extend this class. */
public abstract class ConfigOverrideStoreContract {
    /** An empty store. */
    protected abstract fun createStore(): ConfigOverrideStore

    private val every = ConfigOverrides(
        flags = mapOf(FeatureFlag.TRENDS to false, FeatureFlag.NOTIFICATIONS to true),
        tabs = listOf(TabSetting(AppTab.SETTINGS, true, 0), TabSetting(AppTab.SESSIONS, false, 1)),
        learn = LearnTab(isVisible = true, url = "https://example.com/learn", order = 0),
        updateGate = UpdateGate("0.0.0", "99.0.0")
    )

    @Test
    public fun `an empty store has no overrides`(): Unit = runTest {
        assertEquals(ConfigOverrides.NONE, createStore().observe().first())
    }

    @Test
    public fun `an update is read back whole`(): Unit = runTest {
        val store = createStore()
        store.update { every }
        assertEquals(every, store.observe().first())
    }

    @Test
    public fun `an update transforms the current overrides`(): Unit = runTest {
        val store = createStore()
        store.update { every }
        store.update { it.copy(flags = it.flags + (FeatureFlag.TRENDS to true)) }
        assertEquals(true, store.observe().first().flags[FeatureFlag.TRENDS])
        assertEquals(every.tabs, store.observe().first().tabs)
    }

    @Test
    public fun `a Learn override without a page keeps no page`(): Unit = runTest {
        val store = createStore()
        store.update { it.copy(learn = LearnTab(isVisible = false, url = null, order = 3)) }
        assertEquals(LearnTab(isVisible = false, url = null, order = 3), store.observe().first().learn)
    }

    @Test
    public fun `a reset clears every override`(): Unit = runTest {
        val store = createStore()
        store.update { every }
        store.update { ConfigOverrides.NONE }
        assertEquals(ConfigOverrides.NONE, store.observe().first())
    }
}
