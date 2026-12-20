package com.example.service

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.NavigateBefore
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.AudioSynthService
import com.example.audio.QuranMushafAudioManager
import com.example.audio.QuranRadioPlayerManager
import com.example.audio.QuranSurahAudioManager
import com.example.audio.RealAzkarAudioManager
import com.example.calculator.PrayerTimeCalculator
import com.example.data.HourlyDhikrDatabase
import com.example.data.SettingsDataStore
import com.example.model.AppLanguage
import com.example.model.PrayerTime
import com.example.model.PrayerType
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class OverlayMode {
    COUNTDOWN,
    WIRD,
    TASBIH,
    SETTINGS
}

private data class OverlayTasbihPhrase(
    val textAr: String,
    val textEn: String,
    val target: Int
)

private val OVERLAY_TASBIH_PHRASES = listOf(
    OverlayTasbihPhrase("سبحان الله", "SubhanAllah", 33),
    OverlayTasbihPhrase("الحمد لله", "Alhamdulillah", 33),
    OverlayTasbihPhrase("الله أكبر", "Allahu Akbar", 33),
    OverlayTasbihPhrase("أستغفر الله العظيم", "Astaghfirullah", 100),
    OverlayTasbihPhrase("اللهم صلِّ على محمد ﷺ", "Allahumma Salli ala Muhammad", 100)
)

