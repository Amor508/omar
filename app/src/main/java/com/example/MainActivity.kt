package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.HourlyDhikrDatabase
import com.example.model.AppLanguage
import com.example.model.AlertScreenType
import com.example.model.PrayerType
import com.example.model.SoundType
import androidx.compose.foundation.layout.navigationBarsPadding
import com.example.ui.components.CitySelectorDialog
import com.example.ui.components.FloatingAudioPlayerPill
import com.example.ui.components.FloatingSpeedDialFab
import com.example.ui.components.NavTab
import com.example.audio.QuranSurahAudioManager
import com.example.audio.QuranMushafAudioManager
import com.example.ui.components.FloatingIslamicHubButton
import com.example.ui.components.DockedHomeFloatingButton
import com.example.ui.components.DockedHubMenuFloatingButton
import com.example.ui.components.UnifiedBottomNavBar
import com.example.ui.components.UnifiedNavigationRail
import com.example.ui.components.IslamicHubMenuSheet
import com.example.ui.components.OmarSplashScreen
import com.example.ui.components.PrayerAlertOverlayDialog
import com.example.ui.components.QuickTasbihDialog
import com.example.ui.components.QuranDuaReflectionDialog
import com.example.ui.components.ZakatCalculatorDialog
import com.example.data.AdminFirebaseRepository
import com.example.model.AdminBroadcastMessage
import com.example.ui.components.AdminPinAuthDialog
import com.example.ui.components.BroadcastAnnouncementDialog
import com.example.ui.screens.AdminControlPanelScreen
import com.example.ui.screens.AsmaaAllahScreen
import com.example.ui.screens.AudioScreen
import com.example.ui.screens.AzkarScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KhatmahTrackerScreen
import com.example.ui.components.FullIslamicHubMenu
import com.example.ui.screens.MoreMenuScreen

import com.example.ui.screens.MosqueFinderScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QiyamSuhoorScreen
import com.example.ui.screens.QuranAndAudioScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.screens.WorshipTrackerScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.components.WelcomeDialog
import com.example.util.DuaImageShareHelper
import com.example.viewmodel.MainViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

