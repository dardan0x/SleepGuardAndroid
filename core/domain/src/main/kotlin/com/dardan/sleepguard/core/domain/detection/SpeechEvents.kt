package com.dardan.sleepguard.core.domain.detection

import com.dardan.sleepguard.core.domain.common.since
import java.time.Instant
import kotlin.math.max
import kotlin.time.Duration.Companion.milliseconds

/**
 * Sleep talking inside [DetectionStateMachine]: the run of speech samples and the
 * event it opens. SleepCore keeps these as the machine's `…Speech…` fields.
 */
internal class SpeechEvents {
    private var start: Instant? = null
    private var dbSum = 0.0
    private var dbCount = 0
    private var peakDb = 0.0
    private var lastSampleTime: Instant? = null

    /** First sample of the current speech run. */
    private var runStart: Instant? = null

    val isActive: Boolean get() = start != null

    /** A non-snoring sample, with sleep talking on. */
    fun ingest(input: DetectionInput, now: Instant, outputs: MutableList<DetectionOutput>) {
        if (input.isSpeech) {
            val run = runStart ?: now
            runStart = run
            lastSampleTime = now
            if (now.since(run) < DetectionTiming.SUSTAINED_RUN_DURATION) return
            val db = input.db.toDouble()
            if (start == null) {
                start = run
                dbSum = db
                dbCount = 1
                peakDb = db
            } else {
                dbSum += db
                dbCount += 1
                peakDb = max(peakDb, db)
            }
        } else {
            runStart = null
            val last = lastSampleTime
            if (last != null && start != null && now.since(last) >= DetectionTiming.EVENT_GAP_THRESHOLD) {
                finalize(endTime = null, now = now, outputs = outputs)
            }
        }
    }

    /** Ends the event at [endTime] (else its last speech sample, else [now]); kept if long enough. */
    fun finalize(endTime: Instant?, now: Instant, outputs: MutableList<DetectionOutput>) {
        val eventStart = start ?: return
        val span = (endTime ?: lastSampleTime ?: now).since(eventStart)
        if (span >= MIN_EVENT_DURATION) {
            outputs += DetectionOutput.SpeechEventFinalized(
                DetectedSpeechEvent(
                    start = eventStart,
                    duration = span,
                    averageDb = if (dbCount > 0) dbSum / dbCount else 0.0,
                    peakDb = peakDb
                )
            )
        }
        start = null
        dbSum = 0.0
        dbCount = 0
        peakDb = 0.0
    }

    /** Capture paused: the run starts over. */
    fun breakRun() {
        runStart = null
    }

    private companion object {
        /** Sleep-talking utterances shorter than this are discarded. */
        val MIN_EVENT_DURATION = 500.milliseconds
    }
}
