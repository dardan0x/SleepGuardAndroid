package com.dardan.sleepguard.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.settings.SleepPreferences

private val noActions = SettingsActions({}, {}, {}, {}, {}, {}, { _, _ -> }, {}, {}, {}, {}, {}, {}, {})

private val loaded =
    SettingsUiState(
        SettingsUiState.Content.Loaded(SleepPreferences()),
        access = SettingsAccess(microphone = true, batteryUnrestricted = true),
        hasHealth = true
    )

@Composable
private fun PreviewFrame(state: SettingsUiState) {
    SleepGuardTheme(SleepGuardPalette) {
        Box(Modifier.background(SleepGuardTheme.palette.bgPrimary)) {
            SettingsScreen(state, "1.0.0", noActions)
        }
    }
}

@Preview
@Composable
private fun LoadingPreview() = PreviewFrame(SettingsUiState(SettingsUiState.Content.Loading))

@Preview(heightDp = 1100)
@Composable
private fun LoadedPreview() = PreviewFrame(loaded)

@Preview(heightDp = 900)
@Composable
private fun LimitsOffMicrophoneDeniedPreview() = PreviewFrame(
    SettingsUiState(
        SettingsUiState.Content.Loaded(SleepPreferences(limitStorage = false, limitDays = false)),
        access = SettingsAccess(microphone = false, batteryUnrestricted = false)
    )
)

@Preview
@Composable
private fun ConfirmDeleteAllPreview() = PreviewFrame(loaded.copy(alert = SettingsAlert.ConfirmDeleteAll))

@Preview
@Composable
private fun ConfirmLowerLimitPreview() = PreviewFrame(loaded.copy(alert = SettingsAlert.ConfirmStorageLimit(100)))
