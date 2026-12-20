package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.util.DailyDuaReminderManager

/**
 * Fires once per day to show the daily Dua notification and renew tomorrow's schedule.
 */
class DailyDuaReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        if (intent.action != DailyDuaReminderManager.ACTION_DAILY_DUA_REMINDER) return

        try {
            DailyDuaReminderManager.showDailyDuaNotificationIfDueToday(context)
        } finally {
            DailyDuaReminderManager.scheduleDailyNotification(context)
        }
    }
}
