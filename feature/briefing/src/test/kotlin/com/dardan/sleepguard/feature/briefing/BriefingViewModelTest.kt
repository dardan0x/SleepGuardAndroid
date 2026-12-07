package com.dardan.sleepguard.feature.briefing

import com.dardan.sleepguard.core.domain.briefing.BriefingTrend
import com.dardan.sleepguard.core.domain.briefing.LifestyleChip
import com.dardan.sleepguard.core.domain.briefing.LifestyleLog
import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.config.FeatureFlag
import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.testing.FakeLifestyleLogStore
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.FakeProfileStore
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import com.dardan.sleepguard.core.testing.Sample
import java.io.IOException
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.toJavaDuration
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test

class BriefingViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    /** 2001-01-03 08:00 UTC: the morning after the night of 2001-01-02. */
    private val now = Instant.parse("2001-01-03T08:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)

    private val preferences = FakePreferencesStore()
    private val logs = FakeLifestyleLogStore()
    private val config = MutableStateFlow(AppConfig.defaults(learn = null))

    /** A night that started [daysAfter] days after `Sample.start` (2001-01-01 23:00 UTC). */
    private fun nightOn(daysAfter: Int): Night =
        Sample.night(hours = 8.0, start = Sample.start.plus((daysAfter * 24).hours.toJavaDuration()))

    private fun briefing(vararg nights: Night) =
        BriefingViewModel(FakeNightRepository(nights.toList()), FakeProfileStore(), logs, preferences, config, clock)

    @Test
    fun `a new night opens the briefing about it`() {
        val state = assertIs<BriefingUiState.Showing>(briefing(nightOn(0), nightOn(1)).uiState.value)
        assertEquals(BriefingTrend.Steady, state.briefing.trend)
        assertTrue(state.briefing.survey != null)
    }

    @Test
    fun `nothing opens without a night, once shown, or when turned off`() {
        assertEquals(BriefingUiState.Hidden, briefing().uiState.value)
        preferences.current.value = SleepPreferences(lastBriefingShown = now.minusSeconds(60))
        assertEquals(BriefingUiState.Hidden, briefing(nightOn(1)).uiState.value)
        preferences.current.value = SleepPreferences(briefingEnabled = false)
        assertEquals(BriefingUiState.Hidden, briefing(nightOn(1)).uiState.value)
    }

    @Test
    fun `nothing opens while remote config turns the briefing off`() {
        config.value = config.value.copy(flags = mapOf(FeatureFlag.SLEEP_BRIEFING to false))
        assertEquals(BriefingUiState.Hidden, briefing(nightOn(0), nightOn(1)).uiState.value)
    }

    @Test
    fun `closing hides it and marks it shown`() {
        val viewModel = briefing(nightOn(1))
        viewModel.onClose()
        assertEquals(BriefingUiState.Hidden, viewModel.uiState.value)
        assertEquals(now, preferences.current.value.lastBriefingShown)
    }

    @Test
    fun `an answer is kept for the night, then it closes`() {
        val latest = nightOn(1)
        val viewModel = briefing(nightOn(0), latest)
        viewModel.onChip(LifestyleChip.EXERCISED)
        assertEquals(listOf(LifestyleLog(latest.start, setOf(LifestyleChip.EXERCISED))), logs.stored)
        assertEquals(BriefingUiState.Hidden, viewModel.uiState.value)
        assertEquals(now, preferences.current.value.lastBriefingShown)
    }

    @Test
    fun `an answer that can't be kept is said, and the sheet stays until closed`() {
        val viewModel = briefing(nightOn(0), nightOn(1))
        logs.failure = IOException("disk full")
        viewModel.onChip(LifestyleChip.EXERCISED)
        assertTrue(assertIs<BriefingUiState.Showing>(viewModel.uiState.value).answerFailed)
        assertNull(preferences.current.value.lastBriefingShown)
        viewModel.onClose()
        assertEquals(BriefingUiState.Hidden, viewModel.uiState.value)
    }

    @Test
    fun `answers that can't be read open nothing`() {
        logs.failure = IOException("unreadable")
        assertEquals(BriefingUiState.Hidden, briefing(nightOn(0), nightOn(1)).uiState.value)
    }

    @Test
    fun `a shown mark that can't be stored still closes the sheet`() {
        val viewModel = briefing(nightOn(1))
        preferences.failure = IOException("disk full")
        viewModel.onClose()
        assertEquals(BriefingUiState.Hidden, viewModel.uiState.value)
    }
}
