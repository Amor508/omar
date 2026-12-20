package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.RealAzkarAudioManager
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.QuranRecitersDatabase
import com.example.ui.components.UnifiedScreenHeader
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

private data class StorageCategoryStat(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val icon: ImageVector,
    val directories: List<File>,
    val bytes: Long,
    val fileCount: Int,
    val accent: Color
)

@Composable
fun OfflineManagerScreen(
    settings: AppSettings,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isArabic = settings.language == AppLanguage.ARABIC
    val isDark = settings.isDarkTheme

    var stats by remember { mutableStateOf<List<StorageCategoryStat>>(emptyList()) }
    var totalBytes by remember { mutableLongStateOf(0L) }
    var isScanning by remember { mutableStateOf(true) }
    var refreshNonce by remember { mutableIntStateOf(0) }

    val globalDlState by com.example.service.OfflineDownloadNotificationManager.state.collectAsState()
    val isDownloading = globalDlState.isDownloading
    val downloadLabel = if (globalDlState.subtitle.isNotBlank()) "${globalDlState.title} • ${globalDlState.subtitle}" else globalDlState.title
    val downloadProgress = globalDlState.progress
    var categoryToConfirmClear by remember { mutableStateOf<StorageCategoryStat?>(null) }
    var showMushafDownloadManager by remember { mutableStateOf(false) }
    var showAllRecitersDialog by remember { mutableStateOf(false) }
    var reciterDialogQuery by remember { mutableStateOf("") }
    var audioAudit by remember {
        mutableStateOf<com.example.audio.CustomUserAudioHelper.CustomAudioAuditReport?>(null)
    }

    val allReciters = remember { QuranRecitersDatabase.RECITERS }
    var selectedReciter by remember {
        mutableStateOf(
            com.example.audio.QuranMushafAudioManager.ensureInitialized(context).let {
                QuranRecitersDatabase.getReciter(com.example.audio.QuranMushafAudioManager.currentReciterKey.value)
            }
        )
    }
    var downloadedSurahCountsByReciter by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }

    LaunchedEffect(refreshNonce, showMushafDownloadManager, globalDlState.isDownloading, globalDlState.completedNonce, settings) {
        isScanning = true
        val (computed, auditReport, reciterCounts) = withContext(Dispatchers.IO) {
            val scanned = scanOfflineStorage(context)
            val audit = com.example.audio.CustomUserAudioHelper.auditCustomAudioStorage(context, settings)
            val counts = allReciters.associate { reciter ->
                reciter.id to com.example.audio.QuranSurahAudioManager.getDownloadedSurahsCount(context, reciter.id)
            }
            Triple(scanned, audit, counts)
        }
        stats = computed
        audioAudit = auditReport
        downloadedSurahCountsByReciter = reciterCounts
        totalBytes = computed.sumOf { it.bytes } + auditReport.totalBytes
        isScanning = false
    }

    fun startSurahPackDownload(packTitleAr: String, packTitleEn: String, surahIds: List<Int>) {
        if (isDownloading) return
        val reciter = selectedReciter
        Toast.makeText(
            context,
            if (isArabic) "بدأ تحميل $packTitleAr بصوت ${reciter.nameAr} في شريط الإشعارات 📥"
            else "Started $packTitleEn (${reciter.nameEn}) in notification bar 📥",
            Toast.LENGTH_SHORT
        ).show()
        com.example.service.OfflineDownloadNotificationManager.startSurahsPackDownload(
            context = context,
            reciter = reciter,
            surahIds = surahIds,
            packTitleAr = packTitleAr,
            packTitleEn = packTitleEn,
            isArabic = isArabic
        )
    }

    fun startAzkarRealVoicePackDownload() {
        if (isDownloading) return
        Toast.makeText(
            context,
            if (isArabic) "بدأ تحميل حزمة الأذكار في شريط الإشعارات 📥 (يستمر بالخلفية)"
            else "Started Azkar pack download in notification bar 📥",
            Toast.LENGTH_SHORT
        ).show()
        com.example.service.OfflineDownloadNotificationManager.startAzkarRealVoicePackDownload(
            context = context,
            isArabic = isArabic
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        UnifiedScreenHeader(
            title = if (isArabic) "مدير التنزيلات والمساحة" else "Offline Storage Manager",
            subtitle = if (isArabic) "إدارة الملفات المحفوظة للعمل بدون إنترنت" else "Manage offline Quran & Azkar audio",
            isArabic = isArabic,
            isDark = isDark,
            leadingIcon = Icons.Default.Storage,
            onBack = onBack,
            backTestTag = "offline_manager_back_button",
            trailingContent = {
                IconButton(
                    onClick = { refreshNonce++ },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("offline_manager_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = if (isArabic) "تحديث المساحة" else "Refresh Storage",
                        tint = GoldAccent
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Total Storage Hero Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(EmeraldPrimaryDark, EmeraldPrimary)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) "إجمالي المساحة المحفوظة أوفلاين" else "Total Offline Storage Used",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (isScanning) "..." else formatBytesSize(totalBytes, isArabic),
                                    color = GoldAccentLight,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val totalFiles = stats.sumOf { it.fileCount }
                                Text(
                                    text = if (isArabic) "$totalFiles ملف محفوظ يعمل بدون إنترنت" else "$totalFiles files ready offline",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 11.5.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FolderZip,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Dedicated Medina Mushaf Download Manager Launch Card
            item {
                Card(
                    onClick = { showMushafDownloadManager = true },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0B223C)),
                    border = BorderStroke(1.2.dp, GoldAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_medina_mushaf_download_manager_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isArabic) "مدير تنزيلات مصحف المدينة الشريف 📖" else "Medina Mushaf Download Manager 📖",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.5.sp
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = if (isArabic) "تنزيل صفحات المصحف المصورة (٦٠٤ صفحة) والتلاوات الصوتية وختمة الحصري حسب الجزء أو كامل المصحف" else "Download printed pages (1-604) & page-by-page audio by Juz or full Mushaf",
                                    color = GoldAccentLight,
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GoldAccent
                        ) {
                            Text(
                                text = if (isArabic) "فتح 📥" else "Open 📥",
                                color = Color(0xFF071F17),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Active Download Progress Card
            if (isDownloading) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.2.dp, GoldAccent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    CircularProgressIndicator(
                                        color = GoldAccent,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = downloadLabel,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        com.example.service.OfflineDownloadNotificationManager.cancelActiveDownload(context)
                                    }
                                ) {
                                    Text(
                                        text = if (isArabic) "إلغاء" else "Cancel",
                                        color = Color(0xFFDC2626),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { downloadProgress.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = GoldAccent,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }

            // All Reciters Selector Card (All 25 Reciters)
            item {
                val downloadedSurahsCount = downloadedSurahCountsByReciter[selectedReciter.id] ?: 0
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("offline_reciter_selector_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) {
                                        "قارئ التنزيلات المختار (${allReciters.size} قارئاً) 🎙️"
                                    } else {
                                        "Selected Reciter (${allReciters.size} Available) 🎙️"
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    color = if (isDark) GoldAccentLight else EmeraldPrimary
                                )
                                Text(
                                    text = if (isArabic) {
                                        "${selectedReciter.nameAr} • محفوظ: $downloadedSurahsCount / ١١٤ سورة"
                                    } else {
                                        "${selectedReciter.nameEn} • Saved: $downloadedSurahsCount / 114 surahs"
                                    },
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            TextButton(
                                onClick = { showAllRecitersDialog = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("offline_open_all_reciters_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.People,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isArabic) "عرض الكل (${allReciters.size})" else "All (${allReciters.size})",
                                    color = GoldAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(allReciters, key = { it.id }) { reciter ->
                                val isSel = selectedReciter.id == reciter.id
                                val recCount = downloadedSurahCountsByReciter[reciter.id] ?: 0
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSel) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSel) GoldAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier
                                        .width(156.dp)
                                        .clickable { selectedReciter = reciter }
                                        .testTag("offline_reciter_chip_${reciter.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(text = reciter.avatarEmoji, fontSize = 18.sp)
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = if (isArabic) reciter.nameAr else reciter.nameEn,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            lineHeight = 14.sp,
                                            color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (isArabic) "$recCount / ١١٤ سورة" else "$recCount / 114",
                                            fontSize = 9.5.sp,
                                            color = if (isSel) GoldAccentLight else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 1-Tap Offline Packs Section
            item {
                Text(
                    text = if (isArabic) {
                        "حزم التحميل السريع بصوت ${selectedReciter.nameAr}"
                    } else {
                        "1-Tap Offline Packs • ${selectedReciter.nameEn}"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) GoldAccentLight else EmeraldPrimary
                    ),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item {
                OfflinePackCard(
                    title = if (isArabic) "حزمة الأذكار اليومية بالصوت الحقيقي 🎙️" else "Daily Azkar Real Human Voice Pack 🎙️",
                    subtitle = if (isArabic) "أذكار الصباح والمساء والنوم والرقية وآية الكرسي والمعوذات بصوت العفاسي والدريهم" else "Morning, Evening, Sleep, Ruqyah & Quranic verses",
                    buttonText = if (isArabic) "تحميل حزمة الأذكار" else "Download Azkar Pack",
                    enabled = !isDownloading,
                    testTag = "offline_download_azkar_pack_btn",
                    onClick = { startAzkarRealVoicePackDownload() }
                )
            }

            item {
                OfflinePackCard(
                    title = if (isArabic) "حزمة السور المختارة (${selectedReciter.nameAr}) 📖" else "Essential Surahs (${selectedReciter.nameEn}) 📖",
                    subtitle = if (isArabic) "الكهف • يس • الرحمن • الواقعة • الملك • السجدة • الدخان (7 سور)" else "Al-Kahf, Ya-Sin, Ar-Rahman, Al-Waqiah, Al-Mulk, As-Sajdah, Ad-Dukhan",
                    buttonText = if (isArabic) "تحميل السور المختارة" else "Download Essential Surahs",
                    enabled = !isDownloading,
                    testTag = "offline_download_essential_surahs_btn",
                    onClick = {
                        startSurahPackDownload(
                            "حزمة السور المختارة",
                            "Essential Surahs Pack",
                            listOf(18, 32, 36, 44, 55, 56, 67)
                        )
                    }
                )
            }

            item {
                OfflinePackCard(
                    title = if (isArabic) "حزمة جزء عمّ كامل (37 سورة — ${selectedReciter.nameAr}) 🎧" else "Full Juz Amma (37 Surahs — ${selectedReciter.nameEn}) 🎧",
                    subtitle = if (isArabic) "من سورة النبأ إلى سورة الناس جاهزة للحفظ والاستماع بدون إنترنت" else "Surahs 78–114 ready for memorization & offline listening",
                    buttonText = if (isArabic) "تحميل جزء عمّ" else "Download Juz Amma",
                    enabled = !isDownloading,
                    testTag = "offline_download_juz_amma_btn",
                    onClick = {
                        startSurahPackDownload(
                            "حزمة جزء عمّ",
                            "Juz Amma Pack",
                            (78..114).toList()
                        )
                    }
                )
            }

            item {
                val selectedCount = downloadedSurahCountsByReciter[selectedReciter.id] ?: 0
                val remainingCount = (114 - selectedCount).coerceIn(0, 114)
                if (selectedCount in 1..113) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = GoldAccent.copy(alpha = if (isDark) 0.14f else 0.10f)
                        ),
                        border = BorderStroke(1.2.dp, GoldAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("offline_remaining_surahs_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (isArabic) {
                                    "استكمال المصحف للقارئ (${selectedReciter.nameAr}) ⚡"
                                } else {
                                    "Complete Missing Surahs (${selectedReciter.nameEn}) ⚡"
                                },
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = if (isDark) GoldAccentLight else Color(0xFF8C6D15)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isArabic) {
                                    "لديك $selectedCount سورة محفوظة بالفعل — تبقّى $remainingCount سورة فقط لاكتمال المصحف كاملاً"
                                } else {
                                    "$selectedCount surahs already saved — only $remainingCount surahs left to complete"
                                },
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    if (!isDownloading) {
                                        scope.launch {
                                            val missingIds = withContext(Dispatchers.IO) {
                                                (1..114).filter { id ->
                                                    !com.example.audio.QuranSurahAudioManager.isSurahDownloaded(
                                                        context,
                                                        selectedReciter.id,
                                                        id
                                                    )
                                                }
                                            }
                                            if (missingIds.isNotEmpty()) {
                                                startSurahPackDownload(
                                                    "استكمال السور المتبقية (${missingIds.size})",
                                                    "Complete Remaining (${missingIds.size} Surahs)",
                                                    missingIds
                                                )
                                            } else {
                                                refreshNonce++
                                            }
                                        }
                                    }
                                },
                                enabled = !isDownloading,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    contentColor = Color(0xFF051324)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("offline_download_remaining_surahs_btn")
                            ) {
                                Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isArabic) "تنزيل السور المتبقية فقط ($remainingCount)" else "Download Only Remaining ($remainingCount)",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                OfflinePackCard(
                    title = if (isArabic) "القرآن الكريم كاملاً (١١٤ سورة — ${selectedReciter.nameAr}) 🕌" else "Full Quran (114 Surahs — ${selectedReciter.nameEn}) 🕌",
                    subtitle = if (isArabic) "تنزيل جميع سور القرآن الكريم كاملة لهذا القارئ للاستماع المستمر بدون إنترنت" else "Download all 114 surahs for offline listening",
                    buttonText = if (isArabic) "تحميل المصحف كاملاً لهذا القارئ" else "Download All 114 Surahs",
                    enabled = !isDownloading,
                    testTag = "offline_download_full_quran_btn",
                    onClick = {
                        startSurahPackDownload(
                            "القرآن الكريم كاملاً",
                            "Full Quran (114 Surahs)",
                            (1..114).toList()
                        )
                    }
                )
            }

            // Offline Voice Audit & Orphan Custom Audio Cleanup Card
            item {
                val report = audioAudit
                val orphanCount = report?.orphanFiles?.size ?: 0
                val orphanBytes = report?.orphanBytes ?: 0L
                val activeCustomCount = report?.activeFilesCount ?: 0

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, if (orphanCount > 0) GoldAccent else EmeraldPrimary.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("offline_audio_audit_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(GoldAccent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.GraphicEq,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = if (isArabic) "تدقيق الصوتيات وتنظيف غير المستخدم" else "Audio Audit & Unused Cleanup",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isArabic) {
                                            "٥٣ صوتاً أساسياً مدمجة بالرّزمة • مفعّل من ملفاتك: $activeCustomCount"
                                        } else {
                                            "53 built-in offline voices • Active custom files: $activeCustomCount"
                                        },
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (orphanCount > 0) GoldAccent.copy(alpha = 0.22f) else EmeraldPrimary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = if (orphanCount > 0) {
                                        if (isArabic) "$orphanCount مهملة" else "$orphanCount unused"
                                    } else {
                                        if (isArabic) "نظيف ✓" else "Clean ✓"
                                    },
                                    color = if (orphanCount > 0) GoldAccent else EmeraldPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (orphanCount > 0) {
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        val removed = withContext(Dispatchers.IO) {
                                            com.example.audio.CustomUserAudioHelper.cleanupUnusedCustomAudio(context, settings)
                                        }
                                        Toast.makeText(
                                            context,
                                            if (isArabic) "تم تنظيف $removed ملف صوتي غير مستخدم مع الإبقاء على أصوات صلواتك ✓"
                                            else "Removed $removed unused audio files safely ✓",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        refreshNonce++
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, GoldAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("offline_cleanup_orphans_btn")
                            ) {
                                Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isArabic) {
                                        "حذف $orphanCount ملف غير مستخدم (${formatBytesSize(orphanBytes, true)})"
                                    } else {
                                        "Remove $orphanCount Unused Files (${formatBytesSize(orphanBytes, false)})"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (isDark) GoldAccentLight else GoldAccent
                                )
                            }
                        }
                    }
                }
            }

            // Storage Breakdown Header
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isArabic) "تفاصيل المساحة المستخدمة وتنظيف الكاش" else "Storage Breakdown & Cache Cleanup",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) GoldAccentLight else EmeraldPrimary
                    )
                )
            }

            items(stats, key = { it.id }) { stat ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(stat.accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = stat.icon,
                                contentDescription = null,
                                tint = stat.accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) stat.titleAr else stat.titleEn,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isArabic) {
                                    "${formatBytesSize(stat.bytes, true)} • ${stat.fileCount} ملف"
                                } else {
                                    "${formatBytesSize(stat.bytes, false)} • ${stat.fileCount} files"
                                },
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (stat.bytes > 0L) {
                            IconButton(
                                onClick = { categoryToConfirmClear = stat },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = if (isArabic) "مسح" else "Clear",
                                    tint = Color(0xFFDC2626)
                                )
                            }
                        }
                    }
                }
            }

            if (totalBytes > 0L) {
                item {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                withContext(Dispatchers.IO) {
                                    stats.forEach { cat -> cat.directories.forEach { clearDirectoryContents(it) } }
                                }
                                Toast.makeText(
                                    context,
                                    if (isArabic) "تم تنظيف جميع الملفات المؤقتة بنجاح ✓" else "Cleared all offline caches ✓",
                                    Toast.LENGTH_SHORT
                                ).show()
                                refreshNonce++
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFFDC2626).copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("offline_clear_all_cache_btn")
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = Color(0xFFDC2626))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isArabic) "تنظيف جميع الملفات المحفوظة لتوفير المساحة" else "Clear All Cached Media",
                            color = Color(0xFFDC2626),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    categoryToConfirmClear?.let { target ->
        AlertDialog(
            onDismissRequest = { categoryToConfirmClear = null },
            title = {
                Text(
                    text = if (isArabic) "تأكيد المسح" else "Confirm Clear",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isArabic) {
                        "هل تريد حذف ملفات «${target.titleAr}» (${formatBytesSize(target.bytes, true)}) لتوفير مساحة على هاتفك؟ يمكنك إعادة تحميلها في أي وقت."
                    } else {
                        "Delete cached files in ${target.titleEn} (${formatBytesSize(target.bytes, false)})? You can re-download anytime."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val dirs = target.directories
                        categoryToConfirmClear = null
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                dirs.forEach { clearDirectoryContents(it) }
                            }
                            refreshNonce++
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text(if (isArabic) "حذف الآن" else "Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { categoryToConfirmClear = null }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }

    if (showMushafDownloadManager) {
        com.example.ui.components.MushafDownloadManagerDialog(
            isArabic = isArabic,
            isDark = isDark,
            onDismiss = { showMushafDownloadManager = false }
        )
    }

    if (showAllRecitersDialog) {
        val dialogFilteredReciters = remember(reciterDialogQuery, allReciters) {
            val q = reciterDialogQuery.trim()
            if (q.isBlank()) allReciters
            else allReciters.filter { r ->
                r.nameAr.contains(q, ignoreCase = true) ||
                    r.nameEn.contains(q, ignoreCase = true) ||
                    r.styleAr.contains(q, ignoreCase = true)
            }
        }
        Dialog(
            onDismissRequest = { showAllRecitersDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .fillMaxHeight(0.84f),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) "جميع القراء (${allReciters.size} قارئاً)" else "All Reciters (${allReciters.size})",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isArabic) "اختر أي قارئ لتحميل سوره أو حزمه أوفلاين" else "Select any reciter for offline downloads",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { showAllRecitersDialog = false },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.Close, contentDescription = if (isArabic) "إغلاق" else "Close")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = reciterDialogQuery,
                        onValueChange = { reciterDialogQuery = it },
                        placeholder = {
                            Text(
                                text = if (isArabic) "ابحث باسم الشيخ..." else "Search reciter...",
                                fontSize = 12.5.sp
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccent) },
                        trailingIcon = {
                            if (reciterDialogQuery.isNotEmpty()) {
                                IconButton(onClick = { reciterDialogQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = if (isArabic) "مسح" else "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("offline_all_reciters_search_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(dialogFilteredReciters, key = { it.id }) { reciter ->
                            val isSel = selectedReciter.id == reciter.id
                            val recCount = downloadedSurahCountsByReciter[reciter.id] ?: 0
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSel) EmeraldPrimary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                border = BorderStroke(
                                    if (isSel) 1.5.dp else 0.8.dp,
                                    if (isSel) GoldAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedReciter = reciter
                                        showAllRecitersDialog = false
                                    }
                                    .testTag("offline_dialog_reciter_${reciter.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(reciter.avatarEmoji, fontSize = 22.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isArabic) reciter.nameAr else reciter.nameEn,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (isArabic) "${reciter.styleAr} • محفوظ $recCount/١١٤" else "${reciter.styleEn} • Saved $recCount/114",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (isSel) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = if (isArabic) "محدد" else "Selected",
                                            tint = GoldAccent,
                                            modifier = Modifier.size(20.dp)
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
}

@Composable
private fun OfflinePackCard(
    title: String,
    subtitle: String,
    buttonText: String,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.9.dp, GoldAccent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 17.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onClick,
                enabled = enabled,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .testTag(testTag)
            ) {
                Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = buttonText, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
            }
        }
    }
}

private fun scanOfflineStorage(context: Context): List<StorageCategoryStat> {
    val definitions = listOf(
        Triple(
            "mushaf_printed_pages",
            "صفحات مصحف المدينة المصورة (٦٠٤ صفحة)" to "Medina Mushaf Printed Pages (1-604)",
            Triple(
                Icons.Default.MenuBook,
                Color(0xFF059669),
                listOf(
                    File(context.filesDir, "mushaf_pages"),
                    File(context.cacheDir, "image_cache")
                )
            )
        ),
        Triple(
            "mushaf_audio",
            "صوتيات صفحات المصحف والآيات" to "Mushaf Page & Ayah Audio",
            Triple(
                Icons.Default.Headphones,
                Color(0xFF7C3AED),
                listOf(
                    File(context.filesDir, "quran_offline"),
                    File(context.filesDir, "quran_offline_ayahs"),
                    File(context.filesDir, "quran_ayat_timings")
                )
            )
        ),
        Triple(
            "quran_surahs",
            "تلاوات السور الكاملة والقرّاء" to "Downloaded Full Quran Surahs",
            Triple(Icons.Default.Headphones, Color(0xFF1D4ED8), listOf(File(context.filesDir, "quran_surahs")))
        ),
        Triple(
            "tajweed_and_kids",
            "صوتيات التجويد وركن الطفل المسلم" to "Tajweed & Kids Surahs Audio",
            Triple(
                Icons.Default.GraphicEq,
                Color(0xFF0EA5E9),
                listOf(
                    File(context.filesDir, "tajweed_audio"),
                    File(context.cacheDir, "tajweed_recordings"),
                    File(context.filesDir, "kids_surahs")
                )
            )
        ),
        Triple(
            "azkar_real",
            "صوتيات الأذكار الحقيقية" to "Real Human Azkar Audio",
            Triple(Icons.Default.GraphicEq, Color(0xFF0F766E), listOf(File(context.filesDir, "azkar_real_audio")))
        ),
        Triple(
            "adhan_sounds",
            "أصوات الأذان والتواشيح" to "Adhan & Tawashih Audio",
            Triple(
                Icons.Default.NotificationsActive,
                Color(0xFFD97706),
                listOf(
                    File(context.cacheDir, "downloaded_sounds"),
                    File(context.filesDir, "custom_adhan")
                )
            )
        ),
        Triple(
            "quran_tafseer_cache",
            "تفسير القرآن المحفوظ أوفلاين (الميسر / الجلالين)" to "Offline Quran Tafseer Cache",
            Triple(
                Icons.Default.MenuBook,
                Color(0xFF0D9488),
                listOf(com.example.data.QuranTafseerRepository.getCacheRootDir(context))
            )
        ),
        Triple(
            "shared_cards_cache",
            "ذاكرة البطاقات الإسلامية المؤقتة" to "Shared Islamic Cards Cache",
            Triple(
                Icons.Default.Image,
                Color(0xFFEC4899),
                listOf(File(context.cacheDir, "shared_images"))
            )
        )
    )

    return definitions.map { (id, titles, meta) ->
        var bytes = 0L
        var count = 0
        meta.third.forEach { dir ->
            val (b, c) = measureDir(dir)
            bytes += b
            count += c
        }
        StorageCategoryStat(
            id = id,
            titleAr = titles.first,
            titleEn = titles.second,
            subtitleAr = "",
            subtitleEn = "",
            icon = meta.first,
            directories = meta.third,
            bytes = bytes,
            fileCount = count,
            accent = meta.second
        )
    }
}

private fun measureDir(file: File): Pair<Long, Int> {
    if (!file.exists()) return 0L to 0
    if (file.isFile) return file.length() to 1
    var bytes = 0L
    var count = 0
    file.listFiles()?.forEach { child ->
        val (b, c) = measureDir(child)
        bytes += b
        count += c
    }
    return bytes to count
}

private fun clearDirectoryContents(dir: File) {
    if (!dir.exists()) return
    dir.listFiles()?.forEach { child ->
        if (child.isDirectory) {
            clearDirectoryContents(child)
        }
        try { child.delete() } catch (_: Throwable) {}
    }
}

private fun formatBytesSize(bytes: Long, isArabic: Boolean): String {
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    return when {
        mb >= 1.0 -> String.format(Locale.US, "%.1f %s", mb, if (isArabic) "م.ب" else "MB")
        kb >= 1.0 -> String.format(Locale.US, "%.0f %s", kb, if (isArabic) "ك.ب" else "KB")
        else -> if (isArabic) "0 م.ب" else "0 MB"
    }
}

private fun downloadUrlToFile(urls: List<String>, target: File): Boolean {
    for (urlStr in urls) {
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 20_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "OmarIslamicApp/${com.example.BuildConfig.VERSION_NAME}")
            }
            if (conn.responseCode in 200..299) {
                val tmp = File(target.parentFile, "${target.name}.tmp")
                conn.inputStream.use { input ->
                    FileOutputStream(tmp).use { output ->
                        val buf = ByteArray(16 * 1024)
                        var read: Int
                        while (input.read(buf).also { read = it } != -1) {
                            output.write(buf, 0, read)
                        }
                    }
                }
                if (tmp.length() > 10_000L) {
                    if (target.exists()) target.delete()
                    tmp.renameTo(target)
                    return true
                } else {
                    tmp.delete()
                }
            }
        } catch (_: Throwable) {
        } finally {
            try { conn?.disconnect() } catch (_: Throwable) {}
        }
    }
    return false
}
