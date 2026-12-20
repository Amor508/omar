package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RamadanHarvestSummary
import com.example.data.SacredSeasonsExtendedData
import com.example.data.UpcomingWhiteDaysBundle
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import java.time.LocalTime

// =========================================================================
// 1. RAMADAN HARVEST SHAREABLE ACHIEVEMENT CARD (بطاقة حصاد رمضان)
// =========================================================================
@Composable
fun RamadanHarvestShareCard(
    harvest: RamadanHarvestSummary,
    onShareHarvestImage: (title: String, body: String, footer: String) -> Unit,
    onSaveHarvestImage: (title: String, body: String, footer: String) -> Unit
) {
    val shareTitle = "حصاد رمضان المبارك • ${harvest.hijriYear} هـ"
    val shareFooter = "${harvest.badgeTitleAr} • تطبيق مؤذن عمر"

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ramadan_harvest_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0E3356), Color(0xFF09203A), Color(0xFF061529))
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = GoldAccentLight,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "حصاد رمضان وشهادة الإنجاز (${harvest.hijriYear} هـ)",
                            color = GoldAccentLight,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = harvest.badgeTitleAr,
                            color = SacredOasisPalette.TealSoft,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GoldAccent
                ) {
                    Text(
                        text = "${harvest.overallScorePercent}%",
                        color = SacredOasisPalette.OnGold,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (harvest.overallScorePercent / 100f).coerceIn(0f, 1f) },
                color = GoldAccent,
                trackColor = Color.White.copy(alpha = 0.14f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
            )

            // 2 rows x 3 KPI tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HarvestStatTile("الصيام", "${harvest.fastedDays}/30", GoldAccentLight, Modifier.weight(1f))
                HarvestStatTile("التراويح", "${harvest.taraweehNights} ليلة", SacredOasisPalette.TealSoft, Modifier.weight(1f))
                HarvestStatTile("التهجد", "${harvest.tahajjudNights}/10", Color(0xFFC4B5FD), Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HarvestStatTile("الختمة", "${harvest.khatmahPercent}%", GoldAccent, Modifier.weight(1f))
                HarvestStatTile("الصدقة", "${harvest.sadaqahDays} يوم", SacredOasisPalette.TealSoft, Modifier.weight(1f))
                HarvestStatTile("دعاء القدر", "${harvest.qadrCounterCount}", Color.White, Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onShareHarvestImage(shareTitle, harvest.shareCardBodyAr, shareFooter) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldAccent,
                        contentColor = SacredOasisPalette.OnGold
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("share_ramadan_harvest_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("مشاركة حصادك كصورة", fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp, maxLines = 1)
                }

                Button(
                    onClick = { onSaveHarvestImage(shareTitle, harvest.shareCardBodyAr, shareFooter) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SacredOasisPalette.SecondaryButton,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(0.8f)
                        .minimumInteractiveComponentSize()
                        .testTag("save_ramadan_harvest_button")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("حفظ بالمعرض", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun HarvestStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, color = accent, fontWeight = FontWeight.Black, fontSize = 14.sp)
            Text(text = label, color = Color.White.copy(alpha = 0.78f), fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// =========================================================================
// 2. LAYLAT AL-QADR NIGHT REVIVAL TIMELINE & DUA COUNTER (خطة إحياء الليلة الوترية)
// =========================================================================
@Composable
fun LaylatAlQadrNightPlanCard(
    completedPhasesSet: Set<String>,
    qadrDuaCount: Int,
    onTogglePhase: (String) -> Unit,
    onIncrementQadrDua: () -> Unit,
    onResetQadrDua: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val phases = SacredSeasonsExtendedData.LAYLAT_AL_QADR_TIMELINE
    val completedCount = phases.count { completedPhasesSet.contains(it.id) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SacredOasisPalette.CardSurface),
        border = BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.42f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("laylat_qadr_night_plan_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.NightsStay,
                        contentDescription = null,
                        tint = Color(0xFFC4B5FD),
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "خطة إحياء الليلة الوترية والاعتكاف",
                            color = GoldAccentLight,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "جدول من العشاء حتى الفجر • أنجزت $completedCount/${phases.size}",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 11.sp
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "توسيع",
                    tint = GoldAccentLight,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Dedicated Laylat al-Qadr Dua & Sahar Istighfar Tap Counter (Always Accessible)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1A2552).copy(alpha = 0.85f),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.42f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onIncrementQadrDua() }
                    .testTag("qadr_dua_counter_tile")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "عدّاد دعاء ليلة القدر والاستغفار بالأسحار",
                            color = GoldAccentLight,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp
                        )
                        Text(
                            text = "«اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي» — اضغط للتسبيح",
                            color = Color.White.copy(alpha = 0.86f),
                            fontFamily = AmiriFontFamily,
                            fontSize = 13.5.sp
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GoldAccent
                        ) {
                            Text(
                                text = "$qadrDuaCount",
                                color = SacredOasisPalette.OnGold,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                            )
                        }
                        if (qadrDuaCount > 0) {
                            IconButton(
                                onClick = onResetQadrDua,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "تصفير",
                                    tint = Color.White.copy(alpha = 0.72f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
                    phases.forEach { phase ->
                        val done = completedPhasesSet.contains(phase.id)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (done) GoldAccent.copy(alpha = 0.14f) else SacredOasisPalette.CardElevated,
                            border = BorderStroke(
                                1.dp,
                                if (done) GoldAccent.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.12f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onTogglePhase(phase.id) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(11.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (done) GoldAccent else Color.White.copy(alpha = 0.48f),
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(20.dp)
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = phase.titleAr,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.5.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = SacredOasisPalette.TealAccent.copy(alpha = 0.18f)
                                        ) {
                                            Text(
                                                text = phase.timeWindowAr,
                                                color = SacredOasisPalette.TealSoft,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = phase.guidanceAr,
                                        color = Color.White.copy(alpha = 0.78f),
                                        fontSize = 11.5.sp,
                                        lineHeight = 17.sp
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

// =========================================================================
// 3. SIX OF SHAWWAL & UPCOMING WHITE DAYS TRACKER (ست من شوال والأيام البيض)
// =========================================================================
@Composable
fun ShawwalAndWhiteDaysTrackerCard(
    ramadanFastedCount: Int,
    shawwalDaysSet: Set<Int>,
    whiteDaysBundle: UpcomingWhiteDaysBundle,
    fastedWhiteDaysSet: Set<Int>,
    onToggleShawwalDay: (Int) -> Unit,
    onToggleWhiteDay: (Int) -> Unit
) {
    val completedLifetimeReward = ramadanFastedCount >= 29 && shawwalDaysSet.size >= 6

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SacredOasisPalette.CardSurface),
        border = BorderStroke(1.dp, SacredOasisPalette.TealAccent.copy(alpha = 0.42f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shawwal_white_days_tracker_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Section A: Six of Shawwal (6 circles)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "متابع صيام ست من شوال",
                        color = GoldAccentLight,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "«من صام رمضان ثم أتبعه ستاً من شوال كان كصيام الدهر»",
                        color = Color.White.copy(alpha = 0.76f),
                        fontSize = 11.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (shawwalDaysSet.size >= 6) GoldAccent else SacredOasisPalette.TealAccent.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "${shawwalDaysSet.size} / ٦",
                        color = if (shawwalDaysSet.size >= 6) SacredOasisPalette.OnGold else SacredOasisPalette.TealSoft,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                (1..6).forEach { day ->
                    val done = shawwalDaysSet.contains(day)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (done) GoldAccent else SacredOasisPalette.CardElevated)
                            .border(
                                width = 1.4.dp,
                                color = if (done) Color.White else GoldAccent.copy(alpha = 0.35f),
                                shape = CircleShape
                            )
                            .clickable { onToggleShawwalDay(day) }
                            .testTag("shawwal_day_circle_$day")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$day",
                                color = if (done) SacredOasisPalette.OnGold else Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                            Text(
                                text = if (done) "✓" else "شوال",
                                color = if (done) SacredOasisPalette.OnGold else GoldAccentLight.copy(alpha = 0.8f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (completedLifetimeReward || shawwalDaysSet.size >= 6) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GoldAccent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (completedLifetimeReward) {
                            "🌟 هنيئاً لك! أتممت صيام رمضان وست من شوال — كصيام الدهر بفضل الله"
                        } else {
                            "🌟 ما شاء الله! أتممت صيام الست من شوال بالكامل — تقبّل الله منك"
                        },
                        color = GoldAccentLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.10f))

            // Section B: Monthly Upcoming White Days (13, 14, 15) with exact Gregorian dates
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الأيام البيض القادمة (${whiteDaysBundle.hijriMonthNameAr} ${whiteDaysBundle.hijriYear} هـ)",
                    color = SacredOasisPalette.TealSoft,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
                Text(
                    text = "${fastedWhiteDaysSet.size}/٣",
                    color = GoldAccentLight,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                whiteDaysBundle.days.forEach { wd ->
                    val done = fastedWhiteDaysSet.contains(wd.hijriDay)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (done) SacredOasisPalette.TealAccent.copy(alpha = 0.22f) else SacredOasisPalette.CardElevated,
                        border = BorderStroke(
                            1.dp,
                            if (done) SacredOasisPalette.TealAccent else Color.White.copy(alpha = 0.14f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onToggleWhiteDay(wd.hijriDay) }
                            .testTag("white_day_tile_${wd.hijriDay}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (done) SacredOasisPalette.TealAccent else Color.White.copy(alpha = 0.5f),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${wd.hijriDay} ${whiteDaysBundle.hijriMonthNameAr}",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = wd.gregorianLabelAr,
                                color = GoldAccentLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            )
                            Text(
                                text = wd.weekdayNameAr,
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// 4. DHUL-HIJJAH 10-DAY PROGRAM, ARAFAH GOLDEN HOURS & UDHIYAH RULES
// =========================================================================
@Composable
fun DhulHijjahTenDayProgramCard(
    completedDaysSet: Set<Int>,
    asrTime: LocalTime,
    maghribTime: LocalTime,
    currentTime: LocalTime,
    onToggleDay: (Int) -> Unit,
    onCopyText: (String) -> Unit,
    onShareTextCard: (title: String, body: String, source: String) -> Unit
) {
    var showDaysPlan by remember { mutableStateOf(true) }
    var showUdhiyahRules by remember { mutableStateOf(false) }

    val goldenWindow = remember(asrTime, maghribTime, currentTime) {
        SacredSeasonsExtendedData.computeArafahGoldenWindow(asrTime, maghribTime, currentTime)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SacredOasisPalette.CardSurface),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.42f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dhul_hijjah_program_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "برنامج العشر الأوائل من ذي الحجة ويوم عرفة",
                        color = GoldAccentLight,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "أنجزت ${completedDaysSet.size} من ١٠ أيام مباركة",
                        color = SacredOasisPalette.TealSoft,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GoldAccent.copy(alpha = 0.18f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { showDaysPlan = !showDaysPlan }
                ) {
                    Text(
                        text = if (showDaysPlan) "طي الجدول" else "عرض الأيام",
                        color = GoldAccentLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Arafah Golden Hours Window (Asr -> Maghrib)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (goldenWindow.isInsideWindow) GoldAccent.copy(alpha = 0.18f) else SacredOasisPalette.CardElevated,
                border = BorderStroke(
                    1.dp,
                    if (goldenWindow.isInsideWindow) GoldAccent else SacredOasisPalette.TealAccent.copy(alpha = 0.35f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (goldenWindow.isInsideWindow) Icons.Default.WbSunny else Icons.Default.Schedule,
                            contentDescription = null,
                            tint = GoldAccentLight,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "ساعات الإجابة الذهبية يوم عرفة (العصر ← المغرب)",
                            color = GoldAccentLight,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp
                        )
                    }
                    Text(
                        text = goldenWindow.statusLabelAr,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    LinearProgressIndicator(
                        progress = { goldenWindow.progressFraction },
                        color = GoldAccent,
                        trackColor = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    SacredSeasonsExtendedData.ARAFAH_GOLDEN_DUAS.forEach { (duaTitle, duaText) ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.05f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(9.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = duaTitle,
                                        color = SacredOasisPalette.TealSoft,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        IconButton(
                                            onClick = { onCopyText(duaText) },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = "نسخ", tint = Color.White.copy(alpha = 0.78f), modifier = Modifier.size(15.dp))
                                        }
                                        IconButton(
                                            onClick = { onShareTextCard(duaTitle, duaText, "يوم عرفة وعشر ذي الحجة • مؤذن عمر") },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(Icons.Default.Share, contentDescription = "مشاركة", tint = GoldAccentLight, modifier = Modifier.size(15.dp))
                                        }
                                    }
                                }
                                Text(
                                    text = duaText,
                                    color = Color.White,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 14.5.sp,
                                    lineHeight = 22.sp
                                )
                            }
                        }
                    }
                }
            }

            // 10-Day Interactive Checklist
            AnimatedVisibility(visible = showDaysPlan) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SacredSeasonsExtendedData.DHUL_HIJJAH_TEN_DAYS.forEach { plan ->
                        val done = completedDaysSet.contains(plan.dayNumber)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                done -> GoldAccent.copy(alpha = 0.16f)
                                plan.isArafah -> Color(0xFF1A3A5C)
                                else -> SacredOasisPalette.CardElevated
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    done -> GoldAccent.copy(alpha = 0.6f)
                                    plan.isArafah -> GoldAccent.copy(alpha = 0.45f)
                                    else -> Color.White.copy(alpha = 0.10f)
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onToggleDay(plan.dayNumber) }
                                .testTag("dhul_hijjah_day_${plan.dayNumber}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 11.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                Icon(
                                    imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (done) GoldAccent else Color.White.copy(alpha = 0.5f),
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = plan.titleAr,
                                            color = if (plan.isArafah || plan.isEid) GoldAccentLight else Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.5.sp
                                        )
                                        if (plan.isArafah) {
                                            Icon(Icons.Default.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(13.dp))
                                        }
                                    }
                                    Text(
                                        text = plan.primaryDeedAr,
                                        color = Color.White.copy(alpha = 0.80f),
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.5.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Collapsible Udhiyah Quick Rules
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SacredOasisPalette.CardElevated,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showUdhiyahRules = !showUdhiyahRules }
            ) {
                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ملخص ميسّر لأحكام الأضحية وعشر ذي الحجة",
                            color = SacredOasisPalette.TealSoft,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp
                        )
                        Icon(
                            imageVector = if (showUdhiyahRules) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = GoldAccentLight,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    AnimatedVisibility(visible = showUdhiyahRules) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            SacredSeasonsExtendedData.UDHIYAH_QUICK_RULES.forEach { (ruleTitle, ruleBody) ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(text = "• $ruleTitle", color = GoldAccentLight, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                                    Text(text = ruleBody, color = Color.White.copy(alpha = 0.85f), fontSize = 11.5.sp, lineHeight = 17.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
