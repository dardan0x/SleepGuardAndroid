package com.dardan.sleepguard.adapter.audio

import android.content.Context
import com.dardan.sleepguard.core.domain.port.AudioCapture
import java.io.File
import java.time.Clock
import kotlinx.coroutines.CoroutineDispatcher

/**
 * This module's whole public surface: a capture per night. Clips are written into
 * [clipsDirectory], the folder the clip store serves and deletes from. Blocking work
 * (the microphone, files, the encoder) runs on [ioDispatcher]; the classifier on
 * [cpuDispatcher]. Every implementation type stays internal.
 */
public class AudioAdapters(
    context: Context,
    private val clipsDirectory: File,
    private val ioDispatcher: CoroutineDispatcher,
    private val cpuDispatcher: CoroutineDispatcher,
    private val clock: Clock = Clock.systemUTC()
) {
    private val appContext = context.applicationContext

    /** A microphone for one night: started, listened to, stopped. */
    public fun newCapture(): AudioCapture = AudioRecordCapture(
        context = appContext,
        clips = ClipWriter(clipsDirectory),
        compressor = ClipCompressor(clipsDirectory, ioDispatcher),
        makeClassifier = { YamnetClassifier(YamnetClassifier.loadModel(appContext.assets)) },
        ioDispatcher = ioDispatcher,
        cpuDispatcher = cpuDispatcher,
        clock = clock
    )
}
