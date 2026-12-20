package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.SettingsDataStore
import com.example.util.DirectBootStorage
import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Hardware RTC scheduler for periodic Salawat on the Prophet ﷺ reminders.
 * Persists the next trigger timestamp in Direct Boot storage so frequent
 * PrayerAlarmScheduler refreshes never push the countdown forward prematurely.
 */
object SalawatReminderScheduler {

    const val ACTION_SALAWAT_REMINDER = "com.aistudio.omar.ACTION_SALAWAT_REMINDER"
    const val EXTRA_SCHEDULED_TIME = "EXTRA_SCHEDULED_TIME"

    private const val REQUEST_CODE = 9951
    private const val PREFS_NAME = "omar_salawat_prefs"
    private const val KEY_NEXT_TRIGGER_MS = "next_salawat_trigger_ms"
    private const val KEY_LAST_INTERVAL_MIN = "last_salawat_interval_min"

    private fun resolveNextTriggerMillis(
        context: Context,
        intervalMinutes: Int,
        forceReset: Boolean
    ): Long {
        val prefs = DirectBootStorage.getSharedPreferences(context, PREFS_NAME)
        val nowMs = System.currentTimeMillis()
        val intervalMs = intervalMinutes.coerceIn(1, 1440) * 60_000L
        val savedTrigger = prefs.getLong(KEY_NEXT_TRIGGER_MS, 0L)
        val savedInterval = prefs.getInt(KEY_LAST_INTERVAL_MIN, -1)

        val shouldComputeFresh = forceReset ||
            savedInterval != intervalMinutes ||
            savedTrigger <= nowMs + 5_000L ||
            savedTrigger > nowMs + intervalMs + 60_000L

        val nextTrigger = if (shouldComputeFresh) {
            nowMs + intervalMs
        } else {
            savedTrigger
        }

        prefs.edit()
            .putLong(KEY_NEXT_TRIGGER_MS, nextTrigger)
            .putInt(KEY_LAST_INTERVAL_MIN, intervalMinutes)
            .apply()

        return nextTrigger
    }

    fun collectPendingAlarms(context: Context): List<PrayerAlarmScheduler.PendingPrayerAlarm> {
        val settings = SettingsDataStore(context).loadSettings()
        if (!settings.isSalawatReminderEnabled) return emptyList()

        val zoneId = NotificationOrchestrator.resolveZoneId(settings)
        val isFriday = LocalDate.now(zoneId).dayOfWeek == DayOfWeek.FRIDAY
        val effectiveInterval = settings.getEffectiveSalawatIntervalMinutes(isFriday = isFriday)
        val triggerEpochMs = resolveNextTriggerMillis(context, effectiveInterval, forceReset = false)

        val intent = Intent(context, SalawatReminderReceiver::class.java).apply {
            action = ACTION_SALAWAT_REMINDER
            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            putExtra(EXTRA_SCHEDULED_TIME, triggerEpochMs)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return listOf(PrayerAlarmScheduler.PendingPrayerAlarm(triggerEpochMs, REQUEST_CODE, pendingIntent))
    }

    fun scheduleNextSalawatReminder(
        context: Context,
        forceReset: Boolean = false,
        refreshMasterRtc: Boolean = true
    ) {
        val settings = SettingsDataStore(context).loadSettings()
        if (!settings.isSalawatReminderEnabled) {
            cancelSalawatReminder(context)
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val zoneId = NotificationOrchestrator.resolveZoneId(settings)
        val isFriday = LocalDate.now(zoneId).dayOfWeek == DayOfWeek.FRIDAY
        val effectiveInterval = settings.getEffectiveSalawatIntervalMinutes(isFriday = isFriday)
        val triggerEpochMs = resolveNextTriggerMillis(context, effectiveInterval, forceReset = forceReset)

        val intent = Intent(context, SalawatReminderReceiver::class.java).apply {
            action = ACTION_SALAWAT_REMINDER
            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            putExtra(EXTRA_SCHEDULED_TIME, triggerEpochMs)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        PrayerAlarmScheduler.setHardwareAlarmClock(
            context = context,
            alarmManager = alarmManager,
            epochMillis = triggerEpochMs,
            pendingIntent = pendingIntent,
            requestCode = REQUEST_CODE,
            useAlarmClock = false
        )

        if (refreshMasterRtc) {
            PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)
        }
    }

    fun cancelSalawatReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        val intent = Intent(context, SalawatReminderReceiver::class.java).apply {
            action = ACTION_SALAWAT_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            alarmManager?.cancel(pendingIntent)
        } catch (_: Throwable) {}

        val prefs = DirectBootStorage.getSharedPreferences(context, PREFS_NAME)
        prefs.edit().remove(KEY_NEXT_TRIGGER_MS).apply()
    }
}
