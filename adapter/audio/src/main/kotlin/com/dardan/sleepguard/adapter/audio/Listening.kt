package com.dardan.sleepguard.adapter.audio

import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioRecordingConfiguration
import com.dardan.sleepguard.core.domain.detection.AudioLevels
import com.dardan.sleepguard.core.domain.recording.AudioCaptureException
import com.dardan.sleepguard.core.domain.recording.CaptureEvent
import com.dardan.sleepguard.core.domain.recording.CaptureSample
import java.time.Clock
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.job
import kotlinx.coroutines.launch

/**
 * One night's microphone: reads [record] on [ioDispatcher] until [stop], and sends one
 * sample per buffer with its levels and the classifier's latest confidences. Every
 * buffer also goes to the open clip, and every half second YAMNet hears the last
 * 0.975 s on [cpuDispatcher] (skipped if the previous run hasn't finished).
 *
 * A call silences the capture rather than stopping it (Android's concurrent-capture
 * policy): the system reports it through [AudioManager.AudioRecordingCallback], and
 * the silenced span becomes [CaptureEvent.Interrupted] … [CaptureEvent.Resumed], with
 * no samples in between.
 */
internal class Listening(
    private val record: AudioRecord,
    private val audioManager: AudioManager,
    private val clips: ClipWriter,
    private val classifier: YamnetClassifier,
    private val events: SendChannel<CaptureEvent>,
    ioDispatcher: CoroutineDispatcher,
    private val cpuDispatcher: CoroutineDispatcher,
    private val clock: Clock
) {
    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)
    private val window = ClassifierWindow()
    private val classifying = AtomicBoolean(false)

    @Volatile
    private var confidences = YamnetClasses.Confidences(snore = 0f, speech = 0f)

    @Volatile
    private var silenced = false

    private val callback = object : AudioManager.AudioRecordingCallback() {
        override fun onRecordingConfigChanged(configs: List<AudioRecordingConfiguration>) {
            configs.firstOrNull { it.clientAudioSessionId == record.audioSessionId }?.let {
                silence(it.isClientSilenced)
            }
        }
    }

    /** Throws [AudioCaptureException] when the microphone doesn't start (another app holds it). */
    fun start() {
        record.startRecording()
        if (record.recordingState != AudioRecord.RECORDSTATE_RECORDING) {
            record.release()
            classifier.close()
            throw AudioCaptureException(AudioCaptureException.Reason.NO_MICROPHONE)
        }
        audioManager.registerAudioRecordingCallback(callback, null)
        scope.launch { readLoop() }
    }

    /** Stops reading, waits for the loop and any inference, then frees the microphone and the model. */
    suspend fun stop() {
        audioManager.unregisterAudioRecordingCallback(callback)
        val job = scope.coroutineContext.job
        scope.cancel()
        record.stop()
        job.join()
        record.release()
        classifier.close()
        events.close()
    }

    @Synchronized
    private fun silence(isSilenced: Boolean) {
        if (isSilenced == silenced) return
        silenced = isSilenced
        val now = clock.instant()
        events.trySend(if (isSilenced) CaptureEvent.Interrupted(now) else CaptureEvent.Resumed(now))
    }

    private fun CoroutineScope.readLoop() {
        val pcm = ShortArray(AudioFormat16k.BUFFER_FRAMES)
        val samples = FloatArray(AudioFormat16k.BUFFER_FRAMES)
        while (isActive) {
            val read = record.read(pcm, 0, pcm.size)
            if (read < 0) {
                // An error while recording: the microphone went away for good, and the rest
                // of the night is an interruption. (After stop, the loop is no longer active.)
                if (isActive) silence(true)
                return
            }
            if (read == 0 || silenced) continue
            AudioFormat16k.toFloats(pcm, read, samples)
            clips.write(pcm, read)
            window.add(samples, read)?.let(::classify)
            val latest = confidences
            val sample = CaptureSample(
                time = clock.instant(),
                db = AudioLevels.rmsDb(samples, read),
                peakDb = AudioLevels.peakDb(samples, read),
                // As on iOS, whose spectrum runs only for its raw-audio debug log: the classifier decides.
                spectralScore = 0f,
                snoreConfidence = latest.snore,
                speechConfidence = latest.speech
            )
            events.trySend(CaptureEvent.Sample(sample))
        }
    }

    private fun classify(audio: FloatArray) {
        if (!classifying.compareAndSet(false, true)) return
        scope.launch(cpuDispatcher) {
            try {
                confidences = YamnetClasses.confidences(classifier.scores(audio))
            } finally {
                classifying.set(false)
            }
        }
    }
}
