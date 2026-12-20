package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppSettings
import com.example.model.NotificationMethod
import com.example.model.PrayerType
import com.example.model.SinglePrayerSetting
import com.example.model.SoundCategory
import com.example.model.SoundType
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import kotlin.math.roundToInt

@Composable
fun PrayerCustomizationDialog(
    prayerType: PrayerType,
    currentSetting: SinglePrayerSetting,
    isArabic: Boolean,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    onPlayPreview: (SoundType) -> Unit,
    onSaveSetting: (SinglePrayerSetting) -> Unit,
    onDismiss: () -> Unit,
    onApplyToAllPrayers: ((SinglePrayerSetting) -> Unit)? = null,
    appSettings: AppSettings? = null,
    onUpdateAppSettings: ((AppSettings) -> Unit)? = null
) {
    val context = LocalContext.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val accentColor = if (isDark) GoldAccent else EmeraldPrimary
    val dialogSurface = if (isDark) Color(0xFF0E1D17) else MaterialTheme.colorScheme.surface
    val cardSubtleBg = if (isDark) Color(0xFF152820) else Color(0xFFF3F7F5)
    val borderSubtle = if (isDark) GoldAccent.copy(alpha = 0.28f) else Color(0xFFD6E2DB)

    val prayerName = when {
        prayerType == PrayerType.DHUHR && isArabic -> "الظهر والجمعة"
        prayerType == PrayerType.DHUHR && !isArabic -> "Dhuhr & Jumu'ah"
        isArabic -> prayerType.nameAr
        else -> prayerType.nameEn
    }

    var setting by remember { mutableStateOf(currentSetting) }
    var draftAppSettings by remember(appSettings) { mutableStateOf(appSettings) }
    var activeTab by remember { mutableIntStateOf(0) } // 0: Athan, 1: Iqama, 2: Pre-Reminder, 3: Immediate Pre-Adhan
    var iqamaFilter by remember { mutableIntStateOf(0) } // 0: Iqama voices, 1: All extra
    var reminderFilter by remember { mutableIntStateOf(0) } // 0: Verses & Voice, 1: Tawashih, 2: All
    val immediatePreAdhanSounds = remember { SoundType.getImmediatePreAdhanSounds() }

    val customAthanPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val imported = com.example.audio.CustomUserAudioHelper.importAudioFromUri(
                context = context,
                uri = uri,
                slotKey = "athan_${prayerType.name.lowercase()}"
            )
            if (imported != null) {
                setting = setting.copy(
                    customAthanAudioPath = imported.absolutePath,
                    customAthanAudioName = imported.displayName
                )
                Toast.makeText(
                    context,
                    if (isArabic) "تم استيراد صوت الأذان: ${imported.displayName}" else "Imported Adhan audio: ${imported.displayName}",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    context,
                    if (isArabic) "تعذّر استيراد الملف الصوتي (تأكد أنه MP3/WAV وحجمه أقل من 25 ميجابايت)" else "Could not import audio file",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val customImmediatePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val imported = com.example.audio.CustomUserAudioHelper.importAudioFromUri(
                context = context,
                uri = uri,
                slotKey = "imm_${prayerType.name.lowercase()}"
            )
            if (imported != null) {
                setting = setting.copy(
                    customImmediateAudioPath = imported.absolutePath,
                    customImmediateAudioName = imported.displayName
                )
                Toast.makeText(
                    context,
                    if (isArabic) "تم ربط صوت قبيل الأذان: ${imported.displayName}" else "Imported direct call audio: ${imported.displayName}",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    context,
                    if (isArabic) "تعذّر استيراد الملف الصوتي (تأكد أنه MP3/WAV وحجمه أقل من 25 ميجابايت)" else "Could not import audio file",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val athanSounds = remember(prayerType) {
        SoundType.entries.filter {
            it.category == SoundCategory.ATHAN &&
                if (prayerType == PrayerType.FAJR) it.isFajrOnlyAthan else !it.isFajrOnlyAthan
        } + listOf(SoundType.SYSTEM_DEFAULT, SoundType.MUTE)
    }

    val coreIqamaSounds = remember {
        (SoundType.getByCategory(SoundCategory.IQAMA) + listOf(SoundType.SYSTEM_DEFAULT, SoundType.MUTE)).distinct()
    }
    val allIqamaSounds = remember {
        (SoundType.getByCategory(SoundCategory.IQAMA) +
            SoundType.getByCategory(SoundCategory.PRE_REMINDER) +
            SoundType.getByCategory(SoundCategory.SEASONAL) +
            listOf(SoundType.SYSTEM_DEFAULT, SoundType.MUTE)).distinct()
    }
    val visibleIqamaSounds = remember(iqamaFilter, setting.selectedIqamaSound) {
        if (iqamaFilter == 0) {
            if (setting.selectedIqamaSound in coreIqamaSounds) coreIqamaSounds
            else (listOf(setting.selectedIqamaSound) + coreIqamaSounds).distinct()
        } else {
            allIqamaSounds
        }
    }

    val voiceReminderSounds = remember {
        (SoundType.getByCategory(SoundCategory.PRE_REMINDER) + listOf(SoundType.SYSTEM_DEFAULT, SoundType.MUTE)).distinct()
    }
    val tawashihReminderSounds = remember {
        (SoundType.getByCategory(SoundCategory.TAWASHIH) + SoundType.getByCategory(SoundCategory.SEASONAL)).distinct()
    }
    val allReminderSounds = remember {
        (SoundType.getByCategory(SoundCategory.PRE_REMINDER) +
            SoundType.getByCategory(SoundCategory.TAWASHIH) +
            SoundType.getByCategory(SoundCategory.SEASONAL) +
            listOf(SoundType.SYSTEM_DEFAULT, SoundType.MUTE)).distinct()
    }
    val visibleReminderSounds = remember(reminderFilter, setting.selectedReminderSound) {
        when (reminderFilter) {
            0 -> if (setting.selectedReminderSound in voiceReminderSounds) voiceReminderSounds
                 else (listOf(setting.selectedReminderSound) + voiceReminderSounds).distinct()
            1 -> tawashihReminderSounds
            else -> allReminderSounds
        }
    }

    val isPreReminderActive = setting.reminderMethod != NotificationMethod.SILENT

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = dialogSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            border = BorderStroke(1.2.dp, borderSubtle),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.86f)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // ======================================================
                // 1. STICKY HEADER + MASTER ENABLE + 3 CLEAN TABS
                // ======================================================
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(accentColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mosque,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) "ضبط صلاة $prayerName" else "$prayerName Settings",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 16.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val currentAthanLabel = cleanSoundLabel(
                                    if (isArabic) setting.selectedAthanSound.titleAr else setting.selectedAthanSound.titleEn
                                )
                                val iqamaSummary = if (setting.iqamaNotificationEnabled) {
                                    if (isArabic) "الإقامة +${setting.iqamaMinutesAfter}د" else "Iqama +${setting.iqamaMinutesAfter}m"
                                } else {
                                    if (isArabic) "بدون إقامة" else "No Iqama"
                                }
                                val immediateSummary = draftAppSettings?.let { dApp ->
                                    if (dApp.isImmediatePreAdhanEnabledFor(prayerType)) {
                                        val immBadge = dApp.updateSettingForPrayer(prayerType, setting)
                                            .formatImmediatePreAdhanShortBadge(prayerType, isArabic)
                                        if (isArabic) " • قبيل الأذان: $immBadge" else " • Pre: $immBadge"
                                    } else ""
                                }.orEmpty()
                                Text(
                                    text = "$currentAthanLabel • $iqamaSummary$immediateSummary",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.5.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(40.dp)
                                .testTag("prayer_customization_close")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isArabic) "إغلاق" else "Close",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Master Prayer Enable Toggle
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = cardSubtleBg,
                        border = BorderStroke(0.8.dp, borderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (setting.enabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                    contentDescription = null,
                                    tint = if (setting.enabled) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isArabic) "تفعيل أذان وتنبيه الصلاة" else "Enable Prayer Alert",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 13.5.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Switch(
                                checked = setting.enabled,
                                onCheckedChange = { setting = setting.copy(enabled = it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = if (isDark) Color(0xFF0A1914) else Color.White,
                                    checkedTrackColor = accentColor
                                ),
                                modifier = Modifier.testTag("prayer_master_enable_switch")
                            )
                        }
                    }

                    // 4 Segmented Tabs: Athan | Iqama | Pre-Reminder | Immediate Pre-Adhan (قبيل الأذان)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = cardSubtleBg,
                        border = BorderStroke(0.8.dp, borderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            CustomizationTabPill(
                                title = if (isArabic) "الأذان" else "Adhan",
                                icon = Icons.Default.GraphicEq,
                                selected = activeTab == 0,
                                isActiveDot = setting.enabled && setting.selectedAthanSound != SoundType.MUTE,
                                accentColor = accentColor,
                                isDark = isDark,
                                onClick = { activeTab = 0 },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("prayer_tab_athan")
                            )
                            CustomizationTabPill(
                                title = if (isArabic) "الإقامة" else "Iqama",
                                icon = Icons.Default.Timer,
                                selected = activeTab == 1,
                                isActiveDot = setting.iqamaNotificationEnabled,
                                accentColor = accentColor,
                                isDark = isDark,
                                onClick = { activeTab = 1 },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("prayer_tab_iqama")
                            )
                            CustomizationTabPill(
                                title = if (isArabic) "قبل الأذان" else "Pre-Alert",
                                icon = Icons.Default.RecordVoiceOver,
                                selected = activeTab == 2,
                                isActiveDot = isPreReminderActive,
                                accentColor = accentColor,
                                isDark = isDark,
                                onClick = { activeTab = 2 },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("prayer_tab_prereminder")
                            )
                            if (draftAppSettings != null) {
                                CustomizationTabPill(
                                    title = if (isArabic) "قبيل الأذان" else "Direct Call",
                                    icon = Icons.Default.Campaign,
                                    selected = activeTab == 3,
                                    isActiveDot = draftAppSettings?.isImmediatePreAdhanEnabledFor(prayerType) == true,
                                    accentColor = accentColor,
                                    isDark = isDark,
                                    onClick = { activeTab = 3 },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("prayer_tab_immediate_preadhan")
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(thickness = 0.8.dp, color = borderSubtle.copy(alpha = 0.7f))

                // ======================================================
                // 2. SCROLLABLE TAB BODY (ONLY ACTIVE SECTION SHOWN)
                // ======================================================
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (activeTab) {
                        0 -> {
                            val selectedAthanPool = setting.getAthanPool()
                            item(key = "athan_header") {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = if (isArabic) {
                                            "اختر مؤذناً أو أكثر لصلاة $prayerName (تحديد متعدد للتنويع التلقائي)"
                                        } else {
                                            "Select one or more Adhan voices for $prayerName (auto-rotates)"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = accentColor,
                                            fontSize = 12.5.sp
                                        )
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = accentColor.copy(alpha = if (isDark) 0.14f else 0.09f),
                                        border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 7.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Shuffle,
                                                    contentDescription = null,
                                                    tint = accentColor,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = if (selectedAthanPool.size > 1) {
                                                        if (isArabic) "التنويع مفعّل بين ${selectedAthanPool.size} أصوات أذان"
                                                        else "Rotating between ${selectedAthanPool.size} Adhan voices"
                                                    } else {
                                                        if (isArabic) "صوت واحد محدد • اضغط على أصوات أخرى للتنويع"
                                                        else "1 voice selected • tap more to auto-rotate"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        fontSize = 11.5.sp
                                                    )
                                                )
                                            }
                                            if (selectedAthanPool.size > 1) {
                                                Surface(
                                                    onClick = {
                                                        val first = selectedAthanPool.first()
                                                        setting = setting.copy(
                                                            selectedAthanSound = first,
                                                            athanPoolCsv = ""
                                                        )
                                                    },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = accentColor.copy(alpha = 0.2f),
                                                    modifier = Modifier.testTag("clear_multi_athan_button")
                                                ) {
                                                    Text(
                                                        text = if (isArabic) "تثبيت واحد" else "Keep 1",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            color = accentColor,
                                                            fontSize = 10.5.sp
                                                        ),
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "athan_custom_file_import") {
                                CustomPhoneAudioImportCard(
                                    title = if (isArabic) "صوت أذان خاص من هاتفك (MP3 / WAV)" else "Custom Adhan from Phone",
                                    subtitle = if (prayerType == PrayerType.MAGHRIB && isArabic) {
                                        "اختياري: اختر ملفاً صوتياً من جهازك لأذان $prayerName (وفي رمضان يظل بالشيخ محمد رفعت)"
                                    } else if (isArabic) {
                                        "اختياري: اختر تسجيل أذان مفضّل من جهازك لصلاة $prayerName"
                                    } else {
                                        "Optional: pick any MP3/WAV from your device for $prayerName Adhan"
                                    },
                                    importedName = setting.customAthanAudioName,
                                    importedPath = setting.customAthanAudioPath,
                                    isArabic = isArabic,
                                    isDark = isDark,
                                    accentColor = accentColor,
                                    cardBg = cardSubtleBg,
                                    borderColor = borderSubtle,
                                    testTagPrefix = "custom_athan_audio",
                                    onPickFile = { customAthanPicker.launch(arrayOf("audio/*")) },
                                    onPreviewFile = {
                                        com.example.audio.AudioSynthService.playLocalFileWithContext(
                                            context = context,
                                            localFilePath = setting.customAthanAudioPath,
                                            fallbackSound = setting.selectedAthanSound,
                                            volume = draftAppSettings?.azanVolume ?: 1.0f,
                                            isNotificationOnly = false
                                        )
                                    },
                                    onClearFile = {
                                        com.example.audio.CustomUserAudioHelper.deleteImportedFile(setting.customAthanAudioPath)
                                        setting = setting.copy(customAthanAudioPath = "", customAthanAudioName = "")
                                    }
                                )
                            }

                            items(athanSounds, key = { "athan_${it.name}" }) { sound ->
                                val isChecked = selectedAthanPool.contains(sound)
                                SoundChoiceRow(
                                    sound = sound,
                                    isSelected = isChecked,
                                    isMultiSelect = true,
                                    isPlaying = isAudioPlaying && currentlyPlayingSound == sound,
                                    isArabic = isArabic,
                                    isDark = isDark,
                                    accentColor = accentColor,
                                    cardBg = cardSubtleBg,
                                    borderColor = borderSubtle,
                                    onSelect = {
                                        val updatedPool = when {
                                            sound == SoundType.MUTE -> listOf(SoundType.MUTE)
                                            else -> {
                                                val withoutMute = selectedAthanPool.filter { it != SoundType.MUTE }.toMutableList()
                                                if (withoutMute.contains(sound)) {
                                                    if (withoutMute.size > 1) withoutMute.remove(sound)
                                                } else {
                                                    withoutMute.add(sound)
                                                }
                                                withoutMute.ifEmpty { listOf(sound) }
                                            }
                                        }
                                        setting = setting.copy(
                                            selectedAthanSound = updatedPool.first(),
                                            athanPoolCsv = if (updatedPool.size > 1) updatedPool.joinToString(",") { it.name } else ""
                                        )
                                    },
                                    onTogglePreview = { onPlayPreview(sound) }
                                )
                            }
                        }

                        1 -> {
                            item(key = "iqama_toggle") {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = cardSubtleBg,
                                    border = BorderStroke(0.8.dp, borderSubtle),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isArabic) "تفعيل تنبيه الإقامة" else "Enable Iqama Alert",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            )
                                            Text(
                                                text = if (isArabic) "تنبيه صوتي بعد الأذان بالمدة التي تحددها" else "Audio reminder after Adhan",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    fontSize = 11.sp
                                                )
                                            )
                                        }
                                        Switch(
                                            checked = setting.iqamaNotificationEnabled,
                                            onCheckedChange = { setting = setting.copy(iqamaNotificationEnabled = it) },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = if (isDark) Color(0xFF0A1914) else Color.White,
                                                checkedTrackColor = accentColor
                                            ),
                                            modifier = Modifier.testTag("prayer_iqama_enable_switch")
                                        )
                                    }
                                }
                            }

                            if (setting.iqamaNotificationEnabled) {
                                item(key = "iqama_duration") {
                                    MinuteDurationControl(
                                        title = if (isArabic) "المدة بعد الأذان:" else "Delay after Adhan:",
                                        minutes = setting.iqamaMinutesAfter,
                                        minMinutes = 1,
                                        maxMinutes = 45,
                                        isArabic = isArabic,
                                        icon = Icons.Default.Timer,
                                        accentColor = accentColor,
                                        textColor = MaterialTheme.colorScheme.onSurface,
                                        containerColor = cardSubtleBg,
                                        quickPresets = listOf(5, 10, 15, 20, 25, 30),
                                        onMinutesChange = { setting = setting.copy(iqamaMinutesAfter = it) }
                                    )
                                }

                                item(key = "iqama_filter_chips") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        SoundFilterChip(
                                            label = if (isArabic) "أصوات الإقامة" else "Iqama Voices",
                                            selected = iqamaFilter == 0,
                                            accentColor = accentColor,
                                            isDark = isDark,
                                            onClick = { iqamaFilter = 0 }
                                        )
                                        SoundFilterChip(
                                            label = if (isArabic) "جميع الأصوات الإضافية" else "All Sounds",
                                            selected = iqamaFilter == 1,
                                            accentColor = accentColor,
                                            isDark = isDark,
                                            onClick = { iqamaFilter = 1 }
                                        )
                                    }
                                }

                                item(key = "iqama_multi_banner") {
                                    val iqamaPool = setting.getIqamaPool()
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = accentColor.copy(alpha = if (isDark) 0.14f else 0.09f),
                                        border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 7.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Shuffle,
                                                    contentDescription = null,
                                                    tint = accentColor,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = if (iqamaPool.size > 1) {
                                                        if (isArabic) "التنويع مفعّل بين ${iqamaPool.size} أصوات إقامة"
                                                        else "Rotating between ${iqamaPool.size} Iqama voices"
                                                    } else {
                                                        if (isArabic) "يمكنك تحديد أكثر من صوت إقامة للتنويع التلقائي"
                                                        else "Select multiple Iqama voices to auto-rotate"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        fontSize = 11.5.sp
                                                    )
                                                )
                                            }
                                            if (iqamaPool.size > 1) {
                                                Surface(
                                                    onClick = {
                                                        setting = setting.copy(
                                                            selectedIqamaSound = iqamaPool.first(),
                                                            iqamaPoolCsv = ""
                                                        )
                                                    },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = accentColor.copy(alpha = 0.2f),
                                                    modifier = Modifier.testTag("clear_multi_iqama_button")
                                                ) {
                                                    Text(
                                                        text = if (isArabic) "تثبيت واحد" else "Keep 1",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            color = accentColor,
                                                            fontSize = 10.5.sp
                                                        ),
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                items(visibleIqamaSounds, key = { "iqama_${it.name}" }) { sound ->
                                    val iqamaPool = setting.getIqamaPool()
                                    val isChecked = iqamaPool.contains(sound)
                                    SoundChoiceRow(
                                        sound = sound,
                                        isSelected = isChecked,
                                        isMultiSelect = true,
                                        isPlaying = isAudioPlaying && currentlyPlayingSound == sound,
                                        isArabic = isArabic,
                                        isDark = isDark,
                                        accentColor = accentColor,
                                        cardBg = cardSubtleBg,
                                        borderColor = borderSubtle,
                                        onSelect = {
                                            val updatedPool = when {
                                                sound == SoundType.MUTE -> listOf(SoundType.MUTE)
                                                else -> {
                                                    val withoutMute = iqamaPool.filter { it != SoundType.MUTE }.toMutableList()
                                                    if (withoutMute.contains(sound)) {
                                                        if (withoutMute.size > 1) withoutMute.remove(sound)
                                                    } else {
                                                        withoutMute.add(sound)
                                                    }
                                                    withoutMute.ifEmpty { listOf(sound) }
                                                }
                                            }
                                            setting = setting.copy(
                                                selectedIqamaSound = updatedPool.first(),
                                                iqamaPoolCsv = if (updatedPool.size > 1) updatedPool.joinToString(",") { it.name } else ""
                                            )
                                        },
                                        onTogglePreview = { onPlayPreview(sound) }
                                    )
                                }
                            } else {
                                item(key = "iqama_disabled_hint") {
                                    EmptySectionHint(
                                        icon = Icons.Default.Timer,
                                        message = if (isArabic) {
                                            "تنبيه الإقامة متوقف حالياً لهذه الصلاة. فعّل المفتاح بالأعلى لضبط المدة واختيار صوت الإقامة."
                                        } else {
                                            "Iqama alert is turned off for this prayer. Enable the switch above to configure delay and voice."
                                        },
                                        cardBg = cardSubtleBg
                                    )
                                }
                            }
                        }

                        2 -> {
                            item(key = "reminder_toggle") {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = cardSubtleBg,
                                    border = BorderStroke(0.8.dp, borderSubtle),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isArabic) "تفعيل تنبيه اقتراب الصلاة" else "Enable Pre-Prayer Alert",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            )
                                            Text(
                                                text = if (isArabic) "آيات قرآنية وتذكير صوتي أو تواشيح قبل دخول الوقت" else "Quranic verses, voice alerts, or Tawashih before Adhan",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    fontSize = 11.sp
                                                )
                                            )
                                        }
                                        Switch(
                                            checked = isPreReminderActive,
                                            onCheckedChange = { enabled ->
                                                setting = setting.copy(
                                                    reminderMethod = if (enabled) NotificationMethod.SOUND_AND_VIBRATION else NotificationMethod.SILENT
                                                )
                                            },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = if (isDark) Color(0xFF0A1914) else Color.White,
                                                checkedTrackColor = accentColor
                                            ),
                                            modifier = Modifier.testTag("prayer_prereminder_enable_switch")
                                        )
                                    }
                                }
                            }

                            if (isPreReminderActive) {
                                item(key = "reminder_duration") {
                                    MinuteDurationControl(
                                        title = if (isArabic) "التنبيه قبل الأذان بـ:" else "Remind before Adhan:",
                                        minutes = setting.reminderMinutesBefore,
                                        minMinutes = 1,
                                        maxMinutes = 45,
                                        isArabic = isArabic,
                                        icon = Icons.Default.RecordVoiceOver,
                                        accentColor = accentColor,
                                        textColor = MaterialTheme.colorScheme.onSurface,
                                        containerColor = cardSubtleBg,
                                        quickPresets = listOf(5, 10, 15, 20, 30),
                                        onMinutesChange = { setting = setting.copy(reminderMinutesBefore = it) }
                                    )
                                }

                                item(key = "reminder_filter_chips") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        SoundFilterChip(
                                            label = if (isArabic) "آيات وتذكير صوتي" else "Verses & Voice",
                                            selected = reminderFilter == 0,
                                            accentColor = accentColor,
                                            isDark = isDark,
                                            onClick = { reminderFilter = 0 }
                                        )
                                        SoundFilterChip(
                                            label = if (isArabic) "تواشيح وابتهالات" else "Tawashih",
                                            selected = reminderFilter == 1,
                                            accentColor = accentColor,
                                            isDark = isDark,
                                            onClick = { reminderFilter = 1 }
                                        )
                                        SoundFilterChip(
                                            label = if (isArabic) "الكل" else "All",
                                            selected = reminderFilter == 2,
                                            accentColor = accentColor,
                                            isDark = isDark,
                                            onClick = { reminderFilter = 2 }
                                        )
                                    }
                                }

                                items(visibleReminderSounds, key = { "rem_${it.name}" }) { sound ->
                                    SoundChoiceRow(
                                        sound = sound,
                                        isSelected = setting.selectedReminderSound == sound,
                                        isPlaying = isAudioPlaying && currentlyPlayingSound == sound,
                                        isArabic = isArabic,
                                        isDark = isDark,
                                        accentColor = accentColor,
                                        cardBg = cardSubtleBg,
                                        borderColor = borderSubtle,
                                        onSelect = { setting = setting.copy(selectedReminderSound = sound) },
                                        onTogglePreview = { onPlayPreview(sound) }
                                    )
                                }
                            } else {
                                item(key = "reminder_disabled_hint") {
                                    EmptySectionHint(
                                        icon = Icons.Default.RecordVoiceOver,
                                        message = if (isArabic) {
                                            "التنبيه المسبق متوقف لهذه الصلاة. فعّل المفتاح بالأعلى لاختيار آية أو تذكير قبل الأذان."
                                        } else {
                                            "Pre-prayer reminder is turned off. Enable the switch above to select a voice or verse."
                                        },
                                        cardBg = cardSubtleBg
                                    )
                                }
                            }
                        }

                        else -> {
                            val dApp = draftAppSettings
                            if (dApp != null) {
                                val effectiveAppForPrayer = dApp.updateSettingForPrayer(prayerType, setting)
                                val isImmediateEnabledForPrayer = effectiveAppForPrayer.isImmediatePreAdhanEnabledFor(prayerType)
                                val hasCustomLeadForPrayer = setting.immediatePreAdhanLeadSecondsOverride in 0..45
                                val effectiveLeadSeconds = effectiveAppForPrayer.getImmediatePreAdhanLeadSecondsFor(prayerType)
                                val timingSummaryText = effectiveAppForPrayer.formatImmediatePreAdhanTimingSummary(prayerType, isArabic)
                                val globalTimingShort = dApp.formatImmediatePreAdhanShortBadge(isArabic = isArabic)
                                val perPrayerPool = setting.getImmediatePreAdhanOverridePool()
                                val hasCustomPoolForPrayer = perPrayerPool.isNotEmpty()
                                val immediatePool = if (hasCustomPoolForPrayer) perPrayerPool else dApp.getImmediatePreAdhanPool()
                                val volumePercent = (dApp.immediatePreAdhanVolume.coerceIn(0.10f, 1.0f) * 100f).roundToInt()

                                item(key = "immediate_authentic_pill") {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = accentColor.copy(alpha = if (isDark) 0.16f else 0.10f),
                                        border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Verified,
                                                contentDescription = null,
                                                tint = accentColor,
                                                modifier = Modifier.size(17.dp)
                                            )
                                            Text(
                                                text = if (isArabic) {
                                                    "ضبط مستقل لصلاة $prayerName — أصوات بشرية حقيقية ١٠٠٪ أو ملف صوتي خاص من هاتفك"
                                                } else {
                                                    "Independent per-prayer setup — 100% authentic human voices or your own phone audio"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    fontSize = 11.sp
                                                )
                                            )
                                        }
                                    }
                                }

                                item(key = "immediate_prayer_toggle") {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = cardSubtleBg,
                                        border = BorderStroke(0.8.dp, borderSubtle),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (isArabic) "تفعيل صوت ما قبل الأذان مباشرة لصلاة $prayerName" else "Enable Immediate Pre-Adhan for $prayerName",
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        fontSize = 13.5.sp
                                                    )
                                                )
                                                Text(
                                                    text = timingSummaryText + if (hasCustomLeadForPrayer) {
                                                        if (isArabic) " (توقيت مستقل)" else " (independent)"
                                                    } else {
                                                        if (isArabic) " (يتبع العام)" else " (global)"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        fontSize = 11.sp
                                                    )
                                                )
                                            }
                                            Switch(
                                                checked = isImmediateEnabledForPrayer,
                                                onCheckedChange = { enable ->
                                                    val currentSet = dApp.getImmediatePreAdhanEnabledPrayers().toMutableSet()
                                                    if (enable) currentSet.add(prayerType) else currentSet.remove(prayerType)
                                                    val orderedCsv = listOf(
                                                        PrayerType.FAJR,
                                                        PrayerType.DHUHR,
                                                        PrayerType.ASR,
                                                        PrayerType.MAGHRIB,
                                                        PrayerType.ISHA
                                                    ).filter { it in currentSet }.joinToString(",") { it.name }
                                                    draftAppSettings = dApp.copy(
                                                        isImmediatePreAdhanEnabled = if (enable) true else orderedCsv.isNotEmpty(),
                                                        immediatePreAdhanPrayersCsv = orderedCsv
                                                    )
                                                },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = if (isDark) Color(0xFF0A1914) else Color.White,
                                                    checkedTrackColor = accentColor
                                                ),
                                                modifier = Modifier.testTag("prayer_immediate_preadhan_enable_switch")
                                            )
                                        }
                                    }
                                }

                                if (isImmediateEnabledForPrayer) {
                                    item(key = "immediate_duration") {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = cardSubtleBg,
                                            border = BorderStroke(0.8.dp, borderSubtle),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                ImmediateLeadSecondsControl(
                                                    leadSeconds = effectiveLeadSeconds,
                                                    isArabic = isArabic,
                                                    isDark = isDark,
                                                    accentColor = accentColor,
                                                    title = if (isArabic) "توقيت النداء قبل أذان $prayerName:" else "$prayerName direct call timing:",
                                                    onSelectLeadSeconds = { secs ->
                                                        setting = setting.copy(immediatePreAdhanLeadSecondsOverride = secs.coerceIn(0, 45))
                                                    }
                                                )
                                                if (hasCustomLeadForPrayer) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = if (isArabic) "✓ توقيت مستقل مخصّص لصلاة $prayerName" else "✓ Independent timing for $prayerName",
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                color = accentColor,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 11.sp
                                                            )
                                                        )
                                                        Surface(
                                                            onClick = { setting = setting.copy(immediatePreAdhanLeadSecondsOverride = -1) },
                                                            shape = RoundedCornerShape(8.dp),
                                                            color = cardSubtleBg,
                                                            border = BorderStroke(0.7.dp, borderSubtle)
                                                        ) {
                                                            Text(
                                                                text = if (isArabic) "العودة للعام ($globalTimingShort)" else "Use global ($globalTimingShort)",
                                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    item(key = "immediate_custom_file_import") {
                                        CustomPhoneAudioImportCard(
                                            title = if (isArabic) "ملف صوتي من هاتفك لقبيل الأذان (الصلاة يا مسلمين / إلا صلاتي)" else "Custom Direct Call Audio from Phone",
                                            subtitle = if (isArabic) {
                                                "اختر أي تسجيل صوتي من جهازك ليشتغل قبيل أذان $prayerName ($timingSummaryText)"
                                            } else {
                                                "Pick any MP3/WAV recording from your phone for $prayerName ($timingSummaryText)"
                                            },
                                            importedName = setting.customImmediateAudioName,
                                            importedPath = setting.customImmediateAudioPath,
                                            isArabic = isArabic,
                                            isDark = isDark,
                                            accentColor = accentColor,
                                            cardBg = cardSubtleBg,
                                            borderColor = borderSubtle,
                                            testTagPrefix = "custom_immediate_audio",
                                            onPickFile = { customImmediatePicker.launch(arrayOf("audio/*")) },
                                            onPreviewFile = {
                                                com.example.audio.AudioSynthService.playLocalFileWithContext(
                                                    context = context,
                                                    localFilePath = setting.customImmediateAudioPath,
                                                    fallbackSound = immediatePool.firstOrNull() ?: SoundType.IMMEDIATE_SALAH_YA_MUSLIMEEN,
                                                    volume = dApp.immediatePreAdhanVolume.coerceIn(0.10f, 1.0f),
                                                    isNotificationOnly = false
                                                )
                                            },
                                            onClearFile = {
                                                com.example.audio.CustomUserAudioHelper.deleteImportedFile(setting.customImmediateAudioPath)
                                                setting = setting.copy(customImmediateAudioPath = "", customImmediateAudioName = "")
                                            }
                                        )
                                    }

                                    item(key = "immediate_volume_and_options") {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = cardSubtleBg,
                                            border = BorderStroke(0.8.dp, borderSubtle),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                            contentDescription = null,
                                                            tint = accentColor,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Text(
                                                            text = if (isArabic) "مستوى صوت النداء المباشر" else "Direct Call Volume",
                                                            style = MaterialTheme.typography.labelMedium.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                        )
                                                    }
                                                    Text(
                                                        text = "$volumePercent%",
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = accentColor
                                                        )
                                                    )
                                                }
                                                Slider(
                                                    value = dApp.immediatePreAdhanVolume.coerceIn(0.10f, 1.0f),
                                                    onValueChange = { v ->
                                                        draftAppSettings = dApp.copy(immediatePreAdhanVolume = v.coerceIn(0.10f, 1.0f))
                                                    },
                                                    valueRange = 0.10f..1.0f,
                                                    colors = SliderDefaults.colors(
                                                        thumbColor = accentColor,
                                                        activeTrackColor = accentColor
                                                    ),
                                                    modifier = Modifier.testTag("prayer_immediate_volume_slider")
                                                )
                                                HorizontalDivider(thickness = 0.6.dp, color = borderSubtle.copy(alpha = 0.6f))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Vibration,
                                                            contentDescription = null,
                                                            tint = accentColor,
                                                            modifier = Modifier.size(17.dp)
                                                        )
                                                        Text(
                                                            text = if (isArabic) "اهتزاز الهاتف مع النداء" else "Vibrate with call",
                                                            style = MaterialTheme.typography.bodySmall.copy(
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                        )
                                                    }
                                                    Switch(
                                                        checked = dApp.immediatePreAdhanVibrate,
                                                        onCheckedChange = { v ->
                                                            draftAppSettings = dApp.copy(immediatePreAdhanVibrate = v)
                                                        },
                                                        colors = SwitchDefaults.colors(
                                                            checkedThumbColor = if (isDark) Color(0xFF0A1914) else Color.White,
                                                            checkedTrackColor = accentColor
                                                        ),
                                                        modifier = Modifier.testTag("prayer_immediate_vibrate_switch")
                                                    )
                                                }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.RecordVoiceOver,
                                                            contentDescription = null,
                                                            tint = accentColor,
                                                            modifier = Modifier.size(17.dp)
                                                        )
                                                        Text(
                                                            text = if (isArabic) "نطق عبارة النداء («الصلاة يا مسلمين»)" else "Speak vocal call phrase",
                                                            style = MaterialTheme.typography.bodySmall.copy(
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                        )
                                                    }
                                                    Switch(
                                                        checked = dApp.immediatePreAdhanSpeakCall,
                                                        onCheckedChange = { speak ->
                                                            draftAppSettings = dApp.copy(immediatePreAdhanSpeakCall = speak)
                                                        },
                                                        colors = SwitchDefaults.colors(
                                                            checkedThumbColor = if (isDark) Color(0xFF0A1914) else Color.White,
                                                            checkedTrackColor = accentColor
                                                        ),
                                                        modifier = Modifier.testTag("prayer_immediate_speak_switch")
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    item(key = "immediate_multi_banner") {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = accentColor.copy(alpha = if (isDark) 0.14f else 0.09f),
                                            border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.35f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Shuffle,
                                                        contentDescription = null,
                                                        tint = accentColor,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = if (hasCustomPoolForPrayer) {
                                                            if (isArabic) "أصوات مستقلة لصلاة $prayerName (${immediatePool.size} صوت)"
                                                            else "Independent voices for $prayerName (${immediatePool.size})"
                                                        } else if (immediatePool.size > 1) {
                                                            if (isArabic) "تنويع عام بين ${immediatePool.size} أصوات (اختر لتخصيص $prayerName)"
                                                            else "Global rotation of ${immediatePool.size} voices"
                                                        } else {
                                                            if (isArabic) "اختر صوتاً أو أكثر لصلاة $prayerName قبيل الأذان"
                                                            else "Select one or more voices for $prayerName"
                                                        },
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            fontSize = 11.5.sp
                                                        )
                                                    )
                                                }
                                                if (hasCustomPoolForPrayer) {
                                                    Surface(
                                                        onClick = {
                                                            setting = setting.copy(immediatePreAdhanPoolOverrideCsv = "")
                                                        },
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = accentColor.copy(alpha = 0.2f),
                                                        modifier = Modifier.testTag("reset_prayer_immediate_pool_button")
                                                    ) {
                                                        Text(
                                                            text = if (isArabic) "استخدام العام" else "Use Global",
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                color = accentColor,
                                                                fontSize = 10.5.sp
                                                            ),
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    items(immediatePreAdhanSounds, key = { "imm_${it.name}" }) { sound ->
                                        val isChecked = immediatePool.contains(sound)
                                        SoundChoiceRow(
                                            sound = sound,
                                            isSelected = isChecked,
                                            isMultiSelect = true,
                                            isPlaying = isAudioPlaying && currentlyPlayingSound == sound,
                                            isArabic = isArabic,
                                            isDark = isDark,
                                            accentColor = accentColor,
                                            cardBg = cardSubtleBg,
                                            borderColor = borderSubtle,
                                            onSelect = {
                                                val updatedPool = immediatePool.toMutableList()
                                                if (updatedPool.contains(sound)) {
                                                    if (updatedPool.size > 1) updatedPool.remove(sound)
                                                } else {
                                                    updatedPool.add(sound)
                                                }
                                                val safePool = updatedPool.ifEmpty { listOf(sound) }
                                                setting = setting.copy(
                                                    immediatePreAdhanPoolOverrideCsv = safePool.joinToString(",") { it.name }
                                                )
                                            },
                                            onTogglePreview = { onPlayPreview(sound) }
                                        )
                                    }
                                } else {
                                    item(key = "immediate_disabled_hint") {
                                        EmptySectionHint(
                                            icon = Icons.Default.Campaign,
                                            message = if (isArabic) {
                                                "الصوت الذي قبل الأذان مباشرة متوقف حالياً لصلاة $prayerName. فعّل المفتاح بالأعلى لضبط الدقائق واختيار أصوات «الصلاة يا مسلمين» أو «إلا صلاتي» أو ملف صوتي من هاتفك."
                                            } else {
                                                "Immediate pre-Adhan call is turned off for $prayerName. Enable the switch above to configure minutes, voices, or a phone audio file."
                                            },
                                            cardBg = cardSubtleBg
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ======================================================
                // 3. STICKY BOTTOM SAVE BAR
                // ======================================================
                HorizontalDivider(thickness = 0.8.dp, color = borderSubtle.copy(alpha = 0.7f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onApplyToAllPrayers != null || (onUpdateAppSettings != null && draftAppSettings != null)) {
                        OutlinedButton(
                            onClick = {
                                val dApp = draftAppSettings
                                if (onUpdateAppSettings != null && dApp != null) {
                                    val enableImmediateForAll = dApp.isImmediatePreAdhanEnabledFor(prayerType)
                                    var merged = dApp.copy(
                                        isImmediatePreAdhanEnabled = enableImmediateForAll,
                                        immediatePreAdhanPrayersCsv = if (enableImmediateForAll) {
                                            "FAJR,DHUHR,ASR,MAGHRIB,ISHA"
                                        } else ""
                                    )
                                    listOf(
                                        PrayerType.FAJR,
                                        PrayerType.DHUHR,
                                        PrayerType.ASR,
                                        PrayerType.MAGHRIB,
                                        PrayerType.ISHA
                                    ).forEach { target ->
                                        val existing = merged.getSettingForPrayer(target)
                                        val adapted = if (target == prayerType) {
                                            setting
                                        } else if (target == PrayerType.FAJR || prayerType == PrayerType.FAJR) {
                                            setting.copy(
                                                prayerType = target,
                                                selectedAthanSound = existing.selectedAthanSound,
                                                athanPoolCsv = existing.athanPoolCsv
                                            )
                                        } else {
                                            setting.copy(prayerType = target)
                                        }
                                        merged = merged.updateSettingForPrayer(target, adapted)
                                    }
                                    onUpdateAppSettings(merged)
                                    Toast.makeText(
                                        context,
                                        if (isArabic) "تم تطبيق إعدادات الصوت على جميع الصلوات" else "Applied sound settings to all prayers",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    onApplyToAllPrayers?.invoke(setting)
                                }
                                onDismiss()
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("prayer_customization_apply_all")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DoneAll,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isArabic) "تطبيق للكل" else "Apply All",
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                fontSize = 12.5.sp,
                                maxLines = 1
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val dApp = draftAppSettings
                            if (onUpdateAppSettings != null && dApp != null) {
                                onUpdateAppSettings(dApp.updateSettingForPrayer(prayerType, setting))
                            } else {
                                onSaveSetting(setting)
                            }
                            onDismiss()
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = Color(0xFF0A1D15)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("prayer_customization_save")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "حفظ الإعدادات" else "Save Settings",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomizationTabPill(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    isActiveDot: Boolean,
    accentColor: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(11.dp),
        color = if (selected) accentColor else Color.Transparent,
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 3.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) {
                        if (isDark) Color(0xFF0A1914) else Color.White
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (selected) {
                            if (isDark) Color(0xFF0A1914) else Color.White
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        fontSize = 10.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isActiveDot && !selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 1.dp, end = 2.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981))
                )
            }
        }
    }
}

@Composable
private fun SoundFilterChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) accentColor.copy(alpha = 0.2f) else Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) accentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ),
        modifier = Modifier.heightIn(min = 36.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) {
                        if (isDark) GoldAccentLight else EmeraldPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontSize = 11.5.sp
                )
            )
        }
    }
}

