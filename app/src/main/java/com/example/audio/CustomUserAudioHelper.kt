package com.example.audio

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.util.DirectBootStorage
import java.io.File
import java.io.FileOutputStream

data class ImportedUserAudio(
    val absolutePath: String,
    val displayName: String
)

/**
 * Zero-permission Storage Access Framework (SAF) audio importer.
 * Copies the user-selected audio file into DirectBoot app-private storage so
 * Adhan and Immediate Pre-Adhan alarms play reliably even after reboot or Doze mode.
 */
object CustomUserAudioHelper {

    private const val MAX_IMPORT_BYTES = 25L * 1024L * 1024L // 25 MB safety limit

    fun importAudioFromUri(
        context: Context,
        uri: Uri,
        slotKey: String
    ): ImportedUserAudio? {
        return try {
            val resolver = context.contentResolver
            var displayName = "custom_audio.mp3"
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val candidate = cursor.getString(idx)?.trim()
                        if (!candidate.isNullOrBlank()) {
                            displayName = candidate
                        }
                    }
                }
            }

            val ext = displayName.substringAfterLast('.', "mp3")
                .lowercase()
                .filter { it.isLetterOrDigit() }
                .take(5)
                .ifBlank { "mp3" }

            val dir = File(DirectBootStorage.getFilesDir(context), "user_custom_audio").apply { mkdirs() }
            // Remove older copies for this slot to keep storage tidy
            dir.listFiles()?.forEach { old ->
                if (old.name.startsWith("${slotKey}_")) {
                    try { old.delete() } catch (_: Throwable) {}
                }
            }

            val destFile = File(dir, "${slotKey}_${System.currentTimeMillis()}.$ext")
            var totalBytes = 0L
            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        totalBytes += read
                        if (totalBytes > MAX_IMPORT_BYTES) {
                            destFile.delete()
                            return null
                        }
                        output.write(buffer, 0, read)
                    }
                }
            } ?: return null

            if (!destFile.exists() || destFile.length() < 512L) {
                try { destFile.delete() } catch (_: Throwable) {}
                return null
            }

            ImportedUserAudio(
                absolutePath = destFile.absolutePath,
                displayName = displayName.substringBeforeLast('.').ifBlank { displayName }
            )
        } catch (e: Throwable) {
            e.printStackTrace()
            null
        }
    }

    fun deleteImportedFile(path: String?) {
        if (path.isNullOrBlank()) return
        try {
            val file = File(path)
            if (file.exists() && file.parentFile?.name == "user_custom_audio") {
                file.delete()
            }
        } catch (_: Throwable) {}
    }

    fun isReadableLocalAudio(path: String?): Boolean {
        if (path.isNullOrBlank()) return false
        return try {
            val file = File(path)
            file.exists() && file.canRead() && file.length() > 512L
        } catch (_: Throwable) {
            false
        }
    }

    data class CustomAudioAuditReport(
        val totalFiles: Int,
        val totalBytes: Long,
        val activeFilesCount: Int,
        val orphanFiles: List<File>,
        val orphanBytes: Long
    )

    fun collectReferencedAudioPaths(settings: com.example.model.AppSettings): Set<String> {
        val prayerSettings = listOf(
            settings.fajrSettings,
            settings.dhuhrSettings,
            settings.asrSettings,
            settings.maghribSettings,
            settings.ishaSettings
        )
        val paths = linkedSetOf<String>()
        prayerSettings.forEach { p ->
            if (p.customAthanAudioPath.isNotBlank()) paths.add(File(p.customAthanAudioPath).absolutePath)
            if (p.customImmediateAudioPath.isNotBlank()) paths.add(File(p.customImmediateAudioPath).absolutePath)
        }
        return paths
    }

    fun auditCustomAudioStorage(
        context: Context,
        settings: com.example.model.AppSettings
    ): CustomAudioAuditReport {
        val candidateDirs = listOf(
            File(DirectBootStorage.getFilesDir(context), "user_custom_audio"),
            File(context.filesDir, "user_custom_audio")
        ).distinctBy { it.absolutePath }

        val referencedPaths = collectReferencedAudioPaths(settings)
        val allFiles = candidateDirs
            .filter { it.exists() && it.isDirectory }
            .flatMap { dir -> dir.listFiles()?.filter { it.isFile }.orEmpty() }
            .distinctBy { it.absolutePath }

        var totalBytes = 0L
        var activeCount = 0
        val orphans = mutableListOf<File>()
        var orphanBytes = 0L

        allFiles.forEach { file ->
            val len = file.length()
            totalBytes += len
            if (file.absolutePath in referencedPaths) {
                activeCount++
            } else {
                orphans.add(file)
                orphanBytes += len
            }
        }

        return CustomAudioAuditReport(
            totalFiles = allFiles.size,
            totalBytes = totalBytes,
            activeFilesCount = activeCount,
            orphanFiles = orphans,
            orphanBytes = orphanBytes
        )
    }

    fun cleanupUnusedCustomAudio(
        context: Context,
        settings: com.example.model.AppSettings
    ): Int {
        val report = auditCustomAudioStorage(context, settings)
        var deletedCount = 0
        report.orphanFiles.forEach { file ->
            try {
                if (file.exists() && file.delete()) {
                    deletedCount++
                }
            } catch (_: Throwable) {}
        }
        return deletedCount
    }
}
