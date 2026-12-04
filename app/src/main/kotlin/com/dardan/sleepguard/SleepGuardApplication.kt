package com.dardan.sleepguard

import android.app.Application
import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import kotlinx.coroutines.launch

/** Holds the composition root for the process. Android-created objects reach it from here. */
open class SleepGuardApplication : Application() {
    val graph: AppGraph by lazy { AppGraph(infrastructure(), Brand.configuration) }

    /**
     * The ports: the adapters. Open only so the Activity's Robolectric tests run the real app on
     * in-memory fakes, whose reads finish on the main thread the tests wait for.
     */
    protected open fun infrastructure(): Infrastructure = Infrastructure.production(this, Brand.configuration)

    override fun onCreate() {
        super.onCreate()
        recoverInterruptedNight()
        // At launch and whenever the limits or the saved nights change, for the process's life.
        graph.applicationScope.launch { graph.storageSweeper.run() }
        // Debug builds fill an empty history with sample nights; release builds do nothing.
        SampleNights.seed(graph)
    }

    /**
     * A night the process died during (killed overnight, a crash) is offered on the summary.
     * A new process never has a night running, so any checkpoint is from an interrupted one.
     */
    private fun recoverInterruptedNight() {
        graph.applicationScope.launch {
            // A failed read is the same as nothing to recover: the checkpoint stays for the next launch.
            suspendRunCatching { graph.recoverInterruptedNight() }.getOrNull()?.let(graph.nightRecorder::recovered)
        }
    }
}
