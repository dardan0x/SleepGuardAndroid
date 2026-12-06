package com.dardan.sleepguard.core.domain.briefing

import com.dardan.sleepguard.core.domain.briefing.BriefingEngine.Mode
import com.dardan.sleepguard.core.domain.briefing.BriefingStat.Label
import com.dardan.sleepguard.core.domain.briefing.BriefingStat.Value
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.profile.SleepProfile
import kotlin.math.abs
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours

/** The headline, stats and insight of one of [BriefingEngine]'s modes (SleepCore's `content`). */
internal class BriefingContent(
    val headline: BriefingHeadline,
    val stats: List<BriefingStat>,
    val insight: List<BriefingInsight>
) {
    /** The latest night against the up to 6 before it: what every mode reads. */
    private class Numbers(val latest: NightSummary, val nights: List<NightSummary>, val isLastNight: Boolean) {
        private val previous = BriefingEngine.previous(nights)
        val averageScore = BriefingEngine.averageScore(previous)
        val averageSnoring = BriefingEngine.average(previous.map { it.snoringDuration })
        val averageDuration = BriefingEngine.average(previous.map { it.duration })
        val snoringMinutes = latest.snoringDuration.inWholeMinutes.toInt()
        val durationChange = (latest.duration - averageDuration).inWholeMinutes.toInt()
        val whenLabel = if (isLastNight) Label.LAST_NIGHT else Label.LAST_TIME
    }

    companion object {
        private const val TREND_POINTS = 5
        private const val GOAL_NIGHTS = 3
        private const val SHORTFALL_HOURS = 0.25
        private const val MINUTES_PER_HOUR = 60

        fun of(
            mode: Mode,
            latest: NightSummary,
            nights: List<NightSummary>,
            profile: SleepProfile?,
            isLastNight: Boolean
        ): BriefingContent {
            val numbers = Numbers(latest, nights, isLastNight)
            return when (mode) {
                Mode.LAST_NIGHT_RECAP -> recap(numbers, profile)
                Mode.WEEKLY_SNORING -> weeklySnoring(numbers)
                Mode.WEEKLY_SCORE -> weeklyScore(numbers)
                Mode.WEEKLY_DURATION -> weeklyDuration(numbers)
                Mode.COMBINED_SCORE_SNORING -> combinedScoreSnoring(numbers)
                Mode.COMBINED_DURATION_SCORE -> combinedDurationScore(numbers)
            }
        }

        private fun recap(n: Numbers, profile: SleepProfile?) = BriefingContent(
            if (n.snoringMinutes == 0) {
                BriefingHeadline.Quiet(n.latest.duration, n.isLastNight)
            } else {
                BriefingHeadline.Normal(n.latest.duration, n.snoringMinutes, n.latest.score, n.isLastNight)
            },
            listOf(
                BriefingStat(Label.SLEEP, Value.Length(n.latest.duration)),
                BriefingStat(Label.SNORING, Value.Minutes(n.snoringMinutes)),
                BriefingStat(Label.SCORE, Value.Points(n.latest.score))
            ),
            insight(n.nights, profile)
        )

        private fun weeklySnoring(n: Numbers): BriefingContent {
            val average = n.averageSnoring.inWholeMinutes.toInt()
            val change = n.snoringMinutes - average
            return BriefingContent(
                BriefingHeadline.WeeklySnoring(n.snoringMinutes, average, n.isLastNight),
                listOf(
                    BriefingStat(n.whenLabel, Value.Minutes(n.snoringMinutes)),
                    BriefingStat(Label.WEEKLY_AVERAGE, Value.Minutes(average)),
                    BriefingStat(Label.TREND, Value.MinutesChange(change))
                ),
                listOf(
                    if (change >
                        0
                    ) {
                        BriefingInsight.WeeklySnoringUp(abs(change))
                    } else {
                        BriefingInsight.WeeklySnoringDown(abs(change))
                    }
                )
            )
        }

        private fun weeklyScore(n: Numbers): BriefingContent {
            val change = n.latest.score - n.averageScore
            return BriefingContent(
                BriefingHeadline.WeeklyScore(n.latest.score, n.averageScore, n.isLastNight),
                listOf(
                    BriefingStat(n.whenLabel, Value.Points(n.latest.score)),
                    BriefingStat(Label.WEEKLY_AVERAGE, Value.Points(n.averageScore)),
                    BriefingStat(Label.TREND, Value.PointsChange(change))
                ),
                listOf(
                    if (change >
                        0
                    ) {
                        BriefingInsight.WeeklyScoreUp(abs(change))
                    } else {
                        BriefingInsight.WeeklyScoreDown(abs(change))
                    }
                )
            )
        }

        private fun weeklyDuration(n: Numbers) = BriefingContent(
            BriefingHeadline.WeeklyDuration(n.latest.duration, n.averageDuration, n.isLastNight),
            listOf(
                BriefingStat(n.whenLabel, Value.Length(n.latest.duration)),
                BriefingStat(Label.WEEKLY_AVERAGE, Value.Length(n.averageDuration)),
                BriefingStat(Label.TREND, Value.MinutesChange(n.durationChange))
            ),
            listOf(
                if (n.durationChange > 0) {
                    BriefingInsight.WeeklyDurationUp(abs(n.durationChange))
                } else {
                    BriefingInsight.WeeklyDurationDown(abs(n.durationChange))
                }
            )
        )

        private fun combinedScoreSnoring(n: Numbers) = BriefingContent(
            BriefingHeadline.CombinedScoreSnoring(
                n.latest.score,
                n.averageScore,
                n.snoringMinutes,
                n.averageSnoring.inWholeMinutes.toInt()
            ),
            listOf(
                BriefingStat(Label.SCORE, Value.Points(n.latest.score)),
                BriefingStat(Label.SNORING, Value.Minutes(n.snoringMinutes)),
                BriefingStat(Label.TREND, Value.PointsChange(n.latest.score - n.averageScore))
            ),
            insight(n.nights, profile = null)
        )

        private fun combinedDurationScore(n: Numbers) = BriefingContent(
            BriefingHeadline.CombinedDurationScore(
                n.latest.duration,
                n.averageDuration,
                n.latest.score,
                n.averageScore
            ),
            listOf(
                BriefingStat(Label.SLEEP, Value.Length(n.latest.duration)),
                BriefingStat(Label.SCORE, Value.Points(n.latest.score)),
                BriefingStat(Label.TREND, Value.MinutesChange(n.durationChange))
            ),
            insight(n.nights, profile = null)
        )

        fun insight(nights: List<NightSummary>, profile: SleepProfile?): List<BriefingInsight> {
            if (nights.size < 2) return emptyList()
            val latest = nights[0]
            val recent = BriefingEngine.previous(nights)
            val average = BriefingEngine.averageScore(recent)
            val difference = latest.score - average
            val comparison = when {
                difference > TREND_POINTS -> BriefingInsight.Improving(latest.score, average)
                difference < -TREND_POINTS -> BriefingInsight.Declining(latest.score, average)
                else -> BriefingInsight.Steady(average)
            }
            val averageDuration: Duration = if (recent.size >= GOAL_NIGHTS) {
                BriefingEngine.average(nights.take(GOAL_NIGHTS).map { it.duration })
            } else {
                latest.duration
            }
            return listOfNotNull(comparison, shortfall(profile?.targetSleepHours, averageDuration))
        }

        /** Short of a set goal by more than a quarter hour (SleepGuard's rule). */
        private fun shortfall(target: Double?, averageDuration: Duration): BriefingInsight? {
            val shortfall = target?.takeIf { it > 0 }?.let { it - averageDuration / 1.hours }
            return shortfall?.takeIf { it > SHORTFALL_HOURS }?.let {
                BriefingInsight.GoalShortfall(
                    hours = averageDuration.inWholeHours.toInt(),
                    minutes = (averageDuration.inWholeMinutes % MINUTES_PER_HOUR).toInt(),
                    shortMinutes = (it * MINUTES_PER_HOUR).toInt(),
                    targetHours = target.toInt()
                )
            }
        }
    }
}
