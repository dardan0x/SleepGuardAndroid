package com.dardan.sleepguard.core.domain.detection

import com.dardan.sleepguard.core.domain.recording.CaptureSample
import java.time.Instant
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * Ported from SleepCore's `LiveSampleClassifierTests`, `CaptureSampleTests` and the
 * level cases of `CaptureRulesTests`.
 */
class LiveSampleClassifierTest {
    private fun reading(db: Float, peak: Float? = null, snore: Float = 0f, speech: Float = 0f) =
        LiveSampleClassifier.Reading(db, peak, spectralScore = 0.3f, snoreConfidence = snore, speechConfidence = speech)

    private val medium = SnoreClassifier.preset(DetectionSensitivity.MEDIUM)

    @Test
    fun `the snore verdict uses the peak and the preset`() {
        val input = LiveSampleClassifier(DetectionSensitivity.MEDIUM)
            .input(reading(db = -60f, peak = -25f, snore = 0.6f), isMelodyPlaying = false)
        assertEquals(medium.classify(-25f, snoreConfidence = 0.6f), input.snoreState)
        assertNotEquals(DetectionState.NONE, input.snoreState)
        assertEquals(-60f, input.db) // passed through for the averages
        assertEquals(0.3f, input.spectralScore)
    }

    @Test
    fun `without a peak the RMS level is used`() {
        val input = LiveSampleClassifier(DetectionSensitivity.MEDIUM)
            .input(reading(db = -25f, snore = 0.6f), isMelodyPlaying = false)
        assertEquals(medium.classify(-25f, snoreConfidence = 0.6f), input.snoreState)
    }

    @Test
    fun `speech uses the RMS level`() {
        val classifier = LiveSampleClassifier(DetectionSensitivity.MEDIUM)
        assertTrue(classifier.input(reading(db = -40f, speech = 0.8f), isMelodyPlaying = false).isSpeech)
        assertFalse(classifier.input(reading(db = -70f, speech = 0.8f), isMelodyPlaying = false).isSpeech)
    }

    @Test
    fun `a new sensitivity applies from the next reading`() {
        val classifier = LiveSampleClassifier(DetectionSensitivity.LOW)
        classifier.update(DetectionSensitivity.HIGH)
        assertEquals(SnoreClassifier.preset(DetectionSensitivity.HIGH), classifier.snore)
        assertTrue(classifier.input(reading(db = -50f), isMelodyPlaying = true).isMelodyPlaying)
    }

    @Test
    fun `a capture sample is its reading`() {
        val sample =
            CaptureSample(
                Instant.EPOCH,
                db = -30f,
                peakDb = -20f,
                spectralScore = 0.4f,
                snoreConfidence = 0.7f,
                speechConfidence = 0.1f
            )
        assertEquals(LiveSampleClassifier.Reading(-30f, -20f, 0.4f, 0.7f, 0.1f), sample.reading)
    }

    @Test
    fun `levels of a known signal`() {
        val half = FloatArray(1024) { if (it % 2 == 0) 0.5f else -0.5f }
        assertTrue(abs(AudioLevels.rmsDb(half) - -6.0206f) < 0.001f)
        assertTrue(abs(AudioLevels.peakDb(floatArrayOf(0.1f, -0.5f, 0.25f)) - -6.0206f) < 0.001f)
        assertEquals(AudioLevels.FLOOR_DB, AudioLevels.rmsDb(FloatArray(0)))
        assertEquals(-200f, AudioLevels.peakDb(FloatArray(8))) // 20·log10(1e-10)
    }
}
