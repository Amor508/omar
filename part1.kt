package com.example.audio
import android.util.Log

import android.content.Context
import android.content.res.AssetFileDescriptor
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.PowerManager
import com.example.R
import com.example.model.SoundCategory
import com.example.model.SoundType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class IslamicAudioEngine(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    private var mediaPlayer: MediaPlayer? = null
    private var currentAfd: AssetFileDescriptor? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var wakeLock: PowerManager.WakeLock? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentlyPlayingSound = MutableStateFlow<SoundType?>(null)
    val currentlyPlayingSound: StateFlow<SoundType?> = _currentlyPlayingSound.asStateFlow()

    @Synchronized
    fun playSound(soundType: SoundType, volume: Float = 1.0f) {
        if (soundType == SoundType.MUTE) {
            stopSound()
            return
        }

        // If already playing this exact sound, avoid interrupting and restarting
        if (_isPlaying.value && _currentlyPlayingSound.value == soundType && mediaPlayer?.isPlaying == true) {
            return
        }

        stopSound()

        val am = audioManager
        if (am != null && soundType.category != SoundCategory.ATHAN && soundType.category != SoundCategory.IQAMA) {
            val ringerMode = am.ringerMode
            if (ringerMode == AudioManager.RINGER_MODE_SILENT) {
                return
            }
        }

        val rawResId = getRawResourceForSound(soundType)

        try {
            val audioAttributes = buildAudioAttributesForCategory(soundType.category)
            requestAudioFocusForCategory(soundType.category, audioAttributes)

            // Acquire Partial WakeLock to guarantee the CPU does not sleep during long Adhan files
            try {
                wakeLock?.release()
                wakeLock = powerManager?.newWakeLock(
                    PowerManager.PARTIAL_WAKE_LOCK,
                    "omar:IslamicAudioEngineWakeLock"
                )?.apply {
                    setReferenceCounted(false)
                    acquire(15 * 60 * 1000L) // 15 minutes max safeguard
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            val mp = MediaPlayer()
            mp.setWakeMode(context.applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
            mp.setAudioAttributes(audioAttributes)

            var loadedFromDataSource = false

            // 1. Prioritize bundled local raw resource (Instant & 100% Offline Guaranteed)
            if (rawResId != null) {
                    try { // ... } catch {
                // Resource found
                try {
                    val afd = context.resources.openRawResourceFd(rawResId)
                    if (afd != null) {
                        currentAfd = afd
                        mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        loadedFromDataSource = true
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            // 2. Check cached file if raw resource is not bundled
            val soundCacheDir = java.io.File(context.cacheDir, "downloaded_sounds").apply { mkdirs() }
            val cachedFile = java.io.File(soundCacheDir, "${soundType.id}.mp3")
