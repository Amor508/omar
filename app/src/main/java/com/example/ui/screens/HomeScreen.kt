package com.example.ui.screens

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import com.example.util.HapticHelper
import java.time.DayOfWeek
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HourlyDhikrDatabase
import com.example.model.AppLanguage
import com.example.model.AppSettings
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.SwapHoriz
import com.example.model.PrayerDaySchedule
import com.example.model.PrayerTime
import com.example.model.PrayerType
import com.example.model.SinglePrayerSetting
import com.example.model.SoundType
import com.example.ui.components.PrayerCustomizationDialog
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.ui.theme.LocalAppBrandPalette
import com.example.util.DuaImageShareHelper
import com.example.widget.OmarFullScheduleWidget
import com.example.widget.OmarNextPrayerWidget
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField

@Composable
fun HomeScreen(
    schedule: PrayerDaySchedule?,
    selectedDate: LocalDate,
    settings: AppSettings,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    onSelectDate: (LocalDate) -> Unit,
    onToggleAthanSound: (SoundType) -> Unit,
    onUpdatePrayerSetting: (PrayerType, SinglePrayerSetting) -> Unit = { _, _ -> },
    onOpenPrayerOverlay: () -> Unit = {},
    onNavigateSettings: () -> Unit = {},
    onNavigateQibla: () -> Unit = {},
    onNavigateAudio: () -> Unit = {},
    onNavigateAzkar: () -> Unit = {},
    onNavigatePostPrayerAzkar: () -> Unit = {},
    onNavigateSurahKahf: () -> Unit = {},
    onNavigateWorship: () -> Unit = {},
    onNavigateMushafMedina: () -> Unit = {},
    onNavigateNaturalFontQuran: () -> Unit = {},
    onNavigateTasbih: () -> Unit = {},
    onNavigateKhatmah: () -> Unit = {},
    onNavigateSacredSeasons: () -> Unit = {},
    onNavigateQuranMemorizer: () -> Unit = {},
    onUpdateSettings: (AppSettings) -> Unit = {},
    onOpenMenu: () -> Unit = {},
    onOpenCitySelector: () -> Unit = {},
    onToggleLanguage: () -> Unit = {},
    onToggleTheme: () -> Unit = {},
    onOpenAdminPanel: () -> Unit = {},
    listState: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState()
) {
    val isArabic = settings.language == AppLanguage.ARABIC
    val appContext = LocalContext.current
    val adminScope = rememberCoroutineScope()

    var selectedPrayerForCustomization by remember { mutableStateOf<PrayerType?>(null) }
    var isHijriDateMode by remember { mutableStateOf(true) }
    var showGlobalSearchDialog by remember { mutableStateOf(false) }
    var showShareableQuotesGallery by remember { mutableStateOf(false) }
    var quoteCardToShareAsImage by remember { mutableStateOf<com.example.data.SpiritualQuoteCard?>(null) }
    var showAppShareDialog by remember { mutableStateOf(false) }

    // Quick Tasbih Counter state in card
    var quickTasbihCount by remember { mutableIntStateOf(0) }

    if (schedule == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = GoldAccent)
        }
        return
    }

    val zoneId = remember(settings.customTimeZoneId) {
        try {
            java.time.ZoneId.of(settings.customTimeZoneId)
        } catch (e: Exception) {
            java.time.ZoneId.systemDefault()
        }
    }

    // Minute-resolution clock at root so HomeScreen & LazyColumn do NOT recompose every second
    var currentMinuteTime by remember(zoneId) {
        mutableStateOf(LocalTime.now(zoneId).withSecond(0).withNano(0))
    }
    LaunchedEffect(zoneId) {
        while (true) {
            val nowMin = LocalTime.now(zoneId).withSecond(0).withNano(0)
            if (nowMin != currentMinuteTime) {
                currentMinuteTime = nowMin
            }
            delay(15_000L)
        }
    }

    var focusedPrayerType by remember { mutableStateOf<PrayerType?>(null) }

    val context = LocalContext.current
    val settingsDataStore = remember { com.example.data.SettingsDataStore(context) }
    val cardOrder = remember(settings) {
        val rawOrder = settingsDataStore.getHomeCardOrder()
        // Upgrade legacy default order so Daily Faith Challenge ("azkar") appears right after Prayer & Smart Companion
        val normalized = if (rawOrder == "prayer,quran,azkar,tasbih") "prayer,azkar,quran,tasbih" else rawOrder
        normalized.split(",")
    }

    var isReliabilityBannerDismissed by remember { mutableStateOf(false) }
    var canScheduleExactAlarms by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? android.app.AlarmManager
                alarmManager?.canScheduleExactAlarms() ?: true
            } else {
                true
            }
        )
    }
    var isIgnoringBatteryOptimizations by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val powerManager = context.getSystemService(Context.POWER_SERVICE) as? android.os.PowerManager
                powerManager?.isIgnoringBatteryOptimizations(context.packageName) ?: true
            } else {
                true
            }
        )
    }

    var fullScreenIntentAllowed by remember {
        mutableStateOf(
            com.example.service.NotificationOrchestrator.inspectAlertHealth(context).fullScreenIntentAllowed
        )
    }

    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? android.app.AlarmManager
            val exactState = alarmManager?.canScheduleExactAlarms() ?: true
            if (exactState != canScheduleExactAlarms) {
                canScheduleExactAlarms = exactState
                if (exactState) {
                    com.example.service.PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)
                }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as? android.os.PowerManager
            isIgnoringBatteryOptimizations = powerManager?.isIgnoringBatteryOptimizations(context.packageName) ?: true
        }
        fullScreenIntentAllowed = com.example.service.NotificationOrchestrator.inspectAlertHealth(context).fullScreenIntentAllowed
    }

    val showReliabilityBanner = !isReliabilityBannerDismissed &&
        (!canScheduleExactAlarms || !isIgnoringBatteryOptimizations || !fullScreenIntentAllowed)
    val activeHomeSeason = remember(settings.seasonalDecorationMode, settings.hijriDateOffset, settings.autoRamadanModeEnabled) {
        com.example.data.SacredSeasonsDatabase.resolveActiveSeason(settings)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 1. CLEAN TOP HEADER BANNER (Clock + City + Global Search + Settings)
        DarkTopHeaderBar(
            currentTime = currentMinuteTime,
            settings = settings,
            isArabic = isArabic,
            onOpenSettings = onNavigateSettings,
            selectedDate = selectedDate,
            gregorianDateStr = schedule.dateString,
            hijriDateStr = schedule.hijriDateString,
            isHijriMode = isHijriDateMode,
            onToggleHijriMode = { isHijriDateMode = !isHijriDateMode },
            onPreviousDay = { onSelectDate(selectedDate.minusDays(1)) },
            onToday = { onSelectDate(LocalDate.now()) },
            onNextDay = { onSelectDate(selectedDate.plusDays(1)) },
            onOpenCitySelector = onOpenCitySelector,
            onOpenGlobalSearch = { showGlobalSearchDialog = true }
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            val isExpandedLayout = maxWidth >= 840.dp
            val isFriday = selectedDate.dayOfWeek == DayOfWeek.FRIDAY
            val fastingPrefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "fasting_mode_prefs") }
            val fastingDateKey = remember(selectedDate) { selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE) }
            val isRecommendedOrActiveFastingDay = remember(selectedDate, settings.hijriDateOffset) {
                val manualFasting = fastingPrefs.getBoolean("${fastingDateKey}_fasting", false)
                if (manualFasting) true else try {
                    val (_, hMonth, hDay) = com.example.calculator.HijriCalendarHelper.getHijriTripleOneBased(
                        selectedDate,
                        settings.hijriDateOffset
                    )
                    val isRamadan = hMonth == 9
                    val isWhiteDay = hDay in 13..15
                    val isMonThu = selectedDate.dayOfWeek == DayOfWeek.MONDAY || selectedDate.dayOfWeek == DayOfWeek.THURSDAY
                    val isArafah = hMonth == 12 && hDay == 9
                    val isAshura = hMonth == 1 && (hDay == 9 || hDay == 10)
                    isRamadan || isWhiteDay || isMonThu || isArafah || isAshura
                } catch (_: Throwable) {
                    false
                }
            }

            if (isExpandedLayout) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1.05f),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp)
                    ) {
                        if (showReliabilityBanner) {
                            item {
                                com.example.ui.components.DeepSleepFourPointsBanner(
                                    isArabic = isArabic,
                                    onDismissSession = { isReliabilityBannerDismissed = true }
                                )
                            }
                        }

                        item(key = "home_card_prayer_wide") {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                MainPrayerCountdownCard(
                                    selectedDate = selectedDate,
                                    zoneId = zoneId,
                                    schedule = schedule,
                                    isArabic = isArabic,
                                    isFriday = isFriday,
                                    settings = settings,
                                    isAudioPlaying = isAudioPlaying,
                                    currentlyPlayingSound = currentlyPlayingSound,
                                    onToggleAthanSound = onToggleAthanSound,
                                    onCustomizePrayer = { prayerType ->
                                        if (prayerType != PrayerType.SUNRISE) {
                                            selectedPrayerForCustomization = prayerType
                                        }
                                    },
                                    focusedPrayerType = focusedPrayerType,
                                    onSelectPrayerForCountdown = { prayerType ->
                                        focusedPrayerType = prayerType
                                    },
                                    onResetToNextPrayer = {
                                        focusedPrayerType = null
                                    }
                                )

                                if (activeHomeSeason != com.example.data.ActiveIslamicSeason.NONE) {
                                    com.example.ui.components.SeasonalHomeBannerCard(
                                        settings = settings,
                                        schedule = schedule,
                                        currentTime = currentMinuteTime,
                                        isArabic = isArabic,
                                        isAudioPlaying = isAudioPlaying,
                                        currentlyPlayingSound = currentlyPlayingSound,
                                        onPlaySeasonalSound = { soundType ->
                                            onToggleAthanSound(soundType)
                                        },
                                        onUpdateDecorationMode = { newMode ->
                                            onUpdateSettings(settings.copy(seasonalDecorationMode = newMode))
                                        },
                                        onOpenSacredSeasonsTab = onNavigateSacredSeasons
                                    )
                                }

                                SmartTimeAwareCompanionBar(
                                    currentTime = currentMinuteTime,
                                    isArabic = isArabic,
                                    isDarkTheme = settings.isDarkTheme,
                                    settings = settings,
                                    isFriday = isFriday,
                                    onNavigateMushafMedina = onNavigateMushafMedina,
                                    onNavigateAzkar = onNavigateAzkar,
                                    onNavigatePostPrayerAzkar = onNavigatePostPrayerAzkar,
                                    onNavigateSurahKahf = onNavigateSurahKahf,
                                    onNavigateQuranMemorizer = onNavigateQuranMemorizer,
                                    onNavigateQibla = onNavigateQibla,
                                    onNavigateTasbih = onNavigateTasbih
                                )
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(0.95f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp)
                    ) {
                        item(key = "home_card_azkar_wide") {
                            DailyPrayerTrackerHomeCard(
                                selectedDate = selectedDate,
                                schedule = schedule,
                                isArabic = isArabic,
                                isDarkTheme = settings.isDarkTheme,
                                onNavigateWorshipStats = onNavigateWorship
                            )
                        }

                        if (isFriday && settings.autoFridayModeEnabled) {
                            item(key = "home_card_friday_wide") {
                                com.example.ui.components.InteractiveFridaySunnahCard(
                                    selectedDate = selectedDate,
                                    schedule = schedule,
                                    currentTime = currentMinuteTime,
                                    isArabic = isArabic,
                                    onReadSurahKahf = onNavigateSurahKahf
                                )
                            }
                        }

                        if (settings.isFastingDaysReminderEnabled && isRecommendedOrActiveFastingDay) {
                            item(key = "home_card_fasting_wide") {
                                com.example.ui.components.SmartFastingAndIftarCard(
                                    selectedDate = selectedDate,
                                    schedule = schedule,
                                    currentTime = currentMinuteTime,
                                    hijriOffset = settings.hijriDateOffset,
                                    isArabic = isArabic
                                )
                            }
                        }

                        item(key = "home_card_ayah_wide") {
                            AyahOfTheDayCardWidget(
                                modifier = Modifier.fillMaxWidth(),
                                isArabic = isArabic,
                                isDarkTheme = settings.isDarkTheme,
                                onOpenQuotesGallery = { showShareableQuotesGallery = true }
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(6.dp)) }

                    if (showReliabilityBanner) {
                        item {
                            com.example.ui.components.DeepSleepFourPointsBanner(
                                isArabic = isArabic,
                                onDismissSession = { isReliabilityBannerDismissed = true }
                            )
                        }
                    }

                    cardOrder.forEach { cardId ->
                        when (cardId) {
                            "prayer" -> item(key = "home_card_prayer") {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    MainPrayerCountdownCard(
                                        selectedDate = selectedDate,
                                        zoneId = zoneId,
                                        schedule = schedule,
                                        isArabic = isArabic,
                                        isFriday = isFriday,
                                        settings = settings,
                                        isAudioPlaying = isAudioPlaying,
                                        currentlyPlayingSound = currentlyPlayingSound,
                                        onToggleAthanSound = onToggleAthanSound,
                                        onCustomizePrayer = { prayerType ->
                                            if (prayerType != PrayerType.SUNRISE) {
                                                selectedPrayerForCustomization = prayerType
                                            }
                                        },
                                        focusedPrayerType = focusedPrayerType,
                                        onSelectPrayerForCountdown = { prayerType ->
                                            focusedPrayerType = prayerType
                                        },
                                        onResetToNextPrayer = {
                                            focusedPrayerType = null
                                        }
                                    )

                                    if (activeHomeSeason != com.example.data.ActiveIslamicSeason.NONE) {
                                        com.example.ui.components.SeasonalHomeBannerCard(
                                            settings = settings,
                                            schedule = schedule,
                                            currentTime = currentMinuteTime,
                                            isArabic = isArabic,
                                            isAudioPlaying = isAudioPlaying,
                                            currentlyPlayingSound = currentlyPlayingSound,
                                            onPlaySeasonalSound = { soundType ->
                                                onToggleAthanSound(soundType)
                                            },
                                            onUpdateDecorationMode = { newMode ->
                                                onUpdateSettings(settings.copy(seasonalDecorationMode = newMode))
                                            },
                                            onOpenSacredSeasonsTab = onNavigateSacredSeasons
                                        )
                                    }

                                    SmartTimeAwareCompanionBar(
                                        currentTime = currentMinuteTime,
                                        isArabic = isArabic,
                                        isDarkTheme = settings.isDarkTheme,
                                        settings = settings,
                                        isFriday = isFriday,
                                        onNavigateMushafMedina = onNavigateMushafMedina,
                                        onNavigateAzkar = onNavigateAzkar,
                                        onNavigatePostPrayerAzkar = onNavigatePostPrayerAzkar,
                                        onNavigateSurahKahf = onNavigateSurahKahf,
                                        onNavigateQuranMemorizer = onNavigateQuranMemorizer,
                                        onNavigateQibla = onNavigateQibla,
                                        onNavigateTasbih = onNavigateTasbih
                                    )
                                }
                            }
                            "azkar" -> item(key = "home_card_azkar") {
                                DailyPrayerTrackerHomeCard(
                                    selectedDate = selectedDate,
                                    schedule = schedule,
                                    isArabic = isArabic,
                                    isDarkTheme = settings.isDarkTheme,
                                    onNavigateWorshipStats = onNavigateWorship
                                )
                            }
                            "tasbih" -> item(key = "home_card_tasbih") {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    if (isFriday && settings.autoFridayModeEnabled) {
                                        com.example.ui.components.InteractiveFridaySunnahCard(
                                            selectedDate = selectedDate,
                                            schedule = schedule,
                                            currentTime = currentMinuteTime,
                                            isArabic = isArabic,
                                            onReadSurahKahf = onNavigateSurahKahf
                                        )
                                    }

                                    if (settings.isFastingDaysReminderEnabled && isRecommendedOrActiveFastingDay) {
                                        com.example.ui.components.SmartFastingAndIftarCard(
                                            selectedDate = selectedDate,
                                            schedule = schedule,
                                            currentTime = currentMinuteTime,
                                            hijriOffset = settings.hijriDateOffset,
                                            isArabic = isArabic
                                        )
                                    }

                                    AyahOfTheDayCardWidget(
                                        modifier = Modifier.fillMaxWidth(),
                                        isArabic = isArabic,
                                        isDarkTheme = settings.isDarkTheme,
                                        onOpenQuotesGallery = { showShareableQuotesGallery = true }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        }
    }

    // Modal Dialog to Customize Individual Prayer Azan, Iqama, Pre-Adhan & Immediate Pre-Adhan
    selectedPrayerForCustomization?.let { prayerType ->
        val currentPSetting = settings.getSettingForPrayer(prayerType)
        PrayerCustomizationDialog(
            prayerType = prayerType,
            currentSetting = currentPSetting,
            isArabic = isArabic,
            isAudioPlaying = isAudioPlaying,
            currentlyPlayingSound = currentlyPlayingSound,
            onPlayPreview = onToggleAthanSound,
            onSaveSetting = { updated ->
                onUpdatePrayerSetting(prayerType, updated)
                selectedPrayerForCustomization = null
            },
            onApplyToAllPrayers = { updated ->
                var merged = settings
                listOf(PrayerType.FAJR, PrayerType.DHUHR, PrayerType.ASR, PrayerType.MAGHRIB, PrayerType.ISHA).forEach { target ->
                    val existing = merged.getSettingForPrayer(target)
                    val adapted = if (target == prayerType) {
                        updated
                    } else if (target == PrayerType.FAJR || prayerType == PrayerType.FAJR) {
                        updated.copy(
                            prayerType = target,
                            selectedAthanSound = existing.selectedAthanSound,
                            athanPoolCsv = existing.athanPoolCsv
                        )
                    } else {
                        updated.copy(prayerType = target)
                    }
                    merged = merged.updateSettingForPrayer(target, adapted)
                }
                onUpdateSettings(merged)
                com.example.service.PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                Toast.makeText(
                    context,
                    if (isArabic) "تم تطبيق إعدادات الصوت على جميع الصلوات" else "Applied sound settings to all prayers",
                    Toast.LENGTH_SHORT
                ).show()
                selectedPrayerForCustomization = null
            },
            appSettings = settings,
            onUpdateAppSettings = { merged ->
                onUpdateSettings(merged)
                com.example.service.PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                selectedPrayerForCustomization = null
            },
            onDismiss = { selectedPrayerForCustomization = null }
        )
    }

    // Global Islamic Search Dialog (Verses, Hadiths, Quotes, Azkar & 99 Names of Allah)
    if (showGlobalSearchDialog) {
        com.example.ui.components.GlobalIslamicSearchDialog(
            isArabic = isArabic,
            onDismiss = { showGlobalSearchDialog = false }
        )
    }

    // 220+ Shareable Quotes, Verses & Hadiths Gallery Dialog
    if (showShareableQuotesGallery) {
        com.example.ui.components.SpiritualQuotesGalleryDialog(
            isArabic = isArabic,
            isDark = settings.isDarkTheme,
            onDismiss = { showShareableQuotesGallery = false },
            onShareAsImage = { card ->
                quoteCardToShareAsImage = card
            }
        )
    }

    // Card Image Share Studio Dialog
    quoteCardToShareAsImage?.let { card ->
        com.example.ui.components.DuaCardShareDialog(
            title = "${card.iconEmoji} ${card.titleAr}",
            arabicText = "«${card.quoteAr}»\n\n${card.holyTextAr}",
            sourceOrVirtue = card.referenceAr,
            isArabic = isArabic,
            onDismiss = { quoteCardToShareAsImage = null }
        )
    }

    // Upgraded App Share Dialog (Sadaqah Jariyah)
    if (showAppShareDialog) {
        com.example.ui.components.AppShareDialog(
            isArabic = isArabic,
            downloadUrl = com.example.util.AppShareHelper.DEFAULT_DOWNLOAD_URL,
            onDismiss = { showAppShareDialog = false }
        )
    }
}

/**
 * Modern Islamic Section Header with Gold Accent & clean typography
 */
@Composable
fun HomeSectionHeader(
    title: String,
    subtitle: String? = null,
    iconEmoji: String? = null,
    icon: ImageVector? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(GoldAccent)
            )
            Spacer(modifier = Modifier.width(8.dp))
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            } else if (iconEmoji != null) {
                Text(text = iconEmoji, fontSize = 15.sp)
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 15.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (subtitle != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Smart Time-Aware Companion Bar (رفيقك اليومي الذكي حسب الوقت + استكمال المصحف)
 * Adapts automatically to Morning, Midday, Evening, and Night while showing live saved Mushaf page.
 */
@Composable
fun SmartTimeAwareCompanionBar(
    currentTime: LocalTime,
    isArabic: Boolean,
    isDarkTheme: Boolean = false,
    settings: AppSettings = AppSettings(),
    isFriday: Boolean = false,
    onNavigateMushafMedina: () -> Unit,
    onNavigateAzkar: () -> Unit,
    onNavigatePostPrayerAzkar: () -> Unit,
    onNavigateSurahKahf: () -> Unit = {},
    onNavigateQuranMemorizer: () -> Unit = {},
    onNavigateQibla: () -> Unit = {},
    onNavigateTasbih: () -> Unit
) {
    val context = LocalContext.current
    val bookmarkRepo = remember { com.example.data.BookmarkRepository.getInstance(context) }
    val savedMushafPage by bookmarkRepo.lastMushafPage.collectAsState()

    val hour = currentTime.hour
    val activeSeason = remember(settings.seasonalDecorationMode, settings.hijriDateOffset, settings.autoRamadanModeEnabled) {
        com.example.data.SacredSeasonsDatabase.resolveActiveSeason(settings)
    }
    val fridayActive = isFriday && settings.autoFridayModeEnabled
    val isRamadanActive = activeSeason == com.example.data.ActiveIslamicSeason.RAMADAN

    val dueReviewCount = remember(hour) {
        try {
            val memPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "quran_memorizer_prefs")
            val keys = memPrefs.getStringSet("memorized_ayahs", emptySet()) ?: emptySet()
            com.example.util.HifzVoiceAndReviewHelper.countDueSurahs(context, keys)
        } catch (_: Throwable) {
            0
        }
    }

    val timeCompanion = remember(hour, fridayActive, isRamadanActive, isArabic) {
        when {
            hour in 4..7 -> Triple(
                if (isArabic) "أذكار الصباح وسنة الفجر" else "Morning Adhkar & Sunnah",
                if (isArabic) "ركعتا الفجر خير من الدنيا" else "2 Fajr Sunnah Rak'ahs",
                Icons.Default.WbSunny
            )
            hour in 8..11 && fridayActive -> Triple(
                if (isArabic) "جمعة مباركة والكهف" else "Friday Sunnah & Al-Kahf",
                if (isArabic) "التبكير وسورة الكهف" else "Read Al-Kahf today",
                Icons.Default.MenuBook
            )
            hour in 8..11 -> Triple(
                if (isArabic) "صلاة الضحى ووردك" else "Duha Prayer & Adhkar",
                if (isArabic) "أذكار الصباح • صلاة الأوابين" else "Duha Sunnah • Morning",
                Icons.Default.WbSunny
            )
            hour in 12..14 && fridayActive -> Triple(
                if (isArabic) "سورة الكهف والصلاة ﷺ" else "Al-Kahf & Salawat",
                if (isArabic) "أكثر من الصلاة على النبي ﷺ" else "Friday Jumu'ah blessing",
                Icons.Default.Mosque
            )
            hour in 12..14 -> Triple(
                if (isArabic) "رواتب الظهر والأذكار" else "Dhuhr Rawatib & Adhkar",
                if (isArabic) "٤ قبل الظهر و٢ بعدها" else "4 before + 2 after Dhuhr",
                Icons.Default.Mosque
            )
            hour in 15..19 && fridayActive -> Triple(
                if (isArabic) "ساعة الإجابة والمساء" else "Friday Hour & Evening",
                if (isArabic) "ادعُ الله قبل المغرب" else "Last hour before Maghrib",
                Icons.Default.WbTwilight
            )
            hour in 15..19 && isRamadanActive -> Triple(
                if (isArabic) "أذكار المساء وقُبيل الإفطار" else "Evening & Pre-Iftar Dua",
                if (isArabic) "دعوة الصائم لا تُرد" else "Evening Adhkar • Iftar",
                Icons.Default.WbTwilight
            )
            hour in 15..19 -> Triple(
                if (isArabic) "أذكار المساء والرواتب" else "Evening Adhkar & Sunnah",
                if (isArabic) "١٢ ركعة يبنِ الله لك بيتاً" else "12 Daily Sunnah Rak'ahs",
                Icons.Default.WbTwilight
            )
            else -> Triple(
                if (isArabic) "الوتر وسورة الملك والنوم" else "Witr, Al-Mulk & Sleep",
                if (isArabic) "الرواتب • أذكار النوم والقيام" else "Night Witr & Al-Mulk",
                Icons.Default.NightsStay
            )
        }
    }

    val onCompanionClick = {
        HapticHelper.vibrateTick(context)
        when {
            fridayActive && hour in 8..14 -> onNavigateSurahKahf()
            hour in 12..14 -> onNavigatePostPrayerAzkar()
            hour in 4..19 -> onNavigateAzkar()
            else -> onNavigateTasbih()
        }
    }

    val cardBg = MaterialTheme.colorScheme.surface
    val cardBorder = if (isDarkTheme) GoldAccent.copy(alpha = 0.28f) else Color(0xFFD0E0EE)
    val accentTint = if (isDarkTheme) GoldAccentLight else EmeraldPrimary

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: Two Harmonious Compact Companion Capsules (Time-Aware Adhkar + Resume Mushaf)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = onCompanionClick,
                shape = RoundedCornerShape(16.dp),
                color = cardBg,
                border = BorderStroke(1.dp, cardBorder),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 58.dp)
                    .testTag("home_companion_wird")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(accentTint.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = timeCompanion.third,
                            contentDescription = timeCompanion.first,
                            tint = accentTint,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = timeCompanion.first,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = timeCompanion.second,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Surface(
                onClick = {
                    HapticHelper.vibrateTick(context)
                    onNavigateMushafMedina()
                },
                shape = RoundedCornerShape(16.dp),
                color = cardBg,
                border = BorderStroke(1.dp, cardBorder),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 58.dp)
                    .testTag("home_companion_mushaf")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoStories,
                            contentDescription = if (isArabic) "المصحف الشريف" else "Mushaf",
                            tint = if (isDarkTheme) GoldAccentLight else Color(0xFF8C6D15),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "أكمل مصحفك" else "Resume Mushaf",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isArabic) "صفحة $savedMushafPage" else "Page $savedMushafPage",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = accentTint,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Row 2: Slim Quick Utility Strip (Qibla + Tasbih + optional Hifz Due Badge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = {
                    HapticHelper.vibrateTick(context)
                    onNavigateQibla()
                },
                shape = RoundedCornerShape(14.dp),
                color = cardBg,
                border = BorderStroke(0.8.dp, cardBorder),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("home_quick_qibla")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CompassCalibration,
                        contentDescription = if (isArabic) "اتجاه القبلة" else "Qibla",
                        tint = accentTint,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "اتجاه القبلة" else "Qibla",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.5.sp
                        ),
                        maxLines = 1
                    )
                }
            }

            Surface(
                onClick = {
                    HapticHelper.vibrateTick(context)
                    onNavigateTasbih()
                },
                shape = RoundedCornerShape(14.dp),
                color = cardBg,
                border = BorderStroke(0.8.dp, cardBorder),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("home_quick_tasbih")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = if (isArabic) "السبحة الإلكترونية" else "Tasbih",
                        tint = if (isDarkTheme) GoldAccentLight else Color(0xFF8C6D15),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "السبحة اليومية" else "Daily Tasbih",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.5.sp
                        ),
                        maxLines = 1
                    )
                }
            }
        }

        if (dueReviewCount > 0) {
            Surface(
                onClick = {
                    HapticHelper.vibrateTick(context)
                    onNavigateQuranMemorizer()
                },
                shape = RoundedCornerShape(12.dp),
                color = GoldAccent.copy(alpha = if (isDarkTheme) 0.16f else 0.12f),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("home_hifz_due_reviews_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isArabic) {
                                "لديك $dueReviewCount سورة مستحقة للمراجعة في مُحفّظ القرآن"
                            } else {
                                "$dueReviewCount memorized surahs due for Hifz review"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) GoldAccentLight else Color(0xFF785A0E)
                        )
                    }
                    Text(
                        text = if (isArabic) "راجع الآن" else "Review",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldAccent
                    )
                }
            }
        }
    }
}

