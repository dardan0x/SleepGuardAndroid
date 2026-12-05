package com.dardan.sleepguard.core.domain.recording

import com.dardan.sleepguard.core.domain.detection.DetectionEngine.Message
import com.dardan.sleepguard.core.domain.interrupter.Melody
import com.dardan.sleepguard.core.domain.interrupter.SnoreInterrupterMode
import com.dardan.sleepguard.core.domain.port.AudioCapture
import com.dardan.sleepguard.core.domain.port.MelodyPlaybackException
import com.dardan.sleepguard.core.domain.port.MelodyPlayer
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import java.time.Clock
import kotlin.time.Duration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

/** What the Snore Interrupter plays tonight, and the clock its stops are timed by. */
public class InterrupterSetup(
    public val player: MelodyPlayer,
    public val mode: SnoreInterrupterMode,
    public val melody: Melody,
    public val clock: Clock
) {
    internal companion object {
        /**
         * Tonight's, from the stored preferences and the [recordings] kept: none without a
         * player (the brand's) or when it is off.
         */
        fun tonight(
            stored: SleepPreferences,
            newPlayer: (() -> MelodyPlayer)?,
            recordings: List<Melody>,
            clock: Clock
        ): InterrupterSetup? = newPlayer?.takeIf { stored.interrupterMode.isOn }?.let {
            InterrupterSetup(it(), stored.interrupterMode, Melody.resolve(stored.melodyId, recordings), clock)
        }
    }
}

/** The Snore Interrupter during a night, for the bedside clock. */
public data class InterrupterStatus(
    /** The melody playing now; `null` between plays. */
    val playing: Melody? = null,
    /** Muted for the rest of the night: nothing plays again. */
    val muted: Boolean = false
)

/**
 * The night's melody (SleepGuard's `SnoreInterrupterPlayer` and its session wiring): played when
 * detection asks, with the microphone paused first so the app doesn't hear itself; cut at the
 * mode's length; and every stop (its length, its file, detection, the user, the night ending)
 * reported to detection as [Message.MelodyDidStop], then the microphone resumed. Its timer runs
 * in the session's [scope]. Safe from any thread: a lock keeps a stop from interleaving with a
 * start, so the bedside clock's Stop and Mute call it directly.
 */
public class SnoreInterrupter internal constructor(
    private val setup: InterrupterSetup,
    private val capture: AudioCapture,
    private val scope: CoroutineScope,
    private val report: suspend (Message) -> Unit
) {
    private val lock = Mutex()
    private val current = MutableStateFlow(InterrupterStatus())

    @Volatile
    private var playing: Job? = null

    public val status: StateFlow<InterrupterStatus> = current.asStateFlow()

    internal val isPlaying: Boolean get() = playing != null

    /** Detection asks for the melody: true when it started (not muted, not off, not already playing). */
    internal suspend fun play(): Boolean = lock.withLock {
        val idle = playing == null && !current.value.muted && setup.mode.isOn
        idle && start()
    }

    /** Stops the melody playing, if any (detection, or the user). */
    public suspend fun stop() {
        lock.withLock {
            val job = playing ?: return@withLock
            playing = null
            job.cancel()
            finish()
        }
    }

    /** Nothing plays for the rest of the night. */
    public suspend fun mute() {
        current.update { it.copy(muted = true) }
        stop()
    }

    /** The night is over: stops the melody and frees the player. */
    internal suspend fun release() {
        stop()
        setup.player.release()
    }

    private suspend fun start(): Boolean {
        capture.pause()
        try {
            setup.player.start(setup.melody, setup.mode.loops)
        } catch (_: MelodyPlaybackException) {
            capture.resume()
            return false
        }
        current.update { it.copy(playing = setup.melody) }
        playing = scope.launch {
            withTimeoutOrNull(setup.mode.playDuration ?: Duration.INFINITE) { setup.player.awaitEnd() }
            val self = coroutineContext.job
            lock.withLock {
                if (playing === self) {
                    playing = null
                    finish()
                }
            }
        }
        return true
    }

    private suspend fun finish() {
        current.update { it.copy(playing = null) }
        setup.player.stop()
        capture.resume()
        report(Message.MelodyDidStop(setup.clock.instant()))
    }
}
