package com.dardan.sleepguard.core.domain.recording

import com.dardan.sleepguard.core.domain.common.since
import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore
import java.io.IOException
import java.time.Instant
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * When and how [RecordingSession] checkpoints its night: at least every two minutes of
 * samples (so a quiet night survives a crash too) and whenever the session asks, written
 * beside detection, latest wins. One save at a time; a night offered while one is being
 * written replaces any older one still waiting, so a slow disk neither stalls the
 * samples nor queues stale nights. A failed write doesn't stop the night: the previous
 * checkpoint stays, and the next one tries again.
 *
 * Confined like the session: [scope] runs one coroutine at a time.
 */
internal class CheckpointWriter(private val store: RecordingCheckpointStore, private val scope: CoroutineScope) {
    private var pending: Night? = null
    private var writer: Job? = null
    private var lastCheckpoint: Instant? = null

    /** Whether a sample at [time] is due a checkpoint: the first one, then every two minutes. */
    fun isDue(time: Instant): Boolean = lastCheckpoint?.let { time.since(it) >= INTERVAL } ?: true

    /** Keeps [night] (its end is the checkpoint time), without waiting for the disk. */
    fun offer(night: Night) {
        lastCheckpoint = night.end
        pending = night
        if (writer?.isActive != true) writer = scope.launch { drain() }
    }

    /** Returns once every night offered so far has been written (or replaced by a newer one that was). */
    suspend fun flush() {
        while (writer?.isActive == true) writer?.join()
    }

    private suspend fun drain() {
        while (true) {
            val night = pending ?: return
            pending = null
            try {
                store.save(night)
            } catch (_: IOException) {
                // Decided here: recording goes on; the previous checkpoint stays until the next write.
            }
        }
    }

    private companion object {
        val INTERVAL = 2.minutes
    }
}
