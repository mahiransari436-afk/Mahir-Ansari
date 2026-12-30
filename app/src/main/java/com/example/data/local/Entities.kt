package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_ayahs", primaryKeys = ["surahNumber", "ayahNumberInSurah"])
data class CachedAyahEntity(
    val surahNumber: Int,
    val ayahNumberInSurah: Int,
    val globalAyahNumber: Int,
    val arabicText: String,
    val englishText: String,
    val urduText: String,
    val hindiText: String,
    val juz: Int,
    val page: Int,
    val savedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "bookmarks", primaryKeys = ["surahNumber", "ayahNumberInSurah"])
data class BookmarkEntity(
    val surahNumber: Int,
    val ayahNumberInSurah: Int,
    val surahName: String,
    val arabicPreview: String,
    val englishPreview: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "favorite_ayahs", primaryKeys = ["surahNumber", "ayahNumberInSurah"])
data class FavoriteAyahEntity(
    val surahNumber: Int,
    val ayahNumberInSurah: Int,
    val surahName: String,
    val arabicText: String,
    val englishText: String,
    val urduText: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "tasbeeh_items")
data class TasbeehEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val arabic: String,
    val meaning: String,
    val currentCount: Int = 0,
    val targetCount: Int = 33,
    val totalLifetimeCount: Int = 0,
    val isCustom: Boolean = false,
)

@Entity(tableName = "favorite_duas")
data class FavoriteDuaEntity(
    @PrimaryKey val duaId: String,
    val savedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "favorite_hadiths")
data class FavoriteHadithEntity(
    @PrimaryKey val hadithId: String,
    val savedAt: Long = System.currentTimeMillis(),
)
