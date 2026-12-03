package com.dardan.sleepguard.core.domain.recording

import com.dardan.sleepguard.core.domain.detection.AudioLevels
import com.dardan.sleepguard.core.domain.detection.DetectedSnoreEvent
import com.dardan.sleepguard.core.domain.detection.DetectedSpeechEvent
import com.dardan.sleepguard.core.domain.detection.DetectionOutput
import com.dardan.sleepguard.core.domain.detection.DetectionState
import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightEvent
import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.RecordingGap
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.domain.rules.adding
import com.dardan.sleepguard.core.domain.rules.markingLastSnoringResumed
import java.time.Instant
import kotlin.math.max
import kotlin.time.Duration

/**
 * The night being recorded: a value [RecordingSession] owns and replaces, never a
 * database record. [night] turns it into the [Night] that is saved or checkpointed.
 */
public data class RecordingDraft(
    val id: NightId = NightId.random(),
    val start: Instant,
    /** Detected events in the order they finished. */
    val events: List<NightEvent> = emptyList(),
    val recordingGaps: List<RecordingGap> = emptyList(),
    /** Loudest RMS level heard, dBFS. The floor until the first sample. */
    val peakDb: Double = AudioLevels.FLOOR_DB.toDouble(),
    /** The sum of every sample's level, for [averageDb]. */
    val levelSum: Double = 0.0,
    val sampleCount: Int = 0
) {
    /** Mean RMS level of every sample, dBFS; 0 before the first. */
    val averageDb: Double get() = if (sampleCount > 0) levelSum / sampleCount else 0.0

    internal fun addingLevel(db: Float): RecordingDraft =
        copy(levelSum = levelSum + db, sampleCount = sampleCount + 1, peakDb = max(peakDb, db.toDouble()))

    /** A snore event detection kept, with its clip (raw until compressed). */
    internal fun adding(detected: DetectedSnoreEvent, clip: String?): RecordingDraft {
        val event = NightEvent(
            id = detected.id,
            start = detected.start,
            duration = detected.duration,
            intensity = detected.intensity,
            averageDb = detected.averageDb,
            peakDb = detected.peakDb,
            averageConfidence = detected.averageConfidence,
            bursts = detected.bursts,
            clipFileName = clip
        )
        return copy(events = events + event)
    }

    private fun adding(detected: DetectedSpeechEvent): RecordingDraft {
        val event = NightEvent(
            start = detected.start,
            duration = detected.duration,
            category = SoundCategory.SLEEP_TALKING,
            intensity = SnoreIntensity.QUIET,
            averageDb = detected.averageDb,
            peakDb = detected.peakDb
        )
        return copy(events = events + event)
    }

    /** Points event [id] at its compressed clip; `null` when the event isn't in the draft. */
    internal fun withClip(id: NightEventId, clipFileName: String): RecordingDraft? {
        if (events.none { it.id == id }) return null
        return copy(events = events.map { if (it.id == id) it.copy(clipFileName = clipFileName) else it })
    }

    /** The draft after an output that changes only the draft (a speech event, a gap, a resumed mark). */
    internal fun applying(output: DetectionOutput): RecordingDraft = when (output) {
        is DetectionOutput.SpeechEventFinalized -> adding(output.event)

        is DetectionOutput.RecordingGapOutput -> addingGap(output.start, output.duration, RecordingGap.Kind.MELODY)

        // The microphone was taken (a call): the score leaves this time out.
        is DetectionOutput.InterruptionGap ->
            addingGap(output.start, output.duration, RecordingGap.Kind.INTERRUPTION)

        DetectionOutput.SnoringResumedAfterMelody -> copy(recordingGaps = recordingGaps.markingLastSnoringResumed())

        else -> this
    }

    private fun addingGap(start: Instant, duration: Duration, kind: RecordingGap.Kind): RecordingDraft =
        copy(recordingGaps = recordingGaps.adding(start, duration, this.start, kind = kind))

    /** The finished night. [end] is clamped to [start]. */
    public fun night(end: Instant, endReason: Night.EndReason = Night.EndReason.STOPPED): Night = Night(
        id = id,
        start = start,
        end = maxOf(end, start),
        averageDb = averageDb,
        peakDb = if (sampleCount > 0) peakDb else 0.0,
        events = events,
        recordingGaps = recordingGaps,
        endReason = endReason
    )
}

/** What the recording screen shows, a few times a second. */
public data class LiveSnapshot(
    /** When the latest sample was taken. */
    val time: Instant,
    /** RMS level of that sample, dBFS. */
    val db: Float,
    val snoreState: DetectionState,
    val isSpeech: Boolean,
    /** Events kept so far. */
    val eventCount: Int
)
