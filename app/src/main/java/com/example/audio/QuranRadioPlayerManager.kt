package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import com.example.service.AudioService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class QuranRadioStation(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val category: String, // "general", "reciters", "tafseer"
    val streamUrl: String,
    val fallbackUrl: String = "https://backup.qurango.net/radio/mix",
    val badgeAr: String = "بث مباشر 24/7"
) {
    val nameAr: String get() = titleAr
}

object QuranRadioPlayerManager {

    val stations = listOf(
        QuranRadioStation(
            id = "cairo_general",
            titleAr = "إذاعة القرآن الكريم العامة",
            titleEn = "General Holy Quran Radio",
            subtitleAr = "تلاوات خاشعة منوعة على مدار الساعة",
            subtitleEn = "24/7 Continuous Quran Recitations",
            category = "general",
            streamUrl = "https://backup.qurango.net/radio/mix",
            badgeAr = "الأكثر استماعاً 🔴"
        ),
        QuranRadioStation(
            id = "makkah_haram",
            titleAr = "إذاعة تلاوات الحرمين الشريفين",
            titleEn = "Makkah & Madinah Haramain Radio",
            subtitleAr = "تلاوات أئمة المسجد الحرام والمسجد النبوي",
            subtitleEn = "Recitations by Imams of Makkah & Madinah",
            category = "general",
            streamUrl = "https://backup.qurango.net/radio/abdulrahman_alsudaes",
            badgeAr = "نفحات الحرمين 🕋"
        ),
        QuranRadioStation(
            id = "abdulbasit",
            titleAr = "إذاعة الشيخ عبد الباسط عبد الصمد",
            titleEn = "Sheikh AbdulBaset AbdulSamad Radio",
            subtitleAr = "المصحف المجود والمرتل بصوت صوت مكة",
            subtitleEn = "Mujawwad & Murattal Recitations",
            category = "reciters",
            streamUrl = "https://backup.qurango.net/radio/abdulbasit_abdulsamad_mojawwad",
            badgeAr = "تجويد خاشع 🎙️"
        ),
        QuranRadioStation(
            id = "minshawi",
            titleAr = "إذاعة الشيخ محمد صديق المنشاوي (مجود)",
            titleEn = "Sheikh Mohammed Siddiq Al-Minshawi (Mujawwad)",
            subtitleAr = "الصوت الباكي • المصحف المجود الخاشع",
            subtitleEn = "Heart-touching Mujawwad Recitations 24/7",
            category = "reciters",
            streamUrl = "https://backup.qurango.net/radio/mohammed_siddiq_alminshawi_mojawwad",
            badgeAr = "مجود خاشع 🎙️"
        ),
        QuranRadioStation(
            id = "minshawi_murattal",
            titleAr = "إذاعة الشيخ محمد صديق المنشاوي (مرتل)",
            titleEn = "Sheikh Mohammed Siddiq Al-Minshawi (Murattal)",
            subtitleAr = "المصحف المرتل الكامل بصوت الشيخ المنشاوي",
            subtitleEn = "Murattal Recitations 24/7",
            category = "reciters",
            streamUrl = "https://backup.qurango.net/radio/mohammed_siddiq_alminshawi",
            badgeAr = "الصوت الباكي 🕊️"
        ),
        QuranRadioStation(
            id = "husary",
            titleAr = "إذاعة الشيخ محمود خليل الحصري (المرتل والختمات)",
            titleEn = "Sheikh Mahmoud Khalil Al-Husary (Murattal)",
            subtitleAr = "شيخ عموم المقارئ المصرية • إتقان الأحكام والختمة الإذاعية",
            subtitleEn = "Master of Tajweed Rules",
            category = "reciters",
            streamUrl = "https://backup.qurango.net/radio/mahmoud_khalil_alhussary",
            badgeAr = "إتقان التجويد 📖"
        ),
        QuranRadioStation(
            id = "husary_mojawwad",
            titleAr = "إذاعة الشيخ محمود خليل الحصري (مجود)",
            titleEn = "Sheikh Mahmoud Khalil Al-Husary (Mujawwad)",
            subtitleAr = "المصحف المجود التاريخي بصوت الشيخ الحصري",
            subtitleEn = "Classic Mujawwad Recitations 24/7",
            category = "reciters",
            streamUrl = "https://backup.qurango.net/radio/mahmoud_khalil_alhussary_mojawwad",
            badgeAr = "المصحف المجود ✨"
        ),
        QuranRadioStation(
            id = "banna_mojawwad",
            titleAr = "إذاعة الشيخ محمود علي البنا (مجود)",
            titleEn = "Sheikh Mahmoud Ali Al-Banna (Mujawwad)",
            subtitleAr = "المصحف المجود العذب بصوت الشيخ محمود علي البنا",
            subtitleEn = "Authentic Mujawwad Recitations 24/7",
            category = "reciters",
            streamUrl = "https://backup.qurango.net/radio/mahmoud_ali__albanna_mojawwad",
            badgeAr = "تجويد أصيل 🌟"
        ),
        QuranRadioStation(
            id = "banna_murattal",
            titleAr = "إذاعة الشيخ محمود علي البنا (مرتل)",
            titleEn = "Sheikh Mahmoud Ali Al-Banna (Murattal)",
            subtitleAr = "تلاوات مرتلة هادئة على مدار الساعة",
            subtitleEn = "Serene Murattal Recitations 24/7",
            category = "reciters",
            streamUrl = "https://backup.qurango.net/radio/mahmoud_ali__albanna",
            badgeAr = "تلاوة هادئة 🌿"
        ),
        QuranRadioStation(
            id = "mustafa_ismail",
            titleAr = "إذاعة الشيخ مصطفى إسماعيل (مجود)",
            titleEn = "Sheikh Mustafa Ismail (Mujawwad)",
            subtitleAr = "روائع التلاوات المجودة لعميد دولة التلاوة",
            subtitleEn = "Masterpiece Mujawwad Recitations 24/7",
            category = "reciters",
            streamUrl = "https://backup.qurango.net/radio/mustafa_ismail",
            badgeAr = "روائع التجويد 👑"
        ),
        QuranRadioStation(
            id = "afasy",
            titleAr = "إذاعة الشيخ مشاري راشد العفاسي",
            titleEn = "Sheikh Mishary Rashid Alafasy",
            subtitleAr = "تلاوات مرتلة ندية على مدار الساعة",
            subtitleEn = "Melodious Quran Recitations",
            category = "reciters",
            streamUrl = "https://backup.qurango.net/radio/mishary_alafasi",
            badgeAr = "تلاوة ندية ✨"
        ),
        QuranRadioStation(
            id = "maher_muaiqly",
            titleAr = "إذاعة الشيخ ماهر المعيقلي",
            titleEn = "Sheikh Maher Al-Muaiqly Radio",
            subtitleAr = "إمام وخطيب المسجد الحرام بمكة المكرمة",
            subtitleEn = "Imam of the Grand Mosque in Makkah",
            category = "reciters",
            streamUrl = "https://backup.qurango.net/radio/maher",
            badgeAr = "إمام الحرم 🕋"
        ),
        QuranRadioStation(
            id = "yasser_dosari",
            titleAr = "إذاعة الشيخ ياسر الدوسري",
            titleEn = "Sheikh Yasser Al-Dosari Radio",
            subtitleAr = "تلاوات خاشعة من رحاب المسجد الحرام",
            subtitleEn = "Recitations from Masjid Al-Haram",
            category = "reciters",
            streamUrl = "https://backup.qurango.net/radio/yasser_aldosari",
            badgeAr = "خشوع وتدبر 🌙"
        ),
        QuranRadioStation(
            id = "tafseer_radio",
            titleAr = "إذاعة التفسير الميسر وعلوم القرآن",
            titleEn = "Quran Tafseer & Reflections Radio",
            subtitleAr = "تفسير الآيات ومعاني الكلمات على مدار الساعة",
            subtitleEn = "Continuous Quranic Exegesis & Meanings",
            category = "tafseer",
            streamUrl = "https://backup.qurango.net/radio/tafseer",
            badgeAr = "تدبر وتفسير 📚"
        ),
        QuranRadioStation(
            id = "ruqyah_sakina",
            titleAr = "إذاعة الرقية الشرعية وآيات السكينة",
            titleEn = "Ruqyah & Verses of Tranquility Radio",
            subtitleAr = "آيات الشفاء والسكينة والتحصين من القرآن الكريم",
            subtitleEn = "Verses of Healing, Peace & Protection",
            category = "tafseer",
            streamUrl = "https://backup.qurango.net/radio/roqiah",
            badgeAr = "شفاء وسكينة 🛡️"
        ),
        QuranRadioStation(
            id = "fatwa_radio",
            titleAr = "إذاعة الفتاوى والأحكام الشرعية",
            titleEn = "Islamic Fatwas & Fiqh Radio",
            subtitleAr = "إجابات فقهية ودروس علمية نافعة",
            subtitleEn = "Fiqh Rulings & Islamic Knowledge",
            category = "tafseer",
            streamUrl = "https://backup.qurango.net/radio/fatwa",
            badgeAr = "فقه وعلم ⚖️"
        )
    )

