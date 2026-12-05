package com.dardan.sleepguard.adapter.audio

/**
 * The audio YAMNet hears: the latest [size] samples (0.975 s), handed out every [hop]
 * new samples (half a second, as the iOS classifier answers about twice a second).
 * Nothing until the window has filled once.
 */
internal class ClassifierWindow(private val size: Int = YAMNET_INPUT, private val hop: Int = HOP) {
    private val ring = FloatArray(size)
    private var next = 0
    private var filled = 0
    private var sinceLast = 0

    /** Adds [count] samples; the window, oldest first, when one is due, else `null`. */
    fun add(samples: FloatArray, count: Int): FloatArray? {
        for (index in 0 until count) {
            ring[next] = samples[index]
            next = (next + 1) % size
        }
        val wasFull = filled == size
        filled = minOf(size, filled + count)
        // The first window comes as soon as it is full; then one every hop, on average.
        sinceLast = if (wasFull) sinceLast + count else 0
        val due = if (wasFull) sinceLast >= hop else filled == size
        if (!due) return null
        if (wasFull) sinceLast -= hop
        return FloatArray(size) { ring[(next + it) % size] }
    }

    /** Forgets what it heard: the next window comes once it has filled again. */
    fun clear() {
        next = 0
        filled = 0
        sinceLast = 0
    }

    companion object {
        /** YAMNet's input: 15600 samples at 16 kHz. */
        const val YAMNET_INPUT = 15_600

        const val HOP = 8_000
    }
}
