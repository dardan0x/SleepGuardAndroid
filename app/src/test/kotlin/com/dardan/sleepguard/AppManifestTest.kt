package com.dardan.sleepguard

import android.Manifest
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The merged manifest of the brand under test: every permission it asks for is one this list
 * names, so a new one (a library's included) is a deliberate change. The network is Remote
 * Config's alone (ADR 0017).
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class AppManifestTest {
    private val app = ApplicationProvider.getApplicationContext<SleepGuardApplication>()

    @Test
    fun `the app asks for exactly its permissions, the network only for remote config`() {
        val info = app.packageManager.getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS)
        val expected = buildSet {
            add(Manifest.permission.RECORD_AUDIO)
            add(Manifest.permission.FOREGROUND_SERVICE)
            add(Manifest.permission.FOREGROUND_SERVICE_MICROPHONE)
            add(Manifest.permission.POST_NOTIFICATIONS)
            add(Manifest.permission.WAKE_LOCK)
            // WorkManager's
            add(Manifest.permission.FOREGROUND_SERVICE_DATA_SYNC)
            add(Manifest.permission.RECEIVE_BOOT_COMPLETED)
            add("${app.packageName}.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION")
            // Remote Config's (ADR 0017)
            add(Manifest.permission.INTERNET)
            add(Manifest.permission.ACCESS_NETWORK_STATE)
            if (Brand.configuration.health != null) {
                add("android.permission.health.READ_SLEEP")
                add("android.permission.health.WRITE_SLEEP")
            }
        }
        assertEquals(expected, info.requestedPermissions.orEmpty().toSet())
    }

    @Test
    fun `Firebase's components are private to the app`() {
        val info = app.packageManager.getPackageInfo(
            app.packageName,
            PackageManager.GET_SERVICES or PackageManager.GET_PROVIDERS
        )
        val firebase = info.services.orEmpty().filter { it.name.startsWith("com.google.firebase") } +
            info.providers.orEmpty().filter { it.name.startsWith("com.google.firebase") }
        assertTrue(firebase.isNotEmpty())
        assertTrue(firebase.none { it.exported }, firebase.joinToString { it.name })
    }
}
