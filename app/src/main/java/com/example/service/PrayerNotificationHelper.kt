package com.example.service

import android.content.Context
import com.example.calculator.PrayerTimeCalculator
import com.example.data.SettingsDataStore
import com.example.model.PrayerType
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

object PrayerNotificationHelper {

    private const val BURST_PREFS = "omar_notif_burst_guard_prefs"
    private const val KEY_LAST_PRAYER_ALERT_MS = "last_prayer_alert_ms"
    private const val KEY_LAST_SECONDARY_NOTIF_MS = "last_secondary_notif_ms"
    private const val KEY_LAST_SCREEN_WAKE_MS = "last_screen_wake_ms"

    @Synchronized
    fun recordPrayerAlertFired(context: Context) {
        try {
            com.example.util.DirectBootStorage.getSharedPreferences(context, BURST_PREFS)
                .edit()
                .putLong(KEY_LAST_PRAYER_ALERT_MS, System.currentTimeMillis())
                .apply()
        } catch (_: Throwable) {}
    }

    @Synchronized
    fun recordScreenWake(context: Context) {
        try {
            com.example.util.DirectBootStorage.getSharedPreferences(context, BURST_PREFS)
                .edit()
                .putLong(KEY_LAST_SCREEN_WAKE_MS, System.currentTimeMillis())
                .apply()
        } catch (_: Throwable) {}
    }

    fun getLastScreenWakeMs(context: Context): Long {
        return try {
            com.example.util.DirectBootStorage.getSharedPreferences(context, BURST_PREFS)
                .getLong(KEY_LAST_SCREEN_WAKE_MS, 0L)
        } catch (_: Throwable) {
            0L
        }
    }

    /**
     * Prevents secondary notifications (Hourly Dhikr, Morning/Evening Athkar, Smart Athkar,
     * Daily Wird, 15-min Prayer Reminder) from:
     * 1. Firing late when the user wakes the phone up after Doze / deep sleep (stale alarm flush).
     * 2. Firing in a simultaneous multi-notification burst when exiting Doze mode.
     * 3. Overlapping with an active or recent Prayer/Adhan/Pre-Prayer/Iqama/Tawashih alert.
     */
    @Synchronized
    fun canPostSecondaryNotification(
        context: Context,
        scheduledTimeMs: Long = 0L,
        maxStaleMs: Long = 300_000L,
        minSecondaryCooldownMs: Long = 90_000L
    ): Boolean {
        return try {
            val now = System.currentTimeMillis()
            val prefs = com.example.util.DirectBootStorage.getSharedPreferences(context, BURST_PREFS)
            val lastPrayerAlert = prefs.getLong(KEY_LAST_PRAYER_ALERT_MS, 0L)
            val lastSecondary = prefs.getLong(KEY_LAST_SECONDARY_NOTIF_MS, 0L)

            // 1. Reject if the scheduled time was more than maxStaleMs (default 5 mins) ago
            if (scheduledTimeMs > 0L && (now - scheduledTimeMs) > maxStaleMs) {
                return false
            }

            // 2. Reject if a primary Prayer/Adhan/Pre-Prayer/Tawashih alert fired within the last 2 minutes
            if (lastPrayerAlert > 0L && kotlin.math.abs(now - lastPrayerAlert) < 120_000L) {
                return false
            }

            // 3. Reject if another secondary notification already fired within minSecondaryCooldownMs (prevents simultaneous batch bursts)
            if (minSecondaryCooldownMs > 0L && lastSecondary > 0L && kotlin.math.abs(now - lastSecondary) < minSecondaryCooldownMs) {
                return false
            }

            prefs.edit().putLong(KEY_LAST_SECONDARY_NOTIF_MS, now).apply()
            true
        } catch (_: Throwable) {
            true
        }
    }

