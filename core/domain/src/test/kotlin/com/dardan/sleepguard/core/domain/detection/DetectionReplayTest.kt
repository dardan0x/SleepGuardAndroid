package com.dardan.sleepguard.core.domain.detection

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Ported from SleepCore's `DetectionReplayTests`: excerpts of a real recording replayed
 * through the state machine, every decision compared with SleepCore's goldens. Matching
 * them proves the port decides what SleepCore decides.
 */
class DetectionReplayTest {
    @Test
    fun `every replay matches SleepCore's golden`() {
        for (name in ReplayFixture.names) {
            val actual = ReplayTranscript.make(name, ReplayFixture.load(name), ReplayFixture.settings)
            assertNull(ReplayTranscript.firstDifference(ReplayFixture.golden(name), actual), name)
        }
    }

    @Test
    fun `the same samples always give the same transcript`() {
        val samples = ReplayFixture.load("sparse-snores")
        assertEquals(
            ReplayTranscript.make("a", samples, ReplayFixture.settings),
            ReplayTranscript.make("a", samples, ReplayFixture.settings)
        )
    }
}
