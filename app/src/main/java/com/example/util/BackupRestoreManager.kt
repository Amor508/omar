package com.example.util

import android.content.Context
import com.example.data.SettingsDataStore
import com.example.data.TasbihRepository
import org.json.JSONArray
import org.json.JSONObject

/**
 * Comprehensive Backup & Restore Manager (v2)
 * Exports and imports 100% of user settings, Muezzin & Tawashih customizations,
 * Quran bookmarks, Medina Mushaf reading progress, Khatmah, Worship Streaks,
 * Friday Sunnah checklist, and Tasbih counts.
 */
object BackupRestoreManager {

    val PREF_FILE_NAMES: List<String>
        get() = DirectBootStorage.ALL_USER_PREF_FILES

    fun getBackupSummary(context: Context, isArabic: Boolean): String {
        val khatmahPage = DirectBootStorage.getSharedPreferences(context, "khatmah_prefs")
            .getInt("current_page", 1)
        val memorizedCount = DirectBootStorage.getSharedPreferences(context, "quran_memorizer_prefs")
            .getStringSet("memorized_ayahs", emptySet())?.size ?: 0
        val tasbihCount = TasbihRepository.getCount(context)
        return if (isArabic) {
            "يشمل: الإعدادات • الختمة (ص $khatmahPage) • المحفوظ ($memorizedCount آية) • التسبيح ($tasbihCount) • التشخيص والقضاء وسجل العبادات"
        } else {
            "Includes: Settings • Khatmah (p.$khatmahPage) • Hifz ($memorizedCount ayahs) • Tasbih ($tasbihCount) • Diagnostics, Qadaa & Worship Log"
        }
    }

    fun exportAppDataAsJson(context: Context): String {
        val settings = SettingsDataStore(context).loadSettings()
        val tasbihCount = TasbihRepository.getCount(context)
        val khatmahPage = DirectBootStorage.getSharedPreferences(context, "khatmah_prefs")
            .getInt("current_page", 1)

        val root = JSONObject().apply {
            put("version", 5)
            put("app_name", "Muezzin Omar")
            put("timestamp", System.currentTimeMillis())
            put("tasbih_count", tasbihCount)
            put("khatmah_page", khatmahPage)

            // Summary block for quick inspection & legacy v1 fallback
            val settingsJson = JSONObject().apply {
                put("lang", settings.language.code)
                put("is_dark_theme", settings.isDarkTheme)
                put("calc_method", settings.calculationMethod.ordinal)
                put("juristic_method", settings.juristicMethod.ordinal)
                put("azan_volume", settings.azanVolume.toDouble())
                put("city_name_ar", settings.customCityNameAr)
                put("city_name_en", settings.customCityNameEn)
                put("lat", settings.customLatitude)
                put("lng", settings.customLongitude)
                put("tz_id", settings.customTimeZoneId)
                put("hourly_dhikr_enabled", settings.isHourlyDhikrEnabled)
                put("smart_athkar_enabled", settings.smartAthkarSettings.isEnabled)
                put("mute_between_azan_iqama", settings.muteNotificationsBetweenAthanAndIqama)
                put("tawashih_enabled", settings.isTawashihEnabled)
                put("tawashih_sound", settings.selectedTawashihSound.name)
                put("tawashih_repeat_mode", settings.tawashihRepeatMode.name)
                put("device_tier", settings.devicePerformanceTier.name)
                put("is_immediate_pre_adhan_enabled", settings.isImmediatePreAdhanEnabled)
                put("immediate_pre_adhan_lead_secs", settings.immediatePreAdhanLeadSeconds)
                put("auto_friday_mode_enabled", settings.autoFridayModeEnabled)
                put("auto_ramadan_mode_enabled", settings.autoRamadanModeEnabled)
            }
            put("settings", settingsJson)

            // Full SharedPreferences dump merging Direct Boot + CE (lossless backup)
            val allPrefsJson = JSONObject()
            for (prefName in PREF_FILE_NAMES) {
                val map = DirectBootStorage.readMergedPrefsMap(context, prefName)
                if (map.isNotEmpty()) {
                    val fileObj = JSONObject()
                    for ((key, value) in map) {
                        val entry = JSONObject()
                        when (value) {
                            is Boolean -> {
                                entry.put("type", "bool")
                                entry.put("val", value)
                            }
                            is Int -> {
                                entry.put("type", "int")
                                entry.put("val", value)
                            }
                            is Long -> {
                                entry.put("type", "long")
                                entry.put("val", value)
                            }
                            is Float -> {
                                entry.put("type", "float")
                                entry.put("val", value.toDouble())
                            }
                            is String -> {
                                entry.put("type", "string")
                                entry.put("val", value)
                            }
                            is Set<*> -> {
                                entry.put("type", "stringset")
                                val arr = JSONArray()
                                value.forEach { item -> if (item is String) arr.put(item) }
                                entry.put("val", arr)
                            }
                        }
                        if (entry.has("type")) {
                            fileObj.put(key, entry)
                        }
                    }
                    allPrefsJson.put(prefName, fileObj)
                }
            }
            put("full_preferences", allPrefsJson)
        }
        return root.toString(2)
    }

