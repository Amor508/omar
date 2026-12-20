package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import android.os.Handler
import android.os.Looper
import com.example.R
import com.example.model.AzkarCategory
import com.example.model.AzkarItem
import com.example.service.AudioService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

enum class AzkarReciter(
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String
) {
    HISN_SHEIKH(
        titleAr = "الشيخ حمد الدريهم",
        titleEn = "Sheikh Hamad Al-Durayhim",
        subtitleAr = "صوت حقيقي • ذِكر بذكر (حصن المسلم)",
        subtitleEn = "Real Human Voice • Item-by-Item"
    ),
    ALAFASY_SESSION(
        titleAr = "الشيخ مشاري العفاسي",
        titleEn = "Sheikh Mishary Alafasy",
        subtitleAr = "صوت حقيقي • جلسة كاملة متواصلة",
        subtitleEn = "Real Human Voice • Continuous Session"
    )
}

/**
 * Genuine Human-Voiced Azkar Audio Engine with multi-mirror failover and permanent local disk caching.
 *
 * Supports:
 * 1. Individual Dhikr Real Human Recitation (Sheikh Hamad Al-Durayhim via Hisn al-Muslim audio + Mishary Alafasy for Quranic verses).
 * 2. Continuous Full-Category Sessions (Sheikh Mishary Alafasy via Archive.org live metadata + Hisn al-Muslim chapter audio + bundled offline Post-Prayer MP3).
 * 3. Permanent offline caching in filesDir/azkar_real_audio so cached Azkar play instantaneously offline.
 * 4. Background playback integrated with AudioService (lock-screen controls, pause on Adhan/calls/unplug).
 */
object RealAzkarAudioManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mainHandler = Handler(Looper.getMainLooper())

    private var mediaPlayer: MediaPlayer? = null
    private var activeLoadJob: Job? = null
    private var lastContext: Context? = null

    private var currentPlaylist: List<AzkarItem> = emptyList()
    private var currentPlaylistIndex: Int = -1
    private var autoAdvanceEnabled: Boolean = false

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isBuffering = MutableStateFlow(false)
    val isBuffering: StateFlow<Boolean> = _isBuffering.asStateFlow()

    private val _playingItemId = MutableStateFlow<Int?>(null)
    val playingItemId: StateFlow<Int?> = _playingItemId.asStateFlow()

    private val _playingCategory = MutableStateFlow<AzkarCategory?>(null)
    val playingCategory: StateFlow<AzkarCategory?> = _playingCategory.asStateFlow()

    private val _isFullSessionMode = MutableStateFlow(false)
    val isFullSessionMode: StateFlow<Boolean> = _isFullSessionMode.asStateFlow()

    private val _selectedReciter = MutableStateFlow(AzkarReciter.HISN_SHEIKH)
    val selectedReciter: StateFlow<AzkarReciter> = _selectedReciter.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _currentTitle = MutableStateFlow("")
    val currentTitle: StateFlow<String> = _currentTitle.asStateFlow()

    private val _currentSubtitle = MutableStateFlow("")
    val currentSubtitle: StateFlow<String> = _currentSubtitle.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0L)
    val currentPositionMs: StateFlow<Long> = _currentPositionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private data class HisnEntry(
        val chapterTitle: String,
        val chapterAudioPath: String,
        val normalizedText: String,
        val tokens: Set<String>,
        val itemAudioPath: String,
        val itemFilename: String
    )

    @Volatile
    private var cachedHisnEntries: List<HisnEntry>? = null

    private val progressTicker = object : Runnable {
        override fun run() {
            try {
                val mp = mediaPlayer
                if (mp != null && _isPlaying.value) {
                    val pos = mp.currentPosition.toLong().coerceAtLeast(0L)
                    val dur = mp.duration.toLong().coerceAtLeast(1L)
                    _currentPositionMs.value = pos
                    _durationMs.value = dur
                    mainHandler.postDelayed(this, 400L)
                }
            } catch (_: Throwable) {}
        }
    }

    fun selectReciter(reciter: AzkarReciter) {
        _selectedReciter.value = reciter
    }

    fun cyclePlaybackSpeed(): Float {
        val next = when {
            _playbackSpeed.value < 0.95f -> 1.0f
            _playbackSpeed.value < 1.10f -> 1.15f
            else -> 0.85f
        }
        _playbackSpeed.value = next
        applySpeedToPlayer(next)
        return next
    }

    private fun applySpeedToPlayer(speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                mediaPlayer?.let { mp ->
                    if (mp.isPlaying) {
                        mp.playbackParams = PlaybackParams().setSpeed(speed)
                    }
                }
            } catch (_: Throwable) {}
        }
    }

    fun seekTo(posMs: Long) {
        try {
            mediaPlayer?.let { mp ->
                val dur = mp.duration.toLong().coerceAtLeast(1L)
                val target = posMs.coerceIn(0L, dur).toInt()
                mp.seekTo(target)
                _currentPositionMs.value = target.toLong()
            }
        } catch (_: Throwable) {}
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun hasActiveSession(): Boolean {
        return mediaPlayer != null || _isBuffering.value || _isPlaying.value
    }

    fun isAutoAdvanceActive(): Boolean = autoAdvanceEnabled

    fun getProgressPercent(): Int {
        val dur = _durationMs.value.coerceAtLeast(1L)
        return ((_currentPositionMs.value * 100L) / dur).toInt().coerceIn(0, 100)
    }

    /**
     * Prefetches real human audio sessions (Morning, Evening, Sleep, Ruqyah + Quranic verses)
     * into filesDir/azkar_real_audio so they work 100% offline.
     */
    suspend fun prefetchOfflineAzkarPack(
        context: Context,
        onProgress: (completed: Int, total: Int, labelAr: String) -> Unit
    ): Int = withContext(Dispatchers.IO) {
        val appCtx = context.applicationContext
        val targets = listOf(
            "آية الكرسي (العفاسي)" to Pair(
                "quran_ayat_kursi_alafasy.mp3",
                listOf("https://everyayah.com/data/Alafasy_128kbps/002255.mp3", "https://cdn.islamic.network/quran/audio/128/ar.alafasy/262.mp3")
            ),
            "سورة الإخلاص (العفاسي)" to Pair(
                "quran_ikhlas_alafasy.mp3",
                listOf("https://server8.mp3quran.net/afs/112.mp3", "https://download.quranicaudio.com/quran/mishaari_raashid_al_3afaasee/112.mp3")
            ),
            "سورة الفلق (العفاسي)" to Pair(
                "quran_falaq_alafasy.mp3",
                listOf("https://server8.mp3quran.net/afs/113.mp3", "https://download.quranicaudio.com/quran/mishaari_raashid_al_3afaasee/113.mp3")
            ),
            "سورة الناس (العفاسي)" to Pair(
                "quran_nas_alafasy.mp3",
                listOf("https://server8.mp3quran.net/afs/114.mp3", "https://download.quranicaudio.com/quran/mishaari_raashid_al_3afaasee/114.mp3")
            )
        )
        val sessionCats = listOf(
            AzkarCategory.MORNING to "أذكار الصباح الكاملة (العفاسي)",
            AzkarCategory.EVENING to "أذكار المساء الكاملة (العفاسي)",
            AzkarCategory.HEALING_HEALTH to "الرقية الشرعية الكاملة (العفاسي)",
            AzkarCategory.SLEEP to "أذكار النوم (حصن المسلم)"
        )
        val total = targets.size + sessionCats.size
        var done = 0
        var downloadedCount = 0

        for ((label, pair) in targets) {
            withContext(Dispatchers.Main) { onProgress(done, total, label) }
            val file = downloadWithFallback(appCtx, pair.first, pair.second)
            if (file != null) downloadedCount++
            done++
            withContext(Dispatchers.Main) { onProgress(done, total, label) }
        }
        for ((cat, label) in sessionCats) {
            withContext(Dispatchers.Main) { onProgress(done, total, label) }
            val reciter = if (cat == AzkarCategory.SLEEP) AzkarReciter.HISN_SHEIKH else AzkarReciter.ALAFASY_SESSION
            val file = resolveCategorySessionFile(appCtx, cat, reciter)
            if (file != null) downloadedCount++
            done++
            withContext(Dispatchers.Main) { onProgress(done, total, label) }
        }
        downloadedCount
    }

    /**
     * Play a single Azkar item (or start auto-advancing playlist from that item) using real human voice MP3.
     */
    fun playItem(
        context: Context,
        item: AzkarItem,
        playlist: List<AzkarItem> = listOf(item),
        autoAdvance: Boolean = false
    ) {
        val appCtx = context.applicationContext
        lastContext = appCtx
        currentPlaylist = playlist
        currentPlaylistIndex = playlist.indexOfFirst { it.id == item.id }.coerceAtLeast(0)
        autoAdvanceEnabled = autoAdvance

        stopOtherAudioStreams(appCtx)
        releasePlayerOnly()
        activeLoadJob?.cancel()

        _isFullSessionMode.value = false
        _playingCategory.value = item.category
        _playingItemId.value = item.id
        _isBuffering.value = true
        _isPlaying.value = false
        _statusMessage.value = null
        _currentTitle.value = item.attributionAr.ifBlank { item.category.titleAr }
        _currentSubtitle.value = AzkarReciter.HISN_SHEIKH.titleAr

        activeLoadJob = scope.launch {
            try {
                // 1. Fast path: Quranic verses recited by Sheikh Mishary Alafasy (100% real Quran audio)
                val quranDirect = resolveQuranicDhikrUrls(item.arabicText)
                if (quranDirect != null) {
                    val (cacheName, urls, reciterLabel) = quranDirect
                    val file = downloadWithFallback(appCtx, cacheName, urls)
                    if (file != null) {
                        withContext(Dispatchers.Main) {
                            _currentSubtitle.value = reciterLabel
                            startMediaFile(appCtx, file)
                        }
                        return@launch
                    }
                }

                // 2. Match against official Hisn al-Muslim real human audio database (Sheikh Hamad Al-Durayhim)
                val entries = ensureHisnIndexLoaded(appCtx)
                val matched = findBestHisnMatch(item, entries)
                if (matched != null) {
                    val urls = buildHisnAudioMirrors(matched.itemAudioPath, matched.itemFilename)
                    val safeKey = "hisn_item_${matched.itemFilename.ifBlank { matched.itemAudioPath.hashCode().toString() }}.mp3"
                    val file = downloadWithFallback(appCtx, safeKey, urls)
                    if (file != null) {
                        withContext(Dispatchers.Main) {
                            _currentSubtitle.value = AzkarReciter.HISN_SHEIKH.titleAr
                            startMediaFile(appCtx, file)
                        }
                        return@launch
                    }
                }

                // 3. Fallback for Post-Prayer Azkar: bundled offline real recording in res/raw
                if (item.category == AzkarCategory.POST_PRAYER) {
                    withContext(Dispatchers.Main) {
                        _currentSubtitle.value = "تسجيل صوتي حقيقي • يعمل بدون إنترنت"
                        startRawResource(appCtx, R.raw.azkar_after_prayer)
                    }
                    return@launch
                }

                // 4. If auto-advancing and this specific card has no individual recording, advance smoothly to next recorded dhikr
                if (autoAdvanceEnabled && currentPlaylistIndex + 1 < currentPlaylist.size) {
                    val nextItem = currentPlaylist[currentPlaylistIndex + 1]
                    withContext(Dispatchers.Main) {
                        playItem(appCtx, nextItem, currentPlaylist, autoAdvance = true)
                    }
                    return@launch
                }

                // 5. Fallback to full chapter real recording if available for this category
                val chapterFile = resolveCategorySessionFile(appCtx, item.category, AzkarReciter.HISN_SHEIKH)
                if (chapterFile != null) {
                    withContext(Dispatchers.Main) {
                        _isFullSessionMode.value = true
                        _currentTitle.value = item.category.titleAr
                        _currentSubtitle.value = AzkarReciter.HISN_SHEIKH.titleAr
                        startMediaFile(appCtx, chapterFile)
                    }
                    return@launch
                }

                withContext(Dispatchers.Main) {
                    _isBuffering.value = false
                    _isPlaying.value = false
                    _playingItemId.value = null
                    _statusMessage.value = "يلزم اتصال بالإنترنت لتحميل الصوت الحقيقي لأول مرة (يُحفظ بعدها للعمل أوفلاين)"
                }
            } catch (e: Throwable) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    _isBuffering.value = false
                    _isPlaying.value = false
                    _playingItemId.value = null
                    _statusMessage.value = "تعذّر تحميل التسجيل الصوتي حالياً، تأكد من الاتصال بالإنترنت"
                }
            }
        }
    }

    /**
     * Plays a continuous full-category human recitation (Sheikh Mishary Alafasy or Sheikh Hamad Al-Durayhim).
     */
    fun playFullCategorySession(
        context: Context,
        category: AzkarCategory,
        reciter: AzkarReciter = _selectedReciter.value
    ) {
        val appCtx = context.applicationContext
        lastContext = appCtx
        autoAdvanceEnabled = false
        currentPlaylist = emptyList()
        currentPlaylistIndex = -1

        stopOtherAudioStreams(appCtx)
        releasePlayerOnly()
        activeLoadJob?.cancel()

        _selectedReciter.value = reciter
        _isFullSessionMode.value = true
        _playingCategory.value = category
        _playingItemId.value = null
        _isBuffering.value = true
        _isPlaying.value = false
        _statusMessage.value = null
        _currentTitle.value = category.titleAr
        _currentSubtitle.value = reciter.titleAr

        activeLoadJob = scope.launch {
            try {
                // Bundled instant offline recording for Post-Prayer Azkar
                if (category == AzkarCategory.POST_PRAYER && reciter == AzkarReciter.ALAFASY_SESSION) {
                    withContext(Dispatchers.Main) {
                        _currentSubtitle.value = "أذكار ما بعد الصلاة • صوت حقيقي أوفلاين"
                        startRawResource(appCtx, R.raw.azkar_after_prayer)
                    }
                    return@launch
                }

                val file = resolveCategorySessionFile(appCtx, category, reciter)
                if (file != null) {
                    withContext(Dispatchers.Main) {
                        startMediaFile(appCtx, file)
                    }
                    return@launch
                }

                // Fallback to bundled post-prayer audio if category is post-prayer
                if (category == AzkarCategory.POST_PRAYER) {
                    withContext(Dispatchers.Main) {
                        startRawResource(appCtx, R.raw.azkar_after_prayer)
                    }
                    return@launch
                }

                withContext(Dispatchers.Main) {
                    _isBuffering.value = false
                    _isPlaying.value = false
                    _isFullSessionMode.value = false
                    _statusMessage.value = "تعذّر جلب التسجيل الصوتي لهذا الباب، تحقق من الإنترنت وجرّب مجدداً"
                }
            } catch (e: Throwable) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    _isBuffering.value = false
                    _isPlaying.value = false
                    _isFullSessionMode.value = false
                    _statusMessage.value = "تعذّر تشغيل التسجيل حالياً"
                }
            }
        }
    }

    fun togglePlayPause(context: Context? = null) {
        val ctx = context?.applicationContext ?: lastContext
        if (ctx != null) lastContext = ctx
        try {
            val mp = mediaPlayer ?: return
            if (mp.isPlaying) {
                mp.pause()
                _isPlaying.value = false
                mainHandler.removeCallbacks(progressTicker)
                ctx?.let { syncNotification(it, playing = false) }
            } else {
                ctx?.let { stopOtherAudioStreams(it) }
                mp.start()
                applySpeedToPlayer(_playbackSpeed.value)
                _isPlaying.value = true
                mainHandler.removeCallbacks(progressTicker)
                mainHandler.post(progressTicker)
                ctx?.let { syncNotification(it, playing = true) }
            }
        } catch (_: Throwable) {}
    }

    fun pause(context: Context? = null) {
        val ctx = context?.applicationContext ?: lastContext
        try {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) {
                    mp.pause()
                }
            }
        } catch (_: Throwable) {}
        _isPlaying.value = false
        mainHandler.removeCallbacks(progressTicker)
        ctx?.let { syncNotification(it, playing = false) }
    }

    fun resume(context: Context? = null) {
        val ctx = context?.applicationContext ?: lastContext
        if (ctx != null) lastContext = ctx
        try {
            val mp = mediaPlayer ?: return
            if (!mp.isPlaying) {
                ctx?.let { stopOtherAudioStreams(it) }
                mp.start()
                applySpeedToPlayer(_playbackSpeed.value)
                _isPlaying.value = true
                mainHandler.removeCallbacks(progressTicker)
                mainHandler.post(progressTicker)
                ctx?.let { syncNotification(it, playing = true) }
            }
        } catch (_: Throwable) {}
    }

    fun nextTrack(context: Context? = null) {
        val ctx = context?.applicationContext ?: lastContext ?: return
        if (currentPlaylist.isNotEmpty() && currentPlaylistIndex + 1 < currentPlaylist.size) {
            playItem(ctx, currentPlaylist[currentPlaylistIndex + 1], currentPlaylist, autoAdvance = autoAdvanceEnabled)
        }
    }

    fun previousTrack(context: Context? = null) {
        val ctx = context?.applicationContext ?: lastContext ?: return
        if (currentPlaylist.isNotEmpty() && currentPlaylistIndex - 1 >= 0) {
            playItem(ctx, currentPlaylist[currentPlaylistIndex - 1], currentPlaylist, autoAdvance = autoAdvanceEnabled)
        }
    }

    fun stopPlaybackOnly() {
        activeLoadJob?.cancel()
        releasePlayerOnly()
        _isPlaying.value = false
        _isBuffering.value = false
        _playingItemId.value = null
        _isFullSessionMode.value = false
        _currentPositionMs.value = 0L
        _durationMs.value = 0L
    }

    fun stop(context: Context? = null) {
        stopPlaybackOnly()
        val ctx = context?.applicationContext ?: lastContext
        if (ctx != null) {
            try {
                AudioService.stopIfIdle(ctx)
            } catch (_: Throwable) {}
        }
    }

    private fun releasePlayerOnly() {
        mainHandler.removeCallbacks(progressTicker)
        try {
            mediaPlayer?.let { mp ->
                mp.setOnPreparedListener(null)
                mp.setOnCompletionListener(null)
                mp.setOnErrorListener(null)
                try { if (mp.isPlaying) mp.stop() } catch (_: Throwable) {}
                try { mp.reset() } catch (_: Throwable) {}
                try { mp.release() } catch (_: Throwable) {}
            }
        } catch (_: Throwable) {}
        mediaPlayer = null
    }

    private fun stopOtherAudioStreams(context: Context) {
        try { AudioSynthService.stopSound() } catch (_: Throwable) {}
        try { QuranSurahAudioManager.stopPlaybackOnly() } catch (_: Throwable) {}
        try { QuranMushafAudioManager.stopPlayback() } catch (_: Throwable) {}
        try { QuranRadioPlayerManager.stop() } catch (_: Throwable) {}
    }

    private fun startMediaFile(context: Context, file: File) {
        releasePlayerOnly()
        val mp = MediaPlayer()
        mp.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        mp.setDataSource(file.absolutePath)
        attachListenersAndPrepare(context, mp)
    }

    private fun startRawResource(context: Context, rawResId: Int) {
        releasePlayerOnly()
        val afd = context.resources.openRawResourceFd(rawResId) ?: return
        val mp = MediaPlayer()
        mp.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
        try { afd.close() } catch (_: Throwable) {}
        attachListenersAndPrepare(context, mp)
    }

    private fun attachListenersAndPrepare(context: Context, mp: MediaPlayer) {
        mediaPlayer = mp
        mp.setOnPreparedListener { player ->
            _isBuffering.value = false
            _durationMs.value = player.duration.toLong().coerceAtLeast(1L)
            _currentPositionMs.value = 0L
            player.start()
            applySpeedToPlayer(_playbackSpeed.value)
            _isPlaying.value = true
            mainHandler.removeCallbacks(progressTicker)
            mainHandler.post(progressTicker)
            syncNotification(context, playing = true)
        }
        mp.setOnCompletionListener {
            mainHandler.removeCallbacks(progressTicker)
            _isPlaying.value = false
            _currentPositionMs.value = _durationMs.value
            if (autoAdvanceEnabled && currentPlaylistIndex + 1 < currentPlaylist.size) {
                val nextItem = currentPlaylist[currentPlaylistIndex + 1]
                playItem(context, nextItem, currentPlaylist, autoAdvance = true)
            } else {
                _playingItemId.value = null
                _isFullSessionMode.value = false
                try { AudioService.stopIfIdle(context) } catch (_: Throwable) {}
            }
        }
        mp.setOnErrorListener { _, _, _ ->
            _isBuffering.value = false
            _isPlaying.value = false
            _playingItemId.value = null
            _statusMessage.value = "تعذّر تشغيل الملف الصوتي"
            true
        }
        try {
            mp.prepareAsync()
        } catch (e: Throwable) {
            e.printStackTrace()
            _isBuffering.value = false
            _isPlaying.value = false
        }
    }

    private fun syncNotification(context: Context, playing: Boolean) {
        try {
            val dur = _durationMs.value.coerceAtLeast(1L)
            val pct = ((_currentPositionMs.value * 100L) / dur).toInt().coerceIn(0, 100)
            AudioService.startCustomPlayback(
                context = context,
                title = _currentTitle.value.ifBlank { "الأذكار الصوتية" },
                subtitle = _currentSubtitle.value.ifBlank { "صوت بشري حقيقي" },
                sourceBadge = "الأذكار الصوتية • صوت حقيقي 🎧",
                isPlaying = playing,
                progressPercent = pct,
                repeatLabel = if (autoAdvanceEnabled) "🔁 تلقائي" else "🎧 صوت حقيقي"
            )
        } catch (_: Throwable) {}
    }

    // ==================== REAL AUDIO SOURCE RESOLUTION & CACHING ====================

    private fun getCacheDir(context: Context): File {
        val dir = File(context.filesDir, "azkar_real_audio")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun resolveQuranicDhikrUrls(arabicText: String): Triple<String, List<String>, String>? {
        val norm = normalizeArabic(arabicText)
        return when {
            norm.contains("الله لا اله الا هو الحي القيوم") -> Triple(
                "quran_ayat_kursi_alafasy.mp3",
                listOf(
                    "https://everyayah.com/data/Alafasy_128kbps/002255.mp3",
                    "https://cdn.islamic.network/quran/audio/128/ar.alafasy/262.mp3"
                ),
                "الشيخ مشاري العفاسي • آية الكرسي"
            )
            norm.contains("قل هو الله احد") -> Triple(
                "quran_ikhlas_alafasy.mp3",
                listOf(
                    "https://server8.mp3quran.net/afs/112.mp3",
                    "https://download.quranicaudio.com/quran/mishaari_raashid_al_3afaasee/112.mp3"
                ),
                "الشيخ مشاري العفاسي • سورة الإخلاص"
            )
            norm.contains("قل اعوذ برب الفلق") -> Triple(
                "quran_falaq_alafasy.mp3",
                listOf(
                    "https://server8.mp3quran.net/afs/113.mp3",
                    "https://download.quranicaudio.com/quran/mishaari_raashid_al_3afaasee/113.mp3"
                ),
                "الشيخ مشاري العفاسي • سورة الفلق"
            )
            norm.contains("قل اعوذ برب الناس") -> Triple(
                "quran_nas_alafasy.mp3",
                listOf(
                    "https://server8.mp3quran.net/afs/114.mp3",
                    "https://download.quranicaudio.com/quran/mishaari_raashid_al_3afaasee/114.mp3"
                ),
                "الشيخ مشاري العفاسي • سورة الناس"
            )
            norm.contains("امن الرسول بما انزل اليه من ربه") -> Triple(
                "quran_baqarah_285_alafasy.mp3",
                listOf("https://everyayah.com/data/Alafasy_128kbps/002285.mp3"),
                "الشيخ مشاري العفاسي • خواتيم البقرة"
            )
            else -> null
        }
    }

    private fun resolveCategorySessionFile(
        context: Context,
        category: AzkarCategory,
        reciter: AzkarReciter
    ): File? {
        // 1. If Sheikh Mishary Alafasy session requested for Morning / Evening / Travel / Ruqyah,
        // dynamically resolve real MP3 filename via Internet Archive live metadata API!
        if (reciter == AzkarReciter.ALAFASY_SESSION) {
            when (category) {
                AzkarCategory.MORNING -> {
                    val f = resolveArchiveOrgMp3(
                        context = context,
                        itemId = "adkar_sabah_masae_safar",
                        cacheFileName = "alafasy_morning_session.mp3",
                        preferredKeywords = listOf("sabah", "صباح", "morning", "02")
                    )
                    if (f != null) return f
                }
                AzkarCategory.EVENING -> {
                    val f = resolveArchiveOrgMp3(
                        context = context,
                        itemId = "adkar_sabah_masae_safar",
                        cacheFileName = "alafasy_evening_session.mp3",
                        preferredKeywords = listOf("masaa", "masae", "مساء", "evening", "03")
                    )
                    if (f != null) return f
                }
                AzkarCategory.TRAVEL -> {
                    val f = resolveArchiveOrgMp3(
                        context = context,
                        itemId = "adkar_sabah_masae_safar",
                        cacheFileName = "alafasy_travel_session.mp3",
                        preferredKeywords = listOf("safar", "سفر", "travel", "04")
                    )
                    if (f != null) return f
                }
                AzkarCategory.HEALING_HEALTH -> {
                    val f = resolveArchiveOrgMp3(
                        context = context,
                        itemId = "al-ruqyah",
                        cacheFileName = "alafasy_ruqyah_session.mp3",
                        preferredKeywords = listOf("mishary", "fasy", "afasy", "ruqyah")
                    ) ?: resolveArchiveOrgMp3(
                        context = context,
                        itemId = "Ruqyah-By-Mishary-Al-Afaasy",
                        cacheFileName = "alafasy_ruqyah_session.mp3",
                        preferredKeywords = listOf("ruqyah", "mishary", ".mp3")
                    )
                    if (f != null) return f
                }
                else -> Unit
            }
        }

        // 2. Hisn al-Muslim complete chapter real recording (Sheikh Hamad Al-Durayhim)
        val entries = ensureHisnIndexLoaded(context)
        val chapterKeywords = when (category) {
            AzkarCategory.MORNING, AzkarCategory.EVENING -> listOf("الصباح والمساء")
            AzkarCategory.POST_PRAYER -> listOf("بعد السلام من الصلاه", "الصلاه")
            AzkarCategory.SLEEP -> listOf("النوم")
            AzkarCategory.TRAVEL -> listOf("السفر", "الركوب")
            AzkarCategory.HOME_MOSQUE -> listOf("المنزل", "المسجد")
            AzkarCategory.ISTIKHARA_NEEDS -> listOf("الاستخاره")
            AzkarCategory.RELIEF_ANXIETY -> listOf("الهم والحزن", "الكرب")
            AzkarCategory.HEALING_HEALTH -> listOf("المريض", "الرقيه")
            AzkarCategory.PROVISION_BLESSING -> listOf("الدين")
            AzkarCategory.ISTIGHFAR_TAWBAH -> listOf("الاستغفار", "التسبيح")
            else -> listOf("الصباح والمساء")
        }
        val matchedChapter = entries.firstOrNull { entry ->
            val normTitle = normalizeArabic(entry.chapterTitle)
            chapterKeywords.any { kw -> normTitle.contains(kw) } && entry.chapterAudioPath.isNotBlank()
        }
        if (matchedChapter != null) {
            val urls = buildHisnAudioMirrors(matchedChapter.chapterAudioPath, "")
            val safeFile = "hisn_chapter_${category.name.lowercase()}.mp3"
            return downloadWithFallback(context, safeFile, urls)
        }
        return null
    }

    private fun resolveArchiveOrgMp3(
        context: Context,
        itemId: String,
        cacheFileName: String,
        preferredKeywords: List<String>
    ): File? {
        val target = File(getCacheDir(context), cacheFileName)
        if (target.exists() && target.length() > 12_000L) {
            return target
        }
        val metaJson = fetchString("https://archive.org/metadata/$itemId", timeoutMs = 10_000) ?: return null
        return try {
            val root = JSONObject(metaJson)
            val filesArr = root.optJSONArray("files") ?: return null
            val mp3Names = mutableListOf<String>()
            for (i in 0 until filesArr.length()) {
                val obj = filesArr.optJSONObject(i) ?: continue
                val name = obj.optString("name", "")
                if (name.endsWith(".mp3", ignoreCase = true) && !name.contains("_64kb", ignoreCase = true)) {
                    mp3Names.add(name)
                }
            }
            if (mp3Names.isEmpty()) {
                for (i in 0 until filesArr.length()) {
                    val name = filesArr.optJSONObject(i)?.optString("name", "") ?: ""
                    if (name.endsWith(".mp3", ignoreCase = true)) mp3Names.add(name)
                }
            }
            val chosen = mp3Names.firstOrNull { fname ->
                val low = fname.lowercase()
                preferredKeywords.any { kw -> low.contains(kw.lowercase()) }
            } ?: mp3Names.firstOrNull() ?: return null

            val encodedPath = chosen.split("/").joinToString("/") { seg ->
                java.net.URLEncoder.encode(seg, "UTF-8").replace("+", "%20")
            }
            val directUrl = "https://archive.org/download/$itemId/$encodedPath"
            downloadWithFallback(context, cacheFileName, listOf(directUrl))
        } catch (_: Throwable) {
            null
        }
    }

    private fun ensureHisnIndexLoaded(context: Context): List<HisnEntry> {
        cachedHisnEntries?.let { if (it.isNotEmpty()) return it }

        val localIndexFile = File(getCacheDir(context), "hisn_adhkar_index_v1.json")
        var rawJson: String? = if (localIndexFile.exists() && localIndexFile.length() > 5_000L) {
            try { localIndexFile.readText() } catch (_: Throwable) { null }
        } else null

        if (rawJson.isNullOrBlank()) {
            val indexMirrors = listOf(
                "https://cdn.jsdelivr.net/gh/rn0x/Adhkar-json@main/adhkar.json",
                "https://raw.githubusercontent.com/rn0x/Adhkar-json/main/adhkar.json"
            )
            for (url in indexMirrors) {
                rawJson = fetchString(url, timeoutMs = 12_000)
                if (!rawJson.isNullOrBlank() && rawJson.trim().startsWith("[")) {
                    try { localIndexFile.writeText(rawJson) } catch (_: Throwable) {}
                    break
                }
            }
        }

        if (rawJson.isNullOrBlank()) return emptyList()

        val parsed = mutableListOf<HisnEntry>()
        try {
            val chapters = JSONArray(rawJson)
            for (i in 0 until chapters.length()) {
                val ch = chapters.optJSONObject(i) ?: continue
                val chTitle = ch.optString("category", "")
                val chAudio = ch.optString("audio", "")
                val arr = ch.optJSONArray("array") ?: continue
                for (j in 0 until arr.length()) {
                    val obj = arr.optJSONObject(j) ?: continue
                    val text = obj.optString("text", "")
                    val audio = obj.optString("audio", "")
                    val filename = obj.optString("filename", "")
                    if (text.isBlank() || audio.isBlank()) continue
                    val norm = normalizeArabic(text)
                    parsed.add(
                        HisnEntry(
                            chapterTitle = chTitle,
                            chapterAudioPath = chAudio,
                            normalizedText = norm,
                            tokens = tokenizeArabic(norm),
                            itemAudioPath = audio,
                            itemFilename = filename
                        )
                    )
                }
            }
        } catch (e: Throwable) {
            e.printStackTrace()
        }

        cachedHisnEntries = parsed
        return parsed
    }

    private fun findBestHisnMatch(item: AzkarItem, entries: List<HisnEntry>): HisnEntry? {
        if (entries.isEmpty()) return null
        val targetNorm = normalizeArabic(item.arabicText)
        val targetTokens = tokenizeArabic(targetNorm)
        if (targetTokens.isEmpty()) return null

        val targetPrefix = targetNorm.take(28)
        var bestEntry: HisnEntry? = null
        var bestScore = 0.0

        for (entry in entries) {
            if (entry.tokens.isEmpty()) continue
            var score = 0.0
            if (targetPrefix.length >= 16 && entry.normalizedText.contains(targetPrefix)) {
                score += 0.65
            }
            val intersection = targetTokens.count { it in entry.tokens }
            if (intersection > 0) {
                val overlap = intersection.toDouble() / minOf(targetTokens.size, entry.tokens.size).toDouble()
                val jaccard = intersection.toDouble() / (targetTokens.size + entry.tokens.size - intersection).toDouble()
                score += (overlap * 0.65) + (jaccard * 0.35)
            }
            // Mild boost if chapter aligns with morning/evening
            if (item.category == AzkarCategory.EVENING && entry.normalizedText.contains("امسينا")) {
                score += 0.12
            } else if (item.category == AzkarCategory.MORNING && entry.normalizedText.contains("اصبحنا")) {
                score += 0.12
            }

            if (score > bestScore) {
                bestScore = score
                bestEntry = entry
            }
        }
        return if (bestScore >= 0.42) bestEntry else null
    }

    private fun buildHisnAudioMirrors(audioPath: String, filename: String): List<String> {
        val cleanPath = audioPath.trim().removePrefix("/")
        val fileOnly = if (filename.isNotBlank()) {
            if (filename.endsWith(".mp3", ignoreCase = true)) filename else "$filename.mp3"
        } else {
            cleanPath.substringAfterLast("/")
        }
        return buildList {
            if (cleanPath.startsWith("http")) {
                add(cleanPath)
            } else {
                add("https://cdn.jsdelivr.net/gh/rn0x/Adhkar-json@main/$cleanPath")
                add("https://raw.githubusercontent.com/rn0x/Adhkar-json/main/$cleanPath")
            }
            if (fileOnly.isNotBlank()) {
                add("https://www.hisnmuslim.com/audio/ar/$fileOnly")
            }
        }.distinct()
    }

    private fun downloadWithFallback(context: Context, cacheFileName: String, urls: List<String>): File? {
        val target = File(getCacheDir(context), cacheFileName)
        if (target.exists() && target.length() > 2_000L) {
            return target
        }
        val tmp = File(getCacheDir(context), "$cacheFileName.tmp")
        for (rawUrl in urls) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(rawUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 20_000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "OmarIslamicApp/1.0")
                }
                if (conn.responseCode in 200..299) {
                    conn.inputStream.use { input ->
                        FileOutputStream(tmp).use { output ->
                            val buf = ByteArray(8192)
                            var total = 0L
                            while (true) {
                                val read = input.read(buf)
                                if (read == -1) break
                                output.write(buf, 0, read)
                                total += read
                            }
                            output.flush()
                            if (total > 2_000L) {
                                if (target.exists()) target.delete()
                                tmp.renameTo(target)
                                return target
                            }
                        }
                    }
                }
            } catch (_: Throwable) {
                try { if (tmp.exists()) tmp.delete() } catch (_: Throwable) {}
            } finally {
                try { conn?.disconnect() } catch (_: Throwable) {}
            }
        }
        return null
    }

    private fun fetchString(urlStr: String, timeoutMs: Int = 10_000): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "OmarIslamicApp/1.0")
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } else null
        } catch (_: Throwable) {
            null
        } finally {
            try { conn?.disconnect() } catch (_: Throwable) {}
        }
    }

    private fun normalizeArabic(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '\u064B'..'\u065F', '\u0670', '\u0640', '۞', '۩', '۝', 'ﷺ' -> continue
                'أ', 'إ', 'آ', 'ٱ' -> sb.append('ا')
                'ة' -> sb.append('ه')
                'ى' -> sb.append('ي')
                'ؤ' -> sb.append('و')
                'ئ' -> sb.append('ي')
                in '\u0621'..'\u064A', ' ' -> sb.append(ch)
                else -> sb.append(' ')
            }
        }
        return sb.toString().replace(Regex("\\s+"), " ").trim()
    }

    private fun tokenizeArabic(normalized: String): Set<String> {
        return normalized.split(" ")
            .asSequence()
            .filter { it.length >= 3 }
            .toSet()
    }
}
