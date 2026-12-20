package com.example.util

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.UserManager
import java.io.File

/**
 * Direct Boot (Before First Unlock / BFU) Storage & Sync Engine.
 *
 * Ensures that after an unexpected overnight reboot (when the user has NOT yet unlocked the phone
 * with PIN/pattern/fingerprint), all Direct Boot aware receivers, foreground services, schedulers,
 * audio engines, and LockScreenActivity read/write Device Protected Storage safely without
 * throwing Credential Encrypted Storage IllegalStateExceptions, and keeps all 60+ app settings
 * mirrored from Credential Encrypted Storage into Device Protected Storage.
 */
object DirectBootStorage {

    val ALL_USER_PREF_FILES = listOf(
        "omar_app_settings",
        "omar_alarm_dedup_prefs",
        "worship_tracker_prefs",
        "omar_notif_burst_guard_prefs",
        "auto_silent_prefs",
        "fasting_tracker_prefs",
        "omar_alert_health_prefs",
        "omar_deep_sleep_checklist_prefs",
        "omar_crash_diagnostics_prefs",
        "khatmah_prefs",
        "omar_khatmah",
        "quran_bookmarks",
        "mushaf_prefs",
        "quran_prefs",
        "omar_bookmarks",
        "quran_mushaf_prefs",
        "friday_sunnah_prefs",
        "fasting_mode_prefs",
        "traveler_qadaa_prefs",
        "quran_memorizer_prefs",
        "omar_tasbih_prefs",
        "tasbih_prefs",
        "quran_audio_prefs",
        "quran_audio_positions",
        "omar_sacred_seasons_prefs",
        "hajj_umrah_prefs",
        "hisn_muslim_prefs",
        "islamic_quiz_prefs",
        "tajweed_progress_prefs",
        "kids_corner_prefs",
        "omar_overlay_tasbih_prefs",
        "omar_overlay_pos",
        "omar_salawat_prefs",
        "app_prefs"
    )

    @Volatile
    private var syncedThisProcess: Boolean = false

    fun isUserUnlocked(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return true
        return try {
            val userManager = context.getSystemService(Context.USER_SERVICE) as? UserManager
            userManager?.isUserUnlocked ?: true
        } catch (_: Throwable) {
            true
        }
    }

