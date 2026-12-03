package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.SnoreBurst
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.testing.Sample
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

/** Ported from SleepCore's `SnoringEpisodesTests`: same inputs, same expectations. */
class SnoringEpisodesTest {
    @Test
    fun `no snoring events means no episodes`() {
        assertTrue(SnoringEpisodes.all(emptyList()).isEmpty())
        assertTrue(
            SnoringEpisodes.all(listOf(Sample.event(at = 0.seconds, category = SoundCategory.SLEEP_TALKING))).isEmpty()
        )
    }

    @Test
    fun `events exactly five minutes apart merge`() {
        // e1 ends at 60 s; e2 starts at 360 s → gap 300 s (≤ 300 merges)
        val e1 = Sample.event(at = 0.seconds, duration = 60.seconds, intensity = SnoreIntensity.LIGHT)
        val e2 = Sample.event(at = 360.seconds, duration = 60.seconds, intensity = SnoreIntensity.EPIC)
        val episodes = SnoringEpisodes.all(listOf(e1, e2))
        assertEquals(1, episodes.size)
        assertEquals(420.seconds, episodes[0].duration)
        assertEquals(SnoreIntensity.EPIC, episodes[0].intensity)
        assertEquals(e1.id, episodes[0].id)
    }

    @Test
    fun `events more than five minutes apart split`() {
        val e1 = Sample.event(at = 0.seconds, duration = 60.seconds)
        val e2 = Sample.event(at = 361.seconds, duration = 60.seconds)
        val episodes = SnoringEpisodes.all(listOf(e1, e2))
        assertEquals(listOf(e1.id, e2.id), episodes.map { it.id })
        assertEquals(listOf(60.seconds, 60.seconds), episodes.map { it.duration })
    }

    @Test
    fun `events are ordered by time before grouping`() {
        val episodes = SnoringEpisodes.all(listOf(Sample.event(at = 3600.seconds), Sample.event(at = 0.seconds)))
        assertEquals(listOf(Sample.at(0.seconds), Sample.at(3600.seconds)), episodes.map { it.start })
    }

    @Test
    fun `event inside another does not shorten the episode`() {
        val episodes = SnoringEpisodes.all(
            listOf(
                Sample.event(at = 0.seconds, duration = 600.seconds),
                Sample.event(at = 100.seconds, duration = 60.seconds)
            )
        )
        assertEquals(1, episodes.size)
        assertEquals(600.seconds, episodes[0].duration)
    }

    @Test
    fun `sleep talking does not join snoring episodes`() {
        val snore = Sample.event(at = 0.seconds, duration = 60.seconds)
        val talking = Sample.event(at = 30.seconds, duration = 60.seconds, category = SoundCategory.SLEEP_TALKING)
        val episodes = SnoringEpisodes.all(listOf(snore, talking))
        assertEquals(1, episodes.size)
        assertEquals(listOf(snore.id), episodes[0].events.map { it.id })
    }

    @Test
    fun `episodes under three seconds are hidden`() {
        val tooShort = Sample.event(at = 0.seconds, duration = 2.9.seconds)
        val justEnough = Sample.event(at = 3600.seconds, duration = 3.seconds)
        assertEquals(2, SnoringEpisodes.all(listOf(tooShort, justEnough)).size)
        assertEquals(listOf(justEnough.id), SnoringEpisodes.displayable(listOf(tooShort, justEnough)).map { it.id })
    }

    @Test
    fun `event count is displayable episodes plus other events`() {
        val night = Sample.night(
            events = listOf(
                Sample.event(at = 0.seconds, duration = 60.seconds),
                Sample.event(at = 120.seconds, duration = 60.seconds), // merges with the first
                Sample.event(at = 3600.seconds, duration = 1.seconds), // hidden micro-episode
                Sample.event(at = 7200.seconds, duration = 30.seconds, category = SoundCategory.SLEEP_TALKING)
            )
        )
        assertEquals(2, night.eventCount)
    }

    @Test
    fun `representative event plays the whole episode in order`() {
        val first = Sample.event(at = 0.seconds, duration = 30.seconds)
        val longest = Sample.event(at = 100.seconds, duration = 120.seconds)
        val events = listOf(longest, first)
        assertEquals(longest.id, SnoringEpisodes.displayable(events).first().representativeEvent.id)
        assertEquals(listOf(first.id, longest.id), SnoringEpisodes.playbackEvents(longest, events).map { it.id })
    }

    @Test
    fun `non-representative and non-snoring events play alone`() {
        val first = Sample.event(at = 0.seconds, duration = 30.seconds)
        val longest = Sample.event(at = 100.seconds, duration = 120.seconds)
        val talking = Sample.event(at = 7200.seconds, duration = 30.seconds, category = SoundCategory.SLEEP_TALKING)
        val events = listOf(first, longest, talking)
        assertEquals(listOf(first.id), SnoringEpisodes.playbackEvents(first, events).map { it.id })
        assertEquals(listOf(talking.id), SnoringEpisodes.playbackEvents(talking, events).map { it.id })
    }

    @Test
    fun `measured duration uses bursts when present`() {
        val withBursts = Sample.event(
            at = 0.seconds,
            duration = 600.seconds,
            bursts = listOf(SnoreBurst(0.seconds, 20.seconds), SnoreBurst(100.seconds, 130.seconds))
        )
        val withoutBursts = Sample.event(at = 700.seconds, duration = 40.seconds)
        val episode = SnoringEpisodes.all(listOf(withBursts, withoutBursts)).first()
        assertEquals(640.seconds, episode.snoreDuration)
        assertEquals(90.seconds, episode.measuredDuration) // 20 + 30 + 40
    }

    @Test
    fun `peak is max and average is duration weighted`() {
        val quiet = Sample.event(at = 0.seconds, duration = 60.seconds, averageDb = -40.0, peakDb = -30.0)
        val loud = Sample.event(at = 100.seconds, duration = 180.seconds, averageDb = -20.0, peakDb = -10.0)
        val episode = SnoringEpisodes.all(listOf(quiet, loud)).first()
        assertEquals(-10.0, episode.peakDb)
        assertEquals(-25.0, episode.averageDb) // (−40 × 60 + −20 × 180) / 240
    }
}
