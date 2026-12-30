package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CalculationMethod
import com.example.data.model.CityLocation
import com.example.data.model.JuristicMethod
import com.example.data.model.LastReadPosition
import com.example.data.model.PrayerName
import com.example.data.model.ThemeMode
import com.example.data.static.WorldCities
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.TimeZone

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "alquran_prefs")

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val arabicFontSizeSp: Float = 28f,
    val showEnglish: Boolean = true,
    val showUrdu: Boolean = true,
    val showHindi: Boolean = false,
    val selectedReciterId: String = "ar.alafasy",
    val calculationMethod: CalculationMethod = CalculationMethod.MWL,
    val juristicMethod: JuristicMethod = JuristicMethod.SHAFI,
    val city: CityLocation = WorldCities.DEFAULT,
    val lastRead: LastReadPosition? = LastReadPosition(1, 1, "Al-Fatihah", 0L),
    val dailyTasbeehGoal: Int = 100,
    val todayTasbeehCount: Int = 0,
    val todayTasbeehDateKey: String = "",
    val tasbeehHapticEnabled: Boolean = true,
    val prayerNotifEnabled: Map<PrayerName, Boolean> = mapOf(
        PrayerName.FAJR to true,
        PrayerName.DHUHR to true,
        PrayerName.ASR to true,
        PrayerName.MAGHRIB to true,
        PrayerName.ISHA to true,
    ),
    val enabledReminderIds: Set<String> = setOf("morning_adhkar", "daily_quran", "friday_kahf"),
    val zakatCurrency: String = "USD",
)

