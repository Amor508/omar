package com.example.model

/**
 * Represents the information about an available app update.
 */
data class AppUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val releaseDate: String,
    val downloadUrl: String,
    val apkSizeBytes: Long,
    val changelogAr: List<String>,
    val changelogEn: List<String>,
    val isMandatory: Boolean = false,
    val minSupportedVersionCode: Int = 1
)

/**
 * Download and install status of an in-app update.
 */
sealed class UpdateDownloadState {
    object Idle : UpdateDownloadState()
    object Checking : UpdateDownloadState()
    data class UpdateAvailable(val info: AppUpdateInfo) : UpdateDownloadState()
    object UpToDate : UpdateDownloadState()
    data class Downloading(val progressPercent: Int, val bytesDownloaded: Long, val totalBytes: Long) : UpdateDownloadState()
    data class DownloadCompleted(val apkPath: String, val info: AppUpdateInfo) : UpdateDownloadState()
    data class Error(val messageAr: String, val messageEn: String) : UpdateDownloadState()
}
