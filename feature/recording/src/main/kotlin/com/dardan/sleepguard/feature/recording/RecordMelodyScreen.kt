package com.dardan.sleepguard.feature.recording

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import kotlin.time.Duration

/** What the Record page asks for; all go to its ViewModel, Back to the route as well. */
internal class RecordMelodyActions(
    val onRecordToggle: () -> Unit,
    val onPlayToggle: () -> Unit,
    val onSave: () -> Unit,
    val onReRecord: () -> Unit,
    val onBack: () -> Unit
)

/**
 * Recording one's own sound (SleepGuard's `RecordMelodyContent`): the time, Record or Stop, then
 * Play, SAVE or Re-record.
 */
@Composable
internal fun RecordMelodyScreen(state: RecordMelodyUiState, actions: RecordMelodyActions) {
    val palette = SleepGuardTheme.palette
    Column(Modifier.padding(horizontal = Spacing.l), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth()) {
            IconButton(onClick = actions.onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(
                    painterResource(R.drawable.ic_interrupter_back),
                    contentDescription = stringResource(R.string.interrupter_back),
                    tint = palette.accent
                )
            }
            Text(
                stringResource(R.string.interrupter_record_title).uppercase(),
                color = palette.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.5.sp,
                modifier = Modifier.align(Alignment.Center).semantics { heading() }
            )
        }
        Column(
            Modifier.padding(vertical = 48.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                takeTime(state.length),
                color = palette.textPrimary,
                fontSize = 56.sp,
                fontFamily = FontFamily.Monospace
            )
            RecordButton(state.phase == RecordPhase.RECORDING, state.canRecord, actions.onRecordToggle)
            if (state.phase == RecordPhase.RECORDED) PlayButton(state.isPlaying, actions.onPlayToggle)
            state.problem?.let {
                Text(
                    stringResource(it.message()),
                    color = palette.textSecondary,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
        if (state.phase == RecordPhase.RECORDED) {
            SaveButton(actions.onSave)
            TextButton(onClick = actions.onReRecord, modifier = Modifier.fillMaxWidth().padding(bottom = Spacing.m)) {
                Text(stringResource(R.string.interrupter_record_again), color = palette.textSecondary, fontSize = 15.sp)
            }
        }
    }
}

/** Red with a dot to record; while recording, a square to stop. */
@Composable
private fun RecordButton(isRecording: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val palette = SleepGuardTheme.palette
    val label = stringResource(if (isRecording) R.string.interrupter_stop else R.string.interrupter_record_title)
    Box(
        Modifier.size(100.dp)
            .border(4.dp, if (isRecording) palette.scoreRed.copy(alpha = 0.5f) else palette.bgPrimary, CircleShape)
            .padding(6.dp)
            .background(if (isRecording) palette.bgCard else palette.scoreRed, CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        if (isRecording) {
            Box(Modifier.size(28.dp).background(palette.textPrimary, RoundedCornerShape(4.dp)))
        } else {
            Box(Modifier.size(32.dp).background(palette.textPrimary, CircleShape))
        }
    }
}

@Composable
private fun PlayButton(isPlaying: Boolean, onClick: () -> Unit) {
    val palette = SleepGuardTheme.palette
    Row(
        Modifier.width(140.dp)
            .heightIn(min = 48.dp)
            .border(1.5.dp, palette.accent, RoundedCornerShape(22.dp))
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        DecorativeIcon(
            if (isPlaying) R.drawable.ic_interrupter_stop else R.drawable.ic_interrupter_play,
            palette.accent,
            size = 16.dp
        )
        Text(
            stringResource(if (isPlaying) R.string.interrupter_stop else R.string.interrupter_record_play),
            color = palette.accent,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = Spacing.s)
        )
    }
}

private fun RecordProblem.message(): Int = when (this) {
    RecordProblem.NOT_RECORDED -> R.string.interrupter_record_not_recorded
    RecordProblem.NOT_SAVED -> R.string.interrupter_record_not_saved
}

/** "4.7": seconds and tenths, rounded down (SleepGuard's `timeText`). */
internal fun takeTime(length: Duration): String {
    val tenths = maxOf(0L, length.inWholeMilliseconds / MILLIS_PER_TENTH)
    return "${tenths / TENTHS_PER_SECOND}.${tenths % TENTHS_PER_SECOND}"
}

private const val MILLIS_PER_TENTH = 100L
private const val TENTHS_PER_SECOND = 10L
