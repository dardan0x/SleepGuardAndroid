package com.dardan.sleepguard.feature.nightdetail

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.testing.FakeClipPlayer
import com.dardan.sleepguard.core.testing.FakeClipWaveformSource
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import com.dardan.sleepguard.core.testing.Sample
import com.dardan.sleepguard.feature.nightdetail.PlayerUiState.Audio
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Rule
import org.junit.Test

/** The iOS app's `PlayerViewModelTests` behaviour, with the fakes. */
@OptIn(ExperimentalCoroutinesApi::class)
class PlayerViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    // One snoring episode of two events (the second, longer, represents it), and a talking event.
    private val first = Sample.event(at = 600.seconds, duration = 20.seconds, clipFileName = "first.m4a")
    private val second = Sample.event(at = 700.seconds, duration = 30.seconds, clipFileName = "second.m4a")
    private val talking = Sample.event(at = 3600.seconds, duration = 10.seconds, category = SoundCategory.SLEEP_TALKING)
    private val night = Sample.night(id = NightId("n"), events = listOf(first, second, talking))

    // The second file is shorter than its event: playback clamps to it.
    private val player = FakeClipPlayer(mapOf("first.m4a" to 20.seconds, "second.m4a" to 25.seconds))
    private val waveforms = FakeClipWaveformSource(mapOf("first.m4a" to listOf(0.5f), "second.m4a" to listOf(1f)))
    private val store = ViewModelStore()

    private fun viewModel(event: NightEventId = second.id): PlayerViewModel {
        val factory = viewModelFactory {
            initializer { PlayerViewModel(night.id, event, FakeNightRepository(listOf(night)), player, waveforms) }
        }
        return ViewModelProvider.create(store, factory)[PlayerViewModel::class]
    }

    private val PlayerViewModel.loaded get() = uiState.value as PlayerUiState.Loaded
    private val PlayerViewModel.playback get() = loaded.playback

    @Test
    fun `a snoring row plays its episode, from the tapped event, clamped to the file`() {
        val model = viewModel()
        assertEquals(listOf(first.id, second.id), model.loaded.clips.map { it.id })
        assertEquals(SoundCategory.SNORING, model.loaded.kind)
        assertEquals(1, model.playback.index)
        assertEquals(Audio.READY, model.playback.audio)
        assertTrue(model.playback.isPlaying)
        assertEquals(FakeClipPlayer.Played("second.m4a", 0.seconds, 25.seconds), player.played.single())
        assertEquals(listOf(1f), model.playback.waveform)
        assertEquals(50.seconds, model.playback.totalDuration)
    }

    @Test
    fun `a finished clip plays the next, and after the last it stops at the start`() {
        val model = viewModel()
        model.onSelect(0)
        player.finishSegment()
        assertEquals(1, model.playback.index)
        assertTrue(model.playback.isPlaying)
        assertEquals("second.m4a", player.played.last().fileName)
        player.finishSegment()
        assertEquals(0, model.playback.index)
        assertFalse(model.playback.isPlaying)
        assertEquals(Audio.READY, model.playback.audio)
    }

    @Test
    fun `a clip's own event, not the episode's longest, plays alone`() {
        assertEquals(listOf(first.id), viewModel(first.id).loaded.clips.map { it.id })
    }

    @Test
    fun `pause keeps the place, and play goes on from it`() {
        val model = viewModel()
        player.position = 7.seconds
        model.onTogglePlayback()
        assertFalse(model.playback.isPlaying)
        assertEquals(27.seconds, model.playback.currentTime)
        model.onTogglePlayback()
        assertEquals(FakeClipPlayer.Played("second.m4a", 7.seconds, 18.seconds), player.played.last())
    }

    @Test
    fun `seeking across clips opens the other clip and keeps playing there`() {
        val model = viewModel()
        model.onSeek(0.2) // 10 s of 50: 10 s into the first clip
        assertEquals(0, model.playback.index)
        assertEquals(10.seconds, model.playback.currentTime)
        assertEquals(FakeClipPlayer.Played("first.m4a", 10.seconds, 10.seconds), player.played.last())
    }

    @Test
    fun `skipping back 15 seconds stops at the start`() {
        val model = viewModel()
        model.onSelect(0)
        player.position = 5.seconds
        model.onSkip(forward = false)
        assertEquals(0.seconds, model.playback.currentTime)
        assertEquals(FakeClipPlayer.Played("first.m4a", 0.seconds, 20.seconds), player.played.last())
    }

    @Test
    fun `the position follows the player while it plays`() {
        val model = viewModel()
        player.position = 3.seconds
        main.dispatcher.scheduler.advanceTimeBy(150)
        assertEquals(23.seconds, model.playback.currentTime)
    }

    @Test
    fun `an interruption stops playing where it was`() {
        val model = viewModel()
        player.position = 4.seconds
        player.interrupt()
        assertFalse(model.playback.isPlaying)
        assertEquals(24.seconds, model.playback.currentTime)
    }

    @Test
    fun `an event without a clip has no audio, and a missing event is not found`() {
        assertEquals(Audio.NONE, viewModel(talking.id).playback.audio)
        assertTrue(player.played.isEmpty())
        store.clear()
        assertEquals(PlayerUiState.NotFound, viewModel(NightEventId("gone")).uiState.value)
    }

    @Test
    fun `a waveform read for a clip no longer current is dropped`() {
        waveforms.hold = true
        val model = viewModel()
        assertTrue(model.playback.isLoadingWaveform)
        model.onSelect(0)
        waveforms.release()
        assertEquals(listOf(0.5f), model.playback.waveform)
        assertFalse(model.playback.isLoadingWaveform)
    }

    @Test
    fun `enhanced audio reaches the player, and closing frees it`() {
        val model = viewModel()
        model.onEnhancedChange(false)
        assertFalse(player.isEnhanced)
        assertFalse(model.playback.isEnhanced)
        store.clear()
        assertTrue(player.released)
    }
}
