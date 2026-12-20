package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.SystemClock
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes as Media3AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.extractor.mp3.Mp3Extractor
import com.example.model.QuranReciter
import com.example.model.QuranRecitersDatabase
import com.example.service.AudioService
import com.example.ui.screens.MushafDatabase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

enum class MushafRepeatMode(val titleAr: String, val titleEn: String) {
    OFF("تشغيل متتابع ⏭️", "Continuous ⏭️"),
    PAGE_REPEAT("تكرار الصفحة 🔁", "Repeat Page 🔁"),
    REPEAT_3X("تكرار 3 مرات 3️⃣", "Repeat 3x 3️⃣"),
    REPEAT_5X("تكرار 5 مرات 5️⃣", "Repeat 5x 5️⃣");

    val labelAr: String get() = titleAr
}

data class ReciterPosition(
    val pageNumber: Int,
    val positionMs: Int,
    val durationMs: Int,
    val progressPercent: Float // 0f to 100f
)

object QuranMushafAudioManager {

    private const val PREFS_AUDIO = "quran_audio_prefs"
    private const val KEY_SELECTED_RECITER = "selected_reciter_id"
    private const val KEY_MUSHAF_PLAYBACK_SPEED = "mushaf_playback_speed"
    private const val PREFS_PAGE_AYAHS = "mushaf_page_ayahs_cache"

    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private var mediaPlayer: MediaPlayer? = null
    private var exoPlayer: ExoPlayer? = null
    private var exoPlayerListener: Player.Listener? = null
    private var wakeLock: PowerManager.WakeLock? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    private val _currentTitle = MutableStateFlow("")
    val currentTitle: StateFlow<String> = _currentTitle.asStateFlow()

