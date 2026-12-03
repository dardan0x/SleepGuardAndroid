package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/**
 * One month of the calendar: its nights, their stats, and the day grid. Ported
 * from SleepCore's `CalendarMonth`.
 */
public data class CalendarMonth(
    val month: YearMonth,
    /** Nights that started in the month, in the order given. */
    val nights: List<NightSummary>
) {
    /** `null` without nights (shown as a dash). */
    val averageScore: Int? get() = if (nights.isEmpty()) null else nights.sumOf { it.score } / nights.size

    /** Nights with at least one loud or epic event. */
    val loudNightCount: Int
        get() = nights.count { (it.loudestIntensity ?: SnoreIntensity.QUIET) >= SnoreIntensity.LOUD }

    public companion object {
        private const val GRID_DAYS = 42L
        private const val DAYS_IN_WEEK = 7

        /** The month's nights out of [nights]. */
        public fun of(month: YearMonth, nights: List<NightSummary>, zone: ZoneId): CalendarMonth =
            CalendarMonth(month, nights.filter { YearMonth.from(it.start.atZone(zone)) == month })

        /**
         * 42 days (6 weeks) starting on [firstDayOfWeek], so the grid never changes
         * height: the month plus leading and trailing days.
         */
        public fun grid(month: YearMonth, firstDayOfWeek: DayOfWeek): List<LocalDate> {
            val first = month.atDay(1)
            val leading = (first.dayOfWeek.value - firstDayOfWeek.value + DAYS_IN_WEEK) % DAYS_IN_WEEK
            val gridStart = first.minusDays(leading.toLong())
            return (0 until GRID_DAYS).map { gridStart.plusDays(it) }
        }

        /**
         * The first night that started on [day], searched in all nights (the grid
         * shows neighbouring months' days too).
         */
        public fun nightOn(day: LocalDate, nights: List<NightSummary>, zone: ZoneId): NightSummary? =
            nights.firstOrNull { it.start.atZone(zone).toLocalDate() == day }
    }
}
