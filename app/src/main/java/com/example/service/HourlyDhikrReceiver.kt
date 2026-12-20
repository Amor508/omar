package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.audio.AudioSynthService
import com.example.data.HourlyDhikrDatabase
import com.example.data.SettingsDataStore
import com.example.model.AppLanguage
import com.example.model.SoundType
import java.time.LocalTime

class HourlyDhikrReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        PrayerWakeLockManager.acquireCpuWakeLock(context, 60_000L)
        val settings = SettingsDataStore(context).loadSettings()
        if (!settings.isHourlyDhikrEnabled) return

        // Always schedule next hour and refresh unified Hardware RTC queue first
        HourlyDhikrScheduler.scheduleNextHourlyDhikr(context)

        if (settings.muteNotificationsBetweenAthanAndIqama && PrayerNotificationHelper.isBetweenAthanAndIqama(context)) {
            return
        }

        val zoneId = try { java.time.ZoneId.of(settings.customTimeZoneId) } catch (_: Throwable) { java.time.ZoneId.systemDefault() }
        val nowTime = LocalTime.now(zoneId)
        val currentHour = nowTime.hour

        // CRITICAL: Hourly Dhikr is a top-of-the-hour reminder (:00).
        // If OEM Doze mode deferred the alarm and flushed it when the user turned on the screen at :12 or :45,
        // drop it immediately so it never bursts on screen wake!
        if (nowTime.minute > 3) {
            return
        }

        if (settings.hourlyDhikrQuietHoursEnabled) {
            val inQuietHours = if (settings.hourlyDhikrQuietStartHour > settings.hourlyDhikrQuietEndHour) {
                currentHour >= settings.hourlyDhikrQuietStartHour || currentHour < settings.hourlyDhikrQuietEndHour
            } else {
                currentHour in settings.hourlyDhikrQuietStartHour until settings.hourlyDhikrQuietEndHour
            }
            if (inQuietHours) {
                return
            }
        }

        val today = java.time.LocalDate.now(zoneId)
        val dedupPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "omar_alarm_dedup_prefs")
        val hourlyKey = "hourly_fired_${today}_${currentHour}"
        if (dedupPrefs.getBoolean(hourlyKey, false)) {
            return
        }

        val scheduledTime = intent.getLongExtra("EXTRA_SCHEDULED_TIME", 0L)
        if (NotificationOrchestrator.shouldSuppressSecondaryAlert(
                context = context,
                titleAr = "التذكير الساعي بالذكر",
                titleEn = "Hourly Dhikr",
                scheduledTimeMs = scheduledTime,
                respectQuietHours = true
            )
        ) {
            return
        }
        if (!PrayerNotificationHelper.canPostSecondaryNotification(context, scheduledTime)) {
            return
        }
        dedupPrefs.edit().putBoolean(hourlyKey, true).apply()
        NotificationOrchestrator.recordAlertDelivery(
            context = context,
            titleAr = "التذكير الساعي بالذكر",
            titleEn = "Hourly Dhikr",
            scheduledTimeMs = scheduledTime
        )

        showHourlyNotification(context, settings.language == AppLanguage.ARABIC, settings.isHourlyDhikrSoundEnabled)
    }

    companion object {
        const val CHANNEL_ID = "omar_hourly_dhikr_channel_v2"
        const val NOTIFICATION_ID = 2001

        fun showHourlyNotification(context: Context, isArabic: Boolean, playSound: Boolean) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val currentSettings = SettingsDataStore(context).loadSettings()

            val dynamicChannelId = PrayerNotificationHelper.getOrCreateCustomSoundChannel(
                context = context,
                baseChannelId = "omar_hourly_dhikr_channel",
                channelName = if (isArabic) "التذكير الساعي بالأدعية وقراءة القرآن" else "Hourly Quran & Dua Reminder",
                channelDescription = if (isArabic) "إشعارات دورية بالأدعية المستجابة وتدبر آيات القرآن الكريم" else "Hourly Islamic reminders & Quran reflections",
                soundType = currentSettings.hourlyDhikrSound,
                enableVibration = true,
                playSound = playSound
            )

            val zoneId = NotificationOrchestrator.resolveZoneId(currentSettings)
            val item = HourlyDhikrDatabase.getRandomItem(
                date = java.time.LocalDate.now(zoneId),
                time = java.time.LocalTime.now(zoneId)
            )
            val title = if (isArabic) item.titleAr else item.titleEn
            val body = if (isArabic) "${item.textAr}\n(${item.sourceAr})" else "${item.textEn}\n(${item.sourceEn})"

            val matchedCategory = when {
                item.titleAr.contains("حديث") || item.sourceAr.contains("البخاري") || item.sourceAr.contains("مسلم") || item.sourceAr.contains("الترمذي") ->
                    com.example.model.AzkarCategory.PROPHETIC_HADITHS.name
                item.titleAr.contains("آية") || item.titleAr.contains("قرآن") || item.sourceAr.contains("سورة") ->
                    com.example.model.AzkarCategory.QURANIC_DUA.name
                item.titleAr.contains("السلف") ->
                    com.example.model.AzkarCategory.SALAF_ATHKAR.name
                item.titleAr.contains("استغفار") || item.titleAr.contains("توبة") ->
                    com.example.model.AzkarCategory.ISTIGHFAR_TAWBAH.name
                item.titleAr.contains("رزق") || item.titleAr.contains("بركة") ->
                    com.example.model.AzkarCategory.PROVISION_BLESSING.name
                item.titleAr.contains("فرج") || item.titleAr.contains("كرب") || item.titleAr.contains("هم") ->
                    com.example.model.AzkarCategory.RELIEF_ANXIETY.name
                else -> com.example.model.AzkarCategory.JAWAMI_DUA.name
            }

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("EXTRA_NAV_TAB", "AZKAR")
                putExtra("EXTRA_AZKAR_CATEGORY", matchedCategory)
                putExtra("EXTRA_OPEN_DHIKR_DIALOG", true)
                putExtra("EXTRA_DHIKR_TITLE", title)
                putExtra("EXTRA_DHIKR_TEXT", if (isArabic) item.textAr else item.textEn)
                putExtra("EXTRA_DHIKR_SOURCE", if (isArabic) item.sourceAr else item.sourceEn)
                putExtra("EXTRA_DHIKR_TEXT_EN", item.textEn)
                putExtra("EXTRA_DHIKR_SOURCE_EN", item.sourceEn)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                (System.currentTimeMillis() % 10000).toInt(),
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val stopSoundIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                action = PrayerAlarmReceiver.ACTION_STOP_ADHAN
                putExtra(PrayerAlarmReceiver.EXTRA_NOTIFICATION_ID, NOTIFICATION_ID)
            }
            val stopSoundPendingIntent = PendingIntent.getBroadcast(
                context,
                7709,
                stopSoundIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, dynamicChannelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(if (isArabic) item.textAr else item.textEn)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setSilent(PrayerNotificationHelper.isMainActivityVisible || !playSound)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .addAction(
                    android.R.drawable.ic_menu_view,
                    if (isArabic) "📖 فتح الذكر والآية" else "📖 Open Reflection",
                    pendingIntent
                )
                .addAction(
                    android.R.drawable.ic_lock_silent_mode,
                    if (isArabic) "🔇 إيقاف الصوت" else "🔇 Stop Sound",
                    stopSoundPendingIntent
                )
                .build()

            notificationManager.notify(NOTIFICATION_ID, notification)

            PrayerNotificationHelper.playCustomNotificationOrDeferToChannel(
                context = context,
                soundType = currentSettings.hourlyDhikrSound,
                volume = currentSettings.notificationVolume,
                playSound = playSound
            )
        }
    }
}

