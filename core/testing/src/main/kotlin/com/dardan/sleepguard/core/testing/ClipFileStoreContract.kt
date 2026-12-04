package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.port.ClipFileStore
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.Test

/** What every [ClipFileStore] promises. The fake and the file adapter each extend this class. */
public abstract class ClipFileStoreContract {
    /** A store whose folder holds [files]: names and sizes in bytes. */
    protected abstract fun createStore(files: Map<String, Long>): ClipFileStore

    @Test
    public fun `an empty folder has no files`(): Unit = runTest {
        assertEquals(emptyMap(), createStore(emptyMap()).files())
    }

    @Test
    public fun `files are every file in the folder with its size`(): Unit = runTest {
        val files = mapOf("a.m4a" to 3L, "b.wav" to 10L, "empty.m4a" to 0L)

        assertEquals(files, createStore(files).files())
    }

    @Test
    public fun `removing takes the named files away, and a missing one is not an error`(): Unit = runTest {
        val kept = mapOf("b.m4a" to 2L)
        val store = createStore(kept + ("a.m4a" to 1L))

        store.remove(listOf("a.m4a", "gone.m4a"))

        assertEquals(kept, store.files())
    }
}
