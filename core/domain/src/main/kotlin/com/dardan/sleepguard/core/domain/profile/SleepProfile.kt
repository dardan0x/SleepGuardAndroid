package com.dardan.sleepguard.core.domain.profile

import java.time.LocalTime

/**
 * What a person tells the app about themselves (SleepCore's `SleepProfile`): kept on the device
 * only, every field optional or with a default. The profile editor edits one; the morning
 * briefing reads it. Each enum's `stored` is iOS's raw value.
 */
public data class SleepProfile(
    val firstName: String? = null,
    val birthYear: Int? = null,
    val biologicalSex: BiologicalSex = BiologicalSex.UNSPECIFIED,
    val heightCm: Double? = null,
    val weightKg: Double? = null,
    /** Only the time of day counts. */
    val targetBedtime: LocalTime? = null,
    val targetSleepHours: Double? = null,
    val goal: Goal = Goal.WAKE_REFRESHED,
    val caffeine: Caffeine = Caffeine.MODERATE,
    val alcohol: Alcohol = Alcohol.NONE,
    val exercise: Frequency = Frequency.SOMETIMES,
    val stress: Stress = Stress.MEDIUM,
    val screensBeforeBed: Frequency = Frequency.SOMETIMES,
    val hobbies: List<String> = emptyList(),
    val occupation: Occupation = Occupation.OTHER
) {
    public enum class BiologicalSex(public val stored: String) {
        UNSPECIFIED("unspecified"),
        FEMALE("female"),
        MALE("male")
    }

    public enum class Goal(public val stored: String) {
        SNORE_LESS("snoreLess"),
        SLEEP_DEEPER("sleepDeeper"),
        MORE_CONSISTENT("moreConsistent"),
        WAKE_REFRESHED("wakeRefreshed")
    }

    public enum class Caffeine(public val stored: String) {
        NONE("none"),
        LIGHT("light"),
        MODERATE("moderate"),
        HEAVY("heavy")
    }

    public enum class Alcohol(public val stored: String) {
        NONE("none"),
        OCCASIONAL("occasional"),
        REGULAR("regular")
    }

    /** How often: exercise and screens before bed. */
    public enum class Frequency(public val stored: String) {
        RARELY("rarely"),
        SOMETIMES("sometimes"),
        OFTEN("often")
    }

    public enum class Stress(public val stored: String) {
        LOW("low"),
        MEDIUM("medium"),
        HIGH("high")
    }

    public enum class Occupation(public val stored: String) {
        DESK("desk"),
        ACTIVE("active"),
        SHIFT("shift"),
        OTHER("other")
    }

    /** Age in [year], if the birth year is known. */
    public fun age(year: Int): Int? = birthYear?.let { year - it }

    /**
     * Share of the fields that can be left empty that are filled in (0…1). The habit fields
     * always have a value, so they don't count.
     */
    public val completion: Double
        get() {
            val fields = listOf(
                !firstName.isNullOrEmpty(),
                birthYear != null,
                biologicalSex != BiologicalSex.UNSPECIFIED,
                heightCm != null,
                weightKg != null,
                targetBedtime != null,
                targetSleepHours != null,
                hobbies.isNotEmpty(),
                occupation != Occupation.OTHER
            )
            return fields.count { it }.toDouble() / fields.size
        }

    public companion object {
        /** The editor's sleep-hours range and default. */
        public val sleepHoursRange: ClosedFloatingPointRange<Double> = 4.0..12.0
        public const val DEFAULT_SLEEP_HOURS: Double = 7.0

        /** The bedtime the editor shows until one is chosen. */
        public val defaultBedtime: LocalTime = LocalTime.of(22, 30)

        /** "reading, running ,," → ["reading", "running"]. */
        public fun hobbies(text: String): List<String> = text.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
}
