package com.dardan.sleepguard.feature.statistics

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.profile.SleepProfile
import com.dardan.sleepguard.core.domain.rules.NightDashboard
import com.dardan.sleepguard.core.domain.rules.NightDay
import com.dardan.sleepguard.core.domain.rules.summary
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.FakeProfileStore
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import com.dardan.sleepguard.core.testing.Sample
import java.io.IOException
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.toJavaDuration
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

/** A night that started [daysAfter] days after `Sample.start` (2001-01-01 23:00 UTC). */
internal fun nightOn(daysAfter: Int, hours: Double = 8.0): Night =
    Sample.night(hours = hours, start = Sample.start.plus((daysAfter * 24).hours.toJavaDuration()))

/** 2001-01-03 08:00 UTC: the morning after the night of day 1. */
internal val testClock: Clock = Clock.fixed(Instant.parse("2001-01-03T08:00:00Z"), ZoneOffset.UTC)

@OptIn(ExperimentalCoroutinesApi::class)
class StatisticsViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val profiles = FakeProfileStore()
    private val preferences = FakePreferencesStore()

    /** A draw that always shows the prompt when the rule allows: a low roll and heads. */
    private val showing = object : Random() {
        override fun nextBits(bitCount: Int): Int = 0

        override fun nextDouble(): Double = 0.0

        override fun nextBoolean(): Boolean = true
    }

    private fun statistics(nights: FakeNightRepository, random: Random = showing) =
        StatisticsViewModel(nights, testClock, profiles, preferences, random)

    private fun TestScope.loaded(viewModel: StatisticsViewModel): StatisticsUiState.Loaded {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return assertIs<StatisticsUiState.Loaded>(viewModel.uiState.value)
    }

    private val threeFullNights = FakeNightRepository(listOf(nightOn(0), nightOn(1), nightOn(-1)))

    @Test
    fun `the profile prompt shows after three full nights while the profile is under half complete`() = runTest {
        val viewModel = statistics(threeFullNights)
        assertTrue(loaded(viewModel).showsProfilePrompt)
        profiles.current.value =
            SleepProfile(
                firstName = "Sam",
                birthYear = 1990,
                heightCm = 180.0,
                weightKg = 80.0,
                hobbies = listOf("chess")
            )
        assertFalse(assertIs<StatisticsUiState.Loaded>(viewModel.uiState.value).showsProfilePrompt)
    }

    @Test
    fun `short nights don't count towards the prompt`() = runTest {
        val nights = FakeNightRepository(listOf(nightOn(0), nightOn(1), nightOn(-1, hours = 0.25)))
        assertFalse(loaded(statistics(nights)).showsProfilePrompt)
    }

    @Test
    fun `a losing draw keeps the prompt away`() = runTest {
        val tails = object : Random() {
            override fun nextBits(bitCount: Int): Int = 0

            override fun nextBoolean(): Boolean = false
        }
        assertFalse(loaded(statistics(threeFullNights, tails)).showsProfilePrompt)
    }

    @Test
    fun `dismissing hides the prompt and counts the dismissal`() = runTest {
        val viewModel = statistics(threeFullNights)
        loaded(viewModel)
        viewModel.onProfilePromptDismissed()
        assertFalse(assertIs<StatisticsUiState.Loaded>(viewModel.uiState.value).showsProfilePrompt)
        assertEquals(1, preferences.current.value.profilePromptDismissCount)
    }

    @Test
    fun `a dismissal that can't be stored brings the prompt back`() = runTest {
        val viewModel = statistics(threeFullNights)
        loaded(viewModel)
        preferences.failure = IOException("disk full")
        viewModel.onProfilePromptDismissed()
        assertTrue(assertIs<StatisticsUiState.Loaded>(viewModel.uiState.value).showsProfilePrompt)
        assertEquals(0, preferences.current.value.profilePromptDismissCount)
    }

    @Test
    fun `starts loading`() {
        assertEquals(StatisticsUiState.Loading, statistics(FakeNightRepository()).uiState.value)
    }

    @Test
    fun `is empty without nights`() = runTest {
        val viewModel = statistics(FakeNightRepository())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        assertEquals(StatisticsUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `shows the dashboard of the stored nights on the clock's time and zone, and follows saves`() = runTest {
        val first = nightOn(0)
        val nights = FakeNightRepository(listOf(first))
        val viewModel = statistics(nights)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        val loaded = assertIs<StatisticsUiState.Loaded>(viewModel.uiState.value)
        val expected = checkNotNull(NightDashboard.make(listOf(first.summary()), testClock.instant(), ZoneOffset.UTC))
        assertEquals(expected, loaded.dashboard)
        assertEquals(expected.week(testClock.instant(), ZoneOffset.UTC), loaded.week)
        assertEquals(NightDay.days(expected.recent, ZoneOffset.UTC), loaded.chartDays)

        val second = nightOn(1)
        nights.save(second, second.summary(), "test")
        val updated = assertIs<StatisticsUiState.Loaded>(viewModel.uiState.value)
        assertEquals(second.id, updated.dashboard.latest.id)
        assertTrue(updated.dashboard.isLastNight)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class LastSevenNightsViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    @Test
    fun `shows the most recent seven days and no trend under eight`() = runTest {
        val nights = (0 until 9).map { nightOn(it) }
        val viewModel = LastSevenNightsViewModel(FakeNightRepository(nights), ZoneOffset.UTC)
        assertEquals(LastSevenNightsUiState.Loading, viewModel.uiState.value)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        val loaded = assertIs<LastSevenNightsUiState.Loaded>(viewModel.uiState.value)
        assertEquals(nights.drop(2).map { it.id }, loaded.stats.days.map { it.nights.single().id })
        // Equal scores (the same night shape every day): both weeks match, so no trend.
        assertEquals(null, loaded.trend)
    }
}
