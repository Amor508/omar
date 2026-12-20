package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.QuranMushafAudioManager
import com.example.model.QuranReciter
import com.example.model.QuranRecitersDatabase
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.HapticHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

object MushafDownloadHelper {

    private val JUZ_START_PAGES = intArrayOf(
        1, 22, 42, 62, 82, 102, 121, 142, 162, 182,
        201, 222, 242, 262, 282, 302, 322, 342, 362, 382,
        402, 422, 442, 462, 482, 502, 522, 542, 562, 582
    )

    fun getJuzPageRange(juz: Int): IntRange {
        val idx = (juz - 1).coerceIn(0, 29)
        val start = JUZ_START_PAGES[idx]
        val end = if (idx < 29) JUZ_START_PAGES[idx + 1] - 1 else 604
        return start..end
    }

    fun getPagesDirectory(context: Context): File {
        return File(context.filesDir, "mushaf_pages").apply { mkdirs() }
    }

    fun getLocalPageImageFile(context: Context, page: Int): File {
        val formatted = String.format(Locale.US, "%03d", page.coerceIn(1, 604))
        return File(getPagesDirectory(context), "page$formatted.png")
    }

    fun isPageImageDownloaded(context: Context, page: Int): Boolean {
        val file = getLocalPageImageFile(context, page)
        return file.exists() && file.length() > 5_000L
    }

    fun getPageImageRemoteUrls(page: Int): List<String> {
        val formatted = String.format(Locale.US, "%03d", page.coerceIn(1, 604))
        return listOf(
            "https://files.quran.app/hafs/madani/width_1024/page$formatted.png",
            "https://cdn.jsdelivr.net/gh/GovarJabbar/Quran-PNG@master/$formatted.png",
            "https://fastly.jsdelivr.net/gh/GovarJabbar/Quran-PNG@master/$formatted.png",
            "https://raw.githubusercontent.com/GovarJabbar/Quran-PNG/master/$formatted.png"
        )
    }

    fun countDownloadedPageImages(context: Context): Pair<Int, Long> {
        val dir = getPagesDirectory(context)
        var count = 0
        var totalBytes = 0L
        for (p in 1..604) {
            val formatted = String.format(Locale.US, "%03d", p)
            val f = File(dir, "page$formatted.png")
            if (f.exists() && f.length() > 5_000L) {
                count++
                totalBytes += f.length()
            }
        }
        return count to totalBytes
    }

    fun isJuzImagesComplete(context: Context, juz: Int): Boolean {
        val range = getJuzPageRange(juz)
        for (p in range) {
            if (!isPageImageDownloaded(context, p)) return false
        }
        return true
    }

    fun getSurahIdsForPageRange(range: IntRange): List<Int> {
        val surahs = com.example.ui.screens.MushafDatabase.SURAHS
        val ids = linkedSetOf<Int>()
        val leadingSurah = surahs.lastOrNull { it.page <= range.first }
        if (leadingSurah != null) ids.add(leadingSurah.id)
        surahs.filter { it.page in range }.forEach { ids.add(it.id) }
        return if (ids.isEmpty()) listOf(1) else ids.toList().sorted()
    }

    private fun isSurahReciterPageDownloaded(context: Context, reciter: QuranReciter, page: Int): Boolean {
        val surahs = com.example.ui.screens.MushafDatabase.SURAHS
        val startingOnPage = surahs.filter { it.page == page }
        val activeSurahs = if (startingOnPage.isNotEmpty()) {
            startingOnPage
        } else {
            listOfNotNull(surahs.lastOrNull { it.page < page })
        }
        if (activeSurahs.isEmpty()) return false
        return activeSurahs.all {
            com.example.audio.QuranSurahAudioManager.isSurahDownloaded(context, reciter.id, it.id)
        }
    }

    fun countDownloadedAudioPages(context: Context, reciter: QuranReciter): Pair<Int, Long> {
        if (reciter.usesSurahStreamForPages || reciter.mp3QuranTimingReadId != null) {
            if (reciter.id == "hussary_khatmah3_qasr") {
                com.example.audio.ArchiveOrgSurahResolver.ensureCacheMigrated(context)
            }
            var count = 0
            for (p in 1..604) {
                if (isSurahReciterPageDownloaded(context, reciter, p)) count++
            }
            val dir = File(context.filesDir, "quran_surahs/${reciter.id}")
            val totalBytes = if (dir.exists()) {
                dir.listFiles { f -> f.isFile && f.name.endsWith(".mp3") && f.length() > 20_480L }
                    ?.sumOf { it.length() } ?: 0L
            } else 0L
            return count to totalBytes
        }
        val dir = File(context.filesDir, "quran_offline/${reciter.everyAyahFolder}")
        if (!dir.exists()) return 0 to 0L
        var count = 0
        var totalBytes = 0L
        for (p in 1..604) {
            val formatted = String.format(Locale.US, "%03d", p)
            val f = File(dir, "Page$formatted.mp3")
            if (f.exists() && f.length() > 4_096L) {
                count++
                totalBytes += f.length()
            }
        }
        return count to totalBytes
    }

