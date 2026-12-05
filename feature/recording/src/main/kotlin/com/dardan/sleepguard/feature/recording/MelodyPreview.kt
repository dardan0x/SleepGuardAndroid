package com.dardan.sleepguard.feature.recording

import com.dardan.sleepguard.core.domain.interrupter.Melody
import com.dardan.sleepguard.core.domain.port.MelodyPlaybackException
import com.dardan.sleepguard.core.domain.port.MelodyPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Plays a melody once to hear it (the picker's preview, the Record page's take): one at a time,
 * each on a player of its own, freed when it ends or is stopped. Runs in its owner's [scope].
 */
internal class MelodyPreview(private val newPlayer: () -> MelodyPlayer, private val scope: CoroutineScope) {
    private var playing: Job? = null

    /** Plays [melody] in place of one playing; [onEnd] when it ended, was stopped or couldn't play. */
    fun play(melody: Melody, onEnd: () -> Unit) {
        playing?.cancel()
        val player = newPlayer()
        playing = scope.launch {
            try {
                player.start(melody, loops = false)
                player.awaitEnd()
            } catch (_: MelodyPlaybackException) {
                // Not heard: the screen shows it as ended.
            } finally {
                withContext(NonCancellable) { player.release() }
                onEnd()
            }
        }
    }

    fun stop() {
        playing?.cancel()
    }
}
