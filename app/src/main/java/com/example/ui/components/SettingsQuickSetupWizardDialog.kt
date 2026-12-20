package com.example.ui.components

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppSettings
import com.example.model.CalculationMethod
import com.example.model.JuristicMethod
import com.example.model.SoundType
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight

/**
 * شريط الفهرس السريع وزر معالج الإعداد السريع في أعلى شاشة الإعدادات
 * يتيح للمستخدم ضبط التطبيق في ٣ خطوات أو القفز مباشرة إلى أكثر الإعدادات استخداماً.
 */
@Composable
fun SettingsQuickAccessBanner(
    settings: AppSettings,
    isArabic: Boolean,
    isDark: Boolean,
    onOpenQuickWizard: () -> Unit,
    onQuickCustomizePrayer: () -> Unit,
    onQuickAudioLibrary: () -> Unit,
    onQuickSmartAthkar: () -> Unit,
    onQuickDevicePerf: () -> Unit,
    onQuickBackupTab: () -> Unit
) {
    val accent = if (isDark) GoldAccent else EmeraldPrimary

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. بطاقة معالج الإعداد السريع (٣ خطوات)
        Card(
            onClick = onOpenQuickWizard,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("open_quick_setup_wizard_btn"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            if (isDark) {
                                listOf(Color(0xFF0E2A3A), Color(0xFF153D34))
                            } else {
                                listOf(Color(0xFF0F3B36), Color(0xFF174F49))
                            }
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 13.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(GoldAccent.copy(alpha = 0.22f))
                            .border(1.dp, GoldAccent.copy(alpha = 0.55f), RoundedCornerShape(13.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = GoldAccentLight,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "معالج الإعداد السريع (٣ خطوات)" else "3-Step Quick Setup Wizard",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                fontSize = 14.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val cityLabel = if (isArabic) settings.customCityNameAr else settings.customCityNameEn
                        val preStatus = if (settings.isImmediatePreAdhanEnabled) {
                            val badge = settings.formatImmediatePreAdhanShortBadge(isArabic = isArabic)
                            if (isArabic) "قبيل الأذان: $badge" else "Pre-Azan: $badge"
                        } else {
                            if (isArabic) "قبيل الأذان متوقف" else "Pre-Azan Off"
                        }
                        Text(
                            text = "$cityLabel • ${if (isArabic) settings.selectedAthanSound.titleAr else settings.selectedAthanSound.titleEn} • $preStatus",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = GoldAccentLight.copy(alpha = 0.90f),
                                fontSize = 11.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = GoldAccent
                    ) {
                        Text(
                            text = if (isArabic) "ابدأ الآن" else "Start",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF061529),
                                fontSize = 11.5.sp
                            ),
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // 2. فهرس الاختصارات المباشرة لأهم الإعدادات
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickShortcutChip(
                icon = Icons.Default.Tune,
                label = if (isArabic) "تخصيص الصلوات" else "Per-Prayer",
                accent = accent,
                isDark = isDark,
                testTag = "quick_index_per_prayer",
                onClick = onQuickCustomizePrayer
            )
            QuickShortcutChip(
                icon = Icons.Default.GraphicEq,
                label = if (isArabic) "مكتبة الأصوات" else "Audio Library",
                accent = accent,
                isDark = isDark,
                testTag = "quick_index_audio_library",
                onClick = onQuickAudioLibrary
            )
            QuickShortcutChip(
                icon = Icons.Default.NotificationsActive,
                label = if (isArabic) "الأذكار الذكية" else "Smart Athkar",
                accent = accent,
                isDark = isDark,
                testTag = "quick_index_smart_athkar",
                onClick = onQuickSmartAthkar
            )
            QuickShortcutChip(
                icon = Icons.Default.Bolt,
                label = if (isArabic) "فحص المنبهات والنسخ" else "Health & Backup",
                accent = accent,
                isDark = isDark,
                testTag = "quick_index_backup",
                onClick = onQuickBackupTab
            )
        }
    }
}

@Composable
private fun QuickShortcutChip(
    icon: ImageVector,
    label: String,
    accent: Color,
    isDark: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = if (isDark) Color(0xFF102232) else Color(0xFFF3F8F6),
        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 1
            )
        }
    }
}

