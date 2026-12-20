package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.SoundType
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class WelcomeQuickAction {
    OPEN_CITY_SELECTOR,
    OPEN_AUDIO_LIBRARY,
    OPEN_MUSHAF_MEDINA,
    OPEN_QURAN_RECITATIONS,
    OPEN_KHATMAH_TRACKER,
    OPEN_HISN_MUSLIM,
    OPEN_SMART_ATHKAR,
    OPEN_QIBLA_COMPASS,
    OPEN_TASBIH,
    OPEN_WORSHIP_TRACKER,
    OPEN_SETTINGS
}

private data class WelcomeStation(
    val index: Int,
    val tabLabelAr: String,
    val tabLabelEn: String,
    val badgeAr: String,
    val badgeEn: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val accentColor: Color,
    val icon: ImageVector
)

private data class PracticalStepItem(
    val stepNumber: String,
    val title: String,
    val description: String,
    val proTip: String
)

/**
 * Radical Interactive Onboarding & Practical User Guide Academy for "تطبيق عُـمَـر".
 * Rendered as a full-screen responsive overlay with WindowInsets.safeDrawing so no element
 * is ever covered or clipped by phone status bars, camera cutouts, or navigation bars.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WelcomeDialog(
    isArabic: Boolean,
    isAudioPlaying: Boolean = false,
    currentlyPlayingSound: SoundType? = null,
    onPlaySoundPreview: (SoundType) -> Unit = {},
    onStopSound: () -> Unit = {},
    onQuickAction: (WelcomeQuickAction) -> Unit = {},
    onDismiss: () -> Unit
) {
    var currentStation by remember { mutableIntStateOf(0) }

    BackHandler {
        if (currentStation > 0) {
            currentStation--
        } else {
            onStopSound()
            onDismiss()
        }
    }

    // Ensure any preview sound stops if user closes the welcome dialog
    DisposableEffect(Unit) {
        onDispose {
            onStopSound()
        }
    }

    val bgDarkTop = Color(0xFF050F1E)
    val bgDarkMid = Color(0xFF0B223C)
    val bgDarkBottom = Color(0xFF061526)
    val cardGlass = Color(0xFF0E2945)
    val goldBright = Color(0xFFFFDF4F)
    val goldRich = Color(0xFFD4AF37)
    val goldChampagne = Color(0xFFFFF6CC)
    val emeraldGlow = Color(0xFF10B981)
    val skyBlueGlow = Color(0xFF38BDF8)
    val amberGlow = Color(0xFFF59E0B)
    val violetGlow = Color(0xFFA78BFA)
    val roseGlow = Color(0xFFF43F5E)

    val stations = remember {
        listOf(
            WelcomeStation(
                index = 0,
                tabLabelAr = "👑 خريطة التطبيق",
                tabLabelEn = "👑 App Map",
                badgeAr = "الإصدار ${com.example.BuildConfig.VERSION_NAME} الملكي • صدقة جارية 100%",
                badgeEn = "Royal Edition v${com.example.BuildConfig.VERSION_NAME} • 100% Ad-Free",
                titleAr = "الدليل العملي الشامل لتطبيق مُؤَذِّنُ عُمَرْ",
                titleEn = "Muezzin Omar Practical Interactive Guide",
                subtitleAr = "تعرف عملياً على كيفية عمل كل ركن في التطبيق والأرقام الحقيقية الموثقة في قاعدة بياناته بدون أي إعلانات.",
                subtitleEn = "Explore hands-on how every feature works with verified database statistics in a 100% ad-free sanctuary.",
                accentColor = goldBright,
                icon = Icons.Default.Mosque
            ),
            WelcomeStation(
                index = 1,
                tabLabelAr = "🕌 الأذان والمواقيت",
                tabLabelEn = "🕌 Adhan & Times",
                badgeAr = "16 مؤذناً + 8 إقامات + 8 ابتهالات + 16 تنبيهاً",
                badgeEn = "16 Muezzins + 8 Iqamas + 8 Tawashih + 16 Alerts",
                titleAr = "كيف يعمل نظام الأذان الثلاثي الذكي؟",
                titleEn = "How the 3-Stage Smart Adhan System Works",
                subtitleAr = "شرح عملي لمراحل التنبيه الثلاث (قبل الصلاة مع العد التنازلي المدمج، الأذان المتزامن، والإقامة) مع تجربة صوتية حية الآن.",
                subtitleEn = "Practical guide to the 3 alert stages (Unified Pre-Prayer Countdown, Synced Adhan, and Iqama) with live audio testing.",
                accentColor = emeraldGlow,
                icon = Icons.Default.AccessTime
            ),
            WelcomeStation(
                index = 2,
                tabLabelAr = "📖 المصحف والتلاوات",
                tabLabelEn = "📖 Quran & Audio",
                badgeAr = "114 سورة • 604 صفحة • 17 قارئاً",
                badgeEn = "114 Surahs • 604 Pages • 17 Reciters",
                titleAr = "الشرح العملي للمصحف والتفسير والختمة",
                titleEn = "Practical Guide to Mushaf, Tafseer & Khatmah",
                subtitleAr = "كيف تتصفح مصحف المدينة، وتستمع للآيات، وتقرأ التفسير، وتتابع ختمتك اليومية خطوة بخطوة.",
                subtitleEn = "How to browse Medina Mushaf, stream 17 reciters, read Tafseer, and track your daily Khatmah.",
                accentColor = skyBlueGlow,
                icon = Icons.Default.MenuBook
            ),
            WelcomeStation(
                index = 3,
                tabLabelAr = "📿 الأذكار والبطاقات",
                tabLabelEn = "📿 Azkar & Cards",
                badgeAr = "129 ذكراً صوتياً • 18 بطاقة دعوية",
                badgeEn = "129 Audio Azkar • 18 Quote Cards",
                titleAr = "كيف تستخدم حصن المسلم والبطاقات الدعوية؟",
                titleEn = "How to Use Hisn Al-Muslim & Quote Cards",
                subtitleAr = "جرب العداد التفاعلي للأذكار وتعرف على ميزة القراءة الصوتية البشرية ومشاركة البطاقات بالخط العثماني.",
                subtitleEn = "Try the interactive Dhikr counter, human audio playback, and Uthmanic/Hadith card sharing.",
                accentColor = amberGlow,
                icon = Icons.Default.Favorite
            ),
            WelcomeStation(
                index = 4,
                tabLabelAr = "🧭 الأدوات والموسوعات",
                tabLabelEn = "🧭 Tools & Guides",
                badgeAr = "99 اسماً حسنى • قبلة • سبحة • محاسبة",
                badgeEn = "99 Names • Qibla • Tasbih • Tracker",
                titleAr = "الشرح العملي للأدوات الإيمانية والموسوعات",
                titleEn = "Practical Guide to Spiritual Tools & Encyclopedias",
                subtitleAr = "طريقة معايرة بوصلة القبلة، استخدام السبحة العائمة، جدول محاسبة النفس، وحاسبة الزكاة والمناسك.",
                subtitleEn = "How to calibrate the Qibla compass, use floating Tasbih, track daily worship, and calculate Zakat.",
                accentColor = violetGlow,
                icon = Icons.Default.Explore
            ),
            WelcomeStation(
                index = 5,
                tabLabelAr = "⚙️ التهيئة السريعة",
                tabLabelEn = "⚙️ Quick Setup",
                badgeAr = "4 خطوات عملية لضمان أفضل أداء",
                badgeEn = "4 Practical Steps for Best Performance",
                titleAr = "قائمة الضبط العملي السريع قبل البدء",
                titleEn = "Practical Quick-Setup Checklist",
                subtitleAr = "اضبط مدينتك وصوت المؤذن وإعدادات الإشعارات بضغطة زر واحدة من هنا لينطلق التطبيق بأعلى دقة.",
                subtitleEn = "Configure your city, Muezzin voice, and notification permissions directly from this checklist.",
                accentColor = roseGlow,
                icon = Icons.Default.Settings
            )
        )
    }

    val activeStation = stations[currentStation]

    // Static ambient values for smooth zero-lag rendering on all devices
    val mandalaRotation = 0f
    val auraPulse = 1.0f

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = bgDarkTop
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(bgDarkTop, bgDarkMid, bgDarkBottom)
                    )
                )
        ) {
            // LAYER 1: Architectural Mihrab Arch & Rotating Mandala Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val centerTop = Offset(w / 2f, h * 0.22f)

                // Radial Glow matching current station accent color
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            activeStation.accentColor.copy(alpha = 0.22f * auraPulse),
                            goldRich.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = centerTop,
                        radius = w * 0.85f
                    ),
                    center = centerTop,
                    radius = w * 0.85f
                )

                // Rotating 16-pointed geometric star mandala
                rotate(degrees = mandalaRotation, pivot = centerTop) {
                    val rOuter = w * 0.36f
                    val rInner = rOuter * 0.72f
                    val path = Path()
                    val points = 16
                    for (i in 0 until points * 2) {
                        val r = if (i % 2 == 0) rOuter else rInner
                        val angle = (i * PI / points) - (PI / 2.0)
                        val px = centerTop.x + (r * cos(angle)).toFloat()
                        val py = centerTop.y + (r * sin(angle)).toFloat()
                        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    path.close()
                    drawPath(
                        path = path,
                        color = activeStation.accentColor.copy(alpha = 0.10f),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }

                // Subtle Mihrab Arch Frame
                val archMargin = 8.dp.toPx()
                val archPath = Path().apply {
                    moveTo(archMargin, h)
                    lineTo(archMargin, h * 0.12f)
                    quadraticTo(archMargin, archMargin, w / 2f, archMargin * 0.5f)
                    quadraticTo(w - archMargin, archMargin, w - archMargin, h * 0.12f)
                    lineTo(w - archMargin, h)
                }
                drawPath(
                    path = archPath,
                    color = goldRich.copy(alpha = 0.16f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // LAYER 2: Main Foreground UI with full safeDrawing insets so phone notches/bars never clip
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                // 2.1 Compact Top Header Bar: Royal Badge + Station Progress + Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.38f),
                        border = BorderStroke(1.dp, activeStation.accentColor.copy(alpha = 0.55f)),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = activeStation.accentColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isArabic) activeStation.badgeAr else activeStation.badgeEn,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                maxLines = 1,
                                color = goldChampagne
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isArabic) {
                                "${currentStation + 1}/${stations.size}"
                            } else {
                                "${currentStation + 1}/${stations.size}"
                            },
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.padding(end = 6.dp)
                        )

                        IconButton(
                            onClick = {
                                onStopSound()
                                onDismiss()
                            },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(0.8.dp, goldRich.copy(alpha = 0.55f), CircleShape)
                                .testTag("welcome_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isArabic) "إغلاق الشرح" else "Close Guide",
                                tint = goldBright,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 2.2 Interactive Station Selector Pills (Allows jumping to any guide topic)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    stations.forEach { station ->
                        val isSelected = station.index == currentStation
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) {
                                station.accentColor.copy(alpha = 0.24f)
                            } else {
                                Color.White.copy(alpha = 0.06f)
                            },
                            border = BorderStroke(
                                width = if (isSelected) 1.3.dp else 0.8.dp,
                                color = if (isSelected) station.accentColor else Color.White.copy(alpha = 0.18f)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { currentStation = station.index }
                                .testTag("welcome_station_tab_${station.index}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isArabic) station.tabLabelAr else station.tabLabelEn,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                    fontSize = 11.5.sp,
                                    color = if (isSelected) goldChampagne else Color.White.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 2.3 Animated Station Content Area (Takes maximum available phone height)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    AnimatedContent(
                        targetState = currentStation,
                        transitionSpec = {
                            if (targetState > initialState) {
                                ContentTransform(
                                    targetContentEnter = slideInHorizontally { width -> width } + fadeIn(),
                                    initialContentExit = slideOutHorizontally { width -> -width } + fadeOut()
                                )
                            } else {
                                ContentTransform(
                                    targetContentEnter = slideInHorizontally { width -> -width } + fadeIn(),
                                    initialContentExit = slideOutHorizontally { width -> width } + fadeOut()
                                )
                            }
                        },
                        label = "stationAnimatedContent"
                    ) { stationIdx ->
                        val st = stations[stationIdx]
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Station Hero Header Card
                            StationHeroHeader(
                                station = st,
                                isArabic = isArabic,
                                bgDarkTop = bgDarkTop,
                                goldBright = goldBright
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Practical Content & Interactive Simulators per Station
                            when (stationIdx) {
                                0 -> Station0OverviewAndMap(
                                    isArabic = isArabic,
                                    cardGlass = cardGlass,
                                    goldBright = goldBright,
                                    emeraldGlow = emeraldGlow,
                                    onJumpToStation = { currentStation = it }
                                )
                                1 -> Station1AdhanAndPrayersPractical(
                                    isArabic = isArabic,
                                    cardGlass = cardGlass,
                                    accentColor = st.accentColor,
                                    goldBright = goldBright,
                                    isAudioPlaying = isAudioPlaying,
                                    currentlyPlayingSound = currentlyPlayingSound,
                                    onPlaySoundPreview = onPlaySoundPreview,
                                    onStopSound = onStopSound,
                                    onQuickAction = { action ->
                                        onStopSound()
                                        onDismiss()
                                        onQuickAction(action)
                                    }
                                )
                                2 -> Station2QuranAndAudioPractical(
                                    isArabic = isArabic,
                                    cardGlass = cardGlass,
                                    accentColor = st.accentColor,
                                    goldBright = goldBright,
                                    onQuickAction = { action ->
                                        onStopSound()
                                        onDismiss()
                                        onQuickAction(action)
                                    }
                                )
                                3 -> Station3AzkarAndCardsPractical(
                                    isArabic = isArabic,
                                    cardGlass = cardGlass,
                                    accentColor = st.accentColor,
                                    goldBright = goldBright,
                                    onQuickAction = { action ->
                                        onStopSound()
                                        onDismiss()
                                        onQuickAction(action)
                                    }
                                )
                                4 -> Station4ToolsAndEncyclopediasPractical(
                                    isArabic = isArabic,
                                    cardGlass = cardGlass,
                                    accentColor = st.accentColor,
                                    goldBright = goldBright,
                                    onQuickAction = { action ->
                                        onStopSound()
                                        onDismiss()
                                        onQuickAction(action)
                                    }
                                )
                                5 -> Station5QuickSetupChecklist(
                                    isArabic = isArabic,
                                    cardGlass = cardGlass,
                                    accentColor = st.accentColor,
                                    goldBright = goldBright,
                                    onQuickAction = { action ->
                                        onStopSound()
                                        onDismiss()
                                        onQuickAction(action)
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }

                // 2.4 Compact Bottom Navigation & Progress Bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Progress Dots
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        stations.forEach { st ->
                            val isActive = st.index == currentStation
                            Box(
                                modifier = Modifier
                                    .height(6.dp)
                                    .width(if (isActive) 24.dp else 7.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (isActive) activeStation.accentColor else Color.White.copy(alpha = 0.25f)
                                    )
                                    .clickable { currentStation = st.index }
                            )
                        }
                    }

                    // Next / Back Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (currentStation > 0) {
                            OutlinedButton(
                                onClick = { currentStation-- },
                                modifier = Modifier
                                    .weight(0.34f)
                                    .height(44.dp)
                                    .testTag("welcome_prev_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldAccentLight)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isArabic) "السابق" else "Back",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (currentStation < stations.size - 1) {
                                    currentStation++
                                } else {
                                    onStopSound()
                                    onDismiss()
                                }
                            },
                            modifier = Modifier
                                .weight(if (currentStation > 0) 0.66f else 1f)
                                .height(44.dp)
                                .shadow(8.dp, RoundedCornerShape(14.dp), spotColor = activeStation.accentColor)
                                .testTag("welcome_next_or_finish_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentStation == stations.size - 1) GoldAccent else activeStation.accentColor,
                                contentColor = Color(0xFF051324)
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = if (currentStation == stations.size - 1) {
                                    if (isArabic) "ابدأ رحلتك الإيمانية في مُؤَذِّنُ عُمَرْ 🚀" else "Start Using Muezzin Omar Now 🚀"
                                } else {
                                    val nextTitle = if (isArabic) {
                                        stations[currentStation + 1].tabLabelAr
                                    } else {
                                        stations[currentStation + 1].tabLabelEn
                                    }
                                    if (isArabic) "التالي: $nextTitle" else "Next: $nextTitle"
                                },
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                            if (currentStation < stations.size - 1) {
                                Spacer(modifier = Modifier.width(5.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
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
private fun StationHeroHeader(
    station: WelcomeStation,
    isArabic: Boolean,
    bgDarkTop: Color,
    goldBright: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (station.index == 0) {
            Text(
                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                fontFamily = AmiriQuranFontFamily,
                fontSize = 18.sp,
                color = GoldAccentLight.copy(alpha = 0.95f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            station.accentColor.copy(alpha = 0.18f),
                            Color(0xFF0E2945).copy(alpha = 0.90f),
                            station.accentColor.copy(alpha = 0.12f)
                        )
                    )
                )
                .border(
                    1.1.dp,
                    Brush.horizontalGradient(
                        listOf(
                            station.accentColor.copy(alpha = 0.70f),
                            GoldAccent.copy(alpha = 0.30f),
                            station.accentColor.copy(alpha = 0.70f)
                        )
                    ),
                    RoundedCornerShape(18.dp)
                )
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Emblem or Icon Medallion
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .shadow(10.dp, CircleShape, spotColor = station.accentColor)
                    .clip(CircleShape)
                    .background(bgDarkTop)
                    .border(
                        BorderStroke(
                            1.8.dp,
                            Brush.sweepGradient(
                                listOf(station.accentColor, GoldAccent, GoldAccentLight, station.accentColor)
                            )
                        ),
                        CircleShape
                    )
            ) {
                if (station.index == 0) {
                    Image(
                        painter = painterResource(id = R.drawable.muezzin_omar_icon),
                        contentDescription = if (isArabic) "مؤذن عمر" else "Muezzin Omar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Icon(
                        imageVector = station.icon,
                        contentDescription = null,
                        tint = station.accentColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isArabic) station.titleAr else station.titleEn,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    color = goldBright
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (isArabic) station.subtitleAr else station.subtitleEn,
                    fontFamily = CairoFontFamily,
                    fontSize = 11.5.sp,
                    lineHeight = 16.5.sp,
                    color = Color.White.copy(alpha = 0.90f)
                )
            }
        }
    }
}

// ============================================================================================
// STATION 0: OVERVIEW, REAL DATABASE STATS & INTERACTIVE 5-TAB APP MAP
// ============================================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Station0OverviewAndMap(
    isArabic: Boolean,
    cardGlass: Color,
    goldBright: Color,
    emeraldGlow: Color,
    onJumpToStation: (Int) -> Unit
) {
    var selectedBottomTabPreview by remember { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // 1. Creator & Sadaqah Jariyah Banner
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = cardGlass.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, goldBright.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = goldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) {
                            "إعداد وتطوير: عمر علي • صدقة جارية خالصة (بدون إعلانات 100%)"
                        } else {
                            "Created by Omar Ali • 100% Ad-Free Sadaqah Jariyah"
                        },
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = GoldAccentLight
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 6 Real Verified Stats Grid
                val realStats = if (isArabic) {
                    listOf(
                        Triple("114", "سورة قرآنية", "604 صفحة مصحف المدينة"),
                        Triple("17", "قارئاً قرآنيّاً", "تلاوة متصلة وآية بآية"),
                        Triple("48", "صوتاً وتنبيهاً", "16 أذان + 8 إقامة + 8 ابتهال + 16 اقتراب"),
                        Triple("129", "ذكراً ومأثوراً", "حصن المسلم بصوت بشري"),
                        Triple("18", "بطاقة دعوية", "9 آيات عثمانية + 9 أحاديث"),
                        Triple("99", "اسماً لله الحسنى", "مع المعاني والدعاء")
                    )
                } else {
                    listOf(
                        Triple("114", "Quran Surahs", "604 Medina Mushaf Pages"),
                        Triple("17", "Top Reciters", "Full Surah & Ayah Audio"),
                        Triple("48", "Islamic Audio", "16 Adhans + 8 Iqamas + 8 Tawashih + 16 Alerts"),
                        Triple("129", "Supplications", "Hisn Al-Muslim Human Audio"),
                        Triple("18", "Quote Cards", "9 Uthmanic Ayahs + 9 Hadiths"),
                        Triple("99", "Names of Allah", "With Meanings & Duas")
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    maxItemsInEachRow = 3
                ) {
                    realStats.forEach { (num, label, sub) ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Black.copy(alpha = 0.28f),
                            border = BorderStroke(0.8.dp, goldBright.copy(alpha = 0.28f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = num,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = goldBright
                                )
                                Text(
                                    text = label,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = sub,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 9.5.sp,
                                    color = Color.White.copy(alpha = 0.70f),
                                    textAlign = TextAlign.Center,
                                    lineHeight = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Interactive Bottom Bar Simulator (الشرح العملي لأقسام التطبيق الخمسة)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardGlass.copy(alpha = 0.92f)),
            border = BorderStroke(1.dp, emeraldGlow.copy(alpha = 0.50f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.TouchApp,
                        contentDescription = null,
                        tint = emeraldGlow,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) {
                            "محاكاة عملية: اضغط على أي تبويب لتعرف كيف يعمل 👇"
                        } else {
                            "Interactive Map: Tap any bottom tab to see how it works 👇"
                        },
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = goldBright
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                val bottomTabs = if (isArabic) {
                    listOf(
                        "🕌 صلاتي" to Triple(
                            "الشاشة الرئيسية ومواقيت الصلاة",
                            "تعرض العد التنازلي للصلاة القادمة، مواقيت الصلوات الخمس والشروق، إمساكية الصيام وقيام الليل، والبطاقات الإيمانية الـ 18 المتجددة مع أزرار الوصول السريع للقبلة والأذكار.",
                            1
                        ),
                        "📖 القرآن" to Triple(
                            "مصحف المدينة المنورة والتلاوات الصوتية",
                            "يضم 3 أوضاع متكاملة: مصحف المدينة المصور (604 صفحة مع تلاوة كل صفحة)، المصحف النصي مع التفاسير الثلاثة والبحث الفوري، والمكتبة الصوتية لـ 17 قارئاً.",
                            2
                        ),
                        "📿 الأذكار" to Triple(
                            "حصن المسلم الصوتي الكامل (129 ذكراً)",
                            "مقسم حسب الأوقات (الصباح، المساء، بعد الصلاة، النوم، السفر...) مع تلاوة صوتية بشرية حقيقية وعداد تفاعلي ذكي باللمس مع الاهتزاز.",
                            3
                        ),
                        "✨ السبحة" to Triple(
                            "السبحة الإلكترونية التفاعلية",
                            "حلقة تسبيح رقمية فاخرة مع أهداف مخصصة (33، 100، 1000)، إحصائيات التسبيح اليومية والإجمالية، ووضع الاهتزاز اللمسي والصوتي.",
                            4
                        ),
                        "🧭 المزيد" to Triple(
                            "مركز الأدوات الإيمانية والموسوعات والإعدادات",
                            "يحتوي على: بوصلة القبلة، ختمة القرآن، جدول محاسبة النفس، أسماء الله الـ 99، مكتبة الحديث، مناسك الحج والعمرة، أحكام المسافر، حاسبة الزكاة، والإعدادات.",
                            4
                        )
                    )
                } else {
                    listOf(
                        "🕌 Prayers" to Triple(
                            "Main Dashboard & Prayer Schedule",
                            "Displays live countdown to next prayer, 5 daily prayers + Sunrise, Suhoor/Qiyam times, and the 18 Spiritual Quote Cards with quick actions.",
                            1
                        ),
                        "📖 Quran" to Triple(
                            "Medina Mushaf & Audio Recitations",
                            "Features 3 modes: 604-page Medina Mushaf with page audio, Text Quran with 3 Tafseers & instant search, and Full Surah audio for 17 reciters.",
                            2
                        ),
                        "📿 Azkar" to Triple(
                            "Full Hisn Al-Muslim Audio (129 Items)",
                            "Categorized supplications (Morning, Evening, Post-Prayer, Sleep...) with authentic studio human voice and interactive tap counter.",
                            3
                        ),
                        "✨ Tasbih" to Triple(
                            "Interactive Electronic Tasbih",
                            "Luminous digital Tasbih ring with custom targets (33, 100, 1000), daily/lifetime stats, and haptic feedback.",
                            4
                        ),
                        "🧭 More" to Triple(
                            "Spiritual Tools, Encyclopedias & Settings",
                            "Includes Qibla Compass, Khatmah Tracker, Worship Tracker, 99 Names of Allah, Hadith Library, Hajj/Umrah Guide, Zakat Calculator, and Settings.",
                            4
                        )
                    )
                }

                // Simulated Bottom Navigation Bar inside the card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.42f))
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    bottomTabs.forEachIndexed { idx, (tabName, _) ->
                        val active = idx == selectedBottomTabPreview
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) emeraldGlow.copy(alpha = 0.28f) else Color.Transparent,
                            border = if (active) BorderStroke(1.dp, goldBright) else null,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedBottomTabPreview = idx }
                        ) {
                            Text(
                                text = tabName,
                                fontFamily = CairoFontFamily,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                fontSize = 11.5.sp,
                                color = if (active) goldBright else Color.White.copy(alpha = 0.72f),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val currentTabInfo = bottomTabs[selectedBottomTabPreview].second
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.06f),
                    border = BorderStroke(0.8.dp, goldBright.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = currentTabInfo.first,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            color = goldBright
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentTabInfo.second,
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { onJumpToStation(currentTabInfo.third) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, emeraldGlow),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = emeraldGlow),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(
                                text = if (isArabic) "انتقل للشرح العملي المفصل لهذا القسم ←" else "Go to Detailed Practical Guide →",
                                fontFamily = CairoFontFamily,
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

// ============================================================================================
// STATION 1: PRACTICAL ADHAN, IQAMA & PRE-PRAYER ALERTS + LIVE AUDIO SANDBOX
// ============================================================================================
@Composable
private fun Station1AdhanAndPrayersPractical(
    isArabic: Boolean,
    cardGlass: Color,
    accentColor: Color,
    goldBright: Color,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    onPlaySoundPreview: (SoundType) -> Unit,
    onStopSound: () -> Unit,
    onQuickAction: (WelcomeQuickAction) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Live Audio Testing Sandbox Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardGlass.copy(alpha = 0.94f)),
            border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.65f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = null,
                            tint = goldBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isArabic) {
                                "تجربة عملية حية: استمع لأنواع التنبيهات الثلاثة الآن"
                            } else {
                                "Live Audio Sandbox: Test the 3 Alert Types Now"
                            },
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = goldBright
                        )
                    }

                    if (isAudioPlaying) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFEF4444).copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, Color(0xFFEF4444)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onStopSound() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stop,
                                    contentDescription = null,
                                    tint = Color(0xFFFCA5A5),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isArabic) "إيقاف الصوت" else "Stop",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color(0xFFFCA5A5)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val sampleSounds = listOf(
                    Triple(
                        SoundType.ALERT_PRE_FAJR,
                        if (isArabic) "١. تنبيه اقتراب الصلاة (16 صوتاً)" else "1. Pre-Prayer Alert (16 Voices)",
                        if (isArabic) "﴿وَقُرْآنَ الْفَجْرِ...﴾ يذكرك بالوضوء في شاشة مدمجة مع العد التنازلي" else "Unified screen with pre-prayer reminder & live countdown"
                    ),
                    Triple(
                        SoundType.ATHAN_MAKKAH,
                        if (isArabic) "٢. الأذان الكامل المتزامن (16 مؤذناً)" else "2. Synced Full Adhan (16 Muezzins)",
                        if (isArabic) "تزامن دقيق مع كلمات الأذان، وتختفي شاشته تلقائياً بعد الانتهاء بـ 3 ثوانٍ" else "Exact lyric synchronization & auto-dismisses 3s after finishing"
                    ),
                    Triple(
                        SoundType.IQAMA_FULL,
                        if (isArabic) "٣. إقامة الصلاة المتزامنة (8 أصوات)" else "3. Synced Iqama (8 Voices)",
                        if (isArabic) "تزامن دقيق لعبارات الإقامة السبع وتختفي الشاشة تلقائياً بعد الانتهاء" else "Exact 7-phrase Iqama sync & auto-dismisses upon completion"
                    ),
                    Triple(
                        SoundType.TAWASHIH_NAQSHBANDI,
                        if (isArabic) "٤. التواشيح والابتهالات (8 ابتهالات)" else "4. Tawashih & Ibtihalat (8 Tracks)",
                        if (isArabic) "النقشبندي وطوبار والفشني وعمران للسحر وقيام الليل وما قبل الفجر" else "Naqshbandi, Tobar, Fashni & Imran for Suhoor and Fajr"
                    )
                )

                sampleSounds.forEach { (soundType, title, desc) ->
                    val isThisPlaying = isAudioPlaying && currentlyPlayingSound == soundType
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isThisPlaying) accentColor.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.30f),
                        border = BorderStroke(
                            1.dp,
                            if (isThisPlaying) goldBright else accentColor.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                if (isThisPlaying) onStopSound() else onPlaySoundPreview(soundType)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (isThisPlaying) goldBright else accentColor.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isThisPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = if (isThisPlaying) Color(0xFF051324) else goldBright,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    color = if (isThisPlaying) goldBright else Color.White
                                )
                                Text(
                                    text = desc,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp,
                                    color = Color.White.copy(alpha = 0.80f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Step-by-Step Practical How-To Guide
        val steps = if (isArabic) {
            listOf(
                PracticalStepItem(
                    stepNumber = "١",
                    title = "كيف تضبط موقعك وطريقة الحساب الفقهية؟",
                    description = "من أعلى شاشة (صلاتي) اضغط على اسم المدينة لاختيار مدينتك من قاعدة المدن العالمية أو اضغط زر (GPS) للتحديد التلقائي، ومن الإعدادات اختر الهيئة المعتمدة في بلدك (أم القرى، المساحة المصرية، رابطة العالم الإسلامي...).",
                    proTip = "💡 نصيحة عملية: يمكنك تعديل دقائق كل صلاة يدوياً (+ أو - دقائق) لتطابق مسجد حيك بالثانية."
                ),
                PracticalStepItem(
                    stepNumber = "٢",
                    title = "كيف تخصص مؤذناً وإقامة وتنبيهاً لكل صلاة؟",
                    description = "في شاشة (صلاتي) اضغط على أيقونة الجرس بجانب أي صلاة (الفجر، الظهر، العصر، المغرب، العشاء) لتفتح نافذة التخصيص المستقلة وتختار من بين 16 مؤذناً، 8 أصوات إقامة، 8 ابتهالات، و16 تنبيهاً بالاقتراب.",
                    proTip = "💡 نصيحة عملية: خصص لصلاة الفجر (أذان الفجر بالتثويب: الصلاة خير من النوم - الحرم المكي أو طوبار)."
                ),
                PracticalStepItem(
                    stepNumber = "٣",
                    title = "كيف تعمل الشاشة المدمجة للاقتراب والاختفاء التلقائي للأذان؟",
                    description = "عند اقتراب الصلاة تظهر شاشة واحدة مدمجة تجمع التنبيه الصوتي والعد التنازلي الحي معاً، وعند حلول الأذان أو الإقامة تعرض الشاشة الكلمات المتزامنة بدقة وتختفي تلقائياً بعد الانتهاء بـ 3 ثوانٍ.",
                    proTip = "💡 نصيحة عملية: يمكنك تبديل صوت المؤذن أو الإقامة أو الابتهال مباشرة من شاشة التنبيه!"
                )
            )
        } else {
            listOf(
                PracticalStepItem(
                    stepNumber = "1",
                    title = "How to Set Your City & Calculation Method",
                    description = "Tap the city pill at the top of the Prayers screen to pick from global cities or use live GPS. In Settings, select your local authority (Umm Al-Qura, Egyptian Survey, MWL, ISNA...).",
                    proTip = "💡 Pro Tip: Use manual minute offsets (+/- minutes) per prayer to match your neighborhood mosque."
                ),
                PracticalStepItem(
                    stepNumber = "2",
                    title = "How to Customize Each Prayer Independently",
                    description = "Tap the bell icon next to any prayer on the main schedule to choose from 16 Muezzins, 8 Iqamas, 8 Tawashih, and 16 Pre-Prayer alerts.",
                    proTip = "💡 Pro Tip: Select the special Fajr Adhan ('As-Salatu Khayrun Minan-Nawm') specifically for Fajr prayer."
                ),
                PracticalStepItem(
                    stepNumber = "3",
                    title = "Unified Pre-Prayer Countdown & Auto-Dismissal",
                    description = "Approaching Prayer shows a single unified screen with both the alert and live countdown. Adhan and Iqama screens show exact synced lyrics and auto-dismiss 3 seconds after finishing.",
                    proTip = "💡 Pro Tip: You can switch between all 48 sounds live right from the alert screen!"
                )
            )
        }

        steps.forEach { step ->
            PracticalStepCard(step = step, accentColor = accentColor, cardGlass = cardGlass, goldBright = goldBright)
        }

        // Quick Launch Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickActionButton(
                label = if (isArabic) "اختر مدينتك الآن 📍" else "Select City 📍",
                accentColor = accentColor,
                modifier = Modifier.weight(1f),
                onClick = { onQuickAction(WelcomeQuickAction.OPEN_CITY_SELECTOR) }
            )
            QuickActionButton(
                label = if (isArabic) "مكتبة الأصوات (48 صوتاً) 🔊" else "Audio Library (48) 🔊",
                accentColor = goldBright,
                modifier = Modifier.weight(1f),
                onClick = { onQuickAction(WelcomeQuickAction.OPEN_AUDIO_LIBRARY) }
            )
        }
    }
}

// ============================================================================================
// STATION 2: PRACTICAL MEDINA MUSHAF, TAFSEER, RECITATIONS & KHATMAH
// ============================================================================================
@Composable
private fun Station2QuranAndAudioPractical(
    isArabic: Boolean,
    cardGlass: Color,
    accentColor: Color,
    goldBright: Color,
    onQuickAction: (WelcomeQuickAction) -> Unit
) {
    var selectedQuranMode by remember { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Interactive 4-Mode Quran Explorer
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardGlass.copy(alpha = 0.94f)),
            border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.65f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = if (isArabic) {
                        "الشرح العملي لأوضاع القرآن الأربعة (اضغط لاستكشاف كل وضع):"
                    } else {
                        "Interactive Guide to the 4 Quran Modes (Tap to explore):"
                    },
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = goldBright
                )

                Spacer(modifier = Modifier.height(10.dp))

                val modes = if (isArabic) {
                    listOf(
                        "📖 مصحف المدينة",
                        "🔍 التفسير والبحث",
                        "🎙️ الـ 17 قارئاً",
                        "🎯 الختمة والمحفظ"
                    )
                } else {
                    listOf(
                        "📖 Medina Mushaf",
                        "🔍 Tafseer & Search",
                        "🎙️ 17 Reciters",
                        "🎯 Khatmah & Memorize"
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    modes.forEachIndexed { idx, title ->
                        val active = selectedQuranMode == idx
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) accentColor.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.35f),
                            border = BorderStroke(1.dp, if (active) goldBright else Color.White.copy(alpha = 0.15f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedQuranMode = idx }
                        ) {
                            Text(
                                text = title,
                                fontFamily = CairoFontFamily,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                fontSize = 11.5.sp,
                                color = if (active) goldBright else Color.White.copy(alpha = 0.80f),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val modeExplanation = when (selectedQuranMode) {
                    0 -> if (isArabic) {
                        Triple(
                            "كيف تستخدم مصحف المدينة المنورة (604 صفحة)؟",
                            "• اسحب يميناً ويساراً لتقليب الصفحات تماماً كالمصحف الورقي.\n• اضغط ضغطة واحدة على الصفحة لإظهار أو إخفاء أشرطة التحكم لملء الشاشة.\n• من الشريط السفلي يمكنك تشغيل التلاوة الصوتية للصفحة الحالية بصوت قارئك المفضل، أو حفظ الصفحة كـ (فاصل مرجعي) للعودة إليها بضغطة زر.",
                            "💡 يحفظ التطبيق رقم آخر صفحة قرأتها تلقائياً لتكمل وردك فور عودتك."
                        )
                    } else {
                        Triple(
                            "How to Use Medina Mushaf (604 Pages)",
                            "• Swipe horizontally to flip pages just like a physical Mushaf.\n• Tap once on the page to toggle full-screen reading mode.\n• Use the bottom bar to play audio recitation for the active page or bookmark it.",
                            "💡 Your last read page is saved automatically."
                        )
                    }
                    1 -> if (isArabic) {
                        Triple(
                            "كيف تبحث في القرآن وتقرأ التفاسير الثلاثة؟",
                            "• افتح وضع (المصحف النصي) لتكبير وتصغير الخط القرآني بحرية.\n• اضغط على أي آية لعرض تفسيرها الفوري (التفسير الميسر، السعدي، ابن كثير، أو الجلالين) والاستماع لتلاوتها منفردة.\n• اكتب أي كلمة أو جزء من آية في شريط البحث الفوري ليظهر لك رقم السورة والآية في أجزاء من الثانية.",
                            "💡 يمكنك نسخ الآية مع تفسيرها أو مشاركتها مباشرة."
                        )
                    } else {
                        Triple(
                            "How to Search & Read Tafseer",
                            "• Switch to Text Quran mode to adjust font size freely.\n• Tap any Ayah to view its Tafseer (Al-Saadi, Ibn Kathir, Al-Jalalayn) and play its individual audio.\n• Type any word in the search bar for instant Quran-wide results.",
                            "💡 Copy or share any Ayah with its Tafseer in one tap."
                        )
                    }
                    2 -> if (isArabic) {
                        Triple(
                            "كيف تستمع وتحمل تلاوات الـ 17 قارئاً؟",
                            "• اختر القارئ المفضل (العفاسي، عبد الباسط مرتل/مجود، المنشاوي، الحصري، المعيقلي، السديس، الشريم، الدوسري، القطامي، العجمي، الحذيفي، محمد أيوب...).\n• اضغط تشغيل للاستماع المتصل بالخلفية حتى مع قفل الشاشة، أو اضغط أيقونة (التحميل ⬇) لحفظ السورة في ذاكرة الهاتف للاستماع بدون إنترنت.",
                            "💡 يتوفر أيضاً قسم (إذاعة القرآن الكريم المباشرة) من قائمة المزيد."
                        )
                    } else {
                        Triple(
                            "How to Stream & Download 17 Reciters",
                            "• Choose from 17 famous reciters (Al-Afasy, Abdulbasit, Minshawi, Hussary, Muaiqly, Sudais, Dosari...).\n• Stream in the background with screen locked, or tap Download to save Surahs for offline listening.",
                            "💡 Live 24/7 Quran Radio is also available in the More menu."
                        )
                    }
                    else -> if (isArabic) {
                        Triple(
                            "كيف تخطط لختمة القرآن وتستخدم المحفظ الذكي؟",
                            "• من قائمة (المزيد) افتح (متابعة الختمة)، وحدد عدد الأيام المستهدف (مثلاً 30 يوماً) ليحسب لك التطبيق عدد الصفحات المطلوبة يومياً أو بعد كل صلاة.\n• اضغط (افتح المصحف على صفحة الختمة) ليأخذك التطبيق مباشرة للصفحة التي وصلت إليها!\n• وفي قسم (المحفظ الذكي) يمكنك تكرار الآيات وإخفاء الكلمات لاختبار حفظك.",
                            "💡 كلما أتممت وردك اليومي تتحدث نسبة إنجاز الختمة تلقائياً."
                        )
                    } else {
                        Triple(
                            "How Khatmah Tracker & Smart Memorizer Work",
                            "• Open Khatmah Tracker in More menu, set your target days, and let the app calculate your daily page quota.\n• Tap 'Open Mushaf at Current Page' to jump straight to your reading spot.\n• Use Quran Memorizer to loop Ayahs and hide words to test your Hifz.",
                            "💡 Progress bar updates automatically as you complete each daily Wird."
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.06f),
                    border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.40f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = modeExplanation.first,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            color = goldBright
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = modeExplanation.second,
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 19.sp,
                            color = Color.White.copy(alpha = 0.94f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = modeExplanation.third,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = accentColor
                        )
                    }
                }
            }
        }

        // Quick Launch Buttons for Quran
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickActionButton(
                label = if (isArabic) "افتح مصحف المدينة 📖" else "Open Mushaf 📖",
                accentColor = accentColor,
                modifier = Modifier.weight(1f),
                onClick = { onQuickAction(WelcomeQuickAction.OPEN_MUSHAF_MEDINA) }
            )
            QuickActionButton(
                label = if (isArabic) "تلاوات الـ 17 قارئاً 🎙️" else "17 Reciters 🎙️",
                accentColor = goldBright,
                modifier = Modifier.weight(1f),
                onClick = { onQuickAction(WelcomeQuickAction.OPEN_QURAN_RECITATIONS) }
            )
        }
        QuickActionButton(
            label = if (isArabic) "افتح مخطط الختمة الشريفة 🎯" else "Open Khatmah Tracker 🎯",
            accentColor = Color(0xFF10B981),
            modifier = Modifier.fillMaxWidth(),
            onClick = { onQuickAction(WelcomeQuickAction.OPEN_KHATMAH_TRACKER) }
        )
    }
}

// ============================================================================================
// STATION 3: PRACTICAL HISN AL-MUSLIM, LIVE DHIKR SANDBOX & QUOTE CARDS
// ============================================================================================
@Composable
private fun Station3AzkarAndCardsPractical(
    isArabic: Boolean,
    cardGlass: Color,
    accentColor: Color,
    goldBright: Color,
    onQuickAction: (WelcomeQuickAction) -> Unit
) {
    var sandboxCount by remember { mutableIntStateOf(3) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Live Interactive Dhikr Counter Sandbox
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardGlass.copy(alpha = 0.94f)),
            border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.65f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) {
                            "محاكاة عملية: المس بطاقة الذكر لتجربة العداد التفاعلي 👇"
                        } else {
                            "Interactive Sandbox: Tap the Dhikr card below to count 👇"
                        },
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp,
                        color = goldBright
                    )
                    if (sandboxCount == 0) {
                        Text(
                            text = if (isArabic) "إعادة ↻" else "Reset ↻",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = accentColor,
                            modifier = Modifier.clickable { sandboxCount = 3 }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (sandboxCount == 0) Color(0xFF10B981).copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.36f),
                    border = BorderStroke(
                        1.2.dp,
                        if (sandboxCount == 0) Color(0xFF10B981) else goldBright.copy(alpha = 0.50f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            if (sandboxCount > 0) sandboxCount-- else sandboxCount = 3
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "«بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ»",
                            fontFamily = AmiriQuranFontFamily,
                            fontSize = 17.sp,
                            lineHeight = 28.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (sandboxCount == 0) Color(0xFF10B981) else accentColor
                        ) {
                            Text(
                                text = if (sandboxCount == 0) {
                                    if (isArabic) "✓ اكتمل الذكر بفضل الله (اضغط للإعادة)" else "✓ Completed! (Tap to reset)"
                                } else {
                                    if (isArabic) "المس هنا للتسبيح • المتبقي: $sandboxCount من 3" else "Tap to count • Remaining: $sandboxCount of 3"
                                },
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = Color(0xFF051324),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Practical Steps for Hisn Al-Muslim, Smart Reminders & Quote Cards
        val steps = if (isArabic) {
            listOf(
                PracticalStepItem(
                    stepNumber = "١",
                    title = "كيف يعمل حصن المسلم الصوتي (129 ذكراً ومأثوراً)؟",
                    description = "اختر الباب المطلوب (أذكار الصباح، المساء، بعد الصلاة، النوم، الاستيقاظ، السفر، الكرب...). يمكنك الضغط على زر (تشغيل الكل) في أعلى الشاشة ليقرأ القارئ جميع أذكار الباب بصوت بشري نقي متتابع، أو لمس كل بطاقة لإنقاص عدادها.",
                    proTip = "💡 نصيحة عملية: عقب انتهاء كل صلاة مفروضة، يمكنك فتح (أذكار ما بعد الصلاة) بضغطة واحدة من الشاشة الرئيسية."
                ),
                PracticalStepItem(
                    stepNumber = "٢",
                    title = "كيف تفعّل المنبه الذكي للأذكار (Smart Athkar)؟",
                    description = "من شاشة الأذكار أو الإعدادات، افتح (المنبه الذكي للأذكار) لتحديد وقت تذكيرك اليومي بأذكار الصباح والمساء والنوم، بالإضافة إلى تفعيل التذكير الصوتي بالصلاة على النبي ﷺ والذكر كل ساعة.",
                    proTip = "💡 نصيحة عملية: يمكنك تحديد ساعات الهدوء الليلية ليتوقف التذكير الدوري أثناء نومك."
                ),
                PracticalStepItem(
                    stepNumber = "٣",
                    title = "كيف تستفيد من البطاقات الدعوية الـ 18 (آيات وأحاديث)؟",
                    description = "في الشاشة الرئيسية ستجد قسم (البطاقات الإيمانية): يضم 9 آيات قرآنية مكتوبة بالخط العثماني الأصيل بإطار ذهبي، و 9 أحاديث نبوية مروية بالسند الكامل ومصدر التخريج بإطار زمردي. اضغط زر (مشاركة كصورة) لإرسال البطاقة بتصميم ملكي فاخر.",
                    proTip = "💡 نصيحة عملية: اضغط على فلاتر (📖 آيات قرآنية) أو (📜 أحاديث نبوية) أو افتح المعرض الكامل لاستعراض الـ 18 بطاقة."
                )
            )
        } else {
            listOf(
                PracticalStepItem(
                    stepNumber = "1",
                    title = "How Full Hisn Al-Muslim Audio Works (129 Items)",
                    description = "Open any category (Morning, Evening, Post-Prayer, Sleep, Travel...). Tap 'Play All' at the top for continuous studio human voice playback, or tap each card to decrement its repetition counter.",
                    proTip = "💡 Pro Tip: Access Post-Prayer Adhkar in one tap directly from the home screen."
                ),
                PracticalStepItem(
                    stepNumber = "2",
                    title = "How Smart Athkar Reminders Work",
                    description = "Configure custom daily alarm times for Morning, Evening, and Sleep Adhkar, plus optional hourly Salawat & Dhikr voice reminders.",
                    proTip = "💡 Pro Tip: Set Quiet Hours so hourly reminders pause automatically while you sleep."
                ),
                PracticalStepItem(
                    stepNumber = "3",
                    title = "How the 18 Spiritual Quote Cards Work",
                    description = "On the Home screen, browse 9 Quranic Ayahs in authentic Uthmanic script and 9 Prophetic Hadiths with full Isnad chains. Tap 'Share as Image' to export a high-res royal card to WhatsApp or social media.",
                    proTip = "💡 Pro Tip: Use the filter pills to switch between Quranic Ayahs and Prophetic Hadiths."
                )
            )
        }

        steps.forEach { step ->
            PracticalStepCard(step = step, accentColor = accentColor, cardGlass = cardGlass, goldBright = goldBright)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickActionButton(
                label = if (isArabic) "افتح حصن المسلم (129) 📿" else "Open Hisn Al-Muslim 📿",
                accentColor = accentColor,
                modifier = Modifier.weight(1f),
                onClick = { onQuickAction(WelcomeQuickAction.OPEN_HISN_MUSLIM) }
            )
            QuickActionButton(
                label = if (isArabic) "اضبط منبه الأذكار الذكي ⏰" else "Smart Athkar Alarm ⏰",
                accentColor = goldBright,
                modifier = Modifier.weight(1f),
                onClick = { onQuickAction(WelcomeQuickAction.OPEN_SMART_ATHKAR) }
            )
        }
    }
}

// ============================================================================================
// STATION 4: PRACTICAL TOOLS & ENCYCLOPEDIAS (QIBLA, TASBIH, WORSHIP TRACKER, ZAKAT, HAJJ)
// ============================================================================================
@Composable
private fun Station4ToolsAndEncyclopediasPractical(
    isArabic: Boolean,
    cardGlass: Color,
    accentColor: Color,
    goldBright: Color,
    onQuickAction: (WelcomeQuickAction) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val steps = if (isArabic) {
            listOf(
                PracticalStepItem(
                    stepNumber = "١",
                    title = "بوصلة القبلة الذكية (كيف تحصل على دقة 100%؟)",
                    description = "افتح (بوصلة القبلة) من الشاشة الرئيسية أو قائمة المزيد، وضع الهاتف بشكل مسطح بعيداً عن المعادن. تعرض الشاشة زاوية القبلة بالدرجات والمسافة بالكيلومترات إلى مكة المكرمة، وعند تطابق اتجاه هاتفك مع الكعبة يتحول المؤشر للون الأخضر مع اهتزاز تأكيدي.",
                    proTip = "💡 نصيحة عملية: إذا لاحظت تأثر الحساس المغناطيسي، حرّك الهاتف في الهواء على شكل رقم (8) لمعايرة البوصلة فوراً."
                ),
                PracticalStepItem(
                    stepNumber = "٢",
                    title = "جدول محاسبة النفس اليومي (Worship Tracker)",
                    description = "أداة عملية لمتابعة عباداتك اليومية: سجل الصلوات الخمس (وهل صليتها في المسجد)، السنن الرواتب، صلاة الضحى، قيام الليل، أذكار الصباح والمساء، الورد القرآني، والصيام، ليمنحك التطبيق مؤشراً مئوياً (من 100%) ونقاطاً تحفيزية يومية.",
                    proTip = "💡 نصيحة عملية: راجع سجل أيامك السابقة لمراقبة ثباتك الإيماني على مدار الأسبوع والشهر."
                ),
                PracticalStepItem(
                    stepNumber = "٣",
                    title = "الموسوعات العلمية وأدوات المسلم العملية",
                    description = "من تبويب (المزيد) يمكنك الوصول إلى:\n• أسماء الله الحسنى الـ 99: مع شرح المعنى والآية القرآنية والدعاء التعبدي لكل اسم.\n• مكتبة الأحاديث النبوية ودليل الحج والعمرة المصور خطوة بخطوة.\n• أحكام المسافر (مسافة القصر والجمع) وجدول قضاء الصلوات الفائتة.\n• حاسبة الزكاة الشرعية (زكاة المال، الذهب، التجارة، والفطر) ومكتشف المساجد القريبة.",
                    proTip = "💡 نصيحة عملية: يمكنك أيضاً إضافة (ودجت مُؤَذِّنُ عُمَرْ) على شاشة هاتفك الرئيسية لمتابعة المواقيت دون فتح التطبيق."
                )
            )
        } else {
            listOf(
                PracticalStepItem(
                    stepNumber = "1",
                    title = "Smart 3D Qibla Compass (How to Get 100% Accuracy)",
                    description = "Hold your phone flat away from magnetic interference. The compass shows exact degree bearing and distance in km to Makkah, turning emerald green with haptic vibration when aligned with the Holy Kaaba.",
                    proTip = "💡 Pro Tip: Wave your device in a figure-8 motion in the air to calibrate the magnetometer sensor."
                ),
                PracticalStepItem(
                    stepNumber = "2",
                    title = "Daily Worship Tracker (Self-Accountability)",
                    description = "Log your 5 daily prayers (and mosque attendance), Sunnah Rawatib, Duha, Qiyam, Morning/Evening Azkar, Quran Wird, and Fasting to earn a daily spiritual score out of 100%.",
                    proTip = "💡 Pro Tip: Review your weekly streak to stay consistent with your daily worship habits."
                ),
                PracticalStepItem(
                    stepNumber = "3",
                    title = "Comprehensive Islamic Encyclopedias & Calculators",
                    description = "In the More tab, explore:\n• 99 Names of Allah with meanings, Quranic refs, and Duas.\n• Hadith Library & Step-by-Step Hajj/Umrah Guide.\n• Traveler Fiqh (Qasr/Jam') & Missed Prayers (Qadaa) tracker.\n• Zakat Calculator (Cash, Gold, Business) & Nearby Mosque Finder.",
                    proTip = "💡 Pro Tip: Add the Muezzin Omar Home Screen Widget to view prayer times right on your phone wallpaper."
                )
            )
        }

        steps.forEach { step ->
            PracticalStepCard(step = step, accentColor = accentColor, cardGlass = cardGlass, goldBright = goldBright)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickActionButton(
                label = if (isArabic) "افتح بوصلة القبلة 🧭" else "Open Qibla 🧭",
                accentColor = accentColor,
                modifier = Modifier.weight(1f),
                onClick = { onQuickAction(WelcomeQuickAction.OPEN_QIBLA_COMPASS) }
            )
            QuickActionButton(
                label = if (isArabic) "جدول محاسبة النفس 📊" else "Worship Tracker 📊",
                accentColor = goldBright,
                modifier = Modifier.weight(1f),
                onClick = { onQuickAction(WelcomeQuickAction.OPEN_WORSHIP_TRACKER) }
            )
        }
        QuickActionButton(
            label = if (isArabic) "افتح السبحة الإلكترونية التفاعلية ✨" else "Open Interactive Tasbih ✨",
            accentColor = Color(0xFF10B981),
            modifier = Modifier.fillMaxWidth(),
            onClick = { onQuickAction(WelcomeQuickAction.OPEN_TASBIH) }
        )
    }
}

// ============================================================================================
// STATION 5: INTERACTIVE QUICK-SETUP CHECKLIST FOR PERFECT PERFORMANCE
// ============================================================================================
@Composable
private fun Station5QuickSetupChecklist(
    isArabic: Boolean,
    cardGlass: Color,
    accentColor: Color,
    goldBright: Color,
    onQuickAction: (WelcomeQuickAction) -> Unit
) {
    var checked1 by remember { mutableStateOf(false) }
    var checked2 by remember { mutableStateOf(false) }
    var checked3 by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardGlass.copy(alpha = 0.94f)),
            border = BorderStroke(1.2.dp, goldBright.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = if (isArabic) {
                        "قائمة التهيئة العملية الموصى بها (اضغط للتنفيذ المباشر أو التأشير):"
                    } else {
                        "Recommended Practical Setup Checklist (Tap to configure):"
                    },
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    color = goldBright
                )

                Spacer(modifier = Modifier.height(10.dp))

                ChecklistActionCard(
                    checked = checked1,
                    onToggleCheck = { checked1 = !checked1 },
                    title = if (isArabic) "١. اختيار المدينة وطريقة الحساب الفقهية" else "1. Set Your City & Calculation Authority",
                    description = if (isArabic) {
                        "تأكد من اختيار مدينتك الصحيحة أو تفعيل الـ GPS لتكون المواقيت مطابقة لمسجدك تماماً."
                    } else {
                        "Select your city or enable GPS so prayer times match your local mosque."
                    },
                    buttonText = if (isArabic) "ضبط المدينة 📍" else "Set City 📍",
                    accentColor = Color(0xFF10B981),
                    onActionClick = { onQuickAction(WelcomeQuickAction.OPEN_CITY_SELECTOR) }
                )

                Spacer(modifier = Modifier.height(8.dp))

                ChecklistActionCard(
                    checked = checked2,
                    onToggleCheck = { checked2 = !checked2 },
                    title = if (isArabic) "٢. اختيار صوت المؤذن وتنبيه اقتراب الصلاة" else "2. Pick Your Muezzin & Pre-Prayer Voice",
                    description = if (isArabic) {
                        "استعرض الـ 12 مؤذناً والـ 12 تنبيهاً بشرياً واختر الصوت الأقرب لقلبك."
                    } else {
                        "Browse the 12 Muezzins and 12 human pre-prayer alerts to pick your favorite."
                    },
                    buttonText = if (isArabic) "الأصوات 🔊" else "Voices 🔊",
                    accentColor = Color(0xFF38BDF8),
                    onActionClick = { onQuickAction(WelcomeQuickAction.OPEN_AUDIO_LIBRARY) }
                )

                Spacer(modifier = Modifier.height(8.dp))

                ChecklistActionCard(
                    checked = checked3,
                    onToggleCheck = { checked3 = !checked3 },
                    title = if (isArabic) "٣. تفعيل أذونات الإشعارات وعدم تقييد البطارية" else "3. Verify Notification & Battery Settings",
                    description = if (isArabic) {
                        "لضمان انطلاق الأذان في وقته الدقيق والشاشة مغلقة، تأكد من السماح بالإشعارات والمنبهات الدقيقة من قسم الإعدادات."
                    } else {
                        "Ensure notifications and exact alarms are enabled so Adhan rings reliably when locked."
                    },
                    buttonText = if (isArabic) "الإعدادات ⚙️" else "Settings ⚙️",
                    accentColor = Color(0xFFF59E0B),
                    onActionClick = { onQuickAction(WelcomeQuickAction.OPEN_SETTINGS) }
                )
            }
        }

        // Closing Blessing Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.Black.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, goldBright.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "﴿ وَذَكِّرْ فَإِنَّ الذِّكْرَىٰ تَنفَعُ الْمُؤْمِنِينَ ﴾",
                    fontFamily = AmiriQuranFontFamily,
                    fontSize = 19.sp,
                    color = goldBright,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isArabic) {
                        "يمكنك الرجوع إلى هذا الدليل العملي التفاعلي في أي وقت من خلال فتح (الإعدادات ← عرض الشاشة الترحيبية ودليل التطبيق)."
                    } else {
                        "You can reopen this interactive practical guide anytime from Settings → Welcome Guide."
                    },
                    fontFamily = CairoFontFamily,
                    fontSize = 11.5.sp,
                    lineHeight = 18.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ============================================================================================
// SHARED REUSABLE PRACTICAL COMPONENTS
// ============================================================================================
@Composable
private fun PracticalStepCard(
    step: PracticalStepItem,
    accentColor: Color,
    cardGlass: Color,
    goldBright: Color
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardGlass.copy(alpha = 0.86f),
        border = BorderStroke(0.9.dp, accentColor.copy(alpha = 0.40f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.22f))
                        .border(1.dp, accentColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = step.stepNumber,
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = goldBright
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = step.title,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    color = goldBright,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = step.description,
                fontFamily = CairoFontFamily,
                fontSize = 12.sp,
                lineHeight = 19.sp,
                color = Color.White.copy(alpha = 0.92f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.Black.copy(alpha = 0.28f),
                border = BorderStroke(0.6.dp, goldBright.copy(alpha = 0.30f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = step.proTip,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = GoldAccentLight,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun ChecklistActionCard(
    checked: Boolean,
    onToggleCheck: () -> Unit,
    title: String,
    description: String,
    buttonText: String,
    accentColor: Color,
    onActionClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (checked) accentColor.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.30f),
        border = BorderStroke(1.dp, if (checked) accentColor else Color.White.copy(alpha = 0.18f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onToggleCheck() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = if (checked) accentColor else Color.White.copy(alpha = 0.30f),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp,
                    color = Color.White
                )
                Text(
                    text = description,
                    fontFamily = CairoFontFamily,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accentColor,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onActionClick() }
            ) {
                Text(
                    text = buttonText,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = Color(0xFF051324),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accentColor.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.75f)),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}
