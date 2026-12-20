package com.example.ui.screens

// Existing Selected Offline Surahs Model
data class QuranSurah(
    val id: Int,
    val nameAr: String,
    val nameEn: String,
    val typeAr: String,
    val typeEn: String,
    val verses: List<String>,
    val versesCount: Int = verses.size
)

object QuranDatabase {
    val SURAHS by lazy { listOf(
        QuranSurah(
            id = 1,
            nameAr = "سورة الفاتحة",
            nameEn = "Al-Fatiha",
            typeAr = "مكية",
            typeEn = "Meccan",
            verses = listOf(
                "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                "الرَّحْمَٰنِ الرَّحِيمِ",
                "مَالِكِ يَوْمِ الدِّينِ",
                "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
                "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
                "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ"
            )
        ),
        QuranSurah(
            id = 36,
            nameAr = "سورة يس",
            nameEn = "Yaseen",
            typeAr = "مكية",
            typeEn = "Meccan",
            verses = listOf(
                "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                "يس",
                "وَالْقُرْآنِ الْحَكِيمِ",
                "إِنَّكَ لَمِنَ الْمُرْسَلِينَ",
                "عَلَىٰ صِرَاطٍ مُسْتَقِيمٍ",
                "تَنْزِيلَ الْعَزِيزِ الرَّحِيمِ",
                "لِتُنْذِرَ قَوْمًا مَا أُنْذِرَ آبَاؤُهُمْ فَهُمْ غَافِلُونَ",
                "لَقَدْ حَقَّ الْقَوْلُ عَلَىٰ أَكْثَرِهِمْ فَهُمْ لَا يُؤْمِنُونَ",
                "إِنَّا جَعَلْنَا فِي أَعْنَاقِهِمْ أَغْلَالًا فَهِيَ إِلَى الْأَذْقَانِ فَهُمْ مُقْمَحُونَ",
                "وَجَعَلْنَا مِنْ بَيْنِ أَيْدِيهِمْ سَدًّا وَمِنْ خَلْفِهِمْ سَدًّا فَأَغْشَيْنَاهُمْ فَهُمْ لَا يُبْصِرُونَ",
                "وَسَوَاءٌ عَلَيْهِمْ أَأَنْذَرْتَهُمْ أَمْ لَمْ تُنْذِرْهُمْ لَا يُؤْمِنُونَ"
            )
        ),
        QuranSurah(
            id = 67,
            nameAr = "سورة الملك",
            nameEn = "Al-Mulk",
            typeAr = "مكية",
            typeEn = "Meccan",
            verses = listOf(
                "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
                "الَّذِي خَلَقَ الْمَوْتَ وَالْحَيَاةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا ۚ وَهُوَ الْعَزِيزُ الْغَفُورُ",
                "الَّذِي خَلَقَ سَبْعَ سَمَاوَاتٍ طِبَاقًا ۖ مَا تَرَىٰ فِي خَلْقِ الرَّحْمَٰنِ مِنْ تَفَاوُتٍ ۖ فَارْجِعِ الْبَصَرَ هَلْ تَرَىٰ مِنْ فُطُورٍ",
                "ثُمَّ ارْجِعِ الْبَصَرَ كَرَّتَيْنِ يَنْقَلِبْ إِلَيْكَ الْبَصَرُ خَاسِئًا وَهُوَ حَسِيرٌ",
                "وَلَقَدْ زَيَّنَّا السَّمَاءَ الدُّنْيَا بِمَصَابِيحَ وَجَعَلْنَاهَا رُجُومًا لِلشَّيَاطِينِ ۖ وَأَعْتَدْنَا لَهُمْ عَذَابَ السَّعِيرِ",
                "وَلِلَّذِينَ كَفَرُوا بِرَبِّهِمْ عَذَابُ جَهَنَّمَ ۖ وَبِئْسَ الْمَصِيرُ"
            )
        ),
        QuranSurah(
            id = 112,
            nameAr = "سورة الإخلاص",
            nameEn = "Al-Ikhlas",
            typeAr = "مكية",
            typeEn = "Meccan",
            verses = listOf(
                "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                "قُلْ هُوَ اللَّهُ أَحَدٌ",
                "اللَّهُ الصَّمَدُ",
                "لَمْ يَلِدْ وَلَمْ يُولَدْ",
                "وَلَمْ يَكُنْ لَهُ كُفُوًا أَحَدٌ"
            )
        ),
        QuranSurah(
            id = 113,
            nameAr = "سورة الفلق",
            nameEn = "Al-Falaq",
            typeAr = "مكية",
            typeEn = "Meccan",
            verses = listOf(
                "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ",
                "مِنْ شَرِّ مَا خَلَقَ",
                "وَمِنْ شَرِّ غَاسِقٍ إِذَا وَقَبَ",
                "وَمِنْ شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ",
                "وَمِنْ شَرِّ حَاسِدٍ إِذَا حَسَدَ"
            )
        ),
        QuranSurah(
            id = 114,
            nameAr = "سورة الناس",
            nameEn = "An-Nas",
            typeAr = "مكية",
            typeEn = "Meccan",
            verses = listOf(
                "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                "قُلْ أَعُوذُ بِرَبِّ النَّاسِ",
                "مَلِكِ النَّاسِ",
                "إِلَٰهِ النَّاسِ",
                "مِنْ شَرِّ الْوَسْوَاسِ الْخَنَّاسِ",
                "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ",
                "مِنَ الْجِنَّةِ وَالنَّاسِ"
            )
        )
    ) }
}

