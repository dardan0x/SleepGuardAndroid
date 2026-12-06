package com.dardan.sleepguard.core.domain.config

/**
 * A feature that remote config can switch off (iOS's `FeatureFlag`). [key] names it in the
 * `feature_flags` JSON. Every flag is on until a value says otherwise, so the app works offline
 * and before the first fetch.
 */
public enum class FeatureFlag(public val key: String) {
    SNORING_DETECTION("snoringDetection"),
    SLEEP_SCORE("sleepScore"),
    TRENDS("trends"),
    CALENDAR("calendar"),

    /** Keeps iOS's original key, so the console's existing value still applies. */
    SNORE_INTERRUPTER("soothingMelody"),
    HEALTH_SYNC("healthSync"),
    WATCH_APP("watchApp"),
    LIFESTYLE_LOGGING("lifestyleLogging"),
    SLEEP_BRIEFING("sleepBriefing"),
    AUDIO_CLIPS("audioClips"),
    PDF_REPORT("pdfReport"),
    ENHANCED_SLEEP_TRACKING("enhancedSleepTracking"),
    SLEEP_TALKING_DETECTION("sleepTalkingDetection"),
    NOTIFICATIONS("notifications");

    /** The value without a remote one (iOS: every flag on). */
    public val defaultValue: Boolean get() = true
}
