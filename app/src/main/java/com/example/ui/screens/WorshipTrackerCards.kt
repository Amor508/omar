package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.example.model.DailyWorshipRecord
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.WorshipChallengeStats
import com.example.util.WorshipStreakHelper
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun WeeklyChallengeHeatmapStrip(
    selectedDate: LocalDate,
    isArabic: Boolean,
    prefs: android.content.SharedPreferences,
    currentRecordTrigger: DailyWorshipRecord,
    onSelectDate: (LocalDate) -> Unit
) {
    val stripContext = LocalContext.current
    val today = remember { WorshipStreakHelper.resolveTodayDate(stripContext) }
    val last7Days = remember(today) {
        (6 downTo 0).map { offset -> today.minusDays(offset.toLong()) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, GoldAccent.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        // Date Navigation Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onSelectDate(selectedDate.minusDays(1)) },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Previous Day",
                    tint = GoldAccentLight,
                    modifier = Modifier.size(20.dp)
                )
            }

            val dateText = remember(selectedDate, isArabic) {
                val isToday = selectedDate == today
                if (isToday) {
                    if (isArabic) "تحدي اليوم (${selectedDate.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale("ar")))})"
                    else "Today (${selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH))})"
                } else {
                    if (isArabic) selectedDate.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale("ar")))
                    else selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH))
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                )

                if (selectedDate != today) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        onClick = { onSelectDate(today) },
                        shape = RoundedCornerShape(8.dp),
                        color = GoldAccent
                    ) {
                        Text(
                            text = if (isArabic) "اليوم" else "Today",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF061529),
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp
                            ),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            IconButton(
                onClick = {
                    if (selectedDate.isBefore(today)) {
                        onSelectDate(selectedDate.plusDays(1))
                    }
                },
                enabled = selectedDate.isBefore(today),
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Next Day",
                    tint = if (selectedDate.isBefore(today)) GoldAccentLight else Color.White.copy(alpha = 0.25f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 7-Day Interactive Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            last7Days.forEach { day ->
                val dayKey = day.format(DateTimeFormatter.ISO_LOCAL_DATE)
                val dayRecord = remember(dayKey, currentRecordTrigger) {
                    WorshipStreakHelper.loadRecordForDate(prefs, dayKey)
                }
                val dayScore = dayRecord.calculateScore()
                val dayPrayers = dayRecord.completedPrayersCount()
                val isSelected = day == selectedDate

                val dayLabel = remember(day, isArabic) {
                    day.format(DateTimeFormatter.ofPattern("EEE", if (isArabic) Locale("ar") else Locale.ENGLISH))
                }

                val pillColor = when {
                    isSelected -> GoldAccent.copy(alpha = 0.28f)
                    dayScore >= 80 -> Color(0xFF10B981).copy(alpha = 0.22f)
                    dayScore > 0 -> GoldAccent.copy(alpha = 0.12f)
                    else -> Color.White.copy(alpha = 0.05f)
                }

                val borderColor = when {
                    isSelected -> GoldAccent
                    dayScore >= 80 -> Color(0xFF10B981)
                    dayScore > 0 -> GoldAccent.copy(alpha = 0.45f)
                    else -> Color.White.copy(alpha = 0.12f)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(pillColor)
                        .border(if (isSelected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(12.dp))
                        .clickable { onSelectDate(day) }
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = dayLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isSelected) GoldAccentLight else Color.White.copy(alpha = 0.75f),
                            fontSize = 9.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${day.dayOfMonth}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (dayPrayers == 5) "⭐" else if (dayScore > 0) "$dayPrayers/5" else "•",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (dayPrayers == 5) GoldAccent else Color.White.copy(alpha = 0.75f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
internal fun ChallengeHeroDashboardCard(
    score: Int,
    todayPoints: Int,
    prayersDoneCount: Int,
    totalDeedsDone: Int,
    mosqueCount: Int,
    rankTitle: String,
    rankSubtitle: String,
    rankColor: Color,
    stats: WorshipChallengeStats,
    isArabic: Boolean,
    onShareClick: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (score / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "challengeRingProgress"
    )

    val glowAlpha = 0.6f

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = glowAlpha)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF061628),
                            Color(0xFF0E2B45),
                            Color(0xFF103F5B)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            // Top Rank Pill + Points Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = rankColor.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, rankColor.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = rankTitle,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GoldAccent.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isArabic) "رصيد التحدي: ${stats.totalPointsAllTime} نقطة" else "Total XP: ${stats.totalPointsAllTime}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = GoldAccentLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Center Row: Animated Circular Ring + Detailed Metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Circular Score Ring
                Box(
                    modifier = Modifier.size(106.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(98.dp)) {
                        drawArc(
                            color = Color.White.copy(alpha = 0.12f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(GoldAccent, Color(0xFF10B981), GoldAccentLight, GoldAccent)
                            ),
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$score%",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                fontSize = 23.sp
                            )
                        )
                        Text(
                            text = if (isArabic) "+$todayPoints نقطة" else "+$todayPoints XP",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Right Column: Summary & Streak Badges
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = rankSubtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White.copy(alpha = 0.9f),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    )

                    // Streak & Best Streak Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF59E0B).copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.5f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "🔥 ${stats.currentStreak}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        fontSize = 15.sp
                                    )
                                )
                                Text(
                                    text = if (isArabic) "أيام متتالية" else "Day Streak",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = GoldAccentLight,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF10B981).copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "🏆 ${stats.bestStreak}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        fontSize = 15.sp
                                    )
                                )
                                Text(
                                    text = if (isArabic) "أعلى سلسلة" else "Best Streak",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color(0xFFA7F3D0),
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }
                    }

                    // Mini Stat Pills: Prayers, Mosque
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MiniStatChip(
                            label = if (isArabic) "الفرائض $prayersDoneCount/5" else "Prayers $prayersDoneCount/5",
                            modifier = Modifier.weight(1f)
                        )
                        MiniStatChip(
                            label = if (isArabic) "المسجد $mosqueCount/5" else "Mosque $mosqueCount/5",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun MiniStatChip(
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color.White.copy(alpha = 0.1f),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.padding(vertical = 4.dp, horizontal = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
internal fun MajorChallengeCard(
    challenge: MajorFaithChallenge,
    isActiveGoal: Boolean,
    isArabic: Boolean,
    onSelectAsGoal: () -> Unit
) {
    val progress = (challenge.currentProgress.toFloat() / challenge.targetProgress.toFloat()).coerceIn(0f, 1f)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActiveGoal) Color(0xFF0E2945) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isActiveGoal) 1.8.dp else 1.dp,
            color = if (isActiveGoal) GoldAccent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isActiveGoal) 4.dp else 2.dp),
        modifier = Modifier
            .width(305.dp)
            .clickable { onSelectAsGoal() }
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
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = challenge.emoji, fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isArabic) challenge.titleAr else challenge.titleEn,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Black,
                                color = if (isActiveGoal) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isArabic) "+${challenge.rewardPoints} نقطة مكافأة" else "+${challenge.rewardPoints} Bonus XP",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            )
                        )
                    }
                }

                if (isActiveGoal) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = GoldAccent
                    ) {
                        Text(
                            text = if (isArabic) "تحديك النشط 🎯" else "Active 🎯",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF061529),
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp
                            ),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Text(
                text = if (isArabic) challenge.subtitleAr else challenge.subtitleEn,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = if (isActiveGoal) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.5.sp
                ),
                maxLines = 2
            )

            // Hadith / Virtue Quote Box
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isActiveGoal) Color.Black.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isArabic) challenge.hadithAr else challenge.hadithEn,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AmiriFontFamily,
                        color = if (isActiveGoal) GoldAccentLight else MaterialTheme.colorScheme.onSurface,
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(8.dp)
                )
            }

            // Progress Bar & Counter
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isArabic) "التقدم في التحدي" else "Challenge Progress",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isActiveGoal) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.5.sp
                        )
                    )
                    Text(
                        text = "${challenge.currentProgress} / ${challenge.targetProgress}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldAccent,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp
                        )
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (progress >= 1f) Color(0xFF10B981) else GoldAccent,
                    trackColor = if (isActiveGoal) Color.White.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@Composable
