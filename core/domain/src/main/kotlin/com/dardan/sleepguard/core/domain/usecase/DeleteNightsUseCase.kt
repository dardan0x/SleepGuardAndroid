package com.dardan.sleepguard.core.domain.usecase

import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.port.ClipFileStore
import com.dardan.sleepguard.core.domain.port.NightRepository

/**
 * Deletes nights: their records, then their audio clips. A use case because it
 * coordinates two ports, in an order that matters: the records go first, in one
 * write, so a failure leaves every night with its clips; if removing the clips
 * then fails, what's left is unreferenced files, never a night pointing at
 * missing audio.
 */
public class DeleteNightsUseCase(private val nights: NightRepository, private val clips: ClipFileStore) {
    public suspend operator fun invoke(ids: List<NightId>) {
        val clipNames = ids.flatMap { id -> nights.night(id).events.mapNotNull { it.clipFileName } }
        nights.delete(ids)
        clips.remove(clipNames)
    }
}
