package com.dardan.sleepguard

import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.config.FeatureFlag
import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import com.dardan.sleepguard.core.testing.Sample
import com.dardan.sleepguard.platform.NightPermissions
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import org.junit.Rule
import org.junit.Test

/**
 * The composition root builds every ViewModel for this variant's brand. Runs once
 * per brand: each variant's tests compile against its own `Brand`.
 */
class AppGraphTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val graph = AppGraph(fakeInfrastructure(), Brand.configuration)
    private val config = AppConfig.defaults(Brand.configuration.learn)

    @Test
    fun `every ViewModel factory builds`() {
        assertNotNull(graph.historyViewModel())
        assertNotNull(graph.nightDetailViewModel(NightId("n")))
        assertNotNull(graph.playerViewModel(NightId("n"), NightEventId("e")))
        assertNotNull(graph.statisticsViewModel())
        assertNotNull(graph.trendsViewModel())
        assertNotNull(graph.calendarViewModel())
        assertNotNull(graph.lastSevenNightsViewModel())
        assertNotNull(graph.settingsViewModel())
        assertNotNull(graph.profileEditorViewModel())
        assertNotNull(graph.briefingViewModel())
        assertNotNull(graph.onboardingViewModel(config))
        assertNotNull(graph.updateGateViewModel())
        assertNotNull(graph.prestartViewModel())
        graph.infrastructure.sounds?.let { assertNotNull(graph.recordMelodyViewModel(it)) }
        assertNotNull(graph.countdownViewModel())
        assertNotNull(graph.bedsideClockViewModel())
        assertNotNull(graph.sessionSummaryViewModel(Sample.night()))
        assertNotNull(graph.commitNight)
        assertNotNull(graph.recoverInterruptedNight)
        assertNotNull(graph.storageSweeper)
    }

    @Test
    fun `the Health page and switches exist exactly when the brand has Health Connect`() {
        val hasHealth = Brand.configuration.health != null
        assertEquals(hasHealth, OnboardingPage.HEALTH in graph.onboardingViewModel(config).uiState.value.pages)
        assertEquals(hasHealth, graph.settingsViewModel().uiState.value.hasHealth)
    }

    @Test
    fun `onboarding's Notifications page goes when remote config turns notifications off`() {
        val asks = OnboardingPage.NOTIFICATIONS in NightPermissions.onboarding
        assertEquals(asks, OnboardingPage.NOTIFICATIONS in graph.onboardingViewModel(config).uiState.value.pages)

        val off = config.copy(flags = mapOf(FeatureFlag.NOTIFICATIONS to false))
        assertFalse(OnboardingPage.NOTIFICATIONS in graph.onboardingViewModel(off).uiState.value.pages)
    }

    @Test
    fun `the Snore Interrupter's row and sounds exist exactly when the brand has it`() {
        val hasInterrupter = Brand.configuration.interrupter != null
        assertEquals(hasInterrupter, graph.prestartViewModel().uiState.value.interrupter != null)
        assertEquals(hasInterrupter, graph.infrastructure.sounds != null)
    }
}
