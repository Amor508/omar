package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.SettingsDataStore
import java.time.LocalDateTime
import java.time.ZoneId

object HourlyDhikrScheduler {

    private const val HOURLY_REQUEST_CODE = 9901

    fun collectPendingAlarms(context: Context): List<PrayerAlarmScheduler.PendingPrayerAlarm> {
        val settings = SettingsDataStore(context).loadSettings()
        if (!settings.isHourlyDhikrEnabled) return emptyList()

        val now = LocalDateTime.now()
        val nextHour = now.plusHours(1).withMinute(0).withSecond(0).withNano(0)
        val triggerEpochMs = nextHour.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val intent = Intent(context, HourlyDhikrReceiver::class.java).apply {
            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            putExtra("EXTRA_SCHEDULED_TIME", triggerEpochMs)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            HOURLY_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return listOf(PrayerAlarmScheduler.PendingPrayerAlarm(triggerEpochMs, HOURLY_REQUEST_CODE, pendingIntent))
    }

    fun scheduleNextHourlyDhikr(context: Context, refreshMasterRtc: Boolean = true) {
        val settings = SettingsDataStore(context).loadSettings()
        if (!settings.isHourlyDhikrEnabled) {
            cancelHourlyDhikr(context)
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        // Calculate next hour top of the hour
        val now = LocalDateTime.now()
        val nextHour = now.plusHours(1).withMinute(0).withSecond(0).withNano(0)
        val triggerEpochMs = nextHour.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val intent = Intent(context, HourlyDhikrReceiver::class.java).apply {
            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            putExtra("EXTRA_SCHEDULED_TIME", triggerEpochMs)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            HOURLY_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        PrayerAlarmScheduler.setHardwareAlarmClock(
            context = context,
            alarmManager = alarmManager,
            epochMillis = triggerEpochMs,
            pendingIntent = pendingIntent,
            requestCode = HOURLY_REQUEST_CODE,
            useAlarmClock = true
        )

        if (refreshMasterRtc) {
            PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)
        }
    }

    fun cancelHourlyDhikr(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, HourlyDhikrReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            HOURLY_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
