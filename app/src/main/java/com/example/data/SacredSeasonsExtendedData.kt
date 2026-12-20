package com.example.data

import com.example.model.AppSettings
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import kotlin.math.ceil

data class RamadanKhatmahSyncStatus(
    val currentMushafPage: Int,
    val totalTargetPages: Int,
    val pagesPerDay: Int,
    val pagesPerPrayer: Int,
    val completionPercent: Int,
    val expectedPageForDay: Int,
    val pagesDeltaFromSchedule: Int,
    val nextPageToOpen: Int
)

data class ZakatFidyahCalculation(
    val familyMembers: Int,
    val saValuePerPerson: Double,
    val zakatTotal: Double,
    val fidyahDays: Int,
    val fidyahPerDay: Double,
    val fidyahTotal: Double,
    val combinedTotal: Double
)

data class QadaSchedulePlan(
    val remainingDays: Int,
    val selectedWeekdays: Set<Int>,
    val nextFastingDates: List<LocalDate>,
    val estimatedCompletionDate: LocalDate?,
    val weeksNeeded: Int
)

data class FastingEveAlertInfo(
    val titleAr: String,
    val bodyAr: String,
    val categoryTag: String,
    val isHighPriority: Boolean = false
)

data class FastingFiqhQuestion(
    val id: String,
    val categoryAr: String,
    val questionAr: String,
    val answerAr: String,
    val referenceAr: String
)

data class SeasonalGreetingTemplate(
    val id: String,
    val occasionBadgeAr: String,
    val titleAr: String,
    val bodyAr: String,
    val footerAr: String
)

data class LaylatAlQadrDeed(
    val id: String,
    val titleAr: String,
    val detailAr: String
)

data class RamadanHarvestSummary(
    val hijriYear: Int,
    val fastedDays: Int,
    val taraweehNights: Int,
    val tahajjudNights: Int,
    val khatmahPercent: Int,
    val sadaqahDays: Int,
    val qadrCounterCount: Int,
    val overallScorePercent: Int,
    val badgeTitleAr: String,
    val shareCardBodyAr: String
)

data class LaylatAlQadrPhase(
    val id: String,
    val timeWindowAr: String,
    val titleAr: String,
    val guidanceAr: String
)

data class UpcomingWhiteDay(
    val hijriDay: Int,
    val gregorianDate: LocalDate,
    val gregorianLabelAr: String,
    val weekdayNameAr: String
)

data class UpcomingWhiteDaysBundle(
    val hijriYear: Int,
    val hijriMonth: Int,
    val hijriMonthNameAr: String,
    val days: List<UpcomingWhiteDay>
)

data class DhulHijjahDayPlan(
    val dayNumber: Int,
    val titleAr: String,
    val primaryDeedAr: String,
    val isArafah: Boolean = false,
    val isEid: Boolean = false
)

data class ArafahGoldenWindowStatus(
    val isInsideWindow: Boolean,
    val isBeforeWindow: Boolean,
    val minutesRemainingOrUntil: Long,
    val progressFraction: Float,
    val statusLabelAr: String
)

data class SacredMonthPosterEntry(
    val hijriMonthNumber: Int,
    val hijriYear: Int,
    val nameAr: String,
    val badgeAr: String,
    val gregorianStartAr: String,
    val gregorianRangeAr: String,
    val keyFastingDaysAr: String,
    val virtueShortAr: String,
    val isCurrentMonth: Boolean
)

data class SacredMilestonePosterDate(
    val titleAr: String,
    val hijriDateAr: String,
    val gregorianDateAr: String,
    val weekdayAr: String
)

data class SacredMonthsPosterBundle(
    val hijriYear: Int,
    val months: List<SacredMonthPosterEntry>,
    val keyMilestones: List<SacredMilestonePosterDate>
)

object SacredSeasonsExtendedData {

    private const val TOTAL_MUSHAF_PAGES = 604

