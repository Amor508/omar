package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RamadanDailyGem
import com.example.data.SacredMonthInfo
import com.example.data.SacredSeasonsDatabase
import com.example.data.SacredSeasonsExtendedData
import com.example.model.AppSettings
import com.example.model.PrayerDaySchedule
import com.example.model.PrayerType
import com.example.model.SeasonalDecorationMode
import com.example.model.SoundCategory
import com.example.model.SoundType
import com.example.ui.components.SacredOasisPalette
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.ImsakiyaExportRow
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

private enum class RamadanDailyContentTab(val labelAr: String, val labelEn: String) {
    DUAS("أدعية الإفطار", "Duas"),
    DAILY_GEMS("نفحات ٣٠ يوماً", "30-Day Gems"),
    KHATMAH("خطة الختمة", "Khatmah")
}

private enum class ImsakiyaFilter(val labelAr: String, val labelEn: String) {
    ALL("الكل (٣٠ يوماً)", "All (30)"),
    LAST_TEN("العشر الأواخر", "Last 10"),
    FASTED("ما صمته", "Fasted")
}

private enum class SeasonalSoundFilter(val labelAr: String, val labelEn: String) {
    ALL("الكل", "All"),
    SEASONAL("موسمية", "Seasonal"),
    TAWASHIH("ابتهالات", "Tawashih"),
    SUHOOR_VOICES("أصوات السحور", "Suhoor Voices")
}

@Composable
internal fun SeasonalMiniAudioPlayerCard(
    sound: SoundType,
    positionMs: Long,
    durationMs: Long,
    isArabic: Boolean,
    onSeek: (Float) -> Unit,
    onStop: () -> Unit
) {
    val safeDur = durationMs.coerceAtLeast(1L)
    val fraction = if (durationMs > 0L) (positionMs.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f) else 0f

    Surface(
        color = SacredOasisPalette.CardHighlight,
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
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
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(GoldAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = SacredOasisPalette.OnGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isArabic) sound.titleAr else sound.titleEn,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${formatDurationMmSs(positionMs)} / ${if (durationMs > 0L) formatDurationMmSs(durationMs) else "--:--"}",
                            color = GoldAccentLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFB91C1C),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onStop() }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isArabic) "إيقاف" else "Stop",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            if (durationMs > 1000L) {
                Slider(
                    value = fraction,
                    onValueChange = onSeek,
                    colors = SliderDefaults.colors(
                        thumbColor = GoldAccent,
                        activeTrackColor = GoldAccent,
                        inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                )
            }
        }
    }
}

private fun formatDurationMmSs(ms: Long): String {
    val secs = (ms / 1000L).coerceAtLeast(0L)
    val mins = secs / 60L
    val remSecs = secs % 60L
    return String.format(Locale.US, "%02d:%02d", mins, remSecs)
}

