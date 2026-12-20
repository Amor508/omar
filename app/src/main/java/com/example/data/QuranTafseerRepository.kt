package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

enum class TafseerEdition(
    val apiKey: String,
    val titleAr: String,
    val titleEn: String,
    val isRtlText: Boolean
) {
    MUYASSAR("ar.muyassar", "التفسير الميسر", "Al-Muyassar", true),
    JALALAYN("ar.jalalayn", "تفسير الجلالين", "Al-Jalalayn", true),
    SAHIH_INTL("en.sahih", "المعاني (EN)", "Sahih Int'l (EN)", false)
}

data class PageTafseerEntry(
    val surahNumber: Int,
    val surahNameAr: String,
    val surahNameEn: String,
    val ayahNumber: Int,
    val pageNumber: Int,
    val ayahText: String,
    val tafseerText: String,
    val virtueOrNotes: String = "",
    val isFromCuratedFallback: Boolean = false
)

data class PageTafseerResult(
    val pageNumber: Int,
    val edition: TafseerEdition,
    val entries: List<PageTafseerEntry>,
    val isCachedOffline: Boolean,
    val isOfflineFallback: Boolean,
    val errorMessage: String? = null
)

object QuranTafseerRepository {
    private const val CACHE_DIR_NAME = "tafseer_cache_v1"

    fun getCacheRootDir(context: Context): File =
        File(context.applicationContext.filesDir, CACHE_DIR_NAME)

    fun getPageCacheFile(context: Context, pageNumber: Int, edition: TafseerEdition): File {
        val safePage = pageNumber.coerceIn(1, 604)
        return File(File(getCacheRootDir(context), edition.apiKey), "page_$safePage.json")
    }

    fun isPageCached(context: Context, pageNumber: Int, edition: TafseerEdition): Boolean {
        val f = getPageCacheFile(context, pageNumber, edition)
        return f.exists() && f.isFile && f.length() > 40L
    }

    fun getCacheStats(context: Context): Pair<Int, Long> {
        val root = getCacheRootDir(context)
        if (!root.exists()) return 0 to 0L
        var count = 0
        var bytes = 0L
        root.walkTopDown().forEach { f ->
            if (f.isFile && f.name.endsWith(".json")) {
                count++
                bytes += f.length()
            }
        }
        return count to bytes
    }

    fun clearCache(context: Context) {
        val root = getCacheRootDir(context)
        if (root.exists()) {
            root.deleteRecursively()
        }
    }

    /**
     * Parses raw JSON payload from `https://api.alquran.cloud/v1/page/{page}/{edition}`
     * into a map keyed by `(surahNumber, ayahNumberInSurah)`.
     */
    internal fun parsePageApiJson(rawJson: String): Map<Pair<Int, Int>, String> {
        if (rawJson.isBlank()) return emptyMap()
        return try {
            val root = JSONObject(rawJson)
            if (root.optInt("code", 0) != 200) return emptyMap()
            val data = root.optJSONObject("data") ?: return emptyMap()
            val ayahs = data.optJSONArray("ayahs") ?: return emptyMap()
            val map = LinkedHashMap<Pair<Int, Int>, String>(ayahs.length())
            for (i in 0 until ayahs.length()) {
                val obj = ayahs.optJSONObject(i) ?: continue
                val surahObj = obj.optJSONObject("surah")
                val surahNum = surahObj?.optInt("number", 0) ?: 0
                val ayahNum = obj.optInt("numberInSurah", 0)
                val text = obj.optString("text", "").trim()
                if (surahNum in 1..114 && ayahNum > 0 && text.isNotEmpty()) {
                    map[surahNum to ayahNum] = text
                }
            }
            map
        } catch (_: Throwable) {
            emptyMap()
        }
    }

