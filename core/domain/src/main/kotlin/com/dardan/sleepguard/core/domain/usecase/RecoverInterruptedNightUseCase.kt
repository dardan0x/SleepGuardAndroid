package com.dardan.sleepguard.core.domain.usecase

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore

/**
 * At launch: a night the app didn't get to finish (a crash, a kill, a dead battery), to
 * offer for Save or Discard. A use case because it applies the iOS app's rule: only a
 * night with events is worth offering; one without is cleared silently (it has no clips).
 */
public class RecoverInterruptedNightUseCase(private val checkpoints: RecordingCheckpointStore) {
    /**
     * The night to offer, or `null`. Its checkpoint stays until that night is saved or
     * discarded, so a second crash still finds it.
     */
    public suspend operator fun invoke(): Night? {
        val night = checkpoints.load()
        if (night != null && night.events.isEmpty()) checkpoints.clear()
        return night?.takeIf { it.events.isNotEmpty() }
    }
}
