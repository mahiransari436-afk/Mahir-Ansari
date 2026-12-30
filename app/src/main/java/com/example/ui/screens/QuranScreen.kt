package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AppSettings
import com.example.data.local.BookmarkEntity
import com.example.data.local.FavoriteAyahEntity
import com.example.data.model.SearchAyahResult
import com.example.data.model.SurahMeta
import com.example.data.static.QuranSurahCatalog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.IslamicStarBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LocalIslamicAccents
import kotlinx.coroutines.delay

private enum class QuranTab(val label: String) {
    ALL("All 114"),
    OFFLINE("Offline"),
    MECCAN("Meccan"),
    MEDINAN("Medinan"),
    BOOKMARKS("Bookmarks"),
    FAVORITES("Favorites"),
    SEARCH_AYAT("Search Ayat"),
}

@Composable
fun QuranScreen(
    settings: AppSettings,
    cachedSurahNumbers: Set<Int>,
    bookmarks: List<BookmarkEntity>,
    favoriteAyahs: List<FavoriteAyahEntity>,
    searchResults: List<SearchAyahResult>,
    isSearching: Boolean,
    onSearchAyahs: (String) -> Unit,
    onOpenSurah: (Int) -> Unit,
    onRemoveBookmark: (Int, Int) -> Unit,
    onRemoveFavorite: (Int, Int) -> Unit,
) {
    val accents = LocalIslamicAccents.current
    var query by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(QuranTab.ALL) }

    LaunchedEffect(query, selectedTab) {
        if (selectedTab == QuranTab.SEARCH_AYAT && query.trim().length >= 2) {
            delay(350L)
            onSearchAyahs(query)
        }
    }

    val filteredSurahs = remember(query, selectedTab, cachedSurahNumbers) {
        val base = when (selectedTab) {
            QuranTab.ALL -> QuranSurahCatalog.ALL_SURAHS
            QuranTab.OFFLINE -> QuranSurahCatalog.ALL_SURAHS.filter { it.number in cachedSurahNumbers }
            QuranTab.MECCAN -> QuranSurahCatalog.ALL_SURAHS.filter { it.revelationType == "Meccan" }
            QuranTab.MEDINAN -> QuranSurahCatalog.ALL_SURAHS.filter { it.revelationType == "Medinan" }
            else -> emptyList()
        }
        val q = query.trim().lowercase()
        if (q.isEmpty()) base
        else base.filter {
            it.englishName.lowercase().contains(q) ||
                it.meaning.lowercase().contains(q) ||
                it.arabicName.contains(q) ||
                it.number.toString() == q
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Ornamental Quran Header Banner
        item {
            val lastRead = settings.lastRead
            val lastMeta = QuranSurahCatalog.getSurah(lastRead?.surahNumber ?: 1)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable { onOpenSurah(lastMeta.number) }
                    .testTag("quran_banner_card"),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_quran_header),
                    contentDescription = "Illuminated Holy Quran manuscript",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    EmeraldDeep.copy(alpha = 0.94f),
                                    EmeraldDeep.copy(alpha = 0.60f),
                                    EmeraldDeep.copy(alpha = 0.25f),
                                )
                            )
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "الْقُرْآنُ الْكَرِيمُ",
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp,
                            color = GoldBright,
                        )
                        Text(
                            text = "The Holy Quran",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Continue: ${lastMeta.englishName} (${lastRead?.ayahNumberInSurah ?: 1})",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.92f),
                        )
                        Text(
                            text = "• ${cachedSurahNumbers.size} offline",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldBright,
                        )
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        if (selectedTab == QuranTab.SEARCH_AYAT) "Search verses (e.g., mercy, patience)..."
                        else "Search Surah by name, meaning, or number...",
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_search_input"),
            )
        }

        // Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QuranTab.entries) { tab ->
                    FilterChip(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        label = { Text(tab.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.testTag("quran_tab_${tab.name.lowercase()}"),
                    )
                }
            }
        }

        // Content based on active tab
        when (selectedTab) {
            QuranTab.BOOKMARKS -> {
                if (bookmarks.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.Bookmark,
                            title = "No bookmarks yet",
                            message = "Tap the bookmark icon on any Ayah while reading to save your spot.",
                        )
                    }
                } else {
                    items(bookmarks, key = { "bm_${it.surahNumber}_${it.ayahNumberInSurah}" }) { bm ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenSurah(bm.surahNumber) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                        ) {
                            Row(
                                modifier = Modifier
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IslamicStarBadge("${bm.surahNumber}:${bm.ayahNumberInSurah}", size = 46.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${bm.surahName} • Ayah ${bm.ayahNumberInSurah}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = bm.englishPreview,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                IconButton(onClick = { onRemoveBookmark(bm.surahNumber, bm.ayahNumberInSurah) }) {
                                    Icon(
                                        Icons.Filled.DeleteOutline,
                                        contentDescription = "Remove bookmark",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            QuranTab.FAVORITES -> {
                if (favoriteAyahs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.Favorite,
                            title = "No favorite Ayat yet",
                            message = "Save verses that inspire your heart by tapping the heart icon while reading.",
                        )
                    }
                } else {
                    items(favoriteAyahs, key = { "fav_${it.surahNumber}_${it.ayahNumberInSurah}" }) { fav ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenSurah(fav.surahNumber) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                        ) {
                            Column(
                                modifier = Modifier
                                    .border(1.dp, accents.gold.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                                    .padding(14.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${fav.surahName} • Ayah ${fav.ayahNumberInSurah}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = accents.gold,
                                    )
                                    IconButton(onClick = { onRemoveFavorite(fav.surahNumber, fav.ayahNumberInSurah) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove favorite")
                                    }
                                }
                                Text(
                                    text = fav.arabicText,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 20.sp,
                                    lineHeight = 34.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = fav.englishText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            QuranTab.SEARCH_AYAT -> {
                if (isSearching) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                } else if (query.trim().length < 2) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.Search,
                            title = "Search across the Holy Quran",
                            message = "Type at least 2 characters above to search verses in offline cache and Sahih International.",
                        )
                    }
                } else if (searchResults.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.Search,
                            title = "No matching Ayat found",
                            message = "Try a different keyword such as mercy, light, patience, or forgiveness.",
                        )
                    }
                } else {
                    items(searchResults, key = { "sr_${it.surahNumber}_${it.ayahNumberInSurah}_${it.edition}" }) { res ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenSurah(res.surahNumber) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                        ) {
                            Column(
                                modifier = Modifier
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                                    .padding(14.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "${res.surahName} ${res.surahNumber}:${res.ayahNumberInSurah}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = res.edition,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accents.gold,
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = res.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                if (filteredSurahs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.Search,
                            title = "No Surahs match",
                            message = "Try another Surah name or number from 1 to 114.",
                        )
                    }
                } else {
                    items(filteredSurahs, key = { it.number }) { surah ->
                        SurahRowCard(
                            surah = surah,
                            isOffline = surah.number in cachedSurahNumbers,
                            onClick = { onOpenSurah(surah.number) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahRowCard(
    surah: SurahMeta,
    isOffline: Boolean,
    onClick: () -> Unit,
) {
    val accents = LocalIslamicAccents.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("surah_row_${surah.number}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IslamicStarBadge(
                numberText = surah.number.toString(),
                size = 44.dp,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = surah.englishName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (isOffline) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Available offline",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
                Text(
                    text = "${surah.meaning} • ${surah.revelationType} • ${surah.ayahCount} Ayat",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = surah.arabicName,
                fontFamily = AmiriFontFamily,
                fontSize = 21.sp,
                color = accents.gold,
            )
        }
    }
}
