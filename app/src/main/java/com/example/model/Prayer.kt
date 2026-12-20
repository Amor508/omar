package com.example.model

import java.time.LocalTime
import java.time.format.DateTimeFormatter

enum class PrayerType(
    val nameAr: String,
    val nameEn: String,
    val iconResName: String
) {
    FAJR("الفجر", "Fajr", "ic_fajr"),
    SUNRISE("الشروق", "Sunrise", "ic_sunrise"),
    DHUHR("الظهر", "Dhuhr", "ic_dhuhr"),
    ASR("العصر", "Asr", "ic_asr"),
    MAGHRIB("المغرب", "Maghrib", "ic_maghrib"),
    ISHA("العشاء", "Isha", "ic_isha");

    fun getDisplayNameAr(isFriday: Boolean = false): String =
        if (this == DHUHR && isFriday) "الجمعة" else nameAr

    fun getDisplayNameEn(isFriday: Boolean = false): String =
        if (this == DHUHR && isFriday) "Jumu'ah" else nameEn

    fun getDisplayName(isArabic: Boolean, isFriday: Boolean = false): String =
        if (isArabic) getDisplayNameAr(isFriday) else getDisplayNameEn(isFriday)
}

data class PrayerTime(
    val type: PrayerType,
    val time: LocalTime,
    val iqamaTime: LocalTime? = null,
    val isNext: Boolean = false,
    val isPassed: Boolean = false
) {
    fun getFormattedTime(is24Hour: Boolean = false, isArabic: Boolean = true): String {
        return formatTime(time, is24Hour, isArabic)
    }

    fun getFormattedIqamaTime(is24Hour: Boolean = false, isArabic: Boolean = true): String? {
        return iqamaTime?.let { formatTime(it, is24Hour, isArabic) }
    }

    private fun formatTime(t: LocalTime, is24Hour: Boolean, isArabic: Boolean): String {
        val pattern = if (is24Hour) "HH:mm" else "hh:mm"
        val formatter = DateTimeFormatter.ofPattern(pattern)
        val formatted = t.format(formatter)
        if (is24Hour) return formatted
        
        val amPm = if (t.hour < 12) {
            if (isArabic) "ص" else "AM"
        } else {
            if (isArabic) "م" else "PM"
        }
        return "$formatted $amPm"
    }
}

data class PrayerDaySchedule(
    val dateString: String,
    val hijriDateString: String,
    val prayers: List<PrayerTime>,
    val imsakTime: LocalTime,
    val midnightTime: LocalTime,
    val lastThirdTime: LocalTime
)