    fun isJuzAudioComplete(context: Context, reciter: QuranReciter, juz: Int): Boolean {
        val range = getJuzPageRange(juz)
        if (reciter.usesSurahStreamForPages || reciter.mp3QuranTimingReadId != null) {
            if (reciter.id == "hussary_khatmah3_qasr") {
                com.example.audio.ArchiveOrgSurahResolver.ensureCacheMigrated(context)
            }
            val surahIds = getSurahIdsForPageRange(range)
            return surahIds.all {
                com.example.audio.QuranSurahAudioManager.isSurahDownloaded(context, reciter.id, it)
            }
        }
        for (p in range) {
            if (!QuranMushafAudioManager.isPageDownloaded(context, reciter.id, p)) return false
        }
        return true
    }

    suspend fun downloadSingleAudioPage(context: Context, reciter: QuranReciter, page: Int): Boolean {
        val outFile = QuranMushafAudioManager.getOfflineAudioFile(context, reciter.id, page)
        if (outFile.exists() && outFile.length() > 4096L) return true
        if (reciter.hasPageMp3s) {
            val formattedPage = String.format(Locale.US, "%03d", page.coerceIn(1, 604))
            val urls = listOf(
                "https://everyayah.com/data/${reciter.everyAyahFolder}/PageMp3s/Page$formattedPage.mp3",
                "https://www.everyayah.com/data/${reciter.everyAyahFolder}/PageMp3s/Page$formattedPage.mp3"
            )
            for (urlStr in urls) {
                var conn: HttpURLConnection? = null
                try {
                    conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 12_000
                        readTimeout = 25_000
                        instanceFollowRedirects = true
                        setRequestProperty("User-Agent", "OmarIslamicApp/${com.example.BuildConfig.VERSION_NAME}")
                    }
                    if (conn.responseCode in 200..299) {
                        val tmpFile = File(outFile.parentFile, "${outFile.name}.tmp")
                        conn.inputStream.use { input ->
                            FileOutputStream(tmpFile).use { output ->
                                val buf = ByteArray(16 * 1024)
                                var read: Int
                                while (input.read(buf).also { read = it } != -1) {
                                    output.write(buf, 0, read)
                                }
                            }
                        }
                        if (tmpFile.length() > 4096L) {
                            if (outFile.exists()) outFile.delete()
                            tmpFile.renameTo(outFile)
                            return true
                        } else {
                            tmpFile.delete()
                        }
                    }
                } catch (_: Throwable) {
                } finally {
                    try { conn?.disconnect() } catch (_: Throwable) {}
                }
            }
        }
        return QuranMushafAudioManager.downloadOrBuildPageAudioForManager(context, page, reciter.id)
    }

    fun downloadSinglePageImageBlocking(context: Context, page: Int): Boolean {
        val outFile = getLocalPageImageFile(context, page)
        if (outFile.exists() && outFile.length() > 5_000L) return true
        val urls = getPageImageRemoteUrls(page)
        for (urlStr in urls) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 20_000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "OmarIslamicApp/2.0")
                }
                if (conn.responseCode in 200..299) {
                    val tmpFile = File(outFile.parentFile, "${outFile.name}.tmp")
                    conn.inputStream.use { input ->
                        FileOutputStream(tmpFile).use { output ->
                            val buf = ByteArray(16 * 1024)
                            var read: Int
                            while (input.read(buf).also { read = it } != -1) {
                                output.write(buf, 0, read)
                            }
                        }
                    }
                    if (tmpFile.length() > 5_000L) {
                        if (outFile.exists()) outFile.delete()
                        tmpFile.renameTo(outFile)
                        return true
                    } else {
                        tmpFile.delete()
                    }
                }
            } catch (_: Throwable) {
            } finally {
                try { conn?.disconnect() } catch (_: Throwable) {}
            }
        }
        return false
    }
}

