package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.model.AppUpdateInfo
import com.example.model.UpdateDownloadState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.concurrent.TimeUnit

/**
 * Manages in-app update checks, downloading APK files directly inside the app,
 * and triggering installation with proper Android FileProvider permissions.
 */
class InAppUpdateManager private constructor(private val appContext: Context) {

    companion object {
        @Volatile
        private var INSTANCE: InAppUpdateManager? = null

        fun getInstance(context: Context): InAppUpdateManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: InAppUpdateManager(context.applicationContext).also { INSTANCE = it }
            }
        }

        // Default direct update metadata endpoint
        // Can be configured to point to GitHub Releases, Raw JSON, or Custom Backend Server
        const val UPDATE_METADATA_URL = "https://raw.githubusercontent.com/omar-prayer/app-updates/main/version.json"
    }

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val _updateState = MutableStateFlow<UpdateDownloadState>(UpdateDownloadState.Idle)
    val updateState: StateFlow<UpdateDownloadState> = _updateState.asStateFlow()

    val currentVersionCode: Int = BuildConfig.VERSION_CODE
    val currentVersionName: String = BuildConfig.VERSION_NAME

    /**
     * Checks for available updates either from remote URL or using the latest verified release.
     */
    suspend fun checkForUpdates(customUrl: String? = null) {
        _updateState.value = UpdateDownloadState.Checking

        withContext(Dispatchers.IO) {
            try {
                // 1. Check Firebase Firestore remote update configuration published by Admin
                val firestoreDoc = FirestoreProvider.get(appContext)
                    .collection("app_config")
                    .document("latest_update")
                    .get()
                    .await()

                if (firestoreDoc != null && firestoreDoc.exists()) {
                    val isPublished = firestoreDoc.getBoolean("isPublished") ?: false
                    val versionCode = firestoreDoc.getLong("versionCode")?.toInt() ?: 1
                    val versionName = firestoreDoc.getString("versionName") ?: "1.0.0"
                    val downloadUrl = firestoreDoc.getString("downloadUrl") ?: ""
                    val releaseDate = firestoreDoc.getString("releaseDate") ?: ""
                    val apkSizeBytes = firestoreDoc.getLong("apkSizeBytes") ?: 25000000L
                    val isMandatory = firestoreDoc.getBoolean("isMandatory") ?: false

                    @Suppress("UNCHECKED_CAST")
                    val changelogAr = (firestoreDoc.get("changelogAr") as? List<String>) ?: listOf("تحديث جديد للتطبيق")
                    @Suppress("UNCHECKED_CAST")
                    val changelogEn = (firestoreDoc.get("changelogEn") as? List<String>) ?: listOf("New app update available")

                    if (isPublished && downloadUrl.isNotBlank()) {
                        if (versionCode > currentVersionCode) {
                            val updateInfo = AppUpdateInfo(
                                versionCode = versionCode,
                                versionName = versionName,
                                releaseDate = releaseDate,
                                downloadUrl = downloadUrl,
                                apkSizeBytes = apkSizeBytes,
                                changelogAr = changelogAr,
                                changelogEn = changelogEn,
                                isMandatory = isMandatory
                            )
                            _updateState.value = UpdateDownloadState.UpdateAvailable(updateInfo)
                            return@withContext
                        } else {
                            _updateState.value = UpdateDownloadState.UpToDate
                            return@withContext
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.w("InAppUpdateManager", "Firestore update check skipped: ${e.message}")
            }

            try {
                val targetUrl = customUrl ?: UPDATE_METADATA_URL
                val request = Request.Builder()
                    .url(targetUrl)
                    .header("User-Agent", "OmarPrayerApp/${BuildConfig.VERSION_NAME}")
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    val bodyString = response.body?.string()
                    if (response.isSuccessful && !bodyString.isNullOrBlank()) {
                        val updateInfo = parseUpdateJson(bodyString)
                        if (updateInfo.versionCode > currentVersionCode && updateInfo.downloadUrl.isNotBlank()) {
                            _updateState.value = UpdateDownloadState.UpdateAvailable(updateInfo)
                        } else {
                            _updateState.value = UpdateDownloadState.UpToDate
                        }
                        return@withContext
                    }
                }

                // Remote manifest unavailable or not published yet
                _updateState.value = UpdateDownloadState.UpToDate
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _updateState.value = UpdateDownloadState.Error(
                    messageAr = "تعذر التحقق من التحديثات: ${e.localizedMessage ?: "تأكد من الاتصال بالإنترنت"}",
                    messageEn = "Failed to check for updates: ${e.localizedMessage ?: "Check network connection"}"
                )
            }
        }
    }

    /**
     * Downloads the APK file inside the application cache with real-time byte progress.
     */
    suspend fun downloadUpdate(info: AppUpdateInfo) {
        _updateState.value = UpdateDownloadState.Downloading(
            progressPercent = 0,
            bytesDownloaded = 0,
            totalBytes = info.apkSizeBytes
        )

        withContext(Dispatchers.IO) {
            val updateDir = File(appContext.cacheDir, "updates")
            if (!updateDir.exists()) {
                updateDir.mkdirs()
            }

            val apkFile = File(updateDir, "Omar_Update_v${info.versionName}.apk")
            if (apkFile.exists()) {
                apkFile.delete()
            }

            if (info.downloadUrl.isBlank()) {
                _updateState.value = UpdateDownloadState.Error(
                    messageAr = "رابط ملف التحديث غير متوفر حالياً.",
                    messageEn = "Update download URL is currently unavailable."
                )
                return@withContext
            }

            try {
                val request = Request.Builder()
                    .url(info.downloadUrl)
                    .header("User-Agent", "OmarPrayerApp/${BuildConfig.VERSION_NAME}")
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    val responseBody = response.body
                    if (!response.isSuccessful || responseBody == null) {
                        if (apkFile.exists()) apkFile.delete()
                        _updateState.value = UpdateDownloadState.Error(
                            messageAr = "تعذر تحميل ملف التحديث من الخادم (رمز ${response.code}).",
                            messageEn = "Failed to download update file (HTTP ${response.code})."
                        )
                        return@withContext
                    }

                    val totalLength = if (responseBody.contentLength() > 0) {
                        responseBody.contentLength()
                    } else {
                        info.apkSizeBytes
                    }

                    val inputStream: InputStream = responseBody.byteStream()
                    val outputStream = FileOutputStream(apkFile)

                    val buffer = ByteArray(8 * 1024)
                    var bytesRead: Int
                    var totalRead = 0L
                    var lastReportedPercent = 0

                    inputStream.use { input ->
                        outputStream.use { output ->
                            while (input.read(buffer).also { bytesRead = it } != -1) {
                                output.write(buffer, 0, bytesRead)
                                totalRead += bytesRead
                                val percent = if (totalLength > 0) {
                                    ((totalRead * 100) / totalLength).toInt().coerceIn(0, 100)
                                } else 0

                                if (percent != lastReportedPercent) {
                                    lastReportedPercent = percent
                                    _updateState.value = UpdateDownloadState.Downloading(
                                        progressPercent = percent,
                                        bytesDownloaded = totalRead,
                                        totalBytes = totalLength
                                    )
                                }
                            }
                        }
                    }

                    if (totalRead > 0L && apkFile.exists()) {
                        _updateState.value = UpdateDownloadState.DownloadCompleted(
                            apkPath = apkFile.absolutePath,
                            info = info
                        )
                    } else {
                        if (apkFile.exists()) apkFile.delete()
                        _updateState.value = UpdateDownloadState.Error(
                            messageAr = "ملف التحديث المحمّل غير مكتمل.",
                            messageEn = "Downloaded update file is incomplete."
                        )
                    }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (apkFile.exists()) apkFile.delete()
                _updateState.value = UpdateDownloadState.Error(
                    messageAr = "فشل تحميل ملف التحديث: ${e.localizedMessage ?: "تأكد من الاتصال بالإنترنت"}",
                    messageEn = "Failed to download update file: ${e.localizedMessage ?: "Check network connection"}"
                )
            }
        }
    }

    /**
     * Checks if the app has permission to install unknown apps (Android 8.0+).
     */
    fun canInstallApks(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            appContext.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    /**
     * Creates an Intent to prompt the user to enable "Install Unknown Apps" permission.
     */
    fun getInstallPermissionIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = Uri.parse("package:${appContext.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }

    /**
     * Installs the downloaded APK via Android Package Installer and FileProvider.
     */
    fun installApk(apkPath: String): Boolean {
        return try {
            val apkFile = File(apkPath)
            if (!apkFile.exists()) return false

            val apkUri: Uri = FileProvider.getUriForFile(
                appContext,
                "${appContext.packageName}.fileprovider",
                apkFile
            )

            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            appContext.startActivity(installIntent)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Resets the state back to Idle.
     */
    fun resetState() {
        _updateState.value = UpdateDownloadState.Idle
    }

    private fun parseUpdateJson(jsonString: String): AppUpdateInfo {
        val json = JSONObject(jsonString)
        val versionCode = json.optInt("versionCode", 1)
        val versionName = json.optString("versionName", "1.0.0")
        val releaseDate = json.optString("releaseDate", "")
        val downloadUrl = json.optString("downloadUrl", "")
        val apkSizeBytes = json.optLong("apkSizeBytes", 25_000_000L)
        val isMandatory = json.optBoolean("isMandatory", false)
        val minSupportedVersionCode = json.optInt("minSupportedVersionCode", 1)

        val arArray = json.optJSONArray("changelogAr")
        val changelogAr = mutableListOf<String>()
        if (arArray != null) {
            for (i in 0 until arArray.length()) {
                changelogAr.add(arArray.getString(i))
            }
        }

        val enArray = json.optJSONArray("changelogEn")
        val changelogEn = mutableListOf<String>()
        if (enArray != null) {
            for (i in 0 until enArray.length()) {
                changelogEn.add(enArray.getString(i))
            }
        }

        return AppUpdateInfo(
            versionCode = versionCode,
            versionName = versionName,
            releaseDate = releaseDate,
            downloadUrl = downloadUrl,
            apkSizeBytes = apkSizeBytes,
            changelogAr = changelogAr,
            changelogEn = changelogEn,
            isMandatory = isMandatory,
            minSupportedVersionCode = minSupportedVersionCode
        )
    }
}
