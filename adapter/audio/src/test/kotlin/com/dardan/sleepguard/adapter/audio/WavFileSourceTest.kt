package com.dardan.sleepguard.adapter.audio

import com.dardan.sleepguard.core.domain.model.NightEventId
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class WavFileSourceTest {
    @get:Rule
    val temporary = TemporaryFolder()

    /** A WAV written the way clips are: 16 kHz mono 16-bit. */
    private fun wav(vararg samples: Short): File {
        val folder = temporary.newFolder()
        ClipWriter(folder).apply {
            start(NightEventId("input"))
            write(samples, samples.size)
            close()
        }
        return File(folder, "input.wav")
    }

    @Test
    fun `plays the file on a loop, paced by its own duration`() {
        val paced = mutableListOf<Long>()
        val source = WavFileSource(wav(1, 2, 3), pace = { paced += it })
        source.start {}
        val buffer = ShortArray(16)

        assertEquals(16, source.read(buffer, 16))
        assertEquals(listOf<Short>(1, 2, 3, 1, 2, 3, 1), buffer.take(7))
        assertEquals(listOf(1L), paced) // 16 frames at 16 kHz
        source.release()
    }

    @Test
    fun `chunks other than the format and the samples are skipped, as macOS writes them`() {
        val plain = wav(7, 8).readBytes()
        val junk = byteArrayOf(*"JUNK".toByteArray(), 6, 0, 0, 0, 0, 0, 0, 0, 0, 0)
        val file = temporary.newFile("say.wav")
        file.writeBytes(plain.copyOfRange(0, 12) + junk + plain.copyOfRange(12, plain.size))
        val source = WavFileSource(file, pace = {})
        source.start {}
        val buffer = ShortArray(3)
        assertEquals(3, source.read(buffer, 3))
        assertEquals(listOf<Short>(7, 8, 7), buffer.toList())
        source.release()
    }

    @Test
    fun `once stopped, reading ends`() {
        val source = WavFileSource(wav(1), pace = {})
        source.start {}
        source.stop()
        assertEquals(-1, source.read(ShortArray(4), 4))
        source.release()
    }

    @Test
    fun `only 16 kHz mono 16-bit is accepted`() {
        val file = wav(1, 2)
        val bytes = file.readBytes().also {
            it[24] = 0x44
            it[25] = 0xAC.toByte()
        } // 44100 Hz
        file.writeBytes(bytes)
        assertFailsWith<IllegalArgumentException> { WavFileSource(file, pace = {}).start {} }
    }
}
