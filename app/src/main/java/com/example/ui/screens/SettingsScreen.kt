package com.example.ui.screens

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon as AndroidIcon
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.MainActivity
import com.example.R
import com.example.data.SettingsDataStore
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.DevicePerformanceTier
import com.example.model.PrayerType
import com.example.model.SoundType
import com.example.service.AthkarAlarmScheduler
import com.example.service.HourlyDhikrScheduler
import com.example.service.PersistentFloatingOverlayService
import com.example.service.PrayerAlarmScheduler
import com.example.ui.components.AppShareDialog
import com.example.ui.components.AudioLibraryDialog
import com.example.ui.components.CalculationMethodPickerDialog
import com.example.ui.components.ConfirmResetSettingsDialog
import com.example.ui.components.DevicePerformanceOnboardingDialog
import com.example.ui.components.InAppUpdateDialog
import com.example.ui.components.ManualOffsetsDialog
import com.example.ui.components.MinuteDurationControl
import com.example.ui.components.MuezzinMultiSelectDialog
import com.example.ui.components.NotificationVoicePickerDialog
import com.example.ui.components.PrayerCustomizationDialog
import com.example.ui.components.PrivacyPolicyAndPermissionsDialog
import com.example.ui.components.QuickSetupWizardDialog
import com.example.ui.components.SettingsQuickAccessBanner
import com.example.ui.components.SmartAthkarSettingsDialog
import com.example.ui.components.TawashihPoolDialog
import com.example.ui.screens.settings.AlertsAthkarSettingsSections
import com.example.ui.screens.settings.AppearanceSettingsSections
import com.example.ui.screens.settings.PrayerAzanSettingsSections
import com.example.ui.screens.settings.SystemBackupSettingsSections
import com.example.ui.screens.settings.WidgetsOverlaySettingsSections
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.AppShareHelper
import com.example.util.BackupRestoreManager
import com.example.util.HapticHelper
import com.example.util.InAppUpdateManager
import com.example.widget.OmarWidgetUpdater
import java.time.LocalDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class SettingsCategory(
    val titleAr: String,
    val titleEn: String,
    val icon: ImageVector
) {
    PRAYER_AZAN("الأذان والمواقيت", "Azan & Times", Icons.Default.Mosque),
    ALERTS_ATHKAR("الأذكار والسنن", "Athkar & Sunnah", Icons.Default.NotificationsActive),
    APPEARANCE("المظهر والخطوط", "Appearance", Icons.Default.Palette),
    WIDGETS_OVERLAY("الإشعار والودجت", "Widgets & Bar", Icons.Default.Widgets),
    SYSTEM_BACKUP("الصحة والنسخ", "Health & Backup", Icons.Default.Tune)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    onUpdateSettings: (AppSettings) -> Unit,
    onOpenCitySelector: () -> Unit,
    onRequestLocation: () -> Unit,
    onPlaySoundPreview: (SoundType) -> Unit,
    onSendTestHourlyNotification: () -> Unit,
    onSendTestDailyQuranNotification: () -> Unit = {},
    onBack: () -> Unit = {},
    onTestAzanOverlay: () -> Unit = {},
    onOpenAdminPanel: () -> Unit = {},
    onShowWelcomeDialog: () -> Unit = {},
    onShowWhatsNewDialog: () -> Unit = {},
    isLocating: Boolean = false,
    scrollState: ScrollState = rememberScrollState(),
    initialCategory: SettingsCategory = SettingsCategory.PRAYER_AZAN,
    onCategoryChanged: (SettingsCategory) -> Unit = {}
) {
    val context = LocalContext.current
    val isArabic = settings.language == AppLanguage.ARABIC
    val isDark = settings.isDarkTheme
    val accentColor = if (isDark) GoldAccent else EmeraldPrimary

    val updateManager = remember { InAppUpdateManager.getInstance(context) }
    val updateState by updateManager.updateState.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    // Modal Dialog States
    var showUpdateDialog by remember { mutableStateOf(false) }
    var showMuezzinDialog by remember { mutableStateOf(false) }
    var showCalcMethodDialog by remember { mutableStateOf(false) }
    var showManualOffsetDialog by remember { mutableStateOf(false) }
    var selectedPrayerForCustomization by remember { mutableStateOf<PrayerType?>(null) }
    var showTawashihDialog by remember { mutableStateOf(false) }
    var showSmartAthkarDialog by remember { mutableStateOf(false) }
    var showAudioLibraryDialog by remember { mutableStateOf(false) }
    var showNotificationVoiceDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showDevicePerformanceDialog by remember { mutableStateOf(false) }
    var showAppShareDialog by remember { mutableStateOf(false) }
    var showPrivacyPolicyDialog by remember { mutableStateOf(false) }
    var showQuickSetupWizard by remember { mutableStateOf(false) }

    val exportBackupFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val json = BackupRestoreManager.exportAppDataAsJson(context)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                Toast.makeText(
                    context,
                    if (isArabic) "تم حفظ ملف النسخة الاحتياطية بنجاح" else "Backup file saved successfully",
                    Toast.LENGTH_LONG
                ).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val importBackupFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val jsonText = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                if (jsonText.isNotBlank() && BackupRestoreManager.importAppDataFromJson(context, jsonText)) {
                    val reloaded = SettingsDataStore(context).loadSettings()
                    onUpdateSettings(reloaded)
                    OmarWidgetUpdater.updateAllWidgets(context)
                    Toast.makeText(
                        context,
                        if (isArabic) "تمت استعادة البيانات من الملف وتطبيق الإعدادات" else "Data & settings restored from file",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    Toast.makeText(
                        context,
                        if (isArabic) "الملف المختار لا يحتوي على نسخة احتياطية صالحة" else "Selected file is not a valid backup JSON",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Search & Category Filtering
    var isSearchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }

    BackHandler(enabled = true) {
        if (isSearchActive) {
            isSearchActive = false
            searchQuery = ""
        } else {
            onBack()
        }
    }

    val q = searchQuery.trim().lowercase()
    val isSearching = q.isNotEmpty()
    val showCategory: (SettingsCategory, Array<out String>) -> Boolean = { cat, keywords ->
        if (isSearching) keywords.any { it.lowercase().contains(q) }
        else selectedCategory == cat
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // =====================================================================
        // 1. HEADER + EXPANDABLE SEARCH + 5 CLEAN CATEGORY TABS
        // =====================================================================
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
                .background(
                    Brush.verticalGradient(
                        if (isDark) listOf(Color(0xFF051324), Color(0xFF0D2847))
                        else listOf(Color(0xFF081B33), Color(0xFF123B63))
                    )
                )
                .padding(top = 8.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.11f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isArabic) "رجوع" else "Back",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isArabic) "الإعدادات" else "Settings",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontSize = 18.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    var completed = false
                                    val job = coroutineScope.launch {
                                        delay(1000L)
                                        HapticHelper.vibrateTick(context)
                                        delay(9000L)
                                        completed = true
                                        HapticHelper.vibrateCompletion(context)
                                        Toast.makeText(
                                            context,
                                            if (isArabic) "جاري فتح لوحة التحكم 🛡️" else "Opening Admin Panel 🛡️",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        onOpenAdminPanel()
                                    }
                                    do {
                                        val event = awaitPointerEvent()
                                        val upOrCancelled = event.changes.all { !it.pressed }
                                    } while (!upOrCancelled && !completed)
                                    job.cancel()
                                }
                            }
                    )
                    Text(
                        text = if (isArabic) "منسّقة بدون تكرار • الأذان، الأذكار، المظهر والنظام"
                        else "Unified & organized • Azan, Athkar, Appearance & Health",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldAccentLight.copy(alpha = 0.88f),
                            fontSize = 11.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = {
                        if (isSearchActive) {
                            isSearchActive = false
                            searchQuery = ""
                        } else {
                            isSearchActive = true
                        }
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (isSearchActive) GoldAccent.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.11f))
                            .border(0.8.dp, if (isSearchActive) GoldAccent else Color.Transparent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSearchActive) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = if (isArabic) "بحث في الإعدادات" else "Search Settings",
                            tint = GoldAccentLight,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = isSearchActive) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (isArabic) "ابحث في أي إعداد (أذان، قبيل الأذان، تواشيح، خط، بطارية)..."
                            else "Search any setting (Azan, Pre-Adhan, Tawashih, Font, Battery)...",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = if (isArabic) "مسح" else "Clear", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = GoldAccent,
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = GoldAccent.copy(alpha = 0.4f),
                        focusedContainerColor = Color.White.copy(alpha = 0.11f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.08f)
                    ),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                    shape = RoundedCornerShape(14.dp)
                )
            }

            if (!isSearching) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SettingsCategory.entries.forEach { category ->
                        val isSelected = selectedCategory == category
                        Surface(
                            onClick = {
                                selectedCategory = category
                                onCategoryChanged(category)
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) GoldAccent else Color.White.copy(alpha = 0.09f),
                            border = BorderStroke(0.8.dp, if (isSelected) GoldAccent else Color.White.copy(alpha = 0.16f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = null,
                                    tint = if (isSelected) Color(0xFF061529) else GoldAccentLight,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (isArabic) category.titleAr else category.titleEn,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = if (isSelected) Color(0xFF061529) else Color.White,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // =====================================================================
        // 2. MAIN DEDUPLICATED & ORGANIZED CONTENT
        // =====================================================================
        Box(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!isSearching) {
                    SettingsQuickAccessBanner(
                        settings = settings,
                        isArabic = isArabic,
                        isDark = isDark,
                        onOpenQuickWizard = { showQuickSetupWizard = true },
                        onQuickCustomizePrayer = { selectedPrayerForCustomization = PrayerType.FAJR },
                        onQuickAudioLibrary = { showAudioLibraryDialog = true },
                        onQuickSmartAthkar = { showSmartAthkarDialog = true },
                        onQuickDevicePerf = { showDevicePerformanceDialog = true },
                        onQuickBackupTab = {
                            selectedCategory = SettingsCategory.SYSTEM_BACKUP
                            onCategoryChanged(SettingsCategory.SYSTEM_BACKUP)
                        }
                    )
                }

                PrayerAzanSettingsSections(
                    context = context,
                    settings = settings,
                    isArabic = isArabic,
                    isDark = isDark,
                    accentColor = accentColor,
                    isAudioPlaying = isAudioPlaying,
                    currentlyPlayingSound = currentlyPlayingSound,
                    isLocating = isLocating,
                    isSearching = isSearching,
                    showCategory = showCategory,
                    onUpdateSettings = onUpdateSettings,
                    onOpenCitySelector = onOpenCitySelector,
                    onRequestLocation = onRequestLocation,
                    onPlaySoundPreview = onPlaySoundPreview,
                    onOpenCalcMethodDialog = { showCalcMethodDialog = true },
                    onOpenManualOffsetDialog = { showManualOffsetDialog = true },
                    onOpenMuezzinDialog = { showMuezzinDialog = true },
                    onOpenAudioLibraryDialog = { showAudioLibraryDialog = true },
                    onOpenTawashihDialog = { showTawashihDialog = true },
                    onSelectPrayerCustomization = { selectedPrayerForCustomization = it },
                    onTestAzanOverlay = onTestAzanOverlay
                )

                AlertsAthkarSettingsSections(
                    context = context,
                    settings = settings,
                    isArabic = isArabic,
                    isDark = isDark,
                    accentColor = accentColor,
                    isAudioPlaying = isAudioPlaying,
                    currentlyPlayingSound = currentlyPlayingSound,
                    isSearching = isSearching,
                    showCategory = showCategory,
                    onUpdateSettings = onUpdateSettings,
                    onOpenNotificationVoiceDialog = { showNotificationVoiceDialog = true },
                    onOpenSmartAthkarDialog = { showSmartAthkarDialog = true }
                )

                AppearanceSettingsSections(
                    settings = settings,
                    isArabic = isArabic,
                    isDark = isDark,
                    accentColor = accentColor,
                    isSearching = isSearching,
                    showCategory = showCategory,
                    onUpdateSettings = onUpdateSettings
                )

                WidgetsOverlaySettingsSections(
                    context = context,
                    settings = settings,
                    isArabic = isArabic,
                    isDark = isDark,
                    accentColor = accentColor,
                    isSearching = isSearching,
                    showCategory = showCategory,
                    onUpdateSettings = onUpdateSettings,
                    onPinWidget = { widgetCls -> OmarWidgetUpdater.requestPinWidget(context, widgetCls, isArabic) },
                    onPinAppShortcut = { requestPinAppShortcut(context, isArabic) }
                )

                SystemBackupSettingsSections(
                    context = context,
                    settings = settings,
                    isArabic = isArabic,
                    isDark = isDark,
                    accentColor = accentColor,
                    isSearching = isSearching,
                    showCategory = showCategory,
                    onUpdateSettings = onUpdateSettings,
                    onOpenDevicePerfDialog = { showDevicePerformanceDialog = true },
                    onExportJsonFile = { exportBackupFileLauncher.launch("omar_islamic_backup_${LocalDate.now()}.json") },
                    onImportJsonFile = { importBackupFileLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                    onCheckUpdates = {
                        showUpdateDialog = true
                        coroutineScope.launch { updateManager.checkForUpdates() }
                    },
                    onOpenShareDialog = { showAppShareDialog = true },
                    onShowWelcomeDialog = onShowWelcomeDialog,
                    onShowWhatsNewDialog = onShowWhatsNewDialog,
                    onOpenPrivacyDialog = { showPrivacyPolicyDialog = true },
                    onOpenResetDialog = { showResetDialog = true }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // =========================================================================
    // 3. MODAL DIALOGS
    // =========================================================================
    if (showResetDialog) {
        ConfirmResetSettingsDialog(
            isArabic = isArabic,
            onConfirm = {
                showResetDialog = false
                onUpdateSettings(AppSettings(language = settings.language))
                Toast.makeText(
                    context,
                    if (isArabic) "تمت استعادة الإعدادات الافتراضية ✅" else "Settings reset to defaults ✅",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onDismiss = { showResetDialog = false }
        )
    }

    if (showMuezzinDialog) {
        MuezzinMultiSelectDialog(
            settings = settings,
            isArabic = isArabic,
            isDark = isDark,
            accentColor = accentColor,
            isAudioPlaying = isAudioPlaying,
            currentlyPlayingSound = currentlyPlayingSound,
            onPlaySoundPreview = onPlaySoundPreview,
            onApply = { updated, isMulti, count ->
                onUpdateSettings(updated)
                showMuezzinDialog = false
                Toast.makeText(
                    context,
                    if (isMulti) (if (isArabic) "تم تفعيل التنويع بين $count مؤذنين" else "Rotating $count Muezzins")
                    else (if (isArabic) "تم اعتماد المؤذن وتطبيقه" else "Default Muezzin applied"),
                    Toast.LENGTH_SHORT
                ).show()
            },
            onDismiss = { showMuezzinDialog = false }
        )
    }

    if (showCalcMethodDialog) {
        CalculationMethodPickerDialog(
            selectedMethod = settings.calculationMethod,
            isArabic = isArabic,
            isDark = isDark,
            onSelect = { method ->
                onUpdateSettings(settings.copy(calculationMethod = method))
                showCalcMethodDialog = false
            },
            onDismiss = { showCalcMethodDialog = false }
        )
    }

    if (showManualOffsetDialog) {
        ManualOffsetsDialog(
            settings = settings,
            isArabic = isArabic,
            onSave = { f, d, a, m, i ->
                onUpdateSettings(
                    settings.copy(fajrOffset = f, dhuhrOffset = d, asrOffset = a, maghribOffset = m, ishaOffset = i)
                )
                showManualOffsetDialog = false
            },
            onDismiss = { showManualOffsetDialog = false }
        )
    }

    if (showNotificationVoiceDialog) {
        NotificationVoicePickerDialog(
            currentSound = settings.generalNotificationSound,
            volume = settings.notificationVolume,
            isArabic = isArabic,
            isDark = isDark,
            accentColor = accentColor,
            isAudioPlaying = isAudioPlaying,
            currentlyPlayingSound = currentlyPlayingSound,
            onSelect = { soundOption ->
                onUpdateSettings(
                    settings.copy(
                        generalNotificationSound = soundOption,
                        smartAthkarSettings = settings.smartAthkarSettings.copy(
                            selectedSound = soundOption,
                            isSoundEnabled = soundOption != SoundType.MUTE
                        )
                    )
                )
            },
            onDismiss = { showNotificationVoiceDialog = false }
        )
    }

    if (showSmartAthkarDialog) {
        SmartAthkarSettingsDialog(
            initialSettings = settings.smartAthkarSettings,
            isArabic = isArabic,
            onSaveSettings = { updatedSmart ->
                onUpdateSettings(
                    settings.copy(
                        smartAthkarSettings = updatedSmart,
                        isQiyamNightReminderEnabled = updatedSmart.isQiyamEnabled,
                        isPostPrayerDhikrPromptEnabled = updatedSmart.isPostPrayerTriggerEnabled
                    )
                )
            },
            onDismiss = { showSmartAthkarDialog = false }
        )
    }

    if (showQuickSetupWizard) {
        QuickSetupWizardDialog(
            initialSettings = settings,
            isAudioPlaying = isAudioPlaying,
            currentlyPlayingSound = currentlyPlayingSound,
            isLocating = isLocating,
            onPlaySoundPreview = onPlaySoundPreview,
            onOpenCitySelector = {
                showQuickSetupWizard = false
                onOpenCitySelector()
            },
            onRequestLocation = onRequestLocation,
            onApplySettings = { updated ->
                onUpdateSettings(updated)
                PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                AthkarAlarmScheduler.scheduleAthkarAlarms(context)
                HourlyDhikrScheduler.scheduleNextHourlyDhikr(context)
                OmarWidgetUpdater.updateAllWidgets(context)
                showQuickSetupWizard = false
                Toast.makeText(
                    context,
                    if (isArabic) "تم تطبيق إعدادات المعالج السريع وإعادة جدولة التنبيهات ✅" else "Quick setup applied ✅",
                    Toast.LENGTH_LONG
                ).show()
            },
            onDismiss = { showQuickSetupWizard = false }
        )
    }

    if (showTawashihDialog) {
        TawashihPoolDialog(
            settings = settings,
            isArabic = isArabic,
            isDark = isDark,
            accentColor = accentColor,
            isAudioPlaying = isAudioPlaying,
            currentlyPlayingSound = currentlyPlayingSound,
            onPlaySoundPreview = onPlaySoundPreview,
            onSave = { primary, isMulti, csv ->
                onUpdateSettings(
                    settings.copy(
                        selectedTawashihSound = primary,
                        isVariedTawashihEnabled = isMulti,
                        tawashihPoolIds = csv
                    )
                )
                PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                showTawashihDialog = false
            },
            onDismiss = { showTawashihDialog = false }
        )
    }

    if (showAudioLibraryDialog) {
        AudioLibraryDialog(
            isArabic = isArabic,
            isAudioPlaying = isAudioPlaying,
            currentlyPlayingSound = currentlyPlayingSound,
            onPlaySound = onPlaySoundPreview,
            onStopSound = { onPlaySoundPreview(SoundType.MUTE) },
            onDismiss = { showAudioLibraryDialog = false }
        )
    }

    selectedPrayerForCustomization?.let { prayer ->
        PrayerCustomizationDialog(
            prayerType = prayer,
            currentSetting = settings.getSettingForPrayer(prayer),
            isArabic = isArabic,
            isAudioPlaying = isAudioPlaying,
            currentlyPlayingSound = currentlyPlayingSound,
            onPlayPreview = onPlaySoundPreview,
            onSaveSetting = { updatedSingle ->
                onUpdateSettings(settings.updateSettingForPrayer(prayer, updatedSingle))
                PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
            },
            onApplyToAllPrayers = { updatedSingle ->
                var merged = settings
                listOf(PrayerType.FAJR, PrayerType.DHUHR, PrayerType.ASR, PrayerType.MAGHRIB, PrayerType.ISHA).forEach { target ->
                    val existing = merged.getSettingForPrayer(target)
                    val adapted = if (target == prayer) {
                        updatedSingle
                    } else if (target == PrayerType.FAJR || prayer == PrayerType.FAJR) {
                        updatedSingle.copy(
                            prayerType = target,
                            selectedAthanSound = existing.selectedAthanSound,
                            athanPoolCsv = existing.athanPoolCsv
                        )
                    } else {
                        updatedSingle.copy(prayerType = target)
                    }
                    merged = merged.updateSettingForPrayer(target, adapted)
                }
                onUpdateSettings(merged)
                PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                Toast.makeText(
                    context,
                    if (isArabic) "تم تطبيق إعدادات الصوت على جميع الصلوات" else "Applied to all prayers",
                    Toast.LENGTH_SHORT
                ).show()
            },
            appSettings = settings,
            onUpdateAppSettings = { merged ->
                onUpdateSettings(merged)
                PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
            },
            onDismiss = { selectedPrayerForCustomization = null }
        )
    }

    if (showUpdateDialog) {
        InAppUpdateDialog(
            updateState = updateState,
            isArabic = isArabic,
            onDismiss = {
                showUpdateDialog = false
                updateManager.resetState()
            },
            onStartDownload = { info -> coroutineScope.launch { updateManager.downloadUpdate(info) } },
            onInstallApk = { apkPath ->
                if (updateManager.canInstallApks()) {
                    if (!updateManager.installApk(apkPath)) {
                        Toast.makeText(context, if (isArabic) "تعذر فتح حزمة التثبيت" else "Failed to open APK installer", Toast.LENGTH_LONG).show()
                    }
                } else {
                    Toast.makeText(context, if (isArabic) "يرجى السماح بتثبيت التطبيقات من هذا المصدر" else "Allow install unknown apps", Toast.LENGTH_LONG).show()
                    try { context.startActivity(updateManager.getInstallPermissionIntent()) } catch (_: Exception) { updateManager.installApk(apkPath) }
                }
            }
        )
    }

    if (showDevicePerformanceDialog) {
        Dialog(
            onDismissRequest = { showDevicePerformanceDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            DevicePerformanceOnboardingDialog(
                isArabic = isArabic,
                initialTier = settings.devicePerformanceTier,
                initialOverlayAllowed = settings.isSystemOverlaySupportedAndAllowed,
                isFromSettings = true,
                onConfirmSelection = { selectedTier, allowOverlay ->
                    val shouldStopOverlay = !allowOverlay || selectedTier == DevicePerformanceTier.WEAK
                    if (shouldStopOverlay) {
                        try { context.stopService(Intent(context, PersistentFloatingOverlayService::class.java)) } catch (_: Throwable) {}
                    }
                    onUpdateSettings(
                        settings.copy(
                            devicePerformanceTier = selectedTier,
                            isSystemOverlaySupportedAndAllowed = allowOverlay,
                            hasCompletedDeviceSetup = true,
                            isFloatingOverlayServiceEnabled = if (shouldStopOverlay) false else settings.isFloatingOverlayServiceEnabled
                        )
                    )
                    showDevicePerformanceDialog = false
                    Toast.makeText(context, if (isArabic) "تم تحديث وضع أداء الجهاز ✅" else "Performance tier updated ✅", Toast.LENGTH_SHORT).show()
                },
                onDismiss = { showDevicePerformanceDialog = false }
            )
        }
    }

    if (showAppShareDialog) {
        AppShareDialog(
            isArabic = isArabic,
            downloadUrl = AppShareHelper.DEFAULT_DOWNLOAD_URL,
            onDismiss = { showAppShareDialog = false }
        )
    }

    if (showPrivacyPolicyDialog) {
        PrivacyPolicyAndPermissionsDialog(
            isArabic = isArabic,
            onDismiss = { showPrivacyPolicyDialog = false }
        )
    }
}

@Composable
fun OffsetSliderRow(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    MinuteDurationControl(
        title = label,
        minutes = value.toInt(),
        minMinutes = -15,
        maxMinutes = 15,
        isArabic = true,
        accentColor = EmeraldPrimary,
        textColor = MaterialTheme.colorScheme.onSurface,
        showSignPrefix = true,
        onMinutesChange = { onValueChange(it.toFloat()) }
    )
}

@Composable
fun SettingsSectionCard(
    badgeNumber: String? = null,
    badgeIcon: ImageVector? = null,
    title: String,
    subtitle: String? = null,
    initiallyExpanded: Boolean = true,
    forceExpand: Boolean = false,
    statusBadge: String? = null,
    statusBadgeActive: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    LaunchedEffect(forceExpand) {
        if (forceExpand) expanded = true
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(
            width = if (expanded) 1.dp else 0.7.dp,
            color = if (expanded) GoldAccent.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (expanded) 2.dp else 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring(dampingRatio = 0.86f, stiffness = 420f))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(15.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { expanded = !expanded }
                    .padding(bottom = if (expanded) 10.dp else 0.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (badgeIcon != null || badgeNumber != null) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(GoldAccent.copy(alpha = 0.16f))
                                .border(0.8.dp, GoldAccent.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (badgeIcon != null) {
                                Icon(badgeIcon, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                            } else if (badgeNumber != null) {
                                Text(
                                    text = badgeNumber,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, color = GoldAccent, fontSize = 13.sp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!statusBadge.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (statusBadgeActive) EmeraldPrimary.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(
                                0.7.dp,
                                if (statusBadgeActive) EmeraldPrimary.copy(alpha = 0.4f) else Color.Transparent
                            )
                        ) {
                            Text(
                                text = statusBadge,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = if (statusBadgeActive) GoldAccentLight else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .widthIn(max = 115.dp)
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Collapse" else "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(bottom = 10.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                    content()
                }
            }
        }
    }
}

@Composable
fun SettingsItemRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = GoldAccent, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp
                    )
                )
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.5.sp
                        )
                    )
                }
            }
        }
        Icon(
            imageVector = Icons.Default.ChevronLeft,
            contentDescription = "Navigate",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = GoldAccent, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp
                    )
                )
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.5.sp
                        )
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF0F4738)
            )
        )
    }
}

