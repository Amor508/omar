package com.example.data

/**
 * Metadata and helpers for the Holy Quran:
 * - 30 Ajzaa (Juz) with starting Surah, Ayah, and Mushaf Medina page.
 * - 15 Sajdah (سجدة التلاوة) positions with dua and rulings.
 * - Notable Virtue Surahs (سور الفضائل والمأثورات).
 * - Complete Dua Khatm Al-Quran (دعاء ختم القرآن الكريم).
 */
data class QuranJuzInfo(
    val juzNumber: Int,
    val nameAr: String,
    val startSurahId: Int,
    val startSurahName: String,
    val startAyahNumber: Int,
    val startPage: Int
)

data class QuranSajdahInfo(
    val surahId: Int,
    val ayahNumber: Int,
    val surahNameAr: String,
    val isObligatoryWajib: Boolean = false // سنة مؤكدة
)

object QuranMetadataHelper {

    // 15 Sajdah positions in the Noble Quran
    val SAJDAH_POSITIONS = listOf(
        QuranSajdahInfo(7, 206, "الأعراف"),
        QuranSajdahInfo(13, 15, "الرعد"),
        QuranSajdahInfo(16, 50, "النحل"),
        QuranSajdahInfo(17, 109, "الإسراء"),
        QuranSajdahInfo(19, 58, "مريم"),
        QuranSajdahInfo(22, 18, "الحج"),
        QuranSajdahInfo(22, 77, "الحج"),
        QuranSajdahInfo(25, 60, "الفرقان"),
        QuranSajdahInfo(27, 26, "النمل"),
        QuranSajdahInfo(32, 15, "السجدة"),
        QuranSajdahInfo(38, 24, "ص"),
        QuranSajdahInfo(41, 38, "فصلت"),
        QuranSajdahInfo(53, 62, "النجم"),
        QuranSajdahInfo(84, 21, "الانشقاق"),
        QuranSajdahInfo(96, 19, "العلق")
    )

    fun isSajdahAyah(surahId: Int, ayahNumber: Int): Boolean {
        return SAJDAH_POSITIONS.any { it.surahId == surahId && it.ayahNumber == ayahNumber }
    }

    // 30 Ajzaa of the Quran
    val JUZ_LIST = listOf(
        QuranJuzInfo(1, "الجزء الأول (الم)", 1, "الفاتحة", 1, 1),
        QuranJuzInfo(2, "الجزء الثاني (سيقول)", 2, "البقرة", 142, 22),
        QuranJuzInfo(3, "الجزء الثالث (تلك الرسل)", 2, "البقرة", 253, 42),
        QuranJuzInfo(4, "الجزء الرابع (لن تنالوا)", 3, "آل عمران", 93, 62),
        QuranJuzInfo(5, "الجزء الخامس (والمحصنات)", 4, "النساء", 24, 82),
        QuranJuzInfo(6, "الجزء السادس (لا يحب الله)", 4, "النساء", 148, 102),
        QuranJuzInfo(7, "الجزء السابع (وإذا سمعوا)", 5, "المائدة", 82, 121),
        QuranJuzInfo(8, "الجزء الثامن (ولو أننا)", 6, "الأنعام", 111, 142),
        QuranJuzInfo(9, "الجزء التاسع (قال الملأ)", 7, "الأعراف", 88, 162),
        QuranJuzInfo(10, "الجزء العاشر (واعلموا)", 8, "الأنفال", 41, 182),
        QuranJuzInfo(11, "الجزء الحادي عشر (يعتذرون)", 9, "التوبة", 93, 201),
        QuranJuzInfo(12, "الجزء الثاني عشر (وما من دابة)", 11, "هود", 6, 222),
        QuranJuzInfo(13, "الجزء الثالث عشر (وما أبرئ)", 12, "يوسف", 53, 242),
        QuranJuzInfo(14, "الجزء الرابع عشر (ربما)", 15, "الحجر", 1, 262),
        QuranJuzInfo(15, "الجزء الخامس عشر (سبحان)", 17, "الإسراء", 1, 282),
        QuranJuzInfo(16, "الجزء السادس عشر (قال ألم)", 18, "الكهف", 75, 302),
        QuranJuzInfo(17, "الجزء السابع عشر (اقترب)", 21, "الأنبياء", 1, 322),
        QuranJuzInfo(18, "الجزء الثامن عشر (قد أفلح)", 23, "المؤمنون", 1, 342),
        QuranJuzInfo(19, "الجزء التاسع عشر (وقال الذين)", 25, "الفرقان", 21, 362),
        QuranJuzInfo(20, "الجزء العشرون (فما كان)", 27, "النمل", 56, 382),
        QuranJuzInfo(21, "الجزء الحادي والعشرون (اتل ما أوحي)", 29, "العنكبوت", 46, 402),
        QuranJuzInfo(22, "الجزء الثاني والعشرون (ومن يقنت)", 33, "الأحزاب", 31, 422),
        QuranJuzInfo(23, "الجزء الثالث والعشرون (وما أنزلنا)", 36, "يس", 28, 442),
        QuranJuzInfo(24, "الجزء الرابع والعشرون (فمن أظلم)", 39, "الزمر", 32, 462),
        QuranJuzInfo(25, "الجزء الخامس والعشرون (إليه يرد)", 41, "فصلت", 47, 482),
        QuranJuzInfo(26, "الجزء السادس والعشرون (حم)", 46, "الأحقاف", 1, 502),
        QuranJuzInfo(27, "الجزء السابع والعشرون (قال فما خطبكم)", 51, "الذاريات", 31, 522),
        QuranJuzInfo(28, "الجزء الثامن والعشرون (قد سمع)", 58, "المجادلة", 1, 542),
        QuranJuzInfo(29, "الجزء التاسع والعشرون (تبارك)", 67, "الملك", 1, 562),
        QuranJuzInfo(30, "الجزء الثلاثون (عمّ يتساءلون)", 78, "النبأ", 1, 582)
    )

