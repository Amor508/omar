package com.example.viewmodel

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioSynthService
import com.example.calculator.PrayerTimeCalculator
import com.example.calculator.QiblaCalculator
import com.example.data.CityDatabase
import com.example.data.SettingsDataStore
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.City
import com.example.model.PrayerDaySchedule
import com.example.model.SoundType
import com.example.sensor.QiblaCompassSensor
import com.example.service.DailyQuranHadithWorker
import com.example.service.HourlyDhikrReceiver
import com.example.service.HourlyDhikrScheduler
import com.example.service.PrayerAlarmScheduler
import com.example.service.PrayerForegroundService
import com.example.widget.OmarWidgetUpdater
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsDataStore = SettingsDataStore(application)
    private val compassSensor = QiblaCompassSensor(application)

    private val _settings = MutableStateFlow(settingsDataStore.loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _prayerSchedule = MutableStateFlow<PrayerDaySchedule?>(null)
    val prayerSchedule: StateFlow<PrayerDaySchedule?> = _prayerSchedule.asStateFlow()

    // Qibla state
    val sensorAzimuth: StateFlow<Float> = compassSensor.azimuth
    val sensorAccuracy: StateFlow<Int> = compassSensor.accuracy

    private val _qiblaBearing = MutableStateFlow(0.0)
    val qiblaBearing: StateFlow<Double> = _qiblaBearing.asStateFlow()

    private val _distanceToKaabaKm = MutableStateFlow(0.0)
    val distanceToKaabaKm: StateFlow<Double> = _distanceToKaabaKm.asStateFlow()

    // Audio state
    val isAudioPlaying: StateFlow<Boolean> = AudioSynthService.isPlaying
    val currentlyPlayingSound: StateFlow<SoundType?> = AudioSynthService.currentlyPlayingSound

    // Tasbih state
    private val _tasbihCount = MutableStateFlow(0)
    val tasbihCount: StateFlow<Int> = _tasbihCount.asStateFlow()

    private val _tasbihTarget = MutableStateFlow(33)
    val tasbihTarget: StateFlow<Int> = _tasbihTarget.asStateFlow()

    private val _tasbihPhraseIndex = MutableStateFlow(0)
    val tasbihPhraseIndex: StateFlow<Int> = _tasbihPhraseIndex.asStateFlow()

    val tasbihPhrasesAr = com.example.data.TasbihRepository.PHRASES_AR
    val tasbihPhrasesEn = com.example.data.TasbihRepository.PHRASES_EN

    // Location detection state
    private val _isLocating = MutableStateFlow(false)
    val isLocating: StateFlow<Boolean> = _isLocating.asStateFlow()

    @Volatile
    private var hasTriggeredBackgroundStartup = false
    private var settingsSyncJob: kotlinx.coroutines.Job? = null

    init {
        recalculatePrayerSchedule()
        updateQiblaCalculation()
        // Periodically refresh prayer schedule (isNext / isPassed) and roll over selectedDate at midnight
        viewModelScope.launch {
            var lastObservedToday = getCurrentZoneDate()
            while (true) {
                kotlinx.coroutines.delay(30_000L)
                val todayInZone = getCurrentZoneDate()
                if (_selectedDate.value == lastObservedToday && todayInZone != lastObservedToday) {
                    _selectedDate.value = todayInZone
                }
                lastObservedToday = todayInZone
                recalculatePrayerSchedule()
            }
        }
    }

    private fun getCurrentZoneDate(): LocalDate {
        return try {
            LocalDate.now(java.time.ZoneId.of(_settings.value.customTimeZoneId))
        } catch (_: Throwable) {
            LocalDate.now()
        }
    }

    fun refreshScheduleOnResume() {
        val todayInZone = getCurrentZoneDate()
        if (_selectedDate.value.isBefore(todayInZone)) {
            _selectedDate.value = todayInZone
        }
        recalculatePrayerSchedule()
    }

    /**
     * Runs step-by-step system initialization on background threads for fresh installs and app updates,
     * updating the bottom progress bar (0f..1f) and step index (0..3) without blocking the Main UI Thread.
     */
    suspend fun performAppInitialization(onProgress: (Float, Int) -> Unit) {
        hasTriggeredBackgroundStartup = true
        val app = getApplication<Application>()

        // Step 0: Prepare Tasbih & Core Repositories in background (Surahs & Audio load on-demand to save RAM)
        onProgress(0.20f, 0)
        withContext(Dispatchers.IO) {
            try {
                com.example.data.TasbihRepository.init(app)
                val count = com.example.data.TasbihRepository.getCount(app)
                val target = com.example.data.TasbihRepository.getTarget(app)
                val phraseIdx = com.example.data.TasbihRepository.getPhraseIndex(app)
                withContext(Dispatchers.Main) {
                    _tasbihCount.value = count
                    _tasbihTarget.value = target
                    _tasbihPhraseIndex.value = phraseIdx
                }
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }
        onProgress(0.50f, 1)

        // Step 1: Configure Prayer Times & Qibla (Audio engine initializes lazily on first playback)
        withContext(Dispatchers.Default) {
            recalculatePrayerSchedule()
            updateQiblaCalculation()
        }
        onProgress(0.80f, 2)

        // Step 2: Schedule Adhan, Tawashih, Delayed Prayer, Smart Athkar & Deep-Sleep Watchdog Alarms
        withContext(Dispatchers.IO) {
            try { PrayerAlarmScheduler.scheduleAllPrayerAlarms(app) } catch (e: Throwable) { e.printStackTrace() }
            try { DailyQuranHadithWorker.scheduleDailyWork(app) } catch (e: Throwable) { e.printStackTrace() }
            try { com.example.service.PrayerTimesWorker.schedulePrayerWork(app) } catch (e: Throwable) { e.printStackTrace() }
            if (_settings.value.is15MinPrayerReminderEnabled) {
                try { com.example.service.PrayerReminderWorker.scheduleReminderWork(app) } catch (e: Throwable) { e.printStackTrace() }
            }
            try { OmarWidgetUpdater.updateAllWidgets(app) } catch (e: Throwable) { e.printStackTrace() }
            if (_settings.value.isAlwaysOnServiceEnabled) {
                try {
                    PrayerForegroundService.startService(app)
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
            }
        }
        checkAndAutoUpdateLocationIfTraveled()
        onProgress(1.0f, 3)
    }

    /**
     * Lightweight background initialization for all launches (runs asynchronously off the Main UI thread).
     */
    fun triggerBackgroundStartupIfAlreadyInitialized() {
        if (hasTriggeredBackgroundStartup) return
        hasTriggeredBackgroundStartup = true
        val app = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            try {
                com.example.data.TasbihRepository.init(app)
                val count = com.example.data.TasbihRepository.getCount(app)
                val target = com.example.data.TasbihRepository.getTarget(app)
                val phraseIdx = com.example.data.TasbihRepository.getPhraseIndex(app)
                withContext(Dispatchers.Main) {
                    _tasbihCount.value = count
                    _tasbihTarget.value = target
                    _tasbihPhraseIndex.value = phraseIdx
                }
            } catch (e: Throwable) {
                e.printStackTrace()
            }
            // Wait briefly until initial UI frame is rendered before running background schedulers
            kotlinx.coroutines.delay(400)
            try { PrayerAlarmScheduler.scheduleAllPrayerAlarms(app) } catch (e: Throwable) { e.printStackTrace() }
            try { DailyQuranHadithWorker.scheduleDailyWork(app) } catch (e: Throwable) { e.printStackTrace() }
            try { com.example.service.PrayerTimesWorker.schedulePrayerWork(app) } catch (e: Throwable) { e.printStackTrace() }
            if (_settings.value.is15MinPrayerReminderEnabled) {
                try { com.example.service.PrayerReminderWorker.scheduleReminderWork(app) } catch (e: Throwable) { e.printStackTrace() }
            }
            try { OmarWidgetUpdater.updateAllWidgets(app) } catch (e: Throwable) { e.printStackTrace() }
            if (_settings.value.isAlwaysOnServiceEnabled) {
                try { PrayerForegroundService.startService(app) } catch (e: Throwable) { e.printStackTrace() }
            }
            checkAndAutoUpdateLocationIfTraveled()
        }
    }

    @SuppressLint("MissingPermission")
    fun checkAndAutoUpdateLocationIfTraveled() {
        val context = getApplication<Application>()
        if (!_settings.value.isAutoLocationEnabled) return
        val hasFine = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val hasCoarse = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (!hasFine && !hasCoarse) return

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val fusedClient = LocationServices.getFusedLocationProviderClient(context)
                val lastLoc = try { fusedClient.lastLocation.await() } catch (_: Exception) { null }
                    ?: run {
                        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                        lm?.getProviders(true)?.mapNotNull { p ->
                            try { lm.getLastKnownLocation(p) } catch (_: Exception) { null }
                        }?.minByOrNull { it.accuracy }
                    }
                if (lastLoc != null) {
                    val dist = FloatArray(1)
                    Location.distanceBetween(
                        _settings.value.customLatitude,
                        _settings.value.customLongitude,
                        lastLoc.latitude,
                        lastLoc.longitude,
                        dist
                    )
                    // If user traveled more than 12 km from saved city coordinates, auto-refresh location & prayer schedule
                    if (dist[0] > 12_000f) {
                        withContext(Dispatchers.Main) {
                            requestAutoLocation()
                        }
                    }
                }
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }
    }

    fun startCompass() {
        compassSensor.startListening()
    }

    fun stopCompass() {
        compassSensor.stopListening()
    }

    fun toggleLanguage() {
        val newLang = if (_settings.value.language == AppLanguage.ARABIC) AppLanguage.ENGLISH else AppLanguage.ARABIC
        updateSettings(_settings.value.copy(language = newLang))
    }

    fun updateSettings(newSettings: AppSettings) {
        val prevSettings = _settings.value
        val salawatTimingChanged = prevSettings.isSalawatReminderEnabled != newSettings.isSalawatReminderEnabled ||
            prevSettings.salawatIntervalMinutes != newSettings.salawatIntervalMinutes ||
            prevSettings.isSalawatFridayIntensiveEnabled != newSettings.isSalawatFridayIntensiveEnabled
        _settings.value = newSettings
        try {
            settingsDataStore.saveSettings(newSettings)
        } catch (e: Throwable) {
            e.printStackTrace()
        }
        recalculatePrayerSchedule()
        updateQiblaCalculation()

        val app = getApplication<Application>()
        settingsSyncJob?.cancel()
        settingsSyncJob = viewModelScope.launch(Dispatchers.IO) {
            // Debounce rapid consecutive settings changes (e.g., sliders/toggles) before scheduling alarms
            kotlinx.coroutines.delay(350)
            try { PrayerAlarmScheduler.scheduleAllPrayerAlarms(app, force = true) } catch (e: Throwable) { e.printStackTrace() }

            if (newSettings.isHourlyDhikrEnabled) {
                try { HourlyDhikrScheduler.scheduleNextHourlyDhikr(app) } catch (e: Throwable) { e.printStackTrace() }
            } else {
                try { HourlyDhikrScheduler.cancelHourlyDhikr(app) } catch (e: Throwable) { e.printStackTrace() }
            }

            if (newSettings.isSalawatReminderEnabled) {
                try {
                    com.example.service.SalawatReminderScheduler.scheduleNextSalawatReminder(
                        context = app,
                        forceReset = salawatTimingChanged,
                        refreshMasterRtc = false
                    )
                } catch (e: Throwable) { e.printStackTrace() }
            } else {
                try { com.example.service.SalawatReminderScheduler.cancelSalawatReminder(app) } catch (e: Throwable) { e.printStackTrace() }
            }

            try { com.example.service.AthkarAlarmScheduler.scheduleAthkarAlarms(app) } catch (e: Throwable) { e.printStackTrace() }
            try { com.example.service.SmartAthkarScheduler.scheduleAll(app) } catch (e: Throwable) { e.printStackTrace() }

            if (newSettings.isQuranReminderEnabled) {
                try { com.example.service.QuranReminderScheduler.scheduleQuranReminder(app, forceReplace = true) } catch (e: Throwable) { e.printStackTrace() }
            } else {
                try { com.example.service.QuranReminderScheduler.cancelQuranReminder(app) } catch (e: Throwable) { e.printStackTrace() }
            }

            if (newSettings.is15MinPrayerReminderEnabled) {
                try { com.example.service.PrayerReminderWorker.scheduleReminderWork(app) } catch (e: Throwable) { e.printStackTrace() }
            } else {
                try { com.example.service.PrayerReminderWorker.cancelReminderWork(app) } catch (e: Throwable) { e.printStackTrace() }
            }

            try { OmarWidgetUpdater.updateAllWidgets(app) } catch (e: Throwable) { e.printStackTrace() }

            if (newSettings.isAlwaysOnServiceEnabled) {
                try { PrayerForegroundService.startService(app) } catch (e: Throwable) { e.printStackTrace() }
            } else {
                try { PrayerForegroundService.stopService(app) } catch (e: Throwable) { e.printStackTrace() }
            }
        }
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        recalculatePrayerSchedule()
    }

    fun incrementTasbih() {
        val newCount = com.example.data.TasbihRepository.increment(getApplication(), vibrate = true)
        _tasbihCount.value = newCount
        _tasbihPhraseIndex.value = com.example.data.TasbihRepository.getPhraseIndex(getApplication())
    }

    fun resetTasbih() {
        val newCount = com.example.data.TasbihRepository.reset(getApplication())
        _tasbihCount.value = newCount
    }

    fun ensureSoundPlaying(soundType: SoundType) {
        if (soundType == SoundType.MUTE) return
        val currentPlaying = currentlyPlayingSound.value
        if (currentPlaying == SoundType.DUA_AFTER_ATHAN) return
        if (isAudioPlaying.value) {
            if (currentPlaying == soundType) return
            // Never interrupt active Iftar Cannon / Seasonal audio (e.g. when chained before Maghrib Adhan)
            if (currentPlaying?.category == com.example.model.SoundCategory.SEASONAL) {
                return
            }
            // Never interrupt active Tawashih or Athan with a pre-prayer approaching reminder sound
            if ((currentPlaying?.category == com.example.model.SoundCategory.TAWASHIH ||
                 currentPlaying?.category == com.example.model.SoundCategory.ATHAN) &&
                soundType.category != com.example.model.SoundCategory.ATHAN
            ) {
                return
            }
        }
        AudioSynthService.playSoundWithContext(getApplication(), soundType, _settings.value.azanVolume)
    }

    fun playSoundPreview(soundType: SoundType) {
        if (currentlyPlayingSound.value == soundType && isAudioPlaying.value) {
            AudioSynthService.stopSoundWithContext(getApplication())
        } else {
            AudioSynthService.playSoundWithContext(getApplication(), soundType, _settings.value.azanVolume)
        }
    }

    fun stopSound() {
        AudioSynthService.stopSoundWithContext(getApplication())
    }

    fun selectCity(city: City) {
        val updated = _settings.value.copy(
            isAutoLocationEnabled = false,
            customCityNameAr = city.nameAr,
            customCityNameEn = city.nameEn,
            customLatitude = city.latitude,
            customLongitude = city.longitude,
            customTimeZoneId = city.timeZoneId
        )
        updateSettings(updated)
    }

    fun sendTestHourlyNotification() {
        HourlyDhikrReceiver.showHourlyNotification(
            getApplication(),
            _settings.value.language == AppLanguage.ARABIC,
            _settings.value.isHourlyDhikrSoundEnabled
        )
    }

    fun sendTestDailyQuranNotification() {
        DailyQuranHadithWorker.showDailyQuranHadithNotification(
            getApplication(),
            _settings.value.language == AppLanguage.ARABIC,
            _settings.value.isHourlyDhikrSoundEnabled
        )
    }

    @SuppressLint("MissingPermission")
    fun requestAutoLocation(showFeedback: Boolean = false) {
        _isLocating.value = true
        val context = getApplication<Application>()
        val isAr = _settings.value.language == AppLanguage.ARABIC
        if (showFeedback) {
            Toast.makeText(
                context,
                if (isAr) "📡 جاري تحديث الموقع الجغرافي الحالي عبر GPS..." else "📡 Updating current GPS location...",
                Toast.LENGTH_SHORT
            ).show()
        }
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

        viewModelScope.launch {
            try {
                var bestLocation: Location? = null

                // 1. Try High Accuracy Current Location via FusedLocationProviderClient
                try {
                    val cts = CancellationTokenSource()
                    val curLoc = fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token).await()
                    if (curLoc != null) {
                        bestLocation = curLoc
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                // 2. Fallback to Fused lastLocation
                if (bestLocation == null) {
                    try {
                        val lastLoc = fusedClient.lastLocation.await()
                        if (lastLoc != null) {
                            bestLocation = lastLoc
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                // 3. Fallback to system LocationManager providers (GPS & Network)
                if (bestLocation == null && locationManager != null) {
                    val providers = locationManager.getProviders(true)
                    for (provider in providers) {
                        val loc = locationManager.getLastKnownLocation(provider)
                        if (loc != null && (bestLocation == null || loc.accuracy < bestLocation.accuracy)) {
                            bestLocation = loc
                        }
                    }
                }

                if (bestLocation != null) {
                    val lat = bestLocation.latitude
                    val lng = bestLocation.longitude

                    // Reverse geocoding for city name
                    var detectedCityAr: String? = null
                    var detectedCityEn: String? = null

                    try {
                        withContext(Dispatchers.IO) {
                            val geocoder = Geocoder(context, Locale("ar"))
                            @Suppress("DEPRECATION")
                            val addresses = geocoder.getFromLocation(lat, lng, 1)
                            if (!addresses.isNullOrEmpty()) {
                                val addr = addresses[0]
                                detectedCityAr = addr.subAdminArea ?: addr.locality ?: addr.adminArea
                            }

                            val geocoderEn = Geocoder(context, Locale.ENGLISH)
                            @Suppress("DEPRECATION")
                            val addressesEn = geocoderEn.getFromLocation(lat, lng, 1)
                            if (!addressesEn.isNullOrEmpty()) {
                                val addrEn = addressesEn[0]
                                detectedCityEn = addrEn.subAdminArea ?: addrEn.locality ?: addrEn.adminArea
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    // Find nearest city in database to calculate exact timezone & fallback names
                    val distResults = FloatArray(1)
                    val nearestCity = CityDatabase.CITIES.minByOrNull { city ->
                        Location.distanceBetween(lat, lng, city.latitude, city.longitude, distResults)
                        distResults[0]
                    }

                    val finalCityAr = detectedCityAr ?: nearestCity?.nameAr ?: "الجيزة"
                    val finalCityEn = detectedCityEn ?: nearestCity?.nameEn ?: "Giza"
                    val tzId = nearestCity?.timeZoneId ?: ZoneId.systemDefault().id

                    val updated = _settings.value.copy(
                        isAutoLocationEnabled = true,
                        customCityNameAr = finalCityAr,
                        customCityNameEn = finalCityEn,
                        customLatitude = lat,
                        customLongitude = lng,
                        customTimeZoneId = tzId
                    )
                    updateSettings(updated)
                    if (showFeedback) {
                        val coordsText = String.format(Locale.US, "%.4f, %.4f", lat, lng)
                        Toast.makeText(
                            context,
                            if (isAr) "✅ تم تحديث موقعك الجغرافي الحالي: $finalCityAr ($coordsText)"
                            else "✅ Current location updated: $finalCityEn ($coordsText)",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } else {
                    if (showFeedback) {
                        Toast.makeText(
                            context,
                            if (isAr) "⚠️ تعذر التقاط إشارة GPS حالياً. يرجى تفعيل خدمة الموقع (GPS) في الهاتف والمحاولة مرة أخرى."
                            else "⚠️ Could not get GPS signal. Please enable Location Services (GPS) on your phone.",
                            Toast.LENGTH_LONG
                        ).show()
                    } else if (_settings.value.customCityNameAr.isBlank()) {
                        // Fallback to Giza, Egypt only if no city is configured
                        val giza = CityDatabase.CITIES.find { it.nameEn == "Giza" || it.nameAr == "الجيزة" } ?: CityDatabase.CITIES[2]
                        val updated = _settings.value.copy(
                            isAutoLocationEnabled = true,
                            customCityNameAr = giza.nameAr,
                            customCityNameEn = giza.nameEn,
                            customLatitude = giza.latitude,
                            customLongitude = giza.longitude,
                            customTimeZoneId = giza.timeZoneId
                        )
                        updateSettings(updated)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLocating.value = false
            }
        }
    }

    private fun recalculatePrayerSchedule() {
        val s = _settings.value
        val schedule = PrayerTimeCalculator.calculatePrayerTimes(
            date = _selectedDate.value,
            latitude = s.customLatitude,
            longitude = s.customLongitude,
            timeZoneId = s.customTimeZoneId,
            settings = s
        )
        _prayerSchedule.value = schedule
    }

    private fun updateQiblaCalculation() {
        val s = _settings.value
        val bearing = QiblaCalculator.calculateQiblaBearing(s.customLatitude, s.customLongitude)
        val dist = QiblaCalculator.calculateDistanceToKaaba(s.customLatitude, s.customLongitude)
        _qiblaBearing.value = bearing
        _distanceToKaabaKm.value = dist
    }
}
