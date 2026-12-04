package com.dardan.sleepguard.core.domain.storage

import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import com.dardan.sleepguard.core.domain.recording.NightRecorder
import com.dardan.sleepguard.core.domain.usecase.SweepStorageUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map

/**
 * Keeps the clips within the storage limits for the life of the process: [run] sweeps at
 * start, when a limit changes, when the saved nights change (a night saved or deleted), and
 * when a night ends, since nothing is swept while one is under way. Sweeps run one at a time;
 * what changes during one is swept by the next.
 */
public class StorageSweeper(
    private val sweep: SweepStorageUseCase,
    private val preferences: PreferencesStore,
    private val nights: NightRepository,
    private val recorder: Flow<NightRecorder.State>
) {
    /** Returns only when cancelled (the app scope's job). */
    public suspend fun run() {
        combine(
            preferences.observe().map { it.maxDaysLimit to it.maxMegabytesLimit }.distinctUntilChanged(),
            nights.observeSummaries().map { summaries -> summaries.map { it.id } }.distinctUntilChanged(),
            recorder.map { it == NightRecorder.State.Idle }.distinctUntilChanged()
        ) { _, _, idle -> idle }
            .filter { idle -> idle }
            .conflate()
            .collect {
                // A failed sweep leaves the nights and files consistent (SweepStorageUseCase), and the
                // next trigger, or the next launch, sweeps again: nothing to tell anyone.
                suspendRunCatching { sweep() }
            }
    }
}
