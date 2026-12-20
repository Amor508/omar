package com.example.data

import android.content.Context
import com.example.model.Bookmark
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class LastReadRecord(
    val surahId: Int,
    val surahName: String,
    val ayahNumber: Int,
    val ayahText: String = "",
    val timestampMillis: Long = System.currentTimeMillis(),
    val pageNumber: Int = 1
)

class BookmarkRepository(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("quran_bookmarks", Context.MODE_PRIVATE)
    private val quranPrefs = appContext.getSharedPreferences("quran_prefs", Context.MODE_PRIVATE)
    private val mushafPrefs = appContext.getSharedPreferences("mushaf_prefs", Context.MODE_PRIVATE)

    private val _bookmarks = MutableStateFlow<List<Bookmark>>(emptyList())
    val bookmarks = _bookmarks.asStateFlow()

    private val _lastReadPosition = MutableStateFlow<LastReadRecord?>(null)
    val lastReadPosition = _lastReadPosition.asStateFlow()

    private val _lastMushafPage = MutableStateFlow(1)
    val lastMushafPage = _lastMushafPage.asStateFlow()

    private val _ribbonRedPage = MutableStateFlow(1)
    val ribbonRedPage = _ribbonRedPage.asStateFlow()

    private val _ribbonGreenPage = MutableStateFlow(0)
    val ribbonGreenPage = _ribbonGreenPage.asStateFlow()

    private val _ribbonGoldPage = MutableStateFlow(0)
    val ribbonGoldPage = _ribbonGoldPage.asStateFlow()

    init {
        loadBookmarks()
        loadMushafPagesAndRibbons()
        loadLastReadPosition()
    }

    private fun loadMushafPagesAndRibbons() {
        val fromBookmarks = prefs.getInt("saved_mushaf_page", 0)
        val fromQuran = quranPrefs.getInt("saved_mushaf_page", 0)
        val fromMushaf = mushafPrefs.getInt("saved_mushaf_page", 0)

        val resolvedPage = when {
            fromBookmarks in 1..604 -> fromBookmarks
            fromQuran in 1..604 -> fromQuran
            fromMushaf in 1..604 -> fromMushaf
            else -> 1
        }
        _lastMushafPage.value = resolvedPage

        // Ensure all preference stores are in sync
        if (resolvedPage in 1..604) {
            prefs.edit().putInt("saved_mushaf_page", resolvedPage).apply()
            quranPrefs.edit().putInt("saved_mushaf_page", resolvedPage).apply()
            mushafPrefs.edit().putInt("saved_mushaf_page", resolvedPage).apply()
        }

        val red = prefs.getInt("ribbon_red_page", quranPrefs.getInt("ribbon_red_page", resolvedPage)).coerceIn(1, 604)
        val green = prefs.getInt("ribbon_green_page", 0).coerceIn(0, 604)
        val gold = prefs.getInt("ribbon_gold_page", 0).coerceIn(0, 604)

        _ribbonRedPage.value = red
        _ribbonGreenPage.value = green
        _ribbonGoldPage.value = gold
    }

    private fun loadLastReadPosition() {
        val sId = prefs.getInt("last_read_surah_id", -1)
        if (sId != -1) {
            val sName = prefs.getString("last_read_surah_name", "") ?: ""
            val aNum = prefs.getInt("last_read_ayah_number", 1)
            val aText = prefs.getString("last_read_ayah_text", "") ?: ""
            val ts = prefs.getLong("last_read_timestamp", 0L)
            val pg = prefs.getInt("last_read_page_number", _lastMushafPage.value).coerceIn(1, 604)
            _lastReadPosition.value = LastReadRecord(sId, sName, aNum, aText, ts, pg)
        }
    }

    fun saveLastReadPosition(
        surahId: Int,
        surahName: String,
        ayahNumber: Int,
        ayahText: String = "",
        pageNumber: Int? = null,
        syncKhatmah: Boolean = false
    ) {
        val resolvedPage = (pageNumber ?: _lastMushafPage.value).coerceIn(1, 604)
        val record = LastReadRecord(
            surahId = surahId,
            surahName = surahName,
            ayahNumber = ayahNumber,
            ayahText = ayahText,
            timestampMillis = System.currentTimeMillis(),
            pageNumber = resolvedPage
        )
        _lastReadPosition.value = record
        prefs.edit()
            .putInt("last_read_surah_id", surahId)
            .putString("last_read_surah_name", surahName)
            .putInt("last_read_ayah_number", ayahNumber)
            .putString("last_read_ayah_text", ayahText)
            .putLong("last_read_timestamp", record.timestampMillis)
            .putInt("last_read_page_number", resolvedPage)
            .apply()

        if (pageNumber != null && pageNumber in 1..604) {
            _lastMushafPage.value = pageNumber
            prefs.edit().putInt("saved_mushaf_page", pageNumber).apply()
            quranPrefs.edit().putInt("saved_mushaf_page", pageNumber).apply()
            mushafPrefs.edit().putInt("saved_mushaf_page", pageNumber).apply()
            if (syncKhatmah) {
                syncKhatmahProgressForPage(pageNumber)
            }
        }
    }

    fun saveMushafPagePosition(
        pageNumber: Int,
        surahId: Int? = null,
        surahName: String? = null,
        ayahNumber: Int? = null,
        syncKhatmah: Boolean = true
    ) {
        val safePage = pageNumber.coerceIn(1, 604)
        _lastMushafPage.value = safePage

        prefs.edit().putInt("saved_mushaf_page", safePage).apply()
        quranPrefs.edit().putInt("saved_mushaf_page", safePage).apply()
        mushafPrefs.edit().putInt("saved_mushaf_page", safePage).apply()

        if (syncKhatmah) {
            syncKhatmahProgressForPage(safePage)
        }

        if (surahId != null && surahName != null) {
            val currentRecord = _lastReadPosition.value
            val resolvedAyah = when {
                ayahNumber != null -> ayahNumber
                currentRecord != null && currentRecord.surahId == surahId -> currentRecord.ayahNumber
                else -> 1
            }
            val resolvedText = if (currentRecord != null && currentRecord.surahId == surahId) {
                currentRecord.ayahText
            } else {
                "صفحة $safePage من المصحف الشريف"
            }
            val updated = LastReadRecord(
                surahId = surahId,
                surahName = surahName,
                ayahNumber = resolvedAyah,
                ayahText = resolvedText,
                timestampMillis = System.currentTimeMillis(),
                pageNumber = safePage
            )
            _lastReadPosition.value = updated
            prefs.edit()
                .putInt("last_read_surah_id", surahId)
                .putString("last_read_surah_name", surahName)
                .putInt("last_read_ayah_number", resolvedAyah)
                .putString("last_read_ayah_text", resolvedText)
                .putLong("last_read_timestamp", updated.timestampMillis)
                .putInt("last_read_page_number", safePage)
                .apply()
        }
    }

    fun saveRibbonPage(ribbonType: String, pageNumber: Int) {
        val safePage = pageNumber.coerceIn(1, 604)
        when (ribbonType) {
            "red" -> {
                _ribbonRedPage.value = safePage
                prefs.edit().putInt("ribbon_red_page", safePage).apply()
                quranPrefs.edit().putInt("ribbon_red_page", safePage).apply()
            }
            "green" -> {
                _ribbonGreenPage.value = safePage
                prefs.edit().putInt("ribbon_green_page", safePage).apply()
                quranPrefs.edit().putInt("ribbon_green_page", safePage).apply()
            }
            "gold" -> {
                _ribbonGoldPage.value = safePage
                prefs.edit().putInt("ribbon_gold_page", safePage).apply()
                quranPrefs.edit().putInt("ribbon_gold_page", safePage).apply()
            }
        }
    }

    fun clearRibbonPage(ribbonType: String) {
        when (ribbonType) {
            "red" -> {
                _ribbonRedPage.value = 1
                prefs.edit().putInt("ribbon_red_page", 1).apply()
                quranPrefs.edit().putInt("ribbon_red_page", 1).apply()
            }
            "green" -> {
                _ribbonGreenPage.value = 0
                prefs.edit().putInt("ribbon_green_page", 0).apply()
                quranPrefs.edit().putInt("ribbon_green_page", 0).apply()
            }
            "gold" -> {
                _ribbonGoldPage.value = 0
                prefs.edit().putInt("ribbon_gold_page", 0).apply()
                quranPrefs.edit().putInt("ribbon_gold_page", 0).apply()
            }
        }
    }

    private fun syncKhatmahProgressForPage(safePage: Int) {
        try {
            val kPrefs = com.example.util.DirectBootStorage.getSharedPreferences(appContext, "khatmah_prefs")
            val autoSyncEnabled = kPrefs.getBoolean("auto_sync_mushaf", true)
            if (autoSyncEnabled) {
                val todayKey = resolveTodayDateKey()
                val savedDate = kPrefs.getString("daily_sync_date", "")
                val prevPage = kPrefs.getInt("current_page", 1)
                val dailyStart = if (savedDate == todayKey) {
                    kPrefs.getInt("daily_start_page", prevPage)
                } else {
                    prevPage
                }
                val targetDays = kPrefs.getInt("target_days", 30).coerceAtLeast(1)
                val pagesPerDay = (604 / targetDays).coerceAtLeast(1)
                val pagesReadToday = (safePage - dailyStart + 1).coerceAtLeast(0)
                val existingMaxRead = if (savedDate == todayKey) kPrefs.getInt("pages_read_today", 0) else 0
                val updatedReadToday = maxOf(existingMaxRead, pagesReadToday)

                val editor = kPrefs.edit()
                    .putInt("current_page", safePage)
                    .putString("daily_sync_date", todayKey)
                    .putInt("daily_start_page", dailyStart)
                    .putInt("pages_read_today", updatedReadToday)
                    .putLong("last_auto_sync_ms", System.currentTimeMillis())

                if (updatedReadToday >= pagesPerDay) {
                    val lastStreakDate = kPrefs.getString("last_streak_date", "")
                    if (lastStreakDate != todayKey) {
                        val currentStreak = kPrefs.getInt("streak_days", 0)
                        editor.putInt("streak_days", currentStreak + 1)
                        editor.putString("last_streak_date", todayKey)
                    }
                    com.example.util.DirectBootStorage.getSharedPreferences(appContext, "worship_tracker_prefs")
                        .edit()
                        .putBoolean("${todayKey}_quran", true)
                        .apply()
                }
                editor.apply()

                com.example.util.DirectBootStorage.getSharedPreferences(appContext, "omar_khatmah").edit()
                    .putInt("current_page", safePage)
                    .apply()

                try {
                    com.example.widget.OmarWidgetUpdater.updateQuranKhatmahWidgets(appContext)
                } catch (_: Throwable) {}
            }
        } catch (_: Throwable) {}
    }

    private fun resolveTodayDateKey(): String {
        val tzId = try {
            SettingsDataStore(appContext).loadSettings().customTimeZoneId
        } catch (_: Throwable) {
            ""
        }
        val zoneId = try {
            if (tzId.isNotBlank()) java.time.ZoneId.of(tzId) else java.time.ZoneId.systemDefault()
        } catch (_: Throwable) {
            java.time.ZoneId.systemDefault()
        }
        return java.time.LocalDate.now(zoneId).format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)
    }

    fun getSavedMushafPage(): Int {
        loadMushafPagesAndRibbons()
        return _lastMushafPage.value
    }

    fun getLastReadPosition(): LastReadRecord? {
        loadLastReadPosition()
        return _lastReadPosition.value
    }

    private fun loadBookmarks() {
        val jsonStr = prefs.getString("bookmarks_list", "[]") ?: "[]"
        try {
            val arr = JSONArray(jsonStr)
            val list = mutableListOf<Bookmark>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    Bookmark(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        userId = obj.optString("userId", ""),
                        surahId = obj.optInt("surahId", 1),
                        surahName = obj.optString("surahName", ""),
                        ayahNumber = obj.optInt("ayahNumber", 1),
                        ayahText = obj.optString("ayahText", null),
                        createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
                        pageNumber = obj.optInt("pageNumber", 0),
                        note = obj.optString("note", ""),
                        isPageBookmark = obj.optBoolean("isPageBookmark", false)
                    )
                )
            }
            _bookmarks.value = list
        } catch (e: Exception) {
            e.printStackTrace()
            _bookmarks.value = emptyList()
        }
    }

    private fun saveBookmarks(list: List<Bookmark>) {
        _bookmarks.value = list
        try {
            val arr = JSONArray()
            for (item in list) {
                val obj = JSONObject()
                obj.put("id", item.id)
                obj.put("userId", item.userId)
                obj.put("surahId", item.surahId)
                obj.put("surahName", item.surahName)
                obj.put("ayahNumber", item.ayahNumber)
                obj.put("ayahText", item.ayahText ?: "")
                obj.put("createdAtMillis", item.createdAtMillis)
                obj.put("pageNumber", item.pageNumber)
                obj.put("note", item.note)
                obj.put("isPageBookmark", item.isPageBookmark)
                arr.put(obj)
            }
            prefs.edit().putString("bookmarks_list", arr.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun observeBookmarks(): Flow<List<Bookmark>> = _bookmarks

    fun isBookmarked(surahId: Int, ayahNumber: Int): Boolean {
        return _bookmarks.value.any { !it.isPageBookmark && it.surahId == surahId && it.ayahNumber == ayahNumber }
    }

    fun isPageBookmarked(pageNumber: Int): Boolean {
        val safePage = pageNumber.coerceIn(1, 604)
        return _bookmarks.value.any { it.isPageBookmark && it.pageNumber == safePage }
    }

    fun toggleBookmark(
        surahId: Int,
        surahName: String,
        ayahNumber: Int,
        ayahText: String,
        pageNumber: Int = 0
    ): Boolean {
        val current = _bookmarks.value.toMutableList()
        val existingIndex = current.indexOfFirst { !it.isPageBookmark && it.surahId == surahId && it.ayahNumber == ayahNumber }
        return if (existingIndex >= 0) {
            current.removeAt(existingIndex)
            saveBookmarks(current)
            false // removed
        } else {
            val newBookmark = Bookmark(
                id = UUID.randomUUID().toString(),
                surahId = surahId,
                surahName = surahName,
                ayahNumber = ayahNumber,
                ayahText = ayahText,
                createdAtMillis = System.currentTimeMillis(),
                pageNumber = pageNumber.coerceIn(0, 604),
                isPageBookmark = false
            )
            current.add(0, newBookmark) // prepend most recent
            saveBookmarks(current)
            true // added
        }
    }

    fun getAyahNote(surahId: Int, ayahNumber: Int): String {
        return _bookmarks.value.firstOrNull {
            !it.isPageBookmark && it.surahId == surahId && it.ayahNumber == ayahNumber
        }?.note.orEmpty()
    }

    fun saveAyahNote(
        surahId: Int,
        surahName: String,
        ayahNumber: Int,
        ayahText: String,
        pageNumber: Int = 0,
        note: String
    ) {
        val cleanNote = note.trim()
        val current = _bookmarks.value.toMutableList()
        val existingIdx = current.indexOfFirst {
            !it.isPageBookmark && it.surahId == surahId && it.ayahNumber == ayahNumber
        }
        if (existingIdx >= 0) {
            val existing = current[existingIdx]
            current[existingIdx] = existing.copy(
                note = cleanNote,
                ayahText = existing.ayahText?.takeIf { it.isNotBlank() } ?: ayahText,
                pageNumber = if (pageNumber in 1..604) pageNumber else existing.pageNumber
            )
            saveBookmarks(current)
        } else if (cleanNote.isNotBlank()) {
            current.add(
                0,
                Bookmark(
                    id = UUID.randomUUID().toString(),
                    surahId = surahId,
                    surahName = surahName,
                    ayahNumber = ayahNumber,
                    ayahText = ayahText,
                    createdAtMillis = System.currentTimeMillis(),
                    pageNumber = pageNumber.coerceIn(0, 604),
                    note = cleanNote,
                    isPageBookmark = false
                )
            )
            saveBookmarks(current)
        }
    }

    fun savePageBookmark(
        pageNumber: Int,
        surahId: Int,
        surahName: String,
        note: String = ""
    ) {
        val safePage = pageNumber.coerceIn(1, 604)
        val cleanNote = note.trim()
        val current = _bookmarks.value.toMutableList()
        current.removeAll { it.isPageBookmark && it.pageNumber == safePage }
        current.add(
            0,
            Bookmark(
                id = "mushaf_page_$safePage",
                surahId = surahId,
                surahName = surahName,
                ayahNumber = 1,
                ayahText = cleanNote.ifBlank { null },
                createdAtMillis = System.currentTimeMillis(),
                pageNumber = safePage,
                note = cleanNote,
                isPageBookmark = true
            )
        )
        saveBookmarks(current)
    }

    fun removePageBookmark(pageNumber: Int) {
        val safePage = pageNumber.coerceIn(1, 604)
        val current = _bookmarks.value.filterNot { it.isPageBookmark && it.pageNumber == safePage }
        saveBookmarks(current)
    }

    suspend fun addBookmark(bookmark: Bookmark) {
        val current = _bookmarks.value.toMutableList()
        current.removeAll { it.isPageBookmark == bookmark.isPageBookmark && it.surahId == bookmark.surahId && it.ayahNumber == bookmark.ayahNumber && it.pageNumber == bookmark.pageNumber }
        current.add(0, bookmark)
        saveBookmarks(current)
    }

    suspend fun deleteBookmark(bookmarkId: String) {
        val current = _bookmarks.value.filter { it.id != bookmarkId }
        saveBookmarks(current)
    }

    companion object {
        @Volatile
        private var instance: BookmarkRepository? = null

        fun getInstance(context: Context): BookmarkRepository {
            return instance ?: synchronized(this) {
                instance ?: BookmarkRepository(context).also { instance = it }
            }
        }
    }
}
