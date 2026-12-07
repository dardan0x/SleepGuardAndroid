package com.dardan.sleepguard.feature.debugconfig

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.config.FeatureFlag
import com.dardan.sleepguard.core.domain.config.LearnTab
import com.dardan.sleepguard.core.domain.config.TabSetting
import com.dardan.sleepguard.core.domain.config.UpdateGate

private val previewActions = DebugConfigActions({ _, _ -> }, { _, _ -> }, { _, _ -> }, {}, {}, {}, {}, {}, {})

@Composable
private fun PreviewFrame(state: DebugConfigUiState) = SleepGuardTheme(SleepGuardPalette) {
    Box(Modifier.background(SleepGuardTheme.palette.bgPrimary)) { DebugConfigScreen(state, "0.1.0", previewActions) }
}

@Preview
@Composable
private fun LoadedPreview() = PreviewFrame(
    DebugConfigUiState.Loaded(
        flags = FeatureFlag.entries.map { it to (it != FeatureFlag.TRENDS) },
        tabs = TabSetting.defaults.dropLast(1),
        learn = LearnTab(isVisible = true, url = "https://example.com/learn"),
        updateGate = UpdateGate("0.0.0", "99.0.0"),
        hasOverrides = true
    )
)

@Preview
@Composable
private fun ErrorPreview() = PreviewFrame(DebugConfigUiState.Error)
