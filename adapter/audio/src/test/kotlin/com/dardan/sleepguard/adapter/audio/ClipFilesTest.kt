package com.dardan.sleepguard.adapter.audio

import com.dardan.sleepguard.core.domain.model.NightEventId
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Clips: their names, their WAV files, and what closing or discarding leaves behind. */
class ClipFilesTest {
    @get:Rule
    val temporary = TemporaryFolder()

    private val id = NightEventId("3f2a")

    @Test
    fun `a clip is named for its event, raw then compressed`() {
        assertEquals("3f2a.wav", ClipWriter.rawName(id))
        assertEquals("3f2a.m4a", ClipWriter.compressedName("3f2a.wav"))
    }

    @Test
    fun `a closed clip is a WAV of what was written`() {
        val folder = temporary.newFolder()
        val writer = ClipWriter(folder)
        writer.start(id)
        writer.write(shortArrayOf(1, -2, 3, 99), 3)
        assertEquals("3f2a.wav", writer.close())

        val bytes = File(folder, "3f2a.wav").readBytes()
        assertEquals(WavFile.HEADER_BYTES + 6, bytes.size)
        val wav = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals("RIFF", String(bytes, 0, 4))
        assertEquals(36 + 6, wav.getInt(4))
        assertEquals("WAVE", String(bytes, 8, 4))
        assertEquals(1, wav.getShort(22).toInt()) // mono
        assertEquals(16_000, wav.getInt(24))
        assertEquals(16, wav.getShort(34).toInt())
        assertEquals("data", String(bytes, 36, 4))
        assertEquals(6, wav.getInt(40))
        assertEquals(listOf<Short>(1, -2, 3), (0 until 3).map { wav.getShort(44 + it * 2) })
    }

    @Test
    fun `nothing open closes to nothing, and nothing is written`() {
        val folder = temporary.newFolder()
        val writer = ClipWriter(folder)
        writer.write(shortArrayOf(1), 1)
        assertNull(writer.close())
        assertTrue(folder.list().isNullOrEmpty())
    }

    @Test
    fun `discarding deletes the clip, and starting another discards the open one`() {
        val folder = temporary.newFolder()
        val writer = ClipWriter(folder)
        writer.start(NightEventId("a"))
        writer.start(NightEventId("b"))
        assertFalse(File(folder, "a.wav").exists())
        writer.discard()
        assertTrue(folder.list().isNullOrEmpty())
    }

    @Test
    fun `16-bit PCM becomes −1 to 1`() {
        val floats = FloatArray(3)
        AudioFormat16k.toFloats(shortArrayOf(Short.MIN_VALUE, 0, 16_384), 3, floats)
        assertEquals(listOf(-1f, 0f, 0.5f), floats.toList())
    }
}
