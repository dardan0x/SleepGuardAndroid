package com.dardan.sleepguard.core.domain.model

import java.time.Instant
import java.util.UUID
import kotlin.time.Duration
import kotlin.time.toJavaDuration

/** An event's identity, distinct from a night's. */
@JvmInline
public value class NightEventId(public val value: String) {
    public companion object {
        public fun random(): NightEventId = NightEventId(UUID.randomUUID().toString())
    }
}

/** One detected sound event in a night: snoring, sleep talking, or other noise. Mirrors SleepCore's `NightEvent`. */
public data class NightEvent(
    val id: NightEventId = NightEventId.random(),
    val start: Instant,
    /**
     * From the first to the last detected sample, natural breathing pauses
     * included (the usual definition of a snoring epoch).
     */
    val duration: Duration,
    val category: SoundCategory = SoundCategory.SNORING,
    val intensity: SnoreIntensity,
    /** dBFS, not calibrated dB-SPL. */
    val averageDb: Double = 0.0,
    val peakDb: Double = 0.0,
    /** Mean classifier confidence, 0…1. */
    val averageConfidence: Double = 0.0,
    /** Continuous stretches of sound inside the event. Empty when none closed (very short events, sleep talking). */
    val bursts: List<SnoreBurst> = emptyList(),
    /** The event's audio clip, as a file name the clip store resolves; `null` when no clip was kept. */
    val clipFileName: String? = null,
    /** Mean spectral snore score during the event, 0…1 (0 unless the spectrum was computed). */
    val averageSpectralScore: Double = 0.0,
    /** The clip's spectrum (Hz, Hz, 0…1), averaged over its buffers; 0 when not measured. */
    val dominantFrequency: Double = 0.0,
    val spectralCentroid: Double = 0.0,
    val lowFreqRatio: Double = 0.0
) {
    init {
        require(!duration.isNegative()) { "An event can't have a negative duration" }
    }

    val end: Instant get() = start.plus(duration.toJavaDuration())

    /**
     * Sound actually measured: the sum of bursts. Smaller than [duration] when the
     * event spans pauses or a melody gap; [duration] when the event has no bursts.
     */
    val measuredDuration: Duration
        get() = if (bursts.isEmpty()) duration else bursts.fold(Duration.ZERO) { sum, burst -> sum + burst.duration }
}
