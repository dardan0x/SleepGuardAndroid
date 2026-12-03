package com.dardan.sleepguard.feature.statistics

import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import java.time.Clock
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.days
import kotlin.time.toJavaDuration
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TrendsViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    // Twenty nights, one a day; the clock is the morning after the last.
    private val nights = (0 until 20).map { nightOn(it) }
    private val clock = Clock.offset(testClock, 18.days.toJavaDuration())

    @Test
    fun `starts on the week, and the month widens the period`() = runTest {
        val viewModel = TrendsViewModel(FakeNightRepository(nights), clock)
        assertEquals(TrendsUiState.Loading, viewModel.uiState.value)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        val week = assertIs<TrendsUiState.Loaded>(viewModel.uiState.value)
        assertEquals(TrendsRange.WEEK, week.range)
        assertEquals(7, week.period.nights.size)
        assertEquals(week.period.nights.map { it.id }, week.bars.map { it.nights.single().id })

        viewModel.onRangeSelected(TrendsRange.MONTH)

        val month = assertIs<TrendsUiState.Loaded>(viewModel.uiState.value)
        assertEquals(TrendsRange.MONTH, month.range)
        assertEquals(20, month.period.nights.size)
        assertEquals(ZoneOffset.UTC, clock.zone)
    }
}
