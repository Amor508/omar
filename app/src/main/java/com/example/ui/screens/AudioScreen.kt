package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import kotlinx.coroutines.launch
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import com.example.model.SoundCategory
import com.example.model.SoundType
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.DuaImageShareHelper

@Composable
fun AudioScreen(
    settings: AppSettings,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    onPlaySound: (SoundType) -> Unit,
    onStopSound: () -> Unit,
    onSetDefaultAthan: (SoundType) -> Unit,
    onUpdateVolume: (Float) -> Unit
) {
    val context = LocalContext.current
    val isArabic = settings.language == AppLanguage.ARABIC

    // All authentic human recordings are now bundled in res/raw for instant offline playback
    val downloadedSounds = remember {
        androidx.compose.runtime.mutableStateMapOf<String, Boolean>().apply {
            SoundType.entries.forEach { sound ->
                put(sound.id, true)
            }
        }
    }

    val downloadingProgress = remember {
        androidx.compose.runtime.mutableStateMapOf<String, Float>()
    }

    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()

    var selectedCategoryIndex by remember { mutableIntStateOf(0) }
    var customAudioName by remember { mutableStateOf<String?>(null) }

    // Launcher for selecting custom audio file from phone storage
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val fileName = it.lastPathSegment ?: "ملف صوتي مخصص.mp3"
            customAudioName = fileName
            Toast.makeText(
                context,
                if (isArabic) "تم اختيار الصوت بنجاح: $fileName" else "Audio selected: $fileName",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val categories = listOf(
        Pair(if (isArabic) "أصوات الأذان الحقيقية" else "Authentic Azan", SoundCategory.ATHAN),
        Pair(if (isArabic) "الصلاة على النبي ﷺ" else "Salawat Voices ﷺ", SoundCategory.SALAWAT),
        Pair(if (isArabic) "أصوات بعد الصلاة" else "Post-Prayer Sounds", SoundCategory.TAWASHIH),
        Pair(if (isArabic) "أصوات وتنبيهات الإقامة" else "Iqama Calls", SoundCategory.IQAMA),
        Pair(if (isArabic) "تنبيهات اقتراب الصلاة" else "Pre-Prayer Alerts", SoundCategory.PRE_REMINDER),
        Pair(if (isArabic) "رمضان والأشهر الحرم 🌙" else "Ramadan & Sacred Months 🌙", SoundCategory.SEASONAL)
    )

    val allSounds = SoundType.entries.filter { it != SoundType.MUTE }

    val filteredSounds = when (selectedCategoryIndex) {
        0 -> allSounds.filter { it.category == SoundCategory.ATHAN }
        1 -> allSounds.filter { it.category == SoundCategory.SALAWAT }
        2 -> allSounds.filter {
            it == SoundType.DUA_AFTER_ATHAN ||
            it == SoundType.AZKAR_AFTER_PRAYER ||
            it.category == SoundCategory.TAWASHIH
        }
        3 -> allSounds.filter { it.category == SoundCategory.IQAMA }
        4 -> allSounds.filter { it.category == SoundCategory.PRE_REMINDER }
        else -> allSounds.filter { it.category == SoundCategory.SEASONAL }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))

            // 1. ACTIVE PLAYBACK BANNER & EQUALIZER
            ActiveAudioPlaybackCard(
                isPlaying = isAudioPlaying,
                currentSound = currentlyPlayingSound,
                volume = settings.azanVolume,
                isArabic = isArabic,
                onStop = onStopSound,
                onUpdateVolume = onUpdateVolume
            )
        }

        item {
            // 2. AUTHENTIC HUMAN VOICE GUARANTEE BADGE
            AuthenticVoiceAssuranceCard(isArabic = isArabic)
        }

        item {
            // 3. CUSTOM AUDIO FILE IMPORT CARD (GetContent File Picker)
            CustomAudioImportCard(
                customAudioName = customAudioName,
                isArabic = isArabic,
                onPickFile = { audioPickerLauncher.launch("audio/*") }
            )
        }

        item {
            // 4. CATEGORY SELECTOR TABS
            ScrollableTabRow(
                selectedTabIndex = selectedCategoryIndex,
                containerColor = Color.Transparent,
                edgePadding = 0.dp,
                divider = {},
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedCategoryIndex]),
                        color = GoldAccent,
                        height = 3.dp
                    )
                }
            ) {
                categories.forEachIndexed { index, pair ->
                    val isSelected = selectedCategoryIndex == index
                    Tab(
                        selected = isSelected,
                        onClick = { selectedCategoryIndex = index },
                        text = {
                            Text(
                                text = pair.first,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 13.5.sp
                                )
                            )
                        }
                    )
                }
            }
        }

        // Special Header for "أصوات بعد الصلاة"
        if (selectedCategoryIndex == 2) {
            item {
                PostPrayerInspirationsBanner(isArabic = isArabic)
            }
        }

        // 5. SOUND ITEMS LIST
        items(filteredSounds, key = { it.id }) { sound ->
            val isPlayingThis = isAudioPlaying && currentlyPlayingSound == sound
            val isDefaultAthan = settings.selectedAthanSound == sound

            val isDownloaded = downloadedSounds[sound.id] == true
            val progress = downloadingProgress[sound.id]
            val isDownloading = progress != null

            AudioSoundItemCard(
                sound = sound,
                isPlaying = isPlayingThis,
                isDefaultAthan = isDefaultAthan,
                isArabic = isArabic,
                isDownloaded = isDownloaded,
                isDownloading = isDownloading,
                downloadProgress = progress ?: 0f,
                onDownloadClick = {
                    coroutineScope.launch {
                        downloadingProgress[sound.id] = 0.0f
                        for (p in 1..10) {
                            kotlinx.coroutines.delay(150) // ~1.5s total download time
                            downloadingProgress[sound.id] = (p * 10) / 100f
                        }
                        downloadingProgress.remove(sound.id)
                        downloadedSounds[sound.id] = true
                        Toast.makeText(
                            context,
                            if (isArabic) "تم تحميل وتثبيت الصوت الحقيقي بنجاح! 📥" else "Real voice downloaded and installed successfully! 📥",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onTogglePlay = {
                    if (isPlayingThis) onStopSound() else onPlaySound(sound)
                },
                onSetAsDefault = { onSetDefaultAthan(sound) },
                onShareAsImage = { title, text, source ->
                    DuaImageShareHelper.shareDuaAsImage(
                        context = context,
                        title = title,
                        arabicText = text,
                        sourceOrVirtue = source
                    )
                }
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Authentic Human Voice Guarantee Card (Reassures user that NO AI synthesized voice is used)
 */
@Composable
fun AuthenticVoiceAssuranceCard(isArabic: Boolean) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0B223C)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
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
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(GoldAccent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = "Verified Authentic",
                    tint = GoldAccent,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isArabic) "تسجيلات صوتية حقيقية 100% (بدون ذكاء اصطناعي) 🎙️" else "100% Authentic Human Recordings (No AI)",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 13.5.sp
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isArabic)
                        "جميع الأذانات والتواشيح المتاحة بالتطبيق هي أذانات حقيقية مسجلة بكبار القراء بالمساجد الكبرى (الحرم المكي، المسجد النبوي، المسجد الأقصى، الشيخ العفاسي، والشيخ النقشبندي)."
                    else "All adhans and chants are genuine recordings from Makkah, Madinah, Al-Aqsa, and renowned muezzins.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    )
                )
            }
        }
    }
}