// 114 Surahs with start pages in printed Mushaf Medina
data class MushafSurahIndex(
    val id: Int,
    val nameAr: String,
    val nameEn: String,
    val page: Int
)

object MushafDatabase {
    val SURAHS by lazy { listOf(
        MushafSurahIndex(1, "الفاتحة", "Al-Fatihah", 1),
        MushafSurahIndex(2, "البقرة", "Al-Baqarah", 2),
        MushafSurahIndex(3, "آل عمران", "Ali 'Imran", 50),
        MushafSurahIndex(4, "النساء", "An-Nisa", 77),
        MushafSurahIndex(5, "المائدة", "Al-Ma'idah", 106),
        MushafSurahIndex(6, "الأنعام", "Al-An'am", 128),
        MushafSurahIndex(7, "الأعراف", "Al-A'raf", 151),
        MushafSurahIndex(8, "الأنفال", "Al-Anfal", 177),
        MushafSurahIndex(9, "التوبة", "At-Tawbah", 187),
        MushafSurahIndex(10, "يونس", "Yunus", 208),
        MushafSurahIndex(11, "هود", "Hud", 221),
        MushafSurahIndex(12, "يوسف", "Yusuf", 235),
        MushafSurahIndex(13, "الرعد", "Ar-Ra'd", 249),
        MushafSurahIndex(14, "إبراهيم", "Ibrahim", 255),
        MushafSurahIndex(15, "الحجر", "Al-Hijr", 262),
        MushafSurahIndex(16, "النحل", "An-Nahl", 267),
        MushafSurahIndex(17, "الإسراء", "Al-Isra", 282),
        MushafSurahIndex(18, "الكهف", "Al-Kahf", 293),
        MushafSurahIndex(19, "مريم", "Maryam", 305),
        MushafSurahIndex(20, "طه", "Ta-Ha", 312),
        MushafSurahIndex(21, "الأنبياء", "Al-Anbiya", 322),
        MushafSurahIndex(22, "الحج", "Al-Hajj", 332),
        MushafSurahIndex(23, "المؤمنون", "Al-Mu'minun", 342),
        MushafSurahIndex(24, "النور", "An-Nur", 350),
        MushafSurahIndex(25, "الفرقان", "Al-Furqan", 359),
        MushafSurahIndex(26, "الشعراء", "Ash-Shu'ara", 367),
        MushafSurahIndex(27, "النمل", "An-Naml", 377),
        MushafSurahIndex(28, "القصص", "Al-Qasas", 385),
        MushafSurahIndex(29, "العنكبوت", "Al-'Ankabut", 396),
        MushafSurahIndex(30, "الروم", "Ar-Rum", 404),
        MushafSurahIndex(31, "لقمان", "Luqman", 411),
        MushafSurahIndex(32, "السجدة", "As-Sajdah", 415),
        MushafSurahIndex(33, "الأحزاب", "Al-Ahzab", 418),
        MushafSurahIndex(34, "سبأ", "Saba", 428),
        MushafSurahIndex(35, "فاطر", "Fatir", 434),
        MushafSurahIndex(36, "يس", "Ya-Sin", 440),
        MushafSurahIndex(37, "الصافات", "As-Saffat", 446),
        MushafSurahIndex(38, "ص", "Sad", 453),
        MushafSurahIndex(39, "الزمر", "Az-Zumar", 458),
        MushafSurahIndex(40, "غافر", "Ghafir", 467),
        MushafSurahIndex(41, "فصلت", "Fussilat", 477),
        MushafSurahIndex(42, "الشورى", "Ash-Shura", 483),
        MushafSurahIndex(43, "الزخرف", "Az-Zukhruf", 489),
        MushafSurahIndex(44, "الدخان", "Ad-Dukhan", 496),
        MushafSurahIndex(45, "الجاثية", "Al-Jathiyah", 499),
        MushafSurahIndex(46, "الأحقاف", "Al-Ahqaf", 502),
        MushafSurahIndex(47, "محمد", "Muhammad", 507),
        MushafSurahIndex(48, "الفتح", "Al-Fath", 511),
        MushafSurahIndex(49, "الحجرات", "Al-Hujurat", 515),
        MushafSurahIndex(50, "ق", "Qaf", 518),
        MushafSurahIndex(51, "الذاريات", "Adh-Dhariyat", 520),
        MushafSurahIndex(52, "الطور", "At-Tur", 523),
        MushafSurahIndex(53, "النجم", "An-Najm", 526),
        MushafSurahIndex(54, "القمر", "Al-Qamar", 528),
        MushafSurahIndex(55, "الرحمن", "Ar-Rahman", 531),
        MushafSurahIndex(56, "الواقعة", "Al-Waqi'ah", 534),
        MushafSurahIndex(57, "الحديد", "Al-Hadid", 537),
        MushafSurahIndex(58, "المجادلة", "Al-Mujadilah", 542),
        MushafSurahIndex(59, "الحشر", "Al-Hashr", 545),
        MushafSurahIndex(60, "الممتحنة", "Al-Mumtahanah", 549),
        MushafSurahIndex(61, "الصف", "As-Saff", 551),
        MushafSurahIndex(62, "الجمعة", "Al-Jumu'ah", 553),
        MushafSurahIndex(63, "المنافقون", "Al-Munafiqun", 554),
        MushafSurahIndex(64, "التغابن", "At-Taghabun", 556),
        MushafSurahIndex(65, "الطلاق", "At-Talaq", 558),
        MushafSurahIndex(66, "التحريم", "At-Tahrim", 560),
        MushafSurahIndex(67, "الملك", "Al-Mulk", 562),
        MushafSurahIndex(68, "القلم", "Al-Qalam", 564),
        MushafSurahIndex(69, "الحاقّة", "Al-Haqqah", 566),
        MushafSurahIndex(70, "المعارج", "Al-Ma'arij", 568),
        MushafSurahIndex(71, "نوح", "Nuh", 570),
        MushafSurahIndex(72, "الجن", "Al-Jinn", 572),
        MushafSurahIndex(73, "المزمل", "Al-Muzzammil", 574),
        MushafSurahIndex(74, "المدثر", "Al-Muddaththir", 575),
        MushafSurahIndex(75, "القيامة", "Al-Qiyamah", 577),
        MushafSurahIndex(76, "الإنسان", "Al-Insan", 578),
        MushafSurahIndex(77, "المرسلات", "Al-Mursalat", 580),
        MushafSurahIndex(78, "النبأ", "An-Naba", 582),
        MushafSurahIndex(79, "النازعات", "An-Nazi'at", 583),
        MushafSurahIndex(80, "عبس", "Abasa", 585),
        MushafSurahIndex(81, "التكوير", "At-Takwir", 586),
        MushafSurahIndex(82, "الانفطار", "Al-Infitar", 587),
        MushafSurahIndex(83, "المطففين", "Al-Mutaffifin", 587),
        MushafSurahIndex(84, "الانشقاق", "Al-Inshiqaq", 589),
        MushafSurahIndex(85, "البروج", "Al-Buruj", 590),
        MushafSurahIndex(86, "الطارق", "At-Tariq", 591),
        MushafSurahIndex(87, "الأعلى", "Al-A'la", 591),
        MushafSurahIndex(88, "الغاشية", "Al-Ghashiyah", 592),
        MushafSurahIndex(89, "الفجر", "Al-Fajr", 593),
        MushafSurahIndex(90, "البلد", "Al-Balad", 594),
        MushafSurahIndex(91, "الشمس", "Ash-Shams", 595),
        MushafSurahIndex(92, "الليل", "Al-Layl", 595),
        MushafSurahIndex(93, "الضحى", "Ad-Duha", 596),
        MushafSurahIndex(94, "الشرح", "Ash-Sharh", 596),
        MushafSurahIndex(95, "التين", "At-Tin", 597),
        MushafSurahIndex(96, "العلق", "Al-'Alaq", 597),
        MushafSurahIndex(97, "القدر", "Al-Qadr", 598),
        MushafSurahIndex(98, "البينة", "Al-Bayyinah", 598),
        MushafSurahIndex(99, "الزلزلة", "Az-Zalzalah", 599),
        MushafSurahIndex(100, "العاديات", "Al-'Adiyat", 599),
        MushafSurahIndex(101, "القارعة", "Al-Qari'ah", 600),
        MushafSurahIndex(102, "التكاثر", "At-Takathur", 600),
        MushafSurahIndex(103, "العصر", "Al-'Asr", 601),
        MushafSurahIndex(104, "الهمزة", "Al-Humazah", 601),
        MushafSurahIndex(105, "الفيل", "Al-Fil", 601),
        MushafSurahIndex(106, "قريش", "Quraysh", 602),
        MushafSurahIndex(107, "الماعون", "Al-Ma'un", 602),
        MushafSurahIndex(108, "الكوثر", "Al-Kawthar", 602),
        MushafSurahIndex(109, "الكافرون", "Al-Kafirun", 603),
        MushafSurahIndex(110, "النصر", "An-Nasr", 603),
        MushafSurahIndex(111, "المسد", "Al-Masad", 603),
        MushafSurahIndex(112, "الإخلاص", "Al-Ikhlas", 604),
        MushafSurahIndex(113, "الفلق", "Al-Falaq", 604),
        MushafSurahIndex(114, "الناس", "An-Nas", 604)
    ) }

