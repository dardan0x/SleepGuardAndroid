package com.dardan.sleepguard.core.domain.report

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightEvent
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration

/** Ported from SleepCore's `NightReportTests`. Same inputs, same results. */
class NightReportTest {
    private val start = Instant.parse("2026-10-30T20:53:20Z")

    private fun event(minute: Double, category: SoundCategory, intensity: SnoreIntensity = SnoreIntensity.LIGHT) =
        NightEvent(
            start = start.plusMillis((minute * 60_000).toLong()),
            duration = 30.seconds,
            category = category,
            intensity = intensity
        )

    private fun night(hours: Int, events: List<NightEvent> = emptyList()) =
        Night(start = start, end = start.plus(hours.hours.toJavaDuration()), events = events)

    @Test
    fun `ratings band the score`() {
        val cases = listOf(
            95 to NightReport.Rating.EXCELLENT,
            80 to NightReport.Rating.EXCELLENT,
            79 to NightReport.Rating.FAIR,
            50 to NightReport.Rating.FAIR,
            49 to NightReport.Rating.POOR
        )
        cases.forEach { (score, rating) -> assertEquals(rating, NightReport.Rating.of(score), "score $score") }
    }

    @Test
    fun `rows are in time order with their kind`() {
        val report = NightReport.of(
            night(
                8,
                listOf(
                    event(90.0, SoundCategory.SLEEP_TALKING),
                    event(10.0, SoundCategory.SNORING, SnoreIntensity.LOUD),
                    event(50.0, SoundCategory.COUGHING)
                )
            )
        )
        assertEquals(
            listOf(NightReport.Kind.SNORING, NightReport.Kind.NOISE, NightReport.Kind.SLEEP_TALKING),
            report.rows.map { it.kind }
        )
        assertEquals(SnoreIntensity.LOUD, report.rows.first().intensity)
        assertEquals(1, report.sleepTalking?.count)
        assertNull(report.stages)
        assertEquals(8.hours, report.duration)
    }

    @Test
    fun `a quiet night has no sleep talking`() {
        val report = NightReport.of(night(1))
        assertNull(report.sleepTalking)
        assertEquals(emptyList(), report.rows)
        assertEquals(listOf(emptyList()), report.pages(firstPage = 5, perPage = 10))
    }

    @Test
    fun `rows split into pages`() {
        val report = NightReport.of(night(8, (0 until 12).map { event(it.toDouble(), SoundCategory.SNORING) }))
        assertEquals(listOf(5, 4, 3), report.pages(firstPage = 5, perPage = 4).map { it.size })
    }
}
