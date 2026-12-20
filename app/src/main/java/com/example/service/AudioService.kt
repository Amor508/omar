package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.MainActivity
import com.example.R
import com.example.audio.AudioSynthService
import com.example.audio.QuranMushafAudioManager
import com.example.audio.QuranRadioPlayerManager
import com.example.audio.QuranSurahAudioManager
import com.example.audio.RealAzkarAudioManager
import com.example.model.SoundType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Global-Class Foreground Media Playback Service for Quran Recitation, Live Radio, Athan, and Alerts.
 * Provides an interactive multi-color notification emulating global audio players (Previous, Play/Pause,
 * Next, Repeat Mode, Progress Bar, and Instant Stop) while holding WakeLock and AudioFocus.
 */
class AudioService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var wakeLock: PowerManager.WakeLock? = null
    private var audioManager: AudioManager? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var mediaSession: MediaSession? = null
    private var monitorJob: Job? = null

    private var currentTitle: String = "المصحف المرتل"
    private var currentSubtitle: String = "تلاوة مباركة"
    private var explicitSynthTitle: String? = null
    private var explicitSynthSubtitle: String? = null
    private var currentSourceBadge: String = "المصحف المرتل • HD"
    private var currentIsPlaying: Boolean = true
    private var currentProgressPercent: Int = 0
    private var currentRepeatLabel: String = "🔁 متواصل"
    private var pausedMushafOnTransient: Boolean = false
    private var pausedSurahOnTransient: Boolean = false
    private var pausedAzkarOnTransient: Boolean = false
    private var pausedRadioStationIdOnTransient: String? = null
    private var noisyReceiverRegistered: Boolean = false

    private val becomingNoisyReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                // Pause Quran/Azkar/Radio cleanly when headphones or Bluetooth audio disconnects
                if (QuranMushafAudioManager.isPlaying.value) {
                    QuranMushafAudioManager.pause()
                }
                if (QuranSurahAudioManager.isPlaying.value) {
                    QuranSurahAudioManager.pause(applicationContext)
                }
                if (RealAzkarAudioManager.isPlaying.value) {
                    RealAzkarAudioManager.pause(applicationContext)
                }
                if (QuranRadioPlayerManager.isPlaying.value) {
                    QuranRadioPlayerManager.pause(applicationContext)
                }
                refreshNotificationFromActiveState()
            }
        }
    }

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS -> {
                pausedMushafOnTransient = false
                pausedSurahOnTransient = false
                pausedAzkarOnTransient = false
                pausedRadioStationIdOnTransient = null
                if (QuranMushafAudioManager.isPlaying.value) {
                    QuranMushafAudioManager.pause()
                }
                if (QuranSurahAudioManager.isPlaying.value) {
                    QuranSurahAudioManager.pause(applicationContext)
                }
                if (RealAzkarAudioManager.isPlaying.value) {
                    RealAzkarAudioManager.pause(applicationContext)
                }
                if (QuranRadioPlayerManager.isPlaying.value) {
                    QuranRadioPlayerManager.pause(applicationContext)
                }
                refreshNotificationFromActiveState()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                // Incoming phone call or voice prompt: pause all active Quran/Azkar/Radio streams and remember for resume
                pausedMushafOnTransient = QuranMushafAudioManager.isPlaying.value
                pausedSurahOnTransient = QuranSurahAudioManager.isPlaying.value
                pausedAzkarOnTransient = RealAzkarAudioManager.isPlaying.value
                pausedRadioStationIdOnTransient = if (QuranRadioPlayerManager.isPlaying.value) {
                    QuranRadioPlayerManager.currentStation.value?.id
                } else null

                if (pausedMushafOnTransient) QuranMushafAudioManager.pause()
                if (pausedSurahOnTransient) QuranSurahAudioManager.pause(applicationContext)
                if (pausedAzkarOnTransient) RealAzkarAudioManager.pause(applicationContext)
                if (pausedRadioStationIdOnTransient != null) QuranRadioPlayerManager.pause(applicationContext)
                refreshNotificationFromActiveState()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                // Keep playing gently
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                if (!AudioSynthService.isPlaying.value) {
                    if (pausedMushafOnTransient) {
                        QuranMushafAudioManager.resume(applicationContext)
                    } else if (pausedSurahOnTransient) {
                        QuranSurahAudioManager.togglePlayPause(applicationContext)
                    } else if (pausedAzkarOnTransient) {
                        RealAzkarAudioManager.togglePlayPause(applicationContext)
                    } else if (pausedRadioStationIdOnTransient != null) {
                        QuranRadioPlayerManager.resume(applicationContext)
                    }
                }
                pausedMushafOnTransient = false
                pausedSurahOnTransient = false
                pausedAzkarOnTransient = false
                pausedRadioStationIdOnTransient = null
                refreshNotificationFromActiveState()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        createNotificationChannel()
        initMediaSession()
        try {
            val filter = android.content.IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(becomingNoisyReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                registerReceiver(becomingNoisyReceiver, filter)
            }
            noisyReceiverRegistered = true
        } catch (_: Throwable) {}
    }

    private fun initMediaSession() {
        if (mediaSession != null) return
        try {
            val openIntent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val sessionActivity = PendingIntent.getActivity(
                this,
                401,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            mediaSession = MediaSession(this, "OmarGlobalAudioSession").apply {
                @Suppress("DEPRECATION")
                setFlags(
                    MediaSession.FLAG_HANDLES_MEDIA_BUTTONS or
                        MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS
                )
                setSessionActivity(sessionActivity)
                setCallback(object : MediaSession.Callback() {
                    override fun onPlay() {
                        if (!isAnyPlaybackActive()) {
                            handleTogglePlayPause()
                        } else {
                            refreshNotificationFromActiveState()
                        }
                    }

                    override fun onPause() {
                        handlePausePlayback()
                    }

                    override fun onSkipToNext() {
                        handleNextTrack()
                    }

                    override fun onSkipToPrevious() {
                        handlePreviousTrack()
                    }

                    override fun onStop() {
                        stopAllAudioAndSelf()
                    }

                    override fun onSeekTo(pos: Long) {
                        val targetMs = pos.coerceAtLeast(0L)
                        when {
                            RealAzkarAudioManager.hasActiveSession() -> {
                                RealAzkarAudioManager.seekTo(targetMs)
                            }
                            QuranMushafAudioManager.isPlaying.value || QuranMushafAudioManager.currentTitle.value.isNotBlank() -> {
                                QuranMushafAudioManager.seekTo(targetMs.toInt())
                            }
                            QuranSurahAudioManager.isPlaying.value || QuranSurahAudioManager.isLoading.value -> {
                                QuranSurahAudioManager.seekTo(targetMs.toInt())
                            }
                        }
                        refreshNotificationFromActiveState()
                    }
                })
                isActive = true
            }
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    private fun handlePausePlayback() {
        when {
            AudioSynthService.isPlaying.value -> {
                AudioSynthService.stopSound()
                stopAllAudioAndSelf()
                return
            }
            RealAzkarAudioManager.isPlaying.value -> {
                RealAzkarAudioManager.pause(applicationContext)
            }
            QuranRadioPlayerManager.isPlaying.value -> {
                QuranRadioPlayerManager.pause(applicationContext)
            }
            QuranMushafAudioManager.isPlaying.value -> {
                QuranMushafAudioManager.pause()
            }
            QuranSurahAudioManager.isPlaying.value -> {
                QuranSurahAudioManager.pause(applicationContext)
            }
        }
        refreshNotificationFromActiveState()
    }

    private fun promoteToForegroundSafely() {
        try {
            val notification = buildGlobalMediaNotification(
                title = currentTitle,
                subtitle = currentSubtitle,
                sourceBadge = currentSourceBadge,
                isPlaying = currentIsPlaying,
                progressPercent = currentProgressPercent,
                repeatLabel = currentRepeatLabel
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceCompat.startForeground(
                    this,
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent == null || intent.action == null) {
            promoteToForegroundSafely()
            stopEverythingAndCleanup()
            return START_NOT_STICKY
        }
        val action = intent.action ?: return START_NOT_STICKY

        when (action) {
            ACTION_STOP_PLAYBACK -> {
                promoteToForegroundSafely()
                stopAllAudioAndSelf()
                return START_NOT_STICKY
            }

            ACTION_TOGGLE_PLAY_PAUSE -> {
                promoteToForegroundSafely()
                handleTogglePlayPause()
                return START_STICKY
            }

            ACTION_NEXT_TRACK -> {
                promoteToForegroundSafely()
                handleNextTrack()
                return START_STICKY
            }

            ACTION_PREVIOUS_TRACK -> {
                promoteToForegroundSafely()
                handlePreviousTrack()
                return START_STICKY
            }

            ACTION_CYCLE_REPEAT -> {
                promoteToForegroundSafely()
                handleCycleRepeat()
                return START_STICKY
            }

            ACTION_START_PLAYBACK -> {
                val soundId = intent.getStringExtra(EXTRA_SOUND_ID)
                val customTitle = intent.getStringExtra(EXTRA_CUSTOM_TITLE)
                val customSubtitle = intent.getStringExtra(EXTRA_CUSTOM_SUBTITLE)
                val customSourceBadge = intent.getStringExtra(EXTRA_SOURCE_BADGE)
                val isPlayingExtra = intent.getBooleanExtra(EXTRA_IS_PLAYING, true)
                val progressExtra = intent.getIntExtra(EXTRA_PROGRESS_PERCENT, -1)
                val repeatExtra = intent.getStringExtra(EXTRA_REPEAT_LABEL)
                val volume = intent.getFloatExtra(EXTRA_VOLUME, 1.0f)
                val isCustomMedia = intent.getBooleanExtra(EXTRA_IS_CUSTOM_MEDIA, false)

                val soundType = SoundType.entries.find { it.id == soundId } ?: SoundType.ATHAN_MAKKAH

                if (!customTitle.isNullOrBlank()) {
                    explicitSynthTitle = customTitle
                }
                if (!customSubtitle.isNullOrBlank()) {
                    explicitSynthSubtitle = customSubtitle
                }
                currentTitle = customTitle ?: soundType.titleAr
                currentSubtitle = customSubtitle ?: soundType.subtitleAr
                currentSourceBadge = customSourceBadge ?: resolveSourceBadge()
                currentIsPlaying = isPlayingExtra
                if (progressExtra >= 0) {
                    currentProgressPercent = progressExtra
                }
                if (!repeatExtra.isNullOrBlank()) {
                    currentRepeatLabel = repeatExtra
                }

                // 1. If an alert sound is active or non-custom media was requested, never display the Quran media bar
                if (!isCustomMedia || AudioSynthService.isPlaying.value || AudioSynthService.isLoopingActiveNow()) {
                    promoteToForegroundSafely()
                    stopEverythingAndCleanup()
                    if (!isCustomMedia) {
                        AudioSynthService.playSoundDirect(
                            context = applicationContext,
                            soundType = soundType,
                            volume = volume
                        )
                    }
                    return START_NOT_STICKY
                }

                // 2. Promote to Foreground immediately with Global Media Player Notification
                promoteToForegroundSafely()

                // 3. Acquire Partial WakeLock so CPU does not sleep mid-playback
                acquireWakeLock()

                // 4. Request Audio Focus for custom media (Quran/Radio/Azkar)
                requestAudioFocus()

                // 5. Monitor playback & live progress updates
                startPlaybackMonitor()
            }
        }

        return START_STICKY
    }

    private fun handleTogglePlayPause() {
        when {
            AudioSynthService.isPlaying.value -> {
                AudioSynthService.stopSound()
                stopAllAudioAndSelf()
                return
            }
            RealAzkarAudioManager.hasActiveSession() -> {
                RealAzkarAudioManager.togglePlayPause(applicationContext)
            }
            QuranRadioPlayerManager.isPlaying.value || QuranRadioPlayerManager.isBuffering.value || (QuranRadioPlayerManager.currentStation.value != null && !QuranMushafAudioManager.isPlaying.value && !QuranSurahAudioManager.isPlaying.value && QuranMushafAudioManager.currentTitle.value.isBlank()) -> {
                val station = QuranRadioPlayerManager.currentStation.value
                if (station != null) {
                    QuranRadioPlayerManager.togglePlayPause(applicationContext, station)
                }
            }
            QuranMushafAudioManager.isPlaying.value || QuranMushafAudioManager.currentTitle.value.isNotBlank() -> {
                if (QuranMushafAudioManager.isPlaying.value) {
                    QuranMushafAudioManager.pause()
                } else {
                    QuranMushafAudioManager.resume(applicationContext)
                }
            }
            else -> {
                QuranSurahAudioManager.togglePlayPause(applicationContext)
            }
        }
        refreshNotificationFromActiveState()
    }

    private fun handleNextTrack() {
        when {
            RealAzkarAudioManager.hasActiveSession() -> {
                RealAzkarAudioManager.nextTrack(applicationContext)
            }
            QuranMushafAudioManager.isPlaying.value || QuranMushafAudioManager.currentTitle.value.isNotBlank() -> {
                QuranMushafAudioManager.nextPageRecitation(applicationContext)
            }
            QuranRadioPlayerManager.isPlaying.value || QuranRadioPlayerManager.currentStation.value != null -> {
                QuranRadioPlayerManager.nextStation(applicationContext)
            }
            QuranSurahAudioManager.isAyahMode.value -> {
                QuranSurahAudioManager.nextAyah(applicationContext)
            }
            else -> {
                QuranSurahAudioManager.nextSurah(applicationContext)
            }
        }
        refreshNotificationFromActiveState()
    }

    private fun handlePreviousTrack() {
        when {
            RealAzkarAudioManager.hasActiveSession() -> {
                RealAzkarAudioManager.previousTrack(applicationContext)
            }
            QuranMushafAudioManager.isPlaying.value || QuranMushafAudioManager.currentTitle.value.isNotBlank() -> {
                QuranMushafAudioManager.previousPageRecitation(applicationContext)
            }
            QuranRadioPlayerManager.isPlaying.value || QuranRadioPlayerManager.currentStation.value != null -> {
                QuranRadioPlayerManager.previousStation(applicationContext)
            }
            QuranSurahAudioManager.isAyahMode.value -> {
                QuranSurahAudioManager.previousAyah(applicationContext)
            }
            else -> {
                QuranSurahAudioManager.previousSurah(applicationContext)
            }
        }
        refreshNotificationFromActiveState()
    }

    private fun handleCycleRepeat() {
        when {
            RealAzkarAudioManager.hasActiveSession() -> {
                val speed = RealAzkarAudioManager.cyclePlaybackSpeed()
                currentRepeatLabel = "⚡ ${speed}x"
            }
            QuranMushafAudioManager.isPlaying.value || QuranMushafAudioManager.currentTitle.value.isNotBlank() -> {
                val mode = QuranMushafAudioManager.cycleRepeatMode()
                currentRepeatLabel = "🔁 ${mode.labelAr}"
            }
            QuranRadioPlayerManager.isPlaying.value || QuranRadioPlayerManager.currentStation.value != null -> {
                currentRepeatLabel = "📡 بث مباشر"
            }
            else -> {
                val mode = QuranSurahAudioManager.cycleRepeatMode()
                currentRepeatLabel = "🔁 ${mode.labelAr}"
            }
        }
        refreshNotificationFromActiveState()
    }

    private fun resolveSourceBadge(): String {
        return when {
            RealAzkarAudioManager.hasActiveSession() -> "الأذكار الصوتية • صوت حقيقي 🎧"
            QuranRadioPlayerManager.isPlaying.value || QuranRadioPlayerManager.isBuffering.value -> "إذاعة القرآن المباشرة • LIVE"
            QuranMushafAudioManager.isPlaying.value || QuranMushafAudioManager.currentTitle.value.isNotBlank() -> "المصحف المرتل • HD"
            QuranSurahAudioManager.isPlaying.value -> "تلاوة السور • HD"
            else -> "المشغل الصوتي الإسلامي"
        }
    }

    private fun refreshNotificationFromActiveState() {
        if (AudioSynthService.isPlaying.value || AudioSynthService.isLoopingActiveNow()) {
            stopEverythingAndCleanup()
            return
        }
        val isAzkarActive = RealAzkarAudioManager.hasActiveSession()
        val isMushafActive = QuranMushafAudioManager.isPlaying.value || QuranMushafAudioManager.currentTitle.value.isNotBlank()
        val isSurahActive = QuranSurahAudioManager.isPlaying.value || QuranSurahAudioManager.isLoading.value
        val isRadioActive = QuranRadioPlayerManager.isPlaying.value || QuranRadioPlayerManager.isBuffering.value || QuranRadioPlayerManager.currentStation.value != null

        var sessionDurationMs = 0L
        var sessionPositionMs = 0L
        var sessionSpeed = 1.0f
        var sessionBuffering = false
        var sessionLive = false

        when {
            isAzkarActive -> {
                currentTitle = RealAzkarAudioManager.currentTitle.value.ifBlank { "الأذكار الصوتية" }
                currentSubtitle = RealAzkarAudioManager.currentSubtitle.value.ifBlank { "صوت بشري حقيقي" }
                currentSourceBadge = "الأذكار الصوتية • صوت حقيقي 🎧"
                currentIsPlaying = RealAzkarAudioManager.isPlaying.value || RealAzkarAudioManager.isBuffering.value
                currentProgressPercent = RealAzkarAudioManager.getProgressPercent()
                currentRepeatLabel = if (RealAzkarAudioManager.isAutoAdvanceActive()) "🔁 تلقائي" else "🎧 صوت حقيقي"
                sessionDurationMs = RealAzkarAudioManager.durationMs.value.coerceAtLeast(0L)
                sessionPositionMs = RealAzkarAudioManager.currentPositionMs.value.coerceAtLeast(0L)
                sessionSpeed = RealAzkarAudioManager.playbackSpeed.value
                sessionBuffering = RealAzkarAudioManager.isBuffering.value && !RealAzkarAudioManager.isPlaying.value
            }
            isMushafActive -> {
                val mushafSleepSec = QuranMushafAudioManager.sleepTimerRemainingSeconds.value
                val sleepBadge = if (mushafSleepSec > 0) {
                    " • ⏱ ${mushafSleepSec / 60}:${String.format(java.util.Locale.US, "%02d", mushafSleepSec % 60)}"
                } else ""
                currentTitle = QuranMushafAudioManager.currentTitle.value.ifBlank { "تلاوة المصحف الشريف" }
                currentSubtitle = "القارئ ${QuranMushafAudioManager.getReciterNameAr()}"
                currentSourceBadge = "المصحف المرتل • ص ${QuranMushafAudioManager.currentPage.value}$sleepBadge"
                currentIsPlaying = QuranMushafAudioManager.isPlaying.value
                currentProgressPercent = QuranMushafAudioManager.getProgressPercent()
                currentRepeatLabel = "🔁 ${QuranMushafAudioManager.repeatMode.value.labelAr}"
                sessionDurationMs = QuranMushafAudioManager.durationMs.value.toLong().coerceAtLeast(0L)
                sessionPositionMs = QuranMushafAudioManager.currentPositionMs.value.toLong().coerceAtLeast(0L)
                sessionSpeed = QuranMushafAudioManager.playbackSpeed.value
                sessionBuffering = QuranMushafAudioManager.isLoading.value && !QuranMushafAudioManager.isPlaying.value
            }
            isSurahActive -> {
                val sleepSec = QuranSurahAudioManager.sleepTimerRemainingSeconds.value
                val sleepBadge = if (sleepSec > 0) {
                    " • ⏱ ${sleepSec / 60}:${String.format(java.util.Locale.US, "%02d", sleepSec % 60)}"
                } else ""
                currentTitle = QuranSurahAudioManager.getDisplayTitle()
                currentSubtitle = "القارئ ${QuranSurahAudioManager.currentReciterName.value}"
                currentSourceBadge = "تلاوة السور والآيات • HD$sleepBadge"
                currentIsPlaying = QuranSurahAudioManager.isPlaying.value
                currentProgressPercent = QuranSurahAudioManager.getProgressPercent()
                currentRepeatLabel = "🔁 ${QuranSurahAudioManager.repeatMode.value.labelAr}"
                sessionDurationMs = QuranSurahAudioManager.durationMs.value.toLong().coerceAtLeast(0L)
                sessionPositionMs = QuranSurahAudioManager.currentPositionMs.value.toLong().coerceAtLeast(0L)
                sessionBuffering = QuranSurahAudioManager.isLoading.value && !QuranSurahAudioManager.isPlaying.value
            }
            isRadioActive -> {
                val st = QuranRadioPlayerManager.currentStation.value
                currentTitle = st?.titleAr ?: "إذاعة القرآن الكريم"
                currentSubtitle = st?.subtitleAr ?: "بث مباشر على مدار الساعة"
                currentSourceBadge = "إذاعة القرآن المباشرة • 24/7"
                currentIsPlaying = QuranRadioPlayerManager.isPlaying.value || QuranRadioPlayerManager.isBuffering.value
                currentProgressPercent = 100
                currentRepeatLabel = "📡 مباشر"
                sessionLive = true
                sessionBuffering = QuranRadioPlayerManager.isBuffering.value && !QuranRadioPlayerManager.isPlaying.value
            }
        }

        updateMediaSessionState(
            title = currentTitle,
            subtitle = currentSubtitle,
            sourceBadge = currentSourceBadge,
            isPlaying = currentIsPlaying,
            durationMs = sessionDurationMs,
            positionMs = sessionPositionMs,
            speed = sessionSpeed,
            isBuffering = sessionBuffering,
            isLive = sessionLive
        )

        val notification = buildGlobalMediaNotification(
            title = currentTitle,
            subtitle = currentSubtitle,
            sourceBadge = currentSourceBadge,
            isPlaying = currentIsPlaying,
            progressPercent = currentProgressPercent,
            repeatLabel = currentRepeatLabel
        )
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        nm?.notify(NOTIFICATION_ID, notification)
    }

    private fun updateMediaSessionState(
        title: String,
        subtitle: String,
        sourceBadge: String,
        isPlaying: Boolean,
        durationMs: Long,
        positionMs: Long,
        speed: Float,
        isBuffering: Boolean,
        isLive: Boolean
    ) {
        val session = mediaSession ?: return
        try {
            val metadata = MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, title)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, subtitle)
                .putString(MediaMetadata.METADATA_KEY_ALBUM, sourceBadge)
                .putLong(MediaMetadata.METADATA_KEY_DURATION, if (isLive) -1L else durationMs.coerceAtLeast(0L))
                .build()
            session.setMetadata(metadata)

            val stateCode = when {
                isBuffering -> PlaybackState.STATE_BUFFERING
                isPlaying -> PlaybackState.STATE_PLAYING
                else -> PlaybackState.STATE_PAUSED
            }
            val baseActions = PlaybackState.ACTION_PLAY or
                PlaybackState.ACTION_PAUSE or
                PlaybackState.ACTION_PLAY_PAUSE or
                PlaybackState.ACTION_SKIP_TO_NEXT or
                PlaybackState.ACTION_SKIP_TO_PREVIOUS or
                PlaybackState.ACTION_STOP
            val actions = if (isLive) baseActions else (baseActions or PlaybackState.ACTION_SEEK_TO)

            val state = PlaybackState.Builder()
                .setActions(actions)
                .setState(
                    stateCode,
                    positionMs.coerceAtLeast(0L),
                    if (isPlaying) speed.coerceAtLeast(0.5f) else 0f,
                    SystemClock.elapsedRealtime()
                )
                .build()
            session.setPlaybackState(state)
            if (!session.isActive) {
                session.isActive = true
            }
        } catch (_: Throwable) {}
    }

    private fun isAnyPlaybackActive(): Boolean {
        if (AudioSynthService.isPlaying.value || AudioSynthService.isLoopingActiveNow()) {
            return false
        }
        return RealAzkarAudioManager.isPlaying.value ||
            RealAzkarAudioManager.isBuffering.value ||
            QuranMushafAudioManager.isPlaying.value ||
            QuranMushafAudioManager.isLoading.value ||
            QuranSurahAudioManager.isPlaying.value ||
            QuranSurahAudioManager.isLoading.value ||
            QuranRadioPlayerManager.isPlaying.value ||
            QuranRadioPlayerManager.isBuffering.value
    }

    private fun isAnyPlaybackActiveOrPaused(): Boolean {
        if (AudioSynthService.isPlaying.value || AudioSynthService.isLoopingActiveNow()) {
            return false
        }
        return isAnyPlaybackActive() ||
            RealAzkarAudioManager.hasActiveSession() ||
            QuranMushafAudioManager.currentTitle.value.isNotBlank() ||
            QuranRadioPlayerManager.currentStation.value != null
    }

    private fun startPlaybackMonitor() {
        monitorJob?.cancel()
        monitorJob = serviceScope.launch {
            var idleSeconds = 0
            var emptyTicks = 0
            while (true) {
                delay(1500)
                if (isAnyPlaybackActive()) {
                    idleSeconds = 0
                    emptyTicks = 0
                    refreshNotificationFromActiveState()
                } else if (isAnyPlaybackActiveOrPaused()) {
                    emptyTicks = 0
                    // Paused state: keep notification alive so user can resume from notification shade!
                    refreshNotificationFromActiveState()
                    idleSeconds += 1
                    if (idleSeconds > 600) { // 15 minutes paused timeout
                        stopEverythingAndCleanup()
                        break
                    }
                } else {
                    emptyTicks += 1
                    if (emptyTicks >= 3) {
                        stopEverythingAndCleanup()
                        break
                    }
                }
            }
        }
    }

    private fun stopAllAudioAndSelf() {
        monitorJob?.cancel()
        AudioSynthService.stopSound()
        RealAzkarAudioManager.stopPlaybackOnly()
        QuranMushafAudioManager.stopPlayback()
        QuranSurahAudioManager.stopPlaybackOnly()
        QuranRadioPlayerManager.stop()
        stopEverythingAndCleanup()
    }

    private fun stopEverythingAndCleanup() {
        monitorJob?.cancel()
        abandonAudioFocus()
        releaseWakeLock()
        try {
            mediaSession?.isActive = false
            mediaSession?.release()
        } catch (_: Throwable) {}
        mediaSession = null
        try {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } catch (_: Exception) {
        }
        stopSelf()
    }

    private fun acquireWakeLock() {
        try {
            if (wakeLock == null) {
                val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager
                wakeLock = powerManager?.newWakeLock(
                    PowerManager.PARTIAL_WAKE_LOCK,
                    "OmarApp:GlobalMediaPlaybackWakeLock"
                )?.apply {
                    setReferenceCounted(false)
                }
            }
            if (wakeLock?.isHeld == false) {
                wakeLock?.acquire(60 * 60 * 1000L) // Max 60 minutes safety timeout
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun releaseWakeLock() {
        try {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun requestAudioFocus() {
        if (audioFocusRequest != null) return
        try {
            val am = audioManager ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()

                val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(attrs)
                    .setAcceptsDelayedFocusGain(true)
                    .setOnAudioFocusChangeListener(focusChangeListener)
                    .build()

                audioFocusRequest = request
                am.requestAudioFocus(request)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    focusChangeListener,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun abandonAudioFocus() {
        try {
            val am = audioManager ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(focusChangeListener)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            audioFocusRequest = null
        }
    }

    private fun buildGlobalMediaNotification(
        title: String,
        subtitle: String,
        sourceBadge: String,
        isPlaying: Boolean,
        progressPercent: Int,
        repeatLabel: String
    ): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prevPendingIntent = createServiceActionPendingIntent(ACTION_PREVIOUS_TRACK, 101)
        val playPausePendingIntent = createServiceActionPendingIntent(ACTION_TOGGLE_PLAY_PAUSE, 102)
        val nextPendingIntent = createServiceActionPendingIntent(ACTION_NEXT_TRACK, 103)
        val repeatPendingIntent = createServiceActionPendingIntent(ACTION_CYCLE_REPEAT, 104)
        val stopPendingIntent = createServiceActionPendingIntent(ACTION_STOP_PLAYBACK, 105)

        val playPauseDrawable = if (isPlaying) {
            android.R.drawable.ic_media_pause
        } else {
            android.R.drawable.ic_media_play
        }
        val statusText = if (isPlaying) "● يُتلى الآن" else "⏸ متوقف مؤقتاً"
        val isPrayerAlarmPlayback = AudioSynthService.isPlaying.value ||
            sourceBadge.contains("الأذان") ||
            subtitle.contains("مواقيت الصلاة")

        val badgeEmoji = when {
            sourceBadge.contains("إذاعة") -> "📻"
            isPrayerAlarmPlayback -> "🕌"
            else -> "📖"
        }

        val activeChannelId = if (isPrayerAlarmPlayback) ALARM_CHANNEL_ID else CHANNEL_ID

        val builder = NotificationCompat.Builder(this, activeChannelId)
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setContentTitle(title)
            .setContentText("$subtitle • $statusText")
            .setSubText(sourceBadge)
            .setOngoing(isPlaying)
            .setOnlyAlertOnce(true)
            .setDefaults(0)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(if (isPrayerAlarmPlayback) NotificationCompat.PRIORITY_MAX else NotificationCompat.PRIORITY_HIGH)
            .setCategory(if (isPrayerAlarmPlayback) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_TRANSPORT)
            .setContentIntent(contentPendingIntent)
            .setDeleteIntent(stopPendingIntent)

        try {
            val collapsedView = RemoteViews(packageName, R.layout.notification_media_collapsed).apply {
                setTextViewText(R.id.tv_media_art_badge, badgeEmoji)
                setTextViewText(R.id.tv_media_title, title)
                setTextViewText(R.id.tv_media_subtitle, "$subtitle • $statusText")
                setImageViewResource(R.id.btn_media_play_pause, playPauseDrawable)

                setOnClickPendingIntent(R.id.btn_media_prev, prevPendingIntent)
                setOnClickPendingIntent(R.id.btn_media_play_pause, playPausePendingIntent)
                setOnClickPendingIntent(R.id.btn_media_next, nextPendingIntent)
                setOnClickPendingIntent(R.id.btn_media_close, stopPendingIntent)
            }

            val expandedView = RemoteViews(packageName, R.layout.notification_media_expanded).apply {
                setTextViewText(R.id.tv_media_art_badge, badgeEmoji)
                setTextViewText(R.id.tv_media_source_badge, sourceBadge)
                setTextViewText(R.id.tv_media_status_badge, statusText)
                setTextViewText(R.id.tv_media_title, title)
                setTextViewText(R.id.tv_media_subtitle, subtitle)
                setProgressBar(R.id.pb_media_progress, 100, progressPercent.coerceIn(0, 100), false)
                setTextViewText(R.id.btn_media_repeat, repeatLabel)
                setImageViewResource(R.id.btn_media_play_pause, playPauseDrawable)

                setOnClickPendingIntent(R.id.btn_media_repeat, repeatPendingIntent)
                setOnClickPendingIntent(R.id.btn_media_prev, prevPendingIntent)
                setOnClickPendingIntent(R.id.btn_media_play_pause, playPausePendingIntent)
                setOnClickPendingIntent(R.id.btn_media_next, nextPendingIntent)
                setOnClickPendingIntent(R.id.btn_media_close, stopPendingIntent)
            }

            builder.setCustomContentView(collapsedView)
            builder.setCustomBigContentView(expandedView)
            builder.setStyle(NotificationCompat.DecoratedCustomViewStyle())
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback standard actions if RemoteViews fails on an exotic OEM ROM
            builder
                .addAction(android.R.drawable.ic_media_previous, "السابق", prevPendingIntent)
                .addAction(playPauseDrawable, if (isPlaying) "إيقاف مؤقت" else "تشغيل", playPausePendingIntent)
                .addAction(android.R.drawable.ic_media_next, "التالي", nextPendingIntent)
                .addAction(android.R.drawable.ic_menu_close_clear_cancel, "إغلاق", stopPendingIntent)
        }

        return builder.build()
    }

    private fun createServiceActionPendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, AudioService::class.java).apply {
            this.action = action
        }
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            try {
                nm?.deleteNotificationChannel("omar_audio_playback_channel")
                nm?.deleteNotificationChannel("omar_audio_playback_channel_v2")
            } catch (_: Throwable) {}

            val channel = NotificationChannel(
                CHANNEL_ID,
                "مشغل الصوتيات والقرآن العالمي",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "إشعار التحكم الكامل في تلاوات القرآن الكريم، الإذاعة المباشرة، والأذان خارج الإشعارات الصامتة"
                setShowBadge(true)
                setSound(null, null)
                enableVibration(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            nm?.createNotificationChannel(channel)

            val alarmAudioAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val alarmChannel = NotificationChannel(
                ALARM_CHANNEL_ID,
                "خدمة تشغيل الأذان والتنبيهات الفورية",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "خدمة إيقاظ الهاتف وتشغيل الأذان والتنبيهات في وضع السكون العميق"
                setShowBadge(true)
                setBypassDnd(true)
                setSound(null, alarmAudioAttrs)
                enableVibration(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            nm?.createNotificationChannel(alarmChannel)
        }
    }

    override fun onDestroy() {
        if (noisyReceiverRegistered) {
            try {
                unregisterReceiver(becomingNoisyReceiver)
            } catch (_: Throwable) {}
            noisyReceiverRegistered = false
        }
        monitorJob?.cancel()
        serviceScope.cancel()
        abandonAudioFocus()
        releaseWakeLock()
        try {
            mediaSession?.isActive = false
            mediaSession?.release()
        } catch (_: Throwable) {}
        mediaSession = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "omar_audio_playback_active_v3"
        private const val ALARM_CHANNEL_ID = "omar_audio_alarm_foreground_v1"
        private const val NOTIFICATION_ID = 4401

        const val ACTION_START_PLAYBACK = "com.example.service.action.START_AUDIO_PLAYBACK"
        const val ACTION_STOP_PLAYBACK = "com.example.service.action.STOP_AUDIO_PLAYBACK"
        const val ACTION_TOGGLE_PLAY_PAUSE = "com.example.service.action.TOGGLE_PLAY_PAUSE"
        const val ACTION_NEXT_TRACK = "com.example.service.action.NEXT_TRACK"
        const val ACTION_PREVIOUS_TRACK = "com.example.service.action.PREVIOUS_TRACK"
        const val ACTION_CYCLE_REPEAT = "com.example.service.action.CYCLE_REPEAT"

        const val EXTRA_SOUND_ID = "extra_sound_id"
        const val EXTRA_CUSTOM_TITLE = "extra_custom_title"
        const val EXTRA_CUSTOM_SUBTITLE = "extra_custom_subtitle"
        const val EXTRA_SOURCE_BADGE = "extra_source_badge"
        const val EXTRA_IS_PLAYING = "extra_is_playing"
        const val EXTRA_PROGRESS_PERCENT = "extra_progress_percent"
        const val EXTRA_REPEAT_LABEL = "extra_repeat_label"
        const val EXTRA_VOLUME = "extra_volume"
        const val EXTRA_IS_CUSTOM_MEDIA = "extra_is_custom_media"

        fun startPlayback(
            context: Context,
            soundType: SoundType,
            volume: Float = 1.0f,
            customTitle: String? = null,
            customSubtitle: String? = null
        ) {
            dismissForAlert(context)
            AudioSynthService.playSoundDirect(context.applicationContext, soundType, volume)
        }

        fun dismissForAlert(context: Context) {
            try {
                val stopIntent = Intent(context.applicationContext, AudioService::class.java)
                context.applicationContext.stopService(stopIntent)
            } catch (_: Throwable) {}
        }

        fun startCustomPlayback(
            context: Context,
            title: String,
            subtitle: String,
            sourceBadge: String? = null,
            isPlaying: Boolean = true,
            progressPercent: Int = -1,
            repeatLabel: String? = null
        ) {
            if (AudioSynthService.isPlaying.value || AudioSynthService.isLoopingActiveNow()) {
                dismissForAlert(context)
                return
            }
            val intent = Intent(context.applicationContext, AudioService::class.java).apply {
                action = ACTION_START_PLAYBACK
                putExtra(EXTRA_IS_CUSTOM_MEDIA, true)
                putExtra(EXTRA_CUSTOM_TITLE, title)
                putExtra(EXTRA_CUSTOM_SUBTITLE, subtitle)
                putExtra(EXTRA_IS_PLAYING, isPlaying)
                sourceBadge?.let { putExtra(EXTRA_SOURCE_BADGE, it) }
                if (progressPercent >= 0) putExtra(EXTRA_PROGRESS_PERCENT, progressPercent)
                repeatLabel?.let { putExtra(EXTRA_REPEAT_LABEL, it) }
            }
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.applicationContext.startForegroundService(intent)
                } else {
                    context.applicationContext.startService(intent)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        fun stopIfIdle(context: Context) {
            val anyActive = QuranMushafAudioManager.isPlaying.value ||
                QuranMushafAudioManager.isLoading.value ||
                QuranSurahAudioManager.isPlaying.value ||
                QuranSurahAudioManager.isLoading.value ||
                QuranRadioPlayerManager.isPlaying.value ||
                QuranRadioPlayerManager.isBuffering.value ||
                RealAzkarAudioManager.isPlaying.value ||
                RealAzkarAudioManager.isBuffering.value
            if (!anyActive) {
                dismissForAlert(context)
            }
        }

        fun stopCustomPlayback(context: Context) {
            stopIfIdle(context)
        }

        fun stopPlayback(context: Context) {
            try {
                AudioSynthService.stopSound()
                val stopIntent = Intent(context.applicationContext, AudioService::class.java).apply {
                    action = ACTION_STOP_PLAYBACK
                }
                context.applicationContext.stopService(stopIntent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
