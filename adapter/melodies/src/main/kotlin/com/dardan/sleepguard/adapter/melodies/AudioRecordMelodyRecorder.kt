package com.dardan.sleepguard.adapter.melodies

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import com.dardan.sleepguard.core.domain.interrupter.CustomMelodies
import com.dardan.sleepguard.core.domain.interrupter.MelodyTake
import com.dardan.sleepguard.core.domain.port.MelodyRecorder
import com.dardan.sleepguard.core.domain.recording.AudioCaptureException
import java.io.File
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

/**
 * Records a take from the microphone into [TAKE] in [directory], AAC through [AacTakeWriter],
 * up to SleepCore's maximum length. The take sits beside the recordings, so the player plays
 * it back and the store keeps it by moving it. Blocking work on [io].
 */
internal class AudioRecordMelodyRecorder(
    private val context: Context,
    private val directory: File,
    private val io: CoroutineDispatcher
) : MelodyRecorder {
    @Volatile
    private var hasTake = false

    override fun record(): Flow<Duration> = flow {
        hasTake = false
        directory.mkdirs()
        val record = openRecord()
        try {
            val writer = AacTakeWriter(File(directory, TAKE))
            var frames = 0L
            try {
                record.startRecording()
                if (record.recordingState != AudioRecord.RECORDSTATE_RECORDING) {
                    throw AudioCaptureException(AudioCaptureException.Reason.NO_MICROPHONE)
                }
                val buffer = ByteArray(CHUNK_BYTES)
                emit(Duration.ZERO)
                while (frames < MAX_FRAMES) {
                    val wanted = minOf(CHUNK_BYTES.toLong(), (MAX_FRAMES - frames) * AacTakeWriter.BYTES_PER_FRAME)
                    val read = record.read(buffer, 0, wanted.toInt())
                    if (read < 0) throw AudioCaptureException(AudioCaptureException.Reason.NO_MICROPHONE)
                    writer.write(buffer, read, frames)
                    frames += read / AacTakeWriter.BYTES_PER_FRAME
                    emit(length(frames))
                }
            } finally {
                // Stopped early or at the limit, what was recorded is the take.
                hasTake = writer.finish(frames)
            }
        } finally {
            record.stop()
            record.release()
        }
    }.flowOn(io)

    override suspend fun take(): MelodyTake? = MelodyTake(TAKE).takeIf { hasTake }

    override suspend fun discard(): Unit = withContext(io) {
        hasTake = false
        File(directory, TAKE).delete()
    }

    private fun openRecord(): AudioRecord {
        val granted = context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        val minimum = AudioRecord.getMinBufferSize(AacTakeWriter.SAMPLE_RATE, CHANNEL, ENCODING)
        if (!granted || minimum <= 0) throw AudioCaptureException(AudioCaptureException.Reason.NO_MICROPHONE)
        val record = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            AacTakeWriter.SAMPLE_RATE,
            CHANNEL,
            ENCODING,
            maxOf(minimum, CHUNK_BYTES * BUFFERS_QUEUED)
        )
        if (record.state != AudioRecord.STATE_INITIALIZED) {
            record.release()
            throw AudioCaptureException(AudioCaptureException.Reason.NO_MICROPHONE)
        }
        return record
    }

    private fun length(frames: Long): Duration = (frames.toDouble() / AacTakeWriter.SAMPLE_RATE).seconds

    companion object {
        /** The take's file, beside the recordings. */
        const val TAKE = "melody_take.m4a"
        private const val CHANNEL = AudioFormat.CHANNEL_IN_MONO
        private const val ENCODING = AudioFormat.ENCODING_PCM_16BIT

        /** A tenth of a second's bytes: how often the length is reported. */
        private const val CHUNK_BYTES = AacTakeWriter.SAMPLE_RATE / 10 * AacTakeWriter.BYTES_PER_FRAME
        private const val BUFFERS_QUEUED = 2
        private val MAX_FRAMES = CustomMelodies.MAX_RECORDING_DURATION.inWholeSeconds * AacTakeWriter.SAMPLE_RATE
    }
}
