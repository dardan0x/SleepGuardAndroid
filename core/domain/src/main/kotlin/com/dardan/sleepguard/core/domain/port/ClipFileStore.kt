package com.dardan.sleepguard.core.domain.port

/** The audio clips that belong to nights' events, by file name. */
public interface ClipFileStore {
    /** Removes the named clips. A missing file is not an error: the goal is that it's gone. */
    public suspend fun remove(fileNames: List<String>)
}
