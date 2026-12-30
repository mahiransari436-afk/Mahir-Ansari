package com.example.data.model

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

enum class PrayerName(val displayName: String, val arabicName: String) {
    FAJR("Fajr", "الفجر"),
    SUNRISE("Sunrise", "الشروق"),
    DHUHR("Dhuhr", "الظهر"),
    ASR("Asr", "العصر"),
    MAGHRIB("Maghrib", "المغرب"),
    ISHA("Isha", "العشاء"),
}

enum class CalculationMethod(
    val id: String,
    val title: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null,
) {
    MWL("MWL", "Muslim World League", 18.0, 17.0),
    ISNA("ISNA", "ISNA (North America)", 15.0, 15.0),
    UMM_AL_QURA("UMM_AL_QURA", "Umm al-Qura (Makkah)", 18.5, 0.0, 90),
    KARACHI("KARACHI", "Univ. of Islamic Sciences, Karachi", 18.0, 18.0),
    EGYPT("EGYPT", "Egyptian General Authority", 19.5, 17.5),
}

enum class JuristicMethod(val id: String, val title: String, val shadowFactor: Int) {
    SHAFI("SHAFI", "Standard (Shafi'i / Maliki / Hanbali)", 1),
    HANAFI("HANAFI", "Hanafi", 2),
}

data class CityLocation(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val isFromGps: Boolean = false,
) {
    val label: String get() = if (country.isBlank()) name else "$name, $country"
}

data class PrayerSchedule(
    val dateMillis: Long,
    val fajrMillis: Long,
    val sunriseMillis: Long,
    val dhuhrMillis: Long,
    val asrMillis: Long,
    val maghribMillis: Long,
    val ishaMillis: Long,
) {
    val sehriEndMillis: Long get() = fajrMillis
    val iftarMillis: Long get() = maghribMillis

    fun timeFor(prayer: PrayerName): Long = when (prayer) {
        PrayerName.FAJR -> fajrMillis
        PrayerName.SUNRISE -> sunriseMillis
        PrayerName.DHUHR -> dhuhrMillis
        PrayerName.ASR -> asrMillis
        PrayerName.MAGHRIB -> maghribMillis
        PrayerName.ISHA -> ishaMillis
    }

    fun obligatoryEntries(): List<Pair<PrayerName, Long>> = listOf(
        PrayerName.FAJR to fajrMillis,
        PrayerName.SUNRISE to sunriseMillis,
        PrayerName.DHUHR to dhuhrMillis,
        PrayerName.ASR to asrMillis,
        PrayerName.MAGHRIB to maghribMillis,
        PrayerName.ISHA to ishaMillis,
    )
}

data class HijriDate(
    val day: Int,
    val month: Int, // 1..12
    val year: Int,
    val monthName: String,
    val arabicMonthName: String,
) {
    fun formatted(): String = "$day $monthName $year AH"
}

data class IslamicEvent(
    val title: String,
    val hijriMonth: Int,
    val hijriDay: Int,
    val description: String,
    val category: String,
)

data class MoonPhaseInfo(
    val name: String,
    val ageDays: Double,
    val illuminationFraction: Double, // 0.0..1.0
    val isWaxing: Boolean,
    val visibilityHint: String,
)

data class NameOfAllah(
    val number: Int,
    val arabic: String,
    val transliteration: String,
    val englishMeaning: String,
    val urduMeaning: String,
)

data class DuaItem(
    val id: String,
    val category: String,
    val title: String,
    val arabic: String,
    val transliteration: String,
    val english: String,
    val urdu: String,
    val reference: String,
)

data class HadithItem(
    val id: String,
    val title: String,
    val arabic: String,
    val english: String,
    val urdu: String,
    val source: String,
    val narrator: String,
)

data class KnowledgeArticle(
    val id: String,
    val category: String,
    val title: String,
    val summary: String,
    val sections: List<Pair<String, String>>,
)

data class DailyReminderConfig(
    val id: String,
    val title: String,
    val subtitle: String,
    val hour: Int,
    val minute: Int,
    val defaultEnabled: Boolean,
)
