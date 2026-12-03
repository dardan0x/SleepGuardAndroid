package com.dardan.sleepguard.core.domain.detection

import com.dardan.sleepguard.core.domain.detection.ReplayTranscript.normalizingIds
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield

/**
 * Ported from SleepCore's `DetectionEngineTests`: the engine must decide exactly
 * what the bare state machine decides, however the messages are delivered.
 */
class DetectionEngineTest {
    /** How the producer hands messages to the channel. */
    private enum class Delivery {
        /** Everything queued before the engine runs. */
        BURST,

        /** One at a time, waiting for the engine after each (the app's rhythm). */
        PACED,

        /** Uneven chunks with suspensions and short delays in between. */
        JITTERED
    }

    private val t0 = Instant.ofEpochSecond(1_000_000)
    private val snoring = DetectionInput(db = -35f, snoreConfidence = 0.6f, snoreState = DetectionState.LIGHT)
    private val silence = DetectionInput(db = -60f, snoreState = DetectionState.NONE)

    private fun at(millis: Long): Instant = t0.plusMillis(millis)

    private suspend fun SendChannel<DetectionEngine.Message>.barrier() {
        val done = CompletableDeferred<Unit>()
        send(DetectionEngine.Message.Barrier(done))
        done.await()
    }

    private fun run(
        messages: List<DetectionEngine.Message>,
        sessionEnd: Instant?,
        delivery: Delivery,
        feedback: (DetectionEngine.Batch) -> List<DetectionEngine.Message> = { emptyList() }
    ): ReplayTranscript.Run {
        lateinit var result: ReplayTranscript.Run
        runTest {
            val batches = mutableListOf<DetectionEngine.Batch>()
            val channel = DetectionEngine.channel()
            val job = launch {
                DetectionEngine(ReplayFixture.settings).run(channel) { batch ->
                    batches += batch
                    feedback(batch)
                }
            }
            when (delivery) {
                Delivery.BURST -> messages.forEach { channel.send(it) }

                Delivery.PACED -> messages.forEach {
                    channel.send(it)
                    channel.barrier()
                }

                Delivery.JITTERED -> {
                    var index = 0
                    var chunk = 1
                    while (index < messages.size) {
                        messages.subList(index, minOf(index + chunk, messages.size)).forEach { channel.send(it) }
                        index += chunk
                        chunk = chunk % 37 + 1
                        if (chunk % 5 == 0) delay(1) else yield()
                    }
                }
            }
            channel.barrier()
            val sampleBatches = batches.toList()
            sessionEnd?.let { channel.send(DetectionEngine.Message.Finalize(it)) }
            channel.close()
            job.join()
            result = ReplayTranscript.Run(sampleBatches, batches.drop(sampleBatches.size))
        }
        return result
    }

    @Test
    fun `every replay through the engine matches the machine and SleepCore's golden`() {
        for (name in ReplayFixture.names) {
            val samples = ReplayFixture.load(name)
            for (delivery in Delivery.entries) {
                val run = run(ReplayTranscript.sampleMessages(samples), ReplayTranscript.endTime(samples), delivery)
                assertEquals(
                    ReplayTranscript.machineRun(samples, ReplayFixture.settings).normalizingIds(),
                    run.normalizingIds(),
                    "$name ($delivery)"
                )
                val transcript = ReplayTranscript.render(name, samples, ReplayFixture.settings, run)
                assertNull(
                    ReplayTranscript.firstDifference(ReplayFixture.golden(name), transcript),
                    "$name ($delivery)"
                )
            }
        }
    }

    /**
     * The melody starts on the first request. Its start must be applied before any
     * sample already queued behind the request, as a synchronous owner would apply it.
     */
    @Test
    fun `melody feedback is applied before queued samples`() {
        val messages = (1..20).map { DetectionEngine.Message.Sample(snoring, at(50L * it)) }
        fun isOnset(outputs: List<DetectionOutput>) = outputs.any { it is DetectionOutput.SnoreEventStarted }
        for (delivery in Delivery.entries) {
            val run = run(messages, sessionEnd = null, delivery = delivery) { batch ->
                if (isOnset(batch.outputs)) listOf(DetectionEngine.Message.MelodyDidStart(batch.time)) else emptyList()
            }
            // Synchronous reference: the same feedback rule applied inline.
            val machine = DetectionStateMachine(ReplayFixture.settings)
            val expected = mutableListOf<DetectionEngine.Batch>()
            for (message in messages) {
                val outputs = machine.ingest(message.input, message.at)
                if (outputs.isEmpty()) continue
                expected += DetectionEngine.Batch(outputs, message.at)
                if (isOnset(outputs)) expected += DetectionEngine.Batch(machine.melodyDidStart(message.at), message.at)
            }
            assertEquals(
                ReplayTranscript.Run(expected).normalizingIds(),
                ReplayTranscript.Run(run.samples).normalizingIds()
            )
            // The clip closes right after the onset batch, at the onset sample's time.
            assertEquals(
                DetectionEngine.Batch(listOf(DetectionOutput.EventClipClosed), at(150)),
                run.samples[1],
                "$delivery"
            )
        }
    }

    @Test
    fun `control messages keep their place in the stream`() {
        val messages = listOf(
            DetectionEngine.Message.MelodyDidStart(t0),
            DetectionEngine.Message.Sample(silence, at(1_000)),
            DetectionEngine.Message.MelodyDidStop(at(5_000)),
            DetectionEngine.Message.Sample(silence, at(5_050))
        )
        assertEquals(
            listOf(
                DetectionEngine.Batch(listOf(DetectionOutput.EventClipClosed), t0),
                DetectionEngine.Batch(listOf(DetectionOutput.RecordingGapOutput(t0, 5.seconds)), at(5_000))
            ),
            run(messages, sessionEnd = null, delivery = Delivery.BURST).samples
        )
    }

    @Test
    fun `a settings change applies to later messages`() {
        val messages: List<DetectionEngine.Message> =
            (1..16).map { DetectionEngine.Message.Sample(snoring, at(50L * it)) } +
                DetectionEngine.Message.Settings(ReplayFixture.settings.copy(minEventDuration = 500.milliseconds))
        val run = run(messages, sessionEnd = at(800), delivery = Delivery.BURST)
        // A 0.75 s event: dropped at the 1 s default, kept at 0.5 s.
        assertTrue(run.sessionEnd.single().outputs.any { it is DetectionOutput.SnoreEventFinalized })
    }

    @Test
    fun `a barrier completes only after every earlier batch was performed`() = runTest {
        var performed = 0
        val channel = DetectionEngine.channel()
        val job = launch {
            DetectionEngine(ReplayFixture.settings).run(channel) {
                performed += 1
                emptyList()
            }
        }
        for (tick in 1..10) channel.send(DetectionEngine.Message.Sample(snoring, at(50L * tick)))
        channel.barrier()
        // Ticks 3–10 each produce a batch (onset, then one melody request per sample).
        assertEquals(8, performed)
        channel.close()
        job.join()
    }
}
