package com.example.service

import android.content.Context
import android.os.PowerManager

/**
 * Static process-level WakeLock manager that prevents Android Linux kernel from freezing
 * the application process or putting CPU into sleep mode during background Azan and prayer alerts.
 */
object PrayerWakeLockManager {

    private var partialWakeLock: PowerManager.WakeLock? = null
    private var screenWakeLock: PowerManager.WakeLock? = null
    @Volatile
    private var cpuWakeLockExpiresAtMs: Long = 0L

    @Synchronized
    fun acquireCpuWakeLock(context: Context, timeoutMs: Long = 300_000L) { // 5 minutes safe auto-release
        try {
            val now = System.currentTimeMillis()
            val requestedExpiry = now + timeoutMs
            // Never shorten an already-active longer WakeLock (e.g., 30-45 min Tawashih window)
            if (partialWakeLock?.isHeld == true && cpuWakeLockExpiresAtMs > requestedExpiry) {
                return
            }
            val pm = context.applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
            if (partialWakeLock == null) {
                partialWakeLock = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "omar:GlobalPrayerCpuWakeLock")?.apply {
                    setReferenceCounted(false)
                }
            }
            partialWakeLock?.acquire(timeoutMs)
            cpuWakeLockExpiresAtMs = requestedExpiry
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    @Synchronized
    fun acquireScreenWakeLock(context: Context, timeoutMs: Long = 180_000L) { // 3 minutes bright screen
        try {
            val pm = context.applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
            if (screenWakeLock == null) {
                @Suppress("DEPRECATION")
                screenWakeLock = pm?.newWakeLock(
                    PowerManager.SCREEN_BRIGHT_WAKE_LOCK or
                        PowerManager.ACQUIRE_CAUSES_WAKEUP or
                        PowerManager.ON_AFTER_RELEASE,
                    "omar:GlobalPrayerScreenWakeLock"
                )?.apply {
                    setReferenceCounted(false)
                }
            }
            screenWakeLock?.acquire(timeoutMs)
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    @Synchronized
    fun releaseAll() {
        cpuWakeLockExpiresAtMs = 0L
        try {
            if (partialWakeLock?.isHeld == true) {
                partialWakeLock?.release()
            }
        } catch (_: Throwable) {}
        try {
            if (screenWakeLock?.isHeld == true) {
                screenWakeLock?.release()
            }
        } catch (_: Throwable) {}
    }
}
