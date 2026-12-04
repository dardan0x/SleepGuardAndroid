package com.dardan.sleepguard.adapter.audio

import com.dardan.sleepguard.core.domain.playback.WaveformAccumulator
import com.dardan.sleepguard.core.domain.port.ClipWaveformSource
import java.io.File
import kotlin.time.Duration
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** A clip's waveform, decoded into [WaveformAccumulator] on [ioDispatcher]. */
internal class DecoderWaveformSource(private val clipsDirectory: File, private val ioDispatcher: CoroutineDispatcher) :
    ClipWaveformSource {
    override suspend fun waveform(fileName: String, length: Duration): List<Float> = withContext(ioDispatcher) {
        var accumulator: WaveformAccumulator? = null
        val context = coroutineContext
        ClipDecoder.decode(File(clipsDirectory, fileName)) { rate, samples, count ->
            context.ensureActive()
            val waveform = accumulator
                ?: WaveformAccumulator(frames = (length.inWholeMilliseconds * rate / MILLIS).toInt())
                    .also { accumulator = it }
            waveform.add(samples, count)
            !waveform.isFull
        }
        accumulator?.waveform.orEmpty()
    }

    private companion object {
        const val MILLIS = 1000L
    }
}
