package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlayerState
import com.example.data.local.AppSettings
import com.example.data.local.BookmarkEntity
import com.example.data.local.FavoriteAyahEntity
import com.example.data.model.AyahItem
import com.example.data.model.ReciterOption
import com.example.data.static.QuranSurahCatalog
import com.example.ui.components.GoldOrnamentDivider
import com.example.ui.components.IslamicPatternOverlay
import com.example.ui.components.IslamicStarBadge
import com.example.ui.state.SurahUiState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LocalIslamicAccents

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderScreen(
    surahNumber: Int,
    surahUiState: SurahUiState,
    settings: AppSettings,
    audioState: AudioPlayerState,
    bookmarks: List<BookmarkEntity>,
    favorites: List<FavoriteAyahEntity>,
    offlineMessage: String?,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onDownloadOffline: () -> Unit,
    onClearOfflineMessage: () -> Unit,
    onPlayAyah: (List<AyahItem>, Int) -> Unit,
    onToggleBookmark: (AyahItem, Boolean) -> Unit,
    onToggleFavorite: (AyahItem, Boolean) -> Unit,
    onMarkLastRead: (Int) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onTranslationChange: (Boolean?, Boolean?, Boolean?) -> Unit,
    onReciterChange: (ReciterOption) -> Unit,
) {
    val context = LocalContext.current
    val accents = LocalIslamicAccents.current
    val meta = remember(surahNumber) { QuranSurahCatalog.getSurah(surahNumber) }
    var showOptionsSheet by remember { mutableStateOf(false) }

    LaunchedEffect(offlineMessage) {
        if (offlineMessage != null) {
            Toast.makeText(context, offlineMessage, Toast.LENGTH_SHORT).show()
            onClearOfflineMessage()
        }
    }

    val bookmarkKeys = remember(bookmarks) {
        bookmarks.map { it.surahNumber to it.ayahNumberInSurah }.toSet()
    }
    val favoriteKeys = remember(favorites) {
        favorites.map { it.surahNumber to it.ayahNumberInSurah }.toSet()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = meta.englishName,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "${meta.meaning} • ${meta.ayahCount} Ayat",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("reader_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                IconButton(
                    onClick = onDownloadOffline,
                    modifier = Modifier.testTag("reader_download_button"),
                ) {
                    Icon(
                        imageVector = if (surahUiState is SurahUiState.Loaded && surahUiState.isOfflineCached)
                            Icons.Filled.CheckCircle else Icons.Filled.CloudDownload,
                        contentDescription = "Save offline",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(
                    onClick = { showOptionsSheet = true },
                    modifier = Modifier.testTag("reader_options_button"),
                ) {
                    Icon(Icons.Filled.Tune, contentDescription = "Display and reciter options")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
            ),
        )

        when (surahUiState) {
            is SurahUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Loading Surah ${meta.englishName}...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            is SurahUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = meta.arabicName,
                            fontFamily = AmiriFontFamily,
                            fontSize = 36.sp,
                            color = accents.gold,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = surahUiState.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        ) {
                            Text("Retry Download")
                        }
                    }
                }
            }

            is SurahUiState.Loaded -> {
                val ayahs = surahUiState.ayahs
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = if (audioState.isVisible) 140.dp else 32.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Ornamental Surah Header Card
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldMid))),
                        ) {
                            IslamicPatternOverlay(
                                modifier = Modifier.matchParentSize(),
                                color = GoldBright.copy(alpha = 0.12f),
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = meta.arabicName,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 34.sp,
                                    color = GoldBright,
                                )
                                Text(
                                    text = "${meta.englishName} — ${meta.meaning}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                )
                                Text(
                                    text = "${meta.revelationType} • ${meta.ayahCount} Ayat • Juz ${meta.juzStart}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.8f),
                                )
                                Spacer(Modifier.height(12.dp))
                                GoldOrnamentDivider(color = GoldBright.copy(alpha = 0.65f))
                                if (surahNumber != 1 && surahNumber != 9) {
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 24.sp,
                                        color = Color.White,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = { onPlayAyah(ayahs, 0) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GoldBright,
                                        contentColor = EmeraldDeep,
                                    ),
                                    modifier = Modifier.testTag("reader_play_all_button"),
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Play Recitation", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    itemsIndexed(ayahs, key = { _, item -> "${item.surahNumber}_${item.ayahNumberInSurah}" }) { idx, ayah ->
                        val isPlayingThis = audioState.activeSurahNumber == surahNumber &&
                            audioState.activeAyahNumberInSurah == ayah.ayahNumberInSurah &&
                            audioState.isPlaying
                        val isBookmarked = (ayah.surahNumber to ayah.ayahNumberInSurah) in bookmarkKeys
                        val isFavorite = (ayah.surahNumber to ayah.ayahNumberInSurah) in favoriteKeys

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isPlayingThis) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isPlayingThis) 1.5.dp else 1.dp,
                                    color = if (isPlayingThis) accents.gold else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(20.dp),
                                ),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                // Top Action Bar for Ayah
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    IslamicStarBadge(
                                        numberText = ayah.ayahNumberInSurah.toString(),
                                        size = 38.dp,
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = {
                                            onMarkLastRead(ayah.ayahNumberInSurah)
                                            onPlayAyah(ayahs, idx)
                                        }) {
                                            Icon(
                                                imageVector = if (isPlayingThis) Icons.Filled.GraphicEq else Icons.Filled.PlayArrow,
                                                contentDescription = "Play Ayah ${ayah.ayahNumberInSurah}",
                                                tint = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                        IconButton(onClick = {
                                            onMarkLastRead(ayah.ayahNumberInSurah)
                                            onToggleBookmark(ayah, isBookmarked)
                                        }) {
                                            Icon(
                                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                                contentDescription = "Bookmark Ayah",
                                                tint = if (isBookmarked) accents.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        IconButton(onClick = { onToggleFavorite(ayah, isFavorite) }) {
                                            Icon(
                                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                                contentDescription = "Favorite Ayah",
                                                tint = if (isFavorite) Color(0xFFD64550) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        IconButton(onClick = {
                                            copyAyah(context, meta.englishName, ayah)
                                        }) {
                                            Icon(
                                                imageVector = Icons.Filled.ContentCopy,
                                                contentDescription = "Copy Ayah",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        IconButton(onClick = {
                                            shareAyah(context, meta.englishName, ayah)
                                        }) {
                                            Icon(
                                                imageVector = Icons.Filled.Share,
                                                contentDescription = "Share Ayah",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(12.dp))

                                // Arabic Text
                                Text(
                                    text = ayah.arabicText,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = settings.arabicFontSizeSp.sp,
                                    lineHeight = (settings.arabicFontSizeSp * 1.75f).sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                if (settings.showEnglish || settings.showUrdu || settings.showHindi) {
                                    Spacer(Modifier.height(12.dp))
                                    GoldOrnamentDivider()
                                }

                                if (settings.showEnglish && ayah.englishText.isNotBlank()) {
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = "ENGLISH",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accents.gold,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = ayah.englishText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }

                                if (settings.showUrdu && ayah.urduText.isNotBlank()) {
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = "URDU • اردو",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accents.gold,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = ayah.urduText,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 19.sp,
                                        lineHeight = 31.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }

                                if (settings.showHindi && ayah.hindiText.isNotBlank()) {
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = "HINDI • हिन्दी",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accents.gold,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = ayah.hindiText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showOptionsSheet) {
        ModalBottomSheet(onDismissRequest = { showOptionsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Reading Preferences", style = MaterialTheme.typography.titleLarge)

                Text(
                    text = "Arabic Font Size (${settings.arabicFontSizeSp.toInt()} sp)",
                    style = MaterialTheme.typography.labelLarge,
                )
                Slider(
                    value = settings.arabicFontSizeSp,
                    onValueChange = onFontSizeChange,
                    valueRange = 20f..40f,
                )

                Text("Translations", style = MaterialTheme.typography.labelLarge)
                TranslationToggleRow("English (Sahih Intl)", settings.showEnglish) {
                    onTranslationChange(it, null, null)
                }
                TranslationToggleRow("Urdu (Jalandhry)", settings.showUrdu) {
                    onTranslationChange(null, it, null)
                }
                TranslationToggleRow("Hindi (Suhel Farooq)", settings.showHindi) {
                    onTranslationChange(null, null, it)
                }

                Text("Audio Reciter", style = MaterialTheme.typography.labelLarge)
                ReciterOption.ALL.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { reciter ->
                            FilterChip(
                                selected = settings.selectedReciterId == reciter.id,
                                onClick = { onReciterChange(reciter) },
                                label = { Text(reciter.name.substringAfterLast(" "), maxLines = 1) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun TranslationToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun copyAyah(context: Context, surahName: String, ayah: AyahItem) {
    val text = "${ayah.arabicText}\n\n${ayah.englishText}\n— Surah $surahName ${ayah.surahNumber}:${ayah.ayahNumberInSurah}"
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("Quran Ayah", text))
    Toast.makeText(context, "Ayah copied to clipboard", Toast.LENGTH_SHORT).show()
}

private fun shareAyah(context: Context, surahName: String, ayah: AyahItem) {
    val text = "${ayah.arabicText}\n\n${ayah.englishText}\n\n${ayah.urduText}\n— Surah $surahName ${ayah.surahNumber}:${ayah.ayahNumberInSurah} (Al Quran Majeed)"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share Ayah"))
}
