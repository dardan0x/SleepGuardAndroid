package com.dardan.sleepguard.adapter.persistence.datastore

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.dardan.sleepguard.core.domain.profile.SleepProfile
import java.time.LocalTime

/**
 * [SleepProfile] in DataStore. Keys and enum values are iOS's (`SleepProfile`'s JSON), except the
 * bedtime: minutes after midnight, as only its time counts. Hobbies are one string, joined as the
 * editor shows them and split back with [SleepProfile.hobbies]. A missing key, or a value that
 * isn't one of the field's, reads as the field's default.
 */
internal object ProfileCodec {
    val FIRST_NAME = stringPreferencesKey("firstName")
    val BIRTH_YEAR = intPreferencesKey("birthYear")
    val BIOLOGICAL_SEX = stringPreferencesKey("biologicalSex")
    val HEIGHT = doublePreferencesKey("heightCm")
    val WEIGHT = doublePreferencesKey("weightKg")
    val BEDTIME_MINUTES = intPreferencesKey("targetBedtimeMinutes")
    val SLEEP_HOURS = doublePreferencesKey("targetSleepHours")
    val GOAL = stringPreferencesKey("goal")
    val CAFFEINE = stringPreferencesKey("caffeine")
    val ALCOHOL = stringPreferencesKey("alcohol")
    val EXERCISE = stringPreferencesKey("exercise")
    val STRESS = stringPreferencesKey("stress")
    val SCREENS = stringPreferencesKey("screensBeforeBed")
    val HOBBIES = stringPreferencesKey("hobbies")
    val OCCUPATION = stringPreferencesKey("occupation")

    private const val MINUTES_PER_HOUR = 60
    private const val MINUTES_PER_DAY = 24 * MINUTES_PER_HOUR
    private const val HOBBY_SEPARATOR = ", "
    private val fallback = SleepProfile()

    fun read(stored: Preferences): SleepProfile = SleepProfile(
        firstName = stored[FIRST_NAME],
        birthYear = stored[BIRTH_YEAR],
        biologicalSex =
            SleepProfile.BiologicalSex.entries.find(stored[BIOLOGICAL_SEX], { it.stored }) ?: fallback.biologicalSex,
        heightCm = stored[HEIGHT],
        weightKg = stored[WEIGHT],
        targetBedtime = stored[BEDTIME_MINUTES]?.takeIf { it in 0 until MINUTES_PER_DAY }
            ?.let { LocalTime.of(it / MINUTES_PER_HOUR, it % MINUTES_PER_HOUR) },
        targetSleepHours = stored[SLEEP_HOURS],
        goal = SleepProfile.Goal.entries.find(stored[GOAL], { it.stored }) ?: fallback.goal,
        caffeine = SleepProfile.Caffeine.entries.find(stored[CAFFEINE], { it.stored }) ?: fallback.caffeine,
        alcohol = SleepProfile.Alcohol.entries.find(stored[ALCOHOL], { it.stored }) ?: fallback.alcohol,
        exercise = SleepProfile.Frequency.entries.find(stored[EXERCISE], { it.stored }) ?: fallback.exercise,
        stress = SleepProfile.Stress.entries.find(stored[STRESS], { it.stored }) ?: fallback.stress,
        screensBeforeBed = SleepProfile.Frequency.entries.find(stored[SCREENS], { it.stored })
            ?: fallback.screensBeforeBed,
        hobbies = stored[HOBBIES]?.let(SleepProfile::hobbies) ?: fallback.hobbies,
        occupation = SleepProfile.Occupation.entries.find(stored[OCCUPATION], { it.stored }) ?: fallback.occupation
    )

    fun write(profile: SleepProfile, into: MutablePreferences) {
        into.put(FIRST_NAME, profile.firstName)
        into.put(BIRTH_YEAR, profile.birthYear)
        into[BIOLOGICAL_SEX] = profile.biologicalSex.stored
        into.put(HEIGHT, profile.heightCm)
        into.put(WEIGHT, profile.weightKg)
        into.put(BEDTIME_MINUTES, profile.targetBedtime?.let { it.hour * MINUTES_PER_HOUR + it.minute })
        into.put(SLEEP_HOURS, profile.targetSleepHours)
        into[GOAL] = profile.goal.stored
        into[CAFFEINE] = profile.caffeine.stored
        into[ALCOHOL] = profile.alcohol.stored
        into[EXERCISE] = profile.exercise.stored
        into[STRESS] = profile.stress.stored
        into[SCREENS] = profile.screensBeforeBed.stored
        into.put(HOBBIES, profile.hobbies.takeIf { it.isNotEmpty() }?.joinToString(HOBBY_SEPARATOR))
        into[OCCUPATION] = profile.occupation.stored
    }

    /** An empty field is no key. */
    private fun <T> MutablePreferences.put(key: Preferences.Key<T>, value: T?) {
        if (value == null) remove(key) else set(key, value)
    }

    private fun <E> List<E>.find(stored: String?, value: (E) -> String): E? = firstOrNull { value(it) == stored }
}
