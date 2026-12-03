package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.port.ClipFileStore

/** Records what was removed. */
public class FakeClipFileStore : ClipFileStore {
    public val removed: MutableList<String> = mutableListOf()

    override suspend fun remove(fileNames: List<String>) {
        removed += fileNames
    }
}
