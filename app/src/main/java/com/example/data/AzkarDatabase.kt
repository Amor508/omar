package com.example.data

import com.example.model.AzkarCategory
import com.example.model.AzkarItem

object AzkarDatabase {

    val ITEMS_BY_CATEGORY: Map<AzkarCategory, List<AzkarItem>> by lazy {
        AZKAR_ITEMS.groupBy { it.category }
    }

    val ITEMS_BY_ID: Map<Int, AzkarItem> by lazy {
        AZKAR_ITEMS.associateBy { it.id }
    }

    fun getItemsByCategory(category: AzkarCategory): List<AzkarItem> =
        ITEMS_BY_CATEGORY[category] ?: emptyList()

    val AZKAR_ITEMS: List<AzkarItem> by lazy {
        listOf(
        // ==========================================
        // 1. أذكار الصباح (MORNING)
        // ==========================================
        AzkarItem(
            id = 101,
            category = AzkarCategory.MORNING,
            arabicText = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لاَ إِلَهَ إِلاَّ اللَّهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَذَا الْيَوْمِ وَخَيْرَ مَا بَعْدَهُ، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَذَا الْيَوْمِ وَشَرِّ مَا بَعْدَهُ، رَبِّ أَعُوذُ بِكَ مِنَ الْكَسَلِ وَسُوءِ الْكِبَرِ، رَبِّ أَعُوذُ بِكَ مِنْ عَذَابٍ فِي النَّارِ وَعَذَابٍ فِي الْقَبْرِ.",
            translationEn = "We have reached the morning and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshipped except Allah alone, without partner...",
            virtueAr = "رواه مسلم - من قالها حين يصبح أُعطي خير يومه وحُفظ من شره",
            virtueEn = "Sahih Muslim - Protection and goodness for the entire day",
            attributionAr = "حديث نبوي شريف",
            attributionEn = "Prophetic Hadith",
            targetCount = 1
        ),
        AzkarItem(
            id = 102,
            category = AzkarCategory.MORNING,
            arabicText = "اللَّهُمَّ أَنْتَ رَبِّي لاَ إِلَهَ إِلاَّ أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لاَ يَغْفِرُ الذُّنُوبَ إِلاَّ أَنْتَ.",
            translationEn = "O Allah, You are my Lord, there is no deity except You. You created me and I am Your servant, and I abide to Your covenant and promise as best I can...",
            virtueAr = "رواه البخاري - سيد الاستغفار: من قالها موقناً بها حين يصبح فمات من يومه دخل الجنة",
            virtueEn = "Sahih Bukhari - The Master Supplication for Forgiveness",
            attributionAr = "سيد الاستغفار",
            attributionEn = "Sayyid Al-Istighfar",
            targetCount = 1
        ),
        AzkarItem(
            id = 103,
            category = AzkarCategory.MORNING,
            arabicText = "اللَّهُ لاَ إِلَٰهَ إِلاَّ هُوَ الْحَيُّ الْقَيُّومُ ۚ لاَ تَأْخُذُهُ سِنَةٌ وَلاَ نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلاَّ بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلاَ يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلاَّ بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالأَرْضَ ۖ وَلاَ يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ.",
            translationEn = "Ayat Al-Kursi (Surah Al-Baqarah 2:255) - Allah! There is no deity except Him, the Ever-Living, the Sustainer of all existence...",
            virtueAr = "من قالها حين يصبح أجير من الجن حتى يمسي",
            virtueEn = "Protected from Jinn and harm until evening",
            attributionAr = "آية الكرسي - البقرة ٢٥٥",
            attributionEn = "Ayat Al-Kursi",
            targetCount = 1
        ),
        AzkarItem(
            id = 104,
            category = AzkarCategory.MORNING,
            arabicText = "بِسْمِ اللَّهِ الَّذِي لاَ يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الأَرْضِ وَلاَ فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            translationEn = "In the Name of Allah with Whose Name nothing can harm on earth or in heaven, and He is the All-Hearing, the All-Knowing.",
            virtueAr = "رواه أبو داود والترمذي - من قالها ثلاثاً حين يصبح لم تصبه فجأة بلاء حتى يمسي",
            virtueEn = "Recited 3 times in the morning for protection against sudden calamity",
            attributionAr = "حديث نبوي شريف",
            attributionEn = "Prophetic Hadith",
            targetCount = 3
        ),
        AzkarItem(
            id = 105,
            category = AzkarCategory.MORNING,
            arabicText = "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ.",
            translationEn = "O Allah, by Your leave we have reached the morning and by Your leave we have reached the evening, by Your leave we live and die, and unto You is our resurrection.",
            virtueAr = "رواه الترمذي - تجديد التوكل وتفويض الأمر لله في مطلع اليوم",
            virtueEn = "Sunan At-Tirmidhi - Renewing reliance upon Allah at daybreak",
            attributionAr = "حديث نبوي شريف",
            attributionEn = "Prophetic Hadith",
            targetCount = 1
        ),
        AzkarItem(
            id = 106,
            category = AzkarCategory.MORNING,
            arabicText = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالإِسْلاَمِ دِينًا، وَبِمُحَمَّدٍ ﷺ نَبِيًّا.",
            translationEn = "I am pleased with Allah as my Lord, with Islam as my religion, and with Muhammad ﷺ as my Prophet.",
            virtueAr = "من قالها ثلاثاً حين يصبح وحين يمسي كان حقاً على الله أن يرضيه يوم القيامة",
            virtueEn = "Allah promises to please whoever recites it 3 times morning and evening",
            attributionAr = "حديث نبوي شريف",
            attributionEn = "Prophetic Hadith",
            targetCount = 3
        ),
        AzkarItem(
            id = 107,
            category = AzkarCategory.MORNING,
            arabicText = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ، وَلاَ تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ.",
            translationEn = "O Ever-Living, O Sustainer, in Your mercy I seek relief; set right all my affairs and do not leave me to myself even for the blink of an eye.",
            virtueAr = "وصية النبي ﷺ لفاطمة رضي الله عنها أن تقولها إذا أصبحت وإذا أمست",
            virtueEn = "The Prophet's ﷺ counsel to his daughter Fatimah morning and evening",
            attributionAr = "وصية نبوية",
            attributionEn = "Prophetic Counsel",
            targetCount = 3
        ),
        AzkarItem(
            id = 108,
            category = AzkarCategory.MORNING,
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ: عَدَدَ خَلْقِهِ، وَرِضَا نَفْسِهِ، وَزِنَةَ عَرْشِهِ، وَمِدَادَ كَلِمَاتِهِ.",
            translationEn = "Glory is to Allah and praise is to Him, by the number of His creation, by His pleasure, by the weight of His Throne, and by the ink of His words.",
            virtueAr = "رواه مسلم - تعدل أضعاف التسبيح والذكر من الفجر إلى الضحى",
            virtueEn = "Sahih Muslim - Multiplied reward outweighing hours of glorification",
            attributionAr = "حديث جويرية رضي الله عنها",
            attributionEn = "Sahih Muslim",
            targetCount = 3
        ),
        AzkarItem(
            id = 109,
            category = AzkarCategory.MORNING,
            arabicText = "اللَّهُمَّ عَافِنِي فِي بَدَنِي، اللَّهُمَّ عَافِنِي فِي سَمْعِي، اللَّهُمَّ عَافِنِي فِي بَصَرِي، لاَ إِلَهَ إِلاَّ أَنْتَ. اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْكُفْرِ وَالْفَقْرِ، وَأَعُوذُ بِكَ مِنْ عَذَابِ الْقَبْرِ، لاَ إِلَهَ إِلاَّ أَنْتَ.",
            translationEn = "O Allah, grant health to my body, grant health to my hearing, grant health to my sight. There is no deity except You...",
            virtueAr = "رواه أبو داود - حفظ الجوارح والعافية من الفقر وعذاب القبر",
            virtueEn = "Sunan Abi Dawud - Preservation of health, faculties, and faith",
            attributionAr = "حديث نبوي شريف",
            attributionEn = "Prophetic Hadith",
            targetCount = 3
        ),
        AzkarItem(
            id = 110,
            category = AzkarCategory.MORNING,
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالآخِرَةِ، اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي دِينِي وَدُنْيَايَ وَأَهْلِي وَمَالِي، اللَّهُمَّ اسْتُرْ عَوْرَاتِي، وَآمِنْ رَوْعَاتِي، اللَّهُمَّ احْفَظْنِي مِنْ بَيْنِ يَدَيَّ، وَمِنْ خَلْفِي، وَعَنْ يَمِينِي، وَعَنْ شِمَالِي، وَمِنْ فَوْقِي، وَأَعُوذُ بِعَظَمَتِكَ أَنْ أُغْتَالَ مِنْ تَحْتِي.",
            translationEn = "O Allah, I ask You for pardon and well-being in this life and the next. O Allah, I ask You for pardon and well-being in my religion, my worldly affairs, my family and my wealth...",
            virtueAr = "رواه أبو داود وابن ماجه - لم يكن رسول الله ﷺ يدع هؤلاء الدعوات حين يصبح وحين يمسي",
            virtueEn = "The Prophet ﷺ never left these supplications morning and evening",
            attributionAr = "حديث ابن عمر رضي الله عنهما",
            attributionEn = "Sunan Abi Dawud",
            targetCount = 1
        ),
        AzkarItem(
            id = 111,
            category = AzkarCategory.MORNING,
            arabicText = "حَسْبِيَ اللَّهُ لاَ إِلَهَ إِلاَّ هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ.",
            translationEn = "Allah is sufficient for me; there is no deity except Him. On Him I rely, and He is the Lord of the Mighty Throne.",
            virtueAr = "من قالها حين يصبح وحين يمسي سبع مرات كفاه الله ما أهمه من أمر الدنيا والآخرة",
            virtueEn = "Whoever says it 7 times, Allah will suffice him against whatever worries him",
            attributionAr = "أثر أبي الدرداء المرفوع",
            attributionEn = "Sunan Abi Dawud",
            targetCount = 7
        ),
        AzkarItem(
            id = 112,
            category = AzkarCategory.MORNING,
            arabicText = "أَصْبَحْنَا عَلَى فِطْرَةِ الإِسْلاَمِ، وَعَلَى كَلِمَةِ الإِخْلاَصِ، وَعَلَى دِينِ نَبِيِّنَا مُحَمَّدٍ ﷺ، وَعَلَى مِلَّةِ أَبِينَا إِبْرَاهِيمَ حَنِيفًا مُسْلِمًا وَمَا كَانَ مِنَ الْمُشْرِكِينَ.",
            translationEn = "We rise upon the natural religion of Islam, the word of pure faith, the religion of our Prophet Muhammad ﷺ, and the way of our father Ibrahim...",
            virtueAr = "رواه أحمد بإسناد صحيح - تجديد العهد على التوحيد والفطرة كل صباح",
            virtueEn = "Musnad Ahmad - Affirming pure monotheism every morning",
            attributionAr = "حديث نبوي شريف",
            attributionEn = "Musnad Ahmad",
            targetCount = 1
        ),

        // ==========================================
        // 2. أذكار المساء (EVENING)
        // ==========================================
        AzkarItem(
            id = 201,
            category = AzkarCategory.EVENING,
            arabicText = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لاَ إِلَهَ إِلاَّ اللَّهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَذِهِ اللَّيْلَةِ وَخَيْرَ مَا بَعْدَهَا، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَذِهِ اللَّيْلَةِ وَشَرِّ مَا بَعْدَهَا، رَبِّ أَعُوذُ بِكَ مِنَ الْكَسَلِ وَسُوءِ الْكِبَرِ، رَبِّ أَعُوذُ بِكَ مِنْ عَذَابٍ فِي النَّارِ وَعَذَابٍ فِي الْقَبْرِ.",
            translationEn = "We have reached the evening and at this very time all sovereignty belongs to Allah, and all praise is for Allah...",
            virtueAr = "رواه مسلم - من قالها حين يمسي حُفظ في ليلته وأُعطي خيرها",
            virtueEn = "Sahih Muslim - Protection and blessing throughout the night",
            attributionAr = "حديث نبوي شريف",
            attributionEn = "Sahih Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 202,
            category = AzkarCategory.EVENING,
            arabicText = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.",
            translationEn = "I seek refuge in the perfect words of Allah from the evil of what He has created.",
            virtueAr = "رواه مسلم - من قالها حين يمسي ثلاث مرات لم يضره شيء في تلك الليلة",
            virtueEn = "Sahih Muslim - Protects against all harm and stings at night",
            attributionAr = "حديث نبوي شريف",
            attributionEn = "Sahih Muslim",
            targetCount = 3
        ),
        AzkarItem(
            id = 203,
            category = AzkarCategory.EVENING,
            arabicText = "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ.",
            translationEn = "O Allah, by Your leave we have reached the evening and by Your leave we have reached the morning, by Your leave we live and die, and unto You is our return.",
            virtueAr = "رواه الترمذي - تفويض الأمر لله عند إقبال الليل",
            virtueEn = "Sunan At-Tirmidhi - Entrusting the soul to Allah at nightfall",
            attributionAr = "حديث نبوي شريف",
            attributionEn = "Sunan At-Tirmidhi",
            targetCount = 1
        ),
        AzkarItem(
            id = 204,
            category = AzkarCategory.EVENING,
            arabicText = "آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ ۚ كُلٌّ آمَنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ لَا نُفَرِّقُ بَيْنَ أَحَدٍ مِّن رُّسُلِهِ ۚ وَقَالُوا سَمِعْنَا وَأَطَعْنَا ۖ غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ الْمَصِيرُ. لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا ۚ لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا اكْتَسَبَتْ ۗ رَبَّنَا لَا تُؤَاخِذْنَا إِن نَّسِينَا أَوْ أَخْطَأْنَا ۚ رَبَّنَا وَلَا تَحْمِلْ عَلَيْنَا إِصْرًا كَمَا حَمَلْتَهُ عَلَى الَّذِينَ مِن قَبْلِنَا ۚ رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِهِ ۖ وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا ۚ أَنتَ مَوْلَانَا فَانصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ.",
            translationEn = "Last two verses of Surah Al-Baqarah (2:285-286): The Messenger has believed in what was revealed to him from his Lord, and so have the believers...",
            virtueAr = "رواه البخاري ومسلم - من قرأ بالآيتين من آخر سورة البقرة في ليلة كفتاه",
            virtueEn = "Sahih Bukhari & Muslim - Whoever recites them at night, they will suffice him",
            attributionAr = "خواتيم سورة البقرة",
            attributionEn = "Al-Baqarah 285-286",
            targetCount = 1
        ),
        AzkarItem(
            id = 205,
            category = AzkarCategory.EVENING,
            arabicText = "اللَّهُمَّ عَالِمَ الْغَيْبِ وَالشَّهَادَةِ فَاطِرَ السَّمَاوَاتِ وَالأَرْضِ، رَبَّ كُلِّ شَيْءٍ وَمَلِيكَهُ، أَشْهَدُ أَنْ لاَ إِلَهَ إِلاَّ أَنْتَ، أَعُوذُ بِكَ مِنْ شَرِّ نَفْسِي، وَمِنْ شَرِّ الشَّيْطَانِ وَشِرْكِهِ، وَأَنْ أَقْتَرِفَ عَلَى نَفْسِي سُوءًا أَوْ أَجُرَّهُ إِلَى مُسْلِمٍ.",
            translationEn = "O Allah, Knower of the unseen and the witnessed, Creator of the heavens and the earth, Lord and Sovereign of all things, I bear witness that none has the right to be worshipped except You. I seek refuge in You from the evil of my own self and from the evil and traps of Satan...",
            virtueAr = "رواه الترمذي وأبو داود - علمه النبي ﷺ لأبي بكر الصديق ليقوله إذا أصبح وإذا أمسى وإذا أخذ مضجعه",
            virtueEn = "Taught by the Prophet ﷺ to Abu Bakr As-Siddiq for morning, evening, and bedtime",
            attributionAr = "وصية النبي ﷺ لأبي بكر الصديق",
            attributionEn = "Sunan At-Tirmidhi",
            targetCount = 1
        ),
        AzkarItem(
            id = 206,
            category = AzkarCategory.EVENING,
            arabicText = "بِسْمِ اللَّهِ الَّذِي لاَ يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الأَرْضِ وَلاَ فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            translationEn = "In the Name of Allah with Whose Name nothing can harm on earth or in heaven, and He is the All-Hearing, the All-Knowing.",
            virtueAr = "من قالها ثلاثاً حين يمسي لم تصبه فجأة بلاء حتى يصبح",
            virtueEn = "Recited 3 times in the evening for protection until morning",
            attributionAr = "حديث نبوي شريف",
            attributionEn = "Prophetic Hadith",
            targetCount = 3
        ),
        AzkarItem(
            id = 207,
            category = AzkarCategory.EVENING,
            arabicText = "اللَّهُمَّ إِنِّي أَمْسَيْتُ أُشْهِدُكَ، وَأُشْهِدُ حَمَلَةَ عَرْشِكَ، وَمَلاَئِكَتَكَ، وَجَمِيعَ خَلْقِكَ، أَنَّكَ أَنْتَ اللَّهُ لاَ إِلَهَ إِلاَّ أَنْتَ وَحْدَكَ لاَ شَرِيكَ لَكَ، وَأَنَّ مُحَمَّدًا عَبْدُكَ وَرَسُولُكَ.",
            translationEn = "O Allah, verily I have reached the evening and call on You, the bearers of Your throne, Your angels, and all of Your creation to witness that You are Allah, none has the right to be worshipped except You...",
            virtueAr = "من قالها أربع مرات أعتقه الله من النار",
            virtueEn = "Recited 4 times for emancipation from the Fire",
            attributionAr = "سنن أبي داود",
            attributionEn = "Sunan Abi Dawud",
            targetCount = 4
        ),
        AzkarItem(
            id = 208,
            category = AzkarCategory.EVENING,
            arabicText = "اللَّهُمَّ مَا أَمْسَى بِي مِنْ نِعْمَةٍ أَوْ بِأَحَدٍ مِنْ خَلْقِكَ فَمِنْكَ وَحْدَكَ لاَ شَرِيكَ لَكَ، فَلَكَ الْحَمْدُ وَلَكَ الشُّكْرُ.",
            translationEn = "O Allah, whatever blessing has been received by me or anyone of Your creation this evening is from You alone, without partner; so for You is all praise and unto You all thanks.",
            virtueAr = "من قالها حين يمسي فقد أدى شكر ليلته",
            virtueEn = "Whoever says it in the evening has fulfilled the gratitude of his night",
            attributionAr = "سنن أبي داود",
            attributionEn = "Sunan Abi Dawud",
            targetCount = 1
        ),
        AzkarItem(
            id = 209,
            category = AzkarCategory.EVENING,
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ.",
            translationEn = "Glory is to Allah and praise is to Him.",
            virtueAr = "رواه مسلم - من قالها حين يصبح وحين يمسي مائة مرة لم يأتِ أحد يوم القيامة بأفضل مما جاء به",
            virtueEn = "Sahih Muslim - Recited 100 times for unmatched reward on the Day of Judgment",
            attributionAr = "صحيح مسلم",
            attributionEn = "Sahih Muslim",
            targetCount = 100
        ),

        // ==========================================
        // 3. أذكار بعد الصلاة (POST_PRAYER)
        // ==========================================
        AzkarItem(
            id = 301,
            category = AzkarCategory.POST_PRAYER,
            arabicText = "أَسْتَغْفِرُ اللَّهَ، أَسْتَغْفِرُ اللَّهَ، أَسْتَغْفِرُ اللَّهَ... اللَّهُمَّ أَنْتَ السَّلاَمُ وَمِنْكَ السَّلاَمُ، تَبَارَكْتَ يَا ذَا الْجَلاَلِ وَالإِكْرَامِ.",
            translationEn = "I seek forgiveness from Allah (3x). O Allah, You are Peace and from You comes peace, blessed are You, O Owner of majesty and honor.",
            virtueAr = "رواه مسلم - كان رسول الله ﷺ إذا انصرف من صلاته استغفر ثلاثاً وقال هذا الدعاء المبارك",
            virtueEn = "Sunnah immediately following every obligatory prayer",
            attributionAr = "صحيح مسلم",
            attributionEn = "Sahih Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 302,
            category = AzkarCategory.POST_PRAYER,
            arabicText = "لاَ إِلَهَ إِلاَّ اللَّهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، لاَ حَوْلَ وَلاَ قُوَّةَ إِلاَّ بِاللَّهِ، لاَ إِلَهَ إِلاَّ اللَّهُ، وَلاَ نَعْبُدُ إِلاَّ إِيَّاهُ، لَهُ النِّعْمَةُ وَلَهُ الْفَضْلُ وَلَهُ الثَّنَاءُ الْحَسَنُ، لاَ إِلَهَ إِلاَّ اللَّهُ مُخْلِصِينَ لَهُ الدِّينَ وَلَوْ كَرِهَ الْكَافِرُونَ.",
            translationEn = "None has the right to be worshipped but Allah alone, without partner. His is the dominion and praise...",
            virtueAr = "رواه مسلم عن عبد الله بن الزبير رضي الله عنهما - التهليل والثناء عقب كل صلاة مكتوبة",
            virtueEn = "Praises and declaration of Tawheed after prayer",
            attributionAr = "صحيح مسلم",
            attributionEn = "Sahih Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 303,
            category = AzkarCategory.POST_PRAYER,
            arabicText = "اللَّهُمَّ لاَ مَانِعَ لِمَا أَعْطَيْتَ، وَلاَ مُعْطِيَ لِمَا مَنَعْتَ، وَلاَ يَنْفَعُ ذَا الْجَدِّ مِنْكَ الْجَدُّ.",
            translationEn = "O Allah, none can prevent what You give, nor can anyone give what You prevent, nor can wealth benefit against You.",
            virtueAr = "رواه البخاري ومسلم - كان المغيرة بن شعبة يمليها مما سمعه من النبي ﷺ دبر كل صلاة",
            virtueEn = "Authentic supplication affirmed by the Prophet ﷺ",
            attributionAr = "متفق عليه",
            attributionEn = "Bukhari & Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 304,
            category = AzkarCategory.POST_PRAYER,
            arabicText = "سُبْحَانَ اللَّهِ",
            translationEn = "SubhanAllah (Glory be to Allah)",
            virtueAr = "تُسبح 33 مرة فيعظم أجرك وتُحط خطاياك",
            virtueEn = "Glorification 33 times",
            attributionAr = "صحيح مسلم",
            attributionEn = "Sahih Muslim",
            targetCount = 33
        ),
        AzkarItem(
            id = 305,
            category = AzkarCategory.POST_PRAYER,
            arabicText = "الْحَمْدُ لِلَّهِ",
            translationEn = "Alhamdulillah (All praise is due to Allah)",
            virtueAr = "تحمد الله 33 مرة فتملأ ميزانك بالحسنات",
            virtueEn = "Praise 33 times",
            attributionAr = "صحيح مسلم",
            attributionEn = "Sahih Muslim",
            targetCount = 33
        ),
        AzkarItem(
            id = 306,
            category = AzkarCategory.POST_PRAYER,
            arabicText = "اللَّهُ أَكْبَرُ",
            translationEn = "Allahu Akbar (Allah is the Greatest)",
            virtueAr = "تكبر 33 مرة إجلالاً وتعظيماً لله عز وجل",
            virtueEn = "Takbeer 33 times",
            attributionAr = "صحيح مسلم",
            attributionEn = "Sahih Muslim",
            targetCount = 33
        ),
        AzkarItem(
            id = 307,
            category = AzkarCategory.POST_PRAYER,
            arabicText = "لاَ إِلَهَ إِلاَّ اللَّهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            translationEn = "None has the right to be worshipped except Allah alone, with no partner...",
            virtueAr = "تمام المائة: غُفرت خطاياه وإن كانت مثل زبد البحر",
            virtueEn = "Completing the 100th dhikr: sins are forgiven even if like sea foam",
            attributionAr = "صحيح مسلم",
            attributionEn = "Sahih Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 308,
            category = AzkarCategory.POST_PRAYER,
            arabicText = "اللَّهُ لاَ إِلَٰهَ إِلاَّ هُوَ الْحَيُّ الْقَيُّومُ ۚ لاَ تَأْخُذُهُ سِنَةٌ وَلاَ نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلاَّ بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلاَ يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلاَّ بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالأَرْضَ ۖ وَلاَ يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ.",
            translationEn = "Ayat Al-Kursi (Surah Al-Baqarah 255)",
            virtueAr = "من قرأ آية الكرسي دبر كل صلاة مكتوبة لم يمنعه من دخول الجنة إلا أن يموت",
            virtueEn = "Whoever recites it after prayer, nothing prevents him from Paradise except death",
            attributionAr = "رواه النسائي وصححه ابن حبان",
            attributionEn = "An-Nasa'i",
            targetCount = 1
        ),
        AzkarItem(
            id = 309,
            category = AzkarCategory.POST_PRAYER,
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ. قُلْ هُوَ اللَّهُ أَحَدٌ. اللَّهُ الصَّمَدُ. لَمْ يَلِدْ وَلَمْ يُولَدْ. وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ.",
            translationEn = "Surah Al-Ikhlas",
            virtueAr = "تقرأ مرة بعد الظهر والعصر والعشاء، وثلاث مرات بعد الفجر والمغرب",
            virtueEn = "Recited once after Dhuhr/Asr/Isha, and 3x after Fajr/Maghrib",
            attributionAr = "سورة الإخلاص",
            attributionEn = "Surah Al-Ikhlas",
            targetCount = 1
        ),
        AzkarItem(
            id = 310,
            category = AzkarCategory.POST_PRAYER,
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ. قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ. مِن شَرِّ مَا خَلَقَ. وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ. وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ. وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ.",
            translationEn = "Surah Al-Falaq",
            virtueAr = "المعوذات دبر كل صلاة حرز وأمان من كل شر وحسد",
            virtueEn = "Recited for divine protection after prayer",
            attributionAr = "سورة الفلق",
            attributionEn = "Surah Al-Falaq",
            targetCount = 1
        ),
        AzkarItem(
            id = 311,
            category = AzkarCategory.POST_PRAYER,
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ. قُلْ أَعُوذُ بِرَبِّ النَّاسِ. مَلِكِ النَّاسِ. إِلَٰهِ النَّاسِ. مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ. الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ. مِنَ الْجِنَّةِ وَالنَّاسِ.",
            translationEn = "Surah An-Nas",
            virtueAr = "سورة الناس للحفظ والتحصين من الوساوس والشرور",
            virtueEn = "Protection from whispers and evil",
            attributionAr = "سورة الناس",
            attributionEn = "Surah An-Nas",
            targetCount = 1
        ),
        AzkarItem(
            id = 312,
            category = AzkarCategory.POST_PRAYER,
            arabicText = "لاَ إِلَهَ إِلاَّ اللَّهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، يُحْيِي وَيُمِيتُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            translationEn = "None has the right to be worshipped except Allah alone, without partner. His is dominion and praise, He gives life and causes death, and He is over all things capable.",
            virtueAr = "تقال 10 مرات بعد صلاتي الفجر والمغرب، كُتبت له 10 حسنات وحُطت عنه 10 سيئات وكان في حرز من الشيطان",
            virtueEn = "Said 10 times after Fajr and Maghrib for great reward and safety",
            attributionAr = "سنن الترمذي",
            attributionEn = "Sunan At-Tirmidhi",
            targetCount = 10
        ),
        AzkarItem(
            id = 313,
            category = AzkarCategory.POST_PRAYER,
            arabicText = "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ.",
            translationEn = "O Allah, help me remember You, thank You, and worship You well.",
            virtueAr = "وصية النبي ﷺ لمعاذ بن جبل رضي الله عنه: «يا معاذ والله إني لأحبك، لا تدعنّ في دبر كل صلاة أن تقولها»",
            virtueEn = "Recommended by Prophet Muhammad ﷺ to Mu'adh ibn Jabal after every Salah",
            attributionAr = "وصية النبي ﷺ لمعاذ بن جبل",
            attributionEn = "Sunan Abi Dawud",
            targetCount = 1
        ),
        AzkarItem(
            id = 314,
            category = AzkarCategory.POST_PRAYER,
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلاً مُتَقَبَّلاً.",
            translationEn = "O Allah, I ask You for beneficial knowledge, good provision, and accepted deeds.",
            virtueAr = "رواه ابن ماجه وأحمد - كان النبي ﷺ يقولها إذا سلّم من صلاة الفجر",
            virtueEn = "Said following the Fajr prayer",
            attributionAr = "حديث أم سلمة رضي الله عنها",
            attributionEn = "Sunan Ibn Majah",
            targetCount = 1
        ),

        // ==========================================
        // 4. أذكار وأدعية السلف الصالح (SALAF_ATHKAR)
        // ==========================================
        AzkarItem(
            id = 1401,
            category = AzkarCategory.SALAF_ATHKAR,
            arabicText = "اللَّهُمَّ إِنِّي ظَلَمْتُ نَفْسِي ظُلْمًا كَثِيرًا، وَلاَ يَغْفِرُ الذُّنُوبَ إِلاَّ أَنْتَ، فَاغْفِرْ لِي مَغْفِرَةً مِنْ عِنْدِكَ وَارْحَمْنِي، إِنَّكَ أَنْتَ الْغَفُورُ الرَّحِيمُ.",
            translationEn = "O Allah, I have wronged myself greatly, and none forgives sins except You; so grant me forgiveness from Yourself and have mercy upon me, for You are the All-Forgiving, the Most Merciful.",
            virtueAr = "رواه البخاري ومسلم - الدعاء الذي علّمه النبي ﷺ لأبي بكر الصديق رضي الله عنه ليقوله في صلاته وخلواته",
            virtueEn = "Sahih Bukhari & Muslim - Taught to Abu Bakr As-Siddiq (may Allah be pleased with him)",
            attributionAr = "أبو بكر الصديق رضي الله عنه",
            attributionEn = "Abu Bakr As-Siddiq (RA)",
            targetCount = 1
        ),
        AzkarItem(
            id = 1402,
            category = AzkarCategory.SALAF_ATHKAR,
            arabicText = "اللَّهُمَّ اجْعَلْ عَمَلِي كُلَّهُ صَالِحًا، وَاجْعَلْهُ لِوَجْهِكَ خَالِصًا، وَلاَ تَجْعَلْ لِأَحَدٍ فِيهِ شَيْئًا.",
            translationEn = "O Allah, make all of my deeds righteous, make them purely for Your Face, and let no one else have any share in them.",
            virtueAr = "من أشهر أدعية أمير المؤمنين عمر بن الخطاب رضي الله عنه في تحقيق الإخلاص والقبول",
            virtueEn = "Famous supplication of Umar ibn Al-Khattab for pure sincerity in deeds",
            attributionAr = "عمر بن الخطاب رضي الله عنه",
            attributionEn = "Umar ibn Al-Khattab (RA)",
            targetCount = 3
        ),
        AzkarItem(
            id = 1403,
            category = AzkarCategory.SALAF_ATHKAR,
            arabicText = "اللَّهُمَّ تَوَفَّنِي مَعَ الأَبْرَارِ، وَلاَ تُخَلِّفْنِي فِي الأَشْرَارِ، وَأَلْحِقْنِي بِالأَخْيَارِ، وَاجْعَلْ قَتْلِي شَهَادَةً فِي سَبِيلِكَ، وَوَفَاتِي فِي بَلَدِ رَسُولِكَ ﷺ.",
            translationEn = "O Allah, take my soul among the righteous, do not leave me behind among the wicked, join me with the best of people...",
            virtueAr = "رواه البخاري وأحمد - من دعاء الفاروق عمر بن الخطاب رضي الله عنه في حسن الخاتمة ومرافقة الصالحين",
            virtueEn = "Reported in Sahih Bukhari - Supplication of Umar ibn Al-Khattab for a noble ending",
            attributionAr = "عمر بن الخطاب رضي الله عنه",
            attributionEn = "Umar ibn Al-Khattab (RA)",
            targetCount = 1
        ),
        AzkarItem(
            id = 1404,
            category = AzkarCategory.SALAF_ATHKAR,
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ إِيمَانًا لاَ يَرْتَدُّ، وَنَعِيمًا لاَ يَنْفَدُ، وَمُرَافَقَةَ مُحَمَّدٍ ﷺ فِي أَعْلَى جَنَّةِ الْخُلْدِ.",
            translationEn = "O Allah, I ask You for faith that never wavers, blessings that never end, and the companionship of Muhammad ﷺ in the highest level of Eternal Paradise.",
            virtueAr = "رواه أحمد وابن حبان وصححه الألباني - دعاء الصحابي الجليل عبد الله بن مسعود رضي الله عنه الذي أمن عليه النبي ﷺ",
            virtueEn = "Musnad Ahmad & Sahih Ibn Hibban - Supplication of Abdullah ibn Mas'ud (RA)",
            attributionAr = "عبد الله بن مسعود رضي الله عنه",
            attributionEn = "Abdullah ibn Mas'ud (RA)",
            targetCount = 1
        ),
        AzkarItem(
            id = 1405,
            category = AzkarCategory.SALAF_ATHKAR,
            arabicText = "رَبَّنَا أَصْلِحْ بَيْنَنَا، وَاهْدِنَا سُبُلَ السَّلاَمِ، وَنَجِّنَا مِنَ الظُّلُمَاتِ إِلَى النُّورِ، وَاصْرِفْ عَنَّا الْفَوَاحِشَ مَا ظَهَرَ مِنْهَا وَمَا بَطَنَ، وَبَارِكْ لَنَا فِي أَسْمَاعِنَا وَأَبْصَارِنَا وَقُلُوبِنَا وَأَزْوَاجِنَا وَذُرِّيَّاتِنَا، وَتُبْ عَلَيْنَا إِنَّكَ أَنْتَ التَّوَّابُ الرَّحِيمُ، وَاجْعَلْنَا شَاكِرِينَ لِنِعْمَتِكَ، مُثْنِينَ بِهَا، قَائِلِينَ بِهَا، وَأَتْمِمْهَا عَلَيْنَا.",
            translationEn = "Our Lord, reconcile between us, guide us to the paths of peace, deliver us from darkness into light, turn away from us all indecencies outward and inward, and bless our hearing, sight, hearts, spouses, and offspring...",
            virtueAr = "رواه البخاري في الأدب المفرد وصححه الألباني - كان ابن مسعود رضي الله عنه يعلمه أصحابه في التشهد والدعاء",
            virtueEn = "Al-Adab Al-Mufrad (Sahih) - Taught by Abdullah ibn Mas'ud to his companions",
            attributionAr = "عبد الله بن مسعود رضي الله عنه",
            attributionEn = "Abdullah ibn Mas'ud (RA)",
            targetCount = 1
        ),
        AzkarItem(
            id = 1406,
            category = AzkarCategory.SALAF_ATHKAR,
            arabicText = "اللَّهُمَّ كَفَى بِعِلْمِكَ عَنْ مَقَالِي، وَكَفَى بِكَرَمِكَ عَنْ سُؤَالِي، أَنْتَ لِي كَمَا أُحِبُّ، فَاجْعَلْنِي لَكَ كَمَا تُحِبُّ.",
            translationEn = "O Allah, Your knowledge suffices me from needing to explain, and Your generosity suffices me from asking; You are to me as I love, so make me to You as You love.",
            virtueAr = "من روائع المناجاة المأثورة عن الصحابة والتابعين في الانكسار بين يدي الله عز وجل",
            virtueEn = "Renowned supplication of the Righteous Predecessors expressing humble devotion",
            attributionAr = "من مناجاة السلف الصالح",
            attributionEn = "Righteous Predecessors",
            targetCount = 1
        ),
        AzkarItem(
            id = 1407,
            category = AzkarCategory.SALAF_ATHKAR,
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ تَفَرُّقِ الأَمْرِ، وَشَتَاتِ الْقَلْبِ، وَضِيقِ الصَّدْرِ، وَمِنْ أَنْ أُرَدَّ عَلَى عَقِبَيَّ بَعْدَ إِذْ هَدَيْتَنِي.",
            translationEn = "O Allah, I seek refuge in You from scattered affairs, a distracted heart, constriction of the chest, and turning back on my heels after You have guided me.",
            virtueAr = "مأثور عن الصحابي الجليل حكيم الأمة أبي الدرداء رضي الله عنه لجمع شتات القلب",
            virtueEn = "Transmitted from the noble Companion Abu Darda (RA) for serenity of heart",
            attributionAr = "أبو الدرداء رضي الله عنه",
            attributionEn = "Abu Darda (RA)",
            targetCount = 1
        ),
        AzkarItem(
            id = 1408,
            category = AzkarCategory.SALAF_ATHKAR,
            arabicText = "اللَّهُمَّ قَدْ نَامَتِ الْعُيُونُ، وَغَارَتِ النُّجُومُ، وَأَنْتَ حَيٌّ قَيُّومٌ؛ اللَّهُمَّ طَلَبِي لِلْجَنَّةِ بَطِيءٌ، وَهَرَبِي مِنَ النَّارِ ضَعِيفٌ، اللَّهُمَّ اجْعَلْ لِي عِنْدَكَ هُدًى تَرُدُّهُ إِلَيَّ يَوْمَ الْقِيَامَةِ، إِنَّكَ لاَ تُخْلِفُ الْمِيعَادَ.",
            translationEn = "O Allah, eyes have slept and stars have set, while You are the Ever-Living, the Sustainer. O Allah, my pursuit of Paradise is slow and my flight from the Fire is weak; O Allah, grant me guidance with You that You restore to me on the Day of Resurrection.",
            virtueAr = "رواه ابن أبي شيبة وأبو نعيم في الحلية - كان معاذ بن جبل رضي الله عنه يدعو به إذا قام من الليل يتهجد",
            virtueEn = "Hilyat Al-Awliya - Supplication of Mu'adh ibn Jabal during night prayer (Tahajjud)",
            attributionAr = "معاذ بن جبل رضي الله عنه",
            attributionEn = "Mu'adh ibn Jabal (RA)",
            targetCount = 1
        ),
        AzkarItem(
            id = 1409,
            category = AzkarCategory.SALAF_ATHKAR,
            arabicText = "اللَّهُمَّ إِنَّكَ تَعْلَمُ مَا نُخْفِي وَمَا نُعْلِنُ فَاغْفِرْ لَنَا، اللَّهُمَّ اجْعَلْنَا مِنْ أَئِمَّةِ الْمُتَّقِينَ، وَارْزُقْنَا خَشْيَتَكَ فِي الْغَيْبِ وَالشَّهَادَةِ.",
            translationEn = "O Allah, You know what we conceal and what we declare, so forgive us. O Allah, make us leaders among the pious and grant us fear of You in private and in public.",
            virtueAr = "من أدعية الصحابي الجليل عبد الله بن عمر رضي الله عنهما في الطواف والسحر",
            virtueEn = "Transmitted from Abdullah ibn Umar (RA) during Tawaf and pre-dawn hours",
            attributionAr = "عبد الله بن عمر رضي الله عنهما",
            attributionEn = "Abdullah ibn Umar (RA)",
            targetCount = 1
        ),
        AzkarItem(
            id = 1410,
            category = AzkarCategory.SALAF_ATHKAR,
            arabicText = "اللَّهُمَّ ارْضَ عَنَّا، فَإِنْ لَمْ تَرْضَ عَنَّا فَاعْفُ عَنَّا؛ فَإِنَّ الْمَوْلَى قَدْ يَعْفُو عَنْ عَبْدِهِ وَهُوَ عَنْهُ غَيْرُ رَاضٍ.",
            translationEn = "O Allah, be pleased with us; and if You are not pleased with us, then pardon us, for a Master may pardon his servant even when not fully pleased with him.",
            virtueAr = "من أبلغ أدعية التابعي الجليل مطرِّف بن عبد الله بن الشِّخِّير رحمه الله في التواضع لله",
            virtueEn = "Profound supplication of the great Tabi'i Mutarrif ibn Abdullah (may Allah have mercy on him)",
            attributionAr = "مطرِّف بن عبد الله الشِّخِّير رحمه الله",
            attributionEn = "Mutarrif ibn Abdullah (Tabi'i)",
            targetCount = 1
        ),
        AzkarItem(
            id = 1411,
            category = AzkarCategory.SALAF_ATHKAR,
            arabicText = "اللَّهُمَّ أَصْلِحْ لَنَا سَرَائِرَنَا، وَاشْرَحْ لَنَا صُدُورَنَا، وَيَسِّرْ لَنَا أُمُورَنَا، وَاجْعَلْ خَيْرَ أَعْمَالِنَا خَوَاتِيمَهَا، وَخَيْرَ أَيَّامِنَا يَوْمَ نَلْقَاكَ.",
            translationEn = "O Allah, rectify our inner secrets, expand our chests, ease our affairs, make the best of our deeds their endings, and the best of our days the day we meet You.",
            virtueAr = "من دعاء إمام التابعين الحسن البصري رحمه الله في إصلاح السريرة وحسن الختام",
            virtueEn = "Supplication of Imam Al-Hasan Al-Basri for inner purity and a blessed meeting with Allah",
            attributionAr = "الحسن البصري رحمه الله",
            attributionEn = "Imam Al-Hasan Al-Basri",
            targetCount = 1
        ),
        AzkarItem(
            id = 1412,
            category = AzkarCategory.SALAF_ATHKAR,
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ صِدْقَ التَّوَكُّلِ عَلَيْكَ، وَحُسْنَ الظَّنِّ بِكَ.",
            translationEn = "O Allah, I ask You for true reliance upon You and good expectation (Husn adh-Dhann) of You.",
            virtueAr = "رواه أبو نعيم في الحلية - دعاء التابعي الجليل سعيد بن جبير رحمه الله، فالتوكل وحسن الظن بالله جماع الإيمان",
            virtueEn = "Hilyat Al-Awliya - Supplication of Sa'id ibn Jubayr combining Tawakkul and good faith in Allah",
            attributionAr = "سعيد بن جبير رحمه الله",
            attributionEn = "Sa'id ibn Jubayr",
            targetCount = 3
        ),
        AzkarItem(
            id = 1413,
            category = AzkarCategory.SALAF_ATHKAR,
            arabicText = "اللَّهُمَّ لَكَ الْحَمْدُ، لَئِنْ أَخَذْتَ لَقَدْ أَبْقَيْتَ، وَلَئِنِ ابْتَلَيْتَ لَطَالَمَا عَافَيْتَ، فَلَكَ الْحَمْدُ عَلَى مَا أَعْطَيْتَ وَعَلَى مَا قَضَيْتَ.",
            translationEn = "O Allah, to You belongs all praise! If You have taken, You have left much behind; and if You have tested me, for so long You have granted me health. Praise is Yours for what You gave and what You decreed.",
            virtueAr = "مأثور عن التابعي الجليل عروة بن الزبير رحمه الله في الصبر والرضا عند الشدائد والابتلاء",
            virtueEn = "Supplication of Urwah ibn Az-Zubayr exemplifying patience and gratitude during trials",
            attributionAr = "عروة بن الزبير رحمه الله",
            attributionEn = "Urwah ibn Az-Zubayr",
            targetCount = 1
        ),
        AzkarItem(
            id = 1414,
            category = AzkarCategory.SALAF_ATHKAR,
            arabicText = "اللَّهُمَّ كَمَا صُنْتَ وَجْهِي عَنِ السُّجُودِ لِغَيْرِكَ، فَصُنْ وَجْهِي عَنِ الْمَسْأَلَةِ لِغَيْرِكَ، وَأَعِزَّنِي بِطَاعَتِكَ وَلاَ تُذِلَّنِي بِمَعْصِيَتِكَ.",
            translationEn = "O Allah, just as You preserved my face from prostrating to anyone other than You, preserve my face from asking anyone other than You; honor me through obedience to You and do not humiliate me through disobedience.",
            virtueAr = "من أدعية الإمام أحمد بن حنبل والسلف رحمهم الله في الاستغناء بالله وعزة النفس بالطاعة",
            virtueEn = "Supplication of Imam Ahmad ibn Hanbal for dignity and sufficiency in Allah alone",
            attributionAr = "الإمام أحمد بن حنبل رحمه الله",
            attributionEn = "Imam Ahmad ibn Hanbal",
            targetCount = 1
        ),
        AzkarItem(
            id = 1415,
            category = AzkarCategory.SALAF_ATHKAR,
            arabicText = "يَا حَيُّ يَا قَيُّومُ، لاَ إِلَهَ إِلاَّ أَنْتَ، بِرَحْمَتِكَ أَسْتَغِيثُ، اللَّهُمَّ يَا مُعَلِّمَ إِبْرَاهِيمَ عَلِّمْنِي، وَيَا مُفَهِّمَ سُلَيْمَانَ فَهِّمْنِي.",
            translationEn = "O Ever-Living, O Sustainer, there is no deity except You, in Your mercy I seek help. O Allah, O Teacher of Ibrahim teach me, and O Granter of understanding to Sulayman grant me understanding.",
            virtueAr = "ذكر ابن القيم في مدارج السالكين وإعلام الموقعين أن شيخ الإسلام ابن تيمية كان يلهج بها إذا استغلق عليه فهم مسألة أو اشتد عليه أمر",
            virtueEn = "Mentioned by Ibn Al-Qayyim as the constant invocation of Shaykh Al-Islam Ibn Taymiyyah for opening doors of knowledge and relief",
            attributionAr = "شيخ الإسلام ابن تيمية رحمه الله",
            attributionEn = "Shaykh Al-Islam Ibn Taymiyyah",
            targetCount = 3
        ),
        AzkarItem(
            id = 1416,
            category = AzkarCategory.SALAF_ATHKAR,
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ قَلْبًا سَلِيمًا، وَلِسَانًا صَادِقًا، وَأُنْسًا بِقُرْبِكَ، وَشَوْقًا إِلَى لِقَائِكَ، فِي غَيْرِ ضَرَّاءَ مُضِرَّةٍ وَلاَ فِتْنَةٍ مُضِلَّةٍ.",
            translationEn = "O Allah, I ask You for a sound heart, a truthful tongue, intimacy in Your nearness, and longing to meet You without harmful adversity or misleading trial.",
            virtueAr = "منتزع من السنن النبوية ومناجاة الإمام ابن القيم رحمه الله في صلاح القلب والأنس بالله",
            virtueEn = "From Prophetic traditions and the spiritual invocations recorded by Imam Ibn Al-Qayyim",
            attributionAr = "الإمام ابن القيم رحمه الله",
            attributionEn = "Imam Ibn Al-Qayyim",
            targetCount = 1
        ),

        // ==========================================
        // 5. جوامع الدعاء النبوي (JAWAMI_DUA)
        // ==========================================
        AzkarItem(
            id = 1501,
            category = AzkarCategory.JAWAMI_DUA,
            arabicText = "اللَّهُمَّ أَصْلِحْ لِي دِينِي الَّذِي هُوَ عِصْمَةُ أَمْرِي، وَأَصْلِحْ لِي دُنْيَايَ الَّتِي فِيهَا مَعَاشِي، وَأَصْلِحْ لِي آخِرَتِي الَّتِي فِيهَا مَعَادِي، وَاجْعَلِ الْحَيَاةَ زِيَادَةً لِي فِي كُلِّ خَيْرٍ، وَاجْعَلِ الْمَوْتَ رَاحَةً لِي مِنْ كُلِّ شَرٍّ.",
            translationEn = "O Allah, set right for me my religion which is the safeguard of my affairs; set right for me my worldly life in which is my livelihood; and set right for me my Hereafter to which is my return...",
            virtueAr = "رواه مسلم - من أعظم الأدعية النبوية الجامعة لصلاح الدين والدنيا والآخرة",
            virtueEn = "Sahih Muslim - One of the greatest all-encompassing Prophetic supplications",
            attributionAr = "صحيح مسلم",
            attributionEn = "Sahih Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1502,
            category = AzkarCategory.JAWAMI_DUA,
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى.",
            translationEn = "O Allah, I ask You for guidance, piety, chastity, and self-sufficiency.",
            virtueAr = "رواه مسلم عن ابن مسعود رضي الله عنه - جمع خير الدنيا والآخرة في أربع كلمات",
            virtueEn = "Sahih Muslim - Gathers the best of this world and the Hereafter in four words",
            attributionAr = "صحيح مسلم",
            attributionEn = "Sahih Muslim",
            targetCount = 3
        ),
        AzkarItem(
            id = 1503,
            category = AzkarCategory.JAWAMI_DUA,
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ زَوَالِ نِعْمَتِكَ، وَتَحَوُّلِ عَافِيَتِكَ، وَفُجَاءَةِ نِقْمَتِكَ، وَجَمِيعِ سَخَطِكَ.",
            translationEn = "O Allah, I seek refuge in You from the decline of Your blessings, the passing of Your safety, the suddenness of Your punishment, and all that displeases You.",
            virtueAr = "رواه مسلم - دعاء حفظ النعم ودوام العافية ودفع البلاء",
            virtueEn = "Sahih Muslim - Supplication for preserving blessings and well-being",
            attributionAr = "صحيح مسلم",
            attributionEn = "Sahih Muslim",
            targetCount = 3
        ),
        AzkarItem(
            id = 1504,
            category = AzkarCategory.JAWAMI_DUA,
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنَ الْخَيْرِ كُلِّهِ عَاجِلِهِ وَآجِلِهِ، مَا عَلِمْتُ مِنْهُ وَمَا لَمْ أَعْلَمْ، وَأَعُوذُ بِكَ مِنَ الشَّرِّ كُلِّهِ عَاجِلِهِ وَآجِلِهِ، مَا عَلِمْتُ مِنْهُ وَمَا لَمْ أَعْلَمْ، اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ خَيْرِ مَا سَأَلَكَ عَبْدُكَ وَنَبِيُّكَ، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا عَاذَ بِهِ عَبْدُكَ وَنَبِيُّكَ، اللَّهُمَّ إِنِّي أَسْأَلُكَ الْجَنَّةَ وَمَا قَرَّبَ إِلَيْهَا مِنْ قَوْلٍ أَوْ عَمَلٍ، وَأَعُوذُ بِكَ مِنَ النَّارِ وَمَا قَرَّبَ إِلَيْهَا مِنْ قَوْلٍ أَوْ عَمَلٍ، وَأَسْأَلُكَ أَنْ تَجْعَلَ كُلَّ قَضَاءٍ قَضَيْتَهُ لِي خَيْرًا.",
            translationEn = "O Allah, I ask You for all that is good, in this world and in the Hereafter, what I know of it and what I do not know...",
            virtueAr = "رواه ابن ماجه وأحمد وصححه الألباني - علمه النبي ﷺ لأم المؤمنين عائشة رضي الله عنها وقال: «إنها لجوامع الكلم»",
            virtueEn = "Taught by the Prophet ﷺ to Aisha (RA) as the most comprehensive of supplications",
            attributionAr = "حديث عائشة رضي الله عنها",
            attributionEn = "Sunan Ibn Majah",
            targetCount = 1
        ),
        AzkarItem(
            id = 1505,
            category = AzkarCategory.JAWAMI_DUA,
            arabicText = "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ، اللَّهُمَّ مُصَرِّفَ الْقُلُوبِ صَرِّفْ قُلُوبَنَا عَلَى طَاعَتِكَ.",
            translationEn = "O Turner of the hearts, keep my heart steadfast upon Your religion. O Allah, Director of the hearts, direct our hearts to Your obedience.",
            virtueAr = "رواه مسلم والترمذي - كان أكثر دعاء النبي ﷺ سؤال الثبات على الدين",
            virtueEn = "Sahih Muslim & Tirmidhi - The most frequent supplication of the Prophet ﷺ",
            attributionAr = "صحيح مسلم وسنن الترمذي",
            attributionEn = "Muslim & Tirmidhi",
            targetCount = 3
        ),
        AzkarItem(
            id = 1506,
            category = AzkarCategory.JAWAMI_DUA,
            arabicText = "اللَّهُمَّ اقْسِمْ لَنَا مِنْ خَشْيَتِكَ مَا يَحُولُ بَيْنَنَا وَبَيْنَ مَعَاصِيكَ، وَمِنْ طَاعَتِكَ مَا تُبَلِّغُنَا بِهِ جَنَّتَكَ، وَمِنَ الْيَقِينِ مَا تُهَوِّنُ بِهِ عَلَيْنَا مُصِيبَاتِ الدُّنْيَا، وَمَتِّعْنَا بِأَسْمَاعِنَا وَأَبْصَارِنَا وَقُوَّتِنَا مَا أَحْيَيْتَنَا، وَاجْعَلْهُ الْوَارِثَ مِنَّا.",
            translationEn = "O Allah, apportion to us such fear of You as will stand between us and disobedience to You, and such obedience to You as will bring us to Your Paradise, and such certainty as will make easy for us the afflictions of this world...",
            virtueAr = "رواه الترمذي وحسنه - قلّما كان رسول الله ﷺ يقوم من مجلس حتى يدعو بهؤلاء الدعوات لأصحابه",
            virtueEn = "Sunan At-Tirmidhi - The Prophet ﷺ regularly prayed these words for his companions in gatherings",
            attributionAr = "سنن الترمذي",
            attributionEn = "Sunan At-Tirmidhi",
            targetCount = 1
        ),
        AzkarItem(
            id = 1507,
            category = AzkarCategory.JAWAMI_DUA,
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ عِلْمٍ لاَ يَنْفَعُ، وَمِنْ قَلْبٍ لاَ يَخْشَعُ، وَمِنْ نَفْسٍ لاَ تَشْبَعُ، وَمِنْ دَعْوَةٍ لاَ يُسْتَجَابُ لَهَا.",
            translationEn = "O Allah, I seek refuge in You from knowledge that does not benefit, from a heart that is not humble, from a soul that is never satisfied, and from a supplication that is not answered.",
            virtueAr = "رواه مسلم عن زيد بن أرقم رضي الله عنه - الاستعاذة بالأربع الجامعة لصلاح القلب والعلم",
            virtueEn = "Sahih Muslim - Seeking refuge from four spiritual ailments",
            attributionAr = "صحيح مسلم",
            attributionEn = "Sahih Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1508,
            category = AzkarCategory.JAWAMI_DUA,
            arabicText = "اللَّهُمَّ اغْفِرْ لِي خَطِيئَتِي وَجَهْلِي، وَإِسْرَافِي فِي أَمْرِي، وَمَا أَنْتَ أَعْلَمُ بِهِ مِنِّي، اللَّهُمَّ اغْفِرْ لِي جِدِّي وَهَزْلِي، وَخَطَئِي وَعَمْدِي، وَكُلُّ ذَلِكَ عِنْدِي، اللَّهُمَّ اغْفِرْ لِي مَا قَدَّمْتُ وَمَا أَخَّرْتُ، وَمَا أَسْرَرْتُ وَمَا أَعْلَنْتُ، وَمَا أَنْتَ أَعْلَمُ بِهِ مِنِّي، أَنْتَ الْمُقَدِّمُ وَأَنْتَ الْمُؤَخِّرُ، وَأَنْتَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            translationEn = "O Allah, forgive me my faults, my ignorance, my immoderation in my affairs, and all that You know better than I...",
            virtueAr = "رواه البخاري ومسلم عن أبي موسى الأشعري رضي الله عنه - دعاء نبوي عظيم لطلب المغفرة الشاملة",
            virtueEn = "Sahih Bukhari & Muslim - Comprehensive Prophetic prayer for forgiveness",
            attributionAr = "متفق عليه",
            attributionEn = "Bukhari & Muslim",
            targetCount = 1
        ),

        // ==========================================
        // 6. الاستغفار والباقيات الصالحات (ISTIGHFAR_TAWBAH)
        // ==========================================
        AzkarItem(
            id = 1601,
            category = AzkarCategory.ISTIGHFAR_TAWBAH,
            arabicText = "رَبِّ اغْفِرْ لِي وَتُبْ عَلَيَّ، إِنَّكَ أَنْتَ التَّوَّابُ الرَّحِيمُ.",
            translationEn = "My Lord, forgive me and accept my repentance; indeed, You are the Accepting of Repentance, the Merciful.",
            virtueAr = "رواه أبو داود والترمذي عن ابن عمر - كانوا يعدون لرسول الله ﷺ في المجلس الواحد مائة مرة يقولها",
            virtueEn = "The Companions counted the Prophet ﷺ saying this 100 times in a single sitting",
            attributionAr = "سنن أبي داود والترمذي",
            attributionEn = "Abu Dawud & Tirmidhi",
            targetCount = 100
        ),
        AzkarItem(
            id = 1602,
            category = AzkarCategory.ISTIGHFAR_TAWBAH,
            arabicText = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ الَّذِي لاَ إِلَهَ إِلاَّ هُوَ الْحَيُّ الْقَيُّومُ وَأَتُوبُ إِلَيْهِ.",
            translationEn = "I seek forgiveness from Allah the Almighty, besides Whom there is no deity, the Ever-Living, the Sustainer, and I repent to Him.",
            virtueAr = "رواه أبو داود والترمذي - من قالها غُفر له وإن كان فرّ من الزحف",
            virtueEn = "Sunan Abi Dawud & Tirmidhi - Forgives major and minor sins",
            attributionAr = "حديث نبوي شريف",
            attributionEn = "Abu Dawud & Tirmidhi",
            targetCount = 3
        ),
        AzkarItem(
            id = 1603,
            category = AzkarCategory.ISTIGHFAR_TAWBAH,
            arabicText = "سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلاَ إِلَهَ إِلاَّ اللَّهُ، وَاللَّهُ أَكْبَرُ.",
            translationEn = "Glory be to Allah, all praise is due to Allah, there is no deity except Allah, and Allah is the Greatest.",
            virtueAr = "رواه مسلم - أحب الكلام إلى الله، وهن الباقيات الصالحات وغراس الجنة",
            virtueEn = "Sahih Muslim - The most beloved words to Allah and the trees of Paradise",
            attributionAr = "صحيح مسلم",
            attributionEn = "Sahih Muslim",
            targetCount = 33
        ),
        AzkarItem(
            id = 1604,
            category = AzkarCategory.ISTIGHFAR_TAWBAH,
            arabicText = "لاَ حَوْلَ وَلاَ قُوَّةَ إِلاَّ بِاللَّهِ.",
            translationEn = "There is no might nor power except with Allah.",
            virtueAr = "رواه البخاري ومسلم - كنز من كنوز الجنة وباب من أبواب الفرج والإعانة",
            virtueEn = "Sahih Bukhari & Muslim - A treasure from the treasures of Paradise",
            attributionAr = "متفق عليه",
            attributionEn = "Bukhari & Muslim",
            targetCount = 33
        ),
        AzkarItem(
            id = 1605,
            category = AzkarCategory.ISTIGHFAR_TAWBAH,
            arabicText = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ، اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ.",
            translationEn = "O Allah, send prayers upon Muhammad and upon the family of Muhammad, as You sent prayers upon Ibrahim...",
            virtueAr = "من صلى عليّ صلاة صلى الله عليه بها عشراً، وتُكفى بها الهموم ويُغفر الذنب",
            virtueEn = "Whoever sends blessings upon the Prophet ﷺ once, Allah sends blessings upon him tenfold",
            attributionAr = "الصلاة الإبراهيمية",
            attributionEn = "Salat Al-Ibrahimiyyah",
            targetCount = 10
        ),
        AzkarItem(
            id = 1606,
            category = AzkarCategory.ISTIGHFAR_TAWBAH,
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ.",
            translationEn = "Glory be to Allah and praise be to Him; Glory be to Allah the Almighty.",
            virtueAr = "رواه البخاري ومسلم - كلمتان خفيفتان على اللسان ثقيلتان في الميزان حبيبتان إلى الرحمن",
            virtueEn = "Light on the tongue, heavy on the Scales, beloved to the Most Merciful",
            attributionAr = "متفق عليه",
            attributionEn = "Bukhari & Muslim",
            targetCount = 33
        ),

        // ==========================================
        // 7. أذكار النوم والاستيقاظ (SLEEP)
        // ==========================================
        AzkarItem(
            id = 401,
            category = AzkarCategory.SLEEP,
            arabicText = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي وَبِكَ أَرْفَعُهُ، إِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا، وَإِنْ أَرْسَلْتَهَا فَاحْفَظْهَا بِمَا تَحْفَظُ بِهِ عِبَادَكَ الصَّالِحِينَ.",
            translationEn = "In Your name my Lord I lie down and in Your name I rise; if You take my soul then have mercy on it, and if You return it then protect it as You protect Your righteous servants.",
            virtueAr = "رواه البخاري ومسلم - دعاء النوم المأثور للحفظ والسكينة",
            virtueEn = "Sahih Bukhari & Muslim - Protection and peace during sleep",
            attributionAr = "متفق عليه",
            attributionEn = "Bukhari & Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 402,
            category = AzkarCategory.SLEEP,
            arabicText = "اللَّهُمَّ أَسْلَمْتُ نَفْسِي إِلَيْكَ، وَفَوَّضْتُ أَمْرِي إِلَيْكَ، وَوَجَّهْتُ وَجْهِي إِلَيْكَ، وَأَلْجَأْتُ ظَهْرِي إِلَيْكَ، رَغْبَةً وَرَهْبَةً إِلَيْكَ، لاَ مَلْجَأَ وَلاَ مَنْجَا مِنْكَ إِلاَّ إِلَيْكَ، آمَنْتُ بِكِتَابِكَ الَّذِي أَنْزَلْتَ، وَبِنَبِيِّكَ الَّذِي أَرْسَلْتَ.",
            translationEn = "O Allah, I submit my soul unto You, and I entrust my affair unto You, and I turn my face towards You, and I totally rely on You, in hope and fear of You...",
            virtueAr = "رواه البخاري ومسلم - آخر ما يقوله المسلم عند نومه، فإن مات من ليلته مات على الفطرة",
            virtueEn = "Sahih Bukhari & Muslim - If one dies that night, he dies upon the pure Fitrah",
            attributionAr = "حديث البراء بن عازب رضي الله عنه",
            attributionEn = "Bukhari & Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 403,
            category = AzkarCategory.SLEEP,
            arabicText = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا.",
            translationEn = "In Your name, O Allah, I die and I live.",
            virtueAr = "رواه البخاري - كان النبي ﷺ إذا أوى إلى فراشه قالها",
            virtueEn = "Sahih Bukhari - Recited when lying down on the bed",
            attributionAr = "صحيح البخاري",
            attributionEn = "Sahih Bukhari",
            targetCount = 1
        ),
        AzkarItem(
            id = 404,
            category = AzkarCategory.SLEEP,
            arabicText = "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ.",
            translationEn = "O Allah, protect me from Your punishment on the Day You resurrect Your servants.",
            virtueAr = "رواه أبو داود والترمذي - كان النبي ﷺ إذا وضع يده اليمنى تحت خده قالها ثلاثاً",
            virtueEn = "Said 3 times when placing the right hand under the cheek",
            attributionAr = "حديث حفصة رضي الله عنها",
            attributionEn = "Abu Dawud & Tirmidhi",
            targetCount = 3
        ),
        AzkarItem(
            id = 405,
            category = AzkarCategory.SLEEP,
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ.",
            translationEn = "Praise be to Allah Who brought us back to life after giving us death, and to Him is the resurrection.",
            virtueAr = "رواه البخاري - تقال فور الاستيقاظ من النوم شكراً لله على نعمة الحياة",
            virtueEn = "Sahih Bukhari - Said immediately upon waking up",
            attributionAr = "صحيح البخاري",
            attributionEn = "Sahih Bukhari",
            targetCount = 1
        ),
        AzkarItem(
            id = 406,
            category = AzkarCategory.SLEEP,
            arabicText = "لاَ إِلَهَ إِلاَّ اللَّهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلاَ إِلَهَ إِلاَّ اللَّهُ، وَاللَّهُ أَكْبَرُ، وَلاَ حَوْلَ وَلاَ قُوَّةَ إِلاَّ بِاللَّهِ الْعَلِيِّ الْعَظِيمِ، رَبِّ اغْفِرْ لِي.",
            translationEn = "None has the right to be worshipped except Allah alone, without partner... My Lord, forgive me.",
            virtueAr = "رواه البخاري - من تعارّ من الليل (استيقظ) فقالها ثم دعا استُجيب له، فإن توضأ وصلى قُبلت صلاته",
            virtueEn = "Sahih Bukhari - Whoever wakes at night and says this, his prayer and dua are accepted",
            attributionAr = "حديث عبادة بن الصامت رضي الله عنه",
            attributionEn = "Sahih Bukhari",
            targetCount = 1
        ),

        // ==========================================
        // 8. أذكار المنزل والمسجد والخلاء (HOME_MOSQUE)
        // ==========================================
        AzkarItem(
            id = 501,
            category = AzkarCategory.HOME_MOSQUE,
            arabicText = "بِسْمِ اللَّهِ وَلَجْنَا، وَبِسْمِ اللَّهِ خَرَجْنَا، وَعَلَى اللَّهِ رَبِّنَا تَوَكَّلْنَا.",
            translationEn = "In the name of Allah we enter, and in the name of Allah we leave, and upon Allah our Lord we rely.",
            virtueAr = "دعاء دخول المنزل - يقول الشيطان لأعوانه: لا مبيت لكم ولا عشاء",
            virtueEn = "Dua when entering home",
            attributionAr = "سنن أبي داود",
            attributionEn = "Sunan Abi Dawud",
            targetCount = 1
        ),
        AzkarItem(
            id = 502,
            category = AzkarCategory.HOME_MOSQUE,
            arabicText = "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلاَ حَوْلَ وَلاَ قُوَّةَ إِلاَّ بِاللَّهِ.",
            translationEn = "In the name of Allah, I place my trust in Allah, and there is no power nor might except with Allah.",
            virtueAr = "دعاء الخروج من المنزل - يُقال له: هُدِيتَ وَكُفِيتَ وَوُقِيتَ، فيتنحى له الشيطان",
            virtueEn = "Dua when leaving home - Guided, sufficed, and protected",
            attributionAr = "سنن أبي داود والترمذي",
            attributionEn = "Abu Dawud & Tirmidhi",
            targetCount = 1
        ),
        AzkarItem(
            id = 503,
            category = AzkarCategory.HOME_MOSQUE,
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ أَنْ أَضِلَّ أَوْ أُضَلَّ، أَوْ أَزِلَّ أَوْ أُزَلَّ، أَوْ أَظْلِمَ أَوْ أُظْلَمَ، أَوْ أَجْهَلَ أَوْ يُجْهَلَ عَلَيَّ.",
            translationEn = "O Allah, I seek refuge in You lest I stray or be led astray, slip or be made to slip, wrong others or be wronged, behave foolishly or be treated foolishly.",
            virtueAr = "رواه أصحاب السنن عن أم سلمة رضي الله عنها - ما خرج النبي ﷺ من بيته قط إلا رفع طرفه إلى السماء وقالها",
            virtueEn = "The Prophet ﷺ never left his house without looking toward the sky and saying this",
            attributionAr = "حديث أم سلمة رضي الله عنها",
            attributionEn = "Sunan Abi Dawud",
            targetCount = 1
        ),
        AzkarItem(
            id = 504,
            category = AzkarCategory.HOME_MOSQUE,
            arabicText = "أَعُوذُ بِاللَّهِ الْعَظِيمِ، وَبِوَجْهِهِ الْكَرِيمِ، وَسُلْطَانِهِ الْقَدِيمِ، مِنَ الشَّيْطَانِ الرَّجِيمِ. بِسْمِ اللَّهِ، وَالصَّلاَةُ وَالسَّلاَمُ عَلَى رَسُولِ اللَّهِ، اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ.",
            translationEn = "I seek refuge in Allah the Almighty, in His Noble Face, and in His Eternal Authority from Satan the outcast... O Allah, open for me the doors of Your mercy.",
            virtueAr = "دعاء دخول المسجد - من قالها حفظه الله سائر اليوم من الشيطان",
            virtueEn = "Dua when entering the mosque",
            attributionAr = "صحيح مسلم وسنن أبي داود",
            attributionEn = "Muslim & Abu Dawud",
            targetCount = 1
        ),
        AzkarItem(
            id = 505,
            category = AzkarCategory.HOME_MOSQUE,
            arabicText = "بِسْمِ اللَّهِ وَالصَّلاَةُ وَالسَّلاَمُ عَلَى رَسُولِ اللَّهِ، اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ، اللَّهُمَّ اعْصِمْنِي مِنَ الشَّيْطَانِ الرَّجِيمِ.",
            translationEn = "In the name of Allah, and peace and blessings be upon the Messenger of Allah. O Allah, I ask You from Your bounty; O Allah, protect me from Satan.",
            virtueAr = "دعاء الخروج من المسجد طلباً للرزق والفضل من الله",
            virtueEn = "Dua when leaving the mosque",
            attributionAr = "صحيح مسلم وسنن ابن ماجه",
            attributionEn = "Muslim & Ibn Majah",
            targetCount = 1
        ),
        AzkarItem(
            id = 506,
            category = AzkarCategory.HOME_MOSQUE,
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلاَ قُوَّةٍ.",
            translationEn = "Praise be to Allah Who has fed me this and provided it for me without any might or power on my part.",
            virtueAr = "رواه الترمذي وأبو داود - من قالها بعد فراغه من الطعام غُفر له ما تقدم من ذنبه",
            virtueEn = "Whoever says this after eating, his past minor sins are forgiven",
            attributionAr = "سنن الترمذي",
            attributionEn = "Sunan At-Tirmidhi",
            targetCount = 1
        ),

        // ==========================================
        // 9. أدعية السفر والركوب (TRAVEL)
        // ==========================================
        AzkarItem(
            id = 601,
            category = AzkarCategory.TRAVEL,
            arabicText = "بِسْمِ اللَّهِ، الْحَمْدُ لِلَّهِ، سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ، وَإِنَّا إِلَى رَبِّنَا لَمُنقَلِبُونَ.",
            translationEn = "In the name of Allah, praise be to Allah. Glory be to Him Who has subjected this to us, and we could never have accomplished it by ourselves...",
            virtueAr = "دعاء ركوب السيارة والدابة والسفر",
            virtueEn = "Dua for riding and traveling",
            attributionAr = "صحيح مسلم",
            attributionEn = "Sahih Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 602,
            category = AzkarCategory.TRAVEL,
            arabicText = "اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ، اللَّهُمَّ إِنَّا نَسْأَلُكَ فِي سَفَرِنَا هَذَا الْبِرَّ وَالتَّقْوَى، وَمِنَ الْعَمَلِ مَا تَرْضَى، اللَّهُمَّ هَوِّنْ عَلَيْنَا سَفَرَنَا هَذَا وَاطْوِ عَنَّا بُعْدَهُ، اللَّهُمَّ أَنْتَ الصَّاحِبُ فِي السَّفَرِ، وَالْخَلِيفَةُ فِي الأَهْلِ، اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ وَعْثَاءِ السَّفَرِ، وَكَآبَةِ الْمَنْظَرِ، وَسُوءِ الْمُنْقَلَبِ فِي الْمَالِ وَالأَهْلِ.",
            translationEn = "Allah is the Greatest (3x). O Allah, we ask You on this journey of ours for goodness and piety, and for deeds that please You...",
            virtueAr = "رواه مسلم - دعاء السفر الكامل المأثور عن النبي ﷺ",
            virtueEn = "Sahih Muslim - Complete Prophetic travel supplication",
            attributionAr = "صحيح مسلم",
            attributionEn = "Sahih Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 603,
            category = AzkarCategory.TRAVEL,
            arabicText = "آيِبُونَ، تَائِبُونَ، عَابِدُونَ، لِرَبِّنَا حَامِدُونَ.",
            translationEn = "We are returning, repenting, worshipping, and praising our Lord.",
            virtueAr = "رواه مسلم - يزاد هذا الذكر على دعاء السفر عند الرجوع والعودة إلى الأهل والوطن",
            virtueEn = "Sahih Muslim - Added to the travel dua when returning home",
            attributionAr = "صحيح مسلم",
            attributionEn = "Sahih Muslim",
            targetCount = 1
        ),

        // ==========================================
        // 10. أدعية الهم والفرج والكرب (RELIEF_ANXIETY)
        // ==========================================
        AzkarItem(
            id = 701,
            category = AzkarCategory.RELIEF_ANXIETY,
            arabicText = "لاَ إِلَهَ إِلاَّ أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ.",
            translationEn = "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.",
            virtueAr = "رواه الترمذي - دعوة ذي النون إذ دعا وهو في بطن الحوت، فإنه لم يدعُ بها رجل مسلم في شيء قط إلا استجاب الله له",
            virtueEn = "Dua of Prophet Yunus - No Muslim supplicates with it for anything except Allah answers him",
            attributionAr = "دعاء ذي النون عليه السلام",
            attributionEn = "Dua of Prophet Yunus",
            targetCount = 3
        ),
        AzkarItem(
            id = 702,
            category = AzkarCategory.RELIEF_ANXIETY,
            arabicText = "اللَّهُمَّ إِنِّي عَبْدُكَ، ابْنُ عَبْدِكَ، ابْنُ أَمَتِكَ، نَاصِيَتِي بِيَدِكَ، مَاضٍ فِيَّ حُكْمُكَ، عَدْلٌ فِيَّ قَضَاؤُكَ، أَسْأَلُكَ بِكُلِّ اسْمٍ هُوَ لَكَ سَمَّيْتَ بِهِ نَفْسَكَ، أَوْ أَنْزَلْتَهُ فِي كِتَابِكَ، أَوْ عَلَّمْتَهُ أَحَداً مِنْ خَلْقِكَ، أَوِ اسْتَأْثَرْتَ بِهِ فِي عِلْمِ الْغَيْبِ عِنْدَكَ، أَنْ تَجْعَلَ الْقُرْآنَ رَبِيعَ قَلْبِي، وَنُورَ صَدْرِي، وَجَلاَءَ حُزْنِي، وَذَهَابَ هَمِّي.",
            translationEn = "O Allah, I am Your servant, son of Your servant, son of Your maidservant; my forelock is in Your hand... make the Quran the spring of my heart...",
            virtueAr = "رواه أحمد وصححه الألباني - ما أصاب أحداً قط همّ ولا حزن فقالها إلا أذهب الله همه وحزنه وأبدله مكانه فرحاً",
            virtueEn = "Musnad Ahmad - Allah removes sorrow and replaces it with joy",
            attributionAr = "حديث ابن مسعود رضي الله عنه",
            attributionEn = "Musnad Ahmad",
            targetCount = 1
        ),
        AzkarItem(
            id = 703,
            category = AzkarCategory.RELIEF_ANXIETY,
            arabicText = "لاَ إِلَهَ إِلاَّ اللَّهُ الْعَظِيمُ الْحَلِيمُ، لاَ إِلَهَ إِلاَّ اللَّهُ رَبُّ الْعَرْشِ الْعَظِيمِ، لاَ إِلَهَ إِلاَّ اللَّهُ رَبُّ السَّمَاوَاتِ وَرَبُّ الأَرْضِ وَرَبُّ الْعَرْشِ الْكَرِيمِ.",
            translationEn = "There is no deity except Allah, the Almighty, the Forbearing; there is no deity except Allah, Lord of the Mighty Throne; there is no deity except Allah, Lord of the heavens, Lord of the earth, and Lord of the Noble Throne.",
            virtueAr = "رواه البخاري ومسلم عن ابن عباس رضي الله عنهما - كان النبي ﷺ يدعو بها عند الكرب الشديد",
            virtueEn = "Sahih Bukhari & Muslim - The Prophet's ﷺ supplication at times of severe distress",
            attributionAr = "دعاء الكرب - متفق عليه",
            attributionEn = "Bukhari & Muslim",
            targetCount = 3
        ),
        AzkarItem(
            id = 704,
            category = AzkarCategory.RELIEF_ANXIETY,
            arabicText = "اللَّهُمَّ رَحْمَتَكَ أَرْجُو، فَلاَ تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ، وَأَصْلِحْ لِي شَأْنِي كُلَّهُ، لاَ إِلَهَ إِلاَّ أَنْتَ.",
            translationEn = "O Allah, it is Your mercy that I hope for, so do not leave me in charge of my affairs even for the blink of an eye, and rectify for me all of my affairs. None has the right to be worshipped except You.",
            virtueAr = "رواه أبو داود وحسنه الألباني - دعوات المكروب",
            virtueEn = "Sunan Abi Dawud - Supplication of the distressed",
            attributionAr = "سنن أبي داود",
            attributionEn = "Sunan Abi Dawud",
            targetCount = 3
        ),
        AzkarItem(
            id = 705,
            category = AzkarCategory.RELIEF_ANXIETY,
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْبُخْلِ وَالْجُبْنِ، وَضَلَعِ الدَّيْنِ، وَغَلَبَةِ الرِّجَالِ.",
            translationEn = "O Allah, I seek refuge in You from anxiety and sorrow, weakness and laziness, miserliness and cowardice, the burden of debts, and being overpowered by men.",
            virtueAr = "رواه البخاري عن أنس بن مالك رضي الله عنه - كان النبي ﷺ يكثر من قولها",
            virtueEn = "Sahih Bukhari - The Prophet ﷺ frequently sought refuge with these words",
            attributionAr = "صحيح البخاري",
            attributionEn = "Sahih Bukhari",
            targetCount = 3
        ),

        // ==========================================
        // 11. أدعية الشفاء والرقية والتحصين (HEALING_HEALTH)
        // ==========================================
        AzkarItem(
            id = 801,
            category = AzkarCategory.HEALING_HEALTH,
            arabicText = "اللَّهُمَّ رَبَّ النَّاسِ أَذْهِبِ الْبَأْسَ، اشْفِ وَأَنْتَ الشَّافِي، لاَ شِفَاءَ إِلاَّ شِفَاؤُكَ، شِفَاءً لاَ يُغَادِرُ سَقَماً.",
            translationEn = "O Allah, Lord of mankind, remove the suffering and heal, for You are the Healer. There is no healing except Your healing, a healing that leaves behind no ailment.",
            virtueAr = "رواه البخاري ومسلم - رقية النبي ﷺ لأهله وأصحابه",
            virtueEn = "Sahih Bukhari & Muslim - Prophetic prayer for healing the sick",
            attributionAr = "متفق عليه",
            attributionEn = "Bukhari & Muslim",
            targetCount = 3
        ),
        AzkarItem(
            id = 802,
            category = AzkarCategory.HEALING_HEALTH,
            arabicText = "أَسْأَلُ اللَّهَ الْعَظِيمَ رَبَّ الْعَرْشِ الْعَظِيمِ أَنْ يَشْفِيَكَ.",
            translationEn = "I ask Allah the Almighty, Lord of the Mighty Throne, to heal you.",
            virtueAr = "رواه أبو داود والترمذي - من عاد مريضاً لم يحضر أجله فقالها عنده 7 مرات إلا عافاه الله",
            virtueEn = "Recited 7 times when visiting a sick person for recovery",
            attributionAr = "سنن أبي داود والترمذي",
            attributionEn = "Abu Dawud & Tirmidhi",
            targetCount = 7
        ),
        AzkarItem(
            id = 803,
            category = AzkarCategory.HEALING_HEALTH,
            arabicText = "بِسْمِ اللَّهِ أَرْقِيكَ، مِنْ كُلِّ شَيْءٍ يُؤْذِيكَ، مِنْ شَرِّ كُلِّ نَفْسٍ أَوْ عَيْنِ حَاسِدٍ اللَّهُ يَشْفِيكَ، بِسْمِ اللَّهِ أَرْقِيكَ.",
            translationEn = "In the name of Allah I perform Ruqyah for you, from everything that harms you, from the evil of every soul or envious eye, may Allah heal you; in the name of Allah I perform Ruqyah for you.",
            virtueAr = "رواه مسلم - رقية جبريل عليه السلام للنبي ﷺ",
            virtueEn = "Sahih Muslim - The Ruqyah of Angel Jibril for the Prophet ﷺ",
            attributionAr = "صحيح مسلم",
            attributionEn = "Sahih Muslim",
            targetCount = 3
        ),
        AzkarItem(
            id = 804,
            category = AzkarCategory.HEALING_HEALTH,
            arabicText = "بِسْمِ اللَّهِ (ثَلاَثًا)، أَعُوذُ بِاللَّهِ وَقُدْرَتِهِ مِنْ شَرِّ مَا أَجِدُ وَأُحَاذِرُ.",
            translationEn = "In the name of Allah (3x). I seek refuge in Allah and His Power from the evil of what I feel and worry about.",
            virtueAr = "رواه مسلم - يضع يده على الذي يألم من جسده ويقول بسم الله ثلاثاً والدعاء سبع مرات",
            virtueEn = "Sahih Muslim - Place your hand on the area of pain and recite 7 times",
            attributionAr = "حديث عثمان بن أبي العاص رضي الله عنه",
            attributionEn = "Sahih Muslim",
            targetCount = 7
        ),

        // ==========================================
        // 12. أدعية الرزق والبركة والدَين (PROVISION_BLESSING)
        // ==========================================
        AzkarItem(
            id = 901,
            category = AzkarCategory.PROVISION_BLESSING,
            arabicText = "اللَّهُمَّ اكْفِنِي بِحَلاَلِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ.",
            translationEn = "O Allah, suffice me with Your lawful against Your prohibited, and enrich me by Your grace so that I have no need of anyone besides You.",
            virtueAr = "رواه الترمذي عن علي بن أبي طالب رضي الله عنه - لو كان عليك مثل جبل صير دَيناً لأدّاه الله عنك",
            virtueEn = "Sunan At-Tirmidhi - Taught by Ali ibn Abi Talib (RA) for paying off debts even as large as a mountain",
            attributionAr = "حديث علي بن أبي طالب رضي الله عنه",
            attributionEn = "Sunan At-Tirmidhi",
            targetCount = 3
        ),
        AzkarItem(
            id = 902,
            category = AzkarCategory.PROVISION_BLESSING,
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْماً نَافِعاً، وَرِزْقاً طَيِّباً، وَعَمَلاً مُتَقَبَّلاً.",
            translationEn = "O Allah, I ask You for beneficial knowledge, good provision, and accepted deeds.",
            virtueAr = "يقال صباحاً لفتح أبواب البركة والرزق الطيب",
            virtueEn = "Daily morning dua for beneficial knowledge and blessed provision",
            attributionAr = "سنن ابن ماجه",
            attributionEn = "Sunan Ibn Majah",
            targetCount = 1
        ),
        AzkarItem(
            id = 903,
            category = AzkarCategory.PROVISION_BLESSING,
            arabicText = "اللَّهُمَّ اغْفِرْ لِي، وَارْحَمْنِي، وَاهْدِنِي، وَعَافِنِي، وَارْزُقْنِي.",
            translationEn = "O Allah, forgive me, have mercy on me, guide me, grant me well-being, and provide for me.",
            virtueAr = "رواه مسلم - قال النبي ﷺ: «فإن هؤلاء تجمع لك دنياك وآخرتك»",
            virtueEn = "Sahih Muslim - The Prophet ﷺ said: 'These words gather for you both this world and the Hereafter'",
            attributionAr = "صحيح مسلم",
            attributionEn = "Sahih Muslim",
            targetCount = 3
        ),
        AzkarItem(
            id = 904,
            category = AzkarCategory.PROVISION_BLESSING,
            arabicText = "اللَّهُمَّ قَنِّعْنِي بِمَا رَزَقْتَنِي، وَبَارِكْ لِي فِيهِ، وَاخْلُفْ عَلَيَّ كُلَّ غَائِبَةٍ لِي بِخَيْرٍ.",
            translationEn = "O Allah, make me content with what You have provided me, bless it for me, and replace every absent thing for me with goodness.",
            virtueAr = "رواه الحاكم وصححه ووافقه الذهبي عن ابن عباس رضي الله عنهما في طلب القناعة والبركة",
            virtueEn = "Transmitted from Ibn Abbas (RA) for contentment and barakah in sustenance",
            attributionAr = "أثر ابن عباس رضي الله عنهما",
            attributionEn = "Ibn Abbas (RA)",
            targetCount = 1
        ),

        // ==========================================
        // 13. دعاء الاستخارة وقضاء الحاجة (ISTIKHARA_NEEDS)
        // ==========================================
        AzkarItem(
            id = 1001,
            category = AzkarCategory.ISTIKHARA_NEEDS,
            arabicText = "اللَّهُمَّ إِنِّي أَسْتَخِيرُكَ بِعِلْمِكَ، وَأَسْتَقْدِرُكَ بِقُدْرَتِكَ، وَأَسْأَلُكَ مِنْ فَضْلِكَ الْعَظِيمِ، فَإِنَّكَ تَقْدِرُ وَلاَ أَقْدِرُ، وَتَعْلَمُ وَلاَ أَعْلَمُ، وَأَنْتَ عَلاَّمُ الْغُيُوبِ، اللَّهُمَّ إِنْ كُنْتَ تَعْلَمُ أَنَّ هَذَا الأَمْرَ خَيْرٌ لِي فِي دِينِي وَمَعَاشِي وَعَاقِبَةِ أَمْرِي فَاقْدُرْهُ لِي وَيَسِّرْهُ لِي ثُمَّ بَارِكْ لِي فِيهِ، وَإِنْ كُنْتَ تَعْلَمُ أَنَّ هَذَا الأَمْرَ شَرٌّ لِي فِي دِينِي وَمَعَاشِي وَعَاقِبَةِ أَمْرِي فَاصْرِفْهُ عَنِّي وَاصْرِفْنِي عَنْهُ وَاقْدُرْ لِيَ الْخَيْرَ حَيْثُ كَانَ ثُمَّ أَرْضِنِي بِهِ.",
            translationEn = "O Allah, I seek Your guidance through Your knowledge, and I seek ability through Your power, and I ask You of Your great bounty...",
            virtueAr = "رواه البخاري عن جابر بن عبد الله رضي الله عنهما - كان النبي ﷺ يعلمنا الاستخارة في الأمور كلها كما يعلمنا السورة من القرآن",
            virtueEn = "Sahih Bukhari - Complete Istikhara prayer for seeking Allah's guidance in decisions",
            attributionAr = "صحيح البخاري",
            attributionEn = "Sahih Bukhari",
            targetCount = 1
        ),
        AzkarItem(
            id = 1002,
            category = AzkarCategory.ISTIKHARA_NEEDS,
            arabicText = "اللَّهُمَّ لاَ سَهْلَ إِلاَّ مَا جَعَلْتَهُ سَهْلاً، وَأَنْتَ تَجْعَلُ الْحَزْنَ إِذَا شِئْتَ سَهْلاً.",
            translationEn = "O Allah, there is no ease except in that which You have made easy, and You make the difficulty, if You wish, easy.",
            virtueAr = "رواه ابن حبان وصححه الألباني - دعاء تيسير الأمور الصعبة والعسيرة",
            virtueEn = "Sahih Ibn Hibban - Supplication when facing any difficult task or matter",
            attributionAr = "حديث أنس بن مالك رضي الله عنه",
            attributionEn = "Sahih Ibn Hibban",
            targetCount = 3
        ),
        AzkarItem(
            id = 1003,
            category = AzkarCategory.ISTIKHARA_NEEDS,
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ بِأَنِّي أَشْهَدُ أَنَّكَ أَنْتَ اللَّهُ لاَ إِلَهَ إِلاَّ أَنْتَ الأَحَدُ الصَّمَدُ الَّذِي لَمْ يَلِدْ وَلَمْ يُولَدْ وَلَمْ يَكُنْ لَهُ كُفُوًا أَحَدٌ.",
            translationEn = "O Allah, I ask You as I bear witness that You are Allah, there is no deity except You, the One, the Self-Sufficient Master, Who neither begets nor was begotten...",
            virtueAr = "رواه أبو داود والترمذي - قال النبي ﷺ: «لقد سأل الله باسمه الأعظم الذي إذا سُئل به أعطى، وإذا دُعي به أجاب»",
            virtueEn = "Asking Allah by His Greatest Name (Al-Ism Al-A'zam) by which prayers are answered",
            attributionAr = "الاسم الأعظم - سنن أبي داود",
            attributionEn = "Al-Ism Al-A'zam",
            targetCount = 1
        ),

        // ==========================================
        // 14. أدعية قرآنية مأثورة (QURANIC_DUA)
        // ==========================================
        AzkarItem(
            id = 1101,
            category = AzkarCategory.QURANIC_DUA,
            arabicText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ.",
            translationEn = "Our Lord, give us in this world that which is good and in the Hereafter that which is good, and protect us from the punishment of the Fire.",
            virtueAr = "سورة البقرة (٢٠١) - أجمع دعاء في القرآن الكريم وكان أكثر دعاء النبي ﷺ",
            virtueEn = "Surah Al-Baqarah 2:201 - Most frequent Quranic supplication of the Prophet ﷺ",
            attributionAr = "سورة البقرة - آية ٢٠١",
            attributionEn = "Al-Baqarah 2:201",
            targetCount = 3
        ),
        AzkarItem(
            id = 1102,
            category = AzkarCategory.QURANIC_DUA,
            arabicText = "رَبِّ اشْرَحْ لِي صَدْرِي، وَيَسِّرْ لِي أَمْرِي، وَاحْلُلْ عُقْدَةً مِّن لِّسَانِي، يَفْقَهُوا قَوْلِي.",
            translationEn = "My Lord, expand for me my breast, ease for me my task, and untie the knot from my tongue that they may understand my speech.",
            virtueAr = "سورة طه (٢٥-٢٨) - دعاء نبي الله موسى عليه السلام لانشراح الصدر وتيسير الأمر",
            virtueEn = "Surah Taha 20:25-28 - Prayer of Prophet Musa for clarity and ease",
            attributionAr = "سورة طه - آية ٢٥-٢٨",
            attributionEn = "Surah Taha 25-28",
            targetCount = 3
        ),
        AzkarItem(
            id = 1103,
            category = AzkarCategory.QURANIC_DUA,
            arabicText = "رَبَّنَا لاَ تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً ۚ إِنَّكَ أَنتَ الْوَهَّابُ.",
            translationEn = "Our Lord, let not our hearts deviate after You have guided us and grant us from Yourself mercy. Indeed, You are the Bestower.",
            virtueAr = "سورة آل عمران (٨) - دعاء الراسخين في العلم للثبات على الهداية",
            virtueEn = "Surah Ali 'Imran 3:8 - Supplication of those firmly rooted in knowledge",
            attributionAr = "سورة آل عمران - آية ٨",
            attributionEn = "Ali 'Imran 3:8",
            targetCount = 3
        ),
        AzkarItem(
            id = 1104,
            category = AzkarCategory.QURANIC_DUA,
            arabicText = "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا.",
            translationEn = "Our Lord, grant us from among our wives and offspring comfort to our eyes and make us an example for the righteous.",
            virtueAr = "سورة الفرقان (٧٤) - دعاء عباد الرحمن لصلاح الأهل والذرية",
            virtueEn = "Surah Al-Furqan 25:74 - Prayer of the servants of the Most Merciful for righteous family",
            attributionAr = "سورة الفرقان - آية ٧٤",
            attributionEn = "Al-Furqan 25:74",
            targetCount = 1
        ),
        AzkarItem(
            id = 1105,
            category = AzkarCategory.QURANIC_DUA,
            arabicText = "رَبِّ أَوْزِعْنِي أَنْ أَشْكُرَ نِعْمَتَكَ الَّتِي أَنْعَمْتَ عَلَيَّ وَعَلَىٰ وَالِدَيَّ وَأَنْ أَعْمَلَ صَالِحًا تَرْضَاهُ وَأَصْلِحْ لِي فِي ذُرِّيَّتِي ۖ إِنِّي تُبْتُ إِلَيْكَ وَإِنِّي مِنَ الْمُسْلِمِينَ.",
            translationEn = "My Lord, enable me to be grateful for Your favor which You have bestowed upon me and upon my parents and to work righteousness of which You will approve...",
            virtueAr = "سورة الأحقاف (١٥) - دعاء جامع لشكر النعمة وبر الوالدين وصلاح الذرية",
            virtueEn = "Surah Al-Ahqaf 46:15 - Prayer for gratitude, parents, and righteous descendants",
            attributionAr = "سورة الأحقاف - آية ١٥",
            attributionEn = "Al-Ahqaf 46:15",
            targetCount = 1
        ),
        AzkarItem(
            id = 1106,
            category = AzkarCategory.QURANIC_DUA,
            arabicText = "رَبَّنَا اغْفِرْ لَنَا وَلِإِخْوَانِنَا الَّذِينَ سَبَقُونَا بِالإِيمَانِ وَلاَ تَجْعَلْ فِي قُلُوبِنَا غِلاًّ لِّلَّذِينَ آمَنُوا رَبَّنَا إِنَّكَ رَءُوفٌ رَّحِيمٌ.",
            translationEn = "Our Lord, forgive us and our brothers who preceded us in faith and put not in our hearts any resentment toward those who have believed. Our Lord, indeed You are Kind and Merciful.",
            virtueAr = "سورة الحشر (١٠) - دعاء المؤمنين لسلامة الصدر والترحم على السلف",
            virtueEn = "Surah Al-Hashr 59:10 - Purity of heart and praying for predecessors in faith",
            attributionAr = "سورة الحشر - آية ١٠",
            attributionEn = "Al-Hashr 59:10",
            targetCount = 1
        ),

        // ==========================================
        // 15. أحاديث نبوية في الذكر والفضائل (PROPHETIC_HADITHS)
        // ==========================================
        AzkarItem(
            id = 1201,
            category = AzkarCategory.PROPHETIC_HADITHS,
            arabicText = "قال رسول الله ﷺ: «إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى، فَمَنْ كَانَتْ هِجْرَتُهُ إِلَى اللَّهِ وَرَسُولِهِ، فَهِجْرَتُهُ إِلَى اللَّهِ وَرَسُولِهِ...»",
            translationEn = "The Messenger of Allah ﷺ said: Actions are judged by intentions, and every person will have what they intended...",
            virtueAr = "رواه البخاري ومسلم - أصل عظيم من أصول الإسلام وقبول الأعمال",
            virtueEn = "Sahih Bukhari & Muslim - The foundational principle of sincere intentions",
            attributionAr = "متفق عليه",
            attributionEn = "Bukhari & Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1202,
            category = AzkarCategory.PROPHETIC_HADITHS,
            arabicText = "قال رسول الله ﷺ: «كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ»",
            translationEn = "Two words are light on the tongue, heavy in the scale, beloved to the Most Merciful: SubhanAllahi wa bihamdihi, SubhanAllahil-Adheem.",
            virtueAr = "رواه البخاري ومسلم - خاتمة صحيح البخاري العظيمة",
            virtueEn = "Sahih Bukhari & Muslim - Tremendous weight on the Day of Judgment",
            attributionAr = "متفق عليه",
            attributionEn = "Bukhari & Muslim",
            targetCount = 7
        ),
        AzkarItem(
            id = 1203,
            category = AzkarCategory.PROPHETIC_HADITHS,
            arabicText = "قال رسول الله ﷺ: «مَنْ سَلَكَ طَرِيقاً يَلْتَمِسُ فِيهِ عِلْماً، سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقاً إِلَى الْجَنَّةِ، وَمَا اجْتَمَعَ قَوْمٌ فِي بَيْتٍ مِنْ بُيُوتِ اللَّهِ يَتْلُونَ كِتَابَ اللَّهِ وَيَتَدَارَسُونَهُ بَيْنَهُمْ إِلاَّ نَزَلَتْ عَلَيْهِمُ السَّكِينَةُ، وَغَشِيَتْهُمُ الرَّحْمَةُ، وَحَفَّتْهُمُ الْمَلاَئِكَةُ، وَذَكَرَهُمُ اللَّهُ فِيمَنْ عِنْدَهُ»",
            translationEn = "Whoever treads a path seeking knowledge, Allah will make easy for him a path to Paradise...",
            virtueAr = "رواه مسلم - فضل طلب العلم الشرعي ومجالس القرآن والذكر",
            virtueEn = "Sahih Muslim - The virtue of seeking knowledge and gatherings of Quran",
            attributionAr = "صحيح مسلم",
            attributionEn = "Sahih Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1204,
            category = AzkarCategory.PROPHETIC_HADITHS,
            arabicText = "قال رسول الله ﷺ: «أَلاَ أُنَبِّئُكُمْ بِخَيْرِ أَعْمَالِكُمْ، وَأَزْكَاهَا عِنْدَ مَلِيكِكُمْ، وَأَرْفَعِهَا فِي دَرَجَاتِكُمْ، وَخَيْرٌ لَكُمْ مِنْ إِنْفَاقِ الذَّهَبِ وَالْوَرِقِ، وَخَيْرٌ لَكُمْ مِنْ أَنْ تَلْقَوْا عَدُوَّكُمْ فَتَضْرِبُوا أَعْنَاقَهُمْ وَيَضْرِبُوا أَعْنَاقَكُمْ؟» قَالُوا: بَلَى يَا رَسُولَ اللَّهِ، قَالَ: «ذِكْرُ اللَّهِ تَعَالَى»",
            translationEn = "Shall I not inform you of the best of your deeds, the purest of them with your Master, and the highest of them in your ranks...? It is the remembrance of Allah Almighty.",
            virtueAr = "رواه الترمذي وابن ماجه وصححه الألباني عن أبي الدرداء رضي الله عنه",
            virtueEn = "Sunan At-Tirmidhi - The supreme rank of Dhikr (remembrance of Allah)",
            attributionAr = "حديث أبي الدرداء رضي الله عنه",
            attributionEn = "Sunan At-Tirmidhi",
            targetCount = 1
        ),
        AzkarItem(
            id = 1205,
            category = AzkarCategory.PROPHETIC_HADITHS,
            arabicText = "قال رسول الله ﷺ: «سَبَقَ الْمُفَرِّدُونَ» قَالُوا: وَمَا الْمُفَرِّدُونَ يَا رَسُولَ اللَّهِ؟ قَالَ: «الذَّاكِرُونَ اللَّهَ كَثِيرًا وَالذَّاكِرَاتُ»",
            translationEn = "The Mufarridun have gone ahead. They asked: Who are the Mufarridun, O Messenger of Allah? He said: Those men and women who remember Allah frequently.",
            virtueAr = "رواه مسلم عن أبي هريرة رضي الله عنه - علو منزلة المكثرين من ذكر الله",
            virtueEn = "Sahih Muslim - The lofty station of those who remember Allah abundantly",
            attributionAr = "صحيح مسلم",
            attributionEn = "Sahih Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1206,
            category = AzkarCategory.PROPHETIC_HADITHS,
            arabicText = "قال رسول الله ﷺ: «مَثَلُ الَّذِي يَذْكُرُ رَبَّهُ وَالَّذِي لاَ يَذْكُرُ رَبَّهُ، مَثَلُ الْحَيِّ وَالْمَيِّتِ»",
            translationEn = "The likeness of the one who remembers his Lord and the one who does not is like the living and the dead.",
            virtueAr = "رواه البخاري ومسلم - حياة القلوب والأرواح بدوام ذكر الله",
            virtueEn = "Sahih Bukhari & Muslim - The spiritual life instilled by remembrance",
            attributionAr = "متفق عليه",
            attributionEn = "Bukhari & Muslim",
            targetCount = 1
        ),

        // ==========================================
        // 16. الأربعون النووية (FORTY_NAWAWI)
        // ==========================================
        AzkarItem(
            id = 1301,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث الأول: «إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى، فَمَنْ كَانَتْ هِجْرَتُهُ إِلَى اللَّهِ وَرَسُولِهِ، فَهِجْرَتُهُ إِلَى اللَّهِ وَرَسُولِهِ، وَمَنْ كَانَتْ هِجْرَتُهُ لِدُنْيَا يُصِيبُهَا أَوِ امْرَأَةٍ يَنْكِحُهَا فَهِجْرَتُهُ إِلَى مَا هَاجَرَ إِلَيْهِ»",
            translationEn = "Hadith 1: Actions are but by intention, and every man shall have only that which he intended.",
            virtueAr = "رواه البخاري ومسلم عن عمر بن الخطاب رضي الله عنه - مدار قبول الأعمال على النية",
            virtueEn = "The foundation of sincere intention in Islam",
            attributionAr = "الحديث الأول - متفق عليه",
            attributionEn = "Hadith 1 - Bukhari & Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1302,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث الثاني (حديث جبريل عليه السلام): «الإِسْلاَمُ أَنْ تَشْهَدَ أَنْ لاَ إِلَهَ إِلاَّ اللَّهُ وَأَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، وَتُقِيمَ الصَّلاَةَ، وَتُؤْتِيَ الزَّكَاةَ، وَتَصُومَ رَمَضَانَ، وَتَحُجَّ الْبَيْتَ إِنِ اسْتَطَعْتَ إِلَيْهِ سَبِيلاً... وَالإِيمَانُ أَنْ تُؤْمِنَ بِاللَّهِ وَمَلاَئِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ وَالْيَوْمِ الآخِرِ وَتُؤْمِنَ بِالْقَدَرِ خَيْرِهِ وَشَرِّهِ... وَالإِحْسَانُ أَنْ تَعْبُدَ اللَّهَ كَأَنَّكَ تَرَاهُ، فَإِنْ لَمْ تَكُنْ تَرَاهُ فَإِنَّهُ يَرَاكَ»",
            translationEn = "Hadith 2: Islam, Iman, and Ihsan explained in the Hadith of Jibril (peace be upon him).",
            virtueAr = "رواه مسلم عن عمر بن الخطاب رضي الله عنه - أم السنة وجامع مراتب الدين",
            virtueEn = "Comprehensive summary of the religion's pillars and spiritual excellence",
            attributionAr = "الحديث الثاني - صحيح مسلم",
            attributionEn = "Hadith 2 - Sahih Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1303,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث الثالث: «بُنِيَ الإِسْلاَمُ عَلَى خَمْسٍ: شَهَادَةِ أَنْ لاَ إِلَهَ إِلاَّ اللَّهُ وَأَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، وَإِقَامِ الصَّلاَةِ، وَإِيتَاءِ الزَّكَاةِ، وَحَجِّ الْبَيْتِ، وَصَوْمِ رَمَضَانَ»",
            translationEn = "Hadith 3: Islam is built upon five pillars.",
            virtueAr = "رواه البخاري ومسلم عن ابن عمر رضي الله عنهما - دعائم الإسلام الخمس",
            virtueEn = "The Five Pillars upon which Islam is founded",
            attributionAr = "الحديث الثالث - متفق عليه",
            attributionEn = "Hadith 3 - Bukhari & Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1304,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث الرابع: «إِنَّ أَحَدَكُمْ يُجْمَعُ خَلْقُهُ فِي بَطْنِ أُمِّهِ أَرْبَعِينَ يَوْمًا نُطْفَةً، ثُمَّ يَكُونُ عَلَقَةً مِثْلَ ذَلِكَ، ثُمَّ يَكُونُ مُضْغَةً مِثْلَ ذَلِكَ، ثُمَّ يُرْسَلُ إِلَيْهِ الْمَلَكُ فَيَنْفُخُ فِيهِ الرُّوحَ وَيُؤْمَرُ بِأَرْبَعِ كَلِمَاتٍ: بِكَتْبِ رِزْقِهِ وَأَجَلِهِ وَعَمَلِهِ وَشَقِيٌّ أَوْ سَعِيدٌ...»",
            translationEn = "Hadith 4: The creation of each one of you is gathered in his mother's womb for forty days...",
            virtueAr = "رواه البخاري ومسلم عن ابن مسعود رضي الله عنه - الإيمان بالقدر والعمل الصالح حتى الختام",
            virtueEn = "Faith in divine decree and striving until the end of life",
            attributionAr = "الحديث الرابع - متفق عليه",
            attributionEn = "Hadith 4 - Bukhari & Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1305,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث الخامس: «مَنْ أَحْدَثَ فِي أَمْرِنَا هَذَا مَا لَيْسَ مِنْهُ فَهُوَ رَدٌّ» وفي رواية: «مَنْ عَمِلَ عَمَلاً لَيْسَ عَلَيْهِ أَمْرُنَا فَهُوَ رَدٌّ»",
            translationEn = "Hadith 5: Whoever innovates something in this matter of ours that is not of it will have it rejected.",
            virtueAr = "رواه البخاري ومسلم عن عائشة رضي الله عنها - ميزان الأعمال الظاهرة واتباع السنة",
            virtueEn = "Following the Sunnah in all acts of worship",
            attributionAr = "الحديث الخامس - متفق عليه",
            attributionEn = "Hadith 5 - Bukhari & Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1306,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث السادس: «إِنَّ الْحَلاَلَ بَيِّنٌ، وَإِنَّ الْحَرَامَ بَيِّنٌ، وَبَيْنَهُمَا مُشْتَبِهَاتٌ لاَ يَعْلَمُهُنَّ كَثِيرٌ مِنَ النَّاسِ، فَمَنِ اتَّقَى الشُّبُهَاتِ فَقَدِ اسْتَبْرَأَ لِدِينِهِ وَعِرْضِهِ... أَلاَ وَإِنَّ فِي الْجَسَدِ مُضْغَةً إِذَا صَلَحَتْ صَلَحَ الْجَسَدُ كُلُّهُ، وَإِذَا فَسَدَتْ فَسَدَ الْجَسَدُ كُلُّهُ، أَلاَ وَهِيَ الْقَلْبُ»",
            translationEn = "Hadith 6: The lawful is clear and the unlawful is clear, and between them are doubtful matters... Truly in the body there is a morsel of flesh which, if it be whole, all the body is whole: truly it is the heart.",
            virtueAr = "رواه البخاري ومسلم عن النعمان بن بشير رضي الله عنهما - الورع وصلاح القلب",
            virtueEn = "Piety, avoiding doubtful matters, and the centrality of the heart",
            attributionAr = "الحديث السادس - متفق عليه",
            attributionEn = "Hadith 6 - Bukhari & Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1307,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث السابع: «الدِّينُ النَّصِيحَةُ» قُلْنَا: لِمَنْ؟ قَالَ: «لِلَّهِ وَلِكِتَابِهِ وَلِرَسُولِهِ وَلِأَئِمَّةِ الْمُسْلِمِينَ وَعَامَّتِهِمْ»",
            translationEn = "Hadith 7: The religion is sincerity (Nasihah). We said: To whom? He said: To Allah, His Book, His Messenger, and to the leaders of the Muslims and their common folk.",
            virtueAr = "رواه مسلم عن تميم الداري رضي الله عنه - الإخلاص والنصح للمسلمين",
            virtueEn = "Sincerity and goodwill in all aspects of Muslim life",
            attributionAr = "الحديث السابع - صحيح مسلم",
            attributionEn = "Hadith 7 - Sahih Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1308,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث التاسع: «مَا نَهَيْتُكُمْ عَنْهُ فَاجْتَنِبُوهُ، وَمَا أَمَرْتُكُمْ بِهِ فَأْتُوا مِنْهُ مَا اسْتَطَعْتُمْ، فَإِنَّمَا أَهْلَكَ الَّذِينَ مِنْ قَبْلِكُمْ كَثْرَةُ مَسَائِلِهِمْ وَاخْتِلاَفُهُمْ عَلَى أَنْبِيَائِهِمْ»",
            translationEn = "Hadith 9: What I have forbidden you, avoid; and what I have ordered you, do as much of it as you can.",
            virtueAr = "رواه البخاري ومسلم عن أبي هريرة رضي الله عنه - التيسير في الشريعة والامتثال",
            virtueEn = "Compliance and capacity in divine commands",
            attributionAr = "الحديث التاسع - متفق عليه",
            attributionEn = "Hadith 9 - Bukhari & Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1309,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث العاشر: «أَيُّهَا النَّاسُ إِنَّ اللَّهَ طَيِّبٌ لاَ يَقْبَلُ إِلاَّ طَيِّبًا، وَإِنَّ اللَّهَ أَمَرَ الْمُؤْمِنِينَ بِمَا أَمَرَ بِهِ الْمُرْسَلِينَ...»",
            translationEn = "Hadith 10: O people, Allah is Pure and accepts only that which is pure.",
            virtueAr = "رواه مسلم - أثر المطعم الحلال الطيب في إجابة الدعاء وقبول الصدقات",
            virtueEn = "Lawful earnings and answered prayers",
            attributionAr = "الحديث العاشر - صحيح مسلم",
            attributionEn = "Hadith 10 - Sahih Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1310,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث الحادي عشر: «دَعْ مَا يَرِيبُكَ إِلَى مَا لاَ يَرِيبُكَ، فَإِنَّ الصِّدْقَ طُمَأْنِينَةٌ وَإِنَّ الْكَذِبَ رِيبَةٌ»",
            translationEn = "Hadith 11: Leave that which makes you doubt for that which does not make you doubt; for truth is tranquility and falsehood is doubt.",
            virtueAr = "رواه الترمذي والنسائي عن الحسن بن علي رضي الله عنهما - قاعدة الورع وطمأنينة القلب",
            virtueEn = "Caution, piety, and peace of heart",
            attributionAr = "الحديث الحادي عشر - الترمذي",
            attributionEn = "Hadith 11 - Tirmidhi",
            targetCount = 1
        ),
        AzkarItem(
            id = 1311,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث الثاني عشر: «مِنْ حُسْنِ إِسْلاَمِ الْمَرْءِ تَرْكُهُ مَا لاَ يَعْنِيهِ»",
            translationEn = "Hadith 12: Part of the perfection of a person's Islam is his leaving that which does not concern him.",
            virtueAr = "رواه الترمذي وغيره - حفظ الوقت واللسان والاشتغال بما ينفع في الدنيا والآخرة",
            virtueEn = "Mindfulness of speech and focusing on what benefits",
            attributionAr = "الحديث الثاني عشر - الترمذي",
            attributionEn = "Hadith 12 - Tirmidhi",
            targetCount = 1
        ),
        AzkarItem(
            id = 1312,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث الثالث عشر: «لاَ يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ»",
            translationEn = "Hadith 13: None of you truly believes until he loves for his brother what he loves for himself.",
            virtueAr = "رواه البخاري ومسلم عن أنس رضي الله عنه - كمال الإيمان وسلامة الصدر",
            virtueEn = "Brotherhood and unselfish love for others",
            attributionAr = "الحديث الثالث عشر - متفق عليه",
            attributionEn = "Hadith 13 - Bukhari & Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1313,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث الخامس عشر: «مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ، وَمَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيُكْرِمْ جَارَهُ، وَمَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيُكْرِمْ ضَيْفَهُ»",
            translationEn = "Hadith 15: Let him who believes in Allah and the Last Day speak good or keep silent...",
            virtueAr = "رواه البخاري ومسلم - آداب اللسان وإكرام الجار والضيف",
            virtueEn = "Good speech, hospitality, and neighborly kindness",
            attributionAr = "الحديث الخامس عشر - متفق عليه",
            attributionEn = "Hadith 15 - Bukhari & Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1314,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث السادس عشر: أَنَّ رَجُلاً قَالَ لِلنَّبِيِّ ﷺ: أَوْصِنِي، قَالَ: «لاَ تَغْضَبْ» فَرَدَّدَ مِرَارًا، قَالَ: «لاَ تَغْضَبْ»",
            translationEn = "Hadith 16: A man said to the Prophet ﷺ, 'Advise me.' He said: 'Do not become angry.'",
            virtueAr = "رواه البخاري - جماع الأخلاق في ضبط النفس والحلم عند الغضب",
            virtueEn = "Overcoming anger and cultivating patience",
            attributionAr = "الحديث السادس عشر - البخاري",
            attributionEn = "Hadith 16 - Sahih Bukhari",
            targetCount = 1
        ),
        AzkarItem(
            id = 1315,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث الثامن عشر: «اتَّقِ اللَّهَ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِّئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ»",
            translationEn = "Hadith 18: Fear Allah wherever you are, follow up an evil deed with a good one and it will wipe it out, and behave towards people with good character.",
            virtueAr = "رواه الترمذي وقال حديث حسن - وصية جامعة لحق الله وحق العباد",
            virtueEn = "Comprehensive advice on piety and good character",
            attributionAr = "الحديث الثامن عشر - الترمذي",
            attributionEn = "Hadith 18 - Tirmidhi",
            targetCount = 1
        ),
        AzkarItem(
            id = 1316,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث التاسع عشر: «يَا غُلاَمُ إِنِّي أُعَلِّمُكَ كَلِمَاتٍ: احْفَظِ اللَّهَ يَحْفَظْكَ، احْفَظِ اللَّهَ تَجِدْهُ تُجَاهَكَ، إِذَا سَأَلْتَ فَاسْأَلِ اللَّهَ، وَإِذَا اسْتَعَنْتَ فَاسْتَعِنْ بِاللَّهِ، وَاعْلَمْ أَنَّ الأُمَّةَ لَوِ اجْتَمَعَتْ عَلَى أَنْ يَنْفَعُوكَ بِشَيْءٍ لَمْ يَنْفَعُوكَ إِلاَّ بِشَيْءٍ قَدْ كَتَبَهُ اللَّهُ لَكَ...»",
            translationEn = "Hadith 19: Be mindful of Allah and He will protect you. Be mindful of Allah and you will find Him before you. When you ask, ask of Allah; and when you seek help, seek help from Allah...",
            virtueAr = "رواه الترمذي عن ابن عباس رضي الله عنهما - وصية عظيمة في التوحيد والتوكل واليقين",
            virtueEn = "Divine protection, reliance, and certainty in Allah alone",
            attributionAr = "الحديث التاسع عشر - الترمذي",
            attributionEn = "Hadith 19 - Tirmidhi",
            targetCount = 1
        ),
        AzkarItem(
            id = 1317,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث الحادي والعشرون: قُلْتُ يَا رَسُولَ اللَّهِ قُلْ لِي فِي الإِسْلاَمِ قَوْلاً لاَ أَسْأَلُ عَنْهُ أَحَدًا غَيْرَكَ، قَالَ: «قُلْ آمَنْتُ بِاللَّهِ ثُمَّ اسْتَقِمْ»",
            translationEn = "Hadith 21: Say, 'I believe in Allah,' and then be steadfast.",
            virtueAr = "رواه مسلم عن سفيان بن عبد الله الثقفي رضي الله عنه - جمع الدين كله في الإيمان والاستقامة",
            virtueEn = "Steadfastness and perseverance in faith",
            attributionAr = "الحديث الحادي والعشرون - مسلم",
            attributionEn = "Hadith 21 - Sahih Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1318,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث الرابع والعشرون (الحديث القدسي): «يَا عِبَادِي إِنِّي حَرَّمْتُ الظُّلْمَ عَلَى نَفْسِي وَجَعَلْتُهُ بَيْنَكُمْ مُحَرَّمًا فَلاَ تَظَالَمُوا، يَا عِبَادِي كُلُّكُمْ ضَالٌّ إِلاَّ مَنْ هَدَيْتُهُ فَاسْتَهْدُونِي أَهْدِكُمْ، يَا عِبَادِي كُلُّكُمْ جَائِعٌ إِلاَّ مَنْ أَطْعَمْتُهُ فَاسْتَطْعِمُونِي أُطْعِمْكُمْ...»",
            translationEn = "Hadith 24 (Hadith Qudsi): O My servants, I have forbidden oppression for Myself and have made it forbidden among you, so do not oppress one another...",
            virtueAr = "رواه مسلم عن أبي ذر رضي الله عنه - كان أبو إدريس الخولاني إذا حدث بهذا الحديث جثا على ركبتيه تعظيماً لله",
            virtueEn = "Sahih Muslim - The majestic Hadith Qudsi of divine grace and justice",
            attributionAr = "الحديث الرابع والعشرون - مسلم",
            attributionEn = "Hadith 24 - Sahih Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1319,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث الثامن والثلاثون (حديث الولي): «إِنَّ اللَّهَ تَعَالَى قَالَ: مَنْ عَادَى لِي وَلِيًّا فَقَدْ آذَنْتُهُ بِالْحَرْبِ، وَمَا تَقَرَّبَ إِلَيَّ عَبْدِي بِشَيْءٍ أَحَبَّ إِلَيَّ مِمَّا افْتَرَضْتُ عَلَيْهِ، وَمَا يَزَالُ عَبْدِي يَتَقَرَّبُ إِلَيَّ بِالنَّوَافِلِ حَتَّى أُحِبَّهُ...»",
            translationEn = "Hadith 38 (Hadith Qudsi): My servant draws not near to Me with anything more loved by Me than the religious duties I have enjoined upon him, and My servant continues to draw near to Me with supererogatory works so that I shall love him...",
            virtueAr = "رواه البخاري عن أبي هريرة رضي الله عنه - طريق ولاية الله ومحبته بالمحافظة على الفرائض والنوافل",
            virtueEn = "Sahih Bukhari - Achieving the love of Allah through obligatory and voluntary worship",
            attributionAr = "الحديث الثامن والثلاثون - البخاري",
            attributionEn = "Hadith 38 - Sahih Bukhari",
            targetCount = 1
        ),
        AzkarItem(
            id = 1320,
            category = AzkarCategory.FORTY_NAWAWI,
            arabicText = "الحديث الثاني والأربعون: قَالَ اللَّهُ تَعَالَى: «يَا ابْنَ آدَمَ إِنَّكَ مَا دَعَوْتَنِي وَرَجَوْتَنِي غَفَرْتُ لَكَ عَلَى مَا كَانَ فِيكَ وَلاَ أُبَالِي، يَا ابْنَ آدَمَ لَوْ بَلَغَتْ ذُنُوبُكَ عَنَانَ السَّمَاءِ ثُمَّ اسْتَغْفَرْتَنِي غَفَرْتُ لَكَ وَلاَ أُبَالِي، يَا ابْنَ آدَمَ إِنَّكَ لَوْ أَتَيْتَنِي بِقُرَابِ الأَرْضِ خَطَايَا ثُمَّ لَقِيتَنِي لاَ تُشْرِكُ بِي شَيْئًا لأَتَيْتُكَ بِقُرَابِهَا مَغْفِرَةً»",
            translationEn = "Hadith 42 (Hadith Qudsi): O son of Adam, so long as you call upon Me and ask of Me, I shall forgive you for what you have done, and I shall not mind...",
            virtueAr = "رواه الترمذي عن أنس بن مالك رضي الله عنه - أرجى حديث في سعة رحمة الله ومغفرته للتائبين والموحدين",
            virtueEn = "Sunan At-Tirmidhi - The vast mercy and forgiveness of Allah for those who call upon Him",
            attributionAr = "الحديث الثاني والأربعون - الترمذي",
            attributionEn = "Hadith 42 - Tirmidhi",
            targetCount = 1
        ),

        // ==========================================
        // 17. روائع أذكار وأدعية حصن المسلم المأثورة
        // ==========================================
        AzkarItem(
            id = 1401,
            category = AzkarCategory.SLEEP,
            arabicText = "مَا يَقُولُ مَنْ تَعَارَّ مِنَ اللَّيْلِ: «لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلَا إِلَهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ، رَبِّ اغْفِرْ لِي».",
            translationEn = "Supplication upon waking up during the night: None has the right to be worshipped except Allah alone, without partner. All sovereignty and praise belong to Him... O Lord, forgive me.",
            virtueAr = "رواه البخاري عن عبادة بن الصامت رضي الله عنه - قال ﷺ: «مَنْ تَعَارَّ مِنَ اللَّيْلِ فَقَالَ ذَلِكَ ثُمَّ دَعَا اسْتُجِيبَ لَهُ، فَإِنْ تَوَضَّأَ وَصَلَّى قُبِلَتْ صَلَاتُهُ»",
            virtueEn = "Sahih Bukhari - Whoever says this upon waking at night, their supplication is answered, and if they pray, it is accepted.",
            attributionAr = "حصن المسلم - البخاري",
            attributionEn = "Hisn Al-Muslim - Bukhari",
            targetCount = 1
        ),
        AzkarItem(
            id = 1402,
            category = AzkarCategory.SLEEP,
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي عَافَانِي فِي جَسَدِي، وَرَدَّ عَلَيَّ رُوحِي، وَأَذِنَ لِي بِذِكْرِهِ.",
            translationEn = "All praise is for Allah who restored health to my body, returned to me my soul, and permitted me to remember Him.",
            virtueAr = "رواه الترمذي عن أبي هريرة رضي الله عنه - شكر النعمة عند استيقاظ البدن وانشراح الروح بالذكر",
            virtueEn = "Sunan At-Tirmidhi - Gratitude upon waking with a healthy body and awakened soul",
            attributionAr = "حصن المسلم - الترمذي",
            attributionEn = "Hisn Al-Muslim - Tirmidhi",
            targetCount = 1
        ),
        AzkarItem(
            id = 1403,
            category = AzkarCategory.HOME_MOSQUE,
            arabicText = "دُعَاءُ الْمَشْيِ إِلَى الْمَسْجِدِ: «اللَّهُمَّ اجْعَلْ فِي قَلْبِي نُورًا، وَفِي لِسَانِي نُورًا، وَفِي سَمْعِي نُورًا، وَفِي بَصَرِي نُورًا، وَمِنْ فَوْقِي نُورًا، وَمِنْ تَحْتِي نُورًا، وَعَنْ يَمِينِي نُورًا، وَعَنْ شِمَالِي نُورًا، وَمِنْ أَمَامِي نُورًا، وَمِنْ خَلْفِي نُورًا، وَاجْعَلْ فِي نَفْسِي نُورًا، وَأَعْظِمْ لِي نُورًا».",
            translationEn = "Supplication when walking to the mosque: O Allah, place light in my heart, light in my tongue, light in my hearing, light in my sight, light above me, light below me...",
            virtueAr = "متفق عليه (البخاري ومسلم) عن ابن عباس رضي الله عنهما - نور تام للعبد في خطاه إلى صلاة الجماعة",
            virtueEn = "Bukhari & Muslim - Comprehensive light in every faculty when proceeding to the mosque",
            attributionAr = "حصن المسلم - متفق عليه",
            attributionEn = "Hisn Al-Muslim - Bukhari & Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1404,
            category = AzkarCategory.HOME_MOSQUE,
            arabicText = "دُعَاءُ الْفَرَاغِ مِنَ الْوُضُوءِ: «أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ، اللَّهُمَّ اجْعَلْنِي مِنَ التَّوَّابِينَ، وَاجْعَلْنِي مِنَ الْمُتَطَهِّرِينَ، سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ، أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا أَنْتَ، أَسْتَغْفِرُكَ وَأَتُوبُ إِلَيْكَ».",
            translationEn = "After completing ablution: I testify that none has the right to be worshipped except Allah alone, and Muhammad is His slave and Messenger. O Allah, make me of the repentant and purified...",
            virtueAr = "رواه مسلم والترمذي والنسائي - قال ﷺ: «فُتِحَتْ لَهُ أَبْوَابُ الْجَنَّةِ الثَّمَانِيَةُ يَدْخُلُ مِنْ أَيِّهَا شَاءَ»",
            virtueEn = "Sahih Muslim & Tirmidhi - The eight gates of Paradise are opened for whoever recites it after Wudu",
            attributionAr = "حصن المسلم - مسلم والترمذي",
            attributionEn = "Hisn Al-Muslim - Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1405,
            category = AzkarCategory.HOME_MOSQUE,
            arabicText = "دُعَاءُ الْخُرُوجِ مِنَ الْمَنْزِلِ: «بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ، اللَّهُمَّ إِنِّي أَعُوذُ بِكَ أَنْ أَضِلَّ أَوْ أُضَلَّ، أَوْ أَزِلَّ أَوْ أُزَلَّ، أَوْ أَظْلِمَ أَوْ أُظْلَمَ، أَوْ أَجْهَلَ أَوْ يُجْهَلَ عَلَيَّ».",
            translationEn = "Leaving home: In the name of Allah, I trust in Allah; there is no power nor strength except by Allah. O Allah, I seek refuge with You lest I stray or be led astray...",
            virtueAr = "رواه أبو داود والترمذي والنسائي - يُقال له: «كُفِيتَ، وَوُقِيتَ، وَهُدِيتَ»، وَتَنَحَّى عَنْهُ الشَّيْطَانُ",
            virtueEn = "Abu Dawud & Tirmidhi - An angel calls: You are guided, defended and protected, and Satan retreats",
            attributionAr = "حصن المسلم - أبو داود والترمذي",
            attributionEn = "Hisn Al-Muslim - Sunan",
            targetCount = 1
        ),
        AzkarItem(
            id = 1406,
            category = AzkarCategory.HOME_MOSQUE,
            arabicText = "دُعَاءُ لُبْسِ الثَّوْبِ الْجَدِيدِ: «الْحَمْدُ لِلَّهِ الَّذِي كَسَانِي هَذَا الثَّوْبَ وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ».",
            translationEn = "Upon wearing a garment: Praise be to Allah who has clothed me with this garment and provided it for me with no power or strength from myself.",
            virtueAr = "رواه أبو داود والترمذي - قال ﷺ: «مَنْ لَبِسَ ثَوْبًا فَقَالَ ذَلِكَ غُفِرَ لَهُ مَا تَقَدَّمَ مِنْ ذَنْبِهِ»",
            virtueEn = "Sunan Abu Dawud - Forgiveness of previous sins for expressing gratitude for one's clothing",
            attributionAr = "حصن المسلم - أبو داود",
            attributionEn = "Hisn Al-Muslim - Abu Dawud",
            targetCount = 1
        ),
        AzkarItem(
            id = 1407,
            category = AzkarCategory.RELIEF_ANXIETY,
            arabicText = "دُعَاءُ الْكَرْبِ الْعَظِيمِ: «لَا إِلَهَ إِلَّا اللَّهُ الْعَظِيمُ الْحَلِيمُ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ الْعَرْشِ الْعَظِيمِ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ السَّمَاوَاتِ وَرَبُّ الْأَرْضِ وَرَبُّ الْعَرْشِ الْكَرِيمِ».",
            translationEn = "Great distress supplication: There is no deity except Allah, the Magnificent, the Forbearing. There is no deity except Allah, Lord of the Mighty Throne...",
            virtueAr = "متفق عليه (البخاري ومسلم) عن ابن عباس رضي الله عنهما - كان النبي ﷺ يدعو به عند الكرب والشدائد",
            virtueEn = "Bukhari & Muslim - The Prophet's ﷺ master prayer in times of intense grief and distress",
            attributionAr = "حصن المسلم - متفق عليه",
            attributionEn = "Hisn Al-Muslim - Bukhari & Muslim",
            targetCount = 3
        ),
        AzkarItem(
            id = 1408,
            category = AzkarCategory.RELIEF_ANXIETY,
            arabicText = "دُعَاءُ إِذْهَابِ الْهَمِّ وَالْحَزَنِ: «اللَّهُمَّ إِنِّي عَبْدُكَ، وَابْنُ عَبْدِكَ، وَابْنُ أَمَتِكَ، نَاصِيَتِي بِيَدِكَ، مَاضٍ فِيَّ حُكْمُكَ، عَدْلٌ فِيَّ قَضَاؤُكَ، أَسْأَلُكَ بِكُلِّ اسْمٍ هُوَ لَكَ سَمَّيْتَ بِهِ نَفْسَكَ، أَوْ أَنْزَلْتَهُ فِي كِتَابِكَ، أَوْ عَلَّمْتَهُ أَحَدًا مِنْ خَلْقِكَ، أَوِ اسْتَأْثَرْتَ بِهِ فِي عِلْمِ الْغَيْبِ عِنْدَكَ: أَنْ تَجْعَلَ الْقُرْآنَ رَبِيعَ قَلْبِي، وَنُورَ صَدْرِي، وَجَلَاءَ حُزْنِي، وَذَهَابَ هَمِّي».",
            translationEn = "Supplication for removal of sorrow: O Allah, I am Your servant, son of Your servant... make the Quran the spring of my heart, the light of my chest, the banisher of my grief and anxiety.",
            virtueAr = "رواه أحمد وصححه الألباني - قال ﷺ: «مَا أَصَابَ أَحَدًا هَمٌّ وَلَا حَزَنٌ فَقَالَهَا إِلَّا أَذْهَبَ اللَّهُ هَمَّهُ وَأَبْدَلَهُ مَكَانَ حُزْنِهِ فَرَحًا»",
            virtueEn = "Musnad Ahmad - Allah promises to replace deep sadness and grief with relief and joy",
            attributionAr = "حصن المسلم - مسند أحمد",
            attributionEn = "Hisn Al-Muslim - Ahmad",
            targetCount = 1
        ),
        AzkarItem(
            id = 1409,
            category = AzkarCategory.RELIEF_ANXIETY,
            arabicText = "دُعَاءُ ذِي النُّونِ فِي بَطْنِ الْحُوتِ: «لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ».",
            translationEn = "Dua of Yunus in the belly of the whale: None has the right to be worshipped except You; exalted are You. Indeed, I have been of the wrongdoers.",
            virtueAr = "رواه الترمذي وصححه الألباني - قال ﷺ: «دَعْوَةُ ذِي النُّونِ إِذْ دَعَا وَهُوَ فِي بَطْنِ الْحُوتِ... فَإِنَّهُ لَمْ يَدْعُ بِهَا رَجُلٌ مُسْلِمٌ فِي شَيْءٍ قَطُّ إِلَّا اسْتَجَابَ اللَّهُ لَهُ»",
            virtueEn = "Sunan At-Tirmidhi - No Muslim supplicates with this in any distress except that Allah answers him",
            attributionAr = "حصن المسلم - الترمذي",
            attributionEn = "Hisn Al-Muslim - Tirmidhi",
            targetCount = 3
        ),
        AzkarItem(
            id = 1410,
            category = AzkarCategory.PROVISION_BLESSING,
            arabicText = "دُعَاءُ قَضَاءِ الدَّيْنِ وَالْغِنَى عَنِ النَّاسِ: «اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ».",
            translationEn = "Debt relief supplication: O Allah, suffice me with what is lawful against what is unlawful, and enrich me with Your bounty so that I am free of need from anyone else.",
            virtueAr = "رواه الترمذي عن علي رضي الله عنه - قال: «لَوْ كَانَ عَلَيْكَ مِثْلُ جَبَلِ صِيرٍ دَيْنًا أَدَّاهُ اللَّهُ عَنْكَ»",
            virtueEn = "Sunan At-Tirmidhi - Guaranteed relief even if one's debt is as vast as a mountain",
            attributionAr = "حصن المسلم - الترمذي",
            attributionEn = "Hisn Al-Muslim - Tirmidhi",
            targetCount = 3
        ),
        AzkarItem(
            id = 1411,
            category = AzkarCategory.PROVISION_BLESSING,
            arabicText = "«اللَّهُمَّ مَالِكَ الْمُلْكِ تُؤْتِي الْمُلْكَ مَن تَشَاءُ وَتَنزِعُ الْمُلْكَ مِمَّن تَشَاءُ وَتُعِزُّ مَن تَشَاءُ وَتُذِلُّ مَن تَشَاءُ بِيَدِكَ الْخَيْرُ إِنَّكَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ • رَحْمَنَ الدُّنْيَا وَالْآخِرَةِ وَرَحِيمَهُمَا، تُعْطِيهِمَا مَنْ تَشَاءُ وَتَمْنَعُ مِنْهُمَا مَنْ تَشَاءُ، ارْحَمْنِي رَحْمَةً تُغْنِينِي بِهَا عَنْ رَحْمَةِ مَنْ سِوَاكَ».",
            translationEn = "O Allah, Owner of Sovereignty... Merciful of this world and the Hereafter, grant me mercy that suffices me from the mercy of anyone other than You.",
            virtueAr = "رواه الطبراني وحسنه الألباني عن معاذ بن جبل رضي الله عنه - وصية نبوية شريفة لوفاء الديون وتيسير الأرزاق",
            virtueEn = "At-Tabarani - Prophetic supplication for comprehensive barakah and debt settlement",
            attributionAr = "حصن المسلم - الطبراني",
            attributionEn = "Hisn Al-Muslim - Tabarani",
            targetCount = 1
        ),
        AzkarItem(
            id = 1412,
            category = AzkarCategory.HEALING_HEALTH,
            arabicText = "رُقْيَةُ الْمَرِيضِ وَوَضْعُ الْيَدِ عَلَى مَوْضِعِ الأَلَمِ: «بِسْمِ اللَّهِ (ثَلَاثًا)، أَعُوذُ بِاللَّهِ وَقُدْرَتِهِ مِنْ شَرِّ مَا أَجِدُ وَأُحَاذِرُ (سَبْعَ مَرَّاتٍ)».",
            translationEn = "Ruqyah when feeling pain: Place hand on the aching spot and say: In the Name of Allah (3 times), then: I seek refuge in Allah and His power from the evil of what I feel and fear (7 times).",
            virtueAr = "رواه مسلم عن عثمان بن أبي العاص الثقفي رضي الله عنه - شفاء فوري بإذن الله لأوجاع الجسد",
            virtueEn = "Sahih Muslim - The Sunnah method of self-healing by placing hand over pain and invoking Allah",
            attributionAr = "حصن المسلم - مسلم",
            attributionEn = "Hisn Al-Muslim - Muslim",
            targetCount = 7
        ),
        AzkarItem(
            id = 1413,
            category = AzkarCategory.HEALING_HEALTH,
            arabicText = "دُعَاءُ عِيَادَةِ الْمَرِيضِ: «أَسْأَلُ اللَّهَ الْعَظِيمَ رَبَّ الْعَرْشِ الْعَظِيمِ أَنْ يَشْفِيَكَ».",
            translationEn = "Visiting the sick: I ask Allah the Almighty, Lord of the Magnificent Throne, to cure you (recited 7 times).",
            virtueAr = "رواه الترمذي وأبو داود عن ابن عباس رضي الله عنهما - قال ﷺ: «مَا مِنْ عَبْدٍ مُسْلِمٍ يَعُودُ مَرِيضًا لَمْ يَحْضُرْ أَجَلُهُ فَيَقُولُ سَبْعَ مَرَّاتٍ... إِلَّا عُوفِيَ»",
            virtueEn = "Abu Dawud & Tirmidhi - Recited 7 times when visiting the ill to ensure divine cure and healing",
            attributionAr = "حصن المسلم - أبو داود والترمذي",
            attributionEn = "Hisn Al-Muslim - Sunan",
            targetCount = 7
        ),
        AzkarItem(
            id = 1414,
            category = AzkarCategory.HEALING_HEALTH,
            arabicText = "دُعَاءُ النَّبِيِّ ﷺ لِلشِّفَاءِ: «اللَّهُمَّ رَبَّ النَّاسِ، أَذْهِبِ الْبَاسَ، اشْفِ أَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَمًا».",
            translationEn = "Prophetic prayer for illness: O Allah, Lord of mankind, remove the suffering. Heal, You are the Healer. There is no cure except Your cure, a cure that leaves no disease behind.",
            virtueAr = "متفق عليه (البخاري ومسلم) عن عائشة رضي الله عنها - كان النبي ﷺ يرقي بها أهله ويمسح بيمينه",
            virtueEn = "Bukhari & Muslim - The foundational prophetic ruqyah for complete recovery",
            attributionAr = "حصن المسلم - متفق عليه",
            attributionEn = "Hisn Al-Muslim - Bukhari & Muslim",
            targetCount = 3
        ),
        AzkarItem(
            id = 1415,
            category = AzkarCategory.TRAVEL,
            arabicText = "دُعَاءُ الرُّكُوبِ وَالسَّفَرِ: «بِسْمِ اللَّهِ، الْحَمْدُ لِلَّهِ، ﴿سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ • وَإِنَّا إِلَى رَبِّنَا لَمُنقَلِبُونَ﴾، الْحَمْدُ لِلَّهِ، الْحَمْدُ لِلَّهِ، الْحَمْدُ لِلَّهِ، اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ، اللَّهُمَّ إِنَّا نَسْأَلُكَ فِي سَفَرِنَا هَذَا الْبِرَّ وَالتَّقْوَى، وَمِنَ الْعَمَلِ مَا تَرْضَى، اللَّهُمَّ هَوِّنْ عَلَيْنَا سَفَرَنَا هَذَا وَاطْوِ عَنَّا بُعْدَهُ، اللَّهُمَّ أَنْتَ الصَّاحِبُ فِي السَّفَرِ، وَالْخَلِيفَةُ فِي الْأَهْلِ».",
            translationEn = "Travel supplication: In the name of Allah, praise be to Allah. Glory to Him who has subjected this unto us... O Allah, We ask You in this journey of ours for righteousness and piety...",
            virtueAr = "رواه مسلم عن ابن عمر رضي الله عنهما - حرز وأمان للمسافر في حله وترحاله وحفظ لأهله وماله",
            virtueEn = "Sahih Muslim - Divine accompaniment, protection of family and ease on every journey",
            attributionAr = "حصن المسلم - مسلم",
            attributionEn = "Hisn Al-Muslim - Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1416,
            category = AzkarCategory.TRAVEL,
            arabicText = "دُعَاءُ الرُّجُوعِ مِنَ السَّفَرِ: «آيِبُونَ، تَائِبُونَ، عَابِدُونَ، لِرَبِّنَا حَامِدُونَ».",
            translationEn = "Returning from journey: We are returning, repenting, worshipping, and to our Lord giving praise.",
            virtueAr = "متفق عليه (البخاري ومسلم) - كان النبي ﷺ يقولها إذا قفل من جيش أو حج أو عمرة ويكررها حتى يدخل بيته",
            virtueEn = "Bukhari & Muslim - Recited upon return until stepping foot inside one's hometown and home",
            attributionAr = "حصن المسلم - متفق عليه",
            attributionEn = "Hisn Al-Muslim - Bukhari & Muslim",
            targetCount = 3
        ),
        AzkarItem(
            id = 1417,
            category = AzkarCategory.JAWAMI_DUA,
            arabicText = "«اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى، وَالتُّقَى، وَالْعَفَافَ، وَالْغِنَى».",
            translationEn = "O Allah, I ask You for guidance, piety, chastity, and self-sufficiency.",
            virtueAr = "رواه مسلم عن عبد الله بن مسعود رضي الله عنه - جمعت أربع كلمات خير الدين والدنيا وصلاح القلب والجسد",
            virtueEn = "Sahih Muslim - The most concise, all-encompassing prayer for religion and worldly dignity",
            attributionAr = "حصن المسلم - مسلم",
            attributionEn = "Hisn Al-Muslim - Muslim",
            targetCount = 3
        ),
        AzkarItem(
            id = 1418,
            category = AzkarCategory.JAWAMI_DUA,
            arabicText = "«اللَّهُمَّ أَصْلِحْ لِي دِينِي الَّذِي هُوَ عِصْمَةُ أَمْرِي، وَأَصْلِحْ لِي دُنْيَايَ الَّتِي فِيهَا مَعَاشِي، وَأَصْلِحْ لِي آخِرَتِي الَّتِي فِيهَا مَعَادِي، وَاجْعَلِ الْحَيَاةَ زِيَادَةً لِي فِي كُلِّ خَيْرٍ، وَاجْعَلِ الْمَوْتَ رَاحَةً لِي مِنْ كُلِّ شَرٍّ».",
            translationEn = "O Allah, set right my religion which is the safeguard of my affairs, set right my world in which is my livelihood, and set right my Hereafter to which is my return...",
            virtueAr = "رواه مسلم عن أبي هريرة رضي الله عنه - كمال التوازن الإيماني وسعادة الدارين",
            virtueEn = "Sahih Muslim - The ultimate prophetic formula for balanced spiritual and worldly success",
            attributionAr = "حصن المسلم - مسلم",
            attributionEn = "Hisn Al-Muslim - Muslim",
            targetCount = 1
        ),
        AzkarItem(
            id = 1419,
            category = AzkarCategory.JAWAMI_DUA,
            arabicText = "«يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ • اللَّهُمَّ مُصَرِّفَ الْقُلُوبِ صَرِّفْ قُلُوبَنَا عَلَى طَاعَتِكَ».",
            translationEn = "O Turner of the hearts, keep my heart firm upon Your religion. O Director of the hearts, direct our hearts to Your obedience.",
            virtueAr = "رواه الترمذي ومسلم - كان أكثر دعاء النبي ﷺ كما روت أم سلمة وعائشة رضي الله عنهما",
            virtueEn = "Muslim & Tirmidhi - The most frequent supplication of the Prophet ﷺ for spiritual firmness",
            attributionAr = "حصن المسلم - مسلم والترمذي",
            attributionEn = "Hisn Al-Muslim - Muslim",
            targetCount = 3
        ),
        AzkarItem(
            id = 1420,
            category = AzkarCategory.JAWAMI_DUA,
            arabicText = "دُعَاءُ كَفَّارَةِ الْمَجْلِسِ: «سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ، أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا أَنْتَ، أَسْتَغْفِرُكَ وَأَتُوبُ إِلَيْكَ».",
            translationEn = "Expiation of the gathering: Glory is to You, O Allah, and praise. I testify that none has the right to be worshipped except You. I ask Your forgiveness and turn to You in repentance.",
            virtueAr = "رواه الترمذي والنسائي وصححه الألباني - كفارة تامة لكل ما كان من لغو أو تقصير في أي مجلس أو حديث",
            virtueEn = "Tirmidhi - Perfect expiation and forgiveness for whatever lapses occurred in any gathering",
            attributionAr = "حصن المسلم - الترمذي",
            attributionEn = "Hisn Al-Muslim - Tirmidhi",
            targetCount = 1
        ),
        AzkarItem(
            id = 1421,
            category = AzkarCategory.QURANIC_DUA,
            arabicText = "﴿رَبِّ اشْرَحْ لِي صَدْرِي • وَيَسِّرْ لِي أَمْرِي • وَاحْلُلْ عُقْدَةً مِّن لِّسَانِي • يَفْقَهُوا قَوْلِي﴾",
            translationEn = "My Lord, expand for me my breast [with assurance], ease for me my task, and untie the knot from my tongue that they may understand my speech.",
            virtueAr = "سورة طه: 25-28 - دعاء كليم الله موسى عليه السلام لانشراح الصدر وتيسير الأمور الصعبة وفصاحة اللسان",
            virtueEn = "Surah Ta-Ha 25-28 - Prophet Musa's prayer for inner clarity, ease of hardship and articulation",
            attributionAr = "القرآن الكريم - طه",
            attributionEn = "Holy Quran - Ta-Ha",
            targetCount = 3
        ),
        AzkarItem(
            id = 1422,
            category = AzkarCategory.QURANIC_DUA,
            arabicText = "﴿رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا﴾",
            translationEn = "Our Lord, grant us from among our wives and offspring comfort to our eyes and make us an example for the righteous.",
            virtueAr = "سورة الفرقان: 74 - دعاء عباد الرحمن لصلاح البيوت وبر الأبناء والريادة في التقوى والخير",
            virtueEn = "Surah Al-Furqan 74 - Supplication of the servants of the Most Merciful for family righteousness",
            attributionAr = "القرآن الكريم - الفرقان",
            attributionEn = "Holy Quran - Furqan",
            targetCount = 3
        ),
        AzkarItem(
            id = 1423,
            category = AzkarCategory.QURANIC_DUA,
            arabicText = "﴿رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً ۚ إِنَّكَ أَنتَ الْوَهَّابُ﴾",
            translationEn = "Our Lord, let not our hearts deviate after You have guided us and grant us from Yourself mercy. Indeed, You are the Bestower.",
            virtueAr = "سورة آل عمران: 8 - دعاء الراسخين في العلم للثبات على الحق وعصمة القلب من الفتن",
            virtueEn = "Surah Ali 'Imran 8 - Supplication of those firmly grounded in knowledge for steadfast guidance",
            attributionAr = "القرآن الكريم - آل عمران",
            attributionEn = "Holy Quran - Ali 'Imran",
            targetCount = 3
        )
    )
    }
}
