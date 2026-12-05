package com.dardan.sleepguard.adapter.report

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightEvent
import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.domain.report.NightReport
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration

class ReportLayoutTest {
    private val start = Instant.parse("2026-12-04T22:00:00Z")
    private val stages = listOf(SleepStageSegment(SleepStage.DEEP, Duration.ZERO, 60.minutes))

    private fun report(snores: Int, talking: Int = 0, staged: Boolean = false): NightReport {
        val events = (0 until snores).map { event(it, SoundCategory.SNORING) } +
            (0 until talking).map { event(snores + it, SoundCategory.SLEEP_TALKING) }
        return NightReport.of(
            Night(
                start = start,
                end = start.plus(8.hours.toJavaDuration()),
                events = events,
                sleepStages = if (staged) stages else emptyList()
            )
        )
    }

    private fun event(minute: Int, category: SoundCategory) = NightEvent(
        start = start.plus(minute.minutes.toJavaDuration()),
        duration = 30.seconds,
        category = category,
        intensity = SnoreIntensity.LIGHT
    )

    private fun List<ReportLayout.Page>.shape() = map {
        listOf(it.summary, it.sleepTalking, it.rows.size, it.continued)
    }

    @Test
    fun `a plain night fits two rows under the summary, then fourteen a page`() {
        // SleepGuard's report: 792 − 692 = 100 points under a plain summary; 632 on a later page.
        assertEquals(14, ReportLayout.laterCapacity())
        assertEquals(
            listOf(listOf(true, false, 2, false), listOf(false, false, 14, true), listOf(false, false, 4, true)),
            ReportLayout.pages(report(snores = 20)).shape()
        )
    }

    @Test
    fun `a quiet night is one page`() {
        assertEquals(listOf(listOf(true, false, 0, false)), ReportLayout.pages(report(snores = 0)).shape())
    }

    @Test
    fun `sleep talking that fits stays on the first page, with no room left for rows`() {
        // 652 points of summary leave less than one row above the footer, as in iOS's numbers.
        assertEquals(
            listOf(listOf(true, true, 0, false), listOf(false, false, 1, false)),
            ReportLayout.pages(report(snores = 0, talking = 1)).shape()
        )
    }

    @Test
    fun `with stages, sleep talking opens the second page, even without other rows`() {
        assertEquals(
            listOf(listOf(true, false, 0, false), listOf(false, true, 1, false)),
            ReportLayout.pages(report(snores = 0, talking = 1, staged = true)).shape()
        )
        assertEquals(
            listOf(listOf(true, false, 0, false), listOf(false, true, 11, false), listOf(false, false, 10, true)),
            ReportLayout.pages(report(snores = 20, talking = 1, staged = true)).shape()
        )
    }

    @Test
    fun `durations read as clock time and shares as whole percents`() {
        assertEquals("1:02:03", ReportText.duration(1.hours + 2.minutes + 3.seconds))
        assertEquals("2:03", ReportText.duration(2.minutes + 3.seconds))
        assertEquals("0:00", ReportText.duration(Duration.ZERO))
        assertEquals("42%", ReportText.percent(42.4))
    }
}