class UserPreferences(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val SHOW_ENGLISH = booleanPreferencesKey("show_english")
        val SHOW_URDU = booleanPreferencesKey("show_urdu")
        val SHOW_HINDI = booleanPreferencesKey("show_hindi")
        val RECITER_ID = stringPreferencesKey("reciter_id")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val JURISTIC_METHOD = stringPreferencesKey("juristic_method")
        val CITY_NAME = stringPreferencesKey("city_name")
        val CITY_COUNTRY = stringPreferencesKey("city_country")
        val CITY_LAT = doublePreferencesKey("city_lat")
        val CITY_LON = doublePreferencesKey("city_lon")
        val CITY_TZ = stringPreferencesKey("city_tz")
        val CITY_GPS = booleanPreferencesKey("city_gps")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val LAST_READ_NAME = stringPreferencesKey("last_read_name")
        val LAST_READ_TIME = longPreferencesKey("last_read_time")
        val DAILY_TASBEEH_GOAL = intPreferencesKey("daily_tasbeeh_goal")
        val TODAY_TASBEEH_COUNT = intPreferencesKey("today_tasbeeh_count")
        val TODAY_TASBEEH_DATE = stringPreferencesKey("today_tasbeeh_date")
        val TASBEEH_HAPTIC = booleanPreferencesKey("tasbeeh_haptic")
        val ZAKAT_CURRENCY = stringPreferencesKey("zakat_currency")

        fun prayerNotif(prayer: PrayerName) = booleanPreferencesKey("notif_${prayer.name.lowercase()}")
        fun reminderEnabled(id: String) = booleanPreferencesKey("reminder_$id")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { p ->
        val theme = runCatching { ThemeMode.valueOf(p[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM)
        val calc = runCatching { CalculationMethod.valueOf(p[Keys.CALC_METHOD] ?: CalculationMethod.MWL.name) }
            .getOrDefault(CalculationMethod.MWL)
        val juristic = runCatching { JuristicMethod.valueOf(p[Keys.JURISTIC_METHOD] ?: JuristicMethod.SHAFI.name) }
            .getOrDefault(JuristicMethod.SHAFI)
        val city = if (p[Keys.CITY_NAME] != null && p[Keys.CITY_LAT] != null && p[Keys.CITY_LON] != null) {
            CityLocation(
                name = p[Keys.CITY_NAME] ?: WorldCities.DEFAULT.name,
                country = p[Keys.CITY_COUNTRY] ?: "",
                latitude = p[Keys.CITY_LAT] ?: WorldCities.DEFAULT.latitude,
                longitude = p[Keys.CITY_LON] ?: WorldCities.DEFAULT.longitude,
                timeZoneId = p[Keys.CITY_TZ] ?: TimeZone.getDefault().id,
                isFromGps = p[Keys.CITY_GPS] ?: false,
            )
        } else {
            WorldCities.DEFAULT
        }
        val lastRead = LastReadPosition(
            surahNumber = p[Keys.LAST_READ_SURAH] ?: 1,
            ayahNumberInSurah = p[Keys.LAST_READ_AYAH] ?: 1,
            surahName = p[Keys.LAST_READ_NAME] ?: "Al-Fatihah",
            timestamp = p[Keys.LAST_READ_TIME] ?: 0L,
        )
        val notifMap = listOf(
            PrayerName.FAJR,
            PrayerName.DHUHR,
            PrayerName.ASR,
            PrayerName.MAGHRIB,
            PrayerName.ISHA,
        ).associateWith { p[Keys.prayerNotif(it)] ?: true }

        val reminderDefaults = mapOf(
            "morning_adhkar" to true,
            "evening_adhkar" to false,
            "daily_quran" to true,
            "friday_kahf" to true,
            "istighfar" to false,
        )
        val enabledReminders = reminderDefaults.filter { (id, def) ->
            p[Keys.reminderEnabled(id)] ?: def
        }.keys

        AppSettings(
            themeMode = theme,
            arabicFontSizeSp = p[Keys.ARABIC_FONT_SIZE] ?: 28f,
            showEnglish = p[Keys.SHOW_ENGLISH] ?: true,
            showUrdu = p[Keys.SHOW_URDU] ?: true,
            showHindi = p[Keys.SHOW_HINDI] ?: false,
            selectedReciterId = p[Keys.RECITER_ID] ?: "ar.alafasy",
            calculationMethod = calc,
            juristicMethod = juristic,
            city = city,
            lastRead = lastRead,
            dailyTasbeehGoal = p[Keys.DAILY_TASBEEH_GOAL] ?: 100,
            todayTasbeehCount = p[Keys.TODAY_TASBEEH_COUNT] ?: 0,
            todayTasbeehDateKey = p[Keys.TODAY_TASBEEH_DATE] ?: "",
            tasbeehHapticEnabled = p[Keys.TASBEEH_HAPTIC] ?: true,
            prayerNotifEnabled = notifMap,
            enabledReminderIds = enabledReminders,
            zakatCurrency = p[Keys.ZAKAT_CURRENCY] ?: "USD",
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setArabicFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(20f, 42f) }
    }

    suspend fun setTranslationVisibility(english: Boolean? = null, urdu: Boolean? = null, hindi: Boolean? = null) {
        context.dataStore.edit { prefs ->
            english?.let { prefs[Keys.SHOW_ENGLISH] = it }
            urdu?.let { prefs[Keys.SHOW_URDU] = it }
            hindi?.let { prefs[Keys.SHOW_HINDI] = it }
        }
    }

    suspend fun setReciterId(reciterId: String) {
        context.dataStore.edit { it[Keys.RECITER_ID] = reciterId }
    }

    suspend fun setCalculationMethod(method: CalculationMethod) {
        context.dataStore.edit { it[Keys.CALC_METHOD] = method.name }
    }

    suspend fun setJuristicMethod(method: JuristicMethod) {
        context.dataStore.edit { it[Keys.JURISTIC_METHOD] = method.name }
    }

    suspend fun setCity(city: CityLocation) {
        context.dataStore.edit {
            it[Keys.CITY_NAME] = city.name
            it[Keys.CITY_COUNTRY] = city.country
            it[Keys.CITY_LAT] = city.latitude
            it[Keys.CITY_LON] = city.longitude
            it[Keys.CITY_TZ] = city.timeZoneId
            it[Keys.CITY_GPS] = city.isFromGps
        }
    }

    suspend fun setLastRead(surahNumber: Int, ayahNumber: Int, surahName: String) {
        context.dataStore.edit {
            it[Keys.LAST_READ_SURAH] = surahNumber
            it[Keys.LAST_READ_AYAH] = ayahNumber
            it[Keys.LAST_READ_NAME] = surahName
            it[Keys.LAST_READ_TIME] = System.currentTimeMillis()
        }
    }

    suspend fun setDailyTasbeehGoal(goal: Int) {
        context.dataStore.edit { it[Keys.DAILY_TASBEEH_GOAL] = goal.coerceAtLeast(10) }
    }

    suspend fun incrementTodayTasbeeh(dateKey: String) {
        context.dataStore.edit {
            val savedDate = it[Keys.TODAY_TASBEEH_DATE] ?: ""
            val current = if (savedDate == dateKey) (it[Keys.TODAY_TASBEEH_COUNT] ?: 0) else 0
            it[Keys.TODAY_TASBEEH_DATE] = dateKey
            it[Keys.TODAY_TASBEEH_COUNT] = current + 1
        }
    }

    suspend fun setTasbeehHaptic(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TASBEEH_HAPTIC] = enabled }
    }

    suspend fun setPrayerNotifEnabled(prayer: PrayerName, enabled: Boolean) {
        context.dataStore.edit { it[Keys.prayerNotif(prayer)] = enabled }
    }

    suspend fun setReminderEnabled(id: String, enabled: Boolean) {
        context.dataStore.edit { it[Keys.reminderEnabled(id)] = enabled }
    }

    suspend fun setZakatCurrency(currency: String) {
        context.dataStore.edit { it[Keys.ZAKAT_CURRENCY] = currency }
    }
}
