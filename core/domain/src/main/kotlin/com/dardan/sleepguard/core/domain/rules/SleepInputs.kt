package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.StageStats
import kotlin.time.Duration

/**
 * Everything the sleep score formula reads, as plain values. Built from a night by
 * [scoreInputs]; a value so the formula is tested without storage.
 */
public data class SleepInputs(
    /** Night length (end − start), recording gaps included. */
    val totalDuration: Duration,
    /** Time nothing was measured (a call). Left out of the percentages; melody gaps are not in it. */
    val unmeasuredDuration: Duration = Duration.ZERO,
    /** Snoring time for the snoring percentage (see [snoringDuration]). */
    val snoringDuration: Duration = Duration.ZERO,
    /** Displayable snoring episodes. */
    val snoringEpisodeCount: Int = 0,
    /** Measured snoring (sum of bursts) per intensity; melody gaps excluded. */
    val quietSnoring: Duration = Duration.ZERO,
    val lightSnoring: Duration = Duration.ZERO,
    val loudSnoring: Duration = Duration.ZERO,
    val epicSnoring: Duration = Duration.ZERO,
    val sleepTalkingCount: Int = 0,
    val sleepTalkingDuration: Duration = Duration.ZERO,
    val stages: StageStats? = null
) {
    /** The part of the night detection could hear: the percentages' denominator. */
    internal val measuredDuration: Duration
        get() = maxOf(totalDuration - unmeasuredDuration, Duration.ZERO)

    /** All measured snoring, any intensity: the intensity ratios' denominator. */
    internal val detectedSnoring: Duration
        get() = quietSnoring + lightSnoring + loudSnoring + epicSnoring
}
