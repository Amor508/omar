package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import com.example.audio.QuranAudioRepeatMode
import com.example.data.LastReadRecord
import com.example.data.BookmarkRepository
import kotlinx.coroutines.delay
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.collectAsState
import com.example.audio.QuranMushafAudioManager
import com.example.audio.MushafRepeatMode
import androidx.activity.compose.BackHandler
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.window.DialogProperties
import java.util.Locale
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.window.Popup
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.UthmaniFontFamily
import com.example.ui.theme.ScheherazadeFontFamily
import com.example.ui.theme.NotoNaskhFontFamily
import com.example.ui.theme.LateefFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.data.QuranMetadataHelper
import com.example.data.QuranJuzInfo
import com.example.data.QuranSajdahInfo
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewHeadline
import com.example.ui.components.QuranTafseerDialog
import com.example.ui.components.QuranTafseerBottomSheet
import com.example.ui.components.MushafPagesViewer
import com.example.ui.components.QuranReadingAccessibilityDialog
import com.example.data.QuranTafseerAndSearchDatabase
import com.example.data.AyahTafseer
import com.example.ui.components.QuranSearchDialog
import com.example.ui.components.DuaCardShareDialog
import com.example.util.CardFont
import com.example.util.CardTheme
import com.example.util.DuaImageShareHelper
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import com.example.data.QuranAyahMeta
import com.example.data.QuranOfflineRepository
import com.example.data.QuranSearchResult
import com.example.ui.components.UthmaniAyahActionDialog
import com.example.model.QuranRecitersDatabase
import com.example.model.QuranReciter
import com.example.audio.QuranSurahAudioManager
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.text.AnnotatedString
import kotlinx.coroutines.launch

private fun isHighlightableWaqfChar(text: String, index: Int): Boolean {
    val ch = text[index]
    if (ch in '\u06D6'..'\u06DB') return true
    if (ch == '\u06DC') {
        val prevBoundary = index == 0 || text[index - 1].isWhitespace()
        val nextBoundary = index == text.lastIndex || text[index + 1].isWhitespace()
        return prevBoundary && nextBoundary
    }
    return false
}

private fun AnnotatedString.Builder.appendFormattedQuranText(
    displayText: String,
    highlightWaqf: Boolean,
    waqfColor: Color,
    baseStyle: SpanStyle? = null
) {
    if (displayText.isEmpty()) return
    if (!highlightWaqf) {
        if (baseStyle != null) {
            withStyle(baseStyle) { append(displayText) }
        } else {
            append(displayText)
        }
        return
    }
    val waqfStyle = (baseStyle ?: SpanStyle()).copy(color = waqfColor)
    var runStart = 0
    var currentIsWaqf = isHighlightableWaqfChar(displayText, 0)
    for (i in 1 until displayText.length) {
        val charIsWaqf = isHighlightableWaqfChar(displayText, i)
        if (charIsWaqf != currentIsWaqf) {
            val slice = displayText.substring(runStart, i)
            if (currentIsWaqf) {
                withStyle(waqfStyle) { append(slice) }
            } else if (baseStyle != null) {
                withStyle(baseStyle) { append(slice) }
            } else {
                append(slice)
            }
            runStart = i
            currentIsWaqf = charIsWaqf
        }
    }
    val tail = displayText.substring(runStart)
    if (currentIsWaqf) {
        withStyle(waqfStyle) { append(tail) }
    } else if (baseStyle != null) {
        withStyle(baseStyle) { append(tail) }
    } else {
        append(tail)
    }
}

