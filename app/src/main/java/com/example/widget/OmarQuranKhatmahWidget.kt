package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle

class OmarQuranKhatmahWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        OmarWidgetUpdater.updateQuranKhatmahWidgets(context, appWidgetManager, appWidgetIds)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        OmarWidgetUpdater.updateQuranKhatmahWidgets(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        if (!OmarWidgetUpdater.hasAnyActiveWidgets(context)) {
            OmarWidgetUpdater.cancelPendingWidgetAlarms(context)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle?
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        OmarWidgetUpdater.updateQuranKhatmahWidgets(context, appWidgetManager, intArrayOf(appWidgetId))
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return

        if (action == ACTION_COMPLETE_WIRD_TODAY) {
            markDailyWirdCompleted(context)
            return
        }

        val appWidgetManager = AppWidgetManager.getInstance(context) ?: return
        val component = ComponentName(context, OmarQuranKhatmahWidget::class.java)
        val ids = intent.getIntArrayExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS)
            ?: appWidgetManager.getAppWidgetIds(component) ?: intArrayOf()

        if (ids.isEmpty()) return

        when (action) {
            ACTION_REFRESH_KHATMAH,
            AppWidgetManager.ACTION_APPWIDGET_UPDATE,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                OmarWidgetUpdater.updateQuranKhatmahWidgets(context, appWidgetManager, ids)
            }
        }
    }

    companion object {
        const val ACTION_REFRESH_KHATMAH = "com.aistudio.omar.ACTION_REFRESH_KHATMAH"
        const val ACTION_COMPLETE_WIRD_TODAY = "com.aistudio.omar.ACTION_COMPLETE_WIRD_TODAY"

        fun markDailyWirdCompleted(context: Context) {
            try {
                val appContext = context.applicationContext
                val settings = com.example.data.SettingsDataStore(appContext).loadSettings()
                val isArabic = settings.language == com.example.model.AppLanguage.ARABIC
                val zoneId = try {
                    java.time.ZoneId.of(settings.customTimeZoneId)
                } catch (_: Throwable) {
                    java.time.ZoneId.systemDefault()
                }
                val todayKey = java.time.LocalDate.now(zoneId)
                    .format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)

                val kPrefs = com.example.util.DirectBootStorage.getSharedPreferences(appContext, "khatmah_prefs")
                val targetDays = kPrefs.getInt("target_days", 30).coerceAtLeast(1)
                val pagesPerDay = (604 / targetDays).coerceAtLeast(1)
                val savedDate = kPrefs.getString("daily_sync_date", "")
                val bookmarkRepo = com.example.data.BookmarkRepository.getInstance(appContext)
                val currentPage = kPrefs.getInt("current_page", bookmarkRepo.getSavedMushafPage()).coerceIn(1, 604)
                val dailyStart = if (savedDate == todayKey) {
                    kPrefs.getInt("daily_start_page", currentPage)
                } else {
                    currentPage
                }
                val existingRead = if (savedDate == todayKey) kPrefs.getInt("pages_read_today", 0) else 0
                val remaining = (pagesPerDay - existingRead).coerceAtLeast(0)
                val newPage = if (remaining > 0) (currentPage + remaining).coerceAtMost(604) else currentPage
                val updatedReadToday = maxOf(existingRead, pagesPerDay)

                val editor = kPrefs.edit()
                    .putInt("current_page", newPage)
                    .putString("daily_sync_date", todayKey)
                    .putInt("daily_start_page", dailyStart)
                    .putInt("pages_read_today", updatedReadToday)
                    .putLong("last_auto_sync_ms", System.currentTimeMillis())

                val lastStreakDate = kPrefs.getString("last_streak_date", "")
                if (lastStreakDate != todayKey) {
                    val currentStreak = kPrefs.getInt("streak_days", 0)
                    editor.putInt("streak_days", currentStreak + 1)
                    editor.putString("last_streak_date", todayKey)
                }
                editor.apply()

                com.example.util.DirectBootStorage.getSharedPreferences(appContext, "omar_khatmah").edit()
                    .putInt("current_page", newPage)
                    .apply()

                bookmarkRepo.saveMushafPagePosition(newPage, syncKhatmah = false)

                com.example.util.DirectBootStorage.getSharedPreferences(appContext, "worship_tracker_prefs")
                    .edit()
                    .putBoolean("${todayKey}_quran", true)
                    .apply()

                val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager
                nm?.cancel(com.example.service.QuranReminderWorker.NOTIFICATION_ID)

                OmarWidgetUpdater.updateQuranKhatmahWidgets(appContext)

                val msg = if (isArabic) {
                    "تقبل الله! تم تسجيل إتمام ورد اليوم (ص $newPage) ✓"
                } else {
                    "Daily Wird marked complete (p.$newPage) ✓"
                }
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    android.widget.Toast.makeText(appContext, msg, android.widget.Toast.LENGTH_SHORT).show()
                }
            } catch (e: Throwable) {
                android.util.Log.e("OmarKhatmahWidget", "Failed to mark daily Wird completed", e)
            }
        }
    }
}
