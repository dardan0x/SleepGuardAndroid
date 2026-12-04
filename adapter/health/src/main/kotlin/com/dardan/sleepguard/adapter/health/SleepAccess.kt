package com.dardan.sleepguard.adapter.health

import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.SleepSessionRecord

/** The sleep permissions the app asks for, and the one that lets it write a night. */
internal object SleepAccess {
    val write: String = HealthPermission.getWritePermission(SleepSessionRecord::class)

    /** Reading comes with the stages (F13-T2); asked for now, so the user answers once. */
    val all: Set<String> = setOf(write, HealthPermission.getReadPermission(SleepSessionRecord::class))
}

/** Health Connect's permission screen for [SleepAccess.all]: true when writing sleep is allowed. */
internal class SleepAccessContract : ActivityResultContract<Unit, Boolean>() {
    private val permissions = PermissionController.createRequestPermissionResultContract()

    override fun createIntent(context: Context, input: Unit): Intent =
        permissions.createIntent(context, SleepAccess.all)

    override fun parseResult(resultCode: Int, intent: Intent?): Boolean =
        SleepAccess.write in permissions.parseResult(resultCode, intent)
}
