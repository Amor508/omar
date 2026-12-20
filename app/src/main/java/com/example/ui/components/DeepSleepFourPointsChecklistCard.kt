package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.service.PrayerAlarmScheduler
import com.example.service.PrayerForegroundService
import com.example.service.PrayerTimesWorker
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.OemDeepSleepHelper

@Composable
fun DeepSleepFourPointsBanner(
    isArabic: Boolean,
    onDismissSession: (() -> Unit)? = null,
    alwaysShowEvenIfComplete: Boolean = false
) {
    val context = LocalContext.current
    var showFullDialog by remember { mutableStateOf(false) }

    var point1RecentsLocked by remember { mutableStateOf(OemDeepSleepHelper.isRecentsLockConfirmed(context)) }
    var point2BatteryUnrestricted by remember { mutableStateOf(OemDeepSleepHelper.isBatteryUnrestricted(context)) }
    var point3AutoStartConfirmed by remember { mutableStateOf(OemDeepSleepHelper.isAutoStartConfirmed(context)) }
    var point4AlarmsAndOverlay by remember {
        mutableStateOf(
            OemDeepSleepHelper.canScheduleExactAlarms(context) &&
                OemDeepSleepHelper.canDrawOverlays(context) &&
                com.example.service.NotificationOrchestrator.inspectAlertHealth(context).fullScreenIntentAllowed
        )
    }

    fun refreshStates() {
        point1RecentsLocked = OemDeepSleepHelper.isRecentsLockConfirmed(context)
        point2BatteryUnrestricted = OemDeepSleepHelper.isBatteryUnrestricted(context)
        point3AutoStartConfirmed = OemDeepSleepHelper.isAutoStartConfirmed(context)
        point4AlarmsAndOverlay = OemDeepSleepHelper.canScheduleExactAlarms(context) &&
            OemDeepSleepHelper.canDrawOverlays(context) &&
            com.example.service.NotificationOrchestrator.inspectAlertHealth(context).fullScreenIntentAllowed
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        refreshStates()
    }

    val completedCount = listOf(
        point1RecentsLocked,
        point2BatteryUnrestricted,
        point3AutoStartConfirmed,
        point4AlarmsAndOverlay
    ).count { it }

    val allCompleted = completedCount == 4
    if (allCompleted && !alwaysShowEvenIfComplete) {
        return
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (allCompleted) Color(0xFF0D2C4D) else Color(0xFF0A1F38)
        ),
        border = BorderStroke(1.3.dp, if (allCompleted) Color(0xFF10B981) else GoldAccent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showFullDialog = true }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (allCompleted) Icons.Default.VerifiedUser else Icons.Default.Security,
                        contentDescription = null,
                        tint = if (allCompleted) Color(0xFF10B981) else GoldAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = if (isArabic) {
                                "ضمان العمل في السكون العميق 100% ($completedCount/4)"
                            } else {
                                "100% Deep-Sleep Guarantee ($completedCount/4)"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = if (allCompleted) Color(0xFF10B981) else GoldAccent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp
                            )
                        )
                        Text(
                            text = OemDeepSleepHelper.getDeviceBrandLabel(isArabic) +
                                (if (isArabic) " • نبضة الإنعاش العتادية نشطة ⚡" else " • Hardware RTC Watchdog Active ⚡"),
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 10.5.sp
                        )
                    }
                }

                if (onDismissSession != null) {
                    Text(
                        text = "✕",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { onDismissSession() }
                            .padding(4.dp)
                    )
                }
            }

            Text(
                text = if (isArabic) {
                    "تنبيه هام: لضمان عدم إيقاف الأذان أو الإشعارات أثناء السكون العميق، يرجى مراجعة وتأكيد النقاط الأربع الأساسية لهاتفك:"
                } else {
                    "Important: Complete these 4 essential device steps so your phone never freezes alarms during deep sleep:"
                },
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 11.5.sp,
                lineHeight = 16.5.sp
            )

            // Mini 4-pill status bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MiniStepBadge(
                    modifier = Modifier.weight(1f),
                    label = if (isArabic) "١. قفل التطبيق" else "1. Lock App",
                    done = point1RecentsLocked
                )
                MiniStepBadge(
                    modifier = Modifier.weight(1f),
                    label = if (isArabic) "٢. البطارية" else "2. Battery",
                    done = point2BatteryUnrestricted
                )
                MiniStepBadge(
                    modifier = Modifier.weight(1f),
                    label = if (isArabic) "٣. التشغيل التلقائي" else "3. Auto-Start",
                    done = point3AutoStartConfirmed
                )
                MiniStepBadge(
                    modifier = Modifier.weight(1f),
                    label = if (isArabic) "٤. المنبه والقفل" else "4. Exact Alarm",
                    done = point4AlarmsAndOverlay
                )
            }

            Button(
                onClick = { showFullDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (allCompleted) Color(0xFF10B981) else GoldAccent,
                    contentColor = Color(0xFF071E16)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Checklist,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (allCompleted) {
                        if (isArabic) "مراجعة النقاط الأربع والدرع البرمجي ✅" else "Review 4 Points & Active Shield ✅"
                    } else {
                        if (isArabic) "فتح وضبط النقاط الأربع الآن بضغطة واحدة 🛡️" else "Open & Configure 4 Points Now 🛡️"
                    },
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
            }
        }
    }

    if (showFullDialog) {
        DeepSleepFourPointsDialog(
            isArabic = isArabic,
            onDismiss = {
                refreshStates()
                showFullDialog = false
            }
        )
    }
}

