package com.dardan.sleepguard.feature.nightdetail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.designsystem.hoursAndMinutes
import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.rules.SleepStageBreakdown
import java.time.ZoneId

/**
 * The night's sleep stages: the title with an info button and a collapse chevron, then the
 * hypnogram and the legend (iOS's `SleepStagesCard`). [onInfo] opens the stages sheet.
 */
@Composable
internal fun SleepStagesSection(card: SleepStagesCard, zone: ZoneId, onInfo: () -> Unit) {
    var isExpanded by rememberSaveable { mutableStateOf(true) }
    val palette = SleepGuardTheme.palette
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.stages_label),
                color = palette.textTertiary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp,
                modifier = Modifier.weight(1f).semantics { heading() }
            )
            IconButton(onClick = onInfo) {
                Icon(
                    painterResource(R.drawable.ic_stages_info),
                    contentDescription = stringResource(R.string.stages_info_title),
                    tint = palette.textTertiary,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = { isExpanded = !isExpanded }) {
                Icon(
                    painterResource(R.drawable.ic_stages_chevron),
                    contentDescription = stringResource(
                        if (isExpanded) R.string.stages_collapse else R.string.stages_expand
                    ),
                    tint = palette.textTertiary,
                    modifier = Modifier.size(20.dp).rotate(if (isExpanded) 180f else 0f)
                )
            }
        }
        if (isExpanded) {
            Hypnogram(card, zone, Modifier.padding(horizontal = 30.dp))
            Legend(card, Modifier.padding(horizontal = 30.dp))
        }
    }
}

/**
 * The stages as coloured bands, one row per stage (awake at the top), with the hours under it.
 * One semantics node: "Sleep stages", "Deep 18%, REM 22%, …".
 */
@Composable
private fun Hypnogram(card: SleepStagesCard, zone: ZoneId, modifier: Modifier = Modifier) {
    val palette = SleepGuardTheme.palette
    val label = stringResource(R.string.stages_chart)
    val summary = listOf(SleepStage.DEEP, SleepStage.REM, SleepStage.LIGHT, SleepStage.AWAKE)
        .map { stringResource(R.string.stages_chart_item, stringResource(it.shortTitle), card.percent(it)) }
        .joinToString()
    val markers = remember(card, zone) { hourMarkers(card.start, card.duration, zone) }
    val measurer = rememberTextMeasurer()
    val hourStyle = TextStyle(color = palette.textTertiary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    Canvas(
        modifier.fillMaxWidth().height(100.dp).clearAndSetSemantics {
            contentDescription = label
            stateDescription = summary
        }
    ) {
        val chartHeight = size.height - 16.dp.toPx()
        val band = chartHeight / SleepStageBreakdown.CHART_ORDER.size
        for (row in 1 until SleepStageBreakdown.CHART_ORDER.size) {
            drawLine(
                palette.border.copy(alpha = GRID_ALPHA),
                start = Offset(0f, row * band),
                end = Offset(size.width, row * band),
                strokeWidth = 0.5.dp.toPx()
            )
        }
        val total = card.duration.inWholeMilliseconds.coerceAtLeast(1).toFloat()
        card.segments.forEach { segment ->
            drawRoundRect(
                palette.stageColor(segment.stage),
                topLeft = Offset(
                    segment.startOffset.inWholeMilliseconds / total * size.width,
                    SleepStageBreakdown.CHART_ORDER.indexOf(segment.stage) * band
                ),
                size = Size(maxOf(segment.duration.inWholeMilliseconds / total * size.width, 1.dp.toPx()), band),
                cornerRadius = CornerRadius(2.dp.toPx())
            )
        }
        markers.forEach { marker ->
            val text = measurer.measure(marker.label, hourStyle)
            val x = (marker.ratio * size.width).coerceIn(8.dp.toPx(), size.width - 8.dp.toPx())
            drawText(
                text,
                topLeft = Offset(x - text.size.width / 2f, chartHeight + 10.dp.toPx() - text.size.height / 2f)
            )
        }
    }
}

/** Two columns under the hypnogram: each stage's colour and time. */
@Composable
private fun Legend(card: SleepStagesCard, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(SleepStage.AWAKE to SleepStage.LIGHT, SleepStage.REM to SleepStage.DEEP).forEach { (left, right) ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
                LegendItem(card.row(left), Modifier.weight(1f))
                LegendItem(card.row(right), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun LegendItem(row: StageRow, modifier: Modifier = Modifier) {
    val palette = SleepGuardTheme.palette
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.s, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StageSwatch(row.stage)
        Text(
            stringResource(R.string.stages_legend_item, stringResource(row.stage.title), hoursAndMinutes(row.duration)),
            color = palette.textSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

/** The stage's colour as a small rounded square. */
@Composable
internal fun StageSwatch(stage: SleepStage) {
    Box(Modifier.size(12.dp).background(SleepGuardTheme.palette.stageColor(stage), RoundedCornerShape(4.dp)))
}

private const val GRID_ALPHA = 0.4f
