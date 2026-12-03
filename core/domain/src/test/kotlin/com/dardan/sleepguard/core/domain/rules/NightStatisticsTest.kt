package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.testing.Sample
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration

/**
 * Ported from SleepCore's `NightStatisticsTests`: same inputs, same expectations,
 * on a fixed clock in Europe/Berlin with weeks starting on Monday. The snoring
 * level case is in `NightSummaryTest`.
 */
class NightStatisticsTest {
    private val zone = ZoneId.of("Europe/Berlin")

    /** 2026-11-10 08:00 local. */
    private val now = date(day = 10, hour = 8)

    private fun date(month: Int = 11, day: Int, hour: Int, minute: Int = 0): Instant =
        ZonedDateTime.of(2026, month, day, hour, minute, 0, 0, zone).toInstant()

    private fun night(
        month: Int = 11,
        day: Int,
        hour: Int = 23,
        minute: Int = 0,
        hours: Double = 7.0,
        score: Int = 80,
        snoring: Duration = Duration.ZERO,
        events: Int = 0,
        loudest: SnoreIntensity? = null
    ): NightSummary {
        val start = date(month, day, hour, minute)
        return NightSummary(
            id = NightId.random(),
            start = start,
            end = start.plus(hours.hours.toJavaDuration()),
            score = score,
            snoringDuration = snoring,
            eventCount = events,
            loudestIntensity = loudest
        )
    }

    // Dashboard (SleepGuard's DashboardStateTests)

    private fun dashboard(nights: List<NightSummary>) = NightDashboard.make(nights, now, zone)

    @Test
    fun `no nights is empty`() {
        assertNull(dashboard(emptyList()))
    }

    @Test
    fun `latest night wins regardless of input order`() {
        val older = night(day = 7)
        val latest = night(day = 9)
        val state = assertNotNull(dashboard(listOf(older, latest)))
        assertEquals(latest, state.latest)
        assertEquals(listOf(latest.id, older.id), state.recent.map { it.id })
    }

    @Test
    fun `recent nights are capped at seven`() {
        val state = assertNotNull(dashboard((1..9).map { night(day = it) }))
        assertEquals(7, state.recent.size)
        assertEquals(date(day = 9, hour = 23), state.recent.first().start)
    }

    @Test
    fun `night started yesterday evening is last night`() {
        assertTrue(assertNotNull(dashboard(listOf(night(day = 9, minute = 30)))).isLastNight)
    }

    @Test
    fun `older night is last time`() {
        assertFalse(assertNotNull(dashboard(listOf(night(day = 7)))).isLastNight)
    }

    /** "Last night" is judged by start: a bedtime after midnight reads as "last time" the same morning. */
    @Test
    fun `night started after midnight is not last night`() {
        assertFalse(assertNotNull(dashboard(listOf(night(day = 10, hour = 0, minute = 30)))).isLastNight)
    }

    /** A night crossing midnight belongs to the day it started. */
    @Test
    fun `night crossing midnight groups by start day`() {
        val nap = night(day = 9, hour = 15, hours = 1.0, score = 60)
        val main = night(day = 9, hour = 23, hours = 8.0, score = 90)
        val state = assertNotNull(dashboard(listOf(nap, main)))
        assertEquals(main, state.latest)
        assertEquals(2, state.dayNightCount)
        assertEquals(75, state.dayScore)
    }

    @Test
    fun `day score ignores other days`() {
        val state = assertNotNull(dashboard(listOf(night(day = 8, score = 40), night(day = 9, score = 90))))
        assertEquals(1, state.dayNightCount)
        assertEquals(90, state.dayScore)
    }

    // Week strip

    @Test
    fun `week strip is seven days ending today with recent nights`() {
        val state = assertNotNull(
            dashboard(
                listOf(
                    night(day = 9, hours = 10.0, snoring = 6000.seconds),
                    night(day = 7, hours = 10.0),
                    night(day = 1, hours = 10.0, snoring = 6000.seconds)
                )
            )
        )
        val week = state.week(now, zone)
        assertEquals(7, week.size)
        assertEquals(LocalDate.of(2026, 11, 4), week.first().date)
        assertEquals(LocalDate.of(2026, 11, 10), week.last().date)
        assertEquals(listOf(false, false, false, false, false, false, true), week.map { it.isToday })
        assertEquals(
            listOf(null, null, null, SnoreIntensity.QUIET, null, SnoreIntensity.LOUD, null),
            week.map { it.snoringLevel }
        )
    }

