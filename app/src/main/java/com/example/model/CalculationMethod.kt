package com.example.model

enum class CalculationMethod(
    val titleAr: String,
    val titleEn: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaIntervalMinutes: Int = 0
) {
    EGYPT("الهيئة المصرية العامة للمساحة", "Egyptian General Authority of Survey", 19.5, 17.5),
    MWL("رابطة العالم الإسلامي", "Muslim World League (MWL)", 18.0, 17.0),
    ISNA("الجمعية الإسلامية لشمال أمريكا", "Islamic Society of North America (ISNA)", 15.0, 15.0),
    MAKKAH("جامعة أم القرى - مكة المكرمة", "Umm Al-Qura University, Makkah", 18.5, 0.0, 90),
    KARACHI("جامعة العلوم الإسلامية بكراتشي", "University of Islamic Sciences, Karachi", 18.0, 18.0),
    GULF("مجلس التعاون الخليجي", "Gulf Region / UAE", 19.5, 0.0, 90),
    KUWAIT("دولة الكويت", "Kuwait", 18.0, 17.5),
    QATAR("دولة قطر", "Qatar", 18.0, 0.0, 90),
    SINGAPORE("سنغافورة / ماليزيا (MUIS)", "Singapore (MUIS) / JAKIM", 20.0, 18.0),
    CUSTOM("حساب مخصص", "Custom Parameters", 18.0, 17.0)
}

enum class JuristicMethod(
    val titleAr: String,
    val titleEn: String,
    val shadowFactor: Double
) {
    STANDARD("المذاهب الثلاثة (الشافعي والمالكي والحنبلي)", "Three Madhabs / Standard (Shafi'i, Maliki, Hanbali)", 1.0),
    HANAFI("المذهب الحنفي (Hanafi)", "Hanafi School", 2.0)
}

