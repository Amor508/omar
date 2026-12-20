package com.example.ui.components

import com.example.model.AlertScreenType
import com.example.model.PrayerType
import com.example.model.SoundCategory
import com.example.model.SoundType
import java.util.Locale

data class SynchronizedAthanPhrase(
    val id: Int,
    val arabicPhrase: String,
    val transliterationEn: String,
    val sunnahResponseAr: String,
    val sunnahResponseEn: String,
    val startFraction: Float,
    val endFraction: Float,
    val repetitionBadge: String
)

private data class PhraseContent(
    val arabicPhrase: String,
    val transliterationEn: String,
    val sunnahResponseAr: String,
    val sunnahResponseEn: String,
    val repetitionBadge: String
)

private val STANDARD_ATHAN_PHRASES = listOf(
    PhraseContent("اللهُ أَكْبَرُ • اللهُ أَكْبَرُ", "Allahu Akbar • Allahu Akbar (1/2)", "الترديد خلف المؤذن: «اللهُ أَكْبَرُ • اللهُ أَكْبَرُ»", "Repeat after Muezzin: Allahu Akbar • Allahu Akbar", "التكبير الأول (١/١٢)"),
    PhraseContent("اللهُ أَكْبَرُ • اللهُ أَكْبَرُ", "Allahu Akbar • Allahu Akbar (2/2)", "الترديد خلف المؤذن: «اللهُ أَكْبَرُ • اللهُ أَكْبَرُ»", "Repeat after Muezzin: Allahu Akbar • Allahu Akbar", "التكبير الثاني (٢/١٢)"),
    PhraseContent("أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ", "Ash-hadu an la ilaha illa Allah (1/2)", "الترديد خلف المؤذن: «أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ»", "Repeat: Ash-hadu an la ilaha illa Allah", "شهادة التوحيد (٣/١٢)"),
    PhraseContent("أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ", "Ash-hadu an la ilaha illa Allah (2/2)", "الترديد خلف المؤذن: «أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ»", "Repeat: Ash-hadu an la ilaha illa Allah", "شهادة التوحيد (٤/١٢)"),
    PhraseContent("أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ", "Ash-hadu anna Muhammadan Rasulu Allah (1/2)", "الترديد خلف المؤذن: «أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ»", "Repeat: Ash-hadu anna Muhammadan Rasulu Allah", "شهادة الرسالة (٥/١٢)"),
    PhraseContent("أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ", "Ash-hadu anna Muhammadan Rasulu Allah (2/2)", "الترديد المسنون: «رَضِيتُ بِاللَّهِ رَبًّا، وَبِالإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ ﷺ رَسُولًا»", "Sunnah: Raditu Billahi Rabban wa bil-Islami deenan wa bi-Muhammadin Rasulan", "شهادة الرسالة (٦/١٢)"),
    PhraseContent("حَيَّ عَلَى الصَّلَاةِ", "Hayya 'ala as-Salah (1/2)", "الترديد المسنون: «لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ»", "Sunnah Response: La hawla wa la quwwata illa Billah", "نداء الصلاة (٧/١٢)"),
    PhraseContent("حَيَّ عَلَى الصَّلَاةِ", "Hayya 'ala as-Salah (2/2)", "الترديد المسنون: «لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ»", "Sunnah Response: La hawla wa la quwwata illa Billah", "نداء الصلاة (٨/١٢)"),
    PhraseContent("حَيَّ عَلَى الْفَلَاحِ", "Hayya 'ala al-Falah (1/2)", "الترديد المسنون: «لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ»", "Sunnah Response: La hawla wa la quwwata illa Billah", "نداء الفلاح (٩/١٢)"),
    PhraseContent("حَيَّ عَلَى الْفَلَاحِ", "Hayya 'ala al-Falah (2/2)", "الترديد المسنون: «لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ»", "Sunnah Response: La hawla wa la quwwata illa Billah", "نداء الفلاح (١٠/١٢)"),
    PhraseContent("اللهُ أَكْبَرُ • اللهُ أَكْبَرُ", "Allahu Akbar • Allahu Akbar", "الترديد خلف المؤذن: «اللهُ أَكْبَرُ • اللهُ أَكْبَرُ»", "Repeat: Allahu Akbar • Allahu Akbar", "تكبير الختام (١١/١٢)"),
    PhraseContent("لَا إِلَٰهَ إِلَّا اللَّهُ", "La ilaha illa Allah", "الترديد المسنون: «لَا إِلَٰهَ إِلَّا اللَّهُ» ثم الصلاة على النبي ﷺ وسؤال الوسيلة", "Repeat: La ilaha illa Allah, then send Salawat & ask Al-Wasilah", "كلمة التوحيد (١٢/١٢)")
)

