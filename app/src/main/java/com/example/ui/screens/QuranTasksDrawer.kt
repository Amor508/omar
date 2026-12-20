package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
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
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.QuranAudioRepeatMode
import com.example.data.QuranOfflineRepository
import com.example.model.QuranReciter
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.ui.theme.LateefFontFamily
import com.example.ui.theme.NotoNaskhFontFamily
import com.example.ui.theme.ScheherazadeFontFamily
import com.example.ui.theme.UthmaniFontFamily

/**
 * Universal Quran Tasks & Settings Side Drawer
 */
@Composable
internal fun QuranTasksSideDrawer(
    isArabic: Boolean,
    isDark: Boolean,
    hasActiveSurah: Boolean,
    isContinuousTextMode: Boolean,
    onToggleMode: (Boolean) -> Unit,
    isPageByPageMode: Boolean = false,
    onTogglePageByPageMode: (Boolean) -> Unit = {},
    keepScreenOnEnabled: Boolean = true,
    onToggleKeepScreenOn: (Boolean) -> Unit = {},
    isWaqfHighlightEnabled: Boolean = true,
    onToggleWaqfHighlight: (Boolean) -> Unit = {},
    isHifzMaskEnabled: Boolean = false,
    onToggleHifzMask: (Boolean) -> Unit = {},
    fontSize: Float,
    onFontSizeChange: (Float) -> Unit,
    lineSpacing: Float,
    onLineSpacingChange: (Float) -> Unit,
    selectedQuranFont: String,
    onSelectQuranFont: (String) -> Unit,
    selectedReadingTheme: String,
    onSelectReadingTheme: (String) -> Unit,
    isNightMode: Boolean,
    onToggleNightMode: (Boolean) -> Unit,
    isAutoScroll: Boolean,
    onToggleAutoScroll: (Boolean) -> Unit,
    activeReciter: QuranReciter,
    onOpenReciterDialog: () -> Unit,
    repeatMode: QuranAudioRepeatMode,
    onCycleRepeatMode: () -> Unit,
    onDownloadFullQuran: () -> Unit,
    onOpenGlobalQuranSearch: () -> Unit = {},
    onOpenInSurahSearch: () -> Unit,
    onOpenJumpToAyah: () -> Unit,
    onOpenSurahTafseer: (() -> Unit)?,
    onOpenJuzIndex: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenDuaKhatm: () -> Unit,
    onCopySurah: (() -> Unit)?,
    onShareSurah: (() -> Unit)?,
    onClose: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxHeight()
            .width(320.dp),
        color = if (isDark) Color(0xFF07172A) else Color(0xFFF6FAFD),
        shadowElevation = 16.dp,
        shape = if (isArabic) RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp) else RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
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
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.2f))
                            .border(1.dp, GoldAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Widgets,
                            contentDescription = null,
                            tint = if (isDark) GoldAccentLight else Color(0xFF0E3A5C),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isArabic) "مهام وأدوات القرآن" else "Quran Hub & Tasks",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color.White else Color(0xFF0E3A5C),
                                fontSize = 16.sp
                            )
                        )
                        Text(
                            text = if (isArabic) "الخطوط العثمانية وأوضاع القراءة" else "Uthmani Fonts & Reading Themes",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF556E85),
                                fontSize = 11.sp
                            )
                        )
                    }
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color(0xFF103352) else Color(0xFFE4EFF7))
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
            HorizontalDivider(color = GoldAccent.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(12.dp))

            // SECTION 1: Reading vs Learning Mode
            Text(
                text = if (isArabic) "نمط العرض والتلاوة" else "Reading & Learning Modes",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent,
                    fontSize = 12.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Option 1: Reading Mode (Continuous Text)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isContinuousTextMode) {
                    if (isDark) Color(0xFF103F5B) else Color(0xFFE3F1F8)
                } else {
                    if (isDark) Color(0xFF0B2038) else Color(0xFFEEF5FA)
                },
                border = BorderStroke(
                    if (isContinuousTextMode) 2.dp else 1.dp,
                    if (isContinuousTextMode) GoldAccent else Color(0xFFCBD5E1).copy(alpha = 0.3f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onToggleMode(true) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = if (isContinuousTextMode) GoldAccent else Color(0xFF718096),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isArabic) "وضع القراءة 📖" else "Reading Mode 📖",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color.White else Color(0xFF0E3A5C)
                                )
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isArabic) "(آيات متلاصقة)" else "(Continuous)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = GoldAccent,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.5.sp
                                )
                            )
                        }
                        Text(
                            text = if (isArabic) "قراءة متصلة وسلسة مناسبة للختم والتدبر كالمصحف" else "Continuous text for seamless reading and completion",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                fontSize = 10.5.sp
                            )
                        )
                    }
                    if (isContinuousTextMode) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = GoldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Option 2: Learning Mode (Separated Verse Cards)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (!isContinuousTextMode) {
                    if (isDark) Color(0xFF103F5B) else Color(0xFFE3F1F8)
                } else {
                    if (isDark) Color(0xFF0B2038) else Color(0xFFEEF5FA)
                },
                border = BorderStroke(
                    if (!isContinuousTextMode) 2.dp else 1.dp,
                    if (!isContinuousTextMode) GoldAccent else Color(0xFFCBD5E1).copy(alpha = 0.3f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onToggleMode(false) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = if (!isContinuousTextMode) GoldAccent else Color(0xFF718096),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isArabic) "وضع التعلّم 🎓" else "Learning Mode 🎓",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color.White else Color(0xFF0E3A5C)
                                )
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isArabic) "(آيات متفرقة)" else "(Separated)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = GoldAccent,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.5.sp
                                )
                            )
                        }
                        Text(
                            text = if (isArabic) "بطاقة مستقلة لكل آية مع تشغيل وتكرار وتحديد للعلامة" else "Individual verse cards with audio, repeat, and marks",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                fontSize = 10.5.sp
                            )
                        )
                    }
                    if (!isContinuousTextMode) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = GoldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (isContinuousTextMode) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isDark) Color(0xFF0B2038) else Color(0xFFEEF5FA),
                    border = BorderStroke(1.dp, if (isPageByPageMode) GoldAccent else Color(0xFFCBD5E1).copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) "تصفح صفحة بصفحة (٦٠٤ صفحة) 📄" else "Page-by-Page Mushaf (604 Pages)",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color.White else Color(0xFF0E3A5C),
                                    fontSize = 12.sp
                                )
                            )
                            Text(
                                text = if (isArabic) "تقسيم النص على صفحات مصحف المدينة" else "Split text by authentic Medina pages",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                    fontSize = 10.sp
                                )
                            )
                        }
                        Switch(
                            checked = isPageByPageMode,
                            onCheckedChange = onTogglePageByPageMode,
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = GoldAccent)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isDark) Color(0xFF0B2038) else Color(0xFFEEF5FA),
                border = BorderStroke(1.dp, if (keepScreenOnEnabled) GoldAccent.copy(alpha = 0.55f) else Color(0xFFCBD5E1).copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "إبقاء الشاشة مضاءة أثناء القراءة ☀️" else "Keep Screen Awake ☀️",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color.White else Color(0xFF0E3A5C),
                                fontSize = 12.sp
                            )
                        )
                        Text(
                            text = if (isArabic) "منع انطفاء الشاشة تلقائياً عند التلاوة" else "Prevent screen timeout while reading",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                fontSize = 10.sp
                            )
                        )
                    }
                    Switch(
                        checked = keepScreenOnEnabled,
                        onCheckedChange = onToggleKeepScreenOn,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = GoldAccent)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Highlight Waqf marks toggle
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isDark) Color(0xFF0B2038) else Color(0xFFEEF5FA),
                border = BorderStroke(1.dp, if (isWaqfHighlightEnabled) GoldAccent.copy(alpha = 0.55f) else Color(0xFFCBD5E1).copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "تلوين علامات الوقف (ۖ ۗ ۚ) ✨" else "Highlight Stop Marks (ۖ ۗ ۚ) ✨",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color.White else Color(0xFF0E3A5C),
                                fontSize = 12.sp
                            )
                        )
                        Text(
                            text = if (isArabic) "تمييز علامات الوقف والابتداء بلون هادئ واضح" else "Soft distinct color for Quranic pause signs",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                fontSize = 10.sp
                            )
                        )
                    }
                    Switch(
                        checked = isWaqfHighlightEnabled,
                        onCheckedChange = onToggleWaqfHighlight,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = GoldAccent)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Hifz Memorization Test Mask toggle
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isDark) Color(0xFF0B2038) else Color(0xFFEEF5FA),
                border = BorderStroke(1.dp, if (isHifzMaskEnabled) GoldAccent else Color(0xFFCBD5E1).copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "وضع اختبار الحفظ والتسميع 🧠" else "Hifz Test Mask Mode 🧠",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color.White else Color(0xFF0E3A5C),
                                fontSize = 12.sp
                            )
                        )
                        Text(
                            text = if (isArabic) "إخفاء نص الآيات مؤقتاً واضغط على أي آية لكشفها" else "Hide verse text and tap any verse to reveal",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                fontSize = 10.sp
                            )
                        )
                    }
                    Switch(
                        checked = isHifzMaskEnabled,
                        onCheckedChange = onToggleHifzMask,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = GoldAccent)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = GoldAccent.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(12.dp))

            // SECTION 2: Authentic Fonts Selection
            Text(
                text = if (isArabic) "الخطوط القرآنية الأصيلة ✒️" else "Authentic Quran Calligraphy ✒️",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent,
                    fontSize = 12.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            val fontOptions = listOf(
                Triple("uthmani", if (isArabic) "الرسم العثماني (مصحف المدينة) ✨" else "Medina Mushaf Uthmani ✨", UthmaniFontFamily),
                Triple("amiri_quran", if (isArabic) "خط أميري القرآن" else "Amiri Quran Script", AmiriQuranFontFamily),
                Triple("scheherazade", if (isArabic) "خط شهرزاد SIL الجديد" else "SIL Scheherazade New", ScheherazadeFontFamily),
                Triple("noto_naskh", if (isArabic) "خط النسخ القرآني (Google Noto)" else "Noto Naskh Arabic", NotoNaskhFontFamily),
                Triple("lateef", if (isArabic) "خط لطيف القرآني (Lateef)" else "Lateef Arabic Script", LateefFontFamily),
                Triple("amiri", if (isArabic) "الخط الأميري الكلاسيكي" else "Amiri Classical Script", AmiriFontFamily)
            )

            fontOptions.forEach { (key, label, family) ->
                val isSelected = selectedQuranFont == key
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) GoldAccent.copy(alpha = 0.22f) else (if (isDark) Color(0xFF0B2038) else Color(0xFFEEF5FA)),
                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) GoldAccent else Color(0xFFCBD5E1).copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectQuranFont(key) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) (if (isDark) GoldAccentLight else Color(0xFF0E3A5C)) else (if (isDark) Color.White else Color(0xFF334155)),
                                    fontSize = 12.sp
                                )
                            )
                            Text(
                                text = QuranOfflineRepository.formatUthmaniForFont("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", key),
                                fontFamily = family,
                                fontSize = 16.sp,
                                letterSpacing = 0.sp,
                                color = if (isSelected) GoldAccent else (if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B))
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Active Font",
                                tint = GoldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = GoldAccent.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(12.dp))

            // SECTION 3: Reading Comfort Themes
            Text(
                text = if (isArabic) "ألوان القراءة وراحة العينين 🎨" else "Reading Comfort & Eye Care 🎨",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent,
                    fontSize = 12.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            val themes = listOf(
                Pair("dark", if (isArabic) "🌙 ليلي هادئ" else "Dark"),
                Pair("sepia", if (isArabic) "📜 ورق المصحف" else "Sepia"),
                Pair("cream", if (isArabic) "🕯️ دافئ كريمي" else "Cream"),
                Pair("light", if (isArabic) "☀️ نهار نقي" else "Light")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                themes.forEach { (themeKey, title) ->
                    val isThemeSelected = selectedReadingTheme == themeKey
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isThemeSelected) GoldAccent.copy(alpha = 0.28f) else (if (isDark) Color(0xFF0B2038) else Color(0xFFEEF5FA)),
                        border = BorderStroke(if (isThemeSelected) 1.5.dp else 1.dp, if (isThemeSelected) GoldAccent else Color(0xFFCBD5E1).copy(alpha = 0.3f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectReadingTheme(themeKey) }
                    ) {
                        Text(
                            text = title,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isThemeSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 10.5.sp,
                                color = if (isThemeSelected) (if (isDark) GoldAccentLight else Color(0xFF0E3A5C)) else (if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B))
                            ),
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = GoldAccent.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(12.dp))

            // SECTION 4: Font Size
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
                    onClick = { onFontSizeChange(QuranOfflineRepository.clampQuranFontSize(fontSize - 2f)) },
                    modifier = Modifier.size(36.dp)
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
                        inactiveTrackColor = if (isDark) Color(0xFF1B3B5C) else Color(0xFFE2E8F0)
                    )
                )
                IconButton(
                    onClick = { onFontSizeChange(QuranOfflineRepository.clampQuranFontSize(fontSize + 2f)) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Default.ZoomIn, contentDescription = "Larger", tint = GoldAccent)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // SECTION 4b: Line Spacing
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
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "تباعد أسطر القراءة" else "Reading Line Spacing",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent,
                            fontSize = 12.sp
                        )
                    )
                }
                Text(
                    text = when {
                        lineSpacing <= 1.85f -> if (isArabic) "متقارب (1.8x)" else "1.8x"
                        lineSpacing <= 2.25f -> if (isArabic) "معتدل (2.2x)" else "2.2x"
                        lineSpacing <= 2.65f -> if (isArabic) "مريح (2.6x)" else "2.6x"
                        else -> if (isArabic) "متباعد جداً (3.0x)" else "3.0x"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color.White else Color(0xFF0E3A5C),
                        fontSize = 11.sp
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
                    modifier = Modifier.size(32.dp)
                ) {
                    Text("-", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = GoldAccent)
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
                        inactiveTrackColor = if (isDark) Color(0xFF1B3B5C) else Color(0xFFE2E8F0)
                    )
                )
                IconButton(
                    onClick = { if (lineSpacing < 3.2f) onLineSpacingChange((lineSpacing + 0.2f).coerceAtMost(3.2f)) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Text("+", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = GoldAccent)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Auto-scroll Switch Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isArabic) "التمرير التلقائي مع القارئ 🔄" else "Auto-Scroll with Audio 🔄",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color.White else Color(0xFF0E3A5C)
                            )
                        )
                        Text(
                            text = if (isArabic) "متابعة الآيات تلقائياً أثناء التلاوة" else "Follow reciting verses automatically",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                fontSize = 10.sp
                            )
                        )
                    }
                }
                Switch(
                    checked = isAutoScroll,
                    onCheckedChange = onToggleAutoScroll,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = GoldAccent
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = GoldAccent.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(12.dp))

            // SECTION 5: Reciter & Repeat
            Text(
                text = if (isArabic) "التلاوة الصوتية والحفظ" else "Recitation & Memorization",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent,
                    fontSize = 12.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isDark) Color(0xFF0B2038) else Color(0xFFEEF5FA),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onOpenReciterDialog() }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Headphones,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isArabic) "القارئ الصوتي:" else "Reciter:",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                    fontSize = 10.5.sp
                                )
                            )
                            Text(
                                text = if (isArabic) activeReciter.nameAr else activeReciter.nameEn,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color.White else Color(0xFF0E3A5C)
                                )
                            )
                        }
                    }
                    Text(
                        text = if (isArabic) "تغيير 🔁" else "Change 🔁",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isDark) Color(0xFF0B2038) else Color(0xFFEEF5FA),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onCycleRepeatMode() }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when (repeatMode) {
                                QuranAudioRepeatMode.REPEAT_AYAH -> Icons.Default.RepeatOne
                                QuranAudioRepeatMode.REPEAT_SURAH -> Icons.Default.Repeat
                                else -> Icons.Default.Repeat
                            },
                            contentDescription = null,
                            tint = if (repeatMode != QuranAudioRepeatMode.OFF) GoldAccent else Color(0xFF718096),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isArabic) "نمط التكرار للحفظ:" else "Repeat Mode:",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                    fontSize = 10.5.sp
                                )
                            )
                            Text(
                                text = when (repeatMode) {
                                    QuranAudioRepeatMode.OFF -> if (isArabic) "تلاوة مستمرة (بدون تكرار)" else "Continuous"
                                    QuranAudioRepeatMode.REPEAT_AYAH -> if (isArabic) "تكرار الآية الحالية 🔂" else "Repeat Ayah 🔂"
                                    QuranAudioRepeatMode.REPEAT_SURAH -> if (isArabic) "تكرار السورة كاملة 🔁" else "Repeat Surah 🔁"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (repeatMode != QuranAudioRepeatMode.OFF) GoldAccent else (if (isDark) Color.White else Color(0xFF0E3A5C))
                                )
                            )
                        }
                    }
                    Text(
                        text = if (isArabic) "تبديل 🔀" else "Cycle 🔀",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onDownloadFullQuran,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Download, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isArabic) "التحميل المسبق للقرآن (١١٤ سورة)" else "Pre-download Full Quran (114)",
                    color = if (isDark) Color.White else Color(0xFF0E3A5C),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = GoldAccent.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(12.dp))

            // SECTION 6: Quick Navigation Shortcuts & Surah Tools
            Text(
                text = if (isArabic) "الانتقال السريع والأدعية 🕌" else "Quick Shortcuts & Duas 🕌",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent,
                    fontSize = 12.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onOpenGlobalQuranSearch,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isArabic) "البحث في آيات القرآن كله 🔍" else "Search All Quran Verses 🔍",
                    color = if (isDark) Color.White else Color(0xFF0E3A5C),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))

            if (hasActiveSurah) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenInSurahSearch,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isArabic) "بحث بالسورة" else "Search",
                            color = if (isDark) Color.White else Color(0xFF0E3A5C),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenJumpToAyah,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.SwapVert, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isArabic) "انتقال لآية" else "Jump Ayah",
                            color = if (isDark) Color.White else Color(0xFF0E3A5C),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        )
                    }
                }
                if (onOpenSurahTafseer != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = onOpenSurahTafseer,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF081C32),
                            contentColor = GoldAccentLight
                        ),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GoldAccent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Book, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isArabic) "تفسير السورة الكريمة 📖" else "Surah Tafseer 📖",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Juz shortcut
            Button(
                onClick = onOpenJuzIndex,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color(0xFF103352) else Color(0xFFE3F1F8),
                    contentColor = if (isDark) GoldAccentLight else Color(0xFF0E3A5C)
                ),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("📖", fontSize = 16.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isArabic) "فهرس الأجزاء (٣٠ جزء)" else "Quran 30 Ajzaa Index",
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Dua Khatm Al-Quran shortcut
            Button(
                onClick = onOpenDuaKhatm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color(0xFF1E2818) else Color(0xFFF7F3E6),
                    contentColor = if (isDark) GoldAccentLight else Color(0xFF5A4408)
                ),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("🤲", fontSize = 16.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isArabic) "دعاء ختم القرآن الكريم" else "Dua Khatm Al-Quran",
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Bookmarks shortcut button
            Button(
                onClick = onOpenBookmarks,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color(0xFF103352) else Color(0xFFE3F1F8),
                    contentColor = if (isDark) GoldAccentLight else Color(0xFF0E3A5C)
                ),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isArabic) "العلامات المرجعية المحفوظة 🔖" else "Saved Bookmarks 🔖",
                    fontWeight = FontWeight.Bold
                )
            }

            if (onCopySurah != null) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onCopySurah,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "نسخ نص السورة كاملاً 📋" else "Copy Full Surah 📋",
                        color = if (isDark) Color.White else Color(0xFF0E3A5C),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (onShareSurah != null) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onShareSurah,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "مشاركة السورة 📤" else "Share Surah 📤",
                        color = if (isDark) Color.White else Color(0xFF0E3A5C),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
