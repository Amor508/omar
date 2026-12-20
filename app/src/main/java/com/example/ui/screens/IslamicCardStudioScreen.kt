package com.example.ui.screens

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.FontRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.ui.components.UnifiedScreenHeader
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.HapticHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.sin

private data class QuotePreset(
    val id: String,
    val category: String,
    val titleAr: String,
    val textAr: String,
    val sourceAr: String,
    val badgeAr: String
)

private data class CardThemeSpec(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val bgStart: Color,
    val bgMid: Color,
    val bgEnd: Color,
    val accent: Color,
    val textColor: Color,
    val subtextColor: Color
)

private data class CardFontSpec(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    @FontRes val fontRes: Int
)

private enum class CardFrameStyle(val titleAr: String, val titleEn: String) {
    ROYAL_DOUBLE("إطار ذهبي مزدوج", "Royal Double"),
    MIHRAB_ARCH("قوس محراب", "Mihrab Arch"),
    MINIMAL_HALO("هالة عصرية", "Minimal Halo")
}

private enum class CardAspect(val titleAr: String, val titleEn: String, val ratio: Float, val exportWidth: Int, val exportHeight: Int) {
    SQUARE("مربع 1:1", "Square 1:1", 1f, 1080, 1080),
    STORY("ستوري 9:16", "Story 9:16", 9f / 14.5f, 1080, 1920)
}

private val STUDIO_THEMES = listOf(
    CardThemeSpec(
        id = "emerald_nabawi",
        nameAr = "زمرد النبوي",
        nameEn = "Nabawi Emerald",
        bgStart = Color(0xFF041D14),
        bgMid = Color(0xFF0A3828),
        bgEnd = Color(0xFF052017),
        accent = Color(0xFFD4AF37),
        textColor = Color(0xFFFDFBF4),
        subtextColor = Color(0xFFE7D18B)
    ),
    CardThemeSpec(
        id = "kiswah_gold",
        nameAr = "كسوة الكعبة",
        nameEn = "Kaaba Kiswah",
        bgStart = Color(0xFF090A0D),
        bgMid = Color(0xFF171920),
        bgEnd = Color(0xFF0B0C10),
        accent = Color(0xFFE6C15A),
        textColor = Color(0xFFFFFFFF),
        subtextColor = Color(0xFFEBD288)
    ),
    CardThemeSpec(
        id = "madinah_night",
        nameAr = "ليل المدينة",
        nameEn = "Madinah Night",
        bgStart = Color(0xFF081426),
        bgMid = Color(0xFF102A49),
        bgEnd = Color(0xFF071324),
        accent = Color(0xFF7DD3FC),
        textColor = Color(0xFFF8FAFC),
        subtextColor = Color(0xFFBAE6FD)
    ),
    CardThemeSpec(
        id = "mushaf_parchment",
        nameAr = "رقّ المصحف",
        nameEn = "Mushaf Parchment",
        bgStart = Color(0xFFF7EFE0),
        bgMid = Color(0xFFEDE0C6),
        bgEnd = Color(0xFFF3E7D1),
        accent = Color(0xFF8C641D),
        textColor = Color(0xFF1A3026),
        subtextColor = Color(0xFF6B4F1A)
    ),
    CardThemeSpec(
        id = "haramain_fajr",
        nameAr = "فجر الحرمين",
        nameEn = "Haramain Fajr",
        bgStart = Color(0xFF21122E),
        bgMid = Color(0xFF3E1F47),
        bgEnd = Color(0xFF1A1026),
        accent = Color(0xFFF6C26B),
        textColor = Color(0xFFFFF8EE),
        subtextColor = Color(0xFFFBD89D)
    ),
    CardThemeSpec(
        id = "ivory_teal",
        nameAr = "عاج الرخام",
        nameEn = "Ivory Teal",
        bgStart = Color(0xFFF5FAF8),
        bgMid = Color(0xFFE3F2EC),
        bgEnd = Color(0xFFEEF7F4),
        accent = Color(0xFF0F634B),
        textColor = Color(0xFF0C2E24),
        subtextColor = Color(0xFF1F6F58)
    )
)

