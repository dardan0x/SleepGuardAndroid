package com.dardan.sleepguard.platform

import android.app.Activity
import android.content.Intent
import androidx.core.content.FileProvider
import com.dardan.sleepguard.feature.nightdetail.ShareRequest
import java.io.File

/**
 * Hands a night's report or an event's clip to the system's share sheet, started by the user,
 * through the app's `FileProvider` (security-and-privacy.md): the receiving app gets read access
 * to that one file, for that one share. [reports] and [clips] are the folders the provider names.
 */
class FileSharing(private val reports: File, private val clips: File) {
    fun share(activity: Activity, request: ShareRequest) {
        val (folder, type) = when (request) {
            is ShareRequest.Report -> reports to PDF
            is ShareRequest.Clip -> clips to if (request.fileName.endsWith(".wav")) WAV else M4A
        }
        // The night detail offers only a report just written and clips it found on disk; a file
        // gone since then (swept, or replaced by a newer report) has nothing left to share.
        val file = File(folder, request.fileName).takeIf { it.isFile } ?: return
        val uri = FileProvider.getUriForFile(activity, "${activity.packageName}$AUTHORITY_SUFFIX", file)
        val send = Intent(Intent.ACTION_SEND)
            .setType(type)
            .putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        activity.startActivity(Intent.createChooser(send, null))
    }

    companion object {
        /** The provider's authority after the application id (the manifest's `files` provider). */
        const val AUTHORITY_SUFFIX = ".files"
        private const val PDF = "application/pdf"
        private const val M4A = "audio/mp4"
        private const val WAV = "audio/wav"
    }
}
