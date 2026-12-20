package com.example.audio

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.os.SystemClock
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

data class Mp3StreamHeaderInfo(
    val totalFileSize: Long,
    val audioDataStartByte: Long,
    val audioPayloadStartByte: Long,
    val estimatedDurationMs: Long,
    val xingToc: ByteArray?,
    val bitrateBps: Int
) {
    fun mapTimeToByteOffset(timeMs: Long, durationMs: Long): Long {
        val safeDur = durationMs.coerceAtLeast(1L)
        val clampedTime = timeMs.coerceIn(0L, safeDur)
        val dataBytes = (totalFileSize - audioPayloadStartByte).coerceAtLeast(0L)
        if (dataBytes <= 0L) return audioPayloadStartByte

        val toc = xingToc
        if (toc != null && toc.size == 100) {
            val pct = (clampedTime.toDouble() * 100.0) / safeDur.toDouble()
            val idx = pct.toInt().coerceIn(0, 99)
            val fa = (toc[idx].toInt() and 0xFF).toDouble()
            val fb = if (idx < 99) (toc[idx + 1].toInt() and 0xFF).toDouble() else 256.0
            val frac = (pct - idx).coerceIn(0.0, 1.0)
            val interp = fa + (fb - fa) * frac
            val rel = ((interp / 256.0) * dataBytes.toDouble()).toLong()
            return (audioPayloadStartByte + rel).coerceIn(audioPayloadStartByte, totalFileSize)
        }

        val ratio = clampedTime.toDouble() / safeDur.toDouble()
        val rel = (ratio * dataBytes.toDouble()).toLong()
        return (audioPayloadStartByte + rel).coerceIn(audioPayloadStartByte, totalFileSize)
    }
}

data class AlignedPageSlice(
    val file: File,
    val startMs: Int,
    val endMs: Int,
    val totalDurationMs: Int,
    val ayahTimingsRelative: List<AyahTimingWindow>,
    val highConfidence: Boolean
)

/**
 * Acoustic Waqf (silence/breath) page aligner & exact MPEG-frame trimmer for full-Surah
 * Qasr al-Munfasil MP3 recitations (Sheikh Al-Husary's Sawt Al-Qahira Qasr khatmah).
 *
 * Key guarantees:
 * 1. Downloads a wide buffered HTTP Range slice (55-130s pre-pad, up to 12 MB) or reads locally.
 * 2. Strips ID3/Xing/VBRI metadata frames cleanly starting at 3 consecutive verified MPEG frames.
 * 3. Decodes sequential PCM via MediaCodec into a smoothed 20ms RMS envelope (zero seek drift).
 * 4. Runs multi-hypothesis (A-2 / A-1 / A) & local-pace-adaptive (0.84x / 1.00x / 1.16x) DP over
 *    p05-adaptive Waqf pauses so Line 1 NEVER gets pushed forward even if earlier verses drifted.
 * 5. Trims the final MP3 file at the exact MPEG frame boundary right before Line 1 (75ms attack),
 *    so ExoPlayer starts directly at 0ms on Word 1 of Line 1 with zero initial seek error.
 */
object QasrAyahAcousticAligner {

    private const val TAG = "QasrAcousticAligner"
    private const val PREFS_HEADER_CACHE = "qasr_mp3_header_cache_v4"
    private const val SLICE_CACHE_DIR = "qasr_page_slices_v5"
    private const val OLD_SLICE_CACHE_DIR = "qasr_page_slices_v4"
    private const val MAX_CACHED_SLICE_FILES = 24
    private const val MAX_SLICE_BYTES = 12_000_000L
    private const val TARGET_SLICE_CAP_BYTES = 5_500_000L
    private const val RMS_BUCKET_MS = 20

    private val headerMemoryCache = ConcurrentHashMap<String, Mp3StreamHeaderInfo>()
    private val redirectUrlCache = ConcurrentHashMap<String, Pair<String, Long>>()
    private val alignedSliceCache = ConcurrentHashMap<String, AlignedPageSlice>()
    private val inFlightSlices = ConcurrentHashMap<String, kotlinx.coroutines.CompletableDeferred<AlignedPageSlice?>>()
    @Volatile
    private var oldCacheCleaned = false

    fun clearAllCaches(context: Context) {
        headerMemoryCache.clear()
        redirectUrlCache.clear()
        alignedSliceCache.clear()
        oldCacheCleaned = false
        runCatching {
            listOf(
                "qasr_page_slices",
                "qasr_page_slices_v2",
                "qasr_page_slices_v3",
                OLD_SLICE_CACHE_DIR,
                SLICE_CACHE_DIR
            ).forEach { dirName ->
                val dir = File(context.cacheDir, dirName)
                if (dir.exists()) dir.deleteRecursively()
            }
        }
        runCatching {
            listOf(
                "qasr_mp3_header_cache",
                "qasr_mp3_header_cache_v2",
                "qasr_mp3_header_cache_v3",
                PREFS_HEADER_CACHE
            ).forEach { prefName ->
                context.getSharedPreferences(prefName, Context.MODE_PRIVATE).edit().clear().apply()
            }
        }
    }

    private data class MpegFrameInfo(
        val offset: Int,
        val frameSize: Int,
        val versionId: Int,
        val bitrateBps: Int,
        val sampleRate: Int,
        val samplesPerFrame: Int,
        val channelMode: Int
    )

    private data class WaqfPause(
        val startMs: Int,
        val endMs: Int,
        val durationMs: Int
    )

    private data class HttpRangeResult(
        val statusCode: Int,
        val bytes: ByteArray,
        val totalSizeFromRange: Long,
        val finalUrl: String
    )

    private val BITRATE_MPEG1_L3 = intArrayOf(
        0, 32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320, 0
    )
    private val BITRATE_MPEG2_L3 = intArrayOf(
        0, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 144, 160, 0
    )
    private val SAMPLE_RATE_MPEG1 = intArrayOf(44100, 48000, 32000)
    private val SAMPLE_RATE_MPEG2 = intArrayOf(22050, 24000, 16000)
    private val SAMPLE_RATE_MPEG25 = intArrayOf(11025, 12000, 8000)

    suspend fun prepareAlignedPageSlice(
        context: Context,
        reciterId: String,
        surahId: Int,
        pageNum: Int,
        segAyahs: List<Int>,
        isLastAyahOfSurah: Boolean,
        candidateSource: String,
        isLocal: Boolean,
        candidateLengthMs: Long,
        candidateSizeBytes: Long,
        qasrModel: SurahQasrTimingModel,
        timeoutMs: Long = 26_000L
    ): AlignedPageSlice? = withContext(Dispatchers.IO) {
        val firstAyah = segAyahs.firstOrNull() ?: return@withContext null
        val lastAyah = segAyahs.lastOrNull() ?: return@withContext null

        if (firstAyah == 1 && isLastAyahOfSurah) return@withContext null

        if (!oldCacheCleaned) {
            oldCacheCleaned = true
            runCatching {
                listOf("qasr_page_slices", "qasr_page_slices_v2", "qasr_page_slices_v3", OLD_SLICE_CACHE_DIR).forEach { oldName ->
                    val oldDir = File(context.cacheDir, oldName)
                    if (oldDir.exists()) oldDir.deleteRecursively()
                }
            }
        }

        val cacheKey = "${reciterId}_p${pageNum}_s${surahId}_a${firstAyah}_${lastAyah}"
        alignedSliceCache[cacheKey]?.let { existing ->
            if (existing.file.exists() && existing.file.length() > 4096L) {
                return@withContext existing
            } else {
                alignedSliceCache.remove(cacheKey)
            }
        }

        inFlightSlices[cacheKey]?.let { inflight ->
            val awaited = withTimeoutOrNull(timeoutMs) { inflight.await() }
            if (awaited != null && awaited.file.exists() && awaited.file.length() > 4096L) {
                return@withContext awaited
            }
        }

        val deferred = kotlinx.coroutines.CompletableDeferred<AlignedPageSlice?>()
        val prev = inFlightSlices.putIfAbsent(cacheKey, deferred)
        if (prev != null) {
            val awaited = withTimeoutOrNull(timeoutMs) { prev.await() }
            if (awaited != null && awaited.file.exists() && awaited.file.length() > 4096L) {
                return@withContext awaited
            }
        }

        try {
            val computed = withTimeoutOrNull(timeoutMs) {
                runCatching {
                    prepareAlignedPageSliceInternal(
                        context = context,
                        cacheKey = cacheKey,
                        surahId = surahId,
                        pageNum = pageNum,
                        segAyahs = segAyahs,
                        firstAyah = firstAyah,
                        lastAyah = lastAyah,
                        isLastAyahOfSurah = isLastAyahOfSurah,
                        candidateSource = candidateSource,
                        isLocal = isLocal,
                        candidateLengthMs = candidateLengthMs,
                        candidateSizeBytes = candidateSizeBytes,
                        qasrModel = qasrModel
                    )
                }.onFailure { err ->
                    Log.w(TAG, "Slice alignment failed for p$pageNum s$surahId a$firstAyah: ${err.message}")
                }.getOrNull()
            }
            deferred.complete(computed)
            computed
        } finally {
            inFlightSlices.remove(cacheKey, deferred)
        }
    }

