package com.example.ui.screens

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.MainActivity
import com.example.R
import com.example.audio.AudioSynthService
import com.example.data.AdminFirebaseRepository
import com.example.model.AdminBroadcastMessage
import com.example.model.AlertScreenType
import com.example.model.AppSettings
import com.example.model.AppTelemetryStats
import com.example.model.DeviceInstallRecord
import com.example.model.PrayerType
import com.example.model.SoundType
import com.example.service.AthkarAlarmReceiver
import com.example.service.AthkarAlarmScheduler
import com.example.service.HourlyDhikrReceiver
import com.example.service.HourlyDhikrScheduler
import com.example.service.PersistentFloatingOverlayService
import com.example.service.PrayerAlarmScheduler
import com.example.service.PrayerNotificationHelper
import com.example.service.PrayerTimesWorker
import com.example.service.QuranReminderScheduler
import com.example.service.SmartAthkarReceiver
import com.example.service.SmartAthkarScheduler
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.widget.OmarWidgetUpdater
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// -------------------------------------------------------------
// TAB 0: TELEMETRY & USERS COUNT
// -------------------------------------------------------------
@Composable
internal fun TelemetryTabContent(
    stats: AppTelemetryStats,
    recentDevices: List<DeviceInstallRecord>,
    onRefresh: () -> Unit,
    onDeleteDevice: (String) -> Unit,
    onDeleteGoogleDevices: () -> Unit
) {
    var showConfirmDeleteGoogleDialog by remember { mutableStateOf(false) }
    var deviceToDelete by remember { mutableStateOf<DeviceInstallRecord?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Summary Header with Refresh
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "إحصائيات المستخدمين المباشرة 📊",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontFamily = CairoFontFamily
                        )
                    )
                    Text(
                        text = "مزامنة لحظية من قاعدة بيانات Firebase Firestore",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.6f))
                    )
                }

                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .size(38.dp)
                        .background(GoldAccent.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = GoldAccent
                    )
                }
            }
        }

        // 4 KPI Stat Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricStatCard(
                        title = "إجمالي التثبيتات والتحميلات",
                        value = "${stats.totalInstalls}",
                        icon = Icons.Default.Download,
                        accentColor = EmeraldPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricStatCard(
                        title = "مرات فتح التطبيق",
                        value = "${stats.totalAppLaunches}",
                        icon = Icons.Default.RocketLaunch,
                        accentColor = GoldAccent,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricStatCard(
                        title = "المستخدمون النشطون اليوم",
                        value = "${stats.activeUsersToday}",
                        icon = Icons.Default.PeopleAlt,
                        accentColor = Color(0xFF00B0FF),
                        modifier = Modifier.weight(1f)
                    )
                    MetricStatCard(
                        title = "حالة اتصال الخادم",
                        value = "متصل 🟢",
                        icon = Icons.Default.CloudDone,
                        accentColor = Color(0xFF00E676),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Recent Devices List Header with Bulk Delete Action
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الأجهزة المتصلة (${recentDevices.size}) 📱",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = GoldAccentLight,
                        fontFamily = CairoFontFamily
                    )
                )

                FilledTonalButton(
                    onClick = { showConfirmDeleteGoogleDialog = true },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Color(0xFFD32F2F).copy(alpha = 0.25f),
                        contentColor = Color(0xFFFF8A80)
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = "حذف أجهزة جوجل والمحاكيات",
                        tint = Color(0xFFFF8A80),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "حذف أجهزة Google والمحاكيات",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = CairoFontFamily
                        )
                    )
                }
            }
        }

        if (recentDevices.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF142436))
                ) {
                    Text(
                        text = "لا توجد أجهزة مسجلة حالياً أو تم حذف أجهزة الاختبار.",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    )
                }
            }
        } else {
            items(recentDevices) { dev ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF142436))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(EmeraldPrimary.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Smartphone,
                                    contentDescription = "Device",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = dev.deviceModel,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                                Text(
                                    text = "${dev.androidVersion} • ${dev.appVersion} ${if (dev.cityName.isNotBlank()) "• ${dev.cityName}" else ""}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.6f))
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val dateStr = if (dev.lastActiveTimestamp > 0) {
                                SimpleDateFormat("MM/dd HH:mm", Locale.getDefault()).format(Date(dev.lastActiveTimestamp))
                            } else "الآن"
                            Text(
                                text = dateStr,
                                style = MaterialTheme.typography.labelSmall.copy(color = GoldAccent)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(
                                onClick = { deviceToDelete = dev },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "حذف هذا الجهاز",
                                    tint = Color(0xFFFF5252),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmation dialog for deleting all Google/emulator devices
    if (showConfirmDeleteGoogleDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDeleteGoogleDialog = false },
            title = {
                Text(
                    text = "حذف أجهزة Google والمحاكيات 🗑️",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = CairoFontFamily,
                        color = Color.White
                    )
                )
            },
            text = {
                Text(
                    text = "هل أنت متأكد من حذف جميع أجهزة Google والمحاكيات (Pixel, sdk_gphone, Generic Emulator) من قاعدة البيانات وتصحيح إحصائيات التثبيت الفعلية؟",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = CairoFontFamily,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDeleteGoogleDialog = false
                        onDeleteGoogleDevices()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Text("تأكيد الحذف الشامل", fontFamily = CairoFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDeleteGoogleDialog = false }) {
                    Text("إلغاء", fontFamily = CairoFontFamily, color = Color.White.copy(alpha = 0.7f))
                }
            },
            containerColor = Color(0xFF142436)
        )
    }

    // Confirmation dialog for deleting a single device record
    if (deviceToDelete != null) {
        val target = deviceToDelete
        AlertDialog(
            onDismissRequest = { deviceToDelete = null },
            title = {
                Text(
                    text = "حذف جهاز من السجلات 🗑️",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = CairoFontFamily,
                        color = Color.White
                    )
                )
            },
            text = {
                Text(
                    text = "هل أنت متأكد من حذف سجل الجهاز (${target?.deviceModel})؟ سيتم إنقاص عدد التثبيتات تلقائياً.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = CairoFontFamily,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = target?.deviceId ?: ""
                        deviceToDelete = null
                        if (id.isNotBlank()) {
                            onDeleteDevice(id)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Text("حذف الجهاز", fontFamily = CairoFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { deviceToDelete = null }) {
                    Text("إلغاء", fontFamily = CairoFontFamily, color = Color.White.copy(alpha = 0.7f))
                }
            },
            containerColor = Color(0xFF142436)
        )
    }
}

@Composable
private fun MetricStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF142436)),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(accentColor, CircleShape)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    fontSize = 22.sp
                )
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp
                )
            )
        }
    }
}

