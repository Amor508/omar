package com.example.service

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.calculator.PrayerTimeCalculator
import com.example.data.SettingsDataStore
import com.example.model.PrayerType
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

class PrayerReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        val settings = SettingsDataStore(applicationContext).loadSettings()
        if (!settings.is15MinPrayerReminderEnabled) return Result.success()
        if (settings.muteNotificationsBetweenAthanAndIqama && PrayerNotificationHelper.isBetweenAthanAndIqama(applicationContext)) {
            return Result.success()
        }

        val zoneId = try { ZoneId.of(settings.customTimeZoneId) } catch (e: Exception) { ZoneId.systemDefault() }
        val now = LocalDateTime.now(zoneId)
        val today = LocalDate.now(zoneId)
        
        val schedule = PrayerTimeCalculator.calculatePrayerTimes(
            date = today,
            latitude = settings.customLatitude,
            longitude = settings.customLongitude,
            timeZoneId = settings.customTimeZoneId,
            settings = settings
        )

        val prefs = com.example.util.DirectBootStorage.getSharedPreferences(applicationContext, "worship_tracker_prefs")
        val dateKey = today.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)
        val delayMins = settings.prayerReminderMinutes.coerceIn(5, 120).toLong()

        for (prayer in schedule.prayers) {
            if (prayer.type == PrayerType.SUNRISE) continue
            
            val prayerDateTime = LocalDateTime.of(today, prayer.time).plusMinutes(delayMins)
            val scheduledEpochMs = prayerDateTime.atZone(zoneId).toInstant().toEpochMilli()
            // CRITICAL: Only remind within a strict 4-minute window of the scheduled reminder time!
            // Never use a 6-hour catch-up window, which caused WorkManager to dump delayed reminders when the screen turned on!
            if (!now.isBefore(prayerDateTime) && now.isBefore(prayerDateTime.plusMinutes(4))) {
                val key = "${dateKey}_${prayer.type.name.lowercase()}"
                val remindedKey = "reminded_${dateKey}_${prayer.type.name.lowercase()}"
                val isDone = prefs.getBoolean(key, false)
                val alreadyReminded = prefs.getBoolean(remindedKey, false)
                
                if (!isDone && !alreadyReminded) {
                    val suppressed = NotificationOrchestrator.shouldSuppressSecondaryAlert(
                        context = applicationContext,
                        titleAr = "تذكير بصلاة ${prayer.type.getDisplayNameAr(false)}",
                        titleEn = "${prayer.type.getDisplayNameEn(false)} Prayer Reminder",
                        scheduledTimeMs = scheduledEpochMs,
                        worshipCheckKey = prayer.type.name,
                        respectQuietHours = false
                    )
                    if (!suppressed && PrayerNotificationHelper.canPostSecondaryNotification(applicationContext, scheduledEpochMs)) {
                        prefs.edit().putBoolean(remindedKey, true).apply()
                        NotificationOrchestrator.recordAlertDelivery(
                            context = applicationContext,
                            titleAr = "تذكير بصلاة ${prayer.type.getDisplayNameAr(false)}",
                            titleEn = "${prayer.type.getDisplayNameEn(false)} Prayer Reminder",
                            scheduledTimeMs = scheduledEpochMs
                        )
                        PrayerNotificationHelper.showPrayerReminderNotification(applicationContext, prayer.type)
                    }
                }
            }
        }

        return Result.success()
    }

    companion object {
        const val WORK_NAME = "Prayer15MinReminderWork"

        fun scheduleReminderWork(context: Context) {
            val settings = SettingsDataStore(context).loadSettings()
            if (!settings.is15MinPrayerReminderEnabled) {
                WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
                return
            }

            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build()

            val workRequest = PeriodicWorkRequestBuilder<PrayerReminderWorker>(
                repeatInterval = 15,
                repeatIntervalTimeUnit = TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }

        fun cancelReminderWork(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
