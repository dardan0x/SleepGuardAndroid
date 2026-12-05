package com.dardan.sleepguard.adapter.audio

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
 * One night's listening: reads [source] on [ioDispatcher] until [stop], and sends one
 * sample per buffer with its levels and the classifier's latest confidences. Every
 * buffer also goes to the open clip, and every half second YAMNet hears the last
 * 0.975 s on [cpuDispatcher] (skipped if the previous run hasn't finished).
 *
 * A call silences the microphone rather than stopping it ([MicrophoneSource]): the
 * silenced span becomes [CaptureEvent.Interrupted] … [CaptureEvent.Resumed], with no
 * samples in between. A pause (the Snore Interrupter's melody) drops what is read until
 * [resume], which starts the classifier afresh, so nothing heard before it counts after.
 */
internal class Listening(
    private val source: PcmSource,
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

    @Volatile
    private var paused = false

    /** Set by [resume]: the read loop clears the classifier's window before the next buffer. */
    @Volatile
    private var resumed = false

    /** Throws [AudioCaptureException] when the source doesn't start (another app holds the microphone). */
    fun start() {
        try {
            source.start(::silence)
        } catch (failure: AudioCaptureException) {
            classifier.close()
            throw failure
        }
        scope.launch { readLoop() }
    }

    /** Stops reading, waits for the loop and any inference, then frees the microphone and the model. */
    suspend fun stop() {
        val job = scope.coroutineContext.job
        scope.cancel()
        source.stop()
        job.join()
        source.release()
        classifier.close()
        events.close()
    }

    fun pause() {
        paused = true
    }

    fun resume() {
        confidences = YamnetClasses.Confidences(snore = 0f, speech = 0f)
        resumed = true
        paused = false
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
            val read = source.read(pcm, pcm.size)
            if (read < 0) {
                // An error while recording: the microphone went away for good, and the rest
                // of the night is an interruption. (After stop, the loop is no longer active.)
                if (isActive) silence(true)
                return
            }
            if (read == 0 || silenced || paused) continue
            if (resumed) {
                resumed = false
                window.clear()
            }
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
