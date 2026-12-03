package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.common.since
import com.dardan.sleepguard.core.domain.model.RecordingGap
import java.time.Instant
import kotlin.time.Duration

/*
 * A night's gaps as recording adds them: detection reports a gap with a time, the
 * night stores it as an offset from its start. Ported from SleepCore's
 * `RecordingGap+List`.
 */

/** Adds the gap that starts at [start]. An empty gap, or one before the night started, is left out. */
public fun List<RecordingGap>.adding(
    start: Instant,
    duration: Duration,
    nightStart: Instant,
    snoringResumed: Boolean = false,
    kind: RecordingGap.Kind = RecordingGap.Kind.MELODY
): List<RecordingGap> {
    val offset = start.since(nightStart)
    if (duration <= Duration.ZERO || offset.isNegative()) return this
    return this + RecordingGap(offset, duration, snoringResumed, kind)
}

/** Marks the latest melody gap as followed by snoring. An interruption since then doesn't take the mark. */
public fun List<RecordingGap>.markingLastSnoringResumed(): List<RecordingGap> {
    val index = indexOfLast { it.kind == RecordingGap.Kind.MELODY }
    if (index < 0) return this
    return toMutableList().also { it[index] = it[index].copy(snoringResumed = true) }
}
