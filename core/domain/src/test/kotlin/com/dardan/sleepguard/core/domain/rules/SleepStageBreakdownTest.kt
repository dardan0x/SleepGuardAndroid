package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * Ported from SleepCore's `SleepStageBreakdownTests`: what the stage views show, each stage
 * against its target, and the penalty the score applies. Same inputs, same numbers.
 */
class SleepStageBreakdownTest {
    /** Shares are minutes out of 100: deep, REM, light, awake. */
    private fun breakdown(deep: Int, rem: Int, light: Int, awake: Int): SleepStageBreakdown {
        var offset = Duration.ZERO
        val segments = listOf(
            SleepStage.DEEP to deep,
            SleepStage.REM to rem,
            SleepStage.LIGHT to light,
            SleepStage.AWAKE to awake
        )
            .map { (stage, minutes) ->
                SleepStageSegment(stage, offset, minutes.minutes).also { offset += minutes.minutes }
            }
        return assertNotNull(SleepStageBreakdown.of(segments))
    }

    @Test
    fun `no stage time is no breakdown`() {
        assertNull(SleepStageBreakdown.of(emptyList()))
        assertNull(SleepStageBreakdown.of(listOf(SleepStageSegment(SleepStage.REM, Duration.ZERO, Duration.ZERO))))
    }

    @Test
    fun `durations add up per stage`() {
        val breakdown = assertNotNull(
            SleepStageBreakdown.of(
                listOf(
                    SleepStageSegment(SleepStage.DEEP, 0.seconds, 600.seconds),
                    SleepStageSegment(SleepStage.LIGHT, 600.seconds, 1200.seconds),
                    SleepStageSegment(SleepStage.DEEP, 1800.seconds, 600.seconds)
                )
            )
        )
        assertEquals(1200.seconds, breakdown.duration(SleepStage.DEEP))
        assertEquals(Duration.ZERO, breakdown.duration(SleepStage.REM))
        assertEquals(50.0, breakdown.percent(SleepStage.DEEP))
        assertEquals(50.0, breakdown.percent(SleepStage.LIGHT))
    }

    @Test
    fun `statuses at the targets`() {
        val atTargets = breakdown(deep = 15, rem = 18, light = 59, awake = 8)
        assertEquals(
            List(4) { StageStatus.GOOD },
            listOf(SleepStage.DEEP, SleepStage.REM, SleepStage.LIGHT, SleepStage.AWAKE).map(atTargets::status)
        )

        val off = breakdown(deep = 14, rem = 17, light = 61, awake = 8)
        assertEquals(StageStatus.LOW, off.status(SleepStage.DEEP))
        assertEquals(StageStatus.LOW, off.status(SleepStage.REM))
        assertEquals(StageStatus.HIGH, off.status(SleepStage.LIGHT))

        val restless = breakdown(deep = 30, rem = 30, light = 31, awake = 9)
        assertEquals(StageStatus.HIGH, restless.status(SleepStage.AWAKE))
        assertEquals(StageStatus.LOW, restless.status(SleepStage.LIGHT))
    }

    @Test
    fun `status follows the configured targets`() {
        val config = SleepScoreConfig.Default.copy(deepPctTarget = 20.0)
        assertEquals(
            StageStatus.LOW,
            breakdown(deep = 18, rem = 20, light = 54, awake = 8).status(SleepStage.DEEP, config)
        )
    }

    @Test
    fun `penalty is the score's stage penalty`() {
        val breakdown = breakdown(deep = 10, rem = 10, light = 60, awake = 20)
        // (15-10)*0.6 + (18-10)*0.4 + (20-8)*1.0 = 3 + 3.2 + 12 = 18.2, capped at 15.
        assertEquals(15, breakdown.penalty())
        assertEquals(0, breakdown(deep = 15, rem = 18, light = 59, awake = 8).penalty())
        assertEquals(SleepScore.stagePenalty(breakdown.stats), breakdown.penalty())
    }
}
