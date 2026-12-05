package com.dardan.sleepguard.adapter.persistence.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.dardan.sleepguard.core.domain.port.ProfileStore
import com.dardan.sleepguard.core.domain.profile.SleepProfile
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** The profile in a Preferences DataStore of its own, which does its file work off the main thread. */
internal class DataStoreProfileStore(private val store: DataStore<Preferences>) : ProfileStore {
    override fun observe(): Flow<SleepProfile> = store.data
        // The port's promise: unreadable storage is the empty profile (the next update rewrites it).
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map(ProfileCodec::read)
        .distinctUntilChanged()

    override suspend fun update(transform: (SleepProfile) -> SleepProfile) {
        store.edit { stored -> ProfileCodec.write(transform(ProfileCodec.read(stored)), stored) }
    }
}
