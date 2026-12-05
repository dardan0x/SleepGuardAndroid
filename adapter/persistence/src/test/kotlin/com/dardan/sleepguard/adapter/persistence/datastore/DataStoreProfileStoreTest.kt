package com.dardan.sleepguard.adapter.persistence.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.dardan.sleepguard.core.domain.port.ProfileStore
import com.dardan.sleepguard.core.domain.profile.SleepProfile
import com.dardan.sleepguard.core.testing.ProfileStoreContract
import java.io.File
import java.time.LocalTime
import kotlin.test.assertEquals
import kotlin.test.assertFalse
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

/** The DataStore store keeps the contract's promises, with iOS's keys and values. */
@OptIn(ExperimentalCoroutinesApi::class) // UnconfinedTestDispatcher: a store is made outside runTest
class DataStoreProfileStoreTest : ProfileStoreContract() {
    @get:Rule
    val temporary = TemporaryFolder()

    private val scope = CoroutineScope(UnconfinedTestDispatcher() + Job())
    private val dataStore: DataStore<Preferences> by lazy {
        PreferenceDataStoreFactory.create(scope = scope) { File(temporary.root, "profile.preferences_pb") }
    }

    override fun createStore(): ProfileStore = DataStoreProfileStore(dataStore)

    @After
    fun closeStore() = scope.cancel()

    @Test
    fun `invalid stored values read as the defaults`() = runTest {
        dataStore.edit {
            it[ProfileCodec.BIOLOGICAL_SEX] = "other"
            it[ProfileCodec.GOAL] = "sleepMore"
            it[ProfileCodec.OCCUPATION] = ""
            it[ProfileCodec.BEDTIME_MINUTES] = 24 * 60
        }
        assertEquals(SleepProfile(), createStore().observe().first())
    }

    @Test
    fun `values are stored as iOS stores them, and an empty field has no key`() = runTest {
        val store = createStore()
        store.update {
            it.copy(
                firstName = "Sam",
                goal = SleepProfile.Goal.MORE_CONSISTENT,
                screensBeforeBed = SleepProfile.Frequency.OFTEN,
                targetBedtime = LocalTime.of(22, 30),
                hobbies = listOf("reading", "running")
            )
        }
        val stored = dataStore.data.first()
        assertEquals("Sam", stored[ProfileCodec.FIRST_NAME])
        assertEquals("moreConsistent", stored[ProfileCodec.GOAL])
        assertEquals("often", stored[ProfileCodec.SCREENS])
        assertEquals(22 * 60 + 30, stored[ProfileCodec.BEDTIME_MINUTES])
        assertEquals("reading, running", stored[ProfileCodec.HOBBIES])
        store.update { it.copy(firstName = null, hobbies = emptyList()) }
        val emptied = dataStore.data.first()
        assertFalse(ProfileCodec.FIRST_NAME in emptied)
        assertFalse(ProfileCodec.HOBBIES in emptied)
    }
}
