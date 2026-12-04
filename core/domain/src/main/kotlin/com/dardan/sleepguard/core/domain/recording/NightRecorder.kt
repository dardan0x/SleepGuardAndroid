package com.dardan.sleepguard.core.domain.recording

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.port.AudioCapture
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore
import com.dardan.sleepguard.core.domain.usecase.DiscardRecordingUseCase
import java.time.Clock
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * The night in the app: requested, waiting out the start delay, recording, stopped, then
 * saved or discarded. One per process; screens observe [state] and send intents, and the
 * recording service calls [run], which owns the [RecordingSession] in the service's scope.
 * (The iOS app's `LiveRecordingModel` and the recording flow's steps, in one place, because
 * on Android the night outlives every screen.) The night detects with the settings stored when
 * it starts recording.
 */
public class NightRecorder(
    private val newCapture: () -> AudioCapture,
    private val checkpoints: RecordingCheckpointStore,
    private val discardRecording: DiscardRecordingUseCase,
    private val dispatcher: CoroutineDispatcher,
    private val clock: Clock,
    private val preferences: PreferencesStore
) {
    public sealed interface State {
        public data object Idle : State

        /** The start delay: the night starts at [target], or earlier on Start now. */
        public data class Waiting(val target: Instant) : State

        public data class Recording(val start: Instant, val phase: Phase, val snapshot: LiveSnapshot? = null) : State

        /** Stopped and kept, or recovered after the app was killed: for the summary. */
        public data class Finished(val night: Night) : State
    }

    public enum class Phase { STARTING, LISTENING, FAILED, STOPPING }

    private sealed interface Command {
        data object StartNow : Command

        data object Cancel : Command

        data class Stop(val end: Instant, val endReason: Night.EndReason, val keep: Boolean) : Command
    }

    private val current = MutableStateFlow<State>(State.Idle)
    private var commands = Channel<Command>(Channel.UNLIMITED)

    public val state: StateFlow<State> = current.asStateFlow()

    /** A night is requested: it waits [delayMinutes] (0: none). The caller then has [run] called. */
    public fun begin(delayMinutes: Int) {
        check(current.value == State.Idle) { "A night is already under way" }
        commands = Channel(Channel.UNLIMITED)
        val now = clock.instant()
        current.value = if (delayMinutes > 0) {
            State.Waiting(now.plus(Duration.ofMinutes(delayMinutes.toLong())))
        } else {
            State.Recording(now, Phase.STARTING)
        }
    }

    public fun startNow() {
        commands.trySend(Command.StartNow)
    }

    /** Ends the start delay without a night. */
    public fun cancel() {
        commands.trySend(Command.Cancel)
    }

    /** Stops the night now: kept for the summary, or discarded (stopped before the minimum). */
    public fun stop(keep: Boolean, endReason: Night.EndReason = Night.EndReason.STOPPED) {
        commands.trySend(Command.Stop(clock.instant(), endReason, keep))
    }

    /**
     * The night can't record at all (the system refused the recording service): reported as a
     * microphone that didn't start. Only before [run] has opened the microphone.
     */
    public fun couldNotStart() {
        current.update {
            when (it) {
                is State.Waiting -> State.Recording(clock.instant(), Phase.FAILED)
                is State.Recording -> if (it.phase == Phase.STARTING) it.copy(phase = Phase.FAILED) else it
                else -> it
            }
        }
    }

    /** The microphone never started, and the user was told. */
    public fun acknowledgeFailure() {
        current.update { if (it is State.Recording && it.phase == Phase.FAILED) State.Idle else it }
    }

    /** A night recovered at launch, for the summary. Ignored while a night is under way. */
    public fun recovered(night: Night) {
        current.update { if (it == State.Idle) State.Finished(night) else it }
    }

    /** The summary saved or discarded the night. */
    public fun finish() {
        current.update { if (it is State.Finished) State.Idle else it }
    }

    /**
     * The night itself, in [scope] (the recording service's): waits out the delay, records
     * until [stop], then keeps or discards the night. Returns when there is nothing left to
     * record. Cancelled midway (the service went away), the night is abandoned: its
     * checkpoint is offered at the next launch.
     */
    public suspend fun run(scope: CoroutineScope) {
        if (current.value == State.Idle || current.value is State.Finished) return
        var done = false
        try {
            record(scope)
            done = true
        } finally {
            if (!done) current.value = State.Idle
        }
    }

    private suspend fun record(scope: CoroutineScope) {
        val start = awaitStart() ?: return current.update { State.Idle }
        current.value = State.Recording(start, Phase.STARTING)
        val stored = preferences.observe().first()
        val settings = RecordingSession.Settings(stored.sensitivity, stored.detectSleepTalking)
        val session = RecordingSession(newCapture(), scope, dispatcher, start, settings, checkpoints)
        try {
            session.start()
        } catch (_: AudioCaptureException) {
            // Shown on the bedside clock; nothing was recorded, so there is nothing to keep.
            current.value = State.Recording(start, Phase.FAILED)
            return
        }
        current.value = State.Recording(start, Phase.LISTENING)
        val following = scope.launch {
            session.snapshots.collect { snapshot ->
                current.update {
                    (it as? State.Recording)?.copy(snapshot = snapshot)
                        ?: it
                }
            }
        }
        // Start now and Cancel mean nothing once the night records.
        val stop = commands.receiveAsFlow().filterIsInstance<Command.Stop>().first()
        current.update { (it as? State.Recording)?.copy(phase = Phase.STOPPING) ?: it }
        following.cancel()
        val night = session.stop(stop.end, stop.endReason).night(stop.end, stop.endReason)
        if (stop.keep) {
            current.value = State.Finished(night)
        } else {
            discardRecording(night)
            current.value = State.Idle
        }
    }

    /** When the night starts; `null` if the delay was cancelled. */
    private suspend fun awaitStart(): Instant? {
        val waiting = current.value as? State.Waiting ?: return clock.instant()
        val wait = Duration.between(clock.instant(), waiting.target).toMillis().coerceAtLeast(0)
        val command = withTimeoutOrNull(wait) { commands.receiveAsFlow().first { it !is Command.Stop } }
        return if (command == Command.Cancel) null else clock.instant()
    }
}
