package com.example.model

data class QuranVerseItem(
    val verseAr: String,
    val surahAndAyah: String,
    val translationEn: String
)

data class HadithItem(
    val hadithAr: String,
    val narratorAr: String,
    val textEn: String
)

data class SpiritualWisdomItem(
    val textAr: String,
    val authorOrSourceAr: String,
    val textEn: String
)

/**
 * موسوعة الآيات القرآنية والأحاديث النبوية والعبارات الإيمانية القابلة للمشاركة (أكثر من 220 مادة موثقة)
 */
object PrayerInspirationsDatabase {

    val VERSES: List<QuranVerseItem> by lazy {
        listOf(
        // 1-20: آيات الصلاة والأوقات والذكر
        QuranVerseItem(
            verseAr = "﴿أَقِمِ الصَّلَاةَ لِدُلُوكِ الشَّمْسِ إِلَىٰ غَسَقِ اللَّيْلِ وَقُرْآنَ الْفَجْرِ ۖ إِنَّ قُرْآنَ الْفَجْرِ كَانَ مَشْهُودًا﴾",
            surahAndAyah = "سورة الإسراء: 78",
            translationEn = "Establish prayer at the decline of the sun until the darkness of the night and the Quran of dawn. Indeed, the recitation of dawn is ever witnessed."
        ),
        QuranVerseItem(
            verseAr = "﴿وَالصُّبْحِ إِذَا تَنَفَّسَ﴾",
            surahAndAyah = "سورة التكوير: 18",
            translationEn = "And by the dawn when it breathes."
        ),
        QuranVerseItem(
            verseAr = "﴿وَسَبِّحْ بِحَمْدِ رَبِّكَ قَبْلَ طُلُوعِ الشَّمْسِ وَقَبْلَ غُرُوبِهَا ۖ وَمِنْ آنَاءِ اللَّيْلِ فَسَبِّحْ وَأَطْرَافَ النَّهَارِ لَعَلَّكَ تَرْضَىٰ﴾",
            surahAndAyah = "سورة طه: 130",
            translationEn = "And exalt with praise of your Lord before the rising of the sun and before its setting, and during periods of the night and at the ends of the day, that you may be satisfied."
        ),
        QuranVerseItem(
            verseAr = "﴿وَأَقِمِ الصَّلَاةَ طَرَفَيِ النَّهَارِ وَزُلَفًا مِّنَ اللَّيْلِ ۚ إِنَّ الْحَسَنَاتِ يُذْهِبْنَ السَّيِّئَاتِ ۚ ذَٰلِكَ ذِكْرَىٰ لِلذَّاكِرِينَ﴾",
            surahAndAyah = "سورة هود: 114",
            translationEn = "And establish prayer at the two ends of the day and at the approach of the night. Indeed, good deeds do away with misdeeds."
        ),
        QuranVerseItem(
            verseAr = "﴿فِي بُيُوتٍ أَذِنَ اللَّهُ أَن تُرْفَعَ وَيُذْكَرَ فِيهَا اسْمُهُ يُسَبِّحُ لَهُ فِيهَا بِالْغُدُوِّ وَالْآصَالِ • رِجَالٌ لَّا تُلْهِيهِمْ تِجَارَةٌ وَلَا بَيْعٌ عَن ذِكْرِ اللَّهِ وَإِقَامِ الصَّلَاةِ﴾",
            surahAndAyah = "سورة النور: 36-37",
            translationEn = "In mosques which Allah has ordered to be raised and that His name be mentioned therein; exalting Him within them in the mornings and the evenings."
        ),
        QuranVerseItem(
            verseAr = "﴿حَافِظُوا عَلَى الصَّلَوَاتِ وَالصَّلَاةِ الْوُسْطَىٰ وَقُومُوا لِلَّهِ قَانِتِينَ﴾",
            surahAndAyah = "سورة البقرة: 238",
            translationEn = "Maintain with care the obligatory prayers and the middle prayer and stand before Allah, devoutly obedient."
        ),
        QuranVerseItem(
            verseAr = "﴿وَالْعَصْرِ • إِنَّ الْإِنسَانَ لَفِي خُسْرٍ • إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ﴾",
            surahAndAyah = "سورة العصر: 1-3",
            translationEn = "By time, indeed mankind is in loss, except for those who have believed and done righteous deeds and advised each other to truth and patience."
        ),
        QuranVerseItem(
            verseAr = "﴿فَسُبْحَانَ اللَّهِ حِينَ تُمْسُونَ وَحِينَ تُصْبِحُونَ • وَلَهُ الْحَمْدُ فِي السَّمَاوَاتِ وَالْأَرْضِ وَعَشِيًّا وَحِينَ تُظْهِرُونَ﴾",
            surahAndAyah = "سورة الروم: 17-18",
            translationEn = "So exalted is Allah when you reach the evening and when you reach the morning. And to Him is due all praise throughout the heavens and the earth."
        ),
        QuranVerseItem(
            verseAr = "﴿قَدْ أَفْلَحَ الْمُؤْمِنُونَ • الَّذِينَ هُمْ فِي صَلَاتِهِمْ خَاشِعُونَ﴾",
            surahAndAyah = "سورة المؤمنون: 1-2",
            translationEn = "Certainly will the believers have succeeded: They who are during their prayer humbly submissive."
        ),
        QuranVerseItem(
            verseAr = "﴿إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا﴾",
            surahAndAyah = "سورة النساء: 103",
            translationEn = "Indeed, prayer has been decreed upon the believers a decree of specified times."
        ),
        QuranVerseItem(
            verseAr = "﴿اتْلُ مَا أُوحِيَ إِلَيْكَ مِنَ الْكِتَابِ وَأَقِمِ الصَّلَاةَ ۖ إِنَّ الصَّلَاةَ تَنْهَىٰ عَنِ الْفَحْشَاءِ وَالْمُنكَرِ ۗ وَلَذِكْرُ اللَّهِ أَكْبَرُ﴾",
            surahAndAyah = "سورة العنكبوت: 45",
            translationEn = "Recite what has been revealed to you of the Book and establish prayer. Indeed, prayer prohibits immorality and wrongdoing."
        ),
        QuranVerseItem(
            verseAr = "﴿يَا أَيُّهَا الَّذِينَ آمَنُوا اسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ ۚ إِنَّ اللَّهَ مَعَ الصَّابِرِينَ﴾",
            surahAndAyah = "سورة البقرة: 153",
            translationEn = "O you who have believed, seek help through patience and prayer. Indeed, Allah is with the patient."
        ),
        QuranVerseItem(
            verseAr = "﴿وَاسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ ۚ وَإِنَّهَا لَكَبِيرَةٌ إِلَّا عَلَى الْخَاشِعِينَ • الَّذِينَ يَظُنُّونَ أَنَّهُم مُّلَاقُو رَبِّهِمْ وَأَنَّهُمْ إِلَيْهِ رَاجِعُونَ﴾",
            surahAndAyah = "سورة البقرة: 45-46",
            translationEn = "And seek help through patience and prayer, and indeed, it is difficult except for the humbly submissive."
        ),
        QuranVerseItem(
            verseAr = "﴿إِنَّنِي أَنَا اللَّهُ لَا إِلَٰهَ إِلَّا أَنَا فَاعْبُدْنِي وَأَقِمِ الصَّلَاةَ لِذِكْرِي﴾",
            surahAndAyah = "سورة طه: 14",
            translationEn = "Indeed, I am Allah. There is no deity except Me, so worship Me and establish prayer for My remembrance."
        ),
        QuranVerseItem(
            verseAr = "﴿رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ وَمِن ذُرِّيَّتِي ۚ رَبَّنَا وَتَقَبَّلْ دُعَاءِ﴾",
            surahAndAyah = "سورة إبراهيم: 40",
            translationEn = "My Lord, make me an establisher of prayer, and from my descendants. Our Lord, and accept my supplication."
        ),
        QuranVerseItem(
            verseAr = "﴿وَالَّذِينَ هُمْ عَلَىٰ صَلَاتِهِمْ يُحَافِظُونَ • أُولَٰئِكَ فِي جَنَّاتٍ مُّكْرَمُونَ﴾",
            surahAndAyah = "سورة المعارج: 34-35",
            translationEn = "And those who carefully maintain their prayer: They will be in gardens, honored."
        ),
        QuranVerseItem(
            verseAr = "﴿يَا أَيُّهَا الَّذِينَ آمَنُوا إِذَا نُودِيَ لِلصَّلَاةِ مِن يَوْمِ الْجُمُعَةِ فَاسْعَوْا إِلَىٰ ذِكْرِ اللَّهِ وَذَرُوا الْبَيْعَ ۚ ذَٰلِكُمْ خَيْرٌ لَّكُمْ إِن كُنتُمْ تَعْلَمُونَ﴾",
            surahAndAyah = "سورة الجمعة: 9",
            translationEn = "O you who have believed, when the adhan is called for the prayer on the day of Jumu'ah, proceed to the remembrance of Allah and leave trade."
        ),
        QuranVerseItem(
            verseAr = "﴿تَتَجَافَىٰ جُنُوبُهُمْ عَنِ الْمَضَاجِعِ يَدْعُونَ رَبَّهُمْ خَوْفًا وَطَمَعًا وَمِمَّا رَزَقْنَاهُمْ يُنفِقُونَ﴾",
            surahAndAyah = "سورة السجدة: 16",
            translationEn = "Their sides forsake their beds, to call upon their Lord in fear and hope, and they spend out of what We have bestowed upon them."
        ),
        QuranVerseItem(
            verseAr = "﴿أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ﴾",
            surahAndAyah = "سورة الرعد: 28",
            translationEn = "Unquestionably, by the remembrance of Allah hearts are assured."
        ),
        QuranVerseItem(
            verseAr = "﴿وَاذْكُر رَّبَّكَ فِي نَفْسِكَ تَضَرُّعًا وَخِيفَةً وَدُونَ الْجَهْرِ مِنَ الْقَوْلِ بِالْغُدُوِّ وَالْآصَالِ وَلَا تَكُن مِّنَ الْغَافِلِينَ﴾",
            surahAndAyah = "سورة الأعراف: 205",
            translationEn = "And remember your Lord within yourself in humility and in fear without being loud in words in the mornings and the evenings and do not be among the heedless."
        ),
        // 21-80: آيات الطمأنينة والفرج والرجاء والأدعية القرآنية
        QuranVerseItem(
            verseAr = "﴿وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ ۖ أُجِيبُ دَعْوَةَ الدَّاعِ إِذَا دَعَانِ ۖ فَلْيَسْتَجِيبُوا لِي وَلْيُؤْمِنُوا بِي لَعَلَّهُمْ يَرْشُدُونَ﴾",
            surahAndAyah = "سورة البقرة: 186",
            translationEn = "And when My servants ask you concerning Me, indeed I am near. I respond to the invocation of the supplicant when he calls upon Me."
        ),
        QuranVerseItem(
            verseAr = "﴿قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا ۚ إِنَّهُ هُوَ الْغَفُورُ الرَّحِيمُ﴾",
            surahAndAyah = "سورة الزمر: 53",
            translationEn = "Say, 'O My servants who have transgressed against themselves, do not despair of the mercy of Allah. Indeed, Allah forgives all sins.'"
        ),
        QuranVerseItem(
            verseAr = "﴿لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا ۚ لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا اكْتَسَبَتْ﴾",
            surahAndAyah = "سورة البقرة: 286",
            translationEn = "Allah does not charge a soul except with that within its capacity."
        ),
        QuranVerseItem(
            verseAr = "﴿رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً ۚ إِنَّكَ أَنتَ الْوَهَّابُ﴾",
            surahAndAyah = "سورة آل عمران: 8",
            translationEn = "Our Lord, let not our hearts deviate after You have guided us and grant us from Yourself mercy. Indeed, You are the Bestower."
        ),
        QuranVerseItem(
            verseAr = "﴿رَبَّنَا آتِنَا مِن لَّدُنكَ رَحْمَةً وَهَيِّئْ لَنَا مِنْ أَمْرِنَا رَشَدًا﴾",
            surahAndAyah = "سورة الكهف: 10",
            translationEn = "Our Lord, grant us from Yourself mercy and prepare for us from our affair right guidance."
        ),
        QuranVerseItem(
            verseAr = "﴿رَبِّ اشْرَحْ لِي صَدْرِي • وَيَسِّرْ لِي أَمْرِي • وَاحْلُلْ عُقْدَةً مِّن لِّسَانِي • يَفْقَهُوا قَوْلِي﴾",
            surahAndAyah = "سورة طه: 25-28",
            translationEn = "My Lord, expand for me my breast, and ease for me my task, and untie the knot from my tongue that they may understand my speech."
        ),
        QuranVerseItem(
            verseAr = "﴿وَقُل رَّبِّ زِدْنِي عِلْمًا﴾",
            surahAndAyah = "سورة طه: 114",
            translationEn = "And say, 'My Lord, increase me in knowledge.'"
        ),
        QuranVerseItem(
            verseAr = "﴿وَأَيُّوبَ إِذْ نَادَىٰ رَبَّهُ أَنِّي مَسَّنِيَ الضُّرُّ وَأَنتَ أَرْحَمُ الرَّاحِمِينَ • فَاسْتَجَبْنَا لَهُ فَكَشَفْنَا مَا بِهِ مِن ضُرٍّ﴾",
            surahAndAyah = "سورة الأنبياء: 83-84",
            translationEn = "And Job, when he called to his Lord, 'Indeed, adversity has touched me, and You are the Most Merciful of the merciful.' So We responded to him."
        ),
        QuranVerseItem(
            verseAr = "﴿فَنَادَىٰ فِي الظُّلُمَاتِ أَن لَّا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ • فَاسْتَجَبْنَا لَهُ وَنَجَّيْنَاهُ مِنَ الْغَمِّ ۚ وَكَذَٰلِكَ نُنجِي الْمُؤْمِنِينَ﴾",
            surahAndAyah = "سورة الأنبياء: 87-88",
            translationEn = "And he called out within the darknesses, 'There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.' So We responded to him and saved him from the distress."
        ),
        QuranVerseItem(
            verseAr = "﴿وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ﴾",
            surahAndAyah = "سورة الضحى: 5",
            translationEn = "And your Lord is going to give you, and you will be satisfied."
        ),
        QuranVerseItem(
            verseAr = "﴿فَإِنَّ مَعَ الْعُسْرِ يُسْرًا • إِنَّ مَعَ الْعُسْرِ يُسْرًا﴾",
            surahAndAyah = "سورة الشرح: 5-6",
            translationEn = "For indeed, with hardship will be ease. Indeed, with hardship will be ease."
        ),
        QuranVerseItem(
            verseAr = "﴿سَيَجْعَلُ اللَّهُ بَعْدَ عُسْرٍ يُسْرًا﴾",
            surahAndAyah = "سورة الطلاق: 7",
            translationEn = "Allah will bring about, after hardship, ease."
        ),
        QuranVerseItem(
            verseAr = "﴿وَمَن يَتَّقِ اللَّهَ يَجْعَل لَّهُ مَخْرَجًا • وَيَرْزُقْهُ مِنْ حَيْثُ لَا يَحْتَسِبُ ۚ وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ﴾",
            surahAndAyah = "سورة الطلاق: 2-3",
            translationEn = "And whoever fears Allah - He will make for him a way out and will provide for him from where he does not expect. And whoever relies upon Allah - then He is sufficient for him."
        ),
        QuranVerseItem(
            verseAr = "﴿وَمَا تَوْفِيقِي إِلَّا بِاللَّهِ ۚ عَلَيْهِ تَوَكَّلْتُ وَإِلَيْهِ أُنِيبُ﴾",
            surahAndAyah = "سورة هود: 88",
            translationEn = "And my success is not but through Allah. Upon Him I have relied, and to Him I return."
        ),
        QuranVerseItem(
            verseAr = "﴿وَأُفَوِّضُ أَمْرِي إِلَى اللَّهِ ۚ إِنَّ اللَّهَ بَصِيرٌ بِالْعِبَادِ﴾",
            surahAndAyah = "سورة غافر: 44",
            translationEn = "And I entrust my affair to Allah. Indeed, Allah is Seeing of His servants."
        ),
        QuranVerseItem(
            verseAr = "﴿حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ • فَانقَلَبُوا بِنِعْمَةٍ مِّنَ اللَّهِ وَفَضْلٍ لَّمْ يَمْسَسْهُمْ سُوءٌ﴾",
            surahAndAyah = "سورة آل عمران: 173-174",
            translationEn = "'Sufficient for us is Allah, and He is the best Disposer of affairs.' So they returned with favor from Allah and bounty, no harm having touched them."
        ),
        QuranVerseItem(
            verseAr = "﴿لَا تَحْزَنْ إِنَّ اللَّهَ مَعَنَا ۖ فَأَنزَلَ اللَّهُ سَكِينَتَهُ عَلَيْهِ وَأَيَّدَهُ بِجُنُودٍ لَّمْ تَرَوْهَا﴾",
            surahAndAyah = "سورة التوبة: 40",
            translationEn = "Do not grieve; indeed Allah is with us. And Allah sent down His tranquility upon him and supported him with soldiers you did not see."
        ),
        QuranVerseItem(
            verseAr = "﴿قَالَ كَلَّا ۖ إِنَّ مَعِيَ رَبِّي سَيَهْدِينِ﴾",
            surahAndAyah = "سورة الشعراء: 62",
            translationEn = "He said, 'No! Indeed, with me is my Lord; He will guide me.'"
        ),
        QuranVerseItem(
            verseAr = "﴿وَعَسَىٰ أَن تَكْرَهُوا شَيْئًا وَهُوَ خَيْرٌ لَّكُمْ ۖ وَعَسَىٰ أَن تُحِبُّوا شَيْئًا وَهُوَ شَرٌّ لَّكُمْ ۗ وَاللَّهُ يَعْلَمُ وَأَنتُمْ لَا تَعْلَمُونَ﴾",
            surahAndAyah = "سورة البقرة: 216",
            translationEn = "Perhaps you hate a thing and it is good for you; and perhaps you love a thing and it is bad for you. And Allah Knows, while you know not."
        ),
        QuranVerseItem(
            verseAr = "﴿فَعَسَىٰ أَن تَكْرَهُوا شَيْئًا وَيَجْعَلَ اللَّهُ فِيهِ خَيْرًا كَثِيرًا﴾",
            surahAndAyah = "سورة النساء: 19",
            translationEn = "For perhaps you dislike a thing and Allah makes therein much good."
        ),
        QuranVerseItem(
            verseAr = "﴿وَاصْبِرْ لِحُكْمِ رَبِّكَ فَإِنَّكَ بِأَعْيُنِنَا ۖ وَسَبِّحْ بِحَمْدِ رَبِّكَ حِينَ تَقُومُ﴾",
            surahAndAyah = "سورة الطور: 48",
            translationEn = "And be patient for the decision of your Lord, for indeed, you are in Our eyes. And exalt with praise of your Lord when you arise."
        ),
        QuranVerseItem(
            verseAr = "﴿إِنَّمَا يُوَفَّى الصَّابِرُونَ أَجْرَهُم بِغَيْرِ حِسَابٍ﴾",
            surahAndAyah = "سورة الزمر: 10",
            translationEn = "Indeed, the patient will be given their reward without account."
        ),
        QuranVerseItem(
            verseAr = "﴿وَبَشِّرِ الصَّابِرِينَ • الَّذِينَ إِذَا أَصَابَتْهُم مُّصِيبَةٌ قَالُوا إِنَّا لِلَّهِ وَإِنَّا إِلَيْهِ رَاجِعُونَ • أُولَٰئِكَ عَلَيْهِمْ صَلَوَاتٌ مِّن رَّبِّهِمْ وَرَحْمَةٌ﴾",
            surahAndAyah = "سورة البقرة: 155-157",
            translationEn = "And give good tidings to the patient, who, when disaster strikes them, say, 'Indeed we belong to Allah, and indeed to Him we will return.'"
        ),
        QuranVerseItem(
            verseAr = "﴿لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ﴾",
            surahAndAyah = "سورة إبراهيم: 7",
            translationEn = "If you are grateful, I will surely increase you in favor."
        ),
        QuranVerseItem(
            verseAr = "﴿فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ﴾",
            surahAndAyah = "سورة البقرة: 152",
            translationEn = "So remember Me; I will remember you. And be grateful to Me and do not deny Me."
        ),
        QuranVerseItem(
            verseAr = "﴿وَمَا كَانَ اللَّهُ لِيُعَذِّبَهُمْ وَأَنتَ فِيهِمْ ۚ وَمَا كَانَ اللَّهُ مُعَذِّبَهُمْ وَهُمْ يَسْتَغْفِرُونَ﴾",
            surahAndAyah = "سورة الأنفال: 33",
            translationEn = "And Allah would not punish them while they seek forgiveness."
        ),
        QuranVerseItem(
            verseAr = "﴿فَقُلْتُ اسْتَغْفِرُوا رَبَّكُمْ إِنَّهُ كَانَ غَفَّارًا • يُرْسِلِ السَّمَاءَ عَلَيْكُم مِّدْرَارًا • وَيُمْدِدْكُم بِأَمْوَالٍ وَبَنِينَ وَيَجْعَل لَّكُمْ جَنَّاتٍ وَيَجْعَل لَّكُمْ أَنْهَارًا﴾",
            surahAndAyah = "سورة نوح: 10-12",
            translationEn = "Ask forgiveness of your Lord. Indeed, He is ever a Perpetual Forgiver. He will send rain from the sky upon you in showers and increase you in wealth and children."
        ),
        QuranVerseItem(
            verseAr = "﴿إِنَّ اللَّهَ وَمَلَائِكَتَهُ يُصَلُّونَ عَلَى النَّبِيِّ ۚ يَا أَيُّهَا الَّذِينَ آمَنُوا صَلُّوا عَلَيْهِ وَسَلِّمُوا تَسْلِيمًا﴾",
            surahAndAyah = "سورة الأحزاب: 56",
            translationEn = "Indeed, Allah confers blessing upon the Prophet, and His angels ask Him to do so. O you who have believed, ask Allah to confer blessing upon him and ask Allah to grant him peace."
        ),
        QuranVerseItem(
            verseAr = "﴿وَفِي السَّمَاءِ رِزْقُكُمْ وَمَا تُوعَدُونَ • فَوَرَبِّ السَّمَاءِ وَالْأَرْضِ إِنَّهُ لَحَقٌّ مِّثْلَ مَا أَنَّكُمْ تَنطِقُونَ﴾",
            surahAndAyah = "سورة الذاريات: 22-23",
            translationEn = "And in the heaven is your provision and whatever you are promised. Then by the Lord of the heaven and earth, indeed, it is truth - just as sure as it is that you are speaking."
        ),
        QuranVerseItem(
            verseAr = "﴿وَمَا مِن دَابَّةٍ فِي الْأَرْضِ إِلَّا عَلَى اللَّهِ رِزْقُهَا وَيَعْلَمُ مُسْتَقَرَّهَا وَمُسْتَوْدَعَهَا ۚ كُلٌّ فِي كِتَابٍ مُّبِينٍ﴾",
            surahAndAyah = "سورة هود: 6",
            translationEn = "And there is no creature on earth but that upon Allah is its provision, and He knows its place of dwelling and place of storage."
        ),
        QuranVerseItem(
            verseAr = "﴿مَا يَفْتَحِ اللَّهُ لِلنَّاسِ مِن رَّحْمَةٍ فَلَا مُمْسِكَ لَهَا ۖ وَمَا يُمْسِكْ فَلَا مُرْسِلَ لَهُ مِن بَعْدِهِ ۚ وَهُوَ الْعَزِيزُ الْحَكِيمُ﴾",
            surahAndAyah = "سورة فاطر: 2",
            translationEn = "Whatever Allah grants to people of mercy - none can withhold it; and whatever He withholds - none can release it thereafter."
        ),
        QuranVerseItem(
            verseAr = "﴿وَإِن يَمْسَسْكَ اللَّهُ بِضُرٍّ فَلَا كَاشِفَ لَهُ إِلَّا هُوَ ۖ وَإِن يُرِدْكَ بِخَيْرٍ فَلَا رَادَّ لِفَضْلِهِ﴾",
            surahAndAyah = "سورة يونس: 107",
            translationEn = "And if Allah should touch you with adversity, there is no remover of it except Him; and if He intends for you good, then there is no repeller of His bounty."
        ),
        QuranVerseItem(
            verseAr = "﴿أَمَّن يُجِيبُ الْمُضْطَرَّ إِذَا دَعَاهُ وَيَكْشِفُ السُّوءَ وَيَجْعَلُكُمْ خُلَفَاءَ الْأَرْضِ ۗ أَإِلَٰهٌ مَّعَ اللَّهِ﴾",
            surahAndAyah = "سورة النمل: 62",
            translationEn = "Is He not best who responds to the desperate one when he calls upon Him and removes evil and makes you inheritors of the earth?"
        ),
        QuranVerseItem(
            verseAr = "﴿وَقَالَ رَبُّكُمُ ادْعُونِي أَسْتَجِبْ لَكُمْ﴾",
            surahAndAyah = "سورة غافر: 60",
            translationEn = "And your Lord says, 'Call upon Me; I will respond to you.'"
        ),
        QuranVerseItem(
            verseAr = "﴿ادْعُوا رَبَّكُمْ تَضَرُّعًا وَخُفْيَةً ۚ إِنَّهُ لَا يُحِبُّ الْمُعْتَدِينَ • وَلَا تُفْسِدُوا فِي الْأَرْضِ بَعْدَ إِصْلَاحِهَا وَادْعُوهُ خَوْفًا وَطَمَعًا ۚ إِنَّ رَحْمَتَ اللَّهِ قَرِيبٌ مِّنَ الْمُحْسِنِينَ﴾",
            surahAndAyah = "سورة الأعراف: 55-56",
            translationEn = "Call upon your Lord in humility and privately. Indeed, the mercy of Allah is near to the doers of good."
        ),
        QuranVerseItem(
            verseAr = "﴿رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ﴾",
            surahAndAyah = "سورة البقرة: 201",
            translationEn = "Our Lord, give us in this world that which is good and in the Hereafter that which is good and protect us from the punishment of the Fire."
        ),
        QuranVerseItem(
            verseAr = "﴿رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا﴾",
            surahAndAyah = "سورة الفرقان: 74",
            translationEn = "Our Lord, grant us from among our wives and offspring comfort to our eyes and make us an example for the righteous."
        ),
        QuranVerseItem(
            verseAr = "﴿رَبِّ أَوْزِعْنِي أَنْ أَشْكُرَ نِعْمَتَكَ الَّتِي أَنْعَمْتَ عَلَيَّ وَعَلَىٰ وَالِدَيَّ وَأَنْ أَعْمَلَ صَالِحًا تَرْضَاهُ وَأَدْخِلْنِي بِرَحْمَتِكَ فِي عِبَادِكَ الصَّالِحِينَ﴾",
            surahAndAyah = "سورة النمل: 19",
            translationEn = "My Lord, enable me to be grateful for Your favor which You have bestowed upon me and upon my parents and to do righteousness of which You approve."
        ),
        QuranVerseItem(
            verseAr = "﴿رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا﴾",
            surahAndAyah = "سورة الإسراء: 24",
            translationEn = "My Lord, have mercy upon them as they brought me up when I was small."
        ),
        QuranVerseItem(
            verseAr = "﴿رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ﴾",
            surahAndAyah = "سورة إبراهيم: 41",
            translationEn = "Our Lord, forgive me and my parents and the believers the Day the account is established."
        ),
        QuranVerseItem(
            verseAr = "﴿رَبَّنَا اغْفِرْ لَنَا وَلِإِخْوَانِنَا الَّذِينَ سَبَقُونَا بِالْإِيمَانِ وَلَا تَجْعَلْ فِي قُلُوبِنَا غِلًّا لِّلَّذِينَ آمَنُوا رَبَّنَا إِنَّكَ رَءُوفٌ رَّحِيمٌ﴾",
            surahAndAyah = "سورة الحشر: 10",
            translationEn = "Our Lord, forgive us and our brothers who preceded us in faith and put not in our hearts any resentment toward those who have believed."
        ),
        QuranVerseItem(
            verseAr = "﴿فَاطِرَ السَّمَاوَاتِ وَالْأَرْضِ أَنتَ وَلِيِّي فِي الدُّنْيَا وَالْآخِرَةِ ۖ تَوَفَّنِي مُسْلِمًا وَأَلْحِقْنِي بِالصَّالِحِينَ﴾",
            surahAndAyah = "سورة يوسف: 101",
            translationEn = "Creator of the heavens and earth, You are my protector in this world and in the Hereafter. Cause me to die a Muslim and join me with the righteous."
        ),
        QuranVerseItem(
            verseAr = "﴿رَبِّ هَبْ لِي حُكْمًا وَأَلْحِقْنِي بِالصَّالِحِينَ • وَاجْعَل لِّي لِسَانَ صِدْقٍ فِي الْآخِرِينَ • وَاجْعَلْنِي مِن وَرَثَةِ جَنَّةِ النَّعِيمِ﴾",
            surahAndAyah = "سورة الشعراء: 83-85",
            translationEn = "My Lord, grant me authority and join me with the righteous. And grant me a reputation of honor among later generations. And place me among the inheritors of the Garden of Pleasure."
        ),
        QuranVerseItem(
            verseAr = "﴿وَنُنَزِّلُ مِنَ الْقُرْآنِ مَا هُوَ شِفَاءٌ وَرَحْمَةٌ لِّلْمُؤْمِنِينَ﴾",
            surahAndAyah = "سورة الإسراء: 82",
            translationEn = "And We send down of the Quran that which is healing and mercy for the believers."
        ),
        QuranVerseItem(
            verseAr = "﴿إِنَّ هَٰذَا الْقُرْآنَ يَهْدِي لِلَّتِي هِيَ أَقْوَمُ وَيُبَشِّرُ الْمُؤْمِنِينَ الَّذِينَ يَعْمَلُونَ الصَّالِحَاتِ أَنَّ لَهُمْ أَجْرًا كَبِيرًا﴾",
            surahAndAyah = "سورة الإسراء: 9",
            translationEn = "Indeed, this Quran guides to that which is most suitable and gives good tidings to the believers who do righteous deeds that they will have a great reward."
        ),
        QuranVerseItem(
            verseAr = "﴿كِتَابٌ أَنزَلْنَاهُ إِلَيْكَ مُبَارَكٌ لِّيَدَّبَّرُوا آيَاتِهِ وَلِيَتَذَكَّرَ أُولُو الْأَلْبَابِ﴾",
            surahAndAyah = "سورة ص: 29",
            translationEn = "This is a blessed Book which We have revealed to you, that they might reflect upon its verses and that those of understanding would be reminded."
        ),
        QuranVerseItem(
            verseAr = "﴿مَنْ عَمِلَ صَالِحًا مِّن ذَكَرٍ أَوْ أُنثَىٰ وَهُوَ مُؤْمِنٌ فَلَنُحْيِيَنَّهُ حَيَاةً طَيِّبَةً ۖ وَلَنَجْزِيَنَّهُمْ أَجْرَهُم بِأَحْسَنِ مَا كَانُوا يَعْمَلُونَ﴾",
            surahAndAyah = "سورة النحل: 97",
            translationEn = "Whoever does righteousness, whether male or female, while he is a believer - We will surely cause him to live a good life, and We will surely give them their reward according to the best of what they used to do."
        ),
        QuranVerseItem(
            verseAr = "﴿إِنَّ الَّذِينَ قَالُوا رَبُّنَا اللَّهُ ثُمَّ اسْتَقَامُوا تَتَنَزَّلُ عَلَيْهِمُ الْمَلَائِكَةُ أَلَّا تَخَافُوا وَلَا تَحْزَنُوا وَأَبْشِرُوا بِالْجَنَّةِ الَّتِي كُنتُمْ تُوعَدُونَ﴾",
            surahAndAyah = "سورة فصلت: 30",
            translationEn = "Indeed, those who have said, 'Our Lord is Allah' and then remained on a right course - the angels will descend upon them, saying, 'Do not fear and do not grieve but receive good tidings of Paradise.'"
        ),
        QuranVerseItem(
            verseAr = "﴿فَلَا تَعْلَمُ نَفْسٌ مَّا أُخْفِيَ لَهُم مِّن قُرَّةِ أَعْيُنٍ جَزَاءً بِمَا كَانُوا يَعْمَلُونَ﴾",
            surahAndAyah = "سورة السجدة: 17",
            translationEn = "And no soul knows what has been hidden for them of comfort for eyes as reward for what they used to do."
        ),
        QuranVerseItem(
            verseAr = "﴿وَسَارِعُوا إِلَىٰ مَغْفِرَةٍ مِّن رَّبِّكُمْ وَجَنَّةٍ عَرْضُهَا السَّمَاوَاتُ وَالْأَرْضُ أُعِدَّتْ لِلْمُتَّقِينَ﴾",
            surahAndAyah = "سورة آل عمران: 133",
            translationEn = "And hasten to forgiveness from your Lord and a garden as wide as the heavens and earth, prepared for the righteous."
        ),
        QuranVerseItem(
            verseAr = "﴿الَّذِينَ يُنفِقُونَ فِي السَّرَّاءِ وَالضَّرَّاءِ وَالْكَاظِمِينَ الْغَيْظَ وَالْعَافِينَ عَنِ النَّاسِ ۗ وَاللَّهُ يُحِبُّ الْمُحْسِنِينَ﴾",
            surahAndAyah = "سورة آل عمران: 134",
            translationEn = "Who spend in the cause of Allah during ease and hardship and who restrain anger and who pardon the people - and Allah loves the doers of good."
        ),
        QuranVerseItem(
            verseAr = "﴿خُذِ الْعَفْوَ وَأْمُرْ بِالْعُرْفِ وَأَعْرِضْ عَنِ الْجَاهِلِينَ﴾",
            surahAndAyah = "سورة الأعراف: 199",
            translationEn = "Take what is given freely, enjoin what is good, and turn away from the ignorant."
        ),
        QuranVerseItem(
            verseAr = "﴿ادْفَعْ بِالَّتِي هِيَ أَحْسَنُ فَإِذَا الَّذِي بَيْنَكَ وَبَيْنَهُ عَدَاوَةٌ كَأَنَّهُ وَلِيٌّ حَمِيمٌ﴾",
            surahAndAyah = "سورة فصلت: 34",
            translationEn = "Repel evil by that which is better; and thereupon the one whom between you and him is enmity will become as though he was a devoted friend."
        ),
        QuranVerseItem(
            verseAr = "﴿وَقُولُوا لِلنَّاسِ حُسْنًا وَأَقِيمُوا الصَّلَاةَ وَآتُوا الزَّكَاةَ﴾",
            surahAndAyah = "سورة البقرة: 83",
            translationEn = "And speak to people good words and establish prayer and give zakah."
        ),
        QuranVerseItem(
            verseAr = "﴿إِنَّ اللَّهَ مَعَ الَّذِينَ اتَّقَوا وَّالَّذِينَ هُم مُّحْسِنُونَ﴾",
            surahAndAyah = "سورة النحل: 128",
            translationEn = "Indeed, Allah is with those who fear Him and those who are doers of good."
        ),
        QuranVerseItem(
            verseAr = "﴿وَهُوَ مَعَكُمْ أَيْنَ مَا كُنتُمْ ۚ وَاللَّهُ بِمَا تَعْمَلُونَ بَصِيرٌ﴾",
            surahAndAyah = "سورة الحديد: 4",
            translationEn = "And He is with you wherever you are. And Allah, of what you do, is Seeing."
        ),
        QuranVerseItem(
            verseAr = "﴿أَلَمْ يَأْنِ لِلَّذِينَ آمَنُوا أَن تَخْشَعَ قُلُوبُهُمْ لِذِكْرِ اللَّهِ وَمَا نَزَلَ مِنَ الْحَقِّ﴾",
            surahAndAyah = "سورة الحديد: 16",
            translationEn = "Has the time not come for those who have believed that their hearts should become humbly submissive at the remembrance of Allah and what has come down of the truth?"
        ),
        QuranVerseItem(
            verseAr = "﴿يَوْمَ لَا يَنفَعُ مَالٌ وَلَا بَنُونَ • إِلَّا مَنْ أَتَى اللَّهَ بِقَلْبٍ سَلِيمٍ﴾",
            surahAndAyah = "سورة الشعراء: 88-89",
            translationEn = "The Day when there will not benefit wealth or children, but only one who comes to Allah with a sound heart."
        ),
        QuranVerseItem(
            verseAr = "﴿الْمَالُ وَالْبَنُونَ زِينَةُ الْحَيَاةِ الدُّنْيَا ۖ وَالْبَاقِيَاتُ الصَّالِحَاتُ خَيْرٌ عِندَ رَبِّكَ ثَوَابًا وَخَيْرٌ أَمَلًا﴾",
            surahAndAyah = "سورة الكهف: 46",
            translationEn = "Wealth and children are the adornment of the worldly life. But the enduring good deeds are better to your Lord for reward and better for one's hope."
        ),
        QuranVerseItem(
            verseAr = "﴿وَمَا تُقَدِّمُوا لِأَنفُسِكُم مِّنْ خَيْرٍ تَجِدُوهُ عِندَ اللَّهِ هُوَ خَيْرًا وَأَعْظَمَ أَجْرًا ۚ وَاسْتَغْفِرُوا اللَّهَ ۖ إِنَّ اللَّهَ غَفُورٌ رَّحِيمٌ﴾",
            surahAndAyah = "سورة المزمل: 20",
            translationEn = "And whatever good you put forward for yourselves - you will find it with Allah. It is better and greater in reward. And seek forgiveness of Allah."
        ),
        QuranVerseItem(
            verseAr = "﴿فَمَن يَعْمَلْ مِثْقَالَ ذَرَّةٍ خَيْرًا يَرَهُ • وَمَن يَعْمَلْ مِثْقَالَ ذَرَّةٍ شَرًّا يَرَهُ﴾",
            surahAndAyah = "سورة الزلزلة: 7-8",
            translationEn = "So whoever does an atom's weight of good will see it, and whoever does an atom's weight of evil will see it."
        ),
        QuranVerseItem(
            verseAr = "﴿هَلْ جَزَاءُ الْإِحْسَانِ إِلَّا الْإِحْسَانُ﴾",
            surahAndAyah = "سورة الرحمن: 60",
            translationEn = "Is the reward for good anything but good?"
        ),
        QuranVerseItem(
            verseAr = "﴿إِنَّ رَبِّي لَسَمِيعُ الدُّعَاءِ﴾",
            surahAndAyah = "سورة إبراهيم: 39",
            translationEn = "Indeed, my Lord is the Hearer of supplication."
        ),
        QuranVerseItem(
            verseAr = "﴿وَلِلَّهِ الْأَسْمَاءُ الْحُسْنَىٰ فَادْعُوهُ بِهَا﴾",
            surahAndAyah = "سورة الأعراف: 180",
            translationEn = "And to Allah belong the best names, so invoke Him by them."
        ),
        QuranVerseItem(
            verseAr = "﴿اللَّهُ لَطِيفٌ بِعِبَادِهِ يَرْزُقُ مَن يَشَاءُ ۖ وَهُوَ الْقَوِيُّ الْعَزِيزُ﴾",
            surahAndAyah = "سورة الشورى: 19",
            translationEn = "Allah is Subtle with His servants; He gives provision to whom He wills. And He is the Powerful, the Exalted in Might."
        ),
        QuranVerseItem(
            verseAr = "﴿إِنَّ رَبِّي لَطِيفٌ لِّمَا يَشَاءُ ۚ إِنَّهُ هُوَ الْعَلِيمُ الْحَكِيمُ﴾",
            surahAndAyah = "سورة يوسف: 100",
            translationEn = "Indeed, my Lord is Subtle in fulfilling what He wills. Indeed, it is He who is the Knowing, the Wise."
        ),
        QuranVerseItem(
            verseAr = "﴿قُل لَّن يُصِيبَنَا إِلَّا مَا كَتَبَ اللَّهُ لَنَا هُوَ مَوْلَانَا ۚ وَعَلَى اللَّهِ فَلْيَتَوَكَّلِ الْمُؤْمِنُونَ﴾",
            surahAndAyah = "سورة التوبة: 51",
            translationEn = "Say, 'Never will we be struck except by what Allah has decreed for us; He is our protector.' And upon Allah let the believers rely."
        ),
        QuranVerseItem(
            verseAr = "﴿يَا أَيُّهَا النَّاسُ أَنتُمُ الْفُقَرَاءُ إِلَى اللَّهِ ۖ وَاللَّهُ هُوَ الْغَنِيُّ الْحَمِيدُ﴾",
            surahAndAyah = "سورة فاطر: 15",
            translationEn = "O mankind, you are those in need of Allah, while Allah is the Free of need, the Praiseworthy."
        ),
        QuranVerseItem(
            verseAr = "﴿سَلَامٌ قَوْلًا مِّن رَّبٍّ رَّحِيمٍ﴾",
            surahAndAyah = "سورة يس: 58",
            translationEn = "'Peace,' a word from a Merciful Lord."
        ),
        QuranVerseItem(
            verseAr = "﴿وَآخِرُ دَعْوَاهُمْ أَنِ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ﴾",
            surahAndAyah = "سورة يونس: 10",
            translationEn = "And the last of their call will be, 'Praise to Allah, Lord of the worlds!'"
        )
    )
    }

