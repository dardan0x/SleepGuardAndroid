package com.dardan.sleepguard.feature.profile

import com.dardan.sleepguard.core.domain.profile.SleepProfile
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.FakeProfileStore
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import com.dardan.sleepguard.feature.profile.ProfileEditorUiState.Content
import java.io.IOException
import java.time.LocalTime
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test

class ProfileEditorViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val stored = SleepProfile(firstName = "Sam", heightCm = 170.4, hobbies = listOf("reading", "chess"))
    private val profiles = FakeProfileStore(stored)
    private val preferences = FakePreferencesStore()

    // Lazy: built inside the test, after the rule has replaced Dispatchers.Main.
    private val viewModel by lazy { ProfileEditorViewModel(profiles, preferences) }

    private val editing: Content.Editing
        get() = viewModel.uiState.value.content as Content.Editing

    @Test
    fun `opens on the first page with the stored profile in its fields`() {
        assertEquals(ProfilePage.YOU, editing.page)
        assertEquals(stored, editing.profile)
        assertEquals(ProfileTexts(firstName = "Sam", height = "170", hobbies = "reading, chess"), editing.texts)
    }

    @Test
    fun `a choice is shown and stored at once`() {
        viewModel.onChanged { it.copy(goal = SleepProfile.Goal.SNORE_LESS, targetBedtime = LocalTime.of(23, 0)) }
        val expected = stored.copy(goal = SleepProfile.Goal.SNORE_LESS, targetBedtime = LocalTime.of(23, 0))
        assertEquals(expected, editing.profile)
        assertEquals(expected, profiles.current.value)
    }

    @Test
    fun `a field keeps what was typed and stores what it reads as`() {
        viewModel.onTextChanged(ProfileTextField.BIRTH_YEAR, "19x")
        assertEquals("19x", editing.texts.birthYear)
        assertNull(profiles.current.value.birthYear)
        viewModel.onTextChanged(ProfileTextField.BIRTH_YEAR, "1990")
        viewModel.onTextChanged(ProfileTextField.FIRST_NAME, "")
        assertEquals(stored.copy(birthYear = 1990, firstName = null), profiles.current.value)
        assertEquals(profiles.current.value, editing.profile)
    }

    @Test
    fun `Skip and Continue go forward, Back goes back, within the four pages`() {
        repeat(5) { viewModel.onNext() }
        assertEquals(ProfilePage.PERSONAL, editing.page)
        viewModel.onBack()
        assertEquals(ProfilePage.HABITS, editing.page)
        repeat(5) { viewModel.onBack() }
        assertEquals(ProfilePage.YOU, editing.page)
    }

    @Test
    fun `Save Profile marks the profile completed, then closes`() {
        viewModel.onSave()
        assertTrue(preferences.current.value.hasCompletedProfile)
        assertTrue(viewModel.uiState.value.closed)
    }

    @Test
    fun `Close closes and keeps the changes, without marking the profile completed`() {
        viewModel.onChanged { it.copy(stress = SleepProfile.Stress.HIGH) }
        viewModel.onClose()
        assertTrue(viewModel.uiState.value.closed)
        assertEquals(SleepProfile.Stress.HIGH, profiles.current.value.stress)
        assertEquals(SleepPreferences(), preferences.current.value)
    }

    @Test
    fun `a change that isn't stored is an alert, and stays on screen`() {
        profiles.failure = IOException("disk full")
        viewModel.onChanged { it.copy(stress = SleepProfile.Stress.LOW) }
        assertEquals(ProfileEditorAlert.SAVE_FAILED, viewModel.uiState.value.alert)
        assertEquals(SleepProfile.Stress.LOW, editing.profile.stress)
        viewModel.onAlertDismissed()
        assertNull(viewModel.uiState.value.alert)
    }

    @Test
    fun `a Save that isn't stored is an alert and doesn't close`() {
        preferences.failure = IOException("disk full")
        viewModel.onSave()
        assertEquals(ProfileEditorAlert.SAVE_FAILED, viewModel.uiState.value.alert)
        assertFalse(viewModel.uiState.value.closed)
    }
}
