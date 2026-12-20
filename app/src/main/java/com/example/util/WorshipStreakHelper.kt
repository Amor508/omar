package com.example.util

import android.content.Context
import android.content.SharedPreferences
import com.example.model.DailyWorshipRecord
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class WorshipChallengeStats(
    val currentStreak: Int,
    val bestStreak: Int,
    val totalActiveDays: Int,
    val totalPointsAllTime: Int,
    val perfectPrayersDaysCount: Int,
    val totalMosquePrayersCount: Int,
    val qiyamDaysCount: Int,
    val quranDaysCount: Int,
    val fastingDaysCount: Int
)

object WorshipStreakHelper {
    private const val PREF_NAME = "worship_tracker_prefs"

    fun loadRecordForDate(prefs: SharedPreferences, dateKey: String): DailyWorshipRecord {
        return DailyWorshipRecord(
            dateKey = dateKey,
            fajrDone = prefs.getBoolean("${dateKey}_fajr", false),
            fajrInMosque = prefs.getBoolean("${dateKey}_fajr_mosque", false),
            dhuhrDone = prefs.getBoolean("${dateKey}_dhuhr", false),
            dhuhrInMosque = prefs.getBoolean("${dateKey}_dhuhr_mosque", false),
            asrDone = prefs.getBoolean("${dateKey}_asr", false),
            asrInMosque = prefs.getBoolean("${dateKey}_asr_mosque", false),
            maghribDone = prefs.getBoolean("${dateKey}_maghrib", false),
            maghribInMosque = prefs.getBoolean("${dateKey}_maghrib_mosque", false),
            ishaDone = prefs.getBoolean("${dateKey}_isha", false),
            ishaInMosque = prefs.getBoolean("${dateKey}_isha_mosque", false),
            sunanDone = prefs.getBoolean("${dateKey}_sunan", false),
            duhaDone = prefs.getBoolean("${dateKey}_duha", false),
            qiyamDone = prefs.getBoolean("${dateKey}_qiyam", false),
            morningAzkarDone = prefs.getBoolean("${dateKey}_azkar_m", false),
            eveningAzkarDone = prefs.getBoolean("${dateKey}_azkar_e", false),
            quranWirdDone = prefs.getBoolean("${dateKey}_quran", false),
            fastingDone = prefs.getBoolean("${dateKey}_fasting", false)
        )
    }

    fun resolveTodayDate(context: Context): LocalDate {
        val zoneId = try {
            val settings = com.example.data.SettingsDataStore(context.applicationContext).loadSettings()
            if (settings.customTimeZoneId.isNotBlank()) {
                java.time.ZoneId.of(settings.customTimeZoneId)
            } else {
                java.time.ZoneId.systemDefault()
            }
        } catch (_: Throwable) {
            java.time.ZoneId.systemDefault()
        }
        return LocalDate.now(zoneId)
    }

    fun calculateStreak(context: Context): Int {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        var streak = 0
        var checkDate = resolveTodayDate(context)

        var hasActivity = checkAnyWorshipDone(prefs, checkDate)
        if (!hasActivity) {
            checkDate = checkDate.minusDays(1)
            hasActivity = checkAnyWorshipDone(prefs, checkDate)
        }

        while (hasActivity && streak < 365) {
            streak++
            checkDate = checkDate.minusDays(1)
            hasActivity = checkAnyWorshipDone(prefs, checkDate)
        }
        return streak
    }

    fun calculateChallengeStats(context: Context): WorshipChallengeStats {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val today = resolveTodayDate(context)

        var currentStreak = 0
        var bestStreak = prefs.getInt("best_worship_streak", 0)
        var runningStreak = 0
        var totalActiveDays = 0
        var totalPoints = 0
        var perfectPrayersDays = 0
        var totalMosquePrayers = 0
        var qiyamDays = 0
        var quranDays = 0
        var fastingDays = 0

        // Scan the last 60 days to compute rich stats
        for (i in 60 downTo 0) {
            val d = today.minusDays(i.toLong())
            val key = d.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val rec = loadRecordForDate(prefs, key)
            val pts = rec.calculatePoints()

            if (pts > 0) {
                totalActiveDays++
                totalPoints += pts
                runningStreak++
                if (runningStreak > bestStreak) {
                    bestStreak = runningStreak
                }
            } else if (i > 0) {
                runningStreak = 0
            }

            if (rec.completedPrayersCount() == 5) {
                perfectPrayersDays++
            }
            totalMosquePrayers += rec.completedMosqueCount()
            if (rec.qiyamDone) qiyamDays++
            if (rec.quranWirdDone) quranDays++
            if (rec.fastingDone) fastingDays++
        }

        currentStreak = calculateStreak(context)
        if (currentStreak > bestStreak) {
            bestStreak = currentStreak
        }
        prefs.edit().putInt("best_worship_streak", bestStreak).apply()

        return WorshipChallengeStats(
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            totalActiveDays = totalActiveDays,
            totalPointsAllTime = totalPoints,
            perfectPrayersDaysCount = perfectPrayersDays,
            totalMosquePrayersCount = totalMosquePrayers,
            qiyamDaysCount = qiyamDays,
            quranDaysCount = quranDays,
            fastingDaysCount = fastingDays
        )
    }

    private fun checkAnyWorshipDone(prefs: SharedPreferences, date: LocalDate): Boolean {
        val key = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
        return prefs.getBoolean("${key}_fajr", false) ||
               prefs.getBoolean("${key}_dhuhr", false) ||
               prefs.getBoolean("${key}_asr", false) ||
               prefs.getBoolean("${key}_maghrib", false) ||
               prefs.getBoolean("${key}_isha", false) ||
               prefs.getBoolean("${key}_sunan", false) ||
               prefs.getBoolean("${key}_duha", false) ||
               prefs.getBoolean("${key}_qiyam", false) ||
               prefs.getBoolean("${key}_azkar_m", false) ||
               prefs.getBoolean("${key}_azkar_e", false) ||
               prefs.getBoolean("${key}_quran", false) ||
               prefs.getBoolean("${key}_fasting", false)
    }
}
