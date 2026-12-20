package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle

class OmarDailyDhikrWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        OmarWidgetUpdater.updateDailyDhikrWidgets(context, appWidgetManager, appWidgetIds)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        OmarWidgetUpdater.updateDailyDhikrWidgets(context)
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
        OmarWidgetUpdater.updateDailyDhikrWidgets(context, appWidgetManager, intArrayOf(appWidgetId))
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        val appWidgetManager = AppWidgetManager.getInstance(context) ?: return
        val component = ComponentName(context, OmarDailyDhikrWidget::class.java)
        val ids = intent.getIntArrayExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS)
            ?: appWidgetManager.getAppWidgetIds(component) ?: intArrayOf()

        if (ids.isEmpty()) return

        when (action) {
            ACTION_REFRESH_DHIKR -> {
                OmarWidgetUpdater.cycleNextDailyDhikr(context)
                OmarWidgetUpdater.updateDailyDhikrWidgets(context, appWidgetManager, ids)
            }
            AppWidgetManager.ACTION_APPWIDGET_UPDATE,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                OmarWidgetUpdater.updateDailyDhikrWidgets(context, appWidgetManager, ids)
            }
        }
    }

    companion object {
        const val ACTION_REFRESH_DHIKR = "com.aistudio.omar.ACTION_REFRESH_DHIKR"
    }
}
