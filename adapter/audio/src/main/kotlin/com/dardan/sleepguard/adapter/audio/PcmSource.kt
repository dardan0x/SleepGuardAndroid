package com.dardan.sleepguard.adapter.audio

/**
 * Where a night's 16 kHz mono 16-bit audio comes from: the microphone, or (debug builds)
 * a WAV file standing in for it on an emulator. Read from one thread.
 */
internal interface PcmSource {
    /** Starts; throws `AudioCaptureException` when it can't. [onSilenced] hears calls taking the microphone. */
    fun start(onSilenced: (Boolean) -> Unit)

    /** Blocks for up to [count] frames into [into]; how many were read, or negative when the source is gone. */
    fun read(into: ShortArray, count: Int): Int

    /** Ends reading: a blocked [read] returns. */
    fun stop()

    fun release()
}
