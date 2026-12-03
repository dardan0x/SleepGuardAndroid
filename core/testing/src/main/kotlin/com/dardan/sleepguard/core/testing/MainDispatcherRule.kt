package com.dardan.sleepguard.core.testing

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Replaces `Dispatchers.Main` for a test, so `viewModelScope` runs on a test
 * dispatcher: work completes deterministically, with no real threads and no sleeps.
 *
 * Unconfined by default: a ViewModel's launched work runs eagerly, so a test can
 * call an intent and assert the state on the next line. Pass a
 * `StandardTestDispatcher` to observe intermediate states (testing-strategy.md).
 */
@OptIn(ExperimentalCoroutinesApi::class)
public class MainDispatcherRule(public val dispatcher: TestDispatcher = UnconfinedTestDispatcher()) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