/**
 * Streamlined Top Header Bar (Clock + City + Clean Actions + Unified Date Capsule)
 */
@Composable
fun DarkTopHeaderBar(
    currentTime: LocalTime,
    settings: AppSettings,
    isArabic: Boolean,
    onOpenSettings: () -> Unit,
    selectedDate: LocalDate,
    gregorianDateStr: String,
    hijriDateStr: String,
    isHijriMode: Boolean,
    onToggleHijriMode: () -> Unit,
    onPreviousDay: () -> Unit,
    onToday: () -> Unit,
    onNextDay: () -> Unit,
    onOpenCitySelector: () -> Unit = {},
    onOpenGlobalSearch: () -> Unit = {}
) {
    val context = LocalContext.current
    val brand = LocalAppBrandPalette.current
    val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a")
    val formattedClock = currentTime.format(timeFormatter)
    val cityName = if (isArabic) settings.customCityNameAr else settings.customCityNameEn
    val isToday = selectedDate.isEqual(LocalDate.now())
    val primaryDate = if (isHijriMode) hijriDateStr else gregorianDateStr
    val secondaryDate = if (isHijriMode) gregorianDateStr else hijriDateStr

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        brand.headerTop,
                        brand.headerBottom
                    )
                )
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: Clock & Location + Clean Search & Settings Icons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = formattedClock,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontSize = 21.sp
                    ),
                    maxLines = 1
                )

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(18.dp)
                        .background(GoldAccent.copy(alpha = 0.45f))
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenCitySelector() }
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = if (isArabic) "تغيير المدينة" else "Change City",
                        tint = GoldAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = cityName,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color.White.copy(alpha = 0.95f),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = GoldAccentLight.copy(alpha = 0.8f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onOpenGlobalSearch,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_header_search_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.11f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = if (isArabic) "بحث شامل في الآيات والأذكار والأسماء" else "Global Islamic Search",
                            tint = GoldAccentLight,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_header_settings_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.11f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = if (isArabic) "الإعدادات" else "Settings",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // Row 2: Unified Date Capsule (Arrows + Tap-to-Toggle Hijri/Gregorian + Contextual Today Pill)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White.copy(alpha = 0.09f),
            border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.30f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPreviousDay,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = if (isArabic) Icons.Default.ChevronRight else Icons.Default.ChevronLeft,
                        contentDescription = if (isArabic) "اليوم السابق" else "Previous Day",
                        tint = GoldAccentLight,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            HapticHelper.vibrateTick(context)
                            onToggleHijriMode()
                        }
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isHijriMode) Icons.Default.NightsStay else Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = primaryDate,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = if (isArabic) "تبديل التاريخ الهجري والميلادي" else "Toggle Hijri/Gregorian",
                            tint = GoldAccent.copy(alpha = 0.85f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = secondaryDate,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldAccentLight.copy(alpha = 0.85f),
                            fontSize = 10.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                AnimatedVisibility(visible = !isToday) {
                    Surface(
                        onClick = {
                            HapticHelper.vibrateTick(context)
                            onToday()
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = GoldAccent.copy(alpha = 0.24f),
                        border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.7f)),
                        modifier = Modifier.padding(end = 2.dp)
                    ) {
                        Text(
                            text = if (isArabic) "اليوم" else "Today",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 10.5.sp
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onNextDay,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = if (isArabic) Icons.Default.ChevronLeft else Icons.Default.ChevronRight,
                        contentDescription = if (isArabic) "اليوم التالي" else "Next Day",
                        tint = GoldAccentLight,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }
    }
}

