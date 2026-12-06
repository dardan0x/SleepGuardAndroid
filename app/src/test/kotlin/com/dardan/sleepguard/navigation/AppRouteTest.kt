package com.dardan.sleepguard.navigation

import com.dardan.sleepguard.core.domain.model.NightId
import kotlin.test.assertEquals
import org.junit.Test

class AppRouteTest {
    private fun parse(link: String) = AppRoute.parse(link, scheme = "sleepguard")

    @Test
    fun `a night link opens the night on the History tab, with History beneath`() {
        val route = parse("sleepguard://night/0b6f2c1e-8d3a-4c55-9a51-1f7e2d9c4b10")

        assertEquals(AppRoute.Night(NightId("0b6f2c1e-8d3a-4c55-9a51-1f7e2d9c4b10")), route)
        assertEquals(Tab.HISTORY, route.tab)
        assertEquals(listOf(HistoryKey, NightDetailKey("0b6f2c1e-8d3a-4c55-9a51-1f7e2d9c4b10")), route.backStack())
    }

    @Test
    fun `the last 7 nights link opens them over the dashboard`() {
        val route = parse("sleepguard://last7nights")

        assertEquals(AppRoute.LastSevenNights, route)
        assertEquals(Tab.STATISTICS, route.tab)
        assertEquals(listOf(StatisticsKey, LastSevenNightsKey), route.backStack())
    }

    @Test
    fun `the start link opens the prestart over the dashboard, and never starts a night by itself`() {
        val route = parse("sleepguard://start")

        assertEquals(AppRoute.StartRecording, route)
        assertEquals(listOf(StatisticsKey, PrestartKey), route.backStack())
    }

    @Test
    fun `the scheme is the brand's`() {
        assertEquals(AppRoute.Home, parse("sleepguardlite://night/abc"))
        assertEquals(AppRoute.Night(NightId("abc")), AppRoute.parse("sleepguardlite://night/abc", "sleepguardlite"))
    }

    @Test
    fun `anything else opens the start tab`() {
        listOf(
            "sleepguard://night",
            "sleepguard://night/",
            "sleepguard://night/abc/extra",
            "sleepguard://nights/abc",
            "sleepguard://night/..",
            "sleepguard://night/a%2Fb",
            "sleepguard://last7nights/extra",
            "sleepguard://start/now",
            "https://night/abc",
            "not a link",
            ""
        ).forEach { link -> assertEquals(AppRoute.Home, parse(link), link) }
    }

    @Test
    fun `a route starts its own tab's stack and leaves the others at their roots`() {
        assertEquals(
            mapOf(
                Tab.STATISTICS to listOf(StatisticsKey),
                Tab.HISTORY to listOf(HistoryKey, NightDetailKey("n")),
                Tab.LEARN to listOf(LearnKey),
                Tab.SETTINGS to listOf(SettingsKey)
            ),
            AppRoute.Night(NightId("n")).stacks()
        )
        assertEquals(
            mapOf(
                Tab.STATISTICS to listOf(StatisticsKey),
                Tab.HISTORY to listOf(HistoryKey),
                Tab.LEARN to listOf(LearnKey),
                Tab.SETTINGS to listOf(SettingsKey)
            ),
            AppRoute.Home.stacks()
        )
    }
}
