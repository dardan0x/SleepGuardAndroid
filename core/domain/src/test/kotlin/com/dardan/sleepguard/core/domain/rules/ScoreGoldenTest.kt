package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.RecordingGap
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.testing.Sample
import java.lang.reflect.Modifier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * Ported from SleepCore's `ScoreGoldenTests`, with the same pins: both platforms
 * score this night 81 and name the default config's cache version identically.
 *
 * If `known night score` fails, the formula's output changed: bump
 * [SleepScore.FORMULA_VERSION] and both pins, here and in SleepCore. If only the
 * cache version fails, the default config changed.
 */
class ScoreGoldenTest {
    /** Snoring, a loud event, a melody gap where snoring resumed and a 30-min interruption. */
    private val night = Sample.night(
        events = listOf(
            Sample.event(at = 600.seconds, duration = 48.minutes),
            Sample.event(at = 7200.seconds, duration = 120.seconds, intensity = SnoreIntensity.LOUD)
        ),
        gaps = listOf(
            RecordingGap(3600.seconds, 60.seconds, snoringResumed = true, kind = RecordingGap.Kind.MELODY),
            RecordingGap(
                (4 * 3600).seconds,
                1800.seconds,
                snoringResumed = false,
                kind = RecordingGap.Kind.INTERRUPTION
            )
        )
    )

    @Test
    fun `known night score`() {
        assertEquals(2, SleepScore.FORMULA_VERSION)
        assertEquals(81, night.score())
    }

    @Test
    fun `default cache version`() {
        assertEquals("2-2cd7ee4b3152b44", SleepScore.cacheVersion(SleepScoreConfig.Default))
    }

    /** Android-only guard: the fingerprint hashes every field, so a new field can't be left out of it. */
    @Test
    fun `the fingerprint covers every config field`() {
        val declared = SleepScoreConfig::class.java.declaredFields
            .filterNot { Modifier.isStatic(it.modifiers) }
            .map { it.name }
            .toSet()
        assertEquals(declared, SleepScoreConfig.Default.fields().keys)
    }
}
