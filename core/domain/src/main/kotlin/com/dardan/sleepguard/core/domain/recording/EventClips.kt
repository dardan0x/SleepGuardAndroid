package com.dardan.sleepguard.core.domain.recording

import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.port.AudioCapture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch

/**
 * The clip of each snore event, through [AudioCapture]: started at the event's onset,
 * kept and then compressed beside detection when the event is kept, deleted when it is
 * discarded. Confined like [RecordingSession]: [scope] runs one coroutine at a time.
 */
internal class EventClips(private val capture: AudioCapture, private val scope: CoroutineScope) {
    /** The clip closed when a melody paused the microphone (F14); the event keeps it. */
    private var closedClip: String? = null
    private val compressions = mutableListOf<Job>()

    suspend fun start(id: NightEventId) {
        try {
            capture.startClip(id)
        } catch (_: AudioCaptureException) {
            // Without a clip the event is still kept.
        }
    }

    /** The kept event's raw clip; `null` when it has none. */
    suspend fun keep(): String? {
        val clip = capture.closeClip() ?: closedClip
        closedClip = null
        return clip
    }

    suspend fun discard() {
        closedClip = null
        capture.discardClip()
    }

    /** A melody paused the microphone: the clip so far belongs to the open event. */
    suspend fun closeForMelody() {
        capture.closeClip()?.let { closedClip = it }
    }

    /** Compresses [clip] beside detection, then hands the compressed file's name to [done]. */
    fun compress(clip: String, done: (String) -> Unit) {
        compressions.removeAll { it.isCompleted }
        compressions += scope.launch { done(capture.compressClip(clip)) }
    }

    suspend fun awaitCompressions() {
        compressions.joinAll()
    }
}
