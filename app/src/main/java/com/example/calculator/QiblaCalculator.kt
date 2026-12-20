package com.example.calculator

import com.example.model.AppLanguage
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

object QiblaCalculator {

    // Coordinates of Kaaba in Makkah
    private const val KAABA_LATITUDE = 21.422487
    private const val KAABA_LONGITUDE = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0

    /**
     * Calculates the exact Qibla direction (bearing in degrees 0-360) from any location.
     */
    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val latRad = Math.toRadians(latitude)
        val kaabaLatRad = Math.toRadians(KAABA_LATITUDE)
        val diffLngRad = Math.toRadians(KAABA_LONGITUDE - longitude)

        val y = sin(diffLngRad) * cos(kaabaLatRad)
        val x = cos(latRad) * sin(kaabaLatRad) - sin(latRad) * cos(kaabaLatRad) * cos(diffLngRad)

        var bearing = Math.toDegrees(atan2(y, x))
        bearing = (bearing + 360.0) % 360.0
        return bearing
    }

    /**
     * Calculates distance to Makkah in kilometers.
     */
    fun calculateDistanceToKaaba(latitude: Double, longitude: Double): Double {
        val lat1 = Math.toRadians(latitude)
        val lat2 = Math.toRadians(KAABA_LATITUDE)
        val dLat = Math.toRadians(KAABA_LATITUDE - latitude)
        val dLng = Math.toRadians(KAABA_LONGITUDE - longitude)

        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(lat1) * cos(lat2) * sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        return EARTH_RADIUS_KM * c
    }
}

object HijriCalendarHelper {

