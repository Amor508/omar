package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import kotlin.math.roundToInt

/**
 * High-precision 1-minute duration selector with:
 * - [-1] and [+1] fine-tuning buttons for exact single-minute control
 * - Smooth 1-minute continuous slider (every 1 minute, not 5-minute jumps)
 * - Quick-preset chips for fast selection
 */
@Composable
fun MinuteDurationControl(
    title: String,
    minutes: Int,
    minMinutes: Int = 1,
    maxMinutes: Int = 60,
    isArabic: Boolean = true,
    icon: ImageVector? = null,
    accentColor: Color = GoldAccent,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    containerColor: Color = Color.Transparent,
    quickPresets: List<Int> = emptyList(),
    showSignPrefix: Boolean = false,
    onMinutesChange: (Int) -> Unit
) {
    val coercedMinutes = minutes.coerceIn(minMinutes, maxMinutes)
    val unitLabel = if (isArabic) "دقيقة" else "min"
    val formattedValue = if (showSignPrefix && coercedMinutes > 0) {
        "+$coercedMinutes $unitLabel"
    } else {
        "$coercedMinutes $unitLabel"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (containerColor != Color.Transparent) {
                    Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(containerColor)
                        .padding(12.dp)
                } else {
                    Modifier
                }
            ),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Header Row: Title + [-1] [Value Badge] [+1]
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = textColor,
                        fontSize = 13.sp
                    )
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Fine [-1] [Minutes] [+1] Stepper Pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(accentColor.copy(alpha = 0.14f))
                    .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(50))
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
                // -1 Minute Button
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(
                            if (coercedMinutes > minMinutes) accentColor.copy(alpha = 0.25f)
                            else Color.Gray.copy(alpha = 0.15f)
                        )
                        .clickable(enabled = coercedMinutes > minMinutes) {
                            onMinutesChange((coercedMinutes - 1).coerceAtLeast(minMinutes))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = if (isArabic) "إنقاص دقيقة" else "Decrease 1 min",
                        tint = if (coercedMinutes > minMinutes) textColor else textColor.copy(alpha = 0.35f),
                        modifier = Modifier.size(15.dp)
                    )
                }

                // Current Exact Minute Display
                Text(
                    text = formattedValue,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = accentColor,
                        fontSize = 13.sp
                    ),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                // +1 Minute Button
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(
                            if (coercedMinutes < maxMinutes) accentColor.copy(alpha = 0.25f)
                            else Color.Gray.copy(alpha = 0.15f)
                        )
                        .clickable(enabled = coercedMinutes < maxMinutes) {
                            onMinutesChange((coercedMinutes + 1).coerceAtMost(maxMinutes))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = if (isArabic) "زيادة دقيقة" else "Increase 1 min",
                        tint = if (coercedMinutes < maxMinutes) textColor else textColor.copy(alpha = 0.35f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        // Smooth 1-Minute Slider (every single minute is selectable)
        Slider(
            value = coercedMinutes.toFloat(),
            onValueChange = { raw ->
                val exactMinute = raw.roundToInt().coerceIn(minMinutes, maxMinutes)
                if (exactMinute != coercedMinutes) {
                    onMinutesChange(exactMinute)
                }
            },
            valueRange = minMinutes.toFloat()..maxMinutes.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = GoldAccent,
                activeTrackColor = accentColor,
                inactiveTrackColor = accentColor.copy(alpha = 0.22f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
        )

        // Optional Quick Presets Row
        if (quickPresets.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                quickPresets.forEach { preset ->
                    val isSelected = coercedMinutes == preset
                    Surface(
                        onClick = { onMinutesChange(preset.coerceIn(minMinutes, maxMinutes)) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) accentColor else accentColor.copy(alpha = 0.1f),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) accentColor else accentColor.copy(alpha = 0.3f)
                        )
                    ) {
                        Text(
                            text = if (isArabic) "$preset د" else "${preset}m",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color(0xFF0A1914) else textColor.copy(alpha = 0.85f),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
