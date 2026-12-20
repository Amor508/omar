package com.example.ui.screens

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WaterDrop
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
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.ui.components.UnifiedScreenHeader
import com.example.ui.theme.GoldAccent
import com.example.util.HapticHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

private data class KidsStepItem(
    val id: String,
    val stepNumber: Int,
    val emoji: String,
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String,
    val sayThisAr: String,
    val countBadgeAr: String,
    val accentColor: Color
)

private data class KidsShortSurah(
    val number: Int,
    val paddedNumber: String,
    val nameAr: String,
    val nameEn: String,
    val ayahCountAr: String,
    val textAr: String,
    val accentColor: Color
)

private val WUDU_STEPS = listOf(
    KidsStepItem("w1", 1, "💛", "النيّة والتسمية", "Intention & Bismillah", "أنوي الوضوء في قلبي للصلاة ثم أقول بابتسامة جميلة:", "بِسْمِ اللَّهِ", "مرة واحدة", Color(0xFF0EA5E9)),
    KidsStepItem("w2", 2, "🤲", "غسل الكفّين", "Wash Both Hands", "أغسل يديّ جيداً إلى الرسغين وأخلّل بين الأصابع بلطف.", "أبدأ باليد اليمنى ثم اليسرى", "٣ مرات", Color(0xFF14B8A6)),
    KidsStepItem("w3", 3, "💧", "المضمضة", "Rinse Mouth", "أُدخل ماءً نظيفاً في فمي وأحرّكه جيداً ثم أخرجه.", "تنظيف الفم بالماء النقي", "٣ مرات", Color(0xFF06B6D4)),
    KidsStepItem("w4", 4, "🌬️", "الاستنشاق والاستنثار", "Rinse Nose", "أستنشق قليلاً من الماء بيدي اليمنى ثم أستنثر بيدي اليسرى.", "برفق ونظافة", "٣ مرات", Color(0xFF3B82F6)),
    KidsStepItem("w5", 5, "😊", "غسل الوجه كاملاً", "Wash Face", "أغسل وجهي كاملاً من منبت الشعر إلى أسفل الذقن ومن الأذن للأذن.", "وجه مشرق بنور الوضوء", "٣ مرات", Color(0xFFF59E0B)),
    KidsStepItem("w6", 6, "💪", "غسل اليدين إلى المرفقين", "Wash Arms to Elbows", "أغسل ذراعي اليمنى من أطراف الأصابع حتى المرفق، ثم الذراع اليسرى.", "اليمنى ٣ ثم اليسرى ٣", "٣ مرات", Color(0xFF10B981)),
    KidsStepItem("w7", 7, "✨", "مسح الرأس", "Wipe Head", "أبلّل يديّ بالماء وأمسح بهما على رأسي من الأمام إلى الخلف ثم أعود للأمام.", "مسحة لطيفة واحدة", "مرة واحدة", Color(0xFF8B5CF6)),
    KidsStepItem("w8", 8, "👂", "مسح الأذنين", "Wipe Ears", "أمسح داخل الأذنين بالسبابتين وخارجهما بالإبهامين بالماء المتبقي.", "معاً برفق", "مرة واحدة", Color(0xFFEC4899)),
    KidsStepItem("w9", 9, "🦶", "غسل الرجلين إلى الكعبين", "Wash Feet to Ankles", "أغسل قدمي اليمنى مع الكعبين وبين الأصابع، ثم قدمي اليسرى.", "اليمنى ٣ ثم اليسرى ٣", "٣ مرات", Color(0xFF059669)),
    KidsStepItem("w10", 10, "🌟", "دعاء بعد الوضوء", "Dua After Wudu", "أرفع بصري بحمد الله وأقول دعاء الوضوء الرائع:", "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ، اللَّهُمَّ اجْعَلْنِي مِنَ التَّوَّابِينَ وَاجْعَلْنِي مِنَ الْمُتَطَهِّرِينَ", "تُفتح لك أبواب الجنة الثمانية!", Color(0xFFD97706))
)

