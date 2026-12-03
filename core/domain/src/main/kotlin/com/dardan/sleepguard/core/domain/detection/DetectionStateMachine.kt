package com.dardan.sleepguard.core.domain.detection

import com.dardan.sleepguard.core.domain.common.since
import com.dardan.sleepguard.core.domain.detection.DetectionTiming.EVENT_GAP_THRESHOLD
import com.dardan.sleepguard.core.domain.detection.DetectionTiming.MELODY_MIN_PLAY_DURATION
import com.dardan.sleepguard.core.domain.detection.DetectionTiming.POST_MELODY_BREATHING_DELAY
import com.dardan.sleepguard.core.domain.detection.DetectionTiming.SUSTAINED_RUN_DURATION
import com.dardan.sleepguard.core.domain.model.NightEventId
import java.time.Instant
import kotlin.time.Duration

/**
 * The real-time snore and sleep-talking event state machine, SleepCore's `DetectionStateMachine`
 * rule for rule (its tests and replay goldens are ported too). No clock: every call takes the
 * time, and every rule is in time, not sample counts. Not thread-safe: [DetectionEngine] owns one.
 *
 * The Snore Interrupter is a feedback loop: [ingest] may emit [DetectionOutput.MelodyRequested];
 * the owner reports back [melodyDidStart] (if it started) and [melodyDidStop] (whenever it stops).
 */