    private fun prepareAlignedPageSliceInternal(
        context: Context,
        cacheKey: String,
        surahId: Int,
        pageNum: Int,
        segAyahs: List<Int>,
        firstAyah: Int,
        lastAyah: Int,
        isLastAyahOfSurah: Boolean,
        candidateSource: String,
        isLocal: Boolean,
        candidateLengthMs: Long,
        candidateSizeBytes: Long,
        qasrModel: SurahQasrTimingModel
    ): AlignedPageSlice? {
        val header = probeHeaderInfo(
            context = context,
            source = candidateSource,
            isLocal = isLocal,
            knownLengthMs = candidateLengthMs,
            knownSizeBytes = candidateSizeBytes
        ) ?: return null

        val surahDurMs = when {
            candidateLengthMs > 3000L -> candidateLengthMs.toInt()
            header.estimatedDurationMs > 3000L -> header.estimatedDurationMs.toInt()
            qasrModel.isFromReferenceReciter && qasrModel.refSlotsMs.sum() > 3000f ->
                (qasrModel.refSlotsMs.sum() * 0.86f).toInt().coerceAtLeast(3000)
            else -> return null
        }

        val fullTimings = Mp3QuranTimedAyahHelper.buildQasrTimingsForDuration(qasrModel, surahDurMs)
        if (fullTimings.isEmpty()) return null

        val firstWin = fullTimings.find { it.ayah == firstAyah } ?: return null
        val lastWin = fullTimings.find { it.ayah == lastAyah } ?: fullTimings.last()
        val expectedStartMs = if (firstAyah == 1) 0 else firstWin.startTimeMs
        val expectedEndMs = if (isLastAyahOfSurah) surahDurMs else lastWin.endTimeMs

        // Anchor directly to 00:00 whenever the page starts within the first 120s of the Surah
        val anchorAtSurahStart = (firstAyah == 1) || (expectedStartMs <= 120_000)

        // Wide pre-padding guarantees Line 1 (plus context) sits inside the slice even under large VBR/pace variance
        val estBytesPerSec = (header.bitrateBps / 8).coerceIn(4_000, 48_000)
        val maxSpanForCapMs = ((TARGET_SLICE_CAP_BYTES * 1000L) / estBytesPerSec.toLong())
            .toInt().coerceIn(130_000, 340_000)

        val prePadMs = if (anchorAtSurahStart) {
            expectedStartMs
        } else {
            (expectedStartMs * 0.075).toInt().coerceIn(55_000, 125_000)
        }
        val postPadMs = if (isLastAyahOfSurah) 0 else if (anchorAtSurahStart) 40_000 else 24_000

        var sliceApproxStartMs = if (anchorAtSurahStart) 0 else (expectedStartMs - prePadMs).coerceAtLeast(0)
        var sliceApproxEndMs = if (isLastAyahOfSurah) {
            surahDurMs
        } else if (anchorAtSurahStart) {
            max(expectedEndMs + postPadMs, (expectedEndMs * 1.40).toInt()).coerceAtMost(surahDurMs)
        } else {
            (expectedEndMs + postPadMs).coerceAtMost(surahDurMs)
        }

        // If span exceeds target cap, trim postPadMs first before ever touching prePadMs
        if (sliceApproxEndMs - sliceApproxStartMs > maxSpanForCapMs) {
            if (anchorAtSurahStart) {
                sliceApproxEndMs = (sliceApproxStartMs + maxSpanForCapMs).coerceAtMost(surahDurMs)
            } else {
                val excess = (sliceApproxEndMs - sliceApproxStartMs) - maxSpanForCapMs
                val minEndMs = (expectedEndMs + 16_000).coerceAtMost(surahDurMs)
                val postCut = excess.coerceAtMost((sliceApproxEndMs - minEndMs).coerceAtLeast(0))
                sliceApproxEndMs -= postCut
                val remExcess = excess - postCut
                if (remExcess > 0) {
                    val maxPreCut = ((expectedStartMs - 40_000).coerceAtLeast(0) - sliceApproxStartMs).coerceAtLeast(0)
                    sliceApproxStartMs += remExcess.coerceAtMost(maxPreCut)
                }
            }
        }

        val startByte = if (anchorAtSurahStart) {
            header.audioPayloadStartByte
        } else {
            header.mapTimeToByteOffset(sliceApproxStartMs.toLong(), surahDurMs.toLong())
        }
        var endByte = if (isLastAyahOfSurah) {
            header.totalFileSize - 1L
        } else {
            (header.mapTimeToByteOffset(sliceApproxEndMs.toLong(), surahDurMs.toLong()) + 4096L)
                .coerceAtMost(header.totalFileSize - 1L)
        }
        if (endByte <= startByte + 8192L || (endByte - startByte) > MAX_SLICE_BYTES) {
            return null
        }

        val sliceDir = File(context.cacheDir, SLICE_CACHE_DIR).apply { mkdirs() }

        var effectiveAnchoredAtStart = anchorAtSurahStart
        var slicePayloadBytes: ByteArray? = null
        var rms: FloatArray? = null
        var decodedDurMs = 0

        for (attempt in 0..1) {
            val workFile = File.createTempFile("work_${cacheKey}_", ".mp3", sliceDir)
            val fetchedBytes = extractCleanMp3Bytes(
                source = candidateSource,
                isLocal = isLocal,
                startByte = startByte,
                endByte = endByte,
                audioPayloadStartByte = header.audioPayloadStartByte,
                onFullFileReturned = {
                    effectiveAnchoredAtStart = true
                    sliceApproxStartMs = 0
                }
            ) ?: run {
                runCatching { workFile.delete() }
                return null
            }

            if (!writeBytesAtomically(fetchedBytes, workFile)) {
                runCatching { workFile.delete() }
                return null
            }

            val decoded = decodeRmsEnvelope20ms(workFile)
            runCatching { workFile.delete() }
            if (decoded == null) return null

            slicePayloadBytes = fetchedBytes
            rms = decoded.first
            decodedDurMs = decoded.second

            // Guard against VBR / coarse Xing TOC under-fetching endByte (e.g. Page 3 in 2.5h Al-Baqarah)
            val minNeededEndMs = if (isLastAyahOfSurah) {
                0
            } else if (effectiveAnchoredAtStart) {
                max(expectedEndMs + 12_000, (expectedEndMs * 1.15f).toInt())
            } else {
                ((expectedEndMs - sliceApproxStartMs) * 1.12f).toInt().coerceAtLeast(10_000)
            }
            if (attempt == 0 &&
                !isLastAyahOfSurah &&
                endByte < header.totalFileSize - 1L &&
                decodedDurMs in 2000 until minNeededEndMs
            ) {
                val expandRatio = (minNeededEndMs.toDouble() / decodedDurMs.toDouble()).coerceIn(1.25, 2.2)
                val expandedEnd = (startByte + ((endByte - startByte).toDouble() * expandRatio * 1.12).toLong())
                    .coerceAtMost(header.totalFileSize - 1L)
                if (expandedEnd > endByte + 16_384L && (expandedEnd - startByte) <= MAX_SLICE_BYTES) {
                    endByte = expandedEnd
                    continue
                }
            }
            break
        }

        val finalSliceBytes = slicePayloadBytes ?: return null
        val finalRms = rms ?: return null
        if (finalRms.size < 25 || decodedDurMs < 2000) return null

        val pauses = detectWaqfPauses(finalRms, RMS_BUCKET_MS, decodedDurMs)
        val alignment = alignPageBoundariesByDp(
            rms = finalRms,
            pauses = pauses,
            decodedDurMs = decodedDurMs,
            fullTimings = fullTimings,
            qasrModel = qasrModel,
            segAyahs = segAyahs,
            firstAyah = firstAyah,
            lastAyah = lastAyah,
            isLastAyahOfSurah = isLastAyahOfSurah,
            sliceAnchoredAtSurahStart = effectiveAnchoredAtStart,
            sliceApproxStartMs = sliceApproxStartMs
        ) ?: return null

        val sliceFile = File(sliceDir, "slice_${cacheKey}.mp3")

        // Trim the local MP3 right at the exact MPEG frame boundary of aligned Start & End
        // so ExoPlayer starts at 0ms directly on Word 1 of Line 1 with zero seek offset!
        val trimLeadMs = if (firstAyah == 1 && effectiveAnchoredAtStart) {
            alignment.startMs.coerceIn(0, 80)
        } else {
            (alignment.startMs - 75).coerceAtLeast(0)
        }
        val trimTailMs = if (isLastAyahOfSurah) {
            decodedDurMs
        } else {
            // alignment.endMs is already placed cleanly inside the post-verse silent Waqf pause;
            // only add 35ms (1 MP3 frame rounding) so we NEVER cross into the next page's first word.
            (alignment.endMs + 35).coerceIn(trimLeadMs + 1000, decodedDurMs)
        }

        val trimmedOk = trimMp3BytesToPageRange(
            rawSliceBytes = finalSliceBytes,
            startMs = trimLeadMs,
            endMs = if (isLastAyahOfSurah) Int.MAX_VALUE else trimTailMs,
            destFile = sliceFile
        )

        val result = if (trimmedOk && sliceFile.exists() && sliceFile.length() >= 4096L) {
            val trimmedDurMs = (trimTailMs - trimLeadMs).coerceAtLeast(1000)
            val shiftedTimings = alignment.ayahTimings.map { win ->
                val s = (win.startTimeMs - trimLeadMs).coerceIn(0, trimmedDurMs)
                val e = (win.endTimeMs - trimLeadMs).coerceIn(s + 200, trimmedDurMs)
                AyahTimingWindow(ayah = win.ayah, startTimeMs = s, endTimeMs = e)
            }
            AlignedPageSlice(
                file = sliceFile,
                startMs = 0,
                endMs = trimmedDurMs,
                totalDurationMs = trimmedDurMs,
                ayahTimingsRelative = shiftedTimings,
                highConfidence = alignment.highConfidence
            )
        } else {
            // Fallback: write untrimmed slice and seek directly inside local file
            if (!writeBytesAtomically(finalSliceBytes, sliceFile)) {
                runCatching { sliceFile.delete() }
                return null
            }
            AlignedPageSlice(
                file = sliceFile,
                startMs = alignment.startMs,
                endMs = alignment.endMs,
                totalDurationMs = decodedDurMs,
                ayahTimingsRelative = alignment.ayahTimings,
                highConfidence = alignment.highConfidence
            )
        }

        pruneSliceCache(sliceDir, keepFile = sliceFile)
        alignedSliceCache[cacheKey] = result
        Log.d(
            TAG,
            "Aligned p$pageNum s$surahId [$firstAyah..$lastAyah]: trimStart=${trimLeadMs}ms origStart=${alignment.startMs}ms origEnd=${alignment.endMs}ms sliceDur=${result.totalDurationMs}ms conf=${result.highConfidence} trimmed=$trimmedOk"
        )
        return result
    }

