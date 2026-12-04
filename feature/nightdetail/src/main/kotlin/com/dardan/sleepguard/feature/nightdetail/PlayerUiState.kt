package com.dardan.sleepguard.feature.nightdetail

import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import java.time.Instant
import kotlin.time.Duration

/** What the player sheet shows. */
public sealed interface PlayerUiState {
    public data object Loading : PlayerUiState

    /** The night or the event is gone. */
    public data object NotFound : PlayerUiState

    public data class Loaded(
        /** The event the sheet was opened on: it names the sheet. */
        val kind: SoundCategory,
        /** The events in play order: a snoring episode's events, or one event. */
        val clips: List<PlayerClip>,
        val playback: Playback
    ) : PlayerUiState

    /** Where playback is; times are over every clip. */
    public data class Playback(
        val index: Int = 0,
        val audio: Audio = Audio.LOADING,
        val isPlaying: Boolean = false,
        val currentTime: Duration = Duration.ZERO,
        val totalDuration: Duration = Duration.ZERO,
        /** The current clip's bars, 0..1. */
        val waveform: List<Float> = emptyList(),
        val isLoadingWaveform: Boolean = false,
        val isEnhanced: Boolean = true
    )

    public enum class Audio {
        /** The current clip is being opened. */
        LOADING,

        READY,

        /** The event has no clip, or it can't be read. */
        NONE
    }
}

/** One event in the player's list. */
public data class PlayerClip(
    val id: NightEventId,
    val start: Instant,
    val duration: Duration,
    val category: SoundCategory,
    val intensity: SnoreIntensity
)
