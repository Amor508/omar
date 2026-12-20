package com.example.data

enum class HolyContentType(
    val titleAr: String,
    val titleEn: String,
    val badgeIcon: String,
    val prefixAr: String,
    val defaultThemeTag: String
) {
    QURAN_AYAH(
        titleAr = "آية قرآنية كريمة",
        titleEn = "Noble Quran Verse",
        badgeIcon = "📖",
        prefixAr = "قال الله تعالى في محكم التنزيل:",
        defaultThemeTag = "EMERALD"
    ),
    PROPHETIC_HADITH(
        titleAr = "حديث نبوي شريف",
        titleEn = "Prophetic Hadith",
        badgeIcon = "📜",
        prefixAr = "قال رسول الله ﷺ:",
        defaultThemeTag = "SAPPHIRE"
    )
}

data class SpiritualQuoteCard(
    val id: Int,
    val type: HolyContentType,
    val titleAr: String,
    val titleEn: String,
    val quoteAr: String,          // العبارة القصيرة المؤثرة
    val quoteEn: String,
    val holyTextAr: String,       // الآية القرآنية أو نص الحديث الشريف
    val referenceAr: String,      // المرجع والسورة أو الراوي والمخرج
    val categoryAr: String,       // تصنيف الموضوع
    val iconEmoji: String = "✨"
) {
    val isAyah: Boolean get() = type == HolyContentType.QURAN_AYAH
    val isHadith: Boolean get() = type == HolyContentType.PROPHETIC_HADITH

    /**
     * Formats the card's full text for image rendering or text sharing.
     */
    fun toFormattedCardText(): String {
        return buildString {
            if (isAyah) {
                append("﴿ قال الله تعالى ﴾\n\n")
                append("$holyTextAr\n\n")
                append("💡 تأمل قرآني:\n« $quoteAr »\n\n")
                append("📖 $referenceAr\n")
            } else {
                append("« قال رسول الله ﷺ »\n\n")
                append("$holyTextAr\n\n")
                append("🌟 هدي وتوجيه نبوي:\n« $quoteAr »\n\n")
                append("📜 $referenceAr\n")
            }
        }
    }
}

object SpiritualQuotesDatabase {