    private fun trimMp3BytesToPageRange(
        rawSliceBytes: ByteArray,
        startMs: Int,
        endMs: Int,
        destFile: File
    ): Boolean {
        if (rawSliceBytes.size < 4096) return false
        var pos = 0
        var startByteOff = -1
        var endByteOff = rawSliceBytes.size
        var accUs = 0L
        val startTargetUs = startMs.toLong() * 1000L
        val endTargetUs = if (endMs == Int.MAX_VALUE) Long.MAX_VALUE else endMs.toLong() * 1000L

        var framesParsed = 0
        while (pos + 4 <= rawSliceBytes.size) {
            val frame = parseMpegFrameAt(rawSliceBytes, pos)
            if (frame == null) {
                // Re-sync forward if needed
                val nextSync = findFirstVerifiedMpegFrame(rawSliceBytes, pos + 1, searchSpan = 4096)
                    ?: break
                pos = nextSync.offset
                continue
            }
            if (pos + frame.frameSize > rawSliceBytes.size) break

            if (startByteOff < 0 && accUs >= startTargetUs) {
                startByteOff = pos
            }
            val frameDurUs = (frame.samplesPerFrame.toLong() * 1_000_000L) / frame.sampleRate.toLong()
            accUs += frameDurUs
            pos += frame.frameSize
            framesParsed++

            if (accUs >= endTargetUs) {
                endByteOff = pos
                break
            }
        }

        if (framesParsed < 20 || startByteOff < 0) return false
        val len = endByteOff - startByteOff
        if (len < 4096) return false

        return writeBytesRangeAtomically(rawSliceBytes, startByteOff, len, destFile)
    }

    private fun writeBytesAtomically(bytes: ByteArray, destFile: File): Boolean {
        return writeBytesRangeAtomically(bytes, 0, bytes.size, destFile)
    }

    private fun writeBytesRangeAtomically(bytes: ByteArray, offset: Int, len: Int, destFile: File): Boolean {
        if (len < 4096 || offset < 0 || offset + len > bytes.size) return false
        val parent = destFile.parentFile ?: return false
        val tmpFile = File.createTempFile("tmp_slice_", ".mp3", parent)
        return try {
            FileOutputStream(tmpFile).use { out ->
                out.write(bytes, offset, len)
            }
            if (tmpFile.length() >= 4096L) {
                if (destFile.exists()) destFile.delete()
                if (!tmpFile.renameTo(destFile)) {
                    tmpFile.copyTo(destFile, overwrite = true)
                    tmpFile.delete()
                }
                destFile.exists() && destFile.length() >= 4096L
            } else {
                tmpFile.delete()
                false
            }
        } catch (_: Exception) {
            runCatching { tmpFile.delete() }
            false
        }
    }

    private fun probeHeaderInfo(
        context: Context,
        source: String,
        isLocal: Boolean,
        knownLengthMs: Long,
        knownSizeBytes: Long
    ): Mp3StreamHeaderInfo? {
        headerMemoryCache[source]?.let { cached ->
            if (cached.totalFileSize > 0L) return cached
        }

        val prefs = context.getSharedPreferences(PREFS_HEADER_CACHE, Context.MODE_PRIVATE)
        val prefKey = "hdr_" + source.hashCode().toString()
        val savedJson = prefs.getString(prefKey, null)
        if (!savedJson.isNullOrBlank()) {
            try {
                val obj = JSONObject(savedJson)
                if (obj.optString("src") == source) {
                    val totalSize = obj.optLong("size", 0L)
                    val dataStart = obj.optLong("dataStart", 0L)
                    val payloadStart = obj.optLong("payloadStart", dataStart)
                    val estDur = obj.optLong("dur", 0L)
                    val br = obj.optInt("br", 0)
                    val tocArr = obj.optJSONArray("toc")
                    val toc = if (tocArr != null && tocArr.length() == 100) {
                        ByteArray(100) { i -> (tocArr.optInt(i, 0) and 0xFF).toByte() }
                    } else null
                    if (totalSize > 16_384L) {
                        val info = Mp3StreamHeaderInfo(
                            totalFileSize = totalSize,
                            audioDataStartByte = dataStart,
                            audioPayloadStartByte = payloadStart,
                            estimatedDurationMs = estDur,
                            xingToc = toc,
                            bitrateBps = br
                        )
                        headerMemoryCache[source] = info
                        return info
                    }
                }
            } catch (_: Exception) {}
        }

        val initialReadSize = 32_768
        val (firstBytes, totalSize) = if (isLocal) {
            val file = File(source)
            if (!file.exists() || file.length() < 16_384L) return null
            val toRead = min(initialReadSize.toLong(), file.length()).toInt()
            val buf = ByteArray(toRead)
            RandomAccessFile(file, "r").use { raf ->
                raf.readFully(buf)
            }
            buf to file.length()
        } else {
            val res = httpFetchRange(source, 0L, (initialReadSize - 1).toLong(), connectTimeoutMs = 5500, readTimeoutMs = 7500)
                ?: return null
            val resolvedSize = when {
                res.totalSizeFromRange > 16_384L -> res.totalSizeFromRange
                knownSizeBytes > 16_384L -> knownSizeBytes
                res.statusCode == 200 && res.bytes.size > 16_384 -> res.bytes.size.toLong()
                else -> return null
            }
            res.bytes to resolvedSize
        }

        if (firstBytes.size < 128) return null

        val id3EndOffset = parseId3v2Size(firstBytes).toLong().coerceIn(0L, totalSize - 128L)

        val frameProbeBaseByte: Long
        val frameProbeBytes: ByteArray
        if (id3EndOffset >= firstBytes.size - 512) {
            frameProbeBaseByte = id3EndOffset
            val endPos = min(id3EndOffset + 16_383L, totalSize - 1L)
            frameProbeBytes = if (isLocal) {
                val len = (endPos - id3EndOffset + 1L).toInt().coerceAtLeast(0)
                if (len < 128) return null
                ByteArray(len).also { buf ->
                    RandomAccessFile(File(source), "r").use { raf ->
                        raf.seek(id3EndOffset)
                        raf.readFully(buf)
                    }
                }
            } else {
                httpFetchRange(source, id3EndOffset, endPos, connectTimeoutMs = 5000, readTimeoutMs = 6500)?.bytes
                    ?: return null
            }
        } else {
            frameProbeBaseByte = 0L
            frameProbeBytes = firstBytes
        }

        val scanStartInBuf = (id3EndOffset - frameProbeBaseByte).toInt().coerceAtLeast(0)
        val firstFrame = findFirstVerifiedMpegFrame(frameProbeBytes, scanStartInBuf)
        val firstFrameByte = if (firstFrame != null) frameProbeBaseByte + firstFrame.offset else id3EndOffset

        var payloadStartByte = firstFrameByte
        var xingToc: ByteArray? = null
        var xingDurMs = 0L
        var bitrateBps = firstFrame?.bitrateBps ?: 0

        if (firstFrame != null) {
            val xingParsed = parseXingOrVbriFrame(frameProbeBytes, firstFrame)
            if (xingParsed != null) {
                payloadStartByte = (firstFrameByte + firstFrame.frameSize).coerceAtMost(totalSize)
                xingToc = xingParsed.toc
                if (xingParsed.framesCount > 0L && firstFrame.sampleRate > 0) {
                    xingDurMs = (xingParsed.framesCount * firstFrame.samplesPerFrame * 1000L) / firstFrame.sampleRate
                }
                val nextFrame = parseMpegFrameAt(frameProbeBytes, firstFrame.offset + firstFrame.frameSize)
                if (nextFrame != null && nextFrame.bitrateBps > 0) {
                    bitrateBps = nextFrame.bitrateBps
                }
            }
        }

        val estDurMs = when {
            xingDurMs > 3000L -> xingDurMs
            knownLengthMs > 3000L -> knownLengthMs
            bitrateBps > 8000 -> ((totalSize - payloadStartByte) * 8000L) / bitrateBps.toLong()
            else -> 0L
        }

        val info = Mp3StreamHeaderInfo(
            totalFileSize = totalSize,
            audioDataStartByte = firstFrameByte,
            audioPayloadStartByte = payloadStartByte,
            estimatedDurationMs = estDurMs,
            xingToc = xingToc,
            bitrateBps = bitrateBps
        )
        headerMemoryCache[source] = info

        runCatching {
            val obj = JSONObject().apply {
                put("src", source)
                put("size", info.totalFileSize)
                put("dataStart", info.audioDataStartByte)
                put("payloadStart", info.audioPayloadStartByte)
                put("dur", info.estimatedDurationMs)
                put("br", info.bitrateBps)
                if (info.xingToc != null) {
                    val arr = JSONArray()
                    for (b in info.xingToc) arr.put(b.toInt() and 0xFF)
                    put("toc", arr)
                }
            }
            prefs.edit().putString(prefKey, obj.toString()).apply()
        }

        return info
    }

