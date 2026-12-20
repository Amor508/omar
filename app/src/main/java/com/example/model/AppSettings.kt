package com.example.model

enum class AzkarCategory(
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val iconName: String
) {
    MORNING("أذكار الصباح", "Morning Azkar", "حرز وتحفظ ويقين لبداية يومك", "Daily morning protection & blessings", "ic_sun"),
    EVENING("أذكار المساء", "Evening Azkar", "سكينة وأمان وحفظ في ليلتك", "Peace & protection through the night", "ic_moon"),
    POST_PRAYER("أذكار بعد الصلاة", "Post-Prayer Azkar", "التسبيح والتهليل دبر الصلوات المفروضة", "Sunnah remembrances after obligatory prayers", "ic_prayer"),
    SALAF_ATHKAR("أذكار وأدعية السلف الصالح", "Athkar & Duas of the Salaf", "مأثورات الصحابة والتابعين وأئمة الهدى", "Supplications of the Companions & Righteous Predecessors", "ic_salaf"),
    JAWAMI_DUA("جوامع الدعاء النبوي", "Comprehensive Prophetic Duas", "أدعية النبي ﷺ الجامعة لخيري الدنيا والآخرة", "All-encompassing Prophetic supplications", "ic_jawami"),
    ISTIGHFAR_TAWBAH("الاستغفار والباقيات الصالحات", "Istighfar & Daily Praises", "سيد الاستغفار والتسبيح والصلاة على النبي ﷺ", "Forgiveness, glorification & Salawat", "ic_tasbeeh"),
    SLEEP("أذكار النوم والاستيقاظ", "Sleep & Waking Azkar", "أذكار المنام والقيام وأحلام الليل", "Before sleeping and upon waking up", "ic_bed"),
    QURANIC_DUA("أدعية قرآنية مأثورة", "Selected Quranic Duas", "ربنا آتنا في الدنيا حسنة وأدعية الأنبياء", "Supplications from the Holy Quran", "ic_quran"),
    RELIEF_ANXIETY("أدعية الهم والفرج والكرب", "Distress & Relief Duas", "تفريج الكروب وإزالة الهموم والأحزان", "Relief from anxiety, grief & hardship", "ic_heart"),
    PROVISION_BLESSING("أدعية الرزق والبركة والدَين", "Provision & Blessing Duas", "استجلاب الرزق الحلال وقضاء الديون", "Lawful sustenance, debt relief & barakah", "ic_money"),
    HEALING_HEALTH("أدعية الشفاء والرقية والتحصين", "Healing & Ruqyah Duas", "الرقية الشرعية وأدعية عيادة المريض والعافية", "Prophetic healing, Ruqyah & well-being", "ic_health"),
    HOME_MOSQUE("أذكار المنزل والمسجد والخلاء", "Home & Mosque Azkar", "دخول وخروج المنزل والمسجد واللباس والطعام", "Entering/leaving home, mosque & daily life", "ic_home"),
    TRAVEL("أدعية السفر والركوب", "Travel & Riding Duas", "دعاء الركوب والسفر والعودة", "Safe journeys & riding supplications", "ic_travel"),
    ISTIKHARA_NEEDS("دعاء الاستخارة وقضاء الحاجة", "Istikhara & Need Duas", "طلب الخيرة وتيسير الأمور العسيرة", "Guidance in decisions & fulfilling needs", "ic_star"),
    PROPHETIC_HADITHS("أحاديث نبوية في الذكر والفضائل", "Prophetic Hadiths on Virtues", "أحاديث صحيحة في فضائل الأعمال والأخلاق", "Authentic Hadiths on virtues & character", "ic_scroll"),
    FORTY_NAWAWI("الأربعون النووية", "40 Nawawi Hadiths", "متن الأربعين النووية في أصول الدين", "Imam Nawawi's 40 foundational Hadiths", "ic_book")
}

data class AzkarItem(
    val id: Int,
    val category: AzkarCategory,
    val arabicText: String,
    val translationEn: String,
    val virtueAr: String = "",
    val virtueEn: String = "",
    val targetCount: Int = 1,
    var currentCount: Int = 0,
    val attributionAr: String = "",
    val attributionEn: String = ""
)

enum class AppLanguage(val code: String, val displayName: String) {
    ARABIC("ar", "العربية"),
    ENGLISH("en", "English")
}

enum class AppThemeColor(val titleAr: String, val titleEn: String) {
    CELESTIAL_TEAL("نيلي وتيل حديث", "Celestial Sapphire"),
    EMERALD("زمرد حديث", "Modern Emerald"),
    ROYAL_GOLD("ذهبي ملكي", "Royal Champagne Gold"),
    DEEP_BLUE("ليل كوني وبنفسجي", "Midnight Indigo")
}

enum class NotificationMethod(
    val titleAr: String,
    val titleEn: String
) {
    SOUND_AND_VIBRATION("صوت وهزاز", "Sound & Vibration"),
    VIBRATION_ONLY("هزاز فقط (بدون صوت)", "Vibration Only"),
    SILENT("صامت (إشعار بدون صوت أو هزاز)", "Silent Notification")
}

enum class FloatingButtonPosition(
    val titleAr: String,
    val titleEn: String
) {
    BOTTOM_END("أسفل اليمين (الجهة الافتراضية)", "Bottom Right (Default)"),
    BOTTOM_START("أسفل اليسار", "Bottom Left")
}

