package com.dardan.sleepguard.adapter.melodies

import android.util.AtomicFile
import com.dardan.sleepguard.core.domain.interrupter.CustomMelodies
import com.dardan.sleepguard.core.domain.interrupter.Melody
import java.io.File
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** The recordings' list as stored: the recordings, oldest first, and the id the next one gets. */
internal data class MelodyIndex(val melodies: List<Melody> = emptyList(), val nextId: Int = CustomMelodies.FIRST_ID) {
    /** Replaces the list in one step: a crash leaves the old one or the new one. */
    fun write(directory: File) {
        val json = JSONObject()
            .put(NEXT_ID, nextId)
            .put(
                MELODIES,
                JSONArray(
                    melodies.map {
                        JSONObject().put(ID, it.id).put(FILENAME, it.filename).put(NAME, it.customName)
                    }
                )
            )
        val file = AtomicFile(File(directory, FILE))
        val out = file.startWrite()
        try {
            out.write(json.toString().toByteArray())
            file.finishWrite(out)
        } catch (failure: java.io.IOException) {
            file.failWrite(out)
            throw failure
        }
    }

    companion object {
        /** The list's file name, beside the recordings (iOS's). */
        const val FILE = "melodies.json"
        private const val NEXT_ID = "nextID"
        private const val MELODIES = "melodies"
        private const val ID = "id"
        private const val FILENAME = "filename"
        private const val NAME = "customName"

        /**
         * The stored list. None yet, or one that can't be read, is an empty list, as on iOS: the
         * recordings start again, and a new one replaces a left-over file of the same name.
         */
        fun read(directory: File): MelodyIndex {
            val file = File(directory, FILE)
            if (!file.exists()) return MelodyIndex()
            return try {
                val json = JSONObject(AtomicFile(file).readFully().decodeToString())
                val list = json.getJSONArray(MELODIES)
                val melodies = List(list.length()) { i ->
                    val item = list.getJSONObject(i)
                    Melody(item.getInt(ID), item.getString(FILENAME), customName = item.getString(NAME))
                }
                MelodyIndex(melodies, json.getInt(NEXT_ID))
            } catch (_: JSONException) {
                MelodyIndex()
            }
        }
    }
}
