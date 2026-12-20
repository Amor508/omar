package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.core.content.ContextCompat
import com.example.util.DirectBootStorage
import com.example.util.HifzVoiceAndReviewHelper
import com.example.util.MutashabihatDatabase
import com.example.util.RecitationEvaluation
import com.example.util.ReviewQuality
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuranOfflineRepository
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.ui.theme.UthmaniFontFamily
import com.example.util.HapticHelper
import kotlinx.coroutines.launch
import java.util.Locale

enum class HifzMaskMode(val titleAr: String, val titleEn: String) {
    FULL_VISIBLE("إظهار كامل 📖", "Full Text 📖"),
    HALF_MASKED("إخفاء نصف الكلمات 🧩", "Hide Half Words 🧩"),
    FIRST_WORD_ONLY("تسميع (أول كلمة فقط) 🎯", "First Word Only 🎯")
}

data class HifzReciterOption(
    val id: String,
    val nameAr: String,
    val everyAyahFolder: String,
    val serverBaseUrl: String? = null,
    val mp3QuranTimingReadId: Int? = null
)

private val hifzReciters = listOf(
    HifzReciterOption("husary", "محمود خليل الحصري (المرتل - الختمة الأولى)", "Husary_128kbps"),
    HifzReciterOption("husary_khatmah2", "محمود خليل الحصري (الختمة الثانية)", "Husary_Muallim_128kbps"),
    HifzReciterOption("husary_mojawwad", "محمود خليل الحصري (مجود)", "Husary_128kbps_Mujawwad"),
    HifzReciterOption("minshawi", "محمد صديق المنشاوي (مرتل)", "Minshawy_Murattal_128kbps"),
    HifzReciterOption("minshawi_mojawwad", "محمد صديق المنشاوي (مجود)", "Minshawy_Mujawwad_192kbps"),
    HifzReciterOption(
        id = "banna_mojawwad",
        nameAr = "محمود علي البنا (مجود)",
        everyAyahFolder = "banna_mojawwad_timed",
        serverBaseUrl = "https://cdn.mp3quran.net/audio/mahmoud-banna/r2/",
        mp3QuranTimingReadId = 122
    ),
    HifzReciterOption("banna_murattal", "محمود علي البنا (مرتل)", "mahmoud_ali_al_banna_32kbps"),
    HifzReciterOption(
        id = "mustafa_ismail_mojawwad",
        nameAr = "مصطفى إسماعيل (مجود)",
        everyAyahFolder = "mustafa_ismail_mojawwad_timed",
        serverBaseUrl = "https://cdn.mp3quran.net/audio/mustafa-ismail/r2/",
        mp3QuranTimingReadId = 288
    ),
    HifzReciterOption("mustafa_ismail_murattal", "مصطفى إسماعيل (مرتل)", "Mustafa_Ismail_48kbps"),
    HifzReciterOption("abdulbasit", "عبد الباسط عبد الصمد (مرتل)", "Abdul_Basit_Murattal_192kbps"),
    HifzReciterOption("abdulbasit_mojawwad", "عبد الباسط عبد الصمد (مجود)", "Abdul_Basit_Mujawwad_128kbps"),
    HifzReciterOption("afasy", "مشاري راشد العفاسي", "Alafasy_128kbps"),
    HifzReciterOption("hudhaify", "علي بن عبد الرحمن الحذيفي", "Hudhaify_128kbps")
)

