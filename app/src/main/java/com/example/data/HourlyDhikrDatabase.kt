package com.example.data

object HourlyDhikrDatabase {

    data class HourlyItem(
        val titleAr: String,
        val textAr: String,
        val sourceAr: String,
        val titleEn: String,
        val textEn: String,
        val sourceEn: String
    )

    private val CORE_ITEMS by lazy { listOf(
        HourlyItem(
            titleAr = "📖 آية وتدبر من القرآن الكريم",
            textAr = "﴿أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ\u00A0﴿٢٨﴾﴾",
            sourceAr = "سورة الرعد • الآية ٢٨",
            titleEn = "Quran Reflection",
            textEn = "Unquestionably, by the remembrance of Allah hearts are assured.",
            sourceEn = "Surah Ar-Ra'd: 28"
        ),
        HourlyItem(
            titleAr = "🤲 دعاء جامع مبارك",
            textAr = "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ",
            sourceAr = "صحيح أبي داود",
            titleEn = "Prophetic Dua",
            textEn = "O Allah, help me remember You, thank You, and worship You well.",
            sourceEn = "Sahih Abi Dawud"
        ),
        HourlyItem(
            titleAr = "📖 آية كريمة",
            textAr = "﴿وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ ۖ أُجِيبُ دَعْوَةَ الدَّاعِ إِذَا دَعَانِ\u00A0﴿١٨٦﴾﴾",
            sourceAr = "سورة البقرة • الآية ١٨٦",
            titleEn = "Noble Verse",
            textEn = "And when My servants ask you concerning Me, indeed I am near. I respond to the invocation of the supplicant when he calls upon Me.",
            sourceEn = "Surah Al-Baqarah: 186"
        ),
        HourlyItem(
            titleAr = "🤲 الصلاة على النبي ﷺ",
            textAr = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى نَبِيِّنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِينَ",
            sourceAr = "فضل عظيم: من صلى عليّ صلاة صلى الله عليه بها عشراً",
            titleEn = "Blessings upon the Prophet",
            textEn = "O Allah, send peace and blessings upon our Prophet Muhammad and his family.",
            sourceEn = "Whoever sends blessings upon me once, Allah sends ten upon him."
        ),
        HourlyItem(
            titleAr = "📖 آية كريمة",
            textAr = "﴿فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ\u00A0﴿١٥٢﴾﴾",
            sourceAr = "سورة البقرة • الآية ١٥٢",
            titleEn = "Noble Verse",
            textEn = "So remember Me; I will remember you. And be grateful to Me and do not deny Me.",
            sourceEn = "Surah Al-Baqarah: 152"
        ),
        HourlyItem(
            titleAr = "🤲 استغفار وتوبة",
            textAr = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ الَّذِي لَا إِلَهَ إِلَّا هُوَ الْحَيَّ الْقَيُّومَ وَأَتُوبُ إِلَيْهِ",
            sourceAr = "غفرت ذنوبه وإن كان فرّ من الزحف",
            titleEn = "Seeking Forgiveness",
            textEn = "I seek forgiveness from Allah the Almighty, there is no deity except Him, the Ever-Living, the Sustainer, and I repent to Him.",
            sourceEn = "Prophetic Tradition"
        ),
        HourlyItem(
            titleAr = "📖 آية كريمة",
            textAr = "﴿رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ\u00A0﴿٢٠١﴾﴾",
            sourceAr = "سورة البقرة • الآية ٢٠١",
            titleEn = "Comprehensive Quranic Dua",
            textEn = "Our Lord, give us in this world that which is good and in the Hereafter that which is good and protect us from the punishment of the Fire.",
            sourceEn = "Surah Al-Baqarah: 201"
        ),
        HourlyItem(
            titleAr = "🤲 كنز من كنوز الجنة",
            textAr = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ",
            sourceAr = "كنز من تحت العرش",
            titleEn = "Treasure of Paradise",
            textEn = "There is no power and no strength except with Allah, the Most High, the Almighty.",
            sourceEn = "Sahih Muslim"
        ),
        HourlyItem(
            titleAr = "📖 آية الشفاء والفرج",
            textAr = "﴿وَإِن يَمْسَسْكَ اللَّهُ بِضُرٍّ فَلَا كَاشِفَ لَهُ إِلَّا هُوَ ۖ وَإِن يَمْسَسْكَ بِخَيْرٍ فَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ\u00A0﴿١٧﴾﴾",
            sourceAr = "سورة الأنعام • الآية ١٧",
            titleEn = "Noble Verse",
            textEn = "And if Allah should touch you with adversity, there is no remover of it except Him. And if He touches you with good - then He is over all things competent.",
            sourceEn = "Surah Al-An'am: 17"
        ),
        HourlyItem(
            titleAr = "🤲 تسبيح وتهليل",
            textAr = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            sourceAr = "كلمتان خفيفتان على اللسان ثقيلتان في الميزان",
            titleEn = "Glorification",
            textEn = "Glory be to Allah and His praise, Glory be to Allah the Supreme.",
            sourceEn = "Two words beloved to the Most Merciful"
        ),
        HourlyItem(
            titleAr = "📖 آية التوكل واليقين",
            textAr = "﴿وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ ۚ إِنَّ اللَّهَ بَالِغُ أَمْرِهِ\u00A0﴿٣﴾﴾",
            sourceAr = "سورة الطلاق • الآية ٣",
            titleEn = "Noble Verse",
            textEn = "And whoever relies upon Allah - then He is sufficient for him. Indeed, Allah will accomplish His purpose.",
            sourceEn = "Surah At-Talaq: 3"
        ),
        HourlyItem(
            titleAr = "🤲 دعاء تفريج الهم",
            textAr = "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
            sourceAr = "دعاء ذي النون - لم يدع بها مسلم إلا استجيب له",
            titleEn = "Dua of Prophet Yunus",
            textEn = "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.",
            sourceEn = "Surah Al-Anbiya: 87"
        ),
        HourlyItem(
            titleAr = "📖 آية التيسير والفرج",
            textAr = "﴿فَإِنَّ مَعَ الْعُسْرِ يُسْرًا • إِنَّ مَعَ الْعُسْرِ يُسْرًا﴾",
            sourceAr = "سورة الشرح • الآيتان ٥-٦",
            titleEn = "Ease with Hardship",
            textEn = "For indeed, with hardship [will be] ease. Indeed, with hardship [will be] ease.",
            sourceEn = "Surah Ash-Sharh: 5-6"
        ),
        HourlyItem(
            titleAr = "🤲 سيد الاستغفار",
            textAr = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ لَكَ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            sourceAr = "صحيح البخاري - من قالها موقناً بها دخل الجنة",
            titleEn = "The Master Supplication for Forgiveness",
            textEn = "O Allah, You are my Lord, there is no deity except You. You created me and I am Your servant...",
            sourceEn = "Sahih Al-Bukhari"
        ),
        HourlyItem(
            titleAr = "📖 آية الاستغفار والرحمة",
            textAr = "﴿وَمَن يَعْمَلْ سُوءًا أَوْ يَظْلِمْ نَفْسَهُ ثُمَّ يَسْتَغْفِرِ اللَّهَ يَجِدِ اللَّهَ غَفُورًا رَّحِيمًا﴾",
            sourceAr = "سورة النساء • الآية ١١٠",
            titleEn = "Forgiveness and Mercy",
            textEn = "And whoever does a wrong or wrongs himself but then seeks forgiveness of Allah will find Allah Forgiving and Merciful.",
            sourceEn = "Surah An-Nisa: 110"
        ),
        HourlyItem(
            titleAr = "🤲 الباقيات الصالحات",
            textAr = "سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلَا إِلَهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ",
            sourceAr = "صحيح مسلم - أحب الكلام إلى الله تعالى",
            titleEn = "The Enduring Good Deeds",
            textEn = "Glory be to Allah, Praise be to Allah, There is no god but Allah, and Allah is the Greatest.",
            sourceEn = "Sahih Muslim"
        ),
        HourlyItem(
            titleAr = "📖 آية التقوى والمخرج",
            textAr = "﴿وَمَن يَتَّقِ اللَّهَ يَجْعَل لَّهُ مَخْرَجًا • وَيَرْزُقْهُ مِنْ حَيْثُ لَا يَحْتَسِبُ﴾",
            sourceAr = "سورة الطلاق • الآيتان ٢-٣",
            titleEn = "Way Out and Sustenance",
            textEn = "And whoever fears Allah - He will make for him a way out and will provide for him from where he does not expect.",
            sourceEn = "Surah At-Talaq: 2-3"
        ),
        HourlyItem(
            titleAr = "🤲 دعاء الرضا والعافية",
            textAr = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ ﷺ نَبِيًّا وَرَسُولًا",
            sourceAr = "رواه أبو داود والترمذي - كان حقاً على الله أن يرضيه يوم القيامة",
            titleEn = "Pleasure with Faith",
            textEn = "I am pleased with Allah as my Lord, with Islam as my religion, and with Muhammad ﷺ as my Prophet.",
            sourceEn = "Sunan Abi Dawud"
        ),
        HourlyItem(
            titleAr = "📖 آية الإحسان",
            textAr = "﴿هَلْ جَزَاءُ الْإِحْسَانِ إِلَّا الْإِحْسَانُ﴾",
            sourceAr = "سورة الرحمن • الآية ٦٠",
            titleEn = "Reward for Goodness",
            textEn = "Is the reward for good [anything] but good?",
            sourceEn = "Surah Ar-Rahman: 60"
        ),
        HourlyItem(
            titleAr = "🤲 دعاء تثبيت القلوب",
            textAr = "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ، اللَّهُمَّ صَرِّفْ قُلُوبَنَا عَلَى طَاعَتِكَ",
            sourceAr = "سنن الترمذي وصحيح مسلم - كان أكثر دعاء النبي ﷺ",
            titleEn = "Steadfastness of Heart",
            textEn = "O Turner of the hearts, keep my heart firm upon Your religion.",
            sourceEn = "Sunan At-Tirmidhi"
        ),
        HourlyItem(
            titleAr = "📖 آية القرب والإجابة",
            textAr = "﴿أَمَّن يُجِيبُ الْمُضْطَرَّ إِذَا دَعَاهُ وَيَكْشِفُ السُّوءَ﴾",
            sourceAr = "سورة النمل • الآية ٦٢",
            titleEn = "Relief of the Distressed",
            textEn = "Is He [not best] who responds to the desperate one when he calls upon Him and relieves evil?",
            sourceEn = "Surah An-Naml: 62"
        ),
        HourlyItem(
            titleAr = "🤲 دعاء الكفاية والوقاية",
            textAr = "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ ۖ عَلَيْهِ تَوَكَّلْتُ ۖ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
            sourceAr = "سنن أبي داود - من قالها كفاه الله ما أهمه من أمر دنياه وآخرته",
            titleEn = "Sufficiency in Allah",
            textEn = "Sufficient for me is Allah; there is no deity except Him. On Him I have relied, and He is the Lord of the Great Throne.",
            sourceEn = "Sunan Abi Dawud"
        ),
        HourlyItem(
            titleAr = "📖 آية الاستبشار",
            textAr = "﴿وَبَشِّرِ الصَّابِرِينَ • الَّذِينَ إِذَا أَصَابَتْهُم مُّصِيبَةٌ قَالُوا إِنَّا لِلَّهِ وَإِنَّا إِلَيْهِ رَاجِعُونَ﴾",
            sourceAr = "سورة البقرة • الآيتان ١٥٥-١٥٦",
            titleEn = "Glad Tidings for the Patient",
            textEn = "And give good tidings to the patient, who, when disaster strikes them, say, 'Indeed we belong to Allah, and indeed to Him we will return.'",
            sourceEn = "Surah Al-Baqarah: 155-156"
        )
    ) }

