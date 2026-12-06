package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.config.LearnTab
import com.dardan.sleepguard.core.domain.port.AppConfigSource
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

/**
 * What every [AppConfigSource] promises without a remote value to fetch: the built-in values, kept
 * through a refresh. The fake and the adapter's built-in-only source each extend this class; the
 * Firebase source needs a Firebase project and the network, and is checked on a device.
 */
public abstract class AppConfigSourceContract {
    /** A source whose built-in values are [defaults], with nothing remote to fetch. */
    protected abstract fun createSource(defaults: AppConfig): AppConfigSource

    private val defaults = AppConfig.defaults(LearnTab(isVisible = true, url = "https://example.com/learn"))

    @Test
    public fun `before any fetch the values are the built-in ones`(): Unit = runTest {
        assertEquals(defaults, createSource(defaults).observe().first())
    }

    @Test
    public fun `a refresh with nothing to fetch keeps the values in effect, and doesn't throw`(): Unit = runTest {
        val source = createSource(defaults)
        source.refresh()
        source.refresh()
        assertEquals(defaults, source.observe().first())
    }
}