@Composable
fun QuranScreen(
    settings: AppSettings,
    targetPage: Int? = null,
    targetSurahId: Int? = null,
    targetAyahNumber: Int? = null,
    initialSubTab: Int = 0,
    isFullScreenMode: Boolean = false,
    onToggleFullScreen: (Boolean) -> Unit = {},
    onUpdateSettings: (AppSettings) -> Unit = {},
    onBack: () -> Unit = {},
    surahListState: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState()
) {
    val isArabic = settings.language == AppLanguage.ARABIC
    val context = LocalContext.current
    val localView = androidx.compose.ui.platform.LocalView.current

    val savedReadingPrefs = remember(context) { QuranOfflineRepository.loadReadingPreferences(context) }
    var keepScreenOnEnabled by remember { mutableStateOf(savedReadingPrefs.keepScreenOnEnabled) }

    // Prevent automatic screen turn-off while viewing Uthmani Script Quran (user-toggleable)
    DisposableEffect(localView, keepScreenOnEnabled) {
        val previousKeepScreenOn = localView.keepScreenOn
        var ctx = context
        while (ctx is android.content.ContextWrapper) {
            if (ctx is android.app.Activity) break
            ctx = ctx.baseContext
        }
        val activity = ctx as? android.app.Activity
        if (keepScreenOnEnabled) {
            localView.keepScreenOn = true
            activity?.window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            localView.keepScreenOn = false
            activity?.window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            localView.keepScreenOn = previousKeepScreenOn
            activity?.window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val settingsDataStore = remember { com.example.data.SettingsDataStore(context) }
    val coroutineScope = rememberCoroutineScope()
    val bookmarkRepository = remember { BookmarkRepository.getInstance(context) }
    val bookmarks by bookmarkRepository.observeBookmarks().collectAsState(initial = emptyList())
    val lastReadPosition by bookmarkRepository.lastReadPosition.collectAsState()

    // 0: Surahs Index, 1: Ajzaa (30 Juz), 2: Saved Bookmarks
    var mainSubTab by remember { mutableIntStateOf(initialSubTab.coerceIn(0, 2)) }
    var selectedSurahMeta by remember { mutableStateOf<MushafSurahIndex?>(null) }
    var selectedSurah by remember { mutableStateOf<QuranSurah?>(null) }
    var surahAyahMetas by remember { mutableStateOf<List<QuranAyahMeta>>(emptyList()) }
    var isLoadingSurah by remember { mutableStateOf(false) }
    var surahSearchQuery by remember { mutableStateOf("") }
    var surahFilterMode by remember { mutableStateOf("all") } // "all", "meccan", "medinan", "virtue"
    var fontSize by remember(settings.quranFontSize) {
        mutableFloatStateOf(QuranOfflineRepository.clampQuranFontSize(settings.quranFontSize))
    }
    var lineSpacingMultiplier by remember(settings.quranLineSpacing) { mutableFloatStateOf(settings.quranLineSpacing) }
    var selectedQuranFont by remember { mutableStateOf(savedReadingPrefs.fontKey) } // "uthmani", "amiri_quran", "scheherazade", "noto_naskh", "lateef", "amiri"
    var selectedReadingTheme by remember {
        mutableStateOf(savedReadingPrefs.readingTheme.ifEmpty { if (settings.isDarkTheme) "dark" else "sepia" })
    } // "sepia", "cream", "light", "dark"
    var isNightReadingMode by remember { mutableStateOf(selectedReadingTheme == "dark") }
    var isAutoScrollEnabled by remember { mutableStateOf(savedReadingPrefs.isAutoScrollEnabled) }
    var targetAyahToScroll by remember { mutableIntStateOf(1) }
    var scrollJumpNonce by remember { mutableIntStateOf(0) }
    var isContinuousTextMode by remember { mutableStateOf(savedReadingPrefs.isContinuousTextMode) } // true: الشكل المتلاصق (مصحف المدينة), false: وضع التعلم (آيات متفرقة)
    var isPageByPageMushafMode by remember { mutableStateOf(savedReadingPrefs.isPageByPageMushafMode) }
    var isWaqfHighlightEnabled by remember { mutableStateOf(savedReadingPrefs.isWaqfHighlightEnabled) }
    var isHifzMaskEnabled by remember { mutableStateOf(savedReadingPrefs.isHifzMaskEnabled) }
    var revealedHifzAyahs by remember(selectedSurah?.id, isHifzMaskEnabled) { mutableStateOf<Set<Int>>(emptySet()) }
    var activeMushafPageInSurah by remember { mutableIntStateOf(1) }
    var tappedAyahNumber by remember { mutableStateOf<Int?>(null) }
    var showTasksSideSheet by remember { mutableStateOf(false) }
    var showFontControls by remember { mutableStateOf(false) }
    var showSurahReciterDialog by remember { mutableStateOf(false) }
    var showDownloadProgressDialog by remember { mutableStateOf(false) }
    var downloadDialogTitle by remember { mutableStateOf("") }
    var isReadingFocusMode by remember { mutableStateOf(false) }
    var isAudioPlayerExpanded by remember { mutableStateOf(false) }
    var showAudioMiniBar by remember { mutableStateOf(false) }
    var showQuickComfortBar by remember { mutableStateOf(false) }
    var showGlobalQuranSearch by remember { mutableStateOf(false) }
    var globalSearchInitialQuery by remember { mutableStateOf("") }

    // Hide main app bottom navigation bar automatically while reading a Surah
    LaunchedEffect(selectedSurah != null) {
        onToggleFullScreen(selectedSurah != null)
    }
    DisposableEffect(Unit) {
        onDispose {
            onToggleFullScreen(false)
        }
    }

    // Advanced Quran Features
    var inSurahSearchQuery by remember { mutableStateOf("") }
    var showInSurahSearch by remember { mutableStateOf(false) }
    var showJumpToAyahDialog by remember { mutableStateOf(false) }
    var showSajdahDuaDialog by remember { mutableStateOf<QuranSajdahInfo?>(null) }
    var showDuaKhatmDialog by remember { mutableStateOf(false) }
    var showTafseerPageModal by remember { mutableStateOf<Int?>(null) }
    var showTafseerFocusAyah by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var shareAyahCardTriple by remember { mutableStateOf<Triple<String, String, String>?>(null) }
    var hasAutoOpenedLastRead by remember { mutableStateOf(false) }

    val currentReciterId by QuranSurahAudioManager.currentReciterId.collectAsState(initial = "afasy")
    val currentPlayingSurahId by QuranSurahAudioManager.currentSurahId.collectAsState()
    val currentAyahNumber by QuranSurahAudioManager.currentAyahNumber.collectAsState()
    val isSurahAudioPlaying by QuranSurahAudioManager.isPlaying.collectAsState()
    val isSurahAudioLoading by QuranSurahAudioManager.isLoading.collectAsState()
    val repeatMode by QuranSurahAudioManager.repeatMode.collectAsState()
    val surahPlaybackSpeed by QuranSurahAudioManager.playbackSpeed.collectAsState()
    val surahAyahRepeatCount by QuranSurahAudioManager.ayahRepeatCount.collectAsState()
    val surahCurrentAyahRepeatIter by QuranSurahAudioManager.currentAyahRepeatIteration.collectAsState()
    val surahSleepTimerRemainingSec by QuranSurahAudioManager.sleepTimerRemainingSeconds.collectAsState()
    val fullQuranProgress by QuranSurahAudioManager.fullQuranDownloadProgress.collectAsState()

    val activeReciter = remember(currentReciterId) {
        QuranRecitersDatabase.RECITERS.find { it.id == currentReciterId } ?: QuranRecitersDatabase.RECITERS.first()
    }

    // Restore last audio reciter and auto-jump to requested or last read Surah & Ayah on initial entry
    LaunchedEffect(Unit) {
        QuranSurahAudioManager.restoreLastAudioState(context)
        if (!hasAutoOpenedLastRead && selectedSurahMeta == null && initialSubTab == 0) {
            hasAutoOpenedLastRead = true
            if (targetSurahId != null) {
                val meta = MushafDatabase.SURAHS.find { it.id == targetSurahId }
                if (meta != null) {
                    targetAyahToScroll = (targetAyahNumber ?: 1).coerceAtLeast(1)
                    selectedSurahMeta = meta
                }
            } else {
                val savedRead = bookmarkRepository.getLastReadPosition()
                if (savedRead != null) {
                    val meta = MushafDatabase.SURAHS.find { it.id == savedRead.surahId }
                    if (meta != null) {
                        val savedAyah = savedRead.ayahNumber.coerceAtLeast(1)
                        targetAyahToScroll = savedAyah
                        selectedSurahMeta = meta
                        if (savedAyah > 1) {
                            Toast.makeText(
                                context,
                                if (isArabic) {
                                    "متابعة من سورة ${meta.nameAr} • آية ${QuranOfflineRepository.toArabicDigits(savedAyah)}"
                                } else {
                                    "Resumed at ${meta.nameEn} • Ayah $savedAyah"
                                },
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(selectedSurahMeta) {
        val meta = selectedSurahMeta
        if (meta != null) {
            isLoadingSurah = true
            tappedAyahNumber = null
            val loadedSurah = QuranOfflineRepository.getSurah(context, meta.id)
            val metas = QuranOfflineRepository.getSurahAyahMetas(context, meta.id)
            surahAyahMetas = metas
            selectedSurah = loadedSurah
            val initialPage = metas.firstOrNull { it.ayahNumber == targetAyahToScroll }?.page
                ?: MushafDatabase.getSurahPageRange(meta.id).first
            activeMushafPageInSurah = initialPage
            isLoadingSurah = false
            // Save initial position when opening a Surah if no higher Ayah was targeted
            if (loadedSurah != null && targetAyahToScroll <= 1) {
                val (startPg, _) = MushafDatabase.getSurahPageRange(meta.id)
                bookmarkRepository.saveLastReadPosition(
                    surahId = meta.id,
                    surahName = meta.nameAr,
                    ayahNumber = 1,
                    ayahText = loadedSurah.verses.firstOrNull() ?: "",
                    pageNumber = startPg
                )
            }
            if (isSurahAudioPlaying && loadedSurah != null && currentPlayingSurahId != meta.id) {
                QuranSurahAudioManager.playAyah(
                    context = context,
                    surahId = meta.id,
                    surahName = meta.nameAr,
                    ayahNumber = 1,
                    totalAyahs = loadedSurah.verses.size,
                    reciterId = activeReciter.id,
                    reciterName = if (isArabic) activeReciter.nameAr else activeReciter.nameEn
                )
            }
        }
    }

    BackHandler(enabled = true) {
        when {
            showGlobalQuranSearch -> showGlobalQuranSearch = false
            showTasksSideSheet -> showTasksSideSheet = false
            showInSurahSearch -> showInSurahSearch = false
            isReadingFocusMode && (selectedSurah != null || selectedSurahMeta != null) -> isReadingFocusMode = false
            selectedSurah != null || selectedSurahMeta != null -> {
                isReadingFocusMode = false
                selectedSurah = null
                selectedSurahMeta = null
            }
            mainSubTab != 0 -> mainSubTab = 0
            else -> onBack()
        }
    }

    val isDark = selectedReadingTheme == "dark"
    val screenBg = when (selectedReadingTheme) {
        "sepia" -> Color(0xFFFBF4E6)
        "cream" -> Color(0xFFF7F5EE)
        "light" -> Color(0xFFFAFAFA)
        else -> Color(0xFF0C1410)
    }
    val textPrimaryColor = when (selectedReadingTheme) {
        "sepia" -> Color(0xFF2C2416)
        "cream" -> Color(0xFF1E2822)
        "light" -> Color(0xFF0F1E17)
        else -> Color(0xFFFFFFFF)
    }
    val cardSurfaceColor = when (selectedReadingTheme) {
        "sepia" -> Color(0xFFF5EBD7)
        "cream" -> Color(0xFFFFFFFF)
        "light" -> Color(0xFFFFFFFF)
        else -> Color(0xFF14241C)
    }
    val cardBorderColor = when (selectedReadingTheme) {
        "sepia" -> Color(0xFFD8C7A5)
        "cream" -> Color(0xFFE2DDD1)
        "light" -> GoldAccent.copy(alpha = 0.45f)
        else -> Color(0xFF244433)
    }
    val ayahHighlightBg = when (selectedReadingTheme) {
        "sepia" -> Color(0xFFEFE2C5)
        "cream" -> Color(0xFFEBF0E9)
        "light" -> Color(0xFFEAF5EE)
        else -> Color(0xFF1B382A)
    }
    val ayahGoldColor = when (selectedReadingTheme) {
        "sepia" -> Color(0xFF9A7B38)
        "cream" -> Color(0xFFB58A28)
        "light" -> Color(0xFFB8860B)
        else -> Color(0xFFF1D16B)
    }
    val activeFontFamily = when (selectedQuranFont) {
        "uthmani" -> UthmaniFontFamily
        "amiri_quran" -> AmiriQuranFontFamily
        "scheherazade" -> ScheherazadeFontFamily
        "noto_naskh" -> NotoNaskhFontFamily
        "lateef" -> LateefFontFamily
        else -> AmiriFontFamily
    }
    val useCenteredMushafFrame = remember(selectedSurah?.id) {
        val s = selectedSurah
        s != null && (s.id == 1 || s.verses.size <= 6 || s.verses.sumOf { it.length } < 380)
    }
    val effectiveContinuousLineHeightSp = QuranOfflineRepository.computeMushafLineHeightSp(
        fontSizeSp = fontSize,
        spacingMultiplier = lineSpacingMultiplier,
        fontKey = selectedQuranFont
    )

    val updateQuranFontSize: (Float) -> Unit = { requestedSize ->
        val clamped = QuranOfflineRepository.clampQuranFontSize(requestedSize)
        fontSize = clamped
        val updated = settings.copy(quranFontSize = clamped)
        onUpdateSettings(updated)
        settingsDataStore.saveSettings(updated)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        androidx.compose.material3.Scaffold(
            topBar = {
                val isReadingActiveSurah = selectedSurah != null
                val showTopChrome = !(isReadingActiveSurah && isReadingFocusMode)
                val headerContainerColor = when {
                    isReadingActiveSurah -> cardSurfaceColor
                    isNightReadingMode -> Color(0xFF0C1310)
                    else -> MaterialTheme.colorScheme.primary
                }
                val headerTitleColor = if (isReadingActiveSurah) textPrimaryColor else Color.White
                val headerSubtitleColor = if (isReadingActiveSurah) ayahGoldColor else GoldAccentLight

                AnimatedVisibility(
                    visible = showTopChrome,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(headerContainerColor)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Leading Row: Back button and Screen/Surah Title
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                IconButton(
                                    onClick = {
                                        if (selectedSurah != null || selectedSurahMeta != null) {
                                            isReadingFocusMode = false
                                            showAudioMiniBar = false
                                            showQuickComfortBar = false
                                            selectedSurah = null
                                            selectedSurahMeta = null
                                        } else if (mainSubTab != 0) {
                                            mainSubTab = 0
                                        } else {
                                            onBack()
                                        }
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = headerTitleColor
                                    )
                                }

                                Spacer(modifier = Modifier.width(2.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    val cleanSelectedSurahTitle = selectedSurah?.let { s ->
                                        val cleanBase = MushafDatabase.SURAHS.find { it.id == s.id }?.nameAr
                                            ?: s.nameAr.removePrefix("سورة").removePrefix("سُورَةُ").replace("ٱ", "ا").trim()
                                        if (isArabic) "سورة $cleanBase" else s.nameEn
                                    }
                                    Text(
                                        text = if (mainSubTab == 2 && selectedSurah == null) {
                                            if (isArabic) "العلامات المرجعية" else "Bookmarks"
                                        } else {
                                            cleanSelectedSurahTitle
                                                ?: selectedSurahMeta?.let { if (isArabic) "سورة ${it.nameAr}" else it.nameEn }
                                                ?: if (isArabic) "القرآن بالرسم العثماني" else "Quran Uthmani"
                                        },
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = headerTitleColor,
                                            fontSize = 16.sp
                                        ),
                                        maxLines = 1
                                    )
                                    selectedSurah?.let { s ->
                                        val juzNum = surahAyahMetas.firstOrNull { it.page == activeMushafPageInSurah }?.juz
                                            ?: QuranMetadataHelper.getJuzForSurah(s.id)
                                        Text(
                                            text = if (isArabic) {
                                                "${s.typeAr} • ${QuranOfflineRepository.toArabicDigits(s.verses.size)} آية • الجزء ${QuranOfflineRepository.toArabicDigits(juzNum)} • ص ${QuranOfflineRepository.toArabicDigits(activeMushafPageInSurah)}"
                                            } else {
                                                "${s.typeEn} • ${s.verses.size}v • Juz $juzNum • p.$activeMushafPageInSurah"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = headerSubtitleColor,
                                                fontSize = 11.sp
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            // Calm Trailing Row: Audio toggle + Focus mode + Tools drawer
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                if (selectedSurah != null) {
                                    val isAudioVisibleOrPlaying = showAudioMiniBar ||
                                        ((isSurahAudioPlaying || isSurahAudioLoading) && currentPlayingSurahId == selectedSurah?.id)
                                    IconButton(
                                        onClick = { showAudioMiniBar = !showAudioMiniBar },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("quran_toggle_audio_bar_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Headphones,
                                            contentDescription = if (isArabic) "التلاوة الصوتية" else "Audio Recitation",
                                            tint = if (isAudioVisibleOrPlaying) ayahGoldColor else headerTitleColor.copy(alpha = 0.72f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = { isReadingFocusMode = true },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("quran_enter_focus_mode_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Fullscreen,
                                            contentDescription = if (isArabic) "وضع التركيز" else "Focus Mode",
                                            tint = headerTitleColor.copy(alpha = 0.72f),
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                } else {
                                    IconButton(
                                        onClick = {
                                            globalSearchInitialQuery = surahSearchQuery.trim()
                                            showGlobalQuranSearch = true
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("quran_global_search_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = if (isArabic) "بحث في القرآن كله" else "Search Full Quran",
                                            tint = GoldAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = { mainSubTab = if (mainSubTab == 2) 0 else 2 },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            if (mainSubTab == 2 || bookmarks.isNotEmpty()) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                            contentDescription = "Bookmarks",
                                            tint = GoldAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Surface(
                                    onClick = { showTasksSideSheet = true },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isReadingActiveSurah) {
                                        ayahGoldColor.copy(alpha = 0.13f)
                                    } else {
                                        GoldAccent.copy(alpha = 0.22f)
                                    },
                                    border = BorderStroke(
                                        0.8.dp,
                                        if (isReadingActiveSurah) ayahGoldColor.copy(alpha = 0.45f) else GoldAccent
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("quran_open_tools_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Tune,
                                            contentDescription = if (isArabic) "الأدوات" else "Tools",
                                            tint = if (isReadingActiveSurah) ayahGoldColor else GoldAccentLight,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isArabic) "الأدوات" else "Tools",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = headerTitleColor,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                        if (isReadingActiveSurah) {
                            HorizontalDivider(
                                thickness = 0.7.dp,
                                color = cardBorderColor.copy(alpha = 0.65f)
                            )
                        }
                    }
                }
            },
        containerColor = screenBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val currentSelectedSurah = selectedSurah
            if (isLoadingSurah) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = GoldAccent)
                }
            } else if (currentSelectedSurah == null) {
                // CLEAN SURAH INDEX VIEW (3 crisp tabs)
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        TabRow(
                            selectedTabIndex = mainSubTab.coerceIn(0, 2),
                            containerColor = if (isDark) Color(0xFF0C1E34) else Color(0xFFEEF5FA),
                            modifier = Modifier.clip(RoundedCornerShape(14.dp)),
                            divider = {},
                            indicator = { tabPositions ->
                                TabRowDefaults.SecondaryIndicator(
                                    Modifier.tabIndicatorOffset(tabPositions[mainSubTab.coerceIn(0, 2)]),
                                    color = GoldAccent,
                                    height = 3.dp
                                )
                            }
                        ) {
                            val tabs = listOf(
                                if (isArabic) "السور (١١٤)" else "Surahs (114)",
                                if (isArabic) "الأجزاء (٣٠)" else "Ajzaa (30)",
                                if (isArabic) "المحفوظات" else "Bookmarks"
                            )
                            tabs.forEachIndexed { index, title ->
                                Tab(
                                    selected = mainSubTab == index,
                                    onClick = { mainSubTab = index },
                                    text = {
                                        Text(
                                            text = title,
                                            fontWeight = if (mainSubTab == index) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 12.5.sp,
                                            maxLines = 1,
                                            color = if (mainSubTab == index) (if (isDark) GoldAccentLight else Color(0xFF0E3A5C)) else (if (isDark) Color(0xFFA7BCD0) else Color(0xFF4A637A))
                                        )
                                    }
                                )
                            }
                        }
                    }

                    when (mainSubTab) {
                        0 -> {
                            val allSurahs = remember { MushafDatabase.SURAHS }
                            val filteredSurahs = remember(surahSearchQuery, surahFilterMode, allSurahs) {
                                allSurahs.filter { surah ->
                                    val matchesSearch = if (surahSearchQuery.isBlank()) true else {
                                        surah.nameAr.contains(surahSearchQuery) ||
                                        surah.nameEn.contains(surahSearchQuery, ignoreCase = true) ||
                                        surah.id.toString() == surahSearchQuery.trim()
                                    }
                                    val matchesFilter = when (surahFilterMode) {
                                        "meccan" -> !QuranMetadataHelper.isMedinan(surah.id)
                                        "medinan" -> QuranMetadataHelper.isMedinan(surah.id)
                                        "virtue" -> QuranMetadataHelper.VIRTUE_SURAHS_IDS.contains(surah.id)
                                        else -> true
                                    }
                                    matchesSearch && matchesFilter
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp)
                            ) {
                                // Slim single-line Resume Reading strip
                                lastReadPosition?.let { lastRead ->
                                    Surface(
                                        onClick = {
                                            val meta = MushafDatabase.SURAHS.find { it.id == lastRead.surahId }
                                            if (meta != null) {
                                                targetAyahToScroll = lastRead.ayahNumber
                                                selectedSurahMeta = meta
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFF081C32),
                                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("📖", fontSize = 14.sp)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = if (isArabic) {
                                                        "متابعة: سورة ${lastRead.surahName} • آية ﴿${QuranOfflineRepository.toArabicDigits(lastRead.ayahNumber)}﴾"
                                                    } else {
                                                        "Resume: ${lastRead.surahName} • Ayah ${lastRead.ayahNumber}"
                                                    },
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontFamily = activeFontFamily,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp
                                                    ),
                                                    maxLines = 1
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = GoldAccent
                                            ) {
                                                Text(
                                                    text = if (isArabic) "متابعة" else "Resume",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = Color(0xFF051324),
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                // Compact Search Bar (Full Quran pre-download moved cleanly to Tools drawer)
                                OutlinedTextField(
                                    value = surahSearchQuery,
                                    onValueChange = { surahSearchQuery = it },
                                    placeholder = {
                                        Text(
                                            text = if (isArabic) "ابحث عن السورة (اسم أو رقم)..." else "Search Surah name or number...",
                                            color = if (isDark) Color(0xFF8DA5BD) else Color.Gray
                                        )
                                    },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = GoldAccent) },
                                    trailingIcon = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(end = 6.dp)
                                        ) {
                                            if (surahSearchQuery.isNotEmpty()) {
                                                IconButton(onClick = { surahSearchQuery = "" }) {
                                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = if (isDark) Color.LightGray else Color.Gray)
                                                }
                                            }
                                            com.example.ui.components.ArabicVoiceSearchMicButton(
                                                isArabic = isArabic,
                                                promptAr = "انطق اسم السورة الكريمة (مثل: الكهف، البقرة، الملك)...",
                                                promptEn = "Speak Surah name...",
                                                testTag = "quran_surah_voice_search_mic_btn",
                                                onResult = { spoken ->
                                                    surahSearchQuery = spoken.replace("سورة", "").replace("سوره", "").trim().ifBlank { spoken }
                                                }
                                            )
                                        }
                                    },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = if (isDark) Color.White else Color.Black,
                                        unfocusedTextColor = if (isDark) Color.White else Color.Black,
                                        focusedBorderColor = GoldAccent,
                                        unfocusedBorderColor = if (isDark) Color(0xFF1B3A5C) else Color(0xFFCBD5E1),
                                        focusedContainerColor = if (isDark) Color(0xFF0C1E34) else Color(0xFFF8FAFC),
                                        unfocusedContainerColor = if (isDark) Color(0xFF0C1E34) else Color(0xFFF8FAFC)
                                    ),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp)
                                )

                                if (surahSearchQuery.trim().length >= 2) {
                                    Surface(
                                        onClick = {
                                            globalSearchInitialQuery = surahSearchQuery.trim()
                                            showGlobalQuranSearch = true
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = GoldAccent.copy(alpha = 0.16f),
                                        border = BorderStroke(0.9.dp, GoldAccent.copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 6.dp)
                                            .minimumInteractiveComponentSize()
                                            .testTag("quran_index_global_search_chip")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Search,
                                                contentDescription = null,
                                                tint = if (isDark) GoldAccentLight else Color(0xFF8C6D15),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isArabic) {
                                                    "البحث في آيات القرآن كله عن «${surahSearchQuery.trim()}»"
                                                } else {
                                                    "Search all 6,236 Quran verses for \"${surahSearchQuery.trim()}\""
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
                                            )
                                        }
                                    }
                                }

                                // Category Filter Chips: الكل / مكية / مدنية / سور الفضائل
                                val filterOptions = listOf(
                                    Pair("all", if (isArabic) "الكل (١١٤)" else "All (114)"),
                                    Pair("meccan", if (isArabic) "مكية 🕋" else "Meccan 🕋"),
                                    Pair("medinan", if (isArabic) "مدنية 🕌" else "Medinan 🕌"),
                                    Pair("virtue", if (isArabic) "سور الفضائل ✨" else "Virtue Surahs ✨")
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    filterOptions.forEach { (mode, label) ->
                                        val isSelected = surahFilterMode == mode
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSelected) GoldAccent else (if (isDark) Color(0xFF0C1E34) else Color(0xFFE6F1F8)),
                                            border = BorderStroke(1.dp, if (isSelected) GoldAccent else Color.Transparent),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { surahFilterMode = mode }
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) Color(0xFF051324) else (if (isDark) Color.White else Color(0xFF2C3E50)),
                                                    fontSize = 11.sp
                                                ),
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }

                                LazyColumn(
                                    state = surahListState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    contentPadding = PaddingValues(bottom = 20.dp)
                                ) {
                                    items(filteredSurahs) { surahMeta ->
                                        val isDownloaded = QuranSurahAudioManager.isSurahDownloaded(context, activeReciter.id, surahMeta.id)
                                        val isMedinan = QuranMetadataHelper.isMedinan(surahMeta.id)
                                        val juzNumber = QuranMetadataHelper.getJuzForSurah(surahMeta.id)
                                        Card(
                                            onClick = {
                                                targetAyahToScroll = 1
                                                selectedSurahMeta = surahMeta
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            colors = CardDefaults.cardColors(containerColor = cardSurfaceColor),
                                            border = BorderStroke(1.dp, cardBorderColor),
                                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(40.dp)
                                                            .clip(CircleShape)
                                                            .background(if (isDark) Color(0xFF103F5B) else GoldAccent.copy(alpha = 0.15f))
                                                            .border(1.2.dp, if (isDark) GoldAccentLight else GoldAccent, CircleShape),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = QuranOfflineRepository.toArabicDigits(surahMeta.id),
                                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C)
                                                            )
                                                        )
                                                    }

                                                    Spacer(modifier = Modifier.width(14.dp))

                                                    Column {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text(
                                                                text = if (isArabic) surahMeta.nameAr else surahMeta.nameEn,
                                                                style = MaterialTheme.typography.titleMedium.copy(
                                                                    fontFamily = activeFontFamily,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = 20.sp,
                                                                    color = if (isDark) Color.White else Color(0xFF0A1D33)
                                                                )
                                                            )
                                                            if (isDownloaded) {
                                                                Spacer(modifier = Modifier.width(6.dp))
                                                                Icon(
                                                                    imageVector = Icons.Default.CheckCircle,
                                                                    contentDescription = "Downloaded",
                                                                    tint = Color(0xFF10B981),
                                                                    modifier = Modifier.size(14.dp)
                                                                )
                                                            }
                                                        }
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Surface(
                                                                shape = RoundedCornerShape(6.dp),
                                                                color = if (isMedinan) Color(0xFF10B981).copy(alpha = 0.18f) else GoldAccent.copy(alpha = 0.18f)
                                                            ) {
                                                                Text(
                                                                    text = if (isMedinan) "مدنية 🕌" else "مكية 🕋",
                                                                    fontSize = 10.5.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = if (isMedinan) Color(0xFF34D399) else GoldAccentLight,
                                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                                )
                                                            }
                                                            Text(
                                                                text = "الجزء $juzNumber • ص ${surahMeta.page}",
                                                                style = MaterialTheme.typography.labelSmall.copy(
                                                                    color = if (isDark) Color(0xFFA7BCD0) else Color(0xFF4A637A),
                                                                    fontSize = 11.5.sp,
                                                                    fontWeight = FontWeight.Medium
                                                                )
                                                            )
                                                        }
                                                    }
                                                }

                                                Icon(
                                                    imageVector = Icons.Default.ChevronLeft,
                                                    contentDescription = "Open",
                                                    tint = if (isDark) GoldAccentLight else Color(0xFF4A637A)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        1 -> {
                            // AJZAA (30 JUZ) VIEW
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(top = 4.dp, bottom = 20.dp)
                            ) {
                                items(QuranMetadataHelper.JUZ_LIST) { juz ->
                                    Card(
                                        onClick = {
                                            val surahMeta = MushafDatabase.SURAHS.find { it.id == juz.startSurahId }
                                            if (surahMeta != null) {
                                                targetAyahToScroll = juz.startAyahNumber
                                                selectedSurahMeta = surahMeta
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = cardSurfaceColor),
                                        border = BorderStroke(1.dp, cardBorderColor),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(42.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isDark) Color(0xFF103F5B) else GoldAccent.copy(alpha = 0.15f))
                                                        .border(1.2.dp, GoldAccent, CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = QuranOfflineRepository.toArabicDigits(juz.juzNumber),
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C)
                                                        )
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(14.dp))
                                                Column {
                                                    Text(
                                                        text = juz.nameAr,
                                                        style = MaterialTheme.typography.titleMedium.copy(
                                                            fontFamily = activeFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 17.5.sp,
                                                            color = if (isDark) Color.White else Color(0xFF0A1D33)
                                                        )
                                                    )
                                                    Text(
                                                        text = "يبدأ من: سورة ${juz.startSurahName} (آية ${QuranOfflineRepository.toArabicDigits(juz.startAyahNumber)}) • ص ${juz.startPage}",
                                                        style = MaterialTheme.typography.bodySmall.copy(
                                                            color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                                            fontSize = 11.5.sp
                                                        )
                                                    )
                                                }
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = GoldAccent.copy(alpha = 0.2f),
                                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
                                            ) {
                                                Text(
                                                    text = "قراءة 📖",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C),
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                item {
                                    // Subtle Dua Khatm Al-Quran Banner at the end of Ajzaa
                                    Card(
                                        onClick = { showDuaKhatmDialog = true },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFF081C32)),
                                        border = BorderStroke(1.dp, GoldAccent),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("🤲", fontSize = 20.sp)
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = if (isArabic) "دعاء ختم القرآن الكريم المبارك" else "Dua Khatm Al-Quran",
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontFamily = activeFontFamily,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                )
                                            }
                                            Text("◀", color = GoldAccentLight, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                        else -> {
                            // BOOKMARKS VIEW
                            MyBookmarksScreen(
                                repository = bookmarkRepository,
                                isArabic = isArabic,
                                onNavigateToAyah = { surahId, ayahNumber ->
                                    val surahMeta = MushafDatabase.SURAHS.find { it.id == surahId }
                                    if (surahMeta != null) {
                                        targetAyahToScroll = ayahNumber
                                        selectedSurahMeta = surahMeta
                                    } else {
                                        Toast.makeText(
                                            context,
                                            if (isArabic) "السورة غير متوفرة" else "Surah not available",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                onBack = {
                                    mainSubTab = 0
                                }
                            )
                        }
                    }
                }
            } else {
                // CONTINUOUS UTHMANI SCRIPT SURAH READING VIEW WITH AYAH-LEVEL HIGHLIGHTING & AUDIO
                val activeSurah = currentSelectedSurah
                val isBismillahNeeded = QuranOfflineRepository.shouldShowBasmalahHeader(activeSurah.id)
                val learningListState = rememberLazyListState()
                val continuousListState = rememberLazyListState()
                val activeListState = if (isContinuousTextMode) continuousListState else learningListState
                var continuousAyahYOffsets by remember(activeSurah.id) { mutableStateOf<Map<Int, Int>>(emptyMap()) }

                // Initial scroll to target ayah if navigated from bookmark, search, or resume reading
                var hasCompletedInitialScroll by remember(activeSurah.id, targetAyahToScroll, isContinuousTextMode, scrollJumpNonce) {
                    mutableStateOf(false)
                }
                LaunchedEffect(activeSurah.id, targetAyahToScroll, isContinuousTextMode, continuousAyahYOffsets, scrollJumpNonce) {
                    if (hasCompletedInitialScroll) return@LaunchedEffect
                    if (isContinuousTextMode) {
                        val activeAyah = if (currentPlayingSurahId == activeSurah.id && currentAyahNumber >= 1) {
                            currentAyahNumber
                        } else {
                            targetAyahToScroll
                        }
                        if (activeAyah <= 2) {
                            continuousListState.scrollToItem(0, 0)
                            hasCompletedInitialScroll = true
                        } else {
                            val yOffset = continuousAyahYOffsets[activeAyah]
                            if (yOffset != null) {
                                val continuousCardIdx = if (isBismillahNeeded) 2 else 1
                                continuousListState.scrollToItem(
                                    index = continuousCardIdx,
                                    scrollOffset = (yOffset - 120).coerceAtLeast(0)
                                )
                                hasCompletedInitialScroll = true
                            }
                        }
                    } else if (targetAyahToScroll > 1) {
                        delay(120)
                        val headerOffset = if (isBismillahNeeded) 3 else 2
                        val safeIndex = (targetAyahToScroll - 1 + headerOffset).coerceIn(0, activeSurah.verses.size + headerOffset)
                        learningListState.animateScrollToItem(safeIndex)
                        hasCompletedInitialScroll = true
                    } else if (!isContinuousTextMode && currentPlayingSurahId == activeSurah.id && currentAyahNumber > 1) {
                        delay(120)
                        val headerOffset = if (isBismillahNeeded) 3 else 2
                        val safeIndex = (currentAyahNumber - 1 + headerOffset).coerceIn(0, activeSurah.verses.size + headerOffset - 1)
                        learningListState.animateScrollToItem(safeIndex)
                        hasCompletedInitialScroll = true
                    } else {
                        if (!isContinuousTextMode) {
                            learningListState.scrollToItem(0, 0)
                        }
                        hasCompletedInitialScroll = true
                    }
                }

                // Follow audio reciter automatically when finishing a Surah and advancing to the next Surah
                var lastObservedPlayingSurahId by remember { mutableIntStateOf(currentPlayingSurahId) }
                LaunchedEffect(currentPlayingSurahId, isSurahAudioPlaying, isSurahAudioLoading) {
                    val prevId = lastObservedPlayingSurahId
                    lastObservedPlayingSurahId = currentPlayingSurahId
                    if (prevId != currentPlayingSurahId &&
                        (isSurahAudioPlaying || isSurahAudioLoading) &&
                        currentPlayingSurahId in 1..114 &&
                        currentPlayingSurahId != activeSurah.id
                    ) {
                        val nextMeta = MushafDatabase.SURAHS.find { it.id == currentPlayingSurahId }
                        if (nextMeta != null) {
                            targetAyahToScroll = 1
                            selectedSurahMeta = nextMeta
                        }
                    }
                }

                // Automatically save reading position as user scrolls through verses in Learning Mode
                LaunchedEffect(learningListState.firstVisibleItemIndex, isContinuousTextMode) {
                    if (!isContinuousTextMode && learningListState.firstVisibleItemIndex > 0) {
                        val headerOffset = if (isBismillahNeeded) 3 else 2
                        val visibleIdx = learningListState.firstVisibleItemIndex
                        val currentVisibleAyah = if (visibleIdx >= headerOffset) {
                            (visibleIdx - headerOffset + 1).coerceIn(1, activeSurah.verses.size)
                        } else {
                            1
                        }
                        val vText = activeSurah.verses.getOrElse(currentVisibleAyah - 1) { "" }
                        val (startPg, endPg) = MushafDatabase.getSurahPageRange(activeSurah.id)
                        val totalAyahs = activeSurah.verses.size.coerceAtLeast(1)
                        val estimatedPage = (startPg + ((currentVisibleAyah - 1) * (endPg - startPg) / totalAyahs)).coerceIn(startPg, endPg)
                        bookmarkRepository.saveLastReadPosition(
                            surahId = activeSurah.id,
                            surahName = activeSurah.nameAr,
                            ayahNumber = currentVisibleAyah,
                            ayahText = vText,
                            pageNumber = estimatedPage,
                            syncKhatmah = true
                        )
                    }
                }

                // Automatic scroll & page sync & save as reciter advances
                LaunchedEffect(currentAyahNumber, currentPlayingSurahId, isAutoScrollEnabled, isContinuousTextMode, isPageByPageMushafMode, continuousAyahYOffsets) {
                    if (currentPlayingSurahId == activeSurah.id && currentAyahNumber >= 1) {
                        val vText = activeSurah.verses.getOrElse(currentAyahNumber - 1) { "" }
                        val exactPage = surahAyahMetas.firstOrNull { it.ayahNumber == currentAyahNumber }?.page
                            ?: run {
                                val (startPg, endPg) = MushafDatabase.getSurahPageRange(activeSurah.id)
                                val totalAyahs = activeSurah.verses.size.coerceAtLeast(1)
                                (startPg + ((currentAyahNumber - 1) * (endPg - startPg) / totalAyahs)).coerceIn(startPg, endPg)
                            }
                        bookmarkRepository.saveLastReadPosition(
                            surahId = activeSurah.id,
                            surahName = activeSurah.nameAr,
                            ayahNumber = currentAyahNumber,
                            ayahText = vText,
                            pageNumber = exactPage
                        )
                        if (isAutoScrollEnabled) {
                            if (isContinuousTextMode && isPageByPageMushafMode) {
                                activeMushafPageInSurah = exactPage
                            } else if (!isContinuousTextMode) {
                                val headerOffset = if (isBismillahNeeded) 3 else 2
                                val targetIndex = (currentAyahNumber - 1 + headerOffset).coerceIn(0, activeSurah.verses.size + headerOffset - 1)
                                learningListState.animateScrollToItem(targetIndex)
                            } else {
                                if (currentAyahNumber <= 2) {
                                    continuousListState.animateScrollToItem(0, 0)
                                } else {
                                    val continuousCardIdx = if (isBismillahNeeded) 2 else 1
                                    val yOffset = continuousAyahYOffsets[currentAyahNumber]
                                    if (yOffset != null) {
                                        continuousListState.animateScrollToItem(
                                            index = continuousCardIdx,
                                            scrollOffset = (yOffset - 120).coerceAtLeast(0)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Dynamic page, Juz, Hizb, and quick reading mark state computed from scroll / active page / audio
                val surahPages = remember(activeSurah.id, surahAyahMetas) {
                    surahAyahMetas.map { it.page }.distinct().sorted()
                }
                val effectiveMushafPage = if (activeMushafPageInSurah in surahPages) {
                    activeMushafPageInSurah
                } else {
                    surahPages.firstOrNull() ?: MushafDatabase.getSurahPageRange(activeSurah.id).first
                }
                val currentVisibleScrollAyah by remember(
                    continuousAyahYOffsets,
                    continuousListState,
                    isPageByPageMushafMode,
                    effectiveMushafPage,
                    surahAyahMetas
                ) {
                    derivedStateOf {
                        if (isPageByPageMushafMode && surahAyahMetas.isNotEmpty()) {
                            surahAyahMetas.firstOrNull { it.page == effectiveMushafPage }?.ayahNumber ?: 1
                        } else if (continuousAyahYOffsets.isEmpty()) {
                            1
                        } else {
                            val scrollTop = if (continuousListState.firstVisibleItemIndex == 0) 0 else continuousListState.firstVisibleItemScrollOffset + 100
                            continuousAyahYOffsets.entries
                                .filter { it.value <= scrollTop }
                                .maxByOrNull { it.value }?.key
                                ?: continuousAyahYOffsets.keys.minOrNull()
                                ?: 1
                        }
                    }
                }
                val activeHeaderAyahNumber = tappedAyahNumber
                    ?: (if (currentPlayingSurahId == activeSurah.id && currentAyahNumber >= 1) currentAyahNumber else null)
                    ?: currentVisibleScrollAyah
                val activeHeaderMeta = remember(surahAyahMetas, activeHeaderAyahNumber) {
                    surahAyahMetas.firstOrNull { it.ayahNumber == activeHeaderAyahNumber }
                        ?: surahAyahMetas.firstOrNull()
                }
                LaunchedEffect(activeHeaderMeta?.page, isPageByPageMushafMode) {
                    val livePage = activeHeaderMeta?.page
                    if (!isPageByPageMushafMode && livePage != null && livePage != activeMushafPageInSurah) {
                        activeMushafPageInSurah = livePage
                    }
                }

                // Debounced auto-save while scrolling or flipping pages in Continuous Mushaf Mode
                LaunchedEffect(
                    activeSurah.id,
                    isContinuousTextMode,
                    isPageByPageMushafMode,
                    currentVisibleScrollAyah,
                    effectiveMushafPage,
                    hasCompletedInitialScroll
                ) {
                    if (!isContinuousTextMode || !hasCompletedInitialScroll) return@LaunchedEffect
                    if (currentPlayingSurahId == activeSurah.id && (isSurahAudioPlaying || isSurahAudioLoading)) return@LaunchedEffect
                    val ayahToSave = currentVisibleScrollAyah.coerceIn(1, activeSurah.verses.size.coerceAtLeast(1))
                    delay(450)
                    val vText = activeSurah.verses.getOrElse(ayahToSave - 1) { "" }
                    val resolvedPage = surahAyahMetas.firstOrNull { it.ayahNumber == ayahToSave }?.page
                        ?: effectiveMushafPage
                    bookmarkRepository.saveLastReadPosition(
                        surahId = activeSurah.id,
                        surahName = activeSurah.nameAr,
                        ayahNumber = ayahToSave,
                        ayahText = vText,
                        pageNumber = resolvedPage,
                        syncKhatmah = true
                    )
                }

                // Flush latest visible verse immediately when exiting the Surah or switching Surahs
                val latestAutoSaveAyah by rememberUpdatedState(
                    if (isContinuousTextMode) {
                        currentVisibleScrollAyah
                    } else {
                        val headerOffset = if (isBismillahNeeded) 3 else 2
                        val visibleIdx = learningListState.firstVisibleItemIndex
                        if (visibleIdx >= headerOffset) {
                            (visibleIdx - headerOffset + 1).coerceIn(1, activeSurah.verses.size.coerceAtLeast(1))
                        } else {
                            1
                        }
                    }
                )
                val latestAutoSaveCompleted by rememberUpdatedState(hasCompletedInitialScroll)
                DisposableEffect(activeSurah.id) {
                    onDispose {
                        if (latestAutoSaveCompleted && activeSurah.verses.isNotEmpty()) {
                            val ayahToSave = latestAutoSaveAyah.coerceIn(1, activeSurah.verses.size)
                            val vText = activeSurah.verses.getOrElse(ayahToSave - 1) { "" }
                            val resolvedPage = surahAyahMetas.firstOrNull { it.ayahNumber == ayahToSave }?.page
                                ?: MushafDatabase.getSurahPageRange(activeSurah.id).first
                            bookmarkRepository.saveLastReadPosition(
                                surahId = activeSurah.id,
                                surahName = activeSurah.nameAr,
                                ayahNumber = ayahToSave,
                                ayahText = vText,
                                pageNumber = resolvedPage,
                                syncKhatmah = true
                            )
                        }
                    }
                }

                val fullSurahPlainText = remember(activeSurah) {
                    buildString {
                        if (isBismillahNeeded) {
                            appendLine("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ")
                        }
                        activeSurah.verses.forEachIndexed { index, rawVerse ->
                            val verseText = if (index == 0) {
                                QuranOfflineRepository.cleanFirstAyahText(activeSurah.id, rawVerse)
                            } else {
                                rawVerse
                            }
                            append(verseText)
                            append(" ﴿${QuranOfflineRepository.toArabicDigits(index + 1)}﴾ ")
                        }
                    }
                }

                val isSurahBookmarked = bookmarks.any { !it.isPageBookmark && it.surahId == activeSurah.id && it.ayahNumber == 1 }

                val searchMatches = remember(inSurahSearchQuery, activeSurah) {
                    if (inSurahSearchQuery.isBlank()) emptyList()
                    else activeSurah.verses.mapIndexedNotNull { idx, text ->
                        if (text.contains(inSurahSearchQuery.trim())) (idx + 1) to text else null
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {

                    // In-Surah Search Bar
                    AnimatedVisibility(
                        visible = showInSurahSearch,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = cardSurfaceColor),
                            border = BorderStroke(1.dp, GoldAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                OutlinedTextField(
                                    value = inSurahSearchQuery,
                                    onValueChange = { inSurahSearchQuery = it },
                                    placeholder = {
                                        Text(
                                            if (isArabic) "بحث داخل سورة ${activeSurah.nameAr}..." else "Search in Surah...",
                                            fontSize = 13.sp
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccent)
                                    },
                                    trailingIcon = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(end = 6.dp)
                                        ) {
                                            if (inSurahSearchQuery.isNotEmpty()) {
                                                IconButton(onClick = { inSurahSearchQuery = "" }) {
                                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.Gray)
                                                }
                                            }
                                            com.example.ui.components.ArabicVoiceSearchMicButton(
                                                isArabic = isArabic,
                                                promptAr = "انطق كلمة أو آية للبحث داخل السورة...",
                                                promptEn = "Speak verse keywords...",
                                                testTag = "quran_in_surah_voice_search_mic_btn",
                                                onResult = { spoken -> inSurahSearchQuery = spoken }
                                            )
                                        }
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (inSurahSearchQuery.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (isArabic) "تم العثور على ${QuranOfflineRepository.toArabicDigits(searchMatches.size)} آية مطابقة" else "${searchMatches.size} matching verses found",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = GoldAccentLight,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    if (searchMatches.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            items(items = searchMatches) { match ->
                                                val ayahNum = match.first
                                                Surface(
                                                    onClick = {
                                                        coroutineScope.launch {
                                                            if (isContinuousTextMode) {
                                                                if (isPageByPageMushafMode) {
                                                                    val targetPage = surahAyahMetas.firstOrNull { it.ayahNumber == ayahNum }?.page
                                                                    if (targetPage != null) activeMushafPageInSurah = targetPage
                                                                    tappedAyahNumber = ayahNum
                                                                } else {
                                                                    val continuousCardIdx = if (isBismillahNeeded) 2 else 1
                                                                    val yOffset = (continuousAyahYOffsets[ayahNum] ?: 0).coerceAtLeast(0)
                                                                    continuousListState.animateScrollToItem(
                                                                        index = continuousCardIdx,
                                                                        scrollOffset = (yOffset - 120).coerceAtLeast(0)
                                                                    )
                                                                }
                                                            } else {
                                                                val headerOffset = if (isBismillahNeeded) 3 else 2
                                                                val safeIndex = (ayahNum - 1 + headerOffset).coerceIn(0, activeSurah.verses.size + headerOffset - 1)
                                                                learningListState.animateScrollToItem(safeIndex)
                                                            }
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = GoldAccent.copy(alpha = 0.2f),
                                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
                                                ) {
                                                    Text(
                                                        text = if (isArabic) "آية ﴿${QuranOfflineRepository.toArabicDigits(ayahNum)}﴾" else "Ayah $ayahNum",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = if (isDark) Color.White else Color(0xFF0E3A5C),
                                                            fontWeight = FontWeight.Bold
                                                        ),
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

                    // Quick Font-Size Stepper & Comfort Toolbar (hidden by default so reading stays calm)
                    AnimatedVisibility(
                        visible = showQuickComfortBar && !isReadingFocusMode,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = cardSurfaceColor,
                            border = BorderStroke(0.9.dp, cardBorderColor),
                            shadowElevation = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 5.dp)
                                .testTag("quran_quick_font_toolbar")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Font size steppers: Decrease - Size Badge - Increase
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { updateQuranFontSize(fontSize - 2f) },
                                            enabled = fontSize > 14f,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("quran_font_decrease_btn")
                                        ) {
                                            Text(
                                                text = "أ-",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp,
                                                color = if (fontSize > 14f) ayahGoldColor else textPrimaryColor.copy(alpha = 0.35f)
                                            )
                                        }

                                        Surface(
                                            onClick = { showFontControls = true },
                                            shape = RoundedCornerShape(8.dp),
                                            color = GoldAccent.copy(alpha = 0.16f),
                                            border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.45f)),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("quran_font_size_badge")
                                        ) {
                                            Text(
                                                text = if (isArabic) QuranOfflineRepository.toArabicDigits(fontSize.toInt()) else "${fontSize.toInt()}",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.sp,
                                                color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = { updateQuranFontSize(fontSize + 2f) },
                                            enabled = fontSize < 46f,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("quran_font_increase_btn")
                                        ) {
                                            Text(
                                                text = "أ+",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.sp,
                                                color = if (fontSize < 46f) ayahGoldColor else textPrimaryColor.copy(alpha = 0.35f)
                                            )
                                        }
                                    }

                                    // Quick Mushaf theme + Full Typography & Spacing sheet
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            onClick = {
                                                val themesOrder = listOf("sepia", "cream", "light", "dark")
                                                val idx = themesOrder.indexOf(selectedReadingTheme)
                                                val next = themesOrder[(idx + 1) % themesOrder.size]
                                                selectedReadingTheme = next
                                                isNightReadingMode = (next == "dark")
                                                QuranOfflineRepository.saveReadingPreferences(context, readingTheme = next)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = GoldAccent.copy(alpha = 0.13f),
                                            border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.4f)),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("quran_theme_cycle_btn")
                                        ) {
                                            Text(
                                                text = when (selectedReadingTheme) {
                                                    "sepia" -> if (isArabic) "📜 مصحف" else "Sepia"
                                                    "cream" -> if (isArabic) "🕯️ كريمي" else "Cream"
                                                    "light" -> if (isArabic) "☀️ أبيض" else "Light"
                                                    else -> if (isArabic) "🌙 ليلي" else "Night"
                                                },
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C),
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                                            )
                                        }

                                        Surface(
                                            onClick = { showFontControls = true },
                                            shape = RoundedCornerShape(10.dp),
                                            color = EmeraldPrimary.copy(alpha = 0.14f),
                                            border = BorderStroke(0.8.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("quran_open_font_dialog_btn")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.FormatSize,
                                                    contentDescription = null,
                                                    tint = if (isDark) GoldAccentLight else EmeraldPrimary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = if (isArabic) "الخط" else "Font",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    color = if (isDark) GoldAccentLight else EmeraldPrimary
                                                )
                                            }
                                        }
                                    }
                                }

                                // Row 2: Page-by-Page 604 split toggle + Search + Quick Save Mark + Keep Screen On
                                HorizontalDivider(
                                    color = cardBorderColor.copy(alpha = 0.45f),
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (isContinuousTextMode) {
                                            Surface(
                                                onClick = {
                                                    val nextPaged = !isPageByPageMushafMode
                                                    isPageByPageMushafMode = nextPaged
                                                    QuranOfflineRepository.saveReadingPreferences(context, isPageByPageMushafMode = nextPaged)
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isPageByPageMushafMode) GoldAccent else GoldAccent.copy(alpha = 0.11f),
                                                border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = if (isPageByPageMushafMode) 0.9f else 0.35f)),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("quran_page_mode_toggle")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.AutoStories,
                                                        contentDescription = null,
                                                        tint = if (isPageByPageMushafMode) Color(0xFF051324) else ayahGoldColor,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = if (isArabic) {
                                                            if (isPageByPageMushafMode) "صفحات المصحف ✓" else "بالصفحات"
                                                        } else {
                                                            if (isPageByPageMushafMode) "Paged ✓" else "Pages"
                                                        },
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp,
                                                        color = if (isPageByPageMushafMode) Color(0xFF051324) else (if (isDark) GoldAccentLight else Color(0xFF0E3A5C))
                                                    )
                                                }
                                            }
                                        }

                                        Surface(
                                            onClick = {
                                                val nextKeepOn = !keepScreenOnEnabled
                                                keepScreenOnEnabled = nextKeepOn
                                                QuranOfflineRepository.saveReadingPreferences(context, keepScreenOnEnabled = nextKeepOn)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (keepScreenOnEnabled) EmeraldPrimary.copy(alpha = 0.15f) else Color.Transparent,
                                            border = BorderStroke(
                                                0.8.dp,
                                                if (keepScreenOnEnabled) EmeraldPrimary.copy(alpha = 0.5f) else cardBorderColor
                                            ),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("quran_keep_screen_on_btn")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (keepScreenOnEnabled) Icons.Default.WbSunny else Icons.Default.Nightlight,
                                                    contentDescription = if (isArabic) "إبقاء الشاشة مضاءة" else "Keep Screen Awake",
                                                    tint = if (keepScreenOnEnabled) (if (isDark) GoldAccentLight else EmeraldPrimary) else Color.Gray,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = if (isArabic) {
                                                        if (keepScreenOnEnabled) "مضاءة" else "تلقائي"
                                                    } else {
                                                        if (keepScreenOnEnabled) "Awake" else "Auto"
                                                    },
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.5.sp,
                                                    color = if (keepScreenOnEnabled) (if (isDark) GoldAccentLight else EmeraldPrimary) else textPrimaryColor.copy(alpha = 0.65f)
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        IconButton(
                                            onClick = { showInSurahSearch = !showInSurahSearch },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("quran_quick_search_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Search,
                                                contentDescription = if (isArabic) "بحث داخل السورة" else "Search Surah",
                                                tint = if (showInSurahSearch) GoldAccent else ayahGoldColor,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }

                                        val isCurrentHeaderMarked = lastReadPosition?.surahId == activeSurah.id &&
                                            lastReadPosition?.ayahNumber == activeHeaderAyahNumber
                                        IconButton(
                                            onClick = {
                                                val vText = activeSurah.verses.getOrElse(activeHeaderAyahNumber - 1) { "" }
                                                val markPage = activeHeaderMeta?.page ?: MushafDatabase.getSurahPageRange(activeSurah.id).first
                                                bookmarkRepository.saveLastReadPosition(
                                                    surahId = activeSurah.id,
                                                    surahName = activeSurah.nameAr,
                                                    ayahNumber = activeHeaderAyahNumber,
                                                    ayahText = vText,
                                                    pageNumber = markPage,
                                                    syncKhatmah = true
                                                )
                                                Toast.makeText(
                                                    context,
                                                    if (isArabic) {
                                                        "تم حفظ موضع الوقوف عند آية ${QuranOfflineRepository.toArabicDigits(activeHeaderAyahNumber)} 📌"
                                                    } else {
                                                        "Reading mark saved at Ayah $activeHeaderAyahNumber 📌"
                                                    },
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("quran_quick_save_mark_btn")
                                        ) {
                                            Icon(
                                                imageVector = if (isCurrentHeaderMarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                contentDescription = if (isArabic) "حفظ موضع القراءة" else "Save Reading Mark",
                                                tint = if (isCurrentHeaderMarked) EmeraldPrimary else GoldAccent,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    var bottomPullToNextPx by remember(activeSurah.id) { mutableFloatStateOf(0f) }
                    var hasTriggeredEndAutoNext by remember(activeSurah.id) { mutableStateOf(false) }
                    val endAutoNextThresholdPx = 95f
                    val nextSurahAfterCurrent = remember(activeSurah.id) {
                        if (activeSurah.id < 114) MushafDatabase.SURAHS.find { it.id == activeSurah.id + 1 } else null
                    }
                    val endOfSurahNestedScroll = remember(
                        activeSurah.id,
                        isPageByPageMushafMode,
                        activeListState,
                        nextSurahAfterCurrent
                    ) {
                        object : NestedScrollConnection {
                            override fun onPostScroll(
                                consumed: Offset,
                                available: Offset,
                                source: NestedScrollSource
                            ): Offset {
                                if (!isPageByPageMushafMode &&
                                    nextSurahAfterCurrent != null &&
                                    !hasTriggeredEndAutoNext &&
                                    source == NestedScrollSource.UserInput &&
                                    !activeListState.canScrollForward &&
                                    available.y < -1.5f
                                ) {
                                    bottomPullToNextPx = (bottomPullToNextPx + (-available.y)).coerceAtMost(endAutoNextThresholdPx * 1.4f)
                                    if (bottomPullToNextPx >= endAutoNextThresholdPx) {
                                        hasTriggeredEndAutoNext = true
                                        targetAyahToScroll = 1
                                        selectedSurahMeta = nextSurahAfterCurrent
                                    }
                                } else if (available.y > 2f || activeListState.canScrollForward) {
                                    bottomPullToNextPx = 0f
                                }
                                return Offset.Zero
                            }
                        }
                    }

                    val surahQuarterAnchors = remember(activeSurah.id, surahAyahMetas) {
                        val list = mutableListOf<QuranAyahMeta>()
                        var lastQ = -1
                        for (m in surahAyahMetas) {
                            if (m.hizbQuarter != lastQ) {
                                list.add(m)
                                lastQ = m.hizbQuarter
                            }
                        }
                        list
                    }

                    LazyColumn(
                        state = activeListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(endOfSurahNestedScroll)
                            .padding(horizontal = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            // Calm Paper-Integrated Surah Header Ornament
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ayahGoldColor.copy(alpha = if (isDark) 0.12f else 0.08f),
                                border = BorderStroke(0.9.dp, ayahGoldColor.copy(alpha = 0.42f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 9.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    val cleanBannerSurahName = remember(activeSurah.id) {
                                        MushafDatabase.SURAHS.find { it.id == activeSurah.id }?.nameAr
                                            ?: activeSurah.nameAr.removePrefix("سورة").removePrefix("سُورَةُ").replace("ٱ", "ا").trim()
                                    }
                                    Text(
                                        text = if (isArabic) "﴿ سُورَةُ $cleanBannerSurahName ﴾" else activeSurah.nameEn,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = textPrimaryColor,
                                            fontSize = 22.sp,
                                            letterSpacing = 0.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (isArabic) {
                                            "${activeSurah.typeAr} • ${QuranOfflineRepository.toArabicDigits(activeSurah.verses.size)} آية • ترتيبها ${QuranOfflineRepository.toArabicDigits(activeSurah.id)}"
                                        } else {
                                            "${activeSurah.typeEn} • ${activeSurah.verses.size} Verses • Order ${activeSurah.id}"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = textPrimaryColor.copy(alpha = 0.65f),
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                        }

                    // Serene Bismillah Header directly on reading paper (no heavy box)
                    if (isBismillahNeeded) {
                        item {
                            Text(
                                text = QuranOfflineRepository.formatUthmaniForFont(
                                    text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                    fontKey = selectedQuranFont
                                ),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = activeFontFamily,
                                    fontSize = (fontSize + 1f).sp,
                                    letterSpacing = 0.sp,
                                    color = ayahGoldColor,
                                    textAlign = TextAlign.Center,
                                    textDirection = TextDirection.Rtl
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp, horizontal = 8.dp)
                            )
                        }
                    }

                    // Quick Juz & Hizb Quarter Jump Strip inside multi-quarter Surahs
                    if (!isReadingFocusMode && surahQuarterAnchors.size > 1) {
                        item {
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                            ) {
                                items(surahQuarterAnchors, key = { "${it.hizbQuarter}_${it.ayahNumber}" }) { anchor ->
                                    val isCurrentQ = activeHeaderMeta?.hizbQuarter == anchor.hizbQuarter
                                    val rubLabel = QuranOfflineRepository.formatHizbRubLabel(anchor.hizbQuarter, isArabic)
                                    val label = if (isArabic) {
                                        "ج${QuranOfflineRepository.toArabicDigits(anchor.juz)} • $rubLabel"
                                    } else {
                                        "J${anchor.juz} • $rubLabel"
                                    }
                                    Surface(
                                        onClick = {
                                            activeMushafPageInSurah = anchor.page
                                            targetAyahToScroll = anchor.ayahNumber
                                            scrollJumpNonce++
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isCurrentQ) ayahGoldColor.copy(alpha = 0.22f) else cardSurfaceColor,
                                        border = BorderStroke(
                                            width = if (isCurrentQ) 1.2.dp else 0.7.dp,
                                            color = if (isCurrentQ) ayahGoldColor else cardBorderColor.copy(alpha = 0.65f)
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("quran_hizb_quarter_pill_${anchor.hizbQuarter}")
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.sp,
                                                fontWeight = if (isCurrentQ) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isCurrentQ) (if (isDark) GoldAccentLight else Color(0xFF6B4F0E)) else textPrimaryColor.copy(alpha = 0.78f)
                                            ),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // VERSES LIST: AUTHENTIC MEDINA MUSHAF UTHMANI SCRIPT WITH COHESIVE FLOW, HIZB MARKERS & TAP-ON-AYAH
                    if (isContinuousTextMode) {
                        item {
                            val surahStartPage = MushafDatabase.getSurahPageRange(activeSurah.id).first
                            val headerPageNum = activeHeaderMeta?.page ?: surahStartPage
                            val headerJuzNum = activeHeaderMeta?.juz ?: QuranMetadataHelper.getJuzForSurah(activeSurah.id)
                            val headerHizbLabel = activeHeaderMeta?.let {
                                QuranOfflineRepository.formatHizbRubLabel(it.hizbQuarter, isArabic)
                            } ?: ""
                            val displayedVerses = remember(activeSurah, surahAyahMetas, isPageByPageMushafMode, effectiveMushafPage) {
                                if (isPageByPageMushafMode && surahAyahMetas.isNotEmpty()) {
                                    val pageSet = surahAyahMetas.filter { it.page == effectiveMushafPage }.map { it.ayahNumber }.toSet()
                                    val filtered = activeSurah.verses.mapIndexedNotNull { idx, raw ->
                                        val num = idx + 1
                                        if (num in pageSet) num to raw else null
                                    }
                                    filtered.ifEmpty { activeSurah.verses.mapIndexed { idx, raw -> (idx + 1) to raw } }
                                } else {
                                    activeSurah.verses.mapIndexed { idx, raw -> (idx + 1) to raw }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = cardSurfaceColor,
                                border = BorderStroke(0.9.dp, cardBorderColor.copy(alpha = 0.85f)),
                                shadowElevation = 0.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(
                                        if (isPageByPageMushafMode && surahPages.isNotEmpty()) {
                                            Modifier.pointerInput(activeSurah.id, effectiveMushafPage, surahPages) {
                                                var horizontalDragTotal = 0f
                                                detectHorizontalDragGestures(
                                                    onDragStart = { horizontalDragTotal = 0f },
                                                    onHorizontalDrag = { _, dragAmount ->
                                                        horizontalDragTotal += dragAmount
                                                    },
                                                    onDragEnd = {
                                                        val pageIdxInSurah = surahPages.indexOf(effectiveMushafPage).coerceAtLeast(0)
                                                        if (horizontalDragTotal > 75f) {
                                                            // RTL Arabic page turn: swipe right -> next page / next Surah
                                                            if (pageIdxInSurah < surahPages.lastIndex) {
                                                                activeMushafPageInSurah = surahPages[pageIdxInSurah + 1]
                                                            } else if (activeSurah.id < 114) {
                                                                val nextMeta = MushafDatabase.SURAHS.find { it.id == activeSurah.id + 1 }
                                                                targetAyahToScroll = 1
                                                                selectedSurahMeta = nextMeta
                                                            }
                                                        } else if (horizontalDragTotal < -75f) {
                                                            // Swipe left -> previous page / previous Surah
                                                            if (pageIdxInSurah > 0) {
                                                                activeMushafPageInSurah = surahPages[pageIdxInSurah - 1]
                                                            } else if (activeSurah.id > 1) {
                                                                val prevMeta = MushafDatabase.SURAHS.find { it.id == activeSurah.id - 1 }
                                                                targetAyahToScroll = 1
                                                                selectedSurahMeta = prevMeta
                                                            }
                                                        }
                                                    }
                                                )
                                            }
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .testTag("quran_continuous_mushaf_card")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 16.dp)
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        if (isSurahAudioLoading && currentPlayingSurahId == activeSurah.id) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = GoldAccent.copy(alpha = 0.9f),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 10.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Center
                                                ) {
                                                    CircularProgressIndicator(
                                                        color = Color(0xFF051324),
                                                        modifier = Modifier.size(16.dp),
                                                        strokeWidth = 2.dp
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = if (isArabic) "جاري جلب التلاوة العطرة... ⏳" else "Loading audio recitation... ⏳",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = Color(0xFF051324),
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.5.sp
                                                        )
                                                    )
                                                }
                                            }
                                        }

                                        // Interactive Sajdah Pill whenever visible verses contain a Sajdah Ayah
                                        val sajdahInDisplayed = remember(activeSurah.id, displayedVerses) {
                                            displayedVerses.mapNotNull { (ayahNum, _) ->
                                                QuranMetadataHelper.SAJDAH_POSITIONS.find { it.surahId == activeSurah.id && it.ayahNumber == ayahNum }
                                            }
                                        }
                                        if (sajdahInDisplayed.isNotEmpty()) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 10.dp),
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                val firstSajdah = sajdahInDisplayed.first()
                                                Surface(
                                                    onClick = { showSajdahDuaDialog = firstSajdah },
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = Color(0xFFD97706).copy(alpha = 0.14f),
                                                    border = BorderStroke(0.8.dp, Color(0xFFD97706).copy(alpha = 0.55f)),
                                                    modifier = Modifier.minimumInteractiveComponentSize()
                                                ) {
                                                    Text(
                                                        text = if (isArabic) {
                                                            "۩ موضع سجدة تلاوة (آية ${QuranOfflineRepository.toArabicDigits(firstSajdah.ayahNumber)}) — اضغط للدعاء"
                                                        } else {
                                                            "۩ Prostration Ayah (${firstSajdah.ayahNumber}) — Tap for Dua"
                                                        },
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = if (isDark) GoldAccentLight else Color(0xFF92400E),
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 11.sp
                                                        ),
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                    )
                                                }
                                            }
                                        }

                                        val waqfMarkColor = if (isDark) Color(0xFF5EEAD4) else Color(0xFF0F766E)
                                        if (isHifzMaskEnabled) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = GoldAccent.copy(alpha = if (isDark) 0.15f else 0.12f),
                                                border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.55f)),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 10.dp)
                                                    .testTag("quran_hifz_strip_continuous")
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = if (isArabic) "وضع اختبار الحفظ • اضغط على الآية لكشفها" else "Hifz Test • Tap verse to reveal",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C),
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 11.sp
                                                        ),
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        Surface(
                                                            onClick = {
                                                                val allVisible = displayedVerses.all { it.first in revealedHifzAyahs }
                                                                revealedHifzAyahs = if (allVisible) emptySet() else displayedVerses.map { it.first }.toSet()
                                                            },
                                                            shape = RoundedCornerShape(8.dp),
                                                            color = EmeraldPrimary.copy(alpha = 0.18f),
                                                            modifier = Modifier.minimumInteractiveComponentSize()
                                                        ) {
                                                            val allVisible = displayedVerses.isNotEmpty() && displayedVerses.all { it.first in revealedHifzAyahs }
                                                            Text(
                                                                text = if (allVisible) (if (isArabic) "إخفاء" else "Hide") else (if (isArabic) "كشف الكل" else "Reveal"),
                                                                style = MaterialTheme.typography.labelSmall.copy(
                                                                    color = if (isDark) GoldAccentLight else EmeraldPrimary,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = 10.5.sp
                                                                ),
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                                            )
                                                        }
                                                        Surface(
                                                            onClick = {
                                                                isHifzMaskEnabled = false
                                                                revealedHifzAyahs = emptySet()
                                                                QuranOfflineRepository.saveReadingPreferences(context, isHifzMaskEnabled = false)
                                                            },
                                                            shape = RoundedCornerShape(8.dp),
                                                            color = Color.Gray.copy(alpha = 0.16f),
                                                            modifier = Modifier.minimumInteractiveComponentSize()
                                                        ) {
                                                            Text(
                                                                text = if (isArabic) "إنهاء" else "Exit",
                                                                style = MaterialTheme.typography.labelSmall.copy(
                                                                    color = textPrimaryColor.copy(alpha = 0.8f),
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = 10.5.sp
                                                                ),
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        val continuousAnnotatedData = remember(
                                            activeSurah,
                                            displayedVerses,
                                            isSurahAudioPlaying,
                                            isSurahAudioLoading,
                                            currentPlayingSurahId,
                                            currentAyahNumber,
                                            tappedAyahNumber,
                                            lastReadPosition,
                                            isDark,
                                            ayahGoldColor,
                                            selectedQuranFont,
                                            isWaqfHighlightEnabled,
                                            isHifzMaskEnabled,
                                            revealedHifzAyahs
                                        ) {
                                            val charOffsets = mutableMapOf<Int, Int>()
                                            val ayahRanges = ArrayList<Triple<Int, Int, Int>>(displayedVerses.size)
                                            val hifzMaskBg = textPrimaryColor.copy(alpha = if (isDark) 0.16f else 0.09f)
                                            val annotated = buildAnnotatedString {
                                                displayedVerses.forEachIndexed { idxInList, (ayahNumber, rawVerse) ->
                                                    val startOffset = this.length
                                                    charOffsets[ayahNumber] = startOffset
                                                    val isHizbStart = QuranOfflineRepository.isHizbQuarterStart(activeSurah.id, ayahNumber)
                                                    val isSajdah = QuranMetadataHelper.isSajdahAyah(activeSurah.id, ayahNumber)
                                                    val isActiveReciting = (isSurahAudioPlaying || isSurahAudioLoading) &&
                                                        currentPlayingSurahId == activeSurah.id && currentAyahNumber == ayahNumber
                                                    val isTapped = tappedAyahNumber == ayahNumber
                                                    val isSavedMark = lastReadPosition?.surahId == activeSurah.id &&
                                                        lastReadPosition?.ayahNumber == ayahNumber
                                                    val isVerseRevealed = !isHifzMaskEnabled || ayahNumber in revealedHifzAyahs || isActiveReciting
                                                    val verseCleanText = if (ayahNumber == 1) {
                                                        QuranOfflineRepository.cleanFirstAyahText(activeSurah.id, rawVerse)
                                                    } else {
                                                        rawVerse.replace("\uFEFF", "").trim()
                                                    }
                                                    val displayVerseText = QuranOfflineRepository.formatUthmaniForFont(
                                                        text = verseCleanText,
                                                        fontKey = selectedQuranFont
                                                    )
                                                    if (isHizbStart) {
                                                        withStyle(SpanStyle(color = GoldAccent)) {
                                                            append("۞\u00A0")
                                                        }
                                                    }
                                                    if (!isVerseRevealed) {
                                                        withStyle(
                                                            SpanStyle(
                                                                color = Color.Transparent,
                                                                background = hifzMaskBg
                                                            )
                                                        ) {
                                                            append(displayVerseText)
                                                        }
                                                    } else if (isActiveReciting || isTapped) {
                                                        appendFormattedQuranText(
                                                            displayText = displayVerseText,
                                                            highlightWaqf = isWaqfHighlightEnabled,
                                                            waqfColor = waqfMarkColor,
                                                            baseStyle = SpanStyle(
                                                                background = GoldAccent.copy(alpha = if (isDark) 0.22f else 0.18f),
                                                                color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C)
                                                            )
                                                        )
                                                    } else {
                                                        appendFormattedQuranText(
                                                            displayText = displayVerseText,
                                                            highlightWaqf = isWaqfHighlightEnabled,
                                                            waqfColor = waqfMarkColor
                                                        )
                                                    }
                                                    if (isSajdah && isVerseRevealed) {
                                                        withStyle(SpanStyle(color = Color(0xFFD97706))) {
                                                            append("\u00A0۩")
                                                        }
                                                    }
                                                    append("\u00A0")
                                                    val marker = QuranOfflineRepository.formatMedinaVerseMarker(
                                                        ayahNumber = ayahNumber,
                                                        fontKey = selectedQuranFont
                                                    )
                                                    withStyle(
                                                        SpanStyle(
                                                            color = when {
                                                                isActiveReciting || isTapped -> GoldAccent
                                                                isSavedMark -> EmeraldPrimary
                                                                else -> ayahGoldColor
                                                            }
                                                        )
                                                    ) {
                                                        append(marker)
                                                    }
                                                    val endOffset = this.length
                                                    ayahRanges.add(Triple(ayahNumber, startOffset, endOffset))
                                                    if (idxInList < displayedVerses.lastIndex) {
                                                        append(" ")
                                                    }
                                                }
                                            }
                                            Triple(annotated, charOffsets, ayahRanges)
                                        }

                                        var continuousTextLayout by remember(continuousAnnotatedData.first) {
                                            mutableStateOf<TextLayoutResult?>(null)
                                        }
                                        val isShortCenteredFrame = useCenteredMushafFrame ||
                                            (isPageByPageMushafMode && displayedVerses.size <= 4 && displayedVerses.sumOf { it.second.length } < 340)

                                        Text(
                                            text = continuousAnnotatedData.first,
                                            onTextLayout = { layoutResult ->
                                                continuousTextLayout = layoutResult
                                                val totalLen = continuousAnnotatedData.first.length
                                                if (totalLen > 0) {
                                                    val yMap = mutableMapOf<Int, Int>()
                                                    continuousAnnotatedData.second.forEach { (ayahNum, charIdx) ->
                                                        val safeOffset = charIdx.coerceIn(0, (totalLen - 1).coerceAtLeast(0))
                                                        val line = layoutResult.getLineForOffset(safeOffset)
                                                        yMap[ayahNum] = layoutResult.getLineTop(line).toInt()
                                                    }
                                                    continuousAyahYOffsets = yMap
                                                }
                                            },
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontFamily = activeFontFamily,
                                                fontSize = fontSize.sp,
                                                lineHeight = effectiveContinuousLineHeightSp.sp,
                                                letterSpacing = 0.sp,
                                                color = textPrimaryColor,
                                                textAlign = if (isShortCenteredFrame) TextAlign.Center else TextAlign.Justify,
                                                textDirection = TextDirection.Rtl,
                                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                                lineHeightStyle = LineHeightStyle(
                                                    alignment = LineHeightStyle.Alignment.Center,
                                                    trim = LineHeightStyle.Trim.None
                                                )
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .pointerInput(continuousAnnotatedData, isHifzMaskEnabled) {
                                                    detectTapGestures(
                                                        onTap = { tapOffset ->
                                                            val layout = continuousTextLayout
                                                            if (layout != null) {
                                                                val charIdx = layout.getOffsetForPosition(tapOffset)
                                                                val hitAyah = continuousAnnotatedData.third.firstOrNull { (_, s, e) ->
                                                                    charIdx in s until e
                                                                }?.first
                                                                if (hitAyah != null) {
                                                                    if (isHifzMaskEnabled && hitAyah !in revealedHifzAyahs) {
                                                                        revealedHifzAyahs = revealedHifzAyahs + hitAyah
                                                                    } else {
                                                                        tappedAyahNumber = hitAyah
                                                                    }
                                                                } else {
                                                                    isReadingFocusMode = !isReadingFocusMode
                                                                }
                                                            } else {
                                                                isReadingFocusMode = !isReadingFocusMode
                                                            }
                                                        },
                                                        onLongPress = {
                                                            isReadingFocusMode = !isReadingFocusMode
                                                        }
                                                    )
                                                }
                                                .testTag("quran_continuous_uthmani_text")
                                        )

                                        // Subtle interactive hint + Page-by-Page navigation inside Mushaf Card
                                        if (isPageByPageMushafMode && surahPages.isNotEmpty()) {
                                            val pageIdxInSurah = surahPages.indexOf(effectiveMushafPage).coerceAtLeast(0)
                                            HorizontalDivider(
                                                color = GoldAccent.copy(alpha = 0.28f),
                                                modifier = Modifier.padding(top = 14.dp, bottom = 10.dp)
                                            )
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("quran_page_navigation_row"),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                OutlinedButton(
                                                    onClick = {
                                                        if (pageIdxInSurah > 0) {
                                                            activeMushafPageInSurah = surahPages[pageIdxInSurah - 1]
                                                        } else if (activeSurah.id > 1) {
                                                            val prevMeta = MushafDatabase.SURAHS.find { it.id == activeSurah.id - 1 }
                                                            targetAyahToScroll = 1
                                                            selectedSurahMeta = prevMeta
                                                        }
                                                    },
                                                    enabled = pageIdxInSurah > 0 || activeSurah.id > 1,
                                                    shape = RoundedCornerShape(10.dp),
                                                    border = BorderStroke(0.9.dp, GoldAccent.copy(alpha = 0.65f)),
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("quran_prev_page_btn")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                        contentDescription = null,
                                                        tint = ayahGoldColor,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = if (isArabic) "السابقة" else "Prev",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.5.sp,
                                                        color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C)
                                                    )
                                                }

                                                Text(
                                                    text = if (isArabic) {
                                                        "صفحة ${QuranOfflineRepository.toArabicDigits(effectiveMushafPage)} من ٦٠٤"
                                                    } else {
                                                        "Page $effectiveMushafPage / 604"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = ayahGoldColor,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.5.sp
                                                    ),
                                                    modifier = Modifier.testTag("quran_current_page_label")
                                                )

                                                Button(
                                                    onClick = {
                                                        if (pageIdxInSurah < surahPages.lastIndex) {
                                                            activeMushafPageInSurah = surahPages[pageIdxInSurah + 1]
                                                        } else if (activeSurah.id < 114) {
                                                            val nextMeta = MushafDatabase.SURAHS.find { it.id == activeSurah.id + 1 }
                                                            targetAyahToScroll = 1
                                                            selectedSurahMeta = nextMeta
                                                        }
                                                    },
                                                    enabled = pageIdxInSurah < surahPages.lastIndex || activeSurah.id < 114,
                                                    shape = RoundedCornerShape(10.dp),
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF081C32)),
                                                    border = BorderStroke(0.9.dp, GoldAccent.copy(alpha = 0.7f)),
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("quran_next_page_btn")
                                                ) {
                                                    Text(
                                                        text = if (isArabic) "التالية" else "Next",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.5.sp,
                                                        color = GoldAccentLight
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                        contentDescription = null,
                                                        tint = GoldAccentLight,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        if (isHifzMaskEnabled) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = GoldAccent.copy(alpha = if (isDark) 0.16f else 0.12f),
                                    border = BorderStroke(0.9.dp, GoldAccent.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp)
                                        .testTag("quran_hifz_strip_learning")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = if (isArabic) "اختبار الحفظ • المس البطاقة لكشف الآية" else "Hifz Test • Tap card to reveal",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (isDark) GoldAccentLight else Color(0xFF0E3A5C),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            val allRevealed = revealedHifzAyahs.size >= activeSurah.verses.size
                                            Surface(
                                                onClick = {
                                                    revealedHifzAyahs = if (allRevealed) {
                                                        emptySet()
                                                    } else {
                                                        (1..activeSurah.verses.size).toSet()
                                                    }
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                color = EmeraldPrimary.copy(alpha = 0.18f),
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Text(
                                                    text = if (allRevealed) (if (isArabic) "إخفاء" else "Hide") else (if (isArabic) "كشف الكل" else "Reveal"),
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = if (isDark) GoldAccentLight else EmeraldPrimary,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                                )
                                            }
                                            Surface(
                                                onClick = {
                                                    isHifzMaskEnabled = false
                                                    revealedHifzAyahs = emptySet()
                                                    QuranOfflineRepository.saveReadingPreferences(context, isHifzMaskEnabled = false)
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color.Gray.copy(alpha = 0.16f),
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Text(
                                                    text = if (isArabic) "إنهاء" else "Exit",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = textPrimaryColor.copy(alpha = 0.8f),
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        itemsIndexed(activeSurah.verses) { index, rawVerse ->
                            val ayahNumber = index + 1
                            val isCurrentReciting = isSurahAudioPlaying && currentPlayingSurahId == activeSurah.id && currentAyahNumber == ayahNumber
                            val isCurrentLoading = isSurahAudioLoading && currentPlayingSurahId == activeSurah.id && currentAyahNumber == ayahNumber
                            val isAyahBookmarked = bookmarks.any { !it.isPageBookmark && it.surahId == activeSurah.id && it.ayahNumber == ayahNumber }
                            val isLearningAyahRevealed = !isHifzMaskEnabled || ayahNumber in revealedHifzAyahs || isCurrentReciting || isCurrentLoading

                            val verseCleanText = if (index == 0) {
                                QuranOfflineRepository.cleanFirstAyahText(activeSurah.id, rawVerse)
                            } else {
                                rawVerse
                            }

                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isCurrentReciting || isCurrentLoading) ayahHighlightBg.copy(alpha = 0.3f) else cardSurfaceColor
                                ),
                                border = if (isCurrentReciting || isCurrentLoading) {
                                    BorderStroke(2.dp, GoldAccent.copy(alpha = 0.85f))
                                } else {
                                    BorderStroke(1.dp, cardBorderColor.copy(alpha = 0.4f))
                                },
                                elevation = CardDefaults.cardElevation(defaultElevation = if (isCurrentReciting || isCurrentLoading) 6.dp else 2.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                    .clickable {
                                        if (!isLearningAyahRevealed) {
                                            revealedHifzAyahs = revealedHifzAyahs + ayahNumber
                                        } else {
                                            // Tap ayah to start recitation directly from this verse
                                            QuranSurahAudioManager.playAyah(
                                                context = context,
                                                surahId = activeSurah.id,
                                                surahName = activeSurah.nameAr,
                                                ayahNumber = ayahNumber,
                                                totalAyahs = activeSurah.verses.size,
                                                reciterId = activeReciter.id,
                                                reciterName = if (isArabic) activeReciter.nameAr else activeReciter.nameEn
                                            )
                                        }
                                    }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 16.dp)
                                ) {
                                    // Live Reciting or Loading Indicator Badge
                                    if (isCurrentReciting || isCurrentLoading) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = GoldAccent.copy(alpha = 0.9f),
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    if (isCurrentLoading) {
                                                        CircularProgressIndicator(
                                                            color = Color(0xFF051324),
                                                            modifier = Modifier.size(15.dp),
                                                            strokeWidth = 2.dp
                                                        )
                                                    } else {
                                                        Icon(
                                                            imageVector = Icons.Default.Headphones,
                                                            contentDescription = null,
                                                            tint = Color(0xFF051324),
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = if (isCurrentLoading) {
                                                            if (isArabic) "جاري جلب التلاوة... ⏳" else "Loading audio... ⏳"
                                                        } else {
                                                            if (isArabic) "القارئ يتلو الآن 🎧" else "Reciting now 🎧"
                                                        },
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = Color(0xFF051324),
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.sp
                                                        )
                                                    )
                                                }
                                            }

                                            Text(
                                                text = if (isArabic) activeReciter.nameAr else activeReciter.nameEn,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = if (isNightReadingMode) GoldAccentLight else Color(0xFF0E3A5C),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                )
                                            )
                                        }
                                    }

                                    val sajdahInfo = QuranMetadataHelper.SAJDAH_POSITIONS.find { it.surahId == activeSurah.id && it.ayahNumber == ayahNumber }
                                    if (sajdahInfo != null) {
                                        Surface(
                                            onClick = { showSajdahDuaDialog = sajdahInfo },
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFFD97706).copy(alpha = 0.2f),
                                            border = BorderStroke(1.dp, Color(0xFFD97706)),
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("۩", color = Color(0xFFD97706), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = if (isArabic) "موضع سجدة تلاوة (انقر لدعاء السجود 🤲)" else "Prostration Ayah (Tap for Dua 🤲)",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = if (isDark) GoldAccentLight else Color(0xFF92400E),
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp
                                                    )
                                                )
                                            }
                                        }
                                    }

                                    // Quran Verse in Authentic Calligraphy
                                    val learningWaqfColor = if (isDark) Color(0xFF5EEAD4) else Color(0xFF0F766E)
                                    val learningMaskBg = textPrimaryColor.copy(alpha = if (isDark) 0.16f else 0.09f)
                                    Text(
                                        text = buildAnnotatedString {
                                            val formattedVerse = QuranOfflineRepository.formatUthmaniForFont(
                                                text = verseCleanText,
                                                fontKey = selectedQuranFont
                                            )
                                            if (!isLearningAyahRevealed) {
                                                withStyle(
                                                    SpanStyle(
                                                        color = Color.Transparent,
                                                        background = learningMaskBg
                                                    )
                                                ) {
                                                    append(formattedVerse)
                                                }
                                            } else {
                                                appendFormattedQuranText(
                                                    displayText = formattedVerse,
                                                    highlightWaqf = isWaqfHighlightEnabled,
                                                    waqfColor = learningWaqfColor
                                                )
                                            }
                                            append("\u00A0")
                                            val marker = QuranOfflineRepository.formatMedinaVerseMarker(
                                                ayahNumber = ayahNumber,
                                                fontKey = selectedQuranFont
                                            )
                                            withStyle(SpanStyle(color = ayahGoldColor)) {
                                                append(marker)
                                            }
                                        },
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = activeFontFamily,
                                            fontSize = fontSize.sp,
                                            lineHeight = effectiveContinuousLineHeightSp.sp,
                                            letterSpacing = 0.sp,
                                            color = textPrimaryColor,
                                            textAlign = TextAlign.Start,
                                            textDirection = TextDirection.Rtl
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Clean Ayah Footer: 3 calm icons (Tafseer, Play, Bookmark) + Overflow Menu
                                    var showAyahMoreMenu by remember(activeSurah.id, ayahNumber) { mutableStateOf(false) }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            onClick = {
                                                val ayahPage = surahAyahMetas.firstOrNull { it.ayahNumber == ayahNumber }?.page
                                                    ?: MushafDatabase.SURAHS.find { it.id == activeSurah.id }?.page ?: 1
                                                showTafseerFocusAyah = activeSurah.id to ayahNumber
                                                showTafseerPageModal = ayahPage
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = GoldAccent.copy(alpha = 0.14f),
                                            border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.4f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Book,
                                                    contentDescription = null,
                                                    tint = GoldAccent,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Text(
                                                    text = if (isArabic) "التفسير" else "Tafseer",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = if (isNightReadingMode) GoldAccentLight else Color(0xFF0E3A5C),
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp
                                                    )
                                                )
                                            }
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                            IconButton(
                                                onClick = {
                                                    if (isCurrentReciting) {
                                                        QuranSurahAudioManager.togglePlayPause()
                                                    } else {
                                                        QuranSurahAudioManager.playAyah(
                                                            context = context,
                                                            surahId = activeSurah.id,
                                                            surahName = activeSurah.nameAr,
                                                            ayahNumber = ayahNumber,
                                                            totalAyahs = activeSurah.verses.size,
                                                            reciterId = activeReciter.id,
                                                            reciterName = if (isArabic) activeReciter.nameAr else activeReciter.nameEn
                                                        )
                                                    }
                                                },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    imageVector = if (isCurrentReciting) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                    contentDescription = if (isArabic) "تشغيل الآية" else "Play Ayah",
                                                    tint = GoldAccent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }

                                            IconButton(
                                                onClick = {
                                                    val (startPg, endPg) = MushafDatabase.getSurahPageRange(activeSurah.id)
                                                    val totalAyahs = activeSurah.verses.size.coerceAtLeast(1)
                                                    val estimatedPage = (startPg + ((ayahNumber - 1) * (endPg - startPg) / totalAyahs)).coerceIn(startPg, endPg)
                                                    val added = bookmarkRepository.toggleBookmark(
                                                        surahId = activeSurah.id,
                                                        surahName = activeSurah.nameAr,
                                                        ayahNumber = ayahNumber,
                                                        ayahText = verseCleanText,
                                                        pageNumber = estimatedPage
                                                    )
                                                    val msg = if (added) {
                                                        if (isArabic) "تم حفظ الآية في المحفوظات 🔖" else "Ayah bookmarked 🔖"
                                                    } else {
                                                        if (isArabic) "تمت إزالة الآية من المحفوظات" else "Bookmark removed"
                                                    }
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    imageVector = if (isAyahBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                    contentDescription = if (isArabic) "حفظ الآية" else "Bookmark Ayah",
                                                    tint = GoldAccent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }

                                            Box {
                                                IconButton(
                                                    onClick = { showAyahMoreMenu = true },
                                                    modifier = Modifier.minimumInteractiveComponentSize()
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.MoreVert,
                                                        contentDescription = if (isArabic) "خيارات الآية" else "More Ayah Options",
                                                        tint = if (isDark) Color.White.copy(alpha = 0.7f) else Color(0xFF4A637A),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                DropdownMenu(
                                                    expanded = showAyahMoreMenu,
                                                    onDismissRequest = { showAyahMoreMenu = false }
                                                ) {
                                                    val isLastMark = lastReadPosition?.surahId == activeSurah.id && lastReadPosition?.ayahNumber == ayahNumber
                                                    DropdownMenuItem(
                                                        text = {
                                                            Text(
                                                                text = if (isLastMark) {
                                                                    if (isArabic) "موضع القراءة الحالي ✓" else "Current Mark ✓"
                                                                } else {
                                                                    if (isArabic) "حفظ كموضع توقف 📌" else "Save Reading Mark 📌"
                                                                },
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                        },
                                                        onClick = {
                                                            showAyahMoreMenu = false
                                                            val resolvedLearningPage = surahAyahMetas.firstOrNull { it.ayahNumber == ayahNumber }?.page
                                                                ?: MushafDatabase.getSurahPageRange(activeSurah.id).first
                                                            bookmarkRepository.saveLastReadPosition(
                                                                surahId = activeSurah.id,
                                                                surahName = activeSurah.nameAr,
                                                                ayahNumber = ayahNumber,
                                                                ayahText = verseCleanText,
                                                                pageNumber = resolvedLearningPage,
                                                                syncKhatmah = true
                                                            )
                                                            Toast.makeText(
                                                                context,
                                                                if (isArabic) "تم حفظ موضع القراءة عند آية ﴿${QuranOfflineRepository.toArabicDigits(ayahNumber)}﴾ 📌" else "Saved at Ayah $ayahNumber 📌",
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        }
                                                    )
                                                    DropdownMenuItem(
                                                        text = { Text(if (isArabic) "نسخ الآية 📋" else "Copy Ayah 📋", fontWeight = FontWeight.SemiBold) },
                                                        onClick = {
                                                            showAyahMoreMenu = false
                                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                                            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Ayah $ayahNumber", "$verseCleanText ﴿$ayahNumber﴾"))
                                                            Toast.makeText(context, if (isArabic) "تم نسخ الآية الكريمة 📋" else "Ayah copied", Toast.LENGTH_SHORT).show()
                                                        }
                                                    )
                                                    DropdownMenuItem(
                                                        text = { Text(if (isArabic) "مشاركة كبطاقة مصورة 🖼️" else "Share as Image Card 🖼️", fontWeight = FontWeight.SemiBold) },
                                                        onClick = {
                                                            showAyahMoreMenu = false
                                                            val arabicAyahNum = QuranOfflineRepository.toArabicDigits(ayahNumber)
                                                            val cardTitle = "آية قرآنية كريمة • ${activeSurah.nameAr}"
                                                            val cardBody = "قال الله تعالى:\n\n﴿ $verseCleanText\u00A0﴿$arabicAyahNum﴾ ﴾"
                                                            val cardSource = "📖 ${activeSurah.nameAr} • الآية $arabicAyahNum"
                                                            shareAyahCardTriple = Triple(cardTitle, cardBody, cardSource)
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

                    // Closing Tasdeeq directly on the reading paper without heavy dark blocks
                    item {
                        Text(
                            text = "﴿ صَدَقَ ٱللَّهُ ٱلْعَظِيمُ ﴾",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = AmiriQuranFontFamily,
                                color = ayahGoldColor,
                                fontSize = 19.sp,
                                letterSpacing = 0.sp,
                                textAlign = TextAlign.Center,
                                textDirection = TextDirection.Rtl
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        )
                    }

                    // Next / Previous Surah Navigation Row (calm paper-harmonized buttons)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (activeSurah.id > 1) {
                                val prevId = activeSurah.id - 1
                                val prevMeta = MushafDatabase.SURAHS.find { it.id == prevId }
                                OutlinedButton(
                                    onClick = {
                                        targetAyahToScroll = 1
                                        selectedSurahMeta = prevMeta
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = cardSurfaceColor
                                    ),
                                    border = BorderStroke(0.9.dp, cardBorderColor),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = null,
                                        tint = ayahGoldColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isArabic) "السابقة: ${prevMeta?.nameAr ?: ""}" else "Prev: ${prevMeta?.nameEn ?: ""}",
                                        color = textPrimaryColor,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }

                            if (activeSurah.id < 114) {
                                val nextId = activeSurah.id + 1
                                val nextMeta = MushafDatabase.SURAHS.find { it.id == nextId }
                                OutlinedButton(
                                    onClick = {
                                        targetAyahToScroll = 1
                                        selectedSurahMeta = nextMeta
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = ayahGoldColor.copy(alpha = if (isDark) 0.14f else 0.10f)
                                    ),
                                    border = BorderStroke(0.9.dp, ayahGoldColor.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = if (isArabic) "التالية: ${nextMeta?.nameAr ?: ""}" else "Next: ${nextMeta?.nameEn ?: ""}",
                                        color = textPrimaryColor,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = ayahGoldColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (!isPageByPageMushafMode && nextSurahAfterCurrent != null) {
                        item {
                            val pullProgress = (bottomPullToNextPx / endAutoNextThresholdPx).coerceIn(0f, 1f)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp, bottom = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (isArabic) {
                                        "اسحب للأعلى للانتقال تلقائياً إلى سورة ${nextSurahAfterCurrent.nameAr} ↑"
                                    } else {
                                        "Pull up to continue to ${nextSurahAfterCurrent.nameEn} ↑"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = textPrimaryColor.copy(alpha = if (pullProgress > 0.05f) 0.9f else 0.52f),
                                        fontSize = 11.sp
                                    ),
                                    textAlign = TextAlign.Center
                                )
                                if (pullProgress > 0.02f) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    androidx.compose.material3.LinearProgressIndicator(
                                        progress = { pullProgress },
                                        color = ayahGoldColor,
                                        trackColor = cardBorderColor.copy(alpha = 0.4f),
                                        modifier = Modifier
                                            .fillMaxWidth(0.45f)
                                            .height(3.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                    )
                                }
                            }
                        }
                    }

                    // Calibrated bottom space depending on whether on-demand Mini Audio Player is shown
                    val isSurahAudioActiveOrLoadingForSpacer = (isSurahAudioPlaying || isSurahAudioLoading) && currentPlayingSurahId == activeSurah.id
                    val isMiniAudioVisibleForSpacer = !isReadingFocusMode && (isSurahAudioActiveOrLoadingForSpacer || showAudioMiniBar)
                    item {
                        Spacer(
                            modifier = Modifier.height(
                                when {
                                    !isMiniAudioVisibleForSpacer -> 24.dp
                                    isAudioPlayerExpanded -> 144.dp
                                    else -> 88.dp
                                }
                            )
                        )
                    }
                }
            }

                // Exit Focus Mode subtle floating pill when reading chrome is hidden
                AnimatedVisibility(
                    visible = isReadingFocusMode,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(top = 8.dp, end = 12.dp)
                ) {
                    Surface(
                        onClick = { isReadingFocusMode = false },
                        shape = RoundedCornerShape(20.dp),
                        color = cardSurfaceColor.copy(alpha = 0.88f),
                        border = BorderStroke(0.9.dp, cardBorderColor),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("quran_exit_focus_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FullscreenExit,
                                contentDescription = if (isArabic) "إظهار الأدوات" else "Show Controls",
                                tint = ayahGoldColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isArabic) "إظهار" else "Controls",
                                color = textPrimaryColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // COLLAPSIBLE ON-DEMAND MINI AUDIO PLAYER (Shown when playing/loading or opened via audio button)
                val isSurahActive = (isSurahAudioPlaying || isSurahAudioLoading) && currentPlayingSurahId == activeSurah.id
                AnimatedVisibility(
                    visible = !isReadingFocusMode && (isSurahActive || showAudioMiniBar),
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                ) {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isNightReadingMode) Color(0xFF061322) else Color(0xFF0B223C)
                        ),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            // Compact Single-Row Mini Player
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (isSurahAudioLoading && currentPlayingSurahId == activeSurah.id) {
                                        CircularProgressIndicator(
                                            color = GoldAccent,
                                            modifier = Modifier.size(38.dp),
                                            strokeWidth = 2.5.dp
                                        )
                                    } else {
                                        IconButton(
                                            onClick = {
                                                if (isSurahAudioPlaying && currentPlayingSurahId == activeSurah.id) {
                                                    QuranSurahAudioManager.togglePlayPause()
                                                } else {
                                                    QuranSurahAudioManager.playAyah(
                                                        context = context,
                                                        surahId = activeSurah.id,
                                                        surahName = activeSurah.nameAr,
                                                        ayahNumber = currentAyahNumber.coerceIn(1, activeSurah.verses.size),
                                                        totalAyahs = activeSurah.verses.size,
                                                        reciterId = activeReciter.id,
                                                        reciterName = if (isArabic) activeReciter.nameAr else activeReciter.nameEn
                                                    )
                                                }
                                            },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .background(GoldAccent, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (isSurahAudioPlaying && currentPlayingSurahId == activeSurah.id) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                    contentDescription = "Play/Pause",
                                                    tint = Color(0xFF0F2634),
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { showSurahReciterDialog = true }
                                    ) {
                                        Text(
                                            text = if (isArabic) activeReciter.nameAr else activeReciter.nameEn,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp
                                            ),
                                            maxLines = 1
                                        )
                                        Text(
                                            text = if (isSurahActive) {
                                                if (isArabic) {
                                                    "آية ﴿${QuranOfflineRepository.toArabicDigits(currentAyahNumber)}﴾ من ﴿${QuranOfflineRepository.toArabicDigits(activeSurah.verses.size)}﴾"
                                                } else {
                                                    "Ayah $currentAyahNumber of ${activeSurah.verses.size}"
                                                }
                                            } else {
                                                if (isArabic) "اضغط للاستماع • تغيير القارئ ▾" else "Tap to listen • Reciter ▾"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = GoldAccentLight,
                                                fontSize = 10.5.sp
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isSurahActive) {
                                        IconButton(
                                            onClick = { QuranSurahAudioManager.previousAyah(context, activeSurah.verses.size) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(20.dp))
                                        }
                                        IconButton(
                                            onClick = { QuranSurahAudioManager.nextAyah(context, activeSurah.verses.size) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(20.dp))
                                        }
                                    } else {
                                        IconButton(
                                            onClick = {
                                                showAudioMiniBar = false
                                                isAudioPlayerExpanded = false
                                            },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = if (isArabic) "إخفاء المشغل" else "Hide Player",
                                                tint = Color.White.copy(alpha = 0.72f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { isAudioPlayerExpanded = !isAudioPlayerExpanded },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = if (isAudioPlayerExpanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                                            contentDescription = if (isArabic) "توسيع المشغل" else "Expand Player",
                                            tint = GoldAccentLight,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }

                            // Expandable Extra Audio Controls (Reciter, Auto-scroll, Repeat, Offline Download + Speed, Ayah Repeat Count, Sleep Timer)
                            AnimatedVisibility(visible = isAudioPlayerExpanded) {
                                Column {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    HorizontalDivider(color = GoldAccent.copy(alpha = 0.25f))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = { showSurahReciterDialog = true },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Default.Headphones, contentDescription = "Reciter", tint = GoldAccentLight, modifier = Modifier.size(20.dp))
                                        }
                                        IconButton(
                                            onClick = {
                                                isAutoScrollEnabled = !isAutoScrollEnabled
                                                Toast.makeText(
                                                    context,
                                                    if (isAutoScrollEnabled) (if (isArabic) "التحريك التلقائي مفعّل" else "Auto-scroll on")
                                                    else (if (isArabic) "التحريك التلقائي معطّل" else "Auto-scroll off"),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .background(if (isAutoScrollEnabled) GoldAccent.copy(alpha = 0.22f) else Color.Transparent, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.SwapVert, contentDescription = "Auto Scroll", tint = if (isAutoScrollEnabled) GoldAccent else Color.White.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
                                            }
                                        }
                                        IconButton(
                                            onClick = { QuranSurahAudioManager.cycleRepeatMode() },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .background(if (repeatMode != QuranAudioRepeatMode.OFF) GoldAccent.copy(alpha = 0.22f) else Color.Transparent, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (repeatMode == QuranAudioRepeatMode.REPEAT_AYAH) Icons.Default.RepeatOne else Icons.Default.Repeat,
                                                    contentDescription = "Repeat",
                                                    tint = if (repeatMode != QuranAudioRepeatMode.OFF) GoldAccent else Color.White.copy(alpha = 0.6f),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = {
                                                downloadDialogTitle = if (isArabic) "جاري تحميل سورة ${activeSurah.nameAr} بصوت ${activeReciter.nameAr}" else "Downloading Surah"
                                                showDownloadProgressDialog = true
                                                QuranSurahAudioManager.downloadSurahAudio(context, activeReciter.id, activeSurah.id) { success ->
                                                    showDownloadProgressDialog = false
                                                    val msg = if (success) {
                                                        if (isArabic) "تم تحميل سورة ${activeSurah.nameAr} بنجاح 💾" else "Surah downloaded 💾"
                                                    } else {
                                                        if (isArabic) "تعذر تنزيل السورة" else "Download failed"
                                                    }
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Default.Download, contentDescription = "Download Surah", tint = GoldAccent, modifier = Modifier.size(20.dp))
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // Compact Pills Row: Playback Speed • Multi-Pass Ayah Repeat • Sleep Timer
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val isSpeedCustom = kotlin.math.abs(surahPlaybackSpeed - 1.0f) > 0.04f
                                        val speedLabel = String.format(Locale.US, "%.2fx", surahPlaybackSpeed).replace(".00x", ".0x")
                                        Surface(
                                            onClick = { QuranSurahAudioManager.cyclePlaybackSpeed(context) },
                                            shape = RoundedCornerShape(50),
                                            color = if (isSpeedCustom) GoldAccent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f),
                                            border = BorderStroke(1.dp, if (isSpeedCustom) GoldAccent else Color.White.copy(alpha = 0.22f)),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("surah_speed_chip")
                                        ) {
                                            Text(
                                                text = "🚀 $speedLabel",
                                                color = if (isSpeedCustom) GoldAccentLight else Color.White,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                            )
                                        }

                                        val repeatChipActive = surahAyahRepeatCount != 1
                                        val repeatChipLabel = when {
                                            surahAyahRepeatCount < 0 ->
                                                if (isArabic) "🔁 تكرار: ∞ ($surahCurrentAyahRepeatIter)" else "🔁 Loop: ∞ ($surahCurrentAyahRepeatIter)"
                                            surahAyahRepeatCount > 1 ->
                                                if (isArabic) "🔁 تكرار: $surahCurrentAyahRepeatIter/$surahAyahRepeatCount" else "🔁 Repeat: $surahCurrentAyahRepeatIter/$surahAyahRepeatCount"
                                            else ->
                                                if (isArabic) "🔁 تكرار الآية: 1×" else "🔁 Repeat: 1×"
                                        }
                                        Surface(
                                            onClick = {
                                                val nextCount = QuranSurahAudioManager.cycleAyahRepeatCount()
                                                val msg = when {
                                                    nextCount < 0 -> if (isArabic) "تكرار الآية الحالية بلا حدود 🔁" else "Looping current ayah ∞"
                                                    nextCount > 1 -> if (isArabic) "تكرار الآية $nextCount مرات للتدبر والحفظ" else "Repeat each ayah $nextCount times"
                                                    else -> if (isArabic) "الوضع الطبيعي (مرة واحدة لكل آية)" else "Single pass per ayah"
                                                }
                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                            },
                                            shape = RoundedCornerShape(50),
                                            color = if (repeatChipActive) GoldAccent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f),
                                            border = BorderStroke(1.dp, if (repeatChipActive) GoldAccent else Color.White.copy(alpha = 0.22f)),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("surah_repeat_count_chip")
                                        ) {
                                            Text(
                                                text = repeatChipLabel,
                                                color = if (repeatChipActive) GoldAccentLight else Color.White,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                            )
                                        }

                                        val sleepActive = surahSleepTimerRemainingSec > 0
                                        val sleepLabel = if (sleepActive) {
                                            String.format(
                                                Locale.US,
                                                "🌙 %02d:%02d",
                                                surahSleepTimerRemainingSec / 60,
                                                surahSleepTimerRemainingSec % 60
                                            )
                                        } else {
                                            if (isArabic) "🌙 مؤقت النوم" else "🌙 Sleep Timer"
                                        }
                                        Surface(
                                            onClick = {
                                                val presets = listOf(0, 15, 30, 45, 60)
                                                val curMin = if (surahSleepTimerRemainingSec <= 0) 0 else ((surahSleepTimerRemainingSec + 59) / 60)
                                                val nextMin = presets.firstOrNull { it > curMin } ?: 0
                                                QuranSurahAudioManager.setSleepTimer(nextMin, context)
                                                val msg = if (nextMin > 0) {
                                                    if (isArabic) "تم ضبط مؤقت النوم على $nextMin دقيقة 🌙" else "Sleep timer set for ${nextMin}m 🌙"
                                                } else {
                                                    if (isArabic) "تم إلغاء مؤقت النوم" else "Sleep timer cancelled"
                                                }
                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                            },
                                            shape = RoundedCornerShape(50),
                                            color = if (sleepActive) Color(0xFF10B981).copy(alpha = 0.24f) else Color.White.copy(alpha = 0.08f),
                                            border = BorderStroke(1.dp, if (sleepActive) Color(0xFF34D399) else Color.White.copy(alpha = 0.22f)),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("surah_sleep_timer_chip")
                                        ) {
                                            Text(
                                                text = sleepLabel,
                                                color = if (sleepActive) Color(0xFF6EE7B7) else Color.White,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Reciter Selection Dialog
    if (showSurahReciterDialog) {
        Dialog(onDismissRequest = { showSurahReciterDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.75f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "اختر القارئ 🎙️" else "Select Reciter 🎙️",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(onClick = { showSurahReciterDialog = false }, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Text("✕", fontSize = 16.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(QuranRecitersDatabase.RECITERS) { reciter ->
                            val isSelected = reciter.id == currentReciterId
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color(0xFFE6F5EE) else Color(0xFFF8FAFC)
                                ),
                                border = BorderStroke(1.dp, if (isSelected) EmeraldPrimary else Color(0xFFE2E8F0)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        QuranSurahAudioManager.selectReciter(context, reciter)
                                        selectedSurah?.let { surah ->
                                            QuranSurahAudioManager.playAyah(
                                                context = context,
                                                surahId = surah.id,
                                                surahName = surah.nameAr,
                                                ayahNumber = currentAyahNumber.coerceIn(1, surah.verses.size),
                                                totalAyahs = surah.verses.size,
                                                reciterId = reciter.id,
                                                reciterName = if (isArabic) reciter.nameAr else reciter.nameEn
                                            )
                                        }
                                        showSurahReciterDialog = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(reciter.avatarEmoji, fontSize = 24.sp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isArabic) reciter.nameAr else reciter.nameEn,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2
                                            )
                                            Text(
                                                text = if (isArabic) reciter.styleAr else reciter.styleEn,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    if (isSelected) {
                                        Icon(imageVector = Icons.Default.VolumeUp, contentDescription = "Active", tint = EmeraldPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Interactive Tap-on-Ayah Action Sheet for Continuous Medina Mushaf Mode
    val tappedSurah = selectedSurah
    val activeTappedAyah = tappedAyahNumber
    if (tappedSurah != null && activeTappedAyah != null && activeTappedAyah in 1..tappedSurah.verses.size) {
        val rawTappedText = tappedSurah.verses[activeTappedAyah - 1]
        val cleanTappedText = if (activeTappedAyah == 1) {
            QuranOfflineRepository.cleanFirstAyahText(tappedSurah.id, rawTappedText)
        } else {
            rawTappedText.replace("\uFEFF", "").trim()
        }
        val cleanDialogSurahName = MushafDatabase.SURAHS.find { it.id == tappedSurah.id }?.nameAr
            ?: tappedSurah.nameAr.removePrefix("سورة").removePrefix("سُورَةُ").replace("ٱ", "ا").trim()
        val tappedMeta = surahAyahMetas.firstOrNull { it.ayahNumber == activeTappedAyah }
        val resolvedPage = tappedMeta?.page ?: MushafDatabase.getSurahPageRange(tappedSurah.id).first
        val isRecitingThisAyah = isSurahAudioPlaying && currentPlayingSurahId == tappedSurah.id && currentAyahNumber == activeTappedAyah
        val isBookmarked = bookmarks.any { !it.isPageBookmark && it.surahId == tappedSurah.id && it.ayahNumber == activeTappedAyah }
        val isSavedReadingMark = lastReadPosition?.surahId == tappedSurah.id && lastReadPosition?.ayahNumber == activeTappedAyah
        val isSajdahAyah = QuranMetadataHelper.isSajdahAyah(tappedSurah.id, activeTappedAyah)

        val existingAyahNote = bookmarkRepository.getAyahNote(tappedSurah.id, activeTappedAyah)

        UthmaniAyahActionDialog(
            surahNameAr = cleanDialogSurahName,
            surahNameEn = tappedSurah.nameEn,
            ayahNumber = activeTappedAyah,
            ayahText = QuranOfflineRepository.formatUthmaniForFont(cleanTappedText, selectedQuranFont),
            ayahMeta = tappedMeta,
            isArabic = isArabic,
            isDark = isDark,
            isRecitingThisAyah = isRecitingThisAyah,
            isBookmarked = isBookmarked,
            isSavedReadingMark = isSavedReadingMark,
            isSajdahAyah = isSajdahAyah,
            activeFontFamily = activeFontFamily,
            existingNote = existingAyahNote,
            onSaveNote = { newNote ->
                bookmarkRepository.saveAyahNote(
                    surahId = tappedSurah.id,
                    surahName = tappedSurah.nameAr,
                    ayahNumber = activeTappedAyah,
                    ayahText = cleanTappedText,
                    pageNumber = resolvedPage,
                    note = newNote
                )
                Toast.makeText(
                    context,
                    if (newNote.isNotBlank()) {
                        if (isArabic) "تم حفظ الملاحظة في المحفوظات 📝" else "Note saved to bookmarks 📝"
                    } else {
                        if (isArabic) "تم مسح الملاحظة" else "Note cleared"
                    },
                    Toast.LENGTH_SHORT
                ).show()
            },
            onPlayOrPause = {
                if (isRecitingThisAyah) {
                    QuranSurahAudioManager.togglePlayPause()
                } else {
                    QuranSurahAudioManager.playAyah(
                        context = context,
                        surahId = tappedSurah.id,
                        surahName = tappedSurah.nameAr,
                        ayahNumber = activeTappedAyah,
                        totalAyahs = tappedSurah.verses.size,
                        reciterId = activeReciter.id,
                        reciterName = if (isArabic) activeReciter.nameAr else activeReciter.nameEn
                    )
                }
                tappedAyahNumber = null
            },
            onOpenTafseer = {
                val targetPair = tappedSurah.id to activeTappedAyah
                tappedAyahNumber = null
                showTafseerFocusAyah = targetPair
                showTafseerPageModal = resolvedPage
            },
            onSaveReadingMark = {
                bookmarkRepository.saveLastReadPosition(
                    surahId = tappedSurah.id,
                    surahName = tappedSurah.nameAr,
                    ayahNumber = activeTappedAyah,
                    ayahText = cleanTappedText,
                    pageNumber = resolvedPage,
                    syncKhatmah = true
                )
                Toast.makeText(
                    context,
                    if (isArabic) "تم حفظ موضع الوقوف عند آية ${QuranOfflineRepository.toArabicDigits(activeTappedAyah)} 📌" else "Reading mark saved 📌",
                    Toast.LENGTH_SHORT
                ).show()
                tappedAyahNumber = null
            },
            onToggleBookmark = {
                val added = bookmarkRepository.toggleBookmark(
                    surahId = tappedSurah.id,
                    surahName = tappedSurah.nameAr,
                    ayahNumber = activeTappedAyah,
                    ayahText = cleanTappedText,
                    pageNumber = resolvedPage
                )
                Toast.makeText(
                    context,
                    if (added) {
                        if (isArabic) "تم حفظ الآية في المحفوظات 🔖" else "Ayah bookmarked 🔖"
                    } else {
                        if (isArabic) "تمت إزالة الآية من المحفوظات" else "Bookmark removed"
                    },
                    Toast.LENGTH_SHORT
                ).show()
            },
            onOpenSajdahDua = {
                tappedAyahNumber = null
                showSajdahDuaDialog = QuranMetadataHelper.SAJDAH_POSITIONS.find {
                    it.surahId == tappedSurah.id && it.ayahNumber == activeTappedAyah
                }
            },
            onCopyAyah = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Ayah $activeTappedAyah", "$cleanTappedText ﴿$activeTappedAyah﴾"))
                Toast.makeText(context, if (isArabic) "تم نسخ الآية الكريمة 📋" else "Ayah copied", Toast.LENGTH_SHORT).show()
                tappedAyahNumber = null
            },
            onShareAyahCard = {
                tappedAyahNumber = null
                val arabicAyahNum = QuranOfflineRepository.toArabicDigits(activeTappedAyah)
                val cardTitle = "آية قرآنية كريمة • سورة $cleanDialogSurahName"
                val cardBody = "قال الله تعالى:\n\n﴿ $cleanTappedText\u00A0﴿$arabicAyahNum﴾ ﴾"
                val cardSource = "📖 سورة $cleanDialogSurahName • الآية $arabicAyahNum"
                shareAyahCardTriple = Triple(cardTitle, cardBody, cardSource)
            },
            onDismiss = { tappedAyahNumber = null }
        )
    }

    // Tafseer Modal Dialog
    showTafseerPageModal?.let { modalPage ->
        QuranTafseerDialog(
            pageNumber = modalPage,
            isArabic = isArabic,
            onDismiss = {
                showTafseerPageModal = null
                showTafseerFocusAyah = null
            },
            focusSurahId = showTafseerFocusAyah?.first,
            focusAyahNumber = showTafseerFocusAyah?.second
        )
    }

    // Luxury Ayah Share Card Dialog
    shareAyahCardTriple?.let { (cardTitle, cardBody, cardSource) ->
        DuaCardShareDialog(
            title = cardTitle,
            arabicText = cardBody,
            sourceOrVirtue = cardSource,
            isArabic = isArabic,
            initialTheme = CardTheme.MIDNIGHT_BLUE,
            initialFont = if (selectedQuranFont == "uthmani") CardFont.UTHMANI_MADINAH else CardFont.AMIRI_QURAN,
            onDismiss = { shareAyahCardTriple = null }
        )
    }

    // Pre-Download Progress Dialog
    if (showDownloadProgressDialog || fullQuranProgress.isDownloading) {
        Dialog(onDismissRequest = {
            if (!fullQuranProgress.isDownloading) showDownloadProgressDialog = false
        }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (downloadDialogTitle.isNotEmpty()) downloadDialogTitle else (if (isArabic) "جاري التحميل للاستماع بدون إنترنت" else "Downloading"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (fullQuranProgress.isDownloading) {
                        androidx.compose.material3.LinearProgressIndicator(
                            progress = { fullQuranProgress.progressFraction },
                            color = EmeraldPrimary,
                            trackColor = Color(0xFFE2E8F0),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${(fullQuranProgress.progressFraction * 100).toInt()}% • ${fullQuranProgress.completedSurahs} / 114 ${if (isArabic) "سورة" else "Surahs"}",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (isArabic) "السورة الحالية: ${fullQuranProgress.currentSurahName}" else "Current: ${fullQuranProgress.currentSurahName}",
                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimary, fontSize = 11.sp)
                        )
                    } else {
                        CircularProgressIndicator(color = GoldAccent)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    TextButton(
                        onClick = {
                            QuranSurahAudioManager.cancelFullQuranDownload()
                            showDownloadProgressDialog = false
                        }
                    ) {
                        Text(if (isArabic) "إلغاء / إخفاء" else "Cancel / Hide", color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Jump to Ayah Dialog
    val jumpSurah = selectedSurah
    if (showJumpToAyahDialog && jumpSurah != null) {
        var inputAyah by remember { mutableStateOf("") }
        val maxAyahs = jumpSurah.verses.size
        AlertDialog(
            onDismissRequest = { showJumpToAyahDialog = false },
            title = {
                Text(
                    text = if (isArabic) "الانتقال السريع لآية أو تلاوتها 🚀" else "Jump / Play Ayah 🚀",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = if (isArabic) "أدخل رقم الآية (من ١ إلى ${QuranOfflineRepository.toArabicDigits(maxAyahs)}):" else "Enter Ayah number (1 to $maxAyahs):",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = inputAyah,
                        onValueChange = { inputAyah = it.filter { ch -> ch.isDigit() } },
                        label = { Text(if (isArabic) "رقم الآية" else "Ayah Number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = {
                            val num = inputAyah.toIntOrNull()
                            if (num != null && num in 1..maxAyahs) {
                                val jumpPage = surahAyahMetas.firstOrNull { it.ayahNumber == num }?.page
                                    ?: MushafDatabase.getSurahPageRange(jumpSurah.id).first
                                bookmarkRepository.saveLastReadPosition(
                                    surahId = jumpSurah.id,
                                    surahName = jumpSurah.nameAr,
                                    ayahNumber = num,
                                    ayahText = jumpSurah.verses.getOrElse(num - 1) { "" },
                                    pageNumber = jumpPage,
                                    syncKhatmah = true
                                )
                                activeMushafPageInSurah = jumpPage
                                QuranSurahAudioManager.playAyah(
                                    context = context,
                                    surahId = jumpSurah.id,
                                    surahName = jumpSurah.nameAr,
                                    ayahNumber = num,
                                    totalAyahs = maxAyahs,
                                    reciterId = activeReciter.id,
                                    reciterName = if (isArabic) activeReciter.nameAr else activeReciter.nameEn
                                )
                                targetAyahToScroll = num
                                scrollJumpNonce++
                                showJumpToAyahDialog = false
                            } else {
                                Toast.makeText(context, if (isArabic) "رقم آية غير صحيح" else "Invalid Ayah number", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White)
                    ) {
                        Text(if (isArabic) "تلاوة 🎧" else "Play 🎧", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            val num = inputAyah.toIntOrNull()
                            if (num != null && num in 1..maxAyahs) {
                                val jumpPage = surahAyahMetas.firstOrNull { it.ayahNumber == num }?.page
                                    ?: MushafDatabase.getSurahPageRange(jumpSurah.id).first
                                bookmarkRepository.saveLastReadPosition(
                                    surahId = jumpSurah.id,
                                    surahName = jumpSurah.nameAr,
                                    ayahNumber = num,
                                    ayahText = jumpSurah.verses.getOrElse(num - 1) { "" },
                                    pageNumber = jumpPage,
                                    syncKhatmah = true
                                )
                                activeMushafPageInSurah = jumpPage
                                targetAyahToScroll = num
                                scrollJumpNonce++
                                showJumpToAyahDialog = false
                            } else {
                                Toast.makeText(context, if (isArabic) "رقم آية غير صحيح" else "Invalid Ayah number", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color.Black)
                    ) {
                        Text(if (isArabic) "انتقال 📖" else "Jump 📖", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showJumpToAyahDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }

    // Full 6,236-Ayah Search Dialog
    if (showGlobalQuranSearch) {
        QuranSearchDialog(
            isArabic = isArabic,
            initialQuery = globalSearchInitialQuery,
            onNavigateToPage = {},
            onNavigateToResult = { result ->
                isReadingFocusMode = false
                val meta = MushafDatabase.SURAHS.find { it.id == result.surahNumber }
                if (meta != null) {
                    val safeAyah = result.ayahNumber.coerceAtLeast(1)
                    targetAyahToScroll = safeAyah
                    scrollJumpNonce++
                    activeMushafPageInSurah = result.pageNumber.coerceAtLeast(1)
                    if (selectedSurahMeta?.id == meta.id) {
                        tappedAyahNumber = safeAyah
                    } else {
                        selectedSurahMeta = meta
                    }
                }
            },
            onDismiss = { showGlobalQuranSearch = false }
        )
    }

    // Quran Reading Mode & Accessibility Dialog (Font size & Line spacing)
    if (showFontControls) {
        QuranReadingAccessibilityDialog(
            isArabic = isArabic,
            isDark = isDark,
            fontSize = fontSize,
            onFontSizeChange = { newSize -> updateQuranFontSize(newSize) },
            lineSpacing = lineSpacingMultiplier,
            onLineSpacingChange = { newSpacing ->
                lineSpacingMultiplier = newSpacing
                val updated = settings.copy(quranLineSpacing = newSpacing)
                onUpdateSettings(updated)
                settingsDataStore.saveSettings(updated)
            },
            selectedQuranFont = selectedQuranFont,
            onSelectQuranFont = {
                selectedQuranFont = it
                QuranOfflineRepository.saveReadingPreferences(context, fontKey = it)
            },
            selectedReadingTheme = selectedReadingTheme,
            onSelectReadingTheme = {
                selectedReadingTheme = it
                isNightReadingMode = (it == "dark")
                QuranOfflineRepository.saveReadingPreferences(context, readingTheme = it)
            },
            isContinuousTextMode = isContinuousTextMode,
            onToggleContinuousMode = {
                isContinuousTextMode = it
                QuranOfflineRepository.saveReadingPreferences(context, isContinuousTextMode = it)
            },
            activeFontFamily = activeFontFamily,
            onDismiss = { showFontControls = false }
        )
    }

    // Sajdah Dua Dialog
    showSajdahDuaDialog?.let { sajdah ->
        Dialog(onDismissRequest = { showSajdahDuaDialog = null }) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = cardSurfaceColor),
                border = BorderStroke(1.5.dp, GoldAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.2f))
                            .border(1.5.dp, GoldAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("۩", fontSize = 24.sp, color = GoldAccent, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isArabic) "سَجْدَةُ تِلاوَةٍ مُبَارَكَة ۩" else "Prostration of Recitation ۩",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = activeFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color.White else Color(0xFF0E3A5C),
                            fontSize = 18.sp
                        )
                    )
                    Text(
                        text = if (isArabic) "سورة ${sajdah.surahNameAr} • الآية ﴿${QuranOfflineRepository.toArabicDigits(sajdah.ayahNumber)}﴾" else "Surah ${sajdah.surahNameAr} • Ayah ${sajdah.ayahNumber}",
                        style = MaterialTheme.typography.labelSmall.copy(color = GoldAccentLight, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isDark) Color(0xFF0C223B) else Color(0xFFF7F5EE),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (isArabic) "دعاء سجود التلاوة المأثور:" else "Prophetic Prostration Dua:",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = GoldAccent
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = QuranOfflineRepository.formatUthmaniForFont(
                                    "«سَجَدَ وَجْهِيَ لِلَّذِي خَلَقَهُ وَشَقَّ سَمْعَهُ وَبَصَرَهُ بِحَوْلِهِ وَقُوَّتِهِ، فَتَبَارَكَ اللَّهُ أَحْسَنُ الْخَالِقِينَ»",
                                    selectedQuranFont
                                ),
                                fontFamily = activeFontFamily,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = textPrimaryColor,
                                    lineHeight = 24.sp,
                                    textAlign = TextAlign.Center
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = QuranOfflineRepository.formatUthmaniForFont(
                                    "«اللَّهُمَّ اكْتُبْ لِي بِهَا عِنْدَكَ أَجْرًا، وَضَعْ عَنِّي بِهَا وِزْرًا، وَاجْعَلْهَا لِي عِنْدَكَ ذُخْرًا، وَتَقَبَّلْهَا مِنِّي كَمَا تَقَبَّلْتَهَا مِنْ عَبْدِكَ دَاوُدَ»",
                                    selectedQuranFont
                                ),
                                fontFamily = activeFontFamily,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = textPrimaryColor,
                                    lineHeight = 24.sp,
                                    textAlign = TextAlign.Center
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("دعاء سجود التلاوة", "سَجَدَ وَجْهِيَ لِلَّذِي خَلَقَهُ وَشَقَّ سَمْعَهُ وَبَصَرَهُ بِحَوْلِهِ وَقُوَّتِهِ، فَتَبَارَكَ اللَّهُ أَحْسَنُ الْخَالِقِينَ"))
                                Toast.makeText(context, if (isArabic) "تم نسخ دعاء السجود 📋" else "Dua copied", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (isArabic) "نسخ الدعاء 📋" else "Copy Dua")
                        }
                        Button(
                            onClick = { showSajdahDuaDialog = null },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color.Black),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (isArabic) "تم" else "Done", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

        // Dua Khatm Al-Quran Dialog
        if (showDuaKhatmDialog) {
            Dialog(onDismissRequest = { showDuaKhatmDialog = false }) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardSurfaceColor),
                    border = BorderStroke(1.5.dp, GoldAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.85f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) "دعاء ختم القرآن الكريم 🤲" else "Dua Khatm Al-Quran 🤲",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = activeFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color.White else Color(0xFF0A1D33)
                                )
                            )
                            IconButton(onClick = { showDuaKhatmDialog = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = QuranOfflineRepository.formatUthmaniForFont(
                                    QuranMetadataHelper.DUA_KHATM_QURAN_TEXT,
                                    selectedQuranFont
                                ),
                                fontFamily = activeFontFamily,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = fontSize.sp,
                                    lineHeight = (fontSize * lineSpacingMultiplier).sp,
                                    color = textPrimaryColor,
                                    textAlign = TextAlign.Center
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                    clipboard.setPrimaryClip(android.content.ClipData.newPlainText("دعاء ختم القرآن", QuranMetadataHelper.DUA_KHATM_QURAN_TEXT))
                                    Toast.makeText(context, if (isArabic) "تم نسخ دعاء ختم القرآن 📋" else "Dua copied", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color.Black),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (isArabic) "نسخ الدعاء 📋" else "Copy 📋", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, "دعاء ختم القرآن الكريم:\n\n${QuranMetadataHelper.DUA_KHATM_QURAN_TEXT}\n\nمؤذن عمر للقرآن ومواقيت الصلاة")
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, if (isArabic) "مشاركة دعاء الختم" else "Share Dua"))
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF081C32), contentColor = GoldAccentLight),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (isArabic) "مشاركة 📤" else "Share 📤", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Universal Tasks Side Sheet / Drawer (Opens smoothly from the side)
        AnimatedVisibility(
            visible = showTasksSideSheet,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .clickable { showTasksSideSheet = false }
            )
        }

        AnimatedVisibility(
            visible = showTasksSideSheet,
            enter = slideInHorizontally(initialOffsetX = { if (isArabic) it else -it }),
            exit = slideOutHorizontally(targetOffsetX = { if (isArabic) it else -it }),
            modifier = Modifier.align(if (isArabic) Alignment.CenterEnd else Alignment.CenterStart)
        ) {
            QuranTasksSideDrawer(
                isArabic = isArabic,
                isDark = isDark,
                hasActiveSurah = selectedSurah != null,
                isContinuousTextMode = isContinuousTextMode,
                onToggleMode = {
                    isContinuousTextMode = it
                    QuranOfflineRepository.saveReadingPreferences(context, isContinuousTextMode = it)
                },
                isPageByPageMode = isPageByPageMushafMode,
                onTogglePageByPageMode = {
                    isPageByPageMushafMode = it
                    QuranOfflineRepository.saveReadingPreferences(context, isPageByPageMushafMode = it)
                },
                keepScreenOnEnabled = keepScreenOnEnabled,
                onToggleKeepScreenOn = {
                    keepScreenOnEnabled = it
                    QuranOfflineRepository.saveReadingPreferences(context, keepScreenOnEnabled = it)
                },
                isWaqfHighlightEnabled = isWaqfHighlightEnabled,
                onToggleWaqfHighlight = {
                    isWaqfHighlightEnabled = it
                    QuranOfflineRepository.saveReadingPreferences(context, isWaqfHighlightEnabled = it)
                },
                isHifzMaskEnabled = isHifzMaskEnabled,
                onToggleHifzMask = {
                    isHifzMaskEnabled = it
                    revealedHifzAyahs = emptySet()
                    QuranOfflineRepository.saveReadingPreferences(context, isHifzMaskEnabled = it)
                },
                fontSize = fontSize,
                onFontSizeChange = { newSize -> updateQuranFontSize(newSize) },
                lineSpacing = lineSpacingMultiplier,
                onLineSpacingChange = { newSpacing ->
                    lineSpacingMultiplier = newSpacing
                    val updated = settings.copy(quranLineSpacing = newSpacing)
                    onUpdateSettings(updated)
                    settingsDataStore.saveSettings(updated)
                },
                selectedQuranFont = selectedQuranFont,
                onSelectQuranFont = {
                    selectedQuranFont = it
                    QuranOfflineRepository.saveReadingPreferences(context, fontKey = it)
                },
                selectedReadingTheme = selectedReadingTheme,
                onSelectReadingTheme = {
                    selectedReadingTheme = it
                    isNightReadingMode = (it == "dark")
                    QuranOfflineRepository.saveReadingPreferences(context, readingTheme = it)
                },
                isNightMode = isNightReadingMode,
                onToggleNightMode = {
                    isNightReadingMode = it
                    val nextTheme = if (it) "dark" else "light"
                    selectedReadingTheme = nextTheme
                    QuranOfflineRepository.saveReadingPreferences(context, readingTheme = nextTheme)
                },
                isAutoScroll = isAutoScrollEnabled,
                onToggleAutoScroll = {
                    isAutoScrollEnabled = it
                    QuranOfflineRepository.saveReadingPreferences(context, isAutoScrollEnabled = it)
                },
                activeReciter = activeReciter,
                onOpenReciterDialog = {
                    showTasksSideSheet = false
                    showSurahReciterDialog = true
                },
                repeatMode = repeatMode,
                onCycleRepeatMode = { QuranSurahAudioManager.cycleRepeatMode() },
                onDownloadFullQuran = {
                    showTasksSideSheet = false
                    val isAllDownloaded = QuranSurahAudioManager.isFullQuranDownloaded(context, activeReciter.id)
                    if (!isAllDownloaded && !fullQuranProgress.isDownloading) {
                        downloadDialogTitle = if (isArabic) "جاري تحميل القرآن كاملاً بصوت ${activeReciter.nameAr}" else "Downloading Full Quran"
                        showDownloadProgressDialog = true
                        QuranSurahAudioManager.downloadFullQuran(context, activeReciter.id)
                    } else {
                        Toast.makeText(context, if (isArabic) "القرآن كامل محمّل أو قيد التحميل حالياً 💾" else "Full Quran downloaded or downloading", Toast.LENGTH_SHORT).show()
                    }
                },
                onOpenGlobalQuranSearch = {
                    showTasksSideSheet = false
                    globalSearchInitialQuery = ""
                    showGlobalQuranSearch = true
                },
                onOpenInSurahSearch = {
                    showTasksSideSheet = false
                    showInSurahSearch = true
                },
                onOpenJumpToAyah = {
                    showTasksSideSheet = false
                    showJumpToAyahDialog = true
                },
                onOpenSurahTafseer = selectedSurah?.let { surah ->
                    {
                        showTasksSideSheet = false
                        val surahPage = MushafDatabase.SURAHS.find { it.id == surah.id }?.page ?: 1
                        showTafseerPageModal = surahPage
                    }
                },
                onOpenJuzIndex = {
                    showTasksSideSheet = false
                    isReadingFocusMode = false
                    selectedSurah = null
                    selectedSurahMeta = null
                    mainSubTab = 1
                },
                onOpenBookmarks = {
                    showTasksSideSheet = false
                    isReadingFocusMode = false
                    selectedSurah = null
                    selectedSurahMeta = null
                    mainSubTab = 2
                },
                onOpenDuaKhatm = {
                    showTasksSideSheet = false
                    showDuaKhatmDialog = true
                },
                onCopySurah = selectedSurah?.let { surah ->
                    {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Surah ${surah.nameAr}", surah.verses.joinToString(" ")))
                        Toast.makeText(context, if (isArabic) "تم نسخ السورة كاملة بنجاح 📋" else "Surah copied 📋", Toast.LENGTH_SHORT).show()
                    }
                },
                onShareSurah = selectedSurah?.let { surah ->
                    {
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "${surah.nameAr}\n\n${surah.verses.joinToString(" ")}\n\nتطبيق القرآن الكريم والأذان")
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, if (isArabic) "مشاركة السورة" else "Share Surah"))
                    }
                },
                onClose = { showTasksSideSheet = false }
            )
        }
    }
}

