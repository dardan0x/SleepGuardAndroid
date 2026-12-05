package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.interrupter.CustomMelodies
import com.dardan.sleepguard.core.domain.interrupter.Melody
import com.dardan.sleepguard.core.domain.interrupter.MelodyTake
import com.dardan.sleepguard.core.domain.port.CustomMelodyStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** Keeps the recordings in memory. Set [failure] to make every call throw it. */
public class FakeCustomMelodyStore(initial: List<Melody> = emptyList()) : CustomMelodyStore {
    public val recordings: MutableStateFlow<List<Melody>> = MutableStateFlow(initial)
    public var failure: Throwable? = null

    /** Every take kept, in order. */
    public val kept: MutableList<MelodyTake> = mutableListOf()
    private var nextId = CustomMelodies.FIRST_ID

    override fun observe(): Flow<List<Melody>> {
        failure?.let { throw it }
        return recordings
    }

    override suspend fun keep(take: MelodyTake, name: String): Melody {
        failure?.let { throw it }
        val id = CustomMelodies.nextId(nextId, recordings.value)
        val melody = Melody(id, CustomMelodies.filename(id), customName = name)
        nextId = id + 1
        kept += take
        recordings.update { it + melody }
        return melody
    }

    override suspend fun delete(melody: Melody) {
        failure?.let { throw it }
        recordings.update { list -> list.filterNot { it.isCustom && it.id == melody.id } }
    }
}
