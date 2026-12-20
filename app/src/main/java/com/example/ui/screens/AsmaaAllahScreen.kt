package com.example.ui.screens

import android.content.Context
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.AsmaAllahItem
import com.example.model.AsmaaAllahDatabase
import com.example.ui.components.UnifiedScreenHeader
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsmaaAllahScreen(
    settings: AppSettings,
    onBack: () -> Unit
) {
    val isArabic = settings.language == AppLanguage.ARABIC
    val isDark = settings.isDarkTheme
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedName by remember { mutableStateOf<AsmaAllahItem?>(null) }
    var shareNameItem by remember { mutableStateOf<AsmaAllahItem?>(null) }

    val filteredNames = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            AsmaaAllahDatabase.NAMES
        } else {
            val q = searchQuery.trim().lowercase()
            AsmaaAllahDatabase.NAMES.filter {
                it.nameAr.contains(q) ||
                it.nameEn.lowercase().contains(q) ||
                it.meaningAr.contains(q) ||
                it.meaningEn.lowercase().contains(q)
            }
        }
    }

    val screenBg = MaterialTheme.colorScheme.background
    val searchBoxBg = if (isDark) Color(0xFF103024) else Color(0xFF124A37)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg)
    ) {
        UnifiedScreenHeader(
            title = if (isArabic) "أسماء الله الحسنى" else "99 Names of Allah",
            subtitle = if (isArabic) "«مَنْ أَحْصَاهَا دَخَلَ الْجَنَّةَ»" else "Whoever preserves them enters Paradise",
            isArabic = isArabic,
            isDark = isDark,
            leadingIcon = Icons.Default.AutoAwesome,
            onBack = onBack,
            backTestTag = "asmaa_back_button",
            trailingContent = {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GoldAccent.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    Text(
                        text = "${filteredNames.size}",
                        color = GoldAccentLight,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            },
            bottomContent = {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (isArabic) "ابحث عن اسم من أسماء الله أو معناه..." else "Search name or meaning...",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccent)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = if (isArabic) "مسح" else "Clear", tint = Color.White.copy(alpha = 0.85f))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = GoldAccent,
                        focusedContainerColor = searchBoxBg,
                        unfocusedContainerColor = searchBoxBg,
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.18f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .height(50.dp)
                )
            }
        )

        // Names Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredNames, key = { it.id }) { item ->
                NameCardItem(
                    item = item,
                    isArabic = isArabic,
                    isDark = isDark,
                    onClick = { selectedName = item }
                )
            }
        }
    }

    // Detail Bottom Sheet
    selectedName?.let { nameItem ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var reflectionCount by remember(nameItem.id) { mutableIntStateOf(0) }

        val sheetBg = if (isDark) Color(0xFF07172A) else Color(0xFFF6FAFD)
        val meaningCardBg = if (isDark) Color(0xFF0B223C) else Color.White
        val meaningBorder = if (isDark) Color(0xFF163D5C) else Color(0xFFE2E8F0)
        val meaningTitleColor = if (isDark) GoldAccent else Color(0xFF0E3A5C)
        val meaningBodyColor = if (isDark) Color(0xFFE2E8F0) else Color(0xFF2C3E50)

        val quranCardBg = if (isDark) Color(0xFF0D2B47) else Color(0xFFEEF7FA)
        val quranTitleColor = if (isDark) Color(0xFF38BDF8) else EmeraldPrimary
        val quranTextColor = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F2634)

        val duaCardBg = if (isDark) Color(0xFF241E11) else Color(0xFFFFF9E6)
        val duaTitleColor = if (isDark) GoldAccent else Color(0xFF8C6D15)
        val duaTextColor = if (isDark) Color(0xFFFEF3C7) else Color(0xFF2D2409)

        val counterBg = if (isDark) Color(0xFF103F5B) else Color(0xFFEAEFF2)
        val counterTextColor = if (isDark) Color.White else Color(0xFF0F2634)
        val copyBtnBg = if (isDark) Color(0xFF123656) else Color(0xFFE2E8F0)
        val copyIconTint = if (isDark) Color.White else Color(0xFF0F2634)

        ModalBottomSheet(
            onDismissRequest = { selectedName = null },
            sheetState = sheetState,
            containerColor = sheetBg,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Royal Name Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF0E2B45), Color(0xFF051324))
                            )
                        )
                        .border(1.5.dp, GoldAccent, RoundedCornerShape(18.dp))
                        .padding(vertical = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GoldAccent.copy(alpha = 0.2f),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Text(
                                text = if (isArabic) "الاسم رقم ${nameItem.id}" else "Name #${nameItem.id}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = GoldAccentLight,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = nameItem.nameAr,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccentLight,
                                fontSize = 36.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = nameItem.nameEn,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }

                // Meaning Card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = meaningCardBg),
                    border = BorderStroke(1.dp, meaningBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (isArabic) "المعنى والشرح الإيماني:" else "Meaning & Significance:",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = meaningTitleColor
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isArabic) nameItem.explanationAr else nameItem.explanationEn,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = meaningBodyColor,
                                lineHeight = 22.sp
                            )
                        )
                    }
                }

                // Quran Reference Card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = quranCardBg),
                    border = BorderStroke(1.dp, quranTitleColor.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = quranTitleColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) "وروده في القرآن الكريم:" else "In Holy Quran:",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = quranTitleColor
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = nameItem.quranRefAr,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = quranTextColor,
                                fontSize = 16.sp,
                                lineHeight = 26.sp
                            )
                        )
                    }
                }

                // Dua Card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = duaCardBg),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (isArabic) "الدعاء والتوسل بهذا الاسم المبارك:" else "Supplication:",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = duaTitleColor
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = nameItem.duaAr,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = duaTextColor,
                                fontSize = 14.sp,
                                lineHeight = 22.sp
                            )
                        )
                    }
                }

                // Interactive Reflection Counter & Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Reflection Tasbih counter
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(counterBg)
                            .border(1.dp, GoldAccent.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .clickable { reflectionCount++ }
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.TouchApp,
                            contentDescription = null,
                            tint = if (isDark) GoldAccent else EmeraldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "ذكر بالاسم: $reflectionCount" else "Recite: $reflectionCount",
                            fontWeight = FontWeight.Bold,
                            color = counterTextColor,
                            fontSize = 12.5.sp
                        )
                    }

                    // Share & Copy buttons
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                clipboard.setPrimaryClip(
                                    android.content.ClipData.newPlainText(
                                        "name",
                                        "${nameItem.nameAr} - ${nameItem.meaningAr}\n${nameItem.explanationAr}\n${nameItem.duaAr}"
                                    )
                                )
                                Toast.makeText(
                                    context,
                                    if (isArabic) "تم نسخ الاسم وشرحه والدعاء" else "Copied to clipboard",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(copyBtnBg)
                        ) {
                            Icon(
                                Icons.Default.ContentCopy,
                                contentDescription = "Copy",
                                tint = copyIconTint,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        IconButton(
                            onClick = { shareNameItem = nameItem },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(GoldAccent)
                        ) {
                            Icon(
                                Icons.Default.Image,
                                contentDescription = "Share",
                                tint = Color(0xFF0F2634),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    shareNameItem?.let { item ->
        com.example.ui.components.DuaCardShareDialog(
            title = "اسم الله الأعظم: ${item.nameAr}",
            arabicText = "«${item.meaningAr}»\n\n${item.duaAr}",
            sourceOrVirtue = "أسماء الله الحسنى ومعانيها العظيمة",
            isArabic = isArabic,
            onDismiss = { shareNameItem = null }
        )
    }
}

@Composable
fun NameCardItem(
    item: AsmaAllahItem,
    isArabic: Boolean,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val cardBg = if (isDark) Color(0xFF0B223C) else Color.White
    val cardBorder = if (isDark) GoldAccent.copy(alpha = 0.28f) else Color(0xFFE2E8F0)
    val badgeBg = if (isDark) GoldAccent.copy(alpha = 0.16f) else Color(0xFFE5F3F8)
    val badgeTextColor = if (isDark) GoldAccentLight else EmeraldPrimary
    val arabicNameColor = if (isDark) GoldAccentLight else Color(0xFF0E3A5C)
    val englishNameColor = if (isDark) GoldAccent else Color(0xFFB4881D)
    val meaningTextColor = if (isDark) Color(0xFFCBD5E1) else Color(0xFF475569)

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 4.dp else 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // ID Badge
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(badgeBg)
                    .border(
                        width = if (isDark) 0.8.dp else 0.dp,
                        color = if (isDark) GoldAccent.copy(alpha = 0.4f) else Color.Transparent,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${item.id}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = badgeTextColor,
                        fontSize = 11.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.nameAr,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = arabicNameColor,
                    fontSize = 24.sp,
                    textAlign = TextAlign.Center
                )
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = item.nameEn,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = englishNameColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    textAlign = TextAlign.Center
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isArabic) item.meaningAr else item.meaningEn,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = meaningTextColor,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    textAlign = TextAlign.Center
                ),
                maxLines = 2
            )
        }
    }
}
