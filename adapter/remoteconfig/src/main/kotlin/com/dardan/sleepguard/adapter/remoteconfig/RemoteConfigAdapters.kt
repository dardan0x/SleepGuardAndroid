package com.dardan.sleepguard.adapter.remoteconfig

import android.content.Context
import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.port.AppConfigSource
import com.google.firebase.FirebaseApp
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import kotlin.time.Duration

/**
 * Remote configuration (ADR 0017). Firebase starts itself from the brand's `google-services.json`;
 * a brand built without one has no Firebase, and runs on [defaults].
 *
 * @param minimumFetchInterval how often a refresh may reach the server (iOS: 1 h in release, 0 in debug).
 */
public class RemoteConfigAdapters(context: Context, defaults: AppConfig, minimumFetchInterval: Duration) {
    public val config: AppConfigSource =
        if (FirebaseApp.getApps(context).isEmpty()) {
            BuiltInAppConfigSource(defaults)
        } else {
            FirebaseAppConfigSource(FirebaseRemoteConfig.getInstance(), defaults, minimumFetchInterval)
        }
}
