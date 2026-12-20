package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.HolyContentType
import com.example.data.SpiritualQuoteCard
import com.example.data.SpiritualQuotesDatabase
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.ui.theme.UthmaniFontFamily

/**
 * Featured banner card for Spiritual Quotes with Quran / Hadith in Hisn Al-Muslim.
 * Includes a quick horizontal scroll and an action to open the full collection.
 */
@Composable
fun SpiritualQuotesBanner(
    isArabic: Boolean,
    isDark: Boolean,
    onOpenGallery: () -> Unit,
    onShareAsImage: (SpiritualQuoteCard) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF0A1D33) else Color(0xFFEAF4FB)
        ),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.22f))
                            .border(1.dp, GoldAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null,
                            tint = if (isDark) GoldAccentLight else Color(0xFF0E3A5C),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isArabic) "بطاقات وعبارات دعوية بالصورة 🖼️" else "Spiritual Quote Cards 🖼️",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C),
                                    fontSize = 14.5.sp
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = GoldAccent.copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = if (isArabic) "جديد" else "New",
                                    color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = if (isArabic) "آيات قرآنية كريمة 📖 وأحاديث نبوية شريفة 📜 لمشاركتها كصور" else "Noble Verses & Prophetic Hadiths distinctly styled to share",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569),
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                val totalQuotesCount = SpiritualQuotesDatabase.QUOTE_CARDS.size
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GoldAccent.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                    modifier = Modifier.clickable { onOpenGallery() }
                ) {
                    Text(
                        text = if (isArabic) "عرض الكل ($totalQuotesCount+) 🎴" else "View All ($totalQuotesCount+) 🎴",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C),
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Carousel of preview cards alternating Ayah and Hadith
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(SpiritualQuotesDatabase.QUOTE_CARDS.take(8)) { card ->
                    MiniSpiritualQuoteItem(
                        card = card,
                        isArabic = isArabic,
                        isDark = isDark,
                        onShareAsImage = { onShareAsImage(card) }
                    )
                }
            }
        }
    }
}

/**
 * Preview item in the horizontal carousel with distinct colors and fonts for Ayah (Uthmanic/Emerald) and Hadith (Narrated/Sapphire).
 */
@Composable
private fun MiniSpiritualQuoteItem(
    card: SpiritualQuoteCard,
    isArabic: Boolean,
    isDark: Boolean,
    onShareAsImage: () -> Unit
) {
    val isAyah = card.isAyah

    // Distinct Theme Colors for Ayah vs Hadith
    val cardBackground = if (isAyah) {
        if (isDark) Color(0xFF0B223C) else Color(0xFFF3F9FC)
    } else {
        if (isDark) Color(0xFF081C30) else Color(0xFFF0F6FD)
    }

    val cardBorder = if (isAyah) {
        GoldAccent.copy(alpha = 0.6f)
    } else {
        Color(0xFF38BDF8).copy(alpha = 0.55f)
    }

    val badgeBackground = if (isAyah) {
        GoldAccent.copy(alpha = 0.22f)
    } else {
        Color(0xFF0284C7).copy(alpha = 0.22f)
    }

    val badgeTextColor = if (isAyah) {
        if (isDark) GoldAccentLight else Color(0xFF0E3A5C)
    } else {
        if (isDark) Color(0xFF7DD3FC) else Color(0xFF0369A1)
    }

    val holyTextColor = if (isAyah) {
        if (isDark) GoldAccentLight else EmeraldPrimary
    } else {
        if (isDark) Color(0xFFBAE6FD) else Color(0xFF1E3A8A)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = cardBackground,
        border = BorderStroke(1.2.dp, cardBorder),
        modifier = Modifier
            .width(235.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onShareAsImage() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Header: Category & Type Badge (Highlighting Uthmanic font for Ayah)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeBackground
                ) {
                    Text(
                        text = if (isAyah) "📖 آية قرآنية" else "📜 حديث نبوي",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = badgeTextColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp
                        ),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = "${card.iconEmoji} ${card.categoryAr}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                        fontSize = 10.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Inspiring Phrase
            Text(
                text = "«${card.quoteAr}»",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color.White else Color(0xFF1E293B),
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                ),
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(6.dp))

            // The Ayah or Hadith text (Distinct font & styling: UthmaniFontFamily for Ayah with inline golden verse medallions!)
            val rawMiniText = if (isAyah) "قال الله تعالى: ${card.holyTextAr}" else card.holyTextAr
            val formattedMiniText = if (isAyah) {
                com.example.data.QuranOfflineRepository.formatUthmaniForFont(rawMiniText, "uthmani")
            } else {
                rawMiniText
            }
            val (miniAnnotated, miniInlineMap) = rememberQuranVerseInlineContent(
                rawText = formattedMiniText,
                isDark = isDark,
                badgeSizeSp = 18.sp,
                numberFontSizeSp = 9.sp
            )
            Text(
                text = miniAnnotated,
                inlineContent = miniInlineMap,
                fontFamily = if (isAyah) UthmaniFontFamily else AmiriFontFamily,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = holyTextColor,
                    fontSize = if (isAyah) 13.sp else 12.sp,
                    lineHeight = if (isAyah) 20.sp else 18.sp,
                    textDirection = TextDirection.Rtl
                ),
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Share as Image Action Button
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isAyah) GoldAccent.copy(alpha = 0.22f) else Color(0xFF0284C7).copy(alpha = 0.2f),
                border = BorderStroke(1.dp, cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onShareAsImage() }
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 5.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        tint = if (isAyah) (if (isDark) GoldAccentLight else Color(0xFF0E3A5C)) else (if (isDark) Color(0xFF7DD3FC) else Color(0xFF0369A1)),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isArabic) {
                            if (isAyah) "مشاركة الآية كصورة 🖼️" else "مشاركة الحديث كصورة 🖼️"
                        } else "Share as Image",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isAyah) (if (isDark) GoldAccentLight else Color(0xFF0E3A5C)) else (if (isDark) Color(0xFF7DD3FC) else Color(0xFF0369A1)),
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}

