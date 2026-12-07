package com.dardan.sleepguard.adapter.persistence

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.dardan.sleepguard.adapter.persistence.datastore.DataStoreConfigOverrideStore
import com.dardan.sleepguard.adapter.persistence.datastore.DataStorePreferencesStore
import com.dardan.sleepguard.adapter.persistence.datastore.DataStoreProfileStore
import com.dardan.sleepguard.adapter.persistence.files.FileCheckpointStore
import com.dardan.sleepguard.adapter.persistence.files.FileClipStore
import com.dardan.sleepguard.adapter.persistence.files.FileLifestyleLogStore
import com.dardan.sleepguard.adapter.persistence.room.NightDatabase
import com.dardan.sleepguard.adapter.persistence.room.RoomNightRepository
import com.dardan.sleepguard.core.domain.port.ClipFileStore
import com.dardan.sleepguard.core.domain.port.ConfigOverrideStore
import com.dardan.sleepguard.core.domain.port.LifestyleLogStore
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import com.dardan.sleepguard.core.domain.port.ProfileStore
import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore
import java.io.File
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

/**
 * This module's whole public surface: the ports it implements, built once per
 * instance. The composition root in `:app` creates one instance for the process;
 * every implementation type stays internal (data-layer.md).
 */
public class PersistenceAdapters(context: Context, private val ioDispatcher: CoroutineDispatcher) {
    private val appContext = context.applicationContext

    private val database: NightDatabase by lazy {
        Room.databaseBuilder<NightDatabase>(appContext, DATABASE_NAME)
            .setDriver(AndroidSQLiteDriver())
            .build()
    }

    public val nights: NightRepository by lazy { RoomNightRepository(database.nightDao()) }

    /** Where event clips live: the audio adapter writes them here, [clips] serves and deletes them. */
    public val clipsDirectory: File = File(appContext.filesDir, CLIPS_FOLDER)

    public val clips: ClipFileStore by lazy { FileClipStore(clipsDirectory.apply { mkdirs() }, ioDispatcher) }

    /** In the no-backup folder: a night in progress never leaves the phone. */
    public val checkpoints: RecordingCheckpointStore by lazy {
        FileCheckpointStore(File(appContext.noBackupFilesDir, CHECKPOINT_FILE), ioDispatcher)
    }

    /**
     * The user's settings. DataStore's file work runs in a scope of its own on [ioDispatcher],
     * which lives as long as this instance: the process (one DataStore per file is allowed).
     */
    public val preferences: PreferencesStore by lazy { DataStorePreferencesStore(dataStore(PREFERENCES_FILE)) }

    /** The person's profile, in a file of its own that never leaves the phone (excluded from backup). */
    public val profile: ProfileStore by lazy { DataStoreProfileStore(dataStore(PROFILE_FILE)) }

    /** The briefing survey's answers. In the no-backup folder: like the profile, they never leave the phone. */
    public val lifestyleLogs: LifestyleLogStore by lazy {
        FileLifestyleLogStore(File(appContext.noBackupFilesDir, LIFESTYLE_LOG_FILE), ioDispatcher)
    }

    /** The Debug Config screen's overrides; only debug builds use them. */
    public val configOverrides: ConfigOverrideStore by lazy {
        DataStoreConfigOverrideStore(dataStore(CONFIG_OVERRIDES_FILE))
    }

    private fun dataStore(name: String) =
        PreferenceDataStoreFactory.create(scope = CoroutineScope(SupervisorJob() + ioDispatcher)) {
            appContext.preferencesDataStoreFile(name)
        }

    internal companion object {
        const val DATABASE_NAME = "sleepguard.db"
        const val CHECKPOINT_FILE = "recording-checkpoint.json"
        const val LIFESTYLE_LOG_FILE = "lifestyle-logs.json"

        /** Backed up, like the database: settings come back with the history on a new phone. */
        const val PREFERENCES_FILE = "settings"

        /** `files/datastore/profile.preferences_pb`, excluded by this module's backup rules (`res/xml/`). */
        const val PROFILE_FILE = "profile"

        /** `files/datastore/config-overrides.preferences_pb`. */
        const val CONFIG_OVERRIDES_FILE = "config-overrides"

        /**
         * App-private, and excluded from cloud backup and device transfer by this
         * module's backup rules (`res/xml/`, security-and-privacy.md).
         */
        const val CLIPS_FOLDER = "clips"
    }
}
