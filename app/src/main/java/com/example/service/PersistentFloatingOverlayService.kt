package com.example.service

import android.animation.ValueAnimator
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.R
import com.example.data.SettingsDataStore
import com.example.model.AppLanguage
import com.example.ui.theme.MyApplicationTheme

typealias PersistentSystemOverlayService = PersistentFloatingOverlayService
typealias FloatingActionBubble = PersistentFloatingOverlayService

open class PersistentFloatingOverlayService : Service(), LifecycleOwner, SavedStateRegistryOwner {

    private var windowManager: WindowManager? = null
    private var floatingView: ComposeView? = null
    private var dismissZoneView: ComposeView? = null
    private var floatingParams: WindowManager.LayoutParams? = null
    private var snapAnimator: ValueAnimator? = null

    private var isTemporarilyHidden: Boolean = false
    private var savedCollapsedX: Int = 24
    private var savedCollapsedY: Int = 260
    private val isInsideDismissZone = mutableStateOf(false)
    private val settingsRefreshNonce = mutableStateOf(0)

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        createNotificationChannel()
        restoreSavedPosition()
    }

    private fun promoteOverlayForegroundSafely() {
        val notif = buildForegroundNotification()
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIFICATION_ID,
                    notif,
                    android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(NOTIFICATION_ID, notif)
            }
        } catch (e: Throwable) {
            e.printStackTrace()
            try {
                startForeground(NOTIFICATION_ID, notif)
            } catch (_: Throwable) {}
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        promoteOverlayForegroundSafely()

        when (intent?.action) {
            ACTION_STOP_OVERLAY -> {
                SettingsDataStore(this).saveOverlayVisualPrefsOnly(isServiceEnabled = false)
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_TOGGLE_VISIBILITY -> {
                isTemporarilyHidden = !isTemporarilyHidden
                floatingView?.visibility = if (isTemporarilyHidden) View.GONE else View.VISIBLE
                updateForegroundNotification()
                return START_STICKY
            }
            ACTION_REFRESH_SETTINGS -> {
                settingsRefreshNonce.value += 1
                if (isTemporarilyHidden) {
                    isTemporarilyHidden = false
                    floatingView?.visibility = View.VISIBLE
                    updateForegroundNotification()
                }
                return START_STICKY
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !android.provider.Settings.canDrawOverlays(this)) {
            SettingsDataStore(this).saveOverlayVisualPrefsOnly(isServiceEnabled = false)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        if (floatingView == null) {
            showFloatingWindow()
        } else {
            settingsRefreshNonce.value += 1
        }
        return START_STICKY
    }

    private fun restoreSavedPosition() {
        val prefs = com.example.util.DirectBootStorage.getSharedPreferences(this, OVERLAY_POS_PREFS)
        val dm = resources.displayMetrics
        val defaultX = 16
        val defaultY = (dm.heightPixels * 0.28f).toInt()
        savedCollapsedX = prefs.getInt(KEY_POS_X, defaultX).coerceIn(0, (dm.widthPixels - 80).coerceAtLeast(0))
        savedCollapsedY = prefs.getInt(KEY_POS_Y, defaultY).coerceIn(80, (dm.heightPixels - 180).coerceAtLeast(80))
    }

    private fun persistCollapsedPosition(x: Int, y: Int) {
        savedCollapsedX = x
        savedCollapsedY = y
        com.example.util.DirectBootStorage.getSharedPreferences(this, OVERLAY_POS_PREFS)
            .edit()
            .putInt(KEY_POS_X, x)
            .putInt(KEY_POS_Y, y)
            .apply()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val isArabic = try {
                SettingsDataStore(this).loadSettings().language == AppLanguage.ARABIC
            } catch (_: Exception) {
                true
            }
            val channel = NotificationChannel(
                CHANNEL_ID,
                if (isArabic) "النافذة العائمة لتطبيق مؤذن عمر" else "Muezzin Omar Floating Overlay",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = if (isArabic) {
                    "عرض العد التنازلي للصلاة والمسبحة والذكر فوق التطبيقات"
                } else {
                    "Displays prayer countdown, Tasbih and Dhikr over other apps"
                }
                setShowBadge(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun updateForegroundNotification() {
        try {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.notify(NOTIFICATION_ID, buildForegroundNotification())
        } catch (_: Throwable) {}
    }

    private fun buildForegroundNotification(): Notification {
        val isArabic = try {
            SettingsDataStore(this).loadSettings().language == AppLanguage.ARABIC
        } catch (_: Exception) {
            true
        }
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingOpen = PendingIntent.getActivity(
            this, 0, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val toggleIntent = Intent(this, PersistentFloatingOverlayService::class.java).apply {
            action = ACTION_TOGGLE_VISIBILITY
        }
        val pendingToggle = PendingIntent.getService(
            this, 301, toggleIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val closeIntent = Intent(this, PersistentFloatingOverlayService::class.java).apply {
            action = ACTION_STOP_OVERLAY
        }
        val pendingClose = PendingIntent.getService(
            this, 302, closeIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val toggleLabel = if (isTemporarilyHidden) {
            if (isArabic) "👁️ إظهار النافذة" else "👁️ Show"
        } else {
            if (isArabic) "🙈 إخفاء مؤقت" else "🙈 Hide"
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(
                if (isArabic) {
                    if (isTemporarilyHidden) "النافذة العائمة مخفية مؤقتاً" else "النافذة العائمة الذكية نشطة ✨"
                } else {
                    if (isTemporarilyHidden) "Floating Overlay Hidden" else "Smart Floating Overlay Active ✨"
                }
            )
            .setContentText(
                if (isArabic) {
                    "اسحبها لأسفل الشاشة لإغلاقها أو تحكّم بها من الأزرار أدناه"
                } else {
                    "Drag to bottom X to close or control from actions below"
                }
            )
            .setContentIntent(pendingOpen)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(android.R.drawable.ic_menu_view, toggleLabel, pendingToggle)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, if (isArabic) "✖️ إغلاق" else "✖️ Close", pendingClose)
            .build()
    }

    private fun overlayWindowType(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
    }

    private fun showDismissZone() {
        if (dismissZoneView != null) return
        val wm = windowManager ?: return
        val isArabic = try {
            SettingsDataStore(this).loadSettings().language == AppLanguage.ARABIC
        } catch (_: Throwable) {
            true
        }

        val dismissParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            y = (42 * resources.displayMetrics.density).toInt()
        }

        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@PersistentFloatingOverlayService)
            setViewTreeSavedStateRegistryOwner(this@PersistentFloatingOverlayService)
            setContent {
                val active = isInsideDismissZone.value
                val bgColor = if (active) Color(0xFFDC2626) else Color(0xCC111827)
                val borderColor = if (active) Color.White else Color(0xFFEF4444)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(28.dp))
                        .background(bgColor)
                        .border(1.5.dp, borderColor, RoundedCornerShape(28.dp))
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = if (active) 0.25f else 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = if (isArabic) {
                            if (active) "أفلت للإغلاق" else "اسحب هنا لإغلاق النافذة"
                        } else {
                            if (active) "Release to Close" else "Drag here to close"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
        dismissZoneView = view
        try {
            wm.addView(view, dismissParams)
        } catch (_: Throwable) {
            dismissZoneView = null
        }
    }

    private fun hideDismissZone() {
        isInsideDismissZone.value = false
        val v = dismissZoneView ?: return
        dismissZoneView = null
        try {
            windowManager?.removeView(v)
        } catch (_: Throwable) {}
    }

    private fun vibrateGentle(ms: Long) {
        try {
            @Suppress("DEPRECATION")
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(ms)
                }
            }
        } catch (_: Throwable) {}
    }

    private fun snapToNearestEdge(composeView: ComposeView, params: WindowManager.LayoutParams) {
        val dm = resources.displayMetrics
        val screenWidth = dm.widthPixels
        val screenHeight = dm.heightPixels
        val edgeMargin = (8 * dm.density).toInt()
        val viewWidth = composeView.width.takeIf { it > 0 } ?: (120 * dm.density).toInt()
        val centerX = params.x + (viewWidth / 2)
        val targetX = if (centerX < screenWidth / 2) {
            edgeMargin
        } else {
            (screenWidth - viewWidth - edgeMargin).coerceAtLeast(edgeMargin)
        }
        val clampedY = params.y.coerceIn(
            (40 * dm.density).toInt(),
            (screenHeight - (110 * dm.density).toInt()).coerceAtLeast(80)
        )

        snapAnimator?.cancel()
        val startX = params.x
        val startY = params.y
        snapAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 260L
            interpolator = DecelerateInterpolator()
            addUpdateListener { anim ->
                val f = anim.animatedValue as Float
                params.x = (startX + (targetX - startX) * f).toInt()
                params.y = (startY + (clampedY - startY) * f).toInt()
                try {
                    windowManager?.updateViewLayout(composeView, params)
                } catch (_: Throwable) {}
            }
            start()
        }
        persistCollapsedPosition(targetX, clampedY)
    }

    private fun showFloatingWindow() {
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val dm = resources.displayMetrics
        val screenWidth = dm.widthPixels
        val screenHeight = dm.heightPixels

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.LEFT
            x = savedCollapsedX
            y = savedCollapsedY
        }
        floatingParams = params

        lateinit var composeView: ComposeView
        var isExpandedNow = false

        composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@PersistentFloatingOverlayService)
            setViewTreeSavedStateRegistryOwner(this@PersistentFloatingOverlayService)
            setContent {
                MyApplicationTheme {
                    FloatingOverlayContent(
                        refreshNonce = settingsRefreshNonce.value,
                        onDragStart = { expanded ->
                            snapAnimator?.cancel()
                            if (!expanded) {
                                showDismissZone()
                            }
                        },
                        onDrag = { dx, dy, expanded ->
                            val curWidth = composeView.width.takeIf { it > 0 } ?: (if (expanded) (320 * dm.density).toInt() else (110 * dm.density).toInt())
                            val curHeight = composeView.height.takeIf { it > 0 } ?: (90 * dm.density).toInt()
                            val maxX = (screenWidth - curWidth).coerceAtLeast(0)
                            val maxY = (screenHeight - curHeight).coerceAtLeast(0)
                            params.x = (params.x + dx.toInt()).coerceIn(0, maxX)
                            params.y = (params.y + dy.toInt()).coerceIn((24 * dm.density).toInt(), maxY)

                            if (!expanded) {
                                val inBottomZone = params.y > (screenHeight * 0.78f).toInt()
                                if (inBottomZone != isInsideDismissZone.value) {
                                    isInsideDismissZone.value = inBottomZone
                                    if (inBottomZone) vibrateGentle(22L)
                                }
                            }
                            try {
                                windowManager?.updateViewLayout(composeView, params)
                            } catch (_: Throwable) {}
                        },
                        onDragEnd = { expanded ->
                            if (!expanded) {
                                val shouldDismiss = isInsideDismissZone.value
                                hideDismissZone()
                                if (shouldDismiss) {
                                    vibrateGentle(35L)
                                    SettingsDataStore(this@PersistentFloatingOverlayService)
                                        .saveOverlayVisualPrefsOnly(isServiceEnabled = false)
                                    stopSelf()
                                } else {
                                    snapToNearestEdge(composeView, params)
                                }
                            }
                        },
                        onExpandedChange = { expanded ->
                            if (expanded == isExpandedNow) return@FloatingOverlayContent
                            isExpandedNow = expanded
                            hideDismissZone()
                            snapAnimator?.cancel()
                            if (expanded) {
                                // Save current collapsed edge position, then center/clamp the expanded card safely on screen
                                persistCollapsedPosition(params.x, params.y)
                                val cardWidthPx = (332 * dm.density).toInt().coerceAtMost((screenWidth * 0.94f).toInt())
                                val marginX = ((screenWidth - cardWidthPx) / 2).coerceAtLeast(12)
                                val safeY = params.y.coerceIn((48 * dm.density).toInt(), (screenHeight * 0.30f).toInt())
                                params.x = marginX
                                params.y = safeY
                                try {
                                    windowManager?.updateViewLayout(composeView, params)
                                } catch (_: Throwable) {}
                            } else {
                                // Restore the saved edge-snapped position cleanly
                                params.x = savedCollapsedX
                                params.y = savedCollapsedY
                                try {
                                    windowManager?.updateViewLayout(composeView, params)
                                } catch (_: Throwable) {}
                            }
                        },
                        onCloseService = {
                            SettingsDataStore(this@PersistentFloatingOverlayService)
                                .saveOverlayVisualPrefsOnly(isServiceEnabled = false)
                            stopSelf()
                        },
                        onOpenApp = { navTab ->
                            val openIntent = Intent(this@PersistentFloatingOverlayService, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                                if (!navTab.isNullOrBlank()) {
                                    putExtra("EXTRA_NAV_TAB", navTab)
                                }
                            }
                            startActivity(openIntent)
                        }
                    )
                }
            }
        }

        floatingView = composeView
        try {
            windowManager?.addView(composeView, params)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        snapAnimator?.cancel()
        hideDismissZone()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        try {
            floatingView?.let { windowManager?.removeView(it) }
            floatingView = null
        } catch (_: Throwable) {}
    }

    companion object {
        private const val CHANNEL_ID = "omar_overlay_service_channel"
        private const val NOTIFICATION_ID = 3003
        private const val OVERLAY_POS_PREFS = "omar_overlay_position_prefs"
        private const val KEY_POS_X = "pos_x"
        private const val KEY_POS_Y = "pos_y"

        const val ACTION_TOGGLE_VISIBILITY = "com.aistudio.omar.ACTION_OVERLAY_TOGGLE_VISIBILITY"
        const val ACTION_STOP_OVERLAY = "com.aistudio.omar.ACTION_OVERLAY_STOP"
        const val ACTION_REFRESH_SETTINGS = "com.aistudio.omar.ACTION_OVERLAY_REFRESH_SETTINGS"

        fun notifySettingsChanged(context: Context) {
            try {
                val appCtx = context.applicationContext
                val settings = SettingsDataStore(appCtx).loadSettings()
                if (settings.isFloatingOverlayServiceEnabled) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !android.provider.Settings.canDrawOverlays(appCtx)) {
                        return
                    }
                    val intent = Intent(appCtx, PersistentFloatingOverlayService::class.java).apply {
                        action = ACTION_REFRESH_SETTINGS
                    }
                    androidx.core.content.ContextCompat.startForegroundService(appCtx, intent)
                }
            } catch (_: Throwable) {}
        }
    }
}
