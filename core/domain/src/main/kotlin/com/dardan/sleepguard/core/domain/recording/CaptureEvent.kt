package com.dardan.sleepguard.core.domain.recording

import com.dardan.sleepguard.core.domain.detection.LiveSampleClassifier
import java.time.Instant

/**
 * One analysed microphone buffer: the inputs the detection rules take. Produced by
 * the audio adapter's capture. Ported from SleepCore's `CaptureSample`.
 */
public data class CaptureSample(
    /** When the buffer was taken. */
    val time: Instant,
    /** RMS level of the buffer, dBFS ([com.dardan.sleepguard.core.domain.detection.AudioLevels]). */
    val db: Float,
    /** Peak level of the buffer, dBFS: tracks impulsive snoring better than RMS. */
    val peakDb: Float,
    /** The spectral snore score, 0..1; 0 unless capture computes the spectrum. */
    val spectralScore: Float,
    /**
     * The sound classifier's latest snore and speech confidences, 0..1. The classifier
     * answers about twice a second, so consecutive samples repeat them.
     */
    val snoreConfidence: Float,
    val speechConfidence: Float
) {
    /** The detection rules' view of this sample. */
    val reading: LiveSampleClassifier.Reading
        get() = LiveSampleClassifier.Reading(db, peakDb, spectralScore, snoreConfidence, speechConfidence)
}

/**
 * What the capture stream carries: buffers, and the moments the system took the
 * microphone away (a call, another app's audio) and gave it back.
 */
public sealed interface CaptureEvent {
    public data class Sample(val sample: CaptureSample) : CaptureEvent

    /** Listening stopped without being asked to. */
    public data class Interrupted(val at: Instant) : CaptureEvent

    /** Listening is back after [Interrupted]. */
    public data class Resumed(val at: Instant) : CaptureEvent
}

/** Capture could not start or serve a clip. */
public class AudioCaptureException(public val reason: Reason) : Exception(reason.name) {
    public enum class Reason {
        /** The device has no microphone input right now, or the app may not use it. */
        NO_MICROPHONE,

        /** The input reports no channels or no sample rate. */
        INVALID_FORMAT,

        /** A clip was asked for while not listening. */
        NOT_LISTENING
    }
}
