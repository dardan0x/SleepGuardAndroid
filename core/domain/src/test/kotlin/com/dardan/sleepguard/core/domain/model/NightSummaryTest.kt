package com.dardan.sleepguard.core.domain.model

import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration

/** Ported from SleepCore's `NightStatisticsTests.snoringLevelFollowsTheShareOfTheNight`. */
class NightSummaryTest {
    private val start = Instant.parse("2026-11-09T22:00:00Z")

    private fun night(hours: Double, snoring: Duration) = NightSummary(
        id = NightId.random(),
        start = start,
        end = start.plus(hours.hours.toJavaDuration()),
        score = 80,
        snoringDuration = snoring,
        eventCount = 0
    )

    @Test
    fun `snoring level follows the share of the night`() {
        assertEquals(SnoreIntensity.QUIET, night(hours = 10.0, snoring = Duration.ZERO).snoringLevel)
        assertEquals(SnoreIntensity.QUIET, night(hours = 10.0, snoring = 1800.seconds).snoringLevel) // exactly 5 %
        assertEquals(SnoreIntensity.LIGHT, night(hours = 10.0, snoring = 1801.seconds).snoringLevel)
        assertEquals(SnoreIntensity.LIGHT, night(hours = 10.0, snoring = 5400.seconds).snoringLevel) // exactly 15 %
        assertEquals(SnoreIntensity.LOUD, night(hours = 10.0, snoring = 5401.seconds).snoringLevel)
        assertEquals(0.0, night(hours = 0.0, snoring = 60.seconds).snoringShare)
    }
}
