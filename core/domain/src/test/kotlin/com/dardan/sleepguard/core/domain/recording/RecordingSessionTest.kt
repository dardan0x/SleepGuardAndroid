package com.dardan.sleepguard.core.domain.recording

import com.dardan.sleepguard.core.domain.detection.DetectionSensitivity
import com.dardan.sleepguard.core.domain.detection.DetectionState
import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.testing.FakeAudioCapture
import com.dardan.sleepguard.core.testing.FakeAudioCapture.Call
import com.dardan.sleepguard.core.testing.Sample
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

/**
 * The night a [RecordingSession] builds from scripted 50 ms samples, ported from the
 * iOS app's `RecordingSessionTests` with the same samples and expected lines.
 */
class RecordingSessionTest {
    private suspend fun TestScope.harness(
        sensitivity: DetectionSensitivity = DetectionSensitivity.MEDIUM,
        sleepTalking: Boolean = false
    ) = SessionHarness(this, sensitivity, sleepTalking).also { it.session.start() }

    // Snore events

    @Test
    fun `sustained snoring becomes one event`() = runTest {
        val harness = harness()
        harness.silence(1.0)
        harness.snore(3.0, db = -35f, confidence = 0.6f)
        harness.silence(11.0)
        assertEquals(
            listOf("snoring light t=1.05 d=2.95 avg=-35.0 peak=-35.0 conf=0.60 bursts=[0.00-3.00]"),
            harness.summary()
        )
    }

    @Test
    fun `two snoring samples are ignored`() = runTest {
        val harness = harness()
        harness.snore(0.1, db = -35f, confidence = 0.6f)
        harness.silence(11.0)
        assertEquals(emptyList(), harness.summary())
    }

    @Test
    fun `the minimum duration depends on the sensitivity`() = runTest {
        for ((sensitivity, kept) in listOf(DetectionSensitivity.MEDIUM to false, DetectionSensitivity.HIGH to true)) {
            val harness = harness(sensitivity)
            harness.snore(0.8, db = -35f, confidence = 0.6f)
            harness.silence(11.0)
            assertEquals(if (kept) 1 else 0, harness.summary().size, "$sensitivity")
        }
    }

    @Test
    fun `short events need high confidence`() = runTest {
        for ((confidence, kept) in listOf(0.4f to false, 0.6f to true)) {
            val harness = harness()
            harness.snore(2.0, db = -35f, confidence = confidence)
            harness.silence(11.0)
            assertEquals(if (kept) 1 else 0, harness.summary().size, "$confidence")
        }
    }

    @Test
    fun `a brief pause splits bursts but not the event`() = runTest {
        val harness = harness()
        harness.snore(2.0, db = -35f, confidence = 0.6f)
        harness.silence(2.0)
        harness.snore(2.0, db = -35f, confidence = 0.6f)
        harness.silence(11.0)
        assertEquals(
            listOf("snoring light t=0.05 d=5.95 avg=-35.0 peak=-35.0 conf=0.60 bursts=[0.00-2.00, 4.10-6.00]"),
            harness.summary()
        )
    }

    @Test
    fun `intensity keeps the loudest tier`() = runTest {
        val harness = harness()
        harness.snore(1.5, db = -35f, confidence = 0.6f)
        harness.snore(1.5, db = -15f, confidence = 0.6f)
        harness.silence(11.0)
        assertEquals(
            listOf("snoring loud t=0.05 d=2.95 avg=-24.7 peak=-15.0 conf=0.60 bursts=[0.00-3.00]"),
            harness.summary()
        )
    }

    @Test
    fun `stop finalizes the open event`() = runTest {
        val harness = harness()
        harness.snore(4.0, db = -35f, confidence = 0.6f)
        harness.stop()
        assertEquals(
            listOf("snoring light t=0.05 d=3.95 avg=-35.0 peak=-35.0 conf=0.60 bursts=[0.00-3.95]"),
            harness.summary()
        )
    }

    // Sleep talking

    @Test
    fun `speech becomes a sleep-talking event`() = runTest {
        val harness = harness(sleepTalking = true)
        harness.speech(2.0, db = -40f, confidence = 0.8f)
        harness.silence(11.0)
        assertEquals(
            listOf("sleepTalking quiet t=0.05 d=1.95 avg=-40.0 peak=-40.0 conf=0.00 bursts=[]"),
            harness.summary()
        )
    }