private val FAJR_ATHAN_PHRASES = listOf(
    PhraseContent("اللهُ أَكْبَرُ • اللهُ أَكْبَرُ", "Allahu Akbar • Allahu Akbar (1/2)", "الترديد خلف المؤذن: «اللهُ أَكْبَرُ • اللهُ أَكْبَرُ»", "Repeat after Muezzin: Allahu Akbar • Allahu Akbar", "التكبير الأول (١/١٤)"),
    PhraseContent("اللهُ أَكْبَرُ • اللهُ أَكْبَرُ", "Allahu Akbar • Allahu Akbar (2/2)", "الترديد خلف المؤذن: «اللهُ أَكْبَرُ • اللهُ أَكْبَرُ»", "Repeat after Muezzin: Allahu Akbar • Allahu Akbar", "التكبير الثاني (٢/١٤)"),
    PhraseContent("أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ", "Ash-hadu an la ilaha illa Allah (1/2)", "الترديد خلف المؤذن: «أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ»", "Repeat: Ash-hadu an la ilaha illa Allah", "شهادة التوحيد (٣/١٤)"),
    PhraseContent("أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ", "Ash-hadu an la ilaha illa Allah (2/2)", "الترديد خلف المؤذن: «أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ»", "Repeat: Ash-hadu an la ilaha illa Allah", "شهادة التوحيد (٤/١٤)"),
    PhraseContent("أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ", "Ash-hadu anna Muhammadan Rasulu Allah (1/2)", "الترديد خلف المؤذن: «أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ»", "Repeat: Ash-hadu anna Muhammadan Rasulu Allah", "شهادة الرسالة (٥/١٤)"),
    PhraseContent("أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ", "Ash-hadu anna Muhammadan Rasulu Allah (2/2)", "الترديد المسنون: «رَضِيتُ بِاللَّهِ رَبًّا، وَبِالإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ ﷺ رَسُولًا»", "Sunnah: Raditu Billahi Rabban wa bil-Islami deenan wa bi-Muhammadin Rasulan", "شهادة الرسالة (٦/١٤)"),
    PhraseContent("حَيَّ عَلَى الصَّلَاةِ", "Hayya 'ala as-Salah (1/2)", "الترديد المسنون: «لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ»", "Sunnah Response: La hawla wa la quwwata illa Billah", "نداء الصلاة (٧/١٤)"),
    PhraseContent("حَيَّ عَلَى الصَّلَاةِ", "Hayya 'ala as-Salah (2/2)", "الترديد المسنون: «لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ»", "Sunnah Response: La hawla wa la quwwata illa Billah", "نداء الصلاة (٨/١٤)"),
    PhraseContent("حَيَّ عَلَى الْفَلَاحِ", "Hayya 'ala al-Falah (1/2)", "الترديد المسنون: «لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ»", "Sunnah Response: La hawla wa la quwwata illa Billah", "نداء الفلاح (٩/١٤)"),
    PhraseContent("حَيَّ عَلَى الْفَلَاحِ", "Hayya 'ala al-Falah (2/2)", "الترديد المسنون: «لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ»", "Sunnah Response: La hawla wa la quwwata illa Billah", "نداء الفلاح (١٠/١٤)"),
    PhraseContent("الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ", "As-Salatu khayrun min an-nawm (1/2)", "الترديد خلف المؤذن: «الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ»", "Repeat: As-Salatu khayrun min an-nawm", "تثويب الفجر (١١/١٤)"),
    PhraseContent("الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ", "As-Salatu khayrun min an-nawm (2/2)", "الترديد خلف المؤذن: «الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ»", "Repeat: As-Salatu khayrun min an-nawm", "تثويب الفجر (١٢/١٤)"),
    PhraseContent("اللهُ أَكْبَرُ • اللهُ أَكْبَرُ", "Allahu Akbar • Allahu Akbar", "الترديد خلف المؤذن: «اللهُ أَكْبَرُ • اللهُ أَكْبَرُ»", "Repeat: Allahu Akbar • Allahu Akbar", "تكبير الختام (١٣/١٤)"),
    PhraseContent("لَا إِلَٰهَ إِلَّا اللَّهُ", "La ilaha illa Allah", "الترديد المسنون: «لَا إِلَٰهَ إِلَّا اللَّهُ» ثم الصلاة على النبي ﷺ وسؤال الوسيلة", "Repeat: La ilaha illa Allah, then send Salawat & ask Al-Wasilah", "كلمة التوحيد (١٤/١٤)")
)

/**
 * Full 9-phrase Iqama table matching the exact spoken cadence of the Haramain, Madinah, Aqsa, and Afasy recordings:
 * Each repetition of "قَدْ قَامَتِ الصَّلَاةُ" and the final "اللهُ أَكْبَرُ • اللهُ أَكْبَرُ" + "لَا إِلَٰهَ إِلَّا اللَّهُ"
 * is individually synchronized to its exact acoustic pause valley.
 */
private val IQAMA_FULL_9_PHRASES = listOf(
    PhraseContent("اللهُ أَكْبَرُ • اللهُ أَكْبَرُ", "Allahu Akbar • Allahu Akbar", "الترديد خلف المقيم: «اللهُ أَكْبَرُ • اللهُ أَكْبَرُ»", "Repeat: Allahu Akbar • Allahu Akbar", "تكبير الإقامة (١/٩)"),
    PhraseContent("أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ", "Ash-hadu an la ilaha illa Allah", "الترديد خلف المقيم: «أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ»", "Repeat: Ash-hadu an la ilaha illa Allah", "شهادة التوحيد (٢/٩)"),
    PhraseContent("أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ", "Ash-hadu anna Muhammadan Rasulu Allah", "الترديد المسنون: «أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ»", "Repeat: Ash-hadu anna Muhammadan Rasulu Allah", "شهادة الرسالة (٣/٩)"),
    PhraseContent("حَيَّ عَلَى الصَّلَاةِ", "Hayya 'ala as-Salah", "الترديد المسنون: «لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ»", "Sunnah Response: La hawla wa la quwwata illa Billah", "نداء الصلاة (٤/٩)"),
    PhraseContent("حَيَّ عَلَى الْفَلَاحِ", "Hayya 'ala al-Falah", "الترديد المسنون: «لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ»", "Sunnah Response: La hawla wa la quwwata illa Billah", "نداء الفلاح (٥/٩)"),
    PhraseContent("قَدْ قَامَتِ الصَّلَاةُ", "Qad qamat is-Salah (1/2)", "الترديد المستحب: «أَقَامَهَا اللَّهُ وَأَدَامَهَا، وَجَعَلَنِي مِنْ صَالِحِي أَهْلِهَا»", "Response: Aqamaha Allahu wa adamaha", "إقامة الصلاة الأولى (٦/٩)"),
    PhraseContent("قَدْ قَامَتِ الصَّلَاةُ", "Qad qamat is-Salah (2/2)", "استووا واعتدلوا وتراصوا • «أَقَامَهَا اللَّهُ وَأَدَامَهَا»", "Straighten the rows • Aqamaha Allahu wa adamaha", "إقامة الصلاة الثانية (٧/٩)"),
    PhraseContent("اللهُ أَكْبَرُ • اللهُ أَكْبَرُ", "Allahu Akbar • Allahu Akbar", "الترديد خلف المقيم: «اللهُ أَكْبَرُ • اللهُ أَكْبَرُ»", "Repeat: Allahu Akbar • Allahu Akbar", "تكبير الختام (٨/٩)"),
    PhraseContent("لَا إِلَٰهَ إِلَّا اللَّهُ", "La ilaha illa Allah", "الترديد المسنون: «لَا إِلَٰهَ إِلَّا اللَّهُ» والاستعداد لتكبيرة الإحرام", "Repeat: La ilaha illa Allah & prepare for Takbeerat Al-Ihram", "ختام الإقامة (٩/٩)")
)

