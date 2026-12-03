package com.dardan.sleepguard.feature.statistics

import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.rules.CalendarMonth
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.time.Duration
import org.junit.Test

class CalendarDayTest {
    private fun night(start: String, loudest: SnoreIntensity?) = NightSummary(
        NightId(start),
        Instant.parse(start),
        Instant.parse(start).plusSeconds(8 * 3600),
        score = 80,
        snoringDuration = Duration.ZERO,
        eventCount = 0,
        loudestIntensity = loudest
    )

    private val november = night("2026-11-16T22:00:00Z", SnoreIntensity.LOUD)
    private val quiet = night("2026-11-17T22:00:00Z", null)
    private val october = night("2026-10-31T22:00:00Z", SnoreIntensity.LIGHT)
    private val nights = listOf(november, quiet, october)

    private fun grid(selected: LocalDate, firstDay: DayOfWeek = DayOfWeek.MONDAY) = CalendarDay.grid(
        CalendarUiState.Loaded(
            CalendarMonth.of(YearMonth.of(2026, 11), nights, ZoneOffset.UTC),
            selected,
            null,
            nights,
            ZoneOffset.UTC
        ),
        firstDay
    )

    @Test
    fun `six weeks from the locale's first day, the month's days marked`() {
        val days = grid(LocalDate.of(2026, 11, 16))

        assertEquals(42, days.size)
        assertEquals(LocalDate.of(2026, 10, 26), days.first().date)
        assertEquals(listOf(false, false, false, false, false, false, true), days.take(7).map { it.isInMonth })
        assertEquals(LocalDate.of(2026, 11, 1), grid(LocalDate.of(2026, 11, 1), DayOfWeek.SUNDAY).first().date)
    }

    @Test
    fun `a day carries its night's loudest snoring, neighbouring months included, and the selection`() {
        val days = grid(LocalDate.of(2026, 11, 16)).associateBy { it.date }

        assertEquals(SnoreIntensity.LOUD, days.getValue(LocalDate.of(2026, 11, 16)).loudest)
        assertEquals(null, days.getValue(LocalDate.of(2026, 11, 17)).loudest) // a night without events: no dot
        assertEquals(SnoreIntensity.LIGHT, days.getValue(LocalDate.of(2026, 10, 31)).loudest)
        assertEquals(listOf(LocalDate.of(2026, 11, 16)), days.values.filter { it.isSelected }.map { it.date })
    }
}
