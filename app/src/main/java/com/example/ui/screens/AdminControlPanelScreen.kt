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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.data.SettingsDataStore
import com.example.model.AdminBroadcastMessage
import com.example.model.AlertScreenType
import com.example.model.AppSettings
import com.example.model.AppTelemetryStats
import com.example.model.AppUpdateInfo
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
import com.example.util.InAppUpdateManager
import com.example.widget.OmarWidgetUpdater
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminControlPanelScreen(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        android.util.Log.d("AdminPanel", "AdminControlPanelScreen composed!")
    }
    val scope = rememberCoroutineScope()
    val repo = remember { AdminFirebaseRepository.getInstance(context) }
    val updateManager = remember { InAppUpdateManager.getInstance(context) }
    val settingsStore = remember(context) { SettingsDataStore(context) }
    var appSettings by remember { mutableStateOf(settingsStore.loadSettings()) }

    var selectedTab by remember { mutableIntStateOf(0) }

    // Telemetry Stats State
    val stats by repo.observeTelemetryStats().collectAsState(initial = AppTelemetryStats(1L, 1L, 1L))
    val recentDevices by repo.observeRecentDevices().collectAsState(initial = emptyList())

    // Broadcast Messages State
    val allMessages by repo.observeAllBroadcastMessages().collectAsState(initial = emptyList())

    // Update Config State
    val updateConfigPair by repo.observeAppUpdateConfig().collectAsState(initial = Pair(null, false))

    // New/Edit Message Dialog State
    var showMessageDialog by remember { mutableStateOf(false) }
    var editingMessage by remember { mutableStateOf<AdminBroadcastMessage?>(null) }

    // Change PIN Dialog State
    var showChangePinDialog by remember { mutableStateOf(false) }
    var newPinText by remember { mutableStateOf("") }

    // Update form state
    var newVersionCode by remember { mutableStateOf("${updateManager.currentVersionCode + 1}") }
    var newVersionName by remember { mutableStateOf("1.1.0") }
    var newDownloadUrl by remember { mutableStateOf("https://example.com/app-release.apk") }
    var newApkSizeMb by remember { mutableStateOf("28") }
    var newChangelogAr by remember { mutableStateOf("إضافة ميزات جديدة وتحسين الأداء واستقرار التطبيق") }
    var newChangelogEn by remember { mutableStateOf("New features and general performance improvements") }
    var newIsMandatory by remember { mutableStateOf(false) }
    var newIsPublished by remember { mutableStateOf(false) }

    // Sync remote update config to form if available
    LaunchedEffect(updateConfigPair) {
        val remoteInfo = updateConfigPair.first
        if (remoteInfo != null) {
            newVersionCode = "${remoteInfo.versionCode}"
            newVersionName = remoteInfo.versionName
            newDownloadUrl = remoteInfo.downloadUrl
            newApkSizeMb = "${remoteInfo.apkSizeBytes / (1024 * 1024)}"
            newChangelogAr = remoteInfo.changelogAr.joinToString("\n")
            newChangelogEn = remoteInfo.changelogEn.joinToString("\n")
            newIsMandatory = remoteInfo.isMandatory
            newIsPublished = updateConfigPair.second
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "لوحة التحكم السرية 🛡️",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = GoldAccentLight,
                                    fontFamily = CairoFontFamily
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFE53935)
                            ) {
                                Text(
                                    text = "خاص بالمطور",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "إدارة Firebase: المستخدمين، التحديثات، والإشعارات",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.7f))
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showChangePinDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Change PIN",
                            tint = GoldAccent
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Exit",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0A1926)
                )
            )
        },
        containerColor = Color(0xFF0F1E2E)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Admin Navigation Tabs
            val tabs = listOf(
                Pair("التحكم والمختبر 🎛️", Icons.Default.Tune),
                Pair("الإحصائيات 📊", Icons.Default.BarChart),
                Pair("الإشعارات 📢", Icons.Default.Campaign),
                Pair("رفع التحديث 🚀", Icons.Default.SystemUpdate),
                Pair("الدول والمدن 🌍", Icons.Default.Public),
                Pair("النظام ℹ️", Icons.Default.Info)
            )

            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color(0xFF0A1926),
                contentColor = GoldAccent,
                edgePadding = 8.dp
            ) {
                tabs.forEachIndexed { index, pair ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = pair.first,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp,
                                fontFamily = CairoFontFamily
                            )
                        },
                        icon = {
                            Icon(
                                imageVector = pair.second,
                                contentDescription = pair.first,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> AdminLiveControlAndLabTab(
                    context = context,
                    settings = appSettings,
                    onUpdateSettings = { updated ->
                        appSettings = updated
                        settingsStore.saveSettings(updated)
                    },
                    onDismissAdminPanel = onDismiss
                )
                1 -> TelemetryTabContent(
                    stats = stats,
                    recentDevices = recentDevices,
                    onRefresh = {
                        Toast.makeText(context, "الإحصائيات محدثة بشكل تلقائي من Firebase", Toast.LENGTH_SHORT).show()
                    },
                    onDeleteDevice = { deviceId ->
                        scope.launch {
                            val res = repo.deleteDeviceInstallRecord(deviceId)
                            if (res.isSuccess) {
                                Toast.makeText(context, "تم حذف الجهاز من السجلات بنجاح 🗑️", Toast.LENGTH_SHORT).show()
                            } else {
                                val err = res.exceptionOrNull()?.localizedMessage ?: "حدث خطأ غير متوقع"
                                Toast.makeText(context, "فشل حذف الجهاز: $err", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    onDeleteGoogleDevices = {
                        scope.launch {
                            val res = repo.deleteGoogleAndEmulatorDevices()
                            if (res.isSuccess) {
                                val count = res.getOrDefault(0)
                                if (count > 0) {
                                    Toast.makeText(context, "تم حذف $count من أجهزة Google والمحاكيات بنجاح 🗑️", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "لم يتم العثور على أجهزة Google أو محاكيات في قاعدة البيانات ✨", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                val err = res.exceptionOrNull()?.localizedMessage ?: "حدث خطأ غير متوقع"
                                Toast.makeText(context, "فشل حذف الأجهزة: $err", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                )
                2 -> BroadcastTabContent(
                    messages = allMessages,
                    onAddNewMessage = {
                        editingMessage = null
                        showMessageDialog = true
                    },
                    onEditMessage = { msg ->
                        editingMessage = msg
                        showMessageDialog = true
                    },
                    onToggleActive = { msgId, active ->
                        scope.launch {
                            val result = repo.toggleBroadcastActive(msgId, active)
                            if (result.isSuccess) {
                                Toast.makeText(context, if (active) "تم تفعيل الرسالة للمستخدمين 📢" else "تم إيقاف الرسالة", Toast.LENGTH_SHORT).show()
                            } else {
                                val err = result.exceptionOrNull()?.localizedMessage ?: "حدث خطأ غير متوقع"
                                Toast.makeText(context, "فشل تغيير حالة الإشعار: $err", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    onDeleteMessage = { msgId ->
                        scope.launch {
                            val result = repo.deleteBroadcastMessage(msgId)
                            if (result.isSuccess) {
                                Toast.makeText(context, "تم حذف الرسالة بنجاح 🗑️", Toast.LENGTH_SHORT).show()
                            } else {
                                val err = result.exceptionOrNull()?.localizedMessage ?: "حدث خطأ غير متوقع"
                                Toast.makeText(context, "فشل حذف الإشعار: $err", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    onPushLocalNotificationNow = { msg ->
                        dispatchAdminSystemNotification(context, msg, appSettings)
                    }
                )
                3 -> UpdateReleaseTabContent(
                    currentVersionCode = updateManager.currentVersionCode,
                    currentVersionName = updateManager.currentVersionName,
                    versionCode = newVersionCode,
                    onVersionCodeChange = { newVersionCode = it },
                    versionName = newVersionName,
                    onVersionNameChange = { newVersionName = it },
                    downloadUrl = newDownloadUrl,
                    onDownloadUrlChange = { newDownloadUrl = it },
                    apkSizeMb = newApkSizeMb,
                    onApkSizeMbChange = { newApkSizeMb = it },
                    changelogAr = newChangelogAr,
                    onChangelogArChange = { newChangelogAr = it },
                    changelogEn = newChangelogEn,
                    onChangelogEnChange = { newChangelogEn = it },
                    isMandatory = newIsMandatory,
                    onMandatoryChange = { newIsMandatory = it },
                    isPublished = newIsPublished,
                    onPublishedChange = { newIsPublished = it },
                    onSaveUpdate = {
                        val code = newVersionCode.toIntOrNull() ?: (updateManager.currentVersionCode + 1)
                        val sizeBytes = (newApkSizeMb.toLongOrNull() ?: 25L) * 1024 * 1024
                        val listAr = newChangelogAr.split("\n").filter { it.isNotBlank() }
                        val listEn = newChangelogEn.split("\n").filter { it.isNotBlank() }

                        scope.launch {
                            val result = repo.publishAppUpdate(
                                versionCode = code,
                                versionName = newVersionName.trim(),
                                downloadUrl = newDownloadUrl.trim(),
                                apkSizeBytes = sizeBytes,
                                changelogAr = if (listAr.isEmpty()) listOf("تحديث جديد") else listAr,
                                changelogEn = if (listEn.isEmpty()) listOf("New update") else listEn,
                                isMandatory = newIsMandatory,
                                isPublished = newIsPublished
                            )
                            if (result.isSuccess) {
                                Toast.makeText(
                                    context,
                                    if (newIsPublished) "🚀 تم نشر التحديث لجميع المستخدمين في قاعدة البيانات!" else "💾 تم حفظ بيانات التحديث (وضع التجربة للمطور)",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                val err = result.exceptionOrNull()?.localizedMessage ?: "حدث خطأ غير معروف"
                                Toast.makeText(context, "حدث خطأ أثناء النشر في Firebase: $err", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    onTestDownload = {
                        scope.launch {
                            Toast.makeText(context, "جاري فحص وتنزيل التحديث تجريبياً...", Toast.LENGTH_SHORT).show()
                            updateManager.checkForUpdates(newDownloadUrl.ifBlank { null })
                        }
                    }
                )
                4 -> CountriesTabContent(
                    repo = repo,
                    scope = scope
                )
                5 -> SystemInfoTabContent(
                    context = context,
                    repo = repo
                )
            }
        }
    }

    // Modal to Add / Edit Broadcast Message
    if (showMessageDialog) {
        BroadcastMessageEditorDialog(
            initialMessage = editingMessage,
            onDismiss = { showMessageDialog = false },
            onSave = { messageToSave ->
                scope.launch {
                    val result = repo.saveBroadcastMessage(messageToSave)
                    if (messageToSave.isActive) {
                        dispatchAdminSystemNotification(context, messageToSave, appSettings)
                    }
                    if (result.isSuccess) {
                        Toast.makeText(context, "تم حفظ ونشر الإشعار بنجاح وإرساله للنظام 📢", Toast.LENGTH_SHORT).show()
                        showMessageDialog = false
                    } else {
                        Toast.makeText(context, "تم إرسال الإشعار محلياً للنظام 🔔", Toast.LENGTH_SHORT).show()
                        showMessageDialog = false
                    }
                }
            }
        )
    }

    // Modal to Change Secret PIN
    if (showChangePinDialog) {
        AlertDialog(
            onDismissRequest = { showChangePinDialog = false },
            title = {
                Text(
                    text = "تغيير رمز المرور السري (PIN)",
                    fontWeight = FontWeight.Bold,
                    color = GoldAccentLight,
                    fontFamily = CairoFontFamily
                )
            },
            text = {
                Column {
                    Text(
                        text = "الرمز الحالي: ${repo.getAdminPin()}\nأدخل الرمز السري الجديد المكون من 4 أرقام أو أكثر:",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newPinText,
                        onValueChange = { newPinText = it },
                        placeholder = { Text("مثال: 1990 أو 7788") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = GoldAccent,
                            unfocusedBorderColor = Color.Gray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPinText.isNotBlank()) {
                            repo.updatePin(newPinText)
                            Toast.makeText(context, "تم حفظ الرمز السري الجديد بنجاح", Toast.LENGTH_SHORT).show()
                            showChangePinDialog = false
                            newPinText = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color.Black)
                ) {
                    Text("حفظ الرمز")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangePinDialog = false }) {
                    Text("إلغاء", color = Color.White)
                }
            },
            containerColor = Color(0xFF0F2634)
        )
    }
}

