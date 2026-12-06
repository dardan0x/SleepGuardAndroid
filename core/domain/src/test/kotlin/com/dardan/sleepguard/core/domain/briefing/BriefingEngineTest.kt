package com.dardan.sleepguard.core.domain.briefing

import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.profile.SleepProfile
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration
import org.junit.Test

/** SleepCore's `BriefingEngineTests`, with their expected values. */
class BriefingEngineTest {
    private val zone = ZoneOffset.UTC

    private fun date(hour: Int, dayOffset: Int = 0): Instant =
        LocalDateTime.of(2026, 6, 1, hour, 0).plusDays(dayOffset.toLong()).toInstant(zone)

    private var ids = 0

    private fun night(
        dayOffset: Int,
        hours: Double = 1.0,
        score: Int = 100,
        snoring: Duration = Duration.ZERO
    ): NightSummary {
        val start = date(23, dayOffset)
        return NightSummary(
            id = NightId("n${ids++}"),
            start = start,
            end = start.plus((hours * 3600).seconds.toJavaDuration()),
            score = score,
            snoringDuration = snoring,
            eventCount = 0
        )
    }

    private fun make(
        nights: List<NightSummary>,
        profile: SleepProfile? = null,
        logs: List<LifestyleLog> = emptyList(),
        hour: Int = 8
    ): Briefing = BriefingEngine.make(nights, profile, logs, date(hour), zone)

    // Trend

    @Test
    fun `no nights is no data`() {
        val briefing = make(emptyList())
        assertEquals(BriefingTrend.NoData, briefing.trend)
        assertEquals(BriefingHeadline.Welcome, briefing.headline)
        assertTrue(briefing.stats.isEmpty() && briefing.insight.isEmpty() && briefing.survey == null)
    }

    @Test
    fun `one night is the first`() {
        val briefing = make(listOf(night(-1)))
        assertEquals(BriefingTrend.FirstNight, briefing.trend)
        assertTrue(briefing.insight.isEmpty())
        assertNull(briefing.survey)
        assertEquals(3, briefing.stats.size)
    }

    @Test
    fun `five days away is a return`() {
        assertEquals(BriefingTrend.ReturningAfterGap(5), make(listOf(night(-5), night(-6))).trend)
    }

    @Test
    fun `trend against the average`() {
        for ((latest, trend) in listOf(
            85 to BriefingTrend.Improving,
            55 to BriefingTrend.Declining,
            76 to BriefingTrend.Steady
        )) {
            val previous = if (latest == 55) {
                80
            } else if (latest == 76) {
                74
            } else {
                60
            }
            assertEquals(trend, make(listOf(night(-1, score = latest), night(-2, score = previous))).trend)
        }
    }

    // Greeting

    @Test
    fun `greeting by hour`() {
        for ((hour, part) in listOf(
            8 to DayPart.MORNING,
            14 to DayPart.AFTERNOON,
            20 to DayPart.EVENING,
            2 to DayPart.NIGHT
        )) {
            assertEquals(BriefingGreeting(part, null), make(emptyList(), hour = hour).greeting)
        }
    }

    @Test
    fun `greeting with a name`() {
        assertEquals("Alex", make(emptyList(), SleepProfile(firstName = "Alex")).greeting.name)
        assertNull(make(emptyList(), SleepProfile(firstName = "")).greeting.name)
    }

    // Headline and stats (one night: always the recap)

    @Test
    fun `a quiet night`() {
        assertEquals(BriefingHeadline.Quiet(8.hours, isLastNight = true), make(listOf(night(-1, hours = 8.0))).headline)
    }

    @Test
    fun `a night with snoring`() {
        val briefing = make(listOf(night(-1, hours = 8.0, score = 82, snoring = 1800.seconds)))
        assertEquals(BriefingHeadline.Normal(8.hours, 30, 82, isLastNight = true), briefing.headline)
        assertEquals(
            listOf(
                BriefingStat(BriefingStat.Label.SLEEP, BriefingStat.Value.Length(8.hours)),
                BriefingStat(BriefingStat.Label.SNORING, BriefingStat.Value.Minutes(30)),
                BriefingStat(BriefingStat.Label.SCORE, BriefingStat.Value.Points(82))
            ),
            briefing.stats
        )
    }

    @Test
    fun `an older night is last time`() {
        assertEquals(
            BriefingHeadline.Quiet(8.hours, isLastNight = false),
            make(listOf(night(-3, hours = 8.0))).headline
        )
    }

    // Insight

    @Test
    fun `improving insight`() {
        val nights = listOf(night(-1, score = 85), night(-2, score = 60))
        assertEquals(listOf(BriefingInsight.Improving(85, 60)), BriefingEngine.insight(nights, null))
    }

    @Test
    fun `goal shortfall follows the comparison`() {
        val nights = listOf(night(-1, hours = 5.0), night(-2, hours = 5.0))
        assertEquals(
            listOf(BriefingInsight.Steady(100), BriefingInsight.GoalShortfall(5, 0, 180, 8)),
            BriefingEngine.insight(nights, SleepProfile(targetSleepHours = 8.0))
        )
    }

    // Mode

    @Test
    fun `the same night always gets the same briefing`() {
        val nights = listOf(night(-1, score = 70), night(-2, score = 80))
        assertEquals(make(nights), make(nights))
    }

    @Test
    fun `different nights use every mode`() {
        val modes = (0 until 12).map { BriefingEngine.mode(listOf(night(-it), night(-it - 1)), zone) }.toSet()
        assertEquals(BriefingEngine.Mode.entries.size, modes.size)
    }

    /** The mode for a day is iOS's: its era-day ordinality modulo six. */
    @Test
    fun `the mode follows iOS's day count`() {
        // 2026-05-31 is era day 739_767 (Foundation, UTC): 739_767 % 6 == 3, the fourth mode.
        assertEquals(BriefingEngine.Mode.WEEKLY_DURATION, BriefingEngine.mode(listOf(night(-1), night(-2)), zone))
    }

    // Survey

    @Test
    fun `no survey for one night`() {
        assertNull(make(listOf(night(-1))).survey)
    }

    @Test
    fun `a small rise is positive`() {
        assertEquals(true, make(listOf(night(-1, score = 78), night(-2, score = 75))).survey?.isPositive)
    }

    @Test
    fun `answered nights are not asked again`() {
        val latest = night(-1, score = 85)
        val log = LifestyleLog(latest.start, emptySet())
        assertNull(make(listOf(latest, night(-2, score = 60)), logs = listOf(log)).survey)
    }

    @Test
    fun `better and worse nights ask differently`() {
        val better = make(listOf(night(-1, score = 85), night(-2, score = 60))).survey
        val worse = make(listOf(night(-1, score = 55), night(-2, score = 85))).survey
        assertEquals(BriefingSurvey(true, LifestyleChip.positive), better)
        assertEquals(BriefingSurvey(false, LifestyleChip.negative), worse)
    }

    // Profile nudge

    @Test
    fun `an incomplete profile is nudged`() {
        assertTrue(make(emptyList(), SleepProfile()).profileNudge)
        assertFalse(make(emptyList(), null).profileNudge)
    }

    /** Below a minute of snoring is none: the quiet headline (iOS's `Int(seconds / 60)`). */
    @Test
    fun `under a minute of snoring is a quiet night`() {
        assertEquals(
            BriefingHeadline.Quiet(8.hours, isLastNight = true),
            make(listOf(night(-1, hours = 8.0, snoring = 59.seconds))).headline
        )
    }
}
