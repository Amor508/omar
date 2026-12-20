package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.model.AppSettings
import com.example.service.AthkarAlarmScheduler
import com.example.service.NotificationOrchestrator
import com.example.service.PrayerAlarmScheduler
import com.example.service.SmartAthkarScheduler
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

@Composable
fun AlertHealthDiagnosticsCard(
    settings: AppSettings,
    isArabic: Boolean,
    accentColor: Color,
    onUpdateSettings: (AppSettings) -> Unit,
    showSmartToggles: Boolean = false
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var snapshot by remember { mutableStateOf(NotificationOrchestrator.inspectAlertHealth(context)) }
    var logs by remember { mutableStateOf(NotificationOrchestrator.getRecentAlertLogs(context)) }
    var lastCrash by remember { mutableStateOf(com.example.CrashDiagnosticsStore.getLastCrash(context)) }
    var isAutoStartOk by remember { mutableStateOf(com.example.util.OemDeepSleepHelper.isAutoStartConfirmed(context)) }
    var showLogHistory by remember { mutableStateOf(false) }
    var liveTestCountdownSec by remember { mutableStateOf(0) }

    // Refresh health diagnostics automatically whenever user returns from Android Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                snapshot = NotificationOrchestrator.inspectAlertHealth(context)
                logs = NotificationOrchestrator.getRecentAlertLogs(context)
                lastCrash = com.example.CrashDiagnosticsStore.getLastCrash(context)
                isAutoStartOk = com.example.util.OemDeepSleepHelper.isAutoStartConfirmed(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Live 10-second test countdown ticker
    LaunchedEffect(liveTestCountdownSec) {
        if (liveTestCountdownSec > 0) {
            delay(1000L)
            liveTestCountdownSec -= 1
            if (liveTestCountdownSec == 0) {
                delay(800L)
                snapshot = NotificationOrchestrator.inspectAlertHealth(context)
                logs = NotificationOrchestrator.getRecentAlertLogs(context)
            }
        }
    }

    val scoreColor = when {
        snapshot.readinessPercent >= 100 -> Color(0xFF10B981)
        snapshot.readinessPercent >= 80 -> Color(0xFFF59E0B)
        else -> Color(0xFFEF4444)
    }

    val timeFormat = remember(isArabic) {
        SimpleDateFormat("hh:mm a", if (isArabic) Locale("ar") else Locale.US)
    }
    val logTimeFormat = remember(isArabic) {
        SimpleDateFormat("dd/MM hh:mm:ss a", if (isArabic) Locale("ar") else Locale.US)
    }

    val nextAlarmLabel = remember(snapshot.nextOsAlarmEpochMs, isArabic) {
        val ts = snapshot.nextOsAlarmEpochMs
        if (ts == null) {
            if (isArabic) "لا يوجد منبّه مسجّل حالياً — اضغط إعادة المزامنة" else "No OS alarm registered — tap resync"
        } else {
            val formatted = timeFormat.format(Date(ts))
            val diffMin = ((ts - System.currentTimeMillis()) / 60_000L).coerceAtLeast(0L)
            val hrs = diffMin / 60
            val mins = diffMin % 60
            if (isArabic) {
                val rel = if (hrs > 0) "بعد $hrs س و $mins د" else "بعد $mins دقيقة"
                "المنبّه القادم في النظام: $formatted ($rel)"
            } else {
                val rel = if (hrs > 0) "in ${hrs}h ${mins}m" else "in ${mins}m"
                "Next OS Alarm: $formatted ($rel)"
            }
        }
    }

    val todayDate = remember(settings.customTimeZoneId) {
        LocalDate.now(NotificationOrchestrator.resolveZoneId(settings))
    }
    val dynamicMorningStr = remember(settings, todayDate) {
        val t = NotificationOrchestrator.resolveDynamicAthkarTime(settings.copy(usePrayerAnchoredAthkarTimes = true), true, todayDate)
        t.format(DateTimeFormatter.ofPattern("hh:mm a", if (isArabic) Locale("ar") else Locale.US))
    }
    val dynamicEveningStr = remember(settings, todayDate) {
        val t = NotificationOrchestrator.resolveDynamicAthkarTime(settings.copy(usePrayerAnchoredAthkarTimes = true), false, todayDate)
        t.format(DateTimeFormatter.ofPattern("hh:mm a", if (isArabic) Locale("ar") else Locale.US))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("alert_health_diagnostics_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, scoreColor.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header row with Readiness Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(scoreColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = scoreColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isArabic) "مركز فحص وموثوقية التنبيهات" else "Alert Health & Reliability Center",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isArabic) "فحص حي لأذونات النظام ومنبّهات القفل" else "Live OS alarm & permission diagnostics",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = scoreColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, scoreColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "${snapshot.readinessPercent}%",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        color = scoreColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
            }

            // Next OS AlarmClock live status banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Alarm,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = nextAlarmLabel,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = {
                            PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)
                            AthkarAlarmScheduler.scheduleAthkarAlarms(context, refreshMasterRtc = false)
                            SmartAthkarScheduler.scheduleAll(context, refreshMasterRtc = false)
                            snapshot = NotificationOrchestrator.inspectAlertHealth(context)
                            logs = NotificationOrchestrator.getRecentAlertLogs(context)
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("resync_alarms_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = if (isArabic) "إعادة مزامنة المنبّهات" else "Resync Alarms",
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 5-Point Permission Health Checklist
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                HealthCheckItemRow(
                    icon = Icons.Default.NotificationsActive,
                    title = if (isArabic) "إذن الإشعارات" else "Notifications Enabled",
                    isOk = snapshot.notificationsEnabled,
                    isArabic = isArabic,
                    onFixClick = { NotificationOrchestrator.openNotificationSettings(context) }
                )
                HealthCheckItemRow(
                    icon = Icons.Default.Schedule,
                    title = if (isArabic) "المنبّهات الدقيقة (Exact Alarm)" else "Exact Alarms Allowed",
                    isOk = snapshot.exactAlarmsAllowed,
                    isArabic = isArabic,
                    onFixClick = { PrayerAlarmScheduler.openExactAlarmSettings(context) }
                )
                HealthCheckItemRow(
                    icon = Icons.Default.BatteryChargingFull,
                    title = if (isArabic) "استثناء تحسين البطارية" else "Battery Unrestricted",
                    isOk = snapshot.batteryUnrestricted,
                    isArabic = isArabic,
                    onFixClick = { com.example.util.OemDeepSleepHelper.requestUnrestrictedBattery(context) }
                )
                HealthCheckItemRow(
                    icon = Icons.Default.LockOpen,
                    title = if (isArabic) "إظهار شاشة الأذان على القفل" else "Full-Screen Lock Alert",
                    isOk = snapshot.fullScreenIntentAllowed,
                    isArabic = isArabic,
                    onFixClick = { NotificationOrchestrator.openFullScreenIntentSettings(context) }
                )
                HealthCheckItemRow(
                    icon = Icons.Default.DoNotDisturbOn,
                    title = if (isArabic) "الوصول لعدم الإزعاج (صامت المسجد)" else "DND Access (Mosque Silent)",
                    isOk = snapshot.dndAccessGranted,
                    isArabic = isArabic,
                    onFixClick = {
                        try {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                context.startActivity(
                                    Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                                        .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                                )
                            }
                        } catch (_: Throwable) {}
                    }
                )
                HealthCheckItemRow(
                    icon = Icons.Default.Refresh,
                    title = if (isArabic) "التشغيل التلقائي في الخلفية (${com.example.util.OemDeepSleepHelper.getDeviceBrandLabel(isArabic)})" else "Background Autostart",
                    isOk = isAutoStartOk,
                    isArabic = isArabic,
                    onFixClick = {
                        com.example.util.OemDeepSleepHelper.setAutoStartConfirmed(context, true)
                        isAutoStartOk = true
                        com.example.util.OemDeepSleepHelper.openOemAutoStartOrPhoneMaster(context, isArabic)
                    }
                )
            }

            // Last Crash Diagnostic Card (only visible when an unexpected crash has been logged)
            lastCrash?.let { crash ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFEF4444).copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isArabic) "آخر خطأ مسجّل (${crash.totalCount}) • ${crash.formattedTime(true)}"
                                else "Last Logged Crash (${crash.totalCount}) • ${crash.formattedTime(false)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFEF4444),
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    com.example.CrashDiagnosticsStore.clear(context)
                                    lastCrash = null
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.heightIn(min = 36.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "مسح" else "Clear",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = crash.summary.lines().take(3).joinToString("\n"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 10-Second Live Lock-Screen Test CTA
            Button(
                onClick = {
                    if (liveTestCountdownSec == 0) {
                        val scheduled = NotificationOrchestrator.scheduleTenSecondLiveTest(context)
                        if (scheduled > 0L) {
                            liveTestCountdownSec = 10
                            snapshot = NotificationOrchestrator.inspectAlertHealth(context)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("live_10s_alarm_test_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (liveTestCountdownSec > 0) Color(0xFFD97706) else accentColor,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = if (liveTestCountdownSec > 0) Icons.Default.Alarm else Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (liveTestCountdownSec > 0) {
                        if (isArabic) "أغلق الشاشة الآن! سيعمل الاختبار خلال $liveTestCountdownSec ث..."
                        else "Lock screen now! Firing in ${liveTestCountdownSec}s..."
                    } else {
                        if (isArabic) "اختبار حي بعد 10 ثوانٍ (أغلق الشاشة للتجربة)"
                        else "10-Second Live Lock-Screen Alarm Test"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }

            if (showSmartToggles) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Smart Enhancement Toggle 1: Prayer-Anchored Dynamic Athkar Timing
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = if (isArabic) "ربط الأذكار بمواقيت الصلاة تلقائياً" else "Prayer-Anchored Athkar Timing",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isArabic) {
                            "الصباح بعد الفجر بـ 15د ($dynamicMorningStr) والمساء بعد العصر بـ 20د ($dynamicEveningStr) تلقائياً طوال العام"
                        } else {
                            "Morning at Fajr+15m ($dynamicMorningStr) & Evening at Asr+20m ($dynamicEveningStr) year-round"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = settings.usePrayerAnchoredAthkarTimes,
                    onCheckedChange = { enabled ->
                        onUpdateSettings(settings.copy(usePrayerAnchoredAthkarTimes = enabled))
                        AthkarAlarmScheduler.scheduleAthkarAlarms(context)
                        SmartAthkarScheduler.scheduleAll(context)
                    },
                    modifier = Modifier.testTag("toggle_prayer_anchored_athkar")
                )
            }

            // Smart Enhancement Toggle 2: Gentle 12s Fade-In for Fajr / Qiyam / Suhoor
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = if (isArabic) "رفع تدريجي لطيف لصوت الفجر والقيام" else "Gentle Fade-In for Fajr & Qiyam",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isArabic) {
                                "يبدأ الصوت هادئاً ثم يرتفع تدريجياً خلال 12 ثانية لتنبيه مريح دون فزع"
                            } else {
                                "Smoothly ramps volume over 12 seconds for a calm wake-up"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = settings.isGentleFadeInEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings(settings.copy(isGentleFadeInEnabled = enabled))
                    },
                    modifier = Modifier.testTag("toggle_gentle_fade_in")
                )
            }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            // Expandable Delivery Health Log
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        logs = NotificationOrchestrator.getRecentAlertLogs(context)
                        showLogHistory = !showLogHistory
                    }
                    .padding(vertical = 6.dp, horizontal = 4.dp)
                    .testTag("toggle_alert_delivery_log"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isArabic) "سجل دقة آخر التنبيهات (${logs.size})" else "Recent Alert Delivery Log (${logs.size})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Icon(
                    imageVector = if (showLogHistory) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = showLogHistory) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (logs.isEmpty()) {
                        Text(
                            text = if (isArabic) "لم يُسجَّل أي تنبيه بعد — جرّب زر الاختبار الحي أعلاه."
                            else "No alerts recorded yet — try the 10s live test above.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    } else {
                        logs.forEach { entry ->
                            val entryColor = when {
                                entry.wasSkipped -> Color(0xFF0EA5E9)
                                kotlin.math.abs(entry.driftSeconds) <= 10L -> Color(0xFF10B981)
                                else -> Color(0xFFF59E0B)
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isArabic) entry.titleAr else entry.titleEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (isArabic) entry.statusAr else entry.statusEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = entryColor,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Text(
                                        text = logTimeFormat.format(Date(entry.timestampMs)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        TextButton(
                            onClick = {
                                NotificationOrchestrator.clearAlertLogs(context)
                                logs = emptyList()
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isArabic) "مسح السجل" else "Clear Log", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HealthCheckItemRow(
    icon: ImageVector,
    title: String,
    isOk: Boolean,
    isArabic: Boolean,
    onFixClick: () -> Unit
) {
    val statusColor = if (isOk) Color(0xFF10B981) else Color(0xFFEF4444)
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (isOk) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isArabic) "جاهز" else "OK",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            } else {
                FilledTonalButton(
                    onClick = onFixClick,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.height(30.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = statusColor.copy(alpha = 0.14f),
                        contentColor = statusColor
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isArabic) "تفعيل" else "Fix",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
