package com.dardan.sleepguard.feature.recording

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.domain.interrupter.Melody

/** Choosing the sound: tapping one chooses and previews it; Back or SAVE return to the sheet keeping it. */
@Composable
internal fun MelodyPicker(draft: InterrupterDraft, actions: InterrupterActions) {
    val palette = SleepGuardTheme.palette
    Column(Modifier.padding(horizontal = Spacing.m)) {
        IconButton(onClick = actions.onSoundDone) {
            Icon(
                painterResource(R.drawable.ic_interrupter_back),
                contentDescription = stringResource(R.string.interrupter_back),
                tint = palette.accent
            )
        }
        Column(
            Modifier.weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(vertical = Spacing.xs)
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(Spacing.s)
        ) {
            for (melody in Melody.builtIn) {
                MelodyRow(
                    melody.id,
                    isSelected = melody.id == draft.melodyId,
                    isPreviewing = melody.id == draft.previewingId,
                    onClick = { actions.onMelodySelected(melody.id) }
                )
            }
        }
        SaveButton(actions.onSoundDone, Modifier.padding(vertical = Spacing.m))
    }
}

/** One melody: the selection ring and check, and a speaker while it previews. */
@Composable
private fun MelodyRow(id: Int, isSelected: Boolean, isPreviewing: Boolean, onClick: () -> Unit) {
    val palette = SleepGuardTheme.palette
    val playing = stringResource(R.string.interrupter_previewing)
    Row(
        Modifier.fillMaxWidth()
            .background(palette.bgCard, Radii.small)
            .border(1.5.dp, if (isSelected) palette.accent else palette.bgCard, Radii.small)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
            .semantics { if (isPreviewing) stateDescription = playing }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier.size(36.dp).background(if (isSelected) palette.accent else palette.bgCard, CircleShape),
            Alignment.Center
        ) {
            DecorativeIcon(
                if (isPreviewing) R.drawable.ic_interrupter_speaker else R.drawable.ic_interrupter_note,
                when {
                    isSelected -> palette.textPrimary
                    isPreviewing -> palette.accent
                    else -> palette.textTertiary
                },
                size = 18.dp
            )
        }
        Text(
            stringResource(melodyName(id)),
            color = palette.textPrimary,
            fontSize = 17.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        if (isSelected) {
            Box(Modifier.size(24.dp).background(palette.accent, CircleShape), Alignment.Center) {
                DecorativeIcon(R.drawable.ic_interrupter_check, palette.textPrimary, size = 14.dp)
            }
        }
    }
}
