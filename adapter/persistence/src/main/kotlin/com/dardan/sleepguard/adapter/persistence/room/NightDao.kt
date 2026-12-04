package com.dardan.sleepguard.adapter.persistence.room

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
internal interface NightDao {
    @Query("SELECT * FROM nights ORDER BY start_epoch_ms DESC")
    fun observeNights(): Flow<List<NightEntity>>

    @Transaction
    @Query("SELECT * FROM nights WHERE id = :id")
    suspend fun nightWithEvents(id: String): NightWithEvents?

    /** The night and its events replace whatever was stored, in one transaction. */
    @Transaction
    suspend fun replace(night: NightEntity, events: List<NightEventEntity>) {
        upsertNight(night)
        deleteEventsOf(listOf(night.id))
        insertEvents(events)
    }

    /**
     * Deletes every listed night, or none: returns the ids that aren't stored, and
     * deletes nothing when there are any.
     */
    @Transaction
    suspend fun deleteAllOrNone(ids: List<String>): List<String> {
        val missing = ids.distinct() - existingIds(ids).toSet()
        if (missing.isEmpty()) {
            deleteEventsOf(ids)
            deleteNights(ids)
        }
        return missing
    }

    /** Each night with each of its clip names; a night without clips appears once, with `null`. */
    @Query(
        """
        SELECT nights.id AS night_id, nights.start_epoch_ms AS start_epoch_ms, night_events.clip_file_name AS clip_file_name
        FROM nights LEFT JOIN night_events
            ON night_events.night_id = nights.id AND night_events.clip_file_name IS NOT NULL
        """
    )
    suspend fun nightClips(): List<NightClipRow>

    @Query("UPDATE night_events SET clip_file_name = NULL WHERE night_id IN (:nightIds)")
    suspend fun clearClips(nightIds: List<String>)

    @Upsert
    suspend fun upsertNight(night: NightEntity)

    @Insert
    suspend fun insertEvents(events: List<NightEventEntity>)

    @Query("SELECT id FROM nights WHERE id IN (:ids)")
    suspend fun existingIds(ids: List<String>): List<String>

    @Query("DELETE FROM night_events WHERE night_id IN (:nightIds)")
    suspend fun deleteEventsOf(nightIds: List<String>)

    @Query("DELETE FROM nights WHERE id IN (:ids)")
    suspend fun deleteNights(ids: List<String>)
}
