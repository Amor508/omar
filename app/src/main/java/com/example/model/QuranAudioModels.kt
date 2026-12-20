package com.example.model

data class QuranReciter(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val styleAr: String,
    val styleEn: String,
    val serverBaseUrl: String,
    val countSurahs: Int = 114,
    val avatarEmoji: String = "🎙️",
    val everyAyahFolder: String = "Alafasy_128kbps",
    val hasPageMp3s: Boolean = true,
    val mp3QuranTimingReadId: Int? = null,
    val usesSurahStreamForPages: Boolean = false
)

object QuranRecitersDatabase {
    val RECITERS = listOf(
        QuranReciter(
            id = "hussary_radio_khatmah",
            nameAr = "محمود خليل الحصري (ختمة الإذاعة المصرية)",
            nameEn = "Mahmoud Khalil Al-Hussary (Egyptian Radio Khatmah)",
            styleAr = "الختمة المرتلة التاريخية للإذاعة المصرية • ١١٤ سورة",
            styleEn = "Historic Egyptian Radio Khatmah",
            serverBaseUrl = "https://server13.mp3quran.net/husr/",
            avatarEmoji = "📻",
            everyAyahFolder = "Husary_128kbps",
            hasPageMp3s = true
        ),
        QuranReciter(
            id = "afasy",
            nameAr = "مشاري بن راشد العفاسي",
            nameEn = "Mishary Rashid Al-Afasy",
            styleAr = "مرتل - حفص عن عاصم",
            styleEn = "Murattal - Hafs",
            serverBaseUrl = "https://server8.mp3quran.net/afs/",
            avatarEmoji = "🎙️",
            everyAyahFolder = "Alafasy_128kbps",
            hasPageMp3s = true
        ),
        QuranReciter(
            id = "abdulbasit_murattal",
            nameAr = "عبد الباسط عبد الصمد (مرتل)",
            nameEn = "Abdul Basit (Murattal)",
            styleAr = "مرتل - المصحف المرتل",
            styleEn = "Murattal - Hafs",
            serverBaseUrl = "https://server7.mp3quran.net/basit/",
            avatarEmoji = "🕌",
            everyAyahFolder = "Abdul_Basit_Murattal_192kbps",
            hasPageMp3s = true
        ),
        QuranReciter(
            id = "abdulbasit_mojawwad",
            nameAr = "عبد الباسط عبد الصمد (مجود)",
            nameEn = "Abdul Basit (Mojawwad)",
            styleAr = "المصحف المجود بخشوع عالي",
            styleEn = "Mojawwad Style",
            serverBaseUrl = "https://server13.mp3quran.net/basit_mjwd/",
            avatarEmoji = "✨",
            everyAyahFolder = "Abdul_Basit_Mujawwad_128kbps",
            hasPageMp3s = true
        ),
        QuranReciter(
            id = "hussary_khatmah2",
            nameAr = "محمود خليل الحصري (الختمة الثانية)",
            nameEn = "Mahmoud Khalil Al-Hussary (Second Khatmah)",
            styleAr = "الختمة المرتلة الثانية بتوسط المنفصل والوقف البياني",
            styleEn = "Second Murattal Khatmah (Tawassut & Clear Pauses)",
            serverBaseUrl = "https://download.quranicaudio.com/quran/husary_muallim/",
            avatarEmoji = "📻",
            everyAyahFolder = "Husary_Muallim_128kbps",
            hasPageMp3s = false
        ),
        QuranReciter(
            id = "hussary_khatmah3_qasr",
            nameAr = "محمود خليل الحصري (الختمة الثالثة - قصر المنفصل)",
            nameEn = "Mahmoud Khalil Al-Hussary (3rd Khatmah - Qasr al-Munfasil)",
            styleAr = "المصحف المرتل بقصر المنفصل (نسخة صوت القاهرة الأصلية) • 114 سورة",
            styleEn = "Sawt Al-Qahira Murattal (True Qasr al-Munfasil - 2 Harakat)",
            serverBaseUrl = "https://archive.org/download/rabieaaa2004_4679469yahoo_001/",
            avatarEmoji = "🎙️",
            everyAyahFolder = "hussary_khatmah3_qasr_stream",
            hasPageMp3s = false,
            usesSurahStreamForPages = true
        ),
        QuranReciter(
            id = "hussary_mojawwad",
            nameAr = "محمود خليل الحصري (مجود)",
            nameEn = "Mahmoud Khalil Al-Hussary (Mujawwad)",
            styleAr = "المصحف المجود التاريخي بخشوع وإتقان",
            styleEn = "Classic Mujawwad Recitation",
            serverBaseUrl = "https://cdn.mp3quran.net/audio/mahmoud-husary/r2/",
            avatarEmoji = "✨",
            everyAyahFolder = "Husary_128kbps_Mujawwad",
            hasPageMp3s = true
        ),
        QuranReciter(
            id = "minshawi",
            nameAr = "محمد صديق المنشاوي (مرتل)",
            nameEn = "Mohamed Siddiq Al-Minshawi (Murattal)",
            styleAr = "الصوت الباكي الخاشع - المصحف المرتل",
            styleEn = "Reverent & Emotional Murattal",
            serverBaseUrl = "https://cdn.mp3quran.net/audio/muhammad-minshawi/r1/",
            avatarEmoji = "🕊️",
            everyAyahFolder = "Minshawy_Murattal_128kbps",
            hasPageMp3s = true
        ),
        QuranReciter(
            id = "minshawi_mojawwad",
            nameAr = "محمد صديق المنشاوي (مجود)",
            nameEn = "Mohamed Siddiq Al-Minshawi (Mujawwad)",
            styleAr = "المصحف المجود الخاشع بصوت المنشاوي",
            styleEn = "Soulful Mujawwad Recitation",
            serverBaseUrl = "https://cdn.mp3quran.net/audio/muhammad-minshawi/r2/",
            avatarEmoji = "💎",
            everyAyahFolder = "Minshawy_Mujawwad_192kbps",
            hasPageMp3s = true
        ),
        QuranReciter(
            id = "banna_mojawwad",
            nameAr = "محمود علي البنا (مجود)",
            nameEn = "Mahmoud Ali Al-Banna (Mujawwad)",
            styleAr = "المصحف المجود العذب الأصيل",
            styleEn = "Authentic Egyptian Mujawwad",
            serverBaseUrl = "https://cdn.mp3quran.net/audio/mahmoud-banna/r2/",
            avatarEmoji = "🌟",
            everyAyahFolder = "banna_mojawwad_timed",
            hasPageMp3s = false,
            mp3QuranTimingReadId = 122
        ),
        QuranReciter(
            id = "banna_murattal",
            nameAr = "محمود علي البنا (مرتل)",
            nameEn = "Mahmoud Ali Al-Banna (Murattal)",
            styleAr = "المصحف المرتل الهادئ",
            styleEn = "Serene Murattal Recitation",
            serverBaseUrl = "https://cdn.mp3quran.net/audio/mahmoud-banna/r1/",
            avatarEmoji = "🌿",
            everyAyahFolder = "mahmoud_ali_al_banna_32kbps",
            hasPageMp3s = true
        ),
        QuranReciter(
            id = "mustafa_ismail_mojawwad",
            nameAr = "مصطفى إسماعيل (مجود)",
            nameEn = "Mustafa Ismail (Mujawwad)",
            styleAr = "المصحف المجود التاريخي لعميد دولة التلاوة",
            styleEn = "Historic Mujawwad Masterpiece",
            serverBaseUrl = "https://cdn.mp3quran.net/audio/mustafa-ismail/r2/",
            avatarEmoji = "👑",
            everyAyahFolder = "mustafa_ismail_mojawwad_timed",
            hasPageMp3s = false,
            mp3QuranTimingReadId = 288
        ),
        QuranReciter(
            id = "mustafa_ismail_murattal",
            nameAr = "مصطفى إسماعيل (مرتل)",
            nameEn = "Mustafa Ismail (Murattal)",
            styleAr = "المصحف المرتل الكامل بصوت الشيخ مصطفى إسماعيل",
            styleEn = "Complete Murattal Recitation",
            serverBaseUrl = "https://cdn.mp3quran.net/audio/mustafa-ismail/r1/",
            avatarEmoji = "🕌",
            everyAyahFolder = "Mustafa_Ismail_48kbps",
            hasPageMp3s = true
        ),
        QuranReciter(
            id = "maher",
            nameAr = "ماهر المعيقلي",
            nameEn = "Maher Al-Muaiqly",
            styleAr = "إمام المسجد الحرام بمكة",
            styleEn = "Imam of Masjid Al-Haram",
            serverBaseUrl = "https://server12.mp3quran.net/maher/",
            avatarEmoji = "🕋",
            everyAyahFolder = "MaherAlMuaiqly128kbps",
            hasPageMp3s = true
        ),
        QuranReciter(
            id = "sudais",
            nameAr = "عبد الرحمن السديس",
            nameEn = "Abdul Rahman Al-Sudais",
            styleAr = "إمام وخطيب المسجد الحرام",
            styleEn = "Imam of Masjid Al-Haram",
            serverBaseUrl = "https://server11.mp3quran.net/sds/",
            avatarEmoji = "🕋",
            everyAyahFolder = "Abdurrahmaan_As-Sudais_192kbps",
            hasPageMp3s = true
        ),
        QuranReciter(
            id = "ghamdi",
            nameAr = "سعد الغامدي",
            nameEn = "Saad Al-Ghamdi",
            styleAr = "تلاوة عذبة هادئة ومؤثرة",
            styleEn = "Melodious & Serene",
            serverBaseUrl = "https://server7.mp3quran.net/s_gmd/",
            avatarEmoji = "🌿",
            everyAyahFolder = "Ghamadi_40kbps",
            hasPageMp3s = true
        ),
        QuranReciter(
            id = "dosari",
            nameAr = "ياسر الدوسري",
            nameEn = "Yasser Al-Dosari",
            styleAr = "إمام الحرم المكي الشريف",
            styleEn = "Imam of Masjid Al-Haram",
            serverBaseUrl = "https://server11.mp3quran.net/yasser/",
            avatarEmoji = "🌙",
            everyAyahFolder = "Yasser_Ad-Dussary_128kbps",
            hasPageMp3s = false
        ),
        QuranReciter(
            id = "qatami",
            nameAr = "ناصر القطامي",
            nameEn = "Nasser Al-Qatami",
            styleAr = "تلاوة خاشعة مميزة",
            styleEn = "Deep Reverence",
            serverBaseUrl = "https://server6.mp3quran.net/qtm/",
            avatarEmoji = "⭐",
            everyAyahFolder = "Nasser_Alqatami_128kbps",
            hasPageMp3s = false
        ),
        QuranReciter(
            id = "ajmi",
            nameAr = "أحمد بن علي العجمي",
            nameEn = "Ahmed Al-Ajmi",
            styleAr = "تلاوة قوية ومؤثرة",
            styleEn = "Powerful & Moving",
            serverBaseUrl = "https://server10.mp3quran.net/ajm/",
            avatarEmoji = "💎",
            everyAyahFolder = "ahmed_ibn_ali_al_ajamy_128kbps",
            hasPageMp3s = false
        ),
        QuranReciter(
            id = "abbad",
            nameAr = "فارس عباد",
            nameEn = "Fares Abbad",
            styleAr = "صوت شجي يبعث السكينة",
            styleEn = "Heartfelt Recitation",
            serverBaseUrl = "https://server8.mp3quran.net/frs_a/",
            avatarEmoji = "🌟",
            everyAyahFolder = "Fares_Abbad_64kbps",
            hasPageMp3s = false
        ),
        QuranReciter(
            id = "shuraim",
            nameAr = "سعود الشريم",
            nameEn = "Saud Al-Shuraim",
            styleAr = "إمام الحرم المكي الشريف",
            styleEn = "Former Imam of Haram",
            serverBaseUrl = "https://server7.mp3quran.net/shur/",
            avatarEmoji = "🕋",
            everyAyahFolder = "Saood_ash-Shuraym_128kbps",
            hasPageMp3s = true
        ),
        QuranReciter(
            id = "shatri",
            nameAr = "أبو بكر الشاطري",
            nameEn = "Abu Bakr Al-Shatri",
            styleAr = "تلاوة عذبة حانية",
            styleEn = "Gentle & Touching",
            serverBaseUrl = "https://server11.mp3quran.net/shatri/",
            avatarEmoji = "🕊️",
            everyAyahFolder = "Abu_Bakr_Ash-Shaatree_128kbps",
            hasPageMp3s = true
        ),
        QuranReciter(
            id = "jaber",
            nameAr = "علي عبد الله جابر",
            nameEn = "Ali Jaber",
            styleAr = "إمام الحرم المكي التاريخي",
            styleEn = "Historic Imam of Haram",
            serverBaseUrl = "https://server11.mp3quran.net/a_jbr/",
            avatarEmoji = "🕌",
            everyAyahFolder = "Ali_Jaber_64kbps",
            hasPageMp3s = false
        ),
        QuranReciter(
            id = "hudhaify",
            nameAr = "علي بن عبد الرحمن الحذيفي",
            nameEn = "Ali Al-Hudhaify",
            styleAr = "إمام المسجد النبوي الشريف",
            styleEn = "Imam of Masjid An-Nabawi",
            serverBaseUrl = "https://server9.mp3quran.net/hthfi/",
            avatarEmoji = "🕌",
            everyAyahFolder = "Hudhaify_128kbps",
            hasPageMp3s = true
        ),
        QuranReciter(
            id = "ayyoub",
            nameAr = "محمد أيوب",
            nameEn = "Muhammad Ayyub",
            styleAr = "التلاوة الحجازية النبوية الخاشعة",
            styleEn = "Madinah Reverent Recitation",
            serverBaseUrl = "https://server8.mp3quran.net/ayyub/",
            avatarEmoji = "🌿",
            everyAyahFolder = "Muhammad_Ayyoub_128kbps",
            hasPageMp3s = true
        )
    )

