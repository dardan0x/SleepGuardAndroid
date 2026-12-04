package com.dardan.sleepguard.core.domain.playback

import com.dardan.sleepguard.core.domain.model.NightEvent
import com.dardan.sleepguard.core.domain.model.NightEventId
import kotlin.time.Duration

/**
 * A night's event clips played one after another as a single timeline, SleepCore's
 * `ClipPlaylist`: which clip is current, where in it, seeking across or within clips,
 * and what happens when a clip ends. Pure: the player reports and acts.
 *
 * A clip's length is its event's duration; the file may be shorter, and the player
 * clamps to that. Not thread-safe: one owner (the player's ViewModel).
 */
public class ClipPlaylist(public val clips: List<Clip>) {
    public data class Clip(
        /** The event's id. */
        val id: NightEventId,
        /** `null` when the event has no clip. */
        val fileName: String?,
        val duration: Duration
    )

    /** The current clip. */
    public var index: Int = 0
        private set

    /** Time into the current clip. */
    public var offset: Duration = Duration.ZERO

    public val current: Clip? get() = clips.getOrNull(index)

    public val totalDuration: Duration get() = clips.fold(Duration.ZERO) { sum, clip -> sum + clip.duration }

    /** Where the current clip starts on the joined timeline. */
    public val currentClipStart: Duration
        get() = clips.take(index).fold(Duration.ZERO) { sum, clip -> sum + clip.duration }

    public val currentTime: Duration get() = currentClipStart + offset

    /** 0..1 across all clips; 0 when they have no length. */
    public val progress: Double
        get() = if (totalDuration > Duration.ZERO) currentTime / totalDuration else 0.0

    /**
     * Makes [index] current, from its start. `false` (nothing changes) when there is
     * no such clip: previous on the first, next on the last.
     */
    public fun select(index: Int): Boolean {
        if (index !in clips.indices) return false
        this.index = index
        offset = Duration.ZERO
        return true
    }

    /**
     * Moves to [progress] (0..1) of the joined timeline: the first clip that reaches
     * that time, at the matching offset. Past the end: the end of the last clip.
     * No clips or no length: nothing changes.
     */
    public fun seekToProgress(progress: Double) {
        if (totalDuration <= Duration.ZERO || clips.isEmpty()) return
        val target = totalDuration * progress
        var start = Duration.ZERO
        for ((index, clip) in clips.withIndex()) {
            if (start + clip.duration >= target) {
                this.index = index
                offset = (target - start).coerceIn(Duration.ZERO, clip.duration)
                return
            }
            start += clip.duration
        }
        index = clips.lastIndex
        offset = clips[index].duration
    }

    /** Moves to [progress] (0..1) of the current clip. */
    public fun seekInClip(progress: Double) {
        val clip = current ?: return
        offset = (clip.duration * progress).coerceIn(Duration.ZERO, clip.duration)
    }

    public enum class AfterClip {
        /** The next clip is current; keep playing. */
        PLAY_NEXT,

        /** That was the last clip: back to the first, stopped. */
        STOP_AT_START
    }

    public companion object {
        /** One clip per event, in the order given. */
        public fun of(events: List<NightEvent>): ClipPlaylist =
            ClipPlaylist(events.map { Clip(it.id, it.clipFileName, it.duration) })
    }

    /** The current clip played to its end. */
    public fun clipFinished(): AfterClip {
        offset = Duration.ZERO
        if (index + 1 < clips.size) {
            index += 1
            return AfterClip.PLAY_NEXT
        }
        index = 0
        return AfterClip.STOP_AT_START
    }
}
