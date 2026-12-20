package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookmarkRepository
import com.example.data.HourlyDhikrDatabase
import com.example.model.PrayerDaySchedule
import com.example.model.PrayerTime
import com.example.model.PrayerType
import com.example.ui.components.DuaCardShareDialog
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.DirectBootStorage
import com.example.util.HapticHelper
import com.example.widget.OmarDailyDhikrWidget
import com.example.widget.OmarFullScheduleWidget
import com.example.widget.OmarNextPrayerWidget
import com.example.widget.OmarTasbihWidget
import com.example.widget.OmarWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Calculates interval progress between previous prayer and the target prayer
 */
internal fun calculatePrayerIntervalProgress(
    prayers: List<PrayerTime>,
    target: PrayerTime,
    now: LocalTime
): Float {
    if (prayers.isEmpty()) return 0f
    val targetIndex = prayers.indexOfFirst { it.type == target.type }
    val prevPrayer = if (targetIndex > 0) prayers[targetIndex - 1] else prayers.last()

    val targetSecs = target.time.toSecondOfDay()
    val prevSecs = prevPrayer.time.toSecondOfDay()
    val nowSecs = now.toSecondOfDay()

    val totalSecs = if (targetSecs >= prevSecs) {
        targetSecs - prevSecs
    } else {
        (86400 - prevSecs) + targetSecs
    }

    if (totalSecs <= 0) return 0f

    val elapsed = if (nowSecs >= prevSecs) {
        nowSecs - prevSecs
    } else {
        (86400 - prevSecs) + nowSecs
    }

    return (elapsed.toFloat() / totalSecs.toFloat()).coerceIn(0f, 1f)
}

@Composable
fun CountdownTimeCapsule(
    value: String,
    unitLabel: String,
    isDarkTheme: Boolean
) {
    val capsuleBg = if (isDarkTheme) Color(0xFF0E223A).copy(alpha = 0.88f) else Color.White.copy(alpha = 0.96f)
    val numColor = if (isDarkTheme) Color.White else Color(0xFF091729)
    val labelColor = if (isDarkTheme) GoldAccentLight else Color(0xFF8C6D15)
    val borderColor = if (isDarkTheme) GoldAccent.copy(alpha = 0.45f) else Color(0xFFD0E0EE)

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = capsuleBg),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Black,
                    color = numColor,
                    fontSize = 25.sp,
                    letterSpacing = 1.sp
                )
            )
            Text(
                text = unitLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = labelColor,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

/**
 * Spiritual Friday Blessing Banner Card
 */
@Composable
fun FridayBlessingCard(
    isArabic: Boolean,
    onReadSurahKahf: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.5f)),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0B223D), Color(0xFF154B63))
                    )
                )
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.22f))
                            .border(1.dp, GoldAccent.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🕌", fontSize = 18.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = if (isArabic) "جمعة مباركة وسننها ✨" else "Blessed Friday Sunnahs ✨",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 14.5.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isArabic) "نور ما بين الجمعتين: قراءة سورة الكهف والصلاة على النبي ﷺ" else "Read Surah Al-Kahf & send blessings upon the Prophet ﷺ",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onReadSurahKahf,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color(0xFF091B30)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (isArabic) "سورة الكهف 📖" else "Al-Kahf 📖",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Post-Prayer Remembrance & Supplication Card (تذكير أذكار ما بعد الصلاة)
 */
@Composable
fun PostPrayerDhikrReminderCard(
    isArabic: Boolean,
    onOpenAzkar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.5f)),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0A2038), Color(0xFF14475E))
                    )
                )
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.22f))
                            .border(1.dp, GoldAccent.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "📿", fontSize = 18.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = if (isArabic) "أذكار ما بعد الصلاة المأثورة 📿" else "Post-Prayer Adhkar 📿",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 14.5.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isArabic) "«أستغفر الله (3 مرات)، اللهم أنت السلام ومنك السلام»" else "Supplications and remembrance following Salah",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onOpenAzkar,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color(0xFF091B30)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (isArabic) "الأذكار 📖" else "Adhkar 📖",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Sunnah Fasting Days Reminder Card (الإثنين والخميس)
 */
