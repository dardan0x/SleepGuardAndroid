package com.dardan.sleepguard.core.domain.port

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.NightSummary
import kotlinx.coroutines.flow.Flow

/**
 * Where finished nights are kept. A port: the domain declares it in its own
 * terms, `:adapter:persistence` implements it with Room, `:core:testing` fakes it.
 *
 * Every function is main-safe: an implementation moves its own blocking work
 * off the caller's thread (concurrency.md).
 */
public interface NightRepository {
    /**
     * Every summary, newest first: the current list, then a new list after each
     * change. Cold; collecting it starts observing, cancelling stops.
     */
    public fun observeSummaries(): Flow<List<NightSummary>>

    /** The whole night, events included and in time order. Throws [NightNotFoundException]. */
    public suspend fun night(id: NightId): Night

    /** Inserts or replaces the night with its summary, in one write. */
    public suspend fun save(night: Night, summary: NightSummary)

    /**
     * Removes these nights and their events in one write: all of them, or none
     * (a failure, or an id that isn't stored, which throws [NightNotFoundException]).
     */
    public suspend fun delete(ids: List<NightId>)
}

/** A night that isn't stored: a caller can act on it (show "not found", go back). */
public class NightNotFoundException(public val id: NightId) : NoSuchElementException("No night ${id.value}")
