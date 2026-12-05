package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.interrupter.Melody
import com.dardan.sleepguard.core.domain.port.MelodyPlaybackException
import com.dardan.sleepguard.core.domain.port.MelodyPlayer
import kotlinx.coroutines.CompletableDeferred

/** A [MelodyPlayer] a test drives: it sees what plays, and ends a melody with [finish]. */
public class FakeMelodyPlayer : MelodyPlayer {
    /** Every melody started, with whether it loops. */
    public val starts: MutableList<Pair<Melody, Boolean>> = mutableListOf()

    /** Thrown by every [start] while set. */
    public var failure: MelodyPlaybackException? = null

    public var playing: Melody? = null
        private set

    public var isReleased: Boolean = false
        private set

    private var end = CompletableDeferred(Unit)

    override suspend fun start(melody: Melody, loops: Boolean) {
        failure?.let { throw it }
        end.complete(Unit)
        end = CompletableDeferred()
        starts += melody to loops
        playing = melody
    }

    override suspend fun awaitEnd() {
        end.await()
    }

    /** The melody ran out by itself. */
    public fun finish() {
        playing = null
        end.complete(Unit)
    }

    override suspend fun stop() {
        finish()
    }

    override suspend fun release() {
        finish()
        isReleased = true
    }
}
