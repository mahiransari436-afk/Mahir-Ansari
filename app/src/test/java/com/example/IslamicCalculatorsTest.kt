package com.example

import com.example.data.model.CalculationMethod
import com.example.data.model.JuristicMethod
import com.example.util.HijriCalendarUtil
import com.example.util.PrayerTimeCalculator
import com.example.util.QiblaCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class IslamicCalculatorsTest {

    @Test
    fun qiblaBearingAndDistance_newYorkToKaaba() {
        val bearing = QiblaCalculator.bearingDegrees(40.7128, -74.0060)
        assertTrue("Expected ~58.5 deg NE bearing for NYC, got $bearing", bearing in 55.0..62.0)
        val dist = QiblaCalculator.distanceKm(40.7128, -74.0060)
        assertTrue("Expected ~10,300 km from NYC to Makkah, got $dist", dist in 10_000.0..10_700.0)
    }

    @Test
    fun qiblaDistance_londonAndDelhi() {
        val londonBearing = QiblaCalculator.bearingDegrees(51.5072, -0.1276)
        assertTrue("Expected ~119 deg SE bearing for London, got $londonBearing", londonBearing in 115.0..123.0)
        val delhiBearing = QiblaCalculator.bearingDegrees(28.6139, 77.2090)
        assertTrue("Expected ~266 deg W bearing for Delhi, got $delhiBearing", delhiBearing in 262.0..271.0)
    }

    @Test
    fun prayerTimes_areChronologicallyOrdered() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Riyadh")).apply {
            set(2026, Calendar.JUNE, 15, 12, 0, 0)
        }
        val schedule = PrayerTimeCalculator.calculate(
            dateMillis = cal.timeInMillis,
            latitude = 21.4225,
            longitude = 39.8262,
            timeZoneId = "Asia/Riyadh",
            method = CalculationMethod.UMM_AL_QURA,
            juristic = JuristicMethod.SHAFI,
        )
        assertTrue("Fajr < Sunrise", schedule.fajrMillis < schedule.sunriseMillis)
        assertTrue("Sunrise < Dhuhr", schedule.sunriseMillis < schedule.dhuhrMillis)
        assertTrue("Dhuhr < Asr", schedule.dhuhrMillis < schedule.asrMillis)
        assertTrue("Asr < Maghrib", schedule.asrMillis < schedule.maghribMillis)
        assertTrue("Maghrib < Isha", schedule.maghribMillis < schedule.ishaMillis)
    }

    @Test
    fun prayerTimes_hanafiAsrIsLaterThanShafi() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
            set(2026, Calendar.MARCH, 15, 12, 0, 0)
        }
        val shafi = PrayerTimeCalculator.calculate(cal.timeInMillis, 28.6139, 77.2090, "Asia/Kolkata", CalculationMethod.KARACHI, JuristicMethod.SHAFI)
        val hanafi = PrayerTimeCalculator.calculate(cal.timeInMillis, 28.6139, 77.2090, "Asia/Kolkata", CalculationMethod.KARACHI, JuristicMethod.HANAFI)
        assertTrue("Hanafi Asr should be later than Shafi'i Asr", hanafi.asrMillis > shafi.asrMillis)
    }

    @Test
    fun hijriAndMoonPhase_produceValidRanges() {
        val now = System.currentTimeMillis()
        val hijri = HijriCalendarUtil.gregorianToHijri(now)
        assertTrue(hijri.month in 1..12)
        assertTrue(hijri.day in 1..30)
        assertTrue(hijri.year > 1400)

        val moon = HijriCalendarUtil.moonPhase(now)
        assertTrue(moon.illuminationFraction in 0.0..1.0)
        assertEquals(false, moon.name.isBlank())
    }
}
