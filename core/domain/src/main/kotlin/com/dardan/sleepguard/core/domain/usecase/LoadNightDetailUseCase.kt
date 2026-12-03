package com.dardan.sleepguard.core.domain.usecase

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightEpisode
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.rules.SleepScoreConfig
import com.dardan.sleepguard.core.domain.rules.displayableEpisodes
import com.dardan.sleepguard.core.domain.rules.summary

/** Everything the night detail screen shows. */
public data class NightDetail(
    val night: Night,
    val summary: NightSummary,
    /** Displayable snoring episodes, in time order. */
    val episodes: List<NightEpisode>
)

/**
 * Opens a night for the detail screen. A use case because it applies the night
 * rules (score, episodes) to what the repository returns. A query: it never writes.
 */
public class LoadNightDetailUseCase(
    private val nights: NightRepository,
    private val scoreConfig: SleepScoreConfig = SleepScoreConfig.Default
) {
    public suspend operator fun invoke(id: NightId): NightDetail {
        val night = nights.night(id)
        return NightDetail(night = night, summary = night.summary(scoreConfig), episodes = night.displayableEpisodes)
    }
}
