package com.dardan.sleepguard.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavKey
import com.dardan.sleepguard.core.domain.model.NightId
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test

class AppNavigatorTest {
    private val statistics = mutableListOf<NavKey>(StatisticsKey)
    private val history = mutableListOf<NavKey>(HistoryKey)
    private val selected = mutableStateOf(Tab.STATISTICS)
    private val settings = mutableListOf<NavKey>(SettingsKey)
    private val shown = mutableStateOf(listOf(Tab.STATISTICS, Tab.HISTORY, Tab.SETTINGS))
    private val navigator = AppNavigator(
        mapOf(Tab.STATISTICS to statistics, Tab.HISTORY to history, Tab.SETTINGS to settings),
        selected,
        shown
    )

    @Test
    fun `screens open on the selected tab`() {
        navigator.push(LastSevenNightsKey)
        navigator.openNight(NightId("a"))
        navigator.select(Tab.HISTORY)
        navigator.openNight(NightId("b"))

        assertEquals(listOf(StatisticsKey, LastSevenNightsKey, NightDetailKey("a")), statistics)
        assertEquals(listOf(HistoryKey, NightDetailKey("b")), history)
        assertEquals(history, navigator.current)
    }

    @Test
    fun `switching tabs keeps each tab's stack, and selecting the tab again returns to its root`() {
        navigator.push(TrendsKey)
        navigator.select(Tab.HISTORY)
        navigator.select(Tab.STATISTICS)
        assertEquals(listOf(StatisticsKey, TrendsKey), navigator.current)

        navigator.select(Tab.STATISTICS)
        assertEquals(listOf<NavKey>(StatisticsKey), navigator.current)
    }

    @Test
    fun `back pops, then goes from another tab's root to the start tab, and stays at the start tab's root`() {
        navigator.select(Tab.HISTORY)
        navigator.openNight(NightId("n"))
        assertFalse(navigator.handlesRootBack) // NavDisplay pops above a root

        navigator.back()
        assertEquals(listOf<NavKey>(HistoryKey), history)
        assertTrue(navigator.handlesRootBack)

        navigator.back()
        assertEquals(Tab.STATISTICS, navigator.tab)
        assertFalse(navigator.handlesRootBack) // the system leaves the app

        navigator.back()
        assertEquals(Tab.STATISTICS, navigator.tab)
        assertEquals(listOf<NavKey>(StatisticsKey), statistics)
    }

    @Test
    fun `a link replaces its tab's stack, selects it, and leaves the other tab alone`() {
        navigator.push(CalendarKey)
        navigator.select(Tab.HISTORY)
        navigator.openNight(NightId("a"))

        navigator.open(AppRoute.LastSevenNights)
        assertEquals(Tab.STATISTICS, navigator.tab)
        assertEquals(listOf(StatisticsKey, LastSevenNightsKey), statistics)
        assertEquals(listOf(HistoryKey, NightDetailKey("a")), history)

        navigator.open(AppRoute.Night(NightId("b")))
        assertEquals(Tab.HISTORY, navigator.tab)
        assertEquals(listOf(HistoryKey, NightDetailKey("b")), history)
    }

    @Test
    fun `Back from the Settings tab's root goes to the start tab`() {
        navigator.select(Tab.SETTINGS)
        assertEquals(settings, navigator.current)
        assertTrue(navigator.handlesRootBack)

        navigator.back()

        assertEquals(Tab.STATISTICS, navigator.tab)
        assertEquals(listOf<NavKey>(SettingsKey), settings)
    }

    @Test
    fun `hiding the selected tab shows the first tab, and the hidden tab's stack waits`() {
        navigator.select(Tab.HISTORY)
        navigator.openNight(NightId("a"))

        navigator.show(listOf(Tab.SETTINGS, Tab.STATISTICS))

        assertEquals(Tab.SETTINGS, navigator.tab)
        assertEquals(listOf(Tab.SETTINGS, Tab.STATISTICS), navigator.tabs)
        assertEquals(listOf(HistoryKey, NightDetailKey("a")), history)
    }

    @Test
    fun `Back from a root goes to the first tab shown`() {
        navigator.show(listOf(Tab.SETTINGS, Tab.STATISTICS))
        navigator.select(Tab.STATISTICS)
        assertTrue(navigator.handlesRootBack)

        navigator.back()

        assertEquals(Tab.SETTINGS, navigator.tab)
        assertFalse(navigator.handlesRootBack)
    }

    @Test
    fun `a link to a tab that doesn't show does nothing`() {
        navigator.show(listOf(Tab.STATISTICS, Tab.SETTINGS))

        navigator.open(AppRoute.Night(NightId("a")))

        assertEquals(Tab.STATISTICS, navigator.tab)
        assertEquals(listOf<NavKey>(HistoryKey), history)
    }

    @Test
    fun `a selected tab that still shows stays selected`() {
        navigator.select(Tab.SETTINGS)
        navigator.show(listOf(Tab.SETTINGS, Tab.HISTORY))
        assertEquals(Tab.SETTINGS, navigator.tab)
    }
}
