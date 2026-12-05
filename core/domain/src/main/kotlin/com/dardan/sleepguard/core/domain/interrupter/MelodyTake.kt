package com.dardan.sleepguard.core.domain.interrupter

/**
 * A sound just recorded and not yet kept: the recorder's file, by name, beside the kept
 * recordings. [CustomMelodyStore][com.dardan.sleepguard.core.domain.port.CustomMelodyStore]
 * keeps it under a name; until then it plays back as [sound].
 */
public data class MelodyTake(val filename: String) {
    /** The take as the player plays a recording: not kept, so it has no id of its own yet. */
    val sound: Melody get() = Melody(id = UNKEPT_ID, filename = filename, customName = "")

    private companion object {
        /** Below every built-in's and recording's id. */
        const val UNKEPT_ID = 0
    }
}
