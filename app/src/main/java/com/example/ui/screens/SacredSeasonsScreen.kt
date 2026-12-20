package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EventAvailable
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
import androidx.compose.ui.graphics.vector.ImageVector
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.audio.AudioSynthService
import com.example.calculator.PrayerTimeCalculator
import com.example.data.ActiveIslamicSeason
import com.example.data.RamadanDailyGem
import com.example.data.SacredMonthInfo
import com.example.data.SacredSeasonsDatabase
import com.example.data.SacredSeasonsExtendedData
import com.example.model.AlertScreenType
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.DevicePerformanceTier
import com.example.model.PrayerDaySchedule
import com.example.model.PrayerType
import com.example.model.SeasonalDecorationMode
import com.example.model.SoundCategory
import com.example.model.SoundType
import com.example.service.PrayerAlarmScheduler
import com.example.ui.components.DhulHijjahTenDayProgramCard
import com.example.ui.components.LaylatAlQadrNightPlanCard
import com.example.ui.components.QadaWeeklyPlanAndEveRemindersCard
import com.example.ui.components.RamadanHarvestShareCard
import com.example.ui.components.SacredFiqhAndGreetingsSection
import com.example.ui.components.SacredMonthsPosterExportBannerCard
import com.example.ui.components.SacredOasisPalette
import com.example.ui.components.SeasonalHangingOrnamentsCanvas
import com.example.ui.components.ShawwalAndWhiteDaysTrackerCard
import com.example.ui.components.SocialPosterExportStudioDialog
import com.example.ui.components.TaraweehAndLastTenCard
import com.example.ui.components.ZakatFitrAndFidyahCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.CardTheme
import com.example.util.DirectBootStorage
import com.example.util.DuaImageShareHelper
import com.example.util.HapticHelper
import com.example.util.ImsakiyaExportRow
import com.example.util.ImsakiyaImageExporter
import com.example.util.SocialPosterType
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale

enum class SacredSeasonsSubTab(
    val titleAr: String,
    val titleEn: String,
    val icon: ImageVector
) {
    RAMADAN_HUB("رمضان والإمساكية", "Ramadan", Icons.Default.NightsStay),
    SACRED_MONTHS("الأشهر الحرم", "Sacred Months", Icons.Default.AutoAwesome),
    SOUNDS_STUDIO("الأصوات والمنبهات", "Sounds & Alarms", Icons.AutoMirrored.Filled.VolumeUp),
    FASTING_TRACKER("الصيام والقضاء", "Fasting & Qada", Icons.Default.EventAvailable)
}

