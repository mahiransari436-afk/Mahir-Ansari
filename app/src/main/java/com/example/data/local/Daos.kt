package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {
    @Query("SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumberInSurah ASC")
    suspend fun getCachedSurah(surahNumber: Int): List<CachedAyahEntity>

    @Query("SELECT DISTINCT surahNumber FROM cached_ayahs ORDER BY surahNumber ASC")
    fun observeCachedSurahNumbers(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<CachedAyahEntity>)

    @Query("SELECT * FROM cached_ayahs WHERE arabicText LIKE '%' || :query || '%' OR englishText LIKE '%' || :query || '%' OR urduText LIKE '%' || :query || '%' OR hindiText LIKE '%' || :query || '%' LIMIT 50")
    suspend fun searchCachedAyahs(query: String): List<CachedAyahEntity>

    @Query("SELECT COUNT(*) FROM cached_ayahs WHERE surahNumber = :surahNumber")
    suspend fun countCachedAyahs(surahNumber: Int): Int

    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE surahNumber = :surahNumber AND ayahNumberInSurah = :ayahNumber")
    suspend fun deleteBookmark(surahNumber: Int, ayahNumber: Int)

    // Favorites
    @Query("SELECT * FROM favorite_ayahs ORDER BY createdAt DESC")
    fun observeFavoriteAyahs(): Flow<List<FavoriteAyahEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteAyah(fav: FavoriteAyahEntity)

    @Query("DELETE FROM favorite_ayahs WHERE surahNumber = :surahNumber AND ayahNumberInSurah = :ayahNumber")
    suspend fun deleteFavoriteAyah(surahNumber: Int, ayahNumber: Int)
}

@Dao
interface TasbeehDao {
    @Query("SELECT * FROM tasbeeh_items ORDER BY isCustom ASC, id ASC")
    fun observeAll(): Flow<List<TasbeehEntity>>

    @Query("SELECT COUNT(*) FROM tasbeeh_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<TasbeehEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: TasbeehEntity): Long

    @Update
    suspend fun update(item: TasbeehEntity)

    @Delete
    suspend fun delete(item: TasbeehEntity)

    @Query("SELECT COALESCE(SUM(totalLifetimeCount), 0) FROM tasbeeh_items")
    fun observeTotalLifetime(): Flow<Int>
}

@Dao
interface IslamicFavoritesDao {
    @Query("SELECT duaId FROM favorite_duas")
    fun observeFavoriteDuaIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteDua(entity: FavoriteDuaEntity)

    @Query("DELETE FROM favorite_duas WHERE duaId = :duaId")
    suspend fun removeFavoriteDua(duaId: String)

    @Query("SELECT hadithId FROM favorite_hadiths")
    fun observeFavoriteHadithIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteHadith(entity: FavoriteHadithEntity)

    @Query("DELETE FROM favorite_hadiths WHERE hadithId = :hadithId")
    suspend fun removeFavoriteHadith(hadithId: String)
}
