            mediaPlayer?.let { player ->
                player.setOnPreparedListener(null)
                player.setOnCompletionListener(null)
                player.setOnErrorListener(null)
                if (player.isPlaying) {
                    player.stop()
                }
                player.reset()
                player.release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            mediaPlayer = null
            closeAfdSafely()
            abandonAudioFocusInternal()
            releaseWakeLockInternal()
            _isPlaying.value = false
            _currentlyPlayingSound.value = null
        }
    }

    @Synchronized
    private fun releasePlayerInternal(player: MediaPlayer) {
        try {
            player.setOnPreparedListener(null)
            player.setOnCompletionListener(null)
            player.setOnErrorListener(null)
            player.reset()
            player.release()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            if (mediaPlayer == player) {
                mediaPlayer = null
            }
            closeAfdSafely()
            abandonAudioFocusInternal()
            releaseWakeLockInternal()
            _isPlaying.value = false
            _currentlyPlayingSound.value = null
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
        // Use USAGE_MEDIA and CONTENT_TYPE_MUSIC for all Islamic playback (Athan, Iqama, Tawashih)
        // so that sound routes reliably to media speakers with volume keys control and zero mute suppression
        return when (category) {
            SoundCategory.ATHAN, SoundCategory.IQAMA, SoundCategory.TAWASHIH -> {
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            }
            SoundCategory.PRE_REMINDER, SoundCategory.OTHER -> {
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            }
        }
    }

    private fun requestAudioFocusForCategory(category: SoundCategory, attributes: AudioAttributes) {
        val am = audioManager ?: return
        val focusGain = when (category) {
            SoundCategory.ATHAN, SoundCategory.TAWASHIH -> AudioManager.AUDIOFOCUS_GAIN
            SoundCategory.IQAMA -> AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
            SoundCategory.PRE_REMINDER, SoundCategory.OTHER -> AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(focusGain)
                    .setAudioAttributes(attributes)
                    .setOnAudioFocusChangeListener { focusChange ->
                        // Only stop on permanent loss; do not stop on transient notification ducking!
                        if (focusChange == AudioManager.AUDIOFOCUS_LOSS) {
