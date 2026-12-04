package com.dardan.sleepguard.core.domain.storage

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightId
import java.time.Instant

/**
 * A night's raw recording, named by the night's id, so storage limits and cleanup can find
 * it without asking anyone (SleepCore's `RawRecording`). Android doesn't record raw audio
 * yet; the names are kept so a sweep removes the same files on both platforms.
 */
public object RawRecording {
    public fun audioFileName(night: NightId): String = "rawaudio_${night.value}.caf"

    public fun logFileName(night: NightId): String = "rawlog_${night.value}.jsonl"

    public fun fileNames(night: NightId): List<String> = listOf(audioFileName(night), logFileName(night))
}

/** A night's files: its clips and, by name, its raw recording (which may not exist). What storage limits measure. */
public data class NightFiles(val id: NightId, val start: Instant, val clipFileNames: List<String>) {
    /** Its clips and raw recording. */
    val allFileNames: List<String> get() = clipFileNames + RawRecording.fileNames(id)
}

/**
 * What a storage cleanup removes, decided from values (SleepCore's `StorageSweep`): the
 * nights whose audio goes ([StoragePlan]) and the leftover files no night refers to (a clip
 * a crash left half written, a raw clip whose compression finished but wasn't saved). The
 * night in progress counts as referenced, so run it while nothing records or pass that night.
 */
public data class StorageSweep(val plan: StoragePlan, val leftovers: List<String>) {
    public companion object {
        public fun make(
            nights: List<NightFiles>,
            sizes: Map<String, Long>,
            allFiles: List<String>,
            inProgress: Night?,
            now: Instant,
            maxDays: Int?,
            maxMegabytes: Int?
        ): StorageSweep {
            val plan = StoragePlan.make(
                nights.map { night ->
                    StoragePlan.Night(night.id, night.start, night.allFileNames.sumOf { sizes[it] ?: 0L })
                },
                now,
                maxDays,
                maxMegabytes
            )
            val referenced = nights.flatMap { it.allFileNames }.toMutableSet()
            if (inProgress != null) {
                referenced += inProgress.events.mapNotNull { it.clipFileName }
                referenced += RawRecording.fileNames(inProgress.id)
            }
            return StorageSweep(plan, allFiles.filter { it !in referenced }.sorted())
        }
    }
}
