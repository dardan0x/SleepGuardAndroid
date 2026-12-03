package com.dardan.sleepguard.core.domain.usecase

import com.dardan.sleepguard.core.testing.FakeClipFileStore
import com.dardan.sleepguard.core.testing.FakeRecordingCheckpointStore
import com.dardan.sleepguard.core.testing.Sample
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.test.runTest

/** Ported from the iOS app's `RecoveryTests`. */
class RecoverInterruptedNightUseCaseTest {
    @Test
    fun `a night with events is offered and its checkpoint kept`() = runTest {
        val night = Sample.night(events = listOf(Sample.event(600.seconds)))
        val checkpoints = FakeRecordingCheckpointStore(night)

        assertEquals(night, RecoverInterruptedNightUseCase(checkpoints)())
        assertEquals(night, checkpoints.night)
    }

    /** The iOS app's rule: a night without events isn't worth asking about. */
    @Test
    fun `a night without events is cleared silently`() = runTest {
        val checkpoints = FakeRecordingCheckpointStore(Sample.night())

        assertNull(RecoverInterruptedNightUseCase(checkpoints)())
        assertNull(checkpoints.night)
    }

    @Test
    fun `nothing to recover`() = runTest {
        val checkpoints = FakeRecordingCheckpointStore()

        assertNull(RecoverInterruptedNightUseCase(checkpoints)())
        assertEquals(0, checkpoints.clears)
    }
}

class DiscardRecordingUseCaseTest {
    @Test
    fun `discarding removes the clips, then the checkpoint`() = runTest {
        val night = Sample.night(
            events = listOf(Sample.event(0.seconds, clipFileName = "a.m4a"), Sample.event(600.seconds))
        )
        val checkpoints = FakeRecordingCheckpointStore(night)
        val clips = FakeClipFileStore()

        DiscardRecordingUseCase(checkpoints, clips)(night)

        assertEquals(listOf("a.m4a"), clips.removed)
        assertNull(checkpoints.night)
    }

    @Test
    fun `discarding with no night clears the checkpoint`() = runTest {
        val checkpoints = FakeRecordingCheckpointStore(Sample.night())
        val clips = FakeClipFileStore()

        DiscardRecordingUseCase(checkpoints, clips)(null)

        assertEquals(emptyList(), clips.removed)
        assertEquals(1, checkpoints.clears)
    }
}
