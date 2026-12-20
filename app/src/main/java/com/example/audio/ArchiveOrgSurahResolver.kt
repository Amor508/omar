package com.example.audio

import android.content.Context
import com.example.model.QuranReciter
import com.example.ui.screens.MushafDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

data class ResolvedArchiveCandidate(
    val url: String,
    val isCbr: Boolean = false,
    val isOriginal: Boolean = true,
    val lengthMs: Long = 0L,
    val sizeBytes: Long = 0L
)

/**
 * Resolves exact MP3 file URLs and format/duration metadata for Internet Archive Quran items
 * (where files may be named `001.mp3`, `001 - الفاتحة.mp3`, `الفاتحة.mp3`, etc.) by reading
 * and caching the public `_files.xml` and `/metadata/<item>/files` JSON index.
 *
 * Prefers CBR MP3 streams over VBR MP3 derivatives when available so HTTP Range seeking is
 * byte-linear and accurate to the start of every Mushaf page.
 */
object ArchiveOrgSurahResolver {

    private const val PREFS_NAME = "archive_surah_resolver_v9"
    private const val PREFS_LEGACY_V8 = "archive_surah_resolver_v8"
    private const val KEY_QASR_MIGRATED_V9 = "migrated_qasr_sawt_cairo_v9"
    private const val MIN_COMPLETE_QURAN_SURAHS = 80
    private const val FAILED_COOLDOWN_MS = 60_000L

    // Strictly verified Sawt Al-Qahira Qasr al-Munfasil (2 harakat) Al-Husary items only — authentic durations across all 114 surahs
    private val QASR_VERIFIED_ITEMS = listOf(
        "rabieaaa2004_4679469yahoo_001",
        "UploadWay2sona_20160507_1629"
    )

    private val itemMapCache = ConcurrentHashMap<String, Map<Int, List<ResolvedArchiveCandidate>>>()
    private val failedItemsCooldown = ConcurrentHashMap<String, Long>()
    @Volatile
    private var hasCheckedQasrMigration = false
    private val bitrateNoiseRegex = Regex("(?i)\\b\\d{2,3}\\s*k(?:bps?)?\\b|\\bvbr\\b|\\bmp3\\b")
    private val leadingNumberRegex = Regex("^\\s*0*([1-9][0-9]{0,2})(?:\\D|$)")
    private val standaloneThreeDigitRegex = Regex("(?:^|\\D)(0[0-9]{2}|10[0-9]|11[0-4])(?:\\D|$)")
    private val xmlFileBlockRegex = Regex(
        "<file\\b([^>]*name=\"([^\"]+?\\.mp3)\"[^>]*)>(.*?)</file>",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val xmlFormatRegex = Regex("<format>([^<]+)</format>", setOf(RegexOption.IGNORE_CASE))
    private val xmlLengthRegex = Regex("<length>([^<]+)</length>", setOf(RegexOption.IGNORE_CASE))
    private val xmlSizeRegex = Regex("<size>([^<]+)</size>", setOf(RegexOption.IGNORE_CASE))
    private val diacriticsRegex = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")

    fun ensureCacheMigrated(context: Context) {
        if (hasCheckedQasrMigration) return
        synchronized(this) {
            if (hasCheckedQasrMigration) return
            try {
                val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                val alreadyMigrated = prefs.getBoolean(KEY_QASR_MIGRATED_V9, false)
                if (!alreadyMigrated) {
                    val dirsToClear = listOf(
                        File(context.filesDir, "quran_surahs/hussary_khatmah3_qasr"),
                        File(context.filesDir, "quran_offline_surahs/hussary_khatmah3_qasr"),
                        File(context.filesDir, "quran_offline/hussary_khatmah3_qasr_stream")
                    )
                    for (dir in dirsToClear) {
                        if (dir.exists()) {
                            dir.listFiles()?.forEach { runCatching { it.deleteRecursively() } }
                        }
                    }
                    listOf(
                        "archive_surah_resolver",
                        "archive_surah_resolver_v2",
                        "archive_surah_resolver_v3",
                        "archive_surah_resolver_v4",
                        "archive_surah_resolver_v5",
                        "archive_surah_resolver_v6",
                        "archive_surah_resolver_v7",
                        PREFS_LEGACY_V8,
                        "mushaf_page_ayahs_cache"
                    ).forEach { oldPref ->
                        runCatching {
                            context.getSharedPreferences(oldPref, Context.MODE_PRIVATE).edit().clear().apply()
                        }
                    }
                    runCatching {
                        val calPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "quran_page_start_calibration_v3")
                        val keysToRemove = calPrefs.all.keys.filter { it.startsWith("hussary_khatmah3_qasr") }
                        if (keysToRemove.isNotEmpty()) {
                            val ed = calPrefs.edit()
                            keysToRemove.forEach { ed.remove(it) }
                            ed.apply()
                        }
                    }
                    runCatching { QasrAyahAcousticAligner.clearAllCaches(context) }
                    itemMapCache.clear()
                    failedItemsCooldown.clear()
                }
                if (!prefs.getBoolean(KEY_QASR_MIGRATED_V9, false)) {
                    prefs.edit().putBoolean(KEY_QASR_MIGRATED_V9, true).apply()
                }
            } catch (_: Throwable) {}
            hasCheckedQasrMigration = true
        }
    }

