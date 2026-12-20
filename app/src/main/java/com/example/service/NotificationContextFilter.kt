package com.example.service

import com.example.model.AzkarCategory
import com.example.model.AzkarItem
import com.example.model.SmartAthkarSettings
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/**
 * Context-aware notification guard ensuring that every spiritual notification
 * strictly matches the real day of week and time of day:
 * - Friday virtues / Surah Al-Kahf / Jumu'ah reminders ONLY appear on Friday daytime.
 * - Morning Azkar / dawn / Duha reminders ONLY appear in the morning (04:00..11:59).
 * - Evening Azkar reminders ONLY appear in the afternoon/evening (14:00..21:59).
 * - Sleep / Night / Witr / Qiyam / Suhoor reminders ONLY appear at night (20:00..04:59).
 * - Monday/Thursday fasting reminders ONLY appear on relevant days/eves.
 */
object NotificationContextFilter {

    private val FRIDAY_KEYWORDS = listOf(
        "الجمعة", "الْجُمُعَةِ", "سورة الجمعة", "يوم الجمعة", "ليلة الجمعة",
        "ساعة استجابة", "ساعة الإجابة", "الكهف", "الْكَهْفِ",
        "friday", "jumu'ah", "jumuah", "al-kahf"
    )

    private val MORNING_KEYWORDS = listOf(
        "الصباح", "الصَّبَاح", "أصبحنا", "أَصْبَحْنَا", "أصبح الملك", "أَصْبَحَ الْمُلْكُ",
        "إشراقة الصباح", "حين يصبح", "إذا أصبحت", "بكور", "البكور", "الضحى", "الضُّحَى",
        "شروق الشمس", "بداية يومك", "في صباح", "morning", "duha", "sunrise"
    )

    private val EVENING_KEYWORDS = listOf(
        "المساء", "الْمَسَاء", "أمسينا", "أَمْسَيْنَا", "أمسى الملك", "أَمْسَى الْمُلْكُ",
        "حين يمسي", "إذا أمسيت", "في مسائك", "evening"
    )

    private val NIGHT_SLEEP_KEYWORDS = listOf(
        "النوم", "النَّوْم", "عند النوم", "قبل النوم", "تنام", "مضجعه", "فراشه",
        "أوتر", "الوتر", "الْوِتْر", "قيام الليل", "جوف الليل", "الثلث الأخير",
        "السحور", "الأسحار", "بِالْأَسْحَارِ", "تهجد", "التهجد",
        "sleep", "bedtime", "witr", "qiyam", "tahajjud", "suhoor"
    )

    private val MON_THU_FASTING_KEYWORDS = listOf(
        "الإثنين والخميس", "الاثنين والخميس", "صيام الإثنين", "صيام الاثنين",
        "صيام الخميس", "الأيام البيض", "monday and thursday"
    )

