package com.dardan.sleepguard.core.domain.config

import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HeldConfigTest {
    private val before = AppConfig.defaults(learn = null)
    private val during = before.copy(flags = mapOf(FeatureFlag.SLEEP_BRIEFING to false))
    private val later = during.copy(flags = mapOf(FeatureFlag.NOTIFICATIONS to false))

    private val config = MutableStateFlow(before)
    private val held = MutableStateFlow(false)

    @Test
    fun `values pass through while nothing holds them`() = runTest {
        val seen = mutableListOf<AppConfig>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { config.heldWhile(held).toList(seen) }

        config.value = during

        assertEquals(listOf(before, during), seen)
    }

    @Test
    fun `values that arrive during a hold wait, and the latest shows when it ends`() = runTest {
        val seen = mutableListOf<AppConfig>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { config.heldWhile(held).toList(seen) }

        held.value = true
        config.value = during
        config.value = later
        assertEquals(listOf(before), seen)

        held.value = false
        assertEquals(listOf(before, later), seen)
    }

    @Test
    fun `during a hold from the start, the first value still shows`() = runTest {
        held.value = true
        val seen = mutableListOf<AppConfig>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { config.heldWhile(held).toList(seen) }

        config.value = during

        assertEquals(listOf(before), seen)
    }
}