@Composable
fun SacredSeasonsScreen(
    settings: AppSettings,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    onPlaySound: (SoundType) -> Unit,
    onUpdateSettings: (AppSettings) -> Unit,
    onOpenMushafPage: (Int) -> Unit = {},
    onPreviewSeasonalAlert: (PrayerType, AlertScreenType, SoundType) -> Unit = { _, _, _ -> },
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val isArabic = settings.language == AppLanguage.ARABIC
    var selectedSubTab by remember { mutableStateOf(SacredSeasonsSubTab.RAMADAN_HUB) }

    val zoneId = remember(settings.customTimeZoneId) {
        try {
            ZoneId.of(settings.customTimeZoneId)
        } catch (_: Throwable) {
            ZoneId.systemDefault()
        }
    }

    var currentTime by remember(zoneId) { mutableStateOf(LocalTime.now(zoneId)) }
    LaunchedEffect(zoneId) {
        while (true) {
            currentTime = LocalTime.now(zoneId)
            delay(15_000L)
        }
    }

    val todaySchedule = remember(settings) {
        PrayerTimeCalculator.calculatePrayerTimes(
            date = LocalDate.now(zoneId),
            latitude = settings.customLatitude,
            longitude = settings.customLongitude,
            timeZoneId = settings.customTimeZoneId,
            settings = settings
        )
    }

    val (hijriYear, hijriMonth, hijriDay) = remember(settings.hijriDateOffset) {
        SacredSeasonsDatabase.getCurrentHijriTriple(settings.hijriDateOffset)
    }
    val currentHijriMonthNameAr = SacredSeasonsDatabase.hijriMonthNamesAr.getOrElse(hijriMonth - 1) { "رمضان" }
    val activeSeason = remember(settings.seasonalDecorationMode, settings.hijriDateOffset) {
        SacredSeasonsDatabase.resolveActiveSeason(settings)
    }

    val seasonalPrefs = remember(context) {
        com.example.util.DirectBootStorage.getSharedPreferences(context, "omar_sacred_seasons_prefs")
    }
    val khatmahPrefs = remember(context) {
        com.example.util.DirectBootStorage.getSharedPreferences(context, "khatmah_prefs")
    }
    val mushafPrefs = remember(context) {
        com.example.util.DirectBootStorage.getSharedPreferences(context, "mushaf_prefs")
    }
    val quranPrefs = remember(context) {
        com.example.util.DirectBootStorage.getSharedPreferences(context, "quran_prefs")
    }

    fun readLatestMushafPage(): Int {
        val fromKhatmah = khatmahPrefs.getInt("current_page", 0)
        val fromMushaf = mushafPrefs.getInt("saved_mushaf_page", 0)
        val fromQuran = quranPrefs.getInt("saved_mushaf_page", 0)
        return listOf(fromMushaf, fromKhatmah, fromQuran).firstOrNull { it in 1..604 } ?: 1
    }

    var liveMushafPage by remember { mutableIntStateOf(readLatestMushafPage()) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                liveMushafPage = readLatestMushafPage()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var fastedRamadanDaysCsv by remember {
        mutableStateOf(seasonalPrefs.getString("fasted_ramadan_days_$hijriYear", "") ?: "")
    }
    val fastedRamadanDaysSet = remember(fastedRamadanDaysCsv) {
        fastedRamadanDaysCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }
    var taraweehNightsCsv by remember {
        mutableStateOf(seasonalPrefs.getString("taraweeh_nights_$hijriYear", "") ?: "")
    }
    val taraweehNightsSet = remember(taraweehNightsCsv) {
        taraweehNightsCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }
    var tahajjudNightsCsv by remember {
        mutableStateOf(seasonalPrefs.getString("tahajjud_nights_$hijriYear", "") ?: "")
    }
    val tahajjudNightsSet = remember(tahajjudNightsCsv) {
        tahajjudNightsCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }
    var completedQadrDeedsCsv by remember {
        mutableStateOf(seasonalPrefs.getString("qadr_deeds_$hijriYear", "") ?: "")
    }
    val completedQadrDeedsSet = remember(completedQadrDeedsCsv) {
        completedQadrDeedsCsv.split(",").filter { it.isNotBlank() }.toSet()
    }
    var sadaqahDaysCsv by remember {
        mutableStateOf(seasonalPrefs.getString("sadaqah_days_$hijriYear", "") ?: "")
    }
    val sadaqahDaysSet = remember(sadaqahDaysCsv) {
        sadaqahDaysCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }
    var zakatFamilyMembers by remember {
        mutableIntStateOf(seasonalPrefs.getInt("zakat_family_members", 4))
    }
    var zakatSaValue by remember {
        mutableIntStateOf(seasonalPrefs.getInt("zakat_sa_value", 50))
    }
    var fidyahDaysCount by remember {
        mutableIntStateOf(seasonalPrefs.getInt("fidyah_days", 0))
    }
    var fidyahPerDayCost by remember {
        mutableIntStateOf(seasonalPrefs.getInt("fidyah_per_day", 100))
    }

    val initialUnifiedQada = remember(context) {
        com.example.data.FastingSyncRepository.loadUnifiedQada(context)
    }
    var missedQadaDaysCount by remember {
        mutableIntStateOf(initialUnifiedQada.remainingDays)
    }
    var completedQadaDaysCount by remember {
        mutableIntStateOf(initialUnifiedQada.completedDays)
    }
    var completedSunnahFastsCsv by remember {
        mutableStateOf(seasonalPrefs.getString("completed_sunnah_fasts_$hijriYear", "") ?: "")
    }
    val completedSunnahFastsSet = remember(completedSunnahFastsCsv) {
        completedSunnahFastsCsv.split(",").filter { it.isNotBlank() }.toSet()
    }
    var selectedRamadanGemDay by remember {
        mutableIntStateOf(if (hijriMonth == 9) hijriDay.coerceIn(1, 30) else 1)
    }
    var selectedKhatmahTargetCount by remember {
        mutableIntStateOf(seasonalPrefs.getInt("ramadan_khatmah_target", 1))
    }
    var takbeerTapCount by remember {
        mutableIntStateOf(seasonalPrefs.getInt("dhul_hijjah_takbeer_count", 0))
    }
    var expandedSacredMonthNum by remember {
        mutableIntStateOf(if (hijriMonth in listOf(1, 7, 11, 12)) hijriMonth else 12)
    }
    var fastingFilterSacredOnly by remember { mutableStateOf(false) }

    val currentPosMs by AudioSynthService.currentPositionMs.collectAsState()
    val totalDurMs by AudioSynthService.durationMs.collectAsState()

    fun toggleRamadanDayFasted(day: Int) {
        HapticHelper.vibrateTick(context)
        val mutable = fastedRamadanDaysSet.toMutableSet()
        val nowFasted = if (mutable.contains(day)) {
            mutable.remove(day)
            false
        } else {
            mutable.add(day)
            true
        }
        val csv = mutable.sorted().joinToString(",")
        fastedRamadanDaysCsv = csv
        seasonalPrefs.edit().putString("fasted_ramadan_days_$hijriYear", csv).apply()
        if (hijriMonth == 9 && day == hijriDay) {
            com.example.data.FastingSyncRepository.syncRamadanDayFast(
                context = context,
                hijriYear = hijriYear,
                ramadanDay = day,
                gregorianDate = LocalDate.now(zoneId),
                isFasted = nowFasted
            )
        }
    }

    fun toggleTaraweehNight(night: Int) {
        HapticHelper.vibrateTick(context)
        val mutable = taraweehNightsSet.toMutableSet()
        if (mutable.contains(night)) mutable.remove(night) else mutable.add(night)
        val csv = mutable.sorted().joinToString(",")
        taraweehNightsCsv = csv
        seasonalPrefs.edit().putString("taraweeh_nights_$hijriYear", csv).apply()
    }

    fun toggleTahajjudNight(night: Int) {
        HapticHelper.vibrateTick(context)
        val mutable = tahajjudNightsSet.toMutableSet()
        if (mutable.contains(night)) mutable.remove(night) else mutable.add(night)
        val csv = mutable.sorted().joinToString(",")
        tahajjudNightsCsv = csv
        seasonalPrefs.edit().putString("tahajjud_nights_$hijriYear", csv).apply()
    }

    fun toggleQadrDeed(deedId: String) {
        HapticHelper.vibrateTick(context)
        val mutable = completedQadrDeedsSet.toMutableSet()
        if (mutable.contains(deedId)) mutable.remove(deedId) else mutable.add(deedId)
        val csv = mutable.joinToString(",")
        completedQadrDeedsCsv = csv
        seasonalPrefs.edit().putString("qadr_deeds_$hijriYear", csv).apply()
    }

    fun toggleSadaqahDay(day: Int) {
        HapticHelper.vibrateTick(context)
        val mutable = sadaqahDaysSet.toMutableSet()
        if (mutable.contains(day)) mutable.remove(day) else mutable.add(day)
        val csv = mutable.sorted().joinToString(",")
        sadaqahDaysCsv = csv
        seasonalPrefs.edit().putString("sadaqah_days_$hijriYear", csv).apply()
    }

    fun toggleSunnahOpportunity(id: String) {
        HapticHelper.vibrateTick(context)
        val mutable = completedSunnahFastsSet.toMutableSet()
        if (mutable.contains(id)) mutable.remove(id) else mutable.add(id)
        val csv = mutable.joinToString(",")
        completedSunnahFastsCsv = csv
        seasonalPrefs.edit().putString("completed_sunnah_fasts_$hijriYear", csv).apply()
    }

    val todayLocalDate = remember(zoneId) { LocalDate.now(zoneId) }
    val ramadanStartInfo = remember(todayLocalDate, settings.hijriDateOffset) {
        SacredSeasonsExtendedData.resolveRamadanStartDate(todayLocalDate, settings.hijriDateOffset)
    }
    val whiteDaysBundle = remember(todayLocalDate, settings.hijriDateOffset) {
        SacredSeasonsExtendedData.resolveUpcomingWhiteDays(todayLocalDate, settings.hijriDateOffset)
    }
    val sacredMonthsPosterBundle = remember(todayLocalDate, settings.hijriDateOffset) {
        SacredSeasonsExtendedData.resolveSacredMonthsPosterBundle(todayLocalDate, settings.hijriDateOffset)
    }
    val sharedRamadanImsakiyaRows = remember(settings, ramadanStartInfo.first, isArabic) {
        SacredSeasonsExtendedData.buildHijriMonthImsakiyaRows(
            hijriYear = ramadanStartInfo.first,
            hijriMonth1Based = 9,
            latitude = settings.customLatitude,
            longitude = settings.customLongitude,
            timeZoneId = settings.customTimeZoneId,
            settings = settings,
            isArabic = isArabic
        )
    }
    var posterStudioInitialType by remember { mutableStateOf<SocialPosterType?>(null) }

    var qadrPhasesCsv by remember(hijriYear) {
        mutableStateOf(seasonalPrefs.getString("qadr_phases_$hijriYear", "") ?: "")
    }
    val completedQadrPhasesSet = remember(qadrPhasesCsv) {
        qadrPhasesCsv.split(",").filter { it.isNotBlank() }.toSet()
    }
    var qadrDuaCount by remember(hijriYear) {
        mutableIntStateOf(seasonalPrefs.getInt("qadr_dua_count_$hijriYear", 0))
    }
    var shawwalDaysCsv by remember(hijriYear) {
        mutableStateOf(seasonalPrefs.getString("shawwal_days_$hijriYear", "") ?: "")
    }
    val shawwalDaysSet = remember(shawwalDaysCsv) {
        shawwalDaysCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }
    val whiteDaysPrefKey = "white_days_${whiteDaysBundle.hijriYear}_${whiteDaysBundle.hijriMonth}"
    var whiteDaysCsv by remember(whiteDaysPrefKey) {
        mutableStateOf(seasonalPrefs.getString(whiteDaysPrefKey, "") ?: "")
    }
    val fastedWhiteDaysSet = remember(whiteDaysCsv) {
        whiteDaysCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }
    var dhulHijjahDaysCsv by remember(hijriYear) {
        mutableStateOf(seasonalPrefs.getString("dhul_hijjah_days_$hijriYear", "") ?: "")
    }
    val completedDhulHijjahDaysSet = remember(dhulHijjahDaysCsv) {
        dhulHijjahDaysCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    fun toggleQadrPhase(phaseId: String) {
        HapticHelper.vibrateTick(context)
        val mutable = completedQadrPhasesSet.toMutableSet()
        if (mutable.contains(phaseId)) mutable.remove(phaseId) else mutable.add(phaseId)
        val csv = mutable.joinToString(",")
        qadrPhasesCsv = csv
        seasonalPrefs.edit().putString("qadr_phases_$hijriYear", csv).apply()
    }

    fun toggleShawwalDay(day: Int) {
        HapticHelper.vibrateTick(context)
        val mutable = shawwalDaysSet.toMutableSet()
        if (mutable.contains(day)) mutable.remove(day) else mutable.add(day)
        val csv = mutable.sorted().joinToString(",")
        shawwalDaysCsv = csv
        seasonalPrefs.edit().putString("shawwal_days_$hijriYear", csv).apply()
    }

    fun toggleWhiteDay(day: Int) {
        HapticHelper.vibrateTick(context)
        val mutable = fastedWhiteDaysSet.toMutableSet()
        if (mutable.contains(day)) mutable.remove(day) else mutable.add(day)
        val csv = mutable.sorted().joinToString(",")
        whiteDaysCsv = csv
        seasonalPrefs.edit().putString(whiteDaysPrefKey, csv).apply()
    }

    fun toggleDhulHijjahDay(day: Int) {
        HapticHelper.vibrateTick(context)
        val mutable = completedDhulHijjahDaysSet.toMutableSet()
        if (mutable.contains(day)) mutable.remove(day) else mutable.add(day)
        val csv = mutable.sorted().joinToString(",")
        dhulHijjahDaysCsv = csv
        seasonalPrefs.edit().putString("dhul_hijjah_days_$hijriYear", csv).apply()
    }

    val currentRamadanDayNum = if (hijriMonth == 9) hijriDay.coerceIn(1, 30) else 1

    val liveKhatmahProgress = remember(liveMushafPage, selectedKhatmahTargetCount, currentRamadanDayNum) {
        SacredSeasonsExtendedData.calculateRamadanKhatmahProgress(
            currentMushafPage = liveMushafPage,
            targetKhatmahCount = selectedKhatmahTargetCount,
            ramadanDayNumber = currentRamadanDayNum
        )
    }
    val ramadanHarvestSummary = remember(
        ramadanStartInfo.first,
        fastedRamadanDaysSet.size,
        taraweehNightsSet.size,
        tahajjudNightsSet.size,
        liveKhatmahProgress.completionPercent,
        sadaqahDaysSet.size,
        qadrDuaCount
    ) {
        SacredSeasonsExtendedData.computeRamadanHarvest(
            hijriYear = ramadanStartInfo.first,
            fastedDays = fastedRamadanDaysSet.size,
            taraweehNights = taraweehNightsSet.size,
            tahajjudNights = tahajjudNightsSet.size,
            khatmahPercent = liveKhatmahProgress.completionPercent,
            sadaqahDays = sadaqahDaysSet.size,
            qadrCounterCount = qadrDuaCount
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SacredOasisPalette.BgTop, SacredOasisPalette.BgMid, SacredOasisPalette.BgBottom)
                )
            )
    ) {
        // 1. Decorated Royal Top Header with Rounded Bottom & Clean Icon Tabs
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(SacredOasisPalette.HeaderTop, SacredOasisPalette.HeaderBottom)
                    )
                )
        ) {
            SeasonalHangingOrnamentsCanvas(
                season = if (activeSeason != ActiveIslamicSeason.NONE) activeSeason else ActiveIslamicSeason.RAMADAN,
                isLiteMode = settings.devicePerformanceTier == DevicePerformanceTier.WEAK
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 14.dp, start = 14.dp, end = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .testTag("sacred_seasons_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isArabic) "رجوع" else "Back",
                            tint = GoldAccentLight
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isArabic) "واحة رمضان والأشهر الحرم" else "Ramadan & Sacred Months",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isArabic) {
                                "$hijriDay $currentHijriMonthNameAr $hijriYear هـ • ${
                                    when {
                                        hijriMonth == 9 -> "شهر رمضان المبارك"
                                        hijriMonth in listOf(1, 7, 11, 12) -> "شهرٌ حرام مبارك"
                                        else -> "الزينة: ${settings.seasonalDecorationMode.titleAr}"
                                    }
                                }"
                            } else {
                                "Hijri: $hijriDay $currentHijriMonthNameAr $hijriYear AH"
                            },
                            color = GoldAccentLight.copy(alpha = 0.9f),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Social Poster Export Studio Quick Button
                        IconButton(
                            onClick = {
                                HapticHelper.vibrateTick(context)
                                posterStudioInitialType = if (selectedSubTab == SacredSeasonsSubTab.SACRED_MONTHS) {
                                    SocialPosterType.SACRED_MONTHS
                                } else {
                                    SocialPosterType.RAMADAN_IMSAKIYA
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(GoldAccent.copy(alpha = 0.22f))
                                .testTag("header_export_poster_studio_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = if (isArabic) "تصدير إمساكية رمضان والأشهر الحرم كصورة" else "Export Poster",
                                tint = GoldAccentLight,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        // Quick Preview of Seasonal Alert Screen
                        IconButton(
                            onClick = {
                                val isRamadanPreview = activeSeason == ActiveIslamicSeason.RAMADAN ||
                                    selectedSubTab == SacredSeasonsSubTab.RAMADAN_HUB
                                val previewPrayer = if (isRamadanPreview) PrayerType.MAGHRIB else PrayerType.FAJR
                                val previewSound = if (isRamadanPreview) {
                                    SoundType.IFTAR_CANNON
                                } else {
                                    settings.resolveAthanSoundForPrayer(PrayerType.FAJR)
                                }
                                onPreviewSeasonalAlert(previewPrayer, AlertScreenType.ATHAN, previewSound)
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(GoldAccent.copy(alpha = 0.14f))
                                .testTag("preview_seasonal_alert_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = if (isArabic) "معاينة شاشة الأذان الموسمية" else "Preview Seasonal Alert",
                                tint = GoldAccentLight,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                // 4 Crisp Sub-Tabs with Material Icons & Calm Active Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SacredSeasonsSubTab.entries.forEach { tab ->
                        val isSelected = selectedSubTab == tab
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) GoldAccent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
                            border = BorderStroke(
                                if (isSelected) 1.2.dp else 0.8.dp,
                                if (isSelected) GoldAccent else GoldAccent.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    HapticHelper.vibrateTick(context)
                                    selectedSubTab = tab
                                }
                                .testTag("sacred_subtab_${tab.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = null,
                                    tint = if (isSelected) GoldAccentLight else Color.White.copy(alpha = 0.72f),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = if (isArabic) tab.titleAr else tab.titleEn,
                                    color = if (isSelected) GoldAccentLight else Color.White.copy(alpha = 0.88f),
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Seekable Mini Audio Player (Visible cleanly ONLY when playing!)
        AnimatedVisibility(
            visible = isAudioPlaying && currentlyPlayingSound != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            currentlyPlayingSound?.let { activeSound ->
                SeasonalMiniAudioPlayerCard(
                    sound = activeSound,
                    positionMs = currentPosMs,
                    durationMs = totalDurMs,
                    isArabic = isArabic,
                    onSeek = { frac -> AudioSynthService.seekToFraction(frac) },
                    onStop = { onPlaySound(activeSound) }
                )
            }
        }

        // 2. Main Clean Scrollable Content per Sub-Tab
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selectedSubTab) {
                SacredSeasonsSubTab.RAMADAN_HUB -> {
                    // 1. Live Iftar & Suhoor Hero Card with Progress Bar, Quick Triggers & Iftar Dua Shortcut
                    item(key = "ramadan_hero") {
                        RamadanIftarSuhoorHeroCard(
                            schedule = todaySchedule,
                            currentTime = currentTime,
                            settings = settings,
                            isArabic = isArabic,
                            isAudioPlaying = isAudioPlaying,
                            currentlyPlayingSound = currentlyPlayingSound,
                            onPlaySound = onPlaySound,
                            onCopyText = { text ->
                                clipboard.setText(AnnotatedString(text))
                                Toast.makeText(context, "تم نسخ دعاء الإفطار", Toast.LENGTH_SHORT).show()
                            },
                            onShareCard = { title, text, source ->
                                DuaImageShareHelper.shareDuaAsImage(
                                    context = context,
                                    title = title,
                                    arabicText = text,
                                    sourceOrVirtue = source,
                                    theme = CardTheme.MIDNIGHT_BLUE
                                )
                            }
                        )
                    }

                    // 2. Unified Compact "زاد رمضان اليومي" Switcher Card (Duas • 30-Day Gems • Live Synced Khatmah)
                    item(key = "ramadan_daily_suite") {
                        UnifiedRamadanDailySuiteCard(
                            selectedGemDay = selectedRamadanGemDay,
                            onSelectGemDay = { selectedRamadanGemDay = it },
                            targetKhatmahCount = selectedKhatmahTargetCount,
                            onSelectKhatmahCount = { count ->
                                selectedKhatmahTargetCount = count
                                seasonalPrefs.edit().putInt("ramadan_khatmah_target", count).apply()
                            },
                            liveMushafPage = liveMushafPage,
                            currentRamadanDay = currentRamadanDayNum,
                            onCopyText = { text ->
                                clipboard.setText(AnnotatedString(text))
                                Toast.makeText(context, "تم نسخ الدعاء", Toast.LENGTH_SHORT).show()
                            },
                            onShareCard = { title, text, source ->
                                DuaImageShareHelper.shareDuaAsImage(
                                    context = context,
                                    title = title,
                                    arabicText = text,
                                    sourceOrVirtue = source,
                                    theme = CardTheme.MIDNIGHT_BLUE
                                )
                            },
                            onOpenMushafPage = onOpenMushafPage
                        )
                    }

                    // 3. Taraweeh, Tahajjud & Last-10 Odd Nights Interactive Tracker
                    item(key = "taraweeh_last_ten") {
                        TaraweehAndLastTenCard(
                            currentRamadanDay = currentRamadanDayNum,
                            taraweehNightsSet = taraweehNightsSet,
                            tahajjudNightsSet = tahajjudNightsSet,
                            completedQadrDeedsSet = completedQadrDeedsSet,
                            onToggleTaraweehNight = { toggleTaraweehNight(it) },
                            onToggleTahajjudNight = { toggleTahajjudNight(it) },
                            onToggleQadrDeed = { toggleQadrDeed(it) },
                            onCopyText = { text ->
                                clipboard.setText(AnnotatedString(text))
                                Toast.makeText(context, "تم نسخ الدعاء", Toast.LENGTH_SHORT).show()
                            },
                            onShareCard = { title, text, source ->
                                DuaImageShareHelper.shareDuaAsImage(
                                    context = context,
                                    title = title,
                                    arabicText = text,
                                    sourceOrVirtue = source,
                                    theme = CardTheme.MIDNIGHT_BLUE
                                )
                            }
                        )
                    }

                    // 3b. Laylat al-Qadr Night Revival Timeline & Dua Counter
                    item(key = "laylat_qadr_night_plan") {
                        LaylatAlQadrNightPlanCard(
                            completedPhasesSet = completedQadrPhasesSet,
                            qadrDuaCount = qadrDuaCount,
                            onTogglePhase = { toggleQadrPhase(it) },
                            onIncrementQadrDua = {
                                HapticHelper.vibrateTick(context)
                                qadrDuaCount += 1
                                seasonalPrefs.edit().putInt("qadr_dua_count_$hijriYear", qadrDuaCount).apply()
                            },
                            onResetQadrDua = {
                                qadrDuaCount = 0
                                seasonalPrefs.edit().putInt("qadr_dua_count_$hijriYear", 0).apply()
                            }
                        )
                    }

                    // 4. Collapsible, Filterable & Shareable 30-Day Interactive Imsakiya (Hijri + Gregorian)
                    item(key = "ramadan_imsakiya") {
                        Ramadan30DayImsakiyaCard(
                            settings = settings,
                            ramadanHijriYear = ramadanStartInfo.first,
                            ramadanStartGregorian = ramadanStartInfo.second,
                            imsakiyaRows = sharedRamadanImsakiyaRows,
                            currentRamadanDay = currentRamadanDayNum,
                            fastedDaysSet = fastedRamadanDaysSet,
                            onToggleDayFasted = { toggleRamadanDayFasted(it) },
                            onUpdateImsakMinutes = { mins ->
                                HapticHelper.vibrateTick(context)
                                onUpdateSettings(settings.copy(imsakMinutesBeforeFajr = mins))
                            },
                            onOpenExportStudio = {
                                HapticHelper.vibrateTick(context)
                                posterStudioInitialType = SocialPosterType.RAMADAN_IMSAKIYA
                            },
                            onSaveImsakiya = { exportRows ->
                                ImsakiyaImageExporter.saveImsakiyaToGallery(
                                    context = context,
                                    cityNameAr = settings.customCityNameAr,
                                    hijriYear = ramadanStartInfo.first,
                                    imsakOffsetMinutes = settings.imsakMinutesBeforeFajr,
                                    rows = exportRows
                                )
                            }
                        )
                    }

                    // 5. Zakat al-Fitr, Fidyah & Daily Ramadan Sadaqah Calculator
                    item(key = "zakat_fidyah_sadaqah") {
                        ZakatFitrAndFidyahCard(
                            settings = settings,
                            familyMembers = zakatFamilyMembers,
                            saValuePerPerson = zakatSaValue,
                            fidyahDays = fidyahDaysCount,
                            fidyahPerDay = fidyahPerDayCost,
                            sadaqahDaysSet = sadaqahDaysSet,
                            currentRamadanDay = currentRamadanDayNum,
                            onUpdateFamilyMembers = { v ->
                                zakatFamilyMembers = v
                                seasonalPrefs.edit().putInt("zakat_family_members", v).apply()
                            },
                            onUpdateSaValue = { v ->
                                zakatSaValue = v
                                seasonalPrefs.edit().putInt("zakat_sa_value", v).apply()
                            },
                            onUpdateFidyahDays = { v ->
                                fidyahDaysCount = v
                                seasonalPrefs.edit().putInt("fidyah_days", v).apply()
                            },
                            onUpdateFidyahPerDay = { v ->
                                fidyahPerDayCost = v
                                seasonalPrefs.edit().putInt("fidyah_per_day", v).apply()
                            },
                            onToggleSadaqahDay = { toggleSadaqahDay(it) },
                            onToggleZakatReminder = { enabled ->
                                onUpdateSettings(settings.copy(isZakatFitrReminderEnabled = enabled))
                            }
                        )
                    }

                    // 6. Ramadan Harvest Shareable Achievement Card
                    item(key = "ramadan_harvest_card") {
                        RamadanHarvestShareCard(
                            harvest = ramadanHarvestSummary,
                            onShareHarvestImage = { title, body, footer ->
                                DuaImageShareHelper.shareDuaAsImage(
                                    context = context,
                                    title = title,
                                    arabicText = body,
                                    sourceOrVirtue = footer,
                                    theme = CardTheme.MIDNIGHT_BLUE
                                )
                            },
                            onSaveHarvestImage = { title, body, footer ->
                                val bmp = DuaImageShareHelper.generateDuaCardBitmap(
                                    context = context,
                                    title = title,
                                    arabicText = body,
                                    sourceOrVirtue = footer,
                                    theme = CardTheme.MIDNIGHT_BLUE
                                )
                                val saved = DuaImageShareHelper.saveDuaCardToGallery(context, bmp)
                                bmp.recycle()
                                Toast.makeText(
                                    context,
                                    if (saved) "تم حفظ بطاقة حصاد رمضان في المعرض ✓" else "تعذّر حفظ البطاقة",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }
                }

                SacredSeasonsSubTab.SACRED_MONTHS -> {
                    // 1. Upcoming Hijri Sacred Milestones Countdown Strip
                    item(key = "sacred_milestones") {
                        UpcomingSacredMilestonesCard(
                            hijriOffsetDays = settings.hijriDateOffset,
                            isArabic = isArabic
                        )
                    }

                    // 1b. Export Sacred Months Calendar & Milestones Poster for Social Media
                    item(key = "sacred_months_poster_export_banner") {
                        SacredMonthsPosterExportBannerCard(
                            hijriYear = sacredMonthsPosterBundle.hijriYear,
                            onOpenExportStudio = {
                                HapticHelper.vibrateTick(context)
                                posterStudioInitialType = SocialPosterType.SACRED_MONTHS
                            },
                            onQuickShareStory = {
                                HapticHelper.vibrateTick(context)
                                ImsakiyaImageExporter.shareSacredMonthsPoster(
                                    context = context,
                                    cityNameAr = settings.customCityNameAr,
                                    bundle = sacredMonthsPosterBundle
                                )
                            }
                        )
                    }

                    // 2. Interactive Sacred Months Sequence Selector
                    item(key = "sacred_sequence_bar") {
                        SacredMonthsSequenceHeaderCard(
                            currentHijriMonth = hijriMonth,
                            selectedMonth = expandedSacredMonthNum,
                            onSelectMonth = { expandedSacredMonthNum = it }
                        )
                    }

                    // 3. Dhul-Hijjah & Interactive Takbeerat Counter Hub
                    item(key = "dhul_hijjah_hub") {
                        DhulHijjahTenDaysHubCard(
                            takbeerCount = takbeerTapCount,
                            onIncrementTakbeer = {
                                HapticHelper.vibrateTick(context)
                                takbeerTapCount += 1
                                seasonalPrefs.edit().putInt("dhul_hijjah_takbeer_count", takbeerTapCount).apply()
                            },
                            onResetTakbeer = {
                                takbeerTapCount = 0
                                seasonalPrefs.edit().putInt("dhul_hijjah_takbeer_count", 0).apply()
                            },
                            isAudioPlaying = isAudioPlaying,
                            currentlyPlayingSound = currentlyPlayingSound,
                            onPlaySound = onPlaySound
                        )
                    }

                    // 3b. Dhul-Hijjah 10-Day Interactive Program, Arafah Golden Hours & Udhiyah Quick Rules
                    item(key = "dhul_hijjah_ten_day_program") {
                        val asrTime = todaySchedule.prayers.find { it.type == PrayerType.ASR }?.time ?: LocalTime.of(15, 30)
                        val maghribTime = todaySchedule.prayers.find { it.type == PrayerType.MAGHRIB }?.time ?: LocalTime.of(18, 15)
                        DhulHijjahTenDayProgramCard(
                            completedDaysSet = completedDhulHijjahDaysSet,
                            asrTime = asrTime,
                            maghribTime = maghribTime,
                            currentTime = currentTime,
                            onToggleDay = { toggleDhulHijjahDay(it) },
                            onCopyText = { text ->
                                clipboard.setText(AnnotatedString(text))
                                Toast.makeText(context, "تم نسخ الدعاء", Toast.LENGTH_SHORT).show()
                            },
                            onShareTextCard = { title, body, source ->
                                DuaImageShareHelper.shareDuaAsImage(
                                    context = context,
                                    title = title,
                                    arabicText = body,
                                    sourceOrVirtue = source,
                                    theme = CardTheme.MIDNIGHT_BLUE
                                )
                            }
                        )
                    }

                    // 4. Single Reactive Detail Card for Selected Sacred Month
                    val selectedMonthInfo = SacredSeasonsDatabase.SACRED_MONTHS.find {
                        it.hijriMonthNumber == expandedSacredMonthNum
                    } ?: SacredSeasonsDatabase.SACRED_MONTHS.first()

                    item(key = "selected_sacred_month_${selectedMonthInfo.hijriMonthNumber}") {
                        SacredMonthDetailCard(
                            info = selectedMonthInfo,
                            isCurrentHijriMonth = hijriMonth == selectedMonthInfo.hijriMonthNumber,
                            isExpanded = true,
                            onToggleExpand = {},
                            isAudioPlaying = isAudioPlaying,
                            currentlyPlayingSound = currentlyPlayingSound,
                            onPlaySound = onPlaySound,
                            onShareMonthVirtue = {
                                DuaImageShareHelper.shareDuaAsImage(
                                    context = context,
                                    title = "شهر ${selectedMonthInfo.nameAr} الحرام • ${selectedMonthInfo.titleBadgeAr}",
                                    arabicText = "${selectedMonthInfo.quranicVerseAr}\n\n${selectedMonthInfo.hadithVirtueAr}",
                                    sourceOrVirtue = "أهم أيام الصيام: ${selectedMonthInfo.keyFastingDaysAr}",
                                    theme = CardTheme.MIDNIGHT_BLUE
                                )
                            }
                        )
                    }

                    // 5. Ready-to-Share Seasonal Greeting Cards & Concise Authentic Fiqh Q&A Cards
                    item(key = "sacred_fiqh_and_greetings") {
                        SacredFiqhAndGreetingsSection(
                            onCopyText = { text ->
                                clipboard.setText(AnnotatedString(text))
                                Toast.makeText(context, "تم النسخ ✓", Toast.LENGTH_SHORT).show()
                            },
                            onShareGreetingCard = { tpl ->
                                DuaImageShareHelper.shareDuaAsImage(
                                    context = context,
                                    title = tpl.titleAr,
                                    arabicText = tpl.bodyAr,
                                    sourceOrVirtue = tpl.footerAr,
                                    theme = CardTheme.MIDNIGHT_BLUE
                                )
                            },
                            onSaveGreetingCard = { tpl ->
                                val bmp = DuaImageShareHelper.generateDuaCardBitmap(
                                    context = context,
                                    title = tpl.titleAr,
                                    arabicText = tpl.bodyAr,
                                    sourceOrVirtue = tpl.footerAr,
                                    theme = CardTheme.MIDNIGHT_BLUE
                                )
                                val saved = DuaImageShareHelper.saveDuaCardToGallery(context, bmp)
                                Toast.makeText(
                                    context,
                                    if (saved) "تم حفظ البطاقة في المعرض ✓" else "تعذر حفظ البطاقة",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }
                }

                SacredSeasonsSubTab.SOUNDS_STUDIO -> {
                    // 1. Seasonal Sounds Studio & Suhoor Sound Assigner
                    item(key = "seasonal_sounds_studio") {
                        SeasonalSoundsStudioCard(
                            settings = settings,
                            isArabic = isArabic,
                            isAudioPlaying = isAudioPlaying,
                            currentlyPlayingSound = currentlyPlayingSound,
                            onPlaySound = onPlaySound,
                            onAssignSuhoorSound = { chosen ->
                                HapticHelper.vibrateTick(context)
                                onUpdateSettings(settings.copy(suhoorAlarmSound = chosen))
                                Toast.makeText(
                                    context,
                                    "تم تعيين «${chosen.titleAr}» صوتاً لمنبه السحور",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onPreviewSoundOnScreen = { sound ->
                                val screenType = if (sound == SoundType.SUHOOR_MESAHARATY || sound == SoundType.ALERT_PRE_FAJR) {
                                    AlertScreenType.QIYAM_ALARM
                                } else {
                                    AlertScreenType.ATHAN
                                }
                                val pType = if (sound == SoundType.IFTAR_CANNON) PrayerType.MAGHRIB else PrayerType.FAJR
                                onPreviewSeasonalAlert(pType, screenType, sound)
                            }
                        )
                    }

                    // 2. Seasonal Alarms Config (Iftar Cannon + Suhoor + Precautionary Imsak + Sacred Fasting Alerts)
                    item(key = "seasonal_alarms_settings") {
                        SeasonalAlarmsSettingsCard(
                            settings = settings,
                            onUpdateSettings = onUpdateSettings
                        )
                    }

                    // 3. App & Adhan Screen Seasonal Theme Switcher
                    item(key = "seasonal_decoration_switcher") {
                        SeasonalDecorationThemeStudioCard(
                            settings = settings,
                            onUpdateMode = { mode ->
                                HapticHelper.vibrateTick(context)
                                onUpdateSettings(settings.copy(seasonalDecorationMode = mode))
                            },
                            onPreviewScreen = {
                                val isDhulHijjahMode = settings.seasonalDecorationMode == SeasonalDecorationMode.ALWAYS_DHUL_HIJJAH
                                val pType = if (isDhulHijjahMode) PrayerType.FAJR else PrayerType.MAGHRIB
                                val sType = if (isDhulHijjahMode) {
                                    settings.resolveAthanSoundForPrayer(PrayerType.FAJR)
                                } else {
                                    SoundType.IFTAR_CANNON
                                }
                                onPreviewSeasonalAlert(pType, AlertScreenType.ATHAN, sType)
                            }
                        )
                    }
                }

                SacredSeasonsSubTab.FASTING_TRACKER -> {
                    // 1. Ramadan & Qada Tracker Summary
                    item(key = "qada_tracker") {
                        RamadanAndQadaTrackerCard(
                            fastedRamadanDaysCount = fastedRamadanDaysSet.size,
                            missedQadaDays = missedQadaDaysCount,
                            completedQadaDays = completedQadaDaysCount,
                            completedSunnahCount = completedSunnahFastsSet.size,
                            onUpdateMissedQada = { newVal ->
                                val coerced = newVal.coerceIn(0, 60)
                                missedQadaDaysCount = coerced
                                com.example.data.FastingSyncRepository.saveUnifiedQada(
                                    context = context,
                                    remainingDays = coerced,
                                    completedDays = completedQadaDaysCount
                                )
                                PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)
                            },
                            onRecordCompletedQadaDay = {
                                if (missedQadaDaysCount > 0) {
                                    missedQadaDaysCount -= 1
                                    completedQadaDaysCount += 1
                                    com.example.data.FastingSyncRepository.saveUnifiedQada(
                                        context = context,
                                        remainingDays = missedQadaDaysCount,
                                        completedDays = completedQadaDaysCount
                                    )
                                    PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)
                                    Toast.makeText(context, "تقبل الله صيام القضاء! تم تحديث السجل", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    }

                    // 2. Weekly Qada Repayment Plan & Eve-of-Fasting Evening Reminders
                    item(key = "qada_plan_eve_reminders") {
                        QadaWeeklyPlanAndEveRemindersCard(
                            settings = settings,
                            remainingQadaDays = missedQadaDaysCount,
                            today = todayLocalDate,
                            onUpdateSettings = onUpdateSettings
                        )
                    }

                    // 2b. Six of Shawwal & Monthly Upcoming White Days Tracker
                    item(key = "shawwal_white_days_tracker") {
                        ShawwalAndWhiteDaysTrackerCard(
                            ramadanFastedCount = fastedRamadanDaysSet.size,
                            shawwalDaysSet = shawwalDaysSet,
                            whiteDaysBundle = whiteDaysBundle,
                            fastedWhiteDaysSet = fastedWhiteDaysSet,
                            onToggleShawwalDay = { toggleShawwalDay(it) },
                            onToggleWhiteDay = { toggleWhiteDay(it) }
                        )
                    }

                    // 3. Filter Bar for Prophetic Fasting Opportunities
                    item(key = "fasting_filter_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "صيام النوافل والسنن",
                                color = GoldAccentLight,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(false to "الكل", true to "الأشهر الحرم").forEach { (sacredOnly, label) ->
                                    val selected = fastingFilterSacredOnly == sacredOnly
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) GoldAccent else Color.White.copy(alpha = 0.08f),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(50))
                                            .clickable { fastingFilterSacredOnly = sacredOnly }
                                    ) {
                                        Text(
                                            text = label,
                                            color = if (selected) SacredOasisPalette.OnGold else Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val displayedOpportunities = if (fastingFilterSacredOnly) {
                        SacredSeasonsDatabase.FASTING_OPPORTUNITIES.filter { it.isSacredMonthSpecial }
                    } else {
                        SacredSeasonsDatabase.FASTING_OPPORTUNITIES
                    }

                    items(displayedOpportunities, key = { it.id }) { item ->
                        val isCompleted = completedSunnahFastsSet.contains(item.id)
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCompleted) SacredOasisPalette.CardHighlight else SacredOasisPalette.CardSurface
                            ),
                            border = BorderStroke(
                                if (isCompleted) 1.3.dp else 1.dp,
                                if (isCompleted) GoldAccent else GoldAccent.copy(alpha = 0.28f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { toggleSunnahOpportunity(item.id) }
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
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = GoldAccent.copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = item.categoryBadgeAr,
                                            color = GoldAccentLight,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (isCompleted) "تم الصيام بفضل الله" else "سجّل صيامك",
                                            color = if (isCompleted) GoldAccentLight else Color.White.copy(alpha = 0.72f),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Icon(
                                            imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (isCompleted) GoldAccent else Color.White.copy(alpha = 0.5f),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = item.titleAr,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.5.sp
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = null,
                                        tint = GoldAccentLight,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "الموعد: ${item.dateDescriptionAr}",
                                        color = GoldAccentLight,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Text(
                                    text = item.virtueAr,
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 14.5.sp,
                                    lineHeight = 22.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    posterStudioInitialType?.let { initialType ->
        SocialPosterExportStudioDialog(
            initialType = initialType,
            cityNameAr = settings.customCityNameAr,
            ramadanHijriYear = ramadanStartInfo.first,
            imsakOffsetMinutes = settings.imsakMinutesBeforeFajr,
            ramadanRows = sharedRamadanImsakiyaRows,
            sacredMonthsBundle = sacredMonthsPosterBundle,
            onDismiss = { posterStudioInitialType = null },
            settings = settings,
            onUpdateSettings = onUpdateSettings
        )
    }
}


