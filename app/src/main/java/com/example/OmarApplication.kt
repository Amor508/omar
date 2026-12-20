package com.example

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.util.Log
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.data.SettingsDataStore
import com.example.util.DirectBootStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OmarApplication : Application(), ImageLoaderFactory {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        installCrashRecorder()
        // Sync CE prefs -> Device Protected Storage & pre-warm settings asynchronously on IO
        appScope.launch {
            runCatching {
                DirectBootStorage.syncOnAppStartOrBoot(applicationContext)
                SettingsDataStore(applicationContext).loadSettings()
            }
        }
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .bitmapConfig(Bitmap.Config.RGB_565)
            .allowRgb565(true)
            .allowHardware(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            .respectCacheHeaders(false)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.18)
                    .strongReferencesEnabled(true)
                    .weakReferencesEnabled(true)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(File(DirectBootStorage.getCacheDir(this), "omar_coil_image_cache"))
                    .maxSizeBytes(150L * 1024L * 1024L)
                    .build()
            }
            .build()
    }

    private fun installCrashRecorder() {
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                CrashDiagnosticsStore.recordCrash(applicationContext, thread.name, throwable)
            } catch (_: Throwable) {
            } finally {
                previousHandler?.uncaughtException(thread, throwable)
            }
        }
    }
}

object CrashDiagnosticsStore {
    private const val PREFS_NAME = "omar_crash_diagnostics_prefs"
    private const val KEY_LAST_CRASH_TIME_MS = "last_crash_time_ms"
    private const val KEY_LAST_CRASH_THREAD = "last_crash_thread"
    private const val KEY_LAST_CRASH_SUMMARY = "last_crash_summary"
    private const val KEY_CRASH_COUNT = "crash_count"

    data class CrashSnapshot(
        val timestampMs: Long,
        val threadName: String,
        val summary: String,
        val totalCount: Int
    ) {
        fun formattedTime(isArabic: Boolean): String {
            return SimpleDateFormat(
                "yyyy-MM-dd hh:mm a",
                if (isArabic) Locale("ar") else Locale.US
            ).format(Date(timestampMs))
        }
    }

    fun recordCrash(context: Context, threadName: String, throwable: Throwable) {
        val topTrace = Log.getStackTraceString(throwable)
            .lineSequence()
            .take(12)
            .joinToString("\n")
            .take(1500)
        val summary = "${throwable.javaClass.simpleName}: ${throwable.message ?: "Unknown"}\n$topTrace"
        val prefs = DirectBootStorage.getSharedPreferences(context, PREFS_NAME)
        val count = prefs.getInt(KEY_CRASH_COUNT, 0) + 1
        // commit() intentionally used inside UncaughtExceptionHandler before process termination
        prefs.edit()
            .putLong(KEY_LAST_CRASH_TIME_MS, System.currentTimeMillis())
            .putString(KEY_LAST_CRASH_THREAD, threadName)
            .putString(KEY_LAST_CRASH_SUMMARY, summary)
            .putInt(KEY_CRASH_COUNT, count)
            .commit()
    }

    fun getLastCrash(context: Context): CrashSnapshot? {
        val prefs = DirectBootStorage.getSharedPreferences(context, PREFS_NAME)
        val ts = prefs.getLong(KEY_LAST_CRASH_TIME_MS, 0L)
        val summary = prefs.getString(KEY_LAST_CRASH_SUMMARY, null) ?: return null
        if (ts <= 0L || summary.isBlank()) return null
        return CrashSnapshot(
            timestampMs = ts,
            threadName = prefs.getString(KEY_LAST_CRASH_THREAD, "main") ?: "main",
            summary = summary,
            totalCount = prefs.getInt(KEY_CRASH_COUNT, 1)
        )
    }

    fun clear(context: Context) {
        DirectBootStorage.getSharedPreferences(context, PREFS_NAME)
            .edit()
            .clear()
            .apply()
    }
}
