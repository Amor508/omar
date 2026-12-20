package com.example.audio

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

data class AyahTimingWindow(
    val ayah: Int,
    val startTimeMs: Int,
    val endTimeMs: Int
)

data class AyahFractionWindow(
    val ayah: Int,
    val startFraction: Float,
    val endFraction: Float,
    val isFromReferenceReciter: Boolean = false
)

/**
 * Duration-aware Qasr al-Munfasil timing model for a Surah.
 * Keeps Al-Husary's real Murattal reference verse slots (when available) together with per-verse
 * Uthmani Madd Munfasil / Madd Silah Kubra and Waqf counts so timings can be calibrated directly
 * against the actual duration of the Sawt Al-Qahira Qasr MP3.
 */
data class SurahQasrTimingModel(
    val surahId: Int,
    val totalAyahs: Int,
    val isFromReferenceReciter: Boolean,
    val refSlotsMs: FloatArray,
    val munfasilCounts: IntArray,
    val internalWaqfCounts: IntArray,
    val offlineWeights: FloatArray
)

/**
 * Fetches and caches exact millisecond Ayah timings for full-Surah recitations:
 * - For MP3Quran timed reciters (e.g. Al-Banna / Mustafa Ismail Mujawwad), fetches exact timings
 *   from mp3quran.net's ayat_timing API.
 * - For Al-Husary's Sawt Al-Qahira Qasr al-Munfasil khatmah, fetches Al-Husary's real millisecond
 *   Murattal verse timings (Quran.com QDC/v4 reciter 6 primary, MP3Quran v4/v3 fallback) in
 *   parallel with offline Uthmani text analysis, and redistributes the real duration deficit
 *   across Madd Munfasil, Madd Silah Kubra, verse-end Waqf/Madd 'Arid, and internal Waqf signs.
 */
object Mp3QuranTimedAyahHelper {

    private const val PREFS_TIMING = "mp3quran_timing_meta_v2"
    private const val KEY_HUSARY_REF_READ_ID = "husary_murattal_ref_read_id"
    private const val KEY_HUSARY_REF_FETCHED_AT = "husary_murattal_ref_fetched_at"
    // Quran.com QDC & API v4 official chapter reciter ID for Mahmoud Khalil Al-Husary (Murattal)
    private const val QURAN_COM_HUSARY_MURATTAL_ID = 6

    private val memoryCache = ConcurrentHashMap<String, List<AyahTimingWindow>>()
    private val husaryRefCache = ConcurrentHashMap<Int, List<AyahTimingWindow>>()
    private val qasrModelCache = ConcurrentHashMap<Int, SurahQasrTimingModel>()
    private val fractionCache = ConcurrentHashMap<Int, List<AyahFractionWindow>>()
    private val scaledQasrCache = ConcurrentHashMap<Int, List<AyahFractionWindow>>()
    @Volatile
    private var cachedHusaryReadId: Int? = null

    private val diacriticsRegex = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
    private val silentMarksRegex = Regex("[\\s\\u06DF\\u06E0\\u06D6-\\u06ED\\u06DE]")
    private val internalWaqfRegex = Regex("[\\u06D6-\\u06DB]")

    // Complete Uthmani Qasr-shortened Madd patterns (Madd Munfasil + Madd Silah Kubra):
    // 1. Cross-word Maddah letter (+ optional Alif al-Fariqah / rounded zero) before Hamza / Alif Wasl
    // 2. Madd Silah Kubra (small waw/ya + maddah before Hamza, e.g. بِهِۦٓ إِلَّا / عَهْدَهُۥٓ أَ...)
    // 3. Attached vocative/demonstrative Madd Munfasil (يَٰٓأَيُّهَا , يَٰٓـَٔادَمُ , هَٰٓؤُلَآءِ , هَٰٓأَنتُمْ)
    private val separatedMaddRegex = Regex(
        "(?:[\\u0627\\u0648\\u064A\\u0649\\u0670\\u06E5\\u06E6]\\u0653[\\u0627\\u06DF\\u06E0]*\\s+[\\u0623\\u0625\\u0622\\u0621\\u0671\\u0640])" +
            "|(?:\\u064A\\u064E\\u0670\\u0653[\\u0623\\u0640])" +
            "|(?:\\u0647\\u064E\\u0670\\u0653[\\u0623\\u0624])"
    )