/**
 * Full Gallery Modal for Spiritual Quotes & Cards with distinct filters for Ayahs and Hadiths.
 */
@Composable
fun SpiritualQuotesGalleryDialog(
    isArabic: Boolean,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onShareAsImage: (SpiritualQuoteCard) -> Unit
) {
    val context = LocalContext.current
    var selectedTypeFilter by remember { mutableStateOf<HolyContentType?>(null) } // null = All
    var selectedCategoryFilter by remember { mutableStateOf("الكل") }

    val allCards = SpiritualQuotesDatabase.QUOTE_CARDS
    val totalCount = allCards.size
    val ayahCount = allCards.count { it.isAyah }
    val hadithCount = allCards.count { it.isHadith }

    val categories = listOf("الكل") + allCards.map { it.categoryAr }.distinct()

    val filteredCards = allCards.filter { card ->
        val matchesType = when (selectedTypeFilter) {
            null -> true
            HolyContentType.QURAN_AYAH -> card.isAyah
            HolyContentType.PROPHETIC_HADITH -> card.isHadith
        }
        val matchesCategory = selectedCategoryFilter == "الكل" || card.categoryAr == selectedCategoryFilter
        matchesType && matchesCategory
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .widthIn(max = 640.dp)
                .heightIn(max = 680.dp)
                .clip(RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = if (isDark) Color(0xFF07172A) else Color(0xFFF6FAFD),
            border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.6f)),
            shadowElevation = 20.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Top Header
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
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (isDark) GoldAccentLight else Color(0xFF0E3A5C),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isArabic) "بطاقات وعبارات دعوية بالصورة 🖼️" else "Islamic Cards for Sharing 🖼️",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color.White else Color(0xFF0E3A5C),
                                    fontSize = 16.sp
                                )
                            )
                            Text(
                                text = if (isArabic) "أكثر من $totalCount آية قرآنية وحديث نبوي وعبارة دعوية للمشاركة" else "$totalCount+ Quranic Verses, Prophetic Hadiths & Reflections",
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
                            .size(32.dp)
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

                // PRIMARY FILTER: Content Type (الكل / الآيات القرآنية / الأحاديث النبوية)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // All Button
                    val isAllSelected = selectedTypeFilter == null
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isAllSelected) GoldAccent else (if (isDark) Color(0xFF0E2945) else Color(0xFFE5EFF7)),
                        border = BorderStroke(1.dp, if (isAllSelected) GoldAccentLight else Color.Transparent),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedTypeFilter = null }
                    ) {
                        Text(
                            text = if (isArabic) "الكل ($totalCount)" else "All ($totalCount)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isAllSelected) Color(0xFF051324) else (if (isDark) Color.White else Color(0xFF2D3748)),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    // Quran Ayahs Button
                    val isAyahSelected = selectedTypeFilter == HolyContentType.QURAN_AYAH
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isAyahSelected) Color(0xFF104A66) else (if (isDark) Color(0xFF0B253E) else Color(0xFFE1F3FA)),
                        border = BorderStroke(1.dp, if (isAyahSelected) GoldAccent else Color.Transparent),
                        modifier = Modifier
                            .weight(1.35f)
                            .clickable { selectedTypeFilter = HolyContentType.QURAN_AYAH }
                    ) {
                        Text(
                            text = if (isArabic) "📖 آيات وعبارات ($ayahCount)" else "📖 Verses ($ayahCount)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isAyahSelected) GoldAccentLight else (if (isDark) Color(0xFF7DD3FC) else Color(0xFF0E4A66)),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    // Prophetic Hadiths Button
                    val isHadithSelected = selectedTypeFilter == HolyContentType.PROPHETIC_HADITH
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isHadithSelected) Color(0xFF0C3866) else (if (isDark) Color(0xFF10233B) else Color(0xFFE0EDFB)),
                        border = BorderStroke(1.dp, if (isHadithSelected) Color(0xFF38BDF8) else Color.Transparent),
                        modifier = Modifier
                            .weight(1.25f)
                            .clickable { selectedTypeFilter = HolyContentType.PROPHETIC_HADITH }
                    ) {
                        Text(
                            text = if (isArabic) "📜 أحاديث نبوية ($hadithCount)" else "📜 Hadiths ($hadithCount)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isHadithSelected) Color(0xFFBAE6FD) else (if (isDark) Color(0xFF93C5FD) else Color(0xFF1E3A8A)),
                                fontSize = 10.5.sp,
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // SECONDARY FILTER: Topic Category Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(categories) { cat ->
                        val isSelected = selectedCategoryFilter == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategoryFilter = cat },
                            label = { Text(cat, fontSize = 10.5.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldAccent.copy(alpha = 0.3f),
                                selectedLabelColor = if (isDark) GoldAccentLight else Color(0xFF0E3A5C),
                                containerColor = if (isDark) Color(0xFF0B223C) else Color(0xFFF1F5F9),
                                labelColor = if (isDark) Color.White else Color(0xFF475569)
                            ),
                            border = BorderStroke(1.dp, if (isSelected) GoldAccent else Color.Transparent)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = GoldAccent.copy(alpha = 0.25f))
                Spacer(modifier = Modifier.height(12.dp))

                // Cards List (LazyColumn for high performance with 220+ cards)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filteredCards, key = { it.id }) { card ->
                        SpiritualQuoteFullCard(
                            card = card,
                            isArabic = isArabic,
                            isDark = isDark,
                            onShareAsImage = {
                                onShareAsImage(card)
                            },
                            onCopyText = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val prefix = if (card.isAyah) "﴿ قال الله تعالى ﴾:" else "« قال رسول الله ﷺ »:"
                                val fullText = """
                                ${card.iconEmoji} ${card.titleAr}
                                «${card.quoteAr}»
                                
                                $prefix
                                ${card.holyTextAr}
                                
                                📌 ${card.referenceAr}
                                
                                — مؤذن عمر • صدقة جارية لوجه الله تعالى (بدون إعلانات)
                                📲 ${com.example.util.AppShareHelper.DEFAULT_DOWNLOAD_URL}
                                """.trimIndent()
                                clipboard.setPrimaryClip(ClipData.newPlainText(card.titleAr, fullText))
                                Toast.makeText(
                                    context,
                                    if (card.isAyah) "تم نسخ الآية الكريمة والعبارة بنجاح 📋" else "تم نسخ الحديث الشريف والعبارة بنجاح 📋",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onShareText = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    val prefix = if (card.isAyah) "﴿ قال الله تعالى ﴾:" else "« قال رسول الله ﷺ »:"
                                    val fullText = """
                                    ${card.iconEmoji} ${card.titleAr}
                                    «${card.quoteAr}»
                                    
                                    $prefix
                                    ${card.holyTextAr}
                                    
                                    📌 ${card.referenceAr}
                                    
                                    — مؤذن عمر • صدقة جارية لوجه الله تعالى (بدون إعلانات)
                                    📲 ${com.example.util.AppShareHelper.DEFAULT_DOWNLOAD_URL}
                                    """.trimIndent()
                                    putExtra(Intent.EXTRA_TEXT, fullText)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, if (isArabic) "مشاركة عبر" else "Share via"))
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full Detailed Card showing either an Ayah or a Hadith with completely distinct visual designs:
 * - Ayah: Mihrab-style golden emerald architecture, authentic Uthmani Quranic font with decorative brackets ﴿ ﴾, and Quranic reflection header.
 * - Hadith: Scholarly sapphire manuscript architecture, Hadith narration script with quotation marks « », and Prophetic guidance header.
 */
@Composable
fun SpiritualQuoteFullCard(
    card: SpiritualQuoteCard,
    isArabic: Boolean,
    isDark: Boolean,
    onShareAsImage: () -> Unit,
    onCopyText: () -> Unit,
    onShareText: () -> Unit
) {
    val isAyah = card.isAyah

    // Palette: Midnight Sapphire & Gold for Quran, Deep Ocean Blue & Sky for Hadith
    val containerBg = if (isAyah) {
        if (isDark) Color(0xFF0A2038) else Color(0xFFF6FAFD)
    } else {
        if (isDark) Color(0xFF091C33) else Color(0xFFF7FAFD)
    }

    val containerBorder = if (isAyah) {
        GoldAccent.copy(alpha = 0.65f)
    } else {
        Color(0xFF38BDF8).copy(alpha = 0.55f)
    }

    val sacredBoxBg = if (isAyah) {
        if (isDark) Color(0xFF051324) else Color(0xFFEAF3FA)
    } else {
        if (isDark) Color(0xFF051224) else Color(0xFFEBF3FC)
    }

    val sacredBoxBorder = if (isAyah) {
        GoldAccent.copy(alpha = 0.5f)
    } else {
        Color(0xFF38BDF8).copy(alpha = 0.45f)
    }

    val sacredHeaderBadgeBg = if (isAyah) {
        GoldAccent.copy(alpha = 0.22f)
    } else {
        Color(0xFF0284C7).copy(alpha = 0.2f)
    }

    val sacredHeaderTextColor = if (isAyah) {
        if (isDark) GoldAccentLight else Color(0xFF0E3A5C)
    } else {
        if (isDark) Color(0xFF7DD3FC) else Color(0xFF0369A1)
    }

    val holyTextColor = if (isAyah) {
        if (isDark) GoldAccentLight else Color(0xFF0E4A66)
    } else {
        if (isDark) Color(0xFFE0F2FE) else Color(0xFF1E3A8A)
    }

    val buttonBg = if (isAyah) GoldAccent else Color(0xFF0284C7)
    val buttonTextColor = if (isAyah) Color(0xFF051324) else Color.White

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerBg),
        border = BorderStroke(1.4.dp, containerBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Type Badge + Title + Category
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Type Badge: 📖 آية قرآنية vs 📜 حديث نبوي
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = sacredHeaderBadgeBg,
                        border = BorderStroke(1.dp, if (isAyah) GoldAccent.copy(alpha = 0.6f) else Color(0xFF38BDF8).copy(alpha = 0.6f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isAyah) "📖 آية قرآنية" else "📜 حديث نبوي",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = sacredHeaderTextColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "${card.iconEmoji} ${card.titleAr}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color.White else Color(0xFF1E293B),
                            fontSize = 14.sp
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isDark) Color(0xFF1F2937) else Color(0xFFE2E8F0)
                ) {
                    Text(
                        text = card.categoryAr,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569),
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.sp
                        ),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sacred Holy Text Container (Distinct architectural styles)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = sacredBoxBg,
                border = BorderStroke(1.2.dp, sacredBoxBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Distinct Sacred Prefix
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = sacredHeaderBadgeBg
                    ) {
                        Text(
                            text = if (isAyah) "﴿ قَالَ اللَّهُ تَعَالَىٰ فِي كِتَابِهِ الْعَزِيزِ ﴾" else "« قَالَ رَسُولُ اللَّهِ ﷺ »",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = sacredHeaderTextColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // The Holy Text: Rendered in UthmaniFontFamily for Ayah with inline golden verse medallions, Amiri for Hadith!
                    val formattedHolyText = if (isAyah) {
                        com.example.data.QuranOfflineRepository.formatUthmaniForFont(card.holyTextAr, "uthmani")
                    } else {
                        card.holyTextAr
                    }
                    val (fullAnnotated, fullInlineMap) = rememberQuranVerseInlineContent(
                        rawText = formattedHolyText,
                        isDark = isDark,
                        badgeSizeSp = 26.sp,
                        numberFontSizeSp = 11.5.sp
                    )
                    Text(
                        text = fullAnnotated,
                        inlineContent = fullInlineMap,
                        fontFamily = if (isAyah) UthmaniFontFamily else AmiriFontFamily,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = holyTextColor,
                            fontSize = if (isAyah) 18.5.sp else 16.5.sp,
                            lineHeight = if (isAyah) 33.sp else 27.sp,
                            textAlign = TextAlign.Center,
                            textDirection = TextDirection.Rtl
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Reference and script details
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAyah) "📖 ${card.referenceAr}" else "📜 ${card.referenceAr}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // The Inspiring Short Quote with distinct reflection tag
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isDark) Color(0xFF091E35) else Color(0xFFF1F5F9),
                border = BorderStroke(1.dp, if (isAyah) GoldAccent.copy(alpha = 0.35f) else Color(0xFF38BDF8).copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = if (isAyah) "💡 تأمل وتدبر في هدي الآية:" else "🌟 توجيه وهدي نبوي للعمل به:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isAyah) (if (isDark) GoldAccentLight else Color(0xFF0E3A5C)) else (if (isDark) Color(0xFF7DD3FC) else Color(0xFF0369A1)),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "« ${card.quoteAr} »",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color.White else Color(0xFF1E293B),
                            fontSize = 13.sp,
                            lineHeight = 20.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = containerBorder.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(8.dp))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Primary Action: Share as Image (Distinct label & theme per type)
                Button(
                    onClick = onShareAsImage,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonBg,
                        contentColor = buttonTextColor
                    ),
                    modifier = Modifier.weight(1.35f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) {
                            if (isAyah) "مشاركة الآية كصورة 🖼️" else "مشاركة الحديث كصورة 🖼️"
                        } else "Share Image",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }

                // Copy Text
                OutlinedButton(
                    onClick = onCopyText,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, containerBorder),
                    modifier = Modifier.weight(0.85f)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = null,
                        tint = if (isAyah) GoldAccent else Color(0xFF38BDF8),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isArabic) "نسخ 📋" else "Copy",
                        color = if (isDark) Color.White else Color(0xFF0E3A5C),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Share as Text
                IconButton(
                    onClick = onShareText,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color(0xFF0F2944) else Color(0xFFE3EEF6))
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = if (isAyah) GoldAccent else Color(0xFF0284C7),
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

