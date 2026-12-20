package com.example.model

enum class SmartReminderTriggerType(
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String,
    val descriptionEn: String
) {
    TIME_BASED("أوقات مخصصة", "Scheduled Times", "تنبيه في مواعيد يومية ثابتة", "Triggers at specific times daily"),
    DEVICE_UNLOCK("فتح قفل الهاتف", "Device Unlock", "تنبيه عند فتح قفل الشاشة بعد فترة خمول", "Triggers when phone is unlocked after idle time"),
    ACTIVE_INTERVAL("الاستخدام الدوري", "Active Usage", "تذكير دوري أثناء النشاط على الهاتف", "Periodic reminder during active usage"),
    POST_PRAYER("ما بعد الصلاة", "Post-Prayer", "تذكير بأذكار الصلاة بعد انقضاء وقت الأذان", "Triggers after prayer time"),
    FRIDAY_SPECIAL("تذكير الجمعة", "Friday Special", "سورة الكهف والصلاة على النبي يوم الجمعة", "Kahf & Salawat reminder on Fridays")
}

data class SmartAthkarSettings(
    val isEnabled: Boolean = true,
    
    // 1. Time-Based Triggers
    val isMorningEnabled: Boolean = true,
    val morningHour: Int = 7,
    val morningMinute: Int = 0,
    
    val isEveningEnabled: Boolean = true,
    val eveningHour: Int = 16,
    val eveningMinute: Int = 30,
    
    val isSleepEnabled: Boolean = true,
    val sleepHour: Int = 22,
    val sleepMinute: Int = 30,
    
    val isQiyamEnabled: Boolean = false,
    val qiyamHour: Int = 2,
    val qiyamMinute: Int = 0,
    
    val isFridayKahfEnabled: Boolean = true,
    val fridayHour: Int = 9,
    val fridayMinute: Int = 0,
    
    // 2. Activity & Device Triggers
    val isUnlockTriggerEnabled: Boolean = false,
    val unlockCooldownMinutes: Int = 180, // Minimum minutes between unlock reminders
    
    val isActiveIntervalEnabled: Boolean = false,
    val activeIntervalMinutes: Int = 60, // Every 30, 60, or 120 mins
    
    val isPostPrayerTriggerEnabled: Boolean = true,
    val postPrayerDelayMinutes: Int = 10,
    
    // 3. Customizable Categories Filter
    val categoryMorningEvening: Boolean = true,
    val categoryPostPrayer: Boolean = true,
    val categorySleepWaking: Boolean = true,
    val categoryTasbeehIstighfar: Boolean = true,
    val categoryQuranicDuas: Boolean = true,
    val categoryPropheticHadiths: Boolean = true,
    
    // 4. Quiet Hours & Notification Behavior
    val isQuietHoursEnabled: Boolean = true,
    val quietStartHour: Int = 23, // 11 PM
    val quietEndHour: Int = 5,    // 5 AM
    
    val isSoundEnabled: Boolean = true,
    val selectedSound: SoundType = SoundType.SYSTEM_DEFAULT,
    val isVibrationEnabled: Boolean = true,
    
    // Last triggered timestamp to enforce cooldowns
    val lastUnlockTriggerTimeMs: Long = 0L,
    val totalSmartRemindersTriggered: Int = 0
) {
    fun isCategoryEnabled(category: AzkarCategory): Boolean {
        return when (category) {
            AzkarCategory.MORNING, AzkarCategory.EVENING -> categoryMorningEvening
            AzkarCategory.POST_PRAYER -> categoryPostPrayer
            AzkarCategory.SLEEP -> categorySleepWaking
            AzkarCategory.ISTIGHFAR_TAWBAH -> categoryTasbeehIstighfar
            AzkarCategory.FORTY_NAWAWI, AzkarCategory.PROPHETIC_HADITHS, AzkarCategory.SALAF_ATHKAR, AzkarCategory.JAWAMI_DUA -> categoryPropheticHadiths
            AzkarCategory.QURANIC_DUA -> categoryQuranicDuas
            else -> true
        }
    }
}
