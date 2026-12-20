package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.SettingsDataStore
import com.example.model.AppLanguage
import com.example.util.OemDeepSleepHelper
import com.example.widget.OmarWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalTime

class DeviceUnlockReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_USER_PRESENT && action != Intent.ACTION_SCREEN_ON) return

        val appCtx = context.applicationContext
        val pendingResult = try { goAsync() } catch (_: Throwable) { null }
        val finishedOnce = java.util.concurrent.atomic.AtomicBoolean(false)
        fun finishPendingResultOnce() {
            if (finishedOnce.compareAndSet(false, true)) {
                try {
                    pendingResult?.finish()
                } catch (_: Throwable) {}
            }
        }

        try {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                if (action == Intent.ACTION_SCREEN_ON) {
                    PrayerNotificationHelper.recordScreenWake(appCtx)
                    return@launch
                }

                com.example.util.DirectBootStorage.syncOnAppStartOrBoot(appCtx)

                val prefs = com.example.util.DirectBootStorage.getSharedPreferences(appCtx, PREFS_UNLOCK_MAINTENANCE)
                val now = System.currentTimeMillis()
                val lastMaintenanceMs = prefs.getLong(KEY_LAST_MAINTENANCE_MS, 0L)
                val shouldRunMaintenance = (now - lastMaintenanceMs) >= UNLOCK_MAINTENANCE_COOLDOWN_MS

                val settingsDataStore = SettingsDataStore(appCtx)
                val settings = settingsDataStore.loadSettings()

                if (shouldRunMaintenance) {
                    prefs.edit().putLong(KEY_LAST_MAINTENANCE_MS, now).apply()

                    // Refresh Home Screen Widgets cleanly in background
                    try {
                        if (OmarWidgetUpdater.hasAnyActiveWidgets(appCtx)) {
                            OmarWidgetUpdater.updateAllWidgets(appCtx)
                        }
                    } catch (_: Throwable) {}

                    // Keep alarms & workers active without blocking main thread
                    try {
                        PrayerAlarmScheduler.scheduleAllPrayerAlarms(appCtx, force = false)
                        DailyQuranHadithWorker.scheduleDailyWork(appCtx)
                        PrayerTimesWorker.schedulePrayerWork(appCtx)
                    } catch (_: Throwable) {}

                    // Only start ForegroundService from background BroadcastReceiver if allowed on current Android API / battery exemption
                    val canStartFgsFromBg = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                        OemDeepSleepHelper.isBatteryUnrestricted(appCtx)
                    if (settings.isAlwaysOnServiceEnabled && canStartFgsFromBg) {
                        try {
                            PrayerForegroundService.startService(appCtx)
                        } catch (_: Throwable) {}
                    }
                }

                // Smart Unlock Dhikr Notification
                val smartSettings = settings.smartAthkarSettings
                if (!smartSettings.isEnabled || !smartSettings.isUnlockTriggerEnabled) return@launch
                if (PrayerNotificationHelper.isBetweenAthanAndIqama(appCtx)) return@launch

                if (smartSettings.isQuietHoursEnabled) {
                    val zoneId = NotificationOrchestrator.resolveZoneId(settings)
                    val currentHour = LocalTime.now(zoneId).hour
                    val start = smartSettings.quietStartHour
                    val end = smartSettings.quietEndHour
                    val inQuietHours = if (start > end) {
                        currentHour >= start || currentHour < end
                    } else {
                        currentHour in start until end
                    }
                    if (inQuietHours) return@launch
                }

                val effectiveCooldownMins = maxOf(smartSettings.unlockCooldownMinutes, 180)
                val cooldownMs = effectiveCooldownMins * 60 * 1000L
                if (now - smartSettings.lastUnlockTriggerTimeMs < cooldownMs) {
                    return@launch
                }

                if (!PrayerNotificationHelper.canPostSecondaryNotification(appCtx)) {
                    return@launch
                }

                val updatedSmart = smartSettings.copy(lastUnlockTriggerTimeMs = now)
                settingsDataStore.saveSettings(settings.copy(smartAthkarSettings = updatedSmart))

                SmartAthkarReceiver.showSmartNotification(
                    context = appCtx,
                    isArabic = settings.language == AppLanguage.ARABIC,
                    smartSettings = updatedSmart,
                    triggerType = "DEVICE_UNLOCK"
                )
                } catch (_: Throwable) {
                } finally {
                    finishPendingResultOnce()
                }
            }
        } catch (_: Throwable) {
            finishPendingResultOnce()
        }
    }

    companion object {
        private const val PREFS_UNLOCK_MAINTENANCE = "omar_unlock_maintenance_prefs"
        private const val KEY_LAST_MAINTENANCE_MS = "last_maintenance_ms"
        private const val UNLOCK_MAINTENANCE_COOLDOWN_MS = 45_000L
    }
}
