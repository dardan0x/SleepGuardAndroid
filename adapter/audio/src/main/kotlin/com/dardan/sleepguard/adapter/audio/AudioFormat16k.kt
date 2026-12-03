package com.dardan.sleepguard.adapter.audio

/**
 * The one capture format: 16 kHz mono, 16-bit PCM. YAMNet takes 16 kHz, so nothing is
 * resampled; clips are written in it too.
 */
internal object AudioFormat16k {
    const val SAMPLE_RATE = 16_000

    /** Frames per read: 32 ms, about 31 buffers a second, above the 20 Hz detection runs on. */
    const val BUFFER_FRAMES = 512

    private const val FULL_SCALE = 32_768f

    /** 16-bit PCM to −1…1, into [into]. */
    fun toFloats(pcm: ShortArray, count: Int, into: FloatArray) {
        for (index in 0 until count) into[index] = pcm[index] / FULL_SCALE
    }
}