    private fun getCacheFile(context: Context, readId: Int, surahId: Int): File {
        val dir = File(context.filesDir, "quran_ayat_timings").apply { mkdirs() }
        return File(dir, "read_${readId}_surah_${surahId}.json")
    }

    private fun getHusaryRefCacheFile(context: Context, surahId: Int): File {
        val dir = File(context.filesDir, "quran_ayat_timings").apply { mkdirs() }
        return File(dir, "husary_ref_v2_surah_${surahId}.json")
    }

    private fun parseTimingsJson(jsonStr: String): List<AyahTimingWindow> {
        val arr = JSONArray(jsonStr)
        val result = ArrayList<AyahTimingWindow>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val ayah = obj.optInt("ayah", -1)
            val start = obj.optInt("start_time", -1)
            val end = obj.optInt("end_time", -1)
            if (ayah >= 1 && start >= 0 && end > start) {
                result.add(AyahTimingWindow(ayah = ayah, startTimeMs = start, endTimeMs = end))
            }
        }
        return result.sortedBy { it.ayah }
    }

    private fun serializeTimingsJson(timings: List<AyahTimingWindow>): String {
        val arr = JSONArray()
        for (t in timings) {
            arr.put(
                JSONObject().apply {
                    put("ayah", t.ayah)
                    put("start_time", t.startTimeMs)
                    put("end_time", t.endTimeMs)
                }
            )
        }
        return arr.toString()
    }

    private fun fetchUrlText(urlStr: String, connectTimeoutMs: Int = 3500, readTimeoutMs: Int = 4500): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)")
                setRequestProperty("Accept", "application/json")
            }
            conn.connect()
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else null
        } catch (_: Exception) {
            null
        } finally {
            try { conn?.disconnect() } catch (_: Throwable) {}
        }
    }

    private fun parseQuranComTimestampsArray(arr: JSONArray?): List<AyahTimingWindow> {
        if (arr == null || arr.length() == 0) return emptyList()
        val result = ArrayList<AyahTimingWindow>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val verseKey = obj.optString("verse_key", "")
            val ayah = verseKey.substringAfter(':', "").toIntOrNull()
                ?: obj.optInt("ayah", -1).takeIf { it >= 1 }
                ?: obj.optInt("verse_number", -1).takeIf { it >= 1 }
                ?: continue
            val start = obj.optInt("timestamp_from", -1).takeIf { it >= 0 }
                ?: obj.optInt("start_time", -1).takeIf { it >= 0 }
                ?: obj.optInt("start_ms", -1).takeIf { it >= 0 }
                ?: continue
            val end = obj.optInt("timestamp_to", -1).takeIf { it > start }
                ?: obj.optInt("end_time", -1).takeIf { it > start }
                ?: obj.optInt("end_ms", -1).takeIf { it > start }
                ?: continue
            if (ayah >= 1) {
                result.add(AyahTimingWindow(ayah = ayah, startTimeMs = start, endTimeMs = end))
            }
        }
        return result.distinctBy { it.ayah }.sortedBy { it.ayah }
    }

    /**
     * Fetches Al-Husary Murattal's real millisecond verse timings for [surahId] directly from
     * Quran.com QDC/v4 (reciter 6, single fast Cloudflare CDN request with zero discovery overhead),
     * falling back to MP3Quran v4/v3, and caches permanently on disk.
     */
    private suspend fun getHusaryReferenceTimings(
        context: Context,
        surahId: Int,
        minExpectedAyahs: Int
    ): List<AyahTimingWindow> = withContext(Dispatchers.IO) {
        husaryRefCache[surahId]?.takeIf { it.size >= minExpectedAyahs }?.let { return@withContext it }

        val cacheFile = getHusaryRefCacheFile(context, surahId)
        if (cacheFile.exists() && cacheFile.length() > 16L) {
            try {
                val cached = parseTimingsJson(cacheFile.readText())
                if (cached.size >= minExpectedAyahs) {
                    husaryRefCache[surahId] = cached
                    return@withContext cached
                }
            } catch (_: Exception) {}
        }

        // 1. Primary: Quran.com QDC CDN API (Mahmoud Khalil Al-Husary Murattal = ID 6)
        val qdcBody = fetchUrlText(
            "https://api.qurancdn.com/api/qdc/audio/reciters/$QURAN_COM_HUSARY_MURATTAL_ID/audio_files?chapter=$surahId&segments=true",
            connectTimeoutMs = 3000,
            readTimeoutMs = 4500
        )
        if (!qdcBody.isNullOrBlank()) {
            try {
                val root = JSONObject(qdcBody)
                val filesArr = root.optJSONArray("audio_files")
                var targetFile: JSONObject? = null
                if (filesArr != null) {
                    for (idx in 0 until filesArr.length()) {
                        val candidate = filesArr.optJSONObject(idx) ?: continue
                        val chId = candidate.optInt("chapter_id", -1)
                        if (chId == surahId || filesArr.length() == 1) {
                            targetFile = candidate
                            break
                        }
                    }
                    if (targetFile == null && filesArr.length() > 0) {
                        targetFile = filesArr.optJSONObject(0)
                    }
                }
                val parsed = parseQuranComTimestampsArray(
                    targetFile?.optJSONArray("verse_timings") ?: targetFile?.optJSONArray("timestamps")
                )
                if (parsed.size >= minExpectedAyahs) {
                    runCatching { cacheFile.writeText(serializeTimingsJson(parsed)) }
                    husaryRefCache[surahId] = parsed
                    return@withContext parsed
                }
            } catch (_: Exception) {}
        }

        // 2. Mirror: Quran.com official v4 chapter_recitations endpoint
        val qv4Body = fetchUrlText(
            "https://api.quran.com/api/v4/chapter_recitations/$QURAN_COM_HUSARY_MURATTAL_ID/$surahId?segments=true",
            connectTimeoutMs = 3000,
            readTimeoutMs = 4500
        )
        if (!qv4Body.isNullOrBlank()) {
            try {
                val root = JSONObject(qv4Body)
                val audioFile = root.optJSONObject("audio_file")
                val parsed = parseQuranComTimestampsArray(
                    audioFile?.optJSONArray("timestamps") ?: audioFile?.optJSONArray("verse_timings")
                )
                if (parsed.size >= minExpectedAyahs) {
                    runCatching { cacheFile.writeText(serializeTimingsJson(parsed)) }
                    husaryRefCache[surahId] = parsed
                    return@withContext parsed
                }
            } catch (_: Exception) {}
        }

        // 3. Fallback: MP3Quran API v4 (mahmoud-husary r1)
        val mp3v4Body = fetchUrlText(
            "https://api.mp3quran.net/v4/recitations/mahmoud-husary/r1/surahs/$surahId/ayah-timings",
            connectTimeoutMs = 3000,
            readTimeoutMs = 4500
        )
        if (!mp3v4Body.isNullOrBlank()) {
            try {
                val trimmed = mp3v4Body.trim()
                val arr = if (trimmed.startsWith("[")) {
                    JSONArray(trimmed)
                } else {
                    val obj = JSONObject(trimmed)
                    obj.optJSONArray("timings")
                        ?: obj.optJSONArray("data")
                        ?: obj.optJSONArray("ayat")
                        ?: obj.optJSONArray("ayah_timings")
                }
                val parsed = parseQuranComTimestampsArray(arr)
                if (parsed.size >= minExpectedAyahs) {
                    runCatching { cacheFile.writeText(serializeTimingsJson(parsed)) }
                    husaryRefCache[surahId] = parsed
                    return@withContext parsed
                }
            } catch (_: Exception) {}
        }

        // 4. Legacy fallback: MP3Quran API v3
        val husaryReadId = resolveHusaryMurattalReadId(context)
        if (husaryReadId != null) {
            val v3Timings = getSurahTimings(context, husaryReadId, surahId)
            if (v3Timings.size >= minExpectedAyahs) {
                runCatching { cacheFile.writeText(serializeTimingsJson(v3Timings)) }
                husaryRefCache[surahId] = v3Timings
                return@withContext v3Timings
            }
        }

        emptyList()
    }

    suspend fun getSurahTimings(
        context: Context,
        readId: Int,
        surahId: Int
    ): List<AyahTimingWindow> = withContext(Dispatchers.IO) {
        val key = "${readId}_$surahId"
        memoryCache[key]?.takeIf { it.isNotEmpty() }?.let { return@withContext it }

        val cacheFile = getCacheFile(context, readId, surahId)
        if (cacheFile.exists() && cacheFile.length() > 16L) {
            try {
                val parsed = parseTimingsJson(cacheFile.readText())
                if (parsed.isNotEmpty()) {
                    memoryCache[key] = parsed
                    return@withContext parsed
                }
            } catch (_: Exception) {}
        }

        val body = fetchUrlText(
            "https://www.mp3quran.net/api/v3/ayat_timing?surah=$surahId&read=$readId",
            connectTimeoutMs = 3500,
            readTimeoutMs = 5000
        )
        if (!body.isNullOrBlank()) {
            try {
                val parsed = parseTimingsJson(body)
                if (parsed.isNotEmpty()) {
                    runCatching { cacheFile.writeText(body) }
                    memoryCache[key] = parsed
                    return@withContext parsed
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        emptyList()
    }

    suspend fun getAyahWindow(
        context: Context,
        readId: Int,
        surahId: Int,
        ayahNumber: Int
    ): AyahTimingWindow? {
        val list = getSurahTimings(context, readId, surahId)
        return list.find { it.ayah == ayahNumber }
    }

    private suspend fun resolveHusaryMurattalReadId(context: Context): Int? = withContext(Dispatchers.IO) {
        cachedHusaryReadId?.let { return@withContext it }

        val prefs = context.getSharedPreferences(PREFS_TIMING, Context.MODE_PRIVATE)
        val savedId = prefs.getInt(KEY_HUSARY_REF_READ_ID, -1)
        val savedAt = prefs.getLong(KEY_HUSARY_REF_FETCHED_AT, 0L)
        if (savedId > 0 && (System.currentTimeMillis() - savedAt) < 30L * 24 * 60 * 60 * 1000L) {
            cachedHusaryReadId = savedId
            return@withContext savedId
        }

        val body = fetchUrlText("https://www.mp3quran.net/api/v3/ayat_timing/reads", 3000, 4000)
        if (!body.isNullOrBlank()) {
            try {
                val arr = JSONArray(body)
                var bestId: Int? = null
                var bestScore = Int.MIN_VALUE
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optInt("id", -1)
                    if (id <= 0) continue
                    val name = obj.optString("name", "")
                    val nameLower = name.lowercase(Locale.US)
                    val isHusary = name.contains("الحصري") || nameLower.contains("husary") || nameLower.contains("hosary")
                    if (!isHusary) continue

                    var score = 100
                    if (name.contains("المجود") || name.contains("مجود") || nameLower.contains("mujawwad")) score -= 60
                    if (name.contains("المعلم") || name.contains("معلم") || nameLower.contains("muallim")) score -= 70
                    if (name.contains("ورش") || name.contains("قالون") || name.contains("الدوري") || nameLower.contains("warsh") || nameLower.contains("qalon")) score -= 90
                    if (name.contains("حفص") || nameLower.contains("hafs")) score += 30
                    if (name.contains("مرتل") || nameLower.contains("murattal")) score += 25
                    if (score > bestScore) {
                        bestScore = score
                        bestId = id
                    }
                }
                if (bestId != null && bestScore >= 60) {
                    cachedHusaryReadId = bestId
                    prefs.edit()
                        .putInt(KEY_HUSARY_REF_READ_ID, bestId)
                        .putLong(KEY_HUSARY_REF_FETCHED_AT, System.currentTimeMillis())
                        .apply()
                    return@withContext bestId
                }
            } catch (_: Exception) {}
        }

        savedId.takeIf { it > 0 }
    }

    suspend fun warmUpHusaryReference(context: Context, surahIds: List<Int> = listOf(2, 3, 4)) {
        for (sId in surahIds) {
            runCatching { getQasrTimingModel(context, sId) }
        }
    }

    private fun computeOfflineTextFeatures(
        surahId: Int,
        verses: List<String>,
        totalAyahs: Int
    ): Triple<IntArray, IntArray, FloatArray> {
        val munfasilCounts = IntArray(totalAyahs)
        val internalWaqfCounts = IntArray(totalAyahs)
        val weights = FloatArray(totalAyahs)

        for (i in 0 until totalAyahs) {
            val rawVerseText = verses.getOrNull(i) ?: ""
            val verseText = if (i == 0) {
                com.example.data.QuranOfflineRepository.cleanFirstAyahText(surahId, rawVerseText)
            } else {
                rawVerseText
            }
            val munfasilCount = separatedMaddRegex.findAll(verseText).count()
            val waqfCount = internalWaqfRegex.findAll(verseText).count()
            munfasilCounts[i] = munfasilCount
            internalWaqfCounts[i] = waqfCount

            val rawMaddahCount = verseText.count { it == '\u0653' }
            val nonMunfasilMaddCount = (rawMaddahCount - munfasilCount).coerceAtLeast(0)
            val shaddahCount = verseText.count { it == '\u0651' }
            val smallAlifCount = verseText.count { it == '\u0670' }
            val clean = silentMarksRegex.replace(diacriticsRegex.replace(verseText, ""), "")
            val vowelCount = clean.count { it == 'ا' || it == 'و' || it == 'ي' || it == 'آ' || it == 'ى' } + smallAlifCount

            // Calibrated spoken-letter model for Qasr al-Munfasil (2 harakat):
            // balanced Basmalah (~18 letter-eq) and verse-end breath (~4.5 letter-eq) so short early verses aren't over-weighted
            val maddBonus = (vowelCount * 0.25f) + (nonMunfasilMaddCount * 2.2f) + (munfasilCount * 0.7f) + (shaddahCount * 0.45f)
            val basmalahLead = if (i == 0 && surahId != 1 && surahId != 9) 18f else 0f
            val waqfPause = 4.5f + (waqfCount * 1.8f)
            weights[i] = (clean.length.coerceAtLeast(3) + maddBonus + waqfPause + basmalahLead)
        }
        return Triple(munfasilCounts, internalWaqfCounts, weights)
    }

    /**
     * Loads Al-Husary's real Murattal reference verse timings AND Uthmani verse features in
     * parallel so cold-start JSON parsing never competes with the network request.
     */
    suspend fun getQasrTimingModel(
        context: Context,
        surahId: Int
    ): SurahQasrTimingModel = withContext(Dispatchers.IO) {
        qasrModelCache[surahId]?.takeIf { it.isFromReferenceReciter }?.let { return@withContext it }

        val expectedAyahs = com.example.ui.screens.MushafDatabase.getSurahTotalAyahs(surahId).coerceAtLeast(1)
        val minRequired = (expectedAyahs * 0.9).toInt().coerceAtLeast(1)

        val (surah, refTimings) = coroutineScope {
            val surahDeferred = async {
                try {
                    com.example.data.QuranOfflineRepository.getSurah(context, surahId)
                } catch (_: Exception) {
                    null
                }
            }
            val refDeferred = async {
                getHusaryReferenceTimings(context, surahId, minRequired)
            }
            surahDeferred.await() to refDeferred.await()
        }

        val verses = surah?.verses.orEmpty()
        val totalAyahs = verses.size.coerceAtLeast(expectedAyahs)
        val (munfasilCounts, internalWaqfCounts, offlineWeights) = computeOfflineTextFeatures(surahId, verses, totalAyahs)

        val byAyah = refTimings.associateBy { it.ayah }
        val hasRef = byAyah.size >= minRequired
        val refSlotsMs = FloatArray(totalAyahs)

        if (hasRef) {
            var prevEnd = 0
            for (i in 0 until totalAyahs) {
                val ayahNum = i + 1
                val win = byAyah[ayahNum]
                val nextWin = byAyah[ayahNum + 1]
                // Continuous timeline preserving Basmalah intro and natural inter-ayah waqf pauses
                val slotStart = if (i == 0) 0 else (win?.startTimeMs ?: prevEnd)
                val slotEnd = when {
                    nextWin != null && nextWin.startTimeMs > slotStart -> nextWin.startTimeMs
                    win != null && win.endTimeMs > slotStart -> win.endTimeMs
                    else -> slotStart + 4200
                }
                prevEnd = slotEnd
                refSlotsMs[i] = (slotEnd - slotStart).toFloat().coerceAtLeast(800f)
            }
        }

        val model = SurahQasrTimingModel(
            surahId = surahId,
            totalAyahs = totalAyahs,
            isFromReferenceReciter = hasRef,
            refSlotsMs = refSlotsMs,
            munfasilCounts = munfasilCounts,
            internalWaqfCounts = internalWaqfCounts,
            offlineWeights = offlineWeights
        )
        if (hasRef) {
            qasrModelCache[surahId] = model
        }
        model
    }

    suspend fun getOfflineQasrTimingModel(
        context: Context,
        surahId: Int
    ): SurahQasrTimingModel = withContext(Dispatchers.IO) {
        qasrModelCache[surahId]?.let { return@withContext it }
        val surah = try {
            com.example.data.QuranOfflineRepository.getSurah(context, surahId)
        } catch (_: Exception) {
            null
        }
        val verses = surah?.verses.orEmpty()
        val totalAyahs = verses.size.coerceAtLeast(
            com.example.ui.screens.MushafDatabase.getSurahTotalAyahs(surahId).coerceAtLeast(1)
        )
        val (munfasilCounts, internalWaqfCounts, offlineWeights) = computeOfflineTextFeatures(surahId, verses, totalAyahs)
        SurahQasrTimingModel(
            surahId = surahId,
            totalAyahs = totalAyahs,
            isFromReferenceReciter = false,
            refSlotsMs = FloatArray(totalAyahs),
            munfasilCounts = munfasilCounts,
            internalWaqfCounts = internalWaqfCounts,
            offlineWeights = offlineWeights
        )
    }

    /**
     * Calibrates millisecond Ayah windows specifically to [totalDurationMs] of Al-Husary's Sawt
     * Al-Qahira Qasr al-Munfasil recording.
     *
     * Because Qasr al-Munfasil shortens every Madd Munfasil/Silah Kubra (4->2 harakat) AND has
     * shorter verse-end Waqf/Madd 'Arid pauses than Al-Husary's 1961 Radio Murattal, short-verse
     * pages shrink disproportionately more than long-verse pages. Attributing the observed duration
     * deficit (`refTotalMs - totalDurationMs`) across those discrete Tajweed units eliminates the
     * +10..20s overshoot on early/short-verse pages.
     */
    fun buildQasrTimingsForDuration(
        model: SurahQasrTimingModel,
        totalDurationMs: Int
    ): List<AyahTimingWindow> {
        val n = model.totalAyahs
        if (n <= 0 || totalDurationMs <= 0) return emptyList()

        val adjDurations = FloatArray(n)
        var totalAdj = 0f

        if (model.isFromReferenceReciter && model.refSlotsMs.size == n) {
            var refTotalMs = 0f
            var totalDiscreteUnits = 0f
            val verseDiscreteUnits = FloatArray(n)
            for (i in 0 until n) {
                refTotalMs += model.refSlotsMs[i]
                // 1.0 unit for verse-end Waqf + Madd 'Arid, 0.9 per Madd Munfasil/Silah Kubra, 0.35 per internal Waqf
                val units = 1.0f + (model.munfasilCounts[i] * 0.9f) + (model.internalWaqfCounts[i] * 0.35f)
                verseDiscreteUnits[i] = units
                totalDiscreteUnits += units
            }

            val deficitMs = (refTotalMs - totalDurationMs.toFloat()).coerceAtLeast(0f)
            // Attribute up to 50% of the total duration difference to discrete Tajweed & Waqf shortenings,
            // bounded physically to 280..850 ms per unit (or 380 ms default if durations happen to match).
            val msPerUnit = if (totalDiscreteUnits > 0f && deficitMs > 0f) {
                ((deficitMs * 0.52f) / totalDiscreteUnits).coerceIn(280f, 850f)
            } else {
                380f
            }

            for (i in 0 until n) {
                val baseSlot = model.refSlotsMs[i]
                // Also apply a small Basmalah-intro trim on Ayah 1 when Qasr MP3 is faster than Radio Murattal
                val basmalahTrim = if (i == 0 && model.surahId != 1 && model.surahId != 9 && deficitMs > 0f) {
                    (msPerUnit * 1.6f).coerceIn(400f, 1500f)
                } else {
                    0f
                }
                val discreteCut = (verseDiscreteUnits[i] * msPerUnit) + basmalahTrim
                val adjusted = (baseSlot - discreteCut)
                    .coerceAtLeast(baseSlot * 0.68f)
                    .coerceAtLeast(750f)
                adjDurations[i] = adjusted
                totalAdj += adjusted
            }
        } else {
            for (i in 0 until n) {
                val w = model.offlineWeights.getOrElse(i) { 10f }.coerceAtLeast(1f)
                adjDurations[i] = w
                totalAdj += w
            }
        }

        val denom = totalAdj.coerceAtLeast(1f)
        val windows = ArrayList<AyahTimingWindow>(n)
        var acc = 0f
        for (i in 0 until n) {
            val startMs = if (i == 0) 0 else ((acc / denom) * totalDurationMs).toInt().coerceIn(0, totalDurationMs)
            acc += adjDurations[i]
            val endMs = if (i == n - 1) {
                totalDurationMs
            } else {
                ((acc / denom) * totalDurationMs).toInt().coerceIn(startMs + 250, totalDurationMs)
            }
            windows.add(AyahTimingWindow(ayah = i + 1, startTimeMs = startMs, endTimeMs = endMs))
        }
        return windows
    }

    /**
     * Backwards-compatible fraction API used by QuranSurahAudioManager.
     */
    suspend fun getProportionalSurahFractions(
        context: Context,
        surahId: Int
    ): List<AyahFractionWindow> = withContext(Dispatchers.IO) {
        scaledQasrCache[surahId]?.let { return@withContext it }

        val model = getQasrTimingModel(context, surahId)
        val refSum = model.refSlotsMs.sum().toInt()
        // Use expected Qasr duration (~86% of Radio Murattal) when exact MP3 duration isn't provided yet
        val virtualDurMs = if (model.isFromReferenceReciter && refSum > 0) {
            (refSum * 0.86f).toInt().coerceAtLeast(10_000)
        } else {
            1_000_000
        }
        val windows = buildQasrTimingsForDuration(model, virtualDurMs)
        val denom = virtualDurMs.toFloat().coerceAtLeast(1f)
        val fractions = windows.mapIndexed { idx, w ->
            AyahFractionWindow(
                ayah = w.ayah,
                startFraction = if (idx == 0) 0f else (w.startTimeMs / denom).coerceIn(0f, 1f),
                endFraction = if (idx == windows.lastIndex) 1f else (w.endTimeMs / denom).coerceIn(0f, 1f),
                isFromReferenceReciter = model.isFromReferenceReciter
            )
        }
        if (model.isFromReferenceReciter) {
            scaledQasrCache[surahId] = fractions
        }
        fractions
    }

    suspend fun getOfflineQasrFractions(
        context: Context,
        surahId: Int
    ): List<AyahFractionWindow> = withContext(Dispatchers.IO) {
        fractionCache[surahId]?.let { return@withContext it }
        val model = getOfflineQasrTimingModel(context, surahId)
        val virtualDurMs = 1_000_000
        val windows = buildQasrTimingsForDuration(model, virtualDurMs)
        val denom = virtualDurMs.toFloat()
        val fractions = windows.mapIndexed { idx, w ->
            AyahFractionWindow(
                ayah = w.ayah,
                startFraction = if (idx == 0) 0f else (w.startTimeMs / denom).coerceIn(0f, 1f),
                endFraction = if (idx == windows.lastIndex) 1f else (w.endTimeMs / denom).coerceIn(0f, 1f),
                isFromReferenceReciter = false
            )
        }
        fractionCache[surahId] = fractions
        fractions
    }

    fun buildTimingsFromFractions(
        fractions: List<AyahFractionWindow>,
        totalDurationMs: Int
    ): List<AyahTimingWindow> {
        if (fractions.isEmpty() || totalDurationMs <= 0) return emptyList()
        return fractions.map { f ->
            val startMs = if (f.ayah == 1) 0 else (f.startFraction * totalDurationMs).toInt().coerceIn(0, totalDurationMs)
            val endMs = (f.endFraction * totalDurationMs).toInt().coerceIn(startMs + 250, totalDurationMs)
            AyahTimingWindow(ayah = f.ayah, startTimeMs = startMs, endTimeMs = endMs)
        }
    }
}
