package com.dardan.sleepguard.feature.nightdetail

import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import com.dardan.sleepguard.core.domain.rules.SleepScoreConfig
import com.dardan.sleepguard.core.domain.rules.StageStatus
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import org.junit.Test

class SleepStagesItemsTest {
    private val start = Instant.parse("2026-01-01T23:30:00Z")

    /** Minutes out of 100: 10 deep, 10 REM, 60 light, 20 awake. */
    private val restless = listOf(
        SleepStageSegment(SleepStage.LIGHT, 0.minutes, 60.minutes),
        SleepStageSegment(SleepStage.DEEP, 60.minutes, 10.minutes),
        SleepStageSegment(SleepStage.REM, 70.minutes, 10.minutes),
        SleepStageSegment(SleepStage.AWAKE, 80.minutes, 20.minutes)
    )

    @Test
    fun `no stage time is no card`() {
        assertNull(sleepStagesCard(emptyList(), start, 8.hours, SleepScoreConfig.Default))
    }

    @Test
    fun `the card lists stages awake first, with time, rounded share and status`() {
        val card = assertNotNull(sleepStagesCard(restless, start, 100.minutes, SleepScoreConfig.Default))

        assertEquals(
            listOf(
                StageRow(SleepStage.AWAKE, 20.minutes, 20, StageStatus.HIGH),
                StageRow(SleepStage.REM, 10.minutes, 10, StageStatus.LOW),
                StageRow(SleepStage.LIGHT, 60.minutes, 60, StageStatus.GOOD),
                StageRow(SleepStage.DEEP, 10.minutes, 10, StageStatus.LOW)
            ),
            card.stages
        )
        assertEquals(15, card.penalty)
        assertEquals(restless, card.segments)
    }

    @Test
    fun `targets are deep, REM and awake as bars against the score's targets`() {
        val card = assertNotNull(sleepStagesCard(restless, start, 100.minutes, SleepScoreConfig.Default))

        // Deep: 10 % against 15 %, scale 18. Awake: 20 % against at most 8 %, scale 30.
        assertEquals(
            listOf(
                StageTarget(
                    SleepStage.DEEP,
                    10,
                    isGood = false,
                    fill = (10 / 18.0).toFloat(),
                    marker = (15 / 18.0).toFloat()
                ),
                StageTarget(
                    SleepStage.REM,
                    10,
                    isGood = false,
                    fill = (10 / 21.6).toFloat(),
                    marker = (18 / 21.6).toFloat()
                ),
                StageTarget(
                    SleepStage.AWAKE,
                    20,
                    isGood = false,
                    fill = (20 / 30.0).toFloat(),
                    marker = (8 / 30.0).toFloat()
                )
            ),
            card.targets
        )
    }

    @Test
    fun `the bar leaves room past the larger of value and target`() {
        assertEquals(18.0, barScale(value = 10.0, target = 15.0, isMinimum = true), 1e-9)
        assertEquals(15.0, barScale(value = 10.0, target = 8.0, isMinimum = false), 1e-9)
        assertEquals(1.0, barScale(value = 0.0, target = 0.0, isMinimum = true), 1e-9)
    }

    @Test
    fun `hour markers fall on full hours`() {
        val markers = hourMarkers(start, 2.hours, ZoneOffset.UTC)

        assertEquals(listOf(HourMarker("00", 0.25f), HourMarker("01", 0.75f)), markers)
    }

    @Test
    fun `hour markers follow the zone's clock, across a clock change`() {
        // 2026-03-29 in Berlin: 02:00 becomes 03:00. A night 00:30–04:30 local has three full hours.
        val berlin = ZoneId.of("Europe/Berlin")
        val night = Instant.parse("2026-03-28T23:30:00Z")

        assertEquals(listOf("01", "03", "04"), hourMarkers(night, 3.hours, berlin).map { it.label })
        assertEquals(emptyList(), hourMarkers(night, 0.hours, berlin))
    }
}
