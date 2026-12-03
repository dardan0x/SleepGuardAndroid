package com.dardan.sleepguard.adapter.audio

import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Debug builds only: a 16 kHz mono 16-bit WAV file played as if it were the microphone,
 * in real time and on a loop, so an emulator can be tested with known sound. Everything
 * after the source (levels, YAMNet, detection, clips) is the same as for a real night.
 */
internal class WavFileSource(
    private val file: File,
    /** Waits out the audio's own duration; tests pass a no-op to read at full speed. */
    private val pace: (millis: Long) -> Unit = Thread::sleep
) : PcmSource {
    private lateinit var input: RandomAccessFile
    private var dataStart = 0L
    private var dataEnd = 0L

    @Volatile
    private var stopped = false

    override fun start(onSilenced: (Boolean) -> Unit) {
        input = RandomAccessFile(file, "r")
        input.seek(RIFF_HEADER)
        var mono16k = false
        // Chunks follow the RIFF header: "fmt " says the format, "data" holds the samples; skip the rest.
        while (input.filePointer + CHUNK_HEADER <= input.length()) {
            val header = ByteArray(CHUNK_HEADER).also(input::readFully)
            val id = String(header, 0, ID_BYTES, Charsets.US_ASCII)
            val size = ByteBuffer.wrap(header, ID_BYTES, ID_BYTES).order(ByteOrder.LITTLE_ENDIAN).int.toLong()
            when (id) {
                "fmt " -> {
                    val format = ByteArray(FMT_BYTES).also(input::readFully)
                    mono16k = isMono16k(ByteBuffer.wrap(format).order(ByteOrder.LITTLE_ENDIAN))
                    input.seek(input.filePointer - FMT_BYTES + size + size % 2)
                }

                "data" -> {
                    dataStart = input.filePointer
                    dataEnd = minOf(input.length(), dataStart + size)
                    break
                }

                else -> input.seek(input.filePointer + size + size % 2)
            }
        }
        require(mono16k && dataEnd > dataStart) { "${file.name} must be a 16 kHz mono 16-bit WAV with samples" }
    }

    private fun isMono16k(format: ByteBuffer): Boolean = format.getShort(FMT_CHANNELS).toInt() == 1 &&
        format.getInt(FMT_SAMPLE_RATE) == AudioFormat16k.SAMPLE_RATE &&
        format.getShort(FMT_BITS).toInt() == BITS_PER_SAMPLE

    override fun read(into: ShortArray, count: Int): Int {
        if (stopped) return -1
        val bytes = ByteArray(count * 2)
        var filled = 0
        while (filled < bytes.size) {
            if (input.filePointer >= dataEnd) input.seek(dataStart)
            val read = input.read(bytes, filled, minOf(bytes.size - filled, (dataEnd - input.filePointer).toInt()))
            if (read <= 0) break
            filled += read
        }
        val frames = filled / 2
        ByteBuffer.wrap(bytes, 0, frames * 2).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(into, 0, frames)
        pace(frames * MILLIS_PER_SECOND / AudioFormat16k.SAMPLE_RATE)
        return frames
    }

    override fun stop() {
        stopped = true
    }

    override fun release() {
        input.close()
    }

    private companion object {
        const val RIFF_HEADER = 12L
        const val CHUNK_HEADER = 8
        const val ID_BYTES = 4
        const val FMT_BYTES = 16
        const val FMT_CHANNELS = 2
        const val FMT_SAMPLE_RATE = 4
        const val FMT_BITS = 14
        const val BITS_PER_SAMPLE = 16
        const val MILLIS_PER_SECOND = 1000L
    }
}
