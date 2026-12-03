package com.dardan.sleepguard.adapter.persistence.files

import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FileClipStoreTest {
    @get:Rule
    val temporary = TemporaryFolder()

    private val clips: File by lazy { temporary.newFolder("clips") }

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