    val ITEMS: List<HourlyItem> by lazy {
        val combined = ArrayList<HourlyItem>(260)
        combined.addAll(CORE_ITEMS)
        com.example.model.PrayerInspirationsDatabase.VERSES.forEach { v ->
            combined.add(
                HourlyItem(
                    titleAr = "📖 آية وتدبر من القرآن الكريم",
                    textAr = v.verseAr,
                    sourceAr = v.surahAndAyah,
                    titleEn = "Quranic Verse & Reflection",
                    textEn = v.translationEn,
                    sourceEn = v.surahAndAyah
                )
            )
        }
        com.example.model.PrayerInspirationsDatabase.HADITHS.forEach { h ->
            combined.add(
                HourlyItem(
                    titleAr = "🕌 حديث نبوي شريف",
                    textAr = h.hadithAr,
                    sourceAr = h.narratorAr,
                    titleEn = "Prophetic Hadith",
                    textEn = h.textEn,
                    sourceEn = h.narratorAr
                )
            )
        }
        com.example.model.PrayerInspirationsDatabase.SPIRITUAL_WISDOMS.forEach { w ->
            combined.add(
                HourlyItem(
                    titleAr = "✨ عبارة ودعاء للمشاركة",
                    textAr = w.textAr,
                    sourceAr = w.authorOrSourceAr,
                    titleEn = "Spiritual Quote & Dua",
                    textEn = w.textEn,
                    sourceEn = w.authorOrSourceAr
                )
            )
        }
        combined
    }

    fun getRandomItem(
        date: java.time.LocalDate = java.time.LocalDate.now(),
        time: java.time.LocalTime = java.time.LocalTime.now()
    ): HourlyItem {
        val appropriate = ITEMS.filter { item ->
            com.example.service.NotificationContextFilter.isTextAppropriateForDateTime(
                title = "${item.titleAr} ${item.titleEn}",
                text = "${item.textAr} ${item.textEn}",
                source = "${item.sourceAr} ${item.sourceEn}",
                date = date,
                time = time
            )
        }
        if (appropriate.isNotEmpty()) return appropriate.random()
        val safeCore = CORE_ITEMS.filter { item ->
            com.example.service.NotificationContextFilter.isTextAppropriateForDateTime(
                title = item.titleAr,
                text = item.textAr,
                source = item.sourceAr,
                date = date,
                time = time
            )
        }
        return safeCore.randomOrNull() ?: CORE_ITEMS.first()
    }
}
