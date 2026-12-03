package com.dardan.sleepguard.core.domain.detection

import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.model.SnoreBurst
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import java.time.Instant
import kotlin.time.Duration

/** One classified 50 ms sample, as the detection state machine sees it. Ported from SleepCore. */
public data class DetectionInput(
    /** RMS level. Event loudness statistics use this, not the peak. */
    val db: Float,
    val spectralScore: Float = 0f,
    val snoreConfidence: Float = 0f,
    /** The snore classifier's verdict for this sample. */
    val snoreState: DetectionState,
    /** The speech classifier's verdict for this sample. */
    val isSpeech: Boolean = false,
    /** Whether the Snore Interrupter is playing when the sample arrives. */
    val isMelodyPlaying: Boolean = false
)

/** A snore event that passed every filter, ready to keep. */
public data class DetectedSnoreEvent(
    val id: NightEventId,
    val start: Instant,
    val duration: Duration,
    val intensity: SnoreIntensity,
    val averageDb: Double,
    val peakDb: Double,
    val averageConfidence: Double,
    val averageSpectralScore: Double,
    /** Offsets from [start]. Empty when no burst closed. */
    val bursts: List<SnoreBurst>
)

/** A sleep-talking event that passed the minimum duration, ready to keep. */
public data class DetectedSpeechEvent(
    val start: Instant,
    val duration: Duration,
    val averageDb: Double,
    val peakDb: Double
)

/** What the state machine asks its owner to do, emitted in the order to perform them. */
public sealed interface DetectionOutput {
    public enum class DiscardReason { BELOW_MINIMUM_DURATION, LOW_CONFIDENCE_SHORT_EVENT }

    /** A snore event began at [start] (backdated to the first sustained sample). Start its clip. */
    public data class SnoreEventStarted(val id: NightEventId, val start: Instant) : DetectionOutput

    /** Sustained snoring: ask the Snore Interrupter to play; report back if it starts. */
    public data object MelodyRequested : DetectionOutput

    /** Sustained non-snoring after the melody's minimum play time: stop it. */
    public data object MelodyStopRequested : DetectionOutput

    /** The open event's clip must close now (the microphone is about to pause). */
    public data object EventClipClosed : DetectionOutput

    /** Snoring resumed within the breathing delay after a melody: the latest gap counts as snoring. */
    public data object SnoringResumedAfterMelody : DetectionOutput

    /** The melody ran from [start] for [duration]: record a recording gap. */
    public data class RecordingGapOutput(val start: Instant, val duration: Duration) : DetectionOutput

    /** Capture was interrupted (a call) from [start] for [duration]: record an interruption gap. */
    public data class InterruptionGap(val start: Instant, val duration: Duration) : DetectionOutput

    public data class SnoreEventFinalized(val event: DetectedSnoreEvent) : DetectionOutput

    /** The event was filtered out. Delete its clip. */
    public data class SnoreEventDiscarded(val id: NightEventId, val reason: DiscardReason) : DetectionOutput

    public data class SpeechEventFinalized(val event: DetectedSpeechEvent) : DetectionOutput
}
