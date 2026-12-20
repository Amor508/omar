package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import com.example.model.SmartAthkarSettings
import com.example.model.SoundType
import com.example.service.SmartAthkarReceiver
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartAthkarSettingsDialog(
    initialSettings: SmartAthkarSettings,
    isArabic: Boolean,
    onSaveSettings: (SmartAthkarSettings) -> Unit,
    onDismiss: () -> Unit
) {
    var smartState by remember { mutableStateOf(initialSettings) }
    var selectedTab by remember { mutableIntStateOf(0) }
    val context = LocalContext.current

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.9f),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = if (isDark) 0.35f else 0.45f)),
            tonalElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Sticky Emerald Header + Master Switch + Segmented Tabs
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                if (isDark) listOf(Color(0xFF061526), Color(0xFF0D2B47))
                                else listOf(Color(0xFF081B30), Color(0xFF12425C))
                            )
                        )
                        .padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 12.dp),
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
                                    .background(GoldAccent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = GoldAccentLight,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isArabic) "التذكير الذكي بالأذكار" else "Smart Athkar Reminders",
                                    fontSize = 16.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (smartState.isEnabled) {
                                        if (isArabic) "مفعّل • ${smartState.totalSmartRemindersTriggered} تذكير حتى الآن" else "Active • ${smartState.totalSmartRemindersTriggered} delivered"
                                    } else {
                                        if (isArabic) "التذكير الذكي متوقف حالياً" else "Smart reminders disabled"
                                    },
                                    fontSize = 11.sp,
                                    color = GoldAccentLight.copy(alpha = 0.9f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(
                                checked = smartState.isEnabled,
                                onCheckedChange = { smartState = smartState.copy(isEnabled = it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF0A241B),
                                    checkedTrackColor = GoldAccent
                                )
                            )
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("smart_athkar_close_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = if (isArabic) "إغلاق" else "Close",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (smartState.isEnabled) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.09f),
                            border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val tabLabels = listOf(
                                    0 to (if (isArabic) "النشاط" else "Triggers"),
                                    1 to (if (isArabic) "الأوقات" else "Schedule"),
                                    2 to (if (isArabic) "الفئات" else "Categories")
                                )
                                tabLabels.forEach { (idx, label) ->
                                    val isSelected = selectedTab == idx
                                    Surface(
                                        onClick = { selectedTab = idx },
                                        shape = RoundedCornerShape(11.dp),
                                        color = if (isSelected) GoldAccent else Color.Transparent,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 12.5.sp,
                                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                color = if (isSelected) Color(0xFF0A241B) else Color.White.copy(alpha = 0.88f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Scrollable Body
                if (smartState.isEnabled) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        when (selectedTab) {
                            0 -> ActivityTriggersSection(
                                smartState = smartState,
                                isArabic = isArabic,
                                onStateChange = { smartState = it }
                            )
                            1 -> ScheduledTimesSection(
                                smartState = smartState,
                                isArabic = isArabic,
                                onStateChange = { smartState = it }
                            )
                            2 -> CategoriesAndQuietSection(
                                smartState = smartState,
                                isArabic = isArabic,
                                onStateChange = { smartState = it }
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isArabic) "قم بتفعيل المفتاح بالأعلى لضبط أوقات وفئات التذكير الذكي بالأذكار." else "Toggle the switch above to configure Smart Athkar reminders.",
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.5.sp
                        )
                    }
                }

                // Sticky Bottom Action Bar
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(context, SmartAthkarReceiver::class.java).apply {
                                action = SmartAthkarReceiver.ACTION_TEST_SMART_ATHKAR
                            }
                            context.sendBroadcast(intent)
                            Toast.makeText(
                                context,
                                if (isArabic) "تم إرسال إشعار تجريبي 🔔" else "Test notification sent 🔔",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (isArabic) "تجربة الإشعار" else "Test Alert",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Button(
                        onClick = {
                            onSaveSettings(smartState)
                            Toast.makeText(
                                context,
                                if (isArabic) "تم حفظ إعدادات التذكير الذكي بنجاح" else "Smart settings saved",
                                Toast.LENGTH_SHORT
                            ).show()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 48.dp)
                            .testTag("smart_athkar_save_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (isArabic) "حفظ الإعدادات" else "Save Settings",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityTriggersSection(
    smartState: SmartAthkarSettings,
    isArabic: Boolean,
    onStateChange: (SmartAthkarSettings) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Unlock Device Trigger Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "تنبيه عند فتح قفل الهاتف 📲" else "Device Unlock Reminder 📲",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (isArabic) "إظهار ذكر خفيف عند فتح الشاشة بعد خمول" else "Triggers short Athkar when unlocking phone",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = smartState.isUnlockTriggerEnabled,
                        onCheckedChange = { onStateChange(smartState.copy(isUnlockTriggerEnabled = it)) }
                    )
                }

                if (smartState.isUnlockTriggerEnabled) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isArabic) "الحد الأدنى للوقت بين التنبيهات (الدقائق):" else "Cooldown interval (Minutes):",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 30, 45, 60).forEach { mins ->
                            val isSelected = smartState.unlockCooldownMinutes == mins
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .clickable { onStateChange(smartState.copy(unlockCooldownMinutes = mins)) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "$mins ${if (isArabic) "د" else "m"}",
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active Interval Trigger Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "تذكير دوري أثناء الاستخدام 📿" else "Periodic Active Usage Reminder 📿",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (isArabic) "إرسال إشعار ذكر كل فترة أثناء استعمال الهاتف" else "Triggers every interval during phone use",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = smartState.isActiveIntervalEnabled,
                        onCheckedChange = { onStateChange(smartState.copy(isActiveIntervalEnabled = it)) }
                    )
                }

                if (smartState.isActiveIntervalEnabled) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isArabic) "تكرار التذكير كل:" else "Interval Frequency:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(30, 60, 120, 180).forEach { mins ->
                            val isSelected = smartState.activeIntervalMinutes == mins
                            val label = when (mins) {
                                30 -> if (isArabic) "30 دقيقة" else "30m"
                                60 -> if (isArabic) "ساعة" else "1h"
                                120 -> if (isArabic) "ساعتين" else "2h"
                                else -> if (isArabic) "3 ساعات" else "3h"
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .clickable { onStateChange(smartState.copy(activeIntervalMinutes = mins)) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Post Prayer Reminder Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "تذكير أذكار ما بعد الصلاة 🤲" else "Post-Prayer Athkar Reminder 🤲",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (isArabic) "تذكير بقراءة أذكار الصلاة بعد الأذان بضع دقائق" else "Reminds Athkar minutes after Azan",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = smartState.isPostPrayerTriggerEnabled,
                        onCheckedChange = { onStateChange(smartState.copy(isPostPrayerTriggerEnabled = it)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduledTimesSection(
    smartState: SmartAthkarSettings,
    isArabic: Boolean,
    onStateChange: (SmartAthkarSettings) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Morning Card
        ScheduleItemRow(
            title = if (isArabic) "أَذْكَارُ الصَّبَاحِ ☀️" else "Morning Athkar ☀️",
            subtitle = if (isArabic) "يبدأ عند الشروق والصباح الباكر" else "Scheduled for early morning",
            isEnabled = smartState.isMorningEnabled,
            hour = smartState.morningHour,
            minute = smartState.morningMinute,
            onToggle = { onStateChange(smartState.copy(isMorningEnabled = it)) },
            onTimeChanged = { h, m -> onStateChange(smartState.copy(morningHour = h, morningMinute = m)) }
        )

        // Evening Card
        ScheduleItemRow(
            title = if (isArabic) "أَذْكَارُ المَسَاءِ 🌙" else "Evening Athkar 🌙",
            subtitle = if (isArabic) "يبدأ من العصر إلى غروب الشمس" else "Scheduled for late afternoon/sunset",
            isEnabled = smartState.isEveningEnabled,
            hour = smartState.eveningHour,
            minute = smartState.eveningMinute,
            onToggle = { onStateChange(smartState.copy(isEveningEnabled = it)) },
            onTimeChanged = { h, m -> onStateChange(smartState.copy(eveningHour = h, eveningMinute = m)) }
        )

        // Sleep Card
        ScheduleItemRow(
            title = if (isArabic) "أَذْكَارُ النَّوْمِ 🛏️" else "Sleep Athkar 🛏️",
            subtitle = if (isArabic) "أدعية النوم والتحصين المأثورة" else "Bedtime supplications",
            isEnabled = smartState.isSleepEnabled,
            hour = smartState.sleepHour,
            minute = smartState.sleepMinute,
            onToggle = { onStateChange(smartState.copy(isSleepEnabled = it)) },
            onTimeChanged = { h, m -> onStateChange(smartState.copy(sleepHour = h, sleepMinute = m)) }
        )

        // Qiyam Card
        ScheduleItemRow(
            title = if (isArabic) "دُعَاءُ قِيَامِ اللَّيْلِ 🌌" else "Night Prayer Dua 🌌",
            subtitle = if (isArabic) "تذكير الثلث الأخير والوتر" else "Last third of the night reminder",
            isEnabled = smartState.isQiyamEnabled,
            hour = smartState.qiyamHour,
            minute = smartState.qiyamMinute,
            onToggle = { onStateChange(smartState.copy(isQiyamEnabled = it)) },
            onTimeChanged = { h, m -> onStateChange(smartState.copy(qiyamHour = h, qiyamMinute = m)) }
        )

        // Friday Card
        ScheduleItemRow(
            title = if (isArabic) "سُورَةُ الكَهْفِ وَالصَّلاَةُ عَلَى النَّبِيِّ 🕌" else "Friday Kahf & Salawat 🕌",
            subtitle = if (isArabic) "تذكير أسبوعي صباح كل يوم جمعة" else "Weekly Friday reminder",
            isEnabled = smartState.isFridayKahfEnabled,
            hour = smartState.fridayHour,
            minute = smartState.fridayMinute,
            onToggle = { onStateChange(smartState.copy(isFridayKahfEnabled = it)) },
            onTimeChanged = { h, m -> onStateChange(smartState.copy(fridayHour = h, fridayMinute = m)) }
        )
    }
}

@Composable
private fun ScheduleItemRow(
    title: String,
    subtitle: String,
    isEnabled: Boolean,
    hour: Int,
    minute: Int,
    onToggle: (Boolean) -> Unit,
    onTimeChanged: (Int, Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(text = subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            if (isEnabled) {
                val formattedTime = String.format("%02d:%02d", hour, minute)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = formattedTime,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            Switch(
                checked = isEnabled,
                onCheckedChange = onToggle
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoriesAndQuietSection(
    smartState: SmartAthkarSettings,
    isArabic: Boolean,
    onStateChange: (SmartAthkarSettings) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Category Selection Filter
        Text(
            text = if (isArabic) "فئات الأذكار المشمولة بالتذكير الذكي:" else "Included Athkar Categories:",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CategoryFilterChip(
                label = if (isArabic) "الصباح والمساء" else "Morning & Evening",
                isSelected = smartState.categoryMorningEvening,
                onSelected = { onStateChange(smartState.copy(categoryMorningEvening = it)) }
            )
            CategoryFilterChip(
                label = if (isArabic) "أذكار ما بعد الصلاة" else "Post-Prayer",
                isSelected = smartState.categoryPostPrayer,
                onSelected = { onStateChange(smartState.copy(categoryPostPrayer = it)) }
            )
            CategoryFilterChip(
                label = if (isArabic) "النوم والاستيقاظ" else "Sleep & Waking",
                isSelected = smartState.categorySleepWaking,
                onSelected = { onStateChange(smartState.copy(categorySleepWaking = it)) }
            )
            CategoryFilterChip(
                label = if (isArabic) "التسابيح والاستغفار" else "Tasbeeh & Istighfar",
                isSelected = smartState.categoryTasbeehIstighfar,
                onSelected = { onStateChange(smartState.copy(categoryTasbeehIstighfar = it)) }
            )
            CategoryFilterChip(
                label = if (isArabic) "الأدعية القرآنية" else "Quranic Duas",
                isSelected = smartState.categoryQuranicDuas,
                onSelected = { onStateChange(smartState.copy(categoryQuranicDuas = it)) }
            )
            CategoryFilterChip(
                label = if (isArabic) "الأحاديث النبوية" else "Hadiths",
                isSelected = smartState.categoryPropheticHadiths,
                onSelected = { onStateChange(smartState.copy(categoryPropheticHadiths = it)) }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Quiet Hours Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "ساعات عدم الإزعاج (الهدوء) 🔇" else "Quiet Hours (Do Not Disturb) 🔇",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (isArabic) "إيقاف التنبيهات ليلاً (مثلاً من 11 مساءً إلى 5 صباحاً)" else "Suppresses notifications during night hours",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = smartState.isQuietHoursEnabled,
                        onCheckedChange = { onStateChange(smartState.copy(isQuietHoursEnabled = it)) }
                    )
                }
            }
        }

        // Sound Preferences Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "صوت التذكير" else "Notification Audio",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (smartState.isSoundEnabled) smartState.selectedSound.titleAr else (if (isArabic) "صامت بدون صوت" else "Silent"),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = smartState.isSoundEnabled,
                        onCheckedChange = { onStateChange(smartState.copy(isSoundEnabled = it)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterChip(
    label: String,
    isSelected: Boolean,
    onSelected: (Boolean) -> Unit
) {
    FilterChip(
        selected = isSelected,
        onClick = { onSelected(!isSelected) },
        label = { Text(text = label, fontSize = 12.sp) },
        leadingIcon = if (isSelected) {
            { Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
        } else null,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    )
}