    private fun normalizeReciterId(reciterIdOrFolder: String): String = when (reciterIdOrFolder) {
        "hussary" -> "hussary_radio_khatmah"
        "hussary_khatmah3" -> "hussary_khatmah3_qasr"
        else -> reciterIdOrFolder
    }

    fun getReciter(reciterIdOrFolder: String): QuranReciter {
        val normalizedId = normalizeReciterId(reciterIdOrFolder)
        return RECITERS.find { it.id == normalizedId || it.everyAyahFolder == normalizedId }
            ?: RECITERS.first()
    }

    fun getEveryAyahFolder(reciterIdOrFolder: String): String {
        val normalizedId = normalizeReciterId(reciterIdOrFolder)
        val reciter = RECITERS.find { it.id == normalizedId || it.everyAyahFolder == normalizedId }
        return reciter?.everyAyahFolder ?: if (reciterIdOrFolder.contains("_")) reciterIdOrFolder else "Alafasy_128kbps"
    }

    fun hasNativePageMp3s(reciterIdOrFolder: String): Boolean {
        val normalizedId = normalizeReciterId(reciterIdOrFolder)
        val reciter = RECITERS.find { it.id == normalizedId || it.everyAyahFolder == normalizedId }
        return reciter?.hasPageMp3s ?: true
    }
}

