package com.dardan.sleepguard.core.domain.usecase

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.port.HealthStore
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import com.dardan.sleepguard.core.domain.rules.SleepScore
import com.dardan.sleepguard.core.domain.rules.SleepScoreConfig
import com.dardan.sleepguard.core.domain.rules.summary
import kotlinx.coroutines.flow.first

/**
 * Adds the sleep stages a wearable stored in the [health] store to a saved night, and saves the
 * night rescored. A use case because it coordinates three ports under a policy (SleepGuard's
 * `enrichIfNeeded`): only with Enhanced Sleep Tracking on, and only for a night without stages,
 * which asks each time it opens because a wearable's data can arrive hours later.
 *
 * A failure while reading leaves the night as it was; a failure while saving leaves it stored
 * without stages, to be asked again next time. Neither half-writes: the save is one transaction.
 */
public class AddHealthStagesUseCase(
    private val nights: NightRepository,
    private val preferences: PreferencesStore,
    /** `null` in a brand without a health store: nothing is ever added. */
    private val health: HealthStore?,
    private val scoreConfig: SleepScoreConfig = SleepScoreConfig.Default
) {
    /** True when stages were added and the night saved with them. */
    public suspend operator fun invoke(night: Night): Boolean {
        val stages = if (asks(night)) health?.stages(night.start, night.end).orEmpty() else emptyList()
        if (stages.isEmpty()) return false
        val staged = night.copy(sleepStages = stages)
        nights.save(staged, staged.summary(scoreConfig), SleepScore.cacheVersion(scoreConfig))
        return true
    }

    private suspend fun asks(night: Night): Boolean =
        health != null && night.sleepStages.isEmpty() && preferences.observe().first().enhancedSleepTracking
}
