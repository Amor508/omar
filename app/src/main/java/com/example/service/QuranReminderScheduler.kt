package com.example.service

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.data.SettingsDataStore
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

object QuranReminderScheduler {
    const val WORK_NAME = "QuranReminderWork"

    fun scheduleQuranReminder(context: Context, forceReplace: Boolean = false) {
        val settings = SettingsDataStore(context).loadSettings()
        
        if (!settings.isQuranReminderEnabled) {
            cancelQuranReminder(context)
            return
        }

        val now = LocalDateTime.now()
        val targetTime = LocalTime.of(settings.quranReminderHour, settings.quranReminderMinute)
        var targetDateTime = LocalDateTime.of(now.toLocalDate(), targetTime)
        
        if (targetDateTime.isBefore(now)) {
            targetDateTime = targetDateTime.plusDays(1)
        }

        val initialDelay = Duration.between(now, targetDateTime).toMinutes()

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()

        val workRequest = PeriodicWorkRequestBuilder<QuranReminderWorker>(
            repeatInterval = 24,
            repeatIntervalTimeUnit = TimeUnit.HOURS,
            flexTimeInterval = 1,
            flexTimeIntervalUnit = TimeUnit.HOURS
        )
            .setInitialDelay(initialDelay, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            if (forceReplace) ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE else ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    fun cancelQuranReminder(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }
}