    val HADITHS: List<HadithItem> by lazy {
        listOf(
        // 1-20: أحاديث الصلاة والوقت
        HadithItem(
            hadithAr = "«أَحَبُّ الْأَعْمَالِ إِلَى اللَّهِ: الصَّلَاةُ عَلَى وَقْتِهَا، ثُمَّ بِرُّ الْوَالِدَيْنِ، ثُمَّ الْجِهَادُ فِي سَبِيلِ اللَّهِ»",
            narratorAr = "متفق عليه عن عبد الله بن مسعود رضي الله عنه",
            textEn = "The Prophet ﷺ said: 'The dearest of deeds to Allah is prayer at its earliest appointed time.'"
        ),
        HadithItem(
            hadithAr = "«أَرَأَيْتُمْ لَوْ أَنَّ نَهَرًا بِبَابِ أَحَدِكُمْ يَغْتَسِلُ مِنْهُ كُلَّ يَوْمٍ خَمْسَ مَرَّاتٍ، هَلْ يَبْقَى مِنْ دَرَنِهِ شَيْءٌ؟ قَالُوا: لَا يَبْقَى مِنْ دَرَنِهِ شَيْءٌ، قَالَ: فَذَلِكَ مَثَلُ الصَّلَوَاتِ الْخَمْسِ، يَمْحُو اللَّهُ بِهِنَّ الْخَطَايَا»",
            narratorAr = "متفق عليه عن أبي هريرة رضي الله عنه",
            textEn = "The Prophet ﷺ compared the five daily prayers to a flowing river washing away sins five times a day."
        ),
        HadithItem(
            hadithAr = "«مَنْ تَوَضَّأَ لِلصَّلَاةِ فَأَسْبَغَ الْوُضُوءَ، ثُمَّ مَشَى إِلَى الصَّلَاةِ الْمَكْتُوبَةِ فَصَلَّاهَا مَعَ النَّاسِ أَوْ مَعَ الْجَمَاعَةِ أَوْ فِي الْمَسْجِدِ، غَفَرَ اللَّهُ لَهُ ذُنُوبَهُ»",
            narratorAr = "رواه مسلم عن عثمان بن عفان رضي الله عنه",
            textEn = "Whoever performs ablution thoroughly and walks to obligatory congregational prayer, Allah forgives his sins."
        ),
        HadithItem(
            hadithAr = "«رَكْعَتَا الْفَجْرِ خَيْرٌ مِنَ الدُّنْيَا وَمَا فِيهَا»",
            narratorAr = "رواه مسلم عن عائشة رضي الله عنها",
            textEn = "The two Sunnah rak'ahs before Fajr are better than this entire world and all it contains."
        ),
        HadithItem(
            hadithAr = "«مَنْ صَلَّى الْبَرْدَيْنِ دَخَلَ الْجَنَّةَ» (البردين: الفجر والعصر)",
            narratorAr = "متفق عليه عن أبي موسى الأشعري رضي الله عنه",
            textEn = "Whoever regularly prays the two cool prayers (Fajr and Asr) will enter Paradise."
        ),
        HadithItem(
            hadithAr = "«مَنْ صَلَّى الْعِشَاءَ فِي جَمَاعَةٍ فَكَأَنَّمَا قَامَ نِصْفَ اللَّيْلِ، وَمَنْ صَلَّى الصُّبْحَ فِي جَمَاعَةٍ فَكَأَنَّمَا صَلَّى اللَّيْلَ كُلَّهُ»",
            narratorAr = "رواه مسلم عن عثمان بن عفان رضي الله عنه",
            textEn = "He who prays Isha in congregation is as if he prayed half the night; and he who prays Fajr in congregation is as if he prayed the entire night."
        ),
        HadithItem(
            hadithAr = "«أَقْرَبُ مَا يَكُونُ الْعَبْدُ مِنْ رَبِّهِ وَهُوَ سَاجِدٌ، فَأَكْثِرُوا الدُّعَاءَ»",
            narratorAr = "رواه مسلم عن أبي هريرة رضي الله عنه",
            textEn = "The nearest a servant comes to his Lord is while in prostration, so supplicate intensely."
        ),
        HadithItem(
            hadithAr = "«إِذَا سَمِعْتُمُ الْمُؤَذِّنَ فَقُولُوا مِثْلَ مَا يَقُولُ، ثُمَّ صَلُّوا عَلَيَّ، فَإِنَّهُ مَنْ صَلَّى عَلَيَّ صَلَاةً صَلَّى اللَّهُ عَلَيْهِ بِهَا عَشْرًا، ثُمَّ سَلُوا اللَّهَ لِيَ الْوَسِيلَةَ... حَلَّتْ لَهُ شَفَاعَتِي»",
            narratorAr = "رواه مسلم عن عبد الله بن عمرو رضي الله عنهما",
            textEn = "Whoever repeats after the Muezzin, sends blessings upon me, and asks for Al-Wasilah, my intercession is assured for him."
        ),
        HadithItem(
            hadithAr = "«إِنَّ بَيْنَ الرَّجُلِ وَبَيْنَ الشِّرْكِ وَالْكُفْرِ تَرْكَ الصَّلَاةِ»",
            narratorAr = "رواه مسلم عن جابر بن عبد الله رضي الله عنه",
            textEn = "Between a person and disbelief/polytheism lies the abandonment of prayer."
        ),
        HadithItem(
            hadithAr = "«مَنْ غَدَا إِلَى الْمَسْجِدِ أَوْ رَاحَ، أَعَدَّ اللَّهُ لَهُ فِي الْجَنَّةِ نُزُلًا كُلَّمَا غَدَا أَوْ رَاحَ»",
            narratorAr = "متفق عليه عن أبي هريرة رضي الله عنه",
            textEn = "Whoever goes to the mosque in the morning or evening, Allah prepares for him a hospitable residence in Paradise each time."
        ),
        HadithItem(
            hadithAr = "«صَلَاةُ الْجَمَاعَةِ تَفْضُلُ صَلَاةَ الْفَذِّ بِسَبْعٍ وَعِشْرِينَ دَرَجَةً»",
            narratorAr = "متفق عليه عن ابن عمر رضي الله عنهما",
            textEn = "Congregational prayer surpasses prayer alone by twenty-seven degrees."
        ),
        HadithItem(
            hadithAr = "«مَنْ صَلَّى لِلَّهِ ثِنْتَيْ عَشْرَةَ رَكْعَةً فِي يَوْمٍ وَلَيْلَةٍ، بُنِيَ لَهُ بِهِنَّ بَيْتٌ فِي الْجَنَّةِ»",
            narratorAr = "رواه مسلم عن أم حبيبة رضي الله عنها",
            textEn = "Whoever prays twelve Sunnah Rak'ahs voluntarily in a day and night, a house will be built for him in Paradise."
        ),
        HadithItem(
            hadithAr = "«أَفْضَلُ الصَّلَاةِ بَعْدَ الْفَرِيضَةِ صَلَاةُ اللَّيْلِ، وَأَفْضَلُ الصِّيَامِ بَعْدَ رَمَضَانَ شَهْرُ اللَّهِ الْمُحَرَّمُ»",
            narratorAr = "رواه مسلم عن أبي هريرة رضي الله عنه",
            textEn = "The best prayer after the obligatory prayers is the night prayer (Tahajjud)."
        ),
        HadithItem(
            hadithAr = "«يَتَعَاقَبُونَ فِيكُمْ مَلَائِكَةٌ بِاللَّيْلِ وَمَلَائِكَةٌ بِالنَّهَارِ، وَيَجْتَمِعُونَ فِي صَلَاةِ الْفَجْرِ وَصَلَاةِ الْعَصْرِ، ثُمَّ يَعْرُجُ الَّذِينَ بَاتُوا فِيكُمْ، فَيَسْأَلُهُمْ وَهُوَ أَعْلَمُ بِهِمْ: كَيْفَ تَرَكْتُمْ عِبَادِي؟ فَيَقُولُونَ: تَرَكْنَاهُمْ وَهُمْ يُصَلُّونَ، وَأَتَيْنَاهُمْ وَهُمْ يُصَلُّونَ»",
            narratorAr = "متفق عليه عن أبي هريرة رضي الله عنه",
            textEn = "Angels take turns among you by night and day, congregating at Fajr and Asr prayers to testify of your worship."
        ),
        HadithItem(
            hadithAr = "«بَشِّرِ الْمَشَّائِينَ فِي الظُّلَمِ إِلَى الْمَسَاجِدِ بِالنُّورِ التَّامِّ يَوْمَ الْقِيَامَةِ»",
            narratorAr = "رواه أبو داود والترمذي عن بريدة رضي الله عنه",
            textEn = "Give glad tidings to those who walk to the mosques in the dark of complete and perfect light on the Day of Resurrection."
        ),
        HadithItem(
            hadithAr = "«الدُّعَاءُ لَا يُرَدُّ بَيْنَ الْأَذَانِ وَالْإِقَامَةِ»",
            narratorAr = "رواه أبو داود والترمذي عن أنس بن مالك رضي الله عنه",
            textEn = "Supplication made between the Adhan and the Iqama is not rejected."
        ),
        HadithItem(
            hadithAr = "«خَيْرُ يَوْمٍ طَلَعَتْ عَلَيْهِ الشَّمْسُ يَوْمُ الْجُمُعَةِ: فِيهِ خُلِقَ آدَمُ، وَفِيهِ أُدْخِلَ الْجَنَّةَ، وَفِيهِ أُخْرِجَ مِنْهَا، وَلَا تَقُومُ السَّاعَةُ إِلَّا فِي يَوْمِ الْجُمُعَةِ»",
            narratorAr = "رواه مسلم عن أبي هريرة رضي الله عنه",
            textEn = "The best day on which the sun has risen is Friday; therein Adam was created, entered Paradise, and therein the Hour will be established."
        ),
        HadithItem(
            hadithAr = "«مَنْ غَسَّلَ يَوْمَ الْجُمُعَةِ وَاغْتَسَلَ، ثُمَّ بَكَّرَ وَابْتَكَرَ، وَمَشَى وَلَمْ يَرْكَبْ، وَدَنَا مِنَ الْإِمَامِ فَاسْتَمَعَ وَلَمْ يَلْغُ، كَانَ لَهُ بِكُلِّ خُطْوَةٍ عَمَلُ سَنَةٍ أَجْرُ صِيَامِهَا وَقِيَامِهَا»",
            narratorAr = "رواه أحمد وأصحاب السنن عن أوس بن أوس الثقفي رضي الله عنه",
            textEn = "Whoever purifies himself on Friday, comes early, walks, listens attentively without vanity, has for every step the reward of a year's fasting and night prayer."
        ),
        HadithItem(
            hadithAr = "«مَنْ قَالَ: دَبَرَ كُلِّ صَلَاةٍ: سُبْحَانَ اللهِ ثَلَاثًا وَثَلَاثِينَ، وَالْحَمْدُ لِلَّهِ ثَلَاثًا وَثَلَاثِينَ، وَاللهُ أَكْبَرُ ثَلَاثًا وَثَلَاثِينَ، فَتِلْكَ تِسْعَةٌ وَتِسْعُونَ، وَقَالَ تَمَامَ الْمِائَةِ: لَا إِلَهَ إِلَّا اللهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ؛ غُفِرَتْ خَطَايَاهُ وَإِنْ كَانَتْ مِثْلَ زَبَدِ الْبَحْرِ»",
            narratorAr = "رواه مسلم عن أبي هريرة رضي الله عنه",
            textEn = "Whoever glorifies Allah 33 times, praises Him 33 times, exalts Him 33 times after prayer and completes 100 with Tawheed, his sins are forgiven even if like the foam of the sea."
        ),
        HadithItem(
            hadithAr = "«مَنْ قَرَأَ آيَةَ الْكُرْسِيِّ دُبُرَ كُلِّ صَلَاةٍ مَكْتُوبَةٍ، لَمْ يَمْنَعْهُ مِنْ دُخُولِ الْجَنَّةِ إِلَّا أَنْ يَمُوتَ»",
            narratorAr = "رواه النسائي وابن حبان عن أبي أمامة الباهلي رضي الله عنه",
            textEn = "Whoever recites Ayat Al-Kursi after every obligatory prayer, nothing stands between him and entering Paradise except death."
        ),
        // 21-80: جوامع الكلم والأحاديث النبوية الشريفة للمشاركة والتدبر
        HadithItem(
            hadithAr = "«كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ»",
            narratorAr = "متفق عليه عن أبي هريرة رضي الله عنه",
            textEn = "Two words are light on the tongue, heavy on the Scale, and beloved to the Most Merciful: SubhanAllahi wa bihamdihi, SubhanAllahil-Adheem."
        ),
        HadithItem(
            hadithAr = "«مَنْ قَالَ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، فِي يَوْمٍ مِائَةَ مَرَّةٍ، حُطَّتْ خَطَايَاهُ وَإِنْ كَانَتْ مِثْلَ زَبَدِ الْبَحْرِ»",
            narratorAr = "متفق عليه عن أبي هريرة رضي الله عنه",
            textEn = "Whoever says 'SubhanAllahi wa bihamdihi' 100 times a day, his sins will be wiped away even if they are like the foam of the sea."
        ),
        HadithItem(
            hadithAr = "«لَأَنْ أَقُولَ: سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلَا إِلَهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ، أَحَبُّ إِلَيَّ مِمَّا طَلَعَتْ عَلَيْهِ الشَّمْسُ»",
            narratorAr = "رواه مسلم عن أبي هريرة رضي الله عنه",
            textEn = "To say SubhanAllah, Alhamdulillah, La ilaha illa Allah, and Allahu Akbar is dearer to me than all that the sun rises upon."
        ),
        HadithItem(
            hadithAr = "«أَلَا أَدُلُّكَ عَلَى كَنْزٍ مِنْ كُنُوزِ الْجَنَّةِ؟ لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ»",
            narratorAr = "متفق عليه عن أبي موسى الأشعري رضي الله عنه",
            textEn = "Shall I not direct you to a treasure from the treasures of Paradise? 'La hawla wa la quwwata illa Billah.'"
        ),
        HadithItem(
            hadithAr = "«مَنْ صَلَّى عَلَيَّ صَلَاةً وَاحِدَةً، صَلَّى اللَّهُ عَلَيْهِ عَشْرَ صَلَوَاتٍ، وَحُطَّتْ عَنْهُ عَشْرُ خَطِيئَاتٍ، وَرُفِعَتْ لَهُ عَشْرُ دَرَجَاتٍ»",
            narratorAr = "رواه النسائي وأحمد عن أنس بن مالك رضي الله عنه",
            textEn = "Whoever sends blessings upon me once, Allah sends ten blessings upon him, erases ten sins, and raises him ten degrees."
        ),
        HadithItem(
            hadithAr = "«أَوْلَى النَّاسِ بِي يَوْمَ الْقِيَامَةِ أَكْثَرُهُمْ عَلَيَّ صَلَاةً»",
            narratorAr = "رواه الترمذي عن عبد الله بن مسعود رضي الله عنه",
            textEn = "The closest of people to me on the Day of Resurrection will be those who sent the most blessings upon me."
        ),
        HadithItem(
            hadithAr = "«إِنَّ مِنْ أَفْضَلِ أَيَّامِكُمْ يَوْمَ الْجُمُعَةِ، فَأَكْثِرُوا عَلَيَّ مِنَ الصَّلَاةِ فِيهِ، فَإِنَّ صَلَاتَكُمْ مَعْرُوضَةٌ عَلَيَّ»",
            narratorAr = "رواه أبو داود والنسائي عن أوس بن أوس رضي الله عنه",
            textEn = "Indeed among the best of your days is Friday, so send abundant blessings upon me in it, for your blessings are presented to me."
        ),
        HadithItem(
            hadithAr = "«مَنْ قَرَأَ سُورَةَ الْكَهْفِ فِي يَوْمِ الْجُمُعَةِ أَضَاءَ لَهُ مِنَ النُّورِ مَا بَيْنَ الْجُمُعَتَيْنِ»",
            narratorAr = "رواه الحاكم والبيهقي عن أبي سعيد الخدري رضي الله عنه",
            textEn = "Whoever recites Surah Al-Kahf on Friday, a light will shine for him between the two Fridays."
        ),
        HadithItem(
            hadithAr = "«فِي الْجُمُعَةِ سَاعَةٌ لَا يُوَافِقُهَا عَبْدٌ مُسْلِمٌ قَائِمٌ يُصَلِّي فَسَأَلَ اللَّهَ خَيْرًا إِلَّا أَعْطَاهُ إِيَّاهُ»",
            narratorAr = "متفق عليه عن أبي هريرة رضي الله عنه",
            textEn = "On Friday there is an hour during which no Muslim servant stands praying and asks Allah for good except that He grants it to him."
        ),
        HadithItem(
            hadithAr = "«اقْرَءُوا الْقُرْآنَ فَإِنَّهُ يَأْتِي يَوْمَ الْقِيَامَةِ شَفِيعًا لِأَصْحَابِهِ»",
            narratorAr = "رواه مسلم عن أبي أمامة الباهلي رضي الله عنه",
            textEn = "Recite the Quran, for on the Day of Resurrection it will come as an intercessor for its companions."
        ),
        HadithItem(
            hadithAr = "«خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ»",
            narratorAr = "رواه البخاري عن عثمان بن عفان رضي الله عنه",
            textEn = "The best of you are those who learn the Quran and teach it."
        ),
        HadithItem(
            hadithAr = "«الْمَاهِرُ بِالْقُرْآنِ مَعَ السَّفَرَةِ الْكِرَامِ الْبَرَرَةِ، وَالَّذِي يَقْرَأُ الْقُرْآنَ وَيَتَتَعْتَعُ فِيهِ وَهُوَ عَلَيْهِ شَاقٌّ لَهُ أَجْرَانِ»",
            narratorAr = "متفق عليه عن عائشة رضي الله عنها",
            textEn = "The one proficient in the Quran is with the noble, righteous scribe-angels; and the one who recites it with difficulty has a double reward."
        ),
        HadithItem(
            hadithAr = "«مَنْ قَرَأَ حَرْفًا مِنْ كِتَابِ اللَّهِ فَلَهُ بِهِ حَسَنَةٌ، وَالْحَسَنَةُ بِعَشْرِ أَمْثَالِهَا»",
            narratorAr = "رواه الترمذي عن عبد الله بن مسعود رضي الله عنه",
            textEn = "Whoever recites a letter from the Book of Allah will receive a good deed, and each good deed is multiplied by ten."
        ),
        HadithItem(
            hadithAr = "«مَثَلُ الَّذِي يَذْكُرُ رَبَّهُ وَالَّذِي لَا يَذْكُرُ رَبَّهُ، مَثَلُ الْحَيِّ وَالْمَيِّتِ»",
            narratorAr = "رواه البخاري عن أبي موسى الأشعري رضي الله عنه",
            textEn = "The example of the one who remembers his Lord and the one who does not remember his Lord is like that of the living and the dead."
        ),
        HadithItem(
            hadithAr = "«يَقُولُ اللَّهُ تَعَالَى: أَنَا عِنْدَ ظَنِّ عَبْدِي بِي، وَأَنَا مَعَهُ إِذَا ذَكَرَنِي، فَإِنْ ذَكَرَنِي فِي نَفْسِهِ ذَكَرْتُهُ فِي نَفْسِي، وَإِنْ ذَكَرَنِي فِي مَلَإٍ ذَكَرْتُهُ فِي مَلَإٍ خَيْرٍ مِنْهُمْ»",
            narratorAr = "متفق عليه عن أبي هريرة رضي الله عنه",
            textEn = "Allah Almighty says: I am as My servant thinks I am, and I am with him when he remembers Me."
        ),
        HadithItem(
            hadithAr = "«سَبَقَ الْمُفَرِّدُونَ، قَالُوا: وَمَا الْمُفَرِّدُونَ يَا رَسُولَ اللَّهِ؟ قَالَ: الذَّاكِرُونَ اللَّهَ كَثِيرًا وَالذَّاكِرَاتُ»",
            narratorAr = "رواه مسلم عن أبي هريرة رضي الله عنه",
            textEn = "The Mufarridun have gone ahead: the men and women who remember Allah abundantly."
        ),
        HadithItem(
            hadithAr = "«لَا يَزَالُ لِسَانُكَ رَطْبًا مِنْ ذِكْرِ اللَّهِ»",
            narratorAr = "رواه الترمذي وابن ماجه عن عبد الله بن بسر رضي الله عنه",
            textEn = "Let your tongue remain constantly moist with the remembrance of Allah."
        ),
        HadithItem(
            hadithAr = "«الدُّعَاءُ هُوَ الْعِبَادَةُ»",
            narratorAr = "رواه أبو داود والترمذي عن النعمان بن بشير رضي الله عنهما",
            textEn = "Supplication (Dua) is the very essence of worship."
        ),
        HadithItem(
            hadithAr = "«إِنَّ رَبَّكُمْ تَبَارَكَ وَتَعَالَى حَيِيٌّ كَرِيمٌ، يَسْتَحْيِي مِنْ عَبْدِهِ إِذَا رَفَعَ يَدَيْهِ إِلَيْهِ أَنْ يَرُدَّهُمَا صِفْرًا»",
            narratorAr = "رواه أبو داود والترمذي عن سلمان الفارسي رضي الله عنه",
            textEn = "Indeed your Lord is Modest and Generous; He would be shy to turn away His servant's raised hands empty."
        ),
        HadithItem(
            hadithAr = "«يَنْزِلُ رَبُّنَا تَبَارَكَ وَتَعَالَى كُلَّ لَيْلَةٍ إِلَى السَّمَاءِ الدُّنْيَا حِينَ يَبْقَى ثُلُثُ اللَّيْلِ الْآخِرُ، يَقُولُ: مَنْ يَدْعُونِي فَأَسْتَجِيبَ لَهُ؟ مَنْ يَسْأَلُنِي فَأُعْطِيَهُ؟ مَنْ يَسْتَغْفِرُنِي فَأَغْفِرَ لَهُ؟»",
            narratorAr = "متفق عليه عن أبي هريرة رضي الله عنه",
            textEn = "Our Lord descends every night to the lowest heaven in the last third of the night, saying: Who calls upon Me that I may answer him?"
        ),
        HadithItem(
            hadithAr = "«مَا مِنْ مُسْلِمٍ يَدْعُو بِدَعْوَةٍ لَيْسَ فِيهَا إِثْمٌ وَلَا قَطِيعَةُ رَحِمٍ، إِلَّا أَعْطَاهُ اللَّهُ بِهَا إِحْدَى ثَلَاثٍ: إِمَّا أَنْ تُعَجَّلَ لَهُ دَعْوَتُهُ، وَإِمَّا أَنْ يَدَّخِرَهَا لَهُ فِي الْآخِرَةِ، وَإِمَّا أَنْ يَصْرِفَ عَنْهُ مِنَ السُّوءِ مِثْلَهَا»",
            narratorAr = "رواه أحمد والحاكم عن أبي سعيد الخدري رضي الله عنه",
            textEn = "No Muslim makes a supplication free of sin or severing ties except that Allah grants him one of three blessings."
        ),
        HadithItem(
            hadithAr = "«دَعْوَةُ الْمَرْءِ الْمُسْلِمِ لِأَخِيهِ بِظَهْرِ الْغَيْبِ مُسْتَجَابَةٌ، عِنْدَ رَأْسِهِ مَلَكٌ مُوَكَّلٌ كُلَّمَا دَعَا لِأَخِيهِ بِخَيْرٍ قَالَ الْمَلَكُ الْمُوَكَّلُ بِهِ: آمِينَ وَلَكَ بِمِثْلٍ»",
            narratorAr = "رواه مسلم عن أبي الدرداء رضي الله عنه",
            textEn = "The supplication of a Muslim for his brother in his absence is answered; an angel says: 'Ameen, and for you the same.'"
        ),
        HadithItem(
            hadithAr = "«عَجَبًا لِأَمْرِ الْمُؤْمِنِ، إِنَّ أَمْرَهُ كُلَّهُ خَيْرٌ، وَلَيْسَ ذَاكَ لِأَحَدٍ إِلَّا لِلْمُؤْمِنِ: إِنْ أَصَابَتْهُ سَرَّاءُ شَكَرَ فَكَانَ خَيْرًا لَهُ، وَإِنْ أَصَابَتْهُ ضَرَّاءُ صَبَرَ فَكَانَ خَيْرًا لَهُ»",
            narratorAr = "رواه مسلم عن صهيب الرومي رضي الله عنه",
            textEn = "Wondrous is the affair of the believer, for all of his affair is good—if prosperity reaches him he is grateful, and if adversity strikes he is patient."
        ),
        HadithItem(
            hadithAr = "«مَا يُصِيبُ الْمُسْلِمَ مِنْ نَصَبٍ وَلَا وَصَبٍ وَلَا هَمٍّ وَلَا حُزْنٍ وَلَا أَذًى وَلَا غَمٍّ، حَتَّى الشَّوْكَةِ يُشَاكُهَا، إِلَّا كَفَّرَ اللَّهُ بِهَا مِنْ خَطَايَاهُ»",
            narratorAr = "متفق عليه عن أبي سعيد وأبي هريرة رضي الله عنهما",
            textEn = "No fatigue, illness, anxiety, sorrow, harm, or sadness afflicts a Muslim—even the prick of a thorn—except that Allah expiates some of his sins by it."
        ),
        HadithItem(
            hadithAr = "«مَنْ يُرِدِ اللَّهُ بِهِ خَيْرًا يُفَقِّهْهُ فِي الدِّينِ»",
            narratorAr = "متفق عليه عن معاوية بن أبي سفيان رضي الله عنهما",
            textEn = "Whoever Allah intends good for, He grants him deep understanding of the religion."
        ),
        HadithItem(
            hadithAr = "«مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا، سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ»",
            narratorAr = "رواه مسلم عن أبي هريرة رضي الله عنه",
            textEn = "Whoever treads a path in search of knowledge, Allah makes easy for him a path to Paradise."
        ),
        HadithItem(
            hadithAr = "«إِذَا مَاتَ الْإِنْسَانُ انْقَطَعَ عَنْهُ عَمَلُهُ إِلَّا مِنْ ثَلَاثَةٍ: إِلَّا مِنْ صَدَقَةٍ جَارِيَةٍ، أَوْ عِلْمٍ يُنْتَفَعُ بِهِ، أَوْ وَلَدٍ صَالِحٍ يَدْعُو لَهُ»",
            narratorAr = "رواه مسلم عن أبي هريرة رضي الله عنه",
            textEn = "When a person dies, his deeds come to an end except for three: ongoing charity, beneficial knowledge, or a righteous child who prays for him."
        ),
        HadithItem(
            hadithAr = "«مَنْ دَلَّ عَلَى خَيْرٍ فَلَهُ مِثْلُ أَجْرِ فَاعِلِهِ»",
            narratorAr = "رواه مسلم عن أبي مسعود الأنصاري رضي الله عنه",
            textEn = "Whoever guides someone to goodness will have a reward equal to the one who does it."
        ),
        HadithItem(
            hadithAr = "«اتَّقِ اللَّهَ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِّئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ»",
            narratorAr = "رواه الترمذي عن أبي ذر ومعاذ بن جبل رضي الله عنهما",
            textEn = "Fear Allah wherever you are, follow a bad deed with a good deed to erase it, and treat people with noble character."
        ),
        HadithItem(
            hadithAr = "«احْفَظِ اللَّهَ يَحْفَظْكَ، احْفَظِ اللَّهَ تَجِدْهُ تُجَاهَكَ، إِذَا سَأَلْتَ فَاسْأَلِ اللَّهَ، وَإِذَا اسْتَعَنْتَ فَاسْتَعِنْ بِاللَّهِ»",
            narratorAr = "رواه الترمذي عن ابن عباس رضي الله عنهما",
            textEn = "Be mindful of Allah and He will protect you. Be mindful of Allah and you will find Him before you."
        ),
        HadithItem(
            hadithAr = "«لَوْ أَنَّكُمْ كُنْتُمْ تَوَكَّلُونَ عَلَى اللَّهِ حَقَّ تَوَكُّلِهِ لَرُزِقْتُمْ كَمَا يُرْزَقُ الطَّيْرُ، تَغْدُو خِمَاصًا وَتَرُوحُ بِطَانًا»",
            narratorAr = "رواه الترمذي وأحمد عن عمر بن الخطاب رضي الله عنه",
            textEn = "If you were to rely upon Allah with true reliance, He would provide for you just as He provides for the birds: they go out hungry in the morning and return full in the evening."
        ),
        HadithItem(
            hadithAr = "«تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ»",
            narratorAr = "رواه الترمذي عن أبي ذر رضي الله عنه",
            textEn = "Your smiling in the face of your brother is charity."
        ),
        HadithItem(
            hadithAr = "«الْكَلِمَةُ الطَّيِّبَةُ صَدَقَةٌ، وَكُلُّ خُطْوَةٍ تَمْشِيهَا إِلَى الصَّلَاةِ صَدَقَةٌ»",
            narratorAr = "متفق عليه عن أبي هريرة رضي الله عنه",
            textEn = "A kind word is charity, and every step you take towards prayer is charity."
        ),
        HadithItem(
            hadithAr = "«مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ، وَمَا زَادَ اللَّهُ عَبْدًا بِعَفْوٍ إِلَّا عِزًّا، وَمَا تَوَاضَعَ أَحَدٌ لِلَّهِ إِلَّا رَفَعَهُ اللَّهُ»",
            narratorAr = "رواه مسلم عن أبي هريرة رضي الله عنه",
            textEn = "Charity never decreases wealth, Allah increases a servant in honor through forgiveness, and no one humbles himself for Allah except that Allah raises him."
        ),
        HadithItem(
            hadithAr = "«اتَّقُوا النَّارَ وَلَوْ بِشِقِّ تَمْرَةٍ، فَإِنْ لَمْ تَجِدُوا فَبِكَلِمَةٍ طَيِّبَةٍ»",
            narratorAr = "متفق عليه عن عدي بن حاتم رضي الله عنه",
            textEn = "Protect yourselves from the Fire even if with half a date in charity; and if you cannot find that, then with a kind word."
        ),
        HadithItem(
            hadithAr = "«صَنَائِعُ الْمَعْرُوفِ تَقِي مَصَارِعَ السُّوءِ، وَصَدَقَةُ السِّرِّ تُطْفِئُ غَضَبَ الرَّبِّ، وَصِلَةُ الرَّحِمِ تَزِيدُ فِي الْعُمُرِ»",
            narratorAr = "رواه الطبراني عن أم سلمة وأنس رضي الله عنهما",
            textEn = "Acts of kindness protect from evil endings, secret charity extinguishes the Lord's wrath, and maintaining family ties increases lifespan."
        ),
        HadithItem(
            hadithAr = "«أَحَبُّ النَّاسِ إِلَى اللَّهِ أَنْفَعُهُمْ لِلنَّاسِ، وَأَحَبُّ الْأَعْمَالِ إِلَى اللَّهِ سُرُورٌ تُدْخِلُهُ عَلَى مُسْلِمٍ، أَوْ تَكْشِفُ عَنْهُ كُرْبَةً»",
            narratorAr = "رواه الطبراني عن ابن عمر رضي الله عنهما",
            textEn = "The most beloved of people to Allah are those who are most beneficial to people, and the most beloved deed is bringing joy to a Muslim or relieving his distress."
        ),
        HadithItem(
            hadithAr = "«مَنْ نَفَّسَ عَنْ مُؤْمِنٍ كُرْبَةً مِنْ كُرَبِ الدُّنْيَا، نَفَّسَ اللَّهُ عَنْهُ كُرْبَةً مِنْ كُرَبِ يَوْمِ الْقِيَامَةِ، وَمَنْ يَسَّرَ عَلَى مُعْسِرٍ، يَسَّرَ اللَّهُ عَلَيْهِ فِي الدُّنْيَا وَالْآخِرَةِ، وَمَنْ سَتَرَ مُسْلِمًا، سَتَرَهُ اللَّهُ فِي الدُّنْيَا وَالْآخِرَةِ، وَاللَّهُ فِي عَوْنِ الْعَبْدِ مَا كَانَ الْعَبْدُ فِي عَوْنِ أَخِيهِ»",
            narratorAr = "رواه مسلم عن أبي هريرة رضي الله عنه",
            textEn = "Whoever relieves a believer's worldly distress, Allah will relieve his distress on the Day of Resurrection; and Allah is helping the servant as long as the servant is helping his brother."
        ),
        HadithItem(
            hadithAr = "«الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ، ارْحَمُوا مَنْ فِي الْأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ»",
            narratorAr = "رواه أبو داود والترمذي عن عبد الله بن عمرو رضي الله عنهما",
            textEn = "The merciful are shown mercy by the Most Merciful. Be merciful to those on the earth, and the One above the heavens will have mercy upon you."
        ),
        HadithItem(
            hadithAr = "«لَا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ»",
            narratorAr = "متفق عليه عن أنس بن مالك رضي الله عنه",
            textEn = "None of you truly believes until he loves for his brother what he loves for himself."
        ),
        HadithItem(
            hadithAr = "«الْمُسْلِمُ مَنْ سَلِمَ الْمُسْلِمُونَ مِنْ لِسَانِهِ وَيَدِهِ»",
            narratorAr = "متفق عليه عن عبد الله بن عمرو رضي الله عنهما",
            textEn = "A true Muslim is the one from whose tongue and hand other Muslims are safe."
        ),
        HadithItem(
            hadithAr = "«إِنَّمَا بُعِثْتُ لِأُتَمِّمَ صَالِحَ الْأَخْلَاقِ»",
            narratorAr = "رواه أحمد والبخاري في الأدب المفرد عن أبي هريرة رضي الله عنه",
            textEn = "I have only been sent to perfect noble character."
        ),
        HadithItem(
            hadithAr = "«إِنَّ مِنْ أَحَبِّكُمْ إِلَيَّ وَأَقْرَبِكُمْ مِنِّي مَجْلِسًا يَوْمَ الْقِيَامَةِ أَحَاسِنَكُمْ أَخْلَاقًا»",
            narratorAr = "رواه الترمذي عن جابر بن عبد الله رضي الله عنهما",
            textEn = "Indeed the dearest of you to me and the closest to me in assembly on the Day of Resurrection are those of you with the best character."
        ),
        HadithItem(
            hadithAr = "«مَا مِنْ شَيْءٍ أَثْقَلُ فِي مِيزَانِ الْمُؤْمِنِ يَوْمَ الْقِيَامَةِ مِنْ خُلُقٍ حَسَنٍ»",
            narratorAr = "رواه أبو داود والترمذي عن أبي الدرداء رضي الله عنه",
            textEn = "Nothing is heavier on the believer's Scale on the Day of Resurrection than good character."
        ),
        HadithItem(
            hadithAr = "«لَيْسَ الشَّدِيدُ بِالصُّرَعَةِ، إِنَّمَا الشَّدِيدُ الَّذِي يَمْلِكُ نَفْسَهُ عِنْدَ الْغَضَبِ»",
            narratorAr = "متفق عليه عن أبي هريرة رضي الله عنه",
            textEn = "The strong person is not the one who overcomes people by his strength, but the strong is the one who controls himself while in anger."
        ),
        HadithItem(
            hadithAr = "«إِنَّ الرِّفْقَ لَا يَكُونُ فِي شَيْءٍ إِلَّا زَانَهُ، وَلَا يُنْزَعُ مِنْ شَيْءٍ إِلَّا شَانَهُ»",
            narratorAr = "رواه مسلم عن عائشة رضي الله عنها",
            textEn = "Gentleness is not in anything except that it adorns it, and it is not removed from anything except that it mars it."
        ),
        HadithItem(
            hadithAr = "«يَسِّرُوا وَلَا تُعَسِّرُوا، وَبَشِّرُوا وَلَا تُنَفِّرُوا»",
            narratorAr = "متفق عليه عن أنس بن مالك رضي الله عنه",
            textEn = "Make things easy and do not make them difficult; give glad tidings and do not drive people away."
        ),
        HadithItem(
            hadithAr = "«إِنَّمَا الْأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى»",
            narratorAr = "متفق عليه عن عمر بن الخطاب رضي الله عنه",
            textEn = "Deeds are only judged by intentions, and every person will have only what they intended."
        ),
        HadithItem(
            hadithAr = "«إِنَّ اللَّهَ لَا يَنْظُرُ إِلَى صُوَرِكُمْ وَأَمْوَالِكُمْ، وَلَكِنْ يَنْظُرُ إِلَى قُلُوبِكُمْ وَأَعْمَالِكُمْ»",
            narratorAr = "رواه مسلم عن أبي هريرة رضي الله عنه",
            textEn = "Indeed Allah does not look at your outward appearance or your wealth, rather He looks at your hearts and your deeds."
        ),
        HadithItem(
            hadithAr = "«أَحَبُّ الْأَعْمَالِ إِلَى اللَّهِ تَعَالَى أَدْوَمُهَا وَإِنْ قَلَّ»",
            narratorAr = "متفق عليه عن عائشة رضي الله عنها",
            textEn = "The most beloved of deeds to Allah are the most consistent of them, even if they are small."
        ),
        HadithItem(
            hadithAr = "«اغْتَنِمْ خَمْسًا قَبْلَ خَمْسٍ: شَبَابَكَ قَبْلَ هَرَمِكَ، وَصِحَّتَكَ قَبْلَ سَقَمِكَ، وَغِنَاكَ قَبْلَ فَقْرِكَ، وَفَرَاغَكَ قَبْلَ شُغْلِكَ، وَحَيَاتَكَ قَبْلَ مَوْتِكَ»",
            narratorAr = "رواه الحاكم والبيهقي عن ابن عباس رضي الله عنهما",
            textEn = "Take advantage of five before five: your youth before your old age, your health before your sickness, your wealth before your poverty, your free time before your busyness, and your life before your death."
        ),
        HadithItem(
            hadithAr = "«نِعْمَتَانِ مَغْبُونٌ فِيهِمَا كَثِيرٌ مِنَ النَّاسِ: الصِّحَّةُ وَالْفَرَاغُ»",
            narratorAr = "رواه البخاري عن ابن عباس رضي الله عنهما",
            textEn = "There are two blessings which many people waste: health and free time."
        ),
        HadithItem(
            hadithAr = "«مَنْ أَصْبَحَ مِنْكُمْ آمِنًا فِي سِرْبِهِ، مُعَافًى فِي جَسَدِهِ، عِنْدَهُ قُوتُ يَوْمِهِ، فَكَأَنَّمَا حِيزَتْ لَهُ الدُّنْيَا»",
            narratorAr = "رواه الترمذي وابن ماجه عن عبيد الله بن محصن رضي الله عنه",
            textEn = "Whoever wakes up secure in his home, healthy in his body, possessing provision for his day, it is as though the whole world has been gathered for him."
        ),
        HadithItem(
            hadithAr = "«قَدْ أَفْلَحَ مَنْ أَسْلَمَ، وَرُزِقَ كَفَافًا، وَقَنَّعَهُ اللَّهُ بِمَا آتَاهُ»",
            narratorAr = "رواه مسلم عن عبد الله بن عمرو رضي الله عنهما",
            textEn = "Successful indeed is the one who embraces Islam, is granted sufficient provision, and Allah makes him content with what He has given him."
        ),
        HadithItem(
            hadithAr = "«انْظُرُوا إِلَى مَنْ أَسْفَلَ مِنْكُمْ، وَلَا تَنْظُرُوا إِلَى مَنْ هُوَ فَوْقَكُمْ، فَهُوَ أَجْدَرُ أَنْ لَا تَزْدَرُوا نِعْمَةَ اللَّهِ عَلَيْكُمْ»",
            narratorAr = "متفق عليه عن أبي هريرة رضي الله عنه",
            textEn = "Look at those who have less than you in worldly matters, not those above you, so that you do not belittle Allah's favors upon you."
        ),
        HadithItem(
            hadithAr = "«مَنْ صَامَ يَوْمًا فِي سَبِيلِ اللَّهِ بَعَّدَ اللَّهُ وَجْهَهُ عَنِ النَّارِ سَبْعِينَ خَرِيفًا»",
            narratorAr = "متفق عليه عن أبي سعيد الخدري رضي الله عنه",
            textEn = "Whoever fasts a single day for the sake of Allah, Allah will distance his face from the Hellfire by seventy years."
        ),
        HadithItem(
            hadithAr = "«تُعْرَضُ الْأَعْمَالُ يَوْمَ الِاثْنَيْنِ وَالْخَمِيسِ، فَأُحِبُّ أَنْ يُعْرَضَ عَمَلِي وَأَنَا صَائِمٌ»",
            narratorAr = "رواه الترمذي والنسائي عن أبي هريرة رضي الله عنه",
            textEn = "Deeds are presented on Mondays and Thursdays, so I love that my deeds be presented while I am fasting."
        ),
        HadithItem(
            hadithAr = "«لِلصَّائِمِ فَرْحَتَانِ يَفْرَحُهُمَا: إِذَا أَفْطَرَ فَرِحَ، وَإِذَا لَقِيَ رَبَّهُ فَرِحَ بِصَوْمِهِ»",
            narratorAr = "متفق عليه عن أبي هريرة رضي الله عنه",
            textEn = "The fasting person has two moments of joy: when he breaks his fast he rejoices, and when he meets his Lord he rejoices in his fasting."
        ),
        HadithItem(
            hadithAr = "«تَسَحَّرُوا فَإِنَّ فِي السَّحُورِ بَرَكَةً»",
            narratorAr = "متفق عليه عن أنس بن مالك رضي الله عنه",
            textEn = "Partake of Suhoor (the pre-dawn meal), for indeed in Suhoor there is blessing."
        ),
        HadithItem(
            hadithAr = "«أَوْصَانِي خَلِيلِي ﷺ بِثَلَاثٍ: صِيَامِ ثَلَاثَةِ أَيَّامٍ مِنْ كُلِّ شَهْرٍ، وَرَكْعَتَيِ الضُّحَى، وَأَنْ أُوتِرَ قَبْلَ أَنْ أَنَامَ»",
            narratorAr = "متفق عليه عن أبي هريرة رضي الله عنه",
            textEn = "My beloved friend ﷺ advised me to do three things: fast three days every month, pray two Rak'ahs of Duha, and pray Witr before sleeping."
        ),
        HadithItem(
            hadithAr = "«أَفْشُوا السَّلَامَ، وَأَطْعِمُوا الطَّعَامَ، وَصِلُوا الْأَرْحَامَ، وَصَلُّوا بِاللَّيْلِ وَالنَّاسُ نِيَامٌ، تَدْخُلُوا الْجَنَّةَ بِسَلَامٍ»",
            narratorAr = "رواه الترمذي وابن ماجه عن عبد الله بن سلام رضي الله عنه",
            textEn = "Spread peace, feed people, maintain kinship ties, and pray at night while people are sleeping, and you will enter Paradise in peace."
        ),
        HadithItem(
            hadithAr = "«كُلُّ أُمَّتِي يَدْخُلُونَ الْجَنَّةَ إِلَّا مَنْ أَبَى، قَالُوا: يَا رَسُولَ اللَّهِ وَمَنْ يَأْبَى؟ قَالَ: مَنْ أَطَاعَنِي دَخَلَ الْجَنَّةَ، وَمَنْ عَصَانِي فَقَدْ أَبَى»",
            narratorAr = "رواه البخاري عن أبي هريرة رضي الله عنه",
            textEn = "All of my Ummah will enter Paradise except those who refuse: whoever obeys me will enter Paradise."
        ),
        HadithItem(
            hadithAr = "«مَنْ أَحَبَّ لِقَاءَ اللَّهِ أَحَبَّ اللَّهُ لِقَاءَهُ»",
            narratorAr = "متفق عليه عن عبادة بن الصامت وعائشة رضي الله عنهما",
            textEn = "Whoever loves to meet Allah, Allah loves to meet him."
        ),
        HadithItem(
            hadithAr = "«وَاللَّهِ إِنِّي لَأَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ فِي الْيَوْمِ أَكْثَرَ مِنْ سَبْعِينَ مَرَّةً»",
            narratorAr = "رواه البخاري عن أبي هريرة رضي الله عنه",
            textEn = "By Allah, I seek forgiveness from Allah and repent to Him more than seventy times a day."
        ),
        HadithItem(
            hadithAr = "«طُوبَى لِمَنْ وَجَدَ فِي صَحِيفَتِهِ اسْتِغْفَارًا كَثِيرًا»",
            narratorAr = "رواه ابن ماجه عن عبد الله بن بسر رضي الله عنه",
            textEn = "Glad tidings to the one who finds abundant seeking of forgiveness in his record of deeds."
        ),
        HadithItem(
            hadithAr = "«اللَّهُ أَفْرَحُ بِتَوْبَةِ عَبْدِهِ مِنْ أَحَدِكُمْ سَقَطَ عَلَى بَعِيرِهِ وَقَدْ أَضَلَّهُ فِي أَرْضِ فَلَاةٍ»",
            narratorAr = "متفق عليه عن أنس بن مالك رضي الله عنه",
            textEn = "Allah rejoices more over the repentance of His servant than one of you who finds his lost camel in a barren desert."
        ),
        HadithItem(
            hadithAr = "«إِنَّ اللَّهَ يَبْسُطُ يَدَهُ بِاللَّيْلِ لِيَتُوبَ مُسِيءُ النَّهَارِ، وَيَبْسُطُ يَدَهُ بِالنَّهَارِ لِيَتُوبَ مُسِيءُ اللَّيْلِ، حَتَّى تَطْلُعَ الشَّمْسُ مِنْ مَغْرِبِهَا»",
            narratorAr = "رواه مسلم عن أبي موسى الأشعري رضي الله عنه",
            textEn = "Indeed Allah stretches out His Hand by night to accept the repentance of the one who sinned by day, and stretches out His Hand by day to accept the repentance of the one who sinned by night."
        ),
        HadithItem(
            hadithAr = "«كُلُّ ابْنِ آدَمَ خَطَّاءٌ، وَخَيْرُ الْخَطَّائِينَ التَّوَّابُونَ»",
            narratorAr = "رواه الترمذي وابن ماجه عن أنس بن مالك رضي الله عنه",
            textEn = "Every son of Adam makes mistakes, and the best of those who make mistakes are those who constantly repent."
        ),
        HadithItem(
            hadithAr = "«رِضَى الرَّبِّ فِي رِضَى الْوَالِدِ، وَسَخَطُ الرَّبِّ فِي سَخَطِ الْوَالِدِ»",
            narratorAr = "رواه الترمذي عن عبد الله بن عمرو رضي الله عنهما",
            textEn = "The pleasure of the Lord lies in the pleasure of the parent, and the displeasure of the Lord lies in the displeasure of the parent."
        ),
        HadithItem(
            hadithAr = "«مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الْآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ»",
            narratorAr = "متفق عليه عن أبي هريرة رضي الله عنه",
            textEn = "Whoever believes in Allah and the Last Day, let him speak good or remain silent."
        ),
        HadithItem(
            hadithAr = "«مِنْ حُسْنِ إِسْلَامِ الْمَرْءِ تَرْكُهُ مَا لَا يَعْنِيهِ»",
            narratorAr = "رواه الترمذي وابن ماجه عن أبي هريرة رضي الله عنه",
            textEn = "Part of the perfection of a person's Islam is his leaving alone that which does not concern him."
        ),
        HadithItem(
            hadithAr = "«الْمُؤْمِنُ الْقَوِيُّ خَيْرٌ وَأَحَبُّ إِلَى اللَّهِ مِنَ الْمُؤْمِنِ الضَّعِيفِ، وَفِي كُلٍّ خَيْرٌ، احْرِصْ عَلَى مَا يَنْفَعُكَ، وَاسْتَعِنْ بِاللَّهِ وَلَا تَعْجَزْ»",
            narratorAr = "رواه مسلم عن أبي هريرة رضي الله عنه",
            textEn = "The strong believer is better and more beloved to Allah than the weak believer, while there is good in both. Strive for that which benefits you, seek help from Allah, and do not give up."
        )
    )
    }

