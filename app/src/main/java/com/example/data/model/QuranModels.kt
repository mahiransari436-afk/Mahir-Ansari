package com.example.data.model

enum class RepeatMode {
    OFF,
    AYAH,
    SURAH,
}

data class SurahMeta(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val meaning: String,
    val revelationType: String, // "Meccan" or "Medinan"
    val ayahCount: Int,
    val juzStart: Int,
    val isBundledOffline: Boolean = false,
)

data class AyahItem(
    val surahNumber: Int,
    val ayahNumberInSurah: Int,
    val globalAyahNumber: Int,
    val arabicText: String,
    val englishText: String,
    val urduText: String,
    val hindiText: String,
    val juz: Int = 1,
    val page: Int = 1,
)

data class ReciterOption(
    val id: String,
    val name: String,
    val style: String,
    val bitrate: Int = 128,
) {
    fun audioUrlFor(globalAyahNumber: Int): String =
        "https://cdn.islamic.network/quran/audio/$bitrate/$id/$globalAyahNumber.mp3"

    companion object {
        val ALL = listOf(
            ReciterOption("ar.alafasy", "Mishary Rashid Alafasy", "Murattal • Kuwait", 128),
            ReciterOption("ar.husary", "Mahmoud Khalil Al-Husary", "Tajweed • Egypt", 128),
            ReciterOption("ar.minshawi", "Muhammad Siddiq Al-Minshawi", "Murattal • Egypt", 128),
            ReciterOption("ar.abdulbasitmurattal", "Abdul Basit Abdus Samad", "Murattal • Egypt", 192),
        )
    }
}

data class LastReadPosition(
    val surahNumber: Int,
    val ayahNumberInSurah: Int,
    val surahName: String,
    val timestamp: Long,
)

data class SearchAyahResult(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumberInSurah: Int,
    val text: String,
    val edition: String,
)