data class SinglePrayerSetting(
    val prayerType: PrayerType,
    val enabled: Boolean = true,
    val selectedAthanSound: SoundType = SoundType.ATHAN_MAKKAH,
    val athanPoolCsv: String = "", // قائمة أصوات أذان متعددة لهذه الصلاة للتنويع التلقائي
    val notificationMethod: NotificationMethod = NotificationMethod.SOUND_AND_VIBRATION,
    val reminderMinutesBefore: Int = 15,
    val reminderMethod: NotificationMethod = NotificationMethod.SOUND_AND_VIBRATION,
    val selectedReminderSound: SoundType = SoundType.ALERT_HAYYA_ALAS_SALAH,
    val iqamaMinutesAfter: Int = 20, // موعد الإقامة بعد الأذان بالدقائق
    val iqamaNotificationEnabled: Boolean = true,
    val selectedIqamaSound: SoundType = SoundType.IQAMA_FULL,
    val iqamaPoolCsv: String = "", // قائمة أصوات إقامة متعددة لهذه الصلاة للتنويع التلقائي
    val immediatePreAdhanLeadSecondsOverride: Int = -1, // -1 = يتبع الإعداد العام، 0 = متصل بالأذان مباشرة، 5..45 = ثوانٍ مستقلة قبل الأذان مباشرة
    val immediatePreAdhanPoolOverrideCsv: String = "", // فارغ = يتبع القائمة العامة، غير فارغ = أصوات مستقلة لهذه الصلاة
    val customImmediateAudioPath: String = "", // مسار ملف صوتي خاص مستورد من الهاتف لنداء قبيل الأذان لهذه الصلاة
    val customImmediateAudioName: String = "",
    val customAthanAudioPath: String = "", // مسار ملف صوتي خاص مستورد من الهاتف للأذان لهذه الصلاة
    val customAthanAudioName: String = ""
) {
    /**
     * Returns the sanitized list of selected Adhan sounds for this single prayer.
     * Falls back to [selectedAthanSound] if no multi-select pool is configured.
     */
    fun getAthanPool(): List<SoundType> {
        if (selectedAthanSound == SoundType.MUTE && athanPoolCsv.isBlank()) {
            return listOf(SoundType.MUTE)
        }
        val parsed = athanPoolCsv.split(",")
            .mapNotNull { token ->
                val clean = token.trim()
                if (clean.isEmpty()) null else try {
                    SoundType.valueOf(clean)
                } catch (_: Exception) {
                    SoundType.entries.find { it.id == clean }
                }
            }
            .filter { sound ->
                if (prayerType == PrayerType.FAJR) {
                    sound == SoundType.MUTE || sound.isFajrOnlyAthan
                } else {
                    sound == SoundType.MUTE || (sound.category == SoundCategory.ATHAN && !sound.isFajrOnlyAthan)
                }
            }
            .distinct()
        if (parsed.isNotEmpty()) return parsed
        val fallback = when {
            prayerType == PrayerType.FAJR && selectedAthanSound != SoundType.MUTE && !selectedAthanSound.isFajrOnlyAthan -> SoundType.ATHAN_FAJR
            prayerType != PrayerType.FAJR && selectedAthanSound.isFajrOnlyAthan -> SoundType.ATHAN_MAKKAH
            else -> selectedAthanSound
        }
        return listOf(fallback)
    }

    /**
     * Returns the sanitized list of selected Iqama sounds for this single prayer.
     */
    fun getIqamaPool(): List<SoundType> {
        if (selectedIqamaSound == SoundType.MUTE && iqamaPoolCsv.isBlank()) {
            return listOf(SoundType.MUTE)
        }
        val parsed = iqamaPoolCsv.split(",")
            .mapNotNull { token ->
                val clean = token.trim()
                if (clean.isEmpty()) null else try {
                    SoundType.valueOf(clean)
                } catch (_: Exception) {
                    SoundType.entries.find { it.id == clean }
                }
            }
            .filter { it == SoundType.MUTE || it.category == SoundCategory.IQAMA }
            .distinct()
        return parsed.ifEmpty { listOf(selectedIqamaSound) }
    }

    /**
     * Returns this prayer's independent immediate pre-Adhan vocal pool, or empty if inheriting global.
     */
    fun getImmediatePreAdhanOverridePool(): List<SoundType> {
        if (immediatePreAdhanPoolOverrideCsv.isBlank()) return emptyList()
        return immediatePreAdhanPoolOverrideCsv.split(",")
            .mapNotNull { token ->
                val clean = token.trim()
                if (clean.isEmpty()) null else try {
                    SoundType.valueOf(clean)
                } catch (_: Exception) {
                    SoundType.entries.find { it.id == clean }
                }
            }
            .filter { it.isImmediatePreAdhanCall }
            .distinct()
    }
}

