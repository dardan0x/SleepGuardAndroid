package com.dardan.sleepguard.feature.recording

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Palette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.detection.DetectionState
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.time.Duration

/** "N EVENTS" in a green outlined capsule. */
@Composable
internal fun EventsBadge(count: Int) {
    val green = SleepGuardTheme.palette.scoreGreen
    Row(
        Modifier.border(1.dp, green, CircleShape).padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(8.dp).background(green, CircleShape))
        Text(
            stringResource(R.string.recording_events_count, count),
            color = green,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * The big dim clock and the date under it, in the device's locale and zone. The clock shrinks to fit
 * a narrow screen or large text ("12:12 AM" at 96 sp is wider than 360 dp).
 */
@Composable
internal fun ClockFace(time: Instant, zone: ZoneId) {
    val palette = SleepGuardTheme.palette
    val local = time.atZone(zone)
    val locale = LocalConfiguration.current.locales[0]
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            local.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale)),
            color = palette.textTertiary,
            fontWeight = FontWeight.Thin,
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(minFontSize = CLOCK_MIN_SIZE.sp, maxFontSize = CLOCK_SIZE.sp)
        )
        Text(
            local.format(DateTimeFormatter.ofPattern("EEE MMM d", locale)).uppercase(locale),
            color = palette.textSecondary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 2.sp
        )
    }
}

/** "Recording · 1 h 12 min" and a level meter driven by the current level. */
@Composable
internal fun RecordingStatus(elapsed: Duration, db: Float, time: Instant) {
    val palette = SleepGuardTheme.palette
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).background(palette.scoreGreen, CircleShape))
            Text(
                stringResource(R.string.recording_status, elapsedText(elapsed)),
                color = palette.accent,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
        LevelMeter(BedsideLevels.bars(db, time), palette.accent)
    }
}

/** "1 h 12 min", or "12 min" under an hour. */
@Composable
internal fun elapsedText(elapsed: Duration): String {
    val hours = elapsed.inWholeHours.toInt()
    val minutes = (elapsed.inWholeMinutes % MINUTES_PER_HOUR).toInt()
    return if (hours > 0) {
        stringResource(R.string.recording_elapsed_hours, hours, minutes)
    } else {
        stringResource(R.string.recording_elapsed_minutes, minutes)
    }
}

@Composable
private fun LevelMeter(levels: List<Float>, color: Color) {
    val description = stringResource(R.string.recording_level)
    Canvas(Modifier.width(120.dp).height(32.dp).clearAndSetSemantics { contentDescription = description }) {
        val gap = size.width / (levels.size * 2 - 1)
        levels.forEachIndexed { index, level ->
            val height = size.height * level
            drawRoundRect(
                color,
                topLeft = Offset(index * gap * 2, (size.height - height) / 2),
                size = Size(gap, height),
                cornerRadius = CornerRadius(gap / 2)
            )
        }
    }
}

/** The current snoring tier, in its colour. */
@Composable
internal fun SnoreStatus(state: DetectionState) {
    val palette = SleepGuardTheme.palette
    Text(
        snoreLabel(state),
        color = snoreColor(state, palette),
        fontSize = 15.sp,
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun snoreLabel(state: DetectionState): String = stringResource(
    when (state) {
        DetectionState.NONE -> R.string.recording_snore_none
        DetectionState.QUIET -> R.string.recording_snore_quiet
        DetectionState.LIGHT -> R.string.recording_snore_light
        DetectionState.LOUD -> R.string.recording_snore_loud
        DetectionState.EPIC -> R.string.recording_snore_epic
    }
)

private fun snoreColor(state: DetectionState, palette: Palette): Color = when (state) {
    DetectionState.NONE -> palette.textTertiary
    DetectionState.QUIET -> palette.snoreQuiet
    DetectionState.LIGHT -> palette.snoreLight
    DetectionState.LOUD -> palette.snoreLoud
    DetectionState.EPIC -> palette.snoreEpic
}

private const val MINUTES_PER_HOUR = 60

private const val CLOCK_SIZE = 96
private const val CLOCK_MIN_SIZE = 32
