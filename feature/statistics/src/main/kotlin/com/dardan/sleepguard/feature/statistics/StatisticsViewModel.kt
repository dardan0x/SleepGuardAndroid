package com.dardan.sleepguard.feature.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import com.dardan.sleepguard.core.domain.port.ProfileStore
import com.dardan.sleepguard.core.domain.profile.ProfilePrompt
import com.dardan.sleepguard.core.domain.profile.SleepProfile
import com.dardan.sleepguard.core.domain.rules.NightDashboard
import com.dardan.sleepguard.core.domain.rules.NightDay
import com.dardan.sleepguard.core.domain.rules.SaveRules
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import java.time.Clock
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * The dashboard, live: rebuilt from every list of nights, on [clock]'s time and zone; and the
 * profile prompt above it when SleepCore's [ProfilePrompt] says so. Its chance is drawn once from
 * [random] for this ViewModel, which the tab keeps, so the card doesn't come and go as the
 * screen redraws (as on iOS, once per appearance).
 */
public class StatisticsViewModel(
    // Plain reads: the ports themselves (domain-layer.md).
    nights: NightRepository,
    private val clock: Clock,
    profiles: ProfileStore,
    private val preferences: PreferencesStore,
    random: Random,
    /** A full night is one long enough to save. */
    private val saveRules: SaveRules = SaveRules.Standard
) : ViewModel() {
    private val roll = random.nextDouble()
    private val coin = random.nextBoolean()
    private val promptDismissed = MutableStateFlow(false)

    public val uiState: StateFlow<StatisticsUiState> =
        combine(nights.observeSummaries(), profiles.observe(), preferences.observe(), promptDismissed, ::stateOf)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(KEEP_ALIVE_MS), StatisticsUiState.Loading)

    /**
     * Hides the card now and counts the dismissal, which halves its chance next time. If the count
     * can't be stored, the card comes back: dismissing it again tries again.
     */
    public fun onProfilePromptDismissed() {
        promptDismissed.value = true
        viewModelScope.launch {
            suspendRunCatching {
                preferences.update {
                    it.copy(
                        profilePromptDismissCount =
                            it.profilePromptDismissCount + 1
                    )
                }
            }
                .onFailure { promptDismissed.value = false }
        }
    }

    private fun stateOf(
        nights: List<NightSummary>,
        profile: SleepProfile,
        stored: SleepPreferences,
        dismissed: Boolean
    ): StatisticsUiState {
        val now = clock.instant()
        val dashboard = NightDashboard.make(nights, now, clock.zone) ?: return StatisticsUiState.Empty
        return StatisticsUiState.Loaded(
            dashboard = dashboard,
            week = dashboard.week(now, clock.zone),
            chartDays = NightDay.days(dashboard.recent, clock.zone),
            zone = clock.zone,
            showsProfilePrompt = !dismissed && ProfilePrompt.shouldShow(
                fullNights = nights.count { saveRules.isLongEnough(it.duration) },
                completion = profile.completion,
                dismissCount = stored.profilePromptDismissCount,
                roll = roll,
                coin = coin
            )
        )
    }
}

/** Keeps the nights observed across a configuration change (presentation-layer.md). */
internal const val KEEP_ALIVE_MS = 5_000L
