package com.example.audio

import android.content.Context
import com.example.model.AlertScreenType
import com.example.model.PrayerType
import com.example.model.SoundType
import com.example.service.AudioService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class InterruptedMediaSource {
    NONE,
    MUSHAF_PAGE,
    SURAH_AUDIO,
    QURAN_RADIO,
    AZKAR
}

data class PrayerAlertEvent(
    val prayerType: PrayerType,
    val alertScreenType: AlertScreenType,
    val timestamp: Long = System.currentTimeMillis(),
    val resolvedSound: SoundType? = null
)

object AudioSynthService {

    private var audioEngine: IslamicAudioEngine? = null
    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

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

    private val _latestPrayerAlertEvent = MutableStateFlow<PrayerAlertEvent?>(null)
    val latestPrayerAlertEvent: StateFlow<PrayerAlertEvent?> = _latestPrayerAlertEvent.asStateFlow()

    @Volatile
    var lastDispatchedPrayerAlert: PrayerAlertEvent? = null
        private set

    @Volatile
    private var lastAthanCompletedAtMs: Long = 0L

    fun markAthanPlaybackCompleted() {
        lastAthanCompletedAtMs = System.currentTimeMillis()
    }

    fun hasAthanCompletedSince(alertTimestampMs: Long): Boolean {
        val completedAt = lastAthanCompletedAtMs
        if (completedAt <= 0L) return false
        return if (alertTimestampMs > 0L) {
            completedAt >= alertTimestampMs - 5_000L
        } else {
            (System.currentTimeMillis() - completedAt) < 10 * 60_000L
        }
    }

    @Volatile
    private var interruptedMediaSource: InterruptedMediaSource = InterruptedMediaSource.NONE

    @Volatile
    private var interruptedMediaTimestampMs: Long = 0L

    @Volatile
    private var interruptedAppContext: Context? = null

    fun recordInterruptedMediaAndPauseAll(context: Context): InterruptedMediaSource {
        val appCtx = context.applicationContext
        interruptedAppContext = appCtx
        val detected = when {
            QuranMushafAudioManager.isPlaying.value -> InterruptedMediaSource.MUSHAF_PAGE
            QuranSurahAudioManager.isPlaying.value -> InterruptedMediaSource.SURAH_AUDIO
            QuranRadioPlayerManager.isPlaying.value -> InterruptedMediaSource.QURAN_RADIO
            RealAzkarAudioManager.isPlaying.value -> InterruptedMediaSource.AZKAR
            else -> InterruptedMediaSource.NONE
        }
        if (detected != InterruptedMediaSource.NONE) {
            interruptedMediaSource = detected
            interruptedMediaTimestampMs = System.currentTimeMillis()
        }
        try { QuranMushafAudioManager.pause() } catch (_: Throwable) {}
        try { QuranSurahAudioManager.pause(appCtx) } catch (_: Throwable) {}
        try { RealAzkarAudioManager.pause(appCtx) } catch (_: Throwable) {}
        try { QuranRadioPlayerManager.pause(appCtx) } catch (_: Throwable) {}
        return detected
    }

    fun clearInterruptedMedia() {
        interruptedMediaSource = InterruptedMediaSource.NONE
        interruptedMediaTimestampMs = 0L
    }

