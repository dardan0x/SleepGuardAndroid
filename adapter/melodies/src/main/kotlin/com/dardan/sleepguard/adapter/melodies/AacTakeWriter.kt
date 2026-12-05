package com.dardan.sleepguard.adapter.melodies

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import java.io.File

/**
 * Encodes 16-bit mono PCM to AAC in an MPEG-4 file (iOS's take: AAC, 44.1 kHz, mono) with the
 * platform's encoder and muxer. Blocking; used by one thread at a time.
 */
internal class AacTakeWriter(file: File) {
    private val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
    private val muxer = MediaMuxer(file.path, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
    private val info = MediaCodec.BufferInfo()
    private var track = NO_TRACK
    private var written = false

    init {
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, SAMPLE_RATE, 1).apply {
            setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            setInteger(MediaFormat.KEY_BIT_RATE, BIT_RATE)
        }
        codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        codec.start()
    }

    /** [size] bytes of [pcm], the first of them [frames] frames into the take. */
    fun write(pcm: ByteArray, size: Int, frames: Long) {
        var offset = 0
        while (offset < size) {
            val index = codec.dequeueInputBuffer(TIMEOUT_US)
            if (index >= 0) {
                val input = checkNotNull(codec.getInputBuffer(index))
                val count = minOf(input.remaining(), size - offset)
                input.put(pcm, offset, count)
                codec.queueInputBuffer(index, 0, count, timeUs(frames + offset / BYTES_PER_FRAME), 0)
                offset += count
            }
            drain(untilEnd = false)
        }
    }

    /** Ends the file and frees the encoder; whether it holds any sound. */
    fun finish(frames: Long): Boolean {
        try {
            val index = codec.dequeueInputBuffer(TIMEOUT_US)
            if (index >= 0) {
                codec.queueInputBuffer(index, 0, 0, timeUs(frames), MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                drain(untilEnd = true)
            }
            if (track != NO_TRACK) muxer.stop()
        } finally {
            codec.stop()
            codec.release()
            muxer.release()
        }
        return written
    }

    private fun drain(untilEnd: Boolean) {
        var waits = 0
        while (waits < MAX_WAITS) {
            val index = codec.dequeueOutputBuffer(info, if (untilEnd) TIMEOUT_US else 0)
            when {
                index == MediaCodec.INFO_TRY_AGAIN_LATER -> if (untilEnd) waits++ else return

                index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    track = muxer.addTrack(codec.outputFormat)
                    muxer.start()
                }

                index >= 0 -> if (take(index)) return
            }
        }
    }

    /** Writes one encoded buffer; whether it was the last. */
    private fun take(index: Int): Boolean {
        val isConfig = info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0
        if (!isConfig && info.size > 0 && track != NO_TRACK) {
            muxer.writeSampleData(track, checkNotNull(codec.getOutputBuffer(index)), info)
            written = true
        }
        codec.releaseOutputBuffer(index, false)
        return info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0
    }

    companion object {
        const val SAMPLE_RATE = 44_100
        const val BYTES_PER_FRAME = 2
        private const val BIT_RATE = 96_000
        private const val TIMEOUT_US = 10_000L
        private const val MAX_WAITS = 100
        private const val NO_TRACK = -1
        private const val MICROS_PER_SECOND = 1_000_000L

        fun timeUs(frames: Long): Long = frames * MICROS_PER_SECOND / SAMPLE_RATE
    }
}
