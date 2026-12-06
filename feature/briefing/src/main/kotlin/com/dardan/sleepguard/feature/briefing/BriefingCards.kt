package com.dardan.sleepguard.feature.briefing

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.designsystem.StatCard
import com.dardan.sleepguard.core.domain.briefing.BriefingHeadline
import com.dardan.sleepguard.core.domain.briefing.BriefingStat
import com.dardan.sleepguard.core.domain.briefing.BriefingSurvey
import com.dardan.sleepguard.core.domain.briefing.LifestyleChip

/** The opening line and up to three numbers. */
@Composable
internal fun RecapCard(headline: BriefingHeadline, stats: List<BriefingStat>) {
    val palette = SleepGuardTheme.palette
    Column(
        Modifier.fillMaxWidth().background(palette.bgCard, Radii.card).padding(Spacing.m),
        verticalArrangement = Arrangement.spacedBy(Spacing.m)
    ) {
        Text(
            headlineLine(headline).text(),
            color = palette.textPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 24.sp
        )
        if (stats.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                stats.forEach { stat ->
                    StatCard(
                        title = stringResource(label(stat.label)),
                        value = valueLine(stat.value).text(),
                        accent = palette.accent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
internal fun InsightCard(text: String) {
    val palette = SleepGuardTheme.palette
    Row(
        Modifier.fillMaxWidth().background(palette.bgCard, Radii.card).padding(Spacing.m),
        horizontalArrangement = Arrangement.spacedBy(Spacing.m),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painterResource(R.drawable.ic_briefing_sparkles),
            null,
            tint = palette.accent,
            modifier = Modifier.size(18.dp)
        )
        Text(text, color = palette.textSecondary, fontSize = 15.sp, fontWeight = FontWeight.Medium, lineHeight = 21.sp)
    }
}

/** "What did you do differently?": one tap answers; Skip closes without an answer. */
@Composable
internal fun SurveyCard(survey: BriefingSurvey, onChip: (LifestyleChip) -> Unit, onSkip: () -> Unit) {
    val palette = SleepGuardTheme.palette
    Column(
        Modifier.fillMaxWidth().background(palette.bgCard, Radii.card).padding(Spacing.m),
        verticalArrangement = Arrangement.spacedBy(Spacing.m)
    ) {
        Text(
            stringResource(surveyTitle(survey)),
            color = palette.textPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
            verticalArrangement = Arrangement.spacedBy(Spacing.s)
        ) {
            survey.chips.forEach { chip ->
                Text(
                    stringResource(chipLabel(chip)),
                    color = palette.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .background(palette.bgElevated, Radii.small)
                        .clickable(role = Role.Button) { onChip(chip) }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                )
            }
        }
        TextButton(onClick = onSkip, modifier = Modifier.align(Alignment.End)) {
            Text(stringResource(R.string.briefing_skip), color = palette.textTertiary, fontSize = 15.sp)
        }
    }
}
