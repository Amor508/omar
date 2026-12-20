package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.HapticHelper
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

private fun computeHaversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2.0) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2.0)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return r * c
}

@Composable
fun TravelerAndQadaaScreen(
    settings: AppSettings,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isArabic = settings.language == AppLanguage.ARABIC
    val prefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "traveler_qadaa_prefs") }

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Qadaa Ledger, 1 = Traveler Mode

    // Qadaa Counts State
    var missedFajr by remember { mutableIntStateOf(prefs.getInt("qadaa_fajr", 0)) }
    var missedDhuhr by remember { mutableIntStateOf(prefs.getInt("qadaa_dhuhr", 0)) }
    var missedAsr by remember { mutableIntStateOf(prefs.getInt("qadaa_asr", 0)) }
    var missedMaghrib by remember { mutableIntStateOf(prefs.getInt("qadaa_maghrib", 0)) }
    var missedIsha by remember { mutableIntStateOf(prefs.getInt("qadaa_isha", 0)) }
    var missedFastDays by remember { mutableIntStateOf(prefs.getInt("qadaa_fasting", 0)) }
    var totalCompletedQadaa by remember { mutableIntStateOf(prefs.getInt("total_completed_qadaa", 0)) }

    // Traveler Mode State
    var homeCityName by remember {
        mutableStateOf(prefs.getString("home_city_name", settings.customCityNameAr) ?: settings.customCityNameAr)
    }
    var homeLat by remember {
        mutableStateOf(prefs.getFloat("home_lat", settings.customLatitude.toFloat()).toDouble())
    }
    var homeLon by remember {
        mutableStateOf(prefs.getFloat("home_lon", settings.customLongitude.toFloat()).toDouble())
    }

    val gpsDistanceKm = remember(homeLat, homeLon, settings.customLatitude, settings.customLongitude) {
        computeHaversineKm(homeLat, homeLon, settings.customLatitude, settings.customLongitude)
    }
    var manualTripDistanceKm by remember {
        mutableFloatStateOf(prefs.getFloat("manual_trip_km", gpsDistanceKm.toFloat().coerceAtLeast(0f)))
    }

    val effectiveDistanceKm = if (gpsDistanceKm > 5.0) gpsDistanceKm else manualTripDistanceKm.toDouble()
    val isQasrEligible = effectiveDistanceKm >= 80.0

    fun saveQadaaAll() {
        prefs.edit()
            .putInt("qadaa_fajr", missedFajr)
            .putInt("qadaa_dhuhr", missedDhuhr)
            .putInt("qadaa_asr", missedAsr)
            .putInt("qadaa_maghrib", missedMaghrib)
            .putInt("qadaa_isha", missedIsha)
            .putInt("qadaa_fasting", missedFastDays)
            .putInt("total_completed_qadaa", totalCompletedQadaa)
            .apply()
    }

    fun addBulkMissedDays(days: Int) {
        missedFajr = (missedFajr + days).coerceAtLeast(0)
        missedDhuhr = (missedDhuhr + days).coerceAtLeast(0)
        missedAsr = (missedAsr + days).coerceAtLeast(0)
        missedMaghrib = (missedMaghrib + days).coerceAtLeast(0)
        missedIsha = (missedIsha + days).coerceAtLeast(0)
        saveQadaaAll()
        HapticHelper.performLightImpact(context)
    }

    val totalRemainingPrayers = missedFajr + missedDhuhr + missedAsr + missedMaghrib + missedIsha

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Surface(
            color = Color(0xFF0A1F38),
            shadowElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = GoldAccentLight
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isArabic) "سجل قضاء الفوائت ووضع المسافر ✈️" else "Qadaa Tracker & Traveler Fiqh ✈️",
                            color = Color.White,
                            fontSize = 17.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = CairoFontFamily
                        )
                        Text(
                            text = if (isArabic) "متابعة قضاء الصلوات والصيام • حاسبة مسافة القصر والجمع" else "Missed Prayers Ledger • Qasr & Jam' Calculator",
                            color = GoldAccentLight.copy(alpha = 0.85f),
                            fontSize = 11.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.18f))
                            .border(1.dp, GoldAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlightTakeoff,
                            contentDescription = null,
                            tint = GoldAccentLight,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // 2-Tab Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val tabs = listOf(
                        0 to (if (isArabic) "📋 سجل قضاء الفوائت" else "📋 Qadaa Tracker"),
                        1 to (if (isArabic) "✈️ وضع المسافر والقصر" else "✈️ Traveler Mode")
                    )
                    tabs.forEach { (idx, label) ->
                        val selected = activeTab == idx
                        Surface(
                            color = if (selected) GoldAccent else Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeTab = idx }
                        ) {
                            Text(
                                text = label,
                                color = if (selected) Color(0xFF071F16) else Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }

        if (activeTab == 0) {
            // TAB 0: QADAA TRACKER (MISSED PRAYERS & FASTING)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Summary Hero Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.65f)),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFF0B2545), Color(0xFF134B6E))
                                    )
                                )
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "إجمالي الصلوات المتبقية للقضاء",
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "$totalRemainingPrayers صلاة",
                                        color = GoldAccentLight,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                Surface(
                                    color = Color(0xFF10B981).copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, Color(0xFF10B981))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "✅ تم قضاؤه",
                                            color = Color(0xFF34D399),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "$totalCompletedQadaa",
                                            color = Color.White,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            val daysNeededIfFivePerDay = ((totalRemainingPrayers + 4) / 5).coerceAtLeast(0)
                            Text(
                                text = if (totalRemainingPrayers > 0) {
                                    "💡 خطة مقترحة: إذا قضيت صلاة فائتة مع كل صلاة حاضرة يومياً، ستتم قضاء جميع الفوائت خلال $daysNeededIfFivePerDay يوماً بإذن الله."
                                } else {
                                    "🎉 سجل الفوائت خالٍ تماماً! تقبل الله طاعاتكم وثبتكم على المحافظة على الصلوات."
                                },
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Quick Add Missed Days Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "إضافة فوائت أيام:",
                                    color = GoldAccentLight,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                listOf(1 to "+يوم", 7 to "+أسبوع", 30 to "+شهر").forEach { (days, label) ->
                                    OutlinedButton(
                                        onClick = { addBulkMissedDays(days) },
                                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(label, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Individual Prayer Qadaa Rows
                item {
                    QadaaCounterRowCard(
                        titleAr = "🌅 صلاة الفجر الفائتة",
                        subtitleAr = "ركعتان جهريتان",
                        count = missedFajr,
                        onIncrement = { missedFajr++; saveQadaaAll() },
                        onDecrementCompleted = {
                            if (missedFajr > 0) {
                                missedFajr--
                                totalCompletedQadaa++
                                saveQadaaAll()
                                HapticHelper.performLightImpact(context)
                            }
                        }
                    )
                }

                item {
                    QadaaCounterRowCard(
                        titleAr = "☀️ صلاة الظهر الفائتة",
                        subtitleAr = "4 ركعات سرية",
                        count = missedDhuhr,
                        onIncrement = { missedDhuhr++; saveQadaaAll() },
                        onDecrementCompleted = {
                            if (missedDhuhr > 0) {
                                missedDhuhr--
                                totalCompletedQadaa++
                                saveQadaaAll()
                                HapticHelper.performLightImpact(context)
                            }
                        }
                    )
                }

                item {
                    QadaaCounterRowCard(
                        titleAr = "🌤️ صلاة العصر الفائتة",
                        subtitleAr = "4 ركعات سرية",
                        count = missedAsr,
                        onIncrement = { missedAsr++; saveQadaaAll() },
                        onDecrementCompleted = {
                            if (missedAsr > 0) {
                                missedAsr--
                                totalCompletedQadaa++
                                saveQadaaAll()
                                HapticHelper.performLightImpact(context)
                            }
                        }
                    )
                }

                item {
                    QadaaCounterRowCard(
                        titleAr = "🌇 صلاة المغرب الفائتة",
                        subtitleAr = "3 ركعات (أول ركعتين جهرية)",
                        count = missedMaghrib,
                        onIncrement = { missedMaghrib++; saveQadaaAll() },
                        onDecrementCompleted = {
                            if (missedMaghrib > 0) {
                                missedMaghrib--
                                totalCompletedQadaa++
                                saveQadaaAll()
                                HapticHelper.performLightImpact(context)
                            }
                        }
                    )
                }

                item {
                    QadaaCounterRowCard(
                        titleAr = "🌙 صلاة العشاء الفائتة",
                        subtitleAr = "4 ركعات (أول ركعتين جهرية)",
                        count = missedIsha,
                        onIncrement = { missedIsha++; saveQadaaAll() },
                        onDecrementCompleted = {
                            if (missedIsha > 0) {
                                missedIsha--
                                totalCompletedQadaa++
                                saveQadaaAll()
                                HapticHelper.performLightImpact(context)
                            }
                        }
                    )
                }

                item {
                    QadaaCounterRowCard(
                        titleAr = "🍽️ أيام صيام رمضان الفائتة",
                        subtitleAr = "قضاء أيام الصيام الواجبة",
                        count = missedFastDays,
                        onIncrement = { missedFastDays++; saveQadaaAll() },
                        onDecrementCompleted = {
                            if (missedFastDays > 0) {
                                missedFastDays--
                                totalCompletedQadaa++
                                saveQadaaAll()
                                HapticHelper.performLightImpact(context)
                            }
                        }
                    )
                }
            }
        } else {
            // TAB 1: SMART TRAVELER MODE & QASR/JAM' CALCULATOR
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Distance & Qasr Status Hero Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.5.dp, if (isQasrEligible) Color(0xFF10B981) else GoldAccent),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFF0B2545), Color(0xFF134B6E))
                                    )
                                )
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "🏠 مدينة الإقامة: $homeCityName",
                                        color = GoldAccentLight,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "📍 الموقع الحالي: ${settings.customCityNameAr}",
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 12.sp
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        homeCityName = settings.customCityNameAr
                                        homeLat = settings.customLatitude
                                        homeLon = settings.customLongitude
                                        manualTripDistanceKm = 0f
                                        prefs.edit()
                                            .putString("home_city_name", homeCityName)
                                            .putFloat("home_lat", homeLat.toFloat())
                                            .putFloat("home_lon", homeLon.toFloat())
                                            .putFloat("manual_trip_km", 0f)
                                            .apply()
                                        Toast.makeText(context, "تم تثبيت (${settings.customCityNameAr}) كمدينة إقامة أصلية 🏠", Toast.LENGTH_SHORT).show()
                                    },
                                    border = BorderStroke(1.dp, GoldAccent),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = GoldAccentLight, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("تعيين كبلد إقامة", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "${effectiveDistanceKm.roundToInt()} كم",
                                color = if (isQasrEligible) Color(0xFF34D399) else GoldAccentLight,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.ExtraBold
                            )

                            Text(
                                text = if (isQasrEligible) {
                                    "✅ بلغت مسافة القصر الشرعية (80 كم فأكثر) • يشرع لك قصر الرباعية والجمع"
                                } else {
                                    "ℹ️ المسافة أقل من مسافة القصر (80 كم) • تُصلى الصلوات تامة غير مقصورة"
                                },
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Manual Trip Distance Simulator Slider
                            Text(
                                text = "تحريك مسافة الرحلة يدوياً لحساب حكم السفر (${manualTripDistanceKm.roundToInt()} كم):",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp
                            )
                            Slider(
                                value = manualTripDistanceKm,
                                onValueChange = {
                                    manualTripDistanceKm = it
                                    prefs.edit().putFloat("manual_trip_km", it).apply()
                                },
                                valueRange = 0f..500f,
                                colors = SliderDefaults.colors(
                                    thumbColor = GoldAccent,
                                    activeTrackColor = GoldAccent,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                                )
                            )
                        }
                    }
                }

                // Qasr & Jam' Prayer Table Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "🕌 جدول أحكام صلاة المسافر (القصر والجمع)",
                                color = EmeraldPrimary,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )

                            val rows = listOf(
                                Triple("صلاة الفجر", "ركعتان (لا قصر فيها)", "تُصلى في وقتها"),
                                Triple("صلاة الظهر", "تُقصر إلى ركعتين بدلاً من 4", "يجوز جمعها مع العصر (تقديماً أو تأخيراً)"),
                                Triple("صلاة العصر", "تُقصر إلى ركعتين بدلاً من 4", "يجوز جمعها مع الظهر (تقديماً أو تأخيراً)"),
                                Triple("صلاة المغرب", "3 ركعات (لا قصر فيها)", "يجوز جمعها مع العشاء (تقديماً أو تأخيراً)"),
                                Triple("صلاة العشاء", "تُقصر إلى ركعتين بدلاً من 4", "يجوز جمعها مع المغرب + المسح على الخفين 3 أيام بلياليهن")
                            )

                            rows.forEach { (prayer, qasrRule, jamRule) ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(prayer, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                                            Text(qasrRule, fontWeight = FontWeight.Bold, color = EmeraldPrimary, fontSize = 12.5.sp)
                                        }
                                        Text(jamRule, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Authentic Travel Dua Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "🤲 دعاء السفر والركوب النبوي",
                                color = EmeraldPrimary,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "«اللهُ أَكْبَرُ، اللهُ أَكْبَرُ، اللهُ أَكْبَرُ، ﴿سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ﴾ اللَّهُمَّ إِنَّا نَسْأَلُكَ فِي سَفَرِنَا هَذَا الْبِرَّ وَالتَّقْوَى، وَمِنَ الْعَمَلِ مَا تَرْضَى، اللَّهُمَّ هَوِّنْ عَلَيْنَا سَفَرَنَا هَذَا وَاطْوِ عَنَّا بُعْدَهُ، اللَّهُمَّ أَنْتَ الصَّاحِبُ فِي السَّفَرِ، وَالْخَلِيفَةُ فِي الأَهْلِ، اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ وَعْثَاءِ السَّفَرِ، وَكَآبَةِ الْمَنْظَرِ، وَسُوءِ الْمُنْقَلَبِ فِي الْمَالِ وَالأَهْلِ».",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontFamily = AmiriFontFamily,
                                fontSize = 18.sp,
                                lineHeight = 31.sp,
                                textAlign = TextAlign.Right
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QadaaCounterRowCard(
    titleAr: String,
    subtitleAr: String,
    count: Int,
    onIncrement: () -> Unit,
    onDecrementCompleted: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleAr,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
                Text(
                    text = subtitleAr,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(18.dp))
                }

                Text(
                    text = "$count",
                    color = if (count > 0) GoldAccent else Color(0xFF10B981),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 19.sp,
                    modifier = Modifier.width(38.dp),
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = onDecrementCompleted,
                    enabled = count > 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("قضيت", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
