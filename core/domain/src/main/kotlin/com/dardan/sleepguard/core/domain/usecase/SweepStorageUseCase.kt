package com.dardan.sleepguard.core.domain.usecase

import com.dardan.sleepguard.core.domain.port.ClipFileStore
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore
import com.dardan.sleepguard.core.domain.recording.NightRecorder
import com.dardan.sleepguard.core.domain.storage.StorageSweep
import java.time.Clock
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first

/**
 * Keeps the clips within the stored storage limits ([StorageSweep]): the nights the limits
 * choose lose their audio (the nights and their events stay), and files no night refers to
 * are removed. A use case because it coordinates four ports, in an order that matters: the
 * chosen nights' clip names are cleared first, in one write, then the files go. A failure in
 * between leaves files no night names, which the next sweep removes as leftovers; never a
 * night naming a clip that's gone.
 *
 * A night under way is never touched: a clip being written belongs to no night yet, so
 * nothing is swept unless [recorder] is idle once the folder is listed (a night starting
 * later only writes files the listing doesn't have). A checkpointed night, not yet recovered,
 * counts as referenced. Throws what the ports throw.
 */
public class SweepStorageUseCase(
    private val nights: NightRepository,
    private val clips: ClipFileStore,
    private val checkpoints: RecordingCheckpointStore,
    private val preferences: PreferencesStore,
    private val recorder: StateFlow<NightRecorder.State>,
    private val clock: Clock
) {
    public suspend operator fun invoke() {
        val files = clips.files()
        if (recorder.value != NightRecorder.State.Idle) return
        val limits = preferences.observe().first()
        val nightFiles = nights.nightFiles()
        val sweep = StorageSweep.make(
            nights = nightFiles,
            sizes = files,
            allFiles = files.keys.toList(),
            inProgress = checkpoints.load(),
            now = clock.instant(),
            maxDays = limits.maxDaysLimit,
            maxMegabytes = limits.maxMegabytesLimit
        )
        val chosen = sweep.plan.all.toSet()
        if (chosen.isNotEmpty()) nights.clearClips(sweep.plan.all)
        val doomed = nightFiles.filter { it.id in chosen }.flatMap { it.allFileNames }.filter { it in files }
        val removed = doomed + sweep.leftovers
        if (removed.isNotEmpty()) clips.remove(removed)
    }
}
