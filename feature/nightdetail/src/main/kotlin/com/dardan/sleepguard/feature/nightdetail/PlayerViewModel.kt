package com.dardan.sleepguard.feature.nightdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.port.ClipPlayer
import com.dardan.sleepguard.core.domain.port.ClipWaveformSource
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.rules.SnoringEpisodes
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * The player sheet for one event row: loads the night, plays the row's events (a
 * snoring episode's, in order, or the one event) from [eventId], and frees the player
 * when the sheet goes. [player] is this sheet's own.
 */
public class PlayerViewModel(
    private val nightId: NightId,
    private val eventId: NightEventId,
    private val nights: NightRepository,
    private val player: ClipPlayer,
    private val waveforms: ClipWaveformSource
) : ViewModel() {
    private val state = MutableStateFlow<PlayerUiState>(PlayerUiState.Loading)
    public val uiState: StateFlow<PlayerUiState> = state.asStateFlow()
    private var playback: ClipPlayback? = null

    init {
        viewModelScope.launch {
            val night = suspendRunCatching { nights.night(nightId) }.getOrNull()
            val event = night?.events?.firstOrNull { it.id == eventId }
            if (night == null || event == null) {
                state.value = PlayerUiState.NotFound
                return@launch
            }
            val events = SnoringEpisodes.playbackEvents(event, night.events)
            val clips = events.map { PlayerClip(it.id, it.start, it.duration, it.category, it.intensity) }
            val started = ClipPlayback(events, events.indexOf(event), player, waveforms, viewModelScope)
            playback = started
            launch {
                started.state.map { PlayerUiState.Loaded(event.category, clips, it) }.collect { state.value = it }
            }
            started.start()
        }
    }

    public fun onTogglePlayback() {
        val playing = (state.value as? PlayerUiState.Loaded)?.playback?.isPlaying ?: return
        if (playing) playback?.pause() else playback?.play()
    }

    /** The app went to the background: stop where it is. */
    public fun onPause() {
        playback?.pause()
    }

    public fun onSelect(index: Int) {
        playback?.select(index)
    }

    public fun onSeek(progress: Double) {
        playback?.seekToProgress(progress)
    }

    /** Back or forward 15 s, as on iOS: a seek over every clip. */
    public fun onSkip(forward: Boolean) {
        val loaded = (state.value as? PlayerUiState.Loaded)?.playback ?: return
        if (loaded.totalDuration <= Duration.ZERO) return
        val target = loaded.currentTime + if (forward) SKIP else -SKIP
        onSeek(maxOf(target, Duration.ZERO) / loaded.totalDuration)
    }

    public fun onEnhancedChange(enhanced: Boolean) {
        playback?.isEnhanced = enhanced
    }

    override fun onCleared() {
        playback?.close() ?: player.release()
    }

    private companion object {
        val SKIP = 15.seconds
    }
}
