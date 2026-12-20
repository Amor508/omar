package com.example.util

import android.content.Context
import java.util.concurrent.TimeUnit
import kotlin.math.roundToLong

enum class ReviewQuality(
    val titleAr: String,
    val titleEn: String
) {
    MASTERED("متقن ✓", "Mastered ✓"),
    NEEDS_PRACTICE("يحتاج تثبيت", "Needs Review"),
    RESET("إعادة حفظ", "Reset")
}

data class SurahReviewStatus(
    val surahNumber: Int,
    val reviewStage: Int,
    val easeFactor: Float = 2.0f,
    val lastReviewedMs: Long,
    val nextReviewMs: Long,
    val isDueNow: Boolean
)

data class MutashabihaVerse(
    val surahNumber: Int,
    val ayahNumber: Int,
    val similarReferenceAr: String,
    val similarReferenceEn: String,
    val tipAr: String,
    val tipEn: String
)

data class RecitationEvaluation(
    val accuracyPercent: Int,
    val matchedWords: Int,
    val totalWords: Int,
    val spokenText: String,
    val missedWords: List<String>
)

object HifzVoiceAndReviewHelper {

    private val reviewIntervalsDays = listOf(1L, 3L, 7L, 14L, 30L)

    fun computeNextReviewState(
        currentStage: Int,
        currentEase: Float,
        quality: ReviewQuality
    ): Pair<Int, Float> {
        val clampedEase = currentEase.coerceIn(1.3f, 2.8f)
        return when (quality) {
            ReviewQuality.MASTERED -> {
                val nextStage = (currentStage + 1).coerceIn(0, reviewIntervalsDays.lastIndex)
                val nextEase = (clampedEase + 0.10f).coerceIn(1.3f, 2.8f)
                nextStage to nextEase
            }
            ReviewQuality.NEEDS_PRACTICE -> {
                val nextStage = (currentStage - 1).coerceAtLeast(0)
                val nextEase = (clampedEase - 0.15f).coerceIn(1.3f, 2.8f)
                nextStage to nextEase
            }
            ReviewQuality.RESET -> {
                0 to (clampedEase - 0.30f).coerceIn(1.3f, 2.8f)
            }
        }
    }

    fun nextIntervalDays(stage: Int, easeFactor: Float = 2.0f): Long {
        val base = reviewIntervalsDays[stage.coerceIn(0, reviewIntervalsDays.lastIndex)]
        val multiplier = (easeFactor.coerceIn(1.3f, 2.8f) / 2.0f).toDouble()
        return (base * multiplier).roundToLong().coerceAtLeast(1L)
    }

    fun getSurahReviewStatus(context: Context, surahNumber: Int): SurahReviewStatus {
        val prefs = DirectBootStorage.getSharedPreferences(context, "quran_memorizer_prefs")
        val stage = prefs.getInt("review_stage_$surahNumber", 0).coerceIn(0, reviewIntervalsDays.lastIndex)
        val ease = prefs.getFloat("review_ease_$surahNumber", 2.0f).coerceIn(1.3f, 2.8f)
        val lastMs = prefs.getLong("review_last_$surahNumber", 0L)
        val nextMs = if (lastMs == 0L) {
            0L
        } else {
            lastMs + TimeUnit.DAYS.toMillis(nextIntervalDays(stage, ease))
        }
        val isDue = lastMs > 0L && System.currentTimeMillis() >= nextMs
        return SurahReviewStatus(
            surahNumber = surahNumber,
            reviewStage = stage,
            easeFactor = ease,
            lastReviewedMs = lastMs,
            nextReviewMs = nextMs,
            isDueNow = isDue
        )
    }

    fun recordSurahReview(
        context: Context,
        surahNumber: Int,
        quality: ReviewQuality
    ): SurahReviewStatus {
        val prefs = DirectBootStorage.getSharedPreferences(context, "quran_memorizer_prefs")
        val currentStage = prefs.getInt("review_stage_$surahNumber", -1)
        val currentEase = prefs.getFloat("review_ease_$surahNumber", 2.0f)
        val (nextStage, nextEase) = computeNextReviewState(currentStage, currentEase, quality)
        val now = System.currentTimeMillis()
        prefs.edit()
            .putInt("review_stage_$surahNumber", nextStage)
            .putFloat("review_ease_$surahNumber", nextEase)
            .putLong("review_last_$surahNumber", now)
            .apply()
        return getSurahReviewStatus(context, surahNumber)
    }

