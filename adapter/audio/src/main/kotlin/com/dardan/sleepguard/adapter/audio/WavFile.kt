package com.dardan.sleepguard.adapter.audio

import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * A clip being written: 16 kHz mono 16-bit PCM in a WAV file. The header's sizes are
 * filled in by [close], so a clip cut off by a crash is still a readable file up to its
 * last complete header (the sizes read as zero).
 */
internal class WavFile private constructor(val file: File) {
    private val output = RandomAccessFile(file, "rw")
    private var dataBytes = 0
    private var bytes = ByteArray(0)

    init {
        output.setLength(0)
        output.write(header(dataBytes = 0))
    }

    fun write(pcm: ShortArray, count: Int) {
        if (bytes.size < count * 2) bytes = ByteArray(count * 2)
        ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(pcm, 0, count)
        output.write(bytes, 0, count * 2)
        dataBytes += count * 2
    }

    fun close() {
        output.seek(0)
        output.write(header(dataBytes))
        output.close()
    }

    companion object {
        const val HEADER_BYTES = 44
        private const val BITS = 16
        private const val BITS_PER_BYTE = 8
        private const val BYTES_PER_FRAME = BITS / BITS_PER_BYTE
        private const val PCM = 1
        private const val FMT_CHUNK_BYTES = 16
        private const val RIFF_OVERHEAD = 36

        fun create(file: File): WavFile = WavFile(file)

        fun header(dataBytes: Int): ByteArray = ByteBuffer.allocate(HEADER_BYTES).order(ByteOrder.LITTLE_ENDIAN)
            .put("RIFF".toByteArray()).putInt(RIFF_OVERHEAD + dataBytes).put("WAVE".toByteArray())
            .put("fmt ".toByteArray()).putInt(FMT_CHUNK_BYTES).putShort(PCM.toShort()).putShort(1)
            .putInt(AudioFormat16k.SAMPLE_RATE).putInt(AudioFormat16k.SAMPLE_RATE * BYTES_PER_FRAME)
            .putShort(BYTES_PER_FRAME.toShort()).putShort(BITS.toShort())
            .put("data".toByteArray()).putInt(dataBytes)
            .array()
    }
}