    /** The strip reads only the 7 most recent nights, as SleepGuard's did. */
    @Test
    fun `week strip uses only recent nights`() {
        val older = night(day = 8, hour = 12, hours = 10.0, snoring = 6000.seconds)
        val recent = (0 until 7).map { night(day = 9, hour = 13 + it, hours = 1.0) }
        val week = assertNotNull(dashboard(listOf(older) + recent)).week(now, zone)
        assertNull(week[4].snoringLevel) // day 8: its night isn't among the recent 7
    }

    // Week over week (SleepGuard's WeekOverWeekTrendCalculatorTests)

    /** `recent` scores for days 30, 29, …, then `previous` scores for the days before, at midday. */
    private fun days(recent: List<Int>, previous: List<Int>) =
        (recent + previous).mapIndexed { offset, score -> night(day = 30 - offset, hour = 12, score = score) }

    private fun trend(nights: List<NightSummary>) = ScoreTrend.weekOverWeek(nights, zone)

    private fun scores(score: Int, count: Int = 7) = List(count) { score }

    @Test
    fun `no nights produce no trend`() {
        assertNull(trend(emptyList()))
    }

    @Test
    fun `needs at least eight recorded days`() {
        assertNull(trend(days(recent = scores(80), previous = emptyList())))
        assertEquals(10, trend(days(recent = scores(80), previous = listOf(70)))?.diff)
    }

    @Test
    fun `better week is positive`() {
        val result = assertNotNull(trend(days(recent = scores(85), previous = scores(80))))
        assertEquals(5, result.diff)
        assertTrue(result.isPositive)
    }

    @Test
    fun `worse week is negative`() {
        val result = assertNotNull(trend(days(recent = scores(70), previous = scores(80))))
        assertEquals(-10, result.diff)
        assertFalse(result.isPositive)
    }

    @Test
    fun `equal weeks produce no trend`() {
        assertNull(trend(days(recent = scores(80), previous = scores(80))))
    }

    @Test
    fun `nights on the same day are averaged first`() {
        // Day 30 has 60 and 100 → 80, so the recent week averages 80.
        val recent = listOf(night(day = 30, hour = 12, score = 60), night(day = 30, hour = 13, score = 100)) +
            (1 until 7).map { night(day = 30 - it, hour = 12, score = 80) }
        assertEquals(10, trend(recent + night(day = 23, hour = 12, score = 70))?.diff)
    }

    @Test
    fun `only fourteen recorded days count`() {
        // A 15th, much older day with score 0 must not drag the previous week down.
        assertEquals(10, trend(days(recent = scores(80), previous = scores(70) + 0))?.diff)
    }

    @Test
    fun `days without recordings are skipped`() {
        // 8 recorded days spread over a month still form two "weeks".
        val spread = (0 until 8).map { night(day = 30 - it * 4, hour = 12, score = if (it < 7) 90 else 60) }
        assertEquals(30, trend(spread)?.diff)
    }

    // Days and the last 7 nights

    @Test
    fun `days group by start day oldest first and add up`() {
        val nap = night(
            day = 9,
            hour = 15,
            hours = 1.0,
            score = 60,
            snoring = 90.seconds,
            events = 1,
            loudest = SnoreIntensity.LIGHT
        )
        val main = night(
            day = 9,
            hour = 23,
            hours = 8.0,
            score = 91,
            snoring = 600.seconds,
            events = 4,
            loudest = SnoreIntensity.LOUD
        )
        val earlier = night(day = 8, score = 70)
        val result = NightDay.days(listOf(nap, main, earlier), zone)
        assertEquals(listOf(LocalDate.of(2026, 11, 8), LocalDate.of(2026, 11, 9)), result.map { it.date })
        val day = result.last()
        assertEquals(listOf(nap.id, main.id), day.nights.map { it.id })
        assertEquals(75, day.averageScore)
        assertEquals(11, day.snoringMinutes) // 690 s
        assertEquals(5, day.eventCount)
        assertEquals(9.hours, day.duration)
        assertEquals(SnoreIntensity.LOUD, day.loudestIntensity)
        assertEquals(SnoreIntensity.QUIET, result.first().loudestIntensity) // no events
    }

    @Test
    fun `last seven nights takes the most recent recorded days`() {
        val nights = (1..9).map { night(day = it, score = 60 + it, snoring = it.minutes, events = 1) }
        val stats = NightDayStats.recent(nights, zone)
        assertEquals(7, stats.days.size)
        assertEquals(LocalDate.of(2026, 11, 3), stats.days.first().date)
        assertEquals(66, stats.averageScore) // 63…69
        assertEquals(6, stats.averageSnoringMinutes) // 3…9
        assertEquals(7, stats.eventCount)
        assertEquals(69, stats.best?.averageScore)
        assertEquals(63, stats.worst?.averageScore)
    }

