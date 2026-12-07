package com.dardan.sleepguard.feature.briefing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.briefing.BriefingEngine
import com.dardan.sleepguard.core.domain.briefing.BriefingSchedule
import com.dardan.sleepguard.core.domain.briefing.LifestyleChip
import com.dardan.sleepguard.core.domain.briefing.LifestyleLog
import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.config.FeatureFlag
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.port.LifestyleLogStore
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import com.dardan.sleepguard.core.domain.port.ProfileStore
import java.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The morning briefing (iOS's `BriefingController`): once, when created, it checks whether the
 * briefing is on, here and in remote config ([FeatureFlag.SLEEP_BRIEFING]), and a new night is
 * waiting (SleepCore's [BriefingSchedule]), and builds it with [BriefingEngine] on [clock]'s time
 * and zone. The app keeps one for the Activity, so it is
 * prepared once per launch, as on iOS. Closing it, however it closes, marks it shown until the
 * next night.
 */
public class BriefingViewModel(
    private val nights: NightRepository,
    private val profiles: ProfileStore,
    private val logs: LifestyleLogStore,
    private val preferences: PreferencesStore,
    private val config: Flow<AppConfig>,
    private val clock: Clock
) : ViewModel() {
    private val state = MutableStateFlow<BriefingUiState>(BriefingUiState.Hidden)
    public val uiState: StateFlow<BriefingUiState> = state.asStateFlow()

    /** The night the briefing is about: a survey answer is kept under its start. */
    private var night: NightSummary? = null

    init {
        // A briefing nobody asked for: if what it reads can't be read, it simply doesn't open.
        viewModelScope.launch { suspendRunCatching { prepare() }.onSuccess { state.value = it } }
    }

    /** A survey answer: kept for the briefing's night, then the sheet closes. */
    public fun onChip(chip: LifestyleChip) {
        val about = night ?: return
        viewModelScope.launch {
            suspendRunCatching { logs.save(LifestyleLog(about.start, setOf(chip))) }
                .onSuccess { onClose() }
                .onFailure { state.update { (it as? BriefingUiState.Showing)?.copy(answerFailed = true) ?: it } }
        }
    }

    /**
     * Closed (Close, Skip, a swipe, or after an answer): not again until the next night. If that
     * can't be stored, it opens again at the next launch.
     */
    public fun onClose() {
        state.value = BriefingUiState.Hidden
        viewModelScope.launch {
            suspendRunCatching { preferences.update { it.copy(lastBriefingShown = clock.instant()) } }
        }
    }

    private suspend fun prepare(): BriefingUiState {
        val stored = preferences.observe().first()
        val all = nights.observeSummaries().first()
        val latest = all.maxByOrNull { it.start }
        val now = clock.instant()
        val due = stored.briefingEnabled &&
            config.first().isEnabled(FeatureFlag.SLEEP_BRIEFING) &&
            BriefingSchedule.isDue(latest, stored.lastBriefingShown, now, clock.zone)
        if (!due) return BriefingUiState.Hidden
        night = latest
        val briefing = BriefingEngine.make(all, profiles.observe().first(), logs.logs(), now, clock.zone)
        return BriefingUiState.Showing(briefing)
    }
}