data class AppSettings(
    val language: AppLanguage = AppLanguage.ARABIC,
    val isDarkTheme: Boolean = true,
    val appThemeColor: AppThemeColor = AppThemeColor.CELESTIAL_TEAL,
    val calculationMethod: CalculationMethod = CalculationMethod.EGYPT,
    val juristicMethod: JuristicMethod = JuristicMethod.STANDARD,
    val azanVolume: Float = 1.0f, // 0.0 to 1.0
    val isAlwaysOnServiceEnabled: Boolean = true, // التشغيل الدائم للخدمة في الخلفية

    // Global Fallbacks & Tawashih settings
    val prePrayerReminderMinutes: Int = 15,
    val isPrePrayerEnabled: Boolean = true,
    val isTawashihEnabled: Boolean = false,
    val selectedTawashihSound: SoundType = SoundType.TAWASHIH_NAQSHBANDI,
    val isVariedTawashihEnabled: Boolean = false,
    val tawashihPoolIds: String = "",
    val tawashihMinutesBeforeFajr: Int = 20,
    val isMaghribTawashihEnabled: Boolean = false,
    val tawashihMinutesBeforeMaghrib: Int = 10,
    val tawashihRepeatMode: TawashihRepeatMode = TawashihRepeatMode.MINUTES_5,
    val selectedAthanSound: SoundType = SoundType.ATHAN_MAKKAH,
    val selectedPrePrayerSound: SoundType = SoundType.ALERT_PRE_FAJR,
    val selectedIqamaSound: SoundType = SoundType.IQAMA_FULL,

    // Hourly Dhikr / Quran Reminder Settings (التذكير الساعي بالأدعية والقرآن)
    val isHourlyDhikrEnabled: Boolean = true,
    val isHourlyDhikrSoundEnabled: Boolean = true,
    val hourlyDhikrQuietHoursEnabled: Boolean = true,
    val hourlyDhikrQuietStartHour: Int = 23, // 11 PM
    val hourlyDhikrQuietEndHour: Int = 5,    // 5 AM

    // Periodic Salawat on the Prophet ﷺ Reminder Settings (التذكير الدوري بالصلاة على النبي ﷺ بصوت حقيقي أوفلاين)
    val isSalawatReminderEnabled: Boolean = false,
    val salawatIntervalMinutes: Int = 30,
    val selectedSalawatSound: SoundType = SoundType.SALAWAT_SAYYIDINA_MUHAMMAD,
    val isSalawatVariedVoicesEnabled: Boolean = true,
    val isSalawatFridayIntensiveEnabled: Boolean = true,

    // Per-prayer custom settings with custom Iqama minutes & specialized Fajr Azan
    val fajrSettings: SinglePrayerSetting = SinglePrayerSetting(PrayerType.FAJR, selectedAthanSound = SoundType.ATHAN_FAJR, reminderMinutesBefore = 20, iqamaMinutesAfter = 25, selectedReminderSound = SoundType.ALERT_PRE_FAJR),
    val dhuhrSettings: SinglePrayerSetting = SinglePrayerSetting(PrayerType.DHUHR, selectedAthanSound = SoundType.ATHAN_EGYPT, reminderMinutesBefore = 15, iqamaMinutesAfter = 20, selectedReminderSound = SoundType.ALERT_PRE_DHUHR),
    val asrSettings: SinglePrayerSetting = SinglePrayerSetting(PrayerType.ASR, selectedAthanSound = SoundType.ATHAN_AQSA, reminderMinutesBefore = 10, iqamaMinutesAfter = 20, selectedReminderSound = SoundType.ALERT_PRE_ASR),
    val maghribSettings: SinglePrayerSetting = SinglePrayerSetting(PrayerType.MAGHRIB, selectedAthanSound = SoundType.ATHAN_MAKKAH, reminderMinutesBefore = 15, iqamaMinutesAfter = 10, selectedReminderSound = SoundType.ALERT_PRE_MAGHRIB),
    val ishaSettings: SinglePrayerSetting = SinglePrayerSetting(PrayerType.ISHA, selectedAthanSound = SoundType.ATHAN_MADINAH, reminderMinutesBefore = 15, iqamaMinutesAfter = 20, selectedReminderSound = SoundType.ALERT_PRE_ISHA),

    // Location (Default: Giza, Egypt)
    val isAutoLocationEnabled: Boolean = true,
    val customCityNameAr: String = "الجيزة",
    val customCityNameEn: String = "Giza",
    val customLatitude: Double = 30.0131,
    val customLongitude: Double = 31.2089,
    val customTimeZoneId: String = "Africa/Cairo",
    val savedCitiesSerialized: String = "", // مدن إضافية محفوظة لمعاينة ومشاركة الإمساكية دون تغيير الموقع النشط

    // Minute adjustments per prayer
    val fajrOffset: Int = 0,
    val dhuhrOffset: Int = 0,
    val asrOffset: Int = 0,
    val maghribOffset: Int = 0,
    val ishaOffset: Int = 0,

    // NEW SPIRITUAL & PRACTICAL SETTINGS (ميزات الإعدادات الإضافية المتقدمة)
    val isAutoPrayerSilentModeEnabled: Boolean = false, // الوضع الصامت التلقائي أثناء الصلاة بالمسجد
    val prayerSilentDurationMinutes: Int = 20, // مدة الصامت بعد الأذان
    val isQiyamNightReminderEnabled: Boolean = false, // منبه قيام الليل والثلث الأخير من الليل (معطّل افتراضياً حتى يفعّله المستخدم)
    val qiyamMinutesBeforeFajr: Int = 60, // التنبيه قبل الفجر بساعة
    val isFastingDaysReminderEnabled: Boolean = true, // تنبيه صيام الإثنين والخميس والأيام البيض
    val isPostPrayerDhikrPromptEnabled: Boolean = true, // إظهار أذكار ما بعد الصلاة تلقائياً بعد الأذان
    val muteNotificationsBetweenAthanAndIqama: Boolean = true, // عدم إرسال إشعارات إضافية بين الأذان والإقامة

    // SMART ATHKAR REMINDERS (نظام التذكير الذكي بالأذكار بناءً على أوقات اليوم ونشاط المستخدم)
    val smartAthkarSettings: SmartAthkarSettings = SmartAthkarSettings(),

    // Overlay settings
    val isFloatingOverlayServiceEnabled: Boolean = false, // زر تفعيل النافذة العائمة دائماً على الشاشة
    val overlayTransparency: Float = 0.85f, // 0.0 to 1.0
    val overlaySizeScale: Float = 1.0f,    // 0.6 to 1.4
    val isOverlayCountdownEnabled: Boolean = true, // true for countdown, false for Azkar only
    val isOverlayMiniPillMode: Boolean = true, // وضع الكبسولة الذكية المصغّرة لعرض العد التنازلي مباشرة
    val isOverlayAutoDimEnabled: Boolean = true, // التخفي اللطيف للشفافية تلقائياً بعد عدم اللمس

    // Morning & Evening Athkar Notification Settings
    val isMorningAthkarEnabled: Boolean = true,
    val morningAthkarHour: Int = 6,
    val morningAthkarMinute: Int = 30,
    val isEveningAthkarEnabled: Boolean = true,
    val eveningAthkarHour: Int = 17,
    val eveningAthkarMinute: Int = 0,

    // Floating Menu Button Position (موضع دائرة القائمة العائمة: أسفل اليمين أو أسفل اليسار)
    val floatingMenuPosition: FloatingButtonPosition = FloatingButtonPosition.BOTTOM_END,

    // Quran Daily Reminder Settings (تذكير ورد القرآن اليومي)
    val isQuranReminderEnabled: Boolean = false,
    val quranReminderHour: Int = 10,
    val quranReminderMinute: Int = 0,
    val quranFontSize: Float = 20f,
    val quranLineSpacing: Float = 2.2f, // 1.6f to 3.2f line spacing multiplier
    val azkarFontSize: Float = 20f,
    val hijriDateOffset: Int = 0,
    val is15MinPrayerReminderEnabled: Boolean = true, // تذكير كل 15 دقيقة إذا لم يتم تحديد الصلاة (مفعل افتراضياً عند التثبيت)
    val prayerReminderMinutes: Int = 15,

    // 1. Varied / Multi-Muezzin Adhan Rotation (أذان متنوع للصلوات مع استقلال أذان الفجر)
    val isVariedAthanEnabled: Boolean = false, // تنوع المؤذنين تلقائياً في الظهر والعصر والمغرب والعشاء (معطل افتراضياً لاحترام المؤذن المحدد لكل صلاة)
    val variedAthanPoolIds: String = "ATHAN_MAKKAH,ATHAN_MADINAH,ATHAN_AFASY,ATHAN_ABDULBASIT,ATHAN_EGYPT,ATHAN_QATAMI,ATHAN_DOSARI,ATHAN_AQSA",
    val isVariedFajrAthanEnabled: Boolean = false, // تنوع مؤذني الفجر (مع التثبيت الافتراضي على أذان الفجر المستقل بالتثويب)
    val fajrAthanPoolIds: String = "ATHAN_FAJR,ATHAN_BOKHARI,ATHAN_MAKKAH_FAJR",

    // 2. Notification & Qiyam Alarm Custom Sounds (أصوات الإشعارات ومنبه قيام الليل)
    val qiyamAlarmSound: SoundType = SoundType.TAWASHIH_TOBAR, // صوت منبه قيام الليل والسحور
    val generalNotificationSound: SoundType = SoundType.SYSTEM_DEFAULT, // صوت إشعارات الأذكار والقرآن والصيام (افتراضياً: نغمة الهاتف)
    val hourlyDhikrSound: SoundType = SoundType.SYSTEM_DEFAULT, // صوت التذكير الساعي (افتراضياً: نغمة الهاتف)
    val notificationVolume: Float = 0.9f, // مستوى صوت الإشعارات والمنبهات

    // 3. Alert Screen & Live Synchronized Lyrics Settings (إعدادات شاشات التنبيه وكلمات الأذان المتزامنة)
    val isLiveAthanLyricsEnabled: Boolean = true, // كتابة كلمات الأذان متزامنة مع المؤذن لحظة بلحظة
    val isSunnahResponseShown: Boolean = true, // إظهار الترديد المسنون خلف المؤذن
    val isKeepScreenOnDuringAlert: Boolean = true, // منع إطفاء أو انقطاع الشاشة طوال عمل شاشة التنبيه
    val playDuaAfterAthanAutomatically: Boolean = true, // تشغيل دعاء أو صوت ما بعد الأذان تلقائياً بعد انتهاء الأذان
    val postAthanSound: SoundType = SoundType.DUA_AFTER_ATHAN, // الصوت الذي يعمل بعد انتهاء الأذان
    val isIqamaEnabled: Boolean = true, // تفعيل أو إلغاء تنبيهات إقامة الصلاة بالكامل
    val isAutoDismissAthanScreenEnabled: Boolean = true, // الإغلاق التلقائي لشاشة الأذان والإقامة بعد الانتهاء (باستثناء شاشة اقتراب الصلاة)
    val isFlipToMuteEnabled: Boolean = true, // قلب الهاتف لكتم صوت الأذان فوراً

    // 4. Persistent Notification Color Mix Theme & Notification Sound Controls
    val persistentNotificationTheme: PersistentNotificationTheme = PersistentNotificationTheme.SAPPHIRE_CYAN,
    val showStopSoundOnNotifications: Boolean = true,
    val muteNotificationsDuringQuran: Boolean = true,
    val muteNotificationOnVolumePress: Boolean = true,

    // 5. Device Performance Tier & Universal Device Compatibility (تأقلم التطبيق مع الأجهزة القوية والمتوسطة والضعيفة)
    val devicePerformanceTier: DevicePerformanceTier = DevicePerformanceTier.STRONG,
    val hasCompletedDeviceSetup: Boolean = false,
    val isSystemOverlaySupportedAndAllowed: Boolean = true,

    // 6. Ramadan & Sacred Months Seasonal Features & Decorations (زينة وميزات شهر رمضان والأشهر الحرم)
    val seasonalDecorationMode: SeasonalDecorationMode = SeasonalDecorationMode.AUTO_HIJRI,
    val isIftarCannonEnabled: Boolean = true, // تشغيل مدفع الإفطار عند أذان المغرب في رمضان
    val isSuhoorAlarmEnabled: Boolean = true, // تفعيل منبه السحور والمسحراتي
    val suhoorMinutesBeforeFajr: Int = 45, // التنبيه بالسحور قبل الفجر بالدقائق
    val suhoorAlarmSound: SoundType = SoundType.SUHOOR_MESAHARATY,
    val imsakMinutesBeforeFajr: Int = 0, // وقت الإمساك: 0 = مع بداية أذان الفجر مباشرة (أو قبل الفجر بدقائق حسب الاختيار)
    val isPreImsakReminderEnabled: Boolean = true, // تذكير شرب الماء وتبييت النية قبل الإمساك بـ 5 دقائق
    val isSacredMonthsFastingReminderEnabled: Boolean = true, // تنبيهات صيام عاشوراء وعرفة والأيام البيض والنوافل
    val isFastingEveReminderEnabled: Boolean = true, // تذكير ليلة الصيام المسائي لتبييت النية وتجهيز السحور
    val fastingEveReminderHour: Int = 20,
    val fastingEveReminderMinute: Int = 30,
    val fastingEveMonThu: Boolean = true,
    val fastingEveWhiteDays: Boolean = true,
    val fastingEveSacredAndShawwal: Boolean = true,
    val isQadaPlanReminderEnabled: Boolean = false, // تفعيل جدول القضاء الأسبوعي
    val qadaPlanWeekdaysCsv: String = "1,4", // أيام الأسبوع المختارة للقضاء (1=الإثنين .. 7=الأحد)
    val isZakatFitrReminderEnabled: Boolean = true, // تذكير إخراج زكاة الفطر قبل صلاة العيد

    // 7. Smart Notification Reliability & Experience Upgrades
    val usePrayerAnchoredAthkarTimes: Boolean = true, // ربط أذكار الصباح بالفجر+15د والمساء بالعصر+20د تلقائياً
    val isGentleFadeInEnabled: Boolean = true, // رفع تدريجي لطيف لصوت الفجر وقيام الليل والسحور

    // 8. Immediate Pre-Adhan Direct Call (إعدادات الصوت الحقيقي المباشر قبل الأذان: الصلاة يا مسلمين / إلا صلاتي / تلاوات حقيقية)
    val isImmediatePreAdhanEnabled: Boolean = true,
    val immediatePreAdhanLeadSeconds: Int = 0, // 0 = متصل بالأذان مباشرةً دون فاصل، أو 5..45 ثانية قبيل الأذان مباشرةً
    val immediatePreAdhanSound: SoundType = SoundType.IMMEDIATE_SALAH_YA_MUSLIMEEN,
    val immediatePreAdhanPoolIds: String = "",
    val immediatePreAdhanVolume: Float = 0.90f, // مستوى صوت مستقل للنداء الذي قبل الأذان مباشرة
    val immediatePreAdhanVibrate: Boolean = true, // اهتزاز الهاتف مع النداء المباشر قبل الأذان
    val immediatePreAdhanPrayersCsv: String = "FAJR,DHUHR,ASR,MAGHRIB,ISHA", // الصلوات المفعّل لها النداء قبل الأذان
    val immediatePreAdhanSpeakCall: Boolean = true, // نطق عبارة النداء («الصلاة يا مسلمين» / «إلا صلاتي») بعد التلاوة الحقيقية

    // 9. Smart Friday & Ramadan Auto-Pilot Modes & Audio Continuity
    val autoFridayModeEnabled: Boolean = true,
    val autoRamadanModeEnabled: Boolean = true,
    val preserveCustomMuezzinInRamadanMaghrib: Boolean = false,
    val autoResumeQuranAfterAdhan: Boolean = true
) {
    fun getVariedAthanPool(): List<SoundType> {
        val parsed = variedAthanPoolIds.split(",")
            .mapNotNull { id ->
                try {
                    SoundType.valueOf(id.trim())
                } catch (_: Exception) {
                    null
                }
            }
            .filter { it.category == SoundCategory.ATHAN && !it.isFajrOnlyAthan }
        return parsed.ifEmpty {
            listOf(
                SoundType.ATHAN_MAKKAH,
                SoundType.ATHAN_MADINAH,
                SoundType.ATHAN_AFASY,
                SoundType.ATHAN_ABDULBASIT,
                SoundType.ATHAN_EGYPT
            )
        }
    }

    fun getFajrAthanPool(): List<SoundType> {
        val parsed = fajrAthanPoolIds.split(",")
            .mapNotNull { id ->
                try {
                    SoundType.valueOf(id.trim())
                } catch (_: Exception) {
                    null
                }
            }
            .filter { it.isFajrOnlyAthan }
        return parsed.ifEmpty {
            listOf(
                SoundType.ATHAN_FAJR,
                SoundType.ATHAN_BOKHARI,
                SoundType.ATHAN_MAKKAH_FAJR
            )
        }
    }

    fun getTawashihPool(): List<SoundType> {
        val parsed = tawashihPoolIds.split(",")
            .mapNotNull { token ->
                val clean = token.trim()
                if (clean.isEmpty()) null else try {
                    SoundType.valueOf(clean)
                } catch (_: Exception) {
                    SoundType.entries.find { it.id == clean }
                }
            }
            .filter { it.category == SoundCategory.TAWASHIH }
            .distinct()
        return parsed.ifEmpty { listOf(selectedTawashihSound) }
    }

    fun resolveTawashihSound(
        daySeed: Int = java.time.LocalDate.now().dayOfYear,
        prayerType: PrayerType = PrayerType.FAJR
    ): SoundType {
        val pool = getTawashihPool()
        if (pool.size <= 1) return pool.firstOrNull() ?: selectedTawashihSound
        val idx = kotlin.math.abs(daySeed + prayerType.ordinal) % pool.size
        return pool[idx]
    }

    fun resolveIqamaSoundForPrayer(
        prayerType: PrayerType,
        daySeed: Int = java.time.LocalDate.now().dayOfYear
    ): SoundType {
        val prayerSetting = getSettingForPrayer(prayerType)
        val pool = prayerSetting.getIqamaPool()
        if (pool.isEmpty()) return prayerSetting.selectedIqamaSound
        if (pool.size == 1) return pool.first()
        val idx = kotlin.math.abs(daySeed + prayerType.ordinal) % pool.size
        return pool[idx]
    }

    /**
     * Effective interval in minutes for periodic Salawat reminders (1..1440 min).
     * Halves the interval on Fridays (minimum 1 min) when [isSalawatFridayIntensiveEnabled] is active.
     */
    fun getEffectiveSalawatIntervalMinutes(isFriday: Boolean = false): Int {
        val base = salawatIntervalMinutes.coerceIn(1, 1440)
        return if (isFriday && isSalawatFridayIntensiveEnabled) {
            (base / 2).coerceAtLeast(1)
        } else {
            base
        }
    }

    fun formatSalawatInterval(
        isArabic: Boolean,
        minutes: Int = salawatIntervalMinutes
    ): String {
        val m = minutes.coerceIn(1, 1440)
        if (!isArabic) {
            val h = m / 60
            val rem = m % 60
            return when {
                h == 0 -> "$m min"
                rem == 0 -> "${h}h"
                else -> "${h}h ${rem}m"
            }
        }
        val h = m / 60
        val rem = m % 60
        if (h == 0) {
            return when (m) {
                1 -> "دقيقة واحدة"
                2 -> "دقيقتان"
                in 3..10 -> "$m دقائق"
                else -> "$m دقيقة"
            }
        }
        val hourPart = when (h) {
            1 -> "ساعة"
            2 -> "ساعتان"
            in 3..10 -> "$h ساعات"
            else -> "$h ساعة"
        }
        if (rem == 0) return hourPart
        val minPart = when (rem) {
            1 -> "دقيقة"
            2 -> "دقيقتان"
            in 3..10 -> "$rem دقائق"
            else -> "$rem دقيقة"
        }
        return "$hourPart و$minPart"
    }

    /**
     * Resolves the offline Salawat voice for the given rotation step.
     * Rotates through all 5 bundled authentic voices when [isSalawatVariedVoicesEnabled] is enabled
     * and the user has not explicitly muted Salawat audio.
     */
    fun resolveSalawatSound(rotationStep: Int = 0): SoundType {
        if (selectedSalawatSound == SoundType.MUTE) return SoundType.MUTE
        if (!isSalawatVariedVoicesEnabled) return selectedSalawatSound
        val salawatVoices = SoundType.getSalawatSounds()
        if (salawatVoices.isEmpty()) return selectedSalawatSound
        val idx = kotlin.math.abs(rotationStep) % salawatVoices.size
        return salawatVoices[idx]
    }

    fun getImmediatePreAdhanPool(): List<SoundType> {
        val parsed = immediatePreAdhanPoolIds.split(",")
            .mapNotNull { token ->
                val clean = token.trim()
                if (clean.isEmpty()) null else try {
                    SoundType.valueOf(clean)
                } catch (_: Exception) {
                    SoundType.entries.find { it.id == clean }
                }
            }
            .filter { it.isImmediatePreAdhanCall }
            .distinct()
        return parsed.ifEmpty { listOf(immediatePreAdhanSound) }
    }

    fun getImmediatePreAdhanLeadSecondsFor(prayerType: PrayerType): Int {
        val overrideSecs = getSettingForPrayer(prayerType).immediatePreAdhanLeadSecondsOverride
        return if (overrideSecs in 0..45) overrideSecs else immediatePreAdhanLeadSeconds.coerceIn(0, 45)
    }

    fun isImmediatePreAdhanChainedDirectFor(prayerType: PrayerType): Boolean {
        return isImmediatePreAdhanEnabledFor(prayerType) && getImmediatePreAdhanLeadSecondsFor(prayerType) == 0
    }

    fun formatImmediatePreAdhanTimingSummary(
        prayerType: PrayerType? = null,
        isArabic: Boolean
    ): String {
        val secs = if (prayerType != null) {
            getImmediatePreAdhanLeadSecondsFor(prayerType)
        } else {
            immediatePreAdhanLeadSeconds.coerceIn(0, 45)
        }
        return if (secs == 0) {
            if (isArabic) "متصل بالأذان مباشرة" else "Direct into Adhan"
        } else {
            if (isArabic) "قبل الأذان بـ $secs ث" else "${secs}s before Adhan"
        }
    }

    fun formatImmediatePreAdhanShortBadge(
        prayerType: PrayerType? = null,
        isArabic: Boolean
    ): String {
        val secs = if (prayerType != null) {
            getImmediatePreAdhanLeadSecondsFor(prayerType)
        } else {
            immediatePreAdhanLeadSeconds.coerceIn(0, 45)
        }
        return if (secs == 0) {
            if (isArabic) "مباشر" else "Direct"
        } else {
            if (isArabic) "${secs}ث" else "${secs}s"
        }
    }

    fun getImmediatePreAdhanPoolFor(prayerType: PrayerType): List<SoundType> {
        val perPrayerPool = getSettingForPrayer(prayerType).getImmediatePreAdhanOverridePool()
        return if (perPrayerPool.isNotEmpty()) perPrayerPool else getImmediatePreAdhanPool()
    }

    fun resolveImmediatePreAdhanSound(
        prayerType: PrayerType,
        daySeed: Int = java.time.LocalDate.now().dayOfYear
    ): SoundType {
        val pool = getImmediatePreAdhanPoolFor(prayerType)
        if (pool.size <= 1) return pool.firstOrNull() ?: immediatePreAdhanSound
        val idx = kotlin.math.abs(daySeed + prayerType.ordinal) % pool.size
        return pool[idx]
    }

    fun getImmediatePreAdhanEnabledPrayers(): Set<PrayerType> {
        val allowed = setOf(PrayerType.FAJR, PrayerType.DHUHR, PrayerType.ASR, PrayerType.MAGHRIB, PrayerType.ISHA)
        if (immediatePreAdhanPrayersCsv.isBlank()) return emptySet()
        return immediatePreAdhanPrayersCsv.split(",")
            .mapNotNull { token ->
                val clean = token.trim()
                if (clean.isEmpty()) null else try {
                    PrayerType.valueOf(clean)
                } catch (_: Exception) {
                    null
                }
            }
            .filter { it in allowed }
            .toSet()
    }

    fun isImmediatePreAdhanEnabledFor(prayerType: PrayerType): Boolean {
        if (!isImmediatePreAdhanEnabled || prayerType == PrayerType.SUNRISE) return false
        return prayerType in getImmediatePreAdhanEnabledPrayers()
    }

    fun withToggledImmediatePreAdhanPrayer(prayerType: PrayerType): AppSettings {
        val current = getImmediatePreAdhanEnabledPrayers().toMutableSet()
        if (prayerType in current) current.remove(prayerType) else current.add(prayerType)
        val ordered = listOf(PrayerType.FAJR, PrayerType.DHUHR, PrayerType.ASR, PrayerType.MAGHRIB, PrayerType.ISHA)
            .filter { it in current }
        return copy(immediatePreAdhanPrayersCsv = ordered.joinToString(",") { it.name })
    }

    fun getSavedCities(): List<City> {
        if (savedCitiesSerialized.isBlank()) return emptyList()
        return savedCitiesSerialized.split(";;")
            .mapNotNull { entry ->
                val parts = entry.split("|")
                if (parts.size < 7) return@mapNotNull null
                val lat = parts[4].toDoubleOrNull() ?: return@mapNotNull null
                val lng = parts[5].toDoubleOrNull() ?: return@mapNotNull null
                City(
                    nameAr = parts[0],
                    nameEn = parts[1],
                    countryAr = parts[2],
                    countryEn = parts[3],
                    latitude = lat,
                    longitude = lng,
                    timeZoneId = parts[6]
                )
            }
    }

    fun withAddedSavedCity(city: City): AppSettings {
        val existing = getSavedCities()
        if (existing.any {
                it.nameAr == city.nameAr &&
                    kotlin.math.abs(it.latitude - city.latitude) < 0.02 &&
                    kotlin.math.abs(it.longitude - city.longitude) < 0.02
            }
        ) {
            return this
        }
        val updated = (existing + city).takeLast(12)
        return copy(savedCitiesSerialized = serializeCities(updated))
    }

    fun withRemovedSavedCity(city: City): AppSettings {
        val updated = getSavedCities().filterNot {
            it.nameAr == city.nameAr &&
                kotlin.math.abs(it.latitude - city.latitude) < 0.02 &&
                kotlin.math.abs(it.longitude - city.longitude) < 0.02
        }
        return copy(savedCitiesSerialized = serializeCities(updated))
    }

    private fun serializeCities(cities: List<City>): String {
        fun clean(s: String) = s.replace("|", " ").replace(";;", " ").trim()
        return cities.joinToString(";;") { c ->
            listOf(
                clean(c.nameAr),
                clean(c.nameEn),
                clean(c.countryAr),
                clean(c.countryEn),
                c.latitude.toString(),
                c.longitude.toString(),
                clean(c.timeZoneId)
            ).joinToString("|")
        }
    }

    /**
     * Resolves the exact Athan sound to play for a given prayer and day/occurrence.
     * - During Ramadan, Maghrib Adhan is ALWAYS fixed to Sheikh Muhammad Rifat ([SoundType.ATHAN_EGYPT])
     *   unless the user explicitly muted Maghrib.
     * - Fajr ALWAYS uses a dedicated Fajr Athan with Tathweeb ("الصلاة خير من النوم": ATHAN_FAJR, ATHAN_BOKHARI, or ATHAN_MAKKAH_FAJR).
     *   If the user selected multiple Fajr Adhans for Fajr, rotates through that Fajr pool automatically.
     * - Other prayers (Dhuhr, Asr, Maghrib outside Ramadan, Isha) never use Fajr-only Adhans.
     *   If a single prayer has multiple selected Adhans in [SinglePrayerSetting.athanPoolCsv], it rotates across them;
     *   otherwise if [isVariedAthanEnabled] is true, it rotates across the global varied Muezzin pool.
     */
    fun resolveAthanSoundForPrayer(
        prayerType: PrayerType,
        daySeed: Int = java.time.LocalDate.now().dayOfYear,
        isRamadan: Boolean = false
    ): SoundType {
        val prayerSetting = getSettingForPrayer(prayerType)
        if (prayerType == PrayerType.MAGHRIB && isRamadan && !preserveCustomMuezzinInRamadanMaghrib) {
            return if (prayerSetting.selectedAthanSound == SoundType.MUTE) {
                SoundType.MUTE
            } else {
                SoundType.ATHAN_EGYPT
            }
        }
        if (prayerType == PrayerType.FAJR) {
            val singleFajrPool = prayerSetting.getAthanPool()
            if (singleFajrPool.size > 1) {
                val idx = kotlin.math.abs(daySeed) % singleFajrPool.size
                return singleFajrPool[idx]
            }
            if (!isVariedFajrAthanEnabled) {
                val chosen = prayerSetting.selectedAthanSound
                return when {
                    chosen == SoundType.MUTE -> SoundType.MUTE
                    chosen.isFajrOnlyAthan -> chosen
                    else -> SoundType.ATHAN_FAJR
                }
            }
            val fajrPool = getFajrAthanPool()
            val idx = kotlin.math.abs(daySeed) % fajrPool.size
            return fajrPool[idx]
        }

        val perPrayerPool = prayerSetting.getAthanPool()
        if (perPrayerPool.size > 1) {
            val idx = kotlin.math.abs(daySeed + prayerType.ordinal) % perPrayerPool.size
            return perPrayerPool[idx]
        }

        if (!isVariedAthanEnabled) {
            val chosen = prayerSetting.selectedAthanSound
            return if (chosen.isFajrOnlyAthan) {
                if (!selectedAthanSound.isFajrOnlyAthan) selectedAthanSound else SoundType.ATHAN_MAKKAH
            } else {
                chosen
            }
        }

        val pool = getVariedAthanPool()
        val index = kotlin.math.abs(daySeed + prayerType.ordinal * 2) % pool.size
        return pool[index]
    }

    fun getSettingForPrayer(prayerType: PrayerType): SinglePrayerSetting {
        return when (prayerType) {
            PrayerType.FAJR -> fajrSettings
            PrayerType.DHUHR -> dhuhrSettings
            PrayerType.ASR -> asrSettings
            PrayerType.MAGHRIB -> maghribSettings
            PrayerType.ISHA -> ishaSettings
            else -> SinglePrayerSetting(prayerType)
        }
    }

    fun updateSettingForPrayer(prayerType: PrayerType, updated: SinglePrayerSetting): AppSettings {
        val sanitizedAthanPool = updated.getAthanPool()
        val sanitizedPrimaryAthan = when {
            prayerType == PrayerType.FAJR -> {
                if (updated.selectedAthanSound == SoundType.MUTE || updated.selectedAthanSound.isFajrOnlyAthan) {
                    updated.selectedAthanSound
                } else {
                    sanitizedAthanPool.firstOrNull { it.isFajrOnlyAthan } ?: SoundType.ATHAN_FAJR
                }
            }
            updated.selectedAthanSound.isFajrOnlyAthan -> {
                sanitizedAthanPool.firstOrNull { !it.isFajrOnlyAthan }
                    ?: if (!selectedAthanSound.isFajrOnlyAthan) selectedAthanSound else SoundType.ATHAN_MAKKAH
            }
            else -> updated.selectedAthanSound
        }
        val sanitizedPoolCsv = if (sanitizedAthanPool.size > 1) {
            sanitizedAthanPool.joinToString(",") { it.name }
        } else {
            ""
        }
        val sanitizedIqamaPool = updated.getIqamaPool()
        val sanitizedIqamaCsv = if (sanitizedIqamaPool.size > 1) {
            sanitizedIqamaPool.joinToString(",") { it.name }
        } else {
            ""
        }
        val sanitized = updated.copy(
            selectedAthanSound = sanitizedPrimaryAthan,
            athanPoolCsv = sanitizedPoolCsv,
            iqamaPoolCsv = sanitizedIqamaCsv
        )
        return when (prayerType) {
            PrayerType.FAJR -> copy(
                fajrSettings = sanitized,
                isVariedFajrAthanEnabled = if (sanitized.selectedAthanSound != fajrSettings.selectedAthanSound || sanitized.athanPoolCsv.isNotBlank()) false else isVariedFajrAthanEnabled
            )
            PrayerType.DHUHR -> copy(
                dhuhrSettings = sanitized,
                isVariedAthanEnabled = if (sanitized.selectedAthanSound != dhuhrSettings.selectedAthanSound) false else isVariedAthanEnabled
            )
            PrayerType.ASR -> copy(
                asrSettings = sanitized,
                isVariedAthanEnabled = if (sanitized.selectedAthanSound != asrSettings.selectedAthanSound) false else isVariedAthanEnabled
            )
            PrayerType.MAGHRIB -> copy(
                maghribSettings = sanitized,
                isVariedAthanEnabled = if (sanitized.selectedAthanSound != maghribSettings.selectedAthanSound) false else isVariedAthanEnabled
            )
            PrayerType.ISHA -> copy(
                ishaSettings = sanitized,
                isVariedAthanEnabled = if (sanitized.selectedAthanSound != ishaSettings.selectedAthanSound) false else isVariedAthanEnabled
            )
            else -> this
        }
    }
}