private val PRAYER_STEPS = listOf(
    KidsStepItem("p1", 1, "🧭", "استقبال القبلة والنية", "Face Qibla", "أقف متوضئاً بطمأنينة وخشوع متجهاً نحو الكعبة المشرفة.", "أنوي الصلاة في قلبي لله تعالى", "الاستعداد", Color(0xFF0EA5E9)),
    KidsStepItem("p2", 2, "🙌", "تكبيرة الإحرام", "Opening Takbir", "أرفع يديّ حذو منكبيّ أو أذنيّ وأبدأ الصلاة بقولي:", "اللَّهُ أَكْبَرُ", "ثم أضع اليمنى على اليسرى", Color(0xFF10B981)),
    KidsStepItem("p3", 3, "📖", "قراءة الفاتحة وسورة", "Recite Al-Fatihah", "أقرأ دعاء الاستفتاح ثم سورة الفاتحة بهدوء ثم سورة قصيرة أحفظها.", "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ...", "في الركعة الأولى والثانية", Color(0xFFF59E0B)),
    KidsStepItem("p4", 4, "🙇", "الركوع", "Ruku (Bowing)", "أكبّر وأركع ويديّ على ركبتيّ وظهري مستوٍ وأقول:", "سُبْحَانَ رَبِّيَ الْعَظِيمِ", "٣ مرات بخشوع", Color(0xFF8B5CF6)),
    KidsStepItem("p5", 5, "🧍", "الاعتدال من الركوع", "Standing Up", "أرفع رأسي وأقف معتدلاً وأقول بحمد الله:", "سَمِعَ اللَّهُ لِمَنْ حَمِدَهُ • رَبَّنَا وَلَكَ الْحَمْدُ", "اطمئنان تام", Color(0xFF06B6D4)),
    KidsStepItem("p6", 6, "🕌", "السجود لله", "Sujud (Prostration)", "أكبّر وأسجد على جبهتي وأنفي وكفيّ وركبتيّ وأطراف قدميّ وأقول:", "سُبْحَانَ رَبِّيَ الأَعْلَى", "٣ مرات • سجدتان في كل ركعة", Color(0xFF14B8A6)),
    KidsStepItem("p7", 7, "🤲", "الجلسة بين السجدتين", "Sitting Between Sujud", "أجلس مطمئناً بين السجدتين وأدعو الله:", "رَبِّ اغْفِرْ لِي، رَبِّ اغْفِرْ لِي", "مرتين بهدوء", Color(0xFFEC4899)),
    KidsStepItem("p8", 8, "🕊️", "التشهد والتسليم", "Tashahhud & Salam", "أقرأ التحيات والصلاة الإبراهيمية ثم ألتفت يميناً ثم يساراً وأقول:", "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ", "ختام الصلاة المباركة ✓", Color(0xFFD97706))
)

private val KIDS_SHORT_SURAHS = listOf(
    KidsShortSurah(
        number = 1,
        paddedNumber = "001",
        nameAr = "سورة الفاتحة",
        nameEn = "Al-Fatihah",
        ayahCountAr = "٧ آيات",
        textAr = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ ۝ الرَّحْمَٰنِ الرَّحِيمِ ۝ مَالِكِ يَوْمِ الدِّينِ ۝ إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ ۝ اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ ۝ صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
        accentColor = Color(0xFF10B981)
    ),
    KidsShortSurah(
        number = 112,
        paddedNumber = "112",
        nameAr = "سورة الإخلاص",
        nameEn = "Al-Ikhlas",
        ayahCountAr = "٤ آيات",
        textAr = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
        accentColor = Color(0xFF0EA5E9)
    ),
    KidsShortSurah(
        number = 113,
        paddedNumber = "113",
        nameAr = "سورة الفلق",
        nameEn = "Al-Falaq",
        ayahCountAr = "٥ آيات",
        textAr = "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ مِن شَرِّ مَا خَلَقَ ۝ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ۝ وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ ۝ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ",
        accentColor = Color(0xFF8B5CF6)
    ),
    KidsShortSurah(
        number = 114,
        paddedNumber = "114",
        nameAr = "سورة الناس",
        nameEn = "An-Nas",
        ayahCountAr = "٦ آيات",
        textAr = "قُلْ أَعُوذُ بِرَبِّ النَّاسِ ۝ مَلِكِ النَّاسِ ۝ إِلَٰهِ النَّاسِ ۝ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ۝ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ۝ مِنَ الْجِنَّةِ وَالنَّاسِ",
        accentColor = Color(0xFFF59E0B)
    ),
    KidsShortSurah(
        number = 108,
        paddedNumber = "108",
        nameAr = "سورة الكوثر",
        nameEn = "Al-Kawthar",
        ayahCountAr = "٣ آيات",
        textAr = "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ ۝ فَصَلِّ لِرَبِّكَ وَانْحَرْ ۝ إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ",
        accentColor = Color(0xFF14B8A6)
    ),
    KidsShortSurah(
        number = 103,
        paddedNumber = "103",
        nameAr = "سورة العصر",
        nameEn = "Al-Asr",
        ayahCountAr = "٣ آيات",
        textAr = "وَالْعَصْرِ ۝ إِنَّ الْإِنسَانَ لَفِي خُسْرٍ ۝ إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ",
        accentColor = Color(0xFFEC4899)
    ),
    KidsShortSurah(
        number = 110,
        paddedNumber = "110",
        nameAr = "سورة النصر",
        nameEn = "An-Nasr",
        ayahCountAr = "٣ آيات",
        textAr = "إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ ۝ وَرَأَيْتَ النَّاسَ يَدْخُلُونَ فِي دِينِ اللَّهِ أَفْوَاجًا ۝ فَسَبِّحْ بِحَمْدِ رَبِّكَ وَاسْتَغْفِرْهُ إِنَّهُ كَانَ تَوَّابًا",
        accentColor = Color(0xFF059669)
    ),
    KidsShortSurah(
        number = 106,
        paddedNumber = "106",
        nameAr = "سورة قريش",
        nameEn = "Quraysh",
        ayahCountAr = "٤ آيات",
        textAr = "لِإِيلَافِ قُرَيْشٍ ۝ إِيلَافِهِمْ رِحْلَةَ الشِّتَاءِ وَالصَّيْفِ ۝ فَلْيَعْبُدُوا رَبَّ هَٰذَا الْبَيْتِ ۝ الَّذِي أَطْعَمَهُم مِّن جُوعٍ وَآمَنَهُم مِّنْ خَوْفٍ",
        accentColor = Color(0xFFD97706)
    )
)

