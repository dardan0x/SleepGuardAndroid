package com.dardan.sleepguard.core.domain.settings

import com.dardan.sleepguard.core.domain.detection.DetectionSensitivity
import com.dardan.sleepguard.core.domain.interrupter.Melody
import com.dardan.sleepguard.core.domain.interrupter.SnoreInterrupterMode
import com.dardan.sleepguard.core.domain.recording.RecordingDelay
import java.time.Instant

/**
 * The user's settings that the app has a feature for, with their defaults in one place
 * (SleepCore's `SleepPreferences`, plus SleepGuard's `enhancedSleepTracking`).
 */
public data class SleepPreferences(
    val sensitivity: DetectionSensitivity = DetectionSensitivity.MEDIUM,
    val detectSleepTalking: Boolean = false,
    val limitStorage: Boolean = true,
    val storageLimitMegabytes: Int = StorageLimits.DEFAULT_MEGABYTES,
    val limitDays: Boolean = true,
    val maxDays: Int = StorageLimits.DEFAULT_DAYS,
    /** The last start delay chosen, offered first on the next night. One of [RecordingDelay.options]. */
    val recordingDelayMinutes: Int = 0,
    /** The first-launch onboarding was finished. */
    val hasCompletedOnboarding: Boolean = false,
    /** Write each saved night to the health store (brands that have one). */
    val syncToHealth: Boolean = false,
    /** Read a wearable's sleep stages from the health store into the night (brands that have one). */
    val enhancedSleepTracking: Boolean = false,
    /** How long the Snore Interrupter plays (brands that have it). */
    val interrupterMode: SnoreInterrupterMode = SnoreInterrupterMode.NEVER,
    /** The Snore Interrupter's melody; [Melody.resolve] reads it, so a deleted one falls back. */
    val melodyId: Int = Melody.DEFAULT_ID,
    /** The profile editor was finished with Save Profile. */
    val hasCompletedProfile: Boolean = false,
    /** Each dismissal of the profile prompt halves its chance of coming back. */
    val profilePromptDismissCount: Int = 0,
    /** The morning briefing opens once per new night. */
    val briefingEnabled: Boolean = true,
    /** When the morning briefing was last closed (it shows once per new night). */
    val lastBriefingShown: Instant? = null,
    /** The recommended version whose update prompt was put off: it doesn't come back for that version. */
    val lastSoftUpdatePromptVersion: String? = null
) {
    init {
        require(recordingDelayMinutes in RecordingDelay.options) { "A delay is one of the options" }
        require(storageLimitMegabytes > 0) { "A storage limit is positive" }
        require(maxDays > 0) { "A day limit is positive" }
    }

    /** The day limit as the storage plan takes it: `null` when off. */
    val maxDaysLimit: Int? get() = maxDays.takeIf { limitDays }

    /** The size limit as the storage plan takes it: `null` when off. */
    val maxMegabytesLimit: Int? get() = storageLimitMegabytes.takeIf { limitStorage }
}

/** The storage settings' choices and defaults, the same in every app (SleepCore's `StorageLimits`). */
public object StorageLimits {
    public val megabyteOptions: List<Int> = listOf(100, 250, 500, 1000, 2000)
    public val dayOptions: List<Int> = listOf(7, 14, 30, 60, 90)
    public const val DEFAULT_MEGABYTES: Int = 500
    public const val DEFAULT_DAYS: Int = 30
}
