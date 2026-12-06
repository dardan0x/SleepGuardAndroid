package com.dardan.sleepguard.core.domain.report

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.domain.model.StageStats
import com.dardan.sleepguard.core.domain.rules.SleepScoreConfig
import com.dardan.sleepguard.core.domain.rules.eventCount
import com.dardan.sleepguard.core.domain.rules.score
import com.dardan.sleepguard.core.domain.rules.sleepTalkingDuration
import com.dardan.sleepguard.core.domain.rules.sleepTalkingEvents
import com.dardan.sleepguard.core.domain.rules.snoringDuration
import com.dardan.sleepguard.core.domain.rules.stageStats
import java.time.Instant
import kotlin.time.Duration

/**
 * What a night's PDF report shows, as values (SleepCore's `NightReport`): the score and its
 * rating, the stats, the sleep stages and sleep talking when the night has them, and every
 * event in time order, split into pages by [pages].
 */
public data class NightReport(
    val start: Instant,
    val score: Int,
    val rating: Rating,
    val duration: Duration,
    /** Percent of the night spent snoring, 0…100. */
    val snoringShare: Double,
    val snoringDuration: Duration,
    val eventCount: Int,
    /** Sleep stages, when the night has them (the score then counts them too). */
    val stages: StageStats?,
    val sleepTalking: SleepTalking?,
    val rows: List<Row>
) {
    /** The score's band: 80 and up excellent, 50 to 79 fair, below poor. */
    public enum class Rating {
        EXCELLENT,
        FAIR,
        POOR;

        public companion object {
            private const val EXCELLENT_FROM = 80
            private const val FAIR_FROM = 50

            public fun of(score: Int): Rating = when {
                score >= EXCELLENT_FROM -> EXCELLENT
                score >= FAIR_FROM -> FAIR
                else -> POOR
            }
        }
    }

    /** One row of the events table. */
    public data class Row(val start: Instant, val kind: Kind, val duration: Duration, val intensity: SnoreIntensity)

    /** Coughing and anything else read as noise, as in SleepGuard's report. */
    public enum class Kind {
        SNORING,
        SLEEP_TALKING,
        NOISE;

        internal companion object {
            fun of(category: SoundCategory): Kind = when (category) {
                SoundCategory.SNORING -> SNORING
                SoundCategory.SLEEP_TALKING -> SLEEP_TALKING
                SoundCategory.NOISE, SoundCategory.COUGHING, SoundCategory.OTHER -> NOISE
            }
        }
    }

    /** [share] is percent of the night, 0…100. */
    public data class SleepTalking(val count: Int, val duration: Duration, val share: Double)

    /** The rows per page: [firstPage] fit under the summary, [perPage] on each later page. At least one page. */
    public fun pages(firstPage: Int, perPage: Int): List<List<Row>> {
        require(firstPage >= 0 && perPage > 0) { "A page holds no rows" }
        return listOf(rows.take(firstPage)) + rows.drop(firstPage).chunked(perPage)
    }

    public companion object {
        private const val PERCENT = 100.0

        public fun of(night: Night, config: SleepScoreConfig = SleepScoreConfig.Default): NightReport {
            val score = night.score(config)
            fun share(part: Duration) = if (night.duration.isPositive()) part / night.duration * PERCENT else 0.0
            val talking = night.sleepTalkingEvents
            return NightReport(
                start = night.start,
                score = score,
                rating = Rating.of(score),
                duration = night.duration,
                snoringShare = share(night.snoringDuration),
                snoringDuration = night.snoringDuration,
                eventCount = night.eventCount,
                stages = night.stageStats,
                sleepTalking = if (talking.isEmpty()) {
                    null
                } else {
                    SleepTalking(talking.size, night.sleepTalkingDuration, share(night.sleepTalkingDuration))
                },
                rows = night.events.sortedBy { it.start }
                    .map { Row(it.start, Kind.of(it.category), it.duration, it.intensity) }
            )
        }
    }
}
