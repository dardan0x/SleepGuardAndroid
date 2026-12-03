package com.dardan.sleepguard.adapter.persistence

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.dardan.sleepguard.adapter.persistence.files.FileClipStore
import com.dardan.sleepguard.adapter.persistence.room.NightDatabase
import com.dardan.sleepguard.adapter.persistence.room.RoomNightRepository
import com.dardan.sleepguard.core.domain.port.ClipFileStore
import com.dardan.sleepguard.core.domain.port.NightRepository
import java.io.File
import kotlinx.coroutines.CoroutineDispatcher

/**
 * This module's whole public surface: the ports it implements, built once per
 * instance. The composition root in `:app` creates one instance for the process;
 * every implementation type stays internal (data-layer.md).
 */
public class PersistenceAdapters(context: Context, ioDispatcher: CoroutineDispatcher) {
    private val appContext = context.applicationContext

    private val database: NightDatabase by lazy {
        Room.databaseBuilder<NightDatabase>(appContext, DATABASE_NAME)
            .setDriver(AndroidSQLiteDriver())
            .build()
    }

    public val nights: NightRepository by lazy { RoomNightRepository(database.nightDao()) }

    public val clips: ClipFileStore by lazy {
        FileClipStore(File(appContext.filesDir, CLIPS_FOLDER).apply { mkdirs() }, ioDispatcher)
    }

    internal companion object {
        const val DATABASE_NAME = "sleepguard.db"

        /**
         * App-private, and excluded from cloud backup and device transfer by this
         * module's backup rules (`res/xml/`, security-and-privacy.md).
         */
        const val CLIPS_FOLDER = "clips"
    }
}
