package com.example.data

import com.example.model.AppSettings
import com.example.model.SeasonalDecorationMode
import com.example.model.SoundType
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

enum class ActiveIslamicSeason {
    RAMADAN,
    DHUL_HIJJAH_TEN_DAYS,
    SACRED_MONTH, // Dhu al-Qi'dah (11), Dhu al-Hijjah (12), Muharram (1), Rajab (7)
    SHABAN_PREP,  // Sha'ban (8)
    NONE
}

data class SacredMonthInfo(
    val hijriMonthNumber: Int,
    val nameAr: String,
    val nameEn: String,
    val titleBadgeAr: String,
    val reasonNamedAr: String,
    val quranicVerseAr: String,
    val hadithVirtueAr: String,
    val recommendedDeedsAr: List<String>,
    val keyFastingDaysAr: String,
    val featuredSound: SoundType
)

data class RamadanDailyGem(
    val day: Int,
    val titleAr: String,
    val duaAr: String,
    val reflectionAr: String,
    val actionTipAr: String
)

data class FastingDayOpportunity(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val dateDescriptionAr: String,
    val virtueAr: String,
    val categoryBadgeAr: String,
    val isSacredMonthSpecial: Boolean
)

object SacredSeasonsDatabase {

    val hijriMonthNamesAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    val hijriMonthNamesEn = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Awwal", "Jumada al-Thani", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    fun getCurrentHijriTriple(hijriOffsetDays: Int = 0): Triple<Int, Int, Int> {
        return com.example.calculator.HijriCalendarHelper.getHijriTripleOneBased(LocalDate.now(), hijriOffsetDays)
    }

    /**
     * Resolves the active visual & spiritual season based on user settings and current Hijri date.
     */
    fun resolveActiveSeason(settings: AppSettings): ActiveIslamicSeason {
        return when (settings.seasonalDecorationMode) {
            SeasonalDecorationMode.ALWAYS_RAMADAN -> ActiveIslamicSeason.RAMADAN
            SeasonalDecorationMode.ALWAYS_DHUL_HIJJAH -> ActiveIslamicSeason.DHUL_HIJJAH_TEN_DAYS
            SeasonalDecorationMode.ALWAYS_SACRED_MONTHS -> ActiveIslamicSeason.SACRED_MONTH
            SeasonalDecorationMode.OFF -> ActiveIslamicSeason.NONE
            SeasonalDecorationMode.AUTO_HIJRI -> {
                val (_, month, day) = getCurrentHijriTriple(settings.hijriDateOffset)
                when {
                    month == 9 && settings.autoRamadanModeEnabled -> ActiveIslamicSeason.RAMADAN
                    month == 12 && day in 1..13 -> ActiveIslamicSeason.DHUL_HIJJAH_TEN_DAYS
                    month in listOf(1, 7, 11, 12) -> ActiveIslamicSeason.SACRED_MONTH
                    month == 8 && settings.autoRamadanModeEnabled -> ActiveIslamicSeason.SHABAN_PREP
                    else -> ActiveIslamicSeason.NONE
                }
            }
        }
    }

    fun isRamadanActiveOrPreviewed(settings: AppSettings): Boolean {
        val (_, month, _) = getCurrentHijriTriple(settings.hijriDateOffset)
        return (month == 9 && settings.autoRamadanModeEnabled) ||
            settings.seasonalDecorationMode == SeasonalDecorationMode.ALWAYS_RAMADAN
    }

    fun isSacredMonthNow(hijriOffsetDays: Int = 0): Boolean {
        val (_, month, _) = getCurrentHijriTriple(hijriOffsetDays)
        return month in listOf(1, 7, 11, 12)
    }

    val SACRED_MONTHS: List<SacredMonthInfo> = listOf(
        SacredMonthInfo(
            hijriMonthNumber = 11,
            nameAr = "ذو القعدة",
            nameEn = "Dhu al-Qi'dah",
            titleBadgeAr = "أول الأشهر الحرم المتتالية (١١ هـ)",
            reasonNamedAr = "سُمّي بذي القعدة لقعود العرب فيه عن القتال والترحال تعظيماً لحرمته واستعداداً لموسم الحج.",
            quranicVerseAr = "﴿إِنَّ عِدَّةَ الشُّهُورِ عِندَ اللَّهِ اثْنَا عَشَرَ شَهْرًا فِي كِتَابِ اللَّهِ يَوْمَ خَلَقَ السَّمَاوَاتِ وَالْأَرْضَ مِنْهَا أَرْبَعَةٌ حُرُمٌ ۚ ذَٰلِكَ الدِّينُ الْقَيِّمُ ۚ فَلَا تَظْلِمُوا فِيهِنَّ أَنفُسَكُمْ﴾ [التوبة: ٣٦]",
            hadithVirtueAr = "كانت عُمَرُ النبيِّ ﷺ كلُّها في ذي القعدة، وقال السلف: «إن الحسنات تضاعف في الأشهر الحرم كما يعظم فيها إثم الظلم والمعصية».",
            recommendedDeedsAr = listOf(
                "تعظيم حرمات الله واجتناب المعاصي والظلم",
                "الإكثار من صيام النوافل (الإثنين والخميس والأيام البيض ١٣-١٤-١٥)",
                "التهيؤ القلبي والروحي لاستقبال عشر ذي الحجة المباركة",
                "الإكثار من الاستغفار والصدقة وصلة الأرحام"
            ),
            keyFastingDaysAr = "الأيام البيض (١٣، ١٤، ١٥ ذو القعدة) ويومَي الإثنين والخميس",
            featuredSound = SoundType.HAJJ_TALBIYAH
        ),
        SacredMonthInfo(
            hijriMonthNumber = 12,
            nameAr = "ذو الحجة",
            nameEn = "Dhu al-Hijjah",
            titleBadgeAr = "شهر الحج والعشر المباركة ويوم عرفة (١٢ هـ)",
            reasonNamedAr = "سُمّي بذي الحجة لأن المسلمين يؤدون فيه فريضة الحج إلى بيت الله الحرام، وفيه أفضل أيام الدنيا.",
            quranicVerseAr = "﴿وَالْفَجْرِ ۝ وَلَيَالٍ عَشْرٍ﴾ • ﴿لِّيَشْهَدُوا مَنَافِعَ لَهُمْ وَيَذْكُرُوا اسْمَ اللَّهِ فِي أَيَّامٍ مَّعْلُومَاتٍ﴾ [الحج: ٢٨]",
            hadithVirtueAr = "قال رسول الله ﷺ: «ما من أيامٍ العملُ الصالحُ فيهنَّ أحبُّ إلى اللهِ من هذه الأيامِ العشرِ»، وقال في يوم عرفة: «صيامُ يومِ عرفةَ أحتسبُ على اللهِ أن يُكفِّرَ السنةَ التي قبله والسنةَ التي بعده».",
            recommendedDeedsAr = listOf(
                "صيام التسع الأول من ذي الحجة ولا سيما يوم عرفة (٩ ذو الحجة) لغير الحاج",
                "الجهر بالتكبير المطلق والمقيد: «الله أكبر الله أكبر لا إله إلا الله، الله أكبر الله أكبر ولله الحمد»",
                "ذبح الأضاحي يوم النحر وأيام التشريق تقرباً إلى الله",
                "الإكثار من التهليل والتحميد والتكبير والصدقات"
            ),
            keyFastingDaysAr = "صيام ١ إلى ٩ ذو الحجة (وأعظمها يوم عرفة ٩ ذو الحجة) • ويحرم صيام يوم العيد وأيام التشريق (١٠-١٣)",
            featuredSound = SoundType.EID_TAKBEERAT
        ),
        SacredMonthInfo(
            hijriMonthNumber = 1,
            nameAr = "مُحرَّم",
            nameEn = "Muharram",
            titleBadgeAr = "شهر الله المحرم ويوم عاشوراء (١ هـ)",
            reasonNamedAr = "أضافه النبي ﷺ إلى الله تشريفاً وسماه «شهر الله المحرم»، لتأكيد تحريم القتال والظلم فيه، وهو مفتتح العام الهجري.",
            quranicVerseAr = "﴿فَلَا تَظْلِمُوا فِيهِنَّ أَنفُسَكُمْ﴾ — قال قتادة رحمه الله: «إن الظلم في الأشهر الحرم أعظم خطيئةً ووزراً من الظلم فيما سواها».",
            hadithVirtueAr = "قال رسول الله ﷺ: «أفضلُ الصيامِ بعدَ رمضانَ شهرُ اللهِ المحرَّمُ»، وقال في يوم عاشوراء: «صيامُ يومِ عاشوراءَ أحتسبُ على اللهِ أن يُكفِّرَ السنةَ التي قبله».",
            recommendedDeedsAr = listOf(
                "صيام يوم عاشوراء (١٠ محرم) ويوم تاسوعاء (٩ محرم) أو الحادي عشر مخالفةً لأهل الكتاب",
                "الإكثار من الصيام في عموم شهر محرم لأنه أفضل الصيام بعد رمضان",
                "افتتاح العام الهجري بالتوبة النصوح ورد المظالم وصلة الرحم",
                "المواظبة على الأذكار اليومية وورد القرآن الكريم"
            ),
            keyFastingDaysAr = "تاسوعاء وعاشوراء (٩ و ١٠ محرم)، والأيام البيض (١٣، ١٤، ١٥ محرم)، والإكثار من صوم الشهر",
            featuredSound = SoundType.ALERT_VOICE_UDHKURUNI
        ),
        SacredMonthInfo(
            hijriMonthNumber = 7,
            nameAr = "رَجَب",
            nameEn = "Rajab",
            titleBadgeAr = "الشهر الحرام الفرد ومفتاح التهيؤ لرمضان (٧ هـ)",
            reasonNamedAr = "سُمّي رجباً من الترجيب أي التعظيم، ويُسمى «رجب الفرد» لأنه يأتي منفرداً في وسط العام بعيداً عن الأشهر الثلاثة المتتالية.",
            quranicVerseAr = "﴿يَسْأَلُونَكَ عَنِ الشَّهْرِ الْحَرَامِ قِتَالٍ فِيهِ ۖ قُلْ قِتَالٌ فِيهِ كَبِيرٌ﴾ [البقرة: ٢١٧]",
            hadithVirtueAr = "قال أبو بكر البلخي رحمه الله: «شهر رجب شهر الزرع، وشهر شعبان شهر سقي الزرع، وشهر رمضان شهر حصاد الزرع».",
            recommendedDeedsAr = listOf(
                "ترك المظالم والمشاحنات وتعظيم حرمات الله في هذا الشهر الحرام",
                "صيام ما تيسر من النوافل المشروعة كالإثنين والخميس والأيام البيض دون تخصيص بدعة لم تثبت",
                "بدء ترويض النفس على قيام الليل وختم القرآن استعداداً لشعبان ورمضان",
                "الإكثار من الاستغفار وسيد الاستغفار والدعاء بالثبات"
            ),
            keyFastingDaysAr = "الأيام البيض (١٣، ١٤، ١٥ رجب) ويومَي الإثنين والخميس",
            featuredSound = SoundType.ALERT_VOICE_ALA_BIDHIKRILLAH
        )
    )

    val RAMADAN_IFTAR_DUAS: List<Pair<String, String>> = listOf(
        "دعاء الإفطار النبوي الثابت" to "«ذَهَبَ الظَّمَأُ، وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الأَجْرُ إِنْ شَاءَ اللَّهُ» (رواه أبو داود)",
        "دعاء جامع عند الفطر" to "«اللَّهُمَّ إِنِّي أَسْأَلُكَ بِرَحْمَتِكَ الَّتِي وَسِعَتْ كُلَّ شَيْءٍ أَنْ تَغْفِرَ لِي» (رواه ابن ماجه)",
        "دعاء ليلة القدر والعشر الأواخر" to "«اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي» (رواه الترمذي وصححه)",
        "دعاء من أفطر عند قوم" to "«أَفْطَرَ عِنْدَكُمُ الصَّائِمُونَ، وَأَكَلَ طَعَامَكُمُ الأَبْرَارُ، وَصَلَّتْ عَلَيْكُمُ الْمَلائِكَةُ»",
        "دعاء السحور والأسحار" to "«رَبَّنَا آمَنَّا فَاغْفِرْ لَنَا وَارْحَمْنَا وَأَنتَ خَيْرُ الرَّاحِمِينَ» • ﴿وَبِالْأَسْحَارِ هُمْ يَسْتَغْفِرُونَ﴾"
    )

    val RAMADAN_30_DAYS_GEMS: List<RamadanDailyGem> = (1..30).map { day ->
        when {
            day <= 10 -> RamadanDailyGem(
                day = day,
                titleAr = "اليوم $day من رمضان • أيام الرحمة والإقبال",
                duaAr = when (day % 5) {
                    1 -> "اللهم بارك لنا في شهر رمضان، وأعنا فيه على الصيام والقيام وغض البصر وحفظ اللسان، واجعلنا من المقبولين."
                    2 -> "اللهم إني أسألك في هذا اليوم المبارك رحمةً تهدي بها قلبي، وتجمع بها شملي، وتصلح بها ديني ودنياي."
                    3 -> "اللهم اجعل القرآن العظيم ربيع قلوبنا ونور صدورنا وجلاء أحزاننا وذهاب همومنا."
                    4 -> "اللهم تقبل صيامنا وقيامنا وصالح أعمالنا، واغفر لنا ولوالدينا وللمسلمين أجمعين."
                    else -> "اللهم ارزقنا في رمضان إخلاص النية، وصدق التوبة، وحسن العبادة، والعتق من النيران."
                },
                reflectionAr = "«مَنْ صَامَ رَمَضَانَ إِيمَانًا وَاحْتِسَابًا غُفِرَ لَهُ مَا تَقَدَّمَ مِنْ ذَنْبِهِ» (متفق عليه)",
                actionTipAr = "احرص اليوم على قراءة جزء كامل (٢٠ صفحة) بعد الصلوات الخمس وتفطير صائم ولو بتمرة."
            )
            day <= 20 -> RamadanDailyGem(
                day = day,
                titleAr = "اليوم $day من رمضان • أيام المغفرة والثبات",
                duaAr = when (day % 5) {
                    1 -> "اللهم اغفر لي ذنبي كله، دقه وجله، وأوله وآخره، وعلانيته وسره، واجعلني من عبادك المخلصين."
                    2 -> "اللهم يا مقلب القلوب ثبت قلبي على دينك، ويا مصرف القلوب صرف قلبي على طاعتك."
                    3 -> "اللهم إنا نسألك موجبات رحمتك، وعزائم مغفرتك، والسلامة من كل إثم، والغنيمة من كل بر."
                    4 -> "اللهم لا تدع لنا في هذا الشهر الكريم ذنباً إلا غفرته، ولا هماً إلا فرجته، ولا دَيناً إلا قضيته."
                    else -> "اللهم أعني على ذكرك وشكرك وحسن عبادتك، وبلغني ليلة القدر وأنا في أحسن حال."
                },
                reflectionAr = "«وَلِلَّهِ عُتَقَاءُ مِنَ النَّارِ، وَذَلكَ كُلَّ لَيْلَةٍ» (رواه الترمذي)",
                actionTipAr = "جدد همتك في منتصف الشهر، وحافظ على صلاة التراويح مع الإمام حتى ينصرف ليُكتب لك قيام ليلة."
            )
            else -> RamadanDailyGem(
                day = day,
                titleAr = "اليوم $day من رمضان • العشر الأواخر وتحري ليلة القدر ${if (day % 2 == 1) "✨ (ليلة وترية)" else ""}",
                duaAr = "«اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي» • اللهم اجعلنا ممن قام ليلة القدر إيماناً واحتساباً فغفرت له ما تقدم من ذنبه.",
                reflectionAr = "كان النبي ﷺ إذا دخل العشر شد مئزره، وأحيا ليله، وأيقظ أهله. ﴿لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ﴾",
                actionTipAr = if (day % 2 == 1) {
                    "هذه ليلة وترية من العشر الأواخر! أكثر فيها من دعاء: «اللهم إنك عفو تحب العفو فاعف عني» والصدقة والقيام."
                } else {
                    "اجتهد في الدعاء والاستغفار في السحر وإخراج الصدقة الخفية وصلة الأرحام."
                }
            )
        }
    }

    val FASTING_OPPORTUNITIES: List<FastingDayOpportunity> = listOf(
        FastingDayOpportunity(
            id = "arafah",
            titleAr = "صيام يوم عرفة (٩ ذو الحجة)",
            titleEn = "Day of Arafah (9 Dhul-Hijjah)",
            dateDescriptionAr = "التاسع من شهر ذي الحجة الحرام",
            virtueAr = "قال ﷺ: «صيام يوم عرفة أحتسب على الله أن يكفر السنة التي قبله والسنة التي بعده» (رواه مسلم)",
            categoryBadgeAr = "الأشهر الحرم • ذو الحجة 🕋",
            isSacredMonthSpecial = true
        ),
        FastingDayOpportunity(
            id = "ashura_tasua",
            titleAr = "صيام تاسوعاء وعاشوراء (٩ و ١٠ محرم)",
            titleEn = "Tasua & Ashura (9 & 10 Muharram)",
            dateDescriptionAr = "التاسع والعاشر من شهر الله المحرم",
            virtueAr = "قال ﷺ: «صيام يوم عاشوراء أحتسب على الله أن يكفر السنة التي قبله» وقال: «لئن بقيت إلى قابل لأصومن التاسع»",
            categoryBadgeAr = "الأشهر الحرم • محرم 🌾",
            isSacredMonthSpecial = true
        ),
        FastingDayOpportunity(
            id = "ten_dhul_hijjah",
            titleAr = "صيام الأيام التسع الأول من ذي الحجة",
            titleEn = "First 9 Days of Dhul-Hijjah",
            dateDescriptionAr = "من ١ إلى ٩ ذو الحجة الحرام",
            virtueAr = "كان النبي ﷺ يصوم تسع ذي الحجة، والعمل الصالح فيها أحب إلى الله من الجهاد في سبيله",
            categoryBadgeAr = "الأشهر الحرم • عشر ذي الحجة 🕋",
            isSacredMonthSpecial = true
        ),
        FastingDayOpportunity(
            id = "white_days",
            titleAr = "صيام الأيام البيض (١٣ و ١٤ و ١٥ من كل شهر هجري)",
            titleEn = "The Three White Days (13, 14, 15 Hijri)",
            dateDescriptionAr = "منتصف كل شهر قمري ولا سيما في الأشهر الحرم",
            virtueAr = "أوصى بها النبي ﷺ: «صيام ثلاثة أيام من كل شهر صيام الدهر كله» (متفق عليه)",
            categoryBadgeAr = "سنة شهرية مؤكدة 🌕",
            isSacredMonthSpecial = false
        ),
        FastingDayOpportunity(
            id = "mon_thu",
            titleAr = "صيام يومَي الإثنين والخميس",
            titleEn = "Mondays & Thursdays Sunnah Fasting",
            dateDescriptionAr = "كل أسبوع على مدار العام",
            virtueAr = "قال ﷺ: «تُعرض الأعمال يوم الإثنين والخميس، فأحب أن يُعرض عملي وأنا صائم»",
            categoryBadgeAr = "سنة أسبوعية 🌿",
            isSacredMonthSpecial = false
        ),
        FastingDayOpportunity(
            id = "six_shawwal",
            titleAr = "صيام ستٍ من شوال بعد رمضان",
            titleEn = "Six Days of Shawwal",
            dateDescriptionAr = "ستة أيام متفرقة أو متتابعة في شهر شوال",
            virtueAr = "قال ﷺ: «من صام رمضان ثم أتبعه ستاً من شوال كان كصيام الدهر» (رواه مسلم)",
            categoryBadgeAr = "تمام أجر رمضان 🌟",
            isSacredMonthSpecial = false
        )
    )

    data class SacredMilestone(
        val id: String,
        val titleAr: String,
        val hijriMonth: Int,
        val hijriDay: Int,
        val badgeAr: String,
        val noteAr: String
    )

    val SACRED_MILESTONES: List<SacredMilestone> = listOf(
        SacredMilestone("muharram_1", "غرة العام الهجري (شهر الله المحرم)", 1, 1, "شهر حرام 🌾", "افتتاح العام الهجري وأفضل الصيام بعد رمضان"),
        SacredMilestone("ashura", "يوم عاشوراء المبارك", 1, 10, "يكفّر سنة ماضية ✨", "يستحب صيام التاسع والعاشر من محرم"),
        SacredMilestone("rajab_1", "دخول شهر رجب الحرام", 7, 1, "الشهر الحرام الفرد 🕋", "بداية الاستعداد الروحي والقرآني لرمضان"),
        SacredMilestone("ramadan_1", "غرة شهر رمضان المبارك", 9, 1, "سيد الشهور 🌙", "تُفتح أبواب الجنة وتُغلق أبواب النيران"),
        SacredMilestone("laylat_qadr", "بداية العشر الأواخر وليلة القدر", 9, 21, "خير من ألف شهر ✨", "تحرّي ليلة القدر في الليالي الوترية"),
        SacredMilestone("dhul_hijjah_1", "بداية عشر ذي الحجة", 12, 1, "أعظم أيام الدنيا 🕋", "العمل الصالح فيها أحب إلى الله من كل الأيام"),
        SacredMilestone("arafah", "يوم عرفة المبارك", 12, 9, "يكفّر سنتين 🤲", "صيامه لغير الحاج يكفر السنة الماضية والباقية")
    )

    fun computeDaysUntilHijriTarget(
        targetMonth: Int,
        targetDay: Int,
        hijriOffsetDays: Int = 0
    ): Int {
        return try {
            val today = LocalDate.now()
            val (curYear, curMonth, curDay) = getCurrentHijriTriple(hijriOffsetDays)
            val targetYear = if (targetMonth > curMonth || (targetMonth == curMonth && targetDay >= curDay)) {
                curYear
            } else {
                curYear + 1
            }
            val targetHijri = java.time.chrono.HijrahChronology.INSTANCE.date(targetYear, targetMonth, targetDay)
            val targetGreg = LocalDate.from(targetHijri).minusDays(hijriOffsetDays.toLong())
            java.time.temporal.ChronoUnit.DAYS.between(today, targetGreg).toInt().coerceAtLeast(0)
        } catch (_: Throwable) {
            0
        }
    }

    data class SeasonalSoundStudioItem(
        val sound: SoundType,
        val badgeAr: String,
        val usageAr: String,
        val canAssignAsSuhoor: Boolean
    )

    val SEASONAL_STUDIO_TRACKS: List<SeasonalSoundStudioItem> = listOf(
        SeasonalSoundStudioItem(
            sound = SoundType.IFTAR_CANNON,
            badgeAr = "المغرب والإفطار 💥",
            usageAr = "فيديو وصوت مدفع الإفطار التراثي تلقائياً قبل أذان المغرب في رمضان ثم يرفع الأذان",
            canAssignAsSuhoor = false
        ),
        SeasonalSoundStudioItem(
            sound = SoundType.SUHOOR_MESAHARATY,
            badgeAr = "منبه السحور 🥁",
            usageAr = "إيقاع المسحراتي التراثي مع تلاوة ﴿وبالأسحار هم يستغفرون﴾",
            canAssignAsSuhoor = true
        ),
        SeasonalSoundStudioItem(
            sound = SoundType.RAMADAN_WELCOME_AYAH,
            badgeAr = "نفحات رمضان 📖",
            usageAr = "تلاوة آية الصيام ﴿شهر رمضان الذي أنزل فيه القرآن﴾ للعفاسي",
            canAssignAsSuhoor = true
        ),
        SeasonalSoundStudioItem(
            sound = SoundType.EID_TAKBEERAT,
            badgeAr = "عشر ذي الحجة والعيد 🕋",
            usageAr = "تكبيرات عشر ذي الحجة وعيدَي الفطر والأضحى بصيغة الحرم",
            canAssignAsSuhoor = true
        ),
        SeasonalSoundStudioItem(
            sound = SoundType.HAJJ_TALBIYAH,
            badgeAr = "الأشهر الحرم والحج 🕋",
            usageAr = "تلاوة خاشعة بصوت الشيخ الحصري لآية نداء الحج المبارك",
            canAssignAsSuhoor = true
        ),
        SeasonalSoundStudioItem(
            sound = SoundType.TAWASHIH_NAQSHBANDI,
            badgeAr = "ابتهال الفجر 🎶",
            usageAr = "ابتهال مولاي إني ببابك للشيخ سيد النقشبندي قبل الفجر والسحور",
            canAssignAsSuhoor = true
        ),
        SeasonalSoundStudioItem(
            sound = SoundType.TAWASHIH_TOBAR,
            badgeAr = "مناجاة الأسحار 🎶",
            usageAr = "ابتهال يا بارئ الكون للشيخ نصر الدين طوبار",
            canAssignAsSuhoor = true
        ),
        SeasonalSoundStudioItem(
            sound = SoundType.ALERT_PRE_FAJR,
            badgeAr = "تلاوة الفجر 📖",
            usageAr = "تلاوة خاشعة بصوت الشيخ مشاري العفاسي: ﴿وَقُرْآنَ الْفَجْرِ إِنَّ قُرْآنَ الْفَجْرِ كَانَ مَشْهُودًا﴾",
            canAssignAsSuhoor = true
        )
    )
}