@Composable
fun FastingSunnahCard(
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.5f)),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF142447), Color(0xFF283B6E))
                    )
                )
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(GoldAccent.copy(alpha = 0.22f))
                        .border(1.dp, GoldAccent.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🌙", fontSize = 18.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = if (isArabic) "سنة صيام النوافل المباركة 🌙" else "Sunnah Fasting Day 🌙",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = GoldAccentLight,
                            fontSize = 14.5.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isArabic) "«تُعرض الأعمال يومي الإثنين والخميس فأحب أن يُعرض عملي وأنا صائم»" else "Deeds are presented on Mondays & Thursdays, fast to gain reward",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun PrayerScheduleHorizontalRow(
    prayerType: PrayerType,
    name: String,
    time: String,
    isArabic: Boolean,
    isNext: Boolean,
    isFocused: Boolean,
    isPassed: Boolean,
    isDarkTheme: Boolean,
    activeRemainingText: String? = null,
    onSelect: () -> Unit,
    onCustomize: (() -> Unit)? = null
) {
    val prayerIcon = when (prayerType) {
        PrayerType.FAJR -> Icons.Default.NightsStay
        PrayerType.SUNRISE -> Icons.Default.WbTwilight
        PrayerType.DHUHR -> Icons.Default.WbSunny
        PrayerType.ASR -> Icons.Default.WbSunny
        PrayerType.MAGHRIB -> Icons.Default.WbTwilight
        PrayerType.ISHA -> Icons.Default.NightsStay
    }

    val isHighlighted = isNext || isFocused
    val rowBgColor = when {
        isHighlighted -> GoldAccent.copy(alpha = if (isDarkTheme) 0.16f else 0.13f)
        else -> Color.Transparent
    }
    val rowBorder = when {
        isHighlighted -> BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.78f))
        else -> null
    }

    val iconContainerBg = when {
        isHighlighted -> GoldAccent.copy(alpha = if (isDarkTheme) 0.24f else 0.20f)
        isPassed -> if (isDarkTheme) Color(0xFF143527) else Color(0xFFE7F5EE)
        else -> if (isDarkTheme) Color(0xFF0E243D) else Color(0xFFEEF5FA)
    }

    val iconTint = when {
        isHighlighted -> if (isDarkTheme) GoldAccentLight else Color(0xFF8C6D15)
        isPassed -> if (isDarkTheme) Color(0xFF6EDBA8) else Color(0xFF15803D)
        else -> if (isDarkTheme) GoldAccentLight.copy(alpha = 0.85f) else Color(0xFF0E4A66)
    }

    val primaryTextColor = if (isDarkTheme) Color.White else Color(0xFF091729)
    val secondaryTextColor = if (isDarkTheme) Color(0xFF9FB2C9) else Color(0xFF4F647B)

    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(12.dp),
        color = rowBgColor,
        border = rowBorder,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag("prayer_row_${prayerType.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(iconContainerBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPassed && !isHighlighted) Icons.Default.CheckCircle else prayerIcon,
                        contentDescription = name,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isHighlighted) FontWeight.ExtraBold else FontWeight.Bold,
                                color = if (isPassed && !isHighlighted) primaryTextColor.copy(alpha = 0.78f) else primaryTextColor,
                                fontSize = 14.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        when {
                            isNext -> {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isDarkTheme) Color(0xFF10B981).copy(alpha = 0.22f) else Color(0xFFDCFCE7)
                                ) {
                                    Text(
                                        text = if (isArabic) "القادمة" else "Next",
                                        color = if (isDarkTheme) Color(0xFF6EE7B7) else Color(0xFF15803D),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            isFocused -> {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = GoldAccent.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = if (isArabic) "محددة" else "Focused",
                                        color = if (isDarkTheme) GoldAccentLight else Color(0xFF8C6D15),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            isPassed -> {
                                Text(
                                    text = if (isArabic) "مضت" else "Passed",
                                    color = secondaryTextColor.copy(alpha = 0.8f),
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 10.5.sp
                                )
                            }
                        }
                    }

                    if (!activeRemainingText.isNullOrBlank()) {
                        Text(
                            text = activeRemainingText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isDarkTheme) GoldAccentLight else Color(0xFF0E4A66),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = time,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = when {
                            isHighlighted -> if (isDarkTheme) GoldAccentLight else Color(0xFF0E3A5C)
                            isPassed -> secondaryTextColor
                            else -> primaryTextColor
                        },
                        fontSize = 15.sp
                    ),
                    maxLines = 1
                )

                if (onCustomize != null) {
                    IconButton(
                        onClick = onCustomize,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = if (isArabic) "تخصيص $name" else "Customize $name",
                            tint = secondaryTextColor.copy(alpha = 0.78f),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(12.dp))
                }
            }
        }
    }
}

