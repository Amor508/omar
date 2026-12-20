package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.ui.components.UnifiedScreenHeader
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.HapticHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

private data class TajweedRuleItem(
    val id: String,
    val categoryId: String,
    val titleAr: String,
    val titleEn: String,
    val lettersAr: String,
    val color: Color,
    val explanationAr: String,
    val tipAr: String,
    val exampleAyahAr: String,
    val highlightSubstring: String,
    val surahRefAr: String,
    val ayahCode: String // SSSAAA for EveryAyah e.g. "112001"
)

private val TAJWEED_RULES = listOf(
    TajweedRuleItem(
        id = "izhar_halqi",
        categoryId = "noon",
        titleAr = "الإظهار الحلقي",
        titleEn = "Clear Pronunciation (Izhar)",
        lettersAr = "ء  هـ  ع  ح  غ  خ",
        color = Color(0xFF10B981),
        explanationAr = "نطق النون الساكنة أو التنوين نطقاً واضحاً صريحاً من غير غنّة زائدة إذا جاء بعدها أحد حروف الحلق الستة.",
        tipAr = "ألصق طرف اللسان بلثة الثنايا العليا وانطق النون صافية ثم انتقل فوراً لحرف الحلق.",
        exampleAyahAr = "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ",
        highlightSubstring = "أَنْعَمْتَ",
        surahRefAr = "الفاتحة • آية ٧",
        ayahCode = "001007"
    ),
    TajweedRuleItem(
        id = "idgham_ghunnah",
        categoryId = "noon",
        titleAr = "الإدغام بغنّة",
        titleEn = "Merging with Ghunnah (Idgham)",
        lettersAr = "ي  ن  م  و  (ينمو)",
        color = Color(0xFFF59E0B),
        explanationAr = "إدخال النون الساكنة أو التنوين في أحد حروف (ينمو) بحيث يصيران حرفاً واحداً مشدداً مع غنّة بمقدار حركتين.",
        tipAr = "أخرج صوت الغنّة من الخيشوم (أعلى الأنف) بمقدار حركتين سلسَتين دون تشديد مبالغ.",
        exampleAyahAr = "فَمَن يَعْمَلْ مِثْقَالَ ذَرَّةٍ خَيْرًا يَرَهُ",
        highlightSubstring = "فَمَن يَعْمَلْ",
        surahRefAr = "الزلزلة • آية ٧",
        ayahCode = "099007"
    ),
    TajweedRuleItem(
        id = "iqlab",
        categoryId = "noon",
        titleAr = "الإقلاب",
        titleEn = "Conversion (Iqlab)",
        lettersAr = "ب  (حرف واحد)",
        color = Color(0xFF38BDF8),
        explanationAr = "قلب النون الساكنة أو التنوين ميماً مخفاة بغنّة حركتين إذا وقع بعدها حرف الباء، ويُرمز لها بميم صغيرة (مـ).",
        tipAr = "أطبق الشفتين برفق دون كزّ شديد عند نطق الميم المقلوبة، وأعطِ الغنّة حركتين قبل الباء.",
        exampleAyahAr = "كَلَّا لَيُنبَذَنَّ فِي الْحُطَمَةِ",
        highlightSubstring = "لَيُنبَذَنَّ",
        surahRefAr = "الهمزة • آية ٤",
        ayahCode = "104004"
    ),
    TajweedRuleItem(
        id = "ikhfa_haqiqi",
        categoryId = "noon",
        titleAr = "الإخفاء الحقيقي",
        titleEn = "Concealment (Ikhfa)",
        lettersAr = "١٥ حرفاً (باقي الحروف)",
        color = Color(0xFFEC4899),
        explanationAr = "النطق بالنون الساكنة أو التنوين بحالة متوسطة بين الإظهار والإدغام مع بقاء الغنّة حركتين، وتفخّم الغنّة قبل حروف الاستعلاء.",
        tipAr = "اجعل اللسان قريباً من مخرج الحرف التالي دون ملامسته، وأخرج الغنّة من الخيشوم.",
        exampleAyahAr = "مِن شَرِّ مَا خَلَقَ",
        highlightSubstring = "مِن شَرِّ",
        surahRefAr = "الفلق • آية ٢",
        ayahCode = "113002"
    ),
    TajweedRuleItem(
        id = "qalqalah",
        categoryId = "qalqalah",
        titleAr = "القلقلة (صغرى وكبرى)",
        titleEn = "Echoing Bounce (Qalqalah)",
        lettersAr = "ق  ط  ب  ج  د  (قطب جد)",
        color = Color(0xFFEF4444),
        explanationAr = "اضطراب صوت الحرف الساكن عند النطق به حتى يُسمع له نبرة قوية واضحة، وتكون كبرى عند الوقف عليها وصغرى وسط الكلمة.",
        tipAr = "احذر من خلط القلقلة بفتحة أو كسرة؛ هي ارتداد طبيعي لمخرج الحرف الساكن فقط.",
        exampleAyahAr = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ",
        highlightSubstring = "أَحَدٌ",
        surahRefAr = "الإخلاص • آية ١",
        ayahCode = "112001"
    ),
    TajweedRuleItem(
        id = "madd_muttasil",
        categoryId = "madd",
        titleAr = "المد الواجب المتصل",
        titleEn = "Connected Obligatory Madd",
        lettersAr = "حرف مد + همزة في كلمة واحدة",
        color = Color(0xFFA855F7),
        explanationAr = "أن يأتي حرف المد (ا و ي) وبعده همزة في الكلمة نفسها، ويُمد وجوباً بمقدار ٤ أو ٥ حركات.",
        tipAr = "حافظ على ثبات طول الصوت بـ ٤ حركات متساوية قبل نطق الهمزة بوضوح.",
        exampleAyahAr = "إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ",
        highlightSubstring = "جَاءَ",
        surahRefAr = "النصر • آية ١",
        ayahCode = "110001"
    ),
    TajweedRuleItem(
        id = "madd_lazim",
        categoryId = "madd",
        titleAr = "المد اللازم الكلمي المثقل",
        titleEn = "Compulsory 6-Count Madd",
        lettersAr = "حرف مد + حرف مشدد (٦ حركات)",
        color = Color(0xFFDC2626),
        explanationAr = "أن يأتي بعد حرف المد حرف مشدد في كلمة واحدة، ويلزم مده ٦ حركات كاملة عند جميع القراء.",
        tipAr = "مدّ الألف في «الضالّين» ست حركات كاملة ثم انطق اللام المشددة بقوة متزنة.",
        exampleAyahAr = "غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
        highlightSubstring = "الضَّالِّينَ",
        surahRefAr = "الفاتحة • آية ٧",
        ayahCode = "001007"
    ),
    TajweedRuleItem(
        id = "meem_ikhfa",
        categoryId = "meem",
        titleAr = "الإخفاء الشفوي وإدغام الميم",
        titleEn = "Labial Ikhfa & Idgham (Meem)",
        lettersAr = "م ساكنة + ب (إخفاء) | م + م (إدغام)",
        color = Color(0xFF0EA5E9),
        explanationAr = "تُخفى الميم الساكنة بغنّة حركتين إذا جاء بعدها باء، وتُدغم في مثلها بغنّة أكمل إذا جاء بعدها ميم متحركة.",
        tipAr = "تلامس الشفتين يكون ناعماً عند الباء، ومُحكماً بغنّة كاملة عند الميم المشددة.",
        exampleAyahAr = "تَرْمِيهِم بِحِجَارَةٍ مِّن سِجِّيلٍ",
        highlightSubstring = "تَرْمِيهِم بِحِجَارَةٍ",
        surahRefAr = "الفيل • آية ٤",
        ayahCode = "105004"
    ),
    TajweedRuleItem(
        id = "ghunnah_mushaddadah",
        categoryId = "meem",
        titleAr = "النون والميم المشددتان",
        titleEn = "Doubled Noon & Meem Ghunnah",
        lettersAr = "نّ  •  مّ",
        color = Color(0xFFD97706),
        explanationAr = "كل نون مشددة أو ميم مشددة في القرآن الكريم تُغنّ وجوباً بأكمل ما تكون الغنّة بمقدار حركتين.",
        tipAr = "أعطِ النون المشددة في «الناس» و«إنّا» حقها الكامل من صوت الخيشوم.",
        exampleAyahAr = "قُلْ أَعُوذُ بِرَبِّ النَّاسِ",
        highlightSubstring = "النَّاسِ",
        surahRefAr = "الناس • آية ١",
        ayahCode = "114001"
    ),
    TajweedRuleItem(
        id = "tafkheem",
        categoryId = "makharij",
        titleAr = "حروف التفخيم (الاستعلاء)",
        titleEn = "Heavy Letters (Tafkheem)",
        lettersAr = "خ  ص  ض  غ  ط  ق  ظ  (خص ضغط قظ)",
        color = Color(0xFF14B8A6),
        explanationAr = "سبعة حروف تُفخّم دائماً بتصعّد أقصى اللسان نحو الحنك الأعلى فيمتلئ الفم بصداها، خاصة إذا كانت مفتوحة.",
        tipAr = "لا تضمّ الشفتين عند التفخيم، بل ارفع مؤخرة اللسان ليكون الصوت فخماً رصيناً.",
        exampleAyahAr = "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
        highlightSubstring = "الصِّرَاطَ",
        surahRefAr = "الفاتحة • آية ٦",
        ayahCode = "001006"
    )
)

