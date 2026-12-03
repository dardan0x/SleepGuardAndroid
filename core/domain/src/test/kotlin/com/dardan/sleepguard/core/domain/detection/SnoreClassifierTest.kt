package com.dardan.sleepguard.core.domain.detection

import com.dardan.sleepguard.core.domain.detection.DetectionState.EPIC
import com.dardan.sleepguard.core.domain.detection.DetectionState.LIGHT
import com.dardan.sleepguard.core.domain.detection.DetectionState.LOUD
import com.dardan.sleepguard.core.domain.detection.DetectionState.NONE
import com.dardan.sleepguard.core.domain.detection.DetectionState.QUIET
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 * Ported from SleepCore's `SnoreClassifierTests`. Medium: quiet −50, light −40,
 * loud −20, epic −10 dBFS; gates 0.35 / 0.55 / 0.45.
 */
class SnoreClassifierTest {
    private val medium = SnoreClassifier.preset(DetectionSensitivity.MEDIUM)

    @Test
    fun `routing between the sound classifier, spectral and nothing`() {
        assertEquals(NONE, medium.classify(db = -5f))
        assertEquals(NONE, medium.classify(db = -5f, spectralScore = 1f, snoreConfidence = 0.2f))
        assertEquals(EPIC, medium.classify(db = -5f, spectralScore = 1f))
    }

    @Test
    fun `sound classifier tiers`() {
        val cases = listOf(
            Triple(-5f, 0.34f, NONE), Triple(-55f, 0.35f, NONE), Triple(-10f, 0.55f, EPIC),
            Triple(-10f, 0.54f, LOUD), Triple(-20f, 0.35f, LOUD), Triple(-40f, 0.35f, LIGHT),
            Triple(-50f, 0.35f, QUIET), Triple(-60f, 0.45f, QUIET), Triple(-60f, 0.44f, NONE)
        )
        for ((db, confidence, expected) in cases) {
            assertEquals(expected, medium.classifyWithSoundAnalysis(db, confidence), "$db dB, $confidence")
        }
    }

    @Test
    fun `spectral tiers`() {
        val cases = listOf(
            Triple(-5f, 0.59f, NONE), Triple(-56f, 1f, NONE), Triple(-10f, 1f, EPIC), Triple(-20f, 1f, LOUD),
            Triple(-40f, 1f, LIGHT), Triple(-50f, 1f, QUIET), Triple(-51f, 1f, NONE), Triple(-9f, 0.6f, LOUD),
            Triple(-17.9f, 0.6f, LOUD), Triple(-18.1f, 0.6f, LIGHT), Triple(-45.9f, 0.6f, QUIET),
            Triple(-46.1f, 0.6f, NONE)
        )
        for ((db, score, expected) in cases) {
            assertEquals(expected, medium.classifyWithSpectral(db, score), "$db dB, $score")
        }
    }

    @Test
    fun `threshold boundaries are inclusive`() {
        val cases = listOf(
            -10f to EPIC,
            -10.1f to LOUD,
            -20f to LOUD,
            -20.1f to LIGHT,
            -40f to LIGHT,
            -50f to QUIET,
            -50.1f to NONE
        )
        for ((db, expected) in cases) assertEquals(expected, medium.classifyWithThresholds(db), "$db dB")
    }

    @Test
    fun `custom thresholds apply to that value only`() {
        val strict = medium.copy(lightThreshold = -30f, confidenceGate = 0.6f)
        assertEquals(QUIET, strict.classifyWithSoundAnalysis(-35f, 0.7f))
        assertEquals(NONE, strict.classifyWithSoundAnalysis(-35f, 0.5f))
        assertEquals(LIGHT, medium.classifyWithSoundAnalysis(-35f, 0.5f))
    }

    private fun values(c: SnoreClassifier) = listOf(
        c.quietThreshold,
        c.lightThreshold,
        c.loudThreshold,
        c.epicThreshold,
        c.confidenceGate,
        c.highConfidenceGate,
        c.quietFallbackGate
    )

    @Test
    fun `preset values`() {
        assertEquals(
            listOf(-45f, -35f, -15f, -5f, 0.45f, 0.65f, 0.55f),
            values(SnoreClassifier.preset(DetectionSensitivity.LOW))
        )
        assertEquals(
            listOf(-50f, -40f, -20f, -10f, 0.35f, 0.55f, 0.45f),
            values(SnoreClassifier.preset(DetectionSensitivity.MEDIUM))
        )
        assertEquals(
            listOf(-55f, -45f, -25f, -15f, 0.25f, 0.45f, 0.35f),
            values(SnoreClassifier.preset(DetectionSensitivity.HIGH))
        )
    }

    @Test
    fun `higher sensitivity lowers every threshold and gate`() {
        val (low, mid, high) = DetectionSensitivity.entries.map { values(SnoreClassifier.preset(it)) }
        for (i in low.indices) {
            assertTrue(low[i] > mid[i])
            assertTrue(mid[i] > high[i])
        }
    }

    @Test
    fun `the same sound is classified per sensitivity`() {
        assertEquals(NONE, SnoreClassifier.preset(DetectionSensitivity.LOW).classify(-42f, snoreConfidence = 0.3f))
        assertEquals(NONE, SnoreClassifier.preset(DetectionSensitivity.MEDIUM).classify(-42f, snoreConfidence = 0.3f))
        assertEquals(LIGHT, SnoreClassifier.preset(DetectionSensitivity.HIGH).classify(-42f, snoreConfidence = 0.3f))
    }

    @Test
    fun `minimum event duration per sensitivity`() {
        assertEquals(
            listOf(2.seconds, 1.seconds, 500.milliseconds),
            DetectionSensitivity.entries.map {
                it.minEventDuration
            }
        )
    }

    @Test
    fun `speech verdicts`() {
        val cases = listOf(
            Triple(-40f, 0.5f, SpeechClassifier.Verdict.SPEECH),
            Triple(-55f, 0.9f, SpeechClassifier.Verdict.SPEECH),
            Triple(-40f, 0.49f, SpeechClassifier.Verdict.LOW_CONFIDENCE),
            Triple(-55.1f, 0.9f, SpeechClassifier.Verdict.TOO_QUIET)
        )
        for ((db, confidence, expected) in cases) {
            assertEquals(expected, SpeechClassifier().verdict(db, confidence))
            assertEquals(expected == SpeechClassifier.Verdict.SPEECH, SpeechClassifier().classify(db, confidence))
        }
    }
}
