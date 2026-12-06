package com.dardan.sleepguard.feature.recording

import com.dardan.sleepguard.core.domain.interrupter.InterrupterSounds
import com.dardan.sleepguard.core.domain.interrupter.Melody
import com.dardan.sleepguard.core.domain.interrupter.SnoreInterrupterMode
import com.dardan.sleepguard.core.domain.port.MelodyPlaybackException
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.testing.FakeCustomMelodyStore
import com.dardan.sleepguard.core.testing.FakeMelodyPlayer
import com.dardan.sleepguard.core.testing.FakeMelodyRecorder
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test

/** The prestart's Snore Interrupter: its row, its sheet, the sound picker's preview and one's own recordings. */
class PrestartInterrupterTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val preferences = FakePreferencesStore(
        SleepPreferences(interrupterMode = SnoreInterrupterMode.FIFTEEN_SECONDS, melodyId = 3)
    )
    private val players = mutableListOf<FakeMelodyPlayer>()
    private var failure: MelodyPlaybackException? = null

    private val mine = Melody(100, "custom_100.m4a", customName = "Snore stopper")
    private val recordings = FakeCustomMelodyStore(listOf(mine))
    private val sounds = InterrupterSounds(
        newPlayer = {
            FakeMelodyPlayer().also {
                it.failure = failure
                players += it
            }
        },
        newRecorder = ::FakeMelodyRecorder,
        recordings = recordings
    )

    private val viewModel by lazy { PrestartViewModel({ true }, preferences, sounds) }

    private val interrupter get() = viewModel.uiState.value.interrupter
    private val draft get() = interrupter?.editing

    @Test
    fun `a brand without the interrupter has no row`() {
        assertNull(PrestartViewModel({ true }, preferences).uiState.value.interrupter)
    }

    @Test
    fun `the row shows the stored choice, and Save stores what the sheet chose`() {
        assertEquals(InterrupterUiState(SnoreInterrupterMode.FIFTEEN_SECONDS, melodyId = 3, listOf(mine)), interrupter)

        viewModel.onInterrupterOpened()
        assertEquals(InterrupterDraft(SnoreInterrupterMode.FIFTEEN_SECONDS, melodyId = 3), draft)
        viewModel.onInterrupterModeSelected(SnoreInterrupterMode.ALWAYS)
        viewModel.onInterrupterSaved()

        assertEquals(InterrupterUiState(SnoreInterrupterMode.ALWAYS, melodyId = 3, listOf(mine)), interrupter)
        assertEquals(SnoreInterrupterMode.ALWAYS, preferences.current.value.interrupterMode)
    }

    @Test
    fun `Cancel keeps what was stored`() {
        viewModel.onInterrupterOpened()
        viewModel.onInterrupterModeSelected(SnoreInterrupterMode.NEVER)
        viewModel.onInterrupterCancelled()

        assertEquals(InterrupterUiState(SnoreInterrupterMode.FIFTEEN_SECONDS, melodyId = 3, listOf(mine)), interrupter)
        assertEquals(SnoreInterrupterMode.FIFTEEN_SECONDS, preferences.current.value.interrupterMode)
    }

    @Test
    fun `a stored recording since deleted opens the sheet on the default it plays`() {
        preferences.current.value = preferences.current.value.copy(melodyId = 101)

        viewModel.onInterrupterOpened()

        assertEquals(InterrupterDraft(SnoreInterrupterMode.FIFTEEN_SECONDS, Melody.DEFAULT_ID), draft)
    }

    @Test
    fun `a choice that can't be stored shows as it was`() {
        preferences.failure = IOException("disk")
        viewModel.onInterrupterOpened()
        viewModel.onInterrupterModeSelected(SnoreInterrupterMode.ALWAYS)
        viewModel.onInterrupterSaved()

        assertEquals(InterrupterUiState(SnoreInterrupterMode.FIFTEEN_SECONDS, melodyId = 3, listOf(mine)), interrupter)
    }

    @Test
    fun `a melody tapped is chosen and previewed once, and its player is freed when it ends`() {
        viewModel.onInterrupterOpened()
        viewModel.onSoundOpened()
        viewModel.onMelodySelected(9)

        assertEquals(
            InterrupterDraft(SnoreInterrupterMode.FIFTEEN_SECONDS, 9, choosingSound = true, previewingId = 9),
            draft
        )
        assertEquals(listOf(Melody.resolve(9, emptyList()) to false), players.single().starts)

        players.single().finish()
        assertNull(draft?.previewingId)
        assertTrue(players.single().isReleased)
    }

    @Test
    fun `another melody, or leaving the picker, stops the preview`() {
        viewModel.onInterrupterOpened()
        viewModel.onSoundOpened()
        viewModel.onMelodySelected(1)
        viewModel.onMelodySelected(2)
        assertTrue(players[0].isReleased)
        assertEquals(2, draft?.previewingId)

        viewModel.onSoundDone()
        assertTrue(players[1].isReleased)
        assertEquals(InterrupterDraft(SnoreInterrupterMode.FIFTEEN_SECONDS, melodyId = 2), draft)
    }

    @Test
    fun `a melody that can't play stays chosen`() {
        viewModel.onInterrupterOpened()
        viewModel.onSoundOpened()
        failure = MelodyPlaybackException("gone")
        viewModel.onMelodySelected(5)

        assertEquals(5, draft?.melodyId)
        assertNull(draft?.previewingId)
    }

    @Test
    fun `one's own recording previews as itself`() {
        viewModel.onInterrupterOpened()
        viewModel.onSoundOpened()
        viewModel.onMelodySelected(mine.id)

        assertEquals(listOf(mine to false), players.single().starts)
    }

    @Test
    fun `the picker lists recordings as they are kept and deleted`() {
        val kept = Melody(101, "custom_101.m4a", customName = "Another")
        recordings.recordings.value = listOf(mine, kept)
        assertEquals(listOf(mine, kept), interrupter?.recordings)

        viewModel.onInterrupterOpened()
        viewModel.onMelodyDeleted(kept)
        assertEquals(listOf(mine), interrupter?.recordings)
        assertEquals(3, draft?.melodyId)
    }

    @Test
    fun `deleting the chosen recording chooses the default`() {
        viewModel.onInterrupterOpened()
        viewModel.onSoundOpened()
        viewModel.onMelodySelected(mine.id)
        viewModel.onMelodyDeleted(mine)

        assertEquals(Melody.DEFAULT_ID, draft?.melodyId)
        assertTrue(players.single().isReleased)
        assertEquals(emptyList(), recordings.recordings.value)
    }

    @Test
    fun `Record yours opens the Record page over the picker, stopping the preview`() {
        viewModel.onInterrupterOpened()
        viewModel.onSoundOpened()
        viewModel.onMelodySelected(1)
        viewModel.onRecordOpened()
        assertTrue(players.single().isReleased)
        assertEquals(true, draft?.recordingSound)

        viewModel.onRecordClosed()
        assertEquals(InterrupterDraft(SnoreInterrupterMode.FIFTEEN_SECONDS, 1, choosingSound = true), draft)
    }

    @Test
    fun `recordings that can't be read leave the built-ins`() {
        recordings.failure = IOException("unreadable")
        assertEquals(emptyList(), interrupter?.recordings)
    }
}
