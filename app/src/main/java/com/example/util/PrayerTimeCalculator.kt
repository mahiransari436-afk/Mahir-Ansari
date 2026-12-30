package com.example.util

import com.example.data.model.CalculationMethod
import com.example.data.model.JuristicMethod
import com.example.data.model.PrayerName
import com.example.data.model.PrayerSchedule
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Pure Kotlin astronomical prayer time calculator based on standard solar position equations
 * (Jean Meeus / PrayTimes methodology). Runs 100% offline with high accuracy.
 */
object PrayerTimeCalculator {

    private fun degToRad(deg: Double) = deg * Math.PI / 180.0
    private fun radToDeg(rad: Double) = rad * 180.0 / Math.PI
    private fun fixAngle(a: Double): Double {
        var angle = a % 360.0
        if (angle < 0) angle += 360.0
        return angle
    }
    private fun fixHour(h: Double): Double {
        var hour = h % 24.0
        if (hour < 0) hour += 24.0
        return hour
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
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

    private data class SunPosition(val declination: Double, val equationOfTime: Double)

    private fun sunPosition(jd: Double): SunPosition {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(degToRad(g)) + 0.020 * sin(degToRad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = radToDeg(atan2(cos(degToRad(e)) * sin(degToRad(l)), cos(degToRad(l)))) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = radToDeg(asin(sin(degToRad(e)) * sin(degToRad(l))))
        return SunPosition(decl, eqt)
    }

    private fun midDay(jd: Double, longitude: Double, tzOffsetHours: Double): Double {
        val t = sunPosition(jd).equationOfTime
        return fixHour(12.0 - t) + tzOffsetHours - longitude / 15.0
    }

    private fun sunAngleHour(angle: Double, latitude: Double, declination: Double): Double {
        val latRad = degToRad(latitude)
        val declRad = degToRad(declination)
        val term = (-sin(degToRad(angle)) - sin(latRad) * sin(declRad)) / (cos(latRad) * cos(declRad))
        val clamped = term.coerceIn(-1.0, 1.0)
        return radToDeg(acos(clamped)) / 15.0
    }

    private fun asrHour(factor: Int, latitude: Double, declination: Double): Double {
        val diff = abs(latitude - declination)
        val angle = -radToDeg(atan(1.0 / (factor + tan(degToRad(diff)))))
        return sunAngleHour(angle, latitude, declination)
    }

    fun calculate(
        dateMillis: Long,
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        method: CalculationMethod,
        juristic: JuristicMethod,
    ): PrayerSchedule {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val cal = Calendar.getInstance(tz).apply {
            timeInMillis = dateMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val tzOffsetHours = tz.getOffset(cal.timeInMillis) / 3600000.0

        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)
        val sunNoon = sunPosition(jd + 0.5)
        val dhuhrHour = midDay(jd + 0.5, longitude, tzOffsetHours)
        val sunriseOffset = sunAngleHour(0.833, latitude, sunNoon.declination)
        val fajrOffset = sunAngleHour(method.fajrAngle, latitude, sunNoon.declination)
        val asrOffset = asrHour(juristic.shadowFactor, latitude, sunNoon.declination)

        val fajrHour = dhuhrHour - fajrOffset
        val sunriseHour = dhuhrHour - sunriseOffset
        val asrHourVal = dhuhrHour + asrOffset
        val maghribHour = dhuhrHour + sunriseOffset
        val ishaHour = if (method.ishaMinutesAfterMaghrib != null) {
            maghribHour + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            dhuhrHour + sunAngleHour(method.ishaAngle, latitude, sunNoon.declination)
        }

        val dayStart = cal.timeInMillis
        fun toMillis(hours: Double): Long {
            val clamped = fixHour(hours)
            return dayStart + (clamped * 3600_000.0).toLong()
        }

        return PrayerSchedule(
            dateMillis = dayStart,
            fajrMillis = toMillis(fajrHour),
            sunriseMillis = toMillis(sunriseHour),
            dhuhrMillis = toMillis(dhuhrHour + 1.0 / 60.0), // slight safety margin after zenith
            asrMillis = toMillis(asrHourVal),
            maghribMillis = toMillis(maghribHour),
            ishaMillis = toMillis(ishaHour),
        )
    }

    data class NextPrayerInfo(
        val prayer: PrayerName,
        val timeMillis: Long,
        val remainingMillis: Long,
        val isTomorrow: Boolean,
    )

    fun getNextPrayer(
        nowMillis: Long,
        todaySchedule: PrayerSchedule,
        tomorrowSchedule: PrayerSchedule,
    ): NextPrayerInfo {
        val candidates = listOf(
            PrayerName.FAJR to todaySchedule.fajrMillis,
            PrayerName.DHUHR to todaySchedule.dhuhrMillis,
            PrayerName.ASR to todaySchedule.asrMillis,
            PrayerName.MAGHRIB to todaySchedule.maghribMillis,
            PrayerName.ISHA to todaySchedule.ishaMillis,
        )
        for ((name, time) in candidates) {
            if (time > nowMillis) {
                return NextPrayerInfo(name, time, time - nowMillis, isTomorrow = false)
            }
        }
        return NextPrayerInfo(
            prayer = PrayerName.FAJR,
            timeMillis = tomorrowSchedule.fajrMillis,
            remainingMillis = (tomorrowSchedule.fajrMillis - nowMillis).coerceAtLeast(0L),
            isTomorrow = true,
        )
    }

    fun formatTime(timeMillis: Long, timeZoneId: String): String {
        val fmt = SimpleDateFormat("h:mm a", Locale.getDefault())
        fmt.timeZone = TimeZone.getTimeZone(timeZoneId)
        return fmt.format(Date(timeMillis))
    }

    fun formatCountdown(millis: Long): String {
        val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
    }
}
