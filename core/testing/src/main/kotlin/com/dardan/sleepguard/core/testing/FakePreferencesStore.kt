package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.port.PreferencesStore
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** Keeps the settings in memory. Set [failure] to make the next updates throw it. */
public class FakePreferencesStore(initial: SleepPreferences = SleepPreferences()) : PreferencesStore {
    public val current: MutableStateFlow<SleepPreferences> = MutableStateFlow(initial)
    public var failure: Throwable? = null

    override fun observe(): Flow<SleepPreferences> = current

    override suspend fun update(transform: (SleepPreferences) -> SleepPreferences) {
        failure?.let { throw it }
        current.update(transform)
    }
}
