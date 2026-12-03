package com.dardan.sleepguard

import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.testing.FakeClipFileStore
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.MainDispatcherRule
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

    private val graph = AppGraph(Infrastructure(FakeNightRepository(), FakeClipFileStore()), Brand.configuration)

    @Test
    fun `every ViewModel factory builds`() {
        assertNotNull(graph.historyViewModel())
        assertNotNull(graph.nightDetailViewModel(NightId("n")))
        assertNotNull(graph.statisticsViewModel())
        assertNotNull(graph.trendsViewModel())
        assertNotNull(graph.calendarViewModel())
        assertNotNull(graph.lastSevenNightsViewModel())
        assertNotNull(graph.commitNight)
    }
}
