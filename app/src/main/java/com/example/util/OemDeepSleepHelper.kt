package com.example.util

import android.app.AlarmManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast

/**
 * Helper for verifying and launching OEM-specific Deep Sleep / Doze exemptions,
 * with first-class support for Infinix (XOS / Phone Master / Power Marathon),
 * Tecno, Itel, Xiaomi, Samsung, Huawei, Oppo, Vivo, and Realme.
 */
object OemDeepSleepHelper {

    private const val PREFS_NAME = "omar_deep_sleep_checklist_prefs"
    private const val KEY_RECENTS_LOCKED_CONFIRMED = "recents_locked_confirmed"
    private const val KEY_AUTOSTART_CONFIRMED = "autostart_confirmed"
    private const val KEY_BANNER_DISMISSED_TEMP = "banner_dismissed_session"

    fun isInfinixOrTranssionDevice(): Boolean {
        val brand = "${Build.MANUFACTURER} ${Build.BRAND} ${Build.DISPLAY}".lowercase()
        return brand.contains("infinix") ||
            brand.contains("tecno") ||
            brand.contains("itel") ||
            brand.contains("transsion") ||
            brand.contains("xos") ||
            brand.contains("hios")
    }

    fun getDeviceBrandLabel(isArabic: Boolean): String {
        return if (isInfinixOrTranssionDevice()) {
            if (isArabic) "هاتف Infinix / نظام XOS" else "Infinix / XOS Device"
        } else {
            val brand = Build.BRAND.replaceFirstChar { it.uppercase() }
            if (isArabic) "هاتف $brand" else "$brand Device"
        }
    }

    fun isBatteryUnrestricted(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            pm?.isIgnoringBatteryOptimizations(context.packageName) == true
        } else {
            true
        }
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            try {
                am?.canScheduleExactAlarms() == true
            } catch (_: Throwable) {
                false
            }
        } else {
            true
        }
    }

    fun canDrawOverlays(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                Settings.canDrawOverlays(context)
            } catch (_: Throwable) {
                true
            }
        } else {
            true
        }
    }

    fun isRecentsLockConfirmed(context: Context): Boolean {
        return DirectBootStorage.getSharedPreferences(context, PREFS_NAME)
            .getBoolean(KEY_RECENTS_LOCKED_CONFIRMED, false)
    }

    fun setRecentsLockConfirmed(context: Context, confirmed: Boolean) {
        DirectBootStorage.getSharedPreferences(context, PREFS_NAME)
            .edit()
            .putBoolean(KEY_RECENTS_LOCKED_CONFIRMED, confirmed)
            .apply()
    }

    fun isAutoStartConfirmed(context: Context): Boolean {
        return DirectBootStorage.getSharedPreferences(context, PREFS_NAME)
            .getBoolean(KEY_AUTOSTART_CONFIRMED, false)
    }

    fun setAutoStartConfirmed(context: Context, confirmed: Boolean) {
        DirectBootStorage.getSharedPreferences(context, PREFS_NAME)
            .edit()
            .putBoolean(KEY_AUTOSTART_CONFIRMED, confirmed)
            .apply()
    }

    fun areAllFourPointsCompleted(context: Context): Boolean {
        return isRecentsLockConfirmed(context) &&
            isBatteryUnrestricted(context) &&
            isAutoStartConfirmed(context) &&
            canScheduleExactAlarms(context)
    }

    fun requestUnrestrictedBattery(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                return
            } catch (_: Throwable) {}
        }
        openAppDetailsSettings(context)
    }

    fun requestExactAlarmPermission(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                val intent = Intent(
                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                return
            } catch (_: Throwable) {}
        }
        openAppDetailsSettings(context)
    }

    fun requestOverlayPermission(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                return
            } catch (_: Throwable) {}
        }
        openAppDetailsSettings(context)
    }

    /**
     * Attempts to launch Infinix Phone Master / XOS Auto-Start / Power Marathon settings,
     * or other OEM Auto-Start managers, falling back cleanly to App Info settings.
     */
    fun openOemAutoStartOrPhoneMaster(context: Context, isArabic: Boolean = true) {
        val candidateComponents = listOf(
            // Infinix / Tecno / Itel (Transsion Phone Master & Mobile Butler)
            ComponentName("com.transsion.phonemaster", "com.cyin.himgr.autostart.AutoStartActivity"),
            ComponentName("com.transsion.phonemaster", "com.cyin.himgr.applicationmanager.view.activities.AutoStartActivity"),
            ComponentName("com.transsion.phonemaster", "com.cyin.himgr.main.MainActivity"),
            ComponentName("com.transsion.mobilebutler", "com.transsion.mobilebutler.AutoStartActivity"),
            // Xiaomi MIUI / HyperOS
            ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"),
            // Samsung Device Care
            ComponentName("com.samsung.android.lool", "com.samsung.android.sm.ui.battery.BatteryActivity"),
            // Huawei
            ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"),
            // Oppo / Realme ColorOS
            ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"),
            // Vivo
            ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity")
        )

        for (component in candidateComponents) {
            try {
                val intent = Intent().apply {
                    this.component = component
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (context.packageManager.resolveActivity(intent, 0) != null) {
                    context.startActivity(intent)
                    return
                }
            } catch (_: Throwable) {}
        }

        // Try launching Infinix Phone Master package directly if installed
        val oemPackages = listOf(
            "com.transsion.phonemaster",
            "com.transsion.mobilebutler",
            "com.miui.securitycenter",
            "com.huawei.systemmanager",
            "com.coloros.safecenter"
        )
        for (pkg in oemPackages) {
            try {
                val launchIntent = context.packageManager.getLaunchIntentForPackage(pkg)
                if (launchIntent != null) {
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(launchIntent)
                    Toast.makeText(
                        context,
                        if (isArabic) "تم فتح مدير الهاتف • فعّل (التشغيل التلقائي) لتطبيق مؤذن عمر واستثنه من ماراثون الطاقة"
                        else "Opened Phone Manager • Enable Auto-Start for Muezzin Omar app",
                        Toast.LENGTH_LONG
                    ).show()
                    return
                }
            } catch (_: Throwable) {}
        }

        openAppDetailsSettings(context)
        Toast.makeText(
            context,
            if (isArabic) "من صفحة معلومات التطبيق: ادخل إلى (البطارية) واختر (غير مقيد) وفعّل التشغيل بالخلفية"
            else "From App Info: Open Battery and select Unrestricted",
            Toast.LENGTH_LONG
        ).show()
    }

    fun openAppDetailsSettings(context: Context) {
        try {
            val intent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Throwable) {}
    }
}
