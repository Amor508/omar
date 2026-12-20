package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.calculator.PrayerTimeCalculator
import com.example.data.SettingsDataStore
import com.example.model.PrayerType
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

object PrayerAlarmScheduler {

    const val ACTION_PRAYER_ALARM = "com.aistudio.omar.ACTION_PRAYER_ALARM"
    const val ACTION_PRE_PRAYER_ALARM = "com.aistudio.omar.ACTION_PRE_PRAYER_ALARM"
    const val ACTION_IMMEDIATE_PRE_ATHAN_ALARM = "com.aistudio.omar.ACTION_IMMEDIATE_PRE_ATHAN_ALARM"
    const val ACTION_IQAMA_ALARM = "com.aistudio.omar.ACTION_IQAMA_ALARM"
    const val ACTION_TAWASHIH_ALARM = "com.aistudio.omar.ACTION_TAWASHIH_ALARM"
    const val ACTION_QIYAM_ALARM = "com.aistudio.omar.ACTION_QIYAM_ALARM"
    const val ACTION_SACRED_EVE_REMINDER = "com.aistudio.omar.ACTION_SACRED_EVE_REMINDER"
    const val ACTION_PRE_IMSAK_REMINDER = "com.aistudio.omar.ACTION_PRE_IMSAK_REMINDER"
    const val ACTION_DEEP_SLEEP_WATCHDOG = "com.aistudio.omar.ACTION_DEEP_SLEEP_WATCHDOG"
    private const val WATCHDOG_REQUEST_CODE = 888888
    private const val SACRED_EVE_REQUEST_CODE_BASE = 290000
    private const val PRE_IMSAK_REQUEST_CODE_BASE = 295000

    const val EXTRA_PRAYER_TYPE = "extra_prayer_type"
    const val EXTRA_PRAYER_NAME_AR = "extra_prayer_name_ar"
    const val EXTRA_PRAYER_NAME_EN = "extra_prayer_name_en"
    const val EXTRA_IS_PRE_PRAYER = "extra_is_pre_prayer"
    const val EXTRA_IS_IMMEDIATE_PRE_ATHAN = "extra_is_immediate_pre_athan"
    const val EXTRA_IS_IQAMA = "extra_is_iqama"
    const val EXTRA_IS_TAWASHIH = "extra_is_tawashih"
    const val EXTRA_IS_QIYAM = "extra_is_qiyam"
    const val EXTRA_SCHEDULED_TIME = "extra_scheduled_time"
    const val EXTRA_RESOLVED_SOUND_ID = "extra_resolved_sound_id"
    const val EXTRA_EVE_TITLE = "extra_eve_title"
    const val EXTRA_EVE_BODY = "extra_eve_body"
    const val EXTRA_EVE_TAG = "extra_eve_tag"

    @Volatile
    private var lastScheduleRunMs: Long = 0L

