package com.dardan.sleepguard.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.PillPicker
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.domain.detection.DetectionSensitivity
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.domain.settings.StorageLimits

/**
 * What Settings asks for. The app maps [onOpenSystemSettings], [onOpenBatterySettings] and
 * [onOpenProfile]; the rest go to the ViewModel.
 */
internal class SettingsActions(
    val onSensitivitySelected: (DetectionSensitivity) -> Unit,
    val onSleepTalkingChanged: (Boolean) -> Unit,
    val onLimitStorageChanged: (Boolean) -> Unit,
    val onStorageLimitSelected: (Int) -> Unit,
    val onLimitDaysChanged: (Boolean) -> Unit,
    val onMaxDaysSelected: (Int) -> Unit,
    val onHealthSettingChanged: (HealthSetting, Boolean) -> Unit,
    val onOpenSystemSettings: () -> Unit,
    val onOpenBatterySettings: () -> Unit,
    val onOpenProfile: () -> Unit,
    val onBriefingChanged: (Boolean) -> Unit,
    val onDeleteAllRequested: () -> Unit,
    val onAlertConfirmed: () -> Unit,
    val onAlertDismissed: () -> Unit,
    /** Debug builds only: the Debug Config screen; `null` hides its row. */
    val onOpenDebugConfig: (() -> Unit)? = null
)

/** The settings, section by section (iOS's order), or loading; and the alert that is due. */
@Composable
internal fun SettingsScreen(state: SettingsUiState, version: String, actions: SettingsActions) {
    Column(Modifier.fillMaxSize()) {
        Text(
            stringResource(R.string.settings_title),
            color = SleepGuardTheme.palette.textPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = Spacing.m, vertical = Spacing.s).semantics { heading() }
        )
        when (val content = state.content) {
            SettingsUiState.Content.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            is SettingsUiState.Content.Loaded -> Column(
                Modifier.verticalScroll(rememberScrollState()).padding(Spacing.m),
                verticalArrangement = Arrangement.spacedBy(Spacing.xl)
            ) {
                PermissionsSection(state.access, actions)
                DetectionSection(content.preferences, actions)
                SettingsCard(stringResource(R.string.settings_section_profile)) {
                    SettingsLinkRow(stringResource(R.string.settings_profile), actions.onOpenProfile)
                    if (state.hasBriefing) {
                        SettingsToggleRow(
                            stringResource(R.string.settings_briefing),
                            content.preferences.briefingEnabled,
                            actions.onBriefingChanged,
                            stringResource(R.string.settings_briefing_description)
                        )
                    }
                }
                StorageSection(content.preferences, actions)
                DataSection(content.preferences.takeIf { state.hasHealth }, actions)
                SettingsCard(stringResource(R.string.settings_section_about)) {
                    SettingsValueRow(
                        stringResource(R.string.settings_version),
                        version,
                        SleepGuardTheme.palette.textTertiary
                    )
                    actions.onOpenDebugConfig?.let {
                        SettingsLinkRow(stringResource(R.string.settings_debug_config), it)
                    }
                }
            }
        }
    }
    state.alert?.let { SettingsAlertDialog(it, actions) }
}

@Composable
private fun DetectionSection(preferences: SleepPreferences, actions: SettingsActions) {
    SettingsCard(stringResource(R.string.settings_section_detection)) {
        SettingsRow(stringResource(R.string.settings_sensitivity))
        PillPicker(
            options = SENSITIVITIES.map { stringResource(it.label) },
            selected = SENSITIVITIES.indexOf(preferences.sensitivity),
            onSelect = { actions.onSensitivitySelected(SENSITIVITIES[it]) },
            modifier = Modifier.padding(bottom = Spacing.s)
        )
        SettingsToggleRow(
            stringResource(R.string.settings_detect_sleep_talking),
            preferences.detectSleepTalking,
            actions.onSleepTalkingChanged
        )
    }
}

@Composable
private fun StorageSection(preferences: SleepPreferences, actions: SettingsActions) {
    SettingsCard(stringResource(R.string.settings_section_storage)) {
        SettingsToggleRow(
            stringResource(R.string.settings_limit_storage),
            preferences.limitStorage,
            actions.onLimitStorageChanged,
            stringResource(R.string.settings_limit_storage_description)
        )
        if (preferences.limitStorage) {
            SettingsChoiceRow(
                stringResource(R.string.settings_storage_limit),
                StorageLimits.megabyteOptions,
                preferences.storageLimitMegabytes,
                { stringResource(R.string.settings_megabytes, it) },
                actions.onStorageLimitSelected
            )
        }
        SettingsToggleRow(
            stringResource(R.string.settings_limit_days),
            preferences.limitDays,
            actions.onLimitDaysChanged,
            stringResource(R.string.settings_limit_days_description)
        )
        if (preferences.limitDays) {
            SettingsChoiceRow(
                stringResource(R.string.settings_max_days),
                StorageLimits.dayOptions,
                preferences.maxDays,
                { pluralStringResource(R.plurals.settings_days, it, it) },
                actions.onMaxDaysSelected
            )
        }
    }
}

/** Delete all, after the Health switches when the app has Health Connect ([health] not `null`), as on iOS. */
@Composable
private fun DataSection(health: SleepPreferences?, actions: SettingsActions) {
    val palette = SleepGuardTheme.palette
    SettingsCard(stringResource(R.string.settings_section_data)) {
        if (health != null) {
            SettingsToggleRow(
                stringResource(R.string.settings_sync_health),
                health.syncToHealth,
                onChange = { actions.onHealthSettingChanged(HealthSetting.SYNC, it) }
            )
            SettingsToggleRow(
                stringResource(R.string.settings_enhanced_sleep_tracking),
                health.enhancedSleepTracking,
                onChange = { actions.onHealthSettingChanged(HealthSetting.ENHANCED_TRACKING, it) }
            )
        }
        SettingsRow(
            stringResource(R.string.settings_delete_all),
            Modifier.clickable(role = Role.Button, onClick = actions.onDeleteAllRequested),
            titleColor = palette.destructive
        )
    }
}

/** Low to high, as on iOS. */
private val SENSITIVITIES = listOf(DetectionSensitivity.LOW, DetectionSensitivity.MEDIUM, DetectionSensitivity.HIGH)

private val DetectionSensitivity.label: Int
    get() = when (this) {
        DetectionSensitivity.LOW -> R.string.settings_sensitivity_low
        DetectionSensitivity.MEDIUM -> R.string.settings_sensitivity_medium
        DetectionSensitivity.HIGH -> R.string.settings_sensitivity_high
    }