enum class PersistentNotificationTheme(
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val primaryColorHex: Int,
    val secondaryColorHex: Int,
    val accentColorHex: Int
) {
    EMERALD_GOLD(
        titleAr = "مزيج الزمرد الملكي والذهبي",
        titleEn = "Royal Emerald & Gold Mix",
        subtitleAr = "تدرج أخضر زمردي فاخر مع لمسات ذهبية مشرقة",
        primaryColorHex = 0xFF0A3D2E.toInt(),
        secondaryColorHex = 0xFF145E46.toInt(),
        accentColorHex = 0xFFD4AF37.toInt()
    ),
    SAPPHIRE_CYAN(
        titleAr = "مزيج الياقوت الأزرق والفيروزي",
        titleEn = "Sapphire & Cyan Mix",
        subtitleAr = "تدرج أزرق سماوي عميق مستوحى من قبة الصخرة",
        primaryColorHex = 0xFF0B2545.toInt(),
        secondaryColorHex = 0xFF134074.toInt(),
        accentColorHex = 0xFF38BDF8.toInt()
    ),
    BURGUNDY_AMBER(
        titleAr = "مزيج العنابي والكهرمان الدافئ",
        titleEn = "Burgundy & Warm Amber Mix",
        subtitleAr = "تدرج عنابي ملكي دافئ مع إضاءة كهرمانية",
        primaryColorHex = 0xFF3B0D1E.toInt(),
        secondaryColorHex = 0xFF6A1B35.toInt(),
        accentColorHex = 0xFFF59E0B.toInt()
    ),
    AMETHYST_ROSE(
        titleAr = "مزيج الأرجواني والوردي الفاخر",
        titleEn = "Amethyst & Rose Gold Mix",
        subtitleAr = "تدرج بنفسجي هادئ مع إشراقة ذهبية وردية",
        primaryColorHex = 0xFF23153C.toInt(),
        secondaryColorHex = 0xFF3F2668.toInt(),
        accentColorHex = 0xFFF472B6.toInt()
    ),
    MIDNIGHT_ONYX(
        titleAr = "مزيج الليل الفحمي والذهبي",
        titleEn = "Midnight Onyx & Gold Mix",
        subtitleAr = "تباين داكن فخم مريح للعين مع تفاصيل ذهبية",
        primaryColorHex = 0xFF0F172A.toInt(),
        secondaryColorHex = 0xFF1E293B.toInt(),
        accentColorHex = 0xFFEAB308.toInt()
    ),
    DAWN_AURORA(
        titleAr = "مزيج شفق الفجر والغروب",
        titleEn = "Dawn Aurora Multi-Color Mix",
        subtitleAr = "مزيج متناغم بين الأزرق الليلي والأرجواني والذهبي",
        primaryColorHex = 0xFF1A1C4B.toInt(),
        secondaryColorHex = 0xFF432357.toInt(),
        accentColorHex = 0xFFFBBF24.toInt()
    )
}

