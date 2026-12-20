package com.example.service

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.ui.widgets.PrayerWidget
import com.example.widget.OmarWidgetUpdater
import java.util.concurrent.TimeUnit

class PrayerTimesWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            PrayerWakeLockManager.acquireCpuWakeLock(context, 60_000L)
            val settings = com.example.data.SettingsDataStore(context).loadSettings()

            // Resurrect persistent Foreground Service automatically if OEM battery saver stopped it
            if (settings.isAlwaysOnServiceEnabled) {
                try {
                    PrayerForegroundService.startOrUpdateService(context)
                } catch (_: Throwable) {}
            }

            // Recalculate and schedule all prayer alarms, Qiyam alarms, Smart Athkar, Morning/Evening Athkar, Hourly Dhikr & Watchdog
            // in unified descending Hardware RTC order.
            PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)

            // Keep all home-screen widgets up to date
            try {
                OmarWidgetUpdater.updateAllWidgets(context)
            } catch (e: Throwable) {
                e.printStackTrace()
            }
            try {
                PrayerWidget().updateAll(context)
            } catch (e: Throwable) {
                e.printStackTrace()
            }

            Result.success()
        } catch (e: Throwable) {
            e.printStackTrace()
            Result.retry()
        }
    }

    companion object {
        const val WORK_NAME = "PrayerTimesBackgroundSyncWork"
        private const val IMMEDIATE_WORK_NAME = "PrayerTimesImmediateSyncWork"

        fun schedulePrayerWork(context: Context) {
            if (!com.example.util.DirectBootStorage.isUserUnlocked(context)) return
            try {
                val constraints = Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.NOT_REQUIRED) // Works offline without internet
                    .build()

                val workRequest = PeriodicWorkRequestBuilder<PrayerTimesWorker>(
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
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }

        fun triggerImmediateUpdate(context: Context) {
            if (!com.example.util.DirectBootStorage.isUserUnlocked(context)) return
            try {
                val oneTimeRequest = OneTimeWorkRequestBuilder<PrayerTimesWorker>()
                    .setExpedited(androidx.work.OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                    .build()
                WorkManager.getInstance(context).enqueueUniqueWork(
                    IMMEDIATE_WORK_NAME,
                    ExistingWorkPolicy.REPLACE,
                    oneTimeRequest
                )
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }
    }
}

