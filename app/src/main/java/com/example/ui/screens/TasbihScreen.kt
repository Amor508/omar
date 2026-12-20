package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.IslamicAudioEngine
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.SoundType
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.DuaImageShareHelper
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class DhikrPreset(
    val id: String,
    val arabicText: String,
    val englishText: String,
    val categoryAr: String,
    val categoryEn: String,
    val virtueAr: String = "",
    val defaultTarget: Int = 33
)

val DEFAULT_DHIKR_CATALOG = listOf(
    DhikrPreset("istighfar_1", "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ", "Astaghfirullah wa atubu ilayh", "الاستغفار", "Istighfar", "من لزم الاستغفار جعل الله له من كل هم فرجاً", 100),
    DhikrPreset("istighfar_2", "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ الَّذِي لَا إِلَهَ إِلَّا هُوَ الْحَيَّ الْقَيُّومَ وَأَتُوبُ إِلَيْهِ", "Astaghfirullah al-Azeem...", "الاستغفار", "Istighfar", "تُغفر ذنوبه وإن كان فرّ من الزحف", 33),
    DhikrPreset("sayyid_istighfar", "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ", "Sayyid al-Istighfar", "سيد الاستغفار", "Master Istighfar", "من قالها موقناً بها دخل الجنة", 3),
    DhikrPreset("salawat_1", "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ", "Allahumma salli 'ala Muhammad", "الصلاة على النبي", "Salawat", "من صلى عليّ صلاة صلى الله عليه بها عشراً", 100),
    DhikrPreset("salawat_2", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ", "As-Salat Al-Ibrahimiyyah", "الصلاة الإبراهيمية", "Salawat", "الصلاة الإبراهيمية المباركة", 10),
    DhikrPreset("tasbih_subhanallah", "سُبْحَانَ اللَّهِ", "SubhanAllah", "التسبيح", "Tasbih", "تغرس له نخلة في الجنة وتُحط عنه الخطايا", 33),
    DhikrPreset("tasbih_alhamdulillah", "الْحَمْدُ لِلَّهِ", "Alhamdulillah", "التحميد", "Tahmeed", "الحمد لله تملأ الميزان", 33),
    DhikrPreset("tasbih_allahuakbar", "اللَّهُ أَكْبَرُ", "Allahu Akbar", "التكبير", "Takbeer", "أحب الكلام إلى الله", 33),
    DhikrPreset("tasbih_lailahaillallah", "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ", "La ilaha illallah...", "التهليل", "Tahleel", "أفضل ما قاله النبيون، وحرز من الشيطان", 100),
    DhikrPreset("hawqala", "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ", "La hawla wa la quwwata illa billah", "الحوقلة", "Hawqala", "كنز من كنوز الجنة ودواء لـ 99 داء", 100),
    DhikrPreset("dhun_noon", "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ", "La ilaha illa Anta subhanaka inni kuntu minaz-zalimin", "تفريج الهم", "Relief", "دعاء يونس عليه السلام في بطن الحوت", 33),
    DhikrPreset("hasbunallah", "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ", "Hasbunallahu wa ni'mal wakeel", "التوكل", "Trust", "أمان الخائفين وتفريج الشدائد", 100),
    DhikrPreset("tasbih_bihamdihi", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ ، سُبْحَانَ اللَّهِ الْعَظِيمِ", "SubhanAllahi wa bihamdihi...", "التسبيح المضاعف", "Glorification", "خفيفتان على اللسان ثقيلتان في الميزان", 100)
)

data class PostPrayerDhikrStep(
    val stepIndex: Int,
    val titleAr: String,
    val titleEn: String,
    val textAr: String,
    val textEn: String,
    val virtueAr: String,
    val virtueEn: String,
    val targetCount: Int
)

val POST_PRAYER_SEQUENCE = listOf(
    PostPrayerDhikrStep(
        stepIndex = 1,
        titleAr = "1. الاستغفار والسلام",
        titleEn = "1. Istighfar & Peace Invocations",
        textAr = "أَسْتَغْفِرُ اللَّهَ (3 مرات)\nاللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
        textEn = "Astaghfirullah (3x)\nAllahumma Antas-Salam wa minkas-salam, tabarakta ya Dhal-Jalali wal-Ikram",
        virtueAr = "سُنَّة خَادِمَة لِلصَّلَاةِ - كَانَ رَسُولُ اللَّهِ ﷺ إِذَا انْصَرَفَ مِنْ صَلَاتِهِ اسْتَغْفَرَ ثَلَاثًا",
        virtueEn = "Sunnah of the Prophet ﷺ after concluding Salah",
        targetCount = 3
    ),
    PostPrayerDhikrStep(
        stepIndex = 2,
        titleAr = "2. آية الكرسي",
        titleEn = "2. Ayat Al-Kursi",
        textAr = "اللَّهُ لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ وَلَا يَئُودُهُ حِفْظُهُمَا وَهُوَ الْعَلِيُّ الْعَظِيمُ",
        textEn = "Allahu la ilaha illa Huwal-Hayyul-Qayyum...",
        virtueAr = "مَنْ قَرَأَ آيَةَ الْكُرْسِيِّ دُبُرَ كُلِّ صَلَاةٍ مَكْتُوبَةٍ لَمْ يَمْنَعْهُ مِنْ دُخُولِ الْجَنَّةِ إِلَّا أَنْ يَمُوتَ ✨",
        virtueEn = "Nothing stands between whoever recites it after prayer and entering Paradise except death!",
        targetCount = 1
    ),
    PostPrayerDhikrStep(
        stepIndex = 3,
        titleAr = "3. التسبيح",
        titleEn = "3. Tasbih",
        textAr = "سُبْحَانَ اللَّهِ",
        textEn = "SubhanAllah",
        virtueAr = "تُغْرَسُ لَكَ 33 نَخْلَةً فِي الْجَنَّةِ وَتُحَطُّ عَنْكَ الْخَطَايَا 🌴",
        virtueEn = "33 Palms planted for you in Paradise & sins forgiven!",
        targetCount = 33
    ),
    PostPrayerDhikrStep(
        stepIndex = 4,
        titleAr = "4. التحميد",
        titleEn = "4. Tahmeed",
        textAr = "الْحَمْدُ لِلَّهِ",
        textEn = "Alhamdulillah",
        virtueAr = "الْحَمْدُ لِلَّهِ تَمْلَأُ الْمِيزَانَ يَوْمَ الْقِيَامَةِ بِالْخَيْرَاتِ ⚖️",
        virtueEn = "Alhamdulillah fills the scale with heavy good deeds",
        targetCount = 33
    ),
    PostPrayerDhikrStep(
        stepIndex = 5,
        titleAr = "5. التكبير",
        titleEn = "5. Takbeer",
        textAr = "اللَّهُ أَكْبَرُ",
        textEn = "Allahu Akbar",
        virtueAr = "أَحَبُّ الْكَلَامِ إِلَى اللَّهِ تَعَالَى وَعَظَمَةٌ فِي السَّمَاءِ 🌌",
        virtueEn = "Among the most beloved words to Allah Almighty",
        targetCount = 33
    ),
    PostPrayerDhikrStep(
        stepIndex = 6,
        titleAr = "6. تمام المائة",
        titleEn = "6. Completion of 100",
        textAr = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
        textEn = "La ilaha illallahu wahdahu la sharika lah...",
        virtueAr = "غُفِرَتْ خَطَايَاهُ وَإِنْ كَانَتْ مِثْلَ زَبَدِ الْبَحْرِ! 🌊✨",
        virtueEn = "Sins forgiven even if they were as abundant as foam on the ocean!",
        targetCount = 1
    ),
    PostPrayerDhikrStep(
        stepIndex = 7,
        titleAr = "7. المعوذات والإخلاص",
        titleEn = "7. Al-Ikhlas & Al-Mu'awwidhat",
        textAr = "قُلْ هُوَ اللَّهُ أَحَدٌ • قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ • قُلْ أَعُوذُ بِرَبِّ النَّاسِ",
        textEn = "Surah Al-Ikhlas, Al-Falaq & An-Nas",
        virtueAr = "حِرْزٌ وَحِفْظٌ مِنَ الشَّيْطَانِ وَكُلِّ سُوءٍ وَعَيْنٍ دُبُرَ كُلِّ صَلَاةٍ 🛡️",
        virtueEn = "Protection and safeguard against all harm after Salah",
        targetCount = 1
    )
)

@Composable
fun TasbihScreen(
    tasbihCount: Int,
    tasbihTarget: Int,
    phraseIndex: Int,
    phrasesAr: List<String>,
    phrasesEn: List<String>,
    settings: AppSettings,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    val isArabic = settings.language == AppLanguage.ARABIC
    val context = LocalContext.current
    val audioEngine = remember { IslamicAudioEngine.getInstance(context) }

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Post-Prayer Azkar Interactive, 1: General Digital Tasbih

    androidx.activity.compose.BackHandler(enabled = onBack != null) {
        if (selectedTab != 0) {
            selectedTab = 0
        } else {
            onBack?.invoke()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Streamlined Emerald Header + Integrated Segmented Mode Switcher
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF061529),
                            Color(0xFF10365C)
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (onBack != null) {
                    IconButton(
                        onClick = {
                            if (selectedTab != 0) {
                                selectedTab = 0
                            } else {
                                onBack.invoke()
                            }
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.11f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isArabic) "رجوع" else "Back",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.18f))
                            .border(1.dp, GoldAccent.copy(alpha = 0.8f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mosque,
                            contentDescription = null,
                            tint = GoldAccentLight,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isArabic) "المسبحة وأذكار الصلاة" else "Tasbih & Post-Prayer",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontSize = 17.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isArabic) "الذكر المأثور بعد الصلاة والتسبيح الحر" else "Authentic post-prayer & open dhikr counter",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = GoldAccentLight.copy(alpha = 0.9f),
                            fontSize = 11.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Sleek Segmented Mode Switcher
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.09f),
                border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val tabs = listOf(
                        0 to (if (isArabic) "أذكار ما بعد الصلاة" else "Post-Prayer Azkar"),
                        1 to (if (isArabic) "المسبحة المفتوحة" else "Free Tasbih")
                    )
                    tabs.forEach { (idx, label) ->
                        val isSelected = selectedTab == idx
                        Surface(
                            onClick = { selectedTab = idx },
                            shape = RoundedCornerShape(11.dp),
                            color = if (isSelected) GoldAccent else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (isSelected) Color(0xFF061529) else Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        if (selectedTab == 0) {
            // TAB 0: INTERACTIVE POST-PRAYER AZKAR SEQUENCE
            PostPrayerInteractiveView(settings = settings, isArabic = isArabic, audioEngine = audioEngine)
        } else {
            // TAB 1: GENERAL OPEN DIGITAL TASBIH
            GeneralFreeTasbihView(settings = settings, isArabic = isArabic, audioEngine = audioEngine)
        }
    }
}

@Composable
fun PostPrayerInteractiveView(
    settings: AppSettings,
    isArabic: Boolean,
    audioEngine: IslamicAudioEngine
) {
    val context = LocalContext.current
    val view = androidx.compose.ui.platform.LocalView.current
    var currentStepIdx by remember { mutableIntStateOf(0) }
    var currentStepCount by remember { mutableIntStateOf(0) }
    var isVibrationEnabled by remember { mutableStateOf(true) }
    var isSoundEnabled by remember { mutableStateOf(false) }
    var isSequenceCompleted by remember { mutableStateOf(false) }

    val activeStep = POST_PRAYER_SEQUENCE[currentStepIdx]
    val isStepDone = currentStepCount >= activeStep.targetCount

    val isWeakDevice = settings.devicePerformanceTier == com.example.model.DevicePerformanceTier.WEAK
    val scaleProgress by animateFloatAsState(
        targetValue = if (isWeakDevice) 1f else 1f + ((currentStepCount % 33) * 0.004f),
        animationSpec = tween(durationMillis = if (isWeakDevice) 0 else 100),
        label = "postPrayerScale"
    )

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Step Progress Bar
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "مرحلة ${currentStepIdx + 1} من ${POST_PRAYER_SEQUENCE.size}: ${activeStep.titleAr}" else "Step ${currentStepIdx + 1} of ${POST_PRAYER_SEQUENCE.size}: ${activeStep.titleEn}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                    )

                    IconButton(
                        onClick = {
                            currentStepIdx = 0
                            currentStepCount = 0
                            isSequenceCompleted = false
                        },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = if (isArabic) "إعادة" else "Reset", tint = MaterialTheme.colorScheme.outline)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Steps indicators
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    POST_PRAYER_SEQUENCE.forEachIndexed { idx, step ->
                        val isCurrent = idx == currentStepIdx
                        val isPassed = idx < currentStepIdx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isPassed -> Color(0xFF10B981)
                                        isCurrent -> GoldAccent
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                        )
                    }
                }
            }
        }

        if (isSequenceCompleted) {
            // CELEBRATION CARD FOR COMPLETING ALL POST-PRAYER AZKAR
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0B223C)),
                border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.65f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = "Success", tint = GoldAccent, modifier = Modifier.size(52.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isArabic) "تَمَّتْ أَذْكَارُ الصَّلَاةِ بِنَجَاحٍ! 🎉" else "Post-Prayer Azkar Completed! 🎉",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 22.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isArabic) "تقبّل الله صلاتك وصالح أعمالك. غُفرت ذنوبك وحُفظت في يومك أجمع بفضل الله تعالى." else "May Allah accept your prayer and supplications!",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            currentStepIdx = 0
                            currentStepCount = 0
                            isSequenceCompleted = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color(0xFF0C1410))
                    ) {
                        Text(if (isArabic) "إعادة الأذكار" else "Restart Azkar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // ACTIVE STEP CARD WITH VIRTUE (تحفيز بالفضل)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = activeStep.textAr,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            lineHeight = 34.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Virtue Banner (تحفيز)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(GoldAccent.copy(alpha = 0.12f))
                            .border(0.8.dp, GoldAccent.copy(alpha = 0.32f), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = activeStep.virtueAr,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (settings.isDarkTheme) GoldAccentLight else Color(0xFF7A5800),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
            }

            // BIG CIRCULAR BEAD COUNTER WITH PROGRESS ARC
            val progressPercent = (currentStepCount.toFloat() / activeStep.targetCount).coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .size(240.dp)
                    .scale(scaleProgress)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF1E7B8C),
                                Color(0xFF144E6E),
                                Color(0xFF071B33)
                            )
                        )
                    )
                    .border(
                        width = if (isStepDone) 5.dp else 3.5.dp,
                        color = if (isStepDone) Color(0xFF10B981) else GoldAccent,
                        shape = CircleShape
                    )
                    .clickable {
                        if (currentStepCount < activeStep.targetCount) {
                            currentStepCount++

                            // Haptic feedback
                            if (isVibrationEnabled) {
                                triggerHaptic(context, if (currentStepCount == activeStep.targetCount) 60 else 25)
                            }

                            // Subtle click sound only if explicitly enabled by user (never play voice clip on every tap)
                            if (isSoundEnabled) {
                                try {
                                    view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
                                } catch (_: Throwable) {}
                            }

                            // Auto advance when step target reached
                            if (currentStepCount >= activeStep.targetCount) {
                                if (currentStepIdx < POST_PRAYER_SEQUENCE.size - 1) {
                                    currentStepIdx++
                                    currentStepCount = 0
                                } else {
                                    isSequenceCompleted = true
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                // Circular Progress Ring Canvas
                Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                    val strokeWidth = 8.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val radius = diameter / 2
                    val centerOffset = Offset(size.width / 2, size.height / 2)

                    // Track
                    drawCircle(
                        color = Color.White.copy(alpha = 0.15f),
                        radius = radius,
                        center = centerOffset,
                        style = Stroke(width = strokeWidth)
                    )

                    // Progress Arc
                    drawArc(
                        color = GoldAccent,
                        startAngle = -90f,
                        sweepAngle = 360f * progressPercent,
                        useCenter = false,
                        topLeft = Offset(centerOffset.x - radius, centerOffset.y - radius),
                        size = Size(diameter, diameter),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Decorative Beads
                    val beadCount = activeStep.targetCount.coerceAtMost(33)
                    for (i in 0 until beadCount) {
                        val angleDeg = -90f + (360f / beadCount) * i
                        val angleRad = angleDeg * (PI / 180f).toFloat()
                        val beadX = centerOffset.x + (radius - 14.dp.toPx()) * cos(angleRad)
                        val beadY = centerOffset.y + (radius - 14.dp.toPx()) * sin(angleRad)

                        val isBeadLit = i < (currentStepCount * beadCount / activeStep.targetCount)
                        drawCircle(
                            color = if (isBeadLit) GoldAccent else Color.White.copy(alpha = 0.25f),
                            radius = if (isBeadLit) 4.5.dp.toPx() else 3.dp.toPx(),
                            center = Offset(beadX, beadY)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$currentStepCount",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            fontSize = 62.sp
                        )
                    )

                    Text(
                        text = if (isStepDone) {
                            if (isArabic) "اكتمل الذكر ✓" else "Completed ✓"
                        } else {
                            if (isArabic) "الهدف: ${activeStep.targetCount}" else "Target: ${activeStep.targetCount}"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = if (isStepDone) Color(0xFF10B981) else GoldAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (isArabic) "اضغط للتسبيح" else "Tap to count",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.8f), fontSize = 11.5.sp)
                    )
                }
            }

            // CONTROLS ROW
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Skip / Next Step
                OutlinedButton(
                    onClick = {
                        if (currentStepIdx < POST_PRAYER_SEQUENCE.size - 1) {
                            currentStepIdx++
                            currentStepCount = 0
                        } else {
                            isSequenceCompleted = true
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isArabic) "التالي" else "Next", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                // Direct Increment Button
                Button(
                    onClick = {
                        if (currentStepCount < activeStep.targetCount) {
                            currentStepCount++
                            if (isVibrationEnabled) triggerHaptic(context, 25)
                            if (isSoundEnabled) {
                                try {
                                    view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
                                } catch (_: Throwable) {}
                            }

                            if (currentStepCount >= activeStep.targetCount) {
                                if (currentStepIdx < POST_PRAYER_SEQUENCE.size - 1) {
                                    currentStepIdx++
                                    currentStepCount = 0
                                } else {
                                    isSequenceCompleted = true
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isArabic) "+1 تسبيح" else "+1 Count", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                // Toggles
                IconButton(
                    onClick = { isVibrationEnabled = !isVibrationEnabled },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (isVibrationEnabled) GoldAccent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        Icons.Default.Vibration,
                        contentDescription = if (isArabic) "الاهتزاز" else "Vibrate",
                        tint = if (isVibrationEnabled) GoldAccent else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(19.dp)
                    )
                }

                IconButton(
                    onClick = { isSoundEnabled = !isSoundEnabled },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (isSoundEnabled) GoldAccent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        Icons.Default.VolumeUp,
                        contentDescription = if (isArabic) "الصوت" else "Sound",
                        tint = if (isSoundEnabled) GoldAccent else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun GeneralFreeTasbihView(
    settings: AppSettings,
    isArabic: Boolean,
    audioEngine: IslamicAudioEngine
) {
    val context = LocalContext.current

    var selectedPreset by remember { mutableStateOf(DEFAULT_DHIKR_CATALOG.first()) }
    var isCustomDhikr by remember { mutableStateOf(false) }
    var showCustomInput by remember { mutableStateOf(false) }
    var customDhikrInput by remember { mutableStateOf("") }
    var customTarget by remember { mutableIntStateOf(selectedPreset.defaultTarget) }
    var freeCount by remember { mutableIntStateOf(0) }
    var isVibrationEnabled by remember { mutableStateOf(true) }
    var showShareStudio by remember { mutableStateOf(false) }

    val activeDhikrText = if (isCustomDhikr) {
        customDhikrInput.ifEmpty { if (isArabic) "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ" else "Astaghfirullah" }
    } else {
        if (isArabic) selectedPreset.arabicText else selectedPreset.englishText
    }

    val activeVirtueText = if (!isCustomDhikr) selectedPreset.virtueAr else ""

    val isWeakDevice = settings.devicePerformanceTier == com.example.model.DevicePerformanceTier.WEAK
    val scaleProgress by animateFloatAsState(
        targetValue = if (isWeakDevice) 1f else 1f + ((freeCount % 33) * 0.003f),
        animationSpec = tween(durationMillis = if (isWeakDevice) 0 else 100),
        label = "freeScale"
    )

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Dhikr Carousel
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isArabic) "اختر الذكر للتسبيح:" else "Select Dhikr:",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )

                OutlinedButton(
                    onClick = { showCustomInput = !showCustomInput },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Custom", modifier = Modifier.size(14.dp), tint = GoldAccent)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isArabic) "ذكر مخصص" else "Custom",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dhikr Chips Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(DEFAULT_DHIKR_CATALOG) { preset ->
                    val isSelected = !isCustomDhikr && selectedPreset.id == preset.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                width = if (isSelected) 1.5.dp else 0.dp,
                                color = if (isSelected) GoldAccent else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                isCustomDhikr = false
                                showCustomInput = false
                                selectedPreset = preset
                                customTarget = preset.defaultTarget
                                freeCount = 0
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isArabic) preset.categoryAr else preset.categoryEn,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (preset.arabicText.length > 25) preset.arabicText.take(23) + "..." else preset.arabicText,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Custom Dhikr Collapsible
        AnimatedVisibility(visible = showCustomInput) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    OutlinedTextField(
                        value = customDhikrInput,
                        onValueChange = { customDhikrInput = it },
                        placeholder = { Text(if (isArabic) "اكتب ذكرك أو استغفارك هنا..." else "Type custom dhikr...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (customDhikrInput.isNotBlank()) {
                                isCustomDhikr = true
                                freeCount = 0
                                showCustomInput = false
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color(0xFF0C1410)),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(if (isArabic) "اعتماد الذكر للتسبيح ✓" else "Set Dhikr ✓", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }

        // Active Dhikr Display Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = activeDhikrText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 32.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                )

                if (activeVirtueText.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• $activeVirtueText",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Target Selector Chips & Image Share
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "الهدف:" else "Target:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        listOf(33, 100, 1000).forEach { goal ->
                            val isSelected = customTarget == goal
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) GoldAccent else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { customTarget = goal }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "$goal",
                                    color = if (isSelected) Color(0xFF0C1410) else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { showShareStudio = true },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(Icons.Default.Image, contentDescription = "Share", modifier = Modifier.size(14.dp), tint = EmeraldPrimary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isArabic) "مشاركة بطاقة" else "Share Card", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                    }
                }
            }
        }

        // BIG FREE BEAD COUNTER WITH LIVE PROGRESS RING
        val isTargetReached = freeCount >= customTarget
        val ringSweep by animateFloatAsState(
            targetValue = (freeCount.toFloat() / customTarget.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) * 360f,
            animationSpec = tween(durationMillis = if (isWeakDevice) 0 else 220),
            label = "freeRingSweep"
        )

        Box(
            modifier = Modifier
                .size(246.dp)
                .scale(scaleProgress),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 8.dp.toPx()
                val inset = strokeWidth / 2f
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                drawArc(
                    color = GoldAccent.copy(alpha = 0.18f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    color = if (isTargetReached) Color(0xFF10B981) else GoldAccent,
                    startAngle = -90f,
                    sweepAngle = ringSweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            Box(
                modifier = Modifier
                    .size(218.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF1E7B8C),
                                Color(0xFF144E6E),
                                Color(0xFF071B33)
                            )
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (isTargetReached) Color(0xFF10B981) else GoldAccent.copy(alpha = 0.7f),
                        shape = CircleShape
                    )
                    .clickable {
                        freeCount++
                        if (isVibrationEnabled) triggerHaptic(context, 28)
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$freeCount",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            fontSize = 58.sp
                        )
                    )

                    Text(
                        text = if (isTargetReached) {
                            if (isArabic) "اكتمل الهدف ($customTarget) ✓" else "Target Reached ✓"
                        } else {
                            if (isArabic) "الهدف: $customTarget" else "Target: $customTarget"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = if (isTargetReached) Color(0xFF34D399) else GoldAccentLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (isArabic) "اضغط للتسبيح" else "Tap to count",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.75f), fontSize = 11.5.sp)
                    )
                }
            }
        }

        // CLEAN 2-BUTTON UTILITY ROW
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { freeCount = 0 },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isArabic) "تصفير العداد" else "Reset", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            OutlinedButton(
                onClick = { isVibrationEnabled = !isVibrationEnabled },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
            ) {
                Icon(
                    Icons.Default.Vibration,
                    contentDescription = null,
                    tint = if (isVibrationEnabled) GoldAccent else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isArabic) { if (isVibrationEnabled) "الاهتزاز: مفعّل" else "الاهتزاز: متوقف" } else { if (isVibrationEnabled) "Vibrate ON" else "Vibrate OFF" },
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        if (showShareStudio) {
            com.example.ui.components.DuaCardShareDialog(
                title = if (isArabic) "تسبيح واستغفار" else "Tasbih & Istighfar",
                arabicText = activeDhikrText,
                sourceOrVirtue = activeVirtueText,
                isArabic = isArabic,
                onDismiss = { showShareStudio = false }
            )
        }
    }
}

private fun triggerHaptic(context: Context, ms: Long = 28) {
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
    if (vibrator.hasVibrator()) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(ms)
        }
    }
}