private val STUDIO_FONTS = listOf(
    CardFontSpec("amiri_quran", "خط المصحف (أميري)", "Amiri Quran", R.font.amiri_quran),
    CardFontSpec("scheherazade", "نسخ شهرزاد", "Scheherazade", R.font.scheherazade_new),
    CardFontSpec("amiri", "أميري كلاسيكي", "Amiri Classic", R.font.amiri),
    CardFontSpec("cairo", "القاهرة العصري", "Cairo Modern", R.font.cairo),
    CardFontSpec("tajawal", "تجوال أنيق", "Tajawal Clean", R.font.tajawal)
)

private val QUOTE_PRESETS = listOf(
    QuotePreset(
        id = "q1",
        category = "quran",
        titleAr = "الطمأنينة بالذكر",
        textAr = "﴿ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ ﴾",
        sourceAr = "سورة الرعد • آية ٢٨",
        badgeAr = "آية كريمة"
    ),
    QuotePreset(
        id = "q2",
        category = "quran",
        titleAr = "مع العسر يسراً",
        textAr = "﴿ فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا ﴾",
        sourceAr = "سورة الشرح • آية ٥–٦",
        badgeAr = "آية كريمة"
    ),
    QuotePreset(
        id = "q3",
        category = "quran",
        titleAr = "استجابة الدعاء",
        textAr = "﴿ وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ أُجِيبُ دَعْوَةَ الدَّاعِ إِذَا دَعَانِ ﴾",
        sourceAr = "سورة البقرة • آية ١٨٦",
        badgeAr = "آية كريمة"
    ),
    QuotePreset(
        id = "q4",
        category = "quran",
        titleAr = "لا تقنطوا من رحمة الله",
        textAr = "﴿ قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ﴾",
        sourceAr = "سورة الزمر • آية ٥٣",
        badgeAr = "آية كريمة"
    ),
    QuotePreset(
        id = "q5",
        category = "quran",
        titleAr = "التوكل والرزق",
        textAr = "﴿ وَمَن يَتَّقِ اللَّهَ يَجْعَل لَّهُ مَخْرَجًا ۝ وَيَرْزُقْهُ مِنْ حَيْثُ لَا يَحْتَسِبُ ﴾",
        sourceAr = "سورة الطلاق • آية ٢–٣",
        badgeAr = "آية كريمة"
    ),
    QuotePreset(
        id = "h1",
        category = "hadith",
        titleAr = "خيركم من تعلم القرآن",
        textAr = "« خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ »",
        sourceAr = "رواه البخاري",
        badgeAr = "حديث شريف"
    ),
    QuotePreset(
        id = "h2",
        category = "hadith",
        titleAr = "أحب الأعمال إلى الله",
        textAr = "« أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ »",
        sourceAr = "متفق عليه",
        badgeAr = "حديث شريف"
    ),
    QuotePreset(
        id = "h3",
        category = "hadith",
        titleAr = "من صلى عليّ صلاة",
        textAr = "« مَنْ صَلَّى عَلَيَّ صَلَاةً صَلَّى اللَّهُ عَلَيْهِ بِهَا عَشْرًا »",
        sourceAr = "رواه مسلم",
        badgeAr = "حديث شريف"
    ),
    QuotePreset(
        id = "h4",
        category = "hadith",
        titleAr = "كلمتان خفيفتان",
        textAr = "« كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَٰنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ »",
        sourceAr = "متفق عليه",
        badgeAr = "حديث شريف"
    ),
    QuotePreset(
        id = "d1",
        category = "azkar",
        titleAr = "دعاء جوامع الخير",
        textAr = "اللَّهُمَّ آتِنَا فِي الدُّنْيَا حَسَنَةً، وَفِي الآخِرَةِ حَسَنَةً، وَقِنَا عَذَابَ النَّارِ.",
        sourceAr = "من جوامع الدعاء النبوي",
        badgeAr = "دعاء مأثور"
    ),
    QuotePreset(
        id = "d2",
        category = "azkar",
        titleAr = "دعاء الصباح والرضا",
        textAr = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ ﷺ نَبِيًّا وَرَسُولًا.",
        sourceAr = "أذكار الصباح والمساء",
        badgeAr = "ذكر يومي"
    ),
    QuotePreset(
        id = "d3",
        category = "azkar",
        titleAr = "دعاء تفريج الكرب",
        textAr = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ وَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ.",
        sourceAr = "رواه النسائي والحاكم",
        badgeAr = "دعاء مأثور"
    ),
    QuotePreset(
        id = "d4",
        category = "azkar",
        titleAr = "سيد الاستغفار",
        textAr = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي.",
        sourceAr = "سيد الاستغفار • صحيح البخاري",
        badgeAr = "ذكر يومي"
    )
)

