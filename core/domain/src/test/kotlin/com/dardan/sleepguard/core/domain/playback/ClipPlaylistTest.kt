package com.dardan.sleepguard.core.domain.playback

import com.dardan.sleepguard.core.domain.model.NightEvent
import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import java.time.Instant
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import org.junit.Test

/** SleepCore's `ClipPlaylistTests`, ported (the boost test included). */
class ClipPlaylistTest {
    /** Three clips: 10 s, 20 s, 30 s (60 s in all). */
    private fun playlist() = ClipPlaylist(
        listOf(10, 20, 30).map { ClipPlaylist.Clip(NightEventId.random(), "$it.m4a", it.seconds) }
    )

    @Test
    fun `the timeline joins the clips`() {
        val list = playlist()
        assertEquals(60.seconds, list.totalDuration)
        assertEquals(0.seconds, list.currentTime)
        assertEquals(0.0, list.progress)
        list.select(2)
        list.offset = 15.seconds
        assertEquals(30.seconds, list.currentClipStart)
        assertEquals(45.seconds, list.currentTime)
        assertEquals(0.75, list.progress)
    }

    @Test
    fun `seeking finds the clip and the offset`() {
        val list = playlist()
        list.seekToProgress(0.5) // 30 s: the end of clip 1, which reaches it first
        assertEquals(1, list.index)
        assertEquals(20.seconds, list.offset)
        list.seekToProgress(0.6) // 36 s: 6 s into clip 2
        assertEquals(2, list.index)
        assertTrue(abs(list.offset.inWholeMilliseconds - 6000) <= 1)
        list.seekToProgress(0.0)
        assertEquals(0, list.index)
        assertEquals(0.seconds, list.offset)
    }

    @Test
    fun `seeking past the end stops at the last clip's end`() {
        val list = playlist()
        list.seekToProgress(1.5)
        assertEquals(2, list.index)
        assertEquals(30.seconds, list.offset)
    }

    @Test
    fun `seeking within the clip is clamped`() {
        val list = playlist()
        list.select(1)
        list.seekInClip(0.25)
        assertEquals(5.seconds, list.offset)
        list.seekInClip(2.0)
        assertEquals(20.seconds, list.offset)
        list.seekInClip(-1.0)
        assertEquals(0.seconds, list.offset)
    }

    @Test
    fun `selecting out of range changes nothing`() {
        val list = playlist()
        list.select(1)
        list.offset = 4.seconds
        assertFalse(list.select(-1))
        assertFalse(list.select(3))
        assertEquals(1, list.index)
        assertEquals(4.seconds, list.offset)
        assertTrue(list.select(2))
        assertEquals(0.seconds, list.offset)
    }

    @Test
    fun `a finished clip plays the next, then stops at the start`() {
        val list = playlist()
        list.offset = 10.seconds
        assertEquals(ClipPlaylist.AfterClip.PLAY_NEXT, list.clipFinished())
        assertEquals(1, list.index)
        assertEquals(0.seconds, list.offset)
        assertEquals(ClipPlaylist.AfterClip.PLAY_NEXT, list.clipFinished())
        assertEquals(ClipPlaylist.AfterClip.STOP_AT_START, list.clipFinished())
        assertEquals(0, list.index)
        assertEquals(0.seconds, list.offset)
    }

    @Test
    fun `an empty playlist is inert`() {
        val list = ClipPlaylist(emptyList())
        list.seekToProgress(0.5)
        list.seekInClip(0.5)
        assertNull(list.current)
        assertEquals(0.0, list.progress)
        assertEquals(ClipPlaylist.AfterClip.STOP_AT_START, list.clipFinished())
    }

    @Test
    fun `clips come from events`() {
        val event = NightEvent(
            start = Instant.EPOCH,
            duration = 42.seconds,
            category = SoundCategory.SNORING,
            intensity = SnoreIntensity.LOUD,
            clipFileName = "a.m4a"
        )
        assertEquals(listOf(ClipPlaylist.Clip(event.id, "a.m4a", 42.seconds)), ClipPlaylist.of(listOf(event)).clips)
    }

    @Test
    fun `the boost brings the peak to minus three decibels`() {
        assertEquals(0f, PlaybackGain.boostDb(0f))
        assertEquals(0f, PlaybackGain.boostDb(0.9f)) // never quieter
        assertTrue(abs(PlaybackGain.boostDb(0.354f) - 6.02f) < 0.01f) // half the target: +6 dB
        assertEquals(24f, PlaybackGain.boostDb(0.0001f)) // capped
    }
}
