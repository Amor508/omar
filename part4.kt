                            stopSound()
                        }
                    }
                    .build()
                audioFocusRequest = req
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    { focusChange ->
                        if (focusChange == AudioManager.AUDIOFOCUS_LOSS) {
                            stopSound()
                        }
                    },
                    when (category) {
                        SoundCategory.ATHAN, SoundCategory.IQAMA -> AudioManager.STREAM_ALARM
                        SoundCategory.TAWASHIH -> AudioManager.STREAM_MUSIC
                        else -> AudioManager.STREAM_NOTIFICATION
                    },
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

    private fun getRawResourceForSound(soundType: SoundType): Int? {
        return when (soundType) {
            SoundType.ATHAN_MANSHI -> R.raw.adhan_minshawi
            SoundType.ATHAN_MAKKAH -> R.raw.adhan_makkah
            SoundType.ATHAN_MADINAH -> R.raw.adhan_madinah
            SoundType.ATHAN_AQSA -> R.raw.adhan_alaqsa
            SoundType.ATHAN_EGYPT -> R.raw.adhan_egypt
            SoundType.ATHAN_FAJR -> R.raw.adhan_fajr
            SoundType.ATHAN_AFASY -> R.raw.adhan_afasy
            SoundType.ATHAN_NEW_1 -> null
            SoundType.ATHAN_NEW_2 -> null
            SoundType.ATHAN_ABDULBASIT -> R.raw.adhan_abdulbasit
            SoundType.IQAMA_FULL -> R.raw.iqama_makkah_basnawi
            SoundType.IQAMA_MAKKAH_ABBAS -> R.raw.iqama_makkah_abbas
            SoundType.IQAMA_SHORT_TAKBEER -> R.raw.iqama_short_takbeer
            SoundType.IQAMA_CHIME -> R.raw.iqama_call
            SoundType.TAWASHIH_NAQSHBANDI -> R.raw.tawashih_naqshbandi
            SoundType.TAWASHIH_TOBAR -> R.raw.tawashih_tobar
            SoundType.DUA_AFTER_ATHAN -> R.raw.tawashih_naqshbandi
            SoundType.AZKAR_AFTER_PRAYER -> R.raw.tawashih_tobar
            SoundType.CHIME_SERENE_MOSQUE -> R.raw.chime_serene_mosque
            SoundType.CHIME_GENTLE_REMINDER -> R.raw.chime_gentle_reminder
            SoundType.CHIME_SOFT_DAWN -> R.raw.chime_soft_dawn
            SoundType.CHIME_NATURE_1 -> null
            SoundType.CHIME_NATURE_2 -> null
            SoundType.ALERT_PRE_FAJR -> R.raw.alert_pre_fajr
            SoundType.ALERT_PRE_DHUHR -> R.raw.alert_pre_dhuhr
            SoundType.ALERT_PRE_ASR -> R.raw.alert_pre_asr
            SoundType.ALERT_PRE_MAGHRIB -> R.raw.alert_pre_maghrib
            SoundType.ALERT_PRE_ISHA -> R.raw.alert_pre_isha
            SoundType.PRE_PRAYER_ALERT -> R.raw.chime_gentle_reminder
            SoundType.DHIKR_HOURLY -> R.raw.dhikr_reminder
            SoundType.MUTE -> null
        }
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