private val IQAMA_SHORT_PHRASES = listOf(
    PhraseContent("اللهُ أَكْبَرُ • اللهُ أَكْبَرُ", "Allahu Akbar • Allahu Akbar", "الترديد خلف المقيم: «اللهُ أَكْبَرُ • اللهُ أَكْبَرُ»", "Repeat: Allahu Akbar • Allahu Akbar", "تكبير الإقامة (١/٤)"),
    PhraseContent("قَدْ قَامَتِ الصَّلَاةُ • قَدْ قَامَتِ الصَّلَاةُ", "Qad qamat is-Salah (2x)", "الترديد المستحب: «أَقَامَهَا اللَّهُ وَأَدَامَهَا، وَجَعَلَنِي مِنْ صَالِحِي أَهْلِهَا»", "Response: Aqamaha Allahu wa adamaha", "قد قامت الصلاة (٢/٤)"),
    PhraseContent("اللهُ أَكْبَرُ • اللهُ أَكْبَرُ", "Allahu Akbar • Allahu Akbar", "الترديد خلف المقيم: «اللهُ أَكْبَرُ • اللهُ أَكْبَرُ»", "Repeat: Allahu Akbar • Allahu Akbar", "تكبير الختام (٣/٤)"),
    PhraseContent("لَا إِلَٰهَ إِلَّا اللَّهُ", "La ilaha illa Allah", "الترديد المسنون: «لَا إِلَٰهَ إِلَّا اللَّهُ» والاستعداد لتكبيرة الإحرام", "Repeat: La ilaha illa Allah & prepare for Takbeerat Al-Ihram", "ختام الإقامة (٤/٤)")
)

