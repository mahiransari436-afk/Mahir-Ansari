package com.example.ui.state

import android.annotation.SuppressLint
import android.app.Application
import android.location.Geocoder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AlQuranApp
import com.example.audio.AudioPlayerState
import com.example.audio.QuranAudioPlayer
import com.example.data.local.AppSettings
import com.example.data.local.BookmarkEntity
import com.example.data.local.FavoriteAyahEntity
import com.example.data.local.TasbeehEntity
import com.example.data.model.AyahItem
import com.example.data.model.CalculationMethod
import com.example.data.model.CityLocation
import com.example.data.model.HijriDate
import com.example.data.model.JuristicMethod
import com.example.data.model.PrayerName
import com.example.data.model.PrayerSchedule
import com.example.data.model.ReciterOption
import com.example.data.model.SearchAyahResult
import com.example.data.model.ThemeMode
import com.example.data.repo.SurahLoadResult
import com.example.data.static.QuranSurahCatalog
import com.example.notifications.CHANNEL_DAILY_ID
import com.example.notifications.IslamicNotificationHelper
import com.example.util.HijriCalendarUtil
import com.example.util.PrayerTimeCalculator
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

sealed interface SurahUiState {
    data object Loading : SurahUiState
    data class Loaded(val ayahs: List<AyahItem>, val isOfflineCached: Boolean) : SurahUiState
    data class Error(val message: String) : SurahUiState
}