    fun canScheduleExactAlarms(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            try {
                alarmManager?.canScheduleExactAlarms() == true
            } catch (e: Throwable) {
                false
            }
        } else {
            true
        }
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                val intent = Intent(
                    android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    android.net.Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (e: Throwable) {
                try {
                    val intent = Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                } catch (ex: Throwable) {
                    ex.printStackTrace()
                }
            }
        }
    }

    data class PendingPrayerAlarm(
        val epochMillis: Long,
        val requestCode: Int,
        val pendingIntent: PendingIntent
    )

    fun scheduleAllPrayerAlarms(context: Context, force: Boolean = false) {
        val nowMs = System.currentTimeMillis()
        if (!force && (nowMs - lastScheduleRunMs) < 800L) {
            return
        }
        lastScheduleRunMs = nowMs

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val settings = SettingsDataStore(context).loadSettings()
        val dedupPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "omar_alarm_dedup_prefs")

        // One-time cleanup of any legacy orphaned URI alarms in AlarmManager on Android 14+ (never run repeatedly)
        if (Build.VERSION.SDK_INT >= 34 && !dedupPrefs.getBoolean("uri_alarms_purged_v4", false)) {
            try {
                alarmManager.cancelAll()
                dedupPrefs.edit()
                    .putBoolean("uri_alarms_purged_v3", true)
                    .putBoolean("uri_alarms_purged_v4", true)
                    .apply()
            } catch (_: Throwable) {}
        }

        val zoneId = try {
            ZoneId.of(settings.customTimeZoneId)
        } catch (e: Exception) {
            ZoneId.systemDefault()
        }

        val today = LocalDate.now(zoneId)
        val upcomingAlarms = mutableListOf<PendingPrayerAlarm>()

        // Helper to check if an alarm is genuinely in the future and has NOT already fired for this minute slot
        fun isFutureUnfiredAlarm(date: LocalDate, categoryKey: String, prayerType: PrayerType, targetEpochMs: Long): Boolean {
            if (targetEpochMs <= nowMs + 3_000L) return false
            val minuteSlot = targetEpochMs / 60_000L
            val oncePerDayKey = "fired_v3_${date}_${categoryKey}_${prayerType.name}_${minuteSlot}"
            return !dedupPrefs.getBoolean(oncePerDayKey, false)
        }

        // Schedule for today and tomorrow (0..1)
        for (dayOffset in 0..1) {
            val date = today.plusDays(dayOffset.toLong())
            val schedule = PrayerTimeCalculator.calculatePrayerTimes(
                date = date,
                latitude = settings.customLatitude,
                longitude = settings.customLongitude,
                timeZoneId = settings.customTimeZoneId,
                settings = settings
            )

            for (prayer in schedule.prayers) {
                if (prayer.type == PrayerType.SUNRISE) continue

                val prayerSetting = settings.getSettingForPrayer(prayer.type)
                val cleanPrayerTime = prayer.time.withSecond(0).withNano(0)
                val prayerDateTime = LocalDateTime.of(date, cleanPrayerTime)
                val prayerEpochMillis = prayerDateTime.atZone(zoneId).toInstant().toEpochMilli()

                // Deterministic request codes per dayOffset (0..1) and also legacy dayOfYear codes for clean cancellation
                val slotBase = (dayOffset * 100) + prayer.type.ordinal
                val legacyBase = (date.dayOfYear * 100) + prayer.type.ordinal

                // 0. Qiyam Al-Layl & Suhoor Wakeup Alarms (before Fajr)
                if (prayer.type == PrayerType.FAJR) {
                    val qiyamRequestCode = slotBase + 200000
                    val legacyQiyamCode = (date.dayOfYear * 100) + 200000
                    cancelBroadcastAlarm(context, alarmManager, ACTION_QIYAM_ALARM, legacyQiyamCode)

                    val qiyamDateTime = prayerDateTime.minusMinutes(settings.qiyamMinutesBeforeFajr.toLong())
                    val qiyamEpochMillis = qiyamDateTime.atZone(zoneId).toInstant().toEpochMilli()
                    if (settings.isQiyamNightReminderEnabled && settings.qiyamMinutesBeforeFajr > 0 &&
                        isFutureUnfiredAlarm(date, "QIYAM", PrayerType.FAJR, qiyamEpochMillis)
                    ) {
                        val qiyamIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                            action = ACTION_QIYAM_ALARM
                            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                            putExtra(EXTRA_PRAYER_TYPE, PrayerType.FAJR.name)
                            putExtra(EXTRA_PRAYER_NAME_AR, PrayerType.FAJR.nameAr)
                            putExtra(EXTRA_PRAYER_NAME_EN, PrayerType.FAJR.nameEn)
                            putExtra(EXTRA_IS_QIYAM, true)
                            putExtra("EXTRA_IS_SUHOOR_ALARM", false)
                            putExtra(EXTRA_SCHEDULED_TIME, qiyamEpochMillis)
                            putExtra(EXTRA_RESOLVED_SOUND_ID, settings.qiyamAlarmSound.id)
                            putExtra("EXTRA_TARGET_PRAYER_EPOCH", prayerEpochMillis)
                        }
                        val qiyamPendingIntent = PendingIntent.getBroadcast(
                            context,
                            qiyamRequestCode,
                            qiyamIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        upcomingAlarms.add(PendingPrayerAlarm(qiyamEpochMillis, qiyamRequestCode, qiyamPendingIntent))
                    } else {
                        cancelBroadcastAlarm(context, alarmManager, ACTION_QIYAM_ALARM, qiyamRequestCode)
                    }

                    // 0b. Dedicated Suhoor Mesaharaty Alarm (before Fajr)
                    val suhoorRequestCode = slotBase + 250000
                    val suhoorDateTime = prayerDateTime.minusMinutes(settings.suhoorMinutesBeforeFajr.toLong())
                    val suhoorEpochMillis = suhoorDateTime.atZone(zoneId).toInstant().toEpochMilli()
                    if (settings.isSuhoorAlarmEnabled && settings.suhoorMinutesBeforeFajr > 0 &&
                        isFutureUnfiredAlarm(date, "SUHOOR", PrayerType.FAJR, suhoorEpochMillis)
                    ) {
                        val suhoorIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                            action = ACTION_QIYAM_ALARM
                            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                            putExtra(EXTRA_PRAYER_TYPE, PrayerType.FAJR.name)
                            putExtra(EXTRA_PRAYER_NAME_AR, PrayerType.FAJR.nameAr)
                            putExtra(EXTRA_PRAYER_NAME_EN, PrayerType.FAJR.nameEn)
                            putExtra(EXTRA_IS_QIYAM, true)
                            putExtra("EXTRA_IS_SUHOOR_ALARM", true)
                            putExtra(EXTRA_SCHEDULED_TIME, suhoorEpochMillis)
                            putExtra(EXTRA_RESOLVED_SOUND_ID, settings.suhoorAlarmSound.id)
                            putExtra("EXTRA_TARGET_PRAYER_EPOCH", prayerEpochMillis)
                        }
                        val suhoorPendingIntent = PendingIntent.getBroadcast(
                            context,
                            suhoorRequestCode,
                            suhoorIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        upcomingAlarms.add(PendingPrayerAlarm(suhoorEpochMillis, suhoorRequestCode, suhoorPendingIntent))
                    } else {
                        cancelBroadcastAlarm(context, alarmManager, ACTION_QIYAM_ALARM, suhoorRequestCode)
                    }
                }

                val mainRequestCode = slotBase + 10000
                val preRequestCode = slotBase + 50000
                val immediatePreRequestCode = slotBase + 75000
                val iqamaRequestCode = slotBase + 100000
                val tawashihRequestCode = slotBase + 150000

                // Always cancel legacy dayOfYear request codes if present
                cancelBroadcastAlarm(context, alarmManager, ACTION_PRAYER_ALARM, legacyBase)
                cancelBroadcastAlarm(context, alarmManager, ACTION_PRE_PRAYER_ALARM, legacyBase + 50000)
                cancelBroadcastAlarm(context, alarmManager, ACTION_IQAMA_ALARM, legacyBase + 100000)
                cancelBroadcastAlarm(context, alarmManager, ACTION_TAWASHIH_ALARM, legacyBase + 150000)

                if (!prayerSetting.enabled) {
                    cancelBroadcastAlarm(context, alarmManager, ACTION_PRAYER_ALARM, mainRequestCode)
                    cancelBroadcastAlarm(context, alarmManager, ACTION_PRE_PRAYER_ALARM, preRequestCode)
                    cancelBroadcastAlarm(context, alarmManager, ACTION_IMMEDIATE_PRE_ATHAN_ALARM, immediatePreRequestCode)
                    cancelBroadcastAlarm(context, alarmManager, ACTION_IQAMA_ALARM, iqamaRequestCode)
                    cancelBroadcastAlarm(context, alarmManager, ACTION_TAWASHIH_ALARM, tawashihRequestCode)
                    continue
                }

                val isFridayDate = date.dayOfWeek == java.time.DayOfWeek.FRIDAY
                val displayNameAr = prayer.type.getDisplayNameAr(isFridayDate)
                val displayNameEn = prayer.type.getDisplayNameEn(isFridayDate)

                // 1. Main Prayer Alarm (Azan)
                if (isFutureUnfiredAlarm(date, "ATHAN", prayer.type, prayerEpochMillis)) {
                    val isRamadanForDate = try {
                        com.example.calculator.HijriCalendarHelper.getHijriTripleOneBased(date, settings.hijriDateOffset).second == 9 ||
                            settings.seasonalDecorationMode == com.example.model.SeasonalDecorationMode.ALWAYS_RAMADAN
                    } catch (_: Throwable) {
                        com.example.data.SacredSeasonsDatabase.isRamadanActiveOrPreviewed(settings)
                    }
                    val resolvedAthanSound = settings.resolveAthanSoundForPrayer(
                        prayerType = prayer.type,
                        daySeed = date.dayOfYear,
                        isRamadan = isRamadanForDate
                    )
                    val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                        action = ACTION_PRAYER_ALARM
                        addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                        putExtra(EXTRA_PRAYER_TYPE, prayer.type.name)
                        putExtra(EXTRA_PRAYER_NAME_AR, displayNameAr)
                        putExtra(EXTRA_PRAYER_NAME_EN, displayNameEn)
                        putExtra(EXTRA_IS_PRE_PRAYER, false)
                        putExtra(EXTRA_SCHEDULED_TIME, prayerEpochMillis)
                        putExtra(EXTRA_RESOLVED_SOUND_ID, resolvedAthanSound.id)
                        putExtra("EXTRA_TARGET_PRAYER_EPOCH", prayerEpochMillis)
                    }
                    val pendingIntent = PendingIntent.getBroadcast(
                        context,
                        mainRequestCode,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    upcomingAlarms.add(PendingPrayerAlarm(prayerEpochMillis, mainRequestCode, pendingIntent))
                } else {
                    cancelBroadcastAlarm(context, alarmManager, ACTION_PRAYER_ALARM, mainRequestCode)
                }

                // 2. Pre-Prayer Warning Alarm
                val reminderMins = prayerSetting.reminderMinutesBefore
                val prePrayerDateTime = prayerDateTime.minusMinutes(reminderMins.toLong())
                val preEpochMillis = prePrayerDateTime.atZone(zoneId).toInstant().toEpochMilli()
                if (settings.isPrePrayerEnabled && reminderMins > 0 &&
                    prayerSetting.reminderMethod != com.example.model.NotificationMethod.SILENT &&
                    isFutureUnfiredAlarm(date, "PRE_PRAYER", prayer.type, preEpochMillis)
                ) {
                    val preIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                        action = ACTION_PRE_PRAYER_ALARM
                        addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                        putExtra(EXTRA_PRAYER_TYPE, prayer.type.name)
                        putExtra(EXTRA_PRAYER_NAME_AR, displayNameAr)
                        putExtra(EXTRA_PRAYER_NAME_EN, displayNameEn)
                        putExtra(EXTRA_IS_PRE_PRAYER, true)
                        putExtra(EXTRA_SCHEDULED_TIME, preEpochMillis)
                        putExtra(EXTRA_RESOLVED_SOUND_ID, prayerSetting.selectedReminderSound.id)
                        putExtra("EXTRA_TARGET_PRAYER_EPOCH", prayerEpochMillis)
                    }
                    val prePendingIntent = PendingIntent.getBroadcast(
                        context,
                        preRequestCode,
                        preIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    upcomingAlarms.add(PendingPrayerAlarm(preEpochMillis, preRequestCode, prePendingIntent))
                } else {
                    cancelBroadcastAlarm(context, alarmManager, ACTION_PRE_PRAYER_ALARM, preRequestCode)
                }

                // 2b. Immediate Pre-Adhan Direct Vocal Call (0s = chained direct into Adhan, or 5..45 seconds right before Adhan)
                val immediateLeadSecs = settings.getImmediatePreAdhanLeadSecondsFor(prayer.type)
                val immediatePreDateTime = prayerDateTime.minusSeconds(immediateLeadSecs.toLong())
                val immediatePreEpochMillis = immediatePreDateTime.atZone(zoneId).toInstant().toEpochMilli()
                if (settings.isImmediatePreAdhanEnabledFor(prayer.type) && immediateLeadSecs > 0 &&
                    isFutureUnfiredAlarm(date, "IMMEDIATE_PRE_ATHAN", prayer.type, immediatePreEpochMillis)
                ) {
                    val resolvedImmediateSound = settings.resolveImmediatePreAdhanSound(prayer.type, date.dayOfYear)
                    val immediateIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                        action = ACTION_IMMEDIATE_PRE_ATHAN_ALARM
                        addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                        putExtra(EXTRA_PRAYER_TYPE, prayer.type.name)
                        putExtra(EXTRA_PRAYER_NAME_AR, displayNameAr)
                        putExtra(EXTRA_PRAYER_NAME_EN, displayNameEn)
                        putExtra(EXTRA_IS_IMMEDIATE_PRE_ATHAN, true)
                        putExtra(EXTRA_SCHEDULED_TIME, immediatePreEpochMillis)
                        putExtra(EXTRA_RESOLVED_SOUND_ID, resolvedImmediateSound.id)
                        putExtra("EXTRA_TARGET_PRAYER_EPOCH", prayerEpochMillis)
                    }
                    val immediatePendingIntent = PendingIntent.getBroadcast(
                        context,
                        immediatePreRequestCode,
                        immediateIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    upcomingAlarms.add(PendingPrayerAlarm(immediatePreEpochMillis, immediatePreRequestCode, immediatePendingIntent))
                } else {
                    cancelBroadcastAlarm(context, alarmManager, ACTION_IMMEDIATE_PRE_ATHAN_ALARM, immediatePreRequestCode)
                }

                // 3. Iqama Alarm (after Azan)
                val iqamaDateTime = prayerDateTime.plusMinutes(prayerSetting.iqamaMinutesAfter.toLong())
                val iqamaEpochMillis = iqamaDateTime.atZone(zoneId).toInstant().toEpochMilli()
                if (settings.isIqamaEnabled && prayerSetting.iqamaNotificationEnabled && prayerSetting.iqamaMinutesAfter > 0 &&
                    isFutureUnfiredAlarm(date, "IQAMA", prayer.type, iqamaEpochMillis)
                ) {
                    val resolvedIqamaSound = settings.resolveIqamaSoundForPrayer(prayer.type, date.dayOfYear)
                    val iqamaIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                        action = ACTION_IQAMA_ALARM
                        addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                        putExtra(EXTRA_PRAYER_TYPE, prayer.type.name)
                        putExtra(EXTRA_PRAYER_NAME_AR, displayNameAr)
                        putExtra(EXTRA_PRAYER_NAME_EN, displayNameEn)
                        putExtra(EXTRA_IS_IQAMA, true)
                        putExtra(EXTRA_SCHEDULED_TIME, iqamaEpochMillis)
                        putExtra(EXTRA_RESOLVED_SOUND_ID, resolvedIqamaSound.id)
                        putExtra("EXTRA_TARGET_PRAYER_EPOCH", prayerEpochMillis)
                    }
                    val iqamaPendingIntent = PendingIntent.getBroadcast(
                        context,
                        iqamaRequestCode,
                        iqamaIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    upcomingAlarms.add(PendingPrayerAlarm(iqamaEpochMillis, iqamaRequestCode, iqamaPendingIntent))
                } else {
                    cancelBroadcastAlarm(context, alarmManager, ACTION_IQAMA_ALARM, iqamaRequestCode)
                }

                // 4. Pre-dawn (Fajr) / Pre-Maghrib Tawashih Alarm
                val shouldScheduleTawashih = settings.isTawashihEnabled && (
                    prayer.type == PrayerType.FAJR ||
                    (prayer.type == PrayerType.MAGHRIB && settings.isMaghribTawashihEnabled)
                )
                val tawashihMins = if (prayer.type == PrayerType.MAGHRIB) {
                    settings.tawashihMinutesBeforeMaghrib
                } else {
                    settings.tawashihMinutesBeforeFajr
                }
                val tawashihDateTime = prayerDateTime.minusMinutes(tawashihMins.toLong())
                val tawashihEpochMillis = tawashihDateTime.atZone(zoneId).toInstant().toEpochMilli()
                if (shouldScheduleTawashih && tawashihMins > 0 &&
                    isFutureUnfiredAlarm(date, "TAWASHIH", prayer.type, tawashihEpochMillis)
                ) {
                    val resolvedTawashihSound = settings.resolveTawashihSound(date.dayOfYear, prayer.type)
                    val tawashihIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                        action = ACTION_TAWASHIH_ALARM
                        addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                        putExtra(EXTRA_PRAYER_TYPE, prayer.type.name)
                        putExtra(EXTRA_PRAYER_NAME_AR, displayNameAr)
                        putExtra(EXTRA_PRAYER_NAME_EN, displayNameEn)
                        putExtra(EXTRA_IS_TAWASHIH, true)
                        putExtra(EXTRA_SCHEDULED_TIME, tawashihEpochMillis)
                        putExtra(EXTRA_RESOLVED_SOUND_ID, resolvedTawashihSound.id)
                        putExtra("EXTRA_TARGET_PRAYER_EPOCH", prayerEpochMillis)
                    }
                    val tawashihPendingIntent = PendingIntent.getBroadcast(
                        context,
                        tawashihRequestCode,
                        tawashihIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    upcomingAlarms.add(PendingPrayerAlarm(tawashihEpochMillis, tawashihRequestCode, tawashihPendingIntent))
                } else {
                    cancelBroadcastAlarm(context, alarmManager, ACTION_TAWASHIH_ALARM, tawashihRequestCode)
                }
            }

            // 5. Evening Eve-of-Fasting, Qada Weekly Plan, Odd-Night & Zakat al-Fitr Reminder
            val eveRequestCode = SACRED_EVE_REQUEST_CODE_BASE + dayOffset
            val seasonalPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "omar_sacred_seasons_prefs")
            val remainingQadaDays = seasonalPrefs.getInt("qada_remaining_days", 0)
            val eveAlert = com.example.data.SacredSeasonsExtendedData.resolveUpcomingFastingEveAlert(
                tomorrowDate = date.plusDays(1),
                settings = settings,
                remainingQadaDays = remainingQadaDays
            )
            val eveTime = java.time.LocalTime.of(
                settings.fastingEveReminderHour.coerceIn(17, 23),
                settings.fastingEveReminderMinute.coerceIn(0, 59)
            )
            val eveEpochMillis = LocalDateTime.of(date, eveTime).atZone(zoneId).toInstant().toEpochMilli()
            val eveDedupKey = "fired_v3_${date}_SACRED_EVE_${eveEpochMillis / 60_000L}"
            if (eveAlert != null && eveEpochMillis > nowMs + 3_000L && !dedupPrefs.getBoolean(eveDedupKey, false)) {
                val eveIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                    action = ACTION_SACRED_EVE_REMINDER
                    addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                    putExtra(EXTRA_EVE_TITLE, eveAlert.titleAr)
                    putExtra(EXTRA_EVE_BODY, eveAlert.bodyAr)
                    putExtra(EXTRA_EVE_TAG, eveAlert.categoryTag)
                    putExtra(EXTRA_SCHEDULED_TIME, eveEpochMillis)
                }
                val evePendingIntent = PendingIntent.getBroadcast(
                    context,
                    eveRequestCode,
                    eveIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                upcomingAlarms.add(PendingPrayerAlarm(eveEpochMillis, eveRequestCode, evePendingIntent))
            } else {
                cancelBroadcastAlarm(context, alarmManager, ACTION_SACRED_EVE_REMINDER, eveRequestCode)
            }

            // 6. 5-Minute Pre-Imsak Water & Intention Reminder (during Ramadan & scheduled fasting days)
            val preImsakRequestCode = PRE_IMSAK_REQUEST_CODE_BASE + dayOffset
            val shouldPreImsak = com.example.data.SacredSeasonsExtendedData.shouldTriggerPreImsakReminder(
                date = date,
                settings = settings,
                remainingQadaDays = remainingQadaDays
            )
            val preImsakTime = schedule.imsakTime.minusMinutes(5)
            val preImsakEpochMillis = LocalDateTime.of(date, preImsakTime).atZone(zoneId).toInstant().toEpochMilli()
            val preImsakDedupKey = "fired_v3_${date}_PRE_IMSAK_${preImsakEpochMillis / 60_000L}"
            if (shouldPreImsak && preImsakEpochMillis > nowMs + 3_000L && !dedupPrefs.getBoolean(preImsakDedupKey, false)) {
                val preImsakIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                    action = ACTION_PRE_IMSAK_REMINDER
                    addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                    putExtra(EXTRA_SCHEDULED_TIME, preImsakEpochMillis)
                }
                val preImsakPendingIntent = PendingIntent.getBroadcast(
                    context,
                    preImsakRequestCode,
                    preImsakIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                upcomingAlarms.add(PendingPrayerAlarm(preImsakEpochMillis, preImsakRequestCode, preImsakPendingIntent))
            } else {
                cancelBroadcastAlarm(context, alarmManager, ACTION_PRE_IMSAK_REMINDER, preImsakRequestCode)
            }
        }

        // Ensure companion background schedulers are registered and merged into the unified Hardware RTC queue
        try {
            if (settings.isHourlyDhikrEnabled) {
                HourlyDhikrScheduler.scheduleNextHourlyDhikr(context, refreshMasterRtc = false)
                upcomingAlarms.addAll(HourlyDhikrScheduler.collectPendingAlarms(context))
            } else {
                HourlyDhikrScheduler.cancelHourlyDhikr(context)
            }
            if (settings.isSalawatReminderEnabled) {
                SalawatReminderScheduler.scheduleNextSalawatReminder(context, forceReset = false, refreshMasterRtc = false)
                upcomingAlarms.addAll(SalawatReminderScheduler.collectPendingAlarms(context))
            } else {
                SalawatReminderScheduler.cancelSalawatReminder(context)
            }
            AthkarAlarmScheduler.scheduleAthkarAlarms(context, refreshMasterRtc = false)
            upcomingAlarms.addAll(AthkarAlarmScheduler.collectPendingAlarms(context))

            SmartAthkarScheduler.scheduleAll(context, refreshMasterRtc = false)
            upcomingAlarms.addAll(SmartAthkarScheduler.collectPendingAlarms(context))

            if (com.example.util.DirectBootStorage.isUserUnlocked(context)) {
                QuranReminderScheduler.scheduleQuranReminder(context)
            }

            // Adaptive Silent Hardware RTC Watchdog Heartbeat:
            // - If any prayer/alarm is within the next 45 minutes: wakes every 10 minutes for maximum readiness.
            // - If the next alarm is more than 45 minutes away: wakes every 30 minutes to save battery while preventing OEM freeze.
            val nearestEventEpoch = upcomingAlarms
                .filter { it.epochMillis > nowMs + 2_000L }
                .minOfOrNull { it.epochMillis }
            val timeUntilNextEventMs = if (nearestEventEpoch != null) (nearestEventEpoch - nowMs) else Long.MAX_VALUE
            val adaptiveWatchdogIntervalMs = if (timeUntilNextEventMs <= 35 * 60_000L) {
                5 * 60_000L
            } else {
                15 * 60_000L
            }
            val watchdogEpochMs = nowMs + adaptiveWatchdogIntervalMs
            val watchdogIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                action = ACTION_DEEP_SLEEP_WATCHDOG
                addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                putExtra(EXTRA_SCHEDULED_TIME, watchdogEpochMs)
            }
            val watchdogPendingIntent = PendingIntent.getBroadcast(
                context,
                WATCHDOG_REQUEST_CODE,
                watchdogIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            upcomingAlarms.add(PendingPrayerAlarm(watchdogEpochMs, WATCHDOG_REQUEST_CODE, watchdogPendingIntent))
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Program ALL upcoming events (up to 24 events covering the next 24h) directly into the Hardware RTC
        // via AlarmManager.setAlarmClock().
        // CRITICAL FOR INFINIX XOS / MEDIATEK / DEEP SLEEP:
        // Register in DESCENDING order (furthest to nearest) so that the VERY LAST setAlarmClock() call
        // received by Android / XOS PowerManager is ALWAYS the #1 nearest upcoming alarm across the entire app!
        val sortedAlarms = upcomingAlarms
            .filter { it.epochMillis > nowMs + 2_000L }
            .sortedBy { it.epochMillis }
        val nearest24Alarms = sortedAlarms.take(24)
        val remainingAlarms = sortedAlarms.drop(24)

        for (alarm in remainingAlarms) {
            setHardwareAlarmClock(
                context = context,
                alarmManager = alarmManager,
                epochMillis = alarm.epochMillis,
                pendingIntent = alarm.pendingIntent,
                requestCode = alarm.requestCode,
                useAlarmClock = false
            )
        }

        for (alarm in nearest24Alarms.sortedByDescending { it.epochMillis }) {
            setHardwareAlarmClock(
                context = context,
                alarmManager = alarmManager,
                epochMillis = alarm.epochMillis,
                pendingIntent = alarm.pendingIntent,
                requestCode = alarm.requestCode,
                useAlarmClock = true
            )
        }
        try {
            com.example.util.DailyDuaReminderManager.scheduleDailyNotification(context)
        } catch (_: Throwable) {}
    }

    /**
     * Schedules a real Hardware RTC setAlarmClock test alarm after [delaySeconds] (default 60s)
     * so the user can lock the phone screen and verify practically that the device wakes up from sleep
     * and launches the full-screen Athan over the lockscreen.
     */
    fun scheduleDeepSleepTestAlarm(context: Context, delaySeconds: Int = 60) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val settings = SettingsDataStore(context).loadSettings()
        val triggerEpochMs = System.currentTimeMillis() + (delaySeconds.coerceIn(10, 300) * 1000L)
        val testRequestCode = 777777
        val resolvedSound = settings.resolveAthanSoundForPrayer(PrayerType.DHUHR)

        val testIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = ACTION_PRAYER_ALARM
            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            putExtra(EXTRA_PRAYER_TYPE, PrayerType.DHUHR.name)
            putExtra(EXTRA_PRAYER_NAME_AR, "اختبار السكون العميق")
            putExtra(EXTRA_PRAYER_NAME_EN, "Deep-Sleep Test")
            putExtra(EXTRA_IS_PRE_PRAYER, false)
            putExtra(EXTRA_SCHEDULED_TIME, triggerEpochMs)
            putExtra(EXTRA_RESOLVED_SOUND_ID, resolvedSound.id)
            putExtra("EXTRA_IS_TEST", true)
        }
        val testPendingIntent = PendingIntent.getBroadcast(
            context,
            testRequestCode,
            testIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setHardwareAlarmClock(
            context = context,
            alarmManager = alarmManager,
            epochMillis = triggerEpochMs,
            pendingIntent = testPendingIntent,
            requestCode = testRequestCode,
            useAlarmClock = true
        )
    }

    /**
     * Schedules a real Hardware RTC setAlarmClock snooze alarm for Qiyam Al-Layl / Suhoor
     * after [snoozeMinutes] (default 10 minutes).
     */
    fun scheduleQiyamSnoozeAlarm(context: Context, snoozeMinutes: Int = 10) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val settings = SettingsDataStore(context).loadSettings()
        val triggerEpochMs = System.currentTimeMillis() + (snoozeMinutes.coerceIn(1, 60) * 60_000L)
        val snoozeRequestCode = 777778

        val snoozeIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = ACTION_QIYAM_ALARM
            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            putExtra(EXTRA_PRAYER_TYPE, PrayerType.FAJR.name)
            putExtra(EXTRA_PRAYER_NAME_AR, PrayerType.FAJR.nameAr)
            putExtra(EXTRA_PRAYER_NAME_EN, PrayerType.FAJR.nameEn)
            putExtra(EXTRA_IS_QIYAM, true)
            putExtra(EXTRA_SCHEDULED_TIME, triggerEpochMs)
            putExtra(EXTRA_RESOLVED_SOUND_ID, settings.qiyamAlarmSound.id)
            putExtra("EXTRA_IS_TEST", true)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            snoozeRequestCode,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setHardwareAlarmClock(
            context = context,
            alarmManager = alarmManager,
            epochMillis = triggerEpochMs,
            pendingIntent = snoozePendingIntent,
            requestCode = snoozeRequestCode,
            useAlarmClock = true
        )
    }

    /**
     * Schedules a real Hardware RTC setAlarmClock snooze alarm for Approaching Prayer alert
     * after [snoozeMinutes] (default 5 minutes).
     */
    fun scheduleApproachingSnoozeAlarm(
        context: Context,
        prayerType: PrayerType,
        snoozeMinutes: Int = 5
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val settings = SettingsDataStore(context).loadSettings()
        val zoneId = NotificationOrchestrator.resolveZoneId(settings)
        val today = LocalDate.now(zoneId)
        val isFriday = today.dayOfWeek == java.time.DayOfWeek.FRIDAY
        val prayerSetting = settings.getSettingForPrayer(prayerType)
        val triggerEpochMs = System.currentTimeMillis() + (snoozeMinutes.coerceIn(1, 30) * 60_000L)
        val snoozeRequestCode = 777790 + prayerType.ordinal

        val todaySchedule = try {
            PrayerTimeCalculator.calculatePrayerTimes(
                date = today,
                latitude = settings.customLatitude,
                longitude = settings.customLongitude,
                timeZoneId = settings.customTimeZoneId,
                settings = settings
            )
        } catch (_: Throwable) {
            null
        }
        val matchedPrayer = todaySchedule?.prayers?.find { it.type == prayerType }
        val targetPrayerEpoch = if (matchedPrayer != null) {
            LocalDateTime.of(today, matchedPrayer.time.withSecond(0).withNano(0))
                .atZone(zoneId).toInstant().toEpochMilli()
        } else 0L

        val snoozeIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = ACTION_PRE_PRAYER_ALARM
            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            putExtra(EXTRA_PRAYER_TYPE, prayerType.name)
            putExtra(EXTRA_PRAYER_NAME_AR, prayerType.getDisplayNameAr(isFriday))
            putExtra(EXTRA_PRAYER_NAME_EN, prayerType.getDisplayNameEn(isFriday))
            putExtra(EXTRA_IS_PRE_PRAYER, true)
            putExtra(EXTRA_SCHEDULED_TIME, triggerEpochMs)
            putExtra(EXTRA_RESOLVED_SOUND_ID, prayerSetting.selectedReminderSound.id)
            putExtra("EXTRA_TARGET_PRAYER_EPOCH", targetPrayerEpoch)
            putExtra("EXTRA_IS_APPROACHING_SNOOZE", true)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            snoozeRequestCode,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setHardwareAlarmClock(
            context = context,
            alarmManager = alarmManager,
            epochMillis = triggerEpochMs,
            pendingIntent = snoozePendingIntent,
            requestCode = snoozeRequestCode,
            useAlarmClock = true
        )
    }

    private fun cancelBroadcastAlarm(
        context: Context,
        alarmManager: AlarmManager,
        actionName: String,
        requestCode: Int
    ) {
        try {
            val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                action = actionName
            }
            val pi = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) {
                alarmManager.cancel(pi)
                pi.cancel()
            }
        } catch (_: Throwable) {}
    }

    fun setHardwareAlarmClock(
        context: Context,
        alarmManager: AlarmManager,
        epochMillis: Long,
        pendingIntent: PendingIntent,
        requestCode: Int = 0,
        useAlarmClock: Boolean = true
    ) {
        try {
            if (useAlarmClock && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                try {
                    val showAppIntent = Intent(context, com.example.MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    }
                    val showPendingIntent = PendingIntent.getActivity(
                        context,
                        requestCode,
                        showAppIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    val alarmClockInfo = AlarmManager.AlarmClockInfo(epochMillis, showPendingIntent)
                    alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
                    return
                } catch (_: SecurityException) {
                    // Fallback below if setAlarmClock throws SecurityException
                }
            }

            if (canScheduleExactAlarms(context)) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, epochMillis, pendingIntent)
                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, epochMillis, pendingIntent)
                }
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, epochMillis, pendingIntent)
                } else {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, epochMillis, pendingIntent)
                }
            }
        } catch (e: Throwable) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, epochMillis, pendingIntent)
                } else {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, epochMillis, pendingIntent)
                }
            } catch (_: Throwable) {}
        }
    }
}
