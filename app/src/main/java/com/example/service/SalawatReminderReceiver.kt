package com.example.service

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.audio.AudioSynthService
import com.example.data.SettingsDataStore
import com.example.data.TasbihRepository
import com.example.model.AppLanguage
import com.example.model.AzkarCategory
import com.example.model.SoundType
import com.example.util.DirectBootStorage
import com.example.widget.OmarWidgetUpdater
import java.time.LocalDate

/**
 * BroadcastReceiver for periodic offline Salawat on the Prophet ﷺ reminders.
 * Plays bundled authentic Arabic human voices offline and lets users log a Salawat count (+1) directly from the notification.
 */
class SalawatReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_SALAWAT_LOG_TASBIH) {
            handleLogSalawatAction(context)
            return
        }

        PrayerWakeLockManager.acquireCpuWakeLock(context, 45_000L)
        val settings = SettingsDataStore(context).loadSettings()
        if (!settings.isSalawatReminderEnabled) return

        // Reschedule only the next periodic Salawat trigger without rebuilding all prayer alarms every minute
        SalawatReminderScheduler.scheduleNextSalawatReminder(
            context = context,
            forceReset = true,
            refreshMasterRtc = false
        )

        if (settings.muteNotificationsBetweenAthanAndIqama && PrayerNotificationHelper.isBetweenAthanAndIqama(context)) {
            return
        }
        if (NotificationOrchestrator.isPhoneCallActive(context)) {
            return
        }

        val scheduledTime = intent.getLongExtra(SalawatReminderScheduler.EXTRA_SCHEDULED_TIME, 0L)
        if (NotificationOrchestrator.shouldSuppressSecondaryAlert(
                context = context,
                titleAr = "التذكير بالصلاة على النبي ﷺ",
                titleEn = "Salawat on the Prophet ﷺ",
                scheduledTimeMs = scheduledTime,
                respectQuietHours = true
            )
        ) {
            return
        }
        val effectiveIntervalMin = settings.getEffectiveSalawatIntervalMinutes(
            isFriday = java.time.LocalDate.now(NotificationOrchestrator.resolveZoneId(settings)).dayOfWeek == java.time.DayOfWeek.FRIDAY
        )
        if (!PrayerNotificationHelper.canPostSecondaryNotification(
                context = context,
                scheduledTimeMs = scheduledTime,
                maxStaleMs = if (effectiveIntervalMin <= 2) 120_000L else 300_000L,
                minSecondaryCooldownMs = 40_000L
            )
        ) {
            return
        }

        // Prevent duplicate burst fire within 40 seconds while allowing consecutive 1-minute alarms cleanly
        val dedupPrefs = DirectBootStorage.getSharedPreferences(context, PREFS_NAME)
        val nowMs = System.currentTimeMillis()
        val lastFiredMs = dedupPrefs.getLong("last_salawat_fired_ms", 0L)
        if (lastFiredMs > 0L && kotlin.math.abs(nowMs - lastFiredMs) < 40_000L) {
            return
        }
        dedupPrefs.edit().putLong("last_salawat_fired_ms", nowMs).apply()

        NotificationOrchestrator.recordAlertDelivery(
            context = context,
            titleAr = "التذكير بالصلاة على النبي ﷺ",
            titleEn = "Salawat on the Prophet ﷺ",
            scheduledTimeMs = scheduledTime
        )

        showSalawatNotification(context = context, isTestPreview = false)
    }

    private fun handleLogSalawatAction(context: Context) {
        try {
            val currentCount = TasbihRepository.getCount(context)
            TasbihRepository.setCount(context, currentCount + 1)

            val todayKey = LocalDate.now().toString()
            val trackerPrefs = DirectBootStorage.getSharedPreferences(context, "worship_tracker_prefs")
            val prevDailySalawat = trackerPrefs.getInt("salawat_count_$todayKey", 0)
            val prevLifetimeSalawat = trackerPrefs.getInt("salawat_total_lifetime", prevDailySalawat)
            trackerPrefs.edit()
                .putInt("salawat_count_$todayKey", prevDailySalawat + 1)
                .putInt("salawat_total_lifetime", prevLifetimeSalawat + 1)
                .apply()

            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.cancel(NOTIFICATION_ID)
            AudioSynthService.stopSound()
            OmarWidgetUpdater.updateAllWidgets(context)
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    companion object {
        const val ACTION_SALAWAT_LOG_TASBIH = "com.aistudio.omar.ACTION_SALAWAT_LOG_TASBIH"
        const val CHANNEL_BASE_ID = "omar_salawat_reminder_channel"
        const val NOTIFICATION_ID = 2055
        private const val PREFS_NAME = "omar_salawat_prefs"
        private const val KEY_ROTATION_STEP = "salawat_rotation_step"

        private data class SalawatTextCard(
            val titleAr: String,
            val titleEn: String,
            val bodyAr: String,
            val bodyEn: String
        )

        private fun getSalawatTextForVoice(soundType: SoundType): SalawatTextCard {
            return when (soundType) {
                SoundType.SALAWAT_IBRAHIMIYYAH_FULL -> SalawatTextCard(
                    titleAr = "الصلاة الإبراهيمية كاملة ﷺ",
                    titleEn = "Full Salawat Ibrahimiyyah ﷺ",
                    bodyAr = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ، اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ.",
                    bodyEn = "O Allah, send prayers and blessings upon Muhammad and the family of Muhammad as You sent prayers and blessings upon Ibrahim and the family of Ibrahim. Indeed, You are Praiseworthy and Glorious."
                )
                SoundType.SALAWAT_IBRAHIMIYYAH_SHORT -> SalawatTextCard(
                    titleAr = "اللهم صلِّ على محمد وعلى آل محمد ﷺ",
                    titleEn = "Salawat on Muhammad & His Family ﷺ",
                    bodyAr = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ.",
                    bodyEn = "O Allah, send prayers upon Muhammad and the family of Muhammad as You sent prayers upon Ibrahim and the family of Ibrahim."
                )
                SoundType.SALAWAT_AHL_ALBAYT -> SalawatTextCard(
                    titleAr = "اللهم صلِّ على محمد وعلى آله وأصحابه ﷺ",
                    titleEn = "Salawat on the Prophet, Family & Companions ﷺ",
                    bodyAr = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِهِ وَأَصْحَابِهِ وَأَهْلِ بَيْتِهِ أَجْمَعِينَ.\n«مَنْ صَلَّى عَلَيَّ وَاحِدَةً صَلَّى اللَّهُ عَلَيْهِ عَشْرًا»",
                    bodyEn = "O Allah, send peace and blessings upon Muhammad, his family, his companions, and his household. Whoever sends blessings upon me once, Allah sends blessings upon him tenfold."
                )
                SoundType.SALAWAT_SALLI_ALA_MUHAMMAD -> SalawatTextCard(
                    titleAr = "صلِّ على محمد ﷺ",
                    titleEn = "Send Salawat Upon Muhammad ﷺ",
                    bodyAr = "صَلِّ عَلَى مُحَمَّدٍ ﷺ — عَطِّرْ لِسَانَكَ بِالصَّلَاةِ عَلَى الحَبِيبِ المُصْطَفَى.\n«مَنْ صَلَّى عَلَيَّ صَلَاةً صَلَّى اللَّهُ عَلَيْهِ بِهَا عَشْرًا» (رواه مسلم)",
                    bodyEn = "Salli ala Muhammad ﷺ — Whoever sends one blessing upon me, Allah sends ten upon him (Sahih Muslim)."
                )
                else -> SalawatTextCard(
                    titleAr = "اللهم صلِّ على سيدنا محمد ﷺ",
                    titleEn = "Allahumma Salli Ala Sayyidina Muhammad ﷺ",
                    bodyAr = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِينَ.\n«أَوْلَى النَّاسِ بِي يَوْمَ الْقِيَامَةِ أَكْثَرُهُمْ عَلَيَّ صَلَاةً»",
                    bodyEn = "O Allah, send peace and blessings upon our Master Muhammad ﷺ. The closest people to me on the Day of Resurrection are those who send the most blessings upon me."
                )
            }
        }

        fun showSalawatNotification(
            context: Context,
            isTestPreview: Boolean = false,
            soundOverride: SoundType? = null
        ) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val settings = SettingsDataStore(context).loadSettings()
            val isArabic = settings.language == AppLanguage.ARABIC

            val prefs = DirectBootStorage.getSharedPreferences(context, PREFS_NAME)
            val currentStep = prefs.getInt(KEY_ROTATION_STEP, 0)
            val chosenSound = soundOverride ?: settings.resolveSalawatSound(currentStep)
            prefs.edit().putInt(KEY_ROTATION_STEP, (currentStep + 1) % 1000).apply()

            val playSound = chosenSound != SoundType.MUTE
            val textCard = getSalawatTextForVoice(chosenSound)

            val dynamicChannelId = PrayerNotificationHelper.getOrCreateCustomSoundChannel(
                context = context,
                baseChannelId = CHANNEL_BASE_ID,
                channelName = if (isArabic) "التذكير بالصلاة على النبي ﷺ" else "Salawat on the Prophet ﷺ Reminder",
                channelDescription = if (isArabic) "تذكير دوري بالصلاة على النبي ﷺ بأصوات حقيقية بدون إنترنت" else "Periodic offline voice reminders to send Salawat upon the Prophet ﷺ",
                soundType = chosenSound,
                enableVibration = true,
                playSound = playSound
            )

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("EXTRA_NAV_TAB", "SALAWAT")
            }
            val openPendingIntent = PendingIntent.getActivity(
                context,
                7751,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val logTasbihIntent = Intent(context, SalawatReminderReceiver::class.java).apply {
                action = ACTION_SALAWAT_LOG_TASBIH
            }
            val logTasbihPendingIntent = PendingIntent.getBroadcast(
                context,
                7752,
                logTasbihIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val stopSoundIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                action = PrayerAlarmReceiver.ACTION_STOP_ADHAN
                putExtra(PrayerAlarmReceiver.EXTRA_NOTIFICATION_ID, NOTIFICATION_ID)
            }
            val stopSoundPendingIntent = PendingIntent.getBroadcast(
                context,
                7753,
                stopSoundIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val title = if (isArabic) textCard.titleAr else textCard.titleEn
            val body = if (isArabic) textCard.bodyAr else textCard.bodyEn
            val voiceSubtitle = if (isArabic) "🎙️ ${chosenSound.titleAr}" else "🎙️ ${chosenSound.titleEn}"

            val notification = NotificationCompat.Builder(context, dynamicChannelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setSubText(voiceSubtitle)
                .setStyle(NotificationCompat.BigTextStyle().bigText("$body\n\n$voiceSubtitle"))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setSilent(isTestPreview || PrayerNotificationHelper.isMainActivityVisible || !playSound)
                .setAutoCancel(true)
                .setContentIntent(openPendingIntent)
                .addAction(
                    android.R.drawable.ic_input_add,
                    if (isArabic) "📿 صلّيتُ عليه ﷺ (+1)" else "📿 Sent Salawat (+1)",
                    logTasbihPendingIntent
                )
                .addAction(
                    android.R.drawable.ic_menu_view,
                    if (isArabic) "📿 فتح قسم الصلاة على النبي ﷺ" else "📿 Open Salawat Tab",
                    openPendingIntent
                )
                .addAction(
                    android.R.drawable.ic_lock_silent_mode,
                    if (isArabic) "🔇 إيقاف الصوت" else "🔇 Stop Sound",
                    stopSoundPendingIntent
                )
                .build()

            notificationManager.notify(NOTIFICATION_ID, notification)

            if (isTestPreview && playSound) {
                AudioSynthService.playNotificationTone(
                    context = context.applicationContext,
                    soundType = chosenSound,
                    volume = settings.notificationVolume
                )
            } else {
                PrayerNotificationHelper.playCustomNotificationOrDeferToChannel(
                    context = context,
                    soundType = chosenSound,
                    volume = settings.notificationVolume,
                    playSound = playSound
                )
            }
        }
    }
}
