package com.dardan.sleepguard.feature.recording

import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test

class PrestartViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private var charging = true
    private val preferences = FakePreferencesStore()

    // Lazy: built inside the test, after the rule has replaced Dispatchers.Main.
    private val viewModel by lazy { PrestartViewModel(isCharging = { charging }, preferences = preferences) }

    @Test
    fun `start asks for the permissions, then starts with the chosen delay`() {
        viewModel.onDelaySelected(30)
        viewModel.onStart()
        assertTrue(viewModel.uiState.value.requestingPermissions)

        viewModel.onPermissionsResult(microphoneGranted = true)
        assertEquals(PrestartUiState(delayMinutes = 30, startWithDelay = 30), viewModel.uiState.value)

        viewModel.onNightStarted()
        assertNull(viewModel.uiState.value.startWithDelay)
    }

    @Test
    fun `without the microphone there is no night, only the way to Settings`() {
        viewModel.onStart()
        viewModel.onPermissionsResult(microphoneGranted = false)
        assertEquals(PrestartUiState(alert = PrestartAlert.MICROPHONE), viewModel.uiState.value)
        viewModel.onAlertDismissed()
        assertNull(viewModel.uiState.value.alert)
    }

    @Test
    fun `not charging asks first, and start anyway starts`() {
        charging = false
        viewModel.onStart()
        viewModel.onPermissionsResult(microphoneGranted = true)
        assertEquals(PrestartAlert.CHARGING, viewModel.uiState.value.alert)
        assertNull(viewModel.uiState.value.startWithDelay)

        viewModel.onStartAnyway()
        assertEquals(PrestartUiState(startWithDelay = 0), viewModel.uiState.value)
    }

    @Test
    fun `a delay that isn't an option is off`() {
        viewModel.onDelaySelected(7)
        assertEquals(0, viewModel.uiState.value.delayMinutes)
    }

    @Test
    fun `the last delay chosen is offered first`() {
        preferences.current.value = SleepPreferences(recordingDelayMinutes = 45)
        assertEquals(45, viewModel.uiState.value.delayMinutes)
    }

    @Test
    fun `a chosen delay is remembered`() {
        viewModel.onDelaySelected(15)
        assertEquals(15, preferences.current.value.recordingDelayMinutes)
    }

    @Test
    fun `a delay that can't be remembered is still tonight's`() {
        preferences.failure = IOException("disk full")
        viewModel.onDelaySelected(60)
        viewModel.onStartAnyway()
        assertEquals(60, viewModel.uiState.value.startWithDelay)
        assertEquals(0, preferences.current.value.recordingDelayMinutes)
    }

    @Test
    fun `the battery check says whether the tip shows`() {
        viewModel.onBatteryChecked(unrestricted = false)
        assertTrue(viewModel.uiState.value.batteryRestricted)
        viewModel.onBatteryChecked(unrestricted = true)
        assertFalse(viewModel.uiState.value.batteryRestricted)
    }
}