    private val HIJRI_MONTHS_AR = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الثاني",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val HIJRI_MONTHS_EN = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    private val GREGORIAN_MONTHS_AR = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    private val DAYS_AR = mapOf(
        DayOfWeek.MONDAY to "الاثنين",
        DayOfWeek.TUESDAY to "الثلاثاء",
        DayOfWeek.WEDNESDAY to "الأربعاء",
        DayOfWeek.THURSDAY to "الخميس",
        DayOfWeek.FRIDAY to "الجمعة",
        DayOfWeek.SATURDAY to "السبت",
        DayOfWeek.SUNDAY to "الأحد"
    )

    /**
     * Unified Umm al-Qura Hijri conversion helpers so Home, Calendar, Widgets,
     * Sacred Seasons, Fasting Tracker, and Prayer Alarm scheduling always agree.
     */
    const val BASE_HIJRI_CALIBRATION_DAYS: Long = 0L

    fun getHijriMonthNameAr(month1Based: Int): String =
        HIJRI_MONTHS_AR.getOrElse((month1Based - 1).coerceIn(0, 11)) { HIJRI_MONTHS_AR[0] }

    fun getHijriMonthNameEn(month1Based: Int): String =
        HIJRI_MONTHS_EN.getOrElse((month1Based - 1).coerceIn(0, 11)) { HIJRI_MONTHS_EN[0] }

    fun getFormattedHijriDate(date: LocalDate, language: AppLanguage, offsetDays: Int = 0): String {
        val (year, monthIdx, day) = getHijriDate(date, offsetDays)

        return if (language == AppLanguage.ARABIC) {
            val dayName = DAYS_AR[date.dayOfWeek] ?: ""
            val monthName = HIJRI_MONTHS_AR.getOrElse(monthIdx) { "" }
            "$dayName، $day $monthName $year هـ"
        } else {
            val monthName = HIJRI_MONTHS_EN.getOrElse(monthIdx) { "" }
            "$day $monthName $year AH"
        }
    }

    fun getFormattedGregorianDate(date: LocalDate, language: AppLanguage): String {
        return if (language == AppLanguage.ARABIC) {
            val monthName = GREGORIAN_MONTHS_AR.getOrElse(date.monthValue - 1) { "" }
            "${date.dayOfMonth} $monthName ${date.year} م"
        } else {
            "${date.dayOfMonth} ${date.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${date.year}"
        }
    }

    /**
     * Returns (hijriYear, monthIndex 0..11, day 1..30) using the official Umm al-Qura chronology.
     */
    fun getHijriDate(date: LocalDate, offsetDays: Int = 0): Triple<Int, Int, Int> {
        return try {
            val adjusted = date.plusDays(offsetDays.toLong() + BASE_HIJRI_CALIBRATION_DAYS)
            val hDate = java.time.chrono.HijrahDate.from(adjusted)
            val hYear = hDate.get(java.time.temporal.ChronoField.YEAR)
            val hMonthIdx = (hDate.get(java.time.temporal.ChronoField.MONTH_OF_YEAR) - 1).coerceIn(0, 11)
            val hDay = hDate.get(java.time.temporal.ChronoField.DAY_OF_MONTH).coerceIn(1, 30)
            Triple(hYear, hMonthIdx, hDay)
        } catch (_: Throwable) {
            getTabularHijriFallback(date.plusDays(offsetDays.toLong()))
        }
    }

    /**
     * Returns (hijriYear, month 1..12, day 1..30) using the official Umm al-Qura chronology.
     */
    fun getHijriTripleOneBased(date: LocalDate, offsetDays: Int = 0): Triple<Int, Int, Int> {
        val (y, mIdx, d) = getHijriDate(date, offsetDays)
        return Triple(y, mIdx + 1, d)
    }

    /**
     * Converts a 1-based Hijri date back to its corresponding Gregorian [LocalDate],
     * reversing both [offsetDays] and [BASE_HIJRI_CALIBRATION_DAYS].
     */
    fun toGregorianDate(
        hijriYear: Int,
        hijriMonth1Based: Int,
        hijriDay: Int,
        offsetDays: Int = 0
    ): LocalDate {
        val safeMonth = hijriMonth1Based.coerceIn(1, 12)
        val maxDay = getHijriMonthLength(hijriYear, safeMonth)
        val safeDay = hijriDay.coerceIn(1, maxDay)
        val hDate = java.time.chrono.HijrahDate.of(hijriYear, safeMonth, safeDay)
        return LocalDate.from(hDate).minusDays(offsetDays.toLong() + BASE_HIJRI_CALIBRATION_DAYS)
    }

    fun getHijriMonthLength(hijriYear: Int, hijriMonth1Based: Int): Int {
        return try {
            java.time.chrono.HijrahDate.of(hijriYear, hijriMonth1Based.coerceIn(1, 12), 1).lengthOfMonth()
        } catch (_: Throwable) {
            30
        }
    }

    private fun getTabularHijriFallback(date: LocalDate): Triple<Int, Int, Int> {
        val day = date.dayOfMonth
        val month = date.monthValue
        val year = date.year

        var m = month
        var y = year
        if (m < 3) {
            y -= 1
            m += 12
        }

        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        val jd = floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.0

        val l = jd - 1948440 + 10632
        val n = floor((l - 1) / 10631.0)
        val l2 = l - 10631 * n + 354
        val j = (floor((10982 - l2) / 5316.0)) * (floor((50 * l2) / 17719.0)) + (floor(l2 / 5670.0)) * (floor((43 * l2) / 15238.0))
        val l3 = l2 - (floor((30 - j) / 15.0)) * (floor((17719 * j) / 50.0)) - (floor(j / 16.0)) * (floor((15238 * j) / 43.0)) + 29
        val hMonth = floor((24 * l3) / 709.0).toInt()
        val hDay = (l3 - floor((709 * hMonth) / 24.0)).toInt()
        val hYear = (30 * n + j - 30).toInt()

        val validMonth = (hMonth - 1).coerceIn(0, 11)
        val validDay = hDay.coerceIn(1, 30)

        return Triple(hYear, validMonth, validDay)
    }

    data class IslamicEvent(
        val nameAr: String,
        val nameEn: String,
        val hijriDay: Int,
        val hijriMonth: Int,
        val descriptionAr: String,
        val descriptionEn: String
    )

    val ISLAMIC_EVENTS = listOf(
        IslamicEvent("رأس السنة الهجرية", "Islamic New Year", 1, 1, "بداية السنة الهجرية المباركة 1 محرم", "First day of Muharram"),
        IslamicEvent("يوم عاشوراء", "Day of Ashura", 10, 1, "صيام يوم 10 محرم ويكفر سنة ماضية", "Fasting on 10th Muharram"),
        IslamicEvent("المولد النبوي الشريف", "Mawlid al-Nabi", 12, 3, "ذكرى مولد النبي محمد صلى الله عليه وسلم", "Birth of Prophet Muhammad (PBUH)"),
        IslamicEvent("ليلة الإسراء والمعراج", "Isra and Mi'raj", 27, 7, "ذكرى رحلة الإسراء والمعراج المباركة", "The Miraculous Night Journey"),
        IslamicEvent("ليلة النصف من شعبان", "Mid-Sha'ban Night", 15, 8, "ليلة مباركة يستحب قيامها والتضرع فيها", "Night of forgiveness"),
        IslamicEvent("بداية شهر رمضان المبارك", "First Day of Ramadan", 1, 9, "شهر الصيام والقرآن والرحمة", "Beginning of Holy Month of Ramadan"),
        IslamicEvent("ليلة القدر المباركة", "Laylat al-Qadr", 27, 9, "خير من ألف شهر - تحري العشر الأواخر", "Night of Power (27th Ramadan)"),
        IslamicEvent("عيد الفطر المبارك", "Eid al-Fitr", 1, 10, "عيد الفطر بعد إتمام صيام شهر رمضان", "Festival marking end of Ramadan"),
        IslamicEvent("يوم عرفة المبارك", "Day of Arafah", 9, 12, "أفضل أيام السنة وصيامه يكفر سنتين", "Hajj peak day & Arafah fasting"),
        IslamicEvent("عيد الأضحى المبارك", "Eid al-Adha", 10, 12, "عيد الأضحى المبارك وأيام التشريق", "Festival of Sacrifice")
    )
}
