package com.dardan.sleepguard.core.domain.recording

import com.dardan.sleepguard.core.domain.common.since
import com.dardan.sleepguard.core.domain.detection.DetectedSnoreEvent
import com.dardan.sleepguard.core.domain.detection.DetectionEngine
import com.dardan.sleepguard.core.domain.detection.DetectionEngine.Message
import com.dardan.sleepguard.core.domain.detection.DetectionOutput
import com.dardan.sleepguard.core.domain.detection.LiveSampleClassifier
import com.dardan.sleepguard.core.domain.detection.SampleDecimator
import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.port.AudioCapture
import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore
import java.time.Instant
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * One night of recording: microphone readings in, a [RecordingDraft] out (the iOS app's
 * `RecordingSession`). Readings are decimated to 20 Hz, classified and sent, timestamped,
 * into [DetectionEngine]'s one ordered channel, a call as a capture pause and resume.
 * Each batch of outputs comes back here and is performed in order: clips through
 * [AudioCapture], events into the draft, the melody through [SnoreInterrupter]. Compression
 * and checkpoints run beside detection.
 *
 * Confinement replaces the iOS actor: everything runs in [scope] on [dispatcher], one
 * coroutine at a time, so the state needs no lock. Cancelling [scope] abandons the night.
 */
public class RecordingSession(
    private val capture: AudioCapture,
    scope: CoroutineScope,
    dispatcher: CoroutineDispatcher,
    start: Instant,
    settings: RecordingSettings = RecordingSettings(),
    checkpoints: RecordingCheckpointStore? = null,
    id: NightId = NightId.random(),
    /** The Snore Interrupter, when the brand has it and it is on; [stop] releases its player. */
    interrupterSetup: InterrupterSetup? = null
) {
    private val serial = dispatcher.limitedParallelism(1)
    private val night = CoroutineScope(scope.coroutineContext + SupervisorJob(scope.coroutineContext[Job]) + serial)
    private var draft = RecordingDraft(id = id, start = start)
    private val decimator = SampleDecimator<CaptureSample>()
    private val classifier = LiveSampleClassifier(settings.sensitivity)
    private val engine = DetectionEngine(settings.detection)
    private val messages = DetectionEngine.channel()
    private val writer = checkpoints?.let { CheckpointWriter(it, night) }
    private val clips = EventClips(capture, night)

    /** The Snore Interrupter, for the bedside clock's status, Stop and Mute; `null` without one. */
    public val interrupter: SnoreInterrupter? =
        interrupterSetup?.let { SnoreInterrupter(it, capture, night, messages::send) }
    private val latest = MutableStateFlow<LiveSnapshot?>(null)
    private var engineJob: Job? = null
    private var samplesJob: Job? = null
    private var lastSnapshot: Instant? = null
    private var lastSampleTime: Instant? = null

    /** What the screen shows, at most five times a second; `null` before the first sample. */
    public val snapshots: StateFlow<LiveSnapshot?> = latest.asStateFlow()

    /** Starts listening and detecting. Throws [AudioCaptureException] when the microphone can't start. */
    public suspend fun start(): Unit = withContext(serial) {
        check(engineJob == null) { "RecordingSession.start called twice" }
        val events = capture.start()
        engineJob = night.launch { engine.run(messages) { batch -> perform(batch) } }
        samplesJob = night.launch { events.collect { receive(it) } }
    }

    /**
     * Stops listening, finalizes an open event at [end] once the queued samples are handled,
     * waits for clips to compress, checkpoints the whole night and returns the draft.
     */
    public suspend fun stop(end: Instant, endReason: Night.EndReason = Night.EndReason.STOPPED): RecordingDraft =
        withContext(serial) {
            // Its stop is reported before the night is finalized, and the microphone is resumed first.
            interrupter?.release()
            capture.stop()
            samplesJob?.join()
            messages.send(Message.Finalize(end))
            messages.close()
            engineJob?.join()
            clips.awaitCompressions()
            // Through the writer: after any save in flight, never overtaken, a failure handled once.
            writer?.offer(draft.night(end, endReason))
            writer?.flush()
            draft
        }

    /** A reading goes through the decimator; an interruption pauses detection and restarts the grid. */
    internal suspend fun receive(event: CaptureEvent): Unit = withContext(serial) {
        when (event) {
            is CaptureEvent.Sample -> for (sample in decimator.add(event.sample, event.sample.time)) {
                ingestNow(sample.reading.copy(time = sample.time))
                if (writer?.isDue(sample.time) == true) writer.offer(draft.night(sample.time))
            }

            is CaptureEvent.Interrupted -> restartGrid(Message.CaptureDidPause(event.at))

            is CaptureEvent.Resumed -> restartGrid(Message.CaptureDidResume(event.at))
        }
    }

    private suspend fun restartGrid(message: Message) {
        decimator.reset()
        messages.send(message)
    }

    /** One 20 Hz sample, past the decimator: tests script samples at exact times. */
    internal suspend fun ingest(sample: CaptureSample): Unit = withContext(serial) { ingestNow(sample) }

    /** Returns once the engine has handled everything sent so far and its outputs were performed. */
    internal suspend fun awaitProcessed() {
        val done = CompletableDeferred<Unit>()
        messages.send(Message.Barrier(done))
        done.await()
    }

    /** Returns once every checkpoint offered so far was written. */
    internal suspend fun flushWrites(): Unit = withContext(serial) { writer?.flush() }

    internal suspend fun currentDraft(): RecordingDraft = withContext(serial) { draft }

    private suspend fun ingestNow(sample: CaptureSample) {
        // The microphone is paused for the melody: a sample still in flight is stale (as on iOS).
        if (interrupter?.isPlaying == true) return
        lastSampleTime = sample.time
        draft = draft.addingLevel(sample.db)
        val input = classifier.input(sample.reading, isMelodyPlaying = false)
        messages.send(Message.Sample(input, sample.time))
        if (lastSnapshot?.let { sample.time.since(it) < SNAPSHOT_INTERVAL } != true) {
            lastSnapshot = sample.time
            latest.value = LiveSnapshot(sample.time, sample.db, input.snoreState, input.isSpeech, draft.events.size)
        }
    }

    private suspend fun perform(batch: DetectionEngine.Batch): List<Message> {
        val feedback = mutableListOf<Message>()
        for (output in batch.outputs) {
            when (output) {
                is DetectionOutput.SnoreEventStarted -> clips.start(output.id)

                is DetectionOutput.SnoreEventFinalized -> keep(output.event)

                is DetectionOutput.SnoreEventDiscarded -> clips.discard()

                DetectionOutput.EventClipClosed -> clips.closeForMelody()

                DetectionOutput.MelodyRequested -> if (interrupter?.play() ==
                    true
                ) {
                    feedback += Message.MelodyDidStart(batch.time)
                }

                // Its stop reaches detection as a message, as every stop does.
                DetectionOutput.MelodyStopRequested -> interrupter?.stop()

                else -> draft = draft.applying(output)
            }
        }
        val savesAnEvent = batch.outputs.any {
            it is DetectionOutput.SnoreEventFinalized || it is DetectionOutput.SpeechEventFinalized
        }
        if (savesAnEvent) writer?.offer(draft.night(batch.time))
        return feedback
    }

    /** A kept snore event: its clip is compressed beside detection, then the event points at the result. */
    private suspend fun keep(detected: DetectedSnoreEvent) {
        val clip = clips.keep()
        draft = draft.adding(detected, clip)
        if (clip == null) return
        clips.compress(clip) { compressed ->
            draft.withClip(detected.id, compressed)?.let {
                draft = it
                writer?.offer(it.night(lastSampleTime ?: it.start))
            }
        }
    }

    private companion object {
        /** Snapshots go out at most this often (5 Hz), by sample time. */
        val SNAPSHOT_INTERVAL = 200.milliseconds
    }
}