fun buildAthanPhrasesForSound(
    prayerType: PrayerType,
    soundType: SoundType,
    screenType: AlertScreenType
): List<SynchronizedAthanPhrase> {
    if (soundType == SoundType.IFTAR_CANNON) {
        return listOf(
            SynchronizedAthanPhrase(
                id = 0,
                arabicPhrase = "حَانَ الآنَ مَوْعِدُ الإِفْطَارِ 🌙",
                transliterationEn = "It is now time for Iftar",
                sunnahResponseAr = "ترقّب انطلاق مدفع الإفطار وأكثر من الدعاء عند فطرك",
                sunnahResponseEn = "Prepare for Iftar cannon and supplicate abundantly",
                startFraction = 0.000f,
                endFraction = 0.280f,
                repetitionBadge = "الاستعداد للإفطار (١/٣)"
            ),
            SynchronizedAthanPhrase(
                id = 1,
                arabicPhrase = "انْطَلَقَ مِدْفَعُ الإِفْطَارِ 💥",
                transliterationEn = "Ramadan Iftar Cannon • Muezzin Omar",
                sunnahResponseAr = "«ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الأَجْرُ إِنْ شَاءَ اللَّهُ»",
                sunnahResponseEn = "The thirst is gone, the veins are moistened, and the reward is confirmed",
                startFraction = 0.280f,
                endFraction = 0.600f,
                repetitionBadge = "انطلاق المدفع (٢/٣)"
            ),
            SynchronizedAthanPhrase(
                id = 2,
                arabicPhrase = "مُؤَذِّنُ عُمَر • رَمَضَانُ يَجْمَعُنَا عَلَى الْخَيْرِ ✨",
                transliterationEn = "Muezzin Omar • Ramadan gathers us in goodness",
                sunnahResponseAr = "«ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الأَجْرُ إِنْ شَاءَ اللَّهُ» • يُرفع أذان المغرب الآن بصوت الشيخ محمد رفعت",
                sunnahResponseEn = "The thirst is gone and the reward is confirmed • Maghrib Adhan by Sheikh Muhammad Rifat begins now",
                startFraction = 0.600f,
                endFraction = 1.000f,
                repetitionBadge = "مدفع الإفطار (٣/٣)"
            )
        )
    }

    if (soundType == SoundType.EID_TAKBEERAT) {
        return listOf(
            SynchronizedAthanPhrase(
                id = 0,
                arabicPhrase = "اللهُ أَكْبَرُ، اللهُ أَكْبَرُ، لَا إِلَٰهَ إِلَّا اللَّهُ",
                transliterationEn = "Allahu Akbar, Allahu Akbar, La ilaha illa Allah",
                sunnahResponseAr = "أحيوا سنة التكبير والجهر بذكر الله في هذه الأيام المباركة",
                sunnahResponseEn = "Revive the Sunnah of Takbeer in these blessed days",
                startFraction = 0.000f,
                endFraction = 0.500f,
                repetitionBadge = "التكبير والتهليل (١/٢)"
            ),
            SynchronizedAthanPhrase(
                id = 1,
                arabicPhrase = "اللهُ أَكْبَرُ، اللهُ أَكْبَرُ، وَلِلَّهِ الْحَمْدُ",
                transliterationEn = "Allahu Akbar, Allahu Akbar, wa Lillahil-hamd",
                sunnahResponseAr = "الحمد لله حمداً كثيراً طيباً مباركاً فيه",
                sunnahResponseEn = "All praise belongs to Allah abundantly",
                startFraction = 0.500f,
                endFraction = 1.000f,
                repetitionBadge = "التحميد المبارك (٢/٢)"
            )
        )
    }

    if (soundType == SoundType.HAJJ_TALBIYAH) {
        return listOf(
            SynchronizedAthanPhrase(
                id = 0,
                arabicPhrase = "﴿وَأَذِّن فِي النَّاسِ بِالْحَجِّ يَأْتُوكَ رِجَالًا وَعَلَىٰ كُلِّ ضَامِرٍ يَأْتِينَ مِن كُلِّ فَجٍّ عَمِيقٍ﴾",
                transliterationEn = "And proclaim to the people the Hajj; they will come to you on foot and on every lean camel",
                sunnahResponseAr = "آية نداء الحج المبارك • أكثروا من الذكر والتكبير في الأشهر الحرم",
                sunnahResponseEn = "Surah Al-Hajj (22:27) • Increase remembrance and Takbeer in the Sacred Months",
                startFraction = 0.000f,
                endFraction = 0.650f,
                repetitionBadge = "نداء الحج (١/٢)"
            ),
            SynchronizedAthanPhrase(
                id = 1,
                arabicPhrase = "لَبَّيْكَ اللَّهُمَّ لَبَّيْكَ، لَبَّيْكَ لَا شَرِيكَ لَكَ لَبَّيْكَ",
                transliterationEn = "Labbayka Allahumma labbayk, labbayka la sharika laka labbayk",
                sunnahResponseAr = "إِنَّ الْحَمْدَ وَالنِّعْمَةَ لَكَ وَالْمُلْكَ، لَا شَرِيكَ لَكَ",
                sunnahResponseEn = "Indeed all praise, favor, and sovereignty belong to You",
                startFraction = 0.650f,
                endFraction = 1.000f,
                repetitionBadge = "تلبية الحرم (٢/٢)"
            )
        )
    }

    if (soundType == SoundType.SUHOOR_MESAHARATY) {
        return listOf(
            SynchronizedAthanPhrase(
                id = 0,
                arabicPhrase = "يا نائماً اذكر الله • حان وقت السحور المبارك",
                transliterationEn = "Blessed Suhoor time has begun",
                sunnahResponseAr = "قال ﷺ: «تَسَحَّرُوا فَإِنَّ فِي السَّحُورِ بَرَكَةً»",
                sunnahResponseEn = "Take Suhoor, for indeed there is blessing in Suhoor",
                startFraction = 0.000f,
                endFraction = 0.300f,
                repetitionBadge = "تنبيه السحور (١/٢)"
            ),
            SynchronizedAthanPhrase(
                id = 1,
                arabicPhrase = "﴿وَبِالْأَسْحَارِ هُمْ يَسْتَغْفِرُونَ﴾",
                transliterationEn = "And in the hours before dawn they would ask forgiveness",
                sunnahResponseAr = "سورة الذاريات (١٨) • وقت السحر من أعظم أوقات الاستغفار والدعاء",
                sunnahResponseEn = "Surah Adh-Dhariyat (51:18) • Pre-dawn hours of forgiveness and Dua",
                startFraction = 0.300f,
                endFraction = 1.000f,
                repetitionBadge = "الاستغفار بالأسحار (٢/٢)"
            )
        )
    }

    if (soundType == SoundType.RAMADAN_WELCOME_AYAH) {
        return listOf(
            SynchronizedAthanPhrase(
                id = 0,
                arabicPhrase = "﴿شَهْرُ رَمَضَانَ الَّذِي أُنزِلَ فِيهِ الْقُرْآنُ هُدًى لِّلنَّاسِ وَبَيِّنَاتٍ مِّنَ الْهُدَىٰ وَالْفُرْقَانِ﴾",
                transliterationEn = "The month of Ramadan in which was revealed the Quran, a guidance for the people",
                sunnahResponseAr = "سورة البقرة (١٨٥) • اللهم أهله علينا بالأمن والإيمان والسلامة والإسلام",
                sunnahResponseEn = "Surah Al-Baqarah (2:185) • May Allah bless us with peace and faith in Ramadan",
                startFraction = 0.000f,
                endFraction = 1.000f,
                repetitionBadge = "آية شهر رمضان"
            )
        )
    }

    if (soundType == SoundType.DUA_AFTER_ATHAN) {
        return listOf(
            SynchronizedAthanPhrase(
                id = 0,
                arabicPhrase = "اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ",
                transliterationEn = "Allahumma Rabba hadhihi ad-da'wati at-tammah",
                sunnahResponseAr = "ردد مع الدعاء بخشوع ويقين بالإجابة",
                sunnahResponseEn = "Recite along with devotion and certainty",
                startFraction = 0.000f,
                endFraction = 0.240f,
                repetitionBadge = "دعاء الأذان (١/٤)"
            ),
            SynchronizedAthanPhrase(
                id = 1,
                arabicPhrase = "وَالصَّلَاةِ الْقَائِمَةِ، آتِ سَيِّدَنَا مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ",
                transliterationEn = "Was-salati al-qa'imah, ati Muhammadan al-wasilata wal-fadilah",
                sunnahResponseAr = "الوسيلة: منزلة في الجنة لا تنبغي إلا لعبد من عباد الله",
                sunnahResponseEn = "O Allah, grant Muhammad Al-Wasilah and Al-Fadilah",
                startFraction = 0.240f,
                endFraction = 0.520f,
                repetitionBadge = "دعاء الأذان (٢/٤)"
            ),
            SynchronizedAthanPhrase(
                id = 2,
                arabicPhrase = "وَالدَّرَجَةَ الرَّفِيعَةَ، وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ",
                transliterationEn = "Wad-darajata ar-rafi'ah, wab'ath-hu maqaman mahmudan alladhi wa'adtah",
                sunnahResponseAr = "قال ﷺ: «مَنْ قَالَهَا حَلَّتْ لَهُ شَفَاعَتِي يَوْمَ الْقِيَامَةِ»",
                sunnahResponseEn = "Whoever says this will be granted my intercession on the Day of Resurrection",
                startFraction = 0.520f,
                endFraction = 0.810f,
                repetitionBadge = "دعاء الأذان (٣/٤)"
            ),
            SynchronizedAthanPhrase(
                id = 3,
                arabicPhrase = "إِنَّكَ لَا تُخْلِفُ الْمِيعَادَ • اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
                transliterationEn = "Innaka la tukhliful-mi'ad • Allahumma salli wa sallim 'ala Nabiyyina Muhammad",
                sunnahResponseAr = "ادعُ اللهَ الآن فالدعاء بين الأذان والإقامة لا يُرد",
                sunnahResponseEn = "Supplicate now; Dua between Adhan and Iqama is never rejected",
                startFraction = 0.810f,
                endFraction = 1.000f,
                repetitionBadge = "ختام الدعاء (٤/٤)"
            )
        )
    }

    if (screenType == AlertScreenType.IQAMA || soundType.category == SoundCategory.IQAMA) {
        if (soundType == SoundType.IQAMA_SHORT_TAKBEER) {
            val shortFractions = listOf(
                0.000f to 0.228f,
                0.228f to 0.648f,
                0.648f to 0.783f,
                0.783f to 1.000f
            )
            return IQAMA_SHORT_PHRASES.mapIndexed { idx, p ->
                SynchronizedAthanPhrase(
                    id = idx,
                    arabicPhrase = p.arabicPhrase,
                    transliterationEn = p.transliterationEn,
                    sunnahResponseAr = p.sunnahResponseAr,
                    sunnahResponseEn = p.sunnahResponseEn,
                    startFraction = shortFractions[idx].first,
                    endFraction = shortFractions[idx].second,
                    repetitionBadge = p.repetitionBadge
                )
            }
        }

        // Exact 9-phrase acoustic pause boundaries calibrated per Iqama recording
        val iqama9Fractions = when (soundType) {
            SoundType.IQAMA_MAKKAH_ABBAS -> listOf(
                0.000f to 0.116f,
                0.116f to 0.228f,
                0.228f to 0.396f,
                0.396f to 0.532f,
                0.532f to 0.641f,
                0.641f to 0.736f,
                0.736f to 0.832f,
                0.832f to 0.925f,
                0.925f to 1.000f
            )
            SoundType.IQAMA_MADINAH -> listOf(
                0.000f to 0.101f,
                0.101f to 0.234f,
                0.234f to 0.388f,
                0.388f to 0.543f,
                0.543f to 0.640f,
                0.640f to 0.715f,
                0.715f to 0.823f,
                0.823f to 0.890f,
                0.890f to 1.000f
            )
            SoundType.IQAMA_AQSA -> listOf(
                0.000f to 0.138f,
                0.138f to 0.233f,
                0.233f to 0.374f,
                0.374f to 0.510f,
                0.510f to 0.661f,
                0.661f to 0.715f,
                0.715f to 0.816f,
                0.816f to 0.922f,
                0.922f to 1.000f
            )
            SoundType.IQAMA_AFASY -> listOf(
                0.000f to 0.103f,
                0.103f to 0.219f,
                0.219f to 0.346f,
                0.346f to 0.548f,
                0.548f to 0.690f,
                0.690f to 0.745f,
                0.745f to 0.836f,
                0.836f to 0.915f,
                0.915f to 1.000f
            )
            SoundType.IQAMA_HARAM_FAST -> listOf(
                0.000f to 0.111f,
                0.111f to 0.256f,
                0.256f to 0.400f,
                0.400f to 0.544f,
                0.544f to 0.631f,
                0.631f to 0.719f,
                0.719f to 0.833f,
                0.833f to 0.896f,
                0.896f to 1.000f
            )
            else -> listOf( // IQAMA_FULL (iqama_makkah_basnawi.mp3)
                0.000f to 0.114f,
                0.114f to 0.249f,
                0.249f to 0.350f,
                0.350f to 0.488f,
                0.488f to 0.575f,
                0.575f to 0.690f,
                0.690f to 0.815f,
                0.815f to 0.907f,
                0.907f to 1.000f
            )
        }
        return IQAMA_FULL_9_PHRASES.mapIndexed { idx, p ->
            SynchronizedAthanPhrase(
                id = idx,
                arabicPhrase = p.arabicPhrase,
                transliterationEn = p.transliterationEn,
                sunnahResponseAr = p.sunnahResponseAr,
                sunnahResponseEn = p.sunnahResponseEn,
                startFraction = iqama9Fractions[idx].first,
                endFraction = iqama9Fractions[idx].second,
                repetitionBadge = p.repetitionBadge
            )
        }
    }

    // 14-phrase Fajr Adhan (with Tathweeb: الصلاة خير من النوم) when the recording is a Fajr Tathweeb track
    if (soundType.isFajrOnlyAthan) {
        val fajrFractions = when (soundType) {
            SoundType.ATHAN_MAKKAH_FAJR -> listOf(
                0.000f to 0.031f,
                0.031f to 0.102f,
                0.102f to 0.185f,
                0.185f to 0.279f,
                0.279f to 0.352f,
                0.352f to 0.432f,
                0.432f to 0.512f,
                0.512f to 0.586f,
                0.586f to 0.676f,
                0.676f to 0.760f,
                0.760f to 0.819f,
                0.819f to 0.875f,
                0.875f to 0.934f,
                0.934f to 1.000f
            )
            else -> listOf( // ATHAN_FAJR (adhan_fajr.mp3)
                0.000f to 0.030f,
                0.030f to 0.096f,
                0.096f to 0.184f,
                0.184f to 0.298f,
                0.298f to 0.376f,
                0.376f to 0.469f,
                0.469f to 0.535f,
                0.535f to 0.634f,
                0.634f to 0.694f,
                0.694f to 0.788f,
                0.788f to 0.856f,
                0.856f to 0.903f,
                0.903f to 0.955f,
                0.955f to 1.000f
            )
        }
        return FAJR_ATHAN_PHRASES.mapIndexed { idx, p ->
            SynchronizedAthanPhrase(
                id = idx,
                arabicPhrase = p.arabicPhrase,
                transliterationEn = p.transliterationEn,
                sunnahResponseAr = p.sunnahResponseAr,
                sunnahResponseEn = p.sunnahResponseEn,
                startFraction = fajrFractions[idx].first,
                endFraction = fajrFractions[idx].second,
                repetitionBadge = p.repetitionBadge
            )
        }
    }

    // Mishary Al-Afasy track includes the Post-Adhan Wasilah Dua recited at the end (0.915f..1.000f)
    if (soundType == SoundType.ATHAN_AFASY) {
        val afasyFractions = listOf(
            0.000f to 0.078f,
            0.078f to 0.154f,
            0.154f to 0.245f,
            0.245f to 0.314f,
            0.314f to 0.398f,
            0.398f to 0.478f,
            0.478f to 0.551f,
            0.551f to 0.630f,
            0.630f to 0.706f,
            0.706f to 0.769f,
            0.769f to 0.840f,
            0.840f to 0.915f
        )
        val base12 = STANDARD_ATHAN_PHRASES.mapIndexed { idx, p ->
            SynchronizedAthanPhrase(
                id = idx,
                arabicPhrase = p.arabicPhrase,
                transliterationEn = p.transliterationEn,
                sunnahResponseAr = p.sunnahResponseAr,
                sunnahResponseEn = p.sunnahResponseEn,
                startFraction = afasyFractions[idx].first,
                endFraction = afasyFractions[idx].second,
                repetitionBadge = p.repetitionBadge
            )
        }
        return base12 + SynchronizedAthanPhrase(
            id = 12,
            arabicPhrase = "اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ وَالصَّلَاةِ الْقَائِمَةِ، آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ",
            transliterationEn = "Allahumma Rabba hadhihi ad-da'wati at-tammah was-salati al-qa'imah...",
            sunnahResponseAr = "دعاء الوسيلة بعد الأذان • مَن قاله حلّت له شفاعة النبي ﷺ",
            sunnahResponseEn = "Post-Adhan Wasilah Supplication • Grants the Prophet's intercession",
            startFraction = 0.915f,
            endFraction = 1.000f,
            repetitionBadge = "دعاء الوسيلة (ختام الأذان)"
        )
    }

    // Individual acoustic timing intervals calibrated per Muezzin via silence-valley envelope analysis
    val muezzinFractions = when (soundType) {
        SoundType.ATHAN_MAKKAH -> listOf(
            0.000f to 0.083f,
            0.083f to 0.194f,
            0.194f to 0.288f,
            0.288f to 0.372f,
            0.372f to 0.450f,
            0.450f to 0.531f,
            0.531f to 0.610f,
            0.610f to 0.700f,
            0.700f to 0.778f,
            0.778f to 0.864f,
            0.864f to 0.934f,
            0.934f to 1.000f
        )
        SoundType.ATHAN_NAIF_SALEH -> listOf(
            0.000f to 0.068f,
            0.068f to 0.165f,
            0.165f to 0.251f,
            0.251f to 0.350f,
            0.350f to 0.429f,
            0.429f to 0.533f,
            0.533f to 0.599f,
            0.599f to 0.698f,
            0.698f to 0.781f,
            0.781f to 0.853f,
            0.853f to 0.918f,
            0.918f to 1.000f
        )
        SoundType.ATHAN_MADINAH -> listOf(
            0.000f to 0.088f,
            0.088f to 0.178f,
            0.178f to 0.275f,
            0.275f to 0.359f,
            0.359f to 0.449f,
            0.449f to 0.538f,
            0.538f to 0.622f,
            0.622f to 0.703f,
            0.703f to 0.790f,
            0.790f to 0.865f,
            0.865f to 0.933f,
            0.933f to 1.000f
        )
        SoundType.ATHAN_ZAHRANI -> listOf(
            0.000f to 0.074f,
            0.074f to 0.143f,
            0.143f to 0.296f,
            0.296f to 0.374f,
            0.374f to 0.445f,
            0.445f to 0.526f,
            0.526f to 0.611f,
            0.611f to 0.693f,
            0.693f to 0.777f,
            0.777f to 0.835f,
            0.835f to 0.899f,
            0.899f to 1.000f
        )
        SoundType.ATHAN_AQSA -> listOf(
            0.000f to 0.081f,
            0.081f to 0.167f,
            0.167f to 0.240f,
            0.240f to 0.315f,
            0.315f to 0.379f,
            0.379f to 0.476f,
            0.476f to 0.543f,
            0.543f to 0.670f,
            0.670f to 0.742f,
            0.742f to 0.865f,
            0.865f to 0.953f,
            0.953f to 1.000f
        )
        SoundType.ATHAN_EGYPT -> listOf(
            0.000f to 0.051f,
            0.051f to 0.128f,
            0.128f to 0.211f,
            0.211f to 0.303f,
            0.303f to 0.370f,
            0.370f to 0.500f,
            0.500f to 0.558f,
            0.558f to 0.692f,
            0.692f to 0.748f,
            0.748f to 0.876f,
            0.876f to 0.947f,
            0.947f to 1.000f
        )
        SoundType.ATHAN_HUSSARY -> listOf(
            0.000f to 0.057f,
            0.057f to 0.103f,
            0.103f to 0.188f,
            0.188f to 0.278f,
            0.278f to 0.381f,
            0.381f to 0.496f,
            0.496f to 0.564f,
            0.564f to 0.687f,
            0.687f to 0.775f,
            0.775f to 0.885f,
            0.885f to 0.935f,
            0.935f to 1.000f
        )
        SoundType.ATHAN_ABDULBASIT -> listOf(
            0.000f to 0.042f,
            0.042f to 0.120f,
            0.120f to 0.197f,
            0.197f to 0.270f,
            0.270f to 0.339f,
            0.339f to 0.426f,
            0.426f to 0.508f,
            0.508f to 0.626f,
            0.626f to 0.736f,
            0.736f to 0.853f,
            0.853f to 0.938f,
            0.938f to 1.000f
        )
        SoundType.ATHAN_MANSHI -> listOf(
            0.000f to 0.094f,
            0.094f to 0.170f,
            0.170f to 0.253f,
            0.253f to 0.335f,
            0.335f to 0.427f,
            0.427f to 0.519f,
            0.519f to 0.592f,
            0.592f to 0.633f,
            0.633f to 0.731f,
            0.731f to 0.807f,
            0.807f to 0.896f,
            0.896f to 1.000f
        )
        SoundType.ATHAN_BOKHARI -> listOf(
            0.000f to 0.076f,
            0.076f to 0.156f,
            0.156f to 0.218f,
            0.218f to 0.307f,
            0.307f to 0.382f,
            0.382f to 0.466f,
            0.466f to 0.536f,
            0.536f to 0.602f,
            0.602f to 0.687f,
            0.687f to 0.760f,
            0.760f to 0.902f,
            0.902f to 1.000f
        )
        SoundType.ATHAN_DOSARI -> listOf(
            0.000f to 0.082f,
            0.082f to 0.187f,
            0.187f to 0.278f,
            0.278f to 0.365f,
            0.365f to 0.443f,
            0.443f to 0.523f,
            0.523f to 0.583f,
            0.583f to 0.654f,
            0.654f to 0.709f,
            0.709f to 0.771f,
            0.771f to 0.856f,
            0.856f to 1.000f
        )
        SoundType.ATHAN_QATAMI -> listOf(
            0.000f to 0.101f,
            0.101f to 0.199f,
            0.199f to 0.281f,
            0.281f to 0.357f,
            0.357f to 0.438f,
            0.438f to 0.505f,
            0.505f to 0.580f,
            0.580f to 0.666f,
            0.666f to 0.733f,
            0.733f to 0.820f,
            0.820f to 0.892f,
            0.892f to 1.000f
        )
        SoundType.ATHAN_TURKI -> listOf(
            0.000f to 0.061f,
            0.061f to 0.140f,
            0.140f to 0.216f,
            0.216f to 0.298f,
            0.298f to 0.380f,
            0.380f to 0.471f,
            0.471f to 0.552f,
            0.552f to 0.658f,
            0.658f to 0.737f,
            0.737f to 0.841f,
            0.841f to 0.915f,
            0.915f to 1.000f
        )
        else -> listOf(
            0.000f to 0.083f,
            0.083f to 0.194f,
            0.194f to 0.288f,
            0.288f to 0.372f,
            0.372f to 0.450f,
            0.450f to 0.531f,
            0.531f to 0.610f,
            0.610f to 0.700f,
            0.700f to 0.778f,
            0.778f to 0.864f,
            0.864f to 0.934f,
            0.934f to 1.000f
        )
    }

    return STANDARD_ATHAN_PHRASES.mapIndexed { idx, p ->
        SynchronizedAthanPhrase(
            id = idx,
            arabicPhrase = p.arabicPhrase,
            transliterationEn = p.transliterationEn,
            sunnahResponseAr = p.sunnahResponseAr,
            sunnahResponseEn = p.sunnahResponseEn,
            startFraction = muezzinFractions[idx].first,
            endFraction = muezzinFractions[idx].second,
            repetitionBadge = p.repetitionBadge
        )
    }
}