    private fun fetchRawPageJsonFromApi(pageNumber: Int, edition: TafseerEdition): String? {
        val safePage = pageNumber.coerceIn(1, 604)
        val urlStr = "https://api.alquran.cloud/v1/page/$safePage/${edition.apiKey}"
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 15_000
                instanceFollowRedirects = true
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "OmarIslamicApp/1.0")
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } else {
                null
            }
        } catch (_: Throwable) {
            null
        } finally {
            try {
                conn?.disconnect()
            } catch (_: Throwable) {}
        }
    }

    private fun curatedLookup(): Map<Pair<Int, Int>, AyahTafseer> {
        return QuranTafseerAndSearchDatabase.TAFSEER_LIST.associateBy {
            it.surahNumber to it.ayahNumber
        }
    }

    suspend fun loadPageTafseer(
        context: Context,
        pageNumber: Int,
        edition: TafseerEdition,
        forceRefresh: Boolean = false
    ): PageTafseerResult = withContext(Dispatchers.IO) {
        val appCtx = context.applicationContext
        val safePage = pageNumber.coerceIn(1, 604)

        // 1. Always load real Uthmani Ayah texts for this Medina Mushaf page
        val uthmaniPageAyahs = QuranOfflineRepository.getAyahsForPage(appCtx, safePage)
        val curatedMap = curatedLookup()

        // 2. Try local disk cache first
        val cacheFile = getPageCacheFile(appCtx, safePage, edition)
        var parsedTafseerMap: Map<Pair<Int, Int>, String> = emptyMap()
        var loadedFromCacheOrNetwork = false

        if (!forceRefresh && cacheFile.exists() && cacheFile.isFile) {
            val cachedStr = try {
                cacheFile.readText(Charsets.UTF_8)
            } catch (_: Throwable) {
                ""
            }
            val parsed = parsePageApiJson(cachedStr)
            if (parsed.isNotEmpty()) {
                parsedTafseerMap = parsed
                loadedFromCacheOrNetwork = true
            }
        }

        // 3. Fetch live per-Ayah Tafseer and persist permanently on device if not cached
        var networkError: String? = null
        if (!loadedFromCacheOrNetwork) {
            val remoteJson = fetchRawPageJsonFromApi(safePage, edition)
            if (!remoteJson.isNullOrBlank()) {
                val parsed = parsePageApiJson(remoteJson)
                if (parsed.isNotEmpty()) {
                    parsedTafseerMap = parsed
                    loadedFromCacheOrNetwork = true
                    try {
                        cacheFile.parentFile?.mkdirs()
                        val tmp = File(cacheFile.parentFile, "${cacheFile.name}.tmp")
                        tmp.writeText(remoteJson, Charsets.UTF_8)
                        if (cacheFile.exists()) cacheFile.delete()
                        tmp.renameTo(cacheFile)
                    } catch (_: Throwable) {}
                } else {
                    networkError = "invalid_response"
                }
            } else {
                networkError = "network_unavailable"
            }
        }

        // 4. Build final PageTafseerEntry list grounded in real Uthmani text
        val entries = if (uthmaniPageAyahs.isNotEmpty()) {
            val surahCache = HashMap<Int, com.example.ui.screens.QuranSurah?>()
            for ((sId, _) in uthmaniPageAyahs) {
                if (!surahCache.containsKey(sId)) {
                    surahCache[sId] = QuranOfflineRepository.getSurah(appCtx, sId)
                }
            }
            uthmaniPageAyahs.map { (surahId, ayahNum) ->
                val loadedSurah = surahCache[surahId]
                val surahMeta = com.example.ui.screens.MushafDatabase.SURAHS.find { it.id == surahId }
                val surahNameAr = surahMeta?.nameAr ?: loadedSurah?.nameAr ?: "سورة $surahId"
                val surahNameEn = surahMeta?.nameEn ?: loadedSurah?.nameEn ?: "Surah $surahId"
                val rawAyahText = loadedSurah?.verses?.getOrNull(ayahNum - 1).orEmpty()
                val cleanText = if (ayahNum == 1) {
                    QuranOfflineRepository.cleanFirstAyahText(surahId, rawAyahText)
                } else {
                    rawAyahText.replace("\uFEFF", "").trim()
                }
                val curated = curatedMap[surahId to ayahNum]
                val apiText = parsedTafseerMap[surahId to ayahNum].orEmpty()

                val resolvedTafseer = when {
                    apiText.isNotBlank() -> apiText
                    curated != null && edition == TafseerEdition.MUYASSAR -> curated.muyassar
                    curated != null && edition == TafseerEdition.JALALAYN -> curated.jalalayn
                    else -> ""
                }
                val isCuratedOnly = apiText.isBlank() && resolvedTafseer.isNotBlank()

                PageTafseerEntry(
                    surahNumber = surahId,
                    surahNameAr = surahNameAr,
                    surahNameEn = surahNameEn,
                    ayahNumber = ayahNum,
                    pageNumber = safePage,
                    ayahText = cleanText,
                    tafseerText = resolvedTafseer,
                    virtueOrNotes = curated?.virtueOrNotes.orEmpty(),
                    isFromCuratedFallback = isCuratedOnly
                )
            }
        } else {
            // Fallback if offline asset failed to open in an isolated environment
            curatedMap.values.filter { it.pageNumber == safePage }.map { item ->
                val resolved = when (edition) {
                    TafseerEdition.MUYASSAR -> parsedTafseerMap[item.surahNumber to item.ayahNumber] ?: item.muyassar
                    TafseerEdition.JALALAYN -> parsedTafseerMap[item.surahNumber to item.ayahNumber] ?: item.jalalayn
                    TafseerEdition.SAHIH_INTL -> parsedTafseerMap[item.surahNumber to item.ayahNumber].orEmpty()
                }
                PageTafseerEntry(
                    surahNumber = item.surahNumber,
                    surahNameAr = item.surahNameAr,
                    surahNameEn = item.surahNameEn,
                    ayahNumber = item.ayahNumber,
                    pageNumber = safePage,
                    ayahText = item.ayahText,
                    tafseerText = resolved,
                    virtueOrNotes = item.virtueOrNotes,
                    isFromCuratedFallback = !loadedFromCacheOrNetwork
                )
            }
        }

        val hasAnyTafseerText = entries.any { it.tafseerText.isNotBlank() }
        PageTafseerResult(
            pageNumber = safePage,
            edition = edition,
            entries = entries,
            isCachedOffline = loadedFromCacheOrNetwork,
            isOfflineFallback = !loadedFromCacheOrNetwork && hasAnyTafseerText,
            errorMessage = if (!loadedFromCacheOrNetwork) networkError else null
        )
    }

    /**
     * Pre-downloads and caches all pages in [pages] for offline reading.
     * Returns count of newly or already cached pages.
     */
    suspend fun downloadPagesForOffline(
        context: Context,
        pages: IntRange,
        edition: TafseerEdition,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }
    ): Int = withContext(Dispatchers.IO) {
        val appCtx = context.applicationContext
        val pageList = pages.map { it.coerceIn(1, 604) }.distinct()
        var cachedCount = 0
        pageList.forEachIndexed { idx, pg ->
            if (isPageCached(appCtx, pg, edition)) {
                cachedCount++
            } else {
                val res = loadPageTafseer(appCtx, pg, edition, forceRefresh = false)
                if (res.isCachedOffline) cachedCount++
            }
            onProgress(idx + 1, pageList.size)
        }
        cachedCount
    }
}