    fun parseWeekdaysCsv(csv: String): Set<Int> {
        return csv.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..7 }
            .toSet()
    }

    fun formatWeekdaysCsv(days: Set<Int>): String {
        return days.filter { it in 1..7 }.sorted().joinToString(",")
    }

    fun weekdayNameAr(isoDayOfWeek: Int): String = when (isoDayOfWeek) {
        1 -> "الإثنين"
        2 -> "الثلاثاء"
        3 -> "الأربعاء"
        4 -> "الخميس"
        5 -> "الجمعة"
        6 -> "السبت"
        7 -> "الأحد"
        else -> "الإثنين"
    }

    fun weekdayShortAr(isoDayOfWeek: Int): String = when (isoDayOfWeek) {
        1 -> "إثنين"
        2 -> "ثلاثاء"
        3 -> "أربعاء"
        4 -> "خميس"
        5 -> "جمعة"
        6 -> "سبت"
        7 -> "أحد"
        else -> "إثنين"
    }

    /**
     * Computes live Ramadan Khatmah progress synchronized directly with the user's real Medina Mushaf page.
     */
    fun calculateRamadanKhatmahProgress(
        currentMushafPage: Int,
        targetKhatmahCount: Int,
        ramadanDayNumber: Int,
        completedKhatmahsInRamadan: Int = 0
    ): RamadanKhatmahSyncStatus {
        val safeTarget = targetKhatmahCount.coerceIn(1, 3)
        val safePage = currentMushafPage.coerceIn(1, TOTAL_MUSHAF_PAGES)
        val safeDay = ramadanDayNumber.coerceIn(1, 30)

        val totalTargetPages = TOTAL_MUSHAF_PAGES * safeTarget
        val pagesPerDay = safeTarget * 20
        val pagesPerPrayer = safeTarget * 4

        val totalPagesRead = (completedKhatmahsInRamadan.coerceAtLeast(0) * TOTAL_MUSHAF_PAGES + safePage)
            .coerceIn(1, totalTargetPages)
        val completionPercent = ((totalPagesRead.toFloat() / totalTargetPages.toFloat()) * 100f)
            .toInt()
            .coerceIn(0, 100)

        val expectedTotalPages = (safeDay * pagesPerDay).coerceAtMost(totalTargetPages)
        val expectedPageInCycle = (((expectedTotalPages - 1) % TOTAL_MUSHAF_PAGES) + 1).coerceIn(1, TOTAL_MUSHAF_PAGES)
        val delta = totalPagesRead - expectedTotalPages

        return RamadanKhatmahSyncStatus(
            currentMushafPage = safePage,
            totalTargetPages = totalTargetPages,
            pagesPerDay = pagesPerDay,
            pagesPerPrayer = pagesPerPrayer,
            completionPercent = completionPercent,
            expectedPageForDay = expectedPageInCycle,
            pagesDeltaFromSchedule = delta,
            nextPageToOpen = safePage
        )
    }

    /**
     * Pure calculator for Zakat al-Fitr and Fasting Fidyah totals.
     */
    fun calculateZakatAndFidyah(
        familyMembers: Int,
        saValuePerPerson: Double,
        fidyahDays: Int,
        fidyahPerDay: Double
    ): ZakatFidyahCalculation {
        val safeMembers = familyMembers.coerceIn(0, 50)
        val safeSa = saValuePerPerson.coerceAtLeast(0.0)
        val safeFidyahDays = fidyahDays.coerceIn(0, 365)
        val safeFidyahUnit = fidyahPerDay.coerceAtLeast(0.0)

        val zakatTotal = safeMembers * safeSa
        val fidyahTotal = safeFidyahDays * safeFidyahUnit

        return ZakatFidyahCalculation(
            familyMembers = safeMembers,
            saValuePerPerson = safeSa,
            zakatTotal = zakatTotal,
            fidyahDays = safeFidyahDays,
            fidyahPerDay = safeFidyahUnit,
            fidyahTotal = fidyahTotal,
            combinedTotal = zakatTotal + fidyahTotal
        )
    }

    /**
     * Builds a practical weekly Qada repayment schedule starting from [startDate].
     * Skips days on which fasting is forbidden (Eid al-Fitr 1 Shawwal, Eid al-Adha & Tashreeq 10-13 Dhul-Hijjah)
     * as well as Ramadan days (month 9).
     */
    fun calculateQadaSchedule(
        remainingDays: Int,
        selectedIsoWeekdays: Set<Int>,
        startDate: LocalDate,
        hijriOffsetDays: Int = 0
    ): QadaSchedulePlan {
        val safeRemaining = remainingDays.coerceIn(0, 60)
        val validWeekdays = selectedIsoWeekdays.filter { it in 1..7 }.toSet()
        if (safeRemaining == 0 || validWeekdays.isEmpty()) {
            return QadaSchedulePlan(
                remainingDays = safeRemaining,
                selectedWeekdays = validWeekdays,
                nextFastingDates = emptyList(),
                estimatedCompletionDate = null,
                weeksNeeded = 0
            )
        }

        val plannedDates = mutableListOf<LocalDate>()
        var cursor = startDate.plusDays(1)
        var safetySteps = 0
        while (plannedDates.size < safeRemaining && safetySteps < 450) {
            safetySteps++
            if (cursor.dayOfWeek.value in validWeekdays && !isRamadanOrForbiddenFastingDate(cursor, hijriOffsetDays)) {
                plannedDates.add(cursor)
            }
            cursor = cursor.plusDays(1)
        }

        val weeksNeeded = ceil(safeRemaining.toDouble() / validWeekdays.size.toDouble()).toInt().coerceAtLeast(1)
        return QadaSchedulePlan(
            remainingDays = safeRemaining,
            selectedWeekdays = validWeekdays,
            nextFastingDates = plannedDates.take(6),
            estimatedCompletionDate = plannedDates.lastOrNull(),
            weeksNeeded = weeksNeeded
        )
    }

    fun getHijriTripleForDate(date: LocalDate, hijriOffsetDays: Int = 0): Triple<Int, Int, Int> {
        return com.example.calculator.HijriCalendarHelper.getHijriTripleOneBased(date, hijriOffsetDays)
    }

    fun isForbiddenFastingHijri(hMonth: Int, hDay: Int): Boolean {
        return (hMonth == 10 && hDay == 1) || (hMonth == 12 && hDay in 10..13)
    }

    private fun isRamadanOrForbiddenFastingDate(date: LocalDate, hijriOffsetDays: Int): Boolean {
        val (_, hMonth, hDay) = getHijriTripleForDate(date, hijriOffsetDays)
        return hMonth == 9 || isForbiddenFastingHijri(hMonth, hDay)
    }

    /**
     * Resolves whether tonight (the evening BEFORE [tomorrowDate]) should trigger a smart
     * Eve-of-Fasting, Odd-Night, Zakat al-Fitr, or Qada Plan reminder.
     */
    fun resolveUpcomingFastingEveAlert(
        tomorrowDate: LocalDate,
        settings: AppSettings,
        remainingQadaDays: Int,
        hijriOffsetDays: Int = settings.hijriDateOffset
    ): FastingEveAlertInfo? {
        val (_, hMonth, hDay) = getHijriTripleForDate(tomorrowDate, hijriOffsetDays)
        val tomorrowDow = tomorrowDate.dayOfWeek

        // 1. Inside Ramadan: Odd Nights of Last 10 (evening entering 21, 23, 25, 27, 29) & Zakat al-Fitr deadline
        if (hMonth == 9) {
            val isOddLastTen = hDay in setOf(21, 23, 25, 27, 29)
            if (settings.isZakatFitrReminderEnabled && (hDay == 28 || hDay == 29)) {
                val oddNote = if (isOddLastTen) " • والليلة ليلة $hDay رمضان الوترية المباركة!" else ""
                return FastingEveAlertInfo(
                    titleAr = "🌾 تذكير إخراج زكاة الفطر قبل صلاة العيد",
                    bodyAr = "بادر بإخراج زكاة الفطر عنك وعمن تعول قبل صلاة العيد لتُقبل زكاةً وطهرةً للصائم$oddNote",
                    categoryTag = "ZAKAT_FITR",
                    isHighPriority = true
                )
            }
            if (isOddLastTen && settings.isFastingEveReminderEnabled) {
                return FastingEveAlertInfo(
                    titleAr = "✨ الليلة ليلة $hDay رمضان (ليلة وترية يُرجى فيها ليلة القدر)",
                    bodyAr = "أحيِ ليلتك بالقيام والقرآن وأكثر من: «اللهم إنك عفو تحب العفو فاعف عني»",
                    categoryTag = "LAYLAT_QADR_ODD",
                    isHighPriority = true
                )
            }
            return null
        }

        // Never remind to fast on Eid al-Fitr or Eid al-Adha / Tashreeq days
        if (isForbiddenFastingHijri(hMonth, hDay)) {
            return null
        }

        val reasons = mutableListOf<String>()
        var highPriority = false
        var tag = "FASTING_EVE"

        if (settings.isFastingEveReminderEnabled && settings.isSacredMonthsFastingReminderEnabled) {
            if (settings.fastingEveSacredAndShawwal) {
                when {
                    hMonth == 12 && hDay == 9 -> {
                        reasons.add("غداً يوم عرفة المبارك (٩ ذو الحجة) — يكفّر السنة الماضية والباقية")
                        highPriority = true
                        tag = "ARAFAH"
                    }
                    hMonth == 12 && hDay in 1..8 -> {
                        reasons.add("غداً اليوم $hDay من عشر ذي الحجة المباركة (أعظم أيام الدنيا)")
                        highPriority = true
                        tag = "DHUL_HIJJAH"
                    }
                    hMonth == 1 && hDay == 10 -> {
                        reasons.add("غداً يوم عاشوراء (١٠ محرم) — يكفّر السنة الماضية")
                        highPriority = true
                        tag = "ASHURA"
                    }
                    hMonth == 1 && hDay == 9 -> {
                        reasons.add("غداً يوم تاسوعاء (٩ محرم) — سنة مؤكدة قبل عاشوراء")
                        highPriority = true
                        tag = "TASUA"
                    }
                    hMonth == 10 && hDay in 2..29 && (tomorrowDow == DayOfWeek.MONDAY || tomorrowDow == DayOfWeek.THURSDAY) -> {
                        reasons.add("فرصة لصيام يوم من ست شوال مع سنة ${weekdayNameAr(tomorrowDow.value)}")
                        tag = "SHAWWAL"
                    }
                }
            }

            if (settings.fastingEveWhiteDays && hDay in 13..15) {
                val monthName = SacredSeasonsDatabase.hijriMonthNamesAr.getOrElse(hMonth - 1) { "" }
                reasons.add("غداً من الأيام البيض ($hDay $monthName) — كصيام الدهر")
                if (tag == "FASTING_EVE") tag = "WHITE_DAYS"
            }

            if (settings.fastingEveMonThu && (tomorrowDow == DayOfWeek.MONDAY || tomorrowDow == DayOfWeek.THURSDAY)) {
                if (reasons.none { it.contains("ست شوال") }) {
                    reasons.add("غداً يوم ${weekdayNameAr(tomorrowDow.value)} (تُعرض فيه الأعمال على الله)")
                }
                if (tag == "FASTING_EVE") tag = "MON_THU"
            }
        }

        // Weekly Qada Repayment Plan
        if (settings.isQadaPlanReminderEnabled && remainingQadaDays > 0) {
            val plannedWeekdays = parseWeekdaysCsv(settings.qadaPlanWeekdaysCsv)
            if (tomorrowDow.value in plannedWeekdays) {
                reasons.add("موعد صيام يوم قضاء ضمن خطتك الأسبوعية (المتبقي عليك: $remainingQadaDays يوم)")
                highPriority = true
                if (tag == "FASTING_EVE") tag = "QADA_PLAN"
            }
        }

        if (reasons.isEmpty()) return null

        val title = when {
            tag == "ARAFAH" -> "🕋 تذكير ليلة يوم عرفة المبارك"
            tag == "ASHURA" -> "🌾 تذكير ليلة يوم عاشوراء"
            tag == "TASUA" -> "🌾 تذكير ليلة يوم تاسوعاء"
            tag == "QADA_PLAN" -> "🌙 تذكير ليلة صيام القضاء"
            else -> "🌙 تذكير ليلة الصيام — بيّت النية واستعد للسحور"
        }

        val body = reasons.joinToString(" • ") + " — لا تنسَ تبييت النية والسحور قبل الفجر."
        return FastingEveAlertInfo(
            titleAr = title,
            bodyAr = body,
            categoryTag = tag,
            isHighPriority = highPriority
        )
    }

    val LAYLAT_AL_QADR_CHECKLIST: List<LaylatAlQadrDeed> = listOf(
        LaylatAlQadrDeed("taraweeh", "صلاة التراويح والتهجد", "قيام الليل مع الإمام أو منفرداً بخشوع وطمأنينة"),
        LaylatAlQadrDeed("afw_dua", "الإكثار من دعاء ليلة القدر", "«اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي»"),
        LaylatAlQadrDeed("quran_wird", "تلاوة ورد القرآن الكريم", "قراءة جزء على الأقل وتدبر آيات الرحمة والقدر"),
        LaylatAlQadrDeed("secret_sadaqah", "صدقة ليلية ولو يسيرة", "إن وافقت ليلة القدر كانت كصدقة كل يوم لأكثر من ٨٣ عاماً"),
        LaylatAlQadrDeed("istighfar_sahar", "الاستغفار بالأسحار قبل الفجر", "﴿وَبِالْأَسْحَارِ هُمْ يَسْتَغْفِرُونَ﴾ وصلة الرحم والدعاء للوالدين")
    )

    val LAYLAT_AL_QADR_DUAS: List<Pair<String, String>> = listOf(
        "أعظم دعاء ليلة القدر" to "«اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي»",
        "دعاء العتق من النار" to "«اللَّهُمَّ أَعْتِقْ رِقَابَنَا وَرِقَابَ آبَائِنَا وَأُمَّهَاتِنَا مِنَ النَّارِ»",
        "دعاء جوامع الخير" to "«اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنَ الْخَيْرِ كُلِّهِ عَاجِلِهِ وَآجِلِهِ مَا عَلِمْتُ مِنْهُ وَمَا لَمْ أَعْلَمْ»"
    )

    val FASTING_FIQH_QA_LIST: List<FastingFiqhQuestion> = listOf(
        FastingFiqhQuestion(
            id = "qada_before_shawwal",
            categoryAr = "القضاء وست شوال",
            questionAr = "هل أبدأ بصيام القضاء أم بست من شوال؟ وهل يصح الجمع بينهما؟",
            answerAr = "الأحوط والأفضل تقديم قضاء رمضان أولاً ليصدق عليك قوله ﷺ «من صام رمضان ثم أتبعه ستاً من شوال» فيتحقق الأجر الكامل. ولا يُجزئ تشريك نية القضاء مع الست في يوم واحد عند جمهور العلماء، بل يُفرد كل منهما بنية مستقلة.",
            referenceAr = "فقه الصيام الميسر • دار الإفتاء واللجنة الدائمة"
        ),
        FastingFiqhQuestion(
            id = "qada_delay",
            categoryAr = "أحكام القضاء",
            questionAr = "ما حكم من أفطر أياماً في رمضان بعذر؟ وهل يجب التتابع في قضائها؟",
            answerAr = "يجب قضاء عدد الأيام التي أفطرها قبل دخول رمضان التالي، ولا يُشترط التتابع في القضاء، فيجوز صيامها متفرقة كالإثنين والخميس أو متتابعة حسب الاستطاعة.",
            referenceAr = "﴿فَعِدَّةٌ مِّنْ أَيَّامٍ أُخَرَ﴾ [البقرة: ١٨٤]"
        ),
        FastingFiqhQuestion(
            id = "non_invalidators",
            categoryAr = "المفطرات",
            questionAr = "ما الأمور الشائعة التي لا تُفسد الصيام؟",
            answerAr = "لا يُفسد الصيام: الأكل أو الشرب ناسياً، السواك ومعجون الأسنان دون ابتلاع، قطرة العين والأذن، بخاخ الربو عند كثير من المعاصرين للحاجة، سحب عينة الدم للتحاليل، والحقن غير المغذية (العضلية والوريدية العلاجية).",
            referenceAr = "المجامع الفقهية المعاصرة"
        ),
        FastingFiqhQuestion(
            id = "zakat_fitr_rules",
            categoryAr = "زكاة الفطر",
            questionAr = "متى يجب إخراج زكاة الفطر وما مقدارها الشرعي؟",
            answerAr = "تجب بغروب شمس آخر يوم من رمضان، ويجوز تعجيلها قبل العيد بيوم أو يومين، وأفضل وقتها قبل صلاة العيد ولا يجوز تأخيرها عن صلاة العيد بغير عذر. ومقدارها صاع من غالب قوت البلد (نحو ٢.٥ إلى ٣ كجم) أو قيمتها نقداً عند من أجازه لمصلحة الفقير.",
            referenceAr = "حديث ابن عمر رضي الله عنهما (متفق عليه)"
        ),
        FastingFiqhQuestion(
            id = "fidyah_rules",
            categoryAr = "الفدية",
            questionAr = "على من تجب فدية الصيام؟",
            answerAr = "تجب على الشيخ الكبير العاجز عن الصيام والمريض مرضاً مزمناً لا يُرجى برؤه؛ فيُطعم عن كل يوم أفطره مسكيناً واحداً (وجبة مشبعة من أوسط طعام الأهل أو نصف صاع من قوت البلد)، ولا قضاء عليه.",
            referenceAr = "﴿وَعَلَى الَّذِينَ يُطِيقُونَهُ فِدْيَةٌ طَعَامُ مِسْكِينٍ﴾"
        ),
        FastingFiqhQuestion(
            id = "forbidden_fasting_days",
            categoryAr = "أيام يُنهى عن صيامها",
            questionAr = "ما الأيام التي يحرم صيامها في العام الهجري؟",
            answerAr = "يحرم صيام يوم عيد الفطر (١ شوال)، ويوم عيد الأضحى (١٠ ذو الحجة)، وأيام التشريق الثلاثة (١١، ١٢، ١٣ ذو الحجة) إلا للمتمتع والقارن الذي لم يجد الهدي؛ فهي أيام أكل وشرب وذكر لله.",
            referenceAr = "صحيح مسلم"
        ),
        FastingFiqhQuestion(
            id = "udhiyah_etiquette",
            categoryAr = "عشر ذي الحجة",
            questionAr = "ما آداب من أراد الأضحية مع دخول شهر ذي الحجة؟",
            answerAr = "يُسن لمن أراد أن يُضحي إذا دخلت العشر من ذي الحجة ألا يأخذ من شعره ولا من أظفاره ولا من بشرته شيئاً حتى يذبح أضحيته يوم العيد أو أيام التشريق، مع الإكثار من التكبير والتهليل.",
            referenceAr = "حديث أم سلمة رضي الله عنها (رواه مسلم)"
        ),
        FastingFiqhQuestion(
            id = "sacred_months_sunnah",
            categoryAr = "الأشهر الحرم",
            questionAr = "كيف نُعظّم الأشهر الحرم الأربعة عملياً؟",
            answerAr = "بتجنب الظلم والمعاصي لقوله تعالى ﴿فَلَا تَظْلِمُوا فِيهِنَّ أَنفُسَكُمْ﴾، والإكثار من صيام شهر المحرم ويوم عاشوراء، واغتنام عشر ذي الحجة ويوم عرفة، والمواظبة على الأيام البيض والإثنين والخميس دون تخصيص عبادات مبتدعة لم تثبت.",
            referenceAr = "تفسير ابن كثير • سورة التوبة ٣٦"
        )
    )

    val SEASONAL_GREETING_TEMPLATES: List<SeasonalGreetingTemplate> = listOf(
        SeasonalGreetingTemplate(
            id = "greet_ramadan",
            occasionBadgeAr = "تهنئة رمضان 🌙",
            titleAr = "مبارك عليكم شهر رمضان الكريم",
            bodyAr = "أهلّه الله عليكم بالأمن والإيمان، والسلامة والإسلام، وأعاننا وإياكم فيه على الصيام والقيام وتلاوة القرآن، وتقبل الله منا ومنكم صالح الأعمال.",
            footerAr = "رمضان مبارك • تطبيق مؤذن عمر"
        ),
        SeasonalGreetingTemplate(
            id = "greet_laylat_qadr",
            occasionBadgeAr = "العشر الأواخر ✨",
            titleAr = "نفحات العشر الأواخر وليلة القدر",
            bodyAr = "«اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي»\nأسأل الله أن يبلغكم ليلة القدر ويكتب لكم فيها العتق من النار والقبول والرحمة والبركة.",
            footerAr = "العشر الأواخر • تطبيق مؤذن عمر"
        ),
        SeasonalGreetingTemplate(
            id = "greet_eid_fitr",
            occasionBadgeAr = "عيد الفطر 🎊",
            titleAr = "تقبل الله منا ومنكم • عيد فطر مبارك",
            bodyAr = "تقبّل الله طاعتكم وصيامكم وقيامكم، وأعاد الله عليكم العيد باليُمن والخير والبركات، وكل عام وأنتم ومن تحبون بألف خير.",
            footerAr = "عيد فطر سعيد • تطبيق مؤذن عمر"
        ),
        SeasonalGreetingTemplate(
            id = "greet_dhul_hijjah",
            occasionBadgeAr = "عشر ذي الحجة 🕋",
            titleAr = "مبارك عليكم أعظم أيام الدنيا",
            bodyAr = "الله أكبر الله أكبر الله أكبر، لا إله إلا الله، الله أكبر الله أكبر ولله الحمد.\nبارك الله لكم في عشر ذي الحجة ويوم عرفة، وكتب لكم فيها أوفر النصيب من القبول والغفران.",
            footerAr = "عشر ذي الحجة • تطبيق مؤذن عمر"
        ),
        SeasonalGreetingTemplate(
            id = "greet_eid_adha",
            occasionBadgeAr = "عيد الأضحى 🐑",
            titleAr = "عيد أضحى مبارك • تقبل الله منا ومنكم",
            bodyAr = "أسأل الله أن يتقبل ضحاياكم وطاعاتكم، وأن يرزقنا وإياكم حج بيته الحرام، ويجعل أيامكم كلها أعياداً ومسرات وبركة.",
            footerAr = "عيد أضحى مبارك • تطبيق مؤذن عمر"
        ),
        SeasonalGreetingTemplate(
            id = "greet_sacred_months",
            occasionBadgeAr = "الأشهر الحرم 🌾",
            titleAr = "نفحات الأشهر الحرم المباركة",
            bodyAr = "﴿ذَٰلِكَ وَمَن يُعَظِّمْ شَعَائِرَ اللَّهِ فَإِنَّهَا مِن تَقْوَى الْقُلُوبِ﴾\nاللهم بارك لنا في الأشهر الحرم، ووفقنا فيها لصالح الأعمال، واكتب لنا الخير والسكينة والبركة.",
            footerAr = "الأشهر الحرم • تطبيق مؤذن عمر"
        )
    )

    val GREGORIAN_MONTHS_SHORT_AR: List<String> = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    fun formatGregorianDayMonthAr(date: LocalDate): String {
        val monthName = GREGORIAN_MONTHS_SHORT_AR.getOrElse(date.monthValue - 1) { "${date.monthValue}" }
        return "${date.dayOfMonth} $monthName"
    }

    /**
     * Resolves the real Hijri year & exact Gregorian start date of 1 Ramadan
     * (current Ramadan if inside month 9, otherwise the nearest upcoming Ramadan).
     */
    fun resolveRamadanStartDate(today: LocalDate, hijriOffsetDays: Int = 0): Pair<Int, LocalDate> {
        return try {
            val (curYear, curMonth, _) = getHijriTripleForDate(today, hijriOffsetDays)
            val targetRamadanYear = if (curMonth <= 9) curYear else curYear + 1
            val gregStart = com.example.calculator.HijriCalendarHelper.toGregorianDate(
                hijriYear = targetRamadanYear,
                hijriMonth1Based = 9,
                hijriDay = 1,
                offsetDays = hijriOffsetDays
            )
            targetRamadanYear to gregStart
        } catch (_: Throwable) {
            1448 to today
        }
    }

    /**
     * Generates a complete Hijri-month prayer & Imsakiya schedule (29 or 30 days)
     * for any city and any Hijri month (1..12) in THAT city's exact local timezone
     * without mutating the user's active location.
     */
    fun buildHijriMonthImsakiyaRows(
        hijriYear: Int,
        hijriMonth1Based: Int,
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        settings: AppSettings,
        imsakMinutesOverride: Int = settings.imsakMinutesBeforeFajr,
        isArabic: Boolean = true,
        countryEn: String = "",
        isExternalCity: Boolean = false
    ): List<com.example.util.ImsakiyaExportRow> {
        val safeMonth = hijriMonth1Based.coerceIn(1, 12)
        val monthLength = com.example.calculator.HijriCalendarHelper.getHijriMonthLength(hijriYear, safeMonth)
        val monthStart = com.example.calculator.HijriCalendarHelper.toGregorianDate(
            hijriYear = hijriYear,
            hijriMonth1Based = safeMonth,
            hijriDay = 1,
            offsetDays = settings.hijriDateOffset
        )
        val resolvedTimeZoneId = CityDatabase.resolveReliableTimeZoneId(
            timeZoneId = timeZoneId,
            latitude = latitude,
            longitude = longitude
        )
        val resolvedMethod = if (isExternalCity && countryEn.isNotBlank()) {
            CityDatabase.resolveDefaultCalculationMethod(countryEn, settings.calculationMethod)
        } else {
            settings.calculationMethod
        }
        val effectiveSettings = if (isExternalCity) {
            settings.copy(
                calculationMethod = resolvedMethod,
                imsakMinutesBeforeFajr = imsakMinutesOverride.coerceIn(0, 60),
                fajrOffset = 0,
                dhuhrOffset = 0,
                asrOffset = 0,
                maghribOffset = 0,
                ishaOffset = 0,
                customLatitude = latitude,
                customLongitude = longitude,
                customTimeZoneId = resolvedTimeZoneId
            )
        } else {
            settings.copy(imsakMinutesBeforeFajr = imsakMinutesOverride.coerceIn(0, 60))
        }

        fun fmtShortAmPm(t: LocalTime): String {
            val h12 = if (t.hour % 12 == 0) 12 else t.hour % 12
            val suffix = if (t.hour < 12) "ص" else "م"
            return String.format(java.util.Locale.US, "%02d:%02d %s", h12, t.minute, suffix)
        }

        return (1..monthLength).map { dayNumber ->
            val date = monthStart.plusDays((dayNumber - 1).toLong())
            val sched = com.example.calculator.PrayerTimeCalculator.calculatePrayerTimes(
                date = date,
                latitude = latitude,
                longitude = longitude,
                timeZoneId = resolvedTimeZoneId,
                settings = effectiveSettings
            )
            fun prayerTimeStr(type: com.example.model.PrayerType, fallback: String): String {
                return sched.prayers.find { it.type == type }?.getFormattedTime(false, isArabic) ?: fallback
            }
            com.example.util.ImsakiyaExportRow(
                dayNumber = dayNumber,
                gregorianDateAr = formatGregorianDayMonthAr(date),
                weekdayShortAr = weekdayShortAr(date.dayOfWeek.value),
                imsakTimeAr = if (safeMonth == 9) fmtShortAmPm(sched.imsakTime) else "",
                fajrTimeAr = prayerTimeStr(com.example.model.PrayerType.FAJR, "04:30 ص"),
                sunriseTimeAr = prayerTimeStr(com.example.model.PrayerType.SUNRISE, "05:55 ص"),
                dhuhrTimeAr = prayerTimeStr(com.example.model.PrayerType.DHUHR, "12:00 م"),
                asrTimeAr = prayerTimeStr(com.example.model.PrayerType.ASR, "03:20 م"),
                maghribTimeAr = prayerTimeStr(com.example.model.PrayerType.MAGHRIB, "06:00 م"),
                ishaTimeAr = prayerTimeStr(com.example.model.PrayerType.ISHA, "07:20 م"),
                isOddLastTen = safeMonth == 9 && dayNumber >= 21 && dayNumber % 2 == 1
            )
        }
    }

    /**
     * Computes a shareable Ramadan Harvest summary from all live user progress inside the Oasis.
     */
    fun computeRamadanHarvest(
        hijriYear: Int,
        fastedDays: Int,
        taraweehNights: Int,
        tahajjudNights: Int,
        khatmahPercent: Int,
        sadaqahDays: Int,
        qadrCounterCount: Int
    ): RamadanHarvestSummary {
        val safeFasted = fastedDays.coerceIn(0, 30)
        val safeTaraweeh = taraweehNights.coerceIn(0, 30)
        val safeTahajjud = tahajjudNights.coerceIn(0, 10)
        val safeKhatmah = khatmahPercent.coerceIn(0, 100)
        val safeSadaqah = sadaqahDays.coerceIn(0, 30)
        val safeCounter = qadrCounterCount.coerceAtLeast(0)

        val score = (
            (safeFasted / 30f) * 30f +
                (safeTaraweeh / 30f) * 20f +
                (safeTahajjud / 10f) * 15f +
                (safeKhatmah / 100f) * 20f +
                (safeSadaqah / 30f) * 15f
            ).toInt().coerceIn(0, 100)

        val badge = when {
            score >= 85 -> "🏆 همة إيمانية عالية في رمضان"
            score >= 60 -> "🌟 إنجاز رمضاني مبارك ومتصاعد"
            score >= 30 -> "🌙 بداية طيبة على طريق الطاعة"
            else -> "✨ انطلاقة جديدة لاغتنام نفحات الشهر"
        }

        val shareBody = buildString {
            append("حصادي في شهر رمضان المبارك $hijriYear هـ:\n\n")
            append("• أيام الصيام: $safeFasted من ٣٠ يوماً\n")
            append("• ليالي التراويح: $safeTaraweeh ليلة | التهجد: $safeTahajjud ليالٍ\n")
            append("• إنجاز ختمة القرآن: $safeKhatmah%\n")
            append("• أيام الصدقة اليومية: $safeSadaqah يوماً\n")
            if (safeCounter > 0) {
                append("• دعاء ليلة القدر والاستغفار بالأسحار: $safeCounter مرة\n")
            }
            append("\nتقبّل الله منا ومنكم صالح الأعمال 🌙")
        }

        return RamadanHarvestSummary(
            hijriYear = hijriYear,
            fastedDays = safeFasted,
            taraweehNights = safeTaraweeh,
            tahajjudNights = safeTahajjud,
            khatmahPercent = safeKhatmah,
            sadaqahDays = safeSadaqah,
            qadrCounterCount = safeCounter,
            overallScorePercent = score,
            badgeTitleAr = badge,
            shareCardBodyAr = shareBody
        )
    }

    /**
     * Resolves the 3 upcoming White Days (13, 14, 15) with exact Gregorian dates.
     */
    fun resolveUpcomingWhiteDays(today: LocalDate, hijriOffsetDays: Int = 0): UpcomingWhiteDaysBundle {
        return try {
            val (curYear, curMonth, curDay) = getHijriTripleForDate(today, hijriOffsetDays)
            var targetYear = curYear
            var targetMonth = curMonth
            if (curDay > 15) {
                if (curMonth == 12) {
                    targetYear += 1
                    targetMonth = 1
                } else {
                    targetMonth += 1
                }
            }
            // Skip Ramadan (month 9) because all of Ramadan is obligatory fasting
            if (targetMonth == 9) {
                targetMonth = 10
            }
            val monthName = SacredSeasonsDatabase.hijriMonthNamesAr.getOrElse(targetMonth - 1) { "محرم" }
            val days = listOf(13, 14, 15).map { d ->
                val gDate = com.example.calculator.HijriCalendarHelper.toGregorianDate(
                    hijriYear = targetYear,
                    hijriMonth1Based = targetMonth,
                    hijriDay = d,
                    offsetDays = hijriOffsetDays
                )
                UpcomingWhiteDay(
                    hijriDay = d,
                    gregorianDate = gDate,
                    gregorianLabelAr = formatGregorianDayMonthAr(gDate),
                    weekdayNameAr = weekdayNameAr(gDate.dayOfWeek.value)
                )
            }
            UpcomingWhiteDaysBundle(
                hijriYear = targetYear,
                hijriMonth = targetMonth,
                hijriMonthNameAr = monthName,
                days = days
            )
        } catch (_: Throwable) {
            UpcomingWhiteDaysBundle(
                hijriYear = 1448,
                hijriMonth = 1,
                hijriMonthNameAr = "محرم",
                days = emptyList()
            )
        }
    }

    /**
     * Determines whether the 5-minute pre-Imsak water & intention reminder should fire on [date].
     */
    fun shouldTriggerPreImsakReminder(
        date: LocalDate,
        settings: AppSettings,
        remainingQadaDays: Int,
        hijriOffsetDays: Int = settings.hijriDateOffset
    ): Boolean {
        if (!settings.isPreImsakReminderEnabled) return false
        val (_, hMonth, hDay) = getHijriTripleForDate(date, hijriOffsetDays)
        if (hMonth == 9) return true
        if (isForbiddenFastingHijri(hMonth, hDay)) return false
        val dow = date.dayOfWeek
        val isWhiteDay = settings.fastingEveWhiteDays && hDay in 13..15
        val isMonThu = settings.fastingEveMonThu && (dow == DayOfWeek.MONDAY || dow == DayOfWeek.THURSDAY)
        val isSacredSpecial = settings.fastingEveSacredAndShawwal && (
            (hMonth == 12 && hDay in 1..9) ||
                (hMonth == 1 && hDay in 9..10)
            )
        val isQadaDay = settings.isQadaPlanReminderEnabled &&
            remainingQadaDays > 0 &&
            (dow.value in parseWeekdaysCsv(settings.qadaPlanWeekdaysCsv))
        return isWhiteDay || isMonThu || isSacredSpecial || isQadaDay
    }

    /**
     * Computes live golden hours window on the Day of Arafah (between Asr and Maghrib).
     */
    fun computeArafahGoldenWindow(
        asrTime: LocalTime,
        maghribTime: LocalTime,
        currentTime: LocalTime
    ): ArafahGoldenWindowStatus {
        val totalMins = Duration.between(asrTime, maghribTime).toMinutes().coerceAtLeast(1L)
        return when {
            currentTime.isBefore(asrTime) -> {
                val untilMins = Duration.between(currentTime, asrTime).toMinutes().coerceAtLeast(1L)
                ArafahGoldenWindowStatus(
                    isInsideWindow = false,
                    isBeforeWindow = true,
                    minutesRemainingOrUntil = untilMins,
                    progressFraction = 0f,
                    statusLabelAr = "تبدأ ساعات الإجابة الذهبية بعد العصر (خلال ${untilMins / 60} س ${untilMins % 60} د)"
                )
            }
            !currentTime.isAfter(maghribTime) -> {
                val elapsed = Duration.between(asrTime, currentTime).toMinutes().coerceIn(0L, totalMins)
                val rem = (totalMins - elapsed).coerceAtLeast(0L)
                ArafahGoldenWindowStatus(
                    isInsideWindow = true,
                    isBeforeWindow = false,
                    minutesRemainingOrUntil = rem,
                    progressFraction = (elapsed.toFloat() / totalMins.toFloat()).coerceIn(0f, 1f),
                    statusLabelAr = "أنت الآن في ساعات الإجابة الذهبية (متبقي ${rem / 60} س ${rem % 60} د حتى الغروب)"
                )
            }
            else -> {
                ArafahGoldenWindowStatus(
                    isInsideWindow = false,
                    isBeforeWindow = false,
                    minutesRemainingOrUntil = 0L,
                    progressFraction = 1f,
                    statusLabelAr = "تقبّل الله الدعاء والذكر • استعد للتكبير المقيّد والمطلق"
                )
            }
        }
    }

    val LAYLAT_AL_QADR_TIMELINE: List<LaylatAlQadrPhase> = listOf(
        LaylatAlQadrPhase(
            id = "phase_isha_taraweeh",
            timeWindowAr = "بعد العشاء",
            titleAr = "صلاة العشاء والتراويح والخشوع",
            guidanceAr = "من قام مع الإمام حتى ينصرف كُتب له قيام ليلة، مع الحرص على صلاة العشاء جماعة."
        ),
        LaylatAlQadrPhase(
            id = "phase_quran_tadabbur",
            timeWindowAr = "منتصف الليل",
            titleAr = "ورد القرآن الكريم والتدبر والصدقة",
            guidanceAr = "قراءة جزء أو أكثر بتدبر وإخراج صدقة ليلية ولو يسيرة رجاء مضاعفتها بأكثر من ٨٣ عاماً."
        ),
        LaylatAlQadrPhase(
            id = "phase_khalwah_dua",
            timeWindowAr = "قبل الثلث الأخير",
            titleAr = "الخلوة والمناجاة ودعاء العفو",
            guidanceAr = "تكرار «اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي» والدعاء للوالدين والأهل والأمة."
        ),
        LaylatAlQadrPhase(
            id = "phase_tahajjud_witr",
            timeWindowAr = "الثلث الأخير",
            titleAr = "صلاة التهجد والوتر وإطالة السجود",
            guidanceAr = "وقت النزول الإلهي واستجابة الدعاء — أطِل الركوع والسجود وألحّ في المسألة."
        ),
        LaylatAlQadrPhase(
            id = "phase_sahar_suhoor",
            timeWindowAr = "قبل الإمساك والفجر",
            titleAr = "الاستغفار بالأسحار والسحور وتبييت النية",
            guidanceAr = "﴿وَبِالْأَسْحَارِ هُمْ يَسْتَغْفِرُونَ﴾ ثم تناول السحور وشرب الماء والتهيؤ لصلاة الفجر."
        )
    )

    val DHUL_HIJJAH_TEN_DAYS: List<DhulHijjahDayPlan> = listOf(
        DhulHijjahDayPlan(1, "اليوم ١ • بداية العشر", "توبة صادقة، نية الصيام، وبدء التكبير المطلق في كل حين"),
        DhulHijjahDayPlan(2, "اليوم ٢ • الصيام والذكر", "صيام اليوم الثاني، والإكثار من التهليل والتكبير والتحميد"),
        DhulHijjahDayPlan(3, "اليوم ٣ • ورد القرآن", "ختمة سريعة أو مضاعفة الورد اليومي مع تدبر آيات الحج"),
        DhulHijjahDayPlan(4, "اليوم ٤ • الصدقة والإنفاق", "صدقة خفية وإطعام طعام وإدخال سرور على محتاج"),
        DhulHijjahDayPlan(5, "اليوم ٥ • بر الوالدين وصلة الرحم", "تفقد الأرحام والدعاء للوالدين وتجديد المودة"),
        DhulHijjahDayPlan(6, "اليوم ٦ • قيام الليل والوتر", "ركعتان أو أكثر في جوف الليل واستغفار بالأسحار"),
        DhulHijjahDayPlan(7, "اليوم ٧ • الذكر وحفظ اللسان", "المواظبة على أذكار الصباح والمساء وترك فضول الكلام"),
        DhulHijjahDayPlan(8, "اليوم ٨ • يوم التروية", "صيام يوم التروية، ورفع الصوت بالتكبير والتهليل والاستعداد لعرفة"),
        DhulHijjahDayPlan(9, "اليوم ٩ • يوم عرفة الأعظم", "صيامه يكفّر سنتين، والتفرغ للدعاء والتكبير المقيّد من فجر عرفة", isArafah = true),
        DhulHijjahDayPlan(10, "اليوم ١٠ • يوم النحر وعيد الأضحى", "صلاة العيد، ذبح الأضحية، صلة الأرحام، ويحرم فيه الصيام", isEid = true)
    )

    val ARAFAH_GOLDEN_DUAS: List<Pair<String, String>> = listOf(
        "خير ما قيل يوم عرفة" to "«لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ»",
        "الدعاء الجامع في عرفة" to "«رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ، اللَّهُمَّ اغْفِرْ لِي وَلِوَالِدَيَّ وَارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا»",
        "سؤال العتق والقبول" to "«اللَّهُمَّ أَعْتِقْ رِقَابَنَا وَرِقَابَ آبَائِنَا وَأُمَّهَاتِنَا مِنَ النَّارِ، وَتَقَبَّلْ صِيَامَنَا وَدُعَاءَنَا وَأَصْلِحْ قُلُوبَنَا»"
    )

    val UDHIYAH_QUICK_RULES: List<Pair<String, String>> = listOf(
        "حكمها ووقتها" to "سنة مؤكدة للقادر، ويبدأ وقت ذبحها بعد صلاة عيد الأضحى وينتهي بغروب شمس ثالث أيام التشريق (١٣ ذو الحجة).",
        "الإمساك عن الشعر والأظفار" to "يُسنّ لمن أراد أن يضحي إذا دخلت عشر ذي الحجة ألا يأخذ من شعره ولا أظفاره حتى يذبح أضحيته.",
        "التقسيم المستحب" to "يُستحب أن يأكل منها ويُهدي للأقارب والجيران ويتصدق على الفقراء والمحتاجين."
    )

    /**
     * Resolves all 4 Sacred Months (Dhul-Qa'dah, Dhul-Hijjah, Muharram, Rajab)
     * with their exact Gregorian date spans and top fasting milestones for social poster export.
     */
    fun resolveSacredMonthsPosterBundle(
        today: LocalDate,
        hijriOffsetDays: Int = 0
    ): SacredMonthsPosterBundle {
        return try {
            val (curYear, curMonth, _) = getHijriTripleForDate(today, hijriOffsetDays)
            val orderedConfigs = listOf(
                Triple(11, "ذو القعدة", "أول الأشهر الحرم المتوالية"),
                Triple(12, "ذو الحجة", "أعظم أيام الدنيا ويوم عرفة"),
                Triple(1, "المحرّم", "شهر الله المحرّم ويوم عاشوراء"),
                Triple(7, "رجب الفرد", "الشهر الحرام الفرد والتهيؤ لرمضان")
            )

            val entries = orderedConfigs.map { (mNum, nameAr, badgeAr) ->
                val targetYear = if (curMonth <= mNum) curYear else curYear + 1
                val monthLen = com.example.calculator.HijriCalendarHelper.getHijriMonthLength(targetYear, mNum)
                val gStart = com.example.calculator.HijriCalendarHelper.toGregorianDate(
                    hijriYear = targetYear,
                    hijriMonth1Based = mNum,
                    hijriDay = 1,
                    offsetDays = hijriOffsetDays
                )
                val gEnd = gStart.plusDays((monthLen - 1).toLong())

                val startStr = formatGregorianDayMonthAr(gStart)
                val endStr = formatGregorianDayMonthAr(gEnd)
                val rangeStr = "$startStr — $endStr ${gEnd.year} م"

                val keyFasting = when (mNum) {
                    11 -> "الأيام البيض (١٣-١٥) • الإثنين والخميس"
                    12 -> "العشر الأوائل (١-٩) • يوم عرفة (٩ ذو الحجة)"
                    1 -> "تاسوعاء (٩) • عاشوراء (١٠) • الأيام البيض"
                    else -> "الأيام البيض (١٣-١٥) • الإثنين والخميس"
                }
                val virtueShort = when (mNum) {
                    11 -> "تعظيم الحرمات وبداية موسم الحج والعمرة"
                    12 -> "خير أيام الدنيا، صيام عرفة يكفّر سنتين"
                    1 -> "أفضل الصيام بعد رمضان، عاشوراء يكفّر سنة"
                    else -> "البذر الإيماني والاستعداد لشعبان ورمضان"
                }

                SacredMonthPosterEntry(
                    hijriMonthNumber = mNum,
                    hijriYear = targetYear,
                    nameAr = nameAr,
                    badgeAr = badgeAr,
                    gregorianStartAr = "$startStr ${gStart.year} م",
                    gregorianRangeAr = rangeStr,
                    keyFastingDaysAr = keyFasting,
                    virtueShortAr = virtueShort,
                    isCurrentMonth = curMonth == mNum
                )
            }

            fun resolveMilestoneDate(titleAr: String, hMonth: Int, hDay: Int, hijriLabel: String): SacredMilestonePosterDate {
                val curDay = getHijriTripleForDate(today, hijriOffsetDays).third
                val targetYear = if (curMonth < hMonth || (curMonth == hMonth && curDay <= hDay)) curYear else curYear + 1
                val gDate = com.example.calculator.HijriCalendarHelper.toGregorianDate(
                    hijriYear = targetYear,
                    hijriMonth1Based = hMonth,
                    hijriDay = hDay,
                    offsetDays = hijriOffsetDays
                )
                return SacredMilestonePosterDate(
                    titleAr = titleAr,
                    hijriDateAr = "$hijriLabel $targetYear هـ",
                    gregorianDateAr = "${formatGregorianDayMonthAr(gDate)} ${gDate.year} م",
                    weekdayAr = weekdayNameAr(gDate.dayOfWeek.value)
                )
            }

            val milestones = listOf(
                resolveMilestoneDate("بداية عشر ذي الحجة", 12, 1, "١ ذو الحجة"),
                resolveMilestoneDate("يوم عرفة المبارك", 12, 9, "٩ ذو الحجة"),
                resolveMilestoneDate("يوم عاشوراء", 1, 10, "١٠ المحرّم"),
                resolveMilestoneDate("غرّة شهر رجب", 7, 1, "١ رجب")
            )

            SacredMonthsPosterBundle(
                hijriYear = curYear,
                months = entries,
                keyMilestones = milestones
            )
        } catch (_: Throwable) {
            SacredMonthsPosterBundle(
                hijriYear = 1448,
                months = emptyList(),
                keyMilestones = emptyList()
            )
        }
    }
}
