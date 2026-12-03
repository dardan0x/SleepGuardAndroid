package com.dardan.sleepguard

import android.app.Application

/** Holds the composition root for the process. Android-created objects reach it from here. */
class SleepGuardApplication : Application() {
    val graph: AppGraph by lazy { AppGraph(Infrastructure.production(this), Brand.configuration) }

    override fun onCreate() {
        super.onCreate()
        // Debug builds fill an empty history with sample nights; release builds do nothing.
        SampleNights.seed(graph)
    }
}
