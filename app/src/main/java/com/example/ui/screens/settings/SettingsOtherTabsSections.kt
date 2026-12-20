package com.example.ui.screens.settings

import android.app.NotificationManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddHome
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.BuildConfig
import com.example.audio.AudioSynthService
import com.example.calculator.HijriCalendarHelper
import com.example.data.SettingsDataStore
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.AppThemeColor
import com.example.model.PersistentNotificationTheme
import com.example.model.SoundCategory
import com.example.model.SoundType
import com.example.service.AthkarAlarmScheduler
import com.example.service.NotificationOrchestrator
import com.example.service.PersistentFloatingOverlayService
import com.example.service.PrayerAlarmReceiver
import com.example.service.PrayerAlarmScheduler
import com.example.service.PrayerForegroundService
import com.example.service.SalawatReminderReceiver
import com.example.service.SmartAthkarScheduler
import com.example.ui.components.AlertHealthDiagnosticsCard
import com.example.ui.components.DeviceCapabilityDetector
import com.example.ui.components.MinuteDurationControl
import com.example.ui.components.SalawatIntervalSelector
import com.example.ui.screens.SettingsCategory
import com.example.ui.screens.SettingsItemRow
import com.example.ui.screens.SettingsSectionCard
import com.example.ui.screens.SettingsToggleRow
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.BackupRestoreManager
import com.example.widget.OmarDailyDhikrWidget
import com.example.widget.OmarFullScheduleWidget
import com.example.widget.OmarNextPrayerWidget
import com.example.widget.OmarTasbihWidget
import com.example.widget.OmarWidgetUpdater
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun AlertsAthkarSettingsSections(
    context: Context,
    settings: AppSettings,
    isArabic: Boolean,
    isDark: Boolean,
    accentColor: Color,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    isSearching: Boolean,
    showCategory: (SettingsCategory, Array<out String>) -> Boolean,
    onUpdateSettings: (AppSettings) -> Unit,
    onOpenNotificationVoiceDialog: () -> Unit,
    onOpenSmartAthkarDialog: () -> Unit
) {
    // 1. أصوات الإشعارات والسكينة
    if (showCategory(
            SettingsCategory.ALERTS_ATHKAR,
            arrayOf("صوت الإشعار", "نغمة الهاتف", "أزرار الصوت", "كتم", "إشعارات", "تدرج", "رفع تدريجي", "notification sound", "volume", "mute", "fade")
        )
    ) {
        val volPct = (settings.notificationVolume * 100).toInt()
        val voiceTitle = if (isArabic) settings.generalNotificationSound.titleAr else settings.generalNotificationSound.titleEn
        SettingsSectionCard(
            badgeIcon = Icons.Default.VolumeUp,
            initiallyExpanded = true,
            forceExpand = isSearching,
            title = if (isArabic) "أصوات الإشعارات والهدوء" else "Notification Voices & Calm Fade-In",
            subtitle = if (isArabic) "نغمة الإشعارات العامة، مستوى الصوت، أزرار الصوت، والرفع التدريجي للفجر"
            else "General alert voice, volume, volume-key mute & Fajr gentle fade-in",
            statusBadge = "$volPct% • $voiceTitle",
            statusBadgeActive = settings.generalNotificationSound != SoundType.MUTE
        ) {
            // Volume Slider
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) Color(0xFF14271E) else Color(0xFFF1F5F9))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VolumeUp, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "مستوى صوت الإشعارات والأذكار" else "Notification & Athkar Volume",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Text(
                        text = "$volPct%",
                        style = MaterialTheme.typography.labelMedium.copy(color = accentColor, fontWeight = FontWeight.ExtraBold)
                    )
                }
                Slider(
                    value = settings.notificationVolume,
                    onValueChange = { vol ->
                        val coerced = vol.coerceIn(0.1f, 1.0f)
                        onUpdateSettings(settings.copy(notificationVolume = coerced))
                        AudioSynthService.setVolume(coerced)
                    },
                    valueRange = 0.1f..1.0f,
                    colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = accentColor)
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            // Compact Picker Row (Replaces 15-item inline radio wall!)
            val isPlayingGeneral = isAudioPlaying && currentlyPlayingSound == settings.generalNotificationSound
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) Color(0xFF0E2236) else Color(0xFFF3F8FC))
                    .border(0.8.dp, accentColor.copy(alpha = 0.30f), RoundedCornerShape(12.dp))
                    .clickable { onOpenNotificationVoiceDialog() }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                    Column {
                        Text(
                            text = if (isArabic) "صوت الإشعارات العامة والأذكار" else "General Notification & Athkar Voice",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = voiceTitle,
                            style = MaterialTheme.typography.bodySmall.copy(color = accentColor, fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (settings.generalNotificationSound != SoundType.MUTE) {
                        IconButton(
                            onClick = {
                                if (isPlayingGeneral) AudioSynthService.stopSound()
                                else AudioSynthService.playNotificationTone(context, settings.generalNotificationSound, settings.notificationVolume)
                            },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlayingGeneral) Icons.Default.Stop else Icons.Default.VolumeUp,
                                contentDescription = if (isArabic) "معاينة" else "Preview",
                                tint = if (isPlayingGeneral) Color(0xFFDC2626) else GoldAccent,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    Surface(
                        onClick = onOpenNotificationVoiceDialog,
                        shape = RoundedCornerShape(9.dp),
                        color = accentColor
                    ) {
                        Text(
                            text = if (isArabic) "اختيار" else "Pick",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFF061529) else Color.White
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            SettingsToggleRow(
                icon = Icons.Default.VolumeOff,
                title = if (isArabic) "إصمات الإشعار عند الضغط على أزرار الصوت" else "Mute Notification on Volume Press",
                subtitle = if (isArabic) "للإشعارات فقط • بينما تتحكم الأزرار بمستوى صوت الأذان والإقامة كالمعتاد"
                else "Notifications only • Adhan/Iqama keys adjust volume normally",
                checked = settings.muteNotificationOnVolumePress,
                onCheckedChange = { onUpdateSettings(settings.copy(muteNotificationOnVolumePress = it)) }
            )

            // Moved from Diagnostics Card to eliminate tab-switching confusion
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onUpdateSettings(settings.copy(isGentleFadeInEnabled = !settings.isGentleFadeInEnabled)) }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.GraphicEq, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                    Column {
                        Text(
                            text = if (isArabic) "رفع تدريجي لطيف لصوت الفجر والقيام" else "Gentle 12s Fade-In for Fajr & Qiyam",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        )
                        Text(
                            text = if (isArabic) "يبدأ هادئاً ويرتفع تدريجياً خلال ١٢ ثانية لتنبيه مريح" else "Calm ramp-up over 12 seconds",
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.5.sp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = settings.isGentleFadeInEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(isGentleFadeInEnabled = it)) },
                    modifier = Modifier.testTag("toggle_gentle_fade_in")
                )
            }
        }
    }

    // 1.5 التذكير الدوري بالصلاة على النبي ﷺ (5 أصوات حقيقية بدون إنترنت)
    if (showCategory(
            SettingsCategory.ALERTS_ATHKAR,
            arrayOf(
                "صلاة على النبي", "الصلاة على النبي", "صلوات", "محمد", "إبراهيمية",
                "صوت", "أوفلاين", "جمعة", "تذكير دوري", "salawat", "prophet", "muhammad", "offline"
            )
        )
    ) {
        val salawatVoices = remember {
            SoundType.getSalawatSounds() + listOf(SoundType.DHIKR_HOURLY, SoundType.MUTE)
        }
        val intervalLabel = settings.formatSalawatInterval(isArabic)
        val salawatBadge = if (settings.isSalawatReminderEnabled) {
            if (isArabic) "كل $intervalLabel • أوفلاين" else "Every $intervalLabel • Offline"
        } else {
            if (isArabic) "٥ أصوات أوفلاين" else "5 Offline Voices"
        }

        SettingsSectionCard(
            badgeIcon = Icons.Default.AutoAwesome,
            initiallyExpanded = true,
            forceExpand = isSearching,
            title = if (isArabic) "التذكير بالصلاة على النبي ﷺ" else "Salawat on the Prophet ﷺ Reminder",
            subtitle = if (isArabic) "تذكير دوري بصوت حقيقي من ٥ صيغ مدمجة تعمل بدون إنترنت"
            else "Periodic reminder with 5 authentic offline Arabic voices",
            statusBadge = salawatBadge,
            statusBadgeActive = settings.isSalawatReminderEnabled
        ) {
            // Master Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) Color(0xFF14271E) else Color(0xFFF0F7F4))
                    .clickable {
                        onUpdateSettings(settings.copy(isSalawatReminderEnabled = !settings.isSalawatReminderEnabled))
                    }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = if (isArabic) "تفعيل التذكير الدوري بالصلاة على النبي ﷺ" else "Enable Periodic Salawat Reminder",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                    Text(
                        text = if (settings.isSalawatReminderEnabled) {
                            val activeVoiceName = if (settings.isSalawatVariedVoicesEnabled && settings.selectedSalawatSound != SoundType.MUTE) {
                                if (isArabic) "تنويع تلقائي بين ٥ أصوات أوفلاين" else "Auto-rotating 5 offline voices"
                            } else {
                                if (isArabic) settings.selectedSalawatSound.titleAr else settings.selectedSalawatSound.titleEn
                            }
                            if (isArabic) "نشط كل $intervalLabel • $activeVoiceName" else "Active every $intervalLabel • $activeVoiceName"
                        } else {
                            if (isArabic) "عطّر يومك بالصلاة على الحبيب ﷺ بصوت حقيقي دون نت" else "Receive periodic offline voice Salawat reminders"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (settings.isSalawatReminderEnabled) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
                Switch(
                    checked = settings.isSalawatReminderEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings(settings.copy(isSalawatReminderEnabled = enabled))
                    },
                    modifier = Modifier.testTag("salawat_reminder_toggle")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Interval selector chips + 1m manual stepper + custom dialog
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) Color(0xFF0E2236) else Color(0xFFF3F8FC))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SalawatIntervalSelector(
                    settings = settings,
                    isArabic = isArabic,
                    isDark = isDark,
                    accentColor = accentColor,
                    tagPrefix = "salawat",
                    onSelectInterval = { mins ->
                        onUpdateSettings(
                            settings.copy(
                                salawatIntervalMinutes = mins,
                                isSalawatReminderEnabled = true
                            )
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Offline Voices Picker (all 5 uploaded MP3s + Dhikr + Mute) with instant play/stop preview
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) Color(0xFF14271E) else Color(0xFFF1F5F9))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isArabic) "أصوات الصلاة على النبي ﷺ المدمجة بدون إنترنت (اضغط للاستماع والاختيار):"
                    else "Bundled Offline Salawat Voices (Tap to preview & select):",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = accentColor)
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    salawatVoices.forEach { voice ->
                        val isSelected = settings.selectedSalawatSound == voice
                        val isPlayingVoice = isAudioPlaying && currentlyPlayingSound == voice
                        Surface(
                            onClick = {
                                onUpdateSettings(
                                    settings.copy(
                                        selectedSalawatSound = voice,
                                        isSalawatVariedVoicesEnabled = if (voice == SoundType.MUTE) false else settings.isSalawatVariedVoicesEnabled
                                    )
                                )
                                if (voice == SoundType.MUTE) {
                                    AudioSynthService.stopSound()
                                } else if (isPlayingVoice) {
                                    AudioSynthService.stopSound()
                                } else {
                                    AudioSynthService.playNotificationTone(context, voice, settings.notificationVolume)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("salawat_voice_${voice.id}"),
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isPlayingVoice -> GoldAccent.copy(alpha = 0.22f)
                                isSelected -> accentColor.copy(alpha = 0.16f)
                                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                            },
                            border = BorderStroke(
                                width = if (isSelected || isPlayingVoice) 1.3.dp else 0.8.dp,
                                color = if (isPlayingVoice) GoldAccent else if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = when {
                                            voice == SoundType.MUTE -> Icons.Default.VolumeOff
                                            isPlayingVoice -> Icons.Default.Stop
                                            else -> Icons.Default.VolumeUp
                                        },
                                        contentDescription = if (isArabic) "تشغيل أو إيقاف الصوت" else "Play or stop sound",
                                        tint = when {
                                            isPlayingVoice -> Color(0xFFDC2626)
                                            isSelected -> accentColor
                                            else -> GoldAccent
                                        },
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = if (isArabic) voice.titleAr else voice.titleEn,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            ),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (voice.category == SoundCategory.SALAWAT) {
                                            Text(
                                                text = if (isArabic) "صوت حقيقي مدمج • يعمل بدون نت ✓" else "Authentic bundled voice • Offline ✓",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = accentColor,
                                                    fontSize = 11.sp
                                                )
                                            )
                                        }
                                    }
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = if (isArabic) "مختار" else "Selected",
                                        tint = accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            // Auto-rotate all 5 voices toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        onUpdateSettings(settings.copy(isSalawatVariedVoicesEnabled = !settings.isSalawatVariedVoicesEnabled))
                    }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = if (isArabic) "تنويع الأصوات الخمسة تلقائياً في كل مرة" else "Auto-Rotate All 5 Salawat Voices",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    )
                    Text(
                        text = if (isArabic) "يبدّل التطبيق تلقائياً بين الصيغ الخمسة مع كل تذكير دوري" else "Cycles through all 5 bundled Arabic voices on each reminder",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.5.sp)
                    )
                }
                Switch(
                    checked = settings.isSalawatVariedVoicesEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(isSalawatVariedVoicesEnabled = it)) },
                    modifier = Modifier.testTag("salawat_varied_voices_toggle")
                )
            }

            // Friday intensive toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        onUpdateSettings(settings.copy(isSalawatFridayIntensiveEnabled = !settings.isSalawatFridayIntensiveEnabled))
                    }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = if (isArabic) "مضاعفة التذكير يوم الجمعة ﷺ" else "Double Reminder Frequency on Fridays ﷺ",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    )
                    Text(
                        text = if (isArabic) "يقصّر الفاصل للنصف يوم الجمعة (بحد أدنى دقيقة واحدة) لإحياء السنة"
                        else "Halves the interval on Fridays (min 1 min) for extra blessings",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.5.sp)
                    )
                }
                Switch(
                    checked = settings.isSalawatFridayIntensiveEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(isSalawatFridayIntensiveEnabled = it)) },
                    modifier = Modifier.testTag("salawat_friday_intensive_toggle")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Instant Test Notification & Voice Preview Button
            Button(
                onClick = {
                    SalawatReminderReceiver.showSalawatNotification(
                        context = context,
                        isTestPreview = true
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("salawat_preview_notif_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor)
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = if (isDark) Color(0xFF061529) else Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isArabic) "جرّب إشعار وصوت الصلاة على النبي ﷺ الآن" else "Test Salawat Voice & Notification Now",
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isDark) Color(0xFF061529) else Color.White
                )
            }
        }
    }

    // 2. منبهات الأذكار والورد القرآني والتذكير الساعي (موحد بدون تعارض بين الربط التلقائي واليدوي)
    if (showCategory(
            SettingsCategory.ALERTS_ATHKAR,
            arrayOf("أذكار", "صباح", "مساء", "ذكي", "ساعي", "ورد", "قرآن", "مربوط", "fajar", "athkar", "morning", "evening", "hourly", "quran")
        )
    ) {
        val todayDate = remember(settings.customTimeZoneId) {
            LocalDate.now(NotificationOrchestrator.resolveZoneId(settings))
        }
        val dynamicMorningStr = remember(settings, todayDate) {
            NotificationOrchestrator.resolveDynamicAthkarTime(settings.copy(usePrayerAnchoredAthkarTimes = true), true, todayDate)
                .format(DateTimeFormatter.ofPattern("hh:mm a", if (isArabic) Locale("ar") else Locale.US))
        }
        val dynamicEveningStr = remember(settings, todayDate) {
            NotificationOrchestrator.resolveDynamicAthkarTime(settings.copy(usePrayerAnchoredAthkarTimes = true), false, todayDate)
                .format(DateTimeFormatter.ofPattern("hh:mm a", if (isArabic) Locale("ar") else Locale.US))
        }

        val athkarBadge = if (settings.usePrayerAnchoredAthkarTimes) {
            if (isArabic) "مربوطة بالصلاة" else "Prayer-Anchored"
        } else {
            if (isArabic) "مواعيد مخصصة" else "Custom Times"
        }

        SettingsSectionCard(
            badgeIcon = Icons.Default.NotificationsActive,
            initiallyExpanded = false,
            forceExpand = isSearching,
            title = if (isArabic) "منبهات الأذكار والذكر الساعي والقرآن" else "Athkar, Hourly Dhikr & Quran Wird",
            subtitle = if (isArabic) "ربط الصباح والمساء بالصلاة تلقائياً، الذكر الساعي، والأذكار الذكية"
            else "Prayer-anchored Athkar, hourly dhikr, smart triggers & daily Quran",
            statusBadge = athkarBadge,
            statusBadgeActive = settings.isMorningAthkarEnabled || settings.isEveningAthkarEnabled || settings.isHourlyDhikrEnabled
        ) {
            // 1. Auto Prayer-Anchored Athkar Timing (Unified right next to Morning/Evening!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) Color(0xFF14271E) else Color(0xFFF0F7F4))
                    .clickable {
                        val next = !settings.usePrayerAnchoredAthkarTimes
                        onUpdateSettings(settings.copy(usePrayerAnchoredAthkarTimes = next))
                        AthkarAlarmScheduler.scheduleAthkarAlarms(context)
                        SmartAthkarScheduler.scheduleAll(context)
                    }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = if (isArabic) "ربط أذكار الصباح والمساء بمواقيت الصلاة تلقائياً" else "Auto Prayer-Anchored Athkar Timing",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                    Text(
                        text = if (settings.usePrayerAnchoredAthkarTimes) {
                            if (isArabic) "نشط • الصباح ($dynamicMorningStr بعد الفجر بـ ١٥د) • المساء ($dynamicEveningStr بعد العصر بـ ٢٠د)"
                            else "Active • Morning $dynamicMorningStr (Fajr+15m) • Evening $dynamicEveningStr (Asr+20m)"
                        } else {
                            if (isArabic) "متوقف • اختر الأوقات يدوياً بالأسفل"
                            else "Off • Pick fixed manual times below"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (settings.usePrayerAnchoredAthkarTimes) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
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

            // Manual Morning & Evening times appear ONLY when not anchored (no more conflict!)
            AnimatedVisibility(visible = !settings.usePrayerAnchoredAthkarTimes) {
                Column(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SettingsToggleRow(
                        icon = Icons.Default.NotificationsActive,
                        title = if (isArabic) "منبه أذكار الصباح (يدوي)" else "Morning Athkar (Manual)",
                        subtitle = String.format(Locale.US, "%02d:%02d", settings.morningAthkarHour, settings.morningAthkarMinute),
                        checked = settings.isMorningAthkarEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(isMorningAthkarEnabled = it)) }
                    )
                    AnimatedVisibility(visible = settings.isMorningAthkarEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (hr in listOf(5, 6, 7, 8)) {
                                    val isSel = settings.morningAthkarHour == hr && settings.morningAthkarMinute == 0
                                    OutlinedButton(
                                        onClick = { onUpdateSettings(settings.copy(morningAthkarHour = hr, morningAthkarMinute = 0, isMorningAthkarEnabled = true)) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(containerColor = if (isSel) GoldAccent.copy(alpha = 0.25f) else Color.Transparent)
                                    ) {
                                        Text("$hr:00", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSel) accentColor else MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    android.app.TimePickerDialog(
                                        context,
                                        { _, h, m -> onUpdateSettings(settings.copy(morningAthkarHour = h, morningAthkarMinute = m, isMorningAthkarEnabled = true)) },
                                        settings.morningAthkarHour,
                                        settings.morningAthkarMinute,
                                        false
                                    ).show()
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text(if (isArabic) "تحديد وقت" else "Custom", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accentColor)
                            }
                        }
                    }

                    SettingsToggleRow(
                        icon = Icons.Default.NightsStay,
                        title = if (isArabic) "منبه أذكار المساء (يدوي)" else "Evening Athkar (Manual)",
                        subtitle = String.format(Locale.US, "%02d:%02d", settings.eveningAthkarHour, settings.eveningAthkarMinute),
                        checked = settings.isEveningAthkarEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(isEveningAthkarEnabled = it)) }
                    )
                    AnimatedVisibility(visible = settings.isEveningAthkarEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (hr in listOf(16, 17, 18, 19)) {
                                    val isSel = settings.eveningAthkarHour == hr && settings.eveningAthkarMinute == 0
                                    OutlinedButton(
                                        onClick = { onUpdateSettings(settings.copy(eveningAthkarHour = hr, eveningAthkarMinute = 0, isEveningAthkarEnabled = true)) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(containerColor = if (isSel) GoldAccent.copy(alpha = 0.25f) else Color.Transparent)
                                    ) {
                                        Text("$hr:00", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSel) accentColor else MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    android.app.TimePickerDialog(
                                        context,
                                        { _, h, m -> onUpdateSettings(settings.copy(eveningAthkarHour = h, eveningAthkarMinute = m, isEveningAthkarEnabled = true)) },
                                        settings.eveningAthkarHour,
                                        settings.eveningAthkarMinute,
                                        false
                                    ).show()
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text(if (isArabic) "تحديد وقت" else "Custom", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accentColor)
                            }
                        }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            // 2. Unified Hourly Dhikr + Sound Selector right inside!
            SettingsToggleRow(
                icon = Icons.Default.Notifications,
                title = if (isArabic) "التذكير الساعي بالأدعية والقرآن" else "Hourly Dhikr & Quran Reminder",
                subtitle = if (settings.isHourlyDhikrEnabled) {
                    val sName = if (isArabic) settings.hourlyDhikrSound.titleAr else settings.hourlyDhikrSound.titleEn
                    if (isArabic) "مفعّل • الصوت: $sName" else "Active • Voice: $sName"
                } else {
                    if (isArabic) "متوقف حالياً" else "Disabled"
                },
                checked = settings.isHourlyDhikrEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(isHourlyDhikrEnabled = it)) }
            )

            AnimatedVisibility(visible = settings.isHourlyDhikrEnabled) {
                val hourlySoundOptions = remember {
                    (listOf(SoundType.SYSTEM_DEFAULT) +
                        SoundType.getSalawatSounds() +
                        SoundType.getByCategory(SoundCategory.PRE_REMINDER) +
                        SoundType.getByCategory(SoundCategory.TAWASHIH) +
                        listOf(SoundType.MUTE)).distinct()
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color(0xFF14271E) else Color(0xFFF1F5F9))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isArabic) "صوت التذكير الساعي:" else "Hourly Reminder Sound:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = accentColor)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        hourlySoundOptions.forEach { soundOption ->
                            val isSelected = settings.hourlyDhikrSound == soundOption
                            Surface(
                                onClick = {
                                    onUpdateSettings(
                                        settings.copy(
                                            hourlyDhikrSound = soundOption,
                                            isHourlyDhikrSoundEnabled = soundOption != SoundType.MUTE
                                        )
                                    )
                                    if (soundOption != SoundType.MUTE) {
                                        AudioSynthService.playNotificationTone(context, soundOption, settings.notificationVolume)
                                    } else {
                                        AudioSynthService.stopSound()
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) accentColor else Color.Transparent,
                                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = if (isArabic) soundOption.titleAr else soundOption.titleEn,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) (if (isDark) Color(0xFF061529) else Color.White) else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            // 3. Smart Athkar Triggers Dialog
            SettingsItemRow(
                icon = Icons.Default.NotificationsActive,
                title = if (isArabic) "تخصيص التذكير الذكي بالأذكار" else "Smart Athkar Triggers Setup",
                subtitle = if (settings.smartAthkarSettings.isEnabled)
                    (if (isArabic) "مفعّل • تنبيهات الأذكار حسب أوقات اليوم" else "Active • Context-aware triggers")
                else
                    (if (isArabic) "متوقف • اضغط للتفعيل" else "Disabled • Tap to configure"),
                onClick = onOpenSmartAthkarDialog
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            // 4. Daily Quran Wird Reminder
            SettingsToggleRow(
                icon = Icons.Default.MenuBook,
                title = if (isArabic) "منبه الورد القرآني اليومي" else "Daily Quran Reading Reminder",
                subtitle = if (settings.isQuranReminderEnabled)
                    (if (isArabic) "مفعّل • الساعة ${String.format(Locale.US, "%02d:%02d", settings.quranReminderHour, settings.quranReminderMinute)}"
                    else "Active • ${String.format(Locale.US, "%02d:%02d", settings.quranReminderHour, settings.quranReminderMinute)}")
                else
                    (if (isArabic) "متوقف • اضغط للتفعيل" else "Disabled"),
                checked = settings.isQuranReminderEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(isQuranReminderEnabled = it)) }
            )

            AnimatedVisibility(visible = settings.isQuranReminderEnabled) {
                SettingsItemRow(
                    icon = Icons.Default.Alarm,
                    title = if (isArabic) "تغيير وقت الورد القرآني" else "Set Quran Reminder Time",
                    subtitle = String.format(Locale.US, "%02d:%02d", settings.quranReminderHour, settings.quranReminderMinute),
                    onClick = {
                        android.app.TimePickerDialog(
                            context,
                            { _, h, m -> onUpdateSettings(settings.copy(quranReminderHour = h, quranReminderMinute = m, isQuranReminderEnabled = true)) },
                            settings.quranReminderHour,
                            settings.quranReminderMinute,
                            false
                        ).show()
                    }
                )
            }
        }
    }

    // 3. السنن، قيام الليل، والوضع الصامت للمسجد
    if (showCategory(
            SettingsCategory.ALERTS_ATHKAR,
            arrayOf("صامت", "مسجد", "قيام", "وتر", "صيام", "إثنين", "خميس", "تأكيد الصلاة", "silent", "mosque", "qiyam", "fasting")
        )
    ) {
        val notificationManager = remember { context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager }
        var hasDndPermission by remember {
            mutableStateOf(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) notificationManager?.isNotificationPolicyAccessGranted == true
                else true
            )
        }
        var isSilentNow by remember { mutableStateOf(PrayerAlarmReceiver.isSilentModeActiveNow(context)) }
        val lifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    hasDndPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        notificationManager?.isNotificationPolicyAccessGranted == true
                    } else true
                    isSilentNow = PrayerAlarmReceiver.isSilentModeActiveNow(context)
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }

        val sunnahStatus = when {
            settings.isAutoPrayerSilentModeEnabled && settings.isQiyamNightReminderEnabled ->
                if (isArabic) "المسجد + القيام" else "Mosque + Qiyam"
            settings.isAutoPrayerSilentModeEnabled ->
                if (isArabic) "صامت ${settings.prayerSilentDurationMinutes}د" else "Silent ${settings.prayerSilentDurationMinutes}m"
            settings.isQiyamNightReminderEnabled ->
                if (isArabic) "قيام الليل مفعّل" else "Qiyam On"
            else -> if (isArabic) "السنن والنوافل" else "Sunnahs"
        }

        SettingsSectionCard(
            badgeIcon = Icons.Default.NightsStay,
            initiallyExpanded = false,
            forceExpand = isSearching,
            title = if (isArabic) "السنن والوضع الصامت وقت الصلاة" else "Sunnahs & Mosque Silent Mode",
            subtitle = if (isArabic) "الصامت التلقائي بالمسجد، منبه قيام الليل، صيام النوافل، ومتابعة الصلاة"
            else "Mosque silent mode, Qiyam alarm, fasting & prayer follow-up",
            statusBadge = sunnahStatus,
            statusBadgeActive = settings.isAutoPrayerSilentModeEnabled || settings.isQiyamNightReminderEnabled
        ) {
            SettingsToggleRow(
                icon = Icons.Default.VolumeOff,
                title = if (isArabic) "الوضع الصامت التلقائي (وضع المسجد)" else "Auto Silent Mode (Mosque Mode)",
                subtitle = if (isArabic) "تفعيل «عدم الإزعاج» تلقائياً وقت الصلاة وإعادته بعد ${settings.prayerSilentDurationMinutes} دقيقة"
                else "Do Not Disturb during prayer for ${settings.prayerSilentDurationMinutes}m",
                checked = settings.isAutoPrayerSilentModeEnabled,
                onCheckedChange = { isEnabled ->
                    onUpdateSettings(settings.copy(isAutoPrayerSilentModeEnabled = isEnabled))
                    if (isEnabled && !hasDndPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        try { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)) } catch (_: Exception) {}
                    }
                }
            )

            AnimatedVisibility(visible = settings.isAutoPrayerSilentModeEnabled) {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!hasDndPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        Surface(
                            onClick = {
                                try { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)) } catch (_: Exception) {}
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isDark) Color(0xFF332610) else Color(0xFFFEF3C7),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isArabic) "⚠️ اضغط هنا لمنح إذن (عدم الإزعاج) ليعمل وضع المسجد الصامت تلقائياً"
                                else "⚠️ Tap to grant Do Not Disturb access for Mosque Mode",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isDark) GoldAccentLight else Color(0xFF92400E),
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    MinuteDurationControl(
                        title = if (isArabic) "مدة الوضع الصامت بعد الأذان:" else "Silent duration:",
                        minutes = settings.prayerSilentDurationMinutes,
                        minMinutes = 1,
                        maxMinutes = 60,
                        isArabic = isArabic,
                        accentColor = accentColor,
                        textColor = MaterialTheme.colorScheme.onSurface,
                        quickPresets = listOf(10, 15, 20, 25, 30, 45),
                        onMinutesChange = { onUpdateSettings(settings.copy(prayerSilentDurationMinutes = it)) }
                    )

                    OutlinedButton(
                        onClick = {
                            if (isSilentNow) {
                                PrayerAlarmReceiver.restoreRingerNow(context)
                                isSilentNow = false
                                Toast.makeText(context, if (isArabic) "تمت إعادة صوت الهاتف 🔊" else "Ringer restored", Toast.LENGTH_SHORT).show()
                            } else {
                                val ok = PrayerAlarmReceiver.activateAutoSilentForPrayer(context, settings.prayerSilentDurationMinutes, isArabic)
                                isSilentNow = ok
                                Toast.makeText(
                                    context,
                                    if (ok) (if (isArabic) "تم تفعيل وضع المسجد الصامت لمدة ${settings.prayerSilentDurationMinutes}د 🔇" else "Mosque mode on")
                                    else (if (isArabic) "يرجى منح إذن عدم الإزعاج أولاً" else "Grant DND access first"),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("mosque_silent_toggle_now_button")
                    ) {
                        Text(
                            text = if (isSilentNow) {
                                if (isArabic) "🔊 إنهاء وضع المسجد وإعادة الصوت الآن" else "🔊 End Mosque Mode & Restore"
                            } else {
                                if (isArabic) "🕌 تفعيل وضع المسجد الآن (${settings.prayerSilentDurationMinutes} د)" else "🕌 Activate Mosque Mode Now (${settings.prayerSilentDurationMinutes}m)"
                            },
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) GoldAccentLight else accentColor
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            SettingsToggleRow(
                icon = Icons.Default.NightsStay,
                title = if (isArabic) "منبه قيام الليل وصلاة الوتر" else "Qiyam Al-Layl & Witr Alarm",
                subtitle = if (isArabic) "تنبيه في الثلث الأخير قبل الفجر بـ ${settings.qiyamMinutesBeforeFajr} دقيقة"
                else "${settings.qiyamMinutesBeforeFajr}m before Fajr",
                checked = settings.isQiyamNightReminderEnabled,
                onCheckedChange = { isEnabled ->
                    val updatedSmart = settings.smartAthkarSettings.copy(isQiyamEnabled = isEnabled)
                    onUpdateSettings(settings.copy(isQiyamNightReminderEnabled = isEnabled, smartAthkarSettings = updatedSmart))
                    PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                }
            )

            AnimatedVisibility(visible = settings.isQiyamNightReminderEnabled) {
                MinuteDurationControl(
                    title = if (isArabic) "موعد تنبيه القيام قبل الفجر:" else "Wakeup minutes before Fajr:",
                    minutes = settings.qiyamMinutesBeforeFajr,
                    minMinutes = 10,
                    maxMinutes = 180,
                    isArabic = isArabic,
                    accentColor = accentColor,
                    textColor = MaterialTheme.colorScheme.onSurface,
                    containerColor = if (isDark) Color(0xFF14271E) else Color(0xFFF1F5F9),
                    quickPresets = listOf(30, 45, 60, 75, 90, 120),
                    onMinutesChange = { mins ->
                        onUpdateSettings(settings.copy(qiyamMinutesBeforeFajr = mins))
                        PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                    }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            SettingsToggleRow(
                icon = Icons.Default.CalendarMonth,
                title = if (isArabic) "تذكير صيام الإثنين والخميس والأيام البيض" else "Sunnah Fasting Days Reminder",
                subtitle = if (isArabic) "إظهار بطاقة الصائم والإفطار والتذكير بنوافل الصيام" else "Show Fasting & Iftar card and evening reminders",
                checked = settings.isFastingDaysReminderEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(isFastingDaysReminderEnabled = it)) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            SettingsToggleRow(
                icon = Icons.Default.Mosque,
                title = if (isArabic) "الوضع التلقائي ليوم الجمعة وسورة الكهف" else "Smart Friday Auto-Pilot Mode",
                subtitle = if (isArabic) "إبراز سنن الجمعة وسورة الكهف وساعة الإجابة تلقائياً كل جمعة"
                else "Automatically surface Friday Sunnahs, Al-Kahf & last-hour dua every Friday",
                checked = settings.autoFridayModeEnabled,
                onCheckedChange = { enabled ->
                    val updatedSmart = settings.smartAthkarSettings.copy(isFridayKahfEnabled = enabled)
                    onUpdateSettings(settings.copy(autoFridayModeEnabled = enabled, smartAthkarSettings = updatedSmart))
                    SmartAthkarScheduler.scheduleAll(context)
                }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            SettingsToggleRow(
                icon = Icons.Default.NightsStay,
                title = if (isArabic) "الوضع التلقائي لشهر رمضان والمواسم" else "Smart Ramadan Auto-Pilot Mode",
                subtitle = if (isArabic) "تفعيل الإمساكية وأجواء رمضان تلقائياً عند دخول الشهر هجرياً"
                else "Automatically activate Ramadan schedule & ambiance when Hijri month starts",
                checked = settings.autoRamadanModeEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(autoRamadanModeEnabled = it)) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            SettingsToggleRow(
                icon = Icons.Default.MenuBook,
                title = if (isArabic) "التذكير بأذكار ما بعد الصلاة" else "Post-Prayer Adhkar Reminder",
                subtitle = if (isArabic) "عرض بطاقة أذكار دبر الصلاة عقب كل فريضة" else "Show post-prayer supplications card",
                checked = settings.isPostPrayerDhikrPromptEnabled,
                onCheckedChange = { isEnabled ->
                    val updatedSmart = settings.smartAthkarSettings.copy(isPostPrayerTriggerEnabled = isEnabled)
                    onUpdateSettings(settings.copy(isPostPrayerDhikrPromptEnabled = isEnabled, smartAthkarSettings = updatedSmart))
                }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            SettingsToggleRow(
                icon = Icons.Default.Alarm,
                title = if (isArabic) "تذكير تأكيد أداء الصلاة في جدول المحاسبة" else "Unmarked Prayer Follow-up Reminder",
                subtitle = if (settings.is15MinPrayerReminderEnabled)
                    (if (isArabic) "تذكير بعد ${settings.prayerReminderMinutes} دقيقة إذا لم تُسجّل الصلاة" else "Reminds ${settings.prayerReminderMinutes}m after prayer")
                else
                    (if (isArabic) "متوقف حالياً" else "Disabled"),
                checked = settings.is15MinPrayerReminderEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(is15MinPrayerReminderEnabled = it)) }
            )

            AnimatedVisibility(visible = settings.is15MinPrayerReminderEnabled) {
                MinuteDurationControl(
                    title = if (isArabic) "وقت تذكير المحاسبة بعد الأذان:" else "Follow-up minutes after Adhan:",
                    minutes = settings.prayerReminderMinutes,
                    minMinutes = 1,
                    maxMinutes = 60,
                    isArabic = isArabic,
                    accentColor = accentColor,
                    textColor = MaterialTheme.colorScheme.onSurface,
                    containerColor = if (isDark) Color(0xFF14271E) else Color(0xFFF1F5F9),
                    quickPresets = listOf(10, 15, 20, 25, 30, 45),
                    onMinutesChange = { onUpdateSettings(settings.copy(prayerReminderMinutes = it)) }
                )
            }
        }
    }
}

@Composable
fun AppearanceSettingsSections(
    settings: AppSettings,
    isArabic: Boolean,
    isDark: Boolean,
    accentColor: Color,
    isSearching: Boolean,
    showCategory: (SettingsCategory, Array<out String>) -> Boolean,
    onUpdateSettings: (AppSettings) -> Unit
) {
    if (showCategory(
            SettingsCategory.APPEARANCE,
            arrayOf("مظهر", "داكن", "ثيم", "لون", "لغة", "theme", "dark", "language", "color")
        )
    ) {
        val langShort = if (isArabic) "العربية" else "English"
        val themeShort = if (isDark) (if (isArabic) "داكن" else "Dark") else (if (isArabic) "فاتح" else "Light")
        SettingsSectionCard(
            badgeIcon = Icons.Default.Palette,
            initiallyExpanded = true,
            forceExpand = isSearching,
            title = if (isArabic) "المظهر والألوان واللغة" else "Theme, Colors & Language",
            subtitle = if (isArabic) "الوضع الداكن، لوحة الألوان، ولغة التطبيق" else "Dark mode, color palette & display language",
            statusBadge = "$themeShort • $langShort",
            statusBadgeActive = true
        ) {
            SettingsToggleRow(
                icon = Icons.Default.NightsStay,
                title = if (isArabic) "الوضع الداكن المريح للعين" else "Dark Mode Theme",
                subtitle = if (settings.isDarkTheme)
                    (if (isArabic) "مفعّل • ألوان داكنة مريحة للقراءة الليلية" else "Active • Night-friendly dark palette")
                else
                    (if (isArabic) "الوضع النهاري الفاتح نشط" else "Light Mode Active"),
                checked = settings.isDarkTheme,
                onCheckedChange = { onUpdateSettings(settings.copy(isDarkTheme = it)) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            Text(
                text = if (isArabic) "لون الثيم الرئيسي للتطبيق:" else "App Primary Theme Color:",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface),
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppThemeColor.entries.forEach { themeColor ->
                    val isSelected = settings.appThemeColor == themeColor
                    val swatchColor = when (themeColor) {
                        AppThemeColor.CELESTIAL_TEAL -> Color(0xFF15455C)
                        AppThemeColor.EMERALD -> Color(0xFF0F4C3A)
                        AppThemeColor.ROYAL_GOLD -> Color(0xFFB4881D)
                        AppThemeColor.DEEP_BLUE -> Color(0xFF2B2866)
                    }
                    Surface(
                        onClick = { onUpdateSettings(settings.copy(appThemeColor = themeColor)) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) swatchColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) GoldAccent else Color.Transparent),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(1.5.dp, GoldAccent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isArabic) themeColor.titleAr else themeColor.titleEn,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 11.sp
                                ),
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            Text(
                text = if (isArabic) "لغة العرض في التطبيق:" else "Display Language:",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    AppLanguage.ARABIC to "العربية",
                    AppLanguage.ENGLISH to "English"
                ).forEach { (lang, label) ->
                    val selected = settings.language == lang
                    Surface(
                        onClick = { onUpdateSettings(settings.copy(language = lang)) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) accentColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = if (selected) (if (isDark) Color(0xFF061529) else Color.White) else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCategory(
            SettingsCategory.APPEARANCE,
            arrayOf("خط", "قرآن", "أذكار", "هجري", "تباعد", "font", "hijri", "spacing")
        )
    ) {
        SettingsSectionCard(
            badgeIcon = Icons.Default.FormatSize,
            initiallyExpanded = false,
            forceExpand = isSearching,
            title = if (isArabic) "حجم الخطوط والتقويم الهجري" else "Fonts & Hijri Calendar",
            subtitle = if (isArabic) "تكبير خط القرآن والأذكار وتعديل التاريخ الهجري" else "Scale Quran & Azkar fonts and Hijri offset",
            statusBadge = "${settings.quranFontSize.toInt()}sp",
            statusBadgeActive = settings.hijriDateOffset != 0
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FormatSize, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "حجم خط القرآن الكريم" else "Quran Font Size",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    )
                }
                Text("${settings.quranFontSize.toInt()} sp", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = accentColor))
            }
            Slider(
                value = settings.quranFontSize,
                onValueChange = { onUpdateSettings(settings.copy(quranFontSize = it)) },
                valueRange = 16f..36f,
                steps = 20,
                colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = accentColor)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SwapVert, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "تباعد أسطر القرآن" else "Quran Line Spacing",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    )
                }
                Text("${String.format(Locale.US, "%.1f", settings.quranLineSpacing)}x", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = accentColor))
            }
            Slider(
                value = settings.quranLineSpacing,
                onValueChange = { onUpdateSettings(settings.copy(quranLineSpacing = it)) },
                valueRange = 1.6f..3.2f,
                steps = 7,
                colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = accentColor)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0A1D33))
                    .border(1.dp, GoldAccent.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "﴿ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ ﴾",
                    fontFamily = AmiriFontFamily,
                    fontSize = settings.quranFontSize.sp,
                    lineHeight = (settings.quranFontSize * settings.quranLineSpacing).sp,
                    color = GoldAccentLight,
                    textAlign = TextAlign.Center
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "حجم خط الأذكار والأدعية" else "Azkar Font Size",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    )
                }
                Text("${settings.azkarFontSize.toInt()} sp", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = accentColor))
            }
            Slider(
                value = settings.azkarFontSize,
                onValueChange = { onUpdateSettings(settings.copy(azkarFontSize = it)) },
                valueRange = 14f..32f,
                steps = 18,
                colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = accentColor)
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isArabic) "تعديل التاريخ الهجري" else "Hijri Date Offset",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        )
                        val previewHijri = HijriCalendarHelper.getFormattedHijriDate(LocalDate.now(), settings.language, settings.hijriDateOffset)
                        Text(text = previewHijri, style = MaterialTheme.typography.labelSmall.copy(color = accentColor, fontWeight = FontWeight.Bold))
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (settings.hijriDateOffset > -3) onUpdateSettings(settings.copy(hijriDateOffset = settings.hijriDateOffset - 1)) },
                        modifier = Modifier.size(36.dp)
                    ) { Icon(Icons.Default.Remove, contentDescription = "Minus", tint = accentColor) }
                    Text(
                        text = "${if (settings.hijriDateOffset > 0) "+" else ""}${settings.hijriDateOffset}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    IconButton(
                        onClick = { if (settings.hijriDateOffset < 3) onUpdateSettings(settings.copy(hijriDateOffset = settings.hijriDateOffset + 1)) },
                        modifier = Modifier.size(36.dp)
                    ) { Icon(Icons.Default.Add, contentDescription = "Plus", tint = accentColor) }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WidgetsOverlaySettingsSections(
    context: Context,
    settings: AppSettings,
    isArabic: Boolean,
    isDark: Boolean,
    accentColor: Color,
    isSearching: Boolean,
    showCategory: (SettingsCategory, Array<out String>) -> Boolean,
    onUpdateSettings: (AppSettings) -> Unit,
    onPinWidget: (Class<*>) -> Unit,
    onPinAppShortcut: () -> Unit
) {
    if (showCategory(
            SettingsCategory.WIDGETS_OVERLAY,
            arrayOf("إشعار دائم", "شريط الحالة", "ألوان", "تداخل", "persistent", "status bar", "notification")
        )
    ) {
        SettingsSectionCard(
            badgeIcon = Icons.Default.Notifications,
            initiallyExpanded = true,
            forceExpand = isSearching,
            title = if (isArabic) "شريط الإشعار الدائم ومزيج الألوان" else "Persistent Status Bar Notification",
            subtitle = if (isArabic) "عرض المواقيت والعد التنازلي في شريط الإشعارات" else "Live prayer schedule & countdown in notification bar",
            statusBadge = if (settings.isAlwaysOnServiceEnabled) (if (isArabic) "نشط" else "Active") else (if (isArabic) "متوقف" else "Off"),
            statusBadgeActive = settings.isAlwaysOnServiceEnabled
        ) {
            SettingsToggleRow(
                icon = Icons.Default.NotificationsActive,
                title = if (isArabic) "تفعيل الإشعار الدائم لمواقيت الصلاة" else "Enable Persistent Prayer Notification",
                subtitle = if (settings.isAlwaysOnServiceEnabled)
                    (if (isArabic) "مفعّل • يعرض الصلوات الخمس والعد التنازلي" else "Active • Shows 5 prayers & countdown")
                else
                    (if (isArabic) "متوقف حالياً" else "Disabled"),
                checked = settings.isAlwaysOnServiceEnabled,
                onCheckedChange = { isEnabled ->
                    onUpdateSettings(settings.copy(isAlwaysOnServiceEnabled = isEnabled))
                    if (isEnabled) PrayerForegroundService.startOrUpdateService(context)
                    else PrayerForegroundService.stopService(context)
                }
            )

            AnimatedVisibility(visible = settings.isAlwaysOnServiceEnabled) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isArabic) "لون الإشعار الدائم:" else "Notification Color Theme:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = accentColor)
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PersistentNotificationTheme.entries.forEach { notifTheme ->
                            val isSelected = settings.persistentNotificationTheme == notifTheme
                            Surface(
                                onClick = {
                                    onUpdateSettings(settings.copy(persistentNotificationTheme = notifTheme))
                                    PrayerForegroundService.startOrUpdateService(context)
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = Color(notifTheme.primaryColorHex),
                                border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) Color(notifTheme.accentColorHex) else Color.White.copy(alpha = 0.25f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isSelected) Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                    Text(
                                        text = if (isArabic) notifTheme.titleAr else notifTheme.titleEn,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            SettingsToggleRow(
                icon = Icons.Default.MusicNote,
                title = if (isArabic) "منع تداخل الإشعارات أثناء تلاوة القرآن" else "Mute Alerts During Quran Recitation",
                subtitle = if (isArabic) "كتم نغمات الإشعارات تلقائياً أثناء تشغيل المصحف أو الإذاعة" else "Auto-mute notification tones while Quran audio plays",
                checked = settings.muteNotificationsDuringQuran,
                onCheckedChange = { onUpdateSettings(settings.copy(muteNotificationsDuringQuran = it)) }
            )
        }
    }

    if (showCategory(
            SettingsCategory.WIDGETS_OVERLAY,
            arrayOf("عائم", "فقاعة", "ظهور", "شفافية", "floating", "bubble", "overlay")
        )
    ) {
        val hasOverlayPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Settings.canDrawOverlays(context) else true
        var isOverlayEnabled by remember(settings.isFloatingOverlayServiceEnabled) { mutableStateOf(settings.isFloatingOverlayServiceEnabled) }

        SettingsSectionCard(
            badgeIcon = Icons.Default.OpenInNew,
            initiallyExpanded = false,
            forceExpand = isSearching,
            title = if (isArabic) "الفقاعة العائمة على الشاشة" else "Floating Screen Bubble",
            subtitle = if (isArabic) "عرض العد التنازلي والمسبحة فوق التطبيقات" else "Prayer countdown & Tasbih bubble over apps",
            statusBadge = if (isOverlayEnabled) (if (isArabic) "مفعّلة" else "On") else (if (isArabic) "متوقفة" else "Off"),
            statusBadgeActive = isOverlayEnabled
        ) {
            SettingsToggleRow(
                icon = Icons.Default.OpenInNew,
                title = if (isArabic) "تفعيل الزر العائم على الشاشة" else "Enable Floating Screen Bubble",
                subtitle = if (isArabic) "يظل عائماً خارج التطبيق للعد التنازلي والتسبيح" else "Persists outside the app for countdown & dhikr",
                checked = isOverlayEnabled,
                onCheckedChange = { enabled ->
                    if (enabled) {
                        if (!hasOverlayPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            val opened = DeviceCapabilityDetector.openOverlayPermissionSafely(context)
                            if (opened) {
                                Toast.makeText(context, if (isArabic) "يرجى تفعيل إذن الظهور فوق التطبيقات أولاً" else "Please enable overlay permission first", Toast.LENGTH_LONG).show()
                            } else {
                                onUpdateSettings(settings.copy(isSystemOverlaySupportedAndAllowed = false, isFloatingOverlayServiceEnabled = false))
                                Toast.makeText(context, if (isArabic) "💚 يعمل هاتفك بنظام التوافق الذكي المدمج بكفاءة 100% ✨" else "💚 Smart Compatibility Mode active ✨", Toast.LENGTH_LONG).show()
                            }
                        } else {
                            isOverlayEnabled = true
                            onUpdateSettings(settings.copy(isFloatingOverlayServiceEnabled = true))
                            try { ContextCompat.startForegroundService(context, Intent(context, PersistentFloatingOverlayService::class.java)) } catch (_: Exception) {}
                        }
                    } else {
                        isOverlayEnabled = false
                        onUpdateSettings(settings.copy(isFloatingOverlayServiceEnabled = false))
                        try { context.stopService(Intent(context, PersistentFloatingOverlayService::class.java)) } catch (_: Exception) {}
                    }
                }
            )

            AnimatedVisibility(visible = isOverlayEnabled) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color(0xFF14271E) else Color(0xFFF8FAFC))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SettingsToggleRow(
                        icon = Icons.Default.Widgets,
                        title = if (isArabic) "وضع الكبسولة الذكية (Mini Pill)" else "Smart Mini-Pill Mode",
                        subtitle = if (isArabic) "عرض الصلاة والعد التنازلي مباشرة" else "Shows countdown in collapsed pill",
                        checked = settings.isOverlayMiniPillMode,
                        onCheckedChange = {
                            onUpdateSettings(settings.copy(isOverlayMiniPillMode = it))
                            PersistentFloatingOverlayService.notifySettingsChanged(context)
                        }
                    )
                    SettingsToggleRow(
                        icon = Icons.Default.NightsStay,
                        title = if (isArabic) "التخفي اللطيف على الحافة (Auto-Dim)" else "Auto-Dim When Idle",
                        subtitle = if (isArabic) "تهدئة الشفافية تلقائياً بعد ٦ ثوانٍ" else "Fades opacity after 6s idle",
                        checked = settings.isOverlayAutoDimEnabled,
                        onCheckedChange = {
                            onUpdateSettings(settings.copy(isOverlayAutoDimEnabled = it))
                            PersistentFloatingOverlayService.notifySettingsChanged(context)
                        }
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isArabic) "شفافية النافذة" else "Transparency", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("${(settings.overlayTransparency * 100).toInt()}%", fontSize = 12.sp, color = accentColor, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = settings.overlayTransparency.coerceIn(0.30f, 1.0f),
                        onValueChange = {
                            onUpdateSettings(settings.copy(overlayTransparency = it))
                            PersistentFloatingOverlayService.notifySettingsChanged(context)
                        },
                        valueRange = 0.30f..1.0f,
                        colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = accentColor)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isArabic) "حجم الزر المصغّر" else "Bubble Scale", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("${(settings.overlaySizeScale * 100).toInt()}%", fontSize = 12.sp, color = accentColor, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = settings.overlaySizeScale.coerceIn(0.75f, 1.35f),
                        onValueChange = {
                            onUpdateSettings(settings.copy(overlaySizeScale = it))
                            PersistentFloatingOverlayService.notifySettingsChanged(context)
                        },
                        valueRange = 0.75f..1.35f,
                        colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = accentColor)
                    )
                }
            }
        }
    }

    if (showCategory(
            SettingsCategory.WIDGETS_OVERLAY,
            arrayOf("ودجت", "اختصار", "سطح المكتب", "widget", "shortcut", "home screen")
        )
    ) {
        SettingsSectionCard(
            badgeIcon = Icons.Default.Widgets,
            initiallyExpanded = false,
            forceExpand = isSearching,
            title = if (isArabic) "ودجت واختصارات الشاشة الرئيسية" else "Home Screen Widgets & Shortcuts",
            subtitle = if (isArabic) "أضف ودجت المواقيت أو الذكر أو المسبحة لشاشة هاتفك" else "Pin prayer times, daily dhikr or tasbih widgets"
        ) {
            WidgetPinActionRow(Icons.Default.Widgets, if (isArabic) "ودجت جدول مواقيت الصلاة (الكامل)" else "Full Prayer Schedule Widget", if (isArabic) "عرض الصلوات الخمس والعد التنازلي" else "5 prayers & countdown", if (isArabic) "تثبيت" else "Add", isDark) { onPinWidget(OmarFullScheduleWidget::class.java) }
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            WidgetPinActionRow(Icons.Default.Alarm, if (isArabic) "ودجت الصلاة القادمة (المصغر)" else "Compact Next Prayer Widget", if (isArabic) "بطاقة مركزة للصلاة القادمة" else "Compact next prayer card", if (isArabic) "تثبيت" else "Add", isDark) { onPinWidget(OmarNextPrayerWidget::class.java) }
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            WidgetPinActionRow(Icons.Default.MenuBook, if (isArabic) "ودجت ذكر وآية اليوم" else "Daily Dhikr & Ayah Widget", if (isArabic) "آية قرآنية أو ذكر متجدد" else "Daily verse & dhikr", if (isArabic) "تثبيت" else "Add", isDark) { onPinWidget(OmarDailyDhikrWidget::class.java) }
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            WidgetPinActionRow(Icons.Default.Mosque, if (isArabic) "ودجت المسبحة السريعة (+1 فوري)" else "Quick Tasbih Widget", if (isArabic) "عداد تسبيح مباشر" else "Tap-to-count widget", if (isArabic) "تثبيت" else "Add", isDark) { onPinWidget(OmarTasbihWidget::class.java) }
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            WidgetPinActionRow(Icons.Default.AddHome, if (isArabic) "اختصار التطبيق على الشاشة الرئيسية" else "Pin App Shortcut", if (isArabic) "أيقونة تشغيل سريعة" else "Launcher shortcut", if (isArabic) "إضافة" else "Pin", isDark) { onPinAppShortcut() }
        }
    }
}

