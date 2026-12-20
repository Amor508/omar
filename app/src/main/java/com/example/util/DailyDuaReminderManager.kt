package com.example.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.SettingsDataStore
import com.example.service.DailyDuaReminderReceiver
import com.example.service.PrayerAlarmScheduler
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Manages the once-per-day spiritual Dua notification and once-per-day in-app popup.
 * Strictly deduplicates by local calendar date in Direct Boot aware SharedPreferences
 * so neither the daily notification nor the daily popup ever triggers more than once per day.
 */
object DailyDuaReminderManager {

    const val ACTION_DAILY_DUA_REMINDER = "com.aistudio.omar.ACTION_DAILY_DUA_REMINDER"

    const val DAILY_DUA_TEXT =
        "نسألك الدعاء لنا بالتوفيق في الوصول إلى ما نسعى إليه، وأن يجعل الله هذا السعي سعياً مباركاً، وأن يجعل الله الخير لنا فيه 🤍."

    const val CHANNEL_ID = "omar_daily_dua_channel"
    const val NOTIFICATION_ID = 774422
    private const val ALARM_REQUEST_CODE = 774422

    private const val APP_PREFS_NAME = "app_prefs"
    private const val DEDUP_PREFS_NAME = "omar_alarm_dedup_prefs"
    private const val KEY_POPUP_LAST_DATE = "daily_dua_popup_last_date"
    private const val KEY_NOTIF_LAST_DATE = "daily_dua_notif_last_date"

    private const val DAILY_HOUR = 11
    private const val DAILY_MINUTE = 0

    fun resolveZoneId(context: Context): ZoneId {
        return try {
            val tzId = SettingsDataStore(context).loadSettings().customTimeZoneId
            if (tzId.isNotBlank()) ZoneId.of(tzId) else ZoneId.systemDefault()
        } catch (_: Throwable) {
            ZoneId.systemDefault()
        }
    }

    fun shouldShowDailyPopupToday(
        context: Context,
        today: LocalDate = LocalDate.now(resolveZoneId(context))
    ): Boolean {
        val prefs = DirectBootStorage.getSharedPreferences(context, APP_PREFS_NAME)
        val lastShownDate = prefs.getString(KEY_POPUP_LAST_DATE, null)
        return lastShownDate != today.toString()
    }

    fun markDailyPopupShownToday(
        context: Context,
        today: LocalDate = LocalDate.now(resolveZoneId(context))
    ) {
        val prefs = DirectBootStorage.getSharedPreferences(context, APP_PREFS_NAME)
        prefs.edit().putString(KEY_POPUP_LAST_DATE, today.toString()).commit()
    }

    fun hasSentDailyNotificationToday(
        context: Context,
        today: LocalDate = LocalDate.now(resolveZoneId(context))
    ): Boolean {
        val prefs = DirectBootStorage.getSharedPreferences(context, DEDUP_PREFS_NAME)
        val lastSentDate = prefs.getString(KEY_NOTIF_LAST_DATE, null)
        return lastSentDate == today.toString()
    }

    fun markDailyNotificationSentToday(
        context: Context,
        today: LocalDate = LocalDate.now(resolveZoneId(context))
    ) {
        val prefs = DirectBootStorage.getSharedPreferences(context, DEDUP_PREFS_NAME)
        prefs.edit().putString(KEY_NOTIF_LAST_DATE, today.toString()).commit()
    }

    /**
     * Pure deterministic calculation for the next daily 11:00 trigger epoch millis.
     * Always schedules tomorrow if today's slot already passed OR today's notification was already delivered.
     */
    fun computeNextDailyNotificationMillis(
        nowEpochMs: Long,
        zoneId: ZoneId,
        alreadySentToday: Boolean
    ): Long {
        val nowZdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(nowEpochMs), zoneId)
        val todayTarget = ZonedDateTime.of(nowZdt.toLocalDate(), LocalTime.of(DAILY_HOUR, DAILY_MINUTE), zoneId)
        val nextTarget = if (!alreadySentToday && todayTarget.toInstant().toEpochMilli() > nowEpochMs + 5_000L) {
            todayTarget
        } else {
            todayTarget.plusDays(1)
        }
        return nextTarget.toInstant().toEpochMilli()
    }

    fun scheduleDailyNotification(context: Context) {
        try {
            val appCtx = context.applicationContext ?: context
            val alarmManager = appCtx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val zoneId = resolveZoneId(appCtx)
            val nowMs = System.currentTimeMillis()
            val today = ZonedDateTime.ofInstant(Instant.ofEpochMilli(nowMs), zoneId).toLocalDate()
            val alreadySentToday = hasSentDailyNotificationToday(appCtx, today)
            val triggerAtMillis = computeNextDailyNotificationMillis(
                nowEpochMs = nowMs,
                zoneId = zoneId,
                alreadySentToday = alreadySentToday
            )

            val intent = Intent(appCtx, DailyDuaReminderReceiver::class.java).apply {
                action = ACTION_DAILY_DUA_REMINDER
            }
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            val pendingIntent = PendingIntent.getBroadcast(appCtx, ALARM_REQUEST_CODE, intent, flags)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (PrayerAlarmScheduler.canScheduleExactAlarms(appCtx)) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                }
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    /**
     * Posts the daily Dua notification strictly once per local calendar day.
     * Returns true if posted now, false if already delivered today or blocked by system policy.
     */
    fun showDailyDuaNotificationIfDueToday(context: Context): Boolean {
        val appCtx = context.applicationContext ?: context
        val zoneId = resolveZoneId(appCtx)
        val today = LocalDate.now(zoneId)
        if (hasSentDailyNotificationToday(appCtx, today)) {
            return false
        }

        // Persist today's mark immediately before notifying so concurrent broadcasts cannot double-fire
        markDailyNotificationSentToday(appCtx, today)

        return try {
            val nm = appCtx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return false

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "تذكير الدعاء اليومي",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "إشعار يومي لطيف يظهر مرة واحدة في اليوم للتذكير بالدعاء"
                }
                nm.createNotificationChannel(channel)
            }

            val openAppIntent = Intent(appCtx, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val contentPendingIntent = PendingIntent.getActivity(
                appCtx,
                ALARM_REQUEST_CODE + 1,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(appCtx, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("دعاء وتوفيق من «مؤذن عمر» 🤍")
                .setContentText(DAILY_DUA_TEXT)
                .setStyle(NotificationCompat.BigTextStyle().bigText(DAILY_DUA_TEXT))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(contentPendingIntent)
                .build()

            nm.notify(NOTIFICATION_ID, notification)
            true
        } catch (_: SecurityException) {
            false
        } catch (e: Throwable) {
            e.printStackTrace()
            false
        }
    }
}
