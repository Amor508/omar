package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.SettingsDataStore
import com.example.model.AppSettings
import java.time.LocalDate
import java.time.LocalDateTime

object AthkarAlarmScheduler {

    const val ACTION_MORNING_ATHKAR = "com.aistudio.omar.ACTION_MORNING_ATHKAR"
    const val ACTION_EVENING_ATHKAR = "com.aistudio.omar.ACTION_EVENING_ATHKAR"

    private fun computeNextAthkarEpochMs(settings: AppSettings, isMorning: Boolean): Long {
        val zoneId = NotificationOrchestrator.resolveZoneId(settings)
        val now = LocalDateTime.now(zoneId)
        val today = now.toLocalDate()
        val todayTime = NotificationOrchestrator.resolveDynamicAthkarTime(settings, isMorning, today)
        var targetDateTime = LocalDateTime.of(today, todayTime.withSecond(0).withNano(0))
        if (!targetDateTime.isAfter(now)) {
            val tomorrow: LocalDate = today.plusDays(1)
            val tomorrowTime = NotificationOrchestrator.resolveDynamicAthkarTime(settings, isMorning, tomorrow)
            targetDateTime = LocalDateTime.of(tomorrow, tomorrowTime.withSecond(0).withNano(0))
        }
        return targetDateTime.atZone(zoneId).toInstant().toEpochMilli()
    }

    fun collectPendingAlarms(context: Context): List<PrayerAlarmScheduler.PendingPrayerAlarm> {
        val settings = SettingsDataStore(context).loadSettings()
        val list = mutableListOf<PrayerAlarmScheduler.PendingPrayerAlarm>()

        if (settings.isMorningAthkarEnabled) {
            val triggerMs = computeNextAthkarEpochMs(settings, isMorning = true)
            val intent = Intent(context, AthkarAlarmReceiver::class.java).apply {
                action = ACTION_MORNING_ATHKAR
                addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                putExtra("EXTRA_SCHEDULED_TIME", triggerMs)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                9001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            list.add(PrayerAlarmScheduler.PendingPrayerAlarm(triggerMs, 9001, pendingIntent))
        }

        if (settings.isEveningAthkarEnabled) {
            val triggerMs = computeNextAthkarEpochMs(settings, isMorning = false)
            val intent = Intent(context, AthkarAlarmReceiver::class.java).apply {
                action = ACTION_EVENING_ATHKAR
                addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                putExtra("EXTRA_SCHEDULED_TIME", triggerMs)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                9002,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            list.add(PrayerAlarmScheduler.PendingPrayerAlarm(triggerMs, 9002, pendingIntent))
        }

        return list
    }

    fun scheduleAthkarAlarms(context: Context, refreshMasterRtc: Boolean = true) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val settings = SettingsDataStore(context).loadSettings()

        // 1. Morning Athkar Alarm (supports dynamic Fajr + 15m or fixed custom clock in configured TimeZone)
        if (settings.isMorningAthkarEnabled) {
            val triggerMs = computeNextAthkarEpochMs(settings, isMorning = true)
            val intent = Intent(context, AthkarAlarmReceiver::class.java).apply {
                action = ACTION_MORNING_ATHKAR
                addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                putExtra("EXTRA_SCHEDULED_TIME", triggerMs)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                9001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            PrayerAlarmScheduler.setHardwareAlarmClock(
                context = context,
                alarmManager = alarmManager,
                epochMillis = triggerMs,
                pendingIntent = pendingIntent,
                requestCode = 9001,
                useAlarmClock = true
            )
        } else {
            val intent = Intent(context, AthkarAlarmReceiver::class.java).apply {
                action = ACTION_MORNING_ATHKAR
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                9001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pendingIntent)
        }

        // 2. Evening Athkar Alarm (supports dynamic Asr + 20m or fixed custom clock in configured TimeZone)
        if (settings.isEveningAthkarEnabled) {
            val triggerMs = computeNextAthkarEpochMs(settings, isMorning = false)
            val intent = Intent(context, AthkarAlarmReceiver::class.java).apply {
                action = ACTION_EVENING_ATHKAR
                addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                putExtra("EXTRA_SCHEDULED_TIME", triggerMs)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                9002,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            PrayerAlarmScheduler.setHardwareAlarmClock(
                context = context,
                alarmManager = alarmManager,
                epochMillis = triggerMs,
                pendingIntent = pendingIntent,
                requestCode = 9002,
                useAlarmClock = true
            )
        } else {
            val intent = Intent(context, AthkarAlarmReceiver::class.java).apply {
                action = ACTION_EVENING_ATHKAR
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                9002,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pendingIntent)
        }

        if (refreshMasterRtc) {
            PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)
        }
    }
}
