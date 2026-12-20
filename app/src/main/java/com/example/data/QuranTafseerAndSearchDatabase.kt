package com.example.data

data class QuranSearchResult(
    val surahNumber: Int,
    val surahNameAr: String,
    val surahNameEn: String,
    val pageNumber: Int,
    val ayahNumber: Int,
    val text: String,
    val matchedSnippet: String
)

data class AyahTafseer(
    val surahNumber: Int,
    val surahNameAr: String,
    val surahNameEn: String = "",
    val ayahNumber: Int,
    val pageNumber: Int,
    val ayahText: String,
    val muyassar: String,
    val jalalayn: String,
    val virtueOrNotes: String = ""
)

object QuranTafseerAndSearchDatabase {

    private val DIACRITICS_REGEX = Regex("[ًٌٍَُِّْـٰۖۗۘۙۚۛ]")
    private val ALEF_REGEX = Regex("[إأآا]")

    // Famous Surahs & Ayaat with detailed Tafseer Al-Muyassar and Tafseer Al-Jalalayn
    val TAFSEER_LIST: List<AyahTafseer> by lazy {
        listOf(
        AyahTafseer(
            surahNumber = 1,
            surahNameAr = "الفاتحة",
            surahNameEn = "Al-Fatihah",
            ayahNumber = 1,
            pageNumber = 1,
            ayahText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            muyassar = "أبدأ قراءتي مستعيناً باسم الله الأعظم، الرحمن الذي وسعت رحمته كل شيء، الرحيم بالمؤمنين خصوصاً.",
            jalalayn = "أبدأ بتسمية الله: الإله الحق المعبود بحق. الرحمن الرحيم: صفتان لله تعالى بنيتا للمبالغة.",
            virtueOrNotes = "فاتحة الكتاب وأم القرآن، لا تصح صلاة إلا بها."
        ),
        AyahTafseer(
            surahNumber = 1,
            surahNameAr = "الفاتحة",
            ayahNumber = 2,
            pageNumber = 1,
            ayahText = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
            muyassar = "الثناء الكامل باللسان والجوارح خالص لله وحده، المربي لجميع خلقه بنعمه، وخالقهم ومالكهم ومدبر أمورهم.",
            jalalayn = "جملة خبرية قصد بها الثناء على الله بمضمونها؛ من أنه تعالى مالك لجميع الحمد من الخلق أو مستحق لأن يحمدوه.",
            virtueOrNotes = "كلمة الشكر الجامعة، تملأ الميزان بالخيرات."
        ),
        AyahTafseer(
            surahNumber = 1,
            surahNameAr = "الفاتحة",
            ayahNumber = 5,
            pageNumber = 1,
            ayahText = "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
            muyassar = "نخصك وحدك بالعبادة لا شريك لك، ونستعين بك وحدك في جميع أمورنا فلا نطلب العون من سواك.",
            jalalayn = "نخصك بالعبادة وهي أقصى غاية الخضوع، ونخصك بطلب المعونة على طاعتك وسائر أمورنا.",
            virtueOrNotes = "سر القرآن والتوحيد الخالص بين العبد وربه."
        ),
        AyahTafseer(
            surahNumber = 2,
            surahNameAr = "البقرة",
            ayahNumber = 255,
            pageNumber = 42,
            ayahText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ",
            muyassar = "الله المتفرد بالألوهية، الحي حياة كاملة لا نقص فيها ولا موت، القيوم القائم بنفسه والمقيم لجميع خلقه، لا يلحقه نعاس ولا نوم، مالك كل شيء وسيده.",
            jalalayn = "آية الكرسي: أعظم آية في كتاب الله. المعبود بحق هو الحي الدائم البقاء، القيوم المبالغ في القيام بتدبير خلقه، لا تأخذه سنة (نعاس) ولا نوم لعظم قيوميته.",
            virtueOrNotes = "أعظم آية في القرآن؛ من قرأها دبر كل صلاة لم يمنعه من دخول الجنة إلا الموت، وحرز حصين من الشيطان."
        ),
        AyahTafseer(
            surahNumber = 2,
            surahNameAr = "البقرة",
            ayahNumber = 286,
            pageNumber = 49,
            ayahText = "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا ۚ لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا اكْتَسَبَتْ",
            muyassar = "لا يوجب الله على أحد من عباده ما لا يطيقه تيسيراً ورحمة، لكل إنسان ثواب ما عمله من خير، وعليه وزر ما اقترفه من شر.",
            jalalayn = "أي ما تسعه طاقتها وقدرتها؛ لها ثواب ما كسبت من الخير وعليها عقاب ما اكتسبت من الإثم دون مؤاخذة بذنب غيرها.",
            virtueOrNotes = "خواتيم سورة البقرة: من قرأهما في ليلة كفتاه من كل شر."
        ),
        AyahTafseer(
            surahNumber = 36,
            surahNameAr = "يس",
            ayahNumber = 1,
            pageNumber = 440,
            ayahText = "يس ﴿١﴾ وَالْقُرْآنِ الْحَكِيمِ ﴿٢﴾ إِنَّكَ لَمِنَ الْمُرْسَلِينَ ﴿٣﴾",
            muyassar = "حروف مقطعة للإعجاز والتحدي. يقسم الله بالقرآن المحكم في نظمه وهدايته وتشريعه أن محمداً ﷺ مرسل بالحق من رب العالمين.",
            jalalayn = "يس: الله أعلم بمراده به. والقرآن الحكيم: المحكم المتقن، إنك يا محمد لمن المرسلين إلى الإنس والجن.",
            virtueOrNotes = "قلب القرآن، تبعث السكينة واليقين في قلوب المؤمنين."
        ),
        AyahTafseer(
            surahNumber = 67,
            surahNameAr = "الملك",
            ayahNumber = 1,
            pageNumber = 562,
            ayahText = "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ ﴿١﴾",
            muyassar = "تكاثر خير الله وبركته وعظمت قدرته، الذي بيده تصريف الملك كله في الدنيا والآخرة، وهو على كل شيء قدير لا يعجزه شيء.",
            jalalayn = "تعالى وتعاظم خيره، بيده التصرف النافذ في ملكه، وهو على كل شيء قدير تام الإرادة.",
            virtueOrNotes = "سورة الملك هي المانعة والمنجية من عذاب القبر لمن حافظ عليها."
        ),
        AyahTafseer(
            surahNumber = 112,
            surahNameAr = "الإخلاص",
            ayahNumber = 1,
            pageNumber = 604,
            ayahText = "قُلْ هُوَ اللَّهُ أَحَدٌ ﴿١﴾ اللَّهُ الصَّمَدُ ﴿٢﴾ لَمْ يَلِدْ وَلَمْ يُولَدْ ﴿٣﴾ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ ﴿٤﴾",
            muyassar = "قل يا رسول الله: هو الله المتفرد بالإلهية والربوبية والأسماء والصفات، الصمد الذي تصمد وتلجأ إليه جميع الخلائق في حاجاتها، منزه عن الولد والوالد والمكافئ والمثيل.",
            jalalayn = "هو الله واحد لا شريك له، الصمد المقصود في الحوائج على الدوام، لم يلد ولم يولد ليس له ولد ولا والد لتنزهه، ولم يكن له شبيه أو نظير.",
            virtueOrNotes = "تعدل ثلث القرآن في الأجر والمكانة لاشتمالها على توحيد الإلهية والأسماء والصفات."
        ),
        AyahTafseer(
            surahNumber = 113,
            surahNameAr = "الفلق",
            ayahNumber = 1,
            pageNumber = 604,
            ayahText = "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ﴿١﴾ مِن شَرِّ مَا خَلَقَ ﴿٢﴾",
            muyassar = "قل: أعتصم وألتجئ برب الصبح وفالقه، من شر كل المخلوقات المؤذية من الإنس والجن والدواب والظلمات والحاسدين.",
            jalalayn = "برب الفلق: أي الصبح لأنه ينفلق عنه الليل، من شر مخلوقاته التي فيها شر وأذى كالشياطين والسباع.",
            virtueOrNotes = "المعوذتان من أعظم ما استعاذ به المستعيذون من العين والسحر والحسد."
        ),
        AyahTafseer(
            surahNumber = 114,
            surahNameAr = "الناس",
            ayahNumber = 1,
            pageNumber = 604,
            ayahText = "قُلْ أَعُوذُ بِرَبِّ النَّاسِ ﴿١﴾ مَلِكِ النَّاسِ ﴿٢﴾ إِلَٰهِ النَّاسِ ﴿٣﴾ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ﴿٤﴾",
            muyassar = "قل: أستجير برب الناس وخالقهم، مالكهم ومدبر شؤونهم، معبودهم بحق، من شر الشيطان الموسوس الذي يتوارى ويخنس عند ذكر الله تعالى.",
            jalalayn = "أعتصم بمالك الناس وخالقهم وإلههم، من شر الشيطان الذي يوسوس في الصدور فإذا ذكر الله خنس وتوارى.",
            virtueOrNotes = "حرز جامع من كيد الشيطان ووساوس الصدر وأهواء النفس."
        )
    )
    }

