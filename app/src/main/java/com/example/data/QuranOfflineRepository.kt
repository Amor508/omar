package com.example.data

import android.content.Context
import android.util.JsonReader
import android.util.JsonToken
import com.example.ui.screens.MushafDatabase
import com.example.ui.screens.MushafSurahIndex
import com.example.ui.screens.QuranSurah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.ConcurrentHashMap

data class QuranAyahMeta(
    val ayahNumber: Int,
    val page: Int,
    val juz: Int,
    val hizbQuarter: Int,
    val isSajdah: Boolean = false
)

data class QuranReadingPreferences(
    val fontKey: String = "uthmani",
    val readingTheme: String = "",
    val isContinuousTextMode: Boolean = true,
    val isPageByPageMushafMode: Boolean = false,
    val isAutoScrollEnabled: Boolean = true,
    val keepScreenOnEnabled: Boolean = true,
    val isWaqfHighlightEnabled: Boolean = true,
    val isHifzMaskEnabled: Boolean = false
)

object QuranOfflineRepository {

    private val surahsCache = ConcurrentHashMap<Int, QuranSurah>()
    private val surahAyahMetaCache = ConcurrentHashMap<Int, List<QuranAyahMeta>>()
    private val hizbQuarterStartKeys = ConcurrentHashMap.newKeySet<Pair<Int, Int>>()
    private val pageAyahsCache = ConcurrentHashMap<Int, List<Pair<Int, Int>>>()
    private val pendingPageBuild = HashMap<Int, MutableList<Pair<Int, Int>>>()
    @Volatile
    private var lastSeenHizbQuarter = 0
    @Volatile
    private var isAllLoaded = false
    private val loadMutex = Mutex()

    fun toArabicDigits(number: Int): String {
        val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return number.toString().map { if (it in '0'..'9') arabicDigits[it - '0'] else it }.joinToString("")
    }

    /**
     * Get all 114 Surahs metadata from MushafDatabase
     */
    fun getAllSurahsMeta(): List<MushafSurahIndex> {
        return MushafDatabase.SURAHS
    }

    /**
     * Loads a specific Surah on demand. If cached, returns instantly.
     * Otherwise streams from assets/quran_uthmani.json using low-memory JsonReader.
     */
    suspend fun getSurah(context: Context, surahNumber: Int): QuranSurah? = withContext(Dispatchers.IO) {
        surahsCache[surahNumber]?.let { return@withContext it }

        ensureAllLoaded(context)
        return@withContext surahsCache[surahNumber]
    }

    /**
     * Returns the exact offline ordered list of (surahId, ayahNumber) pairs on a Medina Mushaf page (1..604).
     */
    suspend fun getAyahsForPage(context: Context, pageNumber: Int): List<Pair<Int, Int>> = withContext(Dispatchers.IO) {
        val safePage = pageNumber.coerceIn(1, 604)
        pageAyahsCache[safePage]?.takeIf { it.isNotEmpty() }?.let { return@withContext it }

        ensureAllLoaded(context)
        return@withContext pageAyahsCache[safePage].orEmpty()
    }

    suspend fun getSurahAyahMetas(context: Context, surahNumber: Int): List<QuranAyahMeta> = withContext(Dispatchers.IO) {
        surahAyahMetaCache[surahNumber]?.let { return@withContext it }
        ensureAllLoaded(context)
        return@withContext surahAyahMetaCache[surahNumber].orEmpty()
    }

    fun getCachedSurahAyahMetas(surahNumber: Int): List<QuranAyahMeta> =
        surahAyahMetaCache[surahNumber].orEmpty()

    fun isHizbQuarterStart(surahNumber: Int, ayahNumber: Int): Boolean =
        hizbQuarterStartKeys.contains(surahNumber to ayahNumber)

