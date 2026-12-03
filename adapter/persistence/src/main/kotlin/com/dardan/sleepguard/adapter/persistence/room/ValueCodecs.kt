package com.dardan.sleepguard.adapter.persistence.room

import com.dardan.sleepguard.core.domain.model.RecordingGap
import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import com.dardan.sleepguard.core.domain.model.SnoreBurst
import kotlin.time.Duration.Companion.milliseconds

/*
 * Small value lists that are never queried, each in one text column: entries
 * separated by `;`, fields by `:`, times in milliseconds, enums by name.
 * Tested by round trip (ValueCodecsTest).
 */

/** Bursts as `startMs:endMs`. */
internal object SnoreBurstCodec {
    fun encode(bursts: List<SnoreBurst>): String =
        bursts.joinToString(";") { "${it.startOffset.inWholeMilliseconds}:${it.endOffset.inWholeMilliseconds}" }

    fun decode(value: String): List<SnoreBurst> = entries(value).map { (start, end) ->
        SnoreBurst(startOffset = start.toLong().milliseconds, endOffset = end.toLong().milliseconds)
    }
}

/** Gaps as `startMs:durationMs:KIND:resumed`. */
internal object RecordingGapCodec {
    fun encode(gaps: List<RecordingGap>): String = gaps.joinToString(";") {
        "${it.startOffset.inWholeMilliseconds}:${it.duration.inWholeMilliseconds}:${it.kind.name}:${it.snoringResumed}"
    }

    fun decode(value: String): List<RecordingGap> = entries(value).map { (start, duration, kind, resumed) ->
        RecordingGap(
            startOffset = start.toLong().milliseconds,
            duration = duration.toLong().milliseconds,
            kind = RecordingGap.Kind.valueOf(kind),
            snoringResumed = resumed.toBooleanStrict()
        )
    }
}

/** Stage segments as `STAGE:startMs:durationMs`. */
internal object SleepStageCodec {
    fun encode(segments: List<SleepStageSegment>): String = segments.joinToString(";") {
        "${it.stage.name}:${it.startOffset.inWholeMilliseconds}:${it.duration.inWholeMilliseconds}"
    }

    fun decode(value: String): List<SleepStageSegment> = entries(value).map { (stage, start, duration) ->
        SleepStageSegment(
            stage = SleepStage.valueOf(stage),
            startOffset = start.toLong().milliseconds,
            duration = duration.toLong().milliseconds
        )
    }
}

private fun entries(value: String): List<List<String>> =
    value.split(';').filter(String::isNotEmpty).map { it.split(':') }
