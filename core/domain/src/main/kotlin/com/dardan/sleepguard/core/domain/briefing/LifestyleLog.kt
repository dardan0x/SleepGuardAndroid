package com.dardan.sleepguard.core.domain.briefing

import java.time.Instant

/** An answer to the briefing's survey (SleepCore's `LifestyleChip`). [stored] is iOS's raw value. */
public enum class LifestyleChip(public val stored: String) {
    // After a better night.
    EXERCISED("exercised"),
    LESS_CAFFEINE("lessCaffeine"),
    NO_ALCOHOL("noAlcohol"),
    SLEPT_EARLIER("sleptEarlier"),
    LESS_STRESS("lessStress"),

    // After a worse night.
    LATE_CAFFEINE("lateCaffeine"),
    ALCOHOL("alcohol"),
    STRESSFUL_DAY("stressfulDay"),
    LATE_MEAL("lateMeal"),
    SCREENS_IN_BED("screensInBed");

    public companion object {
        public val positive: List<LifestyleChip> =
            listOf(EXERCISED, LESS_CAFFEINE, NO_ALCOHOL, SLEPT_EARLIER, LESS_STRESS)
        public val negative: List<LifestyleChip> =
            listOf(LATE_CAFFEINE, ALCOHOL, STRESSFUL_DAY, LATE_MEAL, SCREENS_IN_BED)
    }
}

/**
 * What someone said about a night in the survey (SleepCore's `LifestyleLog`). A night with a log
 * isn't asked again. [night] is the night's start.
 */
public data class LifestyleLog(val night: Instant, val chips: Set<LifestyleChip>) {
    // SleepGuard's stored flags. Only six chips have one; the other positive chips are in [chips] alone.
    val hadCaffeineLate: Boolean get() = LifestyleChip.LATE_CAFFEINE in chips
    val hadAlcohol: Boolean get() = LifestyleChip.ALCOHOL in chips
    val exercised: Boolean get() = LifestyleChip.EXERCISED in chips
    val stressfulDay: Boolean get() = LifestyleChip.STRESSFUL_DAY in chips
    val lateMeal: Boolean get() = LifestyleChip.LATE_MEAL in chips
    val screenBeforeBed: Boolean get() = LifestyleChip.SCREENS_IN_BED in chips
}
