package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.glance.appwidget.updateAll
import com.example.ui.widgets.PrayerWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class OmarNextPrayerWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        OmarWidgetUpdater.updateNextPrayerWidgets(context, appWidgetManager, appWidgetIds)
        OmarWidgetUpdater.scheduleAdaptiveWidgetAlarm(context)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        OmarWidgetUpdater.updateAllWidgets(context)
        OmarWidgetUpdater.scheduleAdaptiveWidgetAlarm(context)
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
        OmarWidgetUpdater.updateNextPrayerWidgets(context, appWidgetManager, intArrayOf(appWidgetId))
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        val appWidgetManager = AppWidgetManager.getInstance(context) ?: return
        val component = ComponentName(context, OmarNextPrayerWidget::class.java)
        val ids = intent.getIntArrayExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS)
            ?: appWidgetManager.getAppWidgetIds(component) ?: intArrayOf()

        if (action == ACTION_REFRESH_WIDGET) {
            // Adaptive tick or manual refresh: update both Next Prayer and Full Schedule widgets
            if (ids.isNotEmpty()) {
                OmarWidgetUpdater.updateNextPrayerWidgets(context, appWidgetManager, ids)
            }
            val scheduleComponent = ComponentName(context, OmarFullScheduleWidget::class.java)
            val scheduleIds = appWidgetManager.getAppWidgetIds(scheduleComponent) ?: intArrayOf()
            if (scheduleIds.isNotEmpty()) {
                OmarWidgetUpdater.updateFullScheduleWidgets(context, appWidgetManager, scheduleIds)
            }
            // Also update Glance prayer widget
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    PrayerWidget().updateAll(context)
                } catch (_: Throwable) {}
            }
            // Keep adaptive cycle going efficiently without wakeups
            OmarWidgetUpdater.scheduleAdaptiveWidgetAlarm(context)
        } else if (action == AppWidgetManager.ACTION_APPWIDGET_UPDATE ||
            action == Intent.ACTION_TIME_TICK ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            if (ids.isNotEmpty()) {
                OmarWidgetUpdater.updateNextPrayerWidgets(context, appWidgetManager, ids)
            }
            OmarWidgetUpdater.scheduleAdaptiveWidgetAlarm(context)
        }
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.aistudio.omar.ACTION_REFRESH_NEXT_PRAYER"
    }
}
