package com.dardan.sleepguard.core.domain.model

import java.time.Instant
import java.util.UUID
import kotlin.time.Duration
import kotlin.time.toKotlinDuration

/** A night's identity. A value class, so a night id is never passed where another id belongs. */
@JvmInline
public value class NightId(public val value: String) {
    public companion object {
        public fun random(): NightId = NightId(UUID.randomUUID().toString())
    }
}

/**
 * A finished night: what was recorded between [start] and [end].
 *
 * A plain value, not a database row: the persistence adapter maps its tables to
 * and from it, and the rules in `rules/` (episodes, snoring time, score) run on
 * it, so every screen computes the same numbers for a night. Mirrors SleepCore's
 * `Night`, field for field.
 */
public data class Night(
    val id: NightId = NightId.random(),
    val start: Instant,
    val end: Instant,
    /** dBFS (relative to digital full scale), not calibrated dB-SPL. */
    val averageDb: Double = 0.0,
    val peakDb: Double = 0.0,
    /** Every detected event, any category, in no particular order. */
    val events: List<NightEvent> = emptyList(),
    /** When the microphone was paused (Snore Interrupter) or taken away (a call). */
    val recordingGaps: List<RecordingGap> = emptyList(),
    /** From Health Connect, when available. Empty otherwise. */
    val sleepStages: List<SleepStageSegment> = emptyList(),
    val endReason: EndReason = EndReason.STOPPED
) {
    init {
        require(!end.isBefore(start)) { "A night can't end before it starts" }
    }

    /** End − start, recording gaps included. */
    val duration: Duration get() = java.time.Duration.between(start, end).toKotlinDuration()

    /** Why recording stopped. */
    public enum class EndReason {
        /** The user stopped it. */
        STOPPED,

        /** Saved automatically before the battery ran out. */
        LOW_BATTERY
    }
}
