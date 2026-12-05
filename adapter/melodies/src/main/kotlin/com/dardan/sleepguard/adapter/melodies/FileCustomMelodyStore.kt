package com.dardan.sleepguard.adapter.melodies

import com.dardan.sleepguard.core.domain.interrupter.CustomMelodies
import com.dardan.sleepguard.core.domain.interrupter.Melody
import com.dardan.sleepguard.core.domain.interrupter.MelodyTake
import com.dardan.sleepguard.core.domain.port.CustomMelodyStore
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * The recordings as files in [directory] (app-private), with their list beside them in
 * [MelodyIndex.FILE] (SleepGuardShared's `MelodyFiles`). Read once, then kept in memory; one
 * change at a time, the file written before the list in memory changes. File work on [io].
 */
internal class FileCustomMelodyStore(private val directory: File, private val io: CoroutineDispatcher) :
    CustomMelodyStore {
    private val lock = Mutex()
    private val index = MutableStateFlow<MelodyIndex?>(null)

    override fun observe(): Flow<List<Melody>> = flow {
        lock.withLock { if (index.value == null) index.value = withContext(io) { MelodyIndex.read(directory) } }
        emitAll(index.filterNotNull().map { it.melodies })
    }

    override suspend fun keep(take: MelodyTake, name: String): Melody = change { now ->
        val id = CustomMelodies.nextId(now.nextId, now.melodies)
        val melody = Melody(id, CustomMelodies.filename(id), customName = name)
        val target = File(directory, melody.filename)
        target.delete()
        if (!File(directory, take.filename).renameTo(target)) throw IOException("The take wasn't kept")
        melody to MelodyIndex(now.melodies + melody, nextId = id + 1)
    }

    override suspend fun delete(melody: Melody) {
        if (!melody.isCustom) return
        change { now ->
            File(directory, melody.filename).delete()
            Unit to now.copy(melodies = now.melodies.filterNot { it.id == melody.id })
        }
    }

    private suspend fun <T> change(block: (MelodyIndex) -> Pair<T, MelodyIndex>): T = lock.withLock {
        withContext(io) {
            directory.mkdirs()
            val (result, next) = block(index.value ?: MelodyIndex.read(directory))
            next.write(directory)
            index.value = next
            result
        }
    }
}
