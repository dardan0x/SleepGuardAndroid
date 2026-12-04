package com.dardan.sleepguard.core.domain.usecase

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.recording.NightRecorder
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.testing.FakeClipFileStore
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.FakeRecordingCheckpointStore
import com.dardan.sleepguard.core.testing.Sample
import java.io.IOException
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SweepStorageUseCaseTest {
    private val now = Instant.parse("2026-12-04T08:00:00Z")
    private val megabyte = 1_024L * 1_024L

    private fun night(daysAgo: Int, vararg clips: String) = Sample.night(
        id = NightId("$daysAgo-days-ago"),
        start = now.minus(daysAgo.days.toJavaDuration()),
        events = clips.mapIndexed { index, clip -> Sample.event((index * 600).seconds, clipFileName = clip) }
    )

    private val old = night(40, "old-a.m4a", "old-b.m4a")
    private val middle = night(3, "middle.m4a")
    private val recent = night(1, "recent.m4a")

    private val nights = FakeNightRepository(listOf(old, middle, recent))
    private val clips = FakeClipFileStore(
        mapOf(
            "old-a.m4a" to 2 * megabyte,
            "old-b.m4a" to 1 * megabyte,
            "middle.m4a" to 2 * megabyte,
            "recent.m4a" to 2 * megabyte
        )
    )
    private val checkpoints = FakeRecordingCheckpointStore()
    private val preferences = FakePreferencesStore(SleepPreferences(limitStorage = false, limitDays = false))
    private val recorder = MutableStateFlow<NightRecorder.State>(NightRecorder.State.Idle)

    private fun sweep(repository: NightRepository = nights) =
        SweepStorageUseCase(repository, clips, checkpoints, preferences, recorder, Clock.fixed(now, ZoneOffset.UTC))

    private suspend fun clipNames(night: Night) = nights.night(night.id).events.map { it.clipFileName }

    @Test
    fun `with the limits off, every night keeps its audio`() = runTest {
        sweep()()

        assertEquals(listOf("old-a.m4a", "old-b.m4a"), clipNames(old))
        assertEquals(4, clips.stored.size)
    }

    @Test
    fun `the day limit takes the audio of older nights, and keeps the nights`() = runTest {
        preferences.current.value = SleepPreferences(limitStorage = false, limitDays = true, maxDays = 30)

        sweep()()

        assertEquals(listOf(null, null), clipNames(old))
        assertEquals(listOf("middle.m4a"), clipNames(middle))
        assertEquals(setOf("middle.m4a", "recent.m4a"), clips.stored.keys)
        assertEquals(3, nights.nightFiles().size)
    }

    @Test
    fun `the size limit takes the oldest nights' audio until the rest fits`() = runTest {
        preferences.current.value =
            SleepPreferences(limitStorage = true, storageLimitMegabytes = 100, limitDays = false)
        clips.stored["recent.m4a"] = 99 * megabyte

        sweep()()

        assertEquals(listOf(null, null), clipNames(old))
        assertEquals(listOf(null), clipNames(middle))
        assertEquals(listOf("recent.m4a"), clipNames(recent))
        assertEquals(setOf("recent.m4a"), clips.stored.keys)
    }

    @Test
    fun `files no night names are removed`() = runTest {
        clips.stored["stray.wav"] = 10

        sweep()()

        assertEquals(listOf("stray.wav"), clips.removed)
    }

    @Test
    fun `the checkpointed night's clips are not leftovers`() = runTest {
        clips.stored["live.m4a"] = 10
        checkpoints.save(night(0, "live.m4a"))

        sweep()()

        assertTrue("live.m4a" in clips.stored)
    }

    @Test
    fun `nothing is swept while a night is under way`() = runTest {
        preferences.current.value = SleepPreferences(limitDays = true, maxDays = 7)
        clips.stored["being-written.wav"] = 10
        recorder.value = NightRecorder.State.Recording(now, NightRecorder.Phase.LISTENING)

        sweep()()

        assertEquals(listOf("old-a.m4a", "old-b.m4a"), clipNames(old))
        assertEquals(emptyList(), clips.removed)
    }

    @Test
    fun `when clearing the names fails, no file is removed`() = runTest {
        preferences.current.value = SleepPreferences(limitDays = true, maxDays = 7)
        val failing = object : NightRepository by nights {
            override suspend fun clearClips(ids: List<NightId>) = throw IOException("disk full")
        }

        assertFailsWith<IOException> { sweep(failing)() }

        assertEquals(emptyList(), clips.removed)
    }
}