    private val _currentReciterKey = MutableStateFlow("afasy")
    val currentReciterKey: StateFlow<String> = _currentReciterKey.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0)
    val currentPositionMs: StateFlow<Int> = _currentPositionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(1)
    val durationMs: StateFlow<Int> = _durationMs.asStateFlow()

    private val _repeatMode = MutableStateFlow(MushafRepeatMode.OFF)
    val repeatMode: StateFlow<MushafRepeatMode> = _repeatMode.asStateFlow()

    private val _remainingRepeats = MutableStateFlow(0)
    val remainingRepeats: StateFlow<Int> = _remainingRepeats.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _sleepTimerRemainingSeconds = MutableStateFlow(0)
    val sleepTimerRemainingSeconds: StateFlow<Int> = _sleepTimerRemainingSeconds.asStateFlow()

    // Ayah Specific Repeat Mode
    private val _isAyahMode = MutableStateFlow(false)
    val isAyahMode: StateFlow<Boolean> = _isAyahMode.asStateFlow()

    // Pair of (SurahId, AyahNum)
    private val _activeAyah = MutableStateFlow<Pair<Int, Int>?>(null)
    val activeAyah: StateFlow<Pair<Int, Int>?> = _activeAyah.asStateFlow()

    // Ayah repeat count: -1 = infinite, or positive number (e.g. 3, 5, 10)
    private val _ayahTotalRepeats = MutableStateFlow(1)
    val ayahTotalRepeats: StateFlow<Int> = _ayahTotalRepeats.asStateFlow()

    private val _ayahCurrentRepeatIteration = MutableStateFlow(1)
    val ayahCurrentRepeatIteration: StateFlow<Int> = _ayahCurrentRepeatIteration.asStateFlow()

    // Map of page number to download progress (0f..1f, or -1f if error, 1f if complete)
    private val _downloadStatus = MutableStateFlow<Map<Int, Float>>(emptyMap())
    val downloadStatus: StateFlow<Map<Int, Float>> = _downloadStatus.asStateFlow()

    private var onPageAdvanceCallback: ((Int) -> Unit)? = null
    private var progressTickerJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var playbackJob: Job? = null
    private var segmentJob: Job? = null
    private var lastAppContext: Context? = null
    private var isInitialized = false

    fun ensureInitialized(context: Context) {
        if (!isInitialized) {
            isInitialized = true
            val appCtx = context.applicationContext
            lastAppContext = appCtx
            val prefs = com.example.util.DirectBootStorage.getSharedPreferences(appCtx, PREFS_AUDIO)
            val savedId = prefs.getString(KEY_SELECTED_RECITER, null)
                ?: prefs.getString("last_reciter_id", null)
            if (!savedId.isNullOrBlank()) {
                val reciter = QuranRecitersDatabase.getReciter(savedId)
                _currentReciterKey.value = reciter.id
            }
            val savedSpeed = prefs.getFloat(KEY_MUSHAF_PLAYBACK_SPEED, 1.0f).coerceIn(0.75f, 1.5f)
            _playbackSpeed.value = savedSpeed
            scope.launch(Dispatchers.IO) {
                runCatching { ArchiveOrgSurahResolver.warmUpQasrCatalog(appCtx) }
                runCatching { Mp3QuranTimedAyahHelper.warmUpHusaryReference(appCtx) }
                runCatching { com.example.data.QuranOfflineRepository.ensureAllLoaded(appCtx) }
            }
        }
    }

    fun selectReciter(context: Context, reciterIdOrFolder: String) {
        val reciter = QuranRecitersDatabase.getReciter(reciterIdOrFolder)
        _currentReciterKey.value = reciter.id
        com.example.util.DirectBootStorage.getSharedPreferences(context, PREFS_AUDIO)
            .edit()
            .putString(KEY_SELECTED_RECITER, reciter.id)
            .putString("last_reciter_id", reciter.id)
            .apply()
    }

    fun getOfflineAudioFile(context: Context, reciterKey: String, pageNum: Int): File {
        val folder = QuranRecitersDatabase.getEveryAyahFolder(reciterKey)
        val dir = File(context.filesDir, "quran_offline/$folder").apply { mkdirs() }
        val formattedPage = String.format(Locale.US, "%03d", pageNum)
        return File(dir, "Page$formattedPage.mp3")
    }

    fun getOfflineAyahFile(context: Context, reciterKey: String, surahId: Int, ayahNum: Int): File {
        val folder = QuranRecitersDatabase.getEveryAyahFolder(reciterKey)
        val dir = File(context.filesDir, "quran_offline_ayahs/$folder").apply { mkdirs() }
        val formatted = String.format(Locale.US, "%03d%03d", surahId, ayahNum)
        return File(dir, "Ayah_$formatted.mp3")
    }

    fun isPageDownloaded(context: Context, reciterKey: String, pageNum: Int): Boolean {
        val reciter = QuranRecitersDatabase.getReciter(reciterKey)
        if (reciter.usesSurahStreamForPages) {
            val surahs = MushafDatabase.SURAHS
            val startingOnPage = surahs.filter { it.page == pageNum }
            val activeSurahs = if (startingOnPage.isNotEmpty()) {
                startingOnPage
            } else {
                listOfNotNull(surahs.lastOrNull { it.page < pageNum })
            }
            if (activeSurahs.isEmpty()) return false
            return activeSurahs.all {
                QuranSurahAudioManager.isSurahDownloaded(context, reciter.id, it.id)
            }
        }
        val file = getOfflineAudioFile(context, reciter.everyAyahFolder, pageNum)
        return file.exists() && file.length() > 4096L
    }

    fun isAyahDownloaded(context: Context, reciterKey: String, surahId: Int, ayahNum: Int): Boolean {
        val file = getOfflineAyahFile(context, reciterKey, surahId, ayahNum)
        return file.exists() && file.length() > 1024L
    }

    fun getDownloadedPagesCount(context: Context, reciterKey: String): Int {
        val folder = QuranRecitersDatabase.getEveryAyahFolder(reciterKey)
        val dir = File(context.filesDir, "quran_offline/$folder")
        if (!dir.exists()) return 0
        return dir.listFiles { f -> f.isFile && f.name.endsWith(".mp3") && f.length() > 4096L }?.size ?: 0
    }

    fun setRepeatMode(mode: MushafRepeatMode) {
        _repeatMode.value = mode
        _remainingRepeats.value = when (mode) {
            MushafRepeatMode.REPEAT_3X -> 3
            MushafRepeatMode.REPEAT_5X -> 5
            else -> 0
        }
    }

    fun cycleRepeatMode(): MushafRepeatMode {
        val next = when (_repeatMode.value) {
            MushafRepeatMode.OFF -> MushafRepeatMode.PAGE_REPEAT
            MushafRepeatMode.PAGE_REPEAT -> MushafRepeatMode.REPEAT_3X
            MushafRepeatMode.REPEAT_3X -> MushafRepeatMode.REPEAT_5X
            MushafRepeatMode.REPEAT_5X -> MushafRepeatMode.OFF
        }
        setRepeatMode(next)
        return next
    }

    fun setPlaybackSpeed(speed: Float, context: Context? = null) {
        val clamped = speed.coerceIn(0.75f, 1.5f)
        _playbackSpeed.value = clamped
        val ctx = context?.applicationContext ?: lastAppContext
        ctx?.let { com.example.util.DirectBootStorage.getSharedPreferences(it, PREFS_AUDIO) }
            ?.edit()
            ?.putFloat(KEY_MUSHAF_PLAYBACK_SPEED, clamped)
            ?.apply()
        applyPlaybackSpeedToActivePlayers(clamped)
    }

    fun cyclePlaybackSpeed(context: Context? = null): Float {
        val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f)
        val cur = _playbackSpeed.value
        val curIdx = speeds.indexOfFirst { kotlin.math.abs(it - cur) < 0.05f }
        val next = if (curIdx == -1) 1.25f else speeds[(curIdx + 1) % speeds.size]
        setPlaybackSpeed(next, context)
        return next
    }

    private fun applyPlaybackSpeedToActivePlayers(speed: Float) {
        try {
            exoPlayer?.setPlaybackSpeed(speed)
        } catch (_: Throwable) {}
        try {
            mediaPlayer?.let { mp ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && mp.isPlaying) {
                    mp.playbackParams = mp.playbackParams.setSpeed(speed)
                }
            }
        } catch (_: Throwable) {}
    }

    fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        if (minutes <= 0) {
            _sleepTimerRemainingSeconds.value = 0
            return
        }
        _sleepTimerRemainingSeconds.value = minutes * 60
        sleepTimerJob = scope.launch {
            while (_sleepTimerRemainingSeconds.value > 0) {
                delay(1000L)
                val next = (_sleepTimerRemainingSeconds.value - 1).coerceAtLeast(0)
                _sleepTimerRemainingSeconds.value = next
                if (next == 0) {
                    pause()
                    break
                }
            }
            sleepTimerJob = null
        }
    }

    fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        _sleepTimerRemainingSeconds.value = 0
    }

    fun getReciterNameAr(): String {
        return QuranRecitersDatabase.getReciter(_currentReciterKey.value).nameAr
    }

    fun getProgressPercent(): Int {
        val dur = _durationMs.value.coerceAtLeast(1)
        val pos = _currentPositionMs.value.coerceAtLeast(0)
        return ((pos.toLong() * 100L) / dur.toLong()).toInt().coerceIn(0, 100)
    }

    fun nextPageRecitation(context: Context) {
        val nextPage = (_currentPage.value + 1).coerceIn(1, 604)
        val reciter = QuranRecitersDatabase.getReciter(_currentReciterKey.value)
        val surahName = (MushafDatabase.SURAHS.lastOrNull { it.page <= nextPage } ?: MushafDatabase.SURAHS.first()).nameAr
        onPageAdvanceCallback?.invoke(nextPage)
        playPageRecitation(
            context = context,
            pageNum = nextPage,
            reciterKey = reciter.id,
            reciterName = reciter.nameAr,
            surahName = surahName,
            totalPages = 604,
            onAdvance = onPageAdvanceCallback ?: {}
        )
    }

    fun previousPageRecitation(context: Context) {
        val prevPage = (_currentPage.value - 1).coerceIn(1, 604)
        val reciter = QuranRecitersDatabase.getReciter(_currentReciterKey.value)
        val surahName = (MushafDatabase.SURAHS.lastOrNull { it.page <= prevPage } ?: MushafDatabase.SURAHS.first()).nameAr
        onPageAdvanceCallback?.invoke(prevPage)
        playPageRecitation(
            context = context,
            pageNum = prevPage,
            reciterKey = reciter.id,
            reciterName = reciter.nameAr,
            surahName = surahName,
            totalPages = 604,
            onAdvance = onPageAdvanceCallback ?: {}
        )
    }

    private fun getMp3PayloadRange(bytes: ByteArray, keepId3Header: Boolean): Pair<Int, Int> {
        if (keepId3Header || bytes.size < 10) return 0 to bytes.size
        if (bytes[0] == 'I'.code.toByte() &&
            bytes[1] == 'D'.code.toByte() &&
            bytes[2] == '3'.code.toByte()
        ) {
            val tagSize = ((bytes[6].toInt() and 0x7F) shl 21) or
                ((bytes[7].toInt() and 0x7F) shl 14) or
                ((bytes[8].toInt() and 0x7F) shl 7) or
                (bytes[9].toInt() and 0x7F)
            val startOffset = (10 + tagSize).coerceAtMost(bytes.size)
            return startOffset to (bytes.size - startOffset)
        }
        return 0 to bytes.size
    }

    suspend fun getAyahsForMushafPage(context: Context, pageNum: Int): List<Pair<Int, Int>> = withContext(Dispatchers.IO) {
        val safePage = pageNum.coerceIn(1, 604)
        if (safePage == 1) return@withContext (1..7).map { 1 to it }
        if (safePage == 2) return@withContext (1..5).map { 2 to it }

        try {
            val offlinePageAyahs = com.example.data.QuranOfflineRepository.getAyahsForPage(context, safePage)
            if (offlinePageAyahs.isNotEmpty()) {
                return@withContext offlinePageAyahs
            }
        } catch (_: Exception) {}

        val prefs = com.example.util.DirectBootStorage.getSharedPreferences(context, PREFS_PAGE_AYAHS)
        val cached = prefs.getString("page_$safePage", null)
        if (!cached.isNullOrBlank()) {
            val parsed = cached.split(",").mapNotNull { token ->
                val parts = token.split(":")
                if (parts.size == 2) {
                    val s = parts[0].toIntOrNull()
                    val a = parts[1].toIntOrNull()
                    if (s != null && a != null) s to a else null
                } else null
            }
            if (parsed.isNotEmpty()) return@withContext parsed
        }

        try {
            val apiUrl = URL("https://api.alquran.cloud/v1/page/$safePage/quran-simple-clean")
            val conn = (apiUrl.openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 5000
                readTimeout = 6000
                setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)")
            }
            conn.connect()
            if (conn.responseCode in 200..299) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val ayahsArr = JSONObject(body).optJSONObject("data")?.optJSONArray("ayahs")
                if (ayahsArr != null && ayahsArr.length() > 0) {
                    val result = mutableListOf<Pair<Int, Int>>()
                    for (i in 0 until ayahsArr.length()) {
                        val item = ayahsArr.optJSONObject(i) ?: continue
                        val surahNum = item.optJSONObject("surah")?.optInt("number") ?: continue
                        val ayahNumInSurah = item.optInt("numberInSurah", 0)
                        if (surahNum in 1..114 && ayahNumInSurah >= 1) {
                            result.add(surahNum to ayahNumInSurah)
                        }
                    }
                    if (result.isNotEmpty()) {
                        prefs.edit().putString("page_$safePage", result.joinToString(",") { "${it.first}:${it.second}" }).apply()
                        return@withContext result
                    }
                }
            }
        } catch (_: Exception) {}

        val surahsStartingOnPage = MushafDatabase.SURAHS.filter { it.page == safePage }
        if (surahsStartingOnPage.size > 1) {
            val list = mutableListOf<Pair<Int, Int>>()
            for (surah in surahsStartingOnPage) {
                val nextSurah = MushafDatabase.SURAHS.find { it.id == surah.id + 1 }
                val totalAyahs = MushafDatabase.getSurahTotalAyahs(surah.id)
                val count = if (nextSurah == null || nextSurah.page == safePage) totalAyahs else (totalAyahs / (nextSurah.page - surah.page + 1).coerceAtLeast(1)).coerceIn(1, totalAyahs)
                for (a in 1..count) list.add(surah.id to a)
            }
            if (list.isNotEmpty()) return@withContext list
        }

        val activeSurah = MushafDatabase.SURAHS.lastOrNull { it.page <= safePage } ?: MushafDatabase.SURAHS.first()
        val nextSurah = MushafDatabase.SURAHS.find { it.id == activeSurah.id + 1 }
        val endPage = if (nextSurah != null) (if (nextSurah.page > activeSurah.page) nextSurah.page - 1 else activeSurah.page) else 604
        val pageSpan = (endPage - activeSurah.page + 1).coerceAtLeast(1)
        val pageOffset = (safePage - activeSurah.page).coerceIn(0, pageSpan - 1)
        val totalAyahs = MushafDatabase.getSurahTotalAyahs(activeSurah.id)
        val startAyah = ((pageOffset * totalAyahs) / pageSpan + 1).coerceIn(1, totalAyahs)
        val endAyah = if (pageOffset == pageSpan - 1) totalAyahs else (((pageOffset + 1) * totalAyahs) / pageSpan).coerceIn(startAyah, totalAyahs)
        (startAyah..endAyah).map { activeSurah.id to it }
    }

    private fun downloadBytesSimple(urlStr: String): ByteArray? {
        return try {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 12000
                readTimeout = 20000
                setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)")
            }
            conn.connect()
            if (conn.responseCode in 200..299) conn.inputStream.use { it.readBytes() } else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun downloadOrBuildPageAudioForManager(
        context: Context,
        pageNum: Int,
        reciterKey: String
    ): Boolean = downloadOrBuildPageAudioInternal(
        context = context,
        pageNum = pageNum,
        reciterKey = reciterKey,
        reportProgress = false
    )

    private suspend fun downloadOrBuildPageAudioInternal(
        context: Context,
        pageNum: Int,
        reciterKey: String,
        reportProgress: Boolean
    ): Boolean = withContext(Dispatchers.IO) {
        val reciter = QuranRecitersDatabase.getReciter(reciterKey)
        if (reciter.usesSurahStreamForPages) {
            ArchiveOrgSurahResolver.ensureCacheMigrated(context)
            val surahs = MushafDatabase.SURAHS
            val startingOnPage = surahs.filter { it.page == pageNum }
            val activeSurahs = if (startingOnPage.isNotEmpty()) {
                startingOnPage
            } else {
                listOfNotNull(surahs.lastOrNull { it.page < pageNum })
            }
            if (activeSurahs.isEmpty()) return@withContext false
            var allOk = true
            for ((idx, surah) in activeSurahs.withIndex()) {
                val dest = QuranSurahAudioManager.getOfflineSurahFile(context, reciter.id, surah.id)
                if (!QuranSurahAudioManager.isValidCachedAudioFile(dest, 20480L)) {
                    val candidates = ArchiveOrgSurahResolver.resolveSurahUrlCandidates(context, reciter, surah.id)
                    var downloaded = false
                    for (urlCandidate in candidates) {
                        QuranSurahAudioManager.resolveAndDownloadOrStream(urlCandidate, dest, minBytes = 20480L)
                        if (QuranSurahAudioManager.isValidCachedAudioFile(dest, 20480L)) {
                            downloaded = true
                            break
                        }
                    }
                    if (!downloaded) allOk = false
                }
                if (reportProgress) {
                    val prog = ((idx + 1).toFloat() / activeSurahs.size.toFloat()).coerceIn(0f, 1f)
                    _downloadStatus.value = _downloadStatus.value.toMutableMap().apply { put(pageNum, prog) }
                }
            }
            return@withContext allOk
        }

        val activeFolder = reciter.everyAyahFolder
        val destFile = getOfflineAudioFile(context, activeFolder, pageNum)
        if (destFile.exists() && destFile.length() > 4096L) {
            if (reportProgress) _downloadStatus.value = _downloadStatus.value.toMutableMap().apply { put(pageNum, 1.0f) }
            return@withContext true
        }

        if (reciter.hasPageMp3s) {
            try {
                val formattedPage = String.format(Locale.US, "%03d", pageNum)
                val audioUrlStr = "https://everyayah.com/data/$activeFolder/PageMp3s/Page$formattedPage.mp3"
                val tempFile = File(destFile.parentFile, "temp_${destFile.name}")
                val conn = (URL(audioUrlStr).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = true
                    connectTimeout = 12000
                    readTimeout = 20000
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)")
                }
                conn.connect()
                if (conn.responseCode in 200..299) {
                    val totalLength = conn.contentLength
                    var downloaded = 0L
                    conn.inputStream.use { input ->
                        FileOutputStream(tempFile).use { output ->
                            val buffer = ByteArray(8192)
                            var read: Int
                            while (input.read(buffer).also { read = it } != -1) {
                                output.write(buffer, 0, read)
                                downloaded += read
                                if (reportProgress && totalLength > 0) {
                                    val prog = (downloaded.toFloat() / totalLength.toFloat()).coerceIn(0f, 0.99f)
                                    _downloadStatus.value = _downloadStatus.value.toMutableMap().apply { put(pageNum, prog) }
                                }
                            }
                        }
                    }
                    if (tempFile.length() > 4096L) {
                        if (destFile.exists()) destFile.delete()
                        tempFile.renameTo(destFile)
                        if (reportProgress) _downloadStatus.value = _downloadStatus.value.toMutableMap().apply { put(pageNum, 1.0f) }
                        return@withContext true
                    } else {
                        tempFile.delete()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Synthesize page MP3 from this reciter's authentic Ayah MP3s on EveryAyah
        try {
            val ayahs = getAyahsForMushafPage(context, pageNum)
            if (ayahs.isNotEmpty()) {
                val tempFile = File(destFile.parentFile, "temp_synth_${destFile.name}")
                val chunks = mutableListOf<ByteArray>()
                var completed = 0
                for (batch in ayahs.chunked(6)) {
                    val batchBytes = coroutineScope {
                        batch.map { (s, a) ->
                            async(Dispatchers.IO) {
                                val cached = getOfflineAyahFile(context, activeFolder, s, a)
                                if (cached.exists() && cached.length() > 1024L) cached.readBytes()
                                else downloadBytesSimple("https://everyayah.com/data/$activeFolder/${String.format(Locale.US, "%03d%03d", s, a)}.mp3")
                            }
                        }.awaitAll()
                    }
                    for (b in batchBytes) {
                        if (b != null && b.size > 512) chunks.add(b)
                        completed++
                        if (reportProgress) {
                            val prog = (completed.toFloat() / ayahs.size.toFloat()).coerceIn(0f, 0.99f)
                            _downloadStatus.value = _downloadStatus.value.toMutableMap().apply { put(pageNum, prog) }
                        }
                    }
                }
                if (chunks.isNotEmpty()) {
                    FileOutputStream(tempFile).use { out ->
                        chunks.forEachIndexed { idx, bytes ->
                            val (off, len) = getMp3PayloadRange(bytes, keepId3Header = (idx == 0))
                            if (len > 0) out.write(bytes, off, len)
                        }
                    }
                    if (tempFile.length() > 4096L) {
                        if (destFile.exists()) destFile.delete()
                        tempFile.renameTo(destFile)
                        if (reportProgress) _downloadStatus.value = _downloadStatus.value.toMutableMap().apply { put(pageNum, 1.0f) }
                        return@withContext true
                    } else {
                        tempFile.delete()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (reportProgress) _downloadStatus.value = _downloadStatus.value.toMutableMap().apply { put(pageNum, -1.0f) }
        false
    }

    private const val PREFS_PAGE_CALIBRATION = "quran_page_start_calibration_v3"

    private data class ExoPlayableCandidate(
        val source: String,
        val isLocal: Boolean,
        val isCbr: Boolean,
        val lengthMs: Long,
        val sizeBytes: Long = 0L
    )

    private var prewarmNextPageJob: Job? = null
    private var prewarmTargetPageNum: Int = -1
    private var timedWindowStartMs: Int = 0
    private var timedWindowEndMs: Int = 0
    private var timedActiveSurahId: Int = 1
    private var timedActiveReciterId: String = ""
    private var timedActiveFirstAyah: Int = 1
    private var timedActiveRawStartMs: Int = 0
    private var timedActiveUsesQasrModel: Boolean = false
    private var timedPageStartedAtMs: Long = 0L
    private var timedPageTimings: List<AyahTimingWindow> = emptyList()
    private var timedOnWindowReachedCallback: (() -> Unit)? = null
    private var timedOnEndedCallback: (() -> Unit)? = null
    private var timedPreparedSurahKey: String? = null
    private var timedPreparedIsLocal: Boolean = false
    private var timedFullSurahTimingsCache: List<AyahTimingWindow> = emptyList()
    private var timedFractionsFromRefCache: Boolean = false
    private var lastSeekTimestampMs: Long = 0L
    private var leadingSilenceProcessor: LeadingSilenceSkipAudioProcessor? = null

    private fun buildMediaItemFromSource(source: String): MediaItem {
        return if (source.startsWith("http://", ignoreCase = true) || source.startsWith("https://", ignoreCase = true)) {
            val safe = if (source.startsWith("http://", ignoreCase = true)) "https://" + source.substring(7) else source
            MediaItem.fromUri(safe)
        } else {
            MediaItem.fromUri(Uri.fromFile(File(source)))
        }
    }

    private suspend fun resolveFastExoPlayableCandidates(
        context: Context,
        reciter: QuranReciter,
        surahId: Int
    ): List<ExoPlayableCandidate> = withContext(Dispatchers.IO) {
        val offlineSurah = QuranSurahAudioManager.getOfflineSurahFile(context, reciter.id, surahId)
        val remoteMeta = ArchiveOrgSurahResolver.resolveSurahCandidatesWithMeta(context, reciter, surahId)
            .filter { it.url.isNotBlank() }
        if (QuranSurahAudioManager.isValidCachedAudioFile(offlineSurah, 20480L)) {
            val knownLen = remoteMeta.firstOrNull { it.lengthMs > 0L }?.lengthMs ?: 0L
            return@withContext listOf(
                ExoPlayableCandidate(
                    source = offlineSurah.absolutePath,
                    isLocal = true,
                    isCbr = true,
                    lengthMs = knownLen,
                    sizeBytes = offlineSurah.length()
                )
            )
        }
        remoteMeta.map {
            ExoPlayableCandidate(
                source = it.url.trim(),
                isLocal = false,
                isCbr = it.isCbr,
                lengthMs = it.lengthMs,
                sizeBytes = it.sizeBytes
            )
        }.distinctBy { it.source }
    }

    private fun prewarmNextQasrPage(context: Context, currentPageNum: Int, reciter: QuranReciter) {
        if (!reciter.usesSurahStreamForPages || reciter.mp3QuranTimingReadId != null) return
        val nextPage = currentPageNum + 1
        if (nextPage > 604) return
        val appCtx = context.applicationContext
        prewarmNextPageJob?.cancel()
        prewarmTargetPageNum = nextPage
        prewarmNextPageJob = scope.launch(Dispatchers.IO) {
            try {
                delay(700L)
                val nextAyahs = getAyahsForMushafPage(appCtx, nextPage)
                val firstSurahId = nextAyahs.firstOrNull()?.first ?: return@launch
                val segAyahs = nextAyahs.takeWhile { it.first == firstSurahId }.map { it.second }
                if (segAyahs.isEmpty()) return@launch
                val totalAyahs = MushafDatabase.getSurahTotalAyahs(firstSurahId)
                val isLastOfSurah = segAyahs.last() >= totalAyahs
                if (segAyahs.first() == 1 && isLastOfSurah) return@launch

                val qasrModel = withTimeoutOrNull(7500L) {
                    Mp3QuranTimedAyahHelper.getQasrTimingModel(appCtx, firstSurahId)
                } ?: Mp3QuranTimedAyahHelper.getOfflineQasrTimingModel(appCtx, firstSurahId)
                val candidates = resolveFastExoPlayableCandidates(appCtx, reciter, firstSurahId)
                for (cand in candidates.take(2)) {
                    val prepared = QasrAyahAcousticAligner.prepareAlignedPageSlice(
                        context = appCtx,
                        reciterId = reciter.id,
                        surahId = firstSurahId,
                        pageNum = nextPage,
                        segAyahs = segAyahs,
                        isLastAyahOfSurah = isLastOfSurah,
                        candidateSource = cand.source,
                        isLocal = cand.isLocal,
                        candidateLengthMs = cand.lengthMs,
                        candidateSizeBytes = cand.sizeBytes,
                        qasrModel = qasrModel,
                        timeoutMs = 10_000L
                    )
                    if (prepared != null) break
                }
            } catch (_: CancellationException) {
            } catch (_: Exception) {
            }
        }
    }

    @OptIn(UnstableApi::class)
    private fun createTimedExoPlayer(context: Context, isLocalFile: Boolean = false): ExoPlayer {
        val appCtx = context.applicationContext
        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Android; Mobile)")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(8_000)
            .setReadTimeoutMs(15_000)
        val dataSourceFactory = DefaultDataSource.Factory(appCtx, httpFactory)
        // Local files use exact MP3 frame-index seeking (zero VBR drift); remote HTTP uses fast CBR/Xing Range seeking
        val extractorsFactory = DefaultExtractorsFactory().apply {
            if (isLocalFile) {
                setMp3ExtractorFlags(Mp3Extractor.FLAG_ENABLE_INDEX_SEEKING)
            } else {
                setConstantBitrateSeekingEnabled(true)
            }
        }
        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory, extractorsFactory)
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                12_000, // minBufferMs
                28_000, // maxBufferMs
                350,    // bufferForPlaybackMs for near-instant start after seek
                700     // bufferForPlaybackAfterRebufferMs
            )
            .build()
        val audioAttrs = Media3AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .setUsage(C.USAGE_MEDIA)
            .build()
        val silenceProcessor = LeadingSilenceSkipAudioProcessor()
        leadingSilenceProcessor = silenceProcessor
        val renderersFactory = object : DefaultRenderersFactory(appCtx) {
            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean
            ): AudioSink {
                return DefaultAudioSink.Builder(context)
                    .setEnableFloatOutput(enableFloatOutput)
                    .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
                    .setAudioProcessors(arrayOf(silenceProcessor))
                    .build()
            }
        }
        return ExoPlayer.Builder(appCtx, renderersFactory)
            .setMediaSourceFactory(mediaSourceFactory)
            .setLoadControl(loadControl)
            .setAudioAttributes(audioAttrs, true)
            .build()
            .apply {
                setSeekParameters(SeekParameters.CLOSEST_SYNC)
                setPlaybackSpeed(_playbackSpeed.value)
            }
    }

    private fun releaseExoPlayer() {
        try {
            leadingSilenceProcessor?.disarm()
            leadingSilenceProcessor = null
            exoPlayer?.let { player ->
                exoPlayerListener?.let { player.removeListener(it) }
                player.stop()
                player.release()
            }
        } catch (_: Throwable) {}
        exoPlayerListener = null
        exoPlayer = null
    }

    private fun releaseMediaPlayer() {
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
        } catch (_: Throwable) {}
        mediaPlayer = null
    }

    private fun getSavedPageCalibrationOffsetMs(
        context: Context,
        reciterId: String,
        surahId: Int,
        pageNum: Int
    ): Pair<Int, Boolean>? {
        val prefs = com.example.util.DirectBootStorage.getSharedPreferences(context, PREFS_PAGE_CALIBRATION)
        val exactKey = "${reciterId}_p${pageNum}_s${surahId}"
        if (prefs.contains(exactKey)) {
            return prefs.getInt(exactKey, 0) to true
        }
        val anchorPageKey = "${reciterId}_s${surahId}_anchor_page"
        val anchorDeltaKey = "${reciterId}_s${surahId}_anchor_delta"
        if (prefs.contains(anchorPageKey) && prefs.contains(anchorDeltaKey)) {
            val anchorPage = prefs.getInt(anchorPageKey, -1)
            val dist = kotlin.math.abs(pageNum - anchorPage)
            if (anchorPage > 0 && dist in 1..6) {
                val anchorDelta = prefs.getInt(anchorDeltaKey, 0)
                val damping = (1f - (dist * 0.12f)).coerceIn(0.25f, 0.9f)
                return (anchorDelta * damping).toInt() to false
            }
        }
        return null
    }

    private fun savePageCalibrationOffsetMs(
        context: Context,
        reciterId: String,
        surahId: Int,
        pageNum: Int,
        deltaMs: Int
    ) {
        if (reciterId.isBlank() || surahId !in 1..114 || pageNum !in 1..604) return
        val clamped = deltaMs.coerceIn(-45_000, 45_000)
        com.example.util.DirectBootStorage.getSharedPreferences(context, PREFS_PAGE_CALIBRATION)
            .edit()
            .putInt("${reciterId}_p${pageNum}_s${surahId}", clamped)
            .putInt("${reciterId}_s${surahId}_anchor_page", pageNum)
            .putInt("${reciterId}_s${surahId}_anchor_delta", clamped)
            .apply()
    }

    private fun computeCalibratedStartMs(
        context: Context,
        reciterId: String,
        surahId: Int,
        pageNum: Int,
        exactTimingsEmpty: Boolean,
        isFromReferenceReciter: Boolean,
        isFirstSegmentOnPage: Boolean,
        firstAyahOnSegment: Int?,
        rawStartMs: Int
    ): Int {
        if (firstAyahOnSegment == 1 && exactTimingsEmpty) return 0
        if (exactTimingsEmpty && isFirstSegmentOnPage && rawStartMs > 1000) {
            val saved = getSavedPageCalibrationOffsetMs(context, reciterId, surahId, pageNum)
            if (saved != null) {
                val (deltaMs, isExactPage) = saved
                val extraMargin = if (isExactPage) 0 else 1200
                return (rawStartMs + deltaMs - extraMargin).coerceAtLeast(0)
            }
            val safetyLead = if (isFromReferenceReciter) {
                (2600 + (rawStartMs * 0.005)).toInt().coerceIn(2600, 9000)
            } else {
                (4200 + (rawStartMs * 0.009)).toInt().coerceIn(4200, 12500)
            }
            return (rawStartMs - safetyLead).coerceAtLeast(0)
        }
        return rawStartMs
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

    fun playPageRecitation(
        context: Context,
        pageNum: Int,
        reciterKey: String,
        reciterName: String,
        surahName: String,
        totalPages: Int = 604,
        onAdvance: (Int) -> Unit = {},
        isSeamlessContinuation: Boolean = false
    ) {
        ensureInitialized(context)
        lastAppContext = context.applicationContext
        onPageAdvanceCallback = onAdvance
        _currentPage.value = pageNum
        val reciter = QuranRecitersDatabase.getReciter(reciterKey)
        selectReciter(context, reciter.id)
        _isAyahMode.value = false
        val pageTafseers = com.example.data.QuranTafseerAndSearchDatabase.getTafseersForPage(pageNum)
        _activeAyah.value = pageTafseers.firstOrNull()?.let { Pair(it.surahNumber, it.ayahNumber) }
        val displayTitle = "تلاوة سورة $surahName • ص $pageNum"
        _currentTitle.value = displayTitle

        if (prewarmTargetPageNum != pageNum) {
            prewarmNextPageJob?.cancel()
            prewarmNextPageJob = null
            prewarmTargetPageNum = -1
        }
        segmentJob?.cancel()
        segmentJob = null
        playbackJob?.cancel()
        playbackJob = null

        val useTimedSurahStream = reciter.mp3QuranTimingReadId != null || reciter.usesSurahStreamForPages
        if (!useTimedSurahStream) {
            stopInternal()
        } else {
            stopProgressTicker()
        }

        try {
            AudioSynthService.stopSound()
            QuranSurahAudioManager.stopPlaybackOnly()
            RealAzkarAudioManager.stopPlaybackOnly()
            QuranRadioPlayerManager.stop()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        if (!useTimedSurahStream) {
            _isLoading.value = true
        }

        playbackJob = scope.launch {
            try {
                val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                try {
                    if (wakeLock?.isHeld == true) {
                        wakeLock?.release()
                    }
                    wakeLock = powerManager?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "omar:MushafAudioWakeLock")?.apply {
                        setReferenceCounted(false)
                        acquire(45 * 60 * 1000L)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                val timingReadId = reciter.mp3QuranTimingReadId
                if (timingReadId != null || reciter.usesSurahStreamForPages) {
                    val pageAyahs = getAyahsForMushafPage(context, pageNum)
                    val segments = mutableListOf<Pair<Int, MutableList<Int>>>()
                    for ((sId, aNum) in pageAyahs) {
                        val lastSeg = segments.lastOrNull()
                        if (lastSeg != null && lastSeg.first == sId) {
                            lastSeg.second.add(aNum)
                        } else {
                            segments.add(sId to mutableListOf(aNum))
                        }
                    }
                    if (segments.isEmpty()) {
                        segments.add(1 to mutableListOf(1, 2, 3, 4, 5, 6, 7))
                    }
                    val styleBadge = if (timingReadId != null) "$reciterName • تلاوة مجودة" else "$reciterName • تلاوة مرتلة"

                    fun playTimedPageSegment(segIdx: Int) {
                        if (segIdx >= segments.size) {
                            handlePagePlaybackCompletion(context, pageNum, reciter.id, reciterName, surahName, totalPages)
                            return
                        }
                        val (segSurahId, segAyahs) = segments[segIdx]
                        val targetSurahKey = "${reciter.id}_$segSurahId"
                        val existingExo = exoPlayer
                        val totalAyahsEarly = MushafDatabase.getSurahTotalAyahs(segSurahId)
                        val isWholeSurahSegment = (segAyahs.firstOrNull() == 1 && (segAyahs.lastOrNull() ?: 0) >= totalAyahsEarly)
                        val isQasrSlicedReciter = (timingReadId == null && reciter.usesSurahStreamForPages && !isWholeSurahSegment)
                        val canReusePlayer = !isQasrSlicedReciter &&
                            existingExo != null &&
                            timedPreparedSurahKey == targetSurahKey &&
                            existingExo.playbackState == Player.STATE_READY &&
                            existingExo.duration != C.TIME_UNSET &&
                            existingExo.duration > 0L

                        if (!canReusePlayer) {
                            _isLoading.value = true
                        }

                        segmentJob?.cancel()
                        segmentJob = scope.launch {
                            try {
                                ArchiveOrgSurahResolver.ensureCacheMigrated(context)

                                val offlineSurah = QuranSurahAudioManager.getOfflineSurahFile(context, reciter.id, segSurahId)

                                val (exactTimings, qasrModel, playableCandidates) = coroutineScope {
                                    val exactDeferred = async {
                                        if (timingReadId != null) {
                                            Mp3QuranTimedAyahHelper.getSurahTimings(context, timingReadId, segSurahId)
                                        } else emptyList()
                                    }
                                    val modelDeferred = async {
                                        if (timingReadId == null) {
                                            withTimeoutOrNull(7500L) {
                                                Mp3QuranTimedAyahHelper.getQasrTimingModel(context, segSurahId)
                                            } ?: run {
                                                scope.launch(Dispatchers.IO) {
                                                    runCatching { Mp3QuranTimedAyahHelper.getQasrTimingModel(context, segSurahId) }
                                                }
                                                Mp3QuranTimedAyahHelper.getOfflineQasrTimingModel(context, segSurahId)
                                            }
                                        } else null
                                    }
                                    val sourcesDeferred = async {
                                        if (canReusePlayer) emptyList()
                                        else resolveFastExoPlayableCandidates(context, reciter, segSurahId)
                                    }
                                    Triple(exactDeferred.await(), modelDeferred.await(), sourcesDeferred.await())
                                }
                                val isFromRef = qasrModel?.isFromReferenceReciter == true
                                val totalAyahsInSegSurah = MushafDatabase.getSurahTotalAyahs(segSurahId)
                                val isLastAyahOfSurah = (segAyahs.lastOrNull() ?: 0) >= totalAyahsInSegSurah

                                fun resolveTimingsForDuration(durMs: Int): List<AyahTimingWindow> {
                                    return if (exactTimings.isNotEmpty()) {
                                        exactTimings
                                    } else if (qasrModel != null) {
                                        Mp3QuranTimedAyahHelper.buildQasrTimingsForDuration(qasrModel, durMs)
                                    } else {
                                        emptyList()
                                    }
                                }

                                if (canReusePlayer && existingExo != null) {
                                    val durMs = existingExo.duration.toInt().coerceAtLeast(1)
                                    val fullTimings = if (exactTimings.isNotEmpty()) {
                                        exactTimings
                                    } else if (timedFullSurahTimingsCache.isNotEmpty() && (timedFractionsFromRefCache || !isFromRef)) {
                                        timedFullSurahTimingsCache
                                    } else {
                                        resolveTimingsForDuration(durMs)
                                    }
                                    timedFullSurahTimingsCache = fullTimings
                                    if (qasrModel != null) {
                                        timedFractionsFromRefCache = timedFractionsFromRefCache || isFromRef
                                    }
                                    val pageScopedTimings = fullTimings.filter { it.ayah in segAyahs }
                                    val rawStartMs = pageScopedTimings.firstOrNull()?.startTimeMs ?: 0
                                    val endMs = if (isLastAyahOfSurah) durMs else (pageScopedTimings.lastOrNull()?.endTimeMs ?: durMs)
                                    val seamlessSameSurah = isSeamlessContinuation && segIdx == 0 && existingExo.isPlaying
                                    val startMs = if (seamlessSameSurah) {
                                        existingExo.currentPosition.toInt().coerceIn(0, endMs)
                                    } else {
                                        computeCalibratedStartMs(
                                            context = context,
                                            reciterId = reciter.id,
                                            surahId = segSurahId,
                                            pageNum = pageNum,
                                            exactTimingsEmpty = exactTimings.isEmpty(),
                                            isFromReferenceReciter = timedFractionsFromRefCache || isFromRef,
                                            isFirstSegmentOnPage = (segIdx == 0),
                                            firstAyahOnSegment = segAyahs.firstOrNull(),
                                            rawStartMs = rawStartMs
                                        )
                                    }

                                    stopProgressTicker()
                                    timedActiveSurahId = segSurahId
                                    timedActiveReciterId = reciter.id
                                    timedActiveFirstAyah = segAyahs.firstOrNull() ?: 1
                                    timedActiveRawStartMs = rawStartMs
                                    timedActiveUsesQasrModel = exactTimings.isEmpty()
                                    timedPageStartedAtMs = SystemClock.elapsedRealtime()
                                    timedPageTimings = pageScopedTimings
                                    timedWindowStartMs = startMs
                                    timedWindowEndMs = endMs
                                    timedOnWindowReachedCallback = {
                                        playTimedPageSegment(segIdx + 1)
                                    }
                                    timedOnEndedCallback = {
                                        playTimedPageSegment(segIdx + 1)
                                    }
                                    _activeAyah.value = Pair(segSurahId, segAyahs.first())
                                    _durationMs.value = if (endMs > startMs) (endMs - startMs).coerceAtLeast(1000) else durMs
                                    _currentPositionMs.value = 0
                                    lastSeekTimestampMs = SystemClock.elapsedRealtime()
                                    if (!seamlessSameSurah) {
                                        if (startMs > 0) {
                                            leadingSilenceProcessor?.arm(2600L)
                                        } else {
                                            leadingSilenceProcessor?.disarm()
                                        }
                                        _isLoading.value = true
                                        existingExo.seekTo(startMs.toLong())
                                    } else {
                                        leadingSilenceProcessor?.disarm()
                                        _isLoading.value = false
                                    }
                                    existingExo.play()
                                    if (existingExo.playbackState == Player.STATE_READY && existingExo.isPlaying) {
                                        _isLoading.value = false
                                    }
                                    _isPlaying.value = true
                                    startProgressTicker(context)
                                    AudioService.startCustomPlayback(
                                        context = context,
                                        title = "تلاوة سورة $surahName • ص $pageNum",
                                        subtitle = styleBadge
                                    )
                                    return@launch
                                }

                                val primaryCandidate = playableCandidates.firstOrNull()
                                if (primaryCandidate == null) {
                                    timedPreparedSurahKey = null
                                    _isLoading.value = false
                                    _isPlaying.value = false
                                    stopProgressTicker()
                                    Toast.makeText(context, "تعذر جلب التلاوة، تأكد من الاتصال بالإنترنت", Toast.LENGTH_SHORT).show()
                                    return@launch
                                }

                                // For full-Surah Qasr recitations (Al-Husary Khatmah 3), extract a clean,
                                // Xing-free local MP3 page slice and align the exact Waqf/breath boundary
                                // before Line 1 via on-device PCM acoustic DP (zero VBR/Xing seek drift).
                                val shouldUseQasrAcousticSlice = timingReadId == null &&
                                    reciter.usesSurahStreamForPages &&
                                    qasrModel != null &&
                                    !(segAyahs.firstOrNull() == 1 && isLastAyahOfSurah)

                                if (shouldUseQasrAcousticSlice && qasrModel != null) {
                                    var alignedSlice: AlignedPageSlice? = null
                                    for (cand in playableCandidates.take(2)) {
                                        alignedSlice = QasrAyahAcousticAligner.prepareAlignedPageSlice(
                                            context = context,
                                            reciterId = reciter.id,
                                            surahId = segSurahId,
                                            pageNum = pageNum,
                                            segAyahs = segAyahs,
                                            isLastAyahOfSurah = isLastAyahOfSurah,
                                            candidateSource = cand.source,
                                            isLocal = cand.isLocal,
                                            candidateLengthMs = cand.lengthMs,
                                            candidateSizeBytes = cand.sizeBytes,
                                            qasrModel = qasrModel
                                        )
                                        if (alignedSlice != null) break
                                    }

                                    if (alignedSlice != null && alignedSlice.file.exists()) {
                                        stopProgressTicker()
                                        releaseMediaPlayer()
                                        releaseExoPlayer()
                                        timedPreparedSurahKey = null
                                        timedPreparedIsLocal = true
                                        timedFullSurahTimingsCache = emptyList()
                                        timedFractionsFromRefCache = isFromRef

                                        val savedExactDelta = getSavedPageCalibrationOffsetMs(
                                            context = context,
                                            reciterId = reciter.id,
                                            surahId = segSurahId,
                                            pageNum = pageNum
                                        )?.takeIf { it.second }?.first ?: 0

                                        val effectiveStartMs = if (segAyahs.firstOrNull() == 1 && savedExactDelta == 0) {
                                            alignedSlice.startMs
                                        } else {
                                            (alignedSlice.startMs + savedExactDelta)
                                                .coerceIn(0, (alignedSlice.endMs - 1000).coerceAtLeast(0))
                                        }
                                        val effectiveEndMs = alignedSlice.endMs.coerceAtLeast(effectiveStartMs + 1000)

                                        timedActiveSurahId = segSurahId
                                        timedActiveReciterId = reciter.id
                                        timedActiveFirstAyah = segAyahs.firstOrNull() ?: 1
                                        timedActiveRawStartMs = alignedSlice.startMs
                                        timedActiveUsesQasrModel = true
                                        timedPageStartedAtMs = SystemClock.elapsedRealtime()
                                        timedPageTimings = alignedSlice.ayahTimingsRelative
                                        timedWindowStartMs = effectiveStartMs
                                        timedWindowEndMs = effectiveEndMs
                                        timedOnWindowReachedCallback = {
                                            playTimedPageSegment(segIdx + 1)
                                        }
                                        timedOnEndedCallback = {
                                            playTimedPageSegment(segIdx + 1)
                                        }
                                        _activeAyah.value = Pair(segSurahId, segAyahs.first())
                                        _durationMs.value = (effectiveEndMs - effectiveStartMs).coerceAtLeast(1000)
                                        _currentPositionMs.value = 0
                                        lastSeekTimestampMs = SystemClock.elapsedRealtime()

                                        val slicePlayer = createTimedExoPlayer(context, isLocalFile = true)
                                        leadingSilenceProcessor?.disarm()

                                        val sliceListener = object : Player.Listener {
                                            override fun onPlaybackStateChanged(playbackState: Int) {
                                                if (playbackState == Player.STATE_READY) {
                                                    _isLoading.value = false
                                                } else if (playbackState == Player.STATE_ENDED) {
                                                    val cb = timedOnEndedCallback
                                                    timedOnEndedCallback = null
                                                    timedOnWindowReachedCallback = null
                                                    cb?.invoke()
                                                }
                                            }

                                            override fun onIsPlayingChanged(isPlayingNow: Boolean) {
                                                if (isPlayingNow) {
                                                    _isLoading.value = false
                                                }
                                            }

                                            override fun onPlayerError(error: PlaybackException) {
                                                android.util.Log.e("QuranMushafAudio", "Slice ExoPlayer error on page $pageNum", error)
                                                timedPreparedSurahKey = null
                                                _isLoading.value = false
                                                _isPlaying.value = false
                                                stopProgressTicker()
                                                Toast.makeText(context, "تعذر تشغيل التلاوة، تأكد من اتصال الإنترنت", Toast.LENGTH_SHORT).show()
                                            }
                                        }

                                        exoPlayerListener = sliceListener
                                        exoPlayer = slicePlayer
                                        slicePlayer.addListener(sliceListener)
                                        val mediaItem = MediaItem.fromUri(Uri.fromFile(alignedSlice.file))
                                        if (effectiveStartMs > 0) {
                                            slicePlayer.setMediaItem(mediaItem, effectiveStartMs.toLong())
                                        } else {
                                            slicePlayer.setMediaItem(mediaItem)
                                        }
                                        slicePlayer.prepare()
                                        slicePlayer.play()
                                        _isPlaying.value = true
                                        startProgressTicker(context)
                                        AudioService.startCustomPlayback(
                                            context = context,
                                            title = "تلاوة سورة $surahName • ص $pageNum",
                                            subtitle = styleBadge
                                        )
                                        if (segIdx == segments.lastIndex) {
                                            prewarmNextQasrPage(context, pageNum, reciter)
                                        }
                                        return@launch
                                    }
                                }

                                stopProgressTicker()
                                releaseMediaPlayer()
                                releaseExoPlayer()
                                timedPreparedSurahKey = null
                                timedPreparedIsLocal = primaryCandidate.isLocal
                                timedFullSurahTimingsCache = emptyList()
                                timedFractionsFromRefCache = isFromRef

                                val fallbackQueue = playableCandidates.drop(1)
                                var nextFallbackIndex = 0
                                var activeCandidate = primaryCandidate
                                var triedLocalDownloadFallback = false
                                var initialPrepareHandled = false
                                var preSoughtStartMs = -1
                                var preSoughtExpectedDurMs = 0L

                                timedOnEndedCallback = {
                                    playTimedPageSegment(segIdx + 1)
                                }

                                val player = createTimedExoPlayer(context, isLocalFile = primaryCandidate.isLocal)

                                fun prepareCandidate(cand: ExoPlayableCandidate) {
                                    activeCandidate = cand
                                    initialPrepareHandled = false
                                    preSoughtStartMs = -1
                                    preSoughtExpectedDurMs = 0L

                                    // When duration is verified and stream is CBR (or local), pre-seek on the very first
                                    // HTTP Range request to eliminate double-buffering silence completely.
                                    if (cand.lengthMs > 1000L && (cand.isLocal || cand.isCbr)) {
                                        val estDurMs = cand.lengthMs.toInt()
                                        val estFull = resolveTimingsForDuration(estDurMs)
                                        val estScoped = estFull.filter { it.ayah in segAyahs }
                                        val estRawStart = estScoped.firstOrNull()?.startTimeMs ?: 0
                                        val estStart = computeCalibratedStartMs(
                                            context = context,
                                            reciterId = reciter.id,
                                            surahId = segSurahId,
                                            pageNum = pageNum,
                                            exactTimingsEmpty = exactTimings.isEmpty(),
                                            isFromReferenceReciter = isFromRef,
                                            isFirstSegmentOnPage = (segIdx == 0),
                                            firstAyahOnSegment = segAyahs.firstOrNull(),
                                            rawStartMs = estRawStart
                                        )
                                        preSoughtStartMs = estStart
                                        preSoughtExpectedDurMs = cand.lengthMs
                                        if (estStart > 0) {
                                            leadingSilenceProcessor?.arm(2600L)
                                        } else {
                                            leadingSilenceProcessor?.disarm()
                                        }
                                        player.setMediaItem(buildMediaItemFromSource(cand.source), estStart.toLong())
                                    } else {
                                        leadingSilenceProcessor?.disarm()
                                        player.setMediaItem(buildMediaItemFromSource(cand.source))
                                    }
                                    player.prepare()
                                }

                                val listener = object : Player.Listener {
                                    override fun onPlaybackStateChanged(playbackState: Int) {
                                        if (playbackState == Player.STATE_READY && !initialPrepareHandled) {
                                            val rawDur = player.duration
                                            if (rawDur != C.TIME_UNSET && rawDur > 0L) {
                                                initialPrepareHandled = true
                                                val durMs = rawDur.toInt().coerceAtLeast(1)
                                                timedPreparedSurahKey = if (!isQasrSlicedReciter) targetSurahKey else null
                                                val fullTimings = resolveTimingsForDuration(durMs)
                                                timedFullSurahTimingsCache = fullTimings
                                                val pageScopedTimings = fullTimings.filter { it.ayah in segAyahs }
                                                val rawStartMs = pageScopedTimings.firstOrNull()?.startTimeMs ?: 0
                                                val startMs = computeCalibratedStartMs(
                                                    context = context,
                                                    reciterId = reciter.id,
                                                    surahId = segSurahId,
                                                    pageNum = pageNum,
                                                    exactTimingsEmpty = exactTimings.isEmpty(),
                                                    isFromReferenceReciter = isFromRef,
                                                    isFirstSegmentOnPage = (segIdx == 0),
                                                    firstAyahOnSegment = segAyahs.firstOrNull(),
                                                    rawStartMs = rawStartMs
                                                )
                                                val endMs = if (isLastAyahOfSurah) durMs else (pageScopedTimings.lastOrNull()?.endTimeMs ?: durMs)

                                                timedActiveSurahId = segSurahId
                                                timedActiveReciterId = reciter.id
                                                timedActiveFirstAyah = segAyahs.firstOrNull() ?: 1
                                                timedActiveRawStartMs = rawStartMs
                                                timedActiveUsesQasrModel = exactTimings.isEmpty()
                                                timedPageStartedAtMs = SystemClock.elapsedRealtime()
                                                timedPageTimings = pageScopedTimings
                                                timedWindowStartMs = startMs
                                                timedWindowEndMs = endMs
                                                timedOnWindowReachedCallback = {
                                                    playTimedPageSegment(segIdx + 1)
                                                }
                                                _activeAyah.value = Pair(segSurahId, segAyahs.first())
                                                _durationMs.value = if (endMs > startMs) (endMs - startMs).coerceAtLeast(1000) else durMs
                                                _currentPositionMs.value = 0
                                                lastSeekTimestampMs = SystemClock.elapsedRealtime()

                                                val preSeekAccurate = preSoughtStartMs >= 0 &&
                                                    preSoughtExpectedDurMs > 0L &&
                                                    kotlin.math.abs(rawDur - preSoughtExpectedDurMs) <= (preSoughtExpectedDurMs * 0.06).toLong().coerceAtLeast(1500L) &&
                                                    kotlin.math.abs(startMs - preSoughtStartMs) <= 1500

                                                if (preSeekAccurate) {
                                                    _isLoading.value = false
                                                } else if (startMs > 0) {
                                                    leadingSilenceProcessor?.arm(2600L)
                                                    _isLoading.value = true
                                                    player.seekTo(startMs.toLong())
                                                } else {
                                                    leadingSilenceProcessor?.disarm()
                                                    _isLoading.value = false
                                                }
                                                player.play()
                                                _isPlaying.value = true
                                                startProgressTicker(context)
                                                AudioService.startCustomPlayback(
                                                    context = context,
                                                    title = "تلاوة سورة $surahName • ص $pageNum",
                                                    subtitle = styleBadge
                                                )
                                            }
                                        } else if (playbackState == Player.STATE_READY && initialPrepareHandled) {
                                            _isLoading.value = false
                                        } else if (playbackState == Player.STATE_ENDED) {
                                            val cb = timedOnEndedCallback
                                            timedOnEndedCallback = null
                                            timedOnWindowReachedCallback = null
                                            cb?.invoke()
                                        }
                                    }

                                    override fun onIsPlayingChanged(isPlayingNow: Boolean) {
                                        if (isPlayingNow) {
                                            _isLoading.value = false
                                        }
                                    }

                                    override fun onPlayerError(error: PlaybackException) {
                                        android.util.Log.e("QuranMushafAudio", "ExoPlayer error on page $pageNum", error)
                                        if (nextFallbackIndex < fallbackQueue.size) {
                                            val nextCand = fallbackQueue[nextFallbackIndex++]
                                            prepareCandidate(nextCand)
                                            return
                                        }
                                        if (!triedLocalDownloadFallback && !activeCandidate.isLocal) {
                                            triedLocalDownloadFallback = true
                                            segmentJob = scope.launch {
                                                val localPath = QuranSurahAudioManager.resolveDownloadIfCompact(
                                                    playableCandidates.map { it.source },
                                                    offlineSurah,
                                                    20480L
                                                )
                                                if (localPath != null && !localPath.startsWith("http") && QuranSurahAudioManager.isValidCachedAudioFile(File(localPath), 20480L)) {
                                                    val activeExo = exoPlayer
                                                    if (activeExo === player) {
                                                        prepareCandidate(
                                                            ExoPlayableCandidate(
                                                                source = localPath,
                                                                isLocal = true,
                                                                isCbr = true,
                                                                lengthMs = primaryCandidate.lengthMs
                                                            )
                                                        )
                                                        return@launch
                                                    }
                                                }
                                                timedPreparedSurahKey = null
                                                _isLoading.value = false
                                                _isPlaying.value = false
                                                stopProgressTicker()
                                                Toast.makeText(context, "تعذر تشغيل التلاوة، تأكد من اتصال الإنترنت", Toast.LENGTH_SHORT).show()
                                            }
                                            return
                                        }
                                        timedPreparedSurahKey = null
                                        _isLoading.value = false
                                        _isPlaying.value = false
                                        stopProgressTicker()
                                        Toast.makeText(context, "تعذر تشغيل التلاوة، تأكد من اتصال الإنترنت", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                exoPlayerListener = listener
                                exoPlayer = player
                                player.addListener(listener)
                                prepareCandidate(primaryCandidate)
                            } catch (ce: CancellationException) {
                                throw ce
                            } catch (e: Exception) {
                                e.printStackTrace()
                                timedPreparedSurahKey = null
                                _isLoading.value = false
                                _isPlaying.value = false
                                stopProgressTicker()
                                Toast.makeText(context, "تعذر تشغيل التلاوة، تأكد من الاتصال بالإنترنت", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }

                    playTimedPageSegment(0)
                    return@launch
                }

                val formattedPage = String.format(Locale.US, "%03d", pageNum)
                val activeFolder = reciter.everyAyahFolder
                val offlineFile = getOfflineAudioFile(context, activeFolder, pageNum)
                val onlineUrl = "https://everyayah.com/data/$activeFolder/PageMp3s/Page$formattedPage.mp3"

                val dataSourcePath: String = if (QuranSurahAudioManager.isValidCachedAudioFile(offlineFile, 4096L)) {
                    offlineFile.absolutePath
                } else if (reciter.hasPageMp3s) {
                    onlineUrl
                } else {
                    val ok = downloadOrBuildPageAudioInternal(context, pageNum, reciter.id, reportProgress = false)
                    if (ok && QuranSurahAudioManager.isValidCachedAudioFile(offlineFile, 4096L)) {
                        offlineFile.absolutePath
                    } else {
                        val firstAyah = getAyahsForMushafPage(context, pageNum).firstOrNull() ?: (1 to 1)
                        "https://everyayah.com/data/$activeFolder/${String.format(Locale.US, "%03d%03d", firstAyah.first, firstAyah.second)}.mp3"
                    }
                }

                var triedPageSynthFallback = false
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    QuranSurahAudioManager.setMediaDataSourceCompat(context, this, dataSourcePath)
                    setOnPreparedListener { mp ->
                        _isLoading.value = false
                        _isPlaying.value = true
                        _durationMs.value = if (mp.duration > 0) mp.duration else 1
                        try {
                            mp.start()
                            val targetSpeed = _playbackSpeed.value
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && kotlin.math.abs(targetSpeed - 1.0f) > 0.02f) {
                                runCatching { mp.playbackParams = mp.playbackParams.setSpeed(targetSpeed) }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                        startProgressTicker(context)

                        if (dataSourcePath.startsWith("http") && (!offlineFile.exists() || offlineFile.length() <= 4096L)) {
                            scope.launch(Dispatchers.IO) {
                                downloadOrBuildPageAudioInternal(context, pageNum, reciter.id, reportProgress = false)
                            }
                        }

                        val isOffline = offlineFile.exists() && offlineFile.length() > 4096L
                        val offlineBadge = if (isOffline) " (بدون إنترنت 💾)" else ""
                        AudioService.startCustomPlayback(
                            context = context,
                            title = "تلاوة سورة $surahName • ص $pageNum$offlineBadge",
                            subtitle = "$reciterName • تلاوة عذبة مستمرة"
                        )
                    }

                    setOnCompletionListener {
                        handlePagePlaybackCompletion(context, pageNum, reciter.id, reciterName, surahName, totalPages)
                    }

                    setOnErrorListener { mp, _, _ ->
                        if (!triedPageSynthFallback && dataSourcePath.startsWith("http", ignoreCase = true)) {
                            triedPageSynthFallback = true
                            playbackJob = scope.launch {
                                val ok = downloadOrBuildPageAudioInternal(context, pageNum, reciter.id, reportProgress = false)
                                if (ok && QuranSurahAudioManager.isValidCachedAudioFile(offlineFile, 4096L)) {
                                    try {
                                        mp.reset()
                                        mp.setAudioAttributes(
                                            AudioAttributes.Builder()
                                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                                .build()
                                        )
                                        QuranSurahAudioManager.setMediaDataSourceCompat(context, mp, offlineFile.absolutePath)
                                        mp.prepareAsync()
                                        return@launch
                                    } catch (_: Exception) {}
                                }
                                _isLoading.value = false
                                _isPlaying.value = false
                                stopProgressTicker()
                                Toast.makeText(context, "تعذر تشغيل التلاوة، تأكد من اتصال الإنترنت", Toast.LENGTH_SHORT).show()
                            }
                            return@setOnErrorListener true
                        }
                        _isLoading.value = false
                        _isPlaying.value = false
                        stopProgressTicker()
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

    // Play specific Ayah with repeat mode
    fun playAyahRecitation(
        context: Context,
        surahId: Int,
        ayahNum: Int,
        reciterKey: String,
        reciterName: String,
        surahName: String,
        repeatTotal: Int // -1 = Infinite, 1, 3, 5, 7, 10
    ) {
        lastAppContext = context.applicationContext
        _isAyahMode.value = true
        _activeAyah.value = Pair(surahId, ayahNum)
        _ayahTotalRepeats.value = repeatTotal
        _ayahCurrentRepeatIteration.value = 1
        val repLabel = if (repeatTotal == -1) "مستمر 🔁" else "$repeatTotal مرات"
        val displayTitle = "تكرار آية $ayahNum من سورة $surahName ($repLabel)"
        _currentTitle.value = displayTitle

        playbackJob?.cancel()
        playbackJob = null
        stopInternal()
        try {
            AudioSynthService.stopSound()
            QuranSurahAudioManager.stopPlaybackOnly()
            RealAzkarAudioManager.stopPlaybackOnly()
            QuranRadioPlayerManager.stop()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        _isLoading.value = true

        playbackJob = scope.launch {
            try {
                val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                try {
                    if (wakeLock?.isHeld == true) {
                        wakeLock?.release()
                    }
                    wakeLock = powerManager?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "omar:AyahAudioWakeLock")?.apply {
                        setReferenceCounted(false)
                        acquire(45 * 60 * 1000L)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                val reciter = QuranRecitersDatabase.getReciter(reciterKey)
                val timingReadId = reciter.mp3QuranTimingReadId
                if (timingReadId != null || reciter.usesSurahStreamForPages) {
                    ArchiveOrgSurahResolver.ensureCacheMigrated(context)
                    val offlineSurah = QuranSurahAudioManager.getOfflineSurahFile(context, reciter.id, surahId)

                    val (exactWin, qasrModel, playableCandidates) = coroutineScope {
                        val exactDeferred = async {
                            if (timingReadId != null) {
                                Mp3QuranTimedAyahHelper.getAyahWindow(context, timingReadId, surahId, ayahNum)
                            } else null
                        }
                        val modelDeferred = async {
                            if (timingReadId == null) {
                                withTimeoutOrNull(7500L) {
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
                            resolveFastExoPlayableCandidates(context, reciter, surahId)
                        }
                        Triple(exactDeferred.await(), modelDeferred.await(), sourcesDeferred.await())
                    }
                    val isFromRef = qasrModel?.isFromReferenceReciter == true

                    val primaryCandidate = playableCandidates.firstOrNull()
                    if (primaryCandidate == null) {
                        _isLoading.value = false
                        _isPlaying.value = false
                        stopProgressTicker()
                        Toast.makeText(context, "تعذر جلب التلاوة، تأكد من الاتصال بالإنترنت", Toast.LENGTH_SHORT).show()
                        return@launch
                    }

                    val totalAyahsInSurah = MushafDatabase.getSurahTotalAyahs(surahId)
                    val isSingleWholeSurahAyah = (ayahNum == 1 && totalAyahsInSurah <= 1)
                    if (timingReadId == null && reciter.usesSurahStreamForPages && qasrModel != null && !isSingleWholeSurahAyah) {
                        var alignedAyahSlice: AlignedPageSlice? = null
                        for (cand in playableCandidates.take(2)) {
                            alignedAyahSlice = QasrAyahAcousticAligner.prepareAlignedPageSlice(
                                context = context,
                                reciterId = reciter.id,
                                surahId = surahId,
                                pageNum = _currentPage.value.coerceIn(1, 604),
                                segAyahs = listOf(ayahNum),
                                isLastAyahOfSurah = (ayahNum >= totalAyahsInSurah),
                                candidateSource = cand.source,
                                isLocal = cand.isLocal,
                                candidateLengthMs = cand.lengthMs,
                                candidateSizeBytes = cand.sizeBytes,
                                qasrModel = qasrModel
                            )
                            if (alignedAyahSlice != null) break
                        }
                        if (alignedAyahSlice != null && alignedAyahSlice.file.exists()) {
                            timedPreparedSurahKey = null
                            timedActiveSurahId = surahId
                            timedActiveReciterId = reciter.id
                            timedActiveFirstAyah = ayahNum
                            timedActiveRawStartMs = alignedAyahSlice.startMs
                            timedActiveUsesQasrModel = true
                            timedPageStartedAtMs = SystemClock.elapsedRealtime()
                            timedPageTimings = alignedAyahSlice.ayahTimingsRelative
                            timedWindowStartMs = alignedAyahSlice.startMs
                            timedWindowEndMs = alignedAyahSlice.endMs
                            timedOnWindowReachedCallback = {
                                handleAyahPlaybackCompletion(context, surahId, ayahNum, reciterKey, reciterName, surahName, repeatTotal)
                            }
                            timedOnEndedCallback = {
                                handleAyahPlaybackCompletion(context, surahId, ayahNum, reciterKey, reciterName, surahName, repeatTotal)
                            }
                            _durationMs.value = (alignedAyahSlice.endMs - alignedAyahSlice.startMs).coerceAtLeast(1000)
                            _currentPositionMs.value = 0
                            lastSeekTimestampMs = SystemClock.elapsedRealtime()

                            val slicePlayer = createTimedExoPlayer(context, isLocalFile = true)
                            leadingSilenceProcessor?.disarm()
                            val sliceListener = object : Player.Listener {
                                override fun onPlaybackStateChanged(playbackState: Int) {
                                    if (playbackState == Player.STATE_READY) {
                                        _isLoading.value = false
                                    } else if (playbackState == Player.STATE_ENDED) {
                                        val cb = timedOnEndedCallback
                                        timedOnEndedCallback = null
                                        timedOnWindowReachedCallback = null
                                        cb?.invoke()
                                    }
                                }

                                override fun onIsPlayingChanged(isPlayingNow: Boolean) {
                                    if (isPlayingNow) _isLoading.value = false
                                }

                                override fun onPlayerError(error: PlaybackException) {
                                    _isLoading.value = false
                                    _isPlaying.value = false
                                    stopProgressTicker()
                                }
                            }
                            exoPlayerListener = sliceListener
                            exoPlayer = slicePlayer
                            slicePlayer.addListener(sliceListener)
                            val mediaItem = MediaItem.fromUri(Uri.fromFile(alignedAyahSlice.file))
                            if (alignedAyahSlice.startMs > 0) {
                                slicePlayer.setMediaItem(mediaItem, alignedAyahSlice.startMs.toLong())
                            } else {
                                slicePlayer.setMediaItem(mediaItem)
                            }
                            slicePlayer.prepare()
                            slicePlayer.play()
                            _isPlaying.value = true
                            startProgressTicker(context)
                            AudioService.startCustomPlayback(
                                context = context,
                                title = "تكرار آية $ayahNum من سورة $surahName 🔁",
                                subtitle = "$reciterName • التكرار رقم (${_ayahCurrentRepeatIteration.value} من ${if (repeatTotal == -1) "∞" else repeatTotal})"
                            )
                            return@launch
                        }
                    }

                    val fallbackQueue = playableCandidates.drop(1)
                    var nextFallbackIndex = 0
                    var activeCandidate = primaryCandidate
                    var triedLocalDownloadFallback = false
                    var initialPrepareHandled = false

                    val targetKey = "${reciter.id}_$surahId"
                    timedOnEndedCallback = {
                        handleAyahPlaybackCompletion(context, surahId, ayahNum, reciterKey, reciterName, surahName, repeatTotal)
                    }

                    val player = createTimedExoPlayer(context, isLocalFile = primaryCandidate.isLocal)
                    val listener = object : Player.Listener {
                        override fun onPlaybackStateChanged(playbackState: Int) {
                            if (playbackState == Player.STATE_READY && !initialPrepareHandled) {
                                val rawDur = player.duration
                                if (rawDur != C.TIME_UNSET && rawDur > 0L) {
                                    initialPrepareHandled = true
                                    val durMs = rawDur.toInt().coerceAtLeast(1)
                                    timedPreparedSurahKey = targetKey
                                    val win = exactWin ?: qasrModel?.let {
                                        Mp3QuranTimedAyahHelper.buildQasrTimingsForDuration(it, durMs)
                                            .find { w -> w.ayah == ayahNum }
                                    }
                                    val rawStartMs = win?.startTimeMs ?: 0
                                    val startMs = computeCalibratedStartMs(
                                        context = context,
                                        reciterId = reciter.id,
                                        surahId = surahId,
                                        pageNum = _currentPage.value,
                                        exactTimingsEmpty = (exactWin == null),
                                        isFromReferenceReciter = isFromRef,
                                        isFirstSegmentOnPage = true,
                                        firstAyahOnSegment = ayahNum,
                                        rawStartMs = rawStartMs
                                    )
                                    val endMs = win?.endTimeMs ?: durMs
                                    timedActiveSurahId = surahId
                                    timedActiveReciterId = reciter.id
                                    timedActiveFirstAyah = ayahNum
                                    timedActiveRawStartMs = rawStartMs
                                    timedActiveUsesQasrModel = (exactWin == null)
                                    timedPageStartedAtMs = SystemClock.elapsedRealtime()
                                    timedPageTimings = if (win != null) listOf(win) else emptyList()
                                    timedWindowStartMs = startMs
                                    timedWindowEndMs = endMs
                                    timedOnWindowReachedCallback = {
                                        handleAyahPlaybackCompletion(context, surahId, ayahNum, reciterKey, reciterName, surahName, repeatTotal)
                                    }

                                    _durationMs.value = if (endMs > startMs) (endMs - startMs).coerceAtLeast(1000) else durMs
                                    _currentPositionMs.value = 0
                                    lastSeekTimestampMs = SystemClock.elapsedRealtime()
                                    if (startMs > 0) {
                                        leadingSilenceProcessor?.arm(2600L)
                                        player.seekTo(startMs.toLong())
                                    } else {
                                        leadingSilenceProcessor?.disarm()
                                    }
                                    player.play()
                                    _isLoading.value = false
                                    _isPlaying.value = true
                                    startProgressTicker(context)
                                    AudioService.startCustomPlayback(
                                        context = context,
                                        title = "تكرار آية $ayahNum من سورة $surahName 🔁",
                                        subtitle = "$reciterName • التكرار رقم (${_ayahCurrentRepeatIteration.value} من ${if (repeatTotal == -1) "∞" else repeatTotal})"
                                    )
                                }
                            } else if (playbackState == Player.STATE_ENDED) {
                                val cb = timedOnEndedCallback
                                timedOnEndedCallback = null
                                timedOnWindowReachedCallback = null
                                cb?.invoke()
                            }
                        }

                        override fun onIsPlayingChanged(isPlayingNow: Boolean) {
                            if (isPlayingNow) {
                                _isLoading.value = false
                            }
                        }

                        override fun onPlayerError(error: PlaybackException) {
                            android.util.Log.e("QuranMushafAudio", "ExoPlayer error on ayah $surahId:$ayahNum", error)
                            if (nextFallbackIndex < fallbackQueue.size) {
                                activeCandidate = fallbackQueue[nextFallbackIndex++]
                                initialPrepareHandled = false
                                player.setMediaItem(buildMediaItemFromSource(activeCandidate.source))
                                player.prepare()
                                return
                            }
                            if (!triedLocalDownloadFallback && !activeCandidate.isLocal) {
                                triedLocalDownloadFallback = true
                                playbackJob = scope.launch {
                                    val localPath = QuranSurahAudioManager.resolveDownloadIfCompact(
                                        playableCandidates.map { it.source },
                                        offlineSurah,
                                        20480L
                                    )
                                    if (localPath != null && !localPath.startsWith("http") && QuranSurahAudioManager.isValidCachedAudioFile(File(localPath), 20480L)) {
                                        val activeExo = exoPlayer
                                        if (activeExo === player) {
                                            initialPrepareHandled = false
                                            player.setMediaItem(buildMediaItemFromSource(localPath))
                                            player.prepare()
                                            return@launch
                                        }
                                    }
                                    _isLoading.value = false
                                    _isPlaying.value = false
                                    stopProgressTicker()
                                    Toast.makeText(context, "تعذر تشغيل التلاوة، تأكد من اتصال الإنترنت", Toast.LENGTH_SHORT).show()
                                }
                                return
                            }
                            _isLoading.value = false
                            _isPlaying.value = false
                            stopProgressTicker()
                            Toast.makeText(context, "تعذر تشغيل التلاوة، تأكد من اتصال الإنترنت", Toast.LENGTH_SHORT).show()
                        }
                    }
                    exoPlayerListener = listener
                    exoPlayer = player
                    player.addListener(listener)
                    player.setMediaItem(buildMediaItemFromSource(primaryCandidate.source))
                    player.prepare()
                    return@launch
                }

                val formatted = String.format(Locale.US, "%03d%03d", surahId, ayahNum)
                val folder = com.example.model.QuranRecitersDatabase.getEveryAyahFolder(reciterKey)
                val offlineFile = getOfflineAyahFile(context, folder, surahId, ayahNum)
                val onlineUrl = "https://everyayah.com/data/$folder/$formatted.mp3"
                val fallbackUrl = "https://everyayah.com/data/Alafasy_128kbps/$formatted.mp3"

                val dataSourcePath: String = if (QuranSurahAudioManager.isValidCachedAudioFile(offlineFile, 1024L)) {
                    offlineFile.absolutePath
                } else {
                    val downloaded = withContext(Dispatchers.IO) {
                        fun tryAyahDownload(targetUrl: String): Boolean {
                            return try {
                                val tempFile = File(offlineFile.parentFile, "temp_${offlineFile.name}")
                                val url = URL(targetUrl)
                                val conn = url.openConnection() as HttpURLConnection
                                conn.instanceFollowRedirects = true
                                conn.connectTimeout = 12000
                                conn.readTimeout = 20000
                                conn.connect()
                                if (conn.responseCode in 200..299) {
                                    conn.inputStream.use { input ->
                                        FileOutputStream(tempFile).use { output ->
                                            input.copyTo(output)
                                        }
                                    }
                                    if (QuranSurahAudioManager.isValidCachedAudioFile(tempFile, 1024L)) {
                                        tempFile.renameTo(offlineFile)
                                        true
                                    } else {
                                        tempFile.delete()
                                        false
                                    }
                                } else {
                                    false
                                }
                            } catch (e: Exception) {
                                false
                            }
                        }

                        val success = tryAyahDownload(onlineUrl)
                        if (!success && folder != "Alafasy_128kbps") {
                            tryAyahDownload(fallbackUrl)
                        } else {
                            success
                        }
                    }
                    if (downloaded && QuranSurahAudioManager.isValidCachedAudioFile(offlineFile, 1024L)) {
                        offlineFile.absolutePath
                    } else {
                        onlineUrl
                    }
                }

                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    QuranSurahAudioManager.setMediaDataSourceCompat(context, this, dataSourcePath)
                    setOnPreparedListener { mp ->
                        _isLoading.value = false
                        _isPlaying.value = true
                        _durationMs.value = if (mp.duration > 0) mp.duration else 1
                        try {
                            mp.start()
                            val targetSpeed = _playbackSpeed.value
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && kotlin.math.abs(targetSpeed - 1.0f) > 0.02f) {
                                runCatching { mp.playbackParams = mp.playbackParams.setSpeed(targetSpeed) }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                        startProgressTicker(context)

                        AudioService.startCustomPlayback(
                            context = context,
                            title = "تكرار آية $ayahNum من سورة $surahName 🔁",
                            subtitle = "$reciterName • التكرار رقم (${_ayahCurrentRepeatIteration.value} من ${if (repeatTotal == -1) "∞" else repeatTotal})"
                        )
                    }

                    setOnCompletionListener {
                        handleAyahPlaybackCompletion(context, surahId, ayahNum, reciterKey, reciterName, surahName, repeatTotal)
                    }

                    setOnErrorListener { _, _, _ ->
                        _isLoading.value = false
                        _isPlaying.value = false
                        stopProgressTicker()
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

    private fun handleAyahPlaybackCompletion(
        context: Context,
        surahId: Int,
        ayahNum: Int,
        reciterKey: String,
        reciterName: String,
        surahName: String,
        repeatTotal: Int
    ) {
        if (repeatTotal == -1) {
            // Infinite repeat
            _ayahCurrentRepeatIteration.value += 1
            replayCurrentAyahOrPage()
        } else {
            val nextIter = _ayahCurrentRepeatIteration.value + 1
            if (nextIter <= repeatTotal) {
                _ayahCurrentRepeatIteration.value = nextIter
                replayCurrentAyahOrPage()
            } else {
                // Done repeating this ayah
                stop(context)
            }
        }
    }

    private fun replayCurrentAyahOrPage() {
        try {
            val activeExo = exoPlayer
            if (activeExo != null) {
                lastSeekTimestampMs = SystemClock.elapsedRealtime()
                activeExo.seekTo(timedWindowStartMs.coerceAtLeast(0).toLong())
                activeExo.play()
                _isPlaying.value = true
                lastAppContext?.let { startProgressTicker(it) }
                return
            }
            mediaPlayer?.let { player ->
                player.seekTo(timedWindowStartMs.coerceAtLeast(0))
                if (!player.isPlaying) {
                    player.start()
                }
                _isPlaying.value = true
                lastAppContext?.let { startProgressTicker(it) }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun handlePagePlaybackCompletion(
        context: Context,
        pageNum: Int,
        reciterKey: String,
        reciterName: String,
        surahName: String,
        totalPages: Int
    ) {
        when (_repeatMode.value) {
            MushafRepeatMode.PAGE_REPEAT -> {
                // Repeat same page continuously
                playPageRecitation(context, pageNum, reciterKey, reciterName, surahName, totalPages, onPageAdvanceCallback ?: {})
            }
            MushafRepeatMode.REPEAT_3X, MushafRepeatMode.REPEAT_5X -> {
                if (_remainingRepeats.value > 1) {
                    _remainingRepeats.value = _remainingRepeats.value - 1
                    playPageRecitation(context, pageNum, reciterKey, reciterName, surahName, totalPages, onPageAdvanceCallback ?: {})
                } else {
                    _remainingRepeats.value = 0
                    advanceToNextPage(context, pageNum, reciterKey, reciterName, surahName, totalPages)
                }
            }
            MushafRepeatMode.OFF -> {
                advanceToNextPage(context, pageNum, reciterKey, reciterName, surahName, totalPages)
            }
        }
    }

    private fun advanceToNextPage(
        context: Context,
        pageNum: Int,
        reciterKey: String,
        reciterName: String,
        surahName: String,
        totalPages: Int
    ) {
        if (pageNum < totalPages) {
            val nextPage = pageNum + 1
            val nextSurahName = MushafDatabase.SURAHS.lastOrNull { it.page <= nextPage }?.nameAr ?: surahName
            _currentPage.value = nextPage
            onPageAdvanceCallback?.invoke(nextPage)
            playPageRecitation(
                context = context,
                pageNum = nextPage,
                reciterKey = reciterKey,
                reciterName = reciterName,
                surahName = nextSurahName,
                totalPages = totalPages,
                onAdvance = onPageAdvanceCallback ?: {},
                isSeamlessContinuation = true
            )
        } else {
            stop(context)
        }
    }

    fun seekTo(positionMs: Int) {
        try {
            val activeExo = exoPlayer
            if (activeExo != null) {
                lastSeekTimestampMs = SystemClock.elapsedRealtime()
                leadingSilenceProcessor?.disarm()
                val targetMs = if (timedWindowEndMs > timedWindowStartMs) {
                    (timedWindowStartMs + positionMs).coerceIn(timedWindowStartMs, timedWindowEndMs)
                } else {
                    positionMs.coerceAtLeast(0)
                }
                activeExo.seekTo(targetMs.toLong())
                _currentPositionMs.value = positionMs.coerceAtLeast(0)
                return
            }
            mediaPlayer?.let { player ->
                val targetMs = if (timedWindowEndMs > timedWindowStartMs) {
                    (timedWindowStartMs + positionMs).coerceIn(timedWindowStartMs, timedWindowEndMs)
                } else {
                    positionMs.coerceAtLeast(0)
                }
                player.seekTo(targetMs)
                _currentPositionMs.value = positionMs.coerceAtLeast(0)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun seekRelative(deltaMs: Int) {
        try {
            val activeExo = exoPlayer
            if (activeExo != null) {
                val dur = activeExo.duration.takeIf { it != C.TIME_UNSET && it > 0L }?.toInt() ?: Int.MAX_VALUE
                val curAbs = activeExo.currentPosition.toInt().coerceAtLeast(0)
                val maxBound = if (timedWindowEndMs > timedWindowStartMs) timedWindowEndMs else dur
                val targetAbs = (curAbs + deltaMs).coerceIn(0, maxBound)
                // Allow stepping earlier than timedWindowStartMs when user rewinds to fine-tune line 1
                if (timedWindowEndMs > timedWindowStartMs && targetAbs < timedWindowStartMs) {
                    timedWindowStartMs = targetAbs
                    _durationMs.value = (timedWindowEndMs - timedWindowStartMs).coerceAtLeast(1000)
                }
                // Learn the user's exact preferred start offset when they fine-tune right after page start
                val sincePageStart = SystemClock.elapsedRealtime() - timedPageStartedAtMs
                if (timedActiveUsesQasrModel && !_isAyahMode.value && timedActiveFirstAyah > 1 && sincePageStart in 0L..20_000L) {
                    lastAppContext?.let { ctx ->
                        val learnedDelta = targetAbs - timedActiveRawStartMs
                        savePageCalibrationOffsetMs(
                            context = ctx,
                            reciterId = timedActiveReciterId,
                            surahId = timedActiveSurahId,
                            pageNum = _currentPage.value,
                            deltaMs = learnedDelta
                        )
                    }
                }
                lastSeekTimestampMs = SystemClock.elapsedRealtime()
                leadingSilenceProcessor?.disarm()
                activeExo.seekTo(targetAbs.toLong())
                _currentPositionMs.value = if (timedWindowEndMs > timedWindowStartMs) {
                    (targetAbs - timedWindowStartMs).coerceAtLeast(0)
                } else {
                    targetAbs
                }
                return
            }
            mediaPlayer?.let { player ->
                val dur = player.duration.coerceAtLeast(1)
                val curAbs = player.currentPosition.coerceAtLeast(0)
                val maxBound = if (timedWindowEndMs > timedWindowStartMs) timedWindowEndMs else dur
                val targetAbs = (curAbs + deltaMs).coerceIn(0, maxBound)
                if (timedWindowEndMs > timedWindowStartMs && targetAbs < timedWindowStartMs) {
                    timedWindowStartMs = targetAbs
                    _durationMs.value = (timedWindowEndMs - timedWindowStartMs).coerceAtLeast(1000)
                }
                player.seekTo(targetAbs)
                _currentPositionMs.value = if (timedWindowEndMs > timedWindowStartMs) {
                    (targetAbs - timedWindowStartMs).coerceAtLeast(0)
                } else {
                    targetAbs
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun pause() {
        try {
            exoPlayer?.let { player ->
                if (player.isPlaying || player.playWhenReady) {
                    player.pause()
                }
            }
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    player.pause()
                }
            }
            _isLoading.value = false
            _isPlaying.value = false
            try {
                if (wakeLock?.isHeld == true) {
                    wakeLock?.release()
                }
            } catch (_: Throwable) {}
            lastAppContext?.let { ctx ->
                if (_currentTitle.value.isNotBlank()) {
                    AudioService.startCustomPlayback(
                        context = ctx,
                        title = _currentTitle.value,
                        subtitle = "القارئ ${getReciterNameAr()} • متوقف مؤقتاً",
                        sourceBadge = "المصحف المرتل • ص ${_currentPage.value}",
                        isPlaying = false,
                        progressPercent = getProgressPercent(),
                        repeatLabel = "🔁 ${_repeatMode.value.titleAr}"
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun resume(context: Context? = null) {
        try {
            val ctx = context?.applicationContext ?: lastAppContext
            if (ctx != null) {
                lastAppContext = ctx
                try { AudioSynthService.stopSound() } catch (_: Throwable) {}
                try { QuranSurahAudioManager.stopPlaybackOnly() } catch (_: Throwable) {}
            }
            try { QuranRadioPlayerManager.stop() } catch (_: Throwable) {}

            val activeExo = exoPlayer
            if (activeExo != null) {
                try {
                    val pm = (ctx ?: lastAppContext)?.getSystemService(Context.POWER_SERVICE) as? PowerManager
                    if (wakeLock == null) {
                        wakeLock = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "omar:MushafAudioWakeLock")?.apply {
                            setReferenceCounted(false)
                        }
                    }
                    if (wakeLock?.isHeld == false) {
                        wakeLock?.acquire(45 * 60 * 1000L)
                    }
                } catch (_: Throwable) {}
                activeExo.play()
                _isPlaying.value = true
                lastAppContext?.let { appCtx ->
                    startProgressTicker(appCtx)
                    AudioService.startCustomPlayback(
                        context = appCtx,
                        title = _currentTitle.value.ifBlank { "تلاوة المصحف الشريف • ص ${_currentPage.value}" },
                        subtitle = "القارئ ${getReciterNameAr()}",
                        sourceBadge = "المصحف المرتل • ص ${_currentPage.value}",
                        isPlaying = true,
                        progressPercent = getProgressPercent(),
                        repeatLabel = "🔁 ${_repeatMode.value.titleAr}"
                    )
                }
                return
            }

            mediaPlayer?.let { player ->
                try {
                    val pm = (ctx ?: lastAppContext)?.getSystemService(Context.POWER_SERVICE) as? PowerManager
                    if (wakeLock == null) {
                        wakeLock = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "omar:MushafAudioWakeLock")?.apply {
                            setReferenceCounted(false)
                        }
                    }
                    if (wakeLock?.isHeld == false) {
                        wakeLock?.acquire(45 * 60 * 1000L)
                    }
                } catch (_: Throwable) {}
                player.start()
                val targetSpeed = _playbackSpeed.value
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && kotlin.math.abs(targetSpeed - 1.0f) > 0.02f) {
                    runCatching { player.playbackParams = player.playbackParams.setSpeed(targetSpeed) }
                }
                _isPlaying.value = true
                lastAppContext?.let { appCtx ->
                    startProgressTicker(appCtx)
                    AudioService.startCustomPlayback(
                        context = appCtx,
                        title = _currentTitle.value.ifBlank { "تلاوة المصحف الشريف • ص ${_currentPage.value}" },
                        subtitle = "القارئ ${getReciterNameAr()}",
                        sourceBadge = "المصحف المرتل • ص ${_currentPage.value}",
                        isPlaying = true,
                        progressPercent = getProgressPercent(),
                        repeatLabel = "🔁 ${_repeatMode.value.titleAr}"
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun togglePlayPause() {
        try {
            val activeExo = exoPlayer
            if (activeExo != null) {
                if (activeExo.isPlaying || activeExo.playWhenReady) {
                    pause()
                } else {
                    resume()
                }
                return
            }
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    pause()
                } else {
                    resume()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stop(context: Context) {
        _currentTitle.value = ""
        _activeAyah.value = null
        stopInternal()
        try {
            AudioService.stopPlayback(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun stopInternal() {
        stopProgressTicker()
        try {
            prewarmNextPageJob?.cancel()
            prewarmNextPageJob = null
            segmentJob?.cancel()
            segmentJob = null
            playbackJob?.cancel()
            playbackJob = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
        try {
            releaseExoPlayer()
            releaseMediaPlayer()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            timedPreparedSurahKey = null
            timedFullSurahTimingsCache = emptyList()
            timedFractionsFromRefCache = false
            timedWindowStartMs = 0
            timedWindowEndMs = 0
            timedPageTimings = emptyList()
            timedOnWindowReachedCallback = null
            timedOnEndedCallback = null
            _isPlaying.value = false
            _isLoading.value = false
            _currentPositionMs.value = 0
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
    }

    fun stopPlayback() {
        _currentTitle.value = ""
        _activeAyah.value = null
        stopInternal()
        try {
            lastAppContext?.let { com.example.service.AudioService.stopIfIdle(it) }
        } catch (_: Throwable) {}
    }

    private fun startProgressTicker(context: Context) {
        progressTickerJob?.cancel()
        progressTickerJob = scope.launch {
            val prefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "quran_audio_positions")
            while (_isPlaying.value) {
                try {
                    val activeExo = exoPlayer
                    if (activeExo != null) {
                        if (activeExo.playbackState == Player.STATE_READY && activeExo.isPlaying) {
                            if (_isLoading.value) _isLoading.value = false
                            val pos = activeExo.currentPosition.toInt().coerceAtLeast(0)
                            val dur = activeExo.duration.takeIf { it != C.TIME_UNSET && it > 0L }?.toInt() ?: 0
                            if (timedWindowEndMs > timedWindowStartMs) {
                                _currentPositionMs.value = (pos - timedWindowStartMs).coerceAtLeast(0)
                                _durationMs.value = (timedWindowEndMs - timedWindowStartMs).coerceAtLeast(1000)
                                if (!_isAyahMode.value && timedPageTimings.isNotEmpty()) {
                                    val matched = timedPageTimings.lastOrNull { pos >= it.startTimeMs } ?: timedPageTimings.first()
                                    _activeAyah.value = Pair(timedActiveSurahId, matched.ayah)
                                }
                                val sinceSeek = SystemClock.elapsedRealtime() - lastSeekTimestampMs
                                if (sinceSeek >= 1200L && pos >= timedWindowEndMs - 70) {
                                    val cb = timedOnWindowReachedCallback
                                    if (cb != null) {
                                        timedOnWindowReachedCallback = null
                                        timedOnEndedCallback = null
                                        runCatching { activeExo.pause() }
                                        cb.invoke()
                                        return@launch
                                    }
                                }
                            } else {
                                _currentPositionMs.value = pos
                                if (dur > 0) {
                                    _durationMs.value = dur
                                }
                            }
                            prefs.edit()
                                .putInt("last_page", _currentPage.value)
                                .putInt("last_pos_ms", _currentPositionMs.value)
                                .putInt("last_dur_ms", _durationMs.value)
                                .apply()
                        }
                    } else {
                        mediaPlayer?.let { player ->
                            if (player.isPlaying) {
                                val pos = player.currentPosition
                                val dur = player.duration
                                if (timedWindowEndMs > timedWindowStartMs) {
                                    _currentPositionMs.value = (pos - timedWindowStartMs).coerceAtLeast(0)
                                    _durationMs.value = (timedWindowEndMs - timedWindowStartMs).coerceAtLeast(1000)
                                    if (!_isAyahMode.value && timedPageTimings.isNotEmpty()) {
                                        val matched = timedPageTimings.lastOrNull { pos >= it.startTimeMs } ?: timedPageTimings.first()
                                        _activeAyah.value = Pair(timedActiveSurahId, matched.ayah)
                                    }
                                    if (pos >= timedWindowEndMs - 70) {
                                        val cb = timedOnWindowReachedCallback
                                        if (cb != null) {
                                            timedOnWindowReachedCallback = null
                                            timedOnEndedCallback = null
                                            runCatching { if (player.isPlaying) player.pause() }
                                            cb.invoke()
                                            return@launch
                                        }
                                    }
                                } else {
                                    _currentPositionMs.value = pos
                                    if (dur > 0) {
                                        _durationMs.value = dur
                                        if (!_isAyahMode.value) {
                                            val pNum = _currentPage.value
                                            val pageTafseers = com.example.data.QuranTafseerAndSearchDatabase.getTafseersForPage(pNum)
                                            if (pageTafseers.isNotEmpty()) {
                                                val fraction = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 0.999f)
                                                val ayahIdx = (fraction * pageTafseers.size).toInt().coerceIn(0, pageTafseers.lastIndex)
                                                val activeItem = pageTafseers[ayahIdx]
                                                _activeAyah.value = Pair(activeItem.surahNumber, activeItem.ayahNumber)
                                            }
                                        }
                                    }
                                }

                                // Save exact position reached by the reader
                                prefs.edit()
                                    .putInt("last_page", _currentPage.value)
                                    .putInt("last_pos_ms", _currentPositionMs.value)
                                    .putInt("last_dur_ms", _durationMs.value)
                                    .apply()
                            }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                delay(if (timedWindowEndMs > timedWindowStartMs) 110L else 450L)
            }
        }
    }

    fun setActiveAyah(surahId: Int, ayahNum: Int) {
        _activeAyah.value = Pair(surahId, ayahNum)
    }

    private fun stopProgressTicker() {
        progressTickerJob?.cancel()
        progressTickerJob = null
    }

    fun getSavedAudioPosition(context: Context): ReciterPosition? {
        val prefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "quran_audio_positions")
        val page = prefs.getInt("last_page", -1)
        if (page <= 0) return null
        val pos = prefs.getInt("last_pos_ms", 0)
        val dur = prefs.getInt("last_dur_ms", 1)
        val pct = if (dur > 0) ((pos.toFloat() / dur.toFloat()) * 100f).coerceIn(0f, 100f) else 0f
        return ReciterPosition(page, pos, dur, pct)
    }

    fun clearSavedAudioPosition(context: Context) {
        val prefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "quran_audio_positions")
        prefs.edit().clear().apply()
    }

    // Download audio for a specific page with progress tracking (supports both native PageMp3s and Ayah-synthesized pages)
    fun downloadPageAudio(
        context: Context,
        pageNum: Int,
        reciterKey: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        scope.launch(Dispatchers.IO) {
            val ok = downloadOrBuildPageAudioInternal(
                context = context,
                pageNum = pageNum,
                reciterKey = reciterKey,
                reportProgress = true
            )
            withContext(Dispatchers.Main) { onComplete(ok) }
        }
    }

    // Download multiple pages (e.g. whole Surah or Juzz)
    fun downloadPagesRange(
        context: Context,
        startPage: Int,
        endPage: Int,
        reciterKey: String,
        onProgress: (current: Int, total: Int) -> Unit = { _, _ -> },
        onComplete: (successCount: Int) -> Unit = {}
    ) {
        scope.launch(Dispatchers.IO) {
            val pages = (startPage..endPage).toList()
            var success = 0
            for ((index, page) in pages.withIndex()) {
                val ok = downloadOrBuildPageAudioInternal(
                    context = context,
                    pageNum = page,
                    reciterKey = reciterKey,
                    reportProgress = false
                )
                if (ok) success++
                withContext(Dispatchers.Main) { onProgress(index + 1, pages.size) }
            }
            withContext(Dispatchers.Main) { onComplete(success) }
        }
    }

    // Download specific Ayah for offline repeat
    fun downloadAyahAudio(
        context: Context,
        surahId: Int,
        ayahNum: Int,
        reciterKey: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        scope.launch(Dispatchers.IO) {
            try {
                val folder = com.example.model.QuranRecitersDatabase.getEveryAyahFolder(reciterKey)
                val formatted = String.format(Locale.US, "%03d%03d", surahId, ayahNum)
                val urlStr = "https://everyayah.com/data/$folder/$formatted.mp3"
                val destFile = getOfflineAyahFile(context, folder, surahId, ayahNum)
                val tempFile = File(destFile.parentFile, "temp_${destFile.name}")

                val url = URL(urlStr)
                val conn = url.openConnection() as HttpURLConnection
                conn.instanceFollowRedirects = true
                conn.connectTimeout = 15000
                conn.readTimeout = 20000
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)")
                conn.connect()

                if (conn.responseCode in 200..299) {
                    conn.inputStream.use { input ->
                        FileOutputStream(tempFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                    if (tempFile.length() > 1024L) {
                        tempFile.renameTo(destFile)
                        withContext(Dispatchers.Main) { onComplete(true) }
                        return@launch
                    }
                }
                tempFile.delete()
                withContext(Dispatchers.Main) { onComplete(false) }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) { onComplete(false) }
            }
        }
    }

    fun formatDuration(ms: Int): String {
        val totalSecs = (ms / 1000).coerceAtLeast(0)
        val minutes = totalSecs / 60
        val seconds = totalSecs % 60
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}
