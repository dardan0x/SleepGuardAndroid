package com.dardan.sleepguard.core.domain.usecase

import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.port.HealthStore
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore
import com.dardan.sleepguard.core.domain.rules.SaveRules
import com.dardan.sleepguard.core.domain.rules.SleepScore
import com.dardan.sleepguard.core.domain.rules.SleepScoreConfig
import com.dardan.sleepguard.core.domain.rules.summary
import kotlinx.coroutines.flow.first

/**
 * Saves a finished night with the summary lists show, clears its checkpoint, then writes it to
 * the [health] store when the user syncs to it. A use case because it applies two policies: a
 * night shorter than [SaveRules] is refused, and the summary (score, snoring time, events) is
 * computed once, here, and stored with the version of the formula and config that computed it.
 *
 * Order (SleepGuard's `SessionCommitter`): the checkpoint is cleared only after the save
 * succeeded, and the health store is written only after both, so a failure there never undoes
 * the save; it is reported as [Result.SAVED_NOT_IN_HEALTH].
 */
public class CommitNightUseCase(
    private val nights: NightRepository,
    private val checkpoints: RecordingCheckpointStore,
    private val preferences: PreferencesStore,
    /** `null` in a brand without a health store. */
    private val health: HealthStore?,
    private val saveRules: SaveRules = SaveRules.Standard,
    private val scoreConfig: SleepScoreConfig = SleepScoreConfig.Default
) {
    /** What happened, when the caller can act on it. */
    public enum class Result {
        SAVED,

        /** Saved, but the health store refused it or couldn't be reached. */
        SAVED_NOT_IN_HEALTH,
        TOO_SHORT
    }

    public suspend operator fun invoke(night: Night): Result {
        if (!saveRules.isLongEnough(night.duration)) return Result.TOO_SHORT
        val summary = night.summary(scoreConfig)
        nights.save(night, summary, SleepScore.cacheVersion(scoreConfig))
        checkpoints.clear()
        return if (writeToHealth(night, summary)) Result.SAVED else Result.SAVED_NOT_IN_HEALTH
    }

    /** False only when the night should be in the health store and isn't. */
    private suspend fun writeToHealth(night: Night, summary: NightSummary): Boolean {
        val store = health ?: return true
        return suspendRunCatching {
            // Access taken back in the system's settings: nothing to write, as on iOS.
            if (preferences.observe().first().syncToHealth && store.canWrite()) store.write(night, summary)
        }.isSuccess
    }
}
