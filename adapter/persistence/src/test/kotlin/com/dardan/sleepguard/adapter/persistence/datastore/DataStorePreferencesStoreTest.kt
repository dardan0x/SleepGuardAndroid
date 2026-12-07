package com.dardan.sleepguard.adapter.persistence.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.dardan.sleepguard.core.domain.detection.DetectionSensitivity
import com.dardan.sleepguard.core.domain.interrupter.SnoreInterrupterMode
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.testing.PreferencesStoreContract
import java.io.File
import java.time.Instant
import kotlin.test.assertEquals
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

/** The DataStore store keeps the contract's promises, and reads what iOS would read as defaults the same way. */
@OptIn(ExperimentalCoroutinesApi::class) // UnconfinedTestDispatcher: a store is made outside runTest
class DataStorePreferencesStoreTest : PreferencesStoreContract() {
    @get:Rule
    val temporary = TemporaryFolder()

    private val scope = CoroutineScope(UnconfinedTestDispatcher() + Job())
    private val dataStore: DataStore<Preferences> by lazy {
        PreferenceDataStoreFactory.create(scope = scope) { File(temporary.root, "settings.preferences_pb") }
    }

    override fun createStore(): PreferencesStore = DataStorePreferencesStore(dataStore)

    @After
    fun closeStore() = scope.cancel()

    @Test
    fun `invalid stored values read as the defaults`() = runTest {
        dataStore.edit {
            it[PreferencesCodec.SENSITIVITY] = "loudest"
            it[PreferencesCodec.STORAGE_LIMIT_MB] = 0
            it[PreferencesCodec.MAX_DAYS] = -1
            it[PreferencesCodec.RECORDING_DELAY] = 20
            it[PreferencesCodec.INTERRUPTER_MODE] = "loud"
            it[PreferencesCodec.MELODY_ID] = 0
        }
        assertEquals(SleepPreferences(), createStore().observe().first())
    }

    @Test
    fun `values are stored as iOS stores them`() = runTest {
        createStore().update {
            it.copy(
                sensitivity = DetectionSensitivity.HIGH,
                storageLimitMegabytes = 250,
                recordingDelayMinutes = 30,
                hasCompletedOnboarding = true,
                syncToHealth = true,
                enhancedSleepTracking = true,
                interrupterMode = SnoreInterrupterMode.FIFTEEN_SECONDS,
                melodyId = 3,
                hasCompletedProfile = true,
                profilePromptDismissCount = 2,
                briefingEnabled = false,
                lastBriefingShown = Instant.ofEpochMilli(1_700_000_000_000),
                lastSoftUpdatePromptVersion = "1.5.0"
            )
        }
        val stored = dataStore.data.first()
        assertEquals("high", stored[PreferencesCodec.SENSITIVITY])
        assertEquals(250, stored[PreferencesCodec.STORAGE_LIMIT_MB])
        assertEquals(30, stored[PreferencesCodec.RECORDING_DELAY])
        assertEquals(true, stored[PreferencesCodec.HAS_COMPLETED_ONBOARDING])
        assertEquals(true, stored[booleanPreferencesKey("syncToHealthKit")])
        assertEquals(true, stored[booleanPreferencesKey("enhancedSleepTracking")])
        assertEquals("fifteenSeconds", stored[stringPreferencesKey("snoreInterrupterMode")])
        assertEquals(3, stored[intPreferencesKey("snoreInterrupterMelodyID")])
        assertEquals(true, stored[booleanPreferencesKey("hasCompletedProfile")])
        assertEquals(2, stored[intPreferencesKey("profilePromptDismissCount")])
        assertEquals(false, stored[booleanPreferencesKey("briefingEnabled")])
        assertEquals(1_700_000_000_000, stored[longPreferencesKey("lastBriefingShownDate")])
        assertEquals("1.5.0", stored[stringPreferencesKey("lastSoftUpdatePromptVersion")])
    }
}
