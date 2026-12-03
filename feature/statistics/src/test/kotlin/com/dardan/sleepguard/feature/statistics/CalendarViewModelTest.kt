package com.dardan.sleepguard.feature.statistics

import com.dardan.sleepguard.core.domain.rules.summary
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val night = nightOn(0) // 2001-01-01 23:00 UTC
    private val viewModel by lazy { CalendarViewModel(FakeNightRepository(listOf(night)), testClock) }

    private fun TestScope.loaded(): CalendarUiState.Loaded {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return assertIs(viewModel.uiState.value)
    }

    private val state get() = assertIs<CalendarUiState.Loaded>(viewModel.uiState.value)

    @Test
    fun `opens on today's month with today selected`() = runTest {
        val loaded = loaded()

        assertEquals(YearMonth.of(2001, 1), loaded.month.month)
        assertEquals(listOf(night.summary()), loaded.month.nights)
        assertEquals(LocalDate.of(2001, 1, 3), loaded.selectedDay)
        assertNull(loaded.selectedNight)
    }

    @Test
    fun `selecting a day with a night shows it`() = runTest {
        loaded()

        viewModel.onDaySelected(LocalDate.of(2001, 1, 1))

        assertEquals(night.summary(), state.selectedNight)
    }

    @Test
    fun `months move back and forth, and Today returns`() = runTest {
        loaded()

        viewModel.onPreviousMonth()
        assertEquals(YearMonth.of(2000, 12), state.month.month)
        assertEquals(emptyList(), state.month.nights)

        viewModel.onNextMonth()
        viewModel.onNextMonth()
        viewModel.onDaySelected(LocalDate.of(2001, 2, 14))
        assertEquals(YearMonth.of(2001, 2), state.month.month)

        viewModel.onToday()
        assertEquals(YearMonth.of(2001, 1), state.month.month)
        assertEquals(LocalDate.of(2001, 1, 3), state.selectedDay)
    }
}
