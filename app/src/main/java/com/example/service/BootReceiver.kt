package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.SettingsDataStore
import com.example.model.AppSettings
import com.example.util.DirectBootStorage
import com.example.widget.OmarWidgetUpdater

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return

        val action = intent.action ?: return
        val validActions = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_LOCKED_BOOT_COMPLETED,
            Intent.ACTION_USER_UNLOCKED,
            "android.intent.action.QUICKBOOT_POWERON",
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED
        )
        if (action !in validActions) return

        // 1. Acquire WakeLock immediately to ensure CPU stays awake while scheduling
        try {
            PrayerWakeLockManager.acquireCpuWakeLock(context, 120_000L)
        } catch (_: Throwable) {}

        val isUserUnlocked = DirectBootStorage.isUserUnlocked(context)

        // 2. If user is unlocked, merge any Direct Boot alert state into CE and mirror full settings to DPS
        if (isUserUnlocked) {
            try {
                DirectBootStorage.syncOnAppStartOrBoot(context, force = true)
            } catch (_: Throwable) {}
        }

        // 3. Load settings safely (reads DPS automatically when before first unlock)
        val settings = try {
            SettingsDataStore(context).loadSettings()
        } catch (_: Throwable) {
            AppSettings()
        }

        // 4. PRIORITY 1: Restore exact hardware RTC prayer, Qiyam, Suhoor, Iqama, Athkar & Watchdog alarms immediately
        try {
            PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)
        } catch (e: Throwable) {
            e.printStackTrace()
        }
        try {
            com.example.util.DailyDuaReminderManager.scheduleDailyNotification(context)
        } catch (_: Throwable) {}

        // 5. PRIORITY 2: Start persistent foreground countdown service if enabled
        if (settings.isAlwaysOnServiceEnabled) {
            try {
                PrayerForegroundService.startService(context)
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }

        // 6. Unlocked-only tasks (Widgets & WorkManager use Credential Encrypted Storage and crash if run in Direct Boot)
        if (isUserUnlocked) {
            try {
                OmarWidgetUpdater.updateAllWidgets(context)
            } catch (e: Throwable) {
                e.printStackTrace()
            }
            try {
                DailyQuranHadithWorker.scheduleDailyWork(context)
            } catch (e: Throwable) {
                e.printStackTrace()
            }
            try {
                PrayerTimesWorker.schedulePrayerWork(context)
            } catch (e: Throwable) {
                e.printStackTrace()
            }
            try {
                if (settings.is15MinPrayerReminderEnabled) {
                    PrayerReminderWorker.scheduleReminderWork(context)
                }
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }
    }
}