import com.example.widget.OmarWidgetUpdater
import com.example.ui.widgets.PrayerWidget
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    private var openDhikrDialogState = mutableStateOf(false)
    private var dhikrTitleState = mutableStateOf("")
    private var dhikrTextState = mutableStateOf("")
    private var dhikrSourceState = mutableStateOf("")
    private var openAthanOverlayState = mutableStateOf(false)
    private var alertScreenTypeState = mutableStateOf(AlertScreenType.ATHAN)
    private var alertPrayerTypeState = mutableStateOf<PrayerType?>(null)
    private var alertPrayerTimestampState = mutableStateOf(0L)
    private var alertResolvedSoundState = mutableStateOf<SoundType?>(null)
    private var openQuickTasbihState = mutableStateOf(false)
    private var showSplashScreenState = mutableStateOf(true)
    private var lastBackgroundTime = 0L
    private var lastResumeHeavySyncMs = 0L

    // Direct notification routing states
    private var targetNavTabState = mutableStateOf<NavTab?>(null)
    private var targetAzkarCategoryState = mutableStateOf<String?>(null)
    private var targetAzkarSubViewState = mutableStateOf<String?>("hub")
    private var azkarNavTriggerState = mutableIntStateOf(0)
    private var targetAzkarIdState = mutableStateOf<Int?>(null)
    private var targetMushafPageState = mutableStateOf<Int?>(null)
    private var mushafNavTriggerState = mutableIntStateOf(0)
    private var targetQuranSubViewState = mutableStateOf<String?>(null)
    private var quranSubTriggerState = mutableIntStateOf(0)
    private var targetMoreSubScreenState = mutableStateOf<String?>(null)
    private var targetReminderPrayerTypeState = mutableStateOf<PrayerType?>(null)
    private var targetAutoMarkPrayerDoneState = mutableStateOf(false)

    @OptIn(ExperimentalPermissionsApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        volumeControlStream = android.media.AudioManager.STREAM_MUSIC
        enableEdgeToEdge()

        handleNotificationIntent(intent)

        setContent {
            val settings by viewModel.settings.collectAsState()
            val selectedDate by viewModel.selectedDate.collectAsState()
            val schedule by viewModel.prayerSchedule.collectAsState()

            val isAudioPlaying by viewModel.isAudioPlaying.collectAsState()
            val currentlyPlayingSound by viewModel.currentlyPlayingSound.collectAsState()
            val isLocating by viewModel.isLocating.collectAsState()

            val isSurahAudioPlaying by QuranSurahAudioManager.isPlaying.collectAsState()

            val isMushafAudioPlaying by QuranMushafAudioManager.isPlaying.collectAsState()
            val mushafAudioTitle by QuranMushafAudioManager.currentTitle.collectAsState()
            val isMushafPaused = !isMushafAudioPlaying && mushafAudioTitle.isNotBlank()

            val isRadioPlaying by com.example.audio.QuranRadioPlayerManager.isPlaying.collectAsState()

            val isAnyAudioPlaying = isAudioPlaying || isSurahAudioPlaying || isMushafAudioPlaying || isMushafPaused || mushafAudioTitle.isNotBlank() || isRadioPlaying

            var currentTab by remember { mutableStateOf(NavTab.PRAYERS) }
            var showCitySelector by remember { mutableStateOf(false) }
            var showAthanOverlay by remember { mutableStateOf(false) }
            var showQuickTasbihModal by remember { mutableStateOf(false) }
            var showSmartAthkarModal by remember { mutableStateOf(false) }
            var showZakatCalculator by remember { mutableStateOf(false) }
            var showAudioLibraryDialog by remember { mutableStateOf(false) }
            var currentMoreSubScreen by remember { mutableStateOf("menu") }
            var mushafTargetPage by remember { mutableStateOf<Int?>(null) }
            var isFullScreenMushaf by remember { mutableStateOf(false) }
            var showIslamicHubMenu by remember { mutableStateOf(false) }
            var quranInitialView by remember { mutableStateOf<String?>("hub") }
            var quranNavTrigger by remember { mutableIntStateOf(0) }
            var activeQuranSubView by remember { mutableStateOf<String?>("hub") }
            var activeAzkarSubView by remember { mutableStateOf("hub") }
            var showWelcomeDialog by remember { mutableStateOf(false) }
            var showDevicePerformanceSetup by remember { mutableStateOf(false) }
            var pendingWelcomeAfterSetup by remember { mutableStateOf(false) }
            var dismissedMessageTrigger by remember { mutableIntStateOf(0) }
            var showAdminPinDialog by remember { mutableStateOf(false) }

            val appPrefs = remember { com.example.util.DirectBootStorage.getSharedPreferences(this@MainActivity, "app_prefs") }
            val initialLastInitVersionCode = remember {
                val savedCode = appPrefs.getInt("last_initialized_version_code", -1)
                if (savedCode == -1 && !appPrefs.getBoolean("is_first_launch", true)) {
                    // Existing installation from before v1.6
                    4
                } else {
                    savedCode
                }
            }
            val previousVersionName = remember {
                appPrefs.getString("last_initialized_version_name", "1.5") ?: "1.5"
            }
            val isAppUpdateInstall = remember {
                initialLastInitVersionCode != -1 && initialLastInitVersionCode < com.example.BuildConfig.VERSION_CODE
            }
            val hasSeenWhatsNewForCurrentVersion = remember {
                appPrefs.getInt("whats_new_seen_version_code", -1) >= com.example.BuildConfig.VERSION_CODE
            }
            var showAppInitScreen by remember {
                mutableStateOf(false)
            }
            var showWhatsNewV16Dialog by remember {
                mutableStateOf(!hasSeenWhatsNewForCurrentVersion)
            }
            var showDailyDuaPopup by remember {
                mutableStateOf(com.example.util.DailyDuaReminderManager.shouldShowDailyPopupToday(this@MainActivity))
            }
            val showSplashScreen = showSplashScreenState.value && !showAppInitScreen

            // Hoisted Scroll & Filter States so returning to any screen or menu preserves exact scroll position
            val homeListState = androidx.compose.foundation.lazy.rememberLazyListState()
            val hubMenuGridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState()
            var hubMenuCategory by remember { mutableStateOf("all") }
            val moreMenuGridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState()
            var moreMenuCategory by remember { mutableStateOf("all") }
            val azkarCategoriesListState = androidx.compose.foundation.lazy.rememberLazyListState()
            var azkarGroupFilter by remember { mutableStateOf(com.example.ui.screens.AzkarGroupFilter.ALL) }
            val quranSurahListState = androidx.compose.foundation.lazy.rememberLazyListState()
            val settingsScrollState = androidx.compose.foundation.rememberScrollState()
            var settingsSelectedCategory by remember { mutableStateOf(com.example.ui.screens.SettingsCategory.PRAYER_AZAN) }
            val hadithListState = androidx.compose.foundation.lazy.rememberLazyListState()

            // Unified Navigation Backstack: Triple(tab, moreSubScreen, reopenHubMenuSheet)
            val navBackStack = remember { androidx.compose.runtime.mutableStateListOf<Triple<NavTab, String, Boolean>>() }
            var openedFromHubMenuSheet by remember { mutableStateOf(false) }

            fun navigateToScreen(targetTab: NavTab, targetSubScreen: String = "menu", fromHubMenuSheet: Boolean = false) {
                val currentEntry = Triple(
                    currentTab,
                    if (currentTab == NavTab.MORE) currentMoreSubScreen else "menu",
                    fromHubMenuSheet
                )
                if (navBackStack.lastOrNull() != currentEntry) {
                    navBackStack.add(currentEntry)
                }
                openedFromHubMenuSheet = fromHubMenuSheet
                currentTab = targetTab
                currentMoreSubScreen = if (targetTab == NavTab.MORE) targetSubScreen else "menu"
            }

            fun navigateBack() {
                if (navBackStack.isNotEmpty()) {
                    val (prevTab, prevSubScreen, shouldReopenHubSheet) = navBackStack.removeAt(navBackStack.lastIndex)
                    currentTab = prevTab
                    currentMoreSubScreen = if (prevTab == NavTab.MORE) prevSubScreen else "menu"
                    openedFromHubMenuSheet = false
                    if (shouldReopenHubSheet) {
                        showIslamicHubMenu = true
                    }
                } else if (openedFromHubMenuSheet) {
                    openedFromHubMenuSheet = false
                    currentTab = NavTab.PRAYERS
                    currentMoreSubScreen = "menu"
                    showIslamicHubMenu = true
                } else if (currentTab == NavTab.MORE && currentMoreSubScreen != "menu") {
                    currentMoreSubScreen = "menu"
                } else if (currentTab != NavTab.PRAYERS) {
                    currentTab = NavTab.PRAYERS
                    currentMoreSubScreen = "menu"
                }
            }
            
            LaunchedEffect(currentMoreSubScreen) {
                android.util.Log.d("MainActivity", "currentMoreSubScreen changed to: $currentMoreSubScreen")
            }

            val adminRepo = remember { AdminFirebaseRepository.getInstance(this@MainActivity) }
            val isReadyForNetwork = !showAppInitScreen && !showSplashScreen
            val activeBroadcastsFlow = remember(isReadyForNetwork) {
                if (isReadyForNetwork) {
                    adminRepo.observeActiveBroadcastMessages()
                } else {
                    kotlinx.coroutines.flow.flowOf(emptyList())
                }
            }
            val activeBroadcasts by activeBroadcastsFlow.collectAsState(initial = emptyList())
            val currentUndismissedBroadcast = remember(activeBroadcasts, dismissedMessageTrigger) {
                activeBroadcasts.firstOrNull { message ->
                    val versionAllowed = message.targetMaxVersionCode == 0 || com.example.BuildConfig.VERSION_CODE <= message.targetMaxVersionCode
                    !adminRepo.isMessageDismissed(message.id) && versionAllowed
                }
            }

            LaunchedEffect(Unit) {
                val isFirstLaunch = appPrefs.getBoolean("is_first_launch", true)
                val hasCompletedDeviceSetup = settings.hasCompletedDeviceSetup
                if (initialLastInitVersionCode != com.example.BuildConfig.VERSION_CODE) {
                    appPrefs.edit()
                        .putInt("last_initialized_version_code", com.example.BuildConfig.VERSION_CODE)
                        .putString("last_initialized_version_name", com.example.BuildConfig.VERSION_NAME)
                        .apply()
                }
                if (isFirstLaunch || !hasCompletedDeviceSetup) {
                    // Auto-detect optimal device performance tier silently so installation/first launch is lightweight and immediate
                    val activityManager = getSystemService(android.content.Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
                    val memInfo = android.app.ActivityManager.MemoryInfo()
                    activityManager?.getMemoryInfo(memInfo)
                    val totalRamGb = memInfo.totalMem.toDouble() / (1024.0 * 1024.0 * 1024.0)
                    val cpuCores = Runtime.getRuntime().availableProcessors()
                    val isLowRam = activityManager?.isLowRamDevice == true
                    val detectedTier = when {
                        isLowRam || totalRamGb < 2.8 || cpuCores <= 4 -> com.example.model.DevicePerformanceTier.WEAK
                        totalRamGb >= 5.5 && cpuCores >= 8 -> com.example.model.DevicePerformanceTier.STRONG
                        else -> com.example.model.DevicePerformanceTier.MEDIUM
                    }
                    viewModel.updateSettings(
                        settings.copy(
                            devicePerformanceTier = detectedTier,
                            hasCompletedDeviceSetup = true
                        )
                    )
                    if (isFirstLaunch) {
                        appPrefs.edit().putBoolean("is_first_launch", false).apply()
                    }
                }
                viewModel.triggerBackgroundStartupIfAlreadyInitialized()
                try {
                    com.example.util.DailyDuaReminderManager.scheduleDailyNotification(this@MainActivity)
                } catch (_: Throwable) {}
                // Register app launch & installation in Firebase Firestore telemetry on background
                kotlinx.coroutines.withContext(Dispatchers.IO) {
                    try {
                        adminRepo.registerAppLaunch(settings.customCityNameAr)
                    } catch (_: Throwable) {}
                }
            }

            val latestAlertEvent by com.example.audio.AudioSynthService.latestPrayerAlertEvent.collectAsState()
            LaunchedEffect(latestAlertEvent) {
                latestAlertEvent?.let { event ->
                    val ageMs = System.currentTimeMillis() - event.timestamp
                    val alreadyCompleted = com.example.audio.AudioSynthService.hasAthanCompletedSince(event.timestamp)
                    com.example.audio.AudioSynthService.consumePrayerAlertEvent()
                    if (ageMs in -30_000L..60_000L && !alreadyCompleted) {
                        alertPrayerTypeState.value = event.prayerType
                        alertScreenTypeState.value = event.alertScreenType
                        alertPrayerTimestampState.value = event.timestamp
                        alertResolvedSoundState.value = event.resolvedSound
                        showSplashScreenState.value = false
                        showAthanOverlay = true
                    }
                }
            }

            LaunchedEffect(openAthanOverlayState.value) {
                if (openAthanOverlayState.value) {
                    showAthanOverlay = true
                    openAthanOverlayState.value = false
                }
            }

            LaunchedEffect(openQuickTasbihState.value) {
                if (openQuickTasbihState.value) {
                    showQuickTasbihModal = true
                    openQuickTasbihState.value = false
                }
            }

            LaunchedEffect(targetNavTabState.value) {
                targetNavTabState.value?.let { tab ->
                    currentTab = tab
                    if (tab != NavTab.MORE) {
                        currentMoreSubScreen = "menu"
                    }
                    targetNavTabState.value = null
                }
            }

            LaunchedEffect(targetMushafPageState.value, mushafNavTriggerState.intValue) {
                targetMushafPageState.value?.let { page ->
                    mushafTargetPage = page
                    quranInitialView = "mushaf_pages"
                    quranNavTrigger++
                    currentTab = NavTab.AUDIO
                    currentMoreSubScreen = "menu"
                    targetMushafPageState.value = null
                }
            }

            LaunchedEffect(targetQuranSubViewState.value, quranSubTriggerState.intValue) {
                targetQuranSubViewState.value?.let { subView ->
                    mushafTargetPage = null
                    quranInitialView = subView
                    quranNavTrigger++
                    currentTab = NavTab.AUDIO
                    currentMoreSubScreen = "menu"
                    targetQuranSubViewState.value = null
                }
            }

            LaunchedEffect(targetMoreSubScreenState.value) {
                targetMoreSubScreenState.value?.let { screen ->
                    currentTab = NavTab.MORE
                    currentMoreSubScreen = screen
                    targetMoreSubScreenState.value = null
                }
            }

            // Accompanist Location Permissions State for robust runtime permission handling
            var pendingLocationFeedback by remember { mutableStateOf(false) }
            val locationPermissionsState = rememberMultiplePermissionsState(
                permissions = listOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            ) { permissionsMap ->
                val areGranted = permissionsMap.values.any { it }
                if (areGranted) {
                    viewModel.requestAutoLocation(showFeedback = pendingLocationFeedback)
                }
                pendingLocationFeedback = false
            }

            val requestCurrentGpsLocation: () -> Unit = {
                val hasFine = ContextCompat.checkSelfPermission(
                    this@MainActivity,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                val hasCoarse = ContextCompat.checkSelfPermission(
                    this@MainActivity,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                if (hasFine || hasCoarse) {
                    viewModel.requestAutoLocation(showFeedback = true)
                } else {
                    pendingLocationFeedback = true
                    locationPermissionsState.launchMultiplePermissionRequest()
                }
            }

            // Notification permission launcher on Android 13+
            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { _ -> }

            val isStartupReadyForPermissions = !showAppInitScreen && !showSplashScreen && !showDevicePerformanceSetup
            var hasHandledStartupPermissions by remember { mutableStateOf(false) }
            var showExactAlarmPermissionPrompt by remember { mutableStateOf(false) }
            LaunchedEffect(isStartupReadyForPermissions) {
                if (!isStartupReadyForPermissions || hasHandledStartupPermissions) return@LaunchedEffect
                hasHandledStartupPermissions = true
                if (!locationPermissionsState.allPermissionsGranted) {
                    locationPermissionsState.launchMultiplePermissionRequest()
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }

                // Check exact alarm permission on Android 12+ (API 31+) so Azan and reminders work in Doze Mode
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (!com.example.service.PrayerAlarmScheduler.canScheduleExactAlarms(this@MainActivity)) {
                        showExactAlarmPermissionPrompt = true
                    }
                }
            }

            MyApplicationTheme(darkTheme = settings.isDarkTheme, themeColor = settings.appThemeColor) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (showSplashScreen) {
                        OmarSplashScreen(
                            isArabic = settings.language == AppLanguage.ARABIC,
                            themeColor = settings.appThemeColor,
                            onFinish = { showSplashScreenState.value = false }
                        )
                    } else {
                        var isExpandedLayout by remember { mutableStateOf(false) }
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val isExpandedScreen = maxWidth >= 840.dp
                            isExpandedLayout = isExpandedScreen
                            val showPersistentNav = !isFullScreenMushaf && !showIslamicHubMenu && (
                                currentTab == NavTab.PRAYERS ||
                                (currentTab == NavTab.AUDIO && activeQuranSubView != "mushaf_pages") ||
                                currentTab == NavTab.AZKAR ||
                                (currentTab == NavTab.MORE && currentMoreSubScreen == "menu")
                            )
                            val onSelectPersistentTab: (NavTab) -> Unit = { targetTab ->
                                openedFromHubMenuSheet = false
                                showIslamicHubMenu = false
                                when (targetTab) {
                                    NavTab.PRAYERS -> {
                                        navBackStack.clear()
                                        currentTab = NavTab.PRAYERS
                                        currentMoreSubScreen = "menu"
                                    }
                                    NavTab.AUDIO -> {
                                        if (currentTab != NavTab.AUDIO || activeQuranSubView != "hub") {
                                            mushafTargetPage = null
                                            quranInitialView = "hub"
                                            quranNavTrigger++
                                            currentMoreSubScreen = "menu"
                                            currentTab = NavTab.AUDIO
                                        }
                                    }
                                    NavTab.AZKAR -> {
                                        if (currentTab != NavTab.AZKAR || activeAzkarSubView != "hub") {
                                            targetAzkarCategoryState.value = null
                                            targetAzkarIdState.value = null
                                            targetAzkarSubViewState.value = "hub"
                                            azkarNavTriggerState.value++
                                            currentMoreSubScreen = "menu"
                                            currentTab = NavTab.AZKAR
                                        }
                                    }
                                    NavTab.MORE -> {
                                        currentMoreSubScreen = "menu"
                                        currentTab = NavTab.MORE
                                    }
                                    else -> {
                                        currentTab = targetTab
                                    }
                                }
                            }

                            Row(modifier = Modifier.fillMaxSize()) {
                                if (isExpandedScreen && showPersistentNav) {
                                    UnifiedNavigationRail(
                                        isArabic = settings.language == AppLanguage.ARABIC,
                                        currentTab = currentTab,
                                        onSelectTab = onSelectPersistentTab
                                    )
                                }

                                Scaffold(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    bottomBar = {
                                        if (!isExpandedScreen && showPersistentNav) {
                                            androidx.compose.foundation.layout.Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .navigationBarsPadding()
                                                    .padding(bottom = 10.dp, start = 16.dp, end = 16.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                                            ) {
                                                com.example.ui.components.GlobalAudioMiniPlayerBar(
                                                    isArabic = settings.language == AppLanguage.ARABIC,
                                                    isAlertOverlayVisible = showAthanOverlay,
                                                    onOpenSurahPlayer = {
                                                        mushafTargetPage = null
                                                        quranInitialView = "recitations"
                                                        quranNavTrigger++
                                                        currentTab = NavTab.AUDIO
                                                    },
                                                    onOpenMushafPage = { page ->
                                                        mushafTargetPage = page
                                                        quranInitialView = "mushaf_pages"
                                                        quranNavTrigger++
                                                        currentTab = NavTab.AUDIO
                                                    },
                                                    onOpenRadioPlayer = {
                                                        mushafTargetPage = null
                                                        quranInitialView = "radio"
                                                        quranNavTrigger++
                                                        currentTab = NavTab.AUDIO
                                                    },
                                                    onOpenAzkarPlayer = {
                                                        targetAzkarSubViewState.value = "hisn_muslim"
                                                        azkarNavTriggerState.value++
                                                        currentTab = NavTab.AZKAR
                                                    },
                                                    onOpenOfflineManager = {
                                                        currentMoreSubScreen = "offline_manager"
                                                        currentTab = NavTab.MORE
                                                    }
                                                )
                                                UnifiedBottomNavBar(
                                                    isArabic = settings.language == AppLanguage.ARABIC,
                                                    currentTab = currentTab,
                                                    onSelectTab = onSelectPersistentTab
                                                )
                                            }
                                        }
                                    }
                                ) { innerPadding ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(innerPadding)
                                    ) {
                        // Root Fallback BackHandlers (placed BEFORE when(currentTab) so child screen BackHandlers always take precedence in LIFO order)
                        val context = LocalContext.current
                        var backPressedTime by remember { mutableStateOf(0L) }
                        BackHandler(enabled = (currentTab == NavTab.PRAYERS) && !isFullScreenMushaf && !showIslamicHubMenu) {
                            val currentTime = System.currentTimeMillis()
                            if (currentTime - backPressedTime < 2000) {
                                (context as? android.app.Activity)?.finish()
                            } else {
                                backPressedTime = currentTime
                                Toast.makeText(context, if (settings.language == AppLanguage.ARABIC) "اضغط مرة أخرى للخروج من التطبيق" else "Press back again to exit", Toast.LENGTH_SHORT).show()
                            }
                        }

                        BackHandler(enabled = currentTab != NavTab.PRAYERS && !isFullScreenMushaf) {
                            navigateBack()
                        }

                        when (currentTab) {
                            NavTab.PRAYERS -> HomeScreen(
                                schedule = schedule,
                                selectedDate = selectedDate,
                                settings = settings,
                                isAudioPlaying = isAudioPlaying,
                                currentlyPlayingSound = currentlyPlayingSound,
                                onSelectDate = { viewModel.selectDate(it) },
                                onToggleAthanSound = { sound ->
                                    viewModel.playSoundPreview(sound)
                                },
                                onUpdatePrayerSetting = { pType, pSetting ->
                                    val updated = settings.updateSettingForPrayer(pType, pSetting)
                                    viewModel.updateSettings(updated)
                                },
                                onOpenPrayerOverlay = {
                                    showAthanOverlay = true
                                },
                                onNavigateSettings = {
                                    navigateToScreen(NavTab.MORE, "settings", fromHubMenuSheet = false)
                                },
                                onNavigateQibla = { 
                                    navigateToScreen(NavTab.MORE, "qibla", fromHubMenuSheet = false)
                                },
                                onNavigateAudio = {
                                    mushafTargetPage = null
                                    quranInitialView = "recitations"
                                    quranNavTrigger++
                                    navigateToScreen(NavTab.AUDIO, fromHubMenuSheet = false)
                                },
                                onNavigateAzkar = {
                                    targetAzkarCategoryState.value = null
                                    targetAzkarIdState.value = null
                                    targetAzkarSubViewState.value = "hisn_muslim"
                                    azkarNavTriggerState.value++
                                    navigateToScreen(NavTab.AZKAR, fromHubMenuSheet = false)
                                },
                                onNavigatePostPrayerAzkar = {
                                    targetAzkarCategoryState.value = com.example.model.AzkarCategory.POST_PRAYER.name
                                    targetAzkarIdState.value = null
                                    targetAzkarSubViewState.value = "hisn_muslim"
                                    azkarNavTriggerState.value++
                                    navigateToScreen(NavTab.AZKAR, fromHubMenuSheet = false)
                                },
                                onNavigateSurahKahf = {
                                    mushafTargetPage = 293
                                    quranInitialView = "mushaf_pages"
                                    quranNavTrigger++
                                    navigateToScreen(NavTab.AUDIO, fromHubMenuSheet = false)
                                },
                                onNavigateWorship = { 
                                    navigateToScreen(NavTab.MORE, "worship", fromHubMenuSheet = false)
                                },
                                onNavigateMushafMedina = {
                                    mushafTargetPage = null
                                    quranInitialView = "mushaf_pages"
                                    quranNavTrigger++
                                    navigateToScreen(NavTab.AUDIO, fromHubMenuSheet = false)
                                },
                                onNavigateNaturalFontQuran = {
                                    mushafTargetPage = null
                                    quranInitialView = "surahs_text"
                                    quranNavTrigger++
                                    navigateToScreen(NavTab.AUDIO, fromHubMenuSheet = false)
                                },
                                onNavigateTasbih = {
                                    navigateToScreen(NavTab.TASBIH, fromHubMenuSheet = false)
                                },
                                onNavigateKhatmah = {
                                    mushafTargetPage = null
                                    quranInitialView = "khatmah"
                                    quranNavTrigger++
                                    navigateToScreen(NavTab.AUDIO, fromHubMenuSheet = false)
                                },
                                onNavigateSacredSeasons = {
                                    navigateToScreen(NavTab.MORE, "sacred_seasons", fromHubMenuSheet = false)
                                },
                                onNavigateQuranMemorizer = {
                                    navigateToScreen(NavTab.MORE, "quran_memorizer", fromHubMenuSheet = false)
                                },
                                onUpdateSettings = { updated ->
                                    viewModel.updateSettings(updated)
                                },
                                onOpenMenu = {
                                    showIslamicHubMenu = true
                                },
                                onOpenCitySelector = { showCitySelector = true },
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onToggleTheme = {
                                    viewModel.updateSettings(settings.copy(isDarkTheme = !settings.isDarkTheme))
                                },
                                onOpenAdminPanel = {
                                    navigateToScreen(NavTab.MORE, "admin", fromHubMenuSheet = false)
                                },
                                listState = homeListState
                            )
                            NavTab.TASBIH -> {
                                val tasbihCount by viewModel.tasbihCount.collectAsState()
                                val tasbihTarget by viewModel.tasbihTarget.collectAsState()
                                val tasbihPhraseIndex by viewModel.tasbihPhraseIndex.collectAsState()
                                TasbihScreen(
                                    tasbihCount = tasbihCount,
                                    tasbihTarget = tasbihTarget,
                                    phraseIndex = tasbihPhraseIndex,
                                    phrasesAr = viewModel.tasbihPhrasesAr,
                                    phrasesEn = viewModel.tasbihPhrasesEn,
                                    settings = settings,
                                    onIncrement = { viewModel.incrementTasbih() },
                                    onReset = { viewModel.resetTasbih() },
                                    onBack = { navigateBack() }
                                )
                            }
                            NavTab.SETTINGS -> SettingsScreen(
                                settings = settings,
                                isAudioPlaying = isAudioPlaying,
                                currentlyPlayingSound = currentlyPlayingSound,
                                onUpdateSettings = { viewModel.updateSettings(it) },
                                onOpenCitySelector = { showCitySelector = true },
                                onRequestLocation = requestCurrentGpsLocation,
                                onPlaySoundPreview = { sound ->
                                    viewModel.playSoundPreview(sound)
                                },
                                onSendTestHourlyNotification = {
                                    viewModel.sendTestHourlyNotification()
                                },
                                onSendTestDailyQuranNotification = {
                                    viewModel.sendTestDailyQuranNotification()
                                },
                                onBack = { navigateBack() },
                                onTestAzanOverlay = {
                                    alertPrayerTypeState.value = schedule?.prayers?.find { it.isNext }?.type
                                        ?: schedule?.prayers?.lastOrNull { it.isPassed && it.type != PrayerType.SUNRISE }?.type
                                        ?: PrayerType.DHUHR
                                    alertResolvedSoundState.value = null
                                    alertPrayerTimestampState.value = System.currentTimeMillis()
                                    alertScreenTypeState.value = AlertScreenType.ATHAN
                                    showAthanOverlay = true
                                },
                                onOpenAdminPanel = { showAdminPinDialog = true },
                                onShowWelcomeDialog = { showWelcomeDialog = true },
                                onShowWhatsNewDialog = { showWhatsNewV16Dialog = true },
                                isLocating = isLocating,
                                scrollState = settingsScrollState,
                                initialCategory = settingsSelectedCategory,
                                onCategoryChanged = { settingsSelectedCategory = it }
                            )
                            NavTab.AUDIO -> QuranAndAudioScreen(
                                settings = settings,
                                isAudioPlaying = isAudioPlaying,
                                currentlyPlayingSound = currentlyPlayingSound,
                                targetPage = mushafTargetPage,
                                initialActiveView = quranInitialView,
                                navTrigger = quranNavTrigger,
                                isFullScreenReading = isFullScreenMushaf,
                                onToggleFullScreenReading = { isFullScreenMushaf = it },
                                onPlaySound = { sound ->
                                    viewModel.playSoundPreview(sound)
                                },
                                onStopSound = {
                                    viewModel.stopSound()
                                },
                                onSetDefaultAthan = { sound ->
                                    if (sound.isFajrOnlyAthan) {
                                        viewModel.updateSettings(
                                            settings.copy(
                                                isVariedFajrAthanEnabled = false,
                                                fajrSettings = settings.fajrSettings.copy(selectedAthanSound = sound, enabled = true)
                                            )
                                        )
                                    } else {
                                        viewModel.updateSettings(
                                            settings.copy(
                                                isVariedAthanEnabled = false,
                                                selectedAthanSound = sound,
                                                dhuhrSettings = settings.dhuhrSettings.copy(selectedAthanSound = sound),
                                                asrSettings = settings.asrSettings.copy(selectedAthanSound = sound),
                                                maghribSettings = settings.maghribSettings.copy(selectedAthanSound = sound),
                                                ishaSettings = settings.ishaSettings.copy(selectedAthanSound = sound)
                                            )
                                        )
                                    }
                                },
                                onUpdateVolume = { vol ->
                                    viewModel.updateSettings(settings.copy(azanVolume = vol))
                                },
                                onUpdateSettings = { viewModel.updateSettings(it) },
                                onActiveViewChanged = { activeQuranSubView = it },
                                onOpenKhatmah = {
                                    navigateToScreen(NavTab.MORE, "khatmah", fromHubMenuSheet = false)
                                },
                                onOpenMemorizer = {
                                    navigateToScreen(NavTab.MORE, "quran_memorizer", fromHubMenuSheet = false)
                                },
                                onOpenRadio = {
                                    navigateToScreen(NavTab.MORE, "quran_radio", fromHubMenuSheet = false)
                                },
                                onBack = { navigateBack() },
                                surahListState = quranSurahListState
                            )
                            NavTab.AZKAR -> {
                                val tasbihCount by viewModel.tasbihCount.collectAsState()
                                val tasbihTarget by viewModel.tasbihTarget.collectAsState()
                                val tasbihPhraseIndex by viewModel.tasbihPhraseIndex.collectAsState()
                                AzkarScreen(
                                    settings = settings,
                                    initialCategoryName = targetAzkarCategoryState.value,
                                    targetDhikrId = targetAzkarIdState.value,
                                    initialSubView = targetAzkarSubViewState.value,
                                    navTrigger = azkarNavTriggerState.value,
                                    onUpdateSettings = { viewModel.updateSettings(it) },
                                    onSubViewChanged = { activeAzkarSubView = it },
                                    onBack = { navigateBack() },
                                    categoriesListState = azkarCategoriesListState,
                                    hadithListState = hadithListState,
                                    initialGroupFilter = azkarGroupFilter,
                                    onGroupFilterChange = { azkarGroupFilter = it },
                                    tasbihCount = tasbihCount,
                                    tasbihTarget = tasbihTarget,
                                    tasbihPhraseIndex = tasbihPhraseIndex,
                                    tasbihPhrasesAr = viewModel.tasbihPhrasesAr,
                                    tasbihPhrasesEn = viewModel.tasbihPhrasesEn,
                                    onIncrementTasbih = { viewModel.incrementTasbih() },
                                    onResetTasbih = { viewModel.resetTasbih() }
                                )
                            }
                            NavTab.MORE -> {
                                when (currentMoreSubScreen) {
                                    "settings" -> {
                                        SettingsScreen(
                                            settings = settings,
                                            isAudioPlaying = isAudioPlaying,
                                            currentlyPlayingSound = currentlyPlayingSound,
                                            onUpdateSettings = { viewModel.updateSettings(it) },
                                            onOpenCitySelector = { showCitySelector = true },
                                            onRequestLocation = requestCurrentGpsLocation,
                                            onPlaySoundPreview = { sound ->
                                                viewModel.playSoundPreview(sound)
                                            },
                                            onSendTestHourlyNotification = {
                                                viewModel.sendTestHourlyNotification()
                                            },
                                            onSendTestDailyQuranNotification = {
                                                viewModel.sendTestDailyQuranNotification()
                                            },
                                            onBack = { navigateBack() },
                                            onTestAzanOverlay = {
                                                alertPrayerTypeState.value = schedule?.prayers?.find { it.isNext }?.type
                                                    ?: schedule?.prayers?.lastOrNull { it.isPassed && it.type != PrayerType.SUNRISE }?.type
                                                    ?: PrayerType.DHUHR
                                                alertResolvedSoundState.value = null
                                                alertPrayerTimestampState.value = System.currentTimeMillis()
                                                alertScreenTypeState.value = AlertScreenType.ATHAN
                                                showAthanOverlay = true
                                            },
                                            onOpenAdminPanel = { showAdminPinDialog = true },
                                            onShowWelcomeDialog = { showWelcomeDialog = true },
                                            onShowWhatsNewDialog = { showWhatsNewV16Dialog = true },
                                            isLocating = isLocating,
                                            scrollState = settingsScrollState,
                                            initialCategory = settingsSelectedCategory,
                                            onCategoryChanged = { settingsSelectedCategory = it }
                                        )
                                    }
                                    "qibla" -> {
                                        val sensorAzimuth by viewModel.sensorAzimuth.collectAsState()
                                        val sensorAccuracy by viewModel.sensorAccuracy.collectAsState()
                                        val qiblaBearing by viewModel.qiblaBearing.collectAsState()
                                        val distanceKm by viewModel.distanceToKaabaKm.collectAsState()
                                        QiblaScreen(
                                            sensorAzimuth = sensorAzimuth,
                                            qiblaBearing = qiblaBearing,
                                            distanceKm = distanceKm,
                                            accuracyStatus = sensorAccuracy,
                                            settings = settings,
                                            onStartCompass = { viewModel.startCompass() },
                                            onStopCompass = { viewModel.stopCompass() },
                                            onRequestLocation = requestCurrentGpsLocation,
                                            onOpenCitySelector = { showCitySelector = true },
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "khatmah" -> {
                                        KhatmahTrackerScreen(
                                            settings = settings,
                                            onBack = { navigateBack() },
                                            onOpenMushafAtPage = { page ->
                                                mushafTargetPage = page
                                                quranInitialView = "mushaf_pages"
                                                quranNavTrigger++
                                                navigateToScreen(NavTab.AUDIO, fromHubMenuSheet = false)
                                            }
                                        )
                                    }
                                    "mosques" -> {
                                        MosqueFinderScreen(
                                            settings = settings,
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "worship" -> {
                                        WorshipTrackerScreen(
                                            settings = settings,
                                            initialHighlightedPrayer = targetReminderPrayerTypeState.value,
                                            autoMarkPrayerDone = targetAutoMarkPrayerDoneState.value,
                                            onConsumeHighlightedPrayer = {
                                                targetReminderPrayerTypeState.value = null
                                                targetAutoMarkPrayerDoneState.value = false
                                            },
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "asmaa" -> {
                                        AsmaaAllahScreen(
                                            settings = settings,
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "qiyam" -> {
                                        QiyamSuhoorScreen(
                                            schedule = schedule,
                                            settings = settings,
                                            onUpdateSettings = { viewModel.updateSettings(it) },
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "calendar" -> {
                                        CalendarScreen(
                                            settings = settings,
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "quran_radio" -> {
                                        com.example.ui.screens.QuranRadioScreen(
                                            settings = settings,
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "quran_memorizer" -> {
                                        com.example.ui.screens.QuranMemorizerScreen(
                                            settings = settings,
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "hadith_library" -> {
                                        com.example.ui.screens.HadithLibraryScreen(
                                            settings = settings,
                                            onBack = { navigateBack() },
                                            listState = hadithListState
                                        )
                                    }
                                    "hajj_umrah" -> {
                                        com.example.ui.screens.HajjUmrahGuideScreen(
                                            settings = settings,
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "sacred_seasons" -> {
                                        com.example.ui.screens.SacredSeasonsScreen(
                                            settings = settings,
                                            isAudioPlaying = isAudioPlaying,
                                            currentlyPlayingSound = currentlyPlayingSound,
                                            onPlaySound = { sound ->
                                                if (isAudioPlaying && currentlyPlayingSound == sound) {
                                                    viewModel.stopSound()
                                                } else {
                                                    viewModel.playSoundPreview(sound)
                                                }
                                            },
                                            onUpdateSettings = { viewModel.updateSettings(it) },
                                            onOpenMushafPage = { page ->
                                                mushafTargetPage = page
                                                quranInitialView = "mushaf_pages"
                                                quranNavTrigger++
                                                navigateToScreen(NavTab.AUDIO, fromHubMenuSheet = false)
                                            },
                                            onPreviewSeasonalAlert = { pType, scrType, previewSound ->
                                                alertPrayerTypeState.value = pType
                                                alertScreenTypeState.value = scrType
                                                alertResolvedSoundState.value = previewSound
                                                alertPrayerTimestampState.value = System.currentTimeMillis()
                                                showAthanOverlay = true
                                                if (previewSound == SoundType.IFTAR_CANNON) {
                                                    com.example.audio.AudioSynthService.playSoundWithChainedFollowUpAndContext(
                                                        context = this@MainActivity.applicationContext,
                                                        firstSound = SoundType.IFTAR_CANNON,
                                                        followUpSound = SoundType.ATHAN_EGYPT,
                                                        volume = settings.azanVolume,
                                                        customTitle = "💥 مدفع الإفطار وأذان المغرب • الشيخ محمد رفعت"
                                                    )
                                                } else {
                                                    viewModel.playSoundPreview(previewSound)
                                                }
                                            },
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "traveler_qadaa" -> {
                                        com.example.ui.screens.TravelerAndQadaaScreen(
                                            settings = settings,
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "fiqh_inheritance" -> {
                                        com.example.ui.screens.FiqhAndInheritanceScreen(
                                            settings = settings,
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "offline_manager" -> {
                                        com.example.ui.screens.OfflineManagerScreen(
                                            settings = settings,
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "fasting_tracker" -> {
                                        com.example.ui.screens.FastingTrackerScreen(
                                            settings = settings,
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "islamic_quiz" -> {
                                        com.example.ui.screens.IslamicKnowledgeQuizScreen(
                                            settings = settings,
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "cloud_sync_khatmah" -> {
                                        com.example.ui.screens.CloudSyncKhatmahScreen(
                                            settings = settings,
                                            onDataRestored = {
                                                val reloaded = com.example.data.SettingsDataStore(this@MainActivity).loadSettings()
                                                viewModel.updateSettings(reloaded)
                                                com.example.widget.OmarWidgetUpdater.updateAllWidgets(this@MainActivity)
                                            },
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "card_studio" -> {
                                        com.example.ui.screens.IslamicCardStudioScreen(
                                            settings = settings,
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "tajweed_teacher" -> {
                                        com.example.ui.screens.TajweedTeacherScreen(
                                            settings = settings,
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "kids_corner" -> {
                                        com.example.ui.screens.KidsIslamicCornerScreen(
                                            settings = settings,
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "salawat" -> {
                                        com.example.ui.screens.SalawatScreen(
                                            settings = settings,
                                            isAudioPlaying = isAudioPlaying,
                                            currentlyPlayingSound = currentlyPlayingSound,
                                            onPlaySound = { sound -> viewModel.playSoundPreview(sound) },
                                            onStopSound = { viewModel.stopSound() },
                                            onUpdateSettings = { viewModel.updateSettings(it) },
                                            onBack = { navigateBack() }
                                        )
                                    }
                                    "admin" -> {
                                        AdminControlPanelScreen(
                                            onDismiss = { navigateBack() }
                                        )
                                    }
                                    else -> {
                                        MoreMenuScreen(
                                            settings = settings,
                                            gridState = moreMenuGridState,
                                            initialCategory = moreMenuCategory,
                                            onCategoryChanged = { moreMenuCategory = it },
                                            onNavigateToTab = { tab ->
                                                navigateToScreen(tab, if (tab == NavTab.MORE) "menu" else "menu", fromHubMenuSheet = false)
                                            },
                                            onOpenSettings = {
                                                navigateToScreen(NavTab.MORE, "settings", fromHubMenuSheet = false)
                                            },
                                            onOpenQibla = {
                                                navigateToScreen(NavTab.MORE, "qibla", fromHubMenuSheet = false)
                                            },
                                            onOpenMosques = {
                                                navigateToScreen(NavTab.MORE, "mosques", fromHubMenuSheet = false)
                                            },
                                            onOpenZakat = {
                                                showZakatCalculator = true
                                            },
                                            onOpenKhatmah = {
                                                navigateToScreen(NavTab.MORE, "khatmah", fromHubMenuSheet = false)
                                            },
                                            onOpenWorshipTracker = {
                                                navigateToScreen(NavTab.MORE, "worship", fromHubMenuSheet = false)
                                            },
                                            onOpenAsmaaAllah = {
                                                navigateToScreen(NavTab.MORE, "asmaa", fromHubMenuSheet = false)
                                            },
                                            onOpenQiyam = {
                                                navigateToScreen(NavTab.MORE, "qiyam", fromHubMenuSheet = false)
                                            },
                                            onOpenAdminPanel = {
                                                navigateToScreen(NavTab.MORE, "admin", fromHubMenuSheet = false)
                                            },
                                            onOpenCalendar = {
                                                navigateToScreen(NavTab.MORE, "calendar", fromHubMenuSheet = false)
                                            },
                                            onOpenAudioLibrary = {
                                                showAudioLibraryDialog = true
                                            },
                                            onOpenPostPrayerAzkar = {
                                                targetAzkarCategoryState.value = com.example.model.AzkarCategory.POST_PRAYER.name
                                                targetAzkarIdState.value = null
                                                azkarNavTriggerState.value++
                                                navigateToScreen(NavTab.AZKAR, fromHubMenuSheet = false)
                                            },
                                            onOpenHisnMuslim = {
                                                targetAzkarCategoryState.value = null
                                                targetAzkarIdState.value = null
                                                azkarNavTriggerState.value++
                                                navigateToScreen(NavTab.AZKAR, fromHubMenuSheet = false)
                                            },
                                            onOpenNaturalFontQuran = {
                                                mushafTargetPage = null
                                                quranInitialView = "surahs_text"
                                                quranNavTrigger++
                                                navigateToScreen(NavTab.AUDIO, fromHubMenuSheet = false)
                                            },
                                            onOpenMushafMedina = {
                                                mushafTargetPage = null
                                                quranInitialView = "mushaf_pages"
                                                quranNavTrigger++
                                                navigateToScreen(NavTab.AUDIO, fromHubMenuSheet = false)
                                            },
                                            onOpenQuranAudio = {
                                                mushafTargetPage = null
                                                quranInitialView = "recitations"
                                                quranNavTrigger++
                                                navigateToScreen(NavTab.AUDIO, fromHubMenuSheet = false)
                                            },
                                            onOpenQuranRadio = {
                                                navigateToScreen(NavTab.MORE, "quran_radio", fromHubMenuSheet = false)
                                            },
                                            onOpenQuranMemorizer = {
                                                navigateToScreen(NavTab.MORE, "quran_memorizer", fromHubMenuSheet = false)
                                            },
                                            onOpenHadithLibrary = {
                                                navigateToScreen(NavTab.MORE, "hadith_library", fromHubMenuSheet = false)
                                            },
                                            onOpenHajjUmrah = {
                                                navigateToScreen(NavTab.MORE, "hajj_umrah", fromHubMenuSheet = false)
                                            },
                                            onOpenTravelerQadaa = {
                                                navigateToScreen(NavTab.MORE, "traveler_qadaa", fromHubMenuSheet = false)
                                            },
                                            onOpenSacredSeasons = {
                                                navigateToScreen(NavTab.MORE, "sacred_seasons", fromHubMenuSheet = false)
                                            },
                                            onOpenOfflineManager = {
                                                navigateToScreen(NavTab.MORE, "offline_manager", fromHubMenuSheet = false)
                                            },
                                            onOpenFastingTracker = {
                                                navigateToScreen(NavTab.MORE, "fasting_tracker", fromHubMenuSheet = false)
                                            },
                                            onOpenIslamicQuiz = {
                                                navigateToScreen(NavTab.MORE, "islamic_quiz", fromHubMenuSheet = false)
                                            },
                                            onOpenCloudSyncKhatmah = {
                                                navigateToScreen(NavTab.MORE, "cloud_sync_khatmah", fromHubMenuSheet = false)
                                            },
                                            onOpenCardStudio = {
                                                navigateToScreen(NavTab.MORE, "card_studio", fromHubMenuSheet = false)
                                            },
                                            onOpenTajweedTeacher = {
                                                navigateToScreen(NavTab.MORE, "tajweed_teacher", fromHubMenuSheet = false)
                                            },
                                            onOpenKidsCorner = {
                                                navigateToScreen(NavTab.MORE, "kids_corner", fromHubMenuSheet = false)
                                            },
                                            onOpenFiqhInheritance = {
                                                navigateToScreen(NavTab.MORE, "fiqh_inheritance", fromHubMenuSheet = false)
                                            },
                                            onOpenSalawat = {
                                                navigateToScreen(NavTab.MORE, "salawat", fromHubMenuSheet = false)
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Back Handling for Fullscreen Mushaf Reading (highest priority when active)
                        BackHandler(enabled = isFullScreenMushaf && activeQuranSubView == "mushaf_pages") {
                            isFullScreenMushaf = false
                        }

                        // Zakat Calculator Dialog Modal
                        if (showZakatCalculator) {
                            ZakatCalculatorDialog(
                                isArabic = settings.language == AppLanguage.ARABIC,
                                onDismiss = { showZakatCalculator = false }
                            )
                        }

                        // Audio Library Dialog Modal
                        if (showAudioLibraryDialog) {
                            com.example.ui.components.AudioLibraryDialog(
                                isArabic = settings.language == AppLanguage.ARABIC,
                                isAudioPlaying = isAudioPlaying,
                                currentlyPlayingSound = currentlyPlayingSound,
                                onPlaySound = { sound ->
                                    viewModel.playSoundPreview(sound)
                                },
                                onStopSound = {
                                    viewModel.stopSound()
                                },
                                onDismiss = { showAudioLibraryDialog = false }
                            )
                        }

                        // City Selector Dialog Modal
                        if (showCitySelector) {
                            CitySelectorDialog(
                                language = settings.language,
                                currentCityNameAr = settings.customCityNameAr,
                                onCitySelected = { city ->
                                    viewModel.selectCity(city)
                                },
                                onRequestCurrentLocation = requestCurrentGpsLocation,
                                isLocating = isLocating,
                                onDismiss = { showCitySelector = false }
                            )
                        }

                        // Full Screen Motivational Prayer Alert Overlay Dialog
                        if (showAthanOverlay) {
                            val activePrayerType = alertPrayerTypeState.value
                                ?: schedule?.prayers?.find { it.isNext }?.type
                                ?: schedule?.prayers?.lastOrNull { it.isPassed && it.type != PrayerType.SUNRISE }?.type
                                ?: PrayerType.DHUHR
                            val nextPrayerItem = schedule?.prayers?.find { it.type == activePrayerType }
                            val activeTargetTime = nextPrayerItem?.time

                            val isRamadanNow = com.example.data.SacredSeasonsDatabase.isRamadanActiveOrPreviewed(settings)
                            val designatedSound = alertResolvedSoundState.value ?: when (alertScreenTypeState.value) {
                                AlertScreenType.APPROACHING_PRAYER -> settings.getSettingForPrayer(activePrayerType).selectedReminderSound
                                AlertScreenType.IQAMA -> settings.getSettingForPrayer(activePrayerType).selectedIqamaSound
                                AlertScreenType.QIYAM_ALARM -> settings.qiyamAlarmSound
                                AlertScreenType.ATHAN -> settings.resolveAthanSoundForPrayer(activePrayerType, isRamadan = isRamadanNow)
                            }
                            val defaultPlayingSound = when {
                                designatedSound == SoundType.MUTE -> SoundType.MUTE
                                alertScreenTypeState.value == AlertScreenType.QIYAM_ALARM -> designatedSound
                                alertScreenTypeState.value == AlertScreenType.IQAMA -> {
                                    if (designatedSound.category == com.example.model.SoundCategory.IQAMA ||
                                        designatedSound.category == com.example.model.SoundCategory.SEASONAL ||
                                        designatedSound.category == com.example.model.SoundCategory.PRE_REMINDER
                                    ) designatedSound else SoundType.IQAMA_FULL
                                }
                                alertScreenTypeState.value == AlertScreenType.APPROACHING_PRAYER -> {
                                    val livePlaying = currentlyPlayingSound
                                    if (isAudioPlaying && livePlaying?.category == com.example.model.SoundCategory.TAWASHIH) {
                                        livePlaying
                                    } else if (
                                        designatedSound.category == com.example.model.SoundCategory.PRE_REMINDER ||
                                        designatedSound.category == com.example.model.SoundCategory.TAWASHIH ||
                                        designatedSound.category == com.example.model.SoundCategory.SEASONAL ||
                                        designatedSound.category == com.example.model.SoundCategory.OTHER
                                    ) {
                                        designatedSound
                                    } else {
                                        SoundType.ALERT_HAYYA_ALAS_SALAH
                                    }
                                }
                                else -> {
                                    if (designatedSound.category == com.example.model.SoundCategory.SEASONAL) {
                                        designatedSound
                                    } else if (activePrayerType == PrayerType.MAGHRIB && isRamadanNow && !settings.preserveCustomMuezzinInRamadanMaghrib) {
                                        SoundType.ATHAN_EGYPT
                                    } else if (activePrayerType == PrayerType.FAJR) {
                                        if (designatedSound.isFajrOnlyAthan) designatedSound else settings.resolveAthanSoundForPrayer(PrayerType.FAJR)
                                    } else {
                                        if (designatedSound.category == com.example.model.SoundCategory.ATHAN && !designatedSound.isFajrOnlyAthan) designatedSound else settings.resolveAthanSoundForPrayer(activePrayerType, isRamadan = isRamadanNow)
                                    }
                                }
                            }
                            val lockedPlayingSound = remember(activePrayerType, alertScreenTypeState.value, defaultPlayingSound) {
                                defaultPlayingSound
                            }

                            val athanTimestamp = alertPrayerTimestampState.value
                            val elapsedMs = if (athanTimestamp > 0L) System.currentTimeMillis() - athanTimestamp else 0L
                            val isPastAthanWindow = athanTimestamp > 0L && elapsedMs > 900000L // 15 minutes deep sleep tolerance

                            LaunchedEffect(showAthanOverlay, activePrayerType, alertScreenTypeState.value, lockedPlayingSound) {
                                if (showAthanOverlay && !isPastAthanWindow && lockedPlayingSound != SoundType.MUTE) {
                                    val livePlaying = com.example.audio.AudioSynthService.isPlaying.value || isAudioPlaying
                                    val liveSound = com.example.audio.AudioSynthService.currentlyPlayingSound.value ?: currentlyPlayingSound
                                    val isRamadanMaghribAdhan = alertScreenTypeState.value == AlertScreenType.ATHAN &&
                                        activePrayerType == PrayerType.MAGHRIB &&
                                        settings.isIftarCannonEnabled &&
                                        isRamadanNow &&
                                        !settings.preserveCustomMuezzinInRamadanMaghrib

                                    if (alertScreenTypeState.value == AlertScreenType.APPROACHING_PRAYER &&
                                        livePlaying &&
                                        liveSound?.category == com.example.model.SoundCategory.TAWASHIH
                                    ) {
                                        // Do not interrupt active Tawashih when the Approaching Prayer overlay appears
                                    } else if (livePlaying &&
                                        liveSound?.category == com.example.model.SoundCategory.SEASONAL
                                    ) {
                                        // Never interrupt an active Iftar Cannon or Seasonal sound
                                    } else if (isRamadanMaghribAdhan && !livePlaying) {
                                        com.example.audio.AudioSynthService.playSoundWithChainedFollowUpAndContext(
                                            context = this@MainActivity.applicationContext,
                                            firstSound = SoundType.IFTAR_CANNON,
                                            followUpSound = SoundType.ATHAN_EGYPT,
                                            volume = settings.azanVolume,
                                            customTitle = "💥 مدفع الإفطار وأذان المغرب • الشيخ محمد رفعت"
                                        )
                                    } else if (!(lockedPlayingSound == SoundType.IFTAR_CANNON && livePlaying)) {
                                        viewModel.ensureSoundPlaying(lockedPlayingSound)
                                    }
                                }
                            }

                            PrayerAlertOverlayDialog(
                                prayerType = activePrayerType,
                                screenType = alertScreenTypeState.value,
                                muezzinSound = lockedPlayingSound,
                                targetPrayerTime = activeTargetTime,
                                isArabic = settings.language == AppLanguage.ARABIC,
                                isAudioPlaying = isAudioPlaying,
                                currentlyPlayingSound = currentlyPlayingSound,
                                settings = settings,
                                onPlaySeasonalSound = { seasonalSound ->
                                    viewModel.playSoundPreview(seasonalSound)
                                },
                                onStopAthan = {
                                    com.example.service.PrayerNotificationHelper.cancelAlertNotification(
                                        this@MainActivity.applicationContext,
                                        activePrayerType,
                                        alertScreenTypeState.value
                                    )
                                    com.example.audio.AudioSynthService.consumePrayerAlertEvent()
                                    com.example.audio.AudioSynthService.markAthanPlaybackCompleted()
                                    viewModel.stopSound()
                                },
                                onToggleAudio = {
                                    if (lockedPlayingSound == SoundType.IFTAR_CANNON) {
                                        if (isAudioPlaying) {
                                            viewModel.stopSound()
                                        } else {
                                            com.example.audio.AudioSynthService.playSoundWithChainedFollowUpAndContext(
                                                context = this@MainActivity.applicationContext,
                                                firstSound = SoundType.IFTAR_CANNON,
                                                followUpSound = SoundType.ATHAN_EGYPT,
                                                volume = settings.azanVolume,
                                                customTitle = "💥 مدفع الإفطار وأذان المغرب • الشيخ محمد رفعت"
                                            )
                                        }
                                    } else {
                                        viewModel.playSoundPreview(lockedPlayingSound)
                                    }
                                },
                                onOpenQibla = {
                                    com.example.service.PrayerNotificationHelper.cancelAlertNotification(
                                        this@MainActivity.applicationContext,
                                        activePrayerType,
                                        alertScreenTypeState.value
                                    )
                                    navigateToScreen(NavTab.MORE, "qibla", fromHubMenuSheet = false)
                                },
                                onOpenAzkar = {
                                    com.example.service.PrayerNotificationHelper.cancelAlertNotification(
                                        this@MainActivity.applicationContext,
                                        activePrayerType,
                                        alertScreenTypeState.value
                                    )
                                    targetAzkarCategoryState.value = com.example.model.AzkarCategory.POST_PRAYER.name
                                    targetAzkarIdState.value = null
                                    targetAzkarSubViewState.value = "hisn_muslim"
                                    azkarNavTriggerState.value++
                                    navigateToScreen(NavTab.AZKAR, fromHubMenuSheet = false)
                                },
                                onDismiss = {
                                    com.example.service.PrayerNotificationHelper.cancelAlertNotification(
                                        this@MainActivity.applicationContext,
                                        activePrayerType,
                                        alertScreenTypeState.value
                                    )
                                    com.example.audio.AudioSynthService.consumePrayerAlertEvent()
                                    com.example.audio.AudioSynthService.markAthanPlaybackCompleted()
                                    val keepTawashihPlaying = alertScreenTypeState.value == AlertScreenType.APPROACHING_PRAYER &&
                                        currentlyPlayingSound?.category == com.example.model.SoundCategory.TAWASHIH
                                    if (!keepTawashihPlaying) {
                                        viewModel.stopSound()
                                    }
                                    alertPrayerTypeState.value = null
                                    alertResolvedSoundState.value = null
                                    showAthanOverlay = false
                                }
                            )
                        }

                        // Broadcast Announcement Dialog (from Admin Control Panel)
                        if (!showSplashScreen && currentUndismissedBroadcast != null && !showWelcomeDialog && !showDevicePerformanceSetup) {
                            BroadcastAnnouncementDialog(
                                message = currentUndismissedBroadcast,
                                isArabic = settings.language == AppLanguage.ARABIC,
                                onDismiss = {
                                    adminRepo.dismissMessage(currentUndismissedBroadcast.id)
                                    dismissedMessageTrigger++
                                }
                            )
                        }

                        if (openDhikrDialogState.value) {
                            QuranDuaReflectionDialog(
                                title = dhikrTitleState.value,
                                text = dhikrTextState.value,
                                source = dhikrSourceState.value,
                                isArabic = settings.language == AppLanguage.ARABIC,
                                onStartTasbih = {
                                    currentTab = NavTab.AZKAR
                                },
                                onDismiss = { openDhikrDialogState.value = false }
                            )
                        }



                        // Floating Quick Tasbih Counter Overlay
                        if (showQuickTasbihModal) {
                            QuickTasbihDialog(
                                isArabic = settings.language == AppLanguage.ARABIC,
                                onDismiss = { showQuickTasbihModal = false }
                            )
                        }

                        // Smart Athkar Reminders Floating Modal
                        if (showSmartAthkarModal) {
                            com.example.ui.components.SmartAthkarSettingsDialog(
                                initialSettings = settings.smartAthkarSettings,
                                isArabic = settings.language == AppLanguage.ARABIC,
                                onSaveSettings = { updated ->
                                    viewModel.updateSettings(settings.copy(smartAthkarSettings = updated))
                                },
                                onDismiss = { showSmartAthkarModal = false }
                            )
                        }

                        // Secret Admin Control Panel PIN Auth Dialog Window
                        if (showAdminPinDialog) {
                            AdminPinAuthDialog(
                                onDismiss = { showAdminPinDialog = false },
                                onSuccess = {
                                    showAdminPinDialog = false
                                    navigateToScreen(NavTab.MORE, "admin", fromHubMenuSheet = false)
                                }
                            )
                        }

                        // Exact Alarm (SCHEDULE_EXACT_ALARM) Setup Dialog for 100% Doze Mode / Locked Screen Precision
                        if (showExactAlarmPermissionPrompt && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !com.example.service.PrayerAlarmScheduler.canScheduleExactAlarms(this@MainActivity)) {
                            com.example.ui.components.ExactAlarmPermissionDialog(
                                isArabic = settings.language == AppLanguage.ARABIC,
                                onGrantPermission = {
                                    showExactAlarmPermissionPrompt = false
                                    com.example.service.PrayerAlarmScheduler.openExactAlarmSettings(this@MainActivity)
                                },
                                onDismiss = { showExactAlarmPermissionPrompt = false }
                            )
                        }

                    }
                }
            }
        }


                // Comprehensive Islamic Hub Menu Sheet Modal
                if (showIslamicHubMenu) {
                    IslamicHubMenuSheet(
                        isArabic = settings.language == AppLanguage.ARABIC,
                        onDismiss = { showIslamicHubMenu = false },
                        gridState = hubMenuGridState,
                        initialCategory = hubMenuCategory,
                        onCategoryChanged = { hubMenuCategory = it },
                        onSelectDestination = { destId ->
                            showIslamicHubMenu = false
                            when (destId) {
                                "mushaf_medina" -> {
                                    mushafTargetPage = null
                                    quranInitialView = "mushaf_pages"
                                    quranNavTrigger++
                                    navigateToScreen(NavTab.AUDIO, fromHubMenuSheet = true)
                                }
                                "quran_natural_font" -> {
                                    mushafTargetPage = null
                                    quranInitialView = "surahs_text"
                                    quranNavTrigger++
                                    navigateToScreen(NavTab.AUDIO, fromHubMenuSheet = true)
                                }
                                "quran_audio" -> {
                                    mushafTargetPage = null
                                    quranInitialView = "recitations"
                                    quranNavTrigger++
                                    navigateToScreen(NavTab.AUDIO, fromHubMenuSheet = true)
                                }
                                "azkar_post_prayer" -> {
                                    targetAzkarCategoryState.value = com.example.model.AzkarCategory.POST_PRAYER.name
                                    targetAzkarIdState.value = null
                                    azkarNavTriggerState.value++
                                    navigateToScreen(NavTab.AZKAR, fromHubMenuSheet = true)
                                }
                                "tasbih_custom" -> {
                                    navigateToScreen(NavTab.TASBIH, fromHubMenuSheet = true)
                                }
                                "hisn_muslim" -> {
                                    targetAzkarCategoryState.value = null
                                    targetAzkarIdState.value = null
                                    azkarNavTriggerState.value++
                                    navigateToScreen(NavTab.AZKAR, fromHubMenuSheet = true)
                                }
                                "home_prayers" -> {
                                    navBackStack.clear()
                                    openedFromHubMenuSheet = false
                                    currentMoreSubScreen = "menu"
                                    currentTab = NavTab.PRAYERS
                                }
                                "qibla" -> {
                                    navigateToScreen(NavTab.MORE, "qibla", fromHubMenuSheet = true)
                                }
                                "khatmah" -> {
                                    navigateToScreen(NavTab.MORE, "khatmah", fromHubMenuSheet = true)
                                }
                                "worship" -> {
                                    navigateToScreen(NavTab.MORE, "worship", fromHubMenuSheet = true)
                                }
                                "mosques" -> {
                                    navigateToScreen(NavTab.MORE, "mosques", fromHubMenuSheet = true)
                                }
                                "qiyam" -> {
                                    navigateToScreen(NavTab.MORE, "qiyam", fromHubMenuSheet = true)
                                }
                                "asmaa" -> {
                                    navigateToScreen(NavTab.MORE, "asmaa", fromHubMenuSheet = true)
                                }
                                "calendar" -> {
                                    navigateToScreen(NavTab.MORE, "calendar", fromHubMenuSheet = true)
                                }
                                "quran_radio" -> {
                                    navigateToScreen(NavTab.MORE, "quran_radio", fromHubMenuSheet = true)
                                }
                                "quran_memorizer" -> {
                                    navigateToScreen(NavTab.MORE, "quran_memorizer", fromHubMenuSheet = true)
                                }
                                "hadith_library" -> {
                                    navigateToScreen(NavTab.MORE, "hadith_library", fromHubMenuSheet = true)
                                }
                                "hajj_umrah" -> {
                                    navigateToScreen(NavTab.MORE, "hajj_umrah", fromHubMenuSheet = true)
                                }
                                "traveler_qadaa" -> {
                                    navigateToScreen(NavTab.MORE, "traveler_qadaa", fromHubMenuSheet = true)
                                }
                                "sacred_seasons" -> {
                                    navigateToScreen(NavTab.MORE, "sacred_seasons", fromHubMenuSheet = true)
                                }
                                "offline_manager" -> {
                                    navigateToScreen(NavTab.MORE, "offline_manager", fromHubMenuSheet = true)
                                }
                                "fasting_tracker" -> {
                                    navigateToScreen(NavTab.MORE, "fasting_tracker", fromHubMenuSheet = true)
                                }
                                "islamic_quiz" -> {
                                    navigateToScreen(NavTab.MORE, "islamic_quiz", fromHubMenuSheet = true)
                                }
                                "cloud_sync_khatmah" -> {
                                    navigateToScreen(NavTab.MORE, "cloud_sync_khatmah", fromHubMenuSheet = true)
                                }
                                "card_studio" -> {
                                    navigateToScreen(NavTab.MORE, "card_studio", fromHubMenuSheet = true)
                                }
                                "tajweed_teacher" -> {
                                    navigateToScreen(NavTab.MORE, "tajweed_teacher", fromHubMenuSheet = true)
                                }
                                "kids_corner" -> {
                                    navigateToScreen(NavTab.MORE, "kids_corner", fromHubMenuSheet = true)
                                }
                                "fiqh_inheritance" -> {
                                    navigateToScreen(NavTab.MORE, "fiqh_inheritance", fromHubMenuSheet = true)
                                }
                                "salawat" -> {
                                    navigateToScreen(NavTab.MORE, "salawat", fromHubMenuSheet = true)
                                }
                                "zakat" -> {
                                    showZakatCalculator = true
                                }
                                "settings" -> {
                                    navigateToScreen(NavTab.MORE, "settings", fromHubMenuSheet = true)
                                }
                            }
                        }
                    )
                }

                // Determine if the user is currently viewing the primary full player screen for the active audio stream
                val isOnPrimaryMushafPlayer = currentTab == NavTab.AUDIO && activeQuranSubView == "mushaf_pages"
                val isOnPrimarySurahPlayer = currentTab == NavTab.AUDIO && (activeQuranSubView == "surahs_text" || activeQuranSubView == "recitations")
                val isOnPrimaryRadioPlayer = (currentTab == NavTab.MORE && currentMoreSubScreen == "quran_radio") ||
                    (currentTab == NavTab.AUDIO && activeQuranSubView == "radio")

                val shouldHideFloatingCardBecausePrimaryPlayerVisible = when {
                    isAudioPlaying -> (isOnPrimaryMushafPlayer || isOnPrimarySurahPlayer) // Show top mute banner instead so it never covers Mushaf bottom bar
                    isRadioPlaying -> isOnPrimaryRadioPlayer
                    isMushafAudioPlaying || isMushafPaused -> isOnPrimaryMushafPlayer
                    isSurahAudioPlaying -> isOnPrimarySurahPlayer
                    else -> false
                }

                // Top non-overlapping Mute Notification Sound Banner when user is inside Mushaf/Surah and a notification sound arrives
                com.example.ui.components.FloatingNotificationSoundMuteBanner(
                    visible = isAudioPlaying && !showAthanOverlay && (isOnPrimaryMushafPlayer || isOnPrimarySurahPlayer),
                    soundTitle = if (settings.language == AppLanguage.ARABIC) {
                        currentlyPlayingSound?.titleAr ?: "تنبيه صوتي"
                    } else {
                        currentlyPlayingSound?.titleEn ?: "Alert Sound"
                    },
                    isArabic = settings.language == AppLanguage.ARABIC,
                    onMuteSound = {
                        viewModel.stopSound()
                    },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 54.dp)
                )

                // Global Persistent Audio Player Card across screens where the primary player is not already open
                if (isAnyAudioPlaying && !shouldHideFloatingCardBecausePrimaryPlayerVisible && !showAthanOverlay) {
                    val surahAudioName by QuranSurahAudioManager.currentSurahName.collectAsState()
                    val surahAyahNumber by QuranSurahAudioManager.currentAyahNumber.collectAsState()
                    val mushafCurrentPage by QuranMushafAudioManager.currentPage.collectAsState()
                    val mushafRepeatMode by QuranMushafAudioManager.repeatMode.collectAsState()
                    val currentRadioStation by com.example.audio.QuranRadioPlayerManager.currentStation.collectAsState()

                    val activeAudioTitle = when {
                        isAudioPlaying -> if (settings.language == AppLanguage.ARABIC) {
                            currentlyPlayingSound?.titleAr ?: "تنبيه صوتي"
                        } else {
                            currentlyPlayingSound?.titleEn ?: "Notification Alert"
                        }
                        isRadioPlaying -> {
                            val st = currentRadioStation
                            if (settings.language == AppLanguage.ARABIC) {
                                "📻 ${st?.titleAr ?: "إذاعة القرآن الكريم المباشرة"}"
                            } else {
                                "📻 ${st?.titleEn ?: "Live Quran Radio"}"
                            }
                        }
                        isSurahAudioPlaying -> if (settings.language == AppLanguage.ARABIC) {
                            "سورة $surahAudioName • آية ﴿$surahAyahNumber﴾"
                        } else {
                            "Surah $surahAudioName • Ayah $surahAyahNumber"
                        }
                        isMushafAudioPlaying || isMushafPaused -> if (mushafAudioTitle.isNotBlank()) {
                            mushafAudioTitle
                        } else if (settings.language == AppLanguage.ARABIC) {
                            "المصحف المرتل • صفحة $mushafCurrentPage 📜"
                        } else {
                            "Mushaf Recitation • Page $mushafCurrentPage 📜"
                        }
                        else -> null
                    }

                    val activeAudioSubtitle = when {
                        isAudioPlaying -> if (settings.language == AppLanguage.ARABIC) {
                            currentlyPlayingSound?.subtitleAr ?: "اضغط لإيقاف صوت الإشعار فوراً"
                        } else {
                            currentlyPlayingSound?.subtitleEn ?: "Tap to mute alert sound"
                        }
                        isRadioPlaying -> currentRadioStation?.subtitleAr ?: "بث مباشر على مدار الساعة"
                        isSurahAudioPlaying -> "القارئ ${QuranSurahAudioManager.currentReciterName.value}"
                        isMushafAudioPlaying || isMushafPaused -> "القارئ ${QuranMushafAudioManager.getReciterNameAr()} • ص $mushafCurrentPage"
                        else -> ""
                    }

                    val activeSourceBadge = when {
                        isAudioPlaying -> if (settings.language == AppLanguage.ARABIC) "🔔 صوت إشعار / تنبيه" else "🔔 Alert Sound"
                        isRadioPlaying -> if (settings.language == AppLanguage.ARABIC) "إذاعة مباشرة 24/7" else "Live Radio 24/7"
                        isSurahAudioPlaying -> if (settings.language == AppLanguage.ARABIC) "تلاوة السور • HD" else "Surah Audio • HD"
                        else -> if (settings.language == AppLanguage.ARABIC) "المصحف المرتل • HD" else "Mushaf Audio • HD"
                    }

                    val activeProgressFraction = when {
                        isMushafAudioPlaying || isMushafPaused -> (QuranMushafAudioManager.getProgressPercent() / 100f)
                        isSurahAudioPlaying -> (QuranSurahAudioManager.getProgressPercent() / 100f)
                        else -> 0f
                    }

                    FloatingAudioPlayerPill(
                        isPlaying = isMushafAudioPlaying || isSurahAudioPlaying || isAudioPlaying || isRadioPlaying,
                        isPaused = isMushafPaused,
                        repeatMode = mushafRepeatMode,
                        currentSound = if (isAudioPlaying) currentlyPlayingSound else null,
                        customTitle = activeAudioTitle,
                        customSubtitle = activeAudioSubtitle,
                        sourceBadge = activeSourceBadge,
                        progressFraction = activeProgressFraction,
                        isNotificationSoundPlaying = isAudioPlaying,
                        isArabic = settings.language == AppLanguage.ARABIC,
                        onTogglePlayPause = {
                            when {
                                isAudioPlaying -> viewModel.stopSound()
                                isRadioPlaying -> com.example.audio.QuranRadioPlayerManager.togglePlayPause(this@MainActivity)
                                isMushafAudioPlaying -> QuranMushafAudioManager.pause()
                                isMushafPaused -> QuranMushafAudioManager.resume(this@MainActivity)
                                isSurahAudioPlaying -> QuranSurahAudioManager.togglePlayPause(this@MainActivity)
                            }
                        },
                        onCycleRepeat = {
                            if (isSurahAudioPlaying) {
                                QuranSurahAudioManager.cycleRepeatMode()
                            } else {
                                QuranMushafAudioManager.cycleRepeatMode()
                            }
                        },
                        onSkipPrevious = {
                            when {
                                isRadioPlaying -> com.example.audio.QuranRadioPlayerManager.previousStation(this@MainActivity)
                                isSurahAudioPlaying -> QuranSurahAudioManager.previousAyah(this@MainActivity)
                                isMushafAudioPlaying || isMushafPaused -> QuranMushafAudioManager.previousPageRecitation(this@MainActivity)
                            }
                        },
                        onSkipNext = {
                            when {
                                isRadioPlaying -> com.example.audio.QuranRadioPlayerManager.nextStation(this@MainActivity)
                                isSurahAudioPlaying -> QuranSurahAudioManager.nextAyah(this@MainActivity)
                                isMushafAudioPlaying || isMushafPaused -> QuranMushafAudioManager.nextPageRecitation(this@MainActivity)
                            }
                        },
                        onMuteNotificationSound = {
                            viewModel.stopSound()
                        },
                        onStopSound = {
                            viewModel.stopSound()
                            QuranSurahAudioManager.stop(this@MainActivity)
                            QuranMushafAudioManager.stop(this@MainActivity)
                            com.example.audio.QuranRadioPlayerManager.stop()
                        },
                        onOpenAudioScreen = {
                            if (isRadioPlaying) {
                                quranInitialView = "radio"
                                mushafTargetPage = null
                                quranNavTrigger++
                                currentTab = NavTab.AUDIO
                            } else if (isMushafAudioPlaying || isMushafPaused) {
                                quranInitialView = "mushaf_pages"
                                mushafTargetPage = mushafCurrentPage
                                quranNavTrigger++
                                currentTab = NavTab.AUDIO
                            } else if (isSurahAudioPlaying) {
                                quranInitialView = "surahs_text"
                                mushafTargetPage = null
                                quranNavTrigger++
                                currentTab = NavTab.AUDIO
                            } else {
                                viewModel.stopSound()
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(
                                bottom = if (
                                    !isExpandedLayout && !isFullScreenMushaf && !showIslamicHubMenu && (
                                        currentTab == NavTab.PRAYERS ||
                                        (currentTab == NavTab.AUDIO && activeQuranSubView != "mushaf_pages") ||
                                        currentTab == NavTab.AZKAR ||
                                        (currentTab == NavTab.MORE && currentMoreSubScreen == "menu")
                                    )
                                ) 84.dp else 18.dp,
                                start = 10.dp,
                                end = 10.dp
                            )
                    )
                }

                // Pre-Welcome Device Performance & Operation Mode Setup Screen (Asked upon install BEFORE Welcome Screen)
                if (showDevicePerformanceSetup && !showSplashScreen) {
                    com.example.ui.components.DevicePerformanceOnboardingDialog(
                        isArabic = settings.language == AppLanguage.ARABIC,
                        initialTier = if (settings.hasCompletedDeviceSetup) settings.devicePerformanceTier else null,
                        initialOverlayAllowed = if (settings.hasCompletedDeviceSetup) settings.isSystemOverlaySupportedAndAllowed else null,
                        isFromSettings = false,
                        onConfirmSelection = { selectedTier, allowOverlay ->
                            val shouldDisableFloatingBubble = !allowOverlay || selectedTier == com.example.model.DevicePerformanceTier.WEAK
                            if (shouldDisableFloatingBubble) {
                                try {
                                    stopService(Intent(this@MainActivity, com.example.service.PersistentFloatingOverlayService::class.java))
                                } catch (_: Throwable) {}
                            }
                            viewModel.updateSettings(
                                settings.copy(
                                    devicePerformanceTier = selectedTier,
                                    isSystemOverlaySupportedAndAllowed = allowOverlay,
                                    hasCompletedDeviceSetup = true,
                                    isFloatingOverlayServiceEnabled = if (shouldDisableFloatingBubble) false else settings.isFloatingOverlayServiceEnabled
                                )
                            )
                            if (selectedTier == com.example.model.DevicePerformanceTier.STRONG) {
                                try {
                                    com.example.data.CustomAdhanAudioRepository.preloadAllCustomTracks(this@MainActivity)
                                } catch (_: Throwable) {}
                            }
                            showDevicePerformanceSetup = false
                            if (pendingWelcomeAfterSetup) {
                                pendingWelcomeAfterSetup = false
                                showWelcomeDialog = true
                            }
                        }
                    )
                }

                // Full-Screen Interactive Welcome & Practical Onboarding Academy Overlay
                if (showWelcomeDialog && !showDevicePerformanceSetup && !showSplashScreen) {
                    WelcomeDialog(
                        isArabic = settings.language == AppLanguage.ARABIC,
                        isAudioPlaying = isAudioPlaying,
                        currentlyPlayingSound = currentlyPlayingSound,
                        onPlaySoundPreview = { sound ->
                            viewModel.playSoundPreview(sound)
                        },
                        onStopSound = {
                            viewModel.stopSound()
                        },
                        onQuickAction = { action ->
                            when (action) {
                                com.example.ui.components.WelcomeQuickAction.OPEN_CITY_SELECTOR -> {
                                    showCitySelector = true
                                }
                                com.example.ui.components.WelcomeQuickAction.OPEN_AUDIO_LIBRARY -> {
                                    showAudioLibraryDialog = true
                                }
                                com.example.ui.components.WelcomeQuickAction.OPEN_MUSHAF_MEDINA -> {
                                    mushafTargetPage = null
                                    quranInitialView = "mushaf_pages"
                                    quranNavTrigger++
                                    currentTab = NavTab.AUDIO
                                }
                                com.example.ui.components.WelcomeQuickAction.OPEN_QURAN_RECITATIONS -> {
                                    mushafTargetPage = null
                                    quranInitialView = "recitations"
                                    quranNavTrigger++
                                    currentTab = NavTab.AUDIO
                                }
                                com.example.ui.components.WelcomeQuickAction.OPEN_KHATMAH_TRACKER -> {
                                    currentTab = NavTab.MORE
                                    currentMoreSubScreen = "khatmah"
                                }
                                com.example.ui.components.WelcomeQuickAction.OPEN_HISN_MUSLIM -> {
                                    targetAzkarCategoryState.value = null
                                    targetAzkarIdState.value = null
                                    targetAzkarSubViewState.value = "hisn_muslim"
                                    azkarNavTriggerState.value++
                                    currentTab = NavTab.AZKAR
                                }
                                com.example.ui.components.WelcomeQuickAction.OPEN_SMART_ATHKAR -> {
                                    showSmartAthkarModal = true
                                }
                                com.example.ui.components.WelcomeQuickAction.OPEN_QIBLA_COMPASS -> {
                                    currentTab = NavTab.MORE
                                    currentMoreSubScreen = "qibla"
                                }
                                com.example.ui.components.WelcomeQuickAction.OPEN_TASBIH -> {
                                    currentTab = NavTab.TASBIH
                                }
                                com.example.ui.components.WelcomeQuickAction.OPEN_WORSHIP_TRACKER -> {
                                    currentTab = NavTab.MORE
                                    currentMoreSubScreen = "worship"
                                }
                                com.example.ui.components.WelcomeQuickAction.OPEN_SETTINGS -> {
                                    currentTab = NavTab.MORE
                                    currentMoreSubScreen = "settings"
                                }
                            }
                        },
                        onDismiss = { showWelcomeDialog = false }
                    )
                }

                // What's New Dialog (Shown once per new version update, and re-openable from Settings)
                if (showWhatsNewV16Dialog && !showSplashScreen && !showAppInitScreen && !showDevicePerformanceSetup && !showWelcomeDialog) {
                    com.example.ui.components.WhatsNewV16Dialog(
                        isArabic = settings.language == AppLanguage.ARABIC,
                        previousVersionName = if (previousVersionName == com.example.BuildConfig.VERSION_NAME) "1.8" else previousVersionName,
                        currentVersionName = com.example.BuildConfig.VERSION_NAME,
                        onDismiss = {
                            showWhatsNewV16Dialog = false
                            appPrefs.edit()
                                .putInt("whats_new_seen_version_code", com.example.BuildConfig.VERSION_CODE)
                                .apply()
                        }
                    )
                }

                // Daily Dua Popup (Strictly once per local calendar day)
                if (showDailyDuaPopup && !showSplashScreen && !showAppInitScreen && !showDevicePerformanceSetup && !showWelcomeDialog && !showWhatsNewV16Dialog && !showAthanOverlay) {
                    LaunchedEffect(Unit) {
                        com.example.util.DailyDuaReminderManager.markDailyPopupShownToday(this@MainActivity)
                    }
                    com.example.ui.components.DailyDuaPopupDialog(
                        onDismiss = {
                            com.example.util.DailyDuaReminderManager.markDailyPopupShownToday(this@MainActivity)
                            showDailyDuaPopup = false
                        }
                    )
                }
                }
            }
        }
    }
}

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // Preserve active screen cleanly when unlocking or re-entering from launcher instead of re-showing Splash
        lastBackgroundTime = 0L
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        if (intent == null) return

        val hasDirectExtras = intent.hasExtra("EXTRA_NAV_TAB") ||
            intent.hasExtra("EXTRA_MUSHAF_PAGE") ||
            intent.hasExtra("EXTRA_REMINDER_PRAYER_TYPE") ||
            intent.hasExtra("open_screen") ||
            intent.getBooleanExtra("EXTRA_OPEN_ATHKAR", false) ||
            intent.getBooleanExtra("EXTRA_OPEN_DHIKR_DIALOG", false) ||
            intent.getBooleanExtra("EXTRA_OPEN_ATHAN_OVERLAY", false) ||
            intent.getBooleanExtra("EXTRA_OPEN_QUICK_TASBIH", false)

        if (hasDirectExtras) {
            showSplashScreenState.value = false
            lastBackgroundTime = 0L
        }

        val openScreenExtra = intent.getStringExtra("open_screen")
        if (openScreenExtra == "sacred_seasons") {
            targetMoreSubScreenState.value = "sacred_seasons"
            intent.removeExtra("open_screen")
        }

        // 1. Direct Tab & Content routing from rich notifications & widgets
        val navTabStr = intent.getStringExtra("EXTRA_NAV_TAB")
        if (navTabStr != null) {
            when (navTabStr) {
                "AZKAR" -> {
                    val requestedCategory = intent.getStringExtra("EXTRA_AZKAR_CATEGORY")
                    targetAzkarCategoryState.value = requestedCategory
                    targetAzkarIdState.value = if (intent.hasExtra("EXTRA_AZKAR_ID")) intent.getIntExtra("EXTRA_AZKAR_ID", -1) else null
                    targetAzkarSubViewState.value = if (requestedCategory != null || targetAzkarIdState.value != null) "hisn_muslim" else "hub"
                    azkarNavTriggerState.value++
                    targetNavTabState.value = NavTab.AZKAR
                }
                "MUSHAF_RESUME" -> {
                    val savedPage = com.example.data.BookmarkRepository.getInstance(this)
                        .getSavedMushafPage()
                        .coerceIn(1, 604)
                    targetMushafPageState.value = savedPage
                    mushafNavTriggerState.intValue++
                    targetNavTabState.value = NavTab.AUDIO
                }
                "QURAN" -> {
                    val page = intent.getIntExtra("EXTRA_MUSHAF_PAGE", -1)
                    if (page > 0) {
                        targetMushafPageState.value = page
                        mushafNavTriggerState.intValue++
                    }
                    targetNavTabState.value = NavTab.AUDIO
                }
                "RADIO" -> {
                    targetQuranSubViewState.value = "radio"
                    quranSubTriggerState.intValue++
                    targetNavTabState.value = NavTab.AUDIO
                }
                "WORSHIP" -> {
                    targetMoreSubScreenState.value = "worship"
                    val prayerName = intent.getStringExtra("EXTRA_REMINDER_PRAYER_TYPE")
                    targetReminderPrayerTypeState.value = prayerName?.let {
                        try { PrayerType.valueOf(it) } catch (_: Exception) { null }
                    }
                    targetAutoMarkPrayerDoneState.value = intent.getBooleanExtra("EXTRA_AUTO_MARK_PRAYER_DONE", false)
                    intent.removeExtra("EXTRA_REMINDER_PRAYER_TYPE")
                    intent.removeExtra("EXTRA_AUTO_MARK_PRAYER_DONE")
                }
                "HADITH" -> targetMoreSubScreenState.value = "hadith_library"
                "SACRED_SEASONS" -> targetMoreSubScreenState.value = "sacred_seasons"
                "AUDIO" -> targetNavTabState.value = NavTab.AUDIO
                "TASBIH" -> targetNavTabState.value = NavTab.TASBIH
                "PRAYERS" -> targetNavTabState.value = NavTab.PRAYERS
                "QIBLA" -> targetMoreSubScreenState.value = "qibla"
                "SALAWAT" -> targetMoreSubScreenState.value = "salawat"
            }
            intent.removeExtra("EXTRA_NAV_TAB")
            intent.removeExtra("EXTRA_AZKAR_CATEGORY")
            intent.removeExtra("EXTRA_AZKAR_ID")
            intent.removeExtra("EXTRA_OPEN_ATHKAR")
        }

        // Direct delayed prayer reminder fallback if EXTRA_REMINDER_PRAYER_TYPE was provided directly
        if (intent.hasExtra("EXTRA_REMINDER_PRAYER_TYPE")) {
            targetMoreSubScreenState.value = "worship"
            val prayerName = intent.getStringExtra("EXTRA_REMINDER_PRAYER_TYPE")
            targetReminderPrayerTypeState.value = prayerName?.let {
                try { PrayerType.valueOf(it) } catch (_: Exception) { null }
            }
            targetAutoMarkPrayerDoneState.value = intent.getBooleanExtra("EXTRA_AUTO_MARK_PRAYER_DONE", false)
            intent.removeExtra("EXTRA_REMINDER_PRAYER_TYPE")
            intent.removeExtra("EXTRA_AUTO_MARK_PRAYER_DONE")
        }

        // 2. Direct page jump to Daily Wird or Mushaf page
        if (intent.hasExtra("EXTRA_MUSHAF_PAGE")) {
            val page = intent.getIntExtra("EXTRA_MUSHAF_PAGE", -1)
            if (page > 0) {
                targetMushafPageState.value = page
                targetNavTabState.value = NavTab.AUDIO
            }
            intent.removeExtra("EXTRA_MUSHAF_PAGE")
        }

        // 3. Hourly reflection / Dhikr / Hadith / Ayah dialog
        val shouldOpenDhikr = intent.getBooleanExtra("EXTRA_OPEN_DHIKR_DIALOG", false)
        if (shouldOpenDhikr) {
            dhikrTitleState.value = intent.getStringExtra("EXTRA_DHIKR_TITLE") ?: ""
            dhikrTextState.value = intent.getStringExtra("EXTRA_DHIKR_TEXT") ?: ""
            dhikrSourceState.value = intent.getStringExtra("EXTRA_DHIKR_SOURCE") ?: ""
            openDhikrDialogState.value = true
            intent.removeExtra("EXTRA_OPEN_DHIKR_DIALOG")
            intent.removeExtra("EXTRA_DHIKR_TITLE")
            intent.removeExtra("EXTRA_DHIKR_TEXT")
            intent.removeExtra("EXTRA_DHIKR_SOURCE")
        }

        // 4. Azan / Iqama / Pre-prayer full screen overlay
        val shouldOpenAthan = intent.getBooleanExtra("EXTRA_OPEN_ATHAN_OVERLAY", false)
        if (shouldOpenAthan) {
            val alertTypeStr = intent.getStringExtra("EXTRA_ALERT_SCREEN_TYPE") ?: "ATHAN"
            alertScreenTypeState.value = try {
                AlertScreenType.valueOf(alertTypeStr)
            } catch (e: Exception) {
                AlertScreenType.ATHAN
            }
            val prayerTypeStr = intent.getStringExtra("EXTRA_ATHAN_PRAYER_TYPE")
            alertPrayerTypeState.value = if (!prayerTypeStr.isNullOrEmpty()) {
                try {
                    PrayerType.valueOf(prayerTypeStr)
                } catch (e: Exception) {
                    null
                }
            } else null
            alertPrayerTimestampState.value = intent.getLongExtra("EXTRA_ATHAN_TIMESTAMP", 0L)
            val resolvedId = intent.getStringExtra("EXTRA_RESOLVED_SOUND_ID")
            alertResolvedSoundState.value = resolvedId?.let { id -> SoundType.entries.find { it.id == id } }
            openAthanOverlayState.value = true
            intent.removeExtra("EXTRA_OPEN_ATHAN_OVERLAY")
        }

        // 5. Quick Tasbih overlay
        val shouldOpenQuickTasbih = intent.getBooleanExtra("EXTRA_OPEN_QUICK_TASBIH", false)
        if (shouldOpenQuickTasbih) {
            openQuickTasbihState.value = true
            intent.removeExtra("EXTRA_OPEN_QUICK_TASBIH")
        }
    }

    override fun onPause() {
        super.onPause()
        com.example.service.PrayerNotificationHelper.isMainActivityVisible = false
        lastBackgroundTime = System.currentTimeMillis()
    }

    override fun onResume() {
        super.onResume()
        com.example.service.PrayerNotificationHelper.isMainActivityVisible = true
        lastBackgroundTime = 0L
        viewModel.refreshScheduleOnResume()
        val nowMs = System.currentTimeMillis()
        if (nowMs - lastResumeHeavySyncMs >= 30_000L) {
            lastResumeHeavySyncMs = nowMs
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val canScheduleExact = com.example.service.PrayerAlarmScheduler.canScheduleExactAlarms(this@MainActivity)
                    if (canScheduleExact) {
                        com.example.service.PrayerAlarmScheduler.scheduleAllPrayerAlarms(this@MainActivity, force = false)
                    }
                    com.example.service.PrayerNotificationHelper.syncAllCustomNotificationChannels(
                        this@MainActivity,
                        viewModel.settings.value
                    )
                    OmarWidgetUpdater.updateAllWidgets(this@MainActivity)
                    val appWidgetManager = android.appwidget.AppWidgetManager.getInstance(this@MainActivity)
                    val glanceWidgetIds = appWidgetManager.getAppWidgetIds(
                        android.content.ComponentName(this@MainActivity, com.example.ui.widgets.PrayerWidgetReceiver::class.java)
                    )
                    if (glanceWidgetIds.isNotEmpty()) {
                        PrayerWidget().updateAll(this@MainActivity)
                    }
                } catch (_: Throwable) {}
            }
        }
    }

    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        val keyCode = event.keyCode
        if (keyCode == android.view.KeyEvent.KEYCODE_VOLUME_UP || keyCode == android.view.KeyEvent.KEYCODE_VOLUME_DOWN) {
            if (event.action == android.view.KeyEvent.ACTION_DOWN) {
                val isVolumeUp = keyCode == android.view.KeyEvent.KEYCODE_VOLUME_UP
                if (com.example.audio.AudioSynthService.isPlaying.value &&
                    com.example.audio.AudioSynthService.handleHardwareVolumeKey(this, isVolumeUp)
                ) {
                    return true
                }
                val audioManager = getSystemService(android.content.Context.AUDIO_SERVICE) as? android.media.AudioManager
                val direction = if (isVolumeUp) {
                    android.media.AudioManager.ADJUST_RAISE
                } else {
                    android.media.AudioManager.ADJUST_LOWER
                }
                audioManager?.adjustStreamVolume(
                    android.media.AudioManager.STREAM_MUSIC,
                    direction,
                    android.media.AudioManager.FLAG_SHOW_UI
                )
            }
            return true
        }
        return super.dispatchKeyEvent(event)
    }
}
