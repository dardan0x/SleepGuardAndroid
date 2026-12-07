package com.dardan.sleepguard.adapter.remoteconfig

import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.port.AppConfigSource
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlin.time.Duration
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await

/**
 * Firebase Remote Config. Firebase keeps the last activated fetch on disk, so a launch offline
 * starts from it; until a key has been fetched it reads as [defaults]' value. At most one fetch
 * every [minimumFetchInterval] reaches the server; others reuse Firebase's cache.
 * Firebase's tasks complete on the main thread: every call here is main-safe.
 */
internal class FirebaseAppConfigSource(
    private val remote: FirebaseRemoteConfig,
    private val defaults: AppConfig,
    private val minimumFetchInterval: Duration
) : AppConfigSource {
    /** `null` until Firebase has loaded its stored values. */
    private val values = MutableStateFlow<AppConfig?>(null)
    private val setUp = Mutex()
    private var isSetUp = false

    override fun observe(): Flow<AppConfig> = flow {
        setUpOnce()
        emitAll(values.filterNotNull())
    }

    override suspend fun refresh() {
        setUpOnce()
        try {
            remote.fetchAndActivate().await()
        } catch (_: FirebaseRemoteConfigException) {
            // Offline, throttled or refused: the values in effect stay (AppConfigSource.refresh).
        }
        values.value = read()
    }

    /** Loads the stored values and applies the fetch interval, once. */
    private suspend fun setUpOnce() = setUp.withLock {
        if (isSetUp) return@withLock
        remote.setConfigSettingsAsync(
            remoteConfigSettings { minimumFetchIntervalInSeconds = minimumFetchInterval.inWholeSeconds }
        ).await()
        remote.ensureInitialized().await()
        values.compareAndSet(null, read())
        isSetUp = true
    }

    private fun read(): AppConfig = decodeAppConfig(remote = ::fetched, defaults = defaults)

    /** The key's fetched value; `null` when the key has none (Firebase's static or default value). */
    private fun fetched(key: String): String? =
        remote.getValue(key).takeIf { it.source == FirebaseRemoteConfig.VALUE_SOURCE_REMOTE }?.asString()
}
