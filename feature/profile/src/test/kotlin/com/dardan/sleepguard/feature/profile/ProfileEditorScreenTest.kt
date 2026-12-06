package com.dardan.sleepguard.feature.profile

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.profile.SleepProfile
import com.dardan.sleepguard.feature.profile.ProfileEditorUiState.Content
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ProfileEditorScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val calls = mutableListOf<String>()
    private var changed = SleepProfile()

    private fun show(page: ProfilePage, profile: SleepProfile = SleepProfile(), alert: ProfileEditorAlert? = null) =
        compose.setContent {
            SleepGuardTheme(SleepGuardPalette) {
                ProfileEditorScreen(
                    ProfileEditorUiState(Content.Editing(page, profile, ProfileTexts.of(profile)), alert),
                    ProfileEditorActions(
                        onChanged = { changed = it(changed) },
                        onTextChanged = { field, text -> calls += "$field $text" },
                        onNext = { calls += "next" },
                        onBack = { calls += "back" },
                        onSave = { calls += "save" },
                        onClose = { calls += "close" },
                        onAlertDismissed = { calls += "dismiss" }
                    )
                )
            }
        }

    @Test
    fun `the first page has Close, Skip and Continue, and no Back`() {
        show(ProfilePage.YOU)
        compose.onNodeWithText("You").assertExists()
        compose.onNodeWithContentDescription("Close").performClick()
        compose.onNodeWithText("Skip").performClick()
        compose.onNodeWithText("Continue").performClick()
        compose.onNodeWithText("Back").assertDoesNotExist()
        assertEquals(listOf("close", "next", "next"), calls)
    }

    @Test
    fun `typing goes to its field, and a chip sets its value`() {
        show(ProfilePage.YOU, SleepProfile(biologicalSex = SleepProfile.BiologicalSex.FEMALE))
        compose.onNodeWithContentDescription("First Name").performTextInput("Sam")
        compose.onNodeWithText("Female").performScrollTo().assertIsSelected()
        compose.onNodeWithText("Male").performScrollTo().performClick()
        assertEquals(listOf("FIRST_NAME Sam"), calls)
        assertEquals(SleepProfile.BiologicalSex.MALE, changed.biologicalSex)
    }

    @Test
    fun `the goals page shows the default bedtime and hours until chosen`() {
        show(ProfilePage.GOALS)
        compose.onNodeWithText("Your Goals").assertExists()
        compose.onNodeWithText("7.0h").assertExists()
        compose.onNodeWithText("Wake Refreshed").performScrollTo().assertIsSelected()
        compose.onNodeWithText("Snore Less").performScrollTo().performClick()
        assertEquals(SleepProfile.Goal.SNORE_LESS, changed.goal)
    }

    @Test
    fun `the habits page sets each habit`() {
        show(ProfilePage.HABITS)
        compose.onNodeWithText("Heavy").performScrollTo().performClick()
        compose.onNodeWithText("High").performScrollTo().performClick()
        assertEquals(SleepProfile.Caffeine.HEAVY, changed.caffeine)
        assertEquals(SleepProfile.Stress.HIGH, changed.stress)
    }

    @Test
    fun `the last page saves, goes back, and has no Skip`() {
        show(ProfilePage.PERSONAL, SleepProfile(hobbies = listOf("chess")))
        compose.onNodeWithText("chess").assertExists()
        compose.onNodeWithText("Skip").assertDoesNotExist()
        compose.onNodeWithText("Save Profile").performClick()
        compose.onNodeWithText("Back").performClick()
        assertEquals(listOf("save", "back"), calls)
    }

    @Test
    fun `a failed save is an alert`() {
        show(ProfilePage.YOU, alert = ProfileEditorAlert.SAVE_FAILED)
        compose.onNodeWithText("Couldn't Save Profile").assertExists()
        compose.onNodeWithText("OK").performClick()
        assertEquals(listOf("dismiss"), calls)
    }
}
