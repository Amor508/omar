package com.example.ui.components

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DevicePerformanceTier

data class HardwareCapabilityReport(
    val totalRamGb: Double,
    val cpuCores: Int,
    val isLowRamDevice: Boolean,
    val supportsOverlayPermissionIntent: Boolean,
    val hasOverlayPermissionGranted: Boolean,
    val recommendedTier: DevicePerformanceTier
)

object DeviceCapabilityDetector {
    fun inspect(context: Context): HardwareCapabilityReport {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        try {
            am?.getMemoryInfo(memInfo)
        } catch (_: Throwable) {}

        val totalRamBytes = memInfo.totalMem.takeIf { it > 0L } ?: (4L * 1024L * 1024L * 1024L)
        val totalRamGb = totalRamBytes.toDouble() / (1024.0 * 1024.0 * 1024.0)
        val isLowRam = try {
            am?.isLowRamDevice == true
        } catch (_: Throwable) {
            false
        }
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)

        val supportsOverlayIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val testIntent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}")
                )
                val resolved = context.packageManager.resolveActivity(testIntent, 0)
                resolved != null && !isLowRam
            } catch (_: Throwable) {
                false
            }
        } else {
            true
        }

        val hasOverlayGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                Settings.canDrawOverlays(context)
            } catch (_: Throwable) {
                false
            }
        } else {
            true
        }

        val recommended = when {
            isLowRam || totalRamGb < 3.2 || !supportsOverlayIntent || cores <= 4 -> DevicePerformanceTier.WEAK
            totalRamGb < 5.5 -> DevicePerformanceTier.MEDIUM
            else -> DevicePerformanceTier.STRONG
        }

        return HardwareCapabilityReport(
            totalRamGb = totalRamGb,
            cpuCores = cores,
            isLowRamDevice = isLowRam,
            supportsOverlayPermissionIntent = supportsOverlayIntent,
            hasOverlayPermissionGranted = hasOverlayGranted,
            recommendedTier = recommended
        )
    }

    /**
     * Safely launches the system overlay permission screen if supported by the device.
     * Returns true if the settings screen was opened, or false if the device does not support it.
     */
    fun openOverlayPermissionSafely(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return true
        return try {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (context.packageManager.resolveActivity(intent, 0) != null) {
                context.startActivity(intent)
                true
            } else {
                false
            }
        } catch (_: Throwable) {
            false
        }
    }
}

/**
 * Pre-Welcome Device Performance & Operation Mode Selector Screen.
 * Shown upon initial app installation BEFORE the Welcome Onboarding Guide (and accessible anytime from Settings).
 * Asks the user: "هل جهازك قوي أم متوسط أم ضعيف؟" and lets them configure how the app operates
 * so weak devices never lag and devices without "Display over other apps" work seamlessly.
 */
