package com.dardan.sleepguard.feature.profile

import com.dardan.sleepguard.core.domain.profile.SleepProfile
import kotlin.math.roundToInt

/**
 * What the editor's text fields hold. Kept as typed, so a field can be half written ("19") or
 * not a number; the profile gets what each one reads as ([ProfileTextField.write]).
 */
public data class ProfileTexts(
    val firstName: String = "",
    val birthYear: String = "",
    val height: String = "",
    val weight: String = "",
    val hobbies: String = ""
) {
    public operator fun get(field: ProfileTextField): String = when (field) {
        ProfileTextField.FIRST_NAME -> firstName
        ProfileTextField.BIRTH_YEAR -> birthYear
        ProfileTextField.HEIGHT -> height
        ProfileTextField.WEIGHT -> weight
        ProfileTextField.HOBBIES -> hobbies
    }

    internal fun with(field: ProfileTextField, text: String): ProfileTexts = when (field) {
        ProfileTextField.FIRST_NAME -> copy(firstName = text)
        ProfileTextField.BIRTH_YEAR -> copy(birthYear = text)
        ProfileTextField.HEIGHT -> copy(height = text)
        ProfileTextField.WEIGHT -> copy(weight = text)
        ProfileTextField.HOBBIES -> copy(hobbies = text)
    }

    internal companion object {
        /** The fields as iOS fills them: whole centimetres and kilograms, hobbies joined by commas. */
        fun of(profile: SleepProfile): ProfileTexts = ProfileTexts(
            firstName = profile.firstName.orEmpty(),
            birthYear = profile.birthYear?.toString().orEmpty(),
            height = profile.heightCm?.roundToInt()?.toString().orEmpty(),
            weight = profile.weightKg?.roundToInt()?.toString().orEmpty(),
            hobbies = profile.hobbies.joinToString(", ")
        )
    }
}

/** The profile's text fields, and what each one's text sets (iOS's: empty or not a number is none). */
public enum class ProfileTextField {
    FIRST_NAME,
    BIRTH_YEAR,
    HEIGHT,
    WEIGHT,
    HOBBIES;

    internal fun write(text: String, profile: SleepProfile): SleepProfile = when (this) {
        FIRST_NAME -> profile.copy(firstName = text.ifEmpty { null })
        BIRTH_YEAR -> profile.copy(birthYear = text.toIntOrNull())
        HEIGHT -> profile.copy(heightCm = text.toDoubleOrNull())
        WEIGHT -> profile.copy(weightKg = text.toDoubleOrNull())
        HOBBIES -> profile.copy(hobbies = SleepProfile.hobbies(text))
    }
}