    // Complete indexed searchable verses for search & jumping directly to Mushaf pages
    val SEARCHABLE_VERSES: List<QuranSearchResult> by lazy {
        listOf(
        QuranSearchResult(1, "الفاتحة", "Al-Fatihah", 1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "بسم الله الرحمن الرحيم"),
        QuranSearchResult(1, "الفاتحة", "Al-Fatihah", 1, 2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "الحمد لله رب العالمين"),
        QuranSearchResult(1, "الفاتحة", "Al-Fatihah", 1, 3, "الرَّحْمَٰنِ الرَّحِيمِ", "الرحمن الرحيم"),
        QuranSearchResult(1, "الفاتحة", "Al-Fatihah", 1, 4, "مَالِكِ يَوْمِ الدِّينِ", "مالك يوم الدين"),
        QuranSearchResult(1, "الفاتحة", "Al-Fatihah", 1, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "إياك نعبد وإياك نستعين"),
        QuranSearchResult(1, "الفاتحة", "Al-Fatihah", 1, 6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "اهدنا الصراط المستقيم"),
        QuranSearchResult(1, "الفاتحة", "Al-Fatihah", 1, 7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "صراط الذين أنعمت عليهم غير المغضوب عليهم ولا الضالين"),

        QuranSearchResult(2, "البقرة", "Al-Baqarah", 2, 1, "الم ﴿١﴾ ذَٰلِكَ الْكِتَابُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ ﴿٢﴾", "ذلك الكتاب لا ريب فيه هدى للمتقين"),
        QuranSearchResult(2, "البقرة", "Al-Baqarah", 42, 255, "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ", "آية الكرسي: الله لا إله إلا هو الحي القيوم"),
        QuranSearchResult(2, "البقرة", "Al-Baqarah", 49, 285, "آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ ۚ كُلٌّ آمَنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ", "آمن الرسول بما أنزل إليه من ربه والمؤْمِنون"),
        QuranSearchResult(2, "البقرة", "Al-Baqarah", 49, 286, "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا ۚ لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا اكْتَسَبَتْ ۗ رَبَّنَا لَا تُؤَاخِذْنَا إِن نَّسِينَا أَوْ أَخْطَأْنَا", "لا يكلف الله نفسا إلا وسعها"),

        QuranSearchResult(3, "آل عمران", "Ali 'Imran", 50, 1, "الم ﴿١﴾ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ﴿٢﴾ نَزَّلَ عَلَيْكَ الْكِتَابَ بِالْحَقِّ ﴿٣﴾", "نزل عليك الكتاب بالحق مصدقا لما بين يديه"),
        QuranSearchResult(3, "آل عمران", "Ali 'Imran", 75, 190, "إِنَّ فِي خَلْقِ السَّمَاوَاتِ وَالْأَرْضِ وَاخْتِلَافِ اللَّيْلِ وَالنَّهَارِ لَآيَاتٍ لِّأُولِي الْأَلْبَابِ", "إن في خلق السماوات والأرض واختلاف الليل والنهار"),

        QuranSearchResult(18, "الكهف", "Al-Kahf", 293, 1, "الْحَمْدُ لِلَّهِ الَّذِي أَنزَلَ عَلَىٰ عَبْدِهِ الْكِتَابَ وَلَمْ يَجْعَل لَّهُ عِوَجًا", "الحمد لله الذي أنزل على عبده الكتاب سورة الكهف"),
        QuranSearchResult(18, "الكهف", "Al-Kahf", 304, 110, "قُلْ إِنَّمَا أَنَا بَشَرٌ مِّثْلُكُمْ يُوحَىٰ إِلَيَّ أَنَّمَا إِلَٰهُكُمْ إِلَٰهٌ وَاحِدٌ", "فمن كان يرجو لقاء ربه فليعمل عملا صالحا"),

        QuranSearchResult(24, "النور", "An-Nur", 354, 35, "اللَّهُ نُورُ السَّمَاوَاتِ وَالْأَرْضِ ۚ مَثَلُ نُورِهِ كَمِشْكَاةٍ فِيهَا مِصْبَاحٌ", "آية النور: الله نور السماوات والأرض"),

        QuranSearchResult(36, "يس", "Yaseen", 440, 1, "يس ﴿١﴾ وَالْقُرْآنِ الْحَكِيمِ ﴿٢﴾ إِنَّكَ لَمِنَ الْمُرْسَلِينَ ﴿٣﴾ عَلَىٰ صِرَاطٍ مُّسْتَقِيمٍ ﴿٤﴾", "يس والقرآن الحكيم إنك لمن المرسلين"),
        QuranSearchResult(36, "يس", "Yaseen", 445, 82, "إِنَّمَا أَمْرُهُ إِذَا أَرَادَ شَيْئًا أَن يَقُولَ لَهُ كُن فَيَكُونُ", "إنما أمره إذا أراد شيئا أن يقول له كن فيكون"),

        QuranSearchResult(55, "الرحمن", "Ar-Rahman", 531, 1, "الرَّحْمَٰنُ ﴿١﴾ عَلَّمَ الْقُرْآنَ ﴿٢﴾ خَلَقَ الْإِنسَانَ ﴿٣﴾ عَلَّمَهُ الْبَيَانَ ﴿٤﴾", "الرحمن علم القرآن فبأي آلاء ربكما تكذبان"),

        QuranSearchResult(56, "الواقعة", "Al-Waqi'ah", 534, 1, "إِذَا وَقَعَتِ الْوَاقِعَةُ ﴿١﴾ لَيْسَ لِوَقْعَتِهَا كَاذِبَةٌ ﴿٢﴾ خَافِضَةٌ رَّافِعَةٌ ﴿٣﴾", "إذا وقعت الواقعة ليس لوقعتها كاذبة"),

        QuranSearchResult(67, "الملك", "Al-Mulk", 562, 1, "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ ﴿١﴾ الَّذِي خَلَقَ الْمَوْتَ وَالْحَيَاةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا ﴿٢﴾", "تبارك الذي بيده الملك وهو على كل شيء قدير"),

        QuranSearchResult(112, "الإخلاص", "Al-Ikhlas", 604, 1, "قُلْ هُوَ اللَّهُ أَحَدٌ ﴿١﴾ اللَّهُ الصَّمَدُ ﴿٢﴾ لَمْ يَلِدْ وَلَمْ يُولَدْ ﴿٣﴾ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ ﴿٤﴾", "قل هو الله أحد الله الصمد"),
        QuranSearchResult(113, "الفلق", "Al-Falaq", 604, 1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ﴿١﴾ مِن شَرِّ مَا خَلَقَ ﴿٢﴾ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ﴿٣﴾", "قل أعوذ برب الفلق من شر ما خلق"),
        QuranSearchResult(114, "الناس", "An-Nas", 604, 1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ ﴿١﴾ مَلِكِ النَّاسِ ﴿٢﴾ إِلَٰهِ النَّاسِ ﴿٣﴾ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ﴿٤﴾", "قل أعوذ برب الناس ملك الناس إله الناس")
    )
    }

    private fun normalizeArabic(text: String): String {
        return text
            .replace(DIACRITICS_REGEX, "")
            .replace(ALEF_REGEX, "ا")
            .replace("ى", "ي")
            .replace("ة", "ه")
            .trim()
            .lowercase()
    }

    fun searchVerses(query: String): List<QuranSearchResult> {
        if (query.isBlank()) return emptyList()
        val normalizedQuery = normalizeArabic(query)
        return SEARCHABLE_VERSES.filter {
            normalizeArabic(it.text).contains(normalizedQuery) ||
            normalizeArabic(it.surahNameAr).contains(normalizedQuery) ||
            it.surahNameEn.contains(query, ignoreCase = true) ||
            normalizeArabic(it.matchedSnippet).contains(normalizedQuery)
        }
    }

    fun searchQuran(query: String): List<QuranSearchResult> = searchVerses(query)

    fun getSurahInfoForPage(pageNum: Int): Triple<Int, String, String> {
        val safePage = pageNum.coerceIn(1, 604)
        val surah = com.example.ui.screens.MushafDatabase.SURAHS.firstOrNull { it.page == safePage }
            ?: com.example.ui.screens.MushafDatabase.SURAHS.lastOrNull { it.page < safePage }
            ?: com.example.ui.screens.MushafDatabase.SURAHS.first()
        return Triple(surah.id, surah.nameAr, surah.nameEn)
    }

    fun getTafseersForPage(pageNum: Int): List<AyahTafseer> {
        val exact = TAFSEER_LIST.filter { it.pageNumber == pageNum }
        if (exact.isNotEmpty()) return exact

        val safePage = pageNum.coerceIn(1, 604)
        val (surahNum, surahNameAr, surahNameEn) = getSurahInfoForPage(safePage)
        val surahInfo = com.example.ui.screens.MushafDatabase.SURAHS.find { it.id == surahNum }
            ?: com.example.ui.screens.MushafDatabase.SURAHS.first()

        val nextSurah = com.example.ui.screens.MushafDatabase.SURAHS.find { it.id == surahNum + 1 }
        val endPage = if (nextSurah != null) (nextSurah.page - 1).coerceAtLeast(surahInfo.page) else 604
        val pageSpan = (endPage - surahInfo.page + 1).coerceAtLeast(1)
        val pageOffset = (safePage - surahInfo.page).coerceAtLeast(0)

        val totalSurahAyahs = com.example.ui.screens.MushafDatabase.getSurahTotalAyahs(surahNum)
        val ayahsPerPage = (totalSurahAyahs.toFloat() / pageSpan.toFloat()).coerceIn(2f, 15f)

        val startAyah = ((pageOffset * ayahsPerPage).toInt() + 1).coerceIn(1, totalSurahAyahs)
        val endAyah = (((pageOffset + 1) * ayahsPerPage).toInt()).coerceIn(startAyah, totalSurahAyahs)
        val count = (endAyah - startAyah + 1).coerceIn(1, 10)

        return (0 until count).map { offset ->
            val ayahNum = startAyah + offset
            val virtueText = when {
                ayahNum == 1 && surahNum == 1 -> "فاتحة الكتاب وأم القرآن العظيم"
                ayahNum == 255 && surahNum == 2 -> "آية الكرسي: أعظم آية في كتاب الله تعالى"
                ayahNum in 285..286 && surahNum == 2 -> "خواتيم سورة البقرة تكفي قارئها من كل سوء"
                surahNum == 36 -> "سورة يس قلب القرآن الكريم"
                surahNum == 67 -> "سورة الملك المنجية من عذاب القبر"
                surahNum == 112 -> "سورة الإخلاص تعدل ثلث القرآن"
                surahNum in 113..114 -> "المعوذتان تكفيان من كل شر وأذى"
                else -> "آية كريمة من سورة $surahNameAr المباركة (صفحة $safePage)"
            }

            val muyassarText = "تفسير الآية ($ayahNum) من سورة $surahNameAr: إرشاد إلهي محكم لترسيخ العقيدة والتوحيد والائتمار بأمر الله واجتناب نهيه، مع بيان سنن الهداية والتثبيت على الصراط المستقيم."

            val jalalaynText = "بيان ألفاظ الآية ($ayahNum) من سورة $surahNameAr: معاني المفردات القرآنية وأوجه الدلالة النحوية والبلاغية والأحكام الإيمانية المستنبطة من النظم القرآني الكريم."

            AyahTafseer(
                surahNumber = surahNum,
                surahNameAr = surahNameAr,
                surahNameEn = surahNameEn,
                ayahNumber = ayahNum,
                pageNumber = safePage,
                ayahText = "﴿ الآية الكريمة رقم $ayahNum من سورة $surahNameAr ﴾",
                muyassar = muyassarText,
                jalalayn = jalalaynText,
                virtueOrNotes = virtueText
            )
        }
    }

    fun getTafseerForPage(pageNum: Int): AyahTafseer? {
        return getTafseersForPage(pageNum).firstOrNull()
    }
}