// -------------------------------------------------------------
// TAB 1: BROADCAST NOTIFICATIONS MANAGEMENT
// -------------------------------------------------------------
@Composable
internal fun BroadcastTabContent(
    messages: List<AdminBroadcastMessage>,
    onAddNewMessage: () -> Unit,
    onEditMessage: (AdminBroadcastMessage) -> Unit,
    onToggleActive: (String, Boolean) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onPushLocalNotificationNow: (AdminBroadcastMessage) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Button(
                onClick = onAddNewMessage,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.AddComment, contentDescription = "Add", modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "إرسال إشعار / رسالة عامة جديدة لجميع المستخدمين 📢",
                    fontWeight = FontWeight.Bold,
                    fontFamily = CairoFontFamily
                )
            }
        }

        item {
            Text(
                text = "الإشعارات والرسائل المرسلة (${messages.size})",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = GoldAccentLight,
                    fontFamily = CairoFontFamily
                )
            )
        }

        if (messages.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF142436))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "📢", fontSize = 36.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "لا توجد رسائل عامة حتى الآن",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "اضغط على الزر أعلاه لإرسال أول إشعار أو تنبيه لجميع مستخدمي التطبيق فوراً",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(messages) { msg ->
                BroadcastMessageAdminCard(
                    message = msg,
                    onEdit = { onEditMessage(msg) },
                    onToggleActive = { onToggleActive(msg.id, !msg.isActive) },
                    onDelete = { onDeleteMessage(msg.id) },
                    onPushNow = { onPushLocalNotificationNow(msg) }
                )
            }
        }
    }
}

