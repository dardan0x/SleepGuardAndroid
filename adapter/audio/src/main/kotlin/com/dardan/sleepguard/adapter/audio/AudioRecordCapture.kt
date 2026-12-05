package com.dardan.sleepguard.adapter.audio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.MediaRecorder
import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.port.AudioCapture
import com.dardan.sleepguard.core.domain.recording.AudioCaptureException
import com.dardan.sleepguard.core.domain.recording.CaptureEvent
import java.io.File
import java.time.Clock
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.withContext

/**
 * [AudioCapture] over [AudioRecord]: 16 kHz mono from the voice-recognition source,
 * which Android's compatibility rules keep free of gain control and noise suppression,
 * so levels mean the same all night. One instance per night.
 */
internal class AudioRecordCapture(
    private val context: Context,
    private val clips: ClipWriter,
    private val compressor: ClipCompressor,
    private val makeClassifier: () -> YamnetClassifier,
    private val ioDispatcher: CoroutineDispatcher,
    private val cpuDispatcher: CoroutineDispatcher,
    private val clock: Clock,
    /** Debug builds: a WAV file that, while it exists, stands in for the microphone. */
    private val standIn: File? = null
) : AudioCapture {
    private var listening: Listening? = null

    override suspend fun start(): Flow<CaptureEvent> = withContext(ioDispatcher) {
        check(listening == null) { "AudioRecordCapture.start called twice" }
        val source = standIn?.takeIf(File::exists)?.let(::WavFileSource)
            ?: MicrophoneSource(openRecord(), context.getSystemService(AudioManager::class.java))
        val events = Channel<CaptureEvent>(Channel.UNLIMITED)
        listening = Listening(source, clips, makeClassifier(), events, ioDispatcher, cpuDispatcher, clock)
            .also { it.start() }
        events.receiveAsFlow()
    }

    override suspend fun startClip(id: NightEventId): Unit = withContext(ioDispatcher) {
        if (listening == null) throw AudioCaptureException(AudioCaptureException.Reason.NOT_LISTENING)
        clips.start(id)
    }

    override suspend fun closeClip(): String? = withContext(ioDispatcher) { clips.close() }

    override suspend fun compressClip(name: String): String = compressor.compress(name)

    override suspend fun discardClip(): Unit = withContext(ioDispatcher) { clips.discard() }

    override suspend fun pause() {
        listening?.pause()
    }

    override suspend fun resume() {
        listening?.resume()
    }

    override suspend fun stop(): Unit = withContext(ioDispatcher) {
        listening?.stop()
        listening = null
    }

    private fun openRecord(): AudioRecord {
        val granted = context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        val minimum = AudioRecord.getMinBufferSize(AudioFormat16k.SAMPLE_RATE, CHANNEL, ENCODING)
        val unavailable = when {
            !granted -> AudioCaptureException.Reason.NO_MICROPHONE
            minimum <= 0 -> AudioCaptureException.Reason.INVALID_FORMAT
            else -> null
        }
        if (unavailable != null) throw AudioCaptureException(unavailable)
        val record = AudioRecord(
            MediaRecorder.AudioSource.VOICE_RECOGNITION,
            AudioFormat16k.SAMPLE_RATE,
            CHANNEL,
            ENCODING,
            maxOf(minimum, AudioFormat16k.BUFFER_FRAMES * BYTES_PER_FRAME * BUFFERS_QUEUED)
        )
        if (record.state != AudioRecord.STATE_INITIALIZED) {
            record.release()
            throw AudioCaptureException(AudioCaptureException.Reason.NO_MICROPHONE)
        }
        return record
    }

    private companion object {
        const val CHANNEL = AudioFormat.CHANNEL_IN_MONO
        const val ENCODING = AudioFormat.ENCODING_PCM_16BIT
        const val BYTES_PER_FRAME = 2

        /** Room for a few buffers, so a slow moment on the read thread drops nothing. */
        const val BUFFERS_QUEUED = 8
    }
}
