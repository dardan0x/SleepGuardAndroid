package com.dardan.sleepguard.feature.briefing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.briefing.Briefing
import com.dardan.sleepguard.core.domain.briefing.BriefingGreeting
import com.dardan.sleepguard.core.domain.briefing.BriefingHeadline
import com.dardan.sleepguard.core.domain.briefing.BriefingInsight
import com.dardan.sleepguard.core.domain.briefing.BriefingStat
import com.dardan.sleepguard.core.domain.briefing.BriefingSurvey
import com.dardan.sleepguard.core.domain.briefing.BriefingTrend
import com.dardan.sleepguard.core.domain.briefing.DayPart
import com.dardan.sleepguard.core.domain.briefing.LifestyleChip
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

/** A briefing with every part: a named greeting, three numbers, two insights, the nudge and the survey. */
internal val sampleBriefing = Briefing(
    greeting = BriefingGreeting(DayPart.MORNING, "Alex"),
    headline = BriefingHeadline.Normal(7.hours + 30.minutes, snoringMinutes = 12, score = 82, isLastNight = true),
    stats = listOf(
        BriefingStat(BriefingStat.Label.SLEEP, BriefingStat.Value.Length(7.hours + 30.minutes)),
        BriefingStat(BriefingStat.Label.SNORING, BriefingStat.Value.Minutes(12)),
        BriefingStat(BriefingStat.Label.SCORE, BriefingStat.Value.Points(82))
    ),
    insight = listOf(BriefingInsight.Improving(82, 70), BriefingInsight.GoalShortfall(7, 30, 30, 8)),
    trend = BriefingTrend.Improving,
    profileNudge = true,
    survey = BriefingSurvey(isPositive = true, chips = LifestyleChip.positive)
)

@Composable
private fun Framed(content: @Composable () -> Unit) {
    SleepGuardTheme(SleepGuardPalette) {
        Box(Modifier.background(SleepGuardTheme.palette.bgPrimary)) { content() }
    }
}

@Preview
@Composable
private fun BriefingFullPreview() = Framed { BriefingScreen(BriefingUiState.Showing(sampleBriefing), {}, {}) }

@Preview
@Composable
private fun BriefingFirstNightPreview() = Framed {
    val first = sampleBriefing.copy(
        greeting = BriefingGreeting(DayPart.EVENING, null),
        headline = BriefingHeadline.Quiet(8.hours, isLastNight = false),
        insight = emptyList(),
        trend = BriefingTrend.FirstNight,
        profileNudge = false,
        survey = null
    )
    BriefingScreen(BriefingUiState.Showing(first), {}, {})
}