@Composable
private fun BroadcastMessageAdminCard(
    message: AdminBroadcastMessage,
    onEdit: () -> Unit,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit,
    onPushNow: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF142436)),
        border = BorderStroke(
            1.dp,
            if (message.isActive) GoldAccent.copy(alpha = 0.6f) else Color.Gray.copy(alpha = 0.3f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val emoji = when (message.type) {
                        "alert" -> "⚠️"
                        "blessing" -> "🌙"
                        "dua" -> "🤲"
                        "update" -> "🚀"
                        else -> "📢"
                    }
                    Text(text = emoji, fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = message.titleAr.ifBlank { message.titleEn },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (message.isActive) EmeraldPrimary.copy(alpha = 0.2f) else Color.Red.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = if (message.isActive) "نشط ومفعل 🟢" else "معطل 🔴",
                        color = if (message.isActive) Color(0xFF00E676) else Color(0xFFFF5252),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = message.messageAr.ifBlank { message.messageEn },
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White.copy(alpha = 0.85f),
                    lineHeight = 20.sp
                )
            )

            if (message.actionUrl.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "رابط التوجيه: ${message.actionUrl}",
                    style = MaterialTheme.typography.labelSmall.copy(color = GoldAccent)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons Row (Toggle, Push Now, Edit, Delete)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onToggleActive,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (message.isActive) Color(0xFF37474F) else EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (message.isActive) "إيقاف الظهور" else "تفعيل الظهور",
                            fontSize = 11.sp
                        )
                    }

                    Button(
                        onClick = onPushNow,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0284C7),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = "Push", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "إشعار فوري", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onEdit,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "تعديل", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color(0xFFFF5252)
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 2: APP UPDATE & RELEASE MANAGEMENT
// -------------------------------------------------------------
@Composable
internal fun UpdateReleaseTabContent(
    currentVersionCode: Int,
    currentVersionName: String,
    versionCode: String,
    onVersionCodeChange: (String) -> Unit,
    versionName: String,
    onVersionNameChange: (String) -> Unit,
    downloadUrl: String,
    onDownloadUrlChange: (String) -> Unit,
    apkSizeMb: String,
    onApkSizeMbChange: (String) -> Unit,
    changelogAr: String,
    onChangelogArChange: (String) -> Unit,
    changelogEn: String,
    onChangelogEnChange: (String) -> Unit,
    isMandatory: Boolean,
    onMandatoryChange: (Boolean) -> Unit,
    isPublished: Boolean,
    onPublishedChange: (Boolean) -> Unit,
    onSaveUpdate: () -> Unit,
    onTestDownload: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Current Installed Build Badge
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF142436))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "الإصدار المثبت حالياً",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.6f))
                        )
                        Text(
                            text = "v$currentVersionName (كود: $currentVersionCode)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = GoldAccentLight
                            )
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isPublished) EmeraldPrimary.copy(alpha = 0.2f) else Color(0xFFFFB300).copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = if (isPublished) "التحديث منشور للعامة 🚀" else "وضع التجربة للمطور 🧪",
                            color = if (isPublished) Color(0xFF00E676) else Color(0xFFFFD54F),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Form Fields
        item {
            Text(
                text = "بيانات التحديث الجديد (Firebase Update Config):",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontFamily = CairoFontFamily
                )
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = versionCode,
                    onValueChange = onVersionCodeChange,
                    label = { Text("رقم الإصدار (VersionCode)") },
                    colors = darkTextFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = versionName,
                    onValueChange = onVersionNameChange,
                    label = { Text("اسم الإصدار (VersionName)") },
                    colors = darkTextFieldColors(),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            OutlinedTextField(
                value = downloadUrl,
                onValueChange = onDownloadUrlChange,
                label = { Text("رابط تحميل ملف الـ APK المباشر") },
                placeholder = { Text("https://example.com/app-v2.apk") },
                colors = darkTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = apkSizeMb,
                onValueChange = onApkSizeMbChange,
                label = { Text("حجم ملف التحديث (ميجابايت MB)") },
                colors = darkTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = changelogAr,
                onValueChange = onChangelogArChange,
                label = { Text("سجل التغييرات والتحسينات (عربي)") },
                minLines = 3,
                colors = darkTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = changelogEn,
                onValueChange = onChangelogEnChange,
                label = { Text("سجل التغييرات (إنجليزي - اختياري)") },
                minLines = 2,
                colors = darkTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF142436))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "نشر التحديث لجميع المستخدمين فوراً",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = "إذا كان غير مفعل، سيكون التحديث في وضع التجربة الخاصة بك فقط",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.6f))
                            )
                        }
                        Switch(
                            checked = isPublished,
                            onCheckedChange = onPublishedChange,
                            colors = SwitchDefaults.colors(checkedThumbColor = GoldAccent, checkedTrackColor = EmeraldPrimary)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "تحديث إجباري (Mandatory)",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = "يلزم المستخدم بالتحديث قبل فتح التطبيق",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.6f))
                            )
                        }
                        Switch(
                            checked = isMandatory,
                            onCheckedChange = onMandatoryChange,
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.Red, checkedTrackColor = Color.Red.copy(alpha = 0.5f))
                        )
                    }
                }
            }
        }

        // Action Buttons: Save & Test Download
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onSaveUpdate,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = "Save", modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPublished) "نشر التحديث لجميع المستخدمين في Firebase 🚀" else "حفظ التحديث في وضع التجربة الخاص بي 💾",
                        fontWeight = FontWeight.Bold,
                        fontFamily = CairoFontFamily
                    )
                }

                OutlinedButton(
                    onClick = onTestDownload,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = BorderStroke(1.dp, GoldAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DownloadForOffline, contentDescription = "Test", tint = GoldAccent, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "تجربة وتنزيل التحديث الآن على جهازي للتحقق 🧪",
                        fontFamily = CairoFontFamily
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 3: SYSTEM INFO & SECURITY
// -------------------------------------------------------------
@Composable
internal fun SystemInfoTabContent(
    context: Context,
    repo: AdminFirebaseRepository
) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "معلومات النظام والحزمة ℹ️",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = GoldAccentLight,
                    fontFamily = CairoFontFamily
                )
            )
        }

        val infoItems = listOf(
            Pair("اسم الحزمة (Package Name)", context.packageName),
            Pair("رقم الإصدار (Version Code)", "${BuildConfig.VERSION_CODE}"),
            Pair("اسم الإصدار (Version Name)", BuildConfig.VERSION_NAME),
            Pair("نوع البناء (Build Type)", BuildConfig.BUILD_TYPE),
            Pair("معرف الجهاز الحالي (Device ID)", repo.getOrCreateDeviceId()),
            Pair("رمز المرور السري للوحة (PIN)", repo.getAdminPin()),
            Pair("حالة قاعدة البيانات (Firestore)", "Google Cloud Firestore (Active 🟢)")
        )

        items(infoItems) { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        clipboard.setPrimaryClip(ClipData.newPlainText("Info", item.second))
                        Toast.makeText(context, "تم نسخ: ${item.first}", Toast.LENGTH_SHORT).show()
                    },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF142436))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.first,
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.6f))
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.second,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        tint = GoldAccent.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// BROADCAST MESSAGE EDITOR DIALOG
// -------------------------------------------------------------
@Composable
internal fun BroadcastMessageEditorDialog(
    initialMessage: AdminBroadcastMessage?,
    onDismiss: () -> Unit,
    onSave: (AdminBroadcastMessage) -> Unit
) {
    var titleAr by remember { mutableStateOf(initialMessage?.titleAr ?: "") }
    var titleEn by remember { mutableStateOf(initialMessage?.titleEn ?: "") }
    var messageAr by remember { mutableStateOf(initialMessage?.messageAr ?: "") }
    var messageEn by remember { mutableStateOf(initialMessage?.messageEn ?: "") }
    var selectedType by remember { mutableStateOf(initialMessage?.type ?: "announcement") }
    var isActive by remember { mutableStateOf(initialMessage?.isActive ?: true) }
    var actionUrl by remember { mutableStateOf(initialMessage?.actionUrl ?: "") }
    var targetMaxVersionCode by remember { mutableStateOf("${initialMessage?.targetMaxVersionCode ?: 0}") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialMessage == null) "إرسال إشعار عام جديد 📢" else "تعديل الإشعار ✏️",
                fontWeight = FontWeight.Bold,
                color = GoldAccentLight,
                fontFamily = CairoFontFamily
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = titleAr,
                    onValueChange = { titleAr = it },
                    label = { Text("عنوان الإشعار (عربي)") },
                    placeholder = { Text("مثال: تهنئة بحلول شهر رمضان المبارك 🌙") },
                    colors = darkTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = messageAr,
                    onValueChange = { messageAr = it },
                    label = { Text("نص الرسالة (عربي)") },
                    minLines = 3,
                    colors = darkTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = actionUrl,
                    onValueChange = { actionUrl = it },
                    label = { Text("رابط اختياري (Action URL)") },
                    placeholder = { Text("https://...") },
                    colors = darkTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = targetMaxVersionCode,
                    onValueChange = { targetMaxVersionCode = it },
                    label = { Text("أقصى كود إصدار مستهدف (0 للكل)") },
                    placeholder = { Text("0") },
                    colors = darkTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "تفعيل الإشعار لجميع الأجهزة",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = GoldAccent, checkedTrackColor = EmeraldPrimary)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (titleAr.isNotBlank() && messageAr.isNotBlank()) {
                        val msg = AdminBroadcastMessage(
                            id = initialMessage?.id ?: "",
                            titleAr = titleAr.trim(),
                            titleEn = titleEn.trim(),
                            messageAr = messageAr.trim(),
                            messageEn = messageEn.trim(),
                            type = selectedType,
                            isActive = isActive,
                            actionUrl = actionUrl.trim(),
                            targetMaxVersionCode = targetMaxVersionCode.toIntOrNull() ?: 0
                        )
                        onSave(msg)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color.Black)
            ) {
                Text("حفظ ونشر", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", color = Color.White)
            }
        },
        containerColor = Color(0xFF0F2634)
    )
}

