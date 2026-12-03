package com.dardan.sleepguard.adapter.persistence.files

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.RecordingGap
import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import com.dardan.sleepguard.core.domain.model.SnoreBurst
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore
import com.dardan.sleepguard.core.testing.RecordingCheckpointStoreContract
import com.dardan.sleepguard.core.testing.Sample
import java.io.File
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The file store keeps the contract's promises, and survives what a phone does to files. */
@OptIn(ExperimentalCoroutinesApi::class) // UnconfinedTestDispatcher: a store is made outside runTest
@RunWith(RobolectricTestRunner::class)
class FileCheckpointStoreTest : RecordingCheckpointStoreContract() {
    @get:Rule
    val temporary = TemporaryFolder()

    private val folder: File by lazy { temporary.newFolder("checkpoint") }
    private val file: File by lazy { File(folder, "recording-checkpoint.json") }

    override fun createStore(): RecordingCheckpointStore = FileCheckpointStore(file, UnconfinedTestDispatcher())

    @Test
    fun `every field of a night survives the round trip`() = runTest {
        val event = Sample.event(
            at = 600.seconds,
            bursts = listOf(SnoreBurst(Duration.ZERO, 2.5.seconds)),
            clipFileName = "a.m4a"
        ).copy(averageConfidence = 0.7, averageSpectralScore = 0.4, dominantFrequency = 215.0, lowFreqRatio = 0.8)
        val night = Sample.night(
            events = listOf(event, Sample.event(at = 1200.seconds, category = SoundCategory.SLEEP_TALKING)),
            gaps = listOf(RecordingGap(60.seconds, 30.seconds, kind = RecordingGap.Kind.INTERRUPTION)),
            stages = listOf(SleepStageSegment(SleepStage.REM, Duration.ZERO, 30.minutes))
        ).copy(averageDb = -48.25, peakDb = -12.5, endReason = Night.EndReason.LOW_BATTERY)
        val store = createStore()

        store.save(night)

        assertEquals(night, store.load())
    }

    @Test
    fun `a damaged checkpoint is nothing to recover`() = runTest {
        file.writeText("""{"version": 1, "id": """)
        assertNull(createStore().load())
    }

    @Test
    fun `a failed write throws and keeps the previous checkpoint`() = runTest {
        val store = createStore()
        val first = Sample.night()
        store.save(first)
        folder.setWritable(false)
        try {
            assertFailsWith<IOException> { store.save(Sample.night(hours = 9.0)) }
        } finally {
            folder.setWritable(true)
        }
        assertEquals(first, store.load())
    }
}
