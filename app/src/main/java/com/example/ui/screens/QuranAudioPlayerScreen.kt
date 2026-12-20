package com.example.ui.screens

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import com.example.ui.components.QuranTafseerDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.QuranReciter
import com.example.model.QuranRecitersDatabase
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranAudioPlayerScreen(
    settings: AppSettings,
    onBack: () -> Unit = {}
) {
    val isArabic = settings.language == AppLanguage.ARABIC
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val isDark = settings.isDarkTheme
    LaunchedEffect(Unit) {
        com.example.audio.QuranSurahAudioManager.restoreLastAudioState(context)
    }

    val currentReciterId by com.example.audio.QuranSurahAudioManager.currentReciterId.collectAsState()
    var selectedReciter by remember(currentReciterId) {
        mutableStateOf(
            QuranRecitersDatabase.RECITERS.find { it.id == currentReciterId }
                ?: QuranRecitersDatabase.RECITERS.first()
        )
    }
    val isPlaying by com.example.audio.QuranSurahAudioManager.isPlaying.collectAsState()
    val isLoading by com.example.audio.QuranSurahAudioManager.isLoading.collectAsState()
    val currentPlayingSurahId by com.example.audio.QuranSurahAudioManager.currentSurahId.collectAsState()
    val currentPositionMs by com.example.audio.QuranSurahAudioManager.currentPositionMs.collectAsState()
    val durationMs by com.example.audio.QuranSurahAudioManager.durationMs.collectAsState()
    val isRepeatEnabled by com.example.audio.QuranSurahAudioManager.isRepeatEnabled.collectAsState()
    val sleepTimerRemainingSeconds by com.example.audio.QuranSurahAudioManager.sleepTimerRemainingSeconds.collectAsState()
    var sleepTimerMinutes by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var showFullPlayerModal by remember { mutableStateOf(false) }
    var showAudioTafseer by remember { mutableStateOf(false) }

    fun startSurahPlayback(surahId: Int, reciter: QuranReciter) {
        val formattedSurah = String.format("%03d", surahId)
        val url = "${reciter.serverBaseUrl}$formattedSurah.mp3"
        val surahName = MushafDatabase.SURAHS.find { it.id == surahId }?.nameAr ?: "سورة رقم $surahId"
        com.example.audio.QuranSurahAudioManager.playSurah(
            context = context,
            surahId = surahId,
            surahName = surahName,
            reciterId = reciter.id,
            reciterName = reciter.nameAr,
            url = url,
            onAdvanceToNextSurah = {
                if (surahId < 114) {
                    startSurahPlayback(surahId + 1, reciter)
                }
            }
        )
    }

    fun togglePlayPause() {
        if (!isPlaying && currentPositionMs == 0) {
            startSurahPlayback(currentPlayingSurahId, selectedReciter)
        } else {
            com.example.audio.QuranSurahAudioManager.togglePlayPause()
        }
    }

    fun seekRelative(seconds: Int) {
        val newPos = (currentPositionMs + seconds * 1000).coerceIn(0, durationMs.coerceAtLeast(1))
        com.example.audio.QuranSurahAudioManager.seekTo(newPos)
    }

    fun formatTime(ms: Int): String {
        val totalSecs = (ms / 1000).coerceAtLeast(0)
        val minutes = totalSecs / 60
        val seconds = totalSecs % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    val activeSurahInfo = remember(currentPlayingSurahId) {
        MushafDatabase.SURAHS.firstOrNull { it.id == currentPlayingSurahId } ?: MushafDatabase.SURAHS.first()
    }

    val filteredSurahs = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            MushafDatabase.SURAHS
        } else {
            val q = searchQuery.trim().lowercase()
            MushafDatabase.SURAHS.filter {
                it.nameAr.contains(q) ||
                it.nameEn.lowercase().contains(q) ||
                "${it.id}".contains(q)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Reciters Horizontal Carousel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        if (isDark) listOf(Color(0xFF051324), Color(0xFF0D2847))
                        else listOf(Color(0xFF081B33), Color(0xFF123B63))
                    )
                )
                .padding(vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Headphones, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "اختر القارئ المفضل:" else "Select Reciter:",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    )
                }

                Text(
                    text = "${QuranRecitersDatabase.RECITERS.size} ${if (isArabic) "قارئاً" else "Reciters"}",
                    style = MaterialTheme.typography.labelSmall.copy(color = GoldAccent)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(QuranRecitersDatabase.RECITERS) { reciter ->
                    val isSelected = selectedReciter.id == reciter.id
                    Card(
                        onClick = {
                            selectedReciter = reciter
                            com.example.audio.QuranSurahAudioManager.selectReciter(context, reciter)
                            if (isPlaying) {
                                startSurahPlayback(currentPlayingSurahId, reciter)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) EmeraldPrimary else Color(0xFF123C2D)
                        ),
                        modifier = Modifier
                            .width(158.dp)
                            .then(
                                if (isSelected) Modifier.border(1.dp, GoldAccent, RoundedCornerShape(12.dp))
                                else Modifier
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = reciter.avatarEmoji, fontSize = 20.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isArabic) reciter.nameAr else reciter.nameEn,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 11.5.sp,
                                    lineHeight = 14.sp,
                                    textAlign = TextAlign.Center
                                ),
                                maxLines = 2
                            )
                            Text(
                                text = if (isArabic) reciter.styleAr else reciter.styleEn,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isSelected) GoldAccent else Color(0xFF94A3B8),
                                    fontSize = 9.sp,
                                    textAlign = TextAlign.Center
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Full Quran Offline Audio Download Section (Backed by Notification Progress Bar)
        val globalDlState by com.example.service.OfflineDownloadNotificationManager.state.collectAsState()
        val isDownloadingFullQuran = globalDlState.isDownloading
        val fullDownloadProgress = globalDlState.progress
        val fullDownloadSurahName = globalDlState.subtitle.ifBlank { globalDlState.title }
        var showFullDownloadModal by remember { mutableStateOf(false) }

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E2945)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
                .clickable { showFullDownloadModal = true }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Download Quran",
                            tint = GoldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isDownloadingFullQuran) {
                                if (isArabic) "جارٍ التحميل بشريط الإشعارات (${(fullDownloadProgress * 100).toInt()}%) 📥"
                                else "Downloading in Notifications (${(fullDownloadProgress * 100).toInt()}%) 📥"
                            } else {
                                if (isArabic) "تحميل القرآن كاملاً بدون نت (بشريط الإشعارات) 📥" else "Download Full Quran Offline 📥"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                        Text(
                            text = if (isDownloadingFullQuran) fullDownloadSurahName
                            else if (isArabic) "بصوت القارئ: ${selectedReciter.nameAr} (114 سورة • يستمر بالخلفية)"
                            else "Reciter: ${selectedReciter.nameEn} (114 Surahs • Background)",
                            style = MaterialTheme.typography.labelSmall.copy(color = GoldAccent)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = GoldAccent
                ) {
                    Text(
                        text = if (isDownloadingFullQuran) {
                            if (isArabic) "عرض التقدم" else "Progress"
                        } else {
                            if (isArabic) "بدء التحميل 💾" else "Download 💾"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color(0xFF0F2634),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        if (showFullDownloadModal) {
            AlertDialog(
                onDismissRequest = { showFullDownloadModal = false },
                title = {
                    Text(
                        text = if (isArabic) "تحميل المصحف المرتل كاملاً بشريط الإشعارات 📥" else "Download Complete Quran Audio",
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) GoldAccent else Color(0xFF0E3A5C)
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isArabic) "سيتم تنزيل جميع سور القرآن الكريم (114 سورة) بصوت القارئ ${selectedReciter.nameAr} في الخلفية مع شريط تقدم حي في الإشعارات، ولن يتوقف التحميل إذا غادرت التبويبة أو أغلقت هذه النافذة."
                            else "All 114 Surahs by ${selectedReciter.nameEn} will download in the background with a live notification progress bar.",
                            fontSize = 13.sp
                        )

                        if (isDownloadingFullQuran) {
                            Spacer(modifier = Modifier.height(4.dp))
                            androidx.compose.material3.LinearProgressIndicator(
                                progress = { fullDownloadProgress.coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = EmeraldPrimary
                            )
                            Text(
                                text = if (isArabic) "جاري التحميل: $fullDownloadSurahName (${(fullDownloadProgress * 100).toInt()}%)"
                                else "Downloading: $fullDownloadSurahName (${(fullDownloadProgress * 100).toInt()}%)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                        }
                    }
                },
                confirmButton = {
                    if (!isDownloadingFullQuran) {
                        Button(
                            onClick = {
                                com.example.service.OfflineDownloadNotificationManager.startSurahsPackDownload(
                                    context = context,
                                    reciter = selectedReciter,
                                    surahIds = (1..114).toList(),
                                    packTitleAr = "القرآن الكريم كاملاً (114 سورة)",
                                    packTitleEn = "Full Quran (114 Surahs)",
                                    isArabic = isArabic
                                )
                                Toast.makeText(
                                    context,
                                    if (isArabic) "بدأ تحميل المصحف كاملاً في شريط الإشعارات 📥 يمكنك التنقل بحرية"
                                    else "Download started in notification bar 📥",
                                    Toast.LENGTH_LONG
                                ).show()
                                showFullDownloadModal = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Text(if (isArabic) "بدء التنزيل في الخلفية" else "Start in Background", color = Color.White)
                        }
                    } else {
                        Button(
                            onClick = {
                                com.example.service.OfflineDownloadNotificationManager.cancelActiveDownload(context)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                        ) {
                            Text(if (isArabic) "إيقاف التحميل" else "Stop Download", color = Color.White)
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showFullDownloadModal = false }) {
                        Text(if (isArabic) "إخفاء (يستمر بالخلفية)" else "Close (Continues in BG)")
                    }
                }
            )
        }

        // Surah Search Box
        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = if (isArabic) "ابحث عن السورة بالاسم أو الرقم..." else "Search surah by name or number...",
                        fontSize = 12.sp,
                        color = if (isDark) Color(0xFF94A3B8) else Color.Gray
                    )
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = if (isDark) GoldAccent else EmeraldPrimary)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.Gray)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = if (isDark) Color(0xFF152A38) else Color.White,
                    unfocusedContainerColor = if (isDark) Color(0xFF152A38) else Color.White,
                    focusedTextColor = if (isDark) Color.White else Color(0xFF0F2634),
                    unfocusedTextColor = if (isDark) Color.White else Color(0xFF0F2634),
                    focusedBorderColor = if (isDark) GoldAccent else EmeraldPrimary,
                    unfocusedBorderColor = if (isDark) Color(0xFF26465A) else Color(0xFFE2E8F0)
                ),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            )
        }

        // 114 Surahs List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            items(filteredSurahs) { surah ->
                val isThisSurahPlaying = currentPlayingSurahId == surah.id && isPlaying
                val isThisSurahActive = currentPlayingSurahId == surah.id
                val isMedinan = remember(surah.id) {
                    com.example.data.QuranMetadataHelper.isMedinan(surah.id)
                }
                val juzNum = remember(surah.id) {
                    com.example.data.QuranMetadataHelper.getJuzForSurah(surah.id)
                }

                val cardBg = when {
                    isThisSurahActive && isDark -> Color(0xFF0E3352)
                    isThisSurahActive && !isDark -> Color(0xFFE8F4FA)
                    isDark -> Color(0xFF152A38)
                    else -> Color.White
                }

                Card(
                    onClick = {
                        if (isThisSurahPlaying) {
                            togglePlayPause()
                        } else {
                            startSurahPlayback(surah.id, selectedReciter)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isThisSurahActive) 3.dp else 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isThisSurahActive) Modifier.border(1.dp, GoldAccent.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                            else Modifier
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Surah Number
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isThisSurahActive -> EmeraldPrimary
                                            isDark -> Color(0xFF0F2634)
                                            else -> Color(0xFFF1F5F3)
                                        }
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isThisSurahActive) GoldAccent else GoldAccent.copy(alpha = 0.25f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${surah.id}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            isThisSurahActive -> Color.White
                                            isDark -> GoldAccent
                                            else -> EmeraldPrimary
                                        }
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = if (isArabic) "سورة ${surah.nameAr}" else surah.nameEn,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                isThisSurahActive && isDark -> GoldAccent
                                                isThisSurahActive -> EmeraldPrimary
                                                isDark -> Color.White
                                                else -> Color(0xFF0F2634)
                                            }
                                        )
                                    )
                                    if (isThisSurahPlaying) {
                                        Icon(
                                            imageVector = Icons.Default.GraphicEq,
                                            contentDescription = null,
                                            tint = GoldAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                val revLabel = if (isArabic) (if (isMedinan) "مدنية" else "مكية") else (if (isMedinan) "Medinan" else "Meccan")
                                val metaText = if (isArabic) {
                                    "$revLabel • الجزء $juzNum • صفحة ${surah.page}"
                                } else {
                                    "$revLabel • Juz $juzNum • Page ${surah.page}"
                                }
                                Text(
                                    text = metaText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isDark) Color(0xFF94A3B8) else Color.Gray
                                    )
                                )
                            }
                        }

                        // Single Surah Download & Play/Pause buttons
                        val downloadStatusMap by com.example.audio.QuranSurahAudioManager.downloadStatus.collectAsState()
                        val downloadKey = "${selectedReciter.id}_${surah.id}"
                        val downloadProg = downloadStatusMap[downloadKey]
                        val isDownloaded = downloadProg == 1.0f || com.example.audio.QuranSurahAudioManager.isSurahDownloaded(context, selectedReciter.id, surah.id)
                        val isCurrentlyDownloading = downloadProg != null && downloadProg in 0.0f..0.99f

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    val surahName = if (isArabic) surah.nameAr else surah.nameEn
                                    if (isDownloaded) {
                                        Toast.makeText(context, if (isArabic) "سورة $surahName محفوظة على جهازك بدون إنترنت ✅" else "Already downloaded ✅", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, if (isArabic) "جاري تنزيل سورة $surahName بصوت ${selectedReciter.nameAr}... 📥" else "Downloading $surahName...", Toast.LENGTH_SHORT).show()
                                        com.example.audio.QuranSurahAudioManager.downloadSurahAudio(
                                            context = context,
                                            reciterId = selectedReciter.id,
                                            surahId = surah.id,
                                            onComplete = { success ->
                                                if (success) {
                                                    Toast.makeText(context, if (isArabic) "تم حفظ سورة $surahName للاستماع بدون نت بنجاح! 💾" else "Downloaded $surahName successfully! 💾", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    Toast.makeText(context, if (isArabic) "تعذر التحميل، تأكد من اتصالك بالإنترنت" else "Download failed", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isDownloaded && isDark -> EmeraldPrimary.copy(alpha = 0.25f)
                                            isDownloaded -> Color(0xFFE5F3F8)
                                            isDark -> Color(0xFF0D253A)
                                            else -> Color(0xFFF1F5F9)
                                        }
                                    )
                            ) {
                                if (isCurrentlyDownloading) {
                                    CircularProgressIndicator(
                                        progress = { downloadProg ?: 0f },
                                        modifier = Modifier.size(18.dp),
                                        color = EmeraldPrimary,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isDownloaded) Icons.Default.CheckCircle else Icons.Default.Download,
                                        contentDescription = "Download Surah",
                                        tint = if (isDownloaded) (if (isDark) GoldAccent else EmeraldPrimary) else Color(0xFF64748B),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            IconButton(
                                onClick = {
                                    if (isThisSurahPlaying) {
                                        togglePlayPause()
                                    } else {
                                        startSurahPlayback(surah.id, selectedReciter)
                                    }
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (isThisSurahPlaying) GoldAccent else EmeraldPrimary)
                            ) {
                                if (isLoading && isThisSurahActive) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(
                                        imageVector = if (isThisSurahPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Play",
                                        tint = if (isThisSurahPlaying) Color(0xFF0F2634) else Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Mini Audio Player Bar (Sticky at Bottom)
        Surface(
            color = Color(0xFF091E36),
            shadowElevation = 8.dp,
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showFullPlayerModal = true }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                // Seek progress slider in mini player
                Slider(
                    value = if (durationMs > 0) currentPositionMs.toFloat() else 0f,
                    onValueChange = { floatVal ->
                        com.example.audio.QuranSurahAudioManager.seekTo(floatVal.toInt())
                    },
                    valueRange = 0f..(durationMs.toFloat().coerceAtLeast(1f)),
                    colors = SliderDefaults.colors(
                        thumbColor = GoldAccent,
                        activeTrackColor = EmeraldPrimary,
                        inactiveTrackColor = Color.DarkGray
                    ),
                    modifier = Modifier.fillMaxWidth().height(16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Reciter and Surah Info
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = selectedReciter.avatarEmoji, fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) "سورة ${activeSurahInfo.nameAr}" else "Surah ${activeSurahInfo.nameEn}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${if (isArabic) selectedReciter.nameAr else selectedReciter.nameEn} • ${formatTime(currentPositionMs)} / ${formatTime(durationMs)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = GoldAccent,
                                    fontSize = 10.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Right: Play Controls (Previous, Play/Pause, Next)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (currentPlayingSurahId > 1) {
                                    startSurahPlayback(currentPlayingSurahId - 1, selectedReciter)
                                }
                            },
                            enabled = currentPlayingSurahId > 1,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Default.SkipPrevious,
                                contentDescription = "Previous Surah",
                                tint = if (currentPlayingSurahId > 1) Color.White else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = { togglePlayPause() },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (isPlaying) GoldAccent else EmeraldPrimary)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Toggle",
                                    tint = if (isPlaying) Color(0xFF0F2634) else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                if (currentPlayingSurahId < 114) {
                                    startSurahPlayback(currentPlayingSurahId + 1, selectedReciter)
                                }
                            },
                            enabled = currentPlayingSurahId < 114,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Default.SkipNext,
                                contentDescription = "Next Surah",
                                tint = if (currentPlayingSurahId < 114) Color.White else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Fullscreen Audio Player Modal
    if (showFullPlayerModal) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { showFullPlayerModal = false },
            sheetState = sheetState,
            containerColor = Color(0xFF0F2634),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Indicator
                Box(
                    modifier = Modifier
                        .size(40.dp, 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.Gray)
                )

                // Big Art Card
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF193B4E))
                        .border(2.dp, GoldAccent, RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = selectedReciter.avatarEmoji, fontSize = 54.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isArabic) activeSurahInfo.nameAr else activeSurahInfo.nameEn,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent,
                                fontSize = 20.sp
                            )
                        )
                    }
                }

                // Surah & Reciter Info
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isArabic) "سورة ${activeSurahInfo.nameAr}" else "Surah ${activeSurahInfo.nameEn}",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Text(
                        text = if (isArabic) selectedReciter.nameAr else selectedReciter.nameEn,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = GoldAccent,
                            fontSize = 14.sp
                        )
                    )
                    Text(
                        text = if (isArabic) selectedReciter.styleAr else selectedReciter.styleEn,
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8))
                    )
                }

                // View Tafseer Button during audio playback
                Surface(
                    onClick = { showAudioTafseer = true },
                    shape = RoundedCornerShape(12.dp),
                    color = GoldAccent,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.MenuBook, contentDescription = "Tafseer", tint = Color(0xFF0F2634), modifier = Modifier.size(18.dp))
                        Text(
                            text = if (isArabic) "عرض تفسير السورة 📖" else "View Surah Tafseer 📖",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF0F2634)
                        )
                    }
                }

                // Slider & Time row
                Column(modifier = Modifier.fillMaxWidth()) {
                    Slider(
                        value = if (durationMs > 0) currentPositionMs.toFloat() else 0f,
                        onValueChange = { floatVal ->
                            com.example.audio.QuranSurahAudioManager.seekTo(floatVal.toInt())
                        },
                        valueRange = 0f..(durationMs.toFloat().coerceAtLeast(1f)),
                        colors = SliderDefaults.colors(
                            thumbColor = GoldAccent,
                            activeTrackColor = EmeraldPrimary,
                            inactiveTrackColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = formatTime(currentPositionMs), color = Color.White, fontSize = 11.sp)
                        Text(text = formatTime(durationMs), color = Color.White, fontSize = 11.sp)
                    }
                }

                // Main Playback Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Repeat Button
                    IconButton(
                        onClick = {
                            com.example.audio.QuranSurahAudioManager.toggleRepeat()
                            val rep = !isRepeatEnabled
                            Toast.makeText(context, if (rep) (if (isArabic) "تم تفعيل تكرار السورة 🔁" else "Repeat on") else (if (isArabic) "تم إلغاء التكرار" else "Repeat off"), Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(
                            Icons.Default.Replay,
                            contentDescription = "Repeat",
                            tint = if (isRepeatEnabled) GoldAccent else Color.Gray
                        )
                    }

                    // Prev Surah
                    IconButton(
                        onClick = {
                            if (currentPlayingSurahId > 1) {
                                startSurahPlayback(currentPlayingSurahId - 1, selectedReciter)
                            }
                        },
                        enabled = currentPlayingSurahId > 1
                    ) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = "Prev", tint = Color.White, modifier = Modifier.size(28.dp))
                    }

                    // Seek -10
                    IconButton(onClick = { seekRelative(-10) }) {
                        Icon(Icons.Default.Replay10, contentDescription = "-10s", tint = Color.White, modifier = Modifier.size(24.dp))
                    }

                    // Main Big Play/Pause
                    IconButton(
                        onClick = { togglePlayPause() },
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(GoldAccent)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color(0xFF0F2634), modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = Color(0xFF0F2634),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    // Seek +10
                    IconButton(onClick = { seekRelative(10) }) {
                        Icon(Icons.Default.Forward10, contentDescription = "+10s", tint = Color.White, modifier = Modifier.size(24.dp))
                    }

                    // Next Surah
                    IconButton(
                        onClick = {
                            if (currentPlayingSurahId < 114) {
                                startSurahPlayback(currentPlayingSurahId + 1, selectedReciter)
                            }
                        },
                        enabled = currentPlayingSurahId < 114
                    ) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(28.dp))
                    }

                    // Sleep Timer
                    IconButton(
                        onClick = {
                            val nextMins = when (sleepTimerMinutes) {
                                0 -> 15
                                15 -> 30
                                30 -> 60
                                60 -> 120
                                else -> 0
                            }
                            sleepTimerMinutes = nextMins
                            if (nextMins > 0) {
                                com.example.audio.QuranSurahAudioManager.setSleepTimer(nextMins, context)
                                Toast.makeText(context, if (isArabic) "مؤقت النوم: إيقاف الصوت تلقائياً بعد $nextMins دقيقة ⏱️" else "Sleep timer: stops after $nextMins min ⏱️", Toast.LENGTH_SHORT).show()
                            } else {
                                com.example.audio.QuranSurahAudioManager.cancelSleepTimer()
                                Toast.makeText(context, if (isArabic) "تم إلغاء مؤقت النوم" else "Sleep timer disabled", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.Timer,
                                contentDescription = "Sleep Timer",
                                tint = if (sleepTimerRemainingSeconds > 0) GoldAccent else Color.Gray,
                                modifier = Modifier.size(24.dp)
                            )
                            if (sleepTimerRemainingSeconds > 0) {
                                val remainingM = sleepTimerRemainingSeconds / 60
                                val remainingS = sleepTimerRemainingSeconds % 60
                                Text(
                                    text = String.format("%02d:%02d", remainingM, remainingS),
                                    fontSize = 9.sp,
                                    color = GoldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAudioTafseer) {
        QuranTafseerDialog(
            pageNumber = activeSurahInfo.page,
            isArabic = isArabic,
            onDismiss = { showAudioTafseer = false }
        )
    }
}