private fun requestPinAppShortcut(context: Context, isArabic: Boolean) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val shortcutManager = context.getSystemService(ShortcutManager::class.java)
        if (shortcutManager != null && shortcutManager.isRequestPinShortcutSupported) {
            val shortcutIntent = Intent(context, MainActivity::class.java).apply {
                action = Intent.ACTION_MAIN
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            val pinShortcutInfo = ShortcutInfo.Builder(context, "app_pinned_shortcut")
                .setIcon(AndroidIcon.createWithResource(context, R.mipmap.ic_launcher))
                .setShortLabel(if (isArabic) "مواقيت الصلاة" else "Prayer Times")
                .setLongLabel(if (isArabic) "تطبيق مواقيت الصلاة والقرآن" else "Prayer Times & Quran")
                .setIntent(shortcutIntent)
                .build()

            val successIntent = shortcutManager.createShortcutResultIntent(pinShortcutInfo)
            val successCallback = PendingIntent.getBroadcast(
                context, 0, successIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            shortcutManager.requestPinShortcut(pinShortcutInfo, successCallback.intentSender)
            Toast.makeText(context, if (isArabic) "تم إرسال طلب إضافة الاختصار 📱" else "Shortcut requested 📱", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, if (isArabic) "تثبيت الاختصار غير مدعوم في المشغل" else "Not supported by launcher", Toast.LENGTH_SHORT).show()
        }
    } else {
        Toast.makeText(context, if (isArabic) "أضف الاختصار من شاشتك الرئيسية" else "Add from home screen", Toast.LENGTH_SHORT).show()
    }
}