    private val SURAH_AYAH_COUNTS = intArrayOf(
        7, 286, 200, 176, 120, 165, 206, 75, 129, 109,
        123, 111, 43, 52, 99, 128, 111, 110, 98, 135,
        112, 78, 118, 64, 77, 227, 93, 88, 69, 60,
        34, 30, 73, 54, 45, 83, 182, 88, 75, 85,
        54, 53, 89, 59, 37, 35, 38, 29, 18, 45,
        60, 49, 62, 55, 78, 96, 29, 22, 24, 13,
        14, 11, 11, 18, 12, 12, 30, 52, 52, 44,
        28, 28, 20, 56, 40, 31, 50, 40, 46, 42,
        29, 19, 36, 25, 22, 17, 19, 26, 30, 20,
        15, 21, 11, 8, 8, 19, 5, 8, 8, 11,
        11, 8, 3, 9, 5, 4, 7, 3, 6, 3,
        5, 4, 5, 6
    )

    fun getSurahTotalAyahs(surahId: Int): Int {
        return if (surahId in 1..114) SURAH_AYAH_COUNTS[surahId - 1] else 7
    }

    fun getSurahPageRange(surahId: Int): Pair<Int, Int> {
        val surah = SURAHS.find { it.id == surahId } ?: return Pair(1, 1)
        val nextSurah = SURAHS.find { it.id == surahId + 1 }
        val endPage = if (nextSurah != null) (nextSurah.page - 1).coerceAtLeast(surah.page) else 604
        return Pair(surah.page, endPage)
    }
}

