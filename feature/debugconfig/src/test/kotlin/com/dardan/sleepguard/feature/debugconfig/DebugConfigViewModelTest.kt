package com.dardan.sleepguard.feature.debugconfig

import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.config.AppTab
import com.dardan.sleepguard.core.domain.config.ConfigOverrides
import com.dardan.sleepguard.core.domain.config.FeatureFlag
import com.dardan.sleepguard.core.domain.config.LearnTab
import com.dardan.sleepguard.core.domain.config.TabSetting
import com.dardan.sleepguard.core.domain.config.UpdateGate
import com.dardan.sleepguard.core.testing.FakeConfigOverrideStore
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DebugConfigViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val remote = MutableStateFlow(
        AppConfig.defaults(LearnTab(isVisible = true, url = "https://example.com/learn"))
            .copy(flags = mapOf(FeatureFlag.TRENDS to false))
    )
    private val store = FakeConfigOverrideStore()

    // As the app wires it: the overrides over the remote values. Lazy: after the rule replaces Main.
    private val viewModel by lazy {
        DebugConfigViewModel(combine(remote, store.observe()) { config, overrides -> overrides.applyTo(config) }, store)
    }

    private fun TestScope.observe() =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

    private val loaded get() = viewModel.uiState.value as DebugConfigUiState.Loaded

    @Test
    fun `the values in effect show, with nothing overridden`() = runTest {
        observe()

        assertEquals(FeatureFlag.entries.size, loaded.flags.size)
        assertEquals(FeatureFlag.TRENDS to false, loaded.flags.first { it.first == FeatureFlag.TRENDS })
        assertEquals(listOf(AppTab.STATISTICS, AppTab.SESSIONS, AppTab.SETTINGS), loaded.tabs.map { it.tab })
        assertEquals(LearnTab(isVisible = true, url = "https://example.com/learn"), loaded.learn)
        assertEquals(UpdateGate.NONE, loaded.updateGate)
        assertFalse(loaded.hasOverrides)
    }

    @Test
    fun `a flag flipped is overridden and shows at once`() = runTest {
        observe()
        viewModel.onFlagChanged(FeatureFlag.TRENDS, true)

        assertEquals(mapOf(FeatureFlag.TRENDS to true), store.current.value.flags)
        assertEquals(FeatureFlag.TRENDS to true, loaded.flags.first { it.first == FeatureFlag.TRENDS })
        assertTrue(loaded.hasOverrides)
    }

    @Test
    fun `a tab hidden or moved overrides every tab, the order kept within 0 to 10`() = runTest {
        observe()
        viewModel.onTabVisibleChanged(AppTab.SESSIONS, false)
        viewModel.onTabOrderChanged(AppTab.STATISTICS, 11)

        assertEquals(
            listOf(
                TabSetting(AppTab.SESSIONS, false, 1),
                TabSetting(AppTab.SETTINGS, true, 2),
                TabSetting(AppTab.STATISTICS, true, 10)
            ),
            loaded.tabs
        )
    }

    @Test
    fun `Learn is overridden whole, and a blank page is none`() = runTest {
        observe()
        viewModel.onLearnChanged(LearnTab(isVisible = false, url = " ", order = -1))

        assertEquals(LearnTab(isVisible = false, url = null, order = 0), store.current.value.learn)
        assertEquals(LearnTab(isVisible = false, url = null, order = 0), loaded.learn)
    }

    @Test
    fun `the update gate mocks are iOS's, and clear`() = runTest {
        observe()
        viewModel.onMockRecommendedUpdate()
        assertEquals(UpdateGate("0.0.0", "99.0.0"), loaded.updateGate)

        viewModel.onMockRequiredUpdate()
        assertEquals(UpdateGate("99.0.0", "99.0.0"), loaded.updateGate)

        viewModel.onClearUpdateGate()
        assertEquals(UpdateGate.NONE, loaded.updateGate)
    }

    @Test
    fun `Reset All brings back the remote values`() = runTest {
        observe()
        viewModel.onFlagChanged(FeatureFlag.TRENDS, true)
        viewModel.onMockRequiredUpdate()

        viewModel.onResetAll()

        assertEquals(ConfigOverrides.NONE, store.current.value)
        assertEquals(FeatureFlag.TRENDS to false, loaded.flags.first { it.first == FeatureFlag.TRENDS })
        assertFalse(loaded.hasOverrides)
    }

    @Test
    fun `an override that can't be saved shows the error, and Retry the values again`() = runTest {
        observe()
        store.failure = IOException("disk full")
        viewModel.onFlagChanged(FeatureFlag.TRENDS, true)
        assertEquals(DebugConfigUiState.Error, viewModel.uiState.value)

        store.failure = null
        viewModel.onRetry()
        assertEquals(FeatureFlag.TRENDS to false, loaded.flags.first { it.first == FeatureFlag.TRENDS })
    }
}