/**
 * Quick Islamic Services Grid (الخدمات الإسلامية السريعة المحسنة)
 */
@Composable
fun HomeQuickServicesGrid(
    isArabic: Boolean,
    onNavigateMushafMedina: () -> Unit,
    onNavigateNaturalFontQuran: () -> Unit,
    onNavigateAudio: () -> Unit,
    onNavigateAzkar: () -> Unit,
    onNavigateTasbih: () -> Unit,
    onNavigateQibla: () -> Unit,
    onNavigateWorship: () -> Unit,
    onNavigateKhatmah: () -> Unit,
    onOpenMenu: () -> Unit
) {
    val context = LocalContext.current
    val bookmarkRepo = remember { BookmarkRepository.getInstance(context) }
    val savedPage by bookmarkRepo.lastMushafPage.collectAsState()
    val lastReadPos by bookmarkRepo.lastReadPosition.collectAsState()
    val savedPageSurah = remember(savedPage) {
        (MushafDatabase.SURAHS.lastOrNull { it.page <= savedPage } ?: MushafDatabase.SURAHS.first()).nameAr
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickServiceCard(
                modifier = Modifier.weight(1f),
                title = if (isArabic) "المصحف الشريف" else "Medina Mushaf",
                subtitle = if (isArabic) "ص $savedPage • سورة $savedPageSurah" else "Medina Print • p.$savedPage",
                iconEmoji = "📖",
                gradientColors = listOf(Color(0xFF0A2442), Color(0xFF154B63)),
                onClick = {
                    HapticHelper.vibrateTick(context)
                    onNavigateMushafMedina()
                }
            )

            QuickServiceCard(
                modifier = Modifier.weight(1f),
                title = if (isArabic) "القرآن بالرسم العثماني" else "Uthmani Quran",
                subtitle = if (isArabic) {
                    lastReadPos?.let { "سورة ${it.surahName} • آية ${it.ayahNumber}" } ?: "آيات وتفسير وبحث"
                } else {
                    lastReadPos?.let { "${it.surahName} • Ayah ${it.ayahNumber}" } ?: "Verses & Tafseer"
                },
                iconEmoji = "📝",
                gradientColors = listOf(Color(0xFF132D4F), Color(0xFF1D5D73)),
                onClick = {
                    HapticHelper.vibrateTick(context)
                    onNavigateNaturalFontQuran()
                }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CompactBentoServiceTile(
                modifier = Modifier.weight(1f),
                title = if (isArabic) "القرآن صوتياً" else "Audio Quran",
                subtitle = if (isArabic) "كبار القرّاء" else "Top Reciters",
                iconEmoji = "🎙️",
                gradientColors = listOf(Color(0xFF103644), Color(0xFF1B556B)),
                onClick = {
                    HapticHelper.vibrateTick(context)
                    onNavigateAudio()
                }
            )

            CompactBentoServiceTile(
                modifier = Modifier.weight(1f),
                title = if (isArabic) "حصن المسلم" else "Hisn Muslim",
                subtitle = if (isArabic) "جامع الأذكار" else "Daily Adhkar",
                iconEmoji = "📿",
                gradientColors = listOf(Color(0xFF1C274F), Color(0xFF2E3D75)),
                onClick = {
                    HapticHelper.vibrateTick(context)
                    onNavigateAzkar()
                }
            )

            CompactBentoServiceTile(
                modifier = Modifier.weight(1f),
                title = if (isArabic) "اتجاه القبلة" else "Qibla Compass",
                subtitle = if (isArabic) "تحديد الكعبة" else "Kaaba Finder",
                iconEmoji = "🧭",
                gradientColors = listOf(Color(0xFF153344), Color(0xFF23516B)),
                onClick = {
                    HapticHelper.vibrateTick(context)
                    onNavigateQibla()
                }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CompactBentoServiceTile(
                modifier = Modifier.weight(1f),
                title = if (isArabic) "ميدان التحدي" else "Challenge",
                subtitle = if (isArabic) "الأوسمة والصلوات" else "Streaks & Medals",
                iconEmoji = "🏆",
                gradientColors = listOf(Color(0xFF432818), Color(0xFF7F4F24)),
                isHighlightedGold = true,
                onClick = {
                    HapticHelper.vibrateTick(context)
                    onNavigateWorship()
                }
            )

            CompactBentoServiceTile(
                modifier = Modifier.weight(1f),
                title = if (isArabic) "تحدي الختمة" else "Khatmah Plan",
                subtitle = if (isArabic) "متابع الأجزاء" else "Daily Wird",
                iconEmoji = "📑",
                gradientColors = listOf(Color(0xFF0E2945), Color(0xFF184C69)),
                onClick = {
                    HapticHelper.vibrateTick(context)
                    onNavigateKhatmah()
                }
            )

            CompactBentoServiceTile(
                modifier = Modifier.weight(1f),
                title = if (isArabic) "القائمة الشاملة" else "All Services",
                subtitle = if (isArabic) "كل الأقسام" else "Full Menu",
                iconEmoji = "🕌",
                gradientColors = listOf(Color(0xFF382D12), Color(0xFF6B551C)),
                isHighlightedGold = true,
                onClick = {
                    HapticHelper.vibrateTick(context)
                    onOpenMenu()
                }
            )
        }
    }
}

@Composable
fun CompactBentoServiceTile(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    iconEmoji: String,
    gradientColors: List<Color>,
    isHighlightedGold: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(
            width = if (isHighlightedGold) 1.4.dp else 1.dp,
            color = if (isHighlightedGold) GoldAccent.copy(alpha = 0.8f) else GoldAccent.copy(alpha = 0.4f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(gradientColors))
                .padding(horizontal = 8.dp, vertical = 11.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(GoldAccent.copy(alpha = 0.2f))
                    .border(1.dp, GoldAccent.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = iconEmoji, fontSize = 17.sp)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(1.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = GoldAccentLight,
                    fontSize = 9.5.sp,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun QuickServiceCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    iconEmoji: String,
    gradientColors: List<Color>,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(gradientColors))
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            fontSize = 13.5.sp
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldAccentLight,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp
                        ),
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(GoldAccent.copy(alpha = 0.22f))
                        .border(1.dp, GoldAccent.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = iconEmoji, fontSize = 19.sp)
                }
            }
        }
    }
}