    fun isBetweenAthanAndIqama(context: Context): Boolean {
        val settings = SettingsDataStore(context).loadSettings()
        if (!settings.muteNotificationsBetweenAthanAndIqama) return false

        val zoneId = try {
            ZoneId.of(settings.customTimeZoneId)
        } catch (e: Exception) {
            ZoneId.systemDefault()
        }

        val today = LocalDate.now(zoneId)
        val now = LocalTime.now(zoneId)

        val schedule = PrayerTimeCalculator.calculatePrayerTimes(
            date = today,
            latitude = settings.customLatitude,
            longitude = settings.customLongitude,
            timeZoneId = settings.customTimeZoneId,
            settings = settings
        )

        for (prayer in schedule.prayers) {
            if (prayer.type == PrayerType.SUNRISE) continue
            val prayerSetting = settings.getSettingForPrayer(prayer.type)
            if (!prayerSetting.enabled || !prayerSetting.iqamaNotificationEnabled) continue

            val adhanTime = prayer.time
            val iqamaTime = adhanTime.plusMinutes(prayerSetting.iqamaMinutesAfter.toLong())

            if (!now.isBefore(adhanTime) && !now.isAfter(iqamaTime)) {
                return true
            }
        }
        return false
    }

    @Volatile
    var isMainActivityVisible: Boolean = false

    fun getOrCreateCustomSoundChannel(
        context: Context,
        baseChannelId: String,
        channelName: String,
        channelDescription: String,
        soundType: com.example.model.SoundType,
        enableVibration: Boolean = true,
        playSound: Boolean = true
    ): String {
        val notificationManager = context.getSystemService(android.app.NotificationManager::class.java)
            ?: return baseChannelId
        val effectiveSound = if (!playSound) com.example.model.SoundType.MUTE else soundType
        val targetChannelId = "${baseChannelId}_v5_${effectiveSound.id}"

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            try {
                val legacyIdsToPurge = listOf(
                    baseChannelId,
                    "${baseChannelId}_v2",
                    "${baseChannelId}_v3",
                    "${baseChannelId}_v4",
                    "omar_daily_verse_hadith_channel",
                    "quran_reminder_channel",
                    "fcm_default_channel",
                    "admin_broadcast_channel",
                    "omar_athkar_notifications",
                    "omar_athkar_notifications_v2",
                    "omar_hourly_dhikr_channel",
                    "omar_hourly_dhikr_channel_v2",
                    "omar_smart_athkar_channel",
                    "omar_smart_athkar_channel_v2",
                    "prayer_reminder_channel",
                    "prayer_reminder_channel_v2"
                )
                for (oldId in legacyIdsToPurge) {
                    if (oldId != targetChannelId && oldId.startsWith(baseChannelId.substringBefore("_v"))) {
                        try { notificationManager.deleteNotificationChannel(oldId) } catch (_: Throwable) {}
                    }
                }
                val existingChannels = try { notificationManager.notificationChannels } catch (_: Throwable) { emptyList() }
                for (existing in existingChannels) {
                    val id = existing.id ?: continue
                    if (id != targetChannelId && id.startsWith("${baseChannelId}_v")) {
                        try { notificationManager.deleteNotificationChannel(id) } catch (_: Throwable) {}
                    }
                }
            } catch (_: Throwable) {}

            val audioAttrs = android.media.AudioAttributes.Builder()
                .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val soundUri: android.net.Uri? = when {
                !playSound || effectiveSound == com.example.model.SoundType.MUTE -> null
                effectiveSound == com.example.model.SoundType.SYSTEM_DEFAULT ->
                    android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION)
                else -> {
                    val rawResId = try {
                        com.example.audio.IslamicAudioEngine.getInstance(context.applicationContext)
                            .getRawResourceForSound(effectiveSound)
                    } catch (_: Throwable) {
                        null
                    } ?: com.example.R.raw.alert_voice_ala_bidhikrillah
                    android.net.Uri.parse("${android.content.ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/$rawResId")
                }
            }