    @Test
    fun `best is the last of tied days and worst the first`() {
        val stats = NightDayStats.recent(listOf(night(day = 1), night(day = 2), night(day = 3)), zone)
        assertEquals(LocalDate.of(2026, 11, 3), stats.best?.date)
        assertEquals(LocalDate.of(2026, 11, 1), stats.worst?.date)
    }

    @Test
    fun `empty last seven nights are zero`() {
        val stats = NightDayStats.recent(emptyList(), zone)
        assertEquals(0, stats.averageScore)
        assertEquals(0, stats.averageSnoringMinutes)
        assertNull(stats.best)
    }

    // Trends period

    @Test
    fun `period keeps nights within the range oldest first`() {
        val inside = night(day = 5, snoring = 150.seconds, events = 2) // 2.5 → 2 min
        val latest = night(day = 9, score = 90, snoring = 359.seconds, events = 3) // 5.98 → 5 min
        val outside = night(day = 2, score = 10)
        val period = NightPeriod.lastDays(7, listOf(latest, outside, inside), now, zone)
        assertEquals(listOf(inside.id, latest.id), period.nights.map { it.id })
        assertEquals(85, period.averageScore)
        assertEquals(3, period.averageSnoringMinutes) // whole minutes per night, then averaged
        assertEquals(90, period.bestScore)
        assertEquals(80, period.worstScore)
        assertEquals(5, period.eventCount)
    }

    @Test
    fun `empty period is zero`() {
        val period = NightPeriod.lastDays(30, emptyList(), now, zone)
        assertEquals(listOf(0, 0, 0), listOf(period.averageScore, period.bestScore, period.worstScore))
    }

    // Calendar month

    @Test
    fun `month counts its nights and loud ones`() {
        val nights = listOf(
            night(day = 3, score = 70, loudest = SnoreIntensity.LIGHT),
            night(day = 4, score = 90, loudest = SnoreIntensity.EPIC),
            night(day = 5, score = 80, loudest = SnoreIntensity.LOUD),
            night(day = 6, score = 60),
            night(month = 10, day = 30, score = 10, loudest = SnoreIntensity.EPIC)
        )
        val month = CalendarMonth.of(YearMonth.of(2026, 11), nights, zone)
        assertEquals(4, month.nights.size)
        assertEquals(75, month.averageScore)
        assertEquals(2, month.loudNightCount)
        assertNull(CalendarMonth.of(YearMonth.of(2026, 12), nights, zone).averageScore)
    }

    @Test
    fun `grid is six weeks from the first weekday`() {
        // November 2026 starts on a Sunday; weeks start on Monday → 6 leading days.
        val grid = CalendarMonth.grid(YearMonth.of(2026, 11), DayOfWeek.MONDAY)
        assertEquals(42, grid.size)
        assertEquals(LocalDate.of(2026, 10, 26), grid.first())
        assertEquals(LocalDate.of(2026, 11, 1), grid[6])
        assertEquals(DayOfWeek.MONDAY, grid.first().dayOfWeek)
        // Weeks starting on Sunday: November 1 opens the grid.
        assertEquals(LocalDate.of(2026, 11, 1), CalendarMonth.grid(YearMonth.of(2026, 11), DayOfWeek.SUNDAY).first())
    }

    @Test
    fun `day lookup searches all nights`() {
        val october = night(month = 10, day = 31, hour = 22)
        assertEquals(october, CalendarMonth.nightOn(LocalDate.of(2026, 10, 31), listOf(october), zone))
        assertNull(CalendarMonth.nightOn(LocalDate.of(2026, 11, 1), listOf(october), zone))
    }

    // Loudest intensity

    @Test
    fun `loudest intensity counts every event`() {
        fun event(intensity: SnoreIntensity, category: SoundCategory) =
            Sample.event(at = 600.seconds, duration = 30.seconds, intensity = intensity, category = category)
        assertNull(Sample.night(hours = 1.0).summary().loudestIntensity)
        val night = Sample.night(
            hours = 1.0,
            events = listOf(
                event(SnoreIntensity.LIGHT, SoundCategory.SNORING),
                event(SnoreIntensity.LOUD, SoundCategory.COUGHING),
                event(SnoreIntensity.QUIET, SoundCategory.SLEEP_TALKING)
            )
        )
        assertEquals(SnoreIntensity.LOUD, night.summary().loudestIntensity)
        assertEquals(
            listOf(SnoreIntensity.QUIET, SnoreIntensity.LIGHT, SnoreIntensity.LOUD, SnoreIntensity.EPIC),
            listOf(SnoreIntensity.EPIC, SnoreIntensity.QUIET, SnoreIntensity.LOUD, SnoreIntensity.LIGHT).sorted()
        )
    }
}
