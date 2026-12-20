package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.widget.Toast
import com.example.data.BookmarkRepository
import com.example.model.QuranReciter
import com.example.model.QuranRecitersDatabase
import com.example.service.AudioService
import com.example.ui.screens.MushafDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

enum class QuranAudioRepeatMode(val titleAr: String, val titleEn: String) {
    OFF("استمرار ⏭️", "Continuous ⏭️"),
    REPEAT_AYAH("تكرار الآية 🔂", "Repeat Ayah 🔂"),
    REPEAT_SURAH("تكرار السورة 🔁", "Repeat Surah 🔁");

    val labelAr: String get() = titleAr
}

data class FullQuranDownloadProgress(
    val isDownloading: Boolean = false,
    val completedSurahs: Int = 0,
    val totalSurahs: Int = 114,
    val currentSurahName: String = "",
    val progressFraction: Float = 0f
)

object QuranSurahAudioManager {

    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var progressTickerJob: Job? = null
    private var fullQuranDownloadJob: Job? = null
    private var lastContext: Context? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _currentSurahId = MutableStateFlow(1)
    val currentSurahId: StateFlow<Int> = _currentSurahId.asStateFlow()

    private val _currentSurahName = MutableStateFlow("الفاتحة")
    val currentSurahName: StateFlow<String> = _currentSurahName.asStateFlow()

    private val _currentReciterId = MutableStateFlow("afasy")
    val currentReciterId: StateFlow<String> = _currentReciterId.asStateFlow()

    private val _currentReciterName = MutableStateFlow("مشاري بن راشد العفاسي")
    val currentReciterName: StateFlow<String> = _currentReciterName.asStateFlow()

    // 1-based Ayah Number for synchronized Ayah recitation
    private val _currentAyahNumber = MutableStateFlow(1)
    val currentAyahNumber: StateFlow<Int> = _currentAyahNumber.asStateFlow()

    private val _totalAyahsInCurrentSurah = MutableStateFlow(7)
    val totalAyahsInCurrentSurah: StateFlow<Int> = _totalAyahsInCurrentSurah.asStateFlow()

    private val _isAyahMode = MutableStateFlow(true)
    val isAyahMode: StateFlow<Boolean> = _isAyahMode.asStateFlow()

    private val _repeatMode = MutableStateFlow(QuranAudioRepeatMode.OFF)
    val repeatMode: StateFlow<QuranAudioRepeatMode> = _repeatMode.asStateFlow()