    /**
     * Strips Arabic tashkeel/diacritics and normalizes Alef variants so keyword matching
     * catches both vocalized Quran/Hadith texts and plain Arabic titles.
     */
    internal fun normalizeForContextMatch(raw: String): String {
        if (raw.isEmpty()) return ""
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            when (ch) {
                in '\u064B'..'\u065F', '\u0670', '\u0640' -> continue // diacritics & tatweel
                'أ', 'إ', 'آ', 'ٱ' -> sb.append('ا')
                'ى' -> sb.append('ي')
                else -> sb.append(ch.lowercaseChar())
            }
        }
        return sb.toString()
    }

    private fun containsAnyNormalized(normalizedText: String, keywords: List<String>): Boolean {
        return keywords.any { kw ->
            val nKw = normalizeForContextMatch(kw)
            nKw.isNotEmpty() && normalizedText.contains(nKw)
        }
    }

    /**
     * Returns true iff a notification's title/body/source is appropriate for [date] and [time].
     */
    fun isTextAppropriateForDateTime(
        title: String,
        text: String,
        source: String = "",
        date: LocalDate = LocalDate.now(),
        time: LocalTime = LocalTime.now()
    ): Boolean {
        val combined = normalizeForContextMatch("$title $text $source")
        val hour = time.hour
        val dow = date.dayOfWeek

        // 1. Friday-specific virtues/Surah Al-Kahf: strictly Friday daytime (05:00..18:59)
        if (containsAnyNormalized(combined, FRIDAY_KEYWORDS)) {
            if (dow != DayOfWeek.FRIDAY || hour !in 5..18) return false
        }

        // 2. Morning-specific items: strictly morning (04:00..11:59)
        if (containsAnyNormalized(combined, MORNING_KEYWORDS)) {
            if (hour !in 4..11) return false
        }

        // 3. Evening-specific items: strictly afternoon/evening (14:00..21:59)
        if (containsAnyNormalized(combined, EVENING_KEYWORDS)) {
            if (hour !in 14..21) return false
        }

        // 4. Night / Sleep / Qiyam / Suhoor items: strictly night/pre-dawn (20:00..04:59)
        if (containsAnyNormalized(combined, NIGHT_SLEEP_KEYWORDS)) {
            if (hour in 5..19) return false
        }

        // 5. Monday/Thursday fasting reminders: only Sun/Wed evening or Mon/Thu morning
        if (containsAnyNormalized(combined, MON_THU_FASTING_KEYWORDS)) {
            val validFastingContext =
                (dow == DayOfWeek.SUNDAY && hour >= 16) ||
                    (dow == DayOfWeek.WEDNESDAY && hour >= 16) ||
                    (dow == DayOfWeek.MONDAY && hour <= 11) ||
                    (dow == DayOfWeek.THURSDAY && hour <= 11)
            if (!validFastingContext) return false
        }

        return true
    }

    /**
     * Selects a strictly context-appropriate [AzkarItem] for [triggerType], [date], and [time].
     */
    fun selectContextAwareAzkar(
        allItems: List<AzkarItem>,
        smartSettings: SmartAthkarSettings,
        triggerType: String,
        date: LocalDate = LocalDate.now(),
        time: LocalTime = LocalTime.now()
    ): AzkarItem {
        val hour = time.hour

        val categoryFiltered = when (triggerType) {
            "MORNING" -> allItems.filter { it.category == AzkarCategory.MORNING }
            "EVENING" -> allItems.filter { it.category == AzkarCategory.EVENING }
            "SLEEP" -> allItems.filter { it.category == AzkarCategory.SLEEP }
            "POST_PRAYER" -> allItems.filter { it.category == AzkarCategory.POST_PRAYER }
            "QIYAM" -> allItems.filter {
                it.category == AzkarCategory.ISTIGHFAR_TAWBAH ||
                    it.category == AzkarCategory.JAWAMI_DUA ||
                    it.category == AzkarCategory.QURANIC_DUA ||
                    it.category == AzkarCategory.SALAF_ATHKAR
            }
            else -> {
                allItems.filter { item ->
                    if (!smartSettings.isCategoryEnabled(item.category)) return@filter false
                    when (item.category) {
                        AzkarCategory.MORNING -> hour in 4..11
                        AzkarCategory.EVENING -> hour in 14..21
                        AzkarCategory.SLEEP -> hour >= 20 || hour < 5
                        else -> true
                    }
                }
            }
        }

        val textFiltered = categoryFiltered.filter { item ->
            // Explicit time-locked triggers (MORNING/EVENING/SLEEP/QIYAM) are already matched to their own slot,
            // so only apply cross-day/cross-time checks for general/active/unlock/test/post-prayer triggers
            if (triggerType in setOf("MORNING", "EVENING", "SLEEP", "QIYAM")) {
                // Still prevent Friday-specific text from showing on non-Fridays
                val normalized = normalizeForContextMatch("${item.arabicText} ${item.virtueAr} ${item.attributionAr}")
                if (containsAnyNormalized(normalized, FRIDAY_KEYWORDS) && date.dayOfWeek != DayOfWeek.FRIDAY) {
                    false
                } else {
                    true
                }
            } else {
                isTextAppropriateForDateTime(
                    title = item.category.titleAr,
                    text = item.arabicText,
                    source = "${item.virtueAr} ${item.attributionAr}",
                    date = date,
                    time = time
                )
            }
        }

        if (textFiltered.isNotEmpty()) return textFiltered.random()
        if (categoryFiltered.isNotEmpty()) return categoryFiltered.random()

        // Safe time-neutral fallback (Jawami Dua / Istighfar)
        val neutralFallback = allItems.filter {
            (it.category == AzkarCategory.ISTIGHFAR_TAWBAH || it.category == AzkarCategory.JAWAMI_DUA) &&
                isTextAppropriateForDateTime(it.category.titleAr, it.arabicText, it.virtueAr, date, time)
        }
        return neutralFallback.randomOrNull() ?: allItems.first()
    }
}
