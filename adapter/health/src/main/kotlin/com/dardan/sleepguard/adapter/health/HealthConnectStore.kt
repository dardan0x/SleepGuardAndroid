package com.dardan.sleepguard.adapter.health

import android.content.Context
import android.os.RemoteException
import androidx.health.connect.client.HealthConnectClient
import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.port.HealthStore
import java.io.IOException
import java.time.ZoneId
import kotlin.math.roundToInt

/**
 * [HealthStore] on Health Connect. Its client is main-safe (calls go to the Health Connect
 * service); a failure to reach the service is an [IOException], as the port says.
 */
internal class HealthConnectStore(
    private val context: Context,
    private val appName: String,
    private val zone: () -> ZoneId
) : HealthStore {
    private val client by lazy { HealthConnectClient.getOrCreate(context) }

    override fun isAvailable(): Boolean = HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE

    override suspend fun canWrite(): Boolean =
        isAvailable() && reaching { SleepAccess.write in client.permissionController.getGrantedPermissions() }

    override suspend fun write(night: Night, summary: NightSummary) {
        val notes = context.resources.getQuantityString(
            R.plurals.health_night_notes,
            summary.eventCount,
            summary.eventCount,
            (summary.snoringShare * PERCENT).roundToInt()
        )
        val record = SleepSessions.record(night, title = appName, notes = notes, zone = zone())
        reaching { client.insertRecords(listOf(record)) }
    }

    /** The service's own failures (it went away, it isn't bound) as the port's [IOException]. */
    private inline fun <T> reaching(call: () -> T): T = try {
        call()
    } catch (e: RemoteException) {
        throw IOException("Health Connect couldn't be reached", e)
    } catch (e: IllegalStateException) {
        throw IOException("Health Connect couldn't be reached", e)
    }

    private companion object {
        const val PERCENT = 100
    }
}
