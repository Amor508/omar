package com.example.ui.components

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.HijriCalendarHelper
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import java.time.LocalDate
import java.time.Period
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/**
 * Pure conversion result used both by the UI card and JVM unit tests.
 */
data class DateConversionResult(
    val gregorianDate: LocalDate,
    val hijriYear: Int,
    val hijriMonth: Int,
    val hijriDay: Int,
    val weekdayAr: String,
    val weekdayEn: String,
    val gregorianFormattedAr: String,
    val hijriFormattedAr: String,
    val isWhiteDay: Boolean,
    val isSacredMonth: Boolean,
    val isRamadan: Boolean,
    val daysDiffFromToday: Long,
    val ageSummaryAr: String
)

object HijriDateConverterEngine {
    private val GREGORIAN_MONTHS_AR = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )
    private val WEEKDAYS_AR = listOf(
        "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت", "الأحد"
    )

    fun gregorianMonthNameAr(month1Based: Int): String =
        GREGORIAN_MONTHS_AR[(month1Based - 1).coerceIn(0, 11)]

    fun convertGregorianToHijri(
        year: Int,
        month1Based: Int,
        day: Int,
        hijriOffsetDays: Int = 0,
        today: LocalDate = LocalDate.now()
    ): DateConversionResult {
        val safeYear = year.coerceIn(1938, 2075)
        val safeMonth = month1Based.coerceIn(1, 12)
        val maxDay = YearMonth.of(safeYear, safeMonth).lengthOfMonth()
        val safeDay = day.coerceIn(1, maxDay)
        val gDate = LocalDate.of(safeYear, safeMonth, safeDay)
        val (hYear, hMonth, hDay) = HijriCalendarHelper.getHijriTripleOneBased(gDate, hijriOffsetDays)
        return buildResult(gDate, hYear, hMonth, hDay, today, hijriOffsetDays)
    }

    fun convertHijriToGregorian(
        hijriYear: Int,
        hijriMonth1Based: Int,
        hijriDay: Int,
        hijriOffsetDays: Int = 0,
        today: LocalDate = LocalDate.now()
    ): DateConversionResult {
        val safeYear = hijriYear.coerceIn(1357, 1500)
        val safeMonth = hijriMonth1Based.coerceIn(1, 12)
        val maxDay = HijriCalendarHelper.getHijriMonthLength(safeYear, safeMonth)
        val safeDay = hijriDay.coerceIn(1, maxDay)
        val gDate = HijriCalendarHelper.toGregorianDate(safeYear, safeMonth, safeDay, hijriOffsetDays)
        return buildResult(gDate, safeYear, safeMonth, safeDay, today, hijriOffsetDays)
    }

    private fun buildResult(
        gDate: LocalDate,
        hYear: Int,
        hMonth: Int,
        hDay: Int,
        today: LocalDate,
        hijriOffsetDays: Int
    ): DateConversionResult {
        val weekdayAr = WEEKDAYS_AR[(gDate.dayOfWeek.value - 1).coerceIn(0, 6)]
        val weekdayEn = gDate.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }
        val hMonthName = HijriCalendarHelper.getHijriMonthNameAr(hMonth)
        val gMonthName = gregorianMonthNameAr(gDate.monthValue)
        val daysDiff = ChronoUnit.DAYS.between(today, gDate)

        val ageSummaryAr = when {
            daysDiff == 0L -> "هذا هو تاريخ اليوم بالضبط"
            daysDiff > 0L -> {
                val period = Period.between(today, gDate)
                if (period.years > 0) {
                    "متبقي ${period.years} سنة و ${period.months} شهر و ${period.days} يوم ($daysDiff يوماً)"
                } else {
                    "متبقي $daysDiff يوماً على هذا التاريخ"
                }
            }
            else -> {
                val period = Period.between(gDate, today)
                val (todayHYear, todayHMonth, todayHDay) = HijriCalendarHelper.getHijriTripleOneBased(today, hijriOffsetDays)
                var hijriAgeYears = todayHYear - hYear
                if (todayHMonth < hMonth || (todayHMonth == hMonth && todayHDay < hDay)) {
                    hijriAgeYears--
                }
                val safeHijriYears = hijriAgeYears.coerceAtLeast(0)
                if (period.years > 0) {
                    "مضى ${period.years} سنة و ${period.months} شهر (العمر الهجري ≈ $safeHijriYears سنة)"
                } else {
                    "مضى ${-daysDiff} يوماً على هذا التاريخ"
                }
            }
        }

        return DateConversionResult(
            gregorianDate = gDate,
            hijriYear = hYear,
            hijriMonth = hMonth,
            hijriDay = hDay,
            weekdayAr = weekdayAr,
            weekdayEn = weekdayEn,
            gregorianFormattedAr = "$weekdayAr، ${gDate.dayOfMonth} $gMonthName ${gDate.year} م",
            hijriFormattedAr = "$weekdayAr، $hDay $hMonthName $hYear هـ",
            isWhiteDay = hDay in 13..15,
            isSacredMonth = hMonth in listOf(1, 7, 11, 12),
            isRamadan = hMonth == 9,
            daysDiffFromToday = daysDiff,
            ageSummaryAr = ageSummaryAr
        )
    }
}