/**
 * Main Prayer Card with Countdown & Horizontal 6-Prayer Row (Accurate real-time countdown)
 */
@Composable
fun MainPrayerCountdownCard(
    selectedDate: LocalDate,
    zoneId: java.time.ZoneId,
    schedule: PrayerDaySchedule,
    isArabic: Boolean,
    isFriday: Boolean = false,
    settings: AppSettings,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    onToggleAthanSound: (SoundType) -> Unit,
    onCustomizePrayer: (PrayerType) -> Unit,
    focusedPrayerType: PrayerType? = null,
    onSelectPrayerForCountdown: (PrayerType) -> Unit = {},
    onResetToNextPrayer: () -> Unit = {}
) {
    val context = LocalContext.current

    // Isolated 1-second live countdown inside MainPrayerCountdownCard so only this card recomposes per second
    var currentTime by remember(zoneId) { mutableStateOf(LocalTime.now(zoneId)) }
    LaunchedEffect(zoneId) {
        while (true) {
            currentTime = LocalTime.now(zoneId)
            delay(1000L)
        }
    }

    val nextPrayer = remember(currentTime, schedule.prayers, selectedDate, zoneId) {
        val isToday = selectedDate.isEqual(LocalDate.now(zoneId))
        if (isToday) {
            schedule.prayers.find { !currentTime.isAfter(it.time) } ?: schedule.prayers.first()
        } else {
            schedule.prayers.first()
        }
    }

    val isAutoNext = focusedPrayerType == null || focusedPrayerType == nextPrayer.type
    val targetPrayer = if (isAutoNext) nextPrayer else (schedule.prayers.find { it.type == focusedPrayerType } ?: nextPrayer)

    val duration = Duration.between(currentTime, targetPrayer.time)
    val totalSecs = if (duration.isNegative) duration.seconds + 86400 else duration.seconds
    val hours = totalSecs / 3600
    val mins = (totalSecs % 3600) / 60
    val secs = totalSecs % 60
    val countdownStr = String.format("%02d:%02d:%02d", hours, mins, secs)

    val isTargetPassed = currentTime.isAfter(targetPrayer.time)

    val prayerName = if (targetPrayer.type == PrayerType.DHUHR && isFriday) {
        if (isArabic) "صلاة الجمعة" else "Jumu'ah Prayer"
    } else {
        if (isArabic) targetPrayer.type.nameAr else targetPrayer.type.nameEn
    }

    val glowAlpha = 0.45f

    val gradientColors = remember(targetPrayer.type, settings.isDarkTheme) {
        if (settings.isDarkTheme) {
            when (targetPrayer.type) {
                PrayerType.FAJR -> listOf(Color(0xFF091B36), Color(0xFF14425E))
                PrayerType.SUNRISE -> listOf(Color(0xFF1E224A), Color(0xFF5D3A3C))
                PrayerType.DHUHR -> listOf(Color(0xFF0B2440), Color(0xFF165169))
                PrayerType.ASR -> listOf(Color(0xFF122746), Color(0xFF234D6E))
                PrayerType.MAGHRIB -> listOf(Color(0xFF28193B), Color(0xFF5C2B4D))
                PrayerType.ISHA -> listOf(Color(0xFF071226), Color(0xFF132645))
            }
        } else {
            when (targetPrayer.type) {
                PrayerType.FAJR -> listOf(Color(0xFFE7F2FB), Color(0xFFD5ECF3))
                PrayerType.SUNRISE -> listOf(Color(0xFFFFF6E8), Color(0xFFF9E6DA))
                PrayerType.DHUHR -> listOf(Color(0xFFE5F2F8), Color(0xFFD0E9F2))
                PrayerType.ASR -> listOf(Color(0xFFEBF4FA), Color(0xFFDCECF5))
                PrayerType.MAGHRIB -> listOf(Color(0xFFF6EFFB), Color(0xFFEDE0F3))
                PrayerType.ISHA -> listOf(Color(0xFFEBF0F7), Color(0xFFD9E4F0))
            }
        }
    }

    val cardTextColor = if (settings.isDarkTheme) com.example.ui.theme.DarkTextPrimary else com.example.ui.theme.LightTextPrimary
    val cardSubTextColor = if (settings.isDarkTheme) com.example.ui.theme.DarkTextSecondary else com.example.ui.theme.LightTextSecondary

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.2.dp, GoldAccent.copy(alpha = glowAlpha), RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(gradientColors))
                .padding(15.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Row: Title, Target Prayer, & Mosque Icon Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val remainingPrefix = if (isAutoNext) {
                        if (targetPrayer.type == PrayerType.SUNRISE) {
                            if (isArabic) "المتبقي لشروق الشمس" else "Remaining until Sunrise"
                        } else {
                            if (isArabic) "الصلاة القادمة: $prayerName" else "Next Prayer: $prayerName"
                        }
                    } else {
                        if (isArabic) "العد التنازلي: $prayerName" else "Countdown: $prayerName"
                    }
                    Text(
                        text = remainingPrefix,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = cardTextColor,
                            fontSize = 16.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isArabic) "في تمام الساعة ${targetPrayer.getFormattedTime(false, true)}" else "At ${targetPrayer.getFormattedTime(false, false)}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = cardSubTextColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )

                    if (!isAutoNext) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            onClick = {
                                HapticHelper.vibrateTick(context)
                                onResetToNextPrayer()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = GoldAccent.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f)),
                            modifier = Modifier.testTag("reset_next_prayer_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isArabic) "العودة للصلاة القادمة" else "Back to Next Prayer",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (settings.isDarkTheme) Color.White else Color(0xFF0B2340)
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(GoldAccent.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Mosque,
                        contentDescription = if (isArabic) "المسجد" else "Mosque",
                        tint = if (settings.isDarkTheme) GoldAccent else EmeraldPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Slim Digital Countdown Digits (Hours : Minutes : Seconds)
            val parts = countdownStr.split(":")
            val hStr = parts.getOrNull(0) ?: "00"
            val mStr = parts.getOrNull(1) ?: "00"
            val sStr = parts.getOrNull(2) ?: "00"

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    CountdownTimeCapsule(
                        value = hStr,
                        unitLabel = if (isArabic) "ساعة" else "Hours",
                        isDarkTheme = settings.isDarkTheme
                    )
                    Text(
                        text = ":",
                        color = if (settings.isDarkTheme) GoldAccentLight else Color(0xFF8C6D15),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp)
                    )
                    CountdownTimeCapsule(
                        value = mStr,
                        unitLabel = if (isArabic) "دقيقة" else "Minutes",
                        isDarkTheme = settings.isDarkTheme
                    )
                    Text(
                        text = ":",
                        color = if (settings.isDarkTheme) GoldAccentLight else Color(0xFF8C6D15),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp)
                    )
                    CountdownTimeCapsule(
                        value = sStr,
                        unitLabel = if (isArabic) "ثانية" else "Seconds",
                        isDarkTheme = settings.isDarkTheme
                    )
                }
            }

            if (isTargetPassed) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF59E0B))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "حان وقتها اليوم • العد التنازلي لغد" else "Passed today • Counting for tomorrow",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = if (settings.isDarkTheme) GoldAccentLight else Color(0xFF0E4A66),
                            fontSize = 11.sp
                        )
                    )
                }
            }

            // Interval Progress Indicator
            val prayerProgress = remember(schedule.prayers, targetPrayer, currentTime) {
                calculatePrayerIntervalProgress(schedule.prayers, targetPrayer, currentTime)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "الوقت المنقضي" else "Elapsed Time",
                        fontSize = 10.5.sp,
                        color = cardSubTextColor,
                        fontWeight = FontWeight.SemiBold
                    )
                    val remainingPercent = ((1f - prayerProgress) * 100).toInt()
                    Text(
                        text = if (isArabic) "متبقي $remainingPercent%" else "$remainingPercent% remaining",
                        fontSize = 10.5.sp,
                        color = if (settings.isDarkTheme) GoldAccentLight else Color(0xFF0E4A66),
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { prayerProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = GoldAccent,
                    trackColor = if (settings.isDarkTheme) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2 Calm Primary Action Pills (Athan Preview + Customize Selected Prayer)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val subtleActionBorder = if (settings.isDarkTheme) GoldAccent.copy(alpha = 0.35f) else Color(0xFFD0E0EE)
                Surface(
                    onClick = {
                        val sound = settings.resolveAthanSoundForPrayer(targetPrayer.type)
                            .takeIf { it != SoundType.MUTE }
                            ?: if (targetPrayer.type == PrayerType.FAJR) SoundType.ATHAN_FAJR else SoundType.ATHAN_MAKKAH
                        onToggleAthanSound(sound)
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isAudioPlaying) GoldAccent else if (settings.isDarkTheme) Color(0xFF0F2238) else Color.White.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, subtleActionBorder),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("prayer_card_play_athan")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isAudioPlaying) Icons.Default.Stop else Icons.Default.VolumeUp,
                            contentDescription = if (isArabic) "تشغيل الأذان" else "Play Athan",
                            tint = if (isAudioPlaying) Color(0xFF0B2340) else if (settings.isDarkTheme) GoldAccentLight else EmeraldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isAudioPlaying) {
                                if (isArabic) "إيقاف الأذان" else "Stop Athan"
                            } else {
                                if (isArabic) "سماع الأذان" else "Athan Preview"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isAudioPlaying) Color(0xFF0B2340) else if (settings.isDarkTheme) Color.White else Color(0xFF091729),
                                fontSize = 12.sp
                            ),
                            maxLines = 1
                        )
                    }
                }

                val canCustomizeTarget = targetPrayer.type != PrayerType.SUNRISE
                Surface(
                    onClick = {
                        if (canCustomizeTarget) {
                            onCustomizePrayer(targetPrayer.type)
                        } else {
                            Toast.makeText(
                                context,
                                if (isArabic) "وقت الشروق للعرض فقط ولا يرفع له أذان" else "Sunrise time has no Adhan alert",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (settings.isDarkTheme) Color(0xFF0F2238) else Color.White.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, subtleActionBorder),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("prayer_card_customize")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = if (isArabic) "تخصيص تنبيه الصلاة" else "Customize Prayer",
                            tint = if (canCustomizeTarget) {
                                if (settings.isDarkTheme) GoldAccentLight else Color(0xFF0E4A66)
                            } else {
                                cardSubTextColor.copy(alpha = 0.55f)
                            },
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "تخصيص التنبيه" else "Customize Alert",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (canCustomizeTarget) {
                                    if (settings.isDarkTheme) Color.White else Color(0xFF091729)
                                } else {
                                    cardSubTextColor.copy(alpha = 0.7f)
                                },
                                fontSize = 12.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Upgraded Luxury 3x2 Prayer Schedule Grid (2 Rows x 3 Columns)
            val prayerRows = remember(schedule.prayers) {
                schedule.prayers.chunked(3)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prayer_schedule_3x2_grid"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                prayerRows.forEach { rowPrayers ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowPrayers.forEach { prayer ->
                            val isNextUpcoming = prayer.type == nextPrayer.type
                            val isFocused = prayer.type == targetPrayer.type
                            val isPassed = currentTime.isAfter(prayer.time) && selectedDate.isEqual(LocalDate.now(zoneId))
                            val pName = if (prayer.type == PrayerType.DHUHR && isFriday) {
                                if (isArabic) "الجمعة" else "Jumu'ah"
                            } else {
                                if (isArabic) prayer.type.nameAr else prayer.type.nameEn
                            }
                            val pTime = prayer.getFormattedTime(is24Hour = false, isArabic = isArabic)

                            val diff = Duration.between(currentTime, prayer.time)
                            val remSecs = if (diff.isNegative) diff.seconds + 86400 else diff.seconds
                            val remH = remSecs / 3600
                            val remM = (remSecs % 3600) / 60
                            val activeRemainingText = if (isNextUpcoming || (isFocused && !isAutoNext)) {
                                if (isArabic) "بعد ${remH}س ${remM}د" else "in ${remH}h ${remM}m"
                            } else {
                                null
                            }

                            PrayerScheduleGridTile3x2(
                                modifier = Modifier.weight(1f),
                                prayerType = prayer.type,
                                name = pName,
                                time = pTime,
                                isArabic = isArabic,
                                isNext = isNextUpcoming,
                                isFocused = isFocused && !isAutoNext,
                                isPassed = isPassed,
                                isDarkTheme = settings.isDarkTheme,
                                activeRemainingText = activeRemainingText,
                                onSelect = {
                                    HapticHelper.vibrateTick(context)
                                    onSelectPrayerForCountdown(prayer.type)
                                },
                                onCustomize = if (prayer.type != PrayerType.SUNRISE) {
                                    {
                                        HapticHelper.vibrateTick(context)
                                        onCustomizePrayer(prayer.type)
                                    }
                                } else null
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerScheduleGridTile3x2(
    modifier: Modifier = Modifier,
    prayerType: PrayerType,
    name: String,
    time: String,
    isArabic: Boolean,
    isNext: Boolean,
    isFocused: Boolean,
    isPassed: Boolean,
    isDarkTheme: Boolean,
    activeRemainingText: String?,
    onSelect: () -> Unit,
    onCustomize: (() -> Unit)?
) {
    val isHighlighted = isNext || isFocused
    val prayerEmoji = when (prayerType) {
        PrayerType.FAJR -> "🌅"
        PrayerType.SUNRISE -> "☀️"
        PrayerType.DHUHR -> "🕌"
        PrayerType.ASR -> "🌤️"
        PrayerType.MAGHRIB -> "🌇"
        PrayerType.ISHA -> "🌙"
    }

    val tileBrush = when {
        isNext -> Brush.verticalGradient(
            if (isDarkTheme) listOf(Color(0xFF154E63), Color(0xFF0B2942))
            else listOf(Color(0xFF10445B), Color(0xFF09253C))
        )
        isFocused -> Brush.verticalGradient(
            if (isDarkTheme) listOf(Color(0xFF2D2414), Color(0xFF1A150B))
            else listOf(Color(0xFFFFF8E6), Color(0xFFFCEFC7))
        )
        else -> Brush.verticalGradient(
            if (isDarkTheme) listOf(Color(0xFF0E2036).copy(alpha = 0.92f), Color(0xFF081526).copy(alpha = 0.92f))
            else listOf(Color.White.copy(alpha = 0.96f), Color(0xFFF1F6FA).copy(alpha = 0.96f))
        )
    }

    val borderStroke = when {
        isNext -> BorderStroke(1.6.dp, GoldAccent)
        isFocused -> BorderStroke(1.3.dp, GoldAccent.copy(alpha = 0.8f))
        else -> BorderStroke(
            0.9.dp,
            if (isDarkTheme) GoldAccent.copy(alpha = 0.24f) else Color(0xFFD0E0EE)
        )
    }

    val nameColor = when {
        isNext -> GoldAccentLight
        isFocused -> if (isDarkTheme) GoldAccentLight else Color(0xFF78580A)
        isPassed -> if (isDarkTheme) Color.White.copy(alpha = 0.6f) else Color(0xFF53697E)
        else -> if (isDarkTheme) Color.White else Color(0xFF0A1D33)
    }

    val timeColor = when {
        isNext -> Color.White
        isFocused -> if (isDarkTheme) Color.White else Color(0xFF0A1D33)
        isPassed -> if (isDarkTheme) Color.White.copy(alpha = 0.65f) else Color(0xFF5B7187)
        else -> if (isDarkTheme) GoldAccentLight else EmeraldPrimary
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = borderStroke,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isHighlighted) 5.dp else 1.dp),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onSelect() }
            .testTag("prayer_tile_3x2_${prayerType.name.lowercase()}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(tileBrush)
                .padding(horizontal = 8.dp, vertical = 9.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Row: Emoji + Status Dot / Quick Alert Bell
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(
                                if (isNext) GoldAccent.copy(alpha = 0.24f)
                                else if (isDarkTheme) Color.White.copy(alpha = 0.07f)
                                else EmeraldPrimary.copy(alpha = 0.09f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = prayerEmoji, fontSize = 13.sp)
                    }

                    if (isNext) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GoldAccent
                        ) {
                            Text(
                                text = if (isArabic) "القادمة" else "NEXT",
                                color = Color(0xFF051324),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 8.5.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else if (onCustomize != null) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .clickable { onCustomize() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = if (isArabic) "تخصيص تنبيه $name" else "Customize $name alert",
                                tint = if (isDarkTheme) GoldAccent.copy(alpha = 0.7f) else EmeraldPrimary.copy(alpha = 0.65f),
                                modifier = Modifier.size(13.5.dp)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(24.dp))
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))

                // Prayer Name
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = nameColor,
                        fontSize = 13.5.sp
                    ),
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(3.dp))

                // Prayer Time Pill
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = if (isNext) Color.Black.copy(alpha = 0.26f)
                    else if (isDarkTheme) Color.White.copy(alpha = 0.06f)
                    else EmeraldPrimary.copy(alpha = 0.08f)
                ) {
                    Text(
                        text = time,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = timeColor,
                            fontSize = 12.5.sp
                        ),
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                // Active Remaining Time Badge or Subtle Status Label
                Spacer(modifier = Modifier.height(4.dp))
                if (activeRemainingText != null) {
                    Text(
                        text = activeRemainingText,
                        color = if (isNext) GoldAccentLight else GoldAccent,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.5.sp,
                        maxLines = 1
                    )
                } else {
                    Text(
                        text = if (isPassed) {
                            if (isArabic) "انقضت ✓" else "Passed ✓"
                        } else {
                            if (isArabic) "قادمة" else "Upcoming"
                        },
                        color = if (isDarkTheme) Color.White.copy(alpha = 0.42f) else Color(0xFF6B7D92),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
