package com.dardan.sleepguard.core.testing

import app.cash.turbine.test
import com.dardan.sleepguard.core.domain.detection.DetectionSensitivity
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import kotlin.test.assertEquals
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

/**
 * What every [PreferencesStore] promises (SleepSettings' `PreferencesDefaultsTests`, as far as
 * they hold for any store). The fake and the DataStore adapter each extend this class.
 */
public abstract class PreferencesStoreContract {
    protected abstract fun createStore(): PreferencesStore

    private val changed = SleepPreferences(
        sensitivity = DetectionSensitivity.HIGH,
        detectSleepTalking = true,
        limitStorage = false,
        storageLimitMegabytes = 1000,
        limitDays = false,
        maxDays = 90
    )

    @Test
    public fun `nothing stored is every default`(): Unit = runTest {
        assertEquals(SleepPreferences(), createStore().observe().first())
    }

    @Test
    public fun `a saved value loads back equal`(): Unit = runTest {
        val store = createStore()
        store.update { changed }
        assertEquals(changed, store.observe().first())
    }

    @Test
    public fun `one setting at a time keeps the others`(): Unit = runTest {
        val store = createStore()
        store.update { changed }
        store.update { it.copy(maxDays = 14) }
        assertEquals(changed.copy(maxDays = 14), store.observe().first())
    }

    @Test
    public fun `observers see each change`(): Unit = runTest {
        val store = createStore()
        store.observe().test {
            assertEquals(SleepPreferences(), awaitItem())
            store.update { it.copy(detectSleepTalking = true) }
            assertEquals(SleepPreferences(detectSleepTalking = true), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    public fun `concurrent updates all apply`(): Unit = runTest {
        val store = createStore()
        val updates = List(CONCURRENT_UPDATES) { async { store.update { it.copy(maxDays = it.maxDays + 1) } } }
        updates.awaitAll()
        assertEquals(SleepPreferences().maxDays + CONCURRENT_UPDATES, store.observe().first().maxDays)
    }

    private companion object {
        const val CONCURRENT_UPDATES = 10
    }
}