    private var mediaPlayer: MediaPlayer? = null
    private var wifiLock: android.net.wifi.WifiManager.WifiLock? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var sleepTimerRunnable: Runnable? = null
    private var reconnectRunnable: Runnable? = null
    private var reconnectAttempts = 0
    private var userExplicitlyStopped = false

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isBuffering = MutableStateFlow(false)
    val isBuffering: StateFlow<Boolean> = _isBuffering.asStateFlow()

    private val _currentStation = MutableStateFlow<QuranRadioStation?>(null)
    val currentStation: StateFlow<QuranRadioStation?> = _currentStation.asStateFlow()

    private val _volume = MutableStateFlow(1.0f)
    val volume: StateFlow<Float> = _volume.asStateFlow()

    private val _sleepTimerMinutesRemaining = MutableStateFlow(0)
    val sleepTimerMinutesRemaining: StateFlow<Int> = _sleepTimerMinutesRemaining.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _favoriteStationIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteStationIds: StateFlow<Set<String>> = _favoriteStationIds.asStateFlow()

    private var favoritesLoaded = false

    fun ensureFavoritesLoaded(context: Context) {
        if (favoritesLoaded) return
        favoritesLoaded = true
        try {
            val prefs = com.example.util.DirectBootStorage.getSharedPreferences(context.applicationContext, "quran_radio_prefs")
            _favoriteStationIds.value = prefs.getStringSet("favorite_station_ids", emptySet())?.toSet() ?: emptySet()
        } catch (_: Throwable) {}
    }