internal fun ChallengeMedalCard(
    badge: ChallengeBadgeItem,
    isArabic: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (badge.isUnlocked) Color(0xFF0E2945) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (badge.isUnlocked) 1.5.dp else 1.dp,
            color = if (badge.isUnlocked) GoldAccent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
        ),
        modifier = Modifier.width(126.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (badge.isUnlocked) GoldAccent.copy(alpha = 0.25f)
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                    )
                    .border(
                        1.dp,
                        if (badge.isUnlocked) GoldAccent else Color.Transparent,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (badge.isUnlocked) badge.emoji else "🔒",
                    fontSize = 20.sp
                )
            }

            Text(
                text = if (isArabic) badge.titleAr else badge.titleEn,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (badge.isUnlocked) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    fontSize = 11.5.sp,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (badge.isUnlocked) GoldAccent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = if (badge.isUnlocked) (if (isArabic) "مكتسب ✓" else "Unlocked ✓") else badge.progressLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (badge.isUnlocked) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp
                    ),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
internal fun SectionBannerHeader(
    titleAr: String,
    titleEn: String,
    subtitleAr: String,
    subtitleEn: String,
    emoji: String,
    isArabic: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = emoji, fontSize = 20.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = if (isArabic) titleAr else titleEn,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.5.sp
                )
            )
            Text(
                text = if (isArabic) subtitleAr else subtitleEn,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 11.sp
                )
            )
        }
    }
}

