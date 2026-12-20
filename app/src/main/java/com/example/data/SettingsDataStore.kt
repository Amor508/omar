package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.CalculationMethod
import com.example.model.JuristicMethod
import com.example.model.NotificationMethod
import com.example.model.PrayerType
import com.example.model.SinglePrayerSetting
import com.example.model.SoundType
import com.example.model.PersistentNotificationTheme

class SettingsDataStore(private val appContext: Context) {

    private val prefs: SharedPreferences =
        com.example.util.DirectBootStorage.getSharedPreferences(appContext, "omar_app_settings")

    fun loadSettings(): AppSettings {
        com.example.util.DirectBootStorage.syncOnAppStartOrBoot(appContext)
        val langCode = prefs.getString("lang", AppLanguage.ARABIC.code) ?: AppLanguage.ARABIC.code
        val lang = if (langCode == "en") AppLanguage.ENGLISH else AppLanguage.ARABIC

        val isDark = prefs.getBoolean("is_dark_theme", true)
        val themeColorName = prefs.getString("app_theme_color_v2", null)
        val appThemeColor = try {
            if (themeColorName != null) {
                com.example.model.AppThemeColor.valueOf(themeColorName)
            } else {
                com.example.model.AppThemeColor.CELESTIAL_TEAL
            }
        } catch (_: Exception) {
            com.example.model.AppThemeColor.CELESTIAL_TEAL
        }

        val methodOrdinal = prefs.getInt("calc_method", CalculationMethod.EGYPT.ordinal)
        val calcMethod = CalculationMethod.entries.getOrElse(methodOrdinal) { CalculationMethod.EGYPT }

        val juristicOrdinal = prefs.getInt("juristic_method", JuristicMethod.STANDARD.ordinal)
        val juristic = JuristicMethod.entries.getOrElse(juristicOrdinal) { JuristicMethod.STANDARD }

        val vol = prefs.getFloat("azan_volume", 1.0f)
        val isAlwaysOn = prefs.getBoolean("always_on_service", true)

        val preMinutes = prefs.getInt("pre_reminder_mins", 15)
        val isPreEnabled = prefs.getBoolean("is_pre_enabled", true)
        val isTawashihEnabled = prefs.getBoolean("is_tawashih_enabled", false)

        val tawashihSoundId = prefs.getString("tawashih_sound", SoundType.TAWASHIH_NAQSHBANDI.id) ?: SoundType.TAWASHIH_NAQSHBANDI.id
        val tawashihSound = SoundType.entries.find { it.id == tawashihSoundId } ?: SoundType.TAWASHIH_NAQSHBANDI
        val tawashihMinutes = prefs.getInt("tawashih_minutes", 20)
        val isMaghribTawashih = prefs.getBoolean("is_maghrib_tawashih_enabled", false)
        val tawashihMaghribMinutes = prefs.getInt("tawashih_minutes_maghrib", 10)

        val athanSoundId = prefs.getString("athan_sound", SoundType.ATHAN_MAKKAH.id) ?: SoundType.ATHAN_MAKKAH.id
        val rawAthanSound = SoundType.entries.find { it.id == athanSoundId } ?: SoundType.ATHAN_MAKKAH
        val athanSound = if (rawAthanSound.isFajrOnlyAthan) SoundType.ATHAN_MAKKAH else rawAthanSound

        val preSoundId = prefs.getString("pre_sound", SoundType.ALERT_PRE_FAJR.id) ?: SoundType.ALERT_PRE_FAJR.id
        val rawPreSound = SoundType.entries.find { it.id == preSoundId } ?: SoundType.ALERT_PRE_FAJR
        val preSound = if (rawPreSound.category == com.example.model.SoundCategory.TAWASHIH) SoundType.ALERT_PRE_FAJR else rawPreSound

        val iqamaSoundId = prefs.getString("iqama_sound", SoundType.IQAMA_FULL.id) ?: SoundType.IQAMA_FULL.id
        val iqamaSound = SoundType.entries.find { it.id == iqamaSoundId } ?: SoundType.IQAMA_FULL

        // Hourly Dhikr / Quran Reminder Settings
        val isHourlyDhikr = prefs.getBoolean("hourly_dhikr_enabled", true)
        val isHourlyDhikrSound = prefs.getBoolean("hourly_dhikr_sound_enabled", true)
        val hourlyQuietEnabled = prefs.getBoolean("hourly_quiet_enabled", true)
        val hourlyQuietStart = prefs.getInt("hourly_quiet_start", 23)
        val hourlyQuietEnd = prefs.getInt("hourly_quiet_end", 5)

        // Load per-prayer settings with Iqama intervals and dedicated Pre-Prayer Approaching Sounds
        val fajrSetting = loadSinglePrayerSetting(PrayerType.FAJR, SoundType.ATHAN_FAJR, 20, 25, SoundType.ALERT_PRE_FAJR, SoundType.IQAMA_FULL)
        val dhuhrSetting = loadSinglePrayerSetting(PrayerType.DHUHR, SoundType.ATHAN_EGYPT, 15, 20, SoundType.ALERT_PRE_DHUHR, SoundType.IQAMA_FULL)
        val asrSetting = loadSinglePrayerSetting(PrayerType.ASR, SoundType.ATHAN_AQSA, 10, 20, SoundType.ALERT_PRE_ASR, SoundType.IQAMA_FULL)
        val maghribSetting = loadSinglePrayerSetting(PrayerType.MAGHRIB, SoundType.ATHAN_MAKKAH, 15, 10, SoundType.ALERT_PRE_MAGHRIB, SoundType.IQAMA_FULL)
        val ishaSetting = loadSinglePrayerSetting(PrayerType.ISHA, SoundType.ATHAN_MADINAH, 15, 20, SoundType.ALERT_PRE_ISHA, SoundType.IQAMA_FULL)

        val tawashihRepeatMode = try {
            com.example.model.TawashihRepeatMode.valueOf(
                prefs.getString("tawashih_repeat_mode", com.example.model.TawashihRepeatMode.MINUTES_5.name)
                    ?: com.example.model.TawashihRepeatMode.MINUTES_5.name
            )
        } catch (_: Exception) {
            com.example.model.TawashihRepeatMode.MINUTES_5
        }

        val isAutoLoc = prefs.getBoolean("auto_location", true)
        val cityNameAr = prefs.getString("city_name_ar", "الجيزة") ?: "الجيزة"
        val cityNameEn = prefs.getString("city_name_en", "Giza") ?: "Giza"
        val lat = prefs.getFloat("lat", 30.0131f).toDouble()
        val lng = prefs.getFloat("lng", 31.2089f).toDouble()
        val tzId = prefs.getString("tz_id", "Africa/Cairo") ?: "Africa/Cairo"

        val qiyamSoundId = prefs.getString("qiyam_alarm_sound", SoundType.TAWASHIH_TOBAR.id) ?: SoundType.TAWASHIH_TOBAR.id
        val qiyamSound = SoundType.entries.find { it.id == qiyamSoundId } ?: SoundType.TAWASHIH_TOBAR

        val generalNotifSoundId = prefs.getString("general_notif_sound", SoundType.SYSTEM_DEFAULT.id) ?: SoundType.SYSTEM_DEFAULT.id
        val generalNotifSound = SoundType.entries.find { it.id == generalNotifSoundId } ?: SoundType.SYSTEM_DEFAULT

        val hourlyDhikrSoundId = prefs.getString("hourly_dhikr_sound_type", SoundType.SYSTEM_DEFAULT.id) ?: SoundType.SYSTEM_DEFAULT.id
        val hourlyDhikrSoundType = SoundType.entries.find { it.id == hourlyDhikrSoundId } ?: SoundType.SYSTEM_DEFAULT

        return AppSettings(
            language = lang,
            isDarkTheme = isDark,
            appThemeColor = appThemeColor,
            calculationMethod = calcMethod,
            juristicMethod = juristic,
            azanVolume = vol,
            isAlwaysOnServiceEnabled = isAlwaysOn,
            prePrayerReminderMinutes = preMinutes,
            isPrePrayerEnabled = isPreEnabled,
            isTawashihEnabled = isTawashihEnabled,
            selectedTawashihSound = tawashihSound,
            isVariedTawashihEnabled = prefs.getBoolean("is_varied_tawashih_enabled", false),
            tawashihPoolIds = prefs.getString("tawashih_pool_ids", "") ?: "",
            tawashihMinutesBeforeFajr = tawashihMinutes,
            isMaghribTawashihEnabled = isMaghribTawashih,
            tawashihMinutesBeforeMaghrib = tawashihMaghribMinutes,
            tawashihRepeatMode = tawashihRepeatMode,
            selectedAthanSound = athanSound,
            selectedPrePrayerSound = preSound,
            selectedIqamaSound = iqamaSound,
            isHourlyDhikrEnabled = isHourlyDhikr,
            isHourlyDhikrSoundEnabled = isHourlyDhikrSound,
            hourlyDhikrQuietHoursEnabled = hourlyQuietEnabled,
            hourlyDhikrQuietStartHour = hourlyQuietStart,
            hourlyDhikrQuietEndHour = hourlyQuietEnd,
            isSalawatReminderEnabled = prefs.getBoolean("salawat_reminder_enabled", false),
            salawatIntervalMinutes = prefs.getInt("salawat_interval_minutes", 30).coerceIn(1, 1440),
            selectedSalawatSound = SoundType.entries.find {
                it.id == (prefs.getString("salawat_selected_sound", SoundType.SALAWAT_SAYYIDINA_MUHAMMAD.id)
                    ?: SoundType.SALAWAT_SAYYIDINA_MUHAMMAD.id)
            } ?: SoundType.SALAWAT_SAYYIDINA_MUHAMMAD,
            isSalawatVariedVoicesEnabled = prefs.getBoolean("salawat_varied_voices_enabled", true),
            isSalawatFridayIntensiveEnabled = prefs.getBoolean("salawat_friday_intensive_enabled", true),
            fajrSettings = fajrSetting,
            dhuhrSettings = dhuhrSetting,
            asrSettings = asrSetting,
            maghribSettings = maghribSetting,
            ishaSettings = ishaSetting,
            isAutoLocationEnabled = isAutoLoc,
            customCityNameAr = cityNameAr,
            customCityNameEn = cityNameEn,
            customLatitude = lat,
            customLongitude = lng,
            customTimeZoneId = tzId,
            savedCitiesSerialized = prefs.getString("saved_cities_serialized", "") ?: "",
            fajrOffset = prefs.getInt("offset_fajr", 0),
            dhuhrOffset = prefs.getInt("offset_dhuhr", 0),
            asrOffset = prefs.getInt("offset_asr", 0),
            maghribOffset = prefs.getInt("offset_maghrib", 0),
            ishaOffset = prefs.getInt("offset_isha", 0),
            smartAthkarSettings = loadSmartAthkarSettings(),
            isFloatingOverlayServiceEnabled = prefs.getBoolean("overlay_service_enabled", false),
            overlayTransparency = prefs.getFloat("overlay_transparency", 0.85f),
            overlaySizeScale = prefs.getFloat("overlay_size_scale", 1.0f),
            isOverlayCountdownEnabled = prefs.getBoolean("overlay_is_countdown", true),
            isOverlayMiniPillMode = prefs.getBoolean("overlay_mini_pill_mode", true),
            isOverlayAutoDimEnabled = prefs.getBoolean("overlay_auto_dim_enabled", true),
            floatingMenuPosition = com.example.model.FloatingButtonPosition.entries.getOrElse(
                prefs.getInt("floating_menu_position", com.example.model.FloatingButtonPosition.BOTTOM_END.ordinal)
            ) { com.example.model.FloatingButtonPosition.BOTTOM_END },
            isQuranReminderEnabled = prefs.getBoolean("quran_reminder_enabled", false),
            quranReminderHour = prefs.getInt("quran_reminder_hour", 10),
            quranReminderMinute = prefs.getInt("quran_reminder_min", 0),
            quranFontSize = prefs.getFloat("quran_font_size", 20f),
            quranLineSpacing = prefs.getFloat("quran_line_spacing", 2.2f),
            azkarFontSize = prefs.getFloat("azkar_font_size", 20f),
            hijriDateOffset = prefs.getInt("hijri_date_offset", 0),
            isAutoPrayerSilentModeEnabled = prefs.getBoolean("auto_prayer_silent_mode", false),
            prayerSilentDurationMinutes = prefs.getInt("prayer_silent_duration_mins", 20),
            isQiyamNightReminderEnabled = prefs.getBoolean("qiyam_night_reminder_enabled", false),
            qiyamMinutesBeforeFajr = prefs.getInt("qiyam_mins_before_fajr", 60),
            isFastingDaysReminderEnabled = prefs.getBoolean("fasting_days_reminder_enabled", true),
            isPostPrayerDhikrPromptEnabled = prefs.getBoolean("post_prayer_dhikr_prompt_enabled", true),
            muteNotificationsBetweenAthanAndIqama = prefs.getBoolean("mute_notif_between_athan_iqama", true),
            isMorningAthkarEnabled = prefs.getBoolean("morning_athkar_enabled", true),
            morningAthkarHour = prefs.getInt("morning_athkar_hour", 6),
            morningAthkarMinute = prefs.getInt("morning_athkar_min", 30),
            isEveningAthkarEnabled = prefs.getBoolean("evening_athkar_enabled", true),
            eveningAthkarHour = prefs.getInt("evening_athkar_hour", 17),
            eveningAthkarMinute = prefs.getInt("evening_athkar_min", 0),
            is15MinPrayerReminderEnabled = prefs.getBoolean("is_15_min_prayer_reminder_enabled", true),
            prayerReminderMinutes = prefs.getInt("prayer_reminder_minutes", 15),
            isVariedAthanEnabled = run {
                if (!prefs.getBoolean("varied_athan_default_fixed_v2", false)) {
                    prefs.edit()
                        .putBoolean("is_varied_athan_enabled", false)
                        .putBoolean("varied_athan_default_fixed_v2", true)
                        .apply()
                    false
                } else {
                    prefs.getBoolean("is_varied_athan_enabled", false)
                }
            },
            variedAthanPoolIds = prefs.getString(
                "varied_athan_pool_ids",
                "ATHAN_MAKKAH,ATHAN_MADINAH,ATHAN_AFASY,ATHAN_ABDULBASIT,ATHAN_EGYPT,ATHAN_QATAMI,ATHAN_DOSARI,ATHAN_AQSA"
            ) ?: "ATHAN_MAKKAH,ATHAN_MADINAH,ATHAN_AFASY,ATHAN_ABDULBASIT,ATHAN_EGYPT",
            isVariedFajrAthanEnabled = prefs.getBoolean("is_varied_fajr_athan_enabled", false),
            fajrAthanPoolIds = (prefs.getString("fajr_athan_pool_ids", "ATHAN_FAJR,ATHAN_BOKHARI,ATHAN_MAKKAH_FAJR")
                ?: "ATHAN_FAJR,ATHAN_BOKHARI,ATHAN_MAKKAH_FAJR")
                .split(",")
                .mapNotNull { id -> try { SoundType.valueOf(id.trim()) } catch (_: Exception) { null } }
                .filter { it.isFajrOnlyAthan }
                .ifEmpty { listOf(SoundType.ATHAN_FAJR, SoundType.ATHAN_BOKHARI, SoundType.ATHAN_MAKKAH_FAJR) }
                .joinToString(",") { it.name },
            qiyamAlarmSound = qiyamSound,
            generalNotificationSound = generalNotifSound,
            hourlyDhikrSound = hourlyDhikrSoundType,
            notificationVolume = prefs.getFloat("notification_volume", 0.9f),
            isLiveAthanLyricsEnabled = prefs.getBoolean("is_live_athan_lyrics_enabled", true),
            isSunnahResponseShown = prefs.getBoolean("is_sunnah_response_shown", true),
            isKeepScreenOnDuringAlert = prefs.getBoolean("is_keep_screen_on_during_alert", true),
            playDuaAfterAthanAutomatically = prefs.getBoolean("play_dua_after_athan_auto", true),
            isAutoDismissAthanScreenEnabled = prefs.getBoolean("is_auto_dismiss_athan_screen", true),
            isFlipToMuteEnabled = prefs.getBoolean("is_flip_to_mute_enabled", true),
            persistentNotificationTheme = try {
                PersistentNotificationTheme.valueOf(
                    prefs.getString("persistent_notification_theme_v2", PersistentNotificationTheme.SAPPHIRE_CYAN.name)
                        ?: PersistentNotificationTheme.SAPPHIRE_CYAN.name
                )
            } catch (_: Exception) {
                PersistentNotificationTheme.SAPPHIRE_CYAN
            },
            showStopSoundOnNotifications = prefs.getBoolean("show_stop_sound_on_notifications", true),
            muteNotificationsDuringQuran = prefs.getBoolean("mute_notifications_during_quran", true),
            muteNotificationOnVolumePress = prefs.getBoolean("mute_notif_on_volume_press", true),
            devicePerformanceTier = try {
                com.example.model.DevicePerformanceTier.valueOf(
                    prefs.getString("device_performance_tier", com.example.model.DevicePerformanceTier.STRONG.name)
                        ?: com.example.model.DevicePerformanceTier.STRONG.name
                )
            } catch (_: Exception) {
                com.example.model.DevicePerformanceTier.STRONG
            },
            hasCompletedDeviceSetup = prefs.getBoolean("has_completed_device_setup", false),
            isSystemOverlaySupportedAndAllowed = prefs.getBoolean("is_system_overlay_supported_and_allowed", true),
            seasonalDecorationMode = try {
                com.example.model.SeasonalDecorationMode.valueOf(
                    prefs.getString("seasonal_decoration_mode", com.example.model.SeasonalDecorationMode.AUTO_HIJRI.name)
                        ?: com.example.model.SeasonalDecorationMode.AUTO_HIJRI.name
                )
            } catch (_: Exception) {
                com.example.model.SeasonalDecorationMode.AUTO_HIJRI
            },
            isIftarCannonEnabled = prefs.getBoolean("is_iftar_cannon_enabled", true),
            isSuhoorAlarmEnabled = prefs.getBoolean("is_suhoor_alarm_enabled", true),
            suhoorMinutesBeforeFajr = prefs.getInt("suhoor_minutes_before_fajr", 45),
            suhoorAlarmSound = SoundType.entries.find {
                it.id == (prefs.getString("suhoor_alarm_sound", SoundType.SUHOOR_MESAHARATY.id) ?: SoundType.SUHOOR_MESAHARATY.id)
            } ?: SoundType.SUHOOR_MESAHARATY,
            imsakMinutesBeforeFajr = prefs.getInt("imsak_minutes_before_fajr", 0).coerceIn(0, 60),
            isPreImsakReminderEnabled = prefs.getBoolean("is_pre_imsak_reminder_enabled", true),
            isSacredMonthsFastingReminderEnabled = prefs.getBoolean("is_sacred_months_fasting_reminder_enabled", true),
            isFastingEveReminderEnabled = prefs.getBoolean("is_fasting_eve_reminder_enabled", true),
            fastingEveReminderHour = prefs.getInt("fasting_eve_reminder_hour", 20).coerceIn(17, 23),
            fastingEveReminderMinute = prefs.getInt("fasting_eve_reminder_minute", 30).coerceIn(0, 59),
            fastingEveMonThu = prefs.getBoolean("fasting_eve_mon_thu", true),
            fastingEveWhiteDays = prefs.getBoolean("fasting_eve_white_days", true),
            fastingEveSacredAndShawwal = prefs.getBoolean("fasting_eve_sacred_shawwal", true),
            isQadaPlanReminderEnabled = prefs.getBoolean("is_qada_plan_reminder_enabled", false),
            qadaPlanWeekdaysCsv = prefs.getString("qada_plan_weekdays_csv", "1,4") ?: "1,4",
            isZakatFitrReminderEnabled = prefs.getBoolean("is_zakat_fitr_reminder_enabled", true),
            usePrayerAnchoredAthkarTimes = prefs.getBoolean("use_prayer_anchored_athkar_times", true),
            isGentleFadeInEnabled = prefs.getBoolean("is_gentle_fade_in_enabled", true),
            isImmediatePreAdhanEnabled = prefs.getBoolean("is_immediate_pre_adhan_enabled", true),
            immediatePreAdhanLeadSeconds = prefs.getInt("immediate_pre_adhan_lead_secs", 0).coerceIn(0, 45),
            immediatePreAdhanSound = SoundType.entries.find {
                it.id == (prefs.getString("immediate_pre_adhan_sound", SoundType.IMMEDIATE_SALAH_YA_MUSLIMEEN.id)
                    ?: SoundType.IMMEDIATE_SALAH_YA_MUSLIMEEN.id)
            } ?: SoundType.IMMEDIATE_SALAH_YA_MUSLIMEEN,
            immediatePreAdhanPoolIds = prefs.getString("immediate_pre_adhan_pool_ids", "") ?: "",
            immediatePreAdhanVolume = prefs.getFloat("immediate_pre_adhan_volume", 0.90f).coerceIn(0.10f, 1.0f),
            immediatePreAdhanVibrate = prefs.getBoolean("immediate_pre_adhan_vibrate", true),
            immediatePreAdhanPrayersCsv = prefs.getString("immediate_pre_adhan_prayers_csv", "FAJR,DHUHR,ASR,MAGHRIB,ISHA")
                ?: "FAJR,DHUHR,ASR,MAGHRIB,ISHA",
            immediatePreAdhanSpeakCall = prefs.getBoolean("immediate_pre_adhan_speak_call", true),
            autoFridayModeEnabled = prefs.getBoolean("auto_friday_mode_enabled", true),
            autoRamadanModeEnabled = prefs.getBoolean("auto_ramadan_mode_enabled", true),
            preserveCustomMuezzinInRamadanMaghrib = prefs.getBoolean("preserve_custom_muezzin_ramadan_maghrib", false),
            autoResumeQuranAfterAdhan = prefs.getBoolean("auto_resume_quran_after_adhan", true)
        )
    }


