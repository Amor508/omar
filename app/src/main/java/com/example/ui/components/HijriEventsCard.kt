package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.time.temporal.ChronoUnit

data class HijriEventItem(
    val titleAr: String,
    val titleEn: String,
    val dateStrAr: String,
    val dateStrEn: String,
    val approxGregorianDate: LocalDate,
    val emoji: String,
    val gradientColors: List<Color>
)

fun computeNextHijriEventDate(
    hijriMonth: Int,
    hijriDay: Int,
    today: LocalDate = LocalDate.now(),
    hijriOffsetDays: Int = 0
): Pair<LocalDate, Int> {
    return try {
        val (currentYear, _, _) = com.example.calculator.HijriCalendarHelper.getHijriTripleOneBased(today, hijriOffsetDays)
        var targetYear = currentYear
        var greg = com.example.calculator.HijriCalendarHelper.toGregorianDate(targetYear, hijriMonth, hijriDay, hijriOffsetDays)
        if (greg.isBefore(today)) {
            targetYear = currentYear + 1
            greg = com.example.calculator.HijriCalendarHelper.toGregorianDate(targetYear, hijriMonth, hijriDay, hijriOffsetDays)
        }
        greg to targetYear
    } catch (_: Exception) {
        today.plusDays(30) to 1448
    }
}

@Composable
fun HijriEventsCard(
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()

    val specs = listOf(
        Triple(9, 1, Triple("شهر رمضان المبارك 🌙", "Holy Month of Ramadan 🌙", "🌙" to listOf(Color(0xFF081B30), Color(0xFF155E75)))),
        Triple(10, 1, Triple("عيد الفطر المبارك 🎆", "Eid al-Fitr 🎆", "🎆" to listOf(Color(0xFF1B4965), Color(0xFF2B6CB0)))),
        Triple(12, 9, Triple("يوم عرفة المبارك 🏔️", "Day of Arafah 🏔️", "🏔️" to listOf(Color(0xFF4A2E35), Color(0xFF8C4A5C)))),
        Triple(12, 10, Triple("عيد الأضحى المبارك 🕋", "Eid al-Adha 🕋", "🕋" to listOf(Color(0xFF134E4A), Color(0xFF0D9488)))),
        Triple(1, 1, Triple("رأس السنة الهجرية 📜", "Islamic New Year 📜", "📜" to listOf(Color(0xFF334155), Color(0xFF475569)))),
        Triple(1, 10, Triple("يوم عاشوراء المبارك 🌾", "Day of Ashura 🌾", "🌾" to listOf(Color(0xFF1E293B), Color(0xFF0F172A)))),
        Triple(7, 27, Triple("ذكرى الإسراء والمعراج ✨", "Isra and Mi'raj ✨", "✨" to listOf(Color(0xFF1E3A5F), Color(0xFF0F2634)))),
        Triple(8, 15, Triple("ليلة النصف من شعبان 🌕", "Mid-Sha'ban 🌕", "🌕" to listOf(Color(0xFF164863), Color(0xFF0B223C))))
    )

    val monthAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )
    val monthEn = listOf(
        "Muharram", "Safar", "Rabi' I", "Rabi' II",
        "Jumada I", "Jumada II", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhul-Qi'dah", "Dhul-Hijjah"
    )

    val events = specs.map { (m, d, meta) ->
        val (gregDate, hYear) = computeNextHijriEventDate(m, d, today)
        val (titleAr, titleEn, emojiAndColors) = meta
        val (emoji, colors) = emojiAndColors
        HijriEventItem(
            titleAr = titleAr,
            titleEn = titleEn,
            dateStrAr = "$d ${monthAr[m - 1]} $hYear هـ",
            dateStrEn = "$d ${monthEn[m - 1]} $hYear AH",
            approxGregorianDate = gregDate,
            emoji = emoji,
            gradientColors = colors
        )
    }.sortedBy { ChronoUnit.DAYS.between(today, it.approxGregorianDate) }

    val nextUpcoming = events.firstOrNull() ?: events[0]
    val daysUntilNext = ChronoUnit.DAYS.between(today, nextUpcoming.approxGregorianDate)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Hijri Events",
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "التقويم الهجري والعد التنازلي 🗓️" else "Hijri Events & Countdown 🗓️",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F2634),
                            fontFamily = CairoFontFamily
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldPrimary.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = if (isArabic) "متبقي $daysUntilNext يوم" else "In $daysUntilNext days",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary,
                            fontFamily = CairoFontFamily
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Featured Next Event Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.horizontalGradient(nextUpcoming.gradientColors)
                    )
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "المناسبة القادمة" else "Next Event",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold,
                                fontFamily = CairoFontFamily
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isArabic) nextUpcoming.titleAr else nextUpcoming.titleEn,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp,
                                fontFamily = CairoFontFamily
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isArabic) nextUpcoming.dateStrAr else nextUpcoming.dateStrEn,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.85f),
                                fontFamily = CairoFontFamily
                            )
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "$daysUntilNext",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    color = GoldAccent,
                                    fontFamily = CairoFontFamily
                                )
                            )
                            Text(
                                text = if (isArabic) "يوماً" else "days",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontFamily = CairoFontFamily
                                )
                            )
                        }
                    }
                }
            }

            // Horizontal Scrollable List of All Hijri Events
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(events) { item ->
                    val days = ChronoUnit.DAYS.between(today, item.approxGregorianDate)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF4F6F5),
                        modifier = Modifier.width(145.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${item.emoji} ${if (isArabic) item.titleAr else item.titleEn}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF0F2634),
                                    fontFamily = CairoFontFamily
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = if (isArabic) item.dateStrAr else item.dateStrEn,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 10.sp,
                                    color = Color.Gray,
                                    fontFamily = CairoFontFamily
                                ),
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = EmeraldPrimary.copy(alpha = 0.1f)
                            ) {
                                Text(
                                    text = if (isArabic) "بعد $days يوم" else "in $days days",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldPrimary,
                                        fontFamily = CairoFontFamily
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