    fun resumeInterruptedMediaIfPending(context: Context? = null): Boolean {
        val pending = interruptedMediaSource
        if (pending == InterruptedMediaSource.NONE) return false
        val appCtx = context?.applicationContext ?: interruptedAppContext ?: return false
        val elapsedMs = System.currentTimeMillis() - interruptedMediaTimestampMs
        interruptedMediaSource = InterruptedMediaSource.NONE
        interruptedMediaTimestampMs = 0L
        if (elapsedMs !in 0L..(25 * 60_000L)) return false
        if (_isPlaying.value) return false

        val shouldAutoResume = try {
            com.example.data.SettingsDataStore(appCtx).loadSettings().autoResumeQuranAfterAdhan
        } catch (_: Throwable) {
            true
        }
        if (!shouldAutoResume) return false

        return try {
            when (pending) {
                InterruptedMediaSource.MUSHAF_PAGE -> QuranMushafAudioManager.resume(appCtx)
                InterruptedMediaSource.SURAH_AUDIO -> QuranSurahAudioManager.resumeAfterAdhan(appCtx)
                InterruptedMediaSource.QURAN_RADIO -> QuranRadioPlayerManager.resume(appCtx)
                InterruptedMediaSource.AZKAR -> RealAzkarAudioManager.resume(appCtx)
                InterruptedMediaSource.NONE -> return false
            }
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun isLoopingActiveNow(): Boolean {
        return audioEngine?.isLoopingActiveNow() == true
    }

    fun recordDispatchedPrayerAlert(
        prayerType: PrayerType,
        alertScreenType: AlertScreenType,
        timestamp: Long = System.currentTimeMillis(),
        resolvedSound: SoundType? = null
    ) {
        lastDispatchedPrayerAlert = PrayerAlertEvent(prayerType, alertScreenType, timestamp, resolvedSound)
    }

    fun emitPrayerAlertEvent(
        prayerType: PrayerType,
        alertScreenType: AlertScreenType,
        timestamp: Long = System.currentTimeMillis(),
        resolvedSound: SoundType? = null
    ) {
        val event = PrayerAlertEvent(prayerType, alertScreenType, timestamp, resolvedSound)
        lastDispatchedPrayerAlert = event
        _latestPrayerAlertEvent.value = event
    }

    fun consumePrayerAlertEvent() {
        _latestPrayerAlertEvent.value = null
    }

    @Synchronized
    fun init(context: Context) {
        if (audioEngine == null) {
            val engine = IslamicAudioEngine.getInstance(context.applicationContext)
            audioEngine = engine
            _isPlaying.value = engine.isPlaying.value
            _currentlyPlayingSound.value = engine.currentlyPlayingSound.value
            _currentPositionMs.value = engine.currentPositionMs.value
            _durationMs.value = engine.durationMs.value
            _isNotificationOnlyPlayback.value = engine.isNotificationOnlyPlayback.value

            scope.launch {
                engine.isPlaying.collect { playing ->
                    _isPlaying.value = playing
                }
            }
            scope.launch {
                engine.currentlyPlayingSound.collect { sound ->
                    _currentlyPlayingSound.value = sound
                }
            }
            scope.launch {
                engine.currentPositionMs.collect { pos ->
                    _currentPositionMs.value = pos
                }
            }
            scope.launch {
                engine.durationMs.collect { dur ->
                    _durationMs.value = dur
                }
            }
            scope.launch {
                engine.isNotificationOnlyPlayback.collect { notifOnly ->
                    _isNotificationOnlyPlayback.value = notifOnly
                }
            }
        }
    }

    fun handleHardwareVolumeKey(context: Context, isVolumeUp: Boolean): Boolean {
        init(context)
        return audioEngine?.handleHardwareVolumeKey(isVolumeUp) == true
    }

    fun seekToFraction(fraction: Float) {
        audioEngine?.seekToFraction(fraction)
    }

    fun playSound(soundType: SoundType, volume: Float = 1.0f) {
        if (soundType == SoundType.MUTE) {
            stopSound()
            return
        }
        audioEngine?.playSound(soundType, volume, isNotificationOnly = false)
    }

    fun playSoundDirect(context: Context, soundType: SoundType, volume: Float = 1.0f, isNotificationOnly: Boolean = false) {
        init(context)
        if (soundType == SoundType.MUTE) {
            stopSound()
            return
        }
        _currentlyPlayingSound.value = soundType
        _isNotificationOnlyPlayback.value = isNotificationOnly
        _isPlaying.value = true
        audioEngine?.playSound(soundType, volume, isNotificationOnly = isNotificationOnly)
    }

    /**
     * Plays a general notification tone (Athkar, Hourly Dhikr, Smart Athkar, Daily Wird, Worship Reminder)
     * without launching AudioService's Adhan foreground player or LockScreenActivity.
     * Supports instant mute on hardware Volume Up / Volume Down press.
     */
    fun playNotificationTone(context: Context, soundType: SoundType, volume: Float = 1.0f) {
        init(context)
        if (soundType == SoundType.MUTE) {
            stopSoundWithContext(context)
            return
        }
        _currentlyPlayingSound.value = soundType
        _isNotificationOnlyPlayback.value = true
        _isPlaying.value = true
        audioEngine?.playSound(soundType, volume, isNotificationOnly = true)
    }

    fun playSoundWithLoopWindowAndContext(
        context: Context,
        soundType: SoundType,
        volume: Float = 1.0f,
        shouldLoop: Boolean = false,
        stopAtEpochMillis: Long = 0L,
        customTitle: String? = null,
        customSubtitle: String? = null
    ) {
        init(context)
        if (soundType == SoundType.MUTE) {
            stopSoundWithContext(context)
            return
        }

        try {
            AudioService.dismissForAlert(context)
        } catch (_: Throwable) {}

        _currentlyPlayingSound.value = soundType
        _isNotificationOnlyPlayback.value = false
        _isPlaying.value = true
        audioEngine?.playSoundWithLoopWindow(
            soundType = soundType,
            volume = volume,
            shouldLoop = shouldLoop,
            stopAtEpochMillis = stopAtEpochMillis
        )
    }

    fun playSoundWithContext(
        context: Context,
        soundType: SoundType,
        volume: Float = 1.0f,
        isNotificationOnly: Boolean = false,
        customTitle: String? = null,
        customSubtitle: String? = null
    ) {
        if (isNotificationOnly) {
            playNotificationTone(context, soundType, volume)
            return
        }
        init(context)
        if (soundType == SoundType.MUTE) {
            stopSoundWithContext(context)
            return
        }

        try {
            AudioService.dismissForAlert(context)
        } catch (_: Throwable) {}

        _currentlyPlayingSound.value = soundType
        _isNotificationOnlyPlayback.value = false
        _isPlaying.value = true
        audioEngine?.playSound(soundType, volume, isNotificationOnly = false)
    }

    fun playLocalFileWithContext(
        context: Context,
        localFilePath: String,
        fallbackSound: SoundType,
        volume: Float = 1.0f,
        isNotificationOnly: Boolean = false
    ) {
        init(context)
        if (!CustomUserAudioHelper.isReadableLocalAudio(localFilePath)) {
            playSoundWithContext(context, fallbackSound, volume, isNotificationOnly = isNotificationOnly)
            return
        }
        try {
            if (!isNotificationOnly) {
                AudioService.dismissForAlert(context)
            }
        } catch (_: Throwable) {}
        _currentlyPlayingSound.value = fallbackSound
        _isNotificationOnlyPlayback.value = isNotificationOnly
        _isPlaying.value = true
        audioEngine?.playLocalFile(
            localFilePath = localFilePath,
            fallbackSound = fallbackSound,
            volume = volume,
            isNotificationOnly = isNotificationOnly
        )
    }

    fun playSoundWithChainedFollowUpAndContext(
        context: Context,
        firstSound: SoundType,
        followUpSound: SoundType,
        volume: Float = 1.0f,
        followUpVolume: Float = volume,
        firstCustomLocalPath: String? = null,
        followUpCustomLocalPath: String? = null,
        thirdFollowUpSound: SoundType? = null,
        thirdFollowUpVolume: Float = followUpVolume,
        thirdFollowUpCustomLocalPath: String? = null,
        customTitle: String? = null,
        customSubtitle: String? = null
    ) {
        init(context)
        if (firstSound == SoundType.MUTE && firstCustomLocalPath.isNullOrBlank()) {
            playSoundWithContext(context, followUpSound, followUpVolume, customTitle = customTitle, customSubtitle = customSubtitle)
            return
        }
        try {
            AudioService.dismissForAlert(context)
        } catch (_: Throwable) {}

        _currentlyPlayingSound.value = firstSound
        _isNotificationOnlyPlayback.value = false
        _isPlaying.value = true
        audioEngine?.playSoundWithChainedFollowUp(
            firstSound = firstSound,
            followUpSound = followUpSound,
            volume = volume,
            followUpVolume = followUpVolume,
            firstCustomLocalPath = firstCustomLocalPath,
            followUpCustomLocalPath = followUpCustomLocalPath,
            thirdFollowUpSound = thirdFollowUpSound,
            thirdFollowUpVolume = thirdFollowUpVolume,
            thirdFollowUpCustomLocalPath = thirdFollowUpCustomLocalPath
        )
    }

    fun enqueueFollowUpIfPlayingImmediateCall(
        context: Context,
        followUpSound: SoundType,
        followUpVolume: Float = 1.0f,
        followUpCustomLocalPath: String? = null,
        secondFollowUpSound: SoundType? = null,
        secondFollowUpVolume: Float = followUpVolume,
        secondFollowUpCustomLocalPath: String? = null
    ): Boolean {
        init(context)
        val engine = audioEngine ?: return false
        return engine.enqueueFollowUpIfPlayingImmediateCall(
            followUpSound = followUpSound,
            followUpVolume = followUpVolume,
            followUpCustomLocalPath = followUpCustomLocalPath,
            secondFollowUpSound = secondFollowUpSound,
            secondFollowUpVolume = secondFollowUpVolume,
            secondFollowUpCustomLocalPath = secondFollowUpCustomLocalPath
        )
    }

    fun notifyAudioServiceStarted(soundType: SoundType) {
        _currentlyPlayingSound.value = soundType
        _isPlaying.value = true
    }

    fun notifyAudioServiceStopped() {
        if (audioEngine?.isPlaying?.value != true) {
            _isPlaying.value = false
            _isNotificationOnlyPlayback.value = false
            _currentlyPlayingSound.value = null
            _currentPositionMs.value = 0L
            _durationMs.value = 0L
        }
    }

    fun stopSound() {
        clearInterruptedMedia()
        audioEngine?.stopSound()
        _isPlaying.value = false
        _isNotificationOnlyPlayback.value = false
        _currentlyPlayingSound.value = null
        _currentPositionMs.value = 0L
        _durationMs.value = 0L
    }

    fun setVolume(volume: Float) {
        audioEngine?.setVolume(volume)
    }

    fun stopSoundWithContext(context: Context) {
        stopSound()
        try {
            AudioService.stopIfIdle(context)
        } catch (_: Throwable) {}
    }
}

