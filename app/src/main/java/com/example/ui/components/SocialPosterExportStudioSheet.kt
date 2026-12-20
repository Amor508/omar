package com.example.ui.components

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.calculator.HijriCalendarHelper
import com.example.data.CityDatabase
import com.example.data.SacredMonthsPosterBundle
import com.example.data.SacredSeasonsExtendedData
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.City
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.HapticHelper
import com.example.util.ImsakiyaExportRow
import com.example.util.ImsakiyaImageExporter
import com.example.util.ImsakiyaTableMode
import com.example.util.SocialPosterFormat
import com.example.util.SocialPosterTheme
import com.example.util.SocialPosterType
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Dedicated in-tab CTA banner inside «الأشهر الحرم» tab for exporting the full Sacred Months poster.
 */
@Composable
fun SacredMonthsPosterExportBannerCard(
    hijriYear: Int,
    onOpenExportStudio: () -> Unit,
    onQuickShareStory: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sacred_months_poster_export_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF0E3457), Color(0xFF09213B))
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(GoldAccent.copy(alpha = 0.20f))
                        .border(1.dp, GoldAccent.copy(alpha = 0.6f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = GoldAccentLight,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "تصدير تقويم الأشهر الحرم ($hijriYear هـ) كصورة",
                        color = GoldAccentLight,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "ملصق جاهز للمشاركة (ستوري 9:16 أو منشور 4:5) بمواعيد الأشهر الأربعة وعرفة وعاشوراء هجرياً وميلادياً",
                        color = Color.White.copy(alpha = 0.80f),
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp
                    )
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
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .minimumInteractiveComponentSize()
                        .testTag("open_sacred_months_poster_studio_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("معاينة وتخصيص الصورة", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, maxLines = 1)
                }

                Button(
                    onClick = onQuickShareStory,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SacredOasisPalette.SecondaryButton,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                    modifier = Modifier
                        .weight(0.8f)
                        .minimumInteractiveComponentSize()
                        .testTag("quick_share_sacred_months_poster_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("مشاركة سريعة", fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp, maxLines = 1)
                }
            }
        }
    }
}

/**
 * Interactive Social Media Poster Export Studio Dialog:
 * Live preview + switcher for Ramadan Imsakiya / Sacred Months, Story 9:16 / Post 4:5, and 3 visual themes.
 */