    @androidx.annotation.VisibleForTesting
    internal fun resetMigrationCheckForTesting() {
        hasCheckedQasrMigration = false
    }

    private fun parseLengthToMs(raw: String?): Long {
        if (raw.isNullOrBlank()) return 0L
        val trimmed = raw.trim()
        // Decimal seconds format e.g. "7142.35"
        trimmed.toDoubleOrNull()?.let { secs ->
            if (secs > 0.5) return (secs * 1000.0).toLong()
        }
        // "HH:MM:SS" or "MM:SS" format
        if (trimmed.contains(':')) {
            val parts = trimmed.split(':').mapNotNull { it.trim().toDoubleOrNull() }
            return when (parts.size) {
                2 -> ((parts[0] * 60.0 + parts[1]) * 1000.0).toLong()
                3 -> ((parts[0] * 3600.0 + parts[1] * 60.0 + parts[2]) * 1000.0).toLong()
                else -> 0L
            }.coerceAtLeast(0L)
        }
        return 0L
    }

    private fun isFormatCbr(format: String?, fileName: String, itemId: String = ""): Boolean {
        if (itemId == "rabieaaa2004_4679469yahoo_001" || itemId == "UploadWay2sona_20160507_1629") {
            return true
        }
        val f = format.orEmpty().lowercase(Locale.US)
        if (f.contains("vbr")) return false
        if (f.contains("kbps") || f.contains("cbr")) return true
        val n = fileName.lowercase(Locale.US)
        if (n.contains("vbr")) return false
        return n.contains("64kb") || n.contains("128kb") || n.contains("32kb") || n.contains("96kb")
    }

    private fun rankCandidates(list: List<ResolvedArchiveCandidate>): List<ResolvedArchiveCandidate> {
        return list
            .distinctBy { it.url }
            .sortedWith(
                compareByDescending<ResolvedArchiveCandidate> { it.isCbr && it.isOriginal }
                    .thenByDescending { it.isCbr }
                    .thenByDescending { it.isOriginal }
                    .thenByDescending { it.lengthMs > 0L }
            )
    }

