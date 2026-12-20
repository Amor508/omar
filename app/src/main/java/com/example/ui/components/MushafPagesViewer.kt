package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Forward5
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Replay5
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.Coil
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.audio.MushafRepeatMode
import com.example.audio.QuranMushafAudioManager
import com.example.data.BookmarkRepository
import com.example.data.QuranMetadataHelper
import com.example.data.QuranOfflineRepository
import com.example.model.QuranRecitersDatabase
import com.example.ui.screens.MushafDatabase
import com.example.ui.screens.MushafJuzData
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.example.ui.theme.UthmaniFontFamily
import com.example.util.CardFont
import com.example.util.CardTheme
import com.example.util.DuaImageShareHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun MushafPagesViewer(
    isArabic: Boolean,
    targetPage: Int? = null,
    isFullScreenMode: Boolean = false,
    onToggleFullScreen: (Boolean) -> Unit = {},
    onBack: () -> Unit = {},
    onOpenSurahList: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val totalPages = 604
    val bookmarkRepo = remember { BookmarkRepository.getInstance(context) }

    val prefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(context, "quran_prefs") }
    val savedAutoPage by bookmarkRepo.lastMushafPage.collectAsState()
    val ribbonRedPage by bookmarkRepo.ribbonRedPage.collectAsState()
    val ribbonGreenPage by bookmarkRepo.ribbonGreenPage.collectAsState()
    val ribbonGoldPage by bookmarkRepo.ribbonGoldPage.collectAsState()
    val allBookmarks by bookmarkRepo.observeBookmarks().collectAsState(initial = emptyList())
    val lastReadAyahRecord by bookmarkRepo.lastReadPosition.collectAsState()

    var paperTheme by remember {
        mutableStateOf(prefs.getString("mushaf_paper_theme", "cream") ?: "cream")
    } // "cream", "sepia", "emerald", "night"
    var mushafBrightness by remember {
        mutableFloatStateOf(prefs.getFloat("mushaf_brightness", 1.0f).coerceIn(0.35f, 1.0f))
    }
    var pageZoomScale by remember {
        mutableFloatStateOf(prefs.getFloat("mushaf_zoom_scale", 1.0f).coerceIn(1.0f, 3.0f))
    }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var isPinchingGesture by remember { mutableStateOf(false) }
    var isDraggingAudioSlider by remember { mutableStateOf(false) }
    var dragAudioFraction by remember { mutableFloatStateOf(0f) }
    var showRibbonsDialog by remember { mutableStateOf(false) }
    var showPageBookmarkDialog by remember { mutableStateOf(false) }
    var showBrightnessDialog by remember { mutableStateOf(false) }

    val initialPage = remember {
        (targetPage ?: bookmarkRepo.getSavedMushafPage()).coerceIn(1, totalPages)
    }
    val pagerState = rememberPagerState(initialPage = initialPage - 1) { totalPages }
    val currentPageNumber = pagerState.currentPage + 1

    LaunchedEffect(pagerState.currentPage) {
        panOffset = Offset.Zero
    }

    val localView = androidx.compose.ui.platform.LocalView.current

    // Screen On Lock + Final Position Save on Dispose
    DisposableEffect(localView) {
        val previousKeepScreenOn = localView.keepScreenOn
        localView.keepScreenOn = true
        var ctx = context
        while (ctx is ContextWrapper) {
            if (ctx is Activity) break
            ctx = ctx.baseContext
        }
        val activity = ctx as? Activity
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            localView.keepScreenOn = previousKeepScreenOn
            val finalPage = (pagerState.currentPage + 1).coerceIn(1, totalPages)
            val surah = MushafDatabase.SURAHS.lastOrNull { it.page <= finalPage } ?: MushafDatabase.SURAHS.first()
            bookmarkRepo.saveMushafPagePosition(
                pageNumber = finalPage,
                surahId = surah.id,
                surahName = surah.nameAr,
                syncKhatmah = true
            )
        }
    }

    // Show auto-resumed banner briefly when opening at a saved page > 1
    var showAutoResumeBanner by remember { mutableStateOf(targetPage == null && initialPage > 1) }
    LaunchedEffect(showAutoResumeBanner) {
        if (showAutoResumeBanner) {
            delay(5000)
            showAutoResumeBanner = false
        }
    }

    LaunchedEffect(targetPage) {
        if (targetPage != null && targetPage in 1..totalPages && pagerState.currentPage != targetPage - 1) {
            pagerState.scrollToPage(targetPage - 1)
        }
    }

    LaunchedEffect(Unit) {
        QuranMushafAudioManager.ensureInitialized(context)
    }

    val audioCurrentPage by QuranMushafAudioManager.currentPage.collectAsState()
    val currentReciterKey by QuranMushafAudioManager.currentReciterKey.collectAsState()
    val currentReciter = remember(currentReciterKey) {
        QuranRecitersDatabase.getReciter(currentReciterKey)
    }
    val isAudioPlaying by QuranMushafAudioManager.isPlaying.collectAsState()
    val isAudioLoading by QuranMushafAudioManager.isLoading.collectAsState()
    val repeatMode by QuranMushafAudioManager.repeatMode.collectAsState()
    val currentPositionMs by QuranMushafAudioManager.currentPositionMs.collectAsState()
    val durationMs by QuranMushafAudioManager.durationMs.collectAsState()
    val playbackSpeed by QuranMushafAudioManager.playbackSpeed.collectAsState()
    val sleepTimerSec by QuranMushafAudioManager.sleepTimerRemainingSeconds.collectAsState()

    var showReciterDialog by remember { mutableStateOf(false) }
    var showTafseerDialog by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var showMushafToolsMenu by remember { mutableStateOf(false) }
    var showMushafDownloadManagerDialog by remember { mutableStateOf(false) }
    var showSleepTimerDialog by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }
    var isHifzCurtainEnabled by remember { mutableStateOf(false) }
    var hifzRevealedLines by remember(currentPageNumber) { mutableIntStateOf(0) }
    var showRecitationControls by remember { mutableStateOf(true) }
    var isDownloadingPage by remember { mutableStateOf(false) }
    var isPageDownloaded by remember(currentPageNumber, currentReciter.id) { mutableStateOf(false) }

    LaunchedEffect(currentPageNumber, currentReciter.id, isAudioPlaying) {
        isPageDownloaded = QuranMushafAudioManager.isPageDownloaded(context, currentReciter.id, currentPageNumber)
    }

    // Preload next 2 Mushaf pages (and previous page) into Coil memory/disk cache for instant page turns
    LaunchedEffect(currentPageNumber) {
        val appCtx = context.applicationContext
        val loader = Coil.imageLoader(appCtx)
        val pagesToPrefetch = listOf(currentPageNumber + 1, currentPageNumber + 2, currentPageNumber - 1)
            .filter { it in 1..totalPages }
        pagesToPrefetch.forEach { pg ->
            val localFile = MushafDownloadHelper.getLocalPageImageFile(appCtx, pg)
            val data: Any = if (localFile.exists() && localFile.length() > 5_000L) {
                localFile
            } else {
                val fmt = String.format(Locale.US, "%03d", pg)
                "https://files.quran.app/hafs/madani/width_1024/page$fmt.png"
            }
            val req = ImageRequest.Builder(appCtx)
                .data(data)
                .allowHardware(true)
                .allowRgb565(true)
                .diskCachePolicy(CachePolicy.ENABLED)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build()
            loader.enqueue(req)
        }
    }

    // Active Surah, Juz, Hizb, and Quarter (Rub') for the current page
    val activeMushafSurah = remember(currentPageNumber) {
        MushafDatabase.SURAHS.lastOrNull { it.page <= currentPageNumber } ?: MushafDatabase.SURAHS.first()
    }
    val activeJuzNumber = remember(currentPageNumber) {
        MushafJuzData.PARTS.lastOrNull { it.page <= currentPageNumber }?.partNumber ?: 1
    }
    val activeHizbNumber = remember(currentPageNumber, activeJuzNumber) {
        val juzStartPage = MushafJuzData.PARTS.find { it.partNumber == activeJuzNumber }?.page ?: 1
        val nextJuzStartPage = MushafJuzData.PARTS.find { it.partNumber == activeJuzNumber + 1 }?.page ?: 605
        val midPage = (juzStartPage + nextJuzStartPage) / 2
        if (currentPageNumber >= midPage) (activeJuzNumber * 2) else (activeJuzNumber * 2 - 1)
    }
    val currentPageBookmark = remember(allBookmarks, currentPageNumber) {
        allBookmarks.firstOrNull { it.isPageBookmark && it.pageNumber == currentPageNumber }
    }

    val handleTogglePlay: () -> Unit = {
        if (!isAudioLoading) {
            if (isAudioPlaying) {
                QuranMushafAudioManager.pause()
            } else if (audioCurrentPage == currentPageNumber && currentPositionMs > 0) {
                QuranMushafAudioManager.resume()
            } else {
                QuranMushafAudioManager.playPageRecitation(
                    context = context,
                    pageNum = currentPageNumber,
                    reciterKey = currentReciter.id,
                    reciterName = if (isArabic) currentReciter.nameAr else currentReciter.nameEn,
                    surahName = activeMushafSurah.nameAr,
                    totalPages = totalPages
                )
            }
        }
    }

    val handlePreviousPage: () -> Unit = {
        if (currentPageNumber > 1) {
            val prevPage = currentPageNumber - 1
            scope.launch { pagerState.animateScrollToPage(prevPage - 1) }
            if (isAudioPlaying || isAudioLoading) {
                val surah = MushafDatabase.SURAHS.lastOrNull { it.page <= prevPage } ?: MushafDatabase.SURAHS.first()
                QuranMushafAudioManager.playPageRecitation(
                    context = context,
                    pageNum = prevPage,
                    reciterKey = currentReciter.id,
                    reciterName = if (isArabic) currentReciter.nameAr else currentReciter.nameEn,
                    surahName = surah.nameAr,
                    totalPages = totalPages
                )
            }
        }
    }

    val handleNextPage: () -> Unit = {
        if (currentPageNumber < totalPages) {
            val nextPage = currentPageNumber + 1
            scope.launch { pagerState.animateScrollToPage(nextPage - 1) }
            if (isAudioPlaying || isAudioLoading) {
                val surah = MushafDatabase.SURAHS.lastOrNull { it.page <= nextPage } ?: MushafDatabase.SURAHS.first()
                QuranMushafAudioManager.playPageRecitation(
                    context = context,
                    pageNum = nextPage,
                    reciterKey = currentReciter.id,
                    reciterName = if (isArabic) currentReciter.nameAr else currentReciter.nameEn,
                    surahName = surah.nameAr,
                    totalPages = totalPages
                )
            }
        }
    }

    val latestAudioPage by androidx.compose.runtime.rememberUpdatedState(audioCurrentPage)

    LaunchedEffect(audioCurrentPage, isAudioPlaying, isAudioLoading) {
        if ((isAudioPlaying || isAudioLoading) && audioCurrentPage in 1..totalPages) {
            val targetIdx = audioCurrentPage - 1
            if (pagerState.currentPage != targetIdx || pagerState.settledPage != targetIdx) {
                if (pageZoomScale > 1.02f) {
                    pageZoomScale = 1.0f
                    panOffset = Offset.Zero
                }
                try {
                    pagerState.animateScrollToPage(targetIdx)
                } catch (ce: kotlinx.coroutines.CancellationException) {
                    throw ce
                } catch (_: Exception) {
                    pagerState.scrollToPage(targetIdx)
                }
                if (pagerState.currentPage != targetIdx) {
                    pagerState.scrollToPage(targetIdx)
                }
            }
        }
    }

    // Automatically save current page as last read position whenever page changes
    LaunchedEffect(pagerState.currentPage) {
        val targetPageNumber = (pagerState.currentPage + 1).coerceIn(1, totalPages)
        val surahForTargetPage = MushafDatabase.SURAHS.lastOrNull { it.page <= targetPageNumber } ?: MushafDatabase.SURAHS.first()
        bookmarkRepo.saveMushafPagePosition(
            pageNumber = targetPageNumber,
            surahId = surahForTargetPage.id,
            surahName = surahForTargetPage.nameAr,
            syncKhatmah = true
        )
    }

    // Sync audio playback ONLY once the pager animation settles so auto-advance scrolls never fight or re-trigger playback mid-animation
    LaunchedEffect(pagerState.settledPage) {
        delay(120L)
        val settledPageNumber = (pagerState.settledPage + 1).coerceIn(1, totalPages)
        if (!pagerState.isScrollInProgress &&
            (QuranMushafAudioManager.isPlaying.value || QuranMushafAudioManager.isLoading.value) &&
            latestAudioPage != settledPageNumber
        ) {
            val surahForSettledPage = MushafDatabase.SURAHS.lastOrNull { it.page <= settledPageNumber } ?: MushafDatabase.SURAHS.first()
            QuranMushafAudioManager.playPageRecitation(
                context = context,
                pageNum = settledPageNumber,
                reciterKey = currentReciter.id,
                reciterName = if (isArabic) currentReciter.nameAr else currentReciter.nameEn,
                surahName = surahForSettledPage.nameAr
            )
        }
    }

    var showIndexDialog by remember { mutableStateOf(false) }
    var directPageInput by remember { mutableStateOf("") }
    var areControlsVisible by remember { mutableStateOf(true) }

    val pageBackground = when (paperTheme) {
        "night" -> Color(0xFF0A1410)
        "sepia" -> Color(0xFFF5ECD9)
        "emerald" -> Color(0xFFECF6F0)
        else -> Color(0xFFFFFDF6)
    }

    // ColorFilter for Night, Sepia & Emerald Mushaf rendering
    val imageColorFilter = remember(paperTheme) {
        when (paperTheme) {
            "night" -> {
                val invertMatrix = ColorMatrix(
                    floatArrayOf(
                        -0.88f, 0f, 0f, 0f, 235f,
                        0f, -0.85f, 0f, 0f, 225f,
                        0f, 0f, -0.75f, 0f, 195f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                ColorFilter.colorMatrix(invertMatrix)
            }
            "sepia" -> {
                val sepiaMatrix = ColorMatrix(
                    floatArrayOf(
                        0.96f, 0f, 0f, 0f, 0f,
                        0f, 0.92f, 0f, 0f, 0f,
                        0f, 0f, 0.83f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                ColorFilter.colorMatrix(sepiaMatrix)
            }
            "emerald" -> {
                val emeraldMatrix = ColorMatrix(
                    floatArrayOf(
                        0.92f, 0f, 0f, 0f, 0f,
                        0f, 0.97f, 0f, 0f, 0f,
                        0f, 0f, 0.94f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                ColorFilter.colorMatrix(emeraldMatrix)
            }
            else -> null
        }
    }

    val bottomPadding = when {
        !areControlsVisible -> 0.dp
        showRecitationControls -> 166.dp
        else -> 76.dp
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = bottomPadding)
        ) {
            // RTL HorizontalPager so swiping right-to-left advances pages naturally when at 100% zoom,
            // while locking page-swipe during two-finger pinch or zoomed-in 2D panning
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = pageZoomScale <= 1.02f && !isPinchingGesture,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(top = if (areControlsVisible) 68.dp else 8.dp)
                ) { pageIndex ->
                    val pageNum = pageIndex + 1
                    val formatted = String.format(Locale.US, "%03d", pageNum)
                    var cdnIdx by remember(pageNum) { mutableIntStateOf(0) }
                    val urls = remember(pageNum) {
                        listOf(
                            "https://files.quran.app/hafs/madani/width_1024/page$formatted.png",
                            "https://cdn.jsdelivr.net/gh/GovarJabbar/Quran-PNG@master/$formatted.png",
                            "https://fastly.jsdelivr.net/gh/GovarJabbar/Quran-PNG@master/$formatted.png",
                            "https://raw.githubusercontent.com/GovarJabbar/Quran-PNG/master/$formatted.png"
                        )
                    }
                    val activeUrl = urls.getOrElse(cdnIdx) { urls.first() }
                    val scrollState = rememberScrollState()
                    var viewportSize by remember(pageNum) { mutableStateOf(IntSize.Zero) }
                    var contentSize by remember(pageNum) { mutableStateOf(IntSize.Zero) }

                    val currentZoom by androidx.compose.runtime.rememberUpdatedState(pageZoomScale)
                    val currentPan by androidx.compose.runtime.rememberUpdatedState(panOffset)
                    val currentViewport by androidx.compose.runtime.rememberUpdatedState(viewportSize)
                    val currentContent by androidx.compose.runtime.rememberUpdatedState(contentSize)
                    val currentScroll by androidx.compose.runtime.rememberUpdatedState(scrollState.value)

                    val pageSurah = remember(pageNum) {
                        MushafDatabase.SURAHS.lastOrNull { it.page <= pageNum } ?: MushafDatabase.SURAHS.first()
                    }
                    val pageJuz = remember(pageNum) {
                        MushafJuzData.PARTS.lastOrNull { it.page <= pageNum }?.partNumber ?: 1
                    }
                    val pageHizb = remember(pageNum, pageJuz) {
                        val juzStart = MushafJuzData.PARTS.find { it.partNumber == pageJuz }?.page ?: 1
                        val nextJuzStart = MushafJuzData.PARTS.find { it.partNumber == pageJuz + 1 }?.page ?: 605
                        val mid = (juzStart + nextJuzStart) / 2
                        if (pageNum >= mid) (pageJuz * 2) else (pageJuz * 2 - 1)
                    }
                    val isRightHandPage = pageNum % 2 == 1
                    val hasRedRibbon = ribbonRedPage == pageNum
                    val hasGreenRibbon = ribbonGreenPage == pageNum
                    val hasGoldRibbon = ribbonGoldPage == pageNum
                    val isPageBookmarked = allBookmarks.any { it.isPageBookmark && it.pageNumber == pageNum }

                    CompositionLocalProvider(LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clipToBounds()
                                .onSizeChanged { viewportSize = it }
                                .pointerInput(pageIndex) {
                                    awaitEachGesture {
                                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                        var panDragActive = false
                                        var panAccumulated = Offset.Zero
                                        val touchSlop = viewConfiguration.touchSlop

                                        while (true) {
                                            val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                                            val pressed = event.changes.filter { it.pressed }
                                            if (pressed.isEmpty()) {
                                                isPinchingGesture = false
                                                break
                                            }

                                            if (pressed.size >= 2) {
                                                isPinchingGesture = true
                                                panDragActive = true
                                                val zoomChange = event.calculateZoom()
                                                val panChange = event.calculatePan()
                                                val centroid = event.calculateCentroid(useCurrent = false)

                                                val oldScale = currentZoom
                                                val newScale = (oldScale * zoomChange).coerceIn(1.0f, 3.0f)
                                                val scaleFactor = if (oldScale > 0f) newScale / oldScale else 1f

                                                val centerX = currentViewport.width / 2f
                                                val centerY = (currentContent.height / 2f) - currentScroll.toFloat()
                                                val pivot = Offset(centroid.x - centerX, centroid.y - centerY)

                                                val rawPan = (currentPan - pivot) * scaleFactor + pivot + panChange
                                                val clamped = clampMushafPanOffset(
                                                    rawPan = rawPan,
                                                    scale = newScale,
                                                    viewportSize = currentViewport,
                                                    contentSize = currentContent,
                                                    scrollY = currentScroll
                                                )

                                                pageZoomScale = newScale
                                                panOffset = if (newScale <= 1.01f) Offset.Zero else clamped

                                                event.changes.forEach { ch ->
                                                    if (ch.positionChanged()) ch.consume()
                                                }
                                            } else {
                                                isPinchingGesture = false
                                                val scale = currentZoom
                                                if (scale > 1.02f) {
                                                    val panChange = event.calculatePan()
                                                    panAccumulated += panChange
                                                    if (panDragActive || panAccumulated.getDistance() > touchSlop) {
                                                        panDragActive = true
                                                        val clamped = clampMushafPanOffset(
                                                            rawPan = currentPan + panChange,
                                                            scale = scale,
                                                            viewportSize = currentViewport,
                                                            contentSize = currentContent,
                                                            scrollY = currentScroll
                                                        )
                                                        panOffset = clamped
                                                        event.changes.forEach { ch ->
                                                            if (ch.positionChanged()) ch.consume()
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        if (currentZoom <= 1.02f) {
                                            pageZoomScale = 1.0f
                                            panOffset = Offset.Zero
                                        }
                                        prefs.edit().putFloat("mushaf_zoom_scale", pageZoomScale).apply()
                                    }
                                }
                                .pointerInput(pageIndex) {
                                    detectTapGestures(
                                        onTap = {
                                            areControlsVisible = !areControlsVisible
                                        },
                                        onDoubleTap = { tapOffset ->
                                            if (currentZoom > 1.15f) {
                                                pageZoomScale = 1.0f
                                                panOffset = Offset.Zero
                                            } else {
                                                val targetScale = 2.0f
                                                val scaleFactor = targetScale / currentZoom.coerceAtLeast(1.0f)
                                                val centerX = currentViewport.width / 2f
                                                val centerY = (currentContent.height / 2f) - currentScroll.toFloat()
                                                val pivot = Offset(tapOffset.x - centerX, tapOffset.y - centerY)
                                                val rawPan = (currentPan - pivot) * scaleFactor + pivot
                                                pageZoomScale = targetScale
                                                panOffset = clampMushafPanOffset(
                                                    rawPan = rawPan,
                                                    scale = targetScale,
                                                    viewportSize = currentViewport,
                                                    contentSize = currentContent,
                                                    scrollY = currentScroll
                                                )
                                            }
                                            prefs.edit().putFloat("mushaf_zoom_scale", pageZoomScale).apply()
                                        }
                                    )
                                }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(
                                        state = scrollState,
                                        enabled = pageZoomScale <= 1.02f && !isPinchingGesture
                                    )
                                    .onSizeChanged { contentSize = it }
                                    .graphicsLayer {
                                        scaleX = pageZoomScale
                                        scaleY = pageZoomScale
                                        translationX = panOffset.x
                                        translationY = panOffset.y
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Authentic Ornamental Mushaf Header Margin (Juz, Hizb, Surah Name, Page & Side)
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (paperTheme == "night") Color(0xFF10221B) else GoldAccent.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 5.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isArabic) {
                                                "الجزء ${QuranOfflineRepository.toArabicDigits(pageJuz)} • الحزب ${QuranOfflineRepository.toArabicDigits(pageHizb)}"
                                            } else {
                                                "Juz $pageJuz • Hizb $pageHizb"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = UthmaniFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = if (paperTheme == "night") GoldAccentLight else Color(0xFF5C4718),
                                                fontSize = 12.5.sp
                                            )
                                        )
                                        Text(
                                            text = "سورة ${pageSurah.nameAr}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = UthmaniFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = if (paperTheme == "night") GoldAccent else Color(0xFF0E3A5C),
                                                fontSize = 13.5.sp
                                            )
                                        )
                                        Text(
                                            text = if (isArabic) {
                                                "ص ${QuranOfflineRepository.toArabicDigits(pageNum)} (${if (isRightHandPage) "يمنى" else "يسرى"})"
                                            } else {
                                                "p. $pageNum"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = UthmaniFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = if (paperTheme == "night") GoldAccentLight else Color(0xFF5C4718),
                                                fontSize = 12.sp
                                            )
                                        )
                                    }
                                }

                                // Ornamental Mushaf Page Frame
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .border(
                                            width = 1.5.dp,
                                            color = GoldAccent.copy(alpha = if (paperTheme == "night") 0.45f else 0.55f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clip(RoundedCornerShape(12.dp))
                                ) {
                                    val localOfflinePageFile = remember(pageNum, showMushafDownloadManagerDialog) {
                                        val f = MushafDownloadHelper.getLocalPageImageFile(context, pageNum)
                                        if (f.exists() && f.length() > 5_000L) f else null
                                    }
                                    val pageImageRequest = remember(activeUrl, localOfflinePageFile) {
                                        ImageRequest.Builder(context)
                                            .data(localOfflinePageFile ?: activeUrl)
                                            .crossfade(false)
                                            .allowHardware(true)
                                            .allowRgb565(true)
                                            .diskCachePolicy(coil.request.CachePolicy.ENABLED)
                                            .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
                                            .build()
                                    }
                                    SubcomposeAsyncImage(
                                        model = pageImageRequest,
                                        contentDescription = "Mushaf Page $pageNum",
                                        contentScale = ContentScale.FillWidth,
                                        colorFilter = imageColorFilter,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .wrapContentHeight(),
                                        loading = {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(520.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    CircularProgressIndicator(color = GoldAccent)
                                                    Spacer(modifier = Modifier.height(10.dp))
                                                    Text(
                                                        text = if (isArabic) "جاري تحميل صفحة ${QuranOfflineRepository.toArabicDigits(pageNum)}..." else "Loading page $pageNum...",
                                                        color = if (paperTheme == "night") GoldAccentLight else Color(0xFF0E3A5C),
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        },
                                        error = {
                                            LaunchedEffect(cdnIdx) {
                                                if (cdnIdx < urls.size - 1) {
                                                    delay(200)
                                                    cdnIdx += 1
                                                }
                                            }
                                            // Automatic Offline Uthmani Text Fallback for the Page
                                            var offlineSurah by remember(pageSurah.id) {
                                                mutableStateOf<com.example.ui.screens.QuranSurah?>(null)
                                            }
                                            LaunchedEffect(pageSurah.id) {
                                                offlineSurah = QuranOfflineRepository.getSurah(context, pageSurah.id)
                                            }
                                            val (startPg, endPg) = remember(pageSurah.id) {
                                                MushafDatabase.getSurahPageRange(pageSurah.id)
                                            }
                                            val pageVerses = remember(offlineSurah, pageNum, startPg, endPg) {
                                                val verses = offlineSurah?.verses ?: emptyList()
                                                if (verses.isEmpty()) emptyList()
                                                else {
                                                    val totalSurahPages = (endPg - startPg + 1).coerceAtLeast(1)
                                                    val pageOffset = (pageNum - startPg).coerceIn(0, totalSurahPages - 1)
                                                    val chunkSize = ((verses.size + totalSurahPages - 1) / totalSurahPages).coerceAtLeast(1)
                                                    val fromIdx = (pageOffset * chunkSize).coerceIn(0, verses.size - 1)
                                                    val toIdx = ((pageOffset + 1) * chunkSize).coerceIn(fromIdx + 1, verses.size)
                                                    verses.subList(fromIdx, toIdx).mapIndexed { i, v -> (fromIdx + i + 1) to v }
                                                }
                                            }

                                            Card(
                                                shape = RoundedCornerShape(18.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (paperTheme == "night") Color(0xFF0B223C) else Color(0xFFFFFBF0)
                                                ),
                                                border = BorderStroke(2.dp, GoldAccent),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(16.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Surface(
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = Color(0xFF0E2945),
                                                        border = BorderStroke(1.dp, GoldAccent),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                                                            horizontalAlignment = Alignment.CenterHorizontally
                                                        ) {
                                                            Text(
                                                                text = "سورة ${pageSurah.nameAr} • صفحة ${QuranOfflineRepository.toArabicDigits(pageNum)}",
                                                                fontFamily = UthmaniFontFamily,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 18.sp,
                                                                color = GoldAccentLight,
                                                                textAlign = TextAlign.Center
                                                            )
                                                            Text(
                                                                text = if (isArabic) "✨ وضع القراءة النصية العثمانية بدون إنترنت" else "✨ Offline Uthmani Text Mode",
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = Color(0xFF7DD3FC),
                                                                textAlign = TextAlign.Center
                                                            )
                                                        }
                                                    }

                                                    Spacer(modifier = Modifier.height(12.dp))

                                                    if (pageVerses.isNotEmpty()) {
                                                        Text(
                                                            text = buildAnnotatedString {
                                                                pageVerses.forEach { (ayahNum, rawText) ->
                                                                    val clean = if (ayahNum == 1) {
                                                                        QuranOfflineRepository.cleanFirstAyahText(pageSurah.id, rawText)
                                                                    } else rawText
                                                                    append(QuranOfflineRepository.formatUthmaniForFont(clean, "uthmani"))
                                                                    append(" ")
                                                                    withStyle(SpanStyle(color = GoldAccent)) {
                                                                        append(
                                                                            QuranOfflineRepository.formatMedinaVerseMarker(
                                                                                ayahNumber = ayahNum,
                                                                                fontKey = "uthmani"
                                                                            )
                                                                        )
                                                                    }
                                                                    append(" ")
                                                                }
                                                            },
                                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                                fontFamily = UthmaniFontFamily,
                                                                fontSize = (22f * pageZoomScale).sp,
                                                                lineHeight = QuranOfflineRepository.computeMushafLineHeightSp(
                                                                    fontSizeSp = 22f * pageZoomScale,
                                                                    spacingMultiplier = 1.15f,
                                                                    fontKey = "uthmani"
                                                                ).sp,
                                                                letterSpacing = 0.sp,
                                                                color = if (paperTheme == "night") Color.White else Color(0xFF14241B),
                                                                textAlign = TextAlign.Justify,
                                                                textDirection = TextDirection.Rtl
                                                            ),
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                    }

                                                    Spacer(modifier = Modifier.height(14.dp))

                                                    Button(
                                                        onClick = { cdnIdx = (cdnIdx + 1) % urls.size },
                                                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                                        shape = RoundedCornerShape(10.dp)
                                                    ) {
                                                        Text(
                                                            text = if (isArabic) "إعادة تحميل الصفحة المصورة 🔄" else "Retry Image Page 🔄",
                                                            color = Color(0xFF0F2634),
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.sp
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    )

                                    if (isHifzCurtainEnabled && pageNum == currentPageNumber && hifzRevealedLines < 15) {
                                        val revealedWeight = (0.07f + (hifzRevealedLines / 15f) * 0.86f).coerceIn(0.05f, 0.96f)
                                        val hiddenWeight = (1f - revealedWeight).coerceAtLeast(0.04f)
                                        Column(modifier = Modifier.matchParentSize()) {
                                            Spacer(modifier = Modifier.weight(revealedWeight))
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .weight(hiddenWeight)
                                                    .background(
                                                        if (paperTheme == "night") Color(0xFF06150F).copy(alpha = 0.97f)
                                                        else Color(0xFF0A261C).copy(alpha = 0.95f)
                                                    )
                                                    .clickable {
                                                        hifzRevealedLines = (hifzRevealedLines + 1).coerceAtMost(15)
                                                    },
                                                contentAlignment = Alignment.TopCenter
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(2.dp)
                                                        .background(GoldAccent)
                                                )
                                                Column(
                                                    modifier = Modifier
                                                        .align(Alignment.Center)
                                                        .padding(horizontal = 20.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.VisibilityOff,
                                                        contentDescription = null,
                                                        tint = GoldAccent,
                                                        modifier = Modifier.size(28.dp)
                                                    )
                                                    Text(
                                                        text = if (isArabic) {
                                                            "ستار مراجعة الحفظ (${QuranOfflineRepository.toArabicDigits(hifzRevealedLines)} / ١٥ سطر)"
                                                        } else {
                                                            "Hifz Curtain ($hifzRevealedLines / 15 lines)"
                                                        },
                                                        color = GoldAccentLight,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp,
                                                        textAlign = TextAlign.Center
                                                    )
                                                    Text(
                                                        text = if (isArabic) "انقر هنا لكشف السطر التالي" else "Tap anywhere on the veil to reveal next line",
                                                        color = Color.White.copy(alpha = 0.8f),
                                                        fontSize = 12.sp,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (mushafBrightness < 0.99f) {
                                        Box(
                                            modifier = Modifier
                                                .matchParentSize()
                                                .background(
                                                    Color.Black.copy(
                                                        alpha = (1f - mushafBrightness).coerceIn(0f, 0.65f)
                                                    )
                                                )
                                        )
                                    }
                                }
                            }

                            // Visual Hanging Silk Ribbon & Review Bookmark Badges on Page Corner
                            if (hasRedRibbon || hasGreenRibbon || hasGoldRibbon || isPageBookmarked) {
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(end = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    if (hasRedRibbon) {
                                        Surface(
                                            onClick = { showRibbonsDialog = true },
                                            shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
                                            color = Color(0xFFDC2626),
                                            border = BorderStroke(1.dp, GoldAccentLight),
                                            shadowElevation = 6.dp
                                        ) {
                                            Text(
                                                text = if (isArabic) "التلاوة 🔖" else "Red 🔖",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                    if (hasGreenRibbon) {
                                        Surface(
                                            onClick = { showRibbonsDialog = true },
                                            shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
                                            color = Color(0xFF059669),
                                            border = BorderStroke(1.dp, GoldAccentLight),
                                            shadowElevation = 6.dp
                                        ) {
                                            Text(
                                                text = if (isArabic) "الحفظ 📗" else "Hifz 📗",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                    if (hasGoldRibbon) {
                                        Surface(
                                            onClick = { showRibbonsDialog = true },
                                            shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
                                            color = Color(0xFFD97706),
                                            border = BorderStroke(1.dp, GoldAccentLight),
                                            shadowElevation = 6.dp
                                        ) {
                                            Text(
                                                text = if (isArabic) "التدبر 👑" else "Gold 👑",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                    if (isPageBookmarked) {
                                        Surface(
                                            onClick = { showPageBookmarkDialog = true },
                                            shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
                                            color = Color(0xFF6D28D9),
                                            border = BorderStroke(1.dp, GoldAccentLight),
                                            shadowElevation = 6.dp
                                        ) {
                                            Text(
                                                text = if (isArabic) "للمراجعة 📌" else "Review 📌",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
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

        // ==========================================
        // STREAMLINED FLOATING TOP CONTROLS
        // ==========================================
        AnimatedVisibility(
            visible = areControlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF061526).copy(alpha = 0.95f),
                border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.55f)),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isArabic) "رجوع" else "Back",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showIndexDialog = true }
                                .padding(vertical = 2.dp)
                        ) {
                            Text(
                                text = "سورة ${activeMushafSurah.nameAr}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = GoldAccentLight,
                                    fontSize = 14.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isArabic) {
                                    "ص ${QuranOfflineRepository.toArabicDigits(currentPageNumber)} • ج ${QuranOfflineRepository.toArabicDigits(activeJuzNumber)} • ح ${QuranOfflineRepository.toArabicDigits(activeHizbNumber)}"
                                } else {
                                    "p.$currentPageNumber • Juz $activeJuzNumber • Hizb $activeHizbNumber"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Paper / Night Mode Quick Toggle
                        IconButton(
                            onClick = {
                                val nextTheme = when (paperTheme) {
                                    "cream" -> "sepia"
                                    "sepia" -> "emerald"
                                    "emerald" -> "night"
                                    else -> "cream"
                                }
                                paperTheme = nextTheme
                                prefs.edit().putString("mushaf_paper_theme", nextTheme).apply()
                                val label = when (nextTheme) {
                                    "night" -> if (isArabic) "الوضع الليلي للمصحف" else "Night Mushaf Mode"
                                    "sepia" -> if (isArabic) "الورق الدافئ المريح للعين" else "Warm Sepia Paper"
                                    "emerald" -> if (isArabic) "ورق المصحف الأخضر" else "Emerald Paper"
                                    else -> if (isArabic) "ورق المدينة الكريمي" else "Medina Cream Paper"
                                }
                                Toast.makeText(context, label, Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = if (paperTheme == "night") Icons.Default.WbSunny else Icons.Default.Nightlight,
                                contentDescription = if (isArabic) "لون الورق" else "Paper Theme",
                                tint = GoldAccentLight,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        // Quick Hifz Memorization Curtain Toggle
                        IconButton(
                            onClick = {
                                isHifzCurtainEnabled = !isHifzCurtainEnabled
                                val msg = if (isHifzCurtainEnabled) {
                                    if (isArabic) "تم تفعيل ستار الحفظ — انقر لكشف الآيات سطراً بسطر" else "Hifz curtain enabled"
                                } else {
                                    if (isArabic) "تم إيقاف ستار الحفظ" else "Hifz curtain disabled"
                                }
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    if (isHifzCurtainEnabled) GoldAccent.copy(alpha = 0.22f) else Color.Transparent,
                                    CircleShape
                                )
                                .testTag("mushaf_hifz_curtain_button")
                        ) {
                            Icon(
                                imageVector = if (isHifzCurtainEnabled) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (isArabic) "ستار اختبار الحفظ" else "Hifz Curtain",
                                tint = if (isHifzCurtainEnabled) GoldAccent else GoldAccentLight,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        // Direct Review Page Bookmark Button
                        IconButton(
                            onClick = { showPageBookmarkDialog = true },
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    if (currentPageBookmark != null) GoldAccent.copy(alpha = 0.24f) else Color.Transparent,
                                    CircleShape
                                )
                                .testTag("mushaf_page_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (currentPageBookmark != null) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = if (isArabic) "علامة مراجعة للصفحة" else "Review Page Bookmark",
                                tint = if (currentPageBookmark != null) GoldAccent else GoldAccentLight,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        // Direct Mushaf Page Share Button
                        IconButton(
                            onClick = { showShareDialog = true },
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("mushaf_share_page_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = if (isArabic) "مشاركة الصفحة أو الآيات" else "Share Page or Ayahs",
                                tint = GoldAccentLight,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        // Index / Jump Pill
                        Surface(
                            onClick = { showIndexDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            color = GoldAccent,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = if (isArabic) "الفهرس" else "Index",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF051324),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }

                        // Overflow Tools Menu (Search, Tafseer, Ribbons, Hifz, Brightness, Download, Zoom)
                        Box {
                            IconButton(
                                onClick = { showMushafToolsMenu = true },
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("mushaf_tools_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = if (isArabic) "أدوات المصحف" else "Mushaf Tools",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = showMushafToolsMenu,
                                onDismissRequest = { showMushafToolsMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (currentPageBookmark != null) {
                                                if (isArabic) "تعديل علامة مراجعة هذه الصفحة 📌" else "Edit Page Review Marker 📌"
                                            } else {
                                                if (isArabic) "حفظ هذه الصفحة للمراجعة 📌" else "Bookmark Page for Review 📌"
                                            }
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            if (currentPageBookmark != null) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                            contentDescription = null,
                                            tint = if (currentPageBookmark != null) Color(0xFF6D28D9) else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        showMushafToolsMenu = false
                                        showPageBookmarkDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (isArabic) "فواصل القراءة والحفظ (٣ ألوان) 🔖" else "Reading Ribbons (3 Colors) 🔖") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Bookmark,
                                            contentDescription = null,
                                            tint = if (ribbonRedPage == currentPageNumber) Color(0xFFDC2626) else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        showMushafToolsMenu = false
                                        showRibbonsDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        val pct = (mushafBrightness * 100).toInt()
                                        Text(if (isArabic) "سطوع صفحة المصحف ($pct%) ☀️" else "Page Brightness ($pct%) ☀️")
                                    },
                                    leadingIcon = { Icon(Icons.Default.Brightness6, contentDescription = null) },
                                    onClick = {
                                        showMushafToolsMenu = false
                                        showBrightnessDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (isArabic) "ستار اختبار الحفظ (سطر بسطر)" else "Hifz Curtain (Line by Line)") },
                                    leadingIcon = { Icon(if (isHifzCurtainEnabled) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null) },
                                    onClick = {
                                        showMushafToolsMenu = false
                                        isHifzCurtainEnabled = !isHifzCurtainEnabled
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (isArabic) "مشاركة الصفحة أو الآيات" else "Share Page / Verses") },
                                    leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                                    onClick = {
                                        showMushafToolsMenu = false
                                        showShareDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (isArabic) "مدير تنزيلات مصحف المدينة (صفحات وصوت) 📥" else "Mushaf Download Manager 📥") },
                                    leadingIcon = { Icon(Icons.Default.Download, contentDescription = null) },
                                    onClick = {
                                        showMushafToolsMenu = false
                                        showMushafDownloadManagerDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (isArabic) "البحث في المصحف" else "Search Quran") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    onClick = {
                                        showMushafToolsMenu = false
                                        showSearchDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (isArabic) "تفسير آيات الصفحة" else "Page Tafseer") },
                                    leadingIcon = { Icon(Icons.Default.MenuBook, contentDescription = null) },
                                    onClick = {
                                        showMushafToolsMenu = false
                                        showTafseerDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        val pct = (pageZoomScale * 100).toInt()
                                        Text(if (isArabic) "حجم الصفحة ($pct%)" else "Zoom ($pct%)")
                                    },
                                    leadingIcon = { Icon(Icons.Default.ZoomIn, contentDescription = null) },
                                    onClick = {
                                        showMushafToolsMenu = false
                                        pageZoomScale = when {
                                            pageZoomScale < 1.35f -> 1.5f
                                            pageZoomScale < 1.85f -> 2.0f
                                            pageZoomScale < 2.35f -> 2.5f
                                            else -> 1.0f
                                        }
                                        if (pageZoomScale <= 1.01f) panOffset = Offset.Zero
                                        prefs.edit().putFloat("mushaf_zoom_scale", pageZoomScale).apply()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Subtle Quick Zoom Reset Pill when zoomed in (> 105%)
        AnimatedVisibility(
            visible = pageZoomScale > 1.05f,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 12.dp, top = if (areControlsVisible) 74.dp else 16.dp)
        ) {
            Surface(
                onClick = {
                    pageZoomScale = 1.0f
                    panOffset = Offset.Zero
                    prefs.edit().putFloat("mushaf_zoom_scale", 1.0f).apply()
                },
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF061526).copy(alpha = 0.90f),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f)),
                shadowElevation = 4.dp,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ZoomIn,
                        contentDescription = if (isArabic) "إعادة ضبط التكبير" else "Reset Zoom",
                        tint = GoldAccentLight,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isArabic) "${(pageZoomScale * 100).toInt()}% • إعادة ضبط" else "${(pageZoomScale * 100).toInt()}% • Reset",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Auto-Resume Notification Pill when opening Mushaf at last saved page
        AnimatedVisibility(
            visible = showAutoResumeBanner && !isAudioLoading,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = if (areControlsVisible) 68.dp else 16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF0E2945).copy(alpha = 0.96f),
                border = BorderStroke(1.5.dp, GoldAccent),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🔖", fontSize = 15.sp)
                    Text(
                        text = if (isArabic) {
                            "تم الفتح تلقائياً على آخر موضع: ص ${QuranOfflineRepository.toArabicDigits(currentPageNumber)} (${activeMushafSurah.nameAr})"
                        } else {
                            "Resumed at last page: $currentPageNumber"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 11.5.sp
                        )
                    )
                    if (ribbonRedPage in 1..totalPages && ribbonRedPage != currentPageNumber) {
                        Surface(
                            onClick = {
                                showAutoResumeBanner = false
                                scope.launch { pagerState.scrollToPage(ribbonRedPage - 1) }
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFDC2626)
                        ) {
                            Text(
                                text = if (isArabic) "الفاصلة (ص $ribbonRedPage)" else "Ribbon p.$ribbonRedPage",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Surface(
                        onClick = {
                            showAutoResumeBanner = false
                            scope.launch { pagerState.scrollToPage(0) }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = GoldAccent
                    ) {
                        Text(
                            text = if (isArabic) "ص ١" else "P. 1",
                            color = Color(0xFF0F2634),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // Prominent Floating Loading Indicator when preparing recitation
        AnimatedVisibility(
            visible = isAudioLoading,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = if (areControlsVisible) 68.dp else 20.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF0E2945),
                border = BorderStroke(1.5.dp, GoldAccent),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        color = GoldAccent,
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.5.dp
                    )
                    Text(
                        text = if (isArabic) "جاري جلب التلاوة المباركة... ⏳" else "Fetching recitation... ⏳",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 13.5.sp
                        )
                    )
                }
            }
        }

        // ==========================================
        // 3 COLORED MUSHAF RIBBONS & LAST POSITION DIALOG
        // ==========================================
        if (showRibbonsDialog) {
            Dialog(onDismissRequest = { showRibbonsDialog = false }) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2634)),
                    border = BorderStroke(1.5.dp, GoldAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) "فواصل المصحف الشريف وآخر موضع 🔖" else "Mushaf Ribbons & Last Position 🔖",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = GoldAccentLight
                            )
                            IconButton(onClick = { showRibbonsDialog = false }, modifier = Modifier.size(28.dp)) {
                                Text("✕", fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF163E32),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = if (isArabic) "الموضع الحالي المفتوح (محفوظ تلقائياً ✓):" else "Current Open Position (Auto-Saved ✓):",
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF34D399),
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "صفحة $currentPageNumber • سورة ${activeMushafSurah.nameAr} • الجزء $activeJuzNumber (الحزب $activeHizbNumber)",
                                    fontSize = 13.5.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                showRibbonsDialog = false
                                showPageBookmarkDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (currentPageBookmark != null) Color(0xFF3B1D5E) else Color(0xFF1A2942),
                            border = BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.8f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ribbons_dialog_page_bookmark_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (currentPageBookmark != null) {
                                            if (isArabic) "الصفحة محفوظة للمراجعة 📌 ✓" else "Page Bookmarked for Review 📌 ✓"
                                        } else {
                                            if (isArabic) "إضافة الصفحة لعلامات المراجعة 📌" else "Save Page to Review Bookmarks 📌"
                                        },
                                        fontSize = 12.5.sp,
                                        color = Color(0xFFDDD6FE),
                                        fontWeight = FontWeight.Bold
                                    )
                                    val savedNote = currentPageBookmark?.note.orEmpty()
                                    if (savedNote.isNotBlank()) {
                                        Text(
                                            text = savedNote,
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.8f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Text(
                                    text = if (currentPageBookmark != null) {
                                        if (isArabic) "تعديل" else "Edit"
                                    } else {
                                        if (isArabic) "حفظ" else "Save"
                                    },
                                    color = GoldAccentLight,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        val ribbons = listOf(
                            Triple("red", if (isArabic) "الفاصلة الحمراء (ختمة التلاوة اليومية) 🔖" else "Red Ribbon (Daily Khatmah) 🔖", Color(0xFFDC2626) to ribbonRedPage),
                            Triple("green", if (isArabic) "الفاصلة الخضراء (ختمة الحفظ والمراجعة) 📗" else "Green Ribbon (Memorization) 📗", Color(0xFF059669) to ribbonGreenPage),
                            Triple("gold", if (isArabic) "الفاصلة الذهبية (ختمة التدبر والقيام) 👑" else "Gold Ribbon (Tadabbur & Qiyam) 👑", Color(0xFFD97706) to ribbonGoldPage)
                        )

                        ribbons.forEach { (rKey, rTitle, colorAndPage) ->
                            val (rColor, rPage) = colorAndPage
                            val rSurahName = if (rPage in 1..totalPages) {
                                (MushafDatabase.SURAHS.lastOrNull { it.page <= rPage } ?: MushafDatabase.SURAHS.first()).nameAr
                            } else null

                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF162F3E)),
                                border = BorderStroke(1.dp, rColor.copy(alpha = 0.75f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = rTitle,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = Color.White,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = rColor.copy(alpha = 0.25f)
                                            ) {
                                                Text(
                                                    text = if (rPage in 1..totalPages) "ص $rPage ($rSurahName)" else if (isArabic) "غير محددة" else "Not set",
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                            if ((rKey == "green" || rKey == "gold") && rPage in 1..totalPages) {
                                                Surface(
                                                    onClick = {
                                                        bookmarkRepo.clearRibbonPage(rKey)
                                                        Toast.makeText(
                                                            context,
                                                            if (isArabic) "تم مسح الفاصلة" else "Ribbon cleared",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = Color(0xFF7F1D1D).copy(alpha = 0.8f)
                                                ) {
                                                    Text(
                                                        text = if (isArabic) "مسح" else "Clear",
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.5.sp,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                bookmarkRepo.saveRibbonPage(rKey, currentPageNumber)
                                                Toast.makeText(
                                                    context,
                                                    if (isArabic) "تم وضع $rTitle عند صفحة $currentPageNumber ✓" else "Ribbon saved at page $currentPageNumber ✓",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = rColor),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(36.dp)
                                        ) {
                                            Text(
                                                text = if (isArabic) "وضع الفاصلة هنا 📌" else "Set Here 📌",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp
                                            )
                                        }

                                        if (rPage in 1..totalPages && rPage != currentPageNumber) {
                                            Button(
                                                onClick = {
                                                    scope.launch { pagerState.scrollToPage(rPage - 1) }
                                                    showRibbonsDialog = false
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(36.dp)
                                            ) {
                                                Text(
                                                    text = if (isArabic) "انتقال إلى ص $rPage ⚡" else "Go to p.$rPage ⚡",
                                                    color = Color(0xFF0F2634),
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
            }
        }

        // ==========================================
        // REVIEW PAGE BOOKMARK DIALOG WITH CUSTOM NOTE
        // ==========================================
        if (showPageBookmarkDialog) {
            var reviewNoteText by remember(currentPageNumber, currentPageBookmark) {
                mutableStateOf(currentPageBookmark?.note ?: "")
            }
            val quickTags = if (isArabic) {
                listOf("مراجعة الحفظ", "متشابهات", "وقفة تدبر", "موضع توقف")
            } else {
                listOf("Hifz Review", "Similar Verses", "Tadabbur", "Stop Mark")
            }
            Dialog(onDismissRequest = { showPageBookmarkDialog = false }) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2634)),
                    border = BorderStroke(1.5.dp, GoldAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) "علامة مراجعة للصفحة 📌" else "Page Review Bookmark 📌",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = GoldAccentLight
                            )
                            IconButton(
                                onClick = { showPageBookmarkDialog = false },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.Close, contentDescription = if (isArabic) "إغلاق" else "Close", tint = Color.White)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF163E32),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isArabic) {
                                    "صفحة $currentPageNumber • سورة ${activeMushafSurah.nameAr} • الجزء $activeJuzNumber"
                                } else {
                                    "Page $currentPageNumber • Surah ${activeMushafSurah.nameEn} • Juz $activeJuzNumber"
                                },
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }

                        OutlinedTextField(
                            value = reviewNoteText,
                            onValueChange = { reviewNoteText = it },
                            label = { Text(if (isArabic) "ملاحظة المراجعة (اختياري)" else "Review Note (Optional)", color = GoldAccentLight) },
                            placeholder = { Text(if (isArabic) "مثال: مراجعة بداية الحزب أو موضع متشابهة..." else "e.g., Hifz review spot...", color = Color.White.copy(alpha = 0.5f)) },
                            singleLine = false,
                            maxLines = 3,
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = GoldAccent,
                                unfocusedBorderColor = GoldAccent.copy(alpha = 0.45f),
                                cursorColor = GoldAccent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("page_bookmark_note_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            quickTags.forEach { tag ->
                                Surface(
                                    onClick = { reviewNoteText = tag },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (reviewNoteText == tag) GoldAccent else Color(0xFF162F3E),
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = tag,
                                        color = if (reviewNoteText == tag) Color(0xFF0F2634) else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (currentPageBookmark != null) {
                                Button(
                                    onClick = {
                                        bookmarkRepo.removePageBookmark(currentPageNumber)
                                        Toast.makeText(
                                            context,
                                            if (isArabic) "تمت إزالة علامة المراجعة" else "Review bookmark removed",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        showPageBookmarkDialog = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF991B1B)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("remove_page_bookmark_button")
                                ) {
                                    Text(
                                        text = if (isArabic) "إزالة العلامة" else "Remove",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    bookmarkRepo.savePageBookmark(
                                        pageNumber = currentPageNumber,
                                        surahId = activeMushafSurah.id,
                                        surahName = activeMushafSurah.nameAr,
                                        note = reviewNoteText
                                    )
                                    Toast.makeText(
                                        context,
                                        if (isArabic) "تم حفظ ص $currentPageNumber في علامات المراجعة ✓" else "Saved page $currentPageNumber for review ✓",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    showPageBookmarkDialog = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("save_page_bookmark_button")
                            ) {
                                Text(
                                    text = if (isArabic) "حفظ العلامة ✓" else "Save Marker ✓",
                                    color = Color(0xFF0F2634),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // ==========================================
        // MUSHAF BRIGHTNESS DIMMER DIALOG
        // ==========================================
        if (showBrightnessDialog) {
            Dialog(onDismissRequest = { showBrightnessDialog = false }) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2634)),
                    border = BorderStroke(1.5.dp, GoldAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) "سطوع صفحة المصحف ☀️" else "Mushaf Page Brightness ☀️",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = GoldAccentLight
                            )
                            Text(
                                text = "${(mushafBrightness * 100).toInt()}%",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }
                        Slider(
                            value = mushafBrightness,
                            onValueChange = { value ->
                                val clamped = value.coerceIn(0.35f, 1.0f)
                                mushafBrightness = clamped
                                prefs.edit().putFloat("mushaf_brightness", clamped).apply()
                            },
                            valueRange = 0.35f..1.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = GoldAccent,
                                activeTrackColor = GoldAccent,
                                inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                0.50f to (if (isArabic) "هادئ 50%" else "Calm 50%"),
                                0.75f to (if (isArabic) "مريح 75%" else "Comfort 75%"),
                                1.00f to (if (isArabic) "ساطع 100%" else "Full 100%")
                            ).forEach { (preset, label) ->
                                Surface(
                                    onClick = {
                                        mushafBrightness = preset
                                        prefs.edit().putFloat("mushaf_brightness", preset).apply()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (kotlin.math.abs(mushafBrightness - preset) < 0.04f) GoldAccent else Color(0xFF162F3E),
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = label,
                                        color = if (kotlin.math.abs(mushafBrightness - preset) < 0.04f) Color(0xFF0F2634) else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = { showBrightnessDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isArabic) "تم" else "Done",
                                color = Color(0xFF0F2634),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // ==========================================
        // TAFSEER & SEARCH DIALOGS
        // ==========================================
        if (showTafseerDialog) {
            QuranTafseerDialog(
                pageNumber = currentPageNumber,
                isArabic = isArabic,
                onDismiss = { showTafseerDialog = false }
            )
        }

        if (showSearchDialog) {
            QuranSearchDialog(
                isArabic = isArabic,
                onNavigateToPage = { page ->
                    if (page in 1..totalPages) {
                        scope.launch { pagerState.scrollToPage(page - 1) }
                    }
                },
                onDismiss = { showSearchDialog = false }
            )
        }

        if (showMushafDownloadManagerDialog) {
            MushafDownloadManagerDialog(
                isArabic = isArabic,
                isDark = paperTheme == "night",
                initialPage = currentPageNumber,
                onDismiss = { showMushafDownloadManagerDialog = false }
            )
        }

        // ==========================================
        // RECITERS SELECTION DIALOG
        // ==========================================
        if (showReciterDialog) {
            Dialog(onDismissRequest = { showReciterDialog = false }) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2634)),
                    border = BorderStroke(1.5.dp, GoldAccent),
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
                                text = if (isArabic) "اختر قارئ المصحف الشريف 🎙️" else "Select Mushaf Reciter 🎙️",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = GoldAccentLight
                            )
                            IconButton(onClick = { showReciterDialog = false }, modifier = Modifier.size(28.dp)) {
                                Text("✕", fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(QuranRecitersDatabase.RECITERS) { reciter ->
                                val isSelected = reciter.id == currentReciter.id
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) Color(0xFF163E32) else Color(0xFF162F3E)
                                    ),
                                    border = BorderStroke(1.dp, if (isSelected) GoldAccent else Color.White.copy(alpha = 0.15f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            QuranMushafAudioManager.selectReciter(context, reciter.id)
                                            QuranMushafAudioManager.stopPlayback()
                                            QuranMushafAudioManager.playPageRecitation(
                                                context = context,
                                                pageNum = currentPageNumber,
                                                reciterKey = reciter.id,
                                                reciterName = if (isArabic) reciter.nameAr else reciter.nameEn,
                                                surahName = activeMushafSurah.nameAr
                                            )
                                            showReciterDialog = false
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
                                                    color = Color.White,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = if (isArabic) reciter.styleAr else reciter.styleEn,
                                                    fontSize = 11.sp,
                                                    color = GoldAccentLight.copy(alpha = 0.85f),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        if (isSelected) {
                                            Icon(imageVector = Icons.Default.VolumeUp, contentDescription = "Active", tint = GoldAccent)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ==========================================
        // INDEX & DIRECT JUMP DIALOG (3 TABS: SURAHS, JUZ/HIZB, SAVED POSITIONS)
        // ==========================================
        if (showIndexDialog) {
            var indexTab by remember { mutableIntStateOf(0) }
            var indexSearch by remember { mutableStateOf("") }
            Dialog(onDismissRequest = { showIndexDialog = false }) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2634)),
                    border = BorderStroke(1.5.dp, GoldAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.85f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) "فهرس المصحف الشريف 📖" else "Mushaf Index 📖",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = GoldAccentLight
                            )
                            IconButton(onClick = { showIndexDialog = false }, modifier = Modifier.size(28.dp)) {
                                Text("✕", fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = directPageInput,
                                onValueChange = { if (it.all { c -> c.isDigit() }) directPageInput = it },
                                placeholder = { Text(if (isArabic) "رقم الصفحة (1-604)" else "Page (1-604)", fontSize = 11.sp, color = Color.LightGray) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp)
                            )
                            Button(
                                onClick = {
                                    val p = directPageInput.toIntOrNull()
                                    if (p != null && p in 1..totalPages) {
                                        scope.launch { pagerState.scrollToPage(p - 1) }
                                        showIndexDialog = false
                                    } else {
                                        Toast.makeText(context, if (isArabic) "أدخل رقم صفحة صالح (1-604)" else "Enter 1-604", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(if (isArabic) "انتقال" else "Go", color = Color(0xFF0F2634), fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (indexTab == 0) {
                            OutlinedTextField(
                                value = indexSearch,
                                onValueChange = { indexSearch = it },
                                placeholder = { Text(if (isArabic) "ابحث باسم السورة..." else "Search Surah...", fontSize = 11.sp, color = Color.LightGray) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccent) },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        TabRow(
                            selectedTabIndex = indexTab,
                            containerColor = Color(0xFF162F3E),
                            modifier = Modifier.clip(RoundedCornerShape(10.dp)),
                            divider = {},
                            indicator = { tabPositions ->
                                TabRowDefaults.SecondaryIndicator(
                                    Modifier.tabIndicatorOffset(tabPositions[indexTab]),
                                    color = GoldAccent,
                                    height = 3.dp
                                )
                            }
                        ) {
                            Tab(
                                selected = indexTab == 0,
                                onClick = { indexTab = 0 },
                                text = { Text(if (isArabic) "السور (١١٤)" else "Surahs", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White) }
                            )
                            Tab(
                                selected = indexTab == 1,
                                onClick = { indexTab = 1 },
                                text = { Text(if (isArabic) "الأجزاء (٣٠)" else "Juz (30)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White) }
                            )
                            Tab(
                                selected = indexTab == 2,
                                onClick = { indexTab = 2 },
                                text = { Text(if (isArabic) "الفواصل 🔖" else "Marks 🔖", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White) }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        when (indexTab) {
                            0 -> {
                                val filteredList = remember(indexSearch) {
                                    if (indexSearch.isBlank()) MushafDatabase.SURAHS
                                    else MushafDatabase.SURAHS.filter {
                                        it.nameAr.contains(indexSearch.trim()) ||
                                            it.nameEn.contains(indexSearch.trim(), ignoreCase = true) ||
                                            "${it.id}" == indexSearch.trim()
                                    }
                                }
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(filteredList) { s ->
                                        val isMedinan = QuranMetadataHelper.isMedinan(s.id)
                                        val ayahsCount = MushafDatabase.getSurahTotalAyahs(s.id)
                                        Card(
                                            shape = RoundedCornerShape(10.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (s.id == activeMushafSurah.id) Color(0xFF163E32) else Color(0xFF162F3E)
                                            ),
                                            border = BorderStroke(1.dp, if (s.id == activeMushafSurah.id) GoldAccent else Color.White.copy(alpha = 0.12f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    scope.launch { pagerState.scrollToPage(s.page - 1) }
                                                    showIndexDialog = false
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(30.dp)
                                                            .clip(CircleShape)
                                                            .background(GoldAccent.copy(alpha = 0.2f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text("${s.id}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldAccentLight)
                                                    }
                                                    Column {
                                                        Text(
                                                            text = "سورة ${s.nameAr}",
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 14.sp,
                                                            color = Color.White
                                                        )
                                                        Text(
                                                            text = if (isArabic) "${if (isMedinan) "مدنية 🕌" else "مكية 🕋"} • آياتها: $ayahsCount" else "${s.nameEn} • $ayahsCount Ayahs",
                                                            fontSize = 10.5.sp,
                                                            color = Color(0xFF94A3B8)
                                                        )
                                                    }
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = GoldAccent.copy(alpha = 0.2f)
                                                ) {
                                                    Text(
                                                        text = if (isArabic) "ص ${s.page}" else "p. ${s.page}",
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = GoldAccentLight,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            1 -> {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(MushafJuzData.PARTS) { j ->
                                        Card(
                                            shape = RoundedCornerShape(10.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (j.partNumber == activeJuzNumber) Color(0xFF163E32) else Color(0xFF162F3E)
                                            ),
                                            border = BorderStroke(1.dp, if (j.partNumber == activeJuzNumber) GoldAccent else Color.White.copy(alpha = 0.12f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    scope.launch { pagerState.scrollToPage(j.page - 1) }
                                                    showIndexDialog = false
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(30.dp)
                                                            .clip(CircleShape)
                                                            .background(GoldAccent.copy(alpha = 0.2f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text("${j.partNumber}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldAccentLight)
                                                    }
                                                    Column {
                                                        Text(
                                                            text = if (isArabic) j.partNameAr else j.partNameEn,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 14.sp,
                                                            color = Color.White
                                                        )
                                                        Text(
                                                            text = if (isArabic) "الحزب ${(j.partNumber * 2) - 1} - ${j.partNumber * 2}" else "Hizb ${(j.partNumber * 2) - 1} - ${j.partNumber * 2}",
                                                            fontSize = 10.5.sp,
                                                            color = Color(0xFF94A3B8)
                                                        )
                                                    }
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = GoldAccent.copy(alpha = 0.2f)
                                                ) {
                                                    Text(
                                                        text = if (isArabic) "ص ${j.page}" else "p. ${j.page}",
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = GoldAccentLight,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            2 -> {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    item {
                                        val autoSurah = MushafDatabase.SURAHS.lastOrNull { it.page <= savedAutoPage } ?: MushafDatabase.SURAHS.first()
                                        Card(
                                            shape = RoundedCornerShape(12.dp),
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFF163E32)),
                                            border = BorderStroke(1.2.dp, GoldAccent),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    scope.launch { pagerState.scrollToPage(savedAutoPage - 1) }
                                                    showIndexDialog = false
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(
                                                        text = if (isArabic) "آخر موضع قراءة تلقائي ⚡" else "Auto-Saved Last Page ⚡",
                                                        color = GoldAccentLight,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp
                                                    )
                                                    Text(
                                                        text = "صفحة $savedAutoPage • سورة ${autoSurah.nameAr}",
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp
                                                    )
                                                }
                                                Surface(shape = RoundedCornerShape(8.dp), color = GoldAccent) {
                                                    Text(
                                                        text = if (isArabic) "فتح ص $savedAutoPage" else "Open p.$savedAutoPage",
                                                        color = Color(0xFF0F2634),
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    val savedRibbonsList = listOf(
                                        Triple("الفاصلة الحمراء (ختمة التلاوة) 🔖", ribbonRedPage, Color(0xFFDC2626)),
                                        Triple("الفاصلة الخضراء (ختمة الحفظ) 📗", ribbonGreenPage, Color(0xFF059669)),
                                        Triple("الفاصلة الذهبية (ختمة التدبر) 👑", ribbonGoldPage, Color(0xFFD97706))
                                    ).filter { it.second in 1..totalPages }

                                    items(savedRibbonsList) { (title, pg, color) ->
                                        val s = MushafDatabase.SURAHS.lastOrNull { it.page <= pg } ?: MushafDatabase.SURAHS.first()
                                        Card(
                                            shape = RoundedCornerShape(12.dp),
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFF162F3E)),
                                            border = BorderStroke(1.dp, color),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    scope.launch { pagerState.scrollToPage(pg - 1) }
                                                    showIndexDialog = false
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    Text("صفحة $pg • سورة ${s.nameAr}", color = GoldAccentLight, fontSize = 11.5.sp)
                                                }
                                                Surface(shape = RoundedCornerShape(8.dp), color = color) {
                                                    Text(
                                                        text = "ص $pg",
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.5.sp,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    lastReadAyahRecord?.let { rec ->
                                        item {
                                            Card(
                                                shape = RoundedCornerShape(12.dp),
                                                colors = CardDefaults.cardColors(containerColor = Color(0xFF162F3E)),
                                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        val pg = rec.pageNumber.coerceIn(1, totalPages)
                                                        scope.launch { pagerState.scrollToPage(pg - 1) }
                                                        showIndexDialog = false
                                                    }
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(12.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column {
                                                        Text(
                                                            text = if (isArabic) "آخر آية محفوظة في المصحف العثماني 📌" else "Last Saved Ayah 📌",
                                                            color = GoldAccentLight,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.sp
                                                        )
                                                        Text(
                                                            text = "سورة ${rec.surahName} • آية ${rec.ayahNumber} (ص ${rec.pageNumber})",
                                                            color = Color.White,
                                                            fontSize = 12.5.sp
                                                        )
                                                    }
                                                    Surface(shape = RoundedCornerShape(8.dp), color = GoldAccent.copy(alpha = 0.25f)) {
                                                        Text(
                                                            text = "ص ${rec.pageNumber}",
                                                            color = GoldAccentLight,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 11.sp,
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
                    }
                }
            }
        }

        if (showSleepTimerDialog) {
            Dialog(onDismissRequest = { showSleepTimerDialog = false }) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2634)),
                    border = BorderStroke(1.2.dp, GoldAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bedtime,
                                    contentDescription = if (isArabic) "مؤقت النوم" else "Sleep Timer",
                                    tint = GoldAccent
                                )
                                Text(
                                    text = if (isArabic) "مؤقت إيقاف التلاوة تلقائياً" else "Recitation Sleep Timer",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                            if (sleepTimerSec > 0) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF104F6E)
                                ) {
                                    Text(
                                        text = "${sleepTimerSec / 60}:${String.format(Locale.US, "%02d", sleepTimerSec % 60)}",
                                        color = Color(0xFF5EEAD4),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        val presets = listOf(10, 15, 30, 45, 60)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            presets.chunked(3).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowItems.forEach { mins ->
                                        Button(
                                            onClick = {
                                                QuranMushafAudioManager.setSleepTimer(mins)
                                                showSleepTimerDialog = false
                                                val msg = if (isArabic) "سيتم إيقاف التلاوة بعد $mins دقيقة" else "Sleep timer set for $mins min"
                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF163E32),
                                                contentColor = GoldAccentLight
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                        ) {
                                            Text(
                                                text = if (isArabic) "$mins د" else "${mins}m",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (sleepTimerSec > 0) {
                                Button(
                                    onClick = {
                                        QuranMushafAudioManager.cancelSleepTimer()
                                        showSleepTimerDialog = false
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF7F1D1D),
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                ) {
                                    Text(if (isArabic) "إلغاء المؤقت" else "Cancel Timer", fontWeight = FontWeight.Bold)
                                }
                            }
                            Button(
                                onClick = { showSleepTimerDialog = false },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    contentColor = Color(0xFF0A261C)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Text(if (isArabic) "إغلاق" else "Close", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (showShareDialog) {
            var shareText by remember(currentPageNumber) { mutableStateOf("") }
            var shareHeaderLabel by remember(currentPageNumber) {
                mutableStateOf("سورة ${activeMushafSurah.nameAr} • ص ${QuranOfflineRepository.toArabicDigits(currentPageNumber)}")
            }
            var shareLoading by remember(currentPageNumber) { mutableStateOf(true) }

            LaunchedEffect(currentPageNumber) {
                shareLoading = true
                val ayahs = runCatching {
                    QuranMushafAudioManager.getAyahsForMushafPage(context, currentPageNumber)
                }.getOrDefault(emptyList())
                val sb = StringBuilder()
                val loadedSurahs = mutableMapOf<Int, com.example.ui.screens.QuranSurah?>()
                ayahs.forEach { (sId, aNum) ->
                    val surahObj = loadedSurahs.getOrPut(sId) {
                        QuranOfflineRepository.getSurah(context, sId)
                    }
                    val rawVerse = surahObj?.verses?.getOrNull(aNum - 1)
                    if (!rawVerse.isNullOrBlank()) {
                        val cleanVerse = if (aNum == 1) {
                            QuranOfflineRepository.cleanFirstAyahText(sId, rawVerse)
                        } else {
                            rawVerse
                        }
                        if (sb.isNotEmpty()) sb.append(" ")
                        sb.append(cleanVerse)
                        sb.append(" ﴿${QuranOfflineRepository.toArabicDigits(aNum)}﴾")
                    }
                }
                if (ayahs.isNotEmpty()) {
                    val firstAyah = ayahs.first().second
                    val lastAyah = ayahs.last().second
                    shareHeaderLabel = "سورة ${activeMushafSurah.nameAr} (${QuranOfflineRepository.toArabicDigits(firstAyah)}–${QuranOfflineRepository.toArabicDigits(lastAyah)}) • ص ${QuranOfflineRepository.toArabicDigits(currentPageNumber)}"
                }
                shareText = sb.toString().ifBlank {
                    "﴿إِنَّ هَٰذَا الْقُرْآنَ يَهْدِي لِلَّتِي هِيَ أَقْوَمُ﴾\nسورة ${activeMushafSurah.nameAr} • صفحة $currentPageNumber"
                }
                shareLoading = false
            }

            Dialog(onDismissRequest = { showShareDialog = false }) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2634)),
                    border = BorderStroke(1.2.dp, GoldAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = if (isArabic) "مشاركة الصفحة" else "Share Page",
                                    tint = GoldAccent
                                )
                                Text(
                                    text = if (isArabic) "مشاركة آيات الصفحة" else "Share Page Verses",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                            IconButton(
                                onClick = { showShareDialog = false },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
                            }
                        }

                        Text(
                            text = shareHeaderLabel,
                            color = GoldAccentLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF0A1D28),
                            border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(170.dp)
                        ) {
                            if (shareLoading) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = GoldAccent)
                                }
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = QuranOfflineRepository.formatUthmaniForFont(shareText, "uthmani"),
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = UthmaniFontFamily,
                                            fontSize = 16.sp,
                                            lineHeight = 30.sp,
                                            letterSpacing = 0.sp,
                                            textDirection = TextDirection.Rtl
                                        )
                                    )
                                }
                            }
                        }

                        if (!shareLoading) {
                            Button(
                                onClick = {
                                    val excerpt = if (shareText.length > 520) {
                                        shareText.take(520).substringBeforeLast(" ") + " ..."
                                    } else {
                                        shareText
                                    }
                                    DuaImageShareHelper.shareDuaAsImage(
                                        context = context,
                                        title = shareHeaderLabel,
                                        arabicText = excerpt,
                                        sourceOrVirtue = "الجزء ${QuranOfflineRepository.toArabicDigits(activeJuzNumber)} • المصحف الشريف",
                                        theme = if (paperTheme == "night") CardTheme.MIDNIGHT_BLUE else CardTheme.ROYAL_PARCHMENT,
                                        font = CardFont.AMIRI_QURAN,
                                        showBismillah = false
                                    )
                                    showShareDialog = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    contentColor = Color(0xFF061529)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = if (isArabic) "مشاركة كبطاقة مصممة مزخرفة 🖼️" else "Share as Ornamental Card 🖼️",
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        val formatted = "$shareText\n\n[$shareHeaderLabel]"
                                        cm?.setPrimaryClip(ClipData.newPlainText("Quran Page", formatted))
                                        Toast.makeText(
                                            context,
                                            if (isArabic) "تم نسخ آيات الصفحة مضبوطة بالتشكيل ✓" else "Copied page verses ✓",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        showShareDialog = false
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF103F5B),
                                        contentColor = GoldAccentLight
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isArabic) "نسخ النص" else "Copy", fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "$shareText\n\n[$shareHeaderLabel • مؤذن عمر]")
                                        }
                                        val chooser = Intent.createChooser(sendIntent, if (isArabic) "مشاركة الآيات" else "Share Verses")
                                        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        context.startActivity(chooser)
                                        showShareDialog = false
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF1E3A5F),
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isArabic) "مشاركة نص" else "Share Text", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Compact Hifz Curtain Stepper Bar when enabled
        AnimatedVisibility(
            visible = isHifzCurtainEnabled && areControlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = if (showRecitationControls) 172.dp else 82.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF0A261C).copy(alpha = 0.96f),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f)),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "الحفظ: $hifzRevealedLines / 15" else "Hifz: $hifzRevealedLines/15",
                        color = GoldAccentLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            onClick = { hifzRevealedLines = (hifzRevealedLines - 1).coerceAtLeast(0) },
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White.copy(alpha = 0.12f)
                        ) {
                            Text("-١", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
                        }
                        Surface(
                            onClick = { hifzRevealedLines = (hifzRevealedLines + 1).coerceAtMost(15) },
                            shape = RoundedCornerShape(8.dp),
                            color = GoldAccent
                        ) {
                            Text(
                                text = if (isArabic) "+ كشف سطر" else "+ Line",
                                color = Color(0xFF0A261C),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Surface(
                            onClick = { hifzRevealedLines = if (hifzRevealedLines >= 15) 0 else 15 },
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF163E32),
                            border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = if (hifzRevealedLines >= 15) (if (isArabic) "إخفاء" else "Hide") else (if (isArabic) "كشف الكل" else "All"),
                                color = GoldAccentLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                        IconButton(
                            onClick = { isHifzCurtainEnabled = false },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // ==========================================
        // DOCKED COMPACT QURAN AUDIO PLAYER & QUICK PAGE SCRUBBER CARD
        // ==========================================
        AnimatedVisibility(
            visible = areControlsVisible,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0A261C).copy(alpha = 0.96f)),
                border = BorderStroke(0.9.dp, GoldAccent.copy(alpha = 0.6f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    // Dedicated Recitation Controller (replaces the old Quick Page Scrubber bar)
                    AnimatedVisibility(visible = showRecitationControls) {
                        val effectiveFraction = if (isDraggingAudioSlider) {
                            dragAudioFraction
                        } else if (durationMs > 0) {
                            (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        val previewPosMs = if (isDraggingAudioSlider) {
                            (dragAudioFraction * durationMs).toInt()
                        } else {
                            currentPositionMs
                        }
                        val formattedPos = QuranMushafAudioManager.formatDuration(previewPosMs)
                        val formattedDur = QuranMushafAudioManager.formatDuration(durationMs)

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                        ) {
                            // Recitation Controller Status Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(
                                                color = when {
                                                    isAudioPlaying -> Color(0xFF34D399)
                                                    isAudioLoading -> GoldAccent
                                                    else -> Color.White.copy(alpha = 0.35f)
                                                },
                                                shape = CircleShape
                                            )
                                    )
                                    Text(
                                        text = if (isArabic) {
                                            when {
                                                isAudioLoading -> "جاري التجهيز..."
                                                isAudioPlaying -> "التحكم في التلاوة"
                                                else -> "التحكم في التلاوة"
                                            }
                                        } else {
                                            when {
                                                isAudioLoading -> "Preparing..."
                                                else -> "Recitation"
                                            }
                                        },
                                        fontSize = 11.sp,
                                        color = GoldAccentLight,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    // Playback Speed Pill
                                    val speedLabel = if (kotlin.math.abs(playbackSpeed - 1.0f) < 0.05f) {
                                        "1x"
                                    } else {
                                        "${playbackSpeed.toString().trimEnd('0').trimEnd('.')}x"
                                    }
                                    Surface(
                                        onClick = { QuranMushafAudioManager.cyclePlaybackSpeed(context) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (kotlin.math.abs(playbackSpeed - 1.0f) > 0.05f) {
                                            GoldAccent.copy(alpha = 0.28f)
                                        } else {
                                            Color.White.copy(alpha = 0.10f)
                                        },
                                        border = BorderStroke(
                                            0.8.dp,
                                            if (kotlin.math.abs(playbackSpeed - 1.0f) > 0.05f) GoldAccent else Color.White.copy(alpha = 0.25f)
                                        ),
                                        modifier = Modifier.testTag("mushaf_speed_button")
                                    ) {
                                        Text(
                                            text = speedLabel,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (kotlin.math.abs(playbackSpeed - 1.0f) > 0.05f) GoldAccentLight else Color.White,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }

                                    // Sleep Timer Pill
                                    Surface(
                                        onClick = { showSleepTimerDialog = true },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (sleepTimerSec > 0) Color(0xFF104F6E) else Color.White.copy(alpha = 0.10f),
                                        border = BorderStroke(
                                            0.8.dp,
                                            if (sleepTimerSec > 0) Color(0xFF5EEAD4) else Color.White.copy(alpha = 0.25f)
                                        ),
                                        modifier = Modifier.testTag("mushaf_sleep_timer_button")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Bedtime,
                                                contentDescription = if (isArabic) "مؤقت النوم" else "Sleep Timer",
                                                tint = if (sleepTimerSec > 0) Color(0xFF34D399) else GoldAccentLight,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            if (sleepTimerSec > 0) {
                                                Text(
                                                    text = "${sleepTimerSec / 60}:${String.format(Locale.US, "%02d", sleepTimerSec % 60)}",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF34D399)
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = "$formattedPos / $formattedDur",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            // Smooth Seekable Audio Progress Slider (LTR time progression)
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Slider(
                                    value = effectiveFraction,
                                    onValueChange = { frac ->
                                        isDraggingAudioSlider = true
                                        dragAudioFraction = frac.coerceIn(0f, 1f)
                                    },
                                    onValueChangeFinished = {
                                        val targetMs = (dragAudioFraction * durationMs).toInt()
                                        isDraggingAudioSlider = false
                                        if (isAudioPlaying || currentPositionMs > 0) {
                                            QuranMushafAudioManager.seekTo(targetMs)
                                        }
                                    },
                                    enabled = durationMs > 1,
                                    colors = SliderDefaults.colors(
                                        thumbColor = GoldAccent,
                                        activeTrackColor = GoldAccent,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.22f),
                                        disabledThumbColor = GoldAccent.copy(alpha = 0.45f),
                                        disabledActiveTrackColor = GoldAccent.copy(alpha = 0.35f),
                                        disabledInactiveTrackColor = Color.White.copy(alpha = 0.14f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(26.dp)
                                        .testTag("mushaf_audio_slider")
                                )
                            }

                            // Transport Controls Row: Repeat, -5s, Prev Page, Play/Pause, Next Page, +5s, Download
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Repeat Mode Button
                                IconButton(
                                    onClick = { QuranMushafAudioManager.cycleRepeatMode() },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            if (repeatMode != MushafRepeatMode.OFF) GoldAccent.copy(alpha = 0.2f) else Color.Transparent,
                                            CircleShape
                                        )
                                        .testTag("mushaf_repeat_button")
                                ) {
                                    Icon(
                                        imageVector = if (repeatMode == MushafRepeatMode.PAGE_REPEAT) Icons.Default.RepeatOne else Icons.Default.Repeat,
                                        contentDescription = if (isArabic) "تكرار الصفحة" else "Repeat Page",
                                        tint = if (repeatMode != MushafRepeatMode.OFF) GoldAccent else Color.White.copy(alpha = 0.65f),
                                        modifier = Modifier.size(19.dp)
                                    )
                                }

                                // Rewind 5 Seconds (helps step back to the exact start of line 1 or replay a verse)
                                IconButton(
                                    onClick = { QuranMushafAudioManager.seekRelative(-5000) },
                                    enabled = isAudioPlaying || currentPositionMs > 0,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("mushaf_rewind_5s_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Replay5,
                                        contentDescription = if (isArabic) "ترجيع ٥ ثوانٍ" else "Rewind 5 seconds",
                                        tint = if (isAudioPlaying || currentPositionMs > 0) GoldAccentLight else Color.White.copy(alpha = 0.3f),
                                        modifier = Modifier.size(21.dp)
                                    )
                                }

                                // Previous Page Button
                                IconButton(
                                    onClick = handlePreviousPage,
                                    enabled = currentPageNumber > 1,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("mushaf_prev_page_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SkipPrevious,
                                        contentDescription = if (isArabic) "الصفحة السابقة" else "Previous Page",
                                        tint = if (currentPageNumber > 1) Color.White else Color.White.copy(alpha = 0.3f),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                // Primary Golden Play / Pause Button
                                if (isAudioLoading) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .background(GoldAccent.copy(alpha = 0.16f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = GoldAccent,
                                            modifier = Modifier.size(26.dp),
                                            strokeWidth = 2.8.dp
                                        )
                                    }
                                } else {
                                    IconButton(
                                        onClick = handleTogglePlay,
                                        modifier = Modifier
                                            .size(46.dp)
                                            .background(GoldAccent, CircleShape)
                                            .testTag("mushaf_play_pause_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isAudioPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = if (isArabic) "تشغيل أو إيقاف مؤقت" else "Play or Pause",
                                            tint = Color(0xFF0A261C),
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }

                                // Next Page Button
                                IconButton(
                                    onClick = handleNextPage,
                                    enabled = currentPageNumber < totalPages,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("mushaf_next_page_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SkipNext,
                                        contentDescription = if (isArabic) "الصفحة التالية" else "Next Page",
                                        tint = if (currentPageNumber < totalPages) Color.White else Color.White.copy(alpha = 0.3f),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                // Forward 5 Seconds
                                IconButton(
                                    onClick = { QuranMushafAudioManager.seekRelative(5000) },
                                    enabled = isAudioPlaying || currentPositionMs > 0,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("mushaf_forward_5s_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Forward5,
                                        contentDescription = if (isArabic) "تقديم ٥ ثوانٍ" else "Forward 5 seconds",
                                        tint = if (isAudioPlaying || currentPositionMs > 0) GoldAccentLight else Color.White.copy(alpha = 0.3f),
                                        modifier = Modifier.size(21.dp)
                                    )
                                }

                                // Offline Download Page Audio Button
                                IconButton(
                                    onClick = {
                                        if (!isDownloadingPage) {
                                            isDownloadingPage = true
                                            QuranMushafAudioManager.downloadPageAudio(context, currentPageNumber, currentReciter.id) { success ->
                                                isDownloadingPage = false
                                                isPageDownloaded = success
                                                val msg = if (success) {
                                                    if (isArabic) "تم حفظ صوت صفحة $currentPageNumber للاستماع بدون إنترنت 💾" else "Page $currentPageNumber saved offline 💾"
                                                } else {
                                                    if (isArabic) "تعذر تنزيل صوت الصفحة، تأكد من اتصال الإنترنت" else "Download failed"
                                                }
                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("mushaf_download_page_button")
                                ) {
                                    if (isDownloadingPage) {
                                        CircularProgressIndicator(color = GoldAccent, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    } else if (isPageDownloaded) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = if (isArabic) "تم التحميل" else "Downloaded",
                                            tint = Color(0xFF10B981),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Download,
                                            contentDescription = if (isArabic) "تحميل صوت الصفحة" else "Download Page",
                                            tint = GoldAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Compact Bar: Reciter Selector Chip + Surah/Page Info + Quick Toggle + Stop
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Reciter Selection Chip
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF163E32),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showReciterDialog = true }
                                .testTag("mushaf_reciter_selector")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(currentReciter.avatarEmoji, fontSize = 15.sp)
                                Text(
                                    text = if (isArabic) currentReciter.nameAr else currentReciter.nameEn,
                                    style = MaterialTheme.typography.labelMedium.copy(color = Color.White, fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Text("▾", color = GoldAccent, fontSize = 12.sp)
                            }
                        }

                        // Page & Surah Info Pill (toggles Recitation Controller panel)
                        Surface(
                            onClick = { showRecitationControls = !showRecitationControls },
                            shape = RoundedCornerShape(10.dp),
                            color = if (showRecitationControls) GoldAccent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f)
                        ) {
                            Text(
                                text = if (isArabic) "ص $currentPageNumber • ${activeMushafSurah.nameAr}" else "p. $currentPageNumber • ${activeMushafSurah.nameAr}",
                                style = MaterialTheme.typography.labelMedium.copy(color = GoldAccentLight, fontWeight = FontWeight.Bold),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            // Quick Play/Pause button when controller is collapsed
                            if (!showRecitationControls) {
                                IconButton(
                                    onClick = handleTogglePlay,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(GoldAccent.copy(alpha = 0.16f), CircleShape)
                                        .testTag("mushaf_collapsed_play_button")
                                ) {
                                    if (isAudioLoading) {
                                        CircularProgressIndicator(color = GoldAccent, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(
                                            imageVector = if (isAudioPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = if (isArabic) "تشغيل أو إيقاف" else "Play or Pause",
                                            tint = GoldAccent,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                }
                            }

                            // Collapse / Expand Recitation Controller Toggle
                            IconButton(
                                onClick = { showRecitationControls = !showRecitationControls },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("mushaf_toggle_controls_button")
                            ) {
                                Icon(
                                    imageVector = if (showRecitationControls) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                                    contentDescription = if (isArabic) "إظهار أو إخفاء متحكم التلاوة" else "Toggle Recitation Controls",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Stop button
                            if (isAudioPlaying || isAudioLoading) {
                                IconButton(
                                    onClick = { QuranMushafAudioManager.stopPlayback() },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("mushaf_stop_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = if (isArabic) "إيقاف التلاوة" else "Stop Recitation",
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(18.dp)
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

private fun clampMushafPanOffset(
    rawPan: Offset,
    scale: Float,
    viewportSize: IntSize,
    contentSize: IntSize,
    scrollY: Int
): Offset {
    if (scale <= 1.01f || viewportSize.width <= 0 || viewportSize.height <= 0) {
        return Offset.Zero
    }
    val vw = viewportSize.width.toFloat()
    val vh = viewportSize.height.toFloat()
    val cw = if (contentSize.width > 0) contentSize.width.toFloat() else vw
    val ch = if (contentSize.height > 0) contentSize.height.toFloat() else vh

    val maxX = ((cw * scale - vw) / 2f).coerceAtLeast(0f)

    val clampedY = if (ch * scale <= vh) {
        val slackY = ((vh - ch * scale) / 2f).coerceAtLeast(0f)
        rawPan.y.coerceIn(-slackY, slackY)
    } else {
        val minY = vh + scrollY.toFloat() - ch * (scale + 1f) / 2f
        val maxY = ch * (scale - 1f) / 2f + scrollY.toFloat()
        rawPan.y.coerceIn(minOf(minY, maxY), maxOf(minY, maxY))
    }

    return Offset(
        x = rawPan.x.coerceIn(-maxX, maxX),
        y = clampedY
    )
}