// 99 Names of Allah with Deep Meanings & Supplications
data class AsmaAllahItem(
    val id: Int,
    val nameAr: String,
    val nameEn: String,
    val meaningAr: String,
    val meaningEn: String,
    val explanationAr: String,
    val explanationEn: String,
    val quranRefAr: String,
    val duaAr: String
)

// Daily Worship Tracking Entry
data class DailyWorshipRecord(
    val dateKey: String, // YYYY-MM-DD
    val fajrDone: Boolean = false,
    val fajrInMosque: Boolean = false,
    val dhuhrDone: Boolean = false,
    val dhuhrInMosque: Boolean = false,
    val asrDone: Boolean = false,
    val asrInMosque: Boolean = false,
    val maghribDone: Boolean = false,
    val maghribInMosque: Boolean = false,
    val ishaDone: Boolean = false,
    val ishaInMosque: Boolean = false,
    val sunanDone: Boolean = false,
    val duhaDone: Boolean = false,
    val qiyamDone: Boolean = false,
    val morningAzkarDone: Boolean = false,
    val eveningAzkarDone: Boolean = false,
    val quranWirdDone: Boolean = false,
    val fastingDone: Boolean = false
) {
    fun calculateScore(): Int {
        var total = 0
        if (fajrDone) total += 13
        if (dhuhrDone) total += 13
        if (asrDone) total += 13
        if (maghribDone) total += 13
        if (ishaDone) total += 13
        if (sunanDone) total += 6
        if (duhaDone) total += 5
        if (qiyamDone) total += 6
        if (morningAzkarDone) total += 6
        if (eveningAzkarDone) total += 6
        if (quranWirdDone) total += 6
        if (fastingDone) total += 10
        if (fajrInMosque) total += 2
        if (dhuhrInMosque) total += 2
        if (asrInMosque) total += 2
        if (maghribInMosque) total += 2
        if (ishaInMosque) total += 2
        return total.coerceAtMost(100)
    }

    fun calculatePoints(): Int {
        var pts = 0
        if (fajrDone) pts += 25
        if (fajrInMosque) pts += 15
        if (dhuhrDone) pts += 20
        if (dhuhrInMosque) pts += 10
        if (asrDone) pts += 20
        if (asrInMosque) pts += 10
        if (maghribDone) pts += 20
        if (maghribInMosque) pts += 10
        if (ishaDone) pts += 25
        if (ishaInMosque) pts += 15
        if (sunanDone) pts += 20
        if (duhaDone) pts += 15
        if (qiyamDone) pts += 25
        if (morningAzkarDone) pts += 15
        if (eveningAzkarDone) pts += 15
        if (quranWirdDone) pts += 25
        if (fastingDone) pts += 35
        return pts
    }

    fun completedPrayersCount(): Int =
        listOf(fajrDone, dhuhrDone, asrDone, maghribDone, ishaDone).count { it }

    fun completedMosqueCount(): Int =
        listOf(
            fajrDone && fajrInMosque,
            dhuhrDone && dhuhrInMosque,
            asrDone && asrInMosque,
            maghribDone && maghribInMosque,
            ishaDone && ishaInMosque
        ).count { it }

    fun completedTotalDeedsCount(): Int =
        listOf(
            fajrDone, dhuhrDone, asrDone, maghribDone, ishaDone,
            sunanDone, duhaDone, qiyamDone,
            morningAzkarDone, eveningAzkarDone, quranWirdDone, fastingDone
        ).count { it }
}
