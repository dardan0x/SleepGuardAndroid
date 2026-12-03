package com.dardan.sleepguard

import android.content.Context
import com.dardan.sleepguard.adapter.persistence.PersistenceAdapters
import com.dardan.sleepguard.core.domain.port.ClipFileStore
import com.dardan.sleepguard.core.domain.port.NightRepository
import kotlinx.coroutines.Dispatchers

/** The ports the app runs on: adapters in production, fakes in tests. */
class Infrastructure(val nights: NightRepository, val clips: ClipFileStore) {
    companion object {
        fun production(context: Context): Infrastructure {
            val persistence = PersistenceAdapters(context, ioDispatcher = Dispatchers.IO)
            return Infrastructure(nights = persistence.nights, clips = persistence.clips)
        }
    }
}
