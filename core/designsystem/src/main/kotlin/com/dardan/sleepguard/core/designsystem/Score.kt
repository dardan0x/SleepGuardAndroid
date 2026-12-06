package com.dardan.sleepguard.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val FULL_CIRCLE = 360f
private const val TOP = -90f
private const val MAX_SCORE = 100f
private const val RING_WIDTH = 0.08f
private const val NUMBER_SIZE = 0.35f
private const val BADGE_NUMBER_SIZE = 0.38f
private val CAPTION_MIN_SIZE = 80.dp

/**
 * The score in a circle of its band's colour. One semantics node: "Sleep score, 81 out of 100". The
 * number is drawn to the circle's size, so large text can't spill out of it.
 */
@Composable
public fun ScoreBadge(score: Int, size: Dp, modifier: Modifier = Modifier) {
    val palette = SleepGuardTheme.palette
    val numberSize = with(LocalDensity.current) { (size * BADGE_NUMBER_SIZE).toSp() }
    Box(
        modifier = modifier
            .size(size)
            .background(palette.scoreColor(score), CircleShape)
            .scoreSemantics(score),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "$score",
            color = palette.textPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = numberSize
        )
    }
}

/**
 * The score ring (0–100) with the number in the middle. One semantics node. The ring grows with the
 * text size, so its number and caption stay inside it; [size] is the ring at the default text size.
 */
@Composable
public fun ScoreGauge(score: Int, modifier: Modifier = Modifier, size: Dp = 120.dp) {
    val palette = SleepGuardTheme.palette
    val density = LocalDensity.current
    val ring = size * density.fontScale
    val numberSize = with(density) { (ring * NUMBER_SIZE).toSp() }
    Box(modifier = modifier.size(ring).scoreSemantics(score), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(ring)) {
            val stroke = Stroke(width = this.size.minDimension * RING_WIDTH, cap = StrokeCap.Round)
            drawArc(palette.bgElevated, startAngle = 0f, sweepAngle = FULL_CIRCLE, useCenter = false, style = stroke)
            drawArc(
                palette.scoreColor(score),
                startAngle = TOP,
                sweepAngle = FULL_CIRCLE * score.coerceIn(0, MAX_SCORE.toInt()) / MAX_SCORE,
                useCenter = false,
                style = stroke
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(
                "$score",
                color = palette.scoreColor(score),
                fontWeight = FontWeight.Bold,
                fontSize = numberSize
            )
            // A small ring (a row's) has room for the number only.
            if (size >= CAPTION_MIN_SIZE) {
                Text(
                    stringResource(R.string.designsystem_sleep_score_caption),
                    color = palette.textTertiary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun Modifier.scoreSemantics(score: Int): Modifier {
    val label = stringResource(R.string.designsystem_sleep_score)
    val value = stringResource(R.string.designsystem_score_out_of_100, score)
    return clearAndSetSemantics {
        contentDescription = label
        stateDescription = value
    }
}
