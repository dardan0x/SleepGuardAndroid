package com.dardan.sleepguard.feature.statistics

import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import java.time.Instant
import java.time.ZoneOffset
import kotlin.time.Duration.Companion.minutes

/** Fixed values for the screen tests: UTC, Thursday 2026-12-03 08:00. */
internal object ScreenSamples {
    val zone: ZoneOffset = ZoneOffset.UTC
    val now: Instant = Instant.parse("2026-12-03T08:00:00Z")

    /** Started at 23:10 UTC [daysAgo] days before today's date, 7 h 35 min long. */
    fun night(daysAgo: Long, score: Int = 84, loudest: SnoreIntensity? = SnoreIntensity.LOUD): NightSummary {
        val start = Instant.parse("2026-12-03T23:10:00Z").minusSeconds(daysAgo * 86_400)
        return NightSummary(
            id = NightId("n$daysAgo"),
            start = start,
            end = start.plusSeconds(455 * 60L),
            score = score,
            snoringDuration = 22.minutes,
            eventCount = 5,
            loudestIntensity = loudest
        )
    }
}
