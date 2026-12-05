package com.dardan.sleepguard.core.domain.recording

import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import com.dardan.sleepguard.core.domain.interrupter.InterrupterSounds
import com.dardan.sleepguard.core.domain.interrupter.Melody
import com.dardan.sleepguard.core.domain.port.AudioCapture
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore
import java.time.Clock
import java.time.Instant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first

/**
 * Builds tonight's [RecordingSession] with the settings stored when it starts recording: the
 * detection settings, and the Snore Interrupter where the brand has its [sounds] and it is on.
 */
internal class NightSessions(
    private val newCapture: () -> AudioCapture,
    private val checkpoints: RecordingCheckpointStore,
    private val dispatcher: CoroutineDispatcher,
    private val clock: Clock,
    private val preferences: PreferencesStore,
    private val sounds: InterrupterSounds?
) {
    suspend fun open(scope: CoroutineScope, start: Instant): RecordingSession {
        val stored = preferences.observe().first()
        val recordings = if (stored.interrupterMode.isOn) recordings() else emptyList()
        return RecordingSession(
            newCapture(),
            scope,
            dispatcher,
            start,
            RecordingSettings(stored.sensitivity, stored.detectSleepTalking),
            checkpoints,
            interrupterSetup = InterrupterSetup.tonight(stored, sounds?.newPlayer, recordings, clock)
        )
    }

    /** One's own recordings; unreadable, the night still records and plays the default melody. */
    private suspend fun recordings(): List<Melody> =
        sounds?.let { suspendRunCatching { it.recordings.observe().first() }.getOrNull() }.orEmpty()
}
