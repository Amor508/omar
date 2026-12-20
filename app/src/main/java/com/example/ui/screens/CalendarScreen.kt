package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.ui.components.HijriEventsCard
import com.example.ui.components.UnifiedScreenHeader
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

data class IslamicHolidayDetail(
    val titleAr: String,
    val titleEn: String,
    val hijriDateAr: String,
    val hijriDateEn: String,
    val approxGregorian: LocalDate,
    val virtueAr: String,
    val virtueEn: String,
    val emoji: String,
    val tagColor: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    settings: AppSettings = AppSettings(),
    onBack: () -> Unit
) {
    val isArabic = settings.language == AppLanguage.ARABIC
    val isDark = settings.isDarkTheme
    val emeraldAccent = if (isDark) GoldAccentLight else EmeraldPrimary
    val primaryHeadingColor = if (isDark) GoldAccentLight else Color(0xFF0E3A5C)
    var isHijriPrimary by remember { mutableStateOf(true) }
    var selectedOffsetDays by remember(settings.hijriDateOffset) { mutableIntStateOf(settings.hijriDateOffset) }

    val realToday = remember { LocalDate.now() }
    val selectedDate = realToday.plusDays((selectedOffsetDays - settings.hijriDateOffset).toLong())
    val (hijriYear, hijriMonth, hijriDay) = com.example.calculator.HijriCalendarHelper.getHijriTripleOneBased(
        date = selectedDate,
        offsetDays = settings.hijriDateOffset
    )
    val today = selectedDate

    val hijriMonthNamesAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    val hijriMonthNamesEn = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Awwal", "Jumada al-Thani", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    val dayNamesAr = listOf("الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت", "الأحد")
    val dayName = if (isArabic) {
        dayNamesAr[today.dayOfWeek.value - 1]
    } else {
        today.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }
    }

    val hijriFormatted = if (isArabic) {
        "$dayName، $hijriDay ${hijriMonthNamesAr[hijriMonth - 1]} $hijriYear هـ"
    } else {
        "$dayName, $hijriDay ${hijriMonthNamesEn[hijriMonth - 1]} $hijriYear AH"
    }

    val gregorianFormatted = if (isArabic) {
        val monthNames = listOf("يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر")
        "$dayName، ${today.dayOfMonth} ${monthNames[today.monthValue - 1]} ${today.year} م"
    } else {
        today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.US))
    }

    val isWhiteDay = hijriDay in 13..15
    val isSacredMonth = hijriMonth in listOf(1, 7, 11, 12)

    val detailedOccasions = remember(today) {
        val rawSpecs = listOf(
            Triple(9 to 1, "شهر رمضان المبارك 🌙" to "Holy Month of Ramadan 🌙", Triple("شهر الصيام والقرآن والرحمة ومضاعفة الأجور والعتق من النار.", "The blessed month of fasting, Quran, mercy, and forgiveness.", "🌙" to Color(0xFF0E3A5C))),
            Triple(10 to 1, "عيد الفطر المبارك 🎆" to "Eid al-Fitr 🎆", Triple("جائزة الصائمين ويوم فرح وشكر وإخراج زكاة الفطر وصلة الرحم.", "Celebration of completing Ramadan with gratitude and prayer.", "🎆" to Color(0xFF1B4965))),
            Triple(12 to 9, "يوم عرفة المبارك 🏔️" to "Day of Arafah 🏔️", Triple("أفضل أيام العام، وصيامه يكفر سنة ماضية وسنة مقبلة لغير الحاج.", "Best day of the year; fasting expiates sins of two years.", "🏔️" to Color(0xFF8C4A5C))),
            Triple(12 to 10, "عيد الأضحى المبارك 🕋" to "Eid al-Adha 🕋", Triple("يوم النحر وأعظم الأيام عند الله، ذبح الأضاحي وذكر الله في أيام التشريق.", "The festival of sacrifice, Takbeer, and remembrance.", "🕋" to Color(0xFF0D9488))),
            Triple(1 to 1, "رأس السنة الهجرية 📜" to "Islamic New Year 📜", Triple("بداية العام الهجري وتذكير بحدث الهجرة النبوية الشريفة وأول الأشهر الحرم.", "Commencement of the Islamic year and the Prophet's Hijrah.", "📜" to Color(0xFF334155))),
            Triple(1 to 10, "يوم عاشوراء المبارك 🌾" to "Day of Ashura 🌾", Triple("نجاة نبي الله موسى عليه السلام، وصيامه يكفر ذنوب سنة ماضية.", "Fasting Ashura expiates the sins of the preceding year.", "🌾" to Color(0xFF1E293B))),
            Triple(3 to 12, "المولد النبوي الشريف 🌸" to "Mawlid al-Nabawi 🌸", Triple("تذكير بسيرة رسول الله ﷺ وشمائله العطرة والإكثار من الصلاة والسلام عليه.", "Remembrance of the Prophet's ﷺ life, morals, and mercy.", "🌸" to Color(0xFF155E75))),
            Triple(7 to 27, "ذكرى الإسراء والمعراج ✨" to "Isra & Mi'raj ✨", Triple("المعجزة النبوية الكبرى التي فُرضت فيها الصلوات الخمس في السماوات العلى.", "The miraculous night journey where the 5 daily prayers were prescribed.", "✨" to Color(0xFF1E3A5F)))
        )

        val realNow = LocalDate.now()
        rawSpecs.map { (monthDay, titles, meta) ->
            val (m, d) = monthDay
            val (titleAr, titleEn) = titles
            val (virtueAr, virtueEn, emojiAndColor) = meta
            val (emoji, color) = emojiAndColor
            val (gregDate, hYear) = com.example.ui.components.computeNextHijriEventDate(m, d, realNow, settings.hijriDateOffset)
            IslamicHolidayDetail(
                titleAr = titleAr,
                titleEn = titleEn,
                hijriDateAr = "$d ${hijriMonthNamesAr[m - 1]} $hYear هـ",
                hijriDateEn = "$d ${hijriMonthNamesEn[m - 1]} $hYear AH",
                approxGregorian = gregDate,
                virtueAr = virtueAr,
                virtueEn = virtueEn,
                emoji = emoji,
                tagColor = color
            )
        }.sortedBy { ChronoUnit.DAYS.between(realNow, it.approxGregorian) }
    }

    // Build current Hijri month days grid (29 or 30 days)
    val monthDaysList = remember(hijriYear, hijriMonth, settings.hijriDateOffset) {
        val len = com.example.calculator.HijriCalendarHelper.getHijriMonthLength(hijriYear, hijriMonth)
        (1..len).map { d ->
            d to com.example.calculator.HijriCalendarHelper.toGregorianDate(hijriYear, hijriMonth, d, settings.hijriDateOffset)
        }
    }

    Scaffold(
        topBar = {
            UnifiedScreenHeader(
                title = if (isArabic) "التقويم الهجري والمناسبات" else "Hijri Calendar & Events",
                subtitle = if (isArabic) "${hijriMonthNamesAr[hijriMonth - 1]} $hijriYear هـ" else "${hijriMonthNamesEn[hijriMonth - 1]} $hijriYear AH",
                isArabic = isArabic,
                isDark = isDark,
                leadingIcon = Icons.Default.CalendarMonth,
                onBack = onBack,
                backTestTag = "calendar_back_button"
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. ISLAMIC DATE HERO CARD (With Hijri / Gregorian Toggle)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        // Header with Mode Switcher Chip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = EmeraldPrimary.copy(alpha = 0.12f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isHijriPrimary) "🌙 " else "📅 ",
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = if (isHijriPrimary) {
                                            if (isArabic) "التاريخ الهجري" else "Hijri View"
                                        } else {
                                            if (isArabic) "التاريخ الميلادي" else "Gregorian View"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = EmeraldPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }

                            // Interactive Toggle Button (تبديل العرض)
                            Surface(
                                onClick = { isHijriPrimary = !isHijriPrimary },
                                shape = RoundedCornerShape(12.dp),
                                color = GoldAccent.copy(alpha = if (isDark) 0.22f else 0.18f),
                                modifier = Modifier.clip(RoundedCornerShape(12.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.SwapHoriz,
                                        contentDescription = "Switch",
                                        tint = primaryHeadingColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isArabic) "تبديل (هجري / ميلادي)" else "Switch Date",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = primaryHeadingColor
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Primary Date Display (Large & Prominent)
                        Text(
                            text = if (isHijriPrimary) hijriFormatted else gregorianFormatted,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 23.sp,
                                textAlign = if (isArabic) TextAlign.Right else TextAlign.Left
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Secondary Date Display
                        Text(
                            text = if (isHijriPrimary) "الموافق: $gregorianFormatted" else "Corresponds to: $hijriFormatted",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 14.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Badges: White Days & Sacred Month
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isSacredMonth) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isDark) GoldAccent.copy(alpha = 0.18f) else Color(0xFFFAF5E6),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f))
                                ) {
                                    Text(
                                        text = if (isArabic) "من الأشهر الحرم 🕋" else "Sacred Month 🕋",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) GoldAccentLight else Color(0xFF8C6D15)
                                        ),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (isWhiteDay) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = EmeraldPrimary.copy(alpha = if (isDark) 0.24f else 0.12f)
                                ) {
                                    Text(
                                        text = if (isArabic) "من الأيام البيض المستحب صيامها 🌕" else "White Days Fasting 🌕",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = emeraldAccent
                                        ),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            } else {
                                val nextWhiteText = if (hijriDay < 13) {
                                    if (isArabic) "الأيام البيض بعد ${13 - hijriDay} أيام (13-15 ${hijriMonthNamesAr[hijriMonth - 1]}) 🌕"
                                    else "White Days in ${13 - hijriDay} days (13-15) 🌕"
                                } else {
                                    if (isArabic) "الأيام البيض: 13 و14 و15 من كل شهر هجري 🌕"
                                    else "White Days: 13, 14 & 15 of every Hijri month 🌕"
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isDark) EmeraldPrimary.copy(alpha = 0.20f) else Color(0xFFE8F4FA)
                                ) {
                                    Text(
                                        text = nextWhiteText,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isDark) Color(0xFF7DD3FC) else Color(0xFF0E4A66)
                                        ),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Day Navigation Strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { selectedOffsetDays-- }) {
                                Icon(
                                    if (isArabic) Icons.Default.ChevronRight else Icons.Default.ChevronLeft,
                                    contentDescription = "Previous Day",
                                    tint = EmeraldPrimary
                                )
                            }

                            TextButton(onClick = { selectedOffsetDays = settings.hijriDateOffset }) {
                                Text(
                                    text = if (isArabic) "العودة لتاريخ اليوم" else "Reset to Today",
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary
                                )
                            }

                            IconButton(onClick = { selectedOffsetDays++ }) {
                                Icon(
                                    if (isArabic) Icons.Default.ChevronLeft else Icons.Default.ChevronRight,
                                    contentDescription = "Next Day",
                                    tint = EmeraldPrimary
                                )
                            }
                        }
                    }
                }
            }

            // 1.25 INTERACTIVE HIJRI <-> GREGORIAN DATE CONVERTER
            item(key = "hijri_gregorian_converter") {
                com.example.ui.components.HijriGregorianConverterCard(
                    isArabic = isArabic,
                    isDark = isDark,
                    hijriOffsetDays = settings.hijriDateOffset
                )
            }

            // 1.5 INTERACTIVE MONTHLY HIJRI CALENDAR GRID WITH WHITE DAYS (13-15)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                            Text(
                                text = if (isArabic) "جدول شهر ${hijriMonthNamesAr[hijriMonth - 1]} $hijriYear هـ" else "${hijriMonthNamesEn[hijriMonth - 1]} $hijriYear AH",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = primaryHeadingColor
                                )
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isDark) GoldAccent.copy(alpha = 0.20f) else Color(0xFFFEF3C7)
                            ) {
                                Text(
                                    text = if (isArabic) "🌕 الأيام البيض: 13-15" else "🌕 White Days: 13-15",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) GoldAccentLight else Color(0xFF92400E),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        // 6-column compact grid of Hijri days in this month
                        val rows = monthDaysList.chunked(6)
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowItems.forEach { (hDay, gregDate) ->
                                    val isSelectedDay = hDay == hijriDay
                                    val isWhite = hDay in 13..15
                                    val bgColor = when {
                                        isSelectedDay -> Color(0xFF0E2945)
                                        isWhite -> if (isDark) Color(0xFF3A2D12) else Color(0xFFFEF3C7)
                                        else -> if (isDark) Color(0xFF0B223C) else Color(0xFFF2F6FA)
                                    }
                                    val textColor = when {
                                        isSelectedDay -> GoldAccentLight
                                        isWhite -> if (isDark) GoldAccentLight else Color(0xFF92400E)
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(bgColor)
                                            .border(
                                                width = if (isSelectedDay || isWhite) 1.dp else 0.dp,
                                                color = if (isSelectedDay) GoldAccent else if (isWhite) GoldAccent.copy(alpha = 0.65f) else Color.Transparent,
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable {
                                                val diff = ChronoUnit.DAYS.between(LocalDate.now(), gregDate).toInt()
                                                selectedOffsetDays = diff + settings.hijriDateOffset
                                            }
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "$hDay",
                                                fontWeight = FontWeight.Black,
                                                fontSize = 13.sp,
                                                color = textColor
                                            )
                                            Text(
                                                text = "${gregDate.dayOfMonth}/${gregDate.monthValue}",
                                                fontSize = 9.sp,
                                                color = if (isSelectedDay) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                repeat(6 - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // 2. THE HIJRI EVENTS & COUNTDOWN CARD
            item {
                HijriEventsCard(isArabic = isArabic)
            }

            // 3. DETAILED UPCOMING ISLAMIC OCCASIONS WITH REMAINING DAYS
            item {
                Text(
                    text = if (isArabic) "المناسبات والشهور الفضيلة القادمة:" else "Upcoming Islamic Seasons & Virtues:",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = primaryHeadingColor
                    ),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(detailedOccasions) { item ->
                val realNow = LocalDate.now()
                val daysLeft = ChronoUnit.DAYS.between(realNow, item.approxGregorian)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = item.emoji, fontSize = 22.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (isArabic) item.titleAr else item.titleEn,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                    Text(
                                        text = if (isArabic) item.hijriDateAr else item.hijriDateEn,
                                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    )
                                }
                            }

                            // Countdown Pill
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (daysLeft == 0L) GoldAccent else EmeraldPrimary.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = when (daysLeft) {
                                        0L -> if (isArabic) "اليوم المبارك 🎉" else "Today 🎉"
                                        1L -> if (isArabic) "غداً إن شاء الله" else "Tomorrow"
                                        else -> if (isArabic) "متبقي $daysLeft يوم" else "$daysLeft days left"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (daysLeft == 0L) Color(0xFF051324) else EmeraldPrimary
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = if (isArabic) item.virtueAr else item.virtueEn,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                        )
                    }
                }
            }
        }
    }
}