    private val CORE_QUOTE_CARDS: List<SpiritualQuoteCard> by lazy { listOf(
        // === 1. AYAH: كفاية المتوكلين (بالرسم العثماني) ===
        SpiritualQuoteCard(
            id = 1,
            type = HolyContentType.QURAN_AYAH,
            titleAr = "كفاية المتوكلين",
            titleEn = "Sufficiency of Trust",
            quoteAr = "إذا ضاقت بك السبل وأظلمت الدروب، فثق أن تدبير الله أعظم وأرحم من كل تدابيرك.",
            quoteEn = "When paths narrow, trust that Allah's plan is greater and more merciful than all your worries.",
            holyTextAr = "﴿ أَلَيْسَ ٱللَّهُ بِكَافٍ عَبْدَهُۥ ۖ وَيُخَوِّفُونَكَ بِٱلَّذِينَ مِن دُونِهِۦ ۚ ﴿٣٦﴾ ﴾",
            referenceAr = "سورة الزمر • الآية ٣٦",
            categoryAr = "توكل ويقين",
            iconEmoji = "🤲"
        ),

        // === 2. AYAH: بشارة بعد كل عسر (بالرسم العثماني) ===
        SpiritualQuoteCard(
            id = 2,
            type = HolyContentType.QURAN_AYAH,
            titleAr = "بشارة بعد كل عسر",
            titleEn = "Relief After Hardship",
            quoteAr = "لا تيأس مهما تعاظمت عليك الشدائد؛ فلن يغلب عسرٌ واحدٌ يُسرين من خزائن الرحمن.",
            quoteEn = "Never lose hope; for indeed with every hardship comes double the ease.",
            holyTextAr = "﴿ فَإِنَّ مَعَ ٱلْعُسْرِ يُسْرًا ﴿٥﴾ إِنَّ مَعَ ٱلْعُسْرِ يُسْرًا ﴿٦﴾ ﴾",
            referenceAr = "سورة الشرح • الآيتان ٥-٦",
            categoryAr = "بشارة وفرج",
            iconEmoji = "🌅"
        ),

        // === 3. AYAH: عوض الله العظيم (بالرسم العثماني) ===
        SpiritualQuoteCard(
            id = 3,
            type = HolyContentType.QURAN_AYAH,
            titleAr = "عوض الله العظيم",
            titleEn = "Divine Compensation",
            quoteAr = "اطمئن واملأ قلبك بالرضا؛ فما أخر الله عنك أمراً إلا ليأتيك بما هو خيرٌ وأبهج لخاطرك.",
            quoteEn = "Be at peace; what Allah delays is only to bestow upon you what will delight your heart.",
            holyTextAr = "﴿ وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ ﴿٥﴾ ﴾",
            referenceAr = "سورة الضحى • الآية ٥",
            categoryAr = "رضا وسرور",
            iconEmoji = "🌸"
        ),

        // === 4. AYAH: قرب الإجابة واللطف (بالرسم العثماني) ===
        SpiritualQuoteCard(
            id = 4,
            type = HolyContentType.QURAN_AYAH,
            titleAr = "قرب الإجابة واللطف",
            titleEn = "Nearness in Supplication",
            quoteAr = "بينك وبين زوال همك دعوة صادقة ترتفع في جوف الليل لربٍ سميعٍ قريبٍ لا يرد سائلاً.",
            quoteEn = "Between you and relief is a sincere prayer raised in humility to an Ever-Near Lord.",
            holyTextAr = "﴿ وَإِذَا سَأَلَكَ عِبَادِى عَنِّى فَإِنِّى قَرِيبٌ ۖ أُجِيبُ دَعْوَةَ ٱلدَّاعِ إِذَا دَعَانِ ۖ ﴿١٨٦﴾ ﴾",
            referenceAr = "سورة البقرة • الآية ١٨٦",
            categoryAr = "إجابة الدعاء",
            iconEmoji = "🌌"
        ),

        // === 5. AYAH: سكينة القلوب بذكر الله (بالرسم العثماني) ===
        SpiritualQuoteCard(
            id = 5,
            type = HolyContentType.QURAN_AYAH,
            titleAr = "سكينة القلوب بذكر الله",
            titleEn = "Tranquility in Dhikr",
            quoteAr = "لا سكينة للأرواح التائهة ولا راحة للقلوب المضطربة إلا في رياض ذكر الله العظيم.",
            quoteEn = "True peace and serenity can only be found in the remembrance of Allah.",
            holyTextAr = "﴿ ٱلَّذِينَ ءَامَنُوا۟ وَتَطْمَئِنُّ قُلُوبُهُم بِذِكْرِ ٱللَّهِ ۗ أَلَا بِذِكْرِ ٱللَّهِ تَطْمَئِنُّ ٱلْقُلُوبُ ﴿٢٨﴾ ﴾",
            referenceAr = "سورة الرعد • الآية ٢٨",
            categoryAr = "سكينة وطمأنينة",
            iconEmoji = "🌿"
        ),

        // === 6. AYAH: جزاء الصابرين بلا حساب (بالرسم العثماني) ===
        SpiritualQuoteCard(
            id = 6,
            type = HolyContentType.QURAN_AYAH,
            titleAr = "جزاء الصابرين بلا حساب",
            titleEn = "Reward for Patience",
            quoteAr = "ألمك اليوم وصبرك واحتسابك هو ذخرك العظيم غداً حين توفى أجرك بغير حساب.",
            quoteEn = "Your patient endurance today is your exalted treasure tomorrow when rewards are bestowed without measure.",
            holyTextAr = "﴿ إِنَّمَا يُوَفَّى ٱلصَّـٰبِرُونَ أَجْرَهُم بِغَيْرِ حِسَابٍۢ ﴿١٠﴾ ﴾",
            referenceAr = "سورة الزمر • الآية ١٠",
            categoryAr = "صبر ورجاء",
            iconEmoji = "💎"
        ),

        // === 7. HADITH: مفاتيح الفرج بالاستغفار ===
        SpiritualQuoteCard(
            id = 7,
            type = HolyContentType.PROPHETIC_HADITH,
            titleAr = "مفاتيح الفرج بالاستغفار",
            titleEn = "Keys of Forgiveness & Relief",
            quoteAr = "الاستغفار يزيل الهموم، ويفرج الكروب، ويفتح لك من أبواب الرزق والتوفيق ما لم تحتسب.",
            quoteEn = "Constant repentance dispels worries, unlocks blessings, and provides from avenues unimagined.",
            holyTextAr = "« عَنِ ابْنِ عَبَّاسٍ رَضِيَ اللَّهُ عَنْهُمَا قَالَ: قَالَ رَسُولُ اللَّهِ ﷺ: مَنْ لَزِمَ الِاسْتِغْفَارَ جَعَلَ اللَّهُ لَهُ مِنْ كُلِّ ضِيقٍ مَخْرَجًا، وَمِنْ كُلِّ هَمٍّ فَرَجًا، وَرَزَقَهُ مِنْ حَيْثُ لَا يَحْتَسِبُ »",
            referenceAr = "سنن أبي داود • حديث صحيح",
            categoryAr = "استغفار ورزق",
            iconEmoji = "🌧️"
        ),

        // === 8. AYAH: سعة رحمة الغفور الرحيم (بالرسم العثماني) ===
        SpiritualQuoteCard(
            id = 8,
            type = HolyContentType.QURAN_AYAH,
            titleAr = "سعة رحمة الغفور الرحيم",
            titleEn = "Vast Divine Mercy",
            quoteAr = "لا تقنط من ذنبٍ أثقل كاهلك؛ فإن رحمة ربك وسعت كل شيء، وبابه مفتوحٌ للتائبين دائماً.",
            quoteEn = "Never despair of your sins; Allah's boundless mercy embraces all who sincerely turn back to Him.",
            holyTextAr = "﴿ قُلْ يَـٰعِبَادِىَ ٱلَّذِينَ أَسْرَفُوا۟ عَلَىٰٓ أَنفُسِهِمْ لَا تَقْنَطُوا۟ مِن رَّحْمَةِ ٱللَّهِ ۚ إِنَّ ٱللَّهَ يَغْفِرُ ٱلذُّنُوبَ جَمِيعًا ۚ ﴿٥٣﴾ ﴾",
            referenceAr = "سورة الزمر • الآية ٥٣",
            categoryAr = "مغفرة ورحمة",
            iconEmoji = "🕊️"
        ),

        // === 9. HADITH: كنز من كنوز الجنة ===
        SpiritualQuoteCard(
            id = 9,
            type = HolyContentType.PROPHETIC_HADITH,
            titleAr = "كنز من كنوز الجنة",
            titleEn = "Treasure of Paradise",
            quoteAr = "تبرأ من حولك وقوتك واعتصم بحول القوي العزيز، فبها تنال العون والفتح والسكينة.",
            quoteEn = "Renounce reliance on personal strength and rely wholly on the Almighty's invincible power.",
            holyTextAr = "« عَنْ أَبِي مُوسَى الأَشْعَرِيِّ رَضِيَ اللَّهُ عَنْهُ، أَنَّ رَسُولَ اللَّهِ ﷺ قَالَ لَهُ: أَلَا أَدُلُّكَ عَلَى كَلِمَةٍ هِيَ كَنْزٌ مِنْ كُنُوزِ الْجَنَّةِ؟ قُلْتُ: بَلَى يَا رَسُولَ اللَّهِ، قَالَ: لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ »",
            referenceAr = "صحيح البخاري ومسلم • متفق عليه",
            categoryAr = "تسليم وتفويض",
            iconEmoji = "👑"
        ),

        // === 10. HADITH: أثقل ما في الميزان ===
        SpiritualQuoteCard(
            id = 10,
            type = HolyContentType.PROPHETIC_HADITH,
            titleAr = "أثقل ما في الميزان",
            titleEn = "Heaviest on the Scales",
            quoteAr = "كلمتك الطيبة وسلامة صدرك وحسن خلقك هي أثقل ما تضعه في ميزانك يوم القيامة.",
            quoteEn = "Gentle words, a pure heart, and noble character outweigh all else on the Day of Judgment.",
            holyTextAr = "« عَنْ أَبِي الدَّرْدَاءِ رَضِيَ اللَّهُ عَنْهُ، أَنَّ النَّبِيَّ ﷺ قَالَ: مَا مِنْ شَيْءٍ أَثْقَلُ فِي مِيزَانِ الْمُؤْمِنِ يَوْمَ الْقِيَامَةِ مِنْ حُسْنِ الْخُلُقِ »",
            referenceAr = "جامع الترمذي • حديث صحيح",
            categoryAr = "أخلاق وفضائل",
            iconEmoji = "🌟"
        ),

        // === 11. HADITH: أمر المؤمن كله خير ===
        SpiritualQuoteCard(
            id = 11,
            type = HolyContentType.PROPHETIC_HADITH,
            titleAr = "أمر المؤمن كله خير",
            titleEn = "All is Good for Believers",
            quoteAr = "المؤمن رابحٌ في كل حال؛ إن شكر في السرّاء نال، وإن صبر في الضرّاء أُجِر وارتقى.",
            quoteEn = "Every circumstance brings blessings: gratitude in ease, patience in trial.",
            holyTextAr = "« عَنْ صُهَيْبٍ رَضِيَ اللَّهُ عَنْهُ قَالَ: قَالَ رَسُولُ اللَّهِ ﷺ: عَجَبًا لِأَمْرِ الْمُؤْمِنِ، إِنَّ أَمْرَهُ كُلَّهُ خَيْرٌ، وَلَيْسَ ذَاكَ لِأَحَدٍ إِلَّا لِلْمُؤْمِنِ؛ إِنْ أَصَابَتْهُ سَرَّاءُ شَكَرَ فَكَانَ خَيْرًا لَهُ، وَإِنْ أَصَابَتْهُ ضَرَّاءُ صَبَرَ فَكَانَ خَيْرًا لَهُ »",
            referenceAr = "صحيح مسلم • حديث 2999",
            categoryAr = "يقين ورضا",
            iconEmoji = "☀️"
        ),

        // === 12. AYAH: بركة القرآن ونوره (بالرسم العثماني) ===
        SpiritualQuoteCard(
            id = 12,
            type = HolyContentType.QURAN_AYAH,
            titleAr = "بركة القرآن ونوره",
            titleEn = "Light of the Quran",
            quoteAr = "كلما زاحمت يومك بالقرآن تلاوةً وتدبراً، زاحمتك البركات ونزلت عليك السكينة والهداية.",
            quoteEn = "Fill your hours with the Quran, and your life shall overflow with divine light and clarity.",
            holyTextAr = "﴿ إِنَّ هَـٰذَا ٱلْقُرْءَانَ يَهْدِى لِلَّتِى هِىَ أَقْوَمُ وَيُبَشِّرُ ٱلْمُؤْمِنِينَ ٱلَّذِينَ يَعْمَلُونَ ٱلصَّـٰلِحَـٰتِ أَنَّ لَهُمْ أَجْرًۭا كَبِيرًۭا ﴿٩﴾ ﴾",
            referenceAr = "سورة الإسراء • الآية ٩",
            categoryAr = "نور القرآن",
            iconEmoji = "📖"
        ),

        // === 13. HADITH: دعاء يونس لكشف الكرب ===
        SpiritualQuoteCard(
            id = 13,
            type = HolyContentType.PROPHETIC_HADITH,
            titleAr = "دعاء يونس لكشف الكرب",
            titleEn = "Dua of Yunus for Relief",
            quoteAr = "دعوة عظيمة في ظلمات الحوت، ما دعا بها مكروب أو مهموم إلا فرج الله عنه بلطفه.",
            quoteEn = "A sacred supplication from the whale; no distressed believer recites it except that relief descends.",
            holyTextAr = "« عَنْ سَعْدِ بْنِ أَبِي وَقَّاصٍ رَضِيَ اللَّهُ عَنْهُ قَالَ: قَالَ رَسُولُ اللَّهِ ﷺ: دَعْوَةُ ذِي النُّونِ إِذْ دَعَا وَهُوَ فِي بَطْنِ الحُوتِ: لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ، فَإِنَّهُ لَمْ يَدْعُ بِهَا رَجُلٌ مُسْلِمٌ فِي شَيْءٍ قَطُّ إِلَّا اسْتَجَابَ اللَّهُ لَهُ »",
            referenceAr = "جامع الترمذي • حديث صحيح",
            categoryAr = "تفريج الكروب",
            iconEmoji = "🌊"
        ),

        // === 14. AYAH: كفاية من توكل على الله (بالرسم العثماني) ===
        SpiritualQuoteCard(
            id = 14,
            type = HolyContentType.QURAN_AYAH,
            titleAr = "كفاية من توكل على الله",
            titleEn = "Sufficiency of the Reliant",
            quoteAr = "سلّم أمرك لرب السماء والأرض، فمن جعل الله حسبه كفاه ما أهمه في دنياه وآخرته.",
            quoteEn = "Entrust all affairs to Allah; whoever places complete trust in Him, He is sufficient.",
            holyTextAr = "﴿ وَمَن يَتَوَكَّلْ عَلَى ٱللَّهِ فَهُوَ حَسْبُهُۥٓ ۚ إِنَّ ٱللَّهَ بَـٰلِغُ أَمْرِهِۦ ۚ ﴿٣﴾ ﴾",
            referenceAr = "سورة الطلاق • الآية ٣",
            categoryAr = "توكل ويقين",
            iconEmoji = "🛡️"
        ),

        // === 15. HADITH: بركات الصلاة على النبي ﷺ ===
        SpiritualQuoteCard(
            id = 15,
            type = HolyContentType.PROPHETIC_HADITH,
            titleAr = "بركات الصلاة على النبي ﷺ",
            titleEn = "Blessings of Salawat",
            quoteAr = "أكثر من الصلاة على حبيبك المصطفى ﷺ؛ فبها تكفى كل همومك، وتغفر كل ذنوبك.",
            quoteEn = "Abound in blessings upon the Prophet ﷺ; through it, all your worries are relieved.",
            holyTextAr = "« عَنْ أُبَيِّ بْنِ كَعْبٍ رَضِيَ اللَّهُ عَنْهُ: قُلْتُ: يَا رَسُولَ اللَّهِ إِنِّي أُكْثِرُ الصَّلَاةَ عَلَيْكَ فَكَمْ أَجْعَلُ لَكَ مِنْ صَلَاتِي؟ فَقَالَ ﷺ: إِذًا تُكْفَى هَمَّكَ، وَيُغْفَرُ لَكَ ذَنْبُكَ »",
            referenceAr = "سنن الترمذي • حديث حسن",
            categoryAr = "الصلاة على النبي",
            iconEmoji = "🕌"
        ),

        // === 16. HADITH: مجالس الذكر والسكينة ===
        SpiritualQuoteCard(
            id = 16,
            type = HolyContentType.PROPHETIC_HADITH,
            titleAr = "تنزّل السكينة في مجالس الذكر",
            titleEn = "Peace in Gatherings of Dhikr",
            quoteAr = "ما اجتمع قومٌ على ذكر الله وتدارس دينه إلا نالتهم رحمةٌ خاصة وحفتهم ملائكة الرحمن بالسكينة.",
            quoteEn = "Gatherings where Allah is remembered are enveloped in mercy and visited by tranquil angels.",
            holyTextAr = "« عَنْ أَبِي هُرَيْرَةَ وَأَبِي سَعِيدٍ الخُدْرِيِّ رَضِيَ اللَّهُ عَنْهُمَا: أَنَّ رَسُولَ اللَّهِ ﷺ قَالَ: لَا يَقْعُدُ قَوْمٌ يَذْكُرُونَ اللَّهَ عَزَّ وَجَلَّ إِلَّا حَفَّتْهُمُ الْمَلَائِكَةُ، وَغَشِيَتْهُمُ الرَّحْمَةُ، وَنَزَلَتْ عَلَيْهِمُ السَّكِينَةُ »",
            referenceAr = "صحيح مسلم • حديث 2700",
            categoryAr = "مجالس الذكر",
            iconEmoji = "✨"
        ),

        // === 17. HADITH: حفظ الله للعبد في رخائه وشدته ===
        SpiritualQuoteCard(
            id = 17,
            type = HolyContentType.PROPHETIC_HADITH,
            titleAr = "حفظ الله ورعايته للمؤمن",
            titleEn = "Allah's Protection & Care",
            quoteAr = "من راقب الله في رخائه وحفظ حدوده، كان الله معه في شدته وحماه من كل مكروه.",
            quoteEn = "Whoever remembers Allah in times of ease, Allah will be with them in times of adversity.",
            holyTextAr = "« عَنِ ابْنِ عَبَّاسٍ رَضِيَ اللَّهُ عَنْهُمَا قَالَ: كُنْتُ خَلْفَ النَّبِيِّ ﷺ يَوْمًا فَقَالَ: يَا غُلَامُ إِنِّي أُعَلِّمُكَ كَلِمَاتٍ: احْفَظِ اللَّهَ يَحْفَظْكَ، احْفَظِ اللَّهَ تَجِدْهُ تُجَاهَكَ، إِذَا سَأَلْتَ فَاسْأَلِ اللَّهَ، وَإِذَا اسْتَعَنْتَ فَاسْتَعِنْ بِاللَّهِ »",
            referenceAr = "جامع الترمذي • حديث حسن صحيح",
            categoryAr = "حفظ ورعاية",
            iconEmoji = "🛡️"
        ),

        // === 18. AYAH: قرب الله ولطفه بخلقه (بالرسم العثماني) ===
        SpiritualQuoteCard(
            id = 18,
            type = HolyContentType.QURAN_AYAH,
            titleAr = "قرب الله ولطفه بالعباد",
            titleEn = "Allah's Closeness to Hearts",
            quoteAr = "لست وحدك أبداً؛ فالله أرحم بك وأقرب إليك من نفسك، يسمع نجواك ويعلم كل ما في صدرك.",
            quoteEn = "You are never alone; Allah is closer to you than your jugular vein, ever aware of your silent prayers.",
            holyTextAr = "﴿ وَلَقَدْ خَلَقْنَا ٱلْإِنسَـٰنَ وَنَعْلَمُ مَا تُوَسْوِسُ بِهِۦ نَفْسُهُۥ ۖ وَنَحْنُ أَقْرَبُ إِلَيْهِ مِنْ حَبْلِ ٱلْوَرِيدِ ﴿١٦﴾ ﴾",
            referenceAr = "سورة ق • الآية ١٦",
            categoryAr = "أمان وسكينة",
            iconEmoji = "🕊️"
        )
    ) }

