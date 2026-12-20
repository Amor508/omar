package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import com.example.data.SettingsDataStore
import com.example.model.AppLanguage

class QuranReminderWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val settings = SettingsDataStore(context).loadSettings()
        
        if (settings.isQuranReminderEnabled) {
            val sinceWakeMs = System.currentTimeMillis() - PrayerNotificationHelper.getLastScreenWakeMs(context)
            if (sinceWakeMs in 0L..60_000L) {
                return Result.success()
            }
            val zoneId = try { java.time.ZoneId.of(settings.customTimeZoneId) } catch (_: Throwable) { java.time.ZoneId.systemDefault() }
            val nowTime = java.time.LocalTime.now(zoneId)
            val scheduledTime = java.time.LocalTime.of(settings.quranReminderHour, settings.quranReminderMinute)
            val diffMins = kotlin.math.abs(java.time.Duration.between(scheduledTime, nowTime).toMinutes())
            if (diffMins > 5) {
                return Result.success()
            }
            val today = java.time.LocalDate.now(zoneId)
            val dedupPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "omar_alarm_dedup_prefs")
            val dailyKey = "quran_reminder_worker_fired_$today"
            if (dedupPrefs.getBoolean(dailyKey, false)) {
                return Result.success()
            }
            if (!PrayerNotificationHelper.canPostSecondaryNotification(context)) {
                return Result.success()
            }
            dedupPrefs.edit().putBoolean(dailyKey, true).apply()
            showQuranReminderNotification(context, settings.language == AppLanguage.ARABIC)
        }

        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "quran_reminder_channel"
        const val NOTIFICATION_ID = 3002

        fun showQuranReminderNotification(context: Context, isArabic: Boolean) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val settings = SettingsDataStore(context).loadSettings()
            val customSound = settings.generalNotificationSound

            val dynamicChannelId = PrayerNotificationHelper.getOrCreateCustomSoundChannel(
                context = context,
                baseChannelId = CHANNEL_ID,
                channelName = if (isArabic) "تذكير ورد القرآن اليومي" else "Daily Quran Reminder",
                channelDescription = if (isArabic) "تذكير يومي بقراءة وردك من القرآن" else "Daily reminder to read your Quran portion",
                soundType = customSound,
                enableVibration = true,
                playSound = customSound != com.example.model.SoundType.MUTE
            )

            val zoneId = try {
                java.time.ZoneId.of(settings.customTimeZoneId)
            } catch (_: Throwable) {
                java.time.ZoneId.systemDefault()
            }
            val todayKey = java.time.LocalDate.now(zoneId)
                .format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)

            val khatmahPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "khatmah_prefs")
            val fallbackPage = try {
                if (com.example.util.DirectBootStorage.isUserUnlocked(context)) {
                    com.example.data.BookmarkRepository.getInstance(context).getSavedMushafPage()
                } else {
                    com.example.util.DirectBootStorage.getSharedPreferences(context, "mushaf_prefs")
                        .getInt("saved_mushaf_page", 1)
                }
            } catch (_: Throwable) {
                com.example.util.DirectBootStorage.getSharedPreferences(context, "quran_prefs")
                    .getInt("last_page", 1)
            }
            val currentWirdPage = khatmahPrefs.getInt("current_page", fallbackPage).coerceIn(1, 604)
            val targetDays = khatmahPrefs.getInt("target_days", 30).coerceAtLeast(1)
            val pagesPerDay = (604 / targetDays).coerceAtLeast(1)
            val syncDate = khatmahPrefs.getString("daily_sync_date", "")
            val pagesReadToday = if (syncDate == todayKey) khatmahPrefs.getInt("pages_read_today", 0).coerceAtLeast(0) else 0
            val remainingToday = (pagesPerDay - pagesReadToday).coerceAtLeast(0)
            val endWirdPage = (currentWirdPage + remainingToday - 1).coerceIn(currentWirdPage, 604)

            val item = com.example.data.HourlyDhikrDatabase.getRandomItem(
                date = java.time.LocalDate.now(zoneId),
                time = java.time.LocalTime.now(zoneId)
            )
            val title = if (isArabic) {
                if (remainingToday == 0) {
                    "🌟 أتممت وردك اليومي ($pagesPerDay صفحة) • صفحة $currentWirdPage"
                } else {
                    "📖 وردك اليومي: متبقي $remainingToday صفحة (ص $currentWirdPage ← $endWirdPage)"
                }
            } else {
                if (remainingToday == 0) {
                    "🌟 Daily Wird Complete ($pagesPerDay pages) • Page $currentWirdPage"
                } else {
                    "📖 Daily Wird: $remainingToday pages left (p.$currentWirdPage–$endWirdPage)"
                }
            }
            val progressLine = if (isArabic) {
                if (remainingToday == 0) "ما شاء الله! واصِل التلاوة أو المراجعة من صفحة $currentWirdPage"
                else "أنجزت اليوم $pagesReadToday من $pagesPerDay صفحة ضمن خطة ختمتك"
            } else {
                if (remainingToday == 0) "Great consistency! Continue reading from page $currentWirdPage"
                else "Read $pagesReadToday of $pagesPerDay pages today in your Khatmah plan"
            }
            val body = if (isArabic) {
                "$progressLine\n${item.textAr} (${item.sourceAr})"
            } else {
                "$progressLine\n${item.textEn} (${item.sourceEn})"
            }

            val deepLinkIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("EXTRA_NAV_TAB", "QURAN")
                putExtra("EXTRA_MUSHAF_PAGE", currentWirdPage)
                putExtra("EXTRA_OPEN_DHIKR_DIALOG", true)
                putExtra("EXTRA_DHIKR_TITLE", if (isArabic) item.titleAr else item.titleEn)
                putExtra("EXTRA_DHIKR_TEXT", if (isArabic) item.textAr else item.textEn)
                putExtra("EXTRA_DHIKR_SOURCE", if (isArabic) item.sourceAr else item.sourceEn)
            }

            val pendingIntent = PendingIntent.getActivity(
                context,
                NOTIFICATION_ID,
                deepLinkIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, dynamicChannelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(progressLine)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSilent(PrayerNotificationHelper.isMainActivityVisible)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)

            if (remainingToday > 0) {
                val completeIntent = Intent(context, com.example.widget.OmarQuranKhatmahWidget::class.java).apply {
                    action = com.example.widget.OmarQuranKhatmahWidget.ACTION_COMPLETE_WIRD_TODAY
                }
                val completePendingIntent = PendingIntent.getBroadcast(
                    context,
                    NOTIFICATION_ID + 100,
                    completeIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val completeActionTitle = if (isArabic) "تم إتمام الورد ✓" else "Mark Wird Done ✓"
                builder.addAction(0, completeActionTitle, completePendingIntent)
            }

            notificationManager.notify(NOTIFICATION_ID, builder.build())

            PrayerNotificationHelper.playCustomNotificationOrDeferToChannel(
                context = context,
                soundType = customSound,
                volume = settings.notificationVolume,
                playSound = customSound != com.example.model.SoundType.MUTE
            )
        }
    }
}
