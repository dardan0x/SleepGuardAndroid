package com.dardan.sleepguard.core.domain.port

import com.dardan.sleepguard.core.domain.profile.SleepProfile
import kotlinx.coroutines.flow.Flow

/** The person's profile, on this device only, read and written as one value. */
public interface ProfileStore {
    /**
     * The profile now and after every change. Nothing stored, or storage that can't be read, is
     * the empty profile; a stored value that is no longer valid reads as that field's default.
     */
    public fun observe(): Flow<SleepProfile>

    /**
     * Replaces the profile with [transform] of the current one, atomically: concurrent updates
     * apply one after the other. Throws [java.io.IOException] when the write fails; the stored
     * profile is then unchanged.
     */
    public suspend fun update(transform: (SleepProfile) -> SleepProfile)
}
