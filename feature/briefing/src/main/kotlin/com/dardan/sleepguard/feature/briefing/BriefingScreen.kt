package com.dardan.sleepguard.feature.briefing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.domain.briefing.LifestyleChip

/**
 * The morning briefing (iOS's `BriefingContent`): greeting, how the night went, an insight, a
 * nudge to finish the profile, a closing line, and the survey. An answer is kept, then the sheet
 * closes; Skip and Close close. If the answer couldn't be kept, an alert says so first.
 */
@Composable
internal fun BriefingScreen(state: BriefingUiState.Showing, onChip: (LifestyleChip) -> Unit, onClose: () -> Unit) {
    val palette = SleepGuardTheme.palette
    val briefing = state.briefing
    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(start = Spacing.l, end = Spacing.l, bottom = Spacing.l),
        verticalArrangement = Arrangement.spacedBy(Spacing.m)
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            IconButton(onClick = onClose) {
                Icon(
                    painterResource(R.drawable.ic_briefing_close),
                    contentDescription = stringResource(R.string.briefing_close),
                    tint = palette.textSecondary
                )
            }
        }
        Text(
            greetingLine(briefing.greeting).text(),
            color = palette.textPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )
        RecapCard(briefing.headline, briefing.stats)
        if (briefing.insight.isNotEmpty()) {
            InsightCard(briefing.insight.map { insightLine(it).text() }.joinToString(" "))
        }
        if (briefing.profileNudge) BriefingNote(stringResource(R.string.briefing_profile_nudge), palette.accent)
        BriefingNote(stringResource(quote(briefing.trend)), palette.textSecondary)
        briefing.survey?.let { SurveyCard(it, onChip, onSkip = onClose) }
        Button(
            onClick = onClose,
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.textPrimary,
                contentColor = palette.bgPrimary
            ),
            shape = Radii.card,
            modifier = Modifier.fillMaxWidth().padding(top = Spacing.s)
        ) {
            Text(
                stringResource(R.string.briefing_close),
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 6.dp)
            )
        }
    }
    if (state.answerFailed) {
        AlertDialog(
            onDismissRequest = onClose,
            confirmButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.briefing_ok)) } },
            title = { Text(stringResource(R.string.briefing_answer_failed_title)) },
            text = { Text(stringResource(R.string.briefing_answer_failed_message)) },
            containerColor = palette.bgElevated
        )
    }
}

/** A line of text under the cards (the nudge, the closing quote). */
@Composable
private fun BriefingNote(text: String, color: Color) {
    Text(
        text,
        color = color,
        fontSize = 15.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 21.sp,
        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.xs)
    )
}
