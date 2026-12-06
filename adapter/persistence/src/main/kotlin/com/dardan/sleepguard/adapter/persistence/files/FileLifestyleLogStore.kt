package com.dardan.sleepguard.adapter.persistence.files

import android.util.AtomicFile
import com.dardan.sleepguard.core.domain.briefing.LifestyleChip
import com.dardan.sleepguard.core.domain.briefing.LifestyleLog
import com.dardan.sleepguard.core.domain.port.LifestyleLogStore
import java.io.File
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * [LifestyleLogStore] as one JSON array, oldest first (SleepFiles' `LifestyleLogFile`), replaced
 * atomically: a failed write leaves the previous answers. Nights are epoch milliseconds, chips
 * iOS's raw values; a chip this version doesn't know is skipped. File I/O moves to [ioDispatcher].
 */
internal class FileLifestyleLogStore(file: File, private val ioDispatcher: CoroutineDispatcher) : LifestyleLogStore {
    private val file = AtomicFile(file)

    /** Nothing stored, or a damaged file, is no answers (iOS starts empty too). */
    override suspend fun logs(): List<LifestyleLog> = withContext(ioDispatcher) { read() }

    override suspend fun save(log: LifestyleLog) = withContext(ioDispatcher) {
        val all = read().filter { it.night != log.night } + log
        val stream = file.startWrite()
        try {
            stream.write(encode(all).toByteArray())
            file.finishWrite(stream)
        } catch (failure: IOException) {
            file.failWrite(stream)
            throw failure
        }
    }

    private fun read(): List<LifestyleLog> = try {
        decode(file.readFully().decodeToString())
    } catch (_: IOException) {
        emptyList()
    } catch (_: JSONException) {
        emptyList()
    }

    private fun encode(logs: List<LifestyleLog>): String = JSONArray(
        logs.map { log ->
            JSONObject()
                .put(NIGHT, log.night.toEpochMilli())
                .put(CHIPS, JSONArray(log.chips.sortedBy { it.ordinal }.map { it.stored }))
        }
    ).toString()

    private fun decode(text: String): List<LifestyleLog> {
        val array = JSONArray(text)
        return (0 until array.length()).map { index ->
            val entry = array.getJSONObject(index)
            val chips = entry.getJSONArray(CHIPS)
            LifestyleLog(
                night = Instant.ofEpochMilli(entry.getLong(NIGHT)),
                chips = (0 until chips.length())
                    .mapNotNull { stored -> LifestyleChip.entries.find { it.stored == chips.getString(stored) } }
                    .toSet()
            )
        }
    }

    private companion object {
        const val NIGHT = "nightMs"
        const val CHIPS = "chips"
    }
}
