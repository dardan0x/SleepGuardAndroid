package com.dardan.sleepguard.core.domain.detection

import com.dardan.sleepguard.core.domain.common.since
import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.model.SnoreBurst
import java.time.Instant
import kotlin.math.max
import kotlin.time.Duration.Companion.seconds

/**
 * The snore event [DetectionStateMachine] has open: its running sums and bursts,
 * and the filters that decide, at the end, whether it is kept. SleepCore keeps
 * these as the machine's `activeEvent…` fields; here they are one object, created
 * with the event and dropped when it ends.
 */
internal class OpenSnoreEvent(val id: NightEventId, val start: Instant, first: DetectionInput) {
    private var intensity = first.snoreState.intensity
    private var dbSum = first.db.toDouble()
    private var dbCount = 1
    private var peakDb = first.db.toDouble()
    private var confidenceSum = if (first.snoreConfidence > 0f) first.snoreConfidence.toDouble() else 0.0
    private var confidenceCount = if (first.snoreConfidence > 0f) 1 else 0
    private var spectralSum = if (first.spectralScore > 0f) first.spectralScore.toDouble() else 0.0
    private var spectralCount = if (first.spectralScore > 0f) 1 else 0

    /** The burst in progress; `null` between bursts. */
    private var burstStart: Instant? = start
    private val bursts = mutableListOf<Pair<Instant, Instant>>()

    /** A further sustained snoring sample. */
    fun add(input: DetectionInput, at: Instant) {
        val db = input.db.toDouble()
        dbSum += db
        dbCount += 1
        peakDb = max(peakDb, db)
        if (input.snoreConfidence > 0f) {
            confidenceSum += input.snoreConfidence.toDouble()
            confidenceCount += 1
        }
        if (input.spectralScore > 0f) {
            spectralSum += input.spectralScore.toDouble()
            spectralCount += 1
        }
        val sampleIntensity = input.snoreState.intensity
        if (sampleIntensity > intensity) intensity = sampleIntensity
        // A new burst after a brief pause.
        if (burstStart == null) burstStart = at
    }

    /** Ends the burst in progress at [end], if there is one. */
    fun closeBurst(end: Instant) {
        burstStart?.let { bursts += it to end }
        burstStart = null
    }

    /**
     * The event, ending at [end] (the last snoring sample): kept, or discarded as
     * too short, or as a short event without enough confidence.
     */
    fun finish(end: Instant, settings: DetectionStateMachine.Settings): DetectionOutput {
        closeBurst(end)
        val span = end.since(start)
        val averageConfidence = if (confidenceCount > 0) confidenceSum / confidenceCount else 0.0
        val averageSpectralScore = if (spectralCount > 0) spectralSum / spectralCount else 0.0
        // Short events need high confidence: the classifier's gate when it contributed,
        // a stronger spectral score otherwise.
        val confident = if (confidenceCount > 0) {
            averageConfidence >= settings.highConfidenceGate.toDouble()
        } else {
            averageSpectralScore >= SHORT_EVENT_SPECTRAL_GATE
        }
        val discard = when {
            span < settings.minEventDuration -> DetectionOutput.DiscardReason.BELOW_MINIMUM_DURATION
            span < SHORT_EVENT_THRESHOLD && !confident -> DetectionOutput.DiscardReason.LOW_CONFIDENCE_SHORT_EVENT
            else -> null
        }
        if (discard != null) return DetectionOutput.SnoreEventDiscarded(id, discard)
        return DetectionOutput.SnoreEventFinalized(
            DetectedSnoreEvent(
                id = id,
                start = start,
                duration = span,
                intensity = intensity,
                averageDb = if (dbCount > 0) dbSum / dbCount else 0.0,
                peakDb = peakDb,
                averageConfidence = averageConfidence,
                averageSpectralScore = averageSpectralScore,
                bursts = bursts.map { (from, to) -> SnoreBurst(from.since(start), to.since(start)) }
            )
        )
    }

    private companion object {
        /** Events shorter than this must clear the high-confidence gate. */
        val SHORT_EVENT_THRESHOLD = 3.seconds

        /** Spectral-only short events need this mean spectral score. */
        const val SHORT_EVENT_SPECTRAL_GATE = 0.65
    }
}
