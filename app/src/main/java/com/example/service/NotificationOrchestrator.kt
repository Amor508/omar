package com.example.service

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import com.example.calculator.PrayerTimeCalculator
import com.example.data.SettingsDataStore
import com.example.model.AppSettings
import com.example.model.PrayerType
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToLong

/**
 * Central Notification Intelligence, Reliability & Health Diagnostics Engine.
 *
 * Responsibilities:
 * 1. Persistent Delivery Health Log (tracks scheduled vs actual firing drift & smart-skip reasons).
 * 2. Live 5-Point Permission & OS AlarmClock Inspection (`AlarmManager.nextAlarmClock`).
 * 3. Real 10-Second Lock-Screen Exact Alarm Test.
 * 4. Smart Context Guards: Active Call Detection, Unified Quiet Hours, Auto-Skip Completed Worship.
 * 5. Dynamic Prayer-Anchored Athkar Timing (Fajr + 15m, Asr + 20m) using configured TimeZone.
 * 6. Distinct Haptic Vibration Patterns per alert category (Adhan vs Iqama vs Reminder).
 */
object NotificationOrchestrator {

    private const val HEALTH_PREFS = "omar_alert_health_prefs"
    private const val KEY_DELIVERY_LOG_JSON = "delivery_log_json"
    private const val MAX_LOG_ENTRIES = 15

    // Distinct Haptic Vibration Signatures
    // Adhan: Resonant dignified 3-pulse wave
    val VIBRATION_ADHAN = longArrayOf(0L, 450L, 220L, 550L, 220L, 650L)
    // Iqama: Crisp double-pulse readiness tap
    val VIBRATION_IQAMA = longArrayOf(0L, 260L, 160L, 320L)
    // Pre-Prayer / Athkar / Reminders: Gentle single subtle pulse
    val VIBRATION_REMINDER = longArrayOf(0L, 180L)

    data class AlertLogEntry(
        val timestampMs: Long,
        val titleAr: String,
        val titleEn: String,
        val statusAr: String,
        val statusEn: String,
        val driftSeconds: Long = 0L,
        val wasSkipped: Boolean = false
    )

    data class AlertHealthSnapshot(
        val notificationsEnabled: Boolean,
        val exactAlarmsAllowed: Boolean,
        val batteryUnrestricted: Boolean,
        val fullScreenIntentAllowed: Boolean,
        val dndAccessGranted: Boolean,
        val nextOsAlarmEpochMs: Long?
    ) {
        val passedCount: Int
            get() = listOf(
                notificationsEnabled,
                exactAlarmsAllowed,
                batteryUnrestricted,
                fullScreenIntentAllowed,
                dndAccessGranted
            ).count { it }

        val totalChecks: Int get() = 5
        val readinessPercent: Int get() = (passedCount * 100) / totalChecks
    }

