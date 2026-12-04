package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.port.NightNotFoundException
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.rules.SleepScore
import com.dardan.sleepguard.core.domain.rules.SleepScoreConfig
import com.dardan.sleepguard.core.domain.rules.summary
import com.dardan.sleepguard.core.domain.storage.NightFiles
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * An in-memory [NightRepository]. Passes [NightRepositoryContract], the same
 * suite the Room adapter passes, so a test against it says something true about
 * the app.
 *
 * Failures are scripted: set [failure] and the next call that writes or reads
 * one night throws it once.
 */
public class FakeNightRepository(nights: List<Night> = emptyList()) : NightRepository {
    private val stored = MutableStateFlow(
        nights.associate { it.id to Stored(it, it.summary(), SleepScore.cacheVersion(SleepScoreConfig.Default)) }
    )

    /** Thrown once by the next [night], [save], [delete], [nightFiles] or [clearClips], then cleared. */
    public var failure: Exception? = null

    /** The score version each stored night was saved with. */
    public val scoreVersions: Map<NightId, String> get() = stored.value.mapValues { it.value.scoreVersion }

    /** The ids passed to each successful [delete], in order. */
    public val deletedIds: MutableList<List<NightId>> = mutableListOf()

    override fun observeSummaries(): Flow<List<NightSummary>> =
        stored.map { nights -> nights.values.map { it.summary }.sortedByDescending { it.start } }

    override suspend fun night(id: NightId): Night {
        throwScriptedFailure()
        val night = stored.value[id]?.night ?: throw NightNotFoundException(id)
        return night.copy(events = night.events.sortedBy { it.start })
    }

    override suspend fun save(night: Night, summary: NightSummary, scoreVersion: String) {
        throwScriptedFailure()
        stored.update { it + (night.id to Stored(night, summary, scoreVersion)) }
    }

    override suspend fun delete(ids: List<NightId>) {
        throwScriptedFailure()
        val missing = ids.firstOrNull { it !in stored.value }
        if (missing != null) throw NightNotFoundException(missing)
        stored.update { it - ids.toSet() }
        deletedIds += ids
    }

    override suspend fun nightFiles(): List<NightFiles> {
        throwScriptedFailure()
        return stored.value.values.map { (night) ->
            NightFiles(night.id, night.start, night.events.mapNotNull { it.clipFileName }.distinct())
        }
    }

    override suspend fun clearClips(ids: List<NightId>) {
        throwScriptedFailure()
        stored.update { nights ->
            nights.mapValues { (id, stored) ->
                if (id !in ids) {
                    stored
                } else {
                    stored.copy(
                        night = stored.night.copy(
                            events = stored.night.events.map {
                                it.copy(clipFileName = null)
                            }
                        )
                    )
                }
            }
        }
    }

    private fun throwScriptedFailure() {
        failure?.let {
            failure = null
            throw it
        }
    }

    private data class Stored(val night: Night, val summary: NightSummary, val scoreVersion: String)
}
