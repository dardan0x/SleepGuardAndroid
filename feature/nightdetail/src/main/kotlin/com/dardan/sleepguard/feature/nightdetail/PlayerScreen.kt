package com.dardan.sleepguard.feature.nightdetail

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.dardan.sleepguard.core.domain.model.SoundCategory

/** The sheet: its title and Close, then the player card, enhanced audio and, with several events, the list. */
@Composable
internal fun PlayerScreen(state: PlayerUiState, actions: PlayerActions) {
    val palette = SleepGuardTheme.palette
    Column(Modifier.fillMaxWidth().padding(horizontal = Spacing.l).padding(bottom = Spacing.xl)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                (state as? PlayerUiState.Loaded)?.let { stringResource(it.kind.playerTitle) }.orEmpty(),
                color = palette.textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f).semantics { heading() }
            )
            IconButton(onClick = actions.onClose) {
                Icon(
                    painterResource(R.drawable.ic_player_close),
                    contentDescription = stringResource(R.string.player_close),
                    tint = palette.textSecondary
                )
            }
        }
        when (state) {
            PlayerUiState.Loading -> Box(Modifier.fillMaxWidth().heightIn(min = 240.dp), Alignment.Center) {
                CircularProgressIndicator(color = palette.accent)
            }

            PlayerUiState.NotFound -> Text(
                stringResource(R.string.player_not_found),
                color = palette.textSecondary,
                modifier = Modifier.padding(vertical = Spacing.xl)
            )

            is PlayerUiState.Loaded -> LoadedPlayer(state, actions)
        }
    }
}

@Composable
private fun LoadedPlayer(state: PlayerUiState.Loaded, actions: PlayerActions) {
    val playback = state.playback
    val clip = state.clips.getOrNull(playback.index) ?: return
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Spacing.xl)) {
        if (playback.audio == PlayerUiState.Audio.NONE) {
            NoAudioCard(clip)
        } else {
            PlayerCard(clip, playback.index + 1, state.clips.size, playback, actions)
            EnhancedAudioToggle(playback.isEnhanced, actions.onEnhancedChange)
        }
        if (state.clips.size > 1) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    stringResource(R.string.player_events).uppercase(),
                    color = SleepGuardTheme.palette.textTertiary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 6.dp).semantics { heading() }
                )
                state.clips.forEachIndexed { index, item ->
                    PlayerEventRow(item, isActive = index == playback.index, isPlaying = playback.isPlaying) {
                        actions.onSelect(index)
                    }
                }
            }
        }
    }
}

@Composable
private fun EnhancedAudioToggle(isOn: Boolean, onChange: (Boolean) -> Unit) {
    val palette = SleepGuardTheme.palette
    Row(
        Modifier.fillMaxWidth().background(palette.bgCard, Radii.card).padding(Spacing.m),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(R.string.player_enhanced_audio), color = palette.textPrimary, fontSize = 15.sp)
            Text(
                stringResource(R.string.player_enhanced_audio_description),
                color = palette.textSecondary,
                fontSize = 12.sp
            )
        }
        Switch(
            checked = isOn,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = palette.accent)
        )
    }
}

@get:StringRes
private val SoundCategory.playerTitle: Int
    get() = when (this) {
        SoundCategory.SNORING -> R.string.player_title_snoring
        SoundCategory.SLEEP_TALKING -> R.string.player_title_sleep_talking
        SoundCategory.NOISE, SoundCategory.COUGHING, SoundCategory.OTHER -> R.string.player_title_noise
    }