@Composable
private fun MiniStepBadge(
    modifier: Modifier = Modifier,
    label: String,
    done: Boolean
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = if (done) Color(0xFF10B981).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.08f),
        border = BorderStroke(
            width = 1.dp,
            color = if (done) Color(0xFF10B981) else GoldAccent.copy(alpha = 0.45f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (done) "✓ $label" else "⚠️ $label",
                color = if (done) Color(0xFF6EE7B7) else GoldAccentLight,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun DeepSleepFourPointsDialog(
    isArabic: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    var point1RecentsLocked by remember { mutableStateOf(OemDeepSleepHelper.isRecentsLockConfirmed(context)) }
    var point2BatteryUnrestricted by remember { mutableStateOf(OemDeepSleepHelper.isBatteryUnrestricted(context)) }
    var point3AutoStartConfirmed by remember { mutableStateOf(OemDeepSleepHelper.isAutoStartConfirmed(context)) }
    var exactAlarmsAllowed by remember { mutableStateOf(OemDeepSleepHelper.canScheduleExactAlarms(context)) }
    var overlayAllowed by remember { mutableStateOf(OemDeepSleepHelper.canDrawOverlays(context)) }
    var fullScreenIntentAllowed by remember {
        mutableStateOf(com.example.service.NotificationOrchestrator.inspectAlertHealth(context).fullScreenIntentAllowed)
    }

    fun refreshAll() {
        point1RecentsLocked = OemDeepSleepHelper.isRecentsLockConfirmed(context)
        point2BatteryUnrestricted = OemDeepSleepHelper.isBatteryUnrestricted(context)
        point3AutoStartConfirmed = OemDeepSleepHelper.isAutoStartConfirmed(context)
        exactAlarmsAllowed = OemDeepSleepHelper.canScheduleExactAlarms(context)
        overlayAllowed = OemDeepSleepHelper.canDrawOverlays(context)
        fullScreenIntentAllowed = com.example.service.NotificationOrchestrator.inspectAlertHealth(context).fullScreenIntentAllowed
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        refreshAll()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF082219)),
            border = BorderStroke(1.5.dp, GoldAccent),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 680.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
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
                                .background(GoldAccent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (isArabic) "الخطوات الأربع لضمان السكون العميق" else "4 Steps for Deep-Sleep Reliability",
                                color = GoldAccent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp
                            )
                            Text(
                                text = OemDeepSleepHelper.getDeviceBrandLabel(isArabic),
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 11.5.sp
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                var testCountdownSeconds by remember { mutableIntStateOf(0) }
                LaunchedEffect(testCountdownSeconds) {
                    if (testCountdownSeconds > 0) {
                        kotlinx.coroutines.delay(1000L)
                        testCountdownSeconds -= 1
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Programmatic Shield Status Box
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF10B981).copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isArabic) "⚡ الحماية البرمجية الذكية نشطة الآن في الخلفية:" else "⚡ Active Smart Programmatic Protection:",
                                color = Color(0xFF34D399),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp
                            )
                            Text(
                                text = if (isArabic) {
                                    "• جدولة عتادية موحدة (Hardware RTC setAlarmClock) بترتيب تنازلي.\n" +
                                        "• نبضة إنعاش ذكية موفرة للبطارية (كل 30 دقيقة، وتشتد إلى كل 10 دقائق قبل الصلاة).\n" +
                                        "• حارس استعادة تلقائي يعيد تشغيل الخدمة الدائمة إذا أوقفها النظام."
                                } else {
                                    "• Unified Hardware RTC setAlarmClock queue.\n" +
                                        "• Adaptive battery-saving RTC Heartbeat (30m normal, 10m near prayer).\n" +
                                        "• Automatic Foreground Service resurrection guard."
                                },
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )

                            // 60-Second Practical Lockscreen Deep-Sleep Test Button
                            OutlinedButton(
                                onClick = {
                                    PrayerAlarmScheduler.scheduleDeepSleepTestAlarm(context, delaySeconds = 60)
                                    testCountdownSeconds = 60
                                    android.widget.Toast.makeText(
                                        context,
                                        if (isArabic) {
                                            "تم ضبط منبه الاختبار! اقفل شاشة الهاتف الآن؛ سيضيء ويؤذن بعد 60 ثانية 🔔"
                                        } else {
                                            "Test alarm set! Lock your screen now; it will wake and play Athan in 60s 🔔"
                                        },
                                        android.widget.Toast.LENGTH_LONG
                                    ).show()
                                },
                                border = BorderStroke(1.dp, GoldAccent),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = GoldAccent.copy(alpha = 0.14f),
                                    contentColor = GoldAccentLight
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AlarmOn,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (testCountdownSeconds > 0) {
                                        if (isArabic) {
                                            "اقفل الشاشة الآن! سينطلق الأذان التجريبي خلال ${testCountdownSeconds}ث ⏳"
                                        } else {
                                            "Lock screen now! Test Athan fires in ${testCountdownSeconds}s ⏳"
                                        }
                                    } else {
                                        if (isArabic) {
                                            "اختبر منبه السكون العميق عملياً (بعد 60 ثانية والشاشة مقفلة) 🔔"
                                        } else {
                                            "Test Deep-Sleep Alarm Practically (in 60s with screen locked) 🔔"
                                        }
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    // POINT 1: Lock in Recents
                    StepRequirementCard(
                        number = "1",
                        title = if (isArabic) "قفل التطبيق في الشاشة الحديثة 🔒 (الأهم في Infinix)" else "1. Lock App in Recents Screen 🔒",
                        description = if (isArabic) {
                            "افتح قائمة التطبيقات المفتوحة مؤخراً (Recents)، ثم اسحب بطاقة تطبيق «عمر» لأسفل أو اضغط عليها مطولاً واضغط على رمز القفل 🔒 لمنع نظام XOS من قتله عند إطفاء الشاشة."
                        } else {
                            "Open Recent Apps, long-press or pull down the Omar app card, and tap the Lock icon 🔒 so the OS never kills it when the screen turns off."
                        },
                        isDone = point1RecentsLocked,
                        primaryButtonText = if (point1RecentsLocked) {
                            if (isArabic) "تم تأكيد قفل التطبيق ✓" else "Locked Confirmed ✓"
                        } else {
                            if (isArabic) "تأكيد: قمت بقفل التطبيق بالحافظة 🔒" else "Confirm: I Locked the App 🔒"
                        },
                        onPrimaryClick = {
                            val nextState = !point1RecentsLocked
                            OemDeepSleepHelper.setRecentsLockConfirmed(context, nextState)
                            point1RecentsLocked = nextState
                        }
                    )

                    // POINT 2: Unrestricted Battery
                    StepRequirementCard(
                        number = "2",
                        title = if (isArabic) "وضع البطارية «غير مقيد» (Unrestricted) 🔋" else "2. Unrestricted Battery Mode 🔋",
                        description = if (isArabic) {
                            "استثناء تطبيق «عمر» من قيود توفير البطارية لضمان عدم تأخير منبهات الأذان والأذكار أثناء سكون الهاتف."
                        } else {
                            "Exempt Omar app from battery optimizations so Doze mode never delays prayer or Athkar alarms."
                        },
                        isDone = point2BatteryUnrestricted,
                        primaryButtonText = if (point2BatteryUnrestricted) {
                            if (isArabic) "مفعّل (غير مقيد) ✓" else "Unrestricted Active ✓"
                        } else {
                            if (isArabic) "تفعيل البطارية غير المقيدة الآن ⚡" else "Enable Unrestricted Battery ⚡"
                        },
                        onPrimaryClick = {
                            OemDeepSleepHelper.requestUnrestrictedBattery(context)
                        }
                    )

                    // POINT 3: Phone Master / Auto-Start & Power Marathon
                    StepRequirementCard(
                        number = "3",
                        title = if (isArabic) "التشغيل التلقائي وماراثون الطاقة (Phone Master) 🚀" else "3. Auto-Start & Power Marathon (Phone Master) 🚀",
                        description = if (isArabic) {
                            "من تطبيق Phone Master في إنفنكس: فعّل (إدارة التشغيل التلقائي Auto-start) لتطبيق «عمر»، واستثنه من (ماراثون الطاقة Power Marathon)."
                        } else {
                            "In Infinix Phone Master: Enable Auto-start Management for Omar and exclude it from Power Marathon."
                        },
                        isDone = point3AutoStartConfirmed,
                        primaryButtonText = if (isArabic) "فتح مدير الهاتف / التشغيل التلقائي 🚀" else "Open Phone Master / Auto-Start 🚀",
                        onPrimaryClick = {
                            OemDeepSleepHelper.openOemAutoStartOrPhoneMaster(context, isArabic)
                        },
                        secondaryButtonText = if (point3AutoStartConfirmed) {
                            if (isArabic) "تم التأكيد ✓" else "Confirmed ✓"
                        } else {
                            if (isArabic) "تأكيد إتمام التفعيل ✓" else "Mark as Done ✓"
                        },
                        onSecondaryClick = {
                            val nextState = !point3AutoStartConfirmed
                            OemDeepSleepHelper.setAutoStartConfirmed(context, nextState)
                            point3AutoStartConfirmed = nextState
                        }
                    )

                    // POINT 4: Exact Alarms, Lockscreen Overlay & Full-Screen Intent (Android 14+)
                    val point4Done = exactAlarmsAllowed && overlayAllowed && fullScreenIntentAllowed
                    StepRequirementCard(
                        number = "4",
                        title = if (isArabic) "إذن المنبهات الدقيقة وإشعار شاشة القفل 🔔" else "4. Exact Alarms & Full-Screen Alert 🔔",
                        description = if (isArabic) {
                            "السماح بالمنبهات الدقيقة، الظهور فوق التطبيقات، وإذن إشعارات ملء الشاشة (Android 14+) لفتح شاشة الأذان تلقائياً وإضاءة الشاشة عند حلول الوقت."
                        } else {
                            "Allow Exact Alarms, Display Over Other Apps, and Full-Screen Alerts (Android 14+) to wake the lock screen automatically at prayer time."
                        },
                        isDone = point4Done,
                        primaryButtonText = when {
                            !exactAlarmsAllowed -> if (isArabic) "تفعيل إذن المنبهات الدقيقة ⏰" else "Grant Exact Alarms ⏰"
                            !overlayAllowed -> if (isArabic) "تفعيل الظهور فوق التطبيقات 📱" else "Grant Overlay Permission 📱"
                            !fullScreenIntentAllowed -> if (isArabic) "تفعيل إشعار ملء الشاشة 📲" else "Grant Full-Screen Alert 📲"
                            else -> if (isArabic) "الأذونات مفعّلة بالكامل ✓" else "All Permissions Granted ✓"
                        },
                        onPrimaryClick = {
                            when {
                                !exactAlarmsAllowed -> OemDeepSleepHelper.requestExactAlarmPermission(context)
                                !overlayAllowed -> OemDeepSleepHelper.requestOverlayPermission(context)
                                !fullScreenIntentAllowed -> com.example.service.NotificationOrchestrator.openFullScreenIntentSettings(context)
                                else -> OemDeepSleepHelper.openAppDetailsSettings(context)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom Action Button: Refresh & Lock In All Hardware RTC Alarms
                Button(
                    onClick = {
                        PrayerAlarmScheduler.scheduleAllPrayerAlarms(context, force = true)
                        PrayerTimesWorker.schedulePrayerWork(context)
                        PrayerForegroundService.startOrUpdateService(context)
                        refreshAll()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldAccent,
                        contentColor = EmeraldPrimaryDark
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "تنشيط المنبهات العتادية وحفظ الإعدادات ✅" else "Activate Hardware Alarms & Save ✅",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun StepRequirementCard(
    number: String,
    title: String,
    description: String,
    isDone: Boolean,
    primaryButtonText: String,
    onPrimaryClick: () -> Unit,
    secondaryButtonText: String? = null,
    onSecondaryClick: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isDone) Color(0xFF0E3728) else Color(0xFF102A20),
        border = BorderStroke(
            width = 1.dp,
            color = if (isDone) Color(0xFF10B981).copy(alpha = 0.7f) else GoldAccent.copy(alpha = 0.45f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(if (isDone) Color(0xFF10B981) else GoldAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isDone) "✓" else number,
                        color = Color(0xFF071E16),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = title,
                    color = if (isDone) Color(0xFF6EE7B7) else GoldAccentLight,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = description,
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 11.5.sp,
                lineHeight = 16.5.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onPrimaryClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDone && secondaryButtonText == null) Color(0xFF10B981) else GoldAccent,
                        contentColor = Color(0xFF071E16)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                ) {
                    Text(
                        text = primaryButtonText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }

                if (secondaryButtonText != null && onSecondaryClick != null) {
                    OutlinedButton(
                        onClick = onSecondaryClick,
                        border = BorderStroke(
                            1.dp,
                            if (isDone) Color(0xFF10B981) else GoldAccentLight
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            text = secondaryButtonText,
                            color = if (isDone) Color(0xFF6EE7B7) else GoldAccentLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
