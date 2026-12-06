package com.dardan.sleepguard.core.testing

import app.cash.turbine.test
import com.dardan.sleepguard.core.domain.port.ProfileStore
import com.dardan.sleepguard.core.domain.profile.SleepProfile
import java.time.LocalTime
import kotlin.test.assertEquals
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

/**
 * What every [ProfileStore] promises (SleepFiles' `theProfileRoundTripsAndClears`, as far as it
 * holds for any store). The fake and the DataStore adapter each extend this class.
 */
public abstract class ProfileStoreContract {
    protected abstract fun createStore(): ProfileStore

    /** Every field away from its default. */
    private val filled = SleepProfile(
        firstName = "Sam",
        birthYear = 1990,
        biologicalSex = SleepProfile.BiologicalSex.FEMALE,
        heightCm = 170.5,
        weightKg = 64.0,
        targetBedtime = LocalTime.of(23, 15),
        targetSleepHours = 7.5,
        goal = SleepProfile.Goal.SNORE_LESS,
        caffeine = SleepProfile.Caffeine.HEAVY,
        alcohol = SleepProfile.Alcohol.REGULAR,
        exercise = SleepProfile.Frequency.OFTEN,
        stress = SleepProfile.Stress.HIGH,
        screensBeforeBed = SleepProfile.Frequency.RARELY,
        hobbies = listOf("reading", "running"),
        occupation = SleepProfile.Occupation.SHIFT
    )

    @Test
    public fun `nothing stored is the empty profile`(): Unit = runTest {
        assertEquals(SleepProfile(), createStore().observe().first())
    }

    @Test
    public fun `a saved profile loads back equal`(): Unit = runTest {
        val store = createStore()
        store.update { filled }
        assertEquals(filled, store.observe().first())
    }

    @Test
    public fun `emptying fields loads back empty`(): Unit = runTest {
        val store = createStore()
        store.update { filled }
        store.update { SleepProfile() }
        assertEquals(SleepProfile(), store.observe().first())
    }

    @Test
    public fun `one field at a time keeps the others`(): Unit = runTest {
        val store = createStore()
        store.update { filled }
        store.update { it.copy(goal = SleepProfile.Goal.SLEEP_DEEPER) }
        assertEquals(filled.copy(goal = SleepProfile.Goal.SLEEP_DEEPER), store.observe().first())
    }

    @Test
    public fun `observers see each change`(): Unit = runTest {
        val store = createStore()
        store.observe().test {
            assertEquals(SleepProfile(), awaitItem())
            store.update { it.copy(firstName = "Sam") }
            assertEquals(SleepProfile(firstName = "Sam"), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    public fun `concurrent updates all apply`(): Unit = runTest {
        val store = createStore()
        val updates = List(CONCURRENT_UPDATES) {
            async { store.update { it.copy(birthYear = (it.birthYear ?: 0) + 1) } }
        }
        updates.awaitAll()
        assertEquals(CONCURRENT_UPDATES, store.observe().first().birthYear)
    }

    private companion object {
        const val CONCURRENT_UPDATES = 10
    }
}
