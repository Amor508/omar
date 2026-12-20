package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.ui.components.UnifiedScreenHeader
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.time.temporal.ChronoUnit
import java.util.Locale

private data class UpcomingFastDay(
    val titleAr: String,
    val titleEn: String,
    val dateLabel: String,
    val hijriLabel: String,
    val daysLeft: Long,
    val badgeColor: Color
)

@Composable
fun FastingTrackerScreen(
    settings: AppSettings,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val isArabic = settings.language == AppLanguage.ARABIC
    val isDark = settings.isDarkTheme
    val prefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "fasting_tracker_prefs") }

    val today = remember { LocalDate.now() }
    val todayKey = remember(today) { today.format(DateTimeFormatter.ISO_LOCAL_DATE) }
    val todayHijriTriple = remember(today, settings.hijriDateOffset) {
        com.example.calculator.HijriCalendarHelper.getHijriTripleOneBased(today, settings.hijriDateOffset)
    }
    val hYear = todayHijriTriple.first
    val hMonth = todayHijriTriple.second
    val hDay = todayHijriTriple.third

    val initialQada = remember {
        com.example.data.FastingSyncRepository.loadUnifiedQada(context)
    }
    var fastedDates by remember {
        val initial: Set<String> = prefs.getStringSet("fasted_dates", emptySet())
            ?.filterNotNull()
            ?.toSet()
            ?: emptySet()
        mutableStateOf(initial)
    }
    var qadaaTotalOwed by remember { mutableIntStateOf(initialQada.totalOwed) }
    var qadaaCompleted by remember { mutableIntStateOf(initialQada.completedDays) }
    var nightReminderEnabled by remember {
        mutableStateOf(prefs.getBoolean("night_suhoor_reminder", settings.isFastingEveReminderEnabled))
    }

    val isTodayFasted = fastedDates.contains(todayKey)
    val totalFastedCount = fastedDates.size

    val todayOccasion = remember(today, hDay, hMonth, isArabic) {
        describeFastingOccasion(today, hDay, hMonth, isArabic)
    }

    val upcomingDays = remember(today, settings.hijriDateOffset, isArabic) {
        computeUpcomingSunnahFasts(today, settings.hijriDateOffset)
    }

    fun toggleTodayFast() {
        val updated = fastedDates.toMutableSet()
        val nowFasted = if (updated.contains(todayKey)) {
            updated.remove(todayKey)
            false
        } else {
            updated.add(todayKey)
            true
        }
        fastedDates = updated
        prefs.edit().putStringSet("fasted_dates", updated).apply()
        if (hMonth == 9) {
            com.example.data.FastingSyncRepository.syncRamadanDayFast(
                context = context,
                hijriYear = hYear,
                ramadanDay = hDay,
                gregorianDate = today,
                isFasted = nowFasted
            )
        }
        Toast.makeText(
            context,
            if (nowFasted) {
                if (isArabic) "تقبّل الله صيامك وجعله في ميزان حسناتك 🌙" else "May Allah accept your fast 🌙"
            } else {
                if (isArabic) "تم إلغاء تسجيل صيام اليوم" else "Removed today's fast"
            },
            Toast.LENGTH_SHORT
        ).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        UnifiedScreenHeader(
            title = if (isArabic) "متتبّع الصيام وقضاء رمضان" else "Fasting & Qadaa Tracker",
            subtitle = if (isArabic) "$hDay ${hijriMonthNameAr(hMonth)} $hYear هـ" else "$hDay ${hijriMonthNameEn(hMonth)} $hYear AH",
            isArabic = isArabic,
            isDark = isDark,
            leadingIcon = Icons.Default.NightsStay,
            onBack = onBack,
            backTestTag = "fasting_tracker_back_button"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Today's Fasting Hero Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(EmeraldPrimaryDark, EmeraldPrimary)))
                            .padding(18.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = GoldAccent.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = todayOccasion,
                                        color = GoldAccentLight,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = if (isArabic) "الإجمالي: $totalFastedCount يوم" else "Total: $totalFastedCount days",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = if (isArabic) {
                                    if (isTodayFasted) "أنت صائم اليوم بحمد الله 🌙" else "هل تنوي صيام اليوم؟"
                                } else {
                                    if (isTodayFasted) "You logged today's fast 🌙" else "Are you fasting today?"
                                },
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = if (isArabic) {
                                    "«مَن صامَ يَوْمًا في سَبيلِ اللَّهِ، بَعَّدَ اللَّهُ وجْهَهُ عَنِ النَّارِ سَبْعِينَ خَرِيفًا»"
                                } else {
                                    "Whoever fasts a day in the cause of Allah, Allah will distance his face from the Fire by 70 autumns."
                                },
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = { toggleTodayFast() },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isTodayFasted) Color(0xFF14B8A6) else GoldAccent,
                                    contentColor = if (isTodayFasted) Color.White else Color(0xFF061529)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("fasting_toggle_today_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isTodayFasted) {
                                        if (isArabic) "تم تسجيل صيام اليوم ✓" else "Today's Fast Logged ✓"
                                    } else {
                                        if (isArabic) "تسجيل صيام اليوم" else "Log Today as Fasted"
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp
                                )
                            }
                        }
                    }
                }
            }

            // Ramadan Qadaa Counter Card
            item {
                val remaining = (qadaaTotalOwed - qadaaCompleted).coerceAtLeast(0)
                val qadaaProgress = if (qadaaTotalOwed > 0) {
                    (qadaaCompleted.toFloat() / qadaaTotalOwed.toFloat()).coerceIn(0f, 1f)
                } else 0f

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) "عدّاد قضاء أيام رمضان" else "Ramadan Qadaa Counter",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isArabic) {
                                        "المتبقي عليك: $remaining يوم (أتممت $qadaaCompleted من $qadaaTotalOwed)"
                                    } else {
                                        "Remaining: $remaining days ($qadaaCompleted of $qadaaTotalOwed done)"
                                    },
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        if (qadaaTotalOwed > 0) {
                                            qadaaTotalOwed--
                                            if (qadaaCompleted > qadaaTotalOwed) qadaaCompleted = qadaaTotalOwed
                                            val newRem = (qadaaTotalOwed - qadaaCompleted).coerceAtLeast(0)
                                            com.example.data.FastingSyncRepository.saveUnifiedQada(
                                                context = context,
                                                remainingDays = newRem,
                                                completedDays = qadaaCompleted
                                            )
                                            try {
                                                com.example.service.PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)
                                            } catch (_: Throwable) {}
                                        }
                                    },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = GoldAccent)
                                }
                                Text(
                                    text = "$qadaaTotalOwed",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                                IconButton(
                                    onClick = {
                                        if (qadaaTotalOwed < 365) {
                                            qadaaTotalOwed++
                                            val newRem = (qadaaTotalOwed - qadaaCompleted).coerceAtLeast(0)
                                            com.example.data.FastingSyncRepository.saveUnifiedQada(
                                                context = context,
                                                remainingDays = newRem,
                                                completedDays = qadaaCompleted
                                            )
                                            try {
                                                com.example.service.PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)
                                            } catch (_: Throwable) {}
                                        }
                                    },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase", tint = GoldAccent)
                                }
                            }
                        }

                        if (qadaaTotalOwed > 0) {
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { qadaaProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (remaining == 0) Color(0xFF14B8A6) else GoldAccent,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    if (qadaaCompleted < qadaaTotalOwed) {
                                        qadaaCompleted++
                                        val newRem = (qadaaTotalOwed - qadaaCompleted).coerceAtLeast(0)
                                        com.example.data.FastingSyncRepository.saveUnifiedQada(
                                            context = context,
                                            remainingDays = newRem,
                                            completedDays = qadaaCompleted
                                        )
                                        try {
                                            com.example.service.PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)
                                        } catch (_: Throwable) {}
                                        if (!isTodayFasted) toggleTodayFast()
                                    }
                                },
                                enabled = remaining > 0,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 44.dp)
                                    .testTag("fasting_complete_qadaa_day_btn")
                            ) {
                                Text(
                                    text = if (remaining == 0) {
                                        if (isArabic) "أتممت قضاء رمضان بالكامل بحمد الله ✓" else "All Qadaa Completed ✓"
                                    } else {
                                        if (isArabic) "أتممت يوم قضاء اليوم (+1)" else "Mark 1 Qadaa Day Completed"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Night-Before Reminder Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isArabic) "تذكير ليلة الصيام (الاثنين والخميس والبيض)" else "Night-Before Fasting Reminder",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isArabic) "تنبيه لطيف لتبييت النية والاستعداد للسحور" else "Gentle reminder to set intention & prepare Suhoor",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = nightReminderEnabled,
                            onCheckedChange = { checked ->
                                nightReminderEnabled = checked
                                prefs.edit().putBoolean("night_suhoor_reminder", checked).apply()
                                try {
                                    val store = com.example.data.SettingsDataStore(context)
                                    val latest = store.loadSettings()
                                    store.saveSettings(latest.copy(isFastingEveReminderEnabled = checked))
                                } catch (_: Throwable) {}
                                try {
                                    com.example.service.PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)
                                } catch (_: Throwable) {}
                                Toast.makeText(
                                    context,
                                    if (checked) {
                                        if (isArabic) "سيتم تذكيرك الساعة ٩:٠٠ مساءً قبل أيام صيام السنة ✓"
                                        else "Reminder active at 9:00 PM before Sunnah fast days ✓"
                                    } else {
                                        if (isArabic) "تم إيقاف تذكير ليلة الصيام"
                                        else "Night-before fasting reminder disabled"
                                    },
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary)
                        )
                    }
                }
            }

            // Upcoming Sunnah Fasting Days Header
            item {
                Text(
                    text = if (isArabic) "أيام الصيام المباركة القادمة" else "Upcoming Sunnah Fasting Days",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) GoldAccentLight else EmeraldPrimary
                    )
                )
            }

            items(upcomingDays.size) { index ->
                val day = upcomingDays[index]
                Card(
                    shape = RoundedCornerShape(15.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(day.badgeColor.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (day.daysLeft <= 1) Icons.Default.Star else Icons.Default.EventAvailable,
                                    contentDescription = null,
                                    tint = day.badgeColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isArabic) day.titleAr else day.titleEn,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${day.hijriLabel} • ${day.dateLabel}",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = day.badgeColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = when (day.daysLeft) {
                                    0L -> if (isArabic) "اليوم" else "Today"
                                    1L -> if (isArabic) "غداً" else "Tomorrow"
                                    else -> if (isArabic) "بعد ${day.daysLeft} يوم" else "In ${day.daysLeft}d"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = day.badgeColor,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

private fun describeFastingOccasion(date: LocalDate, hDay: Int, hMonth: Int, isArabic: Boolean): String {
    return when {
        hMonth == 9 -> if (isArabic) "شهر رمضان المبارك 🌙" else "Blessed Month of Ramadan 🌙"
        hMonth == 12 && hDay == 9 -> if (isArabic) "يوم عرفة المبارك ✨" else "Day of Arafah ✨"
        hMonth == 1 && hDay == 10 -> if (isArabic) "يوم عاشوراء المبارك ✨" else "Day of Ashura ✨"
        hMonth == 1 && hDay == 9 -> if (isArabic) "يوم تاسوعاء" else "Day of Tasu'a"
        hDay in 13..15 -> if (isArabic) "من الأيام البيض ($hDay هـ) 🌕" else "White Day ($hDay AH) 🌕"
        date.dayOfWeek == DayOfWeek.MONDAY -> if (isArabic) "سنة صيام الاثنين ✨" else "Sunnah Monday Fast ✨"
        date.dayOfWeek == DayOfWeek.THURSDAY -> if (isArabic) "سنة صيام الخميس ✨" else "Sunnah Thursday Fast ✨"
        else -> if (isArabic) "صيام التطوع متاح اليوم" else "Voluntary Fasting Day"
    }
}

private fun computeUpcomingSunnahFasts(today: LocalDate, hijriOffset: Int): List<UpcomingFastDay> {
    val result = mutableListOf<UpcomingFastDay>()
    val formatter = DateTimeFormatter.ofPattern("d MMM", Locale.US)

    for (offset in 0L..32L) {
        val d = today.plusDays(offset)
        val (_, hMonth, hDay) = com.example.calculator.HijriCalendarHelper.getHijriTripleOneBased(d, hijriOffset)
        val hijriStr = "$hDay ${hijriMonthNameAr(hMonth)}"
        val dateStr = d.format(formatter)

        when {
            hMonth == 12 && hDay == 9 -> result.add(
                UpcomingFastDay("يوم عرفة (يُكفّر سنتين)", "Day of Arafah", dateStr, hijriStr, offset, Color(0xFFD97706))
            )
            hMonth == 1 && hDay == 10 -> result.add(
                UpcomingFastDay("يوم عاشوراء (يُكفّر سنة)", "Day of Ashura", dateStr, hijriStr, offset, Color(0xFFD97706))
            )
            hDay in 13..15 && result.count { it.titleAr.contains("البيض") } < 3 -> result.add(
                UpcomingFastDay("الأيام البيض ($hDay ${hijriMonthNameAr(hMonth)})", "White Day ($hDay AH)", dateStr, hijriStr, offset, Color(0xFF0F766E))
            )
            d.dayOfWeek == DayOfWeek.MONDAY && result.none { it.titleAr.contains("الاثنين") } -> result.add(
                UpcomingFastDay("صيام يوم الاثنين", "Sunnah Monday Fast", dateStr, hijriStr, offset, EmeraldPrimary)
            )
            d.dayOfWeek == DayOfWeek.THURSDAY && result.none { it.titleAr.contains("الخميس") } -> result.add(
                UpcomingFastDay("صيام يوم الخميس", "Sunnah Thursday Fast", dateStr, hijriStr, offset, Color(0xFF2563EB))
            )
        }
        if (result.size >= 6) break
    }
    return result.sortedBy { it.daysLeft }
}

private fun hijriMonthNameAr(month: Int): String = when (month) {
    1 -> "محرم"
    2 -> "صفر"
    3 -> "ربيع الأول"
    4 -> "ربيع الآخر"
    5 -> "جمادى الأولى"
    6 -> "جمادى الآخرة"
    7 -> "رجب"
    8 -> "شعبان"
    9 -> "رمضان"
    10 -> "شوال"
    11 -> "ذو القعدة"
    12 -> "ذو الحجة"
    else -> ""
}

private fun hijriMonthNameEn(month: Int): String = when (month) {
    1 -> "Muharram"
    2 -> "Safar"
    3 -> "Rabi' I"
    4 -> "Rabi' II"
    5 -> "Jumada I"
    6 -> "Jumada II"
    7 -> "Rajab"
    8 -> "Sha'ban"
    9 -> "Ramadan"
    10 -> "Shawwal"
    11 -> "Dhu al-Qadah"
    12 -> "Dhu al-Hijjah"
    else -> ""
}
