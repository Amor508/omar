package com.example.ui.components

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SacredSeasonsExtendedData
import com.example.data.SeasonalGreetingTemplate
import com.example.model.AppSettings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Shared Midnight Sapphire, Luminous Teal, Dusk Violet & Champagne Gold palette
 * for the Ramadan & Sacred Months Oasis (واحة رمضان والأشهر الحرم).
 */
object SacredOasisPalette {
    val BgTop = Color(0xFF051324)
    val BgMid = Color(0xFF0A1F38)
    val BgBottom = Color(0xFF040E1C)
    val HeaderTop = Color(0xFF0B2542)
    val HeaderBottom = Color(0xFF06162A)
    val CardSurface = Color(0xFF0B223C)
    val CardElevated = Color(0xFF102E4F)
    val CardHighlight = Color(0xFF133B5E)
    val DuskVioletCard = Color(0xFF1A1E44)
    val TealAccent = Color(0xFF2DD4BF)
    val TealSoft = Color(0xFF5EEAD4)
    val SecondaryButton = Color(0xFF154566)
    val OnGold = Color(0xFF051324)
}

/**
 * Interactive Taraweeh, Tahajjud & Last-10 Odd Nights Guide Card.
 */
@Composable
fun TaraweehAndLastTenCard(
    currentRamadanDay: Int,
    taraweehNightsSet: Set<Int>,
    tahajjudNightsSet: Set<Int>,
    completedQadrDeedsSet: Set<String>,
    onToggleTaraweehNight: (Int) -> Unit,
    onToggleTahajjudNight: (Int) -> Unit,
    onToggleQadrDeed: (String) -> Unit,
    onCopyText: (String) -> Unit,
    onShareCard: (String, String, String) -> Unit
) {
    var selectedNight by remember(currentRamadanDay) { mutableIntStateOf(currentRamadanDay.coerceIn(1, 30)) }
    var showQadrGuide by remember { mutableStateOf(currentRamadanDay >= 20) }

    val isTaraweehDone = taraweehNightsSet.contains(selectedNight)
    val isTahajjudDone = tahajjudNightsSet.contains(selectedNight)
    val isOddLastTen = selectedNight >= 21 && selectedNight % 2 == 1

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("taraweeh_last_ten_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(SacredOasisPalette.DuskVioletCard, SacredOasisPalette.CardSurface)
                    )
                )
                .padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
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
                        imageVector = Icons.Default.NightsStay,
                        contentDescription = null,
                        tint = GoldAccentLight,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = "التراويح والتهجد والليالي الوترية",
                        color = GoldAccentLight,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SacredOasisPalette.TealAccent.copy(alpha = 0.16f),
                    border = BorderStroke(0.8.dp, SacredOasisPalette.TealAccent.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "تراويح ${taraweehNightsSet.size}/30",
                        color = SacredOasisPalette.TealSoft,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            // Quick night selector focusing on Last 10 + current night
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val quickNights = (listOf(currentRamadanDay.coerceIn(1, 30)) + (21..30).toList() + (1..20).toList()).distinct()
                quickNights.forEach { night ->
                    val selected = selectedNight == night
                    val odd = night >= 21 && night % 2 == 1
                    val doneBoth = taraweehNightsSet.contains(night) && tahajjudNightsSet.contains(night)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            selected -> GoldAccent
                            doneBoth -> SacredOasisPalette.TealAccent.copy(alpha = 0.24f)
                            odd -> GoldAccent.copy(alpha = 0.20f)
                            else -> Color.White.copy(alpha = 0.08f)
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                selected -> Color.White
                                odd -> GoldAccent.copy(alpha = 0.7f)
                                else -> Color.Transparent
                            }
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedNight = night }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            if (odd) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "ليلة وترية",
                                    tint = if (selected) SacredOasisPalette.OnGold else GoldAccentLight,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = "ليلة $night",
                                color = if (selected) SacredOasisPalette.OnGold else Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
            }

            if (isOddLastTen) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GoldAccent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "✨ ليلة $selectedNight رمضان من الليالي الوترية التي تُتحرى فيها ليلة القدر — خيرٌ من ألف شهر!",
                        color = GoldAccentLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isTaraweehDone) GoldAccent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
                    border = BorderStroke(
                        1.dp,
                        if (isTaraweehDone) GoldAccent else Color.White.copy(alpha = 0.16f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onToggleTaraweehNight(selectedNight) }
                        .testTag("toggle_taraweeh_night_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isTaraweehDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = "تسجيل صلاة التراويح",
                            tint = if (isTaraweehDone) GoldAccent else Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(19.dp)
                        )
                        Column {
                            Text(
                                text = "صلاة التراويح",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = if (isTaraweehDone) "مُنجزة • ليلة $selectedNight" else "سجّل ليلة $selectedNight",
                                color = if (isTaraweehDone) GoldAccentLight else Color.White.copy(alpha = 0.68f),
                                fontSize = 10.5.sp
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isTahajjudDone) SacredOasisPalette.TealAccent.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.06f),
                    border = BorderStroke(
                        1.dp,
                        if (isTahajjudDone) SacredOasisPalette.TealAccent else Color.White.copy(alpha = 0.16f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onToggleTahajjudNight(selectedNight) }
                        .testTag("toggle_tahajjud_night_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isTahajjudDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = "تسجيل التهجد والوتر",
                            tint = if (isTahajjudDone) SacredOasisPalette.TealSoft else Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(19.dp)
                        )
                        Column {
                            Text(
                                text = "التهجد والوتر",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = if (isTahajjudDone) "مُنجزة • ${tahajjudNightsSet.size} ليالٍ" else "سجّل قيامك",
                                color = if (isTahajjudDone) SacredOasisPalette.TealSoft else Color.White.copy(alpha = 0.68f),
                                fontSize = 10.5.sp
                            )
                        }
                    }
                }
            }

            // Expandable Laylat al-Qadr Checklist & Duas
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.07f),
                border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.30f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showQadrGuide = !showQadrGuide }
                    .testTag("toggle_qadr_guide_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "دليل إحياء ليلة القدر (${completedQadrDeedsSet.size}/${SacredSeasonsExtendedData.LAYLAT_AL_QADR_CHECKLIST.size})",
                        color = GoldAccentLight,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    )
                    Icon(
                        imageVector = if (showQadrGuide) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = GoldAccentLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            AnimatedVisibility(visible = showQadrGuide) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SacredSeasonsExtendedData.LAYLAT_AL_QADR_CHECKLIST.forEach { deed ->
                        val checked = completedQadrDeedsSet.contains(deed.id)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (checked) SacredOasisPalette.TealAccent.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.04f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onToggleQadrDeed(deed.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (checked) SacredOasisPalette.TealSoft else Color.White.copy(alpha = 0.45f),
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = deed.titleAr,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    )
                                    Text(
                                        text = deed.detailAr,
                                        color = Color.White.copy(alpha = 0.74f),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    SacredSeasonsExtendedData.LAYLAT_AL_QADR_DUAS.forEach { (title, dua) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.22f),
                            border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.26f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, color = GoldAccentLight, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                                    Text(
                                        text = dua,
                                        color = Color.White,
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        lineHeight = 22.sp
                                    )
                                }
                                IconButton(
                                    onClick = { onCopyText("$title\n$dua") },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "نسخ", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = { onShareCard(title, dua, "ليلة القدر والعشر الأواخر • مؤذن عمر") },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "مشاركة", tint = GoldAccentLight, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Interactive Zakat al-Fitr Calculator, Fidyah Calculator & 30-Day Ramadan Sadaqah Log.
 */
@Composable
fun ZakatFitrAndFidyahCard(
    settings: AppSettings,
    familyMembers: Int,
    saValuePerPerson: Int,
    fidyahDays: Int,
    fidyahPerDay: Int,
    sadaqahDaysSet: Set<Int>,
    currentRamadanDay: Int,
    onUpdateFamilyMembers: (Int) -> Unit,
    onUpdateSaValue: (Int) -> Unit,
    onUpdateFidyahDays: (Int) -> Unit,
    onUpdateFidyahPerDay: (Int) -> Unit,
    onToggleSadaqahDay: (Int) -> Unit,
    onToggleZakatReminder: (Boolean) -> Unit
) {
    var innerTab by remember { mutableIntStateOf(0) } // 0 = Zakat, 1 = Fidyah, 2 = Sadaqah
    val calc = remember(familyMembers, saValuePerPerson, fidyahDays, fidyahPerDay) {
        SacredSeasonsExtendedData.calculateZakatAndFidyah(
            familyMembers = familyMembers,
            saValuePerPerson = saValuePerPerson.toDouble(),
            fidyahDays = fidyahDays,
            fidyahPerDay = fidyahPerDay.toDouble()
        )
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SacredOasisPalette.CardSurface),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.36f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("zakat_fidyah_sadaqah_card")
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VolunteerActivism,
                    contentDescription = null,
                    tint = GoldAccentLight,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = "حاسبة زكاة الفطر والفدية وصدقة رمضان",
                    color = GoldAccentLight,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("زكاة الفطر", "الفدية", "صدقة اليوم (${sadaqahDaysSet.size}/30)").forEachIndexed { idx, label ->
                    val selected = innerTab == idx
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) GoldAccent else Color.White.copy(alpha = 0.08f),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { innerTab = idx }
                    ) {
                        Text(
                            text = label,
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

            when (innerTab) {
                0 -> {
                    StepperRow(
                        label = "عدد أفراد الأسرة (بمن تعول):",
                        valueText = "$familyMembers فرد",
                        onMinus = { onUpdateFamilyMembers((familyMembers - 1).coerceAtLeast(1)) },
                        onPlus = { onUpdateFamilyMembers((familyMembers + 1).coerceAtMost(30)) }
                    )

                    Text(
                        text = "قيمة الصاع للفرد (اختر أو عدّل حسب بلدك):",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.5.sp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(35, 50, 75, 100, 150).forEach { preset ->
                            val selected = saValuePerPerson == preset
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) GoldAccent else Color.White.copy(alpha = 0.08f),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onUpdateSaValue(preset) }
                            ) {
                                Text(
                                    text = "$preset",
                                    color = if (selected) SacredOasisPalette.OnGold else Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    StepperRow(
                        label = "تعديل دقيق لقيمة الفرد:",
                        valueText = "$saValuePerPerson",
                        onMinus = { onUpdateSaValue((saValuePerPerson - 5).coerceAtLeast(5)) },
                        onPlus = { onUpdateSaValue((saValuePerPerson + 5).coerceAtMost(2000)) }
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SacredOasisPalette.CardHighlight,
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("إجمالي زكاة الفطر الواجبة", color = GoldAccentLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = String.format(Locale.US, "%.0f", calc.zakatTotal),
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 26.sp
                            )
                            Text(
                                text = "أو نحو ${String.format(Locale.US, "%.1f", familyMembers * 2.75)} كجم من غالب قوت البلد • تُخرج قبل صلاة العيد",
                                color = SacredOasisPalette.TealSoft,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("تذكير إخراج زكاة الفطر قبل العيد", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            Text("تنبيه مسائي يومي ٢٨ و ٢٩ رمضان", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                        }
                        Switch(
                            checked = settings.isZakatFitrReminderEnabled,
                            onCheckedChange = onToggleZakatReminder,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = SacredOasisPalette.OnGold,
                                checkedTrackColor = GoldAccent
                            )
                        )
                    }
                }

                1 -> {
                    Text(
                        text = "للعاجز عن الصيام عجزاً دائماً (ككبير السن أو المريض مرضاً مزمناً): إطعام مسكين عن كل يوم.",
                        color = Color.White.copy(alpha = 0.82f),
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    StepperRow(
                        label = "عدد أيام الفدية:",
                        valueText = "$fidyahDays يوم",
                        onMinus = { onUpdateFidyahDays((fidyahDays - 1).coerceAtLeast(0)) },
                        onPlus = { onUpdateFidyahDays((fidyahDays + 1).coerceAtMost(30)) }
                    )
                    StepperRow(
                        label = "تكلفة إطعام مسكين لليوم:",
                        valueText = "$fidyahPerDay",
                        onMinus = { onUpdateFidyahPerDay((fidyahPerDay - 10).coerceAtLeast(10)) },
                        onPlus = { onUpdateFidyahPerDay((fidyahPerDay + 10).coerceAtMost(2000)) }
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SacredOasisPalette.CardHighlight,
                        border = BorderStroke(1.dp, SacredOasisPalette.TealAccent.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text("إجمالي الفدية ($fidyahDays أيام)", color = SacredOasisPalette.TealSoft, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = String.format(Locale.US, "%.0f", calc.fidyahTotal),
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 24.sp
                            )
                        }
                    }
                }

                else -> {
                    val today = currentRamadanDay.coerceIn(1, 30)
                    val todayDone = sadaqahDaysSet.contains(today)
                    Text(
                        text = "تصدق كل يوم في رمضان ولو بالقليل؛ لئلا تفوتك ليلة القدر وأنت متصدق!",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    LinearProgressIndicator(
                        progress = { (sadaqahDaysSet.size / 30f).coerceIn(0f, 1f) },
                        color = SacredOasisPalette.TealAccent,
                        trackColor = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Button(
                        onClick = { onToggleSadaqahDay(today) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (todayDone) SacredOasisPalette.TealAccent else GoldAccent,
                            contentColor = SacredOasisPalette.OnGold
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("toggle_today_sadaqah_button")
                    ) {
                        Icon(
                            imageVector = if (todayDone) Icons.Default.CheckCircle else Icons.Default.Favorite,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (todayDone) "تصدقت في يوم $today رمضان ✓ (إلغاء)" else "سجّل صدقة يوم $today رمضان",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        (1..30).forEach { d ->
                            val done = sadaqahDaysSet.contains(d)
                            Surface(
                                shape = CircleShape,
                                color = if (done) SacredOasisPalette.TealAccent else Color.White.copy(alpha = 0.08f),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .clickable { onToggleSadaqahDay(d) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$d",
                                        color = if (done) SacredOasisPalette.OnGold else Color.White,
                                        fontWeight = FontWeight.ExtraBold,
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

@Composable
private fun StepperRow(
    label: String,
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onMinus,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Icon(Icons.Default.Remove, contentDescription = "إنقاص", tint = Color.White)
            }
            Text(
                text = valueText,
                color = GoldAccentLight,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp
            )
            IconButton(
                onClick = onPlus,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Icon(Icons.Default.Add, contentDescription = "زيادة", tint = Color.White)
            }
        }
    }
}

/**
 * Weekly Qada Repayment Planner & Smart Eve-of-Fasting Evening Reminders Card.
 */
@Composable
fun QadaWeeklyPlanAndEveRemindersCard(
    settings: AppSettings,
    remainingQadaDays: Int,
    today: LocalDate,
    onUpdateSettings: (AppSettings) -> Unit
) {
    val selectedWeekdays = remember(settings.qadaPlanWeekdaysCsv) {
        SacredSeasonsExtendedData.parseWeekdaysCsv(settings.qadaPlanWeekdaysCsv)
    }
    val qadaPlan = remember(remainingQadaDays, selectedWeekdays, today, settings.hijriDateOffset) {
        SacredSeasonsExtendedData.calculateQadaSchedule(
            remainingDays = remainingQadaDays,
            selectedIsoWeekdays = selectedWeekdays,
            startDate = today,
            hijriOffsetDays = settings.hijriDateOffset
        )
    }
    val dateFmt = remember { DateTimeFormatter.ofPattern("d/M", Locale.US) }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SacredOasisPalette.CardSurface),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.36f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qada_plan_and_eve_reminders_card")
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = GoldAccentLight,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = "خطة سداد القضاء وتذكير ليلة الصيام",
                    color = GoldAccentLight,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp
                )
            }

            // 1. Weekly Qada Planner
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("تذكير خطة القضاء الأسبوعية", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        text = if (remainingQadaDays > 0) "ينبهك مساءً قبل الأيام المختارة حتى إتمام $remainingQadaDays أيام"
                        else "أضف أيام القضاء أعلاه لتفعيل الجدول التلقائي",
                        color = Color.White.copy(alpha = 0.74f),
                        fontSize = 11.sp
                    )
                }
                Switch(
                    checked = settings.isQadaPlanReminderEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(isQadaPlanReminderEnabled = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = SacredOasisPalette.OnGold,
                        checkedTrackColor = GoldAccent
                    )
                )
            }

            // Weekday selector strip (Sat..Fri or Mon..Sun)
            val orderedDays = listOf(6, 7, 1, 2, 3, 4, 5) // السبت .. الجمعة
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                orderedDays.forEach { isoDay ->
                    val chosen = selectedWeekdays.contains(isoDay)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (chosen) SacredOasisPalette.TealAccent else Color.White.copy(alpha = 0.08f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                val next = selectedWeekdays.toMutableSet()
                                if (next.contains(isoDay)) next.remove(isoDay) else next.add(isoDay)
                                onUpdateSettings(
                                    settings.copy(qadaPlanWeekdaysCsv = SacredSeasonsExtendedData.formatWeekdaysCsv(next))
                                )
                            }
                    ) {
                        Text(
                            text = SacredSeasonsExtendedData.weekdayShortAr(isoDay),
                            color = if (chosen) SacredOasisPalette.OnGold else Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            if (remainingQadaDays > 0 && qadaPlan.estimatedCompletionDate != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SacredOasisPalette.CardElevated,
                    border = BorderStroke(0.8.dp, SacredOasisPalette.TealAccent.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = SacredOasisPalette.TealSoft, modifier = Modifier.size(15.dp))
                            Text(
                                text = "إتمام القضاء خلال ${qadaPlan.weeksNeeded} أسابيع (بحلول ${qadaPlan.estimatedCompletionDate.format(dateFmt)})",
                                color = SacredOasisPalette.TealSoft,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        Text(
                            text = "الأيام القادمة: " + qadaPlan.nextFastingDates.joinToString(" • ") {
                                "${SacredSeasonsExtendedData.weekdayShortAr(it.dayOfWeek.value)} ${it.format(dateFmt)}"
                            },
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.sp
                        )
                    }
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

            // 2. Smart Eve-of-Fasting Evening Reminders
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("تذكير ليلة الصيام المسائي", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        text = "ينبهك في الليلة السابقة لتبييت النية وتجهيز السحور (الساعة ${
                            String.format(
                                Locale.US,
                                "%d:%02d م",
                                if (settings.fastingEveReminderHour > 12) settings.fastingEveReminderHour - 12 else settings.fastingEveReminderHour,
                                settings.fastingEveReminderMinute
                            )
                        })",
                        color = Color.White.copy(alpha = 0.74f),
                        fontSize = 11.sp
                    )
                }
                Switch(
                    checked = settings.isFastingEveReminderEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(isFastingEveReminderEnabled = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = SacredOasisPalette.OnGold,
                        checkedTrackColor = GoldAccent
                    )
                )
            }

            if (settings.isFastingEveReminderEnabled) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        Pair(20, 0) to "٨:٠٠ م",
                        Pair(20, 30) to "٨:٣٠ م",
                        Pair(21, 0) to "٩:٠٠ م",
                        Pair(21, 30) to "٩:٣٠ م",
                        Pair(22, 0) to "١٠:٠٠ م"
                    ).forEach { (hm, label) ->
                        val selected = settings.fastingEveReminderHour == hm.first && settings.fastingEveReminderMinute == hm.second
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) GoldAccent else Color.White.copy(alpha = 0.08f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    onUpdateSettings(
                                        settings.copy(
                                            fastingEveReminderHour = hm.first,
                                            fastingEveReminderMinute = hm.second
                                        )
                                    )
                                }
                        ) {
                            Text(
                                text = label,
                                color = if (selected) SacredOasisPalette.OnGold else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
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
                    EveFilterChip("الإثنين والخميس", settings.fastingEveMonThu) {
                        onUpdateSettings(settings.copy(fastingEveMonThu = !settings.fastingEveMonThu))
                    }
                    EveFilterChip("الأيام البيض ١٣-١٥", settings.fastingEveWhiteDays) {
                        onUpdateSettings(settings.copy(fastingEveWhiteDays = !settings.fastingEveWhiteDays))
                    }
                    EveFilterChip("عاشوراء وعرفة وشوال", settings.fastingEveSacredAndShawwal) {
                        onUpdateSettings(settings.copy(fastingEveSacredAndShawwal = !settings.fastingEveSacredAndShawwal))
                    }
                }
            }
        }
    }
}

@Composable
private fun EveFilterChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (active) SacredOasisPalette.TealAccent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
        border = BorderStroke(
            1.dp,
            if (active) SacredOasisPalette.TealAccent else Color.White.copy(alpha = 0.16f)
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable { onClick() }
    ) {
        Text(
            text = if (active) "✓ $label" else label,
            color = if (active) SacredOasisPalette.TealSoft else Color.White.copy(alpha = 0.78f),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
        )
    }
}

/**
 * Concise Authentic Fiqh Q&A Cards + Ready-to-Share Seasonal Greeting Cards Gallery.
 */
@Composable
fun SacredFiqhAndGreetingsSection(
    onCopyText: (String) -> Unit,
    onShareGreetingCard: (SeasonalGreetingTemplate) -> Unit,
    onSaveGreetingCard: (SeasonalGreetingTemplate) -> Unit
) {
    var expandedFiqhId by remember { mutableStateOf<String?>(SacredSeasonsExtendedData.FASTING_FIQH_QA_LIST.first().id) }
    var selectedGreetingIndex by remember { mutableIntStateOf(0) }
    val selectedGreeting = SacredSeasonsExtendedData.SEASONAL_GREETING_TEMPLATES.getOrElse(selectedGreetingIndex) {
        SacredSeasonsExtendedData.SEASONAL_GREETING_TEMPLATES.first()
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Seasonal Greeting Cards Gallery
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("seasonal_greetings_gallery_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(SacredOasisPalette.CardHighlight, SacredOasisPalette.CardSurface)
                        )
                    )
                    .padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldAccentLight, modifier = Modifier.size(18.dp))
                    Text(
                        text = "بطاقات التهنئة الموسمية الجاهزة للمشاركة",
                        color = GoldAccentLight,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SacredSeasonsExtendedData.SEASONAL_GREETING_TEMPLATES.forEachIndexed { idx, tpl ->
                        val selected = selectedGreetingIndex == idx
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) GoldAccent else Color.White.copy(alpha = 0.08f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedGreetingIndex = idx }
                        ) {
                            Text(
                                text = tpl.occasionBadgeAr,
                                color = if (selected) SacredOasisPalette.OnGold else Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Live Midnight Sapphire & Gold Preview Box
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF06162A),
                    border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            text = selectedGreeting.titleAr,
                            color = GoldAccentLight,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = selectedGreeting.bodyAr,
                            color = Color.White,
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            lineHeight = 25.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = selectedGreeting.footerAr,
                            color = SacredOasisPalette.TealSoft,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onShareGreetingCard(selectedGreeting) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = SacredOasisPalette.OnGold
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("share_seasonal_greeting_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("مشاركة كصورة", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }

                    Button(
                        onClick = { onSaveGreetingCard(selectedGreeting) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SacredOasisPalette.SecondaryButton,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("save_seasonal_greeting_button")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("حفظ بالمعرض", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                }
            }
        }

        // 2. Authentic Quick-Reference Fiqh Cards
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = SacredOasisPalette.CardSurface),
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.34f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("fasting_fiqh_reference_card")
        ) {
            Column(
                modifier = Modifier.padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, tint = GoldAccentLight, modifier = Modifier.size(18.dp))
                    Text(
                        text = "بطاقات الفقه الميسر للصيام والأشهر الحرم",
                        color = GoldAccentLight,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    )
                }

                SacredSeasonsExtendedData.FASTING_FIQH_QA_LIST.forEach { qa ->
                    val expanded = expandedFiqhId == qa.id
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (expanded) SacredOasisPalette.CardElevated else Color.White.copy(alpha = 0.05f),
                        border = BorderStroke(
                            0.9.dp,
                            if (expanded) GoldAccent.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.12f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { expandedFiqhId = if (expanded) null else qa.id }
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = qa.categoryAr,
                                        color = SacredOasisPalette.TealSoft,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = qa.questionAr,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp
                                    )
                                }
                                Icon(
                                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = GoldAccentLight,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            AnimatedVisibility(visible = expanded) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
                                    Text(
                                        text = qa.answerAr,
                                        color = Color.White.copy(alpha = 0.92f),
                                        fontSize = 12.5.sp,
                                        lineHeight = 20.sp
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "المصدر: ${qa.referenceAr}",
                                            color = GoldAccentLight.copy(alpha = 0.88f),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = { onCopyText("${qa.questionAr}\n\n${qa.answerAr}\n(${qa.referenceAr})") },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = "نسخ الفتوى", tint = GoldAccentLight, modifier = Modifier.size(16.dp))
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