    private fun normalizeArabic(text: String): String {
        return diacriticsRegex.replace(text, "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
            .replace('ى', 'ي')
            .replace('ة', 'ه')
            .replace("ء", "")
            .replace("سوره ", "")
            .replace("سورة ", "")
            .replace(Regex("[_\\-.,()\\[\\]]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private val normalizedSurahsByLongestName: List<Pair<Int, String>> by lazy {
        MushafDatabase.SURAHS
            .map { it.id to normalizeArabic(it.nameAr) }
            .sortedByDescending { it.second.length }
    }

    private fun normalizeEnglish(text: String): String {
        return text.lowercase(Locale.US)
            .replace("surah", "")
            .replace("surat", "")
            .replace(Regex("[^a-z0-9]+"), "")
            .trim()
    }

    private val normalizedSurahsEn: List<Pair<Int, String>> by lazy {
        MushafDatabase.SURAHS
            .map {
                it.id to normalizeEnglish(
                    it.nameEn
                        .removePrefix("Al-")
                        .removePrefix("Ar-")
                        .removePrefix("As-")
                        .removePrefix("Ash-")
                        .removePrefix("At-")
                        .removePrefix("Ad-")
                        .removePrefix("Adh-")
                        .removePrefix("An-")
                        .removePrefix("Az-")
                )
            }
            .filter { it.second.length >= 3 }
            .sortedByDescending { it.second.length }
    }

    private fun extractItemId(serverBaseUrl: String): String? {
        val marker = "archive.org/download/"
        val idx = serverBaseUrl.indexOf(marker)
        if (idx == -1) return null
        val tail = serverBaseUrl.substring(idx + marker.length).trim('/')
        return tail.substringBefore('/').takeIf { it.isNotBlank() }
    }

    private fun encodeArchiveFilePath(fileName: String): String {
        return fileName.trimStart('/').split('/').joinToString("/") { segment ->
            URLEncoder.encode(segment, "UTF-8").replace("+", "%20")
        }
    }

    private fun matchSurahIdFromFilename(rawFilePath: String): Int? {
        val fileName = rawFilePath.substringAfterLast('/')
        val stem = fileName.substringBeforeLast('.')
        val cleanedStem = bitrateNoiseRegex.replace(stem, " ").trim()

        val leadMatch = leadingNumberRegex.find(cleanedStem)
        if (leadMatch != null) {
            val num = leadMatch.groupValues[1].toIntOrNull()
            if (num != null && num in 1..114) return num
        }

        val normAr = normalizeArabic(cleanedStem)
        if (normAr.isNotEmpty()) {
            for ((id, sName) in normalizedSurahsByLongestName) {
                if (sName.length <= 2) {
                    val words = normAr.split(' ')
                    if (words.any { it == sName }) return id
                } else if (normAr.contains(sName)) {
                    return id
                }
            }
        }

        val threeMatch = standaloneThreeDigitRegex.find(cleanedStem)
        if (threeMatch != null) {
            val num = threeMatch.groupValues[1].toIntOrNull()
            if (num != null && num in 1..114) return num
        }

        val normEn = normalizeEnglish(cleanedStem)
        if (normEn.length >= 3) {
            for ((id, enName) in normalizedSurahsEn) {
                if (normEn.contains(enName)) return id
            }
        }

        return null
    }

    private fun loadPersistedMap(context: Context, itemId: String): Map<Int, List<ResolvedArchiveCandidate>>? {
        return try {
            val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString("map_$itemId", null) ?: return null
            val json = JSONObject(raw)
            val result = HashMap<Int, List<ResolvedArchiveCandidate>>()
            val keys = json.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val sId = k.toIntOrNull() ?: continue
                val arr = json.optJSONArray(k) ?: continue
                val items = ArrayList<ResolvedArchiveCandidate>(arr.length())
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val u = obj.optString("u", "")
                    if (u.startsWith("http")) {
                        items.add(
                            ResolvedArchiveCandidate(
                                url = u,
                                isCbr = obj.optBoolean("c", false),
                                isOriginal = obj.optBoolean("o", true),
                                lengthMs = obj.optLong("l", 0L),
                                sizeBytes = obj.optLong("s", 0L)
                            )
                        )
                    }
                }
                if (sId in 1..114 && items.isNotEmpty()) {
                    result[sId] = rankCandidates(items)
                }
            }
            if (result.size >= MIN_COMPLETE_QURAN_SURAHS) result else null
        } catch (_: Throwable) {
            null
        }
    }

    private fun persistMap(context: Context, itemId: String, map: Map<Int, List<ResolvedArchiveCandidate>>) {
        try {
            if (map.size < MIN_COMPLETE_QURAN_SURAHS) return
            val json = JSONObject()
            for ((k, items) in map) {
                val arr = JSONArray()
                items.forEach { cand ->
                    arr.put(
                        JSONObject().apply {
                            put("u", cand.url)
                            put("c", cand.isCbr)
                            put("o", cand.isOriginal)
                            put("l", cand.lengthMs)
                            put("s", cand.sizeBytes)
                        }
                    )
                }
                json.put(k.toString(), arr)
            }
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString("map_$itemId", json.toString())
                .apply()
        } catch (_: Throwable) {}
    }

    private fun parseFilesFromXml(itemId: String, xmlBody: String): Map<Int, List<ResolvedArchiveCandidate>> {
        val grouped = HashMap<Int, MutableList<ResolvedArchiveCandidate>>()
        for (match in xmlFileBlockRegex.findAll(xmlBody)) {
            val attrs = match.groupValues[1]
            val encodedName = match.groupValues[2]
            val innerBody = match.groupValues[3]
            val decodedName = encodedName
                .replace("&amp;", "&")
                .replace("&apos;", "'")
                .replace("&quot;", "\"")
            val surahId = matchSurahIdFromFilename(decodedName) ?: continue
            val fullUrl = "https://archive.org/download/$itemId/${encodeArchiveFilePath(decodedName)}"
            val isOriginal = attrs.contains("source=\"original\"", ignoreCase = true)
            val format = xmlFormatRegex.find(innerBody)?.groupValues?.getOrNull(1)
            val lengthMs = parseLengthToMs(xmlLengthRegex.find(innerBody)?.groupValues?.getOrNull(1))
            val sizeBytes = xmlSizeRegex.find(innerBody)?.groupValues?.getOrNull(1)?.trim()?.toLongOrNull() ?: 0L
            val isCbr = isFormatCbr(format, decodedName, itemId)
            grouped.getOrPut(surahId) { mutableListOf() }.add(
                ResolvedArchiveCandidate(
                    url = fullUrl,
                    isCbr = isCbr,
                    isOriginal = isOriginal,
                    lengthMs = lengthMs,
                    sizeBytes = sizeBytes
                )
            )
        }
        val resolved = HashMap<Int, List<ResolvedArchiveCandidate>>()
        for ((sId, list) in grouped) {
            if (list.isNotEmpty()) {
                resolved[sId] = rankCandidates(list)
            }
        }
        return resolved
    }

    private suspend fun getItemSurahCandidateMap(
        context: Context,
        itemId: String
    ): Map<Int, List<ResolvedArchiveCandidate>> = withContext(Dispatchers.IO) {
        itemMapCache[itemId]?.takeIf { it.size >= MIN_COMPLETE_QURAN_SURAHS }?.let { return@withContext it }

        loadPersistedMap(context, itemId)?.let { cached ->
            itemMapCache[itemId] = cached
            return@withContext cached
        }

        val failedAt = failedItemsCooldown[itemId]
        if (failedAt != null && (System.currentTimeMillis() - failedAt) < FAILED_COOLDOWN_MS) {
            return@withContext emptyMap()
        }

        val resolved = HashMap<Int, List<ResolvedArchiveCandidate>>()

        // 1. Prefer lightweight Archive `_files.xml` first (faster than `/metadata/<item>/files`)
        var xmlConn: HttpURLConnection? = null
        try {
            val xmlUrl = URL("https://archive.org/download/$itemId/${itemId}_files.xml")
            xmlConn = (xmlUrl.openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 4000
                readTimeout = 6500
                setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)")
            }
            xmlConn.connect()
            if (xmlConn.responseCode in 200..299) {
                val xmlBody = xmlConn.inputStream.bufferedReader().use { it.readText() }
                val xmlParsed = parseFilesFromXml(itemId, xmlBody)
                if (xmlParsed.isNotEmpty()) {
                    resolved.putAll(xmlParsed)
                }
            }
        } catch (_: Exception) {
        } finally {
            try { xmlConn?.disconnect() } catch (_: Throwable) {}
        }

        // 2. Fallback to `/metadata/<item>/files` JSON only if XML was missing or incomplete
        if (resolved.size < MIN_COMPLETE_QURAN_SURAHS) {
            var conn: HttpURLConnection? = null
            try {
                val apiUrl = URL("https://archive.org/metadata/$itemId/files")
                conn = (apiUrl.openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = true
                    connectTimeout = 4500
                    readTimeout = 7500
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)")
                }
                conn.connect()
                if (conn.responseCode in 200..299) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val root = JSONObject(body)
                    val filesArr = root.optJSONArray("result")
                    if (filesArr != null) {
                        val grouped = HashMap<Int, MutableList<ResolvedArchiveCandidate>>()
                        for (i in 0 until filesArr.length()) {
                            val obj = filesArr.optJSONObject(i) ?: continue
                            val name = obj.optString("name", "")
                            if (!name.endsWith(".mp3", ignoreCase = true)) continue
                            val surahId = matchSurahIdFromFilename(name) ?: continue
                            val source = obj.optString("source", "")
                            val format = obj.optString("format", "")
                            val lengthMs = parseLengthToMs(obj.optString("length", ""))
                            val sizeBytes = obj.optString("size", "").trim().toLongOrNull() ?: obj.optLong("size", 0L)
                            val fullUrl = "https://archive.org/download/$itemId/${encodeArchiveFilePath(name)}"
                            grouped.getOrPut(surahId) { mutableListOf() }.add(
                                ResolvedArchiveCandidate(
                                    url = fullUrl,
                                    isCbr = isFormatCbr(format, name, itemId),
                                    isOriginal = source.equals("original", ignoreCase = true),
                                    lengthMs = lengthMs,
                                    sizeBytes = sizeBytes
                                )
                            )
                        }
                        val jsonResolved = HashMap<Int, List<ResolvedArchiveCandidate>>()
                        for ((sId, list) in grouped) {
                            if (list.isNotEmpty()) {
                                jsonResolved[sId] = rankCandidates(list)
                            }
                        }
                        if (jsonResolved.size > resolved.size) {
                            resolved.clear()
                            resolved.putAll(jsonResolved)
                        }
                    }
                }
            } catch (_: Exception) {
            } finally {
                try { conn?.disconnect() } catch (_: Throwable) {}
            }
        }

        if (resolved.size >= MIN_COMPLETE_QURAN_SURAHS) {
            failedItemsCooldown.remove(itemId)
            itemMapCache[itemId] = resolved
            persistMap(context, itemId, resolved)
            resolved
        } else {
            failedItemsCooldown[itemId] = System.currentTimeMillis()
            emptyMap()
        }
    }

    suspend fun warmUpQasrCatalog(context: Context) = withContext(Dispatchers.IO) {
        ensureCacheMigrated(context)
        coroutineScope {
            QASR_VERIFIED_ITEMS.map { itemId ->
                async { runCatching { getItemSurahCandidateMap(context, itemId) } }
            }.awaitAll()
        }
    }

    suspend fun resolveSurahCandidatesWithMeta(
        context: Context,
        reciter: QuranReciter,
        surahId: Int
    ): List<ResolvedArchiveCandidate> = withContext(Dispatchers.IO) {
        ensureCacheMigrated(context)

        val padded = String.format(Locale.US, "%03d", surahId.coerceIn(1, 114))
        val collected = mutableListOf<ResolvedArchiveCandidate>()

        if (reciter.id == "hussary_khatmah3_qasr") {
            val primaryItem = extractItemId(reciter.serverBaseUrl)
            val orderedItems = (listOfNotNull(primaryItem) + QASR_VERIFIED_ITEMS).distinct()
            val resolvedMaps = coroutineScope {
                orderedItems.map { itemId ->
                    async { getItemSurahCandidateMap(context, itemId) }
                }.awaitAll()
            }
            for (urlMap in resolvedMaps) {
                val items = urlMap[surahId].orEmpty()
                if (items.isNotEmpty()) {
                    collected.addAll(items)
                }
            }
            if (collected.isEmpty()) {
                orderedItems.forEach { itemId ->
                    collected.add(
                        ResolvedArchiveCandidate(
                            url = "https://archive.org/download/$itemId/$padded.mp3",
                            isCbr = true,
                            isOriginal = true,
                            lengthMs = 0L
                        )
                    )
                }
            }
            // Prefer CBR/Xing candidates across verified Sawt Al-Qahira Qasr items first
            return@withContext rankCandidates(collected)
        } else {
            val primaryItem = extractItemId(reciter.serverBaseUrl)
            if (primaryItem != null) {
                val primaryMap = getItemSurahCandidateMap(context, primaryItem)
                val primaryItems = primaryMap[surahId].orEmpty()
                collected.addAll(primaryItems)
                if (primaryMap.isEmpty()) {
                    collected.add(
                        ResolvedArchiveCandidate(
                            url = "https://archive.org/download/$primaryItem/$padded.mp3",
                            isCbr = false,
                            isOriginal = true,
                            lengthMs = 0L
                        )
                    )
                }
            } else {
                collected.add(
                    ResolvedArchiveCandidate(
                        url = "${reciter.serverBaseUrl}$padded.mp3",
                        isCbr = true,
                        isOriginal = true,
                        lengthMs = 0L
                    )
                )
                if (reciter.id == "hussary_radio_khatmah") {
                    collected.add(
                        ResolvedArchiveCandidate(
                            url = "https://cdn.mp3quran.net/audio/mahmoud-husary/r1/$padded.mp3",
                            isCbr = true,
                            isOriginal = true,
                            lengthMs = 0L
                        )
                    )
                }
            }
        }

        collected.distinctBy { it.url }
    }

    suspend fun resolveSurahUrlCandidates(
        context: Context,
        reciter: QuranReciter,
        surahId: Int
    ): List<String> {
        return resolveSurahCandidatesWithMeta(context, reciter, surahId).map { it.url }
    }
}
