package com.dardan.sleepguard.feature.recording

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.domain.interrupter.SnoreInterrupterMode

/** What the interrupter's sheet and its sound picker ask for; all go to the ViewModel. */
internal class InterrupterActions(
    val onOpen: () -> Unit,
    val onModeSelected: (SnoreInterrupterMode) -> Unit,
    val onSound: () -> Unit,
    val onMelodySelected: (Int) -> Unit,
    val onSoundDone: () -> Unit,
    val onSave: () -> Unit,
    val onCancel: () -> Unit
)

/** The Snore Interrupter's settings, as SleepGuard's sheet; the sound picker takes its place while open. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun InterrupterSheet(draft: InterrupterDraft, actions: InterrupterActions) {
    ModalBottomSheet(
        onDismissRequest = actions.onCancel,
        containerColor = SleepGuardTheme.palette.bgPrimary
    ) {
        if (draft.choosingSound) MelodyPicker(draft, actions) else InterrupterSettings(draft, actions)
    }
}

/** The sheet without its sheet: the mode, the sound, whether it plays, Save and Cancel. */
@Composable
internal fun InterrupterSettings(draft: InterrupterDraft, actions: InterrupterActions) {
    val palette = SleepGuardTheme.palette
    Column(Modifier.padding(horizontal = Spacing.l)) {
        Text(
            stringResource(R.string.interrupter_title).uppercase(),
            color = palette.textPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.5.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().semantics { heading() }
        )
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(vertical = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.l),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                stringResource(R.string.interrupter_sheet_description),
                color = palette.textPrimary,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
            ModeOptions(draft.mode, actions.onModeSelected)
            SoundRow(draft.melodyId, actions.onSound)
            StatusBadge(draft.mode.isOn)
        }
        SaveButton(actions.onSave)
        TextButton(onClick = actions.onCancel, modifier = Modifier.fillMaxWidth().padding(bottom = Spacing.m)) {
            Text(stringResource(R.string.interrupter_cancel), color = palette.textPrimary, fontSize = 17.sp)
        }
    }
}

/** One row per mode, the chosen one checked (Android's stand-in for iOS's wheel). */
@Composable
private fun ModeOptions(mode: SnoreInterrupterMode, onSelect: (SnoreInterrupterMode) -> Unit) {
    val palette = SleepGuardTheme.palette
    Column(Modifier.fillMaxWidth().background(palette.bgCard, Radii.small).selectableGroup()) {
        Text(
            stringResource(R.string.interrupter_sheet_subtitle),
            color = palette.textTertiary,
            fontSize = 13.sp,
            modifier = Modifier.padding(start = Spacing.m, top = 12.dp, bottom = Spacing.xs)
        )
        for (option in SnoreInterrupterMode.entries) {
            val selected = option == mode
            Row(
                Modifier.fillMaxWidth()
                    .selectable(selected = selected, role = Role.RadioButton) { onSelect(option) }
                    .heightIn(min = 48.dp)
                    .padding(horizontal = Spacing.m),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(option.label()),
                    color = if (selected) palette.textPrimary else palette.textSecondary,
                    fontSize = 17.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.weight(1f)
                )
                if (selected) DecorativeIcon(R.drawable.ic_interrupter_check, palette.accent)
            }
        }
    }
}

/** The melody chosen; opens the picker. */
@Composable
private fun SoundRow(melodyId: Int, onClick: () -> Unit) {
    val palette = SleepGuardTheme.palette
    Row(
        Modifier.fillMaxWidth()
            .background(palette.bgCard, Radii.small)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.size(40.dp).background(palette.accent, Radii.small), Alignment.Center) {
            DecorativeIcon(R.drawable.ic_interrupter_note, palette.textPrimary)
        }
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.interrupter_sound), color = palette.textPrimary, fontSize = 17.sp)
            Text(stringResource(melodyName(melodyId)), color = palette.textSecondary, fontSize = 13.sp)
        }
        DecorativeIcon(R.drawable.ic_interrupter_chevron, palette.textTertiary, size = 18.dp)
    }
}

@Composable
private fun StatusBadge(isOn: Boolean) {
    val palette = SleepGuardTheme.palette
    Row(
        Modifier.background(palette.accent.copy(alpha = 0.2f), CircleShape)
            .border(1.dp, palette.accent, CircleShape)
            .padding(horizontal = 10.dp, vertical = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        Box(Modifier.size(6.dp).background(palette.accent, CircleShape))
        Text(
            stringResource(if (isOn) R.string.interrupter_sound_enabled else R.string.interrupter_sound_disabled),
            color = palette.accent,
            fontSize = 12.sp
        )
    }
}

/** SAVE, filled, as under SleepGuard's sheets. */
@Composable
internal fun SaveButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val palette = SleepGuardTheme.palette
    Box(
        modifier.fillMaxWidth()
            .height(56.dp)
            .background(palette.bgCard, CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            stringResource(R.string.interrupter_save),
            color = palette.textPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
    }
}
