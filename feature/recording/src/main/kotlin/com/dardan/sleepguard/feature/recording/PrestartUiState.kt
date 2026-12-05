package com.dardan.sleepguard.feature.recording

import com.dardan.sleepguard.core.domain.interrupter.Melody
import com.dardan.sleepguard.core.domain.interrupter.SnoreInterrupterMode

/** The prestart: the delay, Start's checks, and the Snore Interrupter where the brand has it. */
public data class PrestartUiState(
    val delayMinutes: Int = 0,
    /** The screen asks the system for the permissions, then reports back. */
    val requestingPermissions: Boolean = false,
    val alert: PrestartAlert? = null,
    /** The system may stop the app in the background to save battery: a tip offers its settings. */
    val batteryRestricted: Boolean = false,
    /** Set once everything is in place: the app starts the night with this delay. */
    val startWithDelay: Int? = null,
    /** The Snore Interrupter's row and sheet; `null` in a brand without it. */
    val interrupter: InterrupterUiState? = null
)

/** The Snore Interrupter's stored choice, one's own recordings, and its settings sheet while it is open. */
public data class InterrupterUiState(
    val mode: SnoreInterrupterMode = SnoreInterrupterMode.NEVER,
    val melodyId: Int = Melody.DEFAULT_ID,
    /** One's own recordings, oldest first: the picker lists them before the built-ins. */
    val recordings: List<Melody> = emptyList(),
    /** The open sheet's choices, kept on Save; `null` while it is closed. */
    val editing: InterrupterDraft? = null
)

/** The settings sheet's choices before Save, and the sound picker and Record page over it. */
public data class InterrupterDraft(
    val mode: SnoreInterrupterMode,
    val melodyId: Int,
    /** The sound picker is open. */
    val choosingSound: Boolean = false,
    /** The melody the picker is previewing now. */
    val previewingId: Int? = null,
    /** The Record page is open over the picker. */
    val recordingSound: Boolean = false
)

public enum class PrestartAlert {
    /** Not allowed: open Settings, or cancel. */
    MICROPHONE,

    /** Not charging: start anyway, or cancel. */
    CHARGING
}
