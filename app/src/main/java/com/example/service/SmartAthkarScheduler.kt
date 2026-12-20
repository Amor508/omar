package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.SettingsDataStore
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

object SmartAthkarScheduler {

    private const val REQ_CODE_MORNING = 3101
    private const val REQ_CODE_EVENING = 3102
    private const val REQ_CODE_SLEEP = 3103
    private const val REQ_CODE_QIYAM = 3104
    private const val REQ_CODE_FRIDAY = 3105
    private const val REQ_CODE_ACTIVE_INTERVAL = 3106
    private const val REQ_CODE_SNOOZE = 3107
    private const val REQ_CODE_FASTING = 3108
    private const val REQ_CODE_DAILY_WIRD = 3109

    fun collectPendingAlarms(context: Context): List<PrayerAlarmScheduler.PendingPrayerAlarm> {
        val settings = SettingsDataStore(context).loadSettings()
        val smart = settings.smartAthkarSettings
        if (!smart.isEnabled) return emptyList()

        val list = mutableListOf<PrayerAlarmScheduler.PendingPrayerAlarm>()
        val zoneId = NotificationOrchestrator.resolveZoneId(settings)
        val now = LocalDateTime.now(zoneId)

        fun addDaily(reqCode: Int, hour: Int, minute: Int, triggerType: String) {
            var scheduledTime = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
            if (!scheduledTime.isAfter(now)) {
                scheduledTime = scheduledTime.plusDays(1)
            }
            val triggerMs = scheduledTime.atZone(zoneId).toInstant().toEpochMilli()
            val intent = Intent(context, SmartAthkarReceiver::class.java).apply {
                action = SmartAthkarReceiver.ACTION_TRIGGER_SMART_ATHKAR
                addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                putExtra(SmartAthkarReceiver.EXTRA_TRIGGER_TYPE, triggerType)
                putExtra("EXTRA_SCHEDULED_TIME", triggerMs)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            list.add(PrayerAlarmScheduler.PendingPrayerAlarm(triggerMs, reqCode, pendingIntent))
        }

        // Prevent duplicate Morning/Evening alerts when primary AthkarAlarmScheduler is active
        if (smart.isMorningEnabled && !settings.isMorningAthkarEnabled) {
            val t = NotificationOrchestrator.resolveDynamicAthkarTime(settings, isMorning = true, date = now.toLocalDate())
            addDaily(REQ_CODE_MORNING, t.hour, t.minute, "MORNING")
        }
        if (smart.isEveningEnabled && !settings.isEveningAthkarEnabled) {
            val t = NotificationOrchestrator.resolveDynamicAthkarTime(settings, isMorning = false, date = now.toLocalDate())
            addDaily(REQ_CODE_EVENING, t.hour, t.minute, "EVENING")
        }
        if (smart.isSleepEnabled) addDaily(REQ_CODE_SLEEP, smart.sleepHour, smart.sleepMinute, "SLEEP")
        if (smart.isQiyamEnabled && settings.isQiyamNightReminderEnabled) addDaily(REQ_CODE_QIYAM, smart.qiyamHour, smart.qiyamMinute, "QIYAM")
        if (settings.isFastingDaysReminderEnabled) addDaily(REQ_CODE_FASTING, 20, 30, "FASTING")
        if (!settings.isQuranReminderEnabled) addDaily(REQ_CODE_DAILY_WIRD, 20, 0, "DAILY_WIRD")

        if (smart.isFridayKahfEnabled) {
            var nextFriday = now.with(TemporalAdjusters.nextOrSame(DayOfWeek.FRIDAY))
                .withHour(smart.fridayHour).withMinute(smart.fridayMinute).withSecond(0).withNano(0)
            if (!nextFriday.isAfter(now)) {
                nextFriday = nextFriday.plusWeeks(1)
            }
            val triggerMs = nextFriday.atZone(zoneId).toInstant().toEpochMilli()
            val intent = Intent(context, SmartAthkarReceiver::class.java).apply {
                action = SmartAthkarReceiver.ACTION_TRIGGER_SMART_ATHKAR
                addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                putExtra(SmartAthkarReceiver.EXTRA_TRIGGER_TYPE, "FRIDAY")
                putExtra("EXTRA_SCHEDULED_TIME", triggerMs)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                REQ_CODE_FRIDAY,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            list.add(PrayerAlarmScheduler.PendingPrayerAlarm(triggerMs, REQ_CODE_FRIDAY, pendingIntent))
        }

        return list
    }

    fun scheduleAll(context: Context, refreshMasterRtc: Boolean = true) {
        val settings = SettingsDataStore(context).loadSettings()
        val smart = settings.smartAthkarSettings

        if (!smart.isEnabled) {
            cancelAll(context)
            return
        }

        val zoneId = NotificationOrchestrator.resolveZoneId(settings)
        val today = java.time.LocalDate.now(zoneId)

        // Schedule Daily Morning only if AthkarAlarmScheduler is NOT already handling it (prevents duplicate notifications)
        if (smart.isMorningEnabled && !settings.isMorningAthkarEnabled) {
            val t = NotificationOrchestrator.resolveDynamicAthkarTime(settings, isMorning = true, date = today)
            scheduleDailyTime(context, REQ_CODE_MORNING, t.hour, t.minute, "MORNING")
        } else {
            cancel(context, REQ_CODE_MORNING)
        }

        // Schedule Daily Evening only if AthkarAlarmScheduler is NOT already handling it (prevents duplicate notifications)
        if (smart.isEveningEnabled && !settings.isEveningAthkarEnabled) {
            val t = NotificationOrchestrator.resolveDynamicAthkarTime(settings, isMorning = false, date = today)
            scheduleDailyTime(context, REQ_CODE_EVENING, t.hour, t.minute, "EVENING")
        } else {
            cancel(context, REQ_CODE_EVENING)
        }

        // Schedule Daily Sleep
        if (smart.isSleepEnabled) {
            scheduleDailyTime(context, REQ_CODE_SLEEP, smart.sleepHour, smart.sleepMinute, "SLEEP")
        } else {
            cancel(context, REQ_CODE_SLEEP)
        }

        // Schedule Daily Qiyam
        if (smart.isQiyamEnabled && settings.isQiyamNightReminderEnabled) {
            scheduleDailyTime(context, REQ_CODE_QIYAM, smart.qiyamHour, smart.qiyamMinute, "QIYAM")
        } else {
            cancel(context, REQ_CODE_QIYAM)
        }

        // Schedule Friday Kahf
        if (smart.isFridayKahfEnabled) {
            scheduleFridayTime(context, REQ_CODE_FRIDAY, smart.fridayHour, smart.fridayMinute)
        } else {
            cancel(context, REQ_CODE_FRIDAY)
        }

        // Schedule Active Interval
        if (smart.isActiveIntervalEnabled) {
            scheduleActiveInterval(context, REQ_CODE_ACTIVE_INTERVAL, smart.activeIntervalMinutes)
        } else {
            cancel(context, REQ_CODE_ACTIVE_INTERVAL)
        }

        // Schedule Sunnah Fasting reminder (Mondays, Thursdays & White Days - evaluated daily at 20:30)
        if (settings.isFastingDaysReminderEnabled) {
            scheduleDailyTime(context, REQ_CODE_FASTING, 20, 30, "FASTING")
        } else {
            cancel(context, REQ_CODE_FASTING)
        }

        // Schedule Daily Wird reminder only if QuranReminderScheduler is not already handling it
        if (!settings.isQuranReminderEnabled) {
            scheduleDailyTime(context, REQ_CODE_DAILY_WIRD, 20, 0, "DAILY_WIRD")
        } else {
            cancel(context, REQ_CODE_DAILY_WIRD)
        }

        if (refreshMasterRtc) {
            PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)
        }
    }

    fun schedulePostPrayerReminder(context: Context, delayMinutes: Int = 10) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerMs = System.currentTimeMillis() + (delayMinutes.coerceAtLeast(1) * 60 * 1000L)
        val intent = Intent(context, SmartAthkarReceiver::class.java).apply {
            action = SmartAthkarReceiver.ACTION_TRIGGER_SMART_ATHKAR
            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            putExtra(SmartAthkarReceiver.EXTRA_TRIGGER_TYPE, "POST_PRAYER")
            putExtra("EXTRA_SCHEDULED_TIME", triggerMs)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            3110,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setAlarmExact(context, alarmManager, triggerMs, pendingIntent, useHardwareClock = true, requestCode = 3110)
    }

    private fun scheduleDailyTime(
        context: Context,
        requestCode: Int,
        hour: Int,
        minute: Int,
        triggerType: String
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val settings = SettingsDataStore(context).loadSettings()
        val zoneId = NotificationOrchestrator.resolveZoneId(settings)
        val now = LocalDateTime.now(zoneId)
        var scheduledTime = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
        if (scheduledTime.isBefore(now) || scheduledTime.isEqual(now)) {
            scheduledTime = scheduledTime.plusDays(1)
        }
        val triggerMs = scheduledTime.atZone(zoneId).toInstant().toEpochMilli()

        val intent = Intent(context, SmartAthkarReceiver::class.java).apply {
            action = SmartAthkarReceiver.ACTION_TRIGGER_SMART_ATHKAR
            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            putExtra(SmartAthkarReceiver.EXTRA_TRIGGER_TYPE, triggerType)
            putExtra("EXTRA_SCHEDULED_TIME", triggerMs)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        setAlarmExact(context, alarmManager, triggerMs, pendingIntent, useHardwareClock = true, requestCode = requestCode)
    }

    private fun scheduleFridayTime(
        context: Context,
        requestCode: Int,
        hour: Int,
        minute: Int
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val settings = SettingsDataStore(context).loadSettings()
        val zoneId = NotificationOrchestrator.resolveZoneId(settings)
        val now = LocalDateTime.now(zoneId)
        var nextFriday = now.with(TemporalAdjusters.nextOrSame(DayOfWeek.FRIDAY))
            .withHour(hour).withMinute(minute).withSecond(0).withNano(0)
        if (nextFriday.isBefore(now) || nextFriday.isEqual(now)) {
            nextFriday = nextFriday.plusWeeks(1)
        }
        val triggerMs = nextFriday.atZone(zoneId).toInstant().toEpochMilli()

        val intent = Intent(context, SmartAthkarReceiver::class.java).apply {
            action = SmartAthkarReceiver.ACTION_TRIGGER_SMART_ATHKAR
            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            putExtra(SmartAthkarReceiver.EXTRA_TRIGGER_TYPE, "FRIDAY")
            putExtra("EXTRA_SCHEDULED_TIME", triggerMs)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        setAlarmExact(context, alarmManager, triggerMs, pendingIntent, useHardwareClock = true, requestCode = requestCode)
    }

    private fun scheduleActiveInterval(context: Context, requestCode: Int, intervalMins: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerMs = System.currentTimeMillis() + (intervalMins * 60 * 1000L)
        val intent = Intent(context, SmartAthkarReceiver::class.java).apply {
            action = SmartAthkarReceiver.ACTION_TRIGGER_SMART_ATHKAR
            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            putExtra(SmartAthkarReceiver.EXTRA_TRIGGER_TYPE, "ACTIVE_INTERVAL")
            putExtra("EXTRA_SCHEDULED_TIME", triggerMs)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        setAlarmExact(context, alarmManager, triggerMs, pendingIntent, useHardwareClock = false, requestCode = requestCode)
    }

    fun scheduleSnooze(context: Context, snoozeMinutes: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerMs = System.currentTimeMillis() + (snoozeMinutes * 60 * 1000L)
        val intent = Intent(context, SmartAthkarReceiver::class.java).apply {
            action = SmartAthkarReceiver.ACTION_TRIGGER_SMART_ATHKAR
            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            putExtra(SmartAthkarReceiver.EXTRA_TRIGGER_TYPE, "SNOOZE")
            putExtra("EXTRA_SCHEDULED_TIME", triggerMs)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQ_CODE_SNOOZE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        setAlarmExact(context, alarmManager, triggerMs, pendingIntent, useHardwareClock = true, requestCode = REQ_CODE_SNOOZE)
    }

    private fun setAlarmExact(
        context: Context,
        alarmManager: AlarmManager,
        triggerMs: Long,
        pendingIntent: PendingIntent,
        useHardwareClock: Boolean = true,
        requestCode: Int = 3100
    ) {
        PrayerAlarmScheduler.setHardwareAlarmClock(
            context = context,
            alarmManager = alarmManager,
            epochMillis = triggerMs,
            pendingIntent = pendingIntent,
            requestCode = requestCode,
            useAlarmClock = useHardwareClock
        )
    }


    fun cancelAll(context: Context) {
        cancel(context, REQ_CODE_MORNING)
        cancel(context, REQ_CODE_EVENING)
        cancel(context, REQ_CODE_SLEEP)
        cancel(context, REQ_CODE_QIYAM)
        cancel(context, REQ_CODE_FRIDAY)
        cancel(context, REQ_CODE_ACTIVE_INTERVAL)
        cancel(context, REQ_CODE_SNOOZE)
        cancel(context, REQ_CODE_FASTING)
        cancel(context, REQ_CODE_DAILY_WIRD)
    }

    private fun cancel(context: Context, requestCode: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, SmartAthkarReceiver::class.java).apply {
            action = SmartAthkarReceiver.ACTION_TRIGGER_SMART_ATHKAR
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
