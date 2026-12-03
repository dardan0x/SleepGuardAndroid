package com.dardan.sleepguard.core.domain.common

import kotlin.coroutines.cancellation.CancellationException

/**
 * [runCatching] for suspending work: catches failures, never cancellation.
 * `runCatching` would swallow a [CancellationException] and keep a cancelled
 * coroutine running (error-handling.md).
 */
public suspend inline fun <T> suspendRunCatching(crossinline block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (cancellation: CancellationException) {
    throw cancellation
} catch (
    @Suppress("TooGenericExceptionCaught") failure: Exception
) {
    Result.failure(failure)
}
