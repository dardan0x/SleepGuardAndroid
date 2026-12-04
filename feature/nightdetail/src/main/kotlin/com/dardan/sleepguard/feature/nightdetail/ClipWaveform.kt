package com.dardan.sleepguard.feature.nightdetail

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.clock
import kotlin.time.Duration

/**
 * The playing clip as bars, the played ones in the accent colour, a playhead, and the
 * times. Tap to seek. While [isLoading], placeholder bars pulse. One element for
 * accessibility: "Recording, 0:12 / 1:30", adjustable.
 */
@Composable
internal fun ClipWaveform(
    bars: List<Float>,
    currentTime: Duration,
    totalDuration: Duration,
    isLoading: Boolean,
    onSeek: (Double) -> Unit
) {
    val palette = SleepGuardTheme.palette
    val progress = if (totalDuration > Duration.ZERO) (currentTime / totalDuration).toFloat().coerceIn(0f, 1f) else 0f
    val pulse by rememberInfiniteTransition(label = "pulse")
        .animateFloat(PULSE_LOW, PULSE_HIGH, infiniteRepeatable(tween(PULSE_MS), RepeatMode.Reverse), label = "alpha")
    val label = stringResource(R.string.player_waveform)
    val times = "${clock(currentTime)} / ${clock(totalDuration)}"
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(80.dp)
                .pointerInput(isLoading) {
                    detectTapGestures { if (!isLoading && size.width > 0) onSeek((it.x / size.width).toDouble()) }
                }
                .clearAndSetSemantics {
                    contentDescription = label
                    stateDescription = times
                    progressBarRangeInfo = ProgressBarRangeInfo(progress, 0f..1f)
                    setProgress {
                        onSeek(it.toDouble())
                        true
                    }
                }
        ) {
            val count = barCount(bars.size)
            val gap = 2.dp.toPx()
            val width = (size.width - gap * (count - 1)) / count
            for (index in 0 until count) {
                val height = if (isLoading) {
                    maxOf((index * 7 + 13) % 17 / 16f * size.height * 0.55f, 4.dp.toPx())
                } else {
                    barHeight(index, count, bars, size.height, minimum = 3.dp.toPx())
                }
                val played = !isLoading && progress > 0 && index.toFloat() / count <= progress
                val colour = if (played) palette.accent else palette.bgElevated
                drawRoundRect(
                    color = if (isLoading) colour.copy(alpha = pulse) else colour,
                    topLeft = Offset(index * (width + gap), (size.height - height) / 2),
                    size = Size(width, height),
                    cornerRadius = CornerRadius(1.5.dp.toPx())
                )
            }
            if (!isLoading) {
                drawRect(Color.White, Offset(progress * size.width - 1.dp.toPx(), 0f), Size(2.dp.toPx(), size.height))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf(clock(Duration.ZERO), times, clock(totalDuration)).forEach {
                Text(it, color = palette.textSecondary, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
            }
        }
    }
}

/** 40 to 80 bars, as many as the samples allow. */
private fun barCount(samples: Int) = samples.coerceIn(MIN_BARS, MAX_BARS)

/** The sample under bar [index], as a height ([minimum] at least; 2 px without samples). */
private fun barHeight(index: Int, count: Int, bars: List<Float>, maxHeight: Float, minimum: Float): Float {
    val sample = bars.getOrNull((index.toDouble() / count * bars.size).toInt()) ?: return 2f
    return maxOf(sample * maxHeight * BAR_SCALE, minimum)
}

/** The tallest bar fills this much of the height. */
private const val BAR_SCALE = 0.9f
private const val MIN_BARS = 40
private const val MAX_BARS = 80
private const val PULSE_LOW = 0.25f
private const val PULSE_HIGH = 0.55f
private const val PULSE_MS = 700