    fun formatHizbRubLabel(hizbQuarter: Int, isArabic: Boolean): String {
        if (hizbQuarter <= 0) return if (isArabic) "الحزب ١" else "Hizb 1"
        val hizbNum = ((hizbQuarter - 1) / 4) + 1
        val quarterIdx = (hizbQuarter - 1) % 4
        return if (isArabic) {
            val hAr = toArabicDigits(hizbNum)
            when (quarterIdx) {
                0 -> "الحزب $hAr"
                1 -> "ربع الحزب $hAr"
                2 -> "نصف الحزب $hAr"
                else -> "ثلاثة أرباع الحزب $hAr"
            }
        } else {
            when (quarterIdx) {
                0 -> "Hizb $hizbNum"
                1 -> "1/4 Hizb $hizbNum"
                2 -> "1/2 Hizb $hizbNum"
                else -> "3/4 Hizb $hizbNum"
            }
        }
    }

    /**
     * Streams all 114 Surahs from assets/quran_uthmani.json using Android's streaming JsonReader
     * without allocating a multi-megabyte JSONObject DOM tree in memory.
     */
    suspend fun ensureAllLoaded(context: Context) = withContext(Dispatchers.IO) {
        if (isAllLoaded && surahsCache.size >= 114) return@withContext

        loadMutex.withLock {
            if (isAllLoaded && surahsCache.size >= 114) return@withContext
            try {
                context.assets.open("quran_uthmani.json").use { inputStream ->
                    JsonReader(BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8), 16384)).use { reader ->
                        reader.beginObject()
                        while (reader.hasNext()) {
                            when (reader.nextName()) {
                                "data" -> {
                                    reader.beginObject()
                                    while (reader.hasNext()) {
                                        when (reader.nextName()) {
                                            "surahs" -> {
                                                reader.beginArray()
                                                while (reader.hasNext()) {
                                                    parseSurahObject(reader)?.let { surah ->
                                                        surahsCache[surah.id] = surah
                                                    }
                                                }
                                                reader.endArray()
                                            }
                                            else -> reader.skipValue()
                                        }
                                    }
                                    reader.endObject()
                                }
                                else -> reader.skipValue()
                            }
                        }
                        reader.endObject()
                    }
                }
                for ((pg, list) in pendingPageBuild) {
                    pageAyahsCache[pg] = list.toList()
                }
                pendingPageBuild.clear()
                isAllLoaded = true
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun parseSurahObject(reader: JsonReader): QuranSurah? {
        var number = 0
        var nameAr = ""
        var nameEn = ""
        var revType = "Meccan"
        val verses = ArrayList<String>()
        val pendingAyahMetas = ArrayList<QuranAyahMeta>()

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "number" -> number = reader.nextInt()
                "name" -> nameAr = reader.nextString().replace("سُورَةُ", "سورة").trim()
                "englishName" -> nameEn = reader.nextString()
                "revelationType" -> revType = reader.nextString()
                "ayahs" -> {
                    reader.beginArray()
                    while (reader.hasNext()) {
                        reader.beginObject()
                        var verseText = ""
                        var numInSurah = verses.size + 1
                        var pageNum = 0
                        var juzNum = 1
                        var hizbQuarter = 1
                        var isSajdah = false
                        while (reader.hasNext()) {
                            when (reader.nextName()) {
                                "text" -> {
                                    verseText = reader.nextString().replace("\uFEFF", "").trim()
                                }
                                "numberInSurah" -> numInSurah = reader.nextInt()
                                "page" -> pageNum = reader.nextInt()
                                "juz" -> juzNum = reader.nextInt()
                                "hizbQuarter" -> hizbQuarter = reader.nextInt()
                                "sajda" -> {
                                    isSajdah = if (reader.peek() == JsonToken.BOOLEAN) {
                                        reader.nextBoolean()
                                    } else {
                                        reader.skipValue()
                                        true
                                    }
                                }
                                else -> reader.skipValue()
                            }
                        }
                        reader.endObject()
                        if (verseText.isNotEmpty()) {
                            verses.add(verseText)
                            val safePage = pageNum.coerceIn(1, 604)
                            if (pageNum in 1..604 && numInSurah >= 1) {
                                pendingAyahMetas.add(
                                    QuranAyahMeta(
                                        ayahNumber = numInSurah,
                                        page = safePage,
                                        juz = juzNum.coerceIn(1, 30),
                                        hizbQuarter = hizbQuarter.coerceIn(1, 240),
                                        isSajdah = isSajdah
                                    )
                                )
                            }
                        }
                    }
                    reader.endArray()
                }
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        if (number <= 0) return null
        if (pendingAyahMetas.isNotEmpty()) {
            surahAyahMetaCache[number] = pendingAyahMetas.toList()
            for (meta in pendingAyahMetas) {
                pendingPageBuild.getOrPut(meta.page) { ArrayList() }.add(number to meta.ayahNumber)
                if (meta.hizbQuarter != lastSeenHizbQuarter) {
                    lastSeenHizbQuarter = meta.hizbQuarter
                    if (!(number == 1 && meta.ayahNumber == 1)) {
                        hizbQuarterStartKeys.add(number to meta.ayahNumber)
                    }
                }
            }
        }
        val typeAr = if (revType.equals("Medinan", ignoreCase = true)) "مدنية" else "مكية"
        val typeEn = if (revType.equals("Medinan", ignoreCase = true)) "Medinan" else "Meccan"

        return QuranSurah(
            id = number,
            nameAr = nameAr,
            nameEn = nameEn,
            typeAr = typeAr,
            typeEn = typeEn,
            verses = verses
        )
    }

    /**
     * Returns whether a surah has a separate Basmalah header.
     * All surahs except Surah 9 (At-Tawbah) start with Basmalah.
     * In Surah 1 (Al-Fatihah), Basmalah is Ayah 1 itself.
     */
    fun shouldShowBasmalahHeader(surahNumber: Int): Boolean {
        return surahNumber != 9 && surahNumber != 1
    }

    /**
     * Cleans Ayah 1 text if it contains the prepended Basmalah for Surahs 2..114.
     */
    fun cleanFirstAyahText(surahNumber: Int, firstAyahRaw: String): String {
        val sanitized = firstAyahRaw.replace("\uFEFF", "").trim()
        if (surahNumber == 1 || surahNumber == 9) return sanitized

        val basmalahPatterns = listOf(
            "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
            "بِّسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            "بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ"
        )
        var cleaned = sanitized
        for (pat in basmalahPatterns) {
            if (cleaned.startsWith(pat)) {
                cleaned = cleaned.substring(pat.length).trim()
                break
            }
        }
        return cleaned.ifEmpty { sanitized }
    }

    /**
     * Converts standard Unicode Uthmani Quranic marks to the internal glyph encoding used by
     * `madinah_uthmani_hafs.ttf` (KFGQPC HAFS Uthmanic Script v0.18) ONLY when `fontKey == "uthmani"`.
     * Preserves standard Unicode for search, copy, share, bookmarks, and all other Arabic fonts.
     */
    fun formatUthmaniForFont(text: String, fontKey: String = "uthmani"): String {
        val clean = text.replace("\uFEFF", "")
        if (fontKey != "uthmani" || clean.isEmpty()) return clean
        return buildString(clean.length) {
            for (ch in clean) {
                when (ch) {
                    '\u0652' -> append('\u06E1') // Consonant Sukun -> KFGQPC Ras al-Ha Sukun
                    '\u06DF' -> append('\u0652') // Sifr Mustadir -> KFGQPC small hollow circle
                    '\u06EB' -> append('\u06EC') // 12:11 Ishmam stop -> KFGQPC rounded high stop
                    '\u06E3' -> append('\u06DC') // 52:37 Small low Seen -> triggers KFGQPC low-Seen+Fatha ligature
                    else -> append(ch)
                }
            }
        }
    }

    fun clampQuranFontSize(sizeSp: Float): Float = sizeSp.coerceIn(14f, 46f)

    fun formatMedinaVerseMarker(ayahNumber: Int, fontKey: String): String {
        val digits = toArabicDigits(ayahNumber.coerceAtLeast(1))
        return when (fontKey) {
            "uthmani" -> digits // KFGQPC UthmanicHafs1Ver18 OpenType rlig renders Arabic-Indic digits directly inside the Medina rosette
            "amiri_quran" -> "\u06DD$digits"
            else -> "﴿$digits﴾"
        }
    }

    fun formatMedinaVerseMarker(ayahNumber: Int, useEndOfAyahGlyph: Boolean = true): String {
        val digits = toArabicDigits(ayahNumber.coerceAtLeast(1))
        return if (useEndOfAyahGlyph) "\u06DD$digits" else "﴿$digits﴾"
    }

    fun computeMushafLineHeightSp(
        fontSizeSp: Float,
        spacingMultiplier: Float,
        fontKey: String
    ): Float {
        val safeFont = clampQuranFontSize(fontSizeSp)
        val safeSpacing = spacingMultiplier.coerceIn(1.4f, 3.2f)
        val effectiveMultiplier = when (fontKey) {
            "uthmani", "amiri_quran" -> (safeSpacing * 0.78f).coerceAtLeast(1.42f)
            else -> (safeSpacing * 0.90f).coerceAtLeast(1.55f)
        }
        return safeFont * effectiveMultiplier
    }

    private const val PREFS_NAME = "quran_prefs"
    private const val KEY_FONT = "uthmani_screen_font_key"
    private const val KEY_THEME = "uthmani_screen_theme"
    private const val KEY_CONTINUOUS = "uthmani_screen_continuous"
    private const val KEY_PAGED = "uthmani_screen_paged"
    private const val KEY_AUTO_SCROLL = "uthmani_screen_auto_scroll"
    private const val KEY_KEEP_SCREEN_ON = "uthmani_screen_keep_screen_on"
    private const val KEY_WAQF_HIGHLIGHT = "uthmani_screen_waqf_highlight"
    private const val KEY_HIFZ_MASK = "uthmani_screen_hifz_mask"

    private val ALLOWED_FONTS = setOf("uthmani", "amiri_quran", "scheherazade", "noto_naskh", "lateef", "amiri")
    private val ALLOWED_THEMES = setOf("sepia", "cream", "light", "dark")

    fun loadReadingPreferences(context: Context): QuranReadingPreferences {
        val prefs = com.example.util.DirectBootStorage.getSharedPreferences(context, PREFS_NAME)
        val rawFont = prefs.getString(KEY_FONT, "uthmani") ?: "uthmani"
        val rawTheme = prefs.getString(KEY_THEME, "") ?: ""
        return QuranReadingPreferences(
            fontKey = if (rawFont in ALLOWED_FONTS) rawFont else "uthmani",
            readingTheme = if (rawTheme in ALLOWED_THEMES) rawTheme else "",
            isContinuousTextMode = prefs.getBoolean(KEY_CONTINUOUS, true),
            isPageByPageMushafMode = prefs.getBoolean(KEY_PAGED, false),
            isAutoScrollEnabled = prefs.getBoolean(KEY_AUTO_SCROLL, true),
            keepScreenOnEnabled = prefs.getBoolean(KEY_KEEP_SCREEN_ON, true),
            isWaqfHighlightEnabled = prefs.getBoolean(KEY_WAQF_HIGHLIGHT, true),
            isHifzMaskEnabled = prefs.getBoolean(KEY_HIFZ_MASK, false)
        )
    }

    fun saveReadingPreferences(
        context: Context,
        fontKey: String? = null,
        readingTheme: String? = null,
        isContinuousTextMode: Boolean? = null,
        isPageByPageMushafMode: Boolean? = null,
        isAutoScrollEnabled: Boolean? = null,
        keepScreenOnEnabled: Boolean? = null,
        isWaqfHighlightEnabled: Boolean? = null,
        isHifzMaskEnabled: Boolean? = null
    ) {
        val prefs = com.example.util.DirectBootStorage.getSharedPreferences(context, PREFS_NAME)
        val editor = prefs.edit()
        if (fontKey != null && fontKey in ALLOWED_FONTS) editor.putString(KEY_FONT, fontKey)
        if (readingTheme != null && readingTheme in ALLOWED_THEMES) editor.putString(KEY_THEME, readingTheme)
        if (isContinuousTextMode != null) editor.putBoolean(KEY_CONTINUOUS, isContinuousTextMode)
        if (isPageByPageMushafMode != null) editor.putBoolean(KEY_PAGED, isPageByPageMushafMode)
        if (isAutoScrollEnabled != null) editor.putBoolean(KEY_AUTO_SCROLL, isAutoScrollEnabled)
        if (keepScreenOnEnabled != null) editor.putBoolean(KEY_KEEP_SCREEN_ON, keepScreenOnEnabled)
        if (isWaqfHighlightEnabled != null) editor.putBoolean(KEY_WAQF_HIGHLIGHT, isWaqfHighlightEnabled)
        if (isHifzMaskEnabled != null) editor.putBoolean(KEY_HIFZ_MASK, isHifzMaskEnabled)
        editor.apply()
    }

    private val SEARCH_MARKS_REGEX = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640\\uFEFF]")
    private val SEARCH_WHITESPACE_REGEX = Regex("\\s+")

