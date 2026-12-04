package com.dardan.sleepguard.core.domain.port

import kotlin.time.Duration

/**
 * Plays one event clip at a time. Implemented by `:adapter:audio` over Media3; a
 * state owner decides what plays ([com.dardan.sleepguard.core.domain.playback.ClipPlaylist]).
 * Main thread only: it drives what the user hears from a screen. One per player sheet.
 */
public interface ClipPlayer {
    /** Opens the clip named [fileName]. Its length. Throws [ClipPlaybackException] when it can't be read. */
    public suspend fun load(fileName: String): Duration

    /**
     * Plays the loaded clip from [offset] for [length]. [onFinish] runs once that has
     * been heard to the end, never after [pause] or [release].
     */
    public fun play(offset: Duration, length: Duration, onFinish: () -> Unit)

    /** Stops where it is; [position] keeps that place. */
    public fun pause()

    /** Time into the loaded clip. */
    public val position: Duration

    /** The band-pass and the peak boost (`PlaybackEnhancement`, `PlaybackGain`) on or off. */
    public var isEnhanced: Boolean

    /** Called when the system takes playback away (a call, another app, headphones unplugged). */
    public var onInterruption: (() -> Unit)?

    /** Frees the player. The instance is not used again. */
    public fun release()
}

public class ClipPlaybackException(message: String, cause: Throwable? = null) : Exception(message, cause)
