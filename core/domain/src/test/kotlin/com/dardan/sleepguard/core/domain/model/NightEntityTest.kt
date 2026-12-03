package com.dardan.sleepguard.core.domain.model

import com.dardan.sleepguard.core.domain.rules.SaveRules
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration

/** Ported from SleepCore's `EntityTests` (NightEntityTests.swift): same inputs, same expectations. */
class NightEntityTest {
    private val start = Instant.parse("2001-01-01T00:00:00Z")

    private fun at(seconds: Int): Instant = start.plus(seconds.seconds.toJavaDuration())

    @Test
    fun `night duration is end minus start, gaps included`() {
        val night = Night(
            start = start,
            end = at(8 * 3600),
            recordingGaps = listOf(RecordingGap(startOffset = 600.seconds, duration = 120.seconds))
        )
        assertEquals(8.hours, night.duration)
    }

    @Test
    fun `nights compare by value`() {
        val id = NightId.random()
        val a = Night(id = id, start = start, end = at(60))
        val b = a.copy()
        assertEquals(a, b)
        assertNotEquals(
            a,
            b.copy(
                sleepStages = listOf(SleepStageSegment(SleepStage.DEEP, startOffset = 0.seconds, duration = 60.seconds))
            )
        )
    }

    /** Bursts at 0–4 s and 6–9 s inside a 9 s event: 7 s measured. */
    @Test
    fun `measured duration is the burst sum`() {
        val event = NightEvent(
            start = start,
            duration = 9.seconds,
            intensity = SnoreIntensity.LOUD,
            bursts = listOf(SnoreBurst(0.seconds, 4.seconds), SnoreBurst(6.seconds, 9.seconds))
        )
        assertEquals(7.seconds, event.measuredDuration)
        assertEquals(at(9), event.end)
    }

    @Test
    fun `measured duration falls back to the span without bursts`() {
        val event = NightEvent(
            start = start,
            duration = 5.seconds,
            category = SoundCategory.SLEEP_TALKING,
            intensity = SnoreIntensity.QUIET
        )
        assertEquals(5.seconds, event.measuredDuration)
    }

    /** Events at 0 s (10 s, light) and 100 s (30 s, loud), given out of order. */
    @Test
    fun `episode sorts its events and spans them`() {
        val late = NightEvent(start = at(100), duration = 30.seconds, intensity = SnoreIntensity.LOUD)
        val early = NightEvent(start = start, duration = 10.seconds, intensity = SnoreIntensity.LIGHT)
        val episode = NightEpisode(listOf(late, early))
        assertEquals(listOf(early.id, late.id), episode.events.map { it.id })
        assertEquals(early.id, episode.id)
        assertEquals(130.seconds, episode.duration)
        assertEquals(40.seconds, episode.snoreDuration)
        assertEquals(SnoreIntensity.LOUD, episode.intensity)
        assertEquals(late.id, episode.representativeEvent.id)
    }

    /** A long event that ends after a later, shorter one sets the episode's end. */
    @Test
    fun `episode end is the latest event end`() {
        val long = NightEvent(start = start, duration = 300.seconds, intensity = SnoreIntensity.QUIET)
        val inside = NightEvent(start = at(60), duration = 10.seconds, intensity = SnoreIntensity.QUIET)
        assertEquals(300.seconds, NightEpisode(listOf(long, inside)).duration)
    }

    @Test
    fun `the shipped save rule is half an hour`() {
        assertEquals(30.minutes, SaveRules.Standard.minimumDuration)
        assertTrue(SaveRules.Standard.isLongEnough(1800.seconds))
        assertFalse(SaveRules.Standard.isLongEnough(1799.seconds))
    }

    /** Ported from SleepCore's `ValueEquatableTests`. */
    @Test
    fun `recording gaps compare every field`() {
        val gap = RecordingGap(startOffset = 120.seconds, duration = 30.seconds, snoringResumed = true)
        assertEquals(RecordingGap(startOffset = 120.seconds, duration = 30.seconds, snoringResumed = true), gap)
        assertNotEquals(RecordingGap(startOffset = 120.seconds, duration = 30.seconds, snoringResumed = false), gap)
    }

    @Test
    fun `sleep stage segments compare every field`() {
        val segment = SleepStageSegment(SleepStage.DEEP, startOffset = 0.seconds, duration = 600.seconds)
        assertEquals(SleepStageSegment(SleepStage.DEEP, startOffset = 0.seconds, duration = 600.seconds), segment)
        assertNotEquals(SleepStageSegment(SleepStage.REM, startOffset = 0.seconds, duration = 600.seconds), segment)
    }
}
