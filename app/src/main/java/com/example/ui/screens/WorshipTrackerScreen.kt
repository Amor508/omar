package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.DailyWorshipRecord
import com.example.ui.components.DuaCardShareDialog
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.HapticHelper
import com.example.util.WorshipChallengeStats
import com.example.util.WorshipStreakHelper
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class MajorFaithChallenge(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val hadithAr: String,
    val hadithEn: String,
    val emoji: String,
    val currentProgress: Int,
    val targetProgress: Int,
    val rewardPoints: Int
)

data class ChallengeBadgeItem(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String,
    val emoji: String,
    val isUnlocked: Boolean,
    val progressLabel: String
)

@Composable
fun WorshipTrackerScreen(
    settings: AppSettings,
    initialHighlightedPrayer: com.example.model.PrayerType? = null,
    autoMarkPrayerDone: Boolean = false,
    onConsumeHighlightedPrayer: () -> Unit = {},
    onBack: () -> Unit
) {
    androidx.activity.compose.BackHandler {
        onBack()
    }
    val isArabic = settings.language == AppLanguage.ARABIC
    val context = LocalContext.current
    val prefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "worship_tracker_prefs") }

    var selectedDate by remember { mutableStateOf(WorshipStreakHelper.resolveTodayDate(context)) }
    val dateKey = remember(selectedDate) { selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE) }

    fun loadRecord(key: String): DailyWorshipRecord {
        return WorshipStreakHelper.loadRecordForDate(prefs, key)
    }

    var record by remember(dateKey) { mutableStateOf(loadRecord(dateKey)) }
    var challengeStats by remember { mutableStateOf(WorshipStreakHelper.calculateChallengeStats(context)) }
    var activeMajorChallengeId by remember {
        mutableStateOf(prefs.getString("active_major_challenge_id", "fajr_40") ?: "fajr_40")
    }
    var selectedCategoryTab by remember { mutableIntStateOf(if (initialHighlightedPrayer != null) 1 else 0) } // 0=All, 1=Prayers, 2=Sunnah, 3=Azkar&Quran
    var showShareDialog by remember { mutableStateOf(false) }
    var activeReminderPrayer by remember(initialHighlightedPrayer) { mutableStateOf(initialHighlightedPrayer) }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()

    LaunchedEffect(record) {
        challengeStats = WorshipStreakHelper.calculateChallengeStats(context)
    }

    fun updateRecord(newRecord: DailyWorshipRecord, playSuccessHaptic: Boolean = true) {
        if (playSuccessHaptic) {
            HapticHelper.vibrateCompletion(context)
        } else {
            HapticHelper.vibrateTick(context)
        }
        record = newRecord
        prefs.edit()
            .putBoolean("${dateKey}_fajr", newRecord.fajrDone)
            .putBoolean("${dateKey}_fajr_mosque", newRecord.fajrInMosque)
            .putBoolean("${dateKey}_dhuhr", newRecord.dhuhrDone)
            .putBoolean("${dateKey}_dhuhr_mosque", newRecord.dhuhrInMosque)
            .putBoolean("${dateKey}_asr", newRecord.asrDone)
            .putBoolean("${dateKey}_asr_mosque", newRecord.asrInMosque)
            .putBoolean("${dateKey}_maghrib", newRecord.maghribDone)
            .putBoolean("${dateKey}_maghrib_mosque", newRecord.maghribInMosque)
            .putBoolean("${dateKey}_isha", newRecord.ishaDone)
            .putBoolean("${dateKey}_isha_mosque", newRecord.ishaInMosque)
            .putBoolean("${dateKey}_sunan", newRecord.sunanDone)
            .putBoolean("${dateKey}_duha", newRecord.duhaDone)
            .putBoolean("${dateKey}_qiyam", newRecord.qiyamDone)
            .putBoolean("${dateKey}_azkar_m", newRecord.morningAzkarDone)
            .putBoolean("${dateKey}_azkar_e", newRecord.eveningAzkarDone)
            .putBoolean("${dateKey}_quran", newRecord.quranWirdDone)
            .putBoolean("${dateKey}_fasting", newRecord.fastingDone)
            .apply()
        challengeStats = WorshipStreakHelper.calculateChallengeStats(context)
    }

    fun markPrayerCompleted(prayerType: com.example.model.PrayerType, inMosque: Boolean = false) {
        val updated = when (prayerType) {
            com.example.model.PrayerType.FAJR -> record.copy(fajrDone = true, fajrInMosque = record.fajrInMosque || inMosque)
            com.example.model.PrayerType.DHUHR -> record.copy(dhuhrDone = true, dhuhrInMosque = record.dhuhrInMosque || inMosque)
            com.example.model.PrayerType.ASR -> record.copy(asrDone = true, asrInMosque = record.asrInMosque || inMosque)
            com.example.model.PrayerType.MAGHRIB -> record.copy(maghribDone = true, maghribInMosque = record.maghribInMosque || inMosque)
            com.example.model.PrayerType.ISHA -> record.copy(ishaDone = true, ishaInMosque = record.ishaInMosque || inMosque)
            else -> record
        }
        updateRecord(updated, playSuccessHaptic = true)
        try {
            val nm = context.getSystemService(android.app.NotificationManager::class.java)
            nm?.cancel(prayerType.ordinal + 500)
        } catch (_: Throwable) {}
    }

    LaunchedEffect(initialHighlightedPrayer, autoMarkPrayerDone) {
        if (initialHighlightedPrayer != null) {
            selectedDate = WorshipStreakHelper.resolveTodayDate(context)
            selectedCategoryTab = 1
            activeReminderPrayer = initialHighlightedPrayer
            if (autoMarkPrayerDone) {
                markPrayerCompleted(initialHighlightedPrayer, inMosque = false)
                val isFriday = selectedDate.dayOfWeek == java.time.DayOfWeek.FRIDAY
                val pNameAr = initialHighlightedPrayer.getDisplayNameAr(isFriday)
                val pNameEn = initialHighlightedPrayer.getDisplayNameEn(isFriday)
                Toast.makeText(
                    context,
                    if (isArabic) "تقبل الله طاعتك! تم تسجيل صلاة $pNameAr ✅" else "May Allah accept! $pNameEn marked as prayed ✅",
                    Toast.LENGTH_SHORT
                ).show()
            }
            onConsumeHighlightedPrayer()
        }
    }

    val score = record.calculateScore()
    val todayPoints = record.calculatePoints()
    val prayersDoneCount = record.completedPrayersCount()
    val mosqueCount = record.completedMosqueCount()
    val totalDeedsDone = record.completedTotalDeedsCount()

    // Determine Spiritual Rank Title
    val rankInfo = remember(challengeStats.totalPointsAllTime, score, challengeStats.currentStreak, isArabic) {
        when {
            challengeStats.totalPointsAllTime >= 2500 || challengeStats.currentStreak >= 14 -> Triple(
                if (isArabic) "👑 تاج المتقين والسابقين" else "👑 Crown of the Foremost",
                if (isArabic) "رتبة النخبة في الثبات والمرابطة على الطاعات" else "Elite rank in steadfastness and devotion",
                Color(0xFFF59E0B)
            )
            challengeStats.totalPointsAllTime >= 1000 || challengeStats.currentStreak >= 7 || score >= 85 -> Triple(
                if (isArabic) "⚔️ فارس الفجر والطاعة" else "⚔️ Knight of Fajr & Devotion",
                if (isArabic) "همة عالية ومنافسة قوية في ميادين الخيرات" else "High determination in good deeds",
                Color(0xFF10B981)
            )
            challengeStats.totalPointsAllTime >= 350 || score >= 50 -> Triple(
                if (isArabic) "🌿 المشمّر المجتهد" else "🌿 Diligent Striver",
                if (isArabic) "خطوات مباركة نحو القمة الإيمانية" else "Blessed steps toward spiritual excellence",
                GoldAccent
            )
            else -> Triple(
                if (isArabic) "🌱 السالك في طريق النور" else "🌱 Seeker on the Path of Light",
                if (isArabic) "ابدأ تحديك اليوم واستعن بالله ولا تعجز" else "Begin your challenge today and seek Allah's help",
                GoldAccentLight
            )
        }
    }

    if (showShareDialog) {
        val shareText = if (isArabic) {
            "أتممت اليوم $score% من تحدي العبادات اليومي ($prayersDoneCount/5 صلوات مفروضة • $todayPoints نقطة إيمانية)\n" +
                    "🔥 سلسلة الاستقامة: ${challengeStats.currentStreak} أيام متتالية\n" +
                    "﴿ وَفِي ذَٰلِكَ فَلْيَتَنَافَسِ الْمُتَنَافِسُونَ ﴾"
        } else {
            "Completed $score% of today's Faith Challenge ($prayersDoneCount/5 prayers • $todayPoints XP)\n" +
                    "🔥 Current Streak: ${challengeStats.currentStreak} days in a row!"
        }
        DuaCardShareDialog(
            title = if (isArabic) "وسام التحدي الإيماني اليومي 🏆" else "Daily Faith Challenge Badge 🏆",
            arabicText = shareText,
            sourceOrVirtue = rankInfo.first,
            isArabic = isArabic,
            onDismiss = { showShareDialog = false }
        )
    }

    val majorChallenges = remember(challengeStats, record) {
        listOf(
            MajorFaithChallenge(
                id = "fajr_40",
                titleAr = "تحدي الاستقامة الكبرى (40 يوماً)",
                titleEn = "40-Day Steadfastness Challenge",
                subtitleAr = "إتمام الصلوات الخمس كاملة يومياً لمدة 40 يوماً",
                subtitleEn = "Complete all 5 daily prayers for 40 days",
                hadithAr = "قال ﷺ: «مَنْ صَلَّى لِلَّهِ أَرْبَعِينَ يَوْمًا فِي جَمَاعَةٍ يُدْرِكُ التَّكْبِيرَةَ الأُولَى كُتِبَ لَهُ بَرَاءَتَانِ: بَرَاءَةٌ مِنَ النَّارِ، وَبَرَاءَةٌ مِنَ النِّفَاقِ»",
                hadithEn = "Prophetic Promise: Freedom from the Fire and hypocrisy for 40 days of steadfast prayer.",
                emoji = "🛡️",
                currentProgress = challengeStats.perfectPrayersDaysCount.coerceAtMost(40),
                targetProgress = 40,
                rewardPoints = 1000
            ),
            MajorFaithChallenge(
                id = "mosque_30",
                titleAr = "تحدي عُمّار المساجد (30 صلاة جماعة)",
                titleEn = "Mosque Builders Challenge (30 Prayers)",
                subtitleAr = "أداء 30 صلاة جماعة في المسجد لرفع الدرجات",
                subtitleEn = "Perform 30 congregational prayers in the Mosque",
                hadithAr = "قال ﷺ: «بَشِّرِ الْمَشَّائِينَ فِي الظُّلَمِ إِلَى الْمَسَاجِدِ بِالنُّورِ التَّامِّ يَوْمَ الْقِيَامَةِ»",
                hadithEn = "Glad tidings of complete light on the Day of Judgment for those walking to mosques.",
                emoji = "🕌",
                currentProgress = challengeStats.totalMosquePrayersCount.coerceAtMost(30),
                targetProgress = 30,
                rewardPoints = 750
            ),
            MajorFaithChallenge(
                id = "noor_14",
                titleAr = "تحدي فرسان الليل والقرآن (14 يوماً)",
                titleEn = "Knights of Qiyam & Quran (14 Days)",
                subtitleAr = "الجمع بين الورد القرآني وقيام الليل لمدة أسبوعين",
                subtitleEn = "Combine daily Quran Wird & Night Prayer for 14 days",
                hadithAr = "قال ﷺ: «شَرَفُ الْمُؤْمِنِ قِيَامُهُ بِاللَّيْلِ، وَعِزُّهُ اسْتِغْنَاؤُهُ عَنِ النَّاسِ»",
                hadithEn = "The honor of the believer is standing in night prayer.",
                emoji = "🌙",
                currentProgress = maxOf(challengeStats.qiyamDaysCount, challengeStats.quranDaysCount).coerceAtMost(14),
                targetProgress = 14,
                rewardPoints = 500
            )
        )
    }

    val badges = remember(challengeStats, record, score, prayersDoneCount) {
        listOf(
            ChallengeBadgeItem(
                id = "five_prayers",
                titleAr = "وسام الفرائض الخمس",
                titleEn = "5 Prayers Guardian",
                descAr = "إتمام الصلوات الخمس كاملة في اليوم",
                descEn = "Complete all 5 obligatory prayers in a day",
                emoji = "🌅",
                isUnlocked = prayersDoneCount == 5 || challengeStats.perfectPrayersDaysCount >= 1,
                progressLabel = "$prayersDoneCount/5"
            ),
            ChallengeBadgeItem(
                id = "mosque_hero",
                titleAr = "وسام عامر المساجد",
                titleEn = "Mosque Pioneer",
                descAr = "أداء 5 صلوات فأكثر في جماعة المسجد",
                descEn = "Pray 5+ times in the mosque",
                emoji = "🕌",
                isUnlocked = challengeStats.totalMosquePrayersCount >= 5,
                progressLabel = "${challengeStats.totalMosquePrayersCount.coerceAtMost(5)}/5"
            ),
            ChallengeBadgeItem(
                id = "streak_7",
                titleAr = "وسام الثبات السباعي",
                titleEn = "7-Day Streak Star",
                descAr = "سلسلة التزام متواصلة لمدة 7 أيام",
                descEn = "Maintain a 7-day consistency streak",
                emoji = "🔥",
                isUnlocked = challengeStats.bestStreak >= 7,
                progressLabel = "${challengeStats.bestStreak.coerceAtMost(7)}/7"
            ),
            ChallengeBadgeItem(
                id = "qiyam_knight",
                titleAr = "وسام فارس الأسحار",
                titleEn = "Knight of Tahajjud",
                descAr = "المحافظة على قيام الليل والوتر 3 ليالٍ",
                descEn = "Pray Qiyam Al-Layl on 3+ nights",
                emoji = "🌙",
                isUnlocked = challengeStats.qiyamDaysCount >= 3 || record.qiyamDone,
                progressLabel = "${challengeStats.qiyamDaysCount.coerceAtMost(3)}/3"
            ),
            ChallengeBadgeItem(
                id = "quran_companion",
                titleAr = "وسام صاحب القرآن",
                titleEn = "Quran Companion",
                descAr = "إتمام الورد القرآني 5 أيام",
                descEn = "Complete daily Quran Wird for 5 days",
                emoji = "📖",
                isUnlocked = challengeStats.quranDaysCount >= 5 || record.quranWirdDone,
                progressLabel = "${challengeStats.quranDaysCount.coerceAtMost(5)}/5"
            ),
            ChallengeBadgeItem(
                id = "golden_crown",
                titleAr = "التاج الذهبي الكامل",
                titleEn = "100% Golden Crown",
                descAr = "تحقيق نسبة 100% في تحدي اليوم",
                descEn = "Achieve 100% daily challenge score",
                emoji = "👑",
                isUnlocked = score >= 100,
                progressLabel = "$score%"
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Luxury Royal Challenge Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF061529),
                            Color(0xFF0F355C),
                            Color(0xFF144B6E)
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(1.dp, GoldAccent.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "🏆",
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) "ميدان التحدي الإيماني" else "Faith Challenge Arena",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    fontSize = 19.sp
                                )
                            )
                        }
                        Text(
                            text = if (isArabic) "﴿ وَفِي ذَٰلِكَ فَلْيَتَنَافَسِ الْمُتَنَافِسُونَ ﴾" else "Compete in righteousness & daily devotion",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AmiriFontFamily,
                                color = GoldAccentLight,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    IconButton(
                        onClick = {
                            HapticHelper.vibrateTick(context)
                            showShareDialog = true
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.2f))
                            .border(1.dp, GoldAccent, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Challenge",
                            tint = GoldAccent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Interactive 7-Day Weekly Heatmap Strip
                WeeklyChallengeHeatmapStrip(
                    selectedDate = selectedDate,
                    isArabic = isArabic,
                    prefs = prefs,
                    currentRecordTrigger = record,
                    onSelectDate = { newDate ->
                        HapticHelper.vibrateTick(context)
                        selectedDate = newDate
                    }
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Weekly & Monthly Worship Analytics Chart
            item(key = "worship_analytics_chart") {
                com.example.ui.components.WorshipAnalyticsCard(
                    prefs = prefs,
                    refreshTrigger = record,
                    isArabic = isArabic,
                    isDark = settings.isDarkTheme
                )
            }

            // 0. Delayed Prayer Notification Deep-Link Action Card
            activeReminderPrayer?.let { targetPrayer ->
                val isAlreadyDone = when (targetPrayer) {
                    com.example.model.PrayerType.FAJR -> record.fajrDone
                    com.example.model.PrayerType.DHUHR -> record.dhuhrDone
                    com.example.model.PrayerType.ASR -> record.asrDone
                    com.example.model.PrayerType.MAGHRIB -> record.maghribDone
                    com.example.model.PrayerType.ISHA -> record.ishaDone
                    else -> false
                }
                item(key = "delayed_prayer_banner_${targetPrayer.name}") {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isAlreadyDone) Color(0xFF064E3B) else Color(0xFF1E293B)
                        ),
                        border = BorderStroke(1.5.dp, if (isAlreadyDone) Color(0xFF10B981) else GoldAccent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Text(text = if (isAlreadyDone) "✅" else "🕌", fontSize = 24.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        val isFriday = selectedDate.dayOfWeek == java.time.DayOfWeek.FRIDAY
                                        val tNameAr = targetPrayer.getDisplayNameAr(isFriday)
                                        val tNameEn = targetPrayer.getDisplayNameEn(isFriday)
                                        Text(
                                            text = if (isAlreadyDone) {
                                                if (isArabic) "تم تسجيل أداء صلاة $tNameAr بنجاح!" else "$tNameEn Prayer Marked as Completed!"
                                            } else {
                                                if (isArabic) "تحديد أداء فريضة صلاة $tNameAr" else "Mark $tNameEn Prayer as Completed"
                                            },
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Black,
                                                color = Color.White,
                                                fontSize = 16.sp
                                            )
                                        )
                                        Text(
                                            text = if (isAlreadyDone) {
                                                if (isArabic) "تقبل الله طاعتك، ولن يتم إرسال تذكير متأخر لهذه الصلاة اليوم." else "May Allah accept your prayer!"
                                            } else {
                                                if (isArabic) "اضغط بالأسفل لتأكيد صلاتك وإيقاف التذكير المتكرر لهذه الصلاة:" else "Tap below to confirm you prayed and stop repeat reminders:"
                                            },
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = GoldAccentLight,
                                                fontSize = 12.sp
                                            )
                                        )
                                    }
                                }
                            }

                            if (!isAlreadyDone) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = { markPrayerCompleted(targetPrayer, inMosque = false) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isArabic) "صليتها الآن ✅" else "Prayed Now ✅",
                                            fontWeight = FontWeight.Black,
                                            color = Color.White,
                                            fontSize = 13.sp
                                        )
                                    }
                                    Button(
                                        onClick = { markPrayerCompleted(targetPrayer, inMosque = true) },
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Mosque, contentDescription = null, tint = Color(0xFF061529), modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isArabic) "في المسجد 🕌" else "In Mosque 🕌",
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF061529),
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 1. Hero Spiritual Rank, Circular Score & Streak Card
            item {
                ChallengeHeroDashboardCard(
                    score = score,
                    todayPoints = todayPoints,
                    prayersDoneCount = prayersDoneCount,
                    totalDeedsDone = totalDeedsDone,
                    mosqueCount = mosqueCount,
                    rankTitle = rankInfo.first,
                    rankSubtitle = rankInfo.second,
                    rankColor = rankInfo.third,
                    stats = challengeStats,
                    isArabic = isArabic,
                    onShareClick = { showShareDialog = true }
                )
            }

            // Celebration Banner when 5/5 prayers or >=80% achieved
            item {
                AnimatedVisibility(
                    visible = prayersDoneCount == 5 || score >= 85,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        border = BorderStroke(1.5.dp, GoldAccent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF061628), Color(0xFF104F6E), Color(0xFF0E2945))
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
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(text = if (score == 100) "👑" else "🎉", fontSize = 28.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = if (score == 100) {
                                                if (isArabic) "إنجاز كامل 100%! هنيئاً لك التاج الذهبي" else "100% Complete! Golden Crown Unlocked"
                                            } else {
                                                if (isArabic) "ما شاء الله! أتممت الفرائض الخمس اليوم 🌟" else "Masha'Allah! All 5 Prayers Completed Today 🌟"
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Black,
                                                color = Color.White,
                                                fontSize = 14.sp
                                            )
                                        )
                                        Text(
                                            text = if (isArabic) "ثبّتك الله وتقبل طاعتك وضاعف حسناتك أضعافاً كثيرة" else "May Allah accept your obedience and multiply your rewards",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = GoldAccentLight,
                                                fontSize = 11.5.sp
                                            )
                                        )
                                    }
                                }

                                Surface(
                                    onClick = { showShareDialog = true },
                                    shape = RoundedCornerShape(10.dp),
                                    color = GoldAccent
                                ) {
                                    Text(
                                        text = if (isArabic) "وثّق إنجازك" else "Share",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF061529),
                                            fontSize = 11.sp
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Active Major Multi-Day Faith Challenges Carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) "التحديات الإيمانية الكبرى (اختر تحديك)" else "Major Faith Challenges",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 15.sp
                                )
                            )
                        }

                        Text(
                            text = if (isArabic) "اسحب للتبديل ↔" else "Swipe ↔",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(majorChallenges, key = { it.id }) { challenge ->
                            val isSelectedChallenge = challenge.id == activeMajorChallengeId
                            MajorChallengeCard(
                                challenge = challenge,
                                isActiveGoal = isSelectedChallenge,
                                isArabic = isArabic,
                                onSelectAsGoal = {
                                    HapticHelper.vibrateCompletion(context)
                                    activeMajorChallengeId = challenge.id
                                    prefs.edit().putString("active_major_challenge_id", challenge.id).apply()
                                    Toast.makeText(
                                        context,
                                        if (isArabic) "تم اعتماد «${challenge.titleAr}» كهدفك الرئيسي 🎯" else "Challenge set as active goal 🎯",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )
                        }
                    }
                }
            }

            // 3. Achievement Badges & Medals Shelf
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) "أوسمة الشرف والاستقامة" else "Medals of Honor & Consistency",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 15.sp
                                )
                            )
                        }

                        val unlockedCount = badges.count { it.isUnlocked }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GoldAccent.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = if (isArabic) "مفتوح $unlockedCount/${badges.size}" else "$unlockedCount/${badges.size} Unlocked",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = GoldAccent,
                                    fontSize = 11.sp
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(badges, key = { it.id }) { badge ->
                            ChallengeMedalCard(
                                badge = badge,
                                isArabic = isArabic,
                                onClick = {
                                    HapticHelper.vibrateTick(context)
                                    val statusMsg = if (badge.isUnlocked) {
                                        if (isArabic) "🏅 وسام مكتسب: ${badge.titleAr} - ${badge.descAr}" else "🏅 Unlocked: ${badge.titleEn}"
                                    } else {
                                        if (isArabic) "🔒 لفتح الوسام: ${badge.descAr} (${badge.progressLabel})" else "🔒 To unlock: ${badge.descEn}"
                                    }
                                    Toast.makeText(context, statusMsg, Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }
            }

            // 3.5 Weekly & Monthly Faith Achievement Report Card
            item {
                var reportPeriodDays by remember { mutableIntStateOf(7) } // 7 = Weekly, 30 = Monthly
                val periodStats = remember(reportPeriodDays, record) {
                    val today = WorshipStreakHelper.resolveTodayDate(context)
                    var prayersCompleted = 0
                    var mosquePrayers = 0
                    var quranDays = 0
                    var azkarDays = 0
                    var fastingDays = 0
                    for (offset in 0 until reportPeriodDays) {
                        val dKey = today.minusDays(offset.toLong()).format(DateTimeFormatter.ISO_LOCAL_DATE)
                        val r = WorshipStreakHelper.loadRecordForDate(prefs, dKey)
                        prayersCompleted += r.completedPrayersCount()
                        mosquePrayers += r.completedMosqueCount()
                        if (r.quranWirdDone) quranDays++
                        if (r.morningAzkarDone || r.eveningAzkarDone) azkarDays++
                        if (r.fastingDone) fastingDays++
                    }
                    val maxPrayers = reportPeriodDays * 5
                    val prayerRate = ((prayersCompleted.toFloat() / maxPrayers.toFloat()) * 100f).toInt().coerceIn(0, 100)
                    intArrayOf(prayersCompleted, maxPrayers, mosquePrayers, quranDays, azkarDays, fastingDays, prayerRate)
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0A2A1F)),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) "📊 تقرير الإنجاز الإيماني (الأسبوعي والشهري)" else "📊 Weekly & Monthly Faith Report",
                                    color = GoldAccent,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (isArabic) {
                                        if (reportPeriodDays == 7) "ملخص عباداتك خلال آخر ٧ أيام" else "ملخص عباداتك خلال آخر ٣٠ يوماً"
                                    } else {
                                        if (reportPeriodDays == 7) "Your worship summary for the last 7 days" else "Your worship summary for the last 30 days"
                                    },
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 11.sp
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (reportPeriodDays == 7) GoldAccent else Color.White.copy(alpha = 0.12f),
                                    modifier = Modifier.clickable { reportPeriodDays = 7 }
                                ) {
                                    Text(
                                        text = if (isArabic) "أسبوعي" else "7 Days",
                                        color = if (reportPeriodDays == 7) Color(0xFF071F17) else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (reportPeriodDays == 30) GoldAccent else Color.White.copy(alpha = 0.12f),
                                    modifier = Modifier.clickable { reportPeriodDays = 30 }
                                ) {
                                    Text(
                                        text = if (isArabic) "شهري" else "30 Days",
                                        color = if (reportPeriodDays == 30) Color(0xFF071F17) else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text("🕌 ${periodStats[0]}/${periodStats[1]}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                Text(if (isArabic) "الفرائض (${periodStats[6]}%)" else "Prayers", color = GoldAccentLight, fontSize = 10.sp)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text("📖 ${periodStats[3]}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                Text(if (isArabic) "أيام الورد القرآني" else "Quran Days", color = GoldAccentLight, fontSize = 10.sp)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text("🤲 ${periodStats[4]}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                Text(if (isArabic) "أيام الأذكار" else "Azkar Days", color = GoldAccentLight, fontSize = 10.sp)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text("🌙 ${periodStats[5]}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                Text(if (isArabic) "أيام الصيام" else "Fasting Days", color = GoldAccentLight, fontSize = 10.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmeraldPrimary,
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val periodTitle = if (reportPeriodDays == 7) "التقرير الإيماني الأسبوعي" else "التقرير الإيماني الشهري"
                                    val summaryBody = "الحمد لله الذي بنعمته تتم الصالحات:\n" +
                                        "• الصلوات المفروضة: ${periodStats[0]} من ${periodStats[1]} (${periodStats[6]}%)\n" +
                                        "• صلاة الجماعة: ${periodStats[2]} صلاة\n" +
                                        "• أيام الورد القرآني: ${periodStats[3]} يوم\n" +
                                        "• أيام المحافظة على الأذكار: ${periodStats[4]} يوم\n" +
                                        "• أيام الصيام: ${periodStats[5]} يوم"
                                    com.example.util.DuaImageShareHelper.shareDuaAsImage(
                                        context = context,
                                        title = periodTitle,
                                        arabicText = summaryBody,
                                        sourceOrVirtue = "محاسبة النفس ومضمار الطاعات • تطبيق عُمَر 🕌"
                                    )
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isArabic) "مشاركة التقرير الإيماني كبطاقة مصورة 🎨" else "Share Faith Report as Image Card 🎨",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }
                }
            }

            // 4. Filter Tabs & Quick Action for Daily Tasks
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "مهام التحدي اليومي ($totalDeedsDone/12)" else "Daily Challenge Tasks ($totalDeedsDone/12)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 16.sp
                            )
                        )

                        if (prayersDoneCount < 5) {
                            Surface(
                                onClick = {
                                    updateRecord(
                                        record.copy(
                                            fajrDone = true,
                                            dhuhrDone = true,
                                            asrDone = true,
                                            maghribDone = true,
                                            ishaDone = true
                                        ),
                                        playSuccessHaptic = true
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldPrimary.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DoneAll,
                                        contentDescription = null,
                                        tint = EmeraldPrimary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isArabic) "إتمام الفرائض الخمس" else "Mark All 5 Prayers",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldPrimary,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                        }
                    }

                    val tabs = listOf(
                        Pair(0, if (isArabic) "الكل (12)" else "All (12)"),
                        Pair(1, if (isArabic) "الفرائض ($prayersDoneCount/5)" else "Prayers ($prayersDoneCount/5)"),
                        Pair(2, if (isArabic) "السنن والقيام" else "Sunnah & Qiyam"),
                        Pair(3, if (isArabic) "الأذكار والقرآن" else "Azkar & Quran")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(tabs, key = { it.first }) { (tabIdx, label) ->
                            val selected = selectedCategoryTab == tabIdx
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    HapticHelper.vibrateTick(context)
                                    selectedCategoryTab = tabIdx
                                },
                                label = {
                                    Text(
                                        text = label,
                                        fontWeight = if (selected) FontWeight.Black else FontWeight.Medium,
                                        fontSize = 12.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldAccent,
                                    selectedLabelColor = Color(0xFF061529),
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = if (selected) GoldAccent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }

            // Section 1: Obligatory Prayers (الفرائض الخمس)
            if (selectedCategoryTab == 0 || selectedCategoryTab == 1) {
                item {
                    SectionBannerHeader(
                        titleAr = "الصلوات المفروضة (عمود الدين)",
                        titleEn = "Obligatory Daily Prayers",
                        subtitleAr = "+25 نقطة لكل فريضة • +10 نقاط إضافية لصلاة الجماعة في المسجد",
                        subtitleEn = "+25 XP per prayer • +10 bonus XP in Mosque",
                        emoji = "🕌",
                        isArabic = isArabic
                    )
                }

                item {
                    PrayerTrackCard(
                        nameAr = "صلاة الفجر",
                        nameEn = "Fajr Prayer",
                        virtueAr = "«مَنْ صَلَّى الصُّبْحَ فَهُوَ فِي ذِمَّةِ اللَّهِ» • قرآنه مشهود",
                        virtueEn = "Whoever prays Fajr is under Allah's protection",
                        emoji = "🌅",
                        isDone = record.fajrDone,
                        inMosque = record.fajrInMosque,
                        isArabic = isArabic,
                        onToggleDone = {
                            val nextDone = !record.fajrDone
                            updateRecord(
                                record.copy(
                                    fajrDone = nextDone,
                                    fajrInMosque = if (!nextDone) false else record.fajrInMosque
                                ),
                                playSuccessHaptic = nextDone
                            )
                        },
                        onToggleMosque = {
                            val nextMosque = !record.fajrInMosque
                            updateRecord(
                                record.copy(
                                    fajrInMosque = nextMosque,
                                    fajrDone = if (nextMosque) true else record.fajrDone
                                ),
                                playSuccessHaptic = nextMosque
                            )
                        }
                    )
                }

                item {
                    val isFriday = selectedDate.dayOfWeek == java.time.DayOfWeek.FRIDAY
                    PrayerTrackCard(
                        nameAr = if (isFriday) "صلاة الجمعة" else "صلاة الظهر",
                        nameEn = if (isFriday) "Jumu'ah Prayer" else "Dhuhr Prayer",
                        virtueAr = if (isFriday) "خير يوم طلعت عليه الشمس يوم الجمعة • التبكير والغسل والإنصات" else "ساعة تُفتح فيها أبواب السماء وسط النهار",
                        virtueEn = if (isFriday) "The best day on which the sun rises is Friday" else "Hour when the gates of heaven are opened",
                        emoji = if (isFriday) "🕌" else "☀️",
                        isDone = record.dhuhrDone,
                        inMosque = record.dhuhrInMosque,
                        isArabic = isArabic,
                        onToggleDone = {
                            val nextDone = !record.dhuhrDone
                            updateRecord(
                                record.copy(
                                    dhuhrDone = nextDone,
                                    dhuhrInMosque = if (!nextDone) false else record.dhuhrInMosque
                                ),
                                playSuccessHaptic = nextDone
                            )
                        },
                        onToggleMosque = {
                            val nextMosque = !record.dhuhrInMosque
                            updateRecord(
                                record.copy(
                                    dhuhrInMosque = nextMosque,
                                    dhuhrDone = if (nextMosque) true else record.dhuhrDone
                                ),
                                playSuccessHaptic = nextMosque
                            )
                        }
                    )
                }

                item {
                    PrayerTrackCard(
                        nameAr = "صلاة العصر",
                        nameEn = "Asr Prayer",
                        virtueAr = "الصلاة الوسطى • «مَنْ صَلَّى الْبَرْدَيْنِ دَخَلَ الْجَنَّةَ»",
                        virtueEn = "The Middle Prayer • Gateway to Paradise",
                        emoji = "🌤️",
                        isDone = record.asrDone,
                        inMosque = record.asrInMosque,
                        isArabic = isArabic,
                        onToggleDone = {
                            val nextDone = !record.asrDone
                            updateRecord(
                                record.copy(
                                    asrDone = nextDone,
                                    asrInMosque = if (!nextDone) false else record.asrInMosque
                                ),
                                playSuccessHaptic = nextDone
                            )
                        },
                        onToggleMosque = {
                            val nextMosque = !record.asrInMosque
                            updateRecord(
                                record.copy(
                                    asrInMosque = nextMosque,
                                    asrDone = if (nextMosque) true else record.asrDone
                                ),
                                playSuccessHaptic = nextMosque
                            )
                        }
                    )
                }

                item {
                    PrayerTrackCard(
                        nameAr = "صلاة المغرب",
                        nameEn = "Maghrib Prayer",
                        virtueAr = "بداية ليل المؤمن وشكر الله على تمام اليوم",
                        virtueEn = "Gratitude at the close of day",
                        emoji = "🌇",
                        isDone = record.maghribDone,
                        inMosque = record.maghribInMosque,
                        isArabic = isArabic,
                        onToggleDone = {
                            val nextDone = !record.maghribDone
                            updateRecord(
                                record.copy(
                                    maghribDone = nextDone,
                                    maghribInMosque = if (!nextDone) false else record.maghribInMosque
                                ),
                                playSuccessHaptic = nextDone
                            )
                        },
                        onToggleMosque = {
                            val nextMosque = !record.maghribInMosque
                            updateRecord(
                                record.copy(
                                    maghribInMosque = nextMosque,
                                    maghribDone = if (nextMosque) true else record.maghribDone
                                ),
                                playSuccessHaptic = nextMosque
                            )
                        }
                    )
                }

                item {
                    PrayerTrackCard(
                        nameAr = "صلاة العشاء",
                        nameEn = "Isha Prayer",
                        virtueAr = "«مَنْ صَلَّى الْعِشَاءَ فِي جَمَاعَةٍ فَكَأَنَّمَا قَامَ نِصْفَ اللَّيْلِ»",
                        virtueEn = "Praying Isha in congregation equals half the night in prayer",
                        emoji = "🌌",
                        isDone = record.ishaDone,
                        inMosque = record.ishaInMosque,
                        isArabic = isArabic,
                        onToggleDone = {
                            val nextDone = !record.ishaDone
                            updateRecord(
                                record.copy(
                                    ishaDone = nextDone,
                                    ishaInMosque = if (!nextDone) false else record.ishaInMosque
                                ),
                                playSuccessHaptic = nextDone
                            )
                        },
                        onToggleMosque = {
                            val nextMosque = !record.ishaInMosque
                            updateRecord(
                                record.copy(
                                    ishaInMosque = nextMosque,
                                    ishaDone = if (nextMosque) true else record.ishaDone
                                ),
                                playSuccessHaptic = nextMosque
                            )
                        }
                    )
                }
            }

            // Section 2: Sunan & Qiyam
            if (selectedCategoryTab == 0 || selectedCategoryTab == 2) {
                item {
                    SectionBannerHeader(
                        titleAr = "السنن الرواتب وقيام الليل",
                        titleEn = "Sunnah & Night Prayers",
                        subtitleAr = "تجبر النقص في الفرائض وتبني لك بيتاً في الجنة",
                        subtitleEn = "Build your house in Paradise with voluntary prayers",
                        emoji = "🌙",
                        isArabic = isArabic
                    )
                }

                item {
                    SimpleWorshipCard(
                        titleAr = "السنن الرواتب (12 ركعة)",
                        titleEn = "Sunan Rawatib (12 Rak'ahs)",
                        subtitleAr = "قال ﷺ: «مَنْ صَلَّى اثْنَتَيْ عَشْرَةَ رَكْعَةً فِي يَوْمٍ وَلَيْلَةٍ بُنِيَ لَهُ بِهِنَّ بَيْتٌ فِي الْجَنَّةِ»",
                        subtitleEn = "2 before Fajr, 4 before & 2 after Dhuhr, 2 after Maghrib, 2 after Isha",
                        icon = "🕌",
                        points = 15,
                        isDone = record.sunanDone,
                        isArabic = isArabic,
                        onToggle = {
                            val next = !record.sunanDone
                            updateRecord(record.copy(sunanDone = next), playSuccessHaptic = next)
                        }
                    )
                }

                item {
                    SimpleWorshipCard(
                        titleAr = "صلاة الضحى (صلاة الأوابين)",
                        titleEn = "Duha Prayer (Prayer of the Oft-Returning)",
                        subtitleAr = "تجزئ عن 360 صدقة عن كل مفصل من مفاصل الجسد كل صباح",
                        subtitleEn = "Counts as charity for every joint in your body each morning",
                        icon = "☀️",
                        points = 15,
                        isDone = record.duhaDone,
                        isArabic = isArabic,
                        onToggle = {
                            val next = !record.duhaDone
                            updateRecord(record.copy(duhaDone = next), playSuccessHaptic = next)
                        }
                    )
                }

                item {
                    SimpleWorshipCard(
                        titleAr = "قيام الليل والشفع والوتر",
                        titleEn = "Qiyam Al-Layl & Witr",
                        subtitleAr = "أفضل الصلاة بعد الفريضة صلاة الليل • شرف المؤمن ونوره",
                        subtitleEn = "The best prayer after the obligatory prayers is the night prayer",
                        icon = "🌙",
                        points = 20,
                        isDone = record.qiyamDone,
                        isArabic = isArabic,
                        onToggle = {
                            val next = !record.qiyamDone
                            updateRecord(record.copy(qiyamDone = next), playSuccessHaptic = next)
                        }
                    )
                }
            }

            // Section 3: Azkar, Quran & Fasting
            if (selectedCategoryTab == 0 || selectedCategoryTab == 3) {
                item {
                    SectionBannerHeader(
                        titleAr = "حصن الأذكار والورد القرآني والصيام",
                        titleEn = "Adhkar, Quran Wird & Fasting",
                        subtitleAr = "غذاء الروح وحصن المسلم الحصين طوال اليوم",
                        subtitleEn = "Spiritual nourishment and daily fortress",
                        emoji = "📖",
                        isArabic = isArabic
                    )
                }

                item {
                    SimpleWorshipCard(
                        titleAr = "أذكار الصباح كاملة",
                        titleEn = "Morning Adhkar",
                        subtitleAr = "درعك الحصين وبداية يومك في حفظ الله ومعيته",
                        subtitleEn = "Your spiritual shield at the start of the day",
                        icon = "🌅",
                        points = 15,
                        isDone = record.morningAzkarDone,
                        isArabic = isArabic,
                        onToggle = {
                            val next = !record.morningAzkarDone
                            updateRecord(record.copy(morningAzkarDone = next), playSuccessHaptic = next)
                        }
                    )
                }

                item {
                    SimpleWorshipCard(
                        titleAr = "أذكار المساء كاملة",
                        titleEn = "Evening Adhkar",
                        subtitleAr = "سكينة للقلب وأمان من كل شر في ليلتك",
                        subtitleEn = "Tranquility and protection through the night",
                        icon = "🌇",
                        points = 15,
                        isDone = record.eveningAzkarDone,
                        isArabic = isArabic,
                        onToggle = {
                            val next = !record.eveningAzkarDone
                            updateRecord(record.copy(eveningAzkarDone = next), playSuccessHaptic = next)
                        }
                    )
                }

                item {
                    SimpleWorshipCard(
                        titleAr = "الورد القرآني اليومي (تلاوة وتدبر)",
                        titleEn = "Daily Quran Wird",
                        subtitleAr = "بكل حرف حسنة والحسنة بعشر أمثالها • نور لقلبك وصحائفك",
                        subtitleEn = "Ten rewards for every letter recited from the Book of Allah",
                        icon = "📖",
                        points = 20,
                        isDone = record.quranWirdDone,
                        isArabic = isArabic,
                        onToggle = {
                            val next = !record.quranWirdDone
                            updateRecord(record.copy(quranWirdDone = next), playSuccessHaptic = next)
                        }
                    )
                }

                item {
                    SimpleWorshipCard(
                        titleAr = "صيام اليوم (فرض أو تطوع)",
                        titleEn = "Fasting Today",
                        subtitleAr = "قال ﷺ: «مَنْ صَامَ يَوْمًا فِي سَبِيلِ اللَّهِ بَعَّدَ اللَّهُ وَجْهَهُ عَنِ النَّارِ سَبْعِينَ خَرِيفًا»",
                        subtitleEn = "Fasting a day for Allah distances one from the Fire by 70 years",
                        icon = "✨",
                        points = 25,
                        isDone = record.fastingDone,
                        isArabic = isArabic,
                        onToggle = {
                            val next = !record.fastingDone
                            updateRecord(record.copy(fastingDone = next), playSuccessHaptic = next)
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}
