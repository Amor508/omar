package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AzkarReciter
import com.example.audio.RealAzkarAudioManager
import com.example.data.AzkarDatabase
import com.example.model.AzkarCategory
import com.example.model.AzkarItem
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.DirectBootStorage
import com.example.util.DuaImageShareHelper
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun AzkarCategoryDetailView(
    category: AzkarCategory,
    targetDhikrId: Int?,
    isArabic: Boolean,
    isDark: Boolean,
    azkarFontSize: Float,
    itemCounts: MutableMap<Int, Int>,
    favoriteIds: List<Int>,
    onToggleFavorite: (Int) -> Unit,
    onBackToCategories: () -> Unit,
    onShareCard: (AzkarItem) -> Unit
) {
    val context = LocalContext.current
    val worshipPrefs = remember { DirectBootStorage.getSharedPreferences(context, "worship_tracker_prefs") }
    val todayDateKey = remember { LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE) }
    val arenaKey = when (category) {
        AzkarCategory.MORNING -> "${todayDateKey}_azkar_m"
        AzkarCategory.EVENING -> "${todayDateKey}_azkar_e"
        else -> null
    }
    var isArenaLogged by remember(category, todayDateKey) {
        mutableStateOf(arenaKey != null && worshipPrefs.getBoolean(arenaKey, false))
    }

    val categoryItems = remember(category) {
        AzkarDatabase.getItemsByCategory(category)
    }
    var hideCompleted by remember { mutableStateOf(false) }

    val isRealAudioPlaying by RealAzkarAudioManager.isPlaying.collectAsState()
    val isRealAudioBuffering by RealAzkarAudioManager.isBuffering.collectAsState()
    val playingItemId by RealAzkarAudioManager.playingItemId.collectAsState()
    val playingCategory by RealAzkarAudioManager.playingCategory.collectAsState()
    val isFullSessionMode by RealAzkarAudioManager.isFullSessionMode.collectAsState()
    val selectedReciter by RealAzkarAudioManager.selectedReciter.collectAsState()
    val playbackSpeed by RealAzkarAudioManager.playbackSpeed.collectAsState()
    val currentAudioTitle by RealAzkarAudioManager.currentTitle.collectAsState()
    val currentAudioSubtitle by RealAzkarAudioManager.currentSubtitle.collectAsState()
    val currentPositionMs by RealAzkarAudioManager.currentPositionMs.collectAsState()
    val durationMs by RealAzkarAudioManager.durationMs.collectAsState()
    val audioStatusMessage by RealAzkarAudioManager.statusMessage.collectAsState()

    val isActiveInThisCategory = playingCategory == category &&
        (isRealAudioPlaying || isRealAudioBuffering || (durationMs > 0L && RealAzkarAudioManager.hasActiveSession()))

    LaunchedEffect(audioStatusMessage) {
        val msg = audioStatusMessage
        if (!msg.isNullOrBlank()) {
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            RealAzkarAudioManager.clearStatusMessage()
        }
    }

    val completedInCat = categoryItems.count { (itemCounts[it.id] ?: 0) >= it.targetCount }
    val totalInCat = categoryItems.size
    val progress by animateFloatAsState(
        targetValue = if (totalInCat > 0) completedInCat.toFloat() / totalInCat.toFloat() else 0f,
        label = "cat_progress"
    )

    LaunchedEffect(completedInCat, totalInCat, category) {
        if (arenaKey != null && totalInCat > 0 && completedInCat == totalInCat && !isArenaLogged) {
            worshipPrefs.edit().putBoolean(arenaKey, true).apply()
            isArenaLogged = true
            Toast.makeText(
                context,
                if (isArabic) "تقبل الله! تم احتساب ${category.titleAr} في ميدان التحدي الإيماني (+15)"
                else "May Allah accept! +15 added to Faith Challenge Arena",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val displayedItems = if (hideCompleted) {
        categoryItems.filter { (itemCounts[it.id] ?: 0) < it.targetCount }
    } else {
        categoryItems
    }

    val listState = rememberLazyListState()

    LaunchedEffect(targetDhikrId, category) {
        if (targetDhikrId != null && targetDhikrId > 0) {
            val index = categoryItems.indexOfFirst { it.id == targetDhikrId }
            if (index >= 0) {
                listState.animateScrollToItem(index)
            }
        }
    }

    LaunchedEffect(playingItemId, displayedItems) {
        val activeId = playingItemId
        if (activeId != null && playingCategory == category) {
            val idx = displayedItems.indexOfFirst { it.id == activeId }
            if (idx >= 0) {
                listState.animateScrollToItem(idx)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = getCategoryIcon(category),
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isArabic)
                                "الإنجاز: $completedInCat من $totalInCat ذكر"
                            else
                                "Completed: $completedInCat of $totalInCat",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color.White else EmeraldPrimary
                            )
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (hideCompleted) GoldAccent else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                            modifier = Modifier.clickable { hideCompleted = !hideCompleted }
                        ) {
                            Text(
                                text = if (isArabic)
                                    (if (hideCompleted) "إظهار الكل" else "المتبقي فقط")
                                else
                                    (if (hideCompleted) "Show All" else "Remaining"),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (hideCompleted) Color(0xFF051324) else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        if (completedInCat > 0 || categoryItems.any { (itemCounts[it.id] ?: 0) > 0 }) {
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(
                                onClick = {
                                    categoryItems.forEach { itemCounts[it.id] = 0 }
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Reset Category",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (completedInCat == totalInCat && totalInCat > 0) Color(0xFF10B981) else GoldAccent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val isHisnSelected = selectedReciter == AzkarReciter.HISN_SHEIKH
                    val isAlafasySelected = selectedReciter == AzkarReciter.ALAFASY_SESSION

                    Surface(
                        onClick = {
                            RealAzkarAudioManager.selectReciter(AzkarReciter.HISN_SHEIKH)
                            if (isActiveInThisCategory && isFullSessionMode) {
                                val firstTarget = displayedItems.firstOrNull() ?: categoryItems.firstOrNull()
                                if (firstTarget != null) {
                                    RealAzkarAudioManager.playItem(context, firstTarget, displayedItems.ifEmpty { categoryItems }, autoAdvance = true)
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isHisnSelected) {
                            if (isDark) EmeraldPrimary.copy(alpha = 0.85f) else EmeraldPrimary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isHisnSelected) GoldAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("azkar_reciter_hisn_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.RecordVoiceOver,
                                contentDescription = null,
                                tint = if (isHisnSelected) GoldAccentLight else GoldAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isArabic) "حمد الدريهم • ذكر بذكر" else "Al-Durayhim • Items",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isHisnSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            RealAzkarAudioManager.selectReciter(AzkarReciter.ALAFASY_SESSION)
                            if (isActiveInThisCategory && !isFullSessionMode) {
                                RealAzkarAudioManager.playFullCategorySession(context, category, AzkarReciter.ALAFASY_SESSION)
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isAlafasySelected) {
                            if (isDark) EmeraldPrimary.copy(alpha = 0.85f) else EmeraldPrimary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isAlafasySelected) GoldAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("azkar_reciter_alafasy_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Headphones,
                                contentDescription = null,
                                tint = if (isAlafasySelected) GoldAccentLight else GoldAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isArabic) "العفاسي • جلسة كاملة" else "Alafasy • Full Session",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isAlafasySelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            when {
                                isActiveInThisCategory && isRealAudioBuffering -> {
                                    RealAzkarAudioManager.stop(context)
                                }
                                isActiveInThisCategory -> {
                                    RealAzkarAudioManager.togglePlayPause(context)
                                }
                                selectedReciter == AzkarReciter.ALAFASY_SESSION -> {
                                    RealAzkarAudioManager.playFullCategorySession(context, category, AzkarReciter.ALAFASY_SESSION)
                                }
                                else -> {
                                    val firstTarget = displayedItems.firstOrNull() ?: categoryItems.firstOrNull()
                                    if (firstTarget != null) {
                                        RealAzkarAudioManager.playItem(
                                            context = context,
                                            item = firstTarget,
                                            playlist = displayedItems.ifEmpty { categoryItems },
                                            autoAdvance = true
                                        )
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            isActiveInThisCategory && isRealAudioPlaying -> Color(0xFF0F766E)
                            isActiveInThisCategory && isRealAudioBuffering -> Color(0xFFB45309)
                            else -> EmeraldPrimary
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp)
                            .testTag("azkar_audio_auto_play_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (isActiveInThisCategory && isRealAudioBuffering) {
                                CircularProgressIndicator(
                                    color = GoldAccentLight,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = when {
                                        isActiveInThisCategory && isRealAudioPlaying -> Icons.Default.Pause
                                        isActiveInThisCategory -> Icons.Default.PlayArrow
                                        else -> Icons.Default.VolumeUp
                                    },
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = when {
                                    isActiveInThisCategory && isRealAudioBuffering ->
                                        if (isArabic) "جارٍ تحميل الصوت الحقيقي..." else "Loading real voice..."
                                    isActiveInThisCategory && isRealAudioPlaying ->
                                        if (isArabic) "إيقاف مؤقت • صوت حقيقي" else "Pause • Real Voice"
                                    isActiveInThisCategory ->
                                        if (isArabic) "متابعة الاستماع" else "Resume Listening"
                                    selectedReciter == AzkarReciter.ALAFASY_SESSION ->
                                        if (isArabic) "استماع للجلسة بصوت العفاسي 🎧" else "Listen Full Session 🎧"
                                    else ->
                                        if (isArabic) "استماع بصوت حقيقي (تلقائي) 🔊" else "Listen Real Voice (Auto) 🔊"
                                },
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (isActiveInThisCategory) {
                        Surface(
                            onClick = { RealAzkarAudioManager.stop(context) },
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFDC2626),
                            modifier = Modifier
                                .heightIn(min = 42.dp)
                                .testTag("azkar_audio_stop_button")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stop,
                                    contentDescription = if (isArabic) "إيقاف" else "Stop",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = { RealAzkarAudioManager.cyclePlaybackSpeed() },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .heightIn(min = 42.dp)
                            .testTag("azkar_audio_speed_button")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${playbackSpeed}x",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = if (isDark) GoldAccentLight else EmeraldPrimary
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = isActiveInThisCategory) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isDark) Color(0xFF0C223B) else Color(0xFFEAF3FA)
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.GraphicEq,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = currentAudioSubtitle.ifBlank { currentAudioTitle },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) GoldAccentLight else EmeraldPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (!isFullSessionMode) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { RealAzkarAudioManager.previousTrack(context) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SkipPrevious,
                                            contentDescription = if (isArabic) "الذكر السابق" else "Previous",
                                            tint = GoldAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { RealAzkarAudioManager.nextTrack(context) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SkipNext,
                                            contentDescription = if (isArabic) "الذكر التالي" else "Next",
                                            tint = GoldAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (durationMs > 1000L) {
                            val safeDuration = durationMs.coerceAtLeast(1L)
                            val sliderFraction = (currentPositionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
                            Slider(
                                value = sliderFraction,
                                onValueChange = { fraction ->
                                    RealAzkarAudioManager.seekTo((fraction * safeDuration).toLong())
                                },
                                colors = SliderDefaults.colors(
                                    thumbColor = GoldAccent,
                                    activeTrackColor = GoldAccent,
                                    inactiveTrackColor = GoldAccent.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(26.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = formatAzkarTimeMs(currentPositionMs),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (isArabic) "يُحفظ تلقائياً للعمل أوفلاين" else "Auto-cached offline",
                                    fontSize = 9.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = formatAzkarTimeMs(durationMs),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (arenaKey != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isArenaLogged) Icons.Default.EmojiEvents else Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (isArenaLogged) Color(0xFF10B981) else GoldAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (isArenaLogged) {
                                    if (isArabic) "محتسب اليوم في ميدان التحدي (+15)" else "Logged in Faith Arena (+15)"
                                } else {
                                    if (isArabic) "أتمم الأذكار لاحتساب +15 في ميدان التحدي" else "Complete to earn +15 in Faith Arena"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isArenaLogged) Color(0xFF10B981) else (if (isDark) GoldAccentLight else EmeraldPrimary)
                            )
                        }

                        if (!isArenaLogged) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = EmeraldPrimary,
                                modifier = Modifier.clickable {
                                    categoryItems.forEach { itemCounts[it.id] = it.targetCount }
                                    worshipPrefs.edit().putBoolean(arenaKey, true).apply()
                                    isArenaLogged = true
                                    Toast.makeText(
                                        context,
                                        if (isArabic) "تقبل الله طاعتك! تمت إضافة +15 في ميدان التحدي"
                                        else "+15 added to Faith Challenge Arena",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (isArabic) "أتممت (+15)" else "Done (+15)",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (displayedItems.isEmpty()) {
            EmptyStateCard(
                message = if (isArabic)
                    "تقبّل الله طاعتك! أتممت جميع أذكار هذا الباب بحمد الله"
                else
                    "May Allah accept! You have completed all Adhkar in this category",
                isDark = isDark
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                itemsIndexed(displayedItems, key = { _, item -> item.id }) { index, item ->
                    val currentCount = itemCounts[item.id] ?: 0
                    val isDone = currentCount >= item.targetCount

                    AzkarCardItem(
                        item = item,
                        indexNumber = index + 1,
                        currentCount = currentCount,
                        isDone = isDone,
                        isFavorite = favoriteIds.contains(item.id),
                        isArabic = isArabic,
                        isDark = isDark,
                        azkarFontSize = azkarFontSize,
                        showCategoryBadge = false,
                        isSpeaking = playingItemId == item.id && isRealAudioPlaying,
                        isBuffering = playingItemId == item.id && isRealAudioBuffering,
                        onToggleSpeak = {
                            if (playingItemId == item.id && (isRealAudioPlaying || isRealAudioBuffering)) {
                                RealAzkarAudioManager.stop(context)
                            } else {
                                RealAzkarAudioManager.playItem(
                                    context = context,
                                    item = item,
                                    playlist = displayedItems.ifEmpty { categoryItems },
                                    autoAdvance = false
                                )
                            }
                        },
                        onIncrement = {
                            if (currentCount < item.targetCount) {
                                itemCounts[item.id] = currentCount + 1
                            }
                        },
                        onReset = {
                            itemCounts[item.id] = 0
                        },
                        onToggleFavorite = {
                            onToggleFavorite(item.id)
                        },
                        onShareCard = onShareCard
                    )
                }
            }
        }
    }
}

private fun formatAzkarTimeMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

@Composable
fun AzkarCardItem(
    item: AzkarItem,
    indexNumber: Int = 1,
    currentCount: Int,
    isDone: Boolean,
    isFavorite: Boolean = false,
    isArabic: Boolean,
    isDark: Boolean = true,
    azkarFontSize: Float = 20f,
    showCategoryBadge: Boolean = false,
    isSpeaking: Boolean = false,
    isBuffering: Boolean = false,
    onToggleSpeak: (() -> Unit)? = null,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onToggleFavorite: () -> Unit = {},
    onShareCard: (AzkarItem) -> Unit = {},
    onOpenCategory: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var expandedTranslation by remember { mutableStateOf(!isArabic) }

    val cardContainerColor by animateColorAsState(
        targetValue = if (isDone) {
            if (isDark) Color(0xFF112A20) else Color(0xFFE6F6EE)
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "card_bg"
    )

    val borderColor = when {
        isSpeaking || isBuffering -> GoldAccent
        isDone -> Color(0xFF10B981).copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardContainerColor),
        border = BorderStroke(if (isSpeaking || isBuffering) 1.5.dp else if (isDone) 1.dp else 0.8.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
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
                            .background(
                                if (isDone) Color(0xFF10B981)
                                else if (isDark) Color(0xFF12304F)
                                else EmeraldPrimary.copy(alpha = 0.12f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$indexNumber",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDone) Color.White else if (isDark) GoldAccentLight else EmeraldPrimary
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    val badgeText = when {
                        showCategoryBadge -> if (isArabic) item.category.titleAr else item.category.titleEn
                        item.attributionAr.isNotEmpty() && isArabic -> item.attributionAr
                        item.attributionEn.isNotEmpty() && !isArabic -> item.attributionEn
                        else -> if (isArabic) item.category.titleAr else item.category.titleEn
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (item.category == AzkarCategory.SALAF_ATHKAR) {
                            GoldAccent.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                        },
                        border = BorderStroke(
                            0.5.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        ),
                        modifier = if (onOpenCategory != null) {
                            Modifier.clickable { onOpenCategory() }
                        } else Modifier
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = badgeText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (item.category == AzkarCategory.SALAF_ATHKAR) {
                                    if (isDark) GoldAccentLight else Color(0xFF8C5808)
                                } else {
                                    if (isDark) GoldAccentLight else EmeraldPrimary
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (onOpenCategory != null) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = if (isDark) GoldAccentLight else EmeraldPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Text(
                            text = getTargetCountLabel(item.targetCount, isArabic),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    if (onToggleSpeak != null) {
                        IconButton(
                            onClick = onToggleSpeak,
                            modifier = Modifier.size(36.dp)
                        ) {
                            if (isBuffering) {
                                CircularProgressIndicator(
                                    color = GoldAccent,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                                    contentDescription = if (isArabic) "استماع بصوت حقيقي" else "Listen with Real Voice",
                                    tint = if (isSpeaking) Color(0xFFDC2626) else GoldAccent,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val textContainerBg = if (isDark) Color(0xFF091B30) else Color(0xFFF4F8FC)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(textContainerBg)
                    .border(
                        width = 0.8.dp,
                        color = if (isDone) Color(0xFF10B981).copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable(enabled = !isDone) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onIncrement()
                    }
                    .padding(horizontal = 14.dp, vertical = 14.dp)
            ) {
                Text(
                    text = item.arabicText,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = azkarFontSize.sp,
                        lineHeight = (azkarFontSize * 1.72f).sp,
                        textAlign = TextAlign.Start,
                        color = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0A1D33)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            val virtueText = if (isArabic) item.virtueAr else item.virtueEn.ifEmpty { item.virtueAr }
            if (virtueText.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = virtueText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        onClick = {
                            if (!isDone) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onIncrement()
                            }
                        },
                        enabled = !isDone,
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDone) Color(0xFF10B981).copy(alpha = 0.16f)
                        else if (isDark) Color(0xFF0F2742) else Color(0xFFE8F2FA),
                        border = BorderStroke(
                            0.8.dp,
                            if (isDone) Color(0xFF10B981).copy(alpha = 0.55f)
                            else EmeraldPrimary.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.heightIn(min = 40.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(if (isDone) Color(0xFF10B981) else EmeraldPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isDone) Icons.Default.Check else Icons.Default.Add,
                                    contentDescription = if (isDone) "Done" else "Count",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = if (isDone) {
                                    if (isArabic) "اكتمل  $currentCount/${item.targetCount}" else "Done  $currentCount/${item.targetCount}"
                                } else {
                                    "$currentCount / ${item.targetCount}"
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDone) Color(0xFF10B981) else (if (isDark) Color.White else EmeraldPrimary)
                            )
                        }
                    }

                    if (currentCount > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = onReset,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Surface(
                        onClick = { onShareCard(item) },
                        shape = RoundedCornerShape(10.dp),
                        color = GoldAccent.copy(alpha = 0.14f),
                        border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.heightIn(min = 38.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Image,
                                contentDescription = "Share Image",
                                tint = if (isDark) GoldAccentLight else Color(0xFF8C5808),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isArabic) "بطاقة" else "Card",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) GoldAccentLight else Color(0xFF8C5808)
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            DuaImageShareHelper.shareDuaAsText(
                                context = context,
                                arabicText = item.arabicText,
                                sourceOrVirtue = item.virtueAr
                            )
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "Share Text",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val fullCopy = buildString {
                                append(item.arabicText)
                                if (item.attributionAr.isNotEmpty()) append("\n— ${item.attributionAr}")
                                if (item.virtueAr.isNotEmpty()) append("\n• ${item.virtueAr}")
                            }
                            val clip = ClipData.newPlainText("Dhikr", fullCopy)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(
                                context,
                                if (isArabic) "تم نسخ الذكر مع مصدره" else "Copied to clipboard",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = "Copy",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            val resolvedTranslationEn = item.translationEn.ifBlank {
                item.virtueEn.ifBlank {
                    "${item.category.titleEn} — ${item.attributionEn.ifBlank { "Prophetic Supplication & Remembrance" }}"
                }
            }
            if (resolvedTranslationEn.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { expandedTranslation = !expandedTranslation }
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic)
                            (if (expandedTranslation) "إخفاء الترجمة الإنجليزية" else "عرض الترجمة الإنجليزية (Translation)")
                        else
                            (if (expandedTranslation) "Hide English Translation" else "Show English Translation"),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isDark) GoldAccentLight.copy(alpha = 0.85f) else EmeraldPrimary,
                            fontSize = 11.sp
                        )
                    )
                    Icon(
                        imageVector = if (expandedTranslation) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Expand",
                        tint = if (isDark) GoldAccentLight.copy(alpha = 0.85f) else EmeraldPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                }

                AnimatedVisibility(visible = expandedTranslation) {
                    Text(
                        text = resolvedTranslationEn,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp
                        ),
                        modifier = Modifier.padding(top = 6.dp, start = 4.dp, end = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun EmptyStateCard(
    message: String,
    isDark: Boolean
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF0C1E34) else Color(0xFFF0F6FB)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = GoldAccent,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
            )
        }
    }
}

private fun getTargetCountLabel(target: Int, isArabic: Boolean): String {
    if (!isArabic) {
        return if (target == 1) "Once" else "$target times"
    }
    return when (target) {
        1 -> "مرة واحدة"
        2 -> "مرتان"
        in 3..10 -> "$target مرات"
        else -> "$target مرة"
    }
}

internal fun getCategoryIcon(cat: AzkarCategory): ImageVector {
    return when (cat) {
        AzkarCategory.MORNING -> Icons.Default.WbSunny
        AzkarCategory.EVENING -> Icons.Default.NightsStay
        AzkarCategory.POST_PRAYER -> Icons.Default.Mosque
        AzkarCategory.SALAF_ATHKAR -> Icons.Default.HistoryEdu
        AzkarCategory.JAWAMI_DUA -> Icons.Default.AutoAwesome
        AzkarCategory.ISTIGHFAR_TAWBAH -> Icons.Default.SelfImprovement
        AzkarCategory.SLEEP -> Icons.Default.NightsStay
        AzkarCategory.QURANIC_DUA -> Icons.Default.MenuBook
        AzkarCategory.RELIEF_ANXIETY -> Icons.Default.Spa
        AzkarCategory.PROVISION_BLESSING -> Icons.Default.Savings
        AzkarCategory.HEALING_HEALTH -> Icons.Default.Healing
        AzkarCategory.HOME_MOSQUE -> Icons.Default.Mosque
        AzkarCategory.TRAVEL -> Icons.AutoMirrored.Filled.ArrowForward
        AzkarCategory.ISTIKHARA_NEEDS -> Icons.Default.Star
        AzkarCategory.PROPHETIC_HADITHS -> Icons.Default.Book
        AzkarCategory.FORTY_NAWAWI -> Icons.Default.Book
    }
}

internal fun getCategoryAccentColor(cat: AzkarCategory, isDark: Boolean): Color {
    return when (cat) {
        AzkarCategory.MORNING -> Color(0xFFF59E0B)
        AzkarCategory.EVENING -> Color(0xFF60A5FA)
        AzkarCategory.POST_PRAYER -> Color(0xFF10B981)
        AzkarCategory.SALAF_ATHKAR -> GoldAccent
        AzkarCategory.JAWAMI_DUA -> Color(0xFFEAB308)
        AzkarCategory.ISTIGHFAR_TAWBAH -> Color(0xFF34D399)
        AzkarCategory.SLEEP -> Color(0xFF818CF8)
        AzkarCategory.QURANIC_DUA -> Color(0xFF14B8A6)
        AzkarCategory.RELIEF_ANXIETY -> Color(0xFF38BDF8)
        AzkarCategory.PROVISION_BLESSING -> Color(0xFFFBBF24)
        AzkarCategory.HEALING_HEALTH -> Color(0xFFFB7185)
        else -> if (isDark) GoldAccentLight else EmeraldPrimary
    }
}
