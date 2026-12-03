package com.dardan.sleepguard.core.domain.detection

import com.dardan.sleepguard.core.domain.model.NightEventId
import java.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel

/**
 * Runs [DetectionStateMachine] fed by one ordered channel. Ported from SleepCore's
 * `DetectionEngine` (an actor there; here one coroutine reading one channel, which
 * gives the same guarantee).
 *
 * Everything that changes detection state is a [Message] in that channel: samples,
 * melody start and stop, capture interruptions, settings and the end-of-night flush.
 * Messages are handled strictly in arrival order. Outputs go back through `perform`,
 * one [Batch] per message that produced any, awaited before the next message, so
 * side effects happen in order. Feedback `perform` returns (the melody started) is
 * applied before the next queued message.
 */
public class DetectionEngine(
    settings: DetectionStateMachine.Settings,
    makeId: () -> NightEventId = NightEventId::random
) {
    public sealed interface Message {
        /** A classified sample, timestamped when it was taken. */
        public data class Sample(val input: DetectionInput, val at: Instant) : Message
        public data class MelodyDidStart(val at: Instant) : Message
        public data class MelodyDidStop(val at: Instant) : Message

        /** Capture was interrupted (a call) / resumed. Ends open events; the span becomes a gap. */
        public data class CaptureDidPause(val at: Instant) : Message
        public data class CaptureDidResume(val at: Instant) : Message

        /** Applies from the next message on. */
        public data class Settings(val settings: DetectionStateMachine.Settings) : Message

        /** Night end: finalizes open snore and speech events. */
        public data class Finalize(val at: Instant) : Message

        /** Completes once every earlier message has been handled and its batch performed. */
        public class Barrier(public val done: CompletableDeferred<Unit>) : Message
    }

    /** The outputs of one message, in the order to perform them, and its source time. */
    public data class Batch(val outputs: List<DetectionOutput>, val time: Instant)

    private val machine = DetectionStateMachine(settings, makeId)
    private var isRunning = false

    /**
     * Handles messages until [messages] is closed. Call once per engine. The channel
     * is unbounded on purpose: a dropped melody stop or finalize corrupts the night.
     */
    public suspend fun run(messages: ReceiveChannel<Message>, perform: suspend (Batch) -> List<Message>) {
        check(!isRunning) { "DetectionEngine.run called twice" }
        isRunning = true
        for (message in messages) handle(message, perform)
    }

    private suspend fun handle(message: Message, perform: suspend (Batch) -> List<Message>) {
        val batch = apply(message)?.takeIf { it.outputs.isNotEmpty() } ?: return
        for (feedback in perform(batch)) handle(feedback, perform)
    }

    /** The message applied to the machine: its outputs, or `null` for a message that has none. */
    private fun apply(message: Message): Batch? = when (message) {
        is Message.Sample -> Batch(machine.ingest(message.input, message.at), message.at)
        is Message.MelodyDidStart -> Batch(machine.melodyDidStart(message.at), message.at)
        is Message.MelodyDidStop -> Batch(machine.melodyDidStop(message.at), message.at)
        is Message.CaptureDidPause -> Batch(machine.captureDidPause(message.at), message.at)
        is Message.CaptureDidResume -> Batch(machine.captureDidResume(message.at), message.at)
        is Message.Finalize -> Batch(machine.finalizeActiveEvents(message.at), message.at)
        is Message.Settings -> null.also { machine.settings = message.settings }
        is Message.Barrier -> null.also { message.done.complete(Unit) }
    }

    public companion object {
        /** A channel for [run]. */
        public fun channel(): Channel<Message> = Channel(Channel.UNLIMITED)
    }
}
