package com.dardan.sleepguard.core.domain.interrupter

import com.dardan.sleepguard.core.domain.port.CustomMelodyStore
import com.dardan.sleepguard.core.domain.port.MelodyPlayer
import com.dardan.sleepguard.core.domain.port.MelodyRecorder

/**
 * What a brand with the Snore Interrupter plays and records: a player for a night or a
 * preview, a recorder for one's own sound, and the recordings kept. `null` in a brand without it.
 */
public class InterrupterSounds(
    public val newPlayer: () -> MelodyPlayer,
    public val newRecorder: () -> MelodyRecorder,
    public val recordings: CustomMelodyStore
)
