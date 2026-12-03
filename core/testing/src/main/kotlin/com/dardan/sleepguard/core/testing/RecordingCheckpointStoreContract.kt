package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.test.runTest
import org.junit.Test

/**
 * What every [RecordingCheckpointStore] promises. The fake and the file adapter each
 * extend this class, so the fake can't drift from the real thing.
 */
public abstract class RecordingCheckpointStoreContract {
    protected abstract fun createStore(): RecordingCheckpointStore

    private val first = Sample.night(hours = 1.0 / 60)
    private val latest = first.copy(
        end = Sample.at(2.minutes),
        events = listOf(Sample.event(at = 10.seconds, clipFileName = "a.m4a"))
    )

    @Test
    public fun `an empty store loads nothing`(): Unit = runTest {
        assertNull(createStore().load())
    }

    @Test
    public fun `a saved night loads back equal, and a newer save replaces it`(): Unit = runTest {
        val store = createStore()
        store.save(first)
        assertEquals(first, store.load())
        store.save(latest)
        assertEquals(latest, store.load())
    }

    @Test
    public fun `clear removes it`(): Unit = runTest {
        val store = createStore()
        store.save(latest)
        store.clear()
        assertNull(store.load())
    }
}