@Composable
fun SocialPosterExportStudioDialog(
    initialType: SocialPosterType,
    cityNameAr: String,
    ramadanHijriYear: Int,
    imsakOffsetMinutes: Int,
    ramadanRows: List<ImsakiyaExportRow>,
    sacredMonthsBundle: SacredMonthsPosterBundle,
    onDismiss: () -> Unit,
    settings: AppSettings = AppSettings(
        customCityNameAr = cityNameAr,
        imsakMinutesBeforeFajr = imsakOffsetMinutes
    ),
    onUpdateSettings: ((AppSettings) -> Unit)? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var selectedType by remember(initialType) { mutableStateOf(initialType) }
    var selectedFormat by remember { mutableStateOf(SocialPosterFormat.STORY_9_16) }
    var selectedTheme by remember { mutableStateOf(SocialPosterTheme.MIDNIGHT_SAPPHIRE) }

    // Multi-city selector WITHOUT mutating user's active GPS/home city
    val activeCity = remember(settings.customCityNameAr, settings.customLatitude, settings.customLongitude, settings.customTimeZoneId) {
        City(
            nameAr = settings.customCityNameAr,
            nameEn = settings.customCityNameEn,
            countryAr = "موقعك الحالي",
            countryEn = "Current",
            latitude = settings.customLatitude,
            longitude = settings.customLongitude,
            timeZoneId = settings.customTimeZoneId
        )
    }
    var selectedExportCity by remember(activeCity) { mutableStateOf(activeCity) }
    var showAddCityDialog by remember { mutableStateOf(false) }

    // Flexible Hijri month (default Ramadan = 9), Table mode & Imsak column toggle
    var selectedHijriMonth by remember { mutableIntStateOf(9) }
    var selectedTableMode by remember { mutableStateOf(ImsakiyaTableMode.IMSAK_FAJR_MAGHRIB) }
    var includeImsakColumn by remember { mutableStateOf(true) }
    var localImsakOffset by remember(imsakOffsetMinutes) { mutableIntStateOf(imsakOffsetMinutes) }

    val savedCities = remember(settings.savedCitiesSerialized) { settings.getSavedCities() }
    val selectedMonthNameAr = remember(selectedHijriMonth) {
        HijriCalendarHelper.getHijriMonthNameAr(selectedHijriMonth)
    }
    val isRamadanSelected = selectedHijriMonth == 9
    val effectiveIncludeImsak = isRamadanSelected && includeImsakColumn

    val isExternalCity = remember(selectedExportCity, activeCity) {
        selectedExportCity.nameAr != activeCity.nameAr ||
            kotlin.math.abs(selectedExportCity.latitude - activeCity.latitude) >= 0.001 ||
            kotlin.math.abs(selectedExportCity.longitude - activeCity.longitude) >= 0.001 ||
            selectedExportCity.timeZoneId != activeCity.timeZoneId
    }
    val resolvedCityTimeZoneId = remember(selectedExportCity) {
        CityDatabase.resolveReliableTimeZoneId(
            timeZoneId = selectedExportCity.timeZoneId,
            latitude = selectedExportCity.latitude,
            longitude = selectedExportCity.longitude
        )
    }
    val localTimeZoneLabel = remember(resolvedCityTimeZoneId, ramadanHijriYear, selectedHijriMonth, settings.hijriDateOffset) {
        val monthStart = HijriCalendarHelper.toGregorianDate(
            hijriYear = ramadanHijriYear,
            hijriMonth1Based = selectedHijriMonth,
            hijriDay = 1,
            offsetDays = settings.hijriDateOffset
        )
        CityDatabase.formatUtcOffsetLabel(resolvedCityTimeZoneId, monthStart)
    }

    val effectiveRows = remember(
        selectedExportCity,
        isExternalCity,
        resolvedCityTimeZoneId,
        ramadanHijriYear,
        selectedHijriMonth,
        localImsakOffset,
        settings.calculationMethod,
        settings.juristicMethod,
        settings.hijriDateOffset,
        ramadanRows
    ) {
        val isDefaultCityAndRamadan =
            !isExternalCity &&
                selectedHijriMonth == 9 &&
                localImsakOffset == imsakOffsetMinutes &&
                ramadanRows.isNotEmpty() &&
                ramadanRows.first().dhuhrTimeAr.isNotBlank()
        if (isDefaultCityAndRamadan) {
            ramadanRows
        } else {
            SacredSeasonsExtendedData.buildHijriMonthImsakiyaRows(
                hijriYear = ramadanHijriYear,
                hijriMonth1Based = selectedHijriMonth,
                latitude = selectedExportCity.latitude,
                longitude = selectedExportCity.longitude,
                timeZoneId = resolvedCityTimeZoneId,
                settings = settings,
                imsakMinutesOverride = localImsakOffset,
                isArabic = true,
                countryEn = selectedExportCity.countryEn,
                isExternalCity = isExternalCity
            )
        }
    }

    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isRendering by remember { mutableStateOf(true) }
    var isExporting by remember { mutableStateOf(false) }

    LaunchedEffect(
        selectedType,
        selectedFormat,
        selectedTheme,
        selectedExportCity,
        selectedHijriMonth,
        selectedTableMode,
        effectiveIncludeImsak,
        localImsakOffset,
        localTimeZoneLabel,
        effectiveRows,
        sacredMonthsBundle
    ) {
        isRendering = true
        val newBmp = withContext(Dispatchers.Default) {
            if (selectedType == SocialPosterType.RAMADAN_IMSAKIYA) {
                ImsakiyaImageExporter.renderImsakiyaBitmap(
                    context = context,
                    cityNameAr = selectedExportCity.nameAr,
                    hijriYear = ramadanHijriYear,
                    imsakOffsetMinutes = localImsakOffset,
                    rows = effectiveRows,
                    format = selectedFormat,
                    theme = selectedTheme,
                    scaleFactor = 1f,
                    hijriMonth1Based = selectedHijriMonth,
                    tableMode = selectedTableMode,
                    includeImsakColumn = effectiveIncludeImsak,
                    localTimeZoneLabel = localTimeZoneLabel
                )
            } else {
                ImsakiyaImageExporter.renderSacredMonthsPosterBitmap(
                    context = context,
                    cityNameAr = selectedExportCity.nameAr,
                    bundle = sacredMonthsBundle,
                    format = selectedFormat,
                    theme = selectedTheme,
                    scaleFactor = 1f
                )
            }
        }
        val previous = previewBitmap
        previewBitmap = newBmp
        isRendering = false
        if (previous != null && previous !== newBmp && !previous.isRecycled) {
            previous.recycle()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            val bmp = previewBitmap
            previewBitmap = null
            if (bmp != null && !bmp.isRecycled) {
                bmp.recycle()
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE8030B16))
                .padding(horizontal = 12.dp, vertical = 18.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = SacredOasisPalette.BgMid,
                border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .fillMaxHeight(0.95f)
                    .testTag("social_poster_export_studio_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "استوديو تصدير الصور للمشاركة",
                                color = GoldAccentLight,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp
                            )
                            Text(
                                text = "تصدير فائق الوضوح (Ultra-HD 2x) لواتساب وإنستغرام وفيسبوك",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 11.sp
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .testTag("close_poster_studio_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "إغلاق",
                                tint = Color.White
                            )
                        }
                    }

                    // 1. Poster Type Switcher (Ramadan Imsakiya vs Sacred Months)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SocialPosterType.entries.forEach { type ->
                            val selected = selectedType == type
                            Surface(
                                shape = RoundedCornerShape(11.dp),
                                color = if (selected) GoldAccent else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(11.dp))
                                    .clickable {
                                        HapticHelper.vibrateTick(context)
                                        selectedType = type
                                    }
                                    .testTag("poster_type_${type.name.lowercase()}")
                            ) {
                                Text(
                                    text = type.labelAr,
                                    color = if (selected) SacredOasisPalette.OnGold else Color.White.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                            }
                        }
                    }

                    // 2. Live Rendered Preview Canvas
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF030B16))
                            .border(1.dp, GoldAccent.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
                            .padding(10.dp)
                    ) {
                        val bmp = previewBitmap
                        if (bmp != null && !bmp.isRecycled) {
                            val ratio = selectedFormat.widthPx.toFloat() / selectedFormat.heightPx.toFloat()
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "معاينة الصورة الجاهزة للمشاركة",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .aspectRatio(ratio, matchHeightConstraintsFirst = true)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                        if (isRendering) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xB804101F))
                            ) {
                                CircularProgressIndicator(
                                    color = GoldAccent,
                                    strokeWidth = 3.dp,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }

                    // 3. Multi-City, Month, Columns, Aspect Ratio & Theme Controls
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // 3a. Multi-City Selector Strip (Does NOT change user's active location)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val cityChoices = remember(activeCity, savedCities) {
                                (listOf(activeCity) + savedCities).distinctBy { it.nameAr }
                            }
                            cityChoices.forEach { cityItem ->
                                val isCurrentExportCity = selectedExportCity.nameAr == cityItem.nameAr
                                val isRemovable = cityItem.nameAr != activeCity.nameAr && onUpdateSettings != null
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isCurrentExportCity) GoldAccent else Color.White.copy(alpha = 0.08f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isCurrentExportCity) GoldAccent else Color.White.copy(alpha = 0.16f)
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            HapticHelper.vibrateTick(context)
                                            selectedExportCity = cityItem
                                        }
                                        .testTag("export_city_chip_${cityItem.nameEn.lowercase().replace(" ", "_")}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationCity,
                                            contentDescription = null,
                                            tint = if (isCurrentExportCity) SacredOasisPalette.OnGold else GoldAccentLight,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = cityItem.nameAr,
                                            color = if (isCurrentExportCity) SacredOasisPalette.OnGold else Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.5.sp
                                        )
                                        if (isRemovable) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "حذف المدينة من القائمة",
                                                tint = if (isCurrentExportCity) SacredOasisPalette.OnGold else Color.White.copy(alpha = 0.7f),
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clickable {
                                                        val updated = settings.withRemovedSavedCity(cityItem)
                                                        onUpdateSettings?.invoke(updated)
                                                        if (selectedExportCity.nameAr == cityItem.nameAr) {
                                                            selectedExportCity = activeCity
                                                        }
                                                    }
                                            )
                                        }
                                    }
                                }
                            }

                            // + Add another city for Imsakiya export without changing active location
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SacredOasisPalette.TealAccent.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, SacredOasisPalette.TealAccent),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        HapticHelper.vibrateTick(context)
                                        showAddCityDialog = true
                                    }
                                    .testTag("add_export_city_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddLocationAlt,
                                        contentDescription = null,
                                        tint = SacredOasisPalette.TealSoft,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "+ مدينة أخرى (دون تغيير موقعي)",
                                        color = SacredOasisPalette.TealSoft,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        // Local timezone confirmation banner when exporting another city/country
                        if (isExternalCity && selectedType == SocialPosterType.RAMADAN_IMSAKIYA) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SacredOasisPalette.TealAccent.copy(alpha = 0.14f),
                                border = BorderStroke(0.8.dp, SacredOasisPalette.TealAccent.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("export_external_city_tz_banner")
                            ) {
                                Text(
                                    text = "🕒 التوقيتات محسوبة بالتوقيت المحلي لمدينة ${selectedExportCity.nameAr} (${localTimeZoneLabel.ifBlank { resolvedCityTimeZoneId }}) دون تغيير موقعك",
                                    color = SacredOasisPalette.TealSoft,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        // 3b. Hijri Month & Table Columns Controls (for Imsakiya poster)
                        if (selectedType == SocialPosterType.RAMADAN_IMSAKIYA) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                (1..12).forEach { m ->
                                    val mName = HijriCalendarHelper.getHijriMonthNameAr(m)
                                    val selected = selectedHijriMonth == m
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) SacredOasisPalette.TealAccent else Color.White.copy(alpha = 0.07f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) SacredOasisPalette.TealAccent else Color.White.copy(alpha = 0.14f)
                                        ),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                HapticHelper.vibrateTick(context)
                                                selectedHijriMonth = m
                                                if (m != 9) {
                                                    selectedTableMode = ImsakiyaTableMode.ALL_PRAYERS
                                                }
                                            }
                                            .testTag("export_hijri_month_$m")
                                    ) {
                                        Text(
                                            text = if (m == 9) "🌙 $mName" else mName,
                                            color = if (selected) SacredOasisPalette.OnGold else Color.White.copy(alpha = 0.88f),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            // Table Mode (Ramadan: Imsak+Fajr+Maghrib vs All Prayers | Other Months: Fajr+Maghrib vs All Prayers without Imsak)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ImsakiyaTableMode.entries.forEach { mode ->
                                    val selected = selectedTableMode == mode
                                    val modeLabel = when {
                                        mode == ImsakiyaTableMode.IMSAK_FAJR_MAGHRIB && !isRamadanSelected -> "الفجر والمغرب فقط"
                                        else -> mode.labelAr
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) GoldAccent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) GoldAccent else Color.White.copy(alpha = 0.15f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                HapticHelper.vibrateTick(context)
                                                selectedTableMode = mode
                                            }
                                            .testTag("export_table_mode_${mode.name.lowercase()}")
                                    ) {
                                        Text(
                                            text = modeLabel,
                                            color = if (selected) GoldAccentLight else Color.White.copy(alpha = 0.85f),
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }

                            // Include Imsak toggle + Imsak offset chips — STRICTLY shown ONLY in Ramadan (month 9)
                            if (isRamadanSelected) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (includeImsakColumn) SacredOasisPalette.TealAccent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.06f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (includeImsakColumn) SacredOasisPalette.TealAccent else Color.White.copy(alpha = 0.16f)
                                        ),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                HapticHelper.vibrateTick(context)
                                                includeImsakColumn = !includeImsakColumn
                                            }
                                            .testTag("toggle_include_imsak_column")
                                    ) {
                                        Text(
                                            text = if (includeImsakColumn) "✓ عمود الإمساك مفعّل" else "بدون عمود الإمساك",
                                            color = if (includeImsakColumn) SacredOasisPalette.TealSoft else Color.White.copy(alpha = 0.78f),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                        )
                                    }

                                    if (includeImsakColumn) {
                                        listOf(0, 5, 10, 15).forEach { mins ->
                                            val selected = localImsakOffset == mins
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (selected) GoldAccent else Color.White.copy(alpha = 0.07f),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable {
                                                        HapticHelper.vibrateTick(context)
                                                        localImsakOffset = mins
                                                    }
                                                    .testTag("studio_imsak_offset_$mins")
                                            ) {
                                                Text(
                                                    text = if (mins == 0) "مع الفجر" else "-$mins د",
                                                    color = if (selected) SacredOasisPalette.OnGold else Color.White,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 11.sp,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Format Selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SocialPosterFormat.entries.forEach { fmt ->
                                val selected = selectedFormat == fmt
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) SacredOasisPalette.TealAccent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) SacredOasisPalette.TealAccent else Color.White.copy(alpha = 0.14f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            HapticHelper.vibrateTick(context)
                                            selectedFormat = fmt
                                        }
                                        .testTag("poster_format_${fmt.name.lowercase()}")
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = fmt.shortBadgeAr,
                                            color = if (selected) SacredOasisPalette.TealSoft else GoldAccentLight,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = fmt.labelAr,
                                            color = Color.White.copy(alpha = 0.85f),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Theme Swatch Selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SocialPosterTheme.entries.forEach { themeOption ->
                                val selected = selectedTheme == themeOption
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) GoldAccent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.05f),
                                    border = BorderStroke(
                                        1.2.dp,
                                        if (selected) GoldAccent else Color.White.copy(alpha = 0.14f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            HapticHelper.vibrateTick(context)
                                            selectedTheme = themeOption
                                        }
                                        .testTag("poster_theme_${themeOption.name.lowercase()}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(15.dp)
                                                .clip(CircleShape)
                                                .background(Color(themeOption.previewColorHex))
                                                .border(1.dp, GoldAccentLight, CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = themeOption.labelAr,
                                            color = if (selected) GoldAccentLight else Color.White.copy(alpha = 0.85f),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.5.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Share & Save Action Buttons (Always Export at Ultra-HD 2x Resolution)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                enabled = previewBitmap != null && !isRendering && !isExporting,
                                onClick = {
                                    HapticHelper.vibrateTick(context)
                                    isExporting = true
                                    coroutineScope.launch {
                                        try {
                                            val hdBitmap = withContext(Dispatchers.Default) {
                                                if (selectedType == SocialPosterType.RAMADAN_IMSAKIYA) {
                                                    ImsakiyaImageExporter.renderImsakiyaBitmap(
                                                        context = context,
                                                        cityNameAr = selectedExportCity.nameAr,
                                                        hijriYear = ramadanHijriYear,
                                                        imsakOffsetMinutes = localImsakOffset,
                                                        rows = effectiveRows,
                                                        format = selectedFormat,
                                                        theme = selectedTheme,
                                                        scaleFactor = 2f,
                                                        hijriMonth1Based = selectedHijriMonth,
                                                        tableMode = selectedTableMode,
                                                        includeImsakColumn = effectiveIncludeImsak,
                                                        localTimeZoneLabel = localTimeZoneLabel
                                                    )
                                                } else {
                                                    ImsakiyaImageExporter.renderSacredMonthsPosterBitmap(
                                                        context = context,
                                                        cityNameAr = selectedExportCity.nameAr,
                                                        bundle = sacredMonthsBundle,
                                                        format = selectedFormat,
                                                        theme = selectedTheme,
                                                        scaleFactor = 2f
                                                    )
                                                }
                                            }
                                            try {
                                                if (selectedType == SocialPosterType.RAMADAN_IMSAKIYA) {
                                                    val posterKindLabel = if (isRamadanSelected) "إمساكية شهر $selectedMonthNameAr" else "مواقيت الصلاة لشهر $selectedMonthNameAr"
                                                    ImsakiyaImageExporter.sharePosterBitmap(
                                                        context = context,
                                                        bitmap = hdBitmap,
                                                        cacheFileName = "imsakiya_m${selectedHijriMonth}_${ramadanHijriYear}_${selectedFormat.name.lowercase()}_uhd.png",
                                                        shareCaptionAr = "$posterKindLabel $ramadanHijriYear هـ — بالتوقيت المحلي لمدينة ${selectedExportCity.nameAr} (${localTimeZoneLabel.ifBlank { resolvedCityTimeZoneId }}) • من تطبيق مؤذن عمر 🌙",
                                                        chooserTitleAr = "مشاركة $posterKindLabel بجودة فائقة"
                                                    )
                                                } else {
                                                    ImsakiyaImageExporter.sharePosterBitmap(
                                                        context = context,
                                                        bitmap = hdBitmap,
                                                        cacheFileName = "sacred_months_${sacredMonthsBundle.hijriYear}_${selectedFormat.name.lowercase()}_uhd.png",
                                                        shareCaptionAr = "تقويم وإمساكية الأشهر الحرم ${sacredMonthsBundle.hijriYear} هـ — مدينة ${selectedExportCity.nameAr} • من تطبيق مؤذن عمر ✨",
                                                        chooserTitleAr = "مشاركة تقويم الأشهر الحرم بجودة فائقة"
                                                    )
                                                }
                                            } finally {
                                                if (!hdBitmap.isRecycled) hdBitmap.recycle()
                                            }
                                        } finally {
                                            isExporting = false
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    contentColor = SacredOasisPalette.OnGold
                                ),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                                modifier = Modifier
                                    .weight(1.25f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("studio_share_poster_button")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isExporting) "جاري التجهيز..." else "مشاركة بجودة فائقة",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    maxLines = 1
                                )
                            }

                            Button(
                                enabled = previewBitmap != null && !isRendering && !isExporting,
                                onClick = {
                                    HapticHelper.vibrateTick(context)
                                    isExporting = true
                                    coroutineScope.launch {
                                        try {
                                            val hdBitmap = withContext(Dispatchers.Default) {
                                                if (selectedType == SocialPosterType.RAMADAN_IMSAKIYA) {
                                                    ImsakiyaImageExporter.renderImsakiyaBitmap(
                                                        context = context,
                                                        cityNameAr = selectedExportCity.nameAr,
                                                        hijriYear = ramadanHijriYear,
                                                        imsakOffsetMinutes = localImsakOffset,
                                                        rows = effectiveRows,
                                                        format = selectedFormat,
                                                        theme = selectedTheme,
                                                        scaleFactor = 2f,
                                                        hijriMonth1Based = selectedHijriMonth,
                                                        tableMode = selectedTableMode,
                                                        includeImsakColumn = effectiveIncludeImsak,
                                                        localTimeZoneLabel = localTimeZoneLabel
                                                    )
                                                } else {
                                                    ImsakiyaImageExporter.renderSacredMonthsPosterBitmap(
                                                        context = context,
                                                        cityNameAr = selectedExportCity.nameAr,
                                                        bundle = sacredMonthsBundle,
                                                        format = selectedFormat,
                                                        theme = selectedTheme,
                                                        scaleFactor = 2f
                                                    )
                                                }
                                            }
                                            try {
                                                if (selectedType == SocialPosterType.RAMADAN_IMSAKIYA) {
                                                    val savedLabel = if (isRamadanSelected) "إمساكية $selectedMonthNameAr" else "مواقيت $selectedMonthNameAr"
                                                    ImsakiyaImageExporter.savePosterBitmapToGallery(
                                                        context = context,
                                                        bitmap = hdBitmap,
                                                        fileNamePrefix = "MuezzinOmar_Imsakiya_M${selectedHijriMonth}_${ramadanHijriYear}_UHD",
                                                        successToastAr = "تم حفظ $savedLabel (${selectedExportCity.nameAr}) بجودة فائقة ✓"
                                                    )
                                                } else {
                                                    ImsakiyaImageExporter.savePosterBitmapToGallery(
                                                        context = context,
                                                        bitmap = hdBitmap,
                                                        fileNamePrefix = "MuezzinOmar_SacredMonths_${sacredMonthsBundle.hijriYear}_UHD",
                                                        successToastAr = "تم حفظ تقويم الأشهر الحرم بجودة فائقة في المعرض ✓"
                                                    )
                                                }
                                            } finally {
                                                if (!hdBitmap.isRecycled) hdBitmap.recycle()
                                            }
                                        } finally {
                                            isExporting = false
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SacredOasisPalette.SecondaryButton,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                                modifier = Modifier
                                    .weight(0.75f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("studio_save_poster_button")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("حفظ HD", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, maxLines = 1)
                            }
                        }

                        // Printable A4 PDF Export Row (Share/Print PDF + Save PDF to Downloads)
                        if (selectedType == SocialPosterType.RAMADAN_IMSAKIYA) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                androidx.compose.material3.OutlinedButton(
                                    enabled = effectiveRows.isNotEmpty() && !isExporting,
                                    onClick = {
                                        HapticHelper.vibrateTick(context)
                                        isExporting = true
                                        coroutineScope.launch {
                                            try {
                                                val ok = withContext(Dispatchers.IO) {
                                                    com.example.util.MonthlySchedulePdfExporter.shareMonthlySchedulePdf(
                                                        context = context,
                                                        cityNameAr = selectedExportCity.nameAr,
                                                        hijriYear = ramadanHijriYear,
                                                        hijriMonth1Based = selectedHijriMonth,
                                                        imsakOffsetMinutes = localImsakOffset,
                                                        includeImsakColumn = effectiveIncludeImsak,
                                                        localTimeZoneLabel = localTimeZoneLabel,
                                                        rows = effectiveRows
                                                    )
                                                }
                                                if (!ok) {
                                                    Toast.makeText(context, "تعذّر تجهيز ملف PDF حالياً", Toast.LENGTH_SHORT).show()
                                                }
                                            } finally {
                                                isExporting = false
                                            }
                                        }
                                    },
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)),
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                                    modifier = Modifier
                                        .weight(1.25f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("studio_share_pdf_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PictureAsPdf,
                                        contentDescription = null,
                                        tint = GoldAccentLight,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "مشاركة / طباعة PDF (A4)",
                                        color = GoldAccentLight,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp,
                                        maxLines = 1
                                    )
                                }

                                androidx.compose.material3.OutlinedButton(
                                    enabled = effectiveRows.isNotEmpty() && !isExporting,
                                    onClick = {
                                        HapticHelper.vibrateTick(context)
                                        isExporting = true
                                        coroutineScope.launch {
                                            try {
                                                val saved = withContext(Dispatchers.IO) {
                                                    com.example.util.MonthlySchedulePdfExporter.saveMonthlySchedulePdfToDownloads(
                                                        context = context,
                                                        cityNameAr = selectedExportCity.nameAr,
                                                        hijriYear = ramadanHijriYear,
                                                        hijriMonth1Based = selectedHijriMonth,
                                                        imsakOffsetMinutes = localImsakOffset,
                                                        includeImsakColumn = effectiveIncludeImsak,
                                                        localTimeZoneLabel = localTimeZoneLabel,
                                                        rows = effectiveRows
                                                    )
                                                }
                                                Toast.makeText(
                                                    context,
                                                    if (saved) "تم حفظ ملف PDF للطباعة في التنزيلات (Downloads/MuezzinOmar)"
                                                    else "تعذّر حفظ ملف PDF",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            } finally {
                                                isExporting = false
                                            }
                                        }
                                    },
                                    border = BorderStroke(1.dp, SacredOasisPalette.TealSoft.copy(alpha = 0.65f)),
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                                    modifier = Modifier
                                        .weight(0.85f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("studio_save_pdf_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = null,
                                        tint = SacredOasisPalette.TealSoft,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "حفظ PDF",
                                        color = SacredOasisPalette.TealSoft,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddCityDialog) {
        CitySelectorDialog(
            language = AppLanguage.ARABIC,
            currentCityNameAr = selectedExportCity.nameAr,
            onCitySelected = { pickedCity ->
                selectedExportCity = pickedCity
                onUpdateSettings?.invoke(settings.withAddedSavedCity(pickedCity))
                showAddCityDialog = false
            },
            onDismiss = { showAddCityDialog = false }
        )
    }
}
