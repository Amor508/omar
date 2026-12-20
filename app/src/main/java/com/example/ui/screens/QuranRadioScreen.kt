package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.QuranRadioPlayerManager
import com.example.audio.QuranRadioStation
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight

@Composable
fun QuranRadioScreen(
    settings: AppSettings,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isArabic = settings.language == AppLanguage.ARABIC

    val isPlaying by QuranRadioPlayerManager.isPlaying.collectAsState()
    val isBuffering by QuranRadioPlayerManager.isBuffering.collectAsState()
    val currentStation by QuranRadioPlayerManager.currentStation.collectAsState()
    val volume by QuranRadioPlayerManager.volume.collectAsState()
    val sleepTimerRemaining by QuranRadioPlayerManager.sleepTimerMinutesRemaining.collectAsState()
    val errorMessage by QuranRadioPlayerManager.errorMessage.collectAsState()
    val favoriteIds by QuranRadioPlayerManager.favoriteStationIds.collectAsState()

    androidx.activity.compose.BackHandler { onBack() }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        QuranRadioPlayerManager.ensureFavoritesLoaded(context)
    }

    var selectedCategory by remember { mutableStateOf("all") }

    val filteredStations = remember(selectedCategory, favoriteIds) {
        when (selectedCategory) {
            "all" -> QuranRadioPlayerManager.stations
            "favorites" -> QuranRadioPlayerManager.stations.filter { favoriteIds.contains(it.id) }
            else -> QuranRadioPlayerManager.stations.filter { it.category == selectedCategory }
        }
    }

    val pulseScale = 1.0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Header
        Surface(
            color = Color(0xFF0A1F38),
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = GoldAccentLight
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isArabic) "إذاعات القرآن الكريم المباشرة 📻" else "Live Quran Radio 24/7 📻",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = CairoFontFamily
                    )
                    Text(
                        text = if (isArabic) "بث حي متواصل • تلاوات، تفسير، ورقية شرعية" else "Live 24/7 Recitations, Tafseer & Ruqyah",
                        color = GoldAccentLight.copy(alpha = 0.85f),
                        fontSize = 11.5.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(GoldAccent.copy(alpha = 0.16f))
                        .border(1.dp, GoldAccent.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Radio,
                        contentDescription = null,
                        tint = GoldAccentLight,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Live Player Hero Console
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.65f)),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF0B2545), Color(0xFF134B6E))
                                )
                            )
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val activeStation = currentStation ?: QuranRadioPlayerManager.stations.first()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (isPlaying) Color(0xFFDC2626).copy(alpha = 0.22f) else Color.White.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, if (isPlaying) Color(0xFFEF4444) else Color.White.copy(alpha = 0.25f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .scale(if (isPlaying) pulseScale else 1f)
                                            .clip(CircleShape)
                                            .background(if (isPlaying) Color(0xFFEF4444) else Color.Gray)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when {
                                            isBuffering -> if (isArabic) "جاري الاتصال بالبث..." else "Connecting..."
                                            isPlaying -> if (isArabic) "بث مباشر الآن • على الهواء" else "LIVE ON AIR"
                                            else -> if (isArabic) "جاهز للتشغيل" else "Ready to Play"
                                        },
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (sleepTimerRemaining > 0) {
                                Surface(
                                    color = GoldAccent.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, GoldAccent)
                                ) {
                                    Text(
                                        text = if (isArabic) "⏰ إيقاف بعد $sleepTimerRemaining د" else "⏰ Stop in ${sleepTimerRemaining}m",
                                        color = GoldAccentLight,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = if (isArabic) activeStation.titleAr else activeStation.titleEn,
                            color = GoldAccentLight,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = AmiriFontFamily,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = if (isArabic) activeStation.subtitleAr else activeStation.subtitleEn,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.5.sp,
                            textAlign = TextAlign.Center
                        )

                        AnimatedVisibility(visible = errorMessage != null) {
                            Text(
                                text = errorMessage ?: "",
                                color = Color(0xFFFCA5A5),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Main Play / Pause / Stop Controls
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { QuranRadioPlayerManager.stop() },
                                enabled = isPlaying || isBuffering,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                shape = CircleShape,
                                contentPadding = PaddingValues(12.dp),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stop,
                                    contentDescription = "Stop",
                                    tint = Color.White
                                )
                            }

                            Button(
                                onClick = { QuranRadioPlayerManager.togglePlayPause(context) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    contentColor = Color(0xFF071F16)
                                ),
                                shape = CircleShape,
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier
                                    .size(66.dp)
                                    .scale(if (isPlaying) pulseScale else 1f)
                            ) {
                                if (isBuffering) {
                                    CircularProgressIndicator(
                                        color = Color(0xFF071F16),
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(28.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Play/Pause",
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Volume Slider
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = null,
                                tint = GoldAccentLight,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Slider(
                                value = volume,
                                onValueChange = { QuranRadioPlayerManager.setVolume(it) },
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = GoldAccent,
                                    activeTrackColor = GoldAccent,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                                )
                            )
                            Text(
                                text = "${(volume * 100).toInt()}%",
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(38.dp),
                                textAlign = TextAlign.End
                            )
                        }

                        // Sleep Timer Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                tint = GoldAccentLight,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isArabic) "مؤقت النوم:" else "Sleep Timer:",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            listOf(0 to (if (isArabic) "إيقاف" else "Off"), 15 to "15 د", 30 to "30 د", 45 to "45 د", 60 to "60 د").forEach { (mins, label) ->
                                val isSelected = (mins == 0 && sleepTimerRemaining == 0) || (mins > 0 && sleepTimerRemaining == mins)
                                Surface(
                                    color = if (isSelected) GoldAccent else Color.White.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.clickable { QuranRadioPlayerManager.setSleepTimer(mins) }
                                ) {
                                    Text(
                                        text = label,
                                        color = if (isSelected) Color(0xFF071F16) else Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Category Filter Strip
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val categories = listOf(
                        "all" to (if (isArabic) "✨ جميع الإذاعات" else "✨ All Stations"),
                        "favorites" to (if (isArabic) "❤️ المفضلة (${favoriteIds.size})" else "❤️ Favorites (${favoriteIds.size})"),
                        "general" to (if (isArabic) "🕋 الإذاعات العامة والحرمين" else "🕋 General & Haramain"),
                        "reciters" to (if (isArabic) "🎙️ إذاعات كبار القرّاء" else "🎙️ Famous Reciters"),
                        "tafseer" to (if (isArabic) "📚 التفسير والرقية والفتاوى" else "📚 Tafseer, Ruqyah & Fatwa")
                    )
                    categories.forEach { (catId, label) ->
                        val active = selectedCategory == catId
                        Surface(
                            color = if (active) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, if (active) GoldAccent else Color.Transparent),
                            modifier = Modifier.clickable { selectedCategory = catId }
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // 3. Stations List
            items(filteredStations, key = { it.id }) { station ->
                val isCurrent = currentStation?.id == station.id && (isPlaying || isBuffering)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (isCurrent && isPlaying) {
                                QuranRadioPlayerManager.togglePlayPause(context)
                            } else {
                                QuranRadioPlayerManager.playStation(context, station)
                            }
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrent) Color(0xFF0E2945) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        width = if (isCurrent) 1.5.dp else 1.dp,
                        color = if (isCurrent) GoldAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isCurrent) 6.dp else 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isCurrent) GoldAccent else EmeraldPrimary.copy(alpha = 0.14f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isCurrent && isBuffering) {
                                    CircularProgressIndicator(
                                        color = Color(0xFF071F16),
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isCurrent && isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = if (isCurrent) Color(0xFF071F16) else EmeraldPrimary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (isArabic) station.titleAr else station.titleEn,
                                        color = if (isCurrent) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isArabic) station.subtitleAr else station.subtitleEn,
                                    color = if (isCurrent) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val isFav = favoriteIds.contains(station.id)
                            IconButton(
                                onClick = { QuranRadioPlayerManager.toggleFavorite(context, station.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = if (isArabic) "تفضيل الإذاعة" else "Favorite station",
                                    tint = if (isFav) Color(0xFFFB7185) else if (isCurrent) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Surface(
                                color = if (isCurrent) GoldAccent.copy(alpha = 0.22f) else EmeraldPrimary.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(0.8.dp, if (isCurrent) GoldAccent else EmeraldPrimary.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = station.badgeAr,
                                    color = if (isCurrent) GoldAccentLight else EmeraldPrimary,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