data class PrayerDashboardState(
    val nowMillis: Long = System.currentTimeMillis(),
    val todaySchedule: PrayerSchedule? = null,
    val nextPrayer: PrayerTimeCalculator.NextPrayerInfo? = null,
    val hijriDate: HijriDate = HijriCalendarUtil.gregorianToHijri(System.currentTimeMillis()),
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AlQuranApp
    private val prefs = app.preferences
    private val quranRepo = app.quranRepository
    private val tasbeehRepo = app.tasbeehRepository

    val audioPlayer = QuranAudioPlayer()
    val audioState: StateFlow<AudioPlayerState> = audioPlayer.state

    val settings: StateFlow<AppSettings> = prefs.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppSettings(),
    )

    val cachedSurahNumbers: StateFlow<Set<Int>> = quranRepo.cachedSurahNumbers
        .combine(MutableStateFlow(QuranSurahCatalog.BUNDLED_AYAHS.keys)) { cached, bundled ->
            cached.toSet() + bundled
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), QuranSurahCatalog.BUNDLED_AYAHS.keys)

    val bookmarks: StateFlow<List<BookmarkEntity>> = quranRepo.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteAyahs: StateFlow<List<FavoriteAyahEntity>> = quranRepo.favoriteAyahs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasbeehItems: StateFlow<List<TasbeehEntity>> = tasbeehRepo.allTasbeehs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalLifetimeTasbeeh: StateFlow<Int> = tasbeehRepo.totalLifetimeCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val favoriteDuaIds: StateFlow<Set<String>> = tasbeehRepo.favoriteDuaIds
        .combine(MutableStateFlow(emptySet<String>())) { ids, _ -> ids.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val favoriteHadithIds: StateFlow<Set<String>> = tasbeehRepo.favoriteHadithIds
        .combine(MutableStateFlow(emptySet<String>())) { ids, _ -> ids.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())

    val prayerDashboard: StateFlow<PrayerDashboardState> = combine(
        _nowMillis,
        settings,
    ) { now, s ->
        val today = PrayerTimeCalculator.calculate(
            dateMillis = now,
            latitude = s.city.latitude,
            longitude = s.city.longitude,
            timeZoneId = s.city.timeZoneId,
            method = s.calculationMethod,
            juristic = s.juristicMethod,
        )
        val tomorrow = PrayerTimeCalculator.calculate(
            dateMillis = now + 86_400_000L,
            latitude = s.city.latitude,
            longitude = s.city.longitude,
            timeZoneId = s.city.timeZoneId,
            method = s.calculationMethod,
            juristic = s.juristicMethod,
        )
        val next = PrayerTimeCalculator.getNextPrayer(now, today, tomorrow)
        PrayerDashboardState(
            nowMillis = now,
            todaySchedule = today,
            nextPrayer = next,
            hijriDate = HijriCalendarUtil.gregorianToHijri(now),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PrayerDashboardState())

    private val _surahUiState = MutableStateFlow<SurahUiState>(SurahUiState.Loading)
    val surahUiState: StateFlow<SurahUiState> = _surahUiState.asStateFlow()

    private val _activeSurahNumber = MutableStateFlow(1)
    val activeSurahNumber: StateFlow<Int> = _activeSurahNumber.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SearchAyahResult>>(emptyList())
    val searchResults: StateFlow<List<SearchAyahResult>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _locationMessage = MutableStateFlow<String?>(null)
    val locationMessage: StateFlow<String?> = _locationMessage.asStateFlow()

    private val _offlineDownloadMessage = MutableStateFlow<String?>(null)
    val offlineDownloadMessage: StateFlow<String?> = _offlineDownloadMessage.asStateFlow()

    init {
        viewModelScope.launch {
            tasbeehRepo.ensureDefaultsSeeded()
        }
        viewModelScope.launch {
            while (true) {
                _nowMillis.value = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }

    fun loadSurah(surahNumber: Int, forceRefresh: Boolean = false) {
        _activeSurahNumber.value = surahNumber
        _surahUiState.value = SurahUiState.Loading
        viewModelScope.launch {
            when (val result = quranRepo.getSurahAyahs(surahNumber, forceRefresh)) {
                is SurahLoadResult.Success -> {
                    _surahUiState.value = SurahUiState.Loaded(result.ayahs, result.isOfflineCached)
                    val meta = QuranSurahCatalog.getSurah(surahNumber)
                    prefs.setLastRead(surahNumber, 1, meta.englishName)
                }
                is SurahLoadResult.Error -> {
                    _surahUiState.value = SurahUiState.Error(result.message)
                }
            }
        }
    }

    fun markLastRead(surahNumber: Int, ayahNumber: Int) {
        val meta = QuranSurahCatalog.getSurah(surahNumber)
        viewModelScope.launch {
            prefs.setLastRead(surahNumber, ayahNumber, meta.englishName)
        }
    }

    fun downloadSurahForOffline(surahNumber: Int) {
        val meta = QuranSurahCatalog.getSurah(surahNumber)
        viewModelScope.launch {
            _offlineDownloadMessage.value = "Downloading Surah ${meta.englishName}..."
            when (quranRepo.getSurahAyahs(surahNumber, forceRefresh = true)) {
                is SurahLoadResult.Success -> {
                    _offlineDownloadMessage.value = "Surah ${meta.englishName} saved for offline reading."
                }
                is SurahLoadResult.Error -> {
                    _offlineDownloadMessage.value = "Could not download Surah ${meta.englishName}. Check internet connection."
                }
            }
        }
    }

    fun clearOfflineMessage() {
        _offlineDownloadMessage.value = null
    }

    fun searchAyahs(query: String) {
        viewModelScope.launch {
            if (query.trim().length < 2) {
                _searchResults.value = emptyList()
                _isSearching.value = false
                return@launch
            }
            _isSearching.value = true
            _searchResults.value = quranRepo.searchAyahs(query)
            _isSearching.value = false
        }
    }

    fun toggleBookmark(ayah: AyahItem, currentlyBookmarked: Boolean) {
        val name = QuranSurahCatalog.getSurah(ayah.surahNumber).englishName
        viewModelScope.launch { quranRepo.toggleBookmark(ayah, name, currentlyBookmarked) }
    }

    fun toggleFavoriteAyah(ayah: AyahItem, currentlyFavorite: Boolean) {
        val name = QuranSurahCatalog.getSurah(ayah.surahNumber).englishName
        viewModelScope.launch { quranRepo.toggleFavorite(ayah, name, currentlyFavorite) }
    }

    fun removeBookmark(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch { quranRepo.removeBookmark(surahNumber, ayahNumber) }
    }

    fun removeFavoriteAyah(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch { quranRepo.removeFavorite(surahNumber, ayahNumber) }
    }

    // Audio
    fun playAyah(surahNumber: Int, ayahs: List<AyahItem>, index: Int) {
        val meta = QuranSurahCatalog.getSurah(surahNumber)
        val reciter = ReciterOption.ALL.firstOrNull { it.id == settings.value.selectedReciterId }
            ?: ReciterOption.ALL.first()
        audioPlayer.playSurahFrom(surahNumber, meta.englishName, ayahs, index, reciter)
    }

    fun setReciter(reciter: ReciterOption) {
        viewModelScope.launch { prefs.setReciterId(reciter.id) }
        audioPlayer.changeReciter(reciter)
    }

    // Preferences
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun setArabicFontSize(sizeSp: Float) {
        viewModelScope.launch { prefs.setArabicFontSize(sizeSp) }
    }

    fun setTranslationVisibility(english: Boolean? = null, urdu: Boolean? = null, hindi: Boolean? = null) {
        viewModelScope.launch { prefs.setTranslationVisibility(english, urdu, hindi) }
    }

    fun setCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch {
            prefs.setCalculationMethod(method)
            rescheduleNotifications(settings.value.copy(calculationMethod = method))
        }
    }

    fun setJuristicMethod(method: JuristicMethod) {
        viewModelScope.launch {
            prefs.setJuristicMethod(method)
            rescheduleNotifications(settings.value.copy(juristicMethod = method))
        }
    }

    fun selectCity(city: CityLocation) {
        viewModelScope.launch {
            prefs.setCity(city)
            _locationMessage.value = "Location set to ${city.label}"
            rescheduleNotifications(settings.value.copy(city = city))
        }
    }

    fun clearLocationMessage() {
        _locationMessage.value = null
    }

    @SuppressLint("MissingPermission")
    fun detectGpsLocation() {
        val client = LocationServices.getFusedLocationProviderClient(app)
        _locationMessage.value = "Detecting location..."
        client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    viewModelScope.launch {
                        val cityName = withContext(Dispatchers.IO) {
                            try {
                                @Suppress("DEPRECATION")
                                val addresses = Geocoder(app, Locale.getDefault())
                                    .getFromLocation(loc.latitude, loc.longitude, 1)
                                addresses?.firstOrNull()?.locality
                                    ?: addresses?.firstOrNull()?.subAdminArea
                                    ?: addresses?.firstOrNull()?.adminArea
                                    ?: "Current Location"
                            } catch (_: Exception) {
                                "Current Location"
                            }
                        }
                        val country = withContext(Dispatchers.IO) {
                            try {
                                @Suppress("DEPRECATION")
                                Geocoder(app, Locale.getDefault())
                                    .getFromLocation(loc.latitude, loc.longitude, 1)
                                    ?.firstOrNull()?.countryName ?: ""
                            } catch (_: Exception) {
                                ""
                            }
                        }
                        val detected = CityLocation(
                            name = cityName,
                            country = country,
                            latitude = loc.latitude,
                            longitude = loc.longitude,
                            timeZoneId = TimeZone.getDefault().id,
                            isFromGps = true,
                        )
                        prefs.setCity(detected)
                        _locationMessage.value = "Updated via GPS: ${detected.label}"
                        rescheduleNotifications(settings.value.copy(city = detected))
                    }
                } else {
                    _locationMessage.value = "Location unavailable. Select a city manually."
                }
            }
            .addOnFailureListener {
                _locationMessage.value = "Could not detect GPS location. Select a city manually."
            }
    }

    fun setPrayerNotifEnabled(prayer: PrayerName, enabled: Boolean) {
        viewModelScope.launch {
            prefs.setPrayerNotifEnabled(prayer, enabled)
            val updated = settings.value.prayerNotifEnabled.toMutableMap().apply { put(prayer, enabled) }
            rescheduleNotifications(settings.value.copy(prayerNotifEnabled = updated))
        }
    }

    fun sendTestPrayerNotification() {
        val next = prayerDashboard.value.nextPrayer
        val city = settings.value.city.label
        IslamicNotificationHelper.showImmediate(
            context = app,
            id = 9001,
            title = if (next != null) "Next Prayer: ${next.prayer.displayName} (${next.prayer.arabicName})" else "Prayer Reminder",
            body = if (next != null) {
                "Next prayer in $city is at ${PrayerTimeCalculator.formatTime(next.timeMillis, settings.value.city.timeZoneId)}."
            } else {
                "Prayer notifications are active for $city."
            },
            channelId = CHANNEL_DAILY_ID,
        )
    }

    private fun rescheduleNotifications(s: AppSettings) {
        val schedule = PrayerTimeCalculator.calculate(
            dateMillis = System.currentTimeMillis(),
            latitude = s.city.latitude,
            longitude = s.city.longitude,
            timeZoneId = s.city.timeZoneId,
            method = s.calculationMethod,
            juristic = s.juristicMethod,
        )
        IslamicNotificationHelper.schedulePrayerAlerts(app, schedule, s.prayerNotifEnabled, s.city.label)
    }

    fun setReminderEnabled(id: String, enabled: Boolean) {
        viewModelScope.launch { prefs.setReminderEnabled(id, enabled) }
    }

    // Tasbeeh
    private fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun incrementTasbeeh(item: TasbeehEntity) {
        viewModelScope.launch {
            tasbeehRepo.increment(item)
            prefs.incrementTodayTasbeeh(todayDateKey())
        }
    }

    fun resetTasbeeh(item: TasbeehEntity) {
        viewModelScope.launch { tasbeehRepo.reset(item) }
    }

    fun addCustomTasbeeh(title: String, arabic: String, meaning: String, target: Int) {
        if (title.isBlank()) return
        viewModelScope.launch { tasbeehRepo.addCustom(title, arabic, meaning, target) }
    }

    fun deleteCustomTasbeeh(item: TasbeehEntity) {
        viewModelScope.launch { tasbeehRepo.deleteCustom(item) }
    }

    fun setDailyTasbeehGoal(goal: Int) {
        viewModelScope.launch { prefs.setDailyTasbeehGoal(goal) }
    }

    fun setTasbeehHaptic(enabled: Boolean) {
        viewModelScope.launch { prefs.setTasbeehHaptic(enabled) }
    }

    fun getTodayTasbeehCount(s: AppSettings): Int =
        if (s.todayTasbeehDateKey == todayDateKey()) s.todayTasbeehCount else 0

    // Dua & Hadith favorites
    fun toggleFavoriteDua(duaId: String, currentlyFav: Boolean) {
        viewModelScope.launch { tasbeehRepo.toggleFavoriteDua(duaId, currentlyFav) }
    }

    fun toggleFavoriteHadith(hadithId: String, currentlyFav: Boolean) {
        viewModelScope.launch { tasbeehRepo.toggleFavoriteHadith(hadithId, currentlyFav) }
    }

    fun setZakatCurrency(currency: String) {
        viewModelScope.launch { prefs.setZakatCurrency(currency) }
    }

    override fun onCleared() {
        audioPlayer.releasePlayer()
        super.onCleared()
    }
}