/**
 * معالج الإعداد السريع (٣ خطوات):
 * 1) الموقع وطريقة الحساب الفلكي والمذهب الفقهي
 * 2) الأذان، النداء المباشر قبيل الأذان، والإقامة
 * 3) المظهر، الأذكار الذكية، والوضع الصامت التلقائي
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickSetupWizardDialog(
    initialSettings: AppSettings,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    isLocating: Boolean,
    onPlaySoundPreview: (SoundType) -> Unit,
    onOpenCitySelector: () -> Unit,
    onRequestLocation: () -> Unit,
    onApplySettings: (AppSettings) -> Unit,
    onDismiss: () -> Unit
) {
    val isArabic = initialSettings.language == com.example.model.AppLanguage.ARABIC
    var step by remember { mutableIntStateOf(0) } // 0, 1, 2
    var draft by remember(initialSettings) { mutableStateOf(initialSettings) }

    val isDark = draft.isDarkTheme
    val accent = if (isDark) GoldAccent else EmeraldPrimary

    val stepTitles = remember(isArabic) {
        if (isArabic) {
            listOf(
                "١. الموقع وطريقة الحساب",
                "٢. الأذان وقبيل الأذان والإقامة",
                "٣. التنبيهات والمظهر والحفظ"
            )
        } else {
            listOf(
                "1. Location & Method",
                "2. Adhan, Pre-Adhan & Iqama",
                "3. Reminders, Theme & Apply"
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 660.dp)
                .testTag("quick_setup_wizard_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header with Step Indicator
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF071A2F), Color(0xFF103A4A))
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = GoldAccentLight,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (isArabic) "معالج الإعداد السريع" else "Quick Setup Wizard",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        fontSize = 16.sp
                                    )
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("wizard_close_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = if (isArabic) "إغلاق" else "Close",
                                    tint = Color.White
                                )
                            }
                        }

                        // Stepper progress pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            (0..2).forEach { idx ->
                                val active = idx == step
                                val done = idx < step
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                active -> GoldAccent
                                                done -> Color(0xFF34D399)
                                                else -> Color.White.copy(alpha = 0.22f)
                                            }
                                        )
                                        .clickable { step = idx }
                                )
                            }
                        }

                        Text(
                            text = stepTitles[step],
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = GoldAccentLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        )
                    }
                }

                // Step Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AnimatedContent(targetState = step, label = "quick_wizard_step") { currentStep ->
                        when (currentStep) {
                            0 -> WizardStepLocationAndMethod(
                                draft = draft,
                                isArabic = isArabic,
                                isDark = isDark,
                                isLocating = isLocating,
                                accent = accent,
                                onUpdate = { draft = it },
                                onOpenCitySelector = onOpenCitySelector,
                                onRequestLocation = onRequestLocation
                            )

                            1 -> WizardStepAudioAndCalls(
                                draft = draft,
                                isArabic = isArabic,
                                isDark = isDark,
                                accent = accent,
                                isAudioPlaying = isAudioPlaying,
                                currentlyPlayingSound = currentlyPlayingSound,
                                onPlaySoundPreview = onPlaySoundPreview,
                                onUpdate = { draft = it }
                            )

                            else -> WizardStepRemindersAndTheme(
                                draft = draft,
                                isArabic = isArabic,
                                isDark = isDark,
                                accent = accent,
                                onUpdate = { draft = it }
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Footer Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (step > 0) {
                        OutlinedButton(
                            onClick = { step -= 1 },
                            modifier = Modifier.testTag("wizard_prev_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (isArabic) "السابق" else "Back",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (isArabic) "إلغاء" else "Cancel",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (step < 2) {
                        Button(
                            onClick = { step += 1 },
                            modifier = Modifier.testTag("wizard_next_btn"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = if (isDark) Color(0xFF061529) else Color.White
                            )
                        ) {
                            Text(
                                text = if (isArabic) "الخطوة التالية" else "Next Step",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    } else {
                        Button(
                            onClick = { onApplySettings(draft) },
                            modifier = Modifier.testTag("wizard_apply_btn"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) "حفظ وتطبيق الكل" else "Save & Apply",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WizardStepLocationAndMethod(
    draft: AppSettings,
    isArabic: Boolean,
    isDark: Boolean,
    isLocating: Boolean,
    accent: Color,
    onUpdate: (AppSettings) -> Unit,
    onOpenCitySelector: () -> Unit,
    onRequestLocation: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // City Banner
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isDark) Color(0xFF102430) else Color(0xFFF1F8F5),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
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
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "المدينة الحالية" else "Active City",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (isArabic) draft.customCityNameAr else draft.customCityNameEn,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenCitySelector,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (isArabic) "اختيار مدينة أوفلاين" else "Pick City",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    Button(
                        onClick = onRequestLocation,
                        enabled = !isLocating,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = if (isDark) Color(0xFF061529) else Color.White
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isLocating) {
                                if (isArabic) "جاري التحديد..." else "Locating..."
                            } else {
                                if (isArabic) "تحديث GPS" else "Update GPS"
                            },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFF061529) else Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Calculation Method Quick Selector
        Text(
            text = if (isArabic) "الهيئة الفلكية لحساب المواقيت" else "Calculation Authority",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
        )
        val popularMethods = remember {
            listOf(
                CalculationMethod.EGYPT,
                CalculationMethod.MAKKAH,
                CalculationMethod.MWL,
                CalculationMethod.GULF,
                CalculationMethod.KARACHI,
                CalculationMethod.ISNA
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            popularMethods.forEach { method ->
                val selected = draft.calculationMethod == method
                Surface(
                    onClick = { onUpdate(draft.copy(calculationMethod = method)) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) accent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, if (selected) accent else Color.Transparent)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFF061529) else Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = if (isArabic) method.titleAr else method.titleEn,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (selected) {
                                    if (isDark) Color(0xFF061529) else Color.White
                                } else MaterialTheme.colorScheme.onSurface
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Asr Juristic Method
        Text(
            text = if (isArabic) "مذهب وقت صلاة العصر" else "Asr Juristic Method",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                JuristicMethod.STANDARD to (if (isArabic) "المذاهب الثلاثة (الشافعي والمالكي والحنبلي)" else "Three Madhabs (Standard)"),
                JuristicMethod.HANAFI to (if (isArabic) "المذهب الحنفي" else "Hanafi")
            ).forEach { (juristic, label) ->
                val selected = draft.juristicMethod == juristic
                Surface(
                    onClick = { onUpdate(draft.copy(juristicMethod = juristic)) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, if (selected) accent else Color.Transparent)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (selected) accent else MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WizardStepAudioAndCalls(
    draft: AppSettings,
    isArabic: Boolean,
    isDark: Boolean,
    accent: Color,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    onPlaySoundPreview: (SoundType) -> Unit,
    onUpdate: (AppSettings) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Muezzin quick picker with live preview
        Text(
            text = if (isArabic) "اختر المؤذن الرئيسي (مع معاينة فورية)" else "Primary Muezzin (Live Preview)",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
        )
        val featuredMuezzins = remember {
            listOf(
                SoundType.ATHAN_MAKKAH,
                SoundType.ATHAN_EGYPT,
                SoundType.ATHAN_MADINAH,
                SoundType.ATHAN_AFASY,
                SoundType.ATHAN_ABDULBASIT,
                SoundType.ATHAN_AQSA
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            featuredMuezzins.forEach { sound ->
                val selected = draft.selectedAthanSound == sound
                val playingThis = isAudioPlaying && currentlyPlayingSound == sound
                Surface(
                    onClick = { onUpdate(draft.copy(selectedAthanSound = sound)) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, if (selected) accent else Color.Transparent)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isArabic) sound.titleAr else sound.titleEn,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (selected) accent else MaterialTheme.colorScheme.onSurface
                            ),
                            maxLines = 1
                        )
                        Icon(
                            imageVector = if (playingThis) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = if (isArabic) "معاينة" else "Preview",
                            tint = accent,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { onPlaySoundPreview(sound) }
                        )
                    }
                }
            }
        }

        WizardToggleRow(
            icon = Icons.Default.Mosque,
            title = if (isArabic) "تنويع المؤذنين تلقائياً" else "Auto-Rotate Muezzins",
            subtitle = if (isArabic) "تغيير المؤذن بين الصلوات (مع بقاء الفجر بالتثويب والمغرب في رمضان بالشيخ رفعت)" else "Rotate across prayers (Fajr & Ramadan Maghrib preserved)",
            checked = draft.isVariedAthanEnabled,
            accent = accent,
            onCheckedChange = { onUpdate(draft.copy(isVariedAthanEnabled = it)) }
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

        // 2. Immediate Pre-Adhan Direct Call
        WizardToggleRow(
            icon = Icons.Default.Campaign,
            title = if (isArabic) "نداء قبيل الأذان المباشر" else "Immediate Pre-Adhan Call",
            subtitle = if (isArabic) "نداء حقيقي (الصلاة يا مسلمين / إلا صلاتي) مباشرةً قبيل الأذان" else "Real human voice call right before Adhan",
            checked = draft.isImmediatePreAdhanEnabled,
            accent = accent,
            onCheckedChange = { onUpdate(draft.copy(isImmediatePreAdhanEnabled = it)) }
        )

        if (draft.isImmediatePreAdhanEnabled) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isArabic) "التوقيت:" else "When:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                listOf(0, 15, 20, 30).forEach { secs ->
                    val selected = draft.immediatePreAdhanLeadSeconds == secs
                    val chipText = if (secs == 0) {
                        if (isArabic) "مباشر" else "Direct"
                    } else {
                        if (isArabic) "${secs}ث" else "${secs}s"
                    }
                    Surface(
                        onClick = { onUpdate(draft.copy(immediatePreAdhanLeadSeconds = secs)) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) accent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = chipText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) {
                                    if (isDark) Color(0xFF061529) else Color.White
                                } else MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                val playingPre = isAudioPlaying && currentlyPlayingSound == draft.immediatePreAdhanSound
                Surface(
                    onClick = { onPlaySoundPreview(draft.immediatePreAdhanSound) },
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (playingPre) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isArabic) "معاينة" else "Test",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        // 3. Iqama master toggle
        WizardToggleRow(
            icon = Icons.Default.NotificationsActive,
            title = if (isArabic) "تفعيل تنبيهات الإقامة" else "Enable Iqama Alerts",
            subtitle = if (isArabic) "تنبيهك عند دخول وقت الإقامة بعد كل أذان" else "Alert when Iqama begins after Adhan",
            checked = draft.isIqamaEnabled,
            accent = accent,
            onCheckedChange = { onUpdate(draft.copy(isIqamaEnabled = it)) }
        )
    }
}

@Composable
private fun WizardStepRemindersAndTheme(
    draft: AppSettings,
    isArabic: Boolean,
    isDark: Boolean,
    accent: Color,
    onUpdate: (AppSettings) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        WizardToggleRow(
            icon = Icons.Default.DarkMode,
            title = if (isArabic) "الوضع الليلي الداكن" else "Dark Mode",
            subtitle = if (isArabic) "مريح للعين وموفر للبطارية في الإضاءة المنخفضة" else "Eye-friendly dark theme",
            checked = draft.isDarkTheme,
            accent = accent,
            onCheckedChange = { onUpdate(draft.copy(isDarkTheme = it)) }
        )
        WizardToggleRow(
            icon = Icons.Default.NotificationsActive,
            title = if (isArabic) "ربط أذكار الصباح والمساء بالصلاة" else "Anchor Athkar to Fajr & Asr",
            subtitle = if (isArabic) "إرسال أذكار الصباح بعد الفجر بـ ١٥د والمساء بعد العصر بـ ٢٠د تلقائياً" else "Auto-schedule Morning after Fajr & Evening after Asr",
            checked = draft.usePrayerAnchoredAthkarTimes,
            accent = accent,
            onCheckedChange = { onUpdate(draft.copy(usePrayerAnchoredAthkarTimes = it)) }
        )
        WizardToggleRow(
            icon = Icons.Default.AutoAwesome,
            title = if (isArabic) "التذكير الساعي بالذكر والاستغفار" else "Hourly Dhikr Reminder",
            subtitle = if (isArabic) "تذكير هادئ كل ساعة مع احترام ساعات النوم والسكينة" else "Gentle hourly dhikr respecting quiet hours",
            checked = draft.isHourlyDhikrEnabled,
            accent = accent,
            onCheckedChange = { onUpdate(draft.copy(isHourlyDhikrEnabled = it)) }
        )
        WizardToggleRow(
            icon = Icons.Default.VolumeOff,
            title = if (isArabic) "الوضع الصامت التلقائي أثناء الصلاة" else "Auto-Silent During Prayer",
            subtitle = if (isArabic) "كتم الهاتف تلقائياً أثناء التواجد بالمسجد ثم إعادته تلقائياً" else "Automatically mute during prayer and restore after",
            checked = draft.isAutoPrayerSilentModeEnabled,
            accent = accent,
            onCheckedChange = { onUpdate(draft.copy(isAutoPrayerSilentModeEnabled = it)) }
        )

        // Summary box
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = EmeraldPrimary.copy(alpha = if (isDark) 0.18f else 0.09f),
            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isArabic) "ملخص جاهز للتطبيق:" else "Ready to apply:",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) GoldAccentLight else EmeraldPrimary
                    )
                )
                Text(
                    text = if (isArabic) {
                        "• المدينة: ${draft.customCityNameAr} (${draft.calculationMethod.titleAr})\n" +
                            "• الأذان: ${draft.selectedAthanSound.titleAr} | قبيل الأذان: ${if (draft.isImmediatePreAdhanEnabled) draft.formatImmediatePreAdhanTimingSummary(isArabic = true) else "متوقف"}\n" +
                            "• الإقامة: ${if (draft.isIqamaEnabled) "مفعّلة" else "متوقفة"} | المظهر: ${if (draft.isDarkTheme) "داكن" else "فاتح"}"
                    } else {
                        "• City: ${draft.customCityNameEn} (${draft.calculationMethod.titleEn})\n" +
                            "• Adhan: ${draft.selectedAthanSound.titleEn} | Pre-Adhan: ${if (draft.isImmediatePreAdhanEnabled) draft.formatImmediatePreAdhanTimingSummary(isArabic = false) else "Off"}\n" +
                            "• Iqama: ${if (draft.isIqamaEnabled) "On" else "Off"} | Theme: ${if (draft.isDarkTheme) "Dark" else "Light"}"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp)
                )
            }
        }
    }
}

@Composable
private fun WizardToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.36f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = accent
                )
            )
        }
    }
}
