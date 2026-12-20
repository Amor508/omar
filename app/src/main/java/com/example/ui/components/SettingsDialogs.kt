package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.AudioSynthService
import com.example.model.AppSettings
import com.example.model.CalculationMethod
import com.example.model.SoundCategory
import com.example.model.SoundType
import com.example.ui.screens.OffsetSliderRow
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight

@Composable
fun ConfirmResetSettingsDialog(
    isArabic: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    tint = Color(0xFFDC2626),
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (isArabic) "استعادة الإعدادات الافتراضية؟" else "Reset to Default Settings?",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isArabic) "سيتم إرجاع جميع الإعدادات الصوتية والحسابية إلى الوضع الافتراضي الأصلي."
                    else "Restore all audio and calculation settings to factory defaults.",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = if (isArabic) "إلغاء" else "Cancel", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC2626),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = if (isArabic) "نعم، استعادة" else "Reset", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun MuezzinMultiSelectDialog(
    settings: AppSettings,
    isArabic: Boolean,
    isDark: Boolean,
    accentColor: Color,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    onPlaySoundPreview: (SoundType) -> Unit,
    onApply: (AppSettings, Boolean, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val muezzins = remember {
        SoundType.entries.filter { it.category == SoundCategory.ATHAN && !it.isFajrOnlyAthan }
    }
    var tempSelectedPool by remember {
        val initial = if (settings.isVariedAthanEnabled && settings.getVariedAthanPool().size > 1) {
            settings.getVariedAthanPool()
        } else {
            listOf(if (settings.selectedAthanSound.isFajrOnlyAthan) SoundType.ATHAN_MAKKAH else settings.selectedAthanSound)
        }
        mutableStateOf(initial)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, if (isDark) GoldAccent.copy(alpha = 0.4f) else EmeraldPrimary.copy(alpha = 0.3f)),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(GoldAccent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Mosque, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isArabic) "اختيار المؤذن (فردي أو متعدد)" else "Select Muezzin (Single / Multi)",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 16.sp
                                )
                            )
                            Text(
                                text = if (tempSelectedPool.size > 1) {
                                    if (isArabic) "محدد ${tempSelectedPool.size} مؤذنين • سيتنوع الأذان بينهم تلقائياً"
                                    else "${tempSelectedPool.size} selected • rotates automatically"
                                } else {
                                    if (isArabic) "اختر مؤذناً واحداً أو حدد عدة مؤذنين للتنويع التلقائي"
                                    else "Pick 1 or multiple Muezzins for rotation"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(muezzins) { sound ->
                        val isSelected = tempSelectedPool.contains(sound)
                        val isPlayingThis = isAudioPlaying && currentlyPlayingSound == sound

                        val toggleSelection: () -> Unit = {
                            val next = tempSelectedPool.toMutableList()
                            if (next.contains(sound)) {
                                if (next.size > 1) next.remove(sound)
                            } else {
                                next.add(sound)
                            }
                            tempSelectedPool = next.ifEmpty { listOf(sound) }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) accentColor.copy(alpha = if (isDark) 0.16f else 0.10f)
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 0.8.dp,
                                color = if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { toggleSelection() }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { toggleSelection() },
                                    colors = CheckboxDefaults.colors(checkedColor = accentColor)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isArabic) sound.titleAr else sound.titleEn,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface,
                                            fontSize = 13.5.sp
                                        )
                                    )
                                    Text(
                                        text = if (isArabic) sound.descriptionAr else sound.descriptionEn,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = { onPlaySoundPreview(sound) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isPlayingThis) Color(0xFFEF4444) else GoldAccent,
                                        contentColor = if (isPlayingThis) Color.White else Color(0xFF0C1410)
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingThis) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = "Preview",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isPlayingThis) (if (isArabic) "إيقاف" else "Stop") else (if (isArabic) "معاينة" else "Preview"),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        val primaryMuezzin = tempSelectedPool.firstOrNull() ?: SoundType.ATHAN_MAKKAH
                        val isMulti = tempSelectedPool.size > 1
                        val poolCsv = if (isMulti) tempSelectedPool.joinToString(",") { it.name } else ""
                        val updatedFajrSound = if (settings.fajrSettings.selectedAthanSound.isFajrOnlyAthan) {
                            settings.fajrSettings.selectedAthanSound
                        } else {
                            SoundType.ATHAN_FAJR
                        }
                        val updated = settings.copy(
                            isVariedAthanEnabled = isMulti,
                            variedAthanPoolIds = if (isMulti) poolCsv else settings.variedAthanPoolIds,
                            selectedAthanSound = primaryMuezzin,
                            fajrSettings = settings.fajrSettings.copy(selectedAthanSound = updatedFajrSound),
                            dhuhrSettings = settings.dhuhrSettings.copy(selectedAthanSound = primaryMuezzin, athanPoolCsv = poolCsv),
                            asrSettings = settings.asrSettings.copy(selectedAthanSound = primaryMuezzin, athanPoolCsv = poolCsv),
                            maghribSettings = settings.maghribSettings.copy(selectedAthanSound = primaryMuezzin, athanPoolCsv = poolCsv),
                            ishaSettings = settings.ishaSettings.copy(selectedAthanSound = primaryMuezzin, athanPoolCsv = poolCsv)
                        )
                        onApply(updated, isMulti, tempSelectedPool.size)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = if (isDark) Color(0xFF0C1410) else Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirm_muezzin_selection_button")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (tempSelectedPool.size > 1) {
                            if (isArabic) "اعتماد التنويع (${tempSelectedPool.size} مؤذنين)" else "Apply Rotation (${tempSelectedPool.size})"
                        } else {
                            if (isArabic) "اعتماد وتطبيق المؤذن المفضّل" else "Confirm & Apply Muezzin"
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
fun CalculationMethodPickerDialog(
    selectedMethod: CalculationMethod,
    isArabic: Boolean,
    isDark: Boolean,
    onSelect: (CalculationMethod) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = if (isArabic) "اختر طريقة حساب مواقيت الصلاة" else "Select Calculation Method",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(12.dp))
                CalculationMethod.entries.forEach { method ->
                    val isSelected = selectedMethod == method
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) (if (isDark) Color(0xFF1B3D2F) else Color(0xFFF0F7F4)) else Color.Transparent)
                            .clickable { onSelect(method) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) method.titleAr else method.titleEn,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) (if (isDark) GoldAccentLight else EmeraldPrimary) else MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ManualOffsetsDialog(
    settings: AppSettings,
    isArabic: Boolean,
    onSave: (Int, Int, Int, Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var fajrOff by remember { mutableFloatStateOf(settings.fajrOffset.toFloat()) }
    var dhuhrOff by remember { mutableFloatStateOf(settings.dhuhrOffset.toFloat()) }
    var asrOff by remember { mutableFloatStateOf(settings.asrOffset.toFloat()) }
    var maghribOff by remember { mutableFloatStateOf(settings.maghribOffset.toFloat()) }
    var ishaOff by remember { mutableFloatStateOf(settings.ishaOffset.toFloat()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = if (isArabic) "التعديل اليدوي لدقائق الصلوات" else "Manual Minute Adjustments",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(12.dp))

                OffsetSliderRow(label = if (isArabic) "الفجر" else "Fajr", value = fajrOff, onValueChange = { fajrOff = it })
                OffsetSliderRow(label = if (isArabic) "الظهر / الجمعة" else "Dhuhr / Jumu'ah", value = dhuhrOff, onValueChange = { dhuhrOff = it })
                OffsetSliderRow(label = if (isArabic) "العصر" else "Asr", value = asrOff, onValueChange = { asrOff = it })
                OffsetSliderRow(label = if (isArabic) "المغرب" else "Maghrib", value = maghribOff, onValueChange = { maghribOff = it })
                OffsetSliderRow(label = if (isArabic) "العشاء" else "Isha", value = ishaOff, onValueChange = { ishaOff = it })

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        onSave(fajrOff.toInt(), dhuhrOff.toInt(), asrOff.toInt(), maghribOff.toInt(), ishaOff.toInt())
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color(0xFF0F2634)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = if (isArabic) "حفظ التعديلات" else "Save Offsets", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun TawashihPoolDialog(
    settings: AppSettings,
    isArabic: Boolean,
    isDark: Boolean,
    accentColor: Color,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    onPlaySoundPreview: (SoundType) -> Unit,
    onSave: (SoundType, Boolean, String) -> Unit,
    onDismiss: () -> Unit
) {
    val tawashihList = remember { SoundType.getByCategory(SoundCategory.TAWASHIH) }
    var selectedTawashihPool by remember { mutableStateOf(settings.getTawashihPool()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = if (isArabic) "اختر التواشيح والابتهالات (تحديد متعدد)" else "Select Tawashih & Chants (Multi-Select)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (selectedTawashihPool.size > 1) {
                        if (isArabic) "محدد ${selectedTawashihPool.size} ابتهالات • سيتنوع تلقائياً بينها"
                        else "${selectedTawashihPool.size} selected • auto-rotating"
                    } else {
                        if (isArabic) "اضغط على أكثر من ابتهال للتنويع التلقائي كل يوم"
                        else "Select multiple chants for automatic daily rotation"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(color = accentColor, fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 390.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(tawashihList) { sound ->
                        val isSelected = selectedTawashihPool.contains(sound)
                        val toggleTawashih: () -> Unit = {
                            val next = selectedTawashihPool.toMutableList()
                            if (next.contains(sound)) {
                                if (next.size > 1) next.remove(sound)
                            } else {
                                next.add(sound)
                            }
                            selectedTawashihPool = next.ifEmpty { listOf(sound) }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) (if (isDark) Color(0xFF1B3D2F) else Color(0xFFF0F7F4)) else Color.Transparent)
                                .clickable { toggleTawashih() }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                contentDescription = null,
                                tint = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) sound.titleAr else sound.titleEn,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) (if (isDark) GoldAccentLight else EmeraldPrimary) else MaterialTheme.colorScheme.onSurface
                                    )
                                )
                                Text(
                                    text = if (isArabic) sound.descriptionAr else sound.descriptionEn,
                                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                                )
                            }
                            IconButton(onClick = { onPlaySoundPreview(sound) }, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    imageVector = if (isAudioPlaying && currentlyPlayingSound == sound) Icons.Default.Stop else Icons.Default.PlayArrow,
                                    contentDescription = "Play",
                                    tint = GoldAccent
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        val primary = selectedTawashihPool.firstOrNull() ?: SoundType.TAWASHIH_NAQSHBANDI
                        val isMulti = selectedTawashihPool.size > 1
                        val csv = if (isMulti) selectedTawashihPool.joinToString(",") { it.name } else ""
                        onSave(primary, isMulti, csv)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = if (isDark) Color(0xFF061529) else Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_tawashih_pool_button")
                ) {
                    Text(
                        text = if (selectedTawashihPool.size > 1) {
                            if (isArabic) "حفظ التنويع (${selectedTawashihPool.size} ابتهالات)" else "Save Rotation (${selectedTawashihPool.size})"
                        } else {
                            if (isArabic) "حفظ التواشيح المختارة" else "Save Selected Tawashih"
                        },
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

/**
 * Compact modal dialog replacing the 15-item inline RadioButton wall for choosing notification voice.
 */
@Composable
fun NotificationVoicePickerDialog(
    currentSound: SoundType,
    volume: Float,
    isArabic: Boolean,
    isDark: Boolean,
    accentColor: Color,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    onSelect: (SoundType) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val options = remember {
        (listOf(SoundType.SYSTEM_DEFAULT) +
            SoundType.getSalawatSounds() +
            SoundType.getByCategory(SoundCategory.PRE_REMINDER) +
            SoundType.getByCategory(SoundCategory.TAWASHIH) +
            listOf(SoundType.MUTE)).distinct()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isArabic) "صوت الإشعارات والأذكار" else "Notification & Athkar Voice",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                            )
                            Text(
                                text = if (isArabic) "تلاوات وأذكار بشرية حقيقية أو نغمة الهاتف" else "Real Quranic verses, dhikr or phone ringtone",
                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = if (isArabic) "إغلاق" else "Close")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(options) { soundOption ->
                        val isSelected = currentSound == soundOption
                        val isPlayingThis = isAudioPlaying && currentlyPlayingSound == soundOption
                        Surface(
                            onClick = {
                                onSelect(soundOption)
                                if (soundOption != SoundType.MUTE) {
                                    AudioSynthService.playNotificationTone(context, soundOption, volume)
                                } else {
                                    AudioSynthService.stopSound()
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) accentColor.copy(alpha = if (isDark) 0.18f else 0.10f)
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 0.8.dp,
                                color = if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = null,
                                    colors = RadioButtonDefaults.colors(selectedColor = accentColor)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isArabic) soundOption.titleAr else soundOption.titleEn,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                            color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                    if (soundOption == SoundType.SYSTEM_DEFAULT) {
                                        Text(
                                            text = if (isArabic) "يستخدم نغمة الإشعارات الافتراضية لهاتفك" else "Uses your phone's default notification sound",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 10.5.sp
                                            )
                                        )
                                    }
                                }
                                if (soundOption != SoundType.MUTE) {
                                    IconButton(
                                        onClick = {
                                            if (isPlayingThis) AudioSynthService.stopSound()
                                            else AudioSynthService.playNotificationTone(context, soundOption, volume)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (isPlayingThis) Icons.Default.Stop else Icons.Default.VolumeUp,
                                            contentDescription = if (isArabic) "معاينة الصوت" else "Preview",
                                            tint = if (isPlayingThis) Color(0xFFDC2626) else accentColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = if (isDark) Color(0xFF061529) else Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Text(text = if (isArabic) "تم" else "Done", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
