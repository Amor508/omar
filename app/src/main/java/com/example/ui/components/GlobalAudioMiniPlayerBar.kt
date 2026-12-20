package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioSynthService
import com.example.audio.QuranMushafAudioManager
import com.example.audio.QuranRadioPlayerManager
import com.example.audio.QuranSurahAudioManager
import com.example.audio.RealAzkarAudioManager
import com.example.service.OfflineDownloadNotificationManager
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.HapticHelper

@Composable
fun GlobalAudioMiniPlayerBar(
    isArabic: Boolean,
    isAlertOverlayVisible: Boolean = false,
    onOpenSurahPlayer: () -> Unit,
    onOpenMushafPage: (Int) -> Unit,
    onOpenRadioPlayer: () -> Unit,
    onOpenAzkarPlayer: () -> Unit,
    onOpenOfflineManager: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // 1. Quran Surah Audio State
    val surahPlaying by QuranSurahAudioManager.isPlaying.collectAsState()
    val surahLoading by QuranSurahAudioManager.isLoading.collectAsState()
    val surahName by QuranSurahAudioManager.currentSurahName.collectAsState()
    val surahReciter by QuranSurahAudioManager.currentReciterName.collectAsState()
    val surahPos by QuranSurahAudioManager.currentPositionMs.collectAsState()
    val surahDur by QuranSurahAudioManager.durationMs.collectAsState()

    // 2. Medina Mushaf Page Audio State
    val mushafPlaying by QuranMushafAudioManager.isPlaying.collectAsState()
    val mushafLoading by QuranMushafAudioManager.isLoading.collectAsState()
    val mushafPage by QuranMushafAudioManager.currentPage.collectAsState()
    val mushafTitle by QuranMushafAudioManager.currentTitle.collectAsState()
    val mushafPos by QuranMushafAudioManager.currentPositionMs.collectAsState()
    val mushafDur by QuranMushafAudioManager.durationMs.collectAsState()

    // 3. Live Quran Radio State
    val radioPlaying by QuranRadioPlayerManager.isPlaying.collectAsState()
    val radioBuffering by QuranRadioPlayerManager.isBuffering.collectAsState()
    val radioStation by QuranRadioPlayerManager.currentStation.collectAsState()

    // 4. Real Human Azkar Audio State
    val azkarPlaying by RealAzkarAudioManager.isPlaying.collectAsState()
    val azkarBuffering by RealAzkarAudioManager.isBuffering.collectAsState()
    val azkarCategory by RealAzkarAudioManager.playingCategory.collectAsState()
    val azkarReciter by RealAzkarAudioManager.selectedReciter.collectAsState()

    // 5. Background Download Notification State (Live mini banner if a download is running in background)
    val dlState by OfflineDownloadNotificationManager.state.collectAsState()
    val isAlertAudioPlaying by AudioSynthService.isPlaying.collectAsState()

    val hasActiveAudio = surahPlaying || surahLoading ||
        mushafPlaying || mushafLoading ||
        radioPlaying || radioBuffering ||
        azkarPlaying || azkarBuffering

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Floating Background Download Progress Strip (visible across all tabs while downloading)
        AnimatedVisibility(
            visible = dlState.isDownloading,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF0A2239),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f)),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenOfflineManager() }
                    .testTag("global_bg_download_mini_banner")
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            CircularProgressIndicator(
                                color = GoldAccent,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${dlState.title} • ${(dlState.progress * 100).toInt()}%",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = if (isArabic) "إيقاف" else "Stop",
                            color = Color(0xFFF87171),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .clickable {
                                    OfflineDownloadNotificationManager.cancelActiveDownload(context)
                                }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { dlState.progress.coerceIn(0f, 1f) },
                        color = GoldAccent,
                        trackColor = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                    )
                }
            }
        }

        // Unified Floating Audio Mini-Player Bar (never shown during alerts or alert sounds)
        AnimatedVisibility(
            visible = hasActiveAudio && !isAlertAudioPlaying && !isAlertOverlayVisible,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            val activeSource = when {
                surahPlaying || surahLoading -> "surah"
                mushafPlaying || mushafLoading -> "mushaf"
                radioPlaying || radioBuffering -> "radio"
                else -> "azkar"
            }

            val titleText = when (activeSource) {
                "surah" -> if (isArabic) "سورة $surahName" else "Surah $surahName"
                "mushaf" -> mushafTitle.ifBlank {
                    if (isArabic) "تلاوة مصحف المدينة • صفحة $mushafPage" else "Medina Mushaf • Page $mushafPage"
                }
                "radio" -> radioStation?.let { if (isArabic) it.titleAr else it.titleEn }
                    ?: if (isArabic) "إذاعة القرآن الكريم المباشرة" else "Live Quran Radio"
                else -> {
                    val catName = azkarCategory?.let { if (isArabic) it.titleAr else it.titleEn }
                        ?: if (isArabic) "الأذكار الصوتية" else "Voice Azkar"
                    catName
                }
            }

            val subtitleText = when (activeSource) {
                "surah" -> surahReciter
                "mushaf" -> if (isArabic) "صفحة $mushafPage • مصحف المدينة" else "Page $mushafPage"
                "radio" -> if (isArabic) "بث مباشر 24/7 🔴" else "Live 24/7 Stream 🔴"
                else -> if (isArabic) azkarReciter.titleAr else azkarReciter.titleEn
            }

            val isCurrentlyPlaying = when (activeSource) {
                "surah" -> surahPlaying
                "mushaf" -> mushafPlaying
                "radio" -> radioPlaying
                else -> azkarPlaying
            }

            val isBufferingNow = when (activeSource) {
                "surah" -> surahLoading
                "mushaf" -> mushafLoading
                "radio" -> radioBuffering
                else -> azkarBuffering
            }

            val progressRatio = when (activeSource) {
                "surah" -> if (surahDur > 0) (surahPos.toFloat() / surahDur.toFloat()).coerceIn(0f, 1f) else 0f
                "mushaf" -> if (mushafDur > 0) (mushafPos.toFloat() / mushafDur.toFloat()).coerceIn(0f, 1f) else 0f
                else -> 1f
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.75f)),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        HapticHelper.vibrateTick(context)
                        when (activeSource) {
                            "surah" -> onOpenSurahPlayer()
                            "mushaf" -> onOpenMushafPage(mushafPage)
                            "radio" -> onOpenRadioPlayer()
                            else -> onOpenAzkarPlayer()
                        }
                    }
                    .testTag("global_audio_mini_player_bar")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF07182B), Color(0xFF124259), Color(0xFF071526))
                            )
                        )
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(GoldAccent.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val leadingIcon = when (activeSource) {
                                        "surah" -> Icons.Default.Headphones
                                        "mushaf" -> Icons.Default.MenuBook
                                        "radio" -> Icons.Default.Radio
                                        else -> Icons.Default.GraphicEq
                                    }
                                    Icon(
                                        imageVector = leadingIcon,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = titleText,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = subtitleText,
                                        color = GoldAccentLight,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        HapticHelper.vibrateTick(context)
                                        when (activeSource) {
                                            "surah" -> QuranSurahAudioManager.togglePlayPause(context)
                                            "mushaf" -> QuranMushafAudioManager.togglePlayPause()
                                            "radio" -> QuranRadioPlayerManager.togglePlayPause(context)
                                            else -> RealAzkarAudioManager.togglePlayPause(context)
                                        }
                                    },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (isCurrentlyPlaying) GoldAccent else EmeraldPrimary)
                                        .testTag("global_mini_player_play_pause_btn")
                                ) {
                                    if (isBufferingNow) {
                                        CircularProgressIndicator(
                                            color = if (isCurrentlyPlaying) Color(0xFF07182B) else Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (isCurrentlyPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = "Play/Pause",
                                            tint = if (isCurrentlyPlaying) Color(0xFF07182B) else Color.White,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        HapticHelper.vibrateTick(context)
                                        when (activeSource) {
                                            "surah" -> QuranSurahAudioManager.stop(context)
                                            "mushaf" -> QuranMushafAudioManager.stop(context)
                                            "radio" -> QuranRadioPlayerManager.stop()
                                            else -> RealAzkarAudioManager.stop(context)
                                        }
                                    },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("global_mini_player_stop_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Stop Audio",
                                        tint = Color.White.copy(alpha = 0.75f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        if (activeSource == "surah" || activeSource == "mushaf") {
                            LinearProgressIndicator(
                                progress = { progressRatio },
                                color = GoldAccent,
                                trackColor = Color.White.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