@Composable
fun HijriGregorianConverterCard(
    isArabic: Boolean,
    isDark: Boolean,
    hijriOffsetDays: Int
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val accentColor = if (isDark) GoldAccent else EmeraldPrimary
    val subtleBg = if (isDark) Color(0xFF102520) else Color(0xFFF3F8F6)
    val borderColor = if (isDark) GoldAccent.copy(alpha = 0.28f) else Color(0xFFD1E2DC)

    val today = remember { LocalDate.now() }
    val initialHijri = remember(hijriOffsetDays) {
        HijriCalendarHelper.getHijriTripleOneBased(today, hijriOffsetDays)
    }

    var isGregorianToHijri by remember { mutableStateOf(true) }

    var gYear by remember { mutableIntStateOf(today.year) }
    var gMonth by remember { mutableIntStateOf(today.monthValue) }
    var gDay by remember { mutableIntStateOf(today.dayOfMonth) }

    var hYear by remember { mutableIntStateOf(initialHijri.first) }
    var hMonth by remember { mutableIntStateOf(initialHijri.second) }
    var hDay by remember { mutableIntStateOf(initialHijri.third) }

    val maxGDay = remember(gYear, gMonth) { YearMonth.of(gYear.coerceIn(1938, 2075), gMonth.coerceIn(1, 12)).lengthOfMonth() }
    val maxHDay = remember(hYear, hMonth) { HijriCalendarHelper.getHijriMonthLength(hYear.coerceIn(1357, 1500), hMonth.coerceIn(1, 12)) }

    val result = remember(isGregorianToHijri, gYear, gMonth, gDay, hYear, hMonth, hDay, hijriOffsetDays) {
        if (isGregorianToHijri) {
            HijriDateConverterEngine.convertGregorianToHijri(gYear, gMonth, gDay, hijriOffsetDays, today)
        } else {
            HijriDateConverterEngine.convertHijriToGregorian(hYear, hMonth, hDay, hijriOffsetDays, today)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hijri_gregorian_converter_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header + Today reset button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isArabic) "محوّل التاريخ الهجري والميلادي" else "Hijri ↔ Gregorian Converter",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.5.sp
                            )
                        )
                        Text(
                            text = if (isArabic) "حوّل أي تاريخ ميلاد أو مناسبة مع حساب العمر ويوم الأسبوع" else "Convert any date with weekday & age calculation",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                Surface(
                    onClick = {
                        gYear = today.year
                        gMonth = today.monthValue
                        gDay = today.dayOfMonth
                        hYear = initialHijri.first
                        hMonth = initialHijri.second
                        hDay = initialHijri.third
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = accentColor.copy(alpha = 0.14f),
                    modifier = Modifier.testTag("converter_reset_today_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isArabic) "اليوم" else "Today",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                        )
                    }
                }
            }

            // Direction Toggle Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(subtleBg)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ConverterModePill(
                    label = if (isArabic) "ميلادي ← هجري" else "Gregorian → Hijri",
                    selected = isGregorianToHijri,
                    accentColor = accentColor,
                    isDark = isDark,
                    onClick = { isGregorianToHijri = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("converter_mode_g2h")
                )
                ConverterModePill(
                    label = if (isArabic) "هجري ← ميلادي" else "Hijri → Gregorian",
                    selected = !isGregorianToHijri,
                    accentColor = accentColor,
                    isDark = isDark,
                    onClick = { isGregorianToHijri = false },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("converter_mode_h2g")
                )
            }

            // Interactive Day / Month / Year Steppers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isGregorianToHijri) {
                    DatePartStepper(
                        title = if (isArabic) "اليوم" else "Day",
                        valueLabel = "${gDay.coerceIn(1, maxGDay)}",
                        onDecrement = { gDay = if (gDay <= 1) maxGDay else gDay - 1 },
                        onIncrement = { gDay = if (gDay >= maxGDay) 1 else gDay + 1 },
                        accentColor = accentColor,
                        bgColor = subtleBg,
                        borderColor = borderColor,
                        modifier = Modifier.weight(0.95f)
                    )
                    DatePartStepper(
                        title = if (isArabic) "الشهر" else "Month",
                        valueLabel = if (isArabic) HijriDateConverterEngine.gregorianMonthNameAr(gMonth) else "$gMonth",
                        onDecrement = {
                            gMonth = if (gMonth <= 1) 12 else gMonth - 1
                            gDay = gDay.coerceAtMost(YearMonth.of(gYear, gMonth).lengthOfMonth())
                        },
                        onIncrement = {
                            gMonth = if (gMonth >= 12) 1 else gMonth + 1
                            gDay = gDay.coerceAtMost(YearMonth.of(gYear, gMonth).lengthOfMonth())
                        },
                        accentColor = accentColor,
                        bgColor = subtleBg,
                        borderColor = borderColor,
                        modifier = Modifier.weight(1.2f)
                    )
                    DatePartStepper(
                        title = if (isArabic) "السنة م" else "Year",
                        valueLabel = "$gYear",
                        onDecrement = {
                            gYear = (gYear - 1).coerceAtLeast(1938)
                            gDay = gDay.coerceAtMost(YearMonth.of(gYear, gMonth).lengthOfMonth())
                        },
                        onIncrement = {
                            gYear = (gYear + 1).coerceAtMost(2075)
                            gDay = gDay.coerceAtMost(YearMonth.of(gYear, gMonth).lengthOfMonth())
                        },
                        accentColor = accentColor,
                        bgColor = subtleBg,
                        borderColor = borderColor,
                        modifier = Modifier.weight(1.05f)
                    )
                } else {
                    DatePartStepper(
                        title = if (isArabic) "اليوم" else "Day",
                        valueLabel = "${hDay.coerceIn(1, maxHDay)}",
                        onDecrement = { hDay = if (hDay <= 1) maxHDay else hDay - 1 },
                        onIncrement = { hDay = if (hDay >= maxHDay) 1 else hDay + 1 },
                        accentColor = accentColor,
                        bgColor = subtleBg,
                        borderColor = borderColor,
                        modifier = Modifier.weight(0.95f)
                    )
                    DatePartStepper(
                        title = if (isArabic) "الشهر الهجري" else "Hijri Month",
                        valueLabel = HijriCalendarHelper.getHijriMonthNameAr(hMonth),
                        onDecrement = {
                            hMonth = if (hMonth <= 1) 12 else hMonth - 1
                            hDay = hDay.coerceAtMost(HijriCalendarHelper.getHijriMonthLength(hYear, hMonth))
                        },
                        onIncrement = {
                            hMonth = if (hMonth >= 12) 1 else hMonth + 1
                            hDay = hDay.coerceAtMost(HijriCalendarHelper.getHijriMonthLength(hYear, hMonth))
                        },
                        accentColor = accentColor,
                        bgColor = subtleBg,
                        borderColor = borderColor,
                        modifier = Modifier.weight(1.25f)
                    )
                    DatePartStepper(
                        title = if (isArabic) "السنة هـ" else "Year AH",
                        valueLabel = "$hYear",
                        onDecrement = {
                            hYear = (hYear - 1).coerceAtLeast(1357)
                            hDay = hDay.coerceAtMost(HijriCalendarHelper.getHijriMonthLength(hYear, hMonth))
                        },
                        onIncrement = {
                            hYear = (hYear + 1).coerceAtMost(1500)
                            hDay = hDay.coerceAtMost(HijriCalendarHelper.getHijriMonthLength(hYear, hMonth))
                        },
                        accentColor = accentColor,
                        bgColor = subtleBg,
                        borderColor = borderColor,
                        modifier = Modifier.weight(1.0f)
                    )
                }
            }

            // Quick year jump chips (-10y / -5y / +1y / +5y) for fast birthday or event lookup
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(-10 to "-١٠ سنوات", -5 to "-٥ سنوات", -1 to "-سنة", 1 to "+سنة").forEach { (delta, label) ->
                    Surface(
                        onClick = {
                            if (isGregorianToHijri) {
                                gYear = (gYear + delta).coerceIn(1938, 2075)
                                gDay = gDay.coerceAtMost(YearMonth.of(gYear, gMonth).lengthOfMonth())
                            } else {
                                hYear = (hYear + delta).coerceIn(1357, 1500)
                                hDay = hDay.coerceAtMost(HijriCalendarHelper.getHijriMonthLength(hYear, hMonth))
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        color = subtleBg,
                        border = BorderStroke(0.7.dp, borderColor),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isArabic) label else "${if (delta > 0) "+" else ""}${delta}y",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.5.sp
                            ),
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                }
            }

            // Conversion Result Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accentColor.copy(alpha = if (isDark) 0.14f else 0.09f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("converter_result_box")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isGregorianToHijri) {
                            if (isArabic) "التاريخ الهجري الموافق:" else "Corresponding Hijri Date:"
                        } else {
                            if (isArabic) "التاريخ الميلادي الموافق:" else "Corresponding Gregorian Date:"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    )
                    Text(
                        text = if (isGregorianToHijri) result.hijriFormattedAr else result.gregorianFormattedAr,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 18.sp
                        )
                    )
                    Text(
                        text = result.ageSummaryAr,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.5.sp
                        )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (result.isRamadan) {
                                ConverterTagPill("رمضان المبارك", GoldAccent, isDark)
                            } else if (result.isSacredMonth) {
                                ConverterTagPill("شهر حرام", GoldAccent, isDark)
                            }
                            if (result.isWhiteDay) {
                                ConverterTagPill("يوم أبيض", EmeraldPrimary, isDark)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            val shareText = "التاريخ الميلادي: ${result.gregorianFormattedAr}\nالتاريخ الهجري: ${result.hijriFormattedAr}\n${result.ageSummaryAr}\n• محوّل التاريخ من تطبيق مؤذن عمر"
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(shareText))
                                    Toast.makeText(
                                        context,
                                        if (isArabic) "تم نسخ نتيجة التحويل" else "Copied result",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(36.dp)
                                    .testTag("converter_copy_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = if (isArabic) "نسخ التاريخ" else "Copy date",
                                    tint = accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(intent, if (isArabic) "مشاركة التاريخ" else "Share Date"))
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(36.dp)
                                    .testTag("converter_share_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = if (isArabic) "مشاركة التاريخ" else "Share date",
                                    tint = accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConverterModePill(
    label: String,
    selected: Boolean,
    accentColor: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) accentColor else Color.Transparent,
        modifier = modifier.heightIn(min = 38.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = if (selected) {
                        if (isDark) Color(0xFF0A1914) else Color.White
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontSize = 12.sp
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DatePartStepper(
    title: String,
    valueLabel: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    accentColor: Color,
    bgColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(0.8.dp, borderColor),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f))
                        .clickable(onClick = onDecrement),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Remove, contentDescription = null, tint = accentColor, modifier = Modifier.size(15.dp))
                }
                Text(
                    text = valueLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).padding(horizontal = 2.dp)
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f))
                        .clickable(onClick = onIncrement),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = accentColor, modifier = Modifier.size(15.dp))
                }
            }
        }
    }
}

@Composable
private fun ConverterTagPill(label: String, color: Color, isDark: Boolean) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = if (isDark) 0.22f else 0.14f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = if (isDark) GoldAccentLight else color,
                fontSize = 10.5.sp
            ),
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}
