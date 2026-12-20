package com.example

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.audio.AudioSynthService
import com.example.data.SettingsDataStore
import com.example.model.AlertScreenType
import com.example.model.AppLanguage
import com.example.model.NotificationMethod
import com.example.model.PrayerType
import com.example.model.SoundType
import com.example.ui.components.PrayerAlertOverlayDialog
import com.example.ui.theme.MyApplicationTheme

class LockScreenActivity : ComponentActivity() {

    private var screenWakeLock: android.os.PowerManager.WakeLock? = null
    private var activePrayerType: PrayerType? = null
    private var activeAlertScreenType: AlertScreenType? = null
    private var activeResolvedSoundId: String? = null
    private var activeAthanTimestamp: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        volumeControlStream = android.media.AudioManager.STREAM_ALARM
        enableEdgeToEdge()
        configureKeepScreenOnAndWakeLock(intent)
        AudioSynthService.init(applicationContext)
        renderAlertContent(intent)
    }

    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        val keyCode = event.keyCode
        if (keyCode == android.view.KeyEvent.KEYCODE_VOLUME_UP || keyCode == android.view.KeyEvent.KEYCODE_VOLUME_DOWN) {
            if (event.action == android.view.KeyEvent.ACTION_DOWN) {
                val isVolumeUp = keyCode == android.view.KeyEvent.KEYCODE_VOLUME_UP
                if (!AudioSynthService.handleHardwareVolumeKey(this, isVolumeUp)) {
                    val audioManager = getSystemService(android.content.Context.AUDIO_SERVICE) as? android.media.AudioManager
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
        return super.dispatchKeyEvent(event)
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        configureKeepScreenOnAndWakeLock(intent)
        renderAlertContent(intent)
    }

    private fun configureKeepScreenOnAndWakeLock(activeIntent: android.content.Intent?) {
        val lastDispatched = AudioSynthService.lastDispatchedPrayerAlert
        val intentAlertTypeStr = activeIntent?.getStringExtra("EXTRA_ALERT_SCREEN_TYPE")
        val resolvedAlertType = intentAlertTypeStr?.let {
            try { AlertScreenType.valueOf(it) } catch (_: Throwable) { null }
        } ?: lastDispatched?.alertScreenType ?: activeAlertScreenType ?: AlertScreenType.ATHAN

        val allowDeviceScreenTimeout =
            resolvedAlertType == AlertScreenType.APPROACHING_PRAYER ||
                resolvedAlertType == AlertScreenType.QIYAM_ALARM

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                setShowWhenLocked(true)
                setTurnScreenOn(true)
                if (allowDeviceScreenTimeout) {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            } else {
                @Suppress("DEPRECATION")
                if (allowDeviceScreenTimeout) {
                    window.addFlags(
                        WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                    )
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.addFlags(
                        WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                    )
                }
            }
        } catch (e: Throwable) {
            e.printStackTrace()
        }

        try {
            val pm = getSystemService(android.content.Context.POWER_SERVICE) as? android.os.PowerManager
            if (screenWakeLock?.isHeld == true) {
                screenWakeLock?.release()
            }
            val wakeDurationMs = if (allowDeviceScreenTimeout) {
                3_000L // Wake screen initially then allow device screen timeout to turn it off while audio continues
            } else {
                10 * 60 * 1000L // Keep screen bright for up to 10 minutes during Adhan/Iqama
            }
            @Suppress("DEPRECATION")
            screenWakeLock = pm?.newWakeLock(
                android.os.PowerManager.SCREEN_BRIGHT_WAKE_LOCK or
                    android.os.PowerManager.ACQUIRE_CAUSES_WAKEUP or
                    android.os.PowerManager.ON_AFTER_RELEASE,
                "omar:LockScreenActivityBrightWakeLock"
            )?.apply {
                setReferenceCounted(false)
                acquire(wakeDurationMs)
            }
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    private fun renderAlertContent(activeIntent: android.content.Intent?) {
        val lastDispatched = AudioSynthService.lastDispatchedPrayerAlert
        val intentAlertTypeStr = activeIntent?.getStringExtra("EXTRA_ALERT_SCREEN_TYPE")
        val intentPrayerTypeStr = activeIntent?.getStringExtra("EXTRA_ATHAN_PRAYER_TYPE")
        val intentResolvedSoundId = activeIntent?.getStringExtra("EXTRA_RESOLVED_SOUND_ID")
        val intentTimestamp = activeIntent?.getLongExtra("EXTRA_ATHAN_TIMESTAMP", 0L) ?: 0L

        val initialSettings = SettingsDataStore(applicationContext).loadSettings()
        val fallbackPrayerFromSchedule = try {
            val zId = try {
                java.time.ZoneId.of(initialSettings.customTimeZoneId)
            } catch (_: Throwable) {
                java.time.ZoneId.systemDefault()
            }
            val nowSec = java.time.LocalTime.now(zId).toSecondOfDay()
            val sched = com.example.calculator.PrayerTimeCalculator.calculatePrayerTimes(
                date = java.time.LocalDate.now(zId),
                latitude = initialSettings.customLatitude,
                longitude = initialSettings.customLongitude,
                timeZoneId = initialSettings.customTimeZoneId,
                settings = initialSettings
            )
            sched.prayers
                .filter { it.type != PrayerType.SUNRISE }
                .minByOrNull { kotlin.math.abs(it.time.toSecondOfDay() - nowSec) }
                ?.type
        } catch (_: Throwable) {
            null
        }

        val prayerType = intentPrayerTypeStr?.let {
            try { PrayerType.valueOf(it) } catch (_: Throwable) { null }
        } ?: lastDispatched?.prayerType ?: fallbackPrayerFromSchedule ?: activePrayerType ?: PrayerType.DHUHR

        val alertScreenType = intentAlertTypeStr?.let {
            try { AlertScreenType.valueOf(it) } catch (_: Throwable) { null }
        } ?: lastDispatched?.alertScreenType ?: activeAlertScreenType ?: AlertScreenType.ATHAN

        val resolvedSoundId = intentResolvedSoundId ?: lastDispatched?.resolvedSound?.id ?: activeResolvedSoundId
        val resolvedAthanTimestamp = if (intentTimestamp > 0L) {
            intentTimestamp
        } else if (lastDispatched != null && lastDispatched.timestamp > 0L) {
            lastDispatched.timestamp
        } else {
            activeAthanTimestamp
        }

        activePrayerType = prayerType
        activeAlertScreenType = alertScreenType
        activeResolvedSoundId = resolvedSoundId
        activeAthanTimestamp = resolvedAthanTimestamp

        // Consume any pending in-app alert event so MainActivity does NOT open a second duplicate dialog underneath LockScreenActivity
        AudioSynthService.consumePrayerAlertEvent()

        setContent {
            val settings = remember { SettingsDataStore(applicationContext).loadSettings() }
            val isAudioPlaying by AudioSynthService.isPlaying.collectAsState()
            val currentlyPlayingSound by AudioSynthService.currentlyPlayingSound.collectAsState()

            val setting = settings.getSettingForPrayer(prayerType)
            val zoneId = remember(settings.customTimeZoneId) {
                try {
                    java.time.ZoneId.of(settings.customTimeZoneId)
                } catch (_: Throwable) {
                    java.time.ZoneId.systemDefault()
                }
            }
            val calculatedTargetTime = remember(settings, prayerType, zoneId) {
                try {
                    val todaySchedule = com.example.calculator.PrayerTimeCalculator.calculatePrayerTimes(
                        date = java.time.LocalDate.now(zoneId),
                        latitude = settings.customLatitude,
                        longitude = settings.customLongitude,
                        timeZoneId = settings.customTimeZoneId,
                        settings = settings
                    )
                    val matchedTime = todaySchedule.prayers.find { it.type == prayerType }?.time
                    val now = java.time.LocalTime.now(zoneId)
                    if (matchedTime != null && matchedTime.isAfter(now)) {
                        matchedTime
                    } else {
                        now.plusMinutes(setting.reminderMinutesBefore.toLong().coerceAtLeast(1L))
                    }
                } catch (_: Throwable) {
                    java.time.LocalTime.now(zoneId).plusMinutes(setting.reminderMinutesBefore.toLong().coerceAtLeast(1L))
                }
            }
            val isRamadanNow = com.example.data.SacredSeasonsDatabase.isRamadanActiveOrPreviewed(settings)
            val explicitSound = resolvedSoundId?.let { id -> SoundType.entries.find { it.id == id } }
            val designatedSound = explicitSound ?: when (alertScreenType) {
                AlertScreenType.ATHAN -> settings.resolveAthanSoundForPrayer(prayerType, isRamadan = isRamadanNow)
                AlertScreenType.IQAMA -> setting.selectedIqamaSound
                AlertScreenType.APPROACHING_PRAYER -> setting.selectedReminderSound
                AlertScreenType.QIYAM_ALARM -> settings.qiyamAlarmSound
            }
            val initialSound = when {
                designatedSound == SoundType.MUTE -> SoundType.MUTE
                alertScreenType == AlertScreenType.QIYAM_ALARM -> designatedSound
                alertScreenType == AlertScreenType.IQAMA -> {
                    if (designatedSound.category == com.example.model.SoundCategory.IQAMA ||
                        designatedSound.category == com.example.model.SoundCategory.SEASONAL ||
                        designatedSound.category == com.example.model.SoundCategory.PRE_REMINDER
                    ) designatedSound else SoundType.IQAMA_FULL
                }
                alertScreenType == AlertScreenType.APPROACHING_PRAYER -> {
                    if (designatedSound.category == com.example.model.SoundCategory.PRE_REMINDER ||
                        designatedSound.category == com.example.model.SoundCategory.TAWASHIH ||
                        designatedSound.category == com.example.model.SoundCategory.SEASONAL ||
                        designatedSound.category == com.example.model.SoundCategory.OTHER
                    ) designatedSound else SoundType.ALERT_PRE_FAJR
                }
                else -> {
                    if (designatedSound.category == com.example.model.SoundCategory.SEASONAL) {
                        designatedSound
                    } else if (prayerType == PrayerType.MAGHRIB && isRamadanNow && !settings.preserveCustomMuezzinInRamadanMaghrib) {
                        SoundType.ATHAN_EGYPT
                    } else if (designatedSound.category == com.example.model.SoundCategory.ATHAN) {
                        designatedSound
                    } else {
                        settings.resolveAthanSoundForPrayer(prayerType, isRamadan = isRamadanNow)
                    }
                }
            }

            val activeSound = androidx.compose.runtime.remember(prayerType, alertScreenType, initialSound, currentlyPlayingSound, isAudioPlaying) {
                val playing = currentlyPlayingSound
                if (isAudioPlaying && playing != null) {
                    playing
                } else {
                    playing ?: initialSound
                }
            }

            val athanTimestamp = resolvedAthanTimestamp
            var hasCheckedInitialAudio by androidx.compose.runtime.remember(athanTimestamp, prayerType, alertScreenType) {
                mutableStateOf(false)
            }

            // Ensure audio is playing ONLY once when the alarm first opens if it wasn't already started by PrayerAlarmReceiver
            LaunchedEffect(initialSound, athanTimestamp) {
                AudioSynthService.consumePrayerAlertEvent()
                if (hasCheckedInitialAudio) return@LaunchedEffect
                hasCheckedInitialAudio = true

                val elapsedMs = if (athanTimestamp > 0L) System.currentTimeMillis() - athanTimestamp else 0L
                val isFreshAlarmStart = athanTimestamp <= 0L || elapsedMs in -10_000L..45_000L
                val alreadyFinished = AudioSynthService.hasAthanCompletedSince(athanTimestamp)
                val method = when (alertScreenType) {
                    AlertScreenType.APPROACHING_PRAYER -> setting.reminderMethod
                    AlertScreenType.QIYAM_ALARM -> NotificationMethod.SOUND_AND_VIBRATION
                    else -> setting.notificationMethod
                }
                val vol = if (alertScreenType == AlertScreenType.QIYAM_ALARM || alertScreenType == AlertScreenType.APPROACHING_PRAYER) {
                    settings.notificationVolume
                } else {
                    settings.azanVolume
                }

                if (isFreshAlarmStart && !alreadyFinished && method == NotificationMethod.SOUND_AND_VIBRATION && activeSound != SoundType.MUTE) {
                    val liveSound = AudioSynthService.currentlyPlayingSound.value ?: currentlyPlayingSound
                    val livePlaying = AudioSynthService.isPlaying.value || isAudioPlaying
                    if (!livePlaying &&
                        liveSound != SoundType.DUA_AFTER_ATHAN &&
                        liveSound?.category != com.example.model.SoundCategory.TAWASHIH &&
                        liveSound?.category != com.example.model.SoundCategory.SEASONAL
                    ) {
                        val isRamadanMaghribAdhan = alertScreenType == AlertScreenType.ATHAN &&
                            prayerType == PrayerType.MAGHRIB &&
                            settings.isIftarCannonEnabled &&
                            isRamadanNow &&
                            !settings.preserveCustomMuezzinInRamadanMaghrib

                        if (isRamadanMaghribAdhan || activeSound == SoundType.IFTAR_CANNON) {
                            AudioSynthService.playSoundWithChainedFollowUpAndContext(
                                context = applicationContext,
                                firstSound = SoundType.IFTAR_CANNON,
                                followUpSound = SoundType.ATHAN_EGYPT,
                                volume = vol,
                                customTitle = "💥 مدفع الإفطار وأذان المغرب • الشيخ محمد رفعت"
                            )
                        } else {
                            AudioSynthService.playSoundWithContext(applicationContext, activeSound, vol)
                        }
                    }
                }
            }

            MyApplicationTheme(darkTheme = settings.isDarkTheme, themeColor = settings.appThemeColor) {
                val timeOfDayGradient = remember(prayerType) {
                    when (prayerType) {
                        PrayerType.FAJR -> androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(Color(0xFF06162E), Color(0xFF143D5C), Color(0xFF0A2036))
                        )
                        PrayerType.SUNRISE -> androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(Color(0xFF1B1942), Color(0xFF6B3A2C), Color(0xFF0D2338))
                        )
                        PrayerType.DHUHR -> androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(Color(0xFF061B30), Color(0xFF12465D), Color(0xFF071A2E))
                        )
                        PrayerType.ASR -> androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(Color(0xFF1E1D3B), Color(0xFF3A355E), Color(0xFF0A2338))
                        )
                        PrayerType.MAGHRIB -> androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(Color(0xFF281232), Color(0xFF4F2442), Color(0xFF091B30))
                        )
                        PrayerType.ISHA -> androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(Color(0xFF040D1C), Color(0xFF0D233D), Color(0xFF061426))
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(timeOfDayGradient)
                ) {
                    PrayerAlertOverlayDialog(
                        prayerType = prayerType,
                        screenType = alertScreenType,
                        muezzinSound = activeSound,
                        targetPrayerTime = calculatedTargetTime,
                        isArabic = settings.language == AppLanguage.ARABIC,
                        isAudioPlaying = isAudioPlaying,
                        currentlyPlayingSound = currentlyPlayingSound,
                        settings = settings,
                        onPlaySeasonalSound = { seasonalSound ->
                            if (isAudioPlaying && currentlyPlayingSound == seasonalSound) {
                                AudioSynthService.stopSoundWithContext(applicationContext)
                            } else {
                                AudioSynthService.playSoundWithContext(applicationContext, seasonalSound, settings.azanVolume)
                            }
                        },
                        useDialogWrapper = false,
                        onStopAthan = {
                            com.example.service.PrayerNotificationHelper.cancelAlertNotification(applicationContext, prayerType, alertScreenType)
                            AudioSynthService.consumePrayerAlertEvent()
                            AudioSynthService.markAthanPlaybackCompleted()
                            AudioSynthService.stopSoundWithContext(applicationContext)
                        },
                        onToggleAudio = {
                            val vol = if (alertScreenType == AlertScreenType.QIYAM_ALARM || alertScreenType == AlertScreenType.APPROACHING_PRAYER) {
                                settings.notificationVolume
                            } else {
                                settings.azanVolume
                            }
                            if (isAudioPlaying) {
                                AudioSynthService.stopSoundWithContext(applicationContext)
                            } else {
                                val target = if (activeSound == SoundType.MUTE) SoundType.ATHAN_MAKKAH else activeSound
                                AudioSynthService.playSoundWithContext(applicationContext, target, vol)
                            }
                        },
                        onOpenQibla = {
                            com.example.service.PrayerNotificationHelper.cancelAlertNotification(applicationContext, prayerType, alertScreenType)
                            val launchIntent = android.content.Intent(this@LockScreenActivity, MainActivity::class.java).apply {
                                flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or
                                    android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                    android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
                                putExtra("EXTRA_NAV_TAB", "QIBLA")
                            }
                            startActivity(launchIntent)
                            finish()
                        },
                        onOpenAzkar = {
                            com.example.service.PrayerNotificationHelper.cancelAlertNotification(applicationContext, prayerType, alertScreenType)
                            val launchIntent = android.content.Intent(this@LockScreenActivity, MainActivity::class.java).apply {
                                flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or
                                    android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                    android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
                                putExtra("EXTRA_NAV_TAB", "AZKAR")
                                putExtra("EXTRA_AZKAR_CATEGORY", com.example.model.AzkarCategory.POST_PRAYER.name)
                            }
                            startActivity(launchIntent)
                            finish()
                        },
                        onDismiss = {
                            com.example.service.PrayerNotificationHelper.cancelAlertNotification(applicationContext, prayerType, alertScreenType)
                            AudioSynthService.consumePrayerAlertEvent()
                            AudioSynthService.markAthanPlaybackCompleted()
                            val keepTawashihPlaying = alertScreenType == AlertScreenType.APPROACHING_PRAYER &&
                                currentlyPlayingSound?.category == com.example.model.SoundCategory.TAWASHIH
                            if (!keepTawashihPlaying) {
                                AudioSynthService.stopSoundWithContext(applicationContext)
                                com.example.service.PrayerWakeLockManager.releaseAll()
                            }
                            try {
                                val vibrator = getSystemService(android.content.Context.VIBRATOR_SERVICE) as? android.os.Vibrator
                                vibrator?.cancel()
                            } catch (_: Throwable) {}
                            try {
                                if (screenWakeLock?.isHeld == true) {
                                    screenWakeLock?.release()
                                }
                            } catch (_: Throwable) {}
                            finish()
                        }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        try {
            if (screenWakeLock?.isHeld == true) {
                screenWakeLock?.release()
            }
        } catch (_: Throwable) {}
        try {
            val vibrator = getSystemService(android.content.Context.VIBRATOR_SERVICE) as? android.os.Vibrator
            vibrator?.cancel()
        } catch (_: Throwable) {}
        screenWakeLock = null
        super.onDestroy()
    }
}