    private fun extractCleanMp3Bytes(
        source: String,
        isLocal: Boolean,
        startByte: Long,
        endByte: Long,
        audioPayloadStartByte: Long,
        onFullFileReturned: () -> Unit
    ): ByteArray? {
        val rawBytes: ByteArray = if (isLocal) {
            val srcFile = File(source)
            if (!srcFile.exists()) return null
            val clampedStart = startByte.coerceIn(0L, srcFile.length())
            val clampedEnd = endByte.coerceIn(clampedStart, srcFile.length() - 1L)
            val len = (clampedEnd - clampedStart + 1L).toInt()
            if (len < 4096 || len > MAX_SLICE_BYTES) return null
            ByteArray(len).also { buf ->
                RandomAccessFile(srcFile, "r").use { raf ->
                    raf.seek(clampedStart)
                    raf.readFully(buf)
                }
            }
        } else {
            val res = httpFetchRange(
                urlStr = source,
                startByte = startByte,
                endByte = endByte,
                connectTimeoutMs = 6000,
                readTimeoutMs = 12_000,
                maxBytes = MAX_SLICE_BYTES.toInt()
            ) ?: return null
            if (res.statusCode == 200) {
                if (res.bytes.size > MAX_SLICE_BYTES) return null
                onFullFileReturned()
                val trimOffset = audioPayloadStartByte.toInt().coerceIn(0, res.bytes.size)
                if (trimOffset > 0 && res.bytes.size - trimOffset > 4096) {
                    res.bytes.copyOfRange(trimOffset, res.bytes.size)
                } else {
                    res.bytes
                }
            } else if (res.statusCode == 206) {
                res.bytes
            } else {
                return null
            }
        }

        if (rawBytes.size < 4096) return null

        var scanPos = 0
        var firstAudioFrame = findFirstVerifiedMpegFrame(rawBytes, scanPos) ?: return null
        var guard = 0
        while (guard < 4 && isMetadataHeaderFrame(rawBytes, firstAudioFrame)) {
            scanPos = firstAudioFrame.offset + firstAudioFrame.frameSize
            firstAudioFrame = findFirstVerifiedMpegFrame(rawBytes, scanPos) ?: return null
            guard++
        }

        val startOff = firstAudioFrame.offset
        if (rawBytes.size - startOff < 4096) return null
        return if (startOff == 0) rawBytes else rawBytes.copyOfRange(startOff, rawBytes.size)
    }