    private fun loadSmartAthkarSettings(): com.example.model.SmartAthkarSettings {
        val soundId = prefs.getString("smart_athkar_sound", SoundType.SYSTEM_DEFAULT.id) ?: SoundType.SYSTEM_DEFAULT.id
        val sound = SoundType.entries.find { it.id == soundId } ?: SoundType.SYSTEM_DEFAULT

        if (!prefs.getBoolean("unlock_trigger_migrated_v2", false)) {
            prefs.edit()
                .putBoolean("smart_athkar_unlock_enabled", false)
                .putBoolean("smart_athkar_active_enabled", false)
                .putBoolean("unlock_trigger_migrated_v2", true)
                .apply()
        }

        return com.example.model.SmartAthkarSettings(
            isEnabled = prefs.getBoolean("smart_athkar_enabled", true),
            isMorningEnabled = prefs.getBoolean("smart_athkar_morn_enabled", true),
            morningHour = prefs.getInt("smart_athkar_morn_hour", 7),
            morningMinute = prefs.getInt("smart_athkar_morn_min", 0),
            isEveningEnabled = prefs.getBoolean("smart_athkar_eve_enabled", true),
            eveningHour = prefs.getInt("smart_athkar_eve_hour", 16),
            eveningMinute = prefs.getInt("smart_athkar_eve_min", 30),
            isSleepEnabled = prefs.getBoolean("smart_athkar_sleep_enabled", true),
            sleepHour = prefs.getInt("smart_athkar_sleep_hour", 22),
            sleepMinute = prefs.getInt("smart_athkar_sleep_min", 30),
            isQiyamEnabled = prefs.getBoolean("smart_athkar_qiyam_enabled", false),
            qiyamHour = prefs.getInt("smart_athkar_qiyam_hour", 2),
            qiyamMinute = prefs.getInt("smart_athkar_qiyam_min", 0),
            isFridayKahfEnabled = prefs.getBoolean("smart_athkar_fri_enabled", true),
            fridayHour = prefs.getInt("smart_athkar_fri_hour", 9),
            fridayMinute = prefs.getInt("smart_athkar_fri_min", 0),
            isUnlockTriggerEnabled = prefs.getBoolean("smart_athkar_unlock_enabled", false),
            unlockCooldownMinutes = prefs.getInt("smart_athkar_unlock_cooldown", 180),
            isActiveIntervalEnabled = prefs.getBoolean("smart_athkar_active_enabled", false),
            activeIntervalMinutes = prefs.getInt("smart_athkar_active_interval", 60),
            isPostPrayerTriggerEnabled = prefs.getBoolean("smart_athkar_post_prayer_enabled", true),
            postPrayerDelayMinutes = prefs.getInt("smart_athkar_post_prayer_delay", 10),
            categoryMorningEvening = prefs.getBoolean("smart_athkar_cat_morn_eve", true),
            categoryPostPrayer = prefs.getBoolean("smart_athkar_cat_post_prayer", true),
            categorySleepWaking = prefs.getBoolean("smart_athkar_cat_sleep", true),
            categoryTasbeehIstighfar = prefs.getBoolean("smart_athkar_cat_tasbeeh", true),
            categoryQuranicDuas = prefs.getBoolean("smart_athkar_cat_quranic", true),
            categoryPropheticHadiths = prefs.getBoolean("smart_athkar_cat_hadith", true),
            isQuietHoursEnabled = prefs.getBoolean("smart_athkar_quiet_enabled", true),
            quietStartHour = prefs.getInt("smart_athkar_quiet_start", 23),
            quietEndHour = prefs.getInt("smart_athkar_quiet_end", 5),
            isSoundEnabled = prefs.getBoolean("smart_athkar_sound_enabled", true),
            selectedSound = sound,
            isVibrationEnabled = prefs.getBoolean("smart_athkar_vibration_enabled", true),
            lastUnlockTriggerTimeMs = prefs.getLong("smart_athkar_last_unlock_time", 0L),
            totalSmartRemindersTriggered = prefs.getInt("smart_athkar_total_count", 0)
        )
    }

