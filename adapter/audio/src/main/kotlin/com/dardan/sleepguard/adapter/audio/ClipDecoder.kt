package com.dardan.sleepguard.adapter.audio

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import java.io.File
import java.nio.ByteOrder

/**
 * Reads a clip (AAC in `.m4a`, or PCM in `.wav`) as floats, first channel only, in
 * order. Blocking: call it off the main thread. [onSamples] answers whether to go on.
 */
internal object ClipDecoder {
    private const val TIMEOUT_US = 10_000L
    private const val PCM_SCALE = 32768f

    /** The clip's sample rate, or `null` when it can't be read. */
    fun decode(file: File, onSamples: (sampleRate: Int, samples: FloatArray, count: Int) -> Boolean): Int? {
        if (!file.exists()) return null
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        return try {
            extractor.setDataSource(file.path)
            audioFormat(extractor)?.let { format ->
                val rate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                val decoder = MediaCodec.createDecoderByType(format.getString(MediaFormat.KEY_MIME)!!)
                codec = decoder
                decoder.configure(format, null, null, 0)
                decoder.start()
                pump(extractor, decoder) { samples, count -> onSamples(rate, samples, count) }
                rate
            }
        } catch (_: java.io.IOException) {
            null
        } catch (_: IllegalStateException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        } finally {
            codec?.release()
            extractor.release()
        }
    }

    private fun pump(extractor: MediaExtractor, codec: MediaCodec, onSamples: (FloatArray, Int) -> Boolean) {
        val info = MediaCodec.BufferInfo()
        var channels = 1
        var inputDone = false
        var samples = FloatArray(0)
        while (true) {
            if (!inputDone) inputDone = feed(extractor, codec)
            val index = codec.dequeueOutputBuffer(info, TIMEOUT_US)
            when {
                index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED ->
                    channels = codec.outputFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)

                index >= 0 -> {
                    val pcm = codec.getOutputBuffer(index)!!.order(ByteOrder.nativeOrder()).asShortBuffer()
                    val frames = info.size / 2 / channels
                    if (samples.size < frames) samples = FloatArray(frames)
                    for (i in 0 until frames) samples[i] = pcm.get(i * channels) / PCM_SCALE
                    codec.releaseOutputBuffer(index, false)
                    val goOn = onSamples(samples, frames)
                    if (!goOn || info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) return
                }
            }
        }
    }

    /** Selects the first audio track: its format, or `null` when there is none. */
    private fun audioFormat(extractor: MediaExtractor): MediaFormat? = (0 until extractor.trackCount)
        .firstOrNull { extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true }
        ?.also(extractor::selectTrack)
        ?.let(extractor::getTrackFormat)

    /** Queues the next compressed sample; `true` once the end of the stream was queued. */
    private fun feed(extractor: MediaExtractor, codec: MediaCodec): Boolean {
        val index = codec.dequeueInputBuffer(TIMEOUT_US)
        if (index < 0) return false
        val size = extractor.readSampleData(codec.getInputBuffer(index)!!, 0)
        val ended = size < 0
        if (ended) {
            codec.queueInputBuffer(index, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
        } else {
            codec.queueInputBuffer(index, 0, size, extractor.sampleTime, 0)
            extractor.advance()
        }
        return ended
    }
}
