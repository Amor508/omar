package com.example.ui.components

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FormatLineSpacing
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.GoldAccent
import com.example.util.CardFont
import com.example.util.CardTheme
import com.example.util.DuaImageShareHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class LineSpacingOption(val labelAr: String, val labelEn: String, val scale: Float) {
    COMPACT("متقارب (مدمج)", "Compact", 0.88f),
    BALANCED("متوازن (مثالي)", "Balanced", 1.0f),
    RELAXED("مريح", "Relaxed", 1.12f)
}

private enum class FontSizeOption(val labelAr: String, val labelEn: String, val scale: Float) {
    SMALL("صغير", "Small", 0.88f),
    MEDIUM("متوسط", "Medium", 1.0f),
    LARGE("كبير", "Large", 1.14f)
}

@Composable
fun DuaCardShareDialog(
    title: String,
    arabicText: String,
    sourceOrVirtue: String = "",
    translation: String = "",
    isArabic: Boolean = true,
    initialTheme: CardTheme = CardTheme.MIDNIGHT_BLUE,
    initialFont: CardFont = CardFont.AMIRI_QURAN,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var selectedTheme by remember(initialTheme) { mutableStateOf(initialTheme) }
    var selectedFont by remember(initialFont) { mutableStateOf(initialFont) }
    var showBismillah by remember { mutableStateOf(true) }
    var showFrame by remember { mutableStateOf(true) }
    var showTranslation by remember { mutableStateOf(!isArabic && translation.isNotBlank()) }
    var fontScale by remember { mutableFloatStateOf(FontSizeOption.MEDIUM.scale) }
    var lineSpacingScale by remember { mutableFloatStateOf(LineSpacingOption.BALANCED.scale) }

    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isGenerating by remember { mutableStateOf(true) }

    val effectiveTranslation = if (showTranslation) translation else ""

    // Re-render live preview when any customization option changes
    LaunchedEffect(
        selectedTheme,
        selectedFont,
        showBismillah,
        showFrame,
        showTranslation,
        fontScale,
        lineSpacingScale
    ) {
        isGenerating = true
        withContext(Dispatchers.Default) {
            val bmp = DuaImageShareHelper.generateDuaCardBitmap(
                context = context,
                title = title,
                arabicText = arabicText,
                sourceOrVirtue = sourceOrVirtue,
                translation = effectiveTranslation,
                theme = selectedTheme,
                font = selectedFont,
                showBismillah = showBismillah,
                showFrame = showFrame,
                fontScale = fontScale,
                lineSpacingScale = lineSpacingScale
            )
            withContext(Dispatchers.Main) {
                previewBitmap = bmp
                isGenerating = false
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.93f)
                .clip(RoundedCornerShape(26.dp))
                .border(BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.5f)), RoundedCornerShape(26.dp)),
            color = Color(0xFF07140F),
            shadowElevation = 24.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // 1. Header with Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.White.copy(alpha = 0.08f), CircleShape)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White.copy(alpha = 0.8f))
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isArabic) "لوحة مشاركة الحديث والذكر" else "Islamic Hadith & Dua Studio",
                            color = GoldAccent,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isArabic) "تنسيق مترابط للحديث داخل لوحة مذهّبة فاخرة" else "Customize theme, font & line spacing",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 11.sp
                        )
                    }

                    Box(modifier = Modifier.size(36.dp))
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Scrollable content area
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 2. LIVE CARD PREVIEW CONTAINER
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 270.dp, max = 330.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.Black.copy(alpha = 0.45f))
                            .border(BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f)), RoundedCornerShape(18.dp))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        previewBitmap?.let { bmp ->
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Live Card Preview",
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(12.dp))
                                    .shadow(12.dp, RoundedCornerShape(12.dp))
                            )
                        }

                        if (isGenerating) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.4f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = GoldAccent, strokeWidth = 3.dp, modifier = Modifier.size(36.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 3. THEME SELECTION SECTION
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.FormatPaint, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "ثيم اللوحة الفاخرة:" else "Luxury Card Themes:",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CardTheme.values().forEach { theme ->
                            val isSelected = selectedTheme == theme
                            val gradientBrush = Brush.verticalGradient(
                                colors = listOf(Color(theme.bgColors[1]), Color(theme.bgColors[2]), Color(theme.bgColors[0]))
                            )
                            val labelColor = when {
                                theme.isLightTheme -> Color(0xFF14261D)
                                isSelected -> GoldAccent
                                else -> Color.White
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(gradientBrush)
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) GoldAccent else Color.White.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedTheme = theme }
                                    .padding(horizontal = 13.dp, vertical = 8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(13.dp)
                                            .background(Color(theme.goldColor), CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isArabic) theme.titleAr else theme.titleEn,
                                        color = labelColor,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                    if (isSelected) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = null,
                                            tint = if (theme.isLightTheme) Color(0xFF9A7117) else GoldAccent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 4. TYPOGRAPHY / FONT SELECTION SECTION
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.FormatSize, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "نوع الخط العربي:" else "Arabic Typography:",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CardFont.values().forEach { font ->
                            val isSelected = selectedFont == font
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedFont = font },
                                label = {
                                    Text(
                                        font.titleAr,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldAccent.copy(alpha = 0.25f),
                                    selectedLabelColor = GoldAccent,
                                    containerColor = Color.White.copy(alpha = 0.05f),
                                    labelColor = Color.White.copy(alpha = 0.85f)
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = Color.White.copy(alpha = 0.2f),
                                    selectedBorderColor = GoldAccent,
                                    borderWidth = 1.dp,
                                    selectedBorderWidth = 1.5.dp
                                ),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 5. LINE SPACING & FONT SIZE CONTROLS (تنسيق عبارات الحديث)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.FormatLineSpacing, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "تباعد عبارات الحديث وحجم الخط:" else "Line Spacing & Font Size:",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LineSpacingOption.values().forEach { option ->
                            val isSelected = lineSpacingScale == option.scale
                            FilterChip(
                                selected = isSelected,
                                onClick = { lineSpacingScale = option.scale },
                                label = {
                                    Text(
                                        text = if (isArabic) "أسطر: ${option.labelAr}" else "Lines: ${option.labelEn}",
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldAccent.copy(alpha = 0.22f),
                                    selectedLabelColor = GoldAccent,
                                    containerColor = Color.White.copy(alpha = 0.05f),
                                    labelColor = Color.White.copy(alpha = 0.8f)
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = Color.White.copy(alpha = 0.15f),
                                    selectedBorderColor = GoldAccent
                                ),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }

                        FontSizeOption.values().forEach { sizeOption ->
                            val isSelected = fontScale == sizeOption.scale
                            FilterChip(
                                selected = isSelected,
                                onClick = { fontScale = sizeOption.scale },
                                label = {
                                    Text(
                                        text = if (isArabic) "خط: ${sizeOption.labelAr}" else "Size: ${sizeOption.labelEn}",
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldAccent.copy(alpha = 0.22f),
                                    selectedLabelColor = GoldAccent,
                                    containerColor = Color.White.copy(alpha = 0.05f),
                                    labelColor = Color.White.copy(alpha = 0.8f)
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = Color.White.copy(alpha = 0.15f),
                                    selectedBorderColor = GoldAccent
                                ),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 6. DECORATION TOGGLES
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = showBismillah,
                            onClick = { showBismillah = !showBismillah },
                            label = { Text(if (isArabic) "البسملة الشريفة" else "Bismillah Header", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldAccent.copy(alpha = 0.2f),
                                selectedLabelColor = GoldAccent,
                                containerColor = Color.White.copy(alpha = 0.05f),
                                labelColor = Color.White.copy(alpha = 0.7f)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = showBismillah,
                                borderColor = Color.White.copy(alpha = 0.15f),
                                selectedBorderColor = GoldAccent
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )

                        FilterChip(
                            selected = showFrame,
                            onClick = { showFrame = !showFrame },
                            label = { Text(if (isArabic) "الإطار والزخرفة" else "Islamic Frame", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldAccent.copy(alpha = 0.2f),
                                selectedLabelColor = GoldAccent,
                                containerColor = Color.White.copy(alpha = 0.05f),
                                labelColor = Color.White.copy(alpha = 0.7f)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = showFrame,
                                borderColor = Color.White.copy(alpha = 0.15f),
                                selectedBorderColor = GoldAccent
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )

                        if (translation.isNotBlank()) {
                            FilterChip(
                                selected = showTranslation,
                                onClick = { showTranslation = !showTranslation },
                                label = { Text(if (isArabic) "الترجمة الإنجليزية" else "English Translation", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldAccent.copy(alpha = 0.2f),
                                    selectedLabelColor = GoldAccent,
                                    containerColor = Color.White.copy(alpha = 0.05f),
                                    labelColor = Color.White.copy(alpha = 0.7f)
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = showTranslation,
                                    borderColor = Color.White.copy(alpha = 0.15f),
                                    selectedBorderColor = GoldAccent
                                ),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 7. ACTION BUTTONS (Share, Save to Gallery, Copy text)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // PRIMARY SHARE IMAGE BUTTON
                        Button(
                            onClick = {
                                DuaImageShareHelper.shareDuaAsImage(
                                    context = context,
                                    title = title,
                                    arabicText = arabicText,
                                    sourceOrVirtue = sourceOrVirtue,
                                    translation = effectiveTranslation,
                                    theme = selectedTheme,
                                    font = selectedFont,
                                    showBismillah = showBismillah,
                                    showFrame = showFrame,
                                    fontScale = fontScale,
                                    lineSpacingScale = lineSpacingScale
                                )
                                onDismiss()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldAccent,
                                contentColor = Color(0xFF061529)
                            )
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) "مشاركة الصورة بدقة عالية" else "Share HD Card",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        // SAVE TO GALLERY BUTTON
                        OutlinedButton(
                            onClick = {
                                previewBitmap?.let { bmp ->
                                    val saved = DuaImageShareHelper.saveDuaCardToGallery(context, bmp)
                                    if (saved) {
                                        Toast.makeText(
                                            context,
                                            if (isArabic) "تم حفظ البطاقة بنجاح في ألبوم الصور! 🖼️" else "Card saved to Pictures! 🖼️",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            if (isArabic) "تعذر حفظ الصورة" else "Failed to save image",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(0.7f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = GoldAccent
                            )
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isArabic) "حفظ بالمعرض" else "Save",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    // Quick Copy as Plain Text
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (isArabic) "📋 نسخ النص فقط للحافظة" else "📋 Copy Plain Text",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 11.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    clipboardManager.setText(AnnotatedString("«$arabicText»\n\n$sourceOrVirtue\n— مُؤَذِّنُ عُمَرْ للمواقيت والقرآن 🕌"))
                                    Toast.makeText(
                                        context,
                                        if (isArabic) "تم نسخ النص إلى الحافظة" else "Copied to clipboard",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
