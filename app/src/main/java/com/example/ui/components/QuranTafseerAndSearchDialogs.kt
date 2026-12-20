package com.example.ui.components

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.PageTafseerEntry
import com.example.data.PageTafseerResult
import com.example.data.QuranOfflineRepository
import com.example.data.QuranSearchResult
import com.example.data.QuranTafseerAndSearchDatabase
import com.example.data.QuranTafseerRepository
import com.example.data.TafseerEdition
import com.example.ui.screens.MushafDatabase
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.UthmaniFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun QuranTafseerDialog(
    pageNumber: Int,
    isArabic: Boolean,
    onDismiss: () -> Unit,
    focusSurahId: Int? = null,
    focusAyahNumber: Int? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedEdition by remember {
        mutableStateOf(if (isArabic) TafseerEdition.MUYASSAR else TafseerEdition.SAHIH_INTL)
    }
    var reloadNonce by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var pageResult by remember { mutableStateOf<PageTafseerResult?>(null) }
    var isCachingSurah by remember { mutableStateOf(false) }
    var surahCacheProgress by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(pageNumber, selectedEdition, reloadNonce) {
        isLoading = true
        pageResult = QuranTafseerRepository.loadPageTafseer(
            context = context,
            pageNumber = pageNumber,
            edition = selectedEdition,
            forceRefresh = reloadNonce > 0
        )
        isLoading = false
    }

    LaunchedEffect(pageResult, focusSurahId, focusAyahNumber) {
        val entries = pageResult?.entries ?: return@LaunchedEffect
        if (focusAyahNumber != null && entries.isNotEmpty()) {
            val targetIdx = entries.indexOfFirst { entry ->
                (focusSurahId == null || entry.surahNumber == focusSurahId) &&
                    entry.ayahNumber == focusAyahNumber
            }
            if (targetIdx >= 0) {
                listState.scrollToItem(targetIdx)
            }
        }
    }

    val primarySurahNum = focusSurahId
        ?: pageResult?.entries?.firstOrNull()?.surahNumber
        ?: QuranTafseerAndSearchDatabase.getSurahInfoForPage(pageNumber).first
    val primarySurahMeta = remember(primarySurahNum) {
        MushafDatabase.SURAHS.find { it.id == primarySurahNum }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("tafseer_close_btn")
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = if (isArabic) "إغلاق" else "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isArabic) {
                                "تفسير آيات الصفحة ${QuranOfflineRepository.toArabicDigits(pageNumber)}"
                            } else {
                                "Tafseer • Page $pageNumber"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                        )
                        val cached = pageResult?.isCachedOffline == true
                        val fallback = pageResult?.isOfflineFallback == true
                        Text(
                            text = when {
                                isLoading -> if (isArabic) "جاري تحميل التفسير..." else "Loading Tafseer..."
                                cached -> if (isArabic) "محفوظ أوفلاين ✓ (${selectedEdition.titleAr})" else "Cached Offline ✓ (${selectedEdition.titleEn})"
                                fallback -> if (isArabic) "وضع مختصر بدون إنترنت" else "Limited Offline Mode"
                                else -> if (isArabic) "غير متصل — اضغط للتحديث" else "Offline — Tap retry"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (cached) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (cached) FontWeight.SemiBold else FontWeight.Normal
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Book,
                            contentDescription = if (isArabic) "التفسير" else "Tafseer",
                            tint = Color(0xFF8C6D15),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 3 Editions Selector Tabs
                val editions = TafseerEdition.values()
                TabRow(
                    selectedTabIndex = editions.indexOf(selectedEdition).coerceAtLeast(0),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    contentColor = EmeraldPrimary,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp))
                ) {
                    editions.forEach { edition ->
                        val isSel = selectedEdition == edition
                        Tab(
                            selected = isSel,
                            onClick = {
                                selectedEdition = edition
                                reloadNonce = 0
                            },
                            modifier = Modifier.testTag("tafseer_edition_${edition.name.lowercase()}"),
                            text = {
                                Text(
                                    text = if (isArabic) edition.titleAr else edition.titleEn,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 11.5.sp,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }

                // Quick Offline Cache Bar for current Surah
                if (primarySurahMeta != null) {
                    val (sStart, sEnd) = MushafDatabase.getSurahPageRange(primarySurahMeta.id)
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = EmeraldPrimary.copy(alpha = 0.07f),
                        border = BorderStroke(0.8.dp, EmeraldPrimary.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isCachingSurah) {
                                    surahCacheProgress
                                } else if (isArabic) {
                                    "سورة ${primarySurahMeta.nameAr} (${sEnd - sStart + 1} ص)"
                                } else {
                                    "${primarySurahMeta.nameEn} (${sEnd - sStart + 1} pages)"
                                },
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    if (!isCachingSurah) {
                                        isCachingSurah = true
                                        scope.launch {
                                            val saved = QuranTafseerRepository.downloadPagesForOffline(
                                                context = context,
                                                pages = sStart..sEnd,
                                                edition = selectedEdition,
                                                onProgress = { done, total ->
                                                    surahCacheProgress = if (isArabic) {
                                                        "جاري الحفظ $done / $total..."
                                                    } else {
                                                        "Saving $done / $total..."
                                                    }
                                                }
                                            )
                                            isCachingSurah = false
                                            reloadNonce++
                                            Toast.makeText(
                                                context,
                                                if (isArabic) "تم حفظ تفسير $saved صفحة أوفلاين ✓" else "Cached $saved pages offline ✓",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                },
                                enabled = !isCachingSurah,
                                modifier = Modifier.testTag("tafseer_cache_surah_btn")
                            ) {
                                Icon(
                                    imageVector = if (isCachingSurah) Icons.Default.Refresh else Icons.Default.CloudDownload,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isArabic) "حفظ السورة أوفلاين" else "Cache Surah",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    thickness = 0.8.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )

                TafseerEntriesBody(
                    isLoading = isLoading,
                    pageResult = pageResult,
                    selectedEdition = selectedEdition,
                    isArabic = isArabic,
                    focusSurahId = focusSurahId,
                    focusAyahNumber = focusAyahNumber,
                    listState = listState,
                    onRetry = { reloadNonce++ },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text(
                        text = if (isArabic) "إغلاق التفسير" else "Close",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun QuranTafseerBottomSheet(
    pageNumber: Int,
    isArabic: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    focusSurahId: Int? = null,
    focusAyahNumber: Int? = null
) {
    val context = LocalContext.current
    var selectedEdition by remember {
        mutableStateOf(if (isArabic) TafseerEdition.MUYASSAR else TafseerEdition.SAHIH_INTL)
    }
    var reloadNonce by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var pageResult by remember { mutableStateOf<PageTafseerResult?>(null) }
    val listState = rememberLazyListState()

    LaunchedEffect(pageNumber, selectedEdition, reloadNonce) {
        isLoading = true
        pageResult = QuranTafseerRepository.loadPageTafseer(
            context = context,
            pageNumber = pageNumber,
            edition = selectedEdition,
            forceRefresh = reloadNonce > 0
        )
        isLoading = false
    }

    LaunchedEffect(pageResult, focusSurahId, focusAyahNumber) {
        val entries = pageResult?.entries ?: return@LaunchedEffect
        if (focusAyahNumber != null && entries.isNotEmpty()) {
            val targetIdx = entries.indexOfFirst { entry ->
                (focusSurahId == null || entry.surahNumber == focusSurahId) &&
                    entry.ayahNumber == focusAyahNumber
            }
            if (targetIdx >= 0) {
                listState.scrollToItem(targetIdx)
            }
        }
    }

    Card(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight(0.54f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp, 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.Gray.copy(alpha = 0.4f))
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = if (isArabic) "إغلاق" else "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (isArabic) {
                            "تفسير آيات الصفحة ${QuranOfflineRepository.toArabicDigits(pageNumber)}"
                        } else {
                            "Tafseer • Page $pageNumber"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary,
                            fontSize = 15.sp
                        )
                    )
                    Text(
                        text = if (pageResult?.isCachedOffline == true) {
                            if (isArabic) "محفوظ أوفلاين ✓ (${selectedEdition.titleAr})" else "Cached Offline ✓"
                        } else {
                            if (isArabic) selectedEdition.titleAr else selectedEdition.titleEn
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(GoldAccent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Book,
                        contentDescription = if (isArabic) "التفسير" else "Tafseer",
                        tint = Color(0xFF8C6D15),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val editions = TafseerEdition.values()
            TabRow(
                selectedTabIndex = editions.indexOf(selectedEdition).coerceAtLeast(0),
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                contentColor = EmeraldPrimary,
                modifier = Modifier.clip(RoundedCornerShape(10.dp))
            ) {
                editions.forEach { edition ->
                    val isSel = selectedEdition == edition
                    Tab(
                        selected = isSel,
                        onClick = {
                            selectedEdition = edition
                            reloadNonce = 0
                        },
                        text = {
                            Text(
                                text = if (isArabic) edition.titleAr else edition.titleEn,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                thickness = 0.8.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            TafseerEntriesBody(
                isLoading = isLoading,
                pageResult = pageResult,
                selectedEdition = selectedEdition,
                isArabic = isArabic,
                focusSurahId = focusSurahId,
                focusAyahNumber = focusAyahNumber,
                listState = listState,
                onRetry = { reloadNonce++ },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TafseerEntriesBody(
    isLoading: Boolean,
    pageResult: PageTafseerResult?,
    selectedEdition: TafseerEdition,
    isArabic: Boolean,
    focusSurahId: Int?,
    focusAyahNumber: Int?,
    listState: androidx.compose.foundation.lazy.LazyListState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    if (isLoading && pageResult == null) {
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = EmeraldPrimary)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isArabic) "جاري تحميل تفسير الآيات..." else "Loading Ayah Tafseer...",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    val entries = pageResult?.entries ?: emptyList()
    if (entries.isEmpty()) {
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isArabic) "تعذّر تحميل بيانات الصفحة حالياً" else "Unable to load page data right now",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onRetry,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("tafseer_retry_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isArabic) "إعادة المحاولة" else "Retry")
                }
            }
        }
        return
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (pageResult != null && !pageResult.isCachedOffline && pageResult.errorMessage != null) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = GoldAccent.copy(alpha = 0.14f),
                border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isArabic) {
                            "الاتصال غير متوفر لتحميل التفسير الكامل لهذه الصفحة"
                        } else {
                            "Connect to internet once to cache full Tafseer for this page"
                        },
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onRetry,
                        modifier = Modifier.testTag("tafseer_retry_button")
                    ) {
                        Text(
                            text = if (isArabic) "تحديث ↻" else "Retry ↻",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = EmeraldPrimary
                        )
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                items = entries,
                key = { "${it.surahNumber}_${it.ayahNumber}" }
            ) { entry: PageTafseerEntry ->
                val isFocused = focusAyahNumber != null &&
                    (focusSurahId == null || entry.surahNumber == focusSurahId) &&
                    entry.ayahNumber == focusAyahNumber
                val editionName = if (isArabic) selectedEdition.titleAr else selectedEdition.titleEn
                val formattedAyah = remember(entry.ayahText) {
                    QuranOfflineRepository.formatUthmaniForFont(entry.ayahText, "uthmani")
                }
                val marker = remember(entry.ayahNumber) {
                    QuranOfflineRepository.formatMedinaVerseMarker(entry.ayahNumber)
                }
                val effectiveTafseer = entry.tafseerText.ifBlank {
                    if (isArabic) {
                        "التفسير الكامل لهذه الآية غير محفوظ محلياً بعد — اضغط «تحديث» عند توفر الإنترنت ليُحفظ على جهازك."
                    } else {
                        "Full Tafseer for this ayah isn't cached yet — tap Retry while online to save permanently."
                    }
                }

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isFocused) {
                            GoldAccent.copy(alpha = 0.08f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        }
                    ),
                    border = BorderStroke(
                        width = if (isFocused) 1.6.dp else 0.9.dp,
                        color = if (isFocused) GoldAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tafseer_entry_${entry.surahNumber}_${entry.ayahNumber}")
                ) {
                    Column(modifier = Modifier.padding(13.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = EmeraldPrimary.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = if (isArabic) {
                                            "سورة ${entry.surahNameAr} • آية ${QuranOfflineRepository.toArabicDigits(entry.ayahNumber)}"
                                        } else {
                                            "Surah ${entry.surahNameEn} : ${entry.ayahNumber}"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        color = EmeraldPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                if (isFocused) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = GoldAccent.copy(alpha = 0.22f)
                                    ) {
                                        Text(
                                            text = if (isArabic) "المختارة ✓" else "Selected ✓",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF92400E),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = {
                                        com.example.audio.QuranMushafAudioManager.ensureInitialized(context)
                                        val reciter = com.example.model.QuranRecitersDatabase.getReciter(
                                            com.example.audio.QuranMushafAudioManager.currentReciterKey.value
                                        )
                                        com.example.audio.QuranSurahAudioManager.playAyah(
                                            context = context,
                                            surahId = entry.surahNumber,
                                            surahName = entry.surahNameAr,
                                            ayahNumber = entry.ayahNumber,
                                            totalAyahs = MushafDatabase.getSurahTotalAyahs(entry.surahNumber),
                                            reciterId = reciter.id,
                                            reciterName = reciter.nameAr
                                        )
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = EmeraldPrimary,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = if (isArabic) "🔊 استماع" else "🔊 Play",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }

                                Surface(
                                    onClick = {
                                        com.example.util.DuaImageShareHelper.shareDuaAsImage(
                                            context = context,
                                            title = "سورة ${entry.surahNameAr} • الآية ${QuranOfflineRepository.toArabicDigits(entry.ayahNumber)}",
                                            arabicText = "﴿ ${entry.ayahText} ﴾",
                                            sourceOrVirtue = "[$editionName]: $effectiveTafseer"
                                        )
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = GoldAccent,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = if (isArabic) "🎨 بطاقة" else "🎨 Card",
                                        color = Color(0xFF051324),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.5.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        clipboardManager.setText(
                                            AnnotatedString("${entry.ayahText}\n\n[$editionName]:\n$effectiveTafseer")
                                        )
                                        Toast.makeText(
                                            context,
                                            if (isArabic) "تم نسخ الآية وتفسيرها 📋" else "Copied ayah & tafseer 📋",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        Icons.Default.ContentCopy,
                                        contentDescription = if (isArabic) "نسخ" else "Copy",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(
                                                Intent.EXTRA_TEXT,
                                                "﴿ ${entry.ayahText} ﴾\n\n[$editionName]:\n$effectiveTafseer\n\n[سورة ${entry.surahNameAr} - الآية ${entry.ayahNumber}]"
                                            )
                                        }
                                        context.startActivity(
                                            Intent.createChooser(
                                                shareIntent,
                                                if (isArabic) "مشاركة التفسير" else "Share Tafseer"
                                            )
                                        )
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        Icons.Default.Share,
                                        contentDescription = if (isArabic) "مشاركة" else "Share",
                                        tint = EmeraldPrimary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "$formattedAyah $marker",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = UthmaniFontFamily,
                                fontSize = 19.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 32.sp,
                                textAlign = TextAlign.Right,
                                textDirection = TextDirection.Rtl
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.6.dp, GoldAccent.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "📖 $editionName:",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF92400E)
                                    )
                                    if (pageResult?.isCachedOffline == true) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = EmeraldPrimary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = effectiveTafseer,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 23.sp,
                                        textAlign = if (selectedEdition.isRtlText) TextAlign.Right else TextAlign.Left,
                                        textDirection = if (selectedEdition.isRtlText) TextDirection.Rtl else TextDirection.Ltr
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        if (entry.virtueOrNotes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = EmeraldPrimary.copy(alpha = 0.08f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "✨ ${entry.virtueOrNotes}",
                                    fontSize = 11.5.sp,
                                    color = EmeraldPrimary,
                                    lineHeight = 17.sp,
                                    textAlign = if (isArabic) TextAlign.Right else TextAlign.Left,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuranSearchDialog(
    isArabic: Boolean,
    onNavigateToPage: (Int) -> Unit,
    onDismiss: () -> Unit,
    initialQuery: String = "",
    onNavigateToResult: ((QuranSearchResult) -> Unit)? = null
) {
    val context = LocalContext.current
    var searchQuery by remember(initialQuery) { mutableStateOf(initialQuery) }
    var searchResults by remember { mutableStateOf<List<QuranSearchResult>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }

    LaunchedEffect(searchQuery) {
        val trimmed = searchQuery.trim()
        if (trimmed.length < 2) {
            searchResults = emptyList()
            isSearching = false
        } else {
            isSearching = true
            delay(160)
            val fullResults = runCatching {
                com.example.data.QuranOfflineRepository.searchAllAyahs(context, trimmed)
            }.getOrDefault(emptyList())
            searchResults = fullResults.ifEmpty {
                QuranTafseerAndSearchDatabase.searchQuran(trimmed)
            }
            isSearching = false
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }

                    Text(
                        text = if (isArabic) "البحث النصي والصوتي في القرآن 🔍" else "Text & Voice Search in Quran 🔍",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary
                        )
                    )

                    Spacer(modifier = Modifier.size(36.dp))
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Search field with Arabic Voice Search Mic button
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (isArabic) "اكتب أو انطق كلمة أو آية أو سورة..." else "Type or speak word, verse, or surah...",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = EmeraldPrimary)
                    },
                    trailingIcon = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
                                }
                            }
                            ArabicVoiceSearchMicButton(
                                isArabic = isArabic,
                                promptAr = "انطق اسم السورة أو جزءاً من الآية الكريمة...",
                                promptEn = "Speak Surah name or verse snippet...",
                                testTag = "mushaf_voice_search_mic_btn",
                                onResult = { spoken -> searchQuery = spoken }
                            )
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Status text
                if (searchQuery.trim().isNotEmpty() && searchQuery.trim().length < 2) {
                    Text(
                        text = if (isArabic) "أدخل حرفين على الأقل للبحث" else "Type at least 2 characters",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                } else if (searchQuery.trim().length >= 2) {
                    Text(
                        text = when {
                            isSearching -> if (isArabic) "جاري البحث في آيات القرآن الكريم..." else "Searching all verses..."
                            isArabic -> "تم العثور على ${com.example.data.QuranOfflineRepository.toArabicDigits(searchResults.size)} آية"
                            else -> "Found ${searchResults.size} verses"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Results list
                if (!isSearching && searchResults.isEmpty() && searchQuery.trim().length >= 2) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isArabic) "لم يتم العثور على نتائج مطابقة\nجرب البحث بكلمة أخرى" else "No matching results found.\nTry another keyword",
                            textAlign = TextAlign.Center,
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(searchResults) { result ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onNavigateToResult?.invoke(result)
                                        onNavigateToPage(result.pageNumber)
                                        onDismiss()
                                    }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isArabic) "سورة ${result.surahNameAr} (الآية ${result.ayahNumber})" else "Surah ${result.surahNameEn} (Ayah ${result.ayahNumber})",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = EmeraldPrimary
                                        )

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(GoldAccent.copy(alpha = 0.2f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (isArabic) "انتقال للصفحة ${result.pageNumber} 📖" else "Go to page ${result.pageNumber} 📖",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = Color(0xFF8C6D15)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = result.text,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 15.sp,
                                            color = Color(0xFF1E293B),
                                            lineHeight = 25.sp,
                                            textAlign = TextAlign.Start,
                                            textDirection = TextDirection.Rtl
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64748B)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = if (isArabic) "إغلاق" else "Close", color = Color.White)
                }
            }
        }
    }
}
