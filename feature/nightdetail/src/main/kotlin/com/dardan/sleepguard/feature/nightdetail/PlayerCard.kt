package com.dardan.sleepguard.feature.nightdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.designsystem.clock
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import kotlin.time.Duration

/**
 * The playing event, its waveform with the playhead, back / play / forward, and the
 * loudness key. While the clip opens, a "Loading audio" veil covers it.
 */
@Composable
internal fun PlayerCard(
    clip: PlayerClip,
    number: Int,
    count: Int,
    playback: PlayerUiState.Playback,
    actions: PlayerActions
) {
    val palette = SleepGuardTheme.palette
    Box {
        Column(
            Modifier.fillMaxWidth().background(palette.bgCard, Radii.card).padding(Spacing.l),
            verticalArrangement = Arrangement.spacedBy(Spacing.xl)
        ) {
            PlayerHeader(clip, playback.totalDuration, number, count)
            ClipWaveform(
                bars = playback.waveform,
                currentTime = playback.currentTime,
                totalDuration = playback.totalDuration,
                isLoading = playback.isLoadingWaveform,
                onSeek = actions.onSeek
            )
            PlayerControls(playback.isPlaying, actions)
            IntensityLegend()
        }
        if (playback.audio == PlayerUiState.Audio.LOADING) {
            Column(
                Modifier.matchParentSize().background(palette.bgCard.copy(alpha = 0.95f), Radii.card),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = palette.accent)
                Text(stringResource(R.string.player_loading_audio), color = palette.textSecondary, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun PlayerControls(isPlaying: Boolean, actions: PlayerActions) {
    val palette = SleepGuardTheme.palette
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(40.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SkipButton(forward = false) { actions.onSkip(false) }
        FilledIconButton(
            onClick = actions.onToggle,
            modifier = Modifier.size(72.dp),
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.White)
        ) {
            Icon(
                painterResource(if (isPlaying) R.drawable.ic_player_pause else R.drawable.ic_player_play),
                contentDescription = stringResource(if (isPlaying) R.string.player_pause else R.string.player_play),
                tint = palette.bgPrimary,
                modifier = Modifier.size(32.dp)
            )
        }
        SkipButton(forward = true) { actions.onSkip(true) }
    }
}

@Composable
private fun SkipButton(forward: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(56.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painterResource(if (forward) R.drawable.ic_player_forward else R.drawable.ic_player_back),
                contentDescription = stringResource(
                    if (forward) R.string.player_forward_15 else R.string.player_back_15
                ),
                tint = SleepGuardTheme.palette.textPrimary,
                modifier = Modifier.size(40.dp)
            )
            Text(
                stringResource(R.string.player_skip_seconds),
                color = SleepGuardTheme.palette.textPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

/** Time, kind, length · loudness, and "Event 2 / 3" with several. */
@Composable
private fun PlayerHeader(clip: PlayerClip, totalDuration: Duration, number: Int, count: Int) {
    val palette = SleepGuardTheme.palette
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(shortTime(clip.start), color = palette.textSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Text(
            stringResource(clip.category.label).uppercase(),
            color = palette.textTertiary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.5.sp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
            Text(clock(totalDuration), color = palette.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("·", color = palette.textSecondary, fontSize = 22.sp)
            Text(
                stringResource(clip.intensity.label),
                color = palette.eventColor(clip.category, clip.intensity),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
        if (count > 1) {
            Text(
                stringResource(R.string.player_event_number, number, count),
                color = palette.textTertiary,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun IntensityLegend() {
    val palette = SleepGuardTheme.palette
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally)) {
        SnoreIntensity.entries.forEach { intensity ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                Spacer(
                    Modifier.size(8.dp).background(palette.eventColor(SoundCategory.SNORING, intensity), CircleShape)
                )
                Text(stringResource(intensity.label), color = palette.textSecondary, fontSize = 12.sp)
            }
        }
    }
}