    fun normalizeArabicForSearch(text: String): String {
        if (text.isEmpty()) return ""
        val stripped = text.replace(SEARCH_MARKS_REGEX, "")
        val sb = StringBuilder(stripped.length)
        for (ch in stripped) {
            when (ch) {
                'إ', 'أ', 'آ', 'ٱ' -> sb.append('ا')
                'ى' -> sb.append('ي')
                'ة' -> sb.append('ه')
                'ؤ' -> sb.append('و')
                'ئ' -> sb.append('ي')
                else -> sb.append(ch)
            }
        }
        return sb.toString().replace(SEARCH_WHITESPACE_REGEX, " ").trim().lowercase()
    }

    /**
     * Searches all 114 Surahs / 6,236 Ayahs loaded offline from `assets/quran_uthmani.json`.
     */
    suspend fun searchAllAyahs(
        context: Context,
        query: String,
        limit: Int = 80
    ): List<QuranSearchResult> = withContext(Dispatchers.Default) {
        val normalizedQuery = normalizeArabicForSearch(query)
        val rawTrimmed = query.trim()
        if (normalizedQuery.length < 2 && rawTrimmed.length < 2) return@withContext emptyList()

        ensureAllLoaded(context)
        val results = ArrayList<QuranSearchResult>(minOf(limit, 32))

        for (surahId in 1..114) {
            val surah = surahsCache[surahId] ?: continue
            val meta = MushafDatabase.SURAHS.find { it.id == surahId }
            val cleanSurahNameAr = meta?.nameAr ?: surah.nameAr
            val cleanSurahNameEn = meta?.nameEn ?: surah.nameEn
            val ayahMetas = surahAyahMetaCache[surahId].orEmpty()
            val surahNameMatches = (normalizedQuery.length >= 2 && normalizeArabicForSearch(cleanSurahNameAr).contains(normalizedQuery)) ||
                (rawTrimmed.length >= 2 && cleanSurahNameEn.contains(rawTrimmed, ignoreCase = true))

            surah.verses.forEachIndexed { idx, rawVerse ->
                if (results.size >= limit) return@withContext results
                val ayahNum = idx + 1
                val cleanText = if (idx == 0) cleanFirstAyahText(surahId, rawVerse) else rawVerse.replace("\uFEFF", "").trim()
                val matchesVerse = if (normalizedQuery.length >= 2) {
                    normalizeArabicForSearch(cleanText).contains(normalizedQuery)
                } else {
                    false
                }
                val matchBySurahFirstAyah = surahNameMatches && idx == 0

                if (matchesVerse || matchBySurahFirstAyah) {
                    val pageNum = ayahMetas.getOrNull(idx)?.page ?: (meta?.page ?: 1)
                    results.add(
                        QuranSearchResult(
                            surahNumber = surahId,
                            surahNameAr = cleanSurahNameAr,
                            surahNameEn = cleanSurahNameEn,
                            pageNumber = pageNum,
                            ayahNumber = ayahNum,
                            text = cleanText,
                            matchedSnippet = cleanSurahNameAr
                        )
                    )
                }
            }
        }
        results
    }
}
