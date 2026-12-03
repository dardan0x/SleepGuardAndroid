package com.dardan.sleepguard.navigation

import com.dardan.sleepguard.core.domain.model.NightId
import kotlin.test.assertEquals
import org.junit.Test

class AppRouteTest {
    private fun parse(link: String) = AppRoute.parse(link, scheme = "sleepguard")

    @Test
    fun `a night link opens the night with History beneath`() {
        val route = parse("sleepguard://night/0b6f2c1e-8d3a-4c55-9a51-1f7e2d9c4b10")

        assertEquals(AppRoute.Night(NightId("0b6f2c1e-8d3a-4c55-9a51-1f7e2d9c4b10")), route)
        assertEquals(listOf(HistoryKey, NightDetailKey("0b6f2c1e-8d3a-4c55-9a51-1f7e2d9c4b10")), route.backStack())
    }

    @Test
    fun `the scheme is the brand's`() {
        assertEquals(AppRoute.History, parse("sleepguardlite://night/abc"))
        assertEquals(AppRoute.Night(NightId("abc")), AppRoute.parse("sleepguardlite://night/abc", "sleepguardlite"))
    }

    @Test
    fun `anything else opens History`() {
        listOf(
            "sleepguard://night",
            "sleepguard://night/",
            "sleepguard://night/abc/extra",
            "sleepguard://nights/abc",
            "sleepguard://night/..",
            "sleepguard://night/a%2Fb",
            "https://night/abc",
            "not a link",
            ""
        ).forEach { link -> assertEquals(AppRoute.History, parse(link), link) }
    }

    @Test
    fun `History is its own back stack`() {
        assertEquals(listOf(HistoryKey), AppRoute.History.backStack())
    }
}