enum class DevicePerformanceTier(
    val titleAr: String,
    val titleEn: String,
    val shortBadgeAr: String,
    val shortBadgeEn: String,
    val descriptionAr: String,
    val descriptionEn: String
) {
    STRONG(
        titleAr = "جهاز قوي (الأداء الكامل والرسوميات الفائقة)",
        titleEn = "Strong Device (Full Performance & Visuals)",
        shortBadgeAr = "قوي • أداء كامل 🚀",
        shortBadgeEn = "Strong • Full 🚀",
        descriptionAr = "تفعيل كافة المؤثرات البصرية، التحميل المسبق للأصوات بالخلفية، وشاشات التنبيه الكاملة والنافذة العائمة فوق التطبيقات.",
        descriptionEn = "Enables all visual animations, background audio preloading, and full-screen overlays over other apps."
    ),
    MEDIUM(
        titleAr = "جهاز متوسط (الأداء المتوازن والسلس)",
        titleEn = "Medium Device (Balanced & Smooth Mode)",
        shortBadgeAr = "متوسط • متوازن ⚡",
        shortBadgeEn = "Medium • Balanced ⚡",
        descriptionAr = "توازن ذكي يوفر استهلاك الذاكرة والبطارية مع إيقاف التحميل الثقيل بالخلفية والحفاظ على سلاسة الواجهة وشاشات الأذان.",
        descriptionEn = "Smart balance saving RAM and battery by disabling heavy background preloading while keeping smooth UI and alerts."
    ),
    WEAK(
        titleAr = "جهاز ضعيف أو لا يدعم الظهور فوق التطبيقات (وضع الخفة القصوى)",
        titleEn = "Weak Device / No Overlay Support (Ultra-Light Mode)",
        shortBadgeAr = "ضعيف • خفة قصوى بدون تهنيج 🛡️",
        shortBadgeEn = "Lite • Zero-Lag 🛡️",
        descriptionAr = "يمنع أي تهنيج أو ثقل تماماً عبر إيقاف الرسوميات المستمرة والنوافذ العائمة، ويعمل بنظام الإشعارات الفورية والصوت المباشر المتوافق مع جميع الهواتف.",
        descriptionEn = "Eliminates lag by disabling continuous animations and system overlays, using instant notifications & direct audio compatible with all devices."
    )
}

