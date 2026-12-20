package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.util.DirectBootStorage
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class UnifiedQadaState(
    val remainingDays: Int,
    val completedDays: Int
) {
    val totalOwed: Int get() = (remainingDays + completedDays).coerceAtLeast(0)
}

/**
 * Unified bidirectional synchronization repository between:
 * - "fasting_tracker_prefs" (Fasting & Qadaa Tracker screen + Foreground Service)
 * - "omar_sacred_seasons_prefs" (Sacred Seasons / Ramadan Oasis screen + Eve-of-Fasting scheduler)
 *
 * Ensures that any Qadaa day added/completed or any Ramadan fast logged in either screen
 * immediately reflects in the other and mirrors safely to Direct Boot storage.
 */
object FastingSyncRepository {

    const val FASTING_PREFS_NAME = "fasting_tracker_prefs"
    const val SEASONAL_PREFS_NAME = "omar_sacred_seasons_prefs"

    private const val KEY_SYNC_TS = "qada_unified_sync_ts"

    fun loadUnifiedQada(
        fastingPrefs: SharedPreferences,
        seasonalPrefs: SharedPreferences
    ): UnifiedQadaState {
        val fTs = fastingPrefs.getLong(KEY_SYNC_TS, 0L)
        val sTs = seasonalPrefs.getLong(KEY_SYNC_TS, 0L)

        val fOwed = fastingPrefs.getInt("qadaa_ramadan_owed", 0).coerceAtLeast(0)
        val fDone = fastingPrefs.getInt("qadaa_ramadan_done", 0).coerceIn(0, fOwed)
        val fRem = (fOwed - fDone).coerceAtLeast(0)

        val sRem = seasonalPrefs.getInt("qada_remaining_days", 0).coerceAtLeast(0)
        val sDone = seasonalPrefs.getInt("qada_completed_days", 0).coerceAtLeast(0)

        return when {
            fTs > sTs -> UnifiedQadaState(remainingDays = fRem, completedDays = fDone)
            sTs > fTs -> UnifiedQadaState(remainingDays = sRem, completedDays = sDone)
            // No sync timestamp yet (migrating legacy installs): prefer whichever store has active data
            (sRem > 0 || sDone > 0) && (fOwed == 0 && fDone == 0) ->
                UnifiedQadaState(remainingDays = sRem, completedDays = sDone)
            (fOwed > 0 || fDone > 0) && (sRem == 0 && sDone == 0) ->
                UnifiedQadaState(remainingDays = fRem, completedDays = fDone)
            else -> UnifiedQadaState(
                remainingDays = maxOf(fRem, sRem),
                completedDays = maxOf(fDone, sDone)
            )
        }
    }

    fun saveUnifiedQada(
        fastingPrefs: SharedPreferences,
        seasonalPrefs: SharedPreferences,
        remainingDays: Int,
        completedDays: Int,
        nowMs: Long = System.currentTimeMillis()
    ): UnifiedQadaState {
        val safeRem = remainingDays.coerceIn(0, 365)
        val safeDone = completedDays.coerceIn(0, 365)
        val totalOwed = (safeRem + safeDone).coerceIn(0, 365)

        fastingPrefs.edit()
            .putInt("qadaa_ramadan_owed", totalOwed)
            .putInt("qadaa_ramadan_done", safeDone)
            .putLong(KEY_SYNC_TS, nowMs)
            .apply()

        seasonalPrefs.edit()
            .putInt("qada_remaining_days", safeRem)
            .putInt("qada_completed_days", safeDone)
            .putLong(KEY_SYNC_TS, nowMs)
            .apply()

        return UnifiedQadaState(remainingDays = safeRem, completedDays = safeDone)
    }

    fun loadUnifiedQada(context: Context): UnifiedQadaState {
        val fastingPrefs = DirectBootStorage.getSharedPreferences(context, FASTING_PREFS_NAME)
        val seasonalPrefs = DirectBootStorage.getSharedPreferences(context, SEASONAL_PREFS_NAME)
        return loadUnifiedQada(fastingPrefs, seasonalPrefs)
    }

    fun saveUnifiedQada(context: Context, remainingDays: Int, completedDays: Int): UnifiedQadaState {
        val fastingPrefs = context.getSharedPreferences(FASTING_PREFS_NAME, Context.MODE_PRIVATE)
        val seasonalPrefs = context.getSharedPreferences(SEASONAL_PREFS_NAME, Context.MODE_PRIVATE)
        val state = saveUnifiedQada(fastingPrefs, seasonalPrefs, remainingDays, completedDays)
        DirectBootStorage.syncOnAppStartOrBoot(context, force = true)
        return state
    }

    /**
     * Synchronizes a Ramadan day fasted toggle between [fasted_dates] (ISO dates) and
     * [fasted_ramadan_days_<hijriYear>] (CSV day numbers 1..30).
     */
    fun syncRamadanDayFast(
        fastingPrefs: SharedPreferences,
        seasonalPrefs: SharedPreferences,
        hijriYear: Int,
        ramadanDay: Int,
        gregorianDate: LocalDate,
        isFasted: Boolean
    ) {
        val dateKey = gregorianDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val dates = fastingPrefs.getStringSet("fasted_dates", emptySet())
            ?.filterNotNull()
            ?.toMutableSet()
            ?: mutableSetOf()
        if (isFasted) dates.add(dateKey) else dates.remove(dateKey)
        fastingPrefs.edit().putStringSet("fasted_dates", dates).apply()

        val ramadanKey = "fasted_ramadan_days_$hijriYear"
        val days = (seasonalPrefs.getString(ramadanKey, "") ?: "")
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .toMutableSet()
        if (ramadanDay in 1..30) {
            if (isFasted) days.add(ramadanDay) else days.remove(ramadanDay)
            seasonalPrefs.edit().putString(ramadanKey, days.sorted().joinToString(",")).apply()
        }
    }

    fun syncRamadanDayFast(
        context: Context,
        hijriYear: Int,
        ramadanDay: Int,
        gregorianDate: LocalDate,
        isFasted: Boolean
    ) {
        val fastingPrefs = context.getSharedPreferences(FASTING_PREFS_NAME, Context.MODE_PRIVATE)
        val seasonalPrefs = context.getSharedPreferences(SEASONAL_PREFS_NAME, Context.MODE_PRIVATE)
        syncRamadanDayFast(fastingPrefs, seasonalPrefs, hijriYear, ramadanDay, gregorianDate, isFasted)
        DirectBootStorage.syncOnAppStartOrBoot(context, force = true)
    }
}