public class DetectionStateMachine(
    public var settings: Settings,
    private val makeId: () -> NightEventId = NightEventId::random
) {
    public data class Settings(
        /** Snore events shorter than this are discarded (sensitivity-dependent). */
        val minEventDuration: Duration,
        /** Events under 3 s need at least this mean classifier confidence. */
        val highConfidenceGate: Float,
        val detectSleepTalking: Boolean
    )

    private var event: OpenSnoreEvent? = null
    private var lastSnoringSampleTime: Instant? = null

    /** First sample of the current snoring run; `null` when the run is broken. */
    private var snoreRunStart: Instant? = null

    /** First sample of the current non-snoring run (melody stop rule). */
    private var nonSnoreRunStart: Instant? = null
    private var melodyStartTime: Instant? = null

    /** When capture was interrupted; `null` while the microphone is capturing. */
    private var capturePauseStart: Instant? = null
    private var melodyResumeTime: Instant? = null
    private var postMelodySnoringDetected = false
    private val speech = SpeechEvents()

    public val hasActiveSnoreEvent: Boolean get() = event != null
    public val hasActiveSpeechEvent: Boolean get() = speech.isActive

    public fun ingest(input: DetectionInput, now: Instant): List<DetectionOutput> {
        val outputs = mutableListOf<DetectionOutput>()
        when (input.snoreState) {
            DetectionState.NONE -> ingestNonSnoring(input, now, outputs)
            else -> ingestSnoring(input, now, outputs)
        }
        return outputs
    }

    private fun ingestSnoring(input: DetectionInput, now: Instant, outputs: MutableList<DetectionOutput>) {
        // Snoring takes priority: end any active speech event right now.
        if (speech.isActive) speech.finalize(endTime = now, now = now, outputs = outputs)
        val runStart = snoreRunStart ?: now
        snoreRunStart = runStart
        nonSnoreRunStart = null
        // During the post-melody breathing delay, don't extend the event until
        // sustained snoring confirms it; transients shouldn't make the gap count.
        if (melodyResumeTime == null || postMelodySnoringDetected) lastSnoringSampleTime = now
        if (now.since(runStart) < SUSTAINED_RUN_DURATION) return
        val open = event
        if (open == null) {
            // Backdated to the first sample of the run.
            val id = makeId()
            event = OpenSnoreEvent(id, runStart, input)
            outputs += DetectionOutput.SnoreEventStarted(id, runStart)
            outputs += DetectionOutput.MelodyRequested
            return
        }
        open.add(input, now)
        // Sustained snoring within the breathing delay: the melody gap counts.
        if (melodyResumeTime != null && !postMelodySnoringDetected) {
            postMelodySnoringDetected = true
            lastSnoringSampleTime = now
            outputs += DetectionOutput.SnoringResumedAfterMelody
        }
        // The event stays open across melody gaps, but sustained snoring after a
        // melody should still play it again.
        outputs += DetectionOutput.MelodyRequested
    }

    private fun ingestNonSnoring(input: DetectionInput, now: Instant, outputs: MutableList<DetectionOutput>) {
        // The breathing delay expired without snoring: end the event at the last
        // pre-melody snoring sample so the gap isn't counted.
        val resumeTime = melodyResumeTime
        val delayExpired = resumeTime != null && now.since(resumeTime) >= POST_MELODY_BREATHING_DELAY
        if (delayExpired && event != null && !postMelodySnoringDetected) {
            melodyResumeTime = null
            finalizeSnoreEvent(now, outputs)
            return
        }
        snoreRunStart = null
        if (nonSnoreRunStart == null) nonSnoreRunStart = now
        event?.closeBurst(now)
        if (silenceEndsEvent(input, now)) finalizeSnoreEvent(now, outputs)
        if (melodyPlaysOn(input, now, outputs)) return
        if (settings.detectSleepTalking) speech.ingest(input, now, outputs)
    }

    /** Ten seconds since the last snoring sample; not while the melody plays (levels are stale then). */
    private fun silenceEndsEvent(input: DetectionInput, now: Instant): Boolean {
        val lastSnore = lastSnoringSampleTime ?: return false
        return event != null && !input.isMelodyPlaying && now.since(lastSnore) >= EVENT_GAP_THRESHOLD
    }

    /**
     * Sustained non-snoring asks the playing melody to stop once it has played its minimum.
     * `true` while it must keep playing, which ends this sample's handling (as in SleepCore).
     */
    private fun melodyPlaysOn(input: DetectionInput, now: Instant, outputs: MutableList<DetectionOutput>): Boolean {
        val run = nonSnoreRunStart ?: now
        val sustained = input.isMelodyPlaying && now.since(run) >= SUSTAINED_RUN_DURATION
        val tooEarly = melodyStartTime?.let { now.since(it) < MELODY_MIN_PLAY_DURATION } ?: false
        if (sustained && !tooEarly) {
            outputs += DetectionOutput.MelodyStopRequested
            nonSnoreRunStart = null
        }
        return sustained && tooEarly
    }

    /** The requested melody started (the microphone pauses): closes the clip and the burst, not the event. */
    public fun melodyDidStart(now: Instant): List<DetectionOutput> {
        melodyStartTime = now
        event?.closeBurst(lastSnoringSampleTime ?: now)
        snoreRunStart = null
        nonSnoreRunStart = null
        return listOf(DetectionOutput.EventClipClosed)
    }

    /** The melody stopped, for any reason: the recording gap, and the breathing delay if an event is open. */
    public fun melodyDidStop(now: Instant): List<DetectionOutput> {
        val start = melodyStartTime ?: return emptyList()
        melodyStartTime = null
        if (event != null) {
            melodyResumeTime = now
            postMelodySnoringDetected = false
        }
        // Stale pause-time samples must not stop the next melody immediately.
        nonSnoreRunStart = null
        return listOf(DetectionOutput.RecordingGapOutput(start, now.since(start)))
    }

    /** Capture stopped (a call, another app): open events end at their last sample, now. */
    public fun captureDidPause(now: Instant): List<DetectionOutput> {
        if (capturePauseStart != null) return emptyList()
        capturePauseStart = now
        val outputs = mutableListOf<DetectionOutput>()
        if (event != null) finalizeSnoreEvent(now, outputs)
        if (speech.isActive) speech.finalize(endTime = null, now = now, outputs = outputs)
        snoreRunStart = null
        nonSnoreRunStart = null
        speech.breakRun()
        return outputs
    }

    /** Capture resumed: the paused span becomes an interruption gap. */
    public fun captureDidResume(now: Instant): List<DetectionOutput> {
        val start = capturePauseStart ?: return emptyList()
        capturePauseStart = null
        return listOf(DetectionOutput.InterruptionGap(start, now.since(start)))
    }

    /** Night end: ends open events; a night ending during an interruption keeps the paused span as a gap. */
    public fun finalizeActiveEvents(now: Instant): List<DetectionOutput> {
        val outputs = captureDidResume(now).toMutableList()
        if (event != null) finalizeSnoreEvent(now, outputs)
        if (speech.isActive) speech.finalize(endTime = null, now = now, outputs = outputs)
        return outputs
    }

    private fun finalizeSnoreEvent(now: Instant, outputs: MutableList<DetectionOutput>) {
        val open = event ?: return
        val result = open.finish(end = lastSnoringSampleTime ?: now, settings = settings)
        outputs += result
        event = null
        // A discard deliberately leaves the melody state as it was.
        if (result is DetectionOutput.SnoreEventFinalized) {
            melodyResumeTime = null
            postMelodySnoringDetected = false
        }
    }
}
