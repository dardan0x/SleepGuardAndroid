package com.dardan.sleepguard.adapter.health

import androidx.health.connect.client.records.SleepSessionRecord
import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import java.time.Instant
import kotlin.time.toKotlinDuration

/** Health Connect's sleep stages as the night's. Pure, so it is tested off-device. */
internal object HealthStages {
    /**
     * [stages] as segments of the night from [start] to [end]: only the four stages the score
     * knows, cut to the night, in time order. Unstaged sleep ("sleeping", out of bed, unknown) is
     * no stage, as on iOS. Awake in bed counts as awake: Health Connect splits what HealthKit doesn't.
     */
    fun segments(stages: List<SleepSessionRecord.Stage>, start: Instant, end: Instant): List<SleepStageSegment> =
        stages.mapNotNull { stage ->
            val type = sleepStage(stage.stage) ?: return@mapNotNull null
            val from = maxOf(stage.startTime, start)
            val to = minOf(stage.endTime, end)
            if (!from.isBefore(to)) return@mapNotNull null
            SleepStageSegment(
                type,
                startOffset = java.time.Duration.between(start, from).toKotlinDuration(),
                duration = java.time.Duration.between(from, to).toKotlinDuration()
            )
        }.sortedBy { it.startOffset }

    private fun sleepStage(type: Int): SleepStage? = when (type) {
        SleepSessionRecord.STAGE_TYPE_LIGHT -> SleepStage.LIGHT
        SleepSessionRecord.STAGE_TYPE_DEEP -> SleepStage.DEEP
        SleepSessionRecord.STAGE_TYPE_REM -> SleepStage.REM
        SleepSessionRecord.STAGE_TYPE_AWAKE, SleepSessionRecord.STAGE_TYPE_AWAKE_IN_BED -> SleepStage.AWAKE
        else -> null
    }
}
