package com.dardan.sleepguard.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.detection.DetectionSensitivity
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val calls = mutableListOf<String>()
    private val actions = SettingsActions(
        onSensitivitySelected = { calls += "sensitivity $it" },
        onSleepTalkingChanged = { calls += "sleep talking $it" },
        onLimitStorageChanged = { calls += "limit storage $it" },
        onStorageLimitSelected = { calls += "storage $it" },
        onLimitDaysChanged = { calls += "limit days $it" },
        onMaxDaysSelected = { calls += "days $it" },
        onHealthSettingChanged = { setting, on -> calls += "health $setting $on" },
        onOpenSystemSettings = { calls += "system settings" },
        onOpenBatterySettings = { calls += "battery settings" },
        onOpenProfile = { calls += "profile" },
        onBriefingChanged = { calls += "briefing $it" },
        onDeleteAllRequested = { calls += "delete all?" },
        onAlertConfirmed = { calls += "confirmed" },
        onAlertDismissed = { calls += "dismissed" }
    )

    private fun show(state: SettingsUiState) = compose.setContent {
        SleepGuardTheme(SleepGuardPalette) { SettingsScreen(state, "1.2.3", actions) }
    }

    private fun loaded(
        preferences: SleepPreferences = SleepPreferences(),
        microphone: Boolean = true,
        battery: Boolean = true
    ) = SettingsUiState(SettingsUiState.Content.Loaded(preferences), SettingsAccess(microphone, battery))

    @Test
    fun `loading shows only the title`() {
        show(SettingsUiState(SettingsUiState.Content.Loading))
        compose.onNodeWithText("Settings").assertIsDisplayed()
        compose.onNodeWithText("DETECTION").assertDoesNotExist()
    }

    @Test
    fun `the stored settings show, with the version`() {
        show(loaded())
        compose.onNodeWithText("Medium").assertIsSelected()
        compose.onNodeWithText("Detect Sleep Talking").assertIsOff()
        compose.onNodeWithText("Limit Storage").performScrollTo().assertIsOn()
        compose.onNodeWithText("500 MB").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("30 days").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("1.2.3").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `the Profile row opens the profile editor`() {
        show(loaded())
        compose.onNodeWithText("PROFILE").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Profile").performScrollTo().performClick()
        assertEquals(listOf("profile"), calls)
    }

    @Test
    fun `a limit that is off hides its value`() {
        show(loaded(SleepPreferences(limitStorage = false, limitDays = false)))
        compose.onNodeWithText("Max Size").assertDoesNotExist()
        compose.onNodeWithText("Max Age").assertDoesNotExist()
    }

    @Test
    fun `taps call the intents`() {
        show(loaded())
        compose.onNodeWithText("High").performClick()
        compose.onNodeWithText("Detect Sleep Talking").performClick()
        compose.onNodeWithText("Daily Sleep Briefing").performScrollTo().performClick()
        compose.onNodeWithText("Delete Old Audio").performScrollTo().performClick()
        compose.onNodeWithText("Max Size").performScrollTo().performClick()
        compose.onNodeWithText("2000 MB").performClick()
        compose.onNodeWithText("Delete All Recordings").performScrollTo().performClick()

        assertEquals(
            listOf(
                "sensitivity ${DetectionSensitivity.HIGH}",
                "sleep talking true",
                "briefing false",
                "limit days false",
                "storage 2000",
                "delete all?"
            ),
            calls
        )
    }

    @Test
    fun `a microphone that isn't allowed opens the system's settings`() {
        show(loaded(microphone = false))
        compose.onNodeWithText("Not Allowed").performClick()
        assertEquals(listOf("system settings"), calls)
    }

    @Test
    fun `an allowed microphone says so, and does nothing on a tap`() {
        show(loaded(microphone = true))
        compose.onNodeWithText("Allowed").performClick()
        assertEquals(emptyList(), calls)
    }

    @Test
    fun `a restricted battery opens the battery settings, an unrestricted one says so`() {
        show(loaded(battery = false))
        compose.onNodeWithText("Background Battery Use").assertIsDisplayed()
        compose.onNodeWithText("Optimized").performClick()
        compose.onNodeWithText("Unrestricted").assertDoesNotExist()
        assertEquals(listOf("battery settings"), calls)
    }

    @Test
    fun `the delete confirmation deletes or cancels`() {
        show(loaded().copy(alert = SettingsAlert.ConfirmDeleteAll))
        compose.onNodeWithText("Delete All Recordings?").assertIsDisplayed()
        compose.onNodeWithText("Delete All").performClick()
        compose.onNodeWithText("Cancel").performClick()
        assertEquals(listOf("confirmed", "dismissed"), calls)
    }

    @Test
    fun `a lower limit asks before deleting old audio`() {
        show(loaded().copy(alert = SettingsAlert.ConfirmDayLimit(7)))
        compose.onNodeWithText("Delete Old Audio?").assertIsDisplayed()
        compose.onNodeWithText("Delete").performClick()
        compose.onNodeWithText("Cancel").performClick()
        assertEquals(listOf("confirmed", "dismissed"), calls)
    }

    @Test
    fun `turning a limit on says so`() {
        show(loaded().copy(alert = SettingsAlert.ConfirmStorageLimit(500, turningOn = true)))
        compose.onNodeWithText("Delete Old Audio?").assertIsDisplayed()
        compose.onNodeWithText("Turning on the limit", substring = true).assertIsDisplayed()
    }

    @Test
    fun `with Health Connect, its two switches show the stored values and call their intent`() {
        show(loaded(SleepPreferences(syncToHealth = true)).copy(hasHealth = true))
        compose.onNodeWithText("Sync to Health Connect").performScrollTo().assertIsOn().performClick()
        compose.onNodeWithText("Enhanced Sleep Tracking").performScrollTo().assertIsOff().performClick()
        assertEquals(listOf("health SYNC false", "health ENHANCED_TRACKING true"), calls)
    }

    @Test
    fun `without Health Connect, no Health switch shows`() {
        show(loaded())
        compose.onNodeWithText("Sync to Health Connect").assertDoesNotExist()
        compose.onNodeWithText("Enhanced Sleep Tracking").assertDoesNotExist()
    }
}
