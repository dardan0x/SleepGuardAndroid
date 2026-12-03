package com.dardan.sleepguard.feature.recording

import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test

class PrestartViewModelTest {
    private var charging = true
    private val viewModel = PrestartViewModel(isCharging = { charging })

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
}
