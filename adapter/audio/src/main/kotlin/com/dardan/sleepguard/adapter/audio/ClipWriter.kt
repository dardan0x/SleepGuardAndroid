package com.dardan.sleepguard.adapter.audio

import com.dardan.sleepguard.core.domain.model.NightEventId
import java.io.File

/**
 * The open event clip, written from the capture thread while the session starts,
 * closes and discards clips from its own: every call holds the same lock, briefly.
 * Clips go into [directory], the folder the clip store serves and deletes from.
 */
internal class ClipWriter(private val directory: File) {
    private var open: WavFile? = null

    @Synchronized
    fun start(id: NightEventId) {
        discard()
        directory.mkdirs()
        open = WavFile.create(File(directory, rawName(id)))
    }

    @Synchronized
    fun write(pcm: ShortArray, count: Int) {
        open?.write(pcm, count)
    }

    /** Keeps the open clip: its file name, or `null` when none was open. */
    @Synchronized
    fun close(): String? {
        val clip = open ?: return null
        clip.close()
        open = null
        return clip.file.name
    }

    @Synchronized
    fun discard() {
        val clip = open ?: return
        clip.close()
        clip.file.delete()
        open = null
    }

    companion object {
        /** `<event id>.wav` while raw; compression makes it `<event id>.m4a`. */
        fun rawName(id: NightEventId): String = "${id.value}.wav"

        fun compressedName(rawName: String): String = rawName.removeSuffix(".wav") + ".m4a"
    }
}
