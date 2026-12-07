package com.dardan.sleepguard.feature.debugconfig

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.domain.config.AppTab
import com.dardan.sleepguard.core.domain.config.FeatureFlag
import com.dardan.sleepguard.core.domain.config.LearnTab

/** What Debug Config asks for; all of it goes to the ViewModel. */
internal class DebugConfigActions(
    val onFlagChanged: (FeatureFlag, Boolean) -> Unit,
    val onTabVisibleChanged: (AppTab, Boolean) -> Unit,
    val onTabOrderChanged: (AppTab, Int) -> Unit,
    val onLearnChanged: (LearnTab) -> Unit,
    val onMockRecommendedUpdate: () -> Unit,
    val onMockRequiredUpdate: () -> Unit,
    val onClearUpdateGate: () -> Unit,
    val onResetAll: () -> Unit,
    val onRetry: () -> Unit
)

/** iOS's `DebugConfigView`: flags, tabs, Learn and the update gate, each change at once; then Reset All. */
@Composable
internal fun DebugConfigScreen(state: DebugConfigUiState, version: String, actions: DebugConfigActions) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            stringResource(R.string.debug_config_title),
            color = SleepGuardTheme.palette.textPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = Spacing.m, vertical = Spacing.s).semantics { heading() }
        )
        when (state) {
            DebugConfigUiState.Loading -> Box(Modifier.fillMaxWidth().padding(Spacing.xl), Alignment.Center) {
                CircularProgressIndicator()
            }

            DebugConfigUiState.Error -> Column(Modifier.padding(Spacing.m)) {
                Text(stringResource(R.string.debug_config_error), color = SleepGuardTheme.palette.textSecondary)
                DebugButton(stringResource(R.string.debug_config_retry), actions.onRetry)
            }

            is DebugConfigUiState.Loaded -> Column(
                Modifier.verticalScroll(rememberScrollState()).padding(Spacing.m),
                verticalArrangement = Arrangement.spacedBy(Spacing.xl)
            ) {
                DebugSection(stringResource(R.string.debug_config_flags)) {
                    state.flags.forEach { (flag, isEnabled) ->
                        DebugToggleRow(flag.key, isEnabled) { actions.onFlagChanged(flag, it) }
                    }
                }
                DebugSection(stringResource(R.string.debug_config_tabs)) {
                    state.tabs.forEach { setting ->
                        DebugToggleRow(setting.tab.name, setting.isVisible) {
                            actions.onTabVisibleChanged(setting.tab, it)
                        }
                        DebugOrderRow(setting.order) { actions.onTabOrderChanged(setting.tab, it) }
                    }
                }
                LearnSection(state.learn, actions.onLearnChanged)
                UpdateGateSection(state, version, actions)
                DebugButton(
                    stringResource(R.string.debug_config_reset),
                    actions.onResetAll,
                    destructive = true,
                    enabled = state.hasOverrides
                )
            }
        }
    }
}

/** The page is typed, then applied; visibility and order apply at once. */
@Composable
private fun LearnSection(learn: LearnTab, onChange: (LearnTab) -> Unit) {
    var url by rememberSaveable(learn.url) { mutableStateOf(learn.url.orEmpty()) }
    DebugSection(stringResource(R.string.debug_config_learn)) {
        DebugToggleRow(stringResource(R.string.debug_config_learn_visible), learn.isVisible) {
            onChange(learn.copy(isVisible = it))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text(stringResource(R.string.debug_config_learn_url)) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { onChange(learn.copy(url = url)) }) {
                Text(stringResource(R.string.debug_config_apply), color = SleepGuardTheme.palette.accent)
            }
        }
        DebugOrderRow(learn.order) { onChange(learn.copy(order = it)) }
    }
}

@Composable
private fun UpdateGateSection(state: DebugConfigUiState.Loaded, version: String, actions: DebugConfigActions) {
    DebugSection(stringResource(R.string.debug_config_update_gate)) {
        Text(
            stringResource(
                R.string.debug_config_update_gate_hint,
                version,
                state.updateGate.minimumVersion,
                state.updateGate.recommendedVersion
            ),
            color = SleepGuardTheme.palette.textTertiary,
            fontSize = 13.sp,
            modifier = Modifier.padding(vertical = Spacing.s)
        )
        DebugButton(stringResource(R.string.debug_config_mock_recommended), actions.onMockRecommendedUpdate)
        DebugButton(stringResource(R.string.debug_config_mock_required), actions.onMockRequiredUpdate)
        DebugButton(stringResource(R.string.debug_config_clear_update_gate), actions.onClearUpdateGate)
    }
}
