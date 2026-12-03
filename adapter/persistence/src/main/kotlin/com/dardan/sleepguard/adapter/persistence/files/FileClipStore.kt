package com.dardan.sleepguard.adapter.persistence.files

import com.dardan.sleepguard.core.domain.port.ClipFileStore
import java.io.File
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * [ClipFileStore] over a folder in app-private storage. File I/O blocks, so it
 * moves to [ioDispatcher], injected so tests run it on a test dispatcher.
 *
 * A name that isn't a plain file name is skipped, not an error: a bad name in a
 * stored event must not keep the other clips from being removed.
 */
internal class FileClipStore(private val directory: File, private val ioDispatcher: CoroutineDispatcher) :
    ClipFileStore {
    override suspend fun remove(fileNames: List<String>) = withContext(ioDispatcher) {
        fileNames.filter(::isPlainFileName).forEach { File(directory, it).delete() }
    }

    /** Only a file directly inside the folder: never a path, the folder itself, or its parent. */
    private fun isPlainFileName(name: String) =
        name.isNotBlank() && name == File(name).name && name != "." && name != ".."
}
