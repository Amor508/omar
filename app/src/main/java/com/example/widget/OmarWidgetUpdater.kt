package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.util.Log
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.calculator.HijriCalendarHelper
import com.example.calculator.PrayerTimeCalculator
import com.example.data.HourlyDhikrDatabase
import com.example.data.SettingsDataStore
import com.example.data.TasbihRepository
import com.example.model.AppLanguage
import com.example.model.PrayerTime
import com.example.model.PrayerType
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object OmarWidgetUpdater {

    private const val TAG = "OmarWidgetUpdater"
    private const val PREFS_DHIKR_WIDGET = "omar_daily_dhikr_widget_prefs"
    private const val KEY_DHIKR_INDEX = "dhikr_index"
    private const val REQUEST_CODE_ADAPTIVE_ALARM = 9998
    private const val REQUEST_CODE_PRAYER_EXACT_ALARM = 9999

    /**
     * Checks if any widget instance (Next Prayer, Full Schedule, Daily Dhikr, or Tasbih)
     * is currently placed on the user's home screen.
     */
    fun hasAnyActiveWidgets(context: Context): Boolean {
        return try {
            val appWidgetManager = AppWidgetManager.getInstance(context) ?: return false

            val nextPrayer = appWidgetManager.getAppWidgetIds(ComponentName(context, OmarNextPrayerWidget::class.java))
            if (nextPrayer != null && nextPrayer.isNotEmpty()) return true

            val fullSchedule = appWidgetManager.getAppWidgetIds(ComponentName(context, OmarFullScheduleWidget::class.java))
            if (fullSchedule != null && fullSchedule.isNotEmpty()) return true

            val dailyDhikr = appWidgetManager.getAppWidgetIds(ComponentName(context, OmarDailyDhikrWidget::class.java))
            if (dailyDhikr != null && dailyDhikr.isNotEmpty()) return true

            val tasbih = appWidgetManager.getAppWidgetIds(ComponentName(context, OmarTasbihWidget::class.java))
            if (tasbih != null && tasbih.isNotEmpty()) return true

            val quranKhatmah = appWidgetManager.getAppWidgetIds(ComponentName(context, OmarQuranKhatmahWidget::class.java))
            if (quranKhatmah != null && quranKhatmah.isNotEmpty()) return true

            false
        } catch (e: Throwable) {
            false
        }
    }

    /**
     * Updates all home-screen widgets and schedules battery-efficient future updates.
     */
    fun updateAllWidgets(context: Context) {
        try {
            val appWidgetManager = AppWidgetManager.getInstance(context) ?: return

            // 1. Next Prayer Widget
            try {
                val nextPrayerComponent = ComponentName(context, OmarNextPrayerWidget::class.java)
                val nextPrayerIds = appWidgetManager.getAppWidgetIds(nextPrayerComponent)
                if (nextPrayerIds != null && nextPrayerIds.isNotEmpty()) {
                    updateNextPrayerWidgets(context, appWidgetManager, nextPrayerIds)
                }
            } catch (e: Throwable) {
                Log.e(TAG, "Error updating NextPrayerWidget in updateAll", e)
            }

            // 2. Full Schedule Widget
            try {
                val fullScheduleComponent = ComponentName(context, OmarFullScheduleWidget::class.java)
                val fullScheduleIds = appWidgetManager.getAppWidgetIds(fullScheduleComponent)
                if (fullScheduleIds != null && fullScheduleIds.isNotEmpty()) {
                    updateFullScheduleWidgets(context, appWidgetManager, fullScheduleIds)
                }
            } catch (e: Throwable) {
                Log.e(TAG, "Error updating FullScheduleWidget in updateAll", e)
            }

            // 3. Daily Dhikr Widget
            try {
                val dhikrComponent = ComponentName(context, OmarDailyDhikrWidget::class.java)
                val dhikrIds = appWidgetManager.getAppWidgetIds(dhikrComponent)
                if (dhikrIds != null && dhikrIds.isNotEmpty()) {
                    updateDailyDhikrWidgets(context, appWidgetManager, dhikrIds)
                }
            } catch (e: Throwable) {
                Log.e(TAG, "Error updating DailyDhikrWidget in updateAll", e)
            }

            // 4. Tasbih Widget
            try {
                val tasbihComponent = ComponentName(context, OmarTasbihWidget::class.java)
                val tasbihIds = appWidgetManager.getAppWidgetIds(tasbihComponent)
                if (tasbihIds != null && tasbihIds.isNotEmpty()) {
                    updateTasbihWidgets(context, appWidgetManager, tasbihIds)
                }
            } catch (e: Throwable) {
                Log.e(TAG, "Error updating TasbihWidget in updateAll", e)
            }

            // 5. Quran & Khatmah Widget
            try {
                val khatmahComponent = ComponentName(context, OmarQuranKhatmahWidget::class.java)
                val khatmahIds = appWidgetManager.getAppWidgetIds(khatmahComponent)
                if (khatmahIds != null && khatmahIds.isNotEmpty()) {
                    updateQuranKhatmahWidgets(context, appWidgetManager, khatmahIds)
                }
            } catch (e: Throwable) {
                Log.e(TAG, "Error updating QuranKhatmahWidget in updateAll", e)
            }

            // Schedule smart adaptive intervals & exact prayer time alarm
            scheduleNextPrayerWidgetAlarm(context)
            scheduleAdaptiveWidgetAlarm(context)
        } catch (e: Throwable) {
            Log.e(TAG, "General failure in updateAllWidgets", e)
        }
    }

    /**
     * Updates Next Prayer Compact Widgets.
     */
    fun updateNextPrayerWidgets(
        context: Context,
        appWidgetManager: AppWidgetManager? = null,
        appWidgetIds: IntArray? = null
    ) {
        try {
            val manager = appWidgetManager ?: AppWidgetManager.getInstance(context) ?: return
            val ids = appWidgetIds ?: manager.getAppWidgetIds(ComponentName(context, OmarNextPrayerWidget::class.java)) ?: intArrayOf()
            if (ids.isEmpty()) {
                Log.d(TAG, "No IDs for NextPrayerWidget, returning")
                return
            }

            Log.d(TAG, "Loading settings in updateNextPrayerWidgets")
            val settings = SettingsDataStore(context).loadSettings()
            Log.d(TAG, "Settings loaded: ${settings.customCityNameAr}")
            val isArabic = settings.language == AppLanguage.ARABIC
            val zoneId = try { ZoneId.of(settings.customTimeZoneId) } catch (e: Throwable) { ZoneId.systemDefault() }
            val today = LocalDate.now(zoneId)
            val nowTime = LocalTime.now(zoneId)
            Log.d(TAG, "Calculating prayer times for $today")
            val schedule = PrayerTimeCalculator.calculatePrayerTimes(
                date = today,
                latitude = settings.customLatitude,
                longitude = settings.customLongitude,
                timeZoneId = settings.customTimeZoneId,
                settings = settings
            )
            Log.d(TAG, "Prayer times calculated: ${schedule.prayers.size} prayers")

            // Find next prayer; if all finished today, look at Fajr tomorrow
            var nextPrayer: PrayerTime? = schedule.prayers.find { it.isNext }
            var isTomorrow = false

            if (nextPrayer == null || !nextPrayer.time.isAfter(nowTime)) {
                val tomorrow = today.plusDays(1)
                val tomorrowSchedule = PrayerTimeCalculator.calculatePrayerTimes(
                    date = tomorrow,
                    latitude = settings.customLatitude,
                    longitude = settings.customLongitude,
                    timeZoneId = settings.customTimeZoneId,
                    settings = settings
                )
                nextPrayer = tomorrowSchedule.prayers.firstOrNull { it.type == PrayerType.FAJR }
                    ?: tomorrowSchedule.prayers.firstOrNull()
                isTomorrow = true
            }

            val validNextPrayer = nextPrayer ?: schedule.prayers.first()
            val targetDateForNext = if (isTomorrow) today.plusDays(1) else today
            val prayerName = validNextPrayer.type.getDisplayName(isArabic, targetDateForNext.dayOfWeek == java.time.DayOfWeek.FRIDAY)
            val prayerTimeStr = validNextPrayer.getFormattedTime(is24Hour = false, isArabic = isArabic)
            val hijriDateStr = HijriCalendarHelper.getFormattedHijriDate(today, settings.language, settings.hijriDateOffset)
            val cityName = if (isArabic) settings.customCityNameAr else settings.customCityNameEn

            val currentDateTime = LocalDateTime.of(today, nowTime)
            val targetDateTime = if (isTomorrow) {
                LocalDateTime.of(today.plusDays(1), validNextPrayer.time)
            } else {
                LocalDateTime.of(today, validNextPrayer.time)
            }
            val duration = Duration.between(currentDateTime, targetDateTime)
            val totalSecs = if (duration.isNegative) 0L else duration.seconds
            val hours = totalSecs / 3600
            val mins = (totalSecs % 3600) / 60

            val countdownStr = if (isArabic) {
                "متبقي ${hours}س ${mins}د"
            } else {
                "In ${hours}h ${mins}m"
            }

            for (widgetId in ids) {
                try {
                    val launchIntent = Intent(context, MainActivity::class.java).apply {
                        action = Intent.ACTION_MAIN
                        addCategory(Intent.CATEGORY_LAUNCHER)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                    }
                    val pendingIntent = PendingIntent.getActivity(
                        context,
                        widgetId,
                        launchIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    val refreshIntent = Intent(context, OmarNextPrayerWidget::class.java).apply {
                        action = OmarNextPrayerWidget.ACTION_REFRESH_WIDGET
                    }
                    val refreshPendingIntent = PendingIntent.getBroadcast(
                        context,
                        widgetId + 1000,
                        refreshIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    val views = RemoteViews(context.packageName, R.layout.widget_next_prayer)
                    views.setTextViewText(R.id.widget_city_name, cityName)
                    views.setTextViewText(R.id.widget_hijri_date, hijriDateStr)
                    views.setTextViewText(
                        R.id.widget_next_prayer_title,
                        if (isArabic) "الصلاة القادمة: $prayerName" else "Next Prayer: $prayerName"
                    )
                    views.setTextViewText(R.id.widget_prayer_time, prayerTimeStr)
                    views.setTextViewText(R.id.widget_countdown_text, countdownStr)

                    // Attach intents
                    views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                    views.setOnClickPendingIntent(R.id.widget_center, pendingIntent)
                    views.setOnClickPendingIntent(R.id.widget_header, pendingIntent)
                    views.setOnClickPendingIntent(R.id.widget_refresh_btn, refreshPendingIntent)

                    manager.updateAppWidget(widgetId, views)
                } catch (e: Throwable) {
                    Log.e(TAG, "Error updating single NextPrayerWidget ID: $widgetId", e)
                }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Error in updateNextPrayerWidgets", e)
        }
    }

    /**
     * Updates Full Schedule Widgets (5 daily prayers with countdown).
     */
    fun updateFullScheduleWidgets(
        context: Context,
        appWidgetManager: AppWidgetManager? = null,
        appWidgetIds: IntArray? = null
    ) {
        try {
            val manager = appWidgetManager ?: AppWidgetManager.getInstance(context) ?: return
            val ids = appWidgetIds ?: manager.getAppWidgetIds(ComponentName(context, OmarFullScheduleWidget::class.java)) ?: intArrayOf()
            if (ids.isEmpty()) return

            val settings = SettingsDataStore(context).loadSettings()
            val isArabic = settings.language == AppLanguage.ARABIC
            val zoneId = try { ZoneId.of(settings.customTimeZoneId) } catch (e: Throwable) { ZoneId.systemDefault() }
            val today = LocalDate.now(zoneId)
            val nowTime = LocalTime.now(zoneId)

            val schedule = PrayerTimeCalculator.calculatePrayerTimes(
                date = today,
                latitude = settings.customLatitude,
                longitude = settings.customLongitude,
                timeZoneId = settings.customTimeZoneId,
                settings = settings
            )
            val hijriDateStr = HijriCalendarHelper.getFormattedHijriDate(today, settings.language, settings.hijriDateOffset)
            val cityName = if (isArabic) settings.customCityNameAr else settings.customCityNameEn

            // Find next prayer; if past Isha, look at Fajr tomorrow
            var nextPrayer: PrayerTime? = schedule.prayers.find { it.isNext }
            var isTomorrow = false

            if (nextPrayer == null || !nextPrayer.time.isAfter(nowTime)) {
                val tomorrow = today.plusDays(1)
                val tomorrowSchedule = PrayerTimeCalculator.calculatePrayerTimes(
                    date = tomorrow,
                    latitude = settings.customLatitude,
                    longitude = settings.customLongitude,
                    timeZoneId = settings.customTimeZoneId,
                    settings = settings
                )
                nextPrayer = tomorrowSchedule.prayers.firstOrNull { it.type == PrayerType.FAJR }
                    ?: tomorrowSchedule.prayers.firstOrNull()
                isTomorrow = true
            }

            val validNextPrayer = nextPrayer ?: schedule.prayers.first()
            val targetDateForNext = if (isTomorrow) today.plusDays(1) else today
            val nextPrayerName = validNextPrayer.type.getDisplayName(isArabic, targetDateForNext.dayOfWeek == java.time.DayOfWeek.FRIDAY)
            val nextPrayerTimeStr = validNextPrayer.getFormattedTime(is24Hour = false, isArabic = isArabic)

            val currentDateTime = LocalDateTime.of(today, nowTime)
            val targetDateTime = if (isTomorrow) {
                LocalDateTime.of(today.plusDays(1), validNextPrayer.time)
            } else {
                LocalDateTime.of(today, validNextPrayer.time)
            }
            val duration = Duration.between(currentDateTime, targetDateTime)
            val totalSecs = if (duration.isNegative) 0L else duration.seconds
            val hours = totalSecs / 3600
            val mins = (totalSecs % 3600) / 60

            val countdownStr = if (isArabic) {
                "الصلاة القادمة: $nextPrayerName ($nextPrayerTimeStr) • متبقي ${hours}س ${mins}د"
            } else {
                "Next: $nextPrayerName ($nextPrayerTimeStr) • In ${hours}h ${mins}m"
            }

            val fajr = schedule.prayers.find { it.type == PrayerType.FAJR }
            val dhuhr = schedule.prayers.find { it.type == PrayerType.DHUHR }
            val asr = schedule.prayers.find { it.type == PrayerType.ASR }
            val maghrib = schedule.prayers.find { it.type == PrayerType.MAGHRIB }
            val isha = schedule.prayers.find { it.type == PrayerType.ISHA }

            for (widgetId in ids) {
                try {
                    val launchIntent = Intent(context, MainActivity::class.java).apply {
                        action = Intent.ACTION_MAIN
                        addCategory(Intent.CATEGORY_LAUNCHER)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                    }
                    val pendingIntent = PendingIntent.getActivity(
                        context,
                        widgetId + 2000,
                        launchIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    val refreshIntent = Intent(context, OmarFullScheduleWidget::class.java).apply {
                        action = OmarFullScheduleWidget.ACTION_REFRESH_WIDGET
                    }
                    val refreshPendingIntent = PendingIntent.getBroadcast(
                        context,
                        widgetId + 3000,
                        refreshIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    val views = RemoteViews(context.packageName, R.layout.widget_full_schedule)
                    views.setTextViewText(R.id.widget_city_name, "• $cityName")
                    views.setTextViewText(R.id.widget_hijri_date, hijriDateStr)
                    views.setTextViewText(R.id.widget_countdown_banner_text, countdownStr)

                    // Fill 5 prayers
                    val isFajrNext = (validNextPrayer.type == PrayerType.FAJR)
                    val isDhuhrNext = (validNextPrayer.type == PrayerType.DHUHR)
                    val isAsrNext = (validNextPrayer.type == PrayerType.ASR)
                    val isMaghribNext = (validNextPrayer.type == PrayerType.MAGHRIB)
                    val isIshaNext = (validNextPrayer.type == PrayerType.ISHA)

                    views.setTextViewText(R.id.widget_fajr_name, (if (isFajrNext) "● " else "") + if (isArabic) "الفجر" else "Fajr")
                    views.setTextViewText(R.id.widget_fajr_time, fajr?.getFormattedTime(false, isArabic) ?: "")

                    val isTodayFriday = today.dayOfWeek == java.time.DayOfWeek.FRIDAY
                    val dhuhrWidgetLabel = if (isTodayFriday) (if (isArabic) "الجمعة" else "Jumu'ah") else (if (isArabic) "الظهر" else "Dhuhr")
                    views.setTextViewText(R.id.widget_dhuhr_name, (if (isDhuhrNext) "● " else "") + dhuhrWidgetLabel)
                    views.setTextViewText(R.id.widget_dhuhr_time, dhuhr?.getFormattedTime(false, isArabic) ?: "")

                    views.setTextViewText(R.id.widget_asr_name, (if (isAsrNext) "● " else "") + if (isArabic) "العصر" else "Asr")
                    views.setTextViewText(R.id.widget_asr_time, asr?.getFormattedTime(false, isArabic) ?: "")

                    views.setTextViewText(R.id.widget_maghrib_name, (if (isMaghribNext) "● " else "") + if (isArabic) "المغرب" else "Maghrib")
                    views.setTextViewText(R.id.widget_maghrib_time, maghrib?.getFormattedTime(false, isArabic) ?: "")

                    views.setTextViewText(R.id.widget_isha_name, (if (isIshaNext) "● " else "") + if (isArabic) "العشاء" else "Isha")
                    views.setTextViewText(R.id.widget_isha_time, isha?.getFormattedTime(false, isArabic) ?: "")

                    // High-contrast highlighting for the upcoming prayer
                    val prayerList = listOf(
                        Triple(isFajrNext, R.id.widget_fajr_name, R.id.widget_fajr_time),
                        Triple(isDhuhrNext, R.id.widget_dhuhr_name, R.id.widget_dhuhr_time),
                        Triple(isAsrNext, R.id.widget_asr_name, R.id.widget_asr_time),
                        Triple(isMaghribNext, R.id.widget_maghrib_name, R.id.widget_maghrib_time),
                        Triple(isIshaNext, R.id.widget_isha_name, R.id.widget_isha_time)
                    )

                    for ((isActive, nameId, timeId) in prayerList) {
                        if (isActive) {
                            views.setTextColor(nameId, 0xFF7DD3FC.toInt()) // Luminous Sky Teal
                            views.setTextColor(timeId, 0xFFFFD700.toInt()) // Highlight Gold
                        } else {
                            views.setTextColor(nameId, 0xFFFFFFFF.toInt()) // Crisp White
                            views.setTextColor(timeId, 0xFFCBD5E1.toInt()) // Soft Slate
                        }
                    }

                    views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                    views.setOnClickPendingIntent(R.id.widget_next_banner, pendingIntent)
                    views.setOnClickPendingIntent(R.id.widget_prayers_row, pendingIntent)
                    views.setOnClickPendingIntent(R.id.widget_refresh_btn, refreshPendingIntent)

                    manager.updateAppWidget(widgetId, views)
                } catch (e: Throwable) {
                    Log.e(TAG, "Error updating single FullScheduleWidget ID: $widgetId", e)
                }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Error in updateFullScheduleWidgets", e)
        }
    }

    /**
     * Updates Daily Dhikr & Quran Ayah widget.
     */
    fun updateDailyDhikrWidgets(
        context: Context,
        appWidgetManager: AppWidgetManager? = null,
        appWidgetIds: IntArray? = null
    ) {
        try {
            val manager = appWidgetManager ?: AppWidgetManager.getInstance(context) ?: return
            val ids = appWidgetIds ?: manager.getAppWidgetIds(ComponentName(context, OmarDailyDhikrWidget::class.java)) ?: intArrayOf()
            if (ids.isEmpty()) return

            val settings = SettingsDataStore(context).loadSettings()
            val isArabic = settings.language == AppLanguage.ARABIC

            val prefs = context.getSharedPreferences(PREFS_DHIKR_WIDGET, Context.MODE_PRIVATE)
            val currentIndex = prefs.getInt(KEY_DHIKR_INDEX, 0)
            val items = HourlyDhikrDatabase.ITEMS
            val item = items.getOrElse(currentIndex % items.size) { items[0] }

            val categoryText = if (isArabic) item.titleAr else item.titleEn
            val mainText = if (isArabic) item.textAr else item.textEn
            val subText = if (isArabic) item.sourceAr else item.sourceEn

            for (widgetId in ids) {
                try {
                    val launchIntent = Intent(context, MainActivity::class.java).apply {
                        action = Intent.ACTION_MAIN
                        addCategory(Intent.CATEGORY_LAUNCHER)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                        putExtra("EXTRA_NAV_TAB", "AZKAR")
                    }
                    val pendingIntent = PendingIntent.getActivity(
                        context,
                        widgetId + 4000,
                        launchIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    val refreshIntent = Intent(context, OmarDailyDhikrWidget::class.java).apply {
                        action = OmarDailyDhikrWidget.ACTION_REFRESH_DHIKR
                    }
                    val refreshPendingIntent = PendingIntent.getBroadcast(
                        context,
                        widgetId + 5000,
                        refreshIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    val views = RemoteViews(context.packageName, R.layout.widget_daily_dhikr)
                    views.setTextViewText(R.id.widget_dhikr_category, categoryText)
                    views.setTextViewText(R.id.widget_dhikr_text, mainText)
                    views.setTextViewText(R.id.widget_dhikr_subtext, subText)
                    views.setTextViewText(
                        R.id.widget_dhikr_footer,
                        if (isArabic) "انقر لفتح الأذكار والقرآن 📖" else "Tap to open Azkar & Quran 📖"
                    )

                    views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                    views.setOnClickPendingIntent(R.id.widget_center, pendingIntent)
                    views.setOnClickPendingIntent(R.id.widget_dhikr_refresh, refreshPendingIntent)

                    manager.updateAppWidget(widgetId, views)
                } catch (e: Throwable) {
                    Log.e(TAG, "Error updating single DailyDhikrWidget ID: $widgetId", e)
                }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Error in updateDailyDhikrWidgets", e)
        }
    }

    fun cycleNextDailyDhikr(context: Context) {
        try {
            val prefs = context.getSharedPreferences(PREFS_DHIKR_WIDGET, Context.MODE_PRIVATE)
            val currentIndex = prefs.getInt(KEY_DHIKR_INDEX, 0)
            val nextIndex = (currentIndex + 1) % HourlyDhikrDatabase.ITEMS.size
            prefs.edit().putInt(KEY_DHIKR_INDEX, nextIndex).apply()
        } catch (e: Throwable) {
            Log.e(TAG, "Error in cycleNextDailyDhikr", e)
        }
    }

    /**
     * Updates interactive Tasbih counter widget.
     */
    fun updateTasbihWidgets(
        context: Context,
        appWidgetManager: AppWidgetManager? = null,
        appWidgetIds: IntArray? = null
    ) {
        try {
            val manager = appWidgetManager ?: AppWidgetManager.getInstance(context) ?: return
            val ids = appWidgetIds ?: manager.getAppWidgetIds(ComponentName(context, OmarTasbihWidget::class.java)) ?: intArrayOf()
            if (ids.isEmpty()) return

            val settings = SettingsDataStore(context).loadSettings()
            val isArabic = settings.language == AppLanguage.ARABIC

            val count = TasbihRepository.getCount(context)
            val target = TasbihRepository.getTarget(context)
            val phrase = if (isArabic) TasbihRepository.getCurrentPhraseAr(context) else TasbihRepository.getCurrentPhraseEn(context)

            for (widgetId in ids) {
                try {
                    val launchIntent = Intent(context, MainActivity::class.java).apply {
                        action = Intent.ACTION_MAIN
                        addCategory(Intent.CATEGORY_LAUNCHER)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                        putExtra("EXTRA_NAV_TAB", "TASBIH")
                    }
                    val launchPendingIntent = PendingIntent.getActivity(
                        context,
                        widgetId + 6000,
                        launchIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    val incIntent = Intent(context, OmarTasbihWidget::class.java).apply {
                        action = OmarTasbihWidget.ACTION_INCREMENT_TASBIH
                    }
                    val incPendingIntent = PendingIntent.getBroadcast(
                        context,
                        widgetId + 7000,
                        incIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    val resetIntent = Intent(context, OmarTasbihWidget::class.java).apply {
                        action = OmarTasbihWidget.ACTION_RESET_TASBIH
                    }
                    val resetPendingIntent = PendingIntent.getBroadcast(
                        context,
                        widgetId + 8000,
                        resetIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    val cycleIntent = Intent(context, OmarTasbihWidget::class.java).apply {
                        action = OmarTasbihWidget.ACTION_CYCLE_PHRASE
                    }
                    val cyclePendingIntent = PendingIntent.getBroadcast(
                        context,
                        widgetId + 9000,
                        cycleIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    val views = RemoteViews(context.packageName, R.layout.widget_tasbih)
                    views.setTextViewText(R.id.widget_tasbih_phrase, phrase)
                    views.setTextViewText(R.id.widget_tasbih_count, count.toString())
                    views.setTextViewText(
                        R.id.widget_tasbih_target,
                        if (isArabic) "الهدف: $target" else "Goal: $target"
                    )
                    views.setTextViewText(
                        R.id.widget_tasbih_footer,
                        if (isArabic) "انقر لفتح المسبحة الكاملة في التطبيق 📿" else "Tap to open full Tasbih in app 📿"
                    )

                    views.setOnClickPendingIntent(R.id.widget_root, launchPendingIntent)
                    views.setOnClickPendingIntent(R.id.widget_tasbih_phrase, launchPendingIntent)
                    views.setOnClickPendingIntent(R.id.widget_tasbih_increment, incPendingIntent)
                    views.setOnClickPendingIntent(R.id.widget_tasbih_reset, resetPendingIntent)
                    views.setOnClickPendingIntent(R.id.widget_tasbih_cycle, cyclePendingIntent)

                    manager.updateAppWidget(widgetId, views)
                } catch (e: Throwable) {
                    Log.e(TAG, "Error updating single TasbihWidget ID: $widgetId", e)
                }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Error in updateTasbihWidgets", e)
        }
    }

    /**
     * Updates Quran & Khatmah Progress Widget (Medina Mushaf current page, Surah, Juz, Progress Bar, and 1-tap open).
     */
    fun updateQuranKhatmahWidgets(
        context: Context,
        appWidgetManager: AppWidgetManager? = null,
        appWidgetIds: IntArray? = null
    ) {
        try {
            val manager = appWidgetManager ?: AppWidgetManager.getInstance(context) ?: return
            val ids = appWidgetIds ?: manager.getAppWidgetIds(ComponentName(context, OmarQuranKhatmahWidget::class.java)) ?: intArrayOf()
            if (ids.isEmpty()) return

            val settings = SettingsDataStore(context).loadSettings()
            val isArabic = settings.language == AppLanguage.ARABIC

            val bookmarkRepo = com.example.data.BookmarkRepository.getInstance(context)
            val savedPage = bookmarkRepo.getSavedMushafPage().coerceIn(1, 604)
            val percent = ((savedPage / 604f) * 100f).toInt().coerceIn(1, 100)
            val juzNum = ((savedPage - 1) / 20 + 1).coerceIn(1, 30)
            val surahForPage = com.example.ui.screens.MushafDatabase.SURAHS.lastOrNull { it.page <= savedPage }
                ?: com.example.ui.screens.MushafDatabase.SURAHS.first()

            val surahLabel = if (isArabic) {
                "سورة ${surahForPage.nameAr} • الجزء $juzNum"
            } else {
                "Surah ${surahForPage.nameEn} • Juz $juzNum"
            }
            val badgeLabel = if (isArabic) {
                "ص $savedPage من 604 ($percent%)"
            } else {
                "p.$savedPage/604 ($percent%)"
            }

            val verseSnippets = listOf(
                "﴿إِنَّ هَٰذَا الْقُرْآنَ يَهْدِي لِلَّتِي هِيَ أَقْوَمُ﴾",
                "﴿وَنُنَزِّلُ مِنَ الْقُرْآنِ مَا هُوَ شِفَاءٌ وَرَحْمَةٌ لِّلْمُؤْمِنِينَ﴾",
                "﴿كِتَابٌ أَنزَلْنَاهُ إِلَيْكَ مُبَارَكٌ لِّيَدَّبَّرُوا آيَاتِهِ﴾",
                "﴿وَرَتِّلِ الْقُرْآنَ تَرْتِيلًا﴾"
            )
            val verseToday = verseSnippets[savedPage % verseSnippets.size]

            val zoneId = try {
                java.time.ZoneId.of(settings.customTimeZoneId)
            } catch (_: Throwable) {
                java.time.ZoneId.systemDefault()
            }
            val todayKey = java.time.LocalDate.now(zoneId)
                .format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)
            val kPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "khatmah_prefs")
            val targetDays = kPrefs.getInt("target_days", 30).coerceAtLeast(1)
            val pagesPerDay = (604 / targetDays).coerceAtLeast(1)
            val syncDate = kPrefs.getString("daily_sync_date", "")
            val pagesReadToday = if (syncDate == todayKey) kPrefs.getInt("pages_read_today", 0).coerceAtLeast(0) else 0
            val remainingToday = (pagesPerDay - pagesReadToday).coerceAtLeast(0)

            val dailyStatusLabel = if (isArabic) {
                if (remainingToday == 0) "✓ أُتم ورد اليوم ($pagesReadToday/$pagesPerDay ص)"
                else "الورد: $pagesReadToday/$pagesPerDay ص • متبقي $remainingToday"
            } else {
                if (remainingToday == 0) "✓ Today's Wird done ($pagesReadToday/$pagesPerDay p)"
                else "Wird: $pagesReadToday/$pagesPerDay p • $remainingToday left"
            }
            val completeBtnLabel = if (isArabic) {
                if (remainingToday == 0) "✓ تم الإتمام" else "✓ إتمام الورد"
            } else {
                if (remainingToday == 0) "✓ Done" else "✓ Mark Done"
            }

            for (widgetId in ids) {
                try {
                    val launchIntent = Intent(context, MainActivity::class.java).apply {
                        action = Intent.ACTION_MAIN
                        addCategory(Intent.CATEGORY_LAUNCHER)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                        putExtra("EXTRA_NAV_TAB", "QURAN")
                        putExtra("EXTRA_MUSHAF_PAGE", savedPage)
                    }
                    val launchPendingIntent = PendingIntent.getActivity(
                        context,
                        widgetId + 9500,
                        launchIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    val completeWirdIntent = Intent(context, OmarQuranKhatmahWidget::class.java).apply {
                        action = OmarQuranKhatmahWidget.ACTION_COMPLETE_WIRD_TODAY
                    }
                    val completeWirdPendingIntent = PendingIntent.getBroadcast(
                        context,
                        widgetId + 9600,
                        completeWirdIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    val views = RemoteViews(context.packageName, R.layout.widget_quran_khatmah)
                    views.setTextViewText(
                        R.id.widget_khatmah_title,
                        if (isArabic) "📖 مؤذن عمر • المصحف والختمة" else "📖 Muezzin Omar • Quran & Khatmah"
                    )
                    views.setTextViewText(R.id.widget_khatmah_page_badge, badgeLabel)
                    views.setTextViewText(R.id.widget_khatmah_surah_info, surahLabel)
                    views.setTextViewText(R.id.widget_khatmah_verse, verseToday)
                    views.setProgressBar(R.id.widget_khatmah_progress, 604, savedPage, false)
                    views.setTextViewText(R.id.widget_khatmah_daily_status, dailyStatusLabel)
                    views.setTextViewText(R.id.btn_widget_khatmah_complete_wird, completeBtnLabel)
                    views.setTextViewText(
                        R.id.widget_khatmah_footer,
                        if (isArabic) "انقر لفتح مصحف المدينة عند صفحة $savedPage مباشرةً 📖"
                        else "Tap to resume Medina Mushaf at page $savedPage 📖"
                    )

                    views.setOnClickPendingIntent(R.id.widget_root, launchPendingIntent)
                    views.setOnClickPendingIntent(R.id.widget_center, launchPendingIntent)
                    views.setOnClickPendingIntent(R.id.widget_header, launchPendingIntent)
                    views.setOnClickPendingIntent(R.id.btn_widget_khatmah_complete_wird, completeWirdPendingIntent)

                    manager.updateAppWidget(widgetId, views)
                } catch (e: Throwable) {
                    Log.e(TAG, "Error updating single QuranKhatmahWidget ID: $widgetId", e)
                }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Error in updateQuranKhatmahWidgets", e)
        }
    }

    /**
     * Efficient Smart Adaptive Alarm:
     * Adjusts update frequency dynamically based on prayer proximity and screen state:
     * - If no widgets are on the home screen: cancels alarms and stops processing.
     * - If the device screen is OFF: does NOT schedule high-frequency wakeups (the DeviceUnlockReceiver
     *   refreshes the widget instantly as soon as the user turns on the screen).
     * - If the screen is ON (interactive):
     *     * > 60 min to prayer: updates every 10 minutes.
     *     * 15 - 60 min to prayer: updates every 5 minutes.
     *     * 5 - 15 min to prayer: updates every 2 minutes.
     *     * <= 5 min to prayer: updates every 1 minute.
     * Uses non-wakeup alarms (AlarmManager.RTC) to avoid draining battery when idle.
     */
    fun scheduleAdaptiveWidgetAlarm(context: Context) {
        try {
            if (!hasAnyActiveWidgets(context)) {
                cancelPendingWidgetAlarms(context)
                return
            }

            val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            val isScreenInteractive = powerManager?.isInteractive ?: true

            // If the screen is off, do not schedule aggressive battery-waking alarms.
            // DeviceUnlockReceiver will refresh the widget immediately when the screen is turned on.
            if (!isScreenInteractive) {
                return
            }

            val settings = SettingsDataStore(context).loadSettings()
            val zoneId = try { ZoneId.of(settings.customTimeZoneId) } catch (e: Throwable) { ZoneId.systemDefault() }
            val today = LocalDate.now(zoneId)
            val nowTime = LocalTime.now(zoneId)

            val schedule = PrayerTimeCalculator.calculatePrayerTimes(
                date = today,
                latitude = settings.customLatitude,
                longitude = settings.customLongitude,
                timeZoneId = settings.customTimeZoneId,
                settings = settings
            )

            var nextPrayer: PrayerTime? = schedule.prayers.find { it.isNext }
            var isTomorrow = false
            if (nextPrayer == null || !nextPrayer.time.isAfter(nowTime)) {
                val tomorrow = today.plusDays(1)
                val tomorrowSchedule = PrayerTimeCalculator.calculatePrayerTimes(
                    date = tomorrow,
                    latitude = settings.customLatitude,
                    longitude = settings.customLongitude,
                    timeZoneId = settings.customTimeZoneId,
                    settings = settings
                )
                nextPrayer = tomorrowSchedule.prayers.firstOrNull { it.type == PrayerType.FAJR }
                    ?: tomorrowSchedule.prayers.firstOrNull()
                isTomorrow = true
            }

            val validNext = nextPrayer ?: schedule.prayers.first()
            val currentDateTime = LocalDateTime.of(today, nowTime)
            val targetDateTime = if (isTomorrow) {
                LocalDateTime.of(today.plusDays(1), validNext.time)
            } else {
                LocalDateTime.of(today, validNext.time)
            }
            val remainingMinutes = Duration.between(currentDateTime, targetDateTime).toMinutes().coerceAtLeast(0)

            // Smart adaptive interval based on prayer proximity
            val intervalMs = when {
                remainingMinutes > 60 -> 10 * 60 * 1000L // 10 minutes when far away
                remainingMinutes > 15 -> 5 * 60 * 1000L  // 5 minutes when approaching
                remainingMinutes > 5  -> 2 * 60 * 1000L  // 2 minutes when close
                else -> 60 * 1000L                       // 1 minute when within 5 minutes
            }

            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val triggerMillis = System.currentTimeMillis() + intervalMs

            val intent = Intent(context, OmarNextPrayerWidget::class.java).apply {
                action = OmarNextPrayerWidget.ACTION_REFRESH_WIDGET
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_ADAPTIVE_ALARM,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Use non-wakeup alarm so the device can enter deep sleep when screen turns off
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC, triggerMillis, pendingIntent)
            } else {
                alarmManager.set(AlarmManager.RTC, triggerMillis, pendingIntent)
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Error in scheduleAdaptiveWidgetAlarm", e)
        }
    }

    /**
     * Backward-compatible alias for scheduleAdaptiveWidgetAlarm.
     */
    fun scheduleMinuteUpdateAlarm(context: Context) {
        scheduleAdaptiveWidgetAlarm(context)
    }

    /**
     * Schedules an alarm to fire exactly at the next prayer's time (Adhan transition).
     * Uses AlarmManager.RTC_WAKEUP so that the prayer state and notification transition right on time.
     */
    fun scheduleNextPrayerWidgetAlarm(context: Context) {
        try {
            if (!hasAnyActiveWidgets(context)) return

            val settings = SettingsDataStore(context).loadSettings()
            val zoneId = try { ZoneId.of(settings.customTimeZoneId) } catch (e: Throwable) { ZoneId.systemDefault() }
            val today = LocalDate.now(zoneId)
            val schedule = PrayerTimeCalculator.calculatePrayerTimes(
                date = today,
                latitude = settings.customLatitude,
                longitude = settings.customLongitude,
                timeZoneId = settings.customTimeZoneId,
                settings = settings
            )

            var nextPrayer = schedule.prayers.find { it.isNext }
            var prayerDate = today
            if (nextPrayer == null) {
                val tomorrow = today.plusDays(1)
                val tomorrowSchedule = PrayerTimeCalculator.calculatePrayerTimes(
                    date = tomorrow,
                    latitude = settings.customLatitude,
                    longitude = settings.customLongitude,
                    timeZoneId = settings.customTimeZoneId,
                    settings = settings
                )
                nextPrayer = tomorrowSchedule.prayers.firstOrNull { it.type == PrayerType.FAJR }
                    ?: tomorrowSchedule.prayers.firstOrNull()
                prayerDate = tomorrow
            }

            if (nextPrayer == null) return

            val prayerDateTime = LocalDateTime.of(prayerDate, nextPrayer.time)
            val triggerMillis = prayerDateTime.atZone(zoneId).toInstant().toEpochMilli()

            if (triggerMillis <= System.currentTimeMillis()) return

            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(context, OmarNextPrayerWidget::class.java).apply {
                action = OmarNextPrayerWidget.ACTION_REFRESH_WIDGET
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_PRAYER_EXACT_ALARM,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
                    } else {
                        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
                    }
                } else {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
                }
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Error in scheduleNextPrayerWidgetAlarm", e)
        }
    }

    /**
     * Cancels pending widget refresh alarms when no widgets are active.
     */
    fun cancelPendingWidgetAlarms(context: Context) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

            val adaptiveIntent = Intent(context, OmarNextPrayerWidget::class.java).apply {
                action = OmarNextPrayerWidget.ACTION_REFRESH_WIDGET
            }
            val adaptivePending = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_ADAPTIVE_ALARM,
                adaptiveIntent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            adaptivePending?.let {
                alarmManager.cancel(it)
                it.cancel()
            }

            val prayerIntent = Intent(context, OmarNextPrayerWidget::class.java).apply {
                action = OmarNextPrayerWidget.ACTION_REFRESH_WIDGET
            }
            val prayerPending = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_PRAYER_EXACT_ALARM,
                prayerIntent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            prayerPending?.let {
                alarmManager.cancel(it)
                it.cancel()
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Error cancelling widget alarms", e)
        }
    }

    /**
     * Requests the Android Launcher to pin a specific widget onto the user's Home Screen
     * and immediately triggers a fresh data update for all active widgets.
     */
    fun requestPinWidget(context: Context, widgetClass: Class<*>, isArabic: Boolean = true) {
        try {
            updateAllWidgets(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val myProvider = ComponentName(context, widgetClass)
                if (appWidgetManager != null && appWidgetManager.isRequestPinAppWidgetSupported) {
                    val pinIntent = Intent(context, widgetClass).apply {
                        action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    }
                    val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                    } else {
                        PendingIntent.FLAG_UPDATE_CURRENT
                    }
                    val pinnedCallback = PendingIntent.getBroadcast(
                        context,
                        widgetClass.name.hashCode(),
                        pinIntent,
                        flags
                    )
                    val requested = appWidgetManager.requestPinAppWidget(myProvider, null, pinnedCallback)
                    if (requested) {
                        android.widget.Toast.makeText(
                            context,
                            if (isArabic) "اضغط «إضافة» في النافذة المنبثقة لتثبيت الويدجت على شاشتك الرئيسية 📱✨" else "Tap 'Add' in the system dialog to pin the widget 📱✨",
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                    } else {
                        android.widget.Toast.makeText(
                            context,
                            if (isArabic) "تم تحديث الويدجت! يمكنك أيضاً إضافته بالضغط المطول على الشاشة الرئيسية 📱" else "Widget refreshed! You can also long-press the home screen to add it 📱",
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                    }
                } else {
                    android.widget.Toast.makeText(
                        context,
                        if (isArabic) "تم تحديث بيانات الويدجت! لإضافته اضغط مطولاً على شاشة هاتفك الرئيسية واختر ويدجت مؤذن عمر 📱" else "Widgets updated! Long-press your home screen to add Muezzin Omar widgets 📱",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Error in requestPinWidget", e)
            android.widget.Toast.makeText(
                context,
                if (isArabic) "تم تنشيط الويدجت بنجاح، يمكنك سحبه من قائمة الويدجت في هاتفك 📱" else "Widget activated! Add it from your launcher's widget menu 📱",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }
}
