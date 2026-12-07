package com.dardan.sleepguard.feature.update

import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.config.UpdateGate
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import java.io.IOException
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UpdateGateViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val config = MutableStateFlow(AppConfig.defaults(learn = null))
    private val preferences = FakePreferencesStore()

    // Lazy: built inside the test, after the rule has replaced Dispatchers.Main.
    private val viewModel by lazy { UpdateGateViewModel(config, preferences, version = "1.4.0") }

    private fun gate(minimum: String, recommended: String) {
        config.value = config.value.copy(updateGate = UpdateGate(minimum, recommended))
    }

    private fun TestScope.observe() =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

    @Test
    fun `no gate shows nothing`() = runTest {
        observe()
        assertEquals(UpdateGateUiState.Hidden, viewModel.uiState.value)
    }

    @Test
    fun `below the minimum, the update is required`() = runTest {
        observe()
        gate(minimum = "1.5.0", recommended = "2.0.0")
        assertEquals(UpdateGateUiState.Required, viewModel.uiState.value)

        viewModel.onLater()
        assertEquals(UpdateGateUiState.Required, viewModel.uiState.value)
    }

    @Test
    fun `below the recommended version, it is suggested until put off, and stays off for that version`() = runTest {
        observe()
        gate(minimum = "1.0.0", recommended = "1.5.0")
        assertEquals(UpdateGateUiState.Recommended("1.5.0"), viewModel.uiState.value)

        viewModel.onLater()

        assertEquals(UpdateGateUiState.Hidden, viewModel.uiState.value)
        assertEquals("1.5.0", preferences.current.value.lastSoftUpdatePromptVersion)
    }

    @Test
    fun `a newer recommended version asks again`() = runTest {
        preferences.current.value = SleepPreferences(lastSoftUpdatePromptVersion = "1.5.0")
        observe()
        gate(minimum = "1.0.0", recommended = "1.5.0")
        assertEquals(UpdateGateUiState.Hidden, viewModel.uiState.value)

        gate(minimum = "1.0.0", recommended = "1.6.0")
        assertEquals(UpdateGateUiState.Recommended("1.6.0"), viewModel.uiState.value)
    }

    @Test
    fun `put off but not stored, it hides for now`() = runTest {
        observe()
        gate(minimum = "1.0.0", recommended = "1.5.0")
        preferences.failure = IOException("disk full")

        viewModel.onLater()

        assertEquals(UpdateGateUiState.Hidden, viewModel.uiState.value)
    }
}