@Composable
fun SystemBackupSettingsSections(
    context: Context,
    settings: AppSettings,
    isArabic: Boolean,
    isDark: Boolean,
    accentColor: Color,
    isSearching: Boolean,
    showCategory: (SettingsCategory, Array<out String>) -> Boolean,
    onUpdateSettings: (AppSettings) -> Unit,
    onOpenDevicePerfDialog: () -> Unit,
    onExportJsonFile: () -> Unit,
    onImportJsonFile: () -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenShareDialog: () -> Unit,
    onShowWelcomeDialog: () -> Unit,
    onShowWhatsNewDialog: () -> Unit = {},
    onOpenPrivacyDialog: () -> Unit,
    onOpenResetDialog: () -> Unit
) {
    // 1. صحة المنبهات وأداء الجهاز (موحد بدون تكرار أذونات البطارية و الدقة)
    if (showCategory(
            SettingsCategory.SYSTEM_BACKUP,
            arrayOf("أداء", "جهاز", "قوي", "متوسط", "ضعيف", "بطارية", "أذونات", "سكون", "صحة", "تشخيص", "فحص", "اختبار", "performance", "battery", "permissions", "health", "diagnostics")
        )
    ) {
        val healthSnap = remember(context) { NotificationOrchestrator.inspectAlertHealth(context) }
        SettingsSectionCard(
            badgeIcon = Icons.Default.Bolt,
            initiallyExpanded = true,
            forceExpand = isSearching,
            title = if (isArabic) "صحة المنبهات وأداء الجهاز" else "Alarm Health & Device Performance",
            subtitle = if (isArabic) "تشخيص أذونات البطارية والدقة، وضع أداء الجهاز، واختبار القفل الحي"
            else "Battery & exact alarm checks, performance tier & 10s live test",
            statusBadge = if (isArabic) "جاهزية ${healthSnap.readinessPercent}%" else "${healthSnap.readinessPercent}% Ready",
            statusBadgeActive = healthSnap.readinessPercent >= 80
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) Color(0xFF142A20) else Color(0xFFF0FDF4))
                    .border(1.dp, accentColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .clickable { onOpenDevicePerfDialog() }
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isArabic) settings.devicePerformanceTier.titleAr else settings.devicePerformanceTier.titleEn,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, color = accentColor, fontSize = 13.5.sp)
                    )
                    Text(
                        text = if (isArabic) "اضغط لتغيير وضع الأداء أو التوافق مع التطبيق" else "Tap to adjust device compatibility tier",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF10B981), fontSize = 11.sp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = onOpenDevicePerfDialog,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor
                ) {
                    Text(
                        text = if (isArabic) "تغيير" else "Change",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFF061529) else Color.White
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Single Unified Diagnostics Card (all 6 OS checks + resync + 10s lock test + log)
            AlertHealthDiagnosticsCard(
                settings = settings,
                isArabic = isArabic,
                accentColor = accentColor,
                onUpdateSettings = onUpdateSettings,
                showSmartToggles = false
            )
        }
    }

    // 2. النسخ الاحتياطي واستعادة البيانات
    if (showCategory(
            SettingsCategory.SYSTEM_BACKUP,
            arrayOf("نسخ", "احتياطي", "استعادة", "ختمة", "حافظة", "ملف", "backup", "restore", "json", "clipboard")
        )
    ) {
        SettingsSectionCard(
            badgeIcon = Icons.Default.Save,
            initiallyExpanded = false,
            forceExpand = isSearching,
            title = if (isArabic) "النسخ الاحتياطي واستعادة البيانات" else "Backup & Restore",
            subtitle = if (isArabic) "حفظ واسترجاع إعداداتك والختمة والحفظ والعبادات والقضاء" else "Export or import settings, Khatmah, Hifz, Qadaa & Worship data"
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EmeraldPrimary.copy(alpha = if (isDark) 0.2f else 0.08f),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Text(
                    text = BackupRestoreManager.getBackupSummary(context, isArabic),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isDark) GoldAccentLight else EmeraldPrimary,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 16.sp
                    ),
                    modifier = Modifier.padding(10.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onExportJsonFile,
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = if (isArabic) "حفظ كملف JSON" else "Save JSON", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onImportJsonFile,
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                    border = BorderStroke(1.dp, GoldAccent),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Sync, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "استعادة من ملف" else "Restore File",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            SettingsItemRow(
                icon = Icons.Default.CloudUpload,
                title = if (isArabic) "نسخ النسخة الاحتياطية للحافظة" else "Copy Backup to Clipboard",
                subtitle = if (isArabic) "نسخ كافة إعداداتك وتقدمك كنص" else "Copy settings & progress as text",
                onClick = {
                    try {
                        val json = BackupRestoreManager.exportAppDataAsJson(context)
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("OmarBackup", json))
                        Toast.makeText(context, if (isArabic) "تم نسخ النسخة الاحتياطية للحافظة ✅" else "Copied backup JSON ✅", Toast.LENGTH_LONG).show()
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                    }
                }
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            SettingsItemRow(
                icon = Icons.Default.Sync,
                title = if (isArabic) "استعادة النسخة الاحتياطية من الحافظة" else "Restore from Clipboard",
                subtitle = if (isArabic) "لصق واستعادة الإعدادات فوراً" else "Restore immediately from clipboard text",
                onClick = {
                    try {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clipData = clipboard.primaryClip
                        val jsonText = clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString().orEmpty()
                        if (jsonText.contains("settings") || jsonText.contains("version")) {
                            if (BackupRestoreManager.importAppDataFromJson(context, jsonText)) {
                                onUpdateSettings(SettingsDataStore(context).loadSettings())
                                OmarWidgetUpdater.updateAllWidgets(context)
                                Toast.makeText(context, if (isArabic) "تمت الاستعادة بنجاح ✅" else "Restored successfully ✅", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, if (isArabic) "فشل تحليل البيانات" else "Invalid JSON", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            Toast.makeText(context, if (isArabic) "الحافظة لا تحتوي على نسخة احتياطية صالحة" else "Clipboard has no valid backup", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    }

    // 3. عن التطبيق والتحديثات وإعادة الضبط
    if (showCategory(
            SettingsCategory.SYSTEM_BACKUP,
            arrayOf("تحديث", "مشاركة", "استعادة الضبط", "ترحيب", "مساجد", "إصدار", "خصوصية", "أذونات", "سياسة", "update", "reset", "share", "about", "privacy")
        )
    ) {
        SettingsSectionCard(
            badgeIcon = Icons.Default.Info,
            initiallyExpanded = false,
            forceExpand = isSearching,
            title = if (isArabic) "عن التطبيق والتحديثات وإعادة الضبط" else "About, Updates & Reset",
            subtitle = if (isArabic) "الإصدار ${BuildConfig.VERSION_NAME} • صدقة جارية بدون إعلانات" else "v${BuildConfig.VERSION_NAME} • 100% Ad-Free",
            statusBadge = "v${BuildConfig.VERSION_NAME}",
            statusBadgeActive = false
        ) {
            Button(
                onClick = onCheckUpdates,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = if (isArabic) "فحص التحديثات الجديدة" else "Check for In-App Updates", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            SettingsItemRow(Icons.Default.Share, if (isArabic) "مشاركة التطبيق كصدقة جارية" else "Share App", if (isArabic) "شارك التطبيق ليعم الأجر" else "Share for ongoing rewards", onOpenShareDialog)
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            SettingsItemRow(
                icon = Icons.Default.Mosque,
                title = if (isArabic) "البحث عن أقرب المساجد" else "Find Nearby Mosques",
                subtitle = if (isArabic) "عرض المساجد القريبة على الخريطة" else "Locate nearest mosques on map",
                onClick = {
                    try {
                        val geoUri = if (settings.customLatitude != 0.0 && settings.customLongitude != 0.0) {
                            Uri.parse("geo:${settings.customLatitude},${settings.customLongitude}?q=mosque")
                        } else {
                            Uri.parse("geo:0,0?q=" + Uri.encode("مساجد قريبة"))
                        }
                        context.startActivity(Intent(Intent.ACTION_VIEW, geoUri))
                    } catch (_: Exception) {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode("مساجد قريبة"))))
                    }
                }
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            SettingsItemRow(Icons.Default.Info, if (isArabic) "عرض دليل الترحيب والمميزات" else "Show Welcome Guide", if (isArabic) "نظرة سريعة على خصائص التطبيق" else "Overview of features", onShowWelcomeDialog)
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            SettingsItemRow(Icons.Default.AutoAwesome, if (isArabic) "ما الجديد في الإصدار ${BuildConfig.VERSION_NAME}" else "What's New in v${BuildConfig.VERSION_NAME}", if (isArabic) "استعرض أحدث التعديلات والمزايا المضافة" else "View latest updates and improvements", onShowWhatsNewDialog)
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            SettingsItemRow(Icons.Default.Shield, if (isArabic) "سياسة الخصوصية وشفافية الأذونات" else "Privacy Policy & Permissions", if (isArabic) "أمان بياناتك وتوضيح الأذونات" else "Data safety & live permissions", onOpenPrivacyDialog)
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isArabic) "استعادة الضبط الافتراضي" else "Reset to Default Settings",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFFDC2626), fontSize = 14.sp)
                    )
                    Text(
                        text = if (isArabic) "إعادة كافة الإعدادات والأصوات لوضع المصنع" else "Restore all settings to defaults",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    )
                }
                OutlinedButton(
                    onClick = onOpenResetDialog,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                    border = BorderStroke(1.dp, Color(0xFFDC2626).copy(alpha = 0.5f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(text = if (isArabic) "إعادة تعيين" else "Reset", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                }
            }
        }
    }
}

@Composable
private fun WidgetPinActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    buttonLabel: String,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = title, tint = if (isDark) GoldAccent else EmeraldPrimary, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp))
                Text(text = subtitle, style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            onClick = onClick,
            modifier = Modifier.minimumInteractiveComponentSize(),
            shape = RoundedCornerShape(10.dp),
            color = if (isDark) GoldAccent else Color(0xFF0F4738)
        ) {
            Text(
                text = buttonLabel,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color(0xFF0C1410) else Color.White,
                    fontSize = 12.sp
                ),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}
