package com.dardan.sleepguard.adapter.persistence.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.dardan.sleepguard.core.domain.config.AppTab
import com.dardan.sleepguard.core.domain.config.ConfigOverrides
import com.dardan.sleepguard.core.domain.config.FeatureFlag
import com.dardan.sleepguard.core.domain.config.TabSetting
import com.dardan.sleepguard.core.domain.config.UpdateGate
import com.dardan.sleepguard.core.domain.port.ConfigOverrideStore
import com.dardan.sleepguard.core.testing.ConfigOverrideStoreContract
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** The DataStore store keeps the contract's promises; the update gate outlives no instance. */
@OptIn(ExperimentalCoroutinesApi::class) // UnconfinedTestDispatcher: a store is made outside runTest
class DataStoreConfigOverrideStoreTest : ConfigOverrideStoreContract() {
    @get:Rule
    val temporary = TemporaryFolder()

    private val scope = CoroutineScope(UnconfinedTestDispatcher() + Job())
    private val dataStore: DataStore<Preferences> by lazy {
        PreferenceDataStoreFactory.create(scope = scope) { File(temporary.root, "config-overrides.preferences_pb") }
    }

    override fun createStore(): ConfigOverrideStore = DataStoreConfigOverrideStore(dataStore)

    @After
    fun closeStore() = scope.cancel()

    @Test
    fun `flags, tabs and Learn outlive the instance, the update gate doesn't`() = runTest {
        val tabs = listOf(TabSetting(AppTab.SETTINGS, true, 0))
        createStore().update {
            ConfigOverrides(mapOf(FeatureFlag.TRENDS to false), tabs, updateGate = UpdateGate("99.0.0", "99.0.0"))
        }

        val reopened = createStore().observe().first()

        assertEquals(mapOf(FeatureFlag.TRENDS to false), reopened.flags)
        assertEquals(tabs, reopened.tabs)
        assertNull(reopened.updateGate)
    }

    @Test
    fun `a stored tab that isn't one is skipped`() = runTest {
        dataStore.edit { it[ConfigOverridesCodec.TABS] = "SETTINGS:true:0,PROFILE:true:1,SESSIONS:false:x" }

        assertEquals(listOf(TabSetting(AppTab.SETTINGS, true, 0)), createStore().observe().first().tabs)
    }
}
