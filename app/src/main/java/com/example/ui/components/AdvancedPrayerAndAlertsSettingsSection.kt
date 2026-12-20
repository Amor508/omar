package com.example.ui.components

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioSynthService
import com.example.model.AlertScreenType
import com.example.model.AppSettings
import com.example.model.PrayerType
import com.example.model.SoundCategory
import com.example.model.SoundType
import com.example.service.AthkarAlarmScheduler
import com.example.service.HourlyDhikrScheduler
import com.example.service.PrayerAlarmReceiver
import com.example.service.PrayerAlarmScheduler
import com.example.service.PrayerForegroundService
import com.example.service.PrayerTimesWorker
import com.example.service.QuranReminderScheduler
import com.example.service.SmartAthkarScheduler
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdvancedPrayerAndAlertsSettingsSection(
    settings: AppSettings,
    isArabic: Boolean,
    isDark: Boolean,
    currentlyPlayingSound: SoundType?,
    onUpdateSettings: (AppSettings) -> Unit,
    onPlaySoundPreview: (SoundType) -> Unit,
    onStopSoundPreview: () -> Unit,
    onTestAlertScreen: (PrayerType, AlertScreenType, SoundType?) -> Unit
) {
    val context = LocalContext.current
    val accentColor = if (isDark) GoldAccent else EmeraldPrimary
    val cardBg = if (isDark) Color(0xFF0E1F19) else Color.White
    val innerBoxBg = if (isDark) Color(0xFF152921) else Color(0xFFF1F7F4)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // =========================================================================
        // 1. VARIED MULTI-MUEZZIN ADHAN SYSTEM + INDEPENDENT FAJR ADHAN
        // =========================================================================
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Shuffle, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isArabic) "نظام الأذان المتنوع + أذان الفجر المستقل 🎙️" else "Varied Muezzins & Independent Fajr 🎙️",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 15.5.sp
                                )
                            )
                            Text(
                                text = if (isArabic) "تنوع تلقائي لأصوات المؤذنين في الظهر والعصر والمغرب والعشاء مع بقاء الفجر مستقلاً" else "Rotate selected Muezzins across daily prayers while keeping Fajr independent",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.5.sp
                                )
                            )
                        }
                    }

                    Switch(
                        checked = settings.isVariedAthanEnabled,
                        onCheckedChange = { enabled ->
                            onUpdateSettings(settings.copy(isVariedAthanEnabled = enabled))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = if (isDark) Color(0xFF0A1914) else Color.White,
                            checkedTrackColor = accentColor
                        )
                    )
                }

                // Today's Varied Muezzin Schedule Preview Strip
                val todaySeed = remember { LocalDate.now().dayOfYear }
                var previewDayShift by remember { mutableIntStateOf(0) }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = innerBoxBg,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) "📅 جدول المؤذنين المتنوع لصلوات اليوم:" else "📅 Today's Varied Muezzin Lineup:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = accentColor
                            )
                            Surface(
                                onClick = {
                                    previewDayShift = (previewDayShift + 1) % 15
                                    // Rotate pool order slightly so user gets a fresh shuffle immediately
                                    val shuffledIds = settings.getVariedAthanPool().shuffled().joinToString(",") { it.name }
                                    onUpdateSettings(settings.copy(variedAthanPoolIds = shuffledIds, isVariedAthanEnabled = true))
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = accentColor.copy(alpha = 0.2f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = accentColor, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isArabic) "تدوير المؤذنين الآن 🎲" else "Shuffle Lineup 🎲",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor
                                    )
                                }
                            }
                        }

                        val isTodayFriday = remember { LocalDate.now().dayOfWeek == java.time.DayOfWeek.FRIDAY }
                        val prayersList = listOf(PrayerType.FAJR, PrayerType.DHUHR, PrayerType.ASR, PrayerType.MAGHRIB, PrayerType.ISHA)
                        prayersList.forEach { pType ->
                            val resolvedMuezzin = settings.resolveAthanSoundForPrayer(pType, todaySeed + previewDayShift)
                            val isPlayingThis = currentlyPlayingSound == resolvedMuezzin
                            val displayPrayerName = pType.getDisplayName(isArabic, isTodayFriday)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (pType == PrayerType.FAJR) GoldAccent.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.05f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (pType == PrayerType.FAJR) "🌅 $displayPrayerName (مستقل):" else "🕌 $displayPrayerName:",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = if (pType == PrayerType.FAJR) GoldAccent else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isArabic) resolvedMuezzin.titleAr else resolvedMuezzin.titleEn,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                Surface(
                                    onClick = {
                                        if (isPlayingThis) onStopSoundPreview() else onPlaySoundPreview(resolvedMuezzin)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isPlayingThis) Color(0xFFEF4444) else accentColor.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = if (isPlayingThis) (if (isArabic) "إيقاف ⏹️" else "Stop") else (if (isArabic) "استماع 🔊" else "Listen"),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPlayingThis) Color.White else accentColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Multi-Muezzin Selection Pool for Daily Prayers (Dhuhr, Asr, Maghrib, Isha)
                AnimatedVisibility(visible = settings.isVariedAthanEnabled) {
                    val allGeneralMuezzins = remember {
                        SoundType.getByCategory(SoundCategory.ATHAN).filter { !it.isFajrOnlyAthan }
                    }
                    val currentPoolSet = remember(settings.variedAthanPoolIds) {
                        settings.getVariedAthanPool().toSet()
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isArabic) "✅ اختر المؤذنين المشاركين في التنوع التلقائي (للظهر/الجمعة والعصر والمغرب والعشاء):" else "✅ Select Muezzins included in the rotation pool:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            allGeneralMuezzins.forEach { muezzin ->
                                val isInPool = muezzin in currentPoolSet
                                Surface(
                                    onClick = {
                                        val updatedSet = currentPoolSet.toMutableSet()
                                        if (isInPool && updatedSet.size > 1) {
                                            updatedSet.remove(muezzin)
                                        } else {
                                            updatedSet.add(muezzin)
                                        }
                                        onUpdateSettings(
                                            settings.copy(variedAthanPoolIds = updatedSet.joinToString(",") { it.name })
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isInPool) accentColor.copy(alpha = 0.2f) else innerBoxBg,
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isInPool) accentColor else Color.Gray.copy(alpha = 0.25f)
                                    )
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isInPool) Icons.Default.CheckCircle else Icons.Default.Mosque,
                                            contentDescription = null,
                                            tint = if (isInPool) accentColor else Color.Gray,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = if (isArabic) muezzin.titleAr.removePrefix("أذان ") else muezzin.titleEn,
                                            fontSize = 11.sp,
                                            fontWeight = if (isInPool) FontWeight.Bold else FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = accentColor.copy(alpha = 0.15f))

                // Independent Fajr Adhan Configuration ("الصلاة خير من النوم")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) "🌅 تخصيص أذان الفجر المستقل (الصلاة خير من النوم)" else "🌅 Dedicated Fajr Adhan Setting",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                color = GoldAccent
                            )
                            Text(
                                text = if (isArabic) "أذان الفجر منفصل تماماً عن بقية الصلوات (يشمل أذان الفجر للشيخ عصام بخاري وطوبار والحرم)" else "Fajr Adhan is configured independently from other prayers",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    val fajrCandidates = remember {
                        SoundType.getByCategory(SoundCategory.ATHAN).filter { it.isFajrOnlyAthan }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        fajrCandidates.forEach { fajrOption ->
                            val isSelected = settings.fajrSettings.selectedAthanSound == fajrOption
                            Surface(
                                onClick = {
                                    val updatedFajr = settings.fajrSettings.copy(selectedAthanSound = fajrOption)
                                    onUpdateSettings(settings.copy(fajrSettings = updatedFajr))
                                    onPlaySoundPreview(fajrOption)
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) GoldAccent else innerBoxBg,
                                border = BorderStroke(1.dp, if (isSelected) GoldAccent else GoldAccent.copy(alpha = 0.3f))
                            ) {
                                Text(
                                    text = if (isArabic) fajrOption.titleAr else fajrOption.titleEn,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color(0xFF0A1914) else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // =========================================================================
        // 2. ALERT SCREENS, KEEP-SCREEN-ON & SYNCHRONIZED ADHAN LYRICS SETTINGS
        // =========================================================================
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isArabic) "شاشات التنبيه والإقامة وصوت ما بعد الأذان 📱✨" else "Alert Screens, Iqama & Post-Adhan Sound 📱✨",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.5.sp
                            )
                        )
                        Text(
                            text = if (isArabic) "التحكم في تفعيل الإقامة، واختيار الصوت بعد الأذان، وعبارات الأذان المتزامنة" else "Control Iqama alerts, post-Adhan sound, and synchronized Adhan phrases",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.5.sp
                            )
                        )
                    }
                }

                // Toggle 0: Global Iqama Enable / Disable Switch
                SettingToggleRowItem(
                    title = if (isArabic) "تفعيل تنبيهات إقامة الصلاة لجميع الصلوات 📢" else "Enable Iqama Alerts for Prayers 📢",
                    subtitle = if (isArabic) "يمكنك إيقاف هذا الزر إذا كنت لا ترغب في تنبيهات الإقامة نهائياً" else "Turn off if you do not want Iqama alerts after Adhan",
                    checked = settings.isIqamaEnabled,
                    accentColor = accentColor,
                    isDark = isDark,
                    onCheckedChange = { enabled ->
                        onUpdateSettings(
                            settings.copy(
                                isIqamaEnabled = enabled,
                                fajrSettings = settings.fajrSettings.copy(iqamaNotificationEnabled = enabled),
                                dhuhrSettings = settings.dhuhrSettings.copy(iqamaNotificationEnabled = enabled),
                                asrSettings = settings.asrSettings.copy(iqamaNotificationEnabled = enabled),
                                maghribSettings = settings.maghribSettings.copy(iqamaNotificationEnabled = enabled),
                                ishaSettings = settings.ishaSettings.copy(iqamaNotificationEnabled = enabled)
                            )
                        )
                    }
                )

                // Toggle 1: Keep Screen On During Alert
                SettingToggleRowItem(
                    title = if (isArabic) "منع إطفاء أو انقطاع الشاشة أثناء الأذان والإقامة ☀️" else "Keep Screen Awake During Adhan & Alerts ☀️",
                    subtitle = if (isArabic) "إبقاء الشاشة مضاءة بالكامل طوال فترة الأذان والإقامة دون انقطاع" else "Prevent screen timeout or dimming while Adhan/Iqama screen is active",
                    checked = settings.isKeepScreenOnDuringAlert,
                    accentColor = accentColor,
                    isDark = isDark,
                    onCheckedChange = { onUpdateSettings(settings.copy(isKeepScreenOnDuringAlert = it)) }
                )

                // Toggle 2: Synchronized Live Adhan Lyrics
                SettingToggleRowItem(
                    title = if (isArabic) "كتابة كلمات الأذان متزامنة مع المؤذن لحظة بلحظة 🎙️" else "Live Synchronized Adhan & Iqama Lyrics 🎙️",
                    subtitle = if (isArabic) "عرض عبارات الأذان والإقامة بالتشكيل متزامنة مع صوت المؤذن مع شريط التقدم" else "Highlight each Adhan phrase in real-time harmony with the Muezzin",
                    checked = settings.isLiveAthanLyricsEnabled,
                    accentColor = accentColor,
                    isDark = isDark,
                    onCheckedChange = { onUpdateSettings(settings.copy(isLiveAthanLyricsEnabled = it)) }
                )

                // Toggle 3: Prophetic Sunnah Response Underneath Lyrics
                SettingToggleRowItem(
                    title = if (isArabic) "إظهار الترديد المسنون خلف المؤذن تحت كل عبارة 🤲" else "Show Prophetic Sunnah Response Below Phrase 🤲",
                    subtitle = if (isArabic) "تذكيرك بما يُقال خلف المؤذن (مثل: لا حول ولا قوة إلا بالله عند الحيعلتين)" else "Display the authentic Sunnah response for each chanted phrase",
                    checked = settings.isSunnahResponseShown,
                    accentColor = accentColor,
                    isDark = isDark,
                    onCheckedChange = { onUpdateSettings(settings.copy(isSunnahResponseShown = it)) }
                )

                // Toggle 4: Auto-Play Post-Adhan Sound + Sound Picker
                SettingToggleRowItem(
                    title = if (isArabic) "تشغيل دعاء أو صوت ما بعد الأذان تلقائياً عقب انتهاء المؤذن 🕌" else "Auto-Play Post-Adhan Sound After Adhan Completes 🕌",
                    subtitle = if (isArabic) "تشغيل دعاء الوسيلة أو الصلاة على النبي ﷺ أو الأذكار تلقائياً فور فراغ المؤذن" else "Automatically play selected supplication or dhikr after Adhan",
                    checked = settings.playDuaAfterAthanAutomatically,
                    accentColor = accentColor,
                    isDark = isDark,
                    onCheckedChange = { onUpdateSettings(settings.copy(playDuaAfterAthanAutomatically = it)) }
                )

                AnimatedVisibility(visible = settings.playDuaAfterAthanAutomatically) {
                    val postAthanOptions = remember {
                        (listOf(
                            SoundType.DUA_AFTER_ATHAN,
                            SoundType.DHIKR_HOURLY,
                            SoundType.AZKAR_AFTER_PRAYER,
                            SoundType.ALERT_ISTIGHFAR_TASBIH,
                            SoundType.ALERT_VOICE_ALA_BIDHIKRILLAH,
                            SoundType.ALERT_VOICE_UDHKURUNI,
                            SoundType.ALERT_VOICE_RABBANA_AQIM
                        ) + SoundType.getByCategory(SoundCategory.TAWASHIH) +
                            SoundType.getByCategory(SoundCategory.PRE_REMINDER) +
                            listOf(SoundType.MUTE)).distinct()
                    }
                    SoundPickerStripBlock(
                        title = if (isArabic) "🤲 اختر الصوت الذي يعمل تلقائياً بعد انتهاء الأذان:" else "🤲 Select Sound Played After Adhan:",
                        selectedSound = settings.postAthanSound,
                        currentlyPlayingSound = currentlyPlayingSound,
                        options = postAthanOptions,
                        isArabic = isArabic,
                        accentColor = accentColor,
                        innerBoxBg = innerBoxBg,
                        onSelect = { chosen ->
                            onUpdateSettings(settings.copy(postAthanSound = chosen))
                            if (chosen != SoundType.MUTE) onPlaySoundPreview(chosen)
                        },
                        onTogglePreview = { sound ->
                            if (currentlyPlayingSound == sound) onStopSoundPreview() else onPlaySoundPreview(sound)
                        }
                    )
                }

                // Toggle 5: Auto-Dismiss Adhan & Iqama Alert Screens
                SettingToggleRowItem(
                    title = if (isArabic) "الإغلاق التلقائي لشاشة الأذان والإقامة بعد الانتهاء ⏱️" else "Auto-Close Adhan & Iqama Screens When Finished ⏱️",
                    subtitle = if (isArabic) "إغلاق شاشتي الأذان والإقامة تلقائياً فور فراغ المؤذن (مع بقاء شاشة اقتراب الصلاة)" else "Automatically close Adhan & Iqama screens when completed (keeps approaching prayer screen active)",
                    checked = settings.isAutoDismissAthanScreenEnabled,
                    accentColor = accentColor,
                    isDark = isDark,
                    onCheckedChange = { onUpdateSettings(settings.copy(isAutoDismissAthanScreenEnabled = it)) }
                )

                // Live Preview Buttons for All 4 Upgraded Alert Screens
                Text(
                    text = if (isArabic) "👁️ معاينة حية لشاشات التنبيه المطورة الآن:" else "👁️ Live Preview of Upgraded Alert Screens:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = accentColor
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isFridayToday = remember { LocalDate.now().dayOfWeek == java.time.DayOfWeek.FRIDAY }
                    Button(
                        onClick = {
                            val dhuhrSound = settings.resolveAthanSoundForPrayer(PrayerType.DHUHR)
                            onTestAlertScreen(PrayerType.DHUHR, AlertScreenType.ATHAN, dhuhrSound)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isArabic) {
                                if (isFridayToday) "🕌 شاشة أذان الجمعة" else "🕌 شاشة أذان الظهر المتنوع"
                            } else "🕌 Dhuhr/Jumu'ah Adhan",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Button(
                        onClick = {
                            onTestAlertScreen(PrayerType.FAJR, AlertScreenType.ATHAN, SoundType.ATHAN_FAJR)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0E2945)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isArabic) "🌅 شاشة أذان الفجر" else "🌅 Fajr Adhan",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onTestAlertScreen(PrayerType.ASR, AlertScreenType.IQAMA, settings.asrSettings.selectedIqamaSound)
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, accentColor),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isArabic) "📢 شاشة الإقامة" else "📢 Iqama Screen",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            onTestAlertScreen(PrayerType.FAJR, AlertScreenType.QIYAM_ALARM, settings.qiyamAlarmSound)
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GoldAccent),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isArabic) "🌙 شاشة قيام الليل" else "🌙 Qiyam Screen",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) GoldAccent else EmeraldPrimary
                        )
                    }
                }
            }
        }

        // =========================================================================
        // 3. CUSTOM NOTIFICATION, HOURLY DHIKR & QIYAM ALARM SOUNDS CONTROL
        // =========================================================================
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isArabic) "التحكم في أصوات الإشعارات والاقتراب وقيام الليل 🔔🔊" else "Notifications, Approaching Prayer & Qiyam Sounds 🔔🔊",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.5.sp
                            )
                        )
                        Text(
                            text = if (isArabic) "أصوات بشرية حقيقية (آيات قرآنية وتسابيح وتواشيح) للإشعارات والاقتراب وقيام الليل" else "Authentic human voices (Quranic verses, dhikr & Tawashih) for all alerts",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.5.sp
                            )
                        )
                    }
                }

                // Notification & Qiyam Volume Slider
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(innerBoxBg)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "مستوى صوت الإشعارات ومنبه القيام:" else "Notifications & Qiyam Volume:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${(settings.notificationVolume * 100).toInt()}%",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = accentColor
                        )
                    }
                    Slider(
                        value = settings.notificationVolume,
                        onValueChange = { onUpdateSettings(settings.copy(notificationVolume = it)) },
                        valueRange = 0.1f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = accentColor,
                            activeTrackColor = accentColor
                        )
                    )
                }

                val allQiyamOptions = remember {
                    (SoundType.getByCategory(SoundCategory.TAWASHIH) +
                        SoundType.getByCategory(SoundCategory.PRE_REMINDER) +
                        listOf(
                            SoundType.ATHAN_FAJR,
                            SoundType.ATHAN_BOKHARI,
                            SoundType.ATHAN_MAKKAH_FAJR,
                            SoundType.SYSTEM_DEFAULT,
                            SoundType.MUTE
                        )).distinct()
                }

                val allVoiceAndNotifOptions = remember {
                    (SoundType.getByCategory(SoundCategory.PRE_REMINDER) +
                        SoundType.getByCategory(SoundCategory.TAWASHIH) +
                        listOf(SoundType.SYSTEM_DEFAULT, SoundType.MUTE)).distinct()
                }

                // Sound Selector 1: Qiyam Al-Layl & Suhoor Alarm Sound
                SoundPickerStripBlock(
                    title = if (isArabic) "🌙 ١. صوت منبه قيام الليل والسحور (تواشيح وآيات وأذان):" else "🌙 1. Qiyam & Suhoor Wakeup Sound:",
                    selectedSound = settings.qiyamAlarmSound,
                    currentlyPlayingSound = currentlyPlayingSound,
                    options = allQiyamOptions,
                    isArabic = isArabic,
                    accentColor = accentColor,
                    innerBoxBg = innerBoxBg,
                    onSelect = { chosen ->
                        onUpdateSettings(settings.copy(qiyamAlarmSound = chosen))
                        if (chosen != SoundType.MUTE) onPlaySoundPreview(chosen)
                    },
                    onTogglePreview = { sound ->
                        if (currentlyPlayingSound == sound) onStopSoundPreview() else onPlaySoundPreview(sound)
                    }
                )

                // Sound Selector 2: General Notifications & Smart Athkar Sound
                SoundPickerStripBlock(
                    title = if (isArabic) "📿 ٢. صوت إشعارات الأذكار والورد اليومي والصيام (أصوات حقيقية):" else "📿 2. Athkar, Quran Wird & Fasting Notification Sound:",
                    selectedSound = settings.generalNotificationSound,
                    currentlyPlayingSound = currentlyPlayingSound,
                    options = allVoiceAndNotifOptions,
                    isArabic = isArabic,
                    accentColor = accentColor,
                    innerBoxBg = innerBoxBg,
                    onSelect = { chosen ->
                        val updatedSmart = settings.smartAthkarSettings.copy(
                            selectedSound = chosen,
                            isSoundEnabled = chosen != SoundType.MUTE
                        )
                        onUpdateSettings(
                            settings.copy(
                                generalNotificationSound = chosen,
                                smartAthkarSettings = updatedSmart
                            )
                        )
                        if (chosen != SoundType.MUTE) onPlaySoundPreview(chosen)
                    },
                    onTogglePreview = { sound ->
                        if (currentlyPlayingSound == sound) onStopSoundPreview() else onPlaySoundPreview(sound)
                    }
                )

                // Sound Selector 3: Hourly Dhikr Sound
                SoundPickerStripBlock(
                    title = if (isArabic) "🕰️ ٣. صوت التذكير الساعي بالأدعية والقرآن (أصوات حقيقية):" else "🕰️ 3. Hourly Dhikr & Reflection Sound:",
                    selectedSound = settings.hourlyDhikrSound,
                    currentlyPlayingSound = currentlyPlayingSound,
                    options = allVoiceAndNotifOptions,
                    isArabic = isArabic,
                    accentColor = accentColor,
                    innerBoxBg = innerBoxBg,
                    onSelect = { chosen ->
                        onUpdateSettings(
                            settings.copy(
                                hourlyDhikrSound = chosen,
                                isHourlyDhikrSoundEnabled = chosen != SoundType.MUTE
                            )
                        )
                        if (chosen != SoundType.MUTE) onPlaySoundPreview(chosen)
                    },
                    onTogglePreview = { sound ->
                        if (currentlyPlayingSound == sound) onStopSoundPreview() else onPlaySoundPreview(sound)
                    }
                )
            }
        }

        // =========================================================================
        // 4. BACKGROUND NOTIFICATIONS RELIABILITY & BATTERY EXEMPTION FIXER
        // =========================================================================
        val pm = remember { context.getSystemService(Context.POWER_SERVICE) as? PowerManager }
        val alarmManager = remember { context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager }
        var isIgnoringBatteryOptimizations by remember {
            mutableStateOf(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    pm?.isIgnoringBatteryOptimizations(context.packageName) == true
                } else true
            )
        }
        val canScheduleExactAlarms = remember {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager?.canScheduleExactAlarms() == true
            } else true
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981).copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isArabic) "مركز الدعم والاطمئنان لوصول الأذان والتنبيهات 🛡️💚" else "Smart Support & Alarm Reliability Shield 🛡️💚",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.sp
                            )
                        )
                        Text(
                            text = if (isArabic) "اطمئن تماماً! يعمل التطبيق بمحرك مزدوج يدعم كافة الأجهزة القوية والضعيفة لضمان انطلاق الأذان وتنبيه الاقتراب والتواشيح في موعدها" else "Dual-engine reliability supporting all weak & strong phones for on-time alerts",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.5.sp
                            )
                        )
                    }
                }

                // Supportive Reassurance Banner
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF10B981).copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isArabic) {
                            "✨ نصيحة داعمة: حتى لو كان هاتفك يفرض قيوداً على الخلفية أو لا يدعم الظهور فوق التطبيقات، فإن «خدمة مواقيت الصلاة الدائمة» بالأسفل تتكفل بتشغيل تنبيه الاقتراب والتواشيح والأذان في ثوانيه الدقيقة دون أي قلق!"
                        } else {
                            "✨ Supportive Tip: Even if your phone restricts overlays or background apps, our Always-On Prayer Service ensures every Pre-Prayer, Tawashih & Adhan alert fires accurately on time!"
                        },
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) Color(0xFFA7F3D0) else Color(0xFF065F46),
                        modifier = Modifier.padding(10.dp)
                    )
                }

                // Battery Optimization Status Row
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = innerBoxBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) "١. استثناء التطبيق من توفير البطارية (لدعم السكون الطويل)" else "1. Unrestricted Battery Usage",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isIgnoringBatteryOptimizations) {
                                    if (isArabic) "✅ مفعل • هاتفك مهيأ بأفضل أداء ولا يتأثر بوضع السكون" else "✅ Active • Background notifications protected"
                                } else {
                                    if (isArabic) "💡 يُستحسن تفعيله بضغطة واحدة لزيادة استقرار المنبهات في السكون العميق" else "💡 Recommended for deep sleep alarm stability"
                                },
                                fontSize = 11.sp,
                                color = if (isIgnoringBatteryOptimizations) Color(0xFF10B981) else Color(0xFFF59E0B)
                            )
                        }

                        if (!isIgnoringBatteryOptimizations && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            Button(
                                onClick = {
                                    com.example.util.OemDeepSleepHelper.requestUnrestrictedBattery(context)
                                    isIgnoringBatteryOptimizations = pm?.isIgnoringBatteryOptimizations(context.packageName) == true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "تفعيل الآن" else "Enable",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0A1914)
                                )
                            }
                        }
                    }
                }

                // Exact Alarms Status Row
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !canScheduleExactAlarms) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = innerBoxBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) "٢. إذن المنبهات الدقيقة في وضع السكون" else "2. Exact Alarms Permission",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isArabic) "يساعد على ضبط الأذان وتنبيه الاقتراب بالثانية" else "Helps trigger Adhan & pre-prayer alerts at the exact second",
                                    fontSize = 11.sp,
                                    color = Color(0xFFF59E0B)
                                )
                            }
                            Button(
                                onClick = {
                                    try {
                                        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                        }
                                        context.startActivity(intent)
                                    } catch (_: Throwable) {}
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(if (isArabic) "تفعيل" else "Grant", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Android 14+ Full-Screen Lockscreen Alert Permission Row
                val nmForFullScreen = remember {
                    context.getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager
                }
                val canUseFullScreen = remember {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        nmForFullScreen?.canUseFullScreenIntent() == true
                    } else true
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && !canUseFullScreen) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = innerBoxBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) "٣. إظهار شاشة الأذان والاقتراب على شاشة القفل (أندرويد 14+)" else "3. Full-Screen Lockscreen Alerts (Android 14+)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isArabic) "يسمح بفتح شاشة الصلاة تلقائياً عندما تكون شاشة الهاتف مغلقة" else "Allows opening the full prayer screen when the phone is locked",
                                    fontSize = 11.sp,
                                    color = Color(0xFFF59E0B)
                                )
                            }
                            Button(
                                onClick = {
                                    try {
                                        val intent = Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                        }
                                        context.startActivity(intent)
                                    } catch (_: Throwable) {}
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(if (isArabic) "تفعيل" else "Allow", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // One-Tap Re-schedule & Repair All Background Alarms Button
                Button(
                    onClick = {
                        try {
                            onUpdateSettings(settings.copy(isAlwaysOnServiceEnabled = true))
                            PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                            SmartAthkarScheduler.scheduleAll(context)
                            AthkarAlarmScheduler.scheduleAthkarAlarms(context)
                            HourlyDhikrScheduler.scheduleNextHourlyDhikr(context)
                            QuranReminderScheduler.scheduleQuranReminder(context)
                            PrayerTimesWorker.schedulePrayerWork(context)
                            PrayerForegroundService.startService(context)
                            Toast.makeText(
                                context,
                                if (isArabic) "💚 اطمئن! تم فحص وتنشيط جميع منبهات الأذان وتنبيهات الاقتراب والتواشيح والأذكار بنجاح تام!"
                                else "💚 Rest assured! All Adhan, Pre-Prayer, Tawashih & Athkar alarms have been verified & activated!",
                                Toast.LENGTH_LONG
                            ).show()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "⚡ فحص وتنشيط شامل لجميع التنبيهات بضغطة واحدة" else "⚡ One-Tap Verify & Activate All Alerts",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = Color.White
                    )
                }
            }
        }

        // =========================================================================
        // 5. AUTO-SILENT / DND MODE DURING PRAYER IN MOSQUE
        // =========================================================================
        val notificationManager = remember {
            context.getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager
        }
        var hasDndAccess by remember {
            mutableStateOf(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    notificationManager?.isNotificationPolicyAccessGranted == true
                } else true
            )
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "🔇 الوضع الصامت التلقائي وقت الصلاة" else "🔇 Auto-Silent Mode During Prayer",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isArabic) "تحويل الهاتف للهزاز تلقائياً عند الإقامة وإعادة الصوت بعد انتهاء الصلاة" else "Automatically switch phone to vibrate at Iqama and restore sound after prayer",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.isAutoPrayerSilentModeEnabled,
                        onCheckedChange = { enabled ->
                            onUpdateSettings(settings.copy(isAutoPrayerSilentModeEnabled = enabled))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = if (isDark) Color(0xFF0A1914) else Color.White,
                            checkedTrackColor = accentColor
                        )
                    )
                }

                // 1-Minute Precision Duration Control
                MinuteDurationControl(
                    title = if (isArabic) "مدة الصامت وقت الصلاة:" else "Silent Duration:",
                    minutes = settings.prayerSilentDurationMinutes,
                    minMinutes = 1,
                    maxMinutes = 60,
                    isArabic = isArabic,
                    accentColor = accentColor,
                    textColor = MaterialTheme.colorScheme.onSurface,
                    containerColor = innerBoxBg,
                    quickPresets = listOf(10, 15, 20, 25, 30, 45),
                    onMinutesChange = { mins ->
                        onUpdateSettings(settings.copy(prayerSilentDurationMinutes = mins))
                    }
                )

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && !hasDndAccess) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = innerBoxBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) "⚠️ يرجى منح إذن (عدم الإزعاج) ليتمكن التطبيق من كتم الرنين تلقائياً" else "⚠️ Grant Do Not Disturb permission for automatic silent mode",
                                fontSize = 11.sp,
                                color = Color(0xFFF59E0B),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    try {
                                        val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
                                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                        }
                                        context.startActivity(intent)
                                    } catch (_: Throwable) {}
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "منح الإذن" else "Grant",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0A1914)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            hasDndAccess = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                notificationManager?.isNotificationPolicyAccessGranted == true
                            } else true
                            val ok = PrayerAlarmReceiver.activateAutoSilentForPrayer(
                                context = context,
                                durationMinutes = settings.prayerSilentDurationMinutes,
                                isArabic = isArabic
                            )
                            if (ok) {
                                Toast.makeText(
                                    context,
                                    if (isArabic) "تم تفعيل الوضع الصامت التلقائي بنجاح 🔇" else "Auto-Silent activated 🔇",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                Toast.makeText(
                                    context,
                                    if (isArabic) "يرجى منح إذن عدم الإزعاج أولاً" else "Please grant DND permission first",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        border = BorderStroke(1.dp, accentColor),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isArabic) "تجربة الصامت الآن 🔇" else "Test Silent Now 🔇",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val restoreIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                                action = PrayerAlarmReceiver.ACTION_RESTORE_RINGER
                            }
                            context.sendBroadcast(restoreIntent)
                            Toast.makeText(
                                context,
                                if (isArabic) "تمت إعادة صوت الهاتف للوضع الطبيعي 🔊" else "Normal ringer restored 🔊",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        border = BorderStroke(1.dp, Color(0xFF10B981)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isArabic) "إعادة الصوت فوراً 🔊" else "Restore Sound 🔊",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRowItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    accentColor: Color,
    isDark: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isDark) Color(0xFF152921) else Color(0xFFF1F7F4))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = if (isDark) Color(0xFF0A1914) else Color.White,
                checkedTrackColor = accentColor
            )
        )
    }
}

@Composable
private fun SoundPickerStripBlock(
    title: String,
    selectedSound: SoundType,
    currentlyPlayingSound: SoundType?,
    options: List<SoundType>,
    isArabic: Boolean,
    accentColor: Color,
    innerBoxBg: Color,
    onSelect: (SoundType) -> Unit,
    onTogglePreview: (SoundType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (selectedSound != SoundType.MUTE) {
                val isPlayingSelected = currentlyPlayingSound == selectedSound
                Surface(
                    onClick = { onTogglePreview(selectedSound) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isPlayingSelected) Color(0xFFEF4444) else accentColor.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = if (isPlayingSelected) (if (isArabic) "إيقاف ⏹️" else "Stop ⏹️") else (if (isArabic) "معاينة 🔊" else "Preview 🔊"),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPlayingSelected) Color.White else accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEach { option ->
                val isSelected = selectedSound == option
                Surface(
                    onClick = { onSelect(option) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) accentColor else innerBoxBg,
                    border = BorderStroke(1.dp, if (isSelected) accentColor else accentColor.copy(alpha = 0.25f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color(0xFF0A1914),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = if (isArabic) option.titleAr else option.titleEn,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color(0xFF0A1914) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
