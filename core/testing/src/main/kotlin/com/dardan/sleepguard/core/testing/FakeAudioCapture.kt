package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.port.AudioCapture
import com.dardan.sleepguard.core.domain.recording.AudioCaptureException
import com.dardan.sleepguard.core.domain.recording.CaptureEvent
import com.dardan.sleepguard.core.domain.recording.CaptureSample
import java.time.Instant
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * An [AudioCapture] a test drives: it sends samples and interruptions, and checks
 * which clips were started, closed, compressed and discarded, and when it paused. Samples a
 * test sends while paused still arrive, as the few in flight do from the microphone. A clip is
 * `<event id>.wav` raw and `<event id>.m4a` compressed, as the audio adapter names them.
 */
public class FakeAudioCapture : AudioCapture {
    public sealed interface Call {
        public data object Start : Call

        public data class StartClip(val id: NightEventId) : Call

        public data object CloseClip : Call

        public data class CompressClip(val name: String) : Call

        public data object DiscardClip : Call

        public data object Pause : Call

        public data object Resume : Call

        public data object Stop : Call
    }

    public val calls: MutableList<Call> = mutableListOf()

    /** Thrown by the next [start]. */
    public var startError: AudioCaptureException? = null

    /** When false, [compressClip] fails and returns the raw name. */
    public var compresses: Boolean = true
    private var events: Channel<CaptureEvent>? = null
    private var openClip: NightEventId? = null

    override suspend fun start(): Flow<CaptureEvent> {
        calls += Call.Start
        startError?.let { throw it }
        return Channel<CaptureEvent>(Channel.UNLIMITED).also { events = it }.receiveAsFlow()
    }

    /** Delivers a sample to the flow [start] returned. */
    public fun send(sample: CaptureSample) {
        events?.trySend(CaptureEvent.Sample(sample))
    }

    /** The system takes the microphone (a call) at [time]. */
    public fun interrupt(time: Instant) {
        events?.trySend(CaptureEvent.Interrupted(time))
    }

    /** The microphone is back at [time]. */
    public fun resumeAfterInterruption(time: Instant) {
        events?.trySend(CaptureEvent.Resumed(time))
    }

    override suspend fun startClip(id: NightEventId) {
        if (events == null) throw AudioCaptureException(AudioCaptureException.Reason.NOT_LISTENING)
        calls += Call.StartClip(id)
        openClip = id
    }

    override suspend fun closeClip(): String? {
        calls += Call.CloseClip
        return openClip?.let { "${it.value}.wav" }.also { openClip = null }
    }

    override suspend fun compressClip(name: String): String {
        calls += Call.CompressClip(name)
        return if (compresses) name.replace(".wav", ".m4a") else name
    }

    override suspend fun discardClip() {
        calls += Call.DiscardClip
        openClip = null
    }

    override suspend fun pause() {
        calls += Call.Pause
    }

    override suspend fun resume() {
        calls += Call.Resume
    }

    override suspend fun stop() {
        calls += Call.Stop
        events?.close()
        events = null
    }
}
