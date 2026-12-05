package com.dardan.sleepguard.core.domain.recording

import com.dardan.sleepguard.core.domain.recording.NightRecorder.Phase
import com.dardan.sleepguard.core.domain.recording.NightRecorder.State
import com.dardan.sleepguard.core.domain.usecase.DiscardRecordingUseCase
import java.time.Clock
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * One night, for [NightRecorder.run]: waits out the delay, records until Stop, then keeps or
 * discards the night, each step shown in [state]. [NightRecorder]'s intents arrive in [commands].
 */
internal class NightRun(
    private val state: MutableStateFlow<State>,
    private val commands: Channel<RecorderCommand>,
    private val clock: Clock,
    private val sessions: NightSessions,
    private val discardRecording: DiscardRecordingUseCase
) {
    suspend fun record(scope: CoroutineScope) {
        val start = awaitStart() ?: return state.update { State.Idle }
        state.value = State.Recording(start, Phase.STARTING)
        val session = sessions.open(scope, start)
        try {
            session.start()
        } catch (_: AudioCaptureException) {
            // Shown on the bedside clock; nothing was recorded, so there is nothing to keep.
            state.value = State.Recording(start, Phase.FAILED)
            return
        }
        state.value = State.Recording(start, Phase.LISTENING)
        val interrupter = session.interrupter
        val following = scope.launch {
            combine(session.snapshots, interrupter?.status ?: flowOf(null), ::Pair).collect { (snapshot, status) ->
                state.update { (it as? State.Recording)?.copy(snapshot = snapshot, interrupter = status) ?: it }
            }
        }
        // Start now and Cancel mean nothing once the night records.
        val stop = commands.receiveAsFlow().onEach {
            if (it == RecorderCommand.StopMelody) interrupter?.stop()
            if (it == RecorderCommand.MuteMelody) interrupter?.mute()
        }.filterIsInstance<RecorderCommand.Stop>().first()
        state.update { (it as? State.Recording)?.copy(phase = Phase.STOPPING) ?: it }
        following.cancel()
        val night = session.stop(stop.end, stop.endReason).night(stop.end, stop.endReason)
        if (stop.keep) {
            state.value = State.Finished(night)
        } else {
            discardRecording(night)
            state.value = State.Idle
        }
    }

    /** When the night starts; `null` if the delay was cancelled. */
    private suspend fun awaitStart(): Instant? {
        val waiting = state.value as? State.Waiting ?: return clock.instant()
        val wait = Duration.between(clock.instant(), waiting.target).toMillis().coerceAtLeast(0)
        val command = withTimeoutOrNull(wait) {
            commands.receiveAsFlow().first { it == RecorderCommand.StartNow || it == RecorderCommand.Cancel }
        }
        return if (command == RecorderCommand.Cancel) null else clock.instant()
    }
}
