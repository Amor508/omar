package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.SoundType
import com.example.ui.components.AudioLibraryDialog
import com.example.ui.components.IslamicHubDestination
import com.example.ui.components.LuxuryHubCard
import com.example.ui.components.LuxuryWideHubCard
import com.example.ui.components.MushafPagesViewer
import com.example.ui.components.UnifiedScreenHeader
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.util.HapticHelper

data class QuranCardOption(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val iconEmoji: String,
    val badgeColor: Color
)

@Composable
fun QuranAndAudioScreen(
    settings: AppSettings,
    isAudioPlaying: Boolean,
    currentlyPlayingSound: SoundType?,
    targetPage: Int? = null,
    initialActiveView: String? = null,
    navTrigger: Int = 0,
    isFullScreenReading: Boolean = false,
    onToggleFullScreenReading: (Boolean) -> Unit = {},
    onPlaySound: (SoundType) -> Unit,
    onStopSound: () -> Unit,
    onSetDefaultAthan: (SoundType) -> Unit,
    onUpdateVolume: (Float) -> Unit,
    onUpdateSettings: (AppSettings) -> Unit = {},
    onActiveViewChanged: (String?) -> Unit = {},
    onOpenKhatmah: () -> Unit = {},
    onOpenMemorizer: () -> Unit = {},
    onOpenRadio: () -> Unit = {},
    onBack: () -> Unit = {},
    surahListState: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState()
) {
    val isArabic = settings.language == AppLanguage.ARABIC
    val isDark = settings.isDarkTheme
    val context = androidx.compose.ui.platform.LocalContext.current
    val bookmarkRepo = remember { com.example.data.BookmarkRepository.getInstance(context) }
    val savedMushafPage by bookmarkRepo.lastMushafPage.collectAsState()

    val openedDirectlyToSubView = remember(targetPage, initialActiveView, navTrigger) {
        targetPage != null || (initialActiveView != null && initialActiveView != "hub" && initialActiveView != "quran_sub")
    }

    // Unified activeView:
    // "hub" = Full-Width Quran Hub Portal (Default when pressing Quran in bottom nav)
    // "mushaf_pages" = Printed Medina Mushaf
    // "surahs_text" = Uthmani Script Quran & Tafseer
    // "recitations" = Audio Recitations
    // "memorizer" = Quran Memorizer & Hifz Loop
    // "khatmah" = Khatmah Tracker
    // "radio" = Live Quran Radio 24/7
    // "bookmarks" = Saved Bookmarks
    var activeView by remember(initialActiveView, targetPage, navTrigger) {
        mutableStateOf(
            when {
                targetPage != null -> "mushaf_pages"
                initialActiveView != null && initialActiveView != "quran_sub" -> initialActiveView
                else -> "hub"
            }
        )
    }
    var localTargetPage by remember(targetPage, navTrigger) { mutableStateOf(targetPage) }
    var localTargetSurahId by remember(navTrigger) { mutableStateOf<Int?>(null) }
    var localTargetAyah by remember(navTrigger) { mutableStateOf<Int?>(null) }

    val navigateBackFromSubView: () -> Unit = {
        if (openedDirectlyToSubView) {
            onBack()
        } else {
            localTargetPage = null
            localTargetSurahId = null
            localTargetAyah = null
            activeView = "hub"
        }
    }

    androidx.activity.compose.BackHandler(enabled = true) {
        if (activeView != "hub") {
            navigateBackFromSubView()
        } else {
            onBack()
        }
    }

    val localView = androidx.compose.ui.platform.LocalView.current

    // Keep Screen On automatically whenever Quran tab is open
    androidx.compose.runtime.DisposableEffect(localView, activeView) {
        val prevKeepScreenOn = localView.keepScreenOn
        localView.keepScreenOn = true
        var ctx = context
        while (ctx is android.content.ContextWrapper) {
            if (ctx is android.app.Activity) break
            ctx = ctx.baseContext
        }
        val activity = ctx as? android.app.Activity
        activity?.window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            localView.keepScreenOn = prevKeepScreenOn
            activity?.window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    LaunchedEffect(activeView) {
        onActiveViewChanged(activeView)
        if (activeView != "mushaf_pages" && activeView != "surahs_text") {
            onToggleFullScreenReading(false)
        }
        bookmarkRepo.getSavedMushafPage()
        bookmarkRepo.getLastReadPosition()
    }

    LaunchedEffect(targetPage, initialActiveView, navTrigger) {
        localTargetPage = targetPage
        activeView = when {
            targetPage != null -> "mushaf_pages"
            initialActiveView != null && initialActiveView != "quran_sub" -> initialActiveView
            else -> "hub"
        }
    }

    val hubFeatures = remember(savedMushafPage) {
        listOf(
            IslamicHubDestination(
                id = "mushaf_pages",
                titleAr = "المصحف الشريف\n(طبعة المدينة المنورة)",
                titleEn = "Medina Mushaf\n(Printed Pages)",
                badgeAr = "مواصلة القراءة • ص $savedMushafPage",
                badgeEn = "Continue • p.$savedMushafPage",
                emoji = "📖",
                color = Color(0xFF0E2945),
                gradientColors = listOf(Color(0xFF071B30), Color(0xFF12425C))
            ),
            IslamicHubDestination(
                id = "mushaf_downloads",
                titleAr = "مدير تنزيلات\nمصحف المدينة",
                titleEn = "Medina Mushaf\nDownload Manager",
                badgeAr = "صفحات ٦٠٤ + صوتيات 📥",
                badgeEn = "604 Pages + Audio 📥",
                emoji = "📥",
                color = Color(0xFF104F6E),
                gradientColors = listOf(Color(0xFF0A324B), Color(0xFF156982))
            ),
            IslamicHubDestination(
                id = "surahs_text",
                titleAr = "القرآن كاملاً\n(بالرسم العثماني)",
                titleEn = "Full Quran\n(Uthmani Script)",
                badgeAr = "قراءة وتفسير وبحث",
                badgeEn = "Read & Tafseer",
                emoji = "📜",
                color = Color(0xFF8C6D15),
                gradientColors = listOf(Color(0xFF1F1606), Color(0xFF3E2D0C))
            ),
            IslamicHubDestination(
                id = "recitations",
                titleAr = "القرآن صوتياً\nوكبار القرّاء",
                titleEn = "Audio Quran\n& Top Reciters",
                badgeAr = "١١٤ سورة • تحميل بالخلفية",
                badgeEn = "114 Surahs • Offline",
                emoji = "🎧",
                color = Color(0xFF244A62),
                gradientColors = listOf(Color(0xFF193649), Color(0xFF2B556E))
            ),
            IslamicHubDestination(
                id = "tajweed_teacher",
                titleAr = "مُعلّم التجويد\nومقارنة التلاوة",
                titleEn = "Tajweed Teacher\n& Voice Compare",
                badgeAr = "أحكام ملوّنة وميكروفون 🎙️",
                badgeEn = "Rules & Mic Lab 🎙️",
                emoji = "🎙️",
                color = Color(0xFF0F4C5C),
                gradientColors = listOf(Color(0xFF09313B), Color(0xFF136175))
            ),
            IslamicHubDestination(
                id = "memorizer",
                titleAr = "مُحفّظ القرآن\nوتكرار الآيات",
                titleEn = "Quran Memorizer\n& Hifz Loop",
                badgeAr = "تكرار ذكي وتسميع",
                badgeEn = "Smart Hifz Loop",
                emoji = "🧠",
                color = Color(0xFF352059),
                gradientColors = listOf(Color(0xFF24163D), Color(0xFF42286D))
            ),
            IslamicHubDestination(
                id = "khatmah",
                titleAr = "متابع الختمة\nالقرآنية",
                titleEn = "Quran Khatmah\nTracker",
                badgeAr = "الورد اليومي والإنجاز 🏆",
                badgeEn = "Daily Target 🏆",
                emoji = "🏆",
                color = Color(0xFF7F4F24),
                gradientColors = listOf(Color(0xFF432818), Color(0xFF7F4F24))
            ),
            IslamicHubDestination(
                id = "cloud_sync_khatmah",
                titleAr = "الختمة الجماعية\n(٣٠ جزءاً)",
                titleEn = "Group Khatmah\n(30 Juz Board)",
                badgeAr = "توزيع الأجزاء ومشاركة 🤝",
                badgeEn = "30 Juz Sharing 🤝",
                emoji = "🤝",
                color = Color(0xFF1E3A5F),
                gradientColors = listOf(Color(0xFF12243B), Color(0xFF1E3A5F))
            ),
            IslamicHubDestination(
                id = "radio",
                titleAr = "إذاعات القرآن\nالمباشرة 24/7",
                titleEn = "Live Quran Radio\n24/7 Streams",
                badgeAr = "بث متواصل مباشر 📻",
                badgeEn = "Live 24/7 📻",
                emoji = "📻",
                color = Color(0xFF134E4A),
                gradientColors = listOf(Color(0xFF0F3F3C), Color(0xFF1E5B57))
            ),
            IslamicHubDestination(
                id = "bookmarks",
                titleAr = "المحفوظات والعلامات\nالمرجعية",
                titleEn = "Saved Bookmarks\n& Positions",
                badgeAr = "مواضع الحفظ السريعة",
                badgeEn = "Quick Access",
                emoji = "🔖",
                color = Color(0xFF5D2339),
                gradientColors = listOf(Color(0xFF341522), Color(0xFF5D2339))
            ),
            IslamicHubDestination(
                id = "kids_surahs",
                titleAr = "تحفيظ قصار السور\nوركن الطفل",
                titleEn = "Kids Short Surahs\n& Audio Repeat",
                badgeAr = "تكرار صوتي ونجوم 🌟",
                badgeEn = "Audio Loop & Stars 🌟",
                emoji = "🌟",
                color = Color(0xFF6B21A8),
                gradientColors = listOf(Color(0xFF3B0764), Color(0xFF6B21A8))
            )
        )
    }

    when (activeView) {
        "mushaf_pages" -> {
            MushafPagesViewer(
                isArabic = isArabic,
                targetPage = localTargetPage,
                isFullScreenMode = isFullScreenReading,
                onToggleFullScreen = onToggleFullScreenReading,
                onBack = navigateBackFromSubView
            )
        }
        "mushaf_downloads" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                ) {
                    com.example.ui.components.MushafDownloadManagerScreenContent(
                        isArabic = isArabic,
                        isDark = isDark,
                        initialPage = savedMushafPage,
                        onBack = navigateBackFromSubView
                    )
                }
            }
        }
        "surahs_text" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                ) {
                    QuranScreen(
                        settings = settings,
                        targetSurahId = localTargetSurahId,
                        targetAyahNumber = localTargetAyah,
                        isFullScreenMode = isFullScreenReading,
                        onToggleFullScreen = onToggleFullScreenReading,
                        onUpdateSettings = onUpdateSettings,
                        onBack = navigateBackFromSubView,
                        surahListState = surahListState
                    )
                }
            }
        }
        "recitations" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                SubViewBackHeader(
                    title = if (isArabic) "القرآن صوتياً وختمة الحصري" else "Audio Quran Recitations",
                    subtitle = if (isArabic) "تلاوات كبار القرّاء وختمة الإذاعة المصرية للحصري" else "Top Reciters • Offline & Radio Khatmah",
                    isArabic = isArabic,
                    isDark = isDark,
                    onBack = navigateBackFromSubView
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                    ) {
                        QuranAudioPlayerScreen(
                            settings = settings,
                            onBack = navigateBackFromSubView
                        )
                    }
                }
            }
        }
        "tajweed_teacher" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                ) {
                    TajweedTeacherScreen(
                        settings = settings,
                        onBack = navigateBackFromSubView
                    )
                }
            }
        }
        "memorizer" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                ) {
                    QuranMemorizerScreen(
                        settings = settings,
                        onBack = navigateBackFromSubView
                    )
                }
            }
        }
        "khatmah" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                ) {
                    KhatmahTrackerScreen(
                        settings = settings,
                        onBack = navigateBackFromSubView,
                        onOpenMushafAtPage = { page ->
                            localTargetPage = page
                            activeView = "mushaf_pages"
                        }
                    )
                }
            }
        }
        "cloud_sync_khatmah" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                ) {
                    CloudSyncKhatmahScreen(
                        settings = settings,
                        onDataRestored = {
                            val reloaded = com.example.data.SettingsDataStore(context).loadSettings()
                            onUpdateSettings(reloaded)
                        },
                        onBack = navigateBackFromSubView
                    )
                }
            }
        }
        "radio" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                ) {
                    QuranRadioScreen(
                        settings = settings,
                        onBack = navigateBackFromSubView
                    )
                }
            }
        }
        "bookmarks" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                ) {
                    MyBookmarksScreen(
                        repository = bookmarkRepo,
                        isArabic = isArabic,
                        onNavigateToAyah = { surahId, ayahNum ->
                            val surahName = MushafDatabase.SURAHS.find { it.id == surahId }?.nameAr ?: "سورة $surahId"
                            bookmarkRepo.saveLastReadPosition(surahId, surahName, ayahNum)
                            localTargetSurahId = surahId
                            localTargetAyah = ayahNum
                            activeView = "surahs_text"
                        },
                        onOpenMushafPage = { page ->
                            localTargetPage = page.coerceIn(1, 604)
                            activeView = "mushaf_pages"
                        },
                        onBack = navigateBackFromSubView
                    )
                }
            }
        }
        "kids_surahs" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                ) {
                    KidsIslamicCornerScreen(
                        settings = settings,
                        onBack = navigateBackFromSubView
                    )
                }
            }
        }
        "audio_library" -> {
            AudioLibraryDialog(
                isArabic = isArabic,
                isAudioPlaying = isAudioPlaying,
                currentlyPlayingSound = currentlyPlayingSound,
                onPlaySound = onPlaySound,
                onStopSound = onStopSound,
                onDismiss = navigateBackFromSubView
            )
        }
        else -> {
            // Default Full-Width Quran Hub Portal ("hub")
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Sleek Dark Emerald Header (matching UnifiedScreenHeader)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = if (isDark) {
                                    listOf(Color(0xFF051324), Color(0xFF0D2847))
                                } else {
                                    listOf(Color(0xFF081B33), Color(0xFF123B63))
                                }
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent.copy(alpha = 0.2f))
                                    .border(1.dp, GoldAccent.copy(alpha = 0.6f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = if (isArabic) "القرآن الكريم" else "Holy Quran",
                                    tint = GoldAccentLight,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = if (isArabic) "القرآن الكريم والتلاوات" else "Holy Quran & Recitations",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        fontSize = 17.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isArabic) "اختر القسم المناسب للقراءة أو الاستماع أو الحفظ" else "Choose reading, audio, memorization, or live radio",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = GoldAccentLight,
                                        fontSize = 11.5.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GoldAccent.copy(alpha = 0.2f),
                            border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.6f)),
                            modifier = Modifier.clickable {
                                HapticHelper.vibrateTick(context)
                                localTargetPage = null
                                activeView = "mushaf_pages"
                            }
                        ) {
                            Text(
                                text = if (isArabic) "ص $savedMushafPage" else "p.$savedMushafPage",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Luxury Grid matching "More" menu card styling and palette
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val gridColumns = if (maxWidth < 520.dp) GridCells.Fixed(2) else GridCells.Adaptive(minSize = 165.dp)
                    LazyVerticalGrid(
                        columns = gridColumns,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 960.dp)
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp)
                    ) {
                        items(
                            items = hubFeatures,
                            key = { it.id },
                            span = { item ->
                                if (item.id == "mushaf_pages") GridItemSpan(maxLineSpan) else GridItemSpan(1)
                            }
                        ) { item ->
                            val isFeatured = item.id == "mushaf_pages"
                            if (isFeatured) {
                                LuxuryWideHubCard(
                                    item = item,
                                    isArabic = isArabic,
                                    isFeaturedHighlight = true,
                                    modifier = Modifier.testTag("quran_hub_card_${item.id}"),
                                    onClick = {
                                        HapticHelper.vibrateTick(context)
                                        localTargetPage = null
                                        activeView = item.id
                                    }
                                )
                            } else {
                                LuxuryHubCard(
                                    item = item,
                                    isArabic = isArabic,
                                    isFeaturedHighlight = false,
                                    height = 136.dp,
                                    modifier = Modifier.testTag("quran_hub_card_${item.id}"),
                                    onClick = {
                                        HapticHelper.vibrateTick(context)
                                        localTargetPage = null
                                        activeView = item.id
                                    }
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
private fun SubViewBackHeader(
    title: String,
    subtitle: String,
    isArabic: Boolean,
    isDark: Boolean = false,
    onBack: () -> Unit
) {
    UnifiedScreenHeader(
        title = title,
        subtitle = subtitle,
        isArabic = isArabic,
        isDark = isDark,
        onBack = onBack,
        backTestTag = "quran_subview_back_button"
    )
}
