package com.dardan.sleepguard.core.domain.playback

import kotlin.math.abs

/**
 * A clip's waveform, SleepCore's `WaveformAccumulator`: its audio averaged into
 * [pointCount] bars, scaled so the loudest is 1. Fed the samples in order (each
 * platform reads the file its own way).
 *
 * @param frames how many frames the clip has, or how many to use (a clip may hold
 *   trailing silence past its event).
 */
public class WaveformAccumulator(frames: Int, public val pointCount: Int = DEFAULT_POINTS) {
    private val maxFrames = maxOf(0, frames)
    private val framesPerPoint = maxOf(1, maxFrames / maxOf(1, pointCount))
    private val points = FloatArray(pointCount)
    private var pointIndex = 0
    private var sum = 0f
    private var framesInPoint = 0
    private var framesSeen = 0

    /** No more frames are taken. */
    public val isFull: Boolean get() = framesSeen >= maxFrames

    /** Adds the next [count] samples of [samples] (one channel). */
    public fun add(samples: FloatArray, count: Int = samples.size) {
        for (i in 0 until count) {
            if (framesSeen >= maxFrames) return
            sum += abs(samples[i])
            framesInPoint += 1
            framesSeen += 1
            if (framesInPoint >= framesPerPoint) {
                if (pointIndex < pointCount) {
                    points[pointIndex] = sum / framesInPoint
                    pointIndex += 1
                }
                sum = 0f
                framesInPoint = 0
            }
        }
    }

    /** The bars, 0..1; all zero for silence or no frames. */
    public val waveform: List<Float>
        get() {
            val loudest = points.maxOrNull() ?: 0f
            if (maxFrames == 0 || loudest <= SILENT) return List(pointCount) { 0f }
            return points.map { it / loudest }
        }

    public companion object {
        public const val DEFAULT_POINTS: Int = 300
        private const val SILENT = 1e-10f
    }
}
