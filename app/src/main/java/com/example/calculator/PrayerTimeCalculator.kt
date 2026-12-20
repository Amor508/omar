package com.example.calculator

import com.example.model.AppSettings
import com.example.model.CalculationMethod
import com.example.model.JuristicMethod
import com.example.model.PrayerDaySchedule
import com.example.model.PrayerTime
import com.example.model.PrayerType
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

object PrayerTimeCalculator {

    /**
     * Calculates precise offline prayer times for a given location and date.
     */
    fun calculatePrayerTimes(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        settings: AppSettings
    ): PrayerDaySchedule {
        val zoneId = try {
            ZoneId.of(timeZoneId)
        } catch (e: Exception) {
            ZoneId.systemDefault()
        }

        val method = settings.calculationMethod
        val juristic = settings.juristicMethod

        // Julian Day
        val julianDay = getJulianDay(date.year, date.monthValue, date.dayOfMonth)
        
        // Solar position parameters
        val d = julianDay - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(Math.toRadians(g)) + 0.020 * sin(Math.toRadians(2 * g)))

        val e = 23.439 - 0.00000036 * d
        val ra = fixAngle(Math.toDegrees(atan2(cos(Math.toRadians(e)) * sin(Math.toRadians(l)), cos(Math.toRadians(l))))) / 15.0

        val declination = Math.toDegrees(asin(sin(Math.toRadians(e)) * sin(Math.toRadians(l))))
        val equationOfTime = q / 15.0 - ra

        // TimeZone offset in hours
        val zonedDateTime = ZonedDateTime.of(date, LocalTime.NOON, zoneId)
        val tzOffsetHours = zonedDateTime.offset.totalSeconds / 3600.0

        // Dhuhr Calculation (Solar Noon)
        val dhuhrHours = 12.0 + tzOffsetHours - (longitude / 15.0) - equationOfTime
        
        // Sunrise & Sunset (Angle = 0.8333)
        val sunriseAngle = 0.8333
        val sunriseHours = dhuhrHours - getTimeDifference(sunriseAngle, declination, latitude)
        val sunsetHours = dhuhrHours + getTimeDifference(sunriseAngle, declination, latitude)

        // Fajr Calculation
        val fajrAngle = method.fajrAngle
        val fajrHours = dhuhrHours - getTimeDifference(fajrAngle, declination, latitude)

        // Exact Astronomical Asr Calculation
        val asrHours = dhuhrHours + getAsrTimeDifference(juristic.shadowFactor, declination, latitude)

        // Maghrib Calculation (same as Sunset with minor atmospheric adjustment)
        val maghribHours = sunsetHours

        // Isha Calculation
        val ishaHours = if (method.ishaIntervalMinutes > 0) {
            maghribHours + (method.ishaIntervalMinutes / 60.0)
        } else {
            dhuhrHours + getTimeDifference(method.ishaAngle, declination, latitude)
        }

        // Apply Offsets & Convert to LocalTime
        val fajrTime = hoursToLocalTime(fajrHours, settings.fajrOffset)
        val sunriseTime = hoursToLocalTime(sunriseHours, 0)
        val dhuhrTime = hoursToLocalTime(dhuhrHours, settings.dhuhrOffset)
        val asrTime = hoursToLocalTime(asrHours, settings.asrOffset)
        val maghribTime = hoursToLocalTime(maghribHours, settings.maghribOffset)
        val ishaTime = hoursToLocalTime(ishaHours, settings.ishaOffset)

        // Calculate Iqama times based on user settings
        val fajrIqama = fajrTime.plusMinutes(settings.fajrSettings.iqamaMinutesAfter.toLong())
        val dhuhrIqama = dhuhrTime.plusMinutes(settings.dhuhrSettings.iqamaMinutesAfter.toLong())
        val asrIqama = asrTime.plusMinutes(settings.asrSettings.iqamaMinutesAfter.toLong())
        val maghribIqama = maghribTime.plusMinutes(settings.maghribSettings.iqamaMinutesAfter.toLong())
        val ishaIqama = ishaTime.plusMinutes(settings.ishaSettings.iqamaMinutesAfter.toLong())

        // Precautionary Imsak before Fajr (user-configurable, default 10 minutes)
        val imsakTime = fajrTime.minusMinutes(settings.imsakMinutesBeforeFajr.coerceIn(0, 60).toLong())

