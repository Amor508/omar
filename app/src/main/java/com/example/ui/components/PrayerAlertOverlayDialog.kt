package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.os.PowerManager
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.example.audio.AudioSynthService
import com.example.calculator.PrayerTimeCalculator
import com.example.data.ActiveIslamicSeason
import com.example.data.SacredSeasonsDatabase
import com.example.data.SettingsDataStore
import com.example.model.AlertScreenType
import com.example.model.AppSettings
import com.example.model.DevicePerformanceTier
import com.example.model.PrayerType
import com.example.model.SoundCategory
import com.example.model.SoundType
import com.example.service.PrayerAlarmReceiver
import com.example.service.PrayerAlarmScheduler
import com.example.service.PrayerNotificationHelper
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.HapticHelper
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Suppress("UNUSED_PARAMETER")
@Composable
fun PrayerAlertOverlayDialog(
    prayerType: PrayerType,
    screenType: AlertScreenType = AlertScreenType.ATHAN,
    muezzinSound: SoundType,
    targetPrayerTime: LocalTime? = null,
    isArabic: Boolean,
    isAudioPlaying: Boolean = false,
    currentlyPlayingSound: SoundType? = null,
    settings: AppSettings? = null,
    onPlaySeasonalSound: (SoundType) -> Unit = {},
    useDialogWrapper: Boolean = true,
    onStopAthan: () -> Unit,
    onToggleAudio: () -> Unit = {},
    onOpenQibla: () -> Unit = {},
    onOpenAzkar: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val stopAthanAndCancelNotification = {
        PrayerNotificationHelper.cancelAlertNotification(context, prayerType, screenType)
        onStopAthan()
    }
    val dismissAndCancelNotification = {
        PrayerNotificationHelper.cancelAlertNotification(context, prayerType, screenType)
        onDismiss()
    }
    val localView = LocalView.current
    val appSettings = settings ?: remember { SettingsDataStore(context).loadSettings() }
    val isWeakDeviceMode = appSettings.devicePerformanceTier == DevicePerformanceTier.WEAK

    val zoneId = remember(appSettings.customTimeZoneId) {
        try {
            java.time.ZoneId.of(appSettings.customTimeZoneId)
        } catch (_: Throwable) {
            java.time.ZoneId.systemDefault()
        }
    }
    val todayDate = remember(zoneId) { LocalDate.now(zoneId) }
    val isFridayToday = remember(todayDate) { todayDate.dayOfWeek == java.time.DayOfWeek.FRIDAY }
    val prayerName = prayerType.getDisplayName(isArabic, isFridayToday)
    val prayerSetting = remember(prayerType, appSettings) { appSettings.getSettingForPrayer(prayerType) }
    val activeAlertSeason = remember(appSettings.seasonalDecorationMode, appSettings.hijriDateOffset) {
        SacredSeasonsDatabase.resolveActiveSeason(appSettings)
    }

    val qiblaDirectionLabel = remember(appSettings.customLatitude, appSettings.customLongitude, isArabic) {
        val deg = calculateQiblaBearingDegrees(appSettings.customLatitude, appSettings.customLongitude)
        formatQiblaCardinalDirection(deg, isArabic)
    }

    // Worship tracker preferences for 1-tap prayer/fasting/qiyam logging
    val worshipPrefs = remember(context) { com.example.util.DirectBootStorage.getSharedPreferences(context, "worship_tracker_prefs") }
    val dateKey = remember(todayDate) { todayDate.format(DateTimeFormatter.ISO_LOCAL_DATE) }
    val prayerKey = remember(prayerType) {
        when (prayerType) {
            PrayerType.FAJR -> "fajr"
            PrayerType.DHUHR -> "dhuhr"
            PrayerType.ASR -> "asr"
            PrayerType.MAGHRIB -> "maghrib"
            PrayerType.ISHA -> "isha"
            PrayerType.SUNRISE -> "duha"
        }
    }
    var isFastingLoggedToday by remember(dateKey) {
        mutableStateOf(worshipPrefs.getBoolean("${dateKey}_fasting", false))
    }
    var hasConfirmedWasilahDua by remember(prayerType, screenType) { mutableStateOf(false) }

    fun markWorshipCompletedAndToast(inMosque: Boolean = false) {
        val editor = worshipPrefs.edit()
        if (screenType == AlertScreenType.QIYAM_ALARM) {
            editor.putBoolean("${dateKey}_qiyam", true)
        } else {
            editor.putBoolean("${dateKey}_$prayerKey", true)
            if (inMosque && prayerKey != "duha") {
                editor.putBoolean("${dateKey}_${prayerKey}_mosque", true)
            }
        }
        editor.apply()
        HapticHelper.vibrateCompletion(context)
        val msg = if (screenType == AlertScreenType.QIYAM_ALARM) {
            if (isArabic) "تقبّل الله قيامك وسحورك! تم تسجيل قيام الليل ✅" else "May Allah accept your Qiyam! Logged ✅"
        } else if (inMosque) {
            if (isArabic) "تقبّل الله طاعتك! تم تسجيل صلاة $prayerName في جماعة ✅" else "May Allah accept! $prayerName logged in congregation ✅"
        } else {
            if (isArabic) "تقبّل الله طاعتك! تم تسجيل صلاة $prayerName ✅" else "May Allah accept! $prayerName logged ✅"
        }
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    fun logFastingTodayAndToast() {
        isFastingLoggedToday = true
        worshipPrefs.edit().putBoolean("${dateKey}_fasting", true).apply()
        HapticHelper.vibrateCompletion(context)
        Toast.makeText(
            context,
            if (isArabic) "تقبّل الله صيامك وإفطارك! تم تسجيل صيام اليوم 🌙" else "May Allah accept your fast! Logged 🌙",
            Toast.LENGTH_SHORT
        ).show()
    }

    // Real-time playback progress from AudioSynthService (80ms precision)
    val currentPositionMs by AudioSynthService.currentPositionMs.collectAsState()
    val durationMs by AudioSynthService.durationMs.collectAsState()
    val livePlayingSound by AudioSynthService.currentlyPlayingSound.collectAsState()

    val configuredPostAthanSound = appSettings.postAthanSound
    val isPostAthanSoundPlaying = livePlayingSound == SoundType.DUA_AFTER_ATHAN ||
        (configuredPostAthanSound != SoundType.MUTE &&
            configuredPostAthanSound.category != SoundCategory.ATHAN &&
            configuredPostAthanSound.category != SoundCategory.SEASONAL &&
            livePlayingSound == configuredPostAthanSound)
    var hasTransitionedToDua by remember(prayerType, screenType) { mutableStateOf(isPostAthanSoundPlaying) }
    var showPostAthanDuaTab by remember(prayerType, screenType) { mutableStateOf(isPostAthanSoundPlaying) }

    LaunchedEffect(livePlayingSound, isPostAthanSoundPlaying, isAudioPlaying) {
        if (isPostAthanSoundPlaying) {
            hasTransitionedToDua = true
            showPostAthanDuaTab = true
        } else if (isAudioPlaying &&
            (livePlayingSound?.category == SoundCategory.ATHAN || livePlayingSound == SoundType.IFTAR_CANNON)
        ) {
            // Re-lock onto live phrases when Iftar Cannon or Adhan is actively playing (including replay)
            hasTransitionedToDua = false
            showPostAthanDuaTab = false
        }
    }

    // Always lock onto the actual playing sound so Fajr Tathweeb / Iftar Cannon / Muezzin phrases never desync
    val effectiveSound = remember(
        livePlayingSound,
        currentlyPlayingSound,
        muezzinSound,
        hasTransitionedToDua,
        screenType,
        isPostAthanSoundPlaying
    ) {
        val activeLive = livePlayingSound ?: currentlyPlayingSound
        if (screenType == AlertScreenType.ATHAN && (hasTransitionedToDua || isPostAthanSoundPlaying) &&
            activeLive?.category != SoundCategory.ATHAN && activeLive != SoundType.IFTAR_CANNON
        ) {
            SoundType.DUA_AFTER_ATHAN
        } else {
            activeLive ?: muezzinSound
        }
    }

    // Screen-on & WakeLock lifecycle
    val shouldKeepScreenOnContinuously =
        (screenType == AlertScreenType.ATHAN || screenType == AlertScreenType.IQAMA) &&
            appSettings.isKeepScreenOnDuringAlert

    DisposableEffect(localView, screenType, shouldKeepScreenOnContinuously) {
        val previousKeepScreenOn = localView.keepScreenOn
        val activityWindow = (context as? Activity)?.window
        val dialogWindow = (localView.parent as? DialogWindowProvider)?.window

        if (shouldKeepScreenOnContinuously) {
            localView.keepScreenOn = true
            try {
                activityWindow?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                dialogWindow?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } catch (_: Throwable) {}
        } else {
            localView.keepScreenOn = false
            try {
                activityWindow?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                dialogWindow?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } catch (_: Throwable) {}
        }

        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        var wakeLock: PowerManager.WakeLock? = null
        try {
            val wakeDurationMs = if (shouldKeepScreenOnContinuously) 10 * 60 * 1000L else 3_000L
            @Suppress("DEPRECATION")
            wakeLock = pm?.newWakeLock(
                PowerManager.SCREEN_BRIGHT_WAKE_LOCK or
                    PowerManager.ACQUIRE_CAUSES_WAKEUP or
                    PowerManager.ON_AFTER_RELEASE,
                "omar:PrayerAlertDialogBrightWakeLock"
            )?.apply {
                setReferenceCounted(false)
                acquire(wakeDurationMs)
            }
        } catch (_: Throwable) {}

        onDispose {
            localView.keepScreenOn = previousKeepScreenOn
            try {
                activityWindow?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                dialogWindow?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } catch (_: Throwable) {}
            try {
                if (wakeLock?.isHeld == true) wakeLock.release()
            } catch (_: Throwable) {}
        }
    }

    val knownDurationMs = remember(effectiveSound) {
        getKnownSoundDurationMs(effectiveSound)
    }

    var audioStartedPlaying by remember { mutableStateOf(false) }
    var audioFinishedPlaying by remember { mutableStateOf(false) }
    var playStartTimestampMs by remember { mutableLongStateOf(0L) }
    var autoDismissCountdownSec by remember { mutableStateOf<Int?>(null) }
    var isSilentModeActivatedNow by remember { mutableStateOf(appSettings.isAutoPrayerSilentModeEnabled) }

    var postAdhanIqamaRemainingSec by remember(prayerType, screenType) {
        mutableLongStateOf(
            if (screenType == AlertScreenType.ATHAN && prayerSetting.iqamaNotificationEnabled && prayerSetting.iqamaMinutesAfter > 0) {
                prayerSetting.iqamaMinutesAfter * 60L
            } else 0L
        )
    }

    LaunchedEffect(audioFinishedPlaying, screenType) {
        if (screenType == AlertScreenType.ATHAN && audioFinishedPlaying && postAdhanIqamaRemainingSec > 0L) {
            while (postAdhanIqamaRemainingSec > 0L) {
                delay(1000L)
                postAdhanIqamaRemainingSec = (postAdhanIqamaRemainingSec - 1L).coerceAtLeast(0L)
            }
        }
    }

    LaunchedEffect(isAudioPlaying, screenType, appSettings.isAutoDismissAthanScreenEnabled) {
        if (isAudioPlaying) {
            if (playStartTimestampMs == 0L) {
                playStartTimestampMs = System.currentTimeMillis()
            }
            audioStartedPlaying = true
            audioFinishedPlaying = false
            autoDismissCountdownSec = null
        } else if (audioStartedPlaying) {
            val playedDuration = System.currentTimeMillis() - playStartTimestampMs
            if (playedDuration > 3000L && screenType == AlertScreenType.ATHAN) {
                hasTransitionedToDua = true
                showPostAthanDuaTab = true
            }
            delay(1400L)
            if (!isAudioPlaying && playedDuration > 3000L) {
                audioFinishedPlaying = true
                showPostAthanDuaTab = true

                val shouldAutoDismiss = (screenType == AlertScreenType.ATHAN || screenType == AlertScreenType.IQAMA) &&
                    appSettings.isAutoDismissAthanScreenEnabled

                if (shouldAutoDismiss) {
                    for (sec in 5 downTo 1) {
                        if (isAudioPlaying) break
                        autoDismissCountdownSec = sec
                        delay(1000L)
                    }
                    if (!isAudioPlaying) {
                        autoDismissCountdownSec = 0
                        delay(200L)
                        onDismiss()
                    }
                }
            }
        }
    }

    // Safety timeout per screen type
    LaunchedEffect(screenType, audioStartedPlaying, appSettings.isAutoDismissAthanScreenEnabled) {
        when (screenType) {
            AlertScreenType.ATHAN -> {
                val waitTime = if (appSettings.isAutoDismissAthanScreenEnabled) {
                    if (knownDurationMs > 5000L) (knownDurationMs + 25_000L) else 180_000L
                } else 600_000L
                delay(waitTime)
                if (!isAudioPlaying) onDismiss()
            }
            AlertScreenType.IQAMA -> {
                val waitTime = if (appSettings.isAutoDismissAthanScreenEnabled) {
                    if (knownDurationMs > 5000L) (knownDurationMs + 8_000L) else 50_000L
                } else 600_000L
                delay(waitTime)
                if (!isAudioPlaying) onDismiss()
            }
            AlertScreenType.APPROACHING_PRAYER -> {
                delay(1_800_000L)
                if (!isAudioPlaying) onDismiss()
            }
            AlertScreenType.QIYAM_ALARM -> {
                delay(600_000L)
                onDismiss()
            }
        }
    }

    val resolvedTargetTime = remember(targetPrayerTime, prayerType, screenType, appSettings, zoneId) {
        targetPrayerTime ?: try {
            val schedule = PrayerTimeCalculator.calculatePrayerTimes(
                date = LocalDate.now(zoneId),
                latitude = appSettings.customLatitude,
                longitude = appSettings.customLongitude,
                timeZoneId = appSettings.customTimeZoneId,
                settings = appSettings
            )
            val lookupType = if (screenType == AlertScreenType.QIYAM_ALARM) PrayerType.FAJR else prayerType
            schedule.prayers.firstOrNull { it.type == lookupType }?.time
        } catch (_: Throwable) {
            null
        }
    }

    val defaultPreReminderSec = remember(prayerType, screenType, appSettings) {
        if (screenType == AlertScreenType.QIYAM_ALARM) {
            appSettings.qiyamMinutesBeforeFajr.coerceAtLeast(30) * 60L
        } else {
            prayerSetting.reminderMinutesBefore.coerceAtLeast(5) * 60L
        }
    }

    fun computeRemainingSeconds(now: LocalTime, target: LocalTime?): Long {
        if (target == null) return defaultPreReminderSec
        var diff = Duration.between(now, target).seconds
        if (diff < -60L && (screenType == AlertScreenType.QIYAM_ALARM || screenType == AlertScreenType.APPROACHING_PRAYER)) {
            diff += 86_400L
        }
        return if (diff > 0L) diff else 0L
    }

    var currentLocalTime by remember { mutableStateOf(LocalTime.now(zoneId)) }
    var remainingSeconds by remember(resolvedTargetTime, screenType, zoneId) {
        mutableLongStateOf(computeRemainingSeconds(LocalTime.now(zoneId), resolvedTargetTime))
    }

    LaunchedEffect(resolvedTargetTime, screenType, zoneId) {
        while (true) {
            val now = LocalTime.now(zoneId)
            currentLocalTime = now
            if (resolvedTargetTime != null) {
                remainingSeconds = computeRemainingSeconds(now, resolvedTargetTime)
            } else if (remainingSeconds > 0L) {
                remainingSeconds = (remainingSeconds - 1L).coerceAtLeast(0L)
            }
            delay(1000L)
        }
    }

    val liveClockText = remember(currentLocalTime, isArabic) {
        val hour12 = if (currentLocalTime.hour % 12 == 0) 12 else currentLocalTime.hour % 12
        val amPm = if (currentLocalTime.hour < 12) (if (isArabic) "ص" else "AM") else (if (isArabic) "م" else "PM")
        String.format(Locale.US, "%02d:%02d %s", hour12, currentLocalTime.minute, amPm)
    }

    val formattedTargetPrayerClock = remember(resolvedTargetTime, isArabic) {
        resolvedTargetTime?.let { t ->
            val hour12 = if (t.hour % 12 == 0) 12 else t.hour % 12
            val amPm = if (t.hour < 12) (if (isArabic) "ص" else "AM") else (if (isArabic) "م" else "PM")
            String.format(Locale.US, "%02d:%02d %s", hour12, t.minute, amPm)
        }
    }

    val countdownFormatted = remember(remainingSeconds) {
        val hours = remainingSeconds / 3600
        val mins = (remainingSeconds % 3600) / 60
        val secs = remainingSeconds % 60
        if (hours > 0) {
            String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }

    val skyPalette = remember(prayerType, screenType, isFridayToday, activeAlertSeason) {
        resolveAlertSkyPalette(
            prayerType = prayerType,
            screenType = screenType,
            isFridayToday = isFridayToday,
            activeSeason = activeAlertSeason
        )
    }
    val badgeColor = skyPalette.primaryAccent

    val phrases = remember(prayerType, effectiveSound, screenType) {
        buildAthanPhrasesForSound(prayerType, effectiveSound, screenType)
    }

    var fallbackElapsedMs by remember(effectiveSound) { mutableLongStateOf(0L) }
    LaunchedEffect(effectiveSound, isAudioPlaying) {
        if (isAudioPlaying) {
            var anchorTime = System.currentTimeMillis() - fallbackElapsedMs
            while (isAudioPlaying) {
                val enginePos = AudioSynthService.currentPositionMs.value
                if (enginePos > 0L) {
                    fallbackElapsedMs = enginePos
                    anchorTime = System.currentTimeMillis() - enginePos
                } else {
                    fallbackElapsedMs = (System.currentTimeMillis() - anchorTime).coerceAtLeast(0L)
                }
                delay(80L)
            }
        }
    }

    val effectiveElapsedMs = if (currentPositionMs > 0L) currentPositionMs else fallbackElapsedMs
    val effectiveTotalDurationMs = if (durationMs > 1000L) durationMs else knownDurationMs

    val playbackFraction = remember(effectiveElapsedMs, effectiveTotalDurationMs, isAudioPlaying) {
        if (effectiveTotalDurationMs > 1000L && (isAudioPlaying || effectiveElapsedMs > 0L)) {
            (effectiveElapsedMs.toFloat() / effectiveTotalDurationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
    }

    val activePhraseIndex = remember(playbackFraction, phrases) {
        val lookupFrac = playbackFraction.coerceIn(0f, 0.9995f)
        val idx = phrases.indexOfFirst { lookupFrac >= it.startFraction && lookupFrac < it.endFraction }
        if (idx >= 0) idx else phrases.lastIndex.coerceAtLeast(0)
    }

    val sunnahSummary = remember(prayerType, isFridayToday) {
        getSunnahRawatibSummary(prayerType, isFridayToday)
    }

    // Preparation items & interactive checklist for APPROACHING_PRAYER
    var wuduChecked by remember { mutableStateOf(false) }
    var siwakChecked by remember { mutableStateOf(false) }
    var musallaChecked by remember { mutableStateOf(false) }

    val preparationSunanList = remember(isArabic, isFridayToday, prayerType) {
        buildList {
            if (isFridayToday && (prayerType == PrayerType.DHUHR || prayerType == PrayerType.ASR || prayerType == PrayerType.MAGHRIB)) {
                if (prayerType == PrayerType.MAGHRIB || prayerType == PrayerType.ASR) {
                    add(
                        Triple(
                            if (isArabic) "🌟 ساعة الاستجابة يوم الجمعة" else "🌟 Friday Hour of Acceptance",
                            if (isArabic) "«فِيهِ سَاعَةٌ لَا يُوَافِقُهَا عَبْدٌ مُسْلِمٌ وَهُوَ قَائِمٌ يُصَلِّي يَسْأَلُ اللَّهَ تَعَالَى شَيْئًا إِلَّا أَعْطَاهُ إِيَّاهُ» • فالتمسوها آخر ساعة بعد العصر" else "Seek the blessed hour of response in the last hour before Maghrib on Friday.",
                            if (isArabic) "متفق عليه • أكثر من الدعاء الآن" else "Bukhari & Muslim"
                        )
                    )
                } else {
                    add(
                        Triple(
                            if (isArabic) "🕌 سنن يوم الجمعة المبارك" else "🕌 Blessed Sunnahs of Friday",
                            if (isArabic) "الاغتسال والتطيب، التبكير إلى المسجد، قراءة سورة الكهف، والإكثار من الصلاة والسلام على نبينا محمد ﷺ" else "Ghusl, perfume, early arrival, Surah Al-Kahf & abundant Salawat upon the Prophet ﷺ.",
                            if (isArabic) "هدي النبي ﷺ يوم الجمعة" else "Prophetic Sunnah"
                        )
                    )
                }
            }
            add(
                Triple(
                    if (isArabic) "💧 دعاء ما بعد الوضوء" else "💧 Supplication After Wudu",
                    if (isArabic) "«أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ، اللَّهُمَّ اجْعَلْنِي مِنَ التَّوَّابِينَ وَاجْعَلْنِي مِنَ الْمُتَطَهِّرِينَ»" else "O Allah, make me among those who constantly repent and purify themselves.",
                    if (isArabic) "فُتحت له أبواب الجنة الثمانية • صحيح مسلم" else "Sahih Muslim"
                )
            )
            add(
                Triple(
                    if (isArabic) "🕌 فضل انتظار الصلاة والرباط" else "🕌 Virtue of Waiting for Prayer",
                    if (isArabic) "«لَا يَزَالُ أَحَدُكُمْ فِي صَلَاةٍ مَا دَامَتِ الصَّلَاةُ تَحْبِسُهُ، وَالْمَلَائِكَةُ تُصَلِّي عَلَى أَحَدِكُمْ: اللَّهُمَّ اغْفِرْ لَهُ، اللَّهُمَّ ارْحَمْهُ»" else "You remain in prayer as long as waiting for prayer keeps you, and the angels pray for your forgiveness.",
                    if (isArabic) "متفق عليه" else "Bukhari & Muslim"
                )
            )
        }
    }
    var approachingSlideIdx by remember { mutableIntStateOf(0) }

    // Qiyam / Suhoor state
    var qiyamTabIdx by remember { mutableIntStateOf(0) }
    var saharIstighfarCount by remember { mutableIntStateOf(0) }

    // Between Adhan & Iqama rotating prophetic duas
    val betweenAdhanAndIqamaDuas = remember(isArabic) {
        listOf(
            if (isArabic) "«اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ»" else "O Allah, I ask You for pardon and well-being in this world and the Hereafter.",
            if (isArabic) "«اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ»" else "O Allah, help me to remember You, thank You, and worship You well.",
            if (isArabic) "«رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ»" else "Our Lord, grant us good in this world and good in the Hereafter, and protect us from the torment of the Fire."
        )
    }
    var iqamaDuaIdx by remember { mutableIntStateOf(0) }

    // Safe system bar padding
    val systemStatusBarHeightDp = remember(context) {
        try {
            val resId = context.resources.getIdentifier("status_bar_height", "dimen", "android")
            if (resId > 0) (context.resources.getDimensionPixelSize(resId) / context.resources.displayMetrics.density).dp else 28.dp
        } catch (_: Throwable) { 28.dp }
    }
    val systemNavBarHeightDp = remember(context) {
        try {
            val resId = context.resources.getIdentifier("navigation_bar_height", "dimen", "android")
            if (resId > 0) (context.resources.getDimensionPixelSize(resId) / context.resources.displayMetrics.density).dp else 48.dp
        } catch (_: Throwable) { 48.dp }
    }

    val alertBodyContent: @Composable () -> Unit = {
        val dialogInternalView = LocalView.current
        DisposableEffect(dialogInternalView, shouldKeepScreenOnContinuously) {
            val dialogWindow = (dialogInternalView.parent as? DialogWindowProvider)?.window
            try {
                dialogWindow?.setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT
                )
                dialogInternalView.keepScreenOn = shouldKeepScreenOnContinuously
                if (shouldKeepScreenOnContinuously) {
                    dialogWindow?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    dialogWindow?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
                dialogWindow?.volumeControlStream = android.media.AudioManager.STREAM_ALARM
            } catch (_: Throwable) {}

            val originalCallback = dialogWindow?.callback
            if (dialogWindow != null && originalCallback != null) {
                dialogWindow.callback = object : android.view.Window.Callback by originalCallback {
                    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
                        val keyCode = event.keyCode
                        if (keyCode == android.view.KeyEvent.KEYCODE_VOLUME_UP ||
                            keyCode == android.view.KeyEvent.KEYCODE_VOLUME_DOWN
                        ) {
                            if (event.action == android.view.KeyEvent.ACTION_DOWN) {
                                val isVolumeUp = keyCode == android.view.KeyEvent.KEYCODE_VOLUME_UP
                                if (!AudioSynthService.handleHardwareVolumeKey(context, isVolumeUp)) {
                                    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager
                                    val direction = if (isVolumeUp) {
                                        android.media.AudioManager.ADJUST_RAISE
                                    } else {
                                        android.media.AudioManager.ADJUST_LOWER
                                    }
                                    audioManager?.adjustStreamVolume(
                                        android.media.AudioManager.STREAM_ALARM,
                                        direction,
                                        android.media.AudioManager.FLAG_SHOW_UI
                                    )
                                    audioManager?.adjustStreamVolume(
                                        android.media.AudioManager.STREAM_MUSIC,
                                        direction,
                                        0
                                    )
                                }
                            }
                            return true
                        }
                        return originalCallback.dispatchKeyEvent(event)
                    }
                }
            }

            onDispose {
                if (dialogWindow != null && originalCallback != null) {
                    try {
                        dialogWindow.callback = originalCallback
                    } catch (_: Throwable) {}
                }
            }
        }

        val composeStatusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val composeNavBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val safeTopPadding = maxOf(composeStatusBarTop, systemStatusBarHeightDp, 24.dp) + 8.dp
        val safeBottomPadding = maxOf(composeNavBarBottom, systemNavBarHeightDp, 36.dp) + 12.dp

        val glassCardBorderBrush = remember(badgeColor) {
            Brush.linearGradient(
                colors = listOf(
                    badgeColor.copy(alpha = 0.78f),
                    badgeColor.copy(alpha = 0.24f),
                    badgeColor.copy(alpha = 0.65f)
                )
            )
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Transparent
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
            ) {
                // Architectural Living Sky, Mosque Silhouette & Mihrab Arch Backdrop
                AlertLivingSkyAndMihrabBackdrop(
                    palette = skyPalette,
                    prayerType = prayerType,
                    screenType = screenType,
                    activeSeason = activeAlertSeason,
                    isAudioPlaying = isAudioPlaying,
                    isLiteMode = isWeakDeviceMode
                )

                // Hanging Ramadan Lanterns / Sacred Months Ornaments at Top of Mihrab
                SeasonalHangingOrnamentsCanvas(
                    season = activeAlertSeason,
                    isLiteMode = isWeakDeviceMode,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = safeTopPadding * 0.45f)
                )

                // Uncluttered 4-Zone Responsive Column
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .align(Alignment.Center)
                        .fillMaxSize()
                        .padding(
                            start = 20.dp,
                            end = 20.dp,
                            top = safeTopPadding,
                            bottom = safeBottomPadding
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // =========================================================================
                    // ZONE 1: CLEAN 3-ITEM TOP CROWN (Screen Badge + Live Clock + Close X)
                    // =========================================================================
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = badgeColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f))
                        ) {
                            val headerBadgeText = when {
                                effectiveSound == SoundType.IFTAR_CANNON ->
                                    if (isArabic) "💥 مدفع الإفطار" else "💥 Iftar Cannon"
                                screenType == AlertScreenType.APPROACHING_PRAYER ->
                                    if (isArabic) "⏳ اقتراب الصلاة" else "⏳ Approaching"
                                screenType == AlertScreenType.ATHAN ->
                                    if (isArabic) "🕌 نداء الأذان" else "🕌 Live Adhan"
                                screenType == AlertScreenType.IQAMA ->
                                    if (isArabic) "📢 إقامة الصلاة" else "📢 Iqama"
                                else ->
                                    if (isArabic) "🌙 السحور والقيام" else "🌙 Suhoor & Qiyam"
                            }
                            Text(
                                text = headerBadgeText,
                                color = badgeColor,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = null,
                                    tint = GoldAccentLight,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = liveClockText,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        IconButton(
                            onClick = dismissAndCancelNotification,
                            modifier = Modifier
                                .testTag("alert_close_button")
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isArabic) "إغلاق" else "Close",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // =========================================================================
                    // ZONE 2: COMPACT TOP IDENTITY ROW (Leaves True Center Open for Phrases)
                    // =========================================================================
                    val countdownRingProgress = if (screenType == AlertScreenType.APPROACHING_PRAYER || screenType == AlertScreenType.QIYAM_ALARM) {
                        (remainingSeconds.toFloat() / defaultPreReminderSec.coerceAtLeast(60L).toFloat()).coerceIn(0.04f, 1f)
                    } else null

                    val seasonTag = when {
                        effectiveSound == SoundType.IFTAR_CANNON ->
                            if (isArabic) "💥 مدفع الإفطار • مغرب رمضان المبارك" else "💥 Iftar Cannon • Ramadan Maghrib"
                        activeAlertSeason == ActiveIslamicSeason.RAMADAN && prayerType == PrayerType.MAGHRIB && screenType == AlertScreenType.ATHAN ->
                            if (isArabic) "🌙 إفطار صائم • مغرب رمضان المبارك" else "🌙 Blessed Ramadan Iftar"
                        activeAlertSeason == ActiveIslamicSeason.RAMADAN && screenType == AlertScreenType.QIYAM_ALARM ->
                            if (isArabic) "🌙 بركة السحور والثلث الأخير" else "🌙 Blessed Ramadan Suhoor"
                        activeAlertSeason == ActiveIslamicSeason.RAMADAN ->
                            if (isArabic) "🌙 نفحات شهر رمضان المبارك" else "🌙 Blessed Month of Ramadan"
                        activeAlertSeason == ActiveIslamicSeason.DHUL_HIJJAH_TEN_DAYS ->
                            if (isArabic) "🕋 عشر ذي الحجة • كبّروا الله" else "🕋 Blessed 10 Days of Dhul-Hijjah"
                        activeAlertSeason == ActiveIslamicSeason.SACRED_MONTH ->
                            if (isArabic) "✨ من الأشهر الحرم المعظّمة" else "✨ Sacred Hijri Month"
                        isFridayToday ->
                            if (isArabic) "✨ جمعة مباركة • صلّوا على النبي ﷺ" else "✨ Blessed Friday • Send Salawat"
                        else -> null
                    }

                    val mainTitle = when {
                        effectiveSound == SoundType.IFTAR_CANNON ->
                            if (isArabic) "مدفع الإفطار • صلاة $prayerName" else "Iftar Cannon • $prayerName"
                        screenType == AlertScreenType.APPROACHING_PRAYER ->
                            if (isArabic) "اقتربت صلاة $prayerName" else "$prayerName Approaching"
                        screenType == AlertScreenType.ATHAN ->
                            if (isArabic) "اللهُ أَكْبَرُ • أذان $prayerName" else "Adhan • $prayerName"
                        screenType == AlertScreenType.IQAMA ->
                            if (isArabic) "قَدْ قَامَتِ الصَّلَاةُ • $prayerName" else "Iqama • $prayerName"
                        else ->
                            if (isArabic) "قيام الليل والسحور" else "Qiyam & Suhoor"
                    }

                    val subInfoText = when (screenType) {
                        AlertScreenType.ATHAN -> {
                            val timePart = if (formattedTargetPrayerClock != null) {
                                if (isArabic) "موعد الأذان: $formattedTargetPrayerClock" else "Adhan: $formattedTargetPrayerClock"
                            } else {
                                if (isArabic) "حي على الصلاة" else "Come to prayer"
                            }
                            val qiblaPart = if (isArabic) "🧭 القبلة $qiblaDirectionLabel" else "🧭 Qibla $qiblaDirectionLabel"
                            "$timePart  •  $qiblaPart"
                        }
                        AlertScreenType.IQAMA -> {
                            val rowPart = if (isArabic) "استووا واعتدلوا وتراصوا" else "Straighten the rows"
                            val qiblaPart = if (isArabic) "🧭 القبلة $qiblaDirectionLabel" else "🧭 Qibla $qiblaDirectionLabel"
                            "$rowPart  •  $qiblaPart"
                        }
                        AlertScreenType.APPROACHING_PRAYER -> {
                            val qiblaPart = if (isArabic) "🧭 القبلة $qiblaDirectionLabel" else "🧭 Qibla $qiblaDirectionLabel"
                            if (formattedTargetPrayerClock != null) {
                                if (isArabic) "الأذان: $formattedTargetPrayerClock  •  $qiblaPart" else "Adhan $formattedTargetPrayerClock  •  $qiblaPart"
                            } else qiblaPart
                        }
                        AlertScreenType.QIYAM_ALARM -> {
                            if (isArabic) "وقت النزول الإلهي واستغفار الأسحار" else "Blessed last third of the night before Fajr"
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AudioReactiveMihrabEmblem(
                            icon = when (screenType) {
                                AlertScreenType.APPROACHING_PRAYER -> Icons.Default.HourglassBottom
                                AlertScreenType.ATHAN -> Icons.Default.Mosque
                                AlertScreenType.IQAMA -> Icons.Default.NotificationsActive
                                AlertScreenType.QIYAM_ALARM -> Icons.Default.NightsStay
                            },
                            accentColor = badgeColor,
                            isAudioPlaying = isAudioPlaying,
                            countdownProgress = countdownRingProgress,
                            isLiteMode = isWeakDeviceMode,
                            modifier = Modifier.size(50.dp)
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (seasonTag != null) {
                                Text(
                                    text = seasonTag,
                                    color = GoldAccentLight,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = mainTitle,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = if (isArabic) AmiriFontFamily else null,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = if (isArabic) 22.sp else 19.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = subInfoText,
                                color = Color.White.copy(alpha = 0.78f),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // =========================================================================
                    // ZONE 3: TRUE VERTICAL CENTER STAGE FOR SYNCED ADHAN WORDS & CONTENT
                    // =========================================================================
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
                        ) {
                            // Live Countdown Strip inside center column for Approaching & Qiyam only
                            if (screenType == AlertScreenType.APPROACHING_PRAYER || screenType == AlertScreenType.QIYAM_ALARM) {
                                val minsLeft = remainingSeconds / 60L
                                val stageColor = when {
                                    screenType != AlertScreenType.QIYAM_ALARM -> badgeColor
                                    minsLeft >= 30L -> Color(0xFF34D399)
                                    minsLeft >= 8L -> Color(0xFFFBBF24)
                                    else -> Color(0xFFFB7185)
                                }
                                val stageNote = when {
                                    screenType != AlertScreenType.QIYAM_ALARM ->
                                        if (isArabic) "تهيأ بالوضوء والتبكير للصلاة" else "Prepare for prayer with Wudu"
                                    minsLeft >= 30L -> if (isArabic) "🟢 وقت مبارك للتهجد والسحور" else "🟢 Ample time for Qiyam & Suhoor"
                                    minsLeft >= 8L -> if (isArabic) "🟡 وقت السحور وشرب الماء قبل الفجر" else "🟡 Time for Suhoor & water"
                                    else -> if (isArabic) "🔴 اقترب أذان الفجر والإمساك" else "🔴 Fajr & Imsak very close"
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = stageColor.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, stageColor.copy(alpha = 0.50f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (screenType == AlertScreenType.QIYAM_ALARM) {
                                                    if (isArabic) "🌅 المتبقي على الفجر" else "🌅 Until Fajr"
                                                } else {
                                                    if (isArabic) "⏰ المتبقي على أذان $prayerName" else "⏰ Until $prayerName"
                                                },
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 11.5.sp
                                            )
                                            Text(
                                                text = stageNote,
                                                color = stageColor,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp
                                            )
                                        }
                                        Text(
                                            text = countdownFormatted,
                                            color = stageColor,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 22.sp,
                                            letterSpacing = 0.8.sp
                                        )
                                    }
                                }
                            }

                        // ---------------------------------------------------------------------
                        // ZONE 3: SINGLE AIRY GLASS CARD IN THE CENTER
                        // ---------------------------------------------------------------------
                        when (screenType) {
                            // =================================================================
                            // 1. ATHAN SCREEN (Iftar Cannon -> Synced Adhan -> Wasilah Dua)
                            // =================================================================
                            AlertScreenType.ATHAN -> {
                                val currentPhrase = phrases.getOrNull(activePhraseIndex.coerceIn(phrases.indices))
                                Card(
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = skyPalette.cardSurface.copy(alpha = 0.88f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.3.dp, glassCardBorderBrush, RoundedCornerShape(24.dp))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        if (effectiveSound == SoundType.IFTAR_CANNON && currentPhrase != null) {
                                            // Unified Ramadan Iftar Cannon Video + Timed Phrase + Adhan Follow-up
                                            IftarCannonVideoPlayer(
                                                isAudioPlaying = isAudioPlaying,
                                                playbackPositionMs = effectiveElapsedMs,
                                                isArabic = isArabic
                                            )

                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = badgeColor.copy(alpha = 0.22f),
                                                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.48f))
                                            ) {
                                                Text(
                                                    text = currentPhrase.repetitionBadge,
                                                    color = GoldAccentLight,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 11.sp,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                                )
                                            }

                                            AnimatedContent(
                                                targetState = currentPhrase,
                                                transitionSpec = {
                                                    fadeIn(animationSpec = tween(240)) togetherWith fadeOut(animationSpec = tween(180))
                                                },
                                                label = "IftarCannonPhrase"
                                            ) { phrase ->
                                                Text(
                                                    text = phrase.arabicPhrase,
                                                    style = MaterialTheme.typography.headlineMedium.copy(
                                                        fontFamily = AmiriFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        fontSize = 22.sp,
                                                        lineHeight = 32.sp,
                                                        textAlign = TextAlign.Center
                                                    ),
                                                    modifier = Modifier.padding(vertical = 2.dp)
                                                )
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = Color(0xFF0B2A44).copy(alpha = 0.82f),
                                                border = BorderStroke(1.dp, Color(0xFF33B2C4).copy(alpha = 0.55f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = if (isArabic) currentPhrase.sunnahResponseAr else currentPhrase.sunnahResponseEn,
                                                    color = Color(0xFFD1FAE5),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.5.sp,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                                )
                                            }

                                            Surface(
                                                onClick = { logFastingTodayAndToast() },
                                                shape = RoundedCornerShape(50),
                                                color = if (isFastingLoggedToday) Color(0xFF10B981).copy(alpha = 0.26f) else GoldAccent,
                                                border = BorderStroke(1.dp, if (isFastingLoggedToday) Color(0xFF34D399) else GoldAccentLight),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("iftar_log_fast_button")
                                            ) {
                                                Text(
                                                    text = if (isFastingLoggedToday) {
                                                        if (isArabic) "✅ تم تسجيل صيام اليوم في سجلّك" else "✅ Today's Fast Logged"
                                                    } else {
                                                        if (isArabic) "🌙 أفطرتُ اليوم • تسجيل الصيام" else "🌙 Log Today's Fast"
                                                    },
                                                    color = if (isFastingLoggedToday) Color.White else Color(0xFF071926),
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 12.sp,
                                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                                )
                                            }
                                        } else {
                                            // Lightweight 2-pill tab switcher: [🎙️ الترديد] | [🤲 دعاء الوسيلة]
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(Color.White.copy(alpha = 0.06f))
                                                    .padding(3.dp),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                val isLyricsActive = !showPostAthanDuaTab
                                                Surface(
                                                    onClick = { showPostAthanDuaTab = false },
                                                    shape = RoundedCornerShape(11.dp),
                                                    color = if (isLyricsActive) badgeColor else Color.Transparent,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("athan_tab_phrases")
                                                ) {
                                                    Text(
                                                        text = if (isArabic) "🎙️ الترديد (${activePhraseIndex + 1}/${phrases.size})" else "🎙️ Repeat (${activePhraseIndex + 1}/${phrases.size})",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (isLyricsActive) Color(0xFF071926) else Color.White.copy(alpha = 0.82f),
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.padding(vertical = 8.dp)
                                                    )
                                                }
                                                Surface(
                                                    onClick = { showPostAthanDuaTab = true },
                                                    shape = RoundedCornerShape(11.dp),
                                                    color = if (!isLyricsActive) badgeColor else Color.Transparent,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("athan_tab_wasilah")
                                                ) {
                                                    Text(
                                                        text = if (isArabic) "🤲 دعاء الوسيلة" else "🤲 Wasilah Dua",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (!isLyricsActive) Color(0xFF071926) else Color.White.copy(alpha = 0.82f),
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.padding(vertical = 8.dp)
                                                    )
                                                }
                                            }

                                            if (!showPostAthanDuaTab && currentPhrase != null) {
                                                // Clean Breathable Live Adhan Synced Phrase (NO < > arrows, NO extra Rawatib boxes)
                                                AnimatedContent(
                                                    targetState = currentPhrase,
                                                    transitionSpec = {
                                                        fadeIn(animationSpec = tween(240)) togetherWith fadeOut(animationSpec = tween(180))
                                                    },
                                                    label = "SyncedAthanPhrase"
                                                ) { phrase ->
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(vertical = 6.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                                    ) {
                                                        Surface(
                                                            shape = RoundedCornerShape(50),
                                                            color = badgeColor.copy(alpha = 0.20f),
                                                            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f))
                                                        ) {
                                                            Text(
                                                                text = phrase.repetitionBadge,
                                                                color = GoldAccentLight,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 11.sp,
                                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                                            )
                                                        }

                                                        Text(
                                                            text = phrase.arabicPhrase,
                                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                                fontFamily = AmiriFontFamily,
                                                                fontWeight = FontWeight.Bold,
                                                                color = Color.White,
                                                                fontSize = 28.sp,
                                                                lineHeight = 40.sp,
                                                                textAlign = TextAlign.Center
                                                            )
                                                        )
                                                    }
                                                }

                                                // Sunnah Response Banner
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = Color(0xFF0B2A44).copy(alpha = 0.80f),
                                                    border = BorderStroke(1.dp, Color(0xFF33B2C4).copy(alpha = 0.50f)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.AutoAwesome,
                                                            contentDescription = null,
                                                            tint = Color(0xFF34D399),
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = if (isArabic) currentPhrase.sunnahResponseAr else currentPhrase.sunnahResponseEn,
                                                            color = Color(0xFFD1FAE5),
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.sp,
                                                            textAlign = TextAlign.Center
                                                        )
                                                    }
                                                }
                                            } else {
                                                // Post-Adhan Wasilah Supplication + Concise Sunnah Summary + Iqama Timer
                                                Text(
                                                    text = if (isArabic) "🤲 دعاء الوسيلة بعد الأذان (مَن قاله حلّت له الشفاعة)" else "🤲 Prophetic Wasilah Supplication After Adhan",
                                                    color = badgeColor,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 12.5.sp,
                                                    textAlign = TextAlign.Center
                                                )

                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(Color.White.copy(alpha = 0.06f))
                                                        .border(1.dp, badgeColor.copy(alpha = 0.40f), RoundedCornerShape(16.dp))
                                                        .padding(14.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = if (isArabic) {
                                                            "«اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ، وَالصَّلَاةِ الْقَائِمَةِ، آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ، وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ»"
                                                        } else {
                                                            "O Allah, Lord of this perfect call and established prayer, grant Muhammad Al-Wasilah and Al-Fadilah, and raise him to the praised station You promised him."
                                                        },
                                                        style = MaterialTheme.typography.titleMedium.copy(
                                                            fontFamily = if (isArabic) AmiriFontFamily else null,
                                                            color = Color.White,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = if (isArabic) 20.sp else 14.sp,
                                                            lineHeight = if (isArabic) 31.sp else 20.sp,
                                                            textAlign = TextAlign.Center
                                                        )
                                                    )
                                                }

                                                Surface(
                                                    onClick = {
                                                        hasConfirmedWasilahDua = true
                                                        HapticHelper.vibrateCompletion(context)
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = if (hasConfirmedWasilahDua) Color(0xFF10B981).copy(alpha = 0.25f) else badgeColor.copy(alpha = 0.18f),
                                                    border = BorderStroke(1.dp, if (hasConfirmedWasilahDua) Color(0xFF34D399) else badgeColor),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("wasilah_confirm_button")
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(vertical = 10.dp, horizontal = 12.dp),
                                                        horizontalArrangement = Arrangement.Center,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.CheckCircle,
                                                            contentDescription = null,
                                                            tint = if (hasConfirmedWasilahDua) Color(0xFF34D399) else badgeColor,
                                                            modifier = Modifier.size(17.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = if (hasConfirmedWasilahDua) {
                                                                if (isArabic) "تقبّل الله! ردّدتَ دعاء الوسيلة ✅" else "Alhamdulillah! Wasilah Dua recited ✅"
                                                            } else {
                                                                if (isArabic) "ردّدتُ دعاء الوسيلة وصليتُ على النبي ﷺ ✅" else "I Recited the Wasilah Supplication ✅"
                                                            },
                                                            color = Color.White,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontSize = 12.sp
                                                        )
                                                    }
                                                }

                                                // Single crisp Sunnah Rawatib line inside Wasilah tab
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = Color.White.copy(alpha = 0.05f),
                                                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.30f)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = if (isArabic) sunnahSummary.fullNoteAr else sunnahSummary.fullNoteEn,
                                                        color = GoldAccentLight,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.5.sp,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                                    )
                                                }

                                                if (audioFinishedPlaying && postAdhanIqamaRemainingSec > 0L) {
                                                    Text(
                                                        text = if (isArabic) {
                                                            "⏳ الإقامة بعد ${formatMillisAsMmSs(postAdhanIqamaRemainingSec * 1000L)} • الدعاء بينهما لا يُرد"
                                                        } else {
                                                            "⏳ Iqama in ${formatMillisAsMmSs(postAdhanIqamaRemainingSec * 1000L)} • Dua is accepted"
                                                        },
                                                        color = Color(0xFF34D399),
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 12.sp,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }

                                                if (activeAlertSeason == ActiveIslamicSeason.RAMADAN && prayerType == PrayerType.MAGHRIB) {
                                                    Surface(
                                                        onClick = { logFastingTodayAndToast() },
                                                        shape = RoundedCornerShape(50),
                                                        color = if (isFastingLoggedToday) Color(0xFF10B981).copy(alpha = 0.26f) else GoldAccent.copy(alpha = 0.22f),
                                                        border = BorderStroke(1.dp, if (isFastingLoggedToday) Color(0xFF34D399) else GoldAccentLight)
                                                    ) {
                                                        Text(
                                                            text = if (isFastingLoggedToday) {
                                                                if (isArabic) "✅ تم تسجيل صيام اليوم" else "✅ Today's Fast Logged"
                                                            } else {
                                                                if (isArabic) "🌙 أفطرتُ اليوم • تسجيل الصيام" else "🌙 Log Today's Fast"
                                                            },
                                                            color = Color.White,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontSize = 11.5.sp,
                                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // =================================================================
                            // 2. IQAMA SCREEN: 9-Phrase Synced Iqama + Unrejected Dua + Khushu
                            // =================================================================
                            AlertScreenType.IQAMA -> {
                                val currentPhrase = phrases.getOrNull(activePhraseIndex.coerceIn(phrases.indices))
                                Card(
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = skyPalette.cardSurface.copy(alpha = 0.90f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.3.dp, glassCardBorderBrush, RoundedCornerShape(24.dp))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (currentPhrase != null) {
                                            AnimatedContent(
                                                targetState = currentPhrase,
                                                transitionSpec = {
                                                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
                                                },
                                                label = "SyncedIqamaPhrase"
                                            ) { phrase ->
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 4.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = badgeColor.copy(alpha = 0.22f),
                                                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f))
                                                    ) {
                                                        Text(
                                                            text = phrase.repetitionBadge,
                                                            color = GoldAccentLight,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 11.sp,
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = phrase.arabicPhrase,
                                                        style = MaterialTheme.typography.headlineMedium.copy(
                                                            fontFamily = AmiriFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color.White,
                                                            fontSize = 27.sp,
                                                            lineHeight = 38.sp,
                                                            textAlign = TextAlign.Center
                                                        )
                                                    )
                                                    Text(
                                                        text = if (isArabic) phrase.sunnahResponseAr else phrase.sunnahResponseEn,
                                                        color = Color(0xFFD1FAE5),
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.5.sp,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }

                                        Surface(
                                            onClick = {
                                                iqamaDuaIdx = (iqamaDuaIdx + 1) % betweenAdhanAndIqamaDuas.size
                                                HapticHelper.vibrateTick(context)
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color.White.copy(alpha = 0.06f),
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = if (isArabic) "🤲 الدعاء لا يُرد (اضغط لتبديل الدعاء)" else "🤲 Unrejected Dua (Tap for next)",
                                                    color = GoldAccentLight,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                                Text(
                                                    text = betweenAdhanAndIqamaDuas[iqamaDuaIdx],
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontFamily = if (isArabic) AmiriFontFamily else null,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = if (isArabic) 18.sp else 13.sp,
                                                        textAlign = TextAlign.Center
                                                    )
                                                )
                                            }
                                        }

                                        Surface(
                                            onClick = {
                                                val ok = PrayerAlarmReceiver.activateAutoSilentForPrayer(
                                                    context = context,
                                                    durationMinutes = appSettings.prayerSilentDurationMinutes,
                                                    isArabic = isArabic
                                                )
                                                if (ok) {
                                                    isSilentModeActivatedNow = true
                                                    Toast.makeText(
                                                        context,
                                                        if (isArabic) "تم تفعيل وضع الخشوع (صامت ${appSettings.prayerSilentDurationMinutes} د) 🔇"
                                                        else "Khushu silent mode active (${appSettings.prayerSilentDurationMinutes}m) 🔇",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                } else {
                                                    Toast.makeText(
                                                        context,
                                                        if (isArabic) "يرجى السماح بإذن عدم الإزعاج من الإعدادات" else "Please grant DND permission in Settings",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isSilentModeActivatedNow) Color(0xFF10B981).copy(alpha = 0.22f) else badgeColor.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, if (isSilentModeActivatedNow) Color(0xFF34D399) else badgeColor),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .testTag("iqama_khushu_toggle")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 9.dp, horizontal = 12.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = if (isSilentModeActivatedNow) Icons.Default.CheckCircle else Icons.Default.VolumeOff,
                                                    contentDescription = null,
                                                    tint = if (isSilentModeActivatedNow) Color(0xFF34D399) else badgeColor,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (isSilentModeActivatedNow) {
                                                        if (isArabic) "✅ وضع الخشوع مفعّل (${appSettings.prayerSilentDurationMinutes} دقيقة)"
                                                        else "✅ Khushu Silent Active (${appSettings.prayerSilentDurationMinutes}m)"
                                                    } else {
                                                        if (isArabic) "🔇 تفعيل وضع الخشوع (صامت ${appSettings.prayerSilentDurationMinutes} د)"
                                                        else "🔇 Activate Khushu Silent Mode (${appSettings.prayerSilentDurationMinutes}m)"
                                                    },
                                                    color = Color.White,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 11.5.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // =================================================================
                            // 3. APPROACHING PRAYER SCREEN: Interactive Prep Checklist & Sunan
                            // =================================================================
                            AlertScreenType.APPROACHING_PRAYER -> {
                                val currentPrep = preparationSunanList[approachingSlideIdx.coerceIn(preparationSunanList.indices)]
                                Card(
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = skyPalette.cardSurface.copy(alpha = 0.90f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.3.dp, glassCardBorderBrush, RoundedCornerShape(24.dp))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            PrepChecklistPill(
                                                label = if (isArabic) "💧 الوضوء" else "💧 Wudu",
                                                isChecked = wuduChecked,
                                                accentColor = badgeColor,
                                                onClick = {
                                                    wuduChecked = !wuduChecked
                                                    HapticHelper.vibrateTick(context)
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                            PrepChecklistPill(
                                                label = if (isArabic) "🪥 السواك" else "🪥 Siwak",
                                                isChecked = siwakChecked,
                                                accentColor = badgeColor,
                                                onClick = {
                                                    siwakChecked = !siwakChecked
                                                    HapticHelper.vibrateTick(context)
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                            PrepChecklistPill(
                                                label = if (isArabic) "🕌 المصلى" else "🕌 Mosque",
                                                isChecked = musallaChecked,
                                                accentColor = badgeColor,
                                                onClick = {
                                                    musallaChecked = !musallaChecked
                                                    HapticHelper.vibrateTick(context)
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(Color.White.copy(alpha = 0.06f))
                                                .border(1.dp, badgeColor.copy(alpha = 0.36f), RoundedCornerShape(16.dp))
                                                .clickable {
                                                    approachingSlideIdx = (approachingSlideIdx + 1) % preparationSunanList.size
                                                    HapticHelper.vibrateTick(context)
                                                }
                                                .padding(14.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            AnimatedContent(
                                                targetState = currentPrep,
                                                transitionSpec = {
                                                    fadeIn(animationSpec = tween(260)) togetherWith fadeOut(animationSpec = tween(200))
                                                },
                                                label = "PrepSunnahCard"
                                            ) { prep ->
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = prep.first,
                                                            color = GoldAccentLight,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontSize = 11.5.sp
                                                        )
                                                        Text(
                                                            text = if (isArabic) "التالي (${approachingSlideIdx + 1}/${preparationSunanList.size}) 👆" else "Next (${approachingSlideIdx + 1}/${preparationSunanList.size})",
                                                            color = Color.White.copy(alpha = 0.6f),
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                    }
                                                    Text(
                                                        text = prep.second,
                                                        style = MaterialTheme.typography.titleMedium.copy(
                                                            fontFamily = if (isArabic) AmiriFontFamily else null,
                                                            color = Color.White,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = if (isArabic) 18.5.sp else 13.5.sp,
                                                            lineHeight = if (isArabic) 28.sp else 20.sp,
                                                            textAlign = TextAlign.Center
                                                        )
                                                    )
                                                    Text(
                                                        text = prep.third,
                                                        color = GoldAccentLight,
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }

                                        Text(
                                            text = if (isArabic) sunnahSummary.fullNoteAr else sunnahSummary.fullNoteEn,
                                            color = GoldAccentLight.copy(alpha = 0.92f),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            // =================================================================
                            // 4. QIYAM & SUHOOR ALARM SCREEN
                            // =================================================================
                            AlertScreenType.QIYAM_ALARM -> {
                                Card(
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = skyPalette.cardSurface.copy(alpha = 0.92f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.3.dp, glassCardBorderBrush, RoundedCornerShape(24.dp))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(Color.White.copy(alpha = 0.07f))
                                                .padding(3.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                onClick = { qiyamTabIdx = 0 },
                                                shape = RoundedCornerShape(11.dp),
                                                color = if (qiyamTabIdx == 0) badgeColor else Color.Transparent,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = if (isArabic) "🌌 بشارة الثلث الأخير" else "🌌 Last Third Hadith",
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (qiyamTabIdx == 0) Color(0xFF071926) else Color.White.copy(alpha = 0.82f),
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(vertical = 7.dp)
                                                )
                                            }
                                            Surface(
                                                onClick = { qiyamTabIdx = 1 },
                                                shape = RoundedCornerShape(11.dp),
                                                color = if (qiyamTabIdx == 1) badgeColor else Color.Transparent,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = if (isArabic) "🤲 ذكر الاستيقاظ والسحور" else "🤲 Waking & Suhoor Dua",
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (qiyamTabIdx == 1) Color(0xFF071926) else Color.White.copy(alpha = 0.82f),
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(vertical = 7.dp)
                                                )
                                            }
                                        }

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(Color.White.copy(alpha = 0.06f))
                                                .border(1.dp, badgeColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                                .padding(14.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (qiyamTabIdx == 0) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = if (isArabic) {
                                                            "«يَنْزِلُ رَبُّنَا تَبَارَكَ وَتَعَالَى كُلَّ لَيْلَةٍ إِلَى السَّمَاءِ الدُّنْيَا حِينَ يَبْقَى ثُلُثُ اللَّيْلِ الآخِرُ يَقُولُ: مَنْ يَدْعُونِي فَأَسْتَجِيبَ لَهُ، مَنْ يَسْأَلُنِي فَأُعْطِيَهُ، مَنْ يَسْتَغْفِرُنِي فَأَغْفِرَ لَهُ»"
                                                        } else {
                                                            "Our Lord descends every night to the lowest heaven when the last third of the night remains, saying: Who calls upon Me that I may answer him? Who seeks My forgiveness that I may forgive him?"
                                                        },
                                                        style = MaterialTheme.typography.titleMedium.copy(
                                                            fontFamily = if (isArabic) AmiriFontFamily else null,
                                                            color = Color.White,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = if (isArabic) 18.sp else 13.5.sp,
                                                            lineHeight = if (isArabic) 27.sp else 20.sp,
                                                            textAlign = TextAlign.Center
                                                        )
                                                    )
                                                    Text(
                                                        text = if (isArabic) "متفق عليه • البخاري ومسلم" else "Sahih Al-Bukhari & Muslim",
                                                        color = GoldAccentLight,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            } else {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = if (isArabic) {
                                                            "«لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلَا إِلَهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ، اللَّهُمَّ اغْفِرْ لِي»"
                                                        } else {
                                                            "None has the right to be worshipped but Allah alone; Glory be to Allah, Praise be to Allah, Allah is the Greatest. O Allah, forgive me."
                                                        },
                                                        style = MaterialTheme.typography.titleMedium.copy(
                                                            fontFamily = if (isArabic) AmiriFontFamily else null,
                                                            color = Color.White,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = if (isArabic) 18.sp else 13.5.sp,
                                                            lineHeight = if (isArabic) 27.sp else 20.sp,
                                                            textAlign = TextAlign.Center
                                                        )
                                                    )
                                                    Text(
                                                        text = if (isArabic) "«تَسَحَّرُوا فَإِنَّ فِي السَّحُورِ بَرَكَةً» • متفق عليه" else "Take Suhoor, for indeed there is blessing in Suhoor • Bukhari & Muslim",
                                                        color = GoldAccentLight,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }

                                        Surface(
                                            onClick = {
                                                saharIstighfarCount++
                                                HapticHelper.vibrateTick(context)
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = badgeColor.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("qiyam_istighfar_counter")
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
                                                        text = if (isArabic) "📿 استغفار الأسحار ﴿وَبِالْأَسْحَارِ هُمْ يَسْتَغْفِرُونَ﴾" else "📿 Pre-Dawn Istighfar Counter",
                                                        color = GoldAccentLight,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 11.5.sp
                                                    )
                                                    Text(
                                                        text = if (isArabic) "اضغط للاستغفار: «أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ»" else "Tap: Astaghfirullah Al-'Azim wa atubu ilayh",
                                                        color = Color.White.copy(alpha = 0.85f),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = badgeColor,
                                                    modifier = Modifier.padding(start = 8.dp)
                                                ) {
                                                    Text(
                                                        text = "$saharIstighfarCount",
                                                        color = Color(0xFF071926),
                                                        fontWeight = FontWeight.Black,
                                                        fontSize = 14.sp,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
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
                    // ELEGANT FRAMELESS MUEZZIN ATTRIBUTION FOOTER (Informational Only)
                    // =========================================================================
                    val soundDisplayTitle = if (isArabic) effectiveSound.titleAr else effectiveSound.titleEn
                    val attributionPrefixAr = if (effectiveSound == SoundType.IFTAR_CANNON) "فيديو وصوت" else "بصوت"
                    val attributionPrefixEn = if (effectiveSound == SoundType.IFTAR_CANNON) "Video & Sound" else "Reciter"
                    val muezzinLabel = if (audioFinishedPlaying && autoDismissCountdownSec != null) {
                        if (isArabic) "$attributionPrefixAr: $soundDisplayTitle  •  يُغلق خلال ${autoDismissCountdownSec}ث"
                        else "$attributionPrefixEn: $soundDisplayTitle  •  Closing ${autoDismissCountdownSec}s"
                    } else {
                        if (isArabic) "$attributionPrefixAr: $soundDisplayTitle" else "$attributionPrefixEn: $soundDisplayTitle"
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                                .testTag("alert_sound_attribution_label")
                        ) {
                            Icon(
                                imageVector = if (isAudioPlaying) Icons.Default.GraphicEq else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = if (isAudioPlaying) badgeColor else GoldAccentLight.copy(alpha = 0.85f),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = muezzinLabel,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = if (isArabic) AmiriFontFamily else null,
                                    color = GoldAccentLight,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (isAudioPlaying || effectiveElapsedMs > 0L) {
                            LinearProgressIndicator(
                                progress = { playbackFraction },
                                modifier = Modifier
                                    .fillMaxWidth(0.46f)
                                    .height(2.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = badgeColor.copy(alpha = 0.85f),
                                trackColor = Color.White.copy(alpha = 0.12f)
                            )
                        }
                    }

                    // =========================================================================
                    // QUICK SHORTCUTS STRIP: Qibla & Post-Prayer Azkar
                    // =========================================================================
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = {
                                dismissAndCancelNotification()
                                onOpenQibla()
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, GoldAccentLight.copy(alpha = 0.38f)),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("alert_open_qibla_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isArabic) "🧭 القبلة ($qiblaDirectionLabel)" else "🧭 Qibla ($qiblaDirectionLabel)",
                                    color = GoldAccentLight,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                dismissAndCancelNotification()
                                onOpenAzkar()
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.38f)),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("alert_open_azkar_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isArabic) "📿 أذكار الصلاة" else "📿 Post-Prayer Azkar",
                                    color = Color.White,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // =========================================================================
                    // ZONE 4: FLOATING BOTTOM ACTION DOCK
                    // =========================================================================
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFF040D18).copy(alpha = 0.78f),
                        border = BorderStroke(1.2.dp, badgeColor.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (screenType == AlertScreenType.QIYAM_ALARM) {
                                OutlinedButton(
                                    onClick = {
                                        PrayerAlarmScheduler.scheduleQiyamSnoozeAlarm(context, 5)
                                        Toast.makeText(
                                            context,
                                            if (isArabic) "⏰ تم ضبط غفوة السحور والقيام بعد ٥ دقائق"
                                            else "⏰ Suhoor/Qiyam alarm snoozed for 5 minutes",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        stopAthanAndCancelNotification()
                                        dismissAndCancelNotification()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.4.dp, badgeColor),
                                    modifier = Modifier
                                        .weight(0.95f)
                                        .minimumInteractiveComponentSize()
                                        .height(50.dp)
                                        .testTag("alert_snooze_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Alarm,
                                        contentDescription = null,
                                        tint = badgeColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isArabic) "غفوة ٥ د" else "Snooze 5m",
                                        maxLines = 1,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = badgeColor,
                                            fontSize = 12.5.sp
                                        )
                                    )
                                }
                            } else if (screenType == AlertScreenType.APPROACHING_PRAYER) {
                                OutlinedButton(
                                    onClick = {
                                        PrayerAlarmScheduler.scheduleApproachingSnoozeAlarm(context, prayerType, 5)
                                        PrayerNotificationHelper.cancelAlertNotification(context, prayerType, screenType)
                                        Toast.makeText(
                                            context,
                                            if (isArabic) "⏰ تم ضبط غفوة الاقتراب بعد ٥ دقائق"
                                            else "⏰ Approaching alert snoozed for 5m",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        val keepTawashihPlaying = currentlyPlayingSound?.category == SoundCategory.TAWASHIH
                                        if (!keepTawashihPlaying) {
                                            stopAthanAndCancelNotification()
                                        }
                                        dismissAndCancelNotification()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.4.dp, badgeColor),
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .minimumInteractiveComponentSize()
                                        .height(50.dp)
                                        .testTag("alert_approaching_snooze_button")
                                ) {
                                    Text(
                                        text = if (isArabic) "⏰ غفوة ٥ د" else "⏰ Snooze 5m",
                                        maxLines = 1,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = badgeColor,
                                            fontSize = 12.sp
                                        )
                                    )
                                }
                                if (isAudioPlaying) {
                                    OutlinedButton(
                                        onClick = { stopAthanAndCancelNotification() },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.45f)),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .height(50.dp)
                                            .testTag("alert_mute_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VolumeOff,
                                            contentDescription = if (isArabic) "كتم الصوت" else "Mute Audio",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            } else if (isAudioPlaying) {
                                OutlinedButton(
                                    onClick = {
                                        stopAthanAndCancelNotification()
                                        if (screenType == AlertScreenType.ATHAN) {
                                            showPostAthanDuaTab = true
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.4.dp, badgeColor),
                                    modifier = Modifier
                                        .weight(0.95f)
                                        .minimumInteractiveComponentSize()
                                        .height(50.dp)
                                        .testTag("alert_mute_button")
                                ) {
                                    Text(
                                        text = if (isArabic) "🔇 كتم الصوت" else "🔇 Mute Audio",
                                        maxLines = 1,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = badgeColor,
                                            fontSize = 12.5.sp
                                        )
                                    )
                                }
                            } else if (screenType == AlertScreenType.ATHAN || screenType == AlertScreenType.IQAMA) {
                                OutlinedButton(
                                    onClick = {
                                        val ok = PrayerAlarmReceiver.activateAutoSilentForPrayer(
                                            context = context,
                                            durationMinutes = appSettings.prayerSilentDurationMinutes,
                                            isArabic = isArabic
                                        )
                                        if (ok) {
                                            isSilentModeActivatedNow = true
                                            Toast.makeText(
                                                context,
                                                if (isArabic) "تم تفعيل وضع الخشوع الصامت (${appSettings.prayerSilentDurationMinutes} د) 🔇"
                                                else "Silent mode active (${appSettings.prayerSilentDurationMinutes}m) 🔇",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } else {
                                            Toast.makeText(
                                                context,
                                                if (isArabic) "يرجى منح إذن عدم الإزعاج من الإعدادات" else "Please grant DND permission",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.4.dp, if (isSilentModeActivatedNow) Color(0xFF34D399) else badgeColor),
                                    modifier = Modifier
                                        .weight(0.95f)
                                        .minimumInteractiveComponentSize()
                                        .height(50.dp)
                                        .testTag("alert_khushu_button")
                                ) {
                                    Text(
                                        text = if (isSilentModeActivatedNow) {
                                            if (isArabic) "✅ الخشوع مفعّل" else "✅ Silent On"
                                        } else {
                                            if (isArabic) "🔇 وضع الخشوع" else "🔇 Khushu Mode"
                                        },
                                        maxLines = 1,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isSilentModeActivatedNow) Color(0xFF34D399) else badgeColor,
                                            fontSize = 12.5.sp
                                        )
                                    )
                                }
                            }

                            val primaryBtnLabel = when (screenType) {
                                AlertScreenType.ATHAN -> if (isArabic) "تلبية النداء وتسجيل 🕌" else "Answer & Log 🕌"
                                AlertScreenType.IQAMA -> if (isArabic) "صلّيتُ في جماعة ✅" else "Prayed in Jama'ah ✅"
                                AlertScreenType.APPROACHING_PRAYER -> if (isArabic) "استعددتُ للصلاة ✅" else "Ready for Prayer ✅"
                                AlertScreenType.QIYAM_ALARM -> if (isArabic) "استيقظتُ للقيام 🌟" else "Awake for Qiyam 🌟"
                            }
                            Button(
                                onClick = {
                                    when (screenType) {
                                        AlertScreenType.IQAMA -> markWorshipCompletedAndToast(inMosque = true)
                                        AlertScreenType.ATHAN -> markWorshipCompletedAndToast(inMosque = false)
                                        AlertScreenType.QIYAM_ALARM -> markWorshipCompletedAndToast(inMosque = false)
                                        AlertScreenType.APPROACHING_PRAYER -> HapticHelper.vibrateCompletion(context)
                                    }
                                    stopAthanAndCancelNotification()
                                    dismissAndCancelNotification()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = badgeColor),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.25f)
                                    .minimumInteractiveComponentSize()
                                    .height(50.dp)
                                    .testTag("alert_primary_action_button")
                            ) {
                                Text(
                                    text = primaryBtnLabel,
                                    maxLines = 1,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF071926),
                                        fontSize = 13.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (useDialogWrapper) {
        Dialog(
            onDismissRequest = dismissAndCancelNotification,
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
                dismissOnBackPress = true,
                dismissOnClickOutside = false
            )
        ) {
            alertBodyContent()
        }
    } else {
        BackHandler(onBack = dismissAndCancelNotification)
        alertBodyContent()
    }
}

@Composable
private fun PrepChecklistPill(
    label: String,
    isChecked: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isChecked) Color(0xFF10B981).copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f),
        border = BorderStroke(
            width = 1.dp,
            color = if (isChecked) Color(0xFF34D399) else accentColor.copy(alpha = 0.45f)
        ),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isChecked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
            }
            Text(
                text = label,
                color = if (isChecked) Color(0xFFD1FAE5) else Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }
}
