package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.SettingsDataStore
import com.example.model.AppLanguage

class AthkarAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return

        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wl = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "omar:AthkarAlarmWakeLock")
        wl?.acquire(60000L)

        val settings = SettingsDataStore(context).loadSettings()
        val isArabic = settings.language == AppLanguage.ARABIC
        val action = intent.action

        val isMorning = action == AthkarAlarmScheduler.ACTION_MORNING_ATHKAR
        if ((isMorning && !settings.isMorningAthkarEnabled) || (!isMorning && !settings.isEveningAthkarEnabled)) {
            return
        }

        // Always reschedule for next day first
        AthkarAlarmScheduler.scheduleAthkarAlarms(context)

        val zoneId = try { java.time.ZoneId.of(settings.customTimeZoneId) } catch (_: Throwable) { java.time.ZoneId.systemDefault() }
        val today = java.time.LocalDate.now(zoneId)
        val dedupPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "omar_alarm_dedup_prefs")
        val dedupKey = "athkar_fired_${today}_${if (isMorning) "MORNING" else "EVENING"}"
        if (dedupPrefs.getBoolean(dedupKey, false)) {
            return
        }

        val scheduledTime = intent.getLongExtra("EXTRA_SCHEDULED_TIME", 0L)
        if (NotificationOrchestrator.shouldSuppressSecondaryAlert(
                context = context,
                titleAr = if (isMorning) "أذكار الصباح" else "أذكار المساء",
                titleEn = if (isMorning) "Morning Athkar" else "Evening Athkar",
                scheduledTimeMs = scheduledTime,
                worshipCheckKey = if (isMorning) "MORNING" else "EVENING",
                respectQuietHours = true
            )
        ) {
            return
        }
        if (!PrayerNotificationHelper.canPostSecondaryNotification(context, scheduledTime)) {
            return
        }
        dedupPrefs.edit().putBoolean(dedupKey, true).apply()
        NotificationOrchestrator.recordAlertDelivery(
            context = context,
            titleAr = if (isMorning) "أذكار الصباح" else "أذكار المساء",
            titleEn = if (isMorning) "Morning Athkar" else "Evening Athkar",
            scheduledTimeMs = scheduledTime
        )

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelId = PrayerNotificationHelper.getOrCreateCustomSoundChannel(
            context = context,
            baseChannelId = "omar_athkar_notifications",
            channelName = if (isArabic) "إشعارات الأذكار اليومية" else "Daily Athkar Notifications",
            channelDescription = if (isArabic) "تذكيرات أذكار الصباح والمساء اليومية" else "Daily morning and evening adhkar reminders",
            soundType = settings.generalNotificationSound,
            enableVibration = true,
            playSound = settings.generalNotificationSound != com.example.model.SoundType.MUTE
        )

        val title = if (isMorning) {
            if (isArabic) "☀️ أذكار الصباح مباركة" else "Blessed Morning Athkar ☀️"
        } else {
            if (isArabic) "🌙 أذكار المساء المباركة" else "Blessed Evening Athkar 🌙"
        }

        val body = if (isMorning) {
            if (isArabic) "أصبحنا وأصبح الملك لله والحمد لله. ابدأ يومك بذكر الله وحصن نفسك." else "We have reached the morning and the dominion belongs to Allah."
        } else {
            if (isArabic) "أمسينا وأمسى الملك لله والحمد لله. اختم يومك بذكر الله والأذكار الحصينة." else "We have reached the evening and the dominion belongs to Allah."
        }

        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("EXTRA_NAV_TAB", "AZKAR")
            putExtra(
                "EXTRA_AZKAR_CATEGORY",
                if (isMorning) com.example.model.AzkarCategory.MORNING.name else com.example.model.AzkarCategory.EVENING.name
            )
            putExtra("EXTRA_OPEN_ATHKAR", true)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            if (isMorning) 101 else 102,
            mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notifId = if (isMorning) 9001 else 9002
        val stopSoundIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            this.action = PrayerAlarmReceiver.ACTION_STOP_ADHAN
            putExtra(PrayerAlarmReceiver.EXTRA_NOTIFICATION_ID, notifId)
        }
        val stopSoundPendingIntent = PendingIntent.getBroadcast(
            context,
            if (isMorning) 9101 else 9102,
            stopSoundIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val markDoneIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            this.action = PrayerAlarmReceiver.ACTION_MARK_ATHKAR_DONE_BG
            putExtra(PrayerAlarmReceiver.EXTRA_ATHKAR_PERIOD, if (isMorning) "MORNING" else "EVENING")
            putExtra(PrayerAlarmReceiver.EXTRA_NOTIFICATION_ID, notifId)
        }
        val markDonePendingIntent = PendingIntent.getBroadcast(
            context,
            if (isMorning) 9201 else 9202,
            markDoneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setSilent(PrayerNotificationHelper.isMainActivityVisible || settings.generalNotificationSound == com.example.model.SoundType.MUTE)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(
                android.R.drawable.ic_menu_view,
                if (isArabic) "📖 قراءة الأذكار" else "📖 Read Athkar",
                pendingIntent
            )
            .addAction(
                android.R.drawable.checkbox_on_background,
                if (isArabic) "📿 تمّت الأذكار" else "📿 Done",
                markDonePendingIntent
            )
            .addAction(
                android.R.drawable.ic_lock_silent_mode,
                if (isArabic) "🔇 إيقاف الصوت" else "🔇 Stop Sound",
                stopSoundPendingIntent
            )

        notificationManager.notify(notifId, builder.build())

        PrayerNotificationHelper.playCustomNotificationOrDeferToChannel(
            context = context,
            soundType = settings.generalNotificationSound,
            volume = settings.notificationVolume,
            playSound = settings.generalNotificationSound != com.example.model.SoundType.MUTE
        )

        // Reschedule for next day
        AthkarAlarmScheduler.scheduleAthkarAlarms(context)
    }
}

