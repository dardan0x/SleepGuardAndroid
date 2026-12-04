package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.port.ClipWaveformSource
import kotlin.time.Duration
import kotlinx.coroutines.CompletableDeferred

/** Answers from [bars] by file name (empty when unknown); [hold] makes reads wait until [release]. */
public class FakeClipWaveformSource(public val bars: Map<String, List<Float>> = emptyMap()) : ClipWaveformSource {
    public var hold: Boolean = false
    public val requested: MutableList<String> = mutableListOf()
    private var gate = CompletableDeferred<Unit>()

    override suspend fun waveform(fileName: String, length: Duration): List<Float> {
        requested += fileName
        if (hold) gate.await()
        return bars[fileName].orEmpty()
    }

    /** Lets held reads finish. */
    public fun release() {
        gate.complete(Unit)
        gate = CompletableDeferred()
        hold = false
    }
}
