package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.interrupter.CustomMelodies
import com.dardan.sleepguard.core.domain.interrupter.MelodyTake
import com.dardan.sleepguard.core.domain.port.MelodyRecorder
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * A [MelodyRecorder] on virtual time: a take grows by [TICK] per tick up to the limit. Set
 * [failure] to make recording throw it as it starts.
 */
public class FakeMelodyRecorder : MelodyRecorder {
    public var failure: Throwable? = null

    /** How many takes were started. */
    public var takes: Int = 0
        private set

    public var isDiscarded: Boolean = false
        private set

    private var current: MelodyTake? = null

    override fun record(): Flow<Duration> = flow {
        failure?.let { throw it }
        takes++
        isDiscarded = false
        current = null
        var length = Duration.ZERO
        try {
            while (length < CustomMelodies.MAX_RECORDING_DURATION) {
                emit(length)
                delay(TICK)
                length += TICK
            }
            emit(length)
        } finally {
            current = TAKE
        }
    }

    override suspend fun take(): MelodyTake? = current

    override suspend fun discard() {
        current = null
        isDiscarded = true
    }

    public companion object {
        public val TICK: Duration = 100.milliseconds
        public val TAKE: MelodyTake = MelodyTake("take.m4a")
    }
}