enum class SoundType(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val category: SoundCategory,
    val audioUrl: String? = null
) {
    // 1. Authentic Azan Sounds (أصوات الأذان الحقيقية الموثقة - 16 مؤذناً)
    ATHAN_MANSHI("athan_manshi", "أذان الشيخ محمد صديق المنشاوي الأصلي", "Sheikh Muhammad Siddiq Al-Minshawi (Authentic)", "تسجيل أذان نادر وحقيقي بصوت الشيخ محمد صديق المنشاوي رحمه الله", "Original authentic Adhan recording by Sheikh Mohamed Siddiq El-Minshawi", SoundCategory.ATHAN),
    ATHAN_MAKKAH("athan_makkah", "أذان المسجد الحرام بمكة المكرمة (الشيخ علي ملا)", "Makkah Grand Mosque Azan (Sheikh Ali Mullah)", "أذان شجي حقيقي من المسجد الحرام بصوت شيخ مؤذني الحرم", "Authentic recording from Masjid Al-Haram by Sheikh Ali Ahmad Mullah", SoundCategory.ATHAN),
    ATHAN_MADINAH("athan_madinah", "أذان المسجد النبوي الشريف بالمدينة المنورة", "Madinah Prophet's Mosque Azan", "أذان خاشع من رحاب الروضة الشريفة بالمسجد النبوي", "Authentic recording from the Prophet's Mosque in Madinah", SoundCategory.ATHAN),
    ATHAN_AQSA("athan_aqsa", "أذان المسجد الأقصى المبارك بالقدس الشريف", "Al-Aqsa Mosque Azan (Jerusalem)", "أذان خاشع من رحاب المسجد الأقصى المبارك والقدس الشريف", "Authentic reverent recording from Al-Aqsa Mosque in Jerusalem", SoundCategory.ATHAN),
    ATHAN_EGYPT("athan_egypt", "أذان مصر التاريخي (الشيخ محمد رفعت)", "Cairo Historical Azan (Sheikh Muhammad Rifat)", "الصوت التاريخي الخالد لإذاعة القرآن الكريم من القاهرة", "Timeless historical recording by the legendary Sheikh Muhammad Rifat", SoundCategory.ATHAN),
    ATHAN_AFASY("athan_afasy", "أذان الشيخ مشاري راشد العفاسي", "Sheikh Mishary Rashid Al-Afasy Azan", "أذان ندي عذب بصوت الشيخ مشاري العفاسي بجودة عالية", "Crystal clear authentic recording by Sheikh Mishary Al-Afasy", SoundCategory.ATHAN),
    ATHAN_ABDULBASIT("athan_abdulbasit", "أذان الشيخ عبد الباسط عبد الصمد", "Sheikh Abdulbasit Abdussamad Azan", "أذان شجي بنبرة التلاوة المصرية الخالدة لشيخ القراء", "Authentic historic Egyptian recitation by Sheikh Abdulbasit", SoundCategory.ATHAN),
    ATHAN_FAJR("athan_fajr", "أذان الفجر (الصلاة خير من النوم - الشيخ نصر الدين طوبار)", "Fajr Special Azan (Sheikh Nasr Tobar)", "أذان الفجر الشجي مع التثويب: الصلاة خير من النوم", "Fajr dawn prayer azan with 'As-Salatu Khayrun Minan-Nawm'", SoundCategory.ATHAN),
    ATHAN_BOKHARI("athan_bokhari", "أذان الفجر - الشيخ عصام بخاري (الصلاة خير من النوم) 🕌", "Fajr Azan - Sheikh Essam Bokhari (With Tathweeb)", "أذان الفجر الخاشع بالتثويب (الصلاة خير من النوم) بصوت المؤذن الشيخ عصام بخاري", "Fajr dawn Azan with As-Salatu Khayrun Minan-Nawm by Sheikh Essam Bokhari", SoundCategory.ATHAN, "https://media.assabile.com/assabile/adhan_3435370/7487fa449eeb.mp3"),
    ATHAN_DOSARI("athan_dosari", "أذان الشيخ د. ياسر الدوسري 🕌", "Sheikh Yasser Al-Dosari Azan", "أذان شجي ندي بصوت إمام المسجد الحرام الشيخ د. ياسر الدوسري", "Soulful Azan by Sheikh Yasser Al-Dosari (Grand Mosque Imam)", SoundCategory.ATHAN, "https://media.assabile.com/assabile/adhan_3435370/f5370aa1a7e2.mp3"),
    ATHAN_QATAMI("athan_qatami", "أذان الشيخ ناصر القطامي 🕌", "Sheikh Nasser Al-Qatami Azan", "أذان خاشع عذب بصوت القارئ الشيخ ناصر القطامي", "Beautiful melodious Azan by Sheikh Nasser Al-Qatami", SoundCategory.ATHAN, "https://media.assabile.com/assabile/adhan_3435370/d3aa494b7320.mp3"),
    ATHAN_TURKI("athan_turki", "أذان الشيخ بدر التركي والحرم المكي 🕌", "Sheikh Badr Al-Turki & Makkah Haram Azan", "أذان خاشع شجي من رحاب المسجد الحرام بمكة المكرمة", "Reverent soulful Azan from Masjid Al-Haram", SoundCategory.ATHAN),
    ATHAN_MAKKAH_FAJR("athan_makkah_fajr", "أذان الفجر من المسجد الحرام (الصلاة خير من النوم) 🕌", "Makkah Grand Mosque Fajr Azan (With Tathweeb)", "أذان الفجر الخاشع بالتثويب من رحاب الكعبة المشرفة", "Makkah Haram dawn Adhan with As-Salatu Khayrun Minan-Nawm", SoundCategory.ATHAN, "https://archive.org/download/iqamah_athan/athan_fajr.mp3"),
    ATHAN_NAIF_SALEH("athan_naif_saleh", "أذان الحرم المكي (الشيخ نايف صالح فيده) 🕌", "Makkah Haram Azan (Sheikh Naif Saleh)", "الأذان الحجازي الأصيل من مآذن المسجد الحرام بمكة المكرمة", "Authentic Hijazi Makkah Grand Mosque Adhan by Sheikh Naif Saleh", SoundCategory.ATHAN, "https://media.assabile.com/assabile/adhan_3435370/7f701468a8dc.mp3"),
    ATHAN_HUSSARY("athan_hussary", "أذان الشيخ محمود خليل الحصري 🕌", "Sheikh Mahmoud Khalil Al-Hussary Azan", "أذان خاشع متقن المخارج بصوت شيخ المقارئ المصرية", "Masterful reverent Adhan by Sheikh Mahmoud Khalil Al-Hussary", SoundCategory.ATHAN, "https://media.assabile.com/assabile/adhan_3435370/cdb24a4bd658.mp3"),
    ATHAN_ZAHRANI("athan_zahrani", "أذان الشيخ منصور الزهراني الندي 🕌", "Sheikh Mansour Al-Zahrani Azan", "أذان شجي عذب يلامس القلوب بصوت الشيخ منصور الزهراني", "Melodious heart-touching Adhan by Sheikh Mansour Al-Zahrani", SoundCategory.ATHAN),

    // 2. Authentic Iqama Sounds (أصوات إقامة الصلاة الحقيقية المتنوعة - 7 أصوات حقيقية)
    IQAMA_FULL("iqama_full", "إقامة الصلاة - المسجد الحرام (الشيخ أحمد بصنوي)", "Masjid Al-Haram Iqama (Sheikh Ahmad Basnawi)", "إقامة الصلاة الحقيقية الكاملة بصوت مؤذن الحرم المكي: قد قامت الصلاة", "Authentic live Makkah Grand Mosque Iqama by Sheikh Ahmad Basnawi", SoundCategory.IQAMA),
    IQAMA_MAKKAH_ABBAS("iqama_makkah_abbas", "إقامة الصلاة - الحرم المكي (الشيخ ماجد عباس)", "Masjid Al-Haram Iqama (Sheikh Majed Abbas)", "إقامة الصلاة المتقنة الخاشعة من رحاب الحرم المكي الشريف", "Authentic Makkah Haram Iqama call by Sheikh Majed Abbas", SoundCategory.IQAMA),
    IQAMA_MADINAH("iqama_madinah", "إقامة الصلاة - المسجد النبوي الشريف بالمدينة", "Prophet's Mosque Madinah Iqama", "إقامة الصلاة بالنداء المدني الخاشع من الروضة الشريفة", "Reverent Iqama call from the Prophet's Mosque in Madinah", SoundCategory.IQAMA),
    IQAMA_AQSA("iqama_aqsa", "إقامة الصلاة - المسجد الأقصى المبارك بالقدس", "Al-Aqsa Mosque Jerusalem Iqama", "إقامة الصلاة المباركة من رحاب المسجد الأقصى أولى القبلتين", "Authentic Iqama call from Al-Aqsa Mosque", SoundCategory.IQAMA),
    IQAMA_AFASY("iqama_afasy", "إقامة الصلاة - الشيخ مشاري راشد العفاسي", "Sheikh Mishary Al-Afasy Iqama", "إقامة الصلاة كاملة بصوت ندي خاشع للشيخ مشاري العفاسي", "Full melodious Iqama call by Sheikh Mishary Al-Afasy", SoundCategory.IQAMA),
    IQAMA_HARAM_FAST("iqama_haram_fast", "إقامة المسجد الحرام (الشيخ فاروق حضراوي)", "Masjid Al-Haram Iqama (Sheikh Farouk Hadrawi)", "إقامة الصلاة بأداء الحرم المكي بصوت المؤذن الشيخ فاروق حضراوي", "Authentic Masjid Al-Haram Iqama call by Sheikh Farouk Hadrawi", SoundCategory.IQAMA),
    IQAMA_SHORT_TAKBEER("iqama_short_takbeer", "تكبيرات إقامة الصلاة المختصرة (صوت بشري حقيقي)", "Short Iqama Takbeerat Call (Human Voice)", "نداء التكبير وإعلان إقامة الصلاة المختصر المباشر بصوت بشري حقيقي", "Brief direct authentic human Takbeerat announcement for Iqama", SoundCategory.IQAMA),

    // 3. Authentic Tawashih, Ibtihalat & Post-Prayer (التواشيح والابتهالات الدينية الحقيقية - 8 أصوات)
    TAWASHIH_NAQSHBANDI("tawashih_naqshbandi", "ابتهال: مولاي إني ببابك (الشيخ سيد النقشبندي)", "Sheikh Sayed Al-Naqshbandi: Mawlay Inni Bi-Babika", "مولاي إني ببابك قد بسطت يدي - تحفة الابتهالات الروحانية الخالدة", "Iconic spiritual pre-prayer chant by Sheikh Sayed Al-Naqshbandi", SoundCategory.TAWASHIH),
    TAWASHIH_TOBAR("tawashih_tobar", "ابتهال: يا بارئ الكون (الشيخ نصر الدين طوبار)", "Sheikh Nasr El Din Tobar: Ya Bari' Al-Kawn", "يا بارئ الكون وحامي الحمى - ابتهالات الفجر والأسحار الخاشعة", "Soulful pre-dawn spiritual invocation by Sheikh Nasr El-Din Tobar", SoundCategory.TAWASHIH),
    TAWASHIH_FASHNI("tawashih_fashni", "ابتهال: الصلاة والسلام عليك (الشيخ طه الفشني)", "Sheikh Taha Al-Fashni: As-Salatu Was-Salamu Alayk", "من روائع التواشيح والابتهالات المصرية الأصيلة لعميد المبتهلين", "Classic Egyptian spiritual Tawashih by Sheikh Taha Al-Fashni", SoundCategory.TAWASHIH),
    TAWASHIH_IMRAN("tawashih_imran", "ابتهال: مناجاة الأسحار (الشيخ محمد عمران)", "Sheikh Mohamed Imran: Pre-Dawn Spiritual Ibtihal", "ابتهال خاشع بديع من مقامات الأسحار للشيخ محمد عمران", "Deeply moving pre-dawn Ibtihal by Sheikh Mohamed Imran", SoundCategory.TAWASHIH),
    TAWASHIH_NAQSHBANDI_AGHIBU("tawashih_naqshbandi_aghibu", "ابتهال: يا رب إن عظمت ذنوبي (الشيخ سيد النقشبندي)", "Sheikh Al-Naqshbandi: Ya Rabb In Azumat Dhunubi", "يا رب إن عظمت ذنوبي كثرةً فلقد علمتُ بأن عفوك أعظمُ - مناجاة خالدة", "Timeless spiritual supplication by Sheikh Sayed Al-Naqshbandi", SoundCategory.TAWASHIH),
    TAWASHIH_TOBAR_JALLA("tawashih_tobar_jalla", "ابتهال: جل المنادي ينادي (الشيخ نصر الدين طوبار)", "Sheikh Nasr Tobar: Jalla Al-Munadi", "جل المنادي ينادي يا عبادي - ابتهال روحاني يمهد لنداء الأذان", "Reverent pre-Adhan spiritual chant by Sheikh Nasr El-Din Tobar", SoundCategory.TAWASHIH),
    DUA_AFTER_ATHAN("dua_after_athan", "دعاء ما بعد الأذان بصوت بشري حقيقي", "Dua After Azan (Authentic Human Voice)", "اللهم رب هذه الدعوة التامة والصلاة القائمة آتِ محمداً الوسيلة والفضيلة", "Authentic human recitation of the Dua after Adhan", SoundCategory.TAWASHIH),
    AZKAR_AFTER_PRAYER("azkar_after_prayer", "أذكار ما بعد الصلاة المأثورة بصوت بشري", "Adhkar After Prayer (Authentic Human Voice)", "سبحان الله والحمد لله والله أكبر ولا إله إلا الله وحده لا شريك له", "Authentic human recitation of post-prayer Adhkar", SoundCategory.TAWASHIH),

    // 4. Pre-Prayer & Approaching Prayer Alerts (أصوات تنبيه اقتراب الصلاة البشرية الحقيقية والطبيعية - 24 صوتاً)
    ALERT_PRE_FAJR("alert_pre_fajr", "صوت بشري حقيقي (الفجر): ﴿وَقُرْآنَ الْفَجْرِ إِنَّ قُرْآنَ الْفَجْرِ كَانَ مَشْهُودًا﴾", "Human Voice Alert (Fajr): Surah Al-Isra 78", "تذكير بصوت بشري حقيقي خاشع (الشيخ مشاري العفاسي) قبل أذان الفجر", "Authentic human recitation by Sheikh Mishary Al-Afasy before Fajr", SoundCategory.PRE_REMINDER),
    ALERT_PRE_DHUHR("alert_pre_dhuhr", "صوت بشري حقيقي (الظهر): ﴿وَالَّذِينَ هُمْ عَلَى صَلَوَاتِهِمْ يُحَافِظُونَ﴾", "Human Voice Alert (Dhuhr): Guarding Prayers", "تذكير بصوت بشري حقيقي خاشع (الشيخ مشاري العفاسي) قبل صلاة الظهر", "Authentic human recitation by Sheikh Mishary Al-Afasy before Dhuhr", SoundCategory.PRE_REMINDER),
    ALERT_PRE_ASR("alert_pre_asr", "صوت بشري حقيقي (العصر): ﴿حَافِظُوا عَلَى الصَّلَوَاتِ وَالصَّلَاةِ الْوُسْطَى﴾", "Human Voice Alert (Asr): Guard the Middle Prayer", "تذكير بصوت بشري حقيقي خاشع (الشيخ مشاري العفاسي) قبل صلاة العصر", "Authentic human recitation by Sheikh Mishary Al-Afasy before Asr", SoundCategory.PRE_REMINDER),
    ALERT_PRE_MAGHRIB("alert_pre_maghrib", "صوت بشري حقيقي (المغرب): ﴿وَأَقِمِ الصَّلَاةَ طَرَفَيِ النَّهَارِ وَزُلَفًا مِّنَ اللَّيْلِ﴾", "Human Voice Alert (Maghrib): Establish Prayer", "تذكير بصوت بشري حقيقي خاشع (الشيخ مشاري العفاسي) قبل صلاة المغرب", "Authentic human recitation by Sheikh Mishary Al-Afasy before Maghrib", SoundCategory.PRE_REMINDER),
    ALERT_PRE_ISHA("alert_pre_isha", "صوت بشري حقيقي (العشاء): ﴿وَأَقِمِ الصَّلَاةَ لِذِكْرِي﴾", "Human Voice Alert (Isha): Establish Prayer for My Remembrance", "تذكير بصوت بشري حقيقي خاشع (الشيخ مشاري العفاسي) قبل صلاة العشاء", "Authentic human recitation by Sheikh Mishary Al-Afasy before Isha", SoundCategory.PRE_REMINDER),
    ALERT_PRE_JUMUAH("alert_pre_jumuah", "صوت بشري (الجمعة والصلوات): ﴿إِذَا نُودِيَ لِلصَّلَاةِ مِن يَوْمِ الْجُمُعَةِ فَاسْعَوْا إِلَىٰ ذِكْرِ اللَّهِ﴾", "Human Voice Alert (Jumu'ah & Prayers): Hasten to Remembrance", "تلاوة خاشعة لسورة الجمعة الآية ٩ للتبكير والوضوء والسعي إلى المسجد", "Quranic voice reminder (Surah Al-Jumu'ah 9) to hasten to prayer", SoundCategory.PRE_REMINDER),
    ALERT_HAYYA_ALAS_SALAH("alert_hayya_alas_salah", "صوت بشري: ﴿وَأَقِمِ الصَّلَاةَ ۖ إِنَّ الصَّلَاةَ تَنْهَىٰ عَنِ الْفَحْشَاءِ وَالْمُنكَرِ﴾", "Human Voice Call: Establish Prayer (Surah Al-Ankabut 45)", "تذكير قرآني بصوت بشري خاشع باقتراب الصلاة والوضوء وذكر الله", "Calm vocal Quranic reminder of approaching prayer and Wudu", SoundCategory.PRE_REMINDER),
    ALERT_ISTIGHFAR_TASBIH("alert_istighfar_tasbih", "صوت بشري: ﴿وَسَبِّحْ بِحَمْدِ رَبِّكَ قَبْلَ طُلُوعِ الشَّمْسِ وَقَبْلَ الْغُرُوبِ﴾", "Human Voice: Tasbih & Istighfar Before Prayer (Surah Qaf 39)", "تذكير بصوت بشري خاشع بالتسبيح بحمد الله والاستغفار قبل دخول وقت الصلاة", "Authentic human voice Tasbih reminder before prayer enters", SoundCategory.PRE_REMINDER),
    ALERT_VOICE_RABBANA_AQIM("alert_voice_rabbana_aqim", "صوت بشري (الشيخ المنشاوي مجود): ﴿رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ وَمِن ذُرِّيَّتِي﴾", "Human Voice (Al-Minshawi Mujawwad): Make Me an Establisher of Prayer", "تلاوة مجودة خاشعة بصوت الشيخ محمد صديق المنشاوي للتذكير بإقامة الصلاة", "Reverent Mujawwad recitation by Sheikh Al-Minshawi (Surah Ibrahim 40)", SoundCategory.PRE_REMINDER),
    ALERT_VOICE_INNAS_SALATA("alert_voice_innas_salata", "صوت بشري (الشيخ الحصري مجود): ﴿إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا﴾", "Human Voice (Al-Hussary Mujawwad): Prayer is Prescribed at Fixed Times", "تلاوة مجودة بصوت الشيخ محمود خليل الحصري للتنبيه باقتراب ميقات الصلاة", "Classic Mujawwad recitation by Sheikh Al-Hussary (Surah An-Nisa 103)", SoundCategory.PRE_REMINDER),
    ALERT_VOICE_WA_ISTAEENU("alert_voice_wa_istaeenu", "صوت بشري (الشيخ عبد الباسط مجود): ﴿وَاسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ﴾", "Human Voice (Abdul Basit Mujawwad): Seek Help Through Patience & Prayer", "تلاوة مجودة خاشعة بصوت الشيخ عبد الباسط عبد الصمد قبل دخول وقت الصلاة", "Soulful Mujawwad recitation by Sheikh Abdul Basit (Surah Al-Baqarah 45)", SoundCategory.PRE_REMINDER),
    ALERT_VOICE_AQIMIS_SALATA("alert_voice_aqimis_salata", "صوت بشري (الشيخ محمود علي البنا): ﴿حَافِظُوا عَلَى الصَّلَوَاتِ وَالصَّلَاةِ الْوُسْطَىٰ وَقُومُوا لِلَّهِ قَانِتِينَ﴾", "Human Voice (Mahmoud Ali Al-Banna): Guard Strictly Your Prayers", "تلاوة خاشعة بصوت الشيخ محمود علي البنا للتذكير بالمحافظة على الصلاة", "Authentic recitation by Sheikh Mahmoud Ali Al-Banna (Surah Al-Baqarah 238)", SoundCategory.PRE_REMINDER),
    ALERT_VOICE_QAD_AFLAHA("alert_voice_qad_aflaha", "صوت بشري (الشيخ الحصري): ﴿قَدْ أَفْلَحَ الْمُؤْمِنُونَ﴾", "Human Voice (Al-Hussary): Successful Indeed Are the Believers", "نداء قرآني خاشع بصوت الشيخ محمود خليل الحصري للإقبال على الصلاة بخشوع", "Reverent Quranic call by Sheikh Al-Hussary (Surah Al-Mu'minun 1)", SoundCategory.PRE_REMINDER),
    ALERT_VOICE_YA_AYYUHA_IRKAOO("alert_voice_ya_ayyuha_irkaoo", "صوت بشري (الشيخ ماهر المعيقلي): ﴿يَا أَيُّهَا الَّذِينَ آمَنُوا ارْكَعُوا وَاسْجُدُوا وَاعْبُدُوا رَبَّكُمْ﴾", "Human Voice (Maher Al-Muaiqly): Bow, Prostrate and Worship Your Lord", "تذكير بصوت إمام المسجد الحرام الشيخ ماهر المعيقلي بالركوع والسجود", "Makkah Haram Imam Sheikh Maher Al-Muaiqly recitation (Surah Al-Hajj 77)", SoundCategory.PRE_REMINDER),
    ALERT_VOICE_ALA_BIDHIKRILLAH("alert_voice_ala_bidhikrillah", "صوت بشري (للإشعارات والأذكار): ﴿أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ﴾", "Human Voice (Notifications & Dhikr): By Allah's Remembrance Hearts Find Peace", "تذكير بصوت بشري خاشع بذكر الله وطمأنينة القلوب (مثالي للإشعارات والاقتراب)", "Calm human voice reminder for notifications and approaching prayer (Ar-Ra'd 28)", SoundCategory.PRE_REMINDER),
    ALERT_VOICE_UDHKURUNI("alert_voice_udhkuruni", "صوت بشري (الشيخ المنشاوي): ﴿فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ﴾", "Human Voice (Al-Minshawi): Remember Me and I Will Remember You", "تذكير قصير بصوت الشيخ محمد صديق المنشاوي للذكر والإشعارات واقتراب الصلاة", "Short human voice dhikr reminder by Sheikh Al-Minshawi (Al-Baqarah 152)", SoundCategory.PRE_REMINDER),
    DHIKR_HOURLY("dhikr_hourly", "صوت بشري حقيقي: ﴿إِنَّ اللَّهَ وَمَلَائِكَتَهُ يُصَلُّونَ عَلَى النَّبِيِّ﴾", "Human Voice: Salawat on the Prophet ﷺ", "تذكير بالصلاة على النبي ﷺ والذكر بصوت بشري حقيقي (الشيخ مشاري العفاسي)", "Authentic human voice reminder for Salawat and Dhikr", SoundCategory.PRE_REMINDER),

    // 4c. Authentic Offline Human-Voice Salawat on the Prophet ﷺ (أصوات الصلاة على النبي ﷺ بصوت بشري حقيقي بدون نت)
    SALAWAT_SALLI_ALA_MUHAMMAD(
        "salawat_salli_ala_muhammad",
        "صلِّ على محمد ﷺ (نداء قصير)",
        "Salli 'Ala Muhammad ﷺ (Short Call)",
        "تذكير صوتي حقيقي قصير ولطيف: صلِّ على محمد ﷺ",
        "Short gentle authentic human voice reminder: Salli 'Ala Muhammad ﷺ",
        SoundCategory.SALAWAT
    ),
    SALAWAT_SAYYIDINA_MUHAMMAD(
        "salawat_sayyidina_muhammad",
        "اللهم صلِّ على سيدنا محمد ﷺ",
        "Allahumma Salli 'Ala Sayyidina Muhammad ﷺ",
        "صوت بشري حقيقي خاشع: اللهم صلِّ على سيدنا محمد ﷺ",
        "Authentic human voice: Allahumma Salli 'Ala Sayyidina Muhammad ﷺ",
        SoundCategory.SALAWAT
    ),
    SALAWAT_IBRAHIMIYYAH_SHORT(
        "salawat_ibrahimiyyah_short",
        "اللهم صلِّ على محمد وعلى آل محمد (الإبراهيمية المختصرة)",
        "As-Salat Al-Ibrahimiyyah (Short)",
        "اللهم صلِّ على محمد وعلى آل محمد كما صليت على إبراهيم وعلى آل إبراهيم إنك حميد مجيد",
        "Authentic human voice: Short As-Salat Al-Ibrahimiyyah",
        SoundCategory.SALAWAT
    ),
    SALAWAT_IBRAHIMIYYAH_FULL(
        "salawat_ibrahimiyyah_full",
        "الصلاة الإبراهيمية كاملة (اللهم صلِّ وبارك على محمد)",
        "Complete As-Salat Al-Ibrahimiyyah",
        "الصلاة الإبراهيمية الكاملة بصوت بشري خاشع: اللهم صلِّ على محمد وعلى آل محمد... اللهم بارك على محمد...",
        "Authentic complete vocal As-Salat Al-Ibrahimiyyah",
        SoundCategory.SALAWAT
    ),
    SALAWAT_AHL_ALBAYT(
        "salawat_ahl_albayt",
        "اللهم صلِّ على محمد وعلى آله وأصحابه وأهل بيته",
        "Salawat Upon the Prophet, His Family & Companions",
        "اللهم صلِّ على محمد وعلى آله وأصحابه وأزواجه وذريته وآل بيته الطيبين الطاهرين برحمتك يا أرحم الراحمين",
        "Authentic human voice Salawat upon the Prophet ﷺ, his family, companions & household",
        SoundCategory.SALAWAT
    ),

    // 4b. Immediate Pre-Adhan Authentic Human Voice Calls (نداءات صوتية حقيقية قبيل الأذان بدقائق معدودة - بدون أي موسيقى)
    IMMEDIATE_SALAH_YA_MUSLIMEEN(
        "immediate_salah_ya_muslimeen",
        "نداء: الصلاة يا مسلمين • ﴿قَدْ أَفْلَحَ الْمُؤْمِنُونَ﴾ (الشيخ الحصري) 📢",
        "Direct Human Call: As-Salah Ya Muslimeen (Al-Hussary) 📢",
        "تلاوة بشرية حقيقية بصوت الشيخ الحصري مع نداء: الصلاة يا مسلمين، حيّ على الصلاة قبيل الأذان (بدون موسيقى)",
        "Authentic human voice by Sheikh Al-Hussary with direct pre-Adhan call (no music)",
        SoundCategory.PRE_REMINDER
    ),
    IMMEDIATE_ILLA_SALATI(
        "immediate_illa_salati",
        "نداء: إلا صلاتي • ﴿حَافِظُوا عَلَى الصَّلَوَاتِ﴾ (الشيخ البنا) 🕌",
        "Direct Human Call: Illa Salati (Sheikh Al-Banna) 🕌",
        "تلاوة بشرية حقيقية بصوت الشيخ محمود علي البنا مع نداء: إلا صلاتي، قد اقترب الأذان (بدون موسيقى)",
        "Authentic human voice by Sheikh Al-Banna with Illa Salati pre-Adhan reminder (no music)",
        SoundCategory.PRE_REMINDER
    ),
    IMMEDIATE_AQIM_SALATAK(
        "immediate_aqim_salatak",
        "نداء: أقم صلاتك • ﴿رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ﴾ (الشيخ المنشاوي) ✨",
        "Direct Human Call: Establish Prayer (Sheikh Al-Minshawi) ✨",
        "تلاوة بشرية مجودة بصوت الشيخ المنشاوي مع تذكير: أقم صلاتك تنعم حياتك قبيل الأذان (بدون موسيقى)",
        "Authentic human voice by Sheikh Al-Minshawi right before Adhan (no music)",
        SoundCategory.PRE_REMINDER
    ),
    IMMEDIATE_HAYYA_DIRECT(
        "immediate_hayya_direct",
        "نداء مباشر: حيّ على الصلاة • ﴿وَأَقِمِ الصَّلَاةَ﴾ (صوت بشري حقيقي) 📣",
        "Direct Human Call: Hayya 'Alas-Salah (Authentic Voice) 📣",
        "تلاوة قرآنية بشرية حقيقية مع نداء مباشر: حيّ على الصلاة حيّ على الفلاح قبل الأذان مباشرة (بدون موسيقى)",
        "Authentic human Quranic voice with direct Hayya Alas-Salah call right before Adhan (no music)",
        SoundCategory.PRE_REMINDER
    ),

    // 5. Seasonal & Sacred Months Sounds (أصوات شهر رمضان المبارك والأشهر الحرم وعشر ذي الحجة)
    IFTAR_CANNON("iftar_cannon", "مدفع الإفطار الرمضاني 🌙", "Ramadan Iftar Cannon 🌙", "فيديو وصوت مدفع الإفطار التراثي («حان الآن موعد الإفطار • مؤذن عمر») يعقبه أذان المغرب بصوت الشيخ محمد رفعت", "Traditional Ramadan Iftar cannon video & audio intro followed by Maghrib Adhan (Sheikh Muhammad Rifat)", SoundCategory.SEASONAL),
    SUHOOR_MESAHARATY("suhoor_mesaharaty", "نداء المسحراتي وآية الأسحار (منبه السحور) 🥁", "Suhoor Mesaharaty & Pre-Dawn Recitation 🥁", "إيقاع طبلة المسحراتي التراثية مع تلاوة خاشعة: ﴿وَبِالْأَسْحَارِ هُمْ يَسْتَغْفِرُونَ﴾", "Traditional Suhoor drum beat with soulful recitation of Surah Adh-Dhariyat 18", SoundCategory.SEASONAL),
    RAMADAN_WELCOME_AYAH("ramadan_welcome_ayah", "آية شهر رمضان: ﴿شَهْرُ رَمَضَانَ الَّذِي أُنزِلَ فِيهِ الْقُرْآنُ﴾ 📖", "Ramadan Verse: Surah Al-Baqarah 185 📖", "تلاوة خاشعة بصوت الشيخ مشاري العفاسي لآية شهر رمضان المبارك وتكبيرات الهدى", "Soulful recitation of the Ramadan verse (Al-Baqarah 185) by Sheikh Mishary Al-Afasy", SoundCategory.SEASONAL),
    EID_TAKBEERAT("eid_takbeerat", "تكبيرات عشر ذي الحجة والعيدين 🕋", "Ten Days of Dhul-Hijjah & Eid Takbeerat 🕋", "الله أكبر الله أكبر الله أكبر لا إله إلا الله، الله أكبر الله أكبر ولله الحمد", "Authentic Takbeerat for the 10 days of Dhul-Hijjah and Eid", SoundCategory.SEASONAL),
    HAJJ_TALBIYAH("hajj_talbiyah", "نداء الحج والأشهر الحرم: ﴿وَأَذِّن فِي النَّاسِ بِالْحَجِّ﴾ 🕋", "Hajj & Sacred Months Call (Surah Al-Hajj 27) 🕋", "تلاوة خاشعة بصوت الشيخ محمود خليل الحصري لآية نداء الحج في الأشهر الحرم", "Reverent recitation of the Hajj proclamation verse by Sheikh Al-Hussary", SoundCategory.SEASONAL),

    SYSTEM_DEFAULT("system_default", "نغمة إشعار الهاتف الأصلية 📱", "Phone Default Notification Sound 📱", "استخدام صوت الإشعار الافتراضي المحدد في إعدادات هاتفك", "Uses your phone's built-in system notification sound", SoundCategory.OTHER),

    MUTE("mute", "صامت (إشعار مرئي فقط)", "Silent", "تنبيه إشعار بدون صوت", "Notification only without audio", SoundCategory.OTHER);

    val subtitleAr: String get() = descriptionAr
    val subtitleEn: String get() = descriptionEn

    /**
     * True for Adhan recordings that include Fajr Tathweeb ("الصلاة خير من النوم")
     * and must only be used for Fajr prayer, never for Dhuhr, Asr, Maghrib, or Isha.
     */
    val isFajrOnlyAthan: Boolean
        get() = this == ATHAN_FAJR || this == ATHAN_BOKHARI || this == ATHAN_MAKKAH_FAJR

    /**
     * True for 100% authentic human-voice calls suitable right before Adhan (1-10 minutes before Adhan).
     * Contains zero musical chimes or bells.
     */
    val isImmediatePreAdhanCall: Boolean
        get() = this == IMMEDIATE_SALAH_YA_MUSLIMEEN ||
            this == IMMEDIATE_ILLA_SALATI ||
            this == IMMEDIATE_AQIM_SALATAK ||
            this == IMMEDIATE_HAYYA_DIRECT ||
            this == ALERT_HAYYA_ALAS_SALAH ||
            this == ALERT_VOICE_QAD_AFLAHA ||
            this == ALERT_VOICE_AQIMIS_SALATA ||
            this == ALERT_VOICE_RABBANA_AQIM ||
            this == ALERT_VOICE_INNAS_SALATA ||
            this == ALERT_VOICE_YA_AYYUHA_IRKAOO ||
            this == ALERT_PRE_JUMUAH ||
            this == IQAMA_SHORT_TAKBEER

    /**
     * Optional Arabic vocal phrase spoken after the authentic human Quranic intro when enabled by user.
     */
    val spokenCallAr: String?
        get() = when (this) {
            IMMEDIATE_SALAH_YA_MUSLIMEEN -> "الصَّلاةُ يا مُسلمين، الصَّلاةُ يا مُسلمين، حَيَّ على الصَّلاة، قد اقتربَ الأذان"
            IMMEDIATE_ILLA_SALATI -> "إلّا صَلاتي، إلّا صَلاتي، حانَ وقتُ الوُقوفِ بين يَدَيِ الله، استعدّوا للصلاة"
            IMMEDIATE_AQIM_SALATAK -> "أَقِمْ صلاتَكَ تَنعَمْ حَياتُك، تهيّأْ للوضوءِ وللأذان"
            IMMEDIATE_HAYYA_DIRECT -> "حَيَّ على الصَّلاة، حَيَّ على الفَلاح، الصَّلاةُ قريبةٌ يرحمُكم الله"
            else -> null
        }

    companion object {
        fun getByCategory(category: SoundCategory): List<SoundType> {
            return entries.filter { it.category == category }
        }

        fun getImmediatePreAdhanSounds(): List<SoundType> {
            return entries.filter { it.isImmediatePreAdhanCall }
        }

        fun getSalawatSounds(): List<SoundType> {
            return listOf(
                SALAWAT_SALLI_ALA_MUHAMMAD,
                SALAWAT_SAYYIDINA_MUHAMMAD,
                SALAWAT_IBRAHIMIYYAH_SHORT,
                SALAWAT_IBRAHIMIYYAH_FULL,
                SALAWAT_AHL_ALBAYT
            )
        }
    }
}

enum class SoundCategory(val titleAr: String, val titleEn: String) {
    ATHAN("أصوات الأذان الحقيقية", "Authentic Azan Sounds"),
    IQAMA("أصوات وتنبيهات الإقامة", "Iqama Recordings & Alerts"),
    TAWASHIH("التواشيح والابتهالات الدينية", "Spiritual Tawashih & Ibtihalat"),
    SALAWAT("أصوات الصلاة على النبي ﷺ", "Salawat on the Prophet ﷺ Voices"),
    PRE_REMINDER("أصوات وتنبيهات اقتراب الصلاة والأدعية", "Approaching Prayer Voice Alerts & Dhikr"),
    SEASONAL("أصوات رمضان والأشهر الحرم 🌙", "Ramadan & Sacred Months Sounds 🌙"),
    OTHER("أخرى", "Other")
}

data class City(
    val nameAr: String,
    val nameEn: String,
    val countryAr: String,
    val countryEn: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
)
