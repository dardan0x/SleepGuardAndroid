package com.dardan.sleepguard.feature.debugconfig

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.config.AppTab
import com.dardan.sleepguard.core.domain.config.ConfigOverrides
import com.dardan.sleepguard.core.domain.config.FeatureFlag
import com.dardan.sleepguard.core.domain.config.LearnTab
import com.dardan.sleepguard.core.domain.config.TabSetting
import com.dardan.sleepguard.core.domain.config.UpdateGate
import com.dardan.sleepguard.core.domain.port.ConfigOverrideStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Debug builds only (iOS's `DebugConfigView`): local values in place of remote config's, kept until
 * reset. [config] is the config in effect, these overrides included; each change applies at once.
 */
public class DebugConfigViewModel(config: Flow<AppConfig>, private val overrides: ConfigOverrideStore) : ViewModel() {
    private val failed = MutableStateFlow(false)

    public val uiState: StateFlow<DebugConfigUiState> =
        combine(config, overrides.observe(), failed) { config, overridden, failed ->
            if (failed) DebugConfigUiState.Error else loaded(config, overridden)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(KEEP_ALIVE_MS), DebugConfigUiState.Loading)

    public fun onFlagChanged(flag: FeatureFlag, isEnabled: Boolean): Unit =
        change { it.copy(flags = it.flags + (flag to isEnabled)) }

    public fun onTabVisibleChanged(tab: AppTab, isVisible: Boolean): Unit = changeTabs { tabs ->
        tabs.map { if (it.tab == tab) it.copy(isVisible = isVisible) else it }
    }

    /** iOS's stepper: 0 to 10. */
    public fun onTabOrderChanged(tab: AppTab, order: Int): Unit = changeTabs { tabs ->
        tabs.map { if (it.tab == tab) it.copy(order = order.coerceIn(ORDERS)) else it }
    }

    /** A blank page is none ("No content available."); the order is iOS's stepper's, 0 to 10. */
    public fun onLearnChanged(learn: LearnTab): Unit =
        change { it.copy(learn = learn.copy(url = learn.url?.ifBlank { null }, order = learn.order.coerceIn(ORDERS))) }

    /** iOS's Mock Soft Update: a recommended version above every build. */
    public fun onMockRecommendedUpdate(): Unit = change { it.copy(updateGate = UpdateGate(NO_GATE, MOCK_VERSION)) }

    /** iOS's Mock Hard Update: a minimum version above every build. */
    public fun onMockRequiredUpdate(): Unit = change { it.copy(updateGate = UpdateGate(MOCK_VERSION, MOCK_VERSION)) }

    public fun onClearUpdateGate(): Unit = change { it.copy(updateGate = null) }

    public fun onResetAll(): Unit = change { ConfigOverrides.NONE }

    /** After an error: show the values again. */
    public fun onRetry() {
        failed.value = false
    }

    private fun changeTabs(transform: (List<TabSetting>) -> List<TabSetting>) {
        val loaded = uiState.value as? DebugConfigUiState.Loaded ?: return
        change { it.copy(tabs = transform(loaded.tabs)) }
    }

    private fun change(transform: (ConfigOverrides) -> ConfigOverrides) {
        viewModelScope.launch {
            suspendRunCatching { overrides.update(transform) }.onFailure { failed.value = true }
        }
    }

    private fun loaded(config: AppConfig, overridden: ConfigOverrides) = DebugConfigUiState.Loaded(
        flags = FeatureFlag.entries.map { it to config.isEnabled(it) },
        tabs = config.tabs.filter { it.tab != AppTab.LEARN }.sortedBy { it.order },
        learn = config.learn ?: LearnTab(isVisible = false, url = null),
        updateGate = config.updateGate,
        hasOverrides = overridden != ConfigOverrides.NONE
    )

    private companion object {
        const val KEEP_ALIVE_MS = 5_000L
        const val NO_GATE = "0.0.0"
        const val MOCK_VERSION = "99.0.0"
        val ORDERS = 0..10
    }
}
