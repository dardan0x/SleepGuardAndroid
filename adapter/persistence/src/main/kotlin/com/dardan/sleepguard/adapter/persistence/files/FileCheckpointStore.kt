package com.dardan.sleepguard.adapter.persistence.files

import android.util.AtomicFile
import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.json.JSONException

/**
 * [RecordingCheckpointStore] as one JSON file, replaced atomically ([AtomicFile]): a
 * write that fails, or a process killed mid-write, leaves the previous checkpoint.
 * File I/O blocks, so it moves to [ioDispatcher].
 */
internal class FileCheckpointStore(file: File, private val ioDispatcher: CoroutineDispatcher) :
    RecordingCheckpointStore {
    private val file = AtomicFile(file)

    override suspend fun save(night: Night) = withContext(ioDispatcher) {
        val stream = file.startWrite()
        try {
            stream.write(CheckpointCodec.encode(night).toByteArray())
            file.finishWrite(stream)
        } catch (failure: IOException) {
            file.failWrite(stream)
            throw failure
        }
    }

    /** A damaged checkpoint, or none, is nothing to recover. */
    override suspend fun load(): Night? = withContext(ioDispatcher) {
        try {
            CheckpointCodec.decode(file.readFully().decodeToString())
        } catch (_: IOException) {
            null
        } catch (_: JSONException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    override suspend fun clear() = withContext(ioDispatcher) { file.delete() }
}
