package com.dardan.sleepguard.feature.statistics

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.rules.NightDashboard
import com.dardan.sleepguard.core.domain.rules.NightDay
import com.dardan.sleepguard.core.domain.rules.summary
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import com.dardan.sleepguard.core.testing.Sample
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.toJavaDuration
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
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

    @Test
    fun `starts loading`() {
        assertEquals(StatisticsUiState.Loading, StatisticsViewModel(FakeNightRepository(), testClock).uiState.value)
    }

    @Test
    fun `is empty without nights`() = runTest {
        val viewModel = StatisticsViewModel(FakeNightRepository(), testClock)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        assertEquals(StatisticsUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `shows the dashboard of the stored nights on the clock's time and zone, and follows saves`() = runTest {
        val first = nightOn(0)
        val nights = FakeNightRepository(listOf(first))
        val viewModel = StatisticsViewModel(nights, testClock)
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
