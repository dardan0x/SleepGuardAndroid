package com.dardan.sleepguard.adapter.persistence.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.dardan.sleepguard.core.domain.config.ConfigOverrides
import com.dardan.sleepguard.core.domain.config.UpdateGate
import com.dardan.sleepguard.core.domain.port.ConfigOverrideStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Flags, tabs and Learn in a Preferences DataStore; the update gate in memory, for this instance's life. */
internal class DataStoreConfigOverrideStore(private val store: DataStore<Preferences>) : ConfigOverrideStore {
    private val updateGate = MutableStateFlow<UpdateGate?>(null)

    override fun observe(): Flow<ConfigOverrides> = store.data
        // The port's promise: unreadable storage reads as no overrides (the next update rewrites it).
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map(ConfigOverridesCodec::read)
        .combine(updateGate) { kept, gate -> kept.copy(updateGate = gate) }
        .distinctUntilChanged()

    override suspend fun update(transform: (ConfigOverrides) -> ConfigOverrides) {
        var gate: UpdateGate? = null
        store.edit { stored ->
            val updated = transform(ConfigOverridesCodec.read(stored).copy(updateGate = updateGate.value))
            ConfigOverridesCodec.write(updated, stored)
            gate = updated.updateGate
        }
        // After the write, so a failed one changes nothing.
        updateGate.value = gate
    }
}
