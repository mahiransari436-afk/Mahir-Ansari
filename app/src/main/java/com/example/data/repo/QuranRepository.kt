package com.example.data.repo

import com.example.data.local.BookmarkEntity
import com.example.data.local.CachedAyahEntity
import com.example.data.local.FavoriteAyahEntity
import com.example.data.local.QuranDao
import com.example.data.model.AyahItem
import com.example.data.model.SearchAyahResult
import com.example.data.remote.AlQuranApi
import com.example.data.static.QuranSurahCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

sealed interface SurahLoadResult {
    data class Success(val ayahs: List<AyahItem>, val isOfflineCached: Boolean) : SurahLoadResult
    data class Error(val message: String) : SurahLoadResult
}

class QuranRepository(
    private val quranDao: QuranDao,
    private val api: AlQuranApi,
) {
    val cachedSurahNumbers: Flow<List<Int>> = quranDao.observeCachedSurahNumbers()
    val bookmarks: Flow<List<BookmarkEntity>> = quranDao.observeBookmarks()
    val favoriteAyahs: Flow<List<FavoriteAyahEntity>> = quranDao.observeFavoriteAyahs()

    suspend fun getSurahAyahs(surahNumber: Int, forceRefresh: Boolean = false): SurahLoadResult =
        withContext(Dispatchers.IO) {
            if (!forceRefresh) {
                val cached = quranDao.getCachedSurah(surahNumber)
                if (cached.isNotEmpty()) {
                    return@withContext SurahLoadResult.Success(
                        ayahs = cached.map { it.toModel() },
                        isOfflineCached = true,
                    )
                }
                val bundled = QuranSurahCatalog.BUNDLED_AYAHS[surahNumber]
                if (!bundled.isNullOrEmpty()) {
                    quranDao.insertAyahs(bundled.map { it.toEntity() })
                    return@withContext SurahLoadResult.Success(bundled, isOfflineCached = true)
                }
            }

            try {
                val response = api.getSurahWithTranslations(surahNumber)
                val editions = response.data
                if (response.code == 200 && !editions.isNullOrEmpty()) {
                    val arabicEdition = editions.firstOrNull { it.edition?.identifier == "quran-uthmani" }
                        ?: editions.first()
                    val englishEdition = editions.firstOrNull { it.edition?.identifier == "en.sahih" }
                    val urduEdition = editions.firstOrNull { it.edition?.identifier == "ur.jalandhry" }
                    val hindiEdition = editions.firstOrNull { it.edition?.identifier == "hi.hindi" }

                    val items = arabicEdition.ayahs.mapIndexed { idx, ar ->
                        AyahItem(
                            surahNumber = surahNumber,
                            ayahNumberInSurah = ar.numberInSurah,
                            globalAyahNumber = ar.number,
                            arabicText = ar.text,
                            englishText = englishEdition?.ayahs?.getOrNull(idx)?.text.orEmpty(),
                            urduText = urduEdition?.ayahs?.getOrNull(idx)?.text.orEmpty(),
                            hindiText = hindiEdition?.ayahs?.getOrNull(idx)?.text.orEmpty(),
                            juz = ar.juz,
                            page = ar.page,
                        )
                    }
                    quranDao.insertAyahs(items.map { it.toEntity() })
                    SurahLoadResult.Success(items, isOfflineCached = true)
                } else {
                    val fallback = QuranSurahCatalog.BUNDLED_AYAHS[surahNumber]
                    if (!fallback.isNullOrEmpty()) {
                        SurahLoadResult.Success(fallback, isOfflineCached = true)
                    } else {
                        SurahLoadResult.Error("Unable to load Surah $surahNumber right now. Please check your connection.")
                    }
                }
            } catch (e: Exception) {
                val cached = quranDao.getCachedSurah(surahNumber)
                if (cached.isNotEmpty()) {
                    SurahLoadResult.Success(cached.map { it.toModel() }, isOfflineCached = true)
                } else {
                    val bundled = QuranSurahCatalog.BUNDLED_AYAHS[surahNumber]
                    if (!bundled.isNullOrEmpty()) {
                        SurahLoadResult.Success(bundled, isOfflineCached = true)
                    } else {
                        SurahLoadResult.Error("Offline mode: connect to the internet once to download Surah ${QuranSurahCatalog.getSurah(surahNumber).englishName} for permanent offline reading.")
                    }
                }
            }
        }

    suspend fun searchAyahs(query: String): List<SearchAyahResult> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()

        val results = mutableListOf<SearchAyahResult>()
        // Search local Room cache first
        val localMatches = quranDao.searchCachedAyahs(trimmed)
        localMatches.forEach { entity ->
            val surahName = QuranSurahCatalog.getSurah(entity.surahNumber).englishName
            val preview = when {
                entity.englishText.contains(trimmed, ignoreCase = true) -> entity.englishText
                entity.urduText.contains(trimmed, ignoreCase = true) -> entity.urduText
                entity.hindiText.contains(trimmed, ignoreCase = true) -> entity.hindiText
                else -> entity.arabicText
            }
            results.add(
                SearchAyahResult(
                    surahNumber = entity.surahNumber,
                    surahName = surahName,
                    ayahNumberInSurah = entity.ayahNumberInSurah,
                    text = preview,
                    edition = "Offline",
                )
            )
        }

        // Also search bundled Surahs if not yet cached
        if (results.size < 10) {
            QuranSurahCatalog.BUNDLED_AYAHS.values.flatten().forEach { ayah ->
                val matches = ayah.englishText.contains(trimmed, ignoreCase = true) ||
                    ayah.arabicText.contains(trimmed, ignoreCase = true) ||
                    ayah.urduText.contains(trimmed, ignoreCase = true) ||
                    ayah.hindiText.contains(trimmed, ignoreCase = true)
                if (matches && results.none { it.surahNumber == ayah.surahNumber && it.ayahNumberInSurah == ayah.ayahNumberInSurah }) {
                    results.add(
                        SearchAyahResult(
                            surahNumber = ayah.surahNumber,
                            surahName = QuranSurahCatalog.getSurah(ayah.surahNumber).englishName,
                            ayahNumberInSurah = ayah.ayahNumberInSurah,
                            text = if (ayah.englishText.contains(trimmed, ignoreCase = true)) ayah.englishText else ayah.arabicText,
                            edition = "Offline",
                        )
                    )
                }
            }
        }

        // Supplement with authentic online API search when available
        try {
            val remote = api.searchAyahs(trimmed, "en.sahih")
            remote.data?.matches?.take(25)?.forEach { m ->
                if (results.none { it.surahNumber == m.surah.number && it.ayahNumberInSurah == m.numberInSurah }) {
                    results.add(
                        SearchAyahResult(
                            surahNumber = m.surah.number,
                            surahName = m.surah.englishName,
                            ayahNumberInSurah = m.numberInSurah,
                            text = m.text,
                            edition = "Sahih Intl",
                        )
                    )
                }
            }
        } catch (_: Exception) {
            // Silently stay offline
        }
        results.take(40)
    }

    suspend fun toggleBookmark(ayah: AyahItem, surahName: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            quranDao.deleteBookmark(ayah.surahNumber, ayah.ayahNumberInSurah)
        } else {
            quranDao.insertBookmark(
                BookmarkEntity(
                    surahNumber = ayah.surahNumber,
                    ayahNumberInSurah = ayah.ayahNumberInSurah,
                    surahName = surahName,
                    arabicPreview = ayah.arabicText.take(120),
                    englishPreview = ayah.englishText.take(140),
                )
            )
        }
    }

    suspend fun toggleFavorite(ayah: AyahItem, surahName: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            quranDao.deleteFavoriteAyah(ayah.surahNumber, ayah.ayahNumberInSurah)
        } else {
            quranDao.insertFavoriteAyah(
                FavoriteAyahEntity(
                    surahNumber = ayah.surahNumber,
                    ayahNumberInSurah = ayah.ayahNumberInSurah,
                    surahName = surahName,
                    arabicText = ayah.arabicText,
                    englishText = ayah.englishText,
                    urduText = ayah.urduText,
                )
            )
        }
    }

    suspend fun removeBookmark(surahNumber: Int, ayahNumber: Int) {
        quranDao.deleteBookmark(surahNumber, ayahNumber)
    }

    suspend fun removeFavorite(surahNumber: Int, ayahNumber: Int) {
        quranDao.deleteFavoriteAyah(surahNumber, ayahNumber)
    }

    private fun CachedAyahEntity.toModel() = AyahItem(
        surahNumber = surahNumber,
        ayahNumberInSurah = ayahNumberInSurah,
        globalAyahNumber = globalAyahNumber,
        arabicText = arabicText,
        englishText = englishText,
        urduText = urduText,
        hindiText = hindiText,
        juz = juz,
        page = page,
    )

    private fun AyahItem.toEntity() = CachedAyahEntity(
        surahNumber = surahNumber,
        ayahNumberInSurah = ayahNumberInSurah,
        globalAyahNumber = globalAyahNumber,
        arabicText = arabicText,
        englishText = englishText,
        urduText = urduText,
        hindiText = hindiText,
        juz = juz,
        page = page,
    )
}
