package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.StageStats
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/**
 * Ported from SleepCore's `SleepScoreFormulaTests`: [SleepScore.compute] on plain
 * [SleepInputs], every case with its arithmetic for the default config, so a
 * coefficient change points at the exact number that moved.
 */
@RunWith(Parameterized::class)
class SleepScoreFormulaTest(private val name: String, private val inputs: SleepInputs, private val expected: Int) {
    @Test
    fun `default config`() = assertEquals(expected, SleepScore.compute(inputs, SleepScoreConfig.Default), name)

    @Test
    fun `score stays within bounds`() {
        val config = SleepScoreConfig.Default
        assertTrue(SleepScore.compute(inputs, config) in config.minScore..config.maxScore, name)
    }

    companion object {
        private fun case(name: String, inputs: SleepInputs, expected: Int) = arrayOf<Any>(name, inputs, expected)

        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun cases(): List<Array<Any>> = listOf(
            case("zero duration → max", SleepInputs(totalDuration = Duration.ZERO), 100),
            case("clean 8 h night", SleepInputs(totalDuration = 8.hours), 100),
            // Under the 3 h minimum, so no short-sleep penalty.
            case("2 h nap", SleepInputs(totalDuration = 2.hours), 100),
            // (6 − 4) × 2 = 4
            case("4 h night", SleepInputs(totalDuration = 4.hours), 96),
            // (11 − 9) × 1 = 2
            case("11 h night", SleepInputs(totalDuration = 11.hours), 98),
            // 15 h → 6 × 1 = 6, capped at 5
            case("15 h night caps long-sleep", SleepInputs(totalDuration = 15.hours), 95),
            // snoring 20% × 0.85 = 17; events 8/8 h × 2.5 = 2; light ratio 1 × 10 = 10 → 71
            case(
                "20% light snoring, 8 episodes",
                SleepInputs(
                    totalDuration = 8.hours,
                    snoringDuration = 1.6.hours,
                    snoringEpisodeCount = 8,
                    lightSnoring = 1.6.hours
                ),
                71
            ),
            // Quiet snoring adds no intensity penalty: 10% × 0.85 = 8 → 92
            case(
                "10% quiet snoring",
                SleepInputs(totalDuration = 8.hours, snoringDuration = 0.8.hours, quietSnoring = 0.8.hours),
                92
            ),
            // snoring 100% × 0.85 = 85 → cap 75; epic 1 × 40 → cap 30; 100 − 105 → min 0
            case(
                "100% epic snoring clamps to min",
                SleepInputs(
                    totalDuration = 8.hours,
                    snoringDuration = 8.hours,
                    snoringEpisodeCount = 1,
                    epicSnoring = 8.hours
                ),
                0
            ),
            // events 400/8 h × 2.5 = 125 → cap 25
            case("events penalty caps", SleepInputs(totalDuration = 8.hours, snoringEpisodeCount = 400), 75),
            // Intensity uses measured snoring only: half light, half loud → 5 + 10 = 15.
            // snoringDuration 0 isolates the intensity penalty.
            case(
                "mixed intensity ratio",
                SleepInputs(totalDuration = 8.hours, lightSnoring = 0.5.hours, loudSnoring = 0.5.hours),
                85
            ),
            // 1 h talking in 8 h: 12.5% × 0.35 = 4.375; 16/8 h × 0.8 = 1.6 → 5
            case(
                "sleep talking",
                SleepInputs(totalDuration = 8.hours, sleepTalkingCount = 16, sleepTalkingDuration = 1.hours),
                95
            ),
            // deep (15 − 10) × 0.6 = 3
            case(
                "low deep sleep",
                SleepInputs(
                    totalDuration = 8.hours,
                    stages = StageStats(awakePct = 8.0, remPct = 18.0, lightPct = 64.0, deepPct = 10.0)
                ),
                97
            ),
            // deep 15 × 0.6 = 9; REM 18 × 0.4 = 7.2; awake 42 × 1 = 42 → cap 15
            case(
                "stage penalty caps",
                SleepInputs(
                    totalDuration = 8.hours,
                    stages = StageStats(awakePct = 50.0, remPct = 0.0, lightPct = 50.0, deepPct = 0.0)
                ),
                85
            )
        )
    }
}

/** The formula cases that aren't parameterized. */
class SleepScoreBoundsTest {
    @Test
    fun `custom min score is the floor`() {
        val worst = SleepInputs(
            totalDuration = 8.hours,
            snoringDuration = 8.hours,
            snoringEpisodeCount = 400,
            epicSnoring = 8.hours
        )
        assertEquals(20, SleepScore.compute(worst, SleepScoreConfig(minScore = 20)))
    }

    /** Ported from SleepCore's `CaptureInterruptionTests`. */
    @Test
    fun `a fully interrupted night has no snoring penalty`() {
        val inputs = SleepInputs(totalDuration = 1.hours, unmeasuredDuration = 1.hours, snoringDuration = Duration.ZERO)
        assertEquals(SleepScore.compute(SleepInputs(totalDuration = 1.hours)), SleepScore.compute(inputs))
    }
}
