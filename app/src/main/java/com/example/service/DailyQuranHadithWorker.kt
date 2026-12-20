package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import com.example.audio.AudioSynthService
import com.example.data.HourlyDhikrDatabase
import com.example.data.SettingsDataStore
import com.example.model.AppLanguage
import com.example.model.SoundType
import java.util.concurrent.TimeUnit

class DailyQuranHadithWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val settings = SettingsDataStore(context).loadSettings()
        if (settings.muteNotificationsBetweenAthanAndIqama && PrayerNotificationHelper.isBetweenAthanAndIqama(context)) {
            return Result.success()
        }

        // Prevent WorkManager from dumping this notification right when the user presses the power button after sleep
        val sinceWakeMs = System.currentTimeMillis() - PrayerNotificationHelper.getLastScreenWakeMs(context)
        if (sinceWakeMs in 0L..60_000L) {
            return Result.success()
        }
        if (!PrayerNotificationHelper.canPostSecondaryNotification(context)) {
            return Result.success()
        }

        val zoneId = try { java.time.ZoneId.of(settings.customTimeZoneId) } catch (_: Throwable) { java.time.ZoneId.systemDefault() }
        val today = java.time.LocalDate.now(zoneId)
        val dedupPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "omar_alarm_dedup_prefs")
        val dailyKey = "daily_quran_hadith_fired_$today"
        if (dedupPrefs.getBoolean(dailyKey, false)) {
            return Result.success()
        }
        dedupPrefs.edit().putBoolean(dailyKey, true).apply()

        val isArabic = settings.language == AppLanguage.ARABIC
        showDailyQuranHadithNotification(context, isArabic, settings.isHourlyDhikrSoundEnabled)

        return Result.success()
    }

    companion object {
        const val WORK_NAME = "DailyQuranHadithWork"
        const val CHANNEL_ID = "omar_daily_verse_hadith_channel"
        const val NOTIFICATION_ID = 3005

        fun scheduleDailyWork(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build()

            val dailyWorkRequest = PeriodicWorkRequestBuilder<DailyQuranHadithWorker>(
                repeatInterval = 24,
                repeatIntervalTimeUnit = TimeUnit.HOURS,
                flexTimeInterval = 2,
                flexTimeIntervalUnit = TimeUnit.HOURS
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                dailyWorkRequest
            )
        }

        fun showDailyQuranHadithNotification(context: Context, isArabic: Boolean, playSound: Boolean) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val settings = SettingsDataStore(context).loadSettings()
            val customSound = settings.generalNotificationSound

            val dynamicChannelId = PrayerNotificationHelper.getOrCreateCustomSoundChannel(
                context = context,
                baseChannelId = CHANNEL_ID,
                channelName = if (isArabic) "آية وحديث اليوم (مؤذن عمر)" else "Daily Quran Verse & Hadith (Muezzin Omar)",
                channelDescription = if (isArabic) "إشعارات يومية مباركة بآيات القرآن الكريم والأحاديث النبوية الصحيحة" else "Daily Islamic verses and authentic Hadith reflections",
                soundType = customSound,
                enableVibration = true,
                playSound = playSound
            )

            val khatmahPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "khatmah_prefs")
            val quranPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "quran_prefs")
            val mushafPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "mushaf_prefs")
            val currentWirdPage = khatmahPrefs.getInt(
                "current_page",
                mushafPrefs.getInt("saved_mushaf_page", quranPrefs.getInt("last_page", 1))
            ).coerceIn(1, 604)

            val zoneId = NotificationOrchestrator.resolveZoneId(settings)
            val item = HourlyDhikrDatabase.getRandomItem(
                date = java.time.LocalDate.now(zoneId),
                time = java.time.LocalTime.now(zoneId)
            )
            val title = if (isArabic) "📖 الورد القرآني اليومي • صفحة $currentWirdPage" else "📖 Daily Quran Portion • Page $currentWirdPage"
            val body = if (isArabic) "تذكير الورد اليومي: ${item.textAr}\n(اضغط للمتابعة والقراءة من الصفحة $currentWirdPage)" else "Daily Wird Reminder: ${item.textEn}\n(Tap to continue reading at page $currentWirdPage)"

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
                3005,
                deepLinkIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val stopSoundIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                action = PrayerAlarmReceiver.ACTION_STOP_ADHAN
                putExtra(PrayerAlarmReceiver.EXTRA_NOTIFICATION_ID, NOTIFICATION_ID)
            }
            val stopSoundPending = PendingIntent.getBroadcast(
                context,
                3105,
                stopSoundIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, dynamicChannelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSilent(PrayerNotificationHelper.isMainActivityVisible || !playSound)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .addAction(
                    R.mipmap.ic_launcher,
                    if (isArabic) "قراءة الورد بالمصحف 📖" else "Read Mushaf Page 📖",
                    pendingIntent
                )
                .addAction(
                    android.R.drawable.ic_lock_silent_mode,
                    if (isArabic) "🔇 إيقاف الصوت" else "🔇 Stop Sound",
                    stopSoundPending
                )

            notificationManager.notify(NOTIFICATION_ID, builder.build())

            PrayerNotificationHelper.playCustomNotificationOrDeferToChannel(
                context = context,
                soundType = customSound,
                volume = settings.notificationVolume,
                playSound = playSound
            )
        }
    }
}
