package com.dardan.sleepguard

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightEvent
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.random.Random
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Debug builds only: fills an empty history with sample nights, so the screens
 * have something to show before recording exists. Saved through
 * [AppGraph.commitNight], like a recorded night. The same nights every time.
 */
object SampleNights {
    private const val NIGHTS = 12
    private const val SEED = 7
    private const val BEDTIME_HOUR = 23
    private const val MIN_HOURS_IN_MINUTES = 330
    private const val EXTRA_MINUTES = 180
    private const val MAX_SNORES = 24
    private const val MAX_OTHERS = 4

    fun seed(graph: AppGraph) {
        graph.applicationScope.launch {
            if (graph.infrastructure.nights.observeSummaries().first().isNotEmpty()) return@launch
            // A night waiting to be recovered comes first: committing samples would clear its checkpoint.
            if (graph.infrastructure.checkpoints.load() != null) return@launch
            nights(ZoneId.systemDefault()).forEach { graph.commitNight(it) }
        }
    }

    private fun nights(zone: ZoneId): List<Night> {
        val random = Random(SEED)
        val lastBedtime = ZonedDateTime.now(zone).minusDays(1).with(LocalTime.of(BEDTIME_HOUR, 0))
        return (0 until NIGHTS).map { daysAgo ->
            val start = lastBedtime.minusDays(daysAgo.toLong()).toInstant()
            val length = (MIN_HOURS_IN_MINUTES + random.nextInt(EXTRA_MINUTES)).minutes
            val events = List(random.nextInt(MAX_SNORES)) { snore(random, length.inWholeSeconds, start) } +
                List(random.nextInt(MAX_OTHERS)) { other(random, length.inWholeSeconds, start) }
            Night(start = start, end = start.plus(length.toJavaDuration()), events = events)
        }
    }

    private fun snore(random: Random, nightSeconds: Long, start: java.time.Instant) = NightEvent(
        start = start.plusSeconds(random.nextLong(nightSeconds - 600)),
        duration = (10 + random.nextInt(170)).seconds,
        intensity = SnoreIntensity.entries.random(random),
        averageDb = -40.0 + random.nextInt(15),
        peakDb = -25.0 + random.nextInt(15)
    )

    private fun other(random: Random, nightSeconds: Long, start: java.time.Instant) = NightEvent(
        start = start.plusSeconds(random.nextLong(nightSeconds - 600)),
        duration = (2 + random.nextInt(20)).seconds,
        category = listOf(SoundCategory.SLEEP_TALKING, SoundCategory.COUGHING, SoundCategory.NOISE).random(random),
        intensity = SnoreIntensity.QUIET
    )
}
