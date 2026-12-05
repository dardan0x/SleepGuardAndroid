package com.dardan.sleepguard.core.domain.port

import com.dardan.sleepguard.core.domain.interrupter.CustomMelodies
import com.dardan.sleepguard.core.domain.interrupter.Melody
import com.dardan.sleepguard.core.domain.interrupter.MelodyTake
import kotlinx.coroutines.flow.Flow

/**
 * The recordings someone kept as their own melodies, with the ids and file names of
 * [CustomMelodies] (SleepGuard's `CustomMelodyStorage`). Implemented by `:adapter:melodies`,
 * app-private. Throws `IOException` when the files can't be read or written.
 */
public interface CustomMelodyStore {
    /** The recordings, oldest first. */
    public fun observe(): Flow<List<Melody>>

    /** Keeps [take] (moved) as a new recording named [name]: an id never used before. */
    public suspend fun keep(take: MelodyTake, name: String): Melody

    /** Removes a recording and its file; nothing for a built-in or one already gone. */
    public suspend fun delete(melody: Melody)
}