    fun inspectAlertHealth(context: Context): AlertHealthSnapshot {
        val notifEnabled = try {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        } catch (_: Throwable) {
            true
        }

        val exactAllowed = PrayerAlarmScheduler.canScheduleExactAlarms(context)

        val batteryUnrestricted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                pm?.isIgnoringBatteryOptimizations(context.packageName) == true
            } catch (_: Throwable) {
                false
            }
        } else {
            true
        }

        val fullScreenAllowed = if (Build.VERSION.SDK_INT >= 34) {
            try {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                nm?.canUseFullScreenIntent() == true
            } catch (_: Throwable) {
                true
            }
        } else {
            true
        }

        val dndGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                nm?.isNotificationPolicyAccessGranted == true
            } catch (_: Throwable) {
                false
            }
        } else {
            true
        }

        val nextOsAlarmMs = try {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            am?.nextAlarmClock?.triggerTime?.takeIf { it > System.currentTimeMillis() }
        } catch (_: Throwable) {
            null
        }

        return AlertHealthSnapshot(
            notificationsEnabled = notifEnabled,
            exactAlarmsAllowed = exactAllowed,
            batteryUnrestricted = batteryUnrestricted,
            fullScreenIntentAllowed = fullScreenAllowed,
            dndAccessGranted = dndGranted,
            nextOsAlarmEpochMs = nextOsAlarmMs
        )
    }

    fun openFullScreenIntentSettings(context: Context) {
        try {
            val intent = if (Build.VERSION.SDK_INT >= 34) {
                Intent(
                    Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                    android.net.Uri.parse("package:${context.packageName}")
                )
            } else {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                }
            }.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Throwable) {
            try {
                val fallback = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            } catch (_: Throwable) {}
        }
    }

    fun openNotificationSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Throwable) {}
    }

    /**
     * Schedules a real exact hardware alarm 10 seconds from now so the user can lock
     * the screen and verify live end-to-end delivery (Audio + LockScreen + Vibration).
     */
    fun scheduleTenSecondLiveTest(context: Context): Long {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            ?: return 0L
        val settings = SettingsDataStore(context).loadSettings()
        val triggerAt = System.currentTimeMillis() + 10_000L
        val testSound = settings.resolveAthanSoundForPrayer(PrayerType.DHUHR)

        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = PrayerAlarmScheduler.ACTION_PRAYER_ALARM
            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TYPE, PrayerType.DHUHR.name)
            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_AR, "اختبار التنبيه الحي")
            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME_EN, "Live Alert Test")
            putExtra(PrayerAlarmScheduler.EXTRA_SCHEDULED_TIME, triggerAt)
            putExtra(PrayerAlarmScheduler.EXTRA_RESOLVED_SOUND_ID, testSound.id)
            putExtra("EXTRA_IS_TEST", true)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            98765,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        PrayerAlarmScheduler.setHardwareAlarmClock(
            context = context,
            alarmManager = alarmManager,
            epochMillis = triggerAt,
            pendingIntent = pendingIntent,
            requestCode = 98765,
            useAlarmClock = true
        )
        return triggerAt
    }

    /**
     * Detects active phone or VoIP calls without requiring READ_PHONE_STATE.
     */
    fun isPhoneCallActive(context: Context): Boolean {
        return try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
            val mode = am.mode
            mode == AudioManager.MODE_IN_CALL ||
                mode == AudioManager.MODE_IN_COMMUNICATION ||
                mode == AudioManager.MODE_RINGTONE
        } catch (_: Throwable) {
            false
        }
    }

    /**
     * Unified Quiet Hours check across all secondary alerts using the user's configured TimeZone.
     */
    fun isInUnifiedQuietHours(settings: AppSettings): Boolean {
        val hourlyQuiet = settings.hourlyDhikrQuietHoursEnabled
        val smartQuiet = settings.smartAthkarSettings.isQuietHoursEnabled
        if (!hourlyQuiet && !smartQuiet) return false

        val zoneId = resolveZoneId(settings)
        val currentHour = LocalTime.now(zoneId).hour

        fun inRange(start: Int, end: Int): Boolean {
            return if (start > end) {
                currentHour >= start || currentHour < end
            } else {
                currentHour in start until end
            }
        }

        if (hourlyQuiet && inRange(settings.hourlyDhikrQuietStartHour, settings.hourlyDhikrQuietEndHour)) {
            return true
        }
        if (smartQuiet && inRange(settings.smartAthkarSettings.quietStartHour, settings.smartAthkarSettings.quietEndHour)) {
            return true
        }
        return false
    }

    /**
     * Checks whether the user has already logged a specific worship act today
     * so we can smartly skip redundant reminders.
     *
     * Supported keys: "MORNING", "EVENING", "DAILY_WIRD", "FAJR", "DHUHR", "ASR", "MAGHRIB", "ISHA".
     */
    fun isWorshipAlreadyCompletedToday(context: Context, worshipKey: String, settings: AppSettings): Boolean {
        return try {
            val zoneId = resolveZoneId(settings)
            val dateKey = LocalDate.now(zoneId).format(DateTimeFormatter.ISO_LOCAL_DATE)
            val worshipPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "worship_tracker_prefs")
            when (worshipKey.uppercase()) {
                "MORNING" -> worshipPrefs.getBoolean("${dateKey}_azkar_m", false)
                "EVENING" -> worshipPrefs.getBoolean("${dateKey}_azkar_e", false)
                "DAILY_WIRD" -> {
                    val trackerDone = worshipPrefs.getBoolean("${dateKey}_quran", false)
                    val khatmahPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "khatmah_prefs")
                    val lastReadDate = khatmahPrefs.getString("last_sync_date", "")
                    trackerDone || (lastReadDate == dateKey)
                }
                "FAJR", "DHUHR", "ASR", "MAGHRIB", "ISHA" -> {
                    worshipPrefs.getBoolean("${dateKey}_${worshipKey.lowercase()}", false)
                }
                else -> false
            }
        } catch (_: Throwable) {
            false
        }
    }

    /**
     * Unified smart suppression gate for all secondary alerts (Athkar, Hourly Dhikr,
     * Smart Reminders, Daily Wird, Prayer Follow-up). Logs smart skips into Alert Health Log.
     */
    fun shouldSuppressSecondaryAlert(
        context: Context,
        titleAr: String,
        titleEn: String,
        scheduledTimeMs: Long = 0L,
        worshipCheckKey: String? = null,
        respectQuietHours: Boolean = true
    ): Boolean {
        val settings = SettingsDataStore(context).loadSettings()

        // 1. Active phone / VoIP call
        if (isPhoneCallActive(context)) {
            recordAlertDelivery(
                context = context,
                titleAr = titleAr,
                titleEn = titleEn,
                scheduledTimeMs = scheduledTimeMs,
                skippedReasonAr = "تم التخطي بذكاء: مكالمة هاتفية نشطة",
                skippedReasonEn = "Smart skip: active phone call"
            )
            return true
        }

        // 2. Unified Quiet Hours
        if (respectQuietHours && isInUnifiedQuietHours(settings)) {
            recordAlertDelivery(
                context = context,
                titleAr = titleAr,
                titleEn = titleEn,
                scheduledTimeMs = scheduledTimeMs,
                skippedReasonAr = "تم التخطي بذكاء: ساعات الهدوء مفعّلة",
                skippedReasonEn = "Smart skip: quiet hours active"
            )
            return true
        }

        // 3. Between Athan and Iqama
        if (settings.muteNotificationsBetweenAthanAndIqama &&
            PrayerNotificationHelper.isBetweenAthanAndIqama(context)
        ) {
            recordAlertDelivery(
                context = context,
                titleAr = titleAr,
                titleEn = titleEn,
                scheduledTimeMs = scheduledTimeMs,
                skippedReasonAr = "تم التخطي بذكاء: بين الأذان والإقامة",
                skippedReasonEn = "Smart skip: between Adhan & Iqama"
            )
            return true
        }

        // 4. Worship already completed today
        if (!worshipCheckKey.isNullOrBlank() && isWorshipAlreadyCompletedToday(context, worshipCheckKey, settings)) {
            recordAlertDelivery(
                context = context,
                titleAr = titleAr,
                titleEn = titleEn,
                scheduledTimeMs = scheduledTimeMs,
                skippedReasonAr = "تم التخطي بذكاء: أنجزت هذه العبادة اليوم ✓",
                skippedReasonEn = "Smart skip: already completed today ✓"
            )
            return true
        }

        return false
    }

    /**
     * Resolves Morning or Evening Athkar time dynamically anchored to real daily Prayer Times
     * (Morning = Fajr + 15m, Evening = Asr + 20m) when `usePrayerAnchoredAthkarTimes` is true,
     * otherwise falls back to the user's fixed manual clock time.
     */
    fun resolveDynamicAthkarTime(
        settings: AppSettings,
        isMorning: Boolean,
        date: LocalDate
    ): LocalTime {
        if (!settings.usePrayerAnchoredAthkarTimes) {
            return if (isMorning) {
                LocalTime.of(settings.morningAthkarHour.coerceIn(0, 23), settings.morningAthkarMinute.coerceIn(0, 59))
            } else {
                LocalTime.of(settings.eveningAthkarHour.coerceIn(0, 23), settings.eveningAthkarMinute.coerceIn(0, 59))
            }
        }
        return try {
            val schedule = PrayerTimeCalculator.calculatePrayerTimes(
                date = date,
                latitude = settings.customLatitude,
                longitude = settings.customLongitude,
                timeZoneId = settings.customTimeZoneId,
                settings = settings
            )
            if (isMorning) {
                val fajr = schedule.prayers.find { it.type == PrayerType.FAJR }?.time
                fajr?.plusMinutes(15) ?: LocalTime.of(settings.morningAthkarHour, settings.morningAthkarMinute)
            } else {
                val asr = schedule.prayers.find { it.type == PrayerType.ASR }?.time
                asr?.plusMinutes(20) ?: LocalTime.of(settings.eveningAthkarHour, settings.eveningAthkarMinute)
            }
        } catch (_: Throwable) {
            if (isMorning) {
                LocalTime.of(settings.morningAthkarHour.coerceIn(0, 23), settings.morningAthkarMinute.coerceIn(0, 59))
            } else {
                LocalTime.of(settings.eveningAthkarHour.coerceIn(0, 23), settings.eveningAthkarMinute.coerceIn(0, 59))
            }
        }
    }

    fun resolveZoneId(settings: AppSettings): ZoneId {
        return try {
            ZoneId.of(settings.customTimeZoneId)
        } catch (_: Throwable) {
            ZoneId.systemDefault()
        }
    }

    @Synchronized
    fun recordAlertDelivery(
        context: Context,
        titleAr: String,
        titleEn: String,
        scheduledTimeMs: Long = 0L,
        skippedReasonAr: String? = null,
        skippedReasonEn: String? = null
    ) {
        try {
            val now = System.currentTimeMillis()
            val driftSec = if (scheduledTimeMs > 0L) {
                ((now - scheduledTimeMs).toDouble() / 1000.0).roundToLong()
            } else {
                0L
            }
            val wasSkipped = !skippedReasonAr.isNullOrBlank()
            val statusAr = skippedReasonAr ?: when {
                scheduledTimeMs <= 0L -> "تم التشغيل بنجاح ✓"
                kotlin.math.abs(driftSec) <= 5L -> "وصل في موعده بدقة ✓"
                driftSec > 5L -> "وصل بتأخير ${driftSec}ث"
                else -> "وصل قبل الموعد بـ ${kotlin.math.abs(driftSec)}ث"
            }
            val statusEn = skippedReasonEn ?: when {
                scheduledTimeMs <= 0L -> "Delivered ✓"
                kotlin.math.abs(driftSec) <= 5L -> "Delivered on time ✓"
                driftSec > 5L -> "Delivered +${driftSec}s drift"
                else -> "Delivered ${driftSec}s early"
            }

            val prefs = com.example.util.DirectBootStorage.getSharedPreferences(context, HEALTH_PREFS)
            val existing = try {
                JSONArray(prefs.getString(KEY_DELIVERY_LOG_JSON, "[]") ?: "[]")
            } catch (_: Throwable) {
                JSONArray()
            }

            val newObj = JSONObject().apply {
                put("ts", now)
                put("titleAr", titleAr)
                put("titleEn", titleEn)
                put("statusAr", statusAr)
                put("statusEn", statusEn)
                put("drift", driftSec)
                put("skipped", wasSkipped)
            }

            val updated = JSONArray()
            updated.put(newObj)
            val limit = minOf(existing.length(), MAX_LOG_ENTRIES - 1)
            for (i in 0 until limit) {
                updated.put(existing.getJSONObject(i))
            }

            prefs.edit().putString(KEY_DELIVERY_LOG_JSON, updated.toString()).apply()
        } catch (_: Throwable) {}
    }

    fun getRecentAlertLogs(context: Context): List<AlertLogEntry> {
        return try {
            val prefs = com.example.util.DirectBootStorage.getSharedPreferences(context, HEALTH_PREFS)
            val arr = JSONArray(prefs.getString(KEY_DELIVERY_LOG_JSON, "[]") ?: "[]")
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        AlertLogEntry(
                            timestampMs = o.optLong("ts", 0L),
                            titleAr = o.optString("titleAr", ""),
                            titleEn = o.optString("titleEn", ""),
                            statusAr = o.optString("statusAr", ""),
                            statusEn = o.optString("statusEn", ""),
                            driftSeconds = o.optLong("drift", 0L),
                            wasSkipped = o.optBoolean("skipped", false)
                        )
                    )
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun clearAlertLogs(context: Context) {
        try {
            com.example.util.DirectBootStorage.getSharedPreferences(context, HEALTH_PREFS)
                .edit()
                .remove(KEY_DELIVERY_LOG_JSON)
                .apply()
        } catch (_: Throwable) {}
    }
}