@Composable
fun IslamicCardStudioScreen(
    settings: AppSettings,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isArabic = settings.language == AppLanguage.ARABIC
    val isDark = settings.isDarkTheme

    var selectedCategory by remember { mutableStateOf("quran") } // quran, hadith, azkar, custom
    var cardText by remember { mutableStateOf(QUOTE_PRESETS.first().textAr) }
    var cardSource by remember { mutableStateOf(QUOTE_PRESETS.first().sourceAr) }
    var cardBadge by remember { mutableStateOf(QUOTE_PRESETS.first().badgeAr) }
    var selectedThemeIndex by remember { mutableIntStateOf(0) }
    var selectedFontIndex by remember { mutableIntStateOf(0) }
    var selectedFrame by remember { mutableStateOf(CardFrameStyle.ROYAL_DOUBLE) }
    var selectedAspect by remember { mutableStateOf(CardAspect.SQUARE) }
    var fontScale by remember { mutableFloatStateOf(1.0f) }
    var showWatermark by remember { mutableStateOf(true) }
    var isExporting by remember { mutableStateOf(false) }

    val activeTheme = STUDIO_THEMES[selectedThemeIndex]
    val activeFont = STUDIO_FONTS[selectedFontIndex]
    val previewFontFamily = remember(activeFont.fontRes) { FontFamily(Font(activeFont.fontRes)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        UnifiedScreenHeader(
            title = if (isArabic) "استوديو البطاقات الإسلامية" else "Islamic Card Studio",
            subtitle = if (isArabic) "صمّم وشارك بطاقات الآيات والأذكار بجودة فائقة" else "Design & share Ayah and Azkar quote cards",
            isArabic = isArabic,
            isDark = isDark,
            leadingIcon = Icons.Default.AutoAwesome,
            onBack = onBack,
            backTestTag = "card_studio_back_button"
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Live Card Preview Stage
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    val maxPreviewWidth = if (selectedAspect == CardAspect.SQUARE) 350.dp else 255.dp
                    Card(
                        modifier = Modifier
                            .widthIn(max = maxPreviewWidth)
                            .fillMaxWidth()
                            .aspectRatio(selectedAspect.ratio),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                        border = BorderStroke(1.dp, activeTheme.accent.copy(alpha = 0.45f))
                    ) {
                        IslamicCardLivePreview(
                            text = cardText.ifBlank { if (isArabic) "اكتب آية أو ذكراً هنا..." else "Enter an Ayah or Dhikr..." },
                            source = cardSource,
                            badge = cardBadge,
                            theme = activeTheme,
                            fontFamily = previewFontFamily,
                            frameStyle = selectedFrame,
                            fontScale = fontScale,
                            showWatermark = showWatermark,
                            isStory = selectedAspect == CardAspect.STORY
                        )
                    }
                }
            }

            // 2. Primary Action Bar: Share + Save to Gallery
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (isExporting) return@Button
                            HapticHelper.vibrateTick(context)
                            isExporting = true
                            scope.launch {
                                val ok = exportAndShareCard(
                                    context = context,
                                    text = cardText,
                                    source = cardSource,
                                    badge = cardBadge,
                                    theme = activeTheme,
                                    fontRes = activeFont.fontRes,
                                    frameStyle = selectedFrame,
                                    aspect = selectedAspect,
                                    fontScale = fontScale,
                                    showWatermark = showWatermark
                                )
                                isExporting = false
                                if (!ok) {
                                    Toast.makeText(
                                        context,
                                        if (isArabic) "تعذّر تجهيز البطاقة للمشاركة" else "Could not share card",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        enabled = !isExporting && cardText.isNotBlank(),
                        modifier = Modifier
                            .weight(1.15f)
                            .height(50.dp)
                            .testTag("share_card_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF10426B),
                            contentColor = Color.White
                        )
                    ) {
                        if (isExporting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = GoldAccentLight,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isArabic) "مشاركة كصورة" else "Share Card",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            if (isExporting) return@OutlinedButton
                            HapticHelper.vibrateTick(context)
                            isExporting = true
                            scope.launch {
                                val saved = saveCardToGallery(
                                    context = context,
                                    text = cardText,
                                    source = cardSource,
                                    badge = cardBadge,
                                    theme = activeTheme,
                                    fontRes = activeFont.fontRes,
                                    frameStyle = selectedFrame,
                                    aspect = selectedAspect,
                                    fontScale = fontScale,
                                    showWatermark = showWatermark
                                )
                                isExporting = false
                                Toast.makeText(
                                    context,
                                    if (saved) {
                                        if (isArabic) "تم حفظ البطاقة في معرض الصور بنجاح ✓" else "Saved to Photos gallery ✓"
                                    } else {
                                        if (isArabic) "تعذّر حفظ البطاقة" else "Failed to save image"
                                    },
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
                        enabled = !isExporting && cardText.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("save_card_gallery_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.2.dp, GoldAccent)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "حفظ بالمعرض" else "Save",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // 3. Content Source Picker (Quran / Hadith / Azkar / Custom)
            item {
                StudioSectionCard(
                    title = if (isArabic) "اختر النص أو اكتب نصك الخاص" else "Choose Quote or Write Custom",
                    icon = Icons.Default.Edit,
                    isDark = isDark
                ) {
                    val cats = listOf(
                        "quran" to (if (isArabic) "آيات قرآنية" else "Quran"),
                        "hadith" to (if (isArabic) "أحاديث نبوية" else "Hadith"),
                        "azkar" to (if (isArabic) "أذكار وأدعية" else "Azkar"),
                        "custom" to (if (isArabic) "نص مخصص" else "Custom")
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        cats.forEach { (catId, label) ->
                            val selected = selectedCategory == catId
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    HapticHelper.vibrateTick(context)
                                    selectedCategory = catId
                                },
                                label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF10426B),
                                    selectedLabelColor = GoldAccentLight
                                ),
                                modifier = Modifier.testTag("studio_cat_$catId")
                            )
                        }
                    }

                    if (selectedCategory == "custom") {
                        OutlinedTextField(
                            value = cardText,
                            onValueChange = { cardText = it },
                            label = { Text(if (isArabic) "نص الآية أو الذكر أو الدعاء" else "Quote Text") },
                            minLines = 3,
                            maxLines = 5,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("studio_custom_text_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldAccent,
                                focusedLabelColor = GoldAccent
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = cardSource,
                                onValueChange = { cardSource = it },
                                label = { Text(if (isArabic) "المصدر / السورة" else "Source") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldAccent)
                            )
                            OutlinedTextField(
                                value = cardBadge,
                                onValueChange = { cardBadge = it },
                                label = { Text(if (isArabic) "الشارة العليا" else "Badge") },
                                singleLine = true,
                                modifier = Modifier.weight(0.8f),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldAccent)
                            )
                        }
                    } else {
                        val presets = remember(selectedCategory) {
                            QUOTE_PRESETS.filter { it.category == selectedCategory }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            presets.forEach { preset ->
                                val isCurrent = cardText == preset.textAr
                                Surface(
                                    onClick = {
                                        HapticHelper.vibrateTick(context)
                                        cardText = preset.textAr
                                        cardSource = preset.sourceAr
                                        cardBadge = preset.badgeAr
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isCurrent) GoldAccent.copy(alpha = 0.22f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(
                                        width = if (isCurrent) 1.4.dp else 0.8.dp,
                                        color = if (isCurrent) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                    ),
                                    modifier = Modifier.width(175.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = preset.titleAr,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = if (isCurrent) GoldAccent else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = preset.textAr,
                                            fontSize = 11.5.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Themes & Aspect Ratio
            item {
                StudioSectionCard(
                    title = if (isArabic) "الألوان والمقاس والإطار" else "Theme, Format & Frame",
                    icon = Icons.Default.Palette,
                    isDark = isDark
                ) {
                    // Theme swatches
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        STUDIO_THEMES.forEachIndexed { idx, theme ->
                            val isSelected = selectedThemeIndex == idx
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        HapticHelper.vibrateTick(context)
                                        selectedThemeIndex = idx
                                    }
                                    .padding(4.dp)
                                    .testTag("studio_theme_${theme.id}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(theme.bgStart, theme.bgMid, theme.bgEnd)))
                                        .border(
                                            width = if (isSelected) 2.5.dp else 1.2.dp,
                                            color = if (isSelected) GoldAccent else theme.accent.copy(alpha = 0.6f),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = theme.accent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(theme.accent)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isArabic) theme.nameAr else theme.nameEn,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Aspect Ratio + Frame Style
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CardAspect.entries.forEach { aspect ->
                            val selected = selectedAspect == aspect
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    HapticHelper.vibrateTick(context)
                                    selectedAspect = aspect
                                },
                                label = { Text(if (isArabic) aspect.titleAr else aspect.titleEn) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("studio_aspect_${aspect.name.lowercase()}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldAccent,
                                    selectedLabelColor = Color(0xFF061529)
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CardFrameStyle.entries.forEach { frame ->
                            val selected = selectedFrame == frame
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    HapticHelper.vibrateTick(context)
                                    selectedFrame = frame
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Style, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text(if (isArabic) frame.titleAr else frame.titleEn, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF10426B),
                                    selectedLabelColor = GoldAccentLight,
                                    selectedLeadingIconColor = GoldAccentLight
                                )
                            )
                        }
                    }
                }
            }

            // 5. Typography & Watermark
            item {
                StudioSectionCard(
                    title = if (isArabic) "الخط العربي وحجم النص" else "Arabic Font & Size",
                    icon = Icons.Default.FormatSize,
                    isDark = isDark
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        STUDIO_FONTS.forEachIndexed { idx, fontSpec ->
                            val selected = selectedFontIndex == idx
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    HapticHelper.vibrateTick(context)
                                    selectedFontIndex = idx
                                },
                                label = { Text(if (isArabic) fontSpec.nameAr else fontSpec.nameEn, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF10426B),
                                    selectedLabelColor = GoldAccentLight
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isArabic) "حجم الخط" else "Size",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Slider(
                            value = fontScale,
                            onValueChange = { fontScale = it },
                            valueRange = 0.78f..1.32f,
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = GoldAccent,
                                activeTrackColor = GoldAccent
                            )
                        )
                        Text(
                            text = "${(fontScale * 100).toInt()}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "إظهار توقيع تطبيق مؤذن عمر أسفل البطاقة" else "Show Muezzin Omar signature",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = showWatermark,
                            onCheckedChange = { showWatermark = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = GoldAccent
                            )
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StudioSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isDark: Boolean,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF10241D) else Color.White
        ),
        border = BorderStroke(0.9.dp, GoldAccent.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            content()
        }
    }
}

@Composable
private fun IslamicCardLivePreview(
    text: String,
    source: String,
    badge: String,
    theme: CardThemeSpec,
    fontFamily: FontFamily,
    frameStyle: CardFrameStyle,
    fontScale: Float,
    showWatermark: Boolean,
    isStory: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(theme.bgStart, theme.bgMid, theme.bgEnd)
                )
            )
    ) {
        // Geometric Islamic background star glow & decorative frame
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            // Ambient radial illumination behind text
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(theme.accent.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(cx, cy)
            )

            // Subtle 8-point geometric Islamic star watermark in center
            val starRadius = w * 0.30f
            val starPath = androidx.compose.ui.graphics.Path()
            for (i in 0 until 16) {
                val r = if (i % 2 == 0) starRadius else starRadius * 0.56f
                val angle = Math.toRadians(i * 22.5 - 90.0)
                val px = cx + (r * cos(angle)).toFloat()
                val py = cy + (r * sin(angle)).toFloat()
                if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
            }
            starPath.close()
            drawPath(
                path = starPath,
                color = theme.accent.copy(alpha = 0.08f),
                style = Stroke(width = 1.6.dp.toPx())
            )

            // Selected decorative frame
            val pad = w * 0.055f
            when (frameStyle) {
                CardFrameStyle.ROYAL_DOUBLE -> {
                    drawRoundRect(
                        color = theme.accent.copy(alpha = 0.68f),
                        topLeft = Offset(pad, pad),
                        size = Size(w - pad * 2, h - pad * 2),
                        cornerRadius = CornerRadius(18.dp.toPx()),
                        style = Stroke(width = 1.8.dp.toPx())
                    )
                    val inner = pad + 6.dp.toPx()
                    drawRoundRect(
                        color = theme.accent.copy(alpha = 0.34f),
                        topLeft = Offset(inner, inner),
                        size = Size(w - inner * 2, h - inner * 2),
                        cornerRadius = CornerRadius(14.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    // Corner gold diamonds
                    val corners = listOf(
                        Offset(pad + 12.dp.toPx(), pad + 12.dp.toPx()),
                        Offset(w - pad - 12.dp.toPx(), pad + 12.dp.toPx()),
                        Offset(pad + 12.dp.toPx(), h - pad - 12.dp.toPx()),
                        Offset(w - pad - 12.dp.toPx(), h - pad - 12.dp.toPx())
                    )
                    corners.forEach { c ->
                        drawCircle(color = theme.accent.copy(alpha = 0.7f), radius = 3.dp.toPx(), center = c)
                    }
                }
                CardFrameStyle.MIHRAB_ARCH -> {
                    val archPath = androidx.compose.ui.graphics.Path().apply {
                        val left = pad
                        val right = w - pad
                        val bottom = h - pad
                        val archSpringY = pad + (h * 0.22f)
                        moveTo(left, bottom)
                        lineTo(left, archSpringY)
                        quadraticTo(left, pad + 12.dp.toPx(), cx, pad)
                        quadraticTo(right, pad + 12.dp.toPx(), right, archSpringY)
                        lineTo(right, bottom)
                        close()
                    }
                    drawPath(
                        path = archPath,
                        color = theme.accent.copy(alpha = 0.72f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
                CardFrameStyle.MINIMAL_HALO -> {
                    drawLine(
                        color = theme.accent.copy(alpha = 0.6f),
                        start = Offset(w * 0.28f, pad + 14.dp.toPx()),
                        end = Offset(w * 0.72f, pad + 14.dp.toPx()),
                        strokeWidth = 1.6.dp.toPx()
                    )
                    drawLine(
                        color = theme.accent.copy(alpha = 0.6f),
                        start = Offset(w * 0.28f, h - pad - 14.dp.toPx()),
                        end = Offset(w * 0.72f, h - pad - 14.dp.toPx()),
                        strokeWidth = 1.6.dp.toPx()
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = if (isStory) 42.dp else 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top decorative badge
            if (badge.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = theme.accent.copy(alpha = 0.16f),
                    border = BorderStroke(0.9.dp, theme.accent.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "✦  $badge  ✦",
                        color = theme.subtextColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Main calligraphic quote text
            val baseSp = when {
                text.length > 130 -> 16f
                text.length > 85 -> 19f
                else -> 22.5f
            }
            Text(
                text = text,
                fontFamily = fontFamily,
                fontSize = (baseSp * fontScale).sp,
                lineHeight = (baseSp * fontScale * 1.65f).sp,
                color = theme.textColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // Attribution & optional watermark
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (source.isNotBlank()) {
                    Text(
                        text = "— $source —",
                        color = theme.subtextColor,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
                if (showWatermark) {
                    Text(
                        text = "مؤذن عمر • أوقات الصلاة والقرآن",
                        color = theme.textColor.copy(alpha = 0.55f),
                        fontSize = 9.5.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Renders a crisp high-resolution (1080×1080 or 1080×1920) PNG Bitmap using Android Canvas
 * and the exact bundled Arabic TrueType font resource selected by the user.
 */
private fun renderIslamicCardBitmap(
    context: Context,
    text: String,
    source: String,
    badge: String,
    theme: CardThemeSpec,
    @FontRes fontRes: Int,
    frameStyle: CardFrameStyle,
    aspect: CardAspect,
    fontScale: Float,
    showWatermark: Boolean
): Bitmap {
    val w = aspect.exportWidth
    val h = aspect.exportHeight
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val cx = w / 2f
    val cy = h / 2f

    // 1. Background rich gradient
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            intArrayOf(theme.bgStart.toArgb(), theme.bgMid.toArgb(), theme.bgEnd.toArgb()),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

    // 2. Soft radial illumination behind calligraphy
    val accentArgb = theme.accent.toArgb()
    val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            cx, cy, w * 0.65f,
            android.graphics.Color.argb(46, android.graphics.Color.red(accentArgb), android.graphics.Color.green(accentArgb), android.graphics.Color.blue(accentArgb)),
            android.graphics.Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawCircle(cx, cy, w * 0.65f, glowPaint)

    // 3. Geometric 8-point star emblem
    val starRadius = w * 0.30f
    val starPath = Path()
    for (i in 0 until 16) {
        val r = if (i % 2 == 0) starRadius else starRadius * 0.56f
        val angle = Math.toRadians(i * 22.5 - 90.0)
        val px = cx + (r * cos(angle)).toFloat()
        val py = cy + (r * sin(angle)).toFloat()
        if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
    }
    starPath.close()
    val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
        color = android.graphics.Color.argb(26, android.graphics.Color.red(accentArgb), android.graphics.Color.green(accentArgb), android.graphics.Color.blue(accentArgb))
    }
    canvas.drawPath(starPath, starPaint)

    // 4. Ornamental Frame
    val pad = w * 0.055f
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 5f
        color = android.graphics.Color.argb(190, android.graphics.Color.red(accentArgb), android.graphics.Color.green(accentArgb), android.graphics.Color.blue(accentArgb))
    }
    when (frameStyle) {
        CardFrameStyle.ROYAL_DOUBLE -> {
            canvas.drawRoundRect(RectF(pad, pad, w - pad, h - pad), 48f, 48f, strokePaint)
            val inner = pad + 18f
            strokePaint.strokeWidth = 2.5f
            strokePaint.alpha = 100
            canvas.drawRoundRect(RectF(inner, inner, w - inner, h - inner), 36f, 36f, strokePaint)
            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = accentArgb
                alpha = 200
            }
            val off = 36f
            canvas.drawCircle(pad + off, pad + off, 9f, dotPaint)
            canvas.drawCircle(w - pad - off, pad + off, 9f, dotPaint)
            canvas.drawCircle(pad + off, h - pad - off, 9f, dotPaint)
            canvas.drawCircle(w - pad - off, h - pad - off, 9f, dotPaint)
        }
        CardFrameStyle.MIHRAB_ARCH -> {
            val arch = Path().apply {
                val springY = pad + (h * 0.22f)
                moveTo(pad, h - pad)
                lineTo(pad, springY)
                quadTo(pad, pad + 36f, cx, pad)
                quadTo(w - pad, pad + 36f, w - pad, springY)
                lineTo(w - pad, h - pad)
                close()
            }
            canvas.drawPath(arch, strokePaint)
        }
        CardFrameStyle.MINIMAL_HALO -> {
            canvas.drawLine(w * 0.26f, pad + 44f, w * 0.74f, pad + 44f, strokePaint)
            canvas.drawLine(w * 0.26f, h - pad - 44f, w * 0.74f, h - pad - 44f, strokePaint)
        }
    }

    val typeface = ResourcesCompat.getFont(context, fontRes) ?: Typeface.SERIF
    val uiTypeface = ResourcesCompat.getFont(context, R.font.cairo) ?: Typeface.DEFAULT_BOLD

    // 5. Top Badge Pill
    if (badge.isNotBlank()) {
        val badgeText = "✦  $badge  ✦"
        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.subtextColor.toArgb()
            textSize = 36f
            textAlign = Paint.Align.CENTER
            this.typeface = uiTypeface
        }
        val tw = badgeTextPaint.measureText(badgeText)
        val topY = if (aspect == CardAspect.STORY) h * 0.14f else h * 0.13f
        val pillRect = RectF(cx - tw / 2f - 44f, topY - 46f, cx + tw / 2f + 44f, topY + 22f)
        val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = android.graphics.Color.argb(42, android.graphics.Color.red(accentArgb), android.graphics.Color.green(accentArgb), android.graphics.Color.blue(accentArgb))
        }
        canvas.drawRoundRect(pillRect, 40f, 40f, pillBg)
        strokePaint.strokeWidth = 2.5f
        strokePaint.alpha = 155
        canvas.drawRoundRect(pillRect, 40f, 40f, strokePaint)
        canvas.drawText(badgeText, cx, topY, badgeTextPaint)
    }

    // 6. Main Quote Text centered via StaticLayout
    val basePx = when {
        text.length > 130 -> 54f
        text.length > 85 -> 64f
        else -> 76f
    } * fontScale

    val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = theme.textColor.toArgb()
        textSize = basePx
        this.typeface = typeface
    }
    val textWidth = (w * 0.78f).toInt()
    val staticLayout = StaticLayout.Builder.obtain(text, 0, text.length, textPaint, textWidth)
        .setAlignment(Layout.Alignment.ALIGN_CENTER)
        .setLineSpacing(16f, 1.32f)
        .setIncludePad(true)
        .build()

    canvas.save()
    val textStartX = (w - textWidth) / 2f
    val textStartY = cy - (staticLayout.height / 2f)
    canvas.translate(textStartX, textStartY)
    staticLayout.draw(canvas)
    canvas.restore()

    // 7. Source Attribution & Watermark
    val bottomBase = if (aspect == CardAspect.STORY) h * 0.85f else h * 0.84f
    if (source.isNotBlank()) {
        val srcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.subtextColor.toArgb()
            textSize = 38f
            textAlign = Paint.Align.CENTER
            this.typeface = uiTypeface
        }
        canvas.drawText("— $source —", cx, bottomBase, srcPaint)
    }
    if (showWatermark) {
        val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.textColor.toArgb()
            alpha = 140
            textSize = 27f
            textAlign = Paint.Align.CENTER
            this.typeface = uiTypeface
        }
        canvas.drawText("مؤذن عمر • أوقات الصلاة والقرآن", cx, bottomBase + 58f, wmPaint)
    }

    return bmp
}

private suspend fun exportAndShareCard(
    context: Context,
    text: String,
    source: String,
    badge: String,
    theme: CardThemeSpec,
    @FontRes fontRes: Int,
    frameStyle: CardFrameStyle,
    aspect: CardAspect,
    fontScale: Float,
    showWatermark: Boolean
): Boolean = withContext(Dispatchers.IO) {
    try {
        val bitmap = renderIslamicCardBitmap(
            context, text, source, badge, theme, fontRes, frameStyle, aspect, fontScale, showWatermark
        )
        val dir = File(context.cacheDir, "shared_images").apply { mkdirs() }
        val cutoffMillis = System.currentTimeMillis() - (24L * 60L * 60L * 1000L)
        dir.listFiles()?.forEach { oldFile ->
            if (oldFile.isFile && oldFile.lastModified() < cutoffMillis) {
                try { oldFile.delete() } catch (_: Throwable) {}
            }
        }
        val file = File(dir, "omar_islamic_card_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareCaption = com.example.util.AppShareHelper.buildCardShareCaption(
            mainText = text,
            source = source,
            isArabic = true
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = android.content.ClipData.newUri(context.contentResolver, "islamic_card", uri)
            putExtra(Intent.EXTRA_TEXT, shareCaption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        withContext(Dispatchers.Main) {
            val chooser = Intent.createChooser(shareIntent, "مشاركة البطاقة الإسلامية").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
        true
    } catch (_: Throwable) {
        false
    }
}

private suspend fun saveCardToGallery(
    context: Context,
    text: String,
    source: String,
    badge: String,
    theme: CardThemeSpec,
    @FontRes fontRes: Int,
    frameStyle: CardFrameStyle,
    aspect: CardAspect,
    fontScale: Float,
    showWatermark: Boolean
): Boolean = withContext(Dispatchers.IO) {
    try {
        val bitmap = renderIslamicCardBitmap(
            context, text, source, badge, theme, fontRes, frameStyle, aspect, fontScale, showWatermark
        )
        val fileName = "Omar_Card_${System.currentTimeMillis()}.png"
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/OmarIslamicCards")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: return@withContext false

        resolver.openOutputStream(imageUri)?.use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        } ?: return@withContext false

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentValues.clear()
            contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(imageUri, contentValues, null, null)
        }
        bitmap.recycle()
        true
    } catch (_: Throwable) {
        false
    }
}
