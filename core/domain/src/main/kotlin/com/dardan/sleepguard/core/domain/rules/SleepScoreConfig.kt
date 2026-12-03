package com.dardan.sleepguard.core.domain.rules

/**
 * Tunable parameters of the sleep score. The defaults reproduce the formula
 * SleepGuard on iOS ships (SleepCore's `SleepScoreConfig`, formula version 2), so a
 * night scores the same on both platforms. The coefficients are product
 * heuristics, not a clinical measure; only the stage targets come from the literature.
 *
 * score = max(minScore, maxScore − snoring − events − intensity − sleepTalking − stages − shortSleep − longSleep)
 */
public data class SleepScoreConfig(
    val maxScore: Int = 100,
    val minScore: Int = 0,
    val snoringMultiplier: Double = 0.85,
    val snoringPenaltyCap: Int = 75,
    val eventsPerHourMultiplier: Double = 2.5,
    val eventsPenaltyCap: Int = 25,
    val lightIntensityMultiplier: Double = 10.0,
    val loudIntensityMultiplier: Double = 20.0,
    val epicIntensityMultiplier: Double = 40.0,
    val intensityPenaltyCap: Int = 30,
    val sleepTalkingPercentageMultiplier: Double = 0.35,
    val sleepTalkingFrequencyMultiplier: Double = 0.8,
    val sleepTalkingPenaltyCap: Int = 15,
    val deepPctTarget: Double = 15.0,
    val deepDeficitMultiplier: Double = 0.6,
    val remPctTarget: Double = 18.0,
    val remDeficitMultiplier: Double = 0.4,
    val awakePctTarget: Double = 8.0,
    val awakeExcessMultiplier: Double = 1.0,
    val stagePenaltyCap: Int = 15,
    /** Nights shorter than this (naps, tests) get no short-sleep penalty. */
    val shortSleepMinimumSessionHours: Double = 3.0,
    val shortSleepThresholdHours: Double = 6.0,
    val shortSleepMultiplier: Double = 2.0,
    val shortSleepPenaltyCap: Int = 8,
    val longSleepThresholdHours: Double = 9.0,
    val longSleepMultiplier: Double = 1.0,
    val longSleepPenaltyCap: Int = 5
) {
    public companion object {
        public val Default: SleepScoreConfig = SleepScoreConfig()
    }

    /**
     * Every field by name, as SleepCore's `Codable` config encodes them. The
     * score cache version hashes these, so a field added here must be added there
     * too (a test compares this list with the class's fields).
     */
    internal fun fields(): Map<String, Number> = mapOf(
        "maxScore" to maxScore,
        "minScore" to minScore,
        "snoringMultiplier" to snoringMultiplier,
        "snoringPenaltyCap" to snoringPenaltyCap,
        "eventsPerHourMultiplier" to eventsPerHourMultiplier,
        "eventsPenaltyCap" to eventsPenaltyCap,
        "lightIntensityMultiplier" to lightIntensityMultiplier,
        "loudIntensityMultiplier" to loudIntensityMultiplier,
        "epicIntensityMultiplier" to epicIntensityMultiplier,
        "intensityPenaltyCap" to intensityPenaltyCap,
        "sleepTalkingPercentageMultiplier" to sleepTalkingPercentageMultiplier,
        "sleepTalkingFrequencyMultiplier" to sleepTalkingFrequencyMultiplier,
        "sleepTalkingPenaltyCap" to sleepTalkingPenaltyCap,
        "deepPctTarget" to deepPctTarget,
        "deepDeficitMultiplier" to deepDeficitMultiplier,
        "remPctTarget" to remPctTarget,
        "remDeficitMultiplier" to remDeficitMultiplier,
        "awakePctTarget" to awakePctTarget,
        "awakeExcessMultiplier" to awakeExcessMultiplier,
        "stagePenaltyCap" to stagePenaltyCap,
        "shortSleepMinimumSessionHours" to shortSleepMinimumSessionHours,
        "shortSleepThresholdHours" to shortSleepThresholdHours,
        "shortSleepMultiplier" to shortSleepMultiplier,
        "shortSleepPenaltyCap" to shortSleepPenaltyCap,
        "longSleepThresholdHours" to longSleepThresholdHours,
        "longSleepMultiplier" to longSleepMultiplier,
        "longSleepPenaltyCap" to longSleepPenaltyCap
    )
}
