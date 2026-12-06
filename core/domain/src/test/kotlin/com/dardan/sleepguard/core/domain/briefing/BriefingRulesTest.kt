package com.dardan.sleepguard.core.domain.briefing

import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.NightSummary
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration
import org.junit.Test

/** SleepCore's `BriefingRulesTests` (the schedule and the survey's flags), with their expected values. */
class BriefingRulesTest {
    /** iOS's `Date(timeIntervalSinceReferenceDate: 815_000_000)`. */
    private val now = Instant.ofEpochSecond(978_307_200L + 815_000_000L)
    private val zone = ZoneOffset.UTC

    private fun night(endingHoursAgo: Double): NightSummary {
        val end = now.minus((endingHoursAgo * 3600).seconds.toJavaDuration())
        return NightSummary(NightId("n"), end.minus(8.hours.toJavaDuration()), end, 80, Duration.ZERO, 0)
    }

    @Test
    fun `due once per new night`() {
        val latest = night(endingHoursAgo = 30.0)
        assertTrue(BriefingSchedule.isDue(latest, null, now, zone))
        assertFalse(BriefingSchedule.isDue(latest, latest.end.plusSeconds(60), now, zone))
        assertTrue(BriefingSchedule.isDue(latest, latest.end.minusSeconds(60), now, zone))
        assertFalse(BriefingSchedule.isDue(null, null, now, zone))
    }

    @Test
    fun `not for a night started today`() {
        val today = NightSummary(NightId("t"), now.minusSeconds(60), now, 80, Duration.ZERO, 0)
        assertFalse(BriefingSchedule.isDue(today, null, now, zone))
    }

    @Test
    fun `chips map to SleepGuard's flags`() {
        val log =
            LifestyleLog(now, setOf(LifestyleChip.LATE_CAFFEINE, LifestyleChip.EXERCISED, LifestyleChip.SLEPT_EARLIER))
        assertTrue(log.hadCaffeineLate && log.exercised)
        assertFalse(log.hadAlcohol || log.stressfulDay || log.lateMeal || log.screenBeforeBed)
        assertTrue(LifestyleChip.SLEPT_EARLIER in log.chips)
    }
}
