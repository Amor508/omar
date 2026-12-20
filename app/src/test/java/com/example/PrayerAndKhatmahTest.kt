package com.example

import com.example.audio.Mp3StreamHeaderInfo
import com.example.audio.QuranMushafAudioManager
import com.example.calculator.PrayerTimeCalculator
import com.example.model.AppSettings
import com.example.model.CalculationMethod
import com.example.model.JuristicMethod
import com.example.model.PrayerType
import com.example.model.QuranRecitersDatabase
import com.example.model.SoundType
import com.example.ui.screens.MushafDatabase
import com.example.ui.screens.MushafJuzData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class PrayerAndKhatmahTest {

    @Test
    fun cairoPrayerScheduleKeepsStrictChronologicalOrder() {
        val settings = AppSettings(
            calculationMethod = CalculationMethod.EGYPT,
            juristicMethod = JuristicMethod.STANDARD
        )
        val schedule = PrayerTimeCalculator.calculatePrayerTimes(
            date = LocalDate.of(2026, 6, 15),
            latitude = 30.0444,
            longitude = 31.2357,
            timeZoneId = "Africa/Cairo",
            settings = settings
        )

        val map = schedule.prayers.associateBy { it.type }
        val fajr = map.getValue(PrayerType.FAJR).time
        val sunrise = map.getValue(PrayerType.SUNRISE).time
        val dhuhr = map.getValue(PrayerType.DHUHR).time
        val asr = map.getValue(PrayerType.ASR).time
        val maghrib = map.getValue(PrayerType.MAGHRIB).time
        val isha = map.getValue(PrayerType.ISHA).time

        assertTrue("Fajr must precede Sunrise", fajr.isBefore(sunrise))
        assertTrue("Sunrise must precede Dhuhr", sunrise.isBefore(dhuhr))
        assertTrue("Dhuhr must precede Asr", dhuhr.isBefore(asr))
        assertTrue("Asr must precede Maghrib", asr.isBefore(maghrib))
        assertTrue("Maghrib must precede Isha", maghrib.isBefore(isha))
    }

    @Test
    fun hanafiAsrOccursLaterThanStandardShafiAsr() {
        val date = LocalDate.of(2026, 4, 10)
        val standard = PrayerTimeCalculator.calculatePrayerTimes(
            date = date,
            latitude = 30.0444,
            longitude = 31.2357,
            timeZoneId = "Africa/Cairo",
            settings = AppSettings(juristicMethod = JuristicMethod.STANDARD)
        ).prayers.first { it.type == PrayerType.ASR }.time

        val hanafi = PrayerTimeCalculator.calculatePrayerTimes(
            date = date,
            latitude = 30.0444,
            longitude = 31.2357,
            timeZoneId = "Africa/Cairo",
            settings = AppSettings(juristicMethod = JuristicMethod.HANAFI)
        ).prayers.first { it.type == PrayerType.ASR }.time

        assertTrue("Hanafi Asr ($hanafi) should be later than Standard Asr ($standard)", hanafi.isAfter(standard))
    }

    @Test
    fun mushafDatabaseCoversAll114SurahsAnd30JuzInValidPageRange() {
        val surahs = MushafDatabase.SURAHS
        assertEquals(114, surahs.size)
        assertEquals(1, surahs.first().id)
        assertEquals(1, surahs.first().page)
        assertEquals(2, surahs[1].id)
        assertEquals(2, surahs[1].page)
        assertEquals(114, surahs.last().id)

        for (i in 1 until surahs.size) {
            assertTrue(
                "Surah ${surahs[i].id} start page should be >= previous surah start page",
                surahs[i].page >= surahs[i - 1].page
            )
            assertTrue(surahs[i].page in 1..604)
        }

        val juzParts = MushafJuzData.PARTS
        assertEquals(30, juzParts.size)
        assertEquals(1, juzParts.first().page)
        for (i in 1 until juzParts.size) {
            assertTrue(juzParts[i].page > juzParts[i - 1].page)
            assertTrue(juzParts[i].page in 1..604)
        }
    }

    @Test
    fun qasrKhatmah3ReciterAndFajrTathweebGuardWorkProperly() {
        val qasrReciter = QuranRecitersDatabase.getReciter("hussary_khatmah3_qasr")
        assertEquals("hussary_khatmah3_qasr", qasrReciter.id)
        assertTrue(qasrReciter.usesSurahStreamForPages)
        assertTrue(qasrReciter.serverBaseUrl.contains("rabieaaa2004_4679469yahoo_001"))
        assertTrue(!qasrReciter.serverBaseUrl.contains("aa002_2022101a"))

        val settings = AppSettings(
            fajrSettings = AppSettings().fajrSettings.copy(selectedAthanSound = SoundType.ATHAN_FAJR),
            dhuhrSettings = AppSettings().dhuhrSettings.copy(selectedAthanSound = SoundType.ATHAN_FAJR)
        )
        assertTrue(settings.resolveAthanSoundForPrayer(PrayerType.FAJR, 10).isFajrOnlyAthan)
        assertTrue(!settings.resolveAthanSoundForPrayer(PrayerType.DHUHR, 10).isFajrOnlyAthan)
    }

    @Test
    fun mp3StreamHeaderByteOffsetMappingIsMonotonicAndBounded() {
        val header = Mp3StreamHeaderInfo(
            totalFileSize = 1_000_000L,
            audioDataStartByte = 1_000L,
            audioPayloadStartByte = 2_000L,
            estimatedDurationMs = 60_000L,
            xingToc = null,
            bitrateBps = 128_000
        )

        val startOffset = header.mapTimeToByteOffset(0L, 60_000L)
        val midOffset = header.mapTimeToByteOffset(30_000L, 60_000L)
        val endOffset = header.mapTimeToByteOffset(60_000L, 60_000L)

        assertEquals(2_000L, startOffset)
        assertTrue(midOffset in 2_001L until 1_000_000L)
        assertEquals(1_000_000L, endOffset)
    }

    @Test
    fun mushafAudioDurationFormattingAndSpeedClampingWork() {
        assertEquals("00:00", QuranMushafAudioManager.formatDuration(-500))
        assertEquals("01:05", QuranMushafAudioManager.formatDuration(65_000))
        assertEquals("10:00", QuranMushafAudioManager.formatDuration(600_000))

        QuranMushafAudioManager.setPlaybackSpeed(1.25f)
        assertEquals(1.25f, QuranMushafAudioManager.playbackSpeed.value, 0.001f)
        QuranMushafAudioManager.setPlaybackSpeed(3.0f)
        assertEquals(1.5f, QuranMushafAudioManager.playbackSpeed.value, 0.001f)
        QuranMushafAudioManager.setPlaybackSpeed(1.0f)
        assertEquals(1.0f, QuranMushafAudioManager.playbackSpeed.value, 0.001f)
    }

    @Test
    fun bookmarkDefaultsAndSurahPageRangeWorkProperly() {
        val verseBookmark = com.example.model.Bookmark(
            id = "b1",
            surahId = 2,
            surahName = "البقرة",
            ayahNumber = 255
        )
        assertTrue(!verseBookmark.isPageBookmark)
        assertEquals(0, verseBookmark.pageNumber)
        assertEquals("", verseBookmark.note)

        val pageBookmark = com.example.model.Bookmark(
            id = "mushaf_page_42",
            surahId = 2,
            surahName = "البقرة",
            ayahNumber = 1,
            pageNumber = 42,
            note = "مراجعة الحفظ",
            isPageBookmark = true
        )
        assertTrue(pageBookmark.isPageBookmark)
        assertEquals(42, pageBookmark.pageNumber)
        assertEquals("مراجعة الحفظ", pageBookmark.note)

        val (baqarahStart, baqarahEnd) = MushafDatabase.getSurahPageRange(2)
        assertEquals(2, baqarahStart)
        assertTrue(baqarahEnd > baqarahStart)
    }

    @Test
    fun directBootStorageMirrorCopiesAllTypesAndPrunesRemovedKeys() {
        val source = InMemorySharedPreferences()
        source.edit()
            .putBoolean("always_on", true)
            .putInt("fajr_offset", -2)
            .putLong("last_sync", 123456789L)
            .putFloat("azan_vol", 0.85f)
            .putString("city_ar", "القاهرة")
            .putStringSet("days", setOf("MON", "THU"))
            .apply()

        val dest = InMemorySharedPreferences()
        dest.edit().putString("stale_key", "old").apply()

        val changed = com.example.util.DirectBootStorage.mirrorSharedPreferences(source, dest)
        assertTrue(changed)
        assertEquals(true, dest.getBoolean("always_on", false))
        assertEquals(-2, dest.getInt("fajr_offset", 0))
        assertEquals(123456789L, dest.getLong("last_sync", 0L))
        assertEquals(0.85f, dest.getFloat("azan_vol", 0f), 0.001f)
        assertEquals("القاهرة", dest.getString("city_ar", ""))
        assertEquals(setOf("MON", "THU"), dest.getStringSet("days", mutableSetOf()))
        assertTrue(!dest.contains("stale_key"))

        // Second identical mirror should be a no-op returning false
        assertTrue(!com.example.util.DirectBootStorage.mirrorSharedPreferences(source, dest))
    }

    @Test
    fun configurableImsakOffsetShiftsImsakRelativeToFajr() {
        val date = LocalDate.of(2026, 3, 5)
        val defaultSchedule = PrayerTimeCalculator.calculatePrayerTimes(
            date = date,
            latitude = 30.0444,
            longitude = 31.2357,
            timeZoneId = "Africa/Cairo",
            settings = AppSettings(imsakMinutesBeforeFajr = 10)
        )
        val customSchedule = PrayerTimeCalculator.calculatePrayerTimes(
            date = date,
            latitude = 30.0444,
            longitude = 31.2357,
            timeZoneId = "Africa/Cairo",
            settings = AppSettings(imsakMinutesBeforeFajr = 18)
        )

        val fajrDefault = defaultSchedule.prayers.first { it.type == PrayerType.FAJR }.time
        val fajrCustom = customSchedule.prayers.first { it.type == PrayerType.FAJR }.time
        assertEquals(fajrDefault, fajrCustom)
        assertEquals(fajrDefault.minusMinutes(10), defaultSchedule.imsakTime)
        assertEquals(fajrCustom.minusMinutes(18), customSchedule.imsakTime)
    }

    @Test
    fun ramadanKhatmahLiveSyncAndZakatFidyahCalculationsAreAccurate() {
        val khatmah = com.example.data.SacredSeasonsExtendedData.calculateRamadanKhatmahProgress(
            currentMushafPage = 302,
            targetKhatmahCount = 1,
            ramadanDayNumber = 14
        )
        assertEquals(302, khatmah.currentMushafPage)
        assertEquals(604, khatmah.totalTargetPages)
        assertEquals(20, khatmah.pagesPerDay)
        assertEquals(4, khatmah.pagesPerPrayer)
        assertEquals(50, khatmah.completionPercent)
        assertEquals(280, khatmah.expectedPageForDay)
        assertEquals(22, khatmah.pagesDeltaFromSchedule)

        val zakatFidyah = com.example.data.SacredSeasonsExtendedData.calculateZakatAndFidyah(
            familyMembers = 5,
            saValuePerPerson = 40.0,
            fidyahDays = 3,
            fidyahPerDay = 35.0
        )
        assertEquals(200.0, zakatFidyah.zakatTotal, 0.001)
        assertEquals(105.0, zakatFidyah.fidyahTotal, 0.001)
        assertEquals(305.0, zakatFidyah.combinedTotal, 0.001)
    }

    @Test
    fun qadaWeeklyScheduleAndEveOfFastingRemindersRespectRules() {
        val plan = com.example.data.SacredSeasonsExtendedData.calculateQadaSchedule(
            remainingDays = 6,
            selectedIsoWeekdays = setOf(1, 4), // Monday & Thursday
            startDate = LocalDate.of(2026, 4, 1),
            hijriOffsetDays = 0
        )
        assertEquals(6, plan.nextFastingDates.size)
        assertEquals(3, plan.weeksNeeded)
        assertTrue(plan.estimatedCompletionDate != null)
        for (d in plan.nextFastingDates) {
            assertTrue(d.dayOfWeek.value in setOf(1, 4))
            val (_, hm, hd) = com.example.data.SacredSeasonsExtendedData.getHijriTripleForDate(d, 0)
            assertTrue("Qada plan must skip Ramadan and forbidden fasting days", hm != 9 && !com.example.data.SacredSeasonsExtendedData.isForbiddenFastingHijri(hm, hd))
        }

        // Verify forbidden fasting days helper (Eid al-Fitr 1/10 & Eid al-Adha + Tashreeq 10..13/12)
        assertTrue(com.example.data.SacredSeasonsExtendedData.isForbiddenFastingHijri(10, 1))
        assertTrue(com.example.data.SacredSeasonsExtendedData.isForbiddenFastingHijri(12, 10))
        assertTrue(com.example.data.SacredSeasonsExtendedData.isForbiddenFastingHijri(12, 13))
        assertTrue(!com.example.data.SacredSeasonsExtendedData.isForbiddenFastingHijri(12, 9))

        // Locate concrete dates in 2026 for Arafah (12/9), Eid al-Adha (12/10), and 27 Ramadan (9/27)
        val datesIn2026 = (0L..364L).map { LocalDate.of(2026, 1, 1).plusDays(it) }
        val arafahDate = datesIn2026.first {
            val (_, m, d) = com.example.data.SacredSeasonsExtendedData.getHijriTripleForDate(it, 0)
            m == 12 && d == 9
        }
        val eidAdhaDate = datesIn2026.first {
            val (_, m, d) = com.example.data.SacredSeasonsExtendedData.getHijriTripleForDate(it, 0)
            m == 12 && d == 10
        }
        val ramadan27Date = datesIn2026.first {
            val (_, m, d) = com.example.data.SacredSeasonsExtendedData.getHijriTripleForDate(it, 0)
            m == 9 && d == 27
        }
        val ramadan29Date = datesIn2026.first {
            val (_, m, d) = com.example.data.SacredSeasonsExtendedData.getHijriTripleForDate(it, 0)
            m == 9 && d == 29
        }

        val settings = AppSettings(
            isFastingEveReminderEnabled = true,
            isSacredMonthsFastingReminderEnabled = true,
            fastingEveSacredAndShawwal = true,
            fastingEveWhiteDays = true,
            fastingEveMonThu = true,
            isQadaPlanReminderEnabled = true,
            qadaPlanWeekdaysCsv = "1,4",
            isZakatFitrReminderEnabled = true
        )

        val arafahAlert = com.example.data.SacredSeasonsExtendedData.resolveUpcomingFastingEveAlert(arafahDate, settings, 0, 0)
        assertEquals("ARAFAH", arafahAlert?.categoryTag)
        assertEquals(true, arafahAlert?.isHighPriority)

        val eidAlert = com.example.data.SacredSeasonsExtendedData.resolveUpcomingFastingEveAlert(eidAdhaDate, settings, 5, 0)
        assertEquals(null, eidAlert)

        val qadrAlert = com.example.data.SacredSeasonsExtendedData.resolveUpcomingFastingEveAlert(ramadan27Date, settings, 0, 0)
        assertEquals("LAYLAT_QADR_ODD", qadrAlert?.categoryTag)

        val zakatAlert = com.example.data.SacredSeasonsExtendedData.resolveUpcomingFastingEveAlert(ramadan29Date, settings, 0, 0)
        assertEquals("ZAKAT_FITR", zakatAlert?.categoryTag)
    }

    @Test
    fun fastingSyncRepositoryUnifiesQadaAndRamadanDaysBidirectionally() {
        val fastingPrefs = InMemorySharedPreferences()
        val seasonalPrefs = InMemorySharedPreferences()

        // 1. Legacy migration: data exists only in fasting_tracker_prefs
        fastingPrefs.edit()
            .putInt("qadaa_ramadan_owed", 7)
            .putInt("qadaa_ramadan_done", 2)
            .apply()
        val migrated = com.example.data.FastingSyncRepository.loadUnifiedQada(fastingPrefs, seasonalPrefs)
        assertEquals(5, migrated.remainingDays)
        assertEquals(2, migrated.completedDays)
        assertEquals(7, migrated.totalOwed)

        // 2. Saving via unified repo updates BOTH stores consistently
        val saved = com.example.data.FastingSyncRepository.saveUnifiedQada(
            fastingPrefs = fastingPrefs,
            seasonalPrefs = seasonalPrefs,
            remainingDays = 4,
            completedDays = 3,
            nowMs = 1_000_000L
        )
        assertEquals(4, saved.remainingDays)
        assertEquals(3, saved.completedDays)
        assertEquals(7, fastingPrefs.getInt("qadaa_ramadan_owed", 0))
        assertEquals(3, fastingPrefs.getInt("qadaa_ramadan_done", 0))
        assertEquals(4, seasonalPrefs.getInt("qada_remaining_days", 0))
        assertEquals(3, seasonalPrefs.getInt("qada_completed_days", 0))

        // 3. Ramadan day fast sync updates both ISO fasted_dates and Ramadan day CSV
        val dayDate = LocalDate.of(2026, 3, 10)
        com.example.data.FastingSyncRepository.syncRamadanDayFast(
            fastingPrefs = fastingPrefs,
            seasonalPrefs = seasonalPrefs,
            hijriYear = 1447,
            ramadanDay = 20,
            gregorianDate = dayDate,
            isFasted = true
        )
        assertTrue(fastingPrefs.getStringSet("fasted_dates", mutableSetOf())!!.contains("2026-03-10"))
        assertEquals("20", seasonalPrefs.getString("fasted_ramadan_days_1447", ""))

        // Toggling off removes from both
        com.example.data.FastingSyncRepository.syncRamadanDayFast(
            fastingPrefs = fastingPrefs,
            seasonalPrefs = seasonalPrefs,
            hijriYear = 1447,
            ramadanDay = 20,
            gregorianDate = dayDate,
            isFasted = false
        )
        assertTrue(!fastingPrefs.getStringSet("fasted_dates", mutableSetOf())!!.contains("2026-03-10"))
        assertEquals("", seasonalPrefs.getString("fasted_ramadan_days_1447", ""))
    }

    @Test
    fun ramadanOasisAdvancedHelpersComputeAccurately() {
        // 1. resolveRamadanStartDate returns exact 1 Ramadan Gregorian date
        val (ramYear, ramStart) = com.example.data.SacredSeasonsExtendedData.resolveRamadanStartDate(
            today = LocalDate.of(2026, 2, 1),
            hijriOffsetDays = 0
        )
        val (checkYear, checkMonth, checkDay) = com.example.data.SacredSeasonsExtendedData.getHijriTripleForDate(ramStart, 0)
        assertEquals(ramYear, checkYear)
        assertEquals(9, checkMonth)
        assertEquals(1, checkDay)

        // Gregorian formatter produces readable Arabic day + month
        assertEquals("18 فبراير", com.example.data.SacredSeasonsExtendedData.formatGregorianDayMonthAr(LocalDate.of(2026, 2, 18)))

        // 2. computeRamadanHarvest computes weighted score & share body
        val fullHarvest = com.example.data.SacredSeasonsExtendedData.computeRamadanHarvest(
            hijriYear = 1447,
            fastedDays = 30,
            taraweehNights = 30,
            tahajjudNights = 10,
            khatmahPercent = 100,
            sadaqahDays = 30,
            qadrCounterCount = 100
        )
        assertEquals(100, fullHarvest.overallScorePercent)
        assertTrue(fullHarvest.shareCardBodyAr.contains("1447"))
        assertTrue(fullHarvest.shareCardBodyAr.contains("100"))

        val partialHarvest = com.example.data.SacredSeasonsExtendedData.computeRamadanHarvest(
            hijriYear = 1447,
            fastedDays = 15,
            taraweehNights = 15,
            tahajjudNights = 0,
            khatmahPercent = 50,
            sadaqahDays = 0,
            qadrCounterCount = 0
        )
        assertEquals(35, partialHarvest.overallScorePercent)

        // 3. resolveUpcomingWhiteDays returns 13, 14, 15 and never returns Ramadan (month 9)
        val whiteBundle = com.example.data.SacredSeasonsExtendedData.resolveUpcomingWhiteDays(
            today = ramStart.plusDays(2), // inside Ramadan
            hijriOffsetDays = 0
        )
        assertEquals(10, whiteBundle.hijriMonth) // skips Ramadan to Shawwal
        assertEquals(listOf(13, 14, 15), whiteBundle.days.map { it.hijriDay })
        whiteBundle.days.forEach { wd ->
            val (_, m, d) = com.example.data.SacredSeasonsExtendedData.getHijriTripleForDate(wd.gregorianDate, 0)
            assertEquals(whiteBundle.hijriMonth, m)
            assertEquals(wd.hijriDay, d)
        }

        // 4. shouldTriggerPreImsakReminder respects toggle, Ramadan, and forbidden Eid days
        val enabledSettings = AppSettings(isPreImsakReminderEnabled = true)
        val disabledSettings = AppSettings(isPreImsakReminderEnabled = false)
        assertTrue(com.example.data.SacredSeasonsExtendedData.shouldTriggerPreImsakReminder(ramStart, enabledSettings, 0, 0))
        assertTrue(!com.example.data.SacredSeasonsExtendedData.shouldTriggerPreImsakReminder(ramStart, disabledSettings, 0, 0))

        val eidAlAdha = (0L..364L).map { LocalDate.of(2026, 1, 1).plusDays(it) }.first {
            val (_, m, d) = com.example.data.SacredSeasonsExtendedData.getHijriTripleForDate(it, 0)
            m == 12 && d == 10
        }
        assertTrue(!com.example.data.SacredSeasonsExtendedData.shouldTriggerPreImsakReminder(eidAlAdha, enabledSettings, 5, 0))

        // 5. computeArafahGoldenWindow tracks before / inside / after Asr->Maghrib
        val asr = java.time.LocalTime.of(15, 30)
        val maghrib = java.time.LocalTime.of(18, 30)
        val beforeWindow = com.example.data.SacredSeasonsExtendedData.computeArafahGoldenWindow(asr, maghrib, java.time.LocalTime.of(14, 0))
        assertTrue(beforeWindow.isBeforeWindow && !beforeWindow.isInsideWindow)
        assertEquals(90L, beforeWindow.minutesRemainingOrUntil)

        val insideWindow = com.example.data.SacredSeasonsExtendedData.computeArafahGoldenWindow(asr, maghrib, java.time.LocalTime.of(17, 0))
        assertTrue(insideWindow.isInsideWindow && !insideWindow.isBeforeWindow)
        assertEquals(90L, insideWindow.minutesRemainingOrUntil)
        assertEquals(0.5f, insideWindow.progressFraction, 0.01f)

        val afterWindow = com.example.data.SacredSeasonsExtendedData.computeArafahGoldenWindow(asr, maghrib, java.time.LocalTime.of(19, 0))
        assertTrue(!afterWindow.isInsideWindow && !afterWindow.isBeforeWindow)
        assertEquals(1.0f, afterWindow.progressFraction, 0.01f)
    }

    @Test
    fun sacredMonthsPosterBundleResolvesAllFourMonthsAndMilestones() {
        val bundle = com.example.data.SacredSeasonsExtendedData.resolveSacredMonthsPosterBundle(
            today = LocalDate.of(2026, 2, 10),
            hijriOffsetDays = 0
        )
        assertEquals(4, bundle.months.size)
        assertEquals(listOf(11, 12, 1, 7), bundle.months.map { it.hijriMonthNumber })
        bundle.months.forEach { m ->
            assertTrue(m.gregorianRangeAr.contains("—"))
            assertTrue(m.keyFastingDaysAr.isNotBlank())
        }
        assertEquals(4, bundle.keyMilestones.size)
        assertTrue(bundle.keyMilestones.any { it.titleAr.contains("عرفة") && it.gregorianDateAr.isNotBlank() })
        assertTrue(bundle.keyMilestones.any { it.titleAr.contains("عاشوراء") && it.gregorianDateAr.isNotBlank() })
    }

    @Test
    fun cityDatabaseCoversEgyptSudanAndGlobalRegionsWithValidTimezones() {
        val all = com.example.data.CityDatabase.CITIES
        assertTrue("Expected comprehensive global city database (200+)", all.size >= 200)

        // Ensure unique LazyColumn keys and valid coordinates + IANA timezones
        val keys = all.map { "${it.countryEn}_${it.nameEn}" }
        assertEquals(all.size, keys.toSet().size)
        all.forEach { city ->
            assertTrue(city.latitude in -90.0..90.0)
            assertTrue(city.longitude in -180.0..180.0)
            java.time.ZoneId.of(city.timeZoneId) // throws if invalid IANA ID
        }

        // Verify Egypt (27 governorates + key cities >= 27) & Sudan (18 states + key cities >= 18)
        assertTrue(com.example.data.CityDatabase.countInRegion(com.example.data.CityRegionFilter.EGYPT) >= 27)
        assertTrue(com.example.data.CityDatabase.countInRegion(com.example.data.CityRegionFilter.SUDAN) >= 18)

        // Verify Arabic hamza-tolerant search works seamlessly
        assertTrue(com.example.data.CityDatabase.searchCities("اسيوط", true).any { it.nameEn == "Asyut" })
        assertTrue(com.example.data.CityDatabase.searchCities("اسوان", true).any { it.nameEn == "Aswan" })
        assertTrue(com.example.data.CityDatabase.searchCities("ام درمان", true).any { it.nameEn == "Omdurman" })
        assertTrue(com.example.data.CityDatabase.searchCities("الابيض", true).any { it.nameEn.contains("El-Obeid") })
        assertTrue(com.example.data.CityDatabase.searchCities("دارفور", true).size >= 5)
        assertTrue(com.example.data.CityDatabase.searchCities("طوكيو", true).any { it.nameEn == "Tokyo" })
        assertTrue(com.example.data.CityDatabase.searchCities("سراييفو", true).any { it.nameEn == "Sarajevo" })
    }

    @Test
    fun freshInstallDefaultsUseSystemNotificationAndDisableTawashihAndQiyam() {
        val defaults = AppSettings()
        assertEquals(false, defaults.isTawashihEnabled)
        assertEquals(false, defaults.isMaghribTawashihEnabled)
        assertEquals(false, defaults.isQiyamNightReminderEnabled)
        assertEquals(false, defaults.smartAthkarSettings.isQiyamEnabled)
        assertEquals(SoundType.SYSTEM_DEFAULT, defaults.generalNotificationSound)
        assertEquals(SoundType.SYSTEM_DEFAULT, defaults.hourlyDhikrSound)
        assertEquals(SoundType.SYSTEM_DEFAULT, defaults.smartAthkarSettings.selectedSound)
        assertEquals(JuristicMethod.STANDARD, defaults.juristicMethod)
        assertEquals(1.0, defaults.juristicMethod.shadowFactor, 0.0001)
        assertTrue(defaults.juristicMethod.titleAr.contains("المذاهب الثلاثة"))
    }

    @Test
    fun ramadanMaghribAlwaysUsesSheikhMuhammadRifatWhileOtherPrayersAndMonthsKeepUserSetting() {
        val customSettings = AppSettings(
            isVariedAthanEnabled = true,
            maghribSettings = AppSettings().maghribSettings.copy(selectedAthanSound = SoundType.ATHAN_MAKKAH)
        )
        // During Ramadan, Maghrib is ALWAYS fixed to Sheikh Muhammad Rifat (ATHAN_EGYPT)
        assertEquals(
            SoundType.ATHAN_EGYPT,
            customSettings.resolveAthanSoundForPrayer(PrayerType.MAGHRIB, daySeed = 42, isRamadan = true)
        )
        // Even when varied athan is disabled and user chose Makkah for Maghrib
        val fixedMakkahSettings = customSettings.copy(isVariedAthanEnabled = false)
        assertEquals(
            SoundType.ATHAN_EGYPT,
            fixedMakkahSettings.resolveAthanSoundForPrayer(PrayerType.MAGHRIB, daySeed = 42, isRamadan = true)
        )
        // Outside Ramadan, Maghrib uses the user's normal setting
        assertEquals(
            SoundType.ATHAN_MAKKAH,
            fixedMakkahSettings.resolveAthanSoundForPrayer(PrayerType.MAGHRIB, daySeed = 42, isRamadan = false)
        )
        // If user explicitly muted Maghrib, respect MUTE
        val mutedMaghrib = fixedMakkahSettings.copy(
            maghribSettings = fixedMakkahSettings.maghribSettings.copy(selectedAthanSound = SoundType.MUTE)
        )
        assertEquals(
            SoundType.MUTE,
            mutedMaghrib.resolveAthanSoundForPrayer(PrayerType.MAGHRIB, daySeed = 42, isRamadan = true)
        )
        // Verify Iftar Cannon sync phrases do NOT contain Eid Takbeerat and match the 10s video cannon duration
        val cannonPhrases = com.example.ui.components.buildAthanPhrasesForSound(
            prayerType = PrayerType.MAGHRIB,
            soundType = SoundType.IFTAR_CANNON,
            screenType = com.example.model.AlertScreenType.ATHAN
        )
        assertEquals(3, cannonPhrases.size)
        assertTrue(cannonPhrases.last().sunnahResponseAr.contains("محمد رفعت"))
        assertTrue(!cannonPhrases.any { it.arabicPhrase.contains("لَا إِلَٰهَ إِلَّا اللَّهُ") })
        assertTrue(com.example.ui.components.getKnownSoundDurationMs(SoundType.IFTAR_CANNON) in 9_500L..11_000L)
    }

    @Test
    fun cardAndPosterShareCaptionsAlwaysIncludeAppDownloadLink() {
        val cardCaption = com.example.util.AppShareHelper.buildCardShareCaption(
            mainText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً",
            source = "سورة البقرة • ٢٠١",
            isArabic = true
        )
        assertTrue(cardCaption.contains("رَبَّنَا آتِنَا"))
        assertTrue(cardCaption.contains("سورة البقرة"))
        assertTrue(cardCaption.contains(com.example.util.AppShareHelper.DEFAULT_DOWNLOAD_URL))

        val posterCaption = com.example.util.AppShareHelper.appendDownloadLinkToCaption(
            caption = "إمساكية شهر رمضان المبارك 1448 هـ",
            isArabic = true
        )
        assertTrue(posterCaption.contains(com.example.util.AppShareHelper.DEFAULT_DOWNLOAD_URL))
        // Appending again should not duplicate the URL
        val deduped = com.example.util.AppShareHelper.appendDownloadLinkToCaption(posterCaption, isArabic = true)
        assertEquals(posterCaption, deduped)
    }

    @Test
    fun hijriCalendarMatches4Rajab1448On20261213AndRoundTrips() {
        val targetDate = LocalDate.of(2026, 12, 13)
        val (hYear, hMonth, hDay) = com.example.calculator.HijriCalendarHelper.getHijriTripleOneBased(targetDate, 0)
        assertEquals(1448, hYear)
        assertEquals(7, hMonth)
        assertEquals(4, hDay)

        // Verify round-trip conversion back to Gregorian matches exactly
        val roundTripped = com.example.calculator.HijriCalendarHelper.toGregorianDate(1448, 7, 4, 0)
        assertEquals(targetDate, roundTripped)

        // Verify +1 / -1 user offset shifts day cleanly
        val (_, _, nextDay) = com.example.calculator.HijriCalendarHelper.getHijriTripleOneBased(targetDate, 1)
        val (_, _, prevDay) = com.example.calculator.HijriCalendarHelper.getHijriTripleOneBased(targetDate, -1)
        assertEquals(5, nextDay)
        assertEquals(3, prevDay)
    }

    @Test
    fun multiSelectPoolsRotateForSinglePrayerAdhanIqamaAndTawashihWhilePreservingGuards() {
        val settings = AppSettings(
            fajrSettings = AppSettings().fajrSettings.copy(
                selectedAthanSound = SoundType.ATHAN_FAJR,
                athanPoolCsv = "${SoundType.ATHAN_FAJR.id},${SoundType.ATHAN_BOKHARI.id},${SoundType.ATHAN_MAKKAH_FAJR.id}"
            ),
            dhuhrSettings = AppSettings().dhuhrSettings.copy(
                selectedAthanSound = SoundType.ATHAN_MAKKAH,
                athanPoolCsv = "${SoundType.ATHAN_MAKKAH.id},${SoundType.ATHAN_MADINAH.id},${SoundType.ATHAN_AQSA.id}",
                selectedIqamaSound = SoundType.IQAMA_FULL,
                iqamaPoolCsv = "${SoundType.IQAMA_FULL.id},${SoundType.IQAMA_AFASY.id},${SoundType.IQAMA_MADINAH.id}"
            ),
            maghribSettings = AppSettings().maghribSettings.copy(
                selectedAthanSound = SoundType.ATHAN_MAKKAH,
                athanPoolCsv = "${SoundType.ATHAN_MAKKAH.id},${SoundType.ATHAN_MADINAH.id}"
            ),
            isVariedTawashihEnabled = true,
            tawashihPoolIds = "${SoundType.TAWASHIH_NAQSHBANDI.id},${SoundType.TAWASHIH_TOBAR.id},${SoundType.TAWASHIH_FASHNI.id}"
        )

        // 1. Single-prayer Dhuhr Adhan rotates across its 3 selected voices
        val dhuhrVoices = (1..9).map { settings.resolveAthanSoundForPrayer(PrayerType.DHUHR, daySeed = it, isRamadan = false) }.toSet()
        assertEquals(setOf(SoundType.ATHAN_MAKKAH, SoundType.ATHAN_MADINAH, SoundType.ATHAN_AQSA), dhuhrVoices)

        // 2. Fajr pool rotates ONLY among Fajr Tathweeb voices
        val fajrVoices = (1..9).map { settings.resolveAthanSoundForPrayer(PrayerType.FAJR, daySeed = it, isRamadan = false) }.toSet()
        assertEquals(setOf(SoundType.ATHAN_FAJR, SoundType.ATHAN_BOKHARI, SoundType.ATHAN_MAKKAH_FAJR), fajrVoices)
        assertTrue(fajrVoices.all { it.isFajrOnlyAthan })

        // 3. Ramadan Maghrib ALWAYS remains fixed to Sheikh Muhammad Rifat even with a multi-sound Maghrib pool
        for (day in 1..6) {
            assertEquals(
                SoundType.ATHAN_EGYPT,
                settings.resolveAthanSoundForPrayer(PrayerType.MAGHRIB, daySeed = day, isRamadan = true)
            )
        }

        // 4. Single-prayer Iqama rotates across its selected Iqama pool
        val iqamaVoices = (1..9).map { settings.resolveIqamaSoundForPrayer(PrayerType.DHUHR, daySeed = it) }.toSet()
        assertEquals(setOf(SoundType.IQAMA_FULL, SoundType.IQAMA_AFASY, SoundType.IQAMA_MADINAH), iqamaVoices)

        // 5. Tawashih rotates across its selected Tawashih pool
        val tawashihVoices = (1..9).map { settings.resolveTawashihSound(daySeed = it, prayerType = PrayerType.FAJR) }.toSet()
        assertEquals(setOf(SoundType.TAWASHIH_NAQSHBANDI, SoundType.TAWASHIH_TOBAR, SoundType.TAWASHIH_FASHNI), tawashihVoices)
    }

    @Test
    fun multiCitySavedListAndFlexibleMonthImsakiyaWithZeroImsak() {
        val baseSettings = AppSettings(
            customCityNameAr = "القاهرة",
            customCityNameEn = "Cairo",
            customLatitude = 30.0444,
            customLongitude = 31.2357,
            customTimeZoneId = "Africa/Cairo"
        )
        // Default Imsak is now at exact Fajr start (0 minutes before Fajr)
        assertEquals(0, baseSettings.imsakMinutesBeforeFajr)

        val makkah = com.example.data.CityDatabase.CITIES.first { it.nameEn == "Makkah" }
        val khartoum = com.example.data.CityDatabase.CITIES.first { it.nameEn == "Khartoum" }

        // Adding saved cities does NOT mutate the user's active home location
        val updated = baseSettings.withAddedSavedCity(makkah).withAddedSavedCity(khartoum)
        assertEquals("القاهرة", updated.customCityNameAr)
        assertEquals(30.0444, updated.customLatitude, 0.0001)
        assertEquals(2, updated.getSavedCities().size)

        // Verify 1-based Hijri month names are exact (no -1 off-by-one shift!)
        assertEquals("محرم", com.example.calculator.HijriCalendarHelper.getHijriMonthNameAr(1))
        assertEquals("رجب", com.example.calculator.HijriCalendarHelper.getHijriMonthNameAr(7))
        assertEquals("شعبان", com.example.calculator.HijriCalendarHelper.getHijriMonthNameAr(8))
        assertEquals("رمضان", com.example.calculator.HijriCalendarHelper.getHijriMonthNameAr(9))
        assertEquals("ذو الحجة", com.example.calculator.HijriCalendarHelper.getHijriMonthNameAr(12))

        // Flexible Hijri month export works for Ramadan (9) AND any other month (e.g., Rajab = 7) for another city
        val makkahSettings = updated.copy(
            customCityNameAr = makkah.nameAr,
            customCityNameEn = makkah.nameEn,
            customLatitude = makkah.latitude,
            customLongitude = makkah.longitude,
            customTimeZoneId = makkah.timeZoneId
        )
        val rajabRows = com.example.data.SacredSeasonsExtendedData.buildHijriMonthImsakiyaRows(
            hijriYear = 1448,
            hijriMonth1Based = 7,
            latitude = makkah.latitude,
            longitude = makkah.longitude,
            timeZoneId = makkah.timeZoneId,
            settings = makkahSettings,
            imsakMinutesOverride = 0,
            countryEn = makkah.countryEn,
            isExternalCity = true
        )
        assertTrue(rajabRows.size in 29..30)
        assertEquals(1, rajabRows.first().dayNumber)
        // Non-Ramadan months MUST NOT include an Imsak column value
        val firstRajabRow = rajabRows.first()
        assertEquals("", firstRajabRow.imsakTimeAr)
        assertTrue(firstRajabRow.fajrTimeAr.isNotBlank())
        assertTrue(firstRajabRow.sunriseTimeAr.isNotBlank())
        assertTrue(firstRajabRow.dhuhrTimeAr.isNotBlank())
        assertTrue(firstRajabRow.asrTimeAr.isNotBlank())
        assertTrue(firstRajabRow.maghribTimeAr.isNotBlank())
        assertTrue(firstRajabRow.ishaTimeAr.isNotBlank())

        // Ramadan (month 9) MUST populate Imsak, and with imsakMinutesOverride = 0 it matches Fajr start
        val ramadanRows = com.example.data.SacredSeasonsExtendedData.buildHijriMonthImsakiyaRows(
            hijriYear = 1448,
            hijriMonth1Based = 9,
            latitude = makkah.latitude,
            longitude = makkah.longitude,
            timeZoneId = makkah.timeZoneId,
            settings = makkahSettings,
            imsakMinutesOverride = 0,
            countryEn = makkah.countryEn,
            isExternalCity = true
        )
        assertTrue(ramadanRows.size in 29..30)
        val firstRamadanRow = ramadanRows.first()
        assertEquals(firstRamadanRow.fajrTimeAr, firstRamadanRow.imsakTimeAr)
    }

    @Test
    fun externalCountryImsakiyaUsesLocalTimezoneAndRegionalMethodAndAllCitiesHaveSaneLocalNoon() {
        // 1. Every city in CityDatabase must compute Dhuhr near local solar noon (10:30..14:30)
        val testDate = LocalDate.of(2026, 3, 15)
        val neutralSettings = AppSettings(
            calculationMethod = CalculationMethod.MWL,
            fajrOffset = 0,
            dhuhrOffset = 0,
            asrOffset = 0,
            maghribOffset = 0,
            ishaOffset = 0
        )
        com.example.data.CityDatabase.CITIES.forEach { city ->
            val resolvedTz = com.example.data.CityDatabase.resolveReliableTimeZoneId(
                city.timeZoneId,
                city.latitude,
                city.longitude
            )
            val sched = PrayerTimeCalculator.calculatePrayerTimes(
                date = testDate,
                latitude = city.latitude,
                longitude = city.longitude,
                timeZoneId = resolvedTz,
                settings = neutralSettings.copy(
                    calculationMethod = com.example.data.CityDatabase.resolveDefaultCalculationMethod(
                        city.countryEn,
                        CalculationMethod.MWL
                    ),
                    customTimeZoneId = resolvedTz
                )
            )
            val dhuhr = sched.prayers.first { it.type == PrayerType.DHUHR }.time
            val dhuhrMinutes = dhuhr.hour * 60 + dhuhr.minute
            assertTrue(
                "City ${city.nameEn} (${city.countryEn}, tz=$resolvedTz) had unexpected Dhuhr=$dhuhr",
                dhuhrMinutes in (10 * 60 + 30)..(14 * 60 + 30)
            )
        }

        // 2. Exporting external countries from a Cairo user with manual Cairo offsets must use the target country's
        // local timezone, target country's default calculation method, and ZERO home manual offsets
        val cairoUserSettings = AppSettings(
            customCityNameAr = "القاهرة",
            customCityNameEn = "Cairo",
            customLatitude = 30.0444,
            customLongitude = 31.2357,
            customTimeZoneId = "Africa/Cairo",
            calculationMethod = CalculationMethod.EGYPT,
            fajrOffset = 20,
            dhuhrOffset = 20,
            asrOffset = 20,
            maghribOffset = 20,
            ishaOffset = 20
        )
        val newYork = com.example.data.CityDatabase.CITIES.first { it.nameEn == "New York" }
        val riyadh = com.example.data.CityDatabase.CITIES.first { it.nameEn == "Riyadh" }

        assertEquals(CalculationMethod.ISNA, com.example.data.CityDatabase.resolveDefaultCalculationMethod(newYork.countryEn, CalculationMethod.EGYPT))
        assertEquals(CalculationMethod.MAKKAH, com.example.data.CityDatabase.resolveDefaultCalculationMethod(riyadh.countryEn, CalculationMethod.EGYPT))

        val nyRows = com.example.data.SacredSeasonsExtendedData.buildHijriMonthImsakiyaRows(
            hijriYear = 1448,
            hijriMonth1Based = 9,
            latitude = newYork.latitude,
            longitude = newYork.longitude,
            timeZoneId = newYork.timeZoneId,
            settings = cairoUserSettings,
            imsakMinutesOverride = 0,
            countryEn = newYork.countryEn,
            isExternalCity = true
        )
        val nyFirst = nyRows.first()
        val ramadanDay1Gregorian = com.example.calculator.HijriCalendarHelper.toGregorianDate(
            hijriYear = 1448,
            hijriMonth1Based = 9,
            hijriDay = 1,
            offsetDays = cairoUserSettings.hijriDateOffset
        )
        val expectedNyDirect = PrayerTimeCalculator.calculatePrayerTimes(
            date = ramadanDay1Gregorian,
            latitude = newYork.latitude,
            longitude = newYork.longitude,
            timeZoneId = newYork.timeZoneId,
            settings = AppSettings(
                calculationMethod = CalculationMethod.ISNA,
                imsakMinutesBeforeFajr = 0,
                fajrOffset = 0,
                dhuhrOffset = 0,
                asrOffset = 0,
                maghribOffset = 0,
                ishaOffset = 0
            )
        )
        val expectedNyDhuhrAr = expectedNyDirect.prayers.first { it.type == PrayerType.DHUHR }.getFormattedTime(false, true)
        val expectedNyFajrAr = expectedNyDirect.prayers.first { it.type == PrayerType.FAJR }.getFormattedTime(false, true)
        assertEquals(expectedNyDhuhrAr, nyFirst.dhuhrTimeAr)
        assertEquals(expectedNyFajrAr, nyFirst.fajrTimeAr)
        assertEquals(expectedNyFajrAr, nyFirst.imsakTimeAr)
    }

    @Test
    fun notificationContextFilterBlocksWrongDayOrTime() {
        val tuesdayDate = LocalDate.of(2026, 12, 15) // Tuesday
        val fridayDate = LocalDate.of(2026, 12, 18) // Friday
        val nightTime = java.time.LocalTime.of(21, 30)
        val morningTime = java.time.LocalTime.of(7, 30)
        val fridayMorningTime = java.time.LocalTime.of(9, 30)

        // Friday virtues must NEVER pass on Tuesday, and MUST pass on Friday daytime
        assertTrue(!com.example.service.NotificationContextFilter.isTextAppropriateForDateTime("فضل يوم الجمعة", "قراءة سورة الكهف", "", tuesdayDate, nightTime))
        assertTrue(!com.example.service.NotificationContextFilter.isTextAppropriateForDateTime("فضل يوم الجمعة", "قراءة سورة الكهف", "", tuesdayDate, morningTime))
        assertTrue(com.example.service.NotificationContextFilter.isTextAppropriateForDateTime("فضل يوم الجمعة", "قراءة سورة الكهف", "", fridayDate, fridayMorningTime))

        // Morning Azkar must NEVER pass at 9:30 PM, and MUST pass at 7:30 AM
        assertTrue(!com.example.service.NotificationContextFilter.isTextAppropriateForDateTime("أذكار الصباح", "أصبحنا وأصبح الملك لله", "", tuesdayDate, nightTime))
        assertTrue(com.example.service.NotificationContextFilter.isTextAppropriateForDateTime("أذكار الصباح", "أصبحنا وأصبح الملك لله", "", tuesdayDate, morningTime))

        // Sleep / Qiyam Azkar must NEVER pass at 9:30 AM, and MUST pass at 9:30 PM
        assertTrue(!com.example.service.NotificationContextFilter.isTextAppropriateForDateTime("أذكار النوم", "قبل أن تغمض عينيك", "", fridayDate, fridayMorningTime))
        assertTrue(com.example.service.NotificationContextFilter.isTextAppropriateForDateTime("أذكار النوم", "قبل أن تغمض عينيك", "", tuesdayDate, nightTime))

        // HourlyDhikrDatabase.getRandomItem on Tuesday night never leaks Friday or Morning items
        for (i in 0 until 40) {
            val item = com.example.data.HourlyDhikrDatabase.getRandomItem(
                date = tuesdayDate,
                time = nightTime
            )
            assertTrue(
                "Unexpected inappropriate item on Tuesday night: ${item.titleAr} - ${item.textAr}",
                com.example.service.NotificationContextFilter.isTextAppropriateForDateTime(
                    title = item.titleAr,
                    text = item.textAr,
                    source = item.sourceAr,
                    date = tuesdayDate,
                    time = nightTime
                )
            )
        }
    }

    @Test
    fun immediatePreAdhanCallPoolRotatesAndExposesSpokenCalls() {
        val calls = SoundType.getImmediatePreAdhanSounds()
        assertTrue(calls.size >= 4)
        assertTrue(calls.contains(SoundType.IMMEDIATE_SALAH_YA_MUSLIMEEN))
        assertTrue(calls.contains(SoundType.IMMEDIATE_ILLA_SALATI))
        assertTrue(calls.all { it.isImmediatePreAdhanCall })
        val vocalCalls = listOf(
            SoundType.IMMEDIATE_SALAH_YA_MUSLIMEEN,
            SoundType.IMMEDIATE_ILLA_SALATI,
            SoundType.IMMEDIATE_AQIM_SALATAK,
            SoundType.IMMEDIATE_HAYYA_DIRECT
        )
        assertTrue(vocalCalls.all { !it.spokenCallAr.isNullOrBlank() })

        val settings = AppSettings(
            isImmediatePreAdhanEnabled = true,
            immediatePreAdhanLeadSeconds = 0,
            immediatePreAdhanSound = SoundType.IMMEDIATE_SALAH_YA_MUSLIMEEN,
            immediatePreAdhanPoolIds = "${SoundType.IMMEDIATE_SALAH_YA_MUSLIMEEN.id},${SoundType.IMMEDIATE_ILLA_SALATI.id},${SoundType.IMMEDIATE_AQIM_SALATAK.id}"
        )
        val rotated = (1..9).map { settings.resolveImmediatePreAdhanSound(PrayerType.ASR, daySeed = it) }.toSet()
        assertEquals(
            setOf(
                SoundType.IMMEDIATE_SALAH_YA_MUSLIMEEN,
                SoundType.IMMEDIATE_ILLA_SALATI,
                SoundType.IMMEDIATE_AQIM_SALATAK
            ),
            rotated
        )
    }

    @Test
    fun noMusicalChimesExistAndImmediatePreAdhanSettingsWorkAccurately() {
        // 1. Assert ZERO musical chimes or bells remain in SoundType
        val forbiddenNames = setOf(
            "CHIME_SOFT_DAWN",
            "CHIME_GENTLE_REMINDER",
            "CHIME_SERENE_MOSQUE",
            "CHIME_RAWDAH_SERENE",
            "CHIME_NATURE_1",
            "CHIME_NATURE_2",
            "IQAMA_CHIME",
            "PRE_PRAYER_ALERT"
        )
        SoundType.entries.forEach { sound ->
            assertTrue("Musical chime ${sound.name} must not exist", sound.name !in forbiddenNames)
            assertTrue("Musical id ${sound.id} must not contain chime", !sound.id.contains("chime", ignoreCase = true))
        }

        // 2. Assert default pre-prayer sounds and all immediate pre-Adhan sounds are authentic human voices
        val defaults = AppSettings()
        assertEquals(SoundType.ALERT_HAYYA_ALAS_SALAH, com.example.model.SinglePrayerSetting(PrayerType.FAJR).selectedReminderSound)
        assertEquals(SoundType.ALERT_PRE_FAJR, defaults.fajrSettings.selectedReminderSound)
        assertTrue(SoundType.getImmediatePreAdhanSounds().size >= 10)
        assertTrue(SoundType.getImmediatePreAdhanSounds().all { it.isImmediatePreAdhanCall && !it.id.contains("chime", ignoreCase = true) })

        // 3. Assert dedicated immediate pre-Adhan settings defaults (direct 0s into Adhan, NOT 1-2m) and per-prayer toggling
        assertEquals(0, defaults.immediatePreAdhanLeadSeconds)
        assertTrue(defaults.isImmediatePreAdhanChainedDirectFor(PrayerType.FAJR))
        assertEquals(0.90f, defaults.immediatePreAdhanVolume, 0.001f)
        assertEquals(true, defaults.immediatePreAdhanVibrate)
        assertEquals(true, defaults.immediatePreAdhanSpeakCall)
        assertEquals(5, defaults.getImmediatePreAdhanEnabledPrayers().size)

        val enabled = defaults.copy(isImmediatePreAdhanEnabled = true)
        assertTrue(enabled.isImmediatePreAdhanEnabledFor(PrayerType.FAJR))
        assertTrue(enabled.isImmediatePreAdhanEnabledFor(PrayerType.MAGHRIB))

        val withoutFajr = enabled.withToggledImmediatePreAdhanPrayer(PrayerType.FAJR)
        assertTrue(!withoutFajr.isImmediatePreAdhanEnabledFor(PrayerType.FAJR))
        assertTrue(withoutFajr.isImmediatePreAdhanEnabledFor(PrayerType.MAGHRIB))

        val backWithFajr = withoutFajr.withToggledImmediatePreAdhanPrayer(PrayerType.FAJR)
        assertTrue(backWithFajr.isImmediatePreAdhanEnabledFor(PrayerType.FAJR))
    }

    @Test
    fun perPrayerImmediatePreAdhanOverridesWorkIndependentlyOfGlobalDefaults() {
        val settings = AppSettings(
            isImmediatePreAdhanEnabled = true,
            immediatePreAdhanLeadSeconds = 0, // direct right before Adhan without 1-2m delay
            immediatePreAdhanSound = SoundType.IMMEDIATE_SALAH_YA_MUSLIMEEN,
            fajrSettings = AppSettings().fajrSettings.copy(
                immediatePreAdhanLeadSecondsOverride = 20,
                immediatePreAdhanPoolOverrideCsv = "${SoundType.IMMEDIATE_ILLA_SALATI.id},${SoundType.IMMEDIATE_AQIM_SALATAK.id}"
            ),
            maghribSettings = AppSettings().maghribSettings.copy(
                immediatePreAdhanLeadSecondsOverride = -1, // follows global default (0 = direct)
                immediatePreAdhanPoolOverrideCsv = ""
            )
        )

        assertEquals(20, settings.getImmediatePreAdhanLeadSecondsFor(PrayerType.FAJR))
        assertTrue(!settings.isImmediatePreAdhanChainedDirectFor(PrayerType.FAJR))
        assertEquals(0, settings.getImmediatePreAdhanLeadSecondsFor(PrayerType.MAGHRIB))
        assertTrue(settings.isImmediatePreAdhanChainedDirectFor(PrayerType.MAGHRIB))
        assertEquals(0, settings.getImmediatePreAdhanLeadSecondsFor(PrayerType.DHUHR))

        val fajrImmediatePool = settings.getImmediatePreAdhanPoolFor(PrayerType.FAJR)
        assertEquals(listOf(SoundType.IMMEDIATE_ILLA_SALATI, SoundType.IMMEDIATE_AQIM_SALATAK), fajrImmediatePool)
        val fajrResolvedSet = (1..8).map { settings.resolveImmediatePreAdhanSound(PrayerType.FAJR, daySeed = it) }.toSet()
        assertEquals(setOf(SoundType.IMMEDIATE_ILLA_SALATI, SoundType.IMMEDIATE_AQIM_SALATAK), fajrResolvedSet)

        // Maghrib falls back to global default voice
        assertEquals(
            SoundType.IMMEDIATE_SALAH_YA_MUSLIMEEN,
            settings.resolveImmediatePreAdhanSound(PrayerType.MAGHRIB, daySeed = 3)
        )
    }

    @Test
    fun hijriGregorianConverterRoundTripsAndDetectsBadgesAccurately() {
        val today = LocalDate.of(2026, 12, 13)
        val gToH = com.example.ui.components.HijriDateConverterEngine.convertGregorianToHijri(
            year = 2026,
            month1Based = 12,
            day = 13,
            hijriOffsetDays = 0,
            today = today
        )
        assertEquals(1448, gToH.hijriYear)
        assertEquals(7, gToH.hijriMonth)
        assertEquals(4, gToH.hijriDay)
        assertTrue(gToH.isSacredMonth) // Rajab is a sacred month
        assertTrue(!gToH.isRamadan)
        assertTrue(!gToH.isWhiteDay)
        assertEquals(0L, gToH.daysDiffFromToday)

        val hToG = com.example.ui.components.HijriDateConverterEngine.convertHijriToGregorian(
            hijriYear = 1448,
            hijriMonth1Based = 7,
            hijriDay = 4,
            hijriOffsetDays = 0,
            today = today
        )
        assertEquals(today, hToG.gregorianDate)

        val whiteDayInRamadan = com.example.ui.components.HijriDateConverterEngine.convertHijriToGregorian(
            hijriYear = 1448,
            hijriMonth1Based = 9,
            hijriDay = 14,
            hijriOffsetDays = 0,
            today = today
        )
        assertTrue(whiteDayInRamadan.isRamadan)
        assertTrue(whiteDayInRamadan.isWhiteDay)
    }

    @Test
    fun inheritanceCalculatorHandlesStandardUmariyyataynAwlRaddAndBlocking() {
        val engine = com.example.calculator.InheritanceCalculatorEngine

        // 1. Standard case: Estate 240,000 | Wife (1/8=30k) + Mother (1/6=40k) + 1 Son + 1 Daughter (remainder 170k split 2:1)
        val standard = engine.calculate(
            com.example.calculator.InheritanceInput(
                estateAmount = 240_000.0,
                deceasedGender = com.example.calculator.DeceasedGender.MALE,
                hasSpouse = true,
                wivesCount = 1,
                hasFather = false,
                hasMother = true,
                sonsCount = 1,
                daughtersCount = 1,
                fullBrothersCount = 2 // blocked by son
            )
        )
        assertTrue(!standard.isAwlApplied)
        assertTrue(!standard.isRaddApplied)
        assertTrue(standard.blockedNotesAr.isNotEmpty())
        assertEquals(240_000.0, standard.shares.sumOf { it.totalAmount }, 0.05)
        assertEquals(30_000.0, standard.shares.first { it.heirTitleEn == "Wife" }.totalAmount, 0.05)
        assertEquals(40_000.0, standard.shares.first { it.heirTitleEn == "Mother" }.totalAmount, 0.05)

        // 2. Umariyyatayn: Husband (1/2) + Mother (1/3 of remainder = 1/6) + Father (remainder = 1/3)
        val umariyyatayn = engine.calculate(
            com.example.calculator.InheritanceInput(
                estateAmount = 60_000.0,
                deceasedGender = com.example.calculator.DeceasedGender.FEMALE,
                hasSpouse = true,
                hasFather = true,
                hasMother = true,
                sonsCount = 0,
                daughtersCount = 0
            )
        )
        assertTrue(umariyyatayn.isUmariyyatayn)
        assertEquals(30_000.0, umariyyatayn.shares.first { it.heirTitleEn == "Husband" }.totalAmount, 0.05)
        assertEquals(10_000.0, umariyyatayn.shares.first { it.heirTitleEn == "Mother" }.totalAmount, 0.05)
        assertEquals(20_000.0, umariyyatayn.shares.first { it.heirTitleEn == "Father" }.totalAmount, 0.05)

        // 3. Awl: Husband (1/2 = 3/6) + 2 Full Sisters (2/3 = 4/6) -> 7/6 scaled to 3/7 and 4/7
        val awl = engine.calculate(
            com.example.calculator.InheritanceInput(
                estateAmount = 70_000.0,
                deceasedGender = com.example.calculator.DeceasedGender.FEMALE,
                hasSpouse = true,
                hasFather = false,
                hasMother = false,
                sonsCount = 0,
                daughtersCount = 0,
                fullSistersCount = 2
            )
        )
        assertTrue(awl.isAwlApplied)
        assertEquals(30_000.0, awl.shares.first { it.heirTitleEn == "Husband" }.totalAmount, 0.05)
        assertEquals(40_000.0, awl.shares.first { it.heirTitleEn.startsWith("Full Sisters") }.totalAmount, 0.05)

        // 4. Radd (no residuary): Mother (1/6) + 1 Daughter (1/2 = 3/6) -> scaled to 1/4 and 3/4
        val radd = engine.calculate(
            com.example.calculator.InheritanceInput(
                estateAmount = 80_000.0,
                deceasedGender = com.example.calculator.DeceasedGender.MALE,
                hasSpouse = false,
                hasFather = false,
                hasMother = true,
                sonsCount = 0,
                daughtersCount = 1
            )
        )
        assertTrue(radd.isRaddApplied)
        assertEquals(20_000.0, radd.shares.first { it.heirTitleEn == "Mother" }.totalAmount, 0.05)
        assertEquals(60_000.0, radd.shares.first { it.heirTitleEn == "Daughter" }.totalAmount, 0.05)
    }

    @Test
    fun hifzSm2ReviewProgressionAndMutashabihatDatabaseWorkAccurately() {
        // 1. SM-2 computeNextReviewState advances on MASTERED, regresses on NEEDS_PRACTICE, resets on RESET
        val (s1, e1) = com.example.util.HifzVoiceAndReviewHelper.computeNextReviewState(
            currentStage = -1,
            currentEase = 2.0f,
            quality = com.example.util.ReviewQuality.MASTERED
        )
        assertEquals(0, s1)
        assertEquals(2.1f, e1, 0.01f)

        val (s2, e2) = com.example.util.HifzVoiceAndReviewHelper.computeNextReviewState(
            currentStage = 2,
            currentEase = 2.2f,
            quality = com.example.util.ReviewQuality.NEEDS_PRACTICE
        )
        assertEquals(1, s2)
        assertTrue(e2 < 2.2f)

        val (sReset, eReset) = com.example.util.HifzVoiceAndReviewHelper.computeNextReviewState(
            currentStage = 4,
            currentEase = 2.0f,
            quality = com.example.util.ReviewQuality.RESET
        )
        assertEquals(0, sReset)
        assertTrue(eReset < 2.0f)

        val day1 = com.example.util.HifzVoiceAndReviewHelper.nextIntervalDays(0, 2.0f)
        val day30 = com.example.util.HifzVoiceAndReviewHelper.nextIntervalDays(4, 2.0f)
        assertEquals(1L, day1)
        assertEquals(30L, day30)

        // 2. MutashabihatDatabase has verified entries for key memorized verses
        val naziat = com.example.util.MutashabihatDatabase.getForAyah(79, 15)
        assertTrue(naziat != null && naziat.tipAr.contains("طه"))
        val sharh = com.example.util.MutashabihatDatabase.getForAyah(94, 5)
        assertTrue(sharh != null && sharh.similarReferenceAr.contains("94") || sharh!!.similarReferenceAr.contains("٩٤"))
        val kursi = com.example.util.MutashabihatDatabase.getForAyah(2, 255)
        assertTrue(kursi != null && kursi.similarReferenceEn.contains("3:2"))
    }

    @Test
    fun backupPrefsCoverDirectBootDiagnosticsAndAutoModesRespectToggles() {
        // 1. BackupRestoreManager covers all DirectBoot files including health diagnostics & deep sleep checklist
        val backedUp = com.example.util.BackupRestoreManager.PREF_FILE_NAMES
        assertEquals(com.example.util.DirectBootStorage.ALL_USER_PREF_FILES, backedUp)
        assertTrue(backedUp.contains("omar_app_settings"))
        assertTrue(backedUp.contains("omar_alert_health_prefs"))
        assertTrue(backedUp.contains("omar_deep_sleep_checklist_prefs"))
        assertTrue(backedUp.contains("omar_alarm_dedup_prefs"))
        assertTrue(backedUp.contains("quran_memorizer_prefs"))

        // 2. Auto Friday & Ramadan defaults are enabled, and Season resolver respects autoRamadanModeEnabled
        val defaults = AppSettings()
        assertTrue(defaults.autoFridayModeEnabled)
        assertTrue(defaults.autoRamadanModeEnabled)

        // With explicit ALWAYS_RAMADAN mode, season is RAMADAN regardless; with OFF, it is NONE
        assertEquals(
            com.example.data.ActiveIslamicSeason.RAMADAN,
            com.example.data.SacredSeasonsDatabase.resolveActiveSeason(
                defaults.copy(seasonalDecorationMode = com.example.model.SeasonalDecorationMode.ALWAYS_RAMADAN)
            )
        )
        assertEquals(
            com.example.data.ActiveIslamicSeason.NONE,
            com.example.data.SacredSeasonsDatabase.resolveActiveSeason(
                defaults.copy(seasonalDecorationMode = com.example.model.SeasonalDecorationMode.OFF)
            )
        )

        // 3. CustomUserAudioHelper.collectReferencedAudioPaths gathers all per-prayer Athan & Immediate audio paths
        val customSettings = defaults.copy(
            fajrSettings = defaults.fajrSettings.copy(
                customAthanAudioPath = "/data/user/0/app/files/user_custom_audio/fajr_adhan.mp3",
                customImmediateAudioPath = "/data/user/0/app/files/user_custom_audio/fajr_imm.mp3"
            ),
            maghribSettings = defaults.maghribSettings.copy(
                customAthanAudioPath = "/data/user/0/app/files/user_custom_audio/maghrib_adhan.mp3"
            )
        )
        val refs = com.example.audio.CustomUserAudioHelper.collectReferencedAudioPaths(customSettings)
        assertEquals(3, refs.size)
        assertTrue(refs.any { it.endsWith("fajr_adhan.mp3") })
        assertTrue(refs.any { it.endsWith("fajr_imm.mp3") })
        assertTrue(refs.any { it.endsWith("maghrib_adhan.mp3") })
    }

    @Test
    fun directBootPrefRegistryHasNoDuplicatesAndCoversOverlaysAndAppPrefs() {
        val allPrefs = com.example.util.DirectBootStorage.ALL_USER_PREF_FILES
        assertEquals(
            "DirectBootStorage.ALL_USER_PREF_FILES must not contain duplicate entries",
            allPrefs.distinct().size,
            allPrefs.size
        )
        assertTrue(allPrefs.contains("omar_overlay_tasbih_prefs"))
        assertTrue(allPrefs.contains("omar_overlay_pos"))
        assertTrue(allPrefs.contains("app_prefs"))
        assertTrue(allPrefs.contains("omar_app_settings"))
        assertTrue(allPrefs.contains("omar_alert_health_prefs"))
        assertTrue(allPrefs.contains("omar_deep_sleep_checklist_prefs"))
        assertTrue(allPrefs.contains("omar_alarm_dedup_prefs"))
        assertTrue(allPrefs.contains("quran_memorizer_prefs"))
    }

    @Test
    fun calculatePrayerIntervalProgressHandlesMidpointWraparoundAndBounds() {
        assertEquals(
            0f,
            com.example.ui.screens.calculatePrayerIntervalProgress(
                emptyList(),
                com.example.model.PrayerTime(com.example.model.PrayerType.FAJR, LocalTime.of(4, 0)),
                LocalTime.of(3, 0)
            ),
            0.0001f
        )

        val prayers = listOf(
            com.example.model.PrayerTime(com.example.model.PrayerType.FAJR, LocalTime.of(4, 0)),
            com.example.model.PrayerTime(com.example.model.PrayerType.SUNRISE, LocalTime.of(5, 30)),
            com.example.model.PrayerTime(com.example.model.PrayerType.DHUHR, LocalTime.of(12, 0)),
            com.example.model.PrayerTime(com.example.model.PrayerType.ASR, LocalTime.of(15, 0)),
            com.example.model.PrayerTime(com.example.model.PrayerType.MAGHRIB, LocalTime.of(18, 0)),
            com.example.model.PrayerTime(com.example.model.PrayerType.ISHA, LocalTime.of(20, 0))
        )

        // Midpoint between Dhuhr (12:00) and Asr (15:00) at 13:30 => 0.5
        val asrMid = com.example.ui.screens.calculatePrayerIntervalProgress(
            prayers,
            prayers[3],
            LocalTime.of(13, 30)
        )
        assertEquals(0.5f, asrMid, 0.01f)

        // Wrap-around across midnight between Isha (20:00) and Fajr (04:00): 8 hours total, 00:00 => 4h elapsed => 0.5
        val fajrMidnight = com.example.ui.screens.calculatePrayerIntervalProgress(
            prayers,
            prayers[0],
            LocalTime.of(0, 0)
        )
        assertEquals(0.5f, fajrMidnight, 0.01f)

        // At target time => capped cleanly inside [0f, 1f]
        val atFajr = com.example.ui.screens.calculatePrayerIntervalProgress(
            prayers,
            prayers[0],
            LocalTime.of(4, 0)
        )
        assertTrue(atFajr in 0f..1f)
    }

    @Test
    fun prayerTypeFridayLabelsAndTimeFormattingWorkAccurately() {
        assertEquals("الجمعة", com.example.model.PrayerType.DHUHR.getDisplayName(isArabic = true, isFriday = true))
        assertEquals("الظهر", com.example.model.PrayerType.DHUHR.getDisplayName(isArabic = true, isFriday = false))
        assertEquals("Jumu'ah", com.example.model.PrayerType.DHUHR.getDisplayName(isArabic = false, isFriday = true))

        val maghrib = com.example.model.PrayerTime(com.example.model.PrayerType.MAGHRIB, LocalTime.of(18, 5))
        assertEquals("18:05", maghrib.getFormattedTime(is24Hour = true, isArabic = true))
        assertEquals("06:05 م", maghrib.getFormattedTime(is24Hour = false, isArabic = true))
        assertEquals("06:05 PM", maghrib.getFormattedTime(is24Hour = false, isArabic = false))
    }

    @Test
    fun dailyDuaTextMatchesExactWordingAndScheduleComputesOnceDaily() {
        assertEquals(
            "نسألك الدعاء لنا بالتوفيق في الوصول إلى ما نسعى إليه، وأن يجعل الله هذا السعي سعياً مباركاً، وأن يجعل الله الخير لنا فيه 🤍.",
            com.example.util.DailyDuaReminderManager.DAILY_DUA_TEXT
        )
        assertTrue(com.example.util.DailyDuaReminderManager.DAILY_DUA_TEXT.endsWith("🤍."))

        val zone = java.time.ZoneId.of("Africa/Cairo")
        val morning = java.time.ZonedDateTime.of(2026, 12, 13, 9, 0, 0, 0, zone)
        val expectedToday11 = java.time.ZonedDateTime.of(2026, 12, 13, 11, 0, 0, 0, zone).toInstant().toEpochMilli()
        val expectedTomorrow11 = java.time.ZonedDateTime.of(2026, 12, 14, 11, 0, 0, 0, zone).toInstant().toEpochMilli()

        assertEquals(
            expectedToday11,
            com.example.util.DailyDuaReminderManager.computeNextDailyNotificationMillis(
                nowEpochMs = morning.toInstant().toEpochMilli(),
                zoneId = zone,
                alreadySentToday = false
            )
        )
        assertEquals(
            expectedTomorrow11,
            com.example.util.DailyDuaReminderManager.computeNextDailyNotificationMillis(
                nowEpochMs = morning.toInstant().toEpochMilli(),
                zoneId = zone,
                alreadySentToday = true
            )
        )

        val afternoon = java.time.ZonedDateTime.of(2026, 12, 13, 14, 0, 0, 0, zone)
        assertEquals(
            expectedTomorrow11,
            com.example.util.DailyDuaReminderManager.computeNextDailyNotificationMillis(
                nowEpochMs = afternoon.toInstant().toEpochMilli(),
                zoneId = zone,
                alreadySentToday = false
            )
        )
    }

    @Test
    fun all25RecitersAreExposedAndHaveValidSurahDownloadMetadata() {
        val reciters = QuranRecitersDatabase.RECITERS
        assertEquals(25, reciters.size)
        assertEquals(25, reciters.map { it.id }.toSet().size)

        val expectedIds = listOf(
            "afasy", "dosari", "qatami", "ajmi", "abbad", "jaber",
            "banna_mojawwad", "mustafa_ismail_mojawwad", "hussary_khatmah3_qasr",
            "shatri", "minshawi_mojawwad", "abdulbasit_mojawwad", "hussary_khatmah2"
        )
        expectedIds.forEach { id ->
            val found = reciters.firstOrNull { it.id == id }
            assertTrue("Expected reciter $id in RECITERS", found != null)
            assertTrue(found!!.nameAr.isNotBlank())
            assertTrue(found.serverBaseUrl.startsWith("https://"))
            assertTrue(found.everyAyahFolder.isNotBlank())
        }
    }

    @Test
    fun medinaUthmaniMarkersAndFontTypographyHelpersWorkAccurately() {
        // KFGQPC madinah_uthmani_hafs.ttf rlig maps bare Arabic-Indic digits directly to composite rosette
        assertEquals(
            "١",
            com.example.data.QuranOfflineRepository.formatMedinaVerseMarker(1, fontKey = "uthmani")
        )
        assertEquals(
            "٢٥٥",
            com.example.data.QuranOfflineRepository.formatMedinaVerseMarker(255, fontKey = "uthmani")
        )
        // Amiri Quran uses U+06DD enclosing mark + digits
        assertEquals(
            "\u06DD٢٥٥",
            com.example.data.QuranOfflineRepository.formatMedinaVerseMarker(255, fontKey = "amiri_quran")
        )
        // General Naskh/Amiri fonts use ornate parentheses
        assertEquals(
            "﴿٢٥٥﴾",
            com.example.data.QuranOfflineRepository.formatMedinaVerseMarker(255, fontKey = "amiri")
        )
        assertEquals(
            "بِسْمِ ٱللَّهِ",
            com.example.data.QuranOfflineRepository.cleanFirstAyahText(1, "\uFEFFبِسْمِ ٱللَّهِ")
        )

        assertEquals(14f, com.example.data.QuranOfflineRepository.clampQuranFontSize(8f), 0.001f)
        assertEquals(46f, com.example.data.QuranOfflineRepository.clampQuranFontSize(64f), 0.001f)
        assertEquals(26f, com.example.data.QuranOfflineRepository.clampQuranFontSize(26f), 0.001f)

        val uthmaniLineHeight = com.example.data.QuranOfflineRepository.computeMushafLineHeightSp(
            fontSizeSp = 24f,
            spacingMultiplier = 1.9f,
            fontKey = "uthmani"
        )
        assertTrue(uthmaniLineHeight >= 24f * 1.42f)
    }

    @Test
    fun formatHizbRubLabelFormatsAllQuarterBoundariesAccurately() {
        assertEquals("الحزب ١", com.example.data.QuranOfflineRepository.formatHizbRubLabel(1, isArabic = true))
        assertEquals("ربع الحزب ١", com.example.data.QuranOfflineRepository.formatHizbRubLabel(2, isArabic = true))
        assertEquals("نصف الحزب ١", com.example.data.QuranOfflineRepository.formatHizbRubLabel(3, isArabic = true))
        assertEquals("ثلاثة أرباع الحزب ١", com.example.data.QuranOfflineRepository.formatHizbRubLabel(4, isArabic = true))
        assertEquals("الحزب ٢", com.example.data.QuranOfflineRepository.formatHizbRubLabel(5, isArabic = true))
        assertEquals("ربع الحزب ٢", com.example.data.QuranOfflineRepository.formatHizbRubLabel(6, isArabic = true))
        assertEquals("نصف الحزب ٢", com.example.data.QuranOfflineRepository.formatHizbRubLabel(7, isArabic = true))
        assertEquals("ثلاثة أرباع الحزب ٢", com.example.data.QuranOfflineRepository.formatHizbRubLabel(8, isArabic = true))

        assertEquals("Hizb 1", com.example.data.QuranOfflineRepository.formatHizbRubLabel(1, isArabic = false))
        assertEquals("1/4 Hizb 1", com.example.data.QuranOfflineRepository.formatHizbRubLabel(2, isArabic = false))
        assertEquals("1/2 Hizb 1", com.example.data.QuranOfflineRepository.formatHizbRubLabel(3, isArabic = false))
        assertEquals("3/4 Hizb 1", com.example.data.QuranOfflineRepository.formatHizbRubLabel(4, isArabic = false))
        assertEquals("Hizb 2", com.example.data.QuranOfflineRepository.formatHizbRubLabel(5, isArabic = false))
    }

    @Test
    fun formatUthmaniForFontEliminatesAllDottedCircleGlyphsAcrossEntireQuran() {
        // Surah Al-Baqarah 2:16 ("أُو۟لَٰٓئِكَ ٱلَّذِينَ ٱشْتَرَوُا۟ ... وَمَا كَانُوا۟ مُهْتَدِينَ")
        val rawBaqarah16 = "أُو\u06DFلَٰٓئِكَ ٱلَّذِينَ ٱش\u0652تَرَوُا\u06DF ٱلضَّلَٰلَةَ بِٱل\u0652هُدَىٰ فَمَا رَبِحَت تِّجَٰرَتُهُم\u0652 وَمَا كَانُوا\u06DF مُه\u0652تَدِينَ"
        val formattedUthmani = com.example.data.QuranOfflineRepository.formatUthmaniForFont(rawBaqarah16, "uthmani")
        assertTrue("No U+06DF allowed in uthmani output", !formattedUthmani.contains('\u06DF'))
        assertTrue("Consonant Sukun mapped to KFGQPC Ras al-Ha U+06E1", formattedUthmani.contains('\u06E1'))
        assertTrue("Sifr Mustadir mapped to KFGQPC hollow zero U+0652", formattedUthmani.contains('\u0652'))
        assertEquals(
            "أُو\u0652لَٰٓئِكَ ٱلَّذِينَ ٱش\u06E1تَرَوُا\u0652 ٱلضَّلَٰلَةَ بِٱل\u06E1هُدَىٰ فَمَا رَبِحَت تِّجَٰرَتُهُم\u06E1 وَمَا كَانُوا\u0652 مُه\u06E1تَدِينَ",
            formattedUthmani
        )

        // Special Mushaf marks: 12:11 (U+06EB -> U+06EC) and 52:37 (U+06E3 -> U+06DC)
        assertEquals(
            "تَأ\u06E1مَ\u06ECنَّا",
            com.example.data.QuranOfflineRepository.formatUthmaniForFont("تَأ\u0652مَ\u06EBنَّا", "uthmani")
        )
        assertEquals(
            "ٱل\u06E1مُص\u06DCَي\u06E1طِرُونَ",
            com.example.data.QuranOfflineRepository.formatUthmaniForFont("ٱل\u0652مُص\u06E3َي\u0652طِرُونَ", "uthmani")
        )

        // Non-uthmani fonts preserve standard Unicode
        assertEquals(
            rawBaqarah16,
            com.example.data.QuranOfflineRepository.formatUthmaniForFont("\uFEFF$rawBaqarah16", "amiri_quran")
        )

        // Scan every single ayah in bundled assets/quran_uthmani.json (6,236 ayahs)
        val assetFile = listOf(
            java.io.File("src/main/assets/quran_uthmani.json"),
            java.io.File("app/src/main/assets/quran_uthmani.json")
        ).first { it.exists() }
        val jsonText = assetFile.readText(Charsets.UTF_8)
        val textRegex = Regex("\"text\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"")
        var checkedAyahs = 0
        for (match in textRegex.findAll(jsonText)) {
            val rawEscaped = match.groupValues[1]
            // Unescape \uXXXX sequences from JSON string
            val sb = StringBuilder(rawEscaped.length)
            var i = 0
            while (i < rawEscaped.length) {
                val c = rawEscaped[i]
                if (c == '\\' && i + 5 < rawEscaped.length && rawEscaped[i + 1] == 'u') {
                    sb.append(rawEscaped.substring(i + 2, i + 6).toInt(16).toChar())
                    i += 6
                } else {
                    sb.append(c)
                    i++
                }
            }
            val formatted = com.example.data.QuranOfflineRepository.formatUthmaniForFont(sb.toString(), "uthmani")
            assertTrue("U+06DF dotted circle found at ayah #$checkedAyahs", !formatted.contains('\u06DF'))
            assertTrue("U+06E3 dotted circle found at ayah #$checkedAyahs", !formatted.contains('\u06E3'))
            assertTrue("U+06EB dotted circle found at ayah #$checkedAyahs", !formatted.contains('\u06EB'))
            assertTrue("U+FEFF found at ayah #$checkedAyahs", !formatted.contains('\uFEFF'))
            checkedAyahs++
        }
        assertEquals(6236, checkedAyahs)
    }

    @Test
    fun normalizeArabicForSearch_stripsTashkeelWaqfAndUnifiesLetters() {
        assertEquals(
            "اوليك علي هدي",
            com.example.data.QuranOfflineRepository.normalizeArabicForSearch("أُو۟لَـٰٓئِكَ عَلَىٰ هُدًى ۖ")
                .let {
                    // Verify normalization aligns both vocalized and plain spellings
                    assertEquals(
                        it,
                        com.example.data.QuranOfflineRepository.normalizeArabicForSearch("اوليك على هدى")
                    )
                    it
                }
        )
        assertEquals(
            "بسم الله الرحمن الرحيم",
            com.example.data.QuranOfflineRepository.normalizeArabicForSearch("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ")
        )
        assertEquals(
            "الحمد لله رب العلمين",
            com.example.data.QuranOfflineRepository.normalizeArabicForSearch("ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ")
        )
    }

    private class InMemorySharedPreferences : android.content.SharedPreferences {
        private val data = linkedMapOf<String, Any?>()

        override fun getAll(): MutableMap<String, *> = HashMap(data)
        override fun getString(key: String?, defValue: String?): String? = data[key] as? String ?: defValue
        @Suppress("UNCHECKED_CAST")
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
            (data[key] as? Set<String>)?.toMutableSet() ?: defValues
        override fun getInt(key: String?, defValue: Int): Int = data[key] as? Int ?: defValue
        override fun getLong(key: String?, defValue: Long): Long = data[key] as? Long ?: defValue
        override fun getFloat(key: String?, defValue: Float): Float = data[key] as? Float ?: defValue
        override fun getBoolean(key: String?, defValue: Boolean): Boolean = data[key] as? Boolean ?: defValue
        override fun contains(key: String?): Boolean = data.containsKey(key)
        override fun registerOnSharedPreferenceChangeListener(listener: android.content.SharedPreferences.OnSharedPreferenceChangeListener?) {}
        override fun unregisterOnSharedPreferenceChangeListener(listener: android.content.SharedPreferences.OnSharedPreferenceChangeListener?) {}

        override fun edit(): android.content.SharedPreferences.Editor = object : android.content.SharedPreferences.Editor {
            private val pending = linkedMapOf<String, Any?>()
            private var clearAll = false

            override fun putString(key: String?, value: String?) = apply { if (key != null) pending[key] = value }
            override fun putStringSet(key: String?, values: MutableSet<String>?) = apply { if (key != null) pending[key] = values?.toSet() }
            override fun putInt(key: String?, value: Int) = apply { if (key != null) pending[key] = value }
            override fun putLong(key: String?, value: Long) = apply { if (key != null) pending[key] = value }
            override fun putFloat(key: String?, value: Float) = apply { if (key != null) pending[key] = value }
            override fun putBoolean(key: String?, value: Boolean) = apply { if (key != null) pending[key] = value }
            override fun remove(key: String?) = apply { if (key != null) pending[key] = REMOVE_SENTINEL }
            override fun clear() = apply { clearAll = true }
            override fun commit(): Boolean { apply(); return true }
            override fun apply() {
                if (clearAll) data.clear()
                for ((k, v) in pending) {
                    if (v === REMOVE_SENTINEL) data.remove(k) else data[k] = v
                }
            }
        }

        companion object {
            private val REMOVE_SENTINEL = Any()
        }
    }
}