fun getKnownSoundDurationMs(soundType: SoundType): Long {
    return when (soundType) {
        SoundType.ATHAN_MAKKAH -> 245_542L
        SoundType.ATHAN_NAIF_SALEH -> 210_438L
        SoundType.ATHAN_MADINAH -> 250_488L
        SoundType.ATHAN_ZAHRANI -> 157_018L
        SoundType.ATHAN_AQSA -> 237_188L
        SoundType.ATHAN_EGYPT -> 203_512L
        SoundType.ATHAN_HUSSARY -> 126_784L
        SoundType.ATHAN_AFASY -> 256_090L
        SoundType.ATHAN_ABDULBASIT -> 243_267L
        SoundType.ATHAN_MANSHI -> 234_199L
        SoundType.ATHAN_BOKHARI -> 281_174L
        SoundType.ATHAN_DOSARI -> 182_268L
        SoundType.ATHAN_QATAMI -> 134_527L
        SoundType.ATHAN_TURKI -> 243_514L
        SoundType.ATHAN_FAJR -> 288_228L
        SoundType.ATHAN_MAKKAH_FAJR -> 297_103L
        SoundType.IQAMA_FULL -> 43_236L
        SoundType.IQAMA_MADINAH -> 42_182L
        SoundType.IQAMA_AQSA -> 51_147L
        SoundType.IQAMA_AFASY -> 37_268L
        SoundType.IQAMA_HARAM_FAST -> 44_769L
        SoundType.IQAMA_MAKKAH_ABBAS -> 46_381L
        SoundType.IQAMA_SHORT_TAKBEER -> 21_525L
        SoundType.DUA_AFTER_ATHAN -> 21_008L
        SoundType.TAWASHIH_NAQSHBANDI -> 208_008L
        SoundType.TAWASHIH_FASHNI -> 127_300L
        SoundType.TAWASHIH_NAQSHBANDI_AGHIBU -> 180_130L
        SoundType.TAWASHIH_TOBAR -> 202_260L
        SoundType.TAWASHIH_IMRAN -> 144_720L
        SoundType.TAWASHIH_TOBAR_JALLA -> 237_090L
        SoundType.AZKAR_AFTER_PRAYER -> 23_590L
        SoundType.ALERT_ISTIGHFAR_TASBIH -> 13_270L
        SoundType.ALERT_PRE_JUMUAH -> 25_391L
        SoundType.ALERT_HAYYA_ALAS_SALAH -> 27_280L
        SoundType.ALERT_VOICE_RABBANA_AQIM -> 19_749L
        SoundType.ALERT_VOICE_INNAS_SALATA -> 18_780L
        SoundType.ALERT_VOICE_WA_ISTAEENU -> 26_253L
        SoundType.ALERT_VOICE_AQIMIS_SALATA -> 9_220L
        SoundType.ALERT_VOICE_QAD_AFLAHA -> 6_820L
        SoundType.ALERT_VOICE_YA_AYYUHA_IRKAOO -> 12_620L
        SoundType.ALERT_VOICE_ALA_BIDHIKRILLAH -> 18_420L
        SoundType.ALERT_VOICE_UDHKURUNI -> 8_120L
        SoundType.IMMEDIATE_SALAH_YA_MUSLIMEEN -> 11_000L
        SoundType.IMMEDIATE_ILLA_SALATI -> 13_500L
        SoundType.IMMEDIATE_AQIM_SALATAK -> 23_000L
        SoundType.IMMEDIATE_HAYYA_DIRECT -> 28_000L
        SoundType.IFTAR_CANNON -> 10_057L
        SoundType.SUHOOR_MESAHARATY -> 8_986L
        SoundType.RAMADAN_WELCOME_AYAH -> 20_950L
        SoundType.EID_TAKBEERAT -> 45_584L
        SoundType.HAJJ_TALBIYAH -> 24_477L
        else -> 240_000L
    }
}

