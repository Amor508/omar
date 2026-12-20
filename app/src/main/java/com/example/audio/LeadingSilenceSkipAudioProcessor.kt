package com.example.audio

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import kotlin.math.abs

/**
 * Lightweight, pass-through-by-default AudioProcessor that trims dead silence ONLY at the very
 * beginning after a page seek (up to [maxSkipMs]). As soon as voice energy is detected, it disarms
 * immediately so all Tajweed waqf pauses during recitation remain 100% untouched.
 */
@OptIn(UnstableApi::class)
class LeadingSilenceSkipAudioProcessor : BaseAudioProcessor() {

    @Volatile
    private var armed: Boolean = false

    @Volatile
    private var maxSkipBytes: Long = 0L

    private var skippedBytes: Long = 0L
    private var speechConsecutiveBytes: Long = 0L
    private var pendingMaxSkipMs: Long = 0L

    // ~ -38 dBFS for 16-bit signed PCM (quiet enough to catch gentle consonants like ف/س/ه,
    // high enough to ignore tape hiss on 1970s Sawt Al-Qahira recordings)
    private val speechAmplitudeThreshold = 420

    fun arm(maxSkipMs: Long = 2800L) {
        pendingMaxSkipMs = maxSkipMs.coerceIn(0L, 6000L)
        skippedBytes = 0L
        speechConsecutiveBytes = 0L
        armed = pendingMaxSkipMs > 0L
        recomputeMaxSkipBytes()
    }

    fun disarm() {
        armed = false
        skippedBytes = 0L
        speechConsecutiveBytes = 0L
    }

    private fun recomputeMaxSkipBytes() {
        val bytesPerSec = inputAudioFormat.sampleRate.toLong() *
            inputAudioFormat.channelCount.toLong() * 2L
        maxSkipBytes = if (bytesPerSec > 0L) {
            (bytesPerSec * pendingMaxSkipMs) / 1000L
        } else {
            0L
        }
    }

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT) {
            return AudioProcessor.AudioFormat.NOT_SET
        }
        return inputAudioFormat
    }

    override fun onFlush() {
        skippedBytes = 0L
        speechConsecutiveBytes = 0L
        recomputeMaxSkipBytes()
    }

    override fun onReset() {
        armed = false
        skippedBytes = 0L
        speechConsecutiveBytes = 0L
        maxSkipBytes = 0L
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val startPos = inputBuffer.position()
        val limit = inputBuffer.limit()
        val remaining = limit - startPos
        if (remaining <= 0) return

        if (!armed || inputAudioFormat.encoding != C.ENCODING_PCM_16BIT) {
            val out = replaceOutputBuffer(remaining)
            out.put(inputBuffer)
            out.flip()
            return
        }

        val frameSize = (inputAudioFormat.channelCount * 2).coerceAtLeast(2)
        val minSpeechBytes = ((inputAudioFormat.sampleRate * frameSize) / 40).coerceAtLeast(frameSize * 4) // ~25ms

        var scanPos = startPos
        var speechDetectedAt = -1

        // Scan in ~10ms windows to detect the onset of Sheikh Al-Husary's voice
        val windowBytes = ((inputAudioFormat.sampleRate / 100) * frameSize).coerceAtLeast(frameSize)
        while (scanPos + frameSize <= limit) {
            val winEnd = (scanPos + windowBytes).coerceAtMost(limit)
            var peak = 0
            var p = scanPos
            while (p + 1 < winEnd) {
                val lo = inputBuffer.get(p).toInt() and 0xFF
                val hi = inputBuffer.get(p + 1).toInt()
                val sample = (hi shl 8) or lo
                val a = abs(sample)
                if (a > peak) peak = a
                p += 2
            }

            val chunkLen = winEnd - scanPos
            if (peak >= speechAmplitudeThreshold) {
                speechConsecutiveBytes += chunkLen
                if (speechConsecutiveBytes >= minSpeechBytes) {
                    // Keep a small ~20ms natural attack cushion before detected speech
                    speechDetectedAt = (scanPos - windowBytes * 2).coerceAtLeast(startPos)
                    break
                }
            } else {
                speechConsecutiveBytes = 0L
                skippedBytes += chunkLen
                if (maxSkipBytes > 0L && skippedBytes >= maxSkipBytes) {
                    speechDetectedAt = winEnd
                    break
                }
            }
            scanPos = winEnd
        }

        if (speechDetectedAt >= 0) {
            // Voice started (or max skip reached): disarm permanently until next seek
            armed = false
            inputBuffer.position(speechDetectedAt)
            val passBytes = limit - speechDetectedAt
            if (passBytes > 0) {
                val out = replaceOutputBuffer(passBytes)
                out.put(inputBuffer)
                out.flip()
            } else {
                inputBuffer.position(limit)
            }
        } else {
            // Entire buffer was leading silence — drop it cleanly
            inputBuffer.position(limit)
        }
    }
}