@Composable
private fun darkTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = GoldAccent,
    unfocusedBorderColor = Color.Gray,
    focusedLabelColor = GoldAccent,
    unfocusedLabelColor = Color.LightGray
)

@Composable
internal fun CountriesTabContent(
    repo: AdminFirebaseRepository,
    scope: kotlinx.coroutines.CoroutineScope
) {
    val context = LocalContext.current
    val countries by repo.observeCountries().collectAsState(initial = emptyList())

    var showAddDialog by remember { mutableStateOf(false) }
    var editingCountry by remember { mutableStateOf<AdminFirebaseRepository.CountryRecord?>(null) }

    var countryAr by remember { mutableStateOf("") }
    var countryEn by remember { mutableStateOf("") }
    var cityNameAr by remember { mutableStateOf("") }
    var cityNameEn by remember { mutableStateOf("") }
    var timezone by remember { mutableStateOf("Asia/Riyadh") }

    LaunchedEffect(editingCountry) {
        val editing = editingCountry
        if (editing != null) {
            countryAr = editing.countryAr
            countryEn = editing.countryEn
            cityNameAr = editing.cityNameAr
            cityNameEn = editing.cityNameEn
            timezone = editing.timezone
        } else {
            countryAr = ""
            countryEn = ""
            cityNameAr = ""
            cityNameEn = ""
            timezone = "Asia/Riyadh"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07131D))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "إدارة الدول والمدن في قاعدة البيانات 🌍",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = GoldAccentLight,
                        fontFamily = CairoFontFamily
                    )
                )
                Text(
                    text = "إضافة أو تعديل الدول والمدن المتزامنة عبر Firestore",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFA0AEC0))
                )
            }
            Button(
                onClick = {
                    editingCountry = null
                    showAddDialog = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color(0xFF0F2634)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("إضافة دولة/مدينة", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(countries, key = { it.id }) { record ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2634)),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${record.countryAr} (${record.countryEn})",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "المدينة: ${record.cityNameAr} • المنطقة الزمنية: ${record.timezone}",
                                style = MaterialTheme.typography.bodySmall.copy(color = GoldAccentLight)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = {
                                    editingCountry = record
                                    showAddDialog = true
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = GoldAccent)
                            }
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        val result = repo.deleteCountryRecord(record.id)
                                        if (result.isSuccess) {
                                            Toast.makeText(context, "تم حذف ${record.countryAr} بنجاح", Toast.LENGTH_SHORT).show()
                                        } else {
                                            val err = result.exceptionOrNull()?.localizedMessage ?: "فشل الحذف"
                                            Toast.makeText(context, "فشل حذف الدولة: $err", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    text = if (editingCountry == null) "إضافة دولة ومدينتها" else "تعديل الدولة والمدينة",
                    color = GoldAccentLight,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = countryAr,
                        onValueChange = { countryAr = it },
                        label = { Text("اسم الدولة بالعربية") },
                        singleLine = true,
                        colors = darkTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = countryEn,
                        onValueChange = { countryEn = it },
                        label = { Text("اسم الدولة بالإنجليزية (Country En)") },
                        singleLine = true,
                        colors = darkTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = cityNameAr,
                        onValueChange = { cityNameAr = it },
                        label = { Text("اسم المدينة بالعربية") },
                        singleLine = true,
                        colors = darkTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = cityNameEn,
                        onValueChange = { cityNameEn = it },
                        label = { Text("اسم المدينة بالإنجليزية (City En)") },
                        singleLine = true,
                        colors = darkTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = timezone,
                        onValueChange = { timezone = it },
                        label = { Text("المنطقة الزمنية (Timezone e.g. Asia/Riyadh)") },
                        singleLine = true,
                        colors = darkTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (countryAr.isNotBlank() && cityNameAr.isNotBlank()) {
                            scope.launch {
                                val newRecord = AdminFirebaseRepository.CountryRecord(
                                    id = editingCountry?.id ?: "",
                                    countryAr = countryAr.trim(),
                                    countryEn = countryEn.trim(),
                                    cityNameAr = cityNameAr.trim(),
                                    cityNameEn = cityNameEn.trim(),
                                    timezone = timezone.trim().ifBlank { "Asia/Riyadh" },
                                    isActive = true
                                )
                                val result = repo.saveCountryRecord(newRecord)
                                if (result.isSuccess) {
                                    Toast.makeText(context, "تم حفظ الدولة والمدينة بنجاح في قاعدة البيانات 🌍", Toast.LENGTH_SHORT).show()
                                    showAddDialog = false
                                } else {
                                    val err = result.exceptionOrNull()?.localizedMessage ?: "فشل الحفظ"
                                    Toast.makeText(context, "فشل حفظ الدولة: $err", Toast.LENGTH_LONG).show()
                                }
                            }
                        } else {
                            Toast.makeText(context, "الرجاء إدخال اسم الدولة والمدينة على الأقل", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color.Black)
                ) {
                    Text("حفظ", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("إلغاء", color = Color.White)
                }
            },
            containerColor = Color(0xFF0F2634)
        )
    }
}

