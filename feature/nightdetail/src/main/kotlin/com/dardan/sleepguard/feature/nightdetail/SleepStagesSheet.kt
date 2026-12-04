package com.dardan.sleepguard.feature.nightdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.designsystem.hoursAndMinutes
import com.dardan.sleepguard.core.domain.rules.StageStatus

/** The stages sheet: each stage against its target, then how the stages change the score. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SleepStagesSheet(card: SleepStagesCard, onClose: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onClose, containerColor = SleepGuardTheme.palette.bgPrimary) {
        SleepStagesSheetContent(card, onClose)
    }
}

/** The sheet without its sheet, so it can be previewed and tested on its own. */
@Composable
internal fun SleepStagesSheetContent(card: SleepStagesCard, onClose: () -> Unit) {
    val palette = SleepGuardTheme.palette
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(Spacing.l),
        verticalArrangement = Arrangement.spacedBy(Spacing.xl)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SheetTitle(stringResource(R.string.stages_info_title), Modifier.weight(1f))
            IconButton(onClick = onClose) {
                Icon(
                    painterResource(R.drawable.ic_player_close),
                    contentDescription = stringResource(R.string.stages_close),
                    tint = palette.textTertiary
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SheetTitle(stringResource(R.string.stages_your_stages))
            card.stages.forEach { StageCard(it) }
        }
        ScoreImpact(card)
    }
}

@Composable
private fun SheetTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        color = SleepGuardTheme.palette.textPrimary,
        fontSize = 17.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier.semantics { heading() }
    )
}

/** A stage's share and time, a status badge, the recommended range when off target, what it is. */
@Composable
private fun StageCard(row: StageRow) {
    val palette = SleepGuardTheme.palette
    Column(
        Modifier.fillMaxWidth().background(palette.bgCard, Radii.small).padding(Spacing.m),
        verticalArrangement = Arrangement.spacedBy(Spacing.s)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StageSwatch(row.stage)
            Text(
                stringResource(row.stage.title),
                color = palette.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Text(
                stringResource(row.status.label),
                color = row.status.color,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .background(row.status.color.copy(alpha = BADGE_ALPHA), RoundedCornerShape(8.dp))
                    .padding(horizontal = Spacing.s, vertical = Spacing.xs)
            )
        }
        Text(
            stringResource(R.string.stages_percent_time, row.percent, hoursAndMinutes(row.duration)),
            color = palette.textSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        if (row.status != StageStatus.GOOD) {
            Text(
                stringResource(R.string.stages_recommended, stringResource(row.stage.recommendation)),
                color = palette.textTertiary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Text(stringResource(row.stage.description), color = palette.textTertiary, fontSize = 13.sp, maxLines = 2)
    }
}

/** The formula, this night's penalty, and deep, REM and awake against their targets. */
@Composable
private fun ScoreImpact(card: SleepStagesCard) {
    val palette = SleepGuardTheme.palette
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
        SheetTitle(stringResource(R.string.stages_score_impact))
        Column(
            Modifier.fillMaxWidth().background(palette.bgCard, Radii.small).padding(Spacing.m),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.stages_score_formula), color = palette.textSecondary, fontSize = 13.sp)
            Text(
                if (card.penalty > 0) {
                    pluralStringResource(R.plurals.stages_penalty, card.penalty, card.penalty)
                } else {
                    stringResource(R.string.stages_no_penalty)
                },
                color = if (card.penalty > 0) palette.scoreAmber else palette.scoreGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            card.targets.forEach { TargetBar(it) }
        }
    }
}

/** The share as a bar, the target as a dot on it. */
@Composable
private fun TargetBar(target: StageTarget) {
    val palette = SleepGuardTheme.palette
    Column(Modifier.padding(top = Spacing.xs), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Row {
            Text(
                stringResource(target.stage.title),
                color = palette.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Text(
                stringResource(R.string.stages_percent, target.percent),
                color = if (target.isGood) palette.scoreGreen else palette.scoreAmber,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        BoxWithConstraints(Modifier.fillMaxWidth().height(6.dp)) {
            val bar = RoundedCornerShape(3.dp)
            Box(Modifier.fillMaxWidth().height(6.dp).background(palette.border, bar))
            Box(
                Modifier.fillMaxWidth(target.fill).height(6.dp)
                    .background(palette.stageColor(target.stage), bar)
            )
            Box(
                Modifier.offset(x = maxWidth * target.marker - 3.dp).size(6.dp)
                    .background(palette.textPrimary, CircleShape)
            )
        }
    }
}

private const val BADGE_ALPHA = 0.15f