/**
 * Daily Prayer Tracker & Stats Card ("هل صليت اليوم؟")
 */
@Composable
fun DailyPrayerTrackerHomeCard(
    selectedDate: LocalDate,
    schedule: PrayerDaySchedule,
    isArabic: Boolean,
    isDarkTheme: Boolean = false,
    onNavigateWorshipStats: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { DirectBootStorage.getSharedPreferences(context, "worship_tracker_prefs") }
    val dateKey = remember(selectedDate) { selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE) }

    var fajrDone by remember(dateKey) { mutableStateOf(prefs.getBoolean("${dateKey}_fajr", false)) }
    var dhuhrDone by remember(dateKey) { mutableStateOf(prefs.getBoolean("${dateKey}_dhuhr", false)) }
    var asrDone by remember(dateKey) { mutableStateOf(prefs.getBoolean("${dateKey}_asr", false)) }
    var maghribDone by remember(dateKey) { mutableStateOf(prefs.getBoolean("${dateKey}_maghrib", false)) }
    var ishaDone by remember(dateKey) { mutableStateOf(prefs.getBoolean("${dateKey}_isha", false)) }

    fun togglePrayer(prayerKey: String, currentVal: Boolean, onUpdate: (Boolean) -> Unit) {
        val newVal = !currentVal
        prefs.edit().putBoolean("${dateKey}_$prayerKey", newVal).apply()
        onUpdate(newVal)
        if (newVal) {
            HapticHelper.vibrateCompletion(context)
        } else {
            HapticHelper.vibrateTick(context)
        }
    }

    val completedCount = listOf(fajrDone, dhuhrDone, asrDone, maghribDone, ishaDone).count { it }
    val progress = completedCount / 5f

    val streak = remember(dateKey, completedCount) {
        var count = 0
        val testDate = LocalDate.now()
        for (i in 0..30) {
            val key = testDate.minusDays(i.toLong()).format(DateTimeFormatter.ISO_LOCAL_DATE)
            val hasAny = prefs.getBoolean("${key}_fajr", false) ||
                    prefs.getBoolean("${key}_dhuhr", false) ||
                    prefs.getBoolean("${key}_asr", false) ||
                    prefs.getBoolean("${key}_maghrib", false) ||
                    prefs.getBoolean("${key}_isha", false)
            if (hasAny) count++ else if (i > 0) break
        }
        maxOf(count, if (completedCount > 0) 1 else 0)
    }

    val prayersList = remember(schedule, fajrDone, dhuhrDone, asrDone, maghribDone, ishaDone) {
        listOf(
            Triple(PrayerType.FAJR, "fajr", fajrDone),
            Triple(PrayerType.DHUHR, "dhuhr", dhuhrDone),
            Triple(PrayerType.ASR, "asr", asrDone),
            Triple(PrayerType.MAGHRIB, "maghrib", maghribDone),
            Triple(PrayerType.ISHA, "isha", ishaDone)
        )
    }

    val cardBorder = if (isDarkTheme) GoldAccent.copy(alpha = 0.25f) else Color(0xFFD0E0EE)
    val accentTint = if (isDarkTheme) GoldAccentLight else EmeraldPrimary

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accentTint.copy(alpha = 0.14f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = accentTint,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isArabic) "متابعة الصلوات الخمس" else "Daily Prayers Tracker",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val streakSuffix = if (streak > 1) {
                            if (isArabic) " • سلسلة $streak أيام" else " • $streak-day streak"
                        } else ""
                        Text(
                            text = if (isArabic) "أتممت $completedCount من 5$streakSuffix" else "$completedCount of 5 completed$streakSuffix",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (completedCount == 5) Color(0xFF10B981) else GoldAccent.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "$completedCount/5",
                        color = if (completedCount == 5) Color.White else if (isDarkTheme) GoldAccentLight else Color(0xFF8C6D15),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (completedCount == 5) Color(0xFF10B981) else GoldAccent,
                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val isSelectedFriday = selectedDate.dayOfWeek == DayOfWeek.FRIDAY
                prayersList.forEach { (pType, _, isDone) ->
                    val title = pType.getDisplayName(isArabic, isSelectedFriday)

                    Surface(
                        onClick = {
                            when (pType) {
                                PrayerType.FAJR -> togglePrayer("fajr", fajrDone) { fajrDone = it }
                                PrayerType.DHUHR -> togglePrayer("dhuhr", dhuhrDone) { dhuhrDone = it }
                                PrayerType.ASR -> togglePrayer("asr", asrDone) { asrDone = it }
                                PrayerType.MAGHRIB -> togglePrayer("maghrib", maghribDone) { maghribDone = it }
                                PrayerType.ISHA -> togglePrayer("isha", ishaDone) { ishaDone = it }
                                else -> {}
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isDone) GoldAccent.copy(alpha = if (isDarkTheme) 0.18f else 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = if (isDone) BorderStroke(1.dp, GoldAccent.copy(alpha = 0.8f)) else null,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("tracker_pill_${pType.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = title,
                                tint = if (isDone) GoldAccent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isDone) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isDone) {
                                        if (isDarkTheme) GoldAccentLight else Color(0xFF0B2340)
                                    } else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 11.5.sp
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            if (completedCount == 5) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF10B981).copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF059669),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic)
                                "ما شاء الله! أتممت الفرائض الخمس اليوم"
                            else
                                "Alhamdulillah! All 5 prayers completed today",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF059669),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                onClick = {
                    HapticHelper.vibrateTick(context)
                    onNavigateWorshipStats()
                },
                shape = RoundedCornerShape(12.dp),
                color = accentTint.copy(alpha = if (isDarkTheme) 0.14f else 0.09f),
                border = BorderStroke(0.8.dp, accentTint.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("home_challenge_arena_cta")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = accentTint,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isArabic) "ميدان التحدي والأوسمة (٤٠ يوماً)" else "Faith Challenge & Medals",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Icon(
                        imageVector = if (isArabic) Icons.Default.ChevronLeft else Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = accentTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * Ayah of the Day Card Widget (Ornate Full-Width Islamic Card)
 */
@Composable
fun AyahOfTheDayCardWidget(
    modifier: Modifier = Modifier,
    isArabic: Boolean,
    isDarkTheme: Boolean = false,
    onOpenQuotesGallery: (() -> Unit)? = null
) {
    val items = HourlyDhikrDatabase.ITEMS
    var index by remember { mutableIntStateOf(0) }
    val currentItem = items.getOrElse(index) { items.first() }
    val context = LocalContext.current

    val verseText = if (isArabic) currentItem.textAr else currentItem.textEn
    val verseSource = if (isArabic) currentItem.sourceAr else currentItem.sourceEn

    var showShareStudio by remember { mutableStateOf(false) }

    if (showShareStudio) {
        DuaCardShareDialog(
            title = if (isArabic) "آية وتأمل مبارك" else "Ayah & Daily Reflection",
            arabicText = verseText,
            sourceOrVirtue = verseSource,
            isArabic = isArabic,
            onDismiss = { showShareStudio = false }
        )
    }

    val cardBg = if (isDarkTheme) Color(0xFF0C1E34) else MaterialTheme.colorScheme.surface
    val cardBorder = if (isDarkTheme) GoldAccent.copy(alpha = 0.30f) else Color(0xFFD0E0EE)
    val accentTint = if (isDarkTheme) GoldAccentLight else EmeraldPrimary

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp)
        ) {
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
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = if (isDarkTheme) GoldAccentLight else Color(0xFF8C6D15),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "آية وتأمل اليوم" else "Ayah of the Day",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Ayah", "$verseText - $verseSource"))
                            Toast.makeText(context, if (isArabic) "تم نسخ الآية الكريمة" else "Verse copied", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = if (isArabic) "نسخ الآية" else "Copy",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = { showShareStudio = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = if (isArabic) "مشاركة كصورة" else "Share",
                            tint = accentTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = { index = (index + 1) % items.size },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = if (isArabic) "آية أخرى" else "Next Verse",
                            tint = accentTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "« $verseText »",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 17.5.sp,
                    lineHeight = 27.sp,
                    textAlign = if (isArabic) TextAlign.Right else TextAlign.Left
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = verseSource,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = accentTint,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (onOpenQuotesGallery != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        onClick = {
                            HapticHelper.vibrateTick(context)
                            onOpenQuotesGallery()
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = accentTint.copy(alpha = 0.12f),
                        border = BorderStroke(0.8.dp, accentTint.copy(alpha = 0.35f)),
                        modifier = Modifier.testTag("home_quotes_gallery_chip")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                tint = accentTint,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isArabic) "معرض البطاقات" else "Quote Cards",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = accentTint,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Date Navigation & Fasting Strip
 */
@Composable
fun DateAndFastingStrip(
    selectedDate: LocalDate,
    schedule: PrayerDaySchedule,
    isArabic: Boolean,
    onPreviousDay: () -> Unit,
    onToday: () -> Unit,
    onNextDay: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPreviousDay, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = if (isArabic) Icons.Default.ChevronRight else Icons.Default.ChevronLeft,
                    contentDescription = "Previous",
                    tint = EmeraldPrimary
                )
            }

            Surface(
                onClick = onToday,
                shape = RoundedCornerShape(10.dp),
                color = if (selectedDate.isEqual(LocalDate.now())) GoldAccent else Color(0xFFEEF5FA),
                modifier = Modifier.clip(RoundedCornerShape(10.dp))
            ) {
                Text(
                    text = if (selectedDate.isEqual(LocalDate.now())) {
                        if (isArabic) "اليوم (${schedule.dateString})" else "Today (${schedule.dateString})"
                    } else schedule.dateString,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (selectedDate.isEqual(LocalDate.now())) Color(0xFF0F2634) else Color(0xFF1E293B),
                        fontSize = 12.5.sp
                    ),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            IconButton(onClick = onNextDay, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = if (isArabic) Icons.Default.ChevronLeft else Icons.Default.ChevronRight,
                    contentDescription = "Next",
                    tint = EmeraldPrimary
                )
            }
        }
    }
}