    @Test
    fun `snoring ends the speech event immediately`() = runTest {
        val harness = harness(sleepTalking = true)
        harness.speech(2.0, db = -40f, confidence = 0.8f)
        harness.snore(2.0, db = -35f, confidence = 0.6f)
        harness.silence(11.0)
        assertEquals(
            listOf(
                "sleepTalking quiet t=0.05 d=2.00 avg=-40.0 peak=-40.0 conf=0.00 bursts=[]",
                "snoring light t=2.05 d=1.95 avg=-35.0 peak=-35.0 conf=0.60 bursts=[0.00-2.00]"
            ),
            harness.summary()
        )
    }

    @Test
    fun `speech is ignored when sleep talking is off`() = runTest {
        val harness = harness(sleepTalking = false)
        harness.speech(2.0, db = -40f, confidence = 0.8f)
        harness.silence(11.0)
        assertEquals(emptyList(), harness.summary())
    }

    // Clips

    @Test
    fun `a kept event gets its compressed clip`() = runTest {
        val harness = harness()
        harness.snore(3.0, db = -35f, confidence = 0.6f)
        harness.silence(11.0)
        val event = harness.stop().events.single()
        assertEquals("${event.id.value}.m4a", event.clipFileName)
        assertEquals(
            listOf(
                Call.Start,
                Call.StartClip(event.id),
                Call.CloseClip,
                Call.CompressClip("${event.id.value}.wav"),
                Call.Stop
            ),
            harness.capture.calls
        )
    }

    @Test
    fun `a failed compression keeps the raw clip`() = runTest {
        val harness = harness()
        harness.capture.compresses = false
        harness.snore(3.0, db = -35f, confidence = 0.6f)
        val event = harness.stop().events.single()
        assertEquals("${event.id.value}.wav", event.clipFileName)
    }

    @Test
    fun `a discarded event loses its clip`() = runTest {
        val harness = harness()
        harness.snore(0.8, db = -35f, confidence = 0.6f)
        harness.silence(11.0)
        harness.stop()
        assertTrue(Call.DiscardClip in harness.capture.calls)
        assertFalse(Call.CloseClip in harness.capture.calls)
    }

    // The night and the screen

    @Test
    fun `the draft keeps the levels and becomes the night`() = runTest {
        val harness = harness()
        harness.silence(1.0) // -60
        harness.snore(1.0, db = -40f, confidence = 0f)
        val draft = harness.stop()
        assertEquals(40, draft.sampleCount)
        assertEquals(-50.0, draft.averageDb)
        assertEquals(-40.0, draft.peakDb)
        val night = draft.night(Sample.at(2.seconds))
        assertEquals(draft.id, night.id)
        assertEquals(Sample.start, night.start)
        assertEquals(2.seconds, night.duration)
        assertEquals(-40.0, night.peakDb)
        assertEquals(Night.EndReason.STOPPED, night.endReason)
    }

    @Test
    fun `samples from the capture flow reach the night before it ends`() = runTest {
        val capture = FakeAudioCapture()
        val session = RecordingSession(capture, backgroundScope, StandardTestDispatcher(testScheduler), Sample.start)
        session.start()
        for (tick in 1..80) capture.send(reading(50L * tick, db = -35f, snore = 0.6f))
        val draft = session.stop(at(4_000))
        assertTrue(draft.sampleCount in 78..79, "${draft.sampleCount}") // 20 Hz; the first reading anchors the grid
        assertEquals(1, draft.events.size)
    }

    @OptIn(ExperimentalCoroutinesApi::class) // UnconfinedTestDispatcher: the collector sees every snapshot
    @Test
    fun `snapshots come at most five times a second`() = runTest {
        val session =
            RecordingSession(FakeAudioCapture(), backgroundScope, StandardTestDispatcher(testScheduler), Sample.start)
        session.start()
        val seen = mutableListOf<LiveSnapshot>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            session.snapshots.filterNotNull().toList(seen)
        }
        for (tick in 1..20) session.ingest(reading(50L * tick, db = -35f, snore = 0.6f)) // 1 s
        session.stop(at(1_000))
        assertTrue(seen.isNotEmpty() && seen.size <= 5, "${seen.size}")
        assertEquals(DetectionState.LIGHT, seen.last().snoreState)
        assertTrue(seen.zipWithNext().all { (a, b) -> java.time.Duration.between(a.time, b.time).toMillis() >= 200 })
    }
}
