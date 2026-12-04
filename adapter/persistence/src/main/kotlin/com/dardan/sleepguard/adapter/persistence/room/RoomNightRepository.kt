package com.dardan.sleepguard.adapter.persistence.room

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.port.NightNotFoundException
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.storage.NightFiles
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * [NightRepository] over Room. Main-safe without a dispatcher of its own: Room
 * runs every suspend DAO call and every query Flow on its own executor.
 */
internal class RoomNightRepository(private val dao: NightDao) : NightRepository {
    override fun observeSummaries(): Flow<List<NightSummary>> =
        dao.observeNights().map { rows -> rows.map { it.toSummary() } }

    override suspend fun night(id: NightId): Night =
        dao.nightWithEvents(id.value)?.toDomain() ?: throw NightNotFoundException(id)

    override suspend fun save(night: Night, summary: NightSummary, scoreVersion: String) {
        dao.replace(night.toEntity(summary, scoreVersion), night.events.map { it.toEntity(night.id) })
    }

    override suspend fun delete(ids: List<NightId>) {
        val missing = dao.deleteAllOrNone(ids.map { it.value })
        if (missing.isNotEmpty()) throw NightNotFoundException(NightId(missing.first()))
    }

    override suspend fun nightFiles(): List<NightFiles> = dao.nightClips()
        .groupBy { it.nightId }
        .map { (id, rows) ->
            NightFiles(
                NightId(id),
                Instant.ofEpochMilli(rows.first().startEpochMs),
                rows.mapNotNull {
                    it.clipFileName
                }.distinct()
            )
        }

    override suspend fun clearClips(ids: List<NightId>) {
        dao.clearClips(ids.map { it.value })
    }
}