    // IDs of selected Surahs with established virtues in Sunnah
    val VIRTUE_SURAHS_IDS = setOf(
        1,   // الفاتحة
        2,   // البقرة
        3,   // آل عمران
        18,  // الكهف
        32,  // السجدة
        36,  // يس
        44,  // الدخان
        55,  // الرحمن
        56,  // الواقعة
        67,  // الملك
        71,  // نوح
        78,  // النبأ
        87,  // الأعلى
        112, // الإخلاص
        113, // الفلق
        114  // الناس
    )

    // IDs of the 28 Medinan Surahs
    val MEDINAN_SURAHS_IDS = setOf(
        2, 3, 4, 5, 8, 9, 13, 22, 24, 33, 47, 48, 49,
        57, 58, 59, 60, 61, 62, 63, 64, 65, 66, 76, 98, 110
    )

    fun isMedinan(surahId: Int): Boolean = MEDINAN_SURAHS_IDS.contains(surahId)

    fun getJuzForSurah(surahId: Int): Int {
        for (i in JUZ_LIST.indices.reversed()) {
            if (surahId >= JUZ_LIST[i].startSurahId) {
                return JUZ_LIST[i].juzNumber
            }
        }
        return 1
    }

    // Dua Khatm Al-Quran in Authentic Calligraphic Text
    val DUA_KHATM_QURAN_TEXT = """
اللَّهُمَّ ارْحَمْنِي بِالْقُرْآنِ، وَاجْعَلْهُ لِي إِمَامًا وَنُورًا وَهُدًى وَرَحْمَةً.

اللَّهُمَّ ذَكِّرْنِي مِنْهُ مَا نَسِيتُ، وَعَلِّمْنِي مِنْهُ مَا جَهِلْتُ، وَارْزُقْنِي تِلَاوَتَهُ آنَاءَ اللَّيْلِ وَأَطْرَافَ النَّهَارِ، وَاجْعَلْهُ لِي حُجَّةً يَا رَبَّ الْعَالَمِينَ.

اللَّهُمَّ أَصْلِحْ لِي دِينِي الَّذِي هُوَ عِصْمَةُ أَمْرِي، وَأَصْلِحْ لِي دُنْيَايَ الَّتِي فِيهَا مَعَاشِي، وَأَصْلِحْ لِي آخِرَتِي الَّتِي فِيهَا مَعَادِي، وَاجْعَلِ الْحَيَاةَ زِيَادَةً لِي فِي كُلِّ خَيْرٍ، وَاجْعَلِ الْمَوْتَ رَاحَةً لِي مِنْ كُلِّ شَرٍّ.

اللَّهُمَّ اجْعَلْ خَيْرَ عُمْرِي آخِرَهُ، وَخَيْرَ عَمَلِي خَوَاتِمَهُ، وَخَيْرَ أَيَّامِي يَوْمَ أَلْقَاكَ فِيهِ.

اللَّهُمَّ إِنِّي أَسْأَلُكَ عِيشَةً هَنِيَّةً، وَمِيتَةً سَوِيَّةً، وَمَرَدًّا غَيْرَ مُخْزٍ وَلَا فَاضِحٍ.

اللَّهُمَّ إِنِّي أَسْأَلُكَ خَيْرَ الْمَسْأَلَةِ، وَخَيْرَ الدُّعَاءِ، وَخَيْرَ النَّجَاحِ، وَخَيْرَ الْعِلْمِ، وَخَيْرَ الْعَمَلِ، وَخَيْرَ الثَّوَابِ، وَخَيْرَ الْحَيَاةِ، وَخَيْرَ الْمَمَاتِ، وَثَبِّتْنِي وَثَقِّلْ مَوَازِينِي، وَحَقِّقْ إِيمَانِي، وَارْفَعْ دَرَجَتِي، وَتَقَبَّلْ صَلَاتِي، وَاغْفِرْ خَطِيئَاتِي، وَأَسْأَلُكَ الْعُلَا مِنَ الْجَنَّةِ.

اللَّهُمَّ لَا تَدَعْ لَنَا ذَنْبًا إِلَّا غَفَرْتَهُ، وَلَا هَمًّا إِلَّا فَرَّجْتَهُ، وَلَا دَيْنًا إِلَّا قَضَيْتَهُ، وَلَا حَاجَةً مِنْ حَوَائِجِ الدُّنْيَا وَالْآخِرَةِ هِيَ لَكَ رِضًا وَلَنَا فِيهَا صَلَاحٌ إِلَّا قَضَيْتَهَا يَا أَرْحَمَ الرَّاحِمِينَ.

رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ.

وَصَلَّى اللَّهُ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ وَسَلَّمَ تَسْلِيمًا كَثِيرًا.
    """.trimIndent()
}
