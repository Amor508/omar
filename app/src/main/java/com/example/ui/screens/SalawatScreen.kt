package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import com.example.util.DirectBootStorage
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioSynthService
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.SoundType
import com.example.service.SalawatReminderReceiver
import com.example.ui.components.SalawatIntervalSelector
import com.example.ui.components.UnifiedScreenHeader
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.DuaImageShareHelper
import com.example.util.HapticHelper
import java.time.DayOfWeek
import java.time.LocalDate

private data class SalawatFormulaSpec(
    val sound: SoundType,
    val formulaAr: String,
    val formulaEn: String,
    val virtueAr: String,
    val virtueEn: String
)

private data class SalawatHadithItem(
    val textAr: String,
    val textEn: String,
    val sourceAr: String,
    val sourceEn: String
)

@Composable
fun SalawatScreen(
    settings: AppSettings,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    onPlaySound: (SoundType) -> Unit,
    onStopSound: () -> Unit,
    onUpdateSettings: (AppSettings) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val isArabic = settings.language == AppLanguage.ARABIC
    val isDark = settings.isDarkTheme
    val accentColor = if (isDark) GoldAccentLight else EmeraldPrimary

    val trackerPrefs = remember {
        DirectBootStorage.getSharedPreferences(context, "worship_tracker_prefs")
    }
    val todayKey = remember { LocalDate.now().toString() }
    var dailyCount by remember(todayKey) {
        mutableIntStateOf(trackerPrefs.getInt("salawat_count_$todayKey", 0))
    }
    var lifetimeCount by remember {
        mutableIntStateOf(trackerPrefs.getInt("salawat_total_lifetime", trackerPrefs.getInt("salawat_count_$todayKey", 0)))
    }
    var dailyGoal by remember {
        mutableIntStateOf(trackerPrefs.getInt("salawat_daily_goal", 100).coerceAtLeast(10))
    }

    val isFriday = remember { LocalDate.now().dayOfWeek == DayOfWeek.FRIDAY }

    val formulas = remember {
        listOf(
            SalawatFormulaSpec(
                sound = SoundType.SALAWAT_SALLI_ALA_MUHAMMAD,
                formulaAr = "صَلِّ عَلَى مُحَمَّدٍ ﷺ",
                formulaEn = "Salli 'ala Muhammad ﷺ",
                virtueAr = "نداء قصير محفّز لتعطير اللسان بالصلاة على الحبيب ﷺ",
                virtueEn = "Short uplifting call to send blessings upon the Prophet ﷺ"
            ),
            SalawatFormulaSpec(
                sound = SoundType.SALAWAT_SAYYIDINA_MUHAMMAD,
                formulaAr = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِينَ",
                formulaEn = "Allahumma Salli wa Sallim wa Barik 'ala Sayyidina Muhammad wa 'ala alihi wa sahbihi ajma'in",
                virtueAr = "من أجمع الصيغ اللطيفة لدوام الذكر في الصباح والمساء",
                virtueEn = "Beloved comprehensive formula for daily remembrance"
            ),
            SalawatFormulaSpec(
                sound = SoundType.SALAWAT_IBRAHIMIYYAH_SHORT,
                formulaAr = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
                formulaEn = "Allahumma Salli 'ala Muhammadin wa 'ala ali Muhammad kama sallayta 'ala Ibrahima wa 'ala ali Ibrahim innaka Hamidun Majid",
                virtueAr = "النصف الأول من الصلاة الإبراهيمية المأثورة في الصحيحين",
                virtueEn = "First half of the authentic Salawat Ibrahimiyyah"
            ),
            SalawatFormulaSpec(
                sound = SoundType.SALAWAT_IBRAHIMIYYAH_FULL,
                formulaAr = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ، اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
                formulaEn = "O Allah, send prayers and blessings upon Muhammad and the family of Muhammad as You sent prayers and blessings upon Ibrahim and the family of Ibrahim.",
                virtueAr = "أكمل وأفضل صيغ الصلاة على النبي ﷺ كما علّمها أصحابه رضوان الله عليهم",
                virtueEn = "The complete & highest Sunnah formula taught by the Prophet ﷺ"
            ),
            SalawatFormulaSpec(
                sound = SoundType.SALAWAT_AHL_ALBAYT,
                formulaAr = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِهِ وَأَصْحَابِهِ وَأَهْلِ بَيْتِهِ أَجْمَعِينَ",
                formulaEn = "Allahumma Salli 'ala Muhammadin wa 'ala alihi wa ashabihi wa ahli baytihi ajma'in",
                virtueAr = "صيغة جامعة تشمل آل البيت والصحابة الكرام بصوت خاشع مدمج",
                virtueEn = "Blessings encompassing the Prophet ﷺ, his Household and Companions"
            )
        )
    }

    var activeFormulaIndex by remember { mutableIntStateOf(1) }
    val activeFormula = formulas.getOrElse(activeFormulaIndex) { formulas.first() }

    val hadiths = remember {
        listOf(
            SalawatHadithItem(
                textAr = "«مَنْ صَلَّى عَلَيَّ صَلَاةً صَلَّى اللَّهُ عَلَيْهِ بِهَا عَشْرًا»",
                textEn = "\"Whoever sends one blessing upon me, Allah sends ten blessings upon him.\"",
                sourceAr = "رواه مسلم",
                sourceEn = "Sahih Muslim"
            ),
            SalawatHadithItem(
                textAr = "«أَوْلَى النَّاسِ بِي يَوْمَ الْقِيَامَةِ أَكْثَرُهُمْ عَلَيَّ صَلَاةً»",
                textEn = "\"The closest of people to me on the Day of Resurrection will be those who sent the most blessings upon me.\"",
                sourceAr = "رواه الترمذي وحسّنه",
                sourceEn = "Jami' at-Tirmidhi"
            ),
            SalawatHadithItem(
                textAr = "«إِنَّ مِنْ أَفْضَلِ أَيَّامِكُمْ يَوْمَ الْجُمُعَةِ، فَأَكْثِرُوا عَلَيَّ مِنَ الصَّلَاةِ فِيهِ، فَإِنَّ صَلَاتَكُمْ مَعْرُوضَةٌ عَلَيَّ»",
                textEn = "\"Among the best of your days is Friday; so send abundant blessings upon me on that day, for your blessings are presented to me.\"",
                sourceAr = "رواه أبو داود والنسائي",
                sourceEn = "Sunan Abi Dawud"
            ),
            SalawatHadithItem(
                textAr = "«إِذًا تُكْفَى هَمَّكَ، وَيُغْفَرُ لَكَ ذَنْبُكَ» (لمن جعل صلاته كلها صلاةً على النبي ﷺ)",
                textEn = "\"Then your worries will be sufficed and your sins forgiven.\"",
                sourceAr = "رواه الترمذي وأحمد",
                sourceEn = "At-Tirmidhi & Ahmad"
            )
        )
    }

    fun incrementSalawatCount() {
        HapticHelper.vibrateTick(context)
        val nextDaily = dailyCount + 1
        val nextLifetime = lifetimeCount + 1
        dailyCount = nextDaily
        lifetimeCount = nextLifetime
        trackerPrefs.edit()
            .putInt("salawat_count_$todayKey", nextDaily)
            .putInt("salawat_total_lifetime", nextLifetime)
            .apply()
        if (nextDaily == dailyGoal) {
            Toast.makeText(
                context,
                if (isArabic) "ما شاء الله! أتممت هدفك اليومي ($dailyGoal صلاة على النبي ﷺ)" else "MashaAllah! Daily goal ($dailyGoal Salawat) reached!",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val progressFraction by animateFloatAsState(
        targetValue = (dailyCount.toFloat() / dailyGoal.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 280),
        label = "salawat_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        UnifiedScreenHeader(
            title = if (isArabic) "الصلاة على النبي ﷺ" else "Salawat on the Prophet ﷺ",
            subtitle = if (isArabic) "أوراد مأثورة • ٥ أصوات أوفلاين • تذكير دوري" else "Formulas • 5 Offline Voices • Reminders",
            isArabic = isArabic,
            isDark = isDark,
            leadingIcon = Icons.Default.AutoAwesome,
            onBack = onBack,
            backTestTag = "salawat_back_button",
            trailingContent = {
                if (isAudioPlaying) {
                    IconButton(
                        onClick = onStopSound,
                        modifier = Modifier.testTag("salawat_header_stop_audio")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDC2626).copy(alpha = 0.85f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = if (isArabic) "إيقاف الصوت" else "Stop Sound",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 700.dp)
                    .testTag("salawat_lazy_column"),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Friday Banner when applicable
                if (isFriday) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = GoldAccent.copy(alpha = 0.16f)),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("✨", fontSize = 22.sp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isArabic) "يوم الجمعة المبارك • الإكثار من الصلاة على النبي ﷺ" else "Blessed Friday • Multiply Your Salawat ﷺ",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = accentColor
                                        )
                                    )
                                    Text(
                                        text = if (isArabic) "«أكثروا من الصلاة عليّ يوم الجمعة وليلة الجمعة» — تُعرض صلاتكم عليه ﷺ"
                                        else "\"Send abundant blessings upon me on Friday\" — your Salawat is presented to him ﷺ",
                                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    )
                                }
                            }
                        }
                    }
                }

                // 1. Hero Interactive Counter + Active Formula Card
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.45f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF071D26), Color(0xFF0B3A34), Color(0xFF062520))
                                    )
                                )
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (isArabic) "رصيد اليوم: $dailyCount / $dailyGoal" else "Today: $dailyCount / $dailyGoal",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = GoldAccentLight,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        modifier = Modifier.testTag("salawat_daily_count_text")
                                    )
                                    Text(
                                        text = if (isArabic) "الإجمالي التراكمي: $lifetimeCount ﷺ" else "Lifetime Total: $lifetimeCount ﷺ",
                                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.78f))
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        dailyCount = 0
                                        trackerPrefs.edit().putInt("salawat_count_$todayKey", 0).apply()
                                    },
                                    modifier = Modifier.testTag("salawat_reset_daily_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = if (isArabic) "تصفير عداد اليوم" else "Reset today's counter",
                                        tint = Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            // Active Formula Box
                            Text(
                                text = if (isArabic) activeFormula.formulaAr else activeFormula.formulaEn,
                                fontFamily = if (isArabic) AmiriFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                                fontSize = if (isArabic) 21.sp else 15.sp,
                                lineHeight = if (isArabic) 34.sp else 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Interactive Tap Ring
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(164.dp)
                                    .clip(CircleShape)
                                    .clickable { incrementSalawatCount() }
                                    .testTag("salawat_tap_counter_btn")
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val strokeWidth = 10.dp.toPx()
                                    drawArc(
                                        color = Color.White.copy(alpha = 0.14f),
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = GoldAccent,
                                        startAngle = -90f,
                                        sweepAngle = 360f * progressFraction,
                                        useCenter = false,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(134.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                listOf(Color(0xFF17665B), Color(0xFF0A332D))
                                            )
                                        )
                                        .border(1.dp, GoldAccent.copy(alpha = 0.6f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = dailyCount.toString(),
                                            fontSize = 34.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = GoldAccentLight
                                        )
                                        Text(
                                            text = if (isArabic) "اضغط للصلاة ﷺ" else "Tap for Salawat ﷺ",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                    }
                                }
                            }

                            // Goal Selector Chips
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isArabic) "الهدف اليومي:" else "Daily Goal:",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.8f)),
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                listOf(100, 300, 1000).forEach { goal ->
                                    val selected = dailyGoal == goal
                                    Surface(
                                        onClick = {
                                            dailyGoal = goal
                                            trackerPrefs.edit().putInt("salawat_daily_goal", goal).apply()
                                        },
                                        modifier = Modifier
                                            .padding(horizontal = 4.dp)
                                            .minimumInteractiveComponentSize(),
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) GoldAccent else Color.White.copy(alpha = 0.1f),
                                        border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.55f))
                                    ) {
                                        Text(
                                            text = "$goal",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (selected) Color(0xFF061628) else Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Periodic Offline Reminder Settings Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onUpdateSettings(settings.copy(isSalawatReminderEnabled = !settings.isSalawatReminderEnabled))
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f).padding(end = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(accentColor.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.NotificationsActive,
                                            contentDescription = null,
                                            tint = accentColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = if (isArabic) "التذكير الدوري بالصلاة على النبي ﷺ" else "Periodic Salawat Reminder",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
                                        )
                                        Text(
                                            text = if (settings.isSalawatReminderEnabled) {
                                                val intervalText = settings.formatSalawatInterval(isArabic)
                                                if (isArabic) "نشط كل $intervalText • بصوت حقيقي أوفلاين"
                                                else "Active every $intervalText • Offline voice"
                                            } else {
                                                if (isArabic) "مغلق حالياً — فعّله لتذكيرك بصوت حقيقي كل فترة"
                                                else "Disabled — turn on for periodic offline voice reminders"
                                            },
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = if (settings.isSalawatReminderEnabled) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                    }
                                }
                                Switch(
                                    checked = settings.isSalawatReminderEnabled,
                                    onCheckedChange = { enabled ->
                                        onUpdateSettings(settings.copy(isSalawatReminderEnabled = enabled))
                                    },
                                    modifier = Modifier.testTag("salawat_screen_reminder_toggle")
                                )
                            }

                            SalawatIntervalSelector(
                                settings = settings,
                                isArabic = isArabic,
                                isDark = isDark,
                                accentColor = accentColor,
                                tagPrefix = "salawat_screen",
                                onSelectInterval = { mins ->
                                    onUpdateSettings(
                                        settings.copy(
                                            salawatIntervalMinutes = mins,
                                            isSalawatReminderEnabled = true
                                        )
                                    )
                                }
                            )

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                            // Auto-rotate toggle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onUpdateSettings(settings.copy(isSalawatVariedVoicesEnabled = !settings.isSalawatVariedVoicesEnabled))
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                    Text(
                                        text = if (isArabic) "تنويع الأصوات الخمسة تلقائياً" else "Auto-Rotate All 5 Voices",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = if (isArabic) "يبدّل بين جميع الصيغ الخمسة مع كل تذكير دوري" else "Rotates through all 5 offline voices on each alert",
                                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    )
                                }
                                Switch(
                                    checked = settings.isSalawatVariedVoicesEnabled,
                                    onCheckedChange = { onUpdateSettings(settings.copy(isSalawatVariedVoicesEnabled = it)) },
                                    modifier = Modifier.testTag("salawat_screen_varied_toggle")
                                )
                            }

                            // Friday intensive toggle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onUpdateSettings(settings.copy(isSalawatFridayIntensiveEnabled = !settings.isSalawatFridayIntensiveEnabled))
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                    Text(
                                        text = if (isArabic) "مضاعفة التذكير يوم الجمعة ﷺ" else "Double Reminder Frequency on Fridays ﷺ",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = if (isArabic) "تقليص الفاصل للنصف يوم الجمعة (بحد أدنى دقيقة واحدة)" else "Halves the reminder interval on Fridays (min 1 min)",
                                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    )
                                }
                                Switch(
                                    checked = settings.isSalawatFridayIntensiveEnabled,
                                    onCheckedChange = { onUpdateSettings(settings.copy(isSalawatFridayIntensiveEnabled = it)) },
                                    modifier = Modifier.testTag("salawat_screen_friday_toggle")
                                )
                            }

                            Button(
                                onClick = {
                                    SalawatReminderReceiver.showSalawatNotification(
                                        context = context,
                                        isTestPreview = true
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("salawat_screen_test_notif_btn"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = if (isDark) Color(0xFF061529) else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isArabic) "جرّب إشعار وصوت التذكير الآن" else "Test Salawat Notification & Voice Now",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isDark) Color(0xFF061529) else Color.White
                                )
                            }
                        }
                    }
                }

                // 3. Section Header: 5 Offline Salawat Voices & Authentic Formulas
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(18.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(GoldAccent)
                        )
                        Text(
                            text = if (isArabic) "الصيغ والأصوات الحقيقية المدمجة بدون نت (٥ أصوات)" else "5 Authentic Offline Salawat Voices & Formulas",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = accentColor
                            )
                        )
                    }
                }

                items(formulas.indices.toList(), key = { formulas[it].sound.id }) { index ->
                    val spec = formulas[index]
                    val isPlayingThis = isAudioPlaying && currentlyPlayingSound == spec.sound
                    val isSelectedReminderVoice = settings.selectedSalawatSound == spec.sound
                    val isActiveCard = activeFormulaIndex == index

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isActiveCard) {
                                accentColor.copy(alpha = if (isDark) 0.14f else 0.08f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            width = if (isPlayingThis || isActiveCard) 1.4.dp else 0.8.dp,
                            color = when {
                                isPlayingThis -> GoldAccent
                                isActiveCard -> accentColor
                                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { activeFormulaIndex = index }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = if (isArabic) spec.sound.titleAr else spec.sound.titleEn,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = accentColor
                                        )
                                    )
                                    Text(
                                        text = if (isArabic) "صوت حقيقي مدمج • بدون نت ✓" else "Bundled human voice • Offline ✓",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        activeFormulaIndex = index
                                        if (isPlayingThis) onStopSound() else onPlaySound(spec.sound)
                                    },
                                    modifier = Modifier.testTag("salawat_screen_play_${spec.sound.id}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(if (isPlayingThis) Color(0xFFDC2626) else accentColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isPlayingThis) Icons.Default.Stop else Icons.Default.PlayArrow,
                                            contentDescription = if (isArabic) "تشغيل أو إيقاف الصوت" else "Play or Stop",
                                            tint = if (isPlayingThis) Color.White else if (isDark) Color(0xFF061529) else Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = if (isArabic) spec.formulaAr else spec.formulaEn,
                                fontFamily = if (isArabic) AmiriFontFamily else MaterialTheme.typography.bodyLarge.fontFamily,
                                fontSize = if (isArabic) 19.sp else 14.sp,
                                lineHeight = if (isArabic) 31.sp else 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = if (isArabic) spec.virtueAr else spec.virtueEn,
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        onUpdateSettings(settings.copy(selectedSalawatSound = spec.sound))
                                        Toast.makeText(
                                            context,
                                            if (isArabic) "تم اعتماد «${spec.sound.titleAr}» للتذكير" else "Selected ${spec.sound.titleEn}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("salawat_screen_select_${spec.sound.id}"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isSelectedReminderVoice) accentColor.copy(alpha = 0.16f) else Color.Transparent
                                    ),
                                    border = BorderStroke(1.dp, if (isSelectedReminderVoice) accentColor else MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    if (isSelectedReminderVoice) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = accentColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = if (isSelectedReminderVoice) {
                                            if (isArabic) "صوت التذكير المختار" else "Selected Voice"
                                        } else {
                                            if (isArabic) "اعتماد للتذكير" else "Use for Reminder"
                                        },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelectedReminderVoice) accentColor else MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        DuaImageShareHelper.shareDuaAsImage(
                                            context = context,
                                            title = if (isArabic) spec.sound.titleAr else spec.sound.titleEn,
                                            arabicText = spec.formulaAr,
                                            sourceOrVirtue = if (isArabic) spec.virtueAr else spec.virtueEn
                                        )
                                    },
                                    modifier = Modifier.testTag("salawat_screen_share_${spec.sound.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = if (isArabic) "مشاركة البطاقة" else "Share card",
                                        tint = accentColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Prophetic Hadiths & Virtues Section
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(18.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(GoldAccent)
                        )
                        Text(
                            text = if (isArabic) "من فضائل الصلاة على النبي ﷺ في السنة الصحيحة" else "Virtues of Salawat in Authentic Hadith",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = accentColor
                            )
                        )
                    }
                }

                items(hadiths) { item ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        ),
                        border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (isArabic) item.textAr else item.textEn,
                                    fontFamily = if (isArabic) AmiriFontFamily else MaterialTheme.typography.bodyMedium.fontFamily,
                                    fontSize = if (isArabic) 16.5.sp else 13.5.sp,
                                    lineHeight = if (isArabic) 26.sp else 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isArabic) item.sourceAr else item.sourceEn,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = accentColor,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                            IconButton(
                                onClick = {
                                    DuaImageShareHelper.shareDuaAsImage(
                                        context = context,
                                        title = if (isArabic) "فضل الصلاة على النبي ﷺ" else "Virtue of Salawat ﷺ",
                                        arabicText = item.textAr,
                                        sourceOrVirtue = item.sourceAr
                                    )
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = if (isArabic) "مشاركة الحديث" else "Share Hadith",
                                    tint = accentColor,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }
}
