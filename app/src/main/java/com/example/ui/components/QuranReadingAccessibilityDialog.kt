package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.QuranOfflineRepository
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.ui.theme.LateefFontFamily
import com.example.ui.theme.NotoNaskhFontFamily
import com.example.ui.theme.ScheherazadeFontFamily
import com.example.ui.theme.UthmaniFontFamily

/**
 * Dedicated accessibility modal for Quran Reading Mode:
 * Allows readers to adjust font size and line spacing with live previews,
 * choose authentic calligraphy fonts, switch reading themes, and toggle
 * between Continuous Flowing Text and Verse Cards.
 */
@Composable
fun QuranReadingAccessibilityDialog(
    isArabic: Boolean,
    isDark: Boolean,
    fontSize: Float,
    onFontSizeChange: (Float) -> Unit,
    lineSpacing: Float,
    onLineSpacingChange: (Float) -> Unit,
    selectedQuranFont: String,
    onSelectQuranFont: (String) -> Unit,
    selectedReadingTheme: String,
    onSelectReadingTheme: (String) -> Unit,
    isContinuousTextMode: Boolean,
    onToggleContinuousMode: (Boolean) -> Unit,
    activeFontFamily: FontFamily,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 560.dp)
                .wrapContentHeight()
                .clip(RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = if (isDark) Color(0xFF07172A) else Color(0xFFF6FAFD),
            border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.6f)),
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(GoldAccent.copy(alpha = 0.22f))
                                .border(1.dp, GoldAccent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FormatSize,
                                contentDescription = null,
                                tint = if (isDark) GoldAccentLight else Color(0xFF0E3A5C),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isArabic) "وضع القراءة وسهولة الوصول 📖" else "Reading Mode & Accessibility 📖",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color.White else Color(0xFF0E3A5C),
                                    fontSize = 16.sp
                                )
                            )
                            Text(
                                text = if (isArabic) "تخصيص حجم الخط وتباعد الأسطر لتيسير التلاوة" else "Customize font size & line spacing for readability",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF476072),
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(if (isDark) Color(0xFF10334E) else Color(0xFFE2EEF5))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = if (isDark) Color.White else Color(0xFF0E3A5C),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Realtime Live Preview Card
                val previewBg = when (selectedReadingTheme) {
                    "sepia" -> Color(0xFFFBF4E6)
                    "cream" -> Color(0xFFF7F5EE)
                    "light" -> Color(0xFFF2F7FB)
                    else -> Color(0xFF051324)
                }
                val previewTextColor = when (selectedReadingTheme) {
                    "sepia" -> Color(0xFF2C2416)
                    "cream" -> Color(0xFF1E2822)
                    "light" -> Color(0xFF0B1C2E)
                    else -> Color(0xFFFFFFFF)
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = previewBg),
                    border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) "معاينة مباشرة للخط والتباعد" else "Live Reading Preview",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = GoldAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GoldAccent.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = "${fontSize.toInt()} sp  •  ${String.format(java.util.Locale.US, "%.1f", lineSpacing)}x",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val m1 = QuranOfflineRepository.formatMedinaVerseMarker(1, selectedQuranFont)
                        val m2 = QuranOfflineRepository.formatMedinaVerseMarker(2, selectedQuranFont)
                        val m3 = QuranOfflineRepository.formatMedinaVerseMarker(3, selectedQuranFont)
                        val m4 = QuranOfflineRepository.formatMedinaVerseMarker(4, selectedQuranFont)
                        val previewLineHeight = QuranOfflineRepository.computeMushafLineHeightSp(
                            fontSizeSp = fontSize,
                            spacingMultiplier = lineSpacing,
                            fontKey = selectedQuranFont
                        )

                        Text(
                            text = QuranOfflineRepository.formatUthmaniForFont(
                                text = "ٱلرَّحْمَٰنُ\u00A0$m1 عَلَّمَ ٱلْقُرْءَانَ\u00A0$m2 خَلَقَ ٱلْإِنسَٰنَ\u00A0$m3 عَلَّمَهُ ٱلْبَيَانَ\u00A0$m4",
                                fontKey = selectedQuranFont
                            ),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = activeFontFamily,
                                fontSize = fontSize.sp,
                                lineHeight = previewLineHeight.sp,
                                letterSpacing = 0.sp,
                                color = previewTextColor,
                                textAlign = TextAlign.Justify,
                                textDirection = TextDirection.Rtl
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = GoldAccent.copy(alpha = 0.25f))
                Spacer(modifier = Modifier.height(12.dp))

                // SECTION 1: Reading Mode vs Learning Mode
                Text(
                    text = if (isArabic) "نمط القراءة والعرض" else "Reading Mode Layout",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent,
                        fontSize = 12.sp
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Continuous Text Mode
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isContinuousTextMode) {
                            if (isDark) Color(0xFF103F5B) else Color(0xFFE3F2FA)
                        } else {
                            if (isDark) Color(0xFF0B223C) else Color(0xFFF2F6FA)
                        },
                        border = BorderStroke(
                            if (isContinuousTextMode) 2.dp else 1.dp,
                            if (isContinuousTextMode) GoldAccent else Color(0xFFCBD5E1).copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onToggleContinuousMode(true) }
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = if (isContinuousTextMode) GoldAccent else Color(0xFF718096),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isArabic) "وضع القراءة الممتدة 📖" else "Continuous Read 📖",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isContinuousTextMode) (if (isDark) GoldAccentLight else Color(0xFF0E3A5C)) else Color.Gray,
                                    fontSize = 11.sp
                                ),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (isArabic) "آيات متلاصقة للختم" else "Flowing text",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.Gray,
                                    fontSize = 9.5.sp
                                )
                            )
                        }
                    }

                    // Verse Cards Mode
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (!isContinuousTextMode) {
                            if (isDark) Color(0xFF103F5B) else Color(0xFFE3F2FA)
                        } else {
                            if (isDark) Color(0xFF0B223C) else Color(0xFFF2F6FA)
                        },
                        border = BorderStroke(
                            if (!isContinuousTextMode) 2.dp else 1.dp,
                            if (!isContinuousTextMode) GoldAccent else Color(0xFFCBD5E1).copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onToggleContinuousMode(false) }
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = if (!isContinuousTextMode) GoldAccent else Color(0xFF718096),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isArabic) "وضع بطاقات الآيات 🎓" else "Verse Cards 🎓",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (!isContinuousTextMode) (if (isDark) GoldAccentLight else Color(0xFF0E3A5C)) else Color.Gray,
                                    fontSize = 11.sp
                                ),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (isArabic) "تفسير وتشغيل لكل آية" else "Ayah cards with tafseer",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.Gray,
                                    fontSize = 9.5.sp
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = GoldAccent.copy(alpha = 0.25f))
                Spacer(modifier = Modifier.height(12.dp))

                // SECTION 2: Font Size with Accessibility Steppers & Presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "حجم الخط القرآني" else "Quran Font Size",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent,
                            fontSize = 12.sp
                        )
                    )
                    Text(
                        text = "${fontSize.toInt()} sp",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color.White else Color(0xFF0E3A5C)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            onFontSizeChange(QuranOfflineRepository.clampQuranFontSize(fontSize - 2f))
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.ZoomOut, contentDescription = "Smaller", tint = GoldAccent)
                    }
                    Slider(
                        value = fontSize.coerceIn(14f, 46f),
                        onValueChange = { onFontSizeChange(QuranOfflineRepository.clampQuranFontSize(it)) },
                        valueRange = 14f..46f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = GoldAccent,
                            activeTrackColor = GoldAccent,
                            inactiveTrackColor = if (isDark) Color(0xFF163D5C) else Color(0xFFE2E8F0)
                        )
                    )
                    IconButton(
                        onClick = {
                            onFontSizeChange(QuranOfflineRepository.clampQuranFontSize(fontSize + 2f))
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.ZoomIn, contentDescription = "Larger", tint = GoldAccent)
                    }
                }

                // Font Size Presets Chips
                val fontSizePresets = listOf(
                    Pair(18f, if (isArabic) "صغير (18)" else "Compact (18)"),
                    Pair(22f, if (isArabic) "عادي (22)" else "Normal (22)"),
                    Pair(26f, if (isArabic) "متوسط (26)" else "Medium (26)"),
                    Pair(32f, if (isArabic) "كبير (32)" else "Large (32)"),
                    Pair(38f, if (isArabic) "مكبر لضعاف البصر (38)" else "Extra Large (38)")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    fontSizePresets.forEach { (presetSize, label) ->
                        val isPresetActive = kotlin.math.abs(fontSize - presetSize) < 1.5f
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isPresetActive) GoldAccent.copy(alpha = 0.28f) else (if (isDark) Color(0xFF0B223C) else Color(0xFFF2F6FA)),
                            border = BorderStroke(if (isPresetActive) 1.5.dp else 1.dp, if (isPresetActive) GoldAccent else Color(0xFFCBD5E1).copy(alpha = 0.3f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onFontSizeChange(presetSize) }
                        ) {
                            Text(
                                text = label,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isPresetActive) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 9.sp,
                                    color = if (isPresetActive) (if (isDark) GoldAccentLight else Color(0xFF0E3A5C)) else Color.Gray
                                ),
                                modifier = Modifier.padding(vertical = 5.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = GoldAccent.copy(alpha = 0.25f))
                Spacer(modifier = Modifier.height(12.dp))

                // SECTION 3: Line Spacing (تباعد الأسطر وسهولة القراءة)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "تباعد أسطر القراءة (سهولة الوصول)" else "Reading Line Spacing (Accessibility)",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent,
                                fontSize = 12.sp
                            )
                        )
                    }
                    Text(
                        text = when {
                            lineSpacing <= 1.85f -> if (isArabic) "متقارب (1.8x)" else "Compact (1.8x)"
                            lineSpacing <= 2.25f -> if (isArabic) "معتدل (2.2x)" else "Normal (2.2x)"
                            lineSpacing <= 2.65f -> if (isArabic) "مريح (2.6x)" else "Relaxed (2.6x)"
                            else -> if (isArabic) "متباعد جداً (3.0x)" else "Spacious (3.0x)"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color.White else Color(0xFF0E3A5C),
                            fontSize = 11.5.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (lineSpacing > 1.6f) onLineSpacingChange((lineSpacing - 0.2f).coerceAtLeast(1.6f)) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Text("-", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = GoldAccent)
                    }
                    Slider(
                        value = lineSpacing,
                        onValueChange = onLineSpacingChange,
                        valueRange = 1.6f..3.2f,
                        steps = 7,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = GoldAccent,
                            activeTrackColor = GoldAccent,
                            inactiveTrackColor = if (isDark) Color(0xFF163D5C) else Color(0xFFE2E8F0)
                        )
                    )
                    IconButton(
                        onClick = { if (lineSpacing < 3.2f) onLineSpacingChange((lineSpacing + 0.2f).coerceAtMost(3.2f)) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Text("+", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = GoldAccent)
                    }
                }

                // Line Spacing Presets Chips
                val spacingPresets = listOf(
                    Pair(1.8f, if (isArabic) "متقارب (1.8x)" else "Compact"),
                    Pair(2.2f, if (isArabic) "قياسي (2.2x)" else "Standard"),
                    Pair(2.6f, if (isArabic) "مريح (2.6x)" else "Comfort"),
                    Pair(3.0f, if (isArabic) "متباعد لضعاف البصر (3.0x)" else "High Space")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    spacingPresets.forEach { (presetSpacing, label) ->
                        val isSpacingActive = kotlin.math.abs(lineSpacing - presetSpacing) < 0.15f
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSpacingActive) GoldAccent.copy(alpha = 0.28f) else (if (isDark) Color(0xFF0B223C) else Color(0xFFF2F6FA)),
                            border = BorderStroke(if (isSpacingActive) 1.5.dp else 1.dp, if (isSpacingActive) GoldAccent else Color(0xFFCBD5E1).copy(alpha = 0.3f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onLineSpacingChange(presetSpacing) }
                        ) {
                            Text(
                                text = label,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSpacingActive) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 9.sp,
                                    color = if (isSpacingActive) (if (isDark) GoldAccentLight else Color(0xFF0E3A5C)) else Color.Gray
                                ),
                                modifier = Modifier.padding(vertical = 5.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = GoldAccent.copy(alpha = 0.25f))
                Spacer(modifier = Modifier.height(12.dp))

                // SECTION 4: Quran Calligraphy Fonts
                Text(
                    text = if (isArabic) "نوع الخط القرآني ✒️" else "Quran Calligraphy ✒️",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent,
                        fontSize = 12.sp
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))

                val fontOptions = listOf(
                    Triple("uthmani", if (isArabic) "مصحف المدينة (عثماني)" else "Medina Hafs", UthmaniFontFamily),
                    Triple("amiri_quran", if (isArabic) "أميري القرآن" else "Amiri Quran", AmiriQuranFontFamily),
                    Triple("scheherazade", if (isArabic) "خط شهرزاد" else "Scheherazade", ScheherazadeFontFamily),
                    Triple("noto_naskh", if (isArabic) "النسخ القرآني" else "Noto Naskh", NotoNaskhFontFamily),
                    Triple("lateef", if (isArabic) "خط لطيف" else "Lateef", LateefFontFamily),
                    Triple("amiri", if (isArabic) "الأميري" else "Amiri", AmiriFontFamily)
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    fontOptions.chunked(3).forEach { rowFonts ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowFonts.forEach { (key, label, _) ->
                                val isFontSelected = selectedQuranFont == key
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isFontSelected) GoldAccent.copy(alpha = 0.28f) else (if (isDark) Color(0xFF0B223C) else Color(0xFFF2F6FA)),
                                    border = BorderStroke(
                                        if (isFontSelected) 1.5.dp else 1.dp,
                                        if (isFontSelected) GoldAccent else Color(0xFFCBD5E1).copy(alpha = 0.3f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectQuranFont(key) }
                                ) {
                                    Text(
                                        text = label,
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isFontSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 10.sp,
                                            color = if (isFontSelected) (if (isDark) GoldAccentLight else Color(0xFF0E3A5C)) else Color.Gray
                                        ),
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = GoldAccent.copy(alpha = 0.25f))
                Spacer(modifier = Modifier.height(12.dp))

                // SECTION 5: Eye Comfort Themes
                Text(
                    text = if (isArabic) "ألوان راحة العينين 🎨" else "Eye Comfort Themes 🎨",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent,
                        fontSize = 12.sp
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))

                val themeOptions = listOf(
                    Pair("dark", if (isArabic) "🌙 ليلي" else "Dark"),
                    Pair("sepia", if (isArabic) "📜 ورق المصحف" else "Sepia"),
                    Pair("cream", if (isArabic) "🕯️ كريمي دافئ" else "Cream"),
                    Pair("light", if (isArabic) "☀️ نهار نقي" else "Light")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    themeOptions.forEach { (themeKey, title) ->
                        val isThemeSelected = selectedReadingTheme == themeKey
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isThemeSelected) GoldAccent.copy(alpha = 0.28f) else (if (isDark) Color(0xFF0B223C) else Color(0xFFF2F6FA)),
                            border = BorderStroke(if (isThemeSelected) 1.5.dp else 1.dp, if (isThemeSelected) GoldAccent else Color(0xFFCBD5E1).copy(alpha = 0.3f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectReadingTheme(themeKey) }
                        ) {
                            Text(
                                text = title,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isThemeSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 10.sp,
                                    color = if (isThemeSelected) (if (isDark) GoldAccentLight else Color(0xFF0E3A5C)) else Color.Gray
                                ),
                                modifier = Modifier.padding(vertical = 7.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Done Button
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldAccent,
                        contentColor = Color(0xFF051324)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "تطبيق وحفظ إعدادات القراءة ✓" else "Apply & Save Preferences ✓",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