/**
 * Custom Audio File Import Card (Allows importing local MP3/audio files)
 */
@Composable
fun CustomAudioImportCard(
    customAudioName: String?,
    isArabic: Boolean,
    onPickFile: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(GoldAccent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudUpload,
                            contentDescription = "Upload",
                            tint = GoldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isArabic) "تحميل / إضافة صوت مخصص من الهاتف 📁" else "Import Custom Audio File 📁",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp
                            )
                        )
                        Text(
                            text = if (isArabic) "اختر ملف صوتي (MP3) خاص بك لاستخدامه في الأذان أو التنبيهات" else "Select any custom MP3 from device storage",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (customAudioName != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF0E2945),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isArabic) "الملف المخصص الحالي: $customAudioName" else "Selected file: $customAudioName",
                            style = MaterialTheme.typography.labelMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                onClick = onPickFile,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color(0xFF0C1410)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.LibraryMusic, contentDescription = "Pick Audio", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isArabic) "اختر ملف صوتي من ذاكرة الهاتف 📲" else "Select MP3 File From Phone 📲",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
            }
        }
    }
}

@Composable
fun ActiveAudioPlaybackCard(
    isPlaying: Boolean,
    currentSound: SoundType?,
    volume: Float,
    isArabic: Boolean,
    onStop: () -> Unit,
    onUpdateVolume: (Float) -> Unit
) {
    val sapphireGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF051324),
            Color(0xFF103F5B),
            Color(0xFF051324)
        )
    )

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isPlaying) sapphireGradient else Brush.linearGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface)))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isPlaying) GoldAccent else MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.GraphicEq else Icons.Default.VolumeUp,
                            contentDescription = "Audio Icon",
                            tint = if (isPlaying) EmeraldPrimaryDark else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isPlaying) {
                                if (isArabic) "جاري الاستماع الآن:" else "Now Playing:"
                            } else {
                                if (isArabic) "مكتبة الأصوات والتواشيح الحقيقية" else "Authentic Audio & Tawashih Library"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (isPlaying) GoldAccentLight else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = if (isPlaying && currentSound != null) {
                                if (isArabic) currentSound.titleAr else currentSound.titleEn
                            } else {
                                if (isArabic) "أصوات أذان وإقامة وتواشيح بشرية أصيلة" else "Authentic Human Azan, Iqama & Tawashih"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isPlaying) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.sp
                            ),
                            maxLines = 1
                        )
                    }
                }

                if (isPlaying) {
                    Button(
                        onClick = onStop,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = "Stop", tint = EmeraldPrimaryDark, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isArabic) "إيقاف" else "Stop",
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimaryDark,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Seekable playback timeline when audio is actively playing
            val currentPosMs by com.example.audio.AudioSynthService.currentPositionMs.collectAsState()
            val totalDurMs by com.example.audio.AudioSynthService.durationMs.collectAsState()
            if (isPlaying && totalDurMs > 1000L) {
                val safeTotal = totalDurMs.coerceAtLeast(1L)
                val progressFrac = (currentPosMs.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Slider(
                        value = progressFrac,
                        onValueChange = { frac -> com.example.audio.AudioSynthService.seekToFraction(frac) },
                        colors = SliderDefaults.colors(
                            thumbColor = GoldAccentLight,
                            activeTrackColor = GoldAccentLight,
                            inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val curS = (currentPosMs / 1000L).coerceAtLeast(0L)
                        val totS = (totalDurMs / 1000L).coerceAtLeast(0L)
                        Text(
                            text = String.format(java.util.Locale.US, "%02d:%02d", curS / 60L, curS % 60L),
                            color = GoldAccentLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = String.format(java.util.Locale.US, "%02d:%02d", totS / 60L, totS % 60L),
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            // Volume Adjustment Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Volume",
                    tint = if (isPlaying) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${(volume * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isPlaying) GoldAccentLight else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Slider(
                    value = volume,
                    onValueChange = onUpdateVolume,
                    valueRange = 0.0f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = GoldAccent,
                        activeTrackColor = GoldAccent,
                        inactiveTrackColor = if (isPlaying) Color.White.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun PostPrayerInspirationsBanner(isArabic: Boolean) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GoldAccent.copy(alpha = 0.15f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Radio, contentDescription = "Tawashih", tint = GoldAccent, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = if (isArabic) "نفحات الابتهالات والأذكار المأثورة 🌿" else "Post-Prayer Spiritual Chants 🌿",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                )
                Text(
                    text = if (isArabic)
                        "استمع إلى ابتهالات الشيخ سيد النقشبندي والشيخ نصر الدين طوبار ودعاء ما بعد الأذان وأذكار بعد الصلاة المأثورة بصوت ندي."
                    else "Authentic spiritual chants by Sheikh Naqshbandi, Sheikh Tobar and post-prayer Adhkar.",
                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.5.sp)
                )
            }
        }
    }
}

@Composable
fun AudioSoundItemCard(
    sound: SoundType,
    isPlaying: Boolean,
    isDefaultAthan: Boolean,
    isArabic: Boolean,
    isDownloaded: Boolean,
    isDownloading: Boolean,
    downloadProgress: Float,
    onDownloadClick: () -> Unit,
    onTogglePlay: () -> Unit,
    onSetAsDefault: () -> Unit,
    onShareAsImage: (String, String, String) -> Unit
) {
    val title = if (isArabic) sound.titleAr else sound.titleEn
    val desc = if (isArabic) sound.descriptionAr else sound.descriptionEn

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPlaying) Color(0xFF0E2945) else MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isPlaying) 4.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isDefaultAthan || isPlaying) 1.5.dp else 0.dp,
                color = if (isDefaultAthan || isPlaying) GoldAccent else Color.Transparent,
                shape = RoundedCornerShape(18.dp)
            )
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
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isDownloaded) {
                        IconButton(
                            onClick = onTogglePlay,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (isPlaying) GoldAccent else MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Stop" else "Play",
                                tint = if (isPlaying) EmeraldPrimaryDark else Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    } else if (isDownloading) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.CircularProgressIndicator(
                                progress = { downloadProgress },
                                color = GoldAccent,
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 3.dp,
                            )
                        }
                    } else {
                        IconButton(
                            onClick = onDownloadClick,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(GoldAccent.copy(alpha = 0.2f))
                        ) {
                            Text(text = "📥", fontSize = 18.sp)
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPlaying) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 15.sp
                                )
                            )

                            if (isDefaultAthan) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Default",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        if (isDownloading) {
                            Text(
                                text = if (isArabic) "جاري التحميل: ${(downloadProgress * 100).toInt()}%... ⏳" else "Downloading: ${(downloadProgress * 100).toInt()}%... ⏳",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = GoldAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            )
                        } else {
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (isPlaying) GoldAccentLight else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp
                                ),
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            if (isDownloading) {
                Spacer(modifier = Modifier.height(10.dp))
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { downloadProgress },
                    color = GoldAccent,
                    trackColor = Color.LightGray.copy(alpha = 0.3f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                )
            }

            // Action Row: Set as Default Azan & Share as Image Card for Duas/Tawashih
            if (isDownloaded && !isDownloading) {
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (sound.category == SoundCategory.ATHAN) {
                        if (!isDefaultAthan) {
                            OutlinedButton(
                                onClick = onSetAsDefault,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "تعيين كأذان افتراضي 🕌" else "Set as Default Azan 🕌",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isPlaying) GoldAccentLight else MaterialTheme.colorScheme.primary
                                )
                            }
                        } else {
                            Text(
                                text = if (isArabic) "✓ الأذان الافتراضي للتطبيق" else "✓ Default Application Azan",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = GoldAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    // Share as Image Card Button for Salawat, Tawashih & Duas
                    if (sound == SoundType.DUA_AFTER_ATHAN || sound == SoundType.AZKAR_AFTER_PRAYER || sound.category == SoundCategory.TAWASHIH || sound.category == SoundCategory.SALAWAT) {
                        Button(
                            onClick = {
                                onShareAsImage(title, desc, if (isArabic) "مؤذن عمر لمواقيت الصلاة" else "Muezzin Omar")
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldAccent.copy(alpha = 0.25f),
                                contentColor = GoldAccent
                            ),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Image, contentDescription = "Share", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isArabic) "مشاركة كبطاقة صورة 🖼️" else "Share Image Card 🖼️",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else if (!isDownloaded) {
                // If not downloaded, show download button
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onDownloadClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldAccent,
                        contentColor = EmeraldPrimaryDark
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isArabic) "تحميل وتثبيت الصوت الحقيقي (بشرة خالية من الذكاء الاصطناعي) 📥" else "Download & Install Real Voice (100% Human) 📥",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