    fun toggleFavorite(context: Context, stationId: String): Boolean {
        ensureFavoritesLoaded(context)
        val current = _favoriteStationIds.value.toMutableSet()
        val added = if (current.contains(stationId)) {
            current.remove(stationId)
            false
        } else {
            current.add(stationId)
            true
        }
        _favoriteStationIds.value = current
        try {
            com.example.util.DirectBootStorage.getSharedPreferences(context.applicationContext, "quran_radio_prefs")
                .edit()
                .putStringSet("favorite_station_ids", current)
                .apply()
        } catch (_: Throwable) {}
        return added
    }

    private fun isArabicLocale(context: Context): Boolean {
        return try {
            com.example.data.SettingsDataStore(context.applicationContext).loadSettings().language ==
                com.example.model.AppLanguage.ARABIC
        } catch (_: Throwable) {
            true
        }
    }

    private fun acquireWifiLock(context: Context) {
        try {
            if (wifiLock == null) {
                val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? android.net.wifi.WifiManager
                @Suppress("DEPRECATION")
                val mode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    android.net.wifi.WifiManager.WIFI_MODE_FULL_LOW_LATENCY
                } else {
                    android.net.wifi.WifiManager.WIFI_MODE_FULL_HIGH_PERF
                }
                wifiLock = wm?.createWifiLock(mode, "OmarApp:QuranRadioWifiLock")?.apply {
                    setReferenceCounted(false)
                }
            }
            if (wifiLock?.isHeld == false) {
                wifiLock?.acquire()
            }
        } catch (_: Throwable) {}
    }

    private fun releaseWifiLock() {
        try {
            if (wifiLock?.isHeld == true) {
                wifiLock?.release()
            }
        } catch (_: Throwable) {}
    }

    private fun scheduleReconnect(context: Context, station: QuranRadioStation, useFallbackNow: Boolean) {
        if (userExplicitlyStopped || reconnectAttempts >= 2) {
            _isBuffering.value = false
            _isPlaying.value = false
            val isAr = isArabicLocale(context)
            _errorMessage.value = if (isAr) {
                "تعذر الاتصال بالبث المباشر، يرجى التحقق من اتصال الإنترنت"
            } else {
                "Unable to connect to live stream. Please check your internet connection."
            }
            return
        }
        reconnectAttempts++
        val appCtx = context.applicationContext
        _isBuffering.value = true
        _isPlaying.value = false
        val isAr = isArabicLocale(appCtx)
        _errorMessage.value = if (isAr) {
            "انقطع البث مؤقتاً — جاري إعادة الاتصال ($reconnectAttempts/2)..."
        } else {
            "Stream interrupted — reconnecting ($reconnectAttempts/2)..."
        }
        reconnectRunnable?.let { mainHandler.removeCallbacks(it) }
        val r = Runnable {
            if (!userExplicitlyStopped && _currentStation.value?.id == station.id) {
                playStation(appCtx, station, useFallback = useFallbackNow, resetReconnectCounter = false)
            }
        }
        reconnectRunnable = r
        mainHandler.postDelayed(r, 2200L)
    }

    fun playStation(
        context: Context,
        station: QuranRadioStation,
        useFallback: Boolean = false,
        resetReconnectCounter: Boolean = true
    ) {
        val appCtx = context.applicationContext
        val isAr = isArabicLocale(appCtx)
        userExplicitlyStopped = false
        if (resetReconnectCounter) {
            reconnectAttempts = 0
        }
        reconnectRunnable?.let { mainHandler.removeCallbacks(it) }
        try {
            // Stop other audio managers to prevent audio overlap
            try { QuranSurahAudioManager.stopPlaybackOnly() } catch (_: Throwable) {}
            try { QuranMushafAudioManager.stopPlayback() } catch (_: Throwable) {}
            try { RealAzkarAudioManager.stopPlaybackOnly() } catch (_: Throwable) {}
            try { AudioSynthService.stopSound() } catch (_: Throwable) {}

            releaseMediaPlayerOnly()
            acquireWifiLock(appCtx)
            _currentStation.value = station
            _isBuffering.value = true
            _isPlaying.value = false
            _errorMessage.value = null

            val targetUrl = if (useFallback) station.fallbackUrl else station.streamUrl

            val mp = MediaPlayer().apply {
                setWakeMode(appCtx, android.os.PowerManager.PARTIAL_WAKE_LOCK)
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                QuranSurahAudioManager.setMediaDataSourceCompat(appCtx, this, targetUrl)
                setOnPreparedListener { player ->
                    if (userExplicitlyStopped) {
                        try { player.release() } catch (_: Throwable) {}
                        return@setOnPreparedListener
                    }
                    reconnectAttempts = 0
                    _errorMessage.value = null
                    _isBuffering.value = false
                    _isPlaying.value = true
                    val v = _volume.value
                    player.setVolume(v, v)
                    player.start()
                    AudioService.startCustomPlayback(
                        context = appCtx,
                        title = if (isAr) station.titleAr else station.titleEn,
                        subtitle = if (isAr) station.subtitleAr else station.subtitleEn,
                        sourceBadge = if (isAr) "إذاعة القرآن المباشرة • LIVE" else "Live Quran Radio • 24/7",
                        isPlaying = true,
                        progressPercent = 100,
                        repeatLabel = if (isAr) "📡 مباشر" else "📡 LIVE"
                    )
                }
                setOnErrorListener { _, _, _ ->
                    if (!userExplicitlyStopped) {
                        if (!useFallback && station.fallbackUrl != station.streamUrl && reconnectAttempts == 0) {
                            reconnectAttempts = 1
                            playStation(appCtx, station, useFallback = true, resetReconnectCounter = false)
                        } else {
                            scheduleReconnect(appCtx, station, useFallbackNow = true)
                        }
                    }
                    true
                }
                setOnCompletionListener {
                    if (!userExplicitlyStopped) {
                        scheduleReconnect(appCtx, station, useFallbackNow = useFallback)
                    } else {
                        _isPlaying.value = false
                        _isBuffering.value = false
                    }
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            e.printStackTrace()
            releaseWifiLock()
            _isBuffering.value = false
            _isPlaying.value = false
            _errorMessage.value = if (isAr) {
                "تعذر تشغيل البث المباشر: ${e.localizedMessage ?: ""}"
            } else {
                "Unable to start live stream: ${e.localizedMessage ?: ""}"
            }
        }
    }

    fun pause(context: Context) {
        val appCtx = context.applicationContext
        val current = _currentStation.value ?: return
        val isAr = isArabicLocale(appCtx)
        reconnectRunnable?.let { mainHandler.removeCallbacks(it) }
        try {
            mediaPlayer?.pause()
        } catch (_: Throwable) {}
        releaseWifiLock()
        _isPlaying.value = false
        _isBuffering.value = false
        AudioService.startCustomPlayback(
            context = appCtx,
            title = if (isAr) current.titleAr else current.titleEn,
            subtitle = if (isAr) current.subtitleAr else current.subtitleEn,
            sourceBadge = if (isAr) "إذاعة القرآن المباشرة • متوقفة مؤقتاً" else "Live Quran Radio • Paused",
            isPlaying = false,
            progressPercent = 100,
            repeatLabel = if (isAr) "📡 مباشر" else "📡 LIVE"
        )
    }

    fun resume(context: Context) {
        val appCtx = context.applicationContext
        val current = _currentStation.value ?: stations.first()
        val isAr = isArabicLocale(appCtx)
        val mp = mediaPlayer
        userExplicitlyStopped = false
        if (mp != null && !_isBuffering.value) {
            try {
                try { QuranSurahAudioManager.stopPlaybackOnly() } catch (_: Throwable) {}
                try { QuranMushafAudioManager.stopPlayback() } catch (_: Throwable) {}
                try { RealAzkarAudioManager.stopPlaybackOnly() } catch (_: Throwable) {}
                try { AudioSynthService.stopSound() } catch (_: Throwable) {}
                acquireWifiLock(appCtx)
                mp.start()
                _isPlaying.value = true
                AudioService.startCustomPlayback(
                    context = appCtx,
                    title = if (isAr) current.titleAr else current.titleEn,
                    subtitle = if (isAr) current.subtitleAr else current.subtitleEn,
                    sourceBadge = if (isAr) "إذاعة القرآن المباشرة • LIVE" else "Live Quran Radio • 24/7",
                    isPlaying = true,
                    progressPercent = 100,
                    repeatLabel = if (isAr) "📡 مباشر" else "📡 LIVE"
                )
                return
            } catch (_: Throwable) {}
        }
        playStation(appCtx, current)
    }

    fun togglePlayPause(context: Context, station: QuranRadioStation? = null) {
        val current = station ?: _currentStation.value ?: stations.first()
        val mp = mediaPlayer
        if (mp != null && _isPlaying.value && _currentStation.value?.id == current.id) {
            pause(context)
        } else if (mp != null && !_isBuffering.value && _currentStation.value?.id == current.id) {
            resume(context)
        } else {
            playStation(context, current)
        }
    }

    fun nextStation(context: Context) {
        val current = _currentStation.value
        val idx = stations.indexOfFirst { it.id == current?.id }
        val nextIdx = if (idx in 0 until stations.lastIndex) idx + 1 else 0
        playStation(context, stations[nextIdx])
    }

    fun previousStation(context: Context) {
        val current = _currentStation.value
        val idx = stations.indexOfFirst { it.id == current?.id }
        val prevIdx = if (idx > 0) idx - 1 else stations.lastIndex
        playStation(context, stations[prevIdx])
    }

    fun setVolume(newVol: Float) {
        val clamped = newVol.coerceIn(0f, 1f)
        _volume.value = clamped
        try {
            mediaPlayer?.setVolume(clamped, clamped)
        } catch (_: Throwable) {}
    }

    fun setSleepTimer(minutes: Int) {
        sleepTimerRunnable?.let { mainHandler.removeCallbacks(it) }
        _sleepTimerMinutesRemaining.value = minutes.coerceAtLeast(0)
        if (minutes <= 0) return

        val tickRunnable = object : Runnable {
            override fun run() {
                val rem = _sleepTimerMinutesRemaining.value - 1
                if (rem <= 0) {
                    _sleepTimerMinutesRemaining.value = 0
                    stop()
                } else {
                    _sleepTimerMinutesRemaining.value = rem
                    mainHandler.postDelayed(this, 60_000L)
                }
            }
        }
        sleepTimerRunnable = tickRunnable
        mainHandler.postDelayed(tickRunnable, 60_000L)
    }

    private fun releaseMediaPlayerOnly() {
        try {
            mediaPlayer?.stop()
        } catch (_: Throwable) {}
        try {
            mediaPlayer?.release()
        } catch (_: Throwable) {}
        mediaPlayer = null
    }

    fun stop() {
        userExplicitlyStopped = true
        reconnectAttempts = 0
        reconnectRunnable?.let { mainHandler.removeCallbacks(it) }
        sleepTimerRunnable?.let { mainHandler.removeCallbacks(it) }
        _sleepTimerMinutesRemaining.value = 0
        releaseMediaPlayerOnly()
        releaseWifiLock()
        _isPlaying.value = false
        _isBuffering.value = false
        _currentStation.value = null
        _errorMessage.value = null
    }
}
