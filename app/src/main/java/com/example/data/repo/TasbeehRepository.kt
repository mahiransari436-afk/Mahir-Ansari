package com.example.data.repo

import com.example.data.local.FavoriteDuaEntity
import com.example.data.local.FavoriteHadithEntity
import com.example.data.local.IslamicFavoritesDao
import com.example.data.local.TasbeehDao
import com.example.data.local.TasbeehEntity
import kotlinx.coroutines.flow.Flow

class TasbeehRepository(
    private val dao: TasbeehDao,
    private val favoritesDao: IslamicFavoritesDao,
) {
    val allTasbeehs: Flow<List<TasbeehEntity>> = dao.observeAll()
    val totalLifetimeCount: Flow<Int> = dao.observeTotalLifetime()
    val favoriteDuaIds: Flow<List<String>> = favoritesDao.observeFavoriteDuaIds()
    val favoriteHadithIds: Flow<List<String>> = favoritesDao.observeFavoriteHadithIds()

    suspend fun ensureDefaultsSeeded() {
        if (dao.count() == 0) {
            dao.insertAll(
                listOf(
                    TasbeehEntity(
                        title = "SubhanAllah",
                        arabic = "سُبْحَانَ اللَّهِ",
                        meaning = "Glory be to Allah",
                        targetCount = 33,
                    ),
                    TasbeehEntity(
                        title = "Alhamdulillah",
                        arabic = "الْحَمْدُ لِلَّهِ",
                        meaning = "All praise is due to Allah",
                        targetCount = 33,
                    ),
                    TasbeehEntity(
                        title = "Allahu Akbar",
                        arabic = "اللَّهُ أَكْبَرُ",
                        meaning = "Allah is the Greatest",
                        targetCount = 34,
                    ),
                    TasbeehEntity(
                        title = "Astaghfirullah",
                        arabic = "أَسْتَغْفِرُ اللَّهَ",
                        meaning = "I seek forgiveness from Allah",
                        targetCount = 100,
                    ),
                    TasbeehEntity(
                        title = "La ilaha illallah",
                        arabic = "لَا إِلَهَ إِلَّا اللَّهُ",
                        meaning = "There is no deity worthy of worship except Allah",
                        targetCount = 100,
                    ),
                    TasbeehEntity(
                        title = "Durood Sharif",
                        arabic = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ",
                        meaning = "O Allah, send peace and blessings upon Muhammad",
                        targetCount = 100,
                    ),
                )
            )
        }
    }

    suspend fun increment(item: TasbeehEntity): TasbeehEntity {
        val nextCount = if (item.currentCount >= item.targetCount) 1 else item.currentCount + 1
        val updated = item.copy(
            currentCount = nextCount,
            totalLifetimeCount = item.totalLifetimeCount + 1,
        )
        dao.update(updated)
        return updated
    }

    suspend fun reset(item: TasbeehEntity) {
        dao.update(item.copy(currentCount = 0))
    }

    suspend fun addCustom(title: String, arabic: String, meaning: String, target: Int): Long {
        return dao.insert(
            TasbeehEntity(
                title = title.trim(),
                arabic = arabic.trim().ifEmpty { title.trim() },
                meaning = meaning.trim().ifEmpty { "Custom Dhikr" },
                targetCount = target.coerceIn(1, 10000),
                isCustom = true,
            )
        )
    }

    suspend fun deleteCustom(item: TasbeehEntity) {
        if (item.isCustom) {
            dao.delete(item)
        }
    }

    suspend fun toggleFavoriteDua(duaId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) favoritesDao.removeFavoriteDua(duaId)
        else favoritesDao.addFavoriteDua(FavoriteDuaEntity(duaId))
    }

    suspend fun toggleFavoriteHadith(hadithId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) favoritesDao.removeFavoriteHadith(hadithId)
        else favoritesDao.addFavoriteHadith(FavoriteHadithEntity(hadithId))
    }
}
