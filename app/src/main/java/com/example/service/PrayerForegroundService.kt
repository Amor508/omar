package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.calculator.PrayerTimeCalculator
import com.example.data.SettingsDataStore
import com.example.model.AppLanguage
import com.example.model.PersistentNotificationTheme
import com.example.model.PrayerType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import androidx.core.content.ContextCompat
import com.example.widget.OmarWidgetUpdater
import com.example.ui.widgets.PrayerWidget

class PrayerForegroundService : Service() {

    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.Default + serviceJob)
    private var lastWidgetUpdateMinute = -1

    private val channelId = "omar_foreground_service_active_v3"
    private val notificationId = 1001

    override fun onBind(intent: Intent?): IBinder? = null

    private var updateLoopJob: kotlinx.coroutines.Job? = null
    private var lastMinuteNotifUpdated: Int = -1

    private val screenAndTimeReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val act = intent?.action ?: return
            if (act == Intent.ACTION_SCREEN_ON) {
                PrayerNotificationHelper.recordScreenWake(this@PrayerForegroundService)
            }
            serviceScope.launch {
                try {
                    if (act == Intent.ACTION_USER_PRESENT) {
                        com.example.util.DirectBootStorage.syncOnAppStartOrBoot(this@PrayerForegroundService)
                    }
                    if (act == PowerManager.ACTION_DEVICE_IDLE_MODE_CHANGED ||
                        act == Intent.ACTION_TIME_CHANGED ||
                        act == Intent.ACTION_TIMEZONE_CHANGED
                    ) {
                        PrayerAlarmScheduler.scheduleAllPrayerAlarms(this@PrayerForegroundService, force = true)
                    }
                    updateOngoingNotification(forceNotificationRender = (act == Intent.ACTION_SCREEN_ON || act == Intent.ACTION_USER_PRESENT))
                } catch (_: Throwable) {}
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        try {
            val filter = android.content.IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_USER_PRESENT)
                addAction(Intent.ACTION_TIME_TICK)
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    addAction(PowerManager.ACTION_DEVICE_IDLE_MODE_CHANGED)
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(screenAndTimeReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                registerReceiver(screenAndTimeReceiver, filter)
            }
        } catch (_: Throwable) {}
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val initialNotif = buildNotification("عمر | مواقيت الصلاة والتشغيل الدائم", "جاري تحديث مواقيت الصلاة والعد التنازلي...")
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(notificationId, initialNotif, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
            } else {
                startForeground(notificationId, initialNotif)
            }
        } catch (e: Throwable) {
            e.printStackTrace()
            try {
                startForeground(notificationId, initialNotif)
            } catch (ex: Throwable) {
                ex.printStackTrace()
                stopSelf()
                return START_NOT_STICKY
            }
        }

        val action = intent?.action
        if (action == ACTION_STOP_SERVICE) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        if (action == "ACTION_REFRESH") {
            serviceScope.launch {
                try { updateOngoingNotification(forceNotificationRender = true) } catch (_: Throwable) {}
            }
            return START_STICKY
        }
        if (action == ACTION_QIBLA) {
            try {
                val openIntent = Intent(this, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    putExtra("EXTRA_NAV_TAB", "QIBLA")
                }
                startActivity(openIntent)
            } catch (e: Throwable) {
                e.printStackTrace()
            }
            return START_STICKY
        }
        if (action == ACTION_TOGGLE_MUTE) {
            isMuted = !isMuted
            serviceScope.launch {
                try { updateOngoingNotification(forceNotificationRender = true) } catch (_: Throwable) {}
            }
            return START_STICKY
        }

        if (updateLoopJob?.isActive != true) {
            updateLoopJob = serviceScope.launch {
                while (isActive) {
                    try {
                        updateOngoingNotification(forceNotificationRender = false)
                    } catch (_: Throwable) {}
                    val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
                    val isInteractive = pm?.isInteractive ?: true
                    val delayMs = if (isInteractive) {
                        val sec = LocalTime.now().second
                        (((60 - sec).coerceIn(5, 60)) * 1000L) + 150L
                    } else {
                        // While screen is off, Hardware AlarmManager handles exact alerts; avoid aggressive CPU polling
                        60_000L
                    }
                    delay(delayMs)
                }
            }
        } else {
            serviceScope.launch {
                try { updateOngoingNotification(forceNotificationRender = true) } catch (_: Throwable) {}
            }
        }

        return START_STICKY
    }

    private fun dispatchPrayerAlarmInProcess(alarmIntent: Intent) {
        CoroutineScope(Dispatchers.Main.immediate).launch {
            try {
                PrayerAlarmReceiver().onReceive(applicationContext, alarmIntent)
            } catch (e: Throwable) {
                e.printStackTrace()
                try {
                    sendBroadcast(alarmIntent)
                } catch (_: Throwable) {}
            }
        }
    }

    private fun checkAndTriggerDueAlarmsIfNeeded(
        settings: com.example.model.AppSettings,
        schedule: com.example.model.PrayerDaySchedule,
        date: LocalDate,
        zoneId: ZoneId
    ) {
        try {
            val nowMillis = System.currentTimeMillis()
            val dedupPrefs = com.example.util.DirectBootStorage.getSharedPreferences(applicationContext, "omar_alarm_dedup_prefs")
            val dateKey = date.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)
            val worshipPrefs = com.example.util.DirectBootStorage.getSharedPreferences(applicationContext, "worship_tracker_prefs")
            val delayMins = settings.prayerReminderMinutes.coerceIn(5, 120).toLong()

            val isFriday = date.dayOfWeek == java.time.DayOfWeek.FRIDAY

            for (prayer in schedule.prayers) {
                if (prayer.type == PrayerType.SUNRISE) continue
                val pSetting = settings.getSettingForPrayer(prayer.type)
                val prayerDateTime = java.time.LocalDateTime.of(date, prayer.time.withSecond(0).withNano(0))
                val prayerEpoch = prayerDateTime.atZone(zoneId).toInstant().toEpochMilli()
                val pNameAr = prayer.type.getDisplayNameAr(isFriday)
                val pNameEn = prayer.type.getDisplayNameEn(isFriday)

                // 0. Check Qiyam Al-Layl & Suhoor Alarm (before Fajr)
                if (prayer.type == PrayerType.FAJR && settings.isQiyamNightReminderEnabled && settings.qiyamMinutesBeforeFajr > 0) {
                    val qiyamEpoch = prayerDateTime.minusMinutes(settings.qiyamMinutesBeforeFajr.toLong())
                        .atZone(zoneId).toInstant().toEpochMilli()
                    val qiyamKey = "fired_v3_${date}_QIYAM_${prayer.type.name}_${qiyamEpoch / 60_000L}"
                    if (nowMillis in qiyamEpoch..(qiyamEpoch + 120_000L) && !dedupPrefs.getBoolean(qiyamKey, false)) {
                        val qiyamIntent = Intent(this, PrayerAlarmReceiver::class.java).apply {
                            action = PrayerAlarmScheduler.ACTION_QIYAM_ALARM
                            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE, prayer.type.name)
                            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_AR, pNameAr)
                            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_EN, pNameEn)
                            putExtra(PrayerAlarmScheduler.EXTRA_IS_QIYAM, true)
                            putExtra(PrayerAlarmScheduler.EXTRA_SCHEDULED_TIME, qiyamEpoch)
                            putExtra(PrayerAlarmScheduler.EXTRA_RESOLVED_SOUND_ID, settings.qiyamAlarmSound.id)
                            putExtra("EXTRA_TARGET_PRAYER_EPOCH", prayerEpoch)
                        }
                        dispatchPrayerAlarmInProcess(qiyamIntent)
                    }
                }

                if (!pSetting.enabled) continue

                // 1. Check Approaching Prayer Reminder
                if (settings.isPrePrayerEnabled && pSetting.reminderMinutesBefore > 0 &&
                    pSetting.reminderMethod != com.example.model.NotificationMethod.SILENT
                ) {
                    val preEpoch = prayerDateTime.minusMinutes(pSetting.reminderMinutesBefore.toLong())
                        .atZone(zoneId).toInstant().toEpochMilli()
                    val preKey = "fired_v3_${date}_PRE_PRAYER_${prayer.type.name}_${preEpoch / 60_000L}"
                    if (nowMillis in preEpoch..(preEpoch + 120_000L) && !dedupPrefs.getBoolean(preKey, false)) {
                        val preIntent = Intent(this, PrayerAlarmReceiver::class.java).apply {
                            action = PrayerAlarmScheduler.ACTION_PRE_PRAYER_ALARM
                            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE, prayer.type.name)
                            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_AR, pNameAr)
                            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_EN, pNameEn)
                            putExtra(PrayerAlarmScheduler.EXTRA_IS_PRE_PRAYER, true)
                            putExtra(PrayerAlarmScheduler.EXTRA_SCHEDULED_TIME, preEpoch)
                            putExtra(PrayerAlarmScheduler.EXTRA_RESOLVED_SOUND_ID, pSetting.selectedReminderSound.id)
                            putExtra("EXTRA_TARGET_PRAYER_EPOCH", prayerEpoch)
                        }
                        dispatchPrayerAlarmInProcess(preIntent)
                    }
                }

                // 1b. Check Immediate Pre-Adhan Direct Vocal Call (5–45s right before Adhan; 0s is chained inside Main Adhan)
                val immediateLeadSecs = settings.getImmediatePreAdhanLeadSecondsFor(prayer.type)
                if (settings.isImmediatePreAdhanEnabledFor(prayer.type) && immediateLeadSecs > 0) {
                    val immediateEpoch = prayerDateTime.minusSeconds(immediateLeadSecs.toLong())
                        .atZone(zoneId).toInstant().toEpochMilli()
                    val immediateKey = "fired_v3_${date}_IMMEDIATE_PRE_ATHAN_${prayer.type.name}_${immediateEpoch / 60_000L}"
                    if (nowMillis in immediateEpoch until (prayerEpoch - 1_500L) && !dedupPrefs.getBoolean(immediateKey, false)) {
                        val resolvedImmediate = settings.resolveImmediatePreAdhanSound(prayer.type, date.dayOfYear)
                        val immediateIntent = Intent(this, PrayerAlarmReceiver::class.java).apply {
                            action = PrayerAlarmScheduler.ACTION_IMMEDIATE_PRE_ATHAN_ALARM
                            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE, prayer.type.name)
                            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_AR, pNameAr)
                            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_EN, pNameEn)
                            putExtra(PrayerAlarmScheduler.EXTRA_IS_IMMEDIATE_PRE_ATHAN, true)
                            putExtra(PrayerAlarmScheduler.EXTRA_SCHEDULED_TIME, immediateEpoch)
                            putExtra(PrayerAlarmScheduler.EXTRA_RESOLVED_SOUND_ID, resolvedImmediate.id)
                            putExtra("EXTRA_TARGET_PRAYER_EPOCH", prayerEpoch)
                        }
                        dispatchPrayerAlarmInProcess(immediateIntent)
                    }
                }

                // 2. Check Tawashih (before Fajr, and optionally before Maghrib)
                val shouldCheckTawashih = settings.isTawashihEnabled && (
                    prayer.type == PrayerType.FAJR ||
                    (prayer.type == PrayerType.MAGHRIB && settings.isMaghribTawashihEnabled)
                )
                if (shouldCheckTawashih) {
                    val tawashihMins = if (prayer.type == PrayerType.MAGHRIB) {
                        settings.tawashihMinutesBeforeMaghrib
                    } else {
                        settings.tawashihMinutesBeforeFajr
                    }
                    val tawashihEpoch = prayerDateTime.minusMinutes(tawashihMins.toLong())
                        .atZone(zoneId).toInstant().toEpochMilli()
                    val tawashihKey = "fired_v3_${date}_TAWASHIH_${prayer.type.name}_${tawashihEpoch / 60_000L}"
                    if (nowMillis in tawashihEpoch..(tawashihEpoch + 120_000L) && !dedupPrefs.getBoolean(tawashihKey, false)) {
                        val resolvedTawashih = settings.resolveTawashihSound(date.dayOfYear, prayer.type)
                        val tawashihIntent = Intent(this, PrayerAlarmReceiver::class.java).apply {
                            action = PrayerAlarmScheduler.ACTION_TAWASHIH_ALARM
                            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE, prayer.type.name)
                            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_AR, pNameAr)
                            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_EN, pNameEn)
                            putExtra(PrayerAlarmScheduler.EXTRA_IS_TAWASHIH, true)
                            putExtra(PrayerAlarmScheduler.EXTRA_SCHEDULED_TIME, tawashihEpoch)
                            putExtra(PrayerAlarmScheduler.EXTRA_RESOLVED_SOUND_ID, resolvedTawashih.id)
                            putExtra("EXTRA_TARGET_PRAYER_EPOCH", prayerEpoch)
                        }
                        dispatchPrayerAlarmInProcess(tawashihIntent)
                    }
                }

                // 3. Check Main Adhan
                if (pSetting.notificationMethod != com.example.model.NotificationMethod.SILENT) {
                    val athanKey = "fired_v3_${date}_ATHAN_${prayer.type.name}_${prayerEpoch / 60_000L}"
                    if (nowMillis in prayerEpoch..(prayerEpoch + 120_000L) && !dedupPrefs.getBoolean(athanKey, false)) {
                        val isRamadanNow = com.example.data.SacredSeasonsDatabase.isRamadanActiveOrPreviewed(settings)
                        val resolvedAthan = settings.resolveAthanSoundForPrayer(prayer.type, date.dayOfYear, isRamadan = isRamadanNow)
                        val athanIntent = Intent(this, PrayerAlarmReceiver::class.java).apply {
                            action = PrayerAlarmScheduler.ACTION_PRAYER_ALARM
                            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE, prayer.type.name)
                            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_AR, pNameAr)
                            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_EN, pNameEn)
                            putExtra(PrayerAlarmScheduler.EXTRA_IS_PRE_PRAYER, false)
                            putExtra(PrayerAlarmScheduler.EXTRA_SCHEDULED_TIME, prayerEpoch)
                            putExtra(PrayerAlarmScheduler.EXTRA_RESOLVED_SOUND_ID, resolvedAthan.id)
                            putExtra("EXTRA_TARGET_PRAYER_EPOCH", prayerEpoch)
                        }
                        dispatchPrayerAlarmInProcess(athanIntent)
                    }
                }

                // 4. Check Iqama Reminder
                if (settings.isIqamaEnabled &&
                    pSetting.iqamaNotificationEnabled &&
                    pSetting.iqamaMinutesAfter > 0 &&
                    pSetting.selectedIqamaSound != com.example.model.SoundType.MUTE
                ) {
                    val iqamaEpoch = prayerDateTime.plusMinutes(pSetting.iqamaMinutesAfter.toLong())
                        .atZone(zoneId).toInstant().toEpochMilli()
                    val iqamaKey = "fired_v3_${date}_IQAMA_${prayer.type.name}_${iqamaEpoch / 60_000L}"
                    if (nowMillis in iqamaEpoch..(iqamaEpoch + 120_000L) && !dedupPrefs.getBoolean(iqamaKey, false)) {
                        val resolvedIqama = settings.resolveIqamaSoundForPrayer(prayer.type, date.dayOfYear)
                        val iqamaIntent = Intent(this, PrayerAlarmReceiver::class.java).apply {
                            action = PrayerAlarmScheduler.ACTION_IQAMA_ALARM
                            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE, prayer.type.name)
                            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_AR, pNameAr)
                            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_EN, pNameEn)
                            putExtra(PrayerAlarmScheduler.EXTRA_IS_IQAMA, true)
                            putExtra(PrayerAlarmScheduler.EXTRA_SCHEDULED_TIME, iqamaEpoch)
                            putExtra(PrayerAlarmScheduler.EXTRA_RESOLVED_SOUND_ID, resolvedIqama.id)
                            putExtra("EXTRA_TARGET_PRAYER_EPOCH", prayerEpoch)
                        }
                        dispatchPrayerAlarmInProcess(iqamaIntent)
                    }
                }

                // 5. Check Post-Prayer Worship Tracker Reminder at exact minute while asleep (avoids WorkManager Doze delay)
                if (settings.is15MinPrayerReminderEnabled) {
                    val worshipRemindEpoch = prayerDateTime.plusMinutes(delayMins)
                        .atZone(zoneId).toInstant().toEpochMilli()
                    if (nowMillis in worshipRemindEpoch..(worshipRemindEpoch + 120_000L)) {
                        val doneKey = "${dateKey}_${prayer.type.name.lowercase()}"
                        val remindedKey = "reminded_${dateKey}_${prayer.type.name.lowercase()}"
                        if (!worshipPrefs.getBoolean(doneKey, false) && !worshipPrefs.getBoolean(remindedKey, false)) {
                            if (!(settings.muteNotificationsBetweenAthanAndIqama && PrayerNotificationHelper.isBetweenAthanAndIqama(applicationContext))) {
                                if (PrayerNotificationHelper.canPostSecondaryNotification(applicationContext, worshipRemindEpoch)) {
                                    worshipPrefs.edit().putBoolean(remindedKey, true).apply()
                                    CoroutineScope(Dispatchers.Main.immediate).launch {
                                        try {
                                            PrayerNotificationHelper.showPrayerReminderNotification(applicationContext, prayer.type)
                                        } catch (_: Throwable) {}
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. Check Morning & Evening Athkar at exact minute while asleep
            if (settings.isMorningAthkarEnabled) {
                val mornEpoch = java.time.LocalDateTime.of(date, LocalTime.of(settings.morningAthkarHour, settings.morningAthkarMinute))
                    .atZone(zoneId).toInstant().toEpochMilli()
                val mornKey = "athkar_fired_${date}_MORNING"
                if (nowMillis in mornEpoch..(mornEpoch + 90_000L) && !dedupPrefs.getBoolean(mornKey, false)) {
                    val mornIntent = Intent(this, AthkarAlarmReceiver::class.java).apply {
                        action = AthkarAlarmScheduler.ACTION_MORNING_ATHKAR
                        putExtra("EXTRA_SCHEDULED_TIME", mornEpoch)
                    }
                    CoroutineScope(Dispatchers.Main.immediate).launch {
                        try { AthkarAlarmReceiver().onReceive(applicationContext, mornIntent) } catch (_: Throwable) {}
                    }
                }
            }
            if (settings.isEveningAthkarEnabled) {
                val eveEpoch = java.time.LocalDateTime.of(date, LocalTime.of(settings.eveningAthkarHour, settings.eveningAthkarMinute))
                    .atZone(zoneId).toInstant().toEpochMilli()
                val eveKey = "athkar_fired_${date}_EVENING"
                if (nowMillis in eveEpoch..(eveEpoch + 90_000L) && !dedupPrefs.getBoolean(eveKey, false)) {
                    val eveIntent = Intent(this, AthkarAlarmReceiver::class.java).apply {
                        action = AthkarAlarmScheduler.ACTION_EVENING_ATHKAR
                        putExtra("EXTRA_SCHEDULED_TIME", eveEpoch)
                    }
                    CoroutineScope(Dispatchers.Main.immediate).launch {
                        try { AthkarAlarmReceiver().onReceive(applicationContext, eveIntent) } catch (_: Throwable) {}
                    }
                }
            }

            // 7. Check Top-of-Hour Hourly Dhikr at exact minute while asleep
            if (settings.isHourlyDhikrEnabled) {
                val nowTime = LocalTime.now(zoneId)
                if (nowTime.minute == 0 && nowTime.second <= 50) {
                    val topOfHourEpoch = java.time.LocalDateTime.of(date, LocalTime.of(nowTime.hour, 0))
                        .atZone(zoneId).toInstant().toEpochMilli()
                    val hourlyKey = "hourly_fired_${date}_${nowTime.hour}"
                    if (!dedupPrefs.getBoolean(hourlyKey, false)) {
                        val hourlyIntent = Intent(this, HourlyDhikrReceiver::class.java).apply {
                            putExtra("EXTRA_SCHEDULED_TIME", topOfHourEpoch)
                        }
                        CoroutineScope(Dispatchers.Main.immediate).launch {
                            try { HourlyDhikrReceiver().onReceive(applicationContext, hourlyIntent) } catch (_: Throwable) {}
                        }
                    }
                }
            }

            // 8. Check Smart Athkar Daily Scheduled Times (Sleep, Fasting, Daily Wird, Friday Kahf) while asleep
            val smart = settings.smartAthkarSettings
            if (smart.isEnabled) {
                if (smart.isSleepEnabled) {
                    val sleepEpoch = java.time.LocalDateTime.of(date, LocalTime.of(smart.sleepHour, smart.sleepMinute))
                        .atZone(zoneId).toInstant().toEpochMilli()
                    val sleepKey = "smart_fired_${date}_SLEEP"
                    if (nowMillis in sleepEpoch..(sleepEpoch + 90_000L) && !dedupPrefs.getBoolean(sleepKey, false)) {
                        val sleepIntent = Intent(this, SmartAthkarReceiver::class.java).apply {
                            action = SmartAthkarReceiver.ACTION_TRIGGER_SMART_ATHKAR
                            putExtra(SmartAthkarReceiver.EXTRA_TRIGGER_TYPE, "SLEEP")
                            putExtra("EXTRA_SCHEDULED_TIME", sleepEpoch)
                        }
                        CoroutineScope(Dispatchers.Main.immediate).launch {
                            try { SmartAthkarReceiver().onReceive(applicationContext, sleepIntent) } catch (_: Throwable) {}
                        }
                    }
                }
                if (settings.isFastingDaysReminderEnabled) {
                    val fastEpoch = java.time.LocalDateTime.of(date, LocalTime.of(20, 30))
                        .atZone(zoneId).toInstant().toEpochMilli()
                    val fastKey = "smart_fired_${date}_FASTING"
                    if (nowMillis in fastEpoch..(fastEpoch + 90_000L) && !dedupPrefs.getBoolean(fastKey, false)) {
                        val fastIntent = Intent(this, SmartAthkarReceiver::class.java).apply {
                            action = SmartAthkarReceiver.ACTION_TRIGGER_SMART_ATHKAR
                            putExtra(SmartAthkarReceiver.EXTRA_TRIGGER_TYPE, "FASTING")
                            putExtra("EXTRA_SCHEDULED_TIME", fastEpoch)
                        }
                        CoroutineScope(Dispatchers.Main.immediate).launch {
                            try { SmartAthkarReceiver().onReceive(applicationContext, fastIntent) } catch (_: Throwable) {}
                        }
                    }
                }
                if (smart.isFridayKahfEnabled && date.dayOfWeek == java.time.DayOfWeek.FRIDAY) {
                    val friEpoch = java.time.LocalDateTime.of(date, LocalTime.of(smart.fridayHour, smart.fridayMinute))
                        .atZone(zoneId).toInstant().toEpochMilli()
                    val friKey = "smart_fired_${date}_FRIDAY"
                    if (nowMillis in friEpoch..(friEpoch + 90_000L) && !dedupPrefs.getBoolean(friKey, false)) {
                        val friIntent = Intent(this, SmartAthkarReceiver::class.java).apply {
                            action = SmartAthkarReceiver.ACTION_TRIGGER_SMART_ATHKAR
                            putExtra(SmartAthkarReceiver.EXTRA_TRIGGER_TYPE, "FRIDAY")
                            putExtra("EXTRA_SCHEDULED_TIME", friEpoch)
                        }
                        CoroutineScope(Dispatchers.Main.immediate).launch {
                            try { SmartAthkarReceiver().onReceive(applicationContext, friIntent) } catch (_: Throwable) {}
                        }
                    }
                }
            }
        } catch (_: Throwable) {}
    }

    private fun updateOngoingNotification(forceNotificationRender: Boolean = false) {
        val settings = SettingsDataStore(this).loadSettings()
        if (!settings.isAlwaysOnServiceEnabled) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return
        }

        val isArabic = settings.language == AppLanguage.ARABIC
        val zoneId = try { ZoneId.of(settings.customTimeZoneId) } catch (e: Exception) { ZoneId.systemDefault() }
        val date = LocalDate.now(zoneId)
        val schedule = PrayerTimeCalculator.calculatePrayerTimes(
            date = date,
            latitude = settings.customLatitude,
            longitude = settings.customLongitude,
            timeZoneId = settings.customTimeZoneId,
            settings = settings
        )

        // Backup real-time alarm check so Pre-Prayer, Tawashih, Adhan, Iqama, Athkar & Hourly Dhikr never miss due to OEM AlarmManager throttling
        checkAndTriggerDueAlarmsIfNeeded(settings, schedule, date, zoneId)

        val currentTime = LocalTime.now(zoneId)
        if (!forceNotificationRender && currentTime.minute == lastMinuteNotifUpdated) {
            return
        }
        lastMinuteNotifUpdated = currentTime.minute

        val isFriday = date.dayOfWeek == java.time.DayOfWeek.FRIDAY
        val nextPrayer = schedule.prayers.find { it.isNext } ?: schedule.prayers.first()
        val prayerName = nextPrayer.type.getDisplayName(isArabic, isFriday)
        val prayerTimeStr = nextPrayer.getFormattedTime(false, isArabic)
        val cityName = if (isArabic) settings.customCityNameAr else settings.customCityNameEn

        val duration = Duration.between(currentTime, nextPrayer.time)
        val totalSecs = if (duration.isNegative) duration.seconds + 86400 else duration.seconds
        val hours = totalSecs / 3600
        val mins = (totalSecs % 3600) / 60

        val countdownStr = when {
            totalSecs <= 60 -> if (isArabic) "حان الموعد الآن 🔔" else "Due now 🔔"
            hours > 0 -> if (isArabic) "متبقي ${hours}س ${mins}د" else "In ${hours}h ${mins}m"
            else -> if (isArabic) "متبقي ${mins} دقيقة" else "In ${mins} mins"
        }

        // Clean, balanced title that does not get truncated on lockscreen or collapsed status bar
        val title = if (isArabic) {
            "🕌 صلاة $prayerName القادمة: $prayerTimeStr ($countdownStr)"
        } else {
            "🕌 Next: $prayerName at $prayerTimeStr ($countdownStr)"
        }

        val fajr = schedule.prayers.find { it.type == PrayerType.FAJR }?.getFormattedTime(false, isArabic) ?: ""
        val dhuhr = schedule.prayers.find { it.type == PrayerType.DHUHR }?.getFormattedTime(false, isArabic) ?: ""
        val asr = schedule.prayers.find { it.type == PrayerType.ASR }?.getFormattedTime(false, isArabic) ?: ""
        val maghrib = schedule.prayers.find { it.type == PrayerType.MAGHRIB }?.getFormattedTime(false, isArabic) ?: ""
        val isha = schedule.prayers.find { it.type == PrayerType.ISHA }?.getFormattedTime(false, isArabic) ?: ""

        // Concise collapsed summary showing all 5 prayer times in one clean line
        val dhuhrShortAr = if (isFriday) "جمعة" else "ظهر"
        val dhuhrShortEn = if (isFriday) "Jumu'ah" else "Dhuhr"
        val collapsedSummary = if (isArabic) {
            "فجر $fajr │ $dhuhrShortAr $dhuhr │ عصر $asr │ مغرب $maghrib │ عشاء $isha"
        } else {
            "Fajr $fajr │ $dhuhrShortEn $dhuhr │ Asr $asr │ Maghrib $maghrib │ Isha $isha"
        }

        // Rich, beautifully formatted expanded view with indicators and Islamic reflection
        val expandedSummary = buildString {
            if (isArabic) {
                appendLine("🕌 جدول مواقيت الصلوات الخمس اليوم:")
                schedule.prayers.forEach { p ->
                    val pName = p.type.getDisplayNameAr(isFriday)
                    val pTime = p.getFormattedTime(false, isArabic)
                    when {
                        p.isNext -> appendLine("🟢 $pName: $pTime  ◀ (الصلاة القادمة • $countdownStr)")
                        p.isPassed -> appendLine("✓ $pName: $pTime")
                        else -> appendLine("• $pName: $pTime")
                    }
                }
                appendLine("─────────────────────────")
                appendLine("📍 $cityName │ ${schedule.hijriDateString}")
                append("🤲 \"اللهم أعني على ذكرك وشكرك وحسن عبادتك\"")
            } else {
                appendLine("🕌 Today's Prayer Schedule:")
                schedule.prayers.forEach { p ->
                    val pName = p.type.getDisplayNameEn(isFriday)
                    val pTime = p.getFormattedTime(false, isArabic)
                    when {
                        p.isNext -> appendLine("🟢 $pName: $pTime  ◀ (Next • $countdownStr)")
                        p.isPassed -> appendLine("✓ $pName: $pTime")
                        else -> appendLine("• $pName: $pTime")
                    }
                }
                appendLine("─────────────────────────")
                appendLine("📍 $cityName │ ${schedule.hijriDateString}")
                append("🤲 \"O Allah, help me remember You, thank You, and worship You well.\"")
            }
        }

        val subText = "📍 $cityName │ ${schedule.hijriDateString}"

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(
            notificationId,
            buildNotification(
                title = title,
                collapsedText = collapsedSummary,
                expandedText = expandedSummary,
                subText = subText,
                isArabic = isArabic,
                isFriday = isFriday,
                theme = settings.persistentNotificationTheme,
                nextPrayerType = nextPrayer.type,
                countdownBadgeText = "⏳ $countdownStr",
                fajrTime = fajr,
                dhuhrTime = dhuhr,
                asrTime = asr,
                maghribTime = maghrib,
                ishaTime = isha
            )
        )

        val currentMinute = currentTime.minute
        if (currentMinute != lastWidgetUpdateMinute) {
            lastWidgetUpdateMinute = currentMinute
            if (com.example.util.DirectBootStorage.isUserUnlocked(applicationContext) &&
                OmarWidgetUpdater.hasAnyActiveWidgets(applicationContext)
            ) {
                try {
                    val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
                    val isInteractive = pm?.isInteractive ?: true
                    if (isInteractive) {
                        OmarWidgetUpdater.updateAllWidgets(applicationContext)
                        serviceScope.launch(Dispatchers.IO) {
                            try {
                                PrayerWidget().updateAll(applicationContext)
                            } catch (_: Throwable) {}
                        }
                    }
                } catch (_: Throwable) {}
            }
        }
    }

    private fun getThemeBackgroundDrawable(theme: PersistentNotificationTheme): Int {
        return when (theme) {
            PersistentNotificationTheme.EMERALD_GOLD -> R.drawable.bg_notif_theme_emerald_gold
            PersistentNotificationTheme.SAPPHIRE_CYAN -> R.drawable.bg_notif_theme_sapphire_cyan
            PersistentNotificationTheme.BURGUNDY_AMBER -> R.drawable.bg_notif_theme_burgundy_amber
            PersistentNotificationTheme.AMETHYST_ROSE -> R.drawable.bg_notif_theme_amethyst_rose
            PersistentNotificationTheme.MIDNIGHT_ONYX -> R.drawable.bg_notif_theme_midnight_onyx
            PersistentNotificationTheme.DAWN_AURORA -> R.drawable.bg_notif_theme_dawn_aurora
        }
    }

    private fun buildNotification(
        title: String,
        collapsedText: String,
        expandedText: String = collapsedText,
        subText: String = "تطبيق مواقيت الصلاة والقرآن 🕌",
        isArabic: Boolean = true,
        isFriday: Boolean = false,
        theme: PersistentNotificationTheme = PersistentNotificationTheme.EMERALD_GOLD,
        nextPrayerType: PrayerType = PrayerType.FAJR,
        countdownBadgeText: String = "⏳ --:--",
        fajrTime: String = "--:--",
        dhuhrTime: String = "--:--",
        asrTime: String = "--:--",
        maghribTime: String = "--:--",
        ishaTime: String = "--:--"
    ): Notification {
        // Main tap intent opens MainActivity (Prayers tab)
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("EXTRA_NAV_TAB", "PRAYERS")
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action 1: Qibla Compass
        val qiblaIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("EXTRA_NAV_TAB", "QIBLA")
        }
        val pendingQibla = PendingIntent.getActivity(
            this, 101, qiblaIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action 2: Hisn al-Muslim / Azkar
        val azkarIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("EXTRA_NAV_TAB", "AZKAR")
        }
        val pendingAzkar = PendingIntent.getActivity(
            this, 102, azkarIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action 3: Holy Quran Mushaf
        val quranIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("EXTRA_NAV_TAB", "QURAN")
        }
        val pendingQuran = PendingIntent.getActivity(
            this, 103, quranIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action 4: Mute / Stop any playing Notification or Adhan Sound immediately
        val stopSoundIntent = Intent(this, PrayerAlarmReceiver::class.java).apply {
            action = PrayerAlarmReceiver.ACTION_STOP_ADHAN
        }
        val pendingStopSound = PendingIntent.getBroadcast(
            this, 104, stopSoundIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val qiblaLabel = if (isArabic) "🧭 القبلة" else "🧭 Qibla"
        val azkarLabel = if (isArabic) "📿 الأذكار" else "📿 Azkar"
        val quranLabel = if (isArabic) "📖 المصحف" else "📖 Quran"

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setColor(theme.primaryColorHex)
            .setContentTitle(title)
            .setContentText(collapsedText)
            .setSubText(subText)
            .setOngoing(true)
            .setShowWhen(false)
            .setOnlyAlertOnce(true)
            .setDefaults(0)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(pendingIntent)

        val themeBgRes = getThemeBackgroundDrawable(theme)

        try {
            val collapsedViews = RemoteViews(packageName, R.layout.notification_persistent_collapsed).apply {
                setInt(R.id.notif_persistent_root, "setBackgroundResource", themeBgRes)
                setTextViewText(R.id.tv_notif_next_prayer_title, title)
                setTextViewText(R.id.tv_notif_subtitle, subText)
                setTextViewText(R.id.tv_notif_countdown_badge, countdownBadgeText)
                setOnClickPendingIntent(R.id.btn_notif_mute_alert, pendingStopSound)
            }

            val expandedViews = RemoteViews(packageName, R.layout.notification_persistent_expanded).apply {
                setInt(R.id.notif_persistent_root, "setBackgroundResource", themeBgRes)
                setTextViewText(R.id.tv_notif_next_prayer_title, title)
                setTextViewText(R.id.tv_notif_subtitle, subText)
                setTextViewText(R.id.tv_notif_countdown_badge, countdownBadgeText)

                setTextViewText(
                    R.id.tv_label_dhuhr,
                    if (isFriday) (if (isArabic) "الجمعة" else "Jumu'ah") else (if (isArabic) "الظهر" else "Dhuhr")
                )
                setTextViewText(R.id.tv_time_fajr, fajrTime.ifBlank { "--:--" })
                setTextViewText(R.id.tv_time_dhuhr, dhuhrTime.ifBlank { "--:--" })
                setTextViewText(R.id.tv_time_asr, asrTime.ifBlank { "--:--" })
                setTextViewText(R.id.tv_time_maghrib, maghribTime.ifBlank { "--:--" })
                setTextViewText(R.id.tv_time_isha, ishaTime.ifBlank { "--:--" })

                // Highlight next prayer pill with gold accent border
                setInt(
                    R.id.pill_prayer_fajr,
                    "setBackgroundResource",
                    if (nextPrayerType == PrayerType.FAJR) R.drawable.bg_notif_active_prayer_pill else R.drawable.bg_notif_glass_pill
                )
                setInt(
                    R.id.pill_prayer_dhuhr,
                    "setBackgroundResource",
                    if (nextPrayerType == PrayerType.DHUHR) R.drawable.bg_notif_active_prayer_pill else R.drawable.bg_notif_glass_pill
                )
                setInt(
                    R.id.pill_prayer_asr,
                    "setBackgroundResource",
                    if (nextPrayerType == PrayerType.ASR) R.drawable.bg_notif_active_prayer_pill else R.drawable.bg_notif_glass_pill
                )
                setInt(
                    R.id.pill_prayer_maghrib,
                    "setBackgroundResource",
                    if (nextPrayerType == PrayerType.MAGHRIB) R.drawable.bg_notif_active_prayer_pill else R.drawable.bg_notif_glass_pill
                )
                setInt(
                    R.id.pill_prayer_isha,
                    "setBackgroundResource",
                    if (nextPrayerType == PrayerType.ISHA) R.drawable.bg_notif_active_prayer_pill else R.drawable.bg_notif_glass_pill
                )

                setOnClickPendingIntent(R.id.btn_notif_qibla, pendingQibla)
                setOnClickPendingIntent(R.id.btn_notif_azkar, pendingAzkar)
                setOnClickPendingIntent(R.id.btn_notif_quran, pendingQuran)
                setOnClickPendingIntent(R.id.btn_notif_mute_alert, pendingStopSound)
            }

            builder.setCustomContentView(collapsedViews)
            builder.setCustomBigContentView(expandedViews)
            builder.setStyle(NotificationCompat.DecoratedCustomViewStyle())
        } catch (e: Exception) {
            e.printStackTrace()
            builder.setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(expandedText)
                    .setBigContentTitle(title)
                    .setSummaryText(subText)
            )
            builder.addAction(android.R.drawable.ic_menu_compass, qiblaLabel, pendingQibla)
            builder.addAction(android.R.drawable.ic_menu_agenda, azkarLabel, pendingAzkar)
            builder.addAction(android.R.drawable.ic_menu_slideshow, quranLabel, pendingQuran)
        }

        return builder.build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            
            // Remove old low-importance channel so Android moves notification out of "Silent notifications"
            try {
                notificationManager.deleteNotificationChannel("omar_foreground_service")
            } catch (_: Throwable) {}

            // Active (non-silent section) service channel with silent sound so it stays in main notifications without beeping
            val serviceName = "الإشعار الدائم لعمر (مواقيت الصلاة)"
            val serviceDescription = "إشعار دائم نشط يوضح مواقيت الصلوات الخمس والوقت المتبقي للأذان خارج الإشعارات الصامتة"
            val serviceChannel = NotificationChannel(channelId, serviceName, NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = serviceDescription
                setShowBadge(true)
                setSound(null, null)
                enableVibration(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            notificationManager.createNotificationChannel(serviceChannel)

            // New channel for Updates/Announcements
            val updateChannelId = "omar_updates_channel"
            val updateName = "تنبيهات وتحديثات مؤذن عمر"
            val updateDescription = "تنبيهات حول تحديثات التطبيق وإعلانات الصلاة"
            val updateChannel = NotificationChannel(updateChannelId, updateName, NotificationManager.IMPORTANCE_HIGH).apply {
                description = updateDescription
                enableLights(true)
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(updateChannel)
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        try {
            PrayerAlarmScheduler.scheduleAllPrayerAlarms(applicationContext, force = true)
            val settings = SettingsDataStore(applicationContext).loadSettings()
            if (settings.isAlwaysOnServiceEnabled) {
                startService(applicationContext)
                // Also arm an immediate 4-second Hardware RTC setAlarmClock revival pulse for aggressive OEMs
                val am = applicationContext.getSystemService(Context.ALARM_SERVICE) as? android.app.AlarmManager
                if (am != null) {
                    val watchdogIntent = Intent(applicationContext, PrayerAlarmReceiver::class.java).apply {
                        action = PrayerAlarmScheduler.ACTION_DEEP_SLEEP_WATCHDOG
                        addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                    }
                    val pi = PendingIntent.getBroadcast(
                        applicationContext,
                        97532,
                        watchdogIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    val triggerAt = System.currentTimeMillis() + 4_000L
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        val showPi = PendingIntent.getActivity(
                            applicationContext,
                            97533,
                            Intent(applicationContext, MainActivity::class.java),
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        am.setAlarmClock(android.app.AlarmManager.AlarmClockInfo(triggerAt, showPi), pi)
                    } else {
                        am.setExact(android.app.AlarmManager.RTC_WAKEUP, triggerAt, pi)
                    }
                }
            }
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        try {
            unregisterReceiver(screenAndTimeReceiver)
        } catch (_: Throwable) {}
        updateLoopJob?.cancel()
        serviceJob.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START_SERVICE = "ACTION_START_SERVICE"
        const val ACTION_STOP_SERVICE = "ACTION_STOP_SERVICE"
        const val ACTION_TOGGLE_MUTE = "ACTION_TOGGLE_MUTE"
        const val ACTION_QIBLA = "ACTION_QIBLA"
        const val EXTRA_QUICK_NAV_TARGET = "EXTRA_QUICK_NAV_TARGET"
        const val NAV_TARGET_AZKAR = "AZKAR"
        var isMuted: Boolean = false

        // 12-minute catch-up window so if an aggressive OEM (Infinix/Xiaomi/Samsung) batches a deep-sleep
        // wakeup by a few minutes, the due prayer alarm still fires immediately on wake instead of being dropped.
        private const val DEEP_SLEEP_CATCHUP_WINDOW_MS = 12 * 60_000L

        fun checkAndTriggerDueAlarmsStatic(context: Context) {
            try {
                val appCtx = context.applicationContext
                val settings = SettingsDataStore(appCtx).loadSettings()
                val zoneId = try {
                    ZoneId.of(settings.customTimeZoneId)
                } catch (_: Exception) {
                    ZoneId.systemDefault()
                }
                val today = LocalDate.now(zoneId)
                val schedule = PrayerTimeCalculator.calculatePrayerTimes(
                    date = today,
                    latitude = settings.customLatitude,
                    longitude = settings.customLongitude,
                    timeZoneId = settings.customTimeZoneId,
                    settings = settings
                )
                checkAndTriggerDueAlarmsCore(appCtx, settings, schedule, today, zoneId)
            } catch (_: Throwable) {}
        }

        private fun dispatchAlarmFromContext(context: Context, alarmIntent: Intent) {
            CoroutineScope(Dispatchers.Main.immediate).launch {
                try {
                    PrayerAlarmReceiver().onReceive(context.applicationContext, alarmIntent)
                } catch (_: Throwable) {
                    try {
                        context.sendBroadcast(alarmIntent)
                    } catch (_: Throwable) {}
                }
            }
        }

        fun checkAndTriggerDueAlarmsCore(
            context: Context,
            settings: com.example.model.AppSettings,
            schedule: com.example.model.PrayerDaySchedule,
            date: LocalDate,
            zoneId: ZoneId
        ) {
            try {
                val appCtx = context.applicationContext
                val nowMillis = System.currentTimeMillis()
                val dedupPrefs = com.example.util.DirectBootStorage.getSharedPreferences(appCtx, "omar_alarm_dedup_prefs")
                val dateKey = date.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)
                val worshipPrefs = com.example.util.DirectBootStorage.getSharedPreferences(appCtx, "worship_tracker_prefs")
                val delayMins = settings.prayerReminderMinutes.coerceIn(5, 120).toLong()
                val isFriday = date.dayOfWeek == java.time.DayOfWeek.FRIDAY

                for (prayer in schedule.prayers) {
                    if (prayer.type == PrayerType.SUNRISE) continue
                    val pSetting = settings.getSettingForPrayer(prayer.type)
                    val prayerDateTime = java.time.LocalDateTime.of(date, prayer.time.withSecond(0).withNano(0))
                    val prayerEpoch = prayerDateTime.atZone(zoneId).toInstant().toEpochMilli()
                    val pNameAr = prayer.type.getDisplayNameAr(isFriday)
                    val pNameEn = prayer.type.getDisplayNameEn(isFriday)

                    // 0. Check Qiyam Al-Layl & Suhoor Alarm (before Fajr)
                    if (prayer.type == PrayerType.FAJR && settings.isQiyamNightReminderEnabled && settings.qiyamMinutesBeforeFajr > 0) {
                        val qiyamEpoch = prayerDateTime.minusMinutes(settings.qiyamMinutesBeforeFajr.toLong())
                            .atZone(zoneId).toInstant().toEpochMilli()
                        val qiyamKey = "fired_v3_${date}_QIYAM_${prayer.type.name}_${qiyamEpoch / 60_000L}"
                        if (nowMillis in qiyamEpoch..(qiyamEpoch + DEEP_SLEEP_CATCHUP_WINDOW_MS) && !dedupPrefs.getBoolean(qiyamKey, false)) {
                            val qiyamIntent = Intent(appCtx, PrayerAlarmReceiver::class.java).apply {
                                action = PrayerAlarmScheduler.ACTION_QIYAM_ALARM
                                addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE, prayer.type.name)
                                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_AR, pNameAr)
                                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_EN, pNameEn)
                                putExtra(PrayerAlarmScheduler.EXTRA_IS_QIYAM, true)
                                putExtra(PrayerAlarmScheduler.EXTRA_SCHEDULED_TIME, qiyamEpoch)
                                putExtra(PrayerAlarmScheduler.EXTRA_RESOLVED_SOUND_ID, settings.qiyamAlarmSound.id)
                                putExtra("EXTRA_TARGET_PRAYER_EPOCH", prayerEpoch)
                            }
                            dispatchAlarmFromContext(appCtx, qiyamIntent)
                        }
                    }

                    if (!pSetting.enabled) continue

                    // 1. Check Approaching Prayer Reminder
                    if (settings.isPrePrayerEnabled && pSetting.reminderMinutesBefore > 0 &&
                        pSetting.reminderMethod != com.example.model.NotificationMethod.SILENT
                    ) {
                        val preEpoch = prayerDateTime.minusMinutes(pSetting.reminderMinutesBefore.toLong())
                            .atZone(zoneId).toInstant().toEpochMilli()
                        val preKey = "fired_v3_${date}_PRE_PRAYER_${prayer.type.name}_${preEpoch / 60_000L}"
                        if (nowMillis in preEpoch..(preEpoch + DEEP_SLEEP_CATCHUP_WINDOW_MS) && !dedupPrefs.getBoolean(preKey, false)) {
                            val preIntent = Intent(appCtx, PrayerAlarmReceiver::class.java).apply {
                                action = PrayerAlarmScheduler.ACTION_PRE_PRAYER_ALARM
                                addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE, prayer.type.name)
                                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_AR, pNameAr)
                                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_EN, pNameEn)
                                putExtra(PrayerAlarmScheduler.EXTRA_IS_PRE_PRAYER, true)
                                putExtra(PrayerAlarmScheduler.EXTRA_SCHEDULED_TIME, preEpoch)
                                putExtra(PrayerAlarmScheduler.EXTRA_RESOLVED_SOUND_ID, pSetting.selectedReminderSound.id)
                                putExtra("EXTRA_TARGET_PRAYER_EPOCH", prayerEpoch)
                            }
                            dispatchAlarmFromContext(appCtx, preIntent)
                        }
                    }

                    // 1b. Check Immediate Pre-Adhan Direct Vocal Call (5–45s right before Adhan)
                    val immediateLeadSecs = settings.getImmediatePreAdhanLeadSecondsFor(prayer.type)
                    if (settings.isImmediatePreAdhanEnabledFor(prayer.type) && immediateLeadSecs > 0) {
                        val immediateEpoch = prayerDateTime.minusSeconds(immediateLeadSecs.toLong())
                            .atZone(zoneId).toInstant().toEpochMilli()
                        val immediateKey = "fired_v3_${date}_IMMEDIATE_PRE_ATHAN_${prayer.type.name}_${immediateEpoch / 60_000L}"
                        if (nowMillis in immediateEpoch until (prayerEpoch - 1_500L) && !dedupPrefs.getBoolean(immediateKey, false)) {
                            val resolvedImmediate = settings.resolveImmediatePreAdhanSound(prayer.type, date.dayOfYear)
                            val immediateIntent = Intent(appCtx, PrayerAlarmReceiver::class.java).apply {
                                action = PrayerAlarmScheduler.ACTION_IMMEDIATE_PRE_ATHAN_ALARM
                                addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE, prayer.type.name)
                                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_AR, pNameAr)
                                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_EN, pNameEn)
                                putExtra(PrayerAlarmScheduler.EXTRA_IS_IMMEDIATE_PRE_ATHAN, true)
                                putExtra(PrayerAlarmScheduler.EXTRA_SCHEDULED_TIME, immediateEpoch)
                                putExtra(PrayerAlarmScheduler.EXTRA_RESOLVED_SOUND_ID, resolvedImmediate.id)
                                putExtra("EXTRA_TARGET_PRAYER_EPOCH", prayerEpoch)
                            }
                            dispatchAlarmFromContext(appCtx, immediateIntent)
                        }
                    }

                    // 2. Check Tawashih (before Fajr, and optionally before Maghrib)
                    val shouldCheckTawashih = settings.isTawashihEnabled && (
                        prayer.type == PrayerType.FAJR ||
                        (prayer.type == PrayerType.MAGHRIB && settings.isMaghribTawashihEnabled)
                    )
                    if (shouldCheckTawashih) {
                        val tawashihMins = if (prayer.type == PrayerType.MAGHRIB) {
                            settings.tawashihMinutesBeforeMaghrib
                        } else {
                            settings.tawashihMinutesBeforeFajr
                        }
                        val tawashihEpoch = prayerDateTime.minusMinutes(tawashihMins.toLong())
                            .atZone(zoneId).toInstant().toEpochMilli()
                        val tawashihKey = "fired_v3_${date}_TAWASHIH_${prayer.type.name}_${tawashihEpoch / 60_000L}"
                        if (nowMillis in tawashihEpoch..(tawashihEpoch + DEEP_SLEEP_CATCHUP_WINDOW_MS) && !dedupPrefs.getBoolean(tawashihKey, false)) {
                            val resolvedTawashih = settings.resolveTawashihSound(date.dayOfYear, prayer.type)
                            val tawashihIntent = Intent(appCtx, PrayerAlarmReceiver::class.java).apply {
                                action = PrayerAlarmScheduler.ACTION_TAWASHIH_ALARM
                                addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE, prayer.type.name)
                                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_AR, pNameAr)
                                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_EN, pNameEn)
                                putExtra(PrayerAlarmScheduler.EXTRA_IS_TAWASHIH, true)
                                putExtra(PrayerAlarmScheduler.EXTRA_SCHEDULED_TIME, tawashihEpoch)
                                putExtra(PrayerAlarmScheduler.EXTRA_RESOLVED_SOUND_ID, resolvedTawashih.id)
                                putExtra("EXTRA_TARGET_PRAYER_EPOCH", prayerEpoch)
                            }
                            dispatchAlarmFromContext(appCtx, tawashihIntent)
                        }
                    }

                    // 3. Check Main Adhan
                    if (pSetting.notificationMethod != com.example.model.NotificationMethod.SILENT) {
                        val athanKey = "fired_v3_${date}_ATHAN_${prayer.type.name}_${prayerEpoch / 60_000L}"
                        if (nowMillis in prayerEpoch..(prayerEpoch + DEEP_SLEEP_CATCHUP_WINDOW_MS) && !dedupPrefs.getBoolean(athanKey, false)) {
                            val isRamadanNow = com.example.data.SacredSeasonsDatabase.isRamadanActiveOrPreviewed(settings)
                            val resolvedAthan = settings.resolveAthanSoundForPrayer(prayer.type, date.dayOfYear, isRamadan = isRamadanNow)
                            val athanIntent = Intent(appCtx, PrayerAlarmReceiver::class.java).apply {
                                action = PrayerAlarmScheduler.ACTION_PRAYER_ALARM
                                addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE, prayer.type.name)
                                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_AR, pNameAr)
                                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_EN, pNameEn)
                                putExtra(PrayerAlarmScheduler.EXTRA_IS_PRE_PRAYER, false)
                                putExtra(PrayerAlarmScheduler.EXTRA_SCHEDULED_TIME, prayerEpoch)
                                putExtra(PrayerAlarmScheduler.EXTRA_RESOLVED_SOUND_ID, resolvedAthan.id)
                                putExtra("EXTRA_TARGET_PRAYER_EPOCH", prayerEpoch)
                            }
                            dispatchAlarmFromContext(appCtx, athanIntent)
                        }
                    }

                    // 4. Check Iqama Reminder
                    if (settings.isIqamaEnabled &&
                        pSetting.iqamaNotificationEnabled &&
                        pSetting.iqamaMinutesAfter > 0 &&
                        pSetting.selectedIqamaSound != com.example.model.SoundType.MUTE
                    ) {
                        val iqamaEpoch = prayerDateTime.plusMinutes(pSetting.iqamaMinutesAfter.toLong())
                            .atZone(zoneId).toInstant().toEpochMilli()
                        val iqamaKey = "fired_v3_${date}_IQAMA_${prayer.type.name}_${iqamaEpoch / 60_000L}"
                        if (nowMillis in iqamaEpoch..(iqamaEpoch + DEEP_SLEEP_CATCHUP_WINDOW_MS) && !dedupPrefs.getBoolean(iqamaKey, false)) {
                            val resolvedIqama = settings.resolveIqamaSoundForPrayer(prayer.type, date.dayOfYear)
                            val iqamaIntent = Intent(appCtx, PrayerAlarmReceiver::class.java).apply {
                                action = PrayerAlarmScheduler.ACTION_IQAMA_ALARM
                                addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE, prayer.type.name)
                                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_AR, pNameAr)
                                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_EN, pNameEn)
                                putExtra(PrayerAlarmScheduler.EXTRA_IS_IQAMA, true)
                                putExtra(PrayerAlarmScheduler.EXTRA_SCHEDULED_TIME, iqamaEpoch)
                                putExtra(PrayerAlarmScheduler.EXTRA_RESOLVED_SOUND_ID, resolvedIqama.id)
                                putExtra("EXTRA_TARGET_PRAYER_EPOCH", prayerEpoch)
                            }
                            dispatchAlarmFromContext(appCtx, iqamaIntent)
                        }
                    }

                    // 5. Check Post-Prayer Worship Tracker Reminder
                    if (settings.is15MinPrayerReminderEnabled) {
                        val worshipRemindEpoch = prayerDateTime.plusMinutes(delayMins)
                            .atZone(zoneId).toInstant().toEpochMilli()
                        if (nowMillis in worshipRemindEpoch..(worshipRemindEpoch + DEEP_SLEEP_CATCHUP_WINDOW_MS)) {
                            val doneKey = "${dateKey}_${prayer.type.name.lowercase()}"
                            val remindedKey = "reminded_${dateKey}_${prayer.type.name.lowercase()}"
                            if (!worshipPrefs.getBoolean(doneKey, false) && !worshipPrefs.getBoolean(remindedKey, false)) {
                                if (!(settings.muteNotificationsBetweenAthanAndIqama && PrayerNotificationHelper.isBetweenAthanAndIqama(appCtx))) {
                                    if (PrayerNotificationHelper.canPostSecondaryNotification(appCtx, worshipRemindEpoch)) {
                                        worshipPrefs.edit().putBoolean(remindedKey, true).apply()
                                        CoroutineScope(Dispatchers.Main.immediate).launch {
                                            try {
                                                PrayerNotificationHelper.showPrayerReminderNotification(appCtx, prayer.type)
                                            } catch (_: Throwable) {}
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 6. Check Morning & Evening Athkar
                if (settings.isMorningAthkarEnabled) {
                    val mornEpoch = java.time.LocalDateTime.of(date, LocalTime.of(settings.morningAthkarHour, settings.morningAthkarMinute))
                        .atZone(zoneId).toInstant().toEpochMilli()
                    val mornKey = "athkar_fired_${date}_MORNING"
                    if (nowMillis in mornEpoch..(mornEpoch + DEEP_SLEEP_CATCHUP_WINDOW_MS) && !dedupPrefs.getBoolean(mornKey, false)) {
                        val mornIntent = Intent(appCtx, AthkarAlarmReceiver::class.java).apply {
                            action = AthkarAlarmScheduler.ACTION_MORNING_ATHKAR
                            putExtra("EXTRA_SCHEDULED_TIME", mornEpoch)
                        }
                        CoroutineScope(Dispatchers.Main.immediate).launch {
                            try { AthkarAlarmReceiver().onReceive(appCtx, mornIntent) } catch (_: Throwable) {}
                        }
                    }
                }
                if (settings.isEveningAthkarEnabled) {
                    val eveEpoch = java.time.LocalDateTime.of(date, LocalTime.of(settings.eveningAthkarHour, settings.eveningAthkarMinute))
                        .atZone(zoneId).toInstant().toEpochMilli()
                    val eveKey = "athkar_fired_${date}_EVENING"
                    if (nowMillis in eveEpoch..(eveEpoch + DEEP_SLEEP_CATCHUP_WINDOW_MS) && !dedupPrefs.getBoolean(eveKey, false)) {
                        val eveIntent = Intent(appCtx, AthkarAlarmReceiver::class.java).apply {
                            action = AthkarAlarmScheduler.ACTION_EVENING_ATHKAR
                            putExtra("EXTRA_SCHEDULED_TIME", eveEpoch)
                        }
                        CoroutineScope(Dispatchers.Main.immediate).launch {
                            try { AthkarAlarmReceiver().onReceive(appCtx, eveIntent) } catch (_: Throwable) {}
                        }
                    }
                }

                // 7. Check Top-of-Hour Hourly Dhikr
                if (settings.isHourlyDhikrEnabled) {
                    val nowTime = LocalTime.now(zoneId)
                    if (nowTime.minute in 0..3) {
                        val topOfHourEpoch = java.time.LocalDateTime.of(date, LocalTime.of(nowTime.hour, 0))
                            .atZone(zoneId).toInstant().toEpochMilli()
                        val hourlyKey = "hourly_fired_${date}_${nowTime.hour}"
                        if (!dedupPrefs.getBoolean(hourlyKey, false)) {
                            val hourlyIntent = Intent(appCtx, HourlyDhikrReceiver::class.java).apply {
                                putExtra("EXTRA_SCHEDULED_TIME", topOfHourEpoch)
                            }
                            CoroutineScope(Dispatchers.Main.immediate).launch {
                                try { HourlyDhikrReceiver().onReceive(appCtx, hourlyIntent) } catch (_: Throwable) {}
                            }
                        }
                    }
                }

                // 8. Check Smart Athkar & Night-Before Fasting Reminder (including FastingTrackerScreen's night_suhoor_reminder)
                val fastingTrackerPref = com.example.util.DirectBootStorage
                    .getSharedPreferences(appCtx, "fasting_tracker_prefs")
                    .getBoolean("night_suhoor_reminder", true)
                val smart = settings.smartAthkarSettings
                if (smart.isEnabled && smart.isSleepEnabled) {
                    val sleepEpoch = java.time.LocalDateTime.of(date, LocalTime.of(smart.sleepHour, smart.sleepMinute))
                        .atZone(zoneId).toInstant().toEpochMilli()
                    val sleepKey = "smart_fired_${date}_SLEEP"
                    if (nowMillis in sleepEpoch..(sleepEpoch + DEEP_SLEEP_CATCHUP_WINDOW_MS) && !dedupPrefs.getBoolean(sleepKey, false)) {
                        val sleepIntent = Intent(appCtx, SmartAthkarReceiver::class.java).apply {
                            action = SmartAthkarReceiver.ACTION_TRIGGER_SMART_ATHKAR
                            putExtra(SmartAthkarReceiver.EXTRA_TRIGGER_TYPE, "SLEEP")
                            putExtra("EXTRA_SCHEDULED_TIME", sleepEpoch)
                        }
                        CoroutineScope(Dispatchers.Main.immediate).launch {
                            try { SmartAthkarReceiver().onReceive(appCtx, sleepIntent) } catch (_: Throwable) {}
                        }
                    }
                }
                if (settings.isFastingDaysReminderEnabled || fastingTrackerPref) {
                    val fastEpoch = java.time.LocalDateTime.of(date, LocalTime.of(20, 30))
                        .atZone(zoneId).toInstant().toEpochMilli()
                    val fastKey = "smart_fired_${date}_FASTING"
                    if (nowMillis in fastEpoch..(fastEpoch + 90 * 60_000L) && !dedupPrefs.getBoolean(fastKey, false)) {
                        val fastIntent = Intent(appCtx, SmartAthkarReceiver::class.java).apply {
                            action = SmartAthkarReceiver.ACTION_TRIGGER_SMART_ATHKAR
                            putExtra(SmartAthkarReceiver.EXTRA_TRIGGER_TYPE, "FASTING")
                            putExtra("EXTRA_SCHEDULED_TIME", fastEpoch)
                        }
                        CoroutineScope(Dispatchers.Main.immediate).launch {
                            try { SmartAthkarReceiver().onReceive(appCtx, fastIntent) } catch (_: Throwable) {}
                        }
                    }
                }
                if (smart.isEnabled && smart.isFridayKahfEnabled && date.dayOfWeek == java.time.DayOfWeek.FRIDAY) {
                    val friEpoch = java.time.LocalDateTime.of(date, LocalTime.of(smart.fridayHour, smart.fridayMinute))
                        .atZone(zoneId).toInstant().toEpochMilli()
                    val friKey = "smart_fired_${date}_FRIDAY"
                    if (nowMillis in friEpoch..(friEpoch + DEEP_SLEEP_CATCHUP_WINDOW_MS) && !dedupPrefs.getBoolean(friKey, false)) {
                        val friIntent = Intent(appCtx, SmartAthkarReceiver::class.java).apply {
                            action = SmartAthkarReceiver.ACTION_TRIGGER_SMART_ATHKAR
                            putExtra(SmartAthkarReceiver.EXTRA_TRIGGER_TYPE, "FRIDAY")
                            putExtra("EXTRA_SCHEDULED_TIME", friEpoch)
                        }
                        CoroutineScope(Dispatchers.Main.immediate).launch {
                            try { SmartAthkarReceiver().onReceive(appCtx, friIntent) } catch (_: Throwable) {}
                        }
                    }
                }
            } catch (_: Throwable) {}
        }

        fun startOrUpdateService(context: Context) {
            startService(context)
        }

        fun startService(context: Context) {
            try {
                val appCtx = context.applicationContext
                val intent = Intent(appCtx, PrayerForegroundService::class.java).apply {
                    action = ACTION_START_SERVICE
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    appCtx.startForegroundService(intent)
                } else {
                    appCtx.startService(intent)
                }
            } catch (e: Throwable) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    e is android.app.ForegroundServiceStartNotAllowedException
                ) {
                    // Android 12+ background FGS restriction: keep exact RTC alarms active without crashing
                    try { PrayerAlarmScheduler.scheduleAllPrayerAlarms(context.applicationContext, force = false) } catch (_: Throwable) {}
                } else {
                    e.printStackTrace()
                }
            }
        }

        fun stopService(context: Context) {
            try {
                val intent = Intent(context, PrayerForegroundService::class.java)
                context.stopService(intent)
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }
    }

    class MuteActionCallback : androidx.glance.appwidget.action.ActionCallback {
        override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: androidx.glance.action.ActionParameters) {
            try {
                val intent = Intent(context, PrayerForegroundService::class.java).apply {
                    action = ACTION_TOGGLE_MUTE
                }
                ContextCompat.startForegroundService(context, intent)
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }
    }
}
