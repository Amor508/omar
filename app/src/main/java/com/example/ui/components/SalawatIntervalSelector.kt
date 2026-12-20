package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppSettings

/**
 * Shared periodic Salawat interval selector supporting down to 1 minute,
 * quick preset chips, 1-minute [-]/[+] manual stepper, and an exact custom Hours & Minutes dialog.
 */
@Composable
fun SalawatIntervalSelector(
    settings: AppSettings,
    isArabic: Boolean,
    isDark: Boolean,
    accentColor: Color,
    tagPrefix: String,
    onSelectInterval: (Int) -> Unit
) {
    val currentMinutes = settings.salawatIntervalMinutes.coerceIn(1, 1440)
    var showCustomDialog by remember { mutableStateOf(false) }

    val quickPresets = remember(isArabic) {
        listOf(
            1 to (if (isArabic) "١ د" else "1m"),
            3 to (if (isArabic) "٣ د" else "3m"),
            5 to (if (isArabic) "٥ د" else "5m"),
            10 to (if (isArabic) "١٠ د" else "10m"),
            15 to (if (isArabic) "١٥ د" else "15m"),
            30 to (if (isArabic) "٣٠ د" else "30m"),
            60 to (if (isArabic) "ساعة" else "1h"),
            120 to (if (isArabic) "ساعتين" else "2h")
        )
    }

    val formattedDuration = settings.formatSalawatInterval(isArabic, currentMinutes)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Header Row + Manual Custom Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isArabic) "التكرار كل (من ١ دقيقة):" else "Remind every (min 1m):",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            )
            OutlinedButton(
                onClick = { showCustomDialog = true },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("${tagPrefix}_custom_interval_btn"),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f))
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isArabic) "تحديد يدوي" else "Custom Time",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            }
        }

        // Quick Preset Chips (starting from 1 minute)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickPresets.forEach { (mins, label) ->
                val isSelected = currentMinutes == mins
                Surface(
                    onClick = { onSelectInterval(mins) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("${tagPrefix}_interval_$mins"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) accentColor else Color.Transparent,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = if (isSelected) 1f else 0.45f))
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) {
                            if (isDark) Color(0xFF061529) else Color.White
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Manual Fine Stepper Row (-1m / Formatted Value / +1m)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(accentColor.copy(alpha = if (isDark) 0.14f else 0.08f))
                .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { onSelectInterval((currentMinutes - 1).coerceAtLeast(1)) },
                enabled = currentMinutes > 1,
                modifier = Modifier.testTag("${tagPrefix}_interval_minus")
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            if (currentMinutes > 1) accentColor.copy(alpha = 0.22f)
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = if (isArabic) "إنقاص دقيقة" else "Decrease 1 minute",
                        tint = if (currentMinutes > 1) accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Surface(
                onClick = { showCustomDialog = true },
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("${tagPrefix}_interval_value_btn"),
                shape = RoundedCornerShape(10.dp),
                color = Color.Transparent
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "كل $formattedDuration" else "Every $formattedDuration",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("${tagPrefix}_interval_value_text")
                    )
                }
            }

            IconButton(
                onClick = { onSelectInterval((currentMinutes + 1).coerceAtMost(1440)) },
                enabled = currentMinutes < 1440,
                modifier = Modifier.testTag("${tagPrefix}_interval_plus")
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            if (currentMinutes < 1440) accentColor.copy(alpha = 0.22f)
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = if (isArabic) "زيادة دقيقة" else "Increase 1 minute",
                        tint = if (currentMinutes < 1440) accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    if (showCustomDialog) {
        SalawatCustomIntervalDialog(
            initialMinutes = currentMinutes,
            isArabic = isArabic,
            isDark = isDark,
            accentColor = accentColor,
            settings = settings,
            onDismiss = { showCustomDialog = false },
            onSave = { chosenMinutes ->
                showCustomDialog = false
                onSelectInterval(chosenMinutes.coerceIn(1, 1440))
            }
        )
    }
}