    val SPIRITUAL_WISDOMS: List<SpiritualWisdomItem> by lazy {
        listOf(
        SpiritualWisdomItem(
            textAr = "الصلاة هي معراج الروح ومرفأ الطمأنينة؛ إذا ضاقت بك دروب الدنيا فافرش سجادتك وقُل: يا الله.",
            authorOrSourceAr = "درر السلف الصالح",
            textEn = "Prayer is the ascension of the soul and the harbor of serenity; when worldly paths constrict, spread your prayer mat and whisper: O Allah."
        ),
        SpiritualWisdomItem(
            textAr = "قال ابن القيم رحمه الله: الصلاة مجلبة للرزق، حافظة للصحة، دافعة للأذى، مطردة للأدواء، مقوية للقلب، مبيضة للوجه، مفرحة للنفس، مذهبة للكسل.",
            authorOrSourceAr = "الإمام ابن قيم الجوزية",
            textEn = "Imam Ibn Al-Qayyim: Prayer attracts provision, guards health, dispels harm, drives away ailments, strengthens the heart, brightens the face, and gladdens the soul."
        ),
        SpiritualWisdomItem(
            textAr = "كان النبي ﷺ إذا حزبه أمرٌ أو أهمّه شيء فزع إلى الصلاة وقال: «أَرِحْنَا بِهَا يَا بِلَالُ».",
            authorOrSourceAr = "سنة المصطفى ﷺ",
            textEn = "Whenever the Prophet ﷺ was grieved by an affair, he hastened to prayer and said: 'Comfort us with it, O Bilal.'"
        ),
        SpiritualWisdomItem(
            textAr = "من حافظ على صلاته خاشعاً، أصلح الله له قلبه، وبارك في وقته، وقضى حوائجه، وسدد خطاه.",
            authorOrSourceAr = "حكمة إيمانية",
            textEn = "Whoever guards their prayer submissively, Allah mends their heart, blesses their time, fulfills their needs, and guides their steps."
        ),
        SpiritualWisdomItem(
            textAr = "قال الحسن البصري: يا ابن آدم، أي شيء يعز عليك من دينك إذا هانت عليك صلاتك، وأنت أول ما تسأل عنها يوم القيامة؟",
            authorOrSourceAr = "الإمام الحسن البصري",
            textEn = "Al-Hasan Al-Basri: O son of Adam, what will be dear to you of your religion if your prayer becomes trivial to you, when it is the very first thing you are questioned about?"
        ),
        SpiritualWisdomItem(
            textAr = "الوقت الذي تقضيه بين الأذان والإقامة هو كنز السائلين؛ فلا تفرط فيه بدعاء خاشع لدنياك وآخرتك.",
            authorOrSourceAr = "نفحات الاستجابة",
            textEn = "The sacred time between the Adhan and Iqama is the treasury of supplicants; seize it with heartfelt prayers for your world and Hereafter."
        ),
        // عبارات وأدعية ومأثورات للمشاركة (70+ عبارة مباركة)
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ اجْعَلْ لَنَا مِنْ كُلِّ هَمٍّ فَرَجًا، وَمِنْ كُلِّ ضِيقٍ مَخْرَجًا، وَمِنْ كُلِّ بَلَاءٍ عَافِيَةً، وَارْزُقْنَا مِنْ حَيْثُ لَا نَحْتَسِبُ.",
            authorOrSourceAr = "دعاء الفرج والرزق",
            textEn = "O Allah, make for us from every worry a relief, from every hardship a way out, from every trial wellbeing, and provide for us from where we do not expect."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى.",
            authorOrSourceAr = "صحيح مسلم • دعاء نبوي",
            textEn = "O Allah, I ask You for guidance, piety, chastity, and self-sufficiency."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ، اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي دِينِي وَدُنْيَايَ وَأَهْلِي وَمَالِي.",
            authorOrSourceAr = "سنن أبي داود • أذكار الصباح والمساء",
            textEn = "O Allah, I ask You for pardon and well-being in my religion, my worldly affairs, my family, and my wealth."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ اسْتُرْ عَوْرَاتِي، وَآمِنْ رَوْعَاتِي، وَاحْفَظْنِي مِنْ بَيْنِ يَدَيَّ وَمِنْ خَلْفِي، وَعَنْ يَمِينِي وَعَنْ شِمَالِي، وَمِنْ فَوْقِي.",
            authorOrSourceAr = "دعاء الحفظ والأمان النبوي",
            textEn = "O Allah, conceal my faults, calm my fears, and protect me from before me, behind me, on my right, on my left, and from above me."
        ),
        SpiritualWisdomItem(
            textAr = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ، وَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ.",
            authorOrSourceAr = "المستدرك وسنن النسائي • دعاء الكرب",
            textEn = "O Ever-Living, O Sustainer, in Your mercy I seek relief; set right all of my affairs and do not leave me to myself for the blink of an eye."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ.",
            authorOrSourceAr = "سنن الترمذي • دعاء قضاء الدين والغنى",
            textEn = "O Allah, suffice me with what You have made lawful against what You have made unlawful, and enrich me by Your grace so that I need none besides You."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْجُبْنِ وَالْبُخْلِ، وَضَلَعِ الدَّيْنِ وَغَلَبَةِ الرِّجَالِ.",
            authorOrSourceAr = "صحيح البخاري • دعاء نبوي",
            textEn = "O Allah, I seek refuge in You from worry and grief, incapacity and laziness, cowardice and miserliness, and the burden of debt."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ آتِ نَفْسِي تَقْوَاهَا، وَزَكِّهَا أَنْتَ خَيْرُ مَنْ زَكَّاهَا، أَنْتَ وَلِيُّهَا وَمَوْلَاهَا.",
            authorOrSourceAr = "صحيح مسلم • دعاء تزكية النفس",
            textEn = "O Allah, grant my soul its piety and purify it, for You are the best to purify it; You are its Protector and Guardian."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا.",
            authorOrSourceAr = "سنن ابن ماجه • دعاء الصباح",
            textEn = "O Allah, I ask You for beneficial knowledge, pure provision, and accepted deeds."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ إِنِّي أَسْأَلُكَ حُبَّكَ، وَحُبَّ مَنْ يُحِبُّكَ، وَالْعَمَلَ الَّذِي يُبَلِّغُنِي حُبَّكَ.",
            authorOrSourceAr = "سنن الترمذي • دعاء المحبة الإلهية",
            textEn = "O Allah, I ask You for Your love, the love of those who love You, and the deeds that bring me closer to Your love."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ إِنَّكَ عَفُوٌّ كَرِيمٌ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي.",
            authorOrSourceAr = "سنن الترمذي • دعاء ليلة القدر والفرج",
            textEn = "O Allah, indeed You are Pardoning and Generous; You love pardon, so pardon me."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ اغْفِرْ لِي ذَنْبِي كُلَّهُ، دِقَّهُ وَجِلَّهُ، وَأَوَّلَهُ وَآخِرَهُ، وَعَلَانِيَتَهُ وَسِرَّهُ.",
            authorOrSourceAr = "صحيح مسلم • دعاء السجود الجامع",
            textEn = "O Allah, forgive me all my sins, great and small, first and last, open and secret."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ أَحْسِنْ عَاقِبَتَنَا فِي الْأُمُورِ كُلِّهَا، وَأَجِرْنَا مِنْ خِزْيِ الدُّنْيَا وَعَذَابِ الْآخِرَةِ.",
            authorOrSourceAr = "مسند أحمد • دعاء حسن العاقبة",
            textEn = "O Allah, make our outcome good in all affairs, and protect us from disgrace in this world and punishment in the Hereafter."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ لَا سَهْلَ إِلَّا مَا جَعَلْتَهُ سَهْلًا، وَأَنْتَ تَجْعَلُ الْحَزْنَ إِذَا شِئْتَ سَهْلًا.",
            authorOrSourceAr = "صحيح ابن حبان • دعاء تيسير الأمور",
            textEn = "O Allah, nothing is easy except what You make easy, and You make difficulty easy if You will."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ رَحْمَتَكَ أَرْجُو فَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ، وَأَصْلِحْ لِي شَأْنِي كُلَّهُ، لَا إِلَهَ إِلَّا أَنْتَ.",
            authorOrSourceAr = "سنن أبي داود • دعاء المكروب",
            textEn = "O Allah, it is Your mercy that I hope for, so do not leave me in charge of my affairs even for a blink of an eye."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنَ الْخَيْرِ كُلِّهِ عَاجِلِهِ وَآجِلِهِ مَا عَلِمْتُ مِنْهُ وَمَا لَمْ أَعْلَمْ، وَأَعُوذُ بِكَ مِنَ الشَّرِّ كُلِّهِ عَاجِلِهِ وَآجِلِهِ.",
            authorOrSourceAr = "سنن ابن ماجه • أجمع الدعاء",
            textEn = "O Allah, I ask You for all good, both sooner and later, what I know of it and what I do not know."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الجَنَّةَ وَمَا قَرَّبَ إِلَيْهَا مِنْ قَوْلٍ أَوْ عَمَلٍ، وَأَعُوذُ بِكَ مِنَ النَّارِ وَمَا قَرَّبَ إِلَيْهَا مِنْ قَوْلٍ أَوْ عَمَلٍ.",
            authorOrSourceAr = "سنن ابن ماجه • دعاء نبوي جامع",
            textEn = "O Allah, I ask You for Paradise and every word or deed that brings one closer to it."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ اقْسِمْ لَنَا مِنْ خَشْيَتِكَ مَا تَحُولُ بِهِ بَيْنَنَا وَبَيْنَ مَعْصِيَتِكَ، وَمِنْ طَاعَتِكَ مَا تُبَلِّغُنَا بِهِ جَنَّتَكَ، وَمِنَ الْيَقِينِ مَا تُهَوِّنُ بِهِ عَلَيْنَا مَصَائِبَ الدُّنْيَا.",
            authorOrSourceAr = "سنن الترمذي • دعاء النبي ﷺ في مجلسه",
            textEn = "O Allah, apportion to us such fear of You as will come between us and disobedience to You, and such obedience as will bring us to Your Paradise."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ مَتِّعْنَا بِأَسْمَاعِنَا وَأَبْصَارِنَا وَقُوَّتِنَا مَا أَحْيَيْتَنَا، وَاجْعَلْهُ الْوَارِثَ مِنَّا.",
            authorOrSourceAr = "سنن الترمذي • دعاء العافية في البدن",
            textEn = "O Allah, grant us enjoyment of our hearing, our sight, and our strength as long as You keep us alive."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ اجْعَلِ الْقُرْآنَ الْعَظِيمَ رَبِيعَ قُلُوبِنَا، وَنُورَ صُدُورِنَا، وَجِلَاءَ أَحْزَانِنَا، وَذَهَابَ هُمُومِنَا وَغُمُومِنَا.",
            authorOrSourceAr = "مسند أحمد • دعاء القرآن العظيم",
            textEn = "O Allah, make the Great Quran the spring of our hearts, the light of our chests, the banisher of our sorrows, and the reliever of our distress."
        ),
        SpiritualWisdomItem(
            textAr = "ثِقْ بالله؛ فما من بابٍ يُغلق في وجهك إلا ويفتح الله لك بالصبر والدعاء أبواباً أوسع وأجمل مما تمنيت.",
            authorOrSourceAr = "رسالة تفاؤل ويقين",
            textEn = "Trust in Allah; no door closes before you except that Allah opens through patience and prayer doors wider and more beautiful than you wished."
        ),
        SpiritualWisdomItem(
            textAr = "لا تحمل همّ الغد؛ فإنّ الغد بيدِ من خلق الغد، وما قسمه الله لك سيأتيك ولو كان بين جبلين.",
            authorOrSourceAr = "حكمة التوكل على الله",
            textEn = "Do not carry the worry of tomorrow, for tomorrow is in the Hand of the One who created tomorrow."
        ),
        SpiritualWisdomItem(
            textAr = "كلّ التَأخيرات في حياتك ليست حرماناً، بل هي تدبيرٌ لطيف من ربٍّ عليم يختارُ لك الوقتَ الأنسب والعطاءَ الأكمل.",
            authorOrSourceAr = "تأملات في لطف الله",
            textEn = "Every delay in your life is not deprivation, but a gentle arrangement from an All-Knowing Lord choosing the best time for you."
        ),
        SpiritualWisdomItem(
            textAr = "إذا أردتَ أن تعرف مقامك عند الله، فانظر فيما أقامك؛ فإن شغلك بطاعته وذكره فابشر بقربه ورضوانه.",
            authorOrSourceAr = "ابن عطاء الله السكندري",
            textEn = "If you wish to know your standing with Allah, look at what He has engaged you with."
        ),
        SpiritualWisdomItem(
            textAr = "ربَّ ركعةٍ في جوف الليل لا يعلم بها إلا الله، بدّلتْ حالاً من الضيق إلى السعة، ومن الحزن إلى الفرح والسرور.",
            authorOrSourceAr = "أسرار قيام الليل",
            textEn = "Perhaps a single Rak'ah in the depths of the night known only to Allah transforms distress into ease and sorrow into joy."
        ),
        SpiritualWisdomItem(
            textAr = "الاستغفار وطنٌ للخائفين، وضمادٌ للمكلومين، ومفتاحٌ للأرزاق المغلقة؛ فأكثر من «أستغفر الله وأتوب إليه».",
            authorOrSourceAr = "نفحات الاستغفار",
            textEn = "Seeking forgiveness is a sanctuary for the fearful, a balm for the wounded, and a key to locked provisions."
        ),
        SpiritualWisdomItem(
            textAr = "الصلاة على النبي ﷺ نورٌ في الوجه، وانشراحٌ في الصدر، وبركةٌ في الرزق، وكفايةٌ للهموم، وغفرانٌ للذنوب.",
            authorOrSourceAr = "فضائل الصلاة على النبي ﷺ",
            textEn = "Sending blessings upon the Prophet ﷺ brings light to the face, peace to the chest, blessing in provision, and relief from worries."
        ),
        SpiritualWisdomItem(
            textAr = "قال الشافعي رحمه الله: أتهزأ بالدعاء وتزدريه • وما تدري بما صنع الدعاءُ • سهام الليل لا تخطي ولكن • لها أمدٌ وللأمد انقضاءُ.",
            authorOrSourceAr = "الإمام الشافعي رحمه الله",
            textEn = "Imam Ash-Shafi'i: The arrows of night prayer never miss their mark, though each has its appointed time."
        ),
        SpiritualWisdomItem(
            textAr = "قال ابن تيمية رحمه الله: إن في الدنيا جنة من لم يدخلها لم يدخل جنة الآخرة؛ وهي محبة الله وذكره والأنس به.",
            authorOrSourceAr = "شيخ الإسلام ابن تيمية",
            textEn = "In this world there is a paradise; whoever does not enter it will not enter the Paradise of the Hereafter: loving Allah and remembering Him."
        ),
        SpiritualWisdomItem(
            textAr = "قال ابن القيم رحمه الله: لو علم العبد كيف يدبر الله له أموره، لذاب قلبه محبةً لله، ولتوكل عليه حق التوكل.",
            authorOrSourceAr = "الإمام ابن القيم",
            textEn = "If a servant knew how gently Allah manages his affairs, his heart would melt out of love for Allah."
        ),
        SpiritualWisdomItem(
            textAr = "قال عمر بن الخطاب رضي الله عنه: إني لا أحمل همَّ الإجابة، وإنما أحمل همَّ الدعاء؛ فإذا أُلهمتُ الدعاء فإن الإجابة معه.",
            authorOrSourceAr = "الفاروق عمر بن الخطاب رضي الله عنه",
            textEn = "Umar ibn Al-Khattab: I do not worry about the response; I only care about being inspired to make Dua, for with inspiration comes the answer."
        ),
        SpiritualWisdomItem(
            textAr = "قال علي بن أبي طالب رضي الله عنه: كل متوقع آتٍ، فتوقع ما تتمنى، وأحسن الظن بربك الكريم.",
            authorOrSourceAr = "من روائع الحكم",
            textEn = "Maintain good thoughts about your Generous Lord and hope for His abundant grace."
        ),
        SpiritualWisdomItem(
            textAr = "قال الفضيل بن عياض: والله لو يئستَ من الخلق حتى لا تريد منهم شيئاً، لأعطاك مولاك كل ما تريد.",
            authorOrSourceAr = "الفضيل بن عياض رحمه الله",
            textEn = "Al-Fudayl ibn Iyad: If you detach your hope from creation and attach it solely to your Lord, He will grant you all that you seek."
        ),
        SpiritualWisdomItem(
            textAr = "القرآنُ صديقٌ لا يخذل صاحبه؛ يفرش لك في الدنيا بساط السكينة، ويمشي معك في القبر نوراً، ويشفع لك يوم القيامة.",
            authorOrSourceAr = "أهل القرآن هم أهل الله",
            textEn = "The Quran is a companion that never forsakes you: peace in this world, light in the grave, and intercession on the Day of Judgment."
        ),
        SpiritualWisdomItem(
            textAr = "أجمل ما تبدأ به صباحك: قلبٌ صافٍ لا يحمل غلّاً على أحد، ولسانٌ رطب بذكر الله، وثقةٌ بأن اليوم يحمل خيراً جديداً.",
            authorOrSourceAr = "إشراقة الصباح",
            textEn = "The best way to begin your morning is with a pure heart, a tongue moist with remembrance of Allah, and trust in His goodness."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ مَا أَصْبَحَ بِي مِنْ نِعْمَةٍ أَوْ بِأَحَدٍ مِنْ خَلْقِكَ فَمِنْكَ وَحْدَكَ لَا شَرِيكَ لَكَ، فَلَكَ الْحَمْدُ وَلَكَ الشُّكْرُ.",
            authorOrSourceAr = "أذكار الصباح • أداء شكر اليوم",
            textEn = "O Allah, whatever blessing I or any of Your creation have risen upon is from You alone; to You belongs all praise and thanks."
        ),
        SpiritualWisdomItem(
            textAr = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            authorOrSourceAr = "حصن المسلم • أذكار الحفظ",
            textEn = "In the Name of Allah, with Whose Name nothing on earth or in the heavens can cause harm, and He is the All-Hearing, All-Knowing."
        ),
        SpiritualWisdomItem(
            textAr = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.",
            authorOrSourceAr = "صحيح مسلم • التحصين النبوي",
            textEn = "I seek refuge in the perfect words of Allah from the evil of what He has created."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ عَافِنِي فِي بَدَنِي، اللَّهُمَّ عَافِنِي فِي سَمْعِي، اللَّهُمَّ عَافِنِي فِي بَصَرِي، لَا إِلَهَ إِلَّا أَنْتَ.",
            authorOrSourceAr = "سنن أبي داود • دعاء العافية",
            textEn = "O Allah, grant health to my body, grant health to my hearing, grant health to my sight; there is no deity except You."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ.",
            authorOrSourceAr = "سنن الترمذي • ذكر الصباح",
            textEn = "O Allah, by You we enter the morning, by You we enter the evening, by You we live, by You we die, and to You is the resurrection."
        ),
        SpiritualWisdomItem(
            textAr = "أَصْبَحْنَا عَلَى فِطْرَةِ الْإِسْلَامِ، وَعَلَى كَلِمَةِ الْإِخْلَاصِ، وَعَلَى دِينِ نَبِيِّنَا مُحَمَّدٍ ﷺ، وَعَلَى مِلَّةِ أَبِينَا إِبْرَاهِيمَ حَنِيفًا مُسْلِمًا.",
            authorOrSourceAr = "مسند أحمد • أذكار الصباح",
            textEn = "We have risen upon the natural religion of Islam, the word of pure faith, and the religion of our Prophet Muhammad ﷺ."
        ),
        SpiritualWisdomItem(
            textAr = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، عَدَدَ خَلْقِهِ، وَرِضَا نَفْسِهِ، وَزِنَةَ عَرْشِهِ، وَمِدَادَ كَلِمَاتِهِ.",
            authorOrSourceAr = "صحيح مسلم • التسبيح المضاعف",
            textEn = "Glory and praise be to Allah, as many times as the number of His creation, in accordance with His pleasure, equal to the weight of His Throne, and the ink of His words."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ إِنِّي أَعُوذُ بِرِضَاكَ مِنْ سَخَطِكَ، وَبِمُعَافَاتِكَ مِنْ عُقُوبَتِكَ، وَأَعُوذُ بِكَ مِنْكَ، لَا أُحْصِي ثَنَاءً عَلَيْكَ أَنْتَ كَمَا أَثْنَيْتَ عَلَى نَفْسِكَ.",
            authorOrSourceAr = "صحيح مسلم • دعاء السجود والوتر",
            textEn = "O Allah, I seek refuge in Your pleasure from Your displeasure, and in Your pardon from Your punishment."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ اهْدِنِي فِيمَنْ هَدَيْتَ، وَعَافِنِي فِيمَنْ عَافَيْتَ، وَتَوَلَّنِي فِيمَنْ تَوَلَّيْتَ، وَبَارِكْ لِي فِيمَا أَعْطَيْتَ، وَقِنِي شَرَّ مَا قَضَيْتَ.",
            authorOrSourceAr = "سنن أبي داود والترمذي • دعاء القنوت",
            textEn = "O Allah, guide me among those You have guided, grant me wellbeing among those You have granted wellbeing, and bless what You have given me."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ إِنِّي ظَلَمْتُ نَفْسِي ظُلْمًا كَثِيرًا، وَلَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ، فَاغْفِرْ لِي مَغْفِرَةً مِنْ عِنْدِكَ، وَارْحَمْنِي، إِنَّكَ أَنْتَ الْغَفُورُ الرَّحِيمُ.",
            authorOrSourceAr = "متفق عليه • الدعاء الذي علمه النبي ﷺ لأبي بكر",
            textEn = "O Allah, I have wronged myself greatly and none forgives sins except You, so grant me forgiveness from Yourself and have mercy on me."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ حَبِّبْ إِلَيْنَا الْإِيمَانَ وَزَيِّنْهُ فِي قُلُوبِنَا، وَكَرِّهْ إِلَيْنَا الْكُفْرَ وَالْفُسُوقَ وَالْعِصْيَانَ، وَاجْعَلْنَا مِنَ الرَّاشِدِينَ.",
            authorOrSourceAr = "مسند أحمد • دعاء قرآني ونبوي",
            textEn = "O Allah, endear faith to us and beautify it in our hearts, and make disbelief, defiance, and disobedience hateful to us."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ أَلِّفْ بَيْنَ قُلُوبِنَا، وَأَصْلِحْ ذَاتَ بَيْنِنَا، وَاهْدِنَا سُبُلَ السَّلَامِ، وَنَجِّنَا مِنَ الظُّلُمَاتِ إِلَى النُّورِ.",
            authorOrSourceAr = "سنن أبي داود • دعاء الألفة والهداية",
            textEn = "O Allah, unite our hearts, mend our relations, guide us to the paths of peace, and bring us out from darkness into light."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ زِدْنَا وَلَا تَنْقُصْنَا، وَأَكْرِمْنَا وَلَا تُهِنَّا، وَأَعْطِنَا وَلَا تَحْرِمْنَا، وَآثِرْنَا وَلَا تُؤْثِرْ عَلَيْنَا، وَأَرْضِنَا وَارْضَ عَنَّا.",
            authorOrSourceAr = "سنن الترمذي • دعاء البركة والرضا",
            textEn = "O Allah, increase us and do not decrease us, honor us and do not humiliate us, give us and do not deprive us, and be pleased with us."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ احْفَظْنِي بِالْإِسْلَامِ قَائِمًا، وَاحْفَظْنِي بِالْإِسْلَامِ قَاعِدًا، وَاحْفَظْنِي بِالْإِسْلَامِ رَاقِدًا، وَلَا تُشْمِتْ بِي عَدُوًّا وَلَا حَاسِدًا.",
            authorOrSourceAr = "المستدرك على الصحيحين • دعاء الثبات والحفظ",
            textEn = "O Allah, preserve me with Islam while standing, sitting, and sleeping, and let no enemy or envier gloat over me."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِيشَةً هَنِيَّةً، وَمِيتَةً سَوِيَّةً، وَمَرَدًّا غَيْرَ مُخْزٍ وَلَا فَاضِحٍ.",
            authorOrSourceAr = "المعجم الكبير • دعاء طيب الحياة وحسن الختام",
            textEn = "O Allah, I ask You for a pleasant life, a sound death, and a return to You free of disgrace or dishonor."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ بَارِكْ لَنَا فِي أَسْمَاعِنَا وَأَبْصَارِنَا وَقُلُوبِنَا وَأَزْوَاجِنَا وَذُرِّيَّاتِنَا، وَتُبْ عَلَيْنَا إِنَّكَ أَنْتَ التَّوَّابُ الرَّحِيمُ.",
            authorOrSourceAr = "الأدب المفرد للبخاري • دعاء الأسرة المباركة",
            textEn = "O Allah, bless us in our hearing, our sight, our hearts, our spouses, and our offspring, and accept our repentance."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ يَا وَلِيَّ النِّعْمَةِ، وَيَا صَاحِبَ الْفَضْلِ وَالْمِنَّةِ، أَدِمْ عَلَيْنَا سِتْرَكَ وَعَافِيَتَكَ وَأَمْنَكَ وَإِيمَانَكَ.",
            authorOrSourceAr = "دعاء دوام النعم",
            textEn = "O Allah, Guardian of blessings and Possessor of grace, perpetuate upon us Your concealment, wellbeing, security, and faith."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ اشْفِ مَرْضَانَا وَمَرْضَى الْمُسْلِمِينَ، وَارْحَمْ مَوْتَانَا وَمَوْتَى الْمُسْلِمِينَ، وَاقْضِ الدَّيْنَ عَنِ الْمَدِينِينَ، وَفَرِّجْ هَمَّ الْمَهْمُومِينَ.",
            authorOrSourceAr = "دعاء جامع للمسلمين",
            textEn = "O Allah, heal our sick, have mercy on our deceased, settle the debts of the indebted, and relieve the distress of the worried."
        ),
        SpiritualWisdomItem(
            textAr = "أَسْأَلُ اللَّهَ الْعَظِيمَ رَبَّ الْعَرْشِ الْعَظِيمِ أَنْ يَشْفِيَكَ شِفَاءً لَا يُغَادِرُ سَقَمًا.",
            authorOrSourceAr = "سنن أبي داود والترمذي • دعاء الشفاء",
            textEn = "I ask Allah the Almighty, Lord of the Mighty Throne, to heal you with a healing that leaves no illness behind."
        ),
        SpiritualWisdomItem(
            textAr = "ذَهَبَ الظَّمَأُ، وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ • اللَّهُمَّ لَكَ صُمْتُ وَعَلَى رِزْقِكَ أَفْطَرْتُ.",
            authorOrSourceAr = "سنن أبي داود • دعاء الإفطار النبوي",
            textEn = "The thirst has gone, the veins are moistened, and the reward is confirmed, if Allah wills."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ بَلِّغْنَا مَا نَوَدُّ، وَاجْعَلْ لَنَا دَعْوَةً لَا تُرَدُّ، وَهَبْ لَنَا رِزْقًا لَا يُعَدُّ، وَافْتَحْ لَنَا بَابًا إِلَى الْجَنَّةِ لَا يُسَدُّ.",
            authorOrSourceAr = "دعاء مبارك للمشاركة",
            textEn = "O Allah, grant us what we hope for, give us a prayer that is never rejected, bestow upon us boundless provision, and open for us a gate to Paradise that never closes."
        ),
        SpiritualWisdomItem(
            textAr = "من ترك شيئاً لله عوّضه الله خيراً منه في دينه ودنياه، وأنساه مرارة الفقد بحلاوة العوض.",
            authorOrSourceAr = "قاعدة العوض الإلهي",
            textEn = "Whoever leaves something for the sake of Allah, Allah replaces it with something far better in his faith and worldly life."
        ),
        SpiritualWisdomItem(
            textAr = "الكلمة الطيبة جواز سفر إلى القلوب، وصدقةٌ جارية لا تكلفك شيئاً لكنها تُزهر في ميزان حسناتك يوم القيامة.",
            authorOrSourceAr = "أثر الكلمة الطيبة",
            textEn = "A kind word is a passport to hearts and an ongoing charity that blossoms in your scale of good deeds."
        ),
        SpiritualWisdomItem(
            textAr = "جبرُ الخواطر عبادةٌ عظيمة؛ فمَن سار بين الناس جابراً للخواطر، أدركه لطفُ الله في جوف المخاطر.",
            authorOrSourceAr = "خلق جبر الخواطر",
            textEn = "Comforting broken hearts is a noble worship; whoever walks among people healing hearts will be embraced by Allah's kindness in times of danger."
        ),
        SpiritualWisdomItem(
            textAr = "لا تستصغر معروفاً ولا تحقرنّ دعوةً صادقة في الخفاء؛ فربَّ عملٍ صغيرٍ عظّمته النية فكان سبب النجاة.",
            authorOrSourceAr = "بركة الإخلاص",
            textEn = "Never belittle a small act of kindness or a sincere secret prayer; a small deed magnified by sincere intention may be the cause of salvation."
        ),
        SpiritualWisdomItem(
            textAr = "اللَّهُمَّ اخْتِمْ بِالصَّالِحَاتِ أَعْمَالَنَا، وَاجْعَلْ خَيْرَ أَيَّامِنَا يَوْمَ نَلْقَاكَ وَأَنْتَ رَاضٍ عَنَّا يَا أَرْحَمَ الرَّاحِمِينَ.",
            authorOrSourceAr = "دعاء حسن الختام",
            textEn = "O Allah, seal our deeds with righteousness, and make the best of our days the day we meet You while You are pleased with us."
        )
    )
    }
}
