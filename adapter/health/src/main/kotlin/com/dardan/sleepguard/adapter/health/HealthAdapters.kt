package com.dardan.sleepguard.adapter.health

import android.content.Context
import androidx.activity.result.contract.ActivityResultContract
import com.dardan.sleepguard.core.domain.port.HealthStore
import java.time.ZoneId

/**
 * This module's whole public surface: the health store, and the system screen that asks the
 * user for access to it. Nights are written titled [appName], in [zone] (the phone's, read
 * when a night is written). Every implementation type stays internal.
 */
public class HealthAdapters(context: Context, appName: String, zone: () -> ZoneId = ZoneId::systemDefault) {
    public val store: HealthStore = HealthConnectStore(context.applicationContext, appName, zone)

    public companion object {
        /**
         * Health Connect's own screen, asking for every sleep permission the app uses; its result
         * is whether writing sleep is allowed. Launch it only when the store is available.
         */
        public val requestAccess: ActivityResultContract<Unit, Boolean> = SleepAccessContract()
    }
}
