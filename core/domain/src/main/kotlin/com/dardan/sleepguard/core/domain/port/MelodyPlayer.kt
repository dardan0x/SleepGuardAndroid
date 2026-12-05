package com.dardan.sleepguard.core.domain.port

import com.dardan.sleepguard.core.domain.interrupter.Melody

/**
 * Plays Snore Interrupter melodies, one at a time: at night, and as the picker's preview.
 * Implemented by `:adapter:melodies` (brands with the interrupter) over Media3. Every function
 * is main-safe. One per night or per picker; its owner releases it.
 */
public interface MelodyPlayer {
    /**
     * Plays [melody] from its start, repeating when [loops], in place of one already playing.
     * Returns once it plays. Throws [MelodyPlaybackException] when it can't (a missing file).
     */
    public suspend fun start(melody: Melody, loops: Boolean)

    /**
     * Suspends while a melody plays: returns when it ended by itself (its file ran out, or the
     * system took the audio away) or was stopped, at once when none plays. Cancellable.
     */
    public suspend fun awaitEnd()

    public suspend fun stop()

    /** Stops and frees the player. The instance is not used again. */
    public suspend fun release()
}

public class MelodyPlaybackException(message: String, cause: Throwable? = null) : Exception(message, cause)
