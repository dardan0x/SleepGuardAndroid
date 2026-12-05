package com.dardan.sleepguard.core.domain.port

import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.recording.AudioCaptureException
import com.dardan.sleepguard.core.domain.recording.CaptureEvent
import kotlinx.coroutines.flow.Flow

/**
 * Listens to the microphone through the night and writes the clip of each event.
 * Implemented by `:adapter:audio`; [com.dardan.sleepguard.core.domain.recording.RecordingSession]
 * turns its samples into detection messages.
 *
 * Every function is main-safe: the implementation moves its own blocking work off
 * the caller's thread.
 */
public interface AudioCapture {
    /**
     * Starts listening: one [CaptureEvent.Sample] per buffer, in order, at whatever
     * rate capture delivers (the session decimates to 20 Hz), until [stop] completes
     * the flow. The system taking the microphone (a call) sends
     * [CaptureEvent.Interrupted], then [CaptureEvent.Resumed] when it is back. The
     * flow is hot and collected once. Throws [AudioCaptureException] when listening
     * can't start (no permission, no microphone).
     */
    public suspend fun start(): Flow<CaptureEvent>

    /**
     * Writes the microphone into the clip for event [id] until [closeClip] or
     * [discardClip]. A clip still open is discarded first. Throws
     * [AudioCaptureException] when not listening.
     */
    public suspend fun startClip(id: NightEventId)

    /** Stops writing the open clip and keeps it: its file name (raw audio), or `null` when none was open. */
    public suspend fun closeClip(): String?

    /**
     * Compresses a closed clip: the compressed file's name, or [name] itself when
     * compression failed (the raw clip still plays). Takes a moment: run it beside
     * detection, never in its way.
     */
    public suspend fun compressClip(name: String): String

    /** Closes the open clip and deletes it. */
    public suspend fun discardClip()

    /**
     * Stops hearing the microphone without stopping capture: no samples and nothing written
     * to the open clip until [resume]. The Snore Interrupter's melody plays meanwhile, so the
     * app doesn't hear itself.
     */
    public suspend fun pause()

    /** Hears the microphone again after [pause], with nothing left over from before it. */
    public suspend fun resume()

    /**
     * Stops listening and completes the flow [start] returned. A clip still open
     * stays open for [closeClip] or [discardClip]: the night's last event is
     * finalized after the microphone stops.
     */
    public suspend fun stop()
}