    fun markSurahReviewed(context: Context, surahNumber: Int): SurahReviewStatus {
        return recordSurahReview(context, surahNumber, ReviewQuality.MASTERED)
    }

    fun getReviewQueueForMemorizedSurahs(
        context: Context,
        memorizedKeys: Collection<String>
    ): List<SurahReviewStatus> {
        val surahNumbers = memorizedKeys
            .mapNotNull { it.substringBefore("_").toIntOrNull() }
            .distinct()
        return surahNumbers
            .map { getSurahReviewStatus(context, it) }
            .sortedWith(
                compareByDescending<SurahReviewStatus> { it.isDueNow }
                    .thenBy { it.lastReviewedMs == 0L }
                    .thenBy { it.nextReviewMs }
            )
    }

    fun countDueSurahs(context: Context, memorizedKeys: Collection<String>): Int {
        val surahsWithMemorized = memorizedKeys
            .mapNotNull { it.substringBefore("_").toIntOrNull() }
            .distinct()
        return surahsWithMemorized.count { getSurahReviewStatus(context, it).isDueNow }
    }

    fun normalizeArabicForComparison(raw: String): String {
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            val code = ch.code
            // Skip Quranic diacritics, harakat, tatweel, and ornamental marks
            if (code in 0x064B..0x065F ||
                code == 0x0670 ||
                code == 0x0640 ||
                code in 0x06D6..0x06ED ||
                code == 0x0610 || code in 0x0611..0x061A
            ) {
                continue
            }
            when (ch) {
                'أ', 'إ', 'آ', 'ٱ' -> sb.append('ا')
                'ة' -> sb.append('ه')
                'ى' -> sb.append('ي')
                'ؤ' -> sb.append('و')
                'ئ' -> sb.append('ي')
                else -> {
                    if (ch.isLetter() || ch.isWhitespace()) {
                        sb.append(ch)
                    } else {
                        sb.append(' ')
                    }
                }
            }
        }
        return sb.toString().replace(Regex("\\s+"), " ").trim()
    }

    fun evaluateRecitationAccuracy(
        expectedArabic: String,
        spokenArabic: String
    ): RecitationEvaluation {
        val expectedRawWords = expectedArabic.split(Regex("\\s+")).filter { it.isNotBlank() }
        val expectedNorm = expectedRawWords.map { normalizeArabicForComparison(it) }.filter { it.isNotBlank() }
        val spokenNormSet = normalizeArabicForComparison(spokenArabic)
            .split(" ")
            .filter { it.isNotBlank() }
            .toMutableList()

        if (expectedNorm.isEmpty()) {
            return RecitationEvaluation(0, 0, 0, spokenArabic, emptyList())
        }

        var matched = 0
        val missed = mutableListOf<String>()

        expectedRawWords.forEach { rawWord ->
            val norm = normalizeArabicForComparison(rawWord)
            if (norm.isBlank()) return@forEach
            val exactIdx = spokenNormSet.indexOfFirst { it == norm || (norm.length >= 3 && (it.contains(norm) || norm.contains(it))) }
            if (exactIdx >= 0) {
                matched++
                spokenNormSet.removeAt(exactIdx)
            } else {
                missed.add(rawWord)
            }
        }

        val percent = ((matched.toFloat() / expectedNorm.size.toFloat()) * 100f).toInt().coerceIn(0, 100)
        return RecitationEvaluation(
            accuracyPercent = percent,
            matchedWords = matched,
            totalWords = expectedNorm.size,
            spokenText = spokenArabic,
            missedWords = missed.take(5)
        )
    }
}

/**
 * Curated database of notable Quranic Mutashabihat (similar wording & phrasing alerts)
 * focused on frequently memorized surahs (Juz Amma, Al-Fatihah, Ayat Al-Kursi, Al-Kahf, Ya-Sin, Ar-Rahman, Al-Mulk).
 */
