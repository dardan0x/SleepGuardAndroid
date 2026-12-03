package com.dardan.sleepguard.core.domain.usecase

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore
import com.dardan.sleepguard.core.domain.rules.SaveRules
import com.dardan.sleepguard.core.domain.rules.SleepScore
import com.dardan.sleepguard.core.domain.rules.SleepScoreConfig
import com.dardan.sleepguard.core.domain.rules.summary

/**
 * Saves a finished night with the summary lists show, then clears its checkpoint.
 * A use case because it applies two policies: a night shorter than [SaveRules] is
 * refused, and the summary (score, snoring time, events) is computed once, here, and
 * stored with the version of the formula and config that computed it. The checkpoint
 * is cleared only after the save succeeded.
 */
public class CommitNightUseCase(
    private val nights: NightRepository,
    private val checkpoints: RecordingCheckpointStore,
    private val saveRules: SaveRules = SaveRules.Standard,
    private val scoreConfig: SleepScoreConfig = SleepScoreConfig.Default
) {
    /** What happened, when the caller can act on it. */
    public enum class Result { SAVED, TOO_SHORT }

    public suspend operator fun invoke(night: Night): Result {
        if (!saveRules.isLongEnough(night.duration)) return Result.TOO_SHORT
        nights.save(night, night.summary(scoreConfig), SleepScore.cacheVersion(scoreConfig))
        checkpoints.clear()
        return Result.SAVED
    }
}