internal fun dispatchAdminSystemNotification(
    context: Context,
    msg: AdminBroadcastMessage,
    settings: AppSettings
) {
    try {
        val channelId = "admin_broadcast_channel"
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "إشعارات وتنبيهات الإدارة",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات هامة وتنبيهات من لوحة التحكم"
                enableVibration(true)
            }
            nm.createNotificationChannel(channel)
        }

        val notifTitle = msg.titleAr.ifBlank { msg.titleEn.ifBlank { "إشعار من التطبيق 📢" } }
        val notifBody = msg.messageAr.ifBlank { msg.messageEn }
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("EXTRA_OPEN_DHIKR_DIALOG", true)
            putExtra("EXTRA_DHIKR_TITLE", notifTitle)
            putExtra("EXTRA_DHIKR_TEXT", notifBody)
            putExtra("EXTRA_DHIKR_SOURCE", "مؤذن عمر للمواقيت والقرآن الكريم 🕌")
        }
        val pi = PendingIntent.getActivity(
            context,
            msg.id.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(msg.titleAr.ifBlank { msg.titleEn.ifBlank { "إشعار من التطبيق 📢" } })
            .setContentText(msg.messageAr.ifBlank { msg.messageEn })
            .setStyle(NotificationCompat.BigTextStyle().bigText(msg.messageAr.ifBlank { msg.messageEn }))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        nm.notify((System.currentTimeMillis() % 100000).toInt(), notification)
        AudioSynthService.playSoundWithContext(context, settings.generalNotificationSound, settings.notificationVolume)
    } catch (_: Exception) {
    }
}