    fun safeStorageContext(context: Context): Context {
        val appCtx = context.applicationContext ?: context
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && !isUserUnlocked(appCtx)) {
            return try {
                appCtx.createDeviceProtectedStorageContext()
            } catch (_: Throwable) {
                appCtx
            }
        }
        return appCtx
    }

    fun getSharedPreferences(context: Context, name: String): SharedPreferences {
        val appCtx = context.applicationContext ?: context
        return try {
            safeStorageContext(appCtx).getSharedPreferences(name, Context.MODE_PRIVATE)
        } catch (_: Throwable) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                try {
                    appCtx.createDeviceProtectedStorageContext().getSharedPreferences(name, Context.MODE_PRIVATE)
                } catch (_: Throwable) {
                    appCtx.getSharedPreferences(name, Context.MODE_PRIVATE)
                }
            } else {
                appCtx.getSharedPreferences(name, Context.MODE_PRIVATE)
            }
        }
    }

    /**
     * Reads all key/value entries for a preferences file by merging Device Protected Storage (DPS)
     * and Credential Encrypted Storage (CE). When unlocked, CE takes precedence on conflicting keys
     * while any DPS-only keys (e.g. written during Direct Boot or alert health diagnostics) are preserved.
     */
    fun readMergedPrefsMap(context: Context, name: String): Map<String, Any?> {
        val appCtx = context.applicationContext ?: context
        val merged = linkedMapOf<String, Any?>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                val dpsMap = appCtx.createDeviceProtectedStorageContext()
                    .getSharedPreferences(name, Context.MODE_PRIVATE)
                    .all
                merged.putAll(dpsMap)
            } catch (_: Throwable) {}
        }
        if (isUserUnlocked(appCtx)) {
            try {
                val ceMap = appCtx.getSharedPreferences(name, Context.MODE_PRIVATE).all
                merged.putAll(ceMap)
            } catch (_: Throwable) {}
        }
        return merged
    }

    fun getCacheDir(context: Context): File {
        val appCtx = context.applicationContext ?: context
        return try {
            safeStorageContext(appCtx).cacheDir
        } catch (_: Throwable) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                appCtx.createDeviceProtectedStorageContext().cacheDir
            } else {
                appCtx.cacheDir
            }
        }
    }

    fun getFilesDir(context: Context): File {
        val appCtx = context.applicationContext ?: context
        return try {
            safeStorageContext(appCtx).filesDir
        } catch (_: Throwable) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                appCtx.createDeviceProtectedStorageContext().filesDir
            } else {
                appCtx.filesDir
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun mirrorSharedPreferences(
        source: SharedPreferences,
        dest: SharedPreferences,
        allowClearWhenSourceEmpty: Boolean = false
    ): Boolean {
        return try {
            val sourceMap = source.all
            val destMap = dest.all
            if (sourceMap.isEmpty()) {
                if (!allowClearWhenSourceEmpty || destMap.isEmpty()) return false
                dest.edit().clear().apply()
                return true
            }
            if (sourceMap == destMap) return false

            val editor = dest.edit()
            // Remove keys that no longer exist in source
            for (existingKey in destMap.keys) {
                if (!sourceMap.containsKey(existingKey)) {
                    editor.remove(existingKey)
                }
            }
            for ((key, value) in sourceMap) {
                when (value) {
                    is Boolean -> editor.putBoolean(key, value)
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putLong(key, value)
                    is Float -> editor.putFloat(key, value)
                    is String -> editor.putString(key, value)
                    is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
                }
            }
            editor.apply()
            true
        } catch (_: Throwable) {
            false
        }
    }

    /**
     * Merges entries created while locked (Direct Boot) into CE storage once the user unlocks,
     * then mirrors all critical CE preferences into Device Protected Storage.
     */
    @Synchronized
    fun syncOnAppStartOrBoot(context: Context, force: Boolean = false) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return
        val appCtx = context.applicationContext ?: context
        if (!isUserUnlocked(appCtx)) return
        if (!force && syncedThisProcess) return

        try {
            val dpsCtx = appCtx.createDeviceProtectedStorageContext()

            // 1. Preserve any entries written during Direct Boot before user unlock
            if (!force) {
                for (directBootPref in listOf(
                    "omar_alarm_dedup_prefs",
                    "worship_tracker_prefs",
                    "omar_notif_burst_guard_prefs",
                    "omar_alert_health_prefs",
                    "omar_deep_sleep_checklist_prefs",
                    "omar_overlay_tasbih_prefs"
                )) {
                    mergeMissingKeys(
                        from = dpsCtx.getSharedPreferences(directBootPref, Context.MODE_PRIVATE),
                        to = appCtx.getSharedPreferences(directBootPref, Context.MODE_PRIVATE)
                    )
                }
            }

            // 2. Mirror all CE prefs -> DPS so reboot/Direct Boot always has 100% up-to-date preferences
            for (prefName in ALL_USER_PREF_FILES) {
                val cePrefs = appCtx.getSharedPreferences(prefName, Context.MODE_PRIVATE)
                val dpsPrefs = dpsCtx.getSharedPreferences(prefName, Context.MODE_PRIVATE)
                mirrorSharedPreferences(cePrefs, dpsPrefs, allowClearWhenSourceEmpty = force)
            }
            syncedThisProcess = true
        } catch (_: Throwable) {}
    }

    @Suppress("UNCHECKED_CAST")
    private fun mergeMissingKeys(from: SharedPreferences, to: SharedPreferences) {
        try {
            val fromMap = from.all
            if (fromMap.isEmpty()) return
            val toMap = to.all
            var changed = false
            val editor = to.edit()
            for ((key, value) in fromMap) {
                if (!toMap.containsKey(key)) {
                    when (value) {
                        is Boolean -> { editor.putBoolean(key, value); changed = true }
                        is Int -> { editor.putInt(key, value); changed = true }
                        is Long -> { editor.putLong(key, value); changed = true }
                        is Float -> { editor.putFloat(key, value); changed = true }
                        is String -> { editor.putString(key, value); changed = true }
                        is Set<*> -> { editor.putStringSet(key, value.filterIsInstance<String>().toSet()); changed = true }
                    }
                }
            }
            if (changed) {
                editor.apply()
            }
        } catch (_: Throwable) {}
    }

    fun mirrorSettingsToDeviceProtected(context: Context, ceSettingsPrefs: SharedPreferences) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return
        val appCtx = context.applicationContext ?: context
        if (!isUserUnlocked(appCtx)) return
        try {
            val dpsPrefs = appCtx.createDeviceProtectedStorageContext()
                .getSharedPreferences("omar_app_settings", Context.MODE_PRIVATE)
            mirrorSharedPreferences(ceSettingsPrefs, dpsPrefs, allowClearWhenSourceEmpty = true)
        } catch (_: Throwable) {}
    }
}
