
            if (!loadedFromDataSource && cachedFile.exists() && cachedFile.length() > 10240) {
                try {
                    mp.setDataSource(cachedFile.absolutePath)
                    loadedFromDataSource = true
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            // 3. Fallback to online URL only if not locally available
            if (!loadedFromDataSource && !soundType.audioUrl.isNullOrEmpty()) {
                try {
                    mp.setDataSource(soundType.audioUrl)
                    loadedFromDataSource = true
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            // 4. Guaranteed Safety Fallback: Use default bundled Adhan or Chime so sound is never silent
            if (!loadedFromDataSource) {
                try {
                    val fallbackRes = when (soundType.category) {
                        SoundCategory.ATHAN -> R.raw.adhan_makkah
                        SoundCategory.IQAMA -> R.raw.iqama_makkah_basnawi
                        SoundCategory.PRE_REMINDER -> R.raw.chime_gentle_reminder
                        SoundCategory.TAWASHIH -> R.raw.tawashih_naqshbandi
                        else -> R.raw.chime_gentle_reminder
                    }
                    val afd = context.resources.openRawResourceFd(fallbackRes)
                    if (afd != null) {
                        currentAfd = afd
                        mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        loadedFromDataSource = true
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            if (!loadedFromDataSource) {
                stopSound()
                return
            }

            // Calculate effective volume ensuring it remains audible
            val vol = volume.coerceIn(0.2f, 1.0f)
            mp.setVolume(vol, vol)
            mp.isLooping = false

            mp.setOnPreparedListener { player ->
                try {
                    _currentlyPlayingSound.value = soundType
                    _isPlaying.value = true
                    player.start()
                } catch (e: Exception) {
                    e.printStackTrace()
                    stopSound()
                }
            }

            mp.setOnCompletionListener { player ->
                releasePlayerInternal(player)
            }

            mp.setOnErrorListener { player, what, extra ->
                // If streaming or file errored, attempt fallback to local raw resource if available
                if (rawResId != null && currentAfd == null) {
                    try {
                        player.reset()
                        val afd = context.resources.openRawResourceFd(rawResId)
                        if (afd != null) {
                            currentAfd = afd
                            player.setAudioAttributes(audioAttributes)
                            player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                            player.setVolume(vol, vol)
                            player.prepareAsync()
                            return@setOnErrorListener true
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                releasePlayerInternal(player)
                true
            }

            mediaPlayer = mp
            mp.prepareAsync()

        } catch (e: Exception) {
            e.printStackTrace()
            stopSound()
        }
    }

    @Synchronized
    fun stopSound() {
        try {
