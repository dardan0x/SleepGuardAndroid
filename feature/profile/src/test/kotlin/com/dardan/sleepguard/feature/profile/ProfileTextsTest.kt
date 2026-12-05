package com.dardan.sleepguard.feature.profile

import com.dardan.sleepguard.core.domain.profile.SleepProfile
import kotlin.test.assertEquals
import org.junit.Test

class ProfileTextsTest {
    @Test
    fun `the fields show whole centimetres and kilograms and the hobbies joined`() {
        val texts = ProfileTexts.of(
            SleepProfile(birthYear = 1990, heightCm = 180.6, weightKg = 72.2, hobbies = listOf("a", "b"))
        )
        assertEquals(ProfileTexts(birthYear = "1990", height = "181", weight = "72", hobbies = "a, b"), texts)
        assertEquals(ProfileTexts(), ProfileTexts.of(SleepProfile()))
    }

    @Test
    fun `each field writes what its text reads as, empty or not a number being none`() {
        val profile = SleepProfile(firstName = "Sam", birthYear = 1990, heightCm = 180.0, weightKg = 70.0)
        assertEquals(null, ProfileTextField.FIRST_NAME.write("", profile).firstName)
        assertEquals(null, ProfileTextField.BIRTH_YEAR.write("nineteen", profile).birthYear)
        assertEquals(175.5, ProfileTextField.HEIGHT.write("175.5", profile).heightCm)
        assertEquals(null, ProfileTextField.WEIGHT.write("", profile).weightKg)
        assertEquals(
            listOf("reading", "running"),
            ProfileTextField.HOBBIES.write("reading, running ,,", profile).hobbies
        )
    }

    @Test
    fun `a field reads back what was set`() {
        val texts = ProfileTextField.entries.fold(ProfileTexts()) { texts, field -> texts.with(field, field.name) }
        ProfileTextField.entries.forEach { assertEquals(it.name, texts[it]) }
    }
}
