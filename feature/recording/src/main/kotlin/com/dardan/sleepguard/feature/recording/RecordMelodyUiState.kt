package com.dardan.sleepguard.feature.recording

import kotlin.time.Duration

/** The Record page: recording one's own sound, hearing it, and keeping it under a name. */
public data class RecordMelodyUiState(
    val phase: RecordPhase = RecordPhase.IDLE,
    /** How long the take is. */
    val length: Duration = Duration.ZERO,
    /** The take is playing back. */
    val isPlaying: Boolean = false,
    /** The microphone may be used; until then Record is off. */
    val canRecord: Boolean = false,
    /** The number in the name a kept take gets ("My Sound 3"); the screen names it. */
    val nameNumber: Int = 1,
    val problem: RecordProblem? = null,
    /** Kept: the page closes. */
    val saved: Boolean = false
)

public enum class RecordPhase { IDLE, RECORDING, RECORDED }

public enum class RecordProblem {
    /** The microphone couldn't record. */
    NOT_RECORDED,

    /** The take couldn't be kept; it is still there to try again. */
    NOT_SAVED
}
