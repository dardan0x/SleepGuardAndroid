package com.dardan.sleepguard.feature.nightdetail

import com.dardan.sleepguard.core.domain.model.NightEvent
import com.dardan.sleepguard.core.domain.playback.ClipPlaylist
import com.dardan.sleepguard.core.domain.port.ClipPlaybackException
import com.dardan.sleepguard.core.domain.port.ClipPlayer
import com.dardan.sleepguard.core.domain.port.ClipWaveformSource
import com.dardan.sleepguard.feature.nightdetail.PlayerUiState.Audio
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Keeps a [ClipPlaylist] and a [ClipPlayer] in step, the iOS app's `PlayerViewModel`
 * rule for rule: the playlist decides what plays, the player makes it heard, and this
 * keeps position, auto-advance, seeking and interruptions together. Opening a clip
 * suspends, so a newer request cancels an older one. Main thread, in [scope].
 */
internal class ClipPlayback(
    events: List<NightEvent>,
    private val startIndex: Int,
    private val player: ClipPlayer,
    private val waveforms: ClipWaveformSource,
    private val scope: CoroutineScope
) {
    private val playlist = ClipPlaylist.of(events)
    private val current = MutableStateFlow(PlayerUiState.Playback(totalDuration = playlist.totalDuration))
    private var fileDuration = Duration.ZERO
    private var opening: Job? = null
    private var reading: Job? = null
    private var ticking: Job? = null

    val state: StateFlow<PlayerUiState.Playback> = current.asStateFlow()

    init {
        player.onInterruption = {
            tick()
            stopPlaying()
        }
    }

    /** Opens the starting clip and plays it when it has audio. */
    fun start() {
        playlist.select(startIndex)
        open(play = true)
    }

    fun play() {
        if (current.value.audio != Audio.READY) return
        val remaining = clipDuration - playlist.offset
        if (remaining <= Duration.ZERO) return clipFinished()
        player.play(playlist.offset, remaining, ::clipFinished)
        publish { copy(isPlaying = true) }
        ticking?.cancel()
        ticking = scope.launch {
            while (true) {
                delay(TICK)
                tick()
            }
        }
    }

    fun pause() {
        if (!current.value.isPlaying) return
        playlist.offset = minOf(player.position, clipDuration)
        player.pause()
        stopPlaying()
    }

    /** Plays the clip at [index] from its start. */
    fun select(index: Int) {
        val wasPlaying = current.value.isPlaying
        if (wasPlaying) pause()
        if (playlist.select(index)) {
            open(play = true)
        } else if (wasPlaying) {
            play()
        }
    }

    /** Moves to [progress] (0..1) of all clips, still playing if it was; past the end, the last clip's end. */
    fun seekToProgress(progress: Double) {
        if (playlist.totalDuration <= Duration.ZERO) return
        val wasPlaying = current.value.isPlaying
        if (wasPlaying) pause()
        val previous = playlist.index
        playlist.seekToProgress(progress)
        val atEnd = progress > 1
        val offset = playlist.offset
        val resume = wasPlaying && !atEnd
        if (playlist.index != previous) {
            open(play = resume, offset = if (atEnd) Duration.INFINITE else offset)
        } else {
            playlist.offset = if (atEnd) clipDuration else offset.coerceIn(Duration.ZERO, clipDuration)
            publish()
            if (resume) play()
        }
    }

    var isEnhanced: Boolean
        get() = current.value.isEnhanced
        set(value) {
            player.isEnhanced = value
            publish { copy(isEnhanced = value) }
        }

    /** Stops and frees the player (the sheet closed). */
    fun close() {
        if (current.value.isPlaying) playlist.offset = minOf(player.position, clipDuration)
        stopPlaying()
        opening?.cancel()
        reading?.cancel()
        player.release()
    }

    /** Reads the player's position into the playlist (every 0.1 s while playing). */
    private fun tick() {
        if (!current.value.isPlaying) return
        playlist.offset = minOf(player.position, clipDuration)
        publish()
    }

    /** The current clip, as long as its file allows. */
    private val clipDuration: Duration
        get() = playlist.current?.let { minOf(it.duration, fileDuration) } ?: fileDuration

    /** Opens the current clip, then sets [offset] (clamped) and plays if asked and it has audio. */
    private fun open(play: Boolean, offset: Duration = Duration.ZERO) {
        opening?.cancel()
        reading?.cancel()
        fileDuration = Duration.ZERO
        publish { copy(audio = Audio.LOADING, waveform = emptyList(), isLoadingWaveform = false) }
        val name = playlist.current?.fileName
        opening = scope.launch {
            val length = try {
                name?.let { player.load(it) }
            } catch (_: ClipPlaybackException) {
                null
            }
            fileDuration = length ?: Duration.ZERO
            playlist.offset = offset.coerceIn(Duration.ZERO, clipDuration)
            val ready = name != null && length != null
            publish { copy(audio = if (ready) Audio.READY else Audio.NONE, isLoadingWaveform = ready) }
            if (!ready) return@launch
            // The bars are read beside playback; a result for a clip no longer current is dropped.
            val index = playlist.index
            val clipLength = clipDuration
            reading = scope.launch {
                val bars = waveforms.waveform(name, clipLength)
                if (playlist.index == index) publish { copy(waveform = bars, isLoadingWaveform = false) }
            }
            if (play) play()
        }
    }

    private fun clipFinished() {
        stopPlaying()
        when (playlist.clipFinished()) {
            ClipPlaylist.AfterClip.PLAY_NEXT -> open(play = true)
            ClipPlaylist.AfterClip.STOP_AT_START -> open(play = false)
        }
    }

    private fun stopPlaying() {
        ticking?.cancel()
        ticking = null
        publish { copy(isPlaying = false) }
    }

    private fun publish(change: PlayerUiState.Playback.() -> PlayerUiState.Playback = { this }) {
        current.value = current.value.change().copy(index = playlist.index, currentTime = playlist.currentTime)
    }

    private companion object {
        val TICK = 100.milliseconds
    }
}
