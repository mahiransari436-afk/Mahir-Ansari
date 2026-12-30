package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.ThemeMode
import com.example.ui.components.FloatingAudioPlayerBar
import com.example.ui.screens.DailyDuasScreen
import com.example.ui.screens.DailyHadithScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IslamicCalendarScreen
import com.example.ui.screens.IslamicKnowledgeScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.NamesOfAllahScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.RamadanScheduleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.ui.screens.TasbeehScreen
import com.example.ui.screens.ZakatCalculatorScreen
import com.example.ui.state.MainViewModel
import com.example.ui.theme.AlQuranMajeedTheme
import com.example.ui.theme.LocalIslamicAccents

private data class TopTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val TOP_TABS = listOf(
    TopTab("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    TopTab("quran", "Quran", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    TopTab("prayer", "Prayer", Icons.Filled.AccessTime, Icons.Outlined.AccessTime),
    TopTab("qibla", "Qibla", Icons.Filled.Explore, Icons.Outlined.Explore),
    TopTab("more", "More", Icons.Filled.GridView, Icons.Outlined.GridView),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            val settings by vm.settings.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val useDark = when (settings.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            AlQuranMajeedTheme(darkTheme = useDark) {
                AlQuranAppRoot(vm = vm)
            }
        }
    }
}

