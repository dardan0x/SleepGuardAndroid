package com.dardan.sleepguard.adapter.health

import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.SleepSessionRecord

/** The sleep permissions the app asks for, both at once: writing nights, reading stages. */
internal object SleepAccess {
    val write: String = HealthPermission.getWritePermission(SleepSessionRecord::class)
    val read: String = HealthPermission.getReadPermission(SleepSessionRecord::class)
    val all: Set<String> = setOf(write, read)
}

/** Health Connect's permission screen for [SleepAccess.all]: true when writing sleep is allowed. */
internal class SleepAccessContract : ActivityResultContract<Unit, Boolean>() {
    private val permissions = PermissionController.createRequestPermissionResultContract()

    override fun createIntent(context: Context, input: Unit): Intent =
        permissions.createIntent(context, SleepAccess.all)

    override fun parseResult(resultCode: Int, intent: Intent?): Boolean =
        SleepAccess.write in permissions.parseResult(resultCode, intent)
}