    val QUOTE_CARDS: List<SpiritualQuoteCard> by lazy {
        val list = ArrayList<SpiritualQuoteCard>(230)
        list.addAll(CORE_QUOTE_CARDS)
        var nextId = 19

        val ayahQuotes = listOf(
            "تأمل في كلام ربك؛ ففيه نور القلوب، وشفاء الصدور، وانشراح الروح.",
            "آيةٌ كريمة تملأ القلب يقيناً وطمأنينة بأن تدبير الله كله خير.",
            "اجعل هذه الآية الكريمة شعار يومك وشاركها ليكتب الله لك أجر من قرأها وتدبرها.",
            "القرآن العظيم ربيع القلوب وجلاء الأحزان؛ تدبر معاني هذه الآية المباركة.",
            "رسالة ربانية تبعث في النفس السكينة والرضا والأمل في رحمة الله الواسعة."
        )
        val ayahCategories = listOf("تدبر القرآن", "طمأنينة وسكينة", "رجاء ويقين", "إجابة الدعاء", "تزكية القلوب")
        val ayahEmojis = listOf("📖", "✨", "🌿", "🕌", "🤲")

        com.example.model.PrayerInspirationsDatabase.VERSES.forEachIndexed { idx, v ->
            val wisdomMatch = com.example.model.PrayerInspirationsDatabase.SPIRITUAL_WISDOMS.getOrNull(idx % com.example.model.PrayerInspirationsDatabase.SPIRITUAL_WISDOMS.size)
            list.add(
                SpiritualQuoteCard(
                    id = nextId++,
                    type = HolyContentType.QURAN_AYAH,
                    titleAr = "تدبر قرآني • ${v.surahAndAyah}",
                    titleEn = "Quranic Reflection • ${v.surahAndAyah}",
                    quoteAr = wisdomMatch?.textAr ?: ayahQuotes[idx % ayahQuotes.size],
                    quoteEn = v.translationEn,
                    holyTextAr = v.verseAr,
                    referenceAr = v.surahAndAyah,
                    categoryAr = ayahCategories[idx % ayahCategories.size],
                    iconEmoji = ayahEmojis[idx % ayahEmojis.size]
                )
            )
        }

        val hadithQuotes = listOf(
            "من جوامع كلم المصطفى ﷺ وهَدْيه المنير؛ شارك الحديث النبوي لتنال أجر التبليغ.",
            "قال ﷺ: «بلّغوا عني ولو آية»؛ انشر السنة النبوية الشريفة بين أحبابك.",
            "توجيه نبوي عظيم يفتح لك أبواب الخير والبركة في الدنيا والآخرة.",
            "قبسٌ من نور النبوة يهدي القلوب إلى أحب الأعمال إلى الله تعالى.",
            "درة نبوية شريفة تملأ ميزان الحسنات وتشرح الصدر بنور الإيمان."
        )
        val hadithCategories = listOf("هدي النبوة", "فضائل الأعمال", "الأخلاق والبر", "الذكر والدعاء", "الصلاة والعبادة")
        val hadithEmojis = listOf("📜", "🕌", "🌟", "🕊️", "💎")

        com.example.model.PrayerInspirationsDatabase.HADITHS.forEachIndexed { idx, h ->
            list.add(
                SpiritualQuoteCard(
                    id = nextId++,
                    type = HolyContentType.PROPHETIC_HADITH,
                    titleAr = "من هدي النبوة ﷺ (${idx + 1})",
                    titleEn = "Prophetic Guidance (${idx + 1})",
                    quoteAr = hadithQuotes[idx % hadithQuotes.size],
                    quoteEn = h.textEn,
                    holyTextAr = h.hadithAr,
                    referenceAr = h.narratorAr,
                    categoryAr = hadithCategories[idx % hadithCategories.size],
                    iconEmoji = hadithEmojis[idx % hadithEmojis.size]
                )
            )
        }

        com.example.model.PrayerInspirationsDatabase.SPIRITUAL_WISDOMS.forEachIndexed { idx, w ->
            val pairedVerse = com.example.model.PrayerInspirationsDatabase.VERSES[idx % com.example.model.PrayerInspirationsDatabase.VERSES.size]
            list.add(
                SpiritualQuoteCard(
                    id = nextId++,
                    type = HolyContentType.QURAN_AYAH,
                    titleAr = w.authorOrSourceAr,
                    titleEn = "Spiritual Reflection & Dua",
                    quoteAr = w.textAr,
                    quoteEn = w.textEn,
                    holyTextAr = pairedVerse.verseAr,
                    referenceAr = "${w.authorOrSourceAr} • ${pairedVerse.surahAndAyah}",
                    categoryAr = "عبارات وأدعية للمشاركة",
                    iconEmoji = "🤲"
                )
            )
        }

        list
    }
}
