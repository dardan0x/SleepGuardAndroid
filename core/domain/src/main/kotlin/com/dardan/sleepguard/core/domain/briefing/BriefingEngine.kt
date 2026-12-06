package com.dardan.sleepguard.core.domain.briefing

import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.profile.SleepProfile
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.time.Duration

/**
 * Builds the morning briefing (SleepCore's `BriefingEngine`, SleepGuard's rules). With two or more
 * nights it varies what it talks about; the latest night's date picks which, so a night always
 * gets the same briefing.
 */
public object BriefingEngine {
    internal enum class Mode {
        LAST_NIGHT_RECAP,
        WEEKLY_SNORING,
        WEEKLY_SCORE,
        WEEKLY_DURATION,
        COMBINED_SCORE_SNORING,
        COMBINED_DURATION_SCORE
    }

    private const val PROFILE_NUDGE_BELOW = 0.5
    private const val PREVIOUS_NIGHTS = 6
    private const val GAP_DAYS = 3
    private const val TREND_POINTS = 5

    /** `Calendar.ordinality(of: .day, in: .era)` is the epoch day plus this (0001-01-01 is day 1). */
    private const val ERA_DAY_OFFSET = 719_163L

    /** [nights]: recent nights, any order. [logs]: the survey's answers. */
    public fun make(
        nights: List<NightSummary>,
        profile: SleepProfile?,
        logs: List<LifestyleLog>,
        now: Instant,
        zone: ZoneId
    ): Briefing {
        val name = profile?.firstName?.takeIf { it.isNotEmpty() }
        val greeting = BriefingGreeting(DayPart.of(now.atZone(zone).hour), name)
        val profileNudge = profile?.let { it.completion < PROFILE_NUDGE_BELOW } ?: false
        val sorted = nights.sortedByDescending { it.start }
        val latest = sorted.firstOrNull() ?: return Briefing(
            greeting,
            BriefingHeadline.Welcome,
            stats = emptyList(),
            insight = emptyList(),
            trend = BriefingTrend.NoData,
            profileNudge = profileNudge,
            survey = null
        )
        val isLastNight = latest.start.day(zone) == now.day(zone).minusDays(1)
        val content = BriefingContent.of(mode(sorted, zone), latest, sorted, profile, isLastNight)
        return Briefing(
            greeting,
            content.headline,
            content.stats,
            content.insight,
            trend(sorted, now, zone),
            profileNudge,
            survey(latest, sorted, logs, zone)
        )
    }

    /** One night: the recap. More: one of the six modes, chosen by the latest night's day. */
    internal fun mode(nights: List<NightSummary>, zone: ZoneId): Mode {
        if (nights.size < 2) return Mode.LAST_NIGHT_RECAP
        val day = nights[0].start.day(zone).toEpochDay() + ERA_DAY_OFFSET
        return Mode.entries[(day % Mode.entries.size).toInt()]
    }

    /**
     * More than 3 days since the latest: a return. Else ±5 points against the average of the up
     * to 6 nights before it.
     */
    internal fun trend(nights: List<NightSummary>, now: Instant, zone: ZoneId): BriefingTrend {
        val latest = nights.firstOrNull() ?: return BriefingTrend.NoData
        val days = ChronoUnit.DAYS.between(latest.start.day(zone), now.day(zone)).toInt()
        val difference = latest.score - averageScore(previous(nights))
        return when {
            nights.size == 1 -> BriefingTrend.FirstNight
            days > GAP_DAYS -> BriefingTrend.ReturningAfterGap(days)
            difference > TREND_POINTS -> BriefingTrend.Improving
            difference < -TREND_POINTS -> BriefingTrend.Declining
            else -> BriefingTrend.Steady
        }
    }

    /**
     * The score against the recent average, then a sleep goal shortfall of more than a quarter hour
     * (SleepGuard's rule, its 3-night average included).
     */
    internal fun insight(nights: List<NightSummary>, profile: SleepProfile?): List<BriefingInsight> =
        BriefingContent.insight(nights, profile)

    /** Two or more nights, and no answer yet for the latest night's day. */
    internal fun survey(
        latest: NightSummary,
        nights: List<NightSummary>,
        logs: List<LifestyleLog>,
        zone: ZoneId
    ): BriefingSurvey? {
        val answered = logs.any { it.night.day(zone) == latest.start.day(zone) }
        if (nights.size < 2 || answered) return null
        val isPositive = latest.score >= averageScore(previous(nights))
        return BriefingSurvey(isPositive, if (isPositive) LifestyleChip.positive else LifestyleChip.negative)
    }

    internal fun previous(nights: List<NightSummary>): List<NightSummary> = nights.drop(1).take(PREVIOUS_NIGHTS)

    /** Whole points, rounded down as Swift's integer division does. */
    internal fun averageScore(nights: List<NightSummary>): Int = nights.sumOf { it.score } / maxOf(nights.size, 1)

    internal fun average(durations: List<Duration>): Duration =
        durations.fold(Duration.ZERO) { sum, duration -> sum + duration } / maxOf(durations.size, 1)

    private fun Instant.day(zone: ZoneId): LocalDate = atZone(zone).toLocalDate()
}