    private val _isRepeatEnabled = MutableStateFlow(false)
    val isRepeatEnabled: StateFlow<Boolean> = _isRepeatEnabled.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0)
    val currentPositionMs: StateFlow<Int> = _currentPositionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0)
    val durationMs: StateFlow<Int> = _durationMs.asStateFlow()

    private val _activeVerseIndex = MutableStateFlow(0)
    val activeVerseIndex: StateFlow<Int> = _activeVerseIndex.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    // Per-ayah repeat count: 1 (no extra repeat), 3, 5, 7, or -1 (infinite)
    private val _ayahRepeatCount = MutableStateFlow(1)
    val ayahRepeatCount: StateFlow<Int> = _ayahRepeatCount.asStateFlow()

    private val _currentAyahRepeatIteration = MutableStateFlow(1)
    val currentAyahRepeatIteration: StateFlow<Int> = _currentAyahRepeatIteration.asStateFlow()

    private val _sleepTimerRemainingSeconds = MutableStateFlow(0)
    val sleepTimerRemainingSeconds: StateFlow<Int> = _sleepTimerRemainingSeconds.asStateFlow()

    // Map of downloaded surahs for reciter: "${reciterId}_${surahId}" -> Progress (0f..1f)
    private val _downloadStatus = MutableStateFlow<Map<String, Float>>(emptyMap())
    val downloadStatus: StateFlow<Map<String, Float>> = _downloadStatus.asStateFlow()

    // Full Quran Download State
    private val _fullQuranDownloadProgress = MutableStateFlow(FullQuranDownloadProgress())
    val fullQuranDownloadProgress: StateFlow<FullQuranDownloadProgress> = _fullQuranDownloadProgress.asStateFlow()

    private var onAyahAdvanceCallback: ((Int) -> Unit)? = null
    private var onAdvanceToNextSurahCallback: (() -> Unit)? = null
    private var sleepTimerJob: Job? = null

    fun getOfflineSurahFile(context: Context, reciterId: String, surahId: Int): File {
        val dir = File(context.filesDir, "quran_surahs/$reciterId").apply { mkdirs() }
        val formatted = String.format(Locale.US, "%03d", surahId)
        return File(dir, "$formatted.mp3")
    }

    fun getOfflineAyahFile(context: Context, reciterKey: String, surahId: Int, ayahNum: Int): File {
        val folder = QuranRecitersDatabase.getEveryAyahFolder(reciterKey)
        val dir = File(context.filesDir, "quran_offline_ayahs/$folder").apply { mkdirs() }
        val sStr = String.format(Locale.US, "%03d", surahId)
        val aStr = String.format(Locale.US, "%03d", ayahNum)
        return File(dir, "$sStr$aStr.mp3")
    }

    fun isValidCachedAudioFile(file: File, minBytes: Long = 2048L): Boolean {
        if (!file.exists() || !file.isFile || file.length() <= minBytes) return false
        return try {
            val buf = ByteArray(1024)
            val read = FileInputStream(file).use { it.read(buf) }
            if (read < 16) {
                file.delete()
                return false
            }
            val headText = String(buf, 0, read.coerceAtMost(256), Charsets.UTF_8).trimStart().lowercase(Locale.US)
            if (headText.startsWith("<") || headText.contains("<!doc") || headText.contains("<html") || headText.contains("<?xml")) {
                file.delete()
                return false
            }
            if (buf[0] == 'R'.code.toByte() && buf[1] == 'I'.code.toByte() && buf[2] == 'F'.code.toByte() && buf[3] == 'F'.code.toByte()) return true
            if (buf[0] == 'O'.code.toByte() && buf[1] == 'g'.code.toByte() && buf[2] == 'g'.code.toByte() && buf[3] == 'S'.code.toByte()) return true
            if (buf[0] == 'f'.code.toByte() && buf[1] == 'L'.code.toByte() && buf[2] == 'a'.code.toByte() && buf[3] == 'C'.code.toByte()) return true

            val id3PayloadStart = if (buf[0] == 'I'.code.toByte() && buf[1] == 'D'.code.toByte() && buf[2] == '3'.code.toByte()) {
                val tagSize = ((buf[6].toInt() and 0x7F) shl 21) or
                    ((buf[7].toInt() and 0x7F) shl 14) or
                    ((buf[8].toInt() and 0x7F) shl 7) or
                    (buf[9].toInt() and 0x7F)
                (10L + tagSize.toLong()).coerceAtLeast(10L)
            } else {
                0L
            }

            if (file.length() < id3PayloadStart + minBytes.coerceAtLeast(2048L)) {
                file.delete()
                return false
            }

            // Scan from ID3 end offset to confirm actual MPEG audio sync frames exist in the file
            val frameBuf = ByteArray(4096)
            val frameRead = java.io.RandomAccessFile(file, "r").use { raf ->
                raf.seek(id3PayloadStart.coerceIn(0L, (file.length() - 1L).coerceAtLeast(0L)))
                raf.read(frameBuf)
            }
            for (i in 0 until (frameRead - 1)) {
                val b0 = frameBuf[i].toInt() and 0xFF
                val b1 = frameBuf[i + 1].toInt() and 0xFF
                if (b0 == 0xFF && (b1 and 0xE0) == 0xE0 && (b1 and 0x06) != 0) {
                    return true
                }
            }
            file.delete()
            false
        } catch (_: Exception) {
            false
        }
    }

    fun setMediaDataSourceCompat(context: Context, mp: MediaPlayer, source: String) {
        if (source.startsWith("http://", ignoreCase = true) || source.startsWith("https://", ignoreCase = true)) {
            val safeUrl = enforceHttps(source)
            val headers = mapOf(
                "User-Agent" to "Mozilla/5.0 (Android; Mobile)",
                "Accept" to "*/*"
            )
            mp.setDataSource(context.applicationContext, Uri.parse(safeUrl), headers)
        } else {
            val f = File(source)
            if (f.exists() && f.isFile && f.length() > 0L) {
                FileInputStream(f).use { fis ->
                    mp.setDataSource(fis.fd)
                }
            } else {
                mp.setDataSource(source)
            }
        }
    }

    private fun enforceHttps(url: String): String {
        return if (url.startsWith("http://", ignoreCase = true)) {
            "https://" + url.substring(7)
        } else {
            url
        }
    }

    fun isSurahDownloaded(context: Context, reciterId: String, surahId: Int): Boolean {
        if (reciterId == "hussary_khatmah3_qasr") {
            ArchiveOrgSurahResolver.ensureCacheMigrated(context)
        }
        val file = getOfflineSurahFile(context, reciterId, surahId)
        if (isValidCachedAudioFile(file, 20480L)) return true
        val folder = QuranRecitersDatabase.getEveryAyahFolder(reciterId)
        val a1 = getOfflineAyahFile(context, folder, surahId, 1)
        val a2 = getOfflineAyahFile(context, folder, surahId, 2)
        return isValidCachedAudioFile(a1, 2048L) && isValidCachedAudioFile(a2, 2048L)
    }

    fun getDownloadedSurahsCount(context: Context, reciterId: String): Int {
        var count = 0
        for (s in 1..114) {
            if (isSurahDownloaded(context, reciterId, s)) count++
        }
        return count
    }

    fun isFullQuranDownloaded(context: Context, reciterId: String): Boolean {
        return getDownloadedSurahsCount(context, reciterId) >= 114
    }

    fun cycleRepeatMode(): QuranAudioRepeatMode {
        val next = when (_repeatMode.value) {
            QuranAudioRepeatMode.OFF -> QuranAudioRepeatMode.REPEAT_AYAH
            QuranAudioRepeatMode.REPEAT_AYAH -> QuranAudioRepeatMode.REPEAT_SURAH
            QuranAudioRepeatMode.REPEAT_SURAH -> QuranAudioRepeatMode.OFF
        }
        _repeatMode.value = next
        _isRepeatEnabled.value = (next != QuranAudioRepeatMode.OFF)
        return next
    }

    fun getDisplayTitle(): String {
        return if (_isAyahMode.value) {
            "سورة ${_currentSurahName.value} • آية ﴿${_currentAyahNumber.value}﴾"
        } else {
            "تلاوة سورة ${_currentSurahName.value}"
        }
    }

    fun getProgressPercent(): Int {
        return if (_isAyahMode.value) {
            val total = _totalAyahsInCurrentSurah.value.coerceAtLeast(1)
            val curr = _currentAyahNumber.value.coerceAtLeast(1)
            ((curr * 100) / total).coerceIn(5, 100)
        } else {
            val dur = _durationMs.value.coerceAtLeast(1)
            val pos = _currentPositionMs.value.coerceAtLeast(0)
            ((pos.toLong() * 100L) / dur.toLong()).toInt().coerceIn(0, 100)
        }
    }

    fun toggleRepeat() {
        cycleRepeatMode()
    }

    fun setPlaybackSpeed(speed: Float, context: Context? = null) {
        val coerced = speed.coerceIn(0.75f, 1.5f)
        _playbackSpeed.value = coerced
        val ctx = context?.applicationContext ?: lastContext
        if (ctx != null) {
            try {
                com.example.util.DirectBootStorage.getSharedPreferences(ctx, "quran_audio_prefs")
                    .edit()
                    .putFloat("surah_playback_speed", coerced)
                    .apply()
            } catch (_: Throwable) {}
        }
        applyPlaybackSpeedToPlayer(mediaPlayer, coerced)
    }

    fun cyclePlaybackSpeed(context: Context? = null): Float {
        val presets = listOf(0.75f, 1.0f, 1.25f, 1.5f)
        val currentIdx = presets.indexOfFirst { kotlin.math.abs(it - _playbackSpeed.value) < 0.05f }
        val next = presets[(currentIdx + 1) % presets.size]
        setPlaybackSpeed(next, context)
        return next
    }

    fun setAyahRepeatCount(count: Int) {
        val normalized = if (count <= 0) -1 else count.coerceIn(1, 20)
        _ayahRepeatCount.value = normalized
        _currentAyahRepeatIteration.value = 1
        _isRepeatEnabled.value = (_repeatMode.value != QuranAudioRepeatMode.OFF || normalized != 1)
    }

    fun cycleAyahRepeatCount(): Int {
        val presets = listOf(1, 3, 5, 7, -1)
        val currentIdx = presets.indexOf(_ayahRepeatCount.value)
        val next = presets[(currentIdx + 1) % presets.size]
        setAyahRepeatCount(next)
        return next
    }

    private fun applyPlaybackSpeedToPlayer(player: MediaPlayer?, speed: Float) {
        if (player == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return
        try {
            if (player.isPlaying) {
                player.playbackParams = player.playbackParams.setSpeed(speed.coerceIn(0.75f, 1.5f))
            }
        } catch (_: Throwable) {}
    }

    fun setSleepTimer(minutes: Int, context: Context) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _sleepTimerRemainingSeconds.value = 0
            return
        }
        _sleepTimerRemainingSeconds.value = minutes * 60
        sleepTimerJob = scope.launch {
            while (_sleepTimerRemainingSeconds.value > 0) {
                delay(1000)
                _sleepTimerRemainingSeconds.value = _sleepTimerRemainingSeconds.value - 1
            }
            stop(context)
        }
    }

    fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        _sleepTimerRemainingSeconds.value = 0
    }

    fun restoreLastAudioState(context: Context) {
        try {
            val prefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "quran_audio_prefs")
            val savedSpeed = prefs.getFloat("surah_playback_speed", 1.0f).coerceIn(0.75f, 1.5f)
            _playbackSpeed.value = savedSpeed
            val savedReciterId = prefs.getString("last_reciter_id", null)
            val savedSurahId = prefs.getInt("last_surah_id", 1).coerceIn(1, 114)
            val savedAyah = prefs.getInt("last_ayah_number", 1).coerceAtLeast(1)
            if (!savedReciterId.isNullOrBlank()) {
                val reciter = QuranRecitersDatabase.getReciter(savedReciterId)
                _currentReciterId.value = reciter.id
                _currentReciterName.value = reciter.nameAr
            }
            if (!_isPlaying.value && !_isLoading.value) {
                val surahMeta = MushafDatabase.SURAHS.find { it.id == savedSurahId }
                if (surahMeta != null) {
                    _currentSurahId.value = surahMeta.id
                    _currentSurahName.value = surahMeta.nameAr
                    _currentAyahNumber.value = savedAyah
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun saveLastAudioState(context: Context, surahId: Int, reciterId: String, ayahNumber: Int = 1) {
        try {
            com.example.util.DirectBootStorage.getSharedPreferences(context, "quran_audio_prefs").edit()
                .putInt("last_surah_id", surahId)
                .putString("last_reciter_id", reciterId)
                .putInt("last_ayah_number", ayahNumber)
                .putLong("last_played_timestamp", System.currentTimeMillis())
                .apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun selectReciter(context: Context, reciter: QuranReciter) {
        _currentReciterId.value = reciter.id
        _currentReciterName.value = reciter.nameAr
        saveLastAudioState(context, _currentSurahId.value, reciter.id, _currentAyahNumber.value)
    }

    /**
     * Resolves redirects (such as mp3quran 301 redirects) and downloads to destinationFile.
     */
    suspend fun resolveAndDownloadOrStream(
        urlStr: String,
        destinationFile: File,
        minBytes: Long = 4096L
    ): String = withContext(Dispatchers.IO) {
        if (isValidCachedAudioFile(destinationFile, minBytes)) {
            return@withContext destinationFile.absolutePath
        }

        var currentUrl = enforceHttps(urlStr)
        try {
            var redirects = 0
            while (redirects < 6) {
                val u = URL(currentUrl)
                val conn = u.openConnection() as HttpURLConnection
                conn.instanceFollowRedirects = false
                conn.connectTimeout = 8000
                conn.readTimeout = 20000
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)")
                conn.connect()
                val code = conn.responseCode
                if (code in 300..399) {
                    val loc = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (loc.isNullOrBlank()) break
                    val nextRaw = if (loc.startsWith("http")) loc else URL(URL(currentUrl), loc).toString()
                    currentUrl = enforceHttps(nextRaw)
                    redirects++
                } else if (code in 200..299) {
                    val contentType = conn.contentType ?: ""
                    if (contentType.contains("text/html", ignoreCase = true)) {
                        conn.disconnect()
                        break
                    }
                    destinationFile.parentFile?.mkdirs()
                    val tempFile = File(destinationFile.parentFile, "temp_${System.currentTimeMillis()}_${destinationFile.name}")
                    try {
                        conn.inputStream.use { input ->
                            FileOutputStream(tempFile).use { output ->
                                input.copyTo(output)
                            }
                        }
                        if (isValidCachedAudioFile(tempFile, minBytes)) {
                            if (destinationFile.exists()) destinationFile.delete()
                            tempFile.renameTo(destinationFile)
                            conn.disconnect()
                            return@withContext destinationFile.absolutePath
                        } else {
                            tempFile.delete()
                        }
                    } catch (e: Exception) {
                        tempFile.delete()
                    }
                    conn.disconnect()
                    return@withContext currentUrl
                } else {
                    conn.disconnect()
                    break
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return@withContext destinationFile.takeIf { isValidCachedAudioFile(it, minBytes) }?.absolutePath ?: currentUrl
    }

    /**
     * Resolves redirects quickly without blocking on full file download so MediaPlayer can stream immediately,
     * and caches the file in the background.
     */
    suspend fun resolveFastStreamOrCached(
        urlStr: String,
        destinationFile: File,
        minBytes: Long = 20480L,
        cacheInBackground: Boolean = true
    ): String = withContext(Dispatchers.IO) {
        if (isValidCachedAudioFile(destinationFile, minBytes)) {
            return@withContext destinationFile.absolutePath
        }

        var currentUrl = enforceHttps(urlStr)
        try {
            var redirects = 0
            while (redirects < 6) {
                val u = URL(currentUrl)
                val conn = u.openConnection() as HttpURLConnection
                conn.instanceFollowRedirects = false
                conn.requestMethod = "GET"
                conn.connectTimeout = 6000
                conn.readTimeout = 8000
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)")
                conn.connect()
                val code = conn.responseCode
                if (code in 300..399) {
                    val loc = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (loc.isNullOrBlank()) break
                    val nextRaw = if (loc.startsWith("http")) loc else URL(URL(currentUrl), loc).toString()
                    currentUrl = enforceHttps(nextRaw)
                    redirects++
                } else {
                    conn.disconnect()
                    break
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (cacheInBackground) {
            // Launch background cache download so future plays work offline
            scope.launch(Dispatchers.IO) {
                try {
                    if (!isValidCachedAudioFile(destinationFile, minBytes)) {
                        resolveAndDownloadOrStream(currentUrl, destinationFile, minBytes)
                    }
                } catch (_: Exception) {}
            }
        }

        return@withContext currentUrl
    }

    /**
     * Resolves an ordered list of distinct playable sources (local file or direct HTTPS URLs),
     * ensuring failed nodes are skipped rather than retried under their pre-redirect URL,
     * caching tracks <= 8 MB immediately, and optionally caching in the background.
     */
    suspend fun resolveOrderedPlayableSources(
        candidates: List<String>,
        destinationFile: File,
        minBytes: Long = 20480L,
        cacheInBackground: Boolean = true,
        syncDownloadMaxBytes: Long = 300_000L
    ): List<String> = withContext(Dispatchers.IO) {
        if (isValidCachedAudioFile(destinationFile, minBytes)) {
            return@withContext listOf(destinationFile.absolutePath)
        }

        val cleanCandidates = candidates.map { enforceHttps(it.trim()) }.filter { it.isNotBlank() }.distinct()
        for ((index, candidate) in cleanCandidates.withIndex()) {
            var currentUrl = candidate
            var isValidAudio = false
            var directLen = -1L
            try {
                var redirects = 0
                var method = "HEAD"
                while (redirects < 6) {
                    val u = URL(currentUrl)
                    val conn = (u.openConnection() as HttpURLConnection).apply {
                        instanceFollowRedirects = false
                        requestMethod = method
                        connectTimeout = 4000
                        readTimeout = 5000
                        setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)")
                        if (method == "GET") {
                            setRequestProperty("Range", "bytes=0-0")
                        }
                    }
                    conn.connect()
                    val code = conn.responseCode
                    val contentType = conn.contentType ?: ""
                    if (code in 300..399) {
                        val loc = conn.getHeaderField("Location")
                        conn.disconnect()
                        if (loc.isNullOrBlank()) break
                        val nextRaw = if (loc.startsWith("http")) loc else URL(URL(currentUrl), loc).toString()
                        currentUrl = enforceHttps(nextRaw)
                        redirects++
                    } else if ((code == 403 || code == 405 || code == 501) && method == "HEAD") {
                        conn.disconnect()
                        method = "GET"
                    } else if (code in 200..299 && !contentType.contains("text/html", ignoreCase = true)) {
                        val rangeLen = conn.getHeaderField("Content-Range")
                            ?.substringAfterLast('/')
                            ?.trim()
                            ?.toLongOrNull()
                        directLen = rangeLen
                            ?: conn.contentLengthLong.takeIf { it > 0L }
                            ?: conn.getHeaderField("Content-Length")?.toLongOrNull()
                            ?: -1L
                        conn.disconnect()
                        isValidAudio = true
                        break
                    } else {
                        conn.disconnect()
                        break
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            if (isValidAudio) {
                // Only synchronously download very small files (<= 300 KB); stream everything else immediately!
                if (directLen in (minBytes + 1)..syncDownloadMaxBytes) {
                    val resolvedPath = resolveAndDownloadOrStream(currentUrl, destinationFile, minBytes)
                    if (!resolvedPath.startsWith("http", ignoreCase = true)) {
                        return@withContext listOf(resolvedPath)
                    }
                }
                if (cacheInBackground && (directLen <= 0L || directLen <= 25_000_000L)) {
                    scope.launch(Dispatchers.IO) {
                        try {
                            if (!isValidCachedAudioFile(destinationFile, minBytes)) {
                                resolveAndDownloadOrStream(currentUrl, destinationFile, minBytes)
                            }
                        } catch (_: Exception) {}
                    }
                }
                val remaining = cleanCandidates.drop(index + 1)
                    .filter { it != currentUrl && it != candidate }
                return@withContext (listOf(currentUrl) + remaining).distinct()
            }
        }

        return@withContext emptyList()
    }

    suspend fun resolveWorkingStreamOrCached(
        candidates: List<String>,
        destinationFile: File,
        minBytes: Long = 20480L,
        cacheInBackground: Boolean = true
    ): String? = resolveOrderedPlayableSources(
        candidates = candidates,
        destinationFile = destinationFile,
        minBytes = minBytes,
        cacheInBackground = cacheInBackground
    ).firstOrNull()

    /**
     * Synchronous local-file fallback that ONLY downloads if the server reports a compact track
     * (<= maxSyncBytes), preventing UI/player stalls on huge files (e.g. Al-Baqarah 244 MB).
     */
    suspend fun resolveDownloadIfCompact(
        candidates: List<String>,
        destinationFile: File,
        minBytes: Long = 20480L,
        maxSyncBytes: Long = 20_000_000L
    ): String? = withContext(Dispatchers.IO) {
        if (isValidCachedAudioFile(destinationFile, minBytes)) {
            return@withContext destinationFile.absolutePath
        }
        val clean = candidates.map { enforceHttps(it.trim()) }.filter { it.startsWith("http") }.distinct()
        for (url in clean) {
            var currentUrl = url
            var conn: HttpURLConnection? = null
            try {
                var redirects = 0
                while (redirects < 6) {
                    val c = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                        instanceFollowRedirects = false
                        requestMethod = "GET"
                        connectTimeout = 7000
                        readTimeout = 15000
                        setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)")
                    }
                    c.connect()
                    val code = c.responseCode
                    val contentType = c.contentType ?: ""
                    if (code in 300..399) {
                        val loc = c.getHeaderField("Location")
                        c.disconnect()
                        if (loc.isNullOrBlank()) break
                        val nextRaw = if (loc.startsWith("http")) loc else URL(URL(currentUrl), loc).toString()
                        currentUrl = enforceHttps(nextRaw)
                        redirects++
                    } else if (code in 200..299 && !contentType.contains("text/html", ignoreCase = true)) {
                        val len = c.contentLengthLong.takeIf { it > 0L }
                            ?: c.getHeaderField("Content-Length")?.toLongOrNull()
                            ?: -1L
                        if (len in (minBytes + 1)..maxSyncBytes) {
                            conn = c
                        } else {
                            c.disconnect()
                        }
                        break
                    } else {
                        c.disconnect()
                        break
                    }
                }
                if (conn != null) {
                    destinationFile.parentFile?.mkdirs()
                    val tempFile = File(destinationFile.parentFile, "temp_${System.currentTimeMillis()}_${destinationFile.name}")
                    try {
                        conn.inputStream.use { input ->
                            FileOutputStream(tempFile).use { output ->
                                input.copyTo(output)
                            }
                        }
                        if (isValidCachedAudioFile(tempFile, minBytes)) {
                            if (destinationFile.exists()) destinationFile.delete()
                            tempFile.renameTo(destinationFile)
                            return@withContext destinationFile.absolutePath
                        } else {
                            tempFile.delete()
                        }
                    } catch (_: Exception) {
                        tempFile.delete()
                    }
                }
            } catch (_: Exception) {
            } finally {
                try { conn?.disconnect() } catch (_: Throwable) {}
            }
        }
        null
    }

    private var timedPreparedKey: String? = null
    private var timedActiveSurahTimings: List<AyahTimingWindow> = emptyList()

    /**
     * Play Ayah recitation with synchronized highlighting, auto-scroll, and auto-advance.
     */
    fun playAyah(
        context: Context,
        surahId: Int,
        surahName: String,
        ayahNumber: Int,
        totalAyahs: Int,
        reciterId: String,
        reciterName: String,
        onAyahAdvance: ((Int) -> Unit)? = null,
        resetRepeatIteration: Boolean = true
    ) {
        lastContext = context.applicationContext
        onAyahAdvanceCallback = onAyahAdvance
        if (resetRepeatIteration) {
            _currentAyahRepeatIteration.value = 1
        }
        _isAyahMode.value = true
        _currentSurahId.value = surahId
        _currentSurahName.value = surahName
        _currentAyahNumber.value = ayahNumber
        _totalAyahsInCurrentSurah.value = totalAyahs
        _activeVerseIndex.value = ayahNumber - 1
        _currentReciterId.value = reciterId
        _currentReciterName.value = reciterName

        saveLastAudioState(context, surahId, reciterId, ayahNumber)

        try {
            AudioSynthService.stopSound()
            com.example.audio.QuranMushafAudioManager.stopPlayback()
            RealAzkarAudioManager.stopPlaybackOnly()
            QuranRadioPlayerManager.stop()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Save last read position down to this exact Ayah
        try {
            BookmarkRepository.getInstance(context).saveLastReadPosition(
                surahId = surahId,
                surahName = surahName,
                ayahNumber = ayahNumber
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val reciter = QuranRecitersDatabase.getReciter(reciterId)
        ArchiveOrgSurahResolver.ensureCacheMigrated(context)
        val timingReadId = reciter.mp3QuranTimingReadId
        if (timingReadId != null || reciter.usesSurahStreamForPages) {
            playTimedMujawwadAyah(
                context = context,
                reciter = reciter,
                readId = timingReadId,
                surahId = surahId,
                surahName = surahName,
                ayahNumber = ayahNumber,
                totalAyahs = totalAyahs,
                reciterName = reciterName
            )
            return
        }

        _isLoading.value = true
        stopInternal()

        scope.launch {
            try {
                acquireWakeLock(context)

                val folder = QuranRecitersDatabase.getEveryAyahFolder(reciterId)
                val sStr = String.format(Locale.US, "%03d", surahId)
                val aStr = String.format(Locale.US, "%03d", ayahNumber)
                val onlineUrl = "https://everyayah.com/data/$folder/$sStr$aStr.mp3"
                val fallbackUrl = "https://everyayah.com/data/Alafasy_128kbps/$sStr$aStr.mp3"
                val offlineFile = getOfflineAyahFile(context, folder, surahId, ayahNumber)

                var dataSource = resolveAndDownloadOrStream(onlineUrl, offlineFile, minBytes = 1536L)
                val fileValid = File(dataSource).exists() && File(dataSource).length() > 1536L
                if (!fileValid && !dataSource.startsWith("http")) {
                    dataSource = resolveAndDownloadOrStream(
                        urlStr = fallbackUrl,
                        destinationFile = getOfflineAyahFile(context, "Alafasy_128kbps", surahId, ayahNumber),
                        minBytes = 1536L
                    )
                }

                // Pre-fetch next 2 ayahs in background for seamless zero-gap transitions
                if (ayahNumber < totalAyahs) {
                    scope.launch(Dispatchers.IO) {
                        for (nextOffset in 1..2) {
                            val nextAyahNum = ayahNumber + nextOffset
                            if (nextAyahNum <= totalAyahs) {
                                val nextAStr = String.format(Locale.US, "%03d", nextAyahNum)
                                val nextFile = getOfflineAyahFile(context, folder, surahId, nextAyahNum)
                                if (!nextFile.exists() || nextFile.length() <= 1536L) {
                                    resolveAndDownloadOrStream(
                                        "https://everyayah.com/data/$folder/$sStr$nextAStr.mp3",
                                        nextFile,
                                        minBytes = 1536L
                                    )
                                }
                            }
                        }
                    }
                }

                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    setMediaDataSourceCompat(context, this, dataSource)
                    setOnPreparedListener { mp ->
                        _isLoading.value = false
                        _isPlaying.value = true
                        _durationMs.value = mp.duration
                        try {
                            mp.start()
                            applyPlaybackSpeedToPlayer(mp, _playbackSpeed.value)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                        startProgressTicker()

                        val offlineBadge = if (offlineFile.exists() && offlineFile.length() > 2048L) " 💾" else ""
                        AudioService.startCustomPlayback(
                            context = context,
                            title = "سورة $surahName • آية ﴿$ayahNumber﴾$offlineBadge",
                            subtitle = "القارئ: $reciterName • تلاوة متبوعة"
                        )
                    }

                    setOnCompletionListener {
                        handleAyahCompletion(context, surahId, surahName, ayahNumber, totalAyahs, reciterId, reciterName)
                    }

                    setOnErrorListener { _, what, extra ->
                        android.util.Log.e("QuranAudio", "Ayah MediaPlayer error: $what, $extra")
                        _isLoading.value = false
                        _isPlaying.value = false
                        stopInternal()
                        true
                    }
                }
                mediaPlayer = player
                player.prepareAsync()

            } catch (e: Exception) {
                e.printStackTrace()
                _isLoading.value = false
                _isPlaying.value = false
            }
        }
    }

    private fun seekAndStart(
        mp: MediaPlayer,
        targetMs: Int,
        alwaysSeek: Boolean = false,
        onStarted: () -> Unit
    ) {
        if (targetMs <= 0 && !alwaysSeek) {
            try {
                if (!mp.isPlaying) mp.start()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            onStarted()
            return
        }
        try {
            if (mp.isPlaying) {
                mp.pause()
            }
        } catch (_: Exception) {}
        mp.setOnSeekCompleteListener { soughtMp ->
            soughtMp.setOnSeekCompleteListener(null)
            try {
                if (!soughtMp.isPlaying) {
                    soughtMp.start()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            onStarted()
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                mp.seekTo(targetMs.toLong(), MediaPlayer.SEEK_PREVIOUS_SYNC)
            } else {
                mp.seekTo(targetMs)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            mp.setOnSeekCompleteListener(null)
            try {
                if (!mp.isPlaying) mp.start()
            } catch (_: Exception) {}
            onStarted()
        }
    }

    private fun playTimedMujawwadAyah(
        context: Context,
        reciter: QuranReciter,
        readId: Int?,
        surahId: Int,
        surahName: String,
        ayahNumber: Int,
        totalAyahs: Int,
        reciterName: String
    ) {
        val targetKey = "${reciter.id}_$surahId"
        val existingPlayer = mediaPlayer
        val canReuseExisting = existingPlayer != null && timedPreparedKey == targetKey
        val modeSubtitle = if (readId != null) "القارئ: $reciterName • تلاوة مجودة متبوعة" else "القارئ: $reciterName • تلاوة مرتلة متبوعة"

        if (!canReuseExisting) {
            _isLoading.value = true
            stopInternal()
        }

        scope.launch {
            try {
                acquireWakeLock(context)
                val offlineFile = getOfflineSurahFile(context, reciter.id, surahId)
                val offlineBadge = if (offlineFile.exists() && offlineFile.length() > 20480L) " 💾" else ""
                val reusedMp = mediaPlayer

                val (exactTimings, qasrModel, playableSources) = coroutineScope {
                    val exactDeferred = async {
                        if (readId != null) {
                            Mp3QuranTimedAyahHelper.getSurahTimings(context, readId, surahId)
                        } else emptyList()
                    }
                    val modelDeferred = async {
                        if (readId == null) {
                            withTimeoutOrNull(4500L) {
                                Mp3QuranTimedAyahHelper.getQasrTimingModel(context, surahId)
                            } ?: run {
                                scope.launch(Dispatchers.IO) {
                                    runCatching { Mp3QuranTimedAyahHelper.getQasrTimingModel(context, surahId) }
                                }
                                Mp3QuranTimedAyahHelper.getOfflineQasrTimingModel(context, surahId)
                            }
                        } else null
                    }
                    val sourcesDeferred = async {
                        if (canReuseExisting && reusedMp != null) emptyList()
                        else {
                            val candidates = ArchiveOrgSurahResolver.resolveSurahUrlCandidates(context, reciter, surahId)
                            resolveOrderedPlayableSources(
                                candidates = candidates,
                                destinationFile = offlineFile,
                                minBytes = 20480L,
                                cacheInBackground = (surahId >= 78)
                            )
                        }
                    }
                    Triple(exactDeferred.await(), modelDeferred.await(), sourcesDeferred.await())
                }
                val isFromRef = qasrModel?.isFromReferenceReciter == true

                if (exactTimings.isNotEmpty()) {
                    timedActiveSurahTimings = exactTimings
                }

                fun computeCalibratedAyahStartMs(rawStartMs: Int): Int {
                    if (ayahNumber == 1 && exactTimings.isEmpty()) return 0
                    if (exactTimings.isEmpty() && rawStartMs > 1000) {
                        val lead = if (isFromRef) {
                            (1800 + (rawStartMs * 0.002)).toInt().coerceIn(1800, 4800)
                        } else {
                            (2800 + (rawStartMs * 0.004)).toInt().coerceIn(2800, 7500)
                        }
                        return (rawStartMs - lead).coerceAtLeast(0)
                    }
                    return rawStartMs
                }

                if (canReuseExisting && reusedMp != null) {
                    val mp = reusedMp
                    val activeTimings = if (exactTimings.isNotEmpty()) {
                        exactTimings
                    } else if (timedActiveSurahTimings.isNotEmpty()) {
                        timedActiveSurahTimings
                    } else if (qasrModel != null) {
                        Mp3QuranTimedAyahHelper.buildQasrTimingsForDuration(qasrModel, mp.duration)
                    } else {
                        emptyList()
                    }
                    timedActiveSurahTimings = activeTimings
                    val targetWindow = activeTimings.find { it.ayah == ayahNumber } ?: activeTimings.firstOrNull()
                    val rawStartMs = targetWindow?.startTimeMs ?: 0
                    val startMs = computeCalibratedAyahStartMs(rawStartMs)
                    val endMs = targetWindow?.endTimeMs ?: 0

                    if (endMs > startMs) {
                        _durationMs.value = (endMs - startMs).coerceAtLeast(1000)
                    }
                    seekAndStart(mp, startMs, alwaysSeek = true) {
                        _isLoading.value = false
                        _isPlaying.value = true
                        applyPlaybackSpeedToPlayer(mp, _playbackSpeed.value)
                        startProgressTicker()
                        AudioService.startCustomPlayback(
                            context = context,
                            title = "سورة $surahName • آية ﴿$ayahNumber﴾$offlineBadge",
                            subtitle = modeSubtitle
                        )
                    }
                    return@launch
                }
                val dataSource = playableSources.firstOrNull()
                if (dataSource == null) {
                    _isLoading.value = false
                    _isPlaying.value = false
                    stopInternal()
                    Toast.makeText(context, "تعذر جلب التلاوة، تأكد من الاتصال بالإنترنت", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val fallbackQueue = playableSources.drop(1)
                var nextFallbackIndex = 0
                var triedLocalDownloadFallback = false

                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    setMediaDataSourceCompat(context, this, dataSource)
                    setOnPreparedListener { mp ->
                        timedPreparedKey = targetKey
                        val activeTimings = if (exactTimings.isNotEmpty()) {
                            exactTimings
                        } else if (qasrModel != null) {
                            Mp3QuranTimedAyahHelper.buildQasrTimingsForDuration(qasrModel, mp.duration)
                        } else {
                            emptyList()
                        }
                        timedActiveSurahTimings = activeTimings
                        val targetWindow = activeTimings.find { it.ayah == ayahNumber } ?: activeTimings.firstOrNull()
                        val rawStartMs = targetWindow?.startTimeMs ?: 0
                        val startMs = computeCalibratedAyahStartMs(rawStartMs)
                        val endMs = targetWindow?.endTimeMs ?: 0

                        _durationMs.value = if (endMs > startMs) (endMs - startMs).coerceAtLeast(1000) else mp.duration.coerceAtLeast(1000)
                        seekAndStart(mp, startMs) {
                            _isLoading.value = false
                            _isPlaying.value = true
                            applyPlaybackSpeedToPlayer(mp, _playbackSpeed.value)
                            startProgressTicker()
                            AudioService.startCustomPlayback(
                                context = context,
                                title = "سورة $surahName • آية ﴿$ayahNumber﴾$offlineBadge",
                                subtitle = modeSubtitle
                            )
                        }
                    }

                    setOnCompletionListener {
                        if (_repeatMode.value == QuranAudioRepeatMode.REPEAT_SURAH) {
                            _currentAyahNumber.value = 1
                            _activeVerseIndex.value = 0
                            onAyahAdvanceCallback?.invoke(1)
                            playAyah(context, surahId, surahName, 1, totalAyahs, reciter.id, reciterName, onAyahAdvanceCallback)
                        } else {
                            advanceToNextSurahInAyahMode(context, surahId, reciter.id, reciterName)
                        }
                    }

                    setOnErrorListener { mp, what, extra ->
                        android.util.Log.e("QuranAudio", "Timed Mujawwad MediaPlayer error: $what, $extra")
                        while (nextFallbackIndex < fallbackQueue.size) {
                            val nextUrl = fallbackQueue[nextFallbackIndex++]
                            try {
                                mp.reset()
                                mp.setAudioAttributes(
                                    AudioAttributes.Builder()
                                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                        .setUsage(AudioAttributes.USAGE_MEDIA)
                                        .build()
                                )
                                setMediaDataSourceCompat(context, mp, nextUrl)
                                mp.prepareAsync()
                                return@setOnErrorListener true
                            } catch (_: Exception) {}
                        }
                        if (!triedLocalDownloadFallback && dataSource.startsWith("http", ignoreCase = true)) {
                            triedLocalDownloadFallback = true
                            scope.launch {
                                val localPath = resolveDownloadIfCompact(playableSources, offlineFile, 20480L)
                                if (localPath != null && !localPath.startsWith("http") && isValidCachedAudioFile(File(localPath), 20480L)) {
                                    try {
                                        mp.reset()
                                        mp.setAudioAttributes(
                                            AudioAttributes.Builder()
                                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                                .build()
                                        )
                                        setMediaDataSourceCompat(context, mp, localPath)
                                        mp.prepareAsync()
                                        return@launch
                                    } catch (_: Exception) {}
                                }
                                _isLoading.value = false
                                _isPlaying.value = false
                                stopInternal()
                                Toast.makeText(context, "تعذر تشغيل التلاوة، تأكد من الاتصال بالإنترنت", Toast.LENGTH_SHORT).show()
                            }
                            return@setOnErrorListener true
                        }
                        _isLoading.value = false
                        _isPlaying.value = false
                        stopInternal()
                        Toast.makeText(context, "تعذر تشغيل التلاوة، تأكد من الاتصال بالإنترنت", Toast.LENGTH_SHORT).show()
                        true
                    }
                }
                mediaPlayer = player
                player.prepareAsync()
            } catch (e: Exception) {
                e.printStackTrace()
                _isLoading.value = false
                _isPlaying.value = false
                Toast.makeText(context, "تعذر تشغيل التلاوة، تأكد من الاتصال بالإنترنت", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleAyahCompletion(
        context: Context,
        surahId: Int,
        surahName: String,
        currentAyah: Int,
        totalAyahs: Int,
        reciterId: String,
        reciterName: String
    ) {
        android.util.Log.d("QuranSurahAudioManager", "Ayah completion: $currentAyah, Total: $totalAyahs")
        val targetCount = _ayahRepeatCount.value
        val curIter = _currentAyahRepeatIteration.value
        if (targetCount == -1 || (targetCount == 1 && _repeatMode.value == QuranAudioRepeatMode.REPEAT_AYAH)) {
            _currentAyahRepeatIteration.value = curIter + 1
            playAyah(
                context, surahId, surahName, currentAyah, totalAyahs, reciterId, reciterName,
                onAyahAdvanceCallback, resetRepeatIteration = false
            )
            return
        }
        if (targetCount > 1 && curIter < targetCount) {
            _currentAyahRepeatIteration.value = curIter + 1
            playAyah(
                context, surahId, surahName, currentAyah, totalAyahs, reciterId, reciterName,
                onAyahAdvanceCallback, resetRepeatIteration = false
            )
            return
        }
        _currentAyahRepeatIteration.value = 1

        if (currentAyah < totalAyahs) {
            val nextAyah = currentAyah + 1
            _currentAyahNumber.value = nextAyah
            _activeVerseIndex.value = nextAyah - 1
            onAyahAdvanceCallback?.invoke(nextAyah)
            playAyah(context, surahId, surahName, nextAyah, totalAyahs, reciterId, reciterName, onAyahAdvanceCallback)
        } else {
            // Reached end of Surah
            if (_repeatMode.value == QuranAudioRepeatMode.REPEAT_SURAH) {
                _currentAyahNumber.value = 1
                _activeVerseIndex.value = 0
                onAyahAdvanceCallback?.invoke(1)
                playAyah(context, surahId, surahName, 1, totalAyahs, reciterId, reciterName, onAyahAdvanceCallback)
            } else {
                advanceToNextSurahInAyahMode(context, surahId, reciterId, reciterName)
            }
        }
    }

    private fun advanceToNextSurahInAyahMode(
        context: Context,
        currentSurahId: Int,
        reciterId: String,
        reciterName: String
    ) {
        val nextId = currentSurahId + 1
        if (nextId <= 114) {
            val nextMeta = MushafDatabase.SURAHS.find { it.id == nextId }
            val nextName = nextMeta?.nameAr ?: "سورة رقم $nextId"
            val nextTotalAyahs = MushafDatabase.getSurahTotalAyahs(nextId)
            playAyah(
                context = context,
                surahId = nextId,
                surahName = nextName,
                ayahNumber = 1,
                totalAyahs = nextTotalAyahs,
                reciterId = reciterId,
                reciterName = reciterName,
                onAyahAdvance = onAyahAdvanceCallback
            )
        } else {
            stop(context)
        }
    }

    fun nextAyah(context: Context, totalAyahs: Int = _totalAyahsInCurrentSurah.value) {
        if (!_isAyahMode.value) {
            nextSurah(context)
            return
        }
        if (_currentAyahNumber.value < totalAyahs) {
            val next = _currentAyahNumber.value + 1
            playAyah(
                context = context,
                surahId = _currentSurahId.value,
                surahName = _currentSurahName.value,
                ayahNumber = next,
                totalAyahs = totalAyahs,
                reciterId = _currentReciterId.value,
                reciterName = _currentReciterName.value,
                onAyahAdvance = onAyahAdvanceCallback
            )
        } else {
            nextSurah(context)
        }
    }

    fun previousAyah(context: Context, totalAyahs: Int = _totalAyahsInCurrentSurah.value) {
        if (!_isAyahMode.value) {
            previousSurah(context)
            return
        }
        if (_currentAyahNumber.value > 1) {
            val prev = _currentAyahNumber.value - 1
            playAyah(
                context = context,
                surahId = _currentSurahId.value,
                surahName = _currentSurahName.value,
                ayahNumber = prev,
                totalAyahs = totalAyahs,
                reciterId = _currentReciterId.value,
                reciterName = _currentReciterName.value,
                onAyahAdvance = onAyahAdvanceCallback
            )
        } else {
            previousSurah(context)
        }
    }

    fun seekToAyah(context: Context, targetAyah: Int, totalAyahs: Int) {
        val safeAyah = targetAyah.coerceIn(1, totalAyahs)
        playAyah(
            context = context,
            surahId = _currentSurahId.value,
            surahName = _currentSurahName.value,
            ayahNumber = safeAyah,
            totalAyahs = totalAyahs,
            reciterId = _currentReciterId.value,
            reciterName = _currentReciterName.value,
            onAyahAdvance = onAyahAdvanceCallback
        )
    }

    /**
     * Play whole Surah audio continuously with fast redirect resolution, instant streaming, and background caching.
     */
    fun playSurah(
        context: Context,
        surahId: Int,
        surahName: String,
        reciterId: String,
        reciterName: String,
        url: String,
        onAdvanceToNextSurah: () -> Unit = {}
    ) {
        lastContext = context.applicationContext
        onAdvanceToNextSurahCallback = onAdvanceToNextSurah
        _isAyahMode.value = false
        _currentSurahId.value = surahId
        _currentSurahName.value = surahName
        _currentReciterId.value = reciterId
        _currentReciterName.value = reciterName
        _isLoading.value = true

        saveLastAudioState(context, surahId, reciterId, 1)

        stopInternal()
        try {
            AudioSynthService.stopSound()
            com.example.audio.QuranMushafAudioManager.stopPlayback()
            RealAzkarAudioManager.stopPlaybackOnly()
            QuranRadioPlayerManager.stop()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        scope.launch {
            try {
                acquireWakeLock(context)

                ArchiveOrgSurahResolver.ensureCacheMigrated(context)
                val reciter = QuranRecitersDatabase.getReciter(reciterId)
                val offlineFile = getOfflineSurahFile(context, reciter.id, surahId)
                val candidates = (ArchiveOrgSurahResolver.resolveSurahUrlCandidates(context, reciter, surahId) + url)
                    .filter { it.isNotBlank() }
                    .distinct()
                val playableSources = resolveOrderedPlayableSources(candidates, offlineFile, minBytes = 20480L)
                val dataSource = playableSources.firstOrNull()
                if (dataSource == null) {
                    _isLoading.value = false
                    _isPlaying.value = false
                    stopInternal()
                    Toast.makeText(context, "تعذر جلب التلاوة، تأكد من الاتصال بالإنترنت", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val formattedSurah = String.format(Locale.US, "%03d", surahId)
                val fallbackQueue = (playableSources.drop(1) + when (reciter.id) {
                    "hussary_radio_khatmah" -> listOf("https://cdn.mp3quran.net/audio/mahmoud-husary/r1/$formattedSurah.mp3")
                    "hussary_khatmah3_qasr" -> emptyList()
                    else -> listOf("https://server8.mp3quran.net/afs/$formattedSurah.mp3")
                }).filter { it != dataSource }.distinct()
                var nextFallbackIndex = 0
                var triedLocalDownloadFallback = false

                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    setMediaDataSourceCompat(context, this, dataSource)
                    setOnPreparedListener { mp ->
                        _isLoading.value = false
                        _isPlaying.value = true
                        _durationMs.value = mp.duration
                        try {
                            mp.start()
                            applyPlaybackSpeedToPlayer(mp, _playbackSpeed.value)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                        startProgressTicker()

                        val isOffline = offlineFile.exists() && offlineFile.length() > 20480L
                        val offlineBadge = if (isOffline) " 💾" else ""
                        AudioService.startCustomPlayback(
                            context = context,
                            title = "تلاوة سورة $surahName 🎧$offlineBadge",
                            subtitle = "القارئ: $reciterName • استماع مستمر بالخلفية"
                        )
                    }

                    setOnCompletionListener { mp ->
                        if (_repeatMode.value == QuranAudioRepeatMode.REPEAT_SURAH || _isRepeatEnabled.value) {
                            try {
                                mp.seekTo(0)
                                mp.start()
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        } else {
                            if (surahId < 114) {
                                nextSurah(context)
                            } else {
                                onAdvanceToNextSurahCallback?.invoke()
                            }
                        }
                    }

                    setOnErrorListener { mp, what, extra ->
                        android.util.Log.e("QuranAudio", "Surah MediaPlayer error: $what, $extra")
                        while (nextFallbackIndex < fallbackQueue.size) {
                            val nextUrl = fallbackQueue[nextFallbackIndex++]
                            try {
                                mp.reset()
                                mp.setAudioAttributes(
                                    AudioAttributes.Builder()
                                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                        .setUsage(AudioAttributes.USAGE_MEDIA)
                                        .build()
                                )
                                setMediaDataSourceCompat(context, mp, nextUrl)
                                mp.prepareAsync()
                                return@setOnErrorListener true
                            } catch (_: Exception) {}
                        }
                        if (!triedLocalDownloadFallback && dataSource.startsWith("http", ignoreCase = true)) {
                            triedLocalDownloadFallback = true
                            scope.launch {
                                val localPath = resolveDownloadIfCompact(playableSources + fallbackQueue, offlineFile, 20480L)
                                if (localPath != null && !localPath.startsWith("http") && isValidCachedAudioFile(File(localPath), 20480L)) {
                                    try {
                                        mp.reset()
                                        mp.setAudioAttributes(
                                            AudioAttributes.Builder()
                                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                                .build()
                                        )
                                        setMediaDataSourceCompat(context, mp, localPath)
                                        mp.prepareAsync()
                                        return@launch
                                    } catch (_: Exception) {}
                                }
                                _isLoading.value = false
                                _isPlaying.value = false
                                stopInternal()
                                Toast.makeText(context, "تعذر تشغيل التلاوة، تأكد من الاتصال بالإنترنت", Toast.LENGTH_SHORT).show()
                            }
                            return@setOnErrorListener true
                        }
                        _isLoading.value = false
                        _isPlaying.value = false
                        stopInternal()
                        Toast.makeText(context, "تعذر تشغيل التلاوة، تأكد من الاتصال بالإنترنت", Toast.LENGTH_SHORT).show()
                        true
                    }
                }
                mediaPlayer = player
                player.prepareAsync()

            } catch (e: Exception) {
                e.printStackTrace()
                _isLoading.value = false
                _isPlaying.value = false
                Toast.makeText(context, "تعذر تشغيل التلاوة، تأكد من الاتصال بالإنترنت", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun nextSurah(context: Context) {
        val nextId = _currentSurahId.value + 1
        if (nextId <= 114) {
            val reciter = QuranRecitersDatabase.getReciter(_currentReciterId.value)
            val nextName = MushafDatabase.SURAHS.find { it.id == nextId }?.nameAr ?: "سورة رقم $nextId"
            if (_isAyahMode.value) {
                advanceToNextSurahInAyahMode(
                    context = context,
                    currentSurahId = _currentSurahId.value,
                    reciterId = reciter.id,
                    reciterName = reciter.nameAr
                )
            } else {
                val formatted = String.format(Locale.US, "%03d", nextId)
                val nextUrl = "${reciter.serverBaseUrl}$formatted.mp3"
                playSurah(
                    context = context,
                    surahId = nextId,
                    surahName = nextName,
                    reciterId = reciter.id,
                    reciterName = reciter.nameAr,
                    url = nextUrl
                )
            }
        }
    }

    fun previousSurah(context: Context) {
        val prevId = _currentSurahId.value - 1
        if (prevId >= 1) {
            val reciter = QuranRecitersDatabase.getReciter(_currentReciterId.value)
            val prevName = MushafDatabase.SURAHS.find { it.id == prevId }?.nameAr ?: "سورة رقم $prevId"
            if (_isAyahMode.value) {
                playAyah(
                    context = context,
                    surahId = prevId,
                    surahName = prevName,
                    ayahNumber = 1,
                    totalAyahs = MushafDatabase.getSurahTotalAyahs(prevId),
                    reciterId = reciter.id,
                    reciterName = reciter.nameAr,
                    onAyahAdvance = onAyahAdvanceCallback
                )
            } else {
                val formatted = String.format(Locale.US, "%03d", prevId)
                val prevUrl = "${reciter.serverBaseUrl}$formatted.mp3"
                playSurah(
                    context = context,
                    surahId = prevId,
                    surahName = prevName,
                    reciterId = reciter.id,
                    reciterName = reciter.nameAr,
                    url = prevUrl
                )
            }
        }
    }

    fun pause(context: Context? = null) {
        try {
            val ctx = context?.applicationContext ?: lastContext
            if (ctx != null) lastContext = ctx
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    player.pause()
                    _isPlaying.value = false
                    releaseWakeLock()
                    lastContext?.let { appCtx ->
                        AudioService.startCustomPlayback(
                            context = appCtx,
                            title = getDisplayTitle(),
                            subtitle = "القارئ: ${_currentReciterName.value} • متوقف مؤقتاً للأذان",
                            sourceBadge = "تلاوة السور والآيات • HD",
                            isPlaying = false,
                            progressPercent = getProgressPercent(),
                            repeatLabel = "🔁 ${_repeatMode.value.titleAr}"
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun resumeAfterAdhan(context: Context? = null) {
        val ctx = context?.applicationContext ?: lastContext
        if (ctx != null) lastContext = ctx
        try {
            val player = mediaPlayer ?: return
            if (!player.isPlaying) {
                togglePlayPause(ctx)
            }
        } catch (_: Throwable) {}
    }

    fun togglePlayPause(context: Context? = null) {
        try {
            val ctx = context?.applicationContext ?: lastContext
            if (ctx != null) lastContext = ctx
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    player.pause()
                    _isPlaying.value = false
                    releaseWakeLock()
                    lastContext?.let { appCtx ->
                        AudioService.startCustomPlayback(
                            context = appCtx,
                            title = getDisplayTitle(),
                            subtitle = "القارئ: ${_currentReciterName.value} • متوقف مؤقتاً",
                            sourceBadge = "تلاوة السور والآيات • HD",
                            isPlaying = false,
                            progressPercent = getProgressPercent(),
                            repeatLabel = "🔁 ${_repeatMode.value.titleAr}"
                        )
                    }
                } else {
                    try { AudioSynthService.stopSound() } catch (_: Throwable) {}
                    try { QuranMushafAudioManager.stopPlayback() } catch (_: Throwable) {}
                    try { QuranRadioPlayerManager.stop() } catch (_: Throwable) {}

                    lastContext?.let { acquireWakeLock(it) }
                    player.start()
                    applyPlaybackSpeedToPlayer(player, _playbackSpeed.value)
                    _isPlaying.value = true
                    startProgressTicker()
                    lastContext?.let { appCtx ->
                        AudioService.startCustomPlayback(
                            context = appCtx,
                            title = getDisplayTitle(),
                            subtitle = "القارئ: ${_currentReciterName.value}",
                            sourceBadge = "تلاوة السور والآيات • HD",
                            isPlaying = true,
                            progressPercent = getProgressPercent(),
                            repeatLabel = "🔁 ${_repeatMode.value.titleAr}"
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun seekTo(posMs: Int) {
        try {
            mediaPlayer?.let { player ->
                player.seekTo(posMs)
                _currentPositionMs.value = posMs
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopPlaybackOnly() {
        stopInternal()
    }

    fun stop(context: Context) {
        stopInternal()
        try {
            AudioService.stopIfIdle(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun stopInternal() {
        stopProgressTicker()
        try {
            mediaPlayer?.let { player ->
                player.setOnPreparedListener(null)
                player.setOnSeekCompleteListener(null)
                player.setOnCompletionListener(null)
                player.setOnErrorListener(null)
                if (player.isPlaying) {
                    player.stop()
                }
                player.reset()
                player.release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            mediaPlayer = null
            timedPreparedKey = null
            timedActiveSurahTimings = emptyList()
            _isPlaying.value = false
            _isLoading.value = false
            _currentPositionMs.value = 0
            releaseWakeLock()
        }
    }

    private fun acquireWakeLock(context: Context) {
        try {
            val powerManager = context.applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
            if (wakeLock == null) {
                wakeLock = powerManager?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "omar:QuranSurahWakeLock")?.apply {
                    setReferenceCounted(false)
                }
            }
            if (wakeLock?.isHeld == false) {
                wakeLock?.acquire(60 * 60 * 1000L)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun releaseWakeLock() {
        try {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            wakeLock = null
        }
    }

    private var cachedWeightedSurahId: Int = -1
    private var cachedCumulativeWeights: FloatArray = FloatArray(0)

    private suspend fun getCumulativeVerseWeights(surahId: Int, totalVerses: Int): FloatArray {
        if (cachedWeightedSurahId == surahId && cachedCumulativeWeights.size == totalVerses) {
            return cachedCumulativeWeights
        }
        val ctx = lastContext
        if (ctx != null) {
            try {
                val surah = com.example.data.QuranOfflineRepository.getSurah(ctx, surahId)
                if (surah != null && surah.verses.isNotEmpty()) {
                    val weights = FloatArray(surah.verses.size)
                    var totalWeight = 0f
                    for (i in surah.verses.indices) {
                        // Add a small constant pause weight (18 chars) per verse for reciter breath/pause between ayahs
                        val w = (surah.verses[i].length + 18).toFloat()
                        totalWeight += w
                        weights[i] = totalWeight
                    }
                    if (totalWeight > 0f) {
                        for (i in weights.indices) {
                            weights[i] = weights[i] / totalWeight
                        }
                        cachedWeightedSurahId = surahId
                        cachedCumulativeWeights = weights
                        return weights
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return FloatArray(totalVerses) { (it + 1).toFloat() / totalVerses.toFloat() }
    }

    private fun startProgressTicker() {
        progressTickerJob?.cancel()
        progressTickerJob = scope.launch {
            while (_isPlaying.value) {
                try {
                    mediaPlayer?.let { player ->
                        if (player.isPlaying) {
                            val pos = player.currentPosition
                            val timings = timedActiveSurahTimings
                            if (_isAyahMode.value && timedPreparedKey != null && timings.isNotEmpty()) {
                                val currentAyah = _currentAyahNumber.value
                                val totalAyahs = _totalAyahsInCurrentSurah.value
                                val win = timings.find { it.ayah == currentAyah }
                                if (win != null) {
                                    _currentPositionMs.value = (pos - win.startTimeMs).coerceAtLeast(0)
                                    _durationMs.value = (win.endTimeMs - win.startTimeMs).coerceAtLeast(1000)
                                    if (pos >= win.endTimeMs - 90) {
                                        val targetCount = _ayahRepeatCount.value
                                        val curIter = _currentAyahRepeatIteration.value
                                        val shouldRepeatAyahNow = targetCount == -1 ||
                                            (targetCount == 1 && _repeatMode.value == QuranAudioRepeatMode.REPEAT_AYAH) ||
                                            (targetCount > 1 && curIter < targetCount)
                                        if (shouldRepeatAyahNow) {
                                            _currentAyahRepeatIteration.value = curIter + 1
                                            player.seekTo(win.startTimeMs)
                                        } else {
                                            _currentAyahRepeatIteration.value = 1
                                            if (currentAyah < totalAyahs) {
                                                val nextAyah = currentAyah + 1
                                                _currentAyahNumber.value = nextAyah
                                                _activeVerseIndex.value = nextAyah - 1
                                                onAyahAdvanceCallback?.invoke(nextAyah)
                                            lastContext?.let { ctx ->
                                                saveLastAudioState(ctx, _currentSurahId.value, _currentReciterId.value, nextAyah)
                                                try {
                                                    BookmarkRepository.getInstance(ctx).saveLastReadPosition(
                                                        surahId = _currentSurahId.value,
                                                        surahName = _currentSurahName.value,
                                                        ayahNumber = nextAyah
                                                    )
                                                } catch (_: Exception) {}
                                                val activeStyleLabel = if (QuranRecitersDatabase.getReciter(_currentReciterId.value).mp3QuranTimingReadId != null) {
                                                    "تلاوة مجودة متبوعة"
                                                } else {
                                                    "تلاوة مرتلة متبوعة"
                                                }
                                                AudioService.startCustomPlayback(
                                                    context = ctx,
                                                    title = "سورة ${_currentSurahName.value} • آية ﴿$nextAyah﴾",
                                                    subtitle = "القارئ: ${_currentReciterName.value} • $activeStyleLabel"
                                                )
                                            }
                                        } else {
                                            if (_repeatMode.value == QuranAudioRepeatMode.REPEAT_SURAH) {
                                                val firstStart = timings.firstOrNull()?.startTimeMs ?: 0
                                                _currentAyahNumber.value = 1
                                                _activeVerseIndex.value = 0
                                                onAyahAdvanceCallback?.invoke(1)
                                                player.seekTo(firstStart)
                                            } else {
                                                val ctx = lastContext
                                                if (ctx != null) {
                                                    advanceToNextSurahInAyahMode(
                                                        context = ctx,
                                                        currentSurahId = _currentSurahId.value,
                                                        reciterId = _currentReciterId.value,
                                                        reciterName = _currentReciterName.value
                                                    )
                                                } else {
                                                    stopInternal()
                                                }
                                                break
                                            }
                                        }
                                        }
                                    }
                                }
                            } else {
                                _currentPositionMs.value = pos
                                if (player.duration > 0) {
                                    _durationMs.value = player.duration
                                    val surahId = _currentSurahId.value
                                    val totalVerses = MushafDatabase.getSurahTotalAyahs(surahId)
                                    if (totalVerses > 0 && !_isAyahMode.value) {
                                        val progress = (pos.toFloat() / player.duration.toFloat()).coerceIn(0f, 1f)
                                        val weights = getCumulativeVerseWeights(surahId, totalVerses)
                                        var matchedIdx = weights.indexOfFirst { progress <= it }
                                        if (matchedIdx == -1) matchedIdx = totalVerses - 1
                                        val coercedIdx = matchedIdx.coerceIn(0, totalVerses - 1)
                                        _activeVerseIndex.value = coercedIdx
                                        _currentAyahNumber.value = coercedIdx + 1
                                    }
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                delay(if (timedPreparedKey != null) 110L else 450L)
            }
        }
    }

    private fun stopProgressTicker() {
        progressTickerJob?.cancel()
        progressTickerJob = null
    }

    // Real surah audio download with progress
    fun downloadSurahAudio(
        context: Context,
        reciterId: String,
        surahId: Int,
        onComplete: (Boolean) -> Unit = {}
    ) {
        scope.launch(Dispatchers.IO) {
            val key = "${reciterId}_$surahId"
            try {
                ArchiveOrgSurahResolver.ensureCacheMigrated(context)
                val reciter = QuranRecitersDatabase.getReciter(reciterId)
                val destFile = getOfflineSurahFile(context, reciter.id, surahId)
                var surahSuccess = isValidCachedAudioFile(destFile, 20480L)
                if (!surahSuccess) {
                    val candidates = ArchiveOrgSurahResolver.resolveSurahUrlCandidates(context, reciter, surahId)
                    for (audioUrlStr in candidates) {
                        resolveAndDownloadOrStream(audioUrlStr, destFile, minBytes = 20480L)
                        if (isValidCachedAudioFile(destFile, 20480L)) {
                            surahSuccess = true
                            break
                        }
                    }
                }

                val timingReadId = reciter.mp3QuranTimingReadId
                var downloadedAyahs = 0
                if (timingReadId != null) {
                    val timings = Mp3QuranTimedAyahHelper.getSurahTimings(context, timingReadId, surahId)
                    if (timings.isNotEmpty() && surahSuccess) {
                        downloadedAyahs = timings.size
                    }
                } else if (reciter.usesSurahStreamForPages) {
                    if (surahSuccess) {
                        downloadedAyahs = MushafDatabase.getSurahTotalAyahs(surahId)
                    }
                } else {
                    // Also download Ayahs of this Surah for Ayah-synchronized reading offline
                    val folder = QuranRecitersDatabase.getEveryAyahFolder(reciterId)
                    val totalAyahs = MushafDatabase.getSurahTotalAyahs(surahId)
                    for (a in 1..totalAyahs) {
                        val sStr = String.format(Locale.US, "%03d", surahId)
                        val aStr = String.format(Locale.US, "%03d", a)
                        val ayahUrl = "https://everyayah.com/data/$folder/$sStr$aStr.mp3"
                        val aFile = getOfflineAyahFile(context, folder, surahId, a)
                        val r = resolveAndDownloadOrStream(ayahUrl, aFile, minBytes = 2048L)
                        if (File(r).exists() && File(r).length() > 2048L) {
                            downloadedAyahs++
                        }
                    }
                }

                val overallSuccess = surahSuccess || downloadedAyahs > 0
                val map = _downloadStatus.value.toMutableMap()
                map[key] = if (overallSuccess) 1.0f else -1.0f
                _downloadStatus.value = map

                withContext(Dispatchers.Main) { onComplete(overallSuccess) }

            } catch (e: Exception) {
                e.printStackTrace()
                val map = _downloadStatus.value.toMutableMap()
                map[key] = -1.0f
                _downloadStatus.value = map
                withContext(Dispatchers.Main) { onComplete(false) }
            }
        }
    }

    /**
     * Download the complete Quran (114 Surahs) in background with live progress tracking.
     */
    fun downloadFullQuran(
        context: Context,
        reciterId: String,
        onSurahDownloaded: ((Int, Int) -> Unit)? = null,
        onComplete: ((Boolean) -> Unit)? = null
    ) {
        fullQuranDownloadJob?.cancel()
        fullQuranDownloadJob = scope.launch(Dispatchers.IO) {
            _fullQuranDownloadProgress.value = FullQuranDownloadProgress(
                isDownloading = true,
                completedSurahs = getDownloadedSurahsCount(context, reciterId),
                totalSurahs = 114
            )

            ArchiveOrgSurahResolver.ensureCacheMigrated(context)
            var completedCount = getDownloadedSurahsCount(context, reciterId)
            val reciter = QuranRecitersDatabase.getReciter(reciterId)

            for (surahId in 1..114) {
                val destFile = getOfflineSurahFile(context, reciter.id, surahId)
                val surahMeta = MushafDatabase.SURAHS.find { it.id == surahId }
                val surahName = surahMeta?.nameAr ?: "سورة رقم $surahId"

                _fullQuranDownloadProgress.value = _fullQuranDownloadProgress.value.copy(
                    isDownloading = true,
                    completedSurahs = completedCount,
                    currentSurahName = surahName,
                    progressFraction = completedCount / 114f
                )

                if (!isValidCachedAudioFile(destFile, 20480L)) {
                    val candidates = ArchiveOrgSurahResolver.resolveSurahUrlCandidates(context, reciter, surahId)
                    for (audioUrlStr in candidates) {
                        resolveAndDownloadOrStream(audioUrlStr, destFile, minBytes = 20480L)
                        if (isValidCachedAudioFile(destFile, 20480L)) break
                    }
                }

                if (isValidCachedAudioFile(destFile, 20480L)) {
                    completedCount++
                    _fullQuranDownloadProgress.value = _fullQuranDownloadProgress.value.copy(
                        completedSurahs = completedCount,
                        progressFraction = completedCount / 114f
                    )
                    withContext(Dispatchers.Main) {
                        onSurahDownloaded?.invoke(completedCount, 114)
                    }
                }
                delay(100)
            }

            _fullQuranDownloadProgress.value = _fullQuranDownloadProgress.value.copy(
                isDownloading = false,
                completedSurahs = completedCount,
                progressFraction = 1f
            )

            withContext(Dispatchers.Main) {
                onComplete?.invoke(completedCount >= 114)
            }
        }
    }

    fun cancelFullQuranDownload() {
        fullQuranDownloadJob?.cancel()
        fullQuranDownloadJob = null
        _fullQuranDownloadProgress.value = _fullQuranDownloadProgress.value.copy(isDownloading = false)
    }
}
