package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import com.example.LockScreenActivity
import com.example.MainActivity
import com.example.R
import com.example.audio.AudioSynthService
import com.example.data.SettingsDataStore
import com.example.model.AlertScreenType
import com.example.model.AppLanguage
import com.example.model.NotificationMethod
import com.example.model.PrayerType
import com.example.model.SoundType

class PrayerAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_START_SILENT_MODE = "com.aistudio.omar.ACTION_START_SILENT_MODE"
        const val ACTION_RESTORE_RINGER = "com.aistudio.omar.ACTION_RESTORE_RINGER"
        const val ACTION_STOP_ADHAN = "com.aistudio.omar.ACTION_STOP_ADHAN"
        const val ACTION_MARK_PRAYER_DONE_BG = "com.aistudio.omar.ACTION_MARK_PRAYER_DONE_BG"
        const val ACTION_SNOOZE_PRAYER_REMINDER = "com.aistudio.omar.ACTION_SNOOZE_PRAYER_REMINDER"
        const val ACTION_SNOOZE_APPROACHING_5M = "com.aistudio.omar.ACTION_SNOOZE_APPROACHING_5M"
        const val ACTION_MARK_ATHKAR_DONE_BG = "com.aistudio.omar.ACTION_MARK_ATHKAR_DONE_BG"
        const val EXTRA_PREVIOUS_RINGER_MODE = "extra_previous_ringer_mode"
        const val EXTRA_SILENT_DURATION_MINS = "extra_silent_duration_mins"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
        const val EXTRA_ATHKAR_PERIOD = "extra_athkar_period"
        const val SILENT_MODE_NOTIF_ID = 99913

        private val backgroundExecutor: java.util.concurrent.ExecutorService =
            java.util.concurrent.Executors.newSingleThreadExecutor { runnable ->
                Thread(runnable, "PrayerAlarmReceiverWorker").apply {
                    isDaemon = true
                }
            }

        fun isSilentModeActiveNow(context: Context): Boolean {
            val prefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "auto_silent_prefs")
            val until = prefs.getLong("silent_until_timestamp", 0L)
            return until > System.currentTimeMillis()
        }

        fun restoreRingerNow(context: Context): Boolean {
            return try {
                val prefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "auto_silent_prefs")
                val savedMode = prefs.getInt("saved_ringer_mode", android.media.AudioManager.RINGER_MODE_NORMAL)
                val savedFilter = prefs.getInt("saved_interruption_filter", NotificationManager.INTERRUPTION_FILTER_ALL)
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && nm?.isNotificationPolicyAccessGranted == true) {
                    nm.setInterruptionFilter(savedFilter)
                }
                val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager
                audioManager?.ringerMode = savedMode
                prefs.edit().putLong("silent_until_timestamp", 0L).apply()
                nm?.cancel(SILENT_MODE_NOTIF_ID)
                true
            } catch (e: Throwable) {
                e.printStackTrace()
                false
            }
        }

        fun activateAutoSilentForPrayer(
            context: Context,
            durationMinutes: Int,
            isArabic: Boolean = true
        ): Boolean {
            try {
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager ?: return false
                val canChangeDnd = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    notificationManager?.isNotificationPolicyAccessGranted == true
                } else {
                    true
                }

                val previousMode = audioManager.ringerMode
                val prefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "auto_silent_prefs")
                if (previousMode != android.media.AudioManager.RINGER_MODE_SILENT &&
                    previousMode != android.media.AudioManager.RINGER_MODE_VIBRATE
                ) {
                    prefs.edit().putInt("saved_ringer_mode", previousMode).apply()
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && notificationManager != null) {
                    val curFilter = notificationManager.currentInterruptionFilter
                    if (curFilter == NotificationManager.INTERRUPTION_FILTER_ALL ||
                        curFilter == NotificationManager.INTERRUPTION_FILTER_PRIORITY
                    ) {
                        prefs.edit().putInt("saved_interruption_filter", curFilter).apply()
                    }
                }
                val modeToRestore = prefs.getInt("saved_ringer_mode", android.media.AudioManager.RINGER_MODE_NORMAL)

                if (canChangeDnd) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        notificationManager?.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALARMS)
                    }
                    audioManager.ringerMode = android.media.AudioManager.RINGER_MODE_SILENT
                } else {
                    try {
                        audioManager.ringerMode = android.media.AudioManager.RINGER_MODE_VIBRATE
                    } catch (_: SecurityException) {
                        return false
                    }
                }

                val safeDuration = durationMinutes.coerceIn(1, 90)
                val triggerTime = System.currentTimeMillis() + (safeDuration * 60 * 1000L)
                prefs.edit().putLong("silent_until_timestamp", triggerTime).apply()

                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? android.app.AlarmManager
                val restoreIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                    action = ACTION_RESTORE_RINGER
                    putExtra(EXTRA_PREVIOUS_RINGER_MODE, modeToRestore)
                }
                val restorePending = PendingIntent.getBroadcast(
                    context,
                    99912,
                    restoreIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    try {
                        alarmManager?.setExactAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, triggerTime, restorePending)
                    } catch (_: SecurityException) {
                        alarmManager?.setAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, triggerTime, restorePending)
                    }
                } else {
                    alarmManager?.set(android.app.AlarmManager.RTC_WAKEUP, triggerTime, restorePending)
                }

                // Show status notification with "Restore Sound Now" button
                if (notificationManager != null) {
                    val channelId = "omar_auto_silent_channel"
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val ch = NotificationChannel(
                            channelId,
                            if (isArabic) "الوضع الصامت التلقائي وقت الصلاة" else "Prayer Auto-Silent Mode",
                            NotificationManager.IMPORTANCE_LOW
                        ).apply {
                            setSound(null, null)
                            enableVibration(false)
                        }
                        notificationManager.createNotificationChannel(ch)
                    }

                    val notif = NotificationCompat.Builder(context, channelId)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle(
                            if (isArabic) "🔇 الوضع الصامت التلقائي للصلاة مفعّل" else "🔇 Prayer Auto-Silent Active"
                        )
                        .setContentText(
                            if (isArabic) "تم تحويل الهاتف للهزاز خشوعاً للصلاة • سيعود الصوت تلقائياً بعد $safeDuration دقيقة"
                            else "Phone switched to vibrate for prayer • Normal sound restores in $safeDuration min"
                        )
                        .setOngoing(true)
                        .addAction(
                            android.R.drawable.ic_lock_silent_mode_off,
                            if (isArabic) "إعادة الصوت الآن 🔊" else "Restore Sound Now 🔊",
                            restorePending
                        )
                        .build()

                    notificationManager.notify(SILENT_MODE_NOTIF_ID, notif)
                }
                return true
            } catch (e: Throwable) {
                e.printStackTrace()
                return false
            }
        }
    }

    @androidx.annotation.VisibleForTesting
    internal var onBroadcastFinishedForTesting: ((String) -> Unit)? = null

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        val appCtx = context.applicationContext ?: context
        val pendingResult = try { goAsync() } catch (_: Throwable) { null }
        val finishedOnce = java.util.concurrent.atomic.AtomicBoolean(false)
        fun finishPendingResultOnce() {
            if (finishedOnce.compareAndSet(false, true)) {
                onBroadcastFinishedForTesting?.invoke(intent.action ?: "")
                try {
                    pendingResult?.finish()
                } catch (_: Throwable) {}
            }
        }

        try {
            backgroundExecutor.execute {
                try {
                    handleAlarmBroadcast(appCtx, intent)
                } catch (e: Throwable) {
                    e.printStackTrace()
                } finally {
                    finishPendingResultOnce()
                }
            }
        } catch (_: Throwable) {
            finishPendingResultOnce()
        }
    }

    private fun handleAlarmBroadcast(context: Context, intent: Intent) {
        try {
            if (intent.action == PrayerAlarmScheduler.ACTION_DEEP_SLEEP_WATCHDOG) {
                try {
                    PrayerWakeLockManager.acquireCpuWakeLock(context, 90_000L)
                    // 1. Directly check and fire any due prayer/iqama/qiyam/athkar alarms inside the wake-locked receiver
                    // so even if an aggressive OEM killed PrayerForegroundService in deep sleep, the alarm still triggers!
                    PrayerForegroundService.checkAndTriggerDueAlarmsStatic(context)
                    // 2. Revive the foreground service if enabled and re-arm all exact setAlarmClock alarms
                    val settings = SettingsDataStore(context).loadSettings()
                    if (settings.isAlwaysOnServiceEnabled) {
                        PrayerForegroundService.startOrUpdateService(context)
                    }
                    PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
                return
            }

            if (intent.action == PrayerAlarmScheduler.ACTION_SACRED_EVE_REMINDER) {
                try {
                    val settings = SettingsDataStore(context).loadSettings()
                    val zoneId = NotificationOrchestrator.resolveZoneId(settings)
                    val today = java.time.LocalDate.now(zoneId)
                    val scheduledMs = intent.getLongExtra(PrayerAlarmScheduler.EXTRA_SCHEDULED_TIME, System.currentTimeMillis())
                    val dedupPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "omar_alarm_dedup_prefs")
                    val dedupKey = "fired_v3_${today}_SACRED_EVE_${scheduledMs / 60_000L}"
                    if (!dedupPrefs.getBoolean(dedupKey, false)) {
                        dedupPrefs.edit().putBoolean(dedupKey, true).apply()
                        val seasonalPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "omar_sacred_seasons_prefs")
                        val remainingQada = seasonalPrefs.getInt("qada_remaining_days", 0)
                        val fallbackAlert = com.example.data.SacredSeasonsExtendedData.resolveUpcomingFastingEveAlert(
                            tomorrowDate = today.plusDays(1),
                            settings = settings,
                            remainingQadaDays = remainingQada
                        )
                        val title = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_EVE_TITLE)
                            ?.takeIf { it.isNotBlank() }
                            ?: fallbackAlert?.titleAr
                            ?: "🌙 تذكير ليلة الصيام"
                        val body = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_EVE_BODY)
                            ?.takeIf { it.isNotBlank() }
                            ?: fallbackAlert?.bodyAr
                            ?: "لا تنسَ تبييت نية الصيام والاستعداد للسحور قبل أذان الفجر."

                        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                        val channelId = "omar_sacred_eve_channel"
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && nm != null) {
                            val ch = NotificationChannel(
                                channelId,
                                "تذكير ليلة الصيام والقضاء والمواسم",
                                NotificationManager.IMPORTANCE_HIGH
                            ).apply {
                                enableVibration(true)
                                description = "تذكير مسائي قبل يوم الصيام لتبييت النية وتجهيز السحور ومتابعة خطة القضاء"
                            }
                            nm.createNotificationChannel(ch)
                        }

                        val openIntent = Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            putExtra("open_screen", "sacred_seasons")
                        }
                        val openPending = PendingIntent.getActivity(
                            context,
                            290999,
                            openIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )

                        val notification = NotificationCompat.Builder(context, channelId)
                            .setSmallIcon(R.mipmap.ic_launcher)
                            .setContentTitle(title)
                            .setContentText(body)
                            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                            .setPriority(NotificationCompat.PRIORITY_HIGH)
                            .setCategory(NotificationCompat.CATEGORY_REMINDER)
                            .setAutoCancel(true)
                            .setContentIntent(openPending)
                            .build()

                        nm?.notify(290999, notification)
                        NotificationOrchestrator.recordAlertDelivery(
                            context = context,
                            titleAr = title,
                            titleEn = "Sacred Season Eve Reminder",
                            skippedReasonAr = "تم إرسال التذكير المسائي ✓",
                            skippedReasonEn = "Evening reminder sent ✓"
                        )
                    }
                    PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
                return
            }

            // 5-Minute Pre-Imsak Water & Fasting Intention Reminder
            if (intent.action == PrayerAlarmScheduler.ACTION_PRE_IMSAK_REMINDER) {
                try {
                    val settings = SettingsDataStore(context).loadSettings()
                    val zoneId = NotificationOrchestrator.resolveZoneId(settings)
                    val todayKey = java.time.LocalDate.now(zoneId).toString()
                    val dedupPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "omar_alarm_dedup_prefs")
                    val lastFired = dedupPrefs.getString("last_pre_imsak_date", "")
                    if (lastFired != todayKey) {
                        dedupPrefs.edit().putString("last_pre_imsak_date", todayKey).apply()

                        val title = "💧 باقي ٥ دقائق على الإمساك"
                        val body = "اغتنم آخر الدقائق لشرب الماء وتجديد نية الصيام قبل أذان الفجر — تقبّل الله صيامكم."

                        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                        val channelId = "omar_sacred_eve_channel"
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && nm != null) {
                            val ch = NotificationChannel(
                                channelId,
                                "تذكير ليلة الصيام والقضاء والمواسم",
                                NotificationManager.IMPORTANCE_HIGH
                            ).apply {
                                enableVibration(true)
                                description = "تذكير مسائي قبل يوم الصيام وتنبيه ما قبل الإمساك بـ ٥ دقائق"
                            }
                            nm.createNotificationChannel(ch)
                        }

                        val openIntent = Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            putExtra("open_screen", "sacred_seasons")
                        }
                        val openPending = PendingIntent.getActivity(
                            context,
                            295999,
                            openIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )

                        val notification = NotificationCompat.Builder(context, channelId)
                            .setSmallIcon(R.mipmap.ic_launcher)
                            .setContentTitle(title)
                            .setContentText(body)
                            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                            .setPriority(NotificationCompat.PRIORITY_HIGH)
                            .setCategory(NotificationCompat.CATEGORY_REMINDER)
                            .setAutoCancel(true)
                            .setContentIntent(openPending)
                            .build()

                        nm?.notify(295999, notification)
                        NotificationOrchestrator.recordAlertDelivery(
                            context = context,
                            titleAr = title,
                            titleEn = "5-Min Pre-Imsak Reminder",
                            skippedReasonAr = "تم إرسال تنبيه ما قبل الإمساك ✓",
                            skippedReasonEn = "Pre-Imsak reminder sent ✓"
                        )
                    }
                    PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
                return
            }

            if (intent.action == ACTION_STOP_ADHAN) {
                try {
                    AudioSynthService.consumePrayerAlertEvent()
                    AudioSynthService.markAthanPlaybackCompleted()
                    AudioSynthService.stopSoundWithContext(context.applicationContext)
                    com.example.service.PrayerWakeLockManager.releaseAll()
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
                try {
                    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
                    if (notifId >= 0) {
                        nm?.cancel(notifId)
                    }
                    nm?.cancel(2002)
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
                return
            }

            if (intent.action == ACTION_START_SILENT_MODE) {
                val settings = SettingsDataStore(context).loadSettings()
                val duration = intent.getIntExtra(EXTRA_SILENT_DURATION_MINS, settings.prayerSilentDurationMinutes)
                activateAutoSilentForPrayer(context, duration, settings.language == AppLanguage.ARABIC)
                return
            }

            if (intent.action == ACTION_RESTORE_RINGER) {
                restoreRingerNow(context)
                return
            }

            if (intent.action == ACTION_MARK_PRAYER_DONE_BG) {
                try {
                    val settings = SettingsDataStore(context).loadSettings()
                    val zoneId = NotificationOrchestrator.resolveZoneId(settings)
                    val dateKey = java.time.LocalDate.now(zoneId).format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)
                    val pTypeName = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE)
                    val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
                    if (!pTypeName.isNullOrBlank()) {
                        val prefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "worship_tracker_prefs")
                        prefs.edit().putBoolean("${dateKey}_${pTypeName.lowercase()}", true).apply()
                        val isArabic = settings.language == AppLanguage.ARABIC
                        val pType = try { PrayerType.valueOf(pTypeName) } catch (_: Throwable) { null }
                        val pLabelAr = pType?.getDisplayNameAr(false) ?: pTypeName
                        val pLabelEn = pType?.getDisplayNameEn(false) ?: pTypeName
                        NotificationOrchestrator.recordAlertDelivery(
                            context = context,
                            titleAr = "تم تسجيل صلاة $pLabelAr من الإشعار",
                            titleEn = "$pLabelEn logged from notification",
                            skippedReasonAr = "تقبّل الله طاعتك ✓",
                            skippedReasonEn = "Logged in background ✓"
                        )
                        try {
                            android.os.Handler(android.os.Looper.getMainLooper()).post {
                                android.widget.Toast.makeText(
                                    context.applicationContext,
                                    if (isArabic) "تقبّل الله 🤍 تم تسجيل أداء صلاة $pLabelAr" else "Accepted 🤍 $pLabelEn marked as prayed",
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            }
                        } catch (_: Throwable) {}
                    }
                    AudioSynthService.stopSoundWithContext(context.applicationContext)
                    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    if (notifId >= 0) nm?.cancel(notifId)
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
                return
            }

            if (intent.action == ACTION_SNOOZE_PRAYER_REMINDER) {
                try {
                    val settings = SettingsDataStore(context).loadSettings()
                    val isArabic = settings.language == AppLanguage.ARABIC
                    val pTypeName = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE) ?: PrayerType.DHUHR.name
                    val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
                    val isDueNow = intent.getBooleanExtra("EXTRA_SNOOZE_FIRED", false)
                    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    if (notifId >= 0) nm?.cancel(notifId)
                    AudioSynthService.stopSoundWithContext(context.applicationContext)

                    val pType = try { PrayerType.valueOf(pTypeName) } catch (_: Throwable) { PrayerType.DHUHR }
                    if (isDueNow) {
                        if (!NotificationOrchestrator.shouldSuppressSecondaryAlert(
                                context = context,
                                titleAr = "تذكير مؤجّل بصلاة ${pType.getDisplayNameAr(false)}",
                                titleEn = "Snoozed ${pType.getDisplayNameEn(false)} reminder",
                                worshipCheckKey = pType.name,
                                respectQuietHours = false
                            )
                        ) {
                            PrayerNotificationHelper.showPrayerReminderNotification(context, pType)
                        }
                    } else {
                        val triggerAt = System.currentTimeMillis() + (10 * 60 * 1000L)
                        val am = context.getSystemService(Context.ALARM_SERVICE) as? android.app.AlarmManager
                        val snoozeFireIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                            action = ACTION_SNOOZE_PRAYER_REMINDER
                            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE, pType.name)
                            putExtra("EXTRA_SNOOZE_FIRED", true)
                            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                        }
                        val snoozePending = PendingIntent.getBroadcast(
                            context,
                            99500 + pType.ordinal,
                            snoozeFireIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        if (am != null) {
                            PrayerAlarmScheduler.setHardwareAlarmClock(
                                context = context,
                                alarmManager = am,
                                epochMillis = triggerAt,
                                pendingIntent = snoozePending,
                                requestCode = 99500 + pType.ordinal,
                                useAlarmClock = false
                            )
                        }
                        try {
                            android.os.Handler(android.os.Looper.getMainLooper()).post {
                                android.widget.Toast.makeText(
                                    context.applicationContext,
                                    if (isArabic) "⏰ سنذكّرك بصلاة ${pType.getDisplayNameAr(false)} بعد 10 دقائق" else "⏰ Snoozed ${pType.getDisplayNameEn(false)} reminder for 10m",
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            }
                        } catch (_: Throwable) {}
                    }
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
                return
            }

            if (intent.action == ACTION_SNOOZE_APPROACHING_5M) {
                try {
                    val settings = SettingsDataStore(context).loadSettings()
                    val isArabic = settings.language == AppLanguage.ARABIC
                    val pTypeName = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE) ?: PrayerType.DHUHR.name
                    val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
                    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    if (notifId >= 0) nm?.cancel(notifId)
                    val currentlyPlayingSound = AudioSynthService.currentlyPlayingSound.value
                    val isTawashihPlaying = AudioSynthService.isPlaying.value &&
                        currentlyPlayingSound?.category == com.example.model.SoundCategory.TAWASHIH
                    if (!isTawashihPlaying) {
                        AudioSynthService.stopSoundWithContext(context.applicationContext)
                    }
                    val pType = try { PrayerType.valueOf(pTypeName) } catch (_: Throwable) { PrayerType.DHUHR }
                    PrayerAlarmScheduler.scheduleApproachingSnoozeAlarm(context, pType, 5)
                    try {
                        val isFri = java.time.LocalDate.now(NotificationOrchestrator.resolveZoneId(settings)).dayOfWeek == java.time.DayOfWeek.FRIDAY
                        val pLabel = pType.getDisplayName(isArabic, isFri)
                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                            android.widget.Toast.makeText(
                                context.applicationContext,
                                if (isArabic) "⏰ سننبهك باقتراب صلاة $pLabel بعد ٥ دقائق" else "⏰ Approaching $pLabel snoozed for 5m",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                    } catch (_: Throwable) {}
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
                return
            }

            if (intent.action == ACTION_MARK_ATHKAR_DONE_BG) {
                try {
                    val settings = SettingsDataStore(context).loadSettings()
                    val isArabic = settings.language == AppLanguage.ARABIC
                    val zoneId = NotificationOrchestrator.resolveZoneId(settings)
                    val dateKey = java.time.LocalDate.now(zoneId).format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)
                    val period = intent.getStringExtra(EXTRA_ATHKAR_PERIOD) ?: "MORNING"
                    val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
                    val prefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "worship_tracker_prefs")
                    val keySuffix = if (period.equals("EVENING", ignoreCase = true)) "azkar_e" else "azkar_m"
                    prefs.edit().putBoolean("${dateKey}_${keySuffix}", true).apply()
                    AudioSynthService.stopSoundWithContext(context.applicationContext)
                    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    if (notifId >= 0) nm?.cancel(notifId)
                    try {
                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                            android.widget.Toast.makeText(
                                context.applicationContext,
                                if (isArabic) "تقبّل الله 🤍 تم تسجيل إتمام الأذكار لليوم" else "Accepted 🤍 Athkar marked completed",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                    } catch (_: Throwable) {}
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
                return
            }

            // Acquire static process-level CPU WakeLock to keep processor awake while validating and playing alarm
            com.example.service.PrayerWakeLockManager.acquireCpuWakeLock(context, 300_000L)

            val settings = SettingsDataStore(context).loadSettings()
            val isArabic = settings.language == AppLanguage.ARABIC

            val intentAction = intent.action
            val isQiyam = intentAction == PrayerAlarmScheduler.ACTION_QIYAM_ALARM ||
                intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_IS_QIYAM, false)
            val isSuhoorAlarm = isQiyam && (intent.getBooleanExtra("EXTRA_IS_SUHOOR_ALARM", false) ||
                (settings.isSuhoorAlarmEnabled && !settings.isQiyamNightReminderEnabled))
            val isPrePrayer = !isQiyam && (intentAction == PrayerAlarmScheduler.ACTION_PRE_PRAYER_ALARM ||
                (intentAction != PrayerAlarmScheduler.ACTION_PRAYER_ALARM && intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_IS_PRE_PRAYER, false)))
            val isImmediatePreAdhan = !isQiyam && (intentAction == PrayerAlarmScheduler.ACTION_IMMEDIATE_PRE_ATHAN_ALARM ||
                (intentAction != PrayerAlarmScheduler.ACTION_PRAYER_ALARM && intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_IS_IMMEDIATE_PRE_ATHAN, false)))
            val isIqama = !isQiyam && (intentAction == PrayerAlarmScheduler.ACTION_IQAMA_ALARM ||
                (intentAction != PrayerAlarmScheduler.ACTION_PRAYER_ALARM && intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_IS_IQAMA, false)))
            val isTawashih = !isQiyam && (intentAction == PrayerAlarmScheduler.ACTION_TAWASHIH_ALARM ||
                (intentAction != PrayerAlarmScheduler.ACTION_PRAYER_ALARM && intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_IS_TAWASHIH, false)))

            val scheduledTime = intent.getLongExtra(PrayerAlarmScheduler.EXTRA_SCHEDULED_TIME, 0L)
            val nowMillis = System.currentTimeMillis()
            val isApproachingSnooze = intent.getBooleanExtra("EXTRA_IS_APPROACHING_SNOOZE", false)
            val isManualTest = scheduledTime <= 0L || intent.getBooleanExtra("EXTRA_IS_TEST", false)

            val zoneId = try {
                java.time.ZoneId.of(settings.customTimeZoneId)
            } catch (_: Throwable) {
                java.time.ZoneId.systemDefault()
            }
            val today = java.time.LocalDate.now(zoneId)
            val todaySchedule = try {
                com.example.calculator.PrayerTimeCalculator.calculatePrayerTimes(
                    date = today,
                    latitude = settings.customLatitude,
                    longitude = settings.customLongitude,
                    timeZoneId = settings.customTimeZoneId,
                    settings = settings
                )
            } catch (_: Throwable) {
                null
            }

            fun computeEventEpochForPrayer(p: com.example.model.PrayerTime): Long {
                val pSetting = settings.getSettingForPrayer(p.type)
                val cleanDt = java.time.LocalDateTime.of(today, p.time.withSecond(0).withNano(0))
                val tMins = if (p.type == PrayerType.MAGHRIB) settings.tawashihMinutesBeforeMaghrib else settings.tawashihMinutesBeforeFajr
                val qiyamOrSuhoorMins = if (isSuhoorAlarm) settings.suhoorMinutesBeforeFajr else settings.qiyamMinutesBeforeFajr
                return when {
                    isQiyam -> cleanDt.minusMinutes(qiyamOrSuhoorMins.toLong()).atZone(zoneId).toInstant().toEpochMilli()
                    isImmediatePreAdhan -> cleanDt.minusSeconds(settings.getImmediatePreAdhanLeadSecondsFor(p.type).toLong()).atZone(zoneId).toInstant().toEpochMilli()
                    isPrePrayer -> cleanDt.minusMinutes(pSetting.reminderMinutesBefore.toLong()).atZone(zoneId).toInstant().toEpochMilli()
                    isTawashih -> cleanDt.minusMinutes(tMins.toLong()).atZone(zoneId).toInstant().toEpochMilli()
                    isIqama -> cleanDt.plusMinutes(pSetting.iqamaMinutesAfter.toLong()).atZone(zoneId).toInstant().toEpochMilli()
                    else -> cleanDt.atZone(zoneId).toInstant().toEpochMilli()
                }
            }

            val closestScheduledPrayer = todaySchedule?.prayers
                ?.filter { it.type != PrayerType.SUNRISE }
                ?.minByOrNull { kotlin.math.abs(computeEventEpochForPrayer(it) - nowMillis) }

            val rawIntentPrayerType = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE)?.let {
                try { PrayerType.valueOf(it) } catch (_: Throwable) { null }
            }

            val prayerType = when {
                isQiyam -> PrayerType.FAJR
                rawIntentPrayerType == null -> closestScheduledPrayer?.type ?: PrayerType.DHUHR
                !isManualTest && rawIntentPrayerType == PrayerType.FAJR && closestScheduledPrayer != null &&
                    closestScheduledPrayer.type != PrayerType.FAJR &&
                    kotlin.math.abs(computeEventEpochForPrayer(closestScheduledPrayer) - nowMillis) <= 25 * 60_000L -> {
                    closestScheduledPrayer.type
                }
                else -> rawIntentPrayerType
            }
            val prayerTypeName = prayerType.name

            val isFridayToday = today.dayOfWeek == java.time.DayOfWeek.FRIDAY
            val prayerAr = if (prayerType == PrayerType.DHUHR && isFridayToday) {
                "الجمعة"
            } else if (rawIntentPrayerType == prayerType) {
                intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_AR) ?: prayerType.getDisplayNameAr(isFridayToday)
            } else {
                prayerType.getDisplayNameAr(isFridayToday)
            }
            val prayerEn = if (prayerType == PrayerType.DHUHR && isFridayToday) {
                "Jumu'ah"
            } else if (rawIntentPrayerType == prayerType) {
                intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_EN) ?: prayerType.getDisplayNameEn(isFridayToday)
            } else {
                prayerType.getDisplayNameEn(isFridayToday)
            }
            val prayerName = if (isArabic) prayerAr else prayerEn

            val singlePrayerSetting = settings.getSettingForPrayer(prayerType)
            val method = when {
                isQiyam -> NotificationMethod.SOUND_AND_VIBRATION
                isImmediatePreAdhan -> if (singlePrayerSetting.notificationMethod == NotificationMethod.SILENT) {
                    NotificationMethod.SILENT
                } else {
                    NotificationMethod.SOUND_AND_VIBRATION
                }
                isPrePrayer -> singlePrayerSetting.reminderMethod
                else -> singlePrayerSetting.notificationMethod
            }

            val matchedPrayer = todaySchedule?.prayers?.find { it.type == prayerType }
            val expectedAthanEpoch = if (matchedPrayer != null) {
                java.time.LocalDateTime.of(today, matchedPrayer.time.withSecond(0).withNano(0))
                    .atZone(zoneId).toInstant().toEpochMilli()
            } else {
                intent.getLongExtra("EXTRA_TARGET_PRAYER_EPOCH", 0L)
            }

            val fallbackTawashihMins = if (prayerType == PrayerType.MAGHRIB) {
                settings.tawashihMinutesBeforeMaghrib
            } else {
                settings.tawashihMinutesBeforeFajr
            }

            val expectedEventEpoch = if (matchedPrayer != null) {
                val cleanPrayerDateTime = java.time.LocalDateTime.of(today, matchedPrayer.time.withSecond(0).withNano(0))
                val qiyamOrSuhoorMins = if (isSuhoorAlarm) settings.suhoorMinutesBeforeFajr else settings.qiyamMinutesBeforeFajr
                when {
                    isQiyam -> cleanPrayerDateTime.minusMinutes(qiyamOrSuhoorMins.toLong()).atZone(zoneId).toInstant().toEpochMilli()
                    isImmediatePreAdhan -> cleanPrayerDateTime.minusSeconds(settings.getImmediatePreAdhanLeadSecondsFor(prayerType).toLong()).atZone(zoneId).toInstant().toEpochMilli()
                    isPrePrayer -> cleanPrayerDateTime.minusMinutes(singlePrayerSetting.reminderMinutesBefore.toLong()).atZone(zoneId).toInstant().toEpochMilli()
                    isTawashih -> cleanPrayerDateTime.minusMinutes(fallbackTawashihMins.toLong()).atZone(zoneId).toInstant().toEpochMilli()
                    isIqama -> cleanPrayerDateTime.plusMinutes(singlePrayerSetting.iqamaMinutesAfter.toLong()).atZone(zoneId).toInstant().toEpochMilli()
                    else -> expectedAthanEpoch
                }
            } else {
                scheduledTime
            }

            // Strict Schedule Validation: Block any orphaned/legacy AlarmManager intent that fires early or when disabled
            if (!isManualTest) {
                when {
                    isQiyam -> {
                        val validSuhoor = isSuhoorAlarm && settings.isSuhoorAlarmEnabled && settings.suhoorMinutesBeforeFajr > 0
                        val validQiyam = !isSuhoorAlarm && settings.isQiyamNightReminderEnabled && settings.qiyamMinutesBeforeFajr > 0
                        if (!validSuhoor && !validQiyam) return
                    }
                    isImmediatePreAdhan -> {
                        if (!settings.isImmediatePreAdhanEnabledFor(prayerType) || !singlePrayerSetting.enabled ||
                            settings.getImmediatePreAdhanLeadSecondsFor(prayerType) <= 0
                        ) return
                    }
                    isPrePrayer -> {
                        if (!settings.isPrePrayerEnabled || !singlePrayerSetting.enabled ||
                            singlePrayerSetting.reminderMinutesBefore <= 0 ||
                            singlePrayerSetting.reminderMethod == NotificationMethod.SILENT
                        ) return
                    }
                    isTawashih -> {
                        val allowed = settings.isTawashihEnabled && singlePrayerSetting.enabled && (
                            prayerType == PrayerType.FAJR ||
                            (prayerType == PrayerType.MAGHRIB && settings.isMaghribTawashihEnabled)
                        ) && fallbackTawashihMins > 0
                        if (!allowed) return
                    }
                    isIqama -> {
                        if (!settings.isIqamaEnabled || !singlePrayerSetting.enabled ||
                            !singlePrayerSetting.iqamaNotificationEnabled ||
                            singlePrayerSetting.iqamaMinutesAfter <= 0
                        ) return
                    }
                    else -> {
                        if (!singlePrayerSetting.enabled) return
                    }
                }

                if (expectedEventEpoch > 0L) {
                    // 1. Reject if alarm fired more than 45 seconds BEFORE the current configured event time (prevents early Adhan & 30-min early reminders)
                    if (!isApproachingSnooze && nowMillis < expectedEventEpoch - 45_000L) {
                        return
                    }
                    // 2. Reject pre-prayer, Tawashih, or Qiyam if already within 20s of Adhan; allow Immediate Pre-Adhan up to 1.5s before Adhan
                    if ((isPrePrayer || isTawashih || isQiyam) && expectedAthanEpoch > 0L && nowMillis >= expectedAthanEpoch - 20_000L) {
                        return
                    }
                    if (isImmediatePreAdhan && expectedAthanEpoch > 0L && nowMillis >= expectedAthanEpoch - 1_500L) {
                        return
                    }
                    // 3. Reject if the alarm is more than 20 minutes late (prevents hours-old expired alarms while allowing deep-sleep wakeup tolerance)
                    if (!isApproachingSnooze && nowMillis > expectedEventEpoch + 20 * 60_000L) {
                        return
                    }
                }
            }

            val isStaleAlarm = !isManualTest && !isApproachingSnooze && expectedEventEpoch > 0L && (nowMillis - expectedEventEpoch > 20 * 60_000L)

            // Strict Once-Per-Event-Per-Day Deduplication: Guarantees the same prayer alarm NEVER repeats sending notifications
            val dedupPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "omar_alarm_dedup_prefs")
            val alarmCategoryKey = when {
                isSuhoorAlarm -> "SUHOOR"
                isQiyam -> "QIYAM"
                isTawashih -> "TAWASHIH"
                isIqama -> "IQAMA"
                isImmediatePreAdhan -> "IMMEDIATE_PRE_ATHAN"
                isPrePrayer -> "PRE_PRAYER"
                else -> "ATHAN"
            }
            val targetMinuteSlot = if (expectedEventEpoch > 0L) (expectedEventEpoch / 60_000L) else (nowMillis / 60_000L)
            val oncePerDayKey = "fired_v3_${today}_${alarmCategoryKey}_${prayerType.name}_${targetMinuteSlot}"
            val rapidDedupKey = "dedup_${alarmCategoryKey}_${prayerType.name}"
            val lastFiredAt = dedupPrefs.getLong(rapidDedupKey, 0L)

            if (!isManualTest && !isApproachingSnooze) {
                if (dedupPrefs.getBoolean(oncePerDayKey, false)) {
                    return
                }
                if (kotlin.math.abs(nowMillis - lastFiredAt) < 90_000L) {
                    return
                }
                dedupPrefs.edit()
                    .putBoolean(oncePerDayKey, true)
                    .putLong(rapidDedupKey, nowMillis)
                    .apply()
            }

            PrayerNotificationHelper.recordPrayerAlertFired(context)

            val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            val isScreenInteractive = powerManager?.isInteractive == true
            if (!isScreenInteractive) {
                val screenWakeDurationMs = if (isQiyam || isPrePrayer || isImmediatePreAdhan || isTawashih) 3_000L else 90_000L
                com.example.service.PrayerWakeLockManager.acquireScreenWakeLock(context, screenWakeDurationMs)
            }

            val isRamadanNow = com.example.data.SacredSeasonsDatabase.isRamadanActiveOrPreviewed(settings)
            val explicitSoundId = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_RESOLVED_SOUND_ID)
            val explicitSound = explicitSoundId?.let { id -> SoundType.entries.find { it.id == id } }

            val rawSound = when {
                isSuhoorAlarm -> explicitSound ?: settings.suhoorAlarmSound
                isQiyam -> explicitSound ?: settings.qiyamAlarmSound
                isTawashih -> explicitSound ?: settings.resolveTawashihSound(today.dayOfYear, prayerType)
                isIqama -> explicitSound ?: settings.resolveIqamaSoundForPrayer(prayerType, today.dayOfYear)
                isImmediatePreAdhan -> explicitSound ?: settings.resolveImmediatePreAdhanSound(prayerType, today.dayOfYear)
                isPrePrayer -> explicitSound ?: singlePrayerSetting.selectedReminderSound
                else -> explicitSound ?: settings.resolveAthanSoundForPrayer(prayerType, today.dayOfYear, isRamadan = isRamadanNow)
            }

            val soundToPlay = when {
                rawSound == SoundType.MUTE -> SoundType.MUTE
                isQiyam -> rawSound
                isTawashih -> if (rawSound.category == com.example.model.SoundCategory.TAWASHIH || rawSound.category == com.example.model.SoundCategory.SEASONAL) rawSound else SoundType.TAWASHIH_NAQSHBANDI
                isIqama -> if (rawSound.category == com.example.model.SoundCategory.IQAMA || rawSound.category == com.example.model.SoundCategory.PRE_REMINDER || rawSound.category == com.example.model.SoundCategory.SEASONAL || rawSound == SoundType.SYSTEM_DEFAULT) rawSound else SoundType.IQAMA_FULL
                isImmediatePreAdhan -> if (rawSound.category != com.example.model.SoundCategory.ATHAN) rawSound else SoundType.IMMEDIATE_SALAH_YA_MUSLIMEEN
                isPrePrayer -> if (rawSound.category != com.example.model.SoundCategory.ATHAN) rawSound else SoundType.ALERT_PRE_FAJR
                prayerType == PrayerType.MAGHRIB && isRamadanNow && !settings.preserveCustomMuezzinInRamadanMaghrib -> SoundType.ATHAN_EGYPT
                prayerType == PrayerType.FAJR -> if (rawSound.isFajrOnlyAthan) rawSound else settings.resolveAthanSoundForPrayer(PrayerType.FAJR, today.dayOfYear)
                else -> if (rawSound.category == com.example.model.SoundCategory.ATHAN && !rawSound.isFajrOnlyAthan) rawSound else settings.resolveAthanSoundForPrayer(prayerType, today.dayOfYear, isRamadan = isRamadanNow)
            }

            val isCallActive = !isManualTest && NotificationOrchestrator.isPhoneCallActive(context)
            val willPlayCustomAudio = !isCallActive && !isStaleAlarm && method == NotificationMethod.SOUND_AND_VIBRATION && soundToPlay != SoundType.MUTE

            val channelId = if (isPrePrayer || isImmediatePreAdhan || isIqama) "omar_prayer_system_chime_alerts_v5" else "omar_prayer_alerts_v5"
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && notificationManager != null) {
                try {
                    notificationManager.deleteNotificationChannel("omar_prayer_system_chime_alerts_v2")
                    notificationManager.deleteNotificationChannel("omar_prayer_alerts_v2")
                    notificationManager.deleteNotificationChannel("omar_prayer_system_chime_alerts_v3")
                    notificationManager.deleteNotificationChannel("omar_prayer_alerts_v3")
                    notificationManager.deleteNotificationChannel("omar_prayer_system_chime_alerts_v4")
                    notificationManager.deleteNotificationChannel("omar_prayer_alerts_v4")
                } catch (_: Throwable) {}

                try {
                    val channelName = if (isPrePrayer || isIqama) {
                        if (isArabic) "إشعارات اقتراب الصلاة والإقامة" else "Pre-Prayer & Iqama Reminders"
                    } else {
                        if (isArabic) "تنبيهات الأذان والصلوات وقيام الليل" else "Prayer, Athan & Qiyam Alerts"
                    }

                    val alarmAudioAttrs = android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()

                    val channel = NotificationChannel(
                        channelId,
                        channelName,
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = if (isArabic) "إشعارات مواقيت الصلاة والأذان والإقامة وقيام الليل" else "Prayer times, Athan, Iqama and Qiyam notifications"
                        enableVibration(method != NotificationMethod.SILENT)
                        enableLights(true)
                        setBypassDnd(true)
                        lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                        setSound(null, alarmAudioAttrs)
                    }
                    notificationManager.createNotificationChannel(channel)
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
            }

            val title: String
            val body: String

            when {
                isSuhoorAlarm -> {
                    title = if (isArabic) "🥁 حان الآن موعد السحور المبارك (المسحراتي)" else "🥁 Time for Blessed Suhoor (Mesaharaty)"
                    body = if (isArabic) {
                        "«تَسَحَّرُوا فَإِنَّ فِي السَّحُورِ بَرَكَةً» • متبقي ${settings.suhoorMinutesBeforeFajr} دقيقة على أذان الفجر والإمساك"
                    } else {
                        "Take Suhoor, for in Suhoor there is blessing • ${settings.suhoorMinutesBeforeFajr} mins before Fajr"
                    }
                }
                isQiyam -> {
                    title = if (isArabic) "🌙 حان الآن موعد قيام الليل والسحور" else "🌙 Time for Qiyam Al-Layl & Suhoor"
                    body = if (isArabic) {
                        "الثلث الأخير من الليل • متبقي ${settings.qiyamMinutesBeforeFajr} دقيقة على أذان الفجر • «مَنْ يَدْعُونِي فَأَسْتَجِيبَ لَهُ»"
                    } else {
                        "Last Third of the Night • ${settings.qiyamMinutesBeforeFajr} mins before Fajr • Time of answered prayers"
                    }
                }
                isTawashih -> {
                    title = if (isArabic) "ابتهالات وتواشيح روحانية قبل أذان $prayerName" else "Spiritual Tawashih before $prayerName"
                    body = if (isArabic) "مولاي إني ببابك - الاستعداد لنداء صلاة $prayerName" else "Pre-prayer spiritual invocations before $prayerName"
                }
                isIqama -> {
                    title = if (isArabic) "موعد إقامة صلاة $prayerName الآن" else "Iqama time for $prayerName Prayer now"
                    body = if (isArabic) "قد قامت الصلاة قد قامت الصلاة - استووا واعتدلوا يرحمكم الله" else "Iqamat as-Salah - Stand for prayer"

                    if (settings.isAutoPrayerSilentModeEnabled) {
                        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? android.app.AlarmManager
                        val startSilentIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                            action = ACTION_START_SILENT_MODE
                            putExtra(EXTRA_SILENT_DURATION_MINS, settings.prayerSilentDurationMinutes)
                        }
                        val startSilentPending = PendingIntent.getBroadcast(
                            context,
                            99911,
                            startSilentIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        val delayMs = if (willPlayCustomAudio) 25_000L else 1_000L
                        val triggerAt = System.currentTimeMillis() + delayMs
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            alarmManager?.setAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, triggerAt, startSilentPending)
                        } else {
                            alarmManager?.set(android.app.AlarmManager.RTC_WAKEUP, triggerAt, startSilentPending)
                        }
                    }
                }
                isImmediatePreAdhan -> {
                    val actualRemainingSecs = if (expectedAthanEpoch > nowMillis) {
                        ((expectedAthanEpoch - nowMillis + 500L) / 1000L).toInt().coerceAtLeast(1)
                    } else {
                        settings.getImmediatePreAdhanLeadSecondsFor(prayerType).coerceAtLeast(5)
                    }
                    val callLabel = if (singlePrayerSetting.customImmediateAudioName.isNotBlank() &&
                        com.example.audio.CustomUserAudioHelper.isReadableLocalAudio(singlePrayerSetting.customImmediateAudioPath)
                    ) {
                        singlePrayerSetting.customImmediateAudioName
                    } else {
                        if (isArabic) soundToPlay.titleAr else soundToPlay.titleEn
                    }
                    title = if (isArabic) "📢 $callLabel • أذان $prayerName الآن" else "📢 $callLabel • $prayerName Adhan Next"
                    body = if (isArabic) "استعد للوقوف بين يدي الله • متبقي $actualRemainingSecs ثانية على رفع أذان $prayerName" else "Prepare for prayer • $actualRemainingSecs sec before $prayerName Adhan"
                }
                isPrePrayer -> {
                    val actualRemainingMins = if (expectedAthanEpoch > nowMillis) {
                        ((expectedAthanEpoch - nowMillis + 30_000L) / 60_000L).toInt().coerceAtLeast(1)
                    } else {
                        singlePrayerSetting.reminderMinutesBefore.coerceAtLeast(1)
                    }
                    title = if (isArabic) "تذكير اقتراب موعد صلاة $prayerName" else "Upcoming $prayerName Prayer"
                    body = if (isArabic) "متبقي $actualRemainingMins دقيقة على رفع الأذان - استعد للصلاة والوضوء" else "$actualRemainingMins minutes remaining before $prayerName Azan"
                }
                else -> {
                    val muezzinTitle = if (isArabic) soundToPlay.titleAr else soundToPlay.titleEn
                    title = if (isArabic) "حان الآن موعد أذان صلاة $prayerName" else "It is now time for $prayerName Azan"
                    body = if (isArabic) "الله أكبر الله أكبر • بصوت: $muezzinTitle" else "Allahu Akbar • Voice: $muezzinTitle"

                    if (settings.isAutoPrayerSilentModeEnabled) {
                        if (!willPlayCustomAudio) {
                            activateAutoSilentForPrayer(context, settings.prayerSilentDurationMinutes, isArabic)
                        } else if (!singlePrayerSetting.iqamaNotificationEnabled) {
                            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? android.app.AlarmManager
                            val startSilentIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                                action = ACTION_START_SILENT_MODE
                                putExtra(EXTRA_SILENT_DURATION_MINS, settings.prayerSilentDurationMinutes)
                            }
                            val startSilentPending = PendingIntent.getBroadcast(
                                context,
                                99911,
                                startSilentIntent,
                                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                            )
                            val triggerAt = System.currentTimeMillis() + (4 * 60 * 1000L)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                alarmManager?.setAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, triggerAt, startSilentPending)
                            } else {
                                alarmManager?.set(android.app.AlarmManager.RTC_WAKEUP, triggerAt, startSilentPending)
                            }
                        }
                    }

                    if (settings.isPostPrayerDhikrPromptEnabled && settings.smartAthkarSettings.isPostPrayerTriggerEnabled) {
                        try {
                            SmartAthkarScheduler.schedulePostPrayerReminder(
                                context,
                                settings.smartAthkarSettings.postPrayerDelayMinutes
                            )
                        } catch (e: Throwable) {
                            e.printStackTrace()
                        }
                    }
                }
            }

            // Check if Tawashih is already actively playing so an approaching-prayer alert NEVER cuts off Tawashih
            val currentlyPlayingSound = AudioSynthService.currentlyPlayingSound.value
            val isTawashihCurrentlyPlaying = AudioSynthService.isPlaying.value &&
                currentlyPlayingSound?.category == com.example.model.SoundCategory.TAWASHIH

            // Record delivery health telemetry for Alert Health Diagnostics Panel
            NotificationOrchestrator.recordAlertDelivery(
                context = context,
                titleAr = when {
                    isManualTest -> "اختبار التنبيه الحي (شاشة القفل)"
                    isSuhoorAlarm -> "منبه السحور المبارك"
                    isQiyam -> "منبه قيام الليل"
                    isTawashih -> "تواشيح قبل $prayerAr"
                    isIqama -> "إقامة صلاة $prayerAr"
                    isImmediatePreAdhan -> "نداء مباشر قبل أذان $prayerAr"
                    isPrePrayer -> "تذكير قبل $prayerAr"
                    else -> "أذان صلاة $prayerAr"
                },
                titleEn = when {
                    isManualTest -> "Live Lock-Screen Alert Test"
                    isSuhoorAlarm -> "Blessed Suhoor Alarm"
                    isQiyam -> "Qiyam Night Alarm"
                    isTawashih -> "Tawashih before $prayerEn"
                    isIqama -> "$prayerEn Iqama"
                    isImmediatePreAdhan -> "Direct Call before $prayerEn Adhan"
                    isPrePrayer -> "Pre-$prayerEn Reminder"
                    else -> "$prayerEn Adhan"
                },
                scheduledTimeMs = if (scheduledTime > 0L) scheduledTime else expectedEventEpoch,
                skippedReasonAr = if (isCallActive) "تنبيه هادئ أثناء مكالمة هاتفية 📞" else null,
                skippedReasonEn = if (isCallActive) "Call-safe quiet alert 📞" else null
            )

            val isPreAlertBlockedByTawashih = (isPrePrayer || isImmediatePreAdhan) && isTawashihCurrentlyPlaying

            // Perform distinct haptic vibration signature per alert category
            val shouldVibrateNow = !isPreAlertBlockedByTawashih &&
                (method == NotificationMethod.SOUND_AND_VIBRATION || method == NotificationMethod.VIBRATION_ONLY) &&
                (!isImmediatePreAdhan || settings.immediatePreAdhanVibrate)
            if (shouldVibrateNow) {
                try {
                    val pattern = when {
                        isCallActive -> NotificationOrchestrator.VIBRATION_REMINDER
                        isIqama -> NotificationOrchestrator.VIBRATION_IQAMA
                        isPrePrayer || isImmediatePreAdhan || isTawashih -> NotificationOrchestrator.VIBRATION_REMINDER
                        else -> NotificationOrchestrator.VIBRATION_ADHAN
                    }
                    @Suppress("DEPRECATION")
                    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                    if (vibrator != null && vibrator.hasVibrator()) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
                        } else {
                            @Suppress("DEPRECATION")
                            vibrator.vibrate(pattern, -1)
                        }
                    }
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
            }

            val isQuranPlaying = try {
                com.example.audio.QuranMushafAudioManager.isPlaying.value ||
                    com.example.audio.QuranSurahAudioManager.isPlaying.value ||
                    com.example.audio.QuranRadioPlayerManager.isPlaying.value ||
                    com.example.audio.RealAzkarAudioManager.isPlaying.value
            } catch (_: Throwable) {
                false
            }

            val resolvedTargetPrayerEpoch = when {
                expectedAthanEpoch > nowMillis -> expectedAthanEpoch
                isTawashih -> nowMillis + (fallbackTawashihMins * 60_000L)
                isImmediatePreAdhan -> nowMillis + (settings.getImmediatePreAdhanLeadSecondsFor(prayerType).coerceAtLeast(1) * 1000L)
                isPrePrayer -> nowMillis + (singlePrayerSetting.reminderMinutesBefore * 60_000L)
                else -> 0L
            }

            val alertTypeEnum = when {
                isQiyam -> AlertScreenType.QIYAM_ALARM
                isPrePrayer || isImmediatePreAdhan || isTawashih -> AlertScreenType.APPROACHING_PRAYER
                isIqama -> AlertScreenType.IQAMA
                else -> AlertScreenType.ATHAN
            }

            val notifId = (prayerType.ordinal * 10) + (
                if (isPrePrayer) 1 else if (isIqama) 2 else if (isTawashih) 3 else if (isQiyam) 4 else if (isImmediatePreAdhan) 5 else 0
            )
            val effectiveSoundForOverlay = if (isPreAlertBlockedByTawashih && currentlyPlayingSound != null) {
                currentlyPlayingSound
            } else {
                soundToPlay
            }

            // Record the exact PrayerType & AlertScreenType immediately so LockScreenActivity and AudioService never fall back to Dhuhr Adhan
            AudioSynthService.recordDispatchedPrayerAlert(
                prayerType = prayerType,
                alertScreenType = alertTypeEnum,
                timestamp = if (scheduledTime > 0L) scheduledTime else nowMillis,
                resolvedSound = effectiveSoundForOverlay
            )

            val targetVolume = when {
                isImmediatePreAdhan -> settings.immediatePreAdhanVolume.coerceIn(0.10f, 1.0f)
                isQiyam || isPrePrayer -> settings.notificationVolume
                else -> settings.azanVolume
            }
            val playAlarmAudio = {
                if (willPlayCustomAudio && !isPreAlertBlockedByTawashih) {
                    try {
                        if (isTawashih) {
                            // Strictly stop Tawashih at least 3 seconds before Adhan so it NEVER overlaps with Adhan
                            val adhanSafetyCutoff = if (resolvedTargetPrayerEpoch > nowMillis + 4000L) {
                                resolvedTargetPrayerEpoch - 3000L
                            } else {
                                nowMillis + (fallbackTawashihMins * 60_000L) - 3000L
                            }
                            val repeatMode = settings.tawashihRepeatMode
                            val shouldLoopTawashih = repeatMode != com.example.model.TawashihRepeatMode.ONCE
                            val stopDeadline = when (repeatMode) {
                                com.example.model.TawashihRepeatMode.ONCE -> adhanSafetyCutoff
                                com.example.model.TawashihRepeatMode.MINUTES_5 -> minOf(nowMillis + 5 * 60_000L, adhanSafetyCutoff)
                                com.example.model.TawashihRepeatMode.MINUTES_10 -> minOf(nowMillis + 10 * 60_000L, adhanSafetyCutoff)
                                com.example.model.TawashihRepeatMode.UNTIL_ATHAN -> adhanSafetyCutoff
                            }
                            try {
                                val holdMs = (stopDeadline - nowMillis + 15_000L).coerceIn(5 * 60_000L, 45 * 60_000L)
                                com.example.service.PrayerWakeLockManager.acquireCpuWakeLock(context, holdMs)
                            } catch (_: Throwable) {}
                            AudioSynthService.playSoundWithLoopWindowAndContext(
                                context = context.applicationContext,
                                soundType = soundToPlay,
                                volume = targetVolume,
                                shouldLoop = shouldLoopTawashih,
                                stopAtEpochMillis = stopDeadline,
                                customTitle = title,
                                customSubtitle = body
                            )
                        } else {
                            val isMainAdhanEvent = !isPrePrayer && !isImmediatePreAdhan && !isIqama && !isQiyam
                            val shouldFireIftarCannon = isMainAdhanEvent &&
                                prayerType == PrayerType.MAGHRIB &&
                                settings.isIftarCannonEnabled &&
                                isRamadanNow

                            val customLocalPathForEvent = when {
                                isImmediatePreAdhan && com.example.audio.CustomUserAudioHelper.isReadableLocalAudio(singlePrayerSetting.customImmediateAudioPath) ->
                                    singlePrayerSetting.customImmediateAudioPath
                                isMainAdhanEvent &&
                                    !(prayerType == PrayerType.MAGHRIB && isRamadanNow && !settings.preserveCustomMuezzinInRamadanMaghrib) &&
                                    com.example.audio.CustomUserAudioHelper.isReadableLocalAudio(singlePrayerSetting.customAthanAudioPath) ->
                                    singlePrayerSetting.customAthanAudioPath
                                else -> ""
                            }

                            val followUpMainAdhanSound = if (shouldFireIftarCannon && !settings.preserveCustomMuezzinInRamadanMaghrib) SoundType.ATHAN_EGYPT else soundToPlay
                            val followUpCustomAdhanPath = if (shouldFireIftarCannon && !settings.preserveCustomMuezzinInRamadanMaghrib) null else customLocalPathForEvent.ifBlank { null }

                            // If an Immediate Pre-Adhan call (e.g. 15s-30s lead) is STILL actively finishing right as Main Adhan fires,
                            // queue the Adhan seamlessly behind it instead of abruptly cutting off the call!
                            val absorbedIntoOngoingImmediateCall = isMainAdhanEvent &&
                                AudioSynthService.enqueueFollowUpIfPlayingImmediateCall(
                                    context = context.applicationContext,
                                    followUpSound = if (shouldFireIftarCannon) SoundType.IFTAR_CANNON else followUpMainAdhanSound,
                                    followUpVolume = targetVolume,
                                    followUpCustomLocalPath = if (shouldFireIftarCannon) null else followUpCustomAdhanPath,
                                    secondFollowUpSound = if (shouldFireIftarCannon) followUpMainAdhanSound else null,
                                    secondFollowUpVolume = targetVolume,
                                    secondFollowUpCustomLocalPath = if (shouldFireIftarCannon) followUpCustomAdhanPath else null
                                )

                            if (!absorbedIntoOngoingImmediateCall) {
                                if (isMainAdhanEvent) {
                                    AudioSynthService.stopSound()
                                }

                                val shouldChainDirectPreAdhan = isMainAdhanEvent &&
                                    !isStaleAlarm &&
                                    settings.isImmediatePreAdhanChainedDirectFor(prayerType)
                                val directPreCustomPath = if (shouldChainDirectPreAdhan &&
                                    com.example.audio.CustomUserAudioHelper.isReadableLocalAudio(singlePrayerSetting.customImmediateAudioPath)
                                ) {
                                    singlePrayerSetting.customImmediateAudioPath
                                } else {
                                    null
                                }
                                val directPreSound = if (shouldChainDirectPreAdhan) {
                                    settings.resolveImmediatePreAdhanSound(prayerType, today.dayOfYear)
                                } else {
                                    SoundType.MUTE
                                }
                                val hasPlayableDirectPre = shouldChainDirectPreAdhan &&
                                    (directPreSound != SoundType.MUTE || !directPreCustomPath.isNullOrBlank())

                                if (hasPlayableDirectPre) {
                                    val preVol = settings.immediatePreAdhanVolume.coerceIn(0.10f, 1.0f)
                                    AudioSynthService.playSoundWithChainedFollowUpAndContext(
                                        context = context.applicationContext,
                                        firstSound = directPreSound,
                                        followUpSound = if (shouldFireIftarCannon) SoundType.IFTAR_CANNON else followUpMainAdhanSound,
                                        volume = preVol,
                                        followUpVolume = targetVolume,
                                        firstCustomLocalPath = directPreCustomPath,
                                        followUpCustomLocalPath = if (shouldFireIftarCannon) null else followUpCustomAdhanPath,
                                        thirdFollowUpSound = if (shouldFireIftarCannon) followUpMainAdhanSound else null,
                                        thirdFollowUpVolume = targetVolume,
                                        thirdFollowUpCustomLocalPath = if (shouldFireIftarCannon) followUpCustomAdhanPath else null,
                                        customTitle = title,
                                        customSubtitle = body
                                    )
                                } else if (shouldFireIftarCannon) {
                                    AudioSynthService.playSoundWithChainedFollowUpAndContext(
                                        context = context.applicationContext,
                                        firstSound = SoundType.IFTAR_CANNON,
                                        followUpSound = followUpMainAdhanSound,
                                        volume = targetVolume,
                                        followUpCustomLocalPath = followUpCustomAdhanPath,
                                        customTitle = if (isArabic) "💥 مدفع الإفطار وأذان المغرب • ${soundToPlay.titleAr}" else "💥 Iftar Cannon & Maghrib Azan",
                                        customSubtitle = body
                                    )
                                } else if (customLocalPathForEvent.isNotBlank()) {
                                    AudioSynthService.playLocalFileWithContext(
                                        context = context.applicationContext,
                                        localFilePath = customLocalPathForEvent,
                                        fallbackSound = soundToPlay,
                                        volume = targetVolume,
                                        isNotificationOnly = false
                                    )
                                } else {
                                    AudioSynthService.playSoundWithContext(
                                        context = context.applicationContext,
                                        soundType = soundToPlay,
                                        volume = targetVolume,
                                        customTitle = title,
                                        customSubtitle = body
                                    )
                                }
                            }
                        }
                    } catch (e: Throwable) {
                        e.printStackTrace()
                        try {
                            com.example.audio.IslamicAudioEngine.getInstance(context.applicationContext).playSound(
                                soundType = soundToPlay,
                                volume = targetVolume,
                                isNotificationOnly = false
                            )
                        } catch (ex: Throwable) {
                            ex.printStackTrace()
                        }
                    }
                }
            }

            if (isQuranPlaying) {
                if (!isCallActive && !isPrePrayer && !isImmediatePreAdhan) {
                    try {
                        AudioSynthService.recordInterruptedMediaAndPauseAll(context.applicationContext)
                    } catch (e: Throwable) {
                        e.printStackTrace()
                    }
                    playAlarmAudio()
                }
            } else {
                playAlarmAudio()
            }

            val lockScreenIntent = Intent(context, LockScreenActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("EXTRA_OPEN_ATHAN_OVERLAY", true)
                putExtra("EXTRA_ATHAN_PRAYER_TYPE", prayerTypeName)
                putExtra("EXTRA_ATHAN_TIMESTAMP", if (scheduledTime > 0L) scheduledTime else nowMillis)
                putExtra("EXTRA_ALERT_SCREEN_TYPE", alertTypeEnum.name)
                putExtra("EXTRA_RESOLVED_SOUND_ID", effectiveSoundForOverlay.id)
            }

            val isLiteOrNoOverlayMode = settings.devicePerformanceTier == com.example.model.DevicePerformanceTier.WEAK ||
                !settings.isSystemOverlaySupportedAndAllowed

            // Only emit in-app overlay automatically if NOT in an active call and Tawashih is NOT currently playing
            if (!isCallActive && !isTawashih && !isStaleAlarm && !isPreAlertBlockedByTawashih) {
                try {
                    AudioSynthService.emitPrayerAlertEvent(
                        prayerType = prayerType,
                        alertScreenType = alertTypeEnum,
                        timestamp = if (scheduledTime > 0L) scheduledTime else nowMillis,
                        resolvedSound = effectiveSoundForOverlay
                    )
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
            }

            val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? android.app.KeyguardManager
            val isDeviceLocked = keyguardManager?.isKeyguardLocked ?: false

            val fullScreenPendingIntent = PendingIntent.getActivity(
                context,
                notifId,
                if (isScreenInteractive && !isDeviceLocked) {
                    Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        putExtra("EXTRA_OPEN_ATHAN_OVERLAY", true)
                        putExtra("EXTRA_ATHAN_PRAYER_TYPE", prayerTypeName)
                        putExtra("EXTRA_ATHAN_TIMESTAMP", if (scheduledTime > 0L) scheduledTime else nowMillis)
                        putExtra("EXTRA_ALERT_SCREEN_TYPE", alertTypeEnum.name)
                        putExtra("EXTRA_RESOLVED_SOUND_ID", effectiveSoundForOverlay.id)
                    }
                } else {
                    lockScreenIntent
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val mainAppOverlayIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                if (isTawashih) {
                    putExtra("EXTRA_NAV_TAB", "PRAYERS")
                } else {
                    putExtra("EXTRA_OPEN_ATHAN_OVERLAY", true)
                    putExtra("EXTRA_ATHAN_PRAYER_TYPE", prayerTypeName)
                    putExtra("EXTRA_ATHAN_TIMESTAMP", if (scheduledTime > 0L) scheduledTime else nowMillis)
                    putExtra("EXTRA_ALERT_SCREEN_TYPE", alertTypeEnum.name)
                    putExtra("EXTRA_RESOLVED_SOUND_ID", effectiveSoundForOverlay.id)
                }
            }

            val contentPendingIntent = PendingIntent.getActivity(
                context,
                notifId + 500,
                mainAppOverlayIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val qiblaIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("EXTRA_NAV_TAB", "QIBLA")
            }
            val qiblaPending = PendingIntent.getActivity(
                context,
                101,
                qiblaIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val azkarIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("EXTRA_NAV_TAB", "AZKAR")
            }
            val azkarPending = PendingIntent.getActivity(
                context,
                102,
                azkarIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val stopSoundIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                action = ACTION_STOP_ADHAN
                putExtra(EXTRA_NOTIFICATION_ID, notifId)
            }
            val stopSoundPending = PendingIntent.getBroadcast(
                context,
                103 + notifId,
                stopSoundIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val markPrayerDoneIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                action = ACTION_MARK_PRAYER_DONE_BG
                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE, prayerTypeName)
                putExtra(EXTRA_NOTIFICATION_ID, notifId)
            }
            val markPrayerDonePending = PendingIntent.getBroadcast(
                context,
                104 + notifId,
                markPrayerDoneIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (isPrePrayer || isImmediatePreAdhan) {
                val actualRemainingMins = if (expectedAthanEpoch > nowMillis) {
                    ((expectedAthanEpoch - nowMillis + 30_000L) / 60_000L).toInt().coerceAtLeast(1)
                } else {
                    singlePrayerSetting.reminderMinutesBefore.coerceAtLeast(1)
                }
                val actualRemainingSecs = if (isImmediatePreAdhan && expectedAthanEpoch > nowMillis) {
                    ((expectedAthanEpoch - nowMillis + 500L) / 1000L).toInt().coerceAtLeast(1)
                } else null
                val adhanClockText = matchedPrayer?.time?.let { t ->
                    val fmt = java.time.format.DateTimeFormatter.ofPattern("hh:mm a", java.util.Locale.ENGLISH)
                    t.format(fmt)
                }
                try {
                    PrayerNotificationHelper.showApproachingPrayerNotification(
                        context = context,
                        prayerType = prayerType,
                        remainingMinutes = actualRemainingMins,
                        remainingSeconds = actualRemainingSecs,
                        adhanClockText = adhanClockText,
                        isImmediatePreAdhan = isImmediatePreAdhan,
                        fullScreenPendingIntent = if (!isCallActive && !isStaleAlarm && !isPreAlertBlockedByTawashih && (!isScreenInteractive || isDeviceLocked)) fullScreenPendingIntent else null,
                        silentNotification = isCallActive || isPreAlertBlockedByTawashih || !shouldVibrateNow,
                        isCallSafeMode = isCallActive,
                        isTestPreview = false,
                        resolvedSoundId = effectiveSoundForOverlay.id,
                        notifIdOverride = notifId
                    )
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
            } else if (notificationManager != null) {
                try {
                    val safeTitle = if (isCallActive) "$title (${if (isArabic) "صامت للمكالمة" else "Call-Safe"})" else title
                    val builder = NotificationCompat.Builder(context, channelId)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setColor(0xFF0E2945.toInt())
                        .setContentTitle(safeTitle)
                        .setContentText(body)
                        .setSubText(if (isArabic) "مواقيت الصلاة والأذان 🕌" else "Prayer & Azan 🕌")
                        .setStyle(NotificationCompat.BigTextStyle().bigText(body).setBigContentTitle(safeTitle))
                        .setPriority(NotificationCompat.PRIORITY_MAX)
                        .setCategory(NotificationCompat.CATEGORY_ALARM)
                        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                        .setOnlyAlertOnce(false)
                        .setSilent(isCallActive)
                        .setDefaults(
                            if (!isCallActive && method != NotificationMethod.SILENT && !isPreAlertBlockedByTawashih) {
                                NotificationCompat.DEFAULT_VIBRATE or NotificationCompat.DEFAULT_LIGHTS
                            } else {
                                NotificationCompat.DEFAULT_LIGHTS
                            }
                        )
                        .setAutoCancel(true)
                        .setContentIntent(contentPendingIntent)

                    if (!isTawashih && !isQiyam && !isSuhoorAlarm) {
                        builder.addAction(android.R.drawable.checkbox_on_background, if (isArabic) "✅ صليتها الآن" else "✅ Prayed", markPrayerDonePending)
                    } else {
                        builder.addAction(android.R.drawable.ic_menu_compass, if (isArabic) "🧭 القبلة" else "🧭 Qibla", qiblaPending)
                    }
                    builder.addAction(android.R.drawable.ic_menu_agenda, if (isArabic) "📿 الأذكار" else "📿 Azkar", azkarPending)
                    builder.addAction(android.R.drawable.ic_menu_close_clear_cancel, if (isArabic) "🔇 كتم الصوت" else "🔇 Mute", stopSoundPending)

                    // Only attach fullScreenIntent when NOT in an active call and screen is off or locked
                    if (!isCallActive && !isTawashih && !isStaleAlarm && !isPreAlertBlockedByTawashih &&
                        (!isScreenInteractive || isDeviceLocked)
                    ) {
                        builder.setFullScreenIntent(fullScreenPendingIntent, true)
                    }

                    notificationManager.notify(notifId, builder.build())
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
            }

            // When phone is in sleep mode (!isScreenInteractive) or locked (isDeviceLocked), explicitly launch LockScreenActivity so it wakes up immediately without needing the power button
            if (!isCallActive && (!isScreenInteractive || isDeviceLocked) && !isTawashih && !isStaleAlarm && !isPreAlertBlockedByTawashih) {
                try {
                    context.startActivity(lockScreenIntent)
                } catch (_: Throwable) {}
            }

            try {
                if (com.example.util.DirectBootStorage.isUserUnlocked(context)) {
                    com.example.widget.OmarWidgetUpdater.updateAllWidgets(context)
                }
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        } catch (e: Throwable) {
            e.printStackTrace()
        } finally {
            // Guaranteed rescheduling in finally block so even if an alarm returns early,
            // the next upcoming prayer/Athkar alarm is ALWAYS programmed into the hardware RTC via setAlarmClock
            if (intent.action != ACTION_STOP_ADHAN &&
                intent.action != ACTION_START_SILENT_MODE &&
                intent.action != ACTION_RESTORE_RINGER &&
                intent.action != PrayerAlarmScheduler.ACTION_DEEP_SLEEP_WATCHDOG &&
                intent.action != PrayerAlarmScheduler.ACTION_SACRED_EVE_REMINDER &&
                intent.action != PrayerAlarmScheduler.ACTION_PRE_IMSAK_REMINDER
            ) {
                try {
                    PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)
                    if (com.example.util.DirectBootStorage.isUserUnlocked(context)) {
                        PrayerTimesWorker.schedulePrayerWork(context)
                    }
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
            }
        }
    }
}