@Composable
private fun SalawatCustomIntervalDialog(
    initialMinutes: Int,
    isArabic: Boolean,
    isDark: Boolean,
    accentColor: Color,
    settings: AppSettings,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var hoursText by remember(initialMinutes) {
        mutableStateOf(if (initialMinutes >= 60) (initialMinutes / 60).toString() else "")
    }
    var minutesText by remember(initialMinutes) {
        val rem = if (initialMinutes >= 60) initialMinutes % 60 else initialMinutes
        mutableStateOf(if (rem == 0 && initialMinutes >= 60) "" else rem.toString())
    }

    val parsedHours = hoursText.trim().toIntOrNull() ?: 0
    val parsedMinutes = minutesText.trim().toIntOrNull() ?: 0
    val hasValidNumericChars =
        (hoursText.isBlank() || hoursText.trim().all { it.isDigit() }) &&
            (minutesText.isBlank() || minutesText.trim().all { it.isDigit() })
    val totalMinutes = parsedHours * 60 + parsedMinutes
    val isValidTotal = hasValidNumericChars && totalMinutes in 1..1440

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isArabic) "تحديد وقت التذكير يدوياً" else "Custom Reminder Interval",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (isArabic) {
                        "أدخل المدة المطلوبة بين كل تذكير بالصلاة على النبي ﷺ (من ١ دقيقة حتى ٢٤ ساعة):"
                    } else {
                        "Enter exact hours and minutes between Salawat reminders (from 1 min up to 24h):"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = minutesText,
                        onValueChange = { input ->
                            val filtered = input.filter { it.isDigit() }.take(4)
                            minutesText = filtered
                        },
                        label = { Text(if (isArabic) "الدقائق" else "Minutes") },
                        placeholder = { Text("1") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("salawat_custom_minutes_input")
                    )

                    OutlinedTextField(
                        value = hoursText,
                        onValueChange = { input ->
                            val filtered = input.filter { it.isDigit() }.take(2)
                            hoursText = filtered
                        },
                        label = { Text(if (isArabic) "الساعات" else "Hours") },
                        placeholder = { Text("0") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("salawat_custom_hours_input")
                    )
                }

                // Quick shortcuts inside dialog including 1 min
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(1, 2, 5, 15, 45, 60).forEach { quickMins ->
                        val isMatch = isValidTotal && totalMinutes == quickMins
                        Surface(
                            onClick = {
                                hoursText = if (quickMins >= 60) (quickMins / 60).toString() else ""
                                minutesText = if (quickMins % 60 == 0) "" else (quickMins % 60).toString()
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("salawat_custom_quick_$quickMins"),
                            shape = RoundedCornerShape(8.dp),
                            color = if (isMatch) accentColor else accentColor.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = if (isArabic) "$quickMins د" else "${quickMins}m",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isMatch) {
                                    if (isDark) Color(0xFF061529) else Color.White
                                } else {
                                    accentColor
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                val statusText = when {
                    !hasValidNumericChars || totalMinutes < 1 -> {
                        if (isArabic) "الحد الأدنى للتذكير هو دقيقة واحدة (١ دقيقة)." else "Minimum interval is 1 minute."
                    }
                    totalMinutes > 1440 -> {
                        if (isArabic) "الحد الأقصى هو ٢٤ ساعة (١٤٤٠ دقيقة)." else "Maximum interval is 24 hours (1440 min)."
                    }
                    else -> {
                        val preview = settings.formatSalawatInterval(isArabic, totalMinutes)
                        if (isArabic) "سيتم التذكير كل: $preview" else "Reminder will fire every: $preview"
                    }
                }

                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isValidTotal) accentColor else MaterialTheme.colorScheme.error
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (isValidTotal) onSave(totalMinutes) },
                enabled = isValidTotal,
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("salawat_custom_save_btn")
            ) {
                Text(
                    text = if (isArabic) "حفظ وتفعيل" else "Save",
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color(0xFF061529) else Color.White
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("salawat_custom_cancel_btn")
            ) {
                Text(if (isArabic) "إلغاء" else "Cancel")
            }
        }
    )
}
