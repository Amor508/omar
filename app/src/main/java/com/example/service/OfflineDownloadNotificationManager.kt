package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.audio.RealAzkarAudioManager
import com.example.model.QuranReciter
import com.example.ui.components.MushafDownloadHelper
import com.example.ui.screens.MushafDatabase
import com.example.util.HapticHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class GlobalDownloadState(
    val isDownloading: Boolean = false,
    val taskId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val progress: Float = 0f,
    val currentCount: Int = 0,
    val totalCount: Int = 0,
    val completedNonce: Int = 0
)

/**
 * Application-scoped download engine that continues running in the background
 * even when the user switches tabs, closes screens, or minimizes the app,
 * displaying a live progress bar in the Android system notification shade.
 */
object OfflineDownloadNotificationManager {

    const val ACTION_CANCEL_DOWNLOAD = "com.aistudio.omar.ACTION_CANCEL_OFFLINE_DOWNLOAD"
    private const val CHANNEL_ID = "omar_offline_downloads_channel"
    private const val PROGRESS_NOTIF_ID = 4088
    private const val COMPLETE_NOTIF_ID = 4089

    private val downloadScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var activeJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null

    private val _state = MutableStateFlow(GlobalDownloadState())
    val state: StateFlow<GlobalDownloadState> = _state.asStateFlow()

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val existing = nm.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val ch = NotificationChannel(
                    CHANNEL_ID,
                    "تنزيلات المصحف والصوتيات (عمر)",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "شريط تقدم تنزيل صفحات مصحف المدينة والتلاوات والأذكار في الخلفية"
                    setShowBadge(false)
                    setSound(null, null)
                    enableVibration(false)
                }
                nm.createNotificationChannel(ch)
            }
        }
    }

    private fun acquireWakeLock(context: Context) {
        try {
            if (wakeLock == null) {
                val pm = context.applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
                wakeLock = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "omar:OfflineDownloadWakeLock")?.apply {
                    setReferenceCounted(false)
                }
            }
            if (wakeLock?.isHeld == false) {
                wakeLock?.acquire(45 * 60 * 1000L)
            }
        } catch (_: Throwable) {}
    }

    private fun releaseWakeLock() {
        try {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        } catch (_: Throwable) {}
    }

    private fun postProgressNotification(
        context: Context,
        title: String,
        subtitle: String,
        current: Int,
        total: Int,
        isArabic: Boolean
    ) {
        try {
            val appCtx = context.applicationContext
            ensureChannel(appCtx)
            val nm = appCtx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

            val openIntent = Intent(appCtx, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPi = PendingIntent.getActivity(
                appCtx,
                4081,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val cancelIntent = Intent(appCtx, DownloadCancelReceiver::class.java).apply {
                action = ACTION_CANCEL_DOWNLOAD
            }
            val cancelPi = PendingIntent.getBroadcast(
                appCtx,
                4082,
                cancelIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val safeTotal = total.coerceAtLeast(1)
            val safeCurrent = current.coerceIn(0, safeTotal)
            val pct = ((safeCurrent.toFloat() / safeTotal.toFloat()) * 100).toInt().coerceIn(0, 100)

            val notif = NotificationCompat.Builder(appCtx, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle("$title ($pct%)")
                .setContentText(subtitle)
                .setSubText("$safeCurrent / $safeTotal")
                .setProgress(safeTotal, safeCurrent, false)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(openPi)
                .addAction(
                    android.R.drawable.ic_menu_close_clear_cancel,
                    if (isArabic) "إيقاف التحميل" else "Stop Download",
                    cancelPi
                )
                .build()

            nm.notify(PROGRESS_NOTIF_ID, notif)
        } catch (_: Throwable) {}
    }

    private fun postCompletionNotification(
        context: Context,
        title: String,
        message: String,
        isSuccess: Boolean
    ) {
        try {
            val appCtx = context.applicationContext
            ensureChannel(appCtx)
            val nm = appCtx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            nm.cancel(PROGRESS_NOTIF_ID)

            val openIntent = Intent(appCtx, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPi = PendingIntent.getActivity(
                appCtx,
                4083,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notif = NotificationCompat.Builder(appCtx, CHANNEL_ID)
                .setSmallIcon(
                    if (isSuccess) android.R.drawable.stat_sys_download_done
                    else android.R.drawable.stat_notify_error
                )
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true)
                .setOngoing(false)
                .setContentIntent(openPi)
                .build()

            nm.notify(COMPLETE_NOTIF_ID, notif)
        } catch (_: Throwable) {}
    }

    fun cancelActiveDownload(context: Context? = null) {
        activeJob?.cancel()
        activeJob = null
        releaseWakeLock()
        val prevNonce = _state.value.completedNonce
        _state.value = GlobalDownloadState(completedNonce = prevNonce + 1)
        if (context != null) {
            try {
                val nm = context.applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                nm?.cancel(PROGRESS_NOTIF_ID)
            } catch (_: Throwable) {}
        }
    }

    /**
     * 1. Background Medina Mushaf Printed Page Images Download (1..604 PNG)
     */
    fun startMushafPageImagesDownload(
        context: Context,
        range: IntRange,
        labelAr: String,
        labelEn: String,
        isArabic: Boolean
    ) {
        if (_state.value.isDownloading) {
            Toast.makeText(
                context,
                if (isArabic) "يوجد تنزيل جارٍ حالياً في الإشعارات" else "A download is already in progress",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val appCtx = context.applicationContext
        val pagesList = range.toList()
        if (pagesList.isEmpty()) return

        acquireWakeLock(appCtx)
        val initialTitle = if (isArabic) "تنزيل صفحات المصحف: $labelAr" else "Downloading Mushaf Pages: $labelEn"
        _state.value = GlobalDownloadState(
            isDownloading = true,
            taskId = "mushaf_pages",
            title = initialTitle,
            subtitle = "0 / ${pagesList.size}",
            progress = 0f,
            currentCount = 0,
            totalCount = pagesList.size,
            completedNonce = _state.value.completedNonce
        )
        postProgressNotification(appCtx, initialTitle, "0 / ${pagesList.size}", 0, pagesList.size, isArabic)

        activeJob = downloadScope.launch {
            var successCount = 0
            try {
                pagesList.forEachIndexed { idx, pageNum ->
                    ensureActive()
                    val done = idx + 1
                    val tot = pagesList.size
                    val prog = idx.toFloat() / tot.toFloat().coerceAtLeast(1f)
                    val sub = if (isArabic) {
                        "صفحة $pageNum ($done من $tot) • يستمر في الخلفية"
                    } else {
                        "Page $pageNum ($done of $tot) • Running in background"
                    }
                    _state.value = _state.value.copy(
                        title = initialTitle,
                        subtitle = sub,
                        progress = prog,
                        currentCount = done,
                        totalCount = tot
                    )
                    postProgressNotification(appCtx, initialTitle, sub, idx, tot, isArabic)

                    val ok = MushafDownloadHelper.downloadSinglePageImageBlocking(appCtx, pageNum)
                    if (ok) successCount++
                    if (idx % 5 == 0) {
                        _state.value = _state.value.copy(completedNonce = _state.value.completedNonce + 1)
                    }
                }
                val doneTitle = if (isArabic) "اكتمل تنزيل صفحات مصحف المدينة ✓" else "Medina Mushaf Pages Downloaded ✓"
                val doneMsg = if (isArabic) {
                    "تم حفظ $successCount من ${pagesList.size} صفحة للعمل بدون إنترنت ($labelAr)"
                } else {
                    "Saved $successCount/${pagesList.size} pages offline ($labelEn)"
                }
                postCompletionNotification(appCtx, doneTitle, doneMsg, isSuccess = true)
                withContext(Dispatchers.Main) {
                    HapticHelper.vibrateCompletion(appCtx)
                    Toast.makeText(appCtx, doneMsg, Toast.LENGTH_LONG).show()
                }
            } catch (_: CancellationException) {
                val cancelTitle = if (isArabic) "تم إيقاف التنزيل" else "Download Stopped"
                val cancelMsg = if (isArabic) "تم الاحتفاظ بـ $successCount صفحة تم تنزيلها أوفلاين" else "Kept $successCount downloaded pages"
                postCompletionNotification(appCtx, cancelTitle, cancelMsg, isSuccess = false)
            } catch (_: Throwable) {
                val errTitle = if (isArabic) "توقف التنزيل مؤقتاً" else "Download Interrupted"
                val errMsg = if (isArabic) "تحقق من اتصال الإنترنت (تم حفظ $successCount صفحة)" else "Check internet (saved $successCount pages)"
                postCompletionNotification(appCtx, errTitle, errMsg, isSuccess = false)
            } finally {
                releaseWakeLock()
                _state.value = GlobalDownloadState(
                    isDownloading = false,
                    completedNonce = _state.value.completedNonce + 1
                )
            }
        }
    }

    /**
     * 2. Background Medina Mushaf Page Audio Download (1..604 MP3)
     */
    fun startMushafAudioPagesDownload(
        context: Context,
        reciter: QuranReciter,
        range: IntRange,
        labelAr: String,
        labelEn: String,
        isArabic: Boolean
    ) {
        if (_state.value.isDownloading) {
            Toast.makeText(
                context,
                if (isArabic) "يوجد تنزيل جارٍ حالياً في الإشعارات" else "A download is already in progress",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        if (reciter.usesSurahStreamForPages || reciter.mp3QuranTimingReadId != null) {
            val surahIds = MushafDownloadHelper.getSurahIdsForPageRange(range)
            startSurahsPackDownload(
                context = context,
                reciter = reciter,
                surahIds = surahIds,
                packTitleAr = labelAr,
                packTitleEn = labelEn,
                isArabic = isArabic
            )
            return
        }
        val appCtx = context.applicationContext
        val pagesList = range.toList()
        if (pagesList.isEmpty()) return

        acquireWakeLock(appCtx)
        val initialTitle = if (isArabic) {
            "تنزيل تلاوة $labelAr • ${reciter.nameAr}"
        } else {
            "Downloading $labelEn • ${reciter.nameEn}"
        }
        _state.value = GlobalDownloadState(
            isDownloading = true,
            taskId = "mushaf_audio",
            title = initialTitle,
            subtitle = "0 / ${pagesList.size}",
            progress = 0f,
            currentCount = 0,
            totalCount = pagesList.size,
            completedNonce = _state.value.completedNonce
        )
        postProgressNotification(appCtx, initialTitle, "0 / ${pagesList.size}", 0, pagesList.size, isArabic)

        activeJob = downloadScope.launch {
            var okCount = 0
            try {
                pagesList.forEachIndexed { idx, pageNum ->
                    ensureActive()
                    val done = idx + 1
                    val tot = pagesList.size
                    val prog = idx.toFloat() / tot.toFloat().coerceAtLeast(1f)
                    val sub = if (isArabic) {
                        "صفحة صوتية $pageNum ($done من $tot) • يستمر في الخلفية"
                    } else {
                        "Audio Page $pageNum ($done of $tot) • Running in background"
                    }
                    _state.value = _state.value.copy(
                        title = initialTitle,
                        subtitle = sub,
                        progress = prog,
                        currentCount = done,
                        totalCount = tot
                    )
                    postProgressNotification(appCtx, initialTitle, sub, idx, tot, isArabic)

                    val ok = MushafDownloadHelper.downloadSingleAudioPage(appCtx, reciter, pageNum)
                    if (ok) okCount++
                    if (idx % 4 == 0) {
                        _state.value = _state.value.copy(completedNonce = _state.value.completedNonce + 1)
                    }
                }
                val doneTitle = if (isArabic) "اكتمل تنزيل صوتيات المصحف ✓" else "Mushaf Audio Downloaded ✓"
                val doneMsg = if (isArabic) {
                    "تم حفظ تلاوة $okCount من ${pagesList.size} صفحة بصوت ${reciter.nameAr} للعمل أوفلاين"
                } else {
                    "Saved $okCount/${pagesList.size} audio pages offline"
                }
                postCompletionNotification(appCtx, doneTitle, doneMsg, isSuccess = true)
                withContext(Dispatchers.Main) {
                    HapticHelper.vibrateCompletion(appCtx)
                    Toast.makeText(appCtx, doneMsg, Toast.LENGTH_LONG).show()
                }
            } catch (_: CancellationException) {
                val cancelTitle = if (isArabic) "تم إيقاف تنزيل الصوتيات" else "Audio Download Stopped"
                val cancelMsg = if (isArabic) "تم الاحتفاظ بـ $okCount صفحة صوتية" else "Kept $okCount audio pages"
                postCompletionNotification(appCtx, cancelTitle, cancelMsg, isSuccess = false)
            } catch (_: Throwable) {
                val errTitle = if (isArabic) "توقف تنزيل الصوتيات" else "Download Interrupted"
                val errMsg = if (isArabic) "تحقق من اتصال الإنترنت (تم حفظ $okCount صفحة)" else "Check internet (saved $okCount pages)"
                postCompletionNotification(appCtx, errTitle, errMsg, isSuccess = false)
            } finally {
                releaseWakeLock()
                _state.value = GlobalDownloadState(
                    isDownloading = false,
                    completedNonce = _state.value.completedNonce + 1
                )
            }
        }
    }

    /**
     * 3. Background Full Surahs Download (1..114 MP3 for any Reciter or Pack)
     */
    fun startSurahsPackDownload(
        context: Context,
        reciter: QuranReciter,
        surahIds: List<Int>,
        packTitleAr: String,
        packTitleEn: String,
        isArabic: Boolean
    ) {
        if (_state.value.isDownloading) {
            Toast.makeText(
                context,
                if (isArabic) "يوجد تنزيل جارٍ حالياً في الإشعارات" else "A download is already in progress",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val appCtx = context.applicationContext
        if (surahIds.isEmpty()) return

        acquireWakeLock(appCtx)
        val initialTitle = if (isArabic) "$packTitleAr • ${reciter.nameAr}" else "$packTitleEn • ${reciter.nameEn}"
        _state.value = GlobalDownloadState(
            isDownloading = true,
            taskId = "quran_surahs",
            title = initialTitle,
            subtitle = "0 / ${surahIds.size}",
            progress = 0f,
            currentCount = 0,
            totalCount = surahIds.size,
            completedNonce = _state.value.completedNonce
        )
        postProgressNotification(appCtx, initialTitle, "0 / ${surahIds.size}", 0, surahIds.size, isArabic)

        activeJob = downloadScope.launch {
            var okCount = 0
            try {
                val folderKey = reciter.id.ifBlank { "afs" }
                val outDir = File(appCtx.filesDir, "quran_surahs/$folderKey").apply { mkdirs() }
                val legacyDir = File(appCtx.filesDir, "quran_surahs/afs").apply { mkdirs() }

                surahIds.forEachIndexed { idx, surahId ->
                    ensureActive()
                    val padded = surahId.toString().padStart(3, '0')
                    val surahNameAr = MushafDatabase.SURAHS.find { it.id == surahId }?.nameAr ?: "سورة $surahId"
                    val done = idx + 1
                    val tot = surahIds.size
                    val prog = idx.toFloat() / tot.toFloat().coerceAtLeast(1f)
                    val sub = if (isArabic) {
                        "سورة $surahNameAr ($done من $tot) • يستمر في الخلفية"
                    } else {
                        "Surah $surahId ($done of $tot) • Running in background"
                    }
                    _state.value = _state.value.copy(
                        title = initialTitle,
                        subtitle = sub,
                        progress = prog,
                        currentCount = done,
                        totalCount = tot
                    )
                    postProgressNotification(appCtx, initialTitle, sub, idx, tot, isArabic)

                    val targetFile = com.example.audio.QuranSurahAudioManager.getOfflineSurahFile(appCtx, reciter.id, surahId)
                    targetFile.parentFile?.mkdirs()
                    if (reciter.id == "hussary_khatmah3_qasr") {
                        com.example.audio.ArchiveOrgSurahResolver.ensureCacheMigrated(appCtx)
                    }

                    if (com.example.audio.QuranSurahAudioManager.isValidCachedAudioFile(targetFile, 12_000L)) {
                        okCount++
                    } else {
                        val urls = com.example.audio.ArchiveOrgSurahResolver.resolveSurahUrlCandidates(
                            appCtx,
                            reciter,
                            surahId
                        )
                        if (downloadUrlToFileBlocking(urls, targetFile)) {
                            okCount++
                            if (reciter.id == "afasy" || reciter.id == "alafasy") {
                                try {
                                    val copyFile = File(legacyDir, "$padded.mp3")
                                    if (!copyFile.exists()) targetFile.copyTo(copyFile, overwrite = true)
                                } catch (_: Throwable) {}
                            }
                        }
                    }
                    _state.value = _state.value.copy(
                        progress = done.toFloat() / tot.toFloat().coerceAtLeast(1f),
                        completedNonce = _state.value.completedNonce + 1
                    )
                }
                val doneTitle = if (isArabic) "اكتمل تنزيل سور القرآن الكريم ✓" else "Quran Surahs Downloaded ✓"
                val doneMsg = if (isArabic) {
                    "تم حفظ $okCount من ${surahIds.size} سورة بصوت ${reciter.nameAr} للعمل بدون إنترنت"
                } else {
                    "Saved $okCount/${surahIds.size} surahs offline"
                }
                postCompletionNotification(appCtx, doneTitle, doneMsg, isSuccess = true)
                withContext(Dispatchers.Main) {
                    HapticHelper.vibrateCompletion(appCtx)
                    Toast.makeText(appCtx, doneMsg, Toast.LENGTH_LONG).show()
                }
            } catch (_: CancellationException) {
                postCompletionNotification(
                    appCtx,
                    if (isArabic) "تم إيقاف تنزيل السور" else "Surah Download Stopped",
                    if (isArabic) "تم حفظ $okCount سورة" else "Saved $okCount surahs",
                    isSuccess = false
                )
            } catch (_: Throwable) {
                postCompletionNotification(
                    appCtx,
                    if (isArabic) "تعذّر إكمال تنزيل السور" else "Download Interrupted",
                    if (isArabic) "تم حفظ $okCount سورة" else "Saved $okCount surahs",
                    isSuccess = false
                )
            } finally {
                releaseWakeLock()
                _state.value = GlobalDownloadState(
                    isDownloading = false,
                    completedNonce = _state.value.completedNonce + 1
                )
            }
        }
    }

    /**
     * 4. Background Real Human Voice Azkar Pack Download
     */
    fun startAzkarRealVoicePackDownload(context: Context, isArabic: Boolean) {
        if (_state.value.isDownloading) {
            Toast.makeText(
                context,
                if (isArabic) "يوجد تنزيل جارٍ حالياً في الإشعارات" else "A download is already in progress",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val appCtx = context.applicationContext
        acquireWakeLock(appCtx)
        val initialTitle = if (isArabic) "تنزيل حزمة الأذكار بالصوت الحقيقي" else "Downloading Real Voice Azkar Pack"
        _state.value = GlobalDownloadState(
            isDownloading = true,
            taskId = "azkar_real",
            title = initialTitle,
            subtitle = if (isArabic) "جارٍ التحضير..." else "Preparing...",
            progress = 0f,
            currentCount = 0,
            totalCount = 100,
            completedNonce = _state.value.completedNonce
        )
        postProgressNotification(appCtx, initialTitle, "...", 0, 100, isArabic)

        activeJob = downloadScope.launch {
            try {
                val count = RealAzkarAudioManager.prefetchOfflineAzkarPack(appCtx) { done, total, label ->
                    val safeTot = total.coerceAtLeast(1)
                    val prog = done.toFloat() / safeTot.toFloat()
                    _state.value = _state.value.copy(
                        title = initialTitle,
                        subtitle = label,
                        progress = prog,
                        currentCount = done,
                        totalCount = safeTot
                    )
                    postProgressNotification(appCtx, initialTitle, label, done, safeTot, isArabic)
                }
                val doneTitle = if (isArabic) "اكتمل تنزيل صوتيات الأذكار ✓" else "Azkar Audio Pack Downloaded ✓"
                val doneMsg = if (isArabic) "تم حفظ $count تسجيل أذكار حقيقي للعمل بدون إنترنت" else "Saved $count real Azkar recordings offline"
                postCompletionNotification(appCtx, doneTitle, doneMsg, isSuccess = true)
                withContext(Dispatchers.Main) {
                    HapticHelper.vibrateCompletion(appCtx)
                    Toast.makeText(appCtx, doneMsg, Toast.LENGTH_LONG).show()
                }
            } catch (_: CancellationException) {
                postCompletionNotification(
                    appCtx,
                    if (isArabic) "تم إيقاف تنزيل الأذكار" else "Azkar Download Stopped",
                    "",
                    isSuccess = false
                )
            } catch (_: Throwable) {
                postCompletionNotification(
                    appCtx,
                    if (isArabic) "توقف تنزيل الأذكار" else "Download Interrupted",
                    if (isArabic) "تحقق من اتصال الإنترنت" else "Check internet connection",
                    isSuccess = false
                )
            } finally {
                releaseWakeLock()
                _state.value = GlobalDownloadState(
                    isDownloading = false,
                    completedNonce = _state.value.completedNonce + 1
                )
            }
        }
    }

    private fun downloadUrlToFileBlocking(urls: List<String>, target: File): Boolean {
        for (urlStr in urls) {
            var currentUrl = urlStr
            var redirects = 0
            while (redirects < 6) {
                var conn: HttpURLConnection? = null
                try {
                    conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 15_000
                        readTimeout = 35_000
                        instanceFollowRedirects = false
                        setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)")
                    }
                    conn.connect()
                    val code = conn.responseCode
                    if (code in 300..399) {
                        val loc = conn.getHeaderField("Location")
                        conn.disconnect()
                        conn = null
                        if (loc.isNullOrBlank()) break
                        val nextRaw = if (loc.startsWith("http")) loc else URL(URL(currentUrl), loc).toString()
                        currentUrl = if (nextRaw.startsWith("http://", ignoreCase = true)) "https://" + nextRaw.substring(7) else nextRaw
                        redirects++
                        continue
                    }
                    if (code in 200..299) {
                        val contentType = conn.contentType ?: ""
                        if (contentType.contains("text/html", ignoreCase = true)) {
                            break
                        }
                        val expectedLen = conn.contentLengthLong.takeIf { it > 0L }
                            ?: conn.getHeaderField("Content-Length")?.toLongOrNull()
                            ?: -1L
                        val tmp = File(target.parentFile, "${target.name}.tmp")
                        conn.inputStream.use { input ->
                            FileOutputStream(tmp).use { output ->
                                val buf = ByteArray(16 * 1024)
                                var read: Int
                                while (input.read(buf).also { read = it } != -1) {
                                    output.write(buf, 0, read)
                                }
                            }
                        }
                        val matchesContentLength = expectedLen <= 0L || tmp.length() >= (expectedLen * 0.98).toLong()
                        if (matchesContentLength && com.example.audio.QuranSurahAudioManager.isValidCachedAudioFile(tmp, 10_000L)) {
                            if (target.exists()) target.delete()
                            tmp.renameTo(target)
                            return true
                        } else {
                            tmp.delete()
                        }
                    }
                    break
                } catch (_: Throwable) {
                    break
                } finally {
                    try { conn?.disconnect() } catch (_: Throwable) {}
                }
            }
        }
        return false
    }

    class DownloadCancelReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == ACTION_CANCEL_DOWNLOAD) {
                cancelActiveDownload(context)
            }
        }
    }
}
