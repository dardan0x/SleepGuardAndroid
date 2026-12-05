package com.dardan.sleepguard.feature.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.profile.SleepProfile
import com.dardan.sleepguard.feature.profile.ProfileEditorUiState.Content

private val previewActions = ProfileEditorActions({}, { _, _ -> }, {}, {}, {}, {}, {})
private val previewProfile = SleepProfile(firstName = "Sam", birthYear = 1990, hobbies = listOf("reading"))

@Composable
private fun Page(page: ProfilePage) = SleepGuardTheme(SleepGuardPalette) {
    ProfileEditorScreen(
        ProfileEditorUiState(Content.Editing(page, previewProfile, ProfileTexts.of(previewProfile))),
        previewActions
    )
}

@Preview(heightDp = 800)
@Composable
private fun YouPreview() = Page(ProfilePage.YOU)

@Preview(heightDp = 800)
@Composable
private fun GoalsPreview() = Page(ProfilePage.GOALS)

@Preview(heightDp = 800)
@Composable
private fun HabitsPreview() = Page(ProfilePage.HABITS)

@Preview(heightDp = 800)
@Composable
private fun PersonalPreview() = Page(ProfilePage.PERSONAL)
