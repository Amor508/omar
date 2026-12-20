package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.example.data.TasbihRepository

class OmarTasbihWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        OmarWidgetUpdater.updateTasbihWidgets(context, appWidgetManager, appWidgetIds)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        OmarWidgetUpdater.updateTasbihWidgets(context)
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
        OmarWidgetUpdater.updateTasbihWidgets(context, appWidgetManager, intArrayOf(appWidgetId))
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        val appWidgetManager = AppWidgetManager.getInstance(context) ?: return
        val component = ComponentName(context, OmarTasbihWidget::class.java)
        val ids = intent.getIntArrayExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS)
            ?: appWidgetManager.getAppWidgetIds(component) ?: intArrayOf()

        when (action) {
            ACTION_INCREMENT_TASBIH -> {
                TasbihRepository.increment(context, vibrate = true)
                if (ids.isNotEmpty()) {
                    OmarWidgetUpdater.updateTasbihWidgets(context, appWidgetManager, ids)
                }
            }
            ACTION_RESET_TASBIH -> {
                TasbihRepository.reset(context)
                if (ids.isNotEmpty()) {
                    OmarWidgetUpdater.updateTasbihWidgets(context, appWidgetManager, ids)
                }
            }
            ACTION_CYCLE_PHRASE -> {
                TasbihRepository.cyclePhrase(context)
                if (ids.isNotEmpty()) {
                    OmarWidgetUpdater.updateTasbihWidgets(context, appWidgetManager, ids)
                }
            }
            AppWidgetManager.ACTION_APPWIDGET_UPDATE,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                if (ids.isNotEmpty()) {
                    OmarWidgetUpdater.updateTasbihWidgets(context, appWidgetManager, ids)
                }
            }
        }
    }

    companion object {
        const val ACTION_INCREMENT_TASBIH = "com.aistudio.omar.ACTION_INCREMENT_TASBIH"
        const val ACTION_RESET_TASBIH = "com.aistudio.omar.ACTION_RESET_TASBIH"
        const val ACTION_CYCLE_PHRASE = "com.aistudio.omar.ACTION_CYCLE_PHRASE"
    }
}
