package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.port.ClipFileStore

/**
 * An in-memory clips folder: [stored] files by name with their sizes. Records what was asked
 * to be removed. Passes [ClipFileStoreContract], like the file adapter.
 */
public class FakeClipFileStore(files: Map<String, Long> = emptyMap()) : ClipFileStore {
    public val stored: MutableMap<String, Long> = files.toMutableMap()

    /** Every name passed to [remove], in order. */
    public val removed: MutableList<String> = mutableListOf()

    /** Thrown once by the next [files], then cleared. */
    public var failure: Exception? = null

    override suspend fun files(): Map<String, Long> {
        failure?.let {
            failure = null
            throw it
        }
        return stored.toMap()
    }

    override suspend fun remove(fileNames: List<String>) {
        removed += fileNames
        stored -= fileNames.toSet()
    }
}
