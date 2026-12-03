package com.dardan.sleepguard.core.domain.detection

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 * How readily detection reports snoring. Low suits noisier rooms (stricter
 * filtering), Medium a typical quiet bedroom (the default), High very quiet rooms.
 */
public enum class DetectionSensitivity {
    LOW,
    MEDIUM,
    HIGH;

    /**
     * The shortest snore event kept: isolated single snores (~1 s) survive on
     * Medium and High; Low still filters transient sounds.
     */
    public val minEventDuration: Duration
        get() = when (this) {
            LOW -> 2.seconds
            MEDIUM -> 1.seconds
            HIGH -> 500.milliseconds
        }
}

/**
 * Turns one sample (loudness, the sound classifier's snore confidence, the FFT
 * snore score) into a snoring state. Thresholds are dBFS. Ported from SleepCore's
 * `SnoreClassifier`; the presets are SleepGuard's, calibrated on iOS (F9 notes).
 */
public data class SnoreClassifier(
    val quietThreshold: Float,
    val lightThreshold: Float,
    val loudThreshold: Float,
    val epicThreshold: Float,
    /** Minimum classifier confidence to count as snoring at all. */
    val confidenceGate: Float,
    /** Confidence needed for epic. */
    val highConfidenceGate: Float,
    /** Counts as quiet even below every dB floor. */
    val quietFallbackGate: Float
) {
    /** The classifier's confidence when there is one, else the FFT score. Never loudness alone. */
    public fun classify(db: Float, spectralScore: Float = 0f, snoreConfidence: Float = 0f): DetectionState = when {
        snoreConfidence > 0f -> classifyWithSoundAnalysis(db, snoreConfidence)
        spectralScore > 0f -> classifyWithSpectral(db, spectralScore)
        else -> DetectionState.NONE
    }

    /** Plain dB tiers, inclusive. */
    public fun classifyWithThresholds(db: Float): DetectionState = when {
        db >= epicThreshold -> DetectionState.EPIC
        db >= loudThreshold -> DetectionState.LOUD
        db >= lightThreshold -> DetectionState.LIGHT
        db >= quietThreshold -> DetectionState.QUIET
        else -> DetectionState.NONE
    }

    /** Gated by the classifier's confidence; loudness picks the tier, and epic needs [highConfidenceGate]. */
    public fun classifyWithSoundAnalysis(db: Float, snoreConfidence: Float): DetectionState = when {
        snoreConfidence < confidenceGate -> DetectionState.NONE
        db >= epicThreshold && snoreConfidence >= highConfidenceGate -> DetectionState.EPIC
        db >= loudThreshold -> DetectionState.LOUD
        db >= lightThreshold -> DetectionState.LIGHT
        db >= quietThreshold -> DetectionState.QUIET
        snoreConfidence >= quietFallbackGate -> DetectionState.QUIET
        else -> DetectionState.NONE
    }

    /**
     * FFT path: needs a snore-like spectrum (score ≥ 0.6; breathing reaches
     * 0.4–0.7) and some loudness; a weaker score raises every threshold.
     */
    @Suppress("MagicNumber") // SleepCore's spectral rule, ported as written.
    public fun classifyWithSpectral(db: Float, spectralScore: Float): DetectionState {
        if (spectralScore < 0.6f || db < quietThreshold - 5f) return DetectionState.NONE
        val slack = 1.0f - spectralScore
        return when {
            db >= epicThreshold + slack * 3f -> DetectionState.EPIC
            db >= loudThreshold + slack * 5f -> DetectionState.LOUD
            db >= lightThreshold + slack * 8f -> DetectionState.LIGHT
            db >= quietThreshold + slack * 10f -> DetectionState.QUIET
            else -> DetectionState.NONE
        }
    }

    public companion object {
        /** SleepGuard's calibrated presets (iOS, 2026-06-01). */
        @Suppress("MagicNumber") // The presets are the data.
        public fun preset(sensitivity: DetectionSensitivity): SnoreClassifier = when (sensitivity) {
            DetectionSensitivity.LOW -> SnoreClassifier(-45f, -35f, -15f, -5f, 0.45f, 0.65f, 0.55f)
            DetectionSensitivity.MEDIUM -> SnoreClassifier(-50f, -40f, -20f, -10f, 0.35f, 0.55f, 0.45f)
            DetectionSensitivity.HIGH -> SnoreClassifier(-55f, -45f, -25f, -15f, 0.25f, 0.45f, 0.35f)
        }
    }
}

/** Whether one sample is sleep talking. Runs beside the snore classifier; snoring wins when both fire. */
public data class SpeechClassifier(
    val confidenceThreshold: Float = DEFAULT_CONFIDENCE_THRESHOLD,
    val dbFloor: Float = DEFAULT_DB_FLOOR
) {
    public enum class Verdict { SPEECH, LOW_CONFIDENCE, TOO_QUIET }

    public fun verdict(db: Float, speechConfidence: Float): Verdict = when {
        speechConfidence < confidenceThreshold -> Verdict.LOW_CONFIDENCE
        db < dbFloor -> Verdict.TOO_QUIET
        else -> Verdict.SPEECH
    }

    public fun classify(db: Float, speechConfidence: Float): Boolean = verdict(db, speechConfidence) == Verdict.SPEECH

    private companion object {
        const val DEFAULT_CONFIDENCE_THRESHOLD = 0.5f
        const val DEFAULT_DB_FLOOR = -55f
    }
}
