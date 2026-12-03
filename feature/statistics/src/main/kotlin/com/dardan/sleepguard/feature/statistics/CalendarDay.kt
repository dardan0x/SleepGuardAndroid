package com.dardan.sleepguard.feature.statistics

import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.rules.CalendarMonth
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/** One cell of the calendar grid. */
internal data class CalendarDay(
    val date: LocalDate,
    val isInMonth: Boolean,
    val isSelected: Boolean,
    /** `null`: no night, or a night without events (no dot). */
    val loudest: SnoreIntensity?
) {
    companion object {
        /** The 6-week grid of [state]'s month, weeks starting on [firstDayOfWeek] (the locale's). */
        fun grid(state: CalendarUiState.Loaded, firstDayOfWeek: DayOfWeek): List<CalendarDay> {
            val month = state.month.month
            return CalendarMonth.grid(month, firstDayOfWeek).map { date ->
                CalendarDay(
                    date = date,
                    isInMonth = YearMonth.from(date) == month,
                    isSelected = date == state.selectedDay,
                    loudest = CalendarMonth.nightOn(date, state.nights, state.zone)?.loudestIntensity
                )
            }
        }
    }
}
