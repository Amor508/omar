package com.example.ui.components

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import com.example.model.PrayerDaySchedule
import com.example.model.PrayerType
import java.time.LocalTime
import java.time.Duration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.window.Dialog
import com.example.model.SoundType
import com.example.R
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight

/**
 * Upgraded Global-Class Floating Audio & Notification Control Card.
 * Features multi-color luxury gradient, source badge, reciter/station subtitle, progress bar,
 * Previous/Play-Pause/Next/Repeat/Stop controls, and a dedicated 1-tap "Mute Notification Sound" action.
 */
@Composable
fun FloatingAudioPlayerPill(
    isPlaying: Boolean,
    isPaused: Boolean = false,
    repeatMode: com.example.audio.MushafRepeatMode = com.example.audio.MushafRepeatMode.OFF,
    currentSound: SoundType?,
    customTitle: String? = null,
    customSubtitle: String? = null,
    sourceBadge: String? = null,
    progressFraction: Float = 0f,
    isNotificationSoundPlaying: Boolean = false,
    isArabic: Boolean,
    onTogglePlayPause: () -> Unit = {},
    onCycleRepeat: () -> Unit = {},
    onSkipPrevious: () -> Unit = {},
    onSkipNext: () -> Unit = {},
    onMuteNotificationSound: () -> Unit = {},
    onStopSound: () -> Unit,
    onOpenAudioScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val show = (isPlaying || isPaused) && (currentSound != null || !customTitle.isNullOrBlank())
    AnimatedVisibility(
        visible = show,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        val title = customTitle ?: if (isArabic) currentSound?.titleAr ?: "" else currentSound?.titleEn ?: ""
        val subtitle = customSubtitle ?: if (isArabic) currentSound?.subtitleAr ?: "" else currentSound?.subtitleEn ?: ""

        val cardGradient = if (isNotificationSoundPlaying) {
            Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF3B0D1E),
                    Color(0xFF5A162E),
                    Color(0xFF23153C)
                )
            )
        } else {
            Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF07192E),
                    Color(0xFF12455E),
                    Color(0xFF1F2B54)
                )
            )
        }

        val repeatLabelAr = when (repeatMode) {
            com.example.audio.MushafRepeatMode.OFF -> sourceBadge ?: if (isNotificationSoundPlaying) "🔔 تنبيه صوتي يعمل الآن" else "🎧 المشغل الصوتي الذكي"
            com.example.audio.MushafRepeatMode.PAGE_REPEAT -> "تكرار الصفحة 🔁"
            com.example.audio.MushafRepeatMode.REPEAT_3X -> "تكرار 3 مرات 3️⃣"
            com.example.audio.MushafRepeatMode.REPEAT_5X -> "تكرار 5 مرات 5️⃣"
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            shadowElevation = 12.dp,
            tonalElevation = 8.dp,
            color = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(
                    width = 1.5.dp,
                    brush = Brush.horizontalGradient(
                        listOf(GoldAccent, Color(0xFF38BDF8), GoldAccent)
                    ),
                    shape = RoundedCornerShape(22.dp)
                )
                .clickable { onOpenAudioScreen() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardGradient)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left/Right Info Area
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(GoldAccent, Color(0xFFF59E0B))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isNotificationSoundPlaying) Icons.Default.NotificationsActive else Icons.Default.GraphicEq,
                                contentDescription = "Playing",
                                tint = EmeraldPrimaryDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color.White.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = if (isArabic) repeatLabelAr else (sourceBadge ?: "Now Playing"),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = GoldAccentLight,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.sp
                                        ),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        maxLines = 1
                                    )
                                }

                                Text(
                                    text = if (isPlaying) {
                                        if (isArabic) "● يعمل الآن" else "● Live"
                                    } else {
                                        if (isArabic) "⏸ متوقف مؤقتاً" else "⏸ Paused"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isPlaying) Color(0xFF6EE7B7) else Color(0xFFFDE68A),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.5.sp
                                    ),
                                    maxLines = 1
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                ),
                                maxLines = 1
                            )

                            if (subtitle.isNotBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White.copy(alpha = 0.78f),
                                        fontSize = 10.5.sp
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Right Controls Area
                    if (isNotificationSoundPlaying) {
                        // Prominent 1-Tap Mute Notification Sound Button
                        Surface(
                            onClick = onMuteNotificationSound,
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFDC2626),
                            modifier = Modifier
                                .border(1.dp, GoldAccentLight, RoundedCornerShape(14.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeOff,
                                    contentDescription = "Mute Notification Sound",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isArabic) "إيقاف صوت الإشعار" else "Mute Alert",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp
                                    )
                                )
                            }
                        }
                    } else {
                        // Full Global Media Transport Controls
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            // Repeat Mode Button
                            IconButton(
                                onClick = onCycleRepeat,
                                modifier = Modifier
                                    .size(31.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Repeat,
                                    contentDescription = "Repeat Mode",
                                    tint = GoldAccentLight,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            // Previous Track Button
                            IconButton(
                                onClick = onSkipPrevious,
                                modifier = Modifier
                                    .size(31.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SkipPrevious,
                                    contentDescription = "Previous",
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }

                            // Play / Pause Primary Gold Button
                            IconButton(
                                onClick = onTogglePlayPause,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent)
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = EmeraldPrimaryDark,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Next Track Button
                            IconButton(
                                onClick = onSkipNext,
                                modifier = Modifier
                                    .size(31.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SkipNext,
                                    contentDescription = "Skip Next",
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }

                            // Stop / Close Button
                            IconButton(
                                onClick = onStopSound,
                                modifier = Modifier
                                    .size(31.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFDC2626).copy(alpha = 0.85f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Stop",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Smooth Progress Bar Indicator at bottom of Floating Card
                if (!isNotificationSoundPlaying && progressFraction > 0.01f) {
                    Spacer(modifier = Modifier.height(7.dp))
                    LinearProgressIndicator(
                        progress = { progressFraction.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = GoldAccent,
                        trackColor = Color.White.copy(alpha = 0.18f)
                    )
                }
            }
        }
    }
}

/**
 * Top non-overlapping banner shown when an incoming notification/alert sound plays
 * while the user is inside the Mushaf or Surah screen, so they can mute the notification sound
 * with 1 tap without overlapping the Mushaf bottom audio player.
 */
@Composable
fun FloatingNotificationSoundMuteBanner(
    visible: Boolean,
    soundTitle: String,
    isArabic: Boolean,
    onMuteSound: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            onClick = onMuteSound,
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 10.dp,
            color = Color(0xFF3B0D1E),
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .border(1.5.dp, GoldAccent, RoundedCornerShape(24.dp))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeOff,
                    contentDescription = "Mute Notification Sound",
                    tint = GoldAccent,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = if (isArabic) "🔔 يعمل الآن صوت إشعار: $soundTitle" else "🔔 Notification sound: $soundTitle",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        maxLines = 1
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFDC2626)
                ) {
                    Text(
                        text = if (isArabic) "🔇 إيقاف الصوت" else "🔇 Mute",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}



/**
 * Modern Draggable & Expandable Floating Speed Dial Button designed exactly like the App Icon with rich emerald & gold styling.
 */
@Composable
fun FloatingSpeedDialFab(
    isArabic: Boolean,
    prayerSchedule: PrayerDaySchedule?,
    onOpenQuickTasbih: () -> Unit,
    onOpenSmartAthkar: () -> Unit = {},
    onNavigateQibla: () -> Unit,
    onNavigateAudio: () -> Unit,
    onNavigateQuran: () -> Unit = {},
    onShareDailyVerse: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var totalDragDistance by remember { mutableFloatStateOf(0f) }
    
    val now = LocalTime.now()
    val nextPrayer = prayerSchedule?.prayers?.find { it.isNext }
    val timeToNext = nextPrayer?.let { Duration.between(now, it.time) }
    val isClose = timeToNext != null && !timeToNext.isNegative && timeToNext.toMinutes() < 30
    val countdownText = if (timeToNext != null) "${timeToNext.toMinutes()}m" else ""

    val emeraldGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF081B30),
            Color(0xFF13485E),
            Color(0xFF071526)
        )
    )

    Box(
        modifier = modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
    ) {
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnimatedVisibility(
                visible = expanded,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Floating Action Pill: Quick Tasbih
                    FloatingActionPill(
                        icon = Icons.Default.FormatListNumbered,
                        label = if (isArabic) "مسبحة سريعة 📿" else "Quick Tasbih 📿",
                        onClick = {
                            expanded = false
                            onOpenQuickTasbih()
                        }
                    )

                    // Floating Action Pill: Smart Athkar System
                    FloatingActionPill(
                        icon = Icons.Default.NotificationsActive,
                        label = if (isArabic) "تنبيهات الأذكار الذكية 🔔" else "Smart Athkar Reminders 🔔",
                        onClick = {
                            expanded = false
                            onOpenSmartAthkar()
                        }
                    )

                    // Floating Action Pill: Open Quran Mushaf
                    FloatingActionPill(
                        icon = Icons.Default.MenuBook,
                        label = if (isArabic) "المصحف الشريف 📖" else "Holy Quran 📖",
                        onClick = {
                            expanded = false
                            onNavigateQuran()
                        }
                    )

                    // Floating Action Pill: Qibla Compass
                    FloatingActionPill(
                        icon = Icons.Default.CompassCalibration,
                        label = if (isArabic) "اتجاه القبلة 🧭" else "Qibla Compass 🧭",
                        onClick = {
                            expanded = false
                            onNavigateQibla()
                        }
                    )

                    // Floating Action Pill: Audio Library
                    FloatingActionPill(
                        icon = Icons.Default.LibraryMusic,
                        label = if (isArabic) "الأذان والتواشيح 🎵" else "Audio Library 🎵",
                        onClick = {
                            expanded = false
                            onNavigateAudio()
                        }
                    )

                    // Floating Action Pill: Share Daily Verse
                    FloatingActionPill(
                        icon = Icons.Default.Image,
                        label = if (isArabic) "مشاركة آية اليوم 🖼️" else "Share Daily Verse 🖼️",
                        onClick = {
                            expanded = false
                            onShareDailyVerse()
                        }
                    )

                    // Floating Action Pill: System-Wide Persistent Floating Widget
                    FloatingActionPill(
                        icon = Icons.Default.AutoAwesome,
                        label = if (isArabic) "تشغيل العائم الشامل خارج التطبيق 📱" else "System-Wide Floating Widget 📱",
                        onClick = {
                            expanded = false
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !android.provider.Settings.canDrawOverlays(context)) {
                                val opened = DeviceCapabilityDetector.openOverlayPermissionSafely(context)
                                if (!opened) {
                                    android.widget.Toast.makeText(
                                        context,
                                        if (isArabic) "💚 اطمئن! يعمل هاتفك بنظام التوافق الذكي المدمج في التطبيق؛ جميع الأذكار والصلوات تعمل بكفاءة تامة دون الحاجة لإذن الظهور فوق التطبيقات ✨" else "💚 Rest assured! Your device is running our built-in Smart Compatibility Mode; all alerts and features work seamlessly ✨",
                                        android.widget.Toast.LENGTH_LONG
                                    ).show()
                                }
                            } else {
                                try {
                                    val serviceIntent = android.content.Intent(context, com.example.service.PersistentFloatingOverlayService::class.java)
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        context.startForegroundService(serviceIntent)
                                    } else {
                                        context.startService(serviceIntent)
                                    }
                                } catch (_: Throwable) {}
                            }
                        }
                    )

                    // Reset Position if moved
                    if (abs(offsetX) > 5f || abs(offsetY) > 5f) {
                        FloatingActionPill(
                            icon = Icons.Default.Refresh,
                            label = if (isArabic) "إعادة التموضع الأصلي 📍" else "Reset Floating Position 📍",
                            onClick = {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        )
                    }
                }
            }

            // Primary Main Floating Action Button Styled Exactly Like App Icon (Emerald + Gold Emblem)
            Box(
                modifier = Modifier
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { totalDragDistance = 0f },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                totalDragDistance += abs(dragAmount.x) + abs(dragAmount.y)
                                // Fixed drag direction so it moves smoothly following finger correctly
                                offsetX -= dragAmount.x
                                offsetY -= dragAmount.y
                            },
                            onDragEnd = {
                                if (totalDragDistance < 15f) {
                                    expanded = !expanded
                                }
                            }
                        )
                    }
                    .size(62.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(emeraldGradient)
                    .border(
                        2.dp,
                        Brush.linearGradient(listOf(GoldAccent, Color(0xFFFFD700), GoldAccentLight)),
                        RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(GoldAccent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (expanded) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = GoldAccent,
                            modifier = Modifier.size(28.dp)
                        )
                    } else if (isClose) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = "Prayer Countdown",
                                tint = GoldAccent,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = countdownText,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.muezzin_omar_icon),
                            contentDescription = if (isArabic) "مؤذن عمر" else "Muezzin Omar Icon",
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF0A2038),
        shadowElevation = 4.dp,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .border(1.2.dp, GoldAccent, RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 12.5.sp
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = GoldAccent,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Floating Quick Tasbih Dialog Modal allowing fast bead tapping right over any screen.
 */
@Composable
fun QuickTasbihDialog(
    isArabic: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var count by remember { mutableIntStateOf(0) }
    var target by remember { mutableIntStateOf(33) }

    val phrases = if (isArabic) listOf(
        "سُبْحَانَ اللَّهِ",
        "الْحَمْدُ لِلَّهِ",
        "اللَّهُ أَكْبَرُ",
        "أَسْتَغْفِرُ اللَّهَ",
        "لَا إِلَهَ إِلَّا اللَّهُ"
    ) else listOf(
        "Subhan Allah",
        "Alhamdulillah",
        "Allahu Akbar",
        "Astaghfirullah",
        "La ilaha illallah"
    )

    var phraseIndex by remember { mutableIntStateOf(0) }

    val emeraldGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF081B30),
            Color(0xFF144A61),
            Color(0xFF071526)
        )
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, GoldAccent, RoundedCornerShape(24.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(emeraldGradient)
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "📿 المسبحة السريعة العائمة" else "📿 Quick Floating Tasbih",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent,
                                fontSize = 16.sp
                            )
                        )

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Phrase Badge
                    Text(
                        text = phrases[phraseIndex],
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontSize = 22.sp,
                            textAlign = TextAlign.Center
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Big Tappable Bead Circle
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .clip(CircleShape)
                            .background(GoldAccent)
                            .clickable {
                                count++
                                performHapticVibration(context)
                                if (count >= target) {
                                    count = 0
                                    phraseIndex = (phraseIndex + 1) % phrases.size
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = EmeraldPrimaryDark,
                                    fontSize = 42.sp
                                )
                            )
                            Text(
                                text = "/ $target",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = EmeraldPrimaryDark.copy(alpha = 0.8f),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Reset & Switch Phrase Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        IconButton(
                            onClick = { count = 0 },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.White, modifier = Modifier.size(20.dp))
                        }

                        Surface(
                            onClick = {
                                phraseIndex = (phraseIndex + 1) % phrases.size
                                count = 0
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = if (isArabic) "تغيير الذكر 🔄" else "Switch Phrase 🔄",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = GoldAccentLight,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun performHapticVibration(context: Context) {
    try {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(35, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                vibrator.vibrate(35)
            }
        }
    } catch (_: Exception) {}
}