/**
 * Replaces Quranic verse number markers (like ﴿٥﴾ or ۝٥) with an inline circular golden Ayah medallion
 * where the verse number is centered inside the rosette and glued to the last word of the Ayah.
 */
@Composable
fun rememberQuranVerseInlineContent(
    rawText: String,
    isDark: Boolean,
    badgeSizeSp: TextUnit = 26.sp,
    numberFontSizeSp: TextUnit = 11.5.sp
): Pair<AnnotatedString, Map<String, InlineTextContent>> {
    return remember(rawText, isDark, badgeSizeSp, numberFontSizeSp) {
        val inlineMap = mutableMapOf<String, InlineTextContent>()
        val regex = Regex("[ \\t\\u00A0\\u200F]*(?:﴿[ \\t]*([٠-٩0-9]+)[ \\t]*﴾|۝[ \\t]*([٠-٩0-9]+))")
        var lastIdx = 0
        var counter = 0

        val annotated = buildAnnotatedString {
            for (match in regex.findAll(rawText)) {
                if (match.range.first > lastIdx) {
                    append(rawText.substring(lastIdx, match.range.first))
                }
                val numStr = (match.groupValues[1].ifEmpty { match.groupValues[2] })
                val inlineId = "ayah_medallion_${counter++}_$numStr"

                append("\u00A0\u200F")
                appendInlineContent(inlineId, "﴿$numStr﴾")
                append("\u200F")

                inlineMap[inlineId] = InlineTextContent(
                    Placeholder(
                        width = badgeSizeSp,
                        height = badgeSizeSp,
                        placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(1.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = if (isDark) 0.24f else 0.18f))
                            .border(1.2.dp, GoldAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = numStr,
                            color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C),
                            fontSize = numberFontSizeSp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                lastIdx = match.range.last + 1
            }
            if (lastIdx < rawText.length) {
                append(rawText.substring(lastIdx))
            }
        }
        annotated to inlineMap
    }
}