@Composable
internal fun HomeWidgetsQuickPinCard(isArabic: Boolean) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isArabic) "أضف ويدجت «مؤذن عمر» لشاشة هاتفك الخارجية ✨" else "Pin Muezzin Omar Widgets to Home Screen ✨",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        text = if (isArabic) "اختر الويدجت المفضل لتثبيته أو اضغط لتحديث جميع الويدجات فوراً" else "Tap any widget below to pin it to your launcher",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldPrimary.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                    modifier = Modifier.clickable {
                        CoroutineScope(Dispatchers.IO).launch {
                            OmarWidgetUpdater.updateAllWidgets(context)
                        }
                        Toast.makeText(
                            context,
                            if (isArabic) "تم تنشيط وتحديث جميع الويدجات على الشاشة الرئيسية بنجاح 🔄✨"
                            else "All Home Screen widgets refreshed 🔄✨",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                ) {
                    Text(
                        text = if (isArabic) "تحديث الكل 🔄" else "Refresh 🔄",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            val widgetItems = listOf(
                Triple(
                    if (isArabic) "🕌 الصلاة القادمة" else "🕌 Next Prayer",
                    if (isArabic) "العداد التنازلي والتاريخ" else "Countdown & Hijri",
                    OmarNextPrayerWidget::class.java
                ),
                Triple(
                    if (isArabic) "🗓️ جدول الصلوات الـ5" else "🗓️ 5 Prayers Schedule",
                    if (isArabic) "مواقيت اليوم كاملة" else "Full daily schedule",
                    OmarFullScheduleWidget::class.java
                ),
                Triple(
                    if (isArabic) "📖 ذكر وآية اليوم" else "📖 Daily Dhikr & Ayah",
                    if (isArabic) "يتجدد على شاشتك" else "Refreshes on screen",
                    OmarDailyDhikrWidget::class.java
                ),
                Triple(
                    if (isArabic) "📿 المسبحة التفاعلية" else "📿 Interactive Tasbih",
                    if (isArabic) "تسبيح مباشر بدون فتح التطبيق" else "Count directly on screen",
                    OmarTasbihWidget::class.java
                )
            )

            widgetItems.chunked(2).forEach { rowPair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowPair.forEach { (title, subtitle, cls) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF0E243D),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    OmarWidgetUpdater.requestPinWidget(context, cls, isArabic)
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = GoldAccent,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = subtitle,
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = GoldAccent.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = if (isArabic) "+ تثبيت للشاشة" else "+ Pin Widget",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccentLight,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