private enum class TajweedQari(val titleAr: String, val folderName: String) {
    HUSARY("الحصري (المعلّم)", "Husary_128kbps"),
    ALAFASY("مشاري العفاسي", "Alafasy_128kbps")
}

@Composable
fun TajweedTeacherScreen(
    settings: AppSettings,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isArabic = settings.language == AppLanguage.ARABIC
    val isDark = settings.isDarkTheme
    val prefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "tajweed_progress_prefs") }
    val quranFont = remember { FontFamily(Font(R.font.amiri_quran)) }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Guide, 1 = Recitation Lab
    var selectedCategory by remember { mutableStateOf("all") }
    var masteredRules by remember {
        val initial: Set<String> = prefs.getStringSet("mastered_rules", emptySet())?.filterNotNull()?.toSet() ?: emptySet()
        mutableStateOf(initial)
    }

    // Audio & Recorder state
    var selectedRuleForLab by remember { mutableStateOf(TAJWEED_RULES.first()) }
    var selectedQari by remember { mutableStateOf(TajweedQari.HUSARY) }
    var playingRuleId by remember { mutableStateOf<String?>(null) }
    var loadingAudioId by remember { mutableStateOf<String?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var liveAmplitude by remember { mutableFloatStateOf(0f) }
    var recordedFilePath by remember { mutableStateOf<String?>(null) }
    var isPlayingUserRecording by remember { mutableStateOf(false) }
    var isCompareSequenceActive by remember { mutableStateOf(false) }

    val mediaPlayerRef = remember { mutableStateOf<MediaPlayer?>(null) }
    val mediaRecorderRef = remember { mutableStateOf<MediaRecorder?>(null) }

    fun stopAllPlayback() {
        isCompareSequenceActive = false
        playingRuleId = null
        isPlayingUserRecording = false
        try { com.example.audio.QuranRadioPlayerManager.stop() } catch (_: Throwable) {}
        try { com.example.audio.QuranSurahAudioManager.stopPlaybackOnly() } catch (_: Throwable) {}
        try { com.example.audio.QuranMushafAudioManager.stopPlayback() } catch (_: Throwable) {}
        try { com.example.audio.RealAzkarAudioManager.stop() } catch (_: Throwable) {}
        try { com.example.audio.AudioSynthService.stopSound() } catch (_: Throwable) {}
        try {
            mediaPlayerRef.value?.apply {
                if (isPlaying) stop()
                reset()
                release()
            }
        } catch (_: Throwable) {}
        mediaPlayerRef.value = null
    }

    fun stopRecordingInternal() {
        if (!isRecording) return
        isRecording = false
        liveAmplitude = 0f
        try {
            mediaRecorderRef.value?.apply {
                stop()
                release()
            }
        } catch (_: Throwable) {
            recordedFilePath = null
        }
        mediaRecorderRef.value = null
    }

    fun startRecordingInternal() {
        stopAllPlayback()
        try {
            val recDir = File(context.cacheDir, "tajweed_recordings").apply { mkdirs() }
            val outFile = File(recDir, "rec_${selectedRuleForLab.id}.m4a")
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            mediaRecorderRef.value = recorder
            recordedFilePath = outFile.absolutePath
            recordingSeconds = 0
            isRecording = true
        } catch (e: Throwable) {
            isRecording = false
            Toast.makeText(
                context,
                if (isArabic) "تعذّر تشغيل الميكروفون: ${e.localizedMessage ?: ""}" else "Mic error",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startRecordingInternal()
        } else {
            Toast.makeText(
                context,
                if (isArabic) "يلزم منح إذن الميكروفون لتسجيل تلاوتك ومقارنتها بالقارئ" else "Microphone permission is required to record recitation",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Live amplitude meter & elapsed recording timer
    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(150)
            val amp = try {
                mediaRecorderRef.value?.maxAmplitude ?: 0
            } catch (_: Throwable) {
                0
            }
            liveAmplitude = (amp / 18000f).coerceIn(0.08f, 1f)
        }
    }
    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1000)
            recordingSeconds++
            if (recordingSeconds >= 30) {
                stopRecordingInternal()
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            stopRecordingInternal()
            stopAllPlayback()
        }
    }

    fun playQariAyah(rule: TajweedRuleItem, onFinished: (() -> Unit)? = null) {
        stopRecordingInternal()
        stopAllPlayback()
        loadingAudioId = rule.id
        scope.launch {
            val file = fetchTajweedAyahAudio(context, selectedQari.folderName, rule.ayahCode)
            loadingAudioId = null
            if (file == null) {
                Toast.makeText(
                    context,
                    if (isArabic) "تعذّر تحميل صوت المثال — تحقق من الاتصال" else "Could not load Qari audio",
                    Toast.LENGTH_SHORT
                ).show()
                onFinished?.invoke()
                return@launch
            }
            try {
                val mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    setDataSource(file.absolutePath)
                    setOnCompletionListener {
                        playingRuleId = null
                        onFinished?.invoke()
                    }
                    prepare()
                    start()
                }
                mediaPlayerRef.value = mp
                playingRuleId = rule.id
            } catch (_: Throwable) {
                playingRuleId = null
                onFinished?.invoke()
            }
        }
    }

    fun playUserRecording(onFinished: (() -> Unit)? = null) {
        val path = recordedFilePath
        if (path.isNullOrBlank() || !File(path).exists()) {
            Toast.makeText(
                context,
                if (isArabic) "سجّل تلاوتك أولاً بالضغط على زر الميكروفون" else "Record your recitation first",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        stopAllPlayback()
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(path)
                setOnCompletionListener {
                    isPlayingUserRecording = false
                    onFinished?.invoke()
                }
                prepare()
                start()
            }
            mediaPlayerRef.value = mp
            isPlayingUserRecording = true
        } catch (_: Throwable) {
            isPlayingUserRecording = false
            onFinished?.invoke()
        }
    }

    fun toggleMastered(ruleId: String) {
        val updated = masteredRules.toMutableSet()
        if (updated.contains(ruleId)) updated.remove(ruleId) else updated.add(ruleId)
        masteredRules = updated
        prefs.edit().putStringSet("mastered_rules", updated).apply()
    }

    val filteredRules = remember(selectedCategory) {
        if (selectedCategory == "all") TAJWEED_RULES
        else TAJWEED_RULES.filter { it.categoryId == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        UnifiedScreenHeader(
            title = if (isArabic) "مُعلّم التجويد ومقارنة التلاوة" else "Tajweed Teacher & Recitation Lab",
            subtitle = if (isArabic) "أحكام ملوّنة • أمثلة مسموعة • تسجيل ومقارنة صوتية" else "Color-coded rules • Qari audio • Voice compare",
            isArabic = isArabic,
            isDark = isDark,
            leadingIcon = Icons.Default.RecordVoiceOver,
            onBack = {
                stopRecordingInternal()
                stopAllPlayback()
                onBack()
            },
            backTestTag = "tajweed_teacher_back_button"
        )

        // Progress Banner
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            color = if (isDark) Color(0xFF0C223B) else Color(0xFFEAF4F9),
            border = BorderStroke(0.9.dp, GoldAccent.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "إتقان أحكام التجويد" else "Tajweed Mastery",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${masteredRules.size} / ${TAJWEED_RULES.size}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = GoldAccent
                    )
                }
                LinearProgressIndicator(
                    progress = { (masteredRules.size.toFloat() / TAJWEED_RULES.size).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = GoldAccent,
                    trackColor = GoldAccent.copy(alpha = 0.18f)
                )
            }
        }

        // Main 2 Tabs
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = GoldAccent,
            indicator = { positions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                    color = GoldAccent
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                icon = { Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text(if (isArabic) "الأحكام الملوّنة" else "Tajweed Rules", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("tajweed_tab_rules")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                icon = { Icon(Icons.Default.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text(if (isArabic) "مقارنة تلاوتك" else "Recitation Lab", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("tajweed_tab_lab")
            )
        }

        if (selectedTab == 0) {
            // Category filter chips
            val cats = listOf(
                "all" to (if (isArabic) "الكل" else "All"),
                "noon" to (if (isArabic) "النون والتنوين" else "Noon"),
                "qalqalah" to (if (isArabic) "القلقلة" else "Qalqalah"),
                "madd" to (if (isArabic) "المدود" else "Madd"),
                "meem" to (if (isArabic) "الميم والغنّة" else "Meem"),
                "makharij" to (if (isArabic) "التفخيم" else "Tafkheem")
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cats.forEach { (catId, label) ->
                    val selected = selectedCategory == catId
                    FilterChip(
                        selected = selected,
                        onClick = {
                            HapticHelper.vibrateTick(context)
                            selectedCategory = catId
                        },
                        label = { Text(label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF10426B),
                            selectedLabelColor = GoldAccentLight
                        )
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredRules, key = { it.id }) { rule ->
                    val isMastered = masteredRules.contains(rule.id)
                    val isPlayingThis = playingRuleId == rule.id
                    val isLoadingThis = loadingAudioId == rule.id

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDark) Color(0xFF10241D) else Color.White
                        ),
                        border = BorderStroke(
                            width = if (isMastered) 1.4.dp else 0.9.dp,
                            color = if (isMastered) rule.color else rule.color.copy(alpha = 0.35f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Header row with rule color badge + mastery toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(rule.color)
                                    )
                                    Column {
                                        Text(
                                            text = if (isArabic) rule.titleAr else rule.titleEn,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = rule.lettersAr,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = rule.color
                                        )
                                    }
                                }
                                Surface(
                                    onClick = {
                                        HapticHelper.vibrateTick(context)
                                        toggleMastered(rule.id)
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = if (isMastered) rule.color.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.testTag("tajweed_master_${rule.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = if (isMastered) rule.color else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isMastered) (if (isArabic) "أُتقن" else "Done") else (if (isArabic) "تحديد" else "Mark"),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isMastered) rule.color else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = rule.explanationAr,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                            )

                            // Color-coded Quranic example box
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = if (isDark) Color(0xFF071712) else Color(0xFFFAF6EC),
                                border = BorderStroke(0.9.dp, rule.color.copy(alpha = 0.45f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val annotated = remember(rule.exampleAyahAr, rule.highlightSubstring, rule.color) {
                                        buildAnnotatedString {
                                            val idx = rule.exampleAyahAr.indexOf(rule.highlightSubstring)
                                            if (idx >= 0) {
                                                append(rule.exampleAyahAr.substring(0, idx))
                                                withStyle(
                                                    SpanStyle(
                                                        color = rule.color,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        background = rule.color.copy(alpha = 0.16f)
                                                    )
                                                ) {
                                                    append(rule.highlightSubstring)
                                                }
                                                append(rule.exampleAyahAr.substring(idx + rule.highlightSubstring.length))
                                            } else {
                                                append(rule.exampleAyahAr)
                                            }
                                        }
                                    }
                                    Text(
                                        text = annotated,
                                        fontFamily = quranFont,
                                        fontSize = 22.sp,
                                        lineHeight = 36.sp,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "﴿ ${rule.surahRefAr} ﴾",
                                        fontSize = 11.5.sp,
                                        color = GoldAccent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            // Pronunciation Tip
                            Text(
                                text = "💡 ${rule.tipAr}",
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                            )

                            // Action buttons: Listen + Practice in Lab
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        HapticHelper.vibrateTick(context)
                                        if (isPlayingThis) {
                                            stopAllPlayback()
                                        } else {
                                            playQariAyah(rule)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isPlayingThis) Color(0xFFB91C1C) else Color(0xFF10426B),
                                        contentColor = Color.White
                                    )
                                ) {
                                    if (isLoadingThis) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = GoldAccentLight, strokeWidth = 2.dp)
                                    } else {
                                        Icon(
                                            imageVector = if (isPlayingThis) Icons.Default.Stop else Icons.Default.VolumeUp,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isPlayingThis) (if (isArabic) "إيقاف" else "Stop")
                                            else (if (isArabic) "استماع للمثال" else "Hear Qari"),
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        HapticHelper.vibrateTick(context)
                                        selectedRuleForLab = rule
                                        recordedFilePath = null
                                        selectedTab = 1
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, GoldAccent)
                                ) {
                                    Icon(Icons.Default.Mic, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (isArabic) "تدرّب بصوتك" else "Practice",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        } else {
            // TAB 2: Interactive Voice Recitation Comparison Lab
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Qari selector & Verse picker
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF10241D) else Color.White),
                        border = BorderStroke(0.9.dp, GoldAccent.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (isArabic) "١. اختر القارئ المعلّم والآية التدريبية" else "1. Choose Master Qari & Practice Verse",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TajweedQari.entries.forEach { qari ->
                                    val selected = selectedQari == qari
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            stopAllPlayback()
                                            selectedQari = qari
                                        },
                                        label = { Text(qari.titleAr, fontWeight = FontWeight.Bold) },
                                        modifier = Modifier.weight(1f),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = GoldAccent,
                                            selectedLabelColor = Color(0xFF061529)
                                        )
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TAJWEED_RULES.forEach { rule ->
                                    val selected = selectedRuleForLab.id == rule.id
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            stopRecordingInternal()
                                            stopAllPlayback()
                                            selectedRuleForLab = rule
                                            recordedFilePath = null
                                        },
                                        label = { Text(rule.titleAr, fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = rule.color.copy(alpha = 0.25f),
                                            selectedLabelColor = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                }
                            }

                            // Highlighted Practice Verse Card
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF071B33), Color(0xFF113C63))
                                        )
                                    )
                                    .border(1.dp, selectedRuleForLab.color.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                                    .padding(18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = selectedRuleForLab.color.copy(alpha = 0.22f)
                                    ) {
                                        Text(
                                            text = "${selectedRuleForLab.titleAr} • ${selectedRuleForLab.surahRefAr}",
                                            color = GoldAccentLight,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                    val annotatedLab = remember(selectedRuleForLab) {
                                        buildAnnotatedString {
                                            val text = selectedRuleForLab.exampleAyahAr
                                            val sub = selectedRuleForLab.highlightSubstring
                                            val idx = text.indexOf(sub)
                                            if (idx >= 0) {
                                                append(text.substring(0, idx))
                                                withStyle(
                                                    SpanStyle(
                                                        color = GoldAccentLight,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        background = selectedRuleForLab.color.copy(alpha = 0.4f)
                                                    )
                                                ) {
                                                    append(sub)
                                                }
                                                append(text.substring(idx + sub.length))
                                            } else {
                                                append(text)
                                            }
                                        }
                                    }
                                    Text(
                                        text = annotatedLab,
                                        fontFamily = quranFont,
                                        fontSize = 25.sp,
                                        lineHeight = 42.sp,
                                        textAlign = TextAlign.Center,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "💡 ${selectedRuleForLab.tipAr}",
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.82f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                // Step 2: Record Your Voice Studio
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF10241D) else Color.White),
                        border = BorderStroke(
                            width = if (isRecording) 1.8.dp else 0.9.dp,
                            color = if (isRecording) Color(0xFFEF4444) else GoldAccent.copy(alpha = 0.35f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (isArabic) "٢. سجّل تلاوتك وقارنها بصوت القارئ" else "2. Record & Compare with Master Qari",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Big tactile mic record button
                            Box(
                                modifier = Modifier
                                    .size(78.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isRecording) Color(0xFFDC2626) else Color(0xFF10426B)
                                    )
                                    .border(3.dp, if (isRecording) Color(0xFFFCA5A5) else GoldAccent, CircleShape)
                                    .clickable {
                                        HapticHelper.vibrateTick(context)
                                        if (isRecording) {
                                            stopRecordingInternal()
                                        } else {
                                            val hasMic = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.RECORD_AUDIO
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (hasMic) {
                                                startRecordingInternal()
                                            } else {
                                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        }
                                    }
                                    .testTag("tajweed_record_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                                    contentDescription = if (isArabic) "تسجيل التلاوة" else "Record Recitation",
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp)
                                )
                            }

                            Text(
                                text = when {
                                    isRecording -> if (isArabic) "جارٍ التسجيل... (${recordingSeconds} ثانية) — اضغط للإيقاف" else "Recording... (${recordingSeconds}s) — Tap to stop"
                                    recordedFilePath != null -> if (isArabic) "تم تسجيل تلاوتك ✓ يمكنك الآن الاستماع والمقارنة" else "Recording saved ✓ Ready to compare"
                                    else -> if (isArabic) "اضغط على الميكروفون واقرأ الآية أعلاه بصوتك" else "Tap the microphone and recite the verse"
                                },
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                color = if (isRecording) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )

                            // Live Voice Waveform Bar during recording
                            AnimatedVisibility(visible = isRecording) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(34.dp),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val weights = listOf(0.4f, 0.75f, 1f, 0.65f, 0.9f, 0.55f, 0.85f, 0.45f, 0.7f)
                                    weights.forEachIndexed { idx, w ->
                                        val barH = (8 + (liveAmplitude * w * 26)).dp
                                        Box(
                                            modifier = Modifier
                                                .width(6.dp)
                                                .height(barH)
                                                .clip(RoundedCornerShape(50))
                                                .background(if (idx % 2 == 0) Color(0xFFEF4444) else GoldAccent)
                                        )
                                    }
                                }
                            }

                            // Playback Comparison Controls
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        HapticHelper.vibrateTick(context)
                                        if (playingRuleId == selectedRuleForLab.id) stopAllPlayback()
                                        else playQariAyah(selectedRuleForLab)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .testTag("tajweed_play_qari_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, GoldAccent)
                                ) {
                                    Icon(
                                        imageVector = if (playingRuleId == selectedRuleForLab.id) Icons.Default.Stop else Icons.Default.VolumeUp,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isArabic) "صوت القارئ" else "Qari",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        HapticHelper.vibrateTick(context)
                                        if (isPlayingUserRecording) stopAllPlayback()
                                        else playUserRecording()
                                    },
                                    enabled = recordedFilePath != null && !isRecording,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .testTag("tajweed_play_user_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, Color(0xFF10B981))
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingUserRecording) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = Color(0xFF10B981),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isArabic) "صوتك المسجّل" else "Your Voice",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            // Auto Side-by-Side Comparison Button: Qari -> User sequentially
                            Button(
                                onClick = {
                                    HapticHelper.vibrateTick(context)
                                    if (isCompareSequenceActive) {
                                        stopAllPlayback()
                                    } else {
                                        isCompareSequenceActive = true
                                        playQariAyah(selectedRuleForLab) {
                                            if (isCompareSequenceActive && recordedFilePath != null) {
                                                playUserRecording {
                                                    isCompareSequenceActive = false
                                                }
                                            } else {
                                                isCompareSequenceActive = false
                                            }
                                        }
                                    }
                                },
                                enabled = recordedFilePath != null && !isRecording,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("tajweed_compare_ab_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF10426B),
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isCompareSequenceActive) {
                                        if (isArabic) "جارٍ المقارنة الصوتية (إيقاف)..." else "Comparing... (Stop)"
                                    } else {
                                        if (isArabic) "مقارنة فورية: القارئ ثم صوتك تلقائياً" else "Auto Compare: Qari then Your Voice"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private suspend fun fetchTajweedAyahAudio(
    context: Context,
    qariFolder: String,
    ayahCode: String
): File? = withContext(Dispatchers.IO) {
    val dir = File(context.filesDir, "tajweed_audio").apply { mkdirs() }
    val outFile = File(dir, "${qariFolder}_${ayahCode}.mp3")
    if (outFile.exists() && outFile.length() > 1200L) return@withContext outFile

    val urls = listOf(
        "https://everyayah.com/data/$qariFolder/$ayahCode.mp3",
        "https://everyayah.com/data/Alafasy_128kbps/$ayahCode.mp3"
    )
    for (urlStr in urls) {
        try {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 10000
                requestMethod = "GET"
            }
            if (conn.responseCode in 200..299) {
                val tmp = File(dir, "${qariFolder}_${ayahCode}.tmp")
                conn.inputStream.use { input ->
                    FileOutputStream(tmp).use { output -> input.copyTo(output) }
                }
                conn.disconnect()
                if (tmp.length() > 1200L) {
                    tmp.renameTo(outFile)
                    return@withContext outFile
                } else {
                    tmp.delete()
                }
            } else {
                conn.disconnect()
            }
        } catch (_: Throwable) {}
    }
    null
}