@Composable
internal fun RamadanIftarSuhoorHeroCard(
    schedule: PrayerDaySchedule,
    currentTime: LocalTime,
    settings: AppSettings,
    isArabic: Boolean,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    onPlaySound: (SoundType) -> Unit,
    onCopyText: (String) -> Unit,
    onShareCard: (title: String, body: String, source: String) -> Unit
) {
    val fajrPrayer = schedule.prayers.find { it.type == PrayerType.FAJR }
    val maghribPrayer = schedule.prayers.find { it.type == PrayerType.MAGHRIB }
    val fajrTime = fajrPrayer?.time ?: LocalTime.of(4, 30)
    val maghribTime = maghribPrayer?.time ?: LocalTime.of(18, 0)
    val imsakTime = schedule.imsakTime
    val suhoorAlarmTime = fajrTime.minusMinutes(settings.suhoorMinutesBeforeFajr.toLong())

    val isDaytimeFast = !currentTime.isBefore(fajrTime) && currentTime.isBefore(maghribTime)
    val nextTarget = if (isDaytimeFast) maghribTime else fajrTime
    val remDuration = remember(currentTime, nextTarget) {
        val d = Duration.between(currentTime, nextTarget)
        if (d.isNegative) d.plusHours(24) else d
    }
    val totalWindowMins = remember(fajrTime, maghribTime, isDaytimeFast) {
        if (isDaytimeFast) {
            Duration.between(fajrTime, maghribTime).toMinutes().coerceAtLeast(1L)
        } else {
            val d = Duration.between(maghribTime, fajrTime)
            (if (d.isNegative) d.plusHours(24) else d).toMinutes().coerceAtLeast(1L)
        }
    }
    val elapsedProgress = remember(remDuration, totalWindowMins) {
        val remMins = remDuration.toMinutes().coerceIn(0L, totalWindowMins)
        ((totalWindowMins - remMins).toFloat() / totalWindowMins.toFloat()).coerceIn(0f, 1f)
    }

    val hours = remDuration.toHours()
    val mins = remDuration.toMinutes() % 60

    fun formatAmPm(t: LocalTime): String {
        val h12 = if (t.hour % 12 == 0) 12 else t.hour % 12
        val suffix = if (t.hour < 12) "ص" else "م"
        return String.format(Locale.US, "%02d:%02d %s", h12, t.minute, suffix)
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF10375A), Color(0xFF0A223D), Color(0xFF061529))
                    )
                )
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GoldAccent.copy(alpha = 0.18f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (isDaytimeFast) Icons.Default.WbSunny else Icons.Default.NightsStay,
                            contentDescription = null,
                            tint = GoldAccentLight,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isDaytimeFast) "نهار الصيام والذكر" else "ليل التراويح والسحور",
                            color = GoldAccentLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Text(
                    text = "انقضى ${(elapsedProgress * 100).toInt()}%",
                    color = SacredOasisPalette.TealSoft,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = if (isDaytimeFast) "الوقت المتبقي على مدفع الإفطار وأذان المغرب" else "الوقت المتبقي على الإمساك وأذان الفجر",
                color = GoldAccentLight,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.5.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = String.format(Locale.US, "%02d ساعة : %02d دقيقة", hours, mins),
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 26.sp
            )

            LinearProgressIndicator(
                progress = { elapsedProgress },
                color = GoldAccent,
                trackColor = Color.White.copy(alpha = 0.14f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text("السحور", color = Color.White.copy(alpha = 0.72f), fontSize = 10.5.sp)
                    Text(
                        text = formatAmPm(suhoorAlarmTime),
                        color = GoldAccentLight,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text("الإمساك (-${settings.imsakMinutesBeforeFajr}د)", color = SacredOasisPalette.TealSoft, fontSize = 10.5.sp)
                    Text(
                        text = formatAmPm(imsakTime),
                        color = SacredOasisPalette.TealSoft,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text("الفجر", color = Color.White.copy(alpha = 0.72f), fontSize = 10.5.sp)
                    Text(
                        text = fajrPrayer?.getFormattedTime(false, isArabic) ?: "04:30 ص",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text("الإفطار", color = Color.White.copy(alpha = 0.72f), fontSize = 10.5.sp)
                    Text(
                        text = maghribPrayer?.getFormattedTime(false, isArabic) ?: "06:00 م",
                        color = GoldAccent,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val cannonPlaying = isAudioPlaying && currentlyPlayingSound == SoundType.IFTAR_CANNON
                Button(
                    onClick = { onPlaySound(SoundType.IFTAR_CANNON) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (cannonPlaying) Color(0xFFB91C1C) else GoldAccent,
                        contentColor = if (cannonPlaying) Color.White else SacredOasisPalette.OnGold
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (cannonPlaying) Icons.Default.Stop else Icons.Default.GraphicEq,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (cannonPlaying) "إيقاف المدفع" else "مدفع الإفطار",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }

                val suhoorPlaying = isAudioPlaying && currentlyPlayingSound == settings.suhoorAlarmSound
                Button(
                    onClick = { onPlaySound(settings.suhoorAlarmSound) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (suhoorPlaying) Color(0xFFB91C1C) else SacredOasisPalette.SecondaryButton,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (suhoorPlaying) Icons.Default.Stop else Icons.Default.Alarm,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (suhoorPlaying) "إيقاف السحور" else "صوت السحور",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }

            val isNearIftar = isDaytimeFast && remDuration.toMinutes() in 0L..45L
            var showIftarDua by remember(isNearIftar) { mutableStateOf(isNearIftar) }
            val iftarDuaText = "«ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الأَجْرُ إِنْ شَاءَ اللَّهُ»"
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isNearIftar) GoldAccent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f),
                border = BorderStroke(
                    1.dp,
                    if (isNearIftar) GoldAccent.copy(alpha = 0.72f) else GoldAccent.copy(alpha = 0.28f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("iftar_dua_quick_banner")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showIftarDua = !showIftarDua },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = GoldAccentLight,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isNearIftar) "اقترب الإفطار • دعاء الإفطار المأثور" else "دعاء الإفطار المأثور",
                                color = GoldAccentLight,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        }
                        Icon(
                            imageVector = if (showIftarDua) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "عرض دعاء الإفطار",
                            tint = GoldAccentLight,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    AnimatedVisibility(visible = showIftarDua) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = iftarDuaText,
                                color = Color.White,
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.5.sp,
                                lineHeight = 25.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "رواه أبو داود • وللصائم عند فطره دعوة لا تُرد",
                                color = SacredOasisPalette.TealSoft,
                                fontSize = 10.5.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.10f),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onCopyText(iftarDuaText) }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "نسخ", tint = Color.White, modifier = Modifier.size(14.dp))
                                        Text("نسخ الدعاء", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = GoldAccent.copy(alpha = 0.24f),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            onShareCard(
                                                "دعاء الإفطار المأثور",
                                                iftarDuaText,
                                                "رواه أبو داود • تطبيق مؤذن عمر"
                                            )
                                        }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = "مشاركة", tint = GoldAccentLight, modifier = Modifier.size(14.dp))
                                        Text("مشاركة كبطاقة", color = GoldAccentLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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

@Composable
internal fun UnifiedRamadanDailySuiteCard(
    selectedGemDay: Int,
    onSelectGemDay: (Int) -> Unit,
    targetKhatmahCount: Int,
    onSelectKhatmahCount: (Int) -> Unit,
    liveMushafPage: Int,
    currentRamadanDay: Int,
    onCopyText: (String) -> Unit,
    onShareCard: (String, String, String) -> Unit,
    onOpenMushafPage: (Int) -> Unit
) {
    var activeInnerTab by remember { mutableStateOf(RamadanDailyContentTab.DUAS) }
    val gem: RamadanDailyGem = remember(selectedGemDay) {
        SacredSeasonsDatabase.RAMADAN_30_DAYS_GEMS.getOrElse(selectedGemDay - 1) {
            SacredSeasonsDatabase.RAMADAN_30_DAYS_GEMS.first()
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SacredOasisPalette.CardSurface),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.34f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "زاد رمضان اليومي (الأدعية • النفحات • الختمة)",
                color = GoldAccentLight,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.5.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RamadanDailyContentTab.entries.forEach { tab ->
                    val selected = activeInnerTab == tab
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) GoldAccent else Color.White.copy(alpha = 0.08f),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { activeInnerTab = tab }
                    ) {
                        Text(
                            text = tab.labelAr,
                            color = if (selected) SacredOasisPalette.OnGold else Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            when (activeInnerTab) {
                RamadanDailyContentTab.DUAS -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SacredSeasonsDatabase.RAMADAN_IFTAR_DUAS.forEach { (title, duaText) ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.05f),
                                border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.25f)),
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
                                            text = title,
                                            color = GoldAccentLight,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                            IconButton(
                                                onClick = { onCopyText("$title\n$duaText") },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .size(36.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ContentCopy,
                                                    contentDescription = "نسخ",
                                                    tint = Color.White.copy(alpha = 0.8f),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    onShareCard(
                                                        title,
                                                        duaText,
                                                        "واحة شهر رمضان والأشهر الحرم • مؤذن عمر"
                                                    )
                                                },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .size(36.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Share,
                                                    contentDescription = "مشاركة",
                                                    tint = GoldAccentLight,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = duaText,
                                        color = Color.White,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 24.sp
                                    )
                                }
                            }
                        }
                    }
                }

                RamadanDailyContentTab.DAILY_GEMS -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            (1..30).forEach { day ->
                                val isSelected = day == selectedGemDay
                                val isLastTenOdd = day >= 21 && day % 2 == 1
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        isSelected -> GoldAccent
                                        isLastTenOdd -> GoldAccent.copy(alpha = 0.22f)
                                        else -> Color.White.copy(alpha = 0.08f)
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) Color.White else if (isLastTenOdd) GoldAccent else Color.Transparent
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectGemDay(day) }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        if (isLastTenOdd) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = if (isSelected) SacredOasisPalette.OnGold else GoldAccentLight,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                        Text(
                                            text = "$day",
                                            color = if (isSelected) SacredOasisPalette.OnGold else Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = gem.titleAr,
                                color = GoldAccentLight,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    onShareCard(
                                        gem.titleAr,
                                        "${gem.duaAr}\n\n${gem.reflectionAr}",
                                        gem.actionTipAr
                                    )
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(36.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "مشاركة", tint = GoldAccentLight, modifier = Modifier.size(16.dp))
                            }
                        }

                        Text(
                            text = gem.duaAr,
                            color = Color.White,
                            fontFamily = AmiriFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 25.sp
                        )

                        Text(
                            text = gem.actionTipAr,
                            color = GoldAccentLight.copy(alpha = 0.92f),
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }

                RamadanDailyContentTab.KHATMAH -> {
                    val sync = remember(liveMushafPage, targetKhatmahCount, currentRamadanDay) {
                        SacredSeasonsExtendedData.calculateRamadanKhatmahProgress(
                            currentMushafPage = liveMushafPage,
                            targetKhatmahCount = targetKhatmahCount,
                            ramadanDayNumber = currentRamadanDay
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                1 to "ختمة (جزء/يوم)",
                                2 to "ختمتان (جزآن/يوم)",
                                3 to "٣ ختمات (٣ أجزاء)"
                            ).forEach { (count, label) ->
                                val selected = targetKhatmahCount == count
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) GoldAccent else Color.White.copy(alpha = 0.08f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSelectKhatmahCount(count) }
                                ) {
                                    Text(
                                        text = label,
                                        color = if (selected) SacredOasisPalette.OnGold else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SacredOasisPalette.CardElevated,
                            border = BorderStroke(0.9.dp, SacredOasisPalette.TealAccent.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(11.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "مزامنة تلقائية مع مصحف المدينة",
                                        color = SacredOasisPalette.TealSoft,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp
                                    )
                                    Text(
                                        text = "${sync.completionPercent}% • ص ${sync.currentMushafPage}/604",
                                        color = GoldAccentLight,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (sync.completionPercent / 100f).coerceIn(0f, 1f) },
                                    color = SacredOasisPalette.TealAccent,
                                    trackColor = Color.White.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                                Text(
                                    text = when {
                                        sync.pagesDeltaFromSchedule >= 0 -> "ما شاء الله! أنت متقدم أو مواكب لورد اليوم بفارق +${sync.pagesDeltaFromSchedule} صفحة"
                                        else -> "وردك المستهدف لليوم $currentRamadanDay يصل إلى صفحة ${sync.expectedPageForDay} (المتبقي ${-sync.pagesDeltaFromSchedule} صفحة)"
                                    },
                                    color = Color.White.copy(alpha = 0.88f),
                                    fontSize = 11.5.sp
                                )
                            }
                        }

                        Text(
                            text = "وردك اليومي الميسر: اقرأ (${sync.pagesPerPrayer} صفحات) دبر كل صلاة من الصلوات الخمس = ${sync.pagesPerDay} صفحة يومياً.",
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 19.sp
                        )

                        Button(
                            onClick = { onOpenMushafPage(sync.nextPageToOpen) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldAccent,
                                contentColor = SacredOasisPalette.OnGold
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("open_synced_mushaf_wird_button")
                        ) {
                            Icon(imageVector = Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "متابعة وردك في المصحف (صفحة ${sync.nextPageToOpen})",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun Ramadan30DayImsakiyaCard(
    settings: AppSettings,
    ramadanHijriYear: Int,
    ramadanStartGregorian: LocalDate,
    imsakiyaRows: List<ImsakiyaExportRow>,
    currentRamadanDay: Int,
    fastedDaysSet: Set<Int>,
    onToggleDayFasted: (Int) -> Unit,
    onUpdateImsakMinutes: (Int) -> Unit,
    onOpenExportStudio: () -> Unit,
    onSaveImsakiya: (List<ImsakiyaExportRow>) -> Unit
) {
    var filter by remember { mutableStateOf(ImsakiyaFilter.ALL) }
    var isExpandedAll by remember { mutableStateOf(false) }

    val gregorianRangeLabel = remember(ramadanStartGregorian) {
        val endDate = ramadanStartGregorian.plusDays(29)
        val startStr = SacredSeasonsExtendedData.formatGregorianDayMonthAr(ramadanStartGregorian)
        val endStr = SacredSeasonsExtendedData.formatGregorianDayMonthAr(endDate)
        "$startStr — $endStr ${endDate.year} م"
    }

    val filteredRows = remember(imsakiyaRows, filter, fastedDaysSet) {
        when (filter) {
            ImsakiyaFilter.ALL -> imsakiyaRows
            ImsakiyaFilter.LAST_TEN -> imsakiyaRows.filter { it.dayNumber >= 21 }
            ImsakiyaFilter.FASTED -> imsakiyaRows.filter { fastedDaysSet.contains(it.dayNumber) }
        }
    }

    val visibleRows = remember(filteredRows, isExpandedAll, currentRamadanDay, filter) {
        if (isExpandedAll || filter != ImsakiyaFilter.ALL) {
            filteredRows
        } else {
            val startIdx = (currentRamadanDay - 1).coerceIn(0, (filteredRows.size - 6).coerceAtLeast(0))
            filteredRows.subList(startIdx, (startIdx + 6).coerceAtMost(filteredRows.size))
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SacredOasisPalette.CardSurface),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.34f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ramadan_imsakiya_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "إمساكية رمضان $ramadanHijriYear هـ (${settings.customCityNameAr})",
                        color = GoldAccentLight,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "الموافق: $gregorianRangeLabel",
                        color = Color.White.copy(alpha = 0.76f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "صمت ${fastedDaysSet.size}/30",
                    color = SacredOasisPalette.TealSoft,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
            }

            LinearProgressIndicator(
                progress = { (fastedDaysSet.size / 30f).coerceIn(0f, 1f) },
                color = GoldAccent,
                trackColor = Color.White.copy(alpha = 0.14f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الإمساك:",
                    color = SacredOasisPalette.TealSoft,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    listOf(0, 5, 10, 15, 20).forEach { mins ->
                        val selected = settings.imsakMinutesBeforeFajr == mins
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) SacredOasisPalette.TealAccent else Color.White.copy(alpha = 0.08f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onUpdateImsakMinutes(mins) }
                        ) {
                            Text(
                                text = if (mins == 0) "مع الفجر" else "$mins د",
                                color = if (selected) SacredOasisPalette.OnGold else Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.5.sp,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ImsakiyaFilter.entries.forEach { f ->
                    val selected = filter == f
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) GoldAccent else Color.White.copy(alpha = 0.08f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { filter = f }
                    ) {
                        Text(
                            text = f.labelAr,
                            color = if (selected) SacredOasisPalette.OnGold else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SacredOasisPalette.CardHighlight, RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("الهجري / الميلادي", color = GoldAccentLight, fontWeight = FontWeight.ExtraBold, fontSize = 10.5.sp, modifier = Modifier.weight(1.45f))
                Text("الإمساك", color = SacredOasisPalette.TealSoft, fontWeight = FontWeight.ExtraBold, fontSize = 10.5.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(0.95f))
                Text("الفجر", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 10.5.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(0.95f))
                Text("المغرب", color = GoldAccentLight, fontWeight = FontWeight.ExtraBold, fontSize = 10.5.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(0.95f))
                Text("✓", color = GoldAccentLight, fontWeight = FontWeight.ExtraBold, fontSize = 10.5.sp, textAlign = TextAlign.End, modifier = Modifier.width(22.dp))
            }

            if (visibleRows.isEmpty()) {
                Text(
                    text = "لم تُسجّل أياماً في هذا الفلتر بعد — اضغط على أي يوم في الإمساكية لتسجيله.",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                )
            } else {
                visibleRows.forEach { row ->
                    val isFasted = fastedDaysSet.contains(row.dayNumber)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isFasted) GoldAccent.copy(alpha = 0.16f)
                                else if (row.isOddLastTen) SacredOasisPalette.CardElevated
                                else Color.Transparent
                            )
                            .clickable { onToggleDayFasted(row.dayNumber) }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1.45f),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "${row.dayNumber} رمضان",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp,
                                    maxLines = 1
                                )
                                if (row.isOddLastTen) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "ليلة وترية",
                                        tint = GoldAccentLight,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${row.gregorianDateAr} • ${row.weekdayShortAr}",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = row.imsakTimeAr,
                            color = SacredOasisPalette.TealSoft,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(0.95f)
                        )
                        Text(
                            text = row.fajrTimeAr,
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 10.5.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(0.95f)
                        )
                        Text(
                            text = row.maghribTimeAr,
                            color = GoldAccentLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(0.95f)
                        )
                        Box(modifier = Modifier.width(22.dp), contentAlignment = Alignment.CenterEnd) {
                            Icon(
                                imageVector = if (isFasted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = "تسجيل صيام اليوم",
                                tint = if (isFasted) GoldAccent else Color.White.copy(alpha = 0.45f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (filter == ImsakiyaFilter.ALL && imsakiyaRows.size > 6) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.32f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { isExpandedAll = !isExpandedAll }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isExpandedAll) "طي الإمساكية المختصرة" else "عرض كامل إمساكية ٣٠ يوماً",
                            color = GoldAccentLight,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = if (isExpandedAll) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = GoldAccentLight,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenExportStudio,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldAccent,
                        contentColor = SacredOasisPalette.OnGold
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1.15f)
                        .minimumInteractiveComponentSize()
                        .testTag("share_imsakiya_image_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("معاينة وتصدير كصورة", fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp, maxLines = 1)
                }

                Button(
                    onClick = { onSaveImsakiya(imsakiyaRows) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SacredOasisPalette.SecondaryButton,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(0.72f)
                        .minimumInteractiveComponentSize()
                        .testTag("save_imsakiya_image_button")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("حفظ", fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
internal fun UpcomingSacredMilestonesCard(
    hijriOffsetDays: Int,
    isArabic: Boolean
) {
    val sortedMilestones = remember(hijriOffsetDays) {
        SacredSeasonsDatabase.SACRED_MILESTONES.map { m ->
            m to SacredSeasonsDatabase.computeDaysUntilHijriTarget(m.hijriMonth, m.hijriDay, hijriOffsetDays)
        }.sortedBy { it.second }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = null,
                tint = GoldAccentLight,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = if (isArabic) "العد التنازلي للمناسبات والأيام الحرم القادمة" else "Upcoming Sacred Milestones",
                color = GoldAccentLight,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            sortedMilestones.forEach { (m, daysLeft) ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (daysLeft == 0) SacredOasisPalette.CardHighlight else SacredOasisPalette.CardSurface,
                    border = BorderStroke(
                        1.dp,
                        if (daysLeft <= 10) GoldAccent.copy(alpha = 0.7f) else GoldAccent.copy(alpha = 0.28f)
                    ),
                    modifier = Modifier.width(205.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = m.badgeAr,
                                color = GoldAccentLight,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = GoldAccent.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = if (daysLeft == 0) "اليوم" else "بعد $daysLeft ي",
                                    color = GoldAccentLight,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = m.titleAr,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = m.noteAr,
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 11.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SacredMonthsSequenceHeaderCard(
    currentHijriMonth: Int,
    selectedMonth: Int,
    onSelectMonth: (Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SacredOasisPalette.CardSurface),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GoldAccent.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "الأشهر الحرم الأربعة",
                        color = GoldAccentLight,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = if (currentHijriMonth in listOf(1, 7, 11, 12)) "نحن الآن في شهر حرام" else "ثلاثة سرد وواحد فرد",
                    color = GoldAccentLight,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "﴿مِنْهَا أَرْبَعَةٌ حُرُمٌ ۚ ذَٰلِكَ الدِّينُ الْقَيِّمُ ۚ فَلَا تَظْلِمُوا فِيهِنَّ أَنفُسَكُمْ﴾",
                color = Color.White,
                fontFamily = AmiriFontFamily,
                fontSize = 16.5.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 25.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SacredSeasonsDatabase.SACRED_MONTHS.forEach { m ->
                    val isSelected = selectedMonth == m.hijriMonthNumber
                    val isNow = currentHijriMonth == m.hijriMonthNumber
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) GoldAccent else Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(
                            1.dp,
                            if (isNow) SacredOasisPalette.TealAccent else if (isSelected) Color.White else GoldAccent.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectMonth(m.hijriMonthNumber) }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = m.nameAr,
                                color = if (isSelected) SacredOasisPalette.OnGold else Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                            Text(
                                text = if (isNow) "الحالي" else "${m.hijriMonthNumber} هـ",
                                color = if (isSelected) SacredOasisPalette.OnGold else GoldAccentLight,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun DhulHijjahTenDaysHubCard(
    takbeerCount: Int,
    onIncrementTakbeer: () -> Unit,
    onResetTakbeer: () -> Unit,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    onPlaySound: (SoundType) -> Unit
) {
    val takbeerPlaying = isAudioPlaying && currentlyPlayingSound == SoundType.EID_TAKBEERAT
    val talbiyahPlaying = isAudioPlaying && currentlyPlayingSound == SoundType.HAJJ_TALBIYAH

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SacredOasisPalette.CardElevated),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "واحة عشر ذي الحجة ويوم عرفة وتكبيرات العيد",
                color = GoldAccentLight,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
            )

            Text(
                text = "«اللهُ أَكْبَرُ، اللهُ أَكْبَرُ، اللهُ أَكْبَرُ، لَا إِلَهَ إِلَّا اللهُ، اللهُ أَكْبَرُ، اللهُ أَكْبَرُ، وَلِلَّهِ الْحَمْدُ»",
                color = Color.White,
                fontFamily = AmiriFontFamily,
                fontSize = 16.5.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 25.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = GoldAccent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onIncrementTakbeer() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "عدّاد التكبير والتهليل في العشر",
                            color = GoldAccentLight,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "اضغط هنا للتكبير وإحياء شعيرة الجهر بالذكر",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GoldAccent
                        ) {
                            Text(
                                text = "$takbeerCount",
                                color = SacredOasisPalette.OnGold,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                        if (takbeerCount > 0) {
                            IconButton(
                                onClick = onResetTakbeer,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "تصفير",
                                    tint = Color.White.copy(alpha = 0.75f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onPlaySound(SoundType.EID_TAKBEERAT) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (takbeerPlaying) Color(0xFFB91C1C) else GoldAccent,
                        contentColor = if (takbeerPlaying) Color.White else SacredOasisPalette.OnGold
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (takbeerPlaying) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (takbeerPlaying) "إيقاف التكبيرات" else "تكبيرات العشر",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = { onPlaySound(SoundType.HAJJ_TALBIYAH) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (talbiyahPlaying) Color(0xFFB91C1C) else SacredOasisPalette.SecondaryButton,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (talbiyahPlaying) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (talbiyahPlaying) "إيقاف النداء" else "آية نداء الحج",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
internal fun SacredMonthDetailCard(
    info: SacredMonthInfo,
    isCurrentHijriMonth: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    onPlaySound: (SoundType) -> Unit,
    onShareMonthVirtue: () -> Unit
) {
    val isFeaturedPlaying = isAudioPlaying && currentlyPlayingSound == info.featuredSound

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentHijriMonth) SacredOasisPalette.CardHighlight else SacredOasisPalette.CardSurface
        ),
        border = BorderStroke(
            width = if (isCurrentHijriMonth) 1.3.dp else 1.dp,
            color = if (isCurrentHijriMonth) GoldAccent else GoldAccent.copy(alpha = 0.32f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isExpanded) { onToggleExpand() }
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
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "شهر ${info.nameAr}",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.5.sp
                        )
                        if (isCurrentHijriMonth) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SacredOasisPalette.TealAccent.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = "الحالي",
                                    color = SacredOasisPalette.TealSoft,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = info.titleBadgeAr,
                        color = GoldAccentLight,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isFeaturedPlaying) GoldAccent else Color.White.copy(alpha = 0.12f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { onPlaySound(info.featuredSound) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = if (isFeaturedPlaying) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = if (isFeaturedPlaying) SacredOasisPalette.OnGold else GoldAccentLight,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isFeaturedPlaying) "إيقاف" else "صوت",
                            color = if (isFeaturedPlaying) SacredOasisPalette.OnGold else GoldAccentLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

                    Text(
                        text = info.reasonNamedAr,
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Black.copy(alpha = 0.22f),
                        border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = info.quranicVerseAr,
                                color = GoldAccentLight,
                                fontFamily = AmiriFontFamily,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 24.sp
                            )
                            Text(
                                text = info.hadithVirtueAr,
                                color = Color.White,
                                fontSize = 12.5.sp,
                                lineHeight = 19.sp
                            )
                        }
                    }

                    Text(
                        text = "أهم الأعمال والطاعات المستحبة:",
                        color = GoldAccentLight,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    )

                    info.recommendedDeedsAr.forEach { deed ->
                        Text(
                            text = "• $deed",
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "صيام الشهر: ${info.keyFastingDaysAr}",
                            color = GoldAccentLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onShareMonthVirtue,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "مشاركة بطاقة الشهر",
                                tint = GoldAccentLight,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun SeasonalSoundsStudioCard(
    settings: AppSettings,
    isArabic: Boolean,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    onPlaySound: (SoundType) -> Unit,
    onAssignSuhoorSound: (SoundType) -> Unit,
    onPreviewSoundOnScreen: (SoundType) -> Unit
) {
    var filter by remember { mutableStateOf(SeasonalSoundFilter.ALL) }

    val studioItems = remember(filter) {
        val base = SacredSeasonsDatabase.SEASONAL_STUDIO_TRACKS
        when (filter) {
            SeasonalSoundFilter.ALL -> base
            SeasonalSoundFilter.SEASONAL -> base.filter { it.sound.category == SoundCategory.SEASONAL }
            SeasonalSoundFilter.TAWASHIH -> base.filter { it.sound.category == SoundCategory.TAWASHIH }
            SeasonalSoundFilter.SUHOOR_VOICES -> base.filter {
                it.sound == SoundType.SUHOOR_MESAHARATY || it.sound.category == SoundCategory.PRE_REMINDER
            }
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SacredOasisPalette.CardSurface),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "استوديو الأصوات الموسمية والسحور",
                        color = GoldAccentLight,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "استمع، عاين، وعيّن نغمة منبه السحور المفضلة",
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 11.5.sp
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = GoldAccent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Alarm, contentDescription = null, tint = GoldAccentLight, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "منبه السحور المختار: ${settings.suhoorAlarmSound.titleAr}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SeasonalSoundFilter.entries.forEach { f ->
                    val selected = filter == f
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) GoldAccent else Color.White.copy(alpha = 0.08f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { filter = f }
                    ) {
                        Text(
                            text = if (isArabic) f.labelAr else f.labelEn,
                            color = if (selected) SacredOasisPalette.OnGold else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            studioItems.forEach { track ->
                val isPlaying = isAudioPlaying && currentlyPlayingSound == track.sound
                val isSelectedSuhoor = settings.suhoorAlarmSound == track.sound

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isPlaying) SacredOasisPalette.CardHighlight else Color.White.copy(alpha = 0.06f),
                    border = BorderStroke(
                        if (isPlaying || isSelectedSuhoor) 1.3.dp else 0.8.dp,
                        if (isPlaying || isSelectedSuhoor) GoldAccent else GoldAccent.copy(alpha = 0.22f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = GoldAccent.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = track.badgeAr,
                                    color = GoldAccentLight,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }

                            if (isSelectedSuhoor) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SacredOasisPalette.TealAccent.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = "منبه السحور المعتمد",
                                        color = SacredOasisPalette.TealSoft,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (isArabic) track.sound.titleAr else track.sound.titleEn,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp
                        )

                        Text(
                            text = track.usageAr,
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 11.5.sp,
                            lineHeight = 17.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onPlaySound(track.sound) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isPlaying) Color(0xFFB91C1C) else GoldAccent,
                                    contentColor = if (isPlaying) Color.White else SacredOasisPalette.OnGold
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isPlaying) "إيقاف" else "استماع",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp
                                )
                            }

                            if (track.canAssignAsSuhoor) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelectedSuhoor) GoldAccent.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.1f),
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onAssignSuhoorSound(track.sound) }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                    ) {
                                        if (isSelectedSuhoor) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = GoldAccentLight,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                        }
                                        Text(
                                            text = if (isSelectedSuhoor) "مفعّل للسحور" else "تعيين للسحور",
                                            color = GoldAccentLight,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White.copy(alpha = 0.1f),
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onPreviewSoundOnScreen(track.sound) }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Visibility,
                                            contentDescription = null,
                                            tint = GoldAccentLight,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "معاينة الشاشة",
                                            color = GoldAccentLight,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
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
}

@Composable
internal fun SeasonalDecorationThemeStudioCard(
    settings: AppSettings,
    onUpdateMode: (SeasonalDecorationMode) -> Unit,
    onPreviewScreen: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SacredOasisPalette.CardSurface),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "زينة التطبيق وشاشة الأذان والإقامة",
                    color = GoldAccentLight,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp
                )
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldAccentLight, modifier = Modifier.size(18.dp))
            }

            SeasonalDecorationMode.entries.forEach { mode ->
                val selected = settings.seasonalDecorationMode == mode
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) GoldAccent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
                    border = BorderStroke(
                        if (selected) 1.2.dp else 0.8.dp,
                        if (selected) GoldAccent else Color.White.copy(alpha = 0.14f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onUpdateMode(mode) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mode.titleAr,
                                color = if (selected) GoldAccentLight else Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = mode.subtitleAr,
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 11.sp
                            )
                        }
                        Icon(
                            imageVector = if (selected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (selected) GoldAccent else Color.White.copy(alpha = 0.4f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Button(
                onClick = onPreviewScreen,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldAccent,
                    contentColor = SacredOasisPalette.OnGold
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "معاينة الزينة على شاشة الأذان والإقامة الآن",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp
                )
            }
        }
    }
}

@Composable
internal fun SeasonalAlarmsSettingsCard(
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SacredOasisPalette.CardSurface),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "إعدادات مدفع الإفطار والسحور والإمساك والمواسم",
                color = GoldAccentLight,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "تشغيل مدفع الإفطار قبل أذان المغرب",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                    Text(
                        text = "يعرض فيديو وصوت مدفع الإفطار التراثي عند حلول وقت المغرب في رمضان ثم يُرفع أذان المغرب تلقائياً بصوت الشيخ محمد رفعت",
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 11.5.sp
                    )
                }
                Switch(
                    checked = settings.isIftarCannonEnabled,
                    onCheckedChange = {
                        onUpdateSettings(settings.copy(isIftarCannonEnabled = it))
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = SacredOasisPalette.OnGold,
                        checkedTrackColor = GoldAccent
                    )
                )
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "منبه السحور ونداء المسحراتي",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                    Text(
                        text = "ينبهك للسحور قبل أذان الفجر بـ ${settings.suhoorMinutesBeforeFajr} دقيقة بالصوت الذي اخترته",
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 11.5.sp
                    )
                }
                Switch(
                    checked = settings.isSuhoorAlarmEnabled,
                    onCheckedChange = {
                        onUpdateSettings(settings.copy(isSuhoorAlarmEnabled = it))
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = SacredOasisPalette.OnGold,
                        checkedTrackColor = GoldAccent
                    )
                )
            }

            if (settings.isSuhoorAlarmEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(30, 45, 60, 75, 90).forEach { mins ->
                        val selected = settings.suhoorMinutesBeforeFajr == mins
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) GoldAccent else Color.White.copy(alpha = 0.08f),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onUpdateSettings(settings.copy(suhoorMinutesBeforeFajr = mins))
                                }
                        ) {
                            Text(
                                text = "$mins د",
                                color = if (selected) SacredOasisPalette.OnGold else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(
                    text = "وقت الإمساك بالنسبة لأذان الفجر",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )
                Text(
                    text = if (settings.imsakMinutesBeforeFajr == 0) {
                        "يُعرض في البطاقة الرئيسية وفي الإمساكية: مع بداية أذان الفجر مباشرة"
                    } else {
                        "يُعرض في البطاقة الرئيسية وفي جميع أيام الإمساكية (المحدد حالياً: ${settings.imsakMinutesBeforeFajr} دقيقة قبل الفجر)"
                    },
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 11.5.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(0, 5, 10, 15, 20).forEach { mins ->
                        val selected = settings.imsakMinutesBeforeFajr == mins
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) SacredOasisPalette.TealAccent else Color.White.copy(alpha = 0.08f),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onUpdateSettings(settings.copy(imsakMinutesBeforeFajr = mins))
                                }
                        ) {
                            Text(
                                text = if (mins == 0) "مع الفجر" else "$mins د",
                                color = if (selected) SacredOasisPalette.OnGold else Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "تنبيه ما قبل الإمساك بـ ٥ دقائق",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                    Text(
                        text = "تنبيه لطيف قبل الإمساك بـ ٥ دقائق لشرب الماء وتجديد نية الصيام في رمضان وأيام الصيام",
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 11.5.sp
                    )
                }
                Switch(
                    checked = settings.isPreImsakReminderEnabled,
                    onCheckedChange = {
                        onUpdateSettings(settings.copy(isPreImsakReminderEnabled = it))
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = SacredOasisPalette.OnGold,
                        checkedTrackColor = GoldAccent
                    ),
                    modifier = Modifier.testTag("pre_imsak_reminder_switch")
                )
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "تنبيهات صيام الأشهر الحرم والنوافل",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                    Text(
                        text = "تذكير مسائي في ليلة صيام عاشوراء وتاسوعاء ويوم عرفة والأيام البيض والإثنين والخميس",
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 11.5.sp
                    )
                }
                Switch(
                    checked = settings.isSacredMonthsFastingReminderEnabled,
                    onCheckedChange = {
                        onUpdateSettings(
                            settings.copy(
                                isSacredMonthsFastingReminderEnabled = it,
                                isFastingDaysReminderEnabled = it,
                                isFastingEveReminderEnabled = it
                            )
                        )
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = SacredOasisPalette.OnGold,
                        checkedTrackColor = GoldAccent
                    )
                )
            }
        }
    }
}

@Composable
internal fun RamadanAndQadaTrackerCard(
    fastedRamadanDaysCount: Int,
    missedQadaDays: Int,
    completedQadaDays: Int,
    completedSunnahCount: Int,
    onUpdateMissedQada: (Int) -> Unit,
    onRecordCompletedQadaDay: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SacredOasisPalette.CardSurface),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "سجل الصيام في رمضان والقضاء والنوافل",
                color = GoldAccentLight,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("صيام رمضان", color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp)
                    Text("$fastedRamadanDaysCount / 30", color = GoldAccentLight, fontWeight = FontWeight.Black, fontSize = 17.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("القضاء المتبقي", color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp)
                    Text("$missedQadaDays يوم", color = Color.White, fontWeight = FontWeight.Black, fontSize = 17.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("تم قضاؤها", color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp)
                    Text("$completedQadaDays يوم", color = SacredOasisPalette.TealSoft, fontWeight = FontWeight.Black, fontSize = 17.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("صيام السنن", color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp)
                    Text("$completedSunnahCount مواسم", color = GoldAccentLight, fontWeight = FontWeight.Black, fontSize = 17.sp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "تعديل أيام القضاء المتبقية عليك:",
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { onUpdateMissedQada(missedQadaDays - 1) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                    ) {
                        Icon(imageVector = Icons.Default.Remove, contentDescription = "إنقاص", tint = Color.White)
                    }
                    Text(
                        text = "$missedQadaDays",
                        color = GoldAccentLight,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                    IconButton(
                        onClick = { onUpdateMissedQada(missedQadaDays + 1) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "زيادة", tint = Color.White)
                    }
                }
            }

            if (missedQadaDays > 0) {
                Button(
                    onClick = onRecordCompletedQadaDay,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldAccent,
                        contentColor = SacredOasisPalette.OnGold
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "أتممت صيام يوم قضاء اليوم (خصم يوم من المتبقي)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    )
                }
            }
        }
    }
}