@Composable
fun DevicePerformanceOnboardingDialog(
    isArabic: Boolean,
    initialTier: DevicePerformanceTier? = null,
    initialOverlayAllowed: Boolean? = null,
    isFromSettings: Boolean = false,
    onConfirmSelection: (selectedTier: DevicePerformanceTier, allowOverlayOverApps: Boolean) -> Unit,
    onDismiss: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val report = remember { DeviceCapabilityDetector.inspect(context) }

    var selectedTier by remember {
        mutableStateOf(initialTier ?: report.recommendedTier)
    }

    var allowOverlayOverApps by remember {
        mutableStateOf(
            initialOverlayAllowed ?: (report.supportsOverlayPermissionIntent && (initialTier ?: report.recommendedTier) != DevicePerformanceTier.WEAK)
        )
    }

    BackHandler(enabled = onDismiss != null) {
        onDismiss?.invoke()
    }

    val bgDarkTop = Color(0xFF050F1E)
    val bgDarkMid = Color(0xFF0B223C)
    val bgDarkBottom = Color(0xFF061526)
    val goldBright = Color(0xFFFFDF4F)
    val goldRich = Color(0xFFD4AF37)
    val emeraldGlow = Color(0xFF10B981)
    val skyBlueGlow = Color(0xFF38BDF8)
    val amberGlow = Color(0xFFF59E0B)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(bgDarkTop, bgDarkMid, bgDarkBottom)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("device_performance_onboarding_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = goldRich.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, goldRich.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = goldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) {
                                if (isFromSettings) "إعداد أداء الجهاز وطريقة عمل التطبيق" else "خطوة التهيئة الذكية (قبل شاشة الترحيب)"
                            } else {
                                if (isFromSettings) "Device Performance & Operation Mode" else "Smart Device Setup (Pre-Welcome)"
                            },
                            color = goldBright,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp
                        )
                    }
                }

                if (onDismiss != null) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = if (isArabic) "إغلاق" else "Close",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Main Scrollable Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero Question Card
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0C3325)),
                    border = BorderStroke(1.5.dp, goldRich.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(goldBright.copy(alpha = 0.3f), Color.Transparent)
                                    )
                                )
                                .border(1.5.dp, goldBright.copy(alpha = 0.7f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhoneAndroid,
                                contentDescription = null,
                                tint = goldBright,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = if (isArabic) "هل جهازك قوي أم متوسط أم ضعيف؟" else "Is your device Strong, Medium, or Low-End?",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = if (isArabic) {
                                "اختر فئة جهازك وطريقة عمل التطبيق لكي يتأقلم تلقائياً مع هاتفك بأفضل أداء وسرعة دون أي تهنيج، وحتى يعمل بكفاءة تامة حتى لو كان هاتفك لا يدعم ميزة الظهور فوق التطبيقات."
                            } else {
                                "Select your device tier and how the app should operate so it adapts smoothly with zero lag and full compatibility, even on phones without 'Display over other apps'."
                            },
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.5.sp,
                            lineHeight = 19.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Auto-Detected Hardware Chip
                        val ramFormatted = String.format(java.util.Locale.US, "%.1f", report.totalRamGb)
                        val recTitle = when (report.recommendedTier) {
                            DevicePerformanceTier.STRONG -> if (isArabic) "جهاز قوي 🚀" else "Strong Device 🚀"
                            DevicePerformanceTier.MEDIUM -> if (isArabic) "جهاز متوسط ⚡" else "Medium Device ⚡"
                            DevicePerformanceTier.WEAK -> if (isArabic) "وضع الخفة القصوى 🛡️" else "Ultra-Light Mode 🛡️"
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF061E15),
                            border = BorderStroke(1.dp, emeraldGlow.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Memory,
                                    contentDescription = null,
                                    tint = emeraldGlow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isArabic) {
                                        "فحص الجهاز (رام ~$ramFormatted جيجا • ${report.cpuCores} أنوية) • المقترح: $recTitle"
                                    } else {
                                        "Detected (~${ramFormatted}GB RAM • ${report.cpuCores} Cores) • Suggested: $recTitle"
                                    },
                                    color = Color(0xFFA7F3D0),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Section Title: 1. Choose Device Tier
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = goldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "١. اختر قوة جهازك لتكييف الأداء والسرعة:" else "1. Select your device performance tier:",
                        color = goldBright,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }

                // Option 1: STRONG
                PerformanceTierOptionCard(
                    tier = DevicePerformanceTier.STRONG,
                    isSelected = selectedTier == DevicePerformanceTier.STRONG,
                    isRecommended = report.recommendedTier == DevicePerformanceTier.STRONG,
                    isArabic = isArabic,
                    icon = Icons.Default.RocketLaunch,
                    accentColor = emeraldGlow,
                    title = if (isArabic) "١. جهاز قوي (الأداء الكامل والرسوميات الفائقة)" else "1. Strong Device (Full Performance & Visuals)",
                    subtitle = if (isArabic) {
                        "• تفعيل جميع الحركات البصرية المتدرجة وتأثيرات الإضاءة.\n" +
                            "• التحميل المسبق لأصوات المؤذنين بالخلفية لسرعة الاستجابة.\n" +
                            "• تفعيل شاشة الأذان الكاملة فوق التطبيقات والنافذة العائمة."
                    } else {
                        "• Full animations, background audio preloading, and full-screen overlay alerts."
                    },
                    testTag = "tier_option_strong",
                    onClick = {
                        selectedTier = DevicePerformanceTier.STRONG
                        if (report.supportsOverlayPermissionIntent) {
                            allowOverlayOverApps = true
                        }
                    }
                )

                // Option 2: MEDIUM
                PerformanceTierOptionCard(
                    tier = DevicePerformanceTier.MEDIUM,
                    isSelected = selectedTier == DevicePerformanceTier.MEDIUM,
                    isRecommended = report.recommendedTier == DevicePerformanceTier.MEDIUM,
                    isArabic = isArabic,
                    icon = Icons.Default.Bolt,
                    accentColor = skyBlueGlow,
                    title = if (isArabic) "٢. جهاز متوسط (الأداء المتوازن والسلس)" else "2. Medium Device (Balanced & Smooth)",
                    subtitle = if (isArabic) {
                        "• إيقاف التحميل الثقيل بالخلفية عند فتح التطبيق لتوفير الرام والبطارية.\n" +
                            "• واجهة سلسة وخفيفة مع الاحتفاظ بشاشات التنبيه ومزامنة كلمات الأذان.\n" +
                            "• مثالي لمعظم الهواتف المتوسطة لضمان استقرار تام طوال اليوم."
                    } else {
                        "• Skips heavy startup preloading to save RAM & battery while keeping smooth UI and alerts."
                    },
                    testTag = "tier_option_medium",
                    onClick = {
                        selectedTier = DevicePerformanceTier.MEDIUM
                        if (report.supportsOverlayPermissionIntent) {
                            allowOverlayOverApps = true
                        }
                    }
                )

                // Option 3: WEAK / NO OVERLAY SUPPORT
                PerformanceTierOptionCard(
                    tier = DevicePerformanceTier.WEAK,
                    isSelected = selectedTier == DevicePerformanceTier.WEAK,
                    isRecommended = report.recommendedTier == DevicePerformanceTier.WEAK,
                    isArabic = isArabic,
                    icon = Icons.Default.Shield,
                    accentColor = amberGlow,
                    title = if (isArabic) "٣. جهاز ضعيف / اقتصادي (وضع الخفة القصوى بدون تهنيج)" else "3. Weak / Low-End Device (Zero-Lag Lite Mode)",
                    subtitle = if (isArabic) {
                        "• يمنع أي تهنيج أو ثقل نهائياً عبر إيقاف الرسوميات المتحركة والعمليات الخلفية الثقيلة.\n" +
                            "• لا يتطلب ميزة «الظهور فوق التطبيقات»؛ يعمل بنظام الإشعارات الفورية الناطقة والصوت المباشر.\n" +
                            "• متوافق 100% مع الأجهزة الضعيفة وهواتف Android Go والأجهزة المقيدة."
                    } else {
                        "• Prevents any lag by disabling heavy animations & background preloading. Works via instant notifications & audio without requiring 'Display over other apps'."
                    },
                    testTag = "tier_option_weak",
                    onClick = {
                        selectedTier = DevicePerformanceTier.WEAK
                        allowOverlayOverApps = false
                    }
                )

                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

                // Section Title: 2. Choose Alert & Overlay Method
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = goldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "٢. طريقة عمل التنبيهات وميزة الظهور فوق التطبيقات:" else "2. Alert Delivery & Display Over Apps Method:",
                        color = goldBright,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }

                // Supportive & Reassuring Compatibility Card for all devices
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (!report.supportsOverlayPermissionIntent) Color(0xFF0D3326) else Color(0xFF0A291F),
                    border = BorderStroke(
                        1.dp,
                        if (!report.supportsOverlayPermissionIntent) goldBright.copy(alpha = 0.65f) else emeraldGlow.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = if (!report.supportsOverlayPermissionIntent) goldBright else emeraldGlow,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) {
                                    if (!report.supportsOverlayPermissionIntent) {
                                        "💚 اطمئن تماماً! هاتفك مدعوم بالكامل 100%"
                                    } else {
                                        "✨ دعم متكامل لجميع الأجهزة القوية والمتوسطة والضعيفة"
                                    }
                                } else {
                                    if (!report.supportsOverlayPermissionIntent) {
                                        "💚 Rest Assured! Your Device is 100% Supported"
                                    } else {
                                        "✨ Full Support for All Device Categories"
                                    }
                                },
                                color = goldBright,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (isArabic) {
                                    if (!report.supportsOverlayPermissionIntent) {
                                        "لاحظنا أن نظام هاتفك لا يتضمن ميزة «الظهور فوق التطبيقات»، ولا داعي لأي قلق! قام التطبيق تلقائياً بتفعيل «نظام التوافق الذكي المدمج» ليصلك الأذان وتنبيه الاقتراب والتواشيح في موعدها الدقيق بصوت واضح وإشعار تفاعلي كامل بدون أي تعليق."
                                    } else {
                                        "سواء كان هاتفك قوياً أو اقتصادياً، يتكيّف التطبيق تلقائياً مع موارد جهازك ليضمن لك انطلاق الأذان وتنبيه الاقتراب والتواشيح بدقة تامة وبدون أي استنزاف للبطارية أو الذاكرة."
                                    }
                                } else {
                                    if (!report.supportsOverlayPermissionIntent) {
                                        "No worries at all! Even without 'Display over other apps', our built-in Smart Compatibility Engine delivers all Adhan, pre-prayer & Tawashih alerts reliably on time with zero lag."
                                    } else {
                                        "Whether your phone is high-end or low-RAM, the app adapts automatically so all prayer, pre-prayer, and Tawashih alerts work smoothly without lag."
                                    }
                                },
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 11.5.sp,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }

                // Method A: Full Overlay Mode
                Surface(
                    onClick = { allowOverlayOverApps = true },
                    shape = RoundedCornerShape(16.dp),
                    color = if (allowOverlayOverApps) Color(0xFF103828) else Color(0xFF092118),
                    border = BorderStroke(
                        width = if (allowOverlayOverApps) 1.8.dp else 1.dp,
                        color = if (allowOverlayOverApps) emeraldGlow else Color.White.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("operation_mode_overlay")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = allowOverlayOverApps,
                            onClick = { allowOverlayOverApps = true },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = emeraldGlow,
                                unselectedColor = Color.White.copy(alpha = 0.5f)
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) "الظهور الكامل فوق التطبيقات وشاشة الأذان التفاعلية" else "Full Screen Display Over Other Apps",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = if (isArabic) {
                                    "تظهر شاشة الأذان والعد التنازلي تلقائياً فوق التطبيقات الأخرى عند حلول وقت الصلاة (للأجهزة الداعمة)."
                                } else {
                                    "Shows full-screen interactive Adhan & countdown over other apps when prayer time arrives."
                                },
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }

                // Method B: Universal Compatibility Mode (No Display Over Apps Required)
                Surface(
                    onClick = { allowOverlayOverApps = false },
                    shape = RoundedCornerShape(16.dp),
                    color = if (!allowOverlayOverApps) Color(0xFF2E240E) else Color(0xFF092118),
                    border = BorderStroke(
                        width = if (!allowOverlayOverApps) 1.8.dp else 1.dp,
                        color = if (!allowOverlayOverApps) amberGlow else Color.White.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("operation_mode_no_overlay")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = !allowOverlayOverApps,
                            onClick = { allowOverlayOverApps = false },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = amberGlow,
                                unselectedColor = Color.White.copy(alpha = 0.5f)
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) "وضع التوافق الشامل (بدون الظهور فوق التطبيقات - خفيف وسريع)" else "Universal Compatibility Mode (No Overlay Required)",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = if (isArabic) {
                                    "مخصص للأجهزة التي لا تدعم ميزة الظهور فوق التطبيقات أو الأجهزة الضعيفة؛ يشغّل صوت الأذان فوراً مع إشعار بارز وزر إيقاف سريع دون أي تعليق."
                                } else {
                                    "Ideal for devices without 'Display over other apps' or low-RAM phones; plays Adhan audio directly with a high-priority notification & stop button."
                                },
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
            }

            // Bottom Confirm Button
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = {
                        onConfirmSelection(selectedTier, allowOverlayOverApps)
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = goldBright,
                        contentColor = Color(0xFF061E15)
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("confirm_device_performance_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) {
                            if (isFromSettings) "اعتماد طريقة عمل التطبيق وحفظ الأداء ✅" else "اعتماد إعدادات جهازي والمتابعة لشاشة الترحيب 🚀"
                        } else {
                            if (isFromSettings) "Save Device Performance Mode ✅" else "Confirm Device Setup & Continue to Welcome 🚀"
                        },
                        fontWeight = FontWeight.Black,
                        fontSize = 14.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (isArabic) "يمكنك تغيير هذا الوضع في أي وقت من قسم الإعدادات ⚙️" else "You can change this mode anytime in Settings ⚙️",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun PerformanceTierOptionCard(
    tier: DevicePerformanceTier,
    isSelected: Boolean,
    isRecommended: Boolean,
    isArabic: Boolean,
    icon: ImageVector,
    accentColor: Color,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    val cardBg = if (isSelected) Color(0xFF0E3929) else Color(0xFF082218)
    val borderColor = if (isSelected) accentColor else Color.White.copy(alpha = 0.14f)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.18f))
                            .border(1.dp, accentColor.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            color = if (isSelected) accentColor else Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        if (isRecommended) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = accentColor.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = if (isArabic) "⭐ مقترح لجهازك تلقائياً" else "⭐ Recommended for your device",
                                    color = accentColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Icon(
                    imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.Speed,
                    contentDescription = null,
                    tint = if (isSelected) accentColor else Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }
}
