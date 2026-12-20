package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.audio.AudioSynthService
import com.example.data.AzkarDatabase
import com.example.data.SettingsDataStore
import com.example.model.AppLanguage
import com.example.model.AzkarCategory
import com.example.model.AzkarItem
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import com.example.calculator.HijriCalendarHelper

class SmartAthkarReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val settingsDataStore = SettingsDataStore(context)
        val settings = settingsDataStore.loadSettings()
        val smartSettings = settings.smartAthkarSettings

        // Acquire brief WakeLock so background notification + custom sound finish reliably
        val pm = context.getSystemService(Context.POWER_SERVICE) as? android.os.PowerManager
        try {
            val wl = pm?.newWakeLock(android.os.PowerManager.PARTIAL_WAKE_LOCK, "omar:SmartAthkarWakeLock")
            wl?.setReferenceCounted(false)
            wl?.acquire(30000L)
        } catch (_: Throwable) {}

        when (action) {
            ACTION_TRIGGER_SMART_ATHKAR -> {
                val isTest = intent.getBooleanExtra(EXTRA_IS_TEST, false)
                val triggerType = intent.getStringExtra(EXTRA_TRIGGER_TYPE) ?: "GENERAL"
                val scheduledTime = intent.getLongExtra("EXTRA_SCHEDULED_TIME", 0L)

                // CRITICAL: Always reschedule next day's / next interval's Smart Athkar alarms first so daily chain never breaks!
                try {
                    SmartAthkarScheduler.scheduleAll(context)
                } catch (e: Throwable) {
                    e.printStackTrace()
                }

                if (!smartSettings.isEnabled && !isTest) return

                val labelAr = when (triggerType) {
                    "MORNING" -> "أذكار الصباح الذكية"
                    "EVENING" -> "أذكار المساء الذكية"
                    "SLEEP" -> "أذكار النوم"
                    "QIYAM" -> "دعاء قيام الليل"
                    "FRIDAY" -> "سورة الكهف والجمعة"
                    "FASTING" -> "تذكير صيام النافلة"
                    "DAILY_WIRD" -> "تذكير الورد القرآني"
                    "POST_PRAYER" -> "أذكار ما بعد الصلاة"
                    else -> "تذكير الأذكار الذكي"
                }
                val labelEn = when (triggerType) {
                    "MORNING" -> "Smart Morning Athkar"
                    "EVENING" -> "Smart Evening Athkar"
                    "SLEEP" -> "Sleep Athkar"
                    "QIYAM" -> "Qiyam Dua"
                    "FRIDAY" -> "Friday Surah Al-Kahf"
                    "FASTING" -> "Sunnah Fasting Reminder"
                    "DAILY_WIRD" -> "Daily Quran Wird"
                    "POST_PRAYER" -> "Post-Prayer Athkar"
                    else -> "Smart Athkar Reminder"
                }

                if (!isTest) {
                    val worshipKey = when (triggerType) {
                        "MORNING", "EVENING", "DAILY_WIRD" -> triggerType
                        else -> null
                    }
                    if (NotificationOrchestrator.shouldSuppressSecondaryAlert(
                            context = context,
                            titleAr = labelAr,
                            titleEn = labelEn,
                            scheduledTimeMs = scheduledTime,
                            worshipCheckKey = worshipKey,
                            respectQuietHours = triggerType != "QIYAM"
                        )
                    ) {
                        return
                    }

                    // For ACTIVE_INTERVAL, only fire when the screen is actively in use AND did not just wake up!
                    if (triggerType == "ACTIVE_INTERVAL") {
                        val isScreenInteractive = pm?.isInteractive ?: true
                        val sinceWakeMs = System.currentTimeMillis() - PrayerNotificationHelper.getLastScreenWakeMs(context)
                        if (!isScreenInteractive || sinceWakeMs in 0L..60_000L) {
                            return
                        }
                    }

                    // Strict day-of-week & time-of-day guard so delayed/rescheduled alarms never fire out of context
                    val zoneId = NotificationOrchestrator.resolveZoneId(settings)
                    val today = LocalDate.now(zoneId)
                    val nowTime = LocalTime.now(zoneId)
                    val isWrongContext = when (triggerType) {
                        "FRIDAY" -> today.dayOfWeek != DayOfWeek.FRIDAY || nowTime.hour !in 5..18
                        "MORNING" -> nowTime.hour !in 4..12
                        "EVENING" -> nowTime.hour !in 13..22
                        "SLEEP" -> nowTime.hour in 4..19
                        "QIYAM" -> nowTime.hour in 6..22
                        else -> false
                    }
                    if (isWrongContext) {
                        return
                    }

                    // Daily deduplication for daily scheduled triggers
                    val isDailyTrigger = triggerType in setOf("MORNING", "EVENING", "SLEEP", "QIYAM", "FRIDAY", "FASTING", "DAILY_WIRD")
                    val dedupPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "omar_alarm_dedup_prefs")
                    val dailyKey = "smart_fired_${today}_${triggerType}"
                    if (isDailyTrigger && dedupPrefs.getBoolean(dailyKey, false)) {
                        return
                    }

                    // Guard against stale Doze-flushed alarms (>5 mins late) and multi-notification wake bursts
                    if (!PrayerNotificationHelper.canPostSecondaryNotification(context, scheduledTime)) {
                        return
                    }

                    if (isDailyTrigger) {
                        dedupPrefs.edit().putBoolean(dailyKey, true).apply()
                    }
                }

                NotificationOrchestrator.recordAlertDelivery(
                    context = context,
                    titleAr = labelAr,
                    titleEn = labelEn,
                    scheduledTimeMs = scheduledTime
                )
                showSmartNotification(context, settings.language == AppLanguage.ARABIC, smartSettings, triggerType)
            }
            ACTION_SNOOZE_SMART_ATHKAR -> {
                SmartAthkarScheduler.scheduleSnooze(context, 15)
            }
            ACTION_TEST_SMART_ATHKAR -> {
                showSmartNotification(context, settings.language == AppLanguage.ARABIC, smartSettings, "TEST")
            }
        }
    }


    private fun isQuietHours(smartSettings: com.example.model.SmartAthkarSettings): Boolean {
        if (!smartSettings.isQuietHoursEnabled) return false
        val currentHour = LocalTime.now().hour
        val start = smartSettings.quietStartHour
        val end = smartSettings.quietEndHour
        return if (start > end) {
            currentHour >= start || currentHour < end
        } else {
            currentHour in start until end
        }
    }

    companion object {
        const val CHANNEL_ID = "omar_smart_athkar_channel_v2"
        const val NOTIFICATION_ID = 3001

        const val ACTION_TRIGGER_SMART_ATHKAR = "com.aistudio.omar.ACTION_TRIGGER_SMART_ATHKAR"
        const val ACTION_SNOOZE_SMART_ATHKAR = "com.aistudio.omar.ACTION_SNOOZE_SMART_ATHKAR"
        const val ACTION_TEST_SMART_ATHKAR = "com.aistudio.omar.ACTION_TEST_SMART_ATHKAR"

        const val EXTRA_TRIGGER_TYPE = "EXTRA_TRIGGER_TYPE"
        const val EXTRA_IS_TEST = "EXTRA_IS_TEST"

        fun showSmartNotification(
            context: Context,
            isArabic: Boolean,
            smartSettings: com.example.model.SmartAthkarSettings,
            triggerType: String
        ) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val currentSettings = SettingsDataStore(context).loadSettings()
            val resolvedSound = if (triggerType == "QIYAM") {
                currentSettings.qiyamAlarmSound
            } else if (smartSettings.selectedSound != com.example.model.SoundType.SYSTEM_DEFAULT) {
                smartSettings.selectedSound
            } else {
                currentSettings.generalNotificationSound
            }
            val dynamicChannelId = PrayerNotificationHelper.getOrCreateCustomSoundChannel(
                context = context,
                baseChannelId = "omar_smart_athkar_channel",
                channelName = if (isArabic) "نظام التذكير الذكي بالأذكار" else "Smart Athkar Reminders",
                channelDescription = if (isArabic) "إشعارات أذكار تفاعلية بناءً على نشاط الهاتف والأوقات اليومية" else "Interactive Athkar reminders based on activity and time",
                soundType = resolvedSound,
                enableVibration = smartSettings.isVibrationEnabled,
                playSound = smartSettings.isSoundEnabled && triggerType != "QIYAM"
            )

            // Special case 1: Sunnah Fasting Reminder
            if (triggerType == "FASTING") {
                val zoneId = NotificationOrchestrator.resolveZoneId(currentSettings)
                val today = LocalDate.now(zoneId)
                val tomorrow = today.plusDays(1)
                val isTomorrowMon = tomorrow.dayOfWeek == DayOfWeek.MONDAY
                val isTomorrowThu = tomorrow.dayOfWeek == DayOfWeek.THURSDAY
                val (_, hijriTomorrowMonth, hijriTomorrowDay) = HijriCalendarHelper.getHijriTripleOneBased(
                    tomorrow,
                    currentSettings.hijriDateOffset
                )
                val isForbiddenOrRamadan = hijriTomorrowMonth == 9 ||
                    com.example.data.SacredSeasonsExtendedData.isForbiddenFastingHijri(hijriTomorrowMonth, hijriTomorrowDay)
                val isTomorrowWhiteDay = hijriTomorrowDay in 13..15

                if (isForbiddenOrRamadan || (!isTomorrowMon && !isTomorrowThu && !isTomorrowWhiteDay)) {
                    return // Not a voluntary Sunnah fasting day tomorrow
                }

                val fastingReason = when {
                    isTomorrowWhiteDay -> if (isArabic) "الأيام البيض المباركة (يوم $hijriTomorrowDay)" else "White Days ($hijriTomorrowDay Hijri)"
                    isTomorrowMon -> if (isArabic) "يوم الإثنين" else "Monday"
                    else -> if (isArabic) "يوم الخميس" else "Thursday"
                }

                val title = if (isArabic) "🌙 تذكير صيام النافلة غداً ($fastingReason)" else "🌙 Sunnah Fasting Reminder ($fastingReason)"
                val body = if (isArabic) {
                    "سنة صيام $fastingReason غداً • قال رسول الله ﷺ: «تُعْرَضُ الأَعْمَالُ يَوْمَ الاِثْنَيْنِ وَالْخَمِيسِ فَأُحِبُّ أَنْ يُعْرَضَ عَمَلِي وَأَنَا صَائِمٌ» - استعد بالنية والسحور."
                } else {
                    "Sunnah fasting tomorrow ($fastingReason). The Prophet ﷺ said: Deeds are shown on Mondays and Thursdays, and I love for my deeds to be shown while fasting."
                }

                val azkarIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra("EXTRA_NAV_TAB", "AZKAR")
                    putExtra("EXTRA_AZKAR_CATEGORY", AzkarCategory.PROPHETIC_HADITHS.name)
                    putExtra("EXTRA_OPEN_DHIKR_DIALOG", true)
                    putExtra("EXTRA_DHIKR_TITLE", title)
                    putExtra("EXTRA_DHIKR_TEXT", body)
                    putExtra("EXTRA_DHIKR_SOURCE", if (isArabic) "حديث نبوي شريف • فضل صيام النافلة" else "Prophetic Hadith • Virtue of Sunnah Fasting")
                }
                val azkarPending = PendingIntent.getActivity(
                    context, 105, azkarIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val openAppIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra("EXTRA_NAV_TAB", "PRAYERS")
                    putExtra("EXTRA_OPEN_DHIKR_DIALOG", true)
                    putExtra("EXTRA_DHIKR_TITLE", title)
                    putExtra("EXTRA_DHIKR_TEXT", body)
                    putExtra("EXTRA_DHIKR_SOURCE", if (isArabic) "حديث نبوي شريف • فضل صيام النافلة" else "Prophetic Hadith • Virtue of Sunnah Fasting")
                }
                val openAppPending = PendingIntent.getActivity(
                    context, 106, openAppIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val builder = NotificationCompat.Builder(context, dynamicChannelId)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setColor(0xFF0E2945.toInt())
                    .setContentTitle(title)
                    .setContentText(body)
                    .setSubText(if (isArabic) "صيام النوافل والسنن 🌙" else "Sunnah Fasting 🌙")
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body).setBigContentTitle(title))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setSilent(PrayerNotificationHelper.isMainActivityVisible || !smartSettings.isSoundEnabled)
                    .setAutoCancel(true)
                    .setContentIntent(openAppPending)
                    .addAction(android.R.drawable.ic_menu_agenda, if (isArabic) "📿 الأذكار" else "📿 Azkar", azkarPending)
                    .addAction(android.R.drawable.ic_menu_view, if (isArabic) "🕌 مواقيت الصلاة والسحور" else "🕌 Times", openAppPending)

                notificationManager.notify(NOTIFICATION_ID + 50, builder.build())
                playCustomNotificationToneIfEnabled(context, smartSettings, triggerType)
                return
            }

            // Special case 2: Daily Quran Wird Reminder
            if (triggerType == "DAILY_WIRD") {
                val quranPrefs = com.example.util.DirectBootStorage.getSharedPreferences(context, "khatmah_prefs")
                val currentWirdPage = quranPrefs.getInt("current_page", 1)
                val title = if (isArabic) "📖 تذكير الورد القرآني اليومي (صفحة $currentWirdPage)" else "📖 Daily Quran Wird (Page $currentWirdPage)"
                val body = if (isArabic) {
                    "«اقْرَءُوا الْقُرْآنَ فَإِنَّهُ يَأْتِي يَوْمَ الْقِيَامَةِ شَفِيعًا لِأَصْحَابِهِ» - خصص دقائق مباركة لاستكمال وردك القرآني ومتابعة ختمتك."
                } else {
                    "Read the Quran, for it will come on the Day of Resurrection as an intercessor for its companions. Complete your daily portion."
                }

                val mushafIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra("EXTRA_NAV_TAB", "QURAN")
                    putExtra("EXTRA_MUSHAF_PAGE", currentWirdPage)
                    putExtra("EXTRA_OPEN_DHIKR_DIALOG", true)
                    putExtra("EXTRA_DHIKR_TITLE", title)
                    putExtra("EXTRA_DHIKR_TEXT", body)
                    putExtra("EXTRA_DHIKR_SOURCE", if (isArabic) "رواه مسلم • فضل تلاوة القرآن الكريم" else "Sahih Muslim • Virtue of Reading Quran")
                }
                val mushafPending = PendingIntent.getActivity(
                    context, 107, mushafIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val builder = NotificationCompat.Builder(context, dynamicChannelId)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setColor(0xFF0E2945.toInt())
                    .setContentTitle(title)
                    .setContentText(body)
                    .setSubText(if (isArabic) "ختمة القرآن والورد اليومي 📖" else "Daily Quran Wird 📖")
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body).setBigContentTitle(title))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setSilent(PrayerNotificationHelper.isMainActivityVisible || !smartSettings.isSoundEnabled)
                    .setAutoCancel(true)
                    .setContentIntent(mushafPending)
                    .addAction(android.R.drawable.ic_menu_slideshow, if (isArabic) "📖 قراءة الورد" else "📖 Read Wird", mushafPending)

                notificationManager.notify(NOTIFICATION_ID + 60, builder.build())
                playCustomNotificationToneIfEnabled(context, smartSettings, triggerType)
                return
            }

            // Special case 3: Friday Kahf & Salawat
            if (triggerType == "FRIDAY") {
                val title = if (isArabic) "🕌 سُورَةُ الكَهْفِ وَالصَّلاَةُ عَلَى النَّبِيِّ ﷺ" else "🕌 Surah Al-Kahf & Salawat"
                val body = if (isArabic) {
                    "قال رسول الله ﷺ: «مَنْ قَرَأَ سُورَةَ الْكَهْفِ فِي يَوْمِ الْجُمُعَةِ أَضَاءَ لَهُ مِنَ النُّورِ مَا بَيْنَ الْجُمُعَتَيْنِ» • اللهم صلِّ وسلِّم وبارك على نبينا محمد."
                } else {
                    "Whoever reads Surah Al-Kahf on Friday, light will shine for him between the two Fridays. Send blessings upon the Prophet ﷺ."
                }

                val kahfIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra("EXTRA_NAV_TAB", "QURAN")
                    putExtra("EXTRA_MUSHAF_PAGE", 293) // Page 293 is start of Surah Al-Kahf
                    putExtra("EXTRA_OPEN_DHIKR_DIALOG", true)
                    putExtra("EXTRA_DHIKR_TITLE", title)
                    putExtra("EXTRA_DHIKR_TEXT", body)
                    putExtra("EXTRA_DHIKR_SOURCE", if (isArabic) "سنن وفضائل يوم الجمعة المباركة" else "Virtues & Sunnahs of Friday")
                }
                val kahfPending = PendingIntent.getActivity(
                    context, 108, kahfIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val tasbihIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra("EXTRA_OPEN_QUICK_TASBIH", true)
                }
                val tasbihPending = PendingIntent.getActivity(
                    context, 109, tasbihIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val builder = NotificationCompat.Builder(context, dynamicChannelId)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setColor(0xFF0E2945.toInt())
                    .setContentTitle(title)
                    .setContentText(body)
                    .setSubText(if (isArabic) "فضل يوم الجمعة المباركة 🕌" else "Blessed Friday 🕌")
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body).setBigContentTitle(title))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setSilent(PrayerNotificationHelper.isMainActivityVisible || !smartSettings.isSoundEnabled)
                    .setAutoCancel(true)
                    .setContentIntent(kahfPending)
                    .addAction(android.R.drawable.ic_menu_slideshow, if (isArabic) "📖 سورة الكهف" else "📖 Read Kahf", kahfPending)
                    .addAction(android.R.drawable.ic_menu_rotate, if (isArabic) "📿 صلاة على النبي" else "📿 Salawat", tasbihPending)

                notificationManager.notify(NOTIFICATION_ID + 70, builder.build())
                playCustomNotificationToneIfEnabled(context, smartSettings, triggerType)
                return
            }


            // Standard / General Athkar Notification — strictly matched to triggerType, day-of-week & time-of-day
            val zoneId = NotificationOrchestrator.resolveZoneId(currentSettings)
            val item: AzkarItem = NotificationContextFilter.selectContextAwareAzkar(
                allItems = AzkarDatabase.AZKAR_ITEMS,
                smartSettings = smartSettings,
                triggerType = triggerType,
                date = LocalDate.now(zoneId),
                time = LocalTime.now(zoneId)
            )

            val titlePrefix = when (triggerType) {
                "DEVICE_UNLOCK" -> if (isArabic) "ذِكْرٌ عِنْدَ فَتْحِ الهَاتِفِ 📲" else "Device Unlock Athkar 📲"
                "MORNING" -> if (isArabic) "أَذْكَارُ الصَّبَاحِ ☀️" else "Morning Athkar ☀️"
                "EVENING" -> if (isArabic) "أَذْكَارُ المَسَاءِ 🌙" else "Evening Athkar 🌙"
                "SLEEP" -> if (isArabic) "أَذْكَارُ النَّوْمِ 🛏️" else "Sleep Athkar 🛏️"
                "QIYAM" -> if (isArabic) "دُعَاءُ قِيَامِ اللَّيْلِ وَالوِتْرِ 🌌" else "Night Prayer & Witr 🌌"
                "POST_PRAYER" -> if (isArabic) "أَذْكَارُ مَا بَعْدَ الصَّلاَةِ 🤲" else "Post-Prayer Athkar 🤲"
                "ACTIVE_INTERVAL" -> if (isArabic) "تَذْكِيرٌ زَمَنِيٌّ ذَكِيٌّ 📿" else "Smart Active Reminder 📿"
                "TEST" -> if (isArabic) "إِشْعَارٌ تَجْرِيبِيٌّ - تَذْكِيرٌ ذَكِيٌّ 🔔" else "Test Smart Athkar Reminder 🔔"
                else -> if (isArabic) "تَذْكِيرُ الأَذْكَارِ الذَّكِيِّ ✨" else "Smart Athkar Reminder ✨"
            }

            val bodyText = item.arabicText
            val expandedText = if (item.virtueAr.isNotBlank()) {
                "${item.arabicText}\n\n💡 ${item.virtueAr}"
            } else {
                item.arabicText
            }

            // Action Intent 1: Read Dhikr directly in App (opens category scrolled to exact item + shows reflection card)
            val readIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("EXTRA_NAV_TAB", "AZKAR")
                putExtra("EXTRA_AZKAR_CATEGORY", item.category.name)
                putExtra("EXTRA_AZKAR_ID", item.id)
                putExtra("EXTRA_OPEN_DHIKR_DIALOG", true)
                putExtra("EXTRA_DHIKR_TITLE", titlePrefix)
                putExtra("EXTRA_DHIKR_TEXT", item.arabicText)
                putExtra(
                    "EXTRA_DHIKR_SOURCE",
                    if (item.virtueAr.isNotBlank() && item.attributionAr.isNotBlank()) {
                        "${item.attributionAr} • ${item.virtueAr}"
                    } else if (item.virtueAr.isNotBlank()) {
                        item.virtueAr
                    } else {
                        item.attributionAr
                    }
                )
            }
            val readPendingIntent = PendingIntent.getActivity(
                context,
                1000 + (item.id % 5000),
                readIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Action Intent 2: Quick Tasbih
            val tasbihIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("EXTRA_OPEN_QUICK_TASBIH", true)
            }
            val tasbihPendingIntent = PendingIntent.getActivity(
                context,
                102,
                tasbihIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Action Intent 3: Snooze 15 minutes
            val snoozeIntent = Intent(context, SmartAthkarReceiver::class.java).apply {
                action = ACTION_SNOOZE_SMART_ATHKAR
            }
            val snoozePendingIntent = PendingIntent.getBroadcast(
                context,
                103,
                snoozeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, dynamicChannelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setColor(0xFF0E2945.toInt())
                .setContentTitle(titlePrefix)
                .setContentText(bodyText)
                .setSubText(if (isArabic) "تطبيق مواقيت الصلاة والقرآن 🕌" else "Prayer & Quran App 🕌")
                .setStyle(NotificationCompat.BigTextStyle().bigText(expandedText).setBigContentTitle(titlePrefix))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setSilent(PrayerNotificationHelper.isMainActivityVisible || !smartSettings.isSoundEnabled || triggerType == "QIYAM")
                .setAutoCancel(true)
                .setContentIntent(readPendingIntent)
                .addAction(
                    android.R.drawable.ic_menu_agenda,
                    if (isArabic) "📖 قراءة الذكر" else "📖 Read Dhikr",
                    readPendingIntent
                )
                .addAction(
                    android.R.drawable.ic_lock_silent_mode,
                    if (isArabic) "🔇 إيقاف الصوت" else "🔇 Stop Sound",
                    PendingIntent.getBroadcast(
                        context,
                        7899,
                        Intent(context, PrayerAlarmReceiver::class.java).apply {
                            action = PrayerAlarmReceiver.ACTION_STOP_ADHAN
                            putExtra(PrayerAlarmReceiver.EXTRA_NOTIFICATION_ID, NOTIFICATION_ID)
                        },
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
                .addAction(
                    android.R.drawable.ic_menu_recent_history,
                    if (isArabic) "⏰ تأجيل 15د" else "⏰ Snooze 15m",
                    snoozePendingIntent
                )

            notificationManager.notify(NOTIFICATION_ID, builder.build())
            playCustomNotificationToneIfEnabled(context, smartSettings, triggerType)
        }

        private fun playCustomNotificationToneIfEnabled(
            context: Context,
            smartSettings: com.example.model.SmartAthkarSettings,
            triggerType: String
        ) {
            val store = SettingsDataStore(context)
            val currentSettings = store.loadSettings()

            val isQuranPlaying = com.example.audio.QuranMushafAudioManager.isPlaying.value ||
                                 com.example.audio.QuranSurahAudioManager.isPlaying.value ||
                                 com.example.audio.QuranRadioPlayerManager.isPlaying.value ||
                                 AudioSynthService.isPlaying.value
            if (smartSettings.isSoundEnabled && !isQuranPlaying) {
                try {
                    val soundToUse = if (triggerType == "QIYAM") {
                        currentSettings.qiyamAlarmSound
                    } else if (smartSettings.selectedSound != com.example.model.SoundType.SYSTEM_DEFAULT) {
                        smartSettings.selectedSound
                    } else {
                        currentSettings.generalNotificationSound
                    }
                    if (soundToUse != com.example.model.SoundType.MUTE) {
                        if (triggerType == "QIYAM") {
                            AudioSynthService.playSoundWithContext(
                                context.applicationContext,
                                soundToUse,
                                currentSettings.notificationVolume,
                                customTitle = "🌙 منبه قيام الليل والسحور",
                                customSubtitle = "الثلث الأخير من الليل • وقت استجابة الدعاء"
                            )
                        } else {
                            PrayerNotificationHelper.playCustomNotificationOrDeferToChannel(
                                context = context,
                                soundType = soundToUse,
                                volume = currentSettings.notificationVolume,
                                playSound = true
                            )
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            // Update stats directly in SharedPreferences to avoid recursive saveSettings
            com.example.util.DirectBootStorage.getSharedPreferences(context, "omar_app_settings")
                .edit()
                .putInt("smart_athkar_total_count", currentSettings.smartAthkarSettings.totalSmartRemindersTriggered + 1)
                .apply()
        }
    }
}

