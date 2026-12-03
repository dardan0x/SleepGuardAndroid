package com.dardan.sleepguard.core.domain.detection

import com.dardan.sleepguard.core.domain.model.RecordingGap
import com.dardan.sleepguard.core.domain.rules.adding
import com.dardan.sleepguard.core.domain.rules.markingLastSnoringResumed
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest

/**
 * Ported from SleepCore's `CaptureInterruptionTests` (the detection and gap cases; the
 * score cases are covered by the score's own tests): a call or another app interrupts
 * capture, the paused span is an interruption gap, and open events end.
 */
class CaptureInterruptionTest {
    private val t0 = Instant.ofEpochSecond(1_000_000)
    private val snoring = DetectionInput(db = -35f, snoreConfidence = 0.6f, snoreState = DetectionState.LIGHT)

    private fun machine() = DetectionStateMachine(ReplayFixture.settings)

    @Test
    fun `resume emits the interruption gap once`() {
        val machine = machine()
        assertTrue(machine.captureDidPause(t0).isEmpty())
        assertEquals(
            listOf(DetectionOutput.InterruptionGap(t0, 90.seconds)),
            machine.captureDidResume(t0.plusSeconds(90))
        )
        assertTrue(machine.captureDidResume(t0.plusSeconds(95)).isEmpty())
    }

    @Test
    fun `an open event ends when capture pauses`() {
        val machine = machine()
        for (tick in 0 until 60) machine.ingest(snoring, t0.plusMillis(50L * tick))
        assertTrue(machine.hasActiveSnoreEvent)
        val outputs = machine.captureDidPause(t0.plusSeconds(4))
        assertFalse(machine.hasActiveSnoreEvent)
        assertTrue(outputs.any { it is DetectionOutput.SnoreEventFinalized })
    }

    @Test
    fun `a night ending during an interruption keeps the gap`() {
        val machine = machine()
        machine.captureDidPause(t0)
        assertEquals(
            listOf(DetectionOutput.InterruptionGap(t0, 60.seconds)),
            machine.finalizeActiveEvents(t0.plusSeconds(60))
        )
    }

    @Test
    fun `the engine carries capture messages in order`() = runTest {
        val batches = mutableListOf<DetectionEngine.Batch>()
        val channel = DetectionEngine.channel()
        val job = launch {
            DetectionEngine(ReplayFixture.settings).run(channel) {
                batches += it
                emptyList()
            }
        }
        channel.send(DetectionEngine.Message.CaptureDidPause(t0))
        channel.send(DetectionEngine.Message.CaptureDidResume(t0.plusSeconds(30)))
        channel.close()
        job.join()
        assertEquals(listOf(listOf(DetectionOutput.InterruptionGap(t0, 30.seconds))), batches.map { it.outputs })
    }

    @Test
    fun `a snoring-resumed mark skips a later interruption`() {
        val gaps = emptyList<RecordingGap>()
            .adding(start = t0.plusSeconds(60), duration = 30.seconds, nightStart = t0)
            .adding(
                start = t0.plusSeconds(600),
                duration = 90.seconds,
                nightStart = t0,
                kind = RecordingGap.Kind.INTERRUPTION
            )
            .markingLastSnoringResumed()
        assertEquals(listOf(true, false), gaps.map { it.snoringResumed })
    }

    @Test
    fun `empty gaps and gaps before the night are left out`() {
        val gaps = emptyList<RecordingGap>()
            .adding(start = t0.plusSeconds(60), duration = 0.seconds, nightStart = t0)
            .adding(start = t0.minusSeconds(5), duration = 30.seconds, nightStart = t0)
        assertTrue(gaps.isEmpty())
    }
}
