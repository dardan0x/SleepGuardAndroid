package com.dardan.sleepguard.feature.onboarding

import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPages
import com.dardan.sleepguard.core.testing.FakeHealthStore
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class) // StandardTestDispatcher's virtual time
class OnboardingViewModelTest {
    @get:Rule
    val main = MainDispatcherRule(StandardTestDispatcher())

    private val preferences = FakePreferencesStore()

    // Lazy: built inside the test, after the rule has replaced Dispatchers.Main.
    private val viewModel by lazy {
        OnboardingViewModel(OnboardingPages(hasHealth = false), preferences, health = null)
    }

    private val state get() = viewModel.uiState.value

    @Test
    fun `starts on the welcome page, with Skip and without Back`() {
        assertEquals(OnboardingPage.WELCOME, state.page)
        assertEquals(OnboardingPages(hasHealth = false).pages, state.pages)
        assertTrue(state.showsSkip)
        assertFalse(state.showsBack)
    }

    @Test
    fun `next, back and a swipe move between pages, and skip goes to the last`() {
        viewModel.onNext()
        assertEquals(OnboardingPage.FEATURES, state.page)
        assertTrue(state.showsBack)
        viewModel.onBack()
        assertEquals(OnboardingPage.WELCOME, state.page)
        viewModel.onPageShown(OnboardingPage.PRIVACY)
        assertEquals(OnboardingPage.PRIVACY, state.page)
        viewModel.onSkip()
        assertEquals(OnboardingPage.START, state.page)
        assertFalse(state.showsSkip)
        assertFalse(state.showsBack)
    }

    @Test
    fun `granted shows for a moment, then the next page`() = runTest(main.dispatcher) {
        viewModel.onPageShown(OnboardingPage.MICROPHONE)
        viewModel.onRequestPermission()
        assertEquals(OnboardingPermission.REQUESTING, state.permission(OnboardingPage.MICROPHONE))

        viewModel.onPermissionResult(granted = true)
        assertEquals(OnboardingPermission.GRANTED, state.permission(OnboardingPage.MICROPHONE))
        advanceTimeBy(799)
        assertEquals(OnboardingPage.MICROPHONE, state.page)
        advanceTimeBy(2)
        assertEquals(OnboardingPage.START, state.page)
    }

    @Test
    fun `refused moves on at once`() {
        viewModel.onPageShown(OnboardingPage.MICROPHONE)
        viewModel.onRequestPermission()
        viewModel.onPermissionResult(granted = false)
        assertEquals(OnboardingPage.START, state.page)
        assertEquals(OnboardingPermission.NOT_ASKED, state.permission(OnboardingPage.MICROPHONE))
    }

    @Test
    fun `already granted shows so, and the button moves on without asking`() {
        viewModel.onPageShown(OnboardingPage.MICROPHONE)
        viewModel.onPermissionChecked(OnboardingPage.MICROPHONE, granted = true)
        assertEquals(OnboardingPage.MICROPHONE, state.page)
        assertEquals(OnboardingPermission.GRANTED, state.permission(OnboardingPage.MICROPHONE))

        viewModel.onRequestPermission()
        assertEquals(OnboardingPage.START, state.page)
    }

    @Test
    fun `finishing is stored, and says how`() = runTest(main.dispatcher) {
        viewModel.onFinish(OnboardingFinish.START_RECORDING)
        runCurrent()
        assertEquals(OnboardingFinish.START_RECORDING, state.finished)
        assertTrue(preferences.current.value.hasCompletedOnboarding)
    }

    @Test
    fun `a finish that can't be stored still finishes`() = runTest(main.dispatcher) {
        preferences.failure = IOException("disk full")
        viewModel.onFinish(OnboardingFinish.BROWSE)
        runCurrent()
        assertEquals(OnboardingFinish.BROWSE, state.finished)
        assertFalse(preferences.current.value.hasCompletedOnboarding)
    }

    @Test
    fun `a check can take a permission back, but leaves a request to its answer`() {
        viewModel.onPermissionChecked(OnboardingPage.MICROPHONE, granted = true)
        viewModel.onPermissionChecked(OnboardingPage.MICROPHONE, granted = false)
        assertEquals(OnboardingPermission.NOT_ASKED, state.permission(OnboardingPage.MICROPHONE))

        viewModel.onPageShown(OnboardingPage.MICROPHONE)
        viewModel.onRequestPermission()
        viewModel.onPermissionChecked(OnboardingPage.MICROPHONE, granted = false)
        assertEquals(OnboardingPermission.REQUESTING, state.permission(OnboardingPage.MICROPHONE))
    }

    @Test
    fun `Android's pages come between the microphone and the start`() {
        val all = OnboardingViewModel(
            OnboardingPages(false, hasNotifications = true, hasBattery = true),
            preferences,
            health = null
        )
        all.onPageShown(OnboardingPage.MICROPHONE)
        all.onNext()
        assertEquals(OnboardingPage.NOTIFICATIONS, all.uiState.value.page)
        all.onNext()
        assertEquals(OnboardingPage.BATTERY, all.uiState.value.page)
        all.onSkip()
        assertEquals(OnboardingPage.START, all.uiState.value.page)
    }

    private val health = FakeHealthStore()
    private val withHealth by lazy { OnboardingViewModel(OnboardingPages(hasHealth = true), preferences, health) }

    @Test
    fun `Health Connect granted turns on writing nights and reading stages, then moves on`() =
        runTest(main.dispatcher) {
            withHealth.onPageShown(OnboardingPage.HEALTH)
            withHealth.onRequestPermission()
            assertEquals(OnboardingPermission.REQUESTING, withHealth.uiState.value.permission(OnboardingPage.HEALTH))

            withHealth.onPermissionResult(granted = true)
            runCurrent()
            assertTrue(preferences.current.value.syncToHealth)
            assertTrue(preferences.current.value.enhancedSleepTracking)
            advanceTimeBy(801)
            assertEquals(OnboardingPage.MICROPHONE, withHealth.uiState.value.page)
        }

    @Test
    fun `Health Connect refused moves on and turns nothing on`() = runTest(main.dispatcher) {
        withHealth.onPageShown(OnboardingPage.HEALTH)
        withHealth.onRequestPermission()
        withHealth.onPermissionResult(granted = false)
        runCurrent()
        assertEquals(OnboardingPage.MICROPHONE, withHealth.uiState.value.page)
        assertFalse(preferences.current.value.syncToHealth)
    }

    @Test
    fun `on a phone without Health Connect, its button moves on without asking`() {
        health.available = false
        withHealth.onPageShown(OnboardingPage.HEALTH)
        withHealth.onRequestPermission()
        assertEquals(OnboardingPage.MICROPHONE, withHealth.uiState.value.page)
        assertEquals(OnboardingPermission.NOT_ASKED, withHealth.uiState.value.permission(OnboardingPage.HEALTH))
    }

    @Test
    fun `access already given in Health Connect shows as granted when the screen resumes`() = runTest(main.dispatcher) {
        health.writable = true
        withHealth.onCheckHealth()
        runCurrent()
        assertEquals(OnboardingPermission.GRANTED, withHealth.uiState.value.permission(OnboardingPage.HEALTH))
    }
}
