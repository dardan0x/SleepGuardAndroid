package com.dardan.sleepguard.platform

import android.app.Activity
import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.ui.graphics.toArgb
import androidx.core.net.toUri
import com.dardan.sleepguard.R
import com.dardan.sleepguard.core.designsystem.Palette

/**
 * Opens the brand's Learn page in a Custom Tab, its bar in the brand's background. The browser
 * fetches the page, so the app itself needs no `INTERNET` permission. A phone with no browser
 * at all says so instead of opening nothing.
 */
fun Activity.openLearnPage(url: String, palette: Palette) {
    val bar = CustomTabColorSchemeParams.Builder().setToolbarColor(palette.bgPrimary.toArgb()).build()
    val tab = CustomTabsIntent.Builder()
        .setColorScheme(CustomTabsIntent.COLOR_SCHEME_DARK)
        .setDefaultColorSchemeParams(bar)
        .build()
    try {
        tab.launchUrl(this, url.toUri())
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, R.string.learn_no_browser, Toast.LENGTH_LONG).show()
    }
}
