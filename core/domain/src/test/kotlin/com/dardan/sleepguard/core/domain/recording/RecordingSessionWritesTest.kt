package com.dardan.sleepguard.core.domain.recording

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.RecordingGap
import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore
import com.dardan.sleepguard.core.testing.FakeAudioCapture
import com.dardan.sleepguard.core.testing.FakeRecordingCheckpointStore
import com.dardan.sleepguard.core.testing.Sample
import java.io.IOException
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.async
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield

/**
 * Checkpoints, buffer rates and interruptions, ported from the iOS app's
 * `RecordingSessionTests`.
 */
class RecordingSessionWritesTest {
    private fun millisSinceStart(night: Night) = java.time.Duration.between(Sample.start, night.end).toMillis()

    // Checkpoints

    @Test
    fun `a saved event is checkpointed at once`() = runTest {
        val checkpoints = FakeRecordingCheckpointStore()
        val harness = SessionHarness(this, checkpoints = checkpoints).also { it.session.start() }
        harness.snore(3.0, db = -35f, confidence = 0.6f)
        harness.silence(11.0)
        harness.session.flushWrites()
        val night = checkNotNull(checkpoints.night)
        assertEquals(1, night.events.size)
        assertEquals(Sample.start, night.start)
    }

    /** A quiet night is kept too: the first sample, then every two minutes. */
    @Test
    fun `a quiet night is checkpointed every two minutes`() = runTest {
        val checkpoints = FakeRecordingCheckpointStore()
        val session =
            RecordingSession(
                FakeAudioCapture(),
                backgroundScope,
                StandardTestDispatcher(testScheduler),
                Sample.start,
                checkpoints = checkpoints
            )
        session.start()
        for (tick in 0..12_500) session.receive(CaptureEvent.Sample(reading(20L * tick, db = -60f))) // 50 Hz, 250 s
        session.flushWrites()
        // The grid starts one window after the first reading.
        assertEquals(listOf(50L, 120_050L, 240_050L), checkpoints.saved.map(::millisSinceStart))
    }

    @Test
    fun `stop checkpoints the whole night with its reason`() = runTest {
        val checkpoints = FakeRecordingCheckpointStore()
        val harness = SessionHarness(this, checkpoints = checkpoints).also { it.session.start() }
        harness.snore(4.0, db = -35f, confidence = 0.6f)
        harness.session.stop(at(600_000), Night.EndReason.LOW_BATTERY)
        val night = checkNotNull(checkpoints.night)
        assertEquals(600.seconds, night.duration)
        assertEquals(Night.EndReason.LOW_BATTERY, night.endReason)
        assertTrue(night.events.first().clipFileName!!.endsWith(".m4a"))
    }

    // 20 Hz from any buffer rate, interruptions

    /** Capture's buffer rate depends on the device; detection must not. */
    @Test
    fun `43 and 47 Hz make the same night`() = runTest {
        suspend fun night(hertz: Int): Pair<List<Any>, Int> {
            val session =
                RecordingSession(
                    FakeAudioCapture(),
                    backgroundScope,
                    StandardTestDispatcher(testScheduler),
                    Sample.start
                )
            session.start()
            for (index in 0 until 30 * hertz) {
                val millis = index * 1000L / hertz
                val snoring = millis in 5_000 until 15_000
                val db = if (snoring) -35f else -60f
                session.receive(CaptureEvent.Sample(reading(millis, db, snore = if (snoring) 0.6f else 0f)))
            }
            val draft = session.stop(at(30_000))
            return draft.events.map { listOf(it.start, it.duration, it.averageDb, it.peakDb, it.bursts) } to
                draft.sampleCount
        }
        val slow = night(43)
        val fast = night(47)
        assertEquals(1, slow.first.size)
        assertEquals(slow.first, fast.first)
        assertTrue(abs(slow.second - 600) <= 1 && abs(fast.second - 600) <= 1) // 20 Hz for 30 s
    }

