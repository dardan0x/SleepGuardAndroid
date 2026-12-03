package com.dardan.sleepguard.adapter.persistence.room

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightEvent
import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import java.time.Instant
import kotlin.time.Duration.Companion.milliseconds

/*
 * Records ↔ domain values. The only place that knows both shapes; tested by
 * round trip (NightMappersTest). Times are stored as epoch milliseconds.
 */

internal fun Night.toEntity(summary: NightSummary, scoreVersion: String) = NightEntity(
    id = id.value,
    startEpochMs = start.toEpochMilli(),
    endEpochMs = end.toEpochMilli(),
    averageDb = averageDb,
    peakDb = peakDb,
    endReason = endReason.name,
    recordingGaps = RecordingGapCodec.encode(recordingGaps),
    sleepStages = SleepStageCodec.encode(sleepStages),
    score = summary.score,
    snoringMs = summary.snoringDuration.inWholeMilliseconds,
    eventCount = summary.eventCount,
    loudestIntensity = summary.loudestIntensity?.name,
    scoreVersion = scoreVersion
)

internal fun NightEvent.toEntity(nightId: NightId) = NightEventEntity(
    id = id.value,
    nightId = nightId.value,
    startEpochMs = start.toEpochMilli(),
    durationMs = duration.inWholeMilliseconds,
    category = category.name,
    intensity = intensity.name,
    averageDb = averageDb,
    peakDb = peakDb,
    averageConfidence = averageConfidence,
    bursts = SnoreBurstCodec.encode(bursts),
    clipFileName = clipFileName,
    averageSpectralScore = averageSpectralScore,
    dominantFrequency = dominantFrequency,
    spectralCentroid = spectralCentroid,
    lowFreqRatio = lowFreqRatio
)

internal fun NightWithEvents.toDomain() = Night(
    id = NightId(night.id),
    start = Instant.ofEpochMilli(night.startEpochMs),
    end = Instant.ofEpochMilli(night.endEpochMs),
    averageDb = night.averageDb,
    peakDb = night.peakDb,
    events = events.map { it.toDomain() }.sortedBy { it.start },
    recordingGaps = RecordingGapCodec.decode(night.recordingGaps),
    sleepStages = SleepStageCodec.decode(night.sleepStages),
    endReason = Night.EndReason.valueOf(night.endReason)
)

internal fun NightEventEntity.toDomain() = NightEvent(
    id = NightEventId(id),
    start = Instant.ofEpochMilli(startEpochMs),
    duration = durationMs.milliseconds,
    category = SoundCategory.valueOf(category),
    intensity = SnoreIntensity.valueOf(intensity),
    averageDb = averageDb,
    peakDb = peakDb,
    averageConfidence = averageConfidence,
    bursts = SnoreBurstCodec.decode(bursts),
    clipFileName = clipFileName,
    averageSpectralScore = averageSpectralScore,
    dominantFrequency = dominantFrequency,
    spectralCentroid = spectralCentroid,
    lowFreqRatio = lowFreqRatio
)

internal fun NightEntity.toSummary() = NightSummary(
    id = NightId(id),
    start = Instant.ofEpochMilli(startEpochMs),
    end = Instant.ofEpochMilli(endEpochMs),
    score = score,
    snoringDuration = snoringMs.milliseconds,
    eventCount = eventCount,
    loudestIntensity = loudestIntensity?.let(SnoreIntensity::valueOf)
)
