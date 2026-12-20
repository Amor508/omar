package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioSynthService
import com.example.model.AlertScreenType
import com.example.model.AppSettings
import com.example.model.PrayerType
import com.example.model.SoundType
import com.example.service.PrayerAlarmScheduler
import com.example.ui.screens.SettingsSectionCard
import com.example.ui.screens.SettingsToggleRow
import com.example.ui.theme.GoldAccent
import kotlin.math.roundToInt

/**
 * Dedicated, comprehensive settings card for the Immediate Pre-Adhan Direct Human Voice Alert
 * (إعدادات الصوت الذي قبل الأذان مباشرة — أصوات بشرية حقيقية ١٠٠٪ بدون موسيقى).
 */
@Composable
fun ImmediatePreAdhanSettingsCard(
    settings: AppSettings,
    isArabic: Boolean,
    isDark: Boolean,
    accentColor: Color,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    forceExpand: Boolean = false,
    onUpdateSettings: (AppSettings) -> Unit
) {
    val context = LocalContext.current
    val immediatePool = settings.getImmediatePreAdhanPool()
    val enabledPrayers = settings.getImmediatePreAdhanEnabledPrayers()
    val volumePercent = (settings.immediatePreAdhanVolume.coerceIn(0.10f, 1.0f) * 100f).roundToInt()

    val leadTimingLabel = settings.formatImmediatePreAdhanTimingSummary(isArabic = isArabic)
    val shortLeadBadge = settings.formatImmediatePreAdhanShortBadge(isArabic = isArabic)

    val cardSubtitle = if (settings.isImmediatePreAdhanEnabled) {
        if (isArabic) {
            "$leadTimingLabel • ${enabledPrayers.size}/5 صلوات • صوت $volumePercent%"
        } else {
            "$leadTimingLabel • ${enabledPrayers.size}/5 prayers • Vol $volumePercent%"
        }
    } else {
        if (isArabic) {
            "نداء وتلاوة حقيقية قبيل الأذان مباشرة (الصلاة يا مسلمين / إلا صلاتي) بدون موسيقى"
        } else {
            "Authentic human vocal call right before Adhan — zero music or chimes"
        }
    }

    SettingsSectionCard(
        badgeIcon = Icons.Default.Campaign,
        initiallyExpanded = false,
        forceExpand = forceExpand,
        title = if (isArabic) "إعدادات الصوت الذي قبل الأذان مباشرة" else "Immediate Pre-Adhan Sound Settings",
        subtitle = cardSubtitle,
        statusBadge = if (settings.isImmediatePreAdhanEnabled) {
            "$shortLeadBadge • ${enabledPrayers.size}/5"
        } else {
            if (isArabic) "متوقف" else "Off"
        },
        statusBadgeActive = settings.isImmediatePreAdhanEnabled
    ) {
        // Authentic 100% Human Voices Guarantee Pill
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = accentColor.copy(alpha = if (isDark) 0.16f else 0.10f),
            border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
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
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isArabic) {
                        "أصوات بشرية حقيقية ١٠٠٪ لمشايخ وقراء • خالٍ تماماً من أي موسيقى أو رنين"
                    } else {
                        "100% Authentic Human Sheikh Voices • Completely Free of Music or Chimes"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        lineHeight = 16.sp
                    )
                )
            }
        }

        // 1. Master Enable Toggle
        SettingsToggleRow(
            icon = Icons.Default.Campaign,
            title = if (isArabic) "تفعيل التنبيه الصوتي المباشر قبل الأذان" else "Enable Immediate Pre-Adhan Vocal Call",
            subtitle = if (settings.isImmediatePreAdhanEnabled) {
                if (immediatePool.size > 1) {
                    if (isArabic) "مفعّل • يتنوع بين ${immediatePool.size} أصوات حقيقية"
                    else "Enabled • Rotates across ${immediatePool.size} real voices"
                } else {
                    if (isArabic) "مفعّل • ${settings.immediatePreAdhanSound.titleAr}"
                    else "Enabled • ${settings.immediatePreAdhanSound.titleEn}"
                }
            } else {
                if (isArabic) "متوقف حالياً — فعّله لنداء حقيقي قبيل رفع الأذان مباشرةً"
                else "Currently off — enable for a direct vocal call right before Adhan"
            },
            checked = settings.isImmediatePreAdhanEnabled,
            onCheckedChange = { enabled ->
                onUpdateSettings(settings.copy(isImmediatePreAdhanEnabled = enabled))
                PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
            }
        )

        AnimatedVisibility(visible = settings.isImmediatePreAdhanEnabled) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isDark) Color(0xFF14271E) else Color(0xFFF3F6F9))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 2. Exact Timing Before Adhan (0s Direct Chained OR 10–45 seconds — never 1–2m delay)
                ImmediateLeadSecondsControl(
                    leadSeconds = settings.immediatePreAdhanLeadSeconds.coerceIn(0, 45),
                    isArabic = isArabic,
                    isDark = isDark,
                    accentColor = accentColor,
                    onSelectLeadSeconds = { secs ->
                        onUpdateSettings(settings.copy(immediatePreAdhanLeadSeconds = secs.coerceIn(0, 45)))
                        PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                    }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                // 3. Per-Prayer Activation Chips
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isArabic) "الصلوات التي يعمل قبلها هذا التنبيه:" else "Active for prayers:",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor
                        )
                    )
                    val fivePrayers = remember {
                        listOf(
                            PrayerType.FAJR,
                            PrayerType.DHUHR,
                            PrayerType.ASR,
                            PrayerType.MAGHRIB,
                            PrayerType.ISHA
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        fivePrayers.forEach { prayer ->
                            val isActive = enabledPrayers.contains(prayer)
                            Surface(
                                onClick = {
                                    val updated = settings.withToggledImmediatePreAdhanPrayer(prayer)
                                    onUpdateSettings(updated)
                                    PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isActive) accentColor else Color.Transparent,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isActive) accentColor else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("immediate_prayer_chip_${prayer.name.lowercase()}")
                            ) {
                                Text(
                                    text = if (isArabic) prayer.nameAr else prayer.nameEn,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) {
                                        if (isDark) Color(0xFF061529) else Color.White
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                // 4. Independent Volume Slider
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                                text = if (isArabic) "مستوى صوت التنبيه قبل الأذان" else "Pre-Adhan Alert Volume",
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
                        value = settings.immediatePreAdhanVolume.coerceIn(0.10f, 1.0f),
                        onValueChange = { vol ->
                            onUpdateSettings(settings.copy(immediatePreAdhanVolume = vol.coerceIn(0.10f, 1.0f)))
                        },
                        valueRange = 0.10f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = accentColor,
                            activeTrackColor = accentColor
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("immediate_pre_adhan_volume_slider")
                    )
                }

                // 5. Vibration Toggle
                SettingsToggleRow(
                    icon = Icons.Default.Vibration,
                    title = if (isArabic) "الاهتزاز مع الصوت قبل الأذان" else "Vibrate with Pre-Adhan Call",
                    subtitle = if (isArabic) "تفعيل اهتزاز تنبيهي خفيف مع الصوت الحقيقي" else "Gentle vibration alongside the vocal call",
                    checked = settings.immediatePreAdhanVibrate,
                    onCheckedChange = { vib ->
                        onUpdateSettings(settings.copy(immediatePreAdhanVibrate = vib))
                    }
                )

                // 6. Optional Spoken Arabic Call Phrase Toggle
                SettingsToggleRow(
                    icon = Icons.Default.RecordVoiceOver,
                    title = if (isArabic) "نطق عبارة النداء بعد التلاوة الحقيقية" else "Speak Vocal Call Phrase After Recitation",
                    subtitle = if (isArabic) {
                        "إضافة نداء «الصلاة يا مسلمين» أو «إلا صلاتي» مباشرة بعد الآية القرآنية بصوت الشيخ"
                    } else {
                        "Announce the Arabic reminder phrase right after the real Sheikh recitation"
                    },
                    checked = settings.immediatePreAdhanSpeakCall,
                    onCheckedChange = { speak ->
                        onUpdateSettings(settings.copy(immediatePreAdhanSpeakCall = speak))
                    }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                // 7. Authentic Human Voice Multi-Select List
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) {
                            "اختر الصوت الحقيقي (يدعم التحديد المتعدد للتنويع):"
                        } else {
                            "Choose Authentic Human Voice(s) (Multi-select):"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    if (immediatePool.size > 1) {
                        TextButton(
                            onClick = {
                                val primary = immediatePool.first()
                                onUpdateSettings(
                                    settings.copy(
                                        immediatePreAdhanSound = primary,
                                        immediatePreAdhanPoolIds = ""
                                    )
                                )
                                PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                            },
                            modifier = Modifier.testTag("immediate_fix_single_sound_button")
                        ) {
                            Text(
                                text = if (isArabic) "تثبيت صوت واحد" else "Single Voice",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent
                            )
                        }
                    }
                }

                val immediateOptions = remember { SoundType.getImmediatePreAdhanSounds() }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    immediateOptions.forEach { sound ->
                        val isChecked = immediatePool.contains(sound)
                        val isPlayingThis = isAudioPlaying && currentlyPlayingSound == sound
                        Surface(
                            onClick = {
                                val mutable = immediatePool.toMutableList()
                                if (mutable.contains(sound)) {
                                    if (mutable.size > 1) mutable.remove(sound)
                                } else {
                                    mutable.add(sound)
                                }
                                val finalPool = mutable.ifEmpty { listOf(sound) }
                                onUpdateSettings(
                                    settings.copy(
                                        immediatePreAdhanSound = finalPool.first(),
                                        immediatePreAdhanPoolIds = if (finalPool.size > 1) {
                                            finalPool.joinToString(",") { it.id }
                                        } else {
                                            ""
                                        }
                                    )
                                )
                                PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                            },
                            shape = RoundedCornerShape(11.dp),
                            color = if (isChecked) {
                                accentColor.copy(alpha = if (isDark) 0.18f else 0.11f)
                            } else {
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                            },
                            border = BorderStroke(
                                width = if (isChecked) 1.3.dp else 0.8.dp,
                                color = if (isChecked) accentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("immediate_sound_${sound.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isChecked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                    contentDescription = if (isArabic) "تحديد الصوت" else "Select voice",
                                    tint = if (isChecked) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isArabic) sound.titleAr else sound.titleEn,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = if (isChecked) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                    Text(
                                        text = if (isArabic) sound.descriptionAr else sound.descriptionEn,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 10.5.sp
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        if (isPlayingThis) {
                                            AudioSynthService.stopSound()
                                        } else {
                                            AudioSynthService.playSoundWithContext(
                                                context = context,
                                                soundType = sound,
                                                volume = settings.immediatePreAdhanVolume.coerceIn(0.10f, 1.0f)
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("immediate_preview_${sound.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingThis) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = if (isArabic) "معاينة الصوت الحقيقي" else "Preview real voice",
                                        tint = if (isPlayingThis) Color(0xFFDC2626) else GoldAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 8. Live Test Button (Sound + Approaching Alert Overlay)
                Button(
                    onClick = {
                        val previewSound = immediatePool.firstOrNull() ?: SoundType.IMMEDIATE_SALAH_YA_MUSLIMEEN
                        val vol = settings.immediatePreAdhanVolume.coerceIn(0.10f, 1.0f)
                        AudioSynthService.playSoundWithContext(
                            context = context,
                            soundType = previewSound,
                            volume = vol
                        )
                        AudioSynthService.emitPrayerAlertEvent(
                            prayerType = enabledPrayers.firstOrNull() ?: PrayerType.FAJR,
                            alertScreenType = AlertScreenType.APPROACHING_PRAYER,
                            timestamp = System.currentTimeMillis(),
                            resolvedSound = previewSound
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = if (isDark) Color(0xFF061529) else Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("immediate_pre_adhan_test_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "تجربة الصوت والشاشة قبل الأذان الآن" else "Test Pre-Adhan Voice & Screen Now",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImmediateLeadSecondsControl(
    leadSeconds: Int,
    isArabic: Boolean,
    isDark: Boolean,
    accentColor: Color,
    title: String = if (isArabic) "توقيت النداء قبل الأذان مباشرة:" else "Direct Pre-Adhan Trigger Timing:",
    onSelectLeadSeconds: (Int) -> Unit
) {
    val options = remember { listOf(0, 10, 15, 20, 30, 45) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                color = accentColor
            )
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { secs ->
                val isSelected = leadSeconds == secs
                val label = if (secs == 0) {
                    if (isArabic) "متصل بالأذان مباشرة (بدون فاصل)" else "Direct into Adhan (0s gap)"
                } else {
                    if (isArabic) "قبل الأذان بـ $secs ث" else "${secs}s before"
                }
                Surface(
                    onClick = { onSelectLeadSeconds(secs) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) accentColor else MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                    border = BorderStroke(
                        width = if (isSelected) 1.3.dp else 0.8.dp,
                        color = if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("immediate_lead_secs_$secs")
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = if (isSelected) {
                                if (isDark) Color(0xFF061529) else Color.White
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        ),
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)
                    )
                }
            }
        }
        Text(
            text = if (leadSeconds == 0) {
                if (isArabic) {
                    "✓ يبدأ النداء مباشرةً قبيل رفع الأذان ويتبعه الأذان فوراً دون فاصل زمني"
                } else {
                    "✓ Vocal call plays immediately before Adhan starts, then Adhan follows seamlessly"
                }
            } else {
                if (isArabic) {
                    "✓ يبدأ النداء قبل الأذان بـ $leadSeconds ثانية ويكمل تلقائياً حتى رفع الأذان بدون تداخل"
                } else {
                    "✓ Plays $leadSeconds seconds before Adhan and transitions smoothly into Adhan"
                }
            },
            style = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        )
    }
}