    /** A call mid-event ends the event at its last sample; the time without a microphone is a gap, not quiet sleep. */
    @Test
    fun `a call ends the event and leaves an interruption gap`() = runTest {
        val session =
            RecordingSession(FakeAudioCapture(), backgroundScope, StandardTestDispatcher(testScheduler), Sample.start)
        session.start()
        suspend fun feed(fromMillis: Long, toMillis: Long, snoring: Boolean) {
            for (millis in fromMillis until toMillis step 20) {
                session.receive(
                    CaptureEvent.Sample(reading(millis, if (snoring) -35f else -60f, snore = if (snoring) 0.6f else 0f))
                )
            }
        }
        feed(0, 2_000, snoring = false)
        feed(2_000, 20_000, snoring = true)
        session.receive(CaptureEvent.Interrupted(at(20_000)))
        session.receive(CaptureEvent.Resumed(at(80_000)))
        feed(80_000, 100_000, snoring = false)

        val draft = session.stop(at(100_000))

        assertTrue(!draft.events.single().end.isAfter(at(20_000)))
        assertEquals(
            listOf(RecordingGap(20.seconds, 60.seconds, snoringResumed = false, kind = RecordingGap.Kind.INTERRUPTION)),
            draft.recordingGaps
        )
    }

    /** Readings after the call don't replay as a burst of old samples. */
    @Test
    fun `a resume restarts the grid`() = runTest {
        val session =
            RecordingSession(FakeAudioCapture(), backgroundScope, StandardTestDispatcher(testScheduler), Sample.start)
        session.start()
        for (index in 0 until 50) session.receive(CaptureEvent.Sample(reading(20L * index, db = -60f))) // 1 s
        val before = session.currentDraft().sampleCount
        session.receive(CaptureEvent.Interrupted(at(1_000)))
        session.receive(CaptureEvent.Resumed(at(30_000)))
        for (index in 0 until 50) session.receive(CaptureEvent.Sample(reading(30_000 + 20L * index, db = -60f)))
        val after = session.currentDraft().sampleCount
        assertTrue(abs(after - before - 20) <= 1, "${after - before}")
    }

    // Writes off the sample path

    /** The disk is stuck for twenty minutes: samples keep flowing; then only the newest night is written. */
    @Test
    fun `a slow disk neither stalls samples nor queues stale nights`() = runTest {
        val store = GatedCheckpointStore()
        val session =
            RecordingSession(
                FakeAudioCapture(),
                backgroundScope,
                StandardTestDispatcher(testScheduler),
                Sample.start,
                checkpoints = store
            )
        session.start()
        for (tick in 0..60_000) session.receive(CaptureEvent.Sample(reading(20L * tick, db = -60f))) // 1200 s
        assertTrue(session.currentDraft().sampleCount > 23_900)
        assertTrue(store.saved.isEmpty())

        store.open()
        session.flushWrites()

        // The save that was stuck, then only the newest.
        assertEquals(listOf(50L, 1_080_050L), store.saved.map(::millisSinceStart))
    }

    /** Stop's final save waits behind the writer, so no checkpoint lands after the night is handed over. */
    @Test
    fun `stop drains the writer before its final save`() = runTest {
        val store = GatedCheckpointStore()
        val session =
            RecordingSession(
                FakeAudioCapture(),
                backgroundScope,
                StandardTestDispatcher(testScheduler),
                Sample.start,
                checkpoints = store
            )
        session.start()
        // 140 s: the first checkpoint is stuck, the one at two minutes waits behind it.
        for (tick in 0..7_000) session.receive(CaptureEvent.Sample(reading(20L * tick, db = -60f)))
        val stopping = async { session.stop(at(140_000), Night.EndReason.LOW_BATTERY) }
        testScheduler.runCurrent() // stop is now waiting on the stuck save
        store.open()
        stopping.await()
        val afterStop = store.saved.size

        repeat(100) { yield() }
        testScheduler.advanceUntilIdle()

        assertEquals(afterStop, store.saved.size)
        assertEquals(Night.EndReason.LOW_BATTERY, store.saved.last().endReason)
        // The stuck save, then the whole night: it replaced the one still waiting.
        assertEquals(listOf(50L, 140_000L), store.saved.map(::millisSinceStart))
    }

    @Test
    fun `a failed checkpoint doesn't stop the night`() = runTest {
        val store = object : RecordingCheckpointStore {
            val saved = mutableListOf<Night>()
            var fails = true

            override suspend fun save(night: Night) {
                if (fails) {
                    fails = false
                    throw IOException("disk full")
                }
                saved += night
            }

            override suspend fun load(): Night? = saved.lastOrNull()

            override suspend fun clear() = Unit
        }
        val harness = SessionHarness(this, checkpoints = store).also { it.session.start() }
        harness.snore(3.0, db = -35f, confidence = 0.6f)
        harness.silence(11.0)
        val draft = harness.stop()

        assertEquals(1, draft.events.size)
        assertEquals(draft.night(store.saved.last().end), store.saved.last())
    }
}
