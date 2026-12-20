package com.example.service

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import com.example.MainActivity
import com.example.calculator.PrayerTimeCalculator
import com.example.data.SettingsDataStore
import com.example.model.AppLanguage
import com.example.model.PrayerType
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Android Quick Settings Tile #1: 1-Tap Mosque Silent Mode Toggle.
 */
class MosqueSilentTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        refreshTile()
    }

    override fun onClick() {
        super.onClick()
        val isActive = PrayerAlarmReceiver.isSilentModeActiveNow(applicationContext)
        val settings = SettingsDataStore(applicationContext).loadSettings()
        val isArabic = settings.language == AppLanguage.ARABIC
        val action = if (isActive) {
            "com.aistudio.omar.ACTION_RESTORE_RINGER"
        } else {
            "com.aistudio.omar.ACTION_START_SILENT_MODE"
        }
        try {
            val intent = Intent(applicationContext, PrayerAlarmReceiver::class.java).apply {
                this.action = action
                putExtra("EXTRA_SILENT_DURATION_MINS", settings.prayerSilentDurationMinutes.coerceIn(10, 60))
            }
            sendBroadcast(intent)
            Toast.makeText(
                applicationContext,
                if (isActive) {
                    if (isArabic) "تم إلغاء وضع المسجد الصامت" else "Mosque Silent Mode disabled"
                } else {
                    if (isArabic) "تم تفعيل وضع المسجد الصامت 🕌" else "Mosque Silent Mode enabled 🕌"
                },
                Toast.LENGTH_SHORT
            ).show()
        } catch (_: Throwable) {}
        refreshTile(overrideActive = !isActive)
    }

    private fun refreshTile(overrideActive: Boolean? = null) {
        val tile = qsTile ?: return
        val settings = SettingsDataStore(applicationContext).loadSettings()
        val isArabic = settings.language == AppLanguage.ARABIC
        val active = overrideActive ?: PrayerAlarmReceiver.isSilentModeActiveNow(applicationContext)
        tile.label = if (isArabic) "وضع المسجد" else "Mosque Mode"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = if (active) {
                if (isArabic) "صامت نشط ✓" else "Silent ON ✓"
            } else {
                if (isArabic) "اضغط للصمت" else "Tap to silence"
            }
        }
        tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }
}

/**
 * Android Quick Settings Tile #2: 1-Tap Show/Hide Floating Overlay Window.
 */
class FloatingOverlayTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        refreshTile()
    }

    override fun onClick() {
        super.onClick()
        val store = SettingsDataStore(applicationContext)
        val settings = store.loadSettings()
        val isArabic = settings.language == AppLanguage.ARABIC

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(applicationContext)) {
            Toast.makeText(
                applicationContext,
                if (isArabic) "يرجى منح إذن الظهور فوق التطبيقات أولاً" else "Please grant Overlay permission first",
                Toast.LENGTH_LONG
            ).show()
            try {
                val permIntent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    android.net.Uri.parse("package:$packageName")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    val pi = PendingIntent.getActivity(this, 102, permIntent, PendingIntent.FLAG_IMMUTABLE)
                    startActivityAndCollapse(pi)
                } else {
                    @Suppress("DEPRECATION")
                    startActivityAndCollapse(permIntent)
                }
            } catch (_: Throwable) {}
            return
        }

        val nextEnabled = !settings.isFloatingOverlayServiceEnabled
        store.saveSettings(settings.copy(isFloatingOverlayServiceEnabled = nextEnabled))
        val svcIntent = Intent(applicationContext, PersistentFloatingOverlayService::class.java)
        try {
            if (nextEnabled) {
                androidx.core.content.ContextCompat.startForegroundService(applicationContext, svcIntent)
            } else {
                applicationContext.stopService(svcIntent)
            }
        } catch (_: Throwable) {}
        refreshTile(overrideEnabled = nextEnabled)
    }

    private fun refreshTile(overrideEnabled: Boolean? = null) {
        val tile = qsTile ?: return
        val settings = SettingsDataStore(applicationContext).loadSettings()
        val isArabic = settings.language == AppLanguage.ARABIC
        val active = overrideEnabled ?: settings.isFloatingOverlayServiceEnabled
        tile.label = if (isArabic) "النافذة العائمة" else "Omar Overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = if (active) {
                if (isArabic) "مفعّلة الآن" else "Visible"
            } else {
                if (isArabic) "مخفية" else "Hidden"
            }
        }
        tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }
}

/**
 * Android Quick Settings Tile #3: Live Next Prayer Name, Time & Countdown directly in Quick Settings Shade.
 */
class NextPrayerTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        refreshTile()
    }

    override fun onClick() {
        super.onClick()
        refreshTile()
        try {
            val openIntent = Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val pi = PendingIntent.getActivity(this, 103, openIntent, PendingIntent.FLAG_IMMUTABLE)
                startActivityAndCollapse(pi)
            } else {
                @Suppress("DEPRECATION")
                startActivityAndCollapse(openIntent)
            }
        } catch (_: Throwable) {}
    }

    private fun refreshTile() {
        val tile = qsTile ?: return
        try {
            val settings = SettingsDataStore(applicationContext).loadSettings()
            val isArabic = settings.language == AppLanguage.ARABIC
            val zoneId = NotificationOrchestrator.resolveZoneId(settings)
            val today = LocalDate.now(zoneId)
            val nowTime = LocalTime.now(zoneId)
            val isFriday = today.dayOfWeek == java.time.DayOfWeek.FRIDAY

            val schedule = PrayerTimeCalculator.calculatePrayerTimes(
                date = today,
                latitude = settings.customLatitude,
                longitude = settings.customLongitude,
                timeZoneId = settings.customTimeZoneId,
                settings = settings
            )
            val obligatory = schedule.prayers.filter { it.type != PrayerType.SUNRISE }
            val nextPrayer = obligatory.firstOrNull { it.time.isAfter(nowTime) } ?: obligatory.firstOrNull()

            if (nextPrayer != null) {
                val name = nextPrayer.type.getDisplayName(isArabic, isFriday)
                val timeStr = nextPrayer.time.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.US))
                val dur = Duration.between(nowTime, nextPrayer.time)
                val secs = if (dur.isNegative) dur.seconds + 86400L else dur.seconds
                val h = secs / 3600L
                val m = (secs % 3600L) / 60L
                val remText = if (isArabic) {
                    if (h > 0) "بعد ${h}س ${m}د" else "بعد ${m} دقيقة"
                } else {
                    if (h > 0) "in ${h}h ${m}m" else "in ${m}m"
                }

                tile.label = "$name • $timeStr"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = remText
                }
                tile.state = Tile.STATE_ACTIVE
            } else {
                tile.label = if (isArabic) "الصلاة القادمة" else "Next Prayer"
                tile.state = Tile.STATE_INACTIVE
            }
        } catch (_: Throwable) {
            tile.label = "الصلاة القادمة"
            tile.state = Tile.STATE_INACTIVE
        }
        tile.updateTile()
    }
}