    private fun loadSinglePrayerSetting(
        type: PrayerType,
        defaultSound: SoundType,
        defaultPreMin: Int,
        defaultIqamaMin: Int,
        defaultRemSound: SoundType,
        defaultIqamaSound: SoundType
    ): SinglePrayerSetting {
        val prefix = type.name.lowercase()
        val enabled = prefs.getBoolean("${prefix}_enabled", true)
        val soundId = prefs.getString("${prefix}_sound", defaultSound.id) ?: defaultSound.id
        val rawSound = SoundType.entries.find { it.id == soundId } ?: defaultSound
        val sound = when {
            type == PrayerType.FAJR && !rawSound.isFajrOnlyAthan && rawSound != SoundType.MUTE -> {
                prefs.edit().putString("${prefix}_sound", SoundType.ATHAN_FAJR.id).apply()
                SoundType.ATHAN_FAJR
            }
            type != PrayerType.FAJR && rawSound.isFajrOnlyAthan -> defaultSound
            else -> rawSound
        }

        val notifOrd = prefs.getInt("${prefix}_notif_method", NotificationMethod.SOUND_AND_VIBRATION.ordinal)
        val notifMethod = NotificationMethod.entries.getOrElse(notifOrd) { NotificationMethod.SOUND_AND_VIBRATION }

        val remMin = prefs.getInt("${prefix}_rem_min", defaultPreMin)

        val remNotifOrd = prefs.getInt("${prefix}_rem_method", NotificationMethod.SOUND_AND_VIBRATION.ordinal)
        val remNotifMethod = NotificationMethod.entries.getOrElse(remNotifOrd) { NotificationMethod.SOUND_AND_VIBRATION }

        val remSoundId = prefs.getString("${prefix}_rem_sound", defaultRemSound.id) ?: defaultRemSound.id
        val remSound = SoundType.entries.find { it.id == remSoundId } ?: defaultRemSound

        val iqamaMin = prefs.getInt("${prefix}_iqama_min", defaultIqamaMin)
        val iqamaNotif = prefs.getBoolean("${prefix}_iqama_notif", true)

        val iqamaSoundId = prefs.getString("${prefix}_iqama_sound", defaultIqamaSound.id) ?: defaultIqamaSound.id
        val iqamaSound = SoundType.entries.find { it.id == iqamaSoundId } ?: defaultIqamaSound

        val athanPoolCsv = prefs.getString("${prefix}_athan_pool_csv", "") ?: ""
        val iqamaPoolCsv = prefs.getString("${prefix}_iqama_pool_csv", "") ?: ""
        val immLeadSecsOverride = prefs.getInt("${prefix}_imm_lead_secs_override", -1).coerceIn(-1, 45)
        val immPoolOverrideCsv = prefs.getString("${prefix}_imm_pool_override_csv", "") ?: ""
        val customImmPath = prefs.getString("${prefix}_custom_imm_path", "") ?: ""
        val customImmName = prefs.getString("${prefix}_custom_imm_name", "") ?: ""
        val customAthanPath = prefs.getString("${prefix}_custom_athan_path", "") ?: ""
        val customAthanName = prefs.getString("${prefix}_custom_athan_name", "") ?: ""

        return SinglePrayerSetting(
            prayerType = type,
            enabled = enabled,
            selectedAthanSound = sound,
            athanPoolCsv = athanPoolCsv,
            notificationMethod = notifMethod,
            reminderMinutesBefore = remMin,
            reminderMethod = remNotifMethod,
            selectedReminderSound = remSound,
            iqamaMinutesAfter = iqamaMin,
            iqamaNotificationEnabled = iqamaNotif,
            selectedIqamaSound = iqamaSound,
            iqamaPoolCsv = iqamaPoolCsv,
            immediatePreAdhanLeadSecondsOverride = immLeadSecsOverride,
            immediatePreAdhanPoolOverrideCsv = immPoolOverrideCsv,
            customImmediateAudioPath = customImmPath,
            customImmediateAudioName = customImmName,
            customAthanAudioPath = customAthanPath,
            customAthanAudioName = customAthanName
        )
    }

