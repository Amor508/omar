package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.PrayerDaySchedule
import com.example.model.PrayerType
import com.example.ui.components.UnifiedScreenHeader
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import java.time.Duration
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun QiyamSuhoorScreen(
    schedule: PrayerDaySchedule?,
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit,
    onBack: () -> Unit
) {
    val isArabic = settings.language == AppLanguage.ARABIC
    val isDark = settings.isDarkTheme
    val primaryHeadingColor = if (isDark) GoldAccentLight else Color(0xFF0E3A5C)
    val context = LocalContext.current
    val worshipPrefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "worship_tracker_prefs") }
    val todayDateKey = remember { java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE) }
    var isQiyamLoggedToday by remember {
        mutableStateOf(worshipPrefs.getBoolean("${todayDateKey}_qiyam", false))
    }
    var selectedQiyamTier by remember {
        mutableIntStateOf(worshipPrefs.getInt("qiyam_selected_tier", 1))
    }

    var isQiyamEnabled by remember { mutableStateOf(settings.isQiyamNightReminderEnabled) }
    var qiyamMinutes by remember { mutableIntStateOf(settings.qiyamMinutesBeforeFajr) }
    var showTahajjudGuide by remember { mutableStateOf(false) }

    // Calculate Night Thirds (from Maghrib to Fajr)
    val maghribTime = schedule?.prayers?.find { it.type == PrayerType.MAGHRIB }?.time ?: LocalTime.of(18, 0)
    val fajrTime = schedule?.prayers?.find { it.type == PrayerType.FAJR }?.time ?: LocalTime.of(4, 30)

    val nightDurationMinutes = remember(maghribTime, fajrTime) {
        val totalMinutes = if (fajrTime.isBefore(maghribTime)) {
            // crosses midnight
            (24 * 60 - (maghribTime.hour * 60 + maghribTime.minute)) + (fajrTime.hour * 60 + fajrTime.minute)
        } else {
            (fajrTime.hour * 60 + fajrTime.minute) - (maghribTime.hour * 60 + maghribTime.minute)
        }
        totalMinutes
    }

    val oneThirdMinutes = nightDurationMinutes / 3
    val firstThirdEndTime = remember(maghribTime, oneThirdMinutes) {
        maghribTime.plusMinutes(oneThirdMinutes.toLong())
    }
    val midnightTime = schedule?.midnightTime ?: remember(maghribTime, nightDurationMinutes) {
        maghribTime.plusMinutes((nightDurationMinutes / 2).toLong())
    }
    val lastThirdStartTime = schedule?.lastThirdTime ?: remember(maghribTime, oneThirdMinutes) {
        maghribTime.plusMinutes((oneThirdMinutes * 2).toLong())
    }

    val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        UnifiedScreenHeader(
            title = if (isArabic) "منبه قيام الليل والسحور" else "Qiyam & Suhoor Wakeup",
            subtitle = if (isArabic) "حساب الثلث الأخير من الليل وأوقات الاستجابة" else "Calculate last third of the night & wakeup",
            isArabic = isArabic,
            isDark = isDark,
            leadingIcon = Icons.Default.NightsStay,
            onBack = onBack,
            backTestTag = "qiyam_back_button"
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Night Schedule Golden Banner
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF081C32)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isArabic) "الثلث الأخير من الليل الليلة" else "Tonight's Last Third of the Night",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    )
                                )
                                Text(
                                    text = if (isArabic) "وقت النزول الإلهي واستجابة الدعوات" else "Time of divine descent & answered prayers",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f))
                                )
                            }

                            Icon(Icons.Default.NightsStay, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(28.dp))
                        }

                        // Display Time of Last Third
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF103856))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (isArabic) "يبدأ من: ${lastThirdStartTime.format(timeFormatter)} حتى أذان الفجر (${fajrTime.format(timeFormatter)})" else "From ${lastThirdStartTime.format(timeFormatter)} until Fajr (${fajrTime.format(timeFormatter)})",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        fontSize = 15.sp
                                    )
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = if (isArabic) "منتصف الليل الشرعي: ${midnightTime.format(timeFormatter)}" else "Midnight: ${midnightTime.format(timeFormatter)}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = GoldAccent)
                                )
                            }
                        }

                        // 3 Thirds of the Night Breakdown Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple(if (isArabic) "الثلث الأول" else "1st Third", "${maghribTime.format(timeFormatter)}", false),
                                Triple(if (isArabic) "الثلث الأوسط" else "2nd Third", "${firstThirdEndTime.format(timeFormatter)}", false),
                                Triple(if (isArabic) "الثلث الأخير 🌙" else "Last Third 🌙", "${lastThirdStartTime.format(timeFormatter)}", true)
                            ).forEach { (title, startStr, isGold) ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isGold) GoldAccent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f))
                                        .border(
                                            width = 1.dp,
                                            color = if (isGold) GoldAccent else Color.White.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = title,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isGold) GoldAccent else Color.White.copy(alpha = 0.8f)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = startStr,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Hadith on the Last Third
                        Text(
                            text = if (isArabic) "قال رسول الله ﷺ: «يَنْزِلُ رَبُّنَا تَبَارَكَ وَتَعَالَى كُلَّ لَيْلَةٍ إِلَى السَّمَاءِ الدُّنْيَا حِينَ يَبْقَى ثُلُثُ اللَّيْلِ الآخِرُ يَقُولُ: مَنْ يَدْعُونِي فَأَسْتَجِيبَ لَهُ، مَنْ يَسْأَلُنِي فَأُعْطِيَهُ، مَنْ يَسْتَغْفِرُنِي فَأَغْفِرَ لَهُ»." else "Prophet Muhammad (pbuh) said: 'Our Lord descends every night to the lowest heaven when one-third of the night remains and says: Who is calling upon Me that I may answer him? Who is asking of Me that I may give him? Who is seeking My forgiveness that I may forgive him?'",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.9f),
                                lineHeight = 18.sp,
                                fontSize = 11.sp
                            )
                        )

                        // One-Tap Log Qiyam in Faith Challenge Arena
                        Button(
                            onClick = {
                                val nextState = !isQiyamLoggedToday
                                worshipPrefs.edit().putBoolean("${todayDateKey}_qiyam", nextState).apply()
                                isQiyamLoggedToday = nextState
                                if (nextState) {
                                    Toast.makeText(
                                        context,
                                        if (isArabic) "تقبل الله قيامك! تمت إضافة +25 ⭐ وفتح وسام فارس الأسحار في ميدان التحدي 🌙🏆"
                                        else "May Allah accept your Qiyam! +25 ⭐ added in Faith Challenge Arena 🌙🏆",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isQiyamLoggedToday) Color(0xFF10B981) else GoldAccent
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = if (isQiyamLoggedToday) Color.White else Color(0xFF0B1F2C),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isQiyamLoggedToday) {
                                    if (isArabic) "تم تسجيل قيام الليلة في ميدان التحدي (+25 ⭐) ✅" else "Qiyam Logged in Faith Arena (+25 ⭐) ✅"
                                } else {
                                    if (isArabic) "سجّل إتمام قيام الليل الليلة (+25 ⭐ وسام فارس الأسحار)" else "Log Tonight's Qiyam (+25 ⭐ Knight of Dawn)"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = if (isQiyamLoggedToday) Color.White else Color(0xFF0B1F2C)
                            )
                        }
                    }
                }
            }

            // Prophetic Qiyam Verse Tiers Card (مراتب قيام الليل النبوية)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isArabic) "مراتب قيام الليل النبوية 👑" else "Prophetic Qiyam Ranks 👑",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = primaryHeadingColor
                            )
                        )
                        Text(
                            text = if (isArabic)
                                "قال ﷺ: «مَنْ قَامَ بِعَشْرِ آيَاتٍ لَمْ يُكْتَبْ مِنَ الغَافِلِينَ، وَمَنْ قَامَ بِمِائَةِ آيَةٍ كُتِبَ مِنَ القَانِتِينَ، وَمَنْ قَامَ بِأَلْفِ آيَةٍ كُتِبَ مِنَ المُقَنْطِرِينَ»"
                            else
                                "Whoever prays at night with 10 verses is not recorded among the heedless; with 100 verses is recorded among the devout; with 1000 verses is recorded among those with immense reward.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple(1, if (isArabic) "10 آيات" else "10 Ayat", if (isArabic) "لم يكتب من الغافلين" else "Not Heedless"),
                                Triple(2, if (isArabic) "100 آية" else "100 Ayat", if (isArabic) "كُتب من القانتين" else "The Devout"),
                                Triple(3, if (isArabic) "1000 آية" else "1000 Ayat", if (isArabic) "كُتب من المقنطرين" else "Immense Reward")
                            ).forEach { (tier, title, badge) ->
                                val isSel = selectedQiyamTier == tier
                                Card(
                                    onClick = {
                                        selectedQiyamTier = tier
                                        worshipPrefs.edit().putInt("qiyam_selected_tier", tier).apply()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSel) Color(0xFF0E2945) else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp, horizontal = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = title,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 13.sp,
                                            color = if (isSel) GoldAccentLight else MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = badge,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        val tierSuggestion = when (selectedQiyamTier) {
                            1 -> if (isArabic) "💡 تتحقق بـ: ركعتين تقرأ فيهما آية الكرسي وأواخر البقرة أو سورة الإخلاص والمعوذتين (أقل من 5 دقائق)." else "💡 Achieved by: 2 Rak'ahs reading Ayat al-Kursi & Al-Ikhlas (under 5 mins)."
                            2 -> if (isArabic) "💡 تتحقق بـ: قراءة سورة الملك (30 آية) + سورة القلم (52 آية) + المزمل (20 آية) = 102 آية (حوالي 12 دقيقة)." else "💡 Achieved by: Surah Al-Mulk (30) + Al-Qalam (52) + Al-Muzzammil (20) = 102 verses."
                            else -> if (isArabic) "💡 تتحقق بـ: قراءة جزء عمّ كاملاً (564 آية) + جزء تبارك (431 آية) + الفاتحة في الركعات = أكثر من 1000 آية!" else "💡 Achieved by: Reading Juz Amma (564 verses) + Juz Tabarak (431 verses) + Al-Fatihah!"
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isDark) Color(0xFF282112) else Color(0xFFFEF9E7),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = tierSuggestion,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark) GoldAccentLight else Color(0xFF784E06),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            // Qiyam & Suhoor Alarm Switch
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isArabic) "تفعيل منبه قيام الليل والسحور" else "Enable Qiyam & Suhoor Alarm",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                                Text(
                                    text = if (isArabic) "تنبيه لطيف وتدريجي قبل أذان الفجر" else "Gentle alarm before Fajr athan",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                                )
                            }

                            Switch(
                                checked = isQiyamEnabled,
                                onCheckedChange = {
                                    isQiyamEnabled = it
                                    onUpdateSettings(settings.copy(isQiyamNightReminderEnabled = it))
                                    Toast.makeText(context, if (it) (if (isArabic) "تم تفعيل منبه قيام الليل 🌙" else "Qiyam alarm enabled") else (if (isArabic) "تم تعطيل المنبه" else "Alarm disabled"), Toast.LENGTH_SHORT).show()
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = EmeraldPrimary
                                )
                            )
                        }

                        if (isQiyamEnabled) {
                            androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Text(
                                text = if (isArabic) "موعد التنبيه قبل أذان الفجر:" else "Wakeup time before Fajr:",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = primaryHeadingColor
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    Pair(15, if (isArabic) "15 دقيقة" else "15 min"),
                                    Pair(30, if (isArabic) "30 دقيقة" else "30 min"),
                                    Pair(45, if (isArabic) "45 دقيقة" else "45 min"),
                                    Pair(60, if (isArabic) "ساعة كاملة" else "1 hour")
                                ).forEach { (mins, label) ->
                                    val isSelected = qiyamMinutes == mins
                                    Card(
                                        onClick = {
                                            qiyamMinutes = mins
                                            onUpdateSettings(settings.copy(qiyamMinutesBeforeFajr = mins))
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            // Qiyam Alarm Sound Selector + Instant Preview
                            Text(
                                text = if (isArabic) "🔊 تخصيص صوت منبه قيام الليل والسحور:" else "🔊 Qiyam & Suhoor Alarm Sound:",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = primaryHeadingColor
                                )
                            )

                            val qiyamSounds = remember {
                                listOf(
                                    com.example.model.SoundType.TAWASHIH_TOBAR,
                                    com.example.model.SoundType.TAWASHIH_NAQSHBANDI,
                                    com.example.model.SoundType.ATHAN_FAJR,
                                    com.example.model.SoundType.ALERT_PRE_FAJR,
                                    com.example.model.SoundType.ALERT_VOICE_RABBANA_AQIM,
                                    com.example.model.SoundType.ALERT_ISTIGHFAR_TASBIH
                                )
                            }

                            var previewingQiyamSound by remember { mutableStateOf<com.example.model.SoundType?>(null) }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                qiyamSounds.forEach { soundOption ->
                                    val isSel = settings.qiyamAlarmSound == soundOption
                                    val isPlayingThis = previewingQiyamSound == soundOption
                                    Surface(
                                        onClick = {
                                            onUpdateSettings(settings.copy(qiyamAlarmSound = soundOption))
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSel) {
                                            if (isDark) EmeraldPrimary.copy(alpha = 0.22f) else Color(0xFF0E2945).copy(alpha = 0.08f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.55f else 0.7f)
                                        },
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            if (isSel) EmeraldPrimary else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = if (isSel) Icons.Default.Check else Icons.Default.Alarm,
                                                    contentDescription = null,
                                                    tint = if (isSel) (if (isDark) GoldAccentLight else EmeraldPrimary) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = if (isArabic) soundOption.titleAr else soundOption.titleEn,
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSel) primaryHeadingColor else MaterialTheme.colorScheme.onSurface
                                                )
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    if (isPlayingThis) {
                                                        com.example.audio.AudioSynthService.stopSoundWithContext(context)
                                                        previewingQiyamSound = null
                                                    } else {
                                                        previewingQiyamSound = soundOption
                                                        com.example.audio.AudioSynthService.playSoundWithContext(
                                                            context,
                                                            soundOption,
                                                            settings.notificationVolume
                                                        )
                                                    }
                                                },
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = if (isPlayingThis) (if (isArabic) "إيقاف ⏹️" else "Stop ⏹️") else (if (isArabic) "معاينة 🔊" else "Preview 🔊"),
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Test Full-Screen Qiyam Alert Screen Button
                            Button(
                                onClick = {
                                    val testIntent = android.content.Intent(context, com.example.service.PrayerAlarmReceiver::class.java).apply {
                                        action = com.example.service.PrayerAlarmScheduler.ACTION_QIYAM_ALARM
                                        putExtra(com.example.service.PrayerAlarmScheduler.EXTRA_PRAYER_TYPE, PrayerType.FAJR.name)
                                        putExtra(com.example.service.PrayerAlarmScheduler.EXTRA_IS_QIYAM, true)
                                        putExtra(com.example.service.PrayerAlarmScheduler.EXTRA_RESOLVED_SOUND_ID, settings.qiyamAlarmSound.id)
                                    }
                                    context.sendBroadcast(testIntent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A2A1E)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.NightsStay, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isArabic) "تجربة شاشة وصوت منبه قيام الليل الآن 🌙🔔" else "Test Qiyam Wakeup Screen & Alarm Now 🌙🔔",
                                    color = GoldAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }


            // Prophetic Tahajjud Duas & Guide
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GoldAccent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isArabic) "دعاء النبي ﷺ في قيام الليل 🤲" else "Prophetic Tahajjud Dua 🤲",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = primaryHeadingColor
                                    )
                                )
                            }

                            Button(
                                onClick = { showTahajjudGuide = !showTahajjudGuide },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                            ) {
                                Text(
                                    text = if (showTahajjudGuide) (if (isArabic) "إخفاء" else "Hide") else (if (isArabic) "عرض الدعاء" else "Show"),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        AnimatedVisibility(visible = showTahajjudGuide) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val tahajjudDua = "«اللَّهُمَّ لَكَ الحَمْدُ أَنْتَ نُورُ السَّمَاوَاتِ وَالأَرْضِ وَمَنْ فِيهِنَّ، وَلَكَ الحَمْدُ أَنْتَ قَيِّمُ السَّمَاوَاتِ وَالأَرْضِ وَمَنْ فِيهِنَّ، وَلَكَ الحَمْدُ أَنْتَ الحَقُّ، وَوَعْدُكَ الحَقُّ، وَقَوْلُكَ الحَقُّ، وَلِقَاؤُكَ حَقٌّ، وَالجَنَّةُ حَقٌّ، وَالنَّارُ حَقٌّ، وَالنَّبِيُّونَ حَقٌّ، وَمُحَمَّدٌ حَقٌّ، وَالسَّاعَةُ حَقٌّ.\n\nاللَّهُمَّ لَكَ أَسْلَمْتُ، وَبِكَ آمَنْتُ، وَعَلَيْكَ تَوَكَّلْتُ، وَإِلَيْكَ أَنَبْتُ، وَبِكَ خَاصَمْتُ، وَإِلَيْكَ حَاكَمْتُ، فَاغْفِرْ لِي مَا قَدَّمْتُ وَمَا أَخَّرْتُ، وَمَا أَسْرَرْتُ وَمَا أَعْلَنْتُ، أَنْتَ المُقَدِّمُ وَأَنْتَ المُؤَخِّرُ، لاَ إِلَهَ إِلَّا أَنْتَ»."

                                Text(
                                    text = tahajjudDua,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 15.sp,
                                        lineHeight = 24.sp,
                                        textAlign = TextAlign.Center
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("tahajjud_dua", tahajjudDua))
                                        Toast.makeText(context, if (isArabic) "تم نسخ دعاء قيام الليل" else "Copied", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.align(Alignment.CenterHorizontally),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = if (isArabic) "نسخ نص الدعاء" else "Copy Dua Text", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