data class MushafJuzItem(
    val partNumber: Int,
    val partNameAr: String,
    val partNameEn: String,
    val page: Int
)

object MushafJuzData {
    val PARTS = listOf(
        MushafJuzItem(1, "الجزء الأول", "Juz 1", 1),
        MushafJuzItem(2, "الجزء الثاني", "Juz 2", 22),
        MushafJuzItem(3, "الجزء الثالث", "Juz 3", 42),
        MushafJuzItem(4, "الجزء الرابع", "Juz 4", 62),
        MushafJuzItem(5, "الجزء الخامس", "Juz 5", 82),
        MushafJuzItem(6, "الجزء السادس", "Juz 6", 102),
        MushafJuzItem(7, "الجزء السابع", "Juz 7", 122),
        MushafJuzItem(8, "الجزء الثامن", "Juz 8", 142),
        MushafJuzItem(9, "الجزء التاسع", "Juz 9", 162),
        MushafJuzItem(10, "الجزء العاشر", "Juz 10", 182),
        MushafJuzItem(11, "الجزء الحادي عشر", "Juz 11", 202),
        MushafJuzItem(12, "الجزء الثاني عشر", "Juz 12", 222),
        MushafJuzItem(13, "الجزء الثالث عشر", "Juz 13", 242),
        MushafJuzItem(14, "الجزء الرابع عشر", "Juz 14", 262),
        MushafJuzItem(15, "الجزء الخامس عشر", "Juz 15", 282),
        MushafJuzItem(16, "الجزء السادس عشر", "Juz 16", 302),
        MushafJuzItem(17, "الجزء السابع عشر", "Juz 17", 322),
        MushafJuzItem(18, "الجزء الثامن عشر", "Juz 18", 342),
        MushafJuzItem(19, "الجزء التاسع عشر", "Juz 19", 362),
        MushafJuzItem(20, "الجزء العشرون", "Juz 20", 382),
        MushafJuzItem(21, "الجزء الحادي والعشرون", "Juz 21", 402),
        MushafJuzItem(22, "الجزء الثاني والعشرون", "Juz 22", 422),
        MushafJuzItem(23, "الجزء الثالث والعشرون", "Juz 23", 442),
        MushafJuzItem(24, "الجزء الرابع والعشرون", "Juz 24", 462),
        MushafJuzItem(25, "الجزء الخامس والعشرون", "Juz 25", 482),
        MushafJuzItem(26, "الجزء السادس والعشرون", "Juz 26", 502),
        MushafJuzItem(27, "الجزء السابع والعشرون", "Juz 27", 522),
        MushafJuzItem(28, "الجزء الثامن والعشرون", "Juz 28", 542),
        MushafJuzItem(29, "الجزء التاسع والعشرون", "Juz 29", 562),
        MushafJuzItem(30, "الجزء الثلاثون", "Juz 30", 582)
    )
}
