package com.dardan.sleepguard.platform

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.core.net.toUri

/**
 * The app's page in the Play Store, to update it (iOS's `openAppStore`); the store's web page on
 * a phone without the Play Store, and nothing on one without a browser either.
 */
fun Activity.openStorePage() {
    val pages = listOf(
        "market://details?id=$packageName",
        "https://play.google.com/store/apps/details?id=$packageName"
    )
    for (page in pages) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, page.toUri()))
            return
        } catch (_: ActivityNotFoundException) {
            // Try the next way to the page.
        }
    }
}
