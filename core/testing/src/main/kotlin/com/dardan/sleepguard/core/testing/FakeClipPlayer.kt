package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.port.ClipPlaybackException
import com.dardan.sleepguard.core.domain.port.ClipPlayer
import kotlin.time.Duration

/**
 * Plays nothing: records what it was asked, and lets a test move the position, finish
 * the segment or interrupt. Clips are known by name with their lengths ([clips]);
 * any other name fails to load.
 */
public class FakeClipPlayer(public val clips: Map<String, Duration> = emptyMap()) : ClipPlayer {
    public data class Played(val fileName: String?, val offset: Duration, val length: Duration)

    public var loaded: String? = null
        private set
    public val played: MutableList<Played> = mutableListOf()
    public var isPlaying: Boolean = false
        private set
    public var released: Boolean = false
        private set
    private var finish: (() -> Unit)? = null

    override var position: Duration = Duration.ZERO
    override var isEnhanced: Boolean = true
    override var onInterruption: (() -> Unit)? = null

    override suspend fun load(fileName: String): Duration {
        isPlaying = false
        finish = null
        position = Duration.ZERO
        val length = clips[fileName]
        loaded = if (length != null) fileName else null
        return length ?: throw ClipPlaybackException("no clip $fileName")
    }

    override fun play(offset: Duration, length: Duration, onFinish: () -> Unit) {
        played += Played(loaded, offset, length)
        position = offset
        isPlaying = true
        finish = onFinish
    }

    override fun pause() {
        isPlaying = false
        finish = null
    }

    override fun release() {
        pause()
        released = true
    }

    /** The playing segment was heard to its end. */
    public fun finishSegment() {
        val done = finish ?: return
        val last = played.last()
        position = last.offset + last.length
        isPlaying = false
        finish = null
        done()
    }

    /** The system took playback away. */
    public fun interrupt() {
        if (!isPlaying) return
        pause()
        onInterruption?.invoke()
    }
}