            val channel = android.app.NotificationChannel(
                targetChannelId,
                channelName,
                android.app.NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = channelDescription
                enableVibration(enableVibration)
                if (enableVibration) {
                    vibrationPattern = NotificationOrchestrator.VIBRATION_REMINDER
                }
                enableLights(true)
                if (soundUri != null) {
                    setSound(soundUri, audioAttrs)
                } else {
                    setSound(null, null)
                }
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
            try {
                notificationManager.createNotificationChannel(channel)
            } catch (_: Throwable) {}
        }
        return targetChannelId
    }

    fun playCustomNotificationOrDeferToChannel(
        context: Context,
        soundType: com.example.model.SoundType,
        volume: Float,
        playSound: Boolean = true
    ) {
        if (!playSound || soundType == com.example.model.SoundType.MUTE) return
        try {
            val settings = SettingsDataStore(context).loadSettings()
            val isQuranPlaying = com.example.audio.QuranMushafAudioManager.isPlaying.value ||
                com.example.audio.QuranSurahAudioManager.isPlaying.value ||
                com.example.audio.QuranRadioPlayerManager.isPlaying.value
            if (isQuranPlaying && settings.muteNotificationsDuringQuran) return
            if (com.example.audio.AudioSynthService.isPlaying.value) return

            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager
            val notifStreamVol = audioManager?.getStreamVolume(android.media.AudioManager.STREAM_NOTIFICATION) ?: 1

            // When MainActivity is visible (we set builder.setSilent(true) so channel stays quiet),
            // OR when phone's STREAM_NOTIFICATION is 0 so the channel wouldn't be heard, play via IslamicAudioEngine.
            // When the app is closed and STREAM_NOTIFICATION > 0, Android's NotificationManagerService
            // plays the custom android.resource:// URI attached to the NotificationChannel directly!
            if (isMainActivityVisible || notifStreamVol <= 0) {
                com.example.audio.AudioSynthService.playNotificationTone(
                    context.applicationContext,
                    soundType,
                    volume
                )
            }
        } catch (_: Throwable) {}
    }

    fun syncAllCustomNotificationChannels(context: Context, settings: com.example.model.AppSettings) {
        val isArabic = settings.language == com.example.model.AppLanguage.ARABIC
        try {
            getOrCreateCustomSoundChannel(
                context = context,
                baseChannelId = "omar_athkar_notifications",
                channelName = if (isArabic) "إشعارات الأذكار اليومية" else "Daily Athkar Notifications",
                channelDescription = if (isArabic) "تذكيرات أذكار الصباح والمساء اليومية" else "Daily morning and evening adhkar reminders",
                soundType = settings.generalNotificationSound
            )
            getOrCreateCustomSoundChannel(
                context = context,
                baseChannelId = "omar_hourly_dhikr_channel",
                channelName = if (isArabic) "التذكير الساعي بالأدعية وقراءة القرآن" else "Hourly Quran & Dua Reminder",
                channelDescription = if (isArabic) "إشعارات دورية بالأدعية المستجابة وتدبر آيات القرآن الكريم" else "Hourly Islamic reminders & Quran reflections",
                soundType = settings.hourlyDhikrSound,
                playSound = settings.isHourlyDhikrSoundEnabled
            )
            getOrCreateCustomSoundChannel(
                context = context,
                baseChannelId = SalawatReminderReceiver.CHANNEL_BASE_ID,
                channelName = if (isArabic) "التذكير بالصلاة على النبي ﷺ" else "Salawat on the Prophet ﷺ Reminder",
                channelDescription = if (isArabic) "تذكير دوري بالصلاة على النبي ﷺ بأصوات حقيقية بدون إنترنت" else "Periodic offline voice reminders to send Salawat upon the Prophet ﷺ",
                soundType = settings.selectedSalawatSound,
                playSound = settings.selectedSalawatSound != com.example.model.SoundType.MUTE
            )
            val smartSound = if (settings.smartAthkarSettings.selectedSound != com.example.model.SoundType.SYSTEM_DEFAULT) {
                settings.smartAthkarSettings.selectedSound
            } else {
                settings.generalNotificationSound
            }
            getOrCreateCustomSoundChannel(
                context = context,
                baseChannelId = "omar_smart_athkar_channel",
                channelName = if (isArabic) "نظام التذكير الذكي بالأذكار" else "Smart Athkar Reminders",
                channelDescription = if (isArabic) "إشعارات أذكار تفاعلية بناءً على نشاط الهاتف والأوقات اليومية" else "Interactive Athkar reminders",
                soundType = smartSound,
                enableVibration = settings.smartAthkarSettings.isVibrationEnabled,
                playSound = settings.smartAthkarSettings.isSoundEnabled
            )
            getOrCreateCustomSoundChannel(
                context = context,
                baseChannelId = "omar_daily_verse_hadith_channel",
                channelName = if (isArabic) "آية وحديث اليوم (مؤذن عمر)" else "Daily Quran Verse & Hadith",
                channelDescription = if (isArabic) "إشعارات يومية مباركة بآيات القرآن الكريم والأحاديث النبوية الصحيحة" else "Daily Islamic verses and Hadith reflections",
                soundType = settings.generalNotificationSound,
                playSound = settings.isHourlyDhikrSoundEnabled
            )
            getOrCreateCustomSoundChannel(
                context = context,
                baseChannelId = "quran_reminder_channel",
                channelName = if (isArabic) "تذكير ورد القرآن اليومي" else "Daily Quran Reminder",
                channelDescription = if (isArabic) "تذكير يومي بقراءة وردك من القرآن" else "Daily reminder to read your Quran portion",
                soundType = settings.generalNotificationSound
            )
            getOrCreateCustomSoundChannel(
                context = context,
                baseChannelId = "prayer_reminder_channel",
                channelName = if (isArabic) "تذكيرات الصلاة" else "Prayer Reminders",
                channelDescription = if (isArabic) "إشعارات تذكير بأداء الصلوات في وقتها" else "Prayer performance reminders",
                soundType = settings.generalNotificationSound
            )
            getOrCreateCustomSoundChannel(
                context = context,
                baseChannelId = "fcm_default_channel",
                channelName = if (isArabic) "إشعارات مؤذن عمر" else "Muezzin Omar Notifications",
                channelDescription = if (isArabic) "إشعارات عامة وتحديثات لتطبيق مؤذن عمر" else "General notifications",
                soundType = settings.generalNotificationSound
            )
            getOrCreateCustomSoundChannel(
                context = context,
                baseChannelId = "admin_broadcast_channel",
                channelName = if (isArabic) "إشعارات مؤذن عمر العامة" else "Muezzin Omar Broadcast Notifications",
                channelDescription = if (isArabic) "الإشعارات والتنبيهات المرسلة من إدارة التطبيق" else "Broadcast notifications",
                soundType = settings.generalNotificationSound
            )
        } catch (_: Throwable) {}
    }

    fun showPrayerReminderNotification(context: Context, prayerType: PrayerType) {
        val notificationManager = context.getSystemService(android.app.NotificationManager::class.java) ?: return
        val settings = SettingsDataStore(context).loadSettings()
        val channelId = getOrCreateCustomSoundChannel(
            context = context,
            baseChannelId = "prayer_reminder_channel",
            channelName = "تذكيرات الصلاة",
            channelDescription = "إشعارات تذكير بأداء الصلوات في وقتها",
            soundType = settings.generalNotificationSound,
            enableVibration = true,
            playSound = settings.generalNotificationSound != com.example.model.SoundType.MUTE
        )

        val openAppIntent = android.content.Intent(context, com.example.MainActivity::class.java).apply {
            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("EXTRA_NAV_TAB", "WORSHIP")
            putExtra("EXTRA_REMINDER_PRAYER_TYPE", prayerType.name)
            putExtra("EXTRA_AUTO_MARK_PRAYER_DONE", false)
        }
        val openAppPending = android.app.PendingIntent.getActivity(
            context,
            200 + prayerType.ordinal,
            openAppIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        val notifId = prayerType.ordinal + 500
        val markDoneBgIntent = android.content.Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = PrayerAlarmReceiver.ACTION_MARK_PRAYER_DONE_BG
            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE, prayerType.name)
            putExtra(PrayerAlarmReceiver.EXTRA_NOTIFICATION_ID, notifId)
        }
        val markDonePending = android.app.PendingIntent.getBroadcast(
            context,
            220 + prayerType.ordinal,
            markDoneBgIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = android.content.Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = PrayerAlarmReceiver.ACTION_SNOOZE_PRAYER_REMINDER
            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE, prayerType.name)
            putExtra(PrayerAlarmReceiver.EXTRA_NOTIFICATION_ID, notifId)
        }
        val snoozePending = android.app.PendingIntent.getBroadcast(
            context,
            230 + prayerType.ordinal,
            snoozeIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        val azkarIntent = android.content.Intent(context, com.example.MainActivity::class.java).apply {
            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("EXTRA_NAV_TAB", "AZKAR")
            putExtra("EXTRA_AZKAR_CATEGORY", com.example.model.AzkarCategory.POST_PRAYER.name)
        }
        val azkarPending = android.app.PendingIntent.getActivity(
            context,
            240 + prayerType.ordinal,
            azkarIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        val zoneId = NotificationOrchestrator.resolveZoneId(settings)
        val isFriday = java.time.LocalDate.now(zoneId).dayOfWeek == java.time.DayOfWeek.FRIDAY
        val displayPrayerNameAr = prayerType.getDisplayNameAr(isFriday)
        val title = "🕌 تذكير بصلاة $displayPrayerNameAr"
        val body = "هل أديت فريضة صلاة $displayPrayerNameAr؟ يمكنك تسجيل أدائها مباشرة من الزر بالأسفل أو تأجيل التذكير • ﴿حَافِظُوا عَلَى الصَّلَوَاتِ وَالصَّلَاةِ الْوُسْطَىٰ﴾"

        val builder = androidx.core.app.NotificationCompat.Builder(context, channelId)
            .setSmallIcon(com.example.R.mipmap.ic_launcher)
            .setColor(0xFF0E2945.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setSubText("تطبيق مواقيت الصلاة والقرآن 🕌")
            .setStyle(androidx.core.app.NotificationCompat.BigTextStyle().bigText(body).setBigContentTitle(title))
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .setCategory(androidx.core.app.NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(androidx.core.app.NotificationCompat.VISIBILITY_PUBLIC)
            .setSilent(isMainActivityVisible)
            .setAutoCancel(true)
            .setContentIntent(openAppPending)
            .addAction(android.R.drawable.checkbox_on_background, "✅ صليتها الآن", markDonePending)
            .addAction(android.R.drawable.ic_menu_recent_history, "⏰ غفوة 10 د", snoozePending)
            .addAction(android.R.drawable.ic_menu_agenda, "📿 أذكار الصلاة", azkarPending)

        notificationManager.notify(notifId, builder.build())

        playCustomNotificationOrDeferToChannel(
            context = context,
            soundType = settings.generalNotificationSound,
            volume = settings.notificationVolume,
            playSound = settings.generalNotificationSound != com.example.model.SoundType.MUTE
        )
    }

    fun showApproachingPrayerNotification(
        context: Context,
        prayerType: PrayerType,
        remainingMinutes: Int? = null,
        remainingSeconds: Int? = null,
        adhanClockText: String? = null,
        isImmediatePreAdhan: Boolean = false,
        fullScreenPendingIntent: android.app.PendingIntent? = null,
        silentNotification: Boolean = false,
        isCallSafeMode: Boolean = false,
        isTestPreview: Boolean = false,
        resolvedSoundId: String? = null,
        notifIdOverride: Int? = null
    ) {
        val notificationManager = context.getSystemService(android.app.NotificationManager::class.java) ?: return
        val settings = SettingsDataStore(context).loadSettings()
        val isArabic = settings.language == com.example.model.AppLanguage.ARABIC
        val zoneId = NotificationOrchestrator.resolveZoneId(settings)
        val isFriday = LocalDate.now(zoneId).dayOfWeek == java.time.DayOfWeek.FRIDAY
        val prayerName = prayerType.getDisplayName(isArabic, isFriday)
        val channelId = "omar_prayer_approaching_alerts_v6"

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            try {
                val ch = android.app.NotificationChannel(
                    channelId,
                    if (isArabic) "إشعارات اقتراب موعد الصلاة" else "Approaching Prayer Alerts",
                    android.app.NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = if (isArabic) "تنبيهات شاشة الاقتراب والاستعداد قبل رفع الأذان" else "Approaching prayer alerts and preparation reminders before Adhan"
                    enableVibration(!silentNotification)
                    if (!silentNotification) {
                        vibrationPattern = NotificationOrchestrator.VIBRATION_REMINDER
                    }
                    enableLights(true)
                    setSound(null, null)
                    lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                }
                notificationManager.createNotificationChannel(ch)
            } catch (_: Throwable) {}
        }

        val notifId = notifIdOverride ?: ((prayerType.ordinal * 10) + if (isImmediatePreAdhan) 5 else 1)
        val effectiveSoundId = resolvedSoundId
            ?: settings.getSettingForPrayer(prayerType).selectedReminderSound.id

        val openScreenIntent = android.content.Intent(context, com.example.MainActivity::class.java).apply {
            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("EXTRA_OPEN_ATHAN_OVERLAY", true)
            putExtra("EXTRA_ATHAN_PRAYER_TYPE", prayerType.name)
            putExtra("EXTRA_ATHAN_TIMESTAMP", System.currentTimeMillis())
            putExtra("EXTRA_ALERT_SCREEN_TYPE", com.example.model.AlertScreenType.APPROACHING_PRAYER.name)
            putExtra("EXTRA_RESOLVED_SOUND_ID", effectiveSoundId)
        }
        val openScreenPending = android.app.PendingIntent.getActivity(
            context,
            3100 + notifId,
            openScreenIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = android.content.Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = PrayerAlarmReceiver.ACTION_SNOOZE_APPROACHING_5M
            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE, prayerType.name)
            putExtra(PrayerAlarmReceiver.EXTRA_NOTIFICATION_ID, notifId)
        }
        val snoozePending = android.app.PendingIntent.getBroadcast(
            context,
            3200 + notifId,
            snoozeIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        val stopSoundIntent = android.content.Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = PrayerAlarmReceiver.ACTION_STOP_ADHAN
            putExtra(PrayerAlarmReceiver.EXTRA_NOTIFICATION_ID, notifId)
        }
        val stopSoundPending = android.app.PendingIntent.getBroadcast(
            context,
            3300 + notifId,
            stopSoundIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        val mins = (remainingMinutes ?: settings.getSettingForPrayer(prayerType).reminderMinutesBefore).coerceAtLeast(1)
        val previewSuffix = if (isTestPreview) (if (isArabic) " (معاينة)" else " (Preview)") else ""
        val callSuffix = if (isCallSafeMode) (if (isArabic) " • صامت أثناء المكالمة 📞" else " • Call-Safe 📞") else ""

        val title = when {
            isImmediatePreAdhan && remainingSeconds != null ->
                if (isArabic) "⏳ اقترب أذان $prayerName (${remainingSeconds} ثانية)$previewSuffix"
                else "⏳ $prayerName Adhan in ${remainingSeconds}s$previewSuffix"
            else ->
                if (isArabic) "⏳ اقتربت صلاة $prayerName — بعد $mins د$previewSuffix"
                else "⏳ $prayerName in $mins min$previewSuffix"
        }

        val clockInfo = if (!adhanClockText.isNullOrBlank()) {
            if (isArabic) " • الأذان: $adhanClockText" else " • Adhan: $adhanClockText"
        } else ""

        val body = if (isArabic) {
            "استعد بالوضوء والسكينة والتبكير للصلاة$clockInfo$callSuffix"
        } else {
            "Prepare with Wudu and serenity for prayer$clockInfo$callSuffix"
        }

        val builder = androidx.core.app.NotificationCompat.Builder(context, channelId)
            .setSmallIcon(com.example.R.mipmap.ic_launcher)
            .setColor(0xFF0E2945.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setSubText(if (isArabic) "شاشة تنبيه الاقتراب ⏳" else "Approaching Prayer Alert ⏳")
            .setStyle(androidx.core.app.NotificationCompat.BigTextStyle().bigText(body).setBigContentTitle(title))
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_MAX)
            .setCategory(androidx.core.app.NotificationCompat.CATEGORY_ALARM)
            .setVisibility(androidx.core.app.NotificationCompat.VISIBILITY_PUBLIC)
            .setSilent(silentNotification)
            .setOnlyAlertOnce(false)
            .setAutoCancel(true)
            .setContentIntent(openScreenPending)
            .addAction(android.R.drawable.ic_menu_view, if (isArabic) "⏳ شاشة الاقتراب" else "⏳ Open Screen", openScreenPending)
            .addAction(android.R.drawable.ic_menu_recent_history, if (isArabic) "⏰ غفوة ٥ د" else "⏰ Snooze 5m", snoozePending)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, if (isArabic) "🔇 كتم" else "🔇 Mute", stopSoundPending)

        if (fullScreenPendingIntent != null) {
            builder.setFullScreenIntent(fullScreenPendingIntent, true)
        }

        notificationManager.notify(notifId, builder.build())
    }

    fun cancelAlertNotification(
        context: Context,
        prayerType: PrayerType,
        screenType: com.example.model.AlertScreenType
    ) {
        try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager ?: return
            val base = prayerType.ordinal * 10
            when (screenType) {
                com.example.model.AlertScreenType.ATHAN -> nm.cancel(base)
                com.example.model.AlertScreenType.APPROACHING_PRAYER -> {
                    nm.cancel(base + 1)
                    nm.cancel(base + 5)
                }
                com.example.model.AlertScreenType.IQAMA -> nm.cancel(base + 2)
                com.example.model.AlertScreenType.QIYAM_ALARM -> nm.cancel(base + 4)
            }
        } catch (_: Throwable) {}
    }
}