@Composable
private fun SoundChoiceRow(
    sound: SoundType,
    isSelected: Boolean,
    isPlaying: Boolean,
    isArabic: Boolean,
    isDark: Boolean,
    accentColor: Color,
    cardBg: Color,
    borderColor: Color,
    onSelect: () -> Unit,
    onTogglePreview: () -> Unit,
    isMultiSelect: Boolean = false
) {
    val label = cleanSoundLabel(if (isArabic) sound.titleAr else sound.titleEn)
    val subtitle = cleanSoundLabel(if (isArabic) sound.descriptionAr else sound.descriptionEn)

    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) accentColor.copy(alpha = if (isDark) 0.16f else 0.10f) else cardBg,
        border = BorderStroke(
            width = if (isSelected) 1.3.dp else 0.7.dp,
            color = if (isSelected) accentColor else borderColor.copy(alpha = 0.7f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .testTag("sound_choice_${sound.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isMultiSelect) {
                    if (isSelected) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank
                } else {
                    if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked
                },
                contentDescription = null,
                tint = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(21.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (isSelected) {
                            if (isDark) GoldAccentLight else EmeraldPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        fontSize = 13.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotBlank() && subtitle != label) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (sound != SoundType.MUTE) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = onTogglePreview,
                    shape = CircleShape,
                    color = if (isPlaying) Color(0xFFDC2626) else accentColor.copy(alpha = 0.16f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isPlaying) Color(0xFFDC2626) else accentColor.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) {
                                if (isArabic) "إيقاف المعاينة" else "Stop preview"
                            } else {
                                if (isArabic) "سماع المعاينة" else "Play preview"
                            },
                            tint = if (isPlaying) Color.White else accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomPhoneAudioImportCard(
    title: String,
    subtitle: String,
    importedName: String,
    importedPath: String,
    isArabic: Boolean,
    isDark: Boolean,
    accentColor: Color,
    cardBg: Color,
    borderColor: Color,
    testTagPrefix: String,
    onPickFile: () -> Unit,
    onPreviewFile: () -> Unit,
    onClearFile: () -> Unit
) {
    val hasValidFile = importedPath.isNotBlank() &&
        com.example.audio.CustomUserAudioHelper.isReadableLocalAudio(importedPath)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (hasValidFile) accentColor.copy(alpha = if (isDark) 0.16f else 0.10f) else cardBg,
        border = BorderStroke(
            width = if (hasValidFile) 1.2.dp else 0.8.dp,
            color = if (hasValidFile) accentColor else borderColor
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (hasValidFile) Icons.Default.AudioFile else Icons.Default.UploadFile,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (hasValidFile) {
                            if (isArabic) "مفعّل حالياً: $importedName" else "Active file: $importedName"
                        } else subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (hasValidFile) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (hasValidFile) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 11.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPickFile,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 42.dp)
                        .testTag("${testTagPrefix}_pick_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.UploadFile,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (hasValidFile) {
                            if (isArabic) "تغيير الملف" else "Change File"
                        } else {
                            if (isArabic) "اختيار ملف من الهاتف" else "Pick from Phone"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            fontSize = 11.5.sp
                        ),
                        maxLines = 1
                    )
                }

                if (hasValidFile) {
                    Surface(
                        onClick = onPreviewFile,
                        shape = RoundedCornerShape(10.dp),
                        color = accentColor,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 42.dp)
                            .testTag("${testTagPrefix}_preview_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = if (isArabic) "تشغيل الملف المخصص" else "Preview custom audio",
                                tint = if (isDark) Color(0xFF0A1914) else Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = if (isArabic) "استماع" else "Play",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color(0xFF0A1914) else Color.White
                                )
                            )
                        }
                    }

                    IconButton(
                        onClick = onClearFile,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(42.dp)
                            .testTag("${testTagPrefix}_clear_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = if (isArabic) "إزالة الملف المخصص" else "Remove custom file",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptySectionHint(
    icon: ImageVector,
    message: String,
    cardBg: Color
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = cardBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.5.sp
                ),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

private fun cleanSoundLabel(raw: String): String {
    return raw
        .replace(Regex("[\\uD83C-\\uDBFF\\uDC00-\\uDFFF\\u2600-\\u27BF\\uFE0F]"), "")
        .replace(Regex("\\s{2,}"), " ")
        .trim()
}
