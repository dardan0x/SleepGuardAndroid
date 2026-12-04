package com.dardan.sleepguard.adapter.persistence.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** The settings in a Preferences DataStore, which does its own file work off the main thread. */
internal class DataStorePreferencesStore(private val store: DataStore<Preferences>) : PreferencesStore {
    override fun observe(): Flow<SleepPreferences> = store.data
        // The port's promise: unreadable storage reads as the defaults (the next update rewrites it).
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map(PreferencesCodec::read)
        .distinctUntilChanged()

    override suspend fun update(transform: (SleepPreferences) -> SleepPreferences) {
        store.edit { stored -> PreferencesCodec.write(transform(PreferencesCodec.read(stored)), stored) }
    }
}