enum class TawashihRepeatMode(
    val durationMinutes: Int, // 0 = play once, >0 = repeat for N minutes, -1 = repeat until Adhan
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String
) {
    ONCE(
        durationMinutes = 0,
        titleAr = "مرة واحدة فقط",
        titleEn = "Play Once",
        subtitleAr = "تشغيل المقطع مرة واحدة فقط ثم التوقف تلقائياً"
    ),
    MINUTES_5(
        durationMinutes = 5,
        titleAr = "تكرار لمدة 5 دقائق",
        titleEn = "Repeat for 5 Mins",
        subtitleAr = "تكرار التواشيح لمدة 5 دقائق مع التوقف قبل الأذان"
    ),
    MINUTES_10(
        durationMinutes = 10,
        titleAr = "تكرار لمدة 10 دقائق",
        titleEn = "Repeat for 10 Mins",
        subtitleAr = "تكرار التواشيح لمدة 10 دقائق مع التوقف قبل الأذان"
    ),
    UNTIL_ATHAN(
        durationMinutes = -1,
        titleAr = "تكرار متواصل حتى الأذان",
        titleEn = "Repeat Until Adhan",
        subtitleAr = "تكرار الابتهالات حتى قبيل رفع الأذان بثوانٍ دون اختلاط بالأذان"
    )
}