    private fun httpFetchRange(
        urlStr: String,
        startByte: Long,
        endByte: Long,
        connectTimeoutMs: Int = 5500,
        readTimeoutMs: Int = 10_000,
        maxBytes: Int = MAX_SLICE_BYTES.toInt()
    ): HttpRangeResult? {
        val now = SystemClock.elapsedRealtime()
        val cachedRedirect = redirectUrlCache[urlStr]?.takeIf { now - it.second < 10 * 60 * 1000L }?.first
        var currentUrl = cachedRedirect ?: urlStr
        val rangeHeader = "bytes=$startByte-$endByte"

        for (hop in 0 until 6) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = connectTimeoutMs
                    readTimeout = readTimeoutMs
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)")
                    setRequestProperty("Range", rangeHeader)
                    setRequestProperty("Accept-Encoding", "identity")
                }
                conn.connect()
                val code = conn.responseCode
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    val loc = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (loc.isNullOrBlank()) return null
                    currentUrl = URL(URL(currentUrl), loc).toString()
                    continue
                }
                if (code != 206 && code != 200) {
                    if (cachedRedirect != null && currentUrl == cachedRedirect) {
                        redirectUrlCache.remove(urlStr)
                        currentUrl = urlStr
                        conn.disconnect()
                        continue
                    }
                    return null
                }

                if (currentUrl != urlStr) {
                    redirectUrlCache[urlStr] = currentUrl to now
                }

                val contentRange = conn.getHeaderField("Content-Range")
                val totalFromRange = parseTotalSizeFromContentRange(contentRange)
                val contentLen = conn.contentLengthLong

                if (code == 200 && contentLen > maxBytes.toLong()) {
                    return null
                }

                val expectedBytes = if (code == 206) {
                    ((endByte - startByte + 1L).coerceAtMost(maxBytes.toLong())).toInt()
                } else if (contentLen > 0L) {
                    contentLen.coerceAtMost(maxBytes.toLong()).toInt()
                } else {
                    maxBytes
                }

                val out = java.io.ByteArrayOutputStream(expectedBytes.coerceIn(4096, 1_048_576))
                val buf = ByteArray(16_384)
                var totalRead = 0
                conn.inputStream.use { input ->
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        if (totalRead + n > maxBytes) {
                            if (code == 200) return null
                            val keep = maxBytes - totalRead
                            if (keep > 0) out.write(buf, 0, keep)
                            break
                        }
                        out.write(buf, 0, n)
                        totalRead += n
                    }
                }
                return HttpRangeResult(
                    statusCode = code,
                    bytes = out.toByteArray(),
                    totalSizeFromRange = totalFromRange,
                    finalUrl = currentUrl
                )
            } catch (_: Exception) {
                if (cachedRedirect != null && currentUrl == cachedRedirect) {
                    redirectUrlCache.remove(urlStr)
                    currentUrl = urlStr
                    continue
                }
                return null
            } finally {
                try { conn?.disconnect() } catch (_: Throwable) {}
            }
        }
        return null
    }

    private fun parseTotalSizeFromContentRange(header: String?): Long {
        if (header.isNullOrBlank()) return 0L
        val slash = header.lastIndexOf('/')
        if (slash < 0 || slash >= header.length - 1) return 0L
        return header.substring(slash + 1).trim().toLongOrNull() ?: 0L
    }

    private fun parseId3v2Size(bytes: ByteArray): Int {
        if (bytes.size < 10) return 0
        if (bytes[0] == 'I'.code.toByte() && bytes[1] == 'D'.code.toByte() && bytes[2] == '3'.code.toByte()) {
            val flags = bytes[5].toInt() and 0xFF
            val hasFooter = (flags and 0x10) != 0
            val size = ((bytes[6].toInt() and 0x7F) shl 21) or
                ((bytes[7].toInt() and 0x7F) shl 14) or
                ((bytes[8].toInt() and 0x7F) shl 7) or
                (bytes[9].toInt() and 0x7F)
            return 10 + size + if (hasFooter) 10 else 0
        }
        return 0
    }

    private fun parseMpegFrameAt(bytes: ByteArray, offset: Int): MpegFrameInfo? {
        if (offset < 0 || offset + 4 > bytes.size) return null
        val b0 = bytes[offset].toInt() and 0xFF
        val b1 = bytes[offset + 1].toInt() and 0xFF
        if (b0 != 0xFF || (b1 and 0xE0) != 0xE0) return null

        val versionId = (b1 ushr 3) and 0x03
        if (versionId == 1) return null
        val layer = (b1 ushr 1) and 0x03
        if (layer != 1) return null // Layer III only

        val b2 = bytes[offset + 2].toInt() and 0xFF
        val bitrateIdx = (b2 ushr 4) and 0x0F
        val srIdx = (b2 ushr 2) and 0x03
        val padding = (b2 ushr 1) and 0x01
        if (bitrateIdx == 0 || bitrateIdx == 15 || srIdx == 3) return null

        val b3 = bytes[offset + 3].toInt() and 0xFF
        val channelMode = (b3 ushr 6) and 0x03

        val bitrateKbps = if (versionId == 3) BITRATE_MPEG1_L3[bitrateIdx] else BITRATE_MPEG2_L3[bitrateIdx]
        if (bitrateKbps <= 0) return null
        val sampleRate = when (versionId) {
            3 -> SAMPLE_RATE_MPEG1[srIdx]
            2 -> SAMPLE_RATE_MPEG2[srIdx]
            0 -> SAMPLE_RATE_MPEG25[srIdx]
            else -> return null
        }
        val samplesPerFrame = if (versionId == 3) 1152 else 576
        val coeff = if (versionId == 3) 144 else 72
        val bitrateBps = bitrateKbps * 1000
        val frameSize = (coeff * bitrateBps) / sampleRate + padding
        if (frameSize < 24 || frameSize > 4096) return null

        return MpegFrameInfo(
            offset = offset,
            frameSize = frameSize,
            versionId = versionId,
            bitrateBps = bitrateBps,
            sampleRate = sampleRate,
            samplesPerFrame = samplesPerFrame,
            channelMode = channelMode
        )
    }

    private fun findFirstVerifiedMpegFrame(
        bytes: ByteArray,
        startOffset: Int,
        searchSpan: Int = 32_768
    ): MpegFrameInfo? {
        val limit = (bytes.size - 12).coerceAtMost(startOffset + searchSpan)
        var i = startOffset.coerceAtLeast(0)
        while (i < limit) {
            if ((bytes[i].toInt() and 0xFF) == 0xFF && (bytes[i + 1].toInt() and 0xE0) == 0xE0) {
                val f1 = parseMpegFrameAt(bytes, i)
                if (f1 != null && i + f1.frameSize + 8 <= bytes.size) {
                    val f2 = parseMpegFrameAt(bytes, i + f1.frameSize)
                    if (f2 != null && f2.versionId == f1.versionId && f2.sampleRate == f1.sampleRate &&
                        i + f1.frameSize + f2.frameSize + 4 <= bytes.size
                    ) {
                        val f3 = parseMpegFrameAt(bytes, i + f1.frameSize + f2.frameSize)
                        if (f3 != null && f3.versionId == f1.versionId && f3.sampleRate == f1.sampleRate) {
                            return f1
                        }
                    }
                }
            }
            i++
        }
        return null
    }

    private data class XingParseResult(
        val framesCount: Long,
        val toc: ByteArray?
    )

    private fun matchAsciiTag(bytes: ByteArray, pos: Int, tag: String): Boolean {
        if (pos < 0 || pos + 4 > bytes.size) return false
        return bytes[pos] == tag[0].code.toByte() &&
            bytes[pos + 1] == tag[1].code.toByte() &&
            bytes[pos + 2] == tag[2].code.toByte() &&
            bytes[pos + 3] == tag[3].code.toByte()
    }

    private fun isMetadataHeaderFrame(bytes: ByteArray, frame: MpegFrameInfo): Boolean {
        val scanEnd = min(frame.offset + frame.frameSize - 4, frame.offset + 52)
        var p = frame.offset + 4
        while (p <= scanEnd) {
            if (matchAsciiTag(bytes, p, "Xing") ||
                matchAsciiTag(bytes, p, "Info") ||
                matchAsciiTag(bytes, p, "VBRI")
            ) {
                return true
            }
            p++
        }
        return false
    }

    private fun parseXingOrVbriFrame(bytes: ByteArray, frame: MpegFrameInfo): XingParseResult? {
        val frameEnd = min(bytes.size, frame.offset + frame.frameSize)
        val scanEnd = min(frameEnd - 8, frame.offset + 52)
        var tagPos = -1
        var isVbri = false
        var p = frame.offset + 4
        while (p <= scanEnd) {
            if (matchAsciiTag(bytes, p, "Xing") || matchAsciiTag(bytes, p, "Info")) {
                tagPos = p
                break
            }
            if (matchAsciiTag(bytes, p, "VBRI")) {
                tagPos = p
                isVbri = true
                break
            }
            p++
        }
        if (tagPos < 0) return null

        if (isVbri) {
            val framesOff = tagPos + 14
            val frames = if (framesOff + 4 <= frameEnd) readUInt32BE(bytes, framesOff) else 0L
            return XingParseResult(framesCount = frames, toc = null)
        }

        if (tagPos + 8 > frameEnd) return XingParseResult(0L, null)
        val flags = readUInt32BE(bytes, tagPos + 4).toInt()
        var cursor = tagPos + 8
        var framesCount = 0L
        if ((flags and 0x01) != 0) {
            if (cursor + 4 > frameEnd) return XingParseResult(0L, null)
            framesCount = readUInt32BE(bytes, cursor)
            cursor += 4
        }
        if ((flags and 0x02) != 0) {
            cursor += 4
        }
        var toc: ByteArray? = null
        if ((flags and 0x04) != 0 && cursor + 100 <= frameEnd) {
            toc = bytes.copyOfRange(cursor, cursor + 100)
        }
        return XingParseResult(framesCount = framesCount, toc = toc)
    }

    private fun readUInt32BE(bytes: ByteArray, offset: Int): Long {
        return ((bytes[offset].toLong() and 0xFFL) shl 24) or
            ((bytes[offset + 1].toLong() and 0xFFL) shl 16) or
            ((bytes[offset + 2].toLong() and 0xFFL) shl 8) or
            (bytes[offset + 3].toLong() and 0xFFL)
    }

    /**
     * Sequentially decodes a local MP3 file into 20ms RMS amplitude buckets via MediaCodec.
     */
    private fun decodeRmsEnvelope20ms(mp3File: File): Pair<FloatArray, Int>? {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        return try {
            extractor.setDataSource(mp3File.absolutePath)
            var audioTrack = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val f = extractor.getTrackFormat(i)
                val mime = f.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    audioTrack = i
                    format = f
                    break
                }
            }
            if (audioTrack < 0 || format == null) return null
            extractor.selectTrack(audioTrack)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: return null

            var sampleRate = if (format.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                format.getInteger(MediaFormat.KEY_SAMPLE_RATE).coerceAtLeast(8000)
            } else 44100
            var channelCount = if (format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                format.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceIn(1, 2)
            } else 1

            codec = MediaCodec.createDecoderByType(mime)
            codec.configure(format, null, null, 0)
            codec.start()

            val rmsBuckets = ArrayList<Float>(12_288)
            var samplesPerBucket = ((sampleRate.toLong() * channelCount.toLong() * RMS_BUCKET_MS.toLong()) / 1000L)
                .toInt().coerceAtLeast(160)
            var bucketSumSq = 0.0
            var bucketCount = 0
            var totalSamples = 0L

            val bufferInfo = MediaCodec.BufferInfo()
            var pcmTemp = ByteArray(16_384)
            var inputDone = false
            var outputDone = false
            val startedAt = SystemClock.elapsedRealtime()

            while (!outputDone) {
                if (SystemClock.elapsedRealtime() - startedAt > 16_000L) {
                    break
                }
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(5000L)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            val sampleSize = extractor.readSampleData(inBuf, 0)
                            if (sampleSize < 0) {
                                codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                inputDone = true
                            } else {
                                val pts = extractor.sampleTime.coerceAtLeast(0L)
                                codec.queueInputBuffer(inIdx, 0, sampleSize, pts, 0)
                                extractor.advance()
                            }
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(bufferInfo, 5000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val outFmt = codec.outputFormat
                        if (outFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                            sampleRate = outFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE).coerceAtLeast(8000)
                        }
                        if (outFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                            channelCount = outFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceIn(1, 2)
                        }
                        samplesPerBucket = ((sampleRate.toLong() * channelCount.toLong() * RMS_BUCKET_MS.toLong()) / 1000L)
                            .toInt().coerceAtLeast(160)
                    }
                    outIdx >= 0 -> {
                        val size = bufferInfo.size
                        if (size >= 2) {
                            val outBuf = codec.getOutputBuffer(outIdx)
                            if (outBuf != null) {
                                if (pcmTemp.size < size) {
                                    pcmTemp = ByteArray(size)
                                }
                                outBuf.position(bufferInfo.offset)
                                outBuf.limit(bufferInfo.offset + size)
                                outBuf.get(pcmTemp, 0, size)

                                var bIdx = 0
                                val evenSize = size and 0xFFFFFFFE.toInt()
                                while (bIdx < evenSize) {
                                    val sample = ((pcmTemp[bIdx].toInt() and 0xFF) or (pcmTemp[bIdx + 1].toInt() shl 8)).toShort()
                                    val norm = sample.toDouble() / 32768.0
                                    bucketSumSq += norm * norm
                                    bucketCount++
                                    totalSamples++
                                    if (bucketCount >= samplesPerBucket) {
                                        rmsBuckets.add(sqrt(bucketSumSq / bucketCount.toDouble()).toFloat())
                                        bucketSumSq = 0.0
                                        bucketCount = 0
                                    }
                                    bIdx += 2
                                }
                            }
                        }
                        codec.releaseOutputBuffer(outIdx, false)
                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            outputDone = true
                        }
                    }
                }
            }

            if (bucketCount > samplesPerBucket / 4) {
                rmsBuckets.add(sqrt(bucketSumSq / bucketCount.toDouble()).toFloat())
            }
            val durationMs = ((totalSamples * 1000L) / (sampleRate.toLong() * channelCount.toLong()).coerceAtLeast(1L)).toInt()
            if (rmsBuckets.isEmpty() || durationMs <= 0) return null

            val arr = FloatArray(rmsBuckets.size) { rmsBuckets[it] }
            arr to durationMs
        } catch (e: Exception) {
            Log.w(TAG, "MediaCodec RMS decode failed: ${e.message}")
            null
        } finally {
            try { codec?.stop() } catch (_: Throwable) {}
            try { codec?.release() } catch (_: Throwable) {}
            try { extractor.release() } catch (_: Throwable) {}
        }
    }

    /**
     * Detects natural Waqf/breath silence pauses using smoothed RMS + p05 true-silence floor,
     * adapting sensitivity automatically if pauses are sparse on tape-compressed recordings.
     */
    private fun detectWaqfPauses(rawRms: FloatArray, bucketMs: Int, decodedDurMs: Int): List<WaqfPause> {
        if (rawRms.size < 20) return emptyList()

        val rms = FloatArray(rawRms.size) { i ->
            val a = if (i > 0) rawRms[i - 1] else rawRms[i]
            val b = rawRms[i]
            val c = if (i < rawRms.lastIndex) rawRms[i + 1] else rawRms[i]
            (0.25f * a) + (0.50f * b) + (0.25f * c)
        }

        val sorted = rms.filter { it > 0.0002f }.sorted()
        if (sorted.size < 20) return emptyList()

        val p05 = sorted[(sorted.size * 0.05f).toInt().coerceIn(0, sorted.lastIndex)]
        val p80 = sorted[(sorted.size * 0.80f).toInt().coerceIn(0, sorted.lastIndex)]
        if (p80 <= p05 * 1.25f) return emptyList()

        fun scanAtRatio(ratio: Float, minPauseMs: Int): List<WaqfPause> {
            val silenceThresh = (p05 + (p80 - p05) * ratio).coerceIn(0.004f, p80 * 0.35f)
            val breathPeakCeiling = (silenceThresh * 2.2f).coerceAtMost(p80 * 0.45f)
            val isSilent = BooleanArray(rms.size) { idx -> rms[idx] <= silenceThresh }

            val maxBridgeBuckets = (140 / bucketMs).coerceAtLeast(1)
            var i = 0
            while (i < isSilent.size) {
                if (!isSilent[i]) {
                    val runStart = i
                    var peak = 0f
                    while (i < isSilent.size && !isSilent[i]) {
                        if (rms[i] > peak) peak = rms[i]
                        i++
                    }
                    val runEnd = i
                    val runLen = runEnd - runStart
                    if (runStart > 0 && runEnd < isSilent.size && runLen <= maxBridgeBuckets && peak <= breathPeakCeiling) {
                        for (k in runStart until runEnd) isSilent[k] = true
                    }
                } else {
                    i++
                }
            }

            val minPauseBuckets = (minPauseMs / bucketMs).coerceAtLeast(5)
            val out = ArrayList<WaqfPause>()
            var idx = 0
            while (idx < isSilent.size) {
                if (isSilent[idx]) {
                    val start = idx
                    while (idx < isSilent.size && isSilent[idx]) idx++
                    val end = idx
                    val len = end - start
                    if (start > 2 && end < isSilent.size - 2 && len >= minPauseBuckets) {
                        out.add(WaqfPause(start * bucketMs, end * bucketMs, len * bucketMs))
                    }
                } else {
                    idx++
                }
            }
            return out
        }

        var pauses = scanAtRatio(0.105f, 120)
        val minReasonable = (decodedDurMs / 20_000).coerceAtLeast(2)
        if (pauses.size < minReasonable) {
            val relaxed = scanAtRatio(0.165f, 110)
            if (relaxed.size > pauses.size) pauses = relaxed
        }
        return pauses
    }

    private data class DpAlignmentResult(
        val startMs: Int,
        val endMs: Int,
        val ayahTimings: List<AyahTimingWindow>,
        val highConfidence: Boolean
    )

    private data class HypothesisEval(
        val avgErr: Float,
        val score: Float,
        val result: DpAlignmentResult
    )

    private fun alignPageBoundariesByDp(
        rms: FloatArray,
        pauses: List<WaqfPause>,
        decodedDurMs: Int,
        fullTimings: List<AyahTimingWindow>,
        qasrModel: SurahQasrTimingModel,
        segAyahs: List<Int>,
        firstAyah: Int,
        lastAyah: Int,
        isLastAyahOfSurah: Boolean,
        sliceAnchoredAtSurahStart: Boolean,
        sliceApproxStartMs: Int
    ): DpAlignmentResult? {
        if (pauses.isEmpty()) return null

        val totalAyahs = fullTimings.size

        var firstVoiceBucket = 0
        val voiceFloor = rms.maxOrNull()?.let { (it * 0.08f).coerceIn(0.008f, 0.06f) } ?: 0.015f
        while (firstVoiceBucket < rms.size - 1 && rms[firstVoiceBucket] < voiceFloor) {
            firstVoiceBucket++
        }
        val firstVoiceMs = (firstVoiceBucket * RMS_BUCKET_MS).coerceAtMost(decodedDurMs / 4)

        val boundaries = ArrayList<WaqfPause>(pauses.size + 2)
        boundaries.add(WaqfPause(startMs = 0, endMs = firstVoiceMs, durationMs = 1000))
        boundaries.addAll(pauses)
        boundaries.add(WaqfPause(startMs = decodedDurMs, endMs = decodedDurMs, durationMs = 1000))

        val bCount = boundaries.size
        val lastBoundaryIdx = bCount - 1

        // Build suffix boundary ctxEnd up to 2 verses past lastAyah that fit inside slice
        var ctxEnd = lastAyah
        while (ctxEnd < totalAyahs && ctxEnd < lastAyah + 2) {
            val nextEnd = fullTimings.getOrNull(ctxEnd)?.endTimeMs ?: break
            if (nextEnd - sliceApproxStartMs <= decodedDurMs + 8000) {
                ctxEnd++
            } else break
        }
        ctxEnd = ctxEnd.coerceAtLeast(firstAyah)

        // Generate start-anchor hypotheses:
        // When anchored at 00:00, Ayah 1 MUST be included cleanly.
        // On mid-Surah pages, test A-2, A-1, AND A directly so clipped pre-padding can NEVER push Line 1 forward!
        val candidateCtxStarts = if (sliceAnchoredAtSurahStart) {
            buildList {
                add(1)
                if (firstAyah >= 4) {
                    add(firstAyah - 2)
                    add(firstAyah - 1)
                    add(firstAyah)
                }
            }.distinct()
        } else {
            buildList {
                if (firstAyah >= 3) add(firstAyah - 2)
                if (firstAyah >= 2) add(firstAyah - 1)
                add(firstAyah)
            }.distinct()
        }

        val paceMultipliers = if (sliceAnchoredAtSurahStart) {
            floatArrayOf(0.82f, 0.93f, 1.02f, 1.14f)
        } else {
            floatArrayOf(0.80f, 0.90f, 1.00f, 1.10f, 1.20f)
        }

        val evals = ArrayList<HypothesisEval>(candidateCtxStarts.size * paceMultipliers.size)

        for (ctxStart in candidateCtxStarts) {
            val kVerses = ctxEnd - ctxStart + 1
            if (kVerses <= 0) continue

            val baseExpectedDurs = FloatArray(kVerses) { v ->
                val ayahIdx = (ctxStart - 1) + v
                val w = fullTimings.getOrNull(ayahIdx)
                if (w != null) (w.endTimeMs - w.startTimeMs).toFloat().coerceAtLeast(800f) else 4500f
            }
            val expectedWaqfs = IntArray(kVerses) { v ->
                val ayahIdx = (ctxStart - 1) + v
                qasrModel.internalWaqfCounts.getOrElse(ayahIdx) { 0 }
            }

            // Slight bonus for longer context windows (more fingerprint constraints when all fit cleanly)
            val contextPrefixVerses = (firstAyah - ctxStart).coerceAtLeast(0)
            val contextBonus = -(contextPrefixVerses * 0.03f)

            for (pace in paceMultipliers) {
                val expectedDurs = FloatArray(kVerses) { v ->
                    (baseExpectedDurs[v] * pace).coerceAtLeast(750f)
                }

                val inf = 1e9f
                val dp = Array(kVerses + 1) { FloatArray(bCount) { inf } }
                val prevB = Array(kVerses + 1) { IntArray(bCount) { -1 } }

                if (sliceAnchoredAtSurahStart && ctxStart == 1) {
                    dp[0][0] = 0f
                    // If recording has separate Isti'adha or Basmalah before Ayah 1, allow starting after that initial pause
                    val maxAnchorSkipMs = if (qasrModel.surahId != 1 && qasrModel.surahId != 9) 13_500 else 9_000
                    for (j in 1 until lastBoundaryIdx) {
                        if (boundaries[j].endMs <= maxAnchorSkipMs) {
                            dp[0][j] = 0.20f
                        } else break
                    }
                } else {
                    val expCtxStartInSlice = (fullTimings[ctxStart - 1].startTimeMs - sliceApproxStartMs)
                    val searchRadiusMs = max(75_000, decodedDurMs / 2)
                    for (j in 0 until lastBoundaryIdx) {
                        val t = boundaries[j].endMs
                        val diff = abs(t - expCtxStartInSlice)
                        if (diff <= searchRadiusMs) {
                            val distCost = 0.08f * (diff.toFloat() / 15_000f)
                            val pauseBonus = when {
                                j == 0 -> 0.22f
                                boundaries[j].durationMs >= 520 -> -0.15f
                                boundaries[j].durationMs >= 360 -> -0.06f
                                else -> 0.10f
                            }
                            dp[0][j] = distCost + pauseBonus
                        }
                    }
                }

                for (v in 0 until kVerses) {
                    val ayahNum = ctxStart + v
                    val isVeryLastVerse = (ayahNum == totalAyahs)
                    val baseDur = expectedDurs[v]
                    val isShortCleanVerse = (baseDur < 7200f && expectedWaqfs[v] == 0 && !(ayahNum == 1 && qasrModel.surahId != 1 && qasrModel.surahId != 9))

                    for (i in 0 until lastBoundaryIdx) {
                        val baseCost = dp[v][i]
                        if (baseCost >= inf * 0.5f) continue
                        val startT = boundaries[i].endMs

                        // If Ayah 1 skipped a separate Isti'adha/Basmalah at boundary i > 0, adjust Ayah 1's expected duration
                        val dExp = if (sliceAnchoredAtSurahStart && ayahNum == 1 && i > 0 && qasrModel.surahId != 1 && qasrModel.surahId != 9) {
                            (baseDur - boundaries[i].startMs.toFloat().coerceAtMost(baseDur * 0.65f))
                                .coerceAtLeast(2200f)
                        } else {
                            baseDur
                        }

                        val minObs = if (sliceAnchoredAtSurahStart && ayahNum == 1 && i == 0 && qasrModel.surahId != 1 && qasrModel.surahId != 9) {
                            max(3800, (dExp * 0.62f).toInt())
                        } else if (expectedWaqfs[v] == 0) {
                            (dExp * 0.56f).toInt().coerceAtLeast(850)
                        } else {
                            (dExp * 0.50f).toInt().coerceAtLeast(1050)
                        }
                        val maxObs = (dExp * 1.85f + 3500f).toInt()

                        val expCumEndMs = if (sliceAnchoredAtSurahStart && ctxStart == 1) {
                            (fullTimings.getOrNull(ayahNum - 1)?.endTimeMs?.toFloat() ?: 0f) * pace
                        } else 0f

                        var skippedMajorPauses = 0
                        for (j in (i + 1)..lastBoundaryIdx) {
                            val endT = if (j == lastBoundaryIdx) decodedDurMs else boundaries[j].endMs
                            val dObs = endT - startT
                            if (dObs > maxObs) break

                            if (dObs >= minObs) {
                                val ratioErr = abs(ln(dObs.toFloat() / dExp))
                                val durCost = (3.2f * ratioErr * ratioErr) + (1.0f * ratioErr)

                                val pauseCost = if (j == lastBoundaryIdx) {
                                    // Never end a mid-Surah verse at the padded slice EOF unless it truly is the last verse of the Surah
                                    if (isVeryLastVerse) -0.25f else 4.50f
                                } else {
                                    when {
                                        boundaries[j].durationMs >= 580 -> -0.22f
                                        boundaries[j].durationMs >= 380 -> -0.12f
                                        boundaries[j].durationMs >= 240 -> 0.02f
                                        boundaries[j].durationMs >= 160 -> 0.16f
                                        else -> 0.30f
                                    }
                                }

                                val skipCost = if (isShortCleanVerse && skippedMajorPauses > 0) {
                                    skippedMajorPauses * 0.30f
                                } else {
                                    0f
                                }

                                // Anchor cumulative elapsed time from 00:00 (allowing up to 11s Isti'adha/intro slack)
                                val cumTimeCost = if (sliceAnchoredAtSurahStart && ctxStart == 1 && expCumEndMs > 0f && ayahNum >= 2) {
                                    val slack = max(7500f, expCumEndMs * 0.16f)
                                    val cumDiff = abs(endT.toFloat() - expCumEndMs)
                                    if (cumDiff > slack) {
                                        val excessRatio = (cumDiff - slack) / max(8000f, expCumEndMs * 0.25f)
                                        (0.65f * excessRatio * excessRatio).coerceAtMost(3.5f)
                                    } else 0f
                                } else 0f

                                val totalCost = baseCost + durCost + pauseCost + skipCost + cumTimeCost
                                if (totalCost < dp[v + 1][j]) {
                                    dp[v + 1][j] = totalCost
                                    prevB[v + 1][j] = i
                                }
                            }

                            if (j < lastBoundaryIdx && boundaries[j].durationMs >= 580) {
                                skippedMajorPauses++
                            }
                        }
                    }
                }

                var bestEndJ = -1
                var bestEndCost = inf
                val preferFinalEof = (ctxEnd == totalAyahs)
                val maxAllowedEndJ = if (preferFinalEof) lastBoundaryIdx else (lastBoundaryIdx - 1).coerceAtLeast(1)
                for (j in 1..maxAllowedEndJ) {
                    val c = dp[kVerses][j]
                    if (c < bestEndCost) {
                        if (preferFinalEof && j != lastBoundaryIdx && dp[kVerses][lastBoundaryIdx] < inf * 0.5f) {
                            continue
                        }
                        bestEndCost = c
                        bestEndJ = j
                    }
                }
                if (bestEndJ < 0 && preferFinalEof && dp[kVerses][lastBoundaryIdx] < inf * 0.5f) {
                    bestEndJ = lastBoundaryIdx
                    bestEndCost = dp[kVerses][lastBoundaryIdx]
                }

                if (bestEndJ >= 0 && bestEndCost < inf * 0.5f) {
                    val path = IntArray(kVerses + 1)
                    var cur = bestEndJ
                    var validPath = true
                    for (v in kVerses downTo 0) {
                        path[v] = cur
                        if (v > 0) {
                            cur = prevB[v][cur]
                            if (cur < 0) {
                                validPath = false
                                break
                            }
                        }
                    }
                    if (!validPath) continue

                    var sumRatioErr = 0f
                    for (v in 0 until kVerses) {
                        val b0 = path[v]
                        val b1 = path[v + 1]
                        val baseDur = expectedDurs[v]
                        val dExp = if (sliceAnchoredAtSurahStart && (ctxStart + v) == 1 && b0 > 0 && qasrModel.surahId != 1 && qasrModel.surahId != 9) {
                            (baseDur - boundaries[b0].startMs.toFloat().coerceAtMost(baseDur * 0.72f)).coerceAtLeast(1600f)
                        } else {
                            baseDur
                        }
                        val dObs = (boundaries[b1].endMs - boundaries[b0].endMs).coerceAtLeast(1)
                        sumRatioErr += abs(ln(dObs.toFloat() / dExp))
                    }
                    val avgErr = sumRatioErr / kVerses.coerceAtLeast(1)

                    val firstIdxInCtx = (firstAyah - ctxStart).coerceIn(0, kVerses - 1)
                    val lastIdxInCtx = (lastAyah - ctxStart).coerceIn(firstIdxInCtx, kVerses - 1)

                    val startB = boundaries[path[firstIdxInCtx]]
                    val endB = boundaries[path[lastIdxInCtx + 1]]

                    val alignedStartMs = if (firstAyah == 1 && sliceAnchoredAtSurahStart) {
                        0
                    } else {
                        (startB.endMs - 65).coerceIn(0, (decodedDurMs - 1200).coerceAtLeast(0))
                    }
                    val alignedEndMs = if (isLastAyahOfSurah) {
                        decodedDurMs
                    } else {
                        // Stop cleanly inside the silent Waqf gap after lastAyah so the next page's first word NEVER bleeds in
                        val safeGapStop = if (endB.endMs > endB.startMs) {
                            val intoPause = (endB.durationMs * 0.35f).toInt().coerceIn(45, 110)
                            (endB.startMs + intoPause).coerceAtMost(endB.endMs - 20)
                        } else {
                            endB.startMs + 60
                        }
                        safeGapStop.coerceIn(alignedStartMs + 1000, decodedDurMs)
                    }

                    val expectedSpanMs = (fullTimings[lastAyah - 1].endTimeMs - fullTimings[firstAyah - 1].startTimeMs).coerceAtLeast(1500)
                    val spanSane = !sliceAnchoredAtSurahStart || (
                        (alignedEndMs - alignedStartMs) >= (expectedSpanMs * 0.62f).toInt() &&
                            (firstAyah <= 2 || alignedStartMs >= (fullTimings[firstAyah - 1].startTimeMs * 0.58f).toInt())
                        )

                    if (alignedEndMs > alignedStartMs + 1000 && avgErr <= 0.62f && spanSane) {
                        val relativeTimings = ArrayList<AyahTimingWindow>(segAyahs.size)
                        for (a in segAyahs) {
                            val idx = a - ctxStart
                            if (idx in 0 until kVerses) {
                                val aStart = if (a == firstAyah) alignedStartMs else (boundaries[path[idx]].endMs - 50).coerceIn(alignedStartMs, alignedEndMs)
                                val bNext = boundaries[path[idx + 1]]
                                val aEnd = if (a == lastAyah) {
                                    alignedEndMs
                                } else {
                                    val intoGap = (bNext.durationMs * 0.4f).toInt().coerceIn(40, 120)
                                    (bNext.startMs + intoGap).coerceIn(aStart + 250, alignedEndMs)
                                }
                                relativeTimings.add(AyahTimingWindow(ayah = a, startTimeMs = aStart, endTimeMs = aEnd))
                            }
                        }
                        val pacePenalty = abs(pace - 1.00f) * 0.55f
                        val normalizedMeanScore = (bestEndCost / kVerses.toFloat()) + contextBonus + pacePenalty
                        evals.add(
                            HypothesisEval(
                                avgErr = avgErr,
                                score = normalizedMeanScore,
                                result = DpAlignmentResult(
                                    startMs = alignedStartMs,
                                    endMs = alignedEndMs,
                                    ayahTimings = relativeTimings,
                                    highConfidence = avgErr <= 0.28f
                                )
                            )
                        )
                    }
                }
            }
        }

        val bestEval = evals.minByOrNull { it.score }
        if (bestEval != null) {
            return bestEval.result
        }

        // Fallback inside clean Xing-free slice: snap to crisp Waqf pause near expected start and shift end accordingly
        val expectedStartInSlice = if (firstAyah == 1 && sliceAnchoredAtSurahStart) {
            0
        } else {
            (fullTimings[firstAyah - 1].startTimeMs - sliceApproxStartMs).coerceIn(0, (decodedDurMs - 1500).coerceAtLeast(0))
        }
        val expectedPageSpanMs = (fullTimings[lastAyah - 1].endTimeMs - fullTimings[firstAyah - 1].startTimeMs).coerceAtLeast(2000)

        val snappedStartMs = if (firstAyah == 1 && sliceAnchoredAtSurahStart) {
            0
        } else {
            val startTarget = if (sliceAnchoredAtSurahStart) expectedStartInSlice else (expectedStartInSlice - 1200).coerceAtLeast(0)
            val searchMin = (expectedStartInSlice - if (sliceAnchoredAtSurahStart) 9_000 else 20_000).coerceAtLeast(0)
            val searchMax = expectedStartInSlice + 7_500
            val bestStartPause = pauses
                .filter { it.durationMs >= 260 && it.endMs in searchMin..searchMax }
                .minByOrNull { abs(it.endMs - startTarget) - (it.durationMs * 2) }
            if (bestStartPause != null) {
                (bestStartPause.endMs - 65).coerceIn(0, (decodedDurMs - 1500).coerceAtLeast(0))
            } else {
                startTarget.coerceIn(0, (decodedDurMs - 1500).coerceAtLeast(0))
            }
        }

        val shiftedExpectedEndInSlice = (snappedStartMs + expectedPageSpanMs).coerceIn(snappedStartMs + 1500, decodedDurMs)
        val snappedEndMs = if (isLastAyahOfSurah) {
            decodedDurMs
        } else {
            val bestEndPause = pauses
                .filter { it.durationMs >= 260 && it.startMs in (shiftedExpectedEndInSlice - 12_000)..(shiftedExpectedEndInSlice + 10_000) }
                .minByOrNull { abs(it.startMs - shiftedExpectedEndInSlice) - (it.durationMs * 2) }
            if (bestEndPause != null) {
                val intoGap = (bestEndPause.durationMs * 0.35f).toInt().coerceIn(45, 110)
                (bestEndPause.startMs + intoGap)
                    .coerceAtMost(bestEndPause.endMs - 20)
                    .coerceIn(snappedStartMs + 1500, decodedDurMs)
            } else {
                shiftedExpectedEndInSlice.coerceIn(snappedStartMs + 1500, decodedDurMs)
            }
        }

        val fallbackTimings = segAyahs.mapIndexed { idx, a ->
            val span = (snappedEndMs - snappedStartMs).coerceAtLeast(1000)
            val s = snappedStartMs + ((span.toLong() * idx) / segAyahs.size.coerceAtLeast(1)).toInt()
            val e = if (idx == segAyahs.lastIndex) snappedEndMs else snappedStartMs + ((span.toLong() * (idx + 1)) / segAyahs.size.coerceAtLeast(1)).toInt()
            AyahTimingWindow(ayah = a, startTimeMs = s, endTimeMs = e.coerceAtLeast(s + 250))
        }

        return DpAlignmentResult(
            startMs = snappedStartMs,
            endMs = snappedEndMs,
            ayahTimings = fallbackTimings,
            highConfidence = false
        )
    }

    private fun pruneSliceCache(dir: File, keepFile: File) {
        runCatching {
            val files = dir.listFiles { f -> f.isFile && f.name.endsWith(".mp3") } ?: return
            if (files.size <= MAX_CACHED_SLICE_FILES) return
            val sorted = files.sortedBy { it.lastModified() }
            var excess = sorted.size - MAX_CACHED_SLICE_FILES
            for (f in sorted) {
                if (excess <= 0) break
                if (f.absolutePath == keepFile.absolutePath) continue
                if (f.delete()) excess--
            }
        }
    }
}
