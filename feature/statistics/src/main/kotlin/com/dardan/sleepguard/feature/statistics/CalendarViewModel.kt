package com.dardan.sleepguard.feature.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.rules.CalendarMonth
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** The calendar, live: the month shown and the day selected, both starting at today. */
public class CalendarViewModel(nights: NightRepository, private val clock: Clock) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now(clock))
    private val selectedDay = MutableStateFlow(LocalDate.now(clock))

    public val uiState: StateFlow<CalendarUiState> =
        combine(nights.observeSummaries(), month, selectedDay) { list, month, day ->
            CalendarUiState.Loaded(
                month = CalendarMonth.of(month, list, clock.zone),
                selectedDay = day,
                selectedNight = CalendarMonth.nightOn(day, list, clock.zone),
                nights = list,
                zone = clock.zone
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(KEEP_ALIVE_MS), CalendarUiState.Loading)

    public fun onPreviousMonth() {
        month.value = month.value.minusMonths(1)
    }

    public fun onNextMonth() {
        month.value = month.value.plusMonths(1)
    }

    /** A day in the grid, which may be in a neighbouring month; the month stays. */
    public fun onDaySelected(day: LocalDate) {
        selectedDay.value = day
    }

    /** This month, today selected. */
    public fun onToday() {
        month.value = YearMonth.now(clock)
        selectedDay.value = LocalDate.now(clock)
    }
}