@Composable
fun FloatingOverlayContent(
    refreshNonce: Int = 0,
    onDragStart: (Boolean) -> Unit = {},
    onDrag: (Float, Float, Boolean) -> Unit = { _, _, _ -> },
    onDragEnd: (Boolean) -> Unit = {},
    onExpandedChange: (Boolean) -> Unit = {},
    onCloseService: () -> Unit,
    onOpenApp: (String?) -> Unit
) {
    val context = LocalContext.current
    val settingsRepo = remember { SettingsDataStore(context) }
    var settings by remember(refreshNonce) { mutableStateOf(settingsRepo.loadSettings()) }
    val isArabic = settings.language == AppLanguage.ARABIC

    var isExpanded by remember { mutableStateOf(false) }
    var activeMode by remember { mutableStateOf(if (settings.isOverlayCountdownEnabled) OverlayMode.COUNTDOWN else OverlayMode.WIRD) }
    var lastInteractionMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var isDimmed by remember { mutableStateOf(false) }

    // Cached daily prayer schedule (recomputed ONLY when date/settings change — never per second!)
    var cachedDate by remember { mutableStateOf<LocalDate?>(null) }
    var cachedPrayers by remember { mutableStateOf<List<PrayerTime>>(emptyList()) }
    var countdownText by remember { mutableStateOf("--:--:--") }
    var shortCountdownText by remember { mutableStateOf("--:--") }
    var nextPrayerName by remember { mutableStateOf(if (isArabic) "الصلاة" else "Prayer") }
    var nextPrayerType by remember { mutableStateOf(PrayerType.DHUHR) }
    var prevPrayerType by remember { mutableStateOf(PrayerType.FAJR) }
    var prayerIntervalProgress by remember { mutableFloatStateOf(0.5f) }

    // Live Worship & Silent state
    var isSilentModeNow by remember { mutableStateOf(PrayerAlarmReceiver.isSilentModeActiveNow(context)) }
    var loggedPrayersVersion by remember { mutableIntStateOf(0) }

    // Unified Audio & Radio State
    val isAdhanPlaying by AudioSynthService.isPlaying.collectAsState(initial = false)
    val isSurahPlaying by QuranSurahAudioManager.isPlaying.collectAsState(initial = false)
    val isMushafPlaying by QuranMushafAudioManager.isPlaying.collectAsState(initial = false)
    val isAzkarPlaying by RealAzkarAudioManager.isPlaying.collectAsState(initial = false)
    val isRadioPlaying by QuranRadioPlayerManager.isPlaying.collectAsState(initial = false)
    val currentSurahName by QuranSurahAudioManager.currentSurahName.collectAsState(initial = "")
    val currentMushafTitle by QuranMushafAudioManager.currentTitle.collectAsState(initial = "")
    val currentAzkarTitle by RealAzkarAudioManager.currentTitle.collectAsState(initial = "")
    val currentRadioStation by QuranRadioPlayerManager.currentStation.collectAsState(initial = null)
    val isAnyAudioPlaying = isAdhanPlaying || isSurahPlaying || isMushafPlaying || isAzkarPlaying || isRadioPlaying

    // Dhikr carousel state
    var dhikrCategoryFilter by remember { mutableIntStateOf(0) } // 0=All, 1=Quran, 2=Hadith, 3=Dhikr
    var dhikrAutoRotate by remember { mutableStateOf(true) }
    var dhikrIndex by remember { mutableIntStateOf(0) }
    val filteredDhikrList = remember(dhikrCategoryFilter) {
        val all = HourlyDhikrDatabase.ITEMS
        when (dhikrCategoryFilter) {
            1 -> all.filter { it.titleAr.contains("قرآن") || it.titleAr.contains("آية") || it.sourceAr.contains("سورة") }.ifEmpty { all }
            2 -> all.filter { it.titleAr.contains("حديث") || it.sourceAr.contains("البخاري") || it.sourceAr.contains("مسلم") }.ifEmpty { all }
            3 -> all.filter { it.titleAr.contains("ذكر") || it.titleAr.contains("استغفار") || it.titleAr.contains("دعاء") }.ifEmpty { all }
            else -> all
        }
    }
    val currentDhikr = filteredDhikrList[dhikrIndex % filteredDhikrList.size]

    // Persistent Floating Tasbih state
    val tasbihPrefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "omar_overlay_tasbih_prefs") }
    var tasbihPhraseIdx by remember { mutableIntStateOf(tasbihPrefs.getInt("phrase_idx", 0).coerceIn(0, OVERLAY_TASBIH_PHRASES.lastIndex)) }
    var tasbihCount by remember { mutableIntStateOf(tasbihPrefs.getInt("count", 0)) }
    var tasbihTotalToday by remember { mutableIntStateOf(tasbihPrefs.getInt("total_today", 0)) }
    val currentPhrase = OVERLAY_TASBIH_PHRASES[tasbihPhraseIdx]

    fun triggerHaptic(ms: Long, doublePulse: Boolean = false) {
        try {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    if (doublePulse) {
                        vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0L, 45L, 65L, 70L), -1))
                    } else {
                        vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
                    }
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(ms)
                }
            }
        } catch (_: Throwable) {}
    }

    LaunchedEffect(isExpanded) {
        lastInteractionMs = System.currentTimeMillis()
        isDimmed = false
        onExpandedChange(isExpanded)
        if (isExpanded) {
            isSilentModeNow = PrayerAlarmReceiver.isSilentModeActiveNow(context)
        }
    }

    // Auto-rotate dhikr every 30s when enabled
    LaunchedEffect(dhikrAutoRotate, dhikrCategoryFilter) {
        if (!dhikrAutoRotate) return@LaunchedEffect
        while (true) {
            delay(30_000L)
            dhikrIndex++
        }
    }

    // Lightweight 1-second countdown ticker (recalculates PrayerTimeCalculator ONLY once per day or settings refresh!)
    LaunchedEffect(refreshNonce, settings.customLatitude, settings.customLongitude, settings.customTimeZoneId, settings.language) {
        AudioSynthService.init(context)
        while (true) {
            val zoneId = NotificationOrchestrator.resolveZoneId(settings)
            val today = LocalDate.now(zoneId)
            val ar = settings.language == AppLanguage.ARABIC
            val isFriday = today.dayOfWeek == java.time.DayOfWeek.FRIDAY

            if (cachedDate != today || cachedPrayers.isEmpty()) {
                val schedule = PrayerTimeCalculator.calculatePrayerTimes(
                    date = today,
                    latitude = settings.customLatitude,
                    longitude = settings.customLongitude,
                    timeZoneId = settings.customTimeZoneId,
                    settings = settings
                )
                cachedPrayers = schedule.prayers.filter { it.type != PrayerType.SUNRISE }
                cachedDate = today
            }

            val obligatory = cachedPrayers
            if (obligatory.isNotEmpty()) {
                val nowTime = LocalTime.now(zoneId)
                val nextIdx = obligatory.indexOfFirst { it.time.isAfter(nowTime) }.let { if (it == -1) 0 else it }
                val prevIdx = if (nextIdx == 0) obligatory.lastIndex else nextIdx - 1
                val nextP = obligatory[nextIdx]
                val prevP = obligatory[prevIdx]

                nextPrayerType = nextP.type
                prevPrayerType = prevP.type
                nextPrayerName = nextP.type.getDisplayName(ar, isFriday)

                val remDur = Duration.between(nowTime, nextP.time)
                val remSecs = if (remDur.isNegative) remDur.seconds + 86400L else remDur.seconds
                val h = remSecs / 3600L
                val m = (remSecs % 3600L) / 60L
                val s = remSecs % 60L
                countdownText = String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
                shortCountdownText = if (h > 0) {
                    String.format(Locale.US, "%d:%02d", h, m)
                } else {
                    String.format(Locale.US, "%02d:%02d", m, s)
                }

                val totalSpan = Duration.between(prevP.time, nextP.time).let {
                    if (it.isNegative || it.isZero) it.seconds + 86400L else it.seconds
                }.coerceAtLeast(1L)
                prayerIntervalProgress = (1f - (remSecs.toFloat() / totalSpan.toFloat())).coerceIn(0.03f, 1f)
            }

            // Gentle Auto-Dim check when collapsed and idle for >6 seconds
            if (!isExpanded && settings.isOverlayAutoDimEnabled) {
                isDimmed = (System.currentTimeMillis() - lastInteractionMs) > 6_000L
            } else {
                isDimmed = false
            }

            delay(1000L)
        }
    }

    val targetAlpha = when {
        isExpanded -> settings.overlayTransparency.coerceAtLeast(0.88f)
        isDimmed -> minOf(settings.overlayTransparency, 0.45f)
        else -> settings.overlayTransparency
    }
    val animatedAlpha by animateFloatAsState(
        targetValue = targetAlpha,
        animationSpec = tween(durationMillis = 380),
        label = "overlay_alpha"
    )

    val emeraldGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFF07172A), Color(0xFF12425C), Color(0xFF07172A))
    )

    Box(
        modifier = Modifier
            .padding(4.dp)
            .graphicsLayer(alpha = animatedAlpha)
    ) {
        if (!isExpanded) {
            val bubbleScale = settings.overlaySizeScale.coerceIn(0.75f, 1.35f)
            val dragDistance = remember { mutableFloatStateOf(0f) }

            Box(
                modifier = Modifier
                    .graphicsLayer(scaleX = bubbleScale, scaleY = bubbleScale)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = {
                                dragDistance.floatValue = 0f
                                lastInteractionMs = System.currentTimeMillis()
                                isDimmed = false
                                onDragStart(false)
                            },
                            onDragEnd = {
                                lastInteractionMs = System.currentTimeMillis()
                                if (dragDistance.floatValue < 14f) {
                                    onDragEnd(false)
                                    isExpanded = true
                                } else {
                                    onDragEnd(false)
                                }
                            },
                            onDragCancel = {
                                onDragEnd(false)
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragDistance.floatValue += kotlin.math.abs(dragAmount.x) + kotlin.math.abs(dragAmount.y)
                                onDrag(dragAmount.x, dragAmount.y, false)
                            }
                        )
                    }
                    .clickable {
                        lastInteractionMs = System.currentTimeMillis()
                        isDimmed = false
                        isExpanded = true
                    }
                    .testTag("floating_overlay_collapsed_trigger")
            ) {
                if (settings.isOverlayMiniPillMode) {
                    // Sleek Smart Mini-Pill Mode
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        shadowElevation = 12.dp,
                        color = Color.Transparent,
                        border = BorderStroke(1.5.dp, GoldAccent),
                        modifier = Modifier.heightIn(min = 42.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .background(emeraldGradient)
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Image(
                                    painter = painterResource(id = R.drawable.muezzin_omar_icon),
                                    contentDescription = if (isArabic) "مؤذن عمر" else "Muezzin Omar",
                                    modifier = Modifier.size(26.dp).clip(RoundedCornerShape(6.dp))
                                )
                                if (isAnyAudioPlaying) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(GoldAccent)
                                            .align(Alignment.TopEnd)
                                    )
                                }
                            }
                            if (settings.isOverlayCountdownEnabled) {
                                Column(horizontalAlignment = Alignment.Start) {
                                    Text(
                                        text = nextPrayerName,
                                        color = GoldAccentLight,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 11.sp
                                    )
                                    Text(
                                        text = shortCountdownText,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        lineHeight = 14.sp
                                    )
                                }
                            } else {
                                Text(
                                    text = if (isArabic) currentDhikr.textAr else currentDhikr.textEn,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 130.dp)
                                )
                            }
                        }
                    }
                } else {
                    // Classic Circular App Icon Bubble
                    Surface(
                        shape = CircleShape,
                        shadowElevation = 14.dp,
                        color = Color.Transparent,
                        modifier = Modifier
                            .size(58.dp)
                            .border(2.dp, GoldAccent, CircleShape)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .background(emeraldGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.muezzin_omar_icon),
                                contentDescription = if (isArabic) "مؤذن عمر" else "Muezzin Omar",
                                modifier = Modifier.size(40.dp).clip(CircleShape)
                            )
                            if (isAnyAudioPlaying) {
                                Box(
                                    modifier = Modifier
                                        .size(11.dp)
                                        .clip(CircleShape)
                                        .background(GoldAccent)
                                        .align(Alignment.TopEnd)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Expanded Smart Card (never distorted by bubble scale!)
            Card(
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF07172A)),
                modifier = Modifier
                    .width(326.dp)
                    .border(1.5.dp, GoldAccent, RoundedCornerShape(22.dp))
                    .testTag("floating_overlay_expanded_card")
            ) {
                Column(
                    modifier = Modifier
                        .padding(13.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Drag Handle Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { onDragStart(true) },
                                    onDragEnd = { onDragEnd(true) },
                                    onDragCancel = { onDragEnd(true) },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        onDrag(dragAmount.x, dragAmount.y, true)
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp, 4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(GoldAccent.copy(alpha = 0.55f))
                        )
                    }

                    // Header Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.muezzin_omar_icon),
                                contentDescription = null,
                                modifier = Modifier.size(22.dp).clip(RoundedCornerShape(5.dp))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) "مُؤَذِّنُ عُمَرْ • النافذة الذكية" else "Muezzin Omar • Smart Overlay",
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        IconButton(
                            onClick = { isExpanded = false },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isArabic) "تصغير" else "Minimize",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 4 Mode Selector Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0E2B45), RoundedCornerShape(10.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (settings.isOverlayCountdownEnabled) {
                            OverlayTabChip(
                                label = if (isArabic) "مواقيت" else "Times",
                                selected = activeMode == OverlayMode.COUNTDOWN,
                                modifier = Modifier.weight(1f),
                                onClick = { activeMode = OverlayMode.COUNTDOWN }
                            )
                        }
                        OverlayTabChip(
                            label = if (isArabic) "الذكر" else "Dhikr",
                            selected = activeMode == OverlayMode.WIRD,
                            modifier = Modifier.weight(1f),
                            onClick = { activeMode = OverlayMode.WIRD }
                        )
                        OverlayTabChip(
                            label = if (isArabic) "تسبيح" else "Tasbih",
                            selected = activeMode == OverlayMode.TASBIH,
                            modifier = Modifier.weight(1f),
                            onClick = { activeMode = OverlayMode.TASBIH }
                        )
                        OverlayTabChip(
                            label = if (isArabic) "ضبط" else "Prefs",
                            selected = activeMode == OverlayMode.SETTINGS,
                            modifier = Modifier.weight(1f),
                            onClick = { activeMode = OverlayMode.SETTINGS }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Mode Body
                    when (activeMode) {
                        OverlayMode.COUNTDOWN -> {
                            val zoneId = NotificationOrchestrator.resolveZoneId(settings)
                            val dateKey = remember(cachedDate) {
                                (cachedDate ?: LocalDate.now(zoneId)).format(DateTimeFormatter.ISO_LOCAL_DATE)
                            }
                            val worshipPrefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "worship_tracker_prefs") }
                            val isPrevPrayed = remember(loggedPrayersVersion, prevPrayerType, dateKey) {
                                worshipPrefs.getBoolean("${dateKey}_${prevPrayerType.name.lowercase()}", false)
                            }
                            val isFridayToday = (cachedDate ?: LocalDate.now(zoneId)).dayOfWeek == java.time.DayOfWeek.FRIDAY
                            val prevPrayerName = prevPrayerType.getDisplayName(isArabic, isFridayToday)

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF0E2B45),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (isArabic) "متبقي على صلاة $nextPrayerName ⏳" else "Until $nextPrayerName Prayer ⏳",
                                        color = GoldAccentLight,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = countdownText,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 26.sp,
                                        letterSpacing = 1.2.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { prayerIntervalProgress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = GoldAccent,
                                        trackColor = Color(0xFF07172A)
                                    )

                                    // Compact 5-Prayer Strip
                                    if (cachedPrayers.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(9.dp))
                                        val tf = remember { DateTimeFormatter.ofPattern("hh:mm", Locale.US) }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            cachedPrayers.forEach { p ->
                                                val isNextP = p.type == nextPrayerType
                                                val done = remember(loggedPrayersVersion, p.type, dateKey) {
                                                    worshipPrefs.getBoolean("${dateKey}_${p.type.name.lowercase()}", false)
                                                }
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(if (isNextP) GoldAccent.copy(alpha = 0.2f) else Color.Transparent)
                                                        .padding(horizontal = 4.dp, vertical = 3.dp)
                                                ) {
                                                    Text(
                                                        text = p.type.getDisplayName(isArabic, isFridayToday),
                                                        color = if (isNextP) GoldAccent else Color(0xFFCDE2DC),
                                                        fontSize = 9.sp,
                                                        fontWeight = if (isNextP) FontWeight.Bold else FontWeight.Medium
                                                    )
                                                    Text(
                                                        text = p.time.format(tf),
                                                        color = if (done) Color(0xFF34D399) else Color.White,
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(9.dp))
                                    // Quick 1-Tap Action Row: Mark Previous Prayer Done + Mosque Silent Toggle
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(9.dp),
                                            color = if (isPrevPrayed) Color(0xFF10B981).copy(alpha = 0.25f) else Color(0xFF134461),
                                            border = BorderStroke(1.dp, if (isPrevPrayed) Color(0xFF34D399) else GoldAccent.copy(alpha = 0.35f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable {
                                                    val newVal = !isPrevPrayed
                                                    worshipPrefs.edit().putBoolean("${dateKey}_${prevPrayerType.name.lowercase()}", newVal).apply()
                                                    loggedPrayersVersion++
                                                    triggerHaptic(18L)
                                                }
                                                .testTag("overlay_quick_log_prayer")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = if (isPrevPrayed) Color(0xFF34D399) else GoldAccentLight,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = if (isPrevPrayed) {
                                                        if (isArabic) "صليت $prevPrayerName ✓" else "$prevPrayerName Done ✓"
                                                    } else {
                                                        if (isArabic) "سجّل $prevPrayerName" else "Log $prevPrayerName"
                                                    },
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(9.dp),
                                            color = if (isSilentModeNow) Color(0xFFD97706).copy(alpha = 0.3f) else Color(0xFF134461),
                                            border = BorderStroke(1.dp, if (isSilentModeNow) Color(0xFFFBBF24) else GoldAccent.copy(alpha = 0.35f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable {
                                                    if (isSilentModeNow) {
                                                        PrayerAlarmReceiver.restoreRingerNow(context)
                                                        isSilentModeNow = false
                                                    } else {
                                                        isSilentModeNow = PrayerAlarmReceiver.activateAutoSilentForPrayer(
                                                            context,
                                                            settings.prayerSilentDurationMinutes,
                                                            isArabic
                                                        )
                                                    }
                                                    triggerHaptic(18L)
                                                }
                                                .testTag("overlay_quick_mosque_silent")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DoNotDisturbOn,
                                                    contentDescription = null,
                                                    tint = if (isSilentModeNow) Color(0xFFFBBF24) else GoldAccentLight,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = if (isSilentModeNow) {
                                                        if (isArabic) "إعادة الصوت 🔊" else "Restore 🔊"
                                                    } else {
                                                        if (isArabic) "صامت للمسجد" else "Mosque Silent"
                                                    },
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        OverlayMode.WIRD -> {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF0B243B),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(11.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    // Filter Pills + Auto-rotate toggle
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        val filters = if (isArabic) listOf("الكل", "قرآن", "حديث", "ذكر") else listOf("All", "Quran", "Hadith", "Dhikr")
                                        filters.forEachIndexed { idx, label ->
                                            val sel = dhikrCategoryFilter == idx
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (sel) GoldAccent else Color(0xFF134461),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable {
                                                        dhikrCategoryFilter = idx
                                                        dhikrIndex = 0
                                                    }
                                            ) {
                                                Text(
                                                    text = label,
                                                    color = if (sel) EmeraldPrimaryDark else Color.White,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (isArabic) currentDhikr.titleAr else currentDhikr.titleEn,
                                        color = GoldAccentLight,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = if (isArabic) currentDhikr.textAr else currentDhikr.textEn,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp,
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isArabic) currentDhikr.sourceAr else currentDhikr.sourceEn,
                                        color = GoldAccent,
                                        fontSize = 10.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Prev / Copy / Auto / Next action bar
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = {
                                                dhikrIndex = if (dhikrIndex > 0) dhikrIndex - 1 else filteredDhikrList.lastIndex
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.NavigateBefore, contentDescription = "Prev", tint = GoldAccent)
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFF134461),
                                            modifier = Modifier.clickable {
                                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                val textToCopy = if (isArabic) "${currentDhikr.textAr}\n(${currentDhikr.sourceAr})" else "${currentDhikr.textEn}\n(${currentDhikr.sourceEn})"
                                                cm?.setPrimaryClip(ClipData.newPlainText("dhikr", textToCopy))
                                                Toast.makeText(context, if (isArabic) "تم نسخ الذكر ✓" else "Copied ✓", Toast.LENGTH_SHORT).show()
                                            }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.ContentCopy, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(13.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (isArabic) "نسخ" else "Copy", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (dhikrAutoRotate) GoldAccent.copy(alpha = 0.22f) else Color(0xFF134461),
                                            border = BorderStroke(1.dp, if (dhikrAutoRotate) GoldAccent else Color.Transparent),
                                            modifier = Modifier.clickable { dhikrAutoRotate = !dhikrAutoRotate }
                                        ) {
                                            Text(
                                                text = if (isArabic) (if (dhikrAutoRotate) "تلقائي ✓" else "يدوي") else (if (dhikrAutoRotate) "Auto ✓" else "Manual"),
                                                color = if (dhikrAutoRotate) GoldAccentLight else Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = { dhikrIndex++ },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.NavigateNext, contentDescription = "Next", tint = GoldAccent)
                                        }
                                    }
                                }
                            }
                        }

                        OverlayMode.TASBIH -> {
                            val progress = (tasbihCount.toFloat() / currentPhrase.target.toFloat()).coerceIn(0f, 1f)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF0E2B45),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    // Phrase Selector Chip (tap to cycle)
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF07172A),
                                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                tasbihPhraseIdx = (tasbihPhraseIdx + 1) % OVERLAY_TASBIH_PHRASES.size
                                                tasbihCount = 0
                                                tasbihPrefs.edit()
                                                    .putInt("phrase_idx", tasbihPhraseIdx)
                                                    .putInt("count", 0)
                                                    .apply()
                                            }
                                            .testTag("overlay_tasbih_phrase_selector")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = if (isArabic) "« ${currentPhrase.textAr} »" else "« ${currentPhrase.textEn} »",
                                                color = GoldAccentLight,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (isArabic) "تبديل ↻" else "Next ↻",
                                                color = Color(0xFFB4C8C2),
                                                fontSize = 10.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Circular Progress Ring + Tap Counter Button
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(86.dp)
                                            .clip(CircleShape)
                                            .clickable {
                                                val nextVal = tasbihCount + 1
                                                tasbihTotalToday++
                                                if (nextVal >= currentPhrase.target) {
                                                    triggerHaptic(45L, doublePulse = true)
                                                    // Auto-advance through the 3x33 set
                                                    tasbihPhraseIdx = (tasbihPhraseIdx + 1) % OVERLAY_TASBIH_PHRASES.size
                                                    tasbihCount = 0
                                                } else {
                                                    triggerHaptic(15L)
                                                    tasbihCount = nextVal
                                                }
                                                tasbihPrefs.edit()
                                                    .putInt("phrase_idx", tasbihPhraseIdx)
                                                    .putInt("count", tasbihCount)
                                                    .putInt("total_today", tasbihTotalToday)
                                                    .apply()
                                            }
                                            .testTag("overlay_tasbih_tap_button")
                                    ) {
                                        Canvas(modifier = Modifier.size(82.dp)) {
                                            drawArc(
                                                color = Color(0xFF07172A),
                                                startAngle = -90f,
                                                sweepAngle = 360f,
                                                useCenter = false,
                                                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                                            )
                                            drawArc(
                                                color = GoldAccent,
                                                startAngle = -90f,
                                                sweepAngle = 360f * progress,
                                                useCenter = false,
                                                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                                            )
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = GoldAccent,
                                            modifier = Modifier.size(62.dp)
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = "$tasbihCount",
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 21.sp,
                                                    color = EmeraldPrimaryDark,
                                                    lineHeight = 22.sp
                                                )
                                                Text(
                                                    text = "/ ${currentPhrase.target}",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 9.5.sp,
                                                    color = EmeraldPrimaryDark.copy(alpha = 0.75f)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isArabic) "إجمالي التسبيحات: $tasbihTotalToday" else "Total Tasbih: $tasbihTotalToday",
                                            color = Color(0xFFCDE2DC),
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        IconButton(
                                            onClick = {
                                                tasbihCount = 0
                                                tasbihPrefs.edit().putInt("count", 0).apply()
                                            },
                                            modifier = Modifier.size(26.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = "Reset",
                                                tint = GoldAccentLight,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        OverlayMode.SETTINGS -> {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF0E2B45),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(11.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    // Mini-Pill vs Circle toggle
                                    OverlaySwitchRow(
                                        label = if (isArabic) "وضع الكبسولة الذكية (Mini Pill)" else "Smart Mini-Pill Mode",
                                        checked = settings.isOverlayMiniPillMode,
                                        onCheckedChange = { v ->
                                            settings = settings.copy(isOverlayMiniPillMode = v)
                                            settingsRepo.saveOverlayVisualPrefsOnly(isMiniPillMode = v)
                                        }
                                    )
                                    // Auto-Dim toggle
                                    OverlaySwitchRow(
                                        label = if (isArabic) "تخفي لطيف تلقائي على الحافة" else "Auto-Dim When Idle",
                                        checked = settings.isOverlayAutoDimEnabled,
                                        onCheckedChange = { v ->
                                            settings = settings.copy(isOverlayAutoDimEnabled = v)
                                            settingsRepo.saveOverlayVisualPrefsOnly(isAutoDimEnabled = v)
                                        }
                                    )
                                    // Countdown toggle
                                    OverlaySwitchRow(
                                        label = if (isArabic) "إظهار العد التنازلي للصلاة" else "Show Prayer Countdown",
                                        checked = settings.isOverlayCountdownEnabled,
                                        onCheckedChange = { v ->
                                            settings = settings.copy(isOverlayCountdownEnabled = v)
                                            settingsRepo.saveOverlayVisualPrefsOnly(isCountdownEnabled = v)
                                        }
                                    )

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(if (isArabic) "الشفافية" else "Opacity", color = Color.White, fontSize = 11.sp)
                                        Text("${(settings.overlayTransparency * 100).toInt()}%", color = GoldAccentLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Slider(
                                        value = settings.overlayTransparency,
                                        onValueChange = { v ->
                                            settings = settings.copy(overlayTransparency = v)
                                            settingsRepo.saveOverlayVisualPrefsOnly(transparency = v)
                                        },
                                        valueRange = 0.30f..1.0f,
                                        colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = GoldAccent)
                                    )

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(if (isArabic) "حجم الزر المصغّر" else "Bubble Scale", color = Color.White, fontSize = 11.sp)
                                        Text("${(settings.overlaySizeScale * 100).toInt()}%", color = GoldAccentLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Slider(
                                        value = settings.overlaySizeScale.coerceIn(0.75f, 1.35f),
                                        onValueChange = { v ->
                                            settings = settings.copy(overlaySizeScale = v)
                                            settingsRepo.saveOverlayVisualPrefsOnly(sizeScale = v)
                                        },
                                        valueRange = 0.75f..1.35f,
                                        colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = GoldAccent)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(9.dp))

                    // Unified Smart Audio & Radio Mini-Player
                    if (isAnyAudioPlaying) {
                        val mediaLabel = when {
                            isAzkarPlaying -> currentAzkarTitle.ifBlank { if (isArabic) "🎧 الأذكار الصوتية" else "🎧 Azkar Audio" }
                            isRadioPlaying -> currentRadioStation?.let { if (isArabic) "📻 ${it.titleAr}" else "📻 ${it.titleEn}" }
                                ?: if (isArabic) "📻 إذاعة القرآن المباشرة" else "📻 Live Quran Radio"
                            isSurahPlaying -> currentSurahName.ifBlank { if (isArabic) "تلاوة القرآن الكريم" else "Quran Recitation" }
                            isMushafPlaying -> currentMushafTitle.ifBlank { if (isArabic) "تلاوة المصحف" else "Mushaf Audio" }
                            else -> if (isArabic) "الأذان / التنبيه الصوتي" else "Islamic Audio"
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF134461), RoundedCornerShape(10.dp))
                                .padding(horizontal = 9.dp, vertical = 6.dp),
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
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = mediaLabel,
                                    color = Color.White,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isRadioPlaying || isAzkarPlaying) {
                                    IconButton(
                                        onClick = {
                                            if (isAzkarPlaying) RealAzkarAudioManager.previousTrack(context)
                                            else QuranRadioPlayerManager.previousStation(context)
                                        },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", tint = GoldAccentLight, modifier = Modifier.size(17.dp))
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        when {
                                            isAzkarPlaying -> RealAzkarAudioManager.togglePlayPause(context)
                                            isRadioPlaying -> QuranRadioPlayerManager.togglePlayPause(context)
                                            isSurahPlaying -> QuranSurahAudioManager.togglePlayPause(context)
                                            isMushafPlaying -> QuranMushafAudioManager.togglePlayPause()
                                            else -> AudioSynthService.stopSoundWithContext(context)
                                        }
                                    },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isAnyAudioPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Play/Pause",
                                        tint = GoldAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (isRadioPlaying || isAzkarPlaying) {
                                    IconButton(
                                        onClick = {
                                            if (isAzkarPlaying) RealAzkarAudioManager.nextTrack(context)
                                            else QuranRadioPlayerManager.nextStation(context)
                                        },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = GoldAccentLight, modifier = Modifier.size(17.dp))
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        AudioSynthService.stopSoundWithContext(context)
                                        RealAzkarAudioManager.stop(context)
                                        QuranSurahAudioManager.stop(context)
                                        QuranMushafAudioManager.stop(context)
                                        QuranRadioPlayerManager.stop()
                                    },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = "Stop", tint = Color(0xFFFF6B6B), modifier = Modifier.size(17.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(9.dp))
                    }

                    // Bottom Action Buttons (Open App / Close Overlay)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GoldAccent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    val tab = when (activeMode) {
                                        OverlayMode.WIRD -> "AZKAR"
                                        OverlayMode.TASBIH -> "AZKAR"
                                        else -> "PRAYERS"
                                    }
                                    isExpanded = false
                                    onOpenApp(tab)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.OpenInNew, contentDescription = null, tint = EmeraldPrimaryDark, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isArabic) "فتح التطبيق" else "Open App",
                                    color = EmeraldPrimaryDark,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF7F1D1D),
                            modifier = Modifier
                                .weight(0.65f)
                                .clickable { onCloseService() }
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isArabic) "إغلاق" else "Close",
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
    }
}

@Composable
private fun OverlayTabChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) GoldAccent else Color.Transparent,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) EmeraldPrimaryDark else Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 6.dp)
        )
    }
}

@Composable
private fun OverlaySwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f).padding(end = 6.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
