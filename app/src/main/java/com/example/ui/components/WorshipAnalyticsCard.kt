package com.example.ui.components

import android.content.SharedPreferences
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DailyWorshipRecord
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.WorshipStreakHelper
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private data class DailyAnalyticsPoint(
    val date: LocalDate,
    val labelAr: String,
    val labelEn: String,
    val scorePercent: Int,
    val prayersCount: Int,
    val azkarDone: Boolean,
    val quranDone: Boolean
)

@Composable
fun WorshipAnalyticsCard(
    prefs: SharedPreferences,
    refreshTrigger: DailyWorshipRecord,
    isArabic: Boolean,
    isDark: Boolean
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = Weekly (7d), 1 = Monthly (30d)
    val daysCount = if (mode == 0) 7 else 30

    val points = remember(mode, refreshTrigger) {
        val today = LocalDate.now()
        (daysCount - 1 downTo 0).map { offset ->
            val d = today.minusDays(offset.toLong())
            val key = d.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val rec = WorshipStreakHelper.loadRecordForDate(prefs, key)
            val prayers = listOf(rec.fajrDone, rec.dhuhrDone, rec.asrDone, rec.maghribDone, rec.ishaDone).count { it }
            val sunnahExtras = listOf(rec.sunanDone, rec.duhaDone, rec.qiyamDone, rec.morningAzkarDone, rec.eveningAzkarDone, rec.quranWirdDone).count { it }
            val totalScore = ((prayers * 12) + (sunnahExtras * 6.67f)).toInt().coerceIn(0, 100)
            DailyAnalyticsPoint(
                date = d,
                labelAr = shortArabicDay(d.dayOfWeek),
                labelEn = d.dayOfWeek.name.take(2),
                scorePercent = totalScore,
                prayersCount = prayers,
                azkarDone = rec.morningAzkarDone || rec.eveningAzkarDone,
                quranDone = rec.quranWirdDone
            )
        }
    }

    val avgScore = remember(points) {
        if (points.isEmpty()) 0 else points.map { it.scorePercent }.average().toInt()
    }
    val totalPrayersLogged = remember(points) { points.sumOf { it.prayersCount } }
    val azkarDays = remember(points) { points.count { it.azkarDone } }
    val quranDays = remember(points) { points.count { it.quranDone } }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = if (isDark) 0.35f else 0.2f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("worship_analytics_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header + Weekly/Monthly Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(EmeraldPrimary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = null,
                            tint = if (isDark) GoldAccentLight else EmeraldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isArabic) "تحليل الالتزام والعبادات" else "Worship Analytics",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isArabic) "متوسط الالتزام: $avgScore%" else "Average commitment: $avgScore%",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) GoldAccentLight else EmeraldPrimary
                        )
                    }
                }

                // Period Toggle Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    listOf(
                        if (isArabic) "أسبوعي" else "7D",
                        if (isArabic) "شهري" else "30D"
                    ).forEachIndexed { idx, label ->
                        val active = mode == idx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (active) EmeraldPrimary else Color.Transparent)
                                .clickable { mode = idx }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Chart Canvas
            val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            val gridLineColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            val barPrimary = if (isDark) GoldAccentLight else EmeraldPrimary
            val barSecondary = if (isDark) EmeraldPrimary else Color(0xFF10B981)

            if (mode == 0) {
                // Weekly Rounded Bar Chart
                Column(modifier = Modifier.fillMaxWidth()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(116.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        // Subtle horizontal guide lines
                        drawLine(gridLineColor, Offset(0f, h * 0.5f), Offset(w, h * 0.5f), strokeWidth = 1.5f)
                        drawLine(gridLineColor, Offset(0f, h - 1f), Offset(w, h - 1f), strokeWidth = 1.5f)

                        val count = points.size.coerceAtLeast(1)
                        val slotW = w / count
                        val barW = (slotW * 0.48f).coerceAtMost(28.dp.toPx())

                        points.forEachIndexed { idx, pt ->
                            val left = idx * slotW + (slotW - barW) / 2f
                            // Background track
                            drawRoundRect(
                                color = trackColor,
                                topLeft = Offset(left, 6f),
                                size = Size(barW, h - 10f),
                                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                            )
                            val fillFrac = (pt.scorePercent / 100f).coerceIn(0f, 1f)
                            if (fillFrac > 0.02f) {
                                val barH = ((h - 10f) * fillFrac).coerceAtLeast(barW * 0.6f)
                                drawRoundRect(
                                    brush = Brush.verticalGradient(listOf(barPrimary, barSecondary)),
                                    topLeft = Offset(left, h - 4f - barH),
                                    size = Size(barW, barH),
                                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        points.forEach { pt ->
                            val isToday = pt.date == LocalDate.now()
                            Text(
                                text = if (isArabic) pt.labelAr else pt.labelEn,
                                fontSize = 11.sp,
                                fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (isToday) (if (isDark) GoldAccentLight else EmeraldPrimary) else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            } else {
                // Monthly Smooth Trend Line + Area Fill Chart
                Column(modifier = Modifier.fillMaxWidth()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(116.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        drawLine(gridLineColor, Offset(0f, h * 0.5f), Offset(w, h * 0.5f), strokeWidth = 1.5f)
                        drawLine(gridLineColor, Offset(0f, h - 2f), Offset(w, h - 2f), strokeWidth = 1.5f)

                        if (points.size >= 2) {
                            val stepX = w / (points.size - 1).toFloat()
                            val linePath = Path()
                            val fillPath = Path()
                            points.forEachIndexed { idx, pt ->
                                val x = idx * stepX
                                val y = h - 8f - ((h - 18f) * (pt.scorePercent / 100f).coerceIn(0f, 1f))
                                if (idx == 0) {
                                    linePath.moveTo(x, y)
                                    fillPath.moveTo(x, h - 2f)
                                    fillPath.lineTo(x, y)
                                } else {
                                    linePath.lineTo(x, y)
                                    fillPath.lineTo(x, y)
                                }
                            }
                            fillPath.lineTo(w, h - 2f)
                            fillPath.close()

                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    listOf(barPrimary.copy(alpha = 0.28f), Color.Transparent)
                                )
                            )
                            drawPath(
                                path = linePath,
                                color = barPrimary,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isArabic) "قبل 30 يوماً" else "30 days ago",
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (isArabic) "منتصف الشهر" else "Mid-month",
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (isArabic) "اليوم" else "Today",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) GoldAccentLight else EmeraldPrimary
                        )
                    }
                }
            }

            // 3 Summary Metric Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnalyticsMiniStat(
                    value = "$totalPrayersLogged/${daysCount * 5}",
                    label = if (isArabic) "الصلوات" else "Prayers",
                    isDark = isDark,
                    modifier = Modifier.weight(1f)
                )
                AnalyticsMiniStat(
                    value = "$azkarDays/$daysCount",
                    label = if (isArabic) "أيام الأذكار" else "Azkar Days",
                    isDark = isDark,
                    modifier = Modifier.weight(1f)
                )
                AnalyticsMiniStat(
                    value = "$quranDays/$daysCount",
                    label = if (isArabic) "ورد القرآن" else "Quran Days",
                    isDark = isDark,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AnalyticsMiniStat(
    value: String,
    label: String,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.45f else 0.6f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.5.sp,
                color = if (isDark) GoldAccentLight else EmeraldPrimary
            )
            Text(
                text = label,
                fontSize = 10.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

private fun shortArabicDay(day: DayOfWeek): String = when (day) {
    DayOfWeek.SATURDAY -> "سبت"
    DayOfWeek.SUNDAY -> "أحد"
    DayOfWeek.MONDAY -> "إثن"
    DayOfWeek.TUESDAY -> "ثلا"
    DayOfWeek.WEDNESDAY -> "أرب"
    DayOfWeek.THURSDAY -> "خمي"
    DayOfWeek.FRIDAY -> "جمع"
}
