package com.dardan.sleepguard.adapter.persistence.files

import com.dardan.sleepguard.core.domain.port.ClipFileStore
import com.dardan.sleepguard.core.testing.ClipFileStoreContract
import java.io.File
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** The file adapter keeps the same promises as the fake ([ClipFileStoreContract]), on a temporary folder. */
class FileClipStoreTest : ClipFileStoreContract() {
    @get:Rule
    val temporary = TemporaryFolder()

    private val clips: File by lazy { temporary.newFolder("clips") }

    override fun createStore(files: Map<String, Long>): ClipFileStore {
        files.forEach { (name, size) -> File(clips, name).writeBytes(ByteArray(size.toInt())) }
        return FileClipStore(clips, Dispatchers.Unconfined)
    }

    @Test
    fun `a folder inside is not a file`() = runTest {
        File(clips, "nested").mkdirs()

        assertEquals(mapOf("a.m4a" to 2L), createStore(mapOf("a.m4a" to 2L)).files())
    }

    @Test
    fun `a folder that can't be listed throws`() = runTest {
        val missing = File(temporary.root, "missing")

        assertFailsWith<IOException> { FileClipStore(missing, StandardTestDispatcher(testScheduler)).files() }
    }

    @Test
    fun `removes the named clips and only those`() = runTest {
        listOf("a.m4a", "b.m4a", "c.m4a").forEach { File(clips, it).writeText("clip") }

        FileClipStore(clips, StandardTestDispatcher(testScheduler)).remove(listOf("a.m4a", "c.m4a"))

        assertEquals(listOf("b.m4a"), clips.list()?.toList())
    }

    @Test
    fun `a missing clip is not an error`() = runTest {
        File(clips, "kept.m4a").writeText("clip")

        FileClipStore(clips, StandardTestDispatcher(testScheduler)).remove(listOf("gone.m4a"))

        assertEquals(listOf("kept.m4a"), clips.list()?.toList())
    }

    @Test
    fun `refuses names that are not plain file names`() = runTest {
        val outside = temporary.newFile("outside.m4a")
        val nested = File(clips, "nested").apply { mkdirs() }.resolve("inner.m4a").apply { writeText("clip") }
        val empty = File(clips, "empty").apply { mkdirs() }

        FileClipStore(clips, StandardTestDispatcher(testScheduler))
            .remove(listOf("../outside.m4a", outside.absolutePath, "nested/inner.m4a", "empty/..", ".", "..", "", " "))

        assertTrue(outside.exists())
        assertTrue(nested.exists())
        assertTrue(empty.exists())
        assertTrue(clips.exists())
    }
}