enum class SeasonalDecorationMode(
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String
) {
    AUTO_HIJRI(
        titleAr = "تلقائي حسب التاريخ الهجري 📅",
        titleEn = "Automatic by Hijri Date 📅",
        subtitleAr = "يتزين التطبيق تلقائياً عند دخول شهر رمضان أو الأشهر الحرم وعشر ذي الحجة"
    ),
    ALWAYS_RAMADAN(
        titleAr = "تفعيل زينة وأجواء رمضان دائماً 🌙",
        titleEn = "Always Show Ramadan Decorations 🌙",
        subtitleAr = "تزيين الشاشة الرئيسية وشاشة الأذان والإقامة بفوانيس وهلال رمضان ومدفع الإفطار"
    ),
    ALWAYS_SACRED_MONTHS(
        titleAr = "تفعيل زينة الأشهر الحرم دائماً 🕋",
        titleEn = "Always Show Sacred Months Theme 🕋",
        subtitleAr = "إظهار شارة وزخارف الأشهر الحرم الأربعة وتعظيم شعائر الله في التطبيق"
    ),
    ALWAYS_DHUL_HIJJAH(
        titleAr = "تفعيل زينة عشر ذي الحجة والحج 🕋",
        titleEn = "Always Show 10 Days of Dhul-Hijjah 🕋",
        subtitleAr = "تزيين التطبيق بأجواء الكعبة المشرفة وتكبيرات عشر ذي الحجة ويوم عرفة"
    ),
    OFF(
        titleAr = "إيقاف الزينة الموسمية",
        titleEn = "Disable Seasonal Decorations",
        subtitleAr = "عرض الواجهة الكلاسيكية للتطبيق بدون زخارف موسمية"
    )
}





