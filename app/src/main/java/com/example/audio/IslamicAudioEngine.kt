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

    private val _currentPositionMs = MutableStateFlow(0L)
    val currentPositionMs: StateFlow<Long> = _currentPositionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _isNotificationOnlyPlayback = MutableStateFlow(false)
    val isNotificationOnlyPlayback: StateFlow<Boolean> = _isNotificationOnlyPlayback.asStateFlow()

    private var lastVolume: Float = 1.0f
    private var playbackStartedAtElapsedMs: Long = 0L
    private var lastManualVolumeAdjustElapsedMs: Long = 0L
    private var isVolumeReceiverRegistered: Boolean = false
    private var spokenCallTts: android.speech.tts.TextToSpeech? = null
    @Volatile
    private var spokenCallTtsReady: Boolean = false
    @Volatile
    private var spokenCallTtsArabicSupported: Boolean = false
    @Volatile
    private var spokenCallAlreadyPlayedForCurrentUtterance: Boolean = false
    private val ttsSafetyTimeoutRunnable = Runnable {
        try {
            stopSpokenCallTtsSafely()
            if (!startNextChainedStepIfQueued() && mediaPlayer == null && _isPlaying.value) {
                stopSound()
            }
        } catch (_: Throwable) {}
    }

    private fun prewarmSpokenCallTts() {
        if (spokenCallTts != null) return
        try {
            spokenCallTts = android.speech.tts.TextToSpeech(context.applicationContext) { status ->
                if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                    try {
                        val tts = spokenCallTts ?: return@TextToSpeech
                        val egRes = tts.setLanguage(java.util.Locale("ar", "EG"))
                        val arSupported = egRes != android.speech.tts.TextToSpeech.LANG_MISSING_DATA &&
                            egRes != android.speech.tts.TextToSpeech.LANG_NOT_SUPPORTED
                        val finalSupported = if (arSupported) {
                            true
                        } else {
                            val arRes = tts.setLanguage(java.util.Locale("ar"))
                            arRes != android.speech.tts.TextToSpeech.LANG_MISSING_DATA &&
                                arRes != android.speech.tts.TextToSpeech.LANG_NOT_SUPPORTED
                        }
                        spokenCallTtsArabicSupported = finalSupported
                        spokenCallTtsReady = true
                        tts.setSpeechRate(0.88f)
                        tts.setPitch(0.96f)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            tts.setAudioAttributes(
                                AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_ALARM)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                    .build()
                            )
                        }
                    } catch (_: Throwable) {
                        spokenCallTtsReady = false
                        spokenCallTtsArabicSupported = false
                    }
                }
            }
        } catch (_: Throwable) {
            spokenCallTts = null
        }
    }

    private fun stopSpokenCallTtsSafely() {
        try {
            progressHandler.removeCallbacks(ttsSafetyTimeoutRunnable)
            spokenCallTts?.stop()
        } catch (_: Throwable) {}
    }

    private fun speakImmediateCallAfterIntro(
        spokenText: String,
        volume: Float,
        onFinished: () -> Unit
    ): Boolean {
        val tts = spokenCallTts
        if (tts == null || !spokenCallTtsReady || !spokenCallTtsArabicSupported) {
            return false
        }
        return try {
            val utteranceId = "omar_pre_adhan_${System.currentTimeMillis()}"
            tts.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                override fun onStart(id: String?) {}
                override fun onDone(id: String?) {
                    progressHandler.removeCallbacks(ttsSafetyTimeoutRunnable)
                    progressHandler.post { onFinished() }
                }
                @Deprecated("Deprecated in Java")
                override fun onError(id: String?) {
                    progressHandler.removeCallbacks(ttsSafetyTimeoutRunnable)
                    progressHandler.post { onFinished() }
                }
                override fun onError(id: String?, errorCode: Int) {
                    progressHandler.removeCallbacks(ttsSafetyTimeoutRunnable)
                    progressHandler.post { onFinished() }
                }
            })
            val params = android.os.Bundle().apply {
                putFloat(android.speech.tts.TextToSpeech.Engine.KEY_PARAM_VOLUME, volume.coerceIn(0.25f, 1.0f))
                putInt(android.speech.tts.TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_ALARM)
            }
            val result = tts.speak(spokenText, android.speech.tts.TextToSpeech.QUEUE_FLUSH, params, utteranceId)
            if (result == android.speech.tts.TextToSpeech.SUCCESS) {
                progressHandler.removeCallbacks(ttsSafetyTimeoutRunnable)
                progressHandler.postDelayed(ttsSafetyTimeoutRunnable, 12_000L)
                true
            } else {
                false
            }
        } catch (_: Throwable) {
            false
        }
    }

    private val systemVolumeReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: android.content.Intent?) {
            if (intent?.action != "android.media.VOLUME_CHANGED_ACTION") return
            if (!_isPlaying.value) return
            val nowElapsed = android.os.SystemClock.elapsedRealtime()
            if (nowElapsed - playbackStartedAtElapsedMs < 550L) return
            if (nowElapsed - lastManualVolumeAdjustElapsedMs < 350L) return

            val newVal = intent.getIntExtra("android.media.EXTRA_VOLUME_STREAM_VALUE", -1)
            val prevVal = intent.getIntExtra("android.media.EXTRA_PREV_VOLUME_STREAM_VALUE", -1)
            if (newVal < 0 || newVal == prevVal) return

            if (_isNotificationOnlyPlayback.value) {
                val muteOnVol = try {
                    com.example.data.SettingsDataStore(context.applicationContext).loadSettings().muteNotificationOnVolumePress
                } catch (_: Throwable) {
                    true
                }
                if (muteOnVol) {
                    stopSound()
                    try {
                        com.example.service.AudioService.stopIfIdle(context.applicationContext)
                    } catch (_: Throwable) {}
                }
            } else {
                // Adhan, Iqama, Pre-Prayer, Tawashih, or Qiyam: adjust live volume up or down
                try {
                    val streamType = intent.getIntExtra("android.media.EXTRA_VOLUME_STREAM_TYPE", AudioManager.STREAM_ALARM)
                    val am = audioManager ?: return
                    val maxStream = am.getStreamMaxVolume(streamType).coerceAtLeast(1)
                    val fraction = (newVal.toFloat() / maxStream.toFloat()).coerceIn(0.05f, 1.0f)
                    cancelGentleFadeIn()
                    lastVolume = fraction
                    mediaPlayer?.setVolume(fraction, fraction)
                    if (streamType != AudioManager.STREAM_ALARM) {
                        lastManualVolumeAdjustElapsedMs = nowElapsed
                        val maxAlarm = am.getStreamMaxVolume(AudioManager.STREAM_ALARM).coerceAtLeast(1)
                        val targetAlarmVol = (maxAlarm * fraction).toInt().coerceIn(1, maxAlarm)
                        am.setStreamVolume(AudioManager.STREAM_ALARM, targetAlarmVol, 0)
                    }
                } catch (_: Throwable) {}
            }
        }
    }

    private fun registerVolumeReceiverIfNeeded() {
        if (isVolumeReceiverRegistered) return
        try {
            val filter = android.content.IntentFilter("android.media.VOLUME_CHANGED_ACTION")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.applicationContext.registerReceiver(systemVolumeReceiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                context.applicationContext.registerReceiver(systemVolumeReceiver, filter)
            }
            isVolumeReceiverRegistered = true
        } catch (_: Throwable) {}
    }

    private fun unregisterVolumeReceiverSafely() {
        if (!isVolumeReceiverRegistered) return
        try {
            context.applicationContext.unregisterReceiver(systemVolumeReceiver)
        } catch (_: Throwable) {}
        isVolumeReceiverRegistered = false
    }

    @Synchronized
    fun handleHardwareVolumeKey(isVolumeUp: Boolean): Boolean {
        if (!_isPlaying.value) return false
        lastManualVolumeAdjustElapsedMs = android.os.SystemClock.elapsedRealtime()

        if (_isNotificationOnlyPlayback.value) {
            val muteOnVol = try {
                com.example.data.SettingsDataStore(context.applicationContext).loadSettings().muteNotificationOnVolumePress
            } catch (_: Throwable) {
                true
            }
            if (muteOnVol) {
                stopSound()
                try {
                    com.example.service.AudioService.stopIfIdle(context.applicationContext)
                } catch (_: Throwable) {}
                return true
            }
        }

        // For Adhan, Iqama, Pre-Prayer, Tawashih, Qiyam (or if muteOnVol is disabled): raise or lower volume
        cancelGentleFadeIn()
        try {
            val step = if (isVolumeUp) 0.10f else -0.10f
            lastVolume = (lastVolume + step).coerceIn(0.05f, 1.0f)
            mediaPlayer?.setVolume(lastVolume, lastVolume)

            val am = audioManager
            if (am != null) {
                val direction = if (isVolumeUp) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER
                am.adjustStreamVolume(
                    AudioManager.STREAM_ALARM,
                    direction,
                    AudioManager.FLAG_SHOW_UI
                )
                am.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    direction,
                    0
                )
            }
        } catch (_: Throwable) {}
        return true
    }

    private var isLoopingWindowActive: Boolean = false
    private var loopStopEpochMillis: Long = 0L
    private var isFadeInActive: Boolean = false
    private var fadeInStep: Int = 0
    private var fadeInTargetVol: Float = 1.0f
    private val progressHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private val fadeInRunnable = object : Runnable {
        override fun run() {
            if (!isFadeInActive || !_isPlaying.value) return
            val mp = mediaPlayer ?: return
            fadeInStep++
            val totalSteps = 12
            val progress = (fadeInStep.toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f)
            val currentVol = (fadeInTargetVol * (0.15f + 0.85f * progress)).coerceIn(0.05f, fadeInTargetVol)
            try {
                mp.setVolume(currentVol, currentVol)
            } catch (_: Throwable) {}
            if (fadeInStep < totalSteps) {
                progressHandler.postDelayed(this, 1000L)
            } else {
                isFadeInActive = false
            }
        }
    }

    private fun cancelGentleFadeIn() {
        isFadeInActive = false
        fadeInStep = 0
        progressHandler.removeCallbacks(fadeInRunnable)
    }

    private fun shouldUseGentleFadeIn(soundType: SoundType, isNotifOnly: Boolean): Boolean {
        if (isNotifOnly) return false
        return try {
            val settings = com.example.data.SettingsDataStore(context.applicationContext).loadSettings()
            if (!settings.isGentleFadeInEnabled) return false
            soundType.isFajrOnlyAthan ||
                soundType == settings.qiyamAlarmSound ||
                soundType == settings.suhoorAlarmSound ||
                soundType == SoundType.SUHOOR_MESAHARATY
        } catch (_: Throwable) {
            false
        }
    }

    private fun applyInitialVolumeAndFadeIn(player: MediaPlayer, soundType: SoundType, targetVol: Float) {
        cancelGentleFadeIn()
        if (shouldUseGentleFadeIn(soundType, _isNotificationOnlyPlayback.value)) {
            fadeInTargetVol = targetVol
            fadeInStep = 0
            isFadeInActive = true
            val startVol = (targetVol * 0.15f).coerceIn(0.05f, targetVol)
            player.setVolume(startVol, startVol)
            progressHandler.postDelayed(fadeInRunnable, 1000L)
        } else {
            player.setVolume(targetVol, targetVol)
        }
    }

    private val loopCutoffRunnable = Runnable {
        if (isLoopingWindowActive) {
            isLoopingWindowActive = false
            loopStopEpochMillis = 0L
            stopSound()
        }
    }
    private val progressRunnable = object : Runnable {
        override fun run() {
            try {
                // Hard safety check: if a loop cutoff deadline has arrived, stop immediately so Tawashih never overlaps Adhan
                if (isLoopingWindowActive && loopStopEpochMillis > 0L && System.currentTimeMillis() >= loopStopEpochMillis) {
                    isLoopingWindowActive = false
                    loopStopEpochMillis = 0L
                    stopSound()
                    return
                }
                val mp = mediaPlayer
                if (mp != null && _isPlaying.value) {
                    if (mp.isPlaying) {
                        _currentPositionMs.value = mp.currentPosition.toLong().coerceAtLeast(0L)
                        val dur = mp.duration.toLong()
                        if (dur > 0L) {
                            _durationMs.value = dur
                        }
                    }
                    progressHandler.postDelayed(this, 80L)
                }
            } catch (_: Throwable) {}
        }
    }

    private fun startProgressPolling() {
        progressHandler.removeCallbacks(progressRunnable)
        progressHandler.post(progressRunnable)
    }

    private fun stopProgressPolling() {
        progressHandler.removeCallbacks(progressRunnable)
        _currentPositionMs.value = 0L
        _durationMs.value = 0L
    }

    @Synchronized
    fun seekToFraction(fraction: Float) {
        try {
            val mp = mediaPlayer ?: return
            val dur = mp.duration
            if (dur > 0) {
                val targetMs = (dur * fraction.coerceIn(0f, 0.99f)).toInt()
                mp.seekTo(targetMs)
                _currentPositionMs.value = targetMs.toLong()
            }
        } catch (_: Throwable) {}
    }

    fun isLoopingActiveNow(): Boolean {
        return isLoopingWindowActive && (loopStopEpochMillis <= 0L || System.currentTimeMillis() < loopStopEpochMillis)
    }

    @Synchronized
    fun playSoundWithLoopWindow(
        soundType: SoundType,
        volume: Float = 1.0f,
        shouldLoop: Boolean = false,
        stopAtEpochMillis: Long = 0L
    ) {
        progressHandler.removeCallbacks(loopCutoffRunnable)
        val now = System.currentTimeMillis()
        if (stopAtEpochMillis > 0L && now >= stopAtEpochMillis - 1500L) {
            // Already at or past Adhan cutoff time — do not start Tawashih so it never overlaps Adhan
            stopSound()
            return
        }
        isLoopingWindowActive = shouldLoop
        loopStopEpochMillis = stopAtEpochMillis
        _isNotificationOnlyPlayback.value = false
        if (stopAtEpochMillis > now) {
            val remainingMs = (stopAtEpochMillis - now).coerceAtLeast(1000L)
            progressHandler.postDelayed(loopCutoffRunnable, remainingMs)
        }
        playSoundInternal(soundType, volume, shouldLoop = shouldLoop, stopAtEpochMillis = stopAtEpochMillis, isNotificationOnly = false)
    }

    private data class ChainedAudioStep(
        val soundType: SoundType,
        val volume: Float,
        val customLocalPath: String? = null
    )

    private val chainedFollowUpQueue = java.util.ArrayDeque<ChainedAudioStep>()
    @Volatile
    private var isCurrentPlaybackCustomImmediateCall: Boolean = false

    @Synchronized
    private fun startNextChainedStepIfQueued(): Boolean {
        val nextStep = chainedFollowUpQueue.pollFirst() ?: return false
        if (nextStep.soundType == SoundType.MUTE && nextStep.customLocalPath.isNullOrBlank()) {
            return startNextChainedStepIfQueued()
        }
        isCurrentPlaybackCustomImmediateCall = false
        _currentlyPlayingSound.value = nextStep.soundType
        _isPlaying.value = true
        releaseExistingPlayerForRestart()
        progressHandler.postDelayed({
            playSoundInternal(
                soundType = nextStep.soundType,
                volume = nextStep.volume,
                shouldLoop = false,
                stopAtEpochMillis = 0L,
                isNotificationOnly = false,
                customLocalFilePath = nextStep.customLocalPath
            )
        }, 250L)
        return true
    }

    @Synchronized
    fun isImmediatePreAdhanPlaybackActiveNow(): Boolean {
        val playing = _isPlaying.value || try {
            mediaPlayer?.isPlaying == true
        } catch (_: Throwable) {
            false
        }
        return playing && (isCurrentPlaybackCustomImmediateCall || _currentlyPlayingSound.value?.isImmediatePreAdhanCall == true)
    }

    @Synchronized
    fun enqueueFollowUpIfPlayingImmediateCall(
        followUpSound: SoundType,
        followUpVolume: Float = 1.0f,
        followUpCustomLocalPath: String? = null,
        secondFollowUpSound: SoundType? = null,
        secondFollowUpVolume: Float = followUpVolume,
        secondFollowUpCustomLocalPath: String? = null
    ): Boolean {
        if (!isImmediatePreAdhanPlaybackActiveNow()) return false
        chainedFollowUpQueue.clear()
        if (followUpSound != SoundType.MUTE || !followUpCustomLocalPath.isNullOrBlank()) {
            chainedFollowUpQueue.addLast(
                ChainedAudioStep(
                    soundType = followUpSound,
                    volume = followUpVolume.coerceIn(0.05f, 1.0f),
                    customLocalPath = followUpCustomLocalPath
                )
            )
        }
        if (secondFollowUpSound != null && (secondFollowUpSound != SoundType.MUTE || !secondFollowUpCustomLocalPath.isNullOrBlank())) {
            chainedFollowUpQueue.addLast(
                ChainedAudioStep(
                    soundType = secondFollowUpSound,
                    volume = secondFollowUpVolume.coerceIn(0.05f, 1.0f),
                    customLocalPath = secondFollowUpCustomLocalPath
                )
            )
        }
        return chainedFollowUpQueue.isNotEmpty()
    }

    @Synchronized
    fun playSoundWithChainedFollowUp(
        firstSound: SoundType,
        followUpSound: SoundType,
        volume: Float = 1.0f,
        followUpVolume: Float = volume,
        firstCustomLocalPath: String? = null,
        followUpCustomLocalPath: String? = null,
        thirdFollowUpSound: SoundType? = null,
        thirdFollowUpVolume: Float = followUpVolume,
        thirdFollowUpCustomLocalPath: String? = null
    ) {
        progressHandler.removeCallbacks(loopCutoffRunnable)
        isLoopingWindowActive = false
        loopStopEpochMillis = 0L
        _isNotificationOnlyPlayback.value = false
        chainedFollowUpQueue.clear()
        if (followUpSound != SoundType.MUTE || !followUpCustomLocalPath.isNullOrBlank()) {
            chainedFollowUpQueue.addLast(
                ChainedAudioStep(
                    soundType = followUpSound,
                    volume = followUpVolume.coerceIn(0.05f, 1.0f),
                    customLocalPath = followUpCustomLocalPath
                )
            )
        }
        if (thirdFollowUpSound != null && (thirdFollowUpSound != SoundType.MUTE || !thirdFollowUpCustomLocalPath.isNullOrBlank())) {
            chainedFollowUpQueue.addLast(
                ChainedAudioStep(
                    soundType = thirdFollowUpSound,
                    volume = thirdFollowUpVolume.coerceIn(0.05f, 1.0f),
                    customLocalPath = thirdFollowUpCustomLocalPath
                )
            )
        }
        isCurrentPlaybackCustomImmediateCall = !firstCustomLocalPath.isNullOrBlank() && firstSound.isImmediatePreAdhanCall
        playSoundInternal(
            soundType = firstSound,
            volume = volume,
            shouldLoop = false,
            stopAtEpochMillis = 0L,
            isNotificationOnly = false,
            customLocalFilePath = firstCustomLocalPath
        )
    }

    @Synchronized
    fun playSound(soundType: SoundType, volume: Float = 1.0f, isNotificationOnly: Boolean = false) {
        progressHandler.removeCallbacks(loopCutoffRunnable)
        isLoopingWindowActive = false
        loopStopEpochMillis = 0L
        chainedFollowUpQueue.clear()
        isCurrentPlaybackCustomImmediateCall = false
        _isNotificationOnlyPlayback.value = isNotificationOnly
        playSoundInternal(soundType, volume, shouldLoop = false, stopAtEpochMillis = 0L, isNotificationOnly = isNotificationOnly)
    }

    fun playLocalFile(
        localFilePath: String,
        fallbackSound: SoundType,
        volume: Float = 1.0f,
        isNotificationOnly: Boolean = false,
        isImmediatePreAdhanCallFile: Boolean = fallbackSound.isImmediatePreAdhanCall
    ) {
        progressHandler.removeCallbacks(loopCutoffRunnable)
        isLoopingWindowActive = false
        loopStopEpochMillis = 0L
        chainedFollowUpQueue.clear()
        isCurrentPlaybackCustomImmediateCall = isImmediatePreAdhanCallFile
        _isNotificationOnlyPlayback.value = isNotificationOnly
        playSoundInternal(
            soundType = fallbackSound,
            volume = volume,
            shouldLoop = false,
            stopAtEpochMillis = 0L,
            isNotificationOnly = isNotificationOnly,
            customLocalFilePath = localFilePath
        )
    }

    @Synchronized
    private fun playSoundInternal(
        soundType: SoundType,
        volume: Float = 1.0f,
        shouldLoop: Boolean = false,
        stopAtEpochMillis: Long = 0L,
        isNotificationOnly: Boolean = _isNotificationOnlyPlayback.value,
        customLocalFilePath: String? = null
    ) {
        if (soundType == SoundType.MUTE) {
            stopSound()
            return
        }
        lastVolume = volume

        // Only skip restarting if the MediaPlayer is genuinely playing this exact sound right now (and not changing loop mode)
        val isActuallyPlayingNow = try {
            mediaPlayer?.isPlaying == true
        } catch (_: Throwable) {
            false
        }
        if (!shouldLoop && customLocalFilePath.isNullOrBlank() && _isPlaying.value && isActuallyPlayingNow && _currentlyPlayingSound.value == soundType) {
            return
        }

        // Protect active ATHAN or TAWASHIH from being interrupted by any secondary PRE_REMINDER or OTHER chime
        val activeCategory = _currentlyPlayingSound.value?.category
        if ((_isPlaying.value || isActuallyPlayingNow || isLoopingWindowActive) &&
            (activeCategory == SoundCategory.ATHAN || activeCategory == SoundCategory.TAWASHIH) &&
            (soundType.category == SoundCategory.PRE_REMINDER || soundType.category == SoundCategory.OTHER)
        ) {
            Log.d("IslamicAudioEngine", "Blocked $soundType from interrupting active $activeCategory")
            return
        }

        // Check if Quran recitation or radio is currently playing and user enabled muteNotificationsDuringQuran
        val isQuranCurrentlyPlaying = QuranMushafAudioManager.isPlaying.value ||
            QuranSurahAudioManager.isPlaying.value ||
            QuranRadioPlayerManager.isPlaying.value
        if (isQuranCurrentlyPlaying && (soundType.category == SoundCategory.PRE_REMINDER || soundType.category == SoundCategory.OTHER)) {
            try {
                val settings = com.example.data.SettingsDataStore(context.applicationContext).loadSettings()
                if (settings.muteNotificationsDuringQuran) {
                    _isPlaying.value = false
                    _currentlyPlayingSound.value = null
                    return
                }
            } catch (_: Throwable) {}
        }

        releaseExistingPlayerForRestart()
        try {
            if (QuranMushafAudioManager.isPlaying.value) {
                QuranMushafAudioManager.pause()
            }
            if (QuranSurahAudioManager.isPlaying.value) {
                QuranSurahAudioManager.pause(context.applicationContext)
            }
            if (RealAzkarAudioManager.isPlaying.value) {
                RealAzkarAudioManager.pause(context.applicationContext)
            }
            if (QuranRadioPlayerManager.isPlaying.value) {
                QuranRadioPlayerManager.pause(context.applicationContext)
            }
        } catch (_: Throwable) {}

        // Ensure device alarm and media stream volumes are not muted (0) when playing prayer alert sound
        try {
            val am = audioManager
            if (am != null) {
                val maxAlarm = am.getStreamMaxVolume(AudioManager.STREAM_ALARM)
                val curAlarm = am.getStreamVolume(AudioManager.STREAM_ALARM)
                if (curAlarm == 0 && maxAlarm > 0) {
                    am.setStreamVolume(
                        AudioManager.STREAM_ALARM,
                        (maxAlarm * 0.75f).toInt().coerceAtLeast(1),
                        0
                    )
                }
                val maxMusic = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                val curMusic = am.getStreamVolume(AudioManager.STREAM_MUSIC)
                if (curMusic == 0 && maxMusic > 0) {
                    am.setStreamVolume(
                        AudioManager.STREAM_MUSIC,
                        (maxMusic * 0.65f).toInt().coerceAtLeast(1),
                        0
                    )
                }
            }
        } catch (_: Throwable) {}

        // Mark playing immediately so UI overlays and state observers do not see a false stop transition during prepareAsync()
        _currentlyPlayingSound.value = soundType
        _isPlaying.value = true
        spokenCallAlreadyPlayedForCurrentUtterance = !customLocalFilePath.isNullOrBlank()
        if (customLocalFilePath.isNullOrBlank() && soundType.spokenCallAr != null) {
            prewarmSpokenCallTts()
        }

        val rawResId = getRawResourceForSound(soundType)
        val fallbackRes = when (soundType.category) {
            SoundCategory.ATHAN -> R.raw.adhan_makkah
            SoundCategory.IQAMA -> R.raw.iqama_makkah_basnawi
            SoundCategory.PRE_REMINDER -> R.raw.alert_hayya_alas_salah
            SoundCategory.SALAWAT -> R.raw.salawat_sayyidina_muhammad
            SoundCategory.TAWASHIH -> R.raw.tawashih_naqshbandi
            SoundCategory.SEASONAL -> R.raw.iftar_cannon
            else -> R.raw.alert_voice_ala_bidhikrillah
        }

        try {
            val audioAttributes = buildAudioAttributesForCategory(soundType.category)
            requestAudioFocusForCategory(soundType.category, audioAttributes)

            // Acquire Partial WakeLock to guarantee the CPU does not sleep during long Adhan or Tawashih until Fajr
            try {
                if (wakeLock?.isHeld == true) {
                    wakeLock?.release()
                }
                val nowMs = System.currentTimeMillis()
                val wakeTimeoutMs = if (shouldLoop && stopAtEpochMillis > nowMs) {
                    (stopAtEpochMillis - nowMs + 30_000L).coerceIn(15 * 60 * 1000L, 60 * 60 * 1000L)
                } else {
                    15 * 60 * 1000L
                }
                wakeLock = powerManager?.newWakeLock(
                    PowerManager.PARTIAL_WAKE_LOCK,
                    "omar:IslamicAudioEngineWakeLock"
                )?.apply {
                    setReferenceCounted(false)
                    acquire(wakeTimeoutMs)
                }
            } catch (e: Throwable) {
                e.printStackTrace()
            }

            val mp = MediaPlayer()
            try {
                mp.setWakeMode(context.applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
            } catch (_: Throwable) {}
            mp.setAudioAttributes(audioAttributes)

            var loadedFromDataSource = false

            // -1. User-imported custom local audio file (Zero-permission SAF copy in DirectBoot storage)
            if (!customLocalFilePath.isNullOrBlank() && CustomUserAudioHelper.isReadableLocalAudio(customLocalFilePath)) {
                try {
                    mp.setDataSource(customLocalFilePath)
                    loadedFromDataSource = true
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
            }

            // 0. If user selected native Phone Default Notification Sound (SYSTEM_DEFAULT)
            if (!loadedFromDataSource && soundType == SoundType.SYSTEM_DEFAULT) {
                try {
                    val defaultUri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION)
                        ?: android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_RINGTONE)
                    if (defaultUri != null) {
                        mp.setDataSource(context.applicationContext, defaultUri)
                        loadedFromDataSource = true
                    }
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
            }

            // 1. Prioritize bundled local raw resource (Instant & 100% Offline Guaranteed)
            if (!loadedFromDataSource && rawResId != null) {
                try {
                    val afd = context.resources.openRawResourceFd(rawResId)
                    if (afd != null) {
                        mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        try { afd.close() } catch (_: Throwable) {}
                        loadedFromDataSource = true
                    }
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
                if (!loadedFromDataSource) {
                    try {
                        val uri = android.net.Uri.parse("android.resource://${context.packageName}/$rawResId")
                        mp.setDataSource(context.applicationContext, uri)
                        loadedFromDataSource = true
                    } catch (e: Throwable) {
                        e.printStackTrace()
                    }
                }
            }

            // 2. Check cached file if raw resource is not bundled
            var hasCachedFile = false
            if (!loadedFromDataSource) {
                try {
                    val soundCacheDir = java.io.File(
                        com.example.util.DirectBootStorage.getCacheDir(context),
                        "downloaded_sounds"
                    ).apply { mkdirs() }
                    val cachedFile = java.io.File(soundCacheDir, "${soundType.id}.mp3")
                    if (cachedFile.exists() && cachedFile.length() > 10240) {
                        hasCachedFile = true
                        mp.setDataSource(cachedFile.absolutePath)
                        loadedFromDataSource = true
                    }
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
            }

            // 3. Check CustomAdhanAudioRepository or fallback to soundType.audioUrl
            if (!loadedFromDataSource) {
                val customPath = try {
                    com.example.data.CustomAdhanAudioRepository.getAudioDataSourcePath(context, soundType)
                } catch (_: Throwable) {
                    ""
                }
                if (customPath.isNotBlank()) {
                    try {
                        mp.setDataSource(customPath)
                        loadedFromDataSource = true
                    } catch (e: Throwable) {
                        e.printStackTrace()
                    }
                }
            }

            if (!loadedFromDataSource && !soundType.audioUrl.isNullOrEmpty()) {
                try {
                    mp.setDataSource(soundType.audioUrl)
                    loadedFromDataSource = true
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
            }

            // 4. Guaranteed Safety Fallback: Use default bundled Adhan or Chime so sound is never silent
            if (!loadedFromDataSource) {
                try {
                    val afd = context.resources.openRawResourceFd(fallbackRes)
                    if (afd != null) {
                        mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        try { afd.close() } catch (_: Throwable) {}
                        loadedFromDataSource = true
                    }
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
            }

            if (!loadedFromDataSource) {
                stopSound()
                return
            }

            // Ensure STREAM_MUSIC is audible if it was muted so Adhan can be heard, while phone buttons control it
            val am = audioManager
            if (am != null) {
                try {
                    val currentMusicVol = am.getStreamVolume(AudioManager.STREAM_MUSIC)
                    val maxMusicVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                    if (currentMusicVol == 0 && maxMusicVol > 0) {
                        val sensibleVol = (maxMusicVol * 0.75f).toInt().coerceAtLeast(1)
                        am.setStreamVolume(AudioManager.STREAM_MUSIC, sensibleVol, 0)
                    }
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
            }

            // Calculate effective volume ensuring it remains clearly audible (default to 1.0f if near 0)
            val vol = if (volume <= 0.05f) 1.0f else volume.coerceIn(0.10f, 1.0f)
            lastVolume = vol
            playbackStartedAtElapsedMs = android.os.SystemClock.elapsedRealtime()
            registerVolumeReceiverIfNeeded()

            mp.setOnCompletionListener { player ->
                val completedSound = _currentlyPlayingSound.value ?: soundType
                val now = System.currentTimeMillis()
                val canRepeatAgain = shouldLoop && isLoopingWindowActive &&
                    (stopAtEpochMillis <= 0L || now + 4000L < stopAtEpochMillis)
                if (canRepeatAgain) {
                    // Never call releasePlayerInternal here because it resets _isPlaying=false and stops AudioService!
                    // Instead, keep _isPlaying=true and cleanly create a fresh MediaPlayer pass until stopAtEpochMillis.
                    _isPlaying.value = true
                    _currentlyPlayingSound.value = completedSound
                    releaseExistingPlayerForRestart()
                    progressHandler.postDelayed({
                        if (isLoopingWindowActive && (stopAtEpochMillis <= 0L || System.currentTimeMillis() + 3500L < stopAtEpochMillis)) {
                            playSoundInternal(completedSound, lastVolume, shouldLoop = true, stopAtEpochMillis = stopAtEpochMillis)
                        } else {
                            stopSound()
                        }
                    }, 150L)
                    return@setOnCompletionListener
                }

                isLoopingWindowActive = false
                loopStopEpochMillis = 0L
                progressHandler.removeCallbacks(loopCutoffRunnable)

                val spokenCall = completedSound.spokenCallAr
                val speakEnabled = try {
                    com.example.data.SettingsDataStore(context).loadSettings().immediatePreAdhanSpeakCall
                } catch (_: Throwable) {
                    true
                }
                if (speakEnabled && !spokenCall.isNullOrBlank() && !spokenCallAlreadyPlayedForCurrentUtterance) {
                    spokenCallAlreadyPlayedForCurrentUtterance = true
                    releaseExistingPlayerForRestart()
                    val spoke = speakImmediateCallAfterIntro(spokenCall, lastVolume) {
                        if (!startNextChainedStepIfQueued()) {
                            stopSound()
                        }
                    }
                    if (spoke) {
                        _isPlaying.value = true
                        _currentlyPlayingSound.value = completedSound
                        return@setOnCompletionListener
                    } else if (startNextChainedStepIfQueued()) {
                        return@setOnCompletionListener
                    } else {
                        stopSound()
                        return@setOnCompletionListener
                    }
                }

                if (startNextChainedStepIfQueued()) {
                    return@setOnCompletionListener
                }

                // Mark completion so UI overlays never re-trigger an already-finished sound when screen wakes back up
                AudioSynthService.markAthanPlaybackCompleted()

                if (completedSound.category == SoundCategory.ATHAN) {
                    val loadedSettings = try {
                        com.example.data.SettingsDataStore(context).loadSettings()
                    } catch (_: Throwable) {
                        null
                    }
                    val shouldPlayPostSound = loadedSettings?.playDuaAfterAthanAutomatically == true
                    val targetPostSound = loadedSettings?.postAthanSound ?: SoundType.DUA_AFTER_ATHAN
                    if (shouldPlayPostSound && targetPostSound != SoundType.MUTE) {
                        // Keep _isPlaying = true and switch to targetPostSound immediately before releasing the old player
                        // so neither AudioService nor PrayerAlertOverlayDialog sees a false stop transition.
                        _currentlyPlayingSound.value = targetPostSound
                        _isPlaying.value = true
                        releaseExistingPlayerForRestart()
                        progressHandler.postDelayed({
                            playSoundInternal(targetPostSound, lastVolume, shouldLoop = false, stopAtEpochMillis = 0L)
                        }, 350L)
                        return@setOnCompletionListener
                    }
                }

                val wasNotifOnly = _isNotificationOnlyPlayback.value
                releasePlayerInternal(player)
                if (!wasNotifOnly) {
                    progressHandler.postDelayed({
                        AudioSynthService.resumeInterruptedMediaIfPending(context)
                    }, 350L)
                }
            }

            var retriedFallback = false
            mp.setOnErrorListener { player, what, extra ->
                Log.e("IslamicAudioEngine", "Playback error (what=$what, extra=$extra) for $soundType. Initiating fallback.")
                if (!retriedFallback) {
                    retriedFallback = true
                    try {
                        player.reset()
                        val targetRes = rawResId ?: fallbackRes
                        val afd = context.resources.openRawResourceFd(targetRes)
                        if (afd != null) {
                            player.setAudioAttributes(audioAttributes)
                            player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                            try { afd.close() } catch (_: Throwable) {}
                            _currentlyPlayingSound.value = soundType
                            _isPlaying.value = true
                            player.prepareAsync()
                            return@setOnErrorListener true
                        }
                    } catch (e: Throwable) {
                        e.printStackTrace()
                    }
                }
                stopSound()
                true
            }

            val nowMsForWake = System.currentTimeMillis()
            val requestedWakeTimeoutMs = if (shouldLoop && stopAtEpochMillis > nowMsForWake) {
                (stopAtEpochMillis - nowMsForWake + 30_000L).coerceIn(15 * 60 * 1000L, 60 * 60 * 1000L)
            } else {
                300_000L
            }

            mediaPlayer = mp
            var startedSynchronously = false
            if (rawResId != null || hasCachedFile) {
                try {
                    mp.prepare()
                    mp.isLooping = shouldLoop && isLoopingWindowActive
                    applyInitialVolumeAndFadeIn(mp, soundType, vol)
                    mp.start()
                    startedSynchronously = true
                    _currentlyPlayingSound.value = soundType
                    _isPlaying.value = true
                    _currentPositionMs.value = 0L
                    _durationMs.value = mp.duration.toLong().coerceAtLeast(1L)
                    startProgressPolling()
                    com.example.service.PrayerWakeLockManager.acquireCpuWakeLock(context, requestedWakeTimeoutMs)
                } catch (e: Throwable) {
                    startedSynchronously = false
                }
            }
            if (!startedSynchronously) {
                mp.setOnPreparedListener { player ->
                    try {
                        player.isLooping = shouldLoop && isLoopingWindowActive
                        applyInitialVolumeAndFadeIn(player, soundType, vol)
                        _currentlyPlayingSound.value = soundType
                        _isPlaying.value = true
                        _currentPositionMs.value = 0L
                        _durationMs.value = player.duration.toLong().coerceAtLeast(1L)
                        player.start()
                        startProgressPolling()
                        com.example.service.PrayerWakeLockManager.acquireCpuWakeLock(context, requestedWakeTimeoutMs)
                    } catch (e: Throwable) {
                        e.printStackTrace()
                        stopSound()
                    }
                }
                mp.prepareAsync()
            }

        } catch (e: Throwable) {
            e.printStackTrace()
            stopSound()
        }
    }

    @Synchronized
    private fun releaseExistingPlayerForRestart() {
        stopProgressPolling()
        try {
            mediaPlayer?.let { player ->
                player.setOnPreparedListener(null)
                player.setOnCompletionListener(null)
                player.setOnErrorListener(null)
                try {
                    if (player.isPlaying) {
                        player.stop()
                    }
                } catch (_: Throwable) {}
                try { player.reset() } catch (_: Throwable) {}
                try { player.release() } catch (_: Throwable) {}
            }
        } catch (e: Throwable) {
            e.printStackTrace()
        } finally {
            mediaPlayer = null
            closeAfdSafely()
        }
    }

    @Synchronized
    fun stopSound() {
        if (_currentlyPlayingSound.value?.category == SoundCategory.ATHAN ||
            _currentlyPlayingSound.value == SoundType.DUA_AFTER_ATHAN ||
            _currentlyPlayingSound.value == SoundType.IFTAR_CANNON
        ) {
            AudioSynthService.markAthanPlaybackCompleted()
        }
        chainedFollowUpQueue.clear()
        isCurrentPlaybackCustomImmediateCall = false
        isLoopingWindowActive = false
        loopStopEpochMillis = 0L
        cancelGentleFadeIn()
        progressHandler.removeCallbacks(loopCutoffRunnable)
        stopSpokenCallTtsSafely()
        stopProgressPolling()
        unregisterVolumeReceiverSafely()
        releaseExistingPlayerForRestart()
        abandonAudioFocusInternal()
        releaseWakeLockInternal()
        com.example.service.PrayerWakeLockManager.releaseAll()
        _isPlaying.value = false
        _isNotificationOnlyPlayback.value = false
        _currentlyPlayingSound.value = null
    }

    @Synchronized
    private fun releasePlayerInternal(player: MediaPlayer) {
        stopProgressPolling()
        try {
            player.setOnPreparedListener(null)
            player.setOnCompletionListener(null)
            player.setOnErrorListener(null)
            try { player.reset() } catch (_: Throwable) {}
            try { player.release() } catch (_: Throwable) {}
        } catch (e: Throwable) {
            e.printStackTrace()
        } finally {
            if (mediaPlayer == player) {
                mediaPlayer = null
                unregisterVolumeReceiverSafely()
                closeAfdSafely()
                abandonAudioFocusInternal()
                releaseWakeLockInternal()
                com.example.service.PrayerWakeLockManager.releaseAll()
                _isPlaying.value = false
                _isNotificationOnlyPlayback.value = false
                _currentlyPlayingSound.value = null
                try {
                    com.example.service.AudioService.stopIfIdle(context)
                } catch (_: Throwable) {}
            }
        }
    }


    private fun closeAfdSafely() {
        try {
            currentAfd?.close()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            currentAfd = null
        }
    }

    private fun releaseWakeLockInternal() {
        try {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            wakeLock = null
        }
    }

    private fun buildAudioAttributesForCategory(category: SoundCategory): AudioAttributes {
        // Use USAGE_ALARM with CONTENT_TYPE_SONIFICATION (matching native Android DeskClock) so that:
        // 1. The Linux Kernel & Audio HAL route Adhan/Tawashih/Pre-Prayer/Iqama through the hardware alarm wakeup path in Deep Sleep (Doze).
        // 2. Do Not Disturb (DND) and OEM background media blockers on Infinix XOS never mute or freeze the alarm stream.
        return AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
    }

    private fun requestAudioFocusForCategory(category: SoundCategory, attributes: AudioAttributes) {
        val am = audioManager ?: return
        val focusGain = when (category) {
            SoundCategory.ATHAN, SoundCategory.TAWASHIH -> AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
            SoundCategory.IQAMA, SoundCategory.SEASONAL -> AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
            SoundCategory.SALAWAT, SoundCategory.PRE_REMINDER, SoundCategory.OTHER -> AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(focusGain)
                    .setAudioAttributes(attributes)
                    .setOnAudioFocusChangeListener { _ ->
                        // Do not auto-kill active Adhan/Alert playback on focus change;
                        // internal Quran/Radio managers explicitly stop AudioSynthService when they start.
                    }
                    .build()
                audioFocusRequest = req
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    { _ -> },
                    AudioManager.STREAM_ALARM,
                    focusGain
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun abandonAudioFocusInternal() {
        val am = audioManager ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(null)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            audioFocusRequest = null
        }
    }

    fun getRawResourceForSound(soundType: SoundType): Int? {
        return when (soundType) {
            SoundType.ATHAN_MANSHI -> R.raw.adhan_minshawi
            SoundType.ATHAN_MAKKAH -> R.raw.adhan_makkah
            SoundType.ATHAN_MADINAH -> R.raw.adhan_madinah
            SoundType.ATHAN_AQSA -> R.raw.adhan_alaqsa
            SoundType.ATHAN_EGYPT -> R.raw.adhan_egypt
            SoundType.ATHAN_FAJR -> R.raw.adhan_fajr
            SoundType.ATHAN_AFASY -> R.raw.adhan_afasy
            SoundType.ATHAN_BOKHARI -> R.raw.adhan_bokhari
            SoundType.ATHAN_DOSARI -> R.raw.adhan_dosari
            SoundType.ATHAN_QATAMI -> R.raw.adhan_qatami
            SoundType.ATHAN_TURKI -> R.raw.adhan_turki
            SoundType.ATHAN_ABDULBASIT -> R.raw.adhan_abdulbasit
            SoundType.ATHAN_MAKKAH_FAJR -> R.raw.adhan_makkah_fajr
            SoundType.ATHAN_NAIF_SALEH -> R.raw.adhan_naif_saleh
            SoundType.ATHAN_HUSSARY -> R.raw.adhan_hussary
            SoundType.ATHAN_ZAHRANI -> R.raw.adhan_zahrani
            SoundType.IQAMA_FULL -> R.raw.iqama_makkah_basnawi
            SoundType.IQAMA_MAKKAH_ABBAS -> R.raw.iqama_makkah_abbas
            SoundType.IQAMA_MADINAH -> R.raw.iqama_call
            SoundType.IQAMA_AQSA -> R.raw.iqama_aqsa
            SoundType.IQAMA_AFASY -> R.raw.iqama_afasy
            SoundType.IQAMA_HARAM_FAST -> R.raw.iqama_haram_fast
            SoundType.IQAMA_SHORT_TAKBEER -> R.raw.iqama_short_takbeer
            SoundType.TAWASHIH_NAQSHBANDI -> R.raw.tawashih_naqshbandi
            SoundType.TAWASHIH_TOBAR -> R.raw.tawashih_tobar
            SoundType.TAWASHIH_FASHNI -> R.raw.tawashih_fashni
            SoundType.TAWASHIH_IMRAN -> R.raw.tawashih_imran
            SoundType.TAWASHIH_NAQSHBANDI_AGHIBU -> R.raw.tawashih_naqshbandi_aghibu
            SoundType.TAWASHIH_TOBAR_JALLA -> R.raw.tawashih_tobar_jalla
            SoundType.DUA_AFTER_ATHAN -> R.raw.dua_after_athan
            SoundType.AZKAR_AFTER_PRAYER -> R.raw.azkar_after_prayer
            SoundType.ALERT_PRE_FAJR -> R.raw.alert_pre_fajr
            SoundType.ALERT_PRE_DHUHR -> R.raw.alert_pre_dhuhr
            SoundType.ALERT_PRE_ASR -> R.raw.alert_pre_asr
            SoundType.ALERT_PRE_MAGHRIB -> R.raw.alert_pre_maghrib
            SoundType.ALERT_PRE_ISHA -> R.raw.alert_pre_isha
            SoundType.ALERT_PRE_JUMUAH -> R.raw.alert_pre_jumuah
            SoundType.ALERT_HAYYA_ALAS_SALAH -> R.raw.alert_hayya_alas_salah
            SoundType.ALERT_ISTIGHFAR_TASBIH -> R.raw.alert_istighfar_tasbih
            SoundType.ALERT_VOICE_RABBANA_AQIM -> R.raw.alert_voice_rabbana_aqim
            SoundType.ALERT_VOICE_INNAS_SALATA -> R.raw.alert_voice_innas_salata
            SoundType.ALERT_VOICE_WA_ISTAEENU -> R.raw.alert_voice_wa_istaeenu
            SoundType.ALERT_VOICE_AQIMIS_SALATA -> R.raw.alert_voice_aqimis_salata
            SoundType.ALERT_VOICE_QAD_AFLAHA -> R.raw.alert_voice_qad_aflaha
            SoundType.ALERT_VOICE_YA_AYYUHA_IRKAOO -> R.raw.alert_voice_ya_ayyuha_irkaoo
            SoundType.ALERT_VOICE_ALA_BIDHIKRILLAH -> R.raw.alert_voice_ala_bidhikrillah
            SoundType.ALERT_VOICE_UDHKURUNI -> R.raw.alert_voice_udhkuruni
            SoundType.IMMEDIATE_SALAH_YA_MUSLIMEEN -> R.raw.alert_voice_qad_aflaha
            SoundType.IMMEDIATE_ILLA_SALATI -> R.raw.alert_voice_aqimis_salata
            SoundType.IMMEDIATE_AQIM_SALATAK -> R.raw.alert_voice_rabbana_aqim
            SoundType.IMMEDIATE_HAYYA_DIRECT -> R.raw.alert_hayya_alas_salah
            SoundType.DHIKR_HOURLY -> R.raw.dhikr_reminder
            SoundType.SALAWAT_SALLI_ALA_MUHAMMAD -> R.raw.salawat_salli_ala_muhammad
            SoundType.SALAWAT_SAYYIDINA_MUHAMMAD -> R.raw.salawat_sayyidina_muhammad
            SoundType.SALAWAT_IBRAHIMIYYAH_SHORT -> R.raw.salawat_ibrahimiyyah_short
            SoundType.SALAWAT_IBRAHIMIYYAH_FULL -> R.raw.salawat_ibrahimiyyah_full
            SoundType.SALAWAT_AHL_ALBAYT -> R.raw.salawat_ahl_albayt
            SoundType.IFTAR_CANNON -> R.raw.iftar_cannon
            SoundType.SUHOOR_MESAHARATY -> R.raw.suhoor_mesaharaty
            SoundType.RAMADAN_WELCOME_AYAH -> R.raw.ramadan_welcome_ayah
            SoundType.EID_TAKBEERAT -> R.raw.eid_takbeerat
            SoundType.HAJJ_TALBIYAH -> R.raw.hajj_talbiyah
            SoundType.SYSTEM_DEFAULT -> null
            SoundType.MUTE -> null
        }
    }

    fun setVolume(volume: Float) {
        val coerced = volume.coerceIn(0.05f, 1.0f)
        lastVolume = coerced
        try {
            mediaPlayer?.setVolume(coerced, coerced)
        } catch (_: Throwable) {}
    }

    companion object {
        @Volatile
        private var INSTANCE: IslamicAudioEngine? = null

        fun getInstance(context: Context): IslamicAudioEngine {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: IslamicAudioEngine(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
