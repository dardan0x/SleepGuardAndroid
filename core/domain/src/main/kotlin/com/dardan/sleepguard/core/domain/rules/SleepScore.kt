package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.StageStats
import kotlin.math.max
import kotlin.math.min
import kotlin.time.DurationUnit

/** The sleep score formula: a pure function of [SleepInputs] and [SleepScoreConfig]. */
public object SleepScore {
    private const val PERCENT = 100.0

    /**
     * Bumped when the formula's code changes (a new penalty, different episode
     * merging, gap rules); coefficient changes show in [cacheVersion]'s
     * fingerprint instead. 2: percentages leave out interruption gaps.
     */
    public const val FORMULA_VERSION: Int = 2

    /**
     * Identifies the formula and config that produced a stored score:
     * `"<formula version>-<config fingerprint>"`. A stored score with another
     * version is stale. The same string SleepCore computes for the same config.
     */
    public fun cacheVersion(config: SleepScoreConfig): String =
        "$FORMULA_VERSION-${ConfigFingerprint.of(config).toULong().toString(HEX)}"

    private const val HEX = 16

    public fun compute(inputs: SleepInputs, config: SleepScoreConfig = SleepScoreConfig.Default): Int {
        if (!inputs.totalDuration.isPositive()) return config.maxScore
        val hours = inputs.totalDuration.toDouble(DurationUnit.HOURS)

        val measured = inputs.measuredDuration
        val snoringPercentage = if (measured.isPositive()) inputs.snoringDuration / measured * PERCENT else 0.0
        val snoringPenalty = min((snoringPercentage * config.snoringMultiplier).toInt(), config.snoringPenaltyCap)
        val eventsPenalty = min(
            (inputs.snoringEpisodeCount / hours * config.eventsPerHourMultiplier).toInt(),
            config.eventsPenaltyCap
        )

        return max(
            config.minScore,
            config.maxScore -
                snoringPenalty -
                eventsPenalty -
                intensityPenalty(inputs, config) -
                sleepTalkingPenalty(inputs, config) -
                stagePenalty(inputs.stages, config) -
                shortSleepPenalty(hours, config) -
                longSleepPenalty(hours, config)
        )
    }

    /** Only with stage data. Targets: deep ≥ 15 %, REM ≥ 18 %, awake ≤ 8 %. */
    public fun stagePenalty(stages: StageStats?, config: SleepScoreConfig = SleepScoreConfig.Default): Int {
        if (stages == null) return 0
        val deepDeficit = max(0.0, (config.deepPctTarget - stages.deepPct) * config.deepDeficitMultiplier)
        val remDeficit = max(0.0, (config.remPctTarget - stages.remPct) * config.remDeficitMultiplier)
        val awakeExcess = max(0.0, (stages.awakePct - config.awakePctTarget) * config.awakeExcessMultiplier)
        return min((deepDeficit + remDeficit + awakeExcess).toInt(), config.stagePenaltyCap)
    }

    /** Ratios of measured snoring: gap time has no intensity, so it adds nothing here. */
    private fun intensityPenalty(inputs: SleepInputs, config: SleepScoreConfig): Int {
        val detected = inputs.detectedSnoring
        if (!detected.isPositive()) return 0
        val weighted = inputs.lightSnoring / detected * config.lightIntensityMultiplier +
            inputs.loudSnoring / detected * config.loudIntensityMultiplier +
            inputs.epicSnoring / detected * config.epicIntensityMultiplier
        return min(weighted.toInt(), config.intensityPenaltyCap)
    }

    /** About half the weight of snoring: less severe, but it still fragments sleep. */
    private fun sleepTalkingPenalty(inputs: SleepInputs, config: SleepScoreConfig): Int {
        if (inputs.sleepTalkingCount <= 0 || !inputs.measuredDuration.isPositive()) return 0
        val percentage = inputs.sleepTalkingDuration / inputs.measuredDuration * PERCENT
        val perHour = inputs.sleepTalkingCount / inputs.totalDuration.toDouble(DurationUnit.HOURS)
        return min(
            (
                percentage * config.sleepTalkingPercentageMultiplier +
                    perHour * config.sleepTalkingFrequencyMultiplier
                ).toInt(),
            config.sleepTalkingPenaltyCap
        )
    }

    private fun shortSleepPenalty(hours: Double, config: SleepScoreConfig): Int {
        if (hours < config.shortSleepMinimumSessionHours) return 0
        val deficit = max(0.0, config.shortSleepThresholdHours - hours)
        return min((deficit * config.shortSleepMultiplier).toInt(), config.shortSleepPenaltyCap)
    }

    private fun longSleepPenalty(hours: Double, config: SleepScoreConfig): Int {
        val excess = max(0.0, hours - config.longSleepThresholdHours)
        return min((excess * config.longSleepMultiplier).toInt(), config.longSleepPenaltyCap)
    }
}
