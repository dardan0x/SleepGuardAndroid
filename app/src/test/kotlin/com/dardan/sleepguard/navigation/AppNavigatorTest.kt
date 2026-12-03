package com.dardan.sleepguard.navigation

import androidx.navigation3.runtime.NavKey
import com.dardan.sleepguard.core.domain.model.NightId
import kotlin.test.assertEquals
import org.junit.Test

class AppNavigatorTest {
    private val backStack = mutableListOf<NavKey>(HistoryKey)
    private val navigator = AppNavigator(backStack)

    @Test
    fun `opening a night pushes its detail`() {
        navigator.openNight(NightId("n"))

        assertEquals(listOf(HistoryKey, NightDetailKey("n")), backStack)
    }

    @Test
    fun `back pops, and the first destination stays`() {
        navigator.openNight(NightId("n"))

        navigator.back()
        assertEquals(listOf<NavKey>(HistoryKey), backStack)

        navigator.back()
        assertEquals(listOf<NavKey>(HistoryKey), backStack)
    }

    @Test
    fun `a link replaces the back stack with its own`() {
        navigator.openNight(NightId("a"))

        navigator.open(AppRoute.Night(NightId("b")))

        assertEquals(listOf(HistoryKey, NightDetailKey("b")), backStack)
    }
}
