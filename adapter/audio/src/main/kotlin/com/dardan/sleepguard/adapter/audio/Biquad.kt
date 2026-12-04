package com.dardan.sleepguard.adapter.audio

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * A second-order filter (the Audio EQ Cookbook's high- and low-pass, Butterworth Q), one
 * channel. Its coefficients are fixed; [reset] clears its memory between clips.
 */
internal class Biquad private constructor(
    private val b0: Double,
    private val b1: Double,
    private val b2: Double,
    private val a1: Double,
    private val a2: Double
) {
    private var x1 = 0.0
    private var x2 = 0.0
    private var y1 = 0.0
    private var y2 = 0.0

    fun process(x: Double): Double {
        val y = b0 * x + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
        x2 = x1
        x1 = x
        y2 = y1
        y1 = y
        return y
    }

    fun reset() {
        x1 = 0.0
        x2 = 0.0
        y1 = 0.0
        y2 = 0.0
    }

    companion object {
        /** Butterworth: 1/√2. */
        private const val Q = 0.7071067811865476
        private const val HALF = 0.5

        fun highPass(cutoffHz: Float, sampleRate: Int): Biquad = make(cutoffHz, sampleRate, highPass = true)

        fun lowPass(cutoffHz: Float, sampleRate: Int): Biquad = make(cutoffHz, sampleRate, highPass = false)

        private fun make(cutoffHz: Float, sampleRate: Int, highPass: Boolean): Biquad {
            val w0 = 2 * PI * cutoffHz / sampleRate
            val alpha = sin(w0) / (2 * Q)
            val cosW0 = cos(w0)
            val a0 = 1 + alpha
            val edge = if (highPass) (1 + cosW0) * HALF else (1 - cosW0) * HALF
            val middle = if (highPass) -(1 + cosW0) else 1 - cosW0
            return Biquad(edge / a0, middle / a0, edge / a0, -(cosW0 + cosW0) / a0, (1 - alpha) / a0)
        }
    }
}