    fun saveSettings(settings: AppSettings) {
        val edit = prefs.edit()
            .putString("lang", settings.language.code)
            .putBoolean("is_dark_theme", settings.isDarkTheme)
            .putString("app_theme_color_v2", settings.appThemeColor.name)
            .putInt("app_theme_color", settings.appThemeColor.ordinal)
            .putInt("calc_method", settings.calculationMethod.ordinal)
            .putInt("juristic_method", settings.juristicMethod.ordinal)
            .putFloat("azan_volume", settings.azanVolume)
            .putBoolean("always_on_service", settings.isAlwaysOnServiceEnabled)
            .putInt("pre_reminder_mins", settings.prePrayerReminderMinutes)
            .putBoolean("is_pre_enabled", settings.isPrePrayerEnabled)
            .putBoolean("is_tawashih_enabled", settings.isTawashihEnabled)
            .putString("tawashih_sound", settings.selectedTawashihSound.id)
            .putBoolean("is_varied_tawashih_enabled", settings.isVariedTawashihEnabled)
            .putString("tawashih_pool_ids", settings.tawashihPoolIds)
            .putInt("tawashih_minutes", settings.tawashihMinutesBeforeFajr)
            .putBoolean("is_maghrib_tawashih_enabled", settings.isMaghribTawashihEnabled)
            .putInt("tawashih_minutes_maghrib", settings.tawashihMinutesBeforeMaghrib)
            .putString("tawashih_repeat_mode", settings.tawashihRepeatMode.name)
            .putString("athan_sound", settings.selectedAthanSound.id)
            .putString("pre_sound", settings.selectedPrePrayerSound.id)
            .putString("iqama_sound", settings.selectedIqamaSound.id)
            .putBoolean("hourly_dhikr_enabled", settings.isHourlyDhikrEnabled)
            .putBoolean("hourly_dhikr_sound_enabled", settings.isHourlyDhikrSoundEnabled)
            .putBoolean("hourly_quiet_enabled", settings.hourlyDhikrQuietHoursEnabled)
            .putInt("hourly_quiet_start", settings.hourlyDhikrQuietStartHour)
            .putInt("hourly_quiet_end", settings.hourlyDhikrQuietEndHour)
            .putBoolean("salawat_reminder_enabled", settings.isSalawatReminderEnabled)
            .putInt("salawat_interval_minutes", settings.salawatIntervalMinutes.coerceIn(1, 1440))
            .putString("salawat_selected_sound", settings.selectedSalawatSound.id)
            .putBoolean("salawat_varied_voices_enabled", settings.isSalawatVariedVoicesEnabled)
            .putBoolean("salawat_friday_intensive_enabled", settings.isSalawatFridayIntensiveEnabled)
            .putBoolean("auto_location", settings.isAutoLocationEnabled)
            .putString("city_name_ar", settings.customCityNameAr)
            .putString("city_name_en", settings.customCityNameEn)
            .putFloat("lat", settings.customLatitude.toFloat())
            .putFloat("lng", settings.customLongitude.toFloat())
            .putString("tz_id", settings.customTimeZoneId)
            .putString("saved_cities_serialized", settings.savedCitiesSerialized)
            .putInt("offset_fajr", settings.fajrOffset)
            .putInt("offset_dhuhr", settings.dhuhrOffset)
            .putInt("offset_asr", settings.asrOffset)
            .putInt("offset_maghrib", settings.maghribOffset)
            .putInt("offset_isha", settings.ishaOffset)
            .putBoolean("overlay_service_enabled", settings.isFloatingOverlayServiceEnabled)
            .putFloat("overlay_transparency", settings.overlayTransparency)
            .putFloat("overlay_size_scale", settings.overlaySizeScale)
            .putBoolean("overlay_is_countdown", settings.isOverlayCountdownEnabled)
            .putBoolean("overlay_mini_pill_mode", settings.isOverlayMiniPillMode)
            .putBoolean("overlay_auto_dim_enabled", settings.isOverlayAutoDimEnabled)
            .putInt("floating_menu_position", settings.floatingMenuPosition.ordinal)
            .putBoolean("quran_reminder_enabled", settings.isQuranReminderEnabled)
            .putInt("quran_reminder_hour", settings.quranReminderHour)
            .putInt("quran_reminder_min", settings.quranReminderMinute)
            .putFloat("quran_font_size", settings.quranFontSize)
            .putFloat("quran_line_spacing", settings.quranLineSpacing)
            .putFloat("azkar_font_size", settings.azkarFontSize)
            .putInt("hijri_date_offset", settings.hijriDateOffset)
            .putBoolean("auto_prayer_silent_mode", settings.isAutoPrayerSilentModeEnabled)
            .putInt("prayer_silent_duration_mins", settings.prayerSilentDurationMinutes)
            .putBoolean("qiyam_night_reminder_enabled", settings.isQiyamNightReminderEnabled)
            .putInt("qiyam_mins_before_fajr", settings.qiyamMinutesBeforeFajr)
            .putBoolean("fasting_days_reminder_enabled", settings.isFastingDaysReminderEnabled)
            .putBoolean("post_prayer_dhikr_prompt_enabled", settings.isPostPrayerDhikrPromptEnabled)
            .putBoolean("mute_notif_between_athan_iqama", settings.muteNotificationsBetweenAthanAndIqama)
            .putBoolean("morning_athkar_enabled", settings.isMorningAthkarEnabled)
            .putInt("morning_athkar_hour", settings.morningAthkarHour)
            .putInt("morning_athkar_min", settings.morningAthkarMinute)
            .putBoolean("evening_athkar_enabled", settings.isEveningAthkarEnabled)
            .putInt("evening_athkar_hour", settings.eveningAthkarHour)
            .putInt("evening_athkar_min", settings.eveningAthkarMinute)
            .putBoolean("is_15_min_prayer_reminder_enabled", settings.is15MinPrayerReminderEnabled)
            .putInt("prayer_reminder_minutes", settings.prayerReminderMinutes)
            .putBoolean("is_varied_athan_enabled", settings.isVariedAthanEnabled)
            .putString("varied_athan_pool_ids", settings.variedAthanPoolIds)
            .putBoolean("is_varied_fajr_athan_enabled", settings.isVariedFajrAthanEnabled)
            .putString("fajr_athan_pool_ids", settings.fajrAthanPoolIds)
            .putString("qiyam_alarm_sound", settings.qiyamAlarmSound.id)
            .putString("general_notif_sound", settings.generalNotificationSound.id)
            .putString("hourly_dhikr_sound_type", settings.hourlyDhikrSound.id)
            .putFloat("notification_volume", settings.notificationVolume)
            .putBoolean("is_live_athan_lyrics_enabled", settings.isLiveAthanLyricsEnabled)
            .putBoolean("is_sunnah_response_shown", settings.isSunnahResponseShown)
            .putBoolean("is_keep_screen_on_during_alert", settings.isKeepScreenOnDuringAlert)
            .putBoolean("play_dua_after_athan_auto", settings.playDuaAfterAthanAutomatically)
            .putString("post_athan_sound", settings.postAthanSound.id)
            .putBoolean("is_iqama_enabled", settings.isIqamaEnabled)
            .putBoolean("is_auto_dismiss_athan_screen", settings.isAutoDismissAthanScreenEnabled)
            .putBoolean("is_flip_to_mute_enabled", settings.isFlipToMuteEnabled)
            .putString("persistent_notification_theme_v2", settings.persistentNotificationTheme.name)
            .putString("persistent_notification_theme", settings.persistentNotificationTheme.name)
            .putBoolean("show_stop_sound_on_notifications", settings.showStopSoundOnNotifications)
            .putBoolean("mute_notifications_during_quran", settings.muteNotificationsDuringQuran)
            .putBoolean("mute_notif_on_volume_press", settings.muteNotificationOnVolumePress)
            .putString("device_performance_tier", settings.devicePerformanceTier.name)
            .putBoolean("has_completed_device_setup", settings.hasCompletedDeviceSetup)
            .putBoolean("is_system_overlay_supported_and_allowed", settings.isSystemOverlaySupportedAndAllowed)
            .putString("seasonal_decoration_mode", settings.seasonalDecorationMode.name)
            .putBoolean("is_iftar_cannon_enabled", settings.isIftarCannonEnabled)
            .putBoolean("is_suhoor_alarm_enabled", settings.isSuhoorAlarmEnabled)
            .putInt("suhoor_minutes_before_fajr", settings.suhoorMinutesBeforeFajr)
            .putString("suhoor_alarm_sound", settings.suhoorAlarmSound.id)
            .putInt("imsak_minutes_before_fajr", settings.imsakMinutesBeforeFajr.coerceIn(0, 60))
            .putBoolean("is_pre_imsak_reminder_enabled", settings.isPreImsakReminderEnabled)
            .putBoolean("is_sacred_months_fasting_reminder_enabled", settings.isSacredMonthsFastingReminderEnabled)
            .putBoolean("is_fasting_eve_reminder_enabled", settings.isFastingEveReminderEnabled)
            .putInt("fasting_eve_reminder_hour", settings.fastingEveReminderHour)
            .putInt("fasting_eve_reminder_minute", settings.fastingEveReminderMinute)
            .putBoolean("fasting_eve_mon_thu", settings.fastingEveMonThu)
            .putBoolean("fasting_eve_white_days", settings.fastingEveWhiteDays)
            .putBoolean("fasting_eve_sacred_shawwal", settings.fastingEveSacredAndShawwal)
            .putBoolean("is_qada_plan_reminder_enabled", settings.isQadaPlanReminderEnabled)
            .putString("qada_plan_weekdays_csv", settings.qadaPlanWeekdaysCsv)
            .putBoolean("is_zakat_fitr_reminder_enabled", settings.isZakatFitrReminderEnabled)
            .putBoolean("use_prayer_anchored_athkar_times", settings.usePrayerAnchoredAthkarTimes)
            .putBoolean("is_gentle_fade_in_enabled", settings.isGentleFadeInEnabled)
            .putBoolean("is_immediate_pre_adhan_enabled", settings.isImmediatePreAdhanEnabled)
            .putInt("immediate_pre_adhan_lead_secs", settings.immediatePreAdhanLeadSeconds.coerceIn(0, 45))
            .putString("immediate_pre_adhan_sound", settings.immediatePreAdhanSound.id)
            .putString("immediate_pre_adhan_pool_ids", settings.immediatePreAdhanPoolIds)
            .putFloat("immediate_pre_adhan_volume", settings.immediatePreAdhanVolume.coerceIn(0.10f, 1.0f))
            .putBoolean("immediate_pre_adhan_vibrate", settings.immediatePreAdhanVibrate)
            .putString("immediate_pre_adhan_prayers_csv", settings.immediatePreAdhanPrayersCsv)
            .putBoolean("immediate_pre_adhan_speak_call", settings.immediatePreAdhanSpeakCall)
            .putBoolean("auto_friday_mode_enabled", settings.autoFridayModeEnabled)
            .putBoolean("auto_ramadan_mode_enabled", settings.autoRamadanModeEnabled)
            .putBoolean("preserve_custom_muezzin_ramadan_maghrib", settings.preserveCustomMuezzinInRamadanMaghrib)
            .putBoolean("auto_resume_quran_after_adhan", settings.autoResumeQuranAfterAdhan)

        saveSinglePrayerSetting(edit, settings.fajrSettings)
        saveSinglePrayerSetting(edit, settings.dhuhrSettings)
        saveSinglePrayerSetting(edit, settings.asrSettings)
        saveSinglePrayerSetting(edit, settings.maghribSettings)
        saveSinglePrayerSetting(edit, settings.ishaSettings)

        saveSmartAthkarSettings(edit, settings.smartAthkarSettings)

        edit.apply()

        // Mirror ALL settings into Device Protected Storage so every alert/prayer/Qiyam/sound preference
        // is readable during Direct Boot (before user unlock after an overnight reboot)
        com.example.util.DirectBootStorage.mirrorSettingsToDeviceProtected(appContext, prefs)

        try {
            com.example.service.PrayerNotificationHelper.syncAllCustomNotificationChannels(appContext, settings)
            com.example.service.PrayerAlarmScheduler.scheduleAllPrayerAlarms(appContext, force = true)
            if (settings.isAlwaysOnServiceEnabled) {
                com.example.service.PrayerForegroundService.startOrUpdateService(appContext)
            } else {
                com.example.service.PrayerForegroundService.stopService(appContext)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    fun saveHomeCardOrder(order: String) {
        prefs.edit().putString("home_card_order", order).apply()
    }

    fun getHomeCardOrder(): String {
        // Default priority order: Prayer + Smart Companion -> Daily Challenge & Salah -> Bento Services -> Reflections
        return prefs.getString("home_card_order", "prayer,azkar,quran,tasbih") ?: "prayer,azkar,quran,tasbih"
    }

    fun saveNightMode(enabled: Boolean) {
        prefs.edit().putBoolean("night_mode_enabled", enabled).apply()
    }

    fun getNightMode(): Boolean {
        return prefs.getBoolean("night_mode_enabled", false)
    }

    private fun saveSmartAthkarSettings(edit: SharedPreferences.Editor, smart: com.example.model.SmartAthkarSettings) {
        edit.putBoolean("smart_athkar_enabled", smart.isEnabled)
            .putBoolean("smart_athkar_morn_enabled", smart.isMorningEnabled)
            .putInt("smart_athkar_morn_hour", smart.morningHour)
            .putInt("smart_athkar_morn_min", smart.morningMinute)
            .putBoolean("smart_athkar_eve_enabled", smart.isEveningEnabled)
            .putInt("smart_athkar_eve_hour", smart.eveningHour)
            .putInt("smart_athkar_eve_min", smart.eveningMinute)
            .putBoolean("smart_athkar_sleep_enabled", smart.isSleepEnabled)
            .putInt("smart_athkar_sleep_hour", smart.sleepHour)
            .putInt("smart_athkar_sleep_min", smart.sleepMinute)
            .putBoolean("smart_athkar_qiyam_enabled", smart.isQiyamEnabled)
            .putInt("smart_athkar_qiyam_hour", smart.qiyamHour)
            .putInt("smart_athkar_qiyam_min", smart.qiyamMinute)
            .putBoolean("smart_athkar_fri_enabled", smart.isFridayKahfEnabled)
            .putInt("smart_athkar_fri_hour", smart.fridayHour)
            .putInt("smart_athkar_fri_min", smart.fridayMinute)
            .putBoolean("smart_athkar_unlock_enabled", smart.isUnlockTriggerEnabled)
            .putInt("smart_athkar_unlock_cooldown", smart.unlockCooldownMinutes)
            .putBoolean("smart_athkar_active_enabled", smart.isActiveIntervalEnabled)
            .putInt("smart_athkar_active_interval", smart.activeIntervalMinutes)
            .putBoolean("smart_athkar_post_prayer_enabled", smart.isPostPrayerTriggerEnabled)
            .putInt("smart_athkar_post_prayer_delay", smart.postPrayerDelayMinutes)
            .putBoolean("smart_athkar_cat_morn_eve", smart.categoryMorningEvening)
            .putBoolean("smart_athkar_cat_post_prayer", smart.categoryPostPrayer)
            .putBoolean("smart_athkar_cat_sleep", smart.categorySleepWaking)
            .putBoolean("smart_athkar_cat_tasbeeh", smart.categoryTasbeehIstighfar)
            .putBoolean("smart_athkar_cat_quranic", smart.categoryQuranicDuas)
            .putBoolean("smart_athkar_cat_hadith", smart.categoryPropheticHadiths)
            .putBoolean("smart_athkar_quiet_enabled", smart.isQuietHoursEnabled)
            .putInt("smart_athkar_quiet_start", smart.quietStartHour)
            .putInt("smart_athkar_quiet_end", smart.quietEndHour)
            .putBoolean("smart_athkar_sound_enabled", smart.isSoundEnabled)
            .putString("smart_athkar_sound", smart.selectedSound.id)
            .putBoolean("smart_athkar_vibration_enabled", smart.isVibrationEnabled)
            .putLong("smart_athkar_last_unlock_time", smart.lastUnlockTriggerTimeMs)
            .putInt("smart_athkar_total_count", smart.totalSmartRemindersTriggered)
    }

    private fun saveSinglePrayerSetting(edit: SharedPreferences.Editor, setting: SinglePrayerSetting) {
        val prefix = setting.prayerType.name.lowercase()
        edit.putBoolean("${prefix}_enabled", setting.enabled)
            .putString("${prefix}_sound", setting.selectedAthanSound.id)
            .putString("${prefix}_athan_pool_csv", setting.athanPoolCsv)
            .putInt("${prefix}_notif_method", setting.notificationMethod.ordinal)
            .putInt("${prefix}_rem_min", setting.reminderMinutesBefore)
            .putInt("${prefix}_rem_method", setting.reminderMethod.ordinal)
            .putString("${prefix}_rem_sound", setting.selectedReminderSound.id)
            .putInt("${prefix}_iqama_min", setting.iqamaMinutesAfter)
            .putBoolean("${prefix}_iqama_notif", setting.iqamaNotificationEnabled)
            .putString("${prefix}_iqama_sound", setting.selectedIqamaSound.id)
            .putString("${prefix}_iqama_pool_csv", setting.iqamaPoolCsv)
            .putInt("${prefix}_imm_lead_secs_override", setting.immediatePreAdhanLeadSecondsOverride.coerceIn(-1, 45))
            .putString("${prefix}_imm_pool_override_csv", setting.immediatePreAdhanPoolOverrideCsv)
            .putString("${prefix}_custom_imm_path", setting.customImmediateAudioPath)
            .putString("${prefix}_custom_imm_name", setting.customImmediateAudioName)
            .putString("${prefix}_custom_athan_path", setting.customAthanAudioPath)
            .putString("${prefix}_custom_athan_name", setting.customAthanAudioName)
    }

    /**
     * Lightweight preference persistence exclusively for Floating Overlay visual toggles & sliders.
     * Avoids triggering full alarm rescheduling or notification channel rebuilds during slider drags.
     */
    fun saveOverlayVisualPrefsOnly(
        transparency: Float? = null,
        sizeScale: Float? = null,
        isCountdownEnabled: Boolean? = null,
        isMiniPillMode: Boolean? = null,
        isAutoDimEnabled: Boolean? = null,
        isServiceEnabled: Boolean? = null
    ) {
        val edit = prefs.edit()
        transparency?.let { edit.putFloat("overlay_transparency", it.coerceIn(0.25f, 1.0f)) }
        sizeScale?.let { edit.putFloat("overlay_size_scale", it.coerceIn(0.75f, 1.35f)) }
        isCountdownEnabled?.let { edit.putBoolean("overlay_is_countdown", it) }
        isMiniPillMode?.let { edit.putBoolean("overlay_mini_pill_mode", it) }
        isAutoDimEnabled?.let { edit.putBoolean("overlay_auto_dim_enabled", it) }
        isServiceEnabled?.let { edit.putBoolean("overlay_service_enabled", it) }
        edit.apply()
    }
}
