package com.dardan.sleepguard.feature.recording

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.interrupter.Melody
import com.dardan.sleepguard.core.domain.interrupter.SnoreInterrupterMode
import com.dardan.sleepguard.core.domain.recording.InterrupterStatus

private val previewActions = InterrupterActions({}, {}, {}, {}, {}, {}, {})
private val previewBedside = BedsideActions({}, {}, {}, {}, {}, {})

@Composable
private fun Frame(content: @Composable () -> Unit) {
    SleepGuardTheme(SleepGuardPalette) {
        Box(Modifier.background(SleepGuardTheme.palette.bgPrimary)) { content() }
    }
}

@Preview
@Composable
private fun InterrupterRowPreview() = Frame { InterrupterRow(SnoreInterrupterMode.FIFTEEN_SECONDS, onClick = {}) }

@Preview(heightDp = 900)
@Composable
private fun InterrupterSettingsPreview() = Frame {
    InterrupterSettings(InterrupterDraft(SnoreInterrupterMode.THIRTY_SECONDS, Melody.DEFAULT_ID), previewActions)
}

@Preview(heightDp = 1000)
@Composable
private fun MelodyPickerPreview() = Frame {
    MelodyPicker(
        InterrupterDraft(SnoreInterrupterMode.ALWAYS, 4, choosingSound = true, previewingId = 4),
        previewActions
    )
}

@Preview
@Composable
private fun BedsideMelodyBannerPreview() = Frame { MelodyControls(InterrupterStatus(), previewBedside) }

@Preview
@Composable
private fun BedsideMelodyPlayingPreview() = Frame {
    MelodyControls(InterrupterStatus(playing = Melody.resolve(8, emptyList())), previewBedside)
}