fun formatMillisAsMmSs(millis: Long): String {
    val totalSecs = (millis / 1000L).coerceAtLeast(0L)
    val mins = totalSecs / 60L
    val secs = totalSecs % 60L
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

data class SunnahRawatibSummary(
    val beforeBadgeAr: String,
    val afterBadgeAr: String,
    val fullNoteAr: String,
    val fullNoteEn: String
)

fun getSunnahRawatibSummary(
    prayerType: PrayerType,
    isFridayToday: Boolean
): SunnahRawatibSummary {
    return when (prayerType) {
        PrayerType.FAJR -> SunnahRawatibSummary(
            beforeBadgeAr = "قبلها: ركعتان (سنة الفجر)",
            afterBadgeAr = "بعدها: أذكار الصباح",
            fullNoteAr = "✨ سنة الفجر: ركعتا الفجر خيرٌ من الدنيا وما فيها (تُصلى قبل الفريضة)",
            fullNoteEn = "✨ Fajr Sunnah: 2 Rak'ahs before Fajr are better than the world and all it contains"
        )
        PrayerType.SUNRISE -> SunnahRawatibSummary(
            beforeBadgeAr = "صلاة الضحى: ركعتان إلى ٨",
            afterBadgeAr = "صدقة عن ٣٦٠ مفصلاً",
            fullNoteAr = "✨ صلاة الضحى (الأوابين): أقلها ركعتان وتعدل ٣٦٠ صدقة",
            fullNoteEn = "✨ Duha Prayer: At least 2 Rak'ahs, equal to 360 charities"
        )
        PrayerType.DHUHR -> if (isFridayToday) {
            SunnahRawatibSummary(
                beforeBadgeAr = "قبلها: التبكير والغسل والكهف",
                afterBadgeAr = "بعد الجمعة: ٤ ركعات أو ركعتان",
                fullNoteAr = "✨ سنن الجمعة: الاغتسال والتبكير وسورة الكهف، وبعد صلاة الجمعة ٤ ركعات (أو ركعتان في البيت)",
                fullNoteEn = "✨ Jumu'ah Sunnahs: Ghusl, early arrival, Surah Al-Kahf, and 4 or 2 Rak'ahs after Jumu'ah"
            )
        } else {
            SunnahRawatibSummary(
                beforeBadgeAr = "قبلها: ٤ ركعات راتبة",
                afterBadgeAr = "بعدها: ركعتان راتبة",
                fullNoteAr = "✨ السنن الرواتب للظهر: ٤ ركعات قبل الفريضة وركعتان بعدها (أو ٤ بعدها)",
                fullNoteEn = "✨ Dhuhr Rawatib: 4 Rak'ahs before and 2 Rak'ahs after"
            )
        }
        PrayerType.ASR -> SunnahRawatibSummary(
            beforeBadgeAr = "قبلها: ٤ ركعات مستحبة",
            afterBadgeAr = "بعدها: أذكار المساء",
            fullNoteAr = "✨ سنة العصر: «رَحِمَ اللَّهُ امْرَأً صَلَّى قَبْلَ الْعَصْرِ أَرْبَعًا»",
            fullNoteEn = "✨ Asr Sunnah: May Allah have mercy on one who prays 4 Rak'ahs before Asr"
        )
        PrayerType.MAGHRIB -> SunnahRawatibSummary(
            beforeBadgeAr = "قبلها: ركعتان خفيفتان",
            afterBadgeAr = "بعدها: ركعتان راتبة",
            fullNoteAr = "✨ السنن الرواتب للمغرب: ركعتان بعد الفريضة في البيت",
            fullNoteEn = "✨ Maghrib Rawatib: 2 Rak'ahs after the obligatory prayer"
        )
        PrayerType.ISHA -> SunnahRawatibSummary(
            beforeBadgeAr = "قبلها: ركعتان بين الأذانين",
            afterBadgeAr = "بعدها: ركعتان راتبة + الوتر",
            fullNoteAr = "✨ السنن الرواتب للعشاء: ركعتان بعد الفريضة + صلاة الوتر قبل النوم",
            fullNoteEn = "✨ Isha Rawatib: 2 Rak'ahs after the obligatory prayer + Witr"
        )
    }
}