@Composable
fun MushafDownloadManagerDialog(
    isArabic: Boolean,
    isDark: Boolean,
    initialPage: Int = 1,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            MushafDownloadManagerScreenContent(
                isArabic = isArabic,
                isDark = isDark,
                initialPage = initialPage,
                onBack = onDismiss
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MushafDownloadManagerScreenContent(
    isArabic: Boolean,
    isDark: Boolean,
    initialPage: Int = 1,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 0 = Printed Pages (1..604 PNG), 1 = Audio Pages & Surahs (1..604 MP3)
    var activeSection by remember { mutableIntStateOf(0) }
    val initialReciter = remember {
        QuranMushafAudioManager.ensureInitialized(context)
        QuranRecitersDatabase.getReciter(QuranMushafAudioManager.currentReciterKey.value)
    }
    var selectedReciter by remember { mutableStateOf(initialReciter) }
    var reciterSearchQuery by remember { mutableStateOf("") }

    var downloadedImagePages by remember { mutableIntStateOf(0) }
    var downloadedImageBytes by remember { mutableLongStateOf(0L) }
    var completedImageJuzSet by remember { mutableStateOf<Set<Int>>(emptySet()) }

    var downloadedAudioPages by remember { mutableIntStateOf(0) }
    var downloadedAudioBytes by remember { mutableLongStateOf(0L) }
    var completedAudioJuzSet by remember { mutableStateOf<Set<Int>>(emptySet()) }

    var refreshTick by remember { mutableIntStateOf(0) }

    val globalDlState by com.example.service.OfflineDownloadNotificationManager.state.collectAsState()
    val isDownloading = globalDlState.isDownloading
    val downloadTitle = globalDlState.title
    val downloadProgress = globalDlState.progress
    val downloadCurrentCount = globalDlState.currentCount
    val downloadTotalCount = globalDlState.totalCount

    LaunchedEffect(refreshTick, selectedReciter.id, globalDlState.currentCount, globalDlState.isDownloading) {
        withContext(Dispatchers.IO) {
            val (imgCnt, imgBytes) = MushafDownloadHelper.countDownloadedPageImages(context)
            val imgJuz = (1..30).filter { MushafDownloadHelper.isJuzImagesComplete(context, it) }.toSet()
            val (audCnt, audBytes) = MushafDownloadHelper.countDownloadedAudioPages(context, selectedReciter)
            val audJuz = (1..30).filter { MushafDownloadHelper.isJuzAudioComplete(context, selectedReciter, it) }.toSet()

            withContext(Dispatchers.Main) {
                downloadedImagePages = imgCnt
                downloadedImageBytes = imgBytes
                completedImageJuzSet = imgJuz
                downloadedAudioPages = audCnt
                downloadedAudioBytes = audBytes
                completedAudioJuzSet = audJuz
            }
        }
    }

    fun cancelActiveDownload() {
        com.example.service.OfflineDownloadNotificationManager.cancelActiveDownload(context)
        refreshTick++
    }

    fun startPageImagesDownload(range: IntRange, labelAr: String, labelEn: String) {
        if (isDownloading) return
        Toast.makeText(
            context,
            if (isArabic) "بدأ التنزيل في الخلفية بشريط الإشعارات 📥 (لن يتوقف عند مغادرة التبويبة)"
            else "Download started in background notification bar 📥",
            Toast.LENGTH_SHORT
        ).show()
        com.example.service.OfflineDownloadNotificationManager.startMushafPageImagesDownload(
            context = context,
            range = range,
            labelAr = labelAr,
            labelEn = labelEn,
            isArabic = isArabic
        )
    }

    fun startAudioPagesDownload(reciter: QuranReciter, range: IntRange, labelAr: String, labelEn: String) {
        if (isDownloading) return
        Toast.makeText(
            context,
            if (isArabic) "بدأ تنزيل التلاوة في شريط الإشعارات 📥 (يستمر حتى لو غادرت الشاشة)"
            else "Audio download started in notification bar 📥",
            Toast.LENGTH_SHORT
        ).show()
        com.example.service.OfflineDownloadNotificationManager.startMushafAudioPagesDownload(
            context = context,
            reciter = reciter,
            range = range,
            labelAr = labelAr,
            labelEn = labelEn,
            isArabic = isArabic
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        UnifiedScreenHeader(
            title = if (isArabic) "مدير تنزيلات مصحف المدينة" else "Medina Mushaf Downloads",
            subtitle = if (isArabic) "تنزيل الصفحات المصوّرة (٦٠٤ صفحة) والتلاوات الصوتية بدون إنترنت" else "Offline Printed Pages (1-604) & Reciter Audio",
            isArabic = isArabic,
            isDark = isDark,
            leadingIcon = Icons.Default.CloudDownload,
            onBack = onBack,
            backTestTag = "mushaf_download_manager_back_btn"
        )

        // Section Switcher Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val tab0Selected = activeSection == 0
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (tab0Selected) EmeraldPrimary else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (tab0Selected) GoldAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        HapticHelper.vibrateTick(context)
                        activeSection = 0
                    }
                    .testTag("mushaf_dl_tab_pages")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = if (tab0Selected) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "صفحات المصحف (٦٠٤)" else "Mushaf Pages (604)",
                        color = if (tab0Selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    )
                }
            }

            val tab1Selected = activeSection == 1
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (tab1Selected) EmeraldPrimary else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (tab1Selected) GoldAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        HapticHelper.vibrateTick(context)
                        activeSection = 1
                    }
                    .testTag("mushaf_dl_tab_audio")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Headphones,
                        contentDescription = null,
                        tint = if (tab1Selected) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "صوتيات المصحف والقرّاء" else "Reciter Page Audio",
                        color = if (tab1Selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    )
                }
            }
        }

        // Active Download Progress Banner
        if (isDownloading) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0B223C)),
                border = BorderStroke(1.2.dp, GoldAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = downloadTitle,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${(downloadProgress * 100).toInt()}% • ($downloadCurrentCount / $downloadTotalCount)",
                                color = GoldAccentLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFDC2626),
                            modifier = Modifier
                                .clickable { cancelActiveDownload() }
                                .testTag("mushaf_dl_stop_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isArabic) "إيقاف" else "Stop",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { downloadProgress.coerceIn(0f, 1f) },
                        color = GoldAccent,
                        trackColor = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (activeSection == 0) {
                // SECTION 0: MEDINA MUSHAF PRINTED PAGE IMAGES (1..604)
                item {
                    val ratio = (downloadedImagePages / 604f).coerceIn(0f, 1f)
                    val mbStr = String.format(Locale.US, "%.1f MB", downloadedImageBytes / (1024.0 * 1024.0))
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF062C21), Color(0xFF0E4937), Color(0xFF08221A))
                                    )
                                )
                                .border(1.dp, GoldAccent.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                                .padding(16.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(GoldAccent.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(24.dp))
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = if (isArabic) "صفحات مصحف المدينة المنورة" else "Medina Mushaf Printed Pages",
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.5.sp
                                            )
                                            Text(
                                                text = if (isArabic) {
                                                    "محفوظ أوفلاين: $downloadedImagePages من 604 صفحة ($mbStr)"
                                                } else {
                                                    "Saved Offline: $downloadedImagePages / 604 pages ($mbStr)"
                                                },
                                                color = GoldAccentLight,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = GoldAccent.copy(alpha = 0.22f)
                                    ) {
                                        Text(
                                            text = "${(ratio * 100).toInt()}%",
                                            color = GoldAccent,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                LinearProgressIndicator(
                                    progress = { ratio },
                                    color = GoldAccent,
                                    trackColor = Color.White.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Button(
                                    onClick = {
                                        startPageImagesDownload(
                                            range = 1..604,
                                            labelAr = "مصحف المدينة كاملاً (٦٠٤ صفحة)",
                                            labelEn = "Full Medina Mushaf (604 Pages)"
                                        )
                                    },
                                    enabled = !isDownloading && downloadedImagePages < 604,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GoldAccent,
                                        contentColor = Color(0xFF071F17)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("download_all_604_mushaf_pages_btn")
                                ) {
                                    Icon(
                                        imageVector = if (downloadedImagePages >= 604) Icons.Default.CheckCircle else Icons.Default.Download,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (downloadedImagePages >= 604) {
                                            if (isArabic) "مصحف المدينة مكتمل بالكامل بدون إنترنت (٦٠٤ صفحة) ✓"
                                            else "Full Medina Mushaf Saved Offline (604 Pages) ✓"
                                        } else {
                                            if (isArabic) "تنزيل صفحات المصحف كاملاً (١ - ٦٠٤) دفعة واحدة"
                                            else "Download All 604 Mushaf Pages Offline"
                                        },
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick Essential Page Packs
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.9.dp, GoldAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (isArabic) "حزم سريعة لصفحات مصحف المدينة" else "Quick Mushaf Page Packs",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        startPageImagesDownload(582..604, "جزء عمّ (ص ٥٨٢-٦٠٤)", "Juz Amma Pages")
                                    },
                                    enabled = !isDownloading,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (isArabic) "جزء عمّ (٢٣ ص)" else "Juz Amma",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        startPageImagesDownload(562..604, "تبارك وعمّ (ص ٥٦٢-٦٠٤)", "Juz 29 & 30 Pages")
                                    },
                                    enabled = !isDownloading,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (isArabic) "تبارك وعمّ (٤٣ ص)" else "Juz 29 & 30",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        startPageImagesDownload(1..50, "سورة الفاتحة والبقرة (ص ١-٥٠)", "Al-Fatihah & Al-Baqarah")
                                    },
                                    enabled = !isDownloading,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (isArabic) "الفاتحة والبقرة (٥٠ ص)" else "Al-Baqarah (1-50)",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        startPageImagesDownload(293..305, "سورة الكهف كاملة (ص ٢٩٣-٣٠٥)", "Surah Al-Kahf Pages")
                                    },
                                    enabled = !isDownloading,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (isArabic) "سورة الكهف (١٣ ص)" else "Surah Al-Kahf",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // 30 Juz Page Downloader Grid
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (isArabic) "تنزيل الصفحات حسب الجزء (٣٠ جزءاً)" else "Download Pages by Juz (1 - 30)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isArabic) "اضغط على أي جزء لتنزيل صفحاته المصورة(٢٠ صفحة لكل جزء) لقراءتها بدون إنترنت" else "Tap any Juz to save its printed pages offline",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                maxItemsInEachRow = 3
                            ) {
                                (1..30).forEach { juzNum ->
                                    val isDone = completedImageJuzSet.contains(juzNum)
                                    val range = MushafDownloadHelper.getJuzPageRange(juzNum)
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isDone) EmeraldPrimary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isDone) EmeraldPrimary else GoldAccent.copy(alpha = 0.35f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable(enabled = !isDownloading) {
                                                startPageImagesDownload(
                                                    range = range,
                                                    labelAr = "الجزء $juzNum (ص ${range.first}-${range.last})",
                                                    labelEn = "Juz $juzNum (p.${range.first}-${range.last})"
                                                )
                                            }
                                            .testTag("download_juz_pages_$juzNum")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = if (isArabic) {
                                                    if (isDone) "الجزء $juzNum ✓" else "الجزء $juzNum"
                                                } else {
                                                    if (isDone) "Juz $juzNum ✓" else "Juz $juzNum"
                                                },
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 12.sp,
                                                color = if (isDone) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = if (isArabic) "ص ${range.first} - ${range.last}" else "p.${range.first}-${range.last}",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // SECTION 1: MEDINA MUSHAF PAGE AUDIO (1..604) & AL-HUSARY KHATMAH
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            val allReciters = remember { QuranRecitersDatabase.RECITERS }
                            val filteredReciters = remember(reciterSearchQuery, allReciters) {
                                val q = reciterSearchQuery.trim()
                                if (q.isBlank()) allReciters
                                else allReciters.filter { r ->
                                    r.nameAr.contains(q, ignoreCase = true) ||
                                        r.nameEn.contains(q, ignoreCase = true) ||
                                        r.styleAr.contains(q, ignoreCase = true)
                                }
                            }

                            Text(
                                text = if (isArabic) {
                                    "١. اختر القارئ (${allReciters.size} قارئاً متاحاً للتنزيل):"
                                } else {
                                    "1. Choose Reciter (${allReciters.size} Available):"
                                },
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = reciterSearchQuery,
                                onValueChange = { reciterSearchQuery = it },
                                placeholder = {
                                    Text(
                                        text = if (isArabic) "ابحث عن قارئ (العفاسي، الحصري، الدوسري، المنشاوي...)" else "Search reciter...",
                                        fontSize = 12.sp
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                                },
                                trailingIcon = {
                                    if (reciterSearchQuery.isNotEmpty()) {
                                        IconButton(onClick = { reciterSearchQuery = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = if (isArabic) "مسح" else "Clear", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GoldAccent,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("mushaf_dl_reciter_search_input")
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(filteredReciters, key = { it.id }) { reciter ->
                                    val isSel = selectedReciter.id == reciter.id
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSel) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSel) GoldAccent else Color.Transparent
                                        ),
                                        modifier = Modifier
                                            .width(172.dp)
                                            .clickable {
                                                HapticHelper.vibrateTick(context)
                                                selectedReciter = reciter
                                            }
                                            .testTag("mushaf_audio_dl_reciter_${reciter.id}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(text = reciter.avatarEmoji, fontSize = 20.sp)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = if (isArabic) reciter.nameAr else reciter.nameEn,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp,
                                                lineHeight = 14.sp,
                                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                textAlign = TextAlign.Center
                                            )
                                            Text(
                                                text = if (isArabic) reciter.styleAr else reciter.styleEn,
                                                fontSize = 9.5.sp,
                                                color = if (isSel) GoldAccentLight else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Audio Pages Overview Card + 1-Tap Full 604 Audio Pages Download
                item {
                    val ratio = (downloadedAudioPages / 604f).coerceIn(0f, 1f)
                    val mbStr = String.format(Locale.US, "%.1f MB", downloadedAudioBytes / (1024.0 * 1024.0))
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0B223C)),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isArabic) "صوتيات صفحات المصحف • ${selectedReciter.nameAr}" else "Page Audio • ${selectedReciter.nameEn}",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.5.sp
                                    )
                                    Text(
                                        text = if (isArabic) {
                                            "محفوظ أوفلاين: $downloadedAudioPages من 604 صفحة صوتية ($mbStr)"
                                        } else {
                                            "Saved Offline: $downloadedAudioPages / 604 audio pages ($mbStr)"
                                        },
                                        color = GoldAccentLight,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = GoldAccent.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = "${(ratio * 100).toInt()}%",
                                        color = GoldAccent,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            LinearProgressIndicator(
                                progress = { ratio },
                                color = GoldAccent,
                                trackColor = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    startAudioPagesDownload(
                                        reciter = selectedReciter,
                                        range = 1..604,
                                        labelAr = "صوتيات المصحف كاملاً (٦٠٤ صفحة)",
                                        labelEn = "Full Mushaf Page Audio (1-604)"
                                    )
                                },
                                enabled = !isDownloading && downloadedAudioPages < 604,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    contentColor = Color(0xFF071F17)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("download_all_604_mushaf_audio_btn")
                            ) {
                                Icon(
                                    imageVector = if (downloadedAudioPages >= 604) Icons.Default.CheckCircle else Icons.Default.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (downloadedAudioPages >= 604) {
                                        if (isArabic) "صوتيات المصحف مكتملة لهذا القارئ (٦٠٤ صفحة) ✓"
                                        else "All 604 Audio Pages Downloaded ✓"
                                    } else {
                                        if (isArabic) "تنزيل تلاوة المصحف كاملاً (٦٠٤ صفحة صوتية)"
                                        else "Download All 604 Audio Pages Offline"
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                // 30 Juz Audio Pages Grid
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (isArabic) "٢. تنزيل صوتيات الصفحات حسب الجزء (١ - ٣٠)" else "2. Download Page Audio by Juz (1 - 30)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isArabic) "اضغط على أي جزء لحفظ تلاوة صفحاته بصوت (${selectedReciter.nameAr}) للاستماع أثناء تصفح المصحف أوفلاين" else "Tap any Juz to save its page-by-page audio offline",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                maxItemsInEachRow = 3
                            ) {
                                (1..30).forEach { juzNum ->
                                    val isDone = completedAudioJuzSet.contains(juzNum)
                                    val range = MushafDownloadHelper.getJuzPageRange(juzNum)
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isDone) EmeraldPrimary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isDone) EmeraldPrimary else GoldAccent.copy(alpha = 0.35f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable(enabled = !isDownloading) {
                                                startAudioPagesDownload(
                                                    reciter = selectedReciter,
                                                    range = range,
                                                    labelAr = "صوتيات الجزء $juzNum",
                                                    labelEn = "Juz $juzNum Audio"
                                                )
                                            }
                                            .testTag("download_juz_audio_$juzNum")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = if (isArabic) {
                                                    if (isDone) "الجزء $juzNum 🔊✓" else "الجزء $juzNum 🔊"
                                                } else {
                                                    if (isDone) "Juz $juzNum 🔊✓" else "Juz $juzNum 🔊"
                                                },
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 11.5.sp,
                                                color = if (isDone) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = if (isArabic) "ص ${range.first} - ${range.last}" else "p.${range.first}-${range.last}",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