    fun importAppDataFromJson(context: Context, jsonString: String): Boolean {
        return try {
            val root = JSONObject(jsonString)

            // 1. Restore full SharedPreferences dump cleanly (clearing old ghost keys before writing)
            val fullPrefs = root.optJSONObject("full_preferences")
            if (fullPrefs != null) {
                val appCtx = context.applicationContext ?: context
                val prefNames = fullPrefs.keys()
                while (prefNames.hasNext()) {
                    val prefName = prefNames.next()
                    if (prefName in PREF_FILE_NAMES) {
                        val fileObj = fullPrefs.optJSONObject(prefName) ?: continue
                        val targetPrefs = if (DirectBootStorage.isUserUnlocked(appCtx)) {
                            appCtx.getSharedPreferences(prefName, Context.MODE_PRIVATE)
                        } else {
                            DirectBootStorage.getSharedPreferences(appCtx, prefName)
                        }
                        val editor = targetPrefs.edit().clear()
                        val keys = fileObj.keys()
                        while (keys.hasNext()) {
                            val key = keys.next()
                            val entry = fileObj.optJSONObject(key) ?: continue
                            when (entry.optString("type")) {
                                "bool" -> editor.putBoolean(key, entry.optBoolean("val"))
                                "int" -> editor.putInt(key, entry.optInt("val"))
                                "long" -> editor.putLong(key, entry.optLong("val"))
                                "float" -> editor.putFloat(key, entry.optDouble("val").toFloat())
                                "string" -> editor.putString(key, entry.optString("val"))
                                "stringset" -> {
                                    val arr = entry.optJSONArray("val")
                                    if (arr != null) {
                                        val set = mutableSetOf<String>()
                                        for (i in 0 until arr.length()) {
                                            set.add(arr.optString(i))
                                        }
                                        editor.putStringSet(key, set)
                                    }
                                }
                            }
                        }
                        editor.commit()
                    }
                }
            }

            // 2. Legacy v1 fallback if full_preferences is missing
            val settingsJson = root.optJSONObject("settings")
            if (settingsJson != null && fullPrefs == null) {
                val store = SettingsDataStore(context)
                val current = store.loadSettings()
                val updated = current.copy(
                    juristicMethod = com.example.model.JuristicMethod.entries.getOrElse(
                        settingsJson.optInt("juristic_method", com.example.model.JuristicMethod.STANDARD.ordinal)
                    ) { com.example.model.JuristicMethod.STANDARD },
                    isDarkTheme = settingsJson.optBoolean("is_dark_theme", current.isDarkTheme),
                    azanVolume = settingsJson.optDouble("azan_volume", current.azanVolume.toDouble()).toFloat(),
                    customCityNameAr = settingsJson.optString("city_name_ar", current.customCityNameAr),
                    customCityNameEn = settingsJson.optString("city_name_en", current.customCityNameEn),
                    customLatitude = settingsJson.optDouble("lat", current.customLatitude),
                    customLongitude = settingsJson.optDouble("lng", current.customLongitude),
                    customTimeZoneId = settingsJson.optString("tz_id", current.customTimeZoneId),
                    isHourlyDhikrEnabled = settingsJson.optBoolean("hourly_dhikr_enabled", current.isHourlyDhikrEnabled),
                    muteNotificationsBetweenAthanAndIqama = settingsJson.optBoolean("mute_between_azan_iqama", current.muteNotificationsBetweenAthanAndIqama),
                    isImmediatePreAdhanEnabled = settingsJson.optBoolean("is_immediate_pre_adhan_enabled", current.isImmediatePreAdhanEnabled),
                    immediatePreAdhanLeadSeconds = settingsJson.optInt("immediate_pre_adhan_lead_secs", current.immediatePreAdhanLeadSeconds).coerceIn(0, 45),
                    autoFridayModeEnabled = settingsJson.optBoolean("auto_friday_mode_enabled", current.autoFridayModeEnabled),
                    autoRamadanModeEnabled = settingsJson.optBoolean("auto_ramadan_mode_enabled", current.autoRamadanModeEnabled)
                )
                store.saveSettings(updated)
            }

            val tasbihCount = root.optInt("tasbih_count", -1)
            if (tasbihCount >= 0) {
                TasbihRepository.setCount(context, tasbihCount)
            }

            val khatmahPage = root.optInt("khatmah_page", -1)
            if (khatmahPage > 0) {
                DirectBootStorage.getSharedPreferences(context, "omar_khatmah").edit()
                    .putInt("current_page", khatmahPage)
                    .apply()
            }

            // 3. Force-mirror ALL restored CE preferences into Direct Boot storage & reschedule prayer alarms
            try {
                DirectBootStorage.syncOnAppStartOrBoot(context, force = true)
            } catch (_: Throwable) {}
            try {
                com.example.service.PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)
            } catch (_: Throwable) {}

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