// -------------------------------------------------------------
// TAB 0: ADMIN LIVE CONTROL, VARIED MUEZZIN & ALERTS LAB
// -------------------------------------------------------------
@Composable
internal fun AdminLiveControlAndLabTab(
    context: Context,
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit,
    onDismissAdminPanel: () -> Unit
) {
    var variedDayPreviewSeed by remember { mutableIntStateOf(0) }
    val pm = remember(context) { context.getSystemService(Context.POWER_SERVICE) as? PowerManager }
    var isIgnoringBatteryOpt by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                pm?.isIgnoringBatteryOptimizations(context.packageName) == true
            } else true
        )
    }
    val alarmManager = remember(context) { context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager }
    var canScheduleExactAlarms by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager?.canScheduleExactAlarms() == true
            } else true
        )
    }
    var canDrawOverlays by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Settings.canDrawOverlays(context)
            } else true
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Live Alert Screens & Synchronized Lyrics Testing Lab
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF132638)),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(15.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Mosque, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "مختبر شاشات التنبيه والأذان المتزامن 🕌🎙️",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GoldAccentLight,
                                    fontFamily = CairoFontFamily
                                )
                            )
                            Text(
                                text = "معاينة فورية لشاشات الأذان والإقامة وقيام الليل مع كلمات الأذان وعدم إطفاء الشاشة",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.7f))
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val sound = settings.resolveAthanSoundForPrayer(PrayerType.FAJR, variedDayPreviewSeed)
                                AudioSynthService.playSoundWithContext(context, sound, settings.azanVolume)
                                AudioSynthService.emitPrayerAlertEvent(
                                    prayerType = PrayerType.FAJR,
                                    alertScreenType = AlertScreenType.ATHAN,
                                    timestamp = System.currentTimeMillis(),
                                    resolvedSound = sound
                                )
                                onDismissAdminPanel()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 10.dp, horizontal = 6.dp)
                        ) {
                            Text("🌅 شاشة أذان الفجر", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                variedDayPreviewSeed++
                                val sound = settings.resolveAthanSoundForPrayer(PrayerType.DHUHR, variedDayPreviewSeed)
                                AudioSynthService.playSoundWithContext(context, sound, settings.azanVolume)
                                AudioSynthService.emitPrayerAlertEvent(
                                    prayerType = PrayerType.DHUHR,
                                    alertScreenType = AlertScreenType.ATHAN,
                                    timestamp = System.currentTimeMillis(),
                                    resolvedSound = sound
                                )
                                onDismissAdminPanel()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color(0xFF0A1926)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 10.dp, horizontal = 6.dp)
                        ) {
                            Text("🕌 أذان الظهر المتنوع", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                AudioSynthService.playSoundWithContext(context, SoundType.IQAMA_FULL, settings.azanVolume)
                                AudioSynthService.emitPrayerAlertEvent(
                                    prayerType = PrayerType.ASR,
                                    alertScreenType = AlertScreenType.IQAMA,
                                    timestamp = System.currentTimeMillis(),
                                    resolvedSound = SoundType.IQAMA_FULL
                                )
                                onDismissAdminPanel()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7), contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 10.dp, horizontal = 6.dp)
                        ) {
                            Text("🕋 شاشة الإقامة", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                AudioSynthService.playSoundWithContext(context, settings.generalNotificationSound, settings.notificationVolume)
                                AudioSynthService.emitPrayerAlertEvent(
                                    prayerType = PrayerType.MAGHRIB,
                                    alertScreenType = AlertScreenType.APPROACHING_PRAYER,
                                    timestamp = System.currentTimeMillis() + 10 * 60_000L,
                                    resolvedSound = settings.generalNotificationSound
                                )
                                onDismissAdminPanel()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706), contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 10.dp, horizontal = 6.dp)
                        ) {
                            Text("⏳ اقتراب الصلاة", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = {
                            AudioSynthService.playSoundWithContext(context, settings.qiyamAlarmSound, settings.azanVolume)
                            AudioSynthService.emitPrayerAlertEvent(
                                prayerType = PrayerType.FAJR,
                                alertScreenType = AlertScreenType.QIYAM_ALARM,
                                timestamp = System.currentTimeMillis(),
                                resolvedSound = settings.qiyamAlarmSound
                            )
                            onDismissAdminPanel()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5), contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 11.dp)
                    ) {
                        Text("🌙 تجربة شاشة منبه قيام الليل والثلث الأخير (كاملة الشاشة)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 2. Live Background Notification Triggers
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF132638)),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(15.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "إطلاق إشعارات الخلفية الفورية 🔔",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    fontFamily = CairoFontFamily
                                )
                            )
                            Text(
                                text = "اختبار فوري لإشعارات النظام بالصوت المخصص دون انتظار الوقت المجدول",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.7f))
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                SmartAthkarReceiver.showSmartNotification(
                                    context = context,
                                    isArabic = settings.language == com.example.model.AppLanguage.ARABIC,
                                    smartSettings = settings.smartAthkarSettings,
                                    triggerType = "TEST"
                                )
                                Toast.makeText(context, "تم إرسال إشعار الأذكار الذكية فوراً 🔔", Toast.LENGTH_SHORT).show()
                            },
                            border = BorderStroke(1.dp, GoldAccent),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("✨ ذكر ذكي فوري", color = GoldAccentLight, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                HourlyDhikrReceiver.showHourlyNotification(
                                    context = context,
                                    isArabic = settings.language == com.example.model.AppLanguage.ARABIC,
                                    playSound = true
                                )
                                Toast.makeText(context, "تم إرسال إشعار التسبيح كل ساعة 🔔", Toast.LENGTH_SHORT).show()
                            },
                            border = BorderStroke(1.dp, Color(0xFF34D399)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("📿 تسبيح الساعة", color = Color(0xFF34D399), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(context, AthkarAlarmReceiver::class.java).apply {
                                    action = AthkarAlarmScheduler.ACTION_MORNING_ATHKAR
                                }
                                context.sendBroadcast(intent)
                                Toast.makeText(context, "تم إرسال إشعار أذكار الصباح 🌅", Toast.LENGTH_SHORT).show()
                            },
                            border = BorderStroke(1.dp, Color(0xFF38BDF8)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("🌅 أذكار الصباح", color = Color(0xFF38BDF8), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                PrayerNotificationHelper.showPrayerReminderNotification(context, PrayerType.FAJR)
                                AudioSynthService.playSoundWithContext(context, settings.qiyamAlarmSound, settings.notificationVolume)
                                Toast.makeText(context, "تم إرسال إشعار وصوت قيام الليل والفجر 🌙", Toast.LENGTH_SHORT).show()
                            },
                            border = BorderStroke(1.dp, Color(0xFFA78BFA)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("🌙 إشعار القيام", color = Color(0xFFA78BFA), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3. Master Feature Switches Connected to SettingsDataStore & Services
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF132638)),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(15.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "تفعيل وإدارة ميزات التطبيق الحية ⚙️",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = GoldAccentLight,
                            fontFamily = CairoFontFamily
                        )
                    )

                    AdminFeatureSwitchRow(
                        title = "الأذان المتنوع للصلوات اليومية (الظهر، العصر، المغرب، العشاء)",
                        subtitle = "تدوير تلقائي بين (${settings.getVariedAthanPool().size}) مؤذنين مع بقاء الفجر مستقلاً",
                        checked = settings.isVariedAthanEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(isVariedAthanEnabled = it)) }
                    )

                    AdminFeatureSwitchRow(
                        title = "الأذان المتنوع لصلاة الفجر المستقل",
                        subtitle = "تدوير مخصص بين مؤذني الفجر (الصلاة خير من النوم)",
                        checked = settings.isVariedFajrAthanEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(isVariedFajrAthanEnabled = it)) }
                    )

                    AdminFeatureSwitchRow(
                        title = "منع إطفاء أو انقطاع الشاشة أثناء الأذان والتنبيه",
                        subtitle = "إبقاء الشاشة مضيئة بالكامل طوال فترة الأذان والإقامة",
                        checked = settings.isKeepScreenOnDuringAlert,
                        onCheckedChange = { onUpdateSettings(settings.copy(isKeepScreenOnDuringAlert = it)) }
                    )

                    AdminFeatureSwitchRow(
                        title = "كتابة كلمات الأذان متزامنة مع المؤذن + الترديد المسنون",
                        subtitle = "عرض حي للعبارة التي ينطقها المؤذن وما يقال خلفه",
                        checked = settings.isLiveAthanLyricsEnabled,
                        onCheckedChange = {
                            onUpdateSettings(settings.copy(isLiveAthanLyricsEnabled = it, isSunnahResponseShown = it))
                        }
                    )

                    AdminFeatureSwitchRow(
                        title = "تشغيل دعاء الوسيلة تلقائياً فور انتهاء الأذان",
                        subtitle = "اللهم رب هذه الدعوة التامة والصلاة القائمة...",
                        checked = settings.playDuaAfterAthanAutomatically,
                        onCheckedChange = { onUpdateSettings(settings.copy(playDuaAfterAthanAutomatically = it)) }
                    )

                    AdminFeatureSwitchRow(
                        title = "إشعارات الأذكار الذكية بالخلفية",
                        subtitle = "إرسال أذكار دورية حتى والتطبيق مغلق تماماً",
                        checked = settings.smartAthkarSettings.isEnabled,
                        onCheckedChange = {
                            onUpdateSettings(
                                settings.copy(smartAthkarSettings = settings.smartAthkarSettings.copy(isEnabled = it))
                            )
                        }
                    )

                    AdminFeatureSwitchRow(
                        title = "التذكير الصوتي بالذكر كل ساعة",
                        subtitle = "صوت: ${settings.hourlyDhikrSound.titleAr}",
                        checked = settings.isHourlyDhikrEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(isHourlyDhikrEnabled = it)) }
                    )

                    AdminFeatureSwitchRow(
                        title = "منبه قيام الليل والثلث الأخير",
                        subtitle = "صوت المنبه: ${settings.qiyamAlarmSound.titleAr}",
                        checked = settings.isQiyamNightReminderEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(isQiyamNightReminderEnabled = it)) }
                    )

                    AdminFeatureSwitchRow(
                        title = "الذكر العائم فوق الشاشة (Floating Dhikr)",
                        subtitle = "إظهار شريط الأذكار العائم فوق التطبيقات",
                        checked = settings.isFloatingOverlayServiceEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
                                Toast.makeText(context, "يرجى منح إذن الظهور فوق التطبيقات أولاً", Toast.LENGTH_LONG).show()
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                ).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
                                context.startActivity(intent)
                            } else {
                                onUpdateSettings(settings.copy(isFloatingOverlayServiceEnabled = enabled))
                                val serviceIntent = Intent(context, PersistentFloatingOverlayService::class.java)
                                if (enabled) {
                                    ContextCompat.startForegroundService(context, serviceIntent)
                                } else {
                                    context.stopService(serviceIntent)
                                }
                            }
                        }
                    )
                }
            }
        }

        // 4. Background Alarm & Permission Shield
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF132638)),
                border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(15.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "درع ضمان وصول الإشعارات بالخلفية وإصلاح المنبهات 🛡️",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontFamily = CairoFontFamily
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isIgnoringBatteryOpt) "✅ استثناء البطارية مفعل (لا يتوقف بالخلفية)" else "⚠️ قيود البطارية مفعلة (قد تؤخر الإشعارات)",
                            color = if (isIgnoringBatteryOpt) Color(0xFF34D399) else Color(0xFFFBBF24),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        if (!isIgnoringBatteryOpt && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            TextButton(
                                onClick = {
                                    com.example.util.OemDeepSleepHelper.requestUnrestrictedBattery(context)
                                }
                            ) {
                                Text("إصلاح الآن", color = GoldAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (canScheduleExactAlarms) "✅ إذن المنبهات الدقيقة مفعل 100%" else "⚠️ إذن المنبهات الدقيقة غير مفعل",
                            color = if (canScheduleExactAlarms) Color(0xFF34D399) else Color(0xFFFBBF24),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        if (!canScheduleExactAlarms && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            TextButton(
                                onClick = {
                                    try {
                                        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                        }
                                        context.startActivity(intent)
                                    } catch (_: Exception) {}
                                }
                            ) {
                                Text("منح الإذن", color = GoldAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Button(
                        onClick = {
                            PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                            AthkarAlarmScheduler.scheduleAthkarAlarms(context)
                            HourlyDhikrScheduler.scheduleNextHourlyDhikr(context)
                            QuranReminderScheduler.scheduleQuranReminder(context)
                            SmartAthkarScheduler.scheduleAll(context)
                            PrayerTimesWorker.schedulePrayerWork(context)
                            OmarWidgetUpdater.updateAllWidgets(context)
                            isIgnoringBatteryOpt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                pm?.isIgnoringBatteryOptimizations(context.packageName) == true
                            } else true
                            canScheduleExactAlarms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                alarmManager?.canScheduleExactAlarms() == true
                            } else true
                            canDrawOverlays = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                Settings.canDrawOverlays(context)
                            } else true
                            Toast.makeText(
                                context,
                                "✅ تم تنشيط وجدولة جميع منبهات الأذان والقيام والأذكار لـ 7 أيام قادمة بنجاح!",
                                Toast.LENGTH_LONG
                            ).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "إعادة جدولة وتنشيط كافة المنبهات والودجات (7 أيام) ⚡",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            fontFamily = CairoFontFamily
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminFeatureSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0C1A27))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 13.sp
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 11.sp
                )
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF0A1926),
                checkedTrackColor = GoldAccent
            )
        )
    }
}
