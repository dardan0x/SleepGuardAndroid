package com.dardan.sleepguard.adapter.health

import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.SleepSessionRecord.Companion.STAGE_TYPE_AWAKE
import androidx.health.connect.client.records.SleepSessionRecord.Companion.STAGE_TYPE_AWAKE_IN_BED
import androidx.health.connect.client.records.SleepSessionRecord.Companion.STAGE_TYPE_DEEP
import androidx.health.connect.client.records.SleepSessionRecord.Companion.STAGE_TYPE_LIGHT
import androidx.health.connect.client.records.SleepSessionRecord.Companion.STAGE_TYPE_OUT_OF_BED
import androidx.health.connect.client.records.SleepSessionRecord.Companion.STAGE_TYPE_REM
import androidx.health.connect.client.records.SleepSessionRecord.Companion.STAGE_TYPE_SLEEPING
import androidx.health.connect.client.records.SleepSessionRecord.Companion.STAGE_TYPE_UNKNOWN
import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import org.junit.Test

class HealthStagesTest {
    private val start = Instant.parse("2026-12-01T22:00:00Z")
    private val end = Instant.parse("2026-12-02T06:00:00Z")

    private fun stage(type: Int, fromMinute: Long, toMinute: Long) = SleepSessionRecord.Stage(
        startTime = start.plusSeconds(fromMinute * 60),
        endTime = start.plusSeconds(toMinute * 60),
        stage = type
    )

    @Test
    fun `the four scored stages map to the night's, as offsets from its start`() {
        val segments = HealthStages.segments(
            listOf(
                stage(STAGE_TYPE_LIGHT, 0, 30),
                stage(STAGE_TYPE_DEEP, 30, 90),
                stage(STAGE_TYPE_REM, 90, 120),
                stage(STAGE_TYPE_AWAKE, 120, 125),
                stage(STAGE_TYPE_AWAKE_IN_BED, 125, 130)
            ),
            start,
            end
        )

        assertEquals(
            listOf(
                SleepStageSegment(SleepStage.LIGHT, 0.minutes, 30.minutes),
                SleepStageSegment(SleepStage.DEEP, 30.minutes, 60.minutes),
                SleepStageSegment(SleepStage.REM, 90.minutes, 30.minutes),
                SleepStageSegment(SleepStage.AWAKE, 120.minutes, 5.minutes),
                SleepStageSegment(SleepStage.AWAKE, 125.minutes, 5.minutes)
            ),
            segments
        )
    }

    @Test
    fun `unstaged sleep, out of bed and unknown are no stage`() {
        val segments = HealthStages.segments(
            listOf(
                stage(STAGE_TYPE_SLEEPING, 0, 60),
                stage(STAGE_TYPE_OUT_OF_BED, 60, 70),
                stage(STAGE_TYPE_UNKNOWN, 70, 80)
            ),
            start,
            end
        )

        assertEquals(emptyList(), segments)
    }

    @Test
    fun `stages are cut to the night and sorted, and those outside it dropped`() {
        val segments = HealthStages.segments(
            listOf(
                stage(STAGE_TYPE_REM, 470, 500),
                stage(STAGE_TYPE_LIGHT, -20, 10),
                stage(STAGE_TYPE_DEEP, -60, -30)
            ),
            start,
            end
        )

        assertEquals(
            listOf(
                SleepStageSegment(SleepStage.LIGHT, 0.minutes, 10.minutes),
                SleepStageSegment(SleepStage.REM, 470.minutes, 10.minutes)
            ),
            segments
        )
    }
}