object MutashabihatDatabase {

    private val entries: List<MutashabihaVerse> = listOf(
        MutashabihaVerse(
            surahNumber = 1,
            ayahNumber = 2,
            similarReferenceAr = "الأنعام ٦:٤٥ • الكهف ١٨:١ • سبأ ٣٤:١ • فاطر ٣٥:١",
            similarReferenceEn = "Al-An'am 6:45 • Al-Kahf 18:1 • Saba 34:1 • Fatir 35:1",
            tipAr = "السور الخمس المبدوءة بـ«الحمد لله» في القرآن: الفاتحة، الأنعام، الكهف، سبأ، وفاطر.",
            tipEn = "Five Surahs begin with 'Alhamdulillah': Al-Fatihah, Al-An'am, Al-Kahf, Saba, and Fatir."
        ),
        MutashabihaVerse(
            surahNumber = 2,
            ayahNumber = 255,
            similarReferenceAr = "آل عمران ٣:٢ (ٱللَّهُ لَآ إِلَٰهَ إِلَّا هُوَ ٱلۡحَيُّ ٱلۡقَيُّومُ)",
            similarReferenceEn = "Al-Imran 3:2",
            tipAr = "في البقرة (آية الكرسي) يتلو «الحي القيوم» قولُه «لا تأخذه سنة ولا نوم»، أما في آل عمران ٣:٢ فيتلوه «نزّل عليك الكتاب بالحق».",
            tipEn = "In Ayat Al-Kursi (2:255) 'Al-Hayy Al-Qayyum' is followed by 'La ta'khudhuhu sinatun...', whereas in 3:2 it is followed by 'Nazzala alayka al-kitab'."
        ),
        MutashabihaVerse(
            surahNumber = 18,
            ayahNumber = 1,
            similarReferenceAr = "الأنعام ٦:١ • سبأ ٣٤:١ • فاطر ٣٥:١",
            similarReferenceEn = "Al-An'am 6:1 • Saba 34:1 • Fatir 35:1",
            tipAr = "في الكهف «أنزل على عبده الكتاب ولم يجعل له عوجا»، بينما في الأنعام «خلق السماوات والأرض»، وفي فاطر «فاطر السماوات والأرض».",
            tipEn = "Al-Kahf highlights revealing the Book with no crookedness, distinct from Al-An'am & Fatir."
        ),
        MutashabihaVerse(
            surahNumber = 36,
            ayahNumber = 12,
            similarReferenceAr = "النبأ ٧٨:٢٩ (وَكُلَّ شَيۡءٍ أَحۡصَيۡنَٰهُ كِتَٰبٗا)",
            similarReferenceEn = "An-Naba 78:29",
            tipAr = "في يس: «وكل شيء أحصيناه في إمام مبين»، وفي سورة النبأ: «وكل شيء أحصيناه كتابا».",
            tipEn = "Ya-Sin 36:12 ends with 'fi imamin mubin', while An-Naba 78:29 ends with 'kitaba'."
        ),
        MutashabihaVerse(
            surahNumber = 55,
            ayahNumber = 13,
            similarReferenceAr = "تتكرر ٣١ مرة في سورة الرحمن",
            similarReferenceEn = "Repeated 31 times across Ar-Rahman",
            tipAr = "تُربط فواصل الآيات بسياقها: آيات الخلق، ثم آيات الحساب وجهنم، ثم الجنتين الأوليين، ثم الجنتين الأخريين.",
            tipEn = "Anchor each refrain by its section: Creation -> Reckoning -> First 2 Gardens -> Second 2 Gardens."
        ),
        MutashabihaVerse(
            surahNumber = 67,
            ayahNumber = 23,
            similarReferenceAr = "المؤمنون ٢٣:٧٨ • السجدة ٣٢:٩ • النحل ١٦:٧٨",
            similarReferenceEn = "Al-Mu'minun 23:78 • As-Sajdah 32:9",
            tipAr = "في الملك بالخطاب والربط: «قل هو الذي أنشأكم وجعل لكم السمع والأبصار»، وفي المؤمنون بدون «قل» وبدون «كم» في أنشأ: «وهو الذي أنشأ لكم السمع...».",
            tipEn = "Al-Mulk starts with 'Qul huwa alladhi ansha'akum wa ja'ala lakum...', unlike 23:78 'Wa huwa alladhi ansha'a lakum'."
        ),
        MutashabihaVerse(
            surahNumber = 78,
            ayahNumber = 29,
            similarReferenceAr = "يس ٣٦:١٢ (وَكُلَّ شَيۡءٍ أَحۡصَيۡنَٰهُ فِيٓ إِمَامٖ مُّبِينٖ)",
            similarReferenceEn = "Ya-Sin 36:12",
            tipAr = "في النبأ: «وكل شيء أحصيناه كتابا» بالمنصوب المختصر، وفي يس: «في إمام مبين».",
            tipEn = "An-Naba uses 'kitaba' here, contrasting with 'fi imamin mubin' in Ya-Sin 36:12."
        ),
        MutashabihaVerse(
            surahNumber = 79,
            ayahNumber = 15,
            similarReferenceAr = "طه ٢٠:٩ • البروج ٨٥:١٧ • الغاشية ٨٨:١",
            similarReferenceEn = "Ta-Ha 20:9 • Al-Buruj 85:17 • Al-Ghashiyah 88:1",
            tipAr = "في سورة طه ٢٠:٩ بالواو: «وهل أتاك حديث موسى»، أما في النازعات ٧٩:١٥ فبدون واو: «هل أتاك حديث موسى».",
            tipEn = "Ta-Ha 20:9 begins with 'Wa hal ataka', while An-Nazi'at 79:15 begins directly with 'Hal ataka'."
        ),
        MutashabihaVerse(
            surahNumber = 83,
            ayahNumber = 10,
            similarReferenceAr = "المرسلات ٧٧ (تتكرر ١٠ مرات «ويل يومئذ للمكذبين»)",
            similarReferenceEn = "Al-Mursalat 77 (10 times)",
            tipAr = "انتبه: في المرسلات تتكرر «ويل يومئذ للمكذبين» ١٠ مرات، أما في المطففين فهي موضع واحد فقط عند آية ١٠، ثم يتلوها «الذين يكذبون بيوم الدين».",
            tipEn = "This exact phrase appears 10 times in Al-Mursalat, but only once here at Al-Mutaffifin 83:10."
        ),
        MutashabihaVerse(
            surahNumber = 84,
            ayahNumber = 25,
            similarReferenceAr = "التين ٩٥:٦ • فصلت ٤١:٨",
            similarReferenceEn = "At-Tin 95:6 • Fussilat 41:8",
            tipAr = "في الانشقاق ٨٤:٢٥ والتين ٩٥:٦ بالفاء: «فلهم أجر غير ممنون»، أما في فصلت ٤١:٨ فبدون فاء: «لهم أجر غير ممنون».",
            tipEn = "Al-Inshiqaq 84:25 & At-Tin 95:6 use 'falahum', whereas Fussilat 41:8 uses 'lahum'."
        ),
        MutashabihaVerse(
            surahNumber = 85,
            ayahNumber = 17,
            similarReferenceAr = "النازعات ٧٩:١٥ • الغاشية ٨٨:١ • الذاريات ٥١:٢٤",
            similarReferenceEn = "An-Nazi'at 79:15 • Al-Ghashiyah 88:1",
            tipAr = "مفتتح «هل أتاك حديث...» بدون واو ورد في 4 مواضع: الذاريات (ضيف إبراهيم)، النازعات (موسى)، البروج (الجنود)، الغاشية (الغاشية).",
            tipEn = "Four Surahs ask 'Hal ataka hadithu...' without 'Wa': 51:24, 79:15, 85:17, and 88:1."
        ),
        MutashabihaVerse(
            surahNumber = 88,
            ayahNumber = 1,
            similarReferenceAr = "النازعات ٧٩:١٥ • البروج ٨٥:١٧",
            similarReferenceEn = "An-Nazi'at 79:15 • Al-Buruj 85:17",
            tipAr = "مطلع سورة الغاشية بـ«هل أتاك» بدون واو، ومباشرة بعدها وصف الوجوه الخاشعة ثم الناعمة.",
            tipEn = "Opens directly with 'Hal ataka' without 'Wa', followed by the contrast of faces."
        ),
        MutashabihaVerse(
            surahNumber = 94,
            ayahNumber = 5,
            similarReferenceAr = "الشرح ٩٤:٦ (إِنَّ مَعَ ٱلۡعُسۡرِ يُسۡرٗا)",
            similarReferenceEn = "Ash-Sharh 94:6",
            tipAr = "انتبه في الشرح: الآية الأولى (٥) تبدأ بالفاء «فإن مع العسر يسرا»، والآية الثانية (٦) بدون فاء «إن مع العسر يسرا».",
            tipEn = "Verse 5 starts with 'Fa-inna', while Verse 6 drops the Fa and reads 'Inna'."
        ),
        MutashabihaVerse(
            surahNumber = 95,
            ayahNumber = 6,
            similarReferenceAr = "الانشقاق ٨٤:٢٥ (فَلَهُمۡ أَجۡرٌ غَيۡرُ مَمۡنُونٖ)",
            similarReferenceEn = "Al-Inshiqaq 84:25",
            tipAr = "تتطابق نهاية التين ٩٥:٦ مع الانشقاق ٨٤:٢٥ تماماً: «فَلَهُمْ أَجْرٌ غَيْرُ مَمْنُونٍ».",
            tipEn = "At-Tin 95:6 matches Al-Inshiqaq 84:25 word for word: 'falahum ajrun ghayru mamnun'."
        ),
        MutashabihaVerse(
            surahNumber = 109,
            ayahNumber = 3,
            similarReferenceAr = "الكافرون ١٠٩:٥ (وَلَآ أَنتُمۡ عَٰبِدُونَ مَآ أَعۡبُدُ)",
            similarReferenceEn = "Al-Kafirun 109:5",
            tipAr = "في الكافرون: الآيتان ٣ و٥ متطابقتان تماماً، بينما الآية ٢ «لا أعبد ما تعبدون» والآية ٤ «ولا أنا عابد ما عبدتم» (بالماضي واسم الفاعل).",
            tipEn = "Verses 3 and 5 are identical ('Wa la antum abiduna ma a'bud'), while V2 uses present verb and V4 uses participle + past."
        ),
        MutashabihaVerse(
            surahNumber = 112,
            ayahNumber = 4,
            similarReferenceAr = "الآية ١ (قُلۡ هُوَ ٱللَّهُ أَحَدٌ)",
            similarReferenceEn = "Al-Ikhlas 112:1",
            tipAr = "في أول السورة «أحدٌ» بتنوين الضم مرفوعاً، وفي ختامها «أحدٌ» بعد «كفواً»؛ انتبه لإثبات «له» قبل «كفواً»: «ولم يكن له كفواً أحد».",
            tipEn = "Note the exact word order at the ending: 'Wa lam yakun lahu kufuwan ahad' ('lahu' precedes 'kufuwan')."
        ),
        MutashabihaVerse(
            surahNumber = 114,
            ayahNumber = 1,
            similarReferenceAr = "الفلق ١١٣:١ (قُلۡ أَعُوذُ بِرَبِّ ٱلۡفَلَقِ)",
            similarReferenceEn = "Al-Falaq 113:1",
            tipAr = "في سورة الفلق استعاذة بصفة واحدة (رب الفلق) من أربعة شرور، وفي سورة الناس استعاذة بثلاث صفات (رب الناس، ملك الناس، إله الناس) من شر واحد وهو الوسواس.",
            tipEn = "Al-Falaq seeks refuge in 1 attribute from 4 harms; An-Nas seeks refuge in 3 attributes from 1 harm (the whisperer)."
        )
    )

    private val lookupMap: Map<Pair<Int, Int>, MutashabihaVerse> =
        entries.associateBy { it.surahNumber to it.ayahNumber }

    fun getForAyah(surahNumber: Int, ayahNumber: Int): MutashabihaVerse? {
        return lookupMap[surahNumber to ayahNumber]
    }

    fun getAllForSurah(surahNumber: Int): List<MutashabihaVerse> {
        return entries.filter { it.surahNumber == surahNumber }
    }
}

