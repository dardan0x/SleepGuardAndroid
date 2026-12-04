package com.dardan.sleepguard.core.domain.port

/** The audio clips that belong to nights' events, by file name. */
public interface ClipFileStore {
    /**
     * Every file in the clips folder, by name, with its size in bytes: what storage limits measure.
     * Throws [java.io.IOException] when the folder can't be listed.
     */
    public suspend fun files(): Map<String, Long>

    /** Removes the named clips. A missing file is not an error: the goal is that it's gone. */
    public suspend fun remove(fileNames: List<String>)
}
