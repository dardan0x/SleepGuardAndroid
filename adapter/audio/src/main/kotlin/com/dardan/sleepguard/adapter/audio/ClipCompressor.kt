package com.dardan.sleepguard.adapter.audio

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import java.io.DataInputStream
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * A raw WAV clip to AAC in an `.m4a` (about a tenth of the size), with the platform's
 * encoder. On success the WAV is deleted; on failure the WAV stays and is the clip.
 */
internal class ClipCompressor(private val directory: File, private val ioDispatcher: CoroutineDispatcher) {
    /** The compressed clip's name, or [rawName] when compression failed. */
    suspend fun compress(rawName: String): String = withContext(ioDispatcher) {
        val raw = File(directory, rawName)
        val compressed = File(directory, ClipWriter.compressedName(rawName))
        val encoded = try {
            encode(raw, compressed)
            true
        } catch (_: IOException) {
            false
        } catch (_: IllegalStateException) {
            // MediaCodec and MediaMuxer report their errors as IllegalStateException.
            false
        }
        if (encoded) {
            raw.delete()
            compressed.name
        } else {
            compressed.delete()
            rawName
        }
    }

    private fun encode(raw: File, compressed: File) {
        val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
        val muxer = MediaMuxer(compressed.path, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        try {
            codec.configure(format(), null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec.start()
            DataInputStream(FileInputStream(raw)).use { input ->
                input.readFully(ByteArray(WavFile.HEADER_BYTES))
                pump(codec, muxer, input)
            }
        } finally {
            codec.release()
            muxer.release()
        }
    }

    /** Feeds the PCM in and writes the AAC out until the encoder signals the end. */
    private fun pump(codec: MediaCodec, muxer: MediaMuxer, input: DataInputStream) {
        val info = MediaCodec.BufferInfo()
        val chunk = ByteArray(CHUNK_BYTES)
        var inputDone = false
        var frames = 0L
        var track = -1
        while (true) {
            if (!inputDone) {
                val index = codec.dequeueInputBuffer(TIMEOUT_US)
                if (index >= 0) {
                    val read = input.read(chunk)
                    val time = frames * MICROS_PER_SECOND / AudioFormat16k.SAMPLE_RATE
                    if (read <= 0) {
                        codec.queueInputBuffer(index, 0, 0, time, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                        inputDone = true
                    } else {
                        checkNotNull(codec.getInputBuffer(index)).put(chunk, 0, read)
                        codec.queueInputBuffer(index, 0, read, time, 0)
                        frames += read / 2
                    }
                }
            }
            val out = codec.dequeueOutputBuffer(info, TIMEOUT_US)
            if (out == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                track = muxer.addTrack(codec.outputFormat)
                muxer.start()
            } else if (out >= 0) {
                val isConfig = info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0
                if (!isConfig &&
                    info.size > 0
                ) {
                    muxer.writeSampleData(track, checkNotNull(codec.getOutputBuffer(out)), info)
                }
                codec.releaseOutputBuffer(out, false)
                if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) break
            }
        }
        muxer.stop()
    }

    private fun format() =
        MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, AudioFormat16k.SAMPLE_RATE, 1).apply {
            setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            setInteger(MediaFormat.KEY_BIT_RATE, BIT_RATE)
            setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, CHUNK_BYTES)
        }

    private companion object {
        const val BIT_RATE = 32_000
        const val CHUNK_BYTES = 8_192
        const val TIMEOUT_US = 10_000L
        const val MICROS_PER_SECOND = 1_000_000L
    }
}