@Composable
fun PrayerTrackCard(
    nameAr: String,
    nameEn: String,
    virtueAr: String = "",
    virtueEn: String = "",
    emoji: String = "🕌",
    isDone: Boolean,
    inMosque: Boolean,
    isArabic: Boolean,
    onToggleDone: () -> Unit,
    onToggleMosque: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (isDone) Color(0xFF0E2945) else MaterialTheme.colorScheme.surface,
        label = "prayerCardBg"
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(
            width = if (isDone) 1.4.dp else 1.dp,
            color = if (isDone) GoldAccent.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDone) 3.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleDone() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (isDone) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(26.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = emoji, fontSize = 15.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) nameAr else nameEn,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = if (isDone) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.5.sp
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isDone) GoldAccent.copy(alpha = 0.25f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = if (inMosque) "+35 ⭐" else "+25 ⭐",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isDone) GoldAccentLight else MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (virtueAr.isNotEmpty() || virtueEn.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isArabic) virtueAr else virtueEn,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isDone) GoldAccentLight.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Mosque / Jama'ah Interactive Pill Toggle
            Surface(
                onClick = onToggleMosque,
                shape = RoundedCornerShape(10.dp),
                color = if (inMosque) GoldAccent else if (isDone) Color.White.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(
                    1.dp,
                    if (inMosque) GoldAccent else Color.Transparent
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Mosque,
                        contentDescription = null,
                        tint = if (inMosque) Color(0xFF061529) else if (isDone) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isArabic) "في المسجد" else "Mosque",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (inMosque) Color(0xFF061529) else if (isDone) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.5.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun SimpleWorshipCard(
    titleAr: String,
    titleEn: String,
    subtitleAr: String,
    subtitleEn: String,
    icon: String,
    points: Int = 15,
    isDone: Boolean,
    isArabic: Boolean = true,
    onToggle: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (isDone) Color(0xFF0E2945) else MaterialTheme.colorScheme.surface,
        label = "simpleCardBg"
    )

    Card(
        onClick = onToggle,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(
            width = if (isDone) 1.4.dp else 1.dp,
            color = if (isDone) GoldAccent.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDone) 3.dp else 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isDone) GoldAccent.copy(alpha = 0.22f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = icon, fontSize = 20.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isArabic) titleAr else titleEn,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Black,
                                color = if (isDone) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.5.sp
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isDone) GoldAccent.copy(alpha = 0.25f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "+$points ⭐",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isDone) GoldAccentLight else MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = if (isArabic) subtitleAr else subtitleEn,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isDone) GoldAccentLight.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (isDone) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(25.dp)
            )
        }
    }
}