@Composable
private fun AlQuranAppRoot(vm: MainViewModel) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: "home"
    val showBottomBar = TOP_TABS.any { it.route == currentRoute }

    val settings by vm.settings.collectAsStateWithLifecycle()
    val prayerDashboard by vm.prayerDashboard.collectAsStateWithLifecycle()
    val cachedSurahs by vm.cachedSurahNumbers.collectAsStateWithLifecycle()
    val bookmarks by vm.bookmarks.collectAsStateWithLifecycle()
    val favoriteAyahs by vm.favoriteAyahs.collectAsStateWithLifecycle()
    val searchResults by vm.searchResults.collectAsStateWithLifecycle()
    val isSearching by vm.isSearching.collectAsStateWithLifecycle()
    val surahUiState by vm.surahUiState.collectAsStateWithLifecycle()
    val audioState by vm.audioState.collectAsStateWithLifecycle()
    val tasbeehItems by vm.tasbeehItems.collectAsStateWithLifecycle()
    val totalLifetimeTasbeeh by vm.totalLifetimeTasbeeh.collectAsStateWithLifecycle()
    val favoriteDuaIds by vm.favoriteDuaIds.collectAsStateWithLifecycle()
    val favoriteHadithIds by vm.favoriteHadithIds.collectAsStateWithLifecycle()
    val locationMessage by vm.locationMessage.collectAsStateWithLifecycle()
    val offlineMessage by vm.offlineDownloadMessage.collectAsStateWithLifecycle()

    val navigateTo: (String) -> Unit = { route ->
        if (TOP_TABS.any { it.route == route }) {
            navController.navigate(route) {
                popUpTo("home") { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        } else {
            navController.navigate(route)
        }
    }

    val openSurah: (Int) -> Unit = { surahNum ->
        navController.navigate("reader/$surahNum")
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showBottomBar && !useRail) {
                    val accents = LocalIslamicAccents.current
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        TOP_TABS.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    indicatorColor = accents.goldContainer,
                                ),
                                modifier = Modifier.testTag("nav_${tab.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
            ) {
                if (showBottomBar && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        TOP_TABS.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        composable("home") {
                            HomeScreen(
                                settings = settings,
                                prayerDashboard = prayerDashboard,
                                todayTasbeehCount = vm.getTodayTasbeehCount(settings),
                                onOpenSurah = openSurah,
                                onNavigate = navigateTo,
                            )
                        }
                        composable("quran") {
                            QuranScreen(
                                settings = settings,
                                cachedSurahNumbers = cachedSurahs,
                                bookmarks = bookmarks,
                                favoriteAyahs = favoriteAyahs,
                                searchResults = searchResults,
                                isSearching = isSearching,
                                onSearchAyahs = vm::searchAyahs,
                                onOpenSurah = openSurah,
                                onRemoveBookmark = vm::removeBookmark,
                                onRemoveFavorite = vm::removeFavoriteAyah,
                            )
                        }
                        composable(
                            route = "reader/{surahNumber}",
                            arguments = listOf(navArgument("surahNumber") { type = NavType.IntType }),
                        ) { entry ->
                            val surahNum = entry.arguments?.getInt("surahNumber") ?: 1
                            LaunchedEffect(surahNum) {
                                vm.loadSurah(surahNum)
                            }
                            SurahReaderScreen(
                                surahNumber = surahNum,
                                surahUiState = surahUiState,
                                settings = settings,
                                audioState = audioState,
                                bookmarks = bookmarks,
                                favorites = favoriteAyahs,
                                offlineMessage = offlineMessage,
                                onBack = { navController.popBackStack() },
                                onRetry = { vm.loadSurah(surahNum, forceRefresh = true) },
                                onDownloadOffline = { vm.downloadSurahForOffline(surahNum) },
                                onClearOfflineMessage = vm::clearOfflineMessage,
                                onPlayAyah = { ayahs, idx -> vm.playAyah(surahNum, ayahs, idx) },
                                onToggleBookmark = vm::toggleBookmark,
                                onToggleFavorite = vm::toggleFavoriteAyah,
                                onMarkLastRead = { ayahNum -> vm.markLastRead(surahNum, ayahNum) },
                                onFontSizeChange = vm::setArabicFontSize,
                                onTranslationChange = vm::setTranslationVisibility,
                                onReciterChange = vm::setReciter,
                            )
                        }
                        composable("prayer") {
                            PrayerTimesScreen(
                                settings = settings,
                                prayerDashboard = prayerDashboard,
                                locationMessage = locationMessage,
                                onDetectGps = vm::detectGpsLocation,
                                onSelectCity = vm::selectCity,
                                onSelectCalcMethod = vm::setCalculationMethod,
                                onSelectJuristic = vm::setJuristicMethod,
                                onTogglePrayerNotif = vm::setPrayerNotifEnabled,
                                onSendTestNotif = vm::sendTestPrayerNotification,
                                onClearLocationMessage = vm::clearLocationMessage,
                                onOpenRamadan = { navController.navigate("ramadan") },
                            )
                        }
                        composable("qibla") {
                            QiblaScreen(
                                settings = settings,
                                onDetectGps = vm::detectGpsLocation,
                            )
                        }
                        composable("more") {
                            MoreHubScreen(onNavigate = navigateTo)
                        }
                        composable("calendar") {
                            IslamicCalendarScreen(onBack = { navController.popBackStack() })
                        }
                        composable("ramadan") {
                            RamadanScheduleScreen(
                                settings = settings,
                                onBack = { navController.popBackStack() },
                            )
                        }
                        composable("tasbeeh") {
                            TasbeehScreen(
                                settings = settings,
                                items = tasbeehItems,
                                todayCount = vm.getTodayTasbeehCount(settings),
                                totalLifetimeCount = totalLifetimeTasbeeh,
                                onBack = { navController.popBackStack() },
                                onIncrement = vm::incrementTasbeeh,
                                onReset = vm::resetTasbeeh,
                                onAddCustom = vm::addCustomTasbeeh,
                                onDeleteCustom = vm::deleteCustomTasbeeh,
                                onToggleHaptic = vm::setTasbeehHaptic,
                                onSetDailyGoal = vm::setDailyTasbeehGoal,
                            )
                        }
                        composable("names") {
                            NamesOfAllahScreen(onBack = { navController.popBackStack() })
                        }
                        composable("duas") {
                            DailyDuasScreen(
                                favoriteIds = favoriteDuaIds,
                                onToggleFavorite = vm::toggleFavoriteDua,
                                onBack = { navController.popBackStack() },
                            )
                        }
                        composable("hadith") {
                            DailyHadithScreen(
                                favoriteIds = favoriteHadithIds,
                                onToggleFavorite = vm::toggleFavoriteHadith,
                                onBack = { navController.popBackStack() },
                            )
                        }
                        composable("zakat") {
                            ZakatCalculatorScreen(
                                settings = settings,
                                onCurrencyChange = vm::setZakatCurrency,
                                onBack = { navController.popBackStack() },
                            )
                        }
                        composable("knowledge") {
                            IslamicKnowledgeScreen(onBack = { navController.popBackStack() })
                        }
                        composable("settings") {
                            SettingsScreen(
                                settings = settings,
                                cachedSurahCount = cachedSurahs.size,
                                onThemeModeChange = vm::setThemeMode,
                                onFontSizeChange = vm::setArabicFontSize,
                                onTranslationChange = vm::setTranslationVisibility,
                                onReciterChange = vm::setReciter,
                                onReminderToggle = vm::setReminderEnabled,
                                onBack = { navController.popBackStack() },
                            )
                        }
                    }

                    // Persistent Floating Audio Recitation Player
                    FloatingAudioPlayerBar(
                        state = audioState,
                        onTogglePlayPause = vm.audioPlayer::togglePlayPause,
                        onPrevious = vm.audioPlayer::playPrevious,
                        onNext = vm.audioPlayer::playNext,
                        onCycleRepeat = vm.audioPlayer::cycleRepeatMode,
                        onDismiss = vm.audioPlayer::stopAndDismiss,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .then(
                                if (!showBottomBar) Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                                else Modifier
                            ),
                    )
                }
            }
        }
    }
}
