package com.example.util

import com.example.data.model.HijriDate
import com.example.data.model.IslamicEvent
import com.example.data.model.MoonPhaseInfo
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.floor

/**
 * Pure Kotlin Hijri calendar conversion, Islamic events directory, and lunar phase calculator.
 */
object HijriCalendarUtil {
    val HIJRI_MONTHS = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Thani", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhul Qi'dah", "Dhul Hijjah",
    )

    val HIJRI_MONTHS_AR = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الثاني",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة",
    )

    val IMPORTANT_EVENTS = listOf(
        IslamicEvent("Islamic New Year", 1, 1, "First day of Muharram, commemorating the Hijrah.", "New Year"),
        IslamicEvent("Day of Ashura", 1, 10, "A day of fasting and reflection on the 10th of Muharram.", "Fasting"),
        IslamicEvent("Mawlid al-Nabi", 3, 12, "Commemoration of the birth of Prophet Muhammad (PBUH).", "Observance"),
        IslamicEvent("Isra and Mi'raj", 7, 27, "The Night Journey and Ascension of the Prophet (PBUH).", "Sacred Night"),
        IslamicEvent("Shab-e-Barat", 8, 15, "Night of Forgiveness in the middle of Sha'ban.", "Sacred Night"),
        IslamicEvent("Start of Ramadan", 9, 1, "Beginning of the blessed month of fasting.", "Ramadan"),
        IslamicEvent("Laylat al-Qadr", 9, 27, "The Night of Decree, better than a thousand months.", "Ramadan"),
        IslamicEvent("Eid al-Fitr", 10, 1, "Festival of Breaking the Fast on 1st Shawwal.", "Eid"),
        IslamicEvent("Day of Arafah", 12, 9, "The peak of Hajj pilgrimage and recommended day of fasting.", "Hajj"),
        IslamicEvent("Eid al-Adha", 12, 10, "Festival of Sacrifice honoring Prophet Ibrahim (AS).", "Eid"),
    )

    /**
     * Converts Gregorian date millis to HijriDate using the Kuwaiti civil tabular algorithm.
     */
    fun gregorianToHijri(dateMillis: Long): HijriDate {
        val cal = Calendar.getInstance().apply { timeInMillis = dateMillis }
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = cal.get(Calendar.MONTH) + 1
        val year = cal.get(Calendar.YEAR)

        var jd: Long
        if (year > 1582 || (year == 1582 && month > 10) || (year == 1582 && month == 10 && day > 14)) {
            jd = ((1461L * (year + 4800L + (month - 14L) / 12L)) / 4L +
                (367L * (month - 2L - 12L * ((month - 14L) / 12L))) / 12L -
                (3L * ((year + 4900L + (month - 14L) / 12L) / 100L)) / 4L +
                day - 32075L)
        } else {
            jd = 367L * year - (7L * (year + 5001L + (month - 9L) / 7L)) / 4L +
                (275L * month) / 9L + day + 1729777L
        }

        val l0 = jd - 1948440L + 10632L
        val n = (l0 - 1L) / 10631L
        val l1 = l0 - 10631L * n + 354L
        val j = ((10985L - l1) / 5316L) * ((50L * l1) / 17719L) +
            (l1 / 5670L) * ((43L * l1) / 15238L)
        val l2 = l1 - ((30L - j) / 15L) * ((17719L * j) / 50L) -
            (j / 16L) * ((15238L * j) / 43L) + 29L
        val hMonth = ((24L * l2) / 709L).toInt().coerceIn(1, 12)
        val hDay = (l2 - (709L * hMonth) / 24L).toInt().coerceIn(1, 30)
        val hYear = (30L * n + j - 30L).toInt()

        return HijriDate(
            day = hDay,
            month = hMonth,
            year = hYear,
            monthName = HIJRI_MONTHS[hMonth - 1],
            arabicMonthName = HIJRI_MONTHS_AR[hMonth - 1],
        )
    }

    /**
     * Approximate lunar age & illumination fraction based on reference new moon (2000-01-06 18:14 UTC).
     */
    fun moonPhase(dateMillis: Long): MoonPhaseInfo {
        val synodicMonth = 29.530588853
        val refNewMoonMillis = 947182440000L
        val daysSince = (dateMillis - refNewMoonMillis) / 86_400_000.0
        var age = daysSince % synodicMonth
        if (age < 0) age += synodicMonth

        val phaseAngle = (age / synodicMonth) * 2.0 * Math.PI
        val illumination = ((1.0 - cos(phaseAngle)) / 2.0).coerceIn(0.0, 1.0)
        val isWaxing = age < synodicMonth / 2.0

        val name = when {
            age < 1.8 -> "New Moon"
            age < 5.6 -> "Waxing Crescent"
            age < 9.2 -> "First Quarter"
            age < 13.0 -> "Waxing Gibbous"
            age < 16.6 -> "Full Moon"
            age < 20.4 -> "Waning Gibbous"
            age < 24.0 -> "Last Quarter"
            age < 27.8 -> "Waning Crescent"
            else -> "New Moon"
        }

        val hint = when {
            age < 2.0 -> "Look shortly after sunset for the slim new Hilal crescent."
            age < 7.0 -> "Growing crescent visible in the western evening sky."
            age < 16.6 -> "Bright moonlit nights — Sunnah to fast the White Days (13th–15th)."
            else -> "Waning moon rising later at night as the Hijri month concludes."
        }

        return MoonPhaseInfo(
            name = name,
            ageDays = age,
            illuminationFraction = illumination,
            isWaxing = isWaxing,
            visibilityHint = hint,
        )
    }

    fun daysUntilEvent(todayHijri: HijriDate, event: IslamicEvent): Int {
        fun approxDayOfYear(month: Int, day: Int): Int =
            ((month - 1) * 29.53).toInt() + day

        val todayVal = approxDayOfYear(todayHijri.month, todayHijri.day)
        val eventVal = approxDayOfYear(event.hijriMonth, event.hijriDay)
        val diff = eventVal - todayVal
        return if (diff >= 0) diff else (354 + diff)
    }
}