@Composable
fun KidsIslamicCornerScreen(
    settings: AppSettings,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isArabic = settings.language == AppLanguage.ARABIC
    val isDark = settings.isDarkTheme
    val quranFont = remember { FontFamily(Font(R.font.amiri_quran)) }
    val prefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "kids_corner_prefs") }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Wudu, 1 = Prayer, 2 = Short Surahs
    var starsCount by remember { mutableIntStateOf(prefs.getInt("kids_stars", 0)) }
    var completedWudu by remember {
        val init: Set<String> = prefs.getStringSet("completed_wudu", emptySet())?.filterNotNull()?.toSet() ?: emptySet()
        mutableStateOf(init)
    }
    var completedPrayer by remember {
        val init: Set<String> = prefs.getStringSet("completed_prayer", emptySet())?.filterNotNull()?.toSet() ?: emptySet()
        mutableStateOf(init)
    }
    var memorizedSurahs by remember {
        val init: Set<String> = prefs.getStringSet("memorized_surahs", emptySet())?.filterNotNull()?.toSet() ?: emptySet()
        mutableStateOf(init)
    }

    // Interactive Audio Repeat Player for Short Surahs
    var repeatTarget by remember { mutableIntStateOf(3) } // 1x, 3x, 5x
    var playingSurahNumber by remember { mutableIntStateOf(-1) }
    var currentRepeatRun by remember { mutableIntStateOf(0) }
    var loadingSurahNumber by remember { mutableIntStateOf(-1) }
    val mediaPlayerRef = remember { mutableStateOf<MediaPlayer?>(null) }

    fun stopKidsAudio() {
        playingSurahNumber = -1
        currentRepeatRun = 0
        try {
            mediaPlayerRef.value?.apply {
                if (isPlaying) stop()
                reset()
                release()
            }
        } catch (_: Throwable) {}
        mediaPlayerRef.value = null
    }

    DisposableEffect(Unit) {
        onDispose { stopKidsAudio() }
    }

    fun awardStars(delta: Int, celebrationMsg: String) {
        starsCount = (starsCount + delta).coerceAtLeast(0)
        prefs.edit().putInt("kids_stars", starsCount).apply()
        if (delta > 0) {
            HapticHelper.vibrateCompletion(context)
            Toast.makeText(context, celebrationMsg, Toast.LENGTH_SHORT).show()
        }
    }

    fun playSurahWithRepeat(surah: KidsShortSurah) {
        if (playingSurahNumber == surah.number) {
            stopKidsAudio()
            return
        }
        stopKidsAudio()
        try { com.example.audio.QuranRadioPlayerManager.stop() } catch (_: Throwable) {}
        try { com.example.audio.QuranSurahAudioManager.stopPlaybackOnly() } catch (_: Throwable) {}
        try { com.example.audio.QuranMushafAudioManager.stopPlayback() } catch (_: Throwable) {}
        try { com.example.audio.RealAzkarAudioManager.stop() } catch (_: Throwable) {}
        try { com.example.audio.AudioSynthService.stopSound() } catch (_: Throwable) {}
        loadingSurahNumber = surah.number
        scope.launch {
            val file = fetchKidsSurahAudio(context, surah.paddedNumber)
            loadingSurahNumber = -1
            if (file == null) {
                Toast.makeText(
                    context,
                    if (isArabic) "تعذّر تحميل التلاوة — تحقق من الاتصال" else "Could not download audio",
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }
            fun startPass(passIndex: Int) {
                if (passIndex > repeatTarget) {
                    stopKidsAudio()
                    awardStars(2, if (isArabic) "أحسنت يا بطل! استمعت للسورة $repeatTarget مرات (+٢⭐)" else "Great job! (+2⭐)")
                    return
                }
                try {
                    mediaPlayerRef.value?.release()
                    val mp = MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build()
                        )
                        setDataSource(file.absolutePath)
                        setOnCompletionListener {
                            startPass(passIndex + 1)
                        }
                        prepare()
                        start()
                    }
                    mediaPlayerRef.value = mp
                    playingSurahNumber = surah.number
                    currentRepeatRun = passIndex
                } catch (_: Throwable) {
                    stopKidsAudio()
                }
            }
            startPass(1)
        }
    }

    val rankTitle = when {
        starsCount >= 50 -> if (isArabic) "بطل الإسلام المتميّز 🏆" else "Super Muslim Hero 🏆"
        starsCount >= 25 -> if (isArabic) "حافظ السور الصغير 📖" else "Junior Hafiz 📖"
        starsCount >= 10 -> if (isArabic) "نجم الوضوء والصلاة ⭐" else "Prayer Star ⭐"
        else -> if (isArabic) "برعم الإيمان الصغير 🌱" else "Little Faith Sprout 🌱"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        UnifiedScreenHeader(
            title = if (isArabic) "ركن الطفل المسلم" else "Kids Islamic Corner",
            subtitle = if (isArabic) "تعلّم الوضوء والصلاة وقصار السور بالنجوم والمكافآت" else "Learn Wudu, Prayer & Short Surahs with Stars",
            isArabic = isArabic,
            isDark = isDark,
            leadingIcon = Icons.Default.ChildCare,
            onBack = {
                stopKidsAudio()
                onBack()
            },
            backTestTag = "kids_corner_back_button"
        )

        // Joyful Star Trophy Hero Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF0E6E5D), Color(0xFF158A74), Color(0xFF0D5A6D))
                        )
                    )
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFD54F).copy(alpha = 0.24f))
                                .border(2.dp, Color(0xFFFFD54F), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = Color(0xFFFFE082),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = rankTitle,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp,
                                color = Color.White
                            )
                            Text(
                                text = if (isArabic) "أتمم الخطوات واحفظ السور لتجمع المزيد من النجوم!"
                                else "Complete steps & surahs to collect more stars!",
                                fontSize = 11.5.sp,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFFD54F)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFF6B3E00), modifier = Modifier.size(18.dp))
                            Text(
                                text = "$starsCount",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = Color(0xFF3E2200)
                            )
                        }
                    }
                }
            }
        }

        // 3 Playful Learning Tabs
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = Color(0xFF0E6E5D),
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
                icon = { Icon(Icons.Default.WaterDrop, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text(if (isArabic) "الوضوء" else "Wudu", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("kids_tab_wudu")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text(if (isArabic) "الصلاة" else "Prayer", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("kids_tab_prayer")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                icon = { Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text(if (isArabic) "قصار السور" else "Surahs", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("kids_tab_surahs")
            )
        }

        when (selectedTab) {
            0 -> {
                KidsStepsChecklistTab(
                    steps = WUDU_STEPS,
                    completedIds = completedWudu,
                    isArabic = isArabic,
                    isDark = isDark,
                    starRewardPerStep = 1,
                    progressTitle = if (isArabic) "رحلة الوضوء الصحيح" else "Wudu Journey",
                    onToggleStep = { stepId ->
                        val updated = completedWudu.toMutableSet()
                        if (updated.contains(stepId)) {
                            updated.remove(stepId)
                        } else {
                            updated.add(stepId)
                            awardStars(1, if (isArabic) "أحسنت يا بطل! (+١⭐)" else "Well done! (+1⭐)")
                        }
                        completedWudu = updated
                        prefs.edit().putStringSet("completed_wudu", updated).apply()
                    },
                    onResetAll = {
                        completedWudu = emptySet()
                        prefs.edit().putStringSet("completed_wudu", emptySet()).apply()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
            1 -> {
                KidsStepsChecklistTab(
                    steps = PRAYER_STEPS,
                    completedIds = completedPrayer,
                    isArabic = isArabic,
                    isDark = isDark,
                    starRewardPerStep = 2,
                    progressTitle = if (isArabic) "خطوات الصلاة الخاشعة" else "Prayer Steps",
                    onToggleStep = { stepId ->
                        val updated = completedPrayer.toMutableSet()
                        if (updated.contains(stepId)) {
                            updated.remove(stepId)
                        } else {
                            updated.add(stepId)
                            awardStars(2, if (isArabic) "ما شاء الله! خطوة صلاة رائعة (+٢⭐)" else "Awesome prayer step! (+2⭐)")
                        }
                        completedPrayer = updated
                        prefs.edit().putStringSet("completed_prayer", updated).apply()
                    },
                    onResetAll = {
                        completedPrayer = emptySet()
                        prefs.edit().putStringSet("completed_prayer", emptySet()).apply()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
            else -> {
                // Tab 3: Kids Short Surahs Repeat Memorizer
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF10241D) else Color(0xFFFFFBEB)),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.Repeat, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = if (isArabic) "التكرار للحفظ:" else "Repeat:",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(1, 3, 5).forEach { count ->
                                        FilterChip(
                                            selected = repeatTarget == count,
                                            onClick = {
                                                HapticHelper.vibrateTick(context)
                                                repeatTarget = count
                                            },
                                            label = { Text("${count}x", fontWeight = FontWeight.Bold) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = Color(0xFF0E6E5D),
                                                selectedLabelColor = Color.White
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(KIDS_SHORT_SURAHS, key = { it.number }) { surah ->
                        val isMemorized = memorizedSurahs.contains(surah.paddedNumber)
                        val isPlayingThis = playingSurahNumber == surah.number
                        val isLoadingThis = loadingSurahNumber == surah.number

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDark) Color(0xFF10241D) else Color.White
                            ),
                            border = BorderStroke(
                                width = if (isMemorized) 1.8.dp else 1.dp,
                                color = if (isMemorized) surah.accentColor else surah.accentColor.copy(alpha = 0.35f)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(surah.accentColor.copy(alpha = 0.18f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (isMemorized) "⭐" else "📖",
                                                fontSize = 19.sp
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = if (isArabic) surah.nameAr else surah.nameEn,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 16.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = surah.ayahCountAr,
                                                fontSize = 11.5.sp,
                                                color = surah.accentColor,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    if (isPlayingThis) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = surah.accentColor.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = if (isArabic) "تكرار $currentRepeatRun / $repeatTarget" else "$currentRepeatRun / $repeatTarget",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = surah.accentColor,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isDark) Color(0xFF071813) else Color(0xFFFAF7EE)
                                ) {
                                    Text(
                                        text = surah.textAr,
                                        fontFamily = quranFont,
                                        fontSize = 21.sp,
                                        lineHeight = 38.sp,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            HapticHelper.vibrateTick(context)
                                            playSurahWithRepeat(surah)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp)
                                            .testTag("kids_play_surah_${surah.number}"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isPlayingThis) Color(0xFFDC2626) else surah.accentColor,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        if (isLoadingThis) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                        } else {
                                            Icon(
                                                imageVector = if (isPlayingThis) Icons.Default.Stop else Icons.Default.VolumeUp,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isPlayingThis) (if (isArabic) "إيقاف" else "Stop")
                                                else (if (isArabic) "استماع (${repeatTarget}x)" else "Listen (${repeatTarget}x)"),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            val updated = memorizedSurahs.toMutableSet()
                                            if (updated.contains(surah.paddedNumber)) {
                                                updated.remove(surah.paddedNumber)
                                            } else {
                                                updated.add(surah.paddedNumber)
                                                awardStars(5, if (isArabic) "مبارك يا حافظ القرآن! (+٥⭐)" else "Mabrook! (+5⭐)")
                                            }
                                            memorizedSurahs = updated
                                            prefs.edit().putStringSet("memorized_surahs", updated).apply()
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp)
                                            .testTag("kids_memorize_surah_${surah.number}"),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.2.dp, if (isMemorized) Color(0xFF10B981) else GoldAccent)
                                    ) {
                                        Icon(
                                            imageVector = if (isMemorized) Icons.Default.CheckCircle else Icons.Default.Star,
                                            contentDescription = null,
                                            tint = if (isMemorized) Color(0xFF10B981) else GoldAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = if (isMemorized) (if (isArabic) "تم الحفظ ✓" else "Memorized ✓")
                                            else (if (isArabic) "حفظتها (+٥⭐)" else "Learned (+5⭐)"),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun KidsStepsChecklistTab(
    steps: List<KidsStepItem>,
    completedIds: Set<String>,
    isArabic: Boolean,
    isDark: Boolean,
    starRewardPerStep: Int,
    progressTitle: String,
    onToggleStep: (String) -> Unit,
    onResetAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = if (isDark) Color(0xFF10241D) else Color(0xFFF0FDF4),
                border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$progressTitle (${completedIds.size}/${steps.size})",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (completedIds.isNotEmpty()) {
                            Text(
                                text = if (isArabic) "إعادة التدريب" else "Reset",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onResetAll() }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { (completedIds.size.toFloat() / steps.size).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = Color(0xFF10B981),
                        trackColor = Color(0xFF10B981).copy(alpha = 0.16f)
                    )
                }
            }
        }

        items(steps, key = { it.id }) { step ->
            val isDone = completedIds.contains(step.id)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDone) {
                        if (isDark) Color(0xFF0C223B) else Color(0xFFEAF6F8)
                    } else {
                        if (isDark) Color(0xFF0A1D33) else Color.White
                    }
                ),
                border = BorderStroke(
                    width = if (isDone) 1.6.dp else 0.9.dp,
                    color = if (isDone) Color(0xFF10B981) else step.accentColor.copy(alpha = 0.35f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(step.accentColor.copy(alpha = 0.18f))
                                .border(1.dp, step.accentColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = step.emoji, fontSize = 24.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${step.stepNumber}. ${if (isArabic) step.titleAr else step.titleEn}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = step.countBadgeAr,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = step.accentColor
                            )
                        }
                    }

                    Text(
                        text = step.descriptionAr,
                        fontSize = 13.5.sp,
                        lineHeight = 21.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = step.accentColor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = step.sayThisAr,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 24.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Button(
                        onClick = { onToggleStep(step.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("kids_step_done_${step.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDone) Color(0xFF10B981) else step.accentColor,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.Star,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isDone) {
                                if (isArabic) "أتممت هذه الخطوة بنجاح ✓" else "Completed ✓"
                            } else {
                                if (isArabic) "طبّقتها بنجاح (+${starRewardPerStep}⭐)" else "I Did It! (+${starRewardPerStep}⭐)"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

private suspend fun fetchKidsSurahAudio(
    context: Context,
    paddedSurah: String
): File? = withContext(Dispatchers.IO) {
    val dir = File(context.filesDir, "kids_surahs").apply { mkdirs() }
    val outFile = File(dir, "surah_${paddedSurah}.mp3")
    if (outFile.exists() && outFile.length() > 2000L) return@withContext outFile

    val urls = listOf(
        "https://server10.mp3quran.net/minsh/$paddedSurah.mp3",
        "https://server8.mp3quran.net/afs/$paddedSurah.mp3",
        "https://download.quranicaudio.com/quran/mishaari_raashid_al_3afaasee/$paddedSurah.mp3"
    )
    for (urlStr in urls) {
        try {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 9000
                readTimeout = 14000
                requestMethod = "GET"
            }
            if (conn.responseCode in 200..299) {
                val tmp = File(dir, "surah_${paddedSurah}.tmp")
                conn.inputStream.use { input ->
                    FileOutputStream(tmp).use { output -> input.copyTo(output) }
                }
                conn.disconnect()
                if (tmp.length() > 2000L) {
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
