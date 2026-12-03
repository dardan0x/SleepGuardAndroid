package com.dardan.sleepguard.core.domain.detection

/**
 * One live sample's reading, classified into what the detection engine takes: the
 * snore verdict (the sensitivity's [SnoreClassifier] preset, on the buffer's peak
 * level: snoring is impulsive and RMS under-reports it) and the speech verdict (on
 * the RMS level). Ported from SleepCore's `LiveSampleClassifier`.
 *
 * The spectral score stays out of the snore verdict (live detection was validated on
 * the sound classifier only); it is passed through for the event's averages.
 */
public class LiveSampleClassifier(
    sensitivity: DetectionSensitivity,
    public val speech: SpeechClassifier = SpeechClassifier()
) {
    /** One analysed reading, as capture produces it. */
    public data class Reading(
        val db: Float,
        /** `null` when capture doesn't measure it; [db] is used instead. */
        val peakDb: Float?,
        val spectralScore: Float,
        val snoreConfidence: Float,
        val speechConfidence: Float
    )

    public var snore: SnoreClassifier = SnoreClassifier.preset(sensitivity)
        private set

    /** Takes a new sensitivity from the next reading on (a setting changed mid-night). */
    public fun update(sensitivity: DetectionSensitivity) {
        snore = SnoreClassifier.preset(sensitivity)
    }

    /** The engine's input for [reading]. */
    public fun input(reading: Reading, isMelodyPlaying: Boolean): DetectionInput = DetectionInput(
        db = reading.db,
        spectralScore = reading.spectralScore,
        snoreConfidence = reading.snoreConfidence,
        snoreState = snore.classify(db = reading.peakDb ?: reading.db, snoreConfidence = reading.snoreConfidence),
        isSpeech = speech.classify(reading.db, reading.speechConfidence),
        isMelodyPlaying = isMelodyPlaying
    )
}
