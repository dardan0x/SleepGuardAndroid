package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.port.ProfileStore
import com.dardan.sleepguard.core.domain.profile.SleepProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** Keeps the profile in memory. Set [failure] to make the next updates throw it. */
public class FakeProfileStore(initial: SleepProfile = SleepProfile()) : ProfileStore {
    public val current: MutableStateFlow<SleepProfile> = MutableStateFlow(initial)
    public var failure: Throwable? = null

    override fun observe(): Flow<SleepProfile> = current

    override suspend fun update(transform: (SleepProfile) -> SleepProfile) {
        failure?.let { throw it }
        current.update(transform)
    }
}