        // Midnight and Last Third of Night calculations
        val sunsetMinutes = maghribTime.toSecondOfDay() / 60
        val fajrMinutes = fajrTime.toSecondOfDay() / 60
        val nightDurationMinutes = ((24 * 60 - sunsetMinutes) + fajrMinutes) % (24 * 60)
        val midnightTime = maghribTime.plusMinutes((nightDurationMinutes / 2).toLong())
        val lastThirdTime = maghribTime.plusMinutes(((nightDurationMinutes * 2) / 3).toLong())

        val now = LocalTime.now(zoneId)
        val isToday = date.isEqual(LocalDate.now(zoneId))

        val rawList = listOf(
            PrayerTime(PrayerType.FAJR, fajrTime, fajrIqama),
            PrayerTime(PrayerType.SUNRISE, sunriseTime, null),
            PrayerTime(PrayerType.DHUHR, dhuhrTime, dhuhrIqama),
            PrayerTime(PrayerType.ASR, asrTime, asrIqama),
            PrayerTime(PrayerType.MAGHRIB, maghribTime, maghribIqama),
            PrayerTime(PrayerType.ISHA, ishaTime, ishaIqama)
        )

        // Determine current/next obligatory prayer (excluding SUNRISE from being marked as next prayer with Adhan)
        var nextFound = false
        val prayers = rawList.map { prayer ->
            val isPassed = if (isToday) now.isAfter(prayer.time) else date.isBefore(LocalDate.now(zoneId))
            val isNext = if (isToday && !nextFound && prayer.type != PrayerType.SUNRISE && now.isBefore(prayer.time)) {
                nextFound = true
                true
            } else false

            prayer.copy(isNext = isNext, isPassed = isPassed)
        }

        val dateStr = HijriCalendarHelper.getFormattedGregorianDate(date, settings.language)
        val hijriDateStr = HijriCalendarHelper.getFormattedHijriDate(date, settings.language, settings.hijriDateOffset)

        return PrayerDaySchedule(
            dateString = dateStr,
            hijriDateString = hijriDateStr,
            prayers = prayers,
            imsakTime = imsakTime,
            midnightTime = midnightTime,
            lastThirdTime = lastThirdTime
        )
    }

    private fun getJulianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun fixAngle(angle: Double): Double {
        var a = angle % 360.0
        if (a < 0) a += 360.0
        return a
    }

    private fun getTimeDifference(angle: Double, declination: Double, latitude: Double): Double {
        val latRad = Math.toRadians(latitude)
        val decRad = Math.toRadians(declination)
        val angleRad = Math.toRadians(angle)

        val cosH = (-sin(angleRad) - sin(latRad) * sin(decRad)) / (cos(latRad) * cos(decRad))
        val clampedCosH = cosH.coerceIn(-1.0, 1.0)
        val h = Math.toDegrees(acos(clampedCosH))
        return h / 15.0
    }

    private fun getAsrTimeDifference(shadowFactor: Double, declination: Double, latitude: Double): Double {
        val latRad = Math.toRadians(latitude)
        val decRad = Math.toRadians(declination)

        val shadowLength = shadowFactor + tan(abs(latRad - decRad))
        val elevationA = atan(1.0 / shadowLength)

        val cosH = (sin(elevationA) - sin(latRad) * sin(decRad)) / (cos(latRad) * cos(decRad))
        val clampedCosH = cosH.coerceIn(-1.0, 1.0)
        val hDegrees = Math.toDegrees(acos(clampedCosH))
        return hDegrees / 15.0
    }

    private fun tan(rad: Double): Double {
        return sin(rad) / cos(rad)
    }

    private fun hoursToLocalTime(hours: Double, offsetMinutes: Int): LocalTime {
        var normalizedHours = hours % 24.0
        if (normalizedHours < 0) normalizedHours += 24.0

        val h = floor(normalizedHours).toInt()
        val totalMinutes = kotlin.math.round((normalizedHours - h) * 60.0).toInt() + offsetMinutes

        var finalHour = (h + floor(totalMinutes / 60.0).toInt()) % 24
        if (finalHour < 0) finalHour += 24
        var finalMinute = totalMinutes % 60
        if (finalMinute < 0) finalMinute += 60

        return LocalTime.of(finalHour, finalMinute)
    }
}
