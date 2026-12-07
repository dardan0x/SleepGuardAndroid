package com.dardan.sleepguard.feature.debugconfig

import com.dardan.sleepguard.core.domain.config.FeatureFlag
import com.dardan.sleepguard.core.domain.config.LearnTab
import com.dardan.sleepguard.core.domain.config.TabSetting
import com.dardan.sleepguard.core.domain.config.UpdateGate

/** The Debug Config screen: the values in effect, overrides included. */
public sealed interface DebugConfigUiState {
    public data object Loading : DebugConfigUiState

    public data class Loaded(
        /** Every flag, in declaration order, with its value in effect. */
        val flags: List<Pair<FeatureFlag, Boolean>>,
        /** The tabs other than Learn, in their order. */
        val tabs: List<TabSetting>,
        /** Learn in effect; hidden and without a page when the brand has none. */
        val learn: LearnTab,
        val updateGate: UpdateGate,
        /** Something is overridden, so Reset All has something to do. */
        val hasOverrides: Boolean
    ) : DebugConfigUiState

    /** An override couldn't be saved; the values shown before still apply. */
    public data object Error : DebugConfigUiState
}
