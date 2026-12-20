package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookmarkRepository
import com.example.data.QuranOfflineRepository
import com.example.model.Bookmark
import com.example.ui.components.UnifiedScreenHeader
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.ui.theme.UthmaniFontFamily
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MyBookmarksScreen(
    repository: BookmarkRepository,
    isArabic: Boolean = true,
    onNavigateToAyah: ((surahId: Int, ayahNumber: Int) -> Unit)? = null,
    onOpenMushafPage: ((pageNumber: Int) -> Unit)? = null,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val bookmarks by repository.observeBookmarks().collectAsState(initial = emptyList())
    val lastMushafPage by repository.lastMushafPage.collectAsState()
    val ribbonRedPage by repository.ribbonRedPage.collectAsState()
    val ribbonGreenPage by repository.ribbonGreenPage.collectAsState()
    val ribbonGoldPage by repository.ribbonGoldPage.collectAsState()
    val lastReadPosition by repository.lastReadPosition.collectAsState()

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("all") } // "all", "ribbons", "pages", "verses"

    val pageBookmarks = remember(bookmarks) { bookmarks.filter { it.isPageBookmark } }
    val verseBookmarks = remember(bookmarks) { bookmarks.filter { !it.isPageBookmark } }

    val cleanQuery = remember(searchQuery) { searchQuery.trim() }
    val filteredPageBookmarks = remember(pageBookmarks, cleanQuery) {
        if (cleanQuery.isBlank()) pageBookmarks
        else pageBookmarks.filter { b ->
            b.surahName.contains(cleanQuery, ignoreCase = true) ||
                b.note.contains(cleanQuery, ignoreCase = true) ||
                b.pageNumber.toString().contains(cleanQuery)
        }
    }
    val filteredVerseBookmarks = remember(verseBookmarks, cleanQuery) {
        if (cleanQuery.isBlank()) verseBookmarks
        else verseBookmarks.filter { b ->
            b.surahName.contains(cleanQuery, ignoreCase = true) ||
                (b.ayahText ?: "").contains(cleanQuery, ignoreCase = true) ||
                b.note.contains(cleanQuery, ignoreCase = true) ||
                b.ayahNumber.toString().contains(cleanQuery) ||
                b.pageNumber.toString().contains(cleanQuery)
        }
    }

    val totalSavedCount = pageBookmarks.size + verseBookmarks.size
    val subtitleText = if (isArabic) {
        "${QuranOfflineRepository.toArabicDigits(pageBookmarks.size)} صفحة للمراجعة • ${QuranOfflineRepository.toArabicDigits(verseBookmarks.size)} آية"
    } else {
        "${pageBookmarks.size} review pages • ${verseBookmarks.size} verses"
    }

    Scaffold(
        topBar = {
            UnifiedScreenHeader(
                title = if (isArabic) "علامات المراجعة والمحفوظات" else "Review Markers & Bookmarks",
                subtitle = subtitleText,
                isArabic = isArabic,
                isDark = isDark,
                leadingIcon = Icons.Default.Bookmark,
                onBack = onBack,
                backTestTag = "bookmarks_back_button"
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Filter Chips Row
            item {
                val filters = listOf(
                    "all" to (if (isArabic) "الكل" else "All"),
                    "ribbons" to (if (isArabic) "فواصل المصحف" else "Ribbons"),
                    "pages" to (if (isArabic) "صفحات المراجعة (${pageBookmarks.size})" else "Pages (${pageBookmarks.size})"),
                    "verses" to (if (isArabic) "الآيات (${verseBookmarks.size})" else "Verses (${verseBookmarks.size})")
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { (key, label) ->
                        val selected = selectedFilter == key
                        FilterChip(
                            selected = selected,
                            onClick = { selectedFilter = key },
                            label = {
                                Text(
                                    text = label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("bookmarks_filter_$key")
                        )
                    }
                }
            }

            // Search Input when viewing pages, verses, or all with saved items
            if (totalSavedCount > 0 && selectedFilter != "ribbons") {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                if (isArabic) "ابحث في السور أو الآيات أو ملاحظات المراجعة..."
                                else "Search surahs, verses, or review notes..."
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = if (isArabic) "مسح" else "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bookmarks_search_input")
                    )
                }
            }

            // Section 1: Mushaf Ribbons & Last Reading Position
            if ((selectedFilter == "all" || selectedFilter == "ribbons") && cleanQuery.isBlank()) {
                item {
                    Text(
                        text = if (isArabic) "فواصل مصحف المدينة وآخر موضع قراءة 🔖" else "Mushaf Ribbons & Last Position 🔖",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C)
                        )
                    )
                }

                // Auto-saved Last Position Card
                item {
                    val lastMushafSurah = remember(lastMushafPage) {
                        MushafDatabase.SURAHS.lastOrNull { it.page <= lastMushafPage } ?: MushafDatabase.SURAHS.first()
                    }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDark) Color(0xFF0B223C) else Color(0xFFE8F4FA)
                        ),
                        border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isArabic) "آخر موضع في مصحف المدينة" else "Last Medina Mushaf Position",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color(0xFF5EEAD4) else EmeraldPrimary
                                        )
                                    )
                                    Text(
                                        text = if (isArabic) {
                                            "صفحة ${QuranOfflineRepository.toArabicDigits(lastMushafPage)} • سورة ${lastMushafSurah.nameAr}"
                                        } else {
                                            "Page $lastMushafPage • Surah ${lastMushafSurah.nameEn}"
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                }
                                if (onOpenMushafPage != null) {
                                    Button(
                                        onClick = { onOpenMushafPage(lastMushafPage) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("open_last_mushaf_page_button")
                                    ) {
                                        Text(
                                            text = if (isArabic) "متابعة" else "Resume",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }

                            val currentLastRead = lastReadPosition
                            if (currentLastRead != null && onNavigateToAyah != null) {
                                Surface(
                                    onClick = {
                                        onNavigateToAyah(currentLastRead.surahId, currentLastRead.ayahNumber)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                                    border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isArabic) {
                                                "آخر آية في النص العثماني: سورة ${currentLastRead.surahName} (${QuranOfflineRepository.toArabicDigits(currentLastRead.ayahNumber)})"
                                            } else {
                                                "Last Uthmani verse: ${currentLastRead.surahName} (${currentLastRead.ayahNumber})"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isArabic) "فتح ◀" else "Open ▶",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = EmeraldPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3 Colored Ribbons Card
                item {
                    val ribbons = listOf(
                        Triple(
                            "red",
                            if (isArabic) "الفاصلة الحمراء (التلاوة اليومية) 🔖" else "Red Ribbon (Daily Khatmah) 🔖",
                            Color(0xFFDC2626) to ribbonRedPage
                        ),
                        Triple(
                            "green",
                            if (isArabic) "الفاصلة الخضراء (الحفظ والمراجعة) 📗" else "Green Ribbon (Hifz & Review) 📗",
                            Color(0xFF059669) to ribbonGreenPage
                        ),
                        Triple(
                            "gold",
                            if (isArabic) "الفاصلة الذهبية (التدبر والقيام) 👑" else "Gold Ribbon (Tadabbur & Qiyam) 👑",
                            Color(0xFFD97706) to ribbonGoldPage
                        )
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ribbons.forEach { (rKey, rTitle, colorAndPage) ->
                            val (rColor, rPage) = colorAndPage
                            val rSurah = if (rPage in 1..604) {
                                MushafDatabase.SURAHS.lastOrNull { it.page <= rPage } ?: MushafDatabase.SURAHS.first()
                            } else null

                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, rColor.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rTitle,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        )
                                        Text(
                                            text = if (rSurah != null) {
                                                if (isArabic) "صفحة ${QuranOfflineRepository.toArabicDigits(rPage)} • سورة ${rSurah.nameAr}"
                                                else "Page $rPage • Surah ${rSurah.nameEn}"
                                            } else {
                                                if (isArabic) "غير محددة بعد — ضعها من داخل مصحف المدينة"
                                                else "Not set yet — set inside Medina Mushaf"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if ((rKey == "green" || rKey == "gold") && rPage in 1..604) {
                                            IconButton(
                                                onClick = {
                                                    repository.clearRibbonPage(rKey)
                                                    Toast.makeText(
                                                        context,
                                                        if (isArabic) "تم مسح الفاصلة" else "Ribbon cleared",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("clear_ribbon_$rKey")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = if (isArabic) "مسح الفاصلة" else "Clear Ribbon",
                                                    tint = Color(0xFFDC2626),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }

                                        if (rPage in 1..604 && onOpenMushafPage != null) {
                                            Button(
                                                onClick = { onOpenMushafPage(rPage) },
                                                colors = ButtonDefaults.buttonColors(containerColor = rColor),
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                modifier = Modifier.testTag("open_ribbon_$rKey")
                                            ) {
                                                Text(
                                                    text = if (isArabic) "ص $rPage" else "p.$rPage",
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section 2: Saved Medina Mushaf Pages for Review
            if (selectedFilter == "all" || selectedFilter == "pages") {
                if (filteredPageBookmarks.isNotEmpty()) {
                    item {
                        Text(
                            text = if (isArabic) "صفحات المراجعة المحفوظة (${filteredPageBookmarks.size}) 📌" else "Saved Review Pages (${filteredPageBookmarks.size}) 📌",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C)
                            )
                        )
                    }

                    items(filteredPageBookmarks, key = { it.id }) { bookmark ->
                        ReviewPageBookmarkCard(
                            bookmark = bookmark,
                            isArabic = isArabic,
                            isDark = isDark,
                            onOpenMushafPage = onOpenMushafPage,
                            onCopy = {
                                val textToCopy = buildString {
                                    append("صفحة ${bookmark.pageNumber} • سورة ${bookmark.surahName}")
                                    if (bookmark.note.isNotBlank()) append(" — ${bookmark.note}")
                                }
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Review Page", textToCopy))
                                Toast.makeText(
                                    context,
                                    if (isArabic) "تم نسخ علامة المراجعة" else "Review marker copied",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onDelete = {
                                scope.launch {
                                    repository.deleteBookmark(bookmark.id)
                                    Toast.makeText(
                                        context,
                                        if (isArabic) "تمت إزالة علامة المراجعة" else "Review marker removed",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        )
                    }
                } else if (selectedFilter == "pages") {
                    item {
                        EmptyBookmarkHintCard(
                            title = if (isArabic) "لا توجد صفحات مراجعة محفوظة بعد" else "No Review Pages Saved Yet",
                            body = if (isArabic) {
                                "أثناء القراءة في مصحف المدينة، اضغط على أيقونة العلامة 📌 في الشريط العلوي لحفظ أي صفحة وإضافة ملاحظة مراجعة لها."
                            } else {
                                "While reading the Medina Mushaf, tap the bookmark 📌 icon in the top bar to save any page with a review note."
                            }
                        )
                    }
                }
            }

            // Section 3: Saved Verses
            if (selectedFilter == "all" || selectedFilter == "verses") {
                if (filteredVerseBookmarks.isNotEmpty()) {
                    item {
                        Text(
                            text = if (isArabic) "الآيات المحفوظة (${filteredVerseBookmarks.size}) 📖" else "Saved Verses (${filteredVerseBookmarks.size}) 📖",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C)
                            )
                        )
                    }

                    items(filteredVerseBookmarks, key = { it.id }) { bookmark ->
                        VerseBookmarkCard(
                            bookmark = bookmark,
                            isArabic = isArabic,
                            isDark = isDark,
                            onNavigateToAyah = onNavigateToAyah,
                            onOpenMushafPage = onOpenMushafPage,
                            onCopy = {
                                val text = bookmark.ayahText.orEmpty()
                                if (text.isNotBlank()) {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Ayah", text))
                                    Toast.makeText(
                                        context,
                                        if (isArabic) "تم نسخ الآية الكريمة" else "Verse copied",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            onDelete = {
                                scope.launch {
                                    repository.deleteBookmark(bookmark.id)
                                    Toast.makeText(
                                        context,
                                        if (isArabic) "تم حذف العلامة المرجعية" else "Bookmark removed",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        )
                    }
                } else if (selectedFilter == "verses") {
                    item {
                        EmptyBookmarkHintCard(
                            title = if (isArabic) "لا توجد آيات محفوظة بعد" else "No Verses Saved Yet",
                            body = if (isArabic) {
                                "يمكنك حفظ أي آية كريمة من قارئ السور بالنص العثماني بالضغط على أيقونة الإشارة المرجعية بجانب الآية."
                            } else {
                                "You can save any verse while reading in the Uthmani Surah reader by tapping the bookmark icon next to it."
                            }
                        )
                    }
                }
            }

            // Helpful hint card when both pageBookmarks and verseBookmarks are empty in "all"
            if (selectedFilter == "all" && totalSavedCount == 0) {
                item {
                    EmptyBookmarkHintCard(
                        title = if (isArabic) "ابدأ بإضافة علامات المراجعة" else "Start Adding Review Markers",
                        body = if (isArabic) {
                            "استخدم فواصل المصحف الثلاثة أعلاه، أو اضغط على 📌 داخل مصحف المدينة لحفظ صفحة كاملة مع ملاحظتك، أو احفظ آيات محددة من النص العثماني."
                        } else {
                            "Use the 3 Mushaf ribbons above, tap 📌 inside Medina Mushaf to bookmark a full page with notes, or bookmark specific verses in the Uthmani reader."
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewPageBookmarkCard(
    bookmark: Bookmark,
    isArabic: Boolean,
    isDark: Boolean,
    onOpenMushafPage: ((Int) -> Unit)?,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    val formattedDate = remember(bookmark.createdAtMillis) {
        try {
            SimpleDateFormat("yyyy/MM/dd - hh:mm a", Locale.getDefault()).format(Date(bookmark.createdAtMillis))
        } catch (_: Exception) {
            ""
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onOpenMushafPage != null) {
                onOpenMushafPage?.invoke(bookmark.pageNumber)
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF6D28D9)
                    ) {
                        Text(
                            text = if (isArabic) "ص ${QuranOfflineRepository.toArabicDigits(bookmark.pageNumber)}" else "p.${bookmark.pageNumber}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = if (bookmark.surahName.isNotBlank()) "سورة ${bookmark.surahName}" else "${if (isArabic) "سورة" else "Surah"} ${bookmark.surahId}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) GoldAccentLight else EmeraldPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = if (isArabic) "نسخ" else "Copy",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = if (isArabic) "حذف" else "Delete",
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (bookmark.note.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF6D28D9).copy(alpha = 0.1f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "📌 ${bookmark.note}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8))
                )
                if (onOpenMushafPage != null) {
                    Button(
                        onClick = { onOpenMushafPage(bookmark.pageNumber) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isArabic) "فتح في مصحف المدينة 📖" else "Open in Mushaf 📖",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VerseBookmarkCard(
    bookmark: Bookmark,
    isArabic: Boolean,
    isDark: Boolean,
    onNavigateToAyah: ((Int, Int) -> Unit)?,
    onOpenMushafPage: ((Int) -> Unit)?,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    val formattedDate = remember(bookmark.createdAtMillis) {
        try {
            SimpleDateFormat("yyyy/MM/dd - hh:mm a", Locale.getDefault()).format(Date(bookmark.createdAtMillis))
        } catch (_: Exception) {
            ""
        }
    }
    val resolvedMushafPage = remember(bookmark.pageNumber, bookmark.surahId) {
        if (bookmark.pageNumber in 1..604) bookmark.pageNumber
        else MushafDatabase.getSurahPageRange(bookmark.surahId).first
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onNavigateToAyah != null) {
                onNavigateToAyah?.invoke(bookmark.surahId, bookmark.ayahNumber)
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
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
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (bookmark.surahName.isNotEmpty()) {
                            "${bookmark.surahName} • ${if (isArabic) "آية" else "Ayah"} ${bookmark.ayahNumber}"
                        } else {
                            "${if (isArabic) "سورة رقم" else "Surah"} ${bookmark.surahId} • ${if (isArabic) "آية" else "Ayah"} ${bookmark.ayahNumber}"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) GoldAccentLight else EmeraldPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row {
                    if (!bookmark.ayahText.isNullOrBlank()) {
                        IconButton(
                            onClick = onCopy,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                Icons.Default.ContentCopy,
                                contentDescription = if (isArabic) "نسخ" else "Copy",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = if (isArabic) "حذف" else "Delete",
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (!bookmark.ayahText.isNullOrBlank()) {
                val formattedAyah = remember(bookmark.ayahText) {
                    QuranOfflineRepository.formatUthmaniForFont(bookmark.ayahText, "uthmani")
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "$formattedAyah ${QuranOfflineRepository.formatMedinaVerseMarker(bookmark.ayahNumber)}",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = UthmaniFontFamily,
                        fontSize = 20.sp,
                        lineHeight = 34.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Right,
                        textDirection = TextDirection.Rtl
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (bookmark.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GoldAccent.copy(alpha = 0.12f),
                    border = BorderStroke(0.7.dp, GoldAccent.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "📝 ${bookmark.note}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.5.sp,
                            lineHeight = 19.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            if (formattedDate.isNotEmpty()) {
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8))
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (onNavigateToAyah != null) {
                    OutlinedButton(
                        onClick = { onNavigateToAyah(bookmark.surahId, bookmark.ayahNumber) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isArabic) "النص العثماني" else "Uthmani Text",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (onOpenMushafPage != null) {
                    Button(
                        onClick = { onOpenMushafPage(resolvedMushafPage) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isArabic) "مصحف المدينة (ص $resolvedMushafPage)" else "Mushaf (p.$resolvedMushafPage)",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyBookmarkHintCard(
    title: String,
    body: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(GoldAccent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Bookmark,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(30.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            )
        }
    }
}
