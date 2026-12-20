package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AzkarDatabase
import com.example.data.SpiritualQuotesDatabase
import com.example.model.AsmaaAllahDatabase
import com.example.model.PrayerDaySchedule
import com.example.model.PrayerType
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.HapticHelper
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField

/**
 * 1. وضع «يوم الجمعة المبارك» التفاعلي (Interactive Blessed Friday Hub)
 * Includes interactive Friday Sunnahs checklist, Friday Salawat counter, Surah Al-Kahf shortcut,
 * and countdown/highlight for the Last Hour before Maghrib (ساعة الإجابة).
 */
@Composable
fun InteractiveFridaySunnahCard(
    selectedDate: LocalDate,
    schedule: PrayerDaySchedule,
    currentTime: LocalTime,
    isArabic: Boolean,
    onReadSurahKahf: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "friday_sunnah_prefs") }
    val dateKey = remember(selectedDate) { selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE) }

    var ghuslDone by remember(dateKey) { mutableStateOf(prefs.getBoolean("${dateKey}_ghusl", false)) }
    var perfumeSiwakDone by remember(dateKey) { mutableStateOf(prefs.getBoolean("${dateKey}_perfume", false)) }
    var earlyMosqueDone by remember(dateKey) { mutableStateOf(prefs.getBoolean("${dateKey}_early", false)) }
    var kahfDone by remember(dateKey) { mutableStateOf(prefs.getBoolean("${dateKey}_kahf", false)) }
    var duaHourDone by remember(dateKey) { mutableStateOf(prefs.getBoolean("${dateKey}_dua_hour", false)) }
    var salawatCount by remember(dateKey) { mutableIntStateOf(prefs.getInt("${dateKey}_salawat", 0)) }

    val maghribTime = schedule.prayers.find { it.type == PrayerType.MAGHRIB }?.time ?: LocalTime.of(18, 0)
    val asrTime = schedule.prayers.find { it.type == PrayerType.ASR }?.time ?: LocalTime.of(15, 30)
    val isNowLastHourBeforeMaghrib = !currentTime.isBefore(maghribTime.minusMinutes(65)) && currentTime.isBefore(maghribTime)
    val minsToMaghrib = Duration.between(currentTime, maghribTime).toMinutes()

    val sunnahItems = listOf(
        Triple("ghusl", if (isArabic) "🚿 الاغتسال والتطهر" else "🚿 Friday Ghusl", ghuslDone),
        Triple("perfume", if (isArabic) "🪥 السواك والتطيب" else "🪥 Siwak & Perfume", perfumeSiwakDone),
        Triple("early", if (isArabic) "🕌 التبكير لصلاة الجمعة" else "🕌 Early Arrival", earlyMosqueDone),
        Triple("kahf", if (isArabic) "📖 قراءة سورة الكهف" else "📖 Surah Al-Kahf", kahfDone),
        Triple("dua_hour", if (isArabic) "🤲 الدعاء في ساعة الإجابة" else "🤲 Last Hour Dua", duaHourDone)
    )
    val completedSunnahs = sunnahItems.count { it.third } + (if (salawatCount >= 10) 1 else 0)

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.5.dp, GoldAccent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF07192D), Color(0xFF103F5B), Color(0xFF051220))
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(GoldAccent.copy(alpha = 0.22f))
                                .border(1.dp, GoldAccent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🕌", fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isArabic) "وضع يوم الجمعة المبارك التفاعلي ✨" else "Blessed Friday Interactive Mode ✨",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    color = GoldAccentLight,
                                    fontSize = 15.sp
                                )
                            )
                            Text(
                                text = if (isArabic) "أتممت $completedSunnahs من 6 سنن نبوية اليوم" else "Completed $completedSunnahs of 6 Friday Sunnahs",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.5.sp
                                )
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = GoldAccent.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, GoldAccent)
                    ) {
                        Text(
                            text = "$completedSunnahs/6",
                            color = GoldAccentLight,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.5.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Highlight for "ساعة الإجابة" (The Answered Hour before Maghrib)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isNowLastHourBeforeMaghrib) Color(0xFFD97706).copy(alpha = 0.28f) else Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(
                        1.dp,
                        if (isNowLastHourBeforeMaghrib) GoldAccent else GoldAccent.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isNowLastHourBeforeMaghrib) {
                                    if (isArabic) "🌟 أنت الآن في «ساعة الإجابة» قبل المغرب!" else "🌟 Now in the Answered Hour before Maghrib!"
                                } else {
                                    if (isArabic) "⏳ ساعة الإجابة يوم الجمعة (آخر ساعة بعد العصر قبل المغرب)" else "⏳ Answered Hour on Friday (Last hour before Maghrib)"
                                },
                                color = GoldAccentLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = if (isNowLastHourBeforeMaghrib) {
                                    if (isArabic) "تفرغ للدعاء الآن؛ باقي $minsToMaghrib دقيقة على أذان المغرب" else "$minsToMaghrib mins left until Maghrib Adhan"
                                } else if (currentTime.isBefore(asrTime)) {
                                    if (isArabic) "تبدأ بعد صلاة العصر وتشتد في الساعة الأخيرة قبل المغرب (${maghribTime.minusHours(1)} - $maghribTime)" else "Starts after Asr, peaking at ${maghribTime.minusHours(1)} - $maghribTime"
                                } else {
                                    if (isArabic) "تقبل الله جمعتكم وصالح أعمالكم ودعواتكم" else "May Allah accept your Friday prayers and supplications"
                                },
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // Interactive Friday Sunnahs Checklist Pills
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sunnahItems) { (key, label, isChecked) ->
                        Surface(
                            onClick = {
                                val nextVal = !isChecked
                                prefs.edit().putBoolean("${dateKey}_$key", nextVal).apply()
                                when (key) {
                                    "ghusl" -> ghuslDone = nextVal
                                    "perfume" -> perfumeSiwakDone = nextVal
                                    "early" -> earlyMosqueDone = nextVal
                                    "kahf" -> kahfDone = nextVal
                                    "dua_hour" -> duaHourDone = nextVal
                                }
                                HapticHelper.vibrateTick(context)
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isChecked) GoldAccent.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, if (isChecked) GoldAccent else Color.White.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isChecked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isChecked) GoldAccentLight else Color.White.copy(alpha = 0.6f),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = label,
                                    color = if (isChecked) GoldAccentLight else Color.White,
                                    fontWeight = if (isChecked) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // Interactive Friday Salawat Counter + Surah Al-Kahf Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            salawatCount++
                            prefs.edit().putInt("${dateKey}_salawat", salawatCount).apply()
                            HapticHelper.vibrateTick(context)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = GoldAccent,
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (isArabic) "📿 صلِّ على النبي ﷺ ($salawatCount)" else "📿 Send Salawat ($salawatCount)",
                                color = Color(0xFF051324),
                                fontWeight = FontWeight.Black,
                                fontSize = 12.5.sp
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            kahfDone = true
                            prefs.edit().putBoolean("${dateKey}_kahf", true).apply()
                            onReadSurahKahf()
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, GoldAccentLight),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White.copy(alpha = 0.08f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.MenuBook, contentDescription = null, tint = GoldAccentLight, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "سورة الكهف" else "Surah Kahf",
                            color = GoldAccentLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * 2. وضع الصيام والإفطار الذكي (الإثنين والخميس + الأيام البيض 13-15 هـ + رمضان + صيام التطوع)
 * Shows live countdown to Maghrib (Iftar) or Fajr (Suhoor/Imsak) + Prophetic Iftar Dua with copy/share.
 */
@Composable
fun SmartFastingAndIftarCard(
    selectedDate: LocalDate,
    schedule: PrayerDaySchedule,
    currentTime: LocalTime,
    hijriOffset: Int = 0,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "fasting_mode_prefs") }
    val dateKey = remember(selectedDate) { selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE) }

    val hijriInfo = remember(selectedDate, hijriOffset) {
        try {
            val (_, hMonth, hDay) = com.example.calculator.HijriCalendarHelper.getHijriTripleOneBased(selectedDate, hijriOffset)
            hDay to hMonth
        } catch (_: Throwable) {
            1 to 1
        }
    }
    val hijriDay = hijriInfo.first
    val hijriMonth = hijriInfo.second

    val isRamadan = hijriMonth == 9
    val isWhiteDay = hijriDay in 13..15
    val isMondayOrThursday = selectedDate.dayOfWeek == DayOfWeek.MONDAY || selectedDate.dayOfWeek == DayOfWeek.THURSDAY
    val isArafah = hijriMonth == 12 && hijriDay == 9
    val isAshura = hijriMonth == 1 && (hijriDay == 9 || hijriDay == 10)
    val isRecommendedFastingDay = isRamadan || isWhiteDay || isMondayOrThursday || isArafah || isAshura

    var userFastingToday by remember(dateKey) {
        mutableStateOf(prefs.getBoolean("${dateKey}_fasting", isRecommendedFastingDay))
    }
    var showIftarDuaShare by remember { mutableStateOf(false) }

    val fajrTime = schedule.prayers.find { it.type == PrayerType.FAJR }?.time ?: LocalTime.of(4, 45)
    val maghribTime = schedule.prayers.find { it.type == PrayerType.MAGHRIB }?.time ?: LocalTime.of(18, 15)

    val isDaytimeFastingWindow = !currentTime.isBefore(fajrTime) && currentTime.isBefore(maghribTime)
    val countdownTarget = if (isDaytimeFastingWindow) maghribTime else fajrTime
    val rawDiffSec = Duration.between(currentTime, countdownTarget).seconds
    val totalRemSec = if (rawDiffSec < 0) rawDiffSec + 86400 else rawDiffSec
    val remHours = totalRemSec / 3600
    val remMins = (totalRemSec % 3600) / 60
    val remSecs = totalRemSec % 60
    val countdownFormatted = String.format("%02d:%02d:%02d", remHours, remMins, remSecs)

    val fastingDayTitle = when {
        isRamadan -> if (isArabic) "🌙 صيام شهر رمضان المبارك ($hijriDay رمضان)" else "🌙 Blessed Ramadan Fast (Day $hijriDay)"
        isArafah -> if (isArabic) "🕋 صيام يوم عرفة المبارك (يكفر سنتين)" else "🕋 Day of Arafah Fast"
        isAshura -> if (isArabic) "🌟 صيام يوم عاشوراء المبارك" else "🌟 Day of Ashura Fast"
        isWhiteDay && isMondayOrThursday -> if (isArabic) "🌕 صيام الأيام البيض (${hijriDay} هـ) وسنة ${if (selectedDate.dayOfWeek == DayOfWeek.MONDAY) "الإثنين" else "الخميس"}" else "🌕 White Days & Sunnah Fast"
        isWhiteDay -> if (isArabic) "🌕 صيام الأيام البيض المباركة ($hijriDay من الشهر الهجري)" else "🌕 Sunnah White Days Fast (Day $hijriDay)"
        selectedDate.dayOfWeek == DayOfWeek.MONDAY -> if (isArabic) "🌿 سنة صيام يوم الإثنين (تُعرض فيه الأعمال)" else "🌿 Sunnah Monday Fast"
        selectedDate.dayOfWeek == DayOfWeek.THURSDAY -> if (isArabic) "🌿 سنة صيام يوم الخميس (تُعرض فيه الأعمال)" else "🌿 Sunnah Thursday Fast"
        else -> if (isArabic) "🌙 وضع الصائم والإفطار والسحور" else "🌙 Fasting, Suhoor & Iftar Companion"
    }

    val iftarDuaAr = "«ذَهَبَ الظَّمَأُ، وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ • اللَّهُمَّ إِنِّي أَسْأَلُكَ بِرَحْمَتِكَ الَّتِي وَسِعَتْ كُلَّ شَيْءٍ أَنْ تَغْفِرَ لِي»"

    if (showIftarDuaShare) {
        DuaCardShareDialog(
            title = if (isArabic) "دعاء إفطار الصائم النبوي" else "Prophetic Iftar Dua",
            arabicText = iftarDuaAr,
            sourceOrVirtue = if (isArabic) "رواه أبو داود وابن ماجه • للصائم عند فطره دعوة لا ترد" else "Sunan Abi Dawud • The fasting person's Dua at Iftar is not rejected",
            isArabic = isArabic,
            onDismiss = { showIftarDuaShare = false }
        )
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0A2438), Color(0xFF123B52), Color(0xFF071A29))
                    )
                )
                .padding(15.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.NightsStay,
                            contentDescription = null,
                            tint = GoldAccentLight,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = fastingDayTitle,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    color = GoldAccentLight,
                                    fontSize = 13.5.sp
                                )
                            )
                            Text(
                                text = if (isArabic) {
                                    "الإمساك (الفجر): ${schedule.prayers.find { it.type == PrayerType.FAJR }?.getFormattedTime(false, true) ?: ""} • الإفطار (المغرب): ${schedule.prayers.find { it.type == PrayerType.MAGHRIB }?.getFormattedTime(false, true) ?: ""}"
                                } else {
                                    "Imsak (Fajr): ${fajrTime} • Iftar (Maghrib): ${maghribTime}"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            userFastingToday = !userFastingToday
                            prefs.edit().putBoolean("${dateKey}_fasting", userFastingToday).apply()
                            HapticHelper.vibrateTick(context)
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (userFastingToday) Color(0xFF10B981).copy(alpha = 0.25f) else Color.White.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, if (userFastingToday) Color(0xFF34D399) else Color.White.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = if (userFastingToday) {
                                if (isArabic) "✓ صائم اليوم" else "✓ Fasting"
                            } else {
                                if (isArabic) "+ نويت الصيام" else "+ Set Fasting"
                            },
                            color = if (userFastingToday) Color(0xFF6EE7B7) else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Live Countdown Bar for Iftar / Suhoor
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Black.copy(alpha = 0.28f),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                tint = GoldAccentLight,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isDaytimeFastingWindow) {
                                    if (isArabic) "الوقت المتبقي لأذان المغرب (الإفطار):" else "Remaining until Maghrib (Iftar):"
                                } else {
                                    if (isArabic) "الوقت المتبقي لأذان الفجر (الإمساك والسحور):" else "Remaining until Fajr (Suhoor/Imsak):"
                                },
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        Text(
                            text = countdownFormatted,
                            color = GoldAccentLight,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }
                }

                // Prophetic Iftar Dua Box + Share/Copy Actions
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.06f),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier.fillMaxWidth()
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
                                text = if (isArabic) "🤲 دعاء الإفطار المأثور عن النبي ﷺ" else "🤲 Prophetic Iftar Supplication",
                                color = GoldAccentLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IconButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("Iftar Dua", iftarDuaAr))
                                        Toast.makeText(context, if (isArabic) "تم نسخ دعاء الإفطار 📋" else "Copied Iftar Dua", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(15.dp))
                                }
                                IconButton(
                                    onClick = { showIftarDuaShare = true },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(Icons.Default.Image, contentDescription = "Share Card", tint = GoldAccentLight, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                        Text(
                            text = iftarDuaAr,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = AmiriFontFamily,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                lineHeight = 25.sp,
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

/**
 * 3. شريط الباحث السريع وموسوعة الـ 220+ آية وحديث وعبارة للمشاركة (Quick Global Search & 220+ Shareable Quotes Bar)
 */
@Composable
fun GlobalSearchAndQuotesHomeBar(
    isArabic: Boolean,
    onOpenGlobalSearch: () -> Unit,
    onOpenShareableQuotesGallery: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalShareableCount = SpiritualQuotesDatabase.QUOTE_CARDS.size
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Button 1: Unified Islamic Global Search
        Surface(
            onClick = onOpenGlobalSearch,
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0B253E),
            border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.65f)),
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(GoldAccent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccentLight, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isArabic) "الباحث الشامل 🔍" else "Global Search 🔍",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.5.sp,
                        maxLines = 1
                    )
                    Text(
                        text = if (isArabic) "آيات • أحاديث • أذكار" else "Verses • Hadiths • Azkar",
                        color = GoldAccentLight,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }
        }

        // Button 2: 220+ Shareable Verses, Hadiths & Quotes Studio
        Surface(
            onClick = onOpenShareableQuotesGallery,
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF122C44),
            border = BorderStroke(1.2.dp, Color(0xFF38BDF8).copy(alpha = 0.65f)),
            modifier = Modifier.weight(1.15f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF38BDF8).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, tint = Color(0xFF7DD3FC), modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isArabic) "مكتبة المشاركة ($totalShareableCount+)" else "Share Library ($totalShareableCount+)",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.5.sp,
                        maxLines = 1
                    )
                    Text(
                        text = if (isArabic) "آيات وأحاديث وعبارات كصور" else "Shareable Image Cards",
                        color = Color(0xFFBAE6FD),
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private data class GlobalSearchResultItem(
    val id: String,
    val categoryBadge: String,
    val title: String,
    val bodyAr: String,
    val subtitleOrSource: String,
    val emoji: String
)

/**
 * 4. نافذة الباحث الإسلامي الشامل (Unified Global Islamic Search across 220+ Verses/Hadiths/Phrases, Azkar, and 99 Names of Allah)
 */
@Composable
fun GlobalIslamicSearchDialog(
    isArabic: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: All, 1: Quran Verses, 2: Hadiths, 3: Quotes & Duas, 4: Azkar, 5: Asmaa Allah
    var shareItemTarget by remember { mutableStateOf<GlobalSearchResultItem?>(null) }

    val allSearchableItems = remember {
        val list = ArrayList<GlobalSearchResultItem>(400)

        // 1. All 220+ Verses, Hadiths, and Spiritual Phrases from SpiritualQuotesDatabase
        SpiritualQuotesDatabase.QUOTE_CARDS.forEach { card ->
            val catBadge = when {
                card.categoryAr == "عبارات وأدعية للمشاركة" -> "عبارة ودعاء"
                card.isAyah -> "آية قرآنية"
                else -> "حديث نبوي"
            }
            list.add(
                GlobalSearchResultItem(
                    id = "quote_${card.id}",
                    categoryBadge = catBadge,
                    title = card.titleAr,
                    bodyAr = "${card.holyTextAr}\n«${card.quoteAr}»",
                    subtitleOrSource = card.referenceAr,
                    emoji = card.iconEmoji
                )
            )
        }

        // 2. All Hisn Al-Muslim Azkar
        AzkarDatabase.AZKAR_ITEMS.forEach { zikr ->
            list.add(
                GlobalSearchResultItem(
                    id = "zikr_${zikr.id}",
                    categoryBadge = "حصن المسلم",
                    title = zikr.attributionAr.ifBlank { zikr.category.titleAr },
                    bodyAr = zikr.arabicText,
                    subtitleOrSource = zikr.virtueAr,
                    emoji = "📿"
                )
            )
        }

        // 3. All 99 Names of Allah
        AsmaaAllahDatabase.NAMES.forEach { name ->
            list.add(
                GlobalSearchResultItem(
                    id = "asma_${name.id}",
                    categoryBadge = "أسماء الله الحسنى",
                    title = "${name.nameAr} (${name.meaningAr})",
                    bodyAr = "${name.explanationAr}\n🤲 ${name.duaAr}",
                    subtitleOrSource = name.quranRefAr,
                    emoji = "✨"
                )
            )
        }

        list
    }

    val filteredItems = remember(searchQuery, selectedTab, allSearchableItems) {
        val q = searchQuery.trim()
        allSearchableItems.filter { item ->
            val tabMatches = when (selectedTab) {
                0 -> true
                1 -> item.categoryBadge == "آية قرآنية"
                2 -> item.categoryBadge == "حديث نبوي"
                3 -> item.categoryBadge == "عبارة ودعاء"
                4 -> item.categoryBadge == "حصن المسلم"
                5 -> item.categoryBadge == "أسماء الله الحسنى"
                else -> true
            }
            if (!tabMatches) return@filter false
            if (q.isEmpty()) return@filter true
            val normalizedQuery = removeArabicDiacritics(q)
            removeArabicDiacritics(item.title).contains(normalizedQuery, ignoreCase = true) ||
                removeArabicDiacritics(item.bodyAr).contains(normalizedQuery, ignoreCase = true) ||
                removeArabicDiacritics(item.subtitleOrSource).contains(normalizedQuery, ignoreCase = true)
        }
    }

    shareItemTarget?.let { item ->
        DuaCardShareDialog(
            title = item.title,
            arabicText = item.bodyAr,
            sourceOrVirtue = item.subtitleOrSource,
            isArabic = isArabic,
            onDismiss = { shareItemTarget = null }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .widthIn(max = 640.dp)
                .heightIn(max = 700.dp)
                .clip(RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF071628),
            border = BorderStroke(1.5.dp, GoldAccent),
            shadowElevation = 20.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(GoldAccent.copy(alpha = 0.2f))
                                .border(1.dp, GoldAccent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccentLight, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isArabic) "الباحث الشامل وموسوعة المشاركة 🔍" else "Global Islamic Search & Quotes 🔍",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.5.sp
                            )
                            Text(
                                text = if (isArabic) "ابحث في ${allSearchableItems.size}+ آية وحديث وعبارة وذكر واسم لله" else "Search ${allSearchableItems.size}+ Verses, Hadiths, Quotes & Azkar",
                                color = GoldAccentLight,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                // Search TextField
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (isArabic) "ابحث عن آية، حديث، دعاء، الفرج، الرزق، الصبر..." else "Search verse, hadith, dua, patience, relief...",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 12.5.sp
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccentLight)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.White.copy(alpha = 0.7f))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = GoldAccent.copy(alpha = 0.4f),
                        focusedContainerColor = Color.White.copy(alpha = 0.06f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.04f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Category Filter Chips
                val tabs = listOf(
                    0 to (if (isArabic) "الكل (${allSearchableItems.size})" else "All"),
                    1 to (if (isArabic) "📖 آيات قرآنية" else "📖 Verses"),
                    2 to (if (isArabic) "📜 أحاديث نبوية" else "📜 Hadiths"),
                    3 to (if (isArabic) "✨ عبارات وأدعية" else "✨ Quotes & Duas"),
                    4 to (if (isArabic) "📿 حصن المسلم" else "📿 Azkar"),
                    5 to (if (isArabic) "🌟 أسماء الله الحسنى" else "🌟 99 Names")
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(tabs) { (tabIdx, label) ->
                        val selected = selectedTab == tabIdx
                        FilterChip(
                            selected = selected,
                            onClick = { selectedTab = tabIdx },
                            label = {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldAccent,
                                selectedLabelColor = Color(0xFF051324),
                                containerColor = Color.White.copy(alpha = 0.08f),
                                labelColor = Color.White
                            ),
                            border = BorderStroke(1.dp, if (selected) GoldAccentLight else Color.White.copy(alpha = 0.2f))
                        )
                    }
                }

                HorizontalDivider(color = GoldAccent.copy(alpha = 0.25f))

                // Results List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredItems, key = { it.id }) { item ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E2944)),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Text(item.emoji, fontSize = 16.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = item.title,
                                            color = GoldAccentLight,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            maxLines = 1
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = GoldAccent.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = item.categoryBadge,
                                            color = GoldAccentLight,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = item.bodyAr,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = AmiriFontFamily,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        lineHeight = 27.sp,
                                        textAlign = TextAlign.Right
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.subtitleOrSource,
                                        color = Color.White.copy(alpha = 0.7f),
                                        fontSize = 11.sp,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        IconButton(
                                            onClick = {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                clipboard.setPrimaryClip(
                                                    ClipData.newPlainText(item.title, "${item.bodyAr}\n— ${item.subtitleOrSource}")
                                                )
                                                Toast.makeText(context, "تم النسخ إلى الحافظة 📋", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color.White, modifier = Modifier.size(16.dp))
                                        }

                                        IconButton(
                                            onClick = { shareItemTarget = item },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(Icons.Default.Image, contentDescription = "Share as Image", tint = GoldAccentLight, modifier = Modifier.size(16.dp))
                                        }

                                        IconButton(
                                            onClick = {
                                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, "${item.bodyAr}\n\n📌 ${item.subtitleOrSource}\n— مُؤَذِّنُ عُمَرْ")
                                                }
                                                context.startActivity(Intent.createChooser(shareIntent, "مشاركة"))
                                            },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(Icons.Default.Share, contentDescription = "Share Text", tint = GoldAccent, modifier = Modifier.size(16.dp))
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
}

private fun removeArabicDiacritics(input: String): String {
    return input
        .replace(Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]"), "")
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('آ', 'ا')
        .replace('ٱ', 'ا')
        .replace('ة', 'ه')
        .replace('ى', 'ي')
}