@Composable
fun QuranMemorizerScreen(
    settings: AppSettings,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val localView = androidx.compose.ui.platform.LocalView.current
    val isArabic = settings.language == AppLanguage.ARABIC
    val prefs = remember { DirectBootStorage.getSharedPreferences(context, "quran_memorizer_prefs") }
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()

    DisposableEffect(localView) {
        val prev = localView.keepScreenOn
        localView.keepScreenOn = true
        var ctx = context
        while (ctx is android.content.ContextWrapper) {
            if (ctx is android.app.Activity) break
            ctx = ctx.baseContext
        }
        val activity = ctx as? android.app.Activity
        activity?.window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            localView.keepScreenOn = prev
            activity?.window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val allSurahs = remember { QuranOfflineRepository.getAllSurahsMeta() }
    var selectedSurahNumber by remember { mutableIntStateOf(prefs.getInt("last_surah", 78)) } // Default An-Naba (Juz Amma)
    var currentSurahData by remember { mutableStateOf<QuranSurah?>(null) }

    var startAyah by remember { mutableIntStateOf(1) }
    var endAyah by remember { mutableIntStateOf(10) }

    var repeatPerAyah by remember { mutableIntStateOf(prefs.getInt("repeat_per_ayah", 3)) }
    var repeatRangeCount by remember { mutableIntStateOf(prefs.getInt("repeat_range_count", 2)) }
    var selectedReciter by remember { mutableStateOf(hifzReciters.first()) }
    var maskMode by remember { mutableStateOf(HifzMaskMode.FULL_VISIBLE) }
    val savedReadingPrefs = remember(context) { QuranOfflineRepository.loadReadingPreferences(context) }
    var useUthmaniFont by remember {
        mutableStateOf(
            if (prefs.contains("use_uthmani_font")) {
                prefs.getBoolean("use_uthmani_font", true)
            } else {
                savedReadingPrefs.fontKey == "uthmani"
            }
        )
    }

    val revealedAyahs = remember { mutableStateListOf<Int>() }
    val expandedMutashabihaAyahs = remember { mutableStateListOf<Int>() }
    val memorizedAyahKeys = remember {
        val saved = prefs.getStringSet("memorized_ayahs", emptySet()) ?: emptySet()
        mutableStateListOf<String>().apply { addAll(saved) }
    }

    var showSurahDropdown by remember { mutableStateOf(false) }
    var showReciterDropdown by remember { mutableStateOf(false) }
    var showReviewQueue by remember { mutableStateOf(false) }

    // Spaced-Repetition Review & Voice Recitation Check State
    var reviewStatus by remember(selectedSurahNumber) {
        mutableStateOf(HifzVoiceAndReviewHelper.getSurahReviewStatus(context, selectedSurahNumber))
    }
    var isVoiceListening by remember { mutableStateOf(false) }
    var voiceTargetAyah by remember { mutableIntStateOf(-1) }
    var lastEvaluation by remember { mutableStateOf<RecitationEvaluation?>(null) }
    var pendingVoiceAyah by remember { mutableIntStateOf(-1) }
    val speechRecognizerHolder = remember { arrayOfNulls<SpeechRecognizer>(1) }

    fun stopVoiceRecitation() {
        isVoiceListening = false
        try {
            speechRecognizerHolder[0]?.stopListening()
            speechRecognizerHolder[0]?.destroy()
        } catch (_: Throwable) {}
        speechRecognizerHolder[0] = null
    }

    fun startVoiceRecitationForAyah(ayahNum: Int, expectedVerse: String) {
        stopVoiceRecitation()
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            Toast.makeText(
                context,
                if (isArabic) "التعرف الصوتي غير متاح على هذا الجهاز حالياً" else "Speech recognition unavailable on this device",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        voiceTargetAyah = ayahNum
        lastEvaluation = null
        isVoiceListening = true
        try {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            speechRecognizerHolder[0] = recognizer
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    isVoiceListening = false
                }
                override fun onError(error: Int) {
                    isVoiceListening = false
                    Toast.makeText(
                        context,
                        if (isArabic) "لم يتم التقاط الصوت بوضوح، حاول مرة أخرى" else "Could not hear recitation clearly, try again",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                override fun onResults(results: Bundle?) {
                    isVoiceListening = false
                    val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    if (spoken.isNotBlank()) {
                        val eval = HifzVoiceAndReviewHelper.evaluateRecitationAccuracy(expectedVerse, spoken)
                        lastEvaluation = eval
                        if (eval.accuracyPercent >= 80) {
                            val key = "${selectedSurahNumber}_$ayahNum"
                            if (!memorizedAyahKeys.contains(key)) {
                                memorizedAyahKeys.add(key)
                                prefs.edit().putStringSet("memorized_ayahs", memorizedAyahKeys.toSet()).apply()
                            }
                            HapticHelper.performLightImpact(context)
                        }
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ar-SA")
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            recognizer.startListening(intent)
        } catch (_: Throwable) {
            isVoiceListening = false
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && pendingVoiceAyah > 0) {
            val verse = currentSurahData?.verses?.getOrNull(pendingVoiceAyah - 1)
            if (verse != null) {
                startVoiceRecitationForAyah(pendingVoiceAyah, verse)
            }
        } else if (!granted) {
            Toast.makeText(
                context,
                if (isArabic) "يتطلب التسميع الصوتي إذن الميكروفون" else "Microphone permission is required for voice check",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun triggerVoiceTest(ayahNum: Int, expectedVerse: String) {
        if (isVoiceListening && voiceTargetAyah == ayahNum) {
            stopVoiceRecitation()
            return
        }
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            startVoiceRecitationForAyah(ayahNum, expectedVerse)
        } else {
            pendingVoiceAyah = ayahNum
            micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Audio playback state for Hifz Loop
    var isLoopPlaying by remember { mutableStateOf(false) }
    var isBufferingAudio by remember { mutableStateOf(false) }
    var activePlayingAyah by remember { mutableIntStateOf(1) }
    var currentAyahIteration by remember { mutableIntStateOf(1) }
    var currentRangeIteration by remember { mutableIntStateOf(1) }

    val mediaPlayerHolder = remember { arrayOfNulls<MediaPlayer>(1) }
    val timedWatcherJobHolder = remember { arrayOfNulls<kotlinx.coroutines.Job>(1) }
    val preparedTimedKeyHolder = remember { arrayOfNulls<String>(1) }
    var isMemorizerDisposed by remember { mutableStateOf(false) }

    fun stopHifzPlayback() {
        isLoopPlaying = false
        isBufferingAudio = false
        timedWatcherJobHolder[0]?.cancel()
        timedWatcherJobHolder[0] = null
        preparedTimedKeyHolder[0] = null
        try {
            mediaPlayerHolder[0]?.stop()
        } catch (_: Throwable) {}
        try {
            mediaPlayerHolder[0]?.release()
        } catch (_: Throwable) {}
        mediaPlayerHolder[0] = null
    }

    fun advanceHifzStep(surahNum: Int, ayahNum: Int, ayahRep: Int, rangeRep: Int, playStepFn: (Int, Int, Int, Int) -> Unit) {
        if (!isLoopPlaying) return
        if (ayahRep < repeatPerAyah) {
            playStepFn(surahNum, ayahNum, ayahRep + 1, rangeRep)
        } else if (ayahNum < endAyah) {
            playStepFn(surahNum, ayahNum + 1, 1, rangeRep)
        } else if (rangeRep < repeatRangeCount) {
            playStepFn(surahNum, startAyah, 1, rangeRep + 1)
        } else {
            stopHifzPlayback()
        }
    }

    fun playHifzAyahStep(surahNum: Int, ayahNum: Int, ayahRep: Int, rangeRep: Int) {
        if (isMemorizerDisposed) return
        try { com.example.audio.QuranRadioPlayerManager.stop() } catch (_: Throwable) {}
        try { com.example.audio.QuranSurahAudioManager.stopPlaybackOnly() } catch (_: Throwable) {}
        try { com.example.audio.QuranMushafAudioManager.stopPlayback() } catch (_: Throwable) {}
        try { com.example.audio.RealAzkarAudioManager.stopPlaybackOnly() } catch (_: Throwable) {}
        try { com.example.audio.AudioSynthService.stopSound() } catch (_: Throwable) {}

        timedWatcherJobHolder[0]?.cancel()
        timedWatcherJobHolder[0] = null

        activePlayingAyah = ayahNum
        currentAyahIteration = ayahRep
        currentRangeIteration = rangeRep
        isLoopPlaying = true

        val readId = selectedReciter.mp3QuranTimingReadId
        val baseUrl = selectedReciter.serverBaseUrl
        if (readId != null && baseUrl != null) {
            val targetKey = "${selectedReciter.id}_$surahNum"
            val canReuse = mediaPlayerHolder[0] != null && preparedTimedKeyHolder[0] == targetKey
            if (!canReuse) {
                isBufferingAudio = true
                try {
                    mediaPlayerHolder[0]?.release()
                } catch (_: Throwable) {}
                mediaPlayerHolder[0] = null
                preparedTimedKeyHolder[0] = null
            }

            timedWatcherJobHolder[0] = coroutineScope.launch {
                val win = com.example.audio.Mp3QuranTimedAyahHelper.getAyahWindow(context, readId, surahNum, ayahNum)
                val startMs = win?.startTimeMs ?: 0
                val endMs = win?.endTimeMs ?: 0

                suspend fun watchUntilEnd(mp: MediaPlayer, winEndMs: Int, winStartMs: Int) {
                    while (isLoopPlaying && winEndMs > winStartMs) {
                        val pos = try {
                            if (mp.isPlaying) mp.currentPosition else winStartMs
                        } catch (_: Throwable) {
                            winStartMs
                        }
                        if (pos >= winEndMs - 75) {
                            try {
                                mp.pause()
                            } catch (_: Throwable) {}
                            advanceHifzStep(surahNum, ayahNum, ayahRep, rangeRep, ::playHifzAyahStep)
                            return
                        }
                        kotlinx.coroutines.delay(75L)
                    }
                }

                if (isMemorizerDisposed || !isLoopPlaying) return@launch
                val reusedMp = mediaPlayerHolder[0]
                if (canReuse && reusedMp != null) {
                    isBufferingAudio = false
                    try {
                        reusedMp.seekTo(startMs)
                        reusedMp.start()
                    } catch (_: Throwable) {}
                    watchUntilEnd(reusedMp, endMs, startMs)
                    return@launch
                }

                val offlineFile = com.example.audio.QuranSurahAudioManager.getOfflineSurahFile(context, selectedReciter.id, surahNum)
                val sStr = String.format(Locale.US, "%03d", surahNum)
                val dataSource = com.example.audio.QuranSurahAudioManager.resolveWorkingStreamOrCached(
                    candidates = listOf("${baseUrl}$sStr.mp3"),
                    destinationFile = offlineFile,
                    minBytes = 20480L,
                    cacheInBackground = false
                )
                if (isMemorizerDisposed || dataSource == null) {
                    stopHifzPlayback()
                    return@launch
                }

                val mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    com.example.audio.QuranSurahAudioManager.setMediaDataSourceCompat(context, this, dataSource)
                    setOnPreparedListener { player ->
                        if (!isLoopPlaying) {
                            try { player.release() } catch (_: Throwable) {}
                            return@setOnPreparedListener
                        }
                        preparedTimedKeyHolder[0] = targetKey
                        isBufferingAudio = false
                        try {
                            if (startMs > 0) player.seekTo(startMs)
                            player.start()
                        } catch (_: Throwable) {}
                        timedWatcherJobHolder[0] = coroutineScope.launch {
                            watchUntilEnd(player, endMs, startMs)
                        }
                    }
                    setOnCompletionListener {
                        if (!isLoopPlaying) return@setOnCompletionListener
                        advanceHifzStep(surahNum, ayahNum, ayahRep, rangeRep, ::playHifzAyahStep)
                    }
                    setOnErrorListener { _, _, _ ->
                        stopHifzPlayback()
                        true
                    }
                    prepareAsync()
                }
                mediaPlayerHolder[0] = mp
            }
            return
        }

        try {
            mediaPlayerHolder[0]?.release()
        } catch (_: Throwable) {}
        mediaPlayerHolder[0] = null
        preparedTimedKeyHolder[0] = null
        isBufferingAudio = true

        val sStr = String.format(Locale.US, "%03d", surahNum)
        val aStr = String.format(Locale.US, "%03d", ayahNum)
        val url = "https://everyayah.com/data/${selectedReciter.everyAyahFolder}/$sStr$aStr.mp3"

        val mp = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            com.example.audio.QuranSurahAudioManager.setMediaDataSourceCompat(context, this, url)
            setOnPreparedListener { player ->
                if (!isLoopPlaying) {
                    try { player.release() } catch (_: Throwable) {}
                    return@setOnPreparedListener
                }
                isBufferingAudio = false
                player.start()
            }
            setOnCompletionListener {
                if (!isLoopPlaying) return@setOnCompletionListener
                advanceHifzStep(surahNum, ayahNum, ayahRep, rangeRep, ::playHifzAyahStep)
            }
            setOnErrorListener { _, _, _ ->
                stopHifzPlayback()
                true
            }
            prepareAsync()
        }
        mediaPlayerHolder[0] = mp
    }

    androidx.activity.compose.BackHandler {
        isMemorizerDisposed = true
        stopHifzPlayback()
        stopVoiceRecitation()
        onBack()
    }

    DisposableEffect(Unit) {
        onDispose {
            isMemorizerDisposed = true
            stopHifzPlayback()
            stopVoiceRecitation()
        }
    }

    LaunchedEffect(selectedSurahNumber) {
        stopHifzPlayback()
        revealedAyahs.clear()
        val loaded = QuranOfflineRepository.getSurah(context, selectedSurahNumber)
        currentSurahData = loaded
        val total = loaded?.verses?.size ?: 7
        startAyah = 1
        endAyah = total.coerceAtMost(10)
        prefs.edit().putInt("last_surah", selectedSurahNumber).apply()
    }

    fun toggleAyahMemorized(surahNum: Int, ayahNum: Int) {
        val key = "${surahNum}_$ayahNum"
        if (memorizedAyahKeys.contains(key)) {
            memorizedAyahKeys.remove(key)
        } else {
            memorizedAyahKeys.add(key)
        }
        prefs.edit().putStringSet("memorized_ayahs", memorizedAyahKeys.toSet()).apply()
        HapticHelper.performLightImpact(context)
    }

    fun formatMaskedVerse(verseText: String, ayahNum: Int): String {
        if (maskMode == HifzMaskMode.FULL_VISIBLE || revealedAyahs.contains(ayahNum)) {
            return verseText
        }
        val words = verseText.split(" ").filter { it.isNotBlank() }
        if (words.size <= 1) return verseText
        return when (maskMode) {
            HifzMaskMode.HALF_MASKED -> {
                words.mapIndexed { idx, w ->
                    if (idx == 0 || idx % 2 == 0) w else "••••"
                }.joinToString(" ")
            }
            HifzMaskMode.FIRST_WORD_ONLY -> {
                val firstTwo = words.take(2).joinToString(" ")
                "$firstTwo  • • • • • • •  (اضغط للتسميع والكشف)"
            }
            else -> verseText
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Surface(
            color = Color(0xFF0A1F38),
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        stopHifzPlayback()
                        onBack()
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = GoldAccentLight
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isArabic) "مُحفّظ القرآن الكريم وتكرار الآيات 📖" else "Quran Memorizer & Hifz Loop 📖",
                        color = Color.White,
                        fontSize = 17.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = CairoFontFamily
                    )
                    Text(
                        text = if (isArabic) "تحديد نطاق الآيات • التكرار الآلي • إخفاء الكلمات للتسميع" else "Ayah Range Loop • Word Masking Self-Test",
                        color = GoldAccentLight.copy(alpha = 0.85f),
                        fontSize = 11.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(GoldAccent.copy(alpha = 0.18f))
                        .border(1.dp, GoldAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Repeat,
                        contentDescription = null,
                        tint = GoldAccentLight,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        val surah = currentSurahData
        val totalVerses = surah?.verses?.size ?: 1

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Control Panel Card (Surah, Range, Reciter, Repeat Counts)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.6f)),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF0B2545), Color(0xFF134B6E))
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Surah + Reciter Pickers
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedButton(
                                    onClick = { showSurahDropdown = true },
                                    border = BorderStroke(1.dp, GoldAccent),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "سورة ${surah?.nameAr ?: "..."} (${selectedSurahNumber})",
                                        color = GoldAccentLight,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    )
                                }
                                DropdownMenu(
                                    expanded = showSurahDropdown,
                                    onDismissRequest = { showSurahDropdown = false },
                                    modifier = Modifier.height(340.dp)
                                ) {
                                    allSurahs.forEach { sMeta ->
                                        DropdownMenuItem(
                                            text = {
                                                Text("${sMeta.id}. سورة ${sMeta.nameAr} (ص ${sMeta.page})")
                                            },
                                            onClick = {
                                                selectedSurahNumber = sMeta.id
                                                showSurahDropdown = false
                                            }
                                        )
                                    }
                                }
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedButton(
                                    onClick = { showReciterDropdown = true },
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "🎙️ ${selectedReciter.nameAr.substringBefore(" ")} ${selectedReciter.nameAr.substringAfter(" ").substringBefore(" ")}",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                                DropdownMenu(
                                    expanded = showReciterDropdown,
                                    onDismissRequest = { showReciterDropdown = false }
                                ) {
                                    hifzReciters.forEach { rec ->
                                        DropdownMenuItem(
                                            text = { Text(rec.nameAr) },
                                            onClick = {
                                                selectedReciter = rec
                                                showReciterDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Ayah Range Selector (From Ayah -> To Ayah)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("من آية:", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                IconButton(
                                    onClick = { if (startAyah > 1) startAyah-- },
                                    modifier = Modifier.size(32.dp)
                                ) { Text("−", color = GoldAccentLight, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                                Text("$startAyah", color = GoldAccentLight, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                IconButton(
                                    onClick = { if (startAyah < endAyah) startAyah++ },
                                    modifier = Modifier.size(32.dp)
                                ) { Text("+", color = GoldAccentLight, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("إلى آية:", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                IconButton(
                                    onClick = { if (endAyah > startAyah) endAyah-- },
                                    modifier = Modifier.size(32.dp)
                                ) { Text("−", color = GoldAccentLight, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                                Text("$endAyah", color = GoldAccentLight, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                IconButton(
                                    onClick = { if (endAyah < totalVerses) endAyah++ },
                                    modifier = Modifier.size(32.dp)
                                ) { Text("+", color = GoldAccentLight, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                            }
                        }

                        // Repeat per Ayah & Range Repeat Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("تكرار الآية:", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            listOf(1, 3, 5, 7, 10).forEach { count ->
                                val active = repeatPerAyah == count
                                Surface(
                                    color = if (active) GoldAccent else Color.White.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.clickable {
                                        repeatPerAyah = count
                                        prefs.edit().putInt("repeat_per_ayah", count).apply()
                                    }
                                ) {
                                    Text(
                                        text = "${count}×",
                                        color = if (active) Color(0xFF071F16) else Color.White,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))
                            Text("تكرار المقطع:", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            listOf(1, 2, 3, 5).forEach { rCount ->
                                val active = repeatRangeCount == rCount
                                Surface(
                                    color = if (active) EmeraldPrimary else Color.White.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, if (active) GoldAccent else Color.Transparent),
                                    modifier = Modifier.clickable {
                                        repeatRangeCount = rCount
                                        prefs.edit().putInt("repeat_range_count", rCount).apply()
                                    }
                                ) {
                                    Text(
                                        text = "${rCount}×",
                                        color = Color.White,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        // Start / Stop Hifz Loop Button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    if (isLoopPlaying) {
                                        stopHifzPlayback()
                                    } else {
                                        playHifzAyahStep(selectedSurahNumber, startAyah, 1, 1)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isLoopPlaying) Color(0xFFDC2626) else GoldAccent,
                                    contentColor = if (isLoopPlaying) Color.White else Color(0xFF071F16)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                if (isBufferingAudio) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                } else {
                                    Icon(
                                        imageVector = if (isLoopPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = null
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    text = if (isLoopPlaying) {
                                        "إيقاف التكرار (آية $activePlayingAyah • تكرار $currentAyahIteration/$repeatPerAyah)"
                                    } else {
                                        "بدء جلسة التحفيظ والتكرار الصوتي (${startAyah} - ${endAyah})"
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }
                }
            }

            // 2. Surah Mastery & Spaced-Repetition Review Card + Voice Result Banner
            item {
                val totalVersesCount = (surah?.verses?.size ?: 1).coerceAtLeast(1)
                val surahMemorizedCount = memorizedAyahKeys.count { it.startsWith("${selectedSurahNumber}_") }
                val masteryFraction = (surahMemorizedCount.toFloat() / totalVersesCount.toFloat()).coerceIn(0f, 1f)
                val reviewQueue = remember(memorizedAyahKeys.size, reviewStatus) {
                    HifzVoiceAndReviewHelper.getReviewQueueForMemorizedSurahs(context, memorizedAyahKeys)
                }
                val dueSurahsTotal = reviewQueue.count { it.isDueNow }
                val intervalDays = HifzVoiceAndReviewHelper.nextIntervalDays(reviewStatus.reviewStage, reviewStatus.easeFactor)

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (reviewStatus.isDueNow) GoldAccent else EmeraldPrimary.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) "إتقان السورة والمراجعة المتباعدة (SM-2)" else "Surah Mastery & Spaced Review (SM-2)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isArabic) {
                                        "حفظت $surahMemorizedCount من $totalVersesCount آية (${(masteryFraction * 100).toInt()}%) • الموعد القادم: كل $intervalDays يوم"
                                    } else {
                                        "Memorized $surahMemorizedCount/$totalVersesCount ayahs (${(masteryFraction * 100).toInt()}%) • Interval: ${intervalDays}d"
                                    },
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (reviewQueue.isNotEmpty()) {
                                Surface(
                                    onClick = { showReviewQueue = !showReviewQueue },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (dueSurahsTotal > 0) GoldAccent.copy(alpha = 0.22f) else EmeraldPrimary.copy(alpha = 0.12f),
                                    border = BorderStroke(0.8.dp, if (dueSurahsTotal > 0) GoldAccent else EmeraldPrimary.copy(alpha = 0.35f)),
                                    modifier = Modifier.testTag("hifz_review_queue_toggle")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (dueSurahsTotal > 0) {
                                                if (isArabic) "$dueSurahsTotal للمراجعة" else "$dueSurahsTotal Due"
                                            } else {
                                                if (isArabic) "السور المحفوظة (${reviewQueue.size})" else "Queue (${reviewQueue.size})"
                                            },
                                            color = if (dueSurahsTotal > 0) GoldAccent else EmeraldPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                        Icon(
                                            imageVector = if (showReviewQueue) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = null,
                                            tint = if (dueSurahsTotal > 0) GoldAccent else EmeraldPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { masteryFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = EmeraldPrimary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )

                        // 3-grade SM-2 Spaced-Repetition Self-Rating Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(
                                Triple(ReviewQuality.MASTERED, EmeraldPrimary, "hifz_rate_mastered"),
                                Triple(ReviewQuality.NEEDS_PRACTICE, GoldAccent, "hifz_rate_practice"),
                                Triple(ReviewQuality.RESET, Color(0xFFDC2626), "hifz_rate_reset")
                            ).forEach { (quality, chipColor, tag) ->
                                OutlinedButton(
                                    onClick = {
                                        reviewStatus = HifzVoiceAndReviewHelper.recordSurahReview(
                                            context = context,
                                            surahNumber = selectedSurahNumber,
                                            quality = quality
                                        )
                                        val days = HifzVoiceAndReviewHelper.nextIntervalDays(
                                            reviewStatus.reviewStage,
                                            reviewStatus.easeFactor
                                        )
                                        Toast.makeText(
                                            context,
                                            if (isArabic) "تم تقييم المراجعة (${quality.titleAr}) • المراجعة القادمة بعد $days يوم"
                                            else "Logged (${quality.titleEn}) • Next review in ${days}d",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                    border = BorderStroke(1.dp, chipColor.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag(tag)
                                ) {
                                    Text(
                                        text = if (isArabic) quality.titleAr else quality.titleEn,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = chipColor,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = showReviewQueue && reviewQueue.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "جدول المراجعة الذكية لجميع سورك المحفوظة:" else "Smart Review Schedule (All Memorized Surahs):",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                reviewQueue.take(6).forEach { item ->
                                    val sMeta = allSurahs.find { it.id == item.surahNumber }
                                    val sName = if (isArabic) "سورة ${sMeta?.nameAr ?: item.surahNumber}" else (sMeta?.nameEn ?: "Surah ${item.surahNumber}")
                                    val memCount = memorizedAyahKeys.count { it.startsWith("${item.surahNumber}_") }
                                    val daysNext = HifzVoiceAndReviewHelper.nextIntervalDays(item.reviewStage, item.easeFactor)
                                    val stateLabel = when {
                                        item.isDueNow -> if (isArabic) "مستحقة الآن" else "Due Now"
                                        item.lastReviewedMs == 0L -> if (isArabic) "بانتظار التقييم" else "Unrated"
                                        else -> if (isArabic) "كل $daysNext يوم" else "Every ${daysNext}d"
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.surface)
                                            .clickable {
                                                selectedSurahNumber = item.surahNumber
                                                showReviewQueue = false
                                            }
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = sName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = if (isArabic) "$memCount آية • $stateLabel" else "$memCount ayahs • $stateLabel",
                                                fontSize = 11.sp,
                                                color = if (item.isDueNow) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (item.isDueNow) GoldAccent else EmeraldPrimary.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = if (isArabic) "انتقل" else "Open",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (item.isDueNow) Color(0xFF071F16) else EmeraldPrimary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Live Voice Recitation Feedback Banner
                        if (isVoiceListening || lastEvaluation != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isVoiceListening) EmeraldPrimary.copy(alpha = 0.14f)
                                else if ((lastEvaluation?.accuracyPercent ?: 0) >= 80) Color(0xFF10B981).copy(alpha = 0.14f)
                                else GoldAccent.copy(alpha = 0.14f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    if (isVoiceListening) {
                                        Text(
                                            text = if (isArabic) "🎙️ جارٍ الاستماع لتلاوتك للآية $voiceTargetAyah... اقرأ بصوت واضح" else "🎙️ Listening to Ayah $voiceTargetAyah...",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = EmeraldPrimary
                                        )
                                    } else {
                                        lastEvaluation?.let { eval ->
                                            val grade = when {
                                                eval.accuracyPercent >= 85 -> if (isArabic) "ممتاز! تم تثبيت الآية ✓" else "Excellent! Marked memorized ✓"
                                                eval.accuracyPercent >= 60 -> if (isArabic) "جيد جداً، راجع الكلمات الناقصة" else "Good, review missed words"
                                                else -> if (isArabic) "حاول التسميع مرة أخرى بوضوح" else "Try reciting again clearly"
                                            }
                                            Text(
                                                text = if (isArabic) "نتيجة التسميع (آية $voiceTargetAyah): ${eval.accuracyPercent}% • $grade"
                                                else "Recitation Score (Ayah $voiceTargetAyah): ${eval.accuracyPercent}% • $grade",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (eval.missedWords.isNotEmpty()) {
                                                Text(
                                                    text = if (isArabic) "كلمات للمراجعة: ${eval.missedWords.joinToString(" ، ")}"
                                                    else "Words to review: ${eval.missedWords.joinToString(", ")}",
                                                    fontSize = 11.5.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2b. Self-Test Word Masking & Script Toggle Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            val next = !useUthmaniFont
                            useUthmaniFont = next
                            prefs.edit().putBoolean("use_uthmani_font", next).apply()
                        },
                        color = if (useUthmaniFont) GoldAccent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (useUthmaniFont) GoldAccent else Color.Transparent),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hifz_script_toggle_btn")
                    ) {
                        Text(
                            text = if (useUthmaniFont) {
                                if (isArabic) "📜 رسم مصحف المدينة" else "📜 Uthmani Script"
                            } else {
                                if (isArabic) "🔤 خط أميري" else "🔤 Amiri Font"
                            },
                            color = if (useUthmaniFont) Color(0xFF8C6D15) else MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }

                    HifzMaskMode.entries.forEach { mode ->
                        val selected = maskMode == mode
                        Surface(
                            onClick = {
                                maskMode = mode
                                revealedAyahs.clear()
                            },
                            color = if (selected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, if (selected) GoldAccent else Color.Transparent),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = if (isArabic) mode.titleAr else mode.titleEn,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // 3. Ayahs List in Selected Range
            val allVerses = surah?.verses ?: emptyList()
            val safeStart = (startAyah - 1).coerceIn(0, (allVerses.size - 1).coerceAtLeast(0))
            val safeEnd = endAyah.coerceIn(safeStart + 1, allVerses.size.coerceAtLeast(1))
            val rangeVerses = if (allVerses.isNotEmpty()) allVerses.subList(safeStart, safeEnd) else emptyList()

            itemsIndexed(rangeVerses) { index, verseText ->
                val ayahNum = startAyah + index
                val isCurrentlyReciting = isLoopPlaying && activePlayingAyah == ayahNum
                val isMemorized = memorizedAyahKeys.contains("${selectedSurahNumber}_$ayahNum")
                val isRevealed = revealedAyahs.contains(ayahNum)
                val mutashabiha = remember(selectedSurahNumber, ayahNum) {
                    MutashabihatDatabase.getForAyah(selectedSurahNumber, ayahNum)
                }
                val isMutashabihaExpanded = expandedMutashabihaAyahs.contains(ayahNum)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (maskMode != HifzMaskMode.FULL_VISIBLE) {
                                if (isRevealed) revealedAyahs.remove(ayahNum) else revealedAyahs.add(ayahNum)
                            } else {
                                playHifzAyahStep(selectedSurahNumber, ayahNum, 1, 1)
                            }
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            isCurrentlyReciting -> Color(0xFF0E2945)
                            isMemorized -> EmeraldPrimary.copy(alpha = 0.09f)
                            else -> MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(
                        width = if (isCurrentlyReciting) 1.8.dp else 1.dp,
                        color = when {
                            isCurrentlyReciting -> GoldAccent
                            isMemorized -> EmeraldPrimary
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = if (isCurrentlyReciting) GoldAccent else EmeraldPrimary.copy(alpha = 0.14f),
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = "آية ${QuranOfflineRepository.toArabicDigits(ayahNum)}",
                                        color = if (isCurrentlyReciting) Color(0xFF071F16) else EmeraldPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }

                                if (mutashabiha != null) {
                                    Surface(
                                        onClick = {
                                            if (isMutashabihaExpanded) expandedMutashabihaAyahs.remove(ayahNum)
                                            else expandedMutashabihaAyahs.add(ayahNum)
                                        },
                                        color = GoldAccent.copy(alpha = 0.18f),
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.7f)),
                                        modifier = Modifier.testTag("mutashabiha_badge_${selectedSurahNumber}_$ayahNum")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = GoldAccent,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = if (isArabic) "متشابهة" else "Similar",
                                                color = if (isCurrentlyReciting) GoldAccentLight else GoldAccent,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }

                                if (isCurrentlyReciting) {
                                    Text(
                                        text = "🔊 تكرار $currentAyahIteration من $repeatPerAyah",
                                        color = GoldAccentLight,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val cleanedVerseText = remember(selectedSurahNumber, ayahNum, verseText) {
                                    if (ayahNum == 1) {
                                        QuranOfflineRepository.cleanFirstAyahText(selectedSurahNumber, verseText)
                                    } else {
                                        verseText.replace("\uFEFF", "").trim()
                                    }
                                }
                                if (maskMode != HifzMaskMode.FULL_VISIBLE) {
                                    IconButton(
                                        onClick = {
                                            if (isRevealed) revealedAyahs.remove(ayahNum) else revealedAyahs.add(ayahNum)
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = if (isRevealed) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = if (isArabic) "كشف الآية" else "Reveal",
                                            tint = if (isCurrentlyReciting) GoldAccentLight else EmeraldPrimary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { triggerVoiceTest(ayahNum, cleanedVerseText) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    val isMicHere = isVoiceListening && voiceTargetAyah == ayahNum
                                    Icon(
                                        imageVector = if (isMicHere) Icons.Default.MicOff else Icons.Default.Mic,
                                        contentDescription = if (isArabic) "تسميع صوتي للآية" else "Voice check ayah",
                                        tint = if (isMicHere) Color(0xFFDC2626) else GoldAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { playHifzAyahStep(selectedSurahNumber, ayahNum, 1, 1) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = if (isCurrentlyReciting) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isArabic) "تشغيل الآية" else "Play Ayah",
                                        tint = if (isCurrentlyReciting) GoldAccentLight else EmeraldPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { toggleAyahMemorized(selectedSurahNumber, ayahNum) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = if (isArabic) "تم الحفظ" else "Memorized",
                                        tint = if (isMemorized) Color(0xFF10B981) else Color.Gray.copy(alpha = 0.4f),
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val cleanedDisplayBase = remember(selectedSurahNumber, ayahNum, verseText, useUthmaniFont) {
                            val clean = if (ayahNum == 1) {
                                QuranOfflineRepository.cleanFirstAyahText(selectedSurahNumber, verseText)
                            } else {
                                verseText.replace("\uFEFF", "").trim()
                            }
                            QuranOfflineRepository.formatUthmaniForFont(
                                text = clean,
                                fontKey = if (useUthmaniFont) "uthmani" else "amiri"
                            )
                        }
                        val maskedBody = formatMaskedVerse(cleanedDisplayBase, ayahNum)
                        val verseMarker = remember(ayahNum, useUthmaniFont) {
                            if (useUthmaniFont) {
                                QuranOfflineRepository.formatMedinaVerseMarker(ayahNum)
                            } else {
                                "﴿${QuranOfflineRepository.toArabicDigits(ayahNum)}﴾"
                            }
                        }

                        Text(
                            text = "$maskedBody $verseMarker",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = if (isCurrentlyReciting) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = if (useUthmaniFont) 23.sp else 21.sp,
                                lineHeight = if (useUthmaniFont) 40.sp else 36.sp,
                                fontFamily = if (useUthmaniFont) UthmaniFontFamily else AmiriFontFamily,
                                textAlign = TextAlign.Right,
                                textDirection = TextDirection.Rtl
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (mutashabiha != null) {
                            AnimatedVisibility(visible = isMutashabihaExpanded) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isCurrentlyReciting) Color(0xFF163554) else GoldAccent.copy(alpha = 0.12f),
                                    border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (isArabic) "مواضع متشابهة: ${mutashabiha.similarReferenceAr}"
                                            else "Similar Verses: ${mutashabiha.similarReferenceEn}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            color = if (isCurrentlyReciting) GoldAccentLight else GoldAccent
                                        )
                                        Text(
                                            text = if (isArabic) mutashabiha.tipAr else mutashabiha.tipEn,
                                            fontSize = 12.sp,
                                            lineHeight = 18.sp,
                                            color = if (isCurrentlyReciting) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
