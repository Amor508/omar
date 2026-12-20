package com.example

import android.content.Context
import android.provider.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.SettingsDataStore
import com.example.data.TasbihRepository
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.ui.screens.CountdownTimeCapsule
import com.example.ui.screens.FridayBlessingCard
import com.example.util.BackupRestoreManager
import com.example.util.DirectBootStorage
import com.example.util.OemDeepSleepHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("مؤذن عمر", appName)
  }

  @Test
  fun `qibla bearing calculation is within valid range`() {
    // Cairo coordinates: ~30.0444 N, 31.2357 E (Bearing to Mecca is ~136 degrees)
    val bearingCairo = com.example.calculator.QiblaCalculator.calculateQiblaBearing(30.0444, 31.2357)
    assertTrue("Cairo Qibla bearing should be around 136°", bearingCairo in 130.0..140.0)

    val distanceCairo = com.example.calculator.QiblaCalculator.calculateDistanceToKaaba(30.0444, 31.2357)
    assertTrue("Distance Cairo to Mecca should be roughly 1200-1400 km", distanceCairo in 1200.0..1400.0)
  }

  @Test
  fun `daily worship record score calculation works accurately`() {
    val record = com.example.model.DailyWorshipRecord(
      dateKey = "2026-10-24",
      fajrDone = true,
      dhuhrDone = true,
      asrDone = true,
      maghribDone = true,
      ishaDone = true
    )
    val score = record.calculateScore()
    assertTrue("Score with 5 prayers done should be at least 50%", score >= 50)
  }

  @Test
  fun `backup restore round trip preserves settings khatmah and tasbih`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val store = SettingsDataStore(context)

    store.saveSettings(
      AppSettings(
        language = AppLanguage.ENGLISH,
        customCityNameEn = "Alexandria",
        isImmediatePreAdhanEnabled = true,
        immediatePreAdhanLeadSeconds = 12
      )
    )
    DirectBootStorage.getSharedPreferences(context, "khatmah_prefs").edit()
      .putInt("current_page", 214)
      .commit()
    TasbihRepository.setCount(context, 77)

    val backupJson = BackupRestoreManager.exportAppDataAsJson(context)
    val summary = BackupRestoreManager.getBackupSummary(context, isArabic = false)
    assertTrue(summary.contains("p.214"))
    assertTrue(summary.contains("77"))

    // Overwrite state before restoring
    store.saveSettings(AppSettings(language = AppLanguage.ARABIC, customCityNameEn = "Cairo", immediatePreAdhanLeadSeconds = 0))
    DirectBootStorage.getSharedPreferences(context, "khatmah_prefs").edit().putInt("current_page", 1).commit()
    TasbihRepository.setCount(context, 0)

    assertTrue(BackupRestoreManager.importAppDataFromJson(context, backupJson))
    assertFalse(BackupRestoreManager.importAppDataFromJson(context, "{invalid-json"))

    val restored = store.loadSettings()
    assertEquals(AppLanguage.ENGLISH, restored.language)
    assertEquals("Alexandria", restored.customCityNameEn)
    assertEquals(12, restored.immediatePreAdhanLeadSeconds)
    assertEquals(214, DirectBootStorage.getSharedPreferences(context, "khatmah_prefs").getInt("current_page", 1))
    assertEquals(77, TasbihRepository.getCount(context))
  }

  @Test
  fun `oem deep sleep helper persists checklist and opens standard battery settings`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val app = context.applicationContext as android.app.Application

    OemDeepSleepHelper.setRecentsLockConfirmed(context, true)
    OemDeepSleepHelper.setAutoStartConfirmed(context, true)
    assertTrue(OemDeepSleepHelper.isRecentsLockConfirmed(context))
    assertTrue(OemDeepSleepHelper.isAutoStartConfirmed(context))

    OemDeepSleepHelper.requestUnrestrictedBattery(context)
    val launched = shadowOf(app).nextStartedActivity
    assertNotNull("Battery optimization settings intent should be started", launched)
    assertEquals(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS, launched.action)
  }

  @Test
  fun `home cards render Arabic labels and handle clicks under Compose`() {
    var clicked = false
    composeTestRule.setContent {
      MaterialTheme {
        androidx.compose.foundation.layout.Column {
          CountdownTimeCapsule(value = "05", unitLabel = "دقيقة", isDarkTheme = false)
          FridayBlessingCard(isArabic = true, onReadSurahKahf = { clicked = true })
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("05").assertIsDisplayed()
    composeTestRule.onNodeWithText("دقيقة").assertIsDisplayed()
    composeTestRule.onNodeWithText("جمعة مباركة وسننها ✨").assertIsDisplayed()
    composeTestRule.onNodeWithText("سورة الكهف 📖").performClick()
    composeTestRule.waitForIdle()
    assertTrue(clicked)
  }

  @Test
  fun `fresh install settings data store defaults asr juristic method to three madhabs`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    DirectBootStorage.getSharedPreferences(context, "omar_app_settings").edit().clear().commit()
    val loaded = SettingsDataStore(context).loadSettings()
    assertEquals(com.example.model.JuristicMethod.STANDARD, loaded.juristicMethod)
    assertEquals(1.0, loaded.juristicMethod.shadowFactor, 0.0001)
    assertTrue(loaded.juristicMethod.titleAr.contains("المذاهب الثلاثة"))
  }

  @Test
  fun `daily dua popup and notification trigger strictly once per day`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    DirectBootStorage.getSharedPreferences(context, "app_prefs").edit().clear().commit()
    DirectBootStorage.getSharedPreferences(context, "omar_alarm_dedup_prefs").edit().clear().commit()

    val day1 = java.time.LocalDate.of(2026, 12, 13)
    val day2 = day1.plusDays(1)

    assertTrue(com.example.util.DailyDuaReminderManager.shouldShowDailyPopupToday(context, day1))
    com.example.util.DailyDuaReminderManager.markDailyPopupShownToday(context, day1)
    assertFalse(com.example.util.DailyDuaReminderManager.shouldShowDailyPopupToday(context, day1))
    assertTrue(com.example.util.DailyDuaReminderManager.shouldShowDailyPopupToday(context, day2))

    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
    val firstSent = com.example.util.DailyDuaReminderManager.showDailyDuaNotificationIfDueToday(context)
    val secondSentSameDay = com.example.util.DailyDuaReminderManager.showDailyDuaNotificationIfDueToday(context)
    assertTrue(firstSent)
    assertFalse("Daily Dua notification must never fire twice on the same day", secondSentSameDay)
    assertNotNull(shadowOf(nm).getNotification(com.example.util.DailyDuaReminderManager.NOTIFICATION_ID))
  }

  @Test
  fun `whats new 2_0_0 and daily dua dialogs render and dismiss under Compose`() {
    var whatsNewDismissed = false
    var duaDismissed = false

    composeTestRule.setContent {
      val showWhatsNew = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }
      val showDua = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }
      MaterialTheme {
        if (showWhatsNew.value) {
          com.example.ui.components.WhatsNewV16Dialog(
            isArabic = true,
            previousVersionName = "1.8",
            currentVersionName = "2.0.0",
            onDismiss = {
              whatsNewDismissed = true
              showWhatsNew.value = false
            }
          )
        }
        if (!showWhatsNew.value && showDua.value) {
          com.example.ui.components.DailyDuaPopupDialog(
            onDismiss = {
              duaDismissed = true
              showDua.value = false
            }
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("الجديد في «مؤذن عمر» الإصدار 2.0.0 ✨").assertIsDisplayed()
    composeTestRule.onNodeWithTag("whats_new_dismiss_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(whatsNewDismissed)

    composeTestRule.onNodeWithText(com.example.util.DailyDuaReminderManager.DAILY_DUA_TEXT).assertIsDisplayed()
    composeTestRule.onNodeWithTag("daily_dua_confirm_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue(duaDismissed)
  }

  @Test
  fun `offline manager exposes all 25 reciters selector and search dialog`() {
    composeTestRule.setContent {
      MaterialTheme {
        com.example.ui.screens.OfflineManagerScreen(
          settings = AppSettings(language = com.example.model.AppLanguage.ARABIC),
          onBack = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("offline_reciter_selector_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("offline_open_all_reciters_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("offline_all_reciters_search_input").performTextInput("الدوسري")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("offline_dialog_reciter_dosari").assertIsDisplayed()
  }

  @Test
  fun `quran typography dialog shows medina uthmani font and font size controls`() {
    var selectedFont = "amiri"
    var fontSize = 24f

    composeTestRule.setContent {
      MaterialTheme {
        com.example.ui.components.QuranReadingAccessibilityDialog(
          isArabic = true,
          isDark = false,
          fontSize = fontSize,
          onFontSizeChange = { fontSize = it },
          lineSpacing = 1.9f,
          onLineSpacingChange = {},
          selectedQuranFont = selectedFont,
          onSelectQuranFont = { selectedFont = it },
          selectedReadingTheme = "sepia",
          onSelectReadingTheme = {},
          isContinuousTextMode = true,
          onToggleContinuousMode = {},
          activeFontFamily = com.example.ui.theme.UthmaniFontFamily,
          onDismiss = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("مصحف المدينة (عثماني)").performScrollTo().assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    assertEquals("uthmani", selectedFont)
  }

  @Test
  fun `quran offline repository loads exact page juz hizb quarter and sajdah metadata`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    kotlinx.coroutines.runBlocking {
      val baqarahMetas = com.example.data.QuranOfflineRepository.getSurahAyahMetas(context, 2)
      assertEquals(286, baqarahMetas.size)
      assertEquals(2, baqarahMetas.first().page)
      assertEquals(1, baqarahMetas.first().juz)
      assertEquals(1, baqarahMetas.first().hizbQuarter)
      // Ayah 26 of Al-Baqarah starts Quarter 2 of Hizb 1
      assertTrue(com.example.data.QuranOfflineRepository.isHizbQuarterStart(2, 26))
      assertFalse(com.example.data.QuranOfflineRepository.isHizbQuarterStart(2, 2))

      // Surah Al-Alaq (96) last ayah (19) is a Sajdah verse
      val alaqMetas = com.example.data.QuranOfflineRepository.getSurahAyahMetas(context, 96)
      assertEquals(19, alaqMetas.size)
      assertTrue(alaqMetas.last().isSajdah)
    }
  }

  @Test
  fun `uthmani ayah action dialog renders sajdah and triggers all callbacks under Compose`() {
    var playClicked = false
    var tafseerClicked = false
    var saveMarkClicked = false
    var bookmarkClicked = false
    var copyClicked = false
    var shareClicked = false
    var sajdahClicked = false

    composeTestRule.setContent {
      MaterialTheme {
        com.example.ui.components.UthmaniAyahActionDialog(
          surahNameAr = "العلق",
          surahNameEn = "Al-Alaq",
          ayahNumber = 19,
          ayahText = "كَلَّا لَا تُطِعْهُ وَاسْجُدْ وَاقْتَرِبْ",
          ayahMeta = com.example.data.QuranAyahMeta(
            ayahNumber = 19,
            page = 597,
            juz = 30,
            hizbQuarter = 239,
            isSajdah = true
          ),
          isArabic = true,
          isDark = false,
          isRecitingThisAyah = false,
          isBookmarked = false,
          isSavedReadingMark = false,
          isSajdahAyah = true,
          activeFontFamily = com.example.ui.theme.UthmaniFontFamily,
          onPlayOrPause = { playClicked = true },
          onOpenTafseer = { tafseerClicked = true },
          onSaveReadingMark = { saveMarkClicked = true },
          onToggleBookmark = { bookmarkClicked = true },
          onOpenSajdahDua = { sajdahClicked = true },
          onCopyAyah = { copyClicked = true },
          onShareAyahCard = { shareClicked = true },
          onDismiss = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("uthmani_ayah_action_dialog").assertIsDisplayed()
    composeTestRule.onNodeWithTag("ayah_action_play_btn").performClick()
    composeTestRule.onNodeWithTag("ayah_action_tafseer_btn").performClick()
    composeTestRule.onNodeWithTag("ayah_action_save_mark_btn").performClick()
    composeTestRule.onNodeWithTag("ayah_action_bookmark_btn").performClick()
    composeTestRule.onNodeWithTag("ayah_action_copy_btn").performClick()
    composeTestRule.onNodeWithTag("ayah_action_share_btn").performClick()
    composeTestRule.onNodeWithTag("ayah_action_sajdah_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    assertTrue(playClicked)
    assertTrue(tafseerClicked)
    assertTrue(saveMarkClicked)
    assertTrue(bookmarkClicked)
    assertTrue(copyClicked)
    assertTrue(shareClicked)
    assertTrue(sajdahClicked)
  }

  @Test
  fun `qasr v9 migration purges stale audio slices header caches and calibration offsets`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.example.audio.ArchiveOrgSurahResolver.resetMigrationCheckForTesting()
    context.getSharedPreferences("archive_surah_resolver_v9", Context.MODE_PRIVATE).edit().clear().commit()

    val oldSurahDir = java.io.File(context.filesDir, "quran_surahs/hussary_khatmah3_qasr").apply { mkdirs() }
    val staleMp3 = java.io.File(oldSurahDir, "001.mp3").apply { writeBytes(ByteArray(25_000)) }
    val staleSliceDir = java.io.File(context.cacheDir, "qasr_page_slices_v4").apply { mkdirs() }
    val staleSlice = java.io.File(staleSliceDir, "slice_p1.mp3").apply { writeBytes(ByteArray(12_000)) }

    context.getSharedPreferences("archive_surah_resolver_v8", Context.MODE_PRIVATE)
      .edit().putString("map_aa002_2022101a", "{}").commit()
    context.getSharedPreferences("qasr_mp3_header_cache_v3", Context.MODE_PRIVATE)
      .edit().putString("hdr_test", "{\"src\":\"old\"}").commit()
    DirectBootStorage.getSharedPreferences(context, "quran_page_start_calibration_v3")
      .edit()
      .putInt("hussary_khatmah3_qasr_p2_s2", 4500)
      .putInt("afasy_p2_s2", 1200)
      .commit()

    com.example.audio.ArchiveOrgSurahResolver.ensureCacheMigrated(context)

    assertFalse("Stale Qasr surah file must be deleted", staleMp3.exists())
    assertFalse("Stale Qasr slice dir must be deleted", staleSlice.exists())
    assertTrue(context.getSharedPreferences("archive_surah_resolver_v8", Context.MODE_PRIVATE).all.isEmpty())
    assertTrue(context.getSharedPreferences("qasr_mp3_header_cache_v3", Context.MODE_PRIVATE).all.isEmpty())
    val calPrefs = DirectBootStorage.getSharedPreferences(context, "quran_page_start_calibration_v3")
    assertFalse(calPrefs.contains("hussary_khatmah3_qasr_p2_s2"))
    assertEquals(1200, calPrefs.getInt("afasy_p2_s2", 0))
  }

  @Test
  fun `isValidCachedAudioFile rejects truncated ID3 header files without MPEG frames and accepts valid MP3`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val testDir = java.io.File(context.cacheDir, "mp3_validation_test").apply { mkdirs() }

    // Case 1: 75KB file that is ONLY an ID3v2 header (no MPEG audio frames after header)
    val id3OnlyFile = java.io.File(testDir, "truncated_id3_only.mp3")
    val tagPayloadSize = 70_000
    val id3Bytes = ByteArray(25_000)
    id3Bytes[0] = 'I'.code.toByte()
    id3Bytes[1] = 'D'.code.toByte()
    id3Bytes[2] = '3'.code.toByte()
    id3Bytes[3] = 3
    id3Bytes[6] = ((tagPayloadSize shr 21) and 0x7F).toByte()
    id3Bytes[7] = ((tagPayloadSize shr 14) and 0x7F).toByte()
    id3Bytes[8] = ((tagPayloadSize shr 7) and 0x7F).toByte()
    id3Bytes[9] = (tagPayloadSize and 0x7F).toByte()
    id3OnlyFile.writeBytes(id3Bytes)
    assertFalse(
      "Truncated ID3-only partial file must be rejected",
      com.example.audio.QuranSurahAudioManager.isValidCachedAudioFile(id3OnlyFile, 20_480L)
    )

    // Case 2: Valid 87-byte ID3v2 header followed by real MPEG audio payload (>= minBytes)
    val validFile = java.io.File(testDir, "valid_sawt_qahira.mp3")
    val fullBytes = ByteArray(87 + 25_000)
    fullBytes[0] = 'I'.code.toByte()
    fullBytes[1] = 'D'.code.toByte()
    fullBytes[2] = '3'.code.toByte()
    fullBytes[3] = 3
    fullBytes[9] = 77 // 10 + 77 = 87 bytes ID3 total
    fullBytes[87] = 0xFF.toByte()
    fullBytes[88] = 0xFB.toByte() // MPEG-1 Layer III sync
    validFile.writeBytes(fullBytes)
    assertTrue(
      "Valid MP3 with ID3 header and MPEG sync frames must pass",
      com.example.audio.QuranSurahAudioManager.isValidCachedAudioFile(validFile, 20_480L)
    )
    validFile.delete()
  }

  @Test
  fun `quran reading preferences persist font theme layout waqf and hifz flags`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    DirectBootStorage.getSharedPreferences(context, "quran_prefs").edit().clear().commit()

    val defaults = com.example.data.QuranOfflineRepository.loadReadingPreferences(context)
    assertEquals("uthmani", defaults.fontKey)
    assertEquals("", defaults.readingTheme)
    assertTrue(defaults.isContinuousTextMode)
    assertFalse(defaults.isPageByPageMushafMode)
    assertTrue(defaults.isAutoScrollEnabled)
    assertTrue(defaults.keepScreenOnEnabled)
    assertTrue(defaults.isWaqfHighlightEnabled)
    assertFalse(defaults.isHifzMaskEnabled)

    com.example.data.QuranOfflineRepository.saveReadingPreferences(
      context = context,
      fontKey = "amiri_quran",
      readingTheme = "cream",
      isContinuousTextMode = false,
      isPageByPageMushafMode = true,
      isAutoScrollEnabled = false,
      keepScreenOnEnabled = false,
      isWaqfHighlightEnabled = false,
      isHifzMaskEnabled = true
    )

    val saved = com.example.data.QuranOfflineRepository.loadReadingPreferences(context)
    assertEquals("amiri_quran", saved.fontKey)
    assertEquals("cream", saved.readingTheme)
    assertFalse(saved.isContinuousTextMode)
    assertTrue(saved.isPageByPageMushafMode)
    assertFalse(saved.isAutoScrollEnabled)
    assertFalse(saved.keepScreenOnEnabled)
    assertFalse(saved.isWaqfHighlightEnabled)
    assertTrue(saved.isHifzMaskEnabled)
  }

  @Test
  fun `searchAllAyahs finds verses across entire offline uthmani quran without tashkeel`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    kotlinx.coroutines.runBlocking {
      val results = com.example.data.QuranOfflineRepository.searchAllAyahs(context, "الله لا اله الا هو الحي القيوم")
      assertTrue("Ayat Al-Kursi must be found in global search", results.any { it.surahNumber == 2 && it.ayahNumber == 255 })

      val ikhlasResults = com.example.data.QuranOfflineRepository.searchAllAyahs(context, "قل هو الله احد")
      assertTrue("Surah Al-Ikhlas must be found in global search", ikhlasResults.any { it.surahNumber == 112 && it.ayahNumber == 1 })
    }
  }

  @Test
  fun `tafseer database maps corrected pages to exact surahs via mushaf bounds`() {
    val (surah397, name397Ar, _) = com.example.data.QuranTafseerAndSearchDatabase.getSurahInfoForPage(397)
    assertEquals(29, surah397)
    assertEquals("العنكبوت", name397Ar)

    val (surah416, name416Ar, _) = com.example.data.QuranTafseerAndSearchDatabase.getSurahInfoForPage(416)
    assertEquals(32, surah416)
    assertEquals("السجدة", name416Ar)

    val (surah1, _, _) = com.example.data.QuranTafseerAndSearchDatabase.getSurahInfoForPage(1)
    assertEquals(1, surah1)

    val (surah604, _, _) = com.example.data.QuranTafseerAndSearchDatabase.getSurahInfoForPage(604)
    assertEquals(112, surah604)
  }

  @Test
  fun `tafseer repository parses page json and loads cached tafseer offline`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.example.data.QuranTafseerRepository.clearCache(context)

    val sampleApiJson = """
      {
        "code": 200,
        "status": "OK",
        "data": {
          "number": 1,
          "ayahs": [
            { "number": 1, "text": "تفسير البسملة في سورة الفاتحة", "surah": { "number": 1 }, "numberInSurah": 1 },
            { "number": 2, "text": "الثناء على الله بصفاته التي كلها أوصاف كمال", "surah": { "number": 1 }, "numberInSurah": 2 }
          ]
        }
      }
    """.trimIndent()

    val parsed = com.example.data.QuranTafseerRepository.parsePageApiJson(sampleApiJson)
    assertEquals("تفسير البسملة في سورة الفاتحة", parsed[1 to 1])
    assertEquals("الثناء على الله بصفاته التي كلها أوصاف كمال", parsed[1 to 2])

    val cacheFile = com.example.data.QuranTafseerRepository.getPageCacheFile(
      context, 1, com.example.data.TafseerEdition.MUYASSAR
    )
    cacheFile.parentFile?.mkdirs()
    cacheFile.writeText(sampleApiJson)
    assertTrue(com.example.data.QuranTafseerRepository.isPageCached(context, 1, com.example.data.TafseerEdition.MUYASSAR))

    val (cachedCount, cachedBytes) = com.example.data.QuranTafseerRepository.getCacheStats(context)
    assertEquals(1, cachedCount)
    assertTrue(cachedBytes > 40L)

    kotlinx.coroutines.runBlocking {
      val result = com.example.data.QuranTafseerRepository.loadPageTafseer(
        context = context,
        pageNumber = 1,
        edition = com.example.data.TafseerEdition.MUYASSAR,
        forceRefresh = false
      )
      assertTrue(result.isCachedOffline)
      assertFalse(result.isOfflineFallback)
      assertEquals(7, result.entries.size)
      assertEquals("تفسير البسملة في سورة الفاتحة", result.entries.first { it.ayahNumber == 1 }.tafseerText)
      assertEquals("الثناء على الله بصفاته التي كلها أوصاف كمال", result.entries.first { it.ayahNumber == 2 }.tafseerText)
    }

    com.example.data.QuranTafseerRepository.clearCache(context)
    assertFalse(com.example.data.QuranTafseerRepository.isPageCached(context, 1, com.example.data.TafseerEdition.MUYASSAR))
  }

  @Test
  fun `bookmark repository syncs khatmah on active uthmani read and persists personal ayah notes`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    context.getSharedPreferences("khatmah_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    context.getSharedPreferences("omar_khatmah", Context.MODE_PRIVATE).edit().clear().commit()
    context.getSharedPreferences("quran_bookmarks", Context.MODE_PRIVATE).edit().clear().commit()

    val repo = com.example.data.BookmarkRepository(context)

    // Initial preview open with syncKhatmah = false must NOT overwrite khatmah_prefs current_page
    repo.saveLastReadPosition(surahId = 2, surahName = "البقرة", ayahNumber = 1, pageNumber = 2, syncKhatmah = false)
    assertEquals(1, context.getSharedPreferences("khatmah_prefs", Context.MODE_PRIVATE).getInt("current_page", 1))

    // Active reading with syncKhatmah = true MUST update khatmah_prefs & omar_khatmah
    repo.saveLastReadPosition(surahId = 2, surahName = "البقرة", ayahNumber = 255, pageNumber = 42, syncKhatmah = true)
    assertEquals(42, context.getSharedPreferences("khatmah_prefs", Context.MODE_PRIVATE).getInt("current_page", 1))
    assertEquals(42, context.getSharedPreferences("omar_khatmah", Context.MODE_PRIVATE).getInt("current_page", 1))

    // Personal Ayah note persistence
    assertEquals("", repo.getAyahNote(2, 255))
    repo.saveAyahNote(
      surahId = 2,
      surahName = "البقرة",
      ayahNumber = 255,
      ayahText = "ٱللَّهُ لَآ إِلَـٰهَ إِلَّا هُوَ ٱلْحَىُّ ٱلْقَيُّومُ",
      pageNumber = 42,
      note = "أعظم آية في كتاب الله"
    )
    assertEquals("أعظم آية في كتاب الله", repo.getAyahNote(2, 255))
    val bookmark = repo.bookmarks.value.firstOrNull { it.surahId == 2 && it.ayahNumber == 255 }
    assertNotNull(bookmark)
    assertEquals("أعظم آية في كتاب الله", bookmark?.note)
  }

  @Test
  fun `uthmani ayah action dialog toggles inline note editor and saves reflection`() {
    var savedNote = ""
    composeTestRule.setContent {
      MaterialTheme {
        com.example.ui.components.UthmaniAyahActionDialog(
          surahNameAr = "البقرة",
          surahNameEn = "Al-Baqarah",
          ayahNumber = 255,
          ayahText = "ٱللَّهُ لَآ إِلَـٰهَ إِلَّا هُوَ",
          ayahMeta = com.example.data.QuranAyahMeta(255, 42, 3, 17, false),
          isArabic = true,
          isDark = false,
          isRecitingThisAyah = false,
          isBookmarked = false,
          isSavedReadingMark = false,
          isSajdahAyah = false,
          activeFontFamily = com.example.ui.theme.UthmaniFontFamily,
          existingNote = "",
          onSaveNote = { savedNote = it },
          onPlayOrPause = {},
          onOpenTafseer = {},
          onSaveReadingMark = {},
          onToggleBookmark = {},
          onOpenSajdahDua = {},
          onCopyAyah = {},
          onShareAyahCard = {},
          onDismiss = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ayah_action_note_toggle_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ayah_action_note_input").performScrollTo().performTextInput("تدبر عظيم")
    composeTestRule.onNodeWithTag("ayah_action_note_save_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals("تدبر عظيم", savedNote)
  }

  @Test
  fun `approaching prayer notification posts and cancels cleanly via NotificationManager`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
    val prayer = com.example.model.PrayerType.FAJR
    val expectedId = (prayer.ordinal * 10) + 1

    com.example.service.PrayerNotificationHelper.showApproachingPrayerNotification(
      context = context,
      prayerType = prayer,
      remainingMinutes = 10,
      isTestPreview = true
    )

    val posted = shadowOf(nm).getNotification(expectedId)
    assertNotNull("Approaching prayer notification must be posted", posted)
    assertTrue("Approaching notification must provide quick actions", posted.actions.size >= 3)

    com.example.service.PrayerNotificationHelper.cancelAlertNotification(
      context = context,
      prayerType = prayer,
      screenType = com.example.model.AlertScreenType.APPROACHING_PRAYER
    )
    val afterCancel = shadowOf(nm).getNotification(expectedId)
    org.junit.Assert.assertNull(afterCancel)
  }

  @Test
  fun `ramadan maghrib muezzin preference and auto resume setting persist and resolve accurately`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val store = SettingsDataStore(context)
    val customMaghrib = com.example.model.SinglePrayerSetting(
      prayerType = com.example.model.PrayerType.MAGHRIB,
      selectedAthanSound = com.example.model.SoundType.ATHAN_MAKKAH
    )

    val defaultRamadan = AppSettings(
      maghribSettings = customMaghrib,
      preserveCustomMuezzinInRamadanMaghrib = false,
      autoResumeQuranAfterAdhan = true
    )
    assertEquals(
      com.example.model.SoundType.ATHAN_EGYPT,
      defaultRamadan.resolveAthanSoundForPrayer(com.example.model.PrayerType.MAGHRIB, isRamadan = true)
    )

    val customPreservedRamadan = defaultRamadan.copy(
      preserveCustomMuezzinInRamadanMaghrib = true,
      autoResumeQuranAfterAdhan = false
    )
    assertEquals(
      com.example.model.SoundType.ATHAN_MAKKAH,
      customPreservedRamadan.resolveAthanSoundForPrayer(com.example.model.PrayerType.MAGHRIB, isRamadan = true)
    )

    store.saveSettings(customPreservedRamadan)
    val reloaded = store.loadSettings()
    assertTrue(reloaded.preserveCustomMuezzinInRamadanMaghrib)
    assertFalse(reloaded.autoResumeQuranAfterAdhan)
  }

  @Test
  fun `quran surah audio manager cycles playback speed and multi pass ayah repeat counts`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.example.audio.QuranSurahAudioManager.setPlaybackSpeed(1.0f, context)
    assertEquals(1.25f, com.example.audio.QuranSurahAudioManager.cyclePlaybackSpeed(context), 0.01f)
    assertEquals(1.5f, com.example.audio.QuranSurahAudioManager.cyclePlaybackSpeed(context), 0.01f)
    assertEquals(0.75f, com.example.audio.QuranSurahAudioManager.cyclePlaybackSpeed(context), 0.01f)
    assertEquals(1.0f, com.example.audio.QuranSurahAudioManager.cyclePlaybackSpeed(context), 0.01f)

    com.example.audio.QuranSurahAudioManager.setAyahRepeatCount(1)
    assertEquals(3, com.example.audio.QuranSurahAudioManager.cycleAyahRepeatCount())
    assertEquals(5, com.example.audio.QuranSurahAudioManager.cycleAyahRepeatCount())
    assertEquals(7, com.example.audio.QuranSurahAudioManager.cycleAyahRepeatCount())
    assertEquals(-1, com.example.audio.QuranSurahAudioManager.cycleAyahRepeatCount())
    assertEquals(1, com.example.audio.QuranSurahAudioManager.cycleAyahRepeatCount())
  }

  @Test
  fun `approaching prayer overlay renders snooze qibla and azkar controls and triggers callbacks`() {
    var qiblaOpened = false
    var azkarOpened = false
    var dismissed = false

    composeTestRule.setContent {
      MaterialTheme {
        com.example.ui.components.PrayerAlertOverlayDialog(
          prayerType = com.example.model.PrayerType.ASR,
          screenType = com.example.model.AlertScreenType.APPROACHING_PRAYER,
          muezzinSound = com.example.model.SoundType.ALERT_PRE_FAJR,
          isArabic = true,
          isAudioPlaying = false,
          useDialogWrapper = false,
          onStopAthan = {},
          onOpenQibla = { qiblaOpened = true },
          onOpenAzkar = { azkarOpened = true },
          onDismiss = { dismissed = true }
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("alert_approaching_snooze_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("alert_open_qibla_button").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    assertTrue(qiblaOpened)
    assertTrue(dismissed)

    composeTestRule.onNodeWithTag("alert_open_azkar_button").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    assertTrue(azkarOpened)
  }

  @Test
  fun `all 5 offline salawat voices have arabic names and valid bundled raw resources`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val salawatSounds = com.example.model.SoundType.getSalawatSounds()
    assertEquals("Expected all 5 bundled Salawat voices", 5, salawatSounds.size)

    val engine = com.example.audio.IslamicAudioEngine.getInstance(context)
    val rawIds = mutableSetOf<Int>()
    for (sound in salawatSounds) {
      assertTrue("Salawat voice ${sound.id} must have Arabic title", sound.titleAr.isNotBlank())
      val rawRes = engine.getRawResourceForSound(sound)
      assertNotNull("Salawat voice ${sound.id} must map to a bundled res/raw MP3", rawRes)
      rawIds.add(rawRes!!)
    }
    assertEquals("All 5 Salawat voices must map to distinct raw MP3 files", 5, rawIds.size)
  }

  @Test
  fun `salawat reminder settings persist rotate across all 5 voices and double frequency on fridays`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val store = SettingsDataStore(context)

    val custom = AppSettings(
      isSalawatReminderEnabled = true,
      salawatIntervalMinutes = 30,
      selectedSalawatSound = com.example.model.SoundType.SALAWAT_AHL_ALBAYT,
      isSalawatVariedVoicesEnabled = true,
      isSalawatFridayIntensiveEnabled = true
    )
    assertEquals(30, custom.getEffectiveSalawatIntervalMinutes(isFriday = false))
    assertEquals(15, custom.getEffectiveSalawatIntervalMinutes(isFriday = true))
    assertEquals(5, custom.copy(salawatIntervalMinutes = 10).getEffectiveSalawatIntervalMinutes(isFriday = true))
    assertEquals(1, custom.copy(salawatIntervalMinutes = 2).getEffectiveSalawatIntervalMinutes(isFriday = true))
    assertEquals(1, custom.copy(salawatIntervalMinutes = 1).getEffectiveSalawatIntervalMinutes(isFriday = true))
    assertEquals(1, custom.copy(salawatIntervalMinutes = 1).getEffectiveSalawatIntervalMinutes(isFriday = false))

    val rotatedVoices = (0 until 5).map { custom.resolveSalawatSound(it) }.toSet()
    assertEquals("Auto-rotation must cover all 5 Salawat voices", 5, rotatedVoices.size)
    assertEquals(
      com.example.model.SoundType.SALAWAT_AHL_ALBAYT,
      custom.copy(isSalawatVariedVoicesEnabled = false).resolveSalawatSound(3)
    )
    assertEquals(
      com.example.model.SoundType.MUTE,
      custom.copy(selectedSalawatSound = com.example.model.SoundType.MUTE).resolveSalawatSound(1)
    )

    store.saveSettings(custom)
    val reloaded = store.loadSettings()
    assertTrue(reloaded.isSalawatReminderEnabled)
    assertEquals(30, reloaded.salawatIntervalMinutes)
    assertEquals(com.example.model.SoundType.SALAWAT_AHL_ALBAYT, reloaded.selectedSalawatSound)
    assertTrue(reloaded.isSalawatVariedVoicesEnabled)
    assertTrue(reloaded.isSalawatFridayIntensiveEnabled)

    // Verify 1-minute and custom manual interval (e.g. 7 minutes) persist accurately
    store.saveSettings(custom.copy(salawatIntervalMinutes = 1))
    assertEquals(1, store.loadSettings().salawatIntervalMinutes)
    store.saveSettings(custom.copy(salawatIntervalMinutes = 7))
    assertEquals(7, store.loadSettings().salawatIntervalMinutes)

    val alarms = com.example.service.SalawatReminderScheduler.collectPendingAlarms(context)
    assertEquals("Enabled Salawat reminder must enqueue 1 pending RTC alarm", 1, alarms.size)
    assertTrue(alarms.first().epochMillis > System.currentTimeMillis())

    store.saveSettings(custom.copy(isSalawatReminderEnabled = false))
    assertTrue(com.example.service.SalawatReminderScheduler.collectPendingAlarms(context).isEmpty())
  }

  @Test
  fun `one minute salawat cooldown allows consecutive alerts after 40s while default 90s blocks`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val now = System.currentTimeMillis()
    DirectBootStorage.getSharedPreferences(context, "omar_notif_burst_guard_prefs").edit()
      .putLong("last_prayer_alert_ms", 0L)
      .putLong("last_secondary_notif_ms", now - 55_000L)
      .commit()

    assertFalse(
      "Default 90s cooldown must suppress secondary alerts 55s apart",
      com.example.service.PrayerNotificationHelper.canPostSecondaryNotification(
        context = context,
        scheduledTimeMs = now,
        maxStaleMs = 120_000L,
        minSecondaryCooldownMs = 90_000L
      )
    )
    assertTrue(
      "Salawat 40s cooldown must allow 1-minute reminders firing 55s apart",
      com.example.service.PrayerNotificationHelper.canPostSecondaryNotification(
        context = context,
        scheduledTimeMs = now,
        maxStaleMs = 120_000L,
        minSecondaryCooldownMs = 40_000L
      )
    )
  }

  @Test
  fun `salawat reminder notification posts with quick tasbih action and stop sound control`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager

    com.example.service.SalawatReminderReceiver.showSalawatNotification(
      context = context,
      isTestPreview = true,
      soundOverride = com.example.model.SoundType.SALAWAT_IBRAHIMIYYAH_FULL
    )

    val posted = shadowOf(nm).getNotification(com.example.service.SalawatReminderReceiver.NOTIFICATION_ID)
    assertNotNull("Salawat reminder notification must be posted", posted)
    assertEquals("Salawat notification must expose 3 quick actions", 3, posted.actions.size)
  }

  @Test
  fun `more menu contains salawat destination and SalawatScreen supports 1m and custom manual intervals`() {
    val salawatDest = com.example.ui.components.destinations.find { it.id == "salawat" }
    assertNotNull("More menu destinations must include salawat card", salawatDest)

    val settingsState = androidx.compose.runtime.mutableStateOf(AppSettings())
    var playedSound: com.example.model.SoundType? = null

    composeTestRule.setContent {
      MaterialTheme {
        com.example.ui.screens.SalawatScreen(
          settings = settingsState.value,
          isAudioPlaying = false,
          currentlyPlayingSound = null,
          onPlaySound = { playedSound = it },
          onStopSound = {},
          onUpdateSettings = { settingsState.value = it },
          onBack = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("salawat_tap_counter_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("salawat_daily_count_text").assertTextContains("1 / 100", substring = true)

    composeTestRule.onNodeWithTag("salawat_lazy_column")
      .performScrollToNode(hasTestTag("salawat_screen_interval_1"))
    composeTestRule.onNodeWithTag("salawat_screen_interval_1").performClick()
    composeTestRule.waitForIdle()
    assertEquals(1, settingsState.value.salawatIntervalMinutes)
    assertTrue(settingsState.value.isSalawatReminderEnabled)

    composeTestRule.onNodeWithTag("salawat_screen_interval_plus").performClick()
    composeTestRule.waitForIdle()
    assertEquals(2, settingsState.value.salawatIntervalMinutes)

    composeTestRule.onNodeWithTag("salawat_screen_custom_interval_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("salawat_custom_minutes_input").performTextReplacement("7")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("salawat_custom_save_btn").performClick()
    composeTestRule.waitForIdle()
    assertEquals(7, settingsState.value.salawatIntervalMinutes)

    composeTestRule.onNodeWithTag("salawat_lazy_column")
      .performScrollToNode(hasTestTag("salawat_screen_play_salawat_ibrahimiyyah_full"))
    composeTestRule.onNodeWithTag("salawat_screen_play_salawat_ibrahimiyyah_full").performClick()
    composeTestRule.waitForIdle()
    assertEquals(com.example.model.SoundType.SALAWAT_IBRAHIMIYYAH_FULL, playedSound)
  }

  @Test
  @Config(qualifiers = "w411dp-h915dp")
  fun `compressed iftar cannon video and extracted audio bundle cleanly and render in alert overlay`() {
    val context = ApplicationProvider.getApplicationContext<Context>()

    val videoBytes = context.resources.openRawResource(R.raw.iftar_cannon_video).use { it.readBytes() }
    val audioBytes = context.resources.openRawResource(R.raw.iftar_cannon).use { it.readBytes() }
    assertTrue("Compressed Iftar cannon video must exist and stay under 1 MB", videoBytes.size in 100_000..1_000_000)
    assertTrue("Extracted Iftar cannon audio must exist and stay compact", audioBytes.size in 30_000..300_000)

    composeTestRule.setContent {
      MaterialTheme {
        com.example.ui.components.PrayerAlertOverlayDialog(
          prayerType = com.example.model.PrayerType.MAGHRIB,
          screenType = com.example.model.AlertScreenType.ATHAN,
          muezzinSound = com.example.model.SoundType.IFTAR_CANNON,
          isArabic = true,
          isAudioPlaying = true,
          useDialogWrapper = false,
          onStopAthan = {},
          onOpenQibla = {},
          onOpenAzkar = {},
          onDismiss = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("iftar_cannon_video_player").assertIsDisplayed()
    composeTestRule.onNodeWithTag("iftar_log_fast_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("alert_sound_attribution_label").assertIsDisplayed()
  }

  @Test
  fun `prayer alarm receiver finishes goAsync pending result strictly once without queued-work crash`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val receiver = com.example.service.PrayerAlarmReceiver()
    val finishedActions = java.util.Collections.synchronizedList(mutableListOf<String>())
    val finishCount = java.util.concurrent.atomic.AtomicInteger(0)

    val actions = listOf(
      com.example.service.PrayerAlarmScheduler.ACTION_DEEP_SLEEP_WATCHDOG,
      com.example.service.PrayerAlarmScheduler.ACTION_SACRED_EVE_REMINDER,
      com.example.service.PrayerAlarmScheduler.ACTION_PRE_IMSAK_REMINDER,
      com.example.service.PrayerAlarmReceiver.ACTION_STOP_ADHAN
    )
    val latch = java.util.concurrent.CountDownLatch(actions.size)
    receiver.onBroadcastFinishedForTesting = { action ->
      finishCount.incrementAndGet()
      finishedActions.add(action)
      latch.countDown()
    }

    actions.forEach { action ->
      receiver.onReceive(context, android.content.Intent(action))
    }
    assertTrue("Async PrayerAlarmReceiver broadcasts must finish promptly", latch.await(15, java.util.concurrent.TimeUnit.SECONDS))
    assertEquals("PendingResult must finish strictly once per action", actions.size, finishCount.get())
    assertEquals(actions, finishedActions)
  }
}

